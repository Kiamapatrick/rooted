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
    val selected: LocalDate = today,
    val isLoaded: Boolean = false,
    val session: SessionType = SessionType.REST,
    val status: DayStatus? = null,
    val sets: List<SetLog> = emptyList(),
    val week: List<Pair<LocalDate, DayStatus?>> = emptyList(),
    val daysShowedUp: Int = 0,
    val isComeback: Boolean = false,
    val sessionActive: Boolean = false,
    val sessionElapsedMillis: Long = 0L
)

@OptIn(ExperimentalCoroutinesApi::class)
class FitnessViewModel(
    private val repository: WorkoutRepository,
    private val clockProvider: ClockProvider
) : ViewModel() {

    private val currentDate = MutableStateFlow(clockProvider.today())
    private val selectedDate = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<FitnessUiState> =
        combine(currentDate, selectedDate) { today, selected -> today to (selected ?: today) }
            .flatMapLatest { (today, selected) ->
                combine(
                    repository.observeDays(0L, today.toEpochDay()),
                    repository.observeSets(selected.toEpochDay())
                ) { days, sets -> buildState(today, selected, days, sets) }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = FitnessUiState(today = clockProvider.today())
            )

    private fun buildState(
        today: LocalDate,
        selected: LocalDate,
        days: List<WorkoutDay>,
        sets: List<SetLog>
    ): FitnessUiState {
        val byDate = days.associateBy { it.dateEpochDay }
        val day = byDate[selected.toEpochDay()]
        val monday = today.minusDays(today.dayOfWeek.value - 1L)
        val sessionActive = day?.sessionActive ?: false
        val nowEpoch = clockProvider.nowMillis()
        val nowElapsed = clockProvider.elapsedRealtime()
        val sessionElapsedMillis = day?.elapsedMillis(nowEpoch, nowElapsed) ?: 0L
        return FitnessUiState(
            today = today,
            selected = selected,
            isLoaded = true,
            session = if (day?.status == DayStatus.TRAINED) {
                day.session
            } else {
                WorkoutPlan.sessionFor(selected.dayOfWeek)
            },
            status = day?.status,
            sets = sets,
            week = (0L..6L).map { offset ->
                val date = monday.plusDays(offset)
                date to byDate[date.toEpochDay()]?.status
            },
            daysShowedUp = days.count { it.status == DayStatus.TRAINED || it.status == DayStatus.RESTED },
            isComeback = days.isNotEmpty() && byDate[today.toEpochDay()] == null &&
                byDate[today.toEpochDay() - 1] == null,
            sessionActive = sessionActive,
            sessionElapsedMillis = if (sessionActive) sessionElapsedMillis else 0L
        )
    }

    fun refresh() {
        val today = clockProvider.today()
        if (today != currentDate.value) selectedDate.value = null
        currentDate.value = today
    }

    fun select(date: LocalDate) {
        selectedDate.value = if (date == currentDate.value) null else date
    }

    fun logSet(exerciseId: String, setIndex: Int, reps: Int, seconds: Int, session: SessionType) {
        val epochDay = currentDate.value.toEpochDay()
        viewModelScope.launch {
            repository.logSet(SetLog(epochDay, exerciseId, setIndex, reps, seconds), session)
        }
    }

    fun undoSet(exerciseId: String, setIndex: Int) {
        val epochDay = currentDate.value.toEpochDay()
        viewModelScope.launch { repository.undoSet(epochDay, exerciseId, setIndex) }
    }

    fun markRest() {
        val epochDay = currentDate.value.toEpochDay()
        viewModelScope.launch { repository.markRest(epochDay) }
    }

    fun startWorkoutSession() {
        val epochDay = currentDate.value.toEpochDay()
        val startEpochMillis = clockProvider.nowMillis()
        val startElapsedRealtime = clockProvider.elapsedRealtime()
        val sessionType = WorkoutPlan.sessionFor(clockProvider.today().dayOfWeek).name
        viewModelScope.launch {
            repository.startSession(epochDay, startEpochMillis, startElapsedRealtime, sessionType)
        }
    }

    fun stopWorkoutSession() {
        val epochDay = currentDate.value.toEpochDay()
        viewModelScope.launch {
            val activeSession = repository.getActiveSession(epochDay)
            val duration = activeSession?.elapsedMillis(clockProvider.nowMillis(), clockProvider.elapsedRealtime()) ?: 0L
            repository.endSession(epochDay, duration)
        }
    }

    fun updateSessionTimer() {
        val epochDay = currentDate.value.toEpochDay()
        viewModelScope.launch {
            val activeSession = repository.getActiveSession(epochDay)
            val duration = activeSession?.elapsedMillis(clockProvider.nowMillis(), clockProvider.elapsedRealtime()) ?: 0L
            repository.updateSessionDuration(epochDay, duration)
        }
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