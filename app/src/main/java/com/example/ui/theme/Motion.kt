package com.example.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Unified monochrome editorial motion system so every icon, pill, header,
 * tab transition, and reader overlay shares proportional timing and poise.
 */
object AppMotion {
  // Material 3 emphasized-decelerate & accelerate curves — crisp, calm, zero wobble
  val StandardEase = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
  val ExitEase = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
  val AmbientEase = CubicBezierEasing(0.45f, 0.0f, 0.55f, 1.0f)

  const val DurationQuick = 120
  const val DurationStandard = 190
  const val DurationEmphasis = 230
  const val DurationAmbient = 1600

  const val PressScale = 0.92f
  const val ActiveIconScale = 1.06f

  val PressSpring =
    spring<Float>(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessMedium,
    )

  fun <T> enterTween(durationMillis: Int = DurationStandard) =
    tween<T>(durationMillis = durationMillis, easing = StandardEase)

  fun <T> exitTween(durationMillis: Int = DurationQuick) =
    tween<T>(durationMillis = durationMillis, easing = ExitEase)

  val SizeEnterTween = tween<IntSize>(durationMillis = DurationStandard, easing = StandardEase)
  val SizeExitTween = tween<IntSize>(durationMillis = DurationStandard, easing = StandardEase)

  val SlideEnterTween = tween<IntOffset>(durationMillis = DurationEmphasis, easing = StandardEase)
  val SlideExitTween = tween<IntOffset>(durationMillis = DurationStandard, easing = ExitEase)
}
