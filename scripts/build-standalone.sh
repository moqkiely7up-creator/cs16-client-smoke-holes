#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"

if [[ -z "${ANDROID_HOME:-}" && -d "${HOME}/Android/Sdk" ]]; then
	export ANDROID_HOME="${HOME}/Android/Sdk"
fi
if [[ -z "${ANDROID_HOME:-}" || ! -d "$ANDROID_HOME" ]]; then
	echo "ANDROID_HOME must point to the Android SDK." >&2
	exit 1
fi

export JAVA_HOME="${JAVA_HOME:-}"
if [[ -z "$JAVA_HOME" || ! -x "$JAVA_HOME/bin/java" ]]; then
	echo "JAVA_HOME must point to JDK 17 or newer." >&2
	exit 1
fi

"$repo_root/scripts/build-client-libs.sh"

cd "$repo_root/android"
./gradlew assembleDebug --no-daemon

echo "Standalone APK: $repo_root/android/app/build/outputs/apk/debug/app-debug.apk"
