package com.example

import com.example.data.zip.NaturalOrderComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NaturalOrderComparatorTest {

  @Test
  fun naturalNumericOrder_sortsNumbersNumerically() {
    val entries =
      listOf(
        "pagina_10.webp",
        "pagina_2.webp",
        "pagina_1.webp",
        "pagina_20.webp",
        "pagina_3.webp",
        "pagina_11.webp",
      )
    val sorted = entries.sortedWith(NaturalOrderComparator)
    assertEquals(
      listOf(
        "pagina_1.webp",
        "pagina_2.webp",
        "pagina_3.webp",
        "pagina_10.webp",
        "pagina_11.webp",
        "pagina_20.webp",
      ),
      sorted,
    )
  }

  @Test
  fun naturalNumericOrder_sortsSubfoldersProperly() {
    val entries =
      listOf(
        "cap10/1.webp",
        "cap2/10.webp",
        "cap2/2.webp",
        "cap1/1.webp",
      )
    val sorted = entries.sortedWith(NaturalOrderComparator)
    assertEquals(
      listOf(
        "cap1/1.webp",
        "cap2/2.webp",
        "cap2/10.webp",
        "cap10/1.webp",
      ),
      sorted,
    )
  }

  @Test
  fun isValidWebpEntry_filtersMacosxDirectoriesAndNonWebp() {
    assertTrue(NaturalOrderComparator.isValidWebpEntry("001.webp", false))
    assertTrue(NaturalOrderComparator.isValidWebpEntry("sub/002.WEBP", false))
    assertTrue(NaturalOrderComparator.isValidWebpEntry("a\\b\\3.WebP", false))

    assertFalse(NaturalOrderComparator.isValidWebpEntry("sub/", true))
    assertFalse(NaturalOrderComparator.isValidWebpEntry("__MACOSX/001.webp", false))
    assertFalse(NaturalOrderComparator.isValidWebpEntry("folder/__MACOSX/._001.webp", false))
    assertFalse(NaturalOrderComparator.isValidWebpEntry("._001.webp", false))
    assertFalse(NaturalOrderComparator.isValidWebpEntry("001.jpg", false))
    assertFalse(NaturalOrderComparator.isValidWebpEntry("001.png", false))
    assertFalse(NaturalOrderComparator.isValidWebpEntry("readme.txt", false))
  }
}
