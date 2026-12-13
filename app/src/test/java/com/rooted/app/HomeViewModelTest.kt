package com.rooted.app

import com.rooted.app.domain.model.BibleBook
import com.rooted.app.domain.model.BibleVerse
import com.rooted.app.domain.model.DayReadings
import com.rooted.app.domain.model.FirstChapterInfo
import com.rooted.app.domain.model.PassageVerse
import com.rooted.app.domain.model.Reading
import com.rooted.app.domain.model.ReadingKind
import com.rooted.app.domain.model.ReadingSegment
import com.rooted.app.domain.model.ReadingsDateRange
import com.rooted.app.domain.model.Sobriety
import com.rooted.app.domain.model.VerseOfTheDayText
import com.rooted.app.domain.repository.FaithRepository
import com.rooted.app.domain.repository.SobrietyRepository
import com.rooted.app.domain.util.ClockProvider
import com.rooted.app.feature.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class FakeSobrietyRepository : SobrietyRepository {
    private val _sobriety = MutableStateFlow<Sobriety?>(null)
    override val sobriety: Flow<Sobriety?> = _sobriety.asStateFlow()

    override suspend fun saveSobriety(sobriety: Sobriety) {
        _sobriety.value = sobriety
    }

    override suspend fun setStartDate(epochDay: Long) {
        _sobriety.value = Sobriety(startDateEpochDays = epochDay)
    }

    override suspend fun reset(epochDay: Long) {
        _sobriety.value = Sobriety(startDateEpochDays = epochDay)
    }
}

class FakeFaithRepository : FaithRepository {
    private val readingsByDate = mutableMapOf<LocalDate, DayReadings>()
    private val books = mutableListOf<BibleBook>()
    private val verses = mutableListOf<BibleVerse>()
    var verseOfTheDay: VerseOfTheDayText? = null

    fun setReadings(dayReadings: DayReadings) {
        readingsByDate[dayReadings.date] = dayReadings
    }

    fun setBooksAndVerses(bookList: List<BibleBook>, verseList: List<BibleVerse>) {
        books.clear()
        books.addAll(bookList)
        verses.clear()
        verses.addAll(verseList)
    }

    override fun observeBooks(): Flow<List<BibleBook>> = MutableStateFlow(books.toList())
    override fun observeBook(bookId: Long): Flow<BibleBook?> = MutableStateFlow(books.find { it.id == bookId })
    override fun observeChapterVerses(bookId: Long, chapter: Int): Flow<List<BibleVerse>> =
        MutableStateFlow(verses.filter { it.bookId == bookId && it.chapter == chapter }.sortedBy { it.verse })

    override suspend fun getVerseOfTheDayText(localDate: LocalDate): VerseOfTheDayText? = verseOfTheDay
    override fun observeAttribution(): Flow<String> = MutableStateFlow("")

    override suspend fun readingsFor(date: LocalDate): DayReadings? = readingsByDate[date]

    override suspend fun passageText(reading: Reading): List<PassageVerse> {
        if (!reading.resolved || reading.segments.isEmpty()) return emptyList()
        val result = mutableListOf<PassageVerse>()
        for (seg in reading.segments) {
            val book = books.find { it.usfmCode == seg.bookCode } ?: continue
            val matching = verses.filter { v ->
                v.bookId == book.id && (
                    (v.chapter > seg.chapter && v.chapter < seg.chapterEnd) ||
                        (v.chapter == seg.chapter && v.chapter == seg.chapterEnd && v.verse in seg.verseStart..seg.verseEnd) ||
                        (v.chapter == seg.chapter && v.chapter < seg.chapterEnd && v.verse >= seg.verseStart) ||
                        (v.chapter == seg.chapterEnd && v.chapter > seg.chapter && v.verse <= seg.verseEnd)
                    )
            }.sortedWith(compareBy({ it.chapter }, { it.verse }))
            matching.forEach { v ->
                result.add(
                    PassageVerse(
                        bookName = book.name,
                        chapter = v.chapter,
                        verse = v.verse,
                        text = v.text,
                        bookId = book.id
                    )
                )
            }
        }
        return result
    }

    override suspend fun firstChapterOf(reading: Reading): FirstChapterInfo? {
        if (!reading.resolved || reading.segments.isEmpty()) return null
        val seg = reading.segments.first()
        val book = books.find { it.usfmCode == seg.bookCode } ?: return null
        val endVerse = if (seg.chapterEnd == seg.chapter) seg.verseEnd else Int.MAX_VALUE
        return FirstChapterInfo(bookId = book.id, chapter = seg.chapter, startVerse = seg.verseStart, endVerse = endVerse)
    }

    override suspend fun readingsDateRange(): ReadingsDateRange? {
        val min = readingsByDate.keys.minOrNull() ?: return null
        val max = readingsByDate.keys.maxOrNull() ?: return null
        return ReadingsDateRange(min, max)
    }
}

class FakeClockProvider(private var fixedDate: LocalDate) : ClockProvider {
    override fun today(): LocalDate = fixedDate
    fun setDate(date: LocalDate) {
        fixedDate = date
    }

    override fun nowMillis(): Long =
        fixedDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialNullSobriety_returnsNullDays() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(null, viewModel.uiState.value.days)
        collectJob.cancel()
    }

    @Test
    fun setStartDate_computesCorrectDays() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setStartDate(LocalDate.of(2026, 6, 13)) // 3 days ago -> 2 completed days
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.days)
        assertEquals(LocalDate.of(2026, 6, 13), viewModel.uiState.value.startDate)
        collectJob.cancel()
    }

    @Test
    fun resetToday_resetsToZero() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setStartDate(LocalDate.of(2026, 6, 1))
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(14, viewModel.uiState.value.days)

        viewModel.resetToday()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.days)
        assertEquals(LocalDate.of(2026, 6, 15), viewModel.uiState.value.startDate)
        collectJob.cancel()
    }

    @Test
    fun refresh_whenDateAdvancesAfterMidnight_recomputesDays() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setStartDate(LocalDate.of(2026, 6, 13))
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.days)

        clock.setDate(LocalDate.of(2026, 6, 16))
        viewModel.refresh()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(3, viewModel.uiState.value.days)
        collectJob.cancel()
    }

    @Test
    fun setStartDate_futureDate_clampsToZeroDays() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setStartDate(LocalDate.of(2026, 6, 20))
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, viewModel.uiState.value.days)
        collectJob.cancel()
    }

    @Test
    fun uiState_populatesDayReadingsAndVerseOfTheDay() = runTest {
        val repository = FakeSobrietyRepository()
        val nutritionRepo = FakeNutritionRepository()
        val faithRepo = FakeFaithRepository()
        val date = LocalDate.of(2026, 12, 12)
        faithRepo.setReadings(
            DayReadings(
                date = date,
                title = "Feast of Our Lady of Guadalupe",
                season = "ADVENT",
                readings = listOf(
                    Reading(
                        kind = ReadingKind.GOSPEL,
                        displayReference = "Luke 1:26-38",
                        segments = listOf(ReadingSegment("LUK", 1, 26, 1, 38)),
                        resolved = true
                    )
                ),
                hasAlternates = false
            )
        )
        faithRepo.verseOfTheDay = VerseOfTheDayText("Psalms", "PSA", 23, 1, 1, "Yahweh is my shepherd.", 19L)
        val clock = FakeClockProvider(date)
        val viewModel = HomeViewModel(repository, nutritionRepo, faithRepo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Feast of Our Lady of Guadalupe", viewModel.uiState.value.dayReadings?.title)
        assertEquals("Psalms", viewModel.uiState.value.verseOfTheDay?.bookName)
        collectJob.cancel()
    }
}
