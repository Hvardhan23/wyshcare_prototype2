package com.wyshcare.mobile.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wyshcare.mobile.core.designsystem.component.SimulatedBadge
import com.wyshcare.mobile.core.designsystem.component.WyshCareCard
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType

fun metricCardTestTag(type: VitalType) = "metric_card_${type.name}"

/**
 * Latest value of one vital type. Shows "--" and "No reading yet" when [reading] is null:
 * nothing is ever estimated or filled in. A simulated reading always carries [SimulatedBadge].
 */
@Composable
fun MetricCard(
    type: VitalType,
    reading: VitalReading?,
    temperatureUnit: TemperatureUnit,
    modifier: Modifier = Modifier,
) {
    require(reading == null || reading.type == type) { "reading type must match card type" }

    val label = stringResource(type.labelRes)
    val unit = stringResource(type.unitRes(temperatureUnit))
    val locale = currentLocale()
    val number = reading?.let { VitalValueFormatter.formatNumber(type, it.value, temperatureUnit, locale) }
    val time = reading?.let { recordedAtLabel(it.recordedAt) }

    val description = if (reading == null || number == null || time == null) {
        stringResource(R.string.ui_no_reading_content_description, label)
    } else {
        stringResource(R.string.ui_reading_content_description, label, number, unit, time) +
            if (reading.isSimulated) stringResource(R.string.ui_reading_simulated_suffix) else ""
    }

    WyshCareCard(
        modifier = modifier
            .testTag(metricCardTestTag(type))
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(type.accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(type.iconRes),
                    contentDescription = null,
                    tint = type.accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            if (reading?.isSimulated == true) SimulatedBadge()
        }
        Spacer(Modifier.height(WyshCareTheme.spacing.md))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(WyshCareTheme.spacing.xs),
        ) {
            Text(
                text = number ?: stringResource(R.string.ui_no_reading_value),
                style = MaterialTheme.typography.displaySmall,
                color = if (number != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
            )
            if (number != null) {
                Text(
                    text = unit,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }
        }
        Text(
            text = time ?: stringResource(R.string.ui_no_reading_yet),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
