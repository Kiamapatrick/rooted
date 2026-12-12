package com.rooted.app.feature.faith

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.core.base.UiState
import com.rooted.app.domain.model.DayReadings
import com.rooted.app.domain.model.FirstChapterInfo
import com.rooted.app.domain.model.PassageVerse
import com.rooted.app.domain.model.Reading
import com.rooted.app.domain.model.ReadingsDateRange
import com.rooted.app.domain.model.VerseOfTheDayText
import com.rooted.app.domain.repository.FaithRepository
import com.rooted.app.domain.util.ClockProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class ReadingDisplayItem(
    val reading: Reading,
    val verses: List<PassageVerse>,
    val firstChapter: FirstChapterInfo?
)

data class DailyReadingsUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val dayReadings: DayReadings? = null,
    val readingItems: List<ReadingDisplayItem> = emptyList(),
    val dateRange: ReadingsDateRange? = null,
    val verseOfTheDay: VerseOfTheDayText? = null,
    val isLoading: Boolean = true
) : UiState

@OptIn(ExperimentalCoroutinesApi::class)
class DailyReadingsViewModel(
    initialDate: LocalDate?,
    private val faithRepository: FaithRepository,
    clockProvider: ClockProvider
) : ViewModel() {

    private val initialSelectedDate = initialDate ?: clockProvider.today()
    private val selectedDateFlow = MutableStateFlow(initialSelectedDate)

    val uiState: StateFlow<DailyReadingsUiState> = selectedDateFlow.flatMapLatest { date ->
        flow {
            val range = faithRepository.readingsDateRange()
            val dayReadings = faithRepository.readingsFor(date)
            val items = if (dayReadings != null) {
                dayReadings.readings.map { reading ->
                    val verses = if (reading.resolved) faithRepository.passageText(reading) else emptyList()
                    val firstChapter = if (reading.resolved) faithRepository.firstChapterOf(reading) else null
                    ReadingDisplayItem(
                        reading = reading,
                        verses = verses,
                        firstChapter = firstChapter
                    )
                }
            } else {
                emptyList()
            }
            val vod = if (dayReadings == null) {
                faithRepository.getVerseOfTheDayText(date)
            } else {
                null
            }
            emit(
                DailyReadingsUiState(
                    selectedDate = date,
                    dayReadings = dayReadings,
                    readingItems = items,
                    dateRange = range,
                    verseOfTheDay = vod,
                    isLoading = false
                )
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailyReadingsUiState(selectedDate = initialSelectedDate, isLoading = true)
    )

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
    }

    fun previousDay() {
        selectedDateFlow.value = selectedDateFlow.value.minusDays(1)
    }

    fun nextDay() {
        selectedDateFlow.value = selectedDateFlow.value.plusDays(1)
    }

    companion object {
        fun provideFactory(
            initialDate: LocalDate?,
            faithRepository: FaithRepository,
            clockProvider: ClockProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DailyReadingsViewModel(initialDate, faithRepository, clockProvider) as T
            }
        }
    }
}
