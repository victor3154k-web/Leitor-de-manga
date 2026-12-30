package com.example.ui

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.BookEntity
import com.example.data.local.FolderEntity
import com.example.data.local.LibraryDatabase
import com.example.data.local.PasswordFileStore
import com.example.data.local.SavedPasswordEntry
import com.example.data.local.SettingsDataStore
import com.example.data.model.AppSettings
import com.example.data.model.SortOption
import com.example.data.model.ZipError
import com.example.data.repository.LibraryRepository
import com.example.data.repository.ScanProgress
import com.example.data.zip.OpenZipResult
import com.example.data.zip.ZipBookSession
import com.example.data.zip.ZipRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PasswordPromptState(
  val session: ZipBookSession,
  val bookUri: Uri,
  val displayName: String,
  val errorMessage: String? = null,
  val isVerifying: Boolean = false,
)

data class ReaderState(
  val session: ZipBookSession,
  val bookUri: String,
  val title: String,
  val initialPageIndex: Int,
  val currentPageIndex: Int,
  val pageCount: Int,
  val isFavorite: Boolean,
)

data class LibraryUiState(
  val currentTab: AppTab = AppTab.BOOKS,
  val selectedFolder: FolderEntity? = null,
  val isSearchActive: Boolean = false,
  val searchQuery: String = "",
  val books: List<BookEntity> = emptyList(),
  val favoriteBooks: List<BookEntity> = emptyList(),
  val folderBooks: List<BookEntity> = emptyList(),
  val historyBooks: List<BookEntity> = emptyList(),
  val folders: List<FolderEntity> = emptyList(),
  val settings: AppSettings = AppSettings(),
  val isBusy: Boolean = false,
  val busyMessage: String? = null,
  val isRefreshing: Boolean = false,
  val scanProgress: ScanProgress? = null,
  val cacheSizeBytes: Long = 0L,
  val savedPasswords: List<SavedPasswordEntry> = emptyList(),
  val passwordFilePath: String = "",
  val showSortSheet: Boolean = false,
  val showHistorySheet: Boolean = false,
  val showSettingsSheet: Boolean = false,
  val showFolderPermissionDialog: Boolean = false,
  val infoBook: BookEntity? = null,
  val errorDialogMessage: String? = null,
)

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

  private val database = LibraryDatabase.getInstance(application)
  private val settingsStore = SettingsDataStore(application)
  private val zipRepository = ZipRepository(application)
  private val passwordStore = PasswordFileStore(application)
  private val repository =
    LibraryRepository(database.libraryDao(), settingsStore, zipRepository, passwordStore)

  private val _currentTab = MutableStateFlow(AppTab.BOOKS)
  private val _selectedFolder = MutableStateFlow<FolderEntity?>(null)
  private val _isSearchActive = MutableStateFlow(false)
  private val _searchQuery = MutableStateFlow("")
  private val _isBusy = MutableStateFlow(false)
  private val _busyMessage = MutableStateFlow<String?>(null)
  private val _isRefreshing = MutableStateFlow(false)
  private val _scanProgress = MutableStateFlow<ScanProgress?>(null)
  private val _cacheSizeBytes = MutableStateFlow(0L)
  private val _savedPasswords = MutableStateFlow<List<SavedPasswordEntry>>(emptyList())
  private val _showSortSheet = MutableStateFlow(false)
  private val _showHistorySheet = MutableStateFlow(false)
  private val _showSettingsSheet = MutableStateFlow(false)
  private val _showFolderPermissionDialog = MutableStateFlow(false)
  private val _infoBook = MutableStateFlow<BookEntity?>(null)
  private val _errorDialogMessage = MutableStateFlow<String?>(null)

  private val _passwordPrompt = MutableStateFlow<PasswordPromptState?>(null)
  val passwordPrompt: StateFlow<PasswordPromptState?> = _passwordPrompt.asStateFlow()

  private val _activeReader = MutableStateFlow<ReaderState?>(null)
  val activeReader: StateFlow<ReaderState?> = _activeReader.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  private val baseDataFlow =
    combine(
      repository.allBooks,
      repository.favoriteBooks,
      repository.historyBooks,
      repository.allFolders,
      repository.settings,
    ) { allBooks, favs, history, folders, settings ->
      BaseLibraryData(allBooks, favs, history, folders, settings)
    }

  private val navAndFilterFlow =
    combine(
      _currentTab,
      _selectedFolder,
      _isSearchActive,
      _searchQuery,
    ) { tab, folder, searchActive, query ->
      NavFilterState(tab, folder, searchActive, query)
    }

  private val overlayFlow =
    combine(
      _isBusy,
      _busyMessage,
      _isRefreshing,
      _scanProgress,
      _cacheSizeBytes,
    ) { busy, busyMsg, refreshing, scanProg, cacheBytes ->
      OverlayStateA(busy, busyMsg, refreshing, scanProg, cacheBytes)
    }

  private val dialogFlow =
    combine(
      _showSortSheet,
      _showHistorySheet,
      _showSettingsSheet,
      _showFolderPermissionDialog,
      _infoBook,
    ) { sortSheet, historySheet, settingsSheet, permDialog, infoBook ->
      OverlayStateB(sortSheet, historySheet, settingsSheet, permDialog, infoBook)
    }

  val uiState: StateFlow<LibraryUiState> =
    combine(
      baseDataFlow,
      navAndFilterFlow,
      overlayFlow,
      combine(dialogFlow, _errorDialogMessage) { ovB, err -> ovB to err },
      _savedPasswords,
    ) { data, nav, ovA, ovBAndErr, savedPwds ->
      val (ovB, errorMsg) = ovBAndErr
      val query = nav.searchQuery.trim()
      val sortedBooks = sortBooks(data.allBooks, data.settings.sortOption)
      val filteredBooks =
        if (query.isEmpty()) sortedBooks
        else sortedBooks.filter { it.displayName.contains(query, ignoreCase = true) }

      val sortedFavs = sortBooks(data.favBooks, data.settings.sortOption)
      val filteredFavs =
        if (query.isEmpty()) sortedFavs
        else sortedFavs.filter { it.displayName.contains(query, ignoreCase = true) }

      val currentFolder = nav.selectedFolder?.let { sel ->
        data.folders.firstOrNull { it.uri == sel.uri }
      }
      val folderList =
        if (currentFolder != null) {
          val raw = data.allBooks.filter { it.folderUri == currentFolder.uri }
          val sorted = sortBooks(raw, data.settings.sortOption)
          if (query.isEmpty()) sorted
          else sorted.filter { it.displayName.contains(query, ignoreCase = true) }
        } else {
          emptyList()
        }

      LibraryUiState(
        currentTab = nav.tab,
        selectedFolder = currentFolder,
        isSearchActive = nav.isSearchActive,
        searchQuery = nav.searchQuery,
        books = filteredBooks,
        favoriteBooks = filteredFavs,
        folderBooks = folderList,
        historyBooks = data.historyBooks,
        folders = data.folders,
        settings = data.settings,
        isBusy = ovA.isBusy,
        busyMessage = ovA.busyMessage,
        isRefreshing = ovA.isRefreshing,
        scanProgress = ovA.scanProgress,
        cacheSizeBytes = ovA.cacheSizeBytes,
        savedPasswords = savedPwds,
        passwordFilePath = repository.passwordFilePath,
        showSortSheet = ovB.showSortSheet,
        showHistorySheet = ovB.showHistorySheet,
        showSettingsSheet = ovB.showSettingsSheet,
        showFolderPermissionDialog = ovB.showFolderPermissionDialog,
        infoBook = ovB.infoBook,
        errorDialogMessage = errorMsg,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = LibraryUiState(passwordFilePath = repository.passwordFilePath),
    )

  init {
    viewModelScope.launch {
      repository.cleanupTempZipCache()
      refreshCacheAndPasswords()
    }
    viewModelScope.launch {
      repository.allBooks.collect { list ->
        val reader = _activeReader.value ?: return@collect
        val updated = list.firstOrNull { it.uri == reader.bookUri } ?: return@collect
        if (updated.isFavorite != reader.isFavorite) {
          _activeReader.update { it?.copy(isFavorite = updated.isFavorite) }
        }
      }
    }
  }

  fun selectTab(tab: AppTab) {
    _currentTab.value = tab
    if (tab != AppTab.FOLDERS) {
      _selectedFolder.value = null
    }
  }

  fun openFolder(folder: FolderEntity) {
    _selectedFolder.value = folder
  }

  fun closeFolderDetail() {
    _selectedFolder.value = null
  }

  fun toggleSearch() {
    val next = !_isSearchActive.value
    _isSearchActive.value = next
    if (!next) _searchQuery.value = ""
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun toggleGridView() {
    val current = uiState.value.settings.isGridView
    viewModelScope.launch { repository.setGridView(!current) }
  }

  fun setSortSheetVisible(visible: Boolean) {
    _showSortSheet.value = visible
  }

  fun setSortOption(option: SortOption) {
    _showSortSheet.value = false
    viewModelScope.launch { repository.setSortOption(option) }
  }

  fun setHistorySheetVisible(visible: Boolean) {
    _showHistorySheet.value = visible
  }

  fun setSettingsSheetVisible(visible: Boolean) {
    _showSettingsSheet.value = visible
    if (visible) {
      viewModelScope.launch { refreshCacheAndPasswords() }
    }
  }

  fun setFolderPermissionDialogVisible(visible: Boolean) {
    _showFolderPermissionDialog.value = visible
  }

  fun requestScanOrPermission(forceRegenerateCovers: Boolean = false) {
    if (!hasAllFilesPermission(getApplication())) {
      _showFolderPermissionDialog.value = true
    } else {
      refreshLibrary(forceRegenerateCovers = forceRegenerateCovers)
    }
  }

  fun onAllFilesPermissionGranted() {
    refreshLibrary(forceRegenerateCovers = false)
  }

  fun setInfoBook(book: BookEntity?) {
    _infoBook.value = book
  }

  fun dismissErrorDialog() {
    _errorDialogMessage.value = null
  }

  fun updateReadingDirection(isRtl: Boolean) {
    viewModelScope.launch { repository.setRtl(isRtl) }
  }

  fun updateTapEdges(enabled: Boolean) {
    viewModelScope.launch { repository.setTapEdges(enabled) }
  }

  fun updateKeepScreenOn(enabled: Boolean) {
    viewModelScope.launch { repository.setKeepScreenOn(enabled) }
  }

  fun updatePureBlackReaderBg(pureBlack: Boolean) {
    viewModelScope.launch { repository.setPureBlackReaderBg(pureBlack) }
  }

  fun clearCaches() {
    viewModelScope.launch {
      repository.clearAllCaches()
      refreshCacheAndPasswords()
      emitSnackbar(getApplication<Application>().getString(R.string.settings_cache_cleared))
    }
  }

  fun removeSavedPassword(entry: SavedPasswordEntry) {
    viewModelScope.launch {
      repository.removeSavedPassword(entry.key)
      refreshCacheAndPasswords()
      emitSnackbar(getApplication<Application>().getString(R.string.settings_password_removed))
    }
  }

  fun clearSavedPasswords() {
    viewModelScope.launch {
      repository.clearSavedPasswords()
      refreshCacheAndPasswords()
      emitSnackbar(getApplication<Application>().getString(R.string.settings_passwords_cleared))
    }
  }

  fun clearHistory() {
    viewModelScope.launch {
      repository.clearHistory()
      emitSnackbar(getApplication<Application>().getString(R.string.msg_history_cleared))
    }
  }

  fun toggleFavorite(book: BookEntity) {
    viewModelScope.launch {
      repository.toggleFavorite(book.uri, book.isFavorite)
    }
  }

  fun toggleCurrentReaderFavorite() {
    val reader = _activeReader.value ?: return
    viewModelScope.launch {
      repository.toggleFavorite(reader.bookUri, reader.isFavorite)
    }
  }

  fun removeBook(book: BookEntity) {
    viewModelScope.launch {
      repository.removeBook(book)
      refreshCacheAndPasswords()
      emitSnackbar(getApplication<Application>().getString(R.string.msg_book_removed))
    }
  }

  fun removeFolder(folder: FolderEntity) {
    viewModelScope.launch {
      repository.removeFolder(folder)
      if (_selectedFolder.value?.uri == folder.uri) {
        _selectedFolder.value = null
      }
      emitSnackbar(getApplication<Application>().getString(R.string.msg_folder_removed))
    }
  }

  fun handlePickedZipUri(uri: Uri) {
    takePersistableReadPermission(uri)
    openBookFromUri(uri)
  }

  fun openBook(book: BookEntity) {
    openBookFromUri(Uri.parse(book.uri))
  }

  private fun openBookFromUri(uri: Uri) {
    if (_isBusy.value) return
    val app = getApplication<Application>()
    viewModelScope.launch {
      closeActiveReaderInternal()
      closePasswordPromptInternal()

      _isBusy.value = true
      _busyMessage.value = app.getString(R.string.reader_loading_book)

      when (val result = repository.openZipBook(uri)) {
        is OpenZipResult.Ready -> {
          // If a saved password matched automatically, map it to this book URI as well
          if (result.matchedPassword != null) {
            repository.savePassword(
              uri.toString(),
              result.session.displayName,
              result.matchedPassword,
            )
          }
          val book =
            repository.recordOpenedBook(
              uri = uri,
              displayName = result.session.displayName,
              pageCount = result.session.pageCount,
              isEncrypted = result.session.isEncrypted,
              coverPath = result.coverPath,
            )
          _isBusy.value = false
          _busyMessage.value = null
          _showHistorySheet.value = false
          refreshCacheAndPasswords()
          _activeReader.value =
            ReaderState(
              session = result.session,
              bookUri = book.uri,
              title = book.displayName,
              initialPageIndex = book.lastPageIndex.coerceIn(0, (result.session.pageCount - 1).coerceAtLeast(0)),
              currentPageIndex = book.lastPageIndex.coerceIn(0, (result.session.pageCount - 1).coerceAtLeast(0)),
              pageCount = result.session.pageCount,
              isFavorite = book.isFavorite,
            )
        }

        is OpenZipResult.NeedsPassword -> {
          _isBusy.value = false
          _busyMessage.value = null
          _showHistorySheet.value = false
          _passwordPrompt.value =
            PasswordPromptState(
              session = result.session,
              bookUri = uri,
              displayName = result.session.displayName,
            )
        }

        is OpenZipResult.Failed -> {
          _isBusy.value = false
          _busyMessage.value = null
          _errorDialogMessage.value = FormatUtils.errorToMessage(app, result.error)
        }
      }
    }
  }

  fun submitPassword(passwordInput: String) {
    val prompt = _passwordPrompt.value ?: return
    if (prompt.isVerifying) return
    val app = getApplication<Application>()

    if (passwordInput.isEmpty()) {
      _passwordPrompt.update {
        it?.copy(errorMessage = app.getString(R.string.password_wrong))
      }
      return
    }

    val chars = passwordInput.toCharArray()
    _passwordPrompt.update { it?.copy(isVerifying = true, errorMessage = null) }

    viewModelScope.launch {
      val error = prompt.session.verifyAndSetPassword(chars)
      chars.fill('\u0000')

      if (error == null) {
        // Save password once in app's private data folder (files/senhas.txt)
        repository.savePassword(
          bookUri = prompt.bookUri.toString(),
          displayName = prompt.session.displayName,
          password = passwordInput,
        )
        // Generate & save thumbnail using the first .webp image inside this ZIP
        val coverBitmap = prompt.session.extractFirstPageThumbnail(420)
        val coverPath =
          if (coverBitmap != null) {
            repository.saveCoverFromBitmap(prompt.bookUri.toString(), coverBitmap)
          } else {
            null
          }
        val book =
          repository.recordOpenedBook(
            uri = prompt.bookUri,
            displayName = prompt.session.displayName,
            pageCount = prompt.session.pageCount,
            isEncrypted = true,
            coverPath = coverPath,
          )
        _passwordPrompt.value = null
        refreshCacheAndPasswords()
        _activeReader.value =
          ReaderState(
            session = prompt.session,
            bookUri = book.uri,
            title = book.displayName,
            initialPageIndex = book.lastPageIndex.coerceIn(0, (prompt.session.pageCount - 1).coerceAtLeast(0)),
            currentPageIndex = book.lastPageIndex.coerceIn(0, (prompt.session.pageCount - 1).coerceAtLeast(0)),
            pageCount = prompt.session.pageCount,
            isFavorite = book.isFavorite,
          )
      } else {
        val message =
          if (error is ZipError.WrongPassword) {
            app.getString(R.string.password_wrong)
          } else {
            FormatUtils.errorToMessage(app, error)
          }
        _passwordPrompt.update {
          it?.copy(isVerifying = false, errorMessage = message)
        }
      }
    }
  }

  fun cancelPasswordPrompt() {
    closePasswordPromptInternal()
  }

  fun onReaderPageChanged(pageIndex: Int) {
    val reader = _activeReader.value ?: return
    val clamped = pageIndex.coerceIn(0, (reader.pageCount - 1).coerceAtLeast(0))
    if (reader.currentPageIndex != clamped) {
      _activeReader.update { it?.copy(currentPageIndex = clamped) }
    }
    viewModelScope.launch(Dispatchers.IO) {
      repository.updateProgress(reader.bookUri, clamped)
    }
  }

  fun closeReader() {
    val reader = _activeReader.value
    if (reader != null) {
      viewModelScope.launch(Dispatchers.IO) {
        repository.updateProgress(reader.bookUri, reader.currentPageIndex)
      }
    }
    closeActiveReaderInternal()
    viewModelScope.launch { refreshCacheAndPasswords() }
  }

  fun handlePickedFolderUri(treeUri: Uri) {
    takePersistableReadPermission(treeUri)
    val app = getApplication<Application>()
    viewModelScope.launch {
      _isRefreshing.value = true
      _scanProgress.value = null
      try {
        val summary =
          repository.addOrScanFolder(
            treeUri = treeUri,
            forceRegenerateCovers = false,
            onProgress = { progress -> _scanProgress.value = progress },
          )
        _currentTab.value = AppTab.BOOKS
        refreshCacheAndPasswords()
        emitSnackbar(
          app.getString(R.string.msg_folder_added, summary.zipsFound, summary.thumbnailsCreated)
        )
      } catch (_: Exception) {
        _errorDialogMessage.value = app.getString(R.string.error_folder_access)
      } finally {
        _scanProgress.value = null
        _isRefreshing.value = false
      }
    }
  }

  fun refreshLibrary(forceRegenerateCovers: Boolean = false) {
    if (_isRefreshing.value) return
    val app = getApplication<Application>()
    viewModelScope.launch {
      _isRefreshing.value = true
      _scanProgress.value = null
      _showSettingsSheet.value = false
      try {
        val hasAccess = hasAllFilesPermission(app)
        val summary =
          repository.scanAllAndGenerateThumbnails(
            hasAllFilesAccess = hasAccess,
            forceRegenerate = forceRegenerateCovers,
            onProgress = { progress -> _scanProgress.value = progress },
          )
        refreshCacheAndPasswords()
        emitSnackbar(
          app.getString(
            R.string.scan_done_message,
            summary.zipsFound,
            summary.thumbnailsCreated,
          )
        )
      } finally {
        _scanProgress.value = null
        _isRefreshing.value = false
      }
    }
  }

  private fun takePersistableReadPermission(uri: Uri) {
    try {
      getApplication<Application>().contentResolver.takePersistableUriPermission(
        uri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION,
      )
    } catch (_: Exception) {
      // Some document providers don't support persistable grants; session still works immediately.
    }
  }

  private suspend fun refreshCacheAndPasswords() {
    _cacheSizeBytes.value = repository.getCacheSizeBytes()
    _savedPasswords.value = repository.getSavedPasswords()
  }

  private fun emitSnackbar(message: String) {
    _snackbarEvents.tryEmit(message)
  }

  private fun closeActiveReaderInternal() {
    val current = _activeReader.value
    _activeReader.value = null
    if (current != null) {
      viewModelScope.launch(Dispatchers.IO) {
        current.session.close()
      }
    }
  }

  private fun closePasswordPromptInternal() {
    val current = _passwordPrompt.value
    _passwordPrompt.value = null
    if (current != null) {
      viewModelScope.launch(Dispatchers.IO) {
        current.session.close()
      }
    }
  }

  override fun onCleared() {
    _activeReader.value?.session?.close()
    _passwordPrompt.value?.session?.close()
    super.onCleared()
  }

  private fun sortBooks(books: List<BookEntity>, option: SortOption): List<BookEntity> =
    when (option) {
      SortOption.RECENT ->
        books.sortedWith(compareByDescending<BookEntity> { it.lastOpenedAt }.thenByDescending { it.addedAt })
      SortOption.NAME_ASC -> books.sortedBy { it.displayName.lowercase() }
      SortOption.NAME_DESC -> books.sortedByDescending { it.displayName.lowercase() }
      SortOption.ADDED -> books.sortedByDescending { it.addedAt }
      SortOption.PAGES ->
        books.sortedWith(compareByDescending<BookEntity> { it.pageCount }.thenBy { it.displayName.lowercase() })
      SortOption.PROGRESS ->
        books.sortedByDescending {
          if (it.pageCount > 1) it.lastPageIndex.toFloat() / (it.pageCount - 1).toFloat() else 0f
        }
    }

  private data class BaseLibraryData(
    val allBooks: List<BookEntity>,
    val favBooks: List<BookEntity>,
    val historyBooks: List<BookEntity>,
    val folders: List<FolderEntity>,
    val settings: AppSettings,
  )

  private data class NavFilterState(
    val tab: AppTab,
    val selectedFolder: FolderEntity?,
    val isSearchActive: Boolean,
    val searchQuery: String,
  )

  private data class OverlayStateA(
    val isBusy: Boolean,
    val busyMessage: String?,
    val isRefreshing: Boolean,
    val scanProgress: ScanProgress?,
    val cacheSizeBytes: Long,
  )

  private data class OverlayStateB(
    val showSortSheet: Boolean,
    val showHistorySheet: Boolean,
    val showSettingsSheet: Boolean,
    val showFolderPermissionDialog: Boolean,
    val infoBook: BookEntity?,
  )

  companion object {
    fun hasAllFilesPermission(context: Context): Boolean {
      return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
      } else {
        ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.READ_EXTERNAL_STORAGE,
        ) == PackageManager.PERMISSION_GRANTED
      }
    }
  }
}
