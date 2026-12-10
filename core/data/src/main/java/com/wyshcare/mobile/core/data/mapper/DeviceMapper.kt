package com.wyshcare.mobile.core.data.mapper

import com.wyshcare.mobile.core.database.entity.DeviceEntity
import com.wyshcare.mobile.core.model.Device
import java.time.Instant

internal fun Device.toEntity() = DeviceEntity(
    id = id,
    name = name,
    pairedAtEpochMillis = pairedAt.toEpochMilli(),
    lastConnectedAtEpochMillis = lastConnectedAt?.toEpochMilli(),
)

internal fun DeviceEntity.toDomainOrNull(): Device? = try {
    Device(
        id = id,
        name = name,
        pairedAt = Instant.ofEpochMilli(pairedAtEpochMillis),
        lastConnectedAt = lastConnectedAtEpochMillis?.let(Instant::ofEpochMilli),
    )
} catch (_: IllegalArgumentException) {
    null
}
