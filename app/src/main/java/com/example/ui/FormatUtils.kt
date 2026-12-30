package com.example.ui

import android.content.Context
import com.example.R
import com.example.data.model.ImageFitMode
import com.example.data.model.PasswordStorageMode
import com.example.data.model.ReadingMode
import com.example.data.model.ZipError
import java.text.DateFormat
import java.util.Date
import java.util.Locale

enum class AppTab {
  BOOKS,
  FOLDERS,
  FAVORITES,
}

object FormatUtils {
  fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "—"
    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0
    return when {
      bytes >= gb -> String.format(Locale.getDefault(), "%.2f GB", bytes / gb)
      bytes >= mb -> String.format(Locale.getDefault(), "%.1f MB", bytes / mb)
      bytes >= kb -> String.format(Locale.getDefault(), "%.0f KB", bytes / kb)
      else -> "$bytes B"
    }
  }

  fun formatDate(timestamp: Long): String {
    if (timestamp <= 0L) return "—"
    return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.getDefault())
      .format(Date(timestamp))
  }

  fun formatBooksCount(context: Context, count: Int): String =
    when (count) {
      0 -> context.getString(R.string.books_count_zero)
      1 -> context.getString(R.string.books_count_one)
      else -> context.getString(R.string.books_count_many, count)
    }

  fun formatFoldersCount(context: Context, count: Int): String =
    when (count) {
      0 -> context.getString(R.string.folders_count_zero)
      1 -> context.getString(R.string.folders_count_one)
      else -> context.getString(R.string.folders_count_many, count)
    }

  fun formatFavoritesCount(context: Context, count: Int): String =
    when (count) {
      0 -> context.getString(R.string.favorites_count_zero)
      1 -> context.getString(R.string.favorites_count_one)
      else -> context.getString(R.string.favorites_count_many, count)
    }

  fun readingModeLabel(context: Context, mode: ReadingMode): String =
    when (mode) {
      ReadingMode.HORIZONTAL_SINGLE -> context.getString(R.string.reading_mode_horizontal)
      ReadingMode.VERTICAL_CONTINUOUS -> context.getString(R.string.reading_mode_vertical)
      ReadingMode.DOUBLE_PAGE -> context.getString(R.string.reading_mode_double)
    }

  fun imageFitModeLabel(context: Context, mode: ImageFitMode): String =
    when (mode) {
      ImageFitMode.FIT_SCREEN -> context.getString(R.string.fit_mode_screen)
      ImageFitMode.FIT_WIDTH -> context.getString(R.string.fit_mode_width)
      ImageFitMode.FIT_HEIGHT -> context.getString(R.string.fit_mode_height)
    }

  fun passwordModeLabel(context: Context, mode: PasswordStorageMode): String =
    when (mode) {
      PasswordStorageMode.PROTECTED -> context.getString(R.string.pwd_mode_protected)
      PasswordStorageMode.PUBLIC_FILE -> context.getString(R.string.pwd_mode_public)
    }

  fun errorToMessage(context: Context, error: ZipError): String =
    when (error) {
      ZipError.CorruptedZip -> context.getString(R.string.error_zip_corrupted)
      ZipError.NoSupportedImages -> context.getString(R.string.error_no_images)
      is ZipError.UnsupportedFormat ->
        context.getString(R.string.error_unsupported_format, error.format)
      ZipError.InsufficientSpace -> context.getString(R.string.error_no_space)
      ZipError.FileNotAccessible -> context.getString(R.string.error_file_access)
      ZipError.WrongPassword -> context.getString(R.string.password_wrong)
      is ZipError.Unexpected -> context.getString(R.string.error_generic, error.detail)
    }
}
