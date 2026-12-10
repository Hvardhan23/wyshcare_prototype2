package com.wyshcare.mobile.core.data.repository

import com.wyshcare.mobile.core.data.mapper.toDomainOrNull
import com.wyshcare.mobile.core.data.mapper.toEntity
import com.wyshcare.mobile.core.database.dao.DeviceDao
import com.wyshcare.mobile.core.domain.repository.DeviceRepository
import com.wyshcare.mobile.core.model.Device
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class OfflineDeviceRepository @Inject constructor(
    private val dao: DeviceDao,
) : DeviceRepository {

    override fun observePairedDevices(): Flow<List<Device>> =
        dao.observeAll().map { rows -> rows.mapNotNull { it.toDomainOrNull() } }

    override suspend fun savePairedDevice(device: Device) = dao.upsert(device.toEntity())

    override suspend fun removePairedDevice(deviceId: String) = dao.deleteById(deviceId)
}
