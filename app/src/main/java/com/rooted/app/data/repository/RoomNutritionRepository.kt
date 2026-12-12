package com.rooted.app.data.repository

import com.rooted.app.data.local.NutritionDao
import com.rooted.app.data.local.NutritionLogEntity
import com.rooted.app.data.local.toDomain
import com.rooted.app.domain.model.NutritionDay
import com.rooted.app.domain.repository.NutritionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomNutritionRepository(private val dao: NutritionDao) : NutritionRepository {
    override fun observeDay(epochDay: Long): Flow<NutritionDay?> {
        return dao.observeDay(epochDay).map { it?.toDomain() }
    }

    override fun observeRange(startEpochDay: Long, endEpochDay: Long): Flow<List<NutritionDay>> {
        return dao.observeRange(startEpochDay, endEpochDay).map { list -> list.map { it.toDomain() } }
    }

    private suspend fun updateField(epochDay: Long, update: (NutritionLogEntity) -> NutritionLogEntity) {
        val existing = dao.getDay(epochDay) ?: NutritionLogEntity(dateEpochDay = epochDay)
        val updated = update(existing)
        dao.insertOrUpdate(updated)
    }

    override suspend fun updateBreakfast(epochDay: Long, delta: Int) {
        updateField(epochDay) { it.copy(breakfast = (it.breakfast + delta).coerceAtLeast(0)) }
    }

    override suspend fun updateLunch(epochDay: Long, delta: Int) {
        updateField(epochDay) { it.copy(lunch = (it.lunch + delta).coerceAtLeast(0)) }
    }

    override suspend fun updateDinner(epochDay: Long, delta: Int) {
        updateField(epochDay) { it.copy(dinner = (it.dinner + delta).coerceAtLeast(0)) }
    }

    override suspend fun updateSnacks(epochDay: Long, delta: Int) {
        updateField(epochDay) { it.copy(snacks = (it.snacks + delta).coerceAtLeast(0)) }
    }

    override suspend fun addProtein(epochDay: Long, grams: Int) {
        updateField(epochDay) { it.copy(proteinGrams = (it.proteinGrams + grams).coerceAtLeast(0)) }
    }

    override suspend fun removeProtein(epochDay: Long, grams: Int) {
        updateField(epochDay) { it.copy(proteinGrams = (it.proteinGrams - grams).coerceAtLeast(0)) }
    }

    override suspend fun addWater(epochDay: Long) {
        updateField(epochDay) { it.copy(waterGlasses = it.waterGlasses + 1) }
    }

    override suspend fun removeWater(epochDay: Long) {
        updateField(epochDay) { it.copy(waterGlasses = (it.waterGlasses - 1).coerceAtLeast(0)) }
    }

    override suspend fun setProtein(epochDay: Long, grams: Int) {
        updateField(epochDay) { it.copy(proteinGrams = grams.coerceAtLeast(0)) }
    }

    override suspend fun setWater(epochDay: Long, glasses: Int) {
        updateField(epochDay) { it.copy(waterGlasses = glasses.coerceAtLeast(0)) }
    }
}
