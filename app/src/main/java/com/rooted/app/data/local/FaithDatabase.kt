package com.rooted.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [BibleBookEntity::class, BibleVerseEntity::class, MetadataEntity::class, VerseOfTheDayEntity::class],
    version = 1,
    exportSchema = true
)
abstract class FaithDatabase : RoomDatabase() {
    abstract fun faithDao(): FaithDao
}
