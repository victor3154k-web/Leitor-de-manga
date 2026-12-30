package com.example.data.zip

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.example.data.model.ZipError
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.Collections
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.exception.ZipException
import net.lingala.zip4j.model.FileHeader

data class FileMeta(
  val displayName: String,
  val sizeBytes: Long,
  val lastModified: Long,
)

data class ZipInspectionMeta(
  val displayName: String,
  val fileSizeBytes: Long,
  val lastModified: Long,
  val contentSignature: String,
  val pageCount: Int,
  val imageFormats: String,
  val isEncrypted: Boolean,
  val coverPath: String?,
  val matchedPassword: String? = null,
)

data class ScannedZipEntry(
  val uri: Uri,
  val displayName: String,
  val fileSizeBytes: Long,
  val lastModified: Long = 0L,
  val parentFolderUri: String? = null,
  val parentFolderName: String? = null,
)

sealed interface OpenZipResult {
  data class Ready(
    val session: ZipBookSession,
    val coverPath: String?,
    val matchedPassword: String? = null,
  ) : OpenZipResult

  data class NeedsPassword(val session: ZipBookSession) : OpenZipResult
  data class Failed(val error: ZipError) : OpenZipResult
}

class ZipRepository(private val context: Context) {

  private val zipCacheDir: File by lazy {
    File(context.cacheDir, "zip_cache").apply { if (!exists()) mkdirs() }
  }

  private val coversDir: File by lazy {
    File(context.filesDir, "covers").apply { if (!exists()) mkdirs() }
  }

  /** Tracks cache file absolute paths actively used by open reader sessions. */
  private val activeCachePaths: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())

  @Volatile private var lastScanResults: List<ScannedZipEntry> = emptyList()
  @Volatile private var lastScanTimestampMs: Long = 0L

  /** Removes orphaned temp ZIP copies while safely sparing active session cache files. */
  suspend fun cleanupTempZipCache() =
    withContext(Dispatchers.IO) {
      val dir = File(context.cacheDir, "zip_cache")
      if (!dir.exists()) return@withContext
      dir.listFiles()?.forEach { file ->
        if (file.absolutePath !in activeCachePaths) {
          runCatching { file.delete() }
        }
      }
    }

  suspend fun clearAllCaches() =
    withContext(Dispatchers.IO) {
      val cacheD = File(context.cacheDir, "zip_cache")
      if (cacheD.exists()) {
        cacheD.listFiles()?.forEach { file ->
          if (file.absolutePath !in activeCachePaths) {
            runCatching { file.delete() }
          }
        }
      }
      val coverD = File(context.filesDir, "covers")
      if (coverD.exists()) {
        coverD.listFiles()?.forEach { runCatching { it.delete() } }
      }
      lastScanResults = emptyList()
      lastScanTimestampMs = 0L
    }

  suspend fun getCacheSizeBytes(): Long =
    withContext(Dispatchers.IO) {
      val cacheD = File(context.cacheDir, "zip_cache")
      val coverD = File(context.filesDir, "covers")
      val zipBytes = if (cacheD.exists()) cacheD.listFiles()?.sumOf { it.length() } ?: 0L else 0L
      val coverBytes = if (coverD.exists()) coverD.listFiles()?.sumOf { it.length() } ?: 0L else 0L
      zipBytes + coverBytes
    }

  suspend fun saveCoverFromBitmap(bookUri: String, bitmap: Bitmap): String? =
    withContext(Dispatchers.IO) {
      val coverFile = File(coversDir, "${sha256Short(bookUri)}.jpg")
      try {
        FileOutputStream(coverFile).use { fos ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 84, fos)
        }
        bitmap.recycle()
        coverFile.absolutePath
      } catch (_: Exception) {
        runCatching { coverFile.delete() }
        runCatching { bitmap.recycle() }
        null
      }
    }

  suspend fun queryFileMeta(uri: Uri): FileMeta? =
    withContext(Dispatchers.IO) {
      if (uri.scheme == "file") {
        val path = uri.path ?: return@withContext null
        val file = File(path)
        if (!file.exists()) return@withContext null
        return@withContext FileMeta(
          displayName = file.name,
          sizeBytes = file.length(),
          lastModified = file.lastModified(),
        )
      }
      try {
        context.contentResolver
          .query(
            uri,
            arrayOf(
              OpenableColumns.DISPLAY_NAME,
              OpenableColumns.SIZE,
              DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            ),
            null,
            null,
            null,
          )
          ?.use { cursor ->
            if (!cursor.moveToFirst()) return@withContext null
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            val name =
              if (nameIdx >= 0 && !cursor.isNull(nameIdx)) cursor.getString(nameIdx)
              else uri.lastPathSegment?.substringAfterLast('/') ?: "livro.zip"
            val size =
              if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else -1L
            val mod =
              if (modIdx >= 0 && !cursor.isNull(modIdx)) cursor.getLong(modIdx) else 0L
            FileMeta(displayName = name, sizeBytes = size, lastModified = mod)
          }
      } catch (_: Exception) {
        null
      }
    }

  /**
   * Opens a ZIP archive efficiently:
   * - Local `file://` URIs are opened directly with ZERO cache copy.
   * - SAF `content://` URIs reuse a signature-matched cached copy when size/lastModified
   *   are unchanged, and invalidate stale caches automatically.
   */
  suspend fun openZipSession(uri: Uri, candidatePasswords: List<String> = emptyList()): OpenZipResult =
    withContext(Dispatchers.IO) {
      val meta = queryFileMeta(uri)
        ?: return@withContext OpenZipResult.Failed(ZipError.FileNotAccessible)
      val cleanTitle = cleanBookTitle(meta.displayName)
      val signature = computeContentSignature(cleanTitle, meta.sizeBytes, meta.lastModified)

      val isDirectLocalFile = uri.scheme == "file" && uri.path != null
      val backingFile: File
      val shouldDeleteOnClose: Boolean

      if (isDirectLocalFile) {
        val local = File(uri.path!!)
        if (!local.exists() || !local.canRead()) {
          return@withContext OpenZipResult.Failed(ZipError.FileNotAccessible)
        }
        backingFile = local
        shouldDeleteOnClose = false
      } else {
        val cachedForSig = cacheFileForSignature(uri.toString(), meta.sizeBytes, meta.lastModified)
        if (cachedForSig.exists() && cachedForSig.length() > 0L && (meta.sizeBytes <= 0L || cachedForSig.length() == meta.sizeBytes)) {
          backingFile = cachedForSig
          shouldDeleteOnClose = false
        } else {
          // Remove stale cached copies of this same URI before copying
          removeStaleCachesForUri(uri.toString())

          val usableSpace = runCatching { zipCacheDir.usableSpace }.getOrDefault(0L)
          val safetyMargin = 16L * 1024L * 1024L
          if (meta.sizeBytes > 0L && usableSpace > 0L && meta.sizeBytes + safetyMargin > usableSpace) {
            return@withContext OpenZipResult.Failed(ZipError.InsufficientSpace)
          }

          val target = cachedForSig
          try {
            copyUriToFile(uri, target)
          } catch (e: IOException) {
            runCatching { target.delete() }
            return@withContext if (isNoSpaceError(e)) {
              OpenZipResult.Failed(ZipError.InsufficientSpace)
            } else {
              OpenZipResult.Failed(ZipError.FileNotAccessible)
            }
          } catch (_: SecurityException) {
            runCatching { target.delete() }
            return@withContext OpenZipResult.Failed(ZipError.FileNotAccessible)
          }
          backingFile = target
          // Keep reusable cache only for moderately sized files; delete huge one-off copies on close
          shouldDeleteOnClose = backingFile.length() > MAX_REUSABLE_CACHE_BYTES
        }
      }

      if (!backingFile.exists() || backingFile.length() == 0L) {
        if (!isDirectLocalFile) runCatching { backingFile.delete() }
        return@withContext OpenZipResult.Failed(ZipError.CorruptedZip)
      }

      val zipFile =
        try {
          ZipFile(backingFile)
        } catch (_: Exception) {
          if (!isDirectLocalFile) runCatching { backingFile.delete() }
          return@withContext OpenZipResult.Failed(ZipError.CorruptedZip)
        }

      try {
        if (!zipFile.isValidZipFile) {
          runCatching { zipFile.close() }
          if (!isDirectLocalFile) runCatching { backingFile.delete() }
          return@withContext OpenZipResult.Failed(ZipError.CorruptedZip)
        }

        val imageHeaders = extractSortedImageHeaders(zipFile)
        if (imageHeaders.isEmpty()) {
          runCatching { zipFile.close() }
          if (!isDirectLocalFile) runCatching { backingFile.delete() }
          return@withContext OpenZipResult.Failed(ZipError.NoSupportedImages)
        }

        val isEncrypted = zipFile.isEncrypted || imageHeaders.any { it.isEncrypted }
        if (!isDirectLocalFile) {
          activeCachePaths.add(backingFile.absolutePath)
        }

        val session =
          ZipBookSession(
            bookUri = uri.toString(),
            displayName = cleanTitle,
            backingFile = backingFile,
            zipFile = zipFile,
            pageHeaders = imageHeaders,
            isEncrypted = isEncrypted,
            fileSizeBytes = if (meta.sizeBytes > 0L) meta.sizeBytes else backingFile.length(),
            lastModified = meta.lastModified,
            contentSignature = signature,
            deleteBackingFileOnClose = shouldDeleteOnClose,
            onCloseReleased = { released -> activeCachePaths.remove(released.absolutePath) },
          )

        if (isEncrypted) {
          for (candidate in candidatePasswords) {
            val chars = candidate.toCharArray()
            val error = session.verifyAndSetPassword(chars)
            chars.fill('\u0000')
            if (error == null) {
              val coverBitmap = session.extractFirstPageThumbnail(420)
              val coverPath =
                if (coverBitmap != null) saveCoverFromBitmap(uri.toString(), coverBitmap)
                else null
              return@withContext OpenZipResult.Ready(
                session = session,
                coverPath = coverPath,
                matchedPassword = candidate,
              )
            }
          }
          OpenZipResult.NeedsPassword(session)
        } else {
          val coverPath = generateAndSaveCover(uri.toString(), zipFile, imageHeaders.first())
          OpenZipResult.Ready(session, coverPath)
        }
      } catch (_: ZipException) {
        activeCachePaths.remove(backingFile.absolutePath)
        runCatching { zipFile.close() }
        if (!isDirectLocalFile) runCatching { backingFile.delete() }
        OpenZipResult.Failed(ZipError.CorruptedZip)
      } catch (_: Exception) {
        activeCachePaths.remove(backingFile.absolutePath)
        runCatching { zipFile.close() }
        if (!isDirectLocalFile) runCatching { backingFile.delete() }
        OpenZipResult.Failed(ZipError.CorruptedZip)
      }
    }

  /**
   * Inspects a discovered ZIP (zero-copy for local files!) to fetch page count,
   * image formats summary, encryption flag, and cover thumbnail.
   */
  suspend fun inspectZipMetadata(
    uri: Uri,
    fallbackName: String,
    sizeHint: Long,
    lastModifiedHint: Long = 0L,
    candidatePasswords: List<String> = emptyList(),
  ): ZipInspectionMeta? =
    withContext(Dispatchers.IO) {
      val info = queryFileMeta(uri)
      val rawName = info?.displayName ?: fallbackName
      val size = info?.sizeBytes?.takeIf { it > 0L } ?: sizeHint.coerceAtLeast(0L)
      val lastMod = info?.lastModified?.takeIf { it > 0L } ?: lastModifiedHint
      val cleanTitle = cleanBookTitle(rawName)
      val signature = computeContentSignature(cleanTitle, size, lastMod)

      val isDirectLocalFile = uri.scheme == "file" && uri.path != null
      val targetFile: File
      val deleteAfter: Boolean

      if (isDirectLocalFile) {
        val local = File(uri.path!!)
        if (!local.exists() || !local.canRead()) return@withContext null
        targetFile = local
        deleteAfter = false
      } else {
        val usableSpace = runCatching { zipCacheDir.usableSpace }.getOrDefault(0L)
        val maxScanCopySize = 180L * 1024L * 1024L
        if (size > maxScanCopySize) return@withContext null
        if (size > 0L && usableSpace > 0L && size + (24L * 1024L * 1024L) > usableSpace) {
          return@withContext null
        }
        targetFile = File(zipCacheDir, "scan_${UUID.randomUUID()}.zip")
        deleteAfter = true
      }

      try {
        if (deleteAfter) {
          copyUriToFile(uri, targetFile)
        }
        val zipFile = ZipFile(targetFile)
        zipFile.use { zf ->
          if (!zf.isValidZipFile) return@withContext null
          val headers = extractSortedImageHeaders(zf)
          if (headers.isEmpty()) return@withContext null

          val formats = NaturalOrderComparator.summarizeFormats(headers.map { it.fileName })
          val isEncrypted = zf.isEncrypted || headers.any { it.isEncrypted }
          var matchedPassword: String? = null

          val coverPath =
            if (!isEncrypted) {
              generateAndSaveCover(uri.toString(), zf, headers.first())
            } else {
              var generatedCover: String? = null
              for (candidate in candidatePasswords) {
                val chars = candidate.toCharArray()
                val attempt = tryGenerateEncryptedCover(uri.toString(), zf, headers.first(), chars)
                chars.fill('\u0000')
                if (attempt != null) {
                  generatedCover = attempt
                  matchedPassword = candidate
                  break
                }
              }
              generatedCover
            }

          ZipInspectionMeta(
            displayName = cleanTitle,
            fileSizeBytes = if (size > 0L) size else targetFile.length(),
            lastModified = lastMod,
            contentSignature = signature,
            pageCount = headers.size,
            imageFormats = formats,
            isEncrypted = isEncrypted,
            coverPath = coverPath,
            matchedPassword = matchedPassword,
          )
        }
      } catch (_: Exception) {
        null
      } finally {
        if (deleteAfter) {
          runCatching { if (targetFile.exists()) targetFile.delete() }
        }
      }
    }

  /**
   * Scans device storage using priority folders first (Downloads, Documents, Pictures, Books, etc.),
   * skipping noisy/cache/system dirs and enforcing time, depth, and file limits with a short TTL cache
   * to avoid redundant filesystem walks.
   */
  suspend fun scanAllDeviceZips(force: Boolean = false): List<ScannedZipEntry> =
    withContext(Dispatchers.IO) {
      val now = System.currentTimeMillis()
      if (!force && lastScanResults.isNotEmpty() && (now - lastScanTimestampMs) < SCAN_CACHE_TTL_MS) {
        return@withContext lastScanResults
      }

      val root = Environment.getExternalStorageDirectory()
      if (!root.exists() || !root.canRead()) return@withContext emptyList()

      val priorityRoots =
        listOf(
          File(root, "Download"),
          File(root, "Documents"),
          File(root, "Books"),
          File(root, "Manga"),
          File(root, "Comics"),
          File(root, "Pictures"),
          File(root, "DCIM"),
          File(root, "Android/media"),
          root,
        )

      val results = mutableListOf<ScannedZipEntry>()
      val queue = ArrayDeque<Pair<File, Int>>()
      val queuedDirs = mutableSetOf<String>()
      val seenFiles = mutableSetOf<String>()
      val startedAt = System.currentTimeMillis()
      var visitedDirCount = 0

      for (startDir in priorityRoots) {
        if (!startDir.exists() || !startDir.isDirectory || !startDir.canRead()) continue
        if (isRestrictedAndroidSubdir(startDir)) continue
        val canonical = runCatching { startDir.canonicalPath }.getOrElse { startDir.absolutePath }
        if (queuedDirs.add(canonical)) {
          queue.add(startDir to 0)
        }
      }

      while (queue.isNotEmpty() && results.size < MAX_SCAN_RESULTS) {
        coroutineContext.ensureActive()
        if (visitedDirCount >= MAX_SCAN_DIRS || (System.currentTimeMillis() - startedAt) >= MAX_SCAN_TIME_MS) {
          break
        }
        val (dir, depth) = queue.removeFirst()
        if (depth > MAX_SCAN_DEPTH) continue
        visitedDirCount++

        val children = dir.listFiles() ?: continue
        for (child in children) {
          val name = child.name
          if (child.isDirectory) {
            if (depth >= MAX_SCAN_DEPTH) continue
            if (name.startsWith(".")) continue
            val lowerName = name.lowercase(Locale.ROOT)
            if (lowerName in SKIP_DIR_NAMES) continue
            if (isRestrictedAndroidSubdir(child)) continue
            if (!child.canRead()) continue
            val canonicalSub = runCatching { child.canonicalPath }.getOrElse { child.absolutePath }
            if (queuedDirs.add(canonicalSub)) {
              queue.add(child to (depth + 1))
            }
          } else if (child.isFile && name.endsWith(".zip", ignoreCase = true)) {
            val size = child.length()
            if (size <= 0L) continue
            val canonicalFile = runCatching { child.canonicalPath }.getOrElse { child.absolutePath }
            if (!seenFiles.add(canonicalFile)) continue
            val parent = child.parentFile
            results.add(
              ScannedZipEntry(
                uri = Uri.fromFile(child),
                displayName = name,
                fileSizeBytes = size,
                lastModified = child.lastModified(),
                parentFolderUri = parent?.let { Uri.fromFile(it).toString() },
                parentFolderName =
                  if (parent == null || parent == root) "Armazenamento interno"
                  else parent.name.ifBlank { "Pasta" },
              )
            )
            if (results.size >= MAX_SCAN_RESULTS) break
          }
        }
      }

      lastScanResults = results
      lastScanTimestampMs = System.currentTimeMillis()
      results
    }

  private fun isRestrictedAndroidSubdir(dir: File): Boolean {
    val lowerPath = dir.absolutePath.replace('\\', '/').lowercase(Locale.ROOT)
    return lowerPath.endsWith("/android/data") ||
      lowerPath.endsWith("/android/obb") ||
      lowerPath.contains("/android/data/") ||
      lowerPath.contains("/android/obb/")
  }

  suspend fun scanFolderForZips(treeUri: Uri): List<ScannedZipEntry> =
    withContext(Dispatchers.IO) {
      val results = mutableListOf<ScannedZipEntry>()
      val visitedDirs = mutableSetOf<String>()
      val rootDocId =
        runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
          ?: return@withContext emptyList()

      val queue = ArrayDeque<Pair<String, Int>>()
      queue.add(rootDocId to 0)

      val projection =
        arrayOf(
          DocumentsContract.Document.COLUMN_DOCUMENT_ID,
          DocumentsContract.Document.COLUMN_DISPLAY_NAME,
          DocumentsContract.Document.COLUMN_MIME_TYPE,
          DocumentsContract.Document.COLUMN_SIZE,
          DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )

      while (queue.isNotEmpty() && results.size < 500) {
        val (docId, depth) = queue.removeFirst()
        if (!visitedDirs.add(docId) || depth > 4) continue

        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
        try {
          context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
            val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

            while (cursor.moveToNext()) {
              val childId = if (idIdx >= 0) cursor.getString(idIdx) ?: continue else continue
              val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "" else ""
              val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) ?: "" else ""
              val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else 0L
              val mod = if (modIdx >= 0 && !cursor.isNull(modIdx)) cursor.getLong(modIdx) else 0L

              if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                if (!name.equals("__MACOSX", ignoreCase = true) && !name.startsWith(".")) {
                  queue.add(childId to (depth + 1))
                }
              } else if (
                name.endsWith(".zip", ignoreCase = true) ||
                  mime == "application/zip" ||
                  mime == "application/x-zip-compressed"
              ) {
                val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId)
                results.add(ScannedZipEntry(childUri, name.ifBlank { "livro.zip" }, size, mod))
              }
            }
          }
        } catch (_: Exception) {
          // Continue scanning other directories
        }
      }
      results
    }

  fun queryFolderName(treeUri: Uri): String {
    return runCatching {
      val docId = DocumentsContract.getTreeDocumentId(treeUri)
      val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
      context.contentResolver
        .query(docUri, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
        ?.use { cursor ->
          if (cursor.moveToFirst()) {
            val idx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            if (idx >= 0 && !cursor.isNull(idx)) return@runCatching cursor.getString(idx)
          }
        }
      treeUri.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/') ?: "Pasta"
    }.getOrElse { "Pasta" }
  }

  private fun extractSortedImageHeaders(zipFile: ZipFile): List<FileHeader> {
    return zipFile.fileHeaders
      .filter {
        NaturalOrderComparator.isValidImageEntry(
          rawName = it.fileName,
          isDirectory = it.isDirectory,
          uncompressedSize = it.uncompressedSize,
        )
      }
      .sortedWith { a, b -> NaturalOrderComparator.compare(a.fileName, b.fileName) }
  }

  private fun tryGenerateEncryptedCover(
    bookUri: String,
    zipFile: ZipFile,
    firstHeader: FileHeader,
    passwordChars: CharArray,
  ): String? {
    val coverFile = File(coversDir, "${sha256Short(bookUri)}.jpg")
    return try {
      zipFile.setPassword(passwordChars)
      val bytes = readLimitedEntry(zipFile, firstHeader)
      val bitmap = ZipBookSession.decodeSampledBitmap(bytes, 420) ?: return null
      FileOutputStream(coverFile).use { fos ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 84, fos)
      }
      bitmap.recycle()
      coverFile.absolutePath
    } catch (_: Exception) {
      null
    }
  }

  private fun generateAndSaveCover(bookUri: String, zipFile: ZipFile, firstHeader: FileHeader): String? {
    val coverFile = File(coversDir, "${sha256Short(bookUri)}.jpg")
    if (coverFile.exists() && coverFile.length() > 0L) {
      return coverFile.absolutePath
    }
    return try {
      val bytes = readLimitedEntry(zipFile, firstHeader)
      val bitmap = ZipBookSession.decodeSampledBitmap(bytes, 420) ?: return null
      FileOutputStream(coverFile).use { fos ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 84, fos)
      }
      bitmap.recycle()
      coverFile.absolutePath
    } catch (_: Exception) {
      runCatching { coverFile.delete() }
      null
    }
  }

  private fun readLimitedEntry(zipFile: ZipFile, header: FileHeader): ByteArray {
    return zipFile.getInputStream(header).use { input ->
      val out = ByteArrayOutputStream(64 * 1024)
      val buf = ByteArray(16 * 1024)
      var read = input.read(buf)
      var total = 0L
      while (read != -1 && total < 24L * 1024L * 1024L) {
        out.write(buf, 0, read)
        total += read
        read = input.read(buf)
      }
      out.toByteArray()
    }
  }

  private fun copyUriToFile(uri: Uri, target: File) {
    val input =
      if (uri.scheme == "file") {
        val path = uri.path ?: throw IOException("Caminho de ficheiro inválido.")
        FileInputStream(File(path))
      } else {
        context.contentResolver.openInputStream(uri)
          ?: throw IOException("Não foi possível abrir o ficheiro.")
      }
    input.use { src ->
      FileOutputStream(target).use { dst ->
        val buffer = ByteArray(64 * 1024)
        var read = src.read(buffer)
        while (read != -1) {
          dst.write(buffer, 0, read)
          read = src.read(buffer)
        }
        dst.flush()
      }
    }
  }

  private fun cacheFileForSignature(uriStr: String, size: Long, lastMod: Long): File {
    val uriPrefix = sha256Short(uriStr)
    val verHash = sha256Short("$size:$lastMod").take(8)
    return File(zipCacheDir, "uri_${uriPrefix}_$verHash.zip")
  }

  private fun removeStaleCachesForUri(uriStr: String) {
    val prefix = "uri_${sha256Short(uriStr)}_"
    zipCacheDir.listFiles()?.forEach { file ->
      if (file.name.startsWith(prefix) && file.absolutePath !in activeCachePaths) {
        runCatching { file.delete() }
      }
    }
  }

  private fun isNoSpaceError(e: Throwable): Boolean {
    val msg = e.message?.lowercase() ?: ""
    return msg.contains("enospc") ||
      msg.contains("no space left") ||
      msg.contains("disk full") ||
      msg.contains("insufficient")
  }

  companion object {
    private const val MAX_REUSABLE_CACHE_BYTES = 180L * 1024L * 1024L
    private const val SCAN_CACHE_TTL_MS = 20_000L
    private const val MAX_SCAN_RESULTS = 1_000
    private const val MAX_SCAN_DIRS = 1_500
    private const val MAX_SCAN_DEPTH = 6
    private const val MAX_SCAN_TIME_MS = 10_000L

    private val SKIP_DIR_NAMES =
      setOf(
        "__macosx",
        "thumbnails",
        ".thumbnails",
        "cache",
        "temp",
        "tmp",
        "lost+found",
        "trash",
        ".trash",
        "ringtones",
        "alarms",
        "notifications",
        "podcasts",
        "music",
        "audiobooks",
        "recordings",
        "movies",
        "obb",
      )

    fun cleanBookTitle(rawFileName: String): String {
      return rawFileName.removeSuffix(".zip").removeSuffix(".ZIP").ifBlank { rawFileName }
    }

    fun computeContentSignature(cleanTitle: String, sizeBytes: Long, lastModified: Long): String {
      val base = "${cleanTitle.trim().lowercase()}|$sizeBytes|$lastModified"
      return sha256Short(base)
    }

    fun sha256Short(value: String): String {
      val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
      return digest.take(12).joinToString("") { "%02x".format(it) }
    }
  }
}
