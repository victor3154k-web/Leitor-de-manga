package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import com.example.ui.components.AppIcons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppTab
import com.example.ui.LibraryViewModel
import com.example.ui.components.BookInfoDialog
import com.example.ui.components.ErrorAlertDialog
import com.example.ui.components.ExportPasswordsConfirmDialog
import com.example.ui.components.FolderPermissionDialog
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.ImportPasswordsPreviewDialog
import com.example.ui.components.LegacyMigrationDialog
import com.example.ui.components.PasswordUnlockDialog
import com.example.ui.components.PublicPlaintextConfirmDialog
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.SortBottomSheet
import com.example.ui.screens.ActionPillsRow
import com.example.ui.screens.BooksCollectionContent
import com.example.ui.screens.FoldersTabContent
import com.example.ui.screens.LeitorFloatingDock
import com.example.ui.screens.LeitorNavigationRail
import com.example.ui.screens.LibraryHeader
import com.example.ui.screens.ReaderScreen
import com.example.ui.theme.AccentWhite
import com.example.ui.theme.AppMotion
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.LeitorZipTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.TextPrimary

class MainActivity : ComponentActivity() {
  private val libraryViewModel: LibraryViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      LeitorZipTheme {
        LeitorZipApp(viewModel = libraryViewModel)
      }
    }
  }

  override fun onTrimMemory(level: Int) {
    super.onTrimMemory(level)
    if (level >= TRIM_MEMORY_UI_HIDDEN) {
      libraryViewModel.onTrimMemory()
    }
  }
}

@Composable
private fun LeitorZipApp(viewModel: LibraryViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val passwordPrompt by viewModel.passwordPrompt.collectAsStateWithLifecycle()
  val activeReader by viewModel.activeReader.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var waitingForAllFilesPermission by remember { mutableStateOf(false) }

  val openZipLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
      if (uri != null) {
        viewModel.handlePickedZipUri(uri)
      }
    }

  val publicPasswordTreeLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
      if (uri != null) {
        viewModel.handlePickedPublicPasswordTree(uri)
      }
    }

  val importPasswordsLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
      if (uri != null) {
        viewModel.previewPasswordImport(uri)
      }
    }

  val exportPasswordsLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri: Uri? ->
      if (uri != null) {
        viewModel.exportPasswords(uri)
      }
    }

  val readPermissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
      if (granted) {
        viewModel.onAllFilesPermissionGranted()
      } else {
        viewModel.refreshPermissionState()
      }
    }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissionState()
        if (waitingForAllFilesPermission) {
          waitingForAllFilesPermission = false
          if (LibraryViewModel.hasAllFilesPermission(context)) {
            viewModel.onAllFilesPermissionGranted()
          }
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val launchOpenFile: () -> Unit = {
    openZipLauncher.launch(
      arrayOf(
        "application/zip",
        "application/x-zip-compressed",
        "application/octet-stream",
        "*/*",
      )
    )
  }

  val launchAllFilesPermission: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      waitingForAllFilesPermission = true
      val appIntent =
        Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
          data = Uri.parse("package:${context.packageName}")
        }
      val started = runCatching { context.startActivity(appIntent) }.isSuccess
      if (!started) {
        runCatching {
          context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
        }
      }
    } else {
      readPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
  }

  LaunchedEffect(viewModel) {
    viewModel.snackbarEvents.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  LaunchedEffect(viewModel) {
    viewModel.launchPublicTreePickerEvents.collect {
      publicPasswordTreeLauncher.launch(null)
    }
  }

  Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
    val currentReader = activeReader
    if (currentReader != null) {
      ReaderScreen(
        reader = currentReader,
        settings = state.settings,
        onPageChanged = viewModel::onReaderPageChanged,
        onSelectReadingMode = viewModel::updateReadingMode,
        onSelectFitMode = viewModel::updateImageFitMode,
        onToggleRtl = viewModel::updateReadingDirection,
        onToggleFavorite = viewModel::toggleCurrentReaderFavorite,
        onExit = viewModel::closeReader,
      )
    } else {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp
        val gridColumns =
          when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
          }

        Scaffold(
          containerColor = ObsidianBg,
          contentWindowInsets = WindowInsets(0, 0, 0, 0),
          snackbarHost = {
            SnackbarHost(
              hostState = snackbarHostState,
              modifier = Modifier.padding(bottom = 12.dp),
            ) { data ->
              Snackbar(
                snackbarData = data,
                containerColor = SurfaceCardElevated,
                contentColor = TextPrimary,
                actionColor = AccentWhite,
                shape = RoundedCornerShape(14.dp),
              )
            }
          },
          bottomBar = {
            if (!isExpanded) {
              LeitorFloatingDock(
                selectedTab = state.currentTab,
                onSelectTab = viewModel::selectTab,
              )
            }
          },
        ) { innerPadding ->
          Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Row(modifier = Modifier.fillMaxSize()) {
              if (isExpanded) {
                LeitorNavigationRail(
                  selectedTab = state.currentTab,
                  onSelectTab = viewModel::selectTab,
                  modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                )
              }

              Column(
                modifier =
                  Modifier.weight(1f)
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars),
              ) {
                LibraryHeader(
                  state = state,
                  onBackFromFolder = viewModel::closeFolderDetail,
                  onToggleSearch = viewModel::toggleSearch,
                  onSearchQueryChange = viewModel::updateSearchQuery,
                  onOpenHistory = { viewModel.setHistorySheetVisible(true) },
                  onOpenSort = { viewModel.setSortSheetVisible(true) },
                  onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
                )

                ActionPillsRow(
                  isGridView = state.settings.isGridView,
                  isRefreshing = state.isRefreshing,
                  onOpenFile = launchOpenFile,
                  onScanZips = { viewModel.requestScanOrPermission(forceRegenerateCovers = false) },
                  onToggleView = viewModel::toggleGridView,
                )

                val booksGridState = rememberLazyGridState()
                val booksListState = rememberLazyListState()
                val foldersListState = rememberLazyListState()
                val favGridState = rememberLazyGridState()
                val favListState = rememberLazyListState()

                AnimatedContent(
                  targetState = state.currentTab,
                  transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val slidePx = if (forward) 36 else -36
                    (slideInHorizontally(animationSpec = tween(190, easing = AppMotion.StandardEase)) { slidePx } +
                      fadeIn(animationSpec = tween(190, easing = AppMotion.StandardEase)))
                      .togetherWith(
                        fadeOut(animationSpec = tween(120, easing = AppMotion.ExitEase))
                      )
                  },
                  label = "tab_directional_slide",
                  modifier = Modifier.weight(1f),
                ) { activeTab ->
                  when (activeTab) {
                    AppTab.BOOKS -> {
                      BooksCollectionContent(
                        books = state.books,
                        isGridView = state.settings.isGridView,
                        columnsCount = gridColumns,
                        isRefreshing = state.isRefreshing,
                        scanProgress = state.scanProgress,
                        onCancelScan = viewModel::cancelScan,
                        continueReadingBook = state.continueReadingBook,
                        showLimitedAccessBanner = !state.hasAllFilesAccess && state.books.isNotEmpty(),
                        onGrantAccessClick = { viewModel.setFolderPermissionDialogVisible(true) },
                        emptyTitle =
                          if (state.searchQuery.isNotBlank()) stringResource(R.string.empty_search_title)
                          else stringResource(R.string.empty_books_title),
                        emptyDesc =
                          if (state.searchQuery.isNotBlank()) stringResource(R.string.empty_search_desc)
                          else stringResource(R.string.empty_books_desc),
                        emptyIcon =
                          if (state.searchQuery.isNotBlank()) Icons.Rounded.Search
                          else AppIcons.MenuBook,
                        primaryButtonText =
                          if (state.searchQuery.isBlank()) stringResource(R.string.action_open_file_full)
                          else null,
                        onPrimaryClick = if (state.searchQuery.isBlank()) launchOpenFile else null,
                        secondaryButtonText =
                          if (state.searchQuery.isBlank()) stringResource(R.string.action_scan_zips)
                          else null,
                        onSecondaryClick =
                          if (state.searchQuery.isBlank()) {
                            { viewModel.requestScanOrPermission(forceRegenerateCovers = false) }
                          } else null,
                        onOpenBook = viewModel::openBook,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onShowInfo = { viewModel.setInfoBook(it) },
                        onBlacklistBook = viewModel::addToBlacklist,
                        onRemoveBook = viewModel::removeBook,
                        isInitialLoading = state.isInitialLoading,
                        gridState = booksGridState,
                        listState = booksListState,
                        modifier = Modifier.fillMaxSize(),
                      )
                    }

                    AppTab.FOLDERS -> {
                      FoldersTabContent(
                        state = state,
                        gridColumns = gridColumns,
                        onOpenFolder = viewModel::openFolder,
                        onCloseFolder = viewModel::closeFolderDetail,
                        onRemoveFolder = viewModel::removeFolder,
                        onRequestFolderPermission = { viewModel.setFolderPermissionDialogVisible(true) },
                        onCancelScan = viewModel::cancelScan,
                        onOpenFile = launchOpenFile,
                        onOpenBook = viewModel::openBook,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onShowInfo = { viewModel.setInfoBook(it) },
                        onBlacklistBook = viewModel::addToBlacklist,
                        onRemoveBook = viewModel::removeBook,
                        foldersListState = foldersListState,
                        modifier = Modifier.fillMaxSize(),
                      )
                    }

                    AppTab.FAVORITES -> {
                      BooksCollectionContent(
                        books = state.favoriteBooks,
                        isGridView = state.settings.isGridView,
                        columnsCount = gridColumns,
                        isRefreshing = state.isRefreshing,
                        scanProgress = state.scanProgress,
                        onCancelScan = viewModel::cancelScan,
                        emptyTitle =
                          if (state.searchQuery.isNotBlank()) stringResource(R.string.empty_search_title)
                          else stringResource(R.string.empty_favorites_title),
                        emptyDesc =
                          if (state.searchQuery.isNotBlank()) stringResource(R.string.empty_search_desc)
                          else stringResource(R.string.empty_favorites_desc),
                        emptyIcon =
                          if (state.searchQuery.isNotBlank()) Icons.Rounded.Search
                          else Icons.Rounded.Star,
                        primaryButtonText = null,
                        onPrimaryClick = null,
                        secondaryButtonText = null,
                        onSecondaryClick = null,
                        onOpenBook = viewModel::openBook,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onShowInfo = { viewModel.setInfoBook(it) },
                        onBlacklistBook = viewModel::addToBlacklist,
                        onRemoveBook = viewModel::removeBook,
                        isInitialLoading = state.isInitialLoading,
                        gridState = favGridState,
                        listState = favListState,
                        modifier = Modifier.fillMaxSize(),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    if (state.isBusy) {
      Box(
        modifier = Modifier.fillMaxSize().background(Color(0xB8000000)),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = SurfaceCardElevated,
          border = BorderStroke(1.dp, BorderStrong),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            CircularProgressIndicator(
              color = AccentWhite,
              strokeWidth = 3.dp,
              modifier = Modifier.size(34.dp),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = state.busyMessage ?: stringResource(R.string.reader_loading_book),
              color = TextPrimary,
            )
          }
        }
      }
    }
  }

  passwordPrompt?.let { prompt ->
    PasswordUnlockDialog(
      state = prompt,
      onUnlock = viewModel::submitPassword,
      onCancel = viewModel::cancelPasswordPrompt,
    )
  }

  if (state.showSortSheet) {
    SortBottomSheet(
      selectedOption = state.settings.sortOption,
      onSelect = viewModel::setSortOption,
      onDismiss = { viewModel.setSortSheetVisible(false) },
    )
  }

  if (state.showHistorySheet) {
    HistoryBottomSheet(
      historyBooks = state.historyBooks,
      onOpenBook = viewModel::openBook,
      onClearHistory = viewModel::clearHistory,
      onDismiss = { viewModel.setHistorySheetVisible(false) },
    )
  }

  if (state.showSettingsSheet) {
    SettingsBottomSheet(
      settings = state.settings,
      cacheSizeBytes = state.cacheSizeBytes,
      savedPasswords = state.savedPasswords,
      passwordStatus = state.passwordStatus,
      blacklist = state.blacklist,
      onToggleRtl = viewModel::updateReadingDirection,
      onToggleTapEdges = viewModel::updateTapEdges,
      onToggleKeepScreenOn = viewModel::updateKeepScreenOn,
      onTogglePureBlackBg = viewModel::updatePureBlackReaderBg,
      onSwitchToProtected = viewModel::switchToProtectedMode,
      onRequestSwitchToPublic = viewModel::requestSwitchToPublicMode,
      onChangePublicFolder = { publicPasswordTreeLauncher.launch(null) },
      onUpdatePublicFileName = viewModel::updatePublicPasswordFileName,
      onOpenLegacyMigration = viewModel::openLegacyMigrationDialog,
      onResetKeystore = viewModel::resetCorruptedKeystore,
      onImportPasswords = { importPasswordsLauncher.launch(arrayOf("text/plain", "*/*")) },
      onRequestExportPasswords = viewModel::requestExportPasswords,
      onRescanAll = { viewModel.refreshLibrary(forceRegenerateCovers = true) },
      onRemovePassword = viewModel::removeSavedPassword,
      onClearPasswords = viewModel::clearSavedPasswords,
      onRestoreFromBlacklist = viewModel::removeFromBlacklist,
      onClearBlacklist = viewModel::clearBlacklist,
      onClearCaches = viewModel::clearCaches,
      onDismiss = { viewModel.setSettingsSheetVisible(false) },
    )
  }

  if (state.showFolderPermissionDialog) {
    FolderPermissionDialog(
      onAllow = {
        viewModel.setFolderPermissionDialogVisible(false)
        launchAllFilesPermission()
      },
      onDismiss = { viewModel.setFolderPermissionDialogVisible(false) },
    )
  }

  if (state.showPublicModeConfirmDialog) {
    PublicPlaintextConfirmDialog(
      onConfirm = viewModel::confirmEnablePublicModeAndPickFolder,
      onDismiss = viewModel::cancelPublicModeConfirm,
    )
  }

  if (state.showLegacyMigrationDialog) {
    LegacyMigrationDialog(
      legacyCount = state.passwordStatus.legacyFileCount,
      onMigrate = viewModel::migrateLegacyPasswords,
      onDismiss = viewModel::dismissLegacyMigrationDialog,
    )
  }

  state.importPreview?.let { preview ->
    ImportPasswordsPreviewDialog(
      preview = preview,
      onConfirm = viewModel::confirmPasswordImport,
      onDismiss = viewModel::cancelPasswordImport,
    )
  }

  if (state.showExportConfirmDialog) {
    ExportPasswordsConfirmDialog(
      onConfirm = {
        viewModel.dismissExportConfirm()
        exportPasswordsLauncher.launch(state.settings.publicPasswordFileName)
      },
      onDismiss = viewModel::dismissExportConfirm,
    )
  }

  state.infoBook?.let { book ->
    BookInfoDialog(
      book = book,
      onDismiss = { viewModel.setInfoBook(null) },
    )
  }

  state.errorDialogMessage?.let { message ->
    ErrorAlertDialog(
      message = message,
      onDismiss = viewModel::dismissErrorDialog,
    )
  }
}
