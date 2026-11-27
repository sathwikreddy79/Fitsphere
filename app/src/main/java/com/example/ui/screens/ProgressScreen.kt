package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyLog
import com.example.data.model.HabitItem
import com.example.data.model.PersonalRecord
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassCard
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.StatPill
import com.example.ui.theme.TrendLineChart
import com.example.ui.theme.WeeklyBarChart
import com.example.ui.theme.WellnessDisclaimerBanner

@Composable
fun ProgressScreen(
    profile: UserProfile,
    workouts: List<WorkoutLog>,
    dailyLogs: List<DailyLog>,
    habits: List<HabitItem>,
    personalRecords: List<PersonalRecord>,
    progressInsightState: UiState<String>?,
    onGenerateInsights: () -> Unit,
    onLogWeight: (Double) -> Unit,
    onAddPersonalRecord: (String, Double, String) -> Unit,
    onDeletePersonalRecord: (String) -> Unit,
    onAddHabit: (String, String) -> Unit,
    onDeleteHabit: (String) -> Unit,
    onExportCsv: () -> Unit = {}
) {
    var showWeightDialog by remember { mutableStateOf(false) }
    var showPrDialog by remember { mutableStateOf(false) }
    var showHabitDialog by remember { mutableStateOf(false) }

    val totalWorkouts = workouts.count { it.completed }
    val totalMinutes = workouts.sumOf { it.durationMin }
    val weightLogs = dailyLogs.filter { it.weightKg != null }.reversed()
    val weightPoints = if (weightLogs.isNotEmpty()) weightLogs.map { it.weightKg!!.toFloat() } else listOf(profile.weightKg.toFloat())
    val weightLabels = if (weightLogs.isNotEmpty()) weightLogs.map { it.dateKey.takeLast(5) } else listOf("Current")
    val readinessPoints = dailyLogs.reversed().map { it.readinessScore.toFloat() }.ifEmpty { listOf(80f, 82f) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Consistency Summary
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatPill(
                    icon = Icons.Rounded.FitnessCenter,
                    label = "Workouts",
                    value = "$totalWorkouts done",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    icon = Icons.Rounded.CheckCircle,
                    label = "Total Time",
                    value = "${totalMinutes} min",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // AI Progress Intelligence
        item {
            GlassCard(accentBorder = true) {
                SectionHeader(
                    title = "AI Progress Intelligence",
                    subtitle = "Realistic trend analysis based on your logs"
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onGenerateInsights,
                    enabled = progressInsightState !is UiState.Loading,
                    modifier = Modifier.fillMaxWidth().testTag("generate_progress_insights_btn")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Analyze My Progress Trends")
                }
                Spacer(Modifier.height(8.dp))
                FilledTonalButton(
                    onClick = onExportCsv,
                    modifier = Modifier.fillMaxWidth().testTag("progress_export_csv_btn")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Generate & Export CSV File")
                }
                when (progressInsightState) {
                    is UiState.Loading -> {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Analyzing workout & habit trends...")
                        }
                    }
                    is UiState.Error -> {
                        Spacer(Modifier.height(8.dp))
                        Text(progressInsightState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    is UiState.Success -> {
                        Spacer(Modifier.height(10.dp))
                        Text(progressInsightState.data, style = MaterialTheme.typography.bodyMedium)
                    }
                    null -> Unit
                }
                Spacer(Modifier.height(8.dp))
                WellnessDisclaimerBanner(
                    text = "AI insights summarize your logged trends for motivation and do not guarantee specific weight or medical outcomes."
                )
            }
        }

        // Readiness & Habit Completion Chart
        item {
            GlassCard {
                Text("Adaptive Energy & Habit Consistency", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                TrendLineChart(
                    points = readinessPoints,
                    labels = dailyLogs.reversed().map { it.dateKey.takeLast(5) }.ifEmpty { listOf("Today") },
                    lineColor = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(14.dp))
                Text("Recent Workout Minutes", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                val recentW = workouts.take(7).reversed()
                WeeklyBarChart(
                    labels = recentW.map { it.dateKey.takeLast(5) }.ifEmpty { listOf("None") },
                    values = recentW.map { it.durationMin.toFloat() }.ifEmpty { listOf(0f) },
                    barColor = CyberCyan
                )
            }
        }

        // Optional Weight Tracking
        item {
            GlassCard {
                SectionHeader(
                    title = "Optional Weight Trend",
                    subtitle = "Latest: ${"%.1f".format(weightPoints.last())} kg",
                    actionLabel = "Log Weight",
                    onActionClick = { showWeightDialog = true }
                )
                Spacer(Modifier.height(10.dp))
                TrendLineChart(
                    points = weightPoints,
                    labels = weightLabels,
                    lineColor = AmberEnergy
                )
            }
        }

        // Personal Records
        item {
            SectionHeader(
                title = "Personal Records",
                subtitle = "${personalRecords.size} milestones tracked",
                actionLabel = "+ Add PR",
                actionTag = "add_pr_btn",
                onActionClick = { showPrDialog = true }
            )
        }
        if (personalRecords.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        "No personal records logged yet. Tap + Add PR to track bench press, squat, 5K run, or plank bests!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(personalRecords, key = { it.id }) { pr ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberEnergy)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pr.exerciseName, style = MaterialTheme.typography.titleSmall)
                            Text(pr.valueDisplay, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDeletePersonalRecord(pr.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete PR")
                        }
                    }
                }
            }
        }

        // Custom Habits Management
        item {
            SectionHeader(
                title = "Tracked Habits",
                subtitle = "Manage your daily wellness checklist",
                actionLabel = "+ Habit",
                onActionClick = { showHabitDialog = true }
            )
        }
        items(habits, key = { it.id }) { h ->
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(h.title, style = MaterialTheme.typography.titleSmall)
                        Text("${h.category} • +${h.xpReward} XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { onDeleteHabit(h.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete habit")
                    }
                }
            }
        }
    }

    if (showWeightDialog) {
        var weightStr by remember { mutableStateOf(profile.weightKg.toString()) }
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            title = { Text("Log Body Weight (Optional)") },
            text = {
                OutlinedTextField(
                    value = weightStr,
                    onValueChange = { weightStr = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val v = weightStr.toDoubleOrNull()?.coerceIn(25.0, 300.0)
                    if (v != null) onLogWeight(v)
                    showWeightDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showWeightDialog = false }) { Text("Cancel") } }
        )
    }

    if (showPrDialog) {
        var exName by remember { mutableStateOf("") }
        var valStr by remember { mutableStateOf("") }
        var unitStr by remember { mutableStateOf("kg") }
        AlertDialog(
            onDismissRequest = { showPrDialog = false },
            title = { Text("Add Personal Record") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = exName, onValueChange = { exName = it }, label = { Text("Exercise (e.g., Squat, 5K Run)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = valStr, onValueChange = { valStr = it }, label = { Text("Value") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = unitStr, onValueChange = { unitStr = it }, label = { Text("Unit (kg/reps/min)") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val num = valStr.toDoubleOrNull() ?: 1.0
                    onAddPersonalRecord(exName.ifBlank { "Personal Best" }, num, unitStr.ifBlank { "kg" })
                    showPrDialog = false
                }) { Text("Save PR") }
            },
            dismissButton = { TextButton(onClick = { showPrDialog = false }) { Text("Cancel") } }
        )
    }

    if (showHabitDialog) {
        var title by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Wellness") }
        AlertDialog(
            onDismissRequest = { showHabitDialog = false },
            title = { Text("Create Daily Habit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Habit Title") }, singleLine = true)
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Category") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) onAddHabit(title, cat)
                    showHabitDialog = false
                }) { Text("Add Habit") }
            },
            dismissButton = { TextButton(onClick = { showHabitDialog = false }) { Text("Cancel") } }
        )
    }
}
