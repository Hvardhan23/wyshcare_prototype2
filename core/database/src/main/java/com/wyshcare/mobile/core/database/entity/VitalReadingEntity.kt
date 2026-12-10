package com.wyshcare.mobile.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Stored vital reading. Values are in the vital type's canonical unit.
 *
 * [source] is "SENSOR" or "SIMULATED" and is mandatory: a row can never lose the information
 * that it was simulated. [deviceId] is required for SENSOR rows.
 */
@Entity(
    tableName = "vital_readings",
    indices = [Index(value = ["type", "recorded_at"])],
)
data class VitalReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "value") val value: Double,
    @ColumnInfo(name = "recorded_at") val recordedAtEpochMillis: Long,
    @ColumnInfo(name = "source") val source: String,
    @ColumnInfo(name = "device_id") val deviceId: String?,
)
