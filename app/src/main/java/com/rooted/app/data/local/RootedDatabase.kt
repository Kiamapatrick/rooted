package com.rooted.app.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        SobrietyEntity::class,
        NutritionLogEntity::class,
        JournalEntryEntity::class,
        WorkoutDayEntity::class,
        SetLogEntity::class
    ],
    version = 7,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7)
    ]
)
abstract class RootedDatabase : RoomDatabase() {
    abstract fun sobrietyDao(): SobrietyDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun journalDao(): JournalDao
    abstract fun workoutDao(): WorkoutDao
}
