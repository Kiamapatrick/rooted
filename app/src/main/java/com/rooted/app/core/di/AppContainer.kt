package com.rooted.app.core.di

import android.content.Context
import androidx.room.Room
import com.rooted.app.data.local.RootedDatabase
import com.rooted.app.data.preferences.DataStoreSettingsRepository
import com.rooted.app.data.repository.RoomJournalRepository
import com.rooted.app.data.repository.RoomNutritionRepository
import com.rooted.app.data.repository.RoomSobrietyRepository
import com.rooted.app.domain.repository.JournalRepository
import com.rooted.app.domain.repository.NutritionRepository
import com.rooted.app.domain.repository.SettingsRepository
import com.rooted.app.domain.repository.SobrietyRepository
import com.rooted.app.domain.util.ClockProvider
import com.rooted.app.domain.util.SystemClockProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

interface AppContainer {
    val settingsRepository: SettingsRepository
    val sobrietyRepository: SobrietyRepository
    val nutritionRepository: NutritionRepository
    val journalRepository: JournalRepository
    val clockProvider: ClockProvider
    val database: RootedDatabase
    val appScope: CoroutineScope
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

    override val sobrietyRepository: SobrietyRepository by lazy {
        RoomSobrietyRepository(database.sobrietyDao())
    }

    override val nutritionRepository: NutritionRepository by lazy {
        RoomNutritionRepository(database.nutritionDao())
    }

    override val journalRepository: JournalRepository by lazy {
        RoomJournalRepository(database.journalDao())
    }

    override val clockProvider: ClockProvider by lazy {
        SystemClockProvider()
    }
}
