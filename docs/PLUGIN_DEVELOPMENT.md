# DRAXZIX Player — Plugin Creator Guide

Welcome to the DRAXZIX Player community plugin catalogue!

## Important: what plugins mean in V1.0

The V1.0 Plugin Center is a **catalogue and metadata manager**. It can load listings from HTTPS JSON repositories and let users install, enable, disable, and remove those listings locally.

**V1.0 does not execute downloaded plugin code.** A catalogue entry is not an installed executable extension, and it cannot add a streaming provider, source browser, or new player functionality yet. The executable plugin runtime and public extension APIs are future-version work.

## Create a catalogue listing

1. Choose a unique plugin ID using letters, numbers, dots, underscores, or hyphens. Keep it between 2 and 100 characters, for example `community.example`.
2. Pick a clear display name.
3. Write a short, accurate description.
4. Set a version and author.
5. Add the entry to your repository's JSON file as shown in [PLUGIN_FORMAT.md](PLUGIN_FORMAT.md).

## Test your repository

- Validate the JSON syntax before publishing.
- Ensure the document has a top-level `plugins` array.
- Ensure each entry has a valid `id` and a non-empty `name`.
- Host the JSON at a stable HTTPS URL that can be fetched without signing in.
- Add that URL in DRAXZIX Player → Plugin Center → Sources.
- Confirm that the listing appears in Store and can be installed and removed.

The current app parser reads `id` and `name` as required fields. It reads `description`, `version`, and `author` as optional metadata, defaulting version to `1.0.0` and author to `Community`.

## Publish and maintain

Publish the JSON file at a stable HTTPS address and share that address with users. Keep IDs stable across updates, update the version when metadata changes, and remove listings that are no longer maintained. See [PLUGIN_PUBLISHING.md](PLUGIN_PUBLISHING.md).

## Creator checklist

- [ ] I control or have permission to publish this listing.
- [ ] The plugin ID is unique and follows the supported format.
- [ ] The name and description are accurate.
- [ ] The repository JSON is valid and publicly fetchable over HTTPS.
- [ ] I have tested the source URL in DRAXZIX Player.
- [ ] I have not claimed that a V1.0 listing executes code or provides unsupported functionality.

## Future plugin runtime

When executable plugins are supported, DRAXZIX will publish a versioned API, compatibility rules, packaging specification, permissions model, and migration guide. Do not build against imagined APIs or assume that a V1.0 catalogue entry will automatically become executable in a future release.
