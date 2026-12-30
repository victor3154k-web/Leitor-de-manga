package com.example.data.zip

/**
 * Compares entry paths using natural numeric ordering so sequences like
 * "page_1.webp", "page_2.jpg", "page_10.png" and "cap2/10.avif" sort intuitively
 * while preserving internal subfolder hierarchy.
 */
object NaturalOrderComparator : Comparator<String> {

  val SUPPORTED_EXTENSIONS = setOf("webp", "jpg", "jpeg", "png", "avif")

  private val IGNORED_FILE_NAMES =
    setOf("thumbs.db", "desktop.ini", ".ds_store", "folder.jpg", "folder.png", "cover_thumb.jpg")

  private val IGNORED_SEGMENTS = setOf("__macosx", ".thumbnails")

  /** Minimum size in bytes to avoid treating empty/tiny auxiliary stubs as comic pages. */
  const val MIN_UNCOMPRESSED_BYTES = 128L

  override fun compare(a: String, b: String): Int {
    val lenA = a.length
    val lenB = b.length
    var i = 0
    var j = 0

    while (i < lenA && j < lenB) {
      val cA = a[i]
      val cB = b[j]

      if (cA.isDigit() && cB.isDigit()) {
        val startA = i
        while (i < lenA && a[i].isDigit()) i++
        val startB = j
        while (j < lenB && b[j].isDigit()) j++

        val numA = a.substring(startA, i)
        val numB = b.substring(startB, j)

        val trimmedA = numA.trimStart('0').ifEmpty { "0" }
        val trimmedB = numB.trimStart('0').ifEmpty { "0" }

        if (trimmedA.length != trimmedB.length) {
          return trimmedA.length.compareTo(trimmedB.length)
        }
        val digitCmp = trimmedA.compareTo(trimmedB)
        if (digitCmp != 0) {
          return digitCmp
        }
        if (numA.length != numB.length) {
          return numA.length.compareTo(numB.length)
        }
      } else {
        val normA = if (cA == '\\') '/' else cA.lowercaseChar()
        val normB = if (cB == '\\') '/' else cB.lowercaseChar()
        if (normA != normB) {
          return normA.compareTo(normB)
        }
        i++
        j++
      }
    }

    return (lenA - i).compareTo(lenB - j)
  }

  /**
   * Returns canonical image format label ("WEBP", "JPG", "PNG", "AVIF") or null if unsupported.
   */
  fun detectImageFormat(rawName: String): String? {
    val dotIdx = rawName.lastIndexOf('.')
    if (dotIdx < 0 || dotIdx == rawName.lastIndex) return null
    val ext = rawName.substring(dotIdx + 1).lowercase()
    return when (ext) {
      "webp" -> "WEBP"
      "jpg", "jpeg" -> "JPG"
      "png" -> "PNG"
      "avif" -> "AVIF"
      else -> null
    }
  }

  /**
   * Checks whether a ZIP entry is a valid comic/book page image (.webp, .jpg, .jpeg, .png, .avif),
   * excluding directories, __MACOSX folders, AppleDouble resource forks (._*), hidden files,
   * known thumbnail/metadata files, and tiny zero/stub entries.
   */
  fun isValidImageEntry(
    rawName: String,
    isDirectory: Boolean,
    uncompressedSize: Long = -1L,
  ): Boolean {
    if (isDirectory) return false
    if (uncompressedSize in 0L until MIN_UNCOMPRESSED_BYTES) return false

    val normalized = rawName.replace('\\', '/')
    val segments = normalized.split('/').filter { it.isNotEmpty() }
    if (segments.isEmpty()) return false

    if (segments.any { seg ->
        val lower = seg.lowercase()
        lower in IGNORED_SEGMENTS || lower.startsWith("._")
      }
    ) {
      return false
    }

    val fileName = segments.last()
    val lowerFile = fileName.lowercase()
    if (fileName.startsWith(".") || lowerFile in IGNORED_FILE_NAMES) return false
    if (lowerFile.startsWith("thumb_") && uncompressedSize in 0L..8_192L) return false

    return detectImageFormat(fileName) != null
  }

  /**
   * Backwards-compatible alias kept for callers/tests referencing WebP-only naming;
   * strictly checks `.webp` extension.
   */
  fun isValidWebpEntry(rawName: String, isDirectory: Boolean): Boolean {
    return isValidImageEntry(rawName, isDirectory) && detectImageFormat(rawName) == "WEBP"
  }

  /** Summarizes unique image formats across a list of entry names, e.g. "WEBP, JPG". */
  fun summarizeFormats(entryNames: List<String>): String {
    val formats = LinkedHashSet<String>()
    entryNames.forEach { name -> detectImageFormat(name)?.let { formats.add(it) } }
    return formats.joinToString(", ")
  }
}
