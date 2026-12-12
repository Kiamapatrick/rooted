package com.rooted.app.domain.model

data class JournalEntry(
    val id: Long = 0L,
    val dateEpochDay: Long,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val body: String,
    val tags: Set<JournalTag> = emptySet()
)
