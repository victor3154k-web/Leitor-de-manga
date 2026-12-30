package com.example.data.local

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.security.MessageDigest

data class ParsedImportPreview(
  val newEntries: List<SavedPasswordEntry>,
  val duplicateCount: Int,
  val invalidCount: Int,
  val errorMessage: String? = null,
)

/**
 * Pure Kotlin parser for importing and exporting ZIP password lists safely.
 *
 * Accepted line formats:
 * - Legacy app format: `<hashKey>|<escapedName>|<escapedPassword>`
 * - Simple named format: `<escapedName>|<escapedPassword>`
 * - Plain format: `<password>` (one password per line)
 *
 * Blank lines and `#` comments are ignored. Strict UTF-8 validation and max size cap apply.
 */
object PasswordImportParser {

  const val MAX_IMPORT_BYTES = 1024 * 1024 // 1 MB safety limit

  fun parseAndPreview(
    rawBytes: ByteArray,
    existingEntries: List<SavedPasswordEntry>,
  ): ParsedImportPreview {
    if (rawBytes.size > MAX_IMPORT_BYTES) {
      return ParsedImportPreview(
        newEntries = emptyList(),
        duplicateCount = 0,
        invalidCount = 0,
        errorMessage = "Ficheiro demasiado grande (máx. 1 MB).",
      )
    }
    if (rawBytes.isEmpty()) {
      return ParsedImportPreview(emptyList(), 0, 0)
    }

    val text =
      decodeStrictUtf8(rawBytes)
        ?: return ParsedImportPreview(
          newEntries = emptyList(),
          duplicateCount = 0,
          invalidCount = 0,
          errorMessage = "Codificação inválida. Use um ficheiro de texto UTF-8.",
        )

    // Remove UTF-8 BOM if present
    val cleaned = if (text.startsWith('\uFEFF')) text.substring(1) else text
    return parseTextAndPreview(cleaned, existingEntries)
  }

  fun parseTextAndPreview(
    text: String,
    existingEntries: List<SavedPasswordEntry>,
  ): ParsedImportPreview {
    val existingPairs =
      existingEntries.mapTo(mutableSetOf()) { it.displayName.trim().lowercase() to it.password }
    val existingPasswords = existingEntries.mapTo(mutableSetOf()) { it.password }

    val newEntries = mutableListOf<SavedPasswordEntry>()
    val seenInFile = mutableSetOf<Pair<String, String>>()
    var duplicateCount = 0
    var invalidCount = 0

    for (rawLine in text.lineSequence()) {
      val line = rawLine.trimEnd('\r')
      if (line.isBlank() || line.trimStart().startsWith("#")) continue

      if (line.length > 4096 || line.any { it.code in 0..8 || it.code in 11..12 || it.code in 14..31 }) {
        invalidCount++
        continue
      }

      val parsedEntry = parseSingleLine(line)
      if (parsedEntry == null) {
        invalidCount++
        continue
      }

      val normalizedKey = parsedEntry.displayName.trim().lowercase() to parsedEntry.password
      val isDuplicate =
        normalizedKey in existingPairs ||
          normalizedKey in seenInFile ||
          (parsedEntry.displayName == GENERIC_IMPORTED_NAME && parsedEntry.password in existingPasswords)

      if (isDuplicate) {
        duplicateCount++
      } else {
        seenInFile.add(normalizedKey)
        newEntries.add(parsedEntry)
      }
    }

    return ParsedImportPreview(
      newEntries = newEntries,
      duplicateCount = duplicateCount,
      invalidCount = invalidCount,
    )
  }

  fun serializeEntries(
    entries: List<SavedPasswordEntry>,
    headerComment: String = "# Leitor de Mangá - Lista de senhas (texto simples)",
  ): String {
    val body =
      entries.joinToString("\n") { entry ->
        "${entry.key}|${escape(entry.displayName)}|${escape(entry.password)}"
      }
    return if (body.isEmpty()) "$headerComment\n" else "$headerComment\n$body\n"
  }

  fun parseSerializedEntries(text: String): List<SavedPasswordEntry> {
    val result = mutableListOf<SavedPasswordEntry>()
    for (rawLine in text.lineSequence()) {
      val line = rawLine.trimEnd('\r')
      if (line.isBlank() || line.trimStart().startsWith("#")) continue
      parseSingleLine(line)?.let { result.add(it) }
    }
    return result
  }

  private fun parseSingleLine(line: String): SavedPasswordEntry? {
    val parts = splitEscaped(line, maxParts = 3)
    return when (parts.size) {
      3 -> {
        val key = parts[0].trim()
        val name = unescape(parts[1]).trim()
        val pwd = unescape(parts[2])
        if (pwd.isEmpty() || key.isEmpty() || key.contains(' ')) return null
        SavedPasswordEntry(
          key = key,
          displayName = name.ifBlank { GENERIC_IMPORTED_NAME },
          password = pwd,
        )
      }
      2 -> {
        val name = unescape(parts[0]).trim()
        val pwd = unescape(parts[1])
        if (pwd.isEmpty()) return null
        val display = name.ifBlank { GENERIC_IMPORTED_NAME }
        SavedPasswordEntry(
          key = computeKey("$display::$pwd"),
          displayName = display,
          password = pwd,
        )
      }
      1 -> {
        val pwd = unescape(parts[0]).trim()
        if (pwd.isEmpty()) return null
        SavedPasswordEntry(
          key = computeKey("plain::$pwd"),
          displayName = GENERIC_IMPORTED_NAME,
          password = pwd,
        )
      }
      else -> null
    }
  }

  fun decodeStrictUtf8(bytes: ByteArray): String? {
    return try {
      val decoder =
        Charsets.UTF_8.newDecoder()
          .onMalformedInput(CodingErrorAction.REPORT)
          .onUnmappableCharacter(CodingErrorAction.REPORT)
      decoder.decode(ByteBuffer.wrap(bytes)).toString()
    } catch (_: CharacterCodingException) {
      null
    }
  }

  fun escape(value: String): String =
    value
      .replace("\\", "\\\\")
      .replace("|", "\\|")
      .replace("\n", "\\n")
      .replace("\r", "\\r")

  fun unescape(value: String): String {
    val sb = StringBuilder(value.length)
    var i = 0
    while (i < value.length) {
      val c = value[i]
      if (c == '\\' && i + 1 < value.length) {
        when (value[i + 1]) {
          '\\' -> sb.append('\\')
          '|' -> sb.append('|')
          'n' -> sb.append('\n')
          'r' -> sb.append('\r')
          else -> sb.append(value[i + 1])
        }
        i += 2
      } else {
        sb.append(c)
        i++
      }
    }
    return sb.toString()
  }

  private fun splitEscaped(line: String, maxParts: Int): List<String> {
    val parts = mutableListOf<String>()
    val current = StringBuilder()
    var escaped = false
    for (c in line) {
      if (escaped) {
        current.append('\\').append(c)
        escaped = false
      } else if (c == '\\') {
        escaped = true
      } else if (c == '|' && parts.size < maxParts - 1) {
        parts.add(current.toString())
        current.clear()
      } else {
        current.append(c)
      }
    }
    if (escaped) current.append('\\')
    parts.add(current.toString())
    return parts
  }

  fun computeKey(value: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
    return digest.take(12).joinToString("") { "%02x".format(it) }
  }

  const val GENERIC_IMPORTED_NAME = "Senha importada"
}
