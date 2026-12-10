package com.wyshcare.mobile.core.domain.repository

import com.wyshcare.mobile.core.model.Device
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {

    /** Paired devices, most recently paired first. */
    fun observePairedDevices(): Flow<List<Device>>

    /** Adds or updates a paired device. Called by the pairing flow (Phase 2). */
    suspend fun savePairedDevice(device: Device)

    /** Forgets a paired device. Its stored readings are kept. */
    suspend fun removePairedDevice(deviceId: String)
}
