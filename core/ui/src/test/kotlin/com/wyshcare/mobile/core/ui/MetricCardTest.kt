package com.wyshcare.mobile.core.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertContentDescriptionContains
import com.wyshcare.mobile.core.designsystem.component.SIMULATED_BADGE_TEST_TAG
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.model.ReadingSource
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en")
class MetricCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun setCard(reading: VitalReading?, type: VitalType = VitalType.HEART_RATE) {
        composeRule.setContent {
            WyshCareTheme {
                MetricCard(type = type, reading = reading, temperatureUnit = TemperatureUnit.CELSIUS)
            }
        }
    }

    @Test
    fun `card without a reading says so and shows no value`() {
        setCard(reading = null)
        composeRule.onNodeWithContentDescription("Heart rate: no reading yet").assertExists()
        composeRule.onAllNodesWithTag(SIMULATED_BADGE_TEST_TAG, useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun `simulated reading is labelled as simulated`() {
        setCard(VitalReading(VitalType.HEART_RATE, 64.0, Instant.now(), ReadingSource.Simulated))
        composeRule.onAllNodesWithTag(SIMULATED_BADGE_TEST_TAG, useUnmergedTree = true).assertCountEquals(1)
        composeRule.onNodeWithTag(metricCardTestTag(VitalType.HEART_RATE))
            .assertContentDescriptionContains("simulated value", substring = true)
    }

    @Test
    fun `sensor reading is not labelled as simulated`() {
        setCard(VitalReading(VitalType.HEART_RATE, 64.0, Instant.now(), ReadingSource.Sensor("watch-1")))
        composeRule.onAllNodesWithTag(SIMULATED_BADGE_TEST_TAG, useUnmergedTree = true).assertCountEquals(0)
        composeRule.onNodeWithTag(metricCardTestTag(VitalType.HEART_RATE))
            .assertContentDescriptionContains("Heart rate: 64 bpm", substring = true)
    }
}
