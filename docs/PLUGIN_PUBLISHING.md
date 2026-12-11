# Publishing a DRAXZIX Plugin Catalogue

This guide covers publishing a **V1.0 catalogue listing**, not distributing executable plugin code.

## 1. Prepare the repository JSON

Create a JSON file containing a top-level `plugins` array. Follow [PLUGIN_FORMAT.md](PLUGIN_FORMAT.md). Validate the JSON locally before publishing.

## 2. Host it over HTTPS

Publish the JSON file at a stable HTTPS URL. Static hosting is suitable if the raw file URL returns the JSON document itself. Avoid URLs that show a repository webpage or require a login.

## 3. Test it in DRAXZIX Player

1. Open Plugin Center.
2. Select Sources.
3. Paste the HTTPS URL.
4. Choose Add & Load Source.
5. Check that the expected listing appears in Store.
6. Install the listing, then check Installed and test disable/enable and remove.

Installing in V1.0 saves the listing's metadata locally. It does not install executable code or add a content integration.

## 4. Maintain your catalogue

- Keep plugin IDs stable.
- Update version metadata when you publish a meaningful listing update.
- Keep descriptions factual and avoid unsupported capability claims.
- Remove entries that are abandoned or unsafe.
- Tell users when a listing is discontinued.

## 5. Share your source

Share the direct HTTPS JSON URL with users. Explain that it is a community catalogue and that V1.0 entries are metadata-only.

Executable plugin package publishing will be documented after DRAXZIX has a supported runtime, package format, and security review process.
