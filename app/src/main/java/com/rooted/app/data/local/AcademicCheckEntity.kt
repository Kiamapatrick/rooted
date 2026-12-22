package com.rooted.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "academic_check")
data class AcademicCheckEntity(
    @PrimaryKey
    val itemId: String,
    val done: Boolean,
    val updatedAt: Long
)
