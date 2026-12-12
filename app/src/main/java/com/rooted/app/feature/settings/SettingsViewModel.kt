package com.rooted.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.core.base.UiState
import com.rooted.app.domain.model.LockTimeout
import com.rooted.app.domain.model.ThemeMode
import com.rooted.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.System,
    val proteinGoalGrams: Int = 100,
    val waterGoalGlasses: Int = 8,
    val appLockEnabled: Boolean = false,
    val lockTimeout: LockTimeout = LockTimeout.Immediate,
    val hideInRecents: Boolean = false
) : UiState

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.themeMode,
        settingsRepository.proteinGoalGrams,
        settingsRepository.waterGoalGlasses
    ) { mode, proteinGoal, waterGoal ->
        Triple(mode, proteinGoal, waterGoal)
    }.combine(
        combine(
            settingsRepository.appLockEnabled,
            settingsRepository.lockTimeout,
            settingsRepository.hideInRecents
        ) { appLock, timeout, hide ->
            Triple(appLock, timeout, hide)
        }
    ) { (mode, proteinGoal, waterGoal), (appLock, timeout, hide) ->
        SettingsUiState(
            themeMode = mode,
            proteinGoalGrams = proteinGoal,
            waterGoalGlasses = waterGoal,
            appLockEnabled = appLock,
            lockTimeout = timeout,
            hideInRecents = hide
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setProteinGoal(grams: Int) {
        viewModelScope.launch {
            settingsRepository.setProteinGoal(grams)
        }
    }

    fun setWaterGoal(glasses: Int) {
        viewModelScope.launch {
            settingsRepository.setWaterGoal(glasses)
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAppLockEnabled(enabled)
        }
    }

    fun setLockTimeout(timeout: LockTimeout) {
        viewModelScope.launch {
            settingsRepository.setLockTimeout(timeout)
        }
    }

    fun setHideInRecents(hide: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHideInRecents(hide)
        }
    }

    companion object {
        fun provideFactory(settingsRepository: SettingsRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(settingsRepository) as T
                }
            }
    }
}
