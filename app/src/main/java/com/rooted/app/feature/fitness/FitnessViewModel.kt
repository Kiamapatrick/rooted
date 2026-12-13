package com.rooted.app.feature.fitness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.model.SessionType
import com.rooted.app.domain.model.SetLog
import com.rooted.app.domain.model.WorkoutDay
import com.rooted.app.domain.model.WorkoutPlan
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
import kotlinx.coroutines.launch

data class FitnessUiState(
    val today: LocalDate,
    val isLoaded: Boolean = false,
    val session: SessionType = SessionType.REST,
    val todayStatus: DayStatus? = null,
    val sets: List<SetLog> = emptyList(),
    val week: List<Pair<LocalDate, DayStatus?>> = emptyList(),
    val daysShowedUp: Int = 0,
    val isComeback: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class FitnessViewModel(
    private val repository: WorkoutRepository,
    private val clockProvider: ClockProvider
) : ViewModel() {

    private val currentDate = MutableStateFlow(clockProvider.today())

    val uiState: StateFlow<FitnessUiState> = currentDate.flatMapLatest { today ->
        val todayEpoch = today.toEpochDay()
        combine(
            repository.observeDays(0L, todayEpoch),
            repository.observeSets(todayEpoch)
        ) { days, sets -> buildState(today, days, sets) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FitnessUiState(today = clockProvider.today())
    )

    private fun buildState(today: LocalDate, days: List<WorkoutDay>, sets: List<SetLog>): FitnessUiState {
        val byDate = days.associateBy { it.dateEpochDay }
        val todayDay = byDate[today.toEpochDay()]
        val session = if (todayDay?.status == DayStatus.TRAINED) {
            todayDay.session
        } else {
            WorkoutPlan.sessionFor(today.dayOfWeek)
        }
        return FitnessUiState(
            today = today,
            isLoaded = true,
            session = session,
            todayStatus = todayDay?.status,
            sets = sets,
            week = (6L downTo 0L).map { back ->
                val date = today.minusDays(back)
                date to byDate[date.toEpochDay()]?.status
            },
            daysShowedUp = days.size,
            isComeback = days.isNotEmpty() && todayDay == null &&
                byDate[today.toEpochDay() - 1] == null
        )
    }

    fun refresh() {
        currentDate.value = clockProvider.today()
    }

    fun logSet(exerciseId: String, setIndex: Int, reps: Int, session: SessionType) {
        val epochDay = currentDate.value.toEpochDay()
        viewModelScope.launch {
            repository.logSet(SetLog(epochDay, exerciseId, setIndex, reps), session)
        }
    }

    fun markRest() {
        val epochDay = currentDate.value.toEpochDay()
        viewModelScope.launch { repository.markRest(epochDay) }
    }

    companion object {
        fun provideFactory(
            repository: WorkoutRepository,
            clockProvider: ClockProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FitnessViewModel(repository, clockProvider) as T
        }
    }
}