package com.example.data.zip

/**
 * Compares strings using natural numeric ordering so sequences like
 * "page_1.webp", "page_2.webp", "page_10.webp" and "ch1/2.webp" sort intuitively.
 */
object NaturalOrderComparator : Comparator<String> {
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
        // Tie-breaker: shorter raw representation first (e.g. "1" before "01")
        if (numA.length != numB.length) {
          return numA.length.compareTo(numB.length)
        }
      } else {
        // Normalize slashes for consistent subfolder ordering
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
   * Filters only real .webp entries, including inside subfolders,
   * while ignoring directories, __MACOSX folders, and AppleDouble resource forks (._*).
   */
  fun isValidWebpEntry(rawName: String, isDirectory: Boolean): Boolean {
    if (isDirectory) return false
    val normalized = rawName.replace('\\', '/')
    val segments = normalized.split('/')
    if (segments.any { it.equals("__MACOSX", ignoreCase = true) }) return false
    val fileName = segments.lastOrNull() ?: return false
    if (fileName.startsWith("._")) return false
    return fileName.endsWith(".webp", ignoreCase = true)
  }
}
