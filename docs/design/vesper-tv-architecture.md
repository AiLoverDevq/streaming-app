# Vesper TV visual system — proposed architecture

## Verified current system

- Single-activity Android TV app using Jetpack Compose.
- Home and player are separate feature modules.
- core-design currently exposes a Material 3-backed VesperTheme and TvActionButton.
- HomeViewModel and PlayerViewModel already own the state and persistence/playback contracts.
- Room, DataStore, and Media3 are independent of the visual design and should remain untouched.

## Proposed component architecture

- C-01 VesperTheme: custom tokens and typography; no Material 3 theme or widgets.
- C-02 VesperText: consistent title, section, body, metadata, and button text styles.
- C-03 VesperAction: custom focus-aware D-pad action, built on Compose Foundation.
- C-04 VesperNavigation: only real destinations, with current destination clearly indicated.
- C-05 VesperHero: selected title art, title, factual metadata, synopsis, and actions.
- C-06 VesperRail: lazy horizontal shelf with stable item keys.
- C-07 VesperPoster: custom artwork/card, title metadata, local focus state.
- C-08 VesperDialog: profile, details, audio/subtitle selection.
- C-09 VesperPlayerControls: playback state, seek line, and remote-operable actions.

## State and event flow

HomeScreen collects HomeViewModel.uiState. D-pad focus is local presentation state and does not trigger database work. User actions call existing ViewModel/repository methods. PlayerScreen continues to call PlayerViewModel and Media3. Visual components never access Room or the player engine directly.

## Dependency policy

Use Compose UI + Foundation for custom layout, text, focus, drawing, and interaction. Keep AndroidX Activity BackHandler and Media3. Remove Material 3 imports and Gradle dependencies only after replacing every use in app-tv, feature-home, feature-player, and core-design. Avoid adding another UI framework.

## Failure and performance behavior

- Preserve loading, error/retry, empty, selected-profile, title-details, playback-buffering, playback-error, and no-track states.
- Use LazyRow/LazyColumn with stable keys.
- Animate only the focused item; avoid per-frame whole-screen recomposition.
- No remote image requests or blur-heavy surfaces in this phase.
- Preserve Back and D-pad focus restoration.
