package com.vesper.core.model

import kotlinx.coroutines.flow.Flow

/** An asset-backed visual motif. Values are stable storage keys, not remote image URLs. */
enum class ArtworkStyle(val storageKey: String) {
    NORTHLIGHT("northlight"),
    TIDELINE("tideline"),
    EMBER("ember"),
    GLASS("glass"),
    MOSS("moss"),
    ORBIT("orbit"),
    DUSK("dusk"),
    POLAR("polar");

    companion object {
        fun fromStorageKey(key: String): ArtworkStyle =
            values().firstOrNull { it.storageKey == key } ?: NORTHLIGHT
    }
}

data class MediaItem(
    val id: String,
    val title: String,
    val tagline: String,
    val synopsis: String,
    val year: Int,
    val durationMinutes: Int,
    val maturityRating: String,
    val genre: String,
    val artworkStyle: ArtworkStyle,
    val isFeatured: Boolean = false,
    val progressFraction: Float? = null,
    val isFavorite: Boolean = false,
) {
    init {
        require(id.isNotBlank()) { "A media item needs a stable ID." }
        require(title.isNotBlank()) { "A media item needs a title." }
        require(durationMinutes >= 0) { "Duration cannot be negative." }
        require(progressFraction == null || progressFraction in 0f..1f) {
            "Progress must be between zero and one."
        }
    }
}

data class MediaSection(
    val id: String,
    val title: String,
    val items: List<MediaItem>,
)

data class HomeFeed(
    val featured: MediaItem,
    val sections: List<MediaSection>,
)

data class WatchProgress(
    val profileId: String,
    val mediaId: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAtEpochMillis: Long,
    val completed: Boolean,
) {
    init {
        require(profileId.isNotBlank())
        require(mediaId.isNotBlank())
        require(positionMs >= 0L)
        require(durationMs >= 0L)
    }
}

data class ProfileSummary(
    val id: String,
    val displayName: String,
    val avatarSeed: Int,
    val isKidsProfile: Boolean = false,
)

interface HomeRepository {
    fun observeHomeFeed(profileId: String): Flow<HomeFeed>
}

interface WatchProgressRepository {
    fun observeProgress(profileId: String): Flow<List<WatchProgress>>
    suspend fun getProgress(profileId: String, mediaId: String): WatchProgress?
    suspend fun saveProgress(progress: WatchProgress)
}

interface FavoritesRepository {
    suspend fun setFavorite(profileId: String, mediaId: String, isFavorite: Boolean)
}

interface LocalLibraryRepository : HomeRepository, WatchProgressRepository, FavoritesRepository

interface UserPreferencesRepository {
    val selectedProfileId: Flow<String>
    suspend fun setSelectedProfileId(profileId: String)
}
