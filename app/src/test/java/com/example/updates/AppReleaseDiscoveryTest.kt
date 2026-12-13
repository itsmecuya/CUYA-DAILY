package com.example.updates

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress

class AppReleaseDiscoveryTest {

    private fun testLocalProvider(
        versionName: String = "1.0.0",
        versionCode: Int = 1,
        deviceSdkInt: Int = 34,
        hasProdSigning: Boolean = false,
    ): LocalAppVersionProvider = object : LocalAppVersionProvider {
        override fun currentVersion(): LocalAppVersionInfo = LocalAppVersionInfo(
            applicationId = AppDistributionSpecs.APPLICATION_ID,
            versionName = versionName,
            versionCode = versionCode,
            minSdk = 24,
            deviceSdkInt = deviceSdkInt,
            hasProductionUploadSigning = hasProdSigning,
            signingModeLabel = if (hasProdSigning) "uploadRelease" else "debugConfig_sandbox",
        )
    }

    private fun sampleUnsignedManifest(
        versionName: String = "1.1.0",
        versionCode: Int = 2,
        minimumSdk: Int = 24,
        apkUrl: String = "https://github.com/itsmecuya/CUYA-DAILY/releases/download/v1.1.0/cuya-daily-v1.1.0.apk",
        apkSha256: String = "a".repeat(64),
        notesUrl: String = "https://github.com/itsmecuya/CUYA-DAILY/releases/tag/v1.1.0",
        officialPageUrl: String = "https://itsme-cuya-hub.vercel.app/",
        mandatoryUpdate: Boolean = false,
        releaseChannel: String = "stable",
    ): AppReleaseManifest = AppReleaseManifest(
        versionName = versionName,
        versionCode = versionCode,
        releaseDate = "2026-12-15",
        minimumSdk = minimumSdk,
        apkDownloadUrl = apkUrl,
        apkSha256 = apkSha256,
        releaseNotesUrl = notesUrl,
        mandatoryUpdate = mandatoryUpdate,
        releaseChannel = releaseChannel,
        apkSizeBytes = 5_242_880L,
        officialDownloadPageUrl = officialPageUrl,
    )

    @Test
    fun trustedOrigins_allowOfficialWebsiteAndOwnerGithubAndRejectArbitraryOrHttpHosts() {
        assertTrue(AppDistributionSpecs.isTrustedManifestOriginUrl("https://itsme-cuya-hub.vercel.app/"))
        assertTrue(AppDistributionSpecs.isTrustedManifestOriginUrl("https://itsme-cuya-hub.vercel.app/releases/app-release-manifest.json"))
        assertTrue(AppDistributionSpecs.isTrustedManifestOriginUrl("https://github.com/itsmecuya/CUYA-DAILY/releases/latest/download/manifest.json"))
        assertTrue(AppDistributionSpecs.isTrustedManifestOriginUrl("https://raw.githubusercontent.com/itsmecuya/CUYA-DAILY/main/manifest.json"))

        // Reject HTTP, third-party repos, arbitrary hosts, userinfo, and private IPs
        assertTrue(!AppDistributionSpecs.isTrustedManifestOriginUrl("http://itsme-cuya-hub.vercel.app/manifest.json"))
        assertTrue(!AppDistributionSpecs.isTrustedManifestOriginUrl("https://github.com/attacker/CUYA-DAILY/releases/download/v2/manifest.json"))
        assertTrue(!AppDistributionSpecs.isTrustedManifestOriginUrl("https://evil.example.org/app-release-manifest.json"))
        assertTrue(!AppDistributionSpecs.isTrustedManifestOriginUrl("https://user:pass@itsme-cuya-hub.vercel.app/manifest.json"))

        assertTrue(
            AppDistributionSpecs.isTrustedApkDownloadUrl(
                "https://github.com/itsmecuya/CUYA-DAILY/releases/download/v1.1.0/cuya-daily.apk",
            ),
        )
        assertTrue(
            !AppDistributionSpecs.isTrustedApkDownloadUrl(
                "https://objects.githubusercontent.com/github-production-release-asset-123/cuya-daily.apk",
                allowGitHubCdnRedirectHost = false,
            ),
        )
        assertTrue(
            AppDistributionSpecs.isTrustedApkDownloadUrl(
                "https://release-assets.githubusercontent.com/github-production-release-asset-123/cuya-daily.apk",
                allowGitHubCdnRedirectHost = true,
            ),
        )
        assertTrue(
            !AppDistributionSpecs.isTrustedApkDownloadUrl(
                "https://github.com/itsmecuya/CUYA-DAILY/releases/download/v1.1.0/payload.dex",
            ),
        )
        assertTrue(
            !AppDistributionSpecs.isTrustedApkDownloadUrl(
                "https://untrusted-mirror.example.org/cuya-daily.apk",
            ),
        )

        // Official GitHub Releases asset redirect to GitHub CDN is allowed, but direct or non-release redirects fail closed
        val releaseOrigin = "https://github.com/itsmecuya/CUYA-DAILY/releases/latest/download/app-release-manifest.json"
        assertTrue(
            !AppDistributionSpecs.isTrustedManifestOriginUrl(
                "https://objects.githubusercontent.com/github-production-release-asset-123/app-release-manifest.json",
            ),
        )
        assertTrue(
            AppDistributionSpecs.isTrustedManifestRedirectUrl(
                releaseOrigin,
                "https://objects.githubusercontent.com/github-production-release-asset-123/app-release-manifest.json",
            ),
        )
        assertTrue(
            AppDistributionSpecs.isTrustedManifestRedirectUrl(
                releaseOrigin,
                "https://release-assets.githubusercontent.com/github-production-release-asset-123/app-release-manifest.json",
            ),
        )
        assertTrue(
            !AppDistributionSpecs.isTrustedManifestRedirectUrl(
                "https://github.com/itsmecuya/CUYA-DAILY/blob/main/manifest.json",
                "https://objects.githubusercontent.com/github-production-release-asset-123/manifest.json",
            ),
        )
        assertTrue(
            !AppDistributionSpecs.isTrustedManifestRedirectUrl(
                "https://objects.githubusercontent.com/hop1",
                "https://release-assets.githubusercontent.com/hop2",
            ),
        )
    }

    @Test
    fun manifestParser_validatesRequiredFieldsAndRejectsMalformedChecksumsOrVersions() {
        val validJson = PublisherSigningHelper.encodeAppReleaseManifestJson(sampleUnsignedManifest())
        val parsed = parseAndValidateAppReleaseManifest(validJson)
        assertTrue(parsed.isSuccess)
        val m = parsed.getOrThrow()
        assertEquals("1.1.0", m.versionName)
        assertEquals(2, m.versionCode)
        assertEquals("2026-12-15", m.releaseDate)
        assertEquals(24, m.minimumSdk)
        assertEquals("stable", m.releaseChannel)

        val badSha = PublisherSigningHelper.encodeAppReleaseManifestJson(
            sampleUnsignedManifest(apkSha256 = "not-a-sha256"),
        )
        assertTrue(parseAndValidateAppReleaseManifest(badSha).isFailure)

        val badSemver = PublisherSigningHelper.encodeAppReleaseManifestJson(
            sampleUnsignedManifest(versionName = "v1.1"),
        )
        assertTrue(parseAndValidateAppReleaseManifest(badSemver).isFailure)

        val badChannel = PublisherSigningHelper.encodeAppReleaseManifestJson(
            sampleUnsignedManifest(releaseChannel = "nightly"),
        )
        assertTrue(parseAndValidateAppReleaseManifest(badChannel).isFailure)

        val badNotesOrigin = PublisherSigningHelper.encodeAppReleaseManifestJson(
            sampleUnsignedManifest(notesUrl = "https://evil.example.org/notes"),
        )
        assertTrue(parseAndValidateAppReleaseManifest(badNotesOrigin).isFailure)

        val badOfficialPageOrigin = PublisherSigningHelper.encodeAppReleaseManifestJson(
            sampleUnsignedManifest(officialPageUrl = "http://itsme-cuya-hub.vercel.app/"),
        )
        assertTrue(parseAndValidateAppReleaseManifest(badOfficialPageOrigin).isFailure)

        val negativeSize = PublisherSigningHelper.encodeAppReleaseManifestJson(
            sampleUnsignedManifest().copy(apkSizeBytes = -1L),
        )
        assertTrue(parseAndValidateAppReleaseManifest(negativeSize).isFailure)
    }

    @Test
    fun signedReleaseDiscovery_verifiesEcdsaP256RejectsUnsignedTamperedAndUsesCacheOffline() = runBlocking {
        val keyPair = PublisherSigningHelper.generateEcdsaP256KeyPair()
        val pubB64 = PublisherSigningHelper.exportPublicKeyBase64(keyPair)
        val keyRing = TrustedKeyRing(
            listOf(
                TrustedPublisherKey(keyId = "cuya_rel_2026_01", publicKeyBase64 = pubB64),
            ),
        )

        val signed = PublisherSigningHelper.signAppReleaseManifest(
            unsignedManifest = sampleUnsignedManifest(versionName = "1.2.0", versionCode = 3),
            keyId = "cuya_rel_2026_01",
            privateKey = keyPair.private,
        )
        val signedJson = PublisherSigningHelper.encodeAppReleaseManifestJson(signed)

        var fetchCount = 0
        val fakeTransport = object : AppReleaseManifestTransport {
            override suspend fun fetchReleaseManifest(url: String): Result<String> {
                fetchCount++
                return Result.success(signedJson)
            }
        }
        val coordinator = AppReleaseDiscoveryCoordinator(
            localVersionProvider = testLocalProvider(versionName = "1.0.0", versionCode = 1),
            transport = fakeTransport,
            keyRing = keyRing,
            signaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
            cacheTtlMs = 60_000L,
        )

        val originUrl = "https://itsme-cuya-hub.vercel.app/releases/app-release-manifest.json"
        val res1 = coordinator.checkForAppRelease(
            manifestUrl = originUrl,
            isOnline = true,
            nowEpochMs = 1_000_000L,
        )
        assertEquals(AppReleaseCheckStatus.UPDATE_AVAILABLE, res1.status)
        assertEquals("cuya_rel_2026_01", res1.verifiedKeyId)
        assertEquals(1, fetchCount)
        assertEquals(false, res1.fromCache)

        // Second check inside TTL hits cache even while offline without re-fetching
        val resCachedOffline = coordinator.checkForAppRelease(
            manifestUrl = originUrl,
            isOnline = false,
            nowEpochMs = 1_010_000L,
        )
        assertEquals(AppReleaseCheckStatus.UPDATE_AVAILABLE, resCachedOffline.status)
        assertEquals(true, resCachedOffline.fromCache)
        assertEquals(1, fetchCount)

        // Unsigned manifest must fail closed
        val unsignedJson = PublisherSigningHelper.encodeAppReleaseManifestJson(sampleUnsignedManifest())
        val unsignedCoordinator = AppReleaseDiscoveryCoordinator(
            localVersionProvider = testLocalProvider(),
            transport = object : AppReleaseManifestTransport {
                override suspend fun fetchReleaseManifest(url: String): Result<String> =
                    Result.success(unsignedJson)
            },
            keyRing = keyRing,
            signaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
        )
        val resUnsigned = unsignedCoordinator.checkForAppRelease(originUrl, isOnline = true)
        assertEquals(AppReleaseCheckStatus.SIGNATURE_OR_ORIGIN_REJECTED, resUnsigned.status)

        // Tampered APK SHA-256 breaks signature verification
        val tamperedSignedJson = PublisherSigningHelper.encodeAppReleaseManifestJson(
            signed.copy(apkSha256 = "b".repeat(64)),
        )
        val tamperCoordinator = AppReleaseDiscoveryCoordinator(
            localVersionProvider = testLocalProvider(),
            transport = object : AppReleaseManifestTransport {
                override suspend fun fetchReleaseManifest(url: String): Result<String> =
                    Result.success(tamperedSignedJson)
            },
            keyRing = keyRing,
            signaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
        )
        val resTamper = tamperCoordinator.checkForAppRelease(originUrl, isOnline = true)
        assertEquals(AppReleaseCheckStatus.SIGNATURE_OR_ORIGIN_REJECTED, resTamper.status)
    }

    @Test
    fun antiRollbackIncompatibleSdkAndPostUpgradeDetectionWorkSafely() = runBlocking {
        val keyPair = PublisherSigningHelper.generateEcdsaP256KeyPair()
        val pubB64 = PublisherSigningHelper.exportPublicKeyBase64(keyPair)
        val keyRing = TrustedKeyRing(
            listOf(TrustedPublisherKey(keyId = "cuya_rel_2026_01", publicKeyBase64 = pubB64)),
        )
        val originUrl = "https://github.com/itsmecuya/CUYA-DAILY/releases/latest/download/app-release-manifest.json"

        // Downgrade attempt (remote versionCode 1 < installed versionCode 5)
        val olderManifest = PublisherSigningHelper.signAppReleaseManifest(
            unsignedManifest = sampleUnsignedManifest(versionName = "1.0.0", versionCode = 1),
            keyId = "cuya_rel_2026_01",
            privateKey = keyPair.private,
        )
        val downgradeCoord = AppReleaseDiscoveryCoordinator(
            localVersionProvider = testLocalProvider(versionName = "1.5.0", versionCode = 5),
            transport = object : AppReleaseManifestTransport {
                override suspend fun fetchReleaseManifest(url: String): Result<String> =
                    Result.success(PublisherSigningHelper.encodeAppReleaseManifestJson(olderManifest))
            },
            keyRing = keyRing,
        )
        val downgradeRes = downgradeCoord.checkForAppRelease(
            manifestUrl = originUrl,
            isOnline = true,
            lastSeenVersionCode = 3,
        )
        assertEquals(AppReleaseCheckStatus.ANTI_ROLLBACK_REJECTED, downgradeRes.status)
        assertNotNull(downgradeRes.upgradeDetected)
        assertEquals(3, downgradeRes.upgradeDetected?.previousVersionCode)
        assertEquals(5, downgradeRes.upgradeDetected?.newVersionCode)

        // Higher minimumSdk (35) on device SDK 30 flags incompatible gracefully
        val newerSdkManifest = PublisherSigningHelper.signAppReleaseManifest(
            unsignedManifest = sampleUnsignedManifest(versionName = "2.0.0", versionCode = 6, minimumSdk = 35),
            keyId = "cuya_rel_2026_01",
            privateKey = keyPair.private,
        )
        val sdkCoord = AppReleaseDiscoveryCoordinator(
            localVersionProvider = testLocalProvider(versionName = "1.5.0", versionCode = 5, deviceSdkInt = 30),
            transport = object : AppReleaseManifestTransport {
                override suspend fun fetchReleaseManifest(url: String): Result<String> =
                    Result.success(PublisherSigningHelper.encodeAppReleaseManifestJson(newerSdkManifest))
            },
            keyRing = keyRing,
        )
        val sdkRes = sdkCoord.checkForAppRelease(originUrl, isOnline = true)
        assertEquals(AppReleaseCheckStatus.INCOMPATIBLE_DEVICE_SDK, sdkRes.status)

        // Blank manifest URL defaults cleanly to LOCAL_VERSION_ONLY
        val localRes = sdkCoord.checkForAppRelease(manifestUrl = "", isOnline = false, lastSeenVersionCode = 5)
        assertEquals(AppReleaseCheckStatus.LOCAL_VERSION_ONLY, localRes.status)
        assertNull(localRes.upgradeDetected)
    }

    @Test
    fun httpsReleaseTransport_blocksSsrfPrivateResolutionAndUntrustedOriginsBeforeSocket() = runBlocking {
        val ssrfTransport = HttpsAppReleaseManifestTransport(
            hostAddressResolver = { listOf(InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1))) },
        )
        val ssrfRes = ssrfTransport.fetchReleaseManifest("https://itsme-cuya-hub.vercel.app/manifest.json")
        assertTrue(ssrfRes.isFailure)

        val badOriginRes = ssrfTransport.fetchReleaseManifest("https://attacker.example.com/manifest.json")
        assertTrue(badOriginRes.isFailure)
    }
}
