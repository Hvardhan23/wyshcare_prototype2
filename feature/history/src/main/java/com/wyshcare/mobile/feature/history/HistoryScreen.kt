package com.wyshcare.mobile.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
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
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalType
import com.wyshcare.mobile.core.ui.ReadingListItem
import com.wyshcare.mobile.core.ui.ReadingTimeFormatter
import com.wyshcare.mobile.core.ui.labelRes
import com.wyshcare.mobile.core.ui.shortLabelRes
import java.time.ZoneId
import java.util.Locale

@Composable
internal fun HistoryRoute(viewModel: HistoryViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    HistoryScreen(
        uiState = uiState,
        filter = filter,
        onFilterSelected = viewModel::selectFilter,
        onRetry = viewModel::retry,
    )
}

@Composable
internal fun HistoryScreen(
    uiState: HistoryUiState,
    filter: VitalType?,
    onFilterSelected: (VitalType?) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    zone: ZoneId = ZoneId.systemDefault(),
) {
    val spacing = WyshCareTheme.spacing
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

    ResponsiveContent(modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = spacing.screenHorizontal, end = spacing.screenHorizontal, bottom = spacing.xxl),
        ) {
            item {
                ScreenHeader(
                    title = stringResource(R.string.history_title),
                    subtitle = stringResource(R.string.history_subtitle),
                )
            }
            item { FilterRow(selected = filter, onSelected = onFilterSelected) }

            when (uiState) {
                HistoryUiState.Loading -> item { LoadingState() }
                HistoryUiState.Error -> item {
                    ErrorState(
                        title = stringResource(R.string.history_error_title),
                        message = stringResource(R.string.history_error_message),
                        onRetry = onRetry,
                    )
                }
                is HistoryUiState.Success -> if (uiState.readings.isEmpty()) {
                    item {
                        EmptyState(
                            icon = WyshCareIcons.History,
                            title = if (filter == null) {
                                stringResource(R.string.history_empty_title)
                            } else {
                                stringResource(R.string.history_empty_filtered_title, stringResource(filter.labelRes).lowercase(locale))
                            },
                            message = stringResource(R.string.history_empty_message),
                        )
                    }
                } else {
                    val groups = groupByDay(uiState.readings, zone)
                    groups.forEach { group ->
                        item(key = "day-${group.day}") {
                            SectionHeader(ReadingTimeFormatter.date(group.day, locale))
                        }
                        item(key = "card-${group.day}") {
                            WyshCareCard(contentPadding = PaddingValues(horizontal = spacing.lg)) {
                                group.readings.forEachIndexed { index, reading ->
                                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    ReadingListItem(reading = reading, temperatureUnit = uiState.temperatureUnit, zone = zone)
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            stringResource(R.string.history_analytics_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = spacing.lg),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(selected: VitalType?, onSelected: (VitalType?) -> Unit) {
    val options = remember { listOf<VitalType?>(null) + VitalType.entries }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(WyshCareTheme.spacing.sm)) {
        items(options, key = { it?.name ?: "ALL" }) { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelected(option) },
                label = {
                    Text(stringResource(option?.shortLabelRes ?: R.string.history_filter_all))
                },
            )
        }
    }
}

@Preview(widthDp = 400, heightDp = 700)
@Composable
private fun HistoryEmptyPreview() {
    WyshCareTheme {
        HistoryScreen(
            uiState = HistoryUiState.Success(emptyList(), TemperatureUnit.CELSIUS),
            filter = null,
            onFilterSelected = {},
            onRetry = {},
        )
    }
}
