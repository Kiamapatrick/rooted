package com.rooted.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionDao {
    @Query("SELECT * FROM nutrition_logs WHERE dateEpochDay = :epochDay")
    fun observeDay(epochDay: Long): Flow<NutritionLogEntity?>

    @Query("SELECT * FROM nutrition_logs WHERE dateEpochDay = :epochDay")
    suspend fun getDay(epochDay: Long): NutritionLogEntity?

    @Query("SELECT * FROM nutrition_logs WHERE dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay")
    fun observeRange(startEpochDay: Long, endEpochDay: Long): Flow<List<NutritionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entity: NutritionLogEntity)
}
