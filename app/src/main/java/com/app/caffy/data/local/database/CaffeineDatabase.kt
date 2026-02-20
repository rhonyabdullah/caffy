package com.app.caffy.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CaffeineType::class, IntakeEntry::class], version = 1, exportSchema = false)
abstract class CaffeineDatabase : RoomDatabase() {
    abstract fun caffeineDao(): CaffeineDao
    abstract fun intakeDao(): IntakeDao

    companion object {
        @Volatile
        private var Instance: CaffeineDatabase? = null

        fun getDatabase(context: Context): CaffeineDatabase {
            return Instance ?: synchronized(this) {
                Instance ?: Room.databaseBuilder(context.applicationContext, CaffeineDatabase::class.java, "caffeine_database")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
