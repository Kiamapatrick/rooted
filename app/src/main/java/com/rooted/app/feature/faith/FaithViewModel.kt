package com.rooted.app.feature.faith

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.core.base.UiState
import com.rooted.app.domain.model.BibleBook
import com.rooted.app.domain.repository.FaithRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class FaithUiState(
    val books: List<BibleBook> = emptyList(),
    val attribution: String = "Scripture: World English Bible, Catholic edition (public domain)."
) : UiState

class FaithViewModel(
    private val faithRepository: FaithRepository
) : ViewModel() {

    val uiState: StateFlow<FaithUiState> = faithRepository.observeBooks().map { books ->
        FaithUiState(books = books)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FaithUiState()
    )

    companion object {
        fun provideFactory(faithRepository: FaithRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FaithViewModel(faithRepository) as T
                }
            }
    }
}
