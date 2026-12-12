package com.rooted.app.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.core.base.UiState
import com.rooted.app.domain.model.JournalEntry
import com.rooted.app.domain.model.JournalTag
import com.rooted.app.domain.repository.JournalRepository
import com.rooted.app.domain.util.ClockProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

data class JournalEditorUiState(
    val entryId: Long = 0L,
    val date: LocalDate = LocalDate.now(),
    val body: String = "",
    val tags: Set<JournalTag> = emptySet(),
    val wordCount: Int = 0,
    val readingTimeMinutes: Int = 0,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
) : UiState

class JournalEditorViewModel(
    private val entryId: Long?,
    private val journalRepository: JournalRepository,
    private val clockProvider: ClockProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(JournalEditorUiState(date = clockProvider.today()))
    val uiState: StateFlow<JournalEditorUiState> = _uiState.asStateFlow()

    private var autoSaveJob: Job? = null
    private var persistedId: Long = entryId ?: 0L
    private var createdAtMillis: Long = System.currentTimeMillis()

    init {
        if (entryId != null && entryId > 0L) {
            viewModelScope.launch {
                val entry = journalRepository.observeById(entryId).first()
                if (entry != null) {
                    persistedId = entry.id
                    createdAtMillis = entry.createdAtMillis
                    _uiState.value = JournalEditorUiState(
                        entryId = entry.id,
                        date = LocalDate.ofEpochDay(entry.dateEpochDay),
                        body = entry.body,
                        tags = entry.tags,
                        wordCount = calculateWordCount(entry.body),
                        readingTimeMinutes = calculateReadingTime(entry.body)
                    )
                }
            }
        }
    }

    fun setBody(newBody: String) {
        val wordCount = calculateWordCount(newBody)
        val readingTime = calculateReadingTime(newBody)
        _uiState.value = _uiState.value.copy(
            body = newBody,
            wordCount = wordCount,
            readingTimeMinutes = readingTime
        )
        triggerAutoSave()
    }

    fun setDate(newDate: LocalDate) {
        _uiState.value = _uiState.value.copy(date = newDate)
        triggerAutoSave()
    }

    fun toggleTag(tag: JournalTag) {
        val currentTags = _uiState.value.tags.toMutableSet()
        if (currentTags.contains(tag)) {
            currentTags.remove(tag)
        } else {
            currentTags.add(tag)
        }
        _uiState.value = _uiState.value.copy(tags = currentTags)
        triggerAutoSave()
    }

    private fun triggerAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(800)
            saveInternal()
        }
    }

    suspend fun saveInternal() {
        val current = _uiState.value
        val trimmedBody = current.body.trim()
        if (trimmedBody.isEmpty()) {
            return
        }

        val now = System.currentTimeMillis()
        val entry = JournalEntry(
            id = persistedId,
            dateEpochDay = current.date.toEpochDay(),
            createdAtMillis = if (persistedId == 0L) now else createdAtMillis,
            updatedAtMillis = now,
            body = current.body,
            tags = current.tags
        )
        val newId = journalRepository.upsert(entry)
        if (persistedId == 0L && newId > 0L) {
            persistedId = newId
            _uiState.value = _uiState.value.copy(entryId = newId)
        }
        _uiState.value = _uiState.value.copy(isSaved = true)
    }

    fun onDelete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            if (persistedId > 0L) {
                journalRepository.delete(persistedId)
            }
            _uiState.value = _uiState.value.copy(isDeleted = true)
            onDeleted()
        }
    }

    private fun calculateWordCount(text: String): Int {
        if (text.isBlank()) return 0
        return text.trim().split(Regex("\\s+")).size
    }

    private fun calculateReadingTime(text: String): Int {
        val words = calculateWordCount(text)
        return maxOf(1, (words + 199) / 200)
    }

    companion object {
        fun provideFactory(
            entryId: Long?,
            journalRepository: JournalRepository,
            clockProvider: ClockProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return JournalEditorViewModel(entryId, journalRepository, clockProvider) as T
            }
        }
    }
}
