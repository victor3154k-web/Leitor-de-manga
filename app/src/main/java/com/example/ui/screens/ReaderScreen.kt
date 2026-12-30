package com.example.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Star
import com.example.ui.components.AppIcons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.DoublePageSpreadCalculator
import com.example.data.model.ImageFitMode
import com.example.data.model.ReadingMode
import com.example.data.model.ZipError
import com.example.data.zip.PageLoadResult
import com.example.data.zip.ZipBookSession
import com.example.ui.FormatUtils
import com.example.ui.ReaderState
import com.example.ui.theme.AccentSilver
import com.example.ui.theme.AccentWhite
import com.example.ui.theme.AppMotion
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.PureBlack
import com.example.ui.theme.ReaderGrayBackground
import com.example.ui.theme.StarActive
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceReaderBar
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun ReaderScreen(
  reader: ReaderState,
  settings: AppSettings,
  onPageChanged: (Int) -> Unit,
  onSelectReadingMode: (ReadingMode) -> Unit,
  onSelectFitMode: (ImageFitMode) -> Unit,
  onToggleRtl: (Boolean) -> Unit,
  onToggleFavorite: () -> Unit,
  onExit: () -> Unit,
) {
  val context = LocalContext.current
  val view = LocalView.current
  val scope = rememberCoroutineScope()
  val totalPages = reader.pageCount.coerceAtLeast(1)
  val maxPageIndex = (totalPages - 1).coerceAtLeast(0)

  var isFullscreen by remember { mutableStateOf(false) }
  var showModeSheet by remember { mutableStateOf(false) }
  var showJumpDialog by remember { mutableStateOf(false) }

  // Canonical logical page preserved across mode & orientation changes
  var currentLogicalPage by rememberSaveable(reader.bookUri) {
    mutableIntStateOf(reader.initialPageIndex.coerceIn(0, maxPageIndex))
  }

  var jumpRequestVersion by remember { mutableIntStateOf(0) }
  var jumpTargetPage by remember { mutableIntStateOf(currentLogicalPage) }

  val requestJumpToPage: (Int) -> Unit = { target ->
    val clamped = target.coerceIn(0, maxPageIndex)
    currentLogicalPage = clamped
    jumpTargetPage = clamped
    jumpRequestVersion++
  }

  var sliderDragging by remember { mutableStateOf(false) }
  var sliderValue by remember { mutableFloatStateOf(currentLogicalPage.toFloat()) }

  LaunchedEffect(currentLogicalPage, sliderDragging) {
    if (!sliderDragging) {
      sliderValue = currentLogicalPage.toFloat()
    }
  }

  LaunchedEffect(currentLogicalPage, reader.session) {
    onPageChanged(currentLogicalPage)
    reader.session.prefetchPages(scope, currentLogicalPage, radius = 1)
  }

  DisposableEffect(settings.keepScreenOn) {
    val window = (view.context as? Activity)?.window
    if (settings.keepScreenOn) {
      window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    } else {
      window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    onDispose {
      window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
  }

  DisposableEffect(isFullscreen) {
    val window = (view.context as? Activity)?.window
    if (window != null) {
      val controller = WindowCompat.getInsetsController(window, view)
      controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      if (isFullscreen) {
        controller.hide(WindowInsetsCompat.Type.systemBars())
      } else {
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
    }
    onDispose {}
  }

  DisposableEffect(reader.session) {
    onDispose {
      reader.session.cancelPrefetchOutside(IntRange.EMPTY)
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
    }
  }

  BackHandler {
    when {
      showModeSheet -> showModeSheet = false
      showJumpDialog -> showJumpDialog = false
      isFullscreen -> isFullscreen = false
      else -> onExit()
    }
  }

  val backgroundColor = if (settings.usePureBlackReaderBg) PureBlack else ReaderGrayBackground
  val currentPageDisplay = (currentLogicalPage + 1).coerceIn(1, totalPages)

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize().background(backgroundColor),
  ) {
    val isLandscape = maxWidth > maxHeight
    val pageDirection = if (settings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    when (settings.readingMode) {
      ReadingMode.HORIZONTAL_SINGLE -> {
        val pagerState =
          rememberPagerState(
            initialPage = currentLogicalPage.coerceIn(0, maxPageIndex),
            pageCount = { totalPages },
          )

        LaunchedEffect(pagerState) {
          snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
              currentLogicalPage = page.coerceIn(0, maxPageIndex)
            }
        }

        LaunchedEffect(jumpRequestVersion) {
          if (jumpRequestVersion > 0 && pagerState.currentPage != jumpTargetPage) {
            pagerState.scrollToPage(jumpTargetPage.coerceIn(0, maxPageIndex))
          }
        }

        CompositionLocalProvider(LocalLayoutDirection provides pageDirection) {
          HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize().testTag("reader_pager"),
          ) { pageIndex ->
            ZoomableBookPage(
              session = reader.session,
              pageIndex = pageIndex,
              totalPages = reader.pageCount,
              imageFitMode = settings.imageFitMode,
              tapEdgesEnabled = settings.tapEdgesToTurn,
              onTapCenter = { isFullscreen = !isFullscreen },
              onTapPrevious = {
                if (pagerState.currentPage > 0) {
                  scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                }
              },
              onTapNext = {
                if (pagerState.currentPage < totalPages - 1) {
                  scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
              },
              errorMessageProvider = { error -> FormatUtils.errorToMessage(context, error) },
            )
          }
        }
      }

      ReadingMode.VERTICAL_CONTINUOUS -> {
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = currentLogicalPage.coerceIn(0, maxPageIndex))

        LaunchedEffect(listState) {
          snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { idx ->
              currentLogicalPage = idx.coerceIn(0, maxPageIndex)
            }
        }

        LaunchedEffect(jumpRequestVersion) {
          if (jumpRequestVersion > 0) {
            listState.scrollToItem(jumpTargetPage.coerceIn(0, maxPageIndex))
          }
        }

        // Never invert vertical webtoon reading order for RTL
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier =
              Modifier.fillMaxSize()
                .pointerInput(Unit) {
                  detectTapGestures(onTap = { isFullscreen = !isFullscreen })
                }
                .testTag("reader_vertical_list"),
          ) {
            items(count = totalPages, key = { it }) { pageIndex ->
              VerticalWebtoonPage(
                session = reader.session,
                pageIndex = pageIndex,
                totalPages = reader.pageCount,
                imageFitMode = settings.imageFitMode,
                errorMessageProvider = { error -> FormatUtils.errorToMessage(context, error) },
              )
            }
          }
        }
      }

      ReadingMode.DOUBLE_PAGE -> {
        val spreads =
          remember(totalPages, isLandscape) {
            DoublePageSpreadCalculator.buildSpreads(totalPages, isLandscape)
          }
        val initialSpread =
          remember(spreads, currentLogicalPage) {
            DoublePageSpreadCalculator.spreadIndexForPage(spreads, currentLogicalPage)
          }
        val spreadPagerState =
          rememberPagerState(
            initialPage = initialSpread.coerceIn(0, (spreads.size - 1).coerceAtLeast(0)),
            pageCount = { spreads.size.coerceAtLeast(1) },
          )

        LaunchedEffect(spreads) {
          val aligned = DoublePageSpreadCalculator.spreadIndexForPage(spreads, currentLogicalPage)
          if (spreadPagerState.currentPage != aligned) {
            spreadPagerState.scrollToPage(aligned)
          }
        }

        LaunchedEffect(spreadPagerState, spreads) {
          snapshotFlow { spreadPagerState.currentPage }
            .distinctUntilChanged()
            .collect { spreadIdx ->
              currentLogicalPage =
                DoublePageSpreadCalculator.pageIndexForSpread(spreads, spreadIdx)
                  .coerceIn(0, maxPageIndex)
            }
        }

        LaunchedEffect(jumpRequestVersion, spreads) {
          if (jumpRequestVersion > 0) {
            val targetSpread = DoublePageSpreadCalculator.spreadIndexForPage(spreads, jumpTargetPage)
            if (spreadPagerState.currentPage != targetSpread) {
              spreadPagerState.scrollToPage(targetSpread)
            }
          }
        }

        CompositionLocalProvider(LocalLayoutDirection provides pageDirection) {
          HorizontalPager(
            state = spreadPagerState,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize().testTag("reader_double_pager"),
          ) { spreadIdx ->
            val spread = spreads.getOrNull(spreadIdx) ?: return@HorizontalPager
            if (spread.isSingle) {
              ZoomableBookPage(
                session = reader.session,
                pageIndex = spread.firstPageIndex,
                totalPages = reader.pageCount,
                imageFitMode = settings.imageFitMode,
                tapEdgesEnabled = settings.tapEdgesToTurn,
                onTapCenter = { isFullscreen = !isFullscreen },
                onTapPrevious = {
                  if (spreadPagerState.currentPage > 0) {
                    scope.launch { spreadPagerState.animateScrollToPage(spreadPagerState.currentPage - 1) }
                  }
                },
                onTapNext = {
                  if (spreadPagerState.currentPage < spreads.lastIndex) {
                    scope.launch { spreadPagerState.animateScrollToPage(spreadPagerState.currentPage + 1) }
                  }
                },
                errorMessageProvider = { error -> FormatUtils.errorToMessage(context, error) },
              )
            } else {
              Row(
                modifier =
                  Modifier.fillMaxSize()
                    .pointerInput(settings.tapEdgesToTurn, pageDirection) {
                      detectTapGestures { tapOffset ->
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        val fraction = tapOffset.x / width
                        val isRtlDir = pageDirection == LayoutDirection.Rtl
                        if (!settings.tapEdgesToTurn) {
                          isFullscreen = !isFullscreen
                        } else {
                          when {
                            fraction < 0.24f -> {
                              val target =
                                if (isRtlDir) spreadPagerState.currentPage + 1
                                else spreadPagerState.currentPage - 1
                              if (target in spreads.indices) {
                                scope.launch { spreadPagerState.animateScrollToPage(target) }
                              }
                            }
                            fraction > 0.76f -> {
                              val target =
                                if (isRtlDir) spreadPagerState.currentPage - 1
                                else spreadPagerState.currentPage + 1
                              if (target in spreads.indices) {
                                scope.launch { spreadPagerState.animateScrollToPage(target) }
                              }
                            }
                            else -> isFullscreen = !isFullscreen
                          }
                        }
                      }
                    },
                verticalAlignment = Alignment.CenterVertically,
              ) {
                StaticPageSlot(
                  session = reader.session,
                  pageIndex = spread.firstPageIndex,
                  totalPages = reader.pageCount,
                  imageFitMode = settings.imageFitMode,
                  errorMessageProvider = { error -> FormatUtils.errorToMessage(context, error) },
                  modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                spread.secondPageIndex?.let { secondIdx ->
                  StaticPageSlot(
                    session = reader.session,
                    pageIndex = secondIdx,
                    totalPages = reader.pageCount,
                    imageFitMode = settings.imageFitMode,
                    errorMessageProvider = { error -> FormatUtils.errorToMessage(context, error) },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                  )
                }
              }
            }
          }
        }
      }
    }

    // Floating monochrome top pill bar
    AnimatedVisibility(
      visible = !isFullscreen,
      enter =
        slideInVertically(
          animationSpec = AppMotion.SlideEnterTween,
          initialOffsetY = { -it },
        ) + fadeIn(AppMotion.enterTween(AppMotion.DurationEmphasis)),
      exit =
        slideOutVertically(
          animationSpec = AppMotion.SlideExitTween,
          targetOffsetY = { -it },
        ) + fadeOut(AppMotion.exitTween(AppMotion.DurationStandard)),
      modifier = Modifier.align(Alignment.TopCenter),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 12.dp, vertical = 10.dp),
      ) {
        Surface(
          color = SurfaceReaderBar,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, BorderStrong.copy(alpha = 0.65f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = onExit,
              modifier = Modifier.testTag("reader_top_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.reader_back_to_library),
                tint = TextPrimary,
              )
            }
            Text(
              text = reader.title,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
            )
            IconButton(
              onClick = { showModeSheet = true },
              modifier = Modifier.testTag("reader_mode_button"),
            ) {
              Icon(
                imageVector = AppIcons.Tune,
                contentDescription = stringResource(R.string.reader_mode_action),
                tint = AccentWhite,
              )
            }
            IconButton(
              onClick = onToggleFavorite,
              modifier = Modifier.testTag("reader_favorite_button"),
            ) {
              Icon(
                imageVector =
                  if (reader.isFavorite) Icons.Rounded.Star else AppIcons.StarOutline,
                contentDescription =
                  stringResource(
                    if (reader.isFavorite) R.string.action_favorite_remove
                    else R.string.action_favorite_add
                  ),
                tint = if (reader.isFavorite) StarActive else AccentSilver,
              )
            }
          }
        }
      }
    }

    // Floating monochrome bottom control dock
    AnimatedVisibility(
      visible = !isFullscreen,
      enter =
        slideInVertically(
          animationSpec = AppMotion.SlideEnterTween,
          initialOffsetY = { it },
        ) + fadeIn(AppMotion.enterTween(AppMotion.DurationEmphasis)),
      exit =
        slideOutVertically(
          animationSpec = AppMotion.SlideExitTween,
          targetOffsetY = { it },
        ) + fadeOut(AppMotion.exitTween(AppMotion.DurationStandard)),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 12.dp),
      ) {
        Surface(
          color = SurfaceReaderBar,
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, BorderStrong.copy(alpha = 0.65f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = onExit,
              modifier = Modifier.testTag("reader_back_library_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.reader_back_to_library),
                tint = TextPrimary,
                modifier = Modifier.size(21.dp),
              )
            }

            IconButton(
              onClick = { requestJumpToPage(currentLogicalPage - 1) },
              enabled = currentLogicalPage > 0,
              modifier = Modifier.testTag("reader_prev_button"),
            ) {
              Icon(
                imageVector = AppIcons.NavigateBefore,
                contentDescription = stringResource(R.string.reader_prev_page),
                tint = if (currentLogicalPage > 0) TextPrimary else TextSecondary.copy(alpha = 0.35f),
                modifier = Modifier.size(25.dp),
              )
            }

            Slider(
              value =
                if (totalPages <= 1) 0f
                else sliderValue.coerceIn(0f, maxPageIndex.toFloat()),
              onValueChange = { value ->
                sliderDragging = true
                sliderValue = value
              },
              onValueChangeFinished = {
                val target = sliderValue.toInt().coerceIn(0, maxPageIndex)
                sliderDragging = false
                requestJumpToPage(target)
              },
              valueRange = 0f..maxPageIndex.coerceAtLeast(1).toFloat(),
              enabled = totalPages > 1,
              colors =
                SliderDefaults.colors(
                  thumbColor = AccentWhite,
                  activeTrackColor = AccentWhite,
                  inactiveTrackColor = Color(0xFF3E3E48),
                ),
              modifier = Modifier.weight(1f).testTag("reader_page_slider"),
            )

            val displayPageNum =
              if (sliderDragging) (sliderValue.toInt() + 1).coerceIn(1, totalPages)
              else currentPageDisplay

            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.heightIn(min = 48.dp)
                  .widthIn(min = 52.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable(enabled = totalPages > 1) { showJumpDialog = true }
                  .padding(horizontal = 6.dp)
                  .testTag("reader_page_counter"),
            ) {
              Text(
                text = stringResource(R.string.reader_page_counter, displayPageNum, totalPages),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
              )
            }

            IconButton(
              onClick = { requestJumpToPage(currentLogicalPage + 1) },
              enabled = currentLogicalPage < maxPageIndex,
              modifier = Modifier.testTag("reader_next_button"),
            ) {
              Icon(
                imageVector = AppIcons.NavigateNext,
                contentDescription = stringResource(R.string.reader_next_page),
                tint =
                  if (currentLogicalPage < maxPageIndex) TextPrimary
                  else TextSecondary.copy(alpha = 0.35f),
                modifier = Modifier.size(25.dp),
              )
            }

            IconButton(
              onClick = { isFullscreen = !isFullscreen },
              modifier = Modifier.testTag("reader_fullscreen_button"),
            ) {
              Icon(
                imageVector =
                  if (isFullscreen) AppIcons.FullscreenExit else AppIcons.Fullscreen,
                contentDescription =
                  stringResource(
                    if (isFullscreen) R.string.reader_fullscreen_exit
                    else R.string.reader_fullscreen_enter
                  ),
                tint = AccentWhite,
                modifier = Modifier.size(23.dp),
              )
            }
          }
        }
      }
    }
  }

  if (showModeSheet) {
    ReaderModeBottomSheet(
      readingMode = settings.readingMode,
      imageFitMode = settings.imageFitMode,
      isRtl = settings.isRtl,
      onSelectReadingMode = { mode ->
        onSelectReadingMode(mode)
      },
      onSelectFitMode = { fit ->
        onSelectFitMode(fit)
      },
      onToggleRtl = onToggleRtl,
      onDismiss = { showModeSheet = false },
    )
  }

  if (showJumpDialog) {
    JumpToPageDialog(
      currentPage = currentLogicalPage,
      totalPages = totalPages,
      onJumpToPage = { target ->
        showJumpDialog = false
        requestJumpToPage(target)
      },
      onDismiss = { showJumpDialog = false },
    )
  }
}

private fun contentScaleForFitMode(mode: ImageFitMode): ContentScale =
  when (mode) {
    ImageFitMode.FIT_SCREEN -> ContentScale.Fit
    ImageFitMode.FIT_WIDTH -> ContentScale.FillWidth
    ImageFitMode.FIT_HEIGHT -> ContentScale.FillHeight
  }

@Composable
private fun rememberPageUiState(
  session: ZipBookSession,
  pageIndex: Int,
  errorMessageProvider: (ZipError) -> String,
): PageUiState {
  var loadState by remember(session, pageIndex) {
    val cached = session.getCachedPage(pageIndex)
    mutableStateOf<PageUiState>(
      if (cached != null && !cached.isRecycled) PageUiState.Loaded(cached)
      else PageUiState.Loading
    )
  }

  LaunchedEffect(session, pageIndex) {
    val cached = session.getCachedPage(pageIndex)
    if (cached != null && !cached.isRecycled) {
      loadState = PageUiState.Loaded(cached)
      return@LaunchedEffect
    }
    loadState = PageUiState.Loading
    loadState =
      when (val result = session.loadPage(pageIndex)) {
        is PageLoadResult.Success -> PageUiState.Loaded(result.bitmap)
        is PageLoadResult.Failure -> PageUiState.Error(errorMessageProvider(result.error))
      }
  }
  return loadState
}

@Composable
private fun VerticalWebtoonPage(
  session: ZipBookSession,
  pageIndex: Int,
  totalPages: Int,
  imageFitMode: ImageFitMode,
  errorMessageProvider: (ZipError) -> String,
) {
  val loadState = rememberPageUiState(session, pageIndex, errorMessageProvider)
  when (val state = loadState) {
    PageUiState.Loading -> {
      Box(
        modifier = Modifier.fillMaxWidth().heightIn(min = 340.dp),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(
          color = AccentWhite,
          strokeWidth = 2.5.dp,
          modifier = Modifier.size(28.dp),
        )
      }
    }
    is PageUiState.Loaded -> {
      val bmp = state.bitmap
      val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
      val ratio = (bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)).coerceIn(0.15f, 6f)
      val scale =
        if (imageFitMode == ImageFitMode.FIT_HEIGHT) ContentScale.FillHeight
        else ContentScale.FillWidth
      Image(
        bitmap = imageBitmap,
        contentDescription = stringResource(R.string.reader_cd_page, pageIndex + 1, totalPages),
        contentScale = scale,
        modifier = Modifier.fillMaxWidth().aspectRatio(ratio),
      )
    }
    is PageUiState.Error -> {
      PageErrorCard(message = state.message, modifier = Modifier.fillMaxWidth().padding(20.dp))
    }
  }
}

@Composable
private fun StaticPageSlot(
  session: ZipBookSession,
  pageIndex: Int,
  totalPages: Int,
  imageFitMode: ImageFitMode,
  errorMessageProvider: (ZipError) -> String,
  modifier: Modifier = Modifier,
) {
  val loadState = rememberPageUiState(session, pageIndex, errorMessageProvider)
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    when (val state = loadState) {
      PageUiState.Loading -> {
        CircularProgressIndicator(
          color = AccentWhite,
          strokeWidth = 2.5.dp,
          modifier = Modifier.size(28.dp),
        )
      }
      is PageUiState.Loaded -> {
        val imageBitmap = remember(state.bitmap) { state.bitmap.asImageBitmap() }
        Image(
          bitmap = imageBitmap,
          contentDescription = stringResource(R.string.reader_cd_page, pageIndex + 1, totalPages),
          contentScale = contentScaleForFitMode(imageFitMode),
          modifier = Modifier.fillMaxSize(),
        )
      }
      is PageUiState.Error -> {
        PageErrorCard(message = state.message, modifier = Modifier.padding(12.dp))
      }
    }
  }
}

@Composable
private fun ZoomableBookPage(
  session: ZipBookSession,
  pageIndex: Int,
  totalPages: Int,
  imageFitMode: ImageFitMode,
  tapEdgesEnabled: Boolean,
  onTapCenter: () -> Unit,
  onTapPrevious: () -> Unit,
  onTapNext: () -> Unit,
  errorMessageProvider: (ZipError) -> String,
) {
  val loadState = rememberPageUiState(session, pageIndex, errorMessageProvider)
  val scaleAnim = remember(pageIndex) { Animatable(1f) }
  val offsetAnim = remember(pageIndex) { Animatable(Offset.Zero, Offset.VectorConverter) }
  val scope = rememberCoroutineScope()
  val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

  Box(
    modifier =
      Modifier.fillMaxSize()
        .pointerInput(tapEdgesEnabled, isRtl, pageIndex) {
          detectTapGestures(
            onDoubleTap = {
              scope.launch {
                if (scaleAnim.value > 1.05f) {
                  launch { scaleAnim.animateTo(1f, AppMotion.enterTween(AppMotion.DurationEmphasis)) }
                  launch { offsetAnim.animateTo(Offset.Zero, AppMotion.enterTween(AppMotion.DurationEmphasis)) }
                } else {
                  launch { scaleAnim.animateTo(2.25f, AppMotion.enterTween(AppMotion.DurationEmphasis)) }
                }
              }
            },
            onTap = { tapOffset ->
              val width = size.width.toFloat().coerceAtLeast(1f)
              val fraction = tapOffset.x / width
              if (!tapEdgesEnabled || scaleAnim.value > 1.05f) {
                onTapCenter()
              } else {
                when {
                  fraction < 0.24f -> if (isRtl) onTapNext() else onTapPrevious()
                  fraction > 0.76f -> if (isRtl) onTapPrevious() else onTapNext()
                  else -> onTapCenter()
                }
              }
            },
          )
        }
        .pointerInput(pageIndex) {
          awaitEachGesture {
            do {
              val event = awaitPointerEvent()
              val pressedCount = event.changes.count { it.pressed }
              if (pressedCount >= 2 || scaleAnim.value > 1.01f) {
                val zoom = event.calculateZoom()
                val pan = event.calculatePan()
                if (zoom != 1f || scaleAnim.value > 1.01f) {
                  val newScale = (scaleAnim.value * zoom).coerceIn(1f, 4f)
                  val newOffset =
                    if (newScale > 1.01f) {
                      val maxOffsetX = (size.width * (newScale - 1f)) / 2f
                      val maxOffsetY = (size.height * (newScale - 1f)) / 2f
                      Offset(
                        x = (offsetAnim.value.x + pan.x).coerceIn(-maxOffsetX, maxOffsetX),
                        y = (offsetAnim.value.y + pan.y).coerceIn(-maxOffsetY, maxOffsetY),
                      )
                    } else {
                      Offset.Zero
                    }
                  scope.launch {
                    scaleAnim.snapTo(newScale)
                    offsetAnim.snapTo(newOffset)
                  }
                  event.changes.forEach { it.consume() }
                }
              }
            } while (event.changes.any { it.pressed })
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    when (val state = loadState) {
      PageUiState.Loading -> {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          CircularProgressIndicator(
            color = AccentWhite,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(30.dp),
          )
          Text(
            text = stringResource(R.string.reader_loading_page),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      is PageUiState.Loaded -> {
        val imageBitmap = remember(state.bitmap) { state.bitmap.asImageBitmap() }
        Image(
          bitmap = imageBitmap,
          contentDescription = stringResource(R.string.reader_cd_page, pageIndex + 1, totalPages),
          contentScale = contentScaleForFitMode(imageFitMode),
          modifier =
            Modifier.fillMaxSize().graphicsLayer {
              val s = scaleAnim.value
              val o = offsetAnim.value
              scaleX = s
              scaleY = s
              translationX = o.x
              translationY = o.y
            },
        )
      }

      is PageUiState.Error -> {
        PageErrorCard(message = state.message, modifier = Modifier.padding(24.dp))
      }
    }
  }
}

@Composable
private fun PageErrorCard(message: String, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderStrong),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = AppIcons.BrokenImage,
        contentDescription = null,
        tint = AccentSilver,
        modifier = Modifier.size(34.dp),
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = TextPrimary,
        textAlign = TextAlign.Center,
      )
    }
  }
}

private sealed interface PageUiState {
  data object Loading : PageUiState
  data class Loaded(val bitmap: Bitmap) : PageUiState
  data class Error(val message: String) : PageUiState
}
