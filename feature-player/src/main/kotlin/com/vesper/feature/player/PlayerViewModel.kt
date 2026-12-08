package com.vesper.feature.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vesper.core.model.ArtworkStyle
import com.vesper.core.model.LocalLibraryRepository
import com.vesper.core.model.UserPreferencesRepository
import com.vesper.core.model.WatchProgress
import com.vesper.core.player.PlaybackEngine
import com.vesper.core.player.PlaybackRequest
import com.vesper.core.player.PlaybackSnapshot
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlayerUiState(
    val playback: PlaybackSnapshot,
    val artworkStyle: ArtworkStyle,
)

@OptIn(FlowPreview::class)
class PlayerViewModel(
    private val engine: PlaybackEngine,
    private val library: LocalLibraryRepository,
    private val preferences: UserPreferencesRepository,
) : ViewModel() {
    private val artworkStyle = MutableStateFlow(ArtworkStyle.NORTHLIGHT)
    private val activeProfileId = MutableStateFlow("maya")

    val uiState: StateFlow<PlayerUiState> = combine(engine.state, artworkStyle) { playback, artwork ->
        PlayerUiState(playback = playback, artworkStyle = artwork)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000L),
        PlayerUiState(engine.state.value, ArtworkStyle.NORTHLIGHT),
    )

    val media3Player get() = engine.player

    init {
        viewModelScope.launch {
            preferences.selectedProfileId.collect { profileId -> activeProfileId.value = profileId }
        }
        viewModelScope.launch {
            engine.state.sample(PROGRESS_SAVE_INTERVAL_MS).collect { snapshot ->
                persistProgress(snapshot, activeProfileId.value)
            }
        }
    }

    fun start(request: PlaybackRequest) {
        artworkStyle.value = request.artworkStyle
        viewModelScope.launch {
            val profileId = preferences.selectedProfileId.first()
            activeProfileId.value = profileId
            val saved = library.getProgress(profileId, request.mediaId)
            val resumePosition = saved
                ?.takeIf { !it.completed && it.durationMs > it.positionMs + RESUME_CUTOFF_MS }
                ?.positionMs
                ?: 0L
            engine.prepare(request, resumePosition)
        }
    }

    fun togglePlayback() = engine.togglePlayback()

    fun pauseAndSave() {
        engine.pause()
        viewModelScope.launch { persistProgress(engine.state.value, activeProfileId.value) }
    }

    fun seekTo(positionMs: Long) = engine.seekTo(positionMs)

    fun seekBy(offsetMs: Long) = engine.seekBy(offsetMs)

    fun selectAudioTrack(trackId: String?) = engine.selectAudioTrack(trackId)

    fun selectSubtitleTrack(trackId: String?) = engine.selectSubtitleTrack(trackId)

    private suspend fun persistProgress(snapshot: PlaybackSnapshot, profileId: String) {
        val mediaId = snapshot.mediaId ?: return
        if (snapshot.durationMs <= 0L || snapshot.positionMs <= 0L) return
        val position = snapshot.positionMs.coerceAtMost(snapshot.durationMs)
        library.saveProgress(
            WatchProgress(
                profileId = profileId,
                mediaId = mediaId,
                positionMs = position,
                durationMs = snapshot.durationMs,
                updatedAtEpochMillis = System.currentTimeMillis(),
                completed = position >= snapshot.durationMs - COMPLETION_CUTOFF_MS,
            ),
        )
    }

    override fun onCleared() {
        // The playback engine is application-container-scoped and may be reused if the Activity is relaunched.
        engine.pause()
        super.onCleared()
    }

    private companion object {
        const val PROGRESS_SAVE_INTERVAL_MS = 5_000L
        const val RESUME_CUTOFF_MS = 2_000L
        const val COMPLETION_CUTOFF_MS = 2_000L
    }
}

class PlayerViewModelFactory(
    private val engine: PlaybackEngine,
    private val library: LocalLibraryRepository,
    private val preferences: UserPreferencesRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(PlayerViewModel::class.java))
        return PlayerViewModel(engine, library, preferences) as T
    }
}
