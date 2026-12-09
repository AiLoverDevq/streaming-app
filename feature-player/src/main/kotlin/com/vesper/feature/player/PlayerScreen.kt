package com.vesper.feature.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.media3.common.util.UnstableApi
import com.vesper.core.design.components.PosterArtwork
import com.vesper.core.design.components.TvActionButton
import com.vesper.core.design.theme.VesperPalette
import com.vesper.core.player.PlaybackRequest
import com.vesper.core.player.PlaybackSnapshot
import com.vesper.core.player.TrackOption

@Composable
fun PlayerScreen(
    request: PlaybackRequest,
    viewModel: PlayerViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playFocusRequester = remember { FocusRequester() }
    var trackDialog by remember { mutableStateOf<TrackDialogState?>(null) }
    val playback = uiState.playback

    LaunchedEffect(request) {
        viewModel.start(request)
        withFrameNanos { }
        playFocusRequester.requestFocus()
    }
    BackHandler {
        viewModel.pauseAndSave()
        onBack()
    }

    Box(modifier = Modifier.fillMaxSize().background(VesperPalette.Background)) {
        if (playback.hasVideoTrack) {
            VideoSurface(viewModel = viewModel)
        } else {
            PosterArtwork(
                style = uiState.artworkStyle,
                modifier = Modifier.fillMaxSize(),
                cornerRadius = 0.dp,
            )
        }
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color(0xE6080B10),
                    0.42f to Color(0x72080B10),
                    1f to Color(0xF2080B10),
                ),
            ),
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 58.dp, vertical = 32.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TvActionButton(
                    text = "‹  Back",
                    onClick = {
                        viewModel.pauseAndSave()
                        onBack()
                    },
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "LOCAL PLAYBACK TEST",
                    style = MaterialTheme.typography.labelSmall,
                    color = VesperPalette.Accent,
                )
            }
            Spacer(Modifier.weight(1f))
            Column(
                modifier = Modifier.widthIn(max = 850.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = playback.title.ifBlank { request.title },
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 34.sp),
                    color = VesperPalette.TextPrimary,
                )
                Text(
                    text = playback.subtitle.ifBlank { "Generated local audio · no network required" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = VesperPalette.TextSecondary,
                )
                when {
                    playback.isBuffering -> Text("Preparing sample…", color = VesperPalette.Accent)
                    playback.errorMessage != null -> {
                        val message = playback.errorMessage
                        if (message != null) Text(message, color = VesperPalette.Error)
                    }
                    playback.isPlaying -> Text("Playing generated sample", color = VesperPalette.Accent)
                    playback.isEnded -> Text("Sample complete · press Play to listen again", color = VesperPalette.TextSecondary)
                    else -> Text("Ready · use the remote to play or seek", color = VesperPalette.TextSecondary)
                }
                SeekBar(snapshot = playback, viewModel = viewModel)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(formatTime(playback.positionMs), color = VesperPalette.TextSecondary, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.weight(1f))
                    Text(formatTime(playback.durationMs), color = VesperPalette.TextSecondary, style = MaterialTheme.typography.labelLarge)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TvActionButton(text = "−10 sec", onClick = { viewModel.seekBy(-10_000L) })
                    TvActionButton(
                        text = if (playback.isPlaying) "Pause" else "Play",
                        onClick = viewModel::togglePlayback,
                        primary = true,
                        focusRequester = playFocusRequester,
                    )
                    TvActionButton(text = "+10 sec", onClick = { viewModel.seekBy(10_000L) })
                    Spacer(Modifier.weight(1f))
                    TvActionButton(
                        text = "Audio  ·  ${selectedTrackLabel(playback.audioTracks, "Default")}",
                        onClick = { trackDialog = TrackDialogState.Audio(playback.audioTracks) },
                    )
                    TvActionButton(
                        text = "Subtitles  ·  ${selectedTrackLabel(playback.subtitleTracks, "Off")}",
                        onClick = { trackDialog = TrackDialogState.Subtitles(playback.subtitleTracks) },
                    )
                }
            }
        }
    }

    trackDialog?.let { dialog ->
        TrackChooserDialog(
            dialog = dialog,
            onDismiss = { trackDialog = null },
            onSelectAudio = { viewModel.selectAudioTrack(it); trackDialog = null },
            onSelectSubtitle = { viewModel.selectSubtitleTrack(it); trackDialog = null },
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun VideoSurface(viewModel: PlayerViewModel) {
    val context = LocalContext.current
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = {
            PlayerView(context).apply {
                player = viewModel.media3Player
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            }
        },
        update = { playerView -> playerView.player = viewModel.media3Player },
    )
}

@Composable
private fun SeekBar(snapshot: PlaybackSnapshot, viewModel: PlayerViewModel) {
    var focused by remember { mutableStateOf(false) }
    val duration = snapshot.durationMs
    val value = if (duration > 0L) {
        (snapshot.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    Slider(
        value = value,
        onValueChange = { fraction ->
            if (duration > 0L) viewModel.seekTo((fraction * duration).toLong())
        },
        enabled = duration > 0L,
        valueRange = 0f..1f,
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionLeft -> { viewModel.seekBy(-10_000L); true }
                    Key.DirectionRight -> { viewModel.seekBy(10_000L); true }
                    else -> false
                }
            }
            .focusable(enabled = duration > 0L)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) VesperPalette.Focus else Color.Transparent,
                shape = RoundedCornerShape(20.dp),
            ),
        colors = SliderDefaults.colors(
            thumbColor = VesperPalette.Accent,
            activeTrackColor = VesperPalette.Accent,
            inactiveTrackColor = Color(0x668B959F),
            disabledThumbColor = VesperPalette.TextSecondary,
            disabledActiveTrackColor = VesperPalette.TextSecondary,
        ),
    )
}

private sealed interface TrackDialogState {
    val tracks: List<TrackOption>

    data class Audio(override val tracks: List<TrackOption>) : TrackDialogState
    data class Subtitles(override val tracks: List<TrackOption>) : TrackDialogState
}

@Composable
private fun TrackChooserDialog(
    dialog: TrackDialogState,
    onDismiss: () -> Unit,
    onSelectAudio: (String?) -> Unit,
    onSelectSubtitle: (String?) -> Unit,
) {
    val firstFocusRequester = remember { FocusRequester() }
    val isSubtitleMenu = dialog is TrackDialogState.Subtitles
    val selectedSubtitle = dialog.tracks.any(TrackOption::selected)
    LaunchedEffect(dialog) {
        withFrameNanos { }
        firstFocusRequester.requestFocus()
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.widthIn(min = 360.dp, max = 520.dp),
            shape = RoundedCornerShape(24.dp),
            color = VesperPalette.Surface,
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (isSubtitleMenu) "Subtitles" else "Audio track",
                    style = MaterialTheme.typography.headlineLarge,
                )
                if (isSubtitleMenu) {
                    TvActionButton(
                        text = "Off",
                        onClick = { onSelectSubtitle(null) },
                        modifier = Modifier.fillMaxWidth(),
                        primary = !selectedSubtitle,
                        focusRequester = firstFocusRequester,
                    )
                } else {
                    TvActionButton(
                        text = "Default / automatic",
                        onClick = { onSelectAudio(null) },
                        modifier = Modifier.fillMaxWidth(),
                        primary = dialog.tracks.none(TrackOption::selected),
                        focusRequester = firstFocusRequester,
                    )
                    if (dialog.tracks.isEmpty()) {
                        Text("This local audio sample contains only its default audio track.", color = VesperPalette.TextSecondary)
                    }
                }
                dialog.tracks.forEach { track ->
                    TvActionButton(
                        text = track.label,
                        onClick = {
                            if (isSubtitleMenu) onSelectSubtitle(track.id) else onSelectAudio(track.id)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        primary = track.selected,
                    )
                }
                if (isSubtitleMenu && dialog.tracks.isEmpty()) {
                    Text("No subtitle tracks are present in this generated sample.", color = VesperPalette.TextSecondary)
                }
                TvActionButton(
                    text = "Done",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    primary = false,
                )
            }
        }
    }
}

private fun selectedTrackLabel(tracks: List<TrackOption>, fallback: String): String =
    tracks.firstOrNull(TrackOption::selected)?.label ?: fallback

private fun formatTime(positionMs: Long): String {
    val totalSeconds = (positionMs.coerceAtLeast(0L) / 1_000L)
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
