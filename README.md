# Vesper — Android TV streaming foundation

Vesper is an original, local-first Android TV application foundation with a dark, premium Compose interface. The first screen uses fictional browse-only placeholder cards and a generated, bundled audio sample. It does not contain a third-party catalog, streaming links, accounts, payments, or network access.

## What is implemented

- Android TV launcher entry point, landscape/full-screen activity, TV banner, and touchscreen-optional manifest features.
- Compose home screen with a featured local sample, horizontal carousels, original Canvas artwork, focus rings, animated focus scale, profile selection, favorites, and saved focus/row position when returning from playback.
- D-pad/Enter navigation semantics and a Compose instrumentation test for focus movement, sample selection, and Back restoration.
- Media3 playback engine for the bundled generated WAV sample, playback state, seeking, audio/subtitle track selection APIs, optional video surface, and persisted resume position.
- Room-backed local catalog, favorites, playback progress, and metadata-only extension registry; DataStore-backed selected profile.
- Pure Kotlin model module with cloud-sync contracts and declarative extension metadata. No downloaded code is executed.

The poster cards are intentionally fictional browse-only concepts. Only **Signals from the North** is playable, and it plays generated local test audio.

## Modules

| Module | Responsibility |
| --- | --- |
| `app-tv` | Android TV application, manifest, manual dependency composition, and route selection |
| `core-model` | Platform-independent models, repository contracts, extension metadata, and cloud-sync interfaces |
| `core-design` | Dark theme, focus-aware TV action button, and low-cost original poster artwork |
| `core-database` | Room entities/DAOs, local catalog and progress/favorites repository, DataStore preferences, extension metadata registry |
| `core-player` | Media3 playback engine and state/track-selection contracts |
| `feature-home` | Home MVVM state, profile picker, featured content, browse-only cards, and favorites UI |
| `feature-player` | Playback MVVM state, seek/transport/track controls, and optional Media3 video surface |

There is no empty networking, phone, catalog, or payment module. Add those only when there is a real provider or use case to support.

## Build prerequisites and commands

- JDK 17.
- Android SDK platform 35 and build-tools 35.0.0.
- The included Gradle wrapper pins Gradle 8.11.1 (the version required by Android Gradle Plugin 8.9.2); a separate system Gradle installation is not needed.
- Android Studio is recommended for SDK management and TV AVD creation.

For a complete local build, dependency report, available unit tests, and Android Lint across all Android modules, use the workspace helper from a clean committed tree on the assigned development branch:

```bash
source scripts/android-env.sh
./scripts/build-tv.sh
```

Equivalent direct Gradle commands are documented in [`docs/BUILD_AND_DELIVERY.md`](docs/BUILD_AND_DELIVERY.md). `:app-tv:lintDebug` runs app lint only; the helper also runs lint on each Android library module. Android Lint is the configured static-analysis tool; Detekt/ktlint are not configured.

The app's debug APK is written to:

```text
app-tv/build/outputs/apk/debug/app-tv-debug.apk
```

The first build needs normal developer-network access to download Gradle from `services.gradle.org` and Android Gradle Plugin/AndroidX dependencies from Google Maven and Maven Central.

## Android TV emulator

Create an Android TV AVD in Android Studio Device Manager (TV 1080p, API 35, x86_64 image where host acceleration is available). Start it, then install and launch:

```bash
adb install -r app-tv/build/outputs/apk/debug/app-tv-debug.apk
adb shell am start -n com.vesper.app.tv/.MainActivity
```

Exercise remote input and save a real emulator screenshot:

```bash
adb shell input keyevent KEYCODE_DPAD_RIGHT
adb shell input keyevent KEYCODE_DPAD_LEFT
adb shell input keyevent KEYCODE_DPAD_DOWN
adb shell input keyevent KEYCODE_DPAD_CENTER
adb shell input keyevent KEYCODE_BACK
mkdir -p artifacts/emulator
adb exec-out screencap -p > artifacts/emulator/home.png
```

Run the instrumentation smoke test on the connected TV emulator:

```bash
./gradlew :app-tv:connectedDebugAndroidTest
```

Detailed setup, input sequences, focus checks, and software-rendering caveats are in [`docs/EMULATOR_TESTING.md`](docs/EMULATOR_TESTING.md). Architecture and follow-up work are in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) and [`docs/DEVELOPMENT_ROADMAP.md`](docs/DEVELOPMENT_ROADMAP.md).

## Build artifacts and updates

After a real successful build, [`scripts/build-tv.sh`](scripts/build-tv.sh) generates the verified debug APK and `build-info.json` under `releases/tv/`. The `vesper-update` Termux script checks the metadata, APK size/hash/archive/package ID, and successful build/test/lint status before using `adb install -r -t`; it does not uninstall the existing app or clear its data. See [`docs/BUILD_AND_DELIVERY.md`](docs/BUILD_AND_DELIVERY.md) and [`docs/TERMUX_SETUP.md`](docs/TERMUX_SETUP.md) for setup and safe delivery instructions.

## Current sandbox validation

Assessed on 2026-12-07 UTC: this checkout has no JDK, Android SDK, ADB, emulator, or KVM. The wrapper cannot start without Java, and required Gradle/Android dependency hosts are outside this sandbox's outbound allowlist. The Gradle build, unit tests, Android Lint, connected TV tests, and real screenshot capture were not completed. No APK or success metadata is claimed. See [`docs/WORKSPACE_VALIDATION.md`](docs/WORKSPACE_VALIDATION.md) for the observed environment and exact blockers.
