# Plugin Repository Format (V1.0)

A plugin repository is a UTF-8 JSON document served over HTTPS. The document must contain a top-level `plugins` array.

## Example

```json
{
  "plugins": [
    {
      "id": "community.example",
      "name": "Example Plugin",
      "description": "A sample DRAXZIX catalogue listing.",
      "version": "1.0.0",
      "author": "Community"
    }
  ]
}
```

## Fields

| Field | Required | Rules / behavior |
|---|---|---|
| `id` | Yes | 2–100 characters; letters, numbers, dot, underscore, hyphen |
| `name` | Yes | Must not be blank |
| `description` | No | Short description; defaults to empty |
| `version` | No | Display metadata; defaults to `1.0.0` |
| `author` | No | Display metadata; defaults to `Community` |

Each entry must be a JSON object. Entries without a valid ID or non-empty name are skipped by the current app parser.

## Hosting requirements

- Use an HTTPS URL.
- Serve valid JSON directly (not an HTML webpage).
- Keep the URL stable and accessible without an interactive login.
- Set a reasonable response size and avoid unnecessary redirects.

## Current limitations

V1.0 reads catalogue metadata only. It does not read code URLs, download plugin packages, verify signatures, or execute plugin code. Extra fields are not a supported extension API and may be ignored.
