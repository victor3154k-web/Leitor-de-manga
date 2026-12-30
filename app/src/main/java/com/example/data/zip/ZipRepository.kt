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
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.exception.ZipException
import net.lingala.zip4j.model.FileHeader

data class ZipInspectionMeta(
  val displayName: String,
  val fileSizeBytes: Long,
  val pageCount: Int,
  val isEncrypted: Boolean,
  val coverPath: String?,
  val matchedPassword: String? = null,
)

data class ScannedZipEntry(
  val uri: Uri,
  val displayName: String,
  val fileSizeBytes: Long,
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

  private val zipCacheDir: File
    get() = File(context.cacheDir, "zip_cache").apply { mkdirs() }

  private val coversDir: File
    get() = File(context.filesDir, "covers").apply { mkdirs() }

  /** Cleans up any leftover temp ZIP copies from previous crashed/killed sessions. */
  suspend fun cleanupTempZipCache() =
    withContext(Dispatchers.IO) {
      zipCacheDir.listFiles()?.forEach { file ->
        runCatching { file.delete() }
      }
    }

  suspend fun clearAllCaches() =
    withContext(Dispatchers.IO) {
      zipCacheDir.listFiles()?.forEach { runCatching { it.delete() } }
      coversDir.listFiles()?.forEach { runCatching { it.delete() } }
    }

  suspend fun getCacheSizeBytes(): Long =
    withContext(Dispatchers.IO) {
      val zipBytes = zipCacheDir.listFiles()?.sumOf { it.length() } ?: 0L
      val coverBytes = coversDir.listFiles()?.sumOf { it.length() } ?: 0L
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

  suspend fun queryDisplayNameAndSize(uri: Uri): Pair<String, Long>? =
    withContext(Dispatchers.IO) {
      if (uri.scheme == "file") {
        val path = uri.path ?: return@withContext null
        val file = File(path)
        if (!file.exists()) return@withContext null
        return@withContext file.name to file.length()
      }
      try {
        context.contentResolver
          .query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null,
          )
          ?.use { cursor ->
            if (!cursor.moveToFirst()) return@withContext null
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            val name =
              if (nameIdx >= 0 && !cursor.isNull(nameIdx)) cursor.getString(nameIdx)
              else uri.lastPathSegment?.substringAfterLast('/') ?: "livro.zip"
            val size =
              if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else -1L
            name to size
          }
      } catch (_: Exception) {
        null
      }
    }

  /**
   * Opens a ZIP into a temporary cache copy and tries [candidatePasswords] automatically
   * if encrypted so users only ever need to enter each password once.
   */
  suspend fun openZipSession(uri: Uri, candidatePasswords: List<String> = emptyList()): OpenZipResult =
    withContext(Dispatchers.IO) {
      val info = queryDisplayNameAndSize(uri)
        ?: return@withContext OpenZipResult.Failed(ZipError.FileNotAccessible)
      val (displayName, reportedSize) = info

      val usableSpace = runCatching { zipCacheDir.usableSpace }.getOrDefault(0L)
      val safetyMargin = 16L * 1024L * 1024L
      if (reportedSize > 0L && usableSpace > 0L && reportedSize + safetyMargin > usableSpace) {
        return@withContext OpenZipResult.Failed(ZipError.InsufficientSpace)
      }

      val tempFile = File(zipCacheDir, "book_${UUID.randomUUID()}.zip")
      try {
        copyUriToFile(uri, tempFile)
      } catch (e: IOException) {
        runCatching { tempFile.delete() }
        return@withContext if (isNoSpaceError(e)) {
          OpenZipResult.Failed(ZipError.InsufficientSpace)
        } else {
          OpenZipResult.Failed(ZipError.FileNotAccessible)
        }
      } catch (_: SecurityException) {
        runCatching { tempFile.delete() }
        return@withContext OpenZipResult.Failed(ZipError.FileNotAccessible)
      }

      if (!tempFile.exists() || tempFile.length() == 0L) {
        runCatching { tempFile.delete() }
        return@withContext OpenZipResult.Failed(ZipError.CorruptedZip)
      }

      val zipFile =
        try {
          ZipFile(tempFile)
        } catch (_: Exception) {
          runCatching { tempFile.delete() }
          return@withContext OpenZipResult.Failed(ZipError.CorruptedZip)
        }

      try {
        if (!zipFile.isValidZipFile) {
          runCatching { zipFile.close() }
          runCatching { tempFile.delete() }
          return@withContext OpenZipResult.Failed(ZipError.CorruptedZip)
        }

        val webpHeaders = extractSortedWebpHeaders(zipFile)
        if (webpHeaders.isEmpty()) {
          runCatching { zipFile.close() }
          runCatching { tempFile.delete() }
          return@withContext OpenZipResult.Failed(ZipError.NoWebpImages)
        }

        val isEncrypted = zipFile.isEncrypted || webpHeaders.any { it.isEncrypted }
        val session =
          ZipBookSession(
            bookUri = uri.toString(),
            displayName = cleanBookTitle(displayName),
            cachedFile = tempFile,
            zipFile = zipFile,
            pageHeaders = webpHeaders,
            isEncrypted = isEncrypted,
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
          val coverPath = generateAndSaveCover(uri.toString(), zipFile, webpHeaders.first())
          OpenZipResult.Ready(session, coverPath)
        }
      } catch (_: ZipException) {
        runCatching { zipFile.close() }
        runCatching { tempFile.delete() }
        OpenZipResult.Failed(ZipError.CorruptedZip)
      } catch (_: Exception) {
        runCatching { zipFile.close() }
        runCatching { tempFile.delete() }
        OpenZipResult.Failed(ZipError.CorruptedZip)
      }
    }

  /**
   * Scans a discovered ZIP (from a SAF folder or library) to verify it contains .webp images,
   * automatically tries [candidatePasswords] if encrypted, and creates a thumbnail from the
   * first .webp image inside the ZIP. Immediately deletes the temporary cache copy afterward.
   */
  suspend fun inspectZipMetadata(
    uri: Uri,
    fallbackName: String,
    sizeHint: Long,
    candidatePasswords: List<String> = emptyList(),
  ): ZipInspectionMeta? =
    withContext(Dispatchers.IO) {
      val info = queryDisplayNameAndSize(uri)
      val rawName = info?.first ?: fallbackName
      val size = info?.second?.takeIf { it > 0L } ?: sizeHint.coerceAtLeast(0L)

      val usableSpace = runCatching { zipCacheDir.usableSpace }.getOrDefault(0L)
      val maxScanCopySize = 180L * 1024L * 1024L
      if (size > maxScanCopySize) {
        return@withContext null
      }
      if (size > 0L && usableSpace > 0L && size + (24L * 1024L * 1024L) > usableSpace) {
        return@withContext null
      }

      val tempFile = File(zipCacheDir, "scan_${UUID.randomUUID()}.zip")
      try {
        copyUriToFile(uri, tempFile)
        val zipFile = ZipFile(tempFile)
        zipFile.use { zf ->
          if (!zf.isValidZipFile) return@withContext null
          val webpHeaders = extractSortedWebpHeaders(zf)
          if (webpHeaders.isEmpty()) return@withContext null

          val isEncrypted = zf.isEncrypted || webpHeaders.any { it.isEncrypted }
          var matchedPassword: String? = null
          val coverPath =
            if (!isEncrypted) {
              generateAndSaveCover(uri.toString(), zf, webpHeaders.first())
            } else {
              // Automatically try saved passwords so thumbnails generate for unlocked ZIPs too
              var generatedCover: String? = null
              for (candidate in candidatePasswords) {
                val chars = candidate.toCharArray()
                val attempt = tryGenerateEncryptedCover(uri.toString(), zf, webpHeaders.first(), chars)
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
            displayName = cleanBookTitle(rawName),
            fileSizeBytes = if (size > 0L) size else tempFile.length(),
            pageCount = webpHeaders.size,
            isEncrypted = isEncrypted,
            coverPath = coverPath,
            matchedPassword = matchedPassword,
          )
        }
      } catch (_: Exception) {
        null
      } finally {
        runCatching { if (tempFile.exists()) tempFile.delete() }
      }
    }

  /**
   * Walks external device storage (when all-files access is granted) to find every .zip file,
   * automatically skipping protected system folders (Android/data, Android/obb), hidden dot folders,
   * and __MACOSX metadata directories.
   */
  suspend fun scanAllDeviceZips(): List<ScannedZipEntry> =
    withContext(Dispatchers.IO) {
      val root = Environment.getExternalStorageDirectory()
      if (!root.exists() || !root.canRead()) return@withContext emptyList()

      val results = mutableListOf<ScannedZipEntry>()
      val queue = ArrayDeque<Pair<File, Int>>()
      queue.add(root to 0)
      val visitedPaths = mutableSetOf<String>()

      while (queue.isNotEmpty() && results.size < 1000) {
        val (dir, depth) = queue.removeFirst()
        val canonical = runCatching { dir.canonicalPath }.getOrElse { dir.absolutePath }
        if (!visitedPaths.add(canonical) || depth > 8) continue

        val children = dir.listFiles() ?: continue
        for (child in children) {
          val name = child.name
          if (child.isDirectory) {
            if (name.startsWith(".") || name.equals("__MACOSX", ignoreCase = true)) continue
            if (
              name.equals("Android", ignoreCase = true) && depth == 0
            ) {
              // Skip Android/data, Android/obb; only scan Android/media if accessible
              val mediaDir = File(child, "media")
              if (mediaDir.exists() && mediaDir.isDirectory && mediaDir.canRead()) {
                queue.add(mediaDir to (depth + 2))
              }
              continue
            }
            queue.add(child to (depth + 1))
          } else if (child.isFile && name.endsWith(".zip", ignoreCase = true)) {
            val parent = child.parentFile
            results.add(
              ScannedZipEntry(
                uri = Uri.fromFile(child),
                displayName = name,
                fileSizeBytes = child.length(),
                parentFolderUri = parent?.let { Uri.fromFile(it).toString() },
                parentFolderName =
                  if (parent == null || parent == root) "Armazenamento interno"
                  else parent.name.ifBlank { "Pasta" },
              )
            )
          }
        }
      }
      results
    }

  /**
   * Scans a SAF directory tree recursively (up to depth 4) using DocumentsContract queries.
   */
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

            while (cursor.moveToNext()) {
              val childId = if (idIdx >= 0) cursor.getString(idIdx) ?: continue else continue
              val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "" else ""
              val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) ?: "" else ""
              val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else 0L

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
                results.add(ScannedZipEntry(childUri, name.ifBlank { "livro.zip" }, size))
              }
            }
          }
        } catch (_: Exception) {
          // Continue scanning other directories even if one fails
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

  private fun extractSortedWebpHeaders(zipFile: ZipFile): List<FileHeader> {
    return zipFile.fileHeaders
      .filter { NaturalOrderComparator.isValidWebpEntry(it.fileName, it.isDirectory) }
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

  private fun isNoSpaceError(e: Throwable): Boolean {
    val msg = e.message?.lowercase() ?: ""
    return msg.contains("enospc") ||
      msg.contains("no space left") ||
      msg.contains("disk full") ||
      msg.contains("insufficient")
  }

  private fun sha256Short(value: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
    return digest.take(12).joinToString("") { "%02x".format(it) }
  }

  companion object {
    fun cleanBookTitle(rawFileName: String): String {
      return rawFileName.removeSuffix(".zip").removeSuffix(".ZIP").ifBlank { rawFileName }
    }
  }
}
