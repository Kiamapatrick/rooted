package com.rooted.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rooted.app.data.local.RootedDatabase
import com.rooted.app.data.local.SetLogEntity
import com.rooted.app.data.local.WorkoutDao
import com.rooted.app.data.local.WorkoutDayEntity
import com.rooted.app.domain.model.DayStatus
import com.rooted.app.domain.model.SessionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkoutDaoTest {

    private lateinit var db: RootedDatabase
    private lateinit var dao: WorkoutDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, RootedDatabase::class.java).build()
        dao = db.workoutDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun logSet_onEmptyDb_createsTrainedDayAndSet() = runBlocking {
        val epochDay = 20000L
        dao.logSet(
            WorkoutDayEntity(epochDay, DayStatus.TRAINED.name, SessionType.CHEST_TRICEPS.name),
            SetLogEntity(epochDay, "push_up", 0, 12)
        )

        val days = dao.observeDays(epochDay, epochDay).first()
        val day = days.firstOrNull()
        assertNotNull(day)
        assertEquals(DayStatus.TRAINED.name, day?.status)
        assertEquals(SessionType.CHEST_TRICEPS.name, day?.sessionType)

        val sets = dao.observeSets(epochDay).first()
        assertEquals(1, sets.size)
        assertEquals(12, sets[0].reps)
    }

    @Test
    fun logSet_sameSetTwice_replacesRepsNoDuplicate() = runBlocking {
        val epochDay = 20001L
        val dayEntity = WorkoutDayEntity(epochDay, DayStatus.TRAINED.name, SessionType.CHEST_TRICEPS.name)
        val setEntity1 = SetLogEntity(epochDay, "push_up", 0, 10)
        val setEntity2 = SetLogEntity(epochDay, "push_up", 0, 15)

        dao.logSet(dayEntity, setEntity1)
        dao.logSet(dayEntity, setEntity2)

        val sets = dao.observeSets(epochDay).first()
        assertEquals(1, sets.size)
        assertEquals(15, sets[0].reps)
    }

    @Test
    fun markRest_afterLogSet_leavesDayTrained() = runBlocking {
        val epochDay = 20002L
        val dayEntity = WorkoutDayEntity(epochDay, DayStatus.TRAINED.name, SessionType.CHEST_TRICEPS.name)
        val setEntity = SetLogEntity(epochDay, "push_up", 0, 12)

        dao.logSet(dayEntity, setEntity)

        // Try to mark rest - should not downgrade
        dao.insertDayIfAbsent(
            WorkoutDayEntity(epochDay, DayStatus.RESTED.name, SessionType.REST.name)
        )

        val days = dao.observeDays(epochDay, epochDay).first()
        val day = days.firstOrNull()
        assertNotNull(day)
        assertEquals(DayStatus.TRAINED.name, day?.status)
    }

    @Test
    fun undoSet_removesSetAndDay() = runBlocking {
        val epochDay = 20003L
        val dayEntity = WorkoutDayEntity(epochDay, DayStatus.TRAINED.name, SessionType.CHEST_TRICEPS.name)
        val setEntity = SetLogEntity(epochDay, "push_up", 0, 12)

        dao.logSet(dayEntity, setEntity)

        val setsBefore = dao.observeSets(epochDay).first()
        assertEquals(1, setsBefore.size)

        dao.undoSet(epochDay, "push_up", 0)

        val setsAfter = dao.observeSets(epochDay).first()
        assertEquals(0, setsAfter.size)

        val daysAfter = dao.observeDays(epochDay, epochDay).first()
        assertEquals(0, daysAfter.size)
    }

    @Test
    fun startSession_onNewDay_createsActiveSession() = runBlocking {
        val epochDay = 20004L
        dao.startSession(epochDay, 1000L, 500L, SessionType.CHEST_TRICEPS.name)

        val day = dao.getDay(epochDay)
        assertNotNull(day)
        assertEquals(DayStatus.TRAINED.name, day?.status)
        assertEquals(SessionType.CHEST_TRICEPS.name, day?.sessionType)
        assertEquals(1000L, day?.sessionStartEpochMillis)
        assertEquals(500L, day?.sessionStartElapsedRealtime)
        assertEquals(1, day?.sessionActive)
    }

    @Test
    fun startSession_onExistingRestedDay_transitionsToTrainedWithScheduledSessionType() = runBlocking {
        val epochDay = 20005L
        dao.insertDayIfAbsent(WorkoutDayEntity(epochDay, DayStatus.RESTED.name, SessionType.REST.name))

        dao.startSession(epochDay, 2000L, 1000L, SessionType.CHEST_TRICEPS.name)

        val day = dao.getDay(epochDay)
        assertNotNull(day)
        assertEquals(DayStatus.TRAINED.name, day?.status)
        assertEquals(SessionType.CHEST_TRICEPS.name, day?.sessionType)
        assertEquals(2000L, day?.sessionStartEpochMillis)
        assertEquals(1, day?.sessionActive)
    }

    @Test
    fun startSession_whenSessionAlreadyActive_doesNotResetStartTime() = runBlocking {
        val epochDay = 20006L
        dao.startSession(epochDay, 1000L, 500L, SessionType.CHEST_TRICEPS.name)

        // Attempt second start
        dao.startSession(epochDay, 9999L, 8888L, SessionType.CHEST_TRICEPS.name)

        val day = dao.getDay(epochDay)
        assertEquals(1000L, day?.sessionStartEpochMillis)
        assertEquals(500L, day?.sessionStartElapsedRealtime)
        assertEquals(1, day?.sessionActive)
    }

    @Test
    fun logSetAtomic_whenSessionActive_preservesActiveTimerFields() = runBlocking {
        val epochDay = 20007L
        dao.startSession(epochDay, 5000L, 2500L, SessionType.CHEST_TRICEPS.name)

        dao.logSetAtomic(epochDay, "push_up", 0, 10, 30, SessionType.CHEST_TRICEPS.name)

        val day = dao.getDay(epochDay)
        assertNotNull(day)
        assertEquals(1, day?.sessionActive)
        assertEquals(5000L, day?.sessionStartEpochMillis)
        assertEquals(2500L, day?.sessionStartElapsedRealtime)

        val sets = dao.observeSets(epochDay).first()
        assertEquals(1, sets.size)
    }

    @Test
    fun logSetAtomic_withoutActiveSession_keepsTimerInactive() = runBlocking {
        val epochDay = 20008L
        dao.logSetAtomic(epochDay, "push_up", 0, 10, 30, SessionType.CHEST_TRICEPS.name)

        val day = dao.getDay(epochDay)
        assertNotNull(day)
        assertEquals(0, day?.sessionActive)
        assertEquals(0L, day?.sessionStartEpochMillis)
        assertEquals(0L, day?.sessionStartElapsedRealtime)

        val sets = dao.observeSets(epochDay).first()
        assertEquals(1, sets.size)
    }

    @Test
    fun endSession_preservesFinalDurationAndDeactivates() = runBlocking {
        val epochDay = 20009L
        dao.startSession(epochDay, 1000L, 500L, SessionType.CHEST_TRICEPS.name)

        dao.endSession(epochDay, 15000L)

        val day = dao.getDay(epochDay)
        assertNotNull(day)
        assertEquals(0, day?.sessionActive)
        assertEquals(15000L, day?.sessionDurationMillis)
    }

    @Test
    fun undoSet_duringActiveSession_preservesSessionAndTimerFields() = runBlocking {
        val epochDay = 20010L
        dao.startSession(epochDay, 1000L, 500L, SessionType.CHEST_TRICEPS.name)
        dao.logSetAtomic(epochDay, "push_up", 0, 10, 30, SessionType.CHEST_TRICEPS.name)

        val setsBefore = dao.observeSets(epochDay).first()
        assertEquals(1, setsBefore.size)

        dao.undoSet(epochDay, "push_up", 0)

        val setsAfter = dao.observeSets(epochDay).first()
        assertEquals(0, setsAfter.size)

        val day = dao.getDay(epochDay)
        assertNotNull(day)
        assertEquals(1, day?.sessionActive)
        assertEquals(1000L, day?.sessionStartEpochMillis)
        assertEquals(500L, day?.sessionStartElapsedRealtime)
        assertEquals(SessionType.CHEST_TRICEPS.name, day?.sessionType)
    }

    @Test
    fun undoSet_withoutActiveSession_deletesEmptyDayRecord() = runBlocking {
        val epochDay = 20011L
        dao.logSetAtomic(epochDay, "push_up", 0, 10, 30, SessionType.CHEST_TRICEPS.name)

        val setsBefore = dao.observeSets(epochDay).first()
        assertEquals(1, setsBefore.size)

        dao.undoSet(epochDay, "push_up", 0)

        val setsAfter = dao.observeSets(epochDay).first()
        assertEquals(0, setsAfter.size)

        val day = dao.getDay(epochDay)
        assertNull(day)
    }
}