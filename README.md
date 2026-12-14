# DRAXZIX Player

**DRAXZIX Player — V1.2.0 Development (Eclipse Edition)** is an Android video player with a dark Eclipse interface, electric-blue accents, and a feature-rich playback experience.

> **Current release:** V1.1.0 Stable remains on the `main` branch. V1.2.0 is being prepared separately on `v1.2.0-development`; it has not been published as a stable release.

## Official DRAXZIX Website

Explore the official DRAXZIX website for product information, screenshots, updates, and the community hub:

- **[DRAXZIX Official Website](https://fedibeti.github.io/DRAXZIX-Website/)**
- [Community & Plugin Hub](https://fedibeti.github.io/DRAXZIX-Website/community.html)

## About the creator

DRAXZIX is developed by [FEDIBETI](https://github.com/FEDIBETI). Visit the official website above to learn more about the project and its community.

## V1.2.0 development highlights

- Eclipse Edition launcher icon and in-app branding refresh.
- In-player back action and improved Android Back navigation.
- More reliable Internet Archive search handling.
- Personal Library: Watchlist, Favorites, Continue Watching, History, and custom collections.
- Manual series, seasons, and episode organization.
- Remembered playback speed, preferred audio/subtitle languages, and screen-fit mode.
- Playback error recovery, horizontal swipe-to-seek, and fullscreen audio/subtitle selection.
- Community Plugin Hub search, filtering, sorting, details, and catalogue safeguards.
- Public Domain Cinema with genre filters and rights-metadata checks.

See [V1.2.0 release preparation and APK distribution](docs/RELEASE_PREPARATION_V1.2.0.md) for included scope, testing notes, and the simple GitHub Actions APK download process.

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

The Plugin Store manages catalogue listings and plugin metadata:

- Browse plugin catalogue listings
- Install, enable, disable, and remove plugin listings
- Add community catalogue sources using HTTPS JSON repository URLs
- Store plugin metadata locally on the device

**Important:** The current plugin system is metadata-only. It does not execute downloaded plugin code and does not bundle streaming integrations.

### Community plugin policy

Community plugin listings are independently maintained by third-party developers. They are not official DRAXZIX integrations unless marked as official. Users and rights holders can report a listing for review from the Plugin Center. See the [Community Plugin Policy](docs/COMMUNITY_PLUGIN_POLICY.md) for details.

### Plugin creator documentation

- [Plugin Creator Guide](docs/PLUGIN_DEVELOPMENT.md)
- [Repository JSON Format](docs/PLUGIN_FORMAT.md)
- [Publishing Guide](docs/PLUGIN_PUBLISHING.md)
- [Security Guidelines](docs/PLUGIN_SECURITY.md)

## Download and build

The GitHub Actions workflow builds a **debug APK** on pushes and pull requests. Open the [Actions page](https://github.com/FEDIBETI/DRAXZIX-Player/actions), select a successful run for the branch you want, and download its `DRAXZIX-Player-debug` artifact.

V1.2.0 development APKs are installable alongside V1.1.0. Because GitHub-hosted runners may use different temporary debug signing keys, a later V1.2.0 APK may require uninstalling the previous V1.2.0 build first. This removes V1.2.0 local data; V1.1.0 remains separate and unaffected. See the distribution guide linked above.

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
