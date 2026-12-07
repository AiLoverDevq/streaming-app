# Workspace validation notes

Assessment of the Linux workspace on 2026-12-07 UTC. These results describe this constrained development sandbox, not the requirements of a normally provisioned Android developer machine.

## Environment observed

| Capability | Result |
| --- | --- |
| Host | Debian 12, Linux x86_64, 2 vCPUs |
| RAM | 3.8 GiB total, no swap |
| Disk | 21 GiB root filesystem, about 20 GiB free at inspection |
| Java/JDK | `java` and `javac` absent; `JAVA_HOME` unset |
| Gradle | No system `gradle`; the Gradle 8.11.1 wrapper script `gradlew` is executable, the wrapper JAR is present and its checksum was inspected. No wrapper distribution is cached. |
| Android SDK | No `ANDROID_HOME`/`ANDROID_SDK_ROOT`, SDK, `sdkmanager`, `avdmanager`, `aapt`, `apkanalyzer`, or `apksigner` found |
| ADB/emulator | `adb` and `emulator` absent |
| Hardware acceleration | `/dev/kvm` absent; no QEMU executable found |
| Display | No display server/session available |
| Permissions/package cache | Passwordless `sudo` is available, but apt indexes and cached OpenJDK packages are absent. Configured Debian package sources use `deb.debian.org`, outside this sandbox's outbound host allowlist. |
| Dependency access | The allowlist does not include the Gradle distribution host or Android/Google Maven repositories required by this project. |

## Installation and network attempts

- `sudo -n apt-get install -y openjdk-17-jdk android-sdk android-sdk-platform-tools` was attempted and exited 100: apt reported “Unable to locate package” for all three. There are no apt package-list files or cached OpenJDK 17 `.deb` files. `apt-get update` was not run because the configured Debian mirrors are outside the sandbox's outbound allowlist.
- The public Adoptium GitHub API reported the latest Temurin 17 release as `jdk-17.0.21.1+2`. Requesting its Linux x64 JDK asset through the allowed GitHub API returned HTTP 302 to `release-assets.githubusercontent.com`, which is not an allowed outbound host. The binary was not downloaded.
- A PyPI `jdk4py` 17.0.9.2 wheel was downloaded and its SHA-256 matched PyPI metadata, then its contents were inspected. Despite the package label, this wheel contains `java-runtime/bin/java` but no `javac`; it is not a usable JDK, and its runtime is also substantially older than the current JDK 17 release. It was not installed or used.
- The Android SDK command-line tools, Platform 35, Build Tools 35.0.0, and Platform Tools are distributed from Android/Google hosts not on the allowlist. The Gradle wrapper URL is `services.gradle.org`; plugin resolution/build dependencies also require hosts including Google Maven, Maven Central, and the Gradle Plugin Portal. Those hosts are unavailable to this sandbox, so installing the complete official Android toolchain or resolving the project build dependencies is not possible here.

The project environment helper sets conventional `JAVA_HOME`/`ANDROID_HOME` defaults and adds the relevant SDK tool directories to `PATH`, but it cannot provision missing software. Its check reported no Java under `$HOME/.local/jdk-17` and no `sdkmanager` under `$HOME/Android/Sdk/cmdline-tools/latest/bin`.

## Build and device-test outcome

The following commands were run in the repository after pulling the assigned branch:

```text
java -version                  -> command not found (127)
javac -version                 -> command not found (127)
sdkmanager --version           -> command not found (127)
adb version                    -> command not found (127)
./gradlew :app-tv:assembleDebug -> exit 1 before Gradle starts: JAVA_HOME is unset and java is not on PATH
./scripts/build-tv.sh           -> exit 2: JDK 17 is required; SDK command-line tools are also absent
```

Therefore:

- `:app-tv:assembleDebug` did **not** complete successfully.
- JVM/Android unit tests, Android Lint, and dependency resolution were **not run**.
- No APK, `build-info.json`, or real emulator/device screenshot is present or claimed.
- No emulator/AVD, ADB-connected Android TV, D-pad/Back run, or instrumentation test was available.
- No build/test success flag or fabricated artifact has been produced.

Source/resource syntax checks performed during the project work are not a substitute for Gradle compilation, lint, unit tests, installation, or TV testing. Completing the build requires a workspace with the official JDK 17, Android SDK 35/build tools/platform tools, and access to the required Gradle, Android, and Maven hosts. Follow [`BUILD_AND_DELIVERY.md`](BUILD_AND_DELIVERY.md) for setup/build and [`EMULATOR_TESTING.md`](EMULATOR_TESTING.md) for TV validation.
