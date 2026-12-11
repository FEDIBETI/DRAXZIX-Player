# DRAXZIX Player V1.0.0 Stable — Eclipse Edition

**Release status:** V1.0.0 feature-complete; tested on an Android device by the project owner.

## Highlights

DRAXZIX Player V1.0.0 brings together local video playback, customizable subtitles, playback gestures, watch progress, and the first Plugin Store foundation in the Eclipse Edition interface.

## Features

- Local video playback with AndroidX Media3 / ExoPlayer
- Double-tap left/right to seek 10 seconds
- Hold gesture for temporary 2× playback
- Playback speed presets (0.5×–2×)
- Brightness and volume swipe gestures
- Fullscreen playback and screen fit modes
- Audio and subtitle track selection
- External SRT and WebVTT subtitle files
- Live subtitle styling: font size, text color, background color and opacity, edge style, and vertical position
- Persistent local watch progress and Continue Watching
- Resume or start over
- Picture-in-Picture
- Sleep timer
- Eclipse Edition UI and app icon
- Plugin Store, installed-plugin manager, and HTTPS catalogue sources

## Plugin platform limitation

The Plugin Store in V1.0.0 manages plugin catalogue metadata and installed listings. It does **not** execute downloaded plugin code and does not include streaming integrations. These are future-version work.

## Build information

- Android application ID: `com.draxzix.player`
- Version name: `1.0.0`
- Version code: `1`
- Minimum Android SDK: `23`
- Compile / target SDK: `35`
- Java target: `17`
- Build type currently produced by CI: **debug APK**

## Verified build

The device-tested layout fix is commit `881821e4527ce98e0929f5eaa92f8f05f8220fc3`.

[GitHub Actions run #34](https://github.com/FEDIBETI/DRAXZIX-Player/actions/runs/48802065869)

The CI artifact is named `DRAXZIX-Player-debug`. It is a debug build, not a separately signed production/release APK.
