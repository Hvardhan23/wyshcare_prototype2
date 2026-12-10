package com.wyshcare.mobile.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wyshcare.mobile.core.domain.usecase.ObserveDashboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import timber.log.Timber
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeDashboard: ObserveDashboardUseCase,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<DashboardUiState> = retryTrigger
        .flatMapLatest {
            observeDashboard()
                .map<_, DashboardUiState> { data ->
                    DashboardUiState.Success(
                        displayName = data.preferences.displayName,
                        connectionState = data.connectionState,
                        latestReadings = data.latestReadings,
                        temperatureUnit = data.preferences.temperatureUnit,
                    )
                }
                .onStart { emit(DashboardUiState.Loading) }
                .catch { error ->
                    Timber.e(error, "Dashboard data failed to load")
                    emit(DashboardUiState.Error)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState.Loading)

    fun retry() = retryTrigger.update { it + 1 }
}
