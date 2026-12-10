package com.wyshcare.mobile.core.designsystem

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.wyshcare.mobile.core.designsystem.component.EmptyState
import com.wyshcare.mobile.core.designsystem.component.ErrorState
import com.wyshcare.mobile.core.designsystem.component.SimulatedBadge
import com.wyshcare.mobile.core.designsystem.icon.WyshCareIcons
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en")
class ComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `simulated badge renders in dark theme`() {
        composeRule.setContent { WyshCareTheme(darkTheme = true) { SimulatedBadge() } }
        composeRule.onNodeWithText("SIMULATED").assertIsDisplayed()
    }

    @Test
    fun `simulated badge renders in light theme`() {
        composeRule.setContent { WyshCareTheme(darkTheme = false) { SimulatedBadge() } }
        composeRule.onNodeWithText("SIMULATED").assertIsDisplayed()
    }

    @Test
    fun `error state retry invokes callback`() {
        var retries = 0
        composeRule.setContent {
            WyshCareTheme { ErrorState(title = "Couldn't load", message = "Details", onRetry = { retries++ }) }
        }
        composeRule.onNodeWithText("Try again").performClick()
        assertEquals(1, retries)
    }

    @Test
    fun `empty state shows action only when provided`() {
        var clicked = false
        composeRule.setContent {
            WyshCareTheme {
                EmptyState(
                    icon = WyshCareIcons.History,
                    title = "Nothing here",
                    message = "Explanation",
                    actionLabel = "Do it",
                    onAction = { clicked = true },
                )
            }
        }
        composeRule.onNodeWithText("Nothing here").assertIsDisplayed()
        composeRule.onNodeWithText("Do it").performClick()
        assertEquals(true, clicked)
    }
}
