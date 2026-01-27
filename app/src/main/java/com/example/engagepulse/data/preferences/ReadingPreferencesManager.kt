package com.example.engagepulse.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ReadingTheme {
    Standard,
    Sepia,
    HighContrast,
}

enum class ReadingFont {
    Sans,
    Serif,
}

data class ReadingPreferences(
    val textScale: Float,
    val theme: ReadingTheme,
    val lineHeightScale: Float,
    val font: ReadingFont,
    val immersiveMode: Boolean,
    val contentPaddingScale: Float,
)

class ReadingPreferencesManager(
    private val dataStore: DataStore<Preferences>,
) {
    private val textScaleKey = floatPreferencesKey("reading_text_scale")
    private val themeKey = stringPreferencesKey("reading_theme")
    private val lineHeightKey = floatPreferencesKey("reading_line_height_scale")
    private val fontKey = stringPreferencesKey("reading_font")
    private val immersiveKey = booleanPreferencesKey("reading_immersive")
    private val contentPaddingKey = floatPreferencesKey("reading_content_padding")

    val preferences: Flow<ReadingPreferences> =
        dataStore.data.map { prefs ->
            val scale = prefs[textScaleKey] ?: 1.0f
            val theme =
                when (prefs[themeKey]) {
                    ReadingTheme.Sepia.name -> ReadingTheme.Sepia
                    ReadingTheme.HighContrast.name -> ReadingTheme.HighContrast
                    else -> ReadingTheme.Standard
                }
            val lineHeightScale = prefs[lineHeightKey] ?: 1.0f
            val font =
                when (prefs[fontKey]) {
                    ReadingFont.Serif.name -> ReadingFont.Serif
                    else -> ReadingFont.Sans
                }
            val immersiveMode = prefs[immersiveKey] ?: false
            val contentPaddingScale = prefs[contentPaddingKey] ?: 1.0f
            ReadingPreferences(scale, theme, lineHeightScale, font, immersiveMode, contentPaddingScale)
        }

    suspend fun setTextScale(scale: Float) {
        dataStore.edit { prefs ->
            prefs[textScaleKey] = scale
        }
    }

    suspend fun setTheme(theme: ReadingTheme) {
        dataStore.edit { prefs ->
            prefs[themeKey] = theme.name
        }
    }

    suspend fun setLineHeight(scale: Float) {
        dataStore.edit { prefs ->
            prefs[lineHeightKey] = scale
        }
    }

    suspend fun setFont(font: ReadingFont) {
        dataStore.edit { prefs ->
            prefs[fontKey] = font.name
        }
    }

    suspend fun setImmersiveMode(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[immersiveKey] = enabled
        }
    }

    suspend fun setContentPadding(scale: Float) {
        dataStore.edit { prefs ->
            prefs[contentPaddingKey] = scale
        }
    }
}
