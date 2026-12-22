package com.rooted.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rooted.app.domain.model.LockTimeout
import com.rooted.app.domain.model.ThemeMode
import com.rooted.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class DataStoreSettingsRepository(private val context: Context) : SettingsRepository {
    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PROTEIN_GOAL = intPreferencesKey("protein_goal")
        val WATER_GOAL = intPreferencesKey("water_goal")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val LOCK_TIMEOUT = stringPreferencesKey("lock_timeout")
        val HIDE_IN_RECENTS = booleanPreferencesKey("hide_in_recents")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
    }

    override val themeMode: Flow<ThemeMode> = context.dataStore.data
        .map { preferences ->
            val modeName = preferences[PreferencesKeys.THEME_MODE] ?: ThemeMode.System.name
            try {
                ThemeMode.valueOf(modeName)
            } catch (e: Exception) {
                ThemeMode.System
            }
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode.name
        }
    }

    override val proteinGoalGrams: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.PROTEIN_GOAL] ?: 100
        }

    override val waterGoalGlasses: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.WATER_GOAL] ?: 8
        }

    override suspend fun setProteinGoal(grams: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PROTEIN_GOAL] = grams.coerceAtLeast(0)
        }
    }

    override suspend fun setWaterGoal(glasses: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WATER_GOAL] = glasses.coerceAtLeast(0)
        }
    }

    override val appLockEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[PreferencesKeys.APP_LOCK_ENABLED] ?: false }

    override val lockTimeout: Flow<LockTimeout> = context.dataStore.data
        .map { preferences ->
            val name = preferences[PreferencesKeys.LOCK_TIMEOUT] ?: LockTimeout.Immediate.name
            try {
                LockTimeout.valueOf(name)
            } catch (e: Exception) {
                LockTimeout.Immediate
            }
        }

    override val hideInRecents: Flow<Boolean> = context.dataStore.data
        .map { it[PreferencesKeys.HIDE_IN_RECENTS] ?: false }

    override suspend fun setAppLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.APP_LOCK_ENABLED] = enabled }
    }

    override suspend fun setLockTimeout(timeout: LockTimeout) {
        context.dataStore.edit { it[PreferencesKeys.LOCK_TIMEOUT] = timeout.name }
    }

    override suspend fun setHideInRecents(hide: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.HIDE_IN_RECENTS] = hide }
    }

    override val remindersEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[PreferencesKeys.REMINDERS_ENABLED] ?: false }

    override suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.REMINDERS_ENABLED] = enabled }
    }
}
