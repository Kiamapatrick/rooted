package com.rooted.app

import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.model.SessionType
import com.rooted.app.domain.model.SetLog
import com.rooted.app.domain.model.WorkoutDay
import com.rooted.app.domain.model.WorkoutPlan
import com.rooted.app.domain.repository.WorkoutRepository
import com.rooted.app.domain.util.ClockProvider
import com.rooted.app.feature.fitness.FitnessViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class FakeWorkoutRepository : WorkoutRepository {
    private val days = mutableMapOf<Long, WorkoutDay>()
    private val sets = mutableMapOf<Long, MutableList<SetLog>>()

    override fun observeDays(startEpochDay: Long, endEpochDay: Long): Flow<List<WorkoutDay>> {
        return flow {
            emit(days.filter { (epochDay, _) -> epochDay in startEpochDay..endEpochDay }
                .values.toList()
                .sortedBy { it.dateEpochDay })
        }
    }

    override fun observeSets(epochDay: Long): Flow<List<SetLog>> {
        return flow {
            emit(sets[epochDay]?.toList() ?: emptyList())
        }
    }

    override suspend fun logSet(set: SetLog, session: SessionType) {
        val epochDay = set.dateEpochDay
        val day = days[epochDay] ?: WorkoutDay(epochDay, DayStatus.TRAINED, session)
        days[epochDay] = day.copy(status = DayStatus.TRAINED)
        
        val currentSets = sets.getOrPut(epochDay) { mutableListOf() }
        val existingIndex = currentSets.indexOfFirst { it.exerciseId == set.exerciseId && it.setIndex == set.setIndex }
        if (existingIndex >= 0) {
            currentSets[existingIndex] = set
        } else {
            currentSets.add(set)
        }
    }

    override suspend fun markRest(epochDay: Long) {
        val day = days[epochDay]
        if (day == null || day.status != DayStatus.TRAINED) {
            days[epochDay] = WorkoutDay(epochDay, DayStatus.RESTED, SessionType.REST)
        }
    }

    override suspend fun undoSet(epochDay: Long, exerciseId: String, setIndex: Int) {
        val currentSets = sets.getOrPut(epochDay) { mutableListOf() }
        currentSets.removeIf { it.exerciseId == exerciseId && it.setIndex == setIndex }
        if (currentSets.isEmpty()) {
            days.remove(epochDay)
        }
    }

    override suspend fun startSession(epochDay: Long, startEpochMillis: Long, startElapsedRealtime: Long, sessionType: String) {
        val day = days[epochDay] ?: WorkoutDay(epochDay, DayStatus.TRAINED, SessionType.valueOf(sessionType))
        days[epochDay] = day.copy(
            sessionStartEpochMillis = startEpochMillis,
            sessionStartElapsedRealtime = startElapsedRealtime,
            sessionDurationMillis = 0L,
            sessionActive = true
        )
    }

    override suspend fun endSession(epochDay: Long, durationMillis: Long) {
        val day = days[epochDay]
        if (day != null && day.sessionActive) {
            days[epochDay] = day.copy(
                sessionActive = false,
                sessionDurationMillis = durationMillis
            )
        }
    }

    override suspend fun updateSessionDuration(epochDay: Long, durationMillis: Long) {
        val day = days[epochDay]
        if (day != null && day.sessionActive) {
            days[epochDay] = day.copy(sessionDurationMillis = durationMillis)
        }
    }

    override suspend fun getActiveSession(epochDay: Long): WorkoutDay? {
        val day = days[epochDay]
        return if (day?.sessionActive == true) day else null
    }

    override suspend fun clearSession(epochDay: Long) {
        val day = days[epochDay]
        if (day != null) {
            days[epochDay] = day.copy(
                sessionActive = false,
                sessionStartEpochMillis = 0L,
                sessionStartElapsedRealtime = 0L,
                sessionDurationMillis = 0L
            )
        }
    }

    fun setDaysForTest(days: Map<Long, WorkoutDay>) {
        this.days.clear()
        this.days.putAll(days)
    }
}

class FitnessFakeClockProvider(private var fixedDate: LocalDate) : ClockProvider {
    override fun today(): LocalDate = fixedDate
    fun setDate(date: LocalDate) {
        fixedDate = date
    }

    override fun nowMillis(): Long =
        fixedDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
}

@OptIn(ExperimentalCoroutinesApi::class)
class FitnessViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun daysShowedUp_countsTrainedAndRestedDays() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)
        
        val collectJob = launch(UnconfinedTestDispatcher(testDispatcher.scheduler)) {
            viewModel.uiState.collect()
        }

        // Set up test data: 2 TRAINED days, 1 RESTED day, 1 day with no record
        val today = LocalDate.of(2026, 6, 15)
        repository.setDaysForTest(mapOf(
            today.minusDays(3).toEpochDay() to WorkoutDay(today.minusDays(3).toEpochDay(), DayStatus.TRAINED, SessionType.CHEST_TRICEPS),
            today.minusDays(2).toEpochDay() to WorkoutDay(today.minusDays(2).toEpochDay(), DayStatus.RESTED, SessionType.REST),
            today.minusDays(1).toEpochDay() to WorkoutDay(today.minusDays(1).toEpochDay(), DayStatus.TRAINED, SessionType.ARMS_BACK),
            // today has no record
        ))

        testDispatcher.scheduler.advanceUntilIdle()

        // Should count 3 days (2 TRAINED + 1 RESTED), not 4 (including today which has no record)
        assertEquals(3, viewModel.uiState.value.daysShowedUp)
        collectJob.cancel()
    }

    @Test
    fun daysShowedUp_excludesDaysWithNoRecord() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)
        
        val collectJob = launch(UnconfinedTestDispatcher(testDispatcher.scheduler)) {
            viewModel.uiState.collect()
        }

        // Only 1 TRAINED day, today has no record
        val today = LocalDate.of(2026, 6, 15)
        repository.setDaysForTest(mapOf(
            today.minusDays(1).toEpochDay() to WorkoutDay(today.minusDays(1).toEpochDay(), DayStatus.TRAINED, SessionType.CHEST_TRICEPS)
        ))

        testDispatcher.scheduler.advanceUntilIdle()

        // Only 1 day with record (TRAINED)
        assertEquals(1, viewModel.uiState.value.daysShowedUp)
        collectJob.cancel()
    }

    @Test
    fun daysShowedUp_countsOnlyRestedDays() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)
        
        val collectJob = launch(UnconfinedTestDispatcher(testDispatcher.scheduler)) {
            viewModel.uiState.collect()
        }

        val today = LocalDate.of(2026, 6, 15)
        repository.setDaysForTest(mapOf(
            today.minusDays(3).toEpochDay() to WorkoutDay(today.minusDays(3).toEpochDay(), DayStatus.RESTED, SessionType.REST),
            today.minusDays(1).toEpochDay() to WorkoutDay(today.minusDays(1).toEpochDay(), DayStatus.RESTED, SessionType.REST),
        ))

        testDispatcher.scheduler.advanceUntilIdle()

        // Should count 2 RESTED days
        assertEquals(2, viewModel.uiState.value.daysShowedUp)
        collectJob.cancel()
    }
}