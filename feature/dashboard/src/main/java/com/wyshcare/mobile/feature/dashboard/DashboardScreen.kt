package com.wyshcare.mobile.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wyshcare.mobile.core.designsystem.component.ErrorState
import com.wyshcare.mobile.core.designsystem.component.LoadingState
import com.wyshcare.mobile.core.designsystem.component.ResponsiveContent
import com.wyshcare.mobile.core.designsystem.component.ScreenHeader
import com.wyshcare.mobile.core.designsystem.component.SectionHeader
import com.wyshcare.mobile.core.designsystem.component.WyshCareCard
import com.wyshcare.mobile.core.designsystem.icon.WyshCareIcons
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalType
import com.wyshcare.mobile.core.ui.ConnectionStatusCard
import com.wyshcare.mobile.core.ui.MetricCard

@Composable
internal fun DashboardRoute(
    onManageDevices: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DashboardScreen(uiState = uiState, onManageDevices = onManageDevices, onRetry = viewModel::retry)
}

@Composable
internal fun DashboardScreen(
    uiState: DashboardUiState,
    onManageDevices: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = WyshCareTheme.spacing
    ResponsiveContent(modifier) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = spacing.screenHorizontal, end = spacing.screenHorizontal, bottom = spacing.xxl),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            fullWidth {
                val name = (uiState as? DashboardUiState.Success)?.displayName.orEmpty()
                ScreenHeader(
                    title = stringResource(R.string.dashboard_title),
                    subtitle = if (name.isNotBlank()) {
                        stringResource(R.string.dashboard_greeting_named, name)
                    } else {
                        stringResource(R.string.dashboard_greeting)
                    },
                )
            }
            when (uiState) {
                DashboardUiState.Loading -> fullWidth { LoadingState() }
                DashboardUiState.Error -> fullWidth {
                    ErrorState(
                        title = stringResource(R.string.dashboard_error_title),
                        message = stringResource(R.string.dashboard_error_message),
                        onRetry = onRetry,
                    )
                }
                is DashboardUiState.Success -> {
                    fullWidth {
                        ConnectionStatusCard(
                            state = uiState.connectionState,
                            onManageDevices = onManageDevices.takeIf { uiState.connectionState == ConnectionState.Disconnected },
                        )
                    }
                    fullWidth { SectionHeader(stringResource(R.string.dashboard_latest_readings)) }
                    items(VitalType.entries, key = { it.name }) { type ->
                        MetricCard(
                            type = type,
                            reading = uiState.latestReadings[type],
                            temperatureUnit = uiState.temperatureUnit,
                        )
                    }
                    fullWidth { AboutReadingsCard(Modifier.padding(top = spacing.sm)) }
                }
            }
        }
    }
}

@Composable
private fun AboutReadingsCard(modifier: Modifier = Modifier) {
    WyshCareCard(modifier = modifier, containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WyshCareTheme.spacing.sm),
        ) {
            Icon(
                painterResource(WyshCareIcons.Info),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Text(
                stringResource(R.string.dashboard_about_readings_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = stringResource(R.string.dashboard_about_readings_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = WyshCareTheme.spacing.sm),
        )
    }
}

private fun LazyGridScope.fullWidth(content: @Composable () -> Unit) =
    item(span = { GridItemSpan(maxLineSpan) }) { content() }

@Preview(widthDp = 400, heightDp = 900)
@Composable
private fun DashboardDisconnectedPreview() {
    WyshCareTheme {
        DashboardScreen(
            uiState = DashboardUiState.Success(
                displayName = "",
                connectionState = ConnectionState.Disconnected,
                latestReadings = emptyMap(),
                temperatureUnit = TemperatureUnit.CELSIUS,
            ),
            onManageDevices = {},
            onRetry = {},
        )
    }
}
