package com.wyshcare.mobile.feature.dashboard

import app.cash.turbine.test
import com.wyshcare.mobile.core.domain.usecase.ObserveDashboardUseCase
import com.wyshcare.mobile.core.model.ConnectionState
import com.wyshcare.mobile.core.model.ReadingSource
import com.wyshcare.mobile.core.model.VitalReading
import com.wyshcare.mobile.core.model.VitalType
import com.wyshcare.mobile.core.testing.FakeConnectionRepository
import com.wyshcare.mobile.core.testing.FakeUserPreferencesRepository
import com.wyshcare.mobile.core.testing.FakeVitalReadingRepository
import com.wyshcare.mobile.core.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val connection = FakeConnectionRepository()
    private val readings = FakeVitalReadingRepository()
    private val prefs = FakeUserPreferencesRepository()

    private fun viewModel() = DashboardViewModel(ObserveDashboardUseCase(connection, readings, prefs))

    @Test
    fun `without readings the dashboard is disconnected and empty`() = runTest {
        viewModel().uiState.test {
            val state = awaitItem() as DashboardUiState.Success
            assertEquals(ConnectionState.Disconnected, state.connectionState)
            assertTrue("no values may be invented", state.latestReadings.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `simulated latest reading stays marked as simulated`() = runTest {
        readings.addReadings(listOf(VitalReading(VitalType.SPO2, 97.0, Instant.now(), ReadingSource.Simulated)))
        viewModel().uiState.test {
            val state = awaitItem() as DashboardUiState.Success
            assertTrue(state.latestReadings.getValue(VitalType.SPO2).isSimulated)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `display name from preferences is exposed`() = runTest {
        prefs.setDisplayName("Asha")
        viewModel().uiState.test {
            assertEquals("Asha", (awaitItem() as DashboardUiState.Success).displayName)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `load failure shows error and retry recovers`() = runTest {
        readings.failWith(IllegalStateException("db"))
        val vm = viewModel()
        vm.uiState.test {
            assertEquals(DashboardUiState.Error, awaitItem())
            readings.failWith(null)
            vm.retry()
            var item = awaitItem()
            if (item == DashboardUiState.Loading) item = awaitItem()
            assertTrue(item is DashboardUiState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
