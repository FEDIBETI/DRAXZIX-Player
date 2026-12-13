# TMDB Metadata Integration

## What this feature does

The Cinema & Metadata screen uses the TMDB API for movie and TV metadata only:

- Trending titles
- Popular movies
- Popular TV series
- Multi-search
- Poster artwork, overview, title and release/first-air date
- A link to the TMDB title page

TMDB results are not streaming sources. DRAXZIX does not use TMDB metadata as evidence of playback availability or copyright permission.

## Authentication

The app does not contain a shared developer credential. Each user must supply their own TMDB API Read Access Token in Settings → Metadata & Cinema. The token is sent as an HTTPS Bearer authorization header and is not written to source code or repository files.

TMDB's official application-authentication documentation describes the API Read Access Token and Bearer header:
https://developer.themoviedb.org/docs/authentication-application

The token is stored in the app's private SharedPreferences storage on the device. It is not encrypted by this implementation. Do not enter a credential you are not comfortable storing on this device; clear the field to remove the saved value. Never share the token in screenshots, issue reports, or messages.

## Attribution

The in-app screen states:

"This product uses the TMDB API but is not endorsed or certified by TMDB."

Use of TMDB data and images remains subject to TMDB's current API terms, attribution requirements, and applicable rate limits:
https://developer.themoviedb.org/docs/getting-started

## Privacy and scope

- Requests go directly from the Android app to TMDB over HTTPS.
- The app sends the user's search query and Bearer token to TMDB.
- No TMDB account session or user watchlist synchronization is implemented.
- No TMDB data is treated as a playable stream.
