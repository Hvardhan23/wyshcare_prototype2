package com.wyshcare.mobile.core.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.wyshcare.mobile.core.data.repository.DataStoreUserPreferencesRepository
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.ThemeMode
import com.wyshcare.mobile.core.model.UserPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreUserPreferencesRepositoryTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val testScope = TestScope(UnconfinedTestDispatcher())
    private val dataStore = PreferenceDataStoreFactory.create(scope = testScope.backgroundScope) {
        tmp.newFile("user_preferences_test.preferences_pb")
    }
    private val repository = DataStoreUserPreferencesRepository(dataStore)

    @Test
    fun `defaults are dark theme, celsius and empty name`() = testScope.runTest {
        assertEquals(UserPreferences(), repository.userPreferences.first())
    }

    @Test
    fun `changes are persisted`() = testScope.runTest {
        repository.setDisplayName("Asha")
        repository.setThemeMode(ThemeMode.LIGHT)
        repository.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)

        assertEquals(
            UserPreferences("Asha", ThemeMode.LIGHT, TemperatureUnit.FAHRENHEIT),
            repository.userPreferences.first(),
        )
    }

    @Test
    fun `unknown stored enum values fall back to defaults`() = testScope.runTest {
        dataStore.edit {
            it[stringPreferencesKey("theme_mode")] = "NEON"
            it[stringPreferencesKey("temperature_unit")] = "KELVIN"
        }
        val prefs = repository.userPreferences.first()
        assertEquals(ThemeMode.DARK, prefs.themeMode)
        assertEquals(TemperatureUnit.CELSIUS, prefs.temperatureUnit)
    }
}
