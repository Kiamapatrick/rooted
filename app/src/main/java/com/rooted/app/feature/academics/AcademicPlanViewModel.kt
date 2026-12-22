package com.rooted.app.feature.academics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.domain.model.AcademicUnit
import com.rooted.app.domain.model.Lab
import com.rooted.app.domain.model.OpenItem
import com.rooted.app.domain.model.Topic
import com.rooted.app.domain.repository.AcademicRepository
import com.rooted.app.domain.util.AcademicProgressCalculator
import com.rooted.app.domain.util.AcademicProgressSummary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AcademicPlanUiState(
    val units: List<AcademicUnit> = emptyList(),
    val topics: List<Topic> = emptyList(),
    val labs: List<Lab> = emptyList(),
    val openItems: List<OpenItem> = emptyList(),
    val checks: Map<String, Boolean> = emptyMap(),
    val progress: AcademicProgressSummary = AcademicProgressSummary(
        units = emptyList(),
        overallRead = com.rooted.app.domain.util.ProgressCount(0, 0),
        overallRecalled = com.rooted.app.domain.util.ProgressCount(0, 0),
        overallPractised = com.rooted.app.domain.util.ProgressCount(0, 0)
    )
)

class AcademicPlanViewModel(
    private val academicRepository: AcademicRepository
) : ViewModel() {

    val uiState: StateFlow<AcademicPlanUiState> = combine(
        flow { emit(runCatching { academicRepository.plan() }.getOrNull()) },
        academicRepository.observeChecks()
    ) { plan, checks ->
        val units = plan?.units.orEmpty()
        val topics = plan?.topics.orEmpty()
        AcademicPlanUiState(
            units = units,
            topics = topics,
            labs = plan?.labs.orEmpty(),
            openItems = plan?.openItems.orEmpty(),
            checks = checks,
            progress = AcademicProgressCalculator.calculate(units, topics, checks)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AcademicPlanUiState()
    )

    fun toggle(itemId: String, currentDone: Boolean) {
        viewModelScope.launch {
            academicRepository.setDone(itemId, !currentDone)
        }
    }

    companion object {
        fun provideFactory(
            academicRepository: AcademicRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AcademicPlanViewModel(academicRepository) as T
            }
        }
    }
}
