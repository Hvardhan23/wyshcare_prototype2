package com.wyshcare.mobile.core.domain.repository

import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.ThemeMode
import com.wyshcare.mobile.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val userPreferences: Flow<UserPreferences>

    suspend fun setDisplayName(name: String)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setTemperatureUnit(unit: TemperatureUnit)
}
