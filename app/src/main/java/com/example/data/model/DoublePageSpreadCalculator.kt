package com.example.data.model

/**
 * Pure spread calculation helper for double-page reading mode.
 * Handles single-page ZIPs, odd page counts, portrait fallback, and exact
 * position preservation when switching between reading modes.
 */
data class PageSpread(
  val firstPageIndex: Int,
  val secondPageIndex: Int? = null,
) {
  val isSingle: Boolean
    get() = secondPageIndex == null

  fun contains(pageIndex: Int): Boolean =
    firstPageIndex == pageIndex || secondPageIndex == pageIndex
}

object DoublePageSpreadCalculator {

  /**
   * Builds ordered spreads for [pageCount] pages.
   * When [isLandscape] is false, returns single-page spreads for comfortable portrait reading.
   * When [isLandscape] is true, pairs consecutive pages (`[0,1], [2,3], [4]`).
   * A single-page ZIP always yields `[[0]]`.
   */
  fun buildSpreads(
    pageCount: Int,
    isLandscape: Boolean,
  ): List<PageSpread> {
    if (pageCount <= 0) return emptyList()
    if (pageCount == 1 || !isLandscape) {
      return List(pageCount) { PageSpread(firstPageIndex = it) }
    }

    val spreads = mutableListOf<PageSpread>()
    var i = 0
    while (i < pageCount) {
      val second = if (i + 1 < pageCount) i + 1 else null
      spreads.add(PageSpread(firstPageIndex = i, secondPageIndex = second))
      i += 2
    }
    return spreads
  }

  /** Finds the spread index containing [pageIndex], clamped safely within bounds. */
  fun spreadIndexForPage(spreads: List<PageSpread>, pageIndex: Int): Int {
    if (spreads.isEmpty()) return 0
    val found = spreads.indexOfFirst { it.contains(pageIndex) }
    return if (found >= 0) found else 0
  }

  /** Returns the canonical logical page index for [spreadIndex]. */
  fun pageIndexForSpread(spreads: List<PageSpread>, spreadIndex: Int): Int {
    if (spreads.isEmpty()) return 0
    val safeIndex = spreadIndex.coerceIn(0, spreads.lastIndex)
    return spreads[safeIndex].firstPageIndex
  }
}
