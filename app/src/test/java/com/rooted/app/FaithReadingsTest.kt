package com.rooted.app

import com.rooted.app.domain.model.BibleBook
import com.rooted.app.domain.model.BibleVerse
import com.rooted.app.domain.model.DayReadings
import com.rooted.app.domain.model.Reading
import com.rooted.app.domain.model.ReadingKind
import com.rooted.app.domain.model.ReadingSegment
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FaithReadingsTest {

    private fun createPopulatedRepo(): FakeFaithRepository {
        val repo = FakeFaithRepository()
        val genesis = BibleBook(id = 1L, usfmCode = "GEN", name = "Genesis", testament = "OT", orderIndex = 1, chapterCount = 50)
        val luke = BibleBook(id = 42L, usfmCode = "LUK", name = "Luke", testament = "NT", orderIndex = 49, chapterCount = 24)
        repo.setBooksAndVerses(
            bookList = listOf(genesis, luke),
            verseList = listOf(
                BibleVerse(1L, 1, 1, "In the beginning God created the heavens and the earth."),
                BibleVerse(1L, 1, 2, "The earth was formless and empty."),
                BibleVerse(1L, 1, 31, "God saw everything that he had made."),
                BibleVerse(1L, 2, 1, "The heavens and the earth were finished."),
                BibleVerse(1L, 2, 2, "On the seventh day God finished his work."),
                BibleVerse(42L, 1, 26, "Now in the sixth month, the angel Gabriel was sent from God."),
                BibleVerse(42L, 1, 27, "to a virgin pledged to be married to a man whose name was Joseph.")
            )
        )

        val dateInRange = LocalDate.of(2026, 12, 12)
        repo.setReadings(
            DayReadings(
                date = dateInRange,
                title = "Feast of Our Lady of Guadalupe",
                season = "ADVENT",
                hasAlternates = false,
                readings = listOf(
                    Reading(
                        kind = ReadingKind.FIRST_READING,
                        displayReference = "Zechariah 2:14-17",
                        segments = emptyList(),
                        resolved = false
                    ),
                    Reading(
                        kind = ReadingKind.GOSPEL,
                        displayReference = "Luke 1:26-27",
                        segments = listOf(ReadingSegment("LUK", 1, 26, 1, 27)),
                        resolved = true
                    )
                )
            )
        )

        val multiChapterDate = LocalDate.of(2027, 3, 27)
        repo.setReadings(
            DayReadings(
                date = multiChapterDate,
                title = "Easter Vigil",
                season = "EASTER",
                hasAlternates = true,
                readings = listOf(
                    Reading(
                        kind = ReadingKind.FIRST_READING,
                        displayReference = "Genesis 1:1—2:2",
                        segments = listOf(ReadingSegment("GEN", 1, 1, 2, 2)),
                        resolved = true
                    )
                )
            )
        )

        return repo
    }

    @Test
    fun readingsFor_dateInsideCoveredRange_returnsDayReadings() = runTest {
        val repo = createPopulatedRepo()
        val result = repo.readingsFor(LocalDate.of(2026, 12, 12))

        assertNotNull(result)
        assertEquals("Feast of Our Lady of Guadalupe", result?.title)
        assertEquals("ADVENT", result?.season)
        assertEquals(2, result?.readings?.size)
        assertFalse(result?.hasAlternates == true)
    }

    @Test
    fun readingsFor_dateOutsideCoveredRange_returnsNull() = runTest {
        val repo = createPopulatedRepo()
        assertNull(repo.readingsFor(LocalDate.of(2025, 1, 1)))
        assertNull(repo.readingsFor(LocalDate.of(2030, 6, 1)))
    }

    @Test
    fun unresolvedReading_withEmptySegments_returnsEmptyPassageAndNullFirstChapter() = runTest {
        val repo = createPopulatedRepo()
        val day = repo.readingsFor(LocalDate.of(2026, 12, 12))!!
        val unresolved = day.readings[0]

        assertFalse(unresolved.resolved)
        assertTrue(unresolved.segments.isEmpty())
        assertTrue(repo.passageText(unresolved).isEmpty())
        assertNull(repo.firstChapterOf(unresolved))
    }

    @Test
    fun multiChapterReading_returnsOrderedVersesAcrossChaptersAndFirstChapterInfo() = runTest {
        val repo = createPopulatedRepo()
        val day = repo.readingsFor(LocalDate.of(2027, 3, 27))!!
        val reading = day.readings[0]

        assertTrue(reading.resolved)
        val verses = repo.passageText(reading)
        assertEquals(5, verses.size)
        assertEquals(listOf(1 to 1, 1 to 2, 1 to 31, 2 to 1, 2 to 2), verses.map { it.chapter to it.verse })
        assertTrue(verses.all { it.bookName == "Genesis" })

        val firstChapter = repo.firstChapterOf(reading)
        assertNotNull(firstChapter)
        assertEquals(1L, firstChapter?.bookId)
        assertEquals(1, firstChapter?.chapter)
        assertEquals(1, firstChapter?.startVerse)
        assertEquals(Int.MAX_VALUE, firstChapter?.endVerse)
    }
}
