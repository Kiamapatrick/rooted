package com.rooted.app.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SobrietyEntity::class, NutritionLogEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2)
    ]
)
abstract class RootedDatabase : RoomDatabase() {
    abstract fun sobrietyDao(): SobrietyDao
    abstract fun nutritionDao(): NutritionDao
}
