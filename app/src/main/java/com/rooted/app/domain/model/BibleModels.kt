package com.rooted.app.domain.model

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
