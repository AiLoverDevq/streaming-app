package com.vesper.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vesper.core.database.entity.InstalledExtensionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InstalledExtensionDao {
    @Query("SELECT * FROM installed_extensions ORDER BY displayName COLLATE NOCASE")
    fun observeAll(): Flow<List<InstalledExtensionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(extension: InstalledExtensionEntity)

    @Query("UPDATE installed_extensions SET enabled = :enabled WHERE id = :extensionId")
    suspend fun setEnabled(extensionId: String, enabled: Boolean)

    @Query("DELETE FROM installed_extensions WHERE id = :extensionId")
    suspend fun delete(extensionId: String)
}
