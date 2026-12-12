package com.rooted.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.core.base.UiState
import com.rooted.app.domain.repository.SobrietyRepository
import com.rooted.app.domain.util.ClockProvider
import com.rooted.app.domain.util.daysSince
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val days: Int? = null,
    val startDate: LocalDate? = null,
    val today: LocalDate = LocalDate.now()
) : UiState

class HomeViewModel(
    private val sobrietyRepository: SobrietyRepository,
    private val clockProvider: ClockProvider
) : ViewModel() {

    private val currentDate = MutableStateFlow(clockProvider.today())

    val uiState: StateFlow<HomeUiState> = combine(
        sobrietyRepository.sobriety,
        currentDate
    ) { sobriety, today ->
        if (sobriety == null) {
            HomeUiState(days = null, startDate = null, today = today)
        } else {
            val start = LocalDate.ofEpochDay(sobriety.startDateEpochDays)
            val days = daysSince(start.toEpochDay(), today.toEpochDay())
            HomeUiState(days = days, startDate = start, today = today)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun refresh() {
        currentDate.value = clockProvider.today()
    }

    fun setStartDate(date: LocalDate) {
        viewModelScope.launch {
            sobrietyRepository.setStartDate(date.toEpochDay())
            refresh()
        }
    }

    fun resetToday() {
        viewModelScope.launch {
            sobrietyRepository.reset(clockProvider.today().toEpochDay())
            refresh()
        }
    }

    companion object {
        fun provideFactory(
            sobrietyRepository: SobrietyRepository,
            clockProvider: ClockProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(sobrietyRepository, clockProvider) as T
            }
        }
    }
}