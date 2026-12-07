# Android TV emulator and remote validation

## Requirements

- JDK 17 and Gradle 8.11.1.
- Android SDK platform 35, build-tools 35.0.0, platform-tools, emulator, and an Android TV API 35 system image.
- A compatible host accelerator (KVM on Linux) for a practical x86_64 emulator run. Software rendering without KVM may be very slow.

Create a TV 1080p/API 35 device in Android Studio Device Manager. Build, unit-test, and lint first using [`BUILD_AND_DELIVERY.md`](BUILD_AND_DELIVERY.md). If running the connected instrumentation test, keep exactly one authorized test device attached so the result can be attributed correctly. If using the command line and the TV image is listed by `sdkmanager`, the usual package is:

```bash
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0" "emulator" "system-images;android-35;android-tv;x86_64"
avdmanager create avd -n Vesper_TV_API_35 -k "system-images;android-35;android-tv;x86_64" -d tv_1080p
```

If your SDK uses another TV image package/device definition, select the equivalent Android TV API 35 image in Device Manager. With KVM, boot normally:

```bash
emulator -avd Vesper_TV_API_35 -no-snapshot -gpu auto
```

If KVM is unavailable, first try Android Studio's software-rendered AVD. On emulator builds supporting it, this can be attempted from a terminal (expect slow startup and frame rate):

```bash
emulator -avd Vesper_TV_API_35 -no-snapshot -accel off -gpu swiftshader_indirect
```

This is a fallback, not a guarantee; if the installed emulator cannot boot without acceleration, use a host with KVM or a physical Android TV device.

## Build, install, launch

```bash
./gradlew :app-tv:assembleDebug
adb devices
adb install -r app-tv/build/outputs/apk/debug/app-tv-debug.apk
adb shell am start -n com.vesper.app.tv/.MainActivity
```

Confirm the launcher opens **Vesper**, initially focuses **Play local sample**, shows the focused action/card outline, and renders the first carousel without network access.

## D-pad and playback sequence

The first home focus target is **Play local sample**. Use these ADB key events (or a TV remote):

```bash
adb shell input keyevent KEYCODE_DPAD_RIGHT   # move to About
adb shell input keyevent KEYCODE_DPAD_LEFT    # return to Play local sample
adb shell input keyevent KEYCODE_DPAD_DOWN    # enter the first poster row
adb shell input keyevent KEYCODE_DPAD_RIGHT   # move through poster cards
adb shell input keyevent KEYCODE_DPAD_CENTER  # open a card's detail dialog
adb shell input keyevent KEYCODE_BACK         # dismiss the dialog
```

To validate playback and focus/Back restoration:

```bash
adb shell input keyevent KEYCODE_DPAD_UP      # move back toward the featured action as needed
adb shell input keyevent KEYCODE_DPAD_CENTER  # start the local sample when Play is focused
adb shell input keyevent KEYCODE_DPAD_RIGHT   # seek/control navigation
adb shell input keyevent KEYCODE_DPAD_CENTER  # activate the focused control
adb shell input keyevent KEYCODE_BACK         # pause/save and return home
```

The player exposes a seek slider (left/right seeks by ten seconds), ±10-second buttons, Audio, and Subtitles. The bundled generated WAV has only a default audio track and no subtitles; chooser messages should say so rather than implying missing functionality.

## Capture and inspect real screenshots

Capture screenshots only from the running emulator/device; do not substitute a design mock for this validation:

```bash
mkdir -p artifacts/emulator
adb exec-out screencap -p > artifacts/emulator/home.png
# Navigate to the player, then:
adb exec-out screencap -p > artifacts/emulator/player.png
```

Inspect the actual files at 720p and 1080p. Check safe margins, title wrapping, poster visibility, focus contrast, clipped controls, and whether the hero and at least one shelf are visible at initial scroll position. Keep captures outside source control unless they are intentionally approved project artifacts.

## Automated validation

```bash
./gradlew :core-model:test :app-tv:testDebugUnitTest
./gradlew :app-tv:lintDebug
./gradlew :app-tv:connectedDebugAndroidTest
```

`HomeRemoteNavigationTest` checks initial focus, D-pad right/left movement between the two featured actions, Enter/Select to open the generated sample player, and visible player metadata. The instrumentation test requires a booted Android emulator/device.
