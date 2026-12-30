package com.example

import com.example.data.model.DoublePageSpreadCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingModeTest {

  @Test
  fun doublePageSpreads_portraitUsesSinglePages() {
    val spreads = DoublePageSpreadCalculator.buildSpreads(pageCount = 5, isLandscape = false)
    assertEquals(5, spreads.size)
    assertTrue(spreads.all { it.isSingle })
    assertEquals(3, DoublePageSpreadCalculator.spreadIndexForPage(spreads, 3))
    assertEquals(3, DoublePageSpreadCalculator.pageIndexForSpread(spreads, 3))
  }

  @Test
  fun doublePageSpreads_landscapeEvenCountPairsConsecutively() {
    val spreads = DoublePageSpreadCalculator.buildSpreads(pageCount = 4, isLandscape = true)
    assertEquals(2, spreads.size)
    assertEquals(0, spreads[0].firstPageIndex)
    assertEquals(1, spreads[0].secondPageIndex)
    assertEquals(2, spreads[1].firstPageIndex)
    assertEquals(3, spreads[1].secondPageIndex)
  }

  @Test
  fun doublePageSpreads_landscapeOddCountLeavesLastSingle() {
    val spreads = DoublePageSpreadCalculator.buildSpreads(pageCount = 5, isLandscape = true)
    assertEquals(3, spreads.size)
    assertEquals(0, spreads[0].firstPageIndex)
    assertEquals(1, spreads[0].secondPageIndex)
    assertEquals(2, spreads[1].firstPageIndex)
    assertEquals(3, spreads[1].secondPageIndex)
    assertEquals(4, spreads[2].firstPageIndex)
    assertNull(spreads[2].secondPageIndex)
  }

  @Test
  fun doublePageSpreads_singlePageAndEmptyBoundaries() {
    val empty = DoublePageSpreadCalculator.buildSpreads(pageCount = 0, isLandscape = true)
    assertTrue(empty.isEmpty())
    assertEquals(0, DoublePageSpreadCalculator.spreadIndexForPage(empty, 0))
    assertEquals(0, DoublePageSpreadCalculator.pageIndexForSpread(empty, 2))

    val single = DoublePageSpreadCalculator.buildSpreads(pageCount = 1, isLandscape = true)
    assertEquals(1, single.size)
    assertEquals(0, single[0].firstPageIndex)
    assertNull(single[0].secondPageIndex)
  }

  @Test
  fun positionPreservation_acrossOrientationChange() {
    val portrait = DoublePageSpreadCalculator.buildSpreads(pageCount = 10, isLandscape = false)
    val landscape = DoublePageSpreadCalculator.buildSpreads(pageCount = 10, isLandscape = true)

    val page = 5 // 6th page (0-indexed)
    val portraitSpread = DoublePageSpreadCalculator.spreadIndexForPage(portrait, page)
    assertEquals(5, portraitSpread)

    val landscapeSpread = DoublePageSpreadCalculator.spreadIndexForPage(landscape, page)
    assertEquals(2, landscapeSpread) // spread [4, 5]
    assertTrue(landscape[landscapeSpread].contains(page))

    val restoredPage = DoublePageSpreadCalculator.pageIndexForSpread(landscape, landscapeSpread)
    assertEquals(4, restoredPage)

    // Out-of-bounds spread clamping
    assertEquals(8, DoublePageSpreadCalculator.pageIndexForSpread(landscape, 999))
    assertEquals(0, DoublePageSpreadCalculator.pageIndexForSpread(landscape, -3))
  }
}
