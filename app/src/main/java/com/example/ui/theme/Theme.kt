package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LeitorMonochromeColorScheme =
  darkColorScheme(
    primary = AccentWhite,
    onPrimary = TextOnAccent,
    primaryContainer = AccentContainer,
    onPrimaryContainer = AccentWhite,
    secondary = SurfaceCardElevated,
    onSecondary = TextPrimary,
    secondaryContainer = AccentContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentSilver,
    onTertiary = TextOnAccent,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardSubtle,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = BorderHairline,
    error = ErrorTone,
    onError = PureBlack,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorTone,
    surfaceContainerLowest = PureBlack,
    surfaceContainerLow = SurfaceCardSubtle,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceCardElevated,
    surfaceContainerHighest = AccentContainer,
  )

@Composable
fun LeitorZipTheme(content: @Composable () -> Unit) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    LaunchedEffect(view) {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
      }
    }
  }

  MaterialTheme(
    colorScheme = LeitorMonochromeColorScheme,
    typography = Typography,
    content = content,
  )
}
