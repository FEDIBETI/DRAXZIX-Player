# DRAXZIX Player — Wiki

Welcome to the documentation for **DRAXZIX Player**, the Eclipse Edition Android video player.

## Current release

**V1.0.0 Stable — Eclipse Edition**

DRAXZIX Player V1.0.0 is feature-complete and has been tested on an Android device by the project owner.

- [V1.0.0 Release Notes](https://github.com/FEDIBETI/DRAXZIX-Player/blob/main/docs/RELEASE_NOTES_V1.0.0.md)
- [Repository](https://github.com/FEDIBETI/DRAXZIX-Player)
- [Successful device-tested CI build](https://github.com/FEDIBETI/DRAXZIX-Player/actions/runs/48802065869)

## V1.0.0 features

- Local video playback powered by AndroidX Media3 / ExoPlayer
- Double-tap left/right to seek 10 seconds
- Hold gesture for temporary 2× playback
- Playback speed presets from 0.5× to 2×
- Brightness and volume swipe gestures
- Fullscreen playback and screen fit modes
- Audio and subtitle track selection
- External SRT and WebVTT subtitles
- Subtitle appearance customization (size, colors, background opacity, outline/shadow, position)
- Local watch progress, Continue Watching, resume, and start-over
- Picture-in-Picture and sleep timer
- Eclipse Edition interface and app icon

## Plugin Store

V1.0.0 includes the Plugin Store foundation, installed-plugin manager, and HTTPS JSON catalogue sources.

**Current limitation:** plugins are metadata listings only. This version does not execute downloaded plugin code and does not include streaming integrations. Executable plugin support and integrations are planned for a later version.

### Plugin creator resources

- [Plugin Creator Guide](https://github.com/FEDIBETI/DRAXZIX-Player/blob/main/docs/PLUGIN_DEVELOPMENT.md)
- [Plugin Repository JSON Format](https://github.com/FEDIBETI/DRAXZIX-Player/blob/main/docs/PLUGIN_FORMAT.md)
- [Plugin Publishing Guide](https://github.com/FEDIBETI/DRAXZIX-Player/blob/main/docs/PLUGIN_PUBLISHING.md)
- [Plugin Security Guidelines](https://github.com/FEDIBETI/DRAXZIX-Player/blob/main/docs/PLUGIN_SECURITY.md)

## Build details

- Application ID: `com.draxzix.player`
- Version: `1.0.0` (version code `1`)
- Minimum Android SDK: `23`
- Target SDK: `35`
- Java target: `17`

CI currently publishes a **debug APK artifact**, not a separately signed production APK.
