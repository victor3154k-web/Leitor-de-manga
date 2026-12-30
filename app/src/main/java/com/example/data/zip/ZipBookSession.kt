package com.example.data.zip

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.util.LruCache
import com.example.data.model.ZipError
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.exception.ZipException
import net.lingala.zip4j.model.FileHeader

sealed interface PageLoadResult {
  data class Success(val bitmap: Bitmap) : PageLoadResult
  data class Failure(val error: ZipError) : PageLoadResult
}

/**
 * Owns a single opened ZIP archive (either direct local file with zero copy, or a
 * signature-keyed cached copy of a content:// URI) and decodes multi-format image
 * pages (.webp, .jpg, .jpeg, .png, .avif) on demand via zip4j.
 *
 * Uses bounded memory LRU caching, a decode semaphore to avoid OOM from parallel
 * huge decodes, and cancelable prefetch jobs.
 */
class ZipBookSession(
  val bookUri: String,
  val displayName: String,
  private val backingFile: File,
  private val zipFile: ZipFile,
  val pageHeaders: List<FileHeader>,
  val isEncrypted: Boolean,
  val fileSizeBytes: Long = backingFile.length(),
  val lastModified: Long = 0L,
  val contentSignature: String? = null,
  private val deleteBackingFileOnClose: Boolean = true,
  private val onCloseReleased: ((File) -> Unit)? = null,
  passwordChars: CharArray? = null,
) : Closeable {

  private val closed = AtomicBoolean(false)
  private val zipMutex = Mutex()
  private var activePassword: CharArray? = passwordChars?.copyOf()
  private val prefetchJobs = ConcurrentHashMap<Int, Job>()

  private val bitmapCache: LruCache<Int, Bitmap>

  val imageFormatsSummary: String =
    NaturalOrderComparator.summarizeFormats(pageHeaders.map { it.fileName })

  init {
    val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
    val cacheSizeKb = (maxMemoryKb / 8).coerceIn(8 * 1024, 40 * 1024)
    bitmapCache =
      object : LruCache<Int, Bitmap>(cacheSizeKb) {
        override fun sizeOf(key: Int, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
      }
  }

  val pageCount: Int
    get() = pageHeaders.size

  fun isClosed(): Boolean = closed.get()

  fun getCachedPage(index: Int): Bitmap? {
    if (closed.get()) return null
    return synchronized(bitmapCache) { bitmapCache.get(index) }
  }

  fun cancelPrefetchOutside(keepRange: IntRange) {
    val iter = prefetchJobs.entries.iterator()
    while (iter.hasNext()) {
      val (page, job) = iter.next()
      if (page !in keepRange) {
        job.cancel()
        iter.remove()
      }
    }
  }

  fun prefetchPages(scope: CoroutineScope, centerPage: Int, radius: Int = 1) {
    if (closed.get() || pageHeaders.isEmpty()) return
    val start = (centerPage - radius).coerceAtLeast(0)
    val end = (centerPage + radius).coerceAtMost(pageHeaders.lastIndex)
    cancelPrefetchOutside(start..end)

    for (page in start..end) {
      if (page == centerPage) continue
      if (getCachedPage(page) != null) continue
      if (prefetchJobs[page]?.isActive == true) continue
      val job =
        scope.launch(Dispatchers.IO) {
          loadPage(page)
        }
      prefetchJobs[page] = job
    }
  }

  fun trimMemory() {
    synchronized(bitmapCache) {
      bitmapCache.trimToSize(bitmapCache.maxSize() / 2)
    }
  }

  /**
   * Attempts to unlock the encrypted ZIP using [candidatePassword].
   * Keeps the password solely in memory as a CharArray and zeros it on [close].
   */
  suspend fun verifyAndSetPassword(candidatePassword: CharArray): ZipError? =
    withContext(Dispatchers.IO) {
      if (closed.get()) return@withContext ZipError.FileNotAccessible
      zipMutex.withLock {
        val localCopy = candidatePassword.copyOf()
        try {
          zipFile.setPassword(localCopy)
          val probeHeader = pageHeaders.firstOrNull { it.isEncrypted } ?: pageHeaders.firstOrNull()
            ?: return@withLock ZipError.NoSupportedImages

          val format = NaturalOrderComparator.detectImageFormat(probeHeader.fileName)
          val bytes = readEntryBytes(probeHeader)
          if (bytes.isEmpty()) {
            localCopy.fill('\u0000')
            return@withLock ZipError.WrongPassword
          }

          // Check image signature/bounds to catch ZipCrypto 1/256 false positives
          val isValid = hasValidImageHeader(bytes, format)
          if (!isValid) {
            localCopy.fill('\u0000')
            return@withLock ZipError.WrongPassword
          }

          activePassword?.fill('\u0000')
          activePassword = localCopy
          null
        } catch (e: ZipException) {
          localCopy.fill('\u0000')
          if (isWrongPasswordException(e)) {
            ZipError.WrongPassword
          } else {
            ZipError.CorruptedZip
          }
        } catch (e: IOException) {
          localCopy.fill('\u0000')
          if (isLikelyPasswordMessage(e.message)) {
            ZipError.WrongPassword
          } else {
            ZipError.CorruptedZip
          }
        } catch (_: OutOfMemoryError) {
          localCopy.fill('\u0000')
          ZipError.Unexpected("Memória insuficiente para descodificar a página.")
        }
      }
    }

  suspend fun extractFirstPageThumbnail(maxDimensionPx: Int = 420): Bitmap? =
    withContext(Dispatchers.IO) {
      if (closed.get()) return@withContext null
      decodeSemaphore.withPermit {
        zipMutex.withLock {
          if (closed.get()) return@withLock null
          val firstHeader = pageHeaders.firstOrNull() ?: return@withLock null
          try {
            if (firstHeader.isEncrypted) {
              val pwd = activePassword
              if (pwd == null || pwd.isEmpty()) return@withLock null
              zipFile.setPassword(pwd)
            }
            val bytes = readEntryBytes(firstHeader)
            decodeSampledBitmap(bytes, maxDimensionPx)
          } catch (_: Exception) {
            null
          }
        }
      }
    }

  suspend fun loadPage(index: Int, maxDimensionPx: Int = 2048): PageLoadResult =
    withContext(Dispatchers.IO) {
      if (closed.get()) return@withContext PageLoadResult.Failure(ZipError.FileNotAccessible)
      if (index !in pageHeaders.indices) {
        return@withContext PageLoadResult.Failure(ZipError.Unexpected("Página inválida."))
      }

      synchronized(bitmapCache) { bitmapCache.get(index) }?.let { cached ->
        if (!cached.isRecycled) {
          return@withContext PageLoadResult.Success(cached)
        }
      }

      decodeSemaphore.withPermit {
        if (closed.get()) return@withPermit PageLoadResult.Failure(ZipError.FileNotAccessible)
        val header = pageHeaders[index]
        val format = NaturalOrderComparator.detectImageFormat(header.fileName) ?: "DESCONHECIDO"

        val bytes =
          zipMutex.withLock {
            if (closed.get()) return@withLock null
            synchronized(bitmapCache) { bitmapCache.get(index) }?.let { cached ->
              if (!cached.isRecycled) return@withPermit PageLoadResult.Success(cached)
            }

            try {
              if (header.isEncrypted) {
                val pwd = activePassword
                if (pwd == null || pwd.isEmpty()) {
                  return@withPermit PageLoadResult.Failure(ZipError.WrongPassword)
                }
                zipFile.setPassword(pwd)
              }
              readEntryBytes(header)
            } catch (e: ZipException) {
              return@withPermit PageLoadResult.Failure(
                if (isWrongPasswordException(e)) ZipError.WrongPassword else ZipError.CorruptedZip
              )
            } catch (e: IOException) {
              return@withPermit PageLoadResult.Failure(
                if (header.isEncrypted && isLikelyPasswordMessage(e.message)) ZipError.WrongPassword
                else ZipError.CorruptedZip
              )
            }
          } ?: return@withPermit PageLoadResult.Failure(ZipError.FileNotAccessible)

        try {
          if (format == "AVIF" && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return@withPermit PageLoadResult.Failure(ZipError.UnsupportedFormat("AVIF"))
          }
          val bitmap =
            decodeSampledBitmap(bytes, maxDimensionPx)
              ?: return@withPermit PageLoadResult.Failure(
                when {
                  format == "AVIF" -> ZipError.UnsupportedFormat("AVIF")
                  header.isEncrypted -> ZipError.WrongPassword
                  else -> ZipError.UnsupportedFormat(format)
                }
              )

          if (!closed.get()) {
            synchronized(bitmapCache) { bitmapCache.put(index, bitmap) }
          }
          PageLoadResult.Success(bitmap)
        } catch (_: OutOfMemoryError) {
          synchronized(bitmapCache) { bitmapCache.evictAll() }
          try {
            val fallback = decodeSampledBitmap(bytes, 1280)
            if (fallback != null) {
              PageLoadResult.Success(fallback)
            } else {
              PageLoadResult.Failure(ZipError.Unexpected("Memória insuficiente para mostrar a página."))
            }
          } catch (_: Throwable) {
            PageLoadResult.Failure(ZipError.Unexpected("Memória insuficiente para mostrar a página."))
          }
        }
      }
    }

  private fun readEntryBytes(header: FileHeader): ByteArray {
    if (header.uncompressedSize > MAX_UNCOMPRESSED_ENTRY_BYTES) {
      throw IOException("Imagem demasiado grande para abrir em memória.")
    }
    val estimatedSize =
      if (header.uncompressedSize in 1..(64L * 1024L * 1024L)) {
        header.uncompressedSize.toInt()
      } else {
        64 * 1024
      }
    return zipFile.getInputStream(header).use { input ->
      val output = ByteArrayOutputStream(estimatedSize)
      val buffer = ByteArray(16 * 1024)
      var read = input.read(buffer)
      var total = 0L
      while (read != -1) {
        total += read
        if (total > MAX_UNCOMPRESSED_ENTRY_BYTES) {
          throw IOException("Imagem demasiado grande para abrir em memória.")
        }
        output.write(buffer, 0, read)
        read = input.read(buffer)
      }
      output.toByteArray()
    }
  }

  override fun close() {
    if (!closed.compareAndSet(false, true)) return
    prefetchJobs.values.forEach { it.cancel() }
    prefetchJobs.clear()
    activePassword?.fill('\u0000')
    activePassword = null
    synchronized(bitmapCache) { bitmapCache.evictAll() }
    try {
      zipFile.close()
    } catch (_: Exception) {
      // Ignored during cleanup
    }
    onCloseReleased?.invoke(backingFile)
    if (deleteBackingFileOnClose) {
      try {
        if (backingFile.exists()) {
          backingFile.delete()
        }
      } catch (_: Exception) {
        // Ignored during cleanup
      }
    }
  }

  companion object {
    const val MAX_UNCOMPRESSED_ENTRY_BYTES = 80L * 1024L * 1024L

    /** Caps simultaneous heavy image decodes across the app to prevent OOM spikes. */
    private val decodeSemaphore = Semaphore(permits = 2)

    fun hasValidImageHeader(bytes: ByteArray, format: String?): Boolean {
      if (bytes.size < 12) return false
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
      if (bounds.outWidth > 0 && bounds.outHeight > 0) return true

      // Fallback magic-byte check for AVIF on older API levels where BitmapFactory can't decode
      if (format == "AVIF" && bytes.size >= 12) {
        val box = String(bytes, 4, 8, Charsets.US_ASCII)
        return box == "ftypavif" || box == "ftypavis" || box == "ftypmif1"
      }
      return false
    }

    fun decodeSampledBitmap(bytes: ByteArray, maxDimensionPx: Int): Bitmap? {
      if (bytes.isEmpty()) return null
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
      val width = bounds.outWidth
      val height = bounds.outHeight

      if (width > 0 && height > 0) {
        var sampleSize = 1
        val largest = maxOf(width, height)
        while (largest / (sampleSize * 2) >= maxDimensionPx) {
          sampleSize *= 2
        }
        val opts =
          BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
          }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
      }

      // Use ImageDecoder on API 31+ for AVIF or tricky formats that BitmapFactory bounds missed
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        return runCatching {
          val source = ImageDecoder.createSource(ByteBuffer.wrap(bytes))
          ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val w = info.size.width
            val h = info.size.height
            val largest = maxOf(w, h)
            if (largest > maxDimensionPx && largest > 0) {
              val ratio = maxDimensionPx.toFloat() / largest.toFloat()
              decoder.setTargetSize((w * ratio).toInt().coerceAtLeast(1), (h * ratio).toInt().coerceAtLeast(1))
            }
          }
        }.getOrNull()
      }

      return null
    }

    fun isWrongPasswordException(e: ZipException): Boolean {
      if (e.type == ZipException.Type.WRONG_PASSWORD) return true
      return isLikelyPasswordMessage(e.message)
    }

    private fun isLikelyPasswordMessage(message: String?): Boolean {
      if (message == null) return false
      val lower = message.lowercase()
      return lower.contains("wrong password") ||
        lower.contains("password") ||
        lower.contains("checksum") ||
        lower.contains("wrong crc") ||
        lower.contains("mac") ||
        lower.contains("decrypt") ||
        lower.contains("authentication")
    }
  }
}
