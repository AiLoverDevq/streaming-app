package com.vesper.app.tv

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vesper.core.design.components.TvActionButton
import com.vesper.core.design.theme.VesperPalette
import com.vesper.core.design.theme.VesperTheme
import com.vesper.core.model.ArtworkStyle
import com.vesper.core.model.HomeFeed
import com.vesper.core.model.MediaItem
import com.vesper.core.player.PlaybackRequest
import com.vesper.feature.home.HomeScreen
import com.vesper.feature.home.HomeUiState
import com.vesper.feature.home.HomeViewModel
import com.vesper.feature.home.HomeViewModelFactory
import com.vesper.feature.home.MediaDetailsScreen
import com.vesper.feature.player.PlayerScreen
import com.vesper.feature.player.PlayerViewModel
import com.vesper.feature.player.PlayerViewModelFactory

@Composable
fun VesperApp(container: AppContainer) {
    var navigation by rememberSaveable(stateSaver = AppNavigationStateSaver) {
        mutableStateOf(AppNavigationState())
    }
    val stateHolder = rememberSaveableStateHolder()
    val homeViewModel: HomeViewModel = viewModel(
        factory = remember(container) { HomeViewModelFactory(container.library, container.preferences) },
    )
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()

    VesperTheme {
        when (val route = navigation.current) {
            AppRoute.Home -> stateHolder.SaveableStateProvider(key = "home") {
                HomeScreen(
                    viewModel = homeViewModel,
                    onPlaySample = { media ->
                        if (playbackRequestFor(media.id) != null) {
                            navigation = navigation.navigate(AppRoute.Player(media.id))
                        }
                    },
                    onOpenDetails = { media, rowId ->
                        navigation = navigation.navigate(
                            AppRoute.Details(
                                mediaId = media.id,
                                originRowId = rowId,
                                originMediaId = media.id,
                            ),
                        )
                    },
                )
            }

            is AppRoute.Details -> {
                val item = homeState.findMedia(route.mediaId)
                if (item == null) {
                    MissingRouteScreen(
                        message = "This title is no longer available in the local library.",
                        onBack = { navigation = navigation.back() },
                    )
                } else {
                    BackHandler { navigation = navigation.back() }
                    MediaDetailsScreen(
                        item = item,
                        playable = playbackRequestFor(item.id) != null,
                        onBack = { navigation = navigation.back() },
                        onPlay = { navigation = navigation.navigate(AppRoute.Player(item.id)) },
                        onFavorite = { homeViewModel.setFavorite(item.id, !item.isFavorite) },
                    )
                }
            }

            is AppRoute.Player -> {
                val request = remember(route.mediaId) { playbackRequestFor(route.mediaId) }
                if (request != null) {
                    val playerViewModel: PlayerViewModel = viewModel(
                        factory = remember(container) {
                            PlayerViewModelFactory(
                                engine = container.playbackEngine,
                                library = container.library,
                                preferences = container.preferences,
                            )
                        },
                    )
                    PlayerScreen(
                        request = request,
                        viewModel = playerViewModel,
                        onBack = { navigation = navigation.back() },
                    )
                } else {
                    MissingRouteScreen(
                        message = "Playback is not available for this title.",
                        onBack = { navigation = navigation.back() },
                    )
                }
            }
        }
    }
}

private fun HomeUiState.findMedia(mediaId: String): MediaItem? = when (this) {
    HomeUiState.Loading -> null
    is HomeUiState.Error -> null
    is HomeUiState.Content -> feed.findMedia(mediaId)
}

private fun HomeFeed.findMedia(mediaId: String): MediaItem? =
    (listOf(featured) + sections.flatMap { it.items }).firstOrNull { it.id == mediaId }

@Composable
private fun MissingRouteScreen(message: String, onBack: () -> Unit) {
    BackHandler { onBack() }
    Box(
        modifier = Modifier.fillMaxSize().background(VesperPalette.Background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp),
        ) {
            androidx.compose.material3.Text(message, color = VesperPalette.TextPrimary)
            TvActionButton(text = "Go back", primary = true, onClick = onBack)
        }
    }
}

internal fun playbackRequestFor(mediaId: String?): PlaybackRequest? = when (mediaId) {
    "local-sample" -> PlaybackRequest(
        mediaId = "local-sample",
        title = "Signals from the North",
        subtitle = "Generated local audio · no network required",
        assetName = "sample_audio.wav",
        artworkStyle = ArtworkStyle.NORTHLIGHT,
    )
    else -> null
}
