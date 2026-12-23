# CS16Client — CS2-Style Bullet Holes in Smoke (Client-Side Mod)

Prebuilt debug Android APK and source patch for `FWGS/cs16-client` adding a client-side CS2-style "bullet holes in smoke" visual effect (no `xash3d-fwgs` engine or server changes required).

## Download

Grab `CS16Client-smoke-holes-debug.apk` from the [Releases](https://github.com/moqkiely7up-creator/cs16-client-smoke-holes/releases) page, or via Windows Terminal:

```powershell
curl.exe -L -o CS16Client-smoke-holes-debug.apk "https://github.com/moqkiely7up-creator/cs16-client-smoke-holes/releases/download/v1.0-smoke-holes/CS16Client-smoke-holes-debug.apk"
```

- **Package ID**: `su.xash.cs16client.test` (`gitDebug` build; installs alongside official releases)
- **ABIs**: `arm64-v8a`, `armeabi-v7a`, `x86`
- **SHA-256**: `24535014f829dab988bbcb9d124cd0bb653ef469c5d1c0b5c1fbd119ad30b5a6`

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
