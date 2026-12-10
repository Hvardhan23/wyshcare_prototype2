package com.wyshcare.mobile.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wyshcare.mobile.core.designsystem.component.StatusPill
import com.wyshcare.mobile.core.designsystem.component.WyshCareCard
import com.wyshcare.mobile.core.designsystem.icon.WyshCareIcons
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.model.ConnectionState

const val CONNECTION_STATUS_CARD_TEST_TAG = "connection_status_card"

@Composable
fun connectionLabel(state: ConnectionState): String = stringResource(
    when (state) {
        ConnectionState.Disconnected -> R.string.ui_connection_disconnected
        is ConnectionState.Connecting -> R.string.ui_connection_connecting
        is ConnectionState.Connected -> R.string.ui_connection_connected
    },
)

@Composable
fun connectionColor(state: ConnectionState): Color = when (state) {
    ConnectionState.Disconnected -> MaterialTheme.colorScheme.outline
    is ConnectionState.Connecting -> WyshCareTheme.colors.warning
    is ConnectionState.Connected -> WyshCareTheme.colors.success
}

/** Connection summary with an optional shortcut to device management. */
@Composable
fun ConnectionStatusCard(
    state: ConnectionState,
    modifier: Modifier = Modifier,
    onManageDevices: (() -> Unit)? = null,
) {
    val title = stringResource(
        when (state) {
            ConnectionState.Disconnected -> R.string.ui_connection_disconnected_title
            is ConnectionState.Connecting -> R.string.ui_connection_connecting_title
            is ConnectionState.Connected -> R.string.ui_connection_connected_title
        },
    )
    WyshCareCard(modifier = modifier.testTag(CONNECTION_STATUS_CARD_TEST_TAG)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WyshCareTheme.spacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(WyshCareIcons.Bluetooth),
                    contentDescription = null,
                    // Status colour for active states; a legible neutral when disconnected.
                    tint = if (state == ConnectionState.Disconnected) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        connectionColor(state)
                    },
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(WyshCareTheme.spacing.xs)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                StatusPill(label = connectionLabel(state), dotColor = connectionColor(state))
            }
        }
        if (state == ConnectionState.Disconnected) {
            Text(
                text = stringResource(R.string.ui_connection_disconnected_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = WyshCareTheme.spacing.md),
            )
        }
        if (onManageDevices != null) {
            OutlinedButton(onClick = onManageDevices, modifier = Modifier.padding(top = WyshCareTheme.spacing.md)) {
                Text(stringResource(R.string.ui_manage_devices))
            }
        }
    }
}
