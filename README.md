# CS16Client — CS2-Style Bullet Holes in Smoke (Client-Side Mod)

Prebuilt debug Android APK and source patch for `FWGS/cs16-client` adding a client-side CS2-style "bullet holes in smoke" visual effect (no `xash3d-fwgs` engine or server changes required).

## Download (Browser or Windows Terminal)

- **APK (42 MB)**: https://raw.githubusercontent.com/moqkiely7up-creator/cs16-client-smoke-holes/main/CS16Client-smoke-holes-debug.apk
- **Patch (20 KB)**: https://raw.githubusercontent.com/moqkiely7up-creator/cs16-client-smoke-holes/main/cs16-client-smoke-holes.patch

```powershell
# Download APK
curl.exe -L -o CS16Client-smoke-holes-debug.apk "https://raw.githubusercontent.com/moqkiely7up-creator/cs16-client-smoke-holes/main/CS16Client-smoke-holes-debug.apk"

# Download patch
curl.exe -L -o cs16-client-smoke-holes.patch "https://raw.githubusercontent.com/moqkiely7up-creator/cs16-client-smoke-holes/main/cs16-client-smoke-holes.patch"
```

- **Package ID**: `su.xash.cs16client.test` (`gitDebug` build; installs alongside official releases)
- **ABIs**: `arm64-v8a`, `armeabi-v7a`, `x86`
- **SHA-256 (APK)**: `24535014f829dab988bbcb9d124cd0bb653ef469c5d1c0b5c1fbd119ad30b5a6`

## Console CVars

- `cl_smoke_holes` (`1`) — toggle effect on/off
- `cl_smoke_hole_fadeout` (`0.45`) — fade-out duration in seconds
- `cl_smoke_hole_hold` (`2.5`) — seconds cleared before reforming
- `cl_smoke_hole_reform` (`2.0`) — fade-in duration in seconds (`0` disables reformation)
- `cl_smoke_hole_radius_scale` (`0.45`) — hit-sphere radius multiplier relative to scaled sprite half-width

## Patch

Apply `cs16-client-smoke-holes.patch` on top of `FWGS/cs16-client`:

```bash
git apply cs16-client-smoke-holes.patch
```

Based on [FWGS/cs16-client](https://github.com/FWGS/cs16-client) (GPLv2).

## Source development

The source repositories are pinned as Git submodules so engine and client
changes can be developed against known revisions without replacing the
smoke-hole patch:

- `vendor/cs16-client` — `95d69f01dfb117605fe0d5e002f592247bf0875f`
- `vendor/xash3d-fwgs` — `833df889073b25503f912d85bd030256873f96da`

Initialize the source and apply the patch with:

```bash
git submodule update --init -- vendor/cs16-client vendor/xash3d-fwgs
./scripts/prepare-source.sh
```

The preparation script also initializes the CS16Client submodules required by
its native build. The engine and client are not yet combined into a standalone
APK; the APK above remains the original build and still requires the separate
Xash3D application. Game files are not included and must be supplied by the
user.

## Standalone Android development

The `android/` module uses the pinned Xash3D Android activity and native build,
with `CS16SetupActivity` handling `ACTION_OPEN_DOCUMENT_TREE`, persistent URI
permission, validation, and app-private staging.

Build requirements:

```bash
export ANDROID_HOME=/path/to/android-sdk
export ANDROID_NDK_HOME=/path/to/android-ndk
export JAVA_HOME=/path/to/jdk17
./scripts/build-standalone.sh
```

The build script expects Xash3D's Android dependencies and the pinned NDK
toolchain to be provisioned. It first patches and initializes CS16Client, builds
`arm64-v8a` and `armeabi-v7a` client libraries, and then builds the Android app.
No APK build result is claimed until the SDK/NDK dependencies are available and
the Gradle build completes.
