package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {
    @Query("SELECT * FROM daily_records WHERE date = :date LIMIT 1")
    fun getRecordByDate(date: String): Flow<DailyRecord?>

    @Query("SELECT * FROM daily_records WHERE date = :date LIMIT 1")
    suspend fun getRecordByDateSync(date: String): DailyRecord?

    @Query("SELECT * FROM daily_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<DailyRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: DailyRecord)

    // App Stats
    @Query("SELECT * FROM app_stats WHERE id = 1 LIMIT 1")
    fun getAppStats(): Flow<AppStats?>

    @Query("SELECT * FROM app_stats WHERE id = 1 LIMIT 1")
    suspend fun getAppStatsSync(): AppStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppStats(stats: AppStats)
}
