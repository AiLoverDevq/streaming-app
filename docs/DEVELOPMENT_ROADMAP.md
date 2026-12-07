# Development roadmap

## Phase 0 — Android TV foundation (implemented in this branch)

- Establish real Gradle module boundaries for the TV app, shared models/design, persistence, player, and home/player features.
- Build the fictional local home shelf and original lightweight poster artwork.
- Add remote-first focus behavior, saved carousel position, profile preference, local favorites, and database-backed playback progress.
- Play generated local WAV test media through Media3; expose seek, track-selection, state, and resume foundations.
- Define safe extension metadata and future cloud-sync contracts without executing provider code or configuring a backend.
- Provide local build/artifact tooling and a metadata-verified, data-preserving Termux/ADB updater. The workspace build and TV validation outcomes remain host-dependent and are not claimed unless run.

**Validation still required on a machine with Android tooling:** compile, lint, unit/instrumentation tests, install/run an Android TV AVD, exercise physical/ADB D-pad and Back, and capture screenshots. The current workspace has no usable JDK, SDK, emulator, or ADB; the required Gradle/Android dependency hosts are also outside its outbound allowlist. No successful Android build or emulator result is claimed.

## Phase 1 — TV quality and real authorized media

- Run the connected UI test on API 35 TV and check focus order, 720p/1080p layouts, overscan, Back behavior, and restoration after process recreation.
- Add an explicitly licensed/generated video sample and test the `PlayerView` path, audio/subtitle selection, seek, buffering/error states, and progress recovery.
- Add accessibility labels, localization (including Brazilian Portuguese), larger-font behavior, and measured performance checks on a low-memory TV device.
- Add Room migrations, schema export/versioning, repository tests, and robust recovery when local storage is upgraded.

## Phase 2 — Authorized provider integration (future SmartServerEngine design)

- **Future-only:** `SmartServerEngine` is a design-stage name for a possible authorized-provider integration boundary. It is not implemented in Phase 0 and must not be introduced as a stub, downloader, or arbitrary plugin runtime now.
- First agree on a documented, lawful provider contract and metadata model; obtain any required provider authorization before adding network access.
- Add `core-network` and a typed provider client only when a real authorized HTTP use case exists; use timeouts, explicit errors, and security review.
- Keep provider manifests declarative and permission-scoped. Require trusted signatures/review; do not support arbitrary JAR/DEX/plugin execution or unauthorized sources.

## Phase 3 — Profiles and cloud sync

- Choose an authorized backend and authentication model only after product/security review.
- Implement `CloudSyncDataSource` with conflict resolution, pagination, retry/backoff, data deletion, and user consent.
- Synchronize profiles, favorites, watch history, and playback progress; keep local-first behavior when offline.
- Defer payment processing and subscriptions to a separate reviewed product phase.

## Phase 4 — Shared phone experience

- Add a phone application only when requirements are defined. Reuse `core-model`, persistence contracts, player, and design tokens where appropriate.
- Add phone-specific navigation and responsive layouts without compromising the TV remote experience.
