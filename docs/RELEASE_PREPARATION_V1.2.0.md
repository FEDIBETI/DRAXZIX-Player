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

## V1.1.0 signing finding and safe transition

The published V1.1.0 APK was verified against the GitHub Actions artifact from the V1.1.0 build: both have SHA-256
`40f782f577a87b228bf66d81f57a240ba74341d8c67f5706809dcd67e7aed03c`.
Its Android signing certificate is the auto-generated Android Debug certificate with SHA-256 fingerprint
`2D:D0:34:0F:47:F7:D8:23:29:45:5A:AE:C3:FE:1B:B3:A8:B7:28:14:FB:A9:FE:2A:38:38:9F:E0:60:A0:7A:E1`.

The V1.2.0 CI debug APK has a different Android Debug certificate fingerprint:
`58:19:E6:01:3F:D2:8F:FD:A4:AB:08:22:92:A0:7A:E3:5D:1B:C6:17:B8:1C:AD:1A:6D:73:AB:7F:2A:57:92:06`.
The V1.1.0 private debug key was not retained by the CI workflow, so V1.2.0 cannot safely be signed as an in-place update to V1.1.0.

To avoid asking users to uninstall V1.1.0 or risk losing its local data, V1.2.0 uses a separate permanent Android package ID: `com.draxzix.player.android`. It installs alongside V1.1.0. The old app and its data remain intact; V1.2.0 starts with its own fresh app data. The V1.1.0 updater can offer the V1.2.0 APK, but Android will install it as a second app, not replace V1.1.0.

## Permanent V1.2+ signing setup

The Android build supports a persistent release keystore through these GitHub Actions repository secrets:

| Secret name | Value |
| --- | --- |
| `RELEASE_KEYSTORE_BASE64` | Base64-encoded contents of the private keystore file |
| `RELEASE_KEYSTORE_PASSWORD` | Keystore password |
| `RELEASE_KEY_ALIAS` | Alias of the signing key |
| `RELEASE_KEY_PASSWORD` | Password for the signing key |

Add them under the repository's **Settings → Secrets and variables → Actions → New repository secret**. Do not paste credentials into issues, pull requests, chat, source files, or workflow logs. Keep a secure offline backup of the keystore; GitHub secrets are not a backup. Never regenerate the key for later V1.2.x releases.

The workflow checks whether all four secrets are present. If they are, it writes the keystore only to the temporary GitHub runner directory, builds the signed release APK, and verifies its signature. If they are absent, CI still builds an unsigned release APK for compilation validation and labels it as unsigned. No signing secret is required for ordinary pull-request checks.

## Release gate checklist

- [ ] Latest development-branch Android build completes successfully.
- [ ] Review the merged feature set and confirm no accidental scope changes.
- [ ] Set the final app version name to `1.2.0` and confirm the version code is greater than V1.1.0.
- [ ] Create and securely back up a permanent V1.2+ signing keystore.
- [ ] Configure all four protected GitHub Actions secrets listed above.
- [ ] Confirm CI reports signature verification passed and produces a signed APK.
- [ ] Verify that the signed V1.2.0 APK installs alongside V1.1.0 without uninstalling it.
- [ ] Smoke-test playback, player back navigation, saved library data, series/episodes, plugin catalogue browsing, Public Domain Cinema, and update checking.
- [ ] Publish the GitHub Release only after signing and real-device checks pass.
- [ ] Verify that later V1.2.x updates install over the V1.2.0 app using the same signing key.

## Current verification limits

GitHub Actions compilation confirms that the Android project builds; it does not replace real-device testing. V1.2.0 release publication remains blocked until permanent signing is configured and the signed APK is tested on an Android device.
