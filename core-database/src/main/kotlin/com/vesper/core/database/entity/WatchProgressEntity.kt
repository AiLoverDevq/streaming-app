package com.vesper.core.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "watch_progress",
    primaryKeys = ["profileId", "mediaId"],
    indices = [Index(value = ["profileId", "updatedAtEpochMillis"])],
)
data class WatchProgressEntity(
    val profileId: String,
    val mediaId: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAtEpochMillis: Long,
    val completed: Boolean,
)
