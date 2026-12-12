# CUYA DAILY — Integration Roadmap

## Completed (v1.0.0)
- Automatic hybrid connectivity (`NetworkMonitor.kt`) with `ACCESS_NETWORK_STATE` + `INTERNET` and non-sensitive diagnostics.
- Dynamic Content Engine foundation (`DynamicContentEngine.kt`) with HTTPS-only, SHA-256 verification, and atomic rollback.
- Open Knowledge Explorer Wave 1 (`OpenKnowledgeRepository.kt` + `OpenKnowledgeExplorerCard.kt`): **Wikipedia REST**, **Open Library**, and **OpenAlex** with offline cache fallback.
- User-mediated zero-cost Google ecosystem (`ConnectedServicesCard.kt`): SAF JSON Backup/Restore (local / Drive), Calendar `ACTION_INSERT`, Sheets RFC-4180 CSV export, Gmail `mailto:` draft composer, Maps `geo:` URI discovery.

## Wave 2 (Next Zero-Cost Candidates)
- World Bank Indicators API (economics & world literacy mini-charts).
- Our World in Data public CSV/JSON datasets.
- USGS GeoJSON public earthquake/environment discovery feed.
- Project Gutenberg / OPDS public-domain reading links.
- Crossref scholarly metadata search (with polite User-Agent pool).

## Deferred (Requires Keys, OAuth Client, or Policy Review)
- BPS WebAPI (requires owner's free BPS API key).
- NASA Open APIs (requires free API key beyond strict `DEMO_KEY` limits).
- Direct Google Drive / Calendar / Sheets OAuth2 API sync (requires Cloud OAuth client & verification; SAF/Intents cover core use cases at Rp0 today).
