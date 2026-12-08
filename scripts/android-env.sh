#!/usr/bin/env bash
# Source this file to configure the Android build environment in the current shell.
if [[ "${BASH_SOURCE[0]}" == "$0" ]]; then
    echo "Source this file instead: . scripts/android-env.sh" >&2
    exit 2
fi

if [[ -z "${JAVA_HOME:-}" ]]; then
    for candidate in \
        "$HOME/.local/jdk-17" \
        /usr/lib/jvm/java-17-openjdk-amd64 \
        /usr/lib/jvm/temurin-17-jdk-amd64; do
        if [[ -x "$candidate/bin/java" ]]; then
            JAVA_HOME="$candidate"
            break
        fi
    done
fi
if [[ -z "${JAVA_HOME:-}" ]] && command -v javac >/dev/null 2>&1; then
    javac_path="$(readlink -f "$(command -v javac)")"
    JAVA_HOME="${javac_path%/bin/javac}"
fi
if [[ -z "${JAVA_HOME:-}" ]]; then
    JAVA_HOME="$HOME/.local/jdk-17"
fi

ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
ANDROID_SDK_ROOT="$ANDROID_HOME"
export JAVA_HOME ANDROID_HOME ANDROID_SDK_ROOT

_add_to_path() {
    local entry="$1"
    case ":$PATH:" in
        *":$entry:"*) ;;
        *) PATH="$entry:$PATH" ;;
    esac
}
_add_to_path "$JAVA_HOME/bin"
_add_to_path "$ANDROID_HOME/cmdline-tools/latest/bin"
_add_to_path "$ANDROID_HOME/build-tools/35.0.0"
_add_to_path "$ANDROID_HOME/platform-tools"
_add_to_path "$ANDROID_HOME/emulator"
export PATH
unset -f _add_to_path

if [[ ! -x "$JAVA_HOME/bin/java" ]]; then
    echo "Vesper build setup: Java not found under JAVA_HOME=$JAVA_HOME (install JDK 17)." >&2
fi
if [[ ! -x "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" ]]; then
    echo "Vesper build setup: sdkmanager not found under ANDROID_HOME=$ANDROID_HOME (install Android command-line tools)." >&2
fi
