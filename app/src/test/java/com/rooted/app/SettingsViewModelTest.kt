package com.rooted.app

import com.rooted.app.domain.model.LockTimeout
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

    private val _appLock = MutableStateFlow(false)
    override val appLockEnabled: Flow<Boolean> = _appLock.asStateFlow()

    private val _timeout = MutableStateFlow(LockTimeout.Immediate)
    override val lockTimeout: Flow<LockTimeout> = _timeout.asStateFlow()

    private val _hideRecents = MutableStateFlow(false)
    override val hideInRecents: Flow<Boolean> = _hideRecents.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    override suspend fun setProteinGoal(grams: Int) {
        _proteinGoal.value = grams
    }

    override suspend fun setWaterGoal(glasses: Int) {
        _waterGoal.value = glasses
    }

    override suspend fun setAppLockEnabled(enabled: Boolean) {
        _appLock.value = enabled
    }

    override suspend fun setLockTimeout(timeout: LockTimeout) {
        _timeout.value = timeout
    }

    override suspend fun setHideInRecents(hide: Boolean) {
        _hideRecents.value = hide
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
        assertEquals(false, viewModel.uiState.value.appLockEnabled)
        assertEquals(LockTimeout.Immediate, viewModel.uiState.value.lockTimeout)
        assertEquals(false, viewModel.uiState.value.hideInRecents)
        collectJob.cancel()
    }

    @Test
    fun setAppSettings_updatesState() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setAppLockEnabled(true)
        viewModel.setLockTimeout(LockTimeout.OneMinute)
        viewModel.setHideInRecents(true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(true, viewModel.uiState.value.appLockEnabled)
        assertEquals(LockTimeout.OneMinute, viewModel.uiState.value.lockTimeout)
        assertEquals(true, viewModel.uiState.value.hideInRecents)
        collectJob.cancel()
    }
}
