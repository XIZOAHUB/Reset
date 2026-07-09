package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.AppStats
import com.example.data.DailyRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class MainViewModel(private val repository: AppRepository) : ViewModel() {

    private val todayString = LocalDate.now().toString()

    private val _todayRecord = MutableStateFlow(DailyRecord(date = todayString))
    val todayRecord: StateFlow<DailyRecord> = _todayRecord

    val appStats: StateFlow<AppStats?> = repository.getAppStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allRecords: StateFlow<List<DailyRecord>> = repository.getAllRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentStreak: StateFlow<Int> = combine(repository.getAppStats(), repository.getAllRecords()) { stats, _ ->
        if (stats == null) 0 else {
            val lastResetDate = LocalDate.parse(stats.lastResetDate)
            val today = LocalDate.now()
            ChronoUnit.DAYS.between(lastResetDate, today).toInt()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            // Ensure today's record and stats exist
            var stats = repository.getRecordSync(todayString)
            if (stats == null) {
                repository.saveRecord(DailyRecord(date = todayString))
            }
            
            val appStats = repository.getAppStatsSync()
            if (appStats == null) {
                repository.updateAppStats(AppStats(installDate = todayString, lastResetDate = todayString))
            }
            
            repository.getRecord(todayString).collect { record ->
                if (record != null) {
                    _todayRecord.value = record
                }
            }
        }
    }

    fun updateTodayRecord(record: DailyRecord) {
        viewModelScope.launch {
            repository.saveRecord(record)
        }
    }

    fun resetStreak() {
        viewModelScope.launch {
            repository.resetStreak(LocalDate.now().toString())
        }
    }
}
