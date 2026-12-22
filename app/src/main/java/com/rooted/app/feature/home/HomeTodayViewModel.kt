package com.rooted.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.repository.AcademicRepository
import com.rooted.app.domain.repository.JournalRepository
import com.rooted.app.domain.repository.NutritionRepository
import com.rooted.app.domain.repository.WorkoutRepository
import com.rooted.app.domain.util.AcademicSummary
import com.rooted.app.domain.util.AcademicSummaryCalculator
import com.rooted.app.domain.util.ClockProvider
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class HomeTodayState(
    val today: LocalDate = LocalDate.now(),
    val breakfast: Int = 0,
    val lunch: Int = 0,
    val dinner: Int = 0,
    val workoutStatus: DayStatus? = null,
    val wroteToday: Boolean = false,
    val academicSummary: AcademicSummary? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeTodayViewModel(
    private val nutritionRepository: NutritionRepository,
    private val workoutRepository: WorkoutRepository,
    private val journalRepository: JournalRepository,
    private val academicRepository: AcademicRepository,
    private val clockProvider: ClockProvider
) : ViewModel() {

    private val currentDate = MutableStateFlow(clockProvider.today())
    private val refreshTick = MutableStateFlow(0L)

    val state: StateFlow<HomeTodayState> = combine(currentDate, refreshTick) { today, _ ->
        today
    }.flatMapLatest { today ->
        val epoch = today.toEpochDay()
        combine(
            flow { emit(runCatching { academicRepository.plan() }.getOrNull()) },
            nutritionRepository.observeDay(epoch),
            workoutRepository.observeDays(epoch, epoch),
            journalRepository.observeAll(),
            academicRepository.observeChecks()
        ) { plan, meals, workouts, entries, checks ->
            val dayPlan = plan?.days?.find { it.date == today }
            val academicSummary = if (dayPlan != null) {
                AcademicSummaryCalculator.calculate(dayPlan.items, checks, LocalTime.now())
            } else {
                null
            }
            HomeTodayState(
                today = today,
                breakfast = meals?.breakfast ?: 0,
                lunch = meals?.lunch ?: 0,
                dinner = meals?.dinner ?: 0,
                workoutStatus = workouts.firstOrNull()?.status,
                wroteToday = entries.any { it.dateEpochDay == epoch },
                academicSummary = academicSummary
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeTodayState())

    fun refresh() {
        currentDate.value = clockProvider.today()
        refreshTick.value = clockProvider.nowMillis()
    }

    companion object {
        fun provideFactory(
            nutritionRepository: NutritionRepository,
            workoutRepository: WorkoutRepository,
            journalRepository: JournalRepository,
            academicRepository: AcademicRepository,
            clockProvider: ClockProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeTodayViewModel(
                nutritionRepository, workoutRepository, journalRepository, academicRepository, clockProvider
            ) as T
        }
    }
}
