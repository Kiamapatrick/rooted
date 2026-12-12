package com.rooted.app.data.repository

import com.rooted.app.data.local.NutritionDao
import com.rooted.app.data.local.toDomain
import com.rooted.app.domain.model.NutritionDay
import com.rooted.app.domain.repository.NutritionRepository
import com.rooted.app.feature.nutrition.MealSlot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomNutritionRepository(private val dao: NutritionDao) : NutritionRepository {
    override fun observeDay(epochDay: Long): Flow<NutritionDay?> {
        return dao.observeDay(epochDay).map { it?.toDomain() }
    }

    override fun observeRange(startEpochDay: Long, endEpochDay: Long): Flow<List<NutritionDay>> {
        return dao.observeRange(startEpochDay, endEpochDay).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun adjustMeal(epochDay: Long, slot: MealSlot, delta: Int) {
        dao.adjustMeal(epochDay, slot, delta)
    }

    override suspend fun adjustProtein(epochDay: Long, delta: Int) {
        dao.adjustProtein(epochDay, delta)
    }

    override suspend fun adjustWater(epochDay: Long, delta: Int) {
        dao.adjustWater(epochDay, delta)
    }

    override suspend fun setProtein(epochDay: Long, grams: Int) {
        dao.setProteinValue(epochDay, grams)
    }

    override suspend fun setWater(epochDay: Long, glasses: Int) {
        dao.setWaterValue(epochDay, glasses)
    }
}
