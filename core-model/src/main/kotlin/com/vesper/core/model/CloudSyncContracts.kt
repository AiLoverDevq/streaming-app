package com.vesper.core.model

/** Data categories reserved for a future authorized synchronization service. */
enum class SyncRecordType {
    PROFILE,
    FAVORITE,
    WATCH_HISTORY,
    PLAYBACK_PROGRESS,
}

data class SyncRecord(
    val type: SyncRecordType,
    val recordId: String,
    val updatedAtEpochMillis: Long,
    val payload: String,
    val deleted: Boolean = false,
)

data class SyncPage(
    val records: List<SyncRecord>,
    val nextCursor: String?,
)

/** Transport-only contract; this phase intentionally provides no account or cloud implementation. */
interface CloudSyncDataSource {
    suspend fun pushChanges(records: List<SyncRecord>)
    suspend fun pullChanges(cursor: String?): SyncPage
}
