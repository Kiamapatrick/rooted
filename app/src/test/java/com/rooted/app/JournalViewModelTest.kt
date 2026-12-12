package com.rooted.app

import com.rooted.app.domain.model.JournalEntry
import com.rooted.app.domain.model.JournalTag
import com.rooted.app.domain.repository.JournalRepository
import com.rooted.app.feature.journal.JournalEditorViewModel
import com.rooted.app.feature.journal.JournalListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class FakeJournalRepository : JournalRepository {
    private val entries = mutableMapOf<Long, JournalEntry>()
    private val flow = MutableStateFlow<List<JournalEntry>>(emptyList())
    private var idCounter = 1L

    private fun emit() {
        flow.value = entries.values.sortedWith(compareByDescending<JournalEntry> { it.dateEpochDay }.thenByDescending { it.createdAtMillis })
    }

    override fun observeAll(): Flow<List<JournalEntry>> = flow

    override fun observeById(id: Long): Flow<JournalEntry?> {
        return flow.map { list -> list.find { it.id == id } }
    }

    override fun search(query: String, tag: JournalTag?): Flow<List<JournalEntry>> {
        return flow.map { list ->
            list.filter { entry ->
                val matchesQuery = query.isBlank() || entry.body.contains(query, ignoreCase = true)
                val matchesTag = tag == null || entry.tags.contains(tag)
                matchesQuery && matchesTag
            }
        }
    }

    override suspend fun upsert(entry: JournalEntry): Long {
        val id = if (entry.id == 0L) idCounter++ else entry.id
        val saved = entry.copy(id = id)
        entries[id] = saved
        emit()
        return id
    }

    override suspend fun delete(id: Long) {
        entries.remove(id)
        emit()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class JournalViewModelTest {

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
    fun newEntry_savesOnce_onSaveOrLeaving() = runTest {
        val repo = FakeJournalRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = JournalEditorViewModel(null, repo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setBody("Hello journal entry.")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.saveInternal()
        testDispatcher.scheduler.advanceUntilIdle()

        val all = repo.observeAll().first()
        assertEquals(1, all.size)
        assertEquals("Hello journal entry.", all[0].body)
        assertEquals(3, all[0].wordCount())

        collectJob.cancel()
    }

    @Test
    fun emptyEntry_notSaved() = runTest {
        val repo = FakeJournalRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = JournalEditorViewModel(null, repo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setBody("   ")
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.saveInternal()
        testDispatcher.scheduler.advanceUntilIdle()

        val all = repo.observeAll().first()
        assertTrue(all.isEmpty())

        collectJob.cancel()
    }

    @Test
    fun editEntry_updatesSameRow() = runTest {
        val repo = FakeJournalRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val initialId = repo.upsert(JournalEntry(dateEpochDay = 20000L, createdAtMillis = 1000L, updatedAtMillis = 1000L, body = "Initial"))

        val viewModel = JournalEditorViewModel(initialId, repo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.setBody("Updated body content.")
        viewModel.saveInternal()
        testDispatcher.scheduler.advanceUntilIdle()

        val all = repo.observeAll().first()
        assertEquals(1, all.size)
        assertEquals(initialId, all[0].id)
        assertEquals("Updated body content.", all[0].body)

        collectJob.cancel()
    }

    @Test
    fun searchAndTagFiltering_worksCorrectly() = runTest {
        val repo = FakeJournalRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))

        repo.upsert(JournalEntry(dateEpochDay = 20000L, createdAtMillis = 1000L, updatedAtMillis = 1000L, body = "Thankful for today", tags = setOf(JournalTag.GRATITUDE)))
        repo.upsert(JournalEntry(dateEpochDay = 20001L, createdAtMillis = 2000L, updatedAtMillis = 2000L, body = "Morning prayer", tags = setOf(JournalTag.PRAYER)))

        val listViewModel = JournalListViewModel(repo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            listViewModel.uiState.collect()
        }
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(2, listViewModel.uiState.value.entries.size)

        listViewModel.setSearchText("prayer")
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, listViewModel.uiState.value.entries.size)
        assertEquals("Morning prayer", listViewModel.uiState.value.entries[0].body)

        listViewModel.setSearchText("")
        listViewModel.setSelectedTag(JournalTag.GRATITUDE)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, listViewModel.uiState.value.entries.size)
        assertEquals("Thankful for today", listViewModel.uiState.value.entries[0].body)

        collectJob.cancel()
    }

    @Test
    fun wordCount_derivedCorrectly() = runTest {
        val repo = FakeJournalRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = JournalEditorViewModel(null, repo, clock)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setBody("One two three four five")
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(5, viewModel.uiState.value.wordCount)

        collectJob.cancel()
    }
}

private fun JournalEntry.wordCount(): Int {
    if (body.isBlank()) return 0
    return body.trim().split(Regex("\\s+")).size
}
