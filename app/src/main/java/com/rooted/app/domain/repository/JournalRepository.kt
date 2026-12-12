package com.rooted.app.domain.repository

import com.rooted.app.domain.model.JournalEntry
import com.rooted.app.domain.model.JournalTag
import kotlinx.coroutines.flow.Flow

interface JournalRepository {
    fun observeAll(): Flow<List<JournalEntry>>
    fun observeById(id: Long): Flow<JournalEntry?>
    fun search(query: String, tag: JournalTag?): Flow<List<JournalEntry>>
    suspend fun upsert(entry: JournalEntry): Long
    suspend fun delete(id: Long)
}

fun escapeLikeQuery(query: String): String {
    return query
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_")
}
