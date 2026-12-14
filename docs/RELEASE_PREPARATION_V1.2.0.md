# DRAXZIX Player V1.2.0 — Release Preparation

## Included in the V1.2.0 development line

- Eclipse Edition branding refresh, including the launcher icon and in-app logo.
- Player navigation improvements: an in-player back action closes playback and returns to the app; Android Back exits fullscreen first.
- More reliable Internet Archive search cancellation and lifecycle handling.
- Personal Library with Watchlist, Favorites, Continue Watching, History, and custom collections.
- Manual series organization with seasons and numbered episodes.
- Remembered playback speed, audio/subtitle language preferences, and screen-fit preference.
- Playback error recovery and horizontal swipe-to-seek.
- Fullscreen audio-track and subtitle-track selection.
- Community Plugin Hub catalogue search, sorting, filtering, details, and metadata updates.
- Plugin catalogue safeguards and updated developer/security documentation.
- Public Domain Cinema with genre filters and Internet Archive playback for records whose indexed license metadata matches the Public Domain Mark 1.0 or CC0 1.0 allowlist.
- Eclipse Edition home dashboard hierarchy and copy polish.

## Explicit scope notes

- Internet Archive remains the integrated media provider.
- TMDB support is deferred to V1.3.0; no TMDB API key is required or used by V1.2.0.
- Community plugins remain metadata-only. Downloaded plugin code is not executed.
- Public Domain Cinema relies on uploader/indexed rights metadata; this is not independent legal verification. Rights and copyright rules vary by country.
- The expanded Discover sorting proposal in PR #5 is not included in this release candidate.
- This is an Android-only release. No Windows or desktop work is part of V1.2.0.
- Stable `main` remains V1.1.0; V1.2.0 work stays on `v1.2.0-development`.

## Simple APK distribution decision

To avoid the one-time signing setup, V1.2.0 development builds will use the installable **debug APK** produced by GitHub Actions.

1. Open the repository's [GitHub Actions page](https://github.com/FEDIBETI/DRAXZIX-Player/actions).
2. Open the latest successful **Android Build** run for the `v1.2.0-development` branch.
3. Download the `DRAXZIX-Player-debug` artifact ZIP.
4. Extract the ZIP and install the APK on Android.

The separate package ID `com.draxzix.player.android` means V1.2.0 installs alongside V1.1.0. V1.1.0 and its local data remain untouched. V1.2.0 starts with separate app data.

### Important limitations

- The debug APK is suitable for testing and direct installation, but it is not a permanent production signing identity.
- GitHub-hosted runners may generate a different debug signing key on later runs. Android may reject a newer APK as an update over an older V1.2.0 debug install. If that happens, uninstall the old V1.2.0 app before installing the new one; this deletes V1.2.0's local app data. V1.1.0 remains separate and unaffected.
- The workflow also produces an **unsigned release candidate** when no signing secrets are configured. That artifact is for build validation only; do not install or distribute it.
- The V1.1.0 in-app updater checks published GitHub Releases, not Actions artifacts. It will not discover an Actions-only development APK. A published GitHub Release and a device check are still required before calling V1.2.0 publicly released.
- The app currently identifies itself as `1.2.0-dev`; final release versioning must be applied only when the release candidate is ready.

## Final checks before a public release

- [ ] Latest development Android build completes successfully.
- [ ] Install the debug APK on an Android device and smoke-test playback and navigation.
- [ ] Test Watchlist, Favorites, Continue Watching, History, custom collections, and series/episodes.
- [ ] Test Plugin Hub browsing and Public Domain Cinema.
- [ ] Confirm V1.1.0 remains installed and usable beside V1.2.0.
- [ ] Set final release version information and create a GitHub Release only after device testing.
- [ ] Verify the V1.1.0 updater's behavior with the published V1.2.0 APK; Android will install it as a separate app because the package IDs differ.

GitHub Actions compilation confirms that the Android project builds; it does not replace real-device testing.
