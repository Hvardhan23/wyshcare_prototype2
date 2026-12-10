package com.wyshcare.mobile.core.ui

import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalType
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToLong

/**
 * Formats stored values for display. Pure functions so they can be unit tested; no rounding
 * here changes what is stored, only how it is shown.
 */
object VitalValueFormatter {

    /** Number part of a value (unit is shown separately), converted to [temperatureUnit]. */
    fun formatNumber(
        type: VitalType,
        canonicalValue: Double,
        temperatureUnit: TemperatureUnit,
        locale: Locale,
    ): String = when (type) {
        VitalType.HEART_RATE, VitalType.SPO2 ->
            NumberFormat.getIntegerInstance(locale).format(canonicalValue.roundToLong())
        VitalType.BODY_TEMPERATURE ->
            NumberFormat.getNumberInstance(locale).apply {
                minimumFractionDigits = 1
                maximumFractionDigits = 1
            }.format(temperatureUnit.fromCelsius(canonicalValue))
        VitalType.STEPS ->
            NumberFormat.getIntegerInstance(locale).apply { isGroupingUsed = true }
                .format(canonicalValue.roundToLong())
    }
}

/** Relative day of a timestamp, used to build "Today, 14:05"-style labels. */
enum class RelativeDay { TODAY, YESTERDAY, OTHER }

object ReadingTimeFormatter {

    fun relativeDay(instant: Instant, now: Instant, zone: ZoneId): RelativeDay {
        val day = instant.atZone(zone).toLocalDate()
        val today = now.atZone(zone).toLocalDate()
        return when (day) {
            today -> RelativeDay.TODAY
            today.minusDays(1) -> RelativeDay.YESTERDAY
            else -> RelativeDay.OTHER
        }
    }

    fun time(instant: Instant, zone: ZoneId, locale: Locale): String =
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(instant.atZone(zone))

    fun dateTime(instant: Instant, zone: ZoneId, locale: Locale): String =
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(locale)
            .format(instant.atZone(zone))

    fun date(day: LocalDate, locale: Locale): String =
        DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale).format(day)
}
