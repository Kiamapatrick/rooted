package com.rooted.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rooted.app.domain.model.Sobriety

@Entity(tableName = "sobriety")
data class SobrietyEntity(
    @PrimaryKey
    val id: Long = 1L,
    val startDateEpochDays: Long,
    @ColumnInfo(defaultValue = "0") val startedAtMillis: Long = 0L
)

fun SobrietyEntity.toDomain() = Sobriety(id = id, startDateEpochDays = startDateEpochDays, startedAtMillis = startedAtMillis)
fun Sobriety.toEntity() = SobrietyEntity(id = id, startDateEpochDays = startDateEpochDays, startedAtMillis = startedAtMillis)