package com.rooted.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rooted.app.data.local.NutritionDao
import com.rooted.app.data.local.RootedDatabase
import com.rooted.app.domain.model.MealSlot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NutritionDaoTest {
    private lateinit var db: RootedDatabase
    private lateinit var dao: NutritionDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, RootedDatabase::class.java).build()
        dao = db.nutritionDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun concurrentAdjustMealCalls_accumulatesCorrectly() = runBlocking {
        val epochDay = 20000L
        val calls = 100

        kotlinx.coroutines.coroutineScope {
            repeat(calls) {
                launch(Dispatchers.IO) {
                    dao.adjustMeal(epochDay, MealSlot.BREAKFAST, 1)
                }
            }
        }

        val day = dao.observeDay(epochDay).first()
        assertEquals(calls, day?.breakfast ?: 0)
    }

    @Test
    fun adjustAndSet_onEmptyDatabase_createRow() = runBlocking {
        dao.adjustProtein(20001L, 25)
        dao.adjustWater(20001L, 2)
        assertEquals(25, dao.getDay(20001L)?.proteinGrams)
        assertEquals(2, dao.getDay(20001L)?.waterGlasses)

        dao.setProteinValue(20002L, 40)
        assertEquals(40, dao.getDay(20002L)?.proteinGrams)

        dao.setWaterValue(20003L, 5)
        assertEquals(5, dao.getDay(20003L)?.waterGlasses)
    }
}
