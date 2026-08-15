package com.arisman.nangdia.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for the user's theme preference.
 *
 * Backed by SharedPreferences and exposed as Compose state so the whole app
 * (via [PilemTheme]) and the Settings screen observe the same value and react
 * to changes immediately.
 */
@Singleton
class ThemeSettings @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isDarkMode by mutableStateOf(prefs.getBoolean(KEY_DARK_MODE, false))
        private set

    var isCompactLayout by mutableStateOf(prefs.getBoolean(KEY_COMPACT_LAYOUT, false))
        private set

    fun updateDarkMode(enabled: Boolean) {
        isDarkMode = enabled
        prefs.edit { putBoolean(KEY_DARK_MODE, enabled) }
    }

    fun updateCompactLayout(enabled: Boolean) {
        isCompactLayout = enabled
        prefs.edit { putBoolean(KEY_COMPACT_LAYOUT, enabled) }
    }

    companion object {
        const val PREFS_NAME = "nangdia_preferences"
        private const val KEY_DARK_MODE = "dark_mode_enabled"
        private const val KEY_COMPACT_LAYOUT = "compact_layout_enabled"
    }
}
