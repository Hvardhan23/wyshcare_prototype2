package com.wyshcare.mobile.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wyshcare.mobile.core.domain.usecase.ObserveReadingHistoryUseCase
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import timber.log.Timber
import javax.inject.Inject

sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data object Error : HistoryUiState

    /** [readings] are newest first; an empty list is the empty state. */
    data class Success(
        val readings: List<VitalReading>,
        val temperatureUnit: TemperatureUnit,
    ) : HistoryUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeHistory: ObserveReadingHistoryUseCase,
) : ViewModel() {

    private val _filter = MutableStateFlow<VitalType?>(null)

    /** Selected vital type, or null for all types. */
    val filter: StateFlow<VitalType?> = _filter.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HistoryUiState> = combine(_filter, retryTrigger) { type, _ -> type }
        .flatMapLatest { type ->
            observeHistory(type)
                .map<_, HistoryUiState> { HistoryUiState.Success(it.readings, it.temperatureUnit) }
                .onStart { emit(HistoryUiState.Loading) }
                .catch { error ->
                    Timber.e(error, "History failed to load")
                    emit(HistoryUiState.Error)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState.Loading)

    fun selectFilter(type: VitalType?) {
        _filter.value = type
    }

    fun retry() = retryTrigger.update { it + 1 }
}
