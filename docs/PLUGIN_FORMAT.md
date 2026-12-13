# Plugin Repository Format (V1.2.0)

A plugin repository is a UTF-8 JSON document served directly over HTTPS. Redirects are not followed. The response must be no larger than 1 MB and must contain a top-level `plugins` array.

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

Entries without a valid ID or non-empty name are skipped. When a repository refreshes an existing ID, its newest listing replaces the older catalogue metadata for that ID.

## Hosting requirements

- Use a direct HTTPS URL.
- Serve valid JSON directly, not an HTML webpage.
- Avoid redirects; configure the final JSON endpoint as the saved URL.
- Keep the URL stable and accessible without an interactive login.
- Keep the response at or below 1 MB.

## Current limitations

V1.2.0 reads catalogue metadata only. Installing a listing saves its metadata locally; it does not download packages, verify executable code, grant permissions, or execute plugin code. Extra fields are not a supported extension API and may be ignored.
