package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import java.time.LocalDate

@Composable
fun ReviewScreen(viewModel: MainViewModel) {
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val weekAgo = LocalDate.now().minusDays(7).toString()
    val thisWeekRecords = allRecords.filter { it.date >= weekAgo }
    
    val workBlocksThisWeek = thisWeekRecords.sumOf { 
        (if (it.workBlock1) 1 else 0) + (if (it.workBlock2) 1 else 0) + (if (it.workBlock3) 1 else 0).toInt()
    }
    val hoursFocused = workBlocksThisWeek * 1.5
    
    val exerciseDays = thisWeekRecords.count { it.exerciseDone && it.exerciseDuration >= 30 }
    
    val recentMoods = thisWeekRecords.map { it.mood }
    val avgMood = if (recentMoods.isNotEmpty()) recentMoods.average() else 0.0
    
    val summaryText = "This week: $workBlocksThisWeek work blocks, ${hoursFocused} hrs focus, $exerciseDays/7 exercise, mood avg ${String.format("%.1f", avgMood)}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("Weekly Review", fontSize = 32.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Summary", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))
                Text(summaryText, fontSize = 16.sp, lineHeight = 24.sp)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Weekly Summary", summaryText)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Export for Accountability", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                // Simple JSON-like backup text to clipboard
                val backupData = thisWeekRecords.joinToString(separator = "\n") { 
                    "Date: ${it.date} | Blocks: ${(if(it.workBlock1) 1 else 0) + (if(it.workBlock2) 1 else 0) + (if(it.workBlock3) 1 else 0)} | Sleep: ${it.sleepHours} | Mood: ${it.mood}" 
                }
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Backup Data", backupData)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, "Backup copied to clipboard", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Backup Data (Copy to Clipboard)", fontSize = 16.sp)
        }
    }
}
