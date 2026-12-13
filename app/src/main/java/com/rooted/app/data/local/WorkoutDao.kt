package com.rooted.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_days WHERE dateEpochDay BETWEEN :start AND :end ORDER BY dateEpochDay")
    fun observeDays(start: Long, end: Long): Flow<List<WorkoutDayEntity>>

    @Query("SELECT * FROM set_logs WHERE dateEpochDay = :epochDay ORDER BY exerciseId, setIndex")
    fun observeSets(epochDay: Long): Flow<List<SetLogEntity>>

    @Upsert
    suspend fun upsertDay(day: WorkoutDayEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDayIfAbsent(day: WorkoutDayEntity)

    @Upsert
    suspend fun upsertSet(set: SetLogEntity)

    @Transaction
    suspend fun logSet(day: WorkoutDayEntity, set: SetLogEntity) {
        upsertDay(day)
        upsertSet(set)
    }

    @Query("DELETE FROM set_logs WHERE dateEpochDay = :epochDay AND exerciseId = :exerciseId AND setIndex = :setIndex")
    suspend fun deleteSet(epochDay: Long, exerciseId: String, setIndex: Int)

    @Query("SELECT COUNT(*) FROM set_logs WHERE dateEpochDay = :epochDay")
    suspend fun countSets(epochDay: Long): Int

    @Query("DELETE FROM workout_days WHERE dateEpochDay = :epochDay")
    suspend fun deleteDay(epochDay: Long)

    @Transaction
    suspend fun undoSet(epochDay: Long, exerciseId: String, setIndex: Int) {
        deleteSet(epochDay, exerciseId, setIndex)
        if (countSets(epochDay) == 0) deleteDay(epochDay)
    }
}