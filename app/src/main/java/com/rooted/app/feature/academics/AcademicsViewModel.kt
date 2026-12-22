package com.rooted.app.feature.academics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.domain.model.PlanDay
import com.rooted.app.domain.repository.AcademicRepository
import com.rooted.app.domain.util.ClockProvider
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AcademicsUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val minDate: LocalDate = LocalDate.of(2026, 12, 21),
    val maxDate: LocalDate = LocalDate.of(2027, 1, 17),
    val examsBegin: LocalDate = LocalDate.of(2027, 1, 18),
    val daysToExams: Long = 28,
    val isToday: Boolean = true,
    val dayPlan: PlanDay? = null,
    val checks: Map<String, Boolean> = emptyMap()
)

class AcademicsViewModel(
    private val academicRepository: AcademicRepository,
    private val clockProvider: ClockProvider
) : ViewModel() {

    private val selectedDate = MutableStateFlow<LocalDate?>(null)
    private val refreshTrigger = MutableStateFlow(0L)

    val uiState: StateFlow<AcademicsUiState> = combine(
        flow { emit(runCatching { academicRepository.plan() }.getOrNull()) },
        academicRepository.observeChecks(),
        selectedDate,
        refreshTrigger
    ) { plan, checks, userSelectedDate, _ ->
        val today = clockProvider.today()
        val minDate = plan?.days?.minOfOrNull { it.date } ?: LocalDate.of(2026, 12, 21)
        val maxDate = plan?.days?.maxOfOrNull { it.date } ?: LocalDate.of(2027, 1, 17)
        val examsBegin = plan?.examsBegin ?: LocalDate.of(2027, 1, 18)

        val activeDate = (userSelectedDate ?: today).let { date ->
            if (date < minDate) minDate else if (date > maxDate) maxDate else date
        }

        val daysToExams = ChronoUnit.DAYS.between(activeDate, examsBegin).coerceAtLeast(0)
        val dayPlan = plan?.days?.find { it.date == activeDate }

        AcademicsUiState(
            selectedDate = activeDate,
            minDate = minDate,
            maxDate = maxDate,
            examsBegin = examsBegin,
            daysToExams = daysToExams,
            isToday = (activeDate == today),
            dayPlan = dayPlan,
            checks = checks
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AcademicsUiState())

    fun selectPreviousDay() {
        val current = uiState.value.selectedDate
        if (current > uiState.value.minDate) {
            selectedDate.value = current.minusDays(1)
        }
    }

    fun selectNextDay() {
        val current = uiState.value.selectedDate
        if (current < uiState.value.maxDate) {
            selectedDate.value = current.plusDays(1)
        }
    }

    fun selectToday() {
        selectedDate.value = clockProvider.today()
    }

    fun toggleItem(itemId: String, currentDone: Boolean) {
        viewModelScope.launch {
            academicRepository.setDone(itemId, !currentDone)
        }
    }

    fun refresh() {
        refreshTrigger.value = System.currentTimeMillis()
    }

    companion object {
        fun provideFactory(
            academicRepository: AcademicRepository,
            clockProvider: ClockProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = AcademicsViewModel(
                academicRepository, clockProvider
            ) as T
        }
    }
}
