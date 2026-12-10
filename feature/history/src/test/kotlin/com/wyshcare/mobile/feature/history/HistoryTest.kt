package com.wyshcare.mobile.feature.history

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.cash.turbine.test
import com.wyshcare.mobile.core.designsystem.component.EMPTY_STATE_TEST_TAG
import com.wyshcare.mobile.core.designsystem.component.SIMULATED_BADGE_TEST_TAG
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.domain.usecase.ObserveReadingHistoryUseCase
import com.wyshcare.mobile.core.model.ReadingSource
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import com.wyshcare.mobile.core.testing.FakeUserPreferencesRepository
import com.wyshcare.mobile.core.testing.FakeVitalReadingRepository
import com.wyshcare.mobile.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-w400dp-h2000dp")
class HistoryTest {

    @get:Rule(order = 0)
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private val readings = FakeVitalReadingRepository()
    private val prefs = FakeUserPreferencesRepository()

    private fun reading(type: VitalType, value: Double, at: String, source: ReadingSource = ReadingSource.Sensor("w1")) =
        VitalReading(type, value, Instant.parse(at), source)

    @Test
    fun filterLimitsReadingsToSelectedType() = runTest {
        readings.addReadings(
            listOf(
                reading(VitalType.HEART_RATE, 70.0, "2026-12-10T10:00:00Z"),
                reading(VitalType.SPO2, 97.0, "2026-12-10T11:00:00Z"),
            ),
        )
        val vm = HistoryViewModel(ObserveReadingHistoryUseCase(readings, prefs))
        vm.uiState.test {
            assertEquals(2, (awaitItem() as HistoryUiState.Success).readings.size)
            vm.selectFilter(VitalType.SPO2)
            var item = awaitItem()
            if (item == HistoryUiState.Loading) item = awaitItem()
            assertEquals(listOf(VitalType.SPO2), (item as HistoryUiState.Success).readings.map { it.type })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun readingsAreGroupedByLocalDayNewestFirst() {
        val groups = groupByDay(
            listOf(
                reading(VitalType.HEART_RATE, 70.0, "2026-12-10T10:00:00Z"),
                reading(VitalType.HEART_RATE, 71.0, "2026-12-10T08:00:00Z"),
                reading(VitalType.HEART_RATE, 72.0, "2026-12-09T23:30:00Z"),
            ),
            ZoneOffset.UTC,
        )
        assertEquals(listOf(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 9)), groups.map { it.day })
        assertEquals(listOf(70.0, 71.0), groups.first().readings.map { it.value })
    }

    private fun show(state: HistoryUiState, filter: VitalType? = null, onFilter: (VitalType?) -> Unit = {}) {
        composeRule.setContent {
            WyshCareTheme {
                HistoryScreen(uiState = state, filter = filter, onFilterSelected = onFilter, onRetry = {}, zone = ZoneOffset.UTC)
            }
        }
    }

    @Test
    fun emptyHistoryExplainsWhereReadingsComeFrom() {
        show(HistoryUiState.Success(emptyList(), TemperatureUnit.CELSIUS))
        composeRule.onNodeWithTag(EMPTY_STATE_TEST_TAG).assertExists()
        composeRule.onNodeWithText("No readings yet").assertExists()
    }

    @Test
    fun onlySimulatedRowsCarryTheBadge() {
        show(
            HistoryUiState.Success(
                listOf(
                    reading(VitalType.HEART_RATE, 70.0, "2026-12-10T10:00:00Z", ReadingSource.Simulated),
                    reading(VitalType.HEART_RATE, 71.0, "2026-12-10T09:00:00Z"),
                ),
                TemperatureUnit.CELSIUS,
            ),
        )
        composeRule.onAllNodesWithTag(SIMULATED_BADGE_TEST_TAG, useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun selectingAFilterChipReportsTheType() {
        var selected: VitalType? = null
        show(HistoryUiState.Success(emptyList(), TemperatureUnit.CELSIUS), onFilter = { selected = it })
        composeRule.onNodeWithText("SpO₂").performClick()
        assertEquals(VitalType.SPO2, selected)
    }
}
