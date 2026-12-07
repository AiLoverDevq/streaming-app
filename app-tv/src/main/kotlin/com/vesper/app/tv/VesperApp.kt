package com.vesper.app.tv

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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vesper.core.design.components.TvActionButton
import com.vesper.core.design.theme.VesperPalette
import com.vesper.core.design.theme.VesperTheme
import com.vesper.core.model.ArtworkStyle
import com.vesper.core.player.PlaybackRequest
import com.vesper.feature.home.HomeScreen
import com.vesper.feature.home.HomeViewModel
import com.vesper.feature.home.HomeViewModelFactory
import com.vesper.feature.player.PlayerScreen
import com.vesper.feature.player.PlayerViewModel
import com.vesper.feature.player.PlayerViewModelFactory

private const val ROUTE_HOME = "home"
private const val ROUTE_PLAYER = "player"

@Composable
fun VesperApp(container: AppContainer) {
    var route by rememberSaveable { mutableStateOf(ROUTE_HOME) }
    var selectedMediaId by rememberSaveable { mutableStateOf<String?>(null) }
    val stateHolder = rememberSaveableStateHolder()
    val homeViewModel: HomeViewModel = viewModel(
        factory = remember(container) { HomeViewModelFactory(container.library, container.preferences) },
    )

    VesperTheme {
        when (route) {
            ROUTE_HOME -> stateHolder.SaveableStateProvider(key = ROUTE_HOME) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onPlaySample = { media ->
                        if (media.id == "local-sample") {
                            selectedMediaId = media.id
                            route = ROUTE_PLAYER
                        }
                    },
                )
            }
            ROUTE_PLAYER -> {
                val mediaId = selectedMediaId
                val request = remember(mediaId) { playbackRequestFor(mediaId) }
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
                        onBack = {
                            selectedMediaId = null
                            route = ROUTE_HOME
                        },
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize().background(VesperPalette.Background),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(32.dp),
                        ) {
                            androidx.compose.material3.Text(
                                "No local sample is selected.",
                                color = VesperPalette.TextPrimary,
                            )
                            TvActionButton(
                                text = "Return home",
                                primary = true,
                                onClick = { route = ROUTE_HOME },
                            )
                        }
                    }
                }
            }
            else -> Unit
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
