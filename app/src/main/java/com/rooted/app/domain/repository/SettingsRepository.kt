package com.rooted.app.domain.repository

import com.rooted.app.domain.model.LockTimeout
import com.rooted.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)

    val proteinGoalGrams: Flow<Int>
    val waterGoalGlasses: Flow<Int>
    suspend fun setProteinGoal(grams: Int)
    suspend fun setWaterGoal(glasses: Int)

    val appLockEnabled: Flow<Boolean>
    val lockTimeout: Flow<LockTimeout>
    val hideInRecents: Flow<Boolean>
    suspend fun setAppLockEnabled(enabled: Boolean)
    suspend fun setLockTimeout(timeout: LockTimeout)
    suspend fun setHideInRecents(hide: Boolean)

    val remindersEnabled: Flow<Boolean>
    suspend fun setRemindersEnabled(enabled: Boolean)
}
