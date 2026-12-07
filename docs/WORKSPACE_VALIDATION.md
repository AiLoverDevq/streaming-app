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
| Dependency access | The allowed outbound hosts do not include the Gradle distribution host or Android/Google Maven repositories needed for a normal Android build. |

A PyPI check found a `jdk4py` wheel bundle, but its available JDK 17 build is version 17.0.9.2 rather than a current patched JDK 17 distribution. It was not installed or treated as a suitable toolchain. No Android SDK 35/build-tools package was available from a permitted configured source. No system changes or package installation were made.

## Build and device-test outcome

The direct `./gradlew :app-tv:assembleDebug` attempt in this task stopped before Gradle could start because neither `JAVA_HOME` nor a `java` executable exists. `scripts/build-tv.sh` correctly requires JDK 17 and SDK Platform 35/Build Tools 35.0.0 and therefore cannot proceed in this host. Even with Java provisioned, this sandbox cannot fetch the wrapper distribution and Android/Maven dependencies from the hosts required by the project.

Therefore:

- `:app-tv:assembleDebug` did **not** complete successfully.
- JVM/Android unit tests, Android Lint, and a dependency resolution report were **not run**.
- No APK, `build-info.json`, or real emulator/device screenshot is present or claimed.
- No emulator/AVD, ADB-connected Android TV, D-pad/Back run, or instrumentation test was available.
- No build/test success flag or fabricated artifact has been produced.

Source/resource syntax checks performed during the project work are not a substitute for Gradle compilation, lint, unit tests, installation, or TV testing. This checkout still needs the documented toolchain run on a machine that can access the required Gradle/Google/Maven repositories. Follow [`BUILD_AND_DELIVERY.md`](BUILD_AND_DELIVERY.md) for setup/build and [`EMULATOR_TESTING.md`](EMULATOR_TESTING.md) for TV validation.
