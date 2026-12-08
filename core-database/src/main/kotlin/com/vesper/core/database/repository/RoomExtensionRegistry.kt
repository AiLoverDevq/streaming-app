package com.vesper.core.database.repository

import com.vesper.core.database.dao.InstalledExtensionDao
import com.vesper.core.database.entity.InstalledExtensionEntity
import com.vesper.core.model.ExtensionMetadata
import com.vesper.core.model.ExtensionPermission
import com.vesper.core.model.ExtensionRegistry
import com.vesper.core.model.InstalledExtension
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Persists allowlisted extension metadata only; it never downloads or loads extension code. */
class RoomExtensionRegistry(
    private val dao: InstalledExtensionDao,
) : ExtensionRegistry {
    override fun observeInstalled(): Flow<List<InstalledExtension>> = dao.observeAll()
        .map { entities -> entities.map { it.toDomain() } }

    override suspend fun install(metadata: ExtensionMetadata) {
        dao.upsert(
            InstalledExtensionEntity(
                id = metadata.id,
                displayName = metadata.displayName,
                author = metadata.author,
                versionName = metadata.versionName,
                versionCode = metadata.versionCode,
                description = metadata.description,
                minimumAppVersion = metadata.minimumAppVersion,
                permissionKeys = metadata.declaredPermissions.joinToString(PERMISSION_SEPARATOR) { it.key },
                enabled = false,
                installedAtEpochMillis = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun setEnabled(extensionId: String, enabled: Boolean) {
        dao.setEnabled(extensionId, enabled)
    }

    override suspend fun remove(extensionId: String) {
        dao.delete(extensionId)
    }

    private fun InstalledExtensionEntity.toDomain(): InstalledExtension {
        val permissions = permissionKeys
            .split(PERMISSION_SEPARATOR)
            .mapNotNull { key -> ExtensionPermission.values().firstOrNull { it.key == key } }
            .toSet()
        return InstalledExtension(
            metadata = ExtensionMetadata(
                id = id,
                displayName = displayName,
                author = author,
                versionName = versionName,
                versionCode = versionCode,
                description = description,
                minimumAppVersion = minimumAppVersion,
                declaredPermissions = permissions,
            ),
            enabled = enabled,
            installedAtEpochMillis = installedAtEpochMillis,
        )
    }

    private companion object {
        const val PERMISSION_SEPARATOR = ","
    }
}
