# Plugin Catalogue Security

## Current V1.2.0 security boundary

DRAXZIX Player reads plugin repository metadata over HTTPS. Installing a listing records metadata on this device only. The app does not download, load, or execute third-party plugin code, scripts, native libraries, or APKs. The enabled switch is catalogue-management state; it does not activate executable code.

A repository is an independent source, not an endorsement or security review by DRAXZIX. Community listings remain visibly identified as third-party.

## Catalogue fetch protections

- Repository addresses must use HTTPS.
- HTTP redirects are not followed; publish the final HTTPS JSON endpoint directly.
- Connection and read timeouts are applied.
- Catalogue responses are limited to 1 MB, including responses without a declared content length.
- The response must be valid JSON with a top-level `plugins` array.
- Invalid entries are skipped; malformed catalogues are not installed.
- Metadata cannot grant code execution or device permissions.

These checks reduce accidental or abusive catalogue input, but do not prove that a publisher is trustworthy or that metadata is truthful.

## For users

- Add repository URLs only from sources you trust.
- Review the developer, version, description, and source before saving a listing.
- Report misleading, infringing, or unsafe listings through the in-app reporting action.
- Removing or disabling a saved listing does not affect code because catalogue entries do not execute code.

## Future executable plugins

Executable plugins are not part of this release. Before any such system is considered, it requires a separately reviewed architecture for signed packages, publisher identity, explicit least-privilege permissions, sandbox/process isolation, compatibility enforcement, revocation, update rollback, and vulnerability reporting. A catalogue signature alone would not make untrusted code safe. Do not add executable plugin capability by simply extending the current JSON format.
