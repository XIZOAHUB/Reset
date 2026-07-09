package com.example.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class AppRepository(private val dao: RecordDao) {

    fun getRecord(date: String): Flow<DailyRecord?> = dao.getRecordByDate(date)

    fun getAllRecords(): Flow<List<DailyRecord>> = dao.getAllRecords()

    suspend fun saveRecord(record: DailyRecord) {
        dao.insertRecord(record)
    }
    
    suspend fun getRecordSync(date: String): DailyRecord? {
        return dao.getRecordByDateSync(date)
    }

    fun getAppStats(): Flow<AppStats?> = dao.getAppStats()

    suspend fun getAppStatsSync(): AppStats? {
        return dao.getAppStatsSync()
    }

    suspend fun updateAppStats(stats: AppStats) {
        dao.insertAppStats(stats)
    }
    
    suspend fun resetStreak(todayDate: String) {
        val stats = dao.getAppStatsSync()
        if (stats != null) {
            val lastResetDate = LocalDate.parse(stats.lastResetDate)
            val today = LocalDate.parse(todayDate)
            val currentStreak = java.time.temporal.ChronoUnit.DAYS.between(lastResetDate, today).toInt()
            
            val newLongestStreak = if (currentStreak > stats.longestStreak) currentStreak else stats.longestStreak
            
            val updated = stats.copy(lastResetDate = todayDate, longestStreak = newLongestStreak)
            dao.insertAppStats(updated)
        } else {
            dao.insertAppStats(AppStats(installDate = todayDate, lastResetDate = todayDate))
        }
        
        val record = dao.getRecordByDateSync(todayDate) ?: DailyRecord(date = todayDate)
        dao.insertRecord(record.copy(relapsedToday = true))
    }
}
