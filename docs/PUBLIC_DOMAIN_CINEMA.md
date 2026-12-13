# Public Domain Cinema

## Catalogue inclusion
The Android catalogue queries Internet Archive movie records and includes only records whose indexed `licenseurl` matches the allowlist:
- Public Domain Mark 1.0 (HTTP or HTTPS Creative Commons URL)
- CC0 1.0 Universal (HTTP or HTTPS Creative Commons URL)

The returned license value is checked again in the app before a record is displayed. Genre filters narrow the archive query; they do not change the rights inclusion rule.

## Rights limitations
This is a filter for uploader-supplied rights metadata, not a legal certification or independent copyright review. Internet Archive does not guarantee the copyright status of uploaded items. A rights label may not cover every underlying work, soundtrack, performance, or restoration element. Copyright rules vary by country. Users should inspect the original item page and applicable local law before reusing or redistributing content.

References:
- https://archive.org/about/terms.php
- https://internetarchive.readthedocs.io/en/stable/metadata.html

## Playback and sources
Selecting Play resolves a supported video file using DRAXZIX's existing Internet Archive media resolver. Unsupported or unavailable items show a playback error through the existing player flow. Source opens the original Internet Archive item page.

The catalogue does not use TMDB and does not infer public-domain status from a film's age, upload date, title, or presence on Internet Archive.
