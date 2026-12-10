package com.wyshcare.mobile.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.wyshcare.mobile.core.database.entity.DeviceEntity
import com.wyshcare.mobile.core.database.entity.VitalReadingEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DaoTest {

    private lateinit var db: WyshCareDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), WyshCareDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() = db.close()

    private fun row(type: String, value: Double, at: Long, source: String = "SENSOR") =
        VitalReadingEntity(type = type, value = value, recordedAtEpochMillis = at, source = source, deviceId = "w1")

    @Test
    fun latestPerTypeReturnsNewestRowOfEachType() = runTest {
        db.vitalReadingDao().insertAll(
            listOf(
                row("HEART_RATE", 60.0, at = 1_000),
                row("HEART_RATE", 70.0, at = 3_000),
                row("HEART_RATE", 65.0, at = 2_000),
                row("SPO2", 97.0, at = 1_500),
            ),
        )

        val latest = db.vitalReadingDao().observeLatestPerType().first().associateBy { it.type }

        assertEquals(2, latest.size)
        assertEquals(70.0, latest.getValue("HEART_RATE").value, 0.0)
        assertEquals(97.0, latest.getValue("SPO2").value, 0.0)
    }

    @Test
    fun latestPerTypeIsEmptyWithoutReadings() = runTest {
        assertTrue(db.vitalReadingDao().observeLatestPerType().first().isEmpty())
    }

    @Test
    fun historyIsNewestFirstFilteredAndLimited() = runTest {
        db.vitalReadingDao().insertAll((1..5).map { row("HEART_RATE", 60.0 + it, at = it * 1_000L) } + row("SPO2", 98.0, at = 9_000))

        val hr = db.vitalReadingDao().observeByType("HEART_RATE", limit = 3).first()
        assertEquals(listOf(65.0, 64.0, 63.0), hr.map { it.value })

        val all = db.vitalReadingDao().observeAll(limit = 10).first()
        assertEquals("SPO2", all.first().type)
        assertEquals(6, all.size)
    }

    @Test
    fun sourceColumnIsPreserved() = runTest {
        db.vitalReadingDao().insertAll(listOf(row("HEART_RATE", 61.0, at = 1, source = "SIMULATED")))
        assertEquals("SIMULATED", db.vitalReadingDao().observeAll(1).first().single().source)
    }

    @Test
    fun deviceUpsertUpdatesAndDeleteRemoves() = runTest {
        val dao = db.deviceDao()
        dao.upsert(DeviceEntity("d1", "Watch", pairedAtEpochMillis = 1, lastConnectedAtEpochMillis = null))
        dao.upsert(DeviceEntity("d1", "Renamed", pairedAtEpochMillis = 1, lastConnectedAtEpochMillis = 5))
        dao.upsert(DeviceEntity("d2", "Second", pairedAtEpochMillis = 2, lastConnectedAtEpochMillis = null))

        assertEquals(listOf("d2", "d1"), dao.observeAll().first().map { it.id })
        assertEquals("Renamed", dao.observeAll().first().last().name)

        dao.deleteById("d1")
        assertEquals(listOf("d2"), dao.observeAll().first().map { it.id })
    }
}
