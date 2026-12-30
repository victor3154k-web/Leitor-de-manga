package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight replacement for material-icons-extended containing only the 32 icons
 * actually used by Leitor ZIP (saves ~44 MB of uncompressed DEX bytecode).
 */
object AppIcons {
  private var _menubook: ImageVector? = null
  val MenuBook: ImageVector
    get() {
      _menubook?.let { return it }
      return ImageVector.Builder(name = "MenuBook", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f, autoMirror = true).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(17.5f, 4.5f)
          curveToRelative(-1.95f, 0.0f, -4.05f, 0.4f, -5.5f, 1.5f)
          curveToRelative(-1.45f, -1.1f, -3.55f, -1.5f, -5.5f, -1.5f)
          curveToRelative(-1.45f, 0.0f, -2.99f, 0.22f, -4.28f, 0.79f)
          curveTo(1.49f, 5.62f, 1.0f, 6.33f, 1.0f, 7.14f)
          lineToRelative(0.0f, 11.28f)
          curveToRelative(0.0f, 1.3f, 1.22f, 2.26f, 2.48f, 1.94f)
          curveTo(4.46f, 20.11f, 5.5f, 20.0f, 6.5f, 20.0f)
          curveToRelative(1.56f, 0.0f, 3.22f, 0.26f, 4.56f, 0.92f)
          curveToRelative(0.6f, 0.3f, 1.28f, 0.3f, 1.87f, 0.0f)
          curveToRelative(1.34f, -0.67f, 3.0f, -0.92f, 4.56f, -0.92f)
          curveToRelative(1.0f, 0.0f, 2.04f, 0.11f, 3.02f, 0.36f)
          curveToRelative(1.26f, 0.33f, 2.48f, -0.63f, 2.48f, -1.94f)
          lineToRelative(0.0f, -11.28f)
          curveToRelative(0.0f, -0.81f, -0.49f, -1.52f, -1.22f, -1.85f)
          curveTo(20.49f, 4.72f, 18.95f, 4.5f, 17.5f, 4.5f)
          close()
          moveTo(21.0f, 17.23f)
          curveToRelative(0.0f, 0.63f, -0.58f, 1.09f, -1.2f, 0.98f)
          curveToRelative(-0.75f, -0.14f, -1.53f, -0.2f, -2.3f, -0.2f)
          curveToRelative(-1.7f, 0.0f, -4.15f, 0.65f, -5.5f, 1.5f)
          verticalLineTo(8.0f)
          curveToRelative(1.35f, -0.85f, 3.8f, -1.5f, 5.5f, -1.5f)
          curveToRelative(0.92f, 0.0f, 1.83f, 0.09f, 2.7f, 0.28f)
          curveToRelative(0.46f, 0.1f, 0.8f, 0.51f, 0.8f, 0.98f)
          verticalLineTo(17.23f)
          close()
        }
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(13.98f, 11.01f)
          curveToRelative(-0.32f, 0.0f, -0.61f, -0.2f, -0.71f, -0.52f)
          curveToRelative(-0.13f, -0.39f, 0.09f, -0.82f, 0.48f, -0.94f)
          curveToRelative(1.54f, -0.5f, 3.53f, -0.66f, 5.36f, -0.45f)
          curveToRelative(0.41f, 0.05f, 0.71f, 0.42f, 0.66f, 0.83f)
          curveToRelative(-0.05f, 0.41f, -0.42f, 0.71f, -0.83f, 0.66f)
          curveToRelative(-1.62f, -0.19f, -3.39f, -0.04f, -4.73f, 0.39f)
          curveTo(14.13f, 10.99f, 14.05f, 11.01f, 13.98f, 11.01f)
          close()
        }
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(13.98f, 13.67f)
          curveToRelative(-0.32f, 0.0f, -0.61f, -0.2f, -0.71f, -0.52f)
          curveToRelative(-0.13f, -0.39f, 0.09f, -0.82f, 0.48f, -0.94f)
          curveToRelative(1.53f, -0.5f, 3.53f, -0.66f, 5.36f, -0.45f)
          curveToRelative(0.41f, 0.05f, 0.71f, 0.42f, 0.66f, 0.83f)
          curveToRelative(-0.05f, 0.41f, -0.42f, 0.71f, -0.83f, 0.66f)
          curveToRelative(-1.62f, -0.19f, -3.39f, -0.04f, -4.73f, 0.39f)
          curveTo(14.13f, 13.66f, 14.05f, 13.67f, 13.98f, 13.67f)
          close()
        }
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(13.98f, 16.33f)
          curveToRelative(-0.32f, 0.0f, -0.61f, -0.2f, -0.71f, -0.52f)
          curveToRelative(-0.13f, -0.39f, 0.09f, -0.82f, 0.48f, -0.94f)
          curveToRelative(1.53f, -0.5f, 3.53f, -0.66f, 5.36f, -0.45f)
          curveToRelative(0.41f, 0.05f, 0.71f, 0.42f, 0.66f, 0.83f)
          curveToRelative(-0.05f, 0.41f, -0.42f, 0.7f, -0.83f, 0.66f)
          curveToRelative(-1.62f, -0.19f, -3.39f, -0.04f, -4.73f, 0.39f)
          curveTo(14.13f, 16.32f, 14.05f, 16.33f, 13.98f, 16.33f)
          close()
        }
      }.build().also { _menubook = it }
    }

  private var _navigatebefore: ImageVector? = null
  val NavigateBefore: ImageVector
    get() {
      _navigatebefore?.let { return it }
      return ImageVector.Builder(name = "NavigateBefore", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f, autoMirror = true).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(14.91f, 6.71f)
          curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
          lineTo(8.91f, 11.3f)
          curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
          lineToRelative(4.59f, 4.59f)
          curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
          curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
          lineTo(11.03f, 12.0f)
          lineToRelative(3.88f, -3.88f)
          curveToRelative(0.38f, -0.39f, 0.38f, -1.03f, 0.0f, -1.41f)
          close()
        }
      }.build().also { _navigatebefore = it }
    }

  private var _navigatenext: ImageVector? = null
  val NavigateNext: ImageVector
    get() {
      _navigatenext?.let { return it }
      return ImageVector.Builder(name = "NavigateNext", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f, autoMirror = true).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(9.31f, 6.71f)
          curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
          lineTo(13.19f, 12.0f)
          lineToRelative(-3.88f, 3.88f)
          curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
          curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
          lineToRelative(4.59f, -4.59f)
          curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
          lineTo(10.72f, 6.7f)
          curveToRelative(-0.38f, -0.38f, -1.02f, -0.38f, -1.41f, 0.01f)
          close()
        }
      }.build().also { _navigatenext = it }
    }

  private var _sort: ImageVector? = null
  val Sort: ImageVector
    get() {
      _sort?.let { return it }
      return ImageVector.Builder(name = "Sort", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f, autoMirror = true).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(4.0f, 18.0f)
          horizontalLineToRelative(4.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          lineTo(4.0f, 16.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
          close()
          moveTo(3.0f, 7.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(16.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          lineTo(4.0f, 6.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          close()
          moveTo(4.0f, 13.0f)
          horizontalLineToRelative(10.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          lineTo(4.0f, 11.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
          close()
        }
      }.build().also { _sort = it }
    }

  private var _viewlist: ImageVector? = null
  val ViewList: ImageVector
    get() {
      _viewlist?.let { return it }
      return ImageVector.Builder(name = "ViewList", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f, autoMirror = true).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(4.0f, 14.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(-2.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineTo(4.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(2.0f)
          curveTo(3.0f, 13.55f, 3.45f, 14.0f, 4.0f, 14.0f)
          close()
          moveTo(4.0f, 19.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(-2.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineTo(4.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(2.0f)
          curveTo(3.0f, 18.55f, 3.45f, 19.0f, 4.0f, 19.0f)
          close()
          moveTo(4.0f, 9.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineTo(6.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineTo(4.0f)
          curveTo(3.45f, 5.0f, 3.0f, 5.45f, 3.0f, 6.0f)
          verticalLineToRelative(2.0f)
          curveTo(3.0f, 8.55f, 3.45f, 9.0f, 4.0f, 9.0f)
          close()
          moveTo(9.0f, 14.0f)
          horizontalLineToRelative(11.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(-2.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineTo(9.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(2.0f)
          curveTo(8.0f, 13.55f, 8.45f, 14.0f, 9.0f, 14.0f)
          close()
          moveTo(9.0f, 19.0f)
          horizontalLineToRelative(11.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(-2.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineTo(9.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(2.0f)
          curveTo(8.0f, 18.55f, 8.45f, 19.0f, 9.0f, 19.0f)
          close()
          moveTo(8.0f, 6.0f)
          verticalLineToRelative(2.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(11.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineTo(6.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineTo(9.0f)
          curveTo(8.45f, 5.0f, 8.0f, 5.45f, 8.0f, 6.0f)
          close()
        }
      }.build().also { _viewlist = it }
    }

  private var _folderoutlined: ImageVector? = null
  val FolderOutlined: ImageVector
    get() {
      _folderoutlined?.let { return it }
      return ImageVector.Builder(name = "FolderOutlined", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(9.17f, 6.0f)
          lineToRelative(2.0f, 2.0f)
          horizontalLineTo(20.0f)
          verticalLineToRelative(10.0f)
          horizontalLineTo(4.0f)
          verticalLineTo(6.0f)
          horizontalLineToRelative(5.17f)
          moveTo(10.0f, 4.0f)
          horizontalLineTo(4.0f)
          curveToRelative(-1.1f, 0.0f, -1.99f, 0.9f, -1.99f, 2.0f)
          lineTo(2.0f, 18.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(16.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineTo(8.0f)
          curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
          horizontalLineToRelative(-8.0f)
          lineToRelative(-2.0f, -2.0f)
          close()
        }
      }.build().also { _folderoutlined = it }
    }

  private var _menubookoutlined: ImageVector? = null
  val MenuBookOutlined: ImageVector
    get() {
      _menubookoutlined?.let { return it }
      return ImageVector.Builder(name = "MenuBookOutlined", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(21.0f, 5.0f)
          curveToRelative(-1.11f, -0.35f, -2.33f, -0.5f, -3.5f, -0.5f)
          curveToRelative(-1.95f, 0.0f, -4.05f, 0.4f, -5.5f, 1.5f)
          curveToRelative(-1.45f, -1.1f, -3.55f, -1.5f, -5.5f, -1.5f)
          reflectiveCurveTo(2.45f, 4.9f, 1.0f, 6.0f)
          verticalLineToRelative(14.65f)
          curveToRelative(0.0f, 0.25f, 0.25f, 0.5f, 0.5f, 0.5f)
          curveToRelative(0.1f, 0.0f, 0.15f, -0.05f, 0.25f, -0.05f)
          curveTo(3.1f, 20.45f, 5.05f, 20.0f, 6.5f, 20.0f)
          curveToRelative(1.95f, 0.0f, 4.05f, 0.4f, 5.5f, 1.5f)
          curveToRelative(1.35f, -0.85f, 3.8f, -1.5f, 5.5f, -1.5f)
          curveToRelative(1.65f, 0.0f, 3.35f, 0.3f, 4.75f, 1.05f)
          curveToRelative(0.1f, 0.05f, 0.15f, 0.05f, 0.25f, 0.05f)
          curveToRelative(0.25f, 0.0f, 0.5f, -0.25f, 0.5f, -0.5f)
          verticalLineTo(6.0f)
          curveTo(22.4f, 5.55f, 21.75f, 5.25f, 21.0f, 5.0f)
          close()
          moveTo(21.0f, 18.5f)
          curveToRelative(-1.1f, -0.35f, -2.3f, -0.5f, -3.5f, -0.5f)
          curveToRelative(-1.7f, 0.0f, -4.15f, 0.65f, -5.5f, 1.5f)
          verticalLineTo(8.0f)
          curveToRelative(1.35f, -0.85f, 3.8f, -1.5f, 5.5f, -1.5f)
          curveToRelative(1.2f, 0.0f, 2.4f, 0.15f, 3.5f, 0.5f)
          verticalLineTo(18.5f)
          close()
        }
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(17.5f, 10.5f)
          curveToRelative(0.88f, 0.0f, 1.73f, 0.09f, 2.5f, 0.26f)
          verticalLineTo(9.24f)
          curveTo(19.21f, 9.09f, 18.36f, 9.0f, 17.5f, 9.0f)
          curveToRelative(-1.7f, 0.0f, -3.24f, 0.29f, -4.5f, 0.83f)
          verticalLineToRelative(1.66f)
          curveTo(14.13f, 10.85f, 15.7f, 10.5f, 17.5f, 10.5f)
          close()
        }
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(13.0f, 12.49f)
          verticalLineToRelative(1.66f)
          curveToRelative(1.13f, -0.64f, 2.7f, -0.99f, 4.5f, -0.99f)
          curveToRelative(0.88f, 0.0f, 1.73f, 0.09f, 2.5f, 0.26f)
          verticalLineTo(11.9f)
          curveToRelative(-0.79f, -0.15f, -1.64f, -0.24f, -2.5f, -0.24f)
          curveTo(15.8f, 11.66f, 14.26f, 11.96f, 13.0f, 12.49f)
          close()
        }
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(17.5f, 14.33f)
          curveToRelative(-1.7f, 0.0f, -3.24f, 0.29f, -4.5f, 0.83f)
          verticalLineToRelative(1.66f)
          curveToRelative(1.13f, -0.64f, 2.7f, -0.99f, 4.5f, -0.99f)
          curveToRelative(0.88f, 0.0f, 1.73f, 0.09f, 2.5f, 0.26f)
          verticalLineToRelative(-1.52f)
          curveTo(19.21f, 14.41f, 18.36f, 14.33f, 17.5f, 14.33f)
          close()
        }
      }.build().also { _menubookoutlined = it }
    }

  private var _staroutline: ImageVector? = null
  val StarOutline: ImageVector
    get() {
      _staroutline?.let { return it }
      return ImageVector.Builder(name = "StarOutline", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(22.0f, 9.24f)
          lineToRelative(-7.19f, -0.62f)
          lineTo(12.0f, 2.0f)
          lineTo(9.19f, 8.63f)
          lineTo(2.0f, 9.24f)
          lineToRelative(5.46f, 4.73f)
          lineTo(5.82f, 21.0f)
          lineTo(12.0f, 17.27f)
          lineTo(18.18f, 21.0f)
          lineToRelative(-1.63f, -7.03f)
          lineTo(22.0f, 9.24f)
          close()
          moveTo(12.0f, 15.4f)
          lineToRelative(-3.76f, 2.27f)
          lineToRelative(1.0f, -4.28f)
          lineToRelative(-3.32f, -2.88f)
          lineToRelative(4.38f, -0.38f)
          lineTo(12.0f, 6.1f)
          lineToRelative(1.71f, 4.04f)
          lineToRelative(4.38f, 0.38f)
          lineToRelative(-3.32f, 2.88f)
          lineToRelative(1.0f, 4.28f)
          lineTo(12.0f, 15.4f)
          close()
        }
      }.build().also { _staroutline = it }
    }

  private var _brokenimage: ImageVector? = null
  val BrokenImage: ImageVector
    get() {
      _brokenimage?.let { return it }
      return ImageVector.Builder(name = "BrokenImage", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(21.0f, 5.0f)
          verticalLineToRelative(6.59f)
          lineToRelative(-2.29f, -2.3f)
          curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0.0f)
          lineTo(14.0f, 12.59f)
          lineTo(10.71f, 9.3f)
          curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
          lineTo(6.0f, 12.59f)
          lineTo(3.0f, 9.58f)
          lineTo(3.0f, 5.0f)
          curveToRelative(0.0f, -1.1f, 0.9f, -2.0f, 2.0f, -2.0f)
          horizontalLineToRelative(14.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, 0.9f, 2.0f, 2.0f)
          close()
          moveTo(18.0f, 11.42f)
          lineToRelative(3.0f, 3.01f)
          lineTo(21.0f, 19.0f)
          curveToRelative(0.0f, 1.1f, -0.9f, 2.0f, -2.0f, 2.0f)
          lineTo(5.0f, 21.0f)
          curveToRelative(-1.1f, 0.0f, -2.0f, -0.9f, -2.0f, -2.0f)
          verticalLineToRelative(-6.58f)
          lineToRelative(2.29f, 2.29f)
          curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
          lineToRelative(3.3f, -3.3f)
          lineToRelative(3.29f, 3.29f)
          curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
          lineToRelative(3.3f, -3.28f)
          close()
        }
      }.build().also { _brokenimage = it }
    }

  private var _cropfree: ImageVector? = null
  val CropFree: ImageVector
    get() {
      _cropfree?.let { return it }
      return ImageVector.Builder(name = "CropFree", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(3.0f, 5.0f)
          verticalLineToRelative(3.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
          lineTo(5.0f, 6.0f)
          curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          lineTo(5.0f, 3.0f)
          curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
          close()
          moveTo(4.0f, 15.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(3.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(3.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          lineTo(6.0f, 19.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
          verticalLineToRelative(-2.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          close()
          moveTo(19.0f, 18.0f)
          curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
          horizontalLineToRelative(-2.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(3.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineToRelative(-3.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(2.0f)
          close()
          moveTo(19.0f, 3.0f)
          horizontalLineToRelative(-3.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
          verticalLineToRelative(2.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
          lineTo(21.0f, 5.0f)
          curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
          close()
        }
      }.build().also { _cropfree = it }
    }

  private var _deleteoutline: ImageVector? = null
  val DeleteOutline: ImageVector
    get() {
      _deleteoutline?.let { return it }
      return ImageVector.Builder(name = "DeleteOutline", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(6.0f, 19.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(8.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          lineTo(18.0f, 9.0f)
          curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
          lineTo(8.0f, 7.0f)
          curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
          verticalLineToRelative(10.0f)
          close()
          moveTo(9.0f, 9.0f)
          horizontalLineToRelative(6.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
          verticalLineToRelative(8.0f)
          curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
          lineTo(9.0f, 19.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
          verticalLineToRelative(-8.0f)
          curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
          close()
          moveTo(15.5f, 4.0f)
          lineToRelative(-0.71f, -0.71f)
          curveToRelative(-0.18f, -0.18f, -0.44f, -0.29f, -0.7f, -0.29f)
          lineTo(9.91f, 3.0f)
          curveToRelative(-0.26f, 0.0f, -0.52f, 0.11f, -0.7f, 0.29f)
          lineTo(8.5f, 4.0f)
          lineTo(6.0f, 4.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(12.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineToRelative(-2.5f)
          close()
        }
      }.build().also { _deleteoutline = it }
    }

  private var _deletesweep: ImageVector? = null
  val DeleteSweep: ImageVector
    get() {
      _deletesweep?.let { return it }
      return ImageVector.Builder(name = "DeleteSweep", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(16.0f, 16.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
          reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
          horizontalLineToRelative(-2.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
          reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
          close()
          moveTo(16.0f, 8.0f)
          horizontalLineToRelative(5.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
          reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
          horizontalLineToRelative(-5.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
          reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
          close()
          moveTo(16.0f, 12.0f)
          horizontalLineToRelative(4.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
          reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
          horizontalLineToRelative(-4.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
          reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
          close()
          moveTo(3.0f, 18.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(6.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          lineTo(13.0f, 8.0f)
          lineTo(3.0f, 8.0f)
          verticalLineToRelative(10.0f)
          close()
          moveTo(13.0f, 5.0f)
          horizontalLineToRelative(-2.0f)
          lineToRelative(-0.71f, -0.71f)
          curveToRelative(-0.18f, -0.18f, -0.44f, -0.29f, -0.7f, -0.29f)
          lineTo(6.41f, 4.0f)
          curveToRelative(-0.26f, 0.0f, -0.52f, 0.11f, -0.7f, 0.29f)
          lineTo(5.0f, 5.0f)
          lineTo(3.0f, 5.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(10.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          close()
        }
      }.build().also { _deletesweep = it }
    }

  private var _erroroutline: ImageVector? = null
  val ErrorOutline: ImageVector
    get() {
      _erroroutline?.let { return it }
      return ImageVector.Builder(name = "ErrorOutline", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(12.0f, 7.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
          verticalLineToRelative(4.0f)
          curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
          reflectiveCurveToRelative(-1.0f, -0.45f, -1.0f, -1.0f)
          lineTo(11.0f, 8.0f)
          curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
          close()
          moveTo(11.99f, 2.0f)
          curveTo(6.47f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
          reflectiveCurveToRelative(4.47f, 10.0f, 9.99f, 10.0f)
          curveTo(17.52f, 22.0f, 22.0f, 17.52f, 22.0f, 12.0f)
          reflectiveCurveTo(17.52f, 2.0f, 11.99f, 2.0f)
          close()
          moveTo(12.0f, 20.0f)
          curveToRelative(-4.42f, 0.0f, -8.0f, -3.58f, -8.0f, -8.0f)
          reflectiveCurveToRelative(3.58f, -8.0f, 8.0f, -8.0f)
          reflectiveCurveToRelative(8.0f, 3.58f, 8.0f, 8.0f)
          reflectiveCurveToRelative(-3.58f, 8.0f, -8.0f, 8.0f)
          close()
          moveTo(13.0f, 17.0f)
          horizontalLineToRelative(-2.0f)
          verticalLineToRelative(-2.0f)
          horizontalLineToRelative(2.0f)
          verticalLineToRelative(2.0f)
          close()
        }
      }.build().also { _erroroutline = it }
    }

  private var _filedownload: ImageVector? = null
  val FileDownload: ImageVector
    get() {
      _filedownload?.let { return it }
      return ImageVector.Builder(name = "FileDownload", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(16.59f, 9.0f)
          horizontalLineTo(15.0f)
          verticalLineTo(4.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineToRelative(-4.0f)
          curveTo(9.45f, 3.0f, 9.0f, 3.45f, 9.0f, 4.0f)
          verticalLineToRelative(5.0f)
          horizontalLineTo(7.41f)
          curveToRelative(-0.89f, 0.0f, -1.34f, 1.08f, -0.71f, 1.71f)
          lineToRelative(4.59f, 4.59f)
          curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
          lineToRelative(4.59f, -4.59f)
          curveTo(17.92f, 10.08f, 17.48f, 9.0f, 16.59f, 9.0f)
          close()
          moveTo(5.0f, 19.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(12.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineTo(6.0f)
          curveTo(5.45f, 18.0f, 5.0f, 18.45f, 5.0f, 19.0f)
          close()
        }
      }.build().also { _filedownload = it }
    }

  private var _fileupload: ImageVector? = null
  val FileUpload: ImageVector
    get() {
      _fileupload?.let { return it }
      return ImageVector.Builder(name = "FileUpload", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(7.4f, 10.0f)
          horizontalLineToRelative(1.59f)
          verticalLineToRelative(5.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(4.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(-5.0f)
          horizontalLineToRelative(1.59f)
          curveToRelative(0.89f, 0.0f, 1.34f, -1.08f, 0.71f, -1.71f)
          lineTo(12.7f, 3.7f)
          curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
          lineTo(6.7f, 8.29f)
          curveTo(6.07f, 8.92f, 6.51f, 10.0f, 7.4f, 10.0f)
          close()
          moveTo(5.0f, 19.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(12.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineTo(6.0f)
          curveTo(5.45f, 18.0f, 5.0f, 18.45f, 5.0f, 19.0f)
          close()
        }
      }.build().also { _fileupload = it }
    }

  private var _fitscreen: ImageVector? = null
  val FitScreen: ImageVector
    get() {
      _fitscreen?.let { return it }
      return ImageVector.Builder(name = "FitScreen", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(18.0f, 4.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, 0.9f, 2.0f, 2.0f)
          verticalLineToRelative(2.0f)
          curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
          horizontalLineToRelative(0.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
          verticalLineTo(6.0f)
          horizontalLineToRelative(-2.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
          verticalLineToRelative(0.0f)
          curveTo(17.0f, 4.45f, 17.45f, 4.0f, 18.0f, 4.0f)
          close()
          moveTo(4.0f, 8.0f)
          lineToRelative(0.0f, -2.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(0.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineTo(4.0f)
          curveTo(2.9f, 4.0f, 2.0f, 4.9f, 2.0f, 6.0f)
          lineToRelative(0.0f, 2.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(0.0f)
          curveTo(3.55f, 9.0f, 4.0f, 8.55f, 4.0f, 8.0f)
          close()
          moveTo(20.0f, 16.0f)
          verticalLineToRelative(2.0f)
          horizontalLineToRelative(-2.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(0.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineToRelative(-2.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineToRelative(0.0f)
          curveTo(20.45f, 15.0f, 20.0f, 15.45f, 20.0f, 16.0f)
          close()
          moveTo(6.0f, 18.0f)
          horizontalLineTo(4.0f)
          verticalLineToRelative(-2.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineToRelative(0.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(2.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(0.0f)
          curveTo(7.0f, 18.45f, 6.55f, 18.0f, 6.0f, 18.0f)
          close()
          moveTo(16.0f, 8.0f)
          horizontalLineTo(8.0f)
          curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
          verticalLineToRelative(4.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(8.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineToRelative(-4.0f)
          curveTo(18.0f, 8.9f, 17.1f, 8.0f, 16.0f, 8.0f)
          close()
        }
      }.build().also { _fitscreen = it }
    }

  private var _folder: ImageVector? = null
  val Folder: ImageVector
    get() {
      _folder?.let { return it }
      return ImageVector.Builder(name = "Folder", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(10.59f, 4.59f)
          curveTo(10.21f, 4.21f, 9.7f, 4.0f, 9.17f, 4.0f)
          horizontalLineTo(4.0f)
          curveToRelative(-1.1f, 0.0f, -1.99f, 0.9f, -1.99f, 2.0f)
          lineTo(2.0f, 18.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(16.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineTo(8.0f)
          curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
          horizontalLineToRelative(-8.0f)
          lineToRelative(-1.41f, -1.41f)
          close()
        }
      }.build().also { _folder = it }
    }

  private var _folderopen: ImageVector? = null
  val FolderOpen: ImageVector
    get() {
      _folderopen?.let { return it }
      return ImageVector.Builder(name = "FolderOpen", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(20.0f, 6.0f)
          horizontalLineToRelative(-8.0f)
          lineToRelative(-1.41f, -1.41f)
          curveTo(10.21f, 4.21f, 9.7f, 4.0f, 9.17f, 4.0f)
          lineTo(4.0f, 4.0f)
          curveToRelative(-1.1f, 0.0f, -1.99f, 0.9f, -1.99f, 2.0f)
          lineTo(2.0f, 18.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(16.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          lineTo(22.0f, 8.0f)
          curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
          close()
          moveTo(19.0f, 18.0f)
          lineTo(5.0f, 18.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
          lineTo(4.0f, 9.0f)
          curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
          horizontalLineToRelative(14.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
          verticalLineToRelative(8.0f)
          curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
          close()
        }
      }.build().also { _folderopen = it }
    }

  private var _fullscreen: ImageVector? = null
  val Fullscreen: ImageVector
    get() {
      _fullscreen?.let { return it }
      return ImageVector.Builder(name = "Fullscreen", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(6.0f, 14.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(3.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(3.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          lineTo(7.0f, 17.0f)
          verticalLineToRelative(-2.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          close()
          moveTo(6.0f, 10.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          lineTo(7.0f, 7.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          lineTo(6.0f, 5.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(3.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          close()
          moveTo(17.0f, 17.0f)
          horizontalLineToRelative(-2.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(3.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(-3.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(2.0f)
          close()
          moveTo(14.0f, 6.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(2.0f)
          verticalLineToRelative(2.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
          lineTo(19.0f, 6.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineToRelative(-3.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          close()
        }
      }.build().also { _fullscreen = it }
    }

  private var _fullscreenexit: ImageVector? = null
  val FullscreenExit: ImageVector
    get() {
      _fullscreenexit?.let { return it }
      return ImageVector.Builder(name = "FullscreenExit", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(6.0f, 16.0f)
          horizontalLineToRelative(2.0f)
          verticalLineToRelative(2.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(-3.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          lineTo(6.0f, 14.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
          close()
          moveTo(8.0f, 8.0f)
          lineTo(6.0f, 8.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(3.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          lineTo(10.0f, 6.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(2.0f)
          close()
          moveTo(15.0f, 19.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(-2.0f)
          horizontalLineToRelative(2.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineToRelative(-3.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(3.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          close()
          moveTo(16.0f, 8.0f)
          lineTo(16.0f, 6.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(3.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(3.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineToRelative(-2.0f)
          close()
        }
      }.build().also { _fullscreenexit = it }
    }

  private var _gridview: ImageVector? = null
  val GridView: ImageVector
    get() {
      _gridview?.let { return it }
      return ImageVector.Builder(name = "GridView", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(5.0f, 11.0f)
          horizontalLineToRelative(4.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineTo(5.0f)
          curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
          horizontalLineTo(5.0f)
          curveTo(3.9f, 3.0f, 3.0f, 3.9f, 3.0f, 5.0f)
          verticalLineToRelative(4.0f)
          curveTo(3.0f, 10.1f, 3.9f, 11.0f, 5.0f, 11.0f)
          close()
        }
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(5.0f, 21.0f)
          horizontalLineToRelative(4.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineToRelative(-4.0f)
          curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
          horizontalLineTo(5.0f)
          curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
          verticalLineToRelative(4.0f)
          curveTo(3.0f, 20.1f, 3.9f, 21.0f, 5.0f, 21.0f)
          close()
        }
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(13.0f, 5.0f)
          verticalLineToRelative(4.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(4.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineTo(5.0f)
          curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
          horizontalLineToRelative(-4.0f)
          curveTo(13.9f, 3.0f, 13.0f, 3.9f, 13.0f, 5.0f)
          close()
        }
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(15.0f, 21.0f)
          horizontalLineToRelative(4.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineToRelative(-4.0f)
          curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
          horizontalLineToRelative(-4.0f)
          curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
          verticalLineToRelative(4.0f)
          curveTo(13.0f, 20.1f, 13.9f, 21.0f, 15.0f, 21.0f)
          close()
        }
      }.build().also { _gridview = it }
    }

  private var _height: ImageVector? = null
  val Height: ImageVector
    get() {
      _height?.let { return it }
      return ImageVector.Builder(name = "Height", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(13.0f, 6.99f)
          horizontalLineToRelative(1.79f)
          curveToRelative(0.45f, 0.0f, 0.67f, -0.54f, 0.35f, -0.85f)
          lineToRelative(-2.79f, -2.78f)
          curveToRelative(-0.2f, -0.19f, -0.51f, -0.19f, -0.71f, 0.0f)
          lineTo(8.86f, 6.14f)
          curveTo(8.54f, 6.45f, 8.76f, 6.99f, 9.21f, 6.99f)
          horizontalLineTo(11.0f)
          verticalLineToRelative(10.02f)
          horizontalLineTo(9.21f)
          curveToRelative(-0.45f, 0.0f, -0.67f, 0.54f, -0.35f, 0.85f)
          lineToRelative(2.79f, 2.78f)
          curveToRelative(0.2f, 0.19f, 0.51f, 0.19f, 0.71f, 0.0f)
          lineToRelative(2.79f, -2.78f)
          curveToRelative(0.32f, -0.31f, 0.09f, -0.85f, -0.35f, -0.85f)
          horizontalLineTo(13.0f)
          verticalLineTo(6.99f)
          close()
        }
      }.build().also { _height = it }
    }

  private var _history: ImageVector? = null
  val History: ImageVector
    get() {
      _history?.let { return it }
      return ImageVector.Builder(name = "History", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(13.26f, 3.0f)
          curveTo(8.17f, 2.86f, 4.0f, 6.95f, 4.0f, 12.0f)
          lineTo(2.21f, 12.0f)
          curveToRelative(-0.45f, 0.0f, -0.67f, 0.54f, -0.35f, 0.85f)
          lineToRelative(2.79f, 2.8f)
          curveToRelative(0.2f, 0.2f, 0.51f, 0.2f, 0.71f, 0.0f)
          lineToRelative(2.79f, -2.8f)
          curveToRelative(0.31f, -0.31f, 0.09f, -0.85f, -0.36f, -0.85f)
          lineTo(6.0f, 12.0f)
          curveToRelative(0.0f, -3.9f, 3.18f, -7.05f, 7.1f, -7.0f)
          curveToRelative(3.72f, 0.05f, 6.85f, 3.18f, 6.9f, 6.9f)
          curveToRelative(0.05f, 3.91f, -3.1f, 7.1f, -7.0f, 7.1f)
          curveToRelative(-1.61f, 0.0f, -3.1f, -0.55f, -4.28f, -1.48f)
          curveToRelative(-0.4f, -0.31f, -0.96f, -0.28f, -1.32f, 0.08f)
          curveToRelative(-0.42f, 0.42f, -0.39f, 1.13f, 0.08f, 1.49f)
          curveTo(9.0f, 20.29f, 10.91f, 21.0f, 13.0f, 21.0f)
          curveToRelative(5.05f, 0.0f, 9.14f, -4.17f, 9.0f, -9.26f)
          curveToRelative(-0.13f, -4.69f, -4.05f, -8.61f, -8.74f, -8.74f)
          close()
          moveTo(12.75f, 8.0f)
          curveToRelative(-0.41f, 0.0f, -0.75f, 0.34f, -0.75f, 0.75f)
          verticalLineToRelative(3.68f)
          curveToRelative(0.0f, 0.35f, 0.19f, 0.68f, 0.49f, 0.86f)
          lineToRelative(3.12f, 1.85f)
          curveToRelative(0.36f, 0.21f, 0.82f, 0.09f, 1.03f, -0.26f)
          curveToRelative(0.21f, -0.36f, 0.09f, -0.82f, -0.26f, -1.03f)
          lineToRelative(-2.88f, -1.71f)
          verticalLineToRelative(-3.4f)
          curveToRelative(0.0f, -0.4f, -0.34f, -0.74f, -0.75f, -0.74f)
          close()
        }
      }.build().also { _history = it }
    }

  private var _key: ImageVector? = null
  val Key: ImageVector
    get() {
      _key?.let { return it }
      return ImageVector.Builder(name = "Key", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(20.59f, 10.0f)
          horizontalLineToRelative(-7.94f)
          curveTo(11.7f, 7.31f, 8.89f, 5.5f, 5.77f, 6.12f)
          curveToRelative(-2.29f, 0.46f, -4.15f, 2.3f, -4.63f, 4.58f)
          curveTo(0.32f, 14.58f, 3.26f, 18.0f, 7.0f, 18.0f)
          curveToRelative(2.61f, 0.0f, 4.83f, -1.67f, 5.65f, -4.0f)
          horizontalLineTo(13.0f)
          lineToRelative(1.29f, 1.29f)
          curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
          lineTo(17.0f, 14.0f)
          lineToRelative(1.29f, 1.29f)
          curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.42f, 0.0f)
          lineToRelative(2.59f, -2.61f)
          curveToRelative(0.39f, -0.39f, 0.39f, -1.03f, -0.01f, -1.42f)
          lineToRelative(-0.99f, -0.97f)
          curveTo(21.1f, 10.1f, 20.85f, 10.0f, 20.59f, 10.0f)
          close()
          moveTo(7.0f, 15.0f)
          curveToRelative(-1.65f, 0.0f, -3.0f, -1.35f, -3.0f, -3.0f)
          curveToRelative(0.0f, -1.65f, 1.35f, -3.0f, 3.0f, -3.0f)
          reflectiveCurveToRelative(3.0f, 1.35f, 3.0f, 3.0f)
          curveTo(10.0f, 13.65f, 8.65f, 15.0f, 7.0f, 15.0f)
          close()
        }
      }.build().also { _key = it }
    }

  private var _lockopen: ImageVector? = null
  val LockOpen: ImageVector
    get() {
      _lockopen?.let { return it }
      return ImageVector.Builder(name = "LockOpen", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(12.0f, 13.0f)
          curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
          reflectiveCurveToRelative(0.9f, 2.0f, 2.0f, 2.0f)
          reflectiveCurveToRelative(2.0f, -0.9f, 2.0f, -2.0f)
          reflectiveCurveToRelative(-0.9f, -2.0f, -2.0f, -2.0f)
          close()
          moveTo(18.0f, 8.0f)
          horizontalLineToRelative(-1.0f)
          lineTo(17.0f, 6.0f)
          curveToRelative(0.0f, -2.76f, -2.24f, -5.0f, -5.0f, -5.0f)
          curveToRelative(-2.28f, 0.0f, -4.27f, 1.54f, -4.84f, 3.75f)
          curveToRelative(-0.14f, 0.54f, 0.18f, 1.08f, 0.72f, 1.22f)
          curveToRelative(0.53f, 0.14f, 1.08f, -0.18f, 1.22f, -0.72f)
          curveTo(9.44f, 3.93f, 10.63f, 3.0f, 12.0f, 3.0f)
          curveToRelative(1.65f, 0.0f, 3.0f, 1.35f, 3.0f, 3.0f)
          verticalLineToRelative(2.0f)
          lineTo(6.0f, 8.0f)
          curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
          verticalLineToRelative(10.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(12.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          lineTo(20.0f, 10.0f)
          curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
          close()
          moveTo(18.0f, 19.0f)
          curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
          lineTo(7.0f, 20.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
          verticalLineToRelative(-8.0f)
          curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
          horizontalLineToRelative(10.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
          verticalLineToRelative(8.0f)
          close()
        }
      }.build().also { _lockopen = it }
    }

  private var _travelexplore: ImageVector? = null
  val TravelExplore: ImageVector
    get() {
      _travelexplore?.let { return it }
      return ImageVector.Builder(name = "TravelExplore", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(19.3f, 16.9f)
          curveToRelative(0.58f, -1.01f, 0.95f, -2.23f, 0.51f, -3.65f)
          curveToRelative(-0.53f, -1.72f, -2.04f, -3.05f, -3.84f, -3.22f)
          curveToRelative(-2.87f, -0.28f, -5.23f, 2.07f, -4.95f, 4.95f)
          curveToRelative(0.18f, 1.79f, 1.5f, 3.31f, 3.22f, 3.84f)
          curveToRelative(1.43f, 0.44f, 2.64f, 0.07f, 3.65f, -0.51f)
          lineToRelative(2.5f, 2.5f)
          curveToRelative(0.39f, 0.39f, 1.01f, 0.39f, 1.4f, 0.0f)
          lineToRelative(0.0f, 0.0f)
          curveToRelative(0.39f, -0.39f, 0.39f, -1.01f, 0.0f, -1.4f)
          lineTo(19.3f, 16.9f)
          close()
          moveTo(15.5f, 17.0f)
          curveToRelative(-1.4f, 0.0f, -2.5f, -1.1f, -2.5f, -2.5f)
          reflectiveCurveToRelative(1.1f, -2.5f, 2.5f, -2.5f)
          reflectiveCurveToRelative(2.5f, 1.1f, 2.5f, 2.5f)
          reflectiveCurveTo(16.9f, 17.0f, 15.5f, 17.0f)
          close()
          moveTo(12.0f, 20.0f)
          verticalLineToRelative(2.0f)
          curveTo(6.48f, 22.0f, 2.0f, 17.52f, 2.0f, 12.0f)
          curveTo(2.0f, 6.48f, 6.48f, 2.0f, 12.0f, 2.0f)
          curveToRelative(4.84f, 0.0f, 8.87f, 3.44f, 9.8f, 8.0f)
          horizontalLineToRelative(-2.07f)
          curveToRelative(-0.64f, -2.46f, -2.4f, -4.47f, -4.73f, -5.41f)
          verticalLineTo(5.0f)
          curveToRelative(0.0f, 1.1f, -0.9f, 2.0f, -2.0f, 2.0f)
          horizontalLineToRelative(-2.0f)
          verticalLineToRelative(2.0f)
          curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
          horizontalLineTo(8.0f)
          verticalLineToRelative(2.0f)
          horizontalLineToRelative(2.0f)
          verticalLineToRelative(3.0f)
          horizontalLineTo(9.0f)
          lineToRelative(-4.79f, -4.79f)
          curveTo(4.08f, 10.79f, 4.0f, 11.38f, 4.0f, 12.0f)
          curveTo(4.0f, 16.41f, 7.59f, 20.0f, 12.0f, 20.0f)
          close()
        }
      }.build().also { _travelexplore = it }
    }

  private var _tune: ImageVector? = null
  val Tune: ImageVector
    get() {
      _tune?.let { return it }
      return ImageVector.Builder(name = "Tune", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(3.0f, 18.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(5.0f)
          verticalLineToRelative(-2.0f)
          lineTo(4.0f, 17.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          close()
          moveTo(3.0f, 6.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(9.0f)
          lineTo(13.0f, 5.0f)
          lineTo(4.0f, 5.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          close()
          moveTo(13.0f, 20.0f)
          verticalLineToRelative(-1.0f)
          horizontalLineToRelative(7.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineToRelative(-7.0f)
          verticalLineToRelative(-1.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(4.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
          close()
          moveTo(7.0f, 10.0f)
          verticalLineToRelative(1.0f)
          lineTo(4.0f, 11.0f)
          curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
          reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
          horizontalLineToRelative(3.0f)
          verticalLineToRelative(1.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(-4.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
          close()
          moveTo(21.0f, 12.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineToRelative(-9.0f)
          verticalLineToRelative(2.0f)
          horizontalLineToRelative(9.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          close()
          moveTo(16.0f, 9.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          lineTo(17.0f, 7.0f)
          horizontalLineToRelative(3.0f)
          curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
          reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
          horizontalLineToRelative(-3.0f)
          lineTo(17.0f, 4.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
          verticalLineToRelative(4.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          close()
        }
      }.build().also { _tune = it }
    }

  private var _viewagenda: ImageVector? = null
  val ViewAgenda: ImageVector
    get() {
      _viewagenda?.let { return it }
      return ImageVector.Builder(name = "ViewAgenda", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(19.0f, 13.0f)
          horizontalLineTo(5.0f)
          curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
          verticalLineToRelative(4.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(14.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineToRelative(-4.0f)
          curveTo(21.0f, 13.9f, 20.1f, 13.0f, 19.0f, 13.0f)
          close()
        }
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(19.0f, 3.0f)
          horizontalLineTo(5.0f)
          curveTo(3.9f, 3.0f, 3.0f, 3.9f, 3.0f, 5.0f)
          verticalLineToRelative(4.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(14.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineTo(5.0f)
          curveTo(21.0f, 3.9f, 20.1f, 3.0f, 19.0f, 3.0f)
          close()
        }
      }.build().also { _viewagenda = it }
    }

  private var _visibility: ImageVector? = null
  val Visibility: ImageVector
    get() {
      _visibility?.let { return it }
      return ImageVector.Builder(name = "Visibility", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(12.0f, 4.0f)
          curveTo(7.0f, 4.0f, 2.73f, 7.11f, 1.0f, 11.5f)
          curveTo(2.73f, 15.89f, 7.0f, 19.0f, 12.0f, 19.0f)
          reflectiveCurveToRelative(9.27f, -3.11f, 11.0f, -7.5f)
          curveTo(21.27f, 7.11f, 17.0f, 4.0f, 12.0f, 4.0f)
          close()
          moveTo(12.0f, 16.5f)
          curveToRelative(-2.76f, 0.0f, -5.0f, -2.24f, -5.0f, -5.0f)
          reflectiveCurveToRelative(2.24f, -5.0f, 5.0f, -5.0f)
          reflectiveCurveToRelative(5.0f, 2.24f, 5.0f, 5.0f)
          reflectiveCurveToRelative(-2.24f, 5.0f, -5.0f, 5.0f)
          close()
          moveTo(12.0f, 8.5f)
          curveToRelative(-1.66f, 0.0f, -3.0f, 1.34f, -3.0f, 3.0f)
          reflectiveCurveToRelative(1.34f, 3.0f, 3.0f, 3.0f)
          reflectiveCurveToRelative(3.0f, -1.34f, 3.0f, -3.0f)
          reflectiveCurveToRelative(-1.34f, -3.0f, -3.0f, -3.0f)
          close()
        }
      }.build().also { _visibility = it }
    }

  private var _visibilityoff: ImageVector? = null
  val VisibilityOff: ImageVector
    get() {
      _visibilityoff?.let { return it }
      return ImageVector.Builder(name = "VisibilityOff", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(12.0f, 6.5f)
          curveToRelative(2.76f, 0.0f, 5.0f, 2.24f, 5.0f, 5.0f)
          curveToRelative(0.0f, 0.51f, -0.1f, 1.0f, -0.24f, 1.46f)
          lineToRelative(3.06f, 3.06f)
          curveToRelative(1.39f, -1.23f, 2.49f, -2.77f, 3.18f, -4.53f)
          curveTo(21.27f, 7.11f, 17.0f, 4.0f, 12.0f, 4.0f)
          curveToRelative(-1.27f, 0.0f, -2.49f, 0.2f, -3.64f, 0.57f)
          lineToRelative(2.17f, 2.17f)
          curveToRelative(0.47f, -0.14f, 0.96f, -0.24f, 1.47f, -0.24f)
          close()
          moveTo(2.71f, 3.16f)
          curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
          lineToRelative(1.97f, 1.97f)
          curveTo(3.06f, 7.83f, 1.77f, 9.53f, 1.0f, 11.5f)
          curveTo(2.73f, 15.89f, 7.0f, 19.0f, 12.0f, 19.0f)
          curveToRelative(1.52f, 0.0f, 2.97f, -0.3f, 4.31f, -0.82f)
          lineToRelative(2.72f, 2.72f)
          curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
          curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
          lineTo(4.13f, 3.16f)
          curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0.0f)
          close()
          moveTo(12.0f, 16.5f)
          curveToRelative(-2.76f, 0.0f, -5.0f, -2.24f, -5.0f, -5.0f)
          curveToRelative(0.0f, -0.77f, 0.18f, -1.5f, 0.49f, -2.14f)
          lineToRelative(1.57f, 1.57f)
          curveToRelative(-0.03f, 0.18f, -0.06f, 0.37f, -0.06f, 0.57f)
          curveToRelative(0.0f, 1.66f, 1.34f, 3.0f, 3.0f, 3.0f)
          curveToRelative(0.2f, 0.0f, 0.38f, -0.03f, 0.57f, -0.07f)
          lineTo(14.14f, 16.0f)
          curveToRelative(-0.65f, 0.32f, -1.37f, 0.5f, -2.14f, 0.5f)
          close()
          moveTo(14.97f, 11.17f)
          curveToRelative(-0.15f, -1.4f, -1.25f, -2.49f, -2.64f, -2.64f)
          lineToRelative(2.64f, 2.64f)
          close()
        }
      }.build().also { _visibilityoff = it }
    }

  private var _warningamber: ImageVector? = null
  val WarningAmber: ImageVector
    get() {
      _warningamber?.let { return it }
      return ImageVector.Builder(name = "WarningAmber", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(12.0f, 5.99f)
          lineTo(19.53f, 19.0f)
          lineTo(4.47f, 19.0f)
          lineTo(12.0f, 5.99f)
          moveTo(2.74f, 18.0f)
          curveToRelative(-0.77f, 1.33f, 0.19f, 3.0f, 1.73f, 3.0f)
          horizontalLineToRelative(15.06f)
          curveToRelative(1.54f, 0.0f, 2.5f, -1.67f, 1.73f, -3.0f)
          lineTo(13.73f, 4.99f)
          curveToRelative(-0.77f, -1.33f, -2.69f, -1.33f, -3.46f, 0.0f)
          lineTo(2.74f, 18.0f)
          close()
          moveTo(11.0f, 11.0f)
          verticalLineToRelative(2.0f)
          curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
          reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
          verticalLineToRelative(-2.0f)
          curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
          reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
          close()
          moveTo(11.0f, 16.0f)
          horizontalLineToRelative(2.0f)
          verticalLineToRelative(2.0f)
          horizontalLineToRelative(-2.0f)
          close()
        }
      }.build().also { _warningamber = it }
    }

  private var _widthfull: ImageVector? = null
  val WidthFull: ImageVector
    get() {
      _widthfull?.let { return it }
      return ImageVector.Builder(name = "WidthFull", defaultWidth = 24.0.dp, defaultHeight = 24.0.dp, viewportWidth = 24.0f, viewportHeight = 24.0f).apply {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
          moveTo(20.0f, 4.0f)
          horizontalLineTo(4.0f)
          curveTo(2.9f, 4.0f, 2.0f, 4.9f, 2.0f, 6.0f)
          verticalLineToRelative(12.0f)
          curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
          horizontalLineToRelative(16.0f)
          curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
          verticalLineTo(6.0f)
          curveTo(22.0f, 4.9f, 21.1f, 4.0f, 20.0f, 4.0f)
          close()
          moveTo(4.0f, 6.0f)
          horizontalLineToRelative(1.0f)
          verticalLineToRelative(12.0f)
          horizontalLineTo(4.0f)
          verticalLineTo(6.0f)
          close()
          moveTo(20.0f, 18.0f)
          horizontalLineToRelative(-1.0f)
          verticalLineTo(6.0f)
          horizontalLineToRelative(1.0f)
          verticalLineTo(18.0f)
          close()
        }
      }.build().also { _widthfull = it }
    }

}
