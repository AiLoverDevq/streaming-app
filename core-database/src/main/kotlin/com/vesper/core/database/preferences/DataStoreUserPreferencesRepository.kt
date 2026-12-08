package com.vesper.core.database.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vesper.core.model.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.vesperPreferencesDataStore by preferencesDataStore(name = "vesper_preferences")

class DataStoreUserPreferencesRepository(context: Context) : UserPreferencesRepository {
    private val dataStore = context.applicationContext.vesperPreferencesDataStore

    override val selectedProfileId: Flow<String> = dataStore.data
        .map { preferences -> preferences[SELECTED_PROFILE_ID] ?: DEFAULT_PROFILE_ID }
        .distinctUntilChanged()

    override suspend fun setSelectedProfileId(profileId: String) {
        require(profileId.isNotBlank()) { "Profile IDs cannot be blank." }
        dataStore.edit { preferences -> preferences[SELECTED_PROFILE_ID] = profileId }
    }

    private companion object {
        val SELECTED_PROFILE_ID = stringPreferencesKey("selected_profile_id")
        const val DEFAULT_PROFILE_ID = "maya"
    }
}
