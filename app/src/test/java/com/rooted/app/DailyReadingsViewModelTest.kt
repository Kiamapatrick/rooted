package com.rooted.app

import com.rooted.app.domain.model.BibleBook
import com.rooted.app.domain.model.BibleVerse
import com.rooted.app.domain.model.DayReadings
import com.rooted.app.domain.model.Reading
import com.rooted.app.domain.model.ReadingKind
import com.rooted.app.domain.model.ReadingSegment
import com.rooted.app.domain.model.VerseOfTheDayText
import com.rooted.app.feature.faith.DailyReadingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class DailyReadingsViewModelTest {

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
    fun defaultDate_usesClockProviderTodayAndLoadsReadings() = runTest {
        val faithRepo = FakeFaithRepository()
        val luke = BibleBook(42L, "LUK", "Luke", "NT", 49, 24)
        faithRepo.setBooksAndVerses(
            listOf(luke),
            listOf(BibleVerse(42L, 1, 26, "In the sixth month..."))
        )
        val today = LocalDate.of(2026, 12, 12)
        faithRepo.setReadings(
            DayReadings(
                date = today,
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
        val clock = FakeClockProvider(today)

        val vm = DailyReadingsViewModel(null, faithRepo, clock)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(today, vm.uiState.value.selectedDate)
        assertEquals("Feast of Our Lady of Guadalupe", vm.uiState.value.dayReadings?.title)
        assertEquals(1, vm.uiState.value.readingItems.size)
        assertEquals(1, vm.uiState.value.readingItems[0].verses.size)

        vm.nextDay()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(today.plusDays(1), vm.uiState.value.selectedDate)
        assertNull(vm.uiState.value.dayReadings)
        assertNotNull(vm.uiState.value.verseOfTheDay)

        vm.previousDay()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(today, vm.uiState.value.selectedDate)
        assertNotNull(vm.uiState.value.dayReadings)

        job.cancel()
    }
}
