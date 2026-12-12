package com.rooted.app

import com.rooted.app.domain.model.ThemeMode
import com.rooted.app.domain.repository.SettingsRepository
import com.rooted.app.feature.settings.SettingsViewModel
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

class FakeSettingsRepository : SettingsRepository {
    private val _themeMode = MutableStateFlow(ThemeMode.System)
    override val themeMode: Flow<ThemeMode> = _themeMode.asStateFlow()

    private val _proteinGoal = MutableStateFlow(100)
    override val proteinGoalGrams: Flow<Int> = _proteinGoal.asStateFlow()

    private val _waterGoal = MutableStateFlow(8)
    override val waterGoalGlasses: Flow<Int> = _waterGoal.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    override suspend fun setProteinGoal(grams: Int) {
        _proteinGoal.value = grams
    }

    override suspend fun setWaterGoal(glasses: Int) {
        _waterGoal.value = glasses
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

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
    fun initialState_isSystem() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(ThemeMode.System, viewModel.uiState.value.themeMode)
        collectJob.cancel()
    }

    @Test
    fun setThemeMode_updatesState() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(ThemeMode.System, viewModel.uiState.value.themeMode)

        viewModel.setThemeMode(ThemeMode.Dark)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(ThemeMode.Dark, viewModel.uiState.value.themeMode)

        viewModel.setThemeMode(ThemeMode.Light)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(ThemeMode.Light, viewModel.uiState.value.themeMode)
        collectJob.cancel()
    }
}