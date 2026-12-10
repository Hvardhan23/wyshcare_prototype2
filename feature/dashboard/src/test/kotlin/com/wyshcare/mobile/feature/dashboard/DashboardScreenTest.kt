package com.wyshcare.mobile.feature.dashboard

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.wyshcare.mobile.core.designsystem.component.ERROR_STATE_TEST_TAG
import com.wyshcare.mobile.core.designsystem.component.LOADING_STATE_TEST_TAG
import com.wyshcare.mobile.core.designsystem.component.SIMULATED_BADGE_TEST_TAG
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.ReadingSource
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import com.wyshcare.mobile.core.ui.CONNECTION_STATUS_CARD_TEST_TAG
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-w400dp-h2000dp")
class DashboardScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun show(state: DashboardUiState, onManageDevices: () -> Unit = {}, onRetry: () -> Unit = {}) {
        composeRule.setContent {
            WyshCareTheme { DashboardScreen(uiState = state, onManageDevices = onManageDevices, onRetry = onRetry) }
        }
    }

    private fun success(readings: Map<VitalType, VitalReading> = emptyMap()) = DashboardUiState.Success(
        displayName = "",
        connectionState = ConnectionState.Disconnected,
        latestReadings = readings,
        temperatureUnit = TemperatureUnit.CELSIUS,
    )

    @Test
    fun disconnectedStateShowsNoWatchAndNoValues() {
        var manageClicks = 0
        show(success(), onManageDevices = { manageClicks++ })

        composeRule.onNodeWithTag(CONNECTION_STATUS_CARD_TEST_TAG).assertExists()
        composeRule.onNodeWithText("No watch connected").assertExists()
        composeRule.onAllNodesWithTag(SIMULATED_BADGE_TEST_TAG, useUnmergedTree = true).assertCountEquals(0)

        composeRule.onNodeWithText("Manage devices").performClick()
        assertEquals(1, manageClicks)
    }

    @Test
    fun everyCardSaysNoReadingYetWhenEmpty() {
        show(success())
        composeRule.onAllNodesWithText("No reading yet", useUnmergedTree = true).assertCountEquals(VitalType.entries.size)
    }

    @Test
    fun bloodPressureIsNeverOffered() {
        show(success())
        composeRule.onAllNodesWithText("Blood pressure", substring = true, ignoreCase = true, useUnmergedTree = true)
            .assertCountEquals(0)
    }

    @Test
    fun simulatedReadingIsBadged() {
        show(success(mapOf(VitalType.HEART_RATE to VitalReading(VitalType.HEART_RATE, 66.0, Instant.now(), ReadingSource.Simulated))))
        composeRule.onAllNodesWithTag(SIMULATED_BADGE_TEST_TAG, useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun loadingAndErrorStates() {
        var retries = 0
        show(DashboardUiState.Error, onRetry = { retries++ })
        composeRule.onNodeWithTag(ERROR_STATE_TEST_TAG).assertExists()
        composeRule.onNodeWithText("Try again").performClick()
        assertEquals(1, retries)
    }

    @Test
    fun loadingStateShowsIndicator() {
        show(DashboardUiState.Loading)
        composeRule.onNodeWithTag(LOADING_STATE_TEST_TAG).assertExists()
    }
}
