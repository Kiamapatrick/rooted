package com.rooted.app.feature.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.core.base.UiState
import com.rooted.app.domain.model.DayReadings
import com.rooted.app.domain.model.VerseOfTheDayText
import com.rooted.app.domain.repository.FaithRepository
import com.rooted.app.domain.repository.NutritionRepository
import com.rooted.app.domain.repository.SobrietyRepository
import com.rooted.app.domain.util.ClockProvider
import com.rooted.app.domain.util.elapsedSince
import com.rooted.app.domain.util.startMillisFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeUiState(
    val days: Int? = null,
    val startDate: LocalDate? = null,
    val startMillis: Long? = null,
    val today: LocalDate = LocalDate.now(),
    val mealsSummary: String? = null,
    val verseOfTheDay: VerseOfTheDayText? = null,
    val dayReadings: DayReadings? = null
) : UiState

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val sobrietyRepository: SobrietyRepository,
    private val nutritionRepository: NutritionRepository,
    private val faithRepository: FaithRepository,
    private val clockProvider: ClockProvider
) : ViewModel() {

    private val currentDate = MutableStateFlow(clockProvider.today())

    val uiState: StateFlow<HomeUiState> = currentDate.flatMapLatest { today ->
        flow {
            val vod = faithOrNull { faithRepository.getVerseOfTheDayText(today) }
            val readings = faithOrNull { faithRepository.readingsFor(today) }
            emit(Pair(vod, readings))
        }.combine(
            combine(
                sobrietyRepository.sobriety,
                nutritionRepository.observeDay(today.toEpochDay())
            ) { sobriety, nutritionDay -> Pair(sobriety, nutritionDay) }
        ) { (vod, readings), (sobriety, nutritionDay) ->
            val start = sobriety?.let { LocalDate.ofEpochDay(it.startDateEpochDays) }
            val startMillis = sobriety?.let { startMillisFor(it.startDateEpochDays, it.startedAtMillis) }
            val days = startMillis?.let { elapsedSince(it, clockProvider.nowMillis()).days.toInt() }
            val totalMeals = nutritionDay?.totalMeals ?: 0
            val mealsSummary = if (totalMeals > 0) {
                "$totalMeals ${if (totalMeals == 1) "meal" else "meals"} logged"
            } else {
                null
            }
            HomeUiState(
                days = days,
                startDate = start,
                startMillis = startMillis,
                today = today,
                mealsSummary = mealsSummary,
                verseOfTheDay = vod,
                dayReadings = readings
            )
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
            sobrietyRepository.saveSobriety(
                com.rooted.app.domain.model.Sobriety(
                    startDateEpochDays = clockProvider.today().toEpochDay(),
                    startedAtMillis = clockProvider.nowMillis()
                )
            )
            refresh()
        }
    }

    private suspend fun <T> faithOrNull(block: suspend () -> T?): T? =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("HomeViewModel", "Faith content unavailable", e)
            null
        }

    companion object {
        fun provideFactory(
            sobrietyRepository: SobrietyRepository,
            nutritionRepository: NutritionRepository,
            faithRepository: FaithRepository,
            clockProvider: ClockProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(sobrietyRepository, nutritionRepository, faithRepository, clockProvider) as T
            }
        }
    }
}
