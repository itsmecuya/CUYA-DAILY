# CUYA DAILY — Open Knowledge Source Registry

> **Governance Rule**: Never treat "public homepage" as equivalent to "free API" or "free to redistribute". Each source below distinguishes access, license, attribution, and integration status.

| ID | Source | Life Area | Access / Auth | Status | License / Attribution | Integration |
| --- | --- | --- | --- | --- | --- | --- |
| `wikipedia` | Wikipedia REST Summary + MediaWiki Search API fallback (`id`/`en`) | All 6 Areas | Public HTTPS, no key | `VERIFIED_FREE` / `ATTRIBUTION_REQUIRED` | CC BY-SA 4.0 (attribution required) | **Implemented (Wave 1 + fallback & 14d cache)** |
| `open_library` | Open Library Search API | Books & Reading | Public HTTPS, no key | `FREE_WITH_LIMITS` | Metadata only; verify individual book rights | **Implemented (Wave 1 + 14d cache)** |
| `openalex` | OpenAlex Works API | Science & Research | Public HTTPS, no key (polite pool recommended) | `OPEN_DATA` / `VERIFIED_FREE` | CC0 scholarly metadata | **Implemented (Wave 1 + abstract & DOI HTTPS)** |
| `wikimedia_commons` | Wikimedia Commons API | Culture, Science, Visuals | Public HTTPS | `ATTRIBUTION_REQUIRED` | Per-file license (CC / Public Domain) | Planned (Wave 2) |
| `project_gutenberg` | Project Gutenberg / OPDS | Books & Reading | Public catalogs | `PUBLIC_DOMAIN` | US public domain (verify local jurisdiction) | Planned (Wave 2) |
| `world_bank` | World Bank Indicators API | World, Money, Economics | Public HTTPS, no key | `OPEN_DATA` | CC BY 4.0 (attribution required) | Planned (Wave 2) |
| `our_world_in_data` | Our World in Data CSV/JSON | Science, World, Civics | Public GitHub/HTTPS | `OPEN_DATA` / `ATTRIBUTION_REQUIRED` | CC BY 4.0 | Planned (Wave 2) |
| `bps_indonesia` | BPS WebAPI (`webapi.bps.go.id`) | Indonesia & Civics | Requires free BPS API key | `FREE_WITH_API_KEY` | Attribution to BPS Indonesia | Deferred (key required) |
| `nasa_open_apis` | NASA Open APIs | Science & Space | `DEMO_KEY` limited / free key | `FREE_WITH_API_KEY` | Public domain (check NASA media guidelines) | Deferred (key required) |
| `crossref` | Crossref REST API | Science & Research | Public HTTPS, polite pool | `FREE_WITH_LIMITS` | Metadata only; publisher owns full text | Planned (Wave 2) |
| `usgs` | USGS GeoJSON Feeds | Environment & Science | Public HTTPS, no key | `PUBLIC_DOMAIN` / `OPEN_DATA` | US Government public data | Planned (Wave 2) |
| `met_open_access` | The Met Museum Open Access | Culture, Art, History | Public HTTPS, no key | `PUBLIC_DOMAIN` | CC0 for designated Open Access works | Planned (Wave 3) |
| `mdn_docs` | MDN Web Docs (GitHub/Content) | Digital Intelligence | Public GitHub | `ATTRIBUTION_REQUIRED` | CC BY-SA 2.5 (content) / MPL-2.0 (code) | Reference only |
| `google_drive_direct` | Google Drive API (Direct OAuth) | Backup / Sync | OAuth2 required | `UNVERIFIED` (deferred) | Requires Cloud OAuth setup | Deferred (SAF active) |
