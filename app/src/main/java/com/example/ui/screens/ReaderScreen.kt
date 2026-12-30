package com.example.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.zip.PageLoadResult
import com.example.data.zip.ZipBookSession
import com.example.ui.FormatUtils
import com.example.ui.ReaderState
import com.example.ui.theme.AccentSilver
import com.example.ui.theme.AccentWhite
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
  onToggleFavorite: () -> Unit,
  onExit: () -> Unit,
) {
  val context = LocalContext.current
  val view = LocalView.current
  val scope = rememberCoroutineScope()

  var isFullscreen by remember { mutableStateOf(false) }
  val pagerState =
    rememberPagerState(
      initialPage = reader.initialPageIndex.coerceIn(0, (reader.pageCount - 1).coerceAtLeast(0)),
      pageCount = { reader.pageCount.coerceAtLeast(1) },
    )

  var sliderDragging by remember { mutableStateOf(false) }
  var sliderValue by remember { mutableFloatStateOf(pagerState.currentPage.toFloat()) }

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

  DisposableEffect(Unit) {
    onDispose {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.show(WindowInsetsCompat.Type.systemBars())
      }
    }
  }

  BackHandler {
    if (isFullscreen) {
      isFullscreen = false
    } else {
      onExit()
    }
  }

  LaunchedEffect(pagerState, reader.session) {
    snapshotFlow { pagerState.currentPage }
      .distinctUntilChanged()
      .collect { page ->
        if (!sliderDragging) {
          sliderValue = page.toFloat()
        }
        onPageChanged(page)
        val next = page + 1
        val prev = page - 1
        if (next < reader.pageCount) {
          launch { reader.session.loadPage(next) }
        }
        if (prev >= 0) {
          launch { reader.session.loadPage(prev) }
        }
      }
  }

  val backgroundColor = if (settings.usePureBlackReaderBg) PureBlack else ReaderGrayBackground
  val layoutDirection = if (settings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
  val currentPageDisplay = (pagerState.currentPage + 1).coerceIn(1, reader.pageCount.coerceAtLeast(1))

  Box(
    modifier = Modifier.fillMaxSize().background(backgroundColor),
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
      HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = Modifier.fillMaxSize().testTag("reader_pager"),
      ) { pageIndex ->
        ZoomableWebpPage(
          session = reader.session,
          pageIndex = pageIndex,
          totalPages = reader.pageCount,
          tapEdgesEnabled = settings.tapEdgesToTurn,
          onTapCenter = { isFullscreen = !isFullscreen },
          onTapPrevious = {
            if (pagerState.currentPage > 0) {
              scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
            }
          },
          onTapNext = {
            if (pagerState.currentPage < reader.pageCount - 1) {
              scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            }
          },
          errorMessageProvider = { error -> FormatUtils.errorToMessage(context, error) },
        )
      }
    }

    // Floating monochrome top pill bar
    AnimatedVisibility(
      visible = !isFullscreen,
      enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
      exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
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
              onClick = onToggleFavorite,
              modifier = Modifier.testTag("reader_favorite_button"),
            ) {
              Icon(
                imageVector =
                  if (reader.isFavorite) Icons.Rounded.Star else Icons.Outlined.StarOutline,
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
      enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
      exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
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
              onClick = {
                if (pagerState.currentPage > 0) {
                  scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                }
              },
              enabled = pagerState.currentPage > 0,
              modifier = Modifier.testTag("reader_prev_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                contentDescription = stringResource(R.string.reader_prev_page),
                tint = if (pagerState.currentPage > 0) TextPrimary else TextSecondary.copy(alpha = 0.35f),
                modifier = Modifier.size(25.dp),
              )
            }

            Slider(
              value =
                if (reader.pageCount <= 1) 0f
                else sliderValue.coerceIn(0f, (reader.pageCount - 1).toFloat()),
              onValueChange = { value ->
                sliderDragging = true
                sliderValue = value
              },
              onValueChangeFinished = {
                val target = sliderValue.toInt().coerceIn(0, (reader.pageCount - 1).coerceAtLeast(0))
                sliderDragging = false
                scope.launch { pagerState.scrollToPage(target) }
              },
              valueRange = 0f..(reader.pageCount - 1).coerceAtLeast(1).toFloat(),
              enabled = reader.pageCount > 1,
              colors =
                SliderDefaults.colors(
                  thumbColor = AccentWhite,
                  activeTrackColor = AccentWhite,
                  inactiveTrackColor = Color(0xFF3E3E48),
                ),
              modifier = Modifier.weight(1f).testTag("reader_page_slider"),
            )

            val displayPageNum =
              if (sliderDragging) (sliderValue.toInt() + 1).coerceIn(1, reader.pageCount.coerceAtLeast(1))
              else currentPageDisplay
            Text(
              text = stringResource(R.string.reader_page_counter, displayPageNum, reader.pageCount.coerceAtLeast(1)),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = TextPrimary,
              maxLines = 1,
              modifier = Modifier.widthIn(min = 46.dp).padding(horizontal = 4.dp),
            )

            IconButton(
              onClick = {
                if (pagerState.currentPage < reader.pageCount - 1) {
                  scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
              },
              enabled = pagerState.currentPage < reader.pageCount - 1,
              modifier = Modifier.testTag("reader_next_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                contentDescription = stringResource(R.string.reader_next_page),
                tint =
                  if (pagerState.currentPage < reader.pageCount - 1) TextPrimary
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
                  if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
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
}

@Composable
private fun ZoomableWebpPage(
  session: ZipBookSession,
  pageIndex: Int,
  totalPages: Int,
  tapEdgesEnabled: Boolean,
  onTapCenter: () -> Unit,
  onTapPrevious: () -> Unit,
  onTapNext: () -> Unit,
  errorMessageProvider: (com.example.data.model.ZipError) -> String,
) {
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

  var scale by remember(pageIndex) { mutableFloatStateOf(1f) }
  var offset by remember(pageIndex) { mutableStateOf(Offset.Zero) }
  val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

  Box(
    modifier =
      Modifier.fillMaxSize()
        .pointerInput(tapEdgesEnabled, isRtl, scale) {
          detectTapGestures(
            onDoubleTap = {
              if (scale > 1.05f) {
                scale = 1f
                offset = Offset.Zero
              } else {
                scale = 2.25f
              }
            },
            onTap = { tapOffset ->
              val width = size.width.toFloat().coerceAtLeast(1f)
              val fraction = tapOffset.x / width
              if (!tapEdgesEnabled || scale > 1.05f) {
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
              if (pressedCount >= 2 || scale > 1.01f) {
                val zoom = event.calculateZoom()
                val pan = event.calculatePan()
                if (zoom != 1f || scale > 1.01f) {
                  val newScale = (scale * zoom).coerceIn(1f, 4f)
                  if (newScale > 1.01f) {
                    val maxOffsetX = (size.width * (newScale - 1f)) / 2f
                    val maxOffsetY = (size.height * (newScale - 1f)) / 2f
                    offset =
                      Offset(
                        x = (offset.x + pan.x).coerceIn(-maxOffsetX, maxOffsetX),
                        y = (offset.y + pan.y).coerceIn(-maxOffsetY, maxOffsetY),
                      )
                  } else {
                    offset = Offset.Zero
                  }
                  scale = newScale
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
        Image(
          bitmap = state.bitmap.asImageBitmap(),
          contentDescription = stringResource(R.string.reader_cd_page, pageIndex + 1, totalPages),
          contentScale = ContentScale.Fit,
          modifier =
            Modifier.fillMaxSize().graphicsLayer {
              scaleX = scale
              scaleY = scale
              translationX = offset.x
              translationY = offset.y
            },
        )
      }

      is PageUiState.Error -> {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = SurfaceCard,
          border = BorderStroke(1.dp, BorderStrong),
          modifier = Modifier.padding(24.dp),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.BrokenImage,
              contentDescription = null,
              tint = AccentSilver,
              modifier = Modifier.size(34.dp),
            )
            Text(
              text = state.message,
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary,
            )
          }
        }
      }
    }
  }
}

private sealed interface PageUiState {
  data object Loading : PageUiState
  data class Loaded(val bitmap: Bitmap) : PageUiState
  data class Error(val message: String) : PageUiState
}
