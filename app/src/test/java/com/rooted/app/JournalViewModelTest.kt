package com.rooted.app

import com.rooted.app.domain.model.JournalEntry
import com.rooted.app.domain.model.JournalTag
import com.rooted.app.domain.repository.JournalRepository
import com.rooted.app.domain.repository.escapeLikeQuery
import com.rooted.app.feature.journal.JournalEditorViewModel
import com.rooted.app.feature.journal.JournalListViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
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
        val escaped = escapeLikeQuery(query)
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
    private val testScope = CoroutineScope(SupervisorJob() + testDispatcher)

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
        val viewModel = JournalEditorViewModel(null, repo, clock, testScope)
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
    fun delete_doesNotResurrectEntry() = runTest {
        val repo = FakeJournalRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val initialId = repo.upsert(JournalEntry(dateEpochDay = 20000L, createdAtMillis = 1000L, updatedAtMillis = 1000L, body = "To delete"))

        val viewModel = JournalEditorViewModel(initialId, repo, clock, testScope)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        testDispatcher.scheduler.advanceUntilIdle()

        var deletedCalled = false
        viewModel.onDelete {
            deletedCalled = true
        }
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(deletedCalled)

        viewModel.saveInternal()
        testDispatcher.scheduler.advanceUntilIdle()

        val all = repo.observeAll().first()
        assertTrue(all.isEmpty())

        collectJob.cancel()
    }

    @Test
    fun rapidSaves_createOneRow() = runTest {
        val repo = FakeJournalRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = JournalEditorViewModel(null, repo, clock, testScope)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setBody("Rapid save test")
        testDispatcher.scheduler.advanceUntilIdle()

        kotlinx.coroutines.coroutineScope {
            launch { viewModel.saveInternal() }
            launch { viewModel.saveInternal() }
        }
        testDispatcher.scheduler.advanceUntilIdle()

        val all = repo.observeAll().first()
        assertEquals(1, all.size)

        collectJob.cancel()
    }

    @Test
    fun flush_savesUnsavedText() = runTest {
        val repo = FakeJournalRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))
        val viewModel = JournalEditorViewModel(null, repo, clock, testScope)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.setBody("Typed just now without waiting")
        viewModel.flush()
        testDispatcher.scheduler.advanceUntilIdle()

        val all = repo.observeAll().first()
        assertEquals(1, all.size)
        assertEquals("Typed just now without waiting", all[0].body)

        collectJob.cancel()
    }

    @Test
    fun searchEscaping_matchesLiteralsOnly() = runTest {
        val repo = FakeJournalRepository()
        val clock = FakeClockProvider(LocalDate.of(2026, 6, 15))

        repo.upsert(JournalEntry(dateEpochDay = 20000L, createdAtMillis = 1000L, updatedAtMillis = 1000L, body = "100% committed"))
        repo.upsert(JournalEntry(dateEpochDay = 20001L, createdAtMillis = 2000L, updatedAtMillis = 2000L, body = "under_score test"))
        repo.upsert(JournalEntry(dateEpochDay = 20002L, createdAtMillis = 3000L, updatedAtMillis = 3000L, body = "normal text"))

        val listViewModel = JournalListViewModel(repo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            listViewModel.uiState.collect()
        }
        testDispatcher.scheduler.advanceUntilIdle()

        listViewModel.setSearchText("%")
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, listViewModel.uiState.value.entries.size)
        assertTrue(listViewModel.uiState.value.entries[0].body.contains("100%"))

        listViewModel.setSearchText("_")
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, listViewModel.uiState.value.entries.size)
        assertTrue(listViewModel.uiState.value.entries[0].body.contains("under_score"))

        collectJob.cancel()
    }
}

private fun JournalEntry.wordCount(): Int {
    if (body.isBlank()) return 0
    return body.trim().split(Regex("\\s+")).size
}
