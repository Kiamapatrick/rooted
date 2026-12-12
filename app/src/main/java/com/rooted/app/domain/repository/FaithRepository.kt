package com.rooted.app.domain.repository

import com.rooted.app.domain.model.BibleBook
import com.rooted.app.domain.model.BibleVerse
import com.rooted.app.domain.model.DayReadings
import com.rooted.app.domain.model.FirstChapterInfo
import com.rooted.app.domain.model.PassageVerse
import com.rooted.app.domain.model.Reading
import com.rooted.app.domain.model.ReadingsDateRange
import com.rooted.app.domain.model.VerseOfTheDayText
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface FaithRepository {
    fun observeBooks(): Flow<List<BibleBook>>
    fun observeBook(bookId: Long): Flow<BibleBook?>
    fun observeChapterVerses(bookId: Long, chapter: Int): Flow<List<BibleVerse>>
    suspend fun getVerseOfTheDayText(localDate: LocalDate): VerseOfTheDayText?
    fun observeAttribution(): Flow<String>

    suspend fun readingsFor(date: LocalDate): DayReadings?
    suspend fun passageText(reading: Reading): List<PassageVerse>
    suspend fun firstChapterOf(reading: Reading): FirstChapterInfo?
    suspend fun readingsDateRange(): ReadingsDateRange?
}

fun resolveDayOfYear(date: LocalDate): Int {
    return if (date.isLeapYear) {
        if (date.monthValue == 2 && date.dayOfMonth == 29) 60 else date.dayOfYear
    } else {
        if (date.monthValue == 12 && date.dayOfMonth == 31) {
            365
        } else {
            val doy = date.dayOfYear
            if (doy >= 60) doy + 1 else doy
        }
    }
}
