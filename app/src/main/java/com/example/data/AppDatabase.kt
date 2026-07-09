package com.example.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [DailyRecord::class, AppStats::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
}
