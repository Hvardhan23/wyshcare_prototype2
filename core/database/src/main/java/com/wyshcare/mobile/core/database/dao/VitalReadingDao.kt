package com.wyshcare.mobile.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.wyshcare.mobile.core.database.entity.VitalReadingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalReadingDao {

    /** Newest reading of each type (ties on time broken by the higher id). */
    @Query(
        """
        SELECT * FROM vital_readings AS r
        WHERE r.id = (
            SELECT r2.id FROM vital_readings AS r2
            WHERE r2.type = r.type
            ORDER BY r2.recorded_at DESC, r2.id DESC
            LIMIT 1
        )
        """,
    )
    fun observeLatestPerType(): Flow<List<VitalReadingEntity>>

    @Query("SELECT * FROM vital_readings ORDER BY recorded_at DESC, id DESC LIMIT :limit")
    fun observeAll(limit: Int): Flow<List<VitalReadingEntity>>

    @Query("SELECT * FROM vital_readings WHERE type = :type ORDER BY recorded_at DESC, id DESC LIMIT :limit")
    fun observeByType(type: String, limit: Int): Flow<List<VitalReadingEntity>>

    @Insert
    suspend fun insertAll(readings: List<VitalReadingEntity>)
}
