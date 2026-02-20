package com.app.caffy.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CaffeineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(caffeineType: CaffeineType)

    @Delete
    suspend fun delete(caffeineType: CaffeineType)

    @Query("SELECT * FROM caffeine_types")
    fun getAll(): Flow<List<CaffeineType>>
}
