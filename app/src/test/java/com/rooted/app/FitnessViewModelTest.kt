package com.rooted.app

import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.model.SessionType
import com.rooted.app.domain.model.SetLog
import com.rooted.app.domain.model.WorkoutDay
import com.rooted.app.domain.repository.WorkoutRepository
import com.rooted.app.domain.util.ClockProvider
import com.rooted.app.feature.fitness.FitnessViewModel
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeWorkoutRepository : WorkoutRepository {
    internal val days = mutableMapOf<Long, WorkoutDay>()
    internal val sets = mutableMapOf<Long, MutableList<SetLog>>()

    private val _daysFlow = MutableStateFlow(emptyList<WorkoutDay>())
    private val _setsFlow = mutableMapOf<Long, MutableStateFlow<List<SetLog>>>()

    override fun observeDays(startEpochDay: Long, endEpochDay: Long): Flow<List<WorkoutDay>> {
        return _daysFlow.map {
            days.filter { (epochDay, _) -> epochDay in startEpochDay..endEpochDay }
                .values.toList()
                .sortedBy { it.dateEpochDay }
        }.distinctUntilChanged()
    }

    override fun observeSets(epochDay: Long): Flow<List<SetLog>> {
        return _setsFlow.getOrPut(epochDay) { MutableStateFlow(sets[epochDay]?.toList() ?: emptyList()) }.asStateFlow()
    }

    override suspend fun logSet(set: SetLog, session: SessionType) {
        val epochDay = set.dateEpochDay
        val existingDay = days[epochDay]
        val updatedDay = if (existingDay != null) {
            existingDay.copy(
                status = DayStatus.TRAINED,
                session = if (existingDay.status == DayStatus.TRAINED) existingDay.session else session
            )
        } else {
            WorkoutDay(
                dateEpochDay = epochDay,
                status = DayStatus.TRAINED,
                session = session,
                sessionStartEpochMillis = 0L,
                sessionStartElapsedRealtime = 0L,
                sessionDurationMillis = 0L,
                sessionActive = false
            )
        }
        days[epochDay] = updatedDay

        val currentSets = sets.getOrPut(epochDay) { mutableListOf() }
        val existingIndex = currentSets.indexOfFirst { it.exerciseId == set.exerciseId && it.setIndex == set.setIndex }
        if (existingIndex >= 0) {
            currentSets[existingIndex] = set
        } else {
            currentSets.add(set)
        }

        _daysFlow.value = days.values.toList().sortedBy { it.dateEpochDay }
        _setsFlow.getOrPut(epochDay) { MutableStateFlow(sets[epochDay]?.toList() ?: emptyList()) }
            .value = sets[epochDay]?.toList() ?: emptyList()
    }

    override suspend fun markRest(epochDay: Long) {
        val day = days[epochDay]
        if (day == null || day.status != DayStatus.TRAINED) {
            days[epochDay] = WorkoutDay(epochDay, DayStatus.RESTED, SessionType.REST)
            _daysFlow.value = days.values.toList().sortedBy { it.dateEpochDay }
        }
    }

    override suspend fun undoSet(epochDay: Long, exerciseId: String, setIndex: Int) {
        val currentSets = sets.getOrPut(epochDay) { mutableListOf() }
        currentSets.removeIf { it.exerciseId == exerciseId && it.setIndex == setIndex }
        val day = days[epochDay]
        if (currentSets.isEmpty() && day?.sessionActive != true) {
            days.remove(epochDay)
        }
        _daysFlow.value = days.values.toList().sortedBy { it.dateEpochDay }
        _setsFlow.getOrPut(epochDay) { MutableStateFlow(sets[epochDay]?.toList() ?: emptyList()) }
            .value = sets[epochDay]?.toList() ?: emptyList()
    }

    override suspend fun startSession(epochDay: Long, startEpochMillis: Long, startElapsedRealtime: Long, sessionType: String) {
        val existing = days[epochDay]
        if (existing != null && existing.sessionActive) {
            // If session already active, preserve existing timer and don't reset
            return
        }
        val type = SessionType.valueOf(sessionType)
        days[epochDay] = WorkoutDay(
            dateEpochDay = epochDay,
            status = DayStatus.TRAINED,
            session = type,
            sessionStartEpochMillis = startEpochMillis,
            sessionStartElapsedRealtime = startElapsedRealtime,
            sessionDurationMillis = 0L,
            sessionActive = true
        )
        _daysFlow.value = days.values.toList().sortedBy { it.dateEpochDay }
    }

    override suspend fun endSession(epochDay: Long, durationMillis: Long) {
        val day = days[epochDay]
        if (day != null && day.sessionActive) {
            days[epochDay] = day.copy(
                sessionActive = false,
                sessionDurationMillis = durationMillis
            )
            _daysFlow.value = days.values.toList().sortedBy { it.dateEpochDay }
        }
    }

    override suspend fun updateSessionDuration(epochDay: Long, durationMillis: Long) {
        val day = days[epochDay]
        if (day != null && day.sessionActive) {
            days[epochDay] = day.copy(sessionDurationMillis = durationMillis)
            _daysFlow.value = days.values.toList().sortedBy { it.dateEpochDay }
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
            _daysFlow.value = days.values.toList().sortedBy { it.dateEpochDay }
        }
    }

    fun getDay(epochDay: Long): WorkoutDay? = days[epochDay]

    fun setDaysForTest(daysMap: Map<Long, WorkoutDay>) {
        this.days.clear()
        this.days.putAll(daysMap)
        _daysFlow.value = this.days.values.toList().sortedBy { it.dateEpochDay }
    }
}

class FitnessFakeClockProvider(private var fixedDate: LocalDate) : ClockProvider {
    var currentTimeMillis: Long = fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    var currentElapsedRealtime: Long = 100_000L

    override fun today(): LocalDate = fixedDate

    fun setDate(date: LocalDate) {
        fixedDate = date
        currentTimeMillis = fixedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    override fun nowMillis(): Long = currentTimeMillis
    override fun elapsedRealtime(): Long = currentElapsedRealtime

    fun advanceTimeBy(millis: Long) {
        currentTimeMillis += millis
        currentElapsedRealtime += millis
    }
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

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val today = LocalDate.of(2026, 6, 15)
        repository.setDaysForTest(
            mapOf(
                today.minusDays(3).toEpochDay() to WorkoutDay(today.minusDays(3).toEpochDay(), DayStatus.TRAINED, SessionType.CHEST_TRICEPS),
                today.minusDays(2).toEpochDay() to WorkoutDay(today.minusDays(2).toEpochDay(), DayStatus.RESTED, SessionType.REST),
                today.minusDays(1).toEpochDay() to WorkoutDay(today.minusDays(1).toEpochDay(), DayStatus.TRAINED, SessionType.ARMS_BACK)
            )
        )

        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.daysShowedUp)
        collectJob.cancel()
    }

    @Test
    fun daysShowedUp_excludesDaysWithNoRecord() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val today = LocalDate.of(2026, 6, 15)
        repository.setDaysForTest(
            mapOf(
                today.minusDays(1).toEpochDay() to WorkoutDay(today.minusDays(1).toEpochDay(), DayStatus.TRAINED, SessionType.CHEST_TRICEPS)
            )
        )

        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.daysShowedUp)
        collectJob.cancel()
    }

    @Test
    fun daysShowedUp_countsOnlyRestedDays() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val today = LocalDate.of(2026, 6, 15)
        repository.setDaysForTest(
            mapOf(
                today.minusDays(3).toEpochDay() to WorkoutDay(today.minusDays(3).toEpochDay(), DayStatus.RESTED, SessionType.REST),
                today.minusDays(1).toEpochDay() to WorkoutDay(today.minusDays(1).toEpochDay(), DayStatus.RESTED, SessionType.REST)
            )
        )

        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.daysShowedUp)
        collectJob.cancel()
    }

    @Test
    fun startSession_onNewDay_createsActiveSession() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.startWorkoutSession()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.sessionActive)
        assertEquals(0L, viewModel.uiState.value.sessionElapsedMillis)
        collectJob.cancel()
    }

    @Test
    fun startSession_onExistingRestedDay_usesCorrectScheduledWorkoutType() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15)) // Monday = CHEST_TRICEPS
        val viewModel = FitnessViewModel(repository, clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val today = LocalDate.of(2026, 6, 15)
        repository.setDaysForTest(
            mapOf(
                today.toEpochDay() to WorkoutDay(today.toEpochDay(), DayStatus.RESTED, SessionType.REST)
            )
        )

        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.startWorkoutSession()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.sessionActive)
        assertEquals(SessionType.CHEST_TRICEPS, viewModel.uiState.value.session)
        collectJob.cancel()
    }

    @Test
    fun startSession_whenActive_doesNotResetOriginalStartTime() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val epochDay = LocalDate.of(2026, 6, 15).toEpochDay()
        val originalStartEpoch = clock.nowMillis()
        val originalStartElapsed = clock.elapsedRealtime()

        // First start
        viewModel.startWorkoutSession()
        testDispatcher.scheduler.advanceUntilIdle()

        // Advance time by 5 seconds
        clock.advanceTimeBy(5000)

        // Attempt second start while active
        viewModel.startWorkoutSession()
        testDispatcher.scheduler.advanceUntilIdle()

        val day = repository.getDay(epochDay)!!
        assertEquals(originalStartEpoch, day.sessionStartEpochMillis)
        assertEquals(originalStartElapsed, day.sessionStartElapsedRealtime)
        collectJob.cancel()
    }

    @Test
    fun logSet_whileSessionActive_preservesTimerFields() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val epochDay = LocalDate.of(2026, 6, 15).toEpochDay()

        // Start active session
        viewModel.startWorkoutSession()
        testDispatcher.scheduler.advanceUntilIdle()

        val startEpoch = clock.nowMillis()
        val startElapsed = clock.elapsedRealtime()

        // Log set while session is active
        viewModel.logSet("push_up", 0, 10, 30, SessionType.CHEST_TRICEPS)
        testDispatcher.scheduler.advanceUntilIdle()

        val day = repository.getDay(epochDay)!!
        assertTrue(day.sessionActive)
        assertEquals(startEpoch, day.sessionStartEpochMillis)
        assertEquals(startElapsed, day.sessionStartElapsedRealtime)
        assertEquals(0L, day.sessionDurationMillis)
        collectJob.cancel()
    }

    @Test
    fun logSet_withoutActiveSession_keepsTimerInactive() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val epochDay = LocalDate.of(2026, 6, 15).toEpochDay()

        // Log set without active session
        viewModel.logSet("push_up", 0, 10, 30, SessionType.CHEST_TRICEPS)
        testDispatcher.scheduler.advanceUntilIdle()

        val day = repository.getDay(epochDay)!!
        assertFalse(day.sessionActive)
        assertEquals(0L, day.sessionStartEpochMillis)
        assertEquals(0L, day.sessionStartElapsedRealtime)
        assertEquals(0L, day.sessionDurationMillis)
        collectJob.cancel()
    }

    @Test
    fun stopWorkoutSession_stopsTimerAndPreservesDuration() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val epochDay = LocalDate.of(2026, 6, 15).toEpochDay()

        // Start session
        viewModel.startWorkoutSession()
        testDispatcher.scheduler.advanceUntilIdle()

        // Advance clock by 10,000 ms
        clock.advanceTimeBy(10_000)

        // Stop session
        viewModel.stopWorkoutSession()
        testDispatcher.scheduler.advanceUntilIdle()

        val day = repository.getDay(epochDay)!!
        assertFalse(day.sessionActive)
        assertEquals(10_000L, day.sessionDurationMillis)
        collectJob.cancel()
    }

    @Test
    fun undoSet_duringActiveSession_preservesSessionAndTimerFields() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val epochDay = LocalDate.of(2026, 6, 15).toEpochDay()

        viewModel.startWorkoutSession()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.logSet("push_up", 0, 10, 30, SessionType.CHEST_TRICEPS)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.undoSet("push_up", 0)
        testDispatcher.scheduler.advanceUntilIdle()

        val day = repository.getDay(epochDay)
        assertTrue(day != null && day.sessionActive)
        assertEquals(SessionType.CHEST_TRICEPS, day?.session)
        collectJob.cancel()
    }

    @Test
    fun undoSet_withoutActiveSession_deletesEmptyDayRecord() = runTest {
        val repository = FakeWorkoutRepository()
        val clock = FitnessFakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = FitnessViewModel(repository, clock)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val epochDay = LocalDate.of(2026, 6, 15).toEpochDay()

        viewModel.logSet("push_up", 0, 10, 30, SessionType.CHEST_TRICEPS)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.undoSet("push_up", 0)
        testDispatcher.scheduler.advanceUntilIdle()

        val day = repository.getDay(epochDay)
        assertEquals(null, day)
        collectJob.cancel()
    }
}