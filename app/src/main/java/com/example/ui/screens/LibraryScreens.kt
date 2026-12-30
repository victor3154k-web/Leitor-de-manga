package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TravelExplore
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
  var historySpinTarget by remember { mutableFloatStateOf(0f) }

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
          transitionSpec = { (fadeIn(tween(180)) togetherWith fadeOut(tween(140))) },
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
        iconRotation = if (state.isSearchActive) 90f else 0f,
        onClick = onToggleSearch,
        modifier = Modifier.testTag("header_search_button"),
      )
      HeaderUtilityIcon(
        icon = Icons.Rounded.History,
        contentDescription = stringResource(R.string.action_history),
        targetRotation = historySpinTarget,
        onClick = {
          historySpinTarget -= 360f
          onOpenHistory()
        },
        modifier = Modifier.testTag("header_history_button"),
      )
      HeaderUtilityIcon(
        icon = Icons.AutoMirrored.Rounded.Sort,
        contentDescription = stringResource(R.string.action_sort),
        active = state.showSortSheet,
        targetScale = if (state.showSortSheet) 1.12f else 1f,
        onClick = onOpenSort,
        modifier = Modifier.testTag("header_sort_button"),
      )
      HeaderUtilityIcon(
        icon = Icons.Rounded.Settings,
        contentDescription = stringResource(R.string.action_settings),
        active = state.showSettingsSheet,
        targetRotation = settingsSpinTarget,
        onClick = {
          settingsSpinTarget += 90f
          onOpenSettings()
        },
        modifier = Modifier.testTag("header_settings_button"),
      )
    }

    AnimatedVisibility(
      visible = state.isSearchActive,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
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
  iconRotation: Float = 0f,
  targetRotation: Float = iconRotation,
  targetScale: Float = 1f,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScaleState =
    animateFloatAsState(
      targetValue = if (isPressed) 0.88f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
      label = "header_press_scale",
    )
  val animatedRotationState =
    animateFloatAsState(
      targetValue = targetRotation,
      animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
      label = "header_icon_rot",
    )
  val animatedScaleState =
    animateFloatAsState(
      targetValue = targetScale,
      animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
      label = "header_icon_scale",
    )

  IconButton(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier = modifier,
  ) {
    Box(
      modifier =
        Modifier.size(36.dp)
          .graphicsLayer {
            val s = pressScaleState.value
            scaleX = s
            scaleY = s
          }
          .clip(RoundedCornerShape(10.dp))
          .background(if (active) AccentWhite else SurfaceCardSubtle),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (active) TextOnAccent else AccentSilver,
        modifier =
          Modifier.size(20.dp)
            .graphicsLayer {
              rotationZ = animatedRotationState.value
              val s = animatedScaleState.value
              scaleX = s
              scaleY = s
            },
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
      icon = Icons.Rounded.TravelExplore,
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
            (fadeIn(tween(150)) + scaleIn(initialScale = 0.8f)) togetherWith
              (fadeOut(tween(120)) + scaleOut(targetScale = 0.8f))
          },
          label = "view_toggle_anim",
        ) { grid ->
          Icon(
            imageVector = if (grid) Icons.Rounded.GridView else Icons.AutoMirrored.Rounded.ViewList,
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
  AnimatedVisibility(visible = isRefreshing) {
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

    if (books.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 96.dp),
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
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
      emptyIcon = Icons.Rounded.FolderOpen,
      primaryButtonText = if (state.searchQuery.isBlank()) stringResource(R.string.action_open_file_full) else null,
      onPrimaryClick = if (state.searchQuery.isBlank()) onOpenFile else null,
      secondaryButtonText = null,
      onSecondaryClick = null,
      onOpenBook = onOpenBook,
      onToggleFavorite = onToggleFavorite,
      onShowInfo = onShowInfo,
      onBlacklistBook = onBlacklistBook,
      onRemoveBook = onRemoveBook,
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

    if (state.folders.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 96.dp),
        contentAlignment = Alignment.Center,
      ) {
        EmptyStateView(
          icon = Icons.Rounded.Folder,
          title = stringResource(R.string.empty_folders_title),
          description = stringResource(R.string.empty_folders_desc),
          primaryButtonText = stringResource(R.string.action_grant_permission),
          onPrimaryClick = onRequestFolderPermission,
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
 * Floating monochrome capsule dock with smooth GPU-layered icon animations.
 */
@Composable
fun LeitorFloatingDock(
  selectedTab: AppTab,
  onSelectTab: (AppTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier.fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 20.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(26.dp),
      color = SurfaceBottomDock,
      border = BorderStroke(1.dp, BorderStrong.copy(alpha = 0.75f)),
      shadowElevation = 4.dp,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        DockTabItem(
          tab = AppTab.BOOKS,
          label = stringResource(R.string.nav_books),
          selected = selectedTab == AppTab.BOOKS,
          selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
          unselectedIcon = Icons.Outlined.MenuBook,
          onClick = { onSelectTab(AppTab.BOOKS) },
          modifier = Modifier.testTag("nav_tab_books"),
        )
        DockTabItem(
          tab = AppTab.FOLDERS,
          label = stringResource(R.string.nav_folders),
          selected = selectedTab == AppTab.FOLDERS,
          selectedIcon = Icons.Rounded.Folder,
          unselectedIcon = Icons.Outlined.Folder,
          onClick = { onSelectTab(AppTab.FOLDERS) },
          modifier = Modifier.testTag("nav_tab_folders"),
        )
        DockTabItem(
          tab = AppTab.FAVORITES,
          label = stringResource(R.string.nav_favorites),
          selected = selectedTab == AppTab.FAVORITES,
          selectedIcon = Icons.Rounded.Star,
          unselectedIcon = Icons.Outlined.StarOutline,
          onClick = { onSelectTab(AppTab.FAVORITES) },
          modifier = Modifier.testTag("nav_tab_favorites"),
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
  val pressScaleState =
    animateFloatAsState(
      targetValue = if (isPressed) 0.92f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
      label = "dock_press",
    )

  Row(
    modifier =
      modifier.height(48.dp)
        .graphicsLayer {
          val s = pressScaleState.value
          scaleX = s
          scaleY = s
        }
        .clip(RoundedCornerShape(20.dp))
        .background(if (selected) AccentWhite else Color.Transparent)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = AccentSilver),
          onClick = onClick,
        )
        .padding(horizontal = if (selected) 18.dp else 16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    AnimatedMenuTabIcon(
      tab = tab,
      selected = selected,
      icon = if (selected) selectedIcon else unselectedIcon,
      tint = if (selected) TextOnAccent else TextSecondary,
      contentDescription = label,
    )
    AnimatedVisibility(
      visible = selected,
      enter =
        expandHorizontally(
          animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
          expandFrom = Alignment.Start,
        ) + fadeIn(tween(durationMillis = 160)),
      exit =
        shrinkHorizontally(
          animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
          shrinkTowards = Alignment.Start,
        ) + fadeOut(tween(durationMillis = 100)),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = TextOnAccent,
          maxLines = 1,
        )
      }
    }
  }
}

/**
 * Simple, elegant per-icon motion read strictly in draw/graphicsLayer phase
 * so icons run at full display refresh rate with zero per-frame recompositions.
 */
@Composable
fun AnimatedMenuTabIcon(
  tab: AppTab,
  selected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val selectScaleState =
    animateFloatAsState(
      targetValue = if (selected) 1.08f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
      label = "tab_icon_scale",
    )

  val bookTiltState =
    animateFloatAsState(
      targetValue = if (selected && tab == AppTab.BOOKS) 0f else if (tab == AppTab.BOOKS) -5f else 0f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
      label = "book_tilt",
    )

  val folderLiftState =
    animateFloatAsState(
      targetValue = if (selected && tab == AppTab.FOLDERS) -1.5f else 0f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "folder_lift",
    )

  val isActiveFavorites = selected && tab == AppTab.FAVORITES
  val shimmerTransition =
    if (isActiveFavorites) rememberInfiniteTransition(label = "star_shimmer") else null

  val starPulseScaleState =
    shimmerTransition?.animateFloat(
      initialValue = 0.96f,
      targetValue = 1.12f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "star_pulse_scale",
    )

  val starGlowAlphaState =
    shimmerTransition?.animateFloat(
      initialValue = 0.08f,
      targetValue = 0.24f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "star_glow_alpha",
    )

  Box(
    modifier =
      modifier.size(24.dp).drawBehind {
        if (isActiveFavorites && starGlowAlphaState != null) {
          drawCircle(
            color = Color(0xFF0C0C0E).copy(alpha = starGlowAlphaState.value),
            radius = size.minDimension * 0.56f,
          )
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier =
        Modifier.size(20.dp).graphicsLayer {
          val pulse = if (isActiveFavorites) (starPulseScaleState?.value ?: 1f) else 1f
          val combinedScale = selectScaleState.value * pulse
          scaleX = combinedScale
          scaleY = combinedScale
          rotationZ = bookTiltState.value
          translationY = folderLiftState.value.dp.toPx()
          alpha = if (selected) 1f else 0.9f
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
          selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
          unselectedIcon = Icons.Outlined.MenuBook,
          onClick = { onSelectTab(AppTab.BOOKS) },
        )
        RailTabItem(
          tab = AppTab.FOLDERS,
          label = stringResource(R.string.nav_folders),
          selected = selectedTab == AppTab.FOLDERS,
          selectedIcon = Icons.Rounded.Folder,
          unselectedIcon = Icons.Outlined.Folder,
          onClick = { onSelectTab(AppTab.FOLDERS) },
        )
        RailTabItem(
          tab = AppTab.FAVORITES,
          label = stringResource(R.string.nav_favorites),
          selected = selectedTab == AppTab.FAVORITES,
          selectedIcon = Icons.Rounded.Star,
          unselectedIcon = Icons.Outlined.StarOutline,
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
