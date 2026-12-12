package com.rooted.app.domain.model

import java.time.LocalDate

data class BibleBook(
    val id: Long,
    val usfmCode: String,
    val name: String,
    val testament: String,
    val orderIndex: Int,
    val chapterCount: Int
)

data class BibleVerse(
    val bookId: Long,
    val chapter: Int,
    val verse: Int,
    val text: String
)

data class VerseOfTheDay(
    val dayOfYear: Int,
    val bookCode: String,
    val chapter: Int,
    val verseStart: Int,
    val verseEnd: Int
)

data class VerseOfTheDayText(
    val bookName: String,
    val bookCode: String,
    val chapter: Int,
    val verseStart: Int,
    val verseEnd: Int,
    val text: String,
    val bookId: Long
)

enum class ReadingKind {
    FIRST_READING,
    PSALM,
    SECOND_READING,
    GOSPEL
}

data class ReadingSegment(
    val bookCode: String,
    val chapter: Int,
    val verseStart: Int,
    val chapterEnd: Int,
    val verseEnd: Int,
    val wholePsalm: Boolean = false
)

data class Reading(
    val kind: ReadingKind,
    val displayReference: String,
    val segments: List<ReadingSegment>,
    val resolved: Boolean
)

data class DayReadings(
    val date: LocalDate,
    val title: String,
    val season: String,
    val readings: List<Reading>,
    val hasAlternates: Boolean
)

data class PassageVerse(
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val bookId: Long
)

data class FirstChapterInfo(
    val bookId: Long,
    val chapter: Int,
    val startVerse: Int,
    val endVerse: Int = startVerse
)

data class ReadingsDateRange(
    val minDate: LocalDate,
    val maxDate: LocalDate
)
