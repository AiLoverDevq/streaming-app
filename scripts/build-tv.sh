#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
# shellcheck source=scripts/android-env.sh
source "$ROOT/scripts/android-env.sh"

EXPECTED_BRANCH="${VESPER_BUILD_BRANCH:-arena/f48d0070-streaming-app}"
CURRENT_BRANCH="$(git branch --show-current)"
if [[ -z "$CURRENT_BRANCH" || "$CURRENT_BRANCH" == "main" || "$CURRENT_BRANCH" != "$EXPECTED_BRANCH" ]]; then
    echo "Refusing build: expected development branch '$EXPECTED_BRANCH', found '${CURRENT_BRANCH:-detached HEAD}'." >&2
    exit 2
fi
if [[ -n "$(git status --porcelain --untracked-files=all)" ]]; then
    echo "Refusing build: commit source/configuration changes first so build-info can identify an exact clean commit." >&2
    git status --short >&2
    exit 2
fi

if [[ ! -x "$JAVA_HOME/bin/java" || ! -x "$JAVA_HOME/bin/javac" ]]; then
    echo "JDK 17 is required. JAVA_HOME currently resolves to '$JAVA_HOME'." >&2
    exit 2
fi
JAVAC_VERSION="$("$JAVA_HOME/bin/javac" -version 2>&1 | awk '{print $2}')"
JAVA_VERSION="$("$JAVA_HOME/bin/java" -version 2>&1 | awk -F '"' '/version/ {print $2; exit}')"
if [[ "$JAVAC_VERSION" != 17.* && "$JAVAC_VERSION" != 17 ]]; then
    echo "Expected JDK 17, found javac $JAVAC_VERSION at $JAVA_HOME." >&2
    exit 2
fi
if [[ "$JAVA_VERSION" != 17.* && "$JAVA_VERSION" != 17 ]]; then
    echo "Expected JDK 17, found java $JAVA_VERSION at $JAVA_HOME." >&2
    exit 2
fi
if [[ ! -f "$ANDROID_HOME/platforms/android-35/android.jar" ]]; then
    echo "Android SDK Platform 35 not found at $ANDROID_HOME/platforms/android-35/android.jar." >&2
    exit 2
fi
if [[ ! -d "$ANDROID_HOME/build-tools/35.0.0" ]]; then
    echo "Android Build Tools 35.0.0 not found under $ANDROID_HOME/build-tools." >&2
    exit 2
fi
if [[ ! -x "$ROOT/gradlew" ]]; then
    echo "Gradle wrapper missing or not executable: $ROOT/gradlew" >&2
    exit 2
fi

SOURCE_COMMIT="$(git rev-parse HEAD)"
CONNECTED_TEST_STATUS="not_run"
EMULATOR_TEST_STATUS="not_run"

printf '%s\n' '=== Resolve and report Android debug dependencies ==='
mkdir -p "$ROOT/build"
./gradlew --console=plain :app-tv:dependencies --configuration debugRuntimeClasspath > "$ROOT/build/vesper-debug-runtime-dependencies.txt"
printf '%s\n' '=== Assemble debug APK ==='
./gradlew --console=plain :app-tv:assembleDebug
printf '%s\n' '=== Available JVM and Android unit tests ==='
./gradlew --console=plain :core-model:test :app-tv:testDebugUnitTest
printf '%s\n' '=== Android Lint across every Android module ==='
./gradlew --console=plain \
    :app-tv:lintDebug \
    :core-database:lintDebug \
    :core-design:lintDebug \
    :core-player:lintDebug \
    :feature-home:lintDebug \
    :feature-player:lintDebug

if [[ "${VESPER_RUN_CONNECTED_TESTS:-0}" == "1" ]]; then
    if ! command -v adb >/dev/null 2>&1; then
        echo "VESPER_RUN_CONNECTED_TESTS=1 but adb is not available on PATH." >&2
        exit 2
    fi
    mapfile -t ONLINE_DEVICES < <(adb devices | awk 'NR > 1 && $2 == "device" { print $1 }')
    if (( ${#ONLINE_DEVICES[@]} != 1 )); then
        printf 'Expected exactly one authorized ADB test device; found %s.\n' "${#ONLINE_DEVICES[@]}" >&2
        printf 'Run adb devices, disconnect extras, and retry.\n' >&2
        exit 2
    fi
    TEST_DEVICE="${ONLINE_DEVICES[0]}"
    printf '=== Connected Android instrumentation test on %s ===\n' "$TEST_DEVICE"
    ./gradlew --console=plain :app-tv:connectedDebugAndroidTest
    CONNECTED_TEST_STATUS="passed"

    QEMU_PROPERTY="$(adb -s "$TEST_DEVICE" shell getprop ro.kernel.qemu 2>/dev/null | tr -d '\r' || true)"
    DEVICE_CHARACTERISTICS="$(adb -s "$TEST_DEVICE" shell getprop ro.build.characteristics 2>/dev/null | tr -d '\r' || true)"
    if [[ "$QEMU_PROPERTY" == "1" && ",${DEVICE_CHARACTERISTICS}," == *,tv,* ]]; then
        EMULATOR_TEST_STATUS="passed"
        echo 'Device properties identify an Android TV emulator; emulator test status will be recorded as passed.'
    else
        echo 'Instrumentation passed on a connected device; emulator test status remains not_run.'
    fi
fi

BUILT_APK="$ROOT/app-tv/build/outputs/apk/debug/app-tv-debug.apk"
if [[ ! -s "$BUILT_APK" ]]; then
    echo "Gradle returned success but the expected APK is missing or empty: $BUILT_APK" >&2
    exit 3
fi

RELEASE_DIR="$ROOT/releases/tv"
STAGING_DIR="$(mktemp -d "${TMPDIR:-/tmp}/vesper-tv-release.XXXXXX")"
cleanup() { rm -rf "$STAGING_DIR"; }
trap cleanup EXIT
cp "$BUILT_APK" "$STAGING_DIR/app-debug.apk"
python3 "$ROOT/scripts/generate_build_info.py" \
    --apk "$STAGING_DIR/app-debug.apk" \
    --output "$STAGING_DIR/build-info.json" \
    --branch "$CURRENT_BRANCH" \
    --commit "$SOURCE_COMMIT" \
    --unit-test-status passed \
    --lint-status passed \
    --connected-test-status "$CONNECTED_TEST_STATUS" \
    --emulator-test-status "$EMULATOR_TEST_STATUS"

mkdir -p "$RELEASE_DIR"
# Move the verified APK first; the updater checks its metadata SHA-256 before installation.
mv -f "$STAGING_DIR/app-debug.apk" "$RELEASE_DIR/app-debug.apk"
mv -f "$STAGING_DIR/build-info.json" "$RELEASE_DIR/build-info.json"

APK_BYTES="$(wc -c < "$RELEASE_DIR/app-debug.apk" | tr -d '[:space:]')"
if (( APK_BYTES >= 90000000 )); then
    echo "WARNING: APK is ${APK_BYTES} bytes. Do not commit a file near GitHub's 100 MB per-file limit; publish a GitHub Release asset and update apk_download_url instead." >&2
fi
printf '\nBuild outputs:\n  %s (%s bytes)\n  %s\n' \
    "$RELEASE_DIR/app-debug.apk" "$APK_BYTES" "$RELEASE_DIR/build-info.json"
printf 'Source commit: %s\nBranch: %s\n' "$SOURCE_COMMIT" "$CURRENT_BRANCH"
printf '%s\n' 'Build, unit tests, and Android Lint completed successfully. Commit the generated artifacts separately on this development branch.'
