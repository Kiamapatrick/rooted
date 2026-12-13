package com.rooted.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.repository.JournalRepository
import com.rooted.app.domain.repository.NutritionRepository
import com.rooted.app.domain.repository.WorkoutRepository
import com.rooted.app.domain.util.ClockProvider
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class HomeTodayState(
    val today: LocalDate = LocalDate.now(),
    val breakfast: Int = 0,
    val lunch: Int = 0,
    val dinner: Int = 0,
    val workoutStatus: DayStatus? = null,
    val wroteToday: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeTodayViewModel(
    private val nutritionRepository: NutritionRepository,
    private val workoutRepository: WorkoutRepository,
    private val journalRepository: JournalRepository,
    private val clockProvider: ClockProvider
) : ViewModel() {

    private val currentDate = MutableStateFlow(clockProvider.today())

    val state: StateFlow<HomeTodayState> = currentDate.flatMapLatest { today ->
        val epoch = today.toEpochDay()
        combine(
            nutritionRepository.observeDay(epoch),
            workoutRepository.observeDays(epoch, epoch),
            journalRepository.observeAll()
        ) { meals, workouts, entries ->
            HomeTodayState(
                today = today,
                breakfast = meals?.breakfast ?: 0,
                lunch = meals?.lunch ?: 0,
                dinner = meals?.dinner ?: 0,
                workoutStatus = workouts.firstOrNull()?.status,
                wroteToday = entries.any { it.dateEpochDay == epoch }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeTodayState())

    fun refresh() {
        currentDate.value = clockProvider.today()
    }

    companion object {
        fun provideFactory(
            nutritionRepository: NutritionRepository,
            workoutRepository: WorkoutRepository,
            journalRepository: JournalRepository,
            clockProvider: ClockProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeTodayViewModel(
                nutritionRepository, workoutRepository, journalRepository, clockProvider
            ) as T
        }
    }
}