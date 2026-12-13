package com.rooted.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_days")
data class WorkoutDayEntity(
    @PrimaryKey val dateEpochDay: Long,
    val status: String,
    val sessionType: String,
    @ColumnInfo(defaultValue = "0") val sessionStartEpochMillis: Long = 0L,
    @ColumnInfo(defaultValue = "0") val sessionStartElapsedRealtime: Long = 0L,
    @ColumnInfo(defaultValue = "0") val sessionDurationMillis: Long = 0L,
    @ColumnInfo(defaultValue = "0") val sessionActive: Int = 0
)

@Entity(tableName = "set_logs", primaryKeys = ["dateEpochDay", "exerciseId", "setIndex"])
data class SetLogEntity(
    val dateEpochDay: Long,
    val exerciseId: String,
    val setIndex: Int,
    val reps: Int,
    @ColumnInfo(defaultValue = "0") val durationSeconds: Int = 0
)