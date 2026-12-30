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

data class AppSettings(
  val isGridView: Boolean = true,
  val sortOption: SortOption = SortOption.RECENT,
  val isRtl: Boolean = false,
  val tapEdgesToTurn: Boolean = true,
  val keepScreenOn: Boolean = true,
  val usePureBlackReaderBg: Boolean = true,
)

sealed interface ZipError {
  data object CorruptedZip : ZipError
  data object NoWebpImages : ZipError
  data object InsufficientSpace : ZipError
  data object FileNotAccessible : ZipError
  data object WrongPassword : ZipError
  data class Unexpected(val detail: String) : ZipError
}
