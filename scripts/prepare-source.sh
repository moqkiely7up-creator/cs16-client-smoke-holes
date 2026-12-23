#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
client_dir="$repo_root/vendor/cs16-client"
patch_file="$repo_root/cs16-client-smoke-holes.patch"

git -C "$repo_root" submodule update --init -- vendor/cs16-client vendor/xash3d-fwgs
git -C "$client_dir" submodule update --init --recursive

if git -C "$client_dir" apply --reverse --check "$patch_file" >/dev/null 2>&1 &&
	test -f "$client_dir/cl_dll/events/smoke_holes.cpp" &&
	test -f "$client_dir/cl_dll/events/smoke_holes.h" &&
	grep -q 'cl_smoke_holes' "$client_dir/cl_dll/hud.cpp"; then
	printf '%s\n' 'Smoke-hole patch is already applied and complete.'
	exit 0
fi

if ! git -C "$client_dir" apply --check "$patch_file" >/dev/null 2>&1; then
	printf '%s\n' 'Smoke-hole patch does not apply to the pinned CS16Client source.' >&2
	printf 'Client revision: %s\n' "$(git -C "$client_dir" rev-parse HEAD)" >&2
	exit 1
fi

git -C "$client_dir" apply "$patch_file"

if ! git -C "$client_dir" apply --reverse --check "$patch_file" >/dev/null 2>&1 ||
	! test -f "$client_dir/cl_dll/events/smoke_holes.cpp" ||
	! test -f "$client_dir/cl_dll/events/smoke_holes.h" ||
	! grep -q 'cl_smoke_holes' "$client_dir/cl_dll/hud.cpp"; then
	printf '%s\n' 'Smoke-hole patch verification failed after application.' >&2
	exit 1
fi

printf '%s\n' 'Prepared pinned client source with the smoke-hole patch.'
