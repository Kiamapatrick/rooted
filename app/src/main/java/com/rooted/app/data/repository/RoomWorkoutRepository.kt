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
                    session = SessionType.valueOf(entity.sessionType)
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
        val dayEntity = WorkoutDayEntity(
            dateEpochDay = set.dateEpochDay,
            status = DayStatus.TRAINED.name,
            sessionType = session.name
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
                sessionType = SessionType.REST.name
            )
        )
    }

    override suspend fun undoSet(epochDay: Long, exerciseId: String, setIndex: Int) {
        dao.undoSet(epochDay, exerciseId, setIndex)
    }
}