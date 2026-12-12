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

class AdaptiveUpdateEngineTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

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
    fun coordinator_reportsUnconfiguredOfflineMeteredAndSupportsResumeAndRollback() = runBlocking {
        val store = LocalPackStore(tempFolder.newFolder("adaptive_store"))
        val unconfiguredCoord = AdaptiveUpdateCoordinator(store = store)
        val unconfigured = unconfiguredCoord.checkAndSync(
            endpointConfig = UpdateEndpointConfig(isConfigured = false),
            isOnline = true,
            isMetered = false,
        )
        assertEquals(AdaptiveUpdateStatus.ENDPOINT_NOT_CONFIGURED, unconfigured.status)

        val payloadV1 = """{"pack":"di_05","version":1}""".toByteArray()
        val shaV1 = sha256Hex(payloadV1)
        val payloadV2 = """{"pack":"di_05","version":2,"extra":"updated"}""".toByteArray()
        val shaV2 = sha256Hex(payloadV2)

        val splitIndex = payloadV1.size / 2
        var callCount = 0
        val chunkedTransport = object : RemoteManifestTransport {
            override suspend fun fetchManifest(url: String): Result<String> = Result.success(
                """
                {
                  "app": "CUYA DAILY",
                  "schemaVersion": 1,
                  "manifestVersion": 2,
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
}
