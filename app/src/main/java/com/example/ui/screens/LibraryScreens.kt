package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import com.example.ui.components.AppIcons
import com.example.ui.components.NavTabFxOverlay
import com.example.ui.components.areSystemAnimatorsEnabled
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BookEntity
import com.example.data.local.FolderEntity
import com.example.data.repository.ScanProgress
import com.example.ui.AppTab
import com.example.ui.FormatUtils
import com.example.ui.LibraryUiState
import com.example.ui.components.ActionPillButton
import com.example.ui.components.BookGridCard
import com.example.ui.components.BookListCard
import com.example.ui.components.ContinueReadingCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FolderCard
import com.example.ui.components.LimitedAccessBanner
import com.example.ui.theme.AccentContainer
import com.example.ui.theme.AccentSilver
import com.example.ui.theme.AccentWhite
import com.example.ui.theme.AppMotion
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.SurfaceBottomDock
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardSubtle
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LibraryHeader(
  state: LibraryUiState,
  onBackFromFolder: () -> Unit,
  onToggleSearch: () -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onOpenHistory: () -> Unit,
  onOpenSort: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val selectedFolder = state.selectedFolder

  val headerTitle =
    when {
      selectedFolder != null -> selectedFolder.displayName
      state.currentTab == AppTab.BOOKS -> stringResource(R.string.nav_books)
      state.currentTab == AppTab.FOLDERS -> stringResource(R.string.nav_folders)
      else -> stringResource(R.string.nav_favorites)
    }

  val coversCount =
    when {
      selectedFolder != null -> state.folderBooks.count { !it.coverPath.isNullOrBlank() }
      state.currentTab == AppTab.BOOKS -> state.books.count { !it.coverPath.isNullOrBlank() }
      state.currentTab == AppTab.FAVORITES -> state.favoriteBooks.count { !it.coverPath.isNullOrBlank() }
      else -> 0
    }

  val headerSubtitle =
    when {
      selectedFolder != null -> {
        val base = FormatUtils.formatBooksCount(context, state.folderBooks.size)
        if (coversCount > 0) stringResource(R.string.books_with_covers, base, coversCount) else base
      }
      state.currentTab == AppTab.BOOKS -> {
        val base = FormatUtils.formatBooksCount(context, state.books.size)
        if (coversCount > 0) stringResource(R.string.books_with_covers, base, coversCount) else base
      }
      state.currentTab == AppTab.FOLDERS -> FormatUtils.formatFoldersCount(context, state.folders.size)
      else -> FormatUtils.formatFavoritesCount(context, state.favoriteBooks.size)
    }

  var settingsSpinTarget by remember { mutableFloatStateOf(0f) }

  Column(modifier = modifier.fillMaxWidth().padding(top = 14.dp)) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(
            start = if (selectedFolder != null) 6.dp else 20.dp,
            end = 10.dp,
          ),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (selectedFolder != null) {
        IconButton(
          onClick = onBackFromFolder,
          modifier = Modifier.testTag("folder_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
            tint = TextPrimary,
          )
        }
      }
      Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
        AnimatedContent(
          targetState = headerTitle,
          transitionSpec = {
            fadeIn(AppMotion.enterTween()) togetherWith fadeOut(AppMotion.exitTween())
          },
          label = "header_title_anim",
        ) { title ->
          Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = headerSubtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          maxLines = 1,
        )
      }
      HeaderUtilityIcon(
        icon = if (state.isSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
        contentDescription = stringResource(R.string.action_search),
        active = state.isSearchActive,
        crossfadeIcon = true,
        onClick = onToggleSearch,
        modifier = Modifier.testTag("header_search_button"),
      )
      HeaderUtilityIcon(
        icon = AppIcons.History,
        contentDescription = stringResource(R.string.action_history),
        active = state.showHistorySheet,
        onClick = onOpenHistory,
        modifier = Modifier.testTag("header_history_button"),
      )
      HeaderUtilityIcon(
        icon = AppIcons.Sort,
        contentDescription = stringResource(R.string.action_sort),
        active = state.showSortSheet,
        onClick = onOpenSort,
        modifier = Modifier.testTag("header_sort_button"),
      )
      HeaderUtilityIcon(
        icon = Icons.Rounded.Settings,
        contentDescription = stringResource(R.string.action_settings),
        active = state.showSettingsSheet,
        targetRotation = settingsSpinTarget,
        onClick = {
          settingsSpinTarget += 45f
          onOpenSettings()
        },
        modifier = Modifier.testTag("header_settings_button"),
      )
    }

    AnimatedVisibility(
      visible = state.isSearchActive,
      enter =
        expandVertically(
          animationSpec = AppMotion.SizeEnterTween,
          expandFrom = Alignment.Top,
        ) + fadeIn(AppMotion.enterTween()),
      exit =
        shrinkVertically(
          animationSpec = AppMotion.SizeExitTween,
          shrinkTowards = Alignment.Top,
        ) + fadeOut(AppMotion.exitTween()),
    ) {
      val focusRequester = remember { FocusRequester() }
      LaunchedEffect(state.isSearchActive) {
        if (state.isSearchActive) {
          runCatching { focusRequester.requestFocus() }
        }
      }
      OutlinedTextField(
        value = state.searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = { Text(stringResource(R.string.search_hint), color = TextSecondary) },
        singleLine = true,
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = TextSecondary,
          )
        },
        trailingIcon = {
          if (state.searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchQueryChange("") }) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.action_clear),
                tint = TextSecondary,
              )
            }
          }
        },
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SurfaceCard,
            unfocusedContainerColor = SurfaceCard,
            focusedBorderColor = AccentWhite,
            unfocusedBorderColor = BorderSubtle,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = AccentWhite,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .focusRequester(focusRequester)
            .testTag("search_input"),
      )
    }
  }
}

@Composable
private fun HeaderUtilityIcon(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  active: Boolean = false,
  targetRotation: Float = 0f,
  crossfadeIcon: Boolean = false,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScaleState =
    animateFloatAsState(
      targetValue = if (isPressed) AppMotion.PressScale else 1f,
      animationSpec = AppMotion.PressSpring,
      label = "header_press_scale",
    )
  val animatedRotationState =
    animateFloatAsState(
      targetValue = targetRotation,
      animationSpec = AppMotion.enterTween(AppMotion.DurationEmphasis),
      label = "header_icon_rot",
    )
  val animatedScaleState =
    animateFloatAsState(
      targetValue = if (active) AppMotion.ActiveIconScale else 1f,
      animationSpec = AppMotion.enterTween(),
      label = "header_icon_scale",
    )

  IconButton(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier = modifier,
  ) {
    val iconTint = if (active) AccentWhite else AccentSilver
    val iconModifier =
      Modifier.size(23.dp).graphicsLayer {
        rotationZ = animatedRotationState.value
        val s = pressScaleState.value * animatedScaleState.value
        scaleX = s
        scaleY = s
      }

    if (crossfadeIcon) {
      AnimatedContent(
        targetState = icon,
        transitionSpec = {
          (fadeIn(AppMotion.enterTween()) +
            scaleIn(AppMotion.enterTween(), initialScale = 0.86f)) togetherWith
            (fadeOut(AppMotion.exitTween()) +
              scaleOut(AppMotion.exitTween(), targetScale = 0.86f))
        },
        label = "header_icon_swap",
      ) { targetIcon ->
        Icon(
          imageVector = targetIcon,
          contentDescription = contentDescription,
          tint = iconTint,
          modifier = iconModifier,
        )
      }
    } else {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = iconTint,
        modifier = iconModifier,
      )
    }
  }
}

@Composable
fun ActionPillsRow(
  isGridView: Boolean,
  isRefreshing: Boolean,
  onOpenFile: () -> Unit,
  onScanZips: () -> Unit,
  onToggleView: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier.fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    ActionPillButton(
      text = stringResource(R.string.action_open_file),
      icon = Icons.Rounded.Add,
      onClick = onOpenFile,
      emphasized = true,
      modifier = Modifier.testTag("pill_open_file"),
    )
    ActionPillButton(
      text = stringResource(R.string.action_scan_zips),
      icon = AppIcons.TravelExplore,
      onClick = onScanZips,
      isSpinning = isRefreshing,
      modifier = Modifier.testTag("pill_scan_zips"),
    )
    Surface(
      onClick = onToggleView,
      modifier = Modifier.size(48.dp).testTag("pill_toggle_view"),
      shape = RoundedCornerShape(14.dp),
      color = SurfaceCard,
      border = BorderStroke(1.dp, BorderSubtle),
    ) {
      Box(contentAlignment = Alignment.Center) {
        AnimatedContent(
          targetState = isGridView,
          transitionSpec = {
            (fadeIn(AppMotion.enterTween()) +
              scaleIn(AppMotion.enterTween(), initialScale = 0.86f)) togetherWith
              (fadeOut(AppMotion.exitTween()) +
                scaleOut(AppMotion.exitTween(), targetScale = 0.86f))
          },
          label = "view_toggle_anim",
        ) { grid ->
          Icon(
            imageVector = if (grid) AppIcons.GridView else AppIcons.ViewList,
            contentDescription = stringResource(R.string.action_toggle_view),
            tint = AccentSilver,
            modifier = Modifier.size(21.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun ScanProgressBanner(
  isRefreshing: Boolean,
  scanProgress: ScanProgress?,
  onCancelScan: () -> Unit,
) {
  AnimatedVisibility(
    visible = isRefreshing,
    enter =
      expandVertically(
        animationSpec = AppMotion.SizeEnterTween,
        expandFrom = Alignment.Top,
      ) + fadeIn(AppMotion.enterTween()),
    exit =
      shrinkVertically(
        animationSpec = AppMotion.SizeExitTween,
        shrinkTowards = Alignment.Top,
      ) + fadeOut(AppMotion.exitTween()),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp)
          .padding(bottom = 10.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(SurfaceCard)
          .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            if (scanProgress != null) {
              stringResource(
                R.string.scan_progress_label,
                scanProgress.current,
                scanProgress.total,
                scanProgress.currentName,
              )
            } else {
              stringResource(R.string.reader_loading_book)
            },
          style = MaterialTheme.typography.labelMedium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        TextButton(
          onClick = onCancelScan,
          modifier = Modifier.testTag("cancel_scan_button"),
        ) {
          Text(stringResource(R.string.action_cancel), color = AccentSilver)
        }
      }
      if (scanProgress != null) {
        LinearProgressIndicator(
          progress = {
            if (scanProgress.total > 0) {
              (scanProgress.current.toFloat() / scanProgress.total.toFloat()).coerceIn(0f, 1f)
            } else {
              0f
            }
          },
          modifier = Modifier.fillMaxWidth().padding(end = 8.dp).height(3.dp).clip(CircleShape),
          color = AccentWhite,
          trackColor = AccentContainer,
        )
      } else {
        LinearProgressIndicator(
          modifier = Modifier.fillMaxWidth().padding(end = 8.dp).height(3.dp).clip(CircleShape),
          color = AccentWhite,
          trackColor = AccentContainer,
        )
      }
    }
  }
}

@Composable
fun BooksCollectionContent(
  books: List<BookEntity>,
  isGridView: Boolean,
  columnsCount: Int,
  isRefreshing: Boolean,
  scanProgress: ScanProgress?,
  onCancelScan: () -> Unit,
  emptyTitle: String,
  emptyDesc: String,
  emptyIcon: androidx.compose.ui.graphics.vector.ImageVector,
  primaryButtonText: String?,
  onPrimaryClick: (() -> Unit)?,
  secondaryButtonText: String?,
  onSecondaryClick: (() -> Unit)?,
  onOpenBook: (BookEntity) -> Unit,
  onToggleFavorite: (BookEntity) -> Unit,
  onShowInfo: (BookEntity) -> Unit,
  onBlacklistBook: (BookEntity) -> Unit,
  onRemoveBook: (BookEntity) -> Unit,
  modifier: Modifier = Modifier,
  continueReadingBook: BookEntity? = null,
  showLimitedAccessBanner: Boolean = false,
  onGrantAccessClick: (() -> Unit)? = null,
  isInitialLoading: Boolean = false,
  gridState: LazyGridState = rememberLazyGridState(),
  listState: LazyListState = rememberLazyListState(),
) {
  Column(modifier = modifier.fillMaxSize()) {
    ScanProgressBanner(
      isRefreshing = isRefreshing,
      scanProgress = scanProgress,
      onCancelScan = onCancelScan,
    )

    if (showLimitedAccessBanner && onGrantAccessClick != null) {
      LimitedAccessBanner(
        onGrantAccess = onGrantAccessClick,
        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 10.dp),
      )
    }

    if (continueReadingBook != null) {
      ContinueReadingCard(
        book = continueReadingBook,
        onContinue = { onOpenBook(continueReadingBook) },
        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp),
      )
    }

    if (isInitialLoading && books.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize())
    } else if (books.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        contentAlignment = Alignment.Center,
      ) {
        EmptyStateView(
          icon = emptyIcon,
          title = emptyTitle,
          description = emptyDesc,
          primaryButtonText = primaryButtonText,
          onPrimaryClick = onPrimaryClick,
          secondaryButtonText = secondaryButtonText,
          onSecondaryClick = onSecondaryClick,
        )
      }
    } else if (isGridView) {
      LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(columnsCount),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(books, key = { it.uri }, contentType = { "book_grid" }) { book ->
          BookGridCard(
            book = book,
            onClick = { onOpenBook(book) },
            onToggleFavorite = { onToggleFavorite(book) },
            onShowInfo = { onShowInfo(book) },
            onBlacklist = { onBlacklistBook(book) },
            onRemove = { onRemoveBook(book) },
          )
        }
      }
    } else {
      LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(books, key = { it.uri }, contentType = { "book_list" }) { book ->
          BookListCard(
            book = book,
            onClick = { onOpenBook(book) },
            onToggleFavorite = { onToggleFavorite(book) },
            onShowInfo = { onShowInfo(book) },
            onBlacklist = { onBlacklistBook(book) },
            onRemove = { onRemoveBook(book) },
          )
        }
      }
    }
  }
}

@Composable
fun FoldersTabContent(
  state: LibraryUiState,
  gridColumns: Int,
  onOpenFolder: (FolderEntity) -> Unit,
  onCloseFolder: () -> Unit,
  onRemoveFolder: (FolderEntity) -> Unit,
  onRequestFolderPermission: () -> Unit,
  onCancelScan: () -> Unit,
  onOpenFile: () -> Unit,
  onOpenBook: (BookEntity) -> Unit,
  onToggleFavorite: (BookEntity) -> Unit,
  onShowInfo: (BookEntity) -> Unit,
  onBlacklistBook: (BookEntity) -> Unit,
  onRemoveBook: (BookEntity) -> Unit,
  modifier: Modifier = Modifier,
  foldersListState: LazyListState = rememberLazyListState(),
) {
  if (state.selectedFolder != null) {
    BackHandler(onBack = onCloseFolder)
    BooksCollectionContent(
      books = state.folderBooks,
      isGridView = state.settings.isGridView,
      columnsCount = gridColumns,
      isRefreshing = state.isRefreshing,
      scanProgress = state.scanProgress,
      onCancelScan = onCancelScan,
      emptyTitle =
        if (state.searchQuery.isNotBlank()) stringResource(R.string.empty_search_title)
        else stringResource(R.string.empty_folder_detail_title),
      emptyDesc =
        if (state.searchQuery.isNotBlank()) stringResource(R.string.empty_search_desc)
        else stringResource(R.string.empty_folder_detail_desc),
      emptyIcon = AppIcons.FolderOpen,
      primaryButtonText = if (state.searchQuery.isBlank()) stringResource(R.string.action_open_file_full) else null,
      onPrimaryClick = if (state.searchQuery.isBlank()) onOpenFile else null,
      secondaryButtonText = null,
      onSecondaryClick = null,
      onOpenBook = onOpenBook,
      onToggleFavorite = onToggleFavorite,
      onShowInfo = onShowInfo,
      onBlacklistBook = onBlacklistBook,
      onRemoveBook = onRemoveBook,
      isInitialLoading = state.isInitialLoading,
      modifier = modifier,
    )
    return
  }

  Column(modifier = modifier.fillMaxSize()) {
    ScanProgressBanner(
      isRefreshing = state.isRefreshing,
      scanProgress = state.scanProgress,
      onCancelScan = onCancelScan,
    )

    if (state.isInitialLoading && state.folders.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize())
    } else if (state.folders.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 96.dp),
        contentAlignment = Alignment.Center,
      ) {
        EmptyStateView(
          icon = AppIcons.Folder,
          title = stringResource(R.string.empty_folders_title),
          description = stringResource(R.string.empty_folders_desc),
          primaryButtonText = null,
          onPrimaryClick = null,
          secondaryButtonText = null,
          onSecondaryClick = null,
        )
      }
    } else {
      val filteredFolders =
        if (state.searchQuery.isBlank()) state.folders
        else state.folders.filter { it.displayName.contains(state.searchQuery.trim(), ignoreCase = true) }

      if (filteredFolders.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 96.dp),
          contentAlignment = Alignment.Center,
        ) {
          EmptyStateView(
            icon = Icons.Rounded.Search,
            title = stringResource(R.string.empty_search_title),
            description = stringResource(R.string.empty_search_desc),
          )
        }
      } else {
        LazyColumn(
          state = foldersListState,
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(filteredFolders, key = { it.uri }, contentType = { "folder" }) { folder ->
            FolderCard(
              folder = folder,
              onClick = { onOpenFolder(folder) },
              onRemove = { onRemoveFolder(folder) },
            )
          }
        }
      }
    }
  }
}

/**
 * Fixed full-width One UI-style bottom navigation bar modeled directly after
 * Reprodutor-de-video-:
 * - 3 equal-width vertical tabs with always-visible labels (zero reflow)
 * - 60x32dp active capsule pill with elastic pop animation
 * - Press anticipation (0.84x in 85ms down, 145ms spring up)
 * - Per-tab expressive icon motion & zero-allocation Canvas burst FX (0% cost at rest)
 */
private val NavEaseOut = CubicBezierEasing(0.16f, 0.84f, 0.44f, 1.0f)
private val NavOvershoot = CubicBezierEasing(0.34f, 1.45f, 0.64f, 1.0f)

@Composable
fun LeitorFloatingDock(
  selectedTab: AppTab,
  onSelectTab: (AppTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = SurfaceBottomDock,
    shadowElevation = 8.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)) {
      Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(BorderHairline))
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        DockTabItem(
          tab = AppTab.BOOKS,
          label = stringResource(R.string.nav_books),
          selected = selectedTab == AppTab.BOOKS,
          selectedIcon = AppIcons.MenuBook,
          unselectedIcon = AppIcons.MenuBookOutlined,
          onClick = { onSelectTab(AppTab.BOOKS) },
          modifier = Modifier.weight(1f).testTag("nav_tab_books"),
        )
        DockTabItem(
          tab = AppTab.FOLDERS,
          label = stringResource(R.string.nav_folders),
          selected = selectedTab == AppTab.FOLDERS,
          selectedIcon = AppIcons.Folder,
          unselectedIcon = AppIcons.FolderOutlined,
          onClick = { onSelectTab(AppTab.FOLDERS) },
          modifier = Modifier.weight(1f).testTag("nav_tab_folders"),
        )
        DockTabItem(
          tab = AppTab.FAVORITES,
          label = stringResource(R.string.nav_favorites),
          selected = selectedTab == AppTab.FAVORITES,
          selectedIcon = Icons.Rounded.Star,
          unselectedIcon = AppIcons.StarOutline,
          onClick = { onSelectTab(AppTab.FAVORITES) },
          modifier = Modifier.weight(1f).testTag("nav_tab_favorites"),
        )
      }
    }
  }
}

@Composable
private fun DockTabItem(
  tab: AppTab,
  label: String,
  selected: Boolean,
  selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
  unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  var fxTrigger by remember { mutableIntStateOf(0) }
  var prevSelected by remember { androidx.compose.runtime.mutableStateOf(selected) }

  val pressScale = remember { Animatable(1f) }
  LaunchedEffect(isPressed) {
    if (!areSystemAnimatorsEnabled()) {
      pressScale.snapTo(1f)
      return@LaunchedEffect
    }
    if (isPressed) {
      pressScale.animateTo(
        targetValue = 0.84f,
        animationSpec = tween(durationMillis = 85, easing = NavEaseOut),
      )
    } else {
      pressScale.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 145, easing = NavOvershoot),
      )
    }
  }

  val pillScaleX = remember { Animatable(1f) }
  val pillScaleY = remember { Animatable(1f) }
  val pillAlpha = remember { Animatable(if (selected) 1f else 0f) }

  LaunchedEffect(selected) {
    val becameSelected = selected && !prevSelected
    prevSelected = selected
    if (becameSelected) {
      fxTrigger++
    }
    if (!areSystemAnimatorsEnabled()) {
      pillScaleX.snapTo(1f)
      pillScaleY.snapTo(1f)
      pillAlpha.snapTo(if (selected) 1f else 0f)
      return@LaunchedEffect
    }
    if (becameSelected) {
      pillScaleX.snapTo(0.56f)
      pillScaleY.snapTo(0.84f)
      pillAlpha.snapTo(0.4f)
      kotlinx.coroutines.coroutineScope {
        launch { pillScaleX.animateTo(1f, tween(240, easing = NavOvershoot)) }
        launch { pillScaleY.animateTo(1f, tween(240, easing = NavOvershoot)) }
        launch { pillAlpha.animateTo(1f, tween(240, easing = NavEaseOut)) }
      }
    } else if (!selected) {
      pillScaleX.snapTo(1f)
      pillScaleY.snapTo(1f)
      pillAlpha.snapTo(0f)
    }
  }

  Column(
    modifier =
      modifier
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = {
            if (!selected) {
              onClick()
            } else {
              // Tapping active tab replays the lightweight celebratory burst
              fxTrigger++
              onClick()
            }
          },
        )
        .padding(vertical = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier = Modifier.size(width = 60.dp, height = 32.dp),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .graphicsLayer {
              scaleX = pillScaleX.value
              scaleY = pillScaleY.value
              alpha = pillAlpha.value
            }
            .background(color = AccentWhite.copy(alpha = 0.14f), shape = CircleShape),
      )
      AnimatedMenuTabIcon(
        tab = tab,
        selected = selected,
        triggerCount = fxTrigger,
        icon = if (selected) selectedIcon else unselectedIcon,
        tint = if (selected) AccentWhite else TextSecondary,
        contentDescription = label,
        pressScale = pressScale.value,
      )
      NavTabFxOverlay(
        tab = tab,
        triggerCount = fxTrigger,
        accentColor = AccentWhite,
      )
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style =
        MaterialTheme.typography.labelSmall.copy(
          fontSize = androidx.compose.ui.unit.TextUnit(12f, androidx.compose.ui.unit.TextUnitType.Sp),
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        ),
      color = if (selected) AccentWhite else TextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

/**
 * Direct port of Reprodutor-de-video-'s UiAnimations.animateNavSymbol:
 * - BOOKS: squash-and-stretch + subtle tilt + horizontal sway (420ms)
 * - FOLDERS: buoyant hop + squash-and-stretch + swing (480ms)
 * - FAVORITES: joyful spin + pop + gold flash settling back to AccentWhite (520ms)
 * Strictly runs once on trigger — 0% CPU/GPU cost at rest.
 */
@Composable
fun AnimatedMenuTabIcon(
  tab: AppTab,
  selected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  contentDescription: String,
  modifier: Modifier = Modifier,
  triggerCount: Int = 0,
  pressScale: Float = 1f,
) {
  val density = androidx.compose.ui.platform.LocalDensity.current.density
  val scaleXAnim = remember { Animatable(1f) }
  val scaleYAnim = remember { Animatable(1f) }
  val transXAnim = remember { Animatable(0f) }
  val transYAnim = remember { Animatable(0f) }
  val rotAnim = remember { Animatable(0f) }
  val goldFlash = remember { Animatable(0f) }

  LaunchedEffect(triggerCount, selected) {
    if (!areSystemAnimatorsEnabled()) {
      scaleXAnim.snapTo(1f)
      scaleYAnim.snapTo(1f)
      transXAnim.snapTo(0f)
      transYAnim.snapTo(0f)
      rotAnim.snapTo(0f)
      goldFlash.snapTo(0f)
      return@LaunchedEffect
    }
    if (!selected) {
      scaleXAnim.snapTo(0.92f)
      scaleYAnim.snapTo(0.92f)
      transXAnim.snapTo(0f)
      transYAnim.snapTo(0f)
      rotAnim.snapTo(0f)
      goldFlash.snapTo(0f)
      kotlinx.coroutines.coroutineScope {
        launch { scaleXAnim.animateTo(1f, tween(170, easing = NavEaseOut)) }
        launch { scaleYAnim.animateTo(1f, tween(170, easing = NavEaseOut)) }
      }
      return@LaunchedEffect
    }
    if (triggerCount <= 0) return@LaunchedEffect

    when (tab) {
      AppTab.BOOKS -> {
        val d = 420
        kotlinx.coroutines.coroutineScope {
          launch {
            scaleXAnim.animateTo(
              1f,
              keyframes {
                durationMillis = d
                0.72f at 0 using NavEaseOut
                1.20f at (d * 0.28f).toInt()
                0.95f at (d * 0.56f).toInt()
                1.05f at (d * 0.78f).toInt()
                1f at d
              },
            )
          }
          launch {
            scaleYAnim.animateTo(
              1f,
              keyframes {
                durationMillis = d
                1.18f at 0 using NavEaseOut
                0.86f at (d * 0.28f).toInt()
                1.06f at (d * 0.56f).toInt()
                0.97f at (d * 0.78f).toInt()
                1f at d
              },
            )
          }
          launch {
            transXAnim.animateTo(
              0f,
              keyframes {
                durationMillis = d
                (-3.5f * density) at 0 using NavEaseOut
                (2.5f * density) at (d * 0.34f).toInt()
                (-1.0f * density) at (d * 0.68f).toInt()
                0f at d
              },
            )
          }
          launch {
            rotAnim.animateTo(
              0f,
              keyframes {
                durationMillis = d
                -10f at 0 using NavEaseOut
                5f at (d * 0.34f).toInt()
                -2f at (d * 0.68f).toInt()
                0f at d
              },
            )
          }
        }
      }
      AppTab.FOLDERS -> {
        val d = 480
        kotlinx.coroutines.coroutineScope {
          launch {
            scaleXAnim.animateTo(
              1f,
              keyframes {
                durationMillis = d
                1.14f at 0 using NavEaseOut
                0.90f at (d * 0.26f).toInt()
                1.07f at (d * 0.56f).toInt()
                0.98f at (d * 0.80f).toInt()
                1f at d
              },
            )
          }
          launch {
            scaleYAnim.animateTo(
              1f,
              keyframes {
                durationMillis = d
                0.74f at 0 using NavEaseOut
                1.26f at (d * 0.26f).toInt()
                0.92f at (d * 0.56f).toInt()
                1.05f at (d * 0.80f).toInt()
                1f at d
              },
            )
          }
          launch {
            rotAnim.animateTo(
              0f,
              keyframes {
                durationMillis = d
                -16f at 0 using NavEaseOut
                10f at (d * 0.26f).toInt()
                -5f at (d * 0.56f).toInt()
                2f at (d * 0.80f).toInt()
                0f at d
              },
            )
          }
          launch {
            transYAnim.animateTo(
              0f,
              keyframes {
                durationMillis = d
                (2f * density) at 0 using NavEaseOut
                (-7.5f * density) at (d * 0.32f).toInt()
                (1.5f * density) at (d * 0.68f).toInt()
                0f at d
              },
            )
          }
        }
      }
      AppTab.FAVORITES -> {
        val d = 520
        kotlinx.coroutines.coroutineScope {
          launch {
            scaleXAnim.animateTo(
              1f,
              keyframes {
                durationMillis = d
                0.64f at 0 using NavEaseOut
                1.34f at (d * 0.26f).toInt()
                0.91f at (d * 0.54f).toInt()
                1.10f at (d * 0.78f).toInt()
                1f at d
              },
            )
          }
          launch {
            scaleYAnim.animateTo(
              1f,
              keyframes {
                durationMillis = d
                0.64f at 0 using NavEaseOut
                1.34f at (d * 0.26f).toInt()
                0.91f at (d * 0.54f).toInt()
                1.10f at (d * 0.78f).toInt()
                1f at d
              },
            )
          }
          launch {
            rotAnim.animateTo(
              0f,
              keyframes {
                durationMillis = d
                -48f at 0 using NavEaseOut
                16f at (d * 0.30f).toInt()
                -6f at (d * 0.58f).toInt()
                2f at (d * 0.80f).toInt()
                0f at d
              },
            )
          }
          launch {
            transYAnim.animateTo(
              0f,
              keyframes {
                durationMillis = d
                0f at 0 using NavEaseOut
                (-6.5f * density) at (d * 0.30f).toInt()
                (1.0f * density) at (d * 0.68f).toInt()
                0f at d
              },
            )
          }
          launch {
            goldFlash.animateTo(
              0f,
              keyframes {
                durationMillis = d
                0f at 0
                1f at (d * 0.42f).toInt()
                0f at d
              },
            )
          }
        }
      }
    }
  }

  val iconTint =
    if (tab == AppTab.FAVORITES && goldFlash.value > 0.01f) {
      androidx.compose.ui.graphics.lerp(tint, com.example.ui.theme.SparkleGold, goldFlash.value)
    } else {
      tint
    }

  Box(
    modifier = modifier.size(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = iconTint,
      modifier =
        Modifier.size(22.dp).graphicsLayer {
          scaleX = scaleXAnim.value * pressScale
          scaleY = scaleYAnim.value * pressScale
          translationX = transXAnim.value
          translationY = transYAnim.value
          rotationZ = rotAnim.value
        },
    )
  }
}

@Composable
fun LeitorNavigationRail(
  selectedTab: AppTab,
  onSelectTab: (AppTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = SurfaceCardSubtle,
    modifier = modifier.fillMaxHeight().width(86.dp),
  ) {
    Row {
      Column(
        modifier = Modifier.weight(1f).fillMaxHeight().padding(top = 24.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        RailTabItem(
          tab = AppTab.BOOKS,
          label = stringResource(R.string.nav_books),
          selected = selectedTab == AppTab.BOOKS,
          selectedIcon = AppIcons.MenuBook,
          unselectedIcon = AppIcons.MenuBookOutlined,
          onClick = { onSelectTab(AppTab.BOOKS) },
        )
        RailTabItem(
          tab = AppTab.FOLDERS,
          label = stringResource(R.string.nav_folders),
          selected = selectedTab == AppTab.FOLDERS,
          selectedIcon = AppIcons.Folder,
          unselectedIcon = AppIcons.FolderOutlined,
          onClick = { onSelectTab(AppTab.FOLDERS) },
        )
        RailTabItem(
          tab = AppTab.FAVORITES,
          label = stringResource(R.string.nav_favorites),
          selected = selectedTab == AppTab.FAVORITES,
          selectedIcon = Icons.Rounded.Star,
          unselectedIcon = AppIcons.StarOutline,
          onClick = { onSelectTab(AppTab.FAVORITES) },
        )
      }
      Box(modifier = Modifier.fillMaxHeight().width(0.5.dp).background(BorderHairline))
    }
  }
}

@Composable
private fun RailTabItem(
  tab: AppTab,
  label: String,
  selected: Boolean,
  selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
  unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier.clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier.width(52.dp)
          .height(34.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(if (selected) AccentWhite else Color.Transparent),
      contentAlignment = Alignment.Center,
    ) {
      AnimatedMenuTabIcon(
        tab = tab,
        selected = selected,
        icon = if (selected) selectedIcon else unselectedIcon,
        tint = if (selected) TextOnAccent else TextSecondary,
        contentDescription = label,
      )
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (selected) AccentWhite else TextSecondary,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
      maxLines = 1,
    )
  }
}
