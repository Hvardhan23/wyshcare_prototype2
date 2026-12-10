package com.wyshcare.mobile.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class VitalReadingTest {

    private val now = Instant.parse("2026-12-10T10:00:00Z")
    private val sensor = ReadingSource.Sensor("watch-1")

    private fun reading(type: VitalType, value: Double, source: ReadingSource = sensor) =
        VitalReading(type = type, value = value, recordedAt = now, source = source)

    @Test
    fun `simulated reading reports isSimulated`() {
        assertTrue(reading(VitalType.HEART_RATE, 70.0, ReadingSource.Simulated).isSimulated)
        assertFalse(reading(VitalType.HEART_RATE, 70.0).isSimulated)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `non-finite values are rejected`() {
        reading(VitalType.BODY_TEMPERATURE, Double.NaN)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `spo2 above 100 percent is rejected`() {
        reading(VitalType.SPO2, 100.5)
    }

    @Test
    fun `spo2 boundaries are accepted`() {
        reading(VitalType.SPO2, 0.0)
        reading(VitalType.SPO2, 100.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative heart rate is rejected`() {
        reading(VitalType.HEART_RATE, -1.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `fractional step count is rejected`() {
        reading(VitalType.STEPS, 10.5)
    }

    @Test
    fun `every vital type has a canonical unit and blood pressure is not a vital type`() {
        assertEquals(
            listOf("HEART_RATE", "SPO2", "BODY_TEMPERATURE", "STEPS"),
            VitalType.entries.map { it.name },
        )
    }

    @Test
    fun `temperature unit converts from celsius`() {
        assertEquals(37.0, TemperatureUnit.CELSIUS.fromCelsius(37.0), 0.0)
        assertEquals(98.6, TemperatureUnit.FAHRENHEIT.fromCelsius(37.0), 1e-9)
        assertEquals(32.0, TemperatureUnit.FAHRENHEIT.fromCelsius(0.0), 1e-9)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `device requires a name`() {
        Device(id = "d1", name = " ", pairedAt = now)
    }

    @Test
    fun `default preferences are dark theme and celsius`() {
        val prefs = UserPreferences()
        assertEquals(ThemeMode.DARK, prefs.themeMode)
        assertEquals(TemperatureUnit.CELSIUS, prefs.temperatureUnit)
        assertEquals("", prefs.displayName)
    }
}
