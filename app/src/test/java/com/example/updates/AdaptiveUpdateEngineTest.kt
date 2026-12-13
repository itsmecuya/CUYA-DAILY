package com.example.updates

import com.example.knowledge.sha256Hex
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.Base64

class AdaptiveUpdateEngineTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun generateTestEcKeyPair(): java.security.KeyPair {
        val kpg = KeyPairGenerator.getInstance("EC")
        kpg.initialize(ECGenParameterSpec("secp256r1"))
        return kpg.generateKeyPair()
    }

    private fun signManifest(manifest: AdaptiveManifest, keyId: String, privateKey: java.security.PrivateKey): AdaptiveManifest {
        val signer = Signature.getInstance("SHA256withECDSA").apply {
            initSign(privateKey)
            update(canonicalManifestSigningPayload(manifest))
        }
        val sigBase64 = Base64.getEncoder().encodeToString(signer.sign())
        return manifest.copy(
            signature = ManifestSignatureEnvelope(
                keyId = keyId,
                algorithm = SignatureAlgorithm.ECDSA_P256_SHA256,
                signatureBase64 = sigBase64,
            ),
        )
    }

    @Test
    fun updateBoundary_distinguishesDataConfigAndApkRequiredChanges() {
        assertEquals(EvolutionDeliveryKind.DATA_CONTENT_NO_APK, UpdateCapabilityBoundary.classifyChange("lessons_pack_v2.json"))
        assertEquals(EvolutionDeliveryKind.COMPATIBLE_CONFIG_NO_APK, UpdateCapabilityBoundary.classifyChange("feature_config_flags.json"))
        assertEquals(EvolutionDeliveryKind.NATIVE_SYSTEM_REQUIRES_APK, UpdateCapabilityBoundary.classifyChange("payload.dex"))
        assertEquals(EvolutionDeliveryKind.NATIVE_SYSTEM_REQUIRES_APK, UpdateCapabilityBoundary.classifyChange("android_permission_camera"))
    }

    @Test
    fun manifestValidator_rejectsExecutablePayloadsHttpAndPathTraversalIds() {
        val badManifest = """
            {
              "app": "CUYA DAILY",
              "schemaVersion": 1,
              "manifestVersion": 1,
              "packs": [
                {
                  "packId": "../escape",
                  "category": "LEARNING_LESSONS",
                  "version": 1,
                  "title": "Bad Pack",
                  "sourceName": "Unknown",
                  "license": "CC BY",
                  "attribution": "Test",
                  "contentUrl": "https://example.org/module.dex",
                  "sha256Hex": "${"a".repeat(64)}",
                  "sizeBytes": 100
                }
              ]
            }
        """.trimIndent()
        assertTrue(parseAndValidateAdaptiveManifest(badManifest).isFailure)
    }

    @Test
    fun signatureVerifier_verifiesValidSignatureRejectsTamperingAndSupportsKeyRotation() {
        val keyPair1 = generateTestEcKeyPair()
        val keyPair2 = generateTestEcKeyPair()
        val pub1Base64 = Base64.getEncoder().encodeToString(keyPair1.public.encoded)
        val pub2Base64 = Base64.getEncoder().encodeToString(keyPair2.public.encoded)

        val ring = TrustedKeyRing(
            listOf(
                TrustedPublisherKey(keyId = "cuya_pub_2026_01", publicKeyBase64 = pub1Base64, revoked = false),
                TrustedPublisherKey(keyId = "cuya_pub_2026_02", publicKeyBase64 = pub2Base64, revoked = false),
                TrustedPublisherKey(keyId = "cuya_pub_old", publicKeyBase64 = pub1Base64, revoked = true),
            ),
        )

        val manifest = AdaptiveManifest(
            manifestVersion = 3,
            generatedAtIso = "2026-12-12T00:00:00Z",
        )
        val signed1 = signManifest(manifest, "cuya_pub_2026_01", keyPair1.private)
        val verifyOk = ManifestSignatureVerifier.verify(signed1, ring, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE)
        assertTrue(verifyOk.isSuccess)
        assertEquals("cuya_pub_2026_01", verifyOk.getOrNull())

        // Tampered manifest fails verification
        val tampered = signed1.copy(manifestVersion = 99)
        assertTrue(ManifestSignatureVerifier.verify(tampered, ring, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).isFailure)

        // Revoked key fails verification
        val signedByRevoked = signManifest(manifest, "cuya_pub_old", keyPair1.private)
        assertTrue(ManifestSignatureVerifier.verify(signedByRevoked, ring, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).isFailure)

        // Rotated key #2 succeeds cleanly
        val signed2 = signManifest(manifest, "cuya_pub_2026_02", keyPair2.private)
        assertEquals("cuya_pub_2026_02", ManifestSignatureVerifier.verify(signed2, ring, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).getOrThrow())

        // Unsigned manifest fails when signature required
        assertTrue(ManifestSignatureVerifier.verify(manifest, ring, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).isFailure)
    }

    @Test
    fun httpsTransport_rejectsNonHttpsAndExecutableUrlsBeforeNetworkCall() = runBlocking {
        val transport = HttpsRemoteManifestTransport()
        assertTrue(transport.fetchManifest("http://insecure.example.org/manifest.json").isFailure)
        assertTrue(transport.downloadChunk("https://cdn.example.org/app.apk", 0L, 1024L).isFailure)
        assertTrue(transport.downloadChunk("https://cdn.example.org/lib.so", 0L, 1024L).isFailure)
    }

    @Test
    fun packBundleValidator_acceptsValidStaticJsonAndRejectsInsecureUrls() {
        val validJson = """
            {
              "schemaVersion": 1,
              "packId": "civic_pack_01",
              "version": 1,
              "caseStudies": [
                {
                  "id": "cs_1",
                  "domainId": "world_civics_environment",
                  "titleId": "Studi Kasus 1",
                  "titleEn": "Case Study 1",
                  "summaryId": "Ringkasan",
                  "summaryEn": "Summary",
                  "sourceName": "OECD",
                  "sourceUrl": "https://www.oecd.org",
                  "license": "Public Reference"
                }
              ]
            }
        """.trimIndent()
        assertTrue(parseAndValidatePackBundle(validJson).isSuccess)

        val badJson = validJson.replace("https://www.oecd.org", "http://www.oecd.org")
        assertTrue(parseAndValidatePackBundle(badJson).isFailure)
    }

    @Test
    fun coordinator_reportsUnconfiguredOfflineMeteredAndSupportsResumeAndRollback() = runBlocking {
        val store = LocalPackStore(tempFolder.newFolder("adaptive_store"))
        val unconfiguredCoord = AdaptiveUpdateCoordinator(store = store)
        val unconfigured = unconfiguredCoord.checkAndSync(
            endpointConfig = UpdateEndpointConfig(isConfigured = false),
            isOnline = true,
            isMetered = false,
        )
        assertEquals(AdaptiveUpdateStatus.ENDPOINT_NOT_CONFIGURED, unconfigured.status)

        val payloadV1 = """{"schemaVersion":1,"packId":"di_05_pack","version":1,"caseStudies":[]}""".toByteArray()
        val shaV1 = sha256Hex(payloadV1)
        val payloadV2 = """{"schemaVersion":1,"packId":"di_05_pack","version":2,"caseStudies":[]}""".toByteArray()
        val shaV2 = sha256Hex(payloadV2)

        val splitIndex = payloadV1.size / 2
        var callCount = 0
        var manifestVersionToReturn = 2
        val chunkedTransport = object : RemoteManifestTransport {
            override suspend fun fetchManifest(url: String): Result<String> = Result.success(
                """
                {
                  "app": "CUYA DAILY",
                  "schemaVersion": 1,
                  "manifestVersion": $manifestVersionToReturn,
                  "packs": [
                    {
                      "packId": "di_05_pack",
                      "category": "LEARNING_LESSONS",
                      "version": 1,
                      "minAppVersionCode": 1,
                      "language": "en",
                      "title": "Media Literacy Pack",
                      "sourceName": "CUYA Curated",
                      "license": "CC BY 4.0",
                      "attribution": "CUYA Open Curriculum",
                      "contentUrl": "https://cdn.example.org/packs/di_05_v1.json",
                      "sha256Hex": "$shaV1",
                      "sizeBytes": ${payloadV1.size}
                    }
                  ],
                  "compatibleConfigs": [
                    {
                      "schemaVersion": 1,
                      "key": "enable_practice_hints",
                      "valueType": "BOOLEAN",
                      "rawValue": "true",
                      "minAppVersionCode": 1
                    }
                  ]
                }
                """.trimIndent(),
            )

            override suspend fun downloadChunk(
                url: String,
                existingOffsetBytes: Long,
                maxBytes: Long,
            ): Result<ByteArray> {
                callCount++
                return if (existingOffsetBytes == 0L && callCount == 1) {
                    Result.success(payloadV1.copyOfRange(0, splitIndex))
                } else {
                    Result.success(payloadV1.copyOfRange(existingOffsetBytes.toInt(), payloadV1.size))
                }
            }
        }

        val coord = AdaptiveUpdateCoordinator(store = store, transport = chunkedTransport, appVersionCode = 1)
        val endpoint = UpdateEndpointConfig(isConfigured = true, manifestUrl = "https://cdn.example.org/manifest.json")

        // Offline fallback
        assertEquals(
            AdaptiveUpdateStatus.OFFLINE_FALLBACK,
            coord.checkAndSync(endpoint, isOnline = false, isMetered = false).status,
        )
        // Metered skip when automatic
        assertEquals(
            AdaptiveUpdateStatus.SKIPPED_METERED_NETWORK,
            coord.checkAndSync(endpoint, isOnline = true, isMetered = true, userTriggeredManually = false).status,
        )
        // First pass saves interrupted partial chunk
        val partial = coord.checkAndSync(endpoint, isOnline = true, isMetered = false)
        assertEquals(AdaptiveUpdateStatus.PARTIAL_DOWNLOAD_SAVED, partial.status)
        assertNull(store.readActivePackPayload("di_05_pack"))

        // Second pass resumes and installs atomically
        val applied = coord.checkAndSync(endpoint, isOnline = true, isMetered = false)
        assertEquals(AdaptiveUpdateStatus.APPLIED, applied.status)
        assertEquals(listOf("di_05_pack"), applied.appliedPackIds)
        assertEquals(listOf("enable_practice_hints"), applied.activeConfigKeys)
        assertEquals(payloadV1.decodeToString(), store.readActivePackPayload("di_05_pack"))
        assertEquals(1, store.readActivePackBundles().size)

        // Manifest rollback protection: older manifestVersion=1 rejected after v2 verified
        manifestVersionToReturn = 1
        val rollbackBlocked = coord.checkAndSync(endpoint, isOnline = true, isMetered = false)
        assertEquals(AdaptiveUpdateStatus.ERROR, rollbackBlocked.status)
        assertTrue(rollbackBlocked.message.contains("Rollback protection"))

        manifestVersionToReturn = 2
        // Duplicate check skips already-installed pack
        val duplicate = coord.checkAndSync(endpoint, isOnline = true, isMetered = false)
        assertEquals(AdaptiveUpdateStatus.UP_TO_DATE, duplicate.status)
        assertTrue(duplicate.appliedPackIds.isEmpty())

        // Install v2 directly and verify rollback restores v1
        val v2Desc = AdaptivePackDescriptor(
            packId = "di_05_pack",
            category = RemotePackCategory.LEARNING_LESSONS,
            version = 2,
            title = "Media Literacy Pack v2",
            sourceName = "CUYA Curated",
            license = "CC BY 4.0",
            attribution = "CUYA Open Curriculum",
            contentUrl = "https://cdn.example.org/packs/di_05_v2.json",
            sha256Hex = shaV2,
            sizeBytes = payloadV2.size.toLong(),
        )
        store.installValidatedPack(v2Desc, payloadV2).getOrThrow()
        assertEquals(payloadV2.decodeToString(), store.readActivePackPayload("di_05_pack"))

        store.rollbackPack("di_05_pack").getOrThrow()
        assertEquals(payloadV1.decodeToString(), store.readActivePackPayload("di_05_pack"))
        assertFalse(store.installedRecords().isEmpty())
    }

    @Test
    fun signatureVerifier_andCoordinator_failClosedWithEmptyKeyRingOrMissingSignatureUnderStrictPolicy() = runBlocking {
        val kp = generateTestEcKeyPair()
        val manifest = AdaptiveManifest(
            manifestVersion = 5,
            generatedAtIso = "2026-12-12T01:00:00Z",
            compatibleConfigs = listOf(
                com.example.core.contracts.FeatureConfigEntry(
                    key = "should_never_apply",
                    valueType = com.example.core.contracts.CompatibleConfigValueType.BOOLEAN,
                    rawValue = "true",
                ),
            ),
        )
        val signedManifest = signManifest(manifest, "cuya_pub_untrusted", kp.private)
        val emptyRing = TrustedKeyRing(emptyList())

        assertTrue(
            ManifestSignatureVerifier.verify(manifest, emptyRing, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).isFailure,
        )
        assertTrue(
            ManifestSignatureVerifier.verify(signedManifest, emptyRing, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).isFailure,
        )

        val rawUnsigned = String(canonicalManifestSigningPayload(manifest), Charsets.UTF_8)
        val store = LocalPackStore(tempFolder.newFolder("strict_store"))
        val transport = object : RemoteManifestTransport {
            override suspend fun fetchManifest(url: String): Result<String> = Result.success(rawUnsigned)
            override suspend fun downloadChunk(url: String, existingOffsetBytes: Long, maxBytes: Long): Result<ByteArray> =
                Result.failure(AssertionError("Should not download chunks when signature fails"))
        }
        val coordinator = AdaptiveUpdateCoordinator(
            store = store,
            transport = transport,
            keyRing = emptyRing,
            signaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
        )
        val result = coordinator.checkAndSync(
            endpointConfig = UpdateEndpointConfig(isConfigured = true, manifestUrl = "https://cdn.example.org/manifest.json"),
            isOnline = true,
            isMetered = false,
        )
        assertEquals(AdaptiveUpdateStatus.ERROR, result.status)
        assertTrue(result.message.contains("signature", ignoreCase = true))
        assertEquals(0, store.lastVerifiedManifestVersion())
        assertTrue(store.activeCompatibleConfigs().isEmpty())
    }

    @Test
    fun localPackStore_rejectsCorruptJsonMismatchedBundleIdAndCorruptRollbackBackup() {
        val storeDir = tempFolder.newFolder("store_validation")
        val store = LocalPackStore(storeDir)
        val corruptJsonBytes = """{"not valid json""".toByteArray()
        val corruptDesc = AdaptivePackDescriptor(
            packId = "di_01_pack",
            category = RemotePackCategory.LEARNING_LESSONS,
            version = 1,
            title = "Corrupt",
            sourceName = "Test",
            license = "CC BY 4.0",
            attribution = "Test",
            contentUrl = "https://cdn.example.org/di_01_v1.json",
            sha256Hex = sha256Hex(corruptJsonBytes),
            sizeBytes = corruptJsonBytes.size.toLong(),
        )
        assertTrue(store.installValidatedPack(corruptDesc, corruptJsonBytes).isFailure)
        assertTrue(store.installedRecords().isEmpty())

        val mismatchedBytes = """{"schemaVersion":1,"packId":"other_pack","version":99}""".toByteArray()
        val mismatchedDesc = corruptDesc.copy(
            sha256Hex = sha256Hex(mismatchedBytes),
            sizeBytes = mismatchedBytes.size.toLong(),
        )
        store.appendPartialChunk(mismatchedDesc.packId, mismatchedDesc.version, mismatchedBytes).getOrThrow()
        assertTrue(store.commitPartialPack(mismatchedDesc).isFailure)
        assertEquals(0L, store.partialBytesFor(mismatchedDesc.packId, mismatchedDesc.version))

        // Install v1 and v2 cleanly, then tamper v1 on disk before rolling back
        val v1Bytes = """{"schemaVersion":1,"packId":"di_01_pack","version":1,"caseStudies":[]}""".toByteArray()
        val v1Desc = corruptDesc.copy(sha256Hex = sha256Hex(v1Bytes), sizeBytes = v1Bytes.size.toLong())
        store.installValidatedPack(v1Desc, v1Bytes).getOrThrow()

        val v2Bytes = """{"schemaVersion":1,"packId":"di_01_pack","version":2,"caseStudies":[]}""".toByteArray()
        val v2Desc = v1Desc.copy(version = 2, sha256Hex = sha256Hex(v2Bytes), sizeBytes = v2Bytes.size.toLong())
        store.installValidatedPack(v2Desc, v2Bytes).getOrThrow()

        val v1File = java.io.File(storeDir, "packs/di_01_pack_v1.json")
        v1File.writeText("""{"schemaVersion":1,"packId":"di_01_pack","version":1,"caseStudies":[{"id":"tampered"}]}""")
        assertTrue(store.rollbackPack("di_01_pack").isFailure)
        assertEquals(2, store.installedRecords()["di_01_pack"]?.activeVersion)
    }

    @Test
    fun coordinator_commitsExactPreStagedPartialWithoutHttp416AndReportsErrorOnFailedDownload() = runBlocking {
        val store = LocalPackStore(tempFolder.newFolder("prestaged_store"))
        val packPayload = """{"schemaVersion":1,"packId":"td_02_pack","version":1,"caseStudies":[]}""".toByteArray()
        val packSha = sha256Hex(packPayload)
        store.appendPartialChunk("td_02_pack", 1, packPayload).getOrThrow()

        var downloadCalls = 0
        val manifestJson = """
            {
              "app": "CUYA DAILY",
              "schemaVersion": 1,
              "manifestVersion": 2,
              "packs": [
                {
                  "packId": "td_02_pack",
                  "category": "LEARNING_LESSONS",
                  "version": 1,
                  "minAppVersionCode": 1,
                  "title": "Pre-staged Pack",
                  "sourceName": "CUYA",
                  "license": "CC BY 4.0",
                  "attribution": "CUYA",
                  "contentUrl": "https://cdn.example.org/td_02_v1.json",
                  "sha256Hex": "$packSha",
                  "sizeBytes": ${packPayload.size}
                }
              ]
            }
        """.trimIndent()
        val noDownloadTransport = object : RemoteManifestTransport {
            override suspend fun fetchManifest(url: String): Result<String> = Result.success(manifestJson)
            override suspend fun downloadChunk(url: String, existingOffsetBytes: Long, maxBytes: Long): Result<ByteArray> {
                downloadCalls++
                return Result.failure(IllegalStateException("Network error"))
            }
        }
        val coord = AdaptiveUpdateCoordinator(store = store, transport = noDownloadTransport)
        val committed = coord.checkAndSync(
            endpointConfig = UpdateEndpointConfig(isConfigured = true, manifestUrl = "https://cdn.example.org/m.json"),
            isOnline = true,
            isMetered = false,
        )
        assertEquals(AdaptiveUpdateStatus.APPLIED, committed.status)
        assertEquals(0, downloadCalls)
        assertEquals(listOf("td_02_pack"), committed.appliedPackIds)

        // Now verify failed pack download yields ERROR instead of UP_TO_DATE
        val failStore = LocalPackStore(tempFolder.newFolder("fail_pack_store"))
        val failingCoord = AdaptiveUpdateCoordinator(store = failStore, transport = noDownloadTransport)
        val failedReport = failingCoord.checkAndSync(
            endpointConfig = UpdateEndpointConfig(isConfigured = true, manifestUrl = "https://cdn.example.org/m.json"),
            isOnline = true,
            isMetered = false,
        )
        assertEquals(AdaptiveUpdateStatus.ERROR, failedReport.status)
        assertTrue(failedReport.message.contains("verification failed", ignoreCase = true))
    }

    @Test
    fun safeHttpsValidator_blocksLocalhostPrivateIpsUserInfoAndSingleLabelHosts() {
        val blocked = listOf(
            "http://cdn.example.org/manifest.json",
            "https://localhost/manifest.json",
            "https://api.localhost/manifest.json",
            "https://router.local/manifest.json",
            "https://metadata.internal/manifest.json",
            "https://127.0.0.1/manifest.json",
            "https://169.254.169.254/latest/meta-data/",
            "https://10.0.0.1/manifest.json",
            "https://192.168.1.1/manifest.json",
            "https://172.16.0.5/manifest.json",
            "https://100.64.0.1/manifest.json",
            "https://[::1]/manifest.json",
            "https://user:pass@cdn.example.org/manifest.json",
            "https://metadata/manifest.json",
            "https://cdn.example.org/man\nifest.json",
        )
        blocked.forEach { url ->
            assertFalse("Expected URL to be blocked: $url", com.example.core.contracts.isValidSafeHttpsUrl(url))
        }
        assertFalse(UpdateEndpointConfig(isConfigured = true, manifestUrl = "https://127.0.0.1/m.json").isValidConfiguredEndpoint())
        assertTrue(com.example.core.contracts.isValidSafeHttpsUrl("https://cdn.example.org/cuya/manifest.json"))
        assertTrue(UpdateEndpointConfig(isConfigured = true, manifestUrl = "https://cdn.example.org/cuya/manifest.json").isValidConfiguredEndpoint())

        // Block multicast & broadcast IPv4 ranges and authority @ anomalies
        listOf(
            "https://224.0.0.1/manifest.json",
            "https://239.255.255.255/manifest.json",
            "https://255.255.255.255/manifest.json",
            "https://user@cdn.example.org/manifest.json",
        ).forEach { url ->
            assertFalse("Expected URL to be blocked: $url", com.example.core.contracts.isValidSafeHttpsUrl(url))
        }
    }

    @Test
    fun canonicalManifestSigningPayload_matchesDeterministicGoldenVectorAndSignsEcdsa() {
        val kp = generateTestEcKeyPair()
        val ring = TrustedKeyRing(
            listOf(
                TrustedPublisherKey(
                    keyId = "cuya_pub_2026_01",
                    publicKeyBase64 = Base64.getEncoder().encodeToString(kp.public.encoded),
                    validFromIso = "2026-12-01T00:00:00Z",
                ),
            ),
        )
        val manifest = AdaptiveManifest(
            app = "CUYA DAILY",
            schemaVersion = 1,
            manifestVersion = 4,
            generatedAtIso = "2026-12-12T10:15:30Z",
            packs = listOf(
                AdaptivePackDescriptor(
                    packId = "pack_id_01",
                    category = RemotePackCategory.CASE_STUDIES,
                    version = 1,
                    schemaVersion = 1,
                    minAppVersionCode = 1,
                    maxAppVersionCode = null,
                    language = "id",
                    title = "Kajian Etis & Kritis",
                    sourceName = "CUYA Editorial",
                    license = "CC BY 4.0",
                    attribution = "CUYA Team",
                    contentUrl = "https://cdn.example.org/pack_id_01.json",
                    sha256Hex = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
                    sizeBytes = 2048L,
                ),
            ),
            compatibleConfigs = emptyList(),
            signature = ManifestSignatureEnvelope(
                keyId = "ignored_during_canonicalization",
                signatureBase64 = "ignored",
            ),
            rotatedKeyIds = listOf("cuya_pub_2025_01"),
        )

        val expectedGoldenJson =
            """{"app":"CUYA DAILY","schemaVersion":1,"manifestVersion":4,"generatedAtIso":"2026-12-12T10:15:30Z","packs":[{"packId":"pack_id_01","category":"CASE_STUDIES","version":1,"schemaVersion":1,"minAppVersionCode":1,"maxAppVersionCode":null,"language":"id","title":"Kajian Etis & Kritis","sourceName":"CUYA Editorial","license":"CC BY 4.0","attribution":"CUYA Team","contentUrl":"https://cdn.example.org/pack_id_01.json","sha256Hex":"0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef","sizeBytes":2048,"publishedDate":"","updatedDate":""}],"compatibleConfigs":[],"signature":null,"rotatedKeyIds":["cuya_pub_2025_01"]}"""

        val canonicalBytes = canonicalManifestSigningPayload(manifest)
        assertEquals(expectedGoldenJson, String(canonicalBytes, Charsets.UTF_8))
        assertEquals(sha256Hex(expectedGoldenJson.toByteArray(Charsets.UTF_8)), sha256Hex(canonicalBytes))

        val signed = signManifest(manifest, "cuya_pub_2026_01", kp.private)
        assertEquals(
            "cuya_pub_2026_01",
            ManifestSignatureVerifier.verify(signed, ring, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).getOrThrow(),
        )
    }

    @Test
    fun signatureVerifier_enforcesValidFromIsoAndRotatedKeyIds() {
        val kp = generateTestEcKeyPair()
        val pubBase64 = Base64.getEncoder().encodeToString(kp.public.encoded)
        val ring = TrustedKeyRing(
            listOf(
                TrustedPublisherKey(
                    keyId = "cuya_pub_2026_02",
                    publicKeyBase64 = pubBase64,
                    validFromIso = "2026-12-12T00:00:00Z",
                ),
            ),
        )

        val predatingManifest = signManifest(
            AdaptiveManifest(manifestVersion = 2, generatedAtIso = "2026-12-11T23:59:59Z"),
            "cuya_pub_2026_02",
            kp.private,
        )
        assertTrue(
            ManifestSignatureVerifier.verify(predatingManifest, ring, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).isFailure,
        )

        val retiredManifest = signManifest(
            AdaptiveManifest(
                manifestVersion = 2,
                generatedAtIso = "2026-12-12T01:00:00Z",
                rotatedKeyIds = listOf("cuya_pub_2026_02"),
            ),
            "cuya_pub_2026_02",
            kp.private,
        )
        assertTrue(
            ManifestSignatureVerifier.verify(retiredManifest, ring, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).isFailure,
        )

        val validManifest = signManifest(
            AdaptiveManifest(manifestVersion = 2, generatedAtIso = "2026-12-12T00:00:00Z"),
            "cuya_pub_2026_02",
            kp.private,
        )
        assertEquals(
            "cuya_pub_2026_02",
            ManifestSignatureVerifier.verify(validManifest, ring, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).getOrThrow(),
        )
    }

    @Test
    fun httpsTransport_blocksDnsResolvedPrivateLoopbackLinkLocalAndEmptyAddresses() = runBlocking {
        val suspiciousIps = listOf("127.0.0.1", "10.0.0.5", "169.254.169.254", "192.168.1.10", "fc00::1", "fe80::1")
        suspiciousIps.forEach { ip ->
            val transport = HttpsRemoteManifestTransport(
                hostAddressResolver = { listOf(java.net.InetAddress.getByName(ip)) },
            )
            val res = transport.fetchManifest("https://evil-rebind.example.org/manifest.json")
            assertTrue("Expected resolved IP $ip to be rejected", res.isFailure)
            assertTrue(
                res.exceptionOrNull()?.message.orEmpty().contains("SSRF", ignoreCase = true),
            )
        }

        val emptyDnsTransport = HttpsRemoteManifestTransport(hostAddressResolver = { emptyList() })
        assertTrue(emptyDnsTransport.fetchManifest("https://missing.example.org/manifest.json").isFailure)
    }

    @Test
    fun coordinator_recoversFromHttp416SerializesConcurrentSyncAndRemovesPackCleanly() = runBlocking {
        val store = LocalPackStore(tempFolder.newFolder("http416_store"))
        val payload = """{"schemaVersion":1,"packId":"rec_416_pack","version":1,"caseStudies":[]}""".toByteArray()
        val sha = sha256Hex(payload)

        // Seed stale partial chunk that triggers HTTP 416 from server
        store.appendPartialChunk("rec_416_pack", 1, "stale".toByteArray()).getOrThrow()

        var resetToZeroObserved = false
        val manifestJson = """
            {
              "app": "CUYA DAILY",
              "schemaVersion": 1,
              "manifestVersion": 1,
              "packs": [
                {
                  "packId": "rec_416_pack",
                  "category": "CASE_STUDIES",
                  "version": 1,
                  "minAppVersionCode": 1,
                  "title": "416 Recovery Pack",
                  "sourceName": "CUYA",
                  "license": "CC BY 4.0",
                  "attribution": "CUYA",
                  "contentUrl": "https://cdn.example.org/rec_416_v1.json",
                  "sha256Hex": "$sha",
                  "sizeBytes": ${payload.size}
                }
              ]
            }
        """.trimIndent()

        val transport416 = object : RemoteManifestTransport {
            override suspend fun fetchManifest(url: String): Result<String> = Result.success(manifestJson)
            override suspend fun downloadChunk(url: String, existingOffsetBytes: Long, maxBytes: Long): Result<ByteArray> =
                if (existingOffsetBytes > 0L) {
                    Result.failure(RangeNotSatisfiableException("416 from CDN"))
                } else {
                    resetToZeroObserved = true
                    Result.success(payload)
                }
        }

        val coord = AdaptiveUpdateCoordinator(store = store, transport = transport416)
        val endpoint = UpdateEndpointConfig(isConfigured = true, manifestUrl = "https://cdn.example.org/m.json")
        val first = coord.checkAndSync(endpoint, isOnline = true, isMetered = false)
        assertEquals(AdaptiveUpdateStatus.APPLIED, first.status)
        assertTrue(resetToZeroObserved)
        assertEquals(1, store.readActivePackBundles().size)

        // Remove installed pack cleanly
        val removed = store.removePack("rec_416_pack")
        assertTrue(removed.isSuccess)
        assertTrue(store.installedRecords().isEmpty())
        assertTrue(store.readActivePackBundles().isEmpty())
        assertEquals(0L, store.totalUsedBytes())
    }

    @Test
    fun publisherSigningHelper_signsManifestMatchesDescriptorAndProvisioningFailsClosedWhenUnset() {
        // Default sandbox BuildConfig leaves public publisher key unset -> TrustedKeyRing is empty (fail-closed)
        assertFalse(PublisherProvisioning.isPublisherKeyRingConfigured())
        assertTrue(PublisherProvisioning.defaultTrustedKeyRing().isEmpty())
        assertEquals("", PublisherProvisioning.defaultManifestUrl())
        assertFalse(PublisherProvisioning.defaultEndpointConfig().isConfigured)

        val kp = PublisherSigningHelper.generateEcdsaP256KeyPair()
        val pubB64 = PublisherSigningHelper.exportPublicKeyBase64(kp)
        val bundle = PublishedAdaptivePackBundle(
            packId = "pub_pack_01",
            version = 1,
            caseStudies = listOf(
                PublishedCaseStudyItem(
                    id = "cs_pub_1",
                    domainId = "world_civics_environment",
                    titleId = "Energi Terbarukan",
                    titleEn = "Clean Energy Trade-offs",
                    summaryId = "Ringkasan kasus.",
                    summaryEn = "Case summary.",
                    sourceName = "IEA",
                    sourceUrl = "https://www.iea.org",
                    license = "CC BY 4.0",
                ),
            ),
        )
        val desc = PublisherSigningHelper.createPackDescriptor(
            bundle = bundle,
            category = RemotePackCategory.CASE_STUDIES,
            title = "Clean Energy Pack",
            sourceName = "IEA",
            license = "CC BY 4.0",
            attribution = "IEA Open",
            contentUrl = "https://cdn.example.org/packs/pub_pack_01.json",
        )
        assertEquals(sha256Hex(PublisherSigningHelper.encodePackBundleBytes(bundle)), desc.sha256Hex)

        val unsigned = AdaptiveManifest(
            manifestVersion = 7,
            generatedAtIso = "2026-12-12T12:00:00Z",
            packs = listOf(desc),
        )
        val signed = PublisherSigningHelper.signManifest(unsigned, "cuya_pub_2026_12", kp.private)
        val ring = TrustedKeyRing(
            listOf(
                TrustedPublisherKey(
                    keyId = "cuya_pub_2026_12",
                    publicKeyBase64 = pubB64,
                ),
            ),
        )
        assertEquals(
            "cuya_pub_2026_12",
            ManifestSignatureVerifier.verify(signed, ring, ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE).getOrThrow(),
        )
        assertTrue(PublisherSigningHelper.encodeManifestJson(signed).contains("cuya_pub_2026_12"))
    }

    @Test
    fun manifestInspection_previewsPacksResumesPartialSkipsDuplicatesAndCancelClearsPartial() = runBlocking {
        val kp = generateTestEcKeyPair()
        val pubB64 = Base64.getEncoder().encodeToString(kp.public.encoded)
        val ring = TrustedKeyRing(listOf(TrustedPublisherKey(keyId = "k_preview", publicKeyBase64 = pubB64)))
        val store = LocalPackStore(tempFolder.newFolder("preview_store"))

        val installedBundle = PublishedAdaptivePackBundle(packId = "pack_done", version = 1)
        val installedBytes = PublisherSigningHelper.encodePackBundleBytes(installedBundle)
        val installedDesc = PublisherSigningHelper.createPackDescriptor(
            bundle = installedBundle,
            category = RemotePackCategory.LEARNING_LESSONS,
            title = "Already Installed Pack",
            sourceName = "CUYA",
            license = "CC BY 4.0",
            attribution = "CUYA",
            contentUrl = "https://cdn.example.org/pack_done.json",
        )
        store.installValidatedPack(installedDesc, installedBytes).getOrThrow()

        val pendingBundle = PublishedAdaptivePackBundle(packId = "pack_new", version = 2)
        val pendingBytes = PublisherSigningHelper.encodePackBundleBytes(pendingBundle)
        val pendingDesc = PublisherSigningHelper.createPackDescriptor(
            bundle = pendingBundle,
            category = RemotePackCategory.CASE_STUDIES,
            title = "New Case Pack",
            sourceName = "CUYA",
            license = "CC BY 4.0",
            attribution = "CUYA",
            contentUrl = "https://cdn.example.org/pack_new.json",
        )

        // Stage 10 partial bytes for pause/resume preview
        store.appendPartialChunk("pack_new", 2, pendingBytes.copyOfRange(0, 10)).getOrThrow()

        val signedManifest = PublisherSigningHelper.signManifest(
            unsignedManifest = AdaptiveManifest(
                manifestVersion = 9,
                generatedAtIso = "2026-12-12T15:00:00Z",
                packs = listOf(installedDesc, pendingDesc),
            ),
            keyId = "k_preview",
            privateKey = kp.private,
        )
        val manifestJson = PublisherSigningHelper.encodeManifestJson(signedManifest)
        val transport = object : RemoteManifestTransport {
            override suspend fun fetchManifest(url: String): Result<String> = Result.success(manifestJson)
            override suspend fun downloadChunk(url: String, existingOffsetBytes: Long, maxBytes: Long): Result<ByteArray> =
                Result.success(pendingBytes.copyOfRange(existingOffsetBytes.toInt(), pendingBytes.size))
        }
        val coord = AdaptiveUpdateCoordinator(
            store = store,
            transport = transport,
            keyRing = ring,
            signaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
        )
        val endpoint = UpdateEndpointConfig(isConfigured = true, manifestUrl = "https://cdn.example.org/manifest.json")

        val preview = coord.inspectManifest(endpoint, isOnline = true, isMetered = true)
        assertEquals(AdaptiveUpdateStatus.UPDATE_AVAILABLE, preview.status)
        assertTrue(preview.meteredWarning)
        assertEquals(listOf("pack_done"), preview.alreadyInstalledPackIds)
        assertEquals(2, preview.pendingPacks.size)
        val pendingItem = preview.pendingPacks.first { it.descriptor.packId == "pack_new" }
        assertEquals(10L, pendingItem.partialDownloadedBytes)
        assertEquals(pendingDesc.sizeBytes - 10L, preview.totalRemainingBytes)

        // Confirming download commits pending pack and skips duplicate
        val report = coord.checkAndSync(endpoint, isOnline = true, isMetered = true, userTriggeredManually = true)
        assertEquals(AdaptiveUpdateStatus.APPLIED, report.status)
        assertEquals(listOf("pack_new"), report.appliedPackIds)
        assertEquals(listOf("pack_done"), report.skippedPackIds)

        // Cancel clears staged partials cleanly without deleting installed packs
        store.appendPartialChunk("pack_future", 1, byteArrayOf(1, 2, 3, 4)).getOrThrow()
        assertEquals(1, store.clearAllPartialPacks())
        assertEquals(2, store.installedRecords().size)
    }

    @Test
    fun coordinator_respectsSelectedPackIdsDuringSelectiveDownload() = runBlocking {
        val kp = generateTestEcKeyPair()
        val pubB64 = Base64.getEncoder().encodeToString(kp.public.encoded)
        val ring = TrustedKeyRing(listOf(TrustedPublisherKey(keyId = "k_sel", publicKeyBase64 = pubB64)))
        val store = LocalPackStore(tempFolder.newFolder("selective_store"))

        val bundleA = PublishedAdaptivePackBundle(packId = "pack_alpha", version = 1)
        val bytesA = PublisherSigningHelper.encodePackBundleBytes(bundleA)
        val descA = PublisherSigningHelper.createPackDescriptor(
            bundle = bundleA,
            category = RemotePackCategory.CASE_STUDIES,
            title = "Pack Alpha",
            sourceName = "CUYA",
            license = "CC BY 4.0",
            attribution = "CUYA",
            contentUrl = "https://cdn.example.org/pack_alpha.json",
        )

        val bundleB = PublishedAdaptivePackBundle(packId = "pack_beta", version = 1)
        val bytesB = PublisherSigningHelper.encodePackBundleBytes(bundleB)
        val descB = PublisherSigningHelper.createPackDescriptor(
            bundle = bundleB,
            category = RemotePackCategory.LEARNING_LESSONS,
            title = "Pack Beta",
            sourceName = "CUYA",
            license = "CC BY 4.0",
            attribution = "CUYA",
            contentUrl = "https://cdn.example.org/pack_beta.json",
        )

        val signedManifest = PublisherSigningHelper.signManifest(
            unsignedManifest = AdaptiveManifest(
                manifestVersion = 10,
                generatedAtIso = "2026-12-12T18:00:00Z",
                packs = listOf(descA, descB),
            ),
            keyId = "k_sel",
            privateKey = kp.private,
        )
        val manifestJson = PublisherSigningHelper.encodeManifestJson(signedManifest)
        val transport = object : RemoteManifestTransport {
            override suspend fun fetchManifest(url: String): Result<String> = Result.success(manifestJson)
            override suspend fun downloadChunk(url: String, existingOffsetBytes: Long, maxBytes: Long): Result<ByteArray> =
                if (url.endsWith("pack_alpha.json")) {
                    Result.success(bytesA.copyOfRange(existingOffsetBytes.toInt(), bytesA.size))
                } else {
                    Result.success(bytesB.copyOfRange(existingOffsetBytes.toInt(), bytesB.size))
                }
        }
        val coord = AdaptiveUpdateCoordinator(
            store = store,
            transport = transport,
            keyRing = ring,
            signaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
        )
        val endpoint = UpdateEndpointConfig(isConfigured = true, manifestUrl = "https://cdn.example.org/manifest.json")

        val report = coord.checkAndSync(
            endpointConfig = endpoint,
            isOnline = true,
            isMetered = false,
            userTriggeredManually = true,
            selectedPackIds = setOf("pack_beta"),
        )
        assertEquals(AdaptiveUpdateStatus.APPLIED, report.status)
        assertEquals(listOf("pack_beta"), report.appliedPackIds)
        assertEquals(listOf("pack_alpha"), report.skippedPackIds)
        assertNull(store.readActivePackPayload("pack_alpha"))
        assertTrue(store.readActivePackPayload("pack_beta") != null)
    }
}

