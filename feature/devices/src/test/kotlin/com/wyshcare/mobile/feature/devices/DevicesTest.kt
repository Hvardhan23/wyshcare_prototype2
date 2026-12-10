package com.wyshcare.mobile.feature.devices

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.cash.turbine.test
import com.wyshcare.mobile.core.designsystem.component.EMPTY_STATE_TEST_TAG
import com.wyshcare.mobile.core.designsystem.theme.WyshCareTheme
import com.wyshcare.mobile.core.domain.usecase.ForgetDeviceUseCase
import com.wyshcare.mobile.core.domain.usecase.ObserveDevicesUseCase
import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.Device
import com.wyshcare.mobile.core.testing.FakeConnectionRepository
import com.wyshcare.mobile.core.testing.FakeDeviceRepository
import com.wyshcare.mobile.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-w400dp-h2000dp")
class DevicesTest {

    @get:Rule(order = 0)
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private val devices = FakeDeviceRepository()
    private val connection = FakeConnectionRepository()
    private val pairedAt = Instant.parse("2026-12-01T10:00:00Z")

    private fun viewModel() = DevicesViewModel(ObserveDevicesUseCase(devices, connection), ForgetDeviceUseCase(devices))

    @Test
    fun viewModelListsDevicesAndForgetsThem() = runTest {
        devices.savePairedDevice(Device("d1", "Watch A", pairedAt))
        val vm = viewModel()
        vm.uiState.test {
            assertEquals(listOf("d1"), (awaitItem() as DevicesUiState.Success).devices.map { it.id })
            vm.forget("d1")
            assertTrue((awaitItem() as DevicesUiState.Success).devices.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun viewModelShowsErrorWhenLoadingFails() = runTest {
        devices.failWith(IllegalStateException("db"))
        viewModel().uiState.test {
            assertEquals(DevicesUiState.Error, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun show(state: DevicesUiState, onForget: (String) -> Unit = {}) {
        composeRule.setContent {
            WyshCareTheme {
                DevicesScreen(
                    uiState = state,
                    forgetFailed = false,
                    onForget = onForget,
                    onDismissForgetError = {},
                    onRetry = {},
                )
            }
        }
    }

    @Test
    fun emptyStateAndPairingIsNotYetAvailable() {
        show(DevicesUiState.Success(emptyList(), ConnectionState.Disconnected))
        composeRule.onNodeWithTag(EMPTY_STATE_TEST_TAG).assertExists()
        composeRule.onNodeWithText("No paired watches").assertExists()
        composeRule.onNodeWithTag(PAIR_BUTTON_TEST_TAG).assertIsNotEnabled()
    }

    @Test
    fun forgettingAsksForConfirmation() {
        var forgotten: String? = null
        show(
            DevicesUiState.Success(listOf(Device("d1", "Watch A", pairedAt)), ConnectionState.Disconnected),
            onForget = { forgotten = it },
        )
        composeRule.onNodeWithContentDescription("Forget Watch A").performClick()
        assertEquals("nothing forgotten before confirming", null, forgotten)
        composeRule.onNodeWithText("Forget this watch?").assertExists()
        composeRule.onNodeWithText("Forget").performClick()
        assertEquals("d1", forgotten)
    }
}
