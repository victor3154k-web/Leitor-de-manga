package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.SortOption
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
}
