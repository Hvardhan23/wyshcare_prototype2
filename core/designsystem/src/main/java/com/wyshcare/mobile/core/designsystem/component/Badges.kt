package com.wyshcare.mobile.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wyshcare.mobile.core.designsystem.R
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme

/** Test tag of [SimulatedBadge], so tests can assert where simulated data is labelled. */
const val SIMULATED_BADGE_TEST_TAG = "simulated_badge"

/**
 * Marks a value as simulated. Must be shown next to every simulated reading so it can never
 * be mistaken for a sensor measurement.
 */
@Composable
fun SimulatedBadge(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.wc_simulated_content_description)
    Text(
        text = stringResource(R.string.wc_simulated_badge),
        style = MaterialTheme.typography.labelSmall,
        color = WyshCareTheme.colors.simulated,
        modifier = modifier
            .semantics { contentDescription = description }
            .clip(RoundedCornerShape(6.dp))
            .background(WyshCareTheme.colors.simulatedContainer)
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .testTag(SIMULATED_BADGE_TEST_TAG),
    )
}

/** Small pill with a coloured status dot and a label, e.g. a connection state. */
@Composable
fun StatusPill(
    label: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
