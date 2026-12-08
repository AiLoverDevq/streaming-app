# Vesper TV — implementation handoff

## Goal

Replace the entire current generic visual layer with an original Vesper TV experience informed by the downloaded Netflix TV screenshot, while preserving current app behavior and Android TV remote operation.

## Source snapshot

- Branch: arena/f48d0070-streaming-app
- Last observed commit: 85b7699
- Reference: docs/design/references/netflix-tv-home-reference.jpg
- Product record: PRODUCT.md
- Visual brief: docs/design/vesper-tv-visual-redesign-brief.md
- Architecture: docs/design/vesper-tv-architecture.md

## Work packages

| Requirement | Component | Work | Acceptance |
|---|---|---|---|
| P-01 Full visual replacement | C-01/C-02 | Replace theme, typography, palette, and component primitives | No Material 3 imports/dependencies in UI modules |
| P-02 Cinematic home | C-04/C-05/C-06/C-07 | Rebuild navigation, hero, rails, cards | 1080p first viewport has clear hierarchy and no dead space |
| P-03 D-pad usability | C-03/C-04/C-07 | Explicit focus paths, visible selected states, local animation | D-pad traversal works across all visible actions |
| P-04 Dialogs and states | C-08 | Rebuild profile/details/track dialogs and loading/error/empty states | Existing profile/favorite/details behavior remains intact |
| P-05 Player visual redesign | C-09 | Replace Material slider/surfaces/text with custom Foundation controls | Play/pause/seek/audio/subtitle/Back all work |
| P-06 Performance | All UI components | Stable lazy keys, bounded motion, no unnecessary state churn | No startup scroll jump; focus changes remain local |

## Execution sequence

1. Build the new design primitives.
2. Replace home composition and verify D-pad navigation.
3. Replace dialogs and player controls.
4. Remove Material 3 dependency declarations once no imports remain.
5. Run Gradle build, unit/instrumentation tests, and lint where available.
6. Capture a real TV screenshot and a D-pad state set; inspect once, batch fixes, and perform one confirmation capture.

## Guardrails

- Do not change Room schema, repository contracts, or Media3 engine for visual-only work.
- Do not invent real catalog content, search, or streaming functionality.
- Do not embed the Netflix reference image or any Netflix marks/assets into Vesper.
- Keep changes on arena/f48d0070-streaming-app.
- Do not install or uninstall an APK on the physical TV until a verified build artifact exists and backup/install steps are confirmed.
