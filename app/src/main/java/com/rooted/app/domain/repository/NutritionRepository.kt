package com.rooted.app.domain.repository

import com.rooted.app.domain.model.NutritionDay
import kotlinx.coroutines.flow.Flow

interface NutritionRepository {
    fun observeDay(epochDay: Long): Flow<NutritionDay?>
    fun observeRange(startEpochDay: Long, endEpochDay: Long): Flow<List<NutritionDay>>
    suspend fun updateBreakfast(epochDay: Long, delta: Int)
    suspend fun updateLunch(epochDay: Long, delta: Int)
    suspend fun updateDinner(epochDay: Long, delta: Int)
    suspend fun updateSnacks(epochDay: Long, delta: Int)
    suspend fun addProtein(epochDay: Long, grams: Int)
    suspend fun removeProtein(epochDay: Long, grams: Int)
    suspend fun addWater(epochDay: Long)
    suspend fun removeWater(epochDay: Long)
    suspend fun setProtein(epochDay: Long, grams: Int)
    suspend fun setWater(epochDay: Long, glasses: Int)
}
