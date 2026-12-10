package com.wyshcare.mobile.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wyshcare.mobile.core.domain.usecase.DisplayNameResult
import com.wyshcare.mobile.core.domain.usecase.ObserveUserPreferencesUseCase
import com.wyshcare.mobile.core.domain.usecase.SetTemperatureUnitUseCase
import com.wyshcare.mobile.core.domain.usecase.SetThemeModeUseCase
import com.wyshcare.mobile.core.domain.usecase.UpdateDisplayNameUseCase
import com.wyshcare.mobile.core.model.TemperatureUnit
import com.wyshcare.mobile.core.model.ThemeMode
import com.wyshcare.mobile.core.model.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object Error : ProfileUiState
    data class Success(val preferences: UserPreferences) : ProfileUiState
}

/** State of the edit-name dialog. */
sealed interface NameEditState {
    data object Closed : NameEditState
    data class Editing(val tooLong: Boolean = false) : NameEditState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    observePreferences: ObserveUserPreferencesUseCase,
    private val updateDisplayName: UpdateDisplayNameUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setTemperatureUnit: SetTemperatureUnitUseCase,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<ProfileUiState> = retryTrigger
        .flatMapLatest {
            observePreferences()
                .map<_, ProfileUiState> { ProfileUiState.Success(it) }
                .onStart { emit(ProfileUiState.Loading) }
                .catch { error ->
                    Timber.e(error, "Preferences failed to load")
                    emit(ProfileUiState.Error)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState.Loading)

    private val _nameEdit = MutableStateFlow<NameEditState>(NameEditState.Closed)
    val nameEdit: StateFlow<NameEditState> = _nameEdit.asStateFlow()

    fun retry() = retryTrigger.update { it + 1 }

    fun startEditingName() {
        _nameEdit.value = NameEditState.Editing()
    }

    fun cancelEditingName() {
        _nameEdit.value = NameEditState.Closed
    }

    fun saveName(name: String) {
        viewModelScope.launch {
            _nameEdit.value = when (updateDisplayName(name)) {
                is DisplayNameResult.Saved -> NameEditState.Closed
                DisplayNameResult.TooLong -> NameEditState.Editing(tooLong = true)
            }
        }
    }

    fun selectTheme(mode: ThemeMode) {
        viewModelScope.launch { setThemeMode(mode) }
    }

    fun selectTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch { setTemperatureUnit(unit) }
    }
}
