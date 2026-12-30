package com.example.data.zip

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import com.example.data.model.ZipError
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.exception.ZipException
import net.lingala.zip4j.model.FileHeader

sealed interface PageLoadResult {
  data class Success(val bitmap: Bitmap) : PageLoadResult
  data class Failure(val error: ZipError) : PageLoadResult
}

/**
 * Owns a temporary cached copy of a ZIP file and decodes .webp pages on demand via zip4j.
 * Passwords live exclusively in memory as a CharArray and are zeroed out on [close].
 * The cached ZIP file is always deleted when [close] is called.
 */
class ZipBookSession(
  val bookUri: String,
  val displayName: String,
  private val cachedFile: File,
  private val zipFile: ZipFile,
  val pageHeaders: List<FileHeader>,
  val isEncrypted: Boolean,
  passwordChars: CharArray? = null,
) : Closeable {

  private val closed = AtomicBoolean(false)
  private val zipMutex = Mutex()
  private var activePassword: CharArray? = passwordChars?.copyOf()

  private val bitmapCache: LruCache<Int, Bitmap>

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

  fun getCachedPage(index: Int): Bitmap? {
    if (closed.get()) return null
    return synchronized(bitmapCache) { bitmapCache.get(index) }
  }

  /**
   * Attempts to unlock the encrypted ZIP using [candidatePassword].
   * Does not persist the password. Returns null on success or a [ZipError] on failure.
   */
  suspend fun verifyAndSetPassword(candidatePassword: CharArray): ZipError? =
    withContext(Dispatchers.IO) {
      if (closed.get()) return@withContext ZipError.FileNotAccessible
      zipMutex.withLock {
        val localCopy = candidatePassword.copyOf()
        try {
          zipFile.setPassword(localCopy)
          val probeHeader = pageHeaders.firstOrNull { it.isEncrypted } ?: pageHeaders.firstOrNull()
            ?: return@withLock ZipError.NoWebpImages

          val bytes = readEntryBytes(probeHeader)
          // Verify actual image header to avoid ZipCrypto 1/256 false-positive checks
          val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
          BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
          if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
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

      zipMutex.withLock {
        if (closed.get()) return@withLock PageLoadResult.Failure(ZipError.FileNotAccessible)
        synchronized(bitmapCache) { bitmapCache.get(index) }?.let { cached ->
          if (!cached.isRecycled) return@withLock PageLoadResult.Success(cached)
        }

        val header = pageHeaders[index]
        try {
          if (header.isEncrypted) {
            val pwd = activePassword
            if (pwd == null || pwd.isEmpty()) {
              return@withLock PageLoadResult.Failure(ZipError.WrongPassword)
            }
            zipFile.setPassword(pwd)
          }

          val bytes = readEntryBytes(header)
          val bitmap = decodeSampledBitmap(bytes, maxDimensionPx)
            ?: return@withLock PageLoadResult.Failure(
              if (header.isEncrypted) ZipError.WrongPassword else ZipError.CorruptedZip
            )

          if (!closed.get()) {
            synchronized(bitmapCache) { bitmapCache.put(index, bitmap) }
          }
          PageLoadResult.Success(bitmap)
        } catch (e: ZipException) {
          if (isWrongPasswordException(e)) {
            PageLoadResult.Failure(ZipError.WrongPassword)
          } else {
            PageLoadResult.Failure(ZipError.CorruptedZip)
          }
        } catch (e: IOException) {
          if (header.isEncrypted && isLikelyPasswordMessage(e.message)) {
            PageLoadResult.Failure(ZipError.WrongPassword)
          } else {
            PageLoadResult.Failure(ZipError.CorruptedZip)
          }
        } catch (_: OutOfMemoryError) {
          synchronized(bitmapCache) { bitmapCache.evictAll() }
          try {
            val fallbackBytes = readEntryBytes(header)
            val fallback = decodeSampledBitmap(fallbackBytes, 1280)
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
      val maxBytes = 80L * 1024L * 1024L
      while (read != -1) {
        total += read
        if (total > maxBytes) {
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
    activePassword?.fill('\u0000')
    activePassword = null
    synchronized(bitmapCache) { bitmapCache.evictAll() }
    try {
      zipFile.close()
    } catch (_: Exception) {
      // Ignored during cleanup
    }
    try {
      if (cachedFile.exists()) {
        cachedFile.delete()
      }
    } catch (_: Exception) {
      // Ignored during cleanup
    }
  }

  companion object {
    fun decodeSampledBitmap(bytes: ByteArray, maxDimensionPx: Int): Bitmap? {
      if (bytes.isEmpty()) return null
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
      val width = bounds.outWidth
      val height = bounds.outHeight
      if (width <= 0 || height <= 0) return null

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
