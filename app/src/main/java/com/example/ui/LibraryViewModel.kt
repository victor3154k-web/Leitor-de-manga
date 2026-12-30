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
import com.example.data.local.BlacklistEntity
import com.example.data.local.BookEntity
import com.example.data.local.FolderEntity
import com.example.data.local.LibraryDatabase
import com.example.data.local.ParsedImportPreview
import com.example.data.local.PasswordManager
import com.example.data.local.PasswordStoreStatus
import com.example.data.local.SavedPasswordEntry
import com.example.data.local.SettingsDataStore
import com.example.data.model.AppSettings
import com.example.data.model.ImageFitMode
import com.example.data.model.PasswordStorageMode
import com.example.data.model.ReadingMode
import com.example.data.model.SortOption
import com.example.data.model.ZipError
import com.example.data.repository.LibraryRepository
import com.example.data.repository.ScanProgress
import com.example.data.zip.OpenZipResult
import com.example.data.zip.ZipBookSession
import com.example.data.zip.ZipRepository
import com.example.ui.components.CoverBitmapCache
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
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
  val continueReadingBook: BookEntity? = null,
  val favoriteBooks: List<BookEntity> = emptyList(),
  val folderBooks: List<BookEntity> = emptyList(),
  val historyBooks: List<BookEntity> = emptyList(),
  val folders: List<FolderEntity> = emptyList(),
  val blacklist: List<BlacklistEntity> = emptyList(),
  val settings: AppSettings = AppSettings(),
  val hasAllFilesAccess: Boolean = false,
  val isInitialLoading: Boolean = true,
  val isBusy: Boolean = false,
  val busyMessage: String? = null,
  val isRefreshing: Boolean = false,
  val scanProgress: ScanProgress? = null,
  val cacheSizeBytes: Long = 0L,
  val savedPasswords: List<SavedPasswordEntry> = emptyList(),
  val passwordStatus: PasswordStoreStatus =
    PasswordStoreStatus(
      mode = PasswordStorageMode.PROTECTED,
      entryCount = 0,
      publicTreeUri = null,
      publicFileName = SettingsDataStore.DEFAULT_PUBLIC_PASSWORD_FILE_NAME,
      legacyFileCount = 0,
    ),
  val importPreview: ParsedImportPreview? = null,
  val showSortSheet: Boolean = false,
  val showHistorySheet: Boolean = false,
  val showSettingsSheet: Boolean = false,
  val showFolderPermissionDialog: Boolean = false,
  val showPublicModeConfirmDialog: Boolean = false,
  val showLegacyMigrationDialog: Boolean = false,
  val showExportConfirmDialog: Boolean = false,
  val infoBook: BookEntity? = null,
  val errorDialogMessage: String? = null,
)

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

  private val database = LibraryDatabase.getInstance(application)
  private val settingsStore = SettingsDataStore(application)
  private val zipRepository = ZipRepository(application)
  private val passwordManager = PasswordManager(application, settingsStore)
  private val repository =
    LibraryRepository(database.libraryDao(), settingsStore, zipRepository, passwordManager)

  private val initialHasAllFiles = hasAllFilesPermission(application)
  private val _currentTab = MutableStateFlow(AppTab.BOOKS)
  private val _selectedFolder = MutableStateFlow<FolderEntity?>(null)
  private val _isSearchActive = MutableStateFlow(false)
  private val _searchQuery = MutableStateFlow("")
  private val _hasAllFilesAccess = MutableStateFlow(initialHasAllFiles)
  private val _isBusy = MutableStateFlow(false)
  private val _busyMessage = MutableStateFlow<String?>(null)
  private val _isRefreshing = MutableStateFlow(false)
  private val _scanProgress = MutableStateFlow<ScanProgress?>(null)
  private val _cacheSizeBytes = MutableStateFlow(0L)
  private val _savedPasswords = MutableStateFlow<List<SavedPasswordEntry>>(emptyList())
  private val _passwordStatus =
    MutableStateFlow(
      PasswordStoreStatus(
        mode = PasswordStorageMode.PROTECTED,
        entryCount = 0,
        publicTreeUri = null,
        publicFileName = SettingsDataStore.DEFAULT_PUBLIC_PASSWORD_FILE_NAME,
        legacyFileCount = 0,
      )
    )
  private val _importPreview = MutableStateFlow<ParsedImportPreview?>(null)
  private val _showSortSheet = MutableStateFlow(false)
  private val _showHistorySheet = MutableStateFlow(false)
  private val _showSettingsSheet = MutableStateFlow(false)
  private val _showFolderPermissionDialog = MutableStateFlow(false)
  private val _showPublicModeConfirmDialog = MutableStateFlow(false)
  private val _showLegacyMigrationDialog = MutableStateFlow(false)
  private val _showExportConfirmDialog = MutableStateFlow(false)
  private val _infoBook = MutableStateFlow<BookEntity?>(null)
  private val _errorDialogMessage = MutableStateFlow<String?>(null)

  private var scanJob: Job? = null

  private val _passwordPrompt = MutableStateFlow<PasswordPromptState?>(null)
  val passwordPrompt: StateFlow<PasswordPromptState?> = _passwordPrompt.asStateFlow()

  private val _activeReader = MutableStateFlow<ReaderState?>(null)
  val activeReader: StateFlow<ReaderState?> = _activeReader.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  private val _launchPublicTreePickerEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 2)
  val launchPublicTreePickerEvents: SharedFlow<Unit> = _launchPublicTreePickerEvents.asSharedFlow()

  // Single query on the `books` table; favorites & history are derived in memory on Default dispatcher
  // so cold start executes 3 SQLite queries instead of 5 and emits atomically in one frame.
  private val baseDataFlow =
    combine(
      repository.allBooks,
      repository.allFolders,
      repository.settings,
    ) { allBooks, folders, settings ->
      BaseLibraryData(allBooks, folders, settings)
    }

  private val sortedLibraryFlow =
    combine(
      baseDataFlow,
      _searchQuery.map { it.trim() }.distinctUntilChanged(),
      _selectedFolder,
    ) { data, query, selectedFolder ->
      val sortedBooks = sortBooks(data.allBooks, data.settings.sortOption)
      val filteredBooks =
        if (query.isEmpty()) sortedBooks
        else sortedBooks.filter { it.displayName.contains(query, ignoreCase = true) }

      val continueBook =
        if (query.isEmpty()) {
          data.allBooks
            .filter { it.lastOpenedAt > 0L && it.pageCount > 0 && it.lastPageIndex < it.pageCount - 1 }
            .maxByOrNull { it.lastOpenedAt }
        } else {
          null
        }

      val filteredFavs =
        filteredBooks.filter { it.isFavorite }

      val historyList =
        data.allBooks
          .filter { it.lastOpenedAt > 0L }
          .sortedByDescending { it.lastOpenedAt }
          .take(50)

      val currentFolder = selectedFolder?.let { sel ->
        data.folders.firstOrNull { it.uri == sel.uri }
      }
      val folderList =
        if (currentFolder != null) {
          filteredBooks.filter { it.folderUri == currentFolder.uri }
        } else {
          emptyList()
        }

      SortedLibraryData(
        data = data,
        filteredBooks = filteredBooks,
        continueReadingBook = continueBook,
        filteredFavorites = filteredFavs,
        historyBooks = historyList,
        currentFolder = currentFolder,
        folderBooks = folderList,
      )
    }.flowOn(Dispatchers.Default)

  private val navAndFilterFlow =
    combine(
      _currentTab,
      _isSearchActive,
      _searchQuery,
      _hasAllFilesAccess,
    ) { tab, searchActive, query, hasAccess ->
      NavFilterState(tab, searchActive, query, hasAccess)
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

  private val sheetAndDialogFlow =
    combine(
      combine(_showSortSheet, _showHistorySheet, _showSettingsSheet, _showFolderPermissionDialog) { s, h, st, p ->
        SheetFlags(s, h, st, p)
      },
      combine(_showPublicModeConfirmDialog, _showLegacyMigrationDialog, _showExportConfirmDialog) { pub, leg, exp ->
        PwdDialogFlags(pub, leg, exp)
      },
      _infoBook,
      _errorDialogMessage,
    ) { sheets, pwdFlags, infoBook, errMsg ->
      OverlayStateB(sheets, pwdFlags, infoBook, errMsg)
    }

  private val passwordMetaFlow =
    combine(_savedPasswords, _passwordStatus, _importPreview, repository.blacklist) { list, status, preview, blacklist ->
      PasswordAndBlacklistMeta(list, status, preview, blacklist)
    }

  val uiState: StateFlow<LibraryUiState> =
    combine(
      sortedLibraryFlow,
      navAndFilterFlow,
      overlayFlow,
      sheetAndDialogFlow,
      passwordMetaFlow,
    ) { sorted, nav, ovA, ovB, pwdMeta ->
      LibraryUiState(
        currentTab = nav.tab,
        selectedFolder = sorted.currentFolder,
        isSearchActive = nav.isSearchActive,
        searchQuery = nav.searchQuery,
        books = sorted.filteredBooks,
        continueReadingBook = sorted.continueReadingBook,
        favoriteBooks = sorted.filteredFavorites,
        folderBooks = sorted.folderBooks,
        historyBooks = sorted.historyBooks,
        folders = sorted.data.folders,
        blacklist = pwdMeta.blacklist,
        settings = sorted.data.settings,
        hasAllFilesAccess = nav.hasAllFilesAccess,
        isInitialLoading = false,
        isBusy = ovA.isBusy,
        busyMessage = ovA.busyMessage,
        isRefreshing = ovA.isRefreshing,
        scanProgress = ovA.scanProgress,
        cacheSizeBytes = ovA.cacheSizeBytes,
        savedPasswords = pwdMeta.entries,
        passwordStatus = pwdMeta.status,
        importPreview = pwdMeta.importPreview,
        showSortSheet = ovB.sheets.showSort,
        showHistorySheet = ovB.sheets.showHistory,
        showSettingsSheet = ovB.sheets.showSettings,
        showFolderPermissionDialog = ovB.sheets.showFolderPermission,
        showPublicModeConfirmDialog = ovB.pwdFlags.showPublicConfirm,
        showLegacyMigrationDialog = ovB.pwdFlags.showLegacyMigration,
        showExportConfirmDialog = ovB.pwdFlags.showExportConfirm,
        infoBook = ovB.infoBook,
        errorDialogMessage = ovB.errorMessage,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = LibraryUiState(hasAllFilesAccess = initialHasAllFiles, isInitialLoading = true),
    )

  init {
    // Defer non-critical orphaned temp cleanup so cold start renders and decodes visible covers first.
    // Keystore decryption, password status, and cache size walk run lazily when Settings opens.
    viewModelScope.launch {
      delay(2_500L)
      repository.cleanupTempZipCache()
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

  fun refreshPermissionState() {
    _hasAllFilesAccess.value = hasAllFilesPermission(getApplication())
  }

  fun onTrimMemory() {
    _activeReader.value?.session?.trimMemory()
    CoverBitmapCache.trimHalf()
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
    val granted = hasAllFilesPermission(getApplication())
    _hasAllFilesAccess.value = granted
    if (!granted) {
      _showFolderPermissionDialog.value = true
    } else {
      refreshLibrary(forceRegenerateCovers = forceRegenerateCovers)
    }
  }

  fun onAllFilesPermissionGranted() {
    _hasAllFilesAccess.value = true
    refreshLibrary(forceRegenerateCovers = false)
  }

  fun setInfoBook(book: BookEntity?) {
    _infoBook.value = book
  }

  fun dismissErrorDialog() {
    _errorDialogMessage.value = null
  }

  // --- Reader Preferences ---

  fun updateReadingDirection(isRtl: Boolean) {
    viewModelScope.launch { repository.setRtl(isRtl) }
  }

  fun updateReadingMode(mode: ReadingMode) {
    viewModelScope.launch { repository.setReadingMode(mode) }
  }

  fun updateImageFitMode(mode: ImageFitMode) {
    viewModelScope.launch { repository.setImageFitMode(mode) }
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

  // --- Password Storage Modes, Migration, Import & Export ---

  fun requestSwitchToPublicMode() {
    _showPublicModeConfirmDialog.value = true
  }

  fun cancelPublicModeConfirm() {
    _showPublicModeConfirmDialog.value = false
  }

  fun confirmEnablePublicModeAndPickFolder() {
    _showPublicModeConfirmDialog.value = false
    _launchPublicTreePickerEvents.tryEmit(Unit)
  }

  fun handlePickedPublicPasswordTree(treeUri: Uri) {
    val app = getApplication<Application>()
    try {
      app.contentResolver.takePersistableUriPermission(
        treeUri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
      )
    } catch (_: Exception) {
      // Provider may not support persistable RW grants; immediate access still attempted
    }
    viewModelScope.launch {
      val currentName = uiState.value.settings.publicPasswordFileName
      repository.setPublicPasswordLocation(treeUri.toString(), currentName)
      repository.setPasswordStorageMode(PasswordStorageMode.PUBLIC_FILE)
      refreshCacheAndPasswords()
      emitSnackbar(app.getString(R.string.pwd_public_location_saved))
    }
  }

  fun updatePublicPasswordFileName(rawName: String) {
    val app = getApplication<Application>()
    val sanitized = SettingsDataStore.sanitizeFileName(rawName)
    viewModelScope.launch {
      val currentUri = uiState.value.settings.publicPasswordTreeUri
      repository.setPublicPasswordLocation(currentUri, sanitized)
      refreshCacheAndPasswords()
      emitSnackbar(app.getString(R.string.pwd_public_location_saved))
    }
  }

  fun switchToProtectedMode() {
    viewModelScope.launch {
      repository.setPasswordStorageMode(PasswordStorageMode.PROTECTED)
      refreshCacheAndPasswords()
    }
  }

  fun openLegacyMigrationDialog() {
    _showLegacyMigrationDialog.value = true
  }

  fun dismissLegacyMigrationDialog() {
    _showLegacyMigrationDialog.value = false
  }

  fun migrateLegacyPasswords(deleteLegacyAfter: Boolean) {
    val app = getApplication<Application>()
    _showLegacyMigrationDialog.value = false
    viewModelScope.launch {
      val count = repository.migrateLegacyPasswords(deleteLegacyAfter)
      refreshCacheAndPasswords()
      emitSnackbar(app.getString(R.string.pwd_legacy_migrated_msg, count))
    }
  }

  fun resetCorruptedKeystore() {
    val app = getApplication<Application>()
    viewModelScope.launch {
      repository.resetCorruptedProtectedKeyAndStore()
      refreshCacheAndPasswords()
      emitSnackbar(app.getString(R.string.pwd_keystore_reset_done))
    }
  }

  fun previewPasswordImport(uri: Uri) {
    viewModelScope.launch {
      val preview = repository.buildImportPreview(uri)
      if (preview.errorMessage != null) {
        _errorDialogMessage.value = preview.errorMessage
      } else {
        _importPreview.value = preview
      }
    }
  }

  fun confirmPasswordImport() {
    val preview = _importPreview.value ?: return
    val app = getApplication<Application>()
    _importPreview.value = null
    viewModelScope.launch {
      val added = repository.confirmImportPasswords(preview.newEntries)
      refreshCacheAndPasswords()
      emitSnackbar(app.getString(R.string.pwd_import_done, added))
    }
  }

  fun cancelPasswordImport() {
    _importPreview.value = null
  }

  fun requestExportPasswords() {
    _showExportConfirmDialog.value = true
  }

  fun dismissExportConfirm() {
    _showExportConfirmDialog.value = false
  }

  fun exportPasswords(uri: Uri) {
    val app = getApplication<Application>()
    viewModelScope.launch {
      val ok = repository.exportPasswordsToUri(uri)
      emitSnackbar(
        app.getString(if (ok) R.string.pwd_export_done else R.string.pwd_export_failed)
      )
    }
  }

  fun clearCaches() {
    viewModelScope.launch {
      CoverBitmapCache.evictAll()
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

  fun addToBlacklist(book: BookEntity) {
    val app = getApplication<Application>()
    viewModelScope.launch {
      repository.addToBlacklist(book)
      refreshCacheAndPasswords()
      emitSnackbar(app.getString(R.string.msg_book_blacklisted, book.displayName))
    }
  }

  fun removeFromBlacklist(entry: BlacklistEntity) {
    val app = getApplication<Application>()
    viewModelScope.launch {
      repository.removeFromBlacklist(entry)
      emitSnackbar(app.getString(R.string.msg_blacklist_restored, entry.displayName))
    }
  }

  fun clearBlacklist() {
    val app = getApplication<Application>()
    viewModelScope.launch {
      repository.clearBlacklist()
      emitSnackbar(app.getString(R.string.msg_blacklist_cleared))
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
              imageFormats = result.session.imageFormatsSummary,
              isEncrypted = result.session.isEncrypted,
              coverPath = result.coverPath,
              fileSizeBytes = result.session.fileSizeBytes,
              lastModified = result.session.lastModified,
              contentSignature = result.session.contentSignature,
            )
          _isBusy.value = false
          _busyMessage.value = null
          _showHistorySheet.value = false
          refreshCacheAndPasswords()
          val startPage =
            book.lastPageIndex.coerceIn(0, (result.session.pageCount - 1).coerceAtLeast(0))
          _activeReader.value =
            ReaderState(
              session = result.session,
              bookUri = book.uri,
              title = book.displayName,
              initialPageIndex = startPage,
              currentPageIndex = startPage,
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
        repository.savePassword(
          bookUri = prompt.bookUri.toString(),
          displayName = prompt.session.displayName,
          password = passwordInput,
        )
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
            imageFormats = prompt.session.imageFormatsSummary,
            isEncrypted = true,
            coverPath = coverPath,
            fileSizeBytes = prompt.session.fileSizeBytes,
            lastModified = prompt.session.lastModified,
            contentSignature = prompt.session.contentSignature,
          )
        _passwordPrompt.value = null
        refreshCacheAndPasswords()
        val startPage =
          book.lastPageIndex.coerceIn(0, (prompt.session.pageCount - 1).coerceAtLeast(0))
        _activeReader.value =
          ReaderState(
            session = prompt.session,
            bookUri = book.uri,
            title = book.displayName,
            initialPageIndex = startPage,
            currentPageIndex = startPage,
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

  fun refreshLibrary(forceRegenerateCovers: Boolean = false) {
    if (_isRefreshing.value) return
    val app = getApplication<Application>()
    scanJob =
      viewModelScope.launch {
        _isRefreshing.value = true
        _scanProgress.value = null
        _showSettingsSheet.value = false
        try {
          val hasAccess = hasAllFilesPermission(app)
          _hasAllFilesAccess.value = hasAccess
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
        } catch (_: CancellationException) {
          refreshCacheAndPasswords()
          emitSnackbar(app.getString(R.string.scan_cancelled_message))
        } finally {
          _scanProgress.value = null
          _isRefreshing.value = false
          scanJob = null
        }
      }
  }

  fun cancelScan() {
    scanJob?.cancel()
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
    val sizeBytes = repository.getCacheSizeBytes()
    val pwdSnapshot = repository.getPasswordSnapshot()
    _cacheSizeBytes.value = sizeBytes
    _savedPasswords.value = pwdSnapshot.entries
    _passwordStatus.value = pwdSnapshot.status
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
    scanJob?.cancel()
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
    val folders: List<FolderEntity>,
    val settings: AppSettings,
  )

  private data class SortedLibraryData(
    val data: BaseLibraryData,
    val filteredBooks: List<BookEntity>,
    val continueReadingBook: BookEntity?,
    val filteredFavorites: List<BookEntity>,
    val historyBooks: List<BookEntity>,
    val currentFolder: FolderEntity?,
    val folderBooks: List<BookEntity>,
  )

  private data class NavFilterState(
    val tab: AppTab,
    val isSearchActive: Boolean,
    val searchQuery: String,
    val hasAllFilesAccess: Boolean,
  )

  private data class OverlayStateA(
    val isBusy: Boolean,
    val busyMessage: String?,
    val isRefreshing: Boolean,
    val scanProgress: ScanProgress?,
    val cacheSizeBytes: Long,
  )

  private data class SheetFlags(
    val showSort: Boolean,
    val showHistory: Boolean,
    val showSettings: Boolean,
    val showFolderPermission: Boolean,
  )

  private data class PwdDialogFlags(
    val showPublicConfirm: Boolean,
    val showLegacyMigration: Boolean,
    val showExportConfirm: Boolean,
  )

  private data class OverlayStateB(
    val sheets: SheetFlags,
    val pwdFlags: PwdDialogFlags,
    val infoBook: BookEntity?,
    val errorMessage: String?,
  )

  private data class PasswordAndBlacklistMeta(
    val entries: List<SavedPasswordEntry>,
    val status: PasswordStoreStatus,
    val importPreview: ParsedImportPreview?,
    val blacklist: List<BlacklistEntity>,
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
