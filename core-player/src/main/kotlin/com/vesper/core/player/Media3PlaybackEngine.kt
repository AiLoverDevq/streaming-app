package com.vesper.core.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Local-first Media3 engine. Network URIs are deliberately not accepted by the demo launcher. */
@OptIn(UnstableApi::class)
class Media3PlaybackEngine(context: Context) : PlaybackEngine {
    private val exoPlayer = ExoPlayer.Builder(context.applicationContext).build()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(PlaybackSnapshot())
    private val trackOverrides = mutableMapOf<String, TrackSelectionOverride>()
    private var request: PlaybackRequest? = null
    private var lastError: String? = null
    private var released = false
    private val ticker: Job

    override val player: Player
        get() = exoPlayer

    override val state: StateFlow<PlaybackSnapshot> = _state.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            refreshState()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            refreshState()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            refreshTracks()
            refreshState()
        }

        override fun onTracksChanged(tracks: Tracks) {
            refreshTracks()
            refreshState()
        }

        override fun onPlayerError(error: PlaybackException) {
            lastError = error.message ?: "Playback could not start."
            refreshState()
        }
    }

    init {
        exoPlayer.addListener(listener)
        refreshTracks()
        refreshState()
        ticker = scope.launch {
            while (isActive) {
                refreshState()
                delay(500L)
            }
        }
    }

    override fun prepare(request: PlaybackRequest, resumePositionMs: Long) {
        check(!released) { "The playback engine has already been released." }
        require(request.mediaId.isNotBlank() && request.title.isNotBlank())
        require(request.assetName.isNotBlank() && !request.assetName.contains("..")) {
            "Only a named, bundled test asset may be used by this demo engine."
        }
        this.request = request
        lastError = null
        val metadata = MediaMetadata.Builder()
            .setTitle(request.title)
            .setArtist(request.subtitle)
            .build()
        val mediaItem = MediaItem.Builder()
            .setMediaId(request.mediaId)
            .setUri(Uri.parse("asset:///${request.assetName}"))
            .setMediaMetadata(metadata)
            .build()

        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        if (resumePositionMs > 0L) exoPlayer.seekTo(resumePositionMs)
        exoPlayer.playWhenReady = true
        refreshTracks()
        refreshState()
    }

    override fun togglePlayback() {
        if (exoPlayer.isPlaying || exoPlayer.playWhenReady) {
            exoPlayer.pause()
        } else {
            if (exoPlayer.playbackState == Player.STATE_ENDED) exoPlayer.seekTo(0L)
            exoPlayer.play()
        }
        refreshState()
    }

    override fun pause() {
        exoPlayer.pause()
        refreshState()
    }

    override fun seekTo(positionMs: Long) {
        val duration = exoPlayer.duration
        val target = if (duration != C.TIME_UNSET && duration > 0L) {
            positionMs.coerceIn(0L, duration)
        } else {
            positionMs.coerceAtLeast(0L)
        }
        exoPlayer.seekTo(target)
        refreshState()
    }

    override fun seekBy(offsetMs: Long) {
        seekTo(exoPlayer.currentPosition + offsetMs)
    }

    override fun selectAudioTrack(trackId: String?) {
        selectTrack(C.TRACK_TYPE_AUDIO, trackId)
    }

    override fun selectSubtitleTrack(trackId: String?) {
        selectTrack(C.TRACK_TYPE_TEXT, trackId)
    }

    override fun release() {
        if (released) return
        released = true
        exoPlayer.removeListener(listener)
        ticker.cancel()
        scope.cancel()
        exoPlayer.release()
    }

    private fun selectTrack(trackType: Int, trackId: String?) {
        val builder = exoPlayer.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(trackType)
        if (trackType == C.TRACK_TYPE_TEXT && trackId == null) {
            builder.setTrackTypeDisabled(trackType, true)
        } else {
            builder.setTrackTypeDisabled(trackType, false)
            trackId?.let(trackOverrides::get)?.let(builder::setOverrideForType)
        }
        exoPlayer.trackSelectionParameters = builder.build()
        refreshTracks()
        refreshState()
    }

    private fun refreshTracks() {
        trackOverrides.clear()
        val tracks = exoPlayer.currentTracks
        val audioOptions = readTrackOptions(tracks, C.TRACK_TYPE_AUDIO)
        val subtitleOptions = readTrackOptions(tracks, C.TRACK_TYPE_TEXT)
        _state.value = _state.value.copy(
            audioTracks = audioOptions,
            subtitleTracks = subtitleOptions,
            hasVideoTrack = tracks.groups.any { group ->
                group.type == C.TRACK_TYPE_VIDEO &&
                    (0 until group.length).any(group::isTrackSelected)
            },
        )
    }

    private fun readTrackOptions(tracks: Tracks, trackType: Int): List<TrackOption> =
        buildList {
            tracks.groups.forEachIndexed { groupIndex, group ->
                if (group.type != trackType) return@forEachIndexed
                for (trackIndex in 0 until group.length) {
                    if (!group.isTrackSupported(trackIndex)) continue
                    val id = "$trackType:$groupIndex:$trackIndex"
                    trackOverrides[id] = TrackSelectionOverride(group.mediaTrackGroup, trackIndex)
                    val format = group.getTrackFormat(trackIndex)
                    val language = format.language
                        ?.takeIf { it.isNotBlank() && it != "und" }
                        ?.let { Locale.forLanguageTag(it).displayName }
                    val label = format.label?.toString()?.takeIf { it.isNotBlank() }
                        ?: language
                        ?: if (trackType == C.TRACK_TYPE_AUDIO) "Audio ${size + 1}" else "Subtitle ${size + 1}"
                    add(TrackOption(id = id, label = label, selected = group.isTrackSelected(trackIndex)))
                }
            }
        }

    private fun refreshState() {
        val currentItem = exoPlayer.currentMediaItem
        val duration = exoPlayer.duration.takeUnless { it == C.TIME_UNSET || it < 0L } ?: 0L
        val activeRequest = request
        _state.value = _state.value.copy(
            mediaId = currentItem?.mediaId ?: activeRequest?.mediaId,
            title = currentItem?.mediaMetadata?.title?.toString()
                ?: activeRequest?.title.orEmpty(),
            subtitle = currentItem?.mediaMetadata?.artist?.toString()
                ?: activeRequest?.subtitle.orEmpty(),
            positionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
            durationMs = duration,
            bufferedPositionMs = exoPlayer.bufferedPosition.coerceAtLeast(0L),
            isPlaying = exoPlayer.isPlaying,
            isBuffering = exoPlayer.playbackState == Player.STATE_BUFFERING,
            isEnded = exoPlayer.playbackState == Player.STATE_ENDED,
            errorMessage = lastError,
        )
    }
}
