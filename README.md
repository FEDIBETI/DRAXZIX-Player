# DRAXZIX Player

**DRAXZIX Player** is an Android video player project with an Eclipse-inspired interface: deep dark surfaces, electric-blue accents, and a clean playback experience.

## Technology

- Kotlin
- Jetpack Compose and Material 3
- AndroidX Media3 / ExoPlayer
- Gradle and GitHub Actions

## Current features

- Eclipse-inspired dark UI with electric-blue accents
- Pick a local video using Android's document picker
- Play video using AndroidX Media3
- Native playback controls provided by Media3

## Build

Open the repository in Android Studio with JDK 17 installed, allow Gradle sync, then run the `app` configuration on an Android device or emulator.

To build a debug APK from a machine with Gradle 8.9 and Android SDK installed:

```bash
gradle --no-daemon assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions runs the same debug build on pushes to `main` and pull requests. Download the APK from the workflow run's Artifacts section.

## Roadmap

- [x] Eclipse-style player foundation
- [x] Local video selection and playback
- [x] Native playback controls
- [ ] Video library and recent files
- [ ] Playback speed and subtitle selection
- [ ] Picture-in-picture
- [ ] Custom themes and player settings
- [ ] Release APK pipeline

## License

MIT. See [LICENSE](LICENSE).


## Plugin platform (V1.0 foundation)

- Built-in Plugin Store and installed-plugin manager
- Community catalogue sources can be added using HTTPS JSON repository URLs
- Install, enable, disable, and remove plugin listings
- Plugin metadata is stored locally on the device
- This version does not execute downloaded plugin code and does not bundle streaming integrations

### Plugin repository format

A repository is a JSON document with a top-level `plugins` array:

```json
{
  "plugins": [
    {
      "id": "community.example",
      "name": "Example Plugin",
      "description": "A sample catalogue listing.",
      "version": "1.0.0",
      "author": "Community"
    }
  ]
}
```

Only HTTPS repository URLs are accepted. Plugin execution and content integrations are planned for a later version.
