package com.example.ui

import android.content.Context
import com.example.R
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

  fun errorToMessage(context: Context, error: ZipError): String =
    when (error) {
      ZipError.CorruptedZip -> context.getString(R.string.error_zip_corrupted)
      ZipError.NoWebpImages -> context.getString(R.string.error_no_webp)
      ZipError.InsufficientSpace -> context.getString(R.string.error_no_space)
      ZipError.FileNotAccessible -> context.getString(R.string.error_file_access)
      ZipError.WrongPassword -> context.getString(R.string.password_wrong)
      is ZipError.Unexpected -> context.getString(R.string.error_generic, error.detail)
    }
}
