package com.wyshcare.mobile.core.domain.usecase

import com.wyshcare.mobile.core.domain.repository.UserPreferencesRepository
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.ThemeMode
import com.wyshcare.mobile.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveUserPreferencesUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
) {
    operator fun invoke(): Flow<UserPreferences> = repository.userPreferences
}

/** Result of validating and saving a display name. */
sealed interface DisplayNameResult {
    data class Saved(val name: String) : DisplayNameResult
    data object TooLong : DisplayNameResult
}

class UpdateDisplayNameUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
) {
    /** Trims surrounding and repeated inner whitespace. An empty name is allowed (clears it). */
    suspend operator fun invoke(rawName: String): DisplayNameResult {
        val name = rawName.trim().replace(WHITESPACE, " ")
        if (name.length > UserPreferences.MAX_DISPLAY_NAME_LENGTH) return DisplayNameResult.TooLong
        repository.setDisplayName(name)
        return DisplayNameResult.Saved(name)
    }

    private companion object {
        val WHITESPACE = Regex("\\s+")
    }
}

class SetThemeModeUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
) {
    suspend operator fun invoke(mode: ThemeMode) = repository.setThemeMode(mode)
}

class SetTemperatureUnitUseCase @Inject constructor(
    private val repository: UserPreferencesRepository,
) {
    suspend operator fun invoke(unit: TemperatureUnit) = repository.setTemperatureUnit(unit)
}
