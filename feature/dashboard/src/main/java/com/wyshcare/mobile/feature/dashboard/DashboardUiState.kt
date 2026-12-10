package com.wyshcare.mobile.feature.dashboard

import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data object Error : DashboardUiState

    /**
     * @property latestReadings only types with a stored reading; a missing type is shown as
     * "No reading yet", never estimated.
     */
    data class Success(
        val displayName: String,
        val connectionState: ConnectionState,
        val latestReadings: Map<VitalType, VitalReading>,
        val temperatureUnit: TemperatureUnit,
    ) : DashboardUiState
}
