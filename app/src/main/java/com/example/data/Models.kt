package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "daily_records")
data class DailyRecord(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val exerciseDone: Boolean = false,
    val exerciseDuration: Int = 0,
    val workBlock1: Boolean = false,
    val workBlock2: Boolean = false,
    val workBlock3: Boolean = false,
    val coldShower: Boolean = false,
    val sleepHours: String = "",
    val mood: Int = 5,
    val notes: String = "",
    val relapsedToday: Boolean = false
)

@Entity(tableName = "app_stats")
data class AppStats(
    @PrimaryKey val id: Int = 1,
    val installDate: String, // YYYY-MM-DD
    val lastResetDate: String, // YYYY-MM-DD
    val longestStreak: Int = 0
)
