package com.wyshcare.mobile.feature.history

import com.wyshcare.mobile.core.model.VitalReading
import java.time.LocalDate
import java.time.ZoneId

internal data class DayGroup(val day: LocalDate, val readings: List<VitalReading>)

/** Groups newest-first readings by local calendar day, keeping order within each day. */
internal fun groupByDay(readings: List<VitalReading>, zone: ZoneId): List<DayGroup> =
    readings
        .groupBy { it.recordedAt.atZone(zone).toLocalDate() }
        .map { (day, list) -> DayGroup(day, list) }
        .sortedByDescending { it.day }
