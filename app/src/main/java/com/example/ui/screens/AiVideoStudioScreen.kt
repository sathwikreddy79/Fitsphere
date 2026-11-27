package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AiGeneratedVideoRecord
import com.example.data.model.AiVideoCatalogPresets
import com.example.data.model.AiVideoCustomization
import com.example.data.model.AiVideoGenerationStage
import com.example.data.model.AiVideoGenerationState
import com.example.data.model.AiVideoSubjectType
import com.example.ui.components.AiGeneratedVideoPlayerDialog
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassCard
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiVideoStudioScreen(
    genState: AiVideoGenerationState,
    savedVideos: List<AiGeneratedVideoRecord>,
    onPreviewActionPlan: (AiVideoSubjectType, String, String, AiVideoCustomization) -> Unit,
    onGenerateRealVideo: (AiVideoSubjectType, String, String, String, AiVideoCustomization) -> Unit,
    onCancelGeneration: () -> Unit,
    onDeleteVideo: (String) -> Unit
) {
    var subjectType by remember { mutableStateOf(AiVideoSubjectType.WORKOUT) }
    val presets = remember(subjectType) {
        if (subjectType == AiVideoSubjectType.WORKOUT) {
            AiVideoCatalogPresets.workoutPresets
        } else {
            AiVideoCatalogPresets.cookingPresets
        }
    }
    var selectedPreset by remember(subjectType) { mutableStateOf(presets.first()) }
    var customSubjectInput by remember { mutableStateOf("") }
    var customDetailsInput by remember { mutableStateOf("") }

    var customization by remember(subjectType) {
        mutableStateOf(
            if (subjectType == AiVideoSubjectType.WORKOUT) {
                AiVideoCustomization(
                    outfit = "Black Performance Tank & Shorts",
                    environment = "Modern Dark Gym",
                    cameraAngle = "Side View"
                )
            } else {
                AiVideoCustomization(
                    outfit = "Dark T-Shirt & Canvas Chef Apron",
                    environment = "Warm Culinary Kitchen",
                    cameraAngle = "Close-Up"
                )
            }
        )
    }
    var showAppearanceEditor by remember { mutableStateOf(true) }
    var playingRecord by remember { mutableStateOf<AiGeneratedVideoRecord?>(null) }

    val effectiveTitle = customSubjectInput.trim().ifBlank { selectedPreset.title }
    val effectiveCategory = if (customSubjectInput.isNotBlank()) "Custom ${subjectType.label}" else selectedPreset.category
    val accentColor = if (subjectType == AiVideoSubjectType.WORKOUT) CyberCyan else AmberEnergy

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Header
        item {
            GlassCard(accentBorder = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.18f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.MovieCreation, contentDescription = null, tint = accentColor)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI Human Performance Video Studio", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Generates real photorealistic human MP4 videos via Google Veo showing full reps & step-by-step physical cooking.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                // Mode Toggle: Workout vs Cooking
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = subjectType == AiVideoSubjectType.WORKOUT,
                        onClick = { subjectType = AiVideoSubjectType.WORKOUT },
                        leadingIcon = { Icon(Icons.Rounded.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Workout Trainer (11)") },
                        modifier = Modifier.weight(1f).testTag("studio_mode_workout")
                    )
                    FilterChip(
                        selected = subjectType == AiVideoSubjectType.COOKING,
                        onClick = { subjectType = AiVideoSubjectType.COOKING },
                        leadingIcon = { Icon(Icons.Rounded.SoupKitchen, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Protein Chef (9)") },
                        modifier = Modifier.weight(1f).testTag("studio_mode_cooking")
                    )
                }
            }
        }

        // Step 1: Choose Exercise or Cooking Action
        item {
            GlassCard {
                Text(
                    if (subjectType == AiVideoSubjectType.WORKOUT) "1. Select Exercise Movement" else "1. Select Culinary & Shake Action",
                    style = MaterialTheme.typography.titleMedium,
                    color = accentColor
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets, key = { it.id }) { preset ->
                        FilterChip(
                            selected = customSubjectInput.isBlank() && selectedPreset.id == preset.id,
                            onClick = {
                                customSubjectInput = ""
                                selectedPreset = preset
                            },
                            label = { Text(preset.title) },
                            modifier = Modifier.testTag("preset_${preset.id}")
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "Physical Action Focus (${selectedPreset.category}):",
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor
                        )
                        Text(
                            selectedPreset.actionFocus,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = customSubjectInput,
                    onValueChange = { customSubjectInput = it },
                    label = {
                        Text(
                            if (subjectType == AiVideoSubjectType.WORKOUT) "Or enter custom exercise (optional)"
                            else "Or enter custom recipe / shake (optional)"
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("studio_custom_subject")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = customDetailsInput,
                    onValueChange = { customDetailsInput = it },
                    label = { Text("Extra coaching or cooking instructions (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("studio_custom_details")
                )
            }
        }

        // Step 2: Human Appearance & Studio Customization
        item {
            GlassCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showAppearanceEditor = !showAppearanceEditor }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("2. Human Appearance & Camera", style = MaterialTheme.typography.titleMedium)
                            Text(
                                customization.summaryLabel(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        if (showAppearanceEditor) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = "Toggle customization options"
                    )
                }

                if (showAppearanceEditor) {
                    Spacer(Modifier.height(10.dp))
                    CustomizationChipGroup(
                        label = "Gender",
                        options = AiVideoCatalogPresets.genders,
                        selected = customization.gender,
                        onSelect = { customization = customization.copy(gender = it) }
                    )
                    CustomizationChipGroup(
                        label = "Realistic Appearance",
                        options = AiVideoCatalogPresets.appearances,
                        selected = customization.appearance,
                        onSelect = { customization = customization.copy(appearance = it) }
                    )
                    CustomizationChipGroup(
                        label = "Body Type",
                        options = AiVideoCatalogPresets.bodyTypes,
                        selected = customization.bodyType,
                        onSelect = { customization = customization.copy(bodyType = it) }
                    )
                    CustomizationChipGroup(
                        label = "Fitness Level",
                        options = AiVideoCatalogPresets.fitnessLevels,
                        selected = customization.fitnessLevel,
                        onSelect = { customization = customization.copy(fitnessLevel = it) }
                    )
                    CustomizationChipGroup(
                        label = "Outfit",
                        options = AiVideoCatalogPresets.outfits,
                        selected = customization.outfit,
                        onSelect = { customization = customization.copy(outfit = it) }
                    )
                    CustomizationChipGroup(
                        label = "Environment",
                        options = AiVideoCatalogPresets.environments,
                        selected = customization.environment,
                        onSelect = { customization = customization.copy(environment = it) }
                    )
                    CustomizationChipGroup(
                        label = "Camera Angle",
                        options = AiVideoCatalogPresets.cameraAngles,
                        selected = customization.cameraAngle,
                        onSelect = { customization = customization.copy(cameraAngle = it) }
                    )
                    CustomizationChipGroup(
                        label = "Language & Subtitles",
                        options = AiVideoCatalogPresets.languages,
                        selected = customization.language,
                        onSelect = { customization = customization.copy(language = it) }
                    )
                    Column(modifier = Modifier.padding(top = 6.dp)) {
                        Text("Clip Duration", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AiVideoCatalogPresets.durations.forEach { sec ->
                                FilterChip(
                                    selected = customization.durationSeconds == sec,
                                    onClick = { customization = customization.copy(durationSeconds = sec) },
                                    label = { Text("${sec}s Real Video") }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Step 3: Workflow Actions, Progress Stepper, Action Prompt & Safety Review
        item {
            GlassCard(accentBorder = genState.isBusy || genState.stage == AiVideoGenerationStage.COMPLETED) {
                Text("3. Generate & Play Real AI Video", style = MaterialTheme.typography.titleMedium, color = EmeraldPulse)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Workflow: Action Prompt + Safety Review -> Veo Render -> Download Real MP4 -> ExoPlayer Playback.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        enabled = !genState.isBusy,
                        onClick = {
                            onPreviewActionPlan(subjectType, effectiveTitle, customDetailsInput, customization)
                        },
                        modifier = Modifier.weight(0.95f).testTag("studio_preview_prompt_btn")
                    ) {
                        Text("Preview Prompt")
                    }
                    if (genState.isBusy) {
                        Button(
                            onClick = onCancelGeneration,
                            colors = ButtonDefaults.buttonColors(containerColor = CoralAlert, contentColor = Color.White),
                            modifier = Modifier.weight(1.25f).testTag("studio_cancel_gen_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cancel")
                        }
                    } else {
                        Button(
                            onClick = {
                                onGenerateRealVideo(
                                    subjectType,
                                    effectiveTitle,
                                    effectiveCategory,
                                    customDetailsInput,
                                    customization
                                )
                            },
                            modifier = Modifier.weight(1.25f).testTag("studio_generate_video_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Generate AI Video")
                        }
                    }
                }

                if (genState.isBusy || genState.statusMessage.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    if (genState.isBusy) {
                        LinearProgressIndicator(
                            progress = { genState.progressFraction.coerceIn(0.05f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(
                        text = genState.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (genState.stage == AiVideoGenerationStage.COMPLETED) EmeraldPulse else MaterialTheme.colorScheme.onSurface
                    )
                }

                genState.errorMessage?.let { err ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CoralAlert.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = CoralAlert, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                genState.promptPlan?.let { plan ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldPulse.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.38f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Technique & Safety Review",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldPulse,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(plan.techniqueSafetyReview, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(4.dp))
                            Text("Detailed Veo Motion Prompt:", style = MaterialTheme.typography.labelSmall, color = accentColor, fontWeight = FontWeight.Bold)
                            Text(plan.actionPrompt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                genState.activeRecord?.let { rec ->
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { playingRecord = rec },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPulse, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth().testTag("studio_play_latest_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Play Generated MP4: ${rec.title}")
                    }
                }
            }
        }

        // Step 4: Saved Generated AI Videos Gallery
        item {
            Text(
                text = "My Generated AI Human Videos (${savedVideos.size})",
                style = MaterialTheme.typography.titleMedium,
                color = accentColor
            )
        }

        if (savedVideos.isEmpty()) {
            item {
                GlassCard {
                    Text("No AI-generated MP4 videos yet", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Pick any workout exercise or cooking recipe above and tap Generate AI Video to render and store a real MP4 clip locally.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(savedVideos, key = { it.id }) { rec ->
                val isCooking = rec.subjectType == AiVideoSubjectType.COOKING.name
                val pillColor = if (isCooking) AmberEnergy else CyberCyan
                val existsOnDisk = remember(rec.localMp4Path) {
                    val f = File(rec.localMp4Path)
                    f.exists() && f.length() > 0L
                }
                GlassCard(onClick = { playingRecord = rec }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = pillColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, pillColor.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        "AI-GENERATED • ${rec.durationSeconds}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = pillColor,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = EmeraldPulse.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        "Safety Reviewed",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPulse,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(rec.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                rec.customizationSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                if (existsOnDisk) "Ready offline MP4 (${File(rec.localMp4Path).length() / 1024} KB)" else "MP4 file missing on device",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (existsOnDisk) EmeraldPulse else CoralAlert
                            )
                        }
                        IconButton(onClick = { onDeleteVideo(rec.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete generated video", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { playingRecord = rec },
                        modifier = Modifier.fillMaxWidth().testTag("play_saved_ai_video_${rec.id}")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play AI Performance Video")
                    }
                }
            }
        }
    }

    playingRecord?.let { rec ->
        AiGeneratedVideoPlayerDialog(
            record = rec,
            onDismiss = { playingRecord = null }
        )
    }
}

@Composable
private fun CustomizationChipGroup(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { item ->
                FilterChip(
                    selected = selected == item,
                    onClick = { onSelect(item) },
                    label = { Text(item) }
                )
            }
        }
    }
}
