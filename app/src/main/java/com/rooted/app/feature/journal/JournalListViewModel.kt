package com.rooted.app.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.core.base.UiState
import com.rooted.app.domain.model.JournalEntry
import com.rooted.app.domain.model.JournalTag
import com.rooted.app.domain.repository.JournalRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class JournalListUiState(
    val entries: List<JournalEntry> = emptyList(),
    val searchText: String = "",
    val selectedTag: JournalTag? = null
) : UiState

@OptIn(FlowPreview::class)
class JournalListViewModel(
    private val journalRepository: JournalRepository
) : ViewModel() {

    private val searchTextFlow = MutableStateFlow("")
    private val selectedTagFlow = MutableStateFlow<JournalTag?>(null)

    private val debouncedSearch = searchTextFlow
        .debounce(250)
        .distinctUntilChanged()

    val uiState: StateFlow<JournalListUiState> = combine(
        debouncedSearch,
        selectedTagFlow,
        searchTextFlow
    ) { query, tag, currentTyping ->
        Triple(query, tag, currentTyping)
    }.flatMapLatest { (query, tag, _) ->
        journalRepository.search(query, tag)
    }.combine(
        combine(searchTextFlow, selectedTagFlow) { q, t -> Pair(q, t) }
    ) { entries, (q, t) ->
        JournalListUiState(
            entries = entries,
            searchText = q,
            selectedTag = t
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JournalListUiState()
    )

    fun setSearchText(text: String) {
        searchTextFlow.value = text
    }

    fun setSelectedTag(tag: JournalTag?) {
        selectedTagFlow.value = tag
    }

    companion object {
        fun provideFactory(journalRepository: JournalRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return JournalListViewModel(journalRepository) as T
                }
            }
    }
}
