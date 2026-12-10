package com.wyshcare.mobile.core.domain.usecase

import com.wyshcare.mobile.core.domain.repository.ConnectionRepository
import com.wyshcare.mobile.core.domain.repository.UserPreferencesRepository
import com.wyshcare.mobile.core.domain.repository.VitalReadingRepository
import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.UserPreferences
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** Everything the home dashboard needs, combined into one stream. */
data class DashboardData(
    val connectionState: ConnectionState,
    val latestReadings: Map<VitalType, VitalReading>,
    val preferences: UserPreferences,
)

class ObserveDashboardUseCase @Inject constructor(
    private val connectionRepository: ConnectionRepository,
    private val readingRepository: VitalReadingRepository,
    private val preferencesRepository: UserPreferencesRepository,
) {
    operator fun invoke(): Flow<DashboardData> = combine(
        connectionRepository.connectionState,
        readingRepository.observeLatestReadings(),
        preferencesRepository.userPreferences,
    ) { connection, latest, preferences ->
        DashboardData(connection, latest, preferences)
    }
}
