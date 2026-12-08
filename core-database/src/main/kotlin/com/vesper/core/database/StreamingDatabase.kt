package com.vesper.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.vesper.core.database.dao.CatalogItemDao
import com.vesper.core.database.dao.FavoriteDao
import com.vesper.core.database.dao.InstalledExtensionDao
import com.vesper.core.database.dao.WatchProgressDao
import com.vesper.core.database.entity.CatalogItemEntity
import com.vesper.core.database.entity.FavoriteEntity
import com.vesper.core.database.entity.InstalledExtensionEntity
import com.vesper.core.database.entity.WatchProgressEntity

@Database(
    entities = [
        CatalogItemEntity::class,
        WatchProgressEntity::class,
        FavoriteEntity::class,
        InstalledExtensionEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class StreamingDatabase : RoomDatabase() {
    abstract fun catalogItemDao(): CatalogItemDao
    abstract fun watchProgressDao(): WatchProgressDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun installedExtensionDao(): InstalledExtensionDao

    companion object {
        @Volatile
        private var instance: StreamingDatabase? = null

        fun get(context: Context): StreamingDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                StreamingDatabase::class.java,
                "vesper-local.db",
            ).build().also { instance = it }
        }
    }
}
