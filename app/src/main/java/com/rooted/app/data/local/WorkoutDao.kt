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

    @Transaction
    suspend fun logSetAtomic(
        epochDay: Long,
        exerciseId: String,
        setIndex: Int,
        reps: Int,
        durationSeconds: Int,
        sessionType: String
    ) {
        val existingDay = getDay(epochDay)
        val dayToSave = if (existingDay != null) {
            existingDay.copy(
                status = "TRAINED",
                sessionType = if (existingDay.status == "TRAINED") existingDay.sessionType else sessionType
            )
        } else {
            WorkoutDayEntity(
                dateEpochDay = epochDay,
                status = "TRAINED",
                sessionType = sessionType,
                sessionStartEpochMillis = 0L,
                sessionStartElapsedRealtime = 0L,
                sessionDurationMillis = 0L,
                sessionActive = 0
            )
        }
        upsertDay(dayToSave)
        upsertSet(SetLogEntity(
            dateEpochDay = epochDay,
            exerciseId = exerciseId,
            setIndex = setIndex,
            reps = reps,
            durationSeconds = durationSeconds
        ))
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
        if (countSets(epochDay) == 0) {
            val day = getDay(epochDay)
            if (day?.sessionActive != 1) {
                deleteDay(epochDay)
            }
        }
    }

    // Session timer methods
    @Transaction
    suspend fun startSession(epochDay: Long, startEpochMillis: Long, startElapsedRealtime: Long, sessionType: String) {
        val existing = getDay(epochDay)
        if (existing != null) {
            // If session already active, preserve existing timer and don't reset
            if (existing.sessionActive == 1) {
                return
            }
            // Update existing day - transition to TRAINED if it was RESTED, update timer fields and session type
            upsertDay(existing.copy(
                status = "TRAINED",
                sessionType = sessionType,
                sessionStartEpochMillis = startEpochMillis,
                sessionStartElapsedRealtime = startElapsedRealtime,
                sessionDurationMillis = 0L,
                sessionActive = 1
            ))
        } else {
            // Insert new day with session started - use the correct session type
            insertDayIfAbsent(WorkoutDayEntity(
                dateEpochDay = epochDay,
                status = "TRAINED",
                sessionType = sessionType,
                sessionStartEpochMillis = startEpochMillis,
                sessionStartElapsedRealtime = startElapsedRealtime,
                sessionDurationMillis = 0L,
                sessionActive = 1
            ))
        }
    }

    @Query("UPDATE workout_days SET sessionActive = 0, sessionDurationMillis = :durationMillis WHERE dateEpochDay = :epochDay")
    suspend fun endSession(epochDay: Long, durationMillis: Long)

    @Query("UPDATE workout_days SET sessionDurationMillis = :durationMillis WHERE dateEpochDay = :epochDay")
    suspend fun updateSessionDuration(epochDay: Long, durationMillis: Long)

    @Query("SELECT * FROM workout_days WHERE dateEpochDay = :epochDay")
    suspend fun getDay(epochDay: Long): WorkoutDayEntity?

    @Query("SELECT * FROM workout_days WHERE dateEpochDay = :epochDay AND sessionActive = 1")
    suspend fun getActiveSession(epochDay: Long): WorkoutDayEntity?

    @Query("UPDATE workout_days SET sessionActive = 0, sessionDurationMillis = 0, sessionStartEpochMillis = 0, sessionStartElapsedRealtime = 0 WHERE dateEpochDay = :epochDay")
    suspend fun clearSession(epochDay: Long)
}