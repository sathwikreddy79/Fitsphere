package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.FitSphereCatalog
import com.example.data.model.DailyLog
import com.example.data.model.RecoveryRoutine
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassCard
import com.example.ui.theme.ProgressRingCanvas
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.WellnessDisclaimerBanner
import kotlinx.coroutines.delay

@Composable
fun RecoveryScreen(
    todayLog: DailyLog?,
    onSubmitReadiness: (sleep: Int, energy: Int, mood: Int, soreness: Int, stress: Int) -> Unit
) {
    var sleepQ by remember(todayLog) { mutableIntStateOf((todayLog?.sleepQuality ?: 4L).toInt()) }
    var energy by remember(todayLog) { mutableIntStateOf((todayLog?.energyLevel ?: 4L).toInt()) }
    var mood by remember(todayLog) { mutableIntStateOf((todayLog?.moodScore ?: 4L).toInt()) }
    var soreness by remember(todayLog) { mutableIntStateOf((todayLog?.sorenessLevel ?: 2L).toInt()) }
    var stress by remember(todayLog) { mutableIntStateOf((todayLog?.stressLevel ?: 2L).toInt()) }

    val previewScore = ((sleepQ * 5 + energy * 5 + mood * 4 + (6 - soreness) * 3 + (6 - stress) * 3)).coerceIn(15, 100)
    val previewLabel = when {
        previewScore >= 75 -> "High Energy"
        previewScore >= 50 -> "Moderate Energy"
        else -> "Low Energy"
    }
    val guidance = when {
        previewScore >= 75 -> "High energy readiness: regular strength, cardio, or progressive workout fits well today."
        previewScore >= 50 -> "Moderate energy readiness: consider lighter training, shorter sets, or steady Zone 2 movement."
        else -> "Low energy readiness: prioritize rest, gentle stretching, mobility, or breathwork recovery."
    }

    var activeRoutine by remember { mutableStateOf<RecoveryRoutine?>(FitSphereCatalog.recoveryRoutines.first()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_recovery_zen),
                    contentDescription = "Smart Recovery Hub",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.9f))))
                )
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text("Smart Recovery & Readiness", style = MaterialTheme.typography.headlineSmall)
                    Text("Adaptive Energy Score, Breathing Orb & Mobility Flows", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        // Adaptive Energy Score Interactive Check-In
        item {
            GlassCard(accentBorder = true) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    ProgressRingCanvas(
                        progress = previewScore / 100f,
                        ringColor = when {
                            previewScore >= 75 -> MaterialTheme.colorScheme.primary
                            previewScore >= 50 -> AmberEnergy
                            else -> CyberCyan
                        },
                        size = 88.dp,
                        centerLabel = "$previewScore%",
                        centerSubLabel = previewLabel
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Adaptive Energy Score", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(guidance, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(12.dp))
                WellnessSlider("Sleep Quality", sleepQ) { sleepQ = it }
                WellnessSlider("Energy Level", energy) { energy = it }
                WellnessSlider("Mood", mood) { mood = it }
                WellnessSlider("Muscle Soreness (1=Low, 5=High)", soreness) { soreness = it }
                WellnessSlider("Stress Level (1=Low, 5=High)", stress) { stress = it }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onSubmitReadiness(sleepQ, energy, mood, soreness, stress) },
                    modifier = Modifier.fillMaxWidth().testTag("save_readiness_checkin_btn")
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Daily Readiness (+20 XP)")
                }
                Spacer(Modifier.height(8.dp))
                WellnessDisclaimerBanner(
                    text = "Informational wellness indicator only—based solely on your self-reported inputs, not a medical assessment."
                )
            }
        }

        // Interactive Guided Breathing / Routine Timer
        activeRoutine?.let { routine ->
            item {
                GuidedRecoveryPlayer(routine = routine)
            }
        }

        // Recovery Routines List
        item {
            SectionHeader(title = "Guided Recovery Routines", subtitle = "Stretching, mobility, breathing & sleep wind-down")
        }
        items(FitSphereCatalog.recoveryRoutines, key = { it.id }) { routine ->
            GlassCard(onClick = { activeRoutine = routine }) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when (routine.type) {
                            "Breathing" -> Icons.Rounded.Air
                            "Sleep Routine" -> Icons.Rounded.Bedtime
                            else -> Icons.Rounded.SelfImprovement
                        },
                        contentDescription = routine.type,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(routine.title, style = MaterialTheme.typography.titleSmall)
                        Text("${routine.type} • ${routine.durationMin} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(routine.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun WellnessSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("$value / 5", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt().coerceIn(1, 5)) },
            valueRange = 1f..5f,
            steps = 3
        )
    }
}

@Composable
private fun GuidedRecoveryPlayer(routine: RecoveryRoutine) {
    var running by remember(routine.id) { mutableStateOf(false) }
    var secLeft by remember(routine.id) { mutableIntStateOf(routine.durationMin * 60) }
    var breathTick by remember(routine.id) { mutableIntStateOf(0) }

    LaunchedEffect(running, routine.id) {
        while (running && secLeft > 0) {
            delay(1000L)
            secLeft -= 1
            breathTick += 1
        }
        if (secLeft == 0) running = false
    }

    val isBreathing = routine.inhaleSec > 0
    val cycleLen = (routine.inhaleSec + routine.holdSec + routine.exhaleSec).coerceAtLeast(1)
    val posInCycle = breathTick % cycleLen
    val phaseText = when {
        !isBreathing -> if (running) "Follow Routine" else "Ready"
        !running -> "Tap Start"
        posInCycle < routine.inhaleSec -> "Inhale (${routine.inhaleSec - posInCycle}s)"
        posInCycle < routine.inhaleSec + routine.holdSec -> "Hold (${routine.inhaleSec + routine.holdSec - posInCycle}s)"
        else -> "Exhale (${cycleLen - posInCycle}s)"
    }
    val targetOrbScale = when {
        !running -> 0.6f
        !isBreathing -> 0.8f
        posInCycle < routine.inhaleSec -> 1.0f
        posInCycle < routine.inhaleSec + routine.holdSec -> 1.0f
        else -> 0.45f
    }
    val orbScale by animateFloatAsState(
        targetValue = targetOrbScale,
        animationSpec = tween(durationMillis = 900),
        label = "breathingOrb"
    )

    GlassCard(accentBorder = true) {
        Text(routine.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                val primary = MaterialTheme.colorScheme.secondary
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = primary.copy(alpha = 0.22f),
                        radius = (size.minDimension / 2f) * orbScale
                    )
                    drawCircle(
                        color = primary,
                        radius = (size.minDimension / 3.2f) * orbScale
                    )
                }
                Text(
                    text = "%02d:%02d".format(secLeft / 60, secLeft % 60),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(phaseText, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                routine.steps.forEach { s ->
                    Text("• $s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { running = !running }, modifier = Modifier.weight(1f)) {
                Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (running) "Pause" else "Start Guided Timer")
            }
            OutlinedButton(onClick = {
                running = false
                secLeft = routine.durationMin * 60
                breathTick = 0
            }) { Text("Reset") }
        }
    }
}
