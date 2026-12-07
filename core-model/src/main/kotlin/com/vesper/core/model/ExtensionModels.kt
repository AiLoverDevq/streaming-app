package com.vesper.core.model

import kotlinx.coroutines.flow.Flow

/** Declarative capabilities only. These permissions never authorize downloaded code execution. */
enum class ExtensionPermission(val key: String) {
    READ_CATALOG("read_catalog"),
    READ_PROFILE("read_profile"),
    WRITE_WATCH_PROGRESS("write_watch_progress"),
    NETWORK_ACCESS("network_access"),
}

data class ExtensionMetadata(
    val id: String,
    val displayName: String,
    val author: String,
    val versionName: String,
    val versionCode: Int,
    val description: String,
    val minimumAppVersion: String,
    val declaredPermissions: Set<ExtensionPermission>,
) {
    init {
        require(ID_PATTERN.matches(id)) {
            "Extension IDs must be lowercase, stable identifiers (for example, studio.provider)."
        }
        require(displayName.isNotBlank()) { "An extension needs a display name." }
        require(author.isNotBlank()) { "An extension needs an author." }
        require(versionName.isNotBlank()) { "An extension needs a version name." }
        require(versionCode > 0) { "Extension versionCode must be positive." }
        require(description.isNotBlank()) { "An extension needs a description." }
        require(minimumAppVersion.isNotBlank()) { "An app compatibility version is required." }
    }

    private companion object {
        val ID_PATTERN = Regex("^[a-z0-9][a-z0-9._-]{1,127}$")
    }
}

data class InstalledExtension(
    val metadata: ExtensionMetadata,
    val enabled: Boolean,
    val installedAtEpochMillis: Long,
)

interface ExtensionRegistry {
    fun observeInstalled(): Flow<List<InstalledExtension>>
    suspend fun install(metadata: ExtensionMetadata)
    suspend fun setEnabled(extensionId: String, enabled: Boolean)
    suspend fun remove(extensionId: String)
}
