package com.rooted.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        BibleBookEntity::class,
        BibleVerseEntity::class,
        MetadataEntity::class,
        VerseOfTheDayEntity::class,
        ReadingEntity::class,
        ReadingSegmentEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class FaithDatabase : RoomDatabase() {
    abstract fun faithDao(): FaithDao
}
