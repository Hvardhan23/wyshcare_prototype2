package com.wyshcare.mobile.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wyshcare.mobile.core.database.dao.DeviceDao
import com.wyshcare.mobile.core.database.dao.VitalReadingDao
import com.wyshcare.mobile.core.database.entity.DeviceEntity
import com.wyshcare.mobile.core.database.entity.VitalReadingEntity

/**
 * Local database. Schema history is exported to core/database/schemas; every version bump
 * needs a migration and a migration test (see docs/TESTING_STRATEGY.md).
 */
@Database(
    entities = [VitalReadingEntity::class, DeviceEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class WyshCareDatabase : RoomDatabase() {
    abstract fun vitalReadingDao(): VitalReadingDao
    abstract fun deviceDao(): DeviceDao

    companion object {
        const val NAME = "wyshcare.db"
    }
}
