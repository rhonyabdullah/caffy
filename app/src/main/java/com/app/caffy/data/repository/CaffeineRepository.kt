package com.app.caffy.data.repository

import com.app.caffy.data.local.database.CaffeineDao
import com.app.caffy.data.local.database.CaffeineType
import com.app.caffy.data.local.database.IntakeDao
import com.app.caffy.data.local.database.IntakeEntry
import com.app.caffy.data.local.datastore.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow

class CaffeineRepository(
    private val caffeineDao: CaffeineDao,
    private val intakeDao: IntakeDao,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    // Caffeine Types
    fun getAllCaffeineTypes(): Flow<List<CaffeineType>> = caffeineDao.getAll()

    suspend fun insertCaffeineType(caffeineType: CaffeineType) = caffeineDao.insert(caffeineType)

    suspend fun deleteCaffeineType(caffeineType: CaffeineType) = caffeineDao.delete(caffeineType)

    // Intake Entries
    fun getIntakeEntriesByDateRange(start: Long, end: Long): Flow<List<IntakeEntry>> =
        intakeDao.getByDateRange(start, end)

    suspend fun insertIntakeEntry(entry: IntakeEntry) = intakeDao.insert(entry)

    suspend fun deleteIntakeEntry(entry: IntakeEntry) = intakeDao.delete(entry)

    // User Preferences
    val dailyCaffeineLimit: Flow<Int> = userPreferencesRepository.dailyCaffeineLimit

    suspend fun setDailyCaffeineLimit(limit: Int) = userPreferencesRepository.setDailyCaffeineLimit(limit)
}
