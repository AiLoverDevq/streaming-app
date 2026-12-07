package com.vesper.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vesper.core.design.components.PosterArtwork
import com.vesper.core.design.components.TvActionButton
import com.vesper.core.design.theme.VesperPalette
import com.vesper.core.model.MediaItem
import com.vesper.core.model.MediaSection
import com.vesper.core.model.ProfileSummary

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onPlaySample: (MediaItem) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showProfilePicker by remember { mutableStateOf(false) }
    var selectedDetails by remember { mutableStateOf<MediaItem?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VesperPalette.Background),
    ) {
        when (val state = uiState) {
            HomeUiState.Loading -> CenterMessage("Preparing your local library…")
            is HomeUiState.Error -> Column(
                modifier = Modifier.align(Alignment.Center).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Text("The local library could not be opened", style = MaterialTheme.typography.titleLarge)
                Text(state.message, color = VesperPalette.TextSecondary)
                TvActionButton(text = "Try again", onClick = viewModel::retry, primary = true)
            }
            is HomeUiState.Content -> HomeContent(
                feed = state.feed,
                selectedProfile = state.profiles.firstOrNull { it.id == state.selectedProfileId }
                    ?: state.profiles.first(),
                onOpenProfiles = { showProfilePicker = true },
                onPlaySample = onPlaySample,
                onOpenDetails = { selectedDetails = it },
            )
        }
    }

    if (showProfilePicker && uiState is HomeUiState.Content) {
        val state = uiState as HomeUiState.Content
        ProfilePickerDialog(
            profiles = state.profiles,
            selectedProfileId = state.selectedProfileId,
            onSelect = { profile ->
                viewModel.selectProfile(profile.id)
                showProfilePicker = false
            },
            onDismiss = { showProfilePicker = false },
        )
    }

    selectedDetails?.let { item ->
        MediaDetailsDialog(
            item = item,
            onFavorite = {
                viewModel.setFavorite(item.id, !item.isFavorite)
                selectedDetails = item.copy(isFavorite = !item.isFavorite)
            },
            onDismiss = { selectedDetails = null },
        )
    }
}

@Composable
private fun HomeContent(
    feed: com.vesper.core.model.HomeFeed,
    selectedProfile: ProfileSummary,
    onOpenProfiles: () -> Unit,
    onPlaySample: (MediaItem) -> Unit,
    onOpenDetails: (MediaItem) -> Unit,
) {
    val playFocusRequester = remember { FocusRequester() }
    val configuration = LocalConfiguration.current
    val heroHeight = (configuration.screenHeightDp.dp * 0.46f).coerceIn(292.dp, 382.dp)
    val cardWidth = if (configuration.screenWidthDp >= 1400) 184.dp else 166.dp

    LaunchedEffect(feed.featured.id) {
        withFrameNanos { }
        playFocusRequester.requestFocus()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 64.dp, end = 64.dp, top = 28.dp, bottom = 52.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        item(key = "header") {
            HomeHeader(profile = selectedProfile, onOpenProfiles = onOpenProfiles)
        }
        item(key = "featured") {
            FeatureSpotlight(
                item = feed.featured,
                height = heroHeight,
                playFocusRequester = playFocusRequester,
                onPlay = { onPlaySample(feed.featured) },
                onDetails = { onOpenDetails(feed.featured) },
            )
        }
        items(items = feed.sections, key = { it.id }) { section ->
            MediaCarousel(
                section = section,
                cardWidth = cardWidth,
                onItemClick = onOpenDetails,
            )
        }
    }
}

@Composable
private fun HomeHeader(
    profile: ProfileSummary,
    onOpenProfiles: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(54.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VesperBrand()
        Spacer(Modifier.weight(1f))
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("HOME", style = MaterialTheme.typography.labelLarge, color = VesperPalette.TextPrimary)
            Text("MOVIES", style = MaterialTheme.typography.labelLarge, color = VesperPalette.TextSecondary)
            Text("SERIES", style = MaterialTheme.typography.labelLarge, color = VesperPalette.TextSecondary)
        }
        Spacer(Modifier.width(34.dp))
        TvActionButton(
            text = "${profile.displayName}  ·  Profile",
            onClick = onOpenProfiles,
            primary = false,
        )
    }
}

@Composable
private fun VesperBrand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFB6F1E0), Color(0xFF3C8D8B)))),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(23.dp)) {
                val center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.5f)
                drawCircle(Color(0xFF09201E), radius = size.minDimension * 0.42f, center = center, style = Stroke(width = size.minDimension * 0.11f))
                drawCircle(Color(0xFF09201E), radius = size.minDimension * 0.09f, center = center)
            }
        }
        Text(
            text = "VESPER",
            style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.6.sp, fontWeight = FontWeight.SemiBold),
            color = VesperPalette.TextPrimary,
        )
    }
}

@Composable
private fun FeatureSpotlight(
    item: MediaItem,
    height: androidx.compose.ui.unit.Dp,
    playFocusRequester: FocusRequester,
    onPlay: () -> Unit,
    onDetails: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(26.dp)),
    ) {
        PosterArtwork(
            style = item.artworkStyle,
            modifier = Modifier.fillMaxSize(),
            cornerRadius = 26.dp,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xF5080B10),
                        0.42f to Color(0xD9080B10),
                        0.72f to Color(0x5A080B10),
                        1f to Color(0x08080B10),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0f to Color(0x12000000), 0.62f to Color.Transparent, 1f to Color(0x55000000))),
        )
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.73f)
                .padding(start = 38.dp, top = 28.dp, bottom = 26.dp, end = 10.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "VESPER ORIGINAL  ·  FEATURED",
                style = MaterialTheme.typography.labelSmall,
                color = VesperPalette.Accent,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp, lineHeight = 46.sp),
                color = VesperPalette.TextPrimary,
                maxLines = 2,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = item.synopsis,
                style = MaterialTheme.typography.bodyMedium,
                color = VesperPalette.TextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "${item.year}  ·  ${item.genre}  ·  ${item.maturityRating}",
                style = MaterialTheme.typography.labelSmall,
                color = VesperPalette.TextPrimary.copy(alpha = 0.86f),
            )
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TvActionButton(
                    text = "Play local sample",
                    onClick = onPlay,
                    primary = true,
                    focusRequester = playFocusRequester,
                )
                TvActionButton(text = "About", onClick = onDetails)
            }
        }
        Text(
            text = "A VESPER COLLECTION",
            modifier = Modifier.align(Alignment.BottomEnd).padding(horizontal = 24.dp, vertical = 20.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xBFFFFFFF),
        )
    }
}

@Composable
private fun MediaCarousel(
    section: MediaSection,
    cardWidth: androidx.compose.ui.unit.Dp,
    onItemClick: (MediaItem) -> Unit,
) {
    Column {
        Text(
            text = section.title,
            style = MaterialTheme.typography.titleLarge,
            color = VesperPalette.TextPrimary,
            modifier = Modifier.padding(start = 2.dp, bottom = 2.dp),
        )
        LazyRow(
            state = rememberLazyListState(),
            modifier = Modifier.fillMaxWidth().focusGroup(),
            contentPadding = PaddingValues(start = 2.dp, end = 18.dp, top = 10.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(items = section.items, key = { it.id }) { item ->
                PosterCard(
                    item = item,
                    width = cardWidth,
                    onClick = { onItemClick(item) },
                )
            }
        }
    }
}

@Composable
private fun PosterCard(
    item: MediaItem,
    width: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val requester = remember(item.id) { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .width(width)
            .height(238.dp)
            .onFocusChanged { state -> focused = state.isFocused }
            .focusRequester(requester)
            .clickable(role = Role.Button, onClick = onClick)
            .clip(shape)
            .border(
                width = if (focused) 3.dp else 1.dp,
                color = if (focused) VesperPalette.Focus else Color(0xFF34414C),
                shape = shape,
            )
            .background(if (focused) VesperPalette.SurfaceRaised else Color.Transparent),
    ) {
        PosterArtwork(item.artworkStyle, modifier = Modifier.fillMaxSize(), cornerRadius = 18.dp)
        Column(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                color = VesperPalette.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${item.year}  ·  ${item.genre}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.35.sp),
                color = VesperPalette.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            item.progressFraction?.let { progress ->
                Box(
                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(Color(0x668B959F)),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(progress).height(3.dp).background(VesperPalette.Accent),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfilePickerDialog(
    profiles: List<ProfileSummary>,
    selectedProfileId: String,
    onSelect: (ProfileSummary) -> Unit,
    onDismiss: () -> Unit,
) {
    val firstFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        firstFocusRequester.requestFocus()
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = VesperPalette.Surface,
            border = BorderStroke(1.dp, VesperPalette.Divider),
        ) {
            Column(
                modifier = Modifier.widthIn(min = 360.dp, max = 480.dp).padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Who is watching?", style = MaterialTheme.typography.headlineLarge)
                Text("Profiles are stored locally on this device.", color = VesperPalette.TextSecondary)
                Spacer(Modifier.height(4.dp))
                profiles.forEachIndexed { index, profile ->
                    TvActionButton(
                        text = if (profile.isKidsProfile) "${profile.displayName}  ·  Kids" else profile.displayName,
                        onClick = { onSelect(profile) },
                        modifier = Modifier.fillMaxWidth(),
                        primary = profile.id == selectedProfileId,
                        focusRequester = if (index == 0) firstFocusRequester else null,
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaDetailsDialog(
    item: MediaItem,
    onFavorite: () -> Unit,
    onDismiss: () -> Unit,
) {
    val closeFocusRequester = remember { FocusRequester() }
    LaunchedEffect(item.id) {
        withFrameNanos { }
        closeFocusRequester.requestFocus()
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = VesperPalette.Surface,
            border = BorderStroke(1.dp, VesperPalette.Divider),
        ) {
            Row(
                modifier = Modifier.widthIn(min = 560.dp, max = 760.dp).padding(28.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PosterArtwork(
                    style = item.artworkStyle,
                    modifier = Modifier.width(142.dp).height(202.dp),
                    cornerRadius = 16.dp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(item.title, style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "${item.year}  ·  ${item.genre}  ·  ${item.maturityRating}",
                        style = MaterialTheme.typography.labelLarge,
                        color = VesperPalette.Accent,
                    )
                    Text(item.synopsis, color = VesperPalette.TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Fictional browse-only artwork. The featured local sample is the only playable media in this foundation.",
                        color = VesperPalette.TextSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 4.dp)) {
                        TvActionButton(
                            text = if (item.isFavorite) "Remove favorite" else "Add to favorites",
                            onClick = onFavorite,
                        )
                        TvActionButton(
                            text = "Close",
                            onClick = onDismiss,
                            primary = true,
                            focusRequester = closeFocusRequester,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxScope.CenterMessage(message: String) {
    Text(
        text = message,
        modifier = Modifier.align(Alignment.Center),
        color = VesperPalette.TextSecondary,
        style = MaterialTheme.typography.titleMedium,
    )
}
