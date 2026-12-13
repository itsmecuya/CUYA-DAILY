# CUYA DAILY — AI Providers, Privacy Boundaries & Billing Analysis (`v1.8.0`)

This guide explains how **CUYA DAILY** keeps AI features **100% free and offline by default (`Rp0`)**, strictly isolates authentication from paid AI APIs, protects user privacy before any byte leaves the device, and evaluates **zero-API-key end-user access** honestly.

---

## 1. Audited Code Architecture (`intelligence/`)

| Component | File | Current Role in `v1.8.0` |
| :--- | :--- | :--- |
| **`LocalRuleBasedIntelligenceProvider`** | `intelligence/IntelligenceCore.kt` | **Active Default (`Rp0`)** — deterministic local structured reflection/synthesis (`cuya_local_rules`, `ProviderCostTier.RP0_OFFLINE_FREE`, zero network, zero API key) |
| **`ModelCapabilityRegistry`** | `intelligence/IntelligenceContracts.kt` | Registers `deterministic-rules-v1` (Local), `gemini-2.5-flash` & `gemini-2.5-flash-lite` (Gemini Official), and `gpt-4o-mini` (External OpenAI-Compatible) with capability & cost metadata |
| **`GeminiOfficialApiProvider`** | `intelligence/IntelligenceProviders.kt` | HTTPS POST to `generativelanguage.googleapis.com` using Keystore-sealed user/server credential (`x-goog-api-key` or `Authorization: Bearer`) and safe `400`/`401`/`403` error sanitization |
| **`ExternalOpenAiCompatibleProvider`** | `intelligence/IntelligenceProviders.kt` | HTTPS POST to user/owner-configured `https://...` chat completions endpoint with `EXTERNAL_PROVIDER_ID` strictly isolated (`VaultBackedProviderCredentialResolver`) and safe `400`/`401`/`403` sanitization |
| **`HttpsAiHttpTransport`** | `intelligence/IntelligenceProviders.kt` | Enforces unified `verifyPublicHttpsHost()` DNS SSRF check, `instanceFollowRedirects = false`, `512 KB` response cap, `CancellationException` propagation, HTTP `429` cooldown backoff |
| **`IntelligenceRouter` & Studio `#19` Test** | `intelligence/IntelligenceCore.kt`, `ui/CuyaViewModel.kt` | Checks `ConsentScope.EXTERNAL_AI_PROVIDER`, redacts personal Vault notes (`allowPersonalNotesSummary = false`), exposes live **Test Live Connection** (`testAiProviderConnection`) in Studio `#19`, falls back cleanly to `cuya_local_rules` |
| **Dashboard Evaluator** | `connectivity/IntegrationReadiness.kt` | Marks Gemini / Other AI across **8 honest states** including `Disabled by user`, `Permission required`, `Ready for configuration`, `Blocked by cost/policy` (`rp0StrictMode`/HTTP `402`), and `Connected & verified` only after live `PROVIDER_SUCCESS` |

---

## 2. Authentication & Product Separation Matrix (Do Not Confuse These!)

A common mistake is assuming one consumer account grants developer API access. In CUYA DAILY, all six paths are strictly separate:

| Type | What It Is | Grants Gemini Developer API? | Grants OpenAI API? | Supported Path in CUYA DAILY |
| :--- | :--- | :---: | :---: | :--- |
| **1. Google OAuth Sign-In (`CredentialManager`)** | Consumer sign-in (`openid`, `profile`, `email`) for profile alias / future sync identity | **NO** (`grantsGeminiDeveloperApiAccess = false`) | **NO** | `GoogleIdentityCoordinator` (Identity only) |
| **2. Gemini Consumer Subscription** (Google AI Pro / Gemini App) | Monthly web/mobile chat subscription for human end users | **NO** (No mobile SDK/OAuth bridge exists for consumer subscriptions) | **NO** | Unsupported by vendor API rules |
| **3. ChatGPT / Claude Consumer Subscription** | Monthly consumer chat web plan | **NO** | **NO** (Billing is separate from platform API usage) | Unsupported by vendor API rules |
| **4. Gemini Developer API (`ai.google.dev` Key)** | Developer API key from Google AI Studio (`generativelanguage.googleapis.com`) | **YES** *(rate-limited free tier or Pay-As-You-Go billing on key owner's GCP project)* | **NO** | `GeminiOfficialApiProvider` via BYO Key in **Studio #19 -> Keystore Vault** |
| **5. OpenAI-Compatible API Key** | Platform API bearer token from OpenAI or compatible inference provider | **NO** | **YES** *(usage-billed to token owner)* | `ExternalOpenAiCompatibleProvider` via BYO Key in **Studio #19 -> Keystore Vault** |
| **6. Backend-Mediated Proxy (`SERVER_MEDIATED_TOKEN`)** | Owner-operated HTTPS server holding the owner's API key server-side and issuing short-lived user tokens after App Integrity/rate-limit checks | Depends on owner server proxy | Depends on owner server proxy | Supported structurally via `ExternalOpenAiCompatibleProvider` + `CredentialAuthKind.SERVER_MEDIATED_TOKEN`, **NOT provisioned/enabled** |

---

## 3. Security & Privacy Rules Enforced for AI Credentials

1. **Zero Embedded Keys**: No Gemini or OpenAI key may ever live in `app/build.gradle.kts`, `owner-integration.properties`, `BuildConfig`, XML resources, plain DataStore, JSON backups, or APK assets (`SECURITY.md`).
2. **Hardware-Backed Storage**: User-entered keys stay strictly in `AndroidKeystoreTokenVault` (`AES/GCM/NoPadding`, 256-bit key `cuya_daily_oauth_vault_v1`, `cuya_daily_oauth_vault_v1.xml` excluded from Android Auto Backup and SAF JSON exports).
3. **Dual Consent & Redaction**:
   - External calls require `ConsentScope.EXTERNAL_AI_PROVIDER`.
   - Vault personal notes require a **second** explicit opt-in (`ConsentScope.PERSONAL_NOTES_IN_AI_CONTEXT`); otherwise `IntelligenceContextAssembler` strips them before constructing the prompt and discloses the exact `ContextMinimizationReport` inside **Settings** and **Studio #19**.
4. **Zero Credential Logging**: `ServiceDiagnostics` and `IntelligenceCore` only log non-PII error codes, provider IDs, token count estimates, and latency (`<= 40` entries in memory).

---

## 4. Honest Evaluation: Keyless End-User AI vs Bring-Your-Own-Key (BYO Key)

### Does the Current BYO-Key Path Meet "Zero API Key Entry for End Users"?
**NO — explicitly NOT yet.**
- Right now (`v1.8.0` / `v1.0.0`), external generative AI providers (`gemini_official` and `external_official_provider`) work **only if the user (or owner tester) supplies an official API key in Studio #19 -> Keystore Vault**, OR points `externalAiEndpointUrl` + `SERVER_MEDIATED_TOKEN` at an owner-hosted proxy.
- If an end user installs CUYA DAILY with zero setup and zero API keys, **the Rp0 deterministic local engine (`cuya_local_rules`) runs all AI Studio cards (#01, #03, #06, #09, #10, #13, #33)** completely offline without errors. It does **not** run a cloud LLM for free without someone paying or furnishing an API key.

### What Would Be Required for Keyless End-User Cloud AI? (Owner Cost & Risk Analysis)
To let ordinary users run cloud Gemini/LLM prompts without pasting their own API keys, **someone must own the server-side API key**, which requires building and operating a backend proxy (or Firebase AI Logic + App Check + Cloud Functions/Cloud Run):

| Requirement / Risk | Details & Impact on Rp0 Goal |
| :--- | :--- |
| **1. Server-Side Proxy + Secret Manager** | Never embed an owner API key inside the APK (trivial to extract via APK decompilation). You must host an HTTPS proxy (`Cloud Run`, `Cloudflare Workers`, or `Firebase Functions`) where the key stays server-side. |
| **2. Abuse & Bot Protection** | Requires **Play Integrity API / Firebase App Check** + per-user/IP rate limits + token quotas; without this, automated scripts can drain your API quota within hours. |
| **3. Direct Owner Billing Risk (`NOT Rp0`)** | Even if Gemini Developer API free tier exists for low-volume testing/prototyping, public app traffic at scale **exceeds free RPM/RPD caps quickly** and turns into **direct metered token + egress billing** charged to the owner's Google Cloud / OpenAI card unless capped hard on the backend. |
| **4. Legal / Privacy Update** | Transmitting user prompts through an owner backend makes the owner a data processor requiring explicit server privacy disclosures, retention limits, and Play Store Data Safety updates. |

**Recommendation for `v1.8.0` (`v1.0.0`)**: Keep `cuya_local_rules` (**Rp0**) as the primary offline AI engine, support optional **BYO Key** in `AndroidKeystoreTokenVault` for power users, and **do NOT deploy a public keyless proxy unless you are ready to attach billing alerts, strict quota caps, and Play Integrity enforcement.**

---

## 5. Owner Verification Steps When Testing External AI Locally (Optional)

1. Open **Settings -> Connected Services** (or **Studio #19: Trust, Consent & AI Governance**).
2. Confirm *What Context Leaves Device?* initially shows `cuya_local_rules` (`Rp0`) and excludes Vault notes.
3. Paste your own test key from [Google AI Studio](https://aistudio.google.com/) into **Studio #19 -> Keystore Vault**, enable **Allow External AI Providers**, tap **Test Live Connection / Uji Koneksi Langsung**, and observe **Settings -> Connected Services** update from `Ready for configuration` to `Connected & verified`.
4. Immediately **Revoke Token** in Studio #19 before exporting or sharing any build/screenshot.
