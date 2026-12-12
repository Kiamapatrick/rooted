package com.rooted.app

import com.rooted.app.domain.model.NutritionDay
import com.rooted.app.domain.repository.NutritionRepository
import com.rooted.app.feature.nutrition.MealSlot
import com.rooted.app.feature.nutrition.NutritionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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

class FakeNutritionRepository : NutritionRepository {
    private val storage = mutableMapOf<Long, NutritionDay>()
    private val dayFlows = mutableMapOf<Long, MutableStateFlow<NutritionDay?>>()
    private val rangeFlow = MutableStateFlow<List<NutritionDay>>(emptyList())
    private val mutex = Mutex()

    private fun getDayFlow(epochDay: Long): MutableStateFlow<NutritionDay?> {
        return dayFlows.getOrPut(epochDay) { MutableStateFlow(storage[epochDay]) }
    }

    private suspend fun update(epochDay: Long, updateFn: (NutritionDay) -> NutritionDay) {
        mutex.withLock {
            val current = storage[epochDay] ?: NutritionDay(dateEpochDay = epochDay)
            val updated = updateFn(current)
            storage[epochDay] = updated
            getDayFlow(epochDay).value = updated
        }
    }

    override fun observeDay(epochDay: Long): Flow<NutritionDay?> {
        return getDayFlow(epochDay)
    }

    override fun observeRange(startEpochDay: Long, endEpochDay: Long): Flow<List<NutritionDay>> {
        val list = (startEpochDay..endEpochDay).map { storage[it] ?: NutritionDay(dateEpochDay = it) }
        rangeFlow.value = list
        return rangeFlow.asStateFlow()
    }

    override suspend fun adjustMeal(epochDay: Long, slot: MealSlot, delta: Int) {
        update(epochDay) { day ->
            when (slot) {
                MealSlot.BREAKFAST -> day.copy(breakfast = (day.breakfast + delta).coerceAtLeast(0))
                MealSlot.LUNCH -> day.copy(lunch = (day.lunch + delta).coerceAtLeast(0))
                MealSlot.DINNER -> day.copy(dinner = (day.dinner + delta).coerceAtLeast(0))
                MealSlot.SNACKS -> day.copy(snacks = (day.snacks + delta).coerceAtLeast(0))
            }
        }
    }

    override suspend fun adjustProtein(epochDay: Long, delta: Int) {
        update(epochDay) { day ->
            day.copy(proteinGrams = (day.proteinGrams + delta).coerceAtLeast(0))
        }
    }

    override suspend fun adjustWater(epochDay: Long, delta: Int) {
        update(epochDay) { day ->
            day.copy(waterGlasses = (day.waterGlasses + delta).coerceAtLeast(0))
        }
    }

    override suspend fun setProtein(epochDay: Long, grams: Int) {
        update(epochDay) { day ->
            day.copy(proteinGrams = grams.coerceAtLeast(0))
        }
    }

    override suspend fun setWater(epochDay: Long, glasses: Int) {
        update(epochDay) { day ->
            day.copy(waterGlasses = glasses.coerceAtLeast(0))
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModelTest {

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
    fun incrementMeals_andClampAtZero() = runTest {
        val nutritionRepo = FakeNutritionRepository()
        val settingsRepo = FakeSettingsRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))

        val viewModel = NutritionViewModel(nutritionRepo, settingsRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(0, viewModel.uiState.value.breakfast)

        viewModel.tapMeal(MealSlot.BREAKFAST)
        viewModel.tapMeal(MealSlot.BREAKFAST)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.breakfast)

        viewModel.longPressMeal(MealSlot.BREAKFAST)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.breakfast)

        viewModel.longPressMeal(MealSlot.BREAKFAST)
        viewModel.longPressMeal(MealSlot.BREAKFAST)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.breakfast)

        collectJob.cancel()
    }

    @Test
    fun addProtein_andUndo() = runTest {
        val nutritionRepo = FakeNutritionRepository()
        val settingsRepo = FakeSettingsRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))

        val viewModel = NutritionViewModel(nutritionRepo, settingsRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.addProtein(30)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(30, viewModel.uiState.value.proteinGrams)
        assertEquals(30, viewModel.uiState.value.lastProteinDelta)

        viewModel.undoLastProtein()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.proteinGrams)

        collectJob.cancel()
    }

    @Test
    fun addWater_andRemoveWaterClampAtZero() = runTest {
        val nutritionRepo = FakeNutritionRepository()
        val settingsRepo = FakeSettingsRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))

        val viewModel = NutritionViewModel(nutritionRepo, settingsRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.addWater()
        viewModel.addWater()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.waterGlasses)

        viewModel.removeWater()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.waterGlasses)

        viewModel.removeWater()
        viewModel.removeWater()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.waterGlasses)

        collectJob.cancel()
    }

    @Test
    fun midnightRollover_reflectsNewDayAndClearsUndo() = runTest {
        val nutritionRepo = FakeNutritionRepository()
        val settingsRepo = FakeSettingsRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))

        val viewModel = NutritionViewModel(nutritionRepo, settingsRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.addProtein(30)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(30, viewModel.uiState.value.lastProteinDelta)

        clock.setDate(LocalDate.of(2026, 6, 16))
        viewModel.refresh()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.waterGlasses)
        assertEquals(0, viewModel.uiState.value.lastProteinDelta)
        assertEquals(LocalDate.of(2026, 6, 16), viewModel.uiState.value.today)

        collectJob.cancel()
    }

    @Test
    fun concurrentIncrements_reachesExpectedCount() = runTest {
        val nutritionRepo = FakeNutritionRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val epochDay = clock.today().toEpochDay()

        kotlinx.coroutines.coroutineScope {
            repeat(100) {
                launch(Dispatchers.Default) {
                    nutritionRepo.adjustMeal(epochDay, MealSlot.BREAKFAST, 1)
                }
            }
        }

        val day = nutritionRepo.observeDay(epochDay).first()
        assertEquals(100, day?.breakfast ?: 0)
    }
}
