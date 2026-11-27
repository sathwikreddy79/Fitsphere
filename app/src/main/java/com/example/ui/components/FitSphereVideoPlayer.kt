package com.example.ui.components

import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ChatMessage
import com.example.data.model.ExerciseItem
import com.example.data.model.ProteinRecipe
import com.example.data.model.WorkoutProgram
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CyberCyan
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutHowToVideoDialog(
    program: WorkoutProgram,
    initialExerciseIndex: Int = 0,
    isFavorite: Boolean = false,
    isOfflineSaved: Boolean = false,
    customVideoUri: String? = null,
    onToggleFavorite: () -> Unit = {},
    onToggleOffline: () -> Unit = {},
    onSaveCustomVideoUri: (String?) -> Unit = {},
    assistantMessages: List<ChatMessage> = emptyList(),
    assistantBusy: Boolean = false,
    onAskAssistant: (question: String, currentStep: String, language: String) -> Unit = { _, _, _ -> },
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val exercises = remember(program) {
        program.exercises.ifEmpty {
            listOf(
                ExerciseItem(
                    name = program.title,
                    durationSec = 45,
                    sets = 3,
                    reps = "10-12 reps",
                    restSec = 45,
                    difficulty = program.difficulty,
                    targetMuscles = "Full Body",
                    equipment = program.equipment,
                    instructions = program.description
                )
            )
        }
    }

    var chapterIndex by remember { mutableIntStateOf(initialExerciseIndex.coerceIn(0, exercises.lastIndex)) }
    val activeExercise = exercises[chapterIndex]
    val breakdownSteps = remember(activeExercise.name, activeExercise.instructions, activeExercise.formMistakes, program.category) {
        buildWorkout6PartBreakdown(activeExercise, program.category)
    }

    var stepIndex by remember(chapterIndex) { mutableIntStateOf(0) }
    val safeStepIdx = stepIndex.coerceIn(0, breakdownSteps.lastIndex)
    var replayToken by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var voiceEnabled by remember { mutableStateOf(true) }
    var subtitlesEnabled by remember { mutableStateOf(true) }
    var isFullScreen by remember { mutableStateOf(false) }
    var beginnerMode by remember { mutableStateOf(true) }
    var cameraAngle by remember { mutableStateOf(CameraAngle.FRONT_VIEW) }
    var selectedLanguage by remember { mutableStateOf(DemoLanguage.ENGLISH) }

    val defaultUrl = customVideoUri ?: activeExercise.videoUrl ?: program.videoUrl.orEmpty()
    var streamUrlInput by remember(chapterIndex, customVideoUri) { mutableStateOf(defaultUrl) }
    var useRecordedPlayer by remember(customVideoUri) { mutableStateOf(defaultUrl.isNotBlank()) }
    var showUrlBox by remember { mutableStateOf(false) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Non-persistable URI still works for the active session
            }
            val uriStr = uri.toString()
            streamUrlInput = uriStr
            useRecordedPlayer = true
            onSaveCustomVideoUri(uriStr)
        }
    }

    var ttsReady by remember { mutableStateOf(false) }
    var speechDoneSignal by remember { mutableIntStateOf(0) }

    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = selectedLanguage.locale
                ttsReady = true
            }
        }
        instance.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                speechDoneSignal++
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                speechDoneSignal++
            }
        })
        instance
    }

    LaunchedEffect(selectedLanguage, ttsReady) {
        if (ttsReady) {
            tts.language = selectedLanguage.locale
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun advanceToNextStepOrExercise() {
        if (safeStepIdx < breakdownSteps.lastIndex) {
            stepIndex = safeStepIdx + 1
        } else {
            stepIndex = 0
            chapterIndex = if (chapterIndex < exercises.lastIndex) chapterIndex + 1 else 0
        }
    }

    LaunchedEffect(chapterIndex, safeStepIdx, replayToken, isPlaying, voiceEnabled, ttsReady, useRecordedPlayer, speed, selectedLanguage) {
        if (!useRecordedPlayer && isPlaying) {
            val stepObj = breakdownSteps[safeStepIdx]
            val speechText = "${stepObj.phaseLabel}. ${stepObj.instruction}"
            if (voiceEnabled && ttsReady) {
                val startToken = speechDoneSignal
                tts.setSpeechRate(speed.coerceIn(0.5f, 1.5f))
                tts.speak(
                    speechText,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "w_step_${chapterIndex}_${safeStepIdx}_$replayToken"
                )
                val maxWaitMs = ((speechText.split(" ").size * 430L) / speed).toLong().coerceIn(3200L, 11000L)
                var waited = 0L
                while (isPlaying && voiceEnabled && speechDoneSignal == startToken && waited < maxWaitMs) {
                    delay(120L)
                    waited += 120L
                }
                if (isPlaying) {
                    delay((700L / speed).toLong().coerceIn(350L, 1100L))
                    if (isPlaying) advanceToNextStepOrExercise()
                }
            } else {
                tts.stop()
                val readDelayMs = ((speechText.split(" ").size * 380L) / speed).toLong().coerceIn(2800L, 8000L)
                delay(readDelayMs)
                if (isPlaying) advanceToNextStepOrExercise()
            }
        } else {
            tts.stop()
        }
    }

    val trainerDrawable = remember(activeExercise.name, program.category, safeStepIdx) {
        resolveWorkoutHumanFrame(activeExercise.name, program.category, safeStepIdx)
    }
    val currentStructuredStep = breakdownSteps[safeStepIdx]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .then(
                    if (isFullScreen) Modifier.fillMaxSize()
                    else Modifier.fillMaxWidth(0.95f)
                )
                .clip(RoundedCornerShape(if (isFullScreen) 0.dp else 24.dp))
                .testTag("workout_video_dialog"),
            shape = RoundedCornerShape(if (isFullScreen) 0.dp else 24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(if (isFullScreen) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "LEARN & WATCH • 6-STEP FORM GUIDE",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            activeExercise.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${activeExercise.targetMuscles} • ${activeExercise.sets} sets × ${activeExercise.reps} • ${activeExercise.equipment}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close workout video")
                    }
                }

                InteractiveDemoViewport(
                    drawableRes = trainerDrawable,
                    contentDescription = "Coach posture guide for ${activeExercise.name}",
                    stepNumber = safeStepIdx + 1,
                    totalSteps = breakdownSteps.size,
                    phaseLabel = currentStructuredStep.phaseLabel,
                    stepText = currentStructuredStep.instruction,
                    cameraAngle = cameraAngle,
                    isPlaying = isPlaying,
                    voiceEnabled = voiceEnabled,
                    subtitlesEnabled = subtitlesEnabled,
                    isFullScreen = isFullScreen,
                    speed = speed,
                    accentColor = CyberCyan,
                    useRecordedPlayer = useRecordedPlayer,
                    recordedVideoUri = streamUrlInput,
                    previewBadgeText = "GUIDED COACH (PREVIEW)",
                    onToggleVoice = { voiceEnabled = !voiceEnabled },
                    onToggleSubtitles = { subtitlesEnabled = !subtitlesEnabled },
                    onToggleFullScreen = { isFullScreen = !isFullScreen },
                    modifier = if (isFullScreen) {
                        Modifier.fillMaxWidth().fillMaxHeight(0.55f).aspectRatio(16f / 9f)
                    } else {
                        Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    }
                )

                if (showUrlBox) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = streamUrlInput,
                            onValueChange = { streamUrlInput = it },
                            label = { Text("MP4 / HLS Stream URL") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            val trimmed = streamUrlInput.trim()
                            onSaveCustomVideoUri(trimmed.ifBlank { null })
                            useRecordedPlayer = trimmed.isNotBlank()
                        }) {
                            Text(if (useRecordedPlayer) "Guide" else "Play")
                        }
                    }
                }

                VideoTransportAndOptionsPanel(
                    stepIndex = safeStepIdx,
                    totalSteps = breakdownSteps.size,
                    isPlaying = isPlaying,
                    speed = speed,
                    cameraAngle = cameraAngle,
                    language = selectedLanguage,
                    beginnerMode = beginnerMode,
                    isFavorite = isFavorite,
                    isOfflineSaved = isOfflineSaved,
                    useRecordedPlayer = useRecordedPlayer,
                    hasCustomVideo = streamUrlInput.isNotBlank(),
                    accentColor = CyberCyan,
                    onSeekStep = { stepIndex = it },
                    onPrevStep = {
                        if (safeStepIdx > 0) stepIndex = safeStepIdx - 1
                        else chapterIndex = if (chapterIndex > 0) chapterIndex - 1 else exercises.lastIndex
                    },
                    onReplayStep = {
                        isPlaying = true
                        replayToken++
                    },
                    onTogglePlayPause = { isPlaying = !isPlaying },
                    onNextStep = { advanceToNextStepOrExercise() },
                    onSelectSpeed = { speed = it },
                    onSelectAngle = { cameraAngle = it },
                    onSelectLanguage = { selectedLanguage = it },
                    onToggleBeginnerMode = { beginnerMode = !beginnerMode },
                    onToggleFavorite = onToggleFavorite,
                    onToggleOffline = onToggleOffline,
                    onPickDeviceVideo = {
                        videoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    },
                    onToggleStreamUrlBox = { showUrlBox = !showUrlBox },
                    onSwitchBackToGuided = { useRecordedPlayer = false }
                )

                if (beginnerMode) {
                    BeginnerModeBannerCard(
                        title = activeExercise.name,
                        highlightCue = currentStructuredStep.highlightCue,
                        mistakes = activeExercise.formMistakes.ifEmpty {
                            listOf("Keep controlled tempo rather than swinging momentum.")
                        },
                        isCompletedStep = safeStepIdx == breakdownSteps.lastIndex,
                        completionSummary = "Form complete! Ready for ${activeExercise.sets} sets × ${activeExercise.reps} with ${activeExercise.restSec}s rest.",
                        accentColor = CyberCyan
                    )
                }

                // 6-Part Step List (Starting position, Posture, Movement, Breathing, Mistakes, Finish)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Complete Exercise Breakdown (${breakdownSteps.size} Chapters)",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberCyan
                        )
                        breakdownSteps.forEachIndexed { idx, stepObj ->
                            val isCurrent = idx == safeStepIdx
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrent) CyberCyan.copy(alpha = 0.16f) else Color.Transparent,
                                border = if (isCurrent) BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { stepIndex = idx }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                    Text(
                                        text = stepObj.phaseLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCurrent) CyberCyan else MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stepObj.instruction,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isCurrent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (exercises.size > 1) {
                    Text("Program Chapters (${program.title})", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        exercises.forEachIndexed { idx, ex ->
                            FilterChip(
                                selected = idx == chapterIndex,
                                onClick = {
                                    chapterIndex = idx
                                    stepIndex = 0
                                },
                                label = { Text("${idx + 1}. ${ex.name}", maxLines = 1) }
                            )
                        }
                    }
                }

                AiVideoAssistantPanel(
                    demoTitle = activeExercise.name,
                    presetQuestions = listOf(
                        "Am I doing this exercise correctly?",
                        "How should I position my hands?",
                        "Common mistakes to avoid?",
                        "Explain this step simply"
                    ),
                    messages = assistantMessages,
                    busy = assistantBusy,
                    selectedLanguage = selectedLanguage,
                    accentColor = CyberCyan,
                    onAskQuestion = { q ->
                        onAskAssistant(
                            q,
                            "${currentStructuredStep.phaseLabel}: ${currentStructuredStep.instruction}",
                            selectedLanguage.aiName
                        )
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeCookingVideoDialog(
    recipe: ProteinRecipe,
    isFavorite: Boolean = false,
    isOfflineSaved: Boolean = false,
    customVideoUri: String? = null,
    onToggleFavorite: () -> Unit = {},
    onToggleOffline: () -> Unit = {},
    onSaveCustomVideoUri: (String?) -> Unit = {},
    assistantMessages: List<ChatMessage> = emptyList(),
    assistantBusy: Boolean = false,
    onAskAssistant: (question: String, currentStep: String, language: String) -> Unit = { _, _, _ -> },
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val structuredSteps = remember(recipe) {
        val raw = recipe.steps.ifEmpty {
            listOf(
                "Prepare and portion all measured ingredients cleanly.",
                "Cook evenly over medium heat to a safe internal temperature.",
                "Plate warmly and serve."
            )
        }
        val prepIntro = StructuredStep(
            phaseLabel = "1. Ingredients & Measurements",
            instruction = recipe.ingredients.joinToString(" • "),
            highlightCue = "Equip: ${recipe.equipment}. Measure everything cleanly before heating pan."
        )
        val methodSteps = raw.mapIndexed { idx, line ->
            val phase = when {
                idx == 0 -> "2. Washing & Preparation"
                idx == 1 && raw.size >= 4 -> "3. Cutting, Spices & Mixing"
                idx == raw.lastIndex -> "${idx + 2}. Final Presentation & Macros"
                else -> "${idx + 2}. Cooking Temp & Process"
            }
            val cue = when {
                "74°" in line || "63°" in line || "71°" in line -> "Check safe internal temperature before removing from heat"
                "min" in line.lowercase() -> "Watch cooking time gently so protein stays tender"
                else -> "Keep prep surface clean and utensils separated"
            }
            StructuredStep(phase, line, cue)
        }
        listOf(prepIntro) + methodSteps
    }

    var stepIndex by remember { mutableIntStateOf(0) }
    val safeStepIdx = stepIndex.coerceIn(0, structuredSteps.lastIndex)
    var replayToken by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var voiceEnabled by remember { mutableStateOf(true) }
    var subtitlesEnabled by remember { mutableStateOf(true) }
    var isFullScreen by remember { mutableStateOf(false) }
    var beginnerMode by remember { mutableStateOf(true) }
    var cameraAngle by remember { mutableStateOf(CameraAngle.FRONT_VIEW) }
    var selectedLanguage by remember { mutableStateOf(DemoLanguage.ENGLISH) }

    val defaultUrl = customVideoUri ?: recipe.videoUrl.orEmpty()
    var streamUrlInput by remember(customVideoUri) { mutableStateOf(defaultUrl) }
    var useRecordedPlayer by remember(customVideoUri) { mutableStateOf(defaultUrl.isNotBlank()) }
    var showUrlBox by remember { mutableStateOf(false) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            val uriStr = uri.toString()
            streamUrlInput = uriStr
            useRecordedPlayer = true
            onSaveCustomVideoUri(uriStr)
        }
    }

    var ttsReady by remember { mutableStateOf(false) }
    var speechDoneSignal by remember { mutableIntStateOf(0) }

    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = selectedLanguage.locale
                ttsReady = true
            }
        }
        instance.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                speechDoneSignal++
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                speechDoneSignal++
            }
        })
        instance
    }

    LaunchedEffect(selectedLanguage, ttsReady) {
        if (ttsReady) tts.language = selectedLanguage.locale
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    LaunchedEffect(safeStepIdx, replayToken, isPlaying, voiceEnabled, ttsReady, useRecordedPlayer, speed, selectedLanguage) {
        if (!useRecordedPlayer && isPlaying) {
            val stepObj = structuredSteps[safeStepIdx]
            val speechText = "${stepObj.phaseLabel}. ${stepObj.instruction}"
            if (voiceEnabled && ttsReady) {
                val startToken = speechDoneSignal
                tts.setSpeechRate(speed.coerceIn(0.5f, 1.5f))
                tts.speak(
                    speechText,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "r_step_${safeStepIdx}_$replayToken"
                )
                val maxWaitMs = ((speechText.split(" ").size * 430L) / speed).toLong().coerceIn(3200L, 12000L)
                var waited = 0L
                while (isPlaying && voiceEnabled && speechDoneSignal == startToken && waited < maxWaitMs) {
                    delay(120L)
                    waited += 120L
                }
                if (isPlaying) {
                    delay((700L / speed).toLong().coerceIn(350L, 1100L))
                    if (isPlaying) {
                        stepIndex = if (safeStepIdx < structuredSteps.lastIndex) safeStepIdx + 1 else 0
                    }
                }
            } else {
                tts.stop()
                val readDelayMs = ((speechText.split(" ").size * 380L) / speed).toLong().coerceIn(3000L, 8500L)
                delay(readDelayMs)
                if (isPlaying) {
                    stepIndex = if (safeStepIdx < structuredSteps.lastIndex) safeStepIdx + 1 else 0
                }
            }
        } else {
            tts.stop()
        }
    }

    val currentStep = structuredSteps[safeStepIdx]
    val chefDrawable = remember(safeStepIdx, currentStep.instruction, recipe.category) {
        resolveCookingHumanFrame(safeStepIdx, structuredSteps.size, currentStep.instruction)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .then(
                    if (isFullScreen) Modifier.fillMaxSize()
                    else Modifier.fillMaxWidth(0.95f)
                )
                .clip(RoundedCornerShape(if (isFullScreen) 0.dp else 24.dp))
                .testTag("recipe_video_dialog"),
            shape = RoundedCornerShape(if (isFullScreen) 0.dp else 24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(if (isFullScreen) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "LEARN & WATCH • PROTEIN KITCHEN GUIDE",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberEnergy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            recipe.title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${recipe.proteinG.toInt()}g Protein • ${recipe.calories} kcal • C ${recipe.carbsG.toInt()}g • F ${recipe.fatG.toInt()}g • ${recipe.prepMin + recipe.cookMin} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close cooking video")
                    }
                }

                InteractiveDemoViewport(
                    drawableRes = chefDrawable,
                    contentDescription = "Chef guide step ${safeStepIdx + 1} for ${recipe.title}",
                    stepNumber = safeStepIdx + 1,
                    totalSteps = structuredSteps.size,
                    phaseLabel = currentStep.phaseLabel,
                    stepText = currentStep.instruction,
                    cameraAngle = cameraAngle,
                    isPlaying = isPlaying,
                    voiceEnabled = voiceEnabled,
                    subtitlesEnabled = subtitlesEnabled,
                    isFullScreen = isFullScreen,
                    speed = speed,
                    accentColor = AmberEnergy,
                    useRecordedPlayer = useRecordedPlayer,
                    recordedVideoUri = streamUrlInput,
                    previewBadgeText = "GUIDED CHEF (PREVIEW)",
                    onToggleVoice = { voiceEnabled = !voiceEnabled },
                    onToggleSubtitles = { subtitlesEnabled = !subtitlesEnabled },
                    onToggleFullScreen = { isFullScreen = !isFullScreen },
                    modifier = if (isFullScreen) {
                        Modifier.fillMaxWidth().fillMaxHeight(0.55f).aspectRatio(16f / 9f)
                    } else {
                        Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    }
                )

                if (showUrlBox) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = streamUrlInput,
                            onValueChange = { streamUrlInput = it },
                            label = { Text("MP4 / HLS Cooking Video URL") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            val trimmed = streamUrlInput.trim()
                            onSaveCustomVideoUri(trimmed.ifBlank { null })
                            useRecordedPlayer = trimmed.isNotBlank()
                        }) {
                            Text(if (useRecordedPlayer) "Guide" else "Play")
                        }
                    }
                }

                VideoTransportAndOptionsPanel(
                    stepIndex = safeStepIdx,
                    totalSteps = structuredSteps.size,
                    isPlaying = isPlaying,
                    speed = speed,
                    cameraAngle = cameraAngle,
                    language = selectedLanguage,
                    beginnerMode = beginnerMode,
                    isFavorite = isFavorite,
                    isOfflineSaved = isOfflineSaved,
                    useRecordedPlayer = useRecordedPlayer,
                    hasCustomVideo = streamUrlInput.isNotBlank(),
                    accentColor = AmberEnergy,
                    onSeekStep = { stepIndex = it },
                    onPrevStep = { stepIndex = if (safeStepIdx > 0) safeStepIdx - 1 else structuredSteps.lastIndex },
                    onReplayStep = {
                        isPlaying = true
                        replayToken++
                    },
                    onTogglePlayPause = { isPlaying = !isPlaying },
                    onNextStep = { stepIndex = if (safeStepIdx < structuredSteps.lastIndex) safeStepIdx + 1 else 0 },
                    onSelectSpeed = { speed = it },
                    onSelectAngle = { cameraAngle = it },
                    onSelectLanguage = { selectedLanguage = it },
                    onToggleBeginnerMode = { beginnerMode = !beginnerMode },
                    onToggleFavorite = onToggleFavorite,
                    onToggleOffline = onToggleOffline,
                    onPickDeviceVideo = {
                        videoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    },
                    onToggleStreamUrlBox = { showUrlBox = !showUrlBox },
                    onSwitchBackToGuided = { useRecordedPlayer = false }
                )

                if (beginnerMode) {
                    BeginnerModeBannerCard(
                        title = recipe.title,
                        highlightCue = currentStep.highlightCue,
                        mistakes = listOf(
                            recipe.safetyNote,
                            "Measure oil with a teaspoon to keep macros accurate."
                        ),
                        isCompletedStep = safeStepIdx == structuredSteps.lastIndex,
                        completionSummary = "Dish finished! Est. ${recipe.proteinG.toInt()}g protein, ${recipe.calories} kcal (${recipe.carbsG.toInt()}g C / ${recipe.fatG.toInt()}g F).",
                        accentColor = AmberEnergy
                    )
                }

                // Chapter Navigation List (Ingredients -> Prep -> Cook -> Plate)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Chapter-Based Cooking Walkthrough",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberEnergy
                        )
                        structuredSteps.forEachIndexed { idx, stepObj ->
                            val isCurrent = idx == safeStepIdx
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrent) AmberEnergy.copy(alpha = 0.16f) else Color.Transparent,
                                border = if (isCurrent) BorderStroke(1.dp, AmberEnergy.copy(alpha = 0.5f)) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { stepIndex = idx }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                    Text(
                                        text = stepObj.phaseLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCurrent) AmberEnergy else MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = stepObj.instruction,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isCurrent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    structuredSteps.forEachIndexed { idx, stepObj ->
                        FilterChip(
                            selected = idx == safeStepIdx,
                            onClick = { stepIndex = idx },
                            label = { Text("Ch ${idx + 1}: ${stepObj.phaseLabel.substringAfter(". ").substringBefore(" ")}") }
                        )
                    }
                }

                AiVideoAssistantPanel(
                    demoTitle = recipe.title,
                    presetQuestions = listOf(
                        "How long should I cook this?",
                        "When should I add the spices?",
                        "How do I make this with less oil?",
                        "Can I swap any ingredient?"
                    ),
                    messages = assistantMessages,
                    busy = assistantBusy,
                    selectedLanguage = selectedLanguage,
                    accentColor = AmberEnergy,
                    onAskQuestion = { q ->
                        onAskAssistant(
                            q,
                            "${currentStep.phaseLabel}: ${currentStep.instruction}",
                            selectedLanguage.aiName
                        )
                    }
                )
            }
        }
    }
}
