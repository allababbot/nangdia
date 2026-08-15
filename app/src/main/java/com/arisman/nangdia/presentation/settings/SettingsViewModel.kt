package com.arisman.nangdia.presentation.settings

import android.content.Intent
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.arisman.nangdia.ui.theme.ThemeSettings
import com.arisman.nangdia.util.CrashLogExporter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class SettingsState(
    val isDarkModeEnabled: Boolean = false,
    val isCompactLayoutEnabled: Boolean = false,
    val hasCrashLogs: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val themeSettings: ThemeSettings,
    private val crashLogExporter: CrashLogExporter
) : ViewModel() {

    private val _state = mutableStateOf(
        SettingsState(
            isDarkModeEnabled = themeSettings.isDarkMode,
            isCompactLayoutEnabled = themeSettings.isCompactLayout,
            hasCrashLogs = crashLogExporter.hasCrashLogs()
        )
    )
    val state: State<SettingsState> = _state

    fun toggleDarkMode(enabled: Boolean) {
        themeSettings.updateDarkMode(enabled)
        _state.value = _state.value.copy(isDarkModeEnabled = enabled)
    }

    fun toggleCompactLayout(enabled: Boolean) {
        themeSettings.updateCompactLayout(enabled)
        _state.value = _state.value.copy(isCompactLayoutEnabled = enabled)
    }

    /** Share intent for the on-disk crash logs, or null when there are none. */
    fun buildShareIntent(): Intent? = crashLogExporter.buildShareIntent()
}
