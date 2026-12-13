package com.rooted.app.data.repository

import com.rooted.app.data.local.SetLogEntity
import com.rooted.app.data.local.WorkoutDayEntity
import com.rooted.app.data.local.WorkoutDao
import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.model.SessionType
import com.rooted.app.domain.model.SetLog
import com.rooted.app.domain.model.WorkoutDay
import com.rooted.app.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomWorkoutRepository(private val dao: WorkoutDao) : WorkoutRepository {

    override fun observeDays(startEpochDay: Long, endEpochDay: Long): Flow<List<WorkoutDay>> {
        return dao.observeDays(startEpochDay, endEpochDay).map { entities ->
            entities.map { entity ->
                WorkoutDay(
                    dateEpochDay = entity.dateEpochDay,
                    status = DayStatus.valueOf(entity.status),
                    session = SessionType.valueOf(entity.sessionType),
                    sessionStartEpochMillis = entity.sessionStartEpochMillis,
                    sessionStartElapsedRealtime = entity.sessionStartElapsedRealtime,
                    sessionDurationMillis = entity.sessionDurationMillis,
                    sessionActive = entity.sessionActive == 1
                )
            }
        }
    }

    override fun observeSets(epochDay: Long): Flow<List<SetLog>> {
        return dao.observeSets(epochDay).map { entities ->
            entities.map { entity ->
                SetLog(
                    dateEpochDay = entity.dateEpochDay,
                    exerciseId = entity.exerciseId,
                    setIndex = entity.setIndex,
                    reps = entity.reps,
                    durationSeconds = entity.durationSeconds
                )
            }
        }
    }

    override suspend fun logSet(set: SetLog, session: SessionType) {
        val epochDay = set.dateEpochDay
        val existingDay = dao.getDay(epochDay)
        
        val dayEntity = WorkoutDayEntity(
            dateEpochDay = set.dateEpochDay,
            status = DayStatus.TRAINED.name,
            sessionType = session.name,
            sessionStartEpochMillis = existingDay?.sessionStartEpochMillis ?: 0L,
            sessionStartElapsedRealtime = existingDay?.sessionStartElapsedRealtime ?: 0L,
            sessionDurationMillis = existingDay?.sessionDurationMillis ?: 0L,
            sessionActive = if (existingDay?.sessionActive == 1) 1 else 0
        )
        val setEntity = SetLogEntity(
            dateEpochDay = set.dateEpochDay,
            exerciseId = set.exerciseId,
            setIndex = set.setIndex,
            reps = set.reps,
            durationSeconds = set.durationSeconds
        )
        dao.logSet(dayEntity, setEntity)
    }

    override suspend fun markRest(epochDay: Long) {
        // Only insert if absent; never downgrade a TRAINED day to REST
        dao.insertDayIfAbsent(
            WorkoutDayEntity(
                dateEpochDay = epochDay,
                status = DayStatus.RESTED.name,
                sessionType = SessionType.REST.name,
                sessionStartEpochMillis = 0L,
                sessionStartElapsedRealtime = 0L,
                sessionDurationMillis = 0L,
                sessionActive = 0
            )
        )
    }

    override suspend fun undoSet(epochDay: Long, exerciseId: String, setIndex: Int) {
        dao.undoSet(epochDay, exerciseId, setIndex)
    }

    override suspend fun startSession(epochDay: Long, startEpochMillis: Long, startElapsedRealtime: Long) {
        dao.startSession(epochDay, startEpochMillis, startElapsedRealtime)
    }

    override suspend fun endSession(epochDay: Long, durationMillis: Long) {
        dao.endSession(epochDay, durationMillis)
    }

    override suspend fun updateSessionDuration(epochDay: Long, durationMillis: Long) {
        dao.updateSessionDuration(epochDay, durationMillis)
    }

    override suspend fun getActiveSession(epochDay: Long): WorkoutDay? {
        val entity = dao.getActiveSession(epochDay)
        return entity?.let {
            WorkoutDay(
                dateEpochDay = it.dateEpochDay,
                status = DayStatus.valueOf(it.status),
                session = SessionType.valueOf(it.sessionType),
                sessionStartEpochMillis = it.sessionStartEpochMillis,
                sessionStartElapsedRealtime = it.sessionStartElapsedRealtime,
                sessionDurationMillis = it.sessionDurationMillis,
                sessionActive = it.sessionActive == 1
            )
        }
    }

    override suspend fun clearSession(epochDay: Long) {
        dao.clearSession(epochDay)
    }
}