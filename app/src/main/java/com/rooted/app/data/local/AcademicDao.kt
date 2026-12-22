package com.rooted.app.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademicDao {
    @Query("SELECT * FROM academic_check")
    fun observeAll(): Flow<List<AcademicCheckEntity>>

    @Upsert
    suspend fun upsert(entity: AcademicCheckEntity)
}
