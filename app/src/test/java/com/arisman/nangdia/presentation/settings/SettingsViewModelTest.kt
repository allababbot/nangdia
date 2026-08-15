package com.arisman.nangdia.presentation.settings

import com.arisman.nangdia.ui.theme.ThemeSettings
import com.arisman.nangdia.util.CrashLogExporter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SettingsViewModelTest {

    @Test
    fun `dark mode toggle updates state and persists across instances`() {
        val viewModel = createViewModel()
        assertFalse(viewModel.state.value.isDarkModeEnabled)

        viewModel.toggleDarkMode(true)

        assertTrue(viewModel.state.value.isDarkModeEnabled)
        // Persisted: a fresh ThemeSettings and ViewModel read the same preference
        assertTrue(createThemeSettings().isDarkMode)
        assertTrue(createViewModel().state.value.isDarkModeEnabled)
    }

    @Test
    fun `dark mode can be toggled back off`() {
        val viewModel = createViewModel()

        viewModel.toggleDarkMode(true)
        viewModel.toggleDarkMode(false)

        assertFalse(viewModel.state.value.isDarkModeEnabled)
        assertFalse(createThemeSettings().isDarkMode)
    }

    @Test
    fun `compact layout toggle updates state and persists across instances`() {
        val viewModel = createViewModel()
        assertFalse(viewModel.state.value.isCompactLayoutEnabled)

        viewModel.toggleCompactLayout(true)

        assertTrue(viewModel.state.value.isCompactLayoutEnabled)
        assertTrue(createThemeSettings().isCompactLayout)
        assertTrue(createViewModel().state.value.isCompactLayoutEnabled)
    }

    @Test
    fun `initial state reflects previously persisted preferences`() {
        createThemeSettings().updateDarkMode(true)
        createThemeSettings().updateCompactLayout(true)

        val viewModel = createViewModel()

        assertTrue(viewModel.state.value.isDarkModeEnabled)
        assertTrue(viewModel.state.value.isCompactLayoutEnabled)
    }

    @Test
    fun `dark mode and compact layout are independent`() {
        val viewModel = createViewModel()

        viewModel.toggleDarkMode(true)

        assertTrue(viewModel.state.value.isDarkModeEnabled)
        assertFalse(viewModel.state.value.isCompactLayoutEnabled)
    }

    @Test
    fun `no crash share intent is built when there are no crash logs`() {
        val viewModel = createViewModel()

        assertFalse(viewModel.state.value.hasCrashLogs)
        assertNull(viewModel.buildShareIntent())
    }

    private fun createViewModel(): SettingsViewModel {
        val context = RuntimeEnvironment.getApplication()
        return SettingsViewModel(ThemeSettings(context), CrashLogExporter(context))
    }

    private fun createThemeSettings(): ThemeSettings =
        ThemeSettings(RuntimeEnvironment.getApplication())
}
