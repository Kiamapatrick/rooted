package com.rooted.app.core.di

import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.room.Room
import com.rooted.app.data.local.FaithDatabase
import com.rooted.app.data.local.RootedDatabase
import com.rooted.app.data.preferences.DataStoreSettingsRepository
import com.rooted.app.data.repository.RoomAcademicRepository
import com.rooted.app.data.repository.RoomFaithRepository
import com.rooted.app.data.repository.RoomJournalRepository
import com.rooted.app.data.repository.RoomNutritionRepository
import com.rooted.app.data.repository.RoomSobrietyRepository
import com.rooted.app.data.repository.RoomWorkoutRepository
import com.rooted.app.domain.model.LockTimeout
import com.rooted.app.domain.repository.AcademicRepository
import com.rooted.app.domain.repository.FaithRepository
import com.rooted.app.domain.repository.JournalRepository
import com.rooted.app.domain.repository.NutritionRepository
import com.rooted.app.domain.repository.SettingsRepository
import com.rooted.app.domain.repository.SobrietyRepository
import com.rooted.app.domain.repository.WorkoutRepository
import com.rooted.app.domain.util.AppLockState
import com.rooted.app.domain.util.ClockProvider
import com.rooted.app.domain.util.SystemClockProvider
import com.rooted.app.reminders.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

interface AppContainer {
    val settingsRepository: SettingsRepository
    val sobrietyRepository: SobrietyRepository
    val nutritionRepository: NutritionRepository
    val journalRepository: JournalRepository
    val faithRepository: FaithRepository
    val workoutRepository: WorkoutRepository
    val academicRepository: AcademicRepository
    val reminderScheduler: ReminderScheduler
    val clockProvider: ClockProvider
    val database: RootedDatabase
    val faithDatabase: FaithDatabase
    val appScope: CoroutineScope
    val appLockState: AppLockState
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val appScope: CoroutineScope by lazy {
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }

    override val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(context)
    }

    override val database: RootedDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            RootedDatabase::class.java,
            "rooted_database"
        ).build()
    }

    override val faithDatabase: FaithDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            FaithDatabase::class.java,
            "faith_content.db"
        ).createFromAsset("databases/faith_content.db")
         .fallbackToDestructiveMigration()
         .build()
    }

    override val sobrietyRepository: SobrietyRepository by lazy {
        RoomSobrietyRepository(database.sobrietyDao())
    }

    override val nutritionRepository: NutritionRepository by lazy {
        RoomNutritionRepository(database.nutritionDao())
    }

    override val journalRepository: JournalRepository by lazy {
        RoomJournalRepository(database.journalDao())
    }

    override val faithRepository: FaithRepository by lazy {
        RoomFaithRepository(faithDatabase.faithDao())
    }

    override val workoutRepository: WorkoutRepository by lazy {
        RoomWorkoutRepository(database.workoutDao())
    }

    override val academicRepository: AcademicRepository by lazy {
        RoomAcademicRepository(context, database.academicDao())
    }

    override val reminderScheduler: ReminderScheduler by lazy {
        ReminderScheduler(context.applicationContext, academicRepository, settingsRepository)
    }

    override val clockProvider: ClockProvider by lazy {
        SystemClockProvider()
    }

    override val appLockState: AppLockState by lazy {
        AppLockState()
    }

    @Volatile
    private var currentAppLockEnabled: Boolean = false
    @Volatile
    private var currentTimeout: LockTimeout = LockTimeout.Immediate

    init {
        appScope.launch {
            settingsRepository.appLockEnabled.collect { enabled ->
                currentAppLockEnabled = enabled
                appLockState.initSettings(enabled)
                appLockState.onSettingsChanged(enabled)
            }
        }
        appScope.launch {
            settingsRepository.lockTimeout.collect { timeout ->
                currentTimeout = timeout
            }
        }

        appScope.launch {
            combine(
                settingsRepository.remindersEnabled,
                academicRepository.observeChecks()
            ) { _, _ -> Unit }.collect {
                reminderScheduler.sync()
            }
        }

        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) {
                appLockState.onEnterBackground(currentAppLockEnabled)
            }

            override fun onStart(owner: LifecycleOwner) {
                appLockState.onEnterForeground(currentAppLockEnabled, currentTimeout)
            }
        })
    }
}
