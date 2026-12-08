# Vesper TV — Complete visual replacement brief

**Status:** Proposed implementation brief
**Surface:** Android TV home + playback experience
**Visual authority:** User's explicit direction: premium Netflix-inspired TV browsing, but an original Vesper identity.
**Reference image:** docs/design/references/netflix-tv-home-reference.jpg

## Reference analysis

The downloaded 2025 Netflix TV screenshot demonstrates:
- A dark, low-chrome canvas that makes key art carry the hierarchy.
- A compact top navigation line with clearly selected destination.
- A large featured content area with title, metadata, and short description close to the artwork.
- Horizontal content rails with larger, readable artwork and clear section titles.
- Focus/selection states that communicate where the remote is acting.
- Enough spacing to distinguish navigation, featured content, and shelves without card-on-card clutter.

The screenshot is a reference for information hierarchy and remote-first behavior only. Vesper must not reproduce Netflix's wordmark, red N, titles, show artwork, exact iconography, or pixel-identical layout.

## Proposed Vesper visual world

- **Mode:** Operate / Experience hybrid. Users browse and choose content from a couch, using a remote.
- **Canvas:** Near-black cinematic background, with subtle title-derived atmospheric color only where inexpensive.
- **Brand:** A distinct Vesper wordmark treatment and a restrained warm-coral accent, not Netflix red branding.
- **Navigation:** Compact top rail: Vesper brand at left; Home, Films, Series, My List, Search as actual routes only when implemented; profile at right. For this phase, only destinations backed by current functionality are interactive.
- **Hero:** Wide cinematic 16:9 composition; title and metadata in a strong left-side text zone; primary action and secondary details action with custom silhouettes and explicit focus.
- **Rails:** Wide horizontal shelves with photographic-style original artwork where assets exist; otherwise premium original generated cover art. Cards use a consistent aspect ratio, clear title, restrained metadata, and focus expansion without layout jumps.
- **Focus:** High-contrast double treatment (bright outline + subtle scale/lift), no focus-dependent global scroll jumps. D-pad paths are explicit and tested.
- **Playback:** Full-screen visual surface with restrained transport controls, clear progress line, and custom TV controls; preserve current playback contract.
- **Typography:** Distinct display face and highly legible UI face, locally bundled where licensing permits; avoid default Material typography as a design identity.
- **Motion:** Short, bounded focus transitions; hero changes crossfade; no expensive blur on low-end hardware.
- **States:** Loading skeleton, honest empty library, retryable error, selected profile, title details, and player states.

## Rebuild scope

1. Replace core-design theme, palette, typography, focus-aware button, and poster-card primitives.
2. Rebuild feature-home composition, header/navigation, hero, shelves, profile picker, details, and focus traversal.
3. Rebuild feature-player controls and track chooser using custom Compose Foundation primitives, preserving Media3 behavior.
4. Remove Material 3 UI dependency from the app and feature/design modules after all imports are replaced.
5. Keep Room, DataStore, view models, model contracts, and Media3 engine intact.

## Acceptance checks

- No androidx.compose.material3 imports or dependencies remain in app/design/home/player UI modules.
- First screen at 1920×1080 shows navigation, hero title/actions, and first shelf heading/artwork without the current empty-space problem.
- D-pad traversal reaches all visible interactive controls; focus never disappears or scrolls the hero away unexpectedly.
- Back returns to the home navigation context and restores browse position.
- Profile, details, favorite, playback, seek, audio/subtitle selection, loading/error/empty states still work.
- Build and tests pass; capture and inspect one full home screenshot and one batched set of D-pad states on a real TV or TV emulator.
- Physical TCL TV test is only claimed after ADB is online and screenshots are inspected.

## Implementation guardrails

- Do not alter local database schema or playback contracts for a visual-only task.
- Do not add nonfunctional categories, fake search, or invented streaming availability.
- Do not ship Netflix logos, screenshots, title art, or copied assets inside the app.
- Keep all changes on arena/f48d0070-streaming-app.
