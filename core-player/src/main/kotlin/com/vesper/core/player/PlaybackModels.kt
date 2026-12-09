package com.vesper.core.player

import androidx.media3.common.Player
import com.vesper.core.model.ArtworkStyle
import kotlinx.coroutines.flow.StateFlow

data class PlaybackRequest(
    val mediaId: String,
    val title: String,
    val subtitle: String,
    val assetName: String,
    val artworkStyle: ArtworkStyle,
)

data class TrackOption(
    val id: String,
    val label: String,
    val selected: Boolean,
)

data class PlaybackSnapshot(
    val mediaId: String? = null,
    val title: String = "",
    val subtitle: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isEnded: Boolean = false,
    val hasVideoTrack: Boolean = false,
    val audioTracks: List<TrackOption> = emptyList(),
    val subtitleTracks: List<TrackOption> = emptyList(),
    val errorMessage: String? = null,
)

interface PlaybackEngine {
    val player: Player
    val state: StateFlow<PlaybackSnapshot>

    fun prepare(request: PlaybackRequest, resumePositionMs: Long = 0L)
    fun togglePlayback()
    fun pause()
    fun seekTo(positionMs: Long)
    fun seekBy(offsetMs: Long)
    fun selectAudioTrack(trackId: String?)
    fun selectSubtitleTrack(trackId: String?)
    fun release()
}
