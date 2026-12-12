package com.rooted.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SobrietyEntity::class], version = 1, exportSchema = true)
abstract class RootedDatabase : RoomDatabase() {
    abstract fun sobrietyDao(): SobrietyDao
}