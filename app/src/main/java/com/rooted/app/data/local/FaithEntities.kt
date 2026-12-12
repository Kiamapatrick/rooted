package com.rooted.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rooted.app.domain.model.BibleBook
import com.rooted.app.domain.model.BibleVerse

@Entity(tableName = "books")
data class BibleBookEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val usfmCode: String,
    val name: String,
    val testament: String,
    val orderIndex: Int,
    val chapterCount: Int
)

fun BibleBookEntity.toDomain() = BibleBook(
    id = id,
    usfmCode = usfmCode,
    name = name,
    testament = testament,
    orderIndex = orderIndex,
    chapterCount = chapterCount
)

@Entity(tableName = "verses")
data class BibleVerseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val bookId: Long,
    val chapter: Int,
    val verse: Int,
    val text: String
)

fun BibleVerseEntity.toDomain() = BibleVerse(
    bookId = bookId,
    chapter = chapter,
    verse = verse,
    text = text
)

@Entity(tableName = "metadata")
data class MetadataEntity(
    @PrimaryKey
    val key: String,
    val value: String
)

@Entity(tableName = "verse_of_day")
data class VerseOfTheDayEntity(
    @PrimaryKey
    val dayOfYear: Int,
    val bookCode: String,
    val chapter: Int,
    val verseStart: Int,
    val verseEnd: Int
)
