package com.rooted.app.domain.repository

import com.rooted.app.domain.model.Sobriety
import kotlinx.coroutines.flow.Flow

interface SobrietyRepository {
    val sobriety: Flow<Sobriety?>
    suspend fun saveSobriety(sobriety: Sobriety)
    suspend fun setStartDate(epochDay: Long)
    suspend fun reset(epochDay: Long)
}