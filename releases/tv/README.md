# Android TV build artifacts

`app-debug.apk` and `build-info.json` are generated here only after `scripts/build-tv.sh` completes a real Gradle assemble, the available JVM/Android unit tests, and Android Lint across the Android modules. The APK is ZIP/DEX/package-ID checked and its Android debug signature must verify. No placeholder APK or success metadata is checked in.

The metadata's `commit_sha` identifies the exact clean source commit used for the APK. Commit and push the generated artifacts afterward as a separate artifact commit on the same development branch. The Termux updater validates the metadata, size, SHA-256, APK archive, package ID, recorded test/lint results, and signature status before it invokes `adb install -r -t`.

Debug builds are for development and sideload updates, not Play Store publication. An update uses ordinary `adb install -r` and does not uninstall the existing package or clear its data. Updates still require a compatible signing key and a non-downgrade version code.
