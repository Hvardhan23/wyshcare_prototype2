package com.wyshcare.mobile.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.wyshcare.mobile.core.database.entity.DeviceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {

    @Query("SELECT * FROM paired_devices ORDER BY paired_at DESC")
    fun observeAll(): Flow<List<DeviceEntity>>

    @Upsert
    suspend fun upsert(device: DeviceEntity)

    @Query("DELETE FROM paired_devices WHERE id = :id")
    suspend fun deleteById(id: String)
}
