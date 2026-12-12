package com.rooted.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.core.base.UiState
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
    val waterGoalGlasses: Int = 8
) : UiState

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.themeMode,
        settingsRepository.proteinGoalGrams,
        settingsRepository.waterGoalGlasses
    ) { mode, proteinGoal, waterGoal ->
        SettingsUiState(
            themeMode = mode,
            proteinGoalGrams = proteinGoal,
            waterGoalGlasses = waterGoal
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
