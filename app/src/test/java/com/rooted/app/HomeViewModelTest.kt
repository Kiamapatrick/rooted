package com.rooted.app

import com.rooted.app.domain.model.BibleBook
import com.rooted.app.domain.model.BibleVerse
import com.rooted.app.domain.model.Sobriety
import com.rooted.app.domain.model.VerseOfTheDayText
import com.rooted.app.domain.repository.FaithRepository
import com.rooted.app.domain.repository.SobrietyRepository
import com.rooted.app.domain.util.ClockProvider
import com.rooted.app.feature.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class FakeSobrietyRepository : SobrietyRepository {
    private val _sobriety = MutableStateFlow<Sobriety?>(null)
    override val sobriety: Flow<Sobriety?> = _sobriety.asStateFlow()

    override suspend fun saveSobriety(sobriety: Sobriety) {
        _sobriety.value = sobriety
    }

    override suspend fun setStartDate(epochDay: Long) {
        _sobriety.value = Sobriety(startDateEpochDays = epochDay)
    }

    override suspend fun reset(epochDay: Long) {
        _sobriety.value = Sobriety(startDateEpochDays = epochDay)
    }
}

class FakeFaithRepository : FaithRepository {
    override fun observeBooks(): Flow<List<BibleBook>> = MutableStateFlow(emptyList())
    override fun observeBook(bookId: Long): Flow<BibleBook?> = MutableStateFlow(null)
    override fun observeChapterVerses(bookId: Long, chapter: Int): Flow<List<BibleVerse>> = MutableStateFlow(emptyList())
    override suspend fun getVerseOfTheDayText(localDate: LocalDate): VerseOfTheDayText? = null
    override fun observeAttribution(): Flow<String> = MutableStateFlow("")
}

class FakeClockProvider(private var fixedDate: LocalDate) : ClockProvider {
    override fun today(): LocalDate = fixedDate
    fun setDate(date: LocalDate) {
        fixedDate = date
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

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
    fun initialNullSobriety_returnsNullDays() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(null, viewModel.uiState.value.days)
        collectJob.cancel()
    }

    @Test
    fun setStartDate_computesCorrectDays() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setStartDate(LocalDate.of(2026, 6, 13)) // 3 days ago
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.days)
        assertEquals(LocalDate.of(2026, 6, 13), viewModel.uiState.value.startDate)
        collectJob.cancel()
    }

    @Test
    fun resetToday_resetsToDayOne() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setStartDate(LocalDate.of(2026, 6, 1))
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(15, viewModel.uiState.value.days)

        viewModel.resetToday()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.days)
        assertEquals(LocalDate.of(2026, 6, 15), viewModel.uiState.value.startDate)
        collectJob.cancel()
    }

    @Test
    fun refresh_whenDateAdvancesAfterMidnight_recomputesDays() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setStartDate(LocalDate.of(2026, 6, 13))
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.days)

        clock.setDate(LocalDate.of(2026, 6, 16))
        viewModel.refresh()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(4, viewModel.uiState.value.days)
        collectJob.cancel()
    }

    @Test
    fun setStartDate_futureDate_clampsToZeroDays() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setStartDate(LocalDate.of(2026, 6, 20))
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.days)
        collectJob.cancel()
    }
}
