# DRAXZIX Player

**DRAXZIX Player — V1.1.0 Development (Eclipse Edition)** is an Android video player with a dark Eclipse interface, electric-blue accents, and a feature-rich local playback experience.

## Official DRAXZIX Website

Explore the official DRAXZIX website for product information, screenshots, updates, and the community hub:

- **[DRAXZIX Official Website](https://fedibeti.github.io/DRAXZIX-Website/)**
- [Community & Plugin Hub](https://fedibeti.github.io/DRAXZIX-Website/community.html)

## About the creator

DRAXZIX is developed by [FEDIBETI](https://github.com/FEDIBETI). Visit the official website above to learn more about the project and its community.

## V1.0.0 features

- Local video playback powered by AndroidX Media3 / ExoPlayer
- Double-tap left/right to seek backward/forward by 10 seconds
- Press-and-hold playback speed boost (2×)
- Playback speed presets from 0.5× to 2×
- Tap to show/hide playback controls
- Vertical swipe gestures for brightness (left) and volume (right)
- Fullscreen playback and screen orientation handling
- Screen fit modes
- Audio and subtitle track selection
- External SRT and WebVTT subtitle loading
- Subtitle customization: font size, text color, background color/opacity, outline/shadow, and vertical position
- Local watch progress, Continue Watching, resume, and start-over
- Picture-in-Picture
- Sleep timer
- Eclipse Edition interface and app icon

## Plugin platform

V1.0.0 includes the Plugin Store foundation:

- Browse plugin catalogue listings
- Install, enable, disable, and remove plugin listings
- Add community catalogue sources using HTTPS JSON repository URLs
- Store plugin metadata locally on the device

**Important:** V1.0.0 manages plugin metadata only. It does not execute downloaded plugin code and does not bundle streaming integrations. Executable plugin support and integrations are planned for a later version.

### Community plugin policy

Community plugin listings are independently maintained by third-party developers. They are not official DRAXZIX integrations unless marked as official. Users and rights holders can report a listing for review from the Plugin Center. See the [Community Plugin Policy](docs/COMMUNITY_PLUGIN_POLICY.md) for details.

### Plugin creator documentation

- [Plugin Creator Guide](docs/PLUGIN_DEVELOPMENT.md)
- [Repository JSON Format](docs/PLUGIN_FORMAT.md)
- [Publishing Guide](docs/PLUGIN_PUBLISHING.md)
- [Security Guidelines](docs/PLUGIN_SECURITY.md)

## Download and build

The GitHub Actions workflow builds a **debug APK** on pushes to `main` and pull requests. Open the [Actions page](https://github.com/FEDIBETI/DRAXZIX-Player/actions) and download the `DRAXZIX-Player-debug` artifact from a successful run.

The V1.0.0 device-tested layout-fix build is available from [workflow run #34](https://github.com/FEDIBETI/DRAXZIX-Player/actions/runs/48802065869).

To build locally, open the project in Android Studio with JDK 17 and Android SDK installed, allow Gradle sync, then run the `app` configuration. Or run:

```bash
gradle --no-daemon assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Wiki

The V1.0.0 Wiki home page content is prepared in [docs/WIKI_HOME_V1.0.0.md](docs/WIKI_HOME_V1.0.0.md). The GitHub Wiki needs its first page initialized in GitHub before this content can be published there.

## Technology

- Kotlin
- Jetpack Compose and Material 3
- AndroidX Media3 / ExoPlayer
- Gradle and GitHub Actions

## License

MIT. See [LICENSE](LICENSE).
