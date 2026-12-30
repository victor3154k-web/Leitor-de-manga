package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * Lightweight, thread-safe in-memory LRU cache for pre-decoded book cover thumbnails.
 * Eliminates repeated disk reads, decoding jank, and blank-frame flicker when scrolling
 * or switching tabs between Biblioteca, Pastas, and Favoritos.
 */
object CoverBitmapCache {
  private val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
  private val cacheBudgetKb = (maxMemoryKb / 12).coerceIn(4 * 1024, 24 * 1024)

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

  fun decodeAndPut(path: String): ImageBitmap? {
    return try {
      val file = File(path)
      if (!file.exists() || file.length() <= 0L) return null
      val mod = file.lastModified()
      synchronized(cache) {
        val existing = cache.get(path)
        if (existing != null && existing.lastModified == mod) {
          return existing.imageBitmap
        }
      }
      // Covers are opaque JPEGs; RGB_565 uses half the RAM & GPU texture bandwidth
      val opts =
        BitmapFactory.Options().apply {
          inPreferredConfig = Bitmap.Config.RGB_565
        }
      val decoded = BitmapFactory.decodeFile(path, opts) ?: return null
      val imageBitmap = decoded.asImageBitmap()
      val sizeKb = (decoded.byteCount / 1024).coerceAtLeast(1)
      synchronized(cache) {
        cache.put(path, CachedCover(imageBitmap, mod, sizeKb))
      }
      imageBitmap
    } catch (_: Exception) {
      null
    }
  }

  fun evictAll() {
    synchronized(cache) { cache.evictAll() }
  }

  fun trimHalf() {
    synchronized(cache) { cache.trimToSize(cache.maxSize() / 2) }
  }
}
