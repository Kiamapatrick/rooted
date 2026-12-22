package com.rooted.app.domain.repository

import com.rooted.app.domain.model.AcademicPlan
import kotlinx.coroutines.flow.Flow

interface AcademicRepository {
    suspend fun plan(): AcademicPlan
    fun observeChecks(): Flow<Map<String, Boolean>>
    suspend fun setDone(itemId: String, done: Boolean)
}
