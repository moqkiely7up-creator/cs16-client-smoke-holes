#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
client_dir="$repo_root/vendor/cs16-client"
ndk="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-}}"

if [[ -z "$ndk" && -n "${ANDROID_HOME:-}" && -d "$ANDROID_HOME/ndk" ]]; then
	ndk="$(find "$ANDROID_HOME/ndk" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -n 1)"
fi

if [[ -z "$ndk" || ! -f "$ndk/build/cmake/android.toolchain.cmake" ]]; then
	echo "ANDROID_NDK_HOME must point to an installed Android NDK." >&2
	exit 1
fi

"$repo_root/scripts/prepare-source.sh"
mkdir -p "$repo_root/android/app/src/main/jniLibs"

for abi in arm64-v8a armeabi-v7a; do
	build_dir="$repo_root/build/client-$abi"
	cmake_args=(
		-S "$client_dir"
		-B "$build_dir"
		-G Ninja
		-DANDROID_ABI="$abi"
		-DANDROID_PLATFORM=android-21
		-DANDROID_STL=c++_static
		-DANDROID_STL_NO_RTTI=OFF
		-DCMAKE_TOOLCHAIN_FILE="$ndk/build/cmake/android.toolchain.cmake"
		-DBUILD_CLIENT=ON
		-DBUILD_MAINUI=ON
		-DBUILD_SERVER=ON
	)
	cmake "${cmake_args[@]}"
	cmake --build "$build_dir" --parallel

	output_dir="$repo_root/android/app/src/main/jniLibs/$abi"
	mkdir -p "$output_dir"

	for module in client cs menu yapb; do
		library="$(find "$build_dir" -type f -name "lib${module}_android*.so" -print -quit)"
		if [[ -z "$library" ]]; then
			echo "Missing client module lib${module}_android*.so for $abi." >&2
			exit 1
		fi
		cp "$library" "$output_dir/"
	done
done

echo "Built and staged CS16Client native modules."
