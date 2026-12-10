package com.wyshcare.mobile.core.testing

import com.wyshcare.mobile.core.domain.repository.ConnectionRepository
import com.wyshcare.mobile.core.domain.repository.DeviceRepository
import com.wyshcare.mobile.core.domain.repository.UserPreferencesRepository
import com.wyshcare.mobile.core.domain.repository.VitalReadingRepository
import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.Device
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.ThemeMode
import com.wyshcare.mobile.core.model.UserPreferences
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Lets a fake fail its streams on demand: while [failure] is non-null every observed
 * flow throws it, so loading/error states can be tested.
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class FailableFake {
    private val failure = MutableStateFlow<Throwable?>(null)

    fun failWith(error: Throwable?) {
        failure.value = error
    }

    protected fun <T> Flow<T>.orFailure(): Flow<T> = failure.flatMapLatest { error ->
        if (error != null) flow { throw error } else this
    }
}

class FakeVitalReadingRepository : FailableFake(), VitalReadingRepository {
    private val readings = MutableStateFlow<List<VitalReading>>(emptyList())
    private var nextId = 1L

    override fun observeLatestReadings(): Flow<Map<VitalType, VitalReading>> = readings.map { all ->
        all.groupBy { it.type }.mapValues { (_, list) -> list.maxBy { it.recordedAt } }
    }.orFailure()

    override fun observeReadings(type: VitalType?, limit: Int): Flow<List<VitalReading>> = readings.map { all ->
        all.filter { type == null || it.type == type }.sortedByDescending { it.recordedAt }.take(limit)
    }.orFailure()

    override suspend fun addReadings(readings: List<VitalReading>) {
        this.readings.update { current -> current + readings.map { it.copy(id = nextId++) } }
    }
}

class FakeDeviceRepository : FailableFake(), DeviceRepository {
    private val devices = MutableStateFlow<List<Device>>(emptyList())

    override fun observePairedDevices(): Flow<List<Device>> =
        devices.map { list -> list.sortedByDescending { it.pairedAt } }.orFailure()

    override suspend fun savePairedDevice(device: Device) {
        devices.update { list -> list.filterNot { it.id == device.id } + device }
    }

    override suspend fun removePairedDevice(deviceId: String) {
        devices.update { list -> list.filterNot { it.id == deviceId } }
    }
}

class FakeConnectionRepository : FailableFake(), ConnectionRepository {
    private val state = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)

    override val connectionState: Flow<ConnectionState> get() = state.orFailure()

    fun emit(connectionState: ConnectionState) {
        state.value = connectionState
    }
}

class FakeUserPreferencesRepository : FailableFake(), UserPreferencesRepository {
    private val prefs = MutableStateFlow(UserPreferences())

    override val userPreferences: Flow<UserPreferences> get() = prefs.orFailure()

    val current: UserPreferences get() = prefs.value

    override suspend fun setDisplayName(name: String) = prefs.update { it.copy(displayName = name) }
    override suspend fun setThemeMode(mode: ThemeMode) = prefs.update { it.copy(themeMode = mode) }
    override suspend fun setTemperatureUnit(unit: TemperatureUnit) = prefs.update { it.copy(temperatureUnit = unit) }
}
