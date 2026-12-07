# Termux Vesper TV updater setup

`vesper-update` is a Bash script intended to run in Termux on an Android phone/tablet that can reach an Android TV over ADB. It downloads only the committed build metadata and the APK named by that metadata. It does not build the app and does not contain an ADB key, GitHub token, signing key, or other credential.

## Install Termux prerequisites

In Termux, install the shell tools and ADB client:

```bash
pkg update
pkg install bash curl jq coreutils unzip android-tools
```

The updater also needs `apkanalyzer` or Android SDK Build Tools `aapt` on `PATH` (or `aapt` below `$ANDROID_HOME/build-tools`). These are not assumed to come with Termux's `android-tools` package. Make sure the verifier is runnable on the phone's architecture (an x86_64 Linux SDK binary will not run natively on an ARM phone); install a Termux-compatible Android package verifier if needed. If neither package verifier is present, the script stops before installation.

For a private GitHub repository, install GitHub CLI if available in the Termux package repository and authenticate it there with `gh auth login`. The updater uses `gh api` when `gh auth status` succeeds; otherwise it attempts unauthenticated HTTPS access, suitable for a public repository. No credential is embedded in the script or URL.

## Install the updater script

For a public repository/branch, download the script as a file (do not pipe an unaudited download to a shell):

```bash
mkdir -p "$PREFIX/bin"
curl --fail --silent --show-error --location \
  --output "$PREFIX/bin/vesper-update" \
  'https://raw.githubusercontent.com/AiLoverDevq/streaming-app/arena/f48d0070-streaming-app/vesper-update'
chmod 700 "$PREFIX/bin/vesper-update"
```

If the branch is private, fetch the same path using authenticated GitHub CLI instead:

```bash
gh api -H 'Accept: application/vnd.github.raw' \
  'repos/AiLoverDevq/streaming-app/contents/vesper-update?ref=arena%2Ff48d0070-streaming-app' \
  > "$PREFIX/bin/vesper-update"
chmod 700 "$PREFIX/bin/vesper-update"
```

The default settings target repository `AiLoverDevq/streaming-app`, development branch `arena/f48d0070-streaming-app`, and application ID `com.vesper.app.tv`. Override them only when intentionally testing another compatible build:

```bash
export VESPER_REPO='AiLoverDevq/streaming-app'
export VESPER_BRANCH='arena/f48d0070-streaming-app'
export VESPER_PACKAGE_ID='com.vesper.app.tv'
```

## Pair ADB with the TV

1. On the TV, enable Developer options and Wireless debugging/network debugging. Menu names vary by Android TV vendor and version.
2. In the TV's pairing dialog, note its displayed pairing address/port and pairing code. On the same trusted LAN, run:

   ```bash
   adb pair TV_IP:PAIRING_PORT
   ```

   Enter the one-time pairing code in Termux when prompted. Pairing and connection ports are different; use the connection address/port displayed by the TV for the next command.
3. Connect and verify the device:

   ```bash
   adb connect TV_IP:CONNECT_PORT
   adb devices
   ```

   Confirm the TV's serial/IP is listed with state `device`, not `unauthorized` or `offline`. The user must approve debugging on the TV. The script never guesses the TV IP/ports, pairs automatically, or bypasses ADB authorization.

If multiple authorized ADB devices are connected, select the TV explicitly:

```bash
export VESPER_ADB_TARGET='TV_IP:CONNECT_PORT'
```

## Update

Once a verified APK and matching `build-info.json` have been committed to the development branch:

```bash
vesper-update
```

Before installation, the script verifies that metadata identifies a successful Vesper debug build for the selected branch; the source SHA, unit tests, Android Lint, build-tools/API/JDK versions and recorded signature check are valid; the download size and SHA-256 match; the file is a valid APK ZIP; and the APK package ID equals `com.vesper.app.tv`. If `apksigner` is available in Termux, it also verifies the APK signature locally. Any mismatch stops the script before `adb install`.

Installation uses `adb install -r -t`. The `-r` update replaces the installed APK while preserving its app data; the script never runs `adb uninstall`, `pm clear`, or a fresh install that deletes the old package first. An `INSTALL_FAILED_UPDATE_INCOMPATIBLE` response usually means the APK was signed with a different key. Stop there; do not uninstall if Vesper's local data must remain. A downgrade is also allowed to fail without removing the installed app.

After the update, confirm Vesper appears in the TV launcher. If the app does not start, collect `adb logcat` for diagnosis rather than removing the existing installation or its data.
