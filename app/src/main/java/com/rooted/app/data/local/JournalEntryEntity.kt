package com.rooted.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.rooted.app.domain.model.JournalEntry
import com.rooted.app.domain.model.JournalTag

@Entity(
    tableName = "journal_entries",
    indices = [Index(value = ["dateEpochDay"])]
)
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateEpochDay: Long,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val body: String,
    val tags: String
)

fun JournalEntryEntity.toDomain(): JournalEntry {
    val tagSet = if (tags.isBlank()) {
        emptySet()
    } else {
        tags.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { name ->
                try {
                    JournalTag.valueOf(name)
                } catch (e: Exception) {
                    null
                }
            }.toSet()
    }
    return JournalEntry(
        id = id,
        dateEpochDay = dateEpochDay,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis,
        body = body,
        tags = tagSet
    )
}

fun JournalEntry.toEntity(): JournalEntryEntity {
    val tagString = tags.joinToString(",") { it.name }
    return JournalEntryEntity(
        id = id,
        dateEpochDay = dateEpochDay,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis,
        body = body,
        tags = tagString
    )
}
