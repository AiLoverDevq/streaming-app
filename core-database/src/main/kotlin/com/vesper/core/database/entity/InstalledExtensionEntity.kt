package com.vesper.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Stores a provider's manifest data only; no executable extension payload is stored or loaded. */
@Entity(tableName = "installed_extensions")
data class InstalledExtensionEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val author: String,
    val versionName: String,
    val versionCode: Int,
    val description: String,
    val minimumAppVersion: String,
    val permissionKeys: String,
    val enabled: Boolean,
    val installedAtEpochMillis: Long,
)
