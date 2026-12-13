package com.rooted.app.domain.repository

import com.rooted.app.domain.model.SessionType
import com.rooted.app.domain.model.SetLog
import com.rooted.app.domain.model.WorkoutDay
import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {
    fun observeDays(startEpochDay: Long, endEpochDay: Long): Flow<List<WorkoutDay>>
    fun observeSets(epochDay: Long): Flow<List<SetLog>>
    suspend fun logSet(set: SetLog, session: SessionType)
    suspend fun markRest(epochDay: Long)
    suspend fun undoSet(epochDay: Long, exerciseId: String, setIndex: Int)
}