package com.rooted.app.domain.repository

import com.rooted.app.domain.model.NutritionDay
import com.rooted.app.feature.nutrition.MealSlot
import kotlinx.coroutines.flow.Flow

interface NutritionRepository {
    fun observeDay(epochDay: Long): Flow<NutritionDay?>
    fun observeRange(startEpochDay: Long, endEpochDay: Long): Flow<List<NutritionDay>>
    suspend fun adjustMeal(epochDay: Long, slot: MealSlot, delta: Int)
    suspend fun adjustProtein(epochDay: Long, delta: Int)
    suspend fun adjustWater(epochDay: Long, delta: Int)
    suspend fun setProtein(epochDay: Long, grams: Int)
    suspend fun setWater(epochDay: Long, glasses: Int)
}
