package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfile
import com.example.ui.theme.GlassCard
import com.example.ui.theme.WellnessDisclaimerBanner

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialName: String,
    photoUrl: String?,
    existingProfile: UserProfile?,
    onCompleteOnboarding: (
        displayName: String,
        photoUrl: String?,
        goal: String,
        ageRange: String,
        level: String,
        diet: String,
        cuisine: String,
        equipment: List<String>,
        workoutPrefs: List<String>,
        weightKg: Double,
        schedule: String,
        sleepRoutine: String,
        sleepHours: Double
    ) -> Unit
) {
    var displayName by remember { mutableStateOf(existingProfile?.displayName ?: initialName.ifBlank { "Athlete" }) }
    var goal by remember { mutableStateOf(existingProfile?.fitnessGoal ?: "build_muscle") }
    var ageRange by remember { mutableStateOf(existingProfile?.ageRange ?: "25-34") }
    var level by remember { mutableStateOf(existingProfile?.activityLevel ?: "intermediate") }
    var diet by remember { mutableStateOf(existingProfile?.dietPreference ?: "non_veg") }
    var cuisine by remember { mutableStateOf(existingProfile?.cuisinePreference ?: "both") }
    var weightText by remember { mutableStateOf((existingProfile?.weightKg ?: 70.0).toString()) }
    var scheduleNote by remember { mutableStateOf(existingProfile?.dailyScheduleNote ?: "Morning 7 AM • 45 min window") }
    var sleepNote by remember { mutableStateOf(existingProfile?.sleepRoutineNote ?: "10:30 PM – 6:00 AM") }
    var sleepHours by remember { mutableFloatStateOf((existingProfile?.sleepTargetHours ?: 7.5).toFloat()) }

    val selectedEquipment = remember {
        mutableStateListOf<String>().apply {
            addAll(existingProfile?.equipment?.ifEmpty { listOf("Bodyweight", "Dumbbells") } ?: listOf("Bodyweight", "Dumbbells"))
        }
    }
    val selectedWorkouts = remember {
        mutableStateListOf<String>().apply {
            addAll(existingProfile?.workoutPreferences?.ifEmpty { listOf("Strength", "HIIT") } ?: listOf("Strength", "HIIT"))
        }
    }

    val goals = listOf(
        "build_muscle" to "Build Muscle",
        "lose_fat" to "Lean & Fat Loss",
        "endurance" to "Endurance",
        "stay_active" to "Stay Active"
    )
    val ageRanges = listOf("18-24", "25-34", "35-44", "45-54", "55+")
    val levels = listOf("beginner" to "Beginner", "intermediate" to "Intermediate", "advanced" to "Advanced")
    val diets = listOf(
        "non_veg" to "Non-Veg",
        "vegetarian" to "Vegetarian",
        "eggetarian" to "Eggetarian",
        "vegan" to "Vegan"
    )
    val cuisines = listOf("indian" to "Indian", "international" to "International", "both" to "Both")
    val equipmentChoices = listOf("Bodyweight", "Dumbbells", "Barbell & Rack", "Resistance Bands", "Kettlebell", "Yoga Mat", "Pull-up Bar")
    val workoutChoices = listOf("Strength", "Home", "HIIT", "Cardio", "Yoga", "Mobility", "Calisthenics")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp)) {
            Text(
                text = "Personalize Your Blueprint",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tell FitSphere AI about your goals, routine, and food preferences to build your adaptive dashboard & My Blueprint.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            GlassCard(accentBorder = true) {
                Text("Identity & Goal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                )
                Spacer(Modifier.height(12.dp))
                Text("Primary Fitness Goal", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    goals.forEach { (key, label) ->
                        ChoiceChip(label, goal == key) { goal = key }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Age Range", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ageRanges.forEach { ar -> ChoiceChip(ar, ageRange == ar) { ageRange = ar } }
                }
                Spacer(Modifier.height(10.dp))
                Text("Activity Level", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    levels.forEach { (key, label) -> ChoiceChip(label, level == key) { level = key } }
                }
            }

            Spacer(Modifier.height(14.dp))

            GlassCard {
                Text("Equipment & Workout Style", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text("Available Equipment", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    equipmentChoices.forEach { eq ->
                        val active = eq in selectedEquipment
                        ChoiceChip(eq, active) {
                            if (active && selectedEquipment.size > 1) selectedEquipment.remove(eq)
                            else if (!active) selectedEquipment.add(eq)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Preferred Training Styles", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    workoutChoices.forEach { wk ->
                        val active = wk in selectedWorkouts
                        ChoiceChip(wk, active) {
                            if (active && selectedWorkouts.size > 1) selectedWorkouts.remove(wk)
                            else if (!active) selectedWorkouts.add(wk)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            GlassCard {
                Text("Nutrition, Schedule & Sleep", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                Text("Dietary Preference", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    diets.forEach { (k, l) -> ChoiceChip(l, diet == k) { diet = k } }
                }
                Spacer(Modifier.height(8.dp))
                Text("Cuisine Focus", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    cuisines.forEach { (k, l) -> ChoiceChip(l, cuisine == k) { cuisine = k } }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Optional Body Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = scheduleNote,
                    onValueChange = { scheduleNote = it },
                    label = { Text("Daily Schedule Window") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = sleepNote,
                    onValueChange = { sleepNote = it },
                    label = { Text("Sleep Routine") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Sleep Target", style = MaterialTheme.typography.labelLarge)
                    Text("${"%.1f".format(sleepHours)} hrs", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = sleepHours,
                    onValueChange = { sleepHours = it },
                    valueRange = 5f..10f,
                    steps = 9
                )
            }

            Spacer(Modifier.height(14.dp))
            WellnessDisclaimerBanner(
                text = "Targets are general fitness & educational estimates, not medical prescriptions."
            )
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val weight = weightText.toDoubleOrNull()?.coerceIn(30.0, 250.0) ?: 70.0
                    onCompleteOnboarding(
                        displayName.trim().ifBlank { "Athlete" },
                        photoUrl,
                        goal,
                        ageRange,
                        level,
                        diet,
                        cuisine,
                        selectedEquipment.toList(),
                        selectedWorkouts.toList(),
                        weight,
                        scheduleNote.trim(),
                        sleepNote.trim(),
                        sleepHours.toDouble()
                    )
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("complete_onboarding_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Generate My Blueprint & Enter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold) },
        leadingIcon = if (selected) {
            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.primary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
        )
    )
}
