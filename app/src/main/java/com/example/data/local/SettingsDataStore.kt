package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.ImageFitMode
import com.example.data.model.PasswordStorageMode
import com.example.data.model.SortOption
import com.example.data.model.ReadingMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "leitor_zip_settings")

class SettingsDataStore(private val context: Context) {
  private object Keys {
    val IS_GRID_VIEW = booleanPreferencesKey("is_grid_view")
    val SORT_OPTION = stringPreferencesKey("sort_option")
    val IS_RTL = booleanPreferencesKey("is_rtl")
    val TAP_EDGES = booleanPreferencesKey("tap_edges")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val PURE_BLACK_BG = booleanPreferencesKey("pure_black_bg")
    val READING_MODE = stringPreferencesKey("reading_mode")
    val IMAGE_FIT_MODE = stringPreferencesKey("image_fit_mode")
    val PASSWORD_MODE = stringPreferencesKey("password_storage_mode")
    val PUBLIC_PWD_TREE_URI = stringPreferencesKey("public_password_tree_uri")
    val PUBLIC_PWD_FILE_NAME = stringPreferencesKey("public_password_file_name")
    val LEGACY_MIGRATION_DISMISSED = booleanPreferencesKey("legacy_migration_dismissed")
  }

  val settingsFlow: Flow<AppSettings> =
    context.settingsDataStore.data.map { prefs ->
      AppSettings(
        isGridView = prefs[Keys.IS_GRID_VIEW] ?: true,
        sortOption = SortOption.fromKey(prefs[Keys.SORT_OPTION]),
        isRtl = prefs[Keys.IS_RTL] ?: false,
        tapEdgesToTurn = prefs[Keys.TAP_EDGES] ?: true,
        keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
        usePureBlackReaderBg = prefs[Keys.PURE_BLACK_BG] ?: true,
        readingMode = ReadingMode.fromKey(prefs[Keys.READING_MODE]),
        imageFitMode = ImageFitMode.fromKey(prefs[Keys.IMAGE_FIT_MODE]),
        passwordStorageMode = PasswordStorageMode.fromKey(prefs[Keys.PASSWORD_MODE]),
        publicPasswordTreeUri = prefs[Keys.PUBLIC_PWD_TREE_URI],
        publicPasswordFileName = prefs[Keys.PUBLIC_PWD_FILE_NAME]?.takeIf { it.isNotBlank() } ?: "senhas.txt",
        legacyMigrationDismissed = prefs[Keys.LEGACY_MIGRATION_DISMISSED] ?: false,
      )
    }

  suspend fun setGridView(isGrid: Boolean) {
    context.settingsDataStore.edit { it[Keys.IS_GRID_VIEW] = isGrid }
  }

  suspend fun setSortOption(option: SortOption) {
    context.settingsDataStore.edit { it[Keys.SORT_OPTION] = option.key }
  }

  suspend fun setRtl(isRtl: Boolean) {
    context.settingsDataStore.edit { it[Keys.IS_RTL] = isRtl }
  }

  suspend fun setTapEdges(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.TAP_EDGES] = enabled }
  }

  suspend fun setKeepScreenOn(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
  }

  suspend fun setPureBlackReaderBg(pureBlack: Boolean) {
    context.settingsDataStore.edit { it[Keys.PURE_BLACK_BG] = pureBlack }
  }

  suspend fun setReadingMode(mode: ReadingMode) {
    context.settingsDataStore.edit { it[Keys.READING_MODE] = mode.key }
  }

  suspend fun setImageFitMode(mode: ImageFitMode) {
    context.settingsDataStore.edit { it[Keys.IMAGE_FIT_MODE] = mode.key }
  }

  suspend fun setPasswordStorageMode(mode: PasswordStorageMode) {
    context.settingsDataStore.edit { it[Keys.PASSWORD_MODE] = mode.key }
  }

  suspend fun setPublicPasswordLocation(treeUri: String?, fileName: String) {
    val sanitized = sanitizeFileName(fileName)
    context.settingsDataStore.edit {
      if (treeUri != null) {
        it[Keys.PUBLIC_PWD_TREE_URI] = treeUri
      } else {
        it.remove(Keys.PUBLIC_PWD_TREE_URI)
      }
      it[Keys.PUBLIC_PWD_FILE_NAME] = sanitized
    }
  }

  suspend fun setLegacyMigrationDismissed(dismissed: Boolean) {
    context.settingsDataStore.edit { it[Keys.LEGACY_MIGRATION_DISMISSED] = dismissed }
  }

  companion object {
    const val DEFAULT_PUBLIC_PASSWORD_FILE_NAME = "senhas.txt"

    fun sanitizeFileName(raw: String): String {
      val trimmed = raw.trim().replace("..", "_")
      val cleaned =
        trimmed
          .replace(Regex("[\\\\/:*?\"<>|]"), "_")
          .replace(Regex("_+"), "_")
          .trim('_', '.', ' ')
      if (cleaned.isEmpty()) return DEFAULT_PUBLIC_PASSWORD_FILE_NAME
      return if (cleaned.endsWith(".txt", ignoreCase = true)) cleaned else "$cleaned.txt"
    }
  }
}
