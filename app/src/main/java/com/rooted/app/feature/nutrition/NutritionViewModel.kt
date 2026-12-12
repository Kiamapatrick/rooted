package com.rooted.app.feature.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rooted.app.core.base.UiState
import com.rooted.app.domain.repository.NutritionRepository
import com.rooted.app.domain.repository.SettingsRepository
import com.rooted.app.domain.util.ClockProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class NutritionUiState(
    val today: LocalDate = LocalDate.now(),
    val breakfast: Int = 0,
    val lunch: Int = 0,
    val dinner: Int = 0,
    val snacks: Int = 0,
    val proteinGrams: Int = 0,
    val proteinGoalGrams: Int = 100,
    val waterGlasses: Int = 0,
    val waterGoalGlasses: Int = 8,
    val weeklyMealDays: Int = 0,
    val weeklyProteinAverage: Int = 0,
    val weeklyWaterAverage: Int = 0,
    val lastProteinDelta: Int = 0
) : UiState

@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModel(
    private val nutritionRepository: NutritionRepository,
    private val settingsRepository: SettingsRepository,
    private val clockProvider: ClockProvider
) : ViewModel() {

    private val currentDate = MutableStateFlow(clockProvider.today())
    private val lastProteinDeltaFlow = MutableStateFlow(0)

    val uiState: StateFlow<NutritionUiState> = currentDate.flatMapLatest { today ->
        val startEpochDay = today.minusDays(6).toEpochDay()
        val endEpochDay = today.toEpochDay()
        combine(
            nutritionRepository.observeDay(endEpochDay),
            nutritionRepository.observeRange(startEpochDay, endEpochDay),
            settingsRepository.proteinGoalGrams,
            settingsRepository.waterGoalGlasses,
            lastProteinDeltaFlow
        ) { todayDay, rangeDays, proteinGoal, waterGoal, lastDelta ->
            val breakfast = todayDay?.breakfast ?: 0
            val lunch = todayDay?.lunch ?: 0
            val dinner = todayDay?.dinner ?: 0
            val snacks = todayDay?.snacks ?: 0
            val protein = todayDay?.proteinGrams ?: 0
            val water = todayDay?.waterGlasses ?: 0

            val activeDays = rangeDays.filter { it.totalMeals > 0 || it.proteinGrams > 0 || it.waterGlasses > 0 }
            val weeklyMealDays = activeDays.count { it.totalMeals > 0 }
            val weeklyProteinAverage = if (activeDays.isNotEmpty()) {
                activeDays.sumOf { it.proteinGrams } / activeDays.size
            } else 0
            val weeklyWaterAverage = if (activeDays.isNotEmpty()) {
                activeDays.sumOf { it.waterGlasses } / activeDays.size
            } else 0

            NutritionUiState(
                today = today,
                breakfast = breakfast,
                lunch = lunch,
                dinner = dinner,
                snacks = snacks,
                proteinGrams = protein,
                proteinGoalGrams = proteinGoal,
                waterGlasses = water,
                waterGoalGlasses = waterGoal,
                weeklyMealDays = weeklyMealDays,
                weeklyProteinAverage = weeklyProteinAverage,
                weeklyWaterAverage = weeklyWaterAverage,
                lastProteinDelta = lastDelta
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NutritionUiState()
    )

    fun refresh() {
        currentDate.value = clockProvider.today()
    }

    fun tapMeal(slot: MealSlot) {
        val todayEpochDay = currentDate.value.toEpochDay()
        viewModelScope.launch {
            when (slot) {
                MealSlot.BREAKFAST -> nutritionRepository.updateBreakfast(todayEpochDay, 1)
                MealSlot.LUNCH -> nutritionRepository.updateLunch(todayEpochDay, 1)
                MealSlot.DINNER -> nutritionRepository.updateDinner(todayEpochDay, 1)
                MealSlot.SNACKS -> nutritionRepository.updateSnacks(todayEpochDay, 1)
            }
        }
    }

    fun longPressMeal(slot: MealSlot) {
        val todayEpochDay = currentDate.value.toEpochDay()
        viewModelScope.launch {
            when (slot) {
                MealSlot.BREAKFAST -> nutritionRepository.updateBreakfast(todayEpochDay, -1)
                MealSlot.LUNCH -> nutritionRepository.updateLunch(todayEpochDay, -1)
                MealSlot.DINNER -> nutritionRepository.updateDinner(todayEpochDay, -1)
                MealSlot.SNACKS -> nutritionRepository.updateSnacks(todayEpochDay, -1)
            }
        }
    }

    fun addProtein(grams: Int) {
        val todayEpochDay = currentDate.value.toEpochDay()
        viewModelScope.launch {
            nutritionRepository.addProtein(todayEpochDay, grams)
            lastProteinDeltaFlow.value = grams
        }
    }

    fun removeProtein(grams: Int) {
        val todayEpochDay = currentDate.value.toEpochDay()
        viewModelScope.launch {
            nutritionRepository.removeProtein(todayEpochDay, grams)
            lastProteinDeltaFlow.value = 0
        }
    }

    fun undoLastProtein() {
        val delta = lastProteinDeltaFlow.value
        if (delta > 0) {
            removeProtein(delta)
        }
    }

    fun addWater() {
        val todayEpochDay = currentDate.value.toEpochDay()
        viewModelScope.launch {
            nutritionRepository.addWater(todayEpochDay)
        }
    }

    fun removeWater() {
        val todayEpochDay = currentDate.value.toEpochDay()
        viewModelScope.launch {
            nutritionRepository.removeWater(todayEpochDay)
        }
    }

    fun setProteinGoal(grams: Int) {
        viewModelScope.launch {
            settingsRepository.setProteinGoal(grams)
        }
    }

    fun setWaterGoal(glasses: Int) {
        viewModelScope.launch {
            settingsRepository.setWaterGoal(glasses)
        }
    }

    companion object {
        fun provideFactory(
            nutritionRepository: NutritionRepository,
            settingsRepository: SettingsRepository,
            clockProvider: ClockProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NutritionViewModel(nutritionRepository, settingsRepository, clockProvider) as T
            }
        }
    }
}
