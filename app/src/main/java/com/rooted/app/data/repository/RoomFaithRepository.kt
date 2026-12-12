package com.rooted.app.data.repository

import com.rooted.app.data.local.FaithDao
import com.rooted.app.data.local.toDomain
import com.rooted.app.domain.model.BibleBook
import com.rooted.app.domain.model.BibleVerse
import com.rooted.app.domain.model.DayReadings
import com.rooted.app.domain.model.FirstChapterInfo
import com.rooted.app.domain.model.PassageVerse
import com.rooted.app.domain.model.Reading
import com.rooted.app.domain.model.ReadingKind
import com.rooted.app.domain.model.ReadingSegment
import com.rooted.app.domain.model.ReadingsDateRange
import com.rooted.app.domain.model.VerseOfTheDayText
import com.rooted.app.domain.repository.FaithRepository
import com.rooted.app.domain.repository.resolveDayOfYear
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class RoomFaithRepository(private val dao: FaithDao) : FaithRepository {
    override fun observeBooks(): Flow<List<BibleBook>> {
        return dao.observeBooks().map { list -> list.map { it.toDomain() } }
    }

    override fun observeBook(bookId: Long): Flow<BibleBook?> {
        return dao.observeBook(bookId).map { it?.toDomain() }
    }

    override fun observeChapterVerses(bookId: Long, chapter: Int): Flow<List<BibleVerse>> {
        return dao.observeChapterVerses(bookId, chapter).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getVerseOfTheDayText(localDate: LocalDate): VerseOfTheDayText? {
        val dayOfYear = resolveDayOfYear(localDate)
        val vod = dao.getVerseOfTheDay(dayOfYear) ?: return null
        val book = dao.getBookByCode(vod.bookCode) ?: return null
        val verses = dao.observeChapterVerses(book.id, vod.chapter).firstOrNull() ?: emptyList()
        val targetVerses = verses.filter { it.verse in vod.verseStart..vod.verseEnd }
        if (targetVerses.isEmpty()) return null
        val combinedText = targetVerses.joinToString(" ") { it.text }
        return VerseOfTheDayText(
            bookName = book.name,
            bookCode = book.usfmCode,
            chapter = vod.chapter,
            verseStart = vod.verseStart,
            verseEnd = vod.verseEnd,
            text = combinedText,
            bookId = book.id
        )
    }

    override fun observeAttribution(): Flow<String> {
        return dao.observeAttribution().map { it ?: "Scripture: World English Bible, Catholic edition (public domain)." }
    }

    override suspend fun readingsFor(date: LocalDate): DayReadings? {
        val dateIso = date.toString()
        val entities = dao.getReadingsForDate(dateIso)
        if (entities.isEmpty()) return null

        val firstEntity = entities.first()
        val readingsList = entities.map { readingEntity ->
            val segmentEntities = dao.getReadingSegments(dateIso, readingEntity.position)
            val segments = segmentEntities.map {
                ReadingSegment(
                    bookCode = it.bookCode,
                    chapter = it.chapter,
                    verseStart = it.verseStart,
                    chapterEnd = it.chapterEnd,
                    verseEnd = it.verseEnd,
                    wholePsalm = it.wholePsalm
                )
            }
            val kind = runCatching { ReadingKind.valueOf(readingEntity.kind) }.getOrDefault(ReadingKind.FIRST_READING)
            Reading(
                kind = kind,
                displayReference = readingEntity.displayReference,
                segments = segments,
                resolved = segments.isNotEmpty()
            )
        }

        return DayReadings(
            date = date,
            title = firstEntity.title,
            season = firstEntity.season,
            readings = readingsList,
            hasAlternates = firstEntity.hasAlternates
        )
    }

    override suspend fun passageText(reading: Reading): List<PassageVerse> {
        if (!reading.resolved || reading.segments.isEmpty()) return emptyList()

        val result = mutableListOf<PassageVerse>()
        for (segment in reading.segments) {
            val bookEntity = dao.getBookByCode(segment.bookCode) ?: continue
            val verseEntities = dao.getVersesForSegment(
                bookId = bookEntity.id,
                ch1 = segment.chapter,
                v1 = segment.verseStart,
                ch2 = segment.chapterEnd,
                v2 = segment.verseEnd
            )
            for (ve in verseEntities) {
                result.add(
                    PassageVerse(
                        bookName = bookEntity.name,
                        chapter = ve.chapter,
                        verse = ve.verse,
                        text = ve.text,
                        bookId = bookEntity.id
                    )
                )
            }
        }
        return result
    }

    override suspend fun firstChapterOf(reading: Reading): FirstChapterInfo? {
        if (!reading.resolved || reading.segments.isEmpty()) return null
        val firstSeg = reading.segments.first()
        val bookEntity = dao.getBookByCode(firstSeg.bookCode) ?: return null
        val endVerse = if (firstSeg.chapterEnd == firstSeg.chapter) firstSeg.verseEnd else Int.MAX_VALUE
        return FirstChapterInfo(
            bookId = bookEntity.id,
            chapter = firstSeg.chapter,
            startVerse = firstSeg.verseStart,
            endVerse = endVerse
        )
    }

    override suspend fun readingsDateRange(): ReadingsDateRange? {
        val minStr = dao.getMinReadingsDate() ?: return null
        val maxStr = dao.getMaxReadingsDate() ?: return null
        return runCatching {
            ReadingsDateRange(
                minDate = LocalDate.parse(minStr),
                maxDate = LocalDate.parse(maxStr)
            )
        }.getOrNull()
    }
}
