package com.wyshcare.mobile.core.domain

import app.cash.turbine.test
import com.wyshcare.mobile.core.domain.usecase.DisplayNameResult
import com.wyshcare.mobile.core.domain.usecase.ForgetDeviceUseCase
import com.wyshcare.mobile.core.domain.usecase.ObserveDashboardUseCase
import com.wyshcare.mobile.core.domain.usecase.ObserveDevicesUseCase
import com.wyshcare.mobile.core.domain.usecase.ObserveReadingHistoryUseCase
import com.wyshcare.mobile.core.domain.usecase.UpdateDisplayNameUseCase
import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.Device
import com.wyshcare.mobile.core.model.ReadingSource
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.UserPreferences
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import com.wyshcare.mobile.core.testing.FakeConnectionRepository
import com.wyshcare.mobile.core.testing.FakeDeviceRepository
import com.wyshcare.mobile.core.testing.FakeUserPreferencesRepository
import com.wyshcare.mobile.core.testing.FakeVitalReadingRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class UseCaseTest {

    private val readings = FakeVitalReadingRepository()
    private val devices = FakeDeviceRepository()
    private val connection = FakeConnectionRepository()
    private val prefs = FakeUserPreferencesRepository()

    private val t0 = Instant.parse("2026-12-10T08:00:00Z")

    private fun hr(value: Double, at: Instant, source: ReadingSource = ReadingSource.Sensor("w1")) =
        VitalReading(VitalType.HEART_RATE, value, at, source)

    @Test
    fun `dashboard exposes latest reading per type with its source`() = runTest {
        readings.addReadings(
            listOf(
                hr(60.0, t0),
                hr(65.0, t0.plusSeconds(60), ReadingSource.Simulated),
            ),
        )

        ObserveDashboardUseCase(connection, readings, prefs)().test {
            val data = awaitItem()
            val latest = data.latestReadings.getValue(VitalType.HEART_RATE)
            assertEquals(65.0, latest.value, 0.0)
            assertTrue(latest.isSimulated)
            assertEquals(ConnectionState.Disconnected, data.connectionState)
            assertEquals(setOf(VitalType.HEART_RATE), data.latestReadings.keys)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `dashboard with no stored readings has no latest values`() = runTest {
        ObserveDashboardUseCase(connection, readings, prefs)().test {
            assertTrue(awaitItem().latestReadings.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `history filters by type and carries temperature unit`() = runTest {
        readings.addReadings(
            listOf(
                hr(70.0, t0),
                VitalReading(VitalType.SPO2, 97.0, t0, ReadingSource.Sensor("w1")),
            ),
        )
        prefs.setTemperatureUnit(TemperatureUnit.FAHRENHEIT)

        ObserveReadingHistoryUseCase(readings, prefs)(VitalType.SPO2).test {
            val history = awaitItem()
            assertEquals(listOf(VitalType.SPO2), history.readings.map { it.type })
            assertEquals(TemperatureUnit.FAHRENHEIT, history.temperatureUnit)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `history rejects non-positive limit`() {
        ObserveReadingHistoryUseCase(readings, prefs)(null, limit = 0)
    }

    @Test
    fun `forgetting a device removes it from the overview`() = runTest {
        devices.savePairedDevice(Device("d1", "Watch A", t0))
        devices.savePairedDevice(Device("d2", "Watch B", t0.plusSeconds(10)))

        ForgetDeviceUseCase(devices)("d1")

        ObserveDevicesUseCase(devices, connection)().test {
            assertEquals(listOf("d2"), awaitItem().devices.map { it.id })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `display name is trimmed and collapsed`() = runTest {
        val result = UpdateDisplayNameUseCase(prefs)("  Asha   Rao ")
        assertEquals(DisplayNameResult.Saved("Asha Rao"), result)
        assertEquals("Asha Rao", prefs.current.displayName)
    }

    @Test
    fun `display name longer than the limit is rejected and not saved`() = runTest {
        val tooLong = "a".repeat(UserPreferences.MAX_DISPLAY_NAME_LENGTH + 1)
        assertEquals(DisplayNameResult.TooLong, UpdateDisplayNameUseCase(prefs)(tooLong))
        assertEquals("", prefs.current.displayName)
    }
}
