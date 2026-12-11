# Plugin Catalogue Security

## V1.0 security boundary

DRAXZIX Player V1.0 fetches JSON catalogue metadata over HTTPS. It does not execute downloaded plugin code. Adding a repository does not mean the repository is trusted, endorsed, or reviewed by the DRAXZIX maintainers.

## For catalogue maintainers

- Publish only listings you have permission to distribute.
- Use HTTPS and keep the JSON endpoint under your control.
- Do not include secrets, access tokens, private URLs, or personal information.
- Do not misrepresent what a listing does.
- Remove compromised or misleading entries promptly.

## For users

- Add repository URLs only from sources you trust.
- Review plugin names, authors, and descriptions before installing a listing.
- Remember that installation in V1.0 saves metadata only; it does not grant code execution.

## Future executable plugins

Before executable plugins are introduced, the project must define a permission model, package verification/signing, compatibility rules, sandboxing/isolation, update behavior, and a vulnerability reporting process. These controls are not provided by the V1.0 catalogue manager.
