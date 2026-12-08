package com.vesper.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vesper.core.model.HomeFeed
import com.vesper.core.model.LocalLibraryRepository
import com.vesper.core.model.ProfileSummary
import com.vesper.core.model.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val feed: HomeFeed,
        val selectedProfileId: String,
        val profiles: List<ProfileSummary>,
    ) : HomeUiState

    data class Error(val message: String) : HomeUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val library: LocalLibraryRepository,
    private val preferences: UserPreferencesRepository,
) : ViewModel() {
    private val refreshSignal = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = combine(
        preferences.selectedProfileId,
        refreshSignal,
    ) { profileId, _ -> profileId }
        .flatMapLatest { profileId ->
            library.observeHomeFeed(profileId)
                .map<HomeFeed, HomeUiState> { feed ->
                    HomeUiState.Content(
                        feed = feed,
                        selectedProfileId = profileId,
                        profiles = DEMO_PROFILES,
                    )
                }
                .catch { error ->
                    emit(HomeUiState.Error(error.message ?: "The local library could not be loaded."))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), HomeUiState.Loading)

    fun selectProfile(profileId: String) {
        if (DEMO_PROFILES.none { it.id == profileId }) return
        viewModelScope.launch { preferences.setSelectedProfileId(profileId) }
    }

    fun setFavorite(mediaId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            val profileId = preferences.selectedProfileId.first()
            library.setFavorite(profileId, mediaId, isFavorite)
        }
    }

    fun retry() {
        refreshSignal.update { it + 1 }
    }

    companion object {
        val DEMO_PROFILES = listOf(
            ProfileSummary(id = "maya", displayName = "Maya", avatarSeed = 1),
            ProfileSummary(id = "leo", displayName = "Leo", avatarSeed = 2),
            ProfileSummary(id = "junior", displayName = "Junior", avatarSeed = 3, isKidsProfile = true),
        )
    }
}

class HomeViewModelFactory(
    private val library: LocalLibraryRepository,
    private val preferences: UserPreferencesRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(HomeViewModel::class.java))
        return HomeViewModel(library, preferences) as T
    }
}
