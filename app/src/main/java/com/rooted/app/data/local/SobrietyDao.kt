package com.rooted.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SobrietyDao {
    @Query("SELECT * FROM sobriety WHERE id = 1")
    fun getSobriety(): Flow<SobrietyEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entity: SobrietyEntity)
}