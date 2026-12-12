package com.rooted.app.data.repository

import com.rooted.app.data.local.SobrietyDao
import com.rooted.app.data.local.SobrietyEntity
import com.rooted.app.data.local.toDomain
import com.rooted.app.data.local.toEntity
import com.rooted.app.domain.model.Sobriety
import com.rooted.app.domain.repository.SobrietyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomSobrietyRepository(private val sobrietyDao: SobrietyDao) : SobrietyRepository {
    override val sobriety: Flow<Sobriety?> = sobrietyDao.getSobriety()
        .map { it?.toDomain() }

    override suspend fun saveSobriety(sobriety: Sobriety) {
        sobrietyDao.insertOrUpdate(sobriety.toEntity())
    }

    override suspend fun setStartDate(epochDay: Long) {
        sobrietyDao.insertOrUpdate(SobrietyEntity(id = 1L, startDateEpochDays = epochDay))
    }

    override suspend fun reset(epochDay: Long) {
        setStartDate(epochDay)
    }
}