package com.wyshcare.mobile.core.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.wyshcare.mobile.core.data.repository.OfflineVitalReadingRepository
import com.wyshcare.mobile.core.database.WyshCareDatabase
import com.wyshcare.mobile.core.database.entity.VitalReadingEntity
import com.wyshcare.mobile.core.model.ReadingSource
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
class OfflineVitalReadingRepositoryTest {

    private val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), WyshCareDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    private val repository = OfflineVitalReadingRepository(db.vitalReadingDao())

    @After
    fun tearDown() = db.close()

    @Test
    fun latestReadingKeepsItsSimulatedSource() = runTest {
        val t = Instant.ofEpochMilli(10_000)
        repository.addReadings(
            listOf(
                VitalReading(VitalType.HEART_RATE, 60.0, t, ReadingSource.Sensor("w1")),
                VitalReading(VitalType.HEART_RATE, 62.0, t.plusSeconds(1), ReadingSource.Simulated),
            ),
        )

        val latest = repository.observeLatestReadings().first().getValue(VitalType.HEART_RATE)
        assertEquals(62.0, latest.value, 0.0)
        assertTrue(latest.isSimulated)
    }

    @Test
    fun invalidRowsAreNotExposed() = runTest {
        db.vitalReadingDao().insertAll(
            listOf(
                VitalReadingEntity(type = "SPO2", value = 99.0, recordedAtEpochMillis = 1, source = "SENSOR", deviceId = null),
                VitalReadingEntity(type = "SPO2", value = 96.0, recordedAtEpochMillis = 0, source = "SENSOR", deviceId = "w1"),
            ),
        )
        assertEquals(listOf(96.0), repository.observeReadings(VitalType.SPO2, 10).first().map { it.value })
    }
}
