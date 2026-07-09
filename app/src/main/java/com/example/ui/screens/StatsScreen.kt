package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DailyRecord
import com.example.ui.MainViewModel
import java.time.LocalDate

@Composable
fun StatsScreen(viewModel: MainViewModel) {
    val currentStreak by viewModel.currentStreak.collectAsStateWithLifecycle()
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()
    val appStats by viewModel.appStats.collectAsStateWithLifecycle()

    val longestStreak = if (currentStreak > (appStats?.longestStreak ?: 0)) currentStreak else (appStats?.longestStreak ?: 0)

    val weekAgo = LocalDate.now().minusDays(7).toString()
    val thisWeekRecords = allRecords.filter { it.date >= weekAgo }
    
    val workBlocksThisWeek = thisWeekRecords.sumOf { 
        (if (it.workBlock1) 1 else 0) + (if (it.workBlock2) 1 else 0) + (if (it.workBlock3) 1 else 0).toInt()
    }
    
    val sleepHoursThisWeek = thisWeekRecords.mapNotNull { it.sleepHours.toFloatOrNull() }
    val avgSleep = if (sleepHoursThisWeek.isNotEmpty()) sleepHoursThisWeek.average() else 0.0
    
    val exerciseDays = thisWeekRecords.count { it.exerciseDone && it.exerciseDuration >= 30 }
    val totalDays = if (thisWeekRecords.isNotEmpty()) thisWeekRecords.size else 1
    val exerciseConsistency = (exerciseDays.toFloat() / totalDays.toFloat()) * 100

    val recentMoods = thisWeekRecords.sortedBy { it.date }.takeLast(7).map { it.mood }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("Analytics", fontSize = 32.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            StatCard(title = "Current Streak", value = "$currentStreak Days", modifier = Modifier.weight(1f))
            StatCard(title = "Longest Streak", value = "$longestStreak Days", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            StatCard(title = "Work Blocks", value = "$workBlocksThisWeek", subtitle = "This week", modifier = Modifier.weight(1f))
            StatCard(title = "Avg Sleep", value = String.format("%.1f h", avgSleep), subtitle = "This week", modifier = Modifier.weight(1f))
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        StatCard(
            title = "Exercise Consistency", 
            value = String.format("%.0f%%", exerciseConsistency), 
            subtitle = "$exerciseDays out of $totalDays days", 
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))
        
        Text("Mood Trend (Past 7 Days)", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 16.dp))
        
        if (recentMoods.size > 1) {
            MoodLineChart(moods = recentMoods, modifier = Modifier.fillMaxWidth().height(200.dp))
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Not enough data for trend chart", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(subtitle, fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun MoodLineChart(moods: List<Int>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    
    Canvas(modifier = modifier.padding(16.dp)) {
        val width = size.width
        val height = size.height
        val pointSpacing = width / (moods.size - 1).coerceAtLeast(1)
        val maxMood = 10f
        
        val path = Path()
        
        moods.forEachIndexed { index, mood ->
            val x = index * pointSpacing
            // Invert y so 10 is at top, 1 is at bottom
            val y = height - ((mood.toFloat() / maxMood) * height)
            
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
            
            drawCircle(
                color = lineColor,
                radius = 6.dp.toPx(),
                center = Offset(x, y)
            )
        }
        
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}
