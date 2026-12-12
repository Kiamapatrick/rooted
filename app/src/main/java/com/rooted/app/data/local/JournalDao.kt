package com.rooted.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY dateEpochDay DESC, createdAtMillis DESC")
    fun observeAll(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries WHERE id = :id")
    fun observeById(id: Long): Flow<JournalEntryEntity?>

    @Query("SELECT * FROM journal_entries WHERE id = :id")
    suspend fun getById(id: Long): JournalEntryEntity?

    @Query("""
        SELECT * FROM journal_entries 
        WHERE (:query = '' OR body LIKE '%' || :escapedQuery || '%' ESCAPE '\') 
        AND (:tag IS NULL OR tags LIKE '%' || :tag || '%')
        ORDER BY dateEpochDay DESC, createdAtMillis DESC
    """)
    fun search(escapedQuery: String, query: String, tag: String?): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: JournalEntryEntity): Long

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun delete(id: Long)
}
