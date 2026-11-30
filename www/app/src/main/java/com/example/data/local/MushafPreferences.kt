package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.MushafFrameStyle
import com.example.ui.theme.PaperThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mushafDataStore: DataStore<Preferences> by preferencesDataStore(name = "mushaf_settings")

data class MushafSettings(
    val lastPage: Int = 1,
    val paperTheme: PaperThemeMode = PaperThemeMode.CREAM,
    val frameStyle: MushafFrameStyle = MushafFrameStyle.MADINAH_ORNATE,
    val tajweedEnabled: Boolean = false,
    val pageFlipSoundEnabled: Boolean = true,
    val fontSizeScale: Float = 1.0f,
    val selectedReciterId: String = "maher_muaiqly"
)

class MushafPreferences(private val context: Context) {

    private object Keys {
        val LAST_PAGE = intPreferencesKey("last_page")
        val PAPER_THEME = stringPreferencesKey("paper_theme")
        val FRAME_STYLE = stringPreferencesKey("frame_style")
        val TAJWEED_ENABLED = booleanPreferencesKey("tajweed_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val FONT_SIZE_SCALE = floatPreferencesKey("font_size_scale")
        val SELECTED_RECITER_ID = stringPreferencesKey("selected_reciter_id")
    }

    val settingsFlow: Flow<MushafSettings> = context.mushafDataStore.data.map { prefs ->
        MushafSettings(
            lastPage = (prefs[Keys.LAST_PAGE] ?: 1).coerceIn(1, 604),
            paperTheme = prefs[Keys.PAPER_THEME]?.let { name ->
                PaperThemeMode.entries.firstOrNull { it.name == name }
            } ?: PaperThemeMode.CREAM,
            frameStyle = prefs[Keys.FRAME_STYLE]?.let { name ->
                MushafFrameStyle.entries.firstOrNull { it.name == name }
            } ?: MushafFrameStyle.MADINAH_ORNATE,
            tajweedEnabled = prefs[Keys.TAJWEED_ENABLED] ?: false,
            pageFlipSoundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            fontSizeScale = (prefs[Keys.FONT_SIZE_SCALE] ?: 1.0f).coerceIn(0.8f, 1.45f),
            selectedReciterId = prefs[Keys.SELECTED_RECITER_ID] ?: "maher_muaiqly"
        )
    }

    suspend fun setSelectedReciterId(reciterId: String) {
        context.mushafDataStore.edit { it[Keys.SELECTED_RECITER_ID] = reciterId }
    }

    suspend fun saveLastPage(page: Int) {
        context.mushafDataStore.edit { it[Keys.LAST_PAGE] = page.coerceIn(1, 604) }
    }

    suspend fun setPaperTheme(mode: PaperThemeMode) {
        context.mushafDataStore.edit { it[Keys.PAPER_THEME] = mode.name }
    }

    suspend fun setFrameStyle(style: MushafFrameStyle) {
        context.mushafDataStore.edit { it[Keys.FRAME_STYLE] = style.name }
    }

    suspend fun setTajweedEnabled(enabled: Boolean) {
        context.mushafDataStore.edit { it[Keys.TAJWEED_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.mushafDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setFontSizeScale(scale: Float) {
        context.mushafDataStore.edit { it[Keys.FONT_SIZE_SCALE] = scale.coerceIn(0.8f, 1.45f) }
    }
}
