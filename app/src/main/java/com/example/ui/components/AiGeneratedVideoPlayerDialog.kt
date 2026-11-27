package com.example.ui.components

import android.net.Uri
import android.speech.tts.TextToSpeech
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.SubtitlesOff
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.model.AiGeneratedVideoRecord
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPulse
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiGeneratedVideoPlayerDialog(
    record: AiGeneratedVideoRecord,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val mp4File = remember(record.localMp4Path) { File(record.localMp4Path) }
    val fileExists = remember(record.localMp4Path) { mp4File.exists() && mp4File.length() > 0L }

    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var isFullScreen by remember { mutableStateOf(false) }
    var subtitlesEnabled by remember { mutableStateOf(true) }
    var voiceEnabled by remember { mutableStateOf(false) }
    var showPromptDetails by remember { mutableStateOf(false) }
    var currentPosMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf((record.durationSeconds * 1000L).coerceAtLeast(1000L)) }
    var playerError by remember { mutableStateOf<String?>(null) }

    val exoPlayer = remember(record.localMp4Path, fileExists) {
        if (!fileExists) null
        else ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(mp4File)))
            repeatMode = Player.REPEAT_MODE_ALL
            prepare()
            playWhenReady = true
        }
    }

    var ttsReady by remember { mutableStateOf(false) }
    val speechLocale = remember(record.languageLabel) {
        when {
            record.languageLabel.contains("Hindi", ignoreCase = true) -> Locale.forLanguageTag("hi-IN")
            record.languageLabel.contains("Telugu", ignoreCase = true) -> Locale.forLanguageTag("te-IN")
            else -> Locale.US
        }
    }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = speechLocale
                ttsReady = true
            }
        }
        instance
    }

    DisposableEffect(exoPlayer) {
        val player = exoPlayer
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (player != null && player.duration > 0L) {
                    durationMs = player.duration
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                playerError = error.localizedMessage ?: "Unable to decode AI-generated MP4 video."
            }
        }
        player?.addListener(listener)
        onDispose {
            player?.removeListener(listener)
            player?.release()
            tts.stop()
            tts.shutdown()
        }
    }

    LaunchedEffect(speed, exoPlayer) {
        exoPlayer?.setPlaybackSpeed(speed)
    }

    LaunchedEffect(exoPlayer, fileExists) {
        val player = exoPlayer ?: return@LaunchedEffect
        while (true) {
            currentPosMs = player.currentPosition.coerceAtLeast(0L)
            if (player.duration > 0L) {
                durationMs = player.duration
            }
            delay(120L)
        }
    }

    val subtitles = record.subtitlesSteps.ifEmpty { listOf("Follow trainer posture and smooth tempo.") }
    val activeSubIdx = remember(currentPosMs, durationMs, subtitles.size) {
        if (subtitles.size <= 1 || durationMs <= 0L) 0
        else (((currentPosMs.toFloat() / durationMs.toFloat()) * subtitles.size).toInt()).coerceIn(0, subtitles.lastIndex)
    }
    var lastSpokenSubIdx by remember { mutableIntStateOf(-1) }

    LaunchedEffect(voiceEnabled, activeSubIdx, ttsReady, isPlaying) {
        if (voiceEnabled && ttsReady && isPlaying && activeSubIdx != lastSpokenSubIdx) {
            lastSpokenSubIdx = activeSubIdx
            tts.language = speechLocale
            tts.setSpeechRate(speed.coerceIn(0.5f, 1.5f))
            tts.speak(
                subtitles[activeSubIdx],
                TextToSpeech.QUEUE_FLUSH,
                null,
                "ai_sub_$activeSubIdx"
            )
        } else if (!voiceEnabled || !isPlaying) {
            tts.stop()
            if (!voiceEnabled) lastSpokenSubIdx = -1
        }
    }

    val accentColor = if (record.subjectType == "COOKING") AmberEnergy else CyberCyan

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(if (isFullScreen) 1f else 0.96f)
                .then(if (isFullScreen) Modifier.fillMaxHeight() else Modifier.fillMaxHeight(0.92f)),
            shape = RoundedCornerShape(if (isFullScreen) 0.dp else 24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header with required AI-GENERATED VIDEO + Technique & Safety Review badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accentColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accentColor, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "AI-GENERATED VIDEO • ${record.modelUsed.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accentColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldPulse.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Technique & Safety Reviewed",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPulse,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            record.title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            record.customizationSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_ai_video_player")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close AI video player")
                    }
                }

                // Real ExoPlayer Video Surface
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(if (isFullScreen) 16f / 10f else 16f / 9f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF050609))
                ) {
                    if (fileExists && exoPlayer != null && playerError == null) {
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    useController = false
                                    layoutParams = FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    player = exoPlayer
                                }
                            },
                            update = { pv ->
                                if (pv.player != exoPlayer) pv.player = exoPlayer
                            },
                            modifier = Modifier.fillMaxSize().testTag("ai_mp4_player_view")
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = playerError ?: "Generated MP4 file was not found at ${record.localMp4Path}. Please regenerate the video.",
                                color = CoralAlert,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    // Overlay quick controls (Voice, Subtitles, Fullscreen)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.68f)) {
                            IconButton(
                                onClick = { voiceEnabled = !voiceEnabled },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    if (voiceEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                    contentDescription = "Toggle spoken step voice",
                                    tint = if (voiceEnabled) accentColor else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.68f)) {
                            IconButton(
                                onClick = { subtitlesEnabled = !subtitlesEnabled },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    if (subtitlesEnabled) Icons.Rounded.Subtitles else Icons.Rounded.SubtitlesOff,
                                    contentDescription = "Toggle subtitles",
                                    tint = if (subtitlesEnabled) accentColor else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.68f)) {
                            IconButton(
                                onClick = { isFullScreen = !isFullScreen },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    if (isFullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                    contentDescription = "Toggle full screen",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Synced Bottom Subtitles Overlay
                    if (subtitlesEnabled && subtitles.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.78f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(10.dp)
                        ) {
                            Text(
                                text = subtitles[activeSubIdx],
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Seek bar + Transport Controls (Play / Pause / Replay / Slow Motion)
                if (exoPlayer != null) {
                    val sliderMax = durationMs.toFloat().coerceAtLeast(1000f)
                    Slider(
                        value = currentPosMs.toFloat().coerceIn(0f, sliderMax),
                        onValueChange = { newPos ->
                            exoPlayer.seekTo(newPos.toLong())
                            currentPosMs = newPos.toLong()
                        },
                        valueRange = 0f..sliderMax,
                        colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatMs(currentPosMs)} / ${formatMs(durationMs)} • Speed ${speed}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = {
                                    exoPlayer.seekTo(0L)
                                    exoPlayer.play()
                                    isPlaying = true
                                },
                                modifier = Modifier.testTag("ai_video_replay_btn")
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = "Replay AI video")
                            }
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                IconButton(
                                    onClick = {
                                        if (exoPlayer.isPlaying) {
                                            exoPlayer.pause()
                                        } else {
                                            exoPlayer.play()
                                        }
                                    },
                                    modifier = Modifier.testTag("ai_video_play_pause_btn")
                                ) {
                                    Icon(
                                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause AI video" else "Play AI video",
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Slow-Motion & Playback Speed Selector
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Playback Speed (Slow-Motion Technique Analysis)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VideoSpeedOptions.forEach { spd ->
                            val label = if (spd < 1f) "${spd}x Slow-Mo" else "${spd}x"
                            FilterChip(
                                selected = speed == spd,
                                onClick = { speed = spd },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                // Technique & Safety Review Banner
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldPulse.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Technique & Safety Review",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPulse,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            record.techniqueSafetyReview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Subtitles Timeline Steps
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Synced Step Cues (${record.languageLabel})",
                            style = MaterialTheme.typography.labelLarge,
                            color = accentColor
                        )
                        subtitles.forEachIndexed { idx, line ->
                            val isCurrent = idx == activeSubIdx
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isCurrent) accentColor.copy(alpha = 0.16f) else Color.Transparent
                            ) {
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isCurrent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Expandable Action Prompt Inspector
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    onClick = { showPromptDetails = !showPromptDetails },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            if (showPromptDetails) "Hide Veo Action Prompt" else "View Veo Action Prompt Used",
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (showPromptDetails) {
                            Text(
                                text = record.actionPrompt,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%d:%02d".format(mins, secs)
}
