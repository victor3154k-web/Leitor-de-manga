package com.example.data.repository

import android.graphics.Bitmap
import android.net.Uri
import com.example.data.local.BlacklistEntity
import com.example.data.local.BookEntity
import com.example.data.local.FolderEntity
import com.example.data.local.LibraryDao
import com.example.data.local.ParsedImportPreview
import com.example.data.local.PasswordManager
import com.example.data.local.PasswordStoreSnapshot
import com.example.data.local.PasswordStoreStatus
import com.example.data.local.SavedPasswordEntry
import com.example.data.local.SettingsDataStore
import com.example.data.model.AppSettings
import com.example.data.model.ImageFitMode
import com.example.data.model.PasswordStorageMode
import com.example.data.model.ReadingMode
import com.example.data.model.SortOption
import com.example.data.zip.OpenZipResult
import com.example.data.zip.ZipRepository
import java.io.File
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.coroutineContext

data class ScanProgress(
  val current: Int,
  val total: Int,
  val currentName: String,
)

data class ScanSummary(
  val zipsFound: Int,
  val thumbnailsCreated: Int,
  val cancelled: Boolean = false,
)

class LibraryRepository(
  private val dao: LibraryDao,
  private val settingsStore: SettingsDataStore,
  private val zipRepository: ZipRepository,
  private val passwordManager: PasswordManager,
) {
  val allBooks: Flow<List<BookEntity>> = dao.observeAllBooks()
  val favoriteBooks: Flow<List<BookEntity>> = dao.observeFavoriteBooks()
  val historyBooks: Flow<List<BookEntity>> = dao.observeHistoryBooks()
  val allFolders: Flow<List<FolderEntity>> = dao.observeAllFolders()
  val blacklist: Flow<List<BlacklistEntity>> = dao.observeBlacklist()
  val settings: Flow<AppSettings> = settingsStore.settingsFlow

  suspend fun cleanupTempZipCache() = zipRepository.cleanupTempZipCache()

  suspend fun clearAllCaches() {
    zipRepository.clearAllCaches()
    val books = dao.getAllBooksSnapshot()
    books.forEach { book ->
      if (book.coverPath != null) {
        dao.updateBook(book.copy(coverPath = null))
      }
    }
  }

  suspend fun getCacheSizeBytes(): Long = zipRepository.getCacheSizeBytes()

  // --- Password Manager delegation ---
  suspend fun getPasswordSnapshot(): PasswordStoreSnapshot = passwordManager.getSnapshot()
  suspend fun getPasswordStatus(): PasswordStoreStatus = passwordManager.getStatus()
  suspend fun getSavedPasswords(): List<SavedPasswordEntry> = passwordManager.getAllEntries()
  suspend fun savePassword(bookUri: String, displayName: String, password: String): Boolean =
    passwordManager.savePassword(bookUri, displayName, password)
  suspend fun removeSavedPassword(key: String): Boolean = passwordManager.removeEntry(key)
  suspend fun clearSavedPasswords(): Boolean = passwordManager.clearCurrentMode()
  suspend fun migrateLegacyPasswords(deleteLegacyAfter: Boolean): Int =
    passwordManager.migrateLegacyToProtected(deleteLegacyAfter)
  suspend fun dismissLegacyMigration() = settingsStore.setLegacyMigrationDismissed(true)
  suspend fun buildImportPreview(uri: Uri): ParsedImportPreview = passwordManager.buildPreviewFromUri(uri)
  suspend fun confirmImportPasswords(entries: List<SavedPasswordEntry>): Int =
    passwordManager.importEntries(entries)
  suspend fun exportPasswordsToUri(uri: Uri): Boolean = passwordManager.exportToUri(uri)
  suspend fun resetCorruptedProtectedKeyAndStore(): Boolean =
    passwordManager.resetCorruptedProtectedKeyAndStore()

  suspend fun saveCoverFromBitmap(bookUri: String, bitmap: Bitmap): String? =
    zipRepository.saveCoverFromBitmap(bookUri, bitmap)

  suspend fun openZipBook(uri: Uri): OpenZipResult {
    val candidates = passwordManager.getCandidatePasswords(uri.toString())
    return zipRepository.openZipSession(uri, candidates)
  }

  /**
   * Records an opened book and deduplicates when the same file (matching content signature)
   * is opened through a different URI scheme (`content://` vs `file://`).
   */
  suspend fun recordOpenedBook(
    uri: Uri,
    displayName: String,
    pageCount: Int,
    imageFormats: String,
    isEncrypted: Boolean,
    coverPath: String?,
    fileSizeBytes: Long,
    lastModified: Long,
    contentSignature: String?,
  ): BookEntity {
    val uriString = uri.toString()
    val byUri = dao.getBookByUri(uriString)
    val bySig =
      if (byUri == null && !contentSignature.isNullOrBlank() && fileSizeBytes > 0L) {
        dao.getAllBooksSnapshot().firstOrNull {
          it.contentSignature == contentSignature && it.fileSizeBytes == fileSizeBytes
        }
      } else {
        null
      }
    val existing = byUri ?: bySig
    val now = System.currentTimeMillis()

    val entity =
      if (existing != null) {
        // Keep existing favorite & progress even when merging duplicate origin
        if (existing.uri != uriString && byUri == null) {
          existing.copy(
            displayName = displayName,
            pageCount = pageCount,
            imageFormats = imageFormats,
            isEncrypted = isEncrypted,
            coverPath = coverPath ?: existing.coverPath,
            fileSizeBytes = if (fileSizeBytes > 0L) fileSizeBytes else existing.fileSizeBytes,
            lastModified = if (lastModified > 0L) lastModified else existing.lastModified,
            contentSignature = contentSignature ?: existing.contentSignature,
            lastPageIndex = existing.lastPageIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0)),
            lastOpenedAt = now,
          )
        } else {
          existing.copy(
            displayName = displayName,
            pageCount = pageCount,
            imageFormats = imageFormats,
            isEncrypted = isEncrypted,
            coverPath = coverPath ?: existing.coverPath,
            fileSizeBytes = if (fileSizeBytes > 0L) fileSizeBytes else existing.fileSizeBytes,
            lastModified = if (lastModified > 0L) lastModified else existing.lastModified,
            contentSignature = contentSignature ?: existing.contentSignature,
            lastPageIndex = existing.lastPageIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0)),
            lastOpenedAt = now,
          )
        }
      } else {
        BookEntity(
          uri = uriString,
          displayName = displayName,
          pageCount = pageCount,
          lastPageIndex = 0,
          isFavorite = false,
          isEncrypted = isEncrypted,
          coverPath = coverPath,
          fileSizeBytes = fileSizeBytes,
          lastModified = lastModified,
          imageFormats = imageFormats,
          contentSignature = contentSignature,
          lastOpenedAt = now,
          addedAt = now,
        )
      }
    dao.upsertBook(entity)
    return entity
  }

  suspend fun updateProgress(uri: String, pageIndex: Int) {
    dao.updateReadingProgress(uri, pageIndex.coerceAtLeast(0), System.currentTimeMillis())
  }

  suspend fun toggleFavorite(uri: String, currentFavorite: Boolean) {
    dao.setFavorite(uri, !currentFavorite)
  }

  suspend fun removeBook(book: BookEntity) {
    book.coverPath?.let { path -> runCatching { File(path).delete() } }
    dao.deleteBook(book.uri)
  }

  suspend fun addToBlacklist(book: BookEntity) {
    dao.upsertBlacklist(
      BlacklistEntity(
        uri = book.uri,
        displayName = book.displayName,
        contentSignature = book.contentSignature,
        fileSizeBytes = book.fileSizeBytes,
        addedAt = System.currentTimeMillis(),
      )
    )
    book.coverPath?.let { path -> runCatching { File(path).delete() } }
    dao.deleteBook(book.uri)
    book.folderUri?.let { folderUri ->
      val remaining = dao.getBooksInFolderSnapshot(folderUri).size
      if (remaining == 0) {
        dao.deleteFolder(folderUri)
      } else {
        dao.updateFolderStats(folderUri, remaining, System.currentTimeMillis())
      }
    }
  }

  suspend fun removeFromBlacklist(entry: BlacklistEntity) {
    dao.deleteBlacklist(entry.uri)
  }

  suspend fun clearBlacklist() {
    dao.clearBlacklist()
  }

  suspend fun clearHistory() {
    dao.clearHistory()
  }

  suspend fun scanAllAndGenerateThumbnails(
    hasAllFilesAccess: Boolean = false,
    forceRegenerate: Boolean = false,
    onProgress: ((ScanProgress) -> Unit)? = null,
  ): ScanSummary {
    var totalFound = 0
    var totalThumbs = 0
    val now = System.currentTimeMillis()
    val blacklisted = dao.getBlacklistSnapshot()
    val allBooksSnapshot = dao.getAllBooksSnapshot()
    val existingBooksByUri = allBooksSnapshot.associateBy { it.uri }.toMutableMap()

    if (hasAllFilesAccess) {
      val discovered = zipRepository.scanAllDeviceZips(force = forceRegenerate)
      val folderCounts = mutableMapOf<String, Pair<String, Int>>()
      val discoveredFileUris = HashSet<String>(discovered.size)

      discovered.forEachIndexed { index, entry ->
        coroutineContext.ensureActive()
        val entryUriStr = entry.uri.toString()
        discoveredFileUris.add(entryUriStr)
        val entrySig =
          ZipRepository.computeContentSignature(
            ZipRepository.cleanBookTitle(entry.displayName),
            entry.fileSizeBytes,
            entry.lastModified,
          )
        val existingBook = existingBooksByUri[entryUriStr]
        if (
          isBlacklisted(
            uriStr = entryUriStr,
            signature = existingBook?.contentSignature ?: entrySig,
            sizeBytes = entry.fileSizeBytes,
            entries = blacklisted,
          )
        ) {
          if (existingBook != null) {
            existingBook.coverPath?.let { path -> runCatching { File(path).delete() } }
            dao.deleteBook(existingBook.uri)
            existingBooksByUri.remove(existingBook.uri)
          }
          return@forEachIndexed
        }

        onProgress?.invoke(
          ScanProgress(
            current = index + 1,
            total = discovered.size,
            currentName = ZipRepository.cleanBookTitle(entry.displayName),
          )
        )

        val existingCoverValid =
          existingBook?.coverPath?.let { path -> File(path).let { it.exists() && it.length() > 0L } }
            ?: false
        val unchanged =
          existingBook != null &&
            existingBook.fileSizeBytes == entry.fileSizeBytes &&
            (entry.lastModified <= 0L || existingBook.lastModified == entry.lastModified)

        if (unchanged && !forceRegenerate && existingBook.pageCount > 0 && existingCoverValid) {
          totalFound++
          val folderUri = entry.parentFolderUri ?: existingBook.folderUri
          val folderName = entry.parentFolderName ?: "Pasta"
          if (folderUri != null) {
            val prev = folderCounts[folderUri]?.second ?: 0
            folderCounts[folderUri] = folderName to (prev + 1)
          }
          return@forEachIndexed
        }

        val candidates = passwordManager.getCandidatePasswords(entryUriStr)
        val meta =
          zipRepository.inspectZipMetadata(
            uri = entry.uri,
            fallbackName = entry.displayName,
            sizeHint = entry.fileSizeBytes,
            lastModifiedHint = entry.lastModified,
            candidatePasswords = candidates,
          )

        if (meta != null) {
          totalFound++
          if (meta.matchedPassword != null) {
            passwordManager.savePassword(entryUriStr, meta.displayName, meta.matchedPassword)
          }
          if (meta.coverPath != null && (!existingCoverValid || forceRegenerate)) {
            totalThumbs++
          }

          val folderUri = entry.parentFolderUri
          val folderName = entry.parentFolderName ?: "Pasta"
          if (folderUri != null) {
            val prev = folderCounts[folderUri]?.second ?: 0
            folderCounts[folderUri] = folderName to (prev + 1)
          }

          val book =
            if (existingBook != null) {
              existingBook.copy(
                folderUri = folderUri ?: existingBook.folderUri,
                displayName = meta.displayName,
                pageCount = meta.pageCount,
                imageFormats = meta.imageFormats,
                isEncrypted = meta.isEncrypted,
                coverPath = meta.coverPath ?: existingBook.coverPath,
                fileSizeBytes = meta.fileSizeBytes,
                lastModified = meta.lastModified,
                contentSignature = meta.contentSignature,
              )
            } else {
              BookEntity(
                uri = entryUriStr,
                displayName = meta.displayName,
                folderUri = folderUri,
                pageCount = meta.pageCount,
                lastPageIndex = 0,
                isFavorite = false,
                isEncrypted = meta.isEncrypted,
                coverPath = meta.coverPath,
                fileSizeBytes = meta.fileSizeBytes,
                lastModified = meta.lastModified,
                imageFormats = meta.imageFormats,
                contentSignature = meta.contentSignature,
                lastOpenedAt = 0L,
                addedAt = now,
              )
            }
          dao.upsertBook(book)
          existingBooksByUri[book.uri] = book
        }
      }

      val existingFoldersByUri =
        dao.getAllFoldersSnapshot().filter { it.uri.startsWith("file://") }.associateBy { it.uri }
      existingFoldersByUri.values.forEach { oldFolder ->
        if (oldFolder.uri !in folderCounts) {
          dao.deleteFolder(oldFolder.uri)
        }
      }
      folderCounts.forEach { (folderUri, nameAndCount) ->
        val (name, count) = nameAndCount
        val existing = existingFoldersByUri[folderUri]
        dao.upsertFolder(
          FolderEntity(
            uri = folderUri,
            displayName = name,
            bookCount = count,
            addedAt = existing?.addedAt ?: now,
            lastScannedAt = now,
          )
        )
      }

      existingBooksByUri.values
        .filter { it.uri.startsWith("file://") && it.uri !in discoveredFileUris }
        .forEach { book ->
          val path = Uri.parse(book.uri).path
          if (path != null && !File(path).exists()) {
            dao.deleteBook(book.uri)
          }
        }
    }

    val contentBooks = existingBooksByUri.values.filter { !it.uri.startsWith("file://") }
    contentBooks.forEachIndexed { index, book ->
      coroutineContext.ensureActive()
      val uri = Uri.parse(book.uri)
      val fileMeta = zipRepository.queryFileMeta(uri)
      if (
        isBlacklisted(
          uriStr = book.uri,
          signature = book.contentSignature,
          sizeBytes = fileMeta?.sizeBytes ?: book.fileSizeBytes,
          entries = blacklisted,
        )
      ) {
        book.coverPath?.let { path -> runCatching { File(path).delete() } }
        dao.deleteBook(book.uri)
        return@forEachIndexed
      }
      val coverValid =
        book.coverPath?.let { path -> File(path).let { it.exists() && it.length() > 0L } } ?: false
      val unchanged =
        fileMeta != null &&
          book.fileSizeBytes == fileMeta.sizeBytes &&
          (fileMeta.lastModified <= 0L || book.lastModified == fileMeta.lastModified)

      if (unchanged && !forceRegenerate && book.pageCount > 0 && coverValid) {
        totalFound++
        return@forEachIndexed
      }

      onProgress?.invoke(
        ScanProgress(
          current = index + 1,
          total = contentBooks.size,
          currentName = book.displayName,
        )
      )

      val candidates = passwordManager.getCandidatePasswords(book.uri)
      val meta =
        zipRepository.inspectZipMetadata(
          uri = uri,
          fallbackName = book.displayName,
          sizeHint = fileMeta?.sizeBytes ?: book.fileSizeBytes,
          lastModifiedHint = fileMeta?.lastModified ?: book.lastModified,
          candidatePasswords = candidates,
        )
      if (meta != null) {
        totalFound++
        if (meta.matchedPassword != null) {
          passwordManager.savePassword(book.uri, meta.displayName, meta.matchedPassword)
        }
        if (meta.coverPath != null) {
          totalThumbs++
        }
        dao.updateBook(
          book.copy(
            displayName = meta.displayName,
            pageCount = meta.pageCount,
            imageFormats = meta.imageFormats,
            isEncrypted = meta.isEncrypted,
            coverPath = meta.coverPath ?: book.coverPath,
            fileSizeBytes = meta.fileSizeBytes,
            lastModified = meta.lastModified,
            contentSignature = meta.contentSignature,
          )
        )
      }
    }

    return ScanSummary(zipsFound = totalFound, thumbnailsCreated = totalThumbs)
  }

  suspend fun removeFolder(folder: FolderEntity) {
    dao.detachBooksFromFolder(folder.uri)
    dao.deleteFolder(folder.uri)
  }

  suspend fun setGridView(isGrid: Boolean) = settingsStore.setGridView(isGrid)
  suspend fun setSortOption(option: SortOption) = settingsStore.setSortOption(option)
  suspend fun setRtl(isRtl: Boolean) = settingsStore.setRtl(isRtl)
  suspend fun setTapEdges(enabled: Boolean) = settingsStore.setTapEdges(enabled)
  suspend fun setKeepScreenOn(enabled: Boolean) = settingsStore.setKeepScreenOn(enabled)
  suspend fun setPureBlackReaderBg(pureBlack: Boolean) = settingsStore.setPureBlackReaderBg(pureBlack)
  suspend fun setReadingMode(mode: ReadingMode) = settingsStore.setReadingMode(mode)
  suspend fun setImageFitMode(mode: ImageFitMode) = settingsStore.setImageFitMode(mode)
  suspend fun setPasswordStorageMode(mode: PasswordStorageMode) =
    settingsStore.setPasswordStorageMode(mode)
  suspend fun setPublicPasswordLocation(treeUri: String?, fileName: String) =
    settingsStore.setPublicPasswordLocation(treeUri, fileName)

  companion object {
    fun isBlacklisted(
      uriStr: String,
      signature: String?,
      sizeBytes: Long,
      entries: List<BlacklistEntity>,
    ): Boolean {
      if (entries.isEmpty()) return false
      return entries.any { entry ->
        entry.uri == uriStr ||
          (!signature.isNullOrBlank() &&
            sizeBytes > 0L &&
            entry.contentSignature == signature &&
            entry.fileSizeBytes == sizeBytes)
      }
    }
  }
}
