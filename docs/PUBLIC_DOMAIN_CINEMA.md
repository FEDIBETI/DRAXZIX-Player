# Public Domain Cinema — Rights-Labelled Catalogue

## Catalogue inclusion rule

The current catalogue searches Internet Archive movie records and includes only records whose indexed `licenseurl` matches one of these exact Creative Commons identifiers:

- Public Domain Mark 1.0
  - http://creativecommons.org/publicdomain/mark/1.0/
  - https://creativecommons.org/publicdomain/mark/1.0/
- CC0 1.0 Universal
  - http://creativecommons.org/publicdomain/zero/1.0/
  - https://creativecommons.org/publicdomain/zero/1.0/

The screen displays the matching rights label and any uploader-supplied rights statement returned by the catalogue. It links to the Internet Archive item page and can attempt playback through the existing Internet Archive resolver.

## Important rights limitation

This is a rights-metadata filter, not a legal certification or independent copyright review.

Internet Archive explains that rights statements and license metadata are often provided by uploaders and that it cannot guarantee the copyright status of items in its collections:
https://archive.org/about/terms.php
https://internetarchive.readthedocs.io/en/stable/metadata.html

A Public Domain Mark or CC0 label in an item's metadata is evidence of the uploader's declared status, not proof that every element in the item is free of third-party rights. Copyright rules and term lengths differ by jurisdiction. Users must review the original item page and applicable local law before reuse or redistribution.

## Technical behavior

- Queries Internet Archive Advanced Search for movie records with the allowlisted license URLs.
- Rechecks the returned license URL against the allowlist before displaying a result.
- Does not infer public-domain status from the upload year, title, age, collection, or mere presence on Internet Archive.
- Does not list ordinary Creative Commons licenses as public domain.
- Playback is attempted only after the user selects a result; the existing resolver chooses a supported video file.
- A catalogue listing may still fail playback if the item has no supported video file.

## Future review

Before describing this catalogue as independently verified, DRAXZIX would need a documented item-by-item rights review, including source provenance, jurisdiction, underlying works, music, performances, and restoration elements. The current UI deliberately avoids that stronger claim.
