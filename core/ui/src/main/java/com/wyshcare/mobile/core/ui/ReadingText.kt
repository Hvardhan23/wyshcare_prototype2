package com.wyshcare.mobile.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

@Composable
@ReadOnlyComposable
internal fun currentLocale(): Locale =
    LocalConfiguration.current.locales[0] ?: Locale.getDefault()

/** "Today, 14:05", "Yesterday, 09:12" or a full date and time. */
@Composable
fun recordedAtLabel(
    recordedAt: Instant,
    now: Instant = Instant.now(),
    zone: ZoneId = ZoneId.systemDefault(),
): String {
    val locale = currentLocale()
    val time = ReadingTimeFormatter.time(recordedAt, zone, locale)
    return when (ReadingTimeFormatter.relativeDay(recordedAt, now, zone)) {
        RelativeDay.TODAY -> stringResource(R.string.ui_time_today, time)
        RelativeDay.YESTERDAY -> stringResource(R.string.ui_time_yesterday, time)
        RelativeDay.OTHER -> ReadingTimeFormatter.dateTime(recordedAt, zone, locale)
    }
}
