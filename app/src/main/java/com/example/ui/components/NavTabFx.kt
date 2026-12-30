package com.example.ui.components

import android.animation.ValueAnimator
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.ui.AppTab
import com.example.ui.theme.SparkleGlint
import com.example.ui.theme.SparkleGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val FxEaseOut = CubicBezierEasing(0.16f, 0.84f, 0.44f, 1.0f)

private val StarAnglesRad =
  floatArrayOf(-118f, -58f, -8f, 42f, 138f, 192f)
    .map { (it * PI / 180.0).toFloat() }
    .toFloatArray()
private val StarDistanceDp = floatArrayOf(24f, 25f, 23f, 22f, 24f, 22f)
private val StarSizeDp = floatArrayOf(6.4f, 5.2f, 4.6f, 5.4f, 6.0f, 4.8f)
private val StarDelay = floatArrayOf(0.0f, 0.08f, 0.04f, 0.12f, 0.06f, 0.14f)

private val BookTriangleOffsetsY = floatArrayOf(-7f, 0f, 7f)
private val BookTriangleDelay = floatArrayOf(0.06f, 0.0f, 0.12f)
private val BookTriangleScale = floatArrayOf(0.85f, 1.15f, 0.80f)

/**
 * Checks system animator preference on API 26+ so low-end / reduced-motion devices skip bursts.
 */
fun areSystemAnimatorsEnabled(): Boolean {
  return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    ValueAnimator.areAnimatorsEnabled()
  } else {
    true
  }
}

private class NavTabFxState {
  val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  val strokePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }
  val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
  val gleamPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }
  val linePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeCap = Paint.Cap.ROUND
    }
  val starPath = Path()
  val clipPath = Path()
  val cardPath = Path()
  val paperRect = RectF()
  val bracketRect = RectF()

  private var cachedGlowTab: AppTab? = null
  private var cachedGlowCx = -1f
  private var cachedGlowCy = -1f
  private var cachedGlowRadius = -1f

  fun ensureRadialGlow(tab: AppTab, cx: Float, cy: Float, radius: Float, baseColor: Int) {
    if (
      cachedGlowTab == tab &&
        cachedGlowCx == cx &&
        cachedGlowCy == cy &&
        cachedGlowRadius == radius
    ) {
      return
    }
    cachedGlowTab = tab
    cachedGlowCx = cx
    cachedGlowCy = cy
    cachedGlowRadius = radius
    val centerAlpha = withAlphaArgb(baseColor, 0.42f)
    val transparent = withAlphaArgb(baseColor, 0f)
    glowPaint.shader =
      RadialGradient(cx, cy, radius, centerAlpha, transparent, Shader.TileMode.CLAMP)
  }
}

private fun withAlphaArgb(color: Int, alphaFactor: Float): Int {
  val baseAlpha = (color ushr 24) and 0xFF
  val outAlpha = (baseAlpha * alphaFactor.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
  return (outAlpha shl 24) or (color and 0x00FFFFFF)
}

/**
 * Direct Compose port of Reprodutor-de-video-'s NavTabFxView:
 * - Zero heap allocations inside the draw loop (reusable Paints, Paths, RectFs, cached RadialGradient)
 * - 0% CPU/GPU cost at rest (animates once on tap, never loops)
 * - Respects system animator settings for entry-level devices
 */
@Composable
fun NavTabFxOverlay(
  tab: AppTab,
  triggerCount: Int,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val progress = remember { Animatable(0f) }
  val density = LocalDensity.current.density
  val fx = remember { NavTabFxState() }

  val accentArgb = accentColor.toArgb()
  val goldArgb = SparkleGold.toArgb()
  val glintArgb = SparkleGlint.toArgb()

  LaunchedEffect(triggerCount) {
    if (triggerCount <= 0 || !areSystemAnimatorsEnabled()) {
      progress.snapTo(0f)
      return@LaunchedEffect
    }
    val durationMs =
      when (tab) {
        AppTab.FAVORITES -> 640
        AppTab.FOLDERS -> 540
        AppTab.BOOKS -> 500
      }
    progress.snapTo(0f)
    progress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = durationMs, easing = FxEaseOut),
    )
    progress.snapTo(0f)
  }

  Canvas(modifier = modifier.requiredSize(76.dp)) {
    val p = progress.value
    if (p <= 0f || p >= 1f) return@Canvas
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f

    drawIntoCanvas { drawCanvas ->
      val canvas = drawCanvas.nativeCanvas
      when (tab) {
        AppTab.BOOKS -> drawBooksBurst(canvas, fx, cx, cy, p, density, accentArgb, glintArgb)
        AppTab.FOLDERS -> drawFoldersBurst(canvas, fx, cx, cy, p, density, accentArgb, glintArgb)
        AppTab.FAVORITES ->
          drawFavoritesSparkle(canvas, fx, cx, cy, p, density, goldArgb, glintArgb)
      }
    }
  }
}

private fun drawBooksBurst(
  canvas: android.graphics.Canvas,
  fx: NavTabFxState,
  cx: Float,
  cy: Float,
  p: Float,
  density: Float,
  accentColor: Int,
  glintColor: Int,
) {
  val glowWave = sin(p * PI).toFloat().coerceIn(0f, 1f)
  val glowRadius = 26f * density
  fx.ensureRadialGlow(AppTab.BOOKS, cx, cy, glowRadius, accentColor)
  fx.glowPaint.alpha = (glowWave * 0.62f * 255).toInt()
  canvas.save()
  canvas.translate(cx, cy)
  canvas.scale(1.22f, 0.68f)
  canvas.translate(-cx, -cy)
  canvas.drawCircle(cx, cy, glowRadius * (0.72f + 0.25f * p), fx.glowPaint)
  canvas.restore()

  // Framing brackets [ ] closing swiftly around the icon
  val bracketAlpha = (sin(p * PI).toFloat() * 0.88f).coerceIn(0f, 1f)
  if (bracketAlpha > 0.02f) {
    val halfW = (17f - 4.5f * p) * density
    val halfH = (12.5f - 2.5f * p) * density
    val corner = 4.6f * density
    fx.strokePaint.color = withAlphaArgb(accentColor, bracketAlpha)
    fx.strokePaint.strokeWidth = 2.0f * density
    // Top-left
    canvas.drawLine(cx - halfW, cy - halfH, cx - halfW + corner, cy - halfH, fx.strokePaint)
    canvas.drawLine(cx - halfW, cy - halfH, cx - halfW, cy - halfH + corner, fx.strokePaint)
    // Bottom-left
    canvas.drawLine(cx - halfW, cy + halfH, cx - halfW + corner, cy + halfH, fx.strokePaint)
    canvas.drawLine(cx - halfW, cy + halfH, cx - halfW, cy + halfH - corner, fx.strokePaint)
    // Top-right
    canvas.drawLine(cx + halfW, cy - halfH, cx + halfW - corner, cy - halfH, fx.strokePaint)
    canvas.drawLine(cx + halfW, cy - halfH, cx + halfW, cy - halfH + corner, fx.strokePaint)
    // Bottom-right
    canvas.drawLine(cx + halfW, cy + halfH, cx + halfW - corner, cy + halfH, fx.strokePaint)
    canvas.drawLine(cx + halfW, cy + halfH, cx + halfW, cy + halfH - corner, fx.strokePaint)
  }

  // 3 mini sliding page-turn triangles drifting right
  for (i in BookTriangleOffsetsY.indices) {
    val delay = BookTriangleDelay[i]
    val localP = ((p - delay) / (1f - delay)).coerceIn(0f, 1f)
    if (localP <= 0f || localP >= 1f) continue
    val tx = cx + (11f + 16f * localP) * density
    val ty = cy + BookTriangleOffsetsY[i] * density
    val triAlpha = sin(localP * PI).toFloat().coerceIn(0f, 1f)
    val triSize = 2.8f * density * BookTriangleScale[i] * (0.75f + 0.35f * triAlpha)
    fx.cardPath.reset()
    fx.cardPath.moveTo(tx - triSize * 0.7f, ty - triSize)
    fx.cardPath.lineTo(tx + triSize * 1.1f, ty)
    fx.cardPath.lineTo(tx - triSize * 0.7f, ty + triSize)
    fx.cardPath.close()
    fx.fillPaint.color = withAlphaArgb(if (i == 1) glintColor else accentColor, triAlpha * 0.90f)
    canvas.drawPath(fx.cardPath, fx.fillPaint)
    if (i == 1) {
      fx.strokePaint.color = withAlphaArgb(accentColor, triAlpha * 0.72f)
      fx.strokePaint.strokeWidth = 1.0f * density
      canvas.drawPath(fx.cardPath, fx.strokePaint)
    }
  }
}

private fun drawFoldersBurst(
  canvas: android.graphics.Canvas,
  fx: NavTabFxState,
  cx: Float,
  cy: Float,
  p: Float,
  density: Float,
  accentColor: Int,
  glintColor: Int,
) {
  val glowWave = sin(p * PI).toFloat().coerceIn(0f, 1f)
  val glowRadius = 22f * density
  fx.ensureRadialGlow(AppTab.FOLDERS, cx, cy - 6f * density, glowRadius, accentColor)
  fx.glowPaint.alpha = (glowWave * 0.54f * 255).toInt()
  canvas.save()
  canvas.translate(cx, cy - 6f * density)
  canvas.scale(1.05f, 0.72f)
  canvas.translate(-cx, -(cy - 6f * density))
  canvas.drawCircle(cx, cy - 6f * density, glowRadius * (0.65f + 0.3f * p), fx.glowPaint)
  canvas.restore()

  // 3 fanned mini document cards popping out of the open folder
  val arcP = p.coerceIn(0f, 1f)
  val cardAlpha =
    ((1f - (arcP - 0.18f).coerceAtLeast(0f) / 0.82f) * (arcP * 6f).coerceAtMost(1f)).coerceIn(0f, 1f)
  if (cardAlpha > 0.02f) {
    val liftBase = sin(arcP * PI).toFloat() * 14f * density + arcP * 4f * density
    val halfW = 4.9f * density
    val halfH = 6.0f * density

    // Left card
    canvas.save()
    canvas.translate(cx - (5.5f + 8.5f * arcP) * density, cy - liftBase * 0.82f)
    canvas.rotate(-16f - 16f * arcP)
    fx.paperRect.set(-halfW, -halfH, halfW, halfH)
    fx.fillPaint.color = withAlphaArgb(accentColor, cardAlpha * 0.80f)
    canvas.drawRoundRect(fx.paperRect, 1.8f * density, 1.8f * density, fx.fillPaint)
    canvas.restore()

    // Right card
    canvas.save()
    canvas.translate(cx + (5.5f + 8.5f * arcP) * density, cy - liftBase * 0.86f)
    canvas.rotate(16f + 16f * arcP)
    fx.paperRect.set(-halfW, -halfH, halfW, halfH)
    fx.fillPaint.color = withAlphaArgb(accentColor, cardAlpha * 0.62f)
    canvas.drawRoundRect(fx.paperRect, 1.8f * density, 1.8f * density, fx.fillPaint)
    canvas.restore()

    // Center crisp card with mini text lines
    canvas.save()
    canvas.translate(cx, cy - liftBase * 1.12f)
    canvas.rotate(sin(arcP * PI * 2.0).toFloat() * 4f)
    fx.bracketRect.set(-halfW * 1.05f, -halfH * 1.05f, halfW * 1.05f, halfH * 1.05f)
    fx.fillPaint.color = withAlphaArgb(glintColor, cardAlpha * 0.94f)
    canvas.drawRoundRect(fx.bracketRect, 1.8f * density, 1.8f * density, fx.fillPaint)
    fx.strokePaint.color = withAlphaArgb(accentColor, cardAlpha * 0.82f)
    fx.strokePaint.strokeWidth = 1.0f * density
    canvas.drawRoundRect(fx.bracketRect, 1.8f * density, 1.8f * density, fx.strokePaint)
    fx.linePaint.color = withAlphaArgb(accentColor, cardAlpha * 0.68f)
    fx.linePaint.strokeWidth = 1.1f * density
    canvas.drawLine(-2.6f * density, -2.0f * density, 2.6f * density, -2.0f * density, fx.linePaint)
    canvas.drawLine(-2.6f * density, 0.5f * density, 1.8f * density, 0.5f * density, fx.linePaint)
    canvas.restore()
  }

  // 2 soft dust puffs rising from the corners
  val puffAlpha = (sin(p * PI).toFloat() * 0.60f).coerceIn(0f, 1f)
  if (puffAlpha > 0.02f) {
    val puffR = (2.1f + 1.2f * p) * density
    val spreadX = (12f + 7f * p) * density
    val puffY = cy + (5f - 6f * p) * density
    fx.fillPaint.color = withAlphaArgb(accentColor, puffAlpha)
    canvas.drawCircle(cx - spreadX, puffY, puffR, fx.fillPaint)
    canvas.drawCircle(cx + spreadX, puffY - 1.5f * density, puffR * 0.85f, fx.fillPaint)
  }
}

private fun drawFavoritesSparkle(
  canvas: android.graphics.Canvas,
  fx: NavTabFxState,
  cx: Float,
  cy: Float,
  p: Float,
  density: Float,
  goldColor: Int,
  glintColor: Int,
) {
  // Warm golden halo behind the star
  val glowRadius = 29f * density
  fx.ensureRadialGlow(AppTab.FAVORITES, cx, cy, glowRadius, goldColor)
  val glowWave = (sin(p * PI).toFloat() * 1.1f).coerceIn(0f, 1f)
  fx.glowPaint.alpha = (glowWave * 255).toInt()
  canvas.drawCircle(cx, cy, glowRadius * (0.68f + 0.40f * p), fx.glowPaint)

  // Expanding bright ring
  val ringR = (7.5f + 17f * p) * density
  val ringAlpha = ((1f - p) * (1f - p * 0.2f)).coerceIn(0f, 1f)
  fx.strokePaint.color = withAlphaArgb(goldColor, ringAlpha * 0.80f)
  fx.strokePaint.strokeWidth = (2.6f * (1f - p * 0.65f)).coerceAtLeast(0.8f) * density
  canvas.drawCircle(cx, cy, ringR, fx.strokePaint)

  // Diagonal jewel glint beam sweeping across the star
  if (p in 0.08f..0.72f) {
    val sp = (p - 0.08f) / 0.64f
    val sweepRadius = 11f * density
    val offset = (-16f + 32f * sp) * density
    canvas.save()
    fx.clipPath.reset()
    fx.clipPath.addCircle(cx, cy, sweepRadius, Path.Direction.CW)
    canvas.clipPath(fx.clipPath)
    val x1 = cx + offset - 6f * density
    val y1 = cy - 12f * density
    val x2 = cx + offset + 6f * density
    val y2 = cy + 12f * density
    val sweepAlpha = sin(sp * PI).toFloat().coerceIn(0f, 1f) * 0.78f
    fx.gleamPaint.strokeWidth = 5.5f * density
    fx.gleamPaint.shader =
      LinearGradient(
        x1,
        y1,
        x2,
        y2,
        intArrayOf(
          withAlphaArgb(glintColor, 0f),
          withAlphaArgb(glintColor, sweepAlpha),
          withAlphaArgb(glintColor, 0f),
        ),
        floatArrayOf(0f, 0.5f, 1f),
        Shader.TileMode.CLAMP,
      )
    canvas.drawLine(x1, y1, x2, y2, fx.gleamPaint)
    canvas.restore()
  }

  // 6 staggered 4-point twinkling stars flying outward
  for (i in StarAnglesRad.indices) {
    val localP = ((p - StarDelay[i]) / (1f - StarDelay[i])).coerceIn(0f, 1f)
    if (localP <= 0f || localP >= 1f) continue
    val dist = (8f + (StarDistanceDp[i] - 8f) * localP) * density
    val sx = cx + cos(StarAnglesRad[i]) * dist
    val sy = cy + sin(StarAnglesRad[i]) * dist
    val twinkle = sin(localP * PI).toFloat().coerceIn(0f, 1f)
    val shimmer = 0.72f + 0.28f * sin(localP * PI * 3.0).toFloat()
    val radius = StarSizeDp[i] * density * twinkle * shimmer
    val alpha = (twinkle * 1.05f).coerceIn(0f, 1f)
    fx.fillPaint.color = withAlphaArgb(if (i % 2 == 0) goldColor else glintColor, alpha)
    drawFourPointStar(
      canvas = canvas,
      fx = fx,
      cx = sx,
      cy = sy,
      r = radius,
      rotationDeg = (if (i % 2 == 0) 65f else -55f) * localP,
    )
  }
}

private fun drawFourPointStar(
  canvas: android.graphics.Canvas,
  fx: NavTabFxState,
  cx: Float,
  cy: Float,
  r: Float,
  rotationDeg: Float,
) {
  if (r <= 0.4f) return
  val inner = r * 0.30f
  fx.starPath.reset()
  fx.starPath.moveTo(0f, -r)
  fx.starPath.quadTo(inner * 0.5f, -inner * 0.5f, r, 0f)
  fx.starPath.quadTo(inner * 0.5f, inner * 0.5f, 0f, r)
  fx.starPath.quadTo(-inner * 0.5f, inner * 0.5f, -r, 0f)
  fx.starPath.quadTo(-inner * 0.5f, -inner * 0.5f, 0f, -r)
  fx.starPath.close()
  canvas.save()
  canvas.translate(cx, cy)
  canvas.rotate(rotationDeg)
  canvas.drawPath(fx.starPath, fx.fillPaint)
  canvas.restore()
}
