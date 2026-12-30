package com.example.data.local

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.example.data.model.PasswordStorageMode
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class PasswordStoreStatus(
  val mode: PasswordStorageMode,
  val entryCount: Int,
  val publicTreeUri: String?,
  val publicFileName: String,
  val legacyFileCount: Int,
  val warningMessage: String? = null,
)

data class PasswordStoreSnapshot(
  val entries: List<SavedPasswordEntry>,
  val status: PasswordStoreStatus,
)

/**
 * Coordinates password storage across:
 * 1. Protected mode (default): encrypted at rest via Android Keystore AES-256-GCM.
 * 2. Public plaintext file mode (opt-in with explicit confirmation): plain UTF-8 text file
 *    stored inside a user-selected SAF folder (`DocumentFile`), never using direct paths.
 * 3. Legacy compatibility: detects existing private `files/senhas.txt` without deleting or
 *    overwriting it until the user explicitly chooses to migrate.
 *
 * Never logs or includes password contents in error messages.
 */
class PasswordManager(
  private val context: Context,
  private val settingsStore: SettingsDataStore,
  private val crypto: KeystoreCrypto = KeystoreCrypto(),
) {
  private val mutex = Mutex()

  private val protectedFile: File
    get() {
      val dir = context.filesDir.apply { if (!exists()) mkdirs() }
      return File(dir, PROTECTED_FILE_NAME)
    }

  private val legacyFile: File
    get() = File(context.filesDir, PasswordFileStore.FILE_NAME)

  @Volatile var lastWarningMessage: String? = null
    private set

  private var cachedKey: String? = null
  private var cachedEntries: List<SavedPasswordEntry>? = null

  private fun cacheKeyFor(
    mode: PasswordStorageMode,
    publicTreeUri: String?,
    publicFileName: String,
  ): String = "${mode.name}|${publicTreeUri.orEmpty()}|$publicFileName"

  private fun invalidateCache() {
    cachedKey = null
    cachedEntries = null
  }

  private fun readEntriesCached(
    mode: PasswordStorageMode,
    publicTreeUri: String?,
    publicFileName: String,
  ): List<SavedPasswordEntry> {
    val key = cacheKeyFor(mode, publicTreeUri, publicFileName)
    val existing = cachedEntries
    if (cachedKey == key && existing != null) return existing
    val loaded = readEntriesForMode(mode, publicTreeUri, publicFileName)
    if (lastWarningMessage == null) {
      cachedKey = key
      cachedEntries = loaded
    } else {
      invalidateCache()
    }
    return loaded
  }

  suspend fun getSnapshot(): PasswordStoreSnapshot =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val settings = settingsStore.settingsFlow.first()
        val raw =
          readEntriesCached(
            settings.passwordStorageMode,
            settings.publicPasswordTreeUri,
            settings.publicPasswordFileName,
          )
        val entries = raw.asReversed()
        val legacyCount = if (settings.legacyMigrationDismissed) 0 else countLegacyEntries()
        PasswordStoreSnapshot(
          entries = entries,
          status =
            PasswordStoreStatus(
              mode = settings.passwordStorageMode,
              entryCount = entries.size,
              publicTreeUri = settings.publicPasswordTreeUri,
              publicFileName = settings.publicPasswordFileName,
              legacyFileCount = legacyCount,
              warningMessage = lastWarningMessage,
            ),
        )
      }
    }

  suspend fun getStatus(): PasswordStoreStatus = getSnapshot().status

  suspend fun getAllEntries(): List<SavedPasswordEntry> =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val settings = settingsStore.settingsFlow.first()
        readEntriesForMode(settings.passwordStorageMode, settings.publicPasswordTreeUri, settings.publicPasswordFileName)
          .also { loaded ->
            if (lastWarningMessage == null) {
              cachedKey =
                cacheKeyFor(
                  settings.passwordStorageMode,
                  settings.publicPasswordTreeUri,
                  settings.publicPasswordFileName,
                )
              cachedEntries = loaded
            } else {
              invalidateCache()
            }
          }
          .asReversed()
      }
    }

  suspend fun getCandidatePasswords(bookUri: String): List<String> =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val settings = settingsStore.settingsFlow.first()
        val entries =
          readEntriesCached(
            settings.passwordStorageMode,
            settings.publicPasswordTreeUri,
            settings.publicPasswordFileName,
          )
        val combined = LinkedHashSet<String>()
        val targetKey = PasswordImportParser.computeKey(bookUri)

        entries.lastOrNull { it.key == targetKey }?.let { combined.add(it.password) }
        entries.asReversed().forEach { combined.add(it.password) }

        // Also check legacy file read-only so old passwords still unlock before user migrates
        readLegacyEntriesInternal().let { legacy ->
          legacy.lastOrNull { it.key == targetKey }?.let { combined.add(it.password) }
          legacy.asReversed().forEach { combined.add(it.password) }
        }
        combined.toList()
      }
    }

  suspend fun savePassword(bookUri: String, displayName: String, password: String): Boolean =
    withContext(Dispatchers.IO) {
      if (password.isEmpty()) return@withContext false
      mutex.withLock {
        val settings = settingsStore.settingsFlow.first()
        val key = PasswordImportParser.computeKey(bookUri)
        val entries =
          readEntriesForMode(
            settings.passwordStorageMode,
            settings.publicPasswordTreeUri,
            settings.publicPasswordFileName,
          )
            .filterNot { it.key == key }
            .toMutableList()

        entries.add(SavedPasswordEntry(key = key, displayName = displayName, password = password))
        writeEntriesForMode(
          settings.passwordStorageMode,
          settings.publicPasswordTreeUri,
          settings.publicPasswordFileName,
          entries,
        ).also { if (it) invalidateCache() }
      }
    }

  suspend fun importEntries(entriesToAdd: List<SavedPasswordEntry>): Int =
    withContext(Dispatchers.IO) {
      if (entriesToAdd.isEmpty()) return@withContext 0
      mutex.withLock {
        val settings = settingsStore.settingsFlow.first()
        val current =
          readEntriesForMode(
            settings.passwordStorageMode,
            settings.publicPasswordTreeUri,
            settings.publicPasswordFileName,
          )
            .toMutableList()
        val existingSet =
          current.mapTo(mutableSetOf()) { it.displayName.trim().lowercase() to it.password }
        var added = 0
        for (item in entriesToAdd) {
          val pair = item.displayName.trim().lowercase() to item.password
          if (existingSet.add(pair)) {
            current.add(item)
            added++
          }
        }
        if (added > 0) {
          val ok =
            writeEntriesForMode(
              settings.passwordStorageMode,
              settings.publicPasswordTreeUri,
              settings.publicPasswordFileName,
              current,
            )
          if (ok) invalidateCache()
        }
        added
      }
    }

  suspend fun removeEntry(key: String): Boolean =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val settings = settingsStore.settingsFlow.first()
        val filtered =
          readEntriesForMode(
            settings.passwordStorageMode,
            settings.publicPasswordTreeUri,
            settings.publicPasswordFileName,
          )
            .filterNot { it.key == key }
        writeEntriesForMode(
          settings.passwordStorageMode,
          settings.publicPasswordTreeUri,
          settings.publicPasswordFileName,
          filtered,
        ).also { if (it) invalidateCache() }
      }
    }

  suspend fun clearCurrentMode(): Boolean =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val settings = settingsStore.settingsFlow.first()
        when (settings.passwordStorageMode) {
          PasswordStorageMode.PROTECTED -> {
            runCatching {
              if (protectedFile.exists()) protectedFile.delete()
              lastWarningMessage = null
              invalidateCache()
              true
            }.getOrDefault(false)
          }
          PasswordStorageMode.PUBLIC_FILE -> {
            writePublicFile(settings.publicPasswordTreeUri, settings.publicPasswordFileName, emptyList())
              .also { if (it) invalidateCache() }
          }
        }
      }
    }

  /**
   * Migrates legacy private `files/senhas.txt` into the currently active mode.
   * Only deletes the legacy file if [deleteLegacyAfter] is true AND migration succeeded.
   */
  suspend fun migrateLegacyToProtected(deleteLegacyAfter: Boolean): Int =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val legacyEntries = readLegacyEntriesInternal()
        if (legacyEntries.isEmpty()) return@withContext 0
        val existing = readProtectedInternal()
        val existingPairs =
          existing.mapTo(mutableSetOf()) { it.displayName.trim().lowercase() to it.password }
        val merged = existing.toMutableList()
        var added = 0
        for (item in legacyEntries) {
          val pair = item.displayName.trim().lowercase() to item.password
          if (existingPairs.add(pair)) {
            merged.add(item)
            added++
          }
        }
        val written = writeProtectedInternal(merged)
        if (written) invalidateCache()
        if (written && deleteLegacyAfter) {
          runCatching { legacyFile.delete() }
        }
        if (written) {
          settingsStore.setLegacyMigrationDismissed(true)
        }
        added
      }
    }

  suspend fun buildPreviewFromUri(uri: Uri): ParsedImportPreview =
    withContext(Dispatchers.IO) {
      val bytes =
        try {
          context.contentResolver.openInputStream(uri)?.use { input ->
            val out = ByteArrayOutputStream()
            val buf = ByteArray(8 * 1024)
            var read = input.read(buf)
            var total = 0
            while (read != -1) {
              total += read
              if (total > PasswordImportParser.MAX_IMPORT_BYTES) {
                return@withContext ParsedImportPreview(
                  emptyList(),
                  0,
                  0,
                  errorMessage = "Ficheiro demasiado grande (máx. 1 MB).",
                )
              }
              out.write(buf, 0, read)
              read = input.read(buf)
            }
            out.toByteArray()
          }
            ?: return@withContext ParsedImportPreview(
              emptyList(),
              0,
              0,
              errorMessage = "Não foi possível ler o ficheiro selecionado.",
            )
        } catch (_: Exception) {
          return@withContext ParsedImportPreview(
            emptyList(),
            0,
            0,
            errorMessage = "Não foi possível aceder ao ficheiro selecionado.",
          )
        }

      val existing = getAllEntries()
      PasswordImportParser.parseAndPreview(bytes, existing)
    }

  suspend fun exportToUri(uri: Uri): Boolean =
    withContext(Dispatchers.IO) {
      val entries = getAllEntries().asReversed()
      val content = PasswordImportParser.serializeEntries(entries)
      try {
        context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
          out.write(content.toByteArray(Charsets.UTF_8))
          out.flush()
        } ?: return@withContext false
        true
      } catch (_: Exception) {
        false
      }
    }

  suspend fun resetCorruptedProtectedKeyAndStore(): Boolean =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val recreated = crypto.recreateKey()
        runCatching { if (protectedFile.exists()) protectedFile.delete() }
        lastWarningMessage = null
        invalidateCache()
        recreated
      }
    }

  suspend fun countLegacyEntries(): Int =
    withContext(Dispatchers.IO) { readLegacyEntriesInternal().size }

  private fun readEntriesForMode(
    mode: PasswordStorageMode,
    publicTreeUri: String?,
    publicFileName: String,
  ): List<SavedPasswordEntry> =
    when (mode) {
      PasswordStorageMode.PROTECTED -> readProtectedInternal()
      PasswordStorageMode.PUBLIC_FILE -> readPublicFile(publicTreeUri, publicFileName)
    }

  private fun writeEntriesForMode(
    mode: PasswordStorageMode,
    publicTreeUri: String?,
    publicFileName: String,
    entries: List<SavedPasswordEntry>,
  ): Boolean =
    when (mode) {
      PasswordStorageMode.PROTECTED -> writeProtectedInternal(entries)
      PasswordStorageMode.PUBLIC_FILE -> writePublicFile(publicTreeUri, publicFileName, entries)
    }

  private fun readProtectedInternal(): List<SavedPasswordEntry> {
    val file = protectedFile
    if (!file.exists() || file.length() == 0L) {
      return emptyList()
    }
    val encoded =
      runCatching { file.readText(Charsets.UTF_8) }.getOrElse {
        lastWarningMessage = "Não foi possível ler o cofre protegido de senhas."
        return emptyList()
      }
    return when (val result = crypto.decrypt(encoded)) {
      is CryptoResult.Success -> {
        val text = PasswordImportParser.decodeStrictUtf8(result.value)
        if (text == null) {
          lastWarningMessage = "Os dados protegidos de senhas parecem corrompidos."
          emptyList()
        } else {
          lastWarningMessage = null
          PasswordImportParser.parseSerializedEntries(text)
        }
      }
      is CryptoResult.Failure -> {
        lastWarningMessage =
          when (result.reason) {
            CryptoFailureReason.KEY_INVALIDATED ->
              "A chave do Android Keystore foi invalidada. Senhas antigas não podem ser recuperadas."
            CryptoFailureReason.KEY_UNAVAILABLE ->
              "Android Keystore indisponível neste momento. Não foi possível desencriptar senhas."
            CryptoFailureReason.CORRUPTED_DATA ->
              "Não foi possível recuperar as senhas protegidas (dados corrompidos ou chave alterada)."
          }
        emptyList()
      }
    }
  }

  private fun writeProtectedInternal(entries: List<SavedPasswordEntry>): Boolean {
    val payload =
      PasswordImportParser.serializeEntries(
        entries,
        headerComment = "# Leitor de Mangá - Cofre protegido",
      ).toByteArray(Charsets.UTF_8)
    val encrypted = crypto.encrypt(payload)
    payload.fill(0)
    return when (encrypted) {
      is CryptoResult.Success -> {
        val file = protectedFile
        val tmp = File(file.parentFile, "$PROTECTED_FILE_NAME.tmp")
        try {
          tmp.writeText(encrypted.value, Charsets.UTF_8)
          if (!tmp.renameTo(file)) {
            file.writeText(encrypted.value, Charsets.UTF_8)
            runCatching { tmp.delete() }
          }
          lastWarningMessage = null
          true
        } catch (_: Exception) {
          runCatching { tmp.delete() }
          lastWarningMessage = "Falha ao gravar o cofre protegido de senhas."
          false
        }
      }
      is CryptoResult.Failure -> {
        lastWarningMessage =
          "Não foi possível proteger as senhas com o Android Keystore neste dispositivo."
        false
      }
    }
  }

  private fun readPublicFile(treeUriStr: String?, fileName: String): List<SavedPasswordEntry> {
    if (treeUriStr.isNullOrBlank()) {
      lastWarningMessage = "Nenhuma pasta pública SAF configurada."
      return emptyList()
    }
    return try {
      val treeUri = Uri.parse(treeUriStr)
      val dir = DocumentFile.fromTreeUri(context, treeUri)
      if (dir == null || !dir.canRead()) {
        lastWarningMessage = "Sem acesso à pasta pública SAF. Escolha a pasta novamente."
        return emptyList()
      }
      val file = dir.findFile(fileName) ?: return emptyList()
      val bytes =
        context.contentResolver.openInputStream(file.uri)?.use { it.readBytes() }
          ?: return emptyList()
      val text = PasswordImportParser.decodeStrictUtf8(bytes) ?: run {
        lastWarningMessage = "O ficheiro público não está em UTF-8 válido."
        return emptyList()
      }
      lastWarningMessage = null
      PasswordImportParser.parseSerializedEntries(text)
    } catch (_: Exception) {
      lastWarningMessage = "Não foi possível ler o ficheiro público de senhas."
      emptyList()
    }
  }

  private fun writePublicFile(
    treeUriStr: String?,
    fileName: String,
    entries: List<SavedPasswordEntry>,
  ): Boolean {
    if (treeUriStr.isNullOrBlank()) {
      lastWarningMessage = "Escolha uma pasta pública SAF antes de guardar senhas neste modo."
      return false
    }
    return try {
      val treeUri = Uri.parse(treeUriStr)
      val dir = DocumentFile.fromTreeUri(context, treeUri)
      if (dir == null || !dir.canWrite()) {
        lastWarningMessage = "Sem permissão de escrita na pasta pública SAF."
        return false
      }
      val safeName = SettingsDataStore.sanitizeFileName(fileName)
      val target = dir.findFile(safeName) ?: dir.createFile("text/plain", safeName)
      if (target == null) {
        lastWarningMessage = "Não foi possível criar o ficheiro público de senhas."
        return false
      }
      val content =
        PasswordImportParser.serializeEntries(
          entries,
          headerComment = "# Leitor de Mangá - Senhas em TEXTO SIMPLES (arquivo público)",
        )
      context.contentResolver.openOutputStream(target.uri, "wt")?.use { out ->
        out.write(content.toByteArray(Charsets.UTF_8))
        out.flush()
      } ?: return false
      lastWarningMessage = null
      true
    } catch (_: Exception) {
      lastWarningMessage = "Falha ao gravar no ficheiro público de senhas."
      false
    }
  }

  private fun readLegacyEntriesInternal(): List<SavedPasswordEntry> {
    val file = legacyFile
    if (!file.exists()) return emptyList()
    return runCatching {
      val text = file.readText(Charsets.UTF_8)
      PasswordImportParser.parseSerializedEntries(text)
    }.getOrDefault(emptyList())
  }

  companion object {
    const val PROTECTED_FILE_NAME = "senhas_protegidas.dat"
  }
}
