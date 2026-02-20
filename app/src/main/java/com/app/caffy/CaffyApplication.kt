package com.app.caffy

import android.app.Application
import com.app.caffy.data.local.database.CaffeineDatabase
import com.app.caffy.data.local.datastore.UserPreferencesRepository
import com.app.caffy.data.repository.CaffeineRepository

class CaffyApplication : Application() {

    // Manual Dependency Injection
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(private val context: Application) {
    val database by lazy { CaffeineDatabase.getDatabase(context) }
    
    val userPreferencesRepository by lazy { UserPreferencesRepository(context) }

    val caffeineRepository by lazy {
        CaffeineRepository(
            caffeineDao = database.caffeineDao(),
            intakeDao = database.intakeDao(),
            userPreferencesRepository = userPreferencesRepository
        )
    }
}
