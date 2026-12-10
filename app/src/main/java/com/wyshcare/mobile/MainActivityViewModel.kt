package com.wyshcare.mobile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wyshcare.mobile.core.domain.usecase.ObserveUserPreferencesUseCase
import com.wyshcare.mobile.core.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    observePreferences: ObserveUserPreferencesUseCase,
) : ViewModel() {

    /** The selected theme; dark until preferences are loaded (dark-first). */
    val themeMode: StateFlow<ThemeMode> = observePreferences()
        .map { it.themeMode }
        .distinctUntilChanged()
        .catch { error ->
            Timber.e(error, "Theme preference unavailable; using dark theme")
            emitAll(flowOf(ThemeMode.DARK))
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.DARK)
}
