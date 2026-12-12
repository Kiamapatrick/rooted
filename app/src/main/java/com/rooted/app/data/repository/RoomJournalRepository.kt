package com.rooted.app.data.repository

import com.rooted.app.data.local.JournalDao
import com.rooted.app.data.local.toDomain
import com.rooted.app.data.local.toEntity
import com.rooted.app.domain.model.JournalEntry
import com.rooted.app.domain.model.JournalTag
import com.rooted.app.domain.repository.JournalRepository
import com.rooted.app.domain.repository.escapeLikeQuery
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomJournalRepository(private val dao: JournalDao) : JournalRepository {
    override fun observeAll(): Flow<List<JournalEntry>> {
        return dao.observeAll().map { list -> list.map { it.toDomain() } }
    }

    override fun observeById(id: Long): Flow<JournalEntry?> {
        return dao.observeById(id).map { it?.toDomain() }
    }

    override fun search(query: String, tag: JournalTag?): Flow<List<JournalEntry>> {
        val escaped = escapeLikeQuery(query)
        val tagStr = tag?.name
        return dao.search(escaped, query, tagStr).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun upsert(entry: JournalEntry): Long {
        return dao.upsert(entry.toEntity())
    }

    override suspend fun delete(id: Long) {
        dao.delete(id)
    }
}
