package com.vesper.core.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "favorites",
    primaryKeys = ["profileId", "mediaId"],
    indices = [Index(value = ["profileId"])],
)
data class FavoriteEntity(
    val profileId: String,
    val mediaId: String,
    val addedAtEpochMillis: Long,
)
