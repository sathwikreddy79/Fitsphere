package com.example.ui.components

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.SubtitlesOff
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.ExerciseItem
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPulse
import java.util.Locale

enum class CameraAngle(val label: String, val coachTip: String) {
    FRONT_VIEW("Front View", "Check knee alignment, shoulder symmetry, and hand spacing"),
    SIDE_VIEW("Side View", "Check spinal neutrality, hip hinge depth, and elbow tuck"),
    CLOSE_UP("Close-Up", "Inspect grip details, utensil heat control, or joint angle")
}

enum class DemoLanguage(val label: String, val aiName: String, val locale: Locale) {
    ENGLISH("English", "English", Locale.US),
    HINDI("हिन्दी", "Hindi (हिन्दी)", Locale.forLanguageTag("hi-IN")),
    TELUGU("తెలుగు", "Telugu (తెలుగు)", Locale.forLanguageTag("te-IN"))
}

val VideoSpeedOptions = listOf(0.5f, 0.75f, 1.0f, 1.5f)

data class StructuredStep(
    val phaseLabel: String,
    val instruction: String,
    val highlightCue: String
)

@Composable
fun InteractiveDemoViewport(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    stepNumber: Int,
    totalSteps: Int,
    phaseLabel: String,
    stepText: String,
    cameraAngle: CameraAngle,
    isPlaying: Boolean,
    voiceEnabled: Boolean,
    subtitlesEnabled: Boolean,
    isFullScreen: Boolean,
    speed: Float,
    accentColor: Color,
    useRecordedPlayer: Boolean,
    recordedVideoUri: String?,
    previewBadgeText: String,
    onToggleVoice: () -> Unit,
    onToggleSubtitles: () -> Unit,
    onToggleFullScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF06070B))
    ) {
        if (useRecordedPlayer && !recordedVideoUri.isNullOrBlank()) {
            Media3VideoSurface(
                videoUrl = recordedVideoUri,
                playbackSpeed = speed,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.74f),
                border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "REAL VIDEO PLAYBACK • ${speed}x",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldPulse,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        } else {
            GuidedHumanPreviewCanvas(
                drawableRes = drawableRes,
                contentDescription = contentDescription,
                stepNumber = stepNumber,
                totalSteps = totalSteps,
                phaseLabel = phaseLabel,
                stepText = stepText,
                cameraAngle = cameraAngle,
                isPlaying = isPlaying,
                voiceActive = isPlaying && voiceEnabled,
                subtitlesEnabled = subtitlesEnabled,
                speed = speed,
                accentColor = accentColor,
                previewBadgeText = previewBadgeText,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top-right quick overlay actions (Voice, Subtitles, Fullscreen)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OverlayIconAction(
                icon = if (voiceEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                contentDescription = "Toggle narration voice",
                tint = if (voiceEnabled) accentColor else Color.White,
                onClick = onToggleVoice
            )
            OverlayIconAction(
                icon = if (subtitlesEnabled) Icons.Rounded.Subtitles else Icons.Rounded.SubtitlesOff,
                contentDescription = "Toggle subtitles",
                tint = if (subtitlesEnabled) accentColor else Color.White,
                onClick = onToggleSubtitles
            )
            OverlayIconAction(
                icon = if (isFullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                contentDescription = if (isFullScreen) "Exit full-screen" else "Full-screen mode",
                tint = Color.White,
                onClick = onToggleFullScreen
            )
        }
    }
}

@Composable
private fun OverlayIconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.68f)
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(38.dp)) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun GuidedHumanPreviewCanvas(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    stepNumber: Int,
    totalSteps: Int,
    phaseLabel: String,
    stepText: String,
    cameraAngle: CameraAngle,
    isPlaying: Boolean,
    voiceActive: Boolean,
    subtitlesEnabled: Boolean,
    speed: Float,
    accentColor: Color,
    previewBadgeText: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "human_preview_motion")
    val cameraPan by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (5000 / speed).toInt().coerceIn(2000, 7500), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "camera_pan"
    )
    val voiceWave by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voice_wave"
    )

    val angleBaseScale = when (cameraAngle) {
        CameraAngle.FRONT_VIEW -> 1.02f
        CameraAngle.SIDE_VIEW -> 1.09f
        CameraAngle.CLOSE_UP -> 1.24f
    }
    val angleShiftX = when (cameraAngle) {
        CameraAngle.FRONT_VIEW -> 0f
        CameraAngle.SIDE_VIEW -> 24f
        CameraAngle.CLOSE_UP -> -16f
    }
    val scale = if (isPlaying) angleBaseScale + 0.04f * cameraPan else angleBaseScale
    val translateX = if (isPlaying) angleShiftX + (cameraPan - 0.5f) * 14f else angleShiftX

    Box(modifier = modifier) {
        Crossfade(targetState = drawableRes, animationSpec = tween(420), label = "human_scene") { resId ->
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = translateX
                    }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.42f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        // Honest preview badge + live step + angle label
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(
                    Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    tint = if (voiceActive) accentColor else Color.White.copy(alpha = 0.72f),
                    modifier = Modifier
                        .size(14.dp)
                        .graphicsLayer { alpha = if (voiceActive) voiceWave else 0.72f }
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "$previewBadgeText • ${cameraAngle.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (subtitlesEnabled) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.80f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = "$phaseLabel • Step $stepNumber/$totalSteps",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stepText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun Media3VideoSurface(
    videoUrl: String,
    playbackSpeed: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var streamError by remember(videoUrl) { mutableStateOf<String?>(null) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build()
    }

    LaunchedEffect(videoUrl) {
        streamError = null
        exoPlayer.setMediaItem(MediaItem.fromUri(videoUrl))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    LaunchedEffect(playbackSpeed) {
        exoPlayer.setPlaybackSpeed(playbackSpeed)
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                streamError = error.localizedMessage ?: "Unable to play selected video."
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = true
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    player = exoPlayer
                }
            },
            update = { view ->
                if (view.player != exoPlayer) view.player = exoPlayer
            },
            modifier = Modifier.fillMaxSize()
        )
        streamError?.let { msg ->
            Surface(
                color = Color.Black.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.Center).padding(16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Video playback error: $msg",
                    color = CoralAlert,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoTransportAndOptionsPanel(
    stepIndex: Int,
    totalSteps: Int,
    isPlaying: Boolean,
    speed: Float,
    cameraAngle: CameraAngle,
    language: DemoLanguage,
    beginnerMode: Boolean,
    isFavorite: Boolean,
    isOfflineSaved: Boolean,
    useRecordedPlayer: Boolean,
    hasCustomVideo: Boolean,
    accentColor: Color,
    onSeekStep: (Int) -> Unit,
    onPrevStep: () -> Unit,
    onReplayStep: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextStep: () -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectAngle: (CameraAngle) -> Unit,
    onSelectLanguage: (DemoLanguage) -> Unit,
    onToggleBeginnerMode: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleOffline: () -> Unit,
    onPickDeviceVideo: () -> Unit,
    onToggleStreamUrlBox: () -> Unit,
    onSwitchBackToGuided: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!useRecordedPlayer) {
            if (totalSteps > 1) {
                Slider(
                    value = stepIndex.toFloat(),
                    onValueChange = { onSeekStep(it.toInt().coerceIn(0, totalSteps - 1)) },
                    valueRange = 0f..(totalSteps - 1).toFloat(),
                    steps = (totalSteps - 2).coerceAtLeast(0),
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Primary transport row + speeds
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPrevStep) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous step")
                    }
                    IconButton(onClick = onReplayStep) {
                        Icon(Icons.Rounded.Replay, contentDescription = "Replay current step")
                    }
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier.testTag("video_play_pause_btn")
                        ) {
                            Icon(
                                if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    IconButton(onClick = onNextStep) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next step")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    VideoSpeedOptions.forEach { spd ->
                        FilterChip(
                            selected = speed == spd,
                            onClick = { onSelectSpeed(spd) },
                            label = { Text("${spd}x", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onSwitchBackToGuided) {
                    Text("Switch back to Guided Step Coach")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    VideoSpeedOptions.forEach { spd ->
                        FilterChip(
                            selected = speed == spd,
                            onClick = { onSelectSpeed(spd) },
                            label = { Text("${spd}x", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        // Camera Angle & Utility Action Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CameraAngle.entries.forEach { angle ->
                FilterChip(
                    selected = cameraAngle == angle,
                    onClick = { onSelectAngle(angle) },
                    leadingIcon = {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    label = { Text(angle.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
            FilterChip(
                selected = beginnerMode,
                onClick = onToggleBeginnerMode,
                label = { Text("Beginner Mode", style = MaterialTheme.typography.labelSmall) }
            )
            FilterChip(
                selected = isFavorite,
                onClick = onToggleFavorite,
                leadingIcon = {
                    Icon(
                        if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isFavorite) CoralAlert else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                },
                label = { Text(if (isFavorite) "Saved" else "Favorite", style = MaterialTheme.typography.labelSmall) }
            )
            FilterChip(
                selected = isOfflineSaved,
                onClick = onToggleOffline,
                leadingIcon = {
                    Icon(
                        if (isOfflineSaved) Icons.Rounded.DownloadDone else Icons.Rounded.DownloadForOffline,
                        contentDescription = null,
                        tint = if (isOfflineSaved) EmeraldPulse else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                },
                label = {
                    Text(
                        if (isOfflineSaved) "Offline Ready" else "Save Offline",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            )
            FilterChip(
                selected = hasCustomVideo && useRecordedPlayer,
                onClick = onPickDeviceVideo,
                leadingIcon = {
                    Icon(Icons.Rounded.VideoFile, contentDescription = null, modifier = Modifier.size(15.dp))
                },
                label = { Text("Pick MP4", style = MaterialTheme.typography.labelSmall) }
            )
            FilterChip(
                selected = false,
                onClick = onToggleStreamUrlBox,
                leadingIcon = {
                    Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(15.dp))
                },
                label = { Text("Stream URL", style = MaterialTheme.typography.labelSmall) }
            )
        }

        // Language / Subtitle Narration Chips (English, Hindi, Telugu)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "Voice & AI:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            DemoLanguage.entries.forEach { lang ->
                FilterChip(
                    selected = language == lang,
                    onClick = { onSelectLanguage(lang) },
                    label = { Text(lang.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        // Honest preview disclosure
        if (!useRecordedPlayer) {
            Text(
                text = "Guided Step Coach (Preview): Interactive visuals & step voice (${cameraAngle.coachTip}). Use Pick MP4 or Stream URL for recorded video files.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BeginnerModeBannerCard(
    title: String,
    highlightCue: String,
    mistakes: List<String>,
    isCompletedStep: Boolean,
    completionSummary: String,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "BEGINNER LEARNING GUIDE • $title",
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Key Highlight: $highlightCue",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            if (mistakes.isNotEmpty()) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        Icons.Rounded.WarningAmber,
                        contentDescription = "Common mistakes",
                        tint = AmberEnergy,
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text(
                            "Common Mistakes to Avoid:",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberEnergy,
                            fontWeight = FontWeight.Bold
                        )
                        mistakes.forEach { m ->
                            Text(
                                "• $m",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (isCompletedStep) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldPulse.copy(alpha = 0.15f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Completed",
                            tint = EmeraldPulse,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = completionSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldPulse,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiVideoAssistantPanel(
    demoTitle: String,
    presetQuestions: List<String>,
    messages: List<ChatMessage>,
    busy: Boolean,
    selectedLanguage: DemoLanguage,
    accentColor: Color,
    onAskQuestion: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "AI Video Learning Assistant (${selectedLanguage.label})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Ask posture, timing, or nutrition questions",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.testTag("toggle_video_ai_assistant")
                ) {
                    Text(if (expanded) "Hide" else "Ask AI")
                }
            }

            if (expanded || messages.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    presetQuestions.forEach { q ->
                        FilterChip(
                            selected = false,
                            enabled = !busy,
                            onClick = { onAskQuestion(q) },
                            label = { Text(q, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("Ask about $demoTitle...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("video_assistant_input")
                    )
                    Button(
                        enabled = !busy && inputText.isNotBlank(),
                        onClick = {
                            val q = inputText.trim()
                            inputText = ""
                            onAskQuestion(q)
                        },
                        modifier = Modifier.testTag("video_assistant_send_btn")
                    ) {
                        if (busy) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send question", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                messages.takeLast(4).forEach { msg ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (msg.fromUser) accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = if (msg.fromUser) "You" else "AI Learning Assistant",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.fromUser) accentColor else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = msg.text.ifBlank { "Thinking..." },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

fun buildWorkout6PartBreakdown(exercise: ExerciseItem, category: String): List<StructuredStep> {
    val parts = exercise.instructions
        .split(Regex("[.]+"))
        .map { it.trim() }
        .filter { it.length >= 8 }

    val mistakesText = if (exercise.formMistakes.isNotEmpty()) {
        exercise.formMistakes.joinToString("; ")
    } else {
        "Avoid rushing tempo, rounding lower back, or losing joint alignment."
    }

    val setup = parts.getOrNull(0)
        ?: "Set your stance or grip cleanly using ${exercise.equipment.ifBlank { "controlled posture" }} and brace core."
    val posture = parts.getOrNull(1)
        ?: "Stack joints evenly with shoulders away from ears and neutral spine alignment."
    val movement = parts.getOrNull(2)
        ?: if (category in listOf("yoga", "stretching", "mobility")) {
            "Move smoothly through full comfortable range of motion targeting ${exercise.targetMuscles}."
        } else {
            "Perform ${exercise.reps} cleanly with 2-3 second controlled lowering targeting ${exercise.targetMuscles}."
        }
    val breathing = "Inhale smoothly during setup or lowering phase; exhale steadily through the primary effort without holding breath."
    val mistakes = "Watch out for: $mistakesText"
    val finish = parts.getOrNull(3)
        ?: "Finish cleanly with full posture control, reset, and rest ${exercise.restSec}s between your ${exercise.sets} sets."

    return listOf(
        StructuredStep("1. Starting Position", setup, "Align feet, hands, and spine before moving"),
        StructuredStep("2. Correct Body Posture", posture, "Keep shoulders packed and ribs stacked over pelvis"),
        StructuredStep("3. Complete Movement", movement, "Smooth full-range tempo for ${exercise.targetMuscles}"),
        StructuredStep("4. Breathing Technique", breathing, "Coordinate nasal inhale and forceful exhale"),
        StructuredStep("5. Common Mistakes", mistakes, "Self-check using Side & Front View cues"),
        StructuredStep("6. Finishing Position", finish, "Finish controlled; complete ${exercise.sets} sets × ${exercise.reps}")
    )
}

@DrawableRes
fun resolveWorkoutHumanFrame(exerciseName: String, category: String, stepIdx: Int): Int {
    val n = exerciseName.lowercase()
    val c = category.lowercase()
    return when {
        "squat" in n || "lunge" in n || "deadlift" in n || "bridge" in n || "split" in n || "running" in n ->
            if (stepIdx % 2 == 0) R.drawable.img_video_trainer_squat else R.drawable.img_video_trainer_strength
        "yoga" in c || "stretch" in c || "mobil" in c || "plank" in n || "hollow" in n || "home" in c || "bodyweight" in c ->
            if (stepIdx % 2 == 0) R.drawable.img_video_trainer_mat else R.drawable.img_video_trainer_squat
        else ->
            if (stepIdx % 2 == 0) R.drawable.img_video_trainer_strength else R.drawable.img_video_trainer_squat
    }
}

@DrawableRes
fun resolveCookingHumanFrame(stepIdx: Int, totalSteps: Int, stepText: String): Int {
    val s = stepText.lowercase()
    return when {
        stepIdx == 0 || "chop" in s || "dice" in s || "wash" in s || "rinse" in s || "slice" in s || "soak" in s || "serve" in s || "plate" in s || "garnish" in s || stepIdx == totalSteps - 1 ->
            R.drawable.img_video_chef_prep
        else ->
            R.drawable.img_video_chef_cook
    }
}
