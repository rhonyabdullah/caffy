package com.app.caffy.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "caffeine_types")
data class CaffeineType(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amountMg: Int,
    val icon: String // Store icon resource name or file path
)

@Entity(tableName = "intake_entries")
data class IntakeEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caffeineTypeId: Long,
    val amountMg: Int,
    val timestamp: Long
)
