package com.wyshcare.mobile.core.ui

import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

class VitalValueFormatterTest {

    private fun format(type: VitalType, value: Double, unit: TemperatureUnit = TemperatureUnit.CELSIUS, locale: Locale = Locale.US) =
        VitalValueFormatter.formatNumber(type, value, unit, locale)

    @Test
    fun `heart rate and spo2 are shown as whole numbers`() {
        assertEquals("72", format(VitalType.HEART_RATE, 72.4))
        assertEquals("73", format(VitalType.HEART_RATE, 72.5))
        assertEquals("98", format(VitalType.SPO2, 98.0))
    }

    @Test
    fun `temperature shows one decimal in the selected unit`() {
        assertEquals("36.6", format(VitalType.BODY_TEMPERATURE, 36.6))
        assertEquals("97.9", format(VitalType.BODY_TEMPERATURE, 36.6, TemperatureUnit.FAHRENHEIT))
        assertEquals("37.0", format(VitalType.BODY_TEMPERATURE, 37.0))
    }

    @Test
    fun `numbers follow the locale`() {
        assertEquals("36,6", format(VitalType.BODY_TEMPERATURE, 36.6, locale = Locale.GERMANY))
        assertEquals("12,345", format(VitalType.STEPS, 12345.0))
        assertEquals("12.345", format(VitalType.STEPS, 12345.0, locale = Locale.GERMANY))
    }

    @Test
    fun `relative day is today, yesterday or other in the given zone`() {
        val zone = ZoneOffset.ofHours(5)
        val now = Instant.parse("2026-12-10T12:00:00Z") // 17:00 local
        assertEquals(RelativeDay.TODAY, ReadingTimeFormatter.relativeDay(Instant.parse("2026-12-09T19:30:00Z"), now, zone)) // 00:30 local on the 10th
        assertEquals(RelativeDay.YESTERDAY, ReadingTimeFormatter.relativeDay(Instant.parse("2026-12-09T18:00:00Z"), now, zone))
        assertEquals(RelativeDay.OTHER, ReadingTimeFormatter.relativeDay(Instant.parse("2026-12-01T12:00:00Z"), now, zone))
    }
}
