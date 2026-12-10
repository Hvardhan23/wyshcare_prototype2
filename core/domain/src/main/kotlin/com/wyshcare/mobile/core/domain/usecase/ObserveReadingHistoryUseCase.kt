package com.wyshcare.mobile.core.domain.usecase

import com.wyshcare.mobile.core.domain.repository.UserPreferencesRepository
import com.wyshcare.mobile.core.domain.repository.VitalReadingRepository
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

data class ReadingHistory(
    val readings: List<VitalReading>,
    val temperatureUnit: TemperatureUnit,
)

class ObserveReadingHistoryUseCase @Inject constructor(
    private val readingRepository: VitalReadingRepository,
    private val preferencesRepository: UserPreferencesRepository,
) {
    operator fun invoke(type: VitalType?, limit: Int = DEFAULT_LIMIT): Flow<ReadingHistory> {
        require(limit > 0) { "limit must be positive" }
        return combine(
            readingRepository.observeReadings(type, limit),
            preferencesRepository.userPreferences.map { it.temperatureUnit }.distinctUntilChanged(),
        ) { readings, unit -> ReadingHistory(readings, unit) }
    }

    companion object {
        const val DEFAULT_LIMIT = 500
    }
}
