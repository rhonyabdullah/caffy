package com.app.caffy.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val DAILY_CAFFEINE_LIMIT = intPreferencesKey("daily_caffeine_limit")
    }

    val dailyCaffeineLimit: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.DAILY_CAFFEINE_LIMIT] ?: 400
        }

    suspend fun setDailyCaffeineLimit(limit: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DAILY_CAFFEINE_LIMIT] = limit
        }
    }
}
