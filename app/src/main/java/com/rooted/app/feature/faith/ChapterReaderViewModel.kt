package com.rooted.app.feature.faith

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.core.base.UiState
import com.rooted.app.domain.model.BibleBook
import com.rooted.app.domain.model.BibleVerse
import com.rooted.app.domain.repository.FaithRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ChapterReaderUiState(
    val book: BibleBook? = null,
    val chapter: Int = 1,
    val verses: List<BibleVerse> = emptyList()
) : UiState

class ChapterReaderViewModel(
    private val bookId: Long,
    private val initialChapter: Int,
    private val faithRepository: FaithRepository
) : ViewModel() {

    val uiState: StateFlow<ChapterReaderUiState> = combine(
        faithRepository.observeBook(bookId),
        faithRepository.observeChapterVerses(bookId, initialChapter)
    ) { book, verses ->
        ChapterReaderUiState(
            book = book,
            chapter = initialChapter,
            verses = verses
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ChapterReaderUiState()
    )

    companion object {
        fun provideFactory(
            bookId: Long,
            chapter: Int,
            faithRepository: FaithRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ChapterReaderViewModel(bookId, chapter, faithRepository) as T
            }
        }
    }
}
