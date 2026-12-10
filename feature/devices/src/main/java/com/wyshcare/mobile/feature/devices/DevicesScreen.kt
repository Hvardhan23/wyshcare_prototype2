package com.wyshcare.mobile.feature.devices

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wyshcare.mobile.core.designsystem.component.EmptyState
import com.wyshcare.mobile.core.designsystem.component.ErrorState
import com.wyshcare.mobile.core.designsystem.component.LoadingState
import com.wyshcare.mobile.core.designsystem.component.ResponsiveContent
import com.wyshcare.mobile.core.designsystem.component.ScreenHeader
import com.wyshcare.mobile.core.designsystem.component.SectionHeader
import com.wyshcare.mobile.core.designsystem.component.WyshCareCard
import com.wyshcare.mobile.core.designsystem.icon.WyshCareIcons
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.Device
import com.wyshcare.mobile.core.ui.ConnectionStatusCard
import com.wyshcare.mobile.core.ui.recordedAtLabel
import java.time.Instant

const val PAIR_BUTTON_TEST_TAG = "pair_button"

@Composable
internal fun DevicesRoute(viewModel: DevicesViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val forgetFailed by viewModel.forgetFailed.collectAsStateWithLifecycle()
    DevicesScreen(
        uiState = uiState,
        forgetFailed = forgetFailed,
        onForget = viewModel::forget,
        onDismissForgetError = viewModel::dismissForgetError,
        onRetry = viewModel::retry,
    )
}

@Composable
internal fun DevicesScreen(
    uiState: DevicesUiState,
    forgetFailed: Boolean,
    onForget: (String) -> Unit,
    onDismissForgetError: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = WyshCareTheme.spacing
    var pendingForget by rememberSaveable { mutableStateOf<String?>(null) }

    ResponsiveContent(modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = spacing.screenHorizontal, end = spacing.screenHorizontal, bottom = spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            item {
                ScreenHeader(
                    title = stringResource(R.string.devices_title),
                    subtitle = stringResource(R.string.devices_subtitle),
                )
            }
            when (uiState) {
                DevicesUiState.Loading -> item { LoadingState() }
                DevicesUiState.Error -> item {
                    ErrorState(
                        title = stringResource(R.string.devices_error_title),
                        message = stringResource(R.string.devices_error_message),
                        onRetry = onRetry,
                    )
                }
                is DevicesUiState.Success -> {
                    item { ConnectionStatusCard(state = uiState.connectionState) }
                    if (forgetFailed) item { ForgetFailedBanner(onDismissForgetError) }
                    item { SectionHeader(stringResource(R.string.devices_paired_section)) }
                    if (uiState.devices.isEmpty()) {
                        item {
                            EmptyState(
                                icon = WyshCareIcons.Watch,
                                title = stringResource(R.string.devices_empty_title),
                                message = stringResource(R.string.devices_empty_message),
                            )
                        }
                    } else {
                        items(uiState.devices, key = { it.id }) { device ->
                            DeviceCard(device = device, onForget = { pendingForget = device.id })
                        }
                    }
                    item { PairSection() }
                }
            }
        }
    }

    val deviceToForget = (uiState as? DevicesUiState.Success)?.devices?.firstOrNull { it.id == pendingForget }
    if (deviceToForget != null) {
        AlertDialog(
            onDismissRequest = { pendingForget = null },
            title = { Text(stringResource(R.string.devices_forget_dialog_title)) },
            text = { Text(stringResource(R.string.devices_forget_dialog_message, deviceToForget.name)) },
            confirmButton = {
                TextButton(onClick = {
                    onForget(deviceToForget.id)
                    pendingForget = null
                }) { Text(stringResource(R.string.devices_forget_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingForget = null }) { Text(stringResource(R.string.devices_cancel)) }
            },
        )
    }
}

@Composable
private fun DeviceCard(device: Device, onForget: () -> Unit) {
    WyshCareCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WyshCareTheme.spacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(WyshCareIcons.Watch),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(device.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    stringResource(R.string.devices_paired_on, recordedAtLabel(device.pairedAt)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    device.lastConnectedAt?.let { stringResource(R.string.devices_last_connected, recordedAtLabel(it)) }
                        ?: stringResource(R.string.devices_never_connected),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onForget) {
                Icon(
                    painterResource(WyshCareIcons.Delete),
                    contentDescription = stringResource(R.string.devices_forget, device.name),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PairSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = WyshCareTheme.spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WyshCareTheme.spacing.sm),
    ) {
        // Disabled until BLE pairing exists (Phase 2). Shown so the capability is discoverable.
        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier.testTag(PAIR_BUTTON_TEST_TAG),
        ) {
            Icon(painterResource(WyshCareIcons.Add), contentDescription = null, modifier = Modifier.size(18.dp))
            Text(stringResource(R.string.devices_pair_button), modifier = Modifier.padding(start = WyshCareTheme.spacing.sm))
        }
        Text(
            stringResource(R.string.devices_pair_unavailable),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ForgetFailedBanner(onDismiss: () -> Unit) {
    WyshCareCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
        Text(
            stringResource(R.string.devices_forget_failed),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
        TextButton(onClick = onDismiss) { Text(stringResource(R.string.devices_dismiss)) }
    }
}

@Preview(widthDp = 400, heightDp = 800)
@Composable
private fun DevicesPreview() {
    WyshCareTheme {
        DevicesScreen(
            uiState = DevicesUiState.Success(
                devices = listOf(Device("d1", "WyshCare Watch", Instant.now())),
                connectionState = ConnectionState.Disconnected,
            ),
            forgetFailed = false,
            onForget = {},
            onDismissForgetError = {},
            onRetry = {},
        )
    }
}
