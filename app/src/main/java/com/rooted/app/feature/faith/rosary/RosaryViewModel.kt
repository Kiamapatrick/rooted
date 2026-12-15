package com.rooted.app.feature.faith.rosary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rooted.app.core.base.UiState
import com.rooted.app.domain.util.ClockProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RosaryUiState(
    val selectedType: MysteryType,
    val mysterySet: MysterySet,
    val includeFatima: Boolean = true,
    val steps: List<PrayerStep>,
    val currentStepIndex: Int = 0,
    val completedBeadIds: Set<BeadId> = emptySet(),
    val showRestartDialog: Boolean = false
) : UiState {
    val currentStep: PrayerStep
        get() = steps.getOrElse(currentStepIndex) { steps.first() }

    val isCompleted: Boolean
        get() = currentStepIndex >= steps.lastIndex
}

class RosaryViewModel(
    clockProvider: ClockProvider
) : ViewModel() {

    private val defaultType = RosaryMysteries.suggestedMysteryType(clockProvider.today().dayOfWeek)
    private val _uiState = MutableStateFlow(buildState(defaultType, true, 0, false))
    val uiState: StateFlow<RosaryUiState> = _uiState.asStateFlow()

    fun selectMysteryType(type: MysteryType) {
        _uiState.update { currentState ->
            buildState(
                selectedType = type,
                includeFatima = currentState.includeFatima,
                currentStepIndex = 0,
                showRestartDialog = false
            )
        }
    }

    fun toggleFatima(enabled: Boolean) {
        _uiState.update { currentState ->
            val currentPrayer = currentState.currentStep
            val newSteps = RosarySequenceBuilder.buildSequence(currentState.mysterySet, enabled)

            val targetPrayer = if (!enabled && currentPrayer.isOptional) {
                currentState.steps.getOrNull(currentState.currentStepIndex + 1)
            } else {
                currentPrayer
            }

            val newIndex = if (targetPrayer != null) {
                val matchedIndex = newSteps.indexOfFirst { step ->
                    step.category == targetPrayer.category &&
                        step.decadeNumber == targetPrayer.decadeNumber &&
                        step.title == targetPrayer.title &&
                        step.repetitionIndex == targetPrayer.repetitionIndex
                }
                if (matchedIndex >= 0) matchedIndex else currentState.currentStepIndex.coerceAtMost(newSteps.lastIndex)
            } else {
                currentState.currentStepIndex.coerceAtMost(newSteps.lastIndex)
            }

            val completed = newSteps.take(newIndex).map { it.beadId }.toSet()
            currentState.copy(
                includeFatima = enabled,
                steps = newSteps,
                currentStepIndex = newIndex,
                completedBeadIds = completed
            )
        }
    }

    fun nextStep() {
        _uiState.update { currentState ->
            if (currentState.currentStepIndex < currentState.steps.lastIndex) {
                val nextIndex = currentState.currentStepIndex + 1
                val completed = currentState.steps.take(nextIndex).map { it.beadId }.toSet()
                currentState.copy(
                    currentStepIndex = nextIndex,
                    completedBeadIds = completed
                )
            } else {
                currentState
            }
        }
    }

    fun previousStep() {
        _uiState.update { currentState ->
            if (currentState.currentStepIndex > 0) {
                val prevIndex = currentState.currentStepIndex - 1
                val completed = currentState.steps.take(prevIndex).map { it.beadId }.toSet()
                currentState.copy(
                    currentStepIndex = prevIndex,
                    completedBeadIds = completed
                )
            } else {
                currentState
            }
        }
    }

    fun restart() {
        _uiState.update { currentState ->
            buildState(
                selectedType = currentState.selectedType,
                includeFatima = currentState.includeFatima,
                currentStepIndex = 0,
                showRestartDialog = false
            )
        }
    }

    fun setShowRestartDialog(show: Boolean) {
        _uiState.update { it.copy(showRestartDialog = show) }
    }

    private fun buildState(
        selectedType: MysteryType,
        includeFatima: Boolean,
        currentStepIndex: Int,
        showRestartDialog: Boolean
    ): RosaryUiState {
        val mysterySet = RosaryMysteries.forType(selectedType)
        val steps = RosarySequenceBuilder.buildSequence(mysterySet, includeFatima)
        val completed = steps.take(currentStepIndex).map { it.beadId }.toSet()
        return RosaryUiState(
            selectedType = selectedType,
            mysterySet = mysterySet,
            includeFatima = includeFatima,
            steps = steps,
            currentStepIndex = currentStepIndex,
            completedBeadIds = completed,
            showRestartDialog = showRestartDialog
        )
    }

    companion object {
        fun provideFactory(clockProvider: ClockProvider): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RosaryViewModel(clockProvider) as T
                }
            }
    }
}
