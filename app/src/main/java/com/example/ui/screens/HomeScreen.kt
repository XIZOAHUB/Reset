package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DailyRecord
import com.example.ui.MainViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val record by viewModel.todayRecord.collectAsStateWithLifecycle()
    val currentStreak by viewModel.currentStreak.collectAsStateWithLifecycle()
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()

    var showResetDialog by remember { mutableStateOf(false) }

    // Calculate this week's stats
    val weekAgo = LocalDate.now().minusDays(7).toString()
    val thisWeekRecords = allRecords.filter { it.date >= weekAgo }
    val workBlocksThisWeek = thisWeekRecords.sumOf { 
        (if (it.workBlock1) 1 else 0) + (if (it.workBlock2) 1 else 0) + (if (it.workBlock3) 1 else 0).toInt()
    }
    val hoursFocused = workBlocksThisWeek * 1.5

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        val isStreakActive = !record.relapsedToday && currentStreak > 0
        Text(
            text = "Day $currentStreak ${if (isStreakActive) "✓" else ""}",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = if (isStreakActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp).testTag("streak_counter")
        )

        // Subheader
        Text(
            text = "$currentStreak days | $workBlocksThisWeek work blocks | ${hoursFocused}h focused this week",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Grid / Tracker Items
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                
                // Exercise
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = record.exerciseDone,
                        onCheckedChange = { done ->
                            viewModel.updateTodayRecord(record.copy(exerciseDone = done, exerciseDuration = if (done) 30 else 0))
                        },
                        modifier = Modifier.testTag("exercise_checkbox")
                    )
                    Text("Exercise Done", modifier = Modifier.weight(1f))
                    if (record.exerciseDone) {
                        OutlinedTextField(
                            value = record.exerciseDuration.toString(),
                            onValueChange = { 
                                val dur = it.toIntOrNull() ?: 0
                                viewModel.updateTodayRecord(record.copy(exerciseDuration = dur)) 
                            },
                            label = { Text("Mins") },
                            modifier = Modifier.width(80.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))

                // Work Blocks
                Text("Work Blocks (90m)", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp, top = 8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = record.workBlock1, onCheckedChange = { viewModel.updateTodayRecord(record.copy(workBlock1 = it)) })
                    Text("Block 1")
                    Spacer(modifier = Modifier.width(8.dp))
                    Checkbox(checked = record.workBlock2, onCheckedChange = { viewModel.updateTodayRecord(record.copy(workBlock2 = it)) })
                    Text("Block 2")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = record.workBlock3, onCheckedChange = { viewModel.updateTodayRecord(record.copy(workBlock3 = it)) })
                    Text("Block 3")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Cold Shower
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = record.coldShower, onCheckedChange = { viewModel.updateTodayRecord(record.copy(coldShower = it)) })
                    Text("Cold Shower (Optional)")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Sleep
                OutlinedTextField(
                    value = record.sleepHours,
                    onValueChange = { viewModel.updateTodayRecord(record.copy(sleepHours = it)) },
                    label = { Text("Sleep Hours (Target: 8h)") },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Mood Slider
                Text("Mood", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text("😔")
                    Slider(
                        value = record.mood.toFloat(),
                        onValueChange = { viewModel.updateTodayRecord(record.copy(mood = it.toInt())) },
                        valueRange = 1f..10f,
                        steps = 8,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                    )
                    Text("🤩")
                }
                Text("Current: ${record.mood}/10", fontSize = 12.sp, modifier = Modifier.padding(start = 12.dp), color = Color.Gray)

                Spacer(modifier = Modifier.height(16.dp))

                // Notes
                OutlinedTextField(
                    value = record.notes,
                    onValueChange = { viewModel.updateTodayRecord(record.copy(notes = it)) },
                    label = { Text("Notes / Triggers") },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(120.dp),
                    maxLines = 4
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Reset Button
        Button(
            onClick = { showResetDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
            modifier = Modifier.fillMaxWidth(0.8f).height(50.dp).testTag("reset_button")
        ) {
            Text("Reset Streak", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Are you sure you want to reset?") },
            text = { Text("This will break your current streak and reset it to 0. Only do this if you actually relapsed.") },
            confirmButton = {
                TextButton(onClick = { 
                    viewModel.resetStreak()
                    showResetDialog = false 
                }) {
                    Text("Yes, Reset", color = MaterialTheme.colorScheme.tertiary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
