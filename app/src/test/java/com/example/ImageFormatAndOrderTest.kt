package com.example

import com.example.data.zip.NaturalOrderComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageFormatAndOrderTest {

  @Test
  fun detectImageFormat_supportsExpectedExtensions() {
    assertEquals("WEBP", NaturalOrderComparator.detectImageFormat("01.webp"))
    assertEquals("JPG", NaturalOrderComparator.detectImageFormat("folder/02.jpg"))
    assertEquals("JPG", NaturalOrderComparator.detectImageFormat("03.JPEG"))
    assertEquals("PNG", NaturalOrderComparator.detectImageFormat("cap1/04.png"))
    assertEquals("AVIF", NaturalOrderComparator.detectImageFormat("05.avif"))
    assertNull(NaturalOrderComparator.detectImageFormat("notes.txt"))
    assertNull(NaturalOrderComparator.detectImageFormat("cover.gif"))
    assertNull(NaturalOrderComparator.detectImageFormat("archive.pdf"))
  }

  @Test
  fun isValidImageEntry_filtersAuxHiddenMetadataAndTinyFiles() {
    assertTrue(NaturalOrderComparator.isValidImageEntry("001.webp", false, 4096))
    assertTrue(NaturalOrderComparator.isValidImageEntry("cap1/002.jpg", false, 2048))
    assertTrue(NaturalOrderComparator.isValidImageEntry("cap1/003.jpeg", false, 2048))
    assertTrue(NaturalOrderComparator.isValidImageEntry("cap1/004.png", false, 1024))
    assertTrue(NaturalOrderComparator.isValidImageEntry("cap1/005.avif", false, 1024))

    assertFalse(NaturalOrderComparator.isValidImageEntry("cap1/", true, 0))
    assertFalse(NaturalOrderComparator.isValidImageEntry("__MACOSX/001.jpg", false, 4096))
    assertFalse(NaturalOrderComparator.isValidImageEntry(".thumbnails/001.jpg", false, 4096))
    assertFalse(NaturalOrderComparator.isValidImageEntry("._001.png", false, 4096))
    assertFalse(NaturalOrderComparator.isValidImageEntry(".hidden.webp", false, 4096))
    assertFalse(NaturalOrderComparator.isValidImageEntry("folder/thumbs.db", false, 4096))
    assertFalse(NaturalOrderComparator.isValidImageEntry("desktop.ini", false, 4096))
    assertFalse(NaturalOrderComparator.isValidImageEntry(".DS_Store", false, 4096))
    assertFalse(NaturalOrderComparator.isValidImageEntry("folder.jpg", false, 4096))
    assertFalse(NaturalOrderComparator.isValidImageEntry("folder.png", false, 4096))
    assertFalse(NaturalOrderComparator.isValidImageEntry("thumb_01.jpg", false, 64))
    assertFalse(NaturalOrderComparator.isValidImageEntry("tiny.webp", false, 10))
    assertFalse(NaturalOrderComparator.isValidImageEntry("empty.jpg", false, 0))
  }

  @Test
  fun naturalOrder_mixedFormatsAndSubfolders() {
    val entries =
      listOf(
        "vol2/10.avif",
        "vol1/2.jpg",
        "vol1/10.png",
        "vol1/1.webp",
        "vol2/2.jpeg",
      )
    val sorted = entries.sortedWith(NaturalOrderComparator)
    assertEquals(
      listOf(
        "vol1/1.webp",
        "vol1/2.jpg",
        "vol1/10.png",
        "vol2/2.jpeg",
        "vol2/10.avif",
      ),
      sorted,
    )
  }

  @Test
  fun summarizeFormats_returnsUniqueOrderedFormatList() {
    val summary =
      NaturalOrderComparator.summarizeFormats(
        listOf("1.webp", "2.jpg", "3.jpeg", "4.png", "5.avif", "6.WEBP", "readme.txt")
      )
    assertEquals("WEBP, JPG, PNG, AVIF", summary)
  }
}
