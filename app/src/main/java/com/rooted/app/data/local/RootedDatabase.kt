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
        SetLogEntity::class,
        AcademicCheckEntity::class
    ],
    version = 8,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8)
    ]
)
abstract class RootedDatabase : RoomDatabase() {
    abstract fun sobrietyDao(): SobrietyDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun journalDao(): JournalDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun academicDao(): AcademicDao
}
