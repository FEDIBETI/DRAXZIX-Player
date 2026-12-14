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

## Release gate checklist

- [ ] Latest development-branch Android build completes successfully.
- [ ] Review the merged feature set and confirm no accidental scope changes.
- [ ] Set the final app version name to `1.2.0` and confirm the version code is greater than V1.1.0.
- [ ] Confirm the release APK is signed with the same signing certificate as the installed V1.1.0 app. Do not assume a fresh GitHub Actions runner's debug key is compatible.
- [ ] Install the candidate on a real Android device and test fresh install and update-over-V1.1.0 paths.
- [ ] Smoke-test playback, player back navigation, saved library data, series/episodes, plugin catalogue browsing, Public Domain Cinema, and update checking.
- [ ] Publish the GitHub Release only after the signing and device-update checks pass.
- [ ] Confirm the V1.1.0 updater detects V1.2.0 and that Android accepts the downloaded APK as an update.

## Current verification limits

GitHub Actions compilation confirms that the Android project builds; it does not replace real-device testing. Release publication remains blocked until signing-certificate continuity and the update-over-V1.1.0 path are verified.
