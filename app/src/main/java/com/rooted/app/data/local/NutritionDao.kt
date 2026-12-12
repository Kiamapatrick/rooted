package com.rooted.app.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.rooted.app.domain.model.MealSlot
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionDao {
    @Query("SELECT * FROM nutrition_logs WHERE dateEpochDay = :epochDay")
    fun observeDay(epochDay: Long): Flow<NutritionLogEntity?>

    @Query("SELECT * FROM nutrition_logs WHERE dateEpochDay = :epochDay")
    suspend fun getDay(epochDay: Long): NutritionLogEntity?

    @Query("SELECT * FROM nutrition_logs WHERE dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay")
    fun observeRange(startEpochDay: Long, endEpochDay: Long): Flow<List<NutritionLogEntity>>

    @Query(
        "INSERT OR IGNORE INTO nutrition_logs " +
            "(dateEpochDay, breakfast, lunch, dinner, snacks, proteinGrams, waterGlasses) " +
            "VALUES (:epochDay, 0, 0, 0, 0, 0, 0)"
    )
    suspend fun ensureDay(epochDay: Long)

    @Query("UPDATE nutrition_logs SET breakfast = MAX(0, breakfast + :delta) WHERE dateEpochDay = :epochDay")
    suspend fun updateBreakfast(epochDay: Long, delta: Int)

    @Query("UPDATE nutrition_logs SET lunch = MAX(0, lunch + :delta) WHERE dateEpochDay = :epochDay")
    suspend fun updateLunch(epochDay: Long, delta: Int)

    @Query("UPDATE nutrition_logs SET dinner = MAX(0, dinner + :delta) WHERE dateEpochDay = :epochDay")
    suspend fun updateDinner(epochDay: Long, delta: Int)

    @Query("UPDATE nutrition_logs SET snacks = MAX(0, snacks + :delta) WHERE dateEpochDay = :epochDay")
    suspend fun updateSnacks(epochDay: Long, delta: Int)

    @Query("UPDATE nutrition_logs SET proteinGrams = MAX(0, proteinGrams + :delta) WHERE dateEpochDay = :epochDay")
    suspend fun updateProtein(epochDay: Long, delta: Int)

    @Query("UPDATE nutrition_logs SET waterGlasses = MAX(0, waterGlasses + :delta) WHERE dateEpochDay = :epochDay")
    suspend fun updateWater(epochDay: Long, delta: Int)

    @Query("UPDATE nutrition_logs SET proteinGrams = MAX(0, :value) WHERE dateEpochDay = :epochDay")
    suspend fun setProtein(epochDay: Long, value: Int)

    @Query("UPDATE nutrition_logs SET waterGlasses = MAX(0, :value) WHERE dateEpochDay = :epochDay")
    suspend fun setWater(epochDay: Long, value: Int)

    @Transaction
    suspend fun adjustMeal(epochDay: Long, slot: MealSlot, delta: Int) {
        ensureDay(epochDay)
        when (slot) {
            MealSlot.BREAKFAST -> updateBreakfast(epochDay, delta)
            MealSlot.LUNCH -> updateLunch(epochDay, delta)
            MealSlot.DINNER -> updateDinner(epochDay, delta)
            MealSlot.SNACKS -> updateSnacks(epochDay, delta)
        }
    }

    @Transaction
    suspend fun adjustProtein(epochDay: Long, delta: Int) {
        ensureDay(epochDay)
        updateProtein(epochDay, delta)
    }

    @Transaction
    suspend fun adjustWater(epochDay: Long, delta: Int) {
        ensureDay(epochDay)
        updateWater(epochDay, delta)
    }

    @Transaction
    suspend fun setProteinValue(epochDay: Long, value: Int) {
        ensureDay(epochDay)
        setProtein(epochDay, value)
    }

    @Transaction
    suspend fun setWaterValue(epochDay: Long, value: Int) {
        ensureDay(epochDay)
        setWater(epochDay, value)
    }
}
