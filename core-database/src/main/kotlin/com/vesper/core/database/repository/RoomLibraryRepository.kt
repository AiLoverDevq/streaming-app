package com.vesper.core.database.repository

import androidx.room.withTransaction
import com.vesper.core.database.StreamingDatabase
import com.vesper.core.database.entity.CatalogItemEntity
import com.vesper.core.database.entity.FavoriteEntity
import com.vesper.core.database.entity.WatchProgressEntity
import com.vesper.core.model.ArtworkStyle
import com.vesper.core.model.HomeFeed
import com.vesper.core.model.LocalLibraryRepository
import com.vesper.core.model.MediaItem
import com.vesper.core.model.MediaSection
import com.vesper.core.model.WatchProgress
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomLibraryRepository(
    private val database: StreamingDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : LocalLibraryRepository {
    private val catalogDao = database.catalogItemDao()
    private val progressDao = database.watchProgressDao()
    private val favoriteDao = database.favoriteDao()

    override fun observeHomeFeed(profileId: String): Flow<HomeFeed> = flow {
        ensureBundledCatalog()
        emitAll(
            combine(
                catalogDao.observeAll(),
                progressDao.observeForProfile(profileId),
                favoriteDao.observeMediaIds(profileId),
            ) { catalog, progressRows, favoriteIds ->
                buildHomeFeed(catalog, progressRows, favoriteIds.toSet())
            },
        )
    }.flowOn(ioDispatcher)

    override fun observeProgress(profileId: String): Flow<List<WatchProgress>> =
        progressDao.observeForProfile(profileId).map { rows -> rows.map { it.toDomain() } }

    override suspend fun getProgress(profileId: String, mediaId: String): WatchProgress? =
        withContext(ioDispatcher) { progressDao.get(profileId, mediaId)?.toDomain() }

    override suspend fun saveProgress(progress: WatchProgress) {
        withContext(ioDispatcher) {
            progressDao.upsert(
                WatchProgressEntity(
                    profileId = progress.profileId,
                    mediaId = progress.mediaId,
                    positionMs = progress.positionMs,
                    durationMs = progress.durationMs,
                    updatedAtEpochMillis = progress.updatedAtEpochMillis,
                    completed = progress.completed,
                ),
            )
        }
    }

    override suspend fun setFavorite(profileId: String, mediaId: String, isFavorite: Boolean) {
        withContext(ioDispatcher) {
            if (isFavorite) {
                favoriteDao.insert(
                    FavoriteEntity(
                        profileId = profileId,
                        mediaId = mediaId,
                        addedAtEpochMillis = System.currentTimeMillis(),
                    ),
                )
            } else {
                favoriteDao.delete(profileId, mediaId)
            }
        }
    }

    private suspend fun ensureBundledCatalog() {
        database.withTransaction {
            if (catalogDao.count() == 0) {
                catalogDao.insertAll(BUNDLED_CATALOG)
            }
        }
    }

    private fun buildHomeFeed(
        catalog: List<CatalogItemEntity>,
        progressRows: List<WatchProgressEntity>,
        favoriteIds: Set<String>,
    ): HomeFeed {
        check(catalog.isNotEmpty()) { "The bundled local catalog did not initialize." }
        val progressByMediaId = progressRows.associateBy { it.mediaId }
        val items = catalog.map { entity ->
            val savedProgress = progressByMediaId[entity.id]
            entity.toDomain(
                progressFraction = savedProgress
                    ?.takeIf { it.durationMs > 0L }
                    ?.let { (it.positionMs.toFloat() / it.durationMs.toFloat()).coerceIn(0f, 1f) },
                isFavorite = entity.id in favoriteIds,
            )
        }
        val featured = items.firstOrNull(MediaItem::isFeatured) ?: items.first()

        val continueItems = items.filter { item ->
            progressByMediaId[item.id]?.let { progress ->
                !progress.completed && progress.positionMs > 0L &&
                    progress.durationMs > progress.positionMs + COMPLETION_CUTOFF_MS
            } == true
        }.sortedByDescending { item -> progressByMediaId[item.id]?.updatedAtEpochMillis ?: 0L }

        val curatedSections = catalog
            .filterNot(CatalogItemEntity::isFeatured)
            .groupBy(CatalogItemEntity::sectionId)
            .values
            .sortedBy { section -> section.first().sectionOrder }
            .map { section ->
                MediaSection(
                    id = section.first().sectionId,
                    title = section.first().sectionTitle,
                    items = section.mapNotNull { entity -> items.firstOrNull { it.id == entity.id } },
                )
            }

        val sections = buildList {
            if (continueItems.isNotEmpty()) {
                add(MediaSection("continue-watching", "Continue watching", continueItems))
            }
            addAll(curatedSections)
        }
        return HomeFeed(featured = featured, sections = sections)
    }

    private fun CatalogItemEntity.toDomain(
        progressFraction: Float?,
        isFavorite: Boolean,
    ) = MediaItem(
        id = id,
        title = title,
        tagline = tagline,
        synopsis = synopsis,
        year = year,
        durationMinutes = durationMinutes,
        maturityRating = maturityRating,
        genre = genre,
        artworkStyle = ArtworkStyle.fromStorageKey(artworkStyleKey),
        isFeatured = isFeatured,
        progressFraction = progressFraction,
        isFavorite = isFavorite,
    )

    private fun WatchProgressEntity.toDomain() = WatchProgress(
        profileId = profileId,
        mediaId = mediaId,
        positionMs = positionMs,
        durationMs = durationMs,
        updatedAtEpochMillis = updatedAtEpochMillis,
        completed = completed,
    )

    private companion object {
        const val COMPLETION_CUTOFF_MS = 2_000L

        val BUNDLED_CATALOG = listOf(
            CatalogItemEntity(
                id = "local-sample",
                title = "Signals from the North",
                tagline = "A quiet test of sound and motion.",
                synopsis = "An original local playback sample. Its gentle synthesized tones are generated for this app and require no network connection.",
                year = 2026,
                durationMinutes = 1,
                maturityRating = "G",
                genre = "Local sample",
                artworkStyleKey = ArtworkStyle.NORTHLIGHT.storageKey,
                sectionId = "local-sample",
                sectionTitle = "Local sample",
                sectionOrder = 0,
                itemOrder = 0,
                isFeatured = true,
            ),
            CatalogItemEntity(
                id = "quiet-atlas",
                title = "The Quiet Atlas",
                tagline = "Every road has a softer side.",
                synopsis = "A fictional, browse-only story about two cartographers learning to read the spaces between familiar places.",
                year = 2026,
                durationMinutes = 94,
                maturityRating = "PG",
                genre = "Drama",
                artworkStyleKey = ArtworkStyle.TIDELINE.storageKey,
                sectionId = "fresh-discoveries",
                sectionTitle = "Fresh discoveries",
                sectionOrder = 1,
                itemOrder = 0,
                isFeatured = false,
            ),
            CatalogItemEntity(
                id = "paper-moons",
                title = "Paper Moons",
                tagline = "A small town, a very large sky.",
                synopsis = "A fictional family adventure about a paper maker whose lanterns bring a sleepy observatory back to life.",
                year = 2025,
                durationMinutes = 88,
                maturityRating = "G",
                genre = "Adventure",
                artworkStyleKey = ArtworkStyle.EMBER.storageKey,
                sectionId = "fresh-discoveries",
                sectionTitle = "Fresh discoveries",
                sectionOrder = 1,
                itemOrder = 1,
                isFeatured = false,
            ),
            CatalogItemEntity(
                id = "blue-between",
                title = "A Map of Blue",
                tagline = "Somewhere beyond the last ferry.",
                synopsis = "A fictional, browse-only coastal mystery told through old postcards, tide tables and found family.",
                year = 2026,
                durationMinutes = 101,
                maturityRating = "PG-13",
                genre = "Mystery",
                artworkStyleKey = ArtworkStyle.GLASS.storageKey,
                sectionId = "fresh-discoveries",
                sectionTitle = "Fresh discoveries",
                sectionOrder = 1,
                itemOrder = 2,
                isFeatured = false,
            ),
            CatalogItemEntity(
                id = "small-hours",
                title = "Small Hours",
                tagline = "The city is kinder after midnight.",
                synopsis = "A fictional ensemble portrait of night-shift neighbors who leave handwritten notes in a 24-hour flower shop.",
                year = 2025,
                durationMinutes = 96,
                maturityRating = "PG",
                genre = "Slice of life",
                artworkStyleKey = ArtworkStyle.MOSS.storageKey,
                sectionId = "slow-adventures",
                sectionTitle = "Slow adventures",
                sectionOrder = 2,
                itemOrder = 0,
                isFeatured = false,
            ),
            CatalogItemEntity(
                id = "tideglass",
                title = "Tideglass",
                tagline = "A lighthouse keeps one last secret.",
                synopsis = "A fictional, browse-only journey across a chain of islands where every lighthouse records a different memory.",
                year = 2026,
                durationMinutes = 92,
                maturityRating = "PG",
                genre = "Fantasy",
                artworkStyleKey = ArtworkStyle.ORBIT.storageKey,
                sectionId = "slow-adventures",
                sectionTitle = "Slow adventures",
                sectionOrder = 2,
                itemOrder = 1,
                isFeatured = false,
            ),
            CatalogItemEntity(
                id = "orchard-dawn",
                title = "Orchard at Dawn",
                tagline = "The harvest begins with a question.",
                synopsis = "A fictional, browse-only story about a botanist, a family orchard and a rare flower that blooms for one morning.",
                year = 2024,
                durationMinutes = 86,
                maturityRating = "G",
                genre = "Documentary-style fiction",
                artworkStyleKey = ArtworkStyle.DUSK.storageKey,
                sectionId = "slow-adventures",
                sectionTitle = "Slow adventures",
                sectionOrder = 2,
                itemOrder = 2,
                isFeatured = false,
            ),
            CatalogItemEntity(
                id = "winter-postcard",
                title = "A Winter Postcard",
                tagline = "A little warmth travels far.",
                synopsis = "A fictional, browse-only short about two pen pals trading small acts of kindness across a snowy valley.",
                year = 2025,
                durationMinutes = 42,
                maturityRating = "G",
                genre = "Short film",
                artworkStyleKey = ArtworkStyle.POLAR.storageKey,
                sectionId = "fresh-discoveries",
                sectionTitle = "Fresh discoveries",
                sectionOrder = 1,
                itemOrder = 3,
                isFeatured = false,
            ),
        )
    }
}
