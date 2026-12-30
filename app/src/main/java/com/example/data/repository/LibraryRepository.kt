package com.example.data.repository

import android.graphics.Bitmap
import android.net.Uri
import com.example.data.local.BookEntity
import com.example.data.local.FolderEntity
import com.example.data.local.LibraryDao
import com.example.data.local.PasswordFileStore
import com.example.data.local.SavedPasswordEntry
import com.example.data.local.SettingsDataStore
import com.example.data.model.AppSettings
import com.example.data.model.SortOption
import com.example.data.zip.OpenZipResult
import com.example.data.zip.ZipRepository
import java.io.File
import kotlinx.coroutines.flow.Flow

data class ScanProgress(
  val current: Int,
  val total: Int,
  val currentName: String,
)

data class ScanSummary(
  val zipsFound: Int,
  val thumbnailsCreated: Int,
)

class LibraryRepository(
  private val dao: LibraryDao,
  private val settingsStore: SettingsDataStore,
  private val zipRepository: ZipRepository,
  private val passwordStore: PasswordFileStore,
) {
  val allBooks: Flow<List<BookEntity>> = dao.observeAllBooks()
  val favoriteBooks: Flow<List<BookEntity>> = dao.observeFavoriteBooks()
  val historyBooks: Flow<List<BookEntity>> = dao.observeHistoryBooks()
  val allFolders: Flow<List<FolderEntity>> = dao.observeAllFolders()
  val settings: Flow<AppSettings> = settingsStore.settingsFlow

  val passwordFilePath: String
    get() = passwordStore.absolutePath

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

  suspend fun getSavedPasswords(): List<SavedPasswordEntry> = passwordStore.getAllEntries()

  suspend fun savePassword(bookUri: String, displayName: String, password: String) =
    passwordStore.savePassword(bookUri, displayName, password)

  suspend fun removeSavedPassword(key: String) = passwordStore.removeEntry(key)

  suspend fun clearSavedPasswords() = passwordStore.clearAll()

  suspend fun saveCoverFromBitmap(bookUri: String, bitmap: Bitmap): String? =
    zipRepository.saveCoverFromBitmap(bookUri, bitmap)

  suspend fun openZipBook(uri: Uri): OpenZipResult {
    val candidates = passwordStore.getCandidatePasswords(uri.toString())
    return zipRepository.openZipSession(uri, candidates)
  }

  suspend fun recordOpenedBook(
    uri: Uri,
    displayName: String,
    pageCount: Int,
    isEncrypted: Boolean,
    coverPath: String?,
  ): BookEntity {
    val uriString = uri.toString()
    val existing = dao.getBookByUri(uriString)
    val fileSize = zipRepository.queryDisplayNameAndSize(uri)?.second?.coerceAtLeast(0L) ?: 0L
    val now = System.currentTimeMillis()
    val entity =
      if (existing != null) {
        existing.copy(
          displayName = displayName,
          pageCount = pageCount,
          isEncrypted = isEncrypted,
          coverPath = coverPath ?: existing.coverPath,
          fileSizeBytes = if (fileSize > 0L) fileSize else existing.fileSizeBytes,
          lastPageIndex = existing.lastPageIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0)),
          lastOpenedAt = now,
        )
      } else {
        BookEntity(
          uri = uriString,
          displayName = displayName,
          pageCount = pageCount,
          lastPageIndex = 0,
          isFavorite = false,
          isEncrypted = isEncrypted,
          coverPath = coverPath,
          fileSizeBytes = fileSize,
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

  suspend fun clearHistory() {
    dao.clearHistory()
  }

  /**
   * Scans a SAF folder for ZIP files that contain .webp images, tries saved passwords
   * automatically for encrypted ZIPs, and generates thumbnails from the first image inside each ZIP.
   */
  suspend fun addOrScanFolder(
    treeUri: Uri,
    forceRegenerateCovers: Boolean = false,
    onProgress: ((ScanProgress) -> Unit)? = null,
  ): ScanSummary {
    val folderUriStr = treeUri.toString()
    val folderName = zipRepository.queryFolderName(treeUri)
    val existingFolder = dao.getFolderByUri(folderUriStr)
    val scanned = zipRepository.scanFolderForZips(treeUri)
    val now = System.currentTimeMillis()

    val foundUris = mutableSetOf<String>()
    var thumbnailsCreated = 0

    scanned.forEachIndexed { index, entry ->
      onProgress?.invoke(
        ScanProgress(
          current = index + 1,
          total = scanned.size,
          currentName = ZipRepository.cleanBookTitle(entry.displayName),
        )
      )

      val entryUriStr = entry.uri.toString()
      val existingBook = dao.getBookByUri(entryUriStr)
      val existingCoverValid =
        existingBook?.coverPath?.let { path -> File(path).let { it.exists() && it.length() > 0L } }
          ?: false

      if (existingBook != null && !forceRegenerateCovers && existingBook.pageCount > 0 && existingCoverValid) {
        foundUris.add(entryUriStr)
        if (existingBook.folderUri == null) {
          dao.updateBook(existingBook.copy(folderUri = folderUriStr))
        }
        return@forEachIndexed
      }

      val candidates = passwordStore.getCandidatePasswords(entryUriStr)
      val meta =
        zipRepository.inspectZipMetadata(
          uri = entry.uri,
          fallbackName = entry.displayName,
          sizeHint = entry.fileSizeBytes,
          candidatePasswords = candidates,
        )

      // Only list ZIPs that actually contain valid .webp images (or keep already known book)
      if (meta != null) {
        foundUris.add(entryUriStr)
        if (meta.matchedPassword != null) {
          passwordStore.savePassword(entryUriStr, meta.displayName, meta.matchedPassword)
        }
        if (meta.coverPath != null && (!existingCoverValid || forceRegenerateCovers)) {
          thumbnailsCreated++
        }
        val book =
          if (existingBook != null) {
            existingBook.copy(
              folderUri = folderUriStr,
              displayName = meta.displayName,
              pageCount = meta.pageCount,
              isEncrypted = meta.isEncrypted,
              coverPath = meta.coverPath ?: existingBook.coverPath,
              fileSizeBytes = meta.fileSizeBytes,
            )
          } else {
            BookEntity(
              uri = entryUriStr,
              displayName = meta.displayName,
              folderUri = folderUriStr,
              pageCount = meta.pageCount,
              lastPageIndex = 0,
              isFavorite = false,
              isEncrypted = meta.isEncrypted,
              coverPath = meta.coverPath,
              fileSizeBytes = meta.fileSizeBytes,
              lastOpenedAt = 0L,
              addedAt = now,
            )
          }
        dao.upsertBook(book)
      } else if (existingBook != null) {
        foundUris.add(entryUriStr)
      }
    }

    val oldFolderBooks = dao.getBooksInFolderSnapshot(folderUriStr)
    oldFolderBooks.forEach { oldBook ->
      if (oldBook.uri !in foundUris) {
        dao.deleteBook(oldBook.uri)
      }
    }

    dao.upsertFolder(
      FolderEntity(
        uri = folderUriStr,
        displayName = folderName,
        bookCount = foundUris.size,
        addedAt = existingFolder?.addedAt ?: now,
        lastScannedAt = now,
      )
    )
    return ScanSummary(zipsFound = foundUris.size, thumbnailsCreated = thumbnailsCreated)
  }

  /**
   * Scans ALL device storage (when all-files access is granted) plus any previously known
   * standalone books, groups discovered .zip books by their parent folder, tries saved
   * passwords automatically from files/senhas.txt, and creates thumbnails from the first .webp.
   */
  suspend fun scanAllAndGenerateThumbnails(
    hasAllFilesAccess: Boolean = false,
    forceRegenerate: Boolean = false,
    onProgress: ((ScanProgress) -> Unit)? = null,
  ): ScanSummary {
    var totalFound = 0
    var totalThumbs = 0
    val now = System.currentTimeMillis()

    if (hasAllFilesAccess) {
      val discovered = zipRepository.scanAllDeviceZips()
      val discoveredUris = mutableSetOf<String>()
      val folderCounts = mutableMapOf<String, Pair<String, Int>>()

      discovered.forEachIndexed { index, entry ->
        onProgress?.invoke(
          ScanProgress(
            current = index + 1,
            total = discovered.size,
            currentName = ZipRepository.cleanBookTitle(entry.displayName),
          )
        )

        val entryUriStr = entry.uri.toString()
        val existingBook = dao.getBookByUri(entryUriStr)
        val existingCoverValid =
          existingBook?.coverPath?.let { path -> File(path).let { it.exists() && it.length() > 0L } }
            ?: false

        if (existingBook != null && !forceRegenerate && existingBook.pageCount > 0 && existingCoverValid) {
          discoveredUris.add(entryUriStr)
          totalFound++
          val folderUri = entry.parentFolderUri ?: existingBook.folderUri
          val folderName = entry.parentFolderName ?: "Pasta"
          if (folderUri != null) {
            val prev = folderCounts[folderUri]?.second ?: 0
            folderCounts[folderUri] = folderName to (prev + 1)
          }
          if (existingBook.folderUri != folderUri && folderUri != null) {
            dao.updateBook(existingBook.copy(folderUri = folderUri))
          }
          return@forEachIndexed
        }

        val candidates = passwordStore.getCandidatePasswords(entryUriStr)
        val meta =
          zipRepository.inspectZipMetadata(
            uri = entry.uri,
            fallbackName = entry.displayName,
            sizeHint = entry.fileSizeBytes,
            candidatePasswords = candidates,
          )

        if (meta != null) {
          discoveredUris.add(entryUriStr)
          totalFound++
          if (meta.matchedPassword != null) {
            passwordStore.savePassword(entryUriStr, meta.displayName, meta.matchedPassword)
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
                isEncrypted = meta.isEncrypted,
                coverPath = meta.coverPath ?: existingBook.coverPath,
                fileSizeBytes = meta.fileSizeBytes,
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
                lastOpenedAt = 0L,
                addedAt = now,
              )
            }
          dao.upsertBook(book)
        }
      }

      // Sync auto-discovered file:// folders
      val existingFolders = dao.getAllFoldersSnapshot().filter { it.uri.startsWith("file://") }
      existingFolders.forEach { oldFolder ->
        if (oldFolder.uri !in folderCounts) {
          dao.deleteFolder(oldFolder.uri)
        }
      }
      folderCounts.forEach { (folderUri, nameAndCount) ->
        val (name, count) = nameAndCount
        val existing = dao.getFolderByUri(folderUri)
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

      // Clean up deleted file:// books that no longer exist on disk
      val allExistingFileBooks = dao.getAllBooksSnapshot().filter { it.uri.startsWith("file://") }
      allExistingFileBooks.forEach { book ->
        val path = Uri.parse(book.uri).path
        if (path != null && !File(path).exists()) {
          dao.deleteBook(book.uri)
        }
      }
    }

    // Also refresh any SAF content:// books already in library
    val contentBooks = dao.getAllBooksSnapshot().filter { !it.uri.startsWith("file://") }
    contentBooks.forEachIndexed { index, book ->
      val coverValid =
        book.coverPath?.let { path -> File(path).let { it.exists() && it.length() > 0L } } ?: false
      if (!forceRegenerate && book.pageCount > 0 && coverValid) {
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

      val uri = Uri.parse(book.uri)
      val candidates = passwordStore.getCandidatePasswords(book.uri)
      val meta = zipRepository.inspectZipMetadata(uri, book.displayName, book.fileSizeBytes, candidates)
      if (meta != null) {
        totalFound++
        if (meta.matchedPassword != null) {
          passwordStore.savePassword(book.uri, meta.displayName, meta.matchedPassword)
        }
        if (meta.coverPath != null) {
          totalThumbs++
        }
        dao.updateBook(
          book.copy(
            displayName = meta.displayName,
            pageCount = meta.pageCount,
            isEncrypted = meta.isEncrypted,
            coverPath = meta.coverPath ?: book.coverPath,
            fileSizeBytes = meta.fileSizeBytes,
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
}
