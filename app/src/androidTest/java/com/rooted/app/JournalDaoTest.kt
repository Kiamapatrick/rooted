package com.rooted.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rooted.app.data.local.JournalDao
import com.rooted.app.data.local.RootedDatabase
import com.rooted.app.data.local.toEntity
import com.rooted.app.domain.model.JournalEntry
import com.rooted.app.domain.repository.escapeLikeQuery
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalDaoTest {
    private lateinit var db: RootedDatabase
    private lateinit var dao: JournalDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, RootedDatabase::class.java).build()
        dao = db.journalDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun searchEscaping_matchesLiteralsOnly() = runBlocking {
        dao.upsert(JournalEntry(dateEpochDay = 20000L, createdAtMillis = 1000L, updatedAtMillis = 1000L, body = "100% committed").toEntity())
        dao.upsert(JournalEntry(dateEpochDay = 20001L, createdAtMillis = 2000L, updatedAtMillis = 2000L, body = "under_score test").toEntity())
        dao.upsert(JournalEntry(dateEpochDay = 20002L, createdAtMillis = 3000L, updatedAtMillis = 3000L, body = "normal text").toEntity())

        val queryPercent = "%"
        val escapedPercent = escapeLikeQuery(queryPercent)
        val resultsPercent = dao.search(escapedPercent, queryPercent, null).first()
        assertEquals(1, resultsPercent.size)
        assertTrue(resultsPercent[0].body.contains("100%"))

        val queryUnderscore = "_"
        val escapedUnderscore = escapeLikeQuery(queryUnderscore)
        val resultsUnderscore = dao.search(escapedUnderscore, queryUnderscore, null).first()
        assertEquals(1, resultsUnderscore.size)
        assertTrue(resultsUnderscore[0].body.contains("under_score"))
    }
}
