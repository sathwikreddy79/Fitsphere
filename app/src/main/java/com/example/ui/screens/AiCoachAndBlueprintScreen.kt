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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatMessage
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.theme.GlassCard
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.WellnessDisclaimerBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCoachScreen(
    profile: UserProfile,
    coachMessages: List<ChatMessage>,
    coachBusy: Boolean,
    weeklyScheduleState: UiState<String>?,
    blueprintBusy: Boolean,
    blueprintStreamText: String? = null,
    initialTab: Int = 0,
    onSendCoachMessage: (String) -> Unit,
    onAnswerAllQuestions: (List<String>) -> Unit = {},
    onGenerateWeeklySchedule: () -> Unit,
    onRegenerateBlueprint: () -> Unit,
    onEditOnboarding: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val tabs = listOf("AI Coach Chat", "Weekly Plan", "My Blueprint")

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        when (selectedTab) {
            0 -> CoachChatTab(
                messages = coachMessages,
                busy = coachBusy,
                onSend = onSendCoachMessage,
                onAnswerAll = onAnswerAllQuestions
            )
            1 -> WeeklyScheduleTab(
                scheduleState = weeklyScheduleState,
                onGenerate = onGenerateWeeklySchedule
            )
            2 -> MyBlueprintTab(
                profile = profile,
                busy = blueprintBusy,
                streamingText = blueprintStreamText,
                onRegenerate = onRegenerateBlueprint,
                onEditPreferences = onEditOnboarding
            )
        }
    }
}

@Composable
private fun CoachChatTab(
    messages: List<ChatMessage>,
    busy: Boolean,
    onSend: (String) -> Unit,
    onAnswerAll: (List<String>) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val quickPrompts = listOf(
        "Build me a 4-day muscle workout plan",
        "Swap barbell squats for dumbbell/home alternatives",
        "Explain proper Romanian Deadlift form",
        "Give me a motivational check-in for today"
    )
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = { onAnswerAll(quickPrompts) },
                modifier = Modifier.testTag("coach_answer_all_btn")
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Answer All ${quickPrompts.size} Questions Fast")
            }
            if (busy) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("Live", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickPrompts) { prompt ->
                FilterChip(
                    selected = false,
                    onClick = { onSend(prompt) },
                    label = { Text(prompt) }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (msg.fromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (msg.fromUser) "You" else "FitSphere AI Coach",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = msg.text.ifBlank { if (msg.streaming) "Answering..." else "" },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Ask your AI fitness coach...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (input.isNotBlank()) {
                        onSend(input)
                        input = ""
                    }
                }),
                modifier = Modifier.weight(1f).testTag("coach_chat_input")
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    onSend(input)
                    input = ""
                },
                enabled = input.isNotBlank(),
                modifier = Modifier.testTag("coach_chat_send_btn")
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Send message")
            }
        }
    }
}

@Composable
private fun WeeklyScheduleTab(
    scheduleState: UiState<String>?,
    onGenerate: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(accentBorder = true) {
                SectionHeader(
                    title = "AI Weekly Workout Schedule",
                    subtitle = "Adapts to your fitness level, goal & available equipment"
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onGenerate,
                    enabled = scheduleState !is UiState.Loading,
                    modifier = Modifier.fillMaxWidth().testTag("generate_weekly_schedule_btn")
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Generate 7-Day Schedule")
                }
            }
        }
        when (scheduleState) {
            is UiState.Loading -> item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Building your 7-day training & recovery split...")
                    }
                }
            }
            is UiState.Error -> item {
                GlassCard { Text(scheduleState.message, color = MaterialTheme.colorScheme.error) }
            }
            is UiState.Success -> item {
                GlassCard {
                    Text(scheduleState.data, style = MaterialTheme.typography.bodyMedium)
                }
            }
            null -> item {
                GlassCard {
                    Text(
                        "Tap Generate 7-Day Schedule to get a personalized week balancing progressive workouts and recovery days.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MyBlueprintTab(
    profile: UserProfile,
    busy: Boolean,
    streamingText: String?,
    onRegenerate: () -> Unit,
    onEditPreferences: () -> Unit
) {
    val displaySummary = streamingText?.takeIf { it.isNotBlank() } ?: profile.blueprintSummary
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(accentBorder = true) {
                SectionHeader(
                    title = "My Blueprint",
                    subtitle = "${formatGoalLabel(profile.fitnessGoal)} • ${profile.activityLevel.replaceFirstChar { it.uppercase() }}"
                )
                Spacer(Modifier.height(10.dp))
                Text("• Daily Energy Estimate: ${profile.dailyCalorieTarget} kcal", style = MaterialTheme.typography.bodySmall)
                Text("• Daily Protein Target: ${profile.dailyProteinTargetG}g", style = MaterialTheme.typography.bodySmall)
                Text("• Hydration Goal: ${profile.dailyWaterTargetMl} ml", style = MaterialTheme.typography.bodySmall)
                Text("• Sleep Target: ${profile.sleepTargetHours}h (${profile.sleepRoutineNote})", style = MaterialTheme.typography.bodySmall)
                Text("• Equipment: ${profile.equipment.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onEditPreferences, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Inputs")
                    }
                    Button(
                        onClick = onRegenerate,
                        enabled = !busy,
                        modifier = Modifier.weight(1f).testTag("regenerate_blueprint_btn")
                    ) {
                        if (busy) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Refresh AI Plan")
                    }
                }
            }
        }

        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Personalized AI Blueprint", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = displaySummary.ifBlank {
                        if (busy) "Generating your personalized blueprint..."
                        else "Tap 'Refresh AI Plan' above to generate your full AI Body & Habit Blueprint covering training rhythm, nutrition habits, hydration reminders, and sleep anchors."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        item {
            WellnessDisclaimerBanner(
                text = "My Blueprint offers general wellness and habit organization guidance—not medical diagnosis, treatment, or guaranteed outcomes."
            )
        }
    }
}

internal fun formatGoalLabel(goal: String): String = when (goal) {
    "build_muscle" -> "Build Muscle"
    "lose_fat" -> "Lose Fat"
    "endurance" -> "Endurance & Stamina"
    "stay_active" -> "Stay Active"
    else -> goal.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

