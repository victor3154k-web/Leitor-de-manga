package com.example.data.model

enum class SortOption(val key: String) {
  RECENT("recent"),
  NAME_ASC("name_asc"),
  NAME_DESC("name_desc"),
  ADDED("added"),
  PAGES("pages"),
  PROGRESS("progress");

  companion object {
    fun fromKey(key: String?): SortOption = entries.firstOrNull { it.key == key } ?: RECENT
  }
}

enum class ReadingMode(val key: String) {
  HORIZONTAL_SINGLE("horizontal_single"),
  VERTICAL_CONTINUOUS("vertical_continuous"),
  DOUBLE_PAGE("double_page");

  companion object {
    fun fromKey(key: String?): ReadingMode =
      entries.firstOrNull { it.key == key } ?: HORIZONTAL_SINGLE
  }
}

enum class ImageFitMode(val key: String) {
  FIT_SCREEN("fit_screen"),
  FIT_WIDTH("fit_width"),
  FIT_HEIGHT("fit_height");

  companion object {
    fun fromKey(key: String?): ImageFitMode =
      entries.firstOrNull { it.key == key } ?: FIT_SCREEN
  }
}

enum class PasswordStorageMode(val key: String) {
  PROTECTED("protected"),
  PUBLIC_FILE("public_file");

  companion object {
    fun fromKey(key: String?): PasswordStorageMode =
      entries.firstOrNull { it.key == key } ?: PROTECTED
  }
}

data class AppSettings(
  val isGridView: Boolean = true,
  val sortOption: SortOption = SortOption.RECENT,
  val isRtl: Boolean = false,
  val tapEdgesToTurn: Boolean = true,
  val keepScreenOn: Boolean = true,
  val usePureBlackReaderBg: Boolean = true,
  val readingMode: ReadingMode = ReadingMode.HORIZONTAL_SINGLE,
  val imageFitMode: ImageFitMode = ImageFitMode.FIT_SCREEN,
  val passwordStorageMode: PasswordStorageMode = PasswordStorageMode.PROTECTED,
  val publicPasswordTreeUri: String? = null,
  val publicPasswordFileName: String = "senhas.txt",
  val legacyMigrationDismissed: Boolean = false,
)

sealed interface ZipError {
  data object CorruptedZip : ZipError
  data object NoSupportedImages : ZipError
  data object InsufficientSpace : ZipError
  data object FileNotAccessible : ZipError
  data object WrongPassword : ZipError
  data class UnsupportedFormat(val format: String) : ZipError
  data class Unexpected(val detail: String) : ZipError
}
