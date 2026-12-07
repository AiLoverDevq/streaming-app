package com.vesper.app.tv

import android.app.Application
import android.content.Context
import com.vesper.core.database.StreamingDatabase
import com.vesper.core.database.preferences.DataStoreUserPreferencesRepository
import com.vesper.core.database.repository.RoomExtensionRegistry
import com.vesper.core.database.repository.RoomLibraryRepository
import com.vesper.core.model.ExtensionRegistry
import com.vesper.core.model.LocalLibraryRepository
import com.vesper.core.model.UserPreferencesRepository
import com.vesper.core.player.Media3PlaybackEngine
import com.vesper.core.player.PlaybackEngine

class VesperApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Small manual composition root; Hilt is intentionally unnecessary for this single-activity app. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database by lazy { StreamingDatabase.get(appContext) }

    val library: LocalLibraryRepository by lazy { RoomLibraryRepository(database) }
    val preferences: UserPreferencesRepository by lazy { DataStoreUserPreferencesRepository(appContext) }
    val extensionRegistry: ExtensionRegistry by lazy {
        RoomExtensionRegistry(database.installedExtensionDao())
    }
    val playbackEngine: PlaybackEngine by lazy { Media3PlaybackEngine(appContext) }
}
