package com.wyshcare.mobile.feature.devices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wyshcare.mobile.core.domain.usecase.ForgetDeviceUseCase
import com.wyshcare.mobile.core.domain.usecase.ObserveDevicesUseCase
import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.Device
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface DevicesUiState {
    data object Loading : DevicesUiState
    data object Error : DevicesUiState
    data class Success(
        val devices: List<Device>,
        val connectionState: ConnectionState,
    ) : DevicesUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DevicesViewModel @Inject constructor(
    observeDevices: ObserveDevicesUseCase,
    private val forgetDevice: ForgetDeviceUseCase,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<DevicesUiState> = retryTrigger
        .flatMapLatest {
            observeDevices()
                .map<_, DevicesUiState> { DevicesUiState.Success(it.devices, it.connectionState) }
                .onStart { emit(DevicesUiState.Loading) }
                .catch { error ->
                    Timber.e(error, "Devices failed to load")
                    emit(DevicesUiState.Error)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DevicesUiState.Loading)

    private val _forgetFailed = MutableStateFlow(false)

    /** True after forgetting a device failed, until [dismissForgetError]. */
    val forgetFailed: StateFlow<Boolean> = _forgetFailed.asStateFlow()

    fun retry() = retryTrigger.update { it + 1 }

    fun forget(deviceId: String) {
        viewModelScope.launch {
            try {
                forgetDevice(deviceId)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                Timber.e(error, "Forgetting device failed")
                _forgetFailed.value = true
            }
        }
    }

    fun dismissForgetError() {
        _forgetFailed.value = false
    }
}
