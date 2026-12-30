package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/**
 * Lightweight, thread-safe in-memory LRU cache for pre-decoded book cover thumbnails.
 * Modeled after VideoLibraryRepository's caching strategy:
 * - Bounded RAM budget (`maxMemory / 12`, 4–24 MB)
 * - Short-TTL negative cache so scrolling past missing/corrupt covers avoids repeated disk I/O
 * - Semaphore-throttled concurrent decodes + prepareToDraw() to keep RenderThread smooth
 */
object CoverBitmapCache {
  private const val FAILED_COVER_TTL_MS = 15_000L
  private const val MAX_FAILED_COVER_CACHE = 300
  private const val MAX_COVER_DIMENSION_PX = 720

  private val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
  private val cacheBudgetKb = (maxMemoryKb / 12).coerceIn(4 * 1024, 24 * 1024)

  // Limits simultaneous cold-start disk I/O + BitmapFactory bursts across visible grid items
  private val decodeSemaphore = Semaphore(permits = 3)

  private val failedCovers = ConcurrentHashMap<String, Long>()

  private val cache =
    object : LruCache<String, CachedCover>(cacheBudgetKb) {
      override fun sizeOf(key: String, value: CachedCover): Int = value.sizeKb
    }

  private class CachedCover(
    val imageBitmap: ImageBitmap,
    val lastModified: Long,
    val sizeKb: Int,
  )

  fun get(path: String): ImageBitmap? {
    val entry = synchronized(cache) { cache.get(path) } ?: return null
    return entry.imageBitmap
  }

  fun hasRecentFailure(path: String): Boolean {
    val failedAt = failedCovers[path] ?: return false
    if (System.currentTimeMillis() - failedAt < FAILED_COVER_TTL_MS) {
      return true
    }
    failedCovers.remove(path)
    return false
  }

  suspend fun decodeAndPut(path: String): ImageBitmap? {
    get(path)?.let { return it }
    if (hasRecentFailure(path)) return null
    return decodeSemaphore.withPermit {
      // Double-check after acquiring permit in case another card decoded the same cover
      get(path)?.let { return@withPermit it }
      if (hasRecentFailure(path)) return@withPermit null
      try {
        val file = File(path)
        if (!file.exists() || file.length() <= 0L) {
          recordFailure(path)
          return@withPermit null
        }
        val mod = file.lastModified()
        synchronized(cache) {
          val existing = cache.get(path)
          if (existing != null && existing.lastModified == mod) {
            return@withPermit existing.imageBitmap
          }
        }
        // Inspect bounds first so unexpectedly oversized covers never spike heap or GPU upload
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, boundsOpts)
        val sampleSize = computeInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, MAX_COVER_DIMENSION_PX)

        // Covers are opaque JPEGs; RGB_565 uses half the RAM & GPU texture bandwidth
        val opts =
          BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.RGB_565
            inSampleSize = sampleSize
          }
        val decoded = BitmapFactory.decodeFile(path, opts)
        if (decoded == null) {
          recordFailure(path)
          return@withPermit null
        }
        val finalBitmap = scaleDownAndRecycleIfNeeded(decoded, MAX_COVER_DIMENSION_PX)
        runCatching { finalBitmap.prepareToDraw() }
        val imageBitmap = finalBitmap.asImageBitmap()
        val sizeKb = (finalBitmap.byteCount / 1024).coerceAtLeast(1)
        failedCovers.remove(path)
        synchronized(cache) {
          cache.put(path, CachedCover(imageBitmap, mod, sizeKb))
        }
        imageBitmap
      } catch (_: Exception) {
        recordFailure(path)
        null
      }
    }
  }

  private fun recordFailure(path: String) {
    if (failedCovers.size >= MAX_FAILED_COVER_CACHE) {
      failedCovers.clear()
    }
    failedCovers[path] = System.currentTimeMillis()
  }

  private fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
    if (width <= 0 || height <= 0) return 1
    var sample = 1
    val largest = maxOf(width, height)
    while (largest / (sample * 2) >= maxDim) {
      sample *= 2
    }
    return sample
  }

  private fun scaleDownAndRecycleIfNeeded(source: Bitmap, maxDim: Int): Bitmap {
    val largest = maxOf(source.width, source.height)
    if (largest <= maxDim || largest <= 0) return source
    val scale = maxDim.toFloat() / largest.toFloat()
    val targetW = (source.width * scale).toInt().coerceAtLeast(1)
    val targetH = (source.height * scale).toInt().coerceAtLeast(1)
    val scaled = runCatching { Bitmap.createScaledBitmap(source, targetW, targetH, true) }.getOrNull()
      ?: return source
    if (scaled !== source) {
      source.recycle()
    }
    return scaled
  }

  fun evictAll() {
    failedCovers.clear()
    synchronized(cache) { cache.evictAll() }
  }

  fun trimHalf() {
    synchronized(cache) { cache.trimToSize(cache.maxSize() / 2) }
  }
}
