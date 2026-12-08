package com.vesper.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "catalog_items",
    indices = [Index(value = ["sectionId", "sectionOrder", "itemOrder"])],
)
data class CatalogItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val tagline: String,
    val synopsis: String,
    val year: Int,
    val durationMinutes: Int,
    val maturityRating: String,
    val genre: String,
    val artworkStyleKey: String,
    val sectionId: String,
    val sectionTitle: String,
    val sectionOrder: Int,
    val itemOrder: Int,
    val isFeatured: Boolean,
)
