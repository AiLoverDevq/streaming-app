# Vesper TV Home — Product Plan & Engineering Handoff

**Status:** Draft implementation plan; initial UI pass applied, build/test pending
**Source snapshot:** branch arena/f48d0070-streaming-app (local checkout)
**Verified implementation:** Jetpack Compose; feature-home HomeScreen.kt, core-design VesperTheme.kt, PosterArtwork.kt, TvActionButton.kt, and RoomLibraryRepository.kt
**Assumptions:** Android TV remote is the primary input; target is an entry-level Google TV device; no remote artwork service is configured.

## Outcome

A streaming-library home screen that reads as a finished TV product from sofa distance, exposes real actions, keeps the first content rail visible in the initial viewport, and responds to D-pad focus without expensive whole-screen work.

## First-release journey

Launch Vesper → see a clear featured title and the start of the catalog → move with the D-pad through playable/details actions and poster rails → open details or start the local sample → return without losing the user's place.

**Include:** home hero, truthful metadata and actions, profile access, keyed lazy rails, high-contrast focus treatment, compact focus motion, empty/error recovery.
**Exclude:** real streaming catalog integration, remote image CDN, search, category navigation, subscriptions, copied Netflix branding/assets.

## Requirements

| ID | Requirement | Priority | Acceptance check | Owner |
|---|---|---|---|---|
| P-01 | First viewport balances hero and catalog | Must | At TV output, first rail heading and useful poster area appear without scrolling | Assistant implementation |
| P-02 | All visible controls are truthful and actionable | Must | No decorative fake category tabs; Play sample and Details invoke their real callbacks | Assistant implementation |
| P-03 | D-pad focus is unmistakable | Must | Focus ring remains visible; movement works across hero actions and lazy rails | Assistant implementation |
| P-04 | Focus transitions stay lightweight | Must | Only focused poster animates; lists retain stable keys and lazy rendering | Assistant implementation |
| P-05 | Content states remain understandable | Should | Loading, error/retry, profile and details remain usable | Assistant implementation |

## Proposed design direction

Keep Vesper's existing deep-night palette and mint accent. Use a more compact cinematic hero, actual title/tagline/metadata from the selected item, a simple brand/profile header, separated content rails, a full-width resume panel when Continue watching contains a single item, readable poster captions, and one short focus-scale treatment on the focused poster. The reference is the hierarchy and remote-first behavior of premium streaming apps, not their logos, artwork, or copied layouts.

## Components and flow

- C-01 HomeScreen: observes HomeViewModel.uiState and owns dialog state.
- C-02 HomeContent: lays out header, featured item and keyed lazy rails.
- C-03 FeatureSpotlight: shows actual media title/tagline/metadata and sample/details actions.
- C-04 MediaCarousel / PosterCard: virtualized rail with stable item keys and local focus state.
- C-07 ContinueWatchingFeature: full-width resume panel for a single in-progress item, avoiding an isolated poster and mostly empty rail.
- C-05 Design system: Vesper palette, typography, poster artwork and remote-friendly action buttons.
- C-06 RoomLibraryRepository: supplies the bundled local catalog and continue-watching state.

HomeScreen collects state → HomeViewModel observes the repository → RoomLibraryRepository builds a profile-specific HomeFeed → Compose renders hero and lazy rails. Focus changes stay inside the focused card rather than changing repository or screen-level state.

## Delivery tasks and tests

| Requirement | Component | Task | Test |
|---|---|---|---|
| P-01 | C-02/C-03/C-07 | W-01 Tune hero/rail proportions and render a single resume item as a full-width panel | T-01 TV screenshots at launch |
| P-02 | C-02/C-03 | W-02 Remove non-interactive nav labels and correct hero copy | T-02 D-pad + action callback checks |
| P-03 | C-04/C-05 | W-03 Preserve high-contrast focus ring and add restrained local focus motion | T-03 Navigate right/down/left/up and inspect screenshots |
| P-04 | C-02/C-04 | W-04 Keep stable lazy keys and local focus-only animation | T-04 Inspect frame pacing on physical TV |
| P-05 | C-01/C-06 | W-05 Verify loading/error/profile/details and progress rails | T-05 Exercise retry, profile, details, Back |

## Risks and evidence gaps

- The bundled catalog currently uses original Canvas artwork rather than licensed photographic poster assets; a real image catalog is a separate content/integration task.
- A successful Gradle build is not proof of smoothness on the physical TV. Capture and D-pad tests on the actual device remain required.
- The emulator workflow validates install/navigation but cannot substitute for refresh-rate and input-latency checks on the TV.

## Release gate

Build :app-tv:assembleDebug; install only that verified APK; capture home and D-pad states; inspect logs for crashes; confirm profile/details/back behavior; then compare focus responsiveness on the physical TV. Keep changes on arena/f48d0070-streaming-app until reviewed.
