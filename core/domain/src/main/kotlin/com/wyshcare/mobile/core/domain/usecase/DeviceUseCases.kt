package com.wyshcare.mobile.core.domain.usecase

import com.wyshcare.mobile.core.domain.repository.ConnectionRepository
import com.wyshcare.mobile.core.domain.repository.DeviceRepository
import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.Device
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

data class DevicesOverview(
    val devices: List<Device>,
    val connectionState: ConnectionState,
)

class ObserveDevicesUseCase @Inject constructor(
    private val deviceRepository: DeviceRepository,
    private val connectionRepository: ConnectionRepository,
) {
    operator fun invoke(): Flow<DevicesOverview> = combine(
        deviceRepository.observePairedDevices(),
        connectionRepository.connectionState,
    ) { devices, connection -> DevicesOverview(devices, connection) }
}

class ForgetDeviceUseCase @Inject constructor(
    private val deviceRepository: DeviceRepository,
) {
    suspend operator fun invoke(deviceId: String) {
        require(deviceId.isNotBlank()) { "deviceId must not be blank" }
        deviceRepository.removePairedDevice(deviceId)
    }
}
