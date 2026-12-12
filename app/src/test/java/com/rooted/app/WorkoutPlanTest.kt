package com.rooted.app

import com.rooted.app.domain.model.SessionType
import com.rooted.app.domain.model.WorkoutPlan
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek

class WorkoutPlanTest {

    @Test
    fun sessionFor_mondayToSunday_matchesSpec() = runBlocking {
        assertEquals(SessionType.CHEST_TRICEPS, WorkoutPlan.sessionFor(DayOfWeek.MONDAY))
        assertEquals(SessionType.ARMS_BACK, WorkoutPlan.sessionFor(DayOfWeek.TUESDAY))
        assertEquals(SessionType.REST, WorkoutPlan.sessionFor(DayOfWeek.WEDNESDAY))
        assertEquals(SessionType.SHOULDERS, WorkoutPlan.sessionFor(DayOfWeek.THURSDAY))
        assertEquals(SessionType.REST, WorkoutPlan.sessionFor(DayOfWeek.FRIDAY))
        assertEquals(SessionType.CHEST_SHOULDERS, WorkoutPlan.sessionFor(DayOfWeek.SATURDAY))
        assertEquals(SessionType.REST, WorkoutPlan.sessionFor(DayOfWeek.SUNDAY))
    }

    @Test
    fun nonRestSessionsHaveExercises_restHasNone() = runBlocking {
        SessionType.values().forEach { session ->
            val exercises = WorkoutPlan.exercisesFor(session)
            if (session == SessionType.REST) {
                assertTrue(exercises.isEmpty())
            } else {
                assertTrue(exercises.isNotEmpty())
            }
        }
    }

    @Test
    fun noSessionRepeatsAnExerciseId() = runBlocking {
        SessionType.values().filter { it != SessionType.REST }.forEach { session ->
            val exercises = WorkoutPlan.exercisesFor(session)
            val ids = exercises.map { it.id }.toSet()
            assertEquals("Session $session has duplicate exercise ids", exercises.size, ids.size)
        }
    }
}