package com.example

import com.example.data.local.PasswordImportParser
import com.example.data.local.SavedPasswordEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordImportParserTest {

  @Test
  fun parseAndPreview_supportsLegacyNamedAndPlainFormatsWithCommentsAndDedup() {
    val existing =
      listOf(
        SavedPasswordEntry(key = "abc123", displayName = "Volume 1", password = "senhaExistente"),
        SavedPasswordEntry(
          key = "def456",
          displayName = PasswordImportParser.GENERIC_IMPORTED_NAME,
          password = "plainDuplicada",
        ),
      )

    val input =
      """
      # Comentário ignorado
      
      abc123|Volume 1|senhaExistente
      deadbeef|Livro \| Especial|s3nha\|com\\barra\nfim
      Volume 2|novaSenha2
      novaSenhaSimples
      plainDuplicada
      novaSenhaSimples
      bad_key_with space|Nome|123
      NomeSemSenha|
      """.trimIndent()

    val preview =
      PasswordImportParser.parseAndPreview(
        rawBytes = input.toByteArray(Charsets.UTF_8),
        existingEntries = existing,
      )

    assertNull(preview.errorMessage)
    assertEquals(3, preview.newEntries.size)
    assertEquals(3, preview.duplicateCount)
    assertEquals(2, preview.invalidCount)

    assertEquals("Livro | Especial", preview.newEntries[0].displayName)
    assertEquals("s3nha|com\\barra\nfim", preview.newEntries[0].password)
    assertEquals("Volume 2", preview.newEntries[1].displayName)
    assertEquals("novaSenha2", preview.newEntries[1].password)
    assertEquals(PasswordImportParser.GENERIC_IMPORTED_NAME, preview.newEntries[2].displayName)
    assertEquals("novaSenhaSimples", preview.newEntries[2].password)
  }

  @Test
  fun parseAndPreview_rejectsInvalidUtf8Bytes() {
    val invalidUtf8 = byteArrayOf(0xC3.toByte(), 0x28.toByte(), 0xFF.toByte())
    val preview = PasswordImportParser.parseAndPreview(invalidUtf8, emptyList())
    assertNotNull(preview.errorMessage)
    assertTrue(preview.newEntries.isEmpty())
  }

  @Test
  fun parseAndPreview_rejectsOversizedPayload() {
    val oversized = ByteArray(PasswordImportParser.MAX_IMPORT_BYTES + 1) { 'a'.code.toByte() }
    val preview = PasswordImportParser.parseAndPreview(oversized, emptyList())
    assertNotNull(preview.errorMessage)
    assertTrue(preview.newEntries.isEmpty())
  }

  @Test
  fun parseAndPreview_stripsUtf8Bom() {
    val withBom = "\uFEFFminhaSenhaBom".toByteArray(Charsets.UTF_8)
    val preview = PasswordImportParser.parseAndPreview(withBom, emptyList())
    assertNull(preview.errorMessage)
    assertEquals(1, preview.newEntries.size)
    assertEquals("minhaSenhaBom", preview.newEntries[0].password)
  }
}
