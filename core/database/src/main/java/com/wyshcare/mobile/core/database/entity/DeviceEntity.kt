package com.wyshcare.mobile.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "paired_devices")
data class DeviceEntity(
    @PrimaryKey @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "paired_at") val pairedAtEpochMillis: Long,
    @ColumnInfo(name = "last_connected_at") val lastConnectedAtEpochMillis: Long?,
)
