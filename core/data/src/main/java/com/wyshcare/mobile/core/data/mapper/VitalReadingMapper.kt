package com.wyshcare.mobile.core.data.mapper

import com.wyshcare.mobile.core.database.entity.VitalReadingEntity
import com.wyshcare.mobile.core.model.ReadingSource
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import java.time.Instant

internal const val SOURCE_SENSOR = "SENSOR"
internal const val SOURCE_SIMULATED = "SIMULATED"

internal fun VitalReading.toEntity(): VitalReadingEntity = VitalReadingEntity(
    id = id,
    type = type.name,
    value = value,
    recordedAtEpochMillis = recordedAt.toEpochMilli(),
    source = when (source) {
        is ReadingSource.Sensor -> SOURCE_SENSOR
        ReadingSource.Simulated -> SOURCE_SIMULATED
    },
    deviceId = (source as? ReadingSource.Sensor)?.deviceId,
)

/**
 * Maps a stored row to the domain, or returns null for a row that cannot be trusted
 * (unknown type or source, SENSOR row without a device, or an impossible value).
 * Invalid rows are skipped rather than shown, so nothing misleading reaches the UI.
 */
internal fun VitalReadingEntity.toDomainOrNull(): VitalReading? {
    val vitalType = VitalType.entries.firstOrNull { it.name == type } ?: return null
    val readingSource = when (source) {
        SOURCE_SIMULATED -> ReadingSource.Simulated
        SOURCE_SENSOR -> deviceId?.takeIf { it.isNotBlank() }?.let(ReadingSource::Sensor) ?: return null
        else -> return null
    }
    return try {
        VitalReading(
            type = vitalType,
            value = value,
            recordedAt = Instant.ofEpochMilli(recordedAtEpochMillis),
            source = readingSource,
            id = id,
        )
    } catch (_: IllegalArgumentException) {
        null
    }
}
