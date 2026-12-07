package com.vesper.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vesper.core.database.entity.CatalogItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogItemDao {
    @Query("SELECT * FROM catalog_items ORDER BY sectionOrder ASC, itemOrder ASC")
    fun observeAll(): Flow<List<CatalogItemEntity>>

    @Query("SELECT COUNT(*) FROM catalog_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<CatalogItemEntity>)
}
