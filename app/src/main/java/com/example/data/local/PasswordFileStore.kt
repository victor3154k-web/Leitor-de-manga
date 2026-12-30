package com.example.data.local

import android.content.Context
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class SavedPasswordEntry(
  val key: String,
  val displayName: String,
  val password: String,
)

/**
 * Persists ZIP passwords in a plain UTF-8 text file inside the app's private data folder:
 * `<app_data_dir>/files/senhas.txt` (excluded from Android cloud backup & device transfer).
 *
 * Line format: `<zipHashKey>|<escapedDisplayName>|<escapedPassword>`
 */
class PasswordFileStore(private val context: Context) {

  private val mutex = Mutex()

  private val passwordFile: File
    get() {
      val dir = context.filesDir
      if (!dir.exists()) dir.mkdirs()
      return File(dir, FILE_NAME)
    }

  val absolutePath: String
    get() = passwordFile.absolutePath

  suspend fun savePassword(bookUri: String, displayName: String, password: String) =
    withContext(Dispatchers.IO) {
      if (password.isEmpty()) return@withContext
      mutex.withLock {
        val key = sha256Short(bookUri)
        val entries = readEntriesInternal().filterNot { it.key == key }.toMutableList()
        // Most recent at the end so candidate lookup tries newest passwords first
        entries.add(SavedPasswordEntry(key = key, displayName = displayName, password = password))
        writeEntriesInternal(entries)
      }
    }

  /**
   * Returns candidate passwords for [bookUri]:
   * 1. The password saved specifically for this ZIP (if any).
   * 2. All other unique passwords saved previously (most recently used first).
   */
  suspend fun getCandidatePasswords(bookUri: String): List<String> =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val entries = readEntriesInternal()
        if (entries.isEmpty()) return@withLock emptyList()
        val key = sha256Short(bookUri)
        val result = LinkedHashSet<String>()
        entries.lastOrNull { it.key == key }?.let { result.add(it.password) }
        entries.asReversed().forEach { result.add(it.password) }
        result.toList()
      }
    }

  suspend fun getAllEntries(): List<SavedPasswordEntry> =
    withContext(Dispatchers.IO) {
      mutex.withLock { readEntriesInternal().asReversed() }
    }

  suspend fun getCount(): Int =
    withContext(Dispatchers.IO) {
      mutex.withLock { readEntriesInternal().size }
    }

  suspend fun removeEntry(key: String) =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val filtered = readEntriesInternal().filterNot { it.key == key }
        writeEntriesInternal(filtered)
      }
    }

  suspend fun clearAll() =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        runCatching {
          if (passwordFile.exists()) {
            passwordFile.delete()
          }
        }
      }
    }

  private fun readEntriesInternal(): List<SavedPasswordEntry> {
    val file = passwordFile
    if (!file.exists()) return emptyList()
    return runCatching {
      file.readLines(Charsets.UTF_8).mapNotNull { rawLine ->
        val line = rawLine.trimEnd('\r')
        if (line.isBlank() || line.startsWith("#")) return@mapNotNull null
        val parts = splitEscaped(line)
        if (parts.size < 3) return@mapNotNull null
        val key = parts[0]
        val name = unescape(parts[1])
        val pwd = unescape(parts[2])
        if (key.isBlank() || pwd.isEmpty()) null
        else SavedPasswordEntry(key = key, displayName = name, password = pwd)
      }
    }.getOrDefault(emptyList())
  }

  private fun writeEntriesInternal(entries: List<SavedPasswordEntry>) {
    val file = passwordFile
    val tmp = File(file.parentFile, "$FILE_NAME.tmp")
    val header = "# Leitor ZIP - Senhas guardadas localmente (pasta data)\n"
    val body =
      entries.joinToString("\n") { entry ->
        "${entry.key}|${escape(entry.displayName)}|${escape(entry.password)}"
      }
    val content = if (body.isEmpty()) header else "$header$body\n"
    tmp.writeText(content, Charsets.UTF_8)
    if (!tmp.renameTo(file)) {
      file.writeText(content, Charsets.UTF_8)
      runCatching { tmp.delete() }
    }
  }

  private fun escape(value: String): String =
    value
      .replace("\\", "\\\\")
      .replace("|", "\\|")
      .replace("\n", "\\n")
      .replace("\r", "\\r")

  private fun unescape(value: String): String {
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

  private fun splitEscaped(line: String): List<String> {
    val parts = mutableListOf<String>()
    val current = StringBuilder()
    var escaped = false
    for (c in line) {
      if (escaped) {
        current.append('\\').append(c)
        escaped = false
      } else if (c == '\\') {
        escaped = true
      } else if (c == '|' && parts.size < 2) {
        parts.add(current.toString())
        current.clear()
      } else {
        current.append(c)
      }
    }
    parts.add(current.toString())
    return parts
  }

  private fun sha256Short(value: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
    return digest.take(12).joinToString("") { "%02x".format(it) }
  }

  companion object {
    const val FILE_NAME = "senhas.txt"
  }
}
