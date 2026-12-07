# Architecture

## Dependency direction

```text
app-tv
├── feature-home ───────┐
├── feature-player ─────┤
├── core-database ──────┤── core-model
├── core-player ────────┤
└── core-design ────────┘
```

`core-model` is a Kotlin/JVM module and contains no Android APIs. Android-specific persistence and Media3 code live in separate modules. Features depend on contracts and UI primitives, while `app-tv` is the small composition root. Dependencies are created manually in `AppContainer`; Hilt was not added because this single-activity foundation does not benefit from another runtime/plugin layer yet.

## TV application and focus

- `MainActivity` is the Leanback/launcher entry point and applies a full-screen TV window.
- `VesperApp` routes between the home and player screens without adding a navigation dependency. A `SaveableStateHolder` retains the home carousel scroll state while the player is open.
- The home screen requests initial focus on the featured **Play local sample** action. Poster cards use explicit focus rings and a short scale animation; the focused card ID is saveable and requested again after returning from playback.
- Carousel rows are focus groups, cards and actions expose standard clickable semantics (including Enter/Select), and the player uses `BackHandler` plus a visible Back action. No touchscreen gestures are required.
- Profiles are local demo profiles only. The selected profile ID is saved in DataStore; there is no account sign-in.

## Local data

Room stores the built-in fictional catalog, per-profile favorites, per-profile playback progress, and installed extension metadata. `RoomLibraryRepository` seeds the catalog exactly once and derives the continue-watching shelf from actual saved progress; it does not pre-fill fake watch history. DataStore stores the selected profile ID.

The catalog is local placeholder metadata. Browse-only cards cannot be mistaken for playable URLs. The only playback request currently resolved by the app is the bundled `sample_audio.wav` asset.

## Playback

`core-player` owns an `ExoPlayer` through the `PlaybackEngine` contract. `Media3PlaybackEngine` uses Android's asset data source only for this phase and exposes a `StateFlow` snapshot. The UI renders generated artwork for audio and has a `PlayerView` surface ready when an authorized video source is later introduced.

The player feature supports transport toggling, ±10-second seeking, a D-pad-operable seek slider, audio and subtitle track selection through Media3 `TrackSelectionParameters`, error/buffering state, and local resume persistence. The generated WAV has one audio track and no subtitles, so the screen truthfully reports that there are no alternate tracks for this test asset. Room saves playback position periodically and on the explicit Back action; completed playback is excluded from Continue watching.

The app manifest deliberately omits `INTERNET`. No foreground playback service, network source, DRM, adaptive streaming, analytics, or background audio policy is configured yet.

## Extension boundary

`ExtensionMetadata` defines validated provider identity, version, compatibility, description, and a finite permission enum. `RoomExtensionRegistry` stores this manifest metadata, enable state, and installation time only. It does **not** download, reflectively load, interpret, or execute code. An eventual provider integration should use an audited, declarative API and explicit review/signature policy rather than arbitrary downloaded code.

## Future SmartServerEngine phase — not implemented

`SmartServerEngine` is a future design-stage name for a provider-integration boundary in roadmap Phase 2, not a class, interface, module, or current runtime service. Work on it must wait until an authorized provider contract and documented access method are approved. Any later design must keep a typed, declarative provider API, explicit permissions/consent, and an audit/review policy; it must not execute arbitrary downloaded JAR/DEX/plugin code or resolve unauthorized sources. No networking permission, endpoint, provider downloader, or engine stub is included in this foundation.

## Cloud synchronization boundary

`CloudSyncDataSource` and sync-record models reserve a transport contract for profiles, favorites, watch history, and playback progress. There is no implementation, endpoint, credential, account system, or payment code. A future backend can be introduced behind this interface without putting HTTP concerns in Compose or the domain model.

## Module boundaries

- `core-model`: media/profile/progress models, repository interfaces, extension metadata, and sync contracts.
- `core-database`: Room schema/DAOs, the local repository, DataStore preferences, and metadata registry.
- `core-design`: palette, typography, focus-aware button, and Canvas-generated artwork (no remote poster fetches or blur).
- `core-player`: Media3 player implementation and playback contracts.
- `feature-home`: `HomeViewModel` plus home/profile/favorite UI.
- `feature-player`: `PlayerViewModel` plus transport, seeking, track chooser, and video-surface UI.
- `app-tv`: TV manifest, Android entry point, dependency composition, and home/player routing.
