package com.wyshcare.mobile.feature.profile

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.cash.turbine.test
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.domain.usecase.ObserveUserPreferencesUseCase
import com.wyshcare.mobile.core.domain.usecase.SetTemperatureUnitUseCase
import com.wyshcare.mobile.core.domain.usecase.SetThemeModeUseCase
import com.wyshcare.mobile.core.domain.usecase.UpdateDisplayNameUseCase
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.ThemeMode
import com.wyshcare.mobile.core.model.UserPreferences
import com.wyshcare.mobile.core.testing.FakeUserPreferencesRepository
import com.wyshcare.mobile.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-w400dp-h2000dp")
class ProfileTest {

    @get:Rule(order = 0)
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private val prefs = FakeUserPreferencesRepository()

    private fun viewModel() = ProfileViewModel(
        ObserveUserPreferencesUseCase(prefs),
        UpdateDisplayNameUseCase(prefs),
        SetThemeModeUseCase(prefs),
        SetTemperatureUnitUseCase(prefs),
    )

    @Test
    fun settingsChangesArePersisted() = runTest {
        val vm = viewModel()
        vm.selectTheme(ThemeMode.LIGHT)
        vm.selectTemperatureUnit(TemperatureUnit.FAHRENHEIT)
        assertEquals(ThemeMode.LIGHT, prefs.current.themeMode)
        assertEquals(TemperatureUnit.FAHRENHEIT, prefs.current.temperatureUnit)
    }

    @Test
    fun tooLongNameKeepsDialogOpenWithError() = runTest {
        val vm = viewModel()
        vm.startEditingName()
        vm.saveName("x".repeat(UserPreferences.MAX_DISPLAY_NAME_LENGTH + 1))
        assertEquals(NameEditState.Editing(tooLong = true), vm.nameEdit.value)

        vm.saveName("Asha")
        assertEquals(NameEditState.Closed, vm.nameEdit.value)
        assertEquals("Asha", prefs.current.displayName)
    }

    @Test
    fun loadFailureShowsError() = runTest {
        prefs.failWith(IllegalStateException("io"))
        viewModel().uiState.test {
            assertEquals(ProfileUiState.Error, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun screenShowsDisclaimerAndReportsThemeSelection() {
        var theme: ThemeMode? = null
        composeRule.setContent {
            WyshCareTheme {
                ProfileScreen(
                    uiState = ProfileUiState.Success(UserPreferences()),
                    nameEdit = NameEditState.Closed,
                    appVersion = "0.2.0",
                    onEditName = {},
                    onSaveName = {},
                    onCancelEditName = {},
                    onThemeSelected = { theme = it },
                    onTemperatureUnitSelected = {},
                    onRetry = {},
                )
            }
        }
        composeRule.onNodeWithText("Not a medical device").assertExists()
        composeRule.onNodeWithText("Add your name").assertExists()
        composeRule.onNodeWithText("Light").performClick()
        assertEquals(ThemeMode.LIGHT, theme)
    }
}
