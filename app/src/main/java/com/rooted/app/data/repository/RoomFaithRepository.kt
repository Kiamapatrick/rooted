package com.rooted.app.data.repository

import com.rooted.app.data.local.FaithDao
import com.rooted.app.data.local.toDomain
import com.rooted.app.domain.model.BibleBook
import com.rooted.app.domain.model.BibleVerse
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
}
