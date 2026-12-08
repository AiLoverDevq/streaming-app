#!/usr/bin/env python3
"""Generate release metadata only after a real, successful Android build/check run."""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import zipfile
from datetime import datetime, timezone
from pathlib import Path
from typing import NoReturn
from urllib.parse import quote

ROOT = Path(__file__).resolve().parents[1]
APPLICATION_NAME = "Vesper"
EXPECTED_APK_NAME = "app-debug.apk"
BUILD_TOOLS_VERSION = "35.0.0"


def fail(message: str) -> NoReturn:
    raise SystemExit(f"build-info: {message}")


def executable(name: str, sdk_relative: str) -> str | None:
    path = shutil.which(name)
    if path:
        return path
    for sdk_var in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        sdk = os.environ.get(sdk_var)
        if sdk:
            matches = sorted(Path(sdk).glob(sdk_relative), reverse=True)
            for candidate in matches:
                if candidate.is_file() and os.access(candidate, os.X_OK):
                    return str(candidate)
    return None


def application_id_from_apk(apk: Path) -> str:
    apkanalyzer = executable("apkanalyzer", "cmdline-tools/*/bin/apkanalyzer")
    if apkanalyzer:
        result = subprocess.run(
            [apkanalyzer, "manifest", "application-id", str(apk)],
            check=False,
            capture_output=True,
            text=True,
        )
        if result.returncode == 0:
            package = result.stdout.strip()
            if package:
                return package

    aapt = executable("aapt", "build-tools/*/aapt")
    if aapt:
        result = subprocess.run(
            [aapt, "dump", "badging", str(apk)],
            check=False,
            capture_output=True,
            text=True,
        )
        match = re.search(r"^package: name='([^']+)'", result.stdout, re.MULTILINE)
        if result.returncode == 0 and match:
            return match.group(1)

    fail("could not inspect the APK package ID; install Android SDK Build Tools (aapt) or apkanalyzer")


def parse_app_configuration() -> tuple[str, int, str, int]:
    gradle_file = ROOT / "app-tv/build.gradle.kts"
    text = gradle_file.read_text(encoding="utf-8")
    app_id = re.search(r'applicationId\s*=\s*"([^"]+)"', text)
    version_code = re.search(r"versionCode\s*=\s*(\d+)", text)
    version_name = re.search(r'versionName\s*=\s*"([^"]+)"', text)
    compile_sdk = re.search(r"compileSdk\s*=\s*(\d+)", text)
    if not (app_id and version_code and version_name and compile_sdk):
        fail("could not read applicationId/versionCode/versionName/compileSdk from app-tv/build.gradle.kts")
    return app_id.group(1), int(version_code.group(1)), version_name.group(1), int(compile_sdk.group(1))


def verify_source_commit(branch: str, commit: str) -> None:
    current_branch = subprocess.run(
        ["git", "-C", str(ROOT), "branch", "--show-current"],
        check=False,
        capture_output=True,
        text=True,
    )
    current_commit = subprocess.run(
        ["git", "-C", str(ROOT), "rev-parse", "HEAD"],
        check=False,
        capture_output=True,
        text=True,
    )
    status = subprocess.run(
        ["git", "-C", str(ROOT), "status", "--porcelain", "--untracked-files=all"],
        check=False,
        capture_output=True,
        text=True,
    )
    if current_branch.returncode or current_commit.returncode or status.returncode:
        fail("could not inspect the source Git checkout")
    if current_branch.stdout.strip() != branch or current_commit.stdout.strip() != commit:
        fail("provided branch/commit does not match the checked-out source")
    if status.stdout.strip():
        fail("source checkout is not clean; refusing to create build metadata")


def installed_jdk_version() -> str:
    java_home = os.environ.get("JAVA_HOME")
    javac = Path(java_home) / "bin/javac" if java_home else None
    if not javac or not javac.is_file() or not os.access(javac, os.X_OK):
        fail("JAVA_HOME does not point to a usable JDK")
    result = subprocess.run([str(javac), "-version"], check=False, capture_output=True, text=True)
    output = (result.stdout + result.stderr).strip().split()
    if result.returncode != 0 or len(output) < 2:
        fail("could not determine the installed JDK version")
    version = output[-1]
    if not (version == "17" or version.startswith("17.")):
        fail(f"expected JDK 17, found javac {version}")
    return version


def inspect_apk(apk: Path, expected_application_id: str) -> tuple[int, str]:
    if not apk.is_file() or apk.stat().st_size == 0:
        fail(f"APK is missing or empty: {apk}")
    try:
        with zipfile.ZipFile(apk) as archive:
            names = set(archive.namelist())
            if "AndroidManifest.xml" not in names or not any(
                re.fullmatch(r"classes(?:\d+)?\.dex", name) for name in names
            ):
                fail("file is a ZIP, but is missing AndroidManifest.xml or DEX classes")
            bad_entry = archive.testzip()
            if bad_entry:
                fail(f"APK ZIP CRC check failed at {bad_entry}")
    except (OSError, zipfile.BadZipFile) as error:
        fail(f"invalid APK archive: {error}")

    actual_id = application_id_from_apk(apk)
    if actual_id != expected_application_id:
        fail(f"APK package ID {actual_id!r} does not match Gradle applicationId {expected_application_id!r}")

    apksigner = executable("apksigner", "build-tools/*/apksigner")
    if not apksigner:
        fail("apksigner is unavailable; install Android SDK Build Tools 35.0.0 to verify the APK signature")
    result = subprocess.run(
        [apksigner, "verify", str(apk)],
        check=False,
        capture_output=True,
        text=True,
    )
    if result.returncode != 0:
        fail(f"APK signature verification failed: {result.stderr.strip()}")

    digest = hashlib.sha256()
    with apk.open("rb") as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(block)
    return apk.stat().st_size, digest.hexdigest()


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--apk", required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    parser.add_argument("--branch", required=True)
    parser.add_argument("--commit", required=True)
    parser.add_argument("--unit-test-status", choices=("passed",), required=True)
    parser.add_argument("--lint-status", choices=("passed",), required=True)
    parser.add_argument("--connected-test-status", choices=("passed", "not_run"), required=True)
    parser.add_argument("--emulator-test-status", choices=("passed", "not_run"), required=True)
    args = parser.parse_args()

    if not re.fullmatch(r"[0-9a-f]{40,64}", args.commit):
        fail("commit must be a full lowercase Git SHA")
    if args.branch == "main":
        fail("refusing to create development-build metadata for main")
    if args.emulator_test_status == "passed" and args.connected_test_status != "passed":
        fail("emulator test status cannot be passed unless connected instrumentation tests passed")
    verify_source_commit(args.branch, args.commit)

    repo = os.environ.get("VESPER_GITHUB_REPO", "AiLoverDevq/streaming-app")
    if not re.fullmatch(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", repo):
        fail("VESPER_GITHUB_REPO must be GitHub owner/repository")
    application_id, version_code, version_name, compile_sdk = parse_app_configuration()
    java_version = installed_jdk_version()
    size_bytes, apk_sha256 = inspect_apk(args.apk, application_id)
    branch_path = quote(args.branch, safe="/")
    download_url = (
        f"https://raw.githubusercontent.com/{repo}/{branch_path}/releases/tv/{EXPECTED_APK_NAME}"
    )
    metadata = {
        "metadata_version": 1,
        "application_name": APPLICATION_NAME,
        "application_id": application_id,
        "application_version": version_name,
        "version_code": version_code,
        "compile_sdk": compile_sdk,
        "build_tools_version": BUILD_TOOLS_VERSION,
        "jdk_version": java_version,
        "build_date_utc": datetime.now(timezone.utc).isoformat().replace("+00:00", "Z"),
        "git_branch": args.branch,
        "commit_sha": args.commit,
        "source_commit_sha": args.commit,
        "build_variant": "debug",
        "apk_filename": EXPECTED_APK_NAME,
        "apk_size_bytes": size_bytes,
        "apk_sha256": apk_sha256,
        "apk_signature_status": "verified",
        "apk_download_url": download_url,
        "compilation_status": "success",
        "unit_test_status": args.unit_test_status,
        "static_analysis_status": "passed",
        "static_analysis_tool": "Android Lint",
        "lint_status": args.lint_status,
        "connected_instrumentation_test_status": args.connected_test_status,
        "emulator_test_status": args.emulator_test_status,
        "build_command": "./gradlew :app-tv:assembleDebug",
    }

    args.output.parent.mkdir(parents=True, exist_ok=True)
    temp_output = args.output.with_suffix(args.output.suffix + ".tmp")
    temp_output.write_text(json.dumps(metadata, indent=2) + "\n", encoding="utf-8")
    temp_output.replace(args.output)
    print(f"Wrote verified build metadata: {args.output}")
    print(f"Package: {application_id}; APK: {size_bytes:,} bytes; SHA-256: {apk_sha256}")
    print("APK signature: verified; unit tests: passed; Android Lint: passed")
    print(f"Connected instrumentation: {args.connected_test_status}; Android TV emulator: {args.emulator_test_status}")


if __name__ == "__main__":
    main()
