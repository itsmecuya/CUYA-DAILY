# CUYA DAILY — Developer Identity & Authentic Assets (`v1.6.0`)

## 1. Authentic Binary Assets (Byte-Exact, Unmodified Originals)
Only author-supplied binary assets are bundled for Developer Identity & Voluntary Support:

| Asset Resource | File Path | Size (Bytes) | Exact SHA-256 Digest | Rendering Policy |
| :--- | :--- | :--- | :--- | :--- |
| `@drawable/dev_cuya_logo` | `app/src/main/res/drawable/dev_cuya_logo.png` | `49,967 B` | `a83bf424bd8fb90fa005986cc5433e3a4ea34ed2ef3377cf84f8e574e890f680` | `ContentScale.Fit`, subsampled bitmap decoding (`decodeSampledDrawableBitmap`), untouched pixel data |
| `@drawable/dev_cuya_qris` | `app/src/main/res/drawable/dev_cuya_qris.jpg` | `215,093 B` | `5b19eafb5ca4277574bb4b8807a9d3e9bfe715d595831e39f18ed8d8dddd4061` | `ContentScale.Fit` on clean crisp white quiet-zone container; full-screen zoom modal; zero overlays or cropping |

Verified by `DeveloperIdentityTest.importedDeveloperDrawables_matchAuthenticSha256ByteForByte()`.

## 2. Verified Developer Identity (`DeveloperIdentitySpec`)
- **Developer Name**: `SURYA ALFARIZKY`
- **Handle**: `@ITSME.CUYA`
- **Location**: `Bandar Lampung, Indonesia`
- **QRIS Merchant Label**: `PapSky`` (`NMID : ID1022193763185`)

### Verified External Links (9 Exact URLs)
1. Website Portfolio: `https://itsmecuya.vercel.app/`
2. WhatsApp Channel: `https://whatsapp.com/channel/0029Vb9lh6PC6Zvq7Mq3H40d`
3. WhatsApp Community: `https://chat.whatsapp.com/JPFnTYtMgWk3ZTT5zk7q7d?s=cl&p=a&iam=2`
4. WhatsApp Contact: `https://wa.me/628172300004`
5. Instagram: `https://www.instagram.com/itsme.cuya/`
6. TikTok: `https://www.tiktok.com/@itsme.cuya`
7. YouTube: `https://www.youtube.com/@ITSME-CUYA`
8. Trakteer (Voluntary Support): `https://trakteer.id/itsme.cuya`
9. Saweria (Voluntary Support): `https://saweria.co/halocuya`

## 3. Navigation, Entry Points & Zero-Lock Rp0 Guarantee
- **Entry Points**: Accessible cleanly via `DeveloperProfileCompactCard` (`testTag("open_developer_profile_card")`) inside **Profile** and **Settings → About Application**, as well as `DeveloperLogoMark` in **Onboarding**.
- **Navigation Persistence**: Registered as `RouteState.DeveloperProfile` in `CuyaNavigation.kt` with `Saver` Bundle persistence and `BackHandler`.
- **Voluntary Support Policy**: Supports `Rp0` lock strictly — every lesson, simulation, Expansion Studio (`#01`–`#38`), and offline intelligence engine remains 100% free and unlocked without donation, login, ads, or paywalls.
