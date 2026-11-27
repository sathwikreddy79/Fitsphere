package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.FitSphereCatalog
import com.example.data.model.GeneratedRoutine
import com.example.data.model.UiState
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutProgram
import com.example.ui.components.WorkoutHowToVideoDialog
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassCard
import com.example.ui.theme.ProgressRingCanvas
import com.example.ui.theme.SectionHeader
import com.example.ui.viewmodel.ActiveWorkoutTimerState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutsScreen(
    workouts: List<WorkoutLog>,
    timerState: ActiveWorkoutTimerState,
    generatedRoutineState: UiState<GeneratedRoutine>?,
    onStartWorkout: (WorkoutProgram) -> Unit,
    onToggleTimerPlayPause: () -> Unit,
    onAdjustTimer: (Int) -> Unit,
    onAdvanceStep: () -> Unit,
    onCompleteWorkout: () -> Unit,
    onDismissPlayer: () -> Unit,
    onLogManualWorkout: (String, String, Int, Int, String, Int) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    onGenerateRoutine: (Int, String, String, String, String, String) -> Unit,
    onClearGeneratedRoutine: () -> Unit,
    onOpenVideoHub: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedProgramDetail by remember { mutableStateOf<WorkoutProgram?>(null) }
    var activeVideoProgram by remember { mutableStateOf<Pair<WorkoutProgram, Int>?>(null) }
    var showGeneratorDialog by remember { mutableStateOf(false) }
    var showManualLogDialog by remember { mutableStateOf(false) }

    val filteredPrograms = remember(selectedCategory) {
        if (selectedCategory == "All") FitSphereCatalog.workoutPrograms
        else FitSphereCatalog.workoutPrograms.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Live Workout & Rest Timer Player
        if (timerState.program != null) {
            item {
                LiveWorkoutPlayerCard(
                    state = timerState,
                    onTogglePlayPause = onToggleTimerPlayPause,
                    onAdjustTimer = onAdjustTimer,
                    onNext = onAdvanceStep,
                    onComplete = onCompleteWorkout,
                    onDismiss = onDismissPlayer,
                    onWatchFormVideo = {
                        activeVideoProgram = timerState.program to timerState.exerciseIndex
                    }
                )
            }
        }

        // Smart Routine Generator Hero Card
        item {
            GlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Smart Routine Generator", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Generate custom 5–60 min workouts by equipment, home/gym, goal & difficulty.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = { showGeneratorDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("open_routine_generator_btn")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Generate")
                    }
                }

                when (generatedRoutineState) {
                    is UiState.Loading -> {
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Crafting your customized AI routine...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is UiState.Error -> {
                        Spacer(Modifier.height(10.dp))
                        Text(generatedRoutineState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    is UiState.Success -> {
                        val r = generatedRoutineState.data
                        val asProgram = WorkoutProgram(
                            id = "ai_${r.title.hashCode()}",
                            title = r.title,
                            category = r.category,
                            difficulty = r.difficulty,
                            durationMin = r.durationMin,
                            caloriesEst = r.caloriesEst,
                            equipment = r.equipment,
                            description = "AI-tailored routine (${r.equipment})",
                            exercises = r.exercises
                        )
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(r.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                    IconButton(onClick = onClearGeneratedRoutine) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss generated routine")
                                    }
                                }
                                Text("${r.durationMin} min • ${r.difficulty} • ${r.exercises.size} exercises", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                r.exercises.forEach { ex ->
                                    Text("• ${ex.name}: ${ex.sets}x${ex.reps} (Rest ${ex.restSec}s)", style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { activeVideoProgram = asProgram to 0 },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("How-To Video")
                                    }
                                    Button(
                                        onClick = { onStartWorkout(asProgram) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Start Routine")
                                    }
                                }
                            }
                        }
                    }
                    null -> Unit
                }
            }
        }

        // Weekly Workout Calendar Strip
        item {
            GlassCard {
                SectionHeader(
                    title = "Weekly Workout Calendar",
                    subtitle = "${workouts.count { it.completed }} sessions logged",
                    actionLabel = "+ Quick Log",
                    actionTag = "quick_log_workout_btn",
                    onActionClick = { showManualLogDialog = true }
                )
                Spacer(Modifier.height(10.dp))
                val days = listOf("M", "T", "W", "T", "F", "S", "S")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    days.forEachIndexed { idx, d ->
                        val active = idx < workouts.size.coerceAtMost(7)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = d,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (active) "Done" else "Plan",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Category Filter Pills (All 10 workout modules) + Video Hub Shortcut
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Workout Video Library", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(
                    onClick = onOpenVideoHub,
                    modifier = Modifier.testTag("workouts_open_video_hub_btn")
                ) {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("All Videos")
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FitSphereCatalog.workoutCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
        }

        // Workout Programs Library
        items(filteredPrograms, key = { it.id }) { program ->
            GlassCard(onClick = { selectedProgramDetail = program }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { activeVideoProgram = program to 0 }
                    ) {
                        Image(
                            painter = painterResource(
                                id = when (program.category.lowercase()) {
                                    "yoga", "stretching", "mobility", "home", "bodyweight" -> R.drawable.img_video_trainer_mat
                                    "hiit", "cardio", "dumbbell" -> R.drawable.img_video_trainer_squat
                                    else -> R.drawable.img_video_trainer_strength
                                }
                            ),
                            contentDescription = "Play ${program.title} step-by-step coach video",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.40f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CyberCyan.copy(alpha = 0.90f),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "Play form video",
                                        tint = Color.Black,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(program.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${program.category.uppercase()} • ${program.difficulty.replaceFirstChar { it.uppercase() }} • ${program.durationMin}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            program.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { selectedProgramDetail = program },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Exercises")
                    }
                    OutlinedButton(
                        onClick = { activeVideoProgram = program to 0 },
                        modifier = Modifier.weight(1f).testTag("watch_workout_video_${program.id}")
                    ) {
                        Icon(Icons.Rounded.VideoLibrary, contentDescription = "Watch how-to video", modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Video")
                    }
                    Button(
                        onClick = { onStartWorkout(program) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("Start")
                    }
                }
            }
        }

        // Workout History
        item {
            SectionHeader(
                title = "Workout History",
                subtitle = "Synced in real time to your FitSphere cloud"
            )
        }
        if (workouts.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = "No workouts logged yet. Start any guided program above or tap Quick Log to record your first session!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(workouts, key = { it.id }) { log ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${log.category.uppercase()} • ${log.durationMin} min • ${log.caloriesBurned} kcal • ${log.dateKey}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteWorkout(log.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete workout", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    // Exercise Detail Modal
    selectedProgramDetail?.let { prog ->
        AlertDialog(
            onDismissRequest = { selectedProgramDetail = null },
            title = { Text(prog.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${prog.durationMin} min • ${prog.equipment} • Est. ${prog.caloriesEst} kcal", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    prog.exercises.forEachIndexed { idx, ex ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${idx + 1}. ${ex.name}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { activeVideoProgram = prog to idx }) {
                                        Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Video")
                                    }
                                }
                                Text("${ex.sets} sets • ${ex.reps} • Rest ${ex.restSec}s • ${ex.targetMuscles}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(2.dp))
                                Text(ex.instructions, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onStartWorkout(prog)
                    selectedProgramDetail = null
                }) {
                    Text("Start Session")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedProgramDetail = null }) { Text("Close") }
            }
        )
    }

    // Smart Routine Generator Dialog
    if (showGeneratorDialog) {
        var duration by remember { mutableIntStateOf(15) }
        var environment by remember { mutableStateOf("Home") }
        var equipment by remember { mutableStateOf("Dumbbells") }
        var level by remember { mutableStateOf("Intermediate") }
        var goal by remember { mutableStateOf("Build Muscle") }
        var type by remember { mutableStateOf("Strength") }

        AlertDialog(
            onDismissRequest = { showGeneratorDialog = false },
            title = { Text("Smart Routine Generator") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Available Time", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5, 10, 15, 30, 60).forEach { m ->
                            FilterChip(selected = duration == m, onClick = { duration = m }, label = { Text("${m}m") })
                        }
                    }
                    Text("Setting & Equipment", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Home", "Gym").forEach { env ->
                            FilterChip(selected = environment == env, onClick = { environment = env }, label = { Text(env) })
                        }
                        listOf("Bodyweight", "Dumbbells", "Full Gym").forEach { eq ->
                            FilterChip(selected = equipment == eq, onClick = { equipment = eq }, label = { Text(eq) })
                        }
                    }
                    Text("Type & Level", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Strength", "HIIT", "Cardio", "Yoga", "Mobility").forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) })
                        }
                        listOf("Beginner", "Intermediate", "Advanced").forEach { lv ->
                            FilterChip(selected = level == lv, onClick = { level = lv }, label = { Text(lv) })
                        }
                    }
                    Text("Training Goal", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Build Muscle", "Fat Loss", "Endurance", "Stay Active").forEach { g ->
                            FilterChip(selected = goal == g, onClick = { goal = g }, label = { Text(g) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onGenerateRoutine(duration, equipment, level, goal, environment, type)
                    showGeneratorDialog = false
                }) {
                    Text("Generate AI Routine")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGeneratorDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Quick Manual Workout Log Dialog
    if (showManualLogDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("strength") }
        var durationText by remember { mutableStateOf("35") }
        var caloriesText by remember { mutableStateOf("250") }

        AlertDialog(
            onDismissRequest = { showManualLogDialog = false },
            title = { Text("Log Completed Workout") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Workout Name") }, singleLine = true)
                    OutlinedTextField(value = durationText, onValueChange = { durationText = it }, label = { Text("Duration (min)") }, singleLine = true)
                    OutlinedTextField(value = caloriesText, onValueChange = { caloriesText = it }, label = { Text("Est. Calories Burned") }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("strength", "cardio", "hiit", "yoga", "home").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.uppercase()) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onLogManualWorkout(
                        title.ifBlank { "Custom ${category.uppercase()} Session" },
                        category,
                        durationText.toIntOrNull()?.coerceIn(5, 240) ?: 30,
                        caloriesText.toIntOrNull()?.coerceIn(20, 2000) ?: 220,
                        "intermediate",
                        4
                    )
                    showManualLogDialog = false
                }) { Text("Save Workout") }
            },
            dismissButton = {
                TextButton(onClick = { showManualLogDialog = false }) { Text("Cancel") }
            }
        )
    }
    activeVideoProgram?.let { (prog, exIdx) ->
        WorkoutHowToVideoDialog(
            program = prog,
            initialExerciseIndex = exIdx,
            onDismiss = { activeVideoProgram = null }
        )
    }
}

@Composable
private fun LiveWorkoutPlayerCard(
    state: ActiveWorkoutTimerState,
    onTogglePlayPause: () -> Unit,
    onAdjustTimer: (Int) -> Unit,
    onNext: () -> Unit,
    onComplete: () -> Unit,
    onDismiss: () -> Unit,
    onWatchFormVideo: () -> Unit
) {
    val program = state.program ?: return
    val ex = program.exercises.getOrNull(state.exerciseIndex)
    val totalEx = program.exercises.size.coerceAtLeast(1)
    val phaseTotal = if (state.isResting) (ex?.restSec ?: 30) else (ex?.durationSec ?: 45)
    val ringProgress = state.secondsRemaining.toFloat() / phaseTotal.coerceAtLeast(1).toFloat()

    GlassCard(accentBorder = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (state.isResting) "REST TIMER" else "ACTIVE SET ${state.currentSet}/${ex?.sets ?: 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.isResting) AmberEnergy else MaterialTheme.colorScheme.primary
                )
                Text(program.title, style = MaterialTheme.typography.titleMedium)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = "Close workout player")
            }
        }

        LinearProgressIndicator(
            progress = { (state.exerciseIndex + 1).toFloat() / totalEx.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )

        if (state.finished) {
            Text("Session Complete! Logged to your FitSphere history.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        } else if (ex != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProgressRingCanvas(
                    progress = ringProgress,
                    ringColor = if (state.isResting) AmberEnergy else MaterialTheme.colorScheme.primary,
                    size = 94.dp,
                    centerLabel = "${state.secondsRemaining}s",
                    centerSubLabel = if (state.isResting) "Rest" else "Work"
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(ex.name, style = MaterialTheme.typography.titleMedium)
                    Text("${ex.reps} • ${ex.targetMuscles}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(ex.instructions, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = { onAdjustTimer(-15) }) { Text("-15s") }
                OutlinedButton(onClick = { onAdjustTimer(15) }) { Text("+15s") }
                Button(onClick = onTogglePlayPause, modifier = Modifier.weight(1f)) {
                    Icon(if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(if (state.isRunning) "Pause" else "Resume")
                }
                IconButton(onClick = onWatchFormVideo) {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = "Watch how-to form video")
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next exercise or rest")
                }
            }
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = onComplete,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Finish & Log Workout (+100 XP)")
            }
        }
    }
}
