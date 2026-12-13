package com.example.data

import com.example.knowledge.sha256Hex
import com.example.model.CategoryMeta
import com.example.model.LearningReference
import com.example.model.LessonLocalization
import com.example.model.LessonRecord
import com.example.model.LocalizedCategoryText
import com.example.updates.AdaptiveManifest
import com.example.updates.AdaptivePackDescriptor
import com.example.updates.AdaptiveUpdateCoordinator
import com.example.updates.AdaptiveUpdateStatus
import com.example.updates.LocalPackStore
import com.example.updates.ManifestSignatureEnvelope
import com.example.updates.ManifestSignaturePolicy
import com.example.updates.PublishedAdaptivePackBundle
import com.example.updates.PublishedCaseStudyItem
import com.example.updates.RemoteManifestTransport
import com.example.updates.RemotePackCategory
import com.example.updates.SignatureAlgorithm
import com.example.updates.TrustedKeyRing
import com.example.updates.TrustedPublisherKey
import com.example.updates.UpdateEndpointConfig
import com.example.updates.canonicalManifestSigningPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.Base64

class DynamicPackIntegrationTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testJson = Json { encodeDefaults = true }

    private fun builtInRepo(): CuyaCatalogRepository {
        val cats = listOf(
            CategoryMeta(
                id = "digital_intelligence",
                sortOrder = 1,
                iconKey = "verified_user",
                accentHex = "#1E88E5",
                localizations = mapOf("en" to LocalizedCategoryText("Digital Intelligence", "Check sources")),
            ),
            CategoryMeta(
                id = "world_civics_environment",
                sortOrder = 6,
                iconKey = "public",
                accentHex = "#2E7D32",
                localizations = mapOf("en" to LocalizedCategoryText("World & Civics", "Civic systems")),
            ),
        )
        val builtInLesson = LessonRecord(
            id = "di_01",
            categoryId = "digital_intelligence",
            orderIndex = 1,
            estimatedMinutes = 5,
            localizations = mapOf(
                "id" to LessonLocalization(title = "Bawaan Cek Fakta", summaryIntro = "Materi inti bawaan aplikasi."),
                "en" to LessonLocalization(title = "Built-in Fact Check", summaryIntro = "Core bundled lesson."),
            ),
        )
        return CuyaCatalogRepository.createInMemoryForTesting(
            categories = cats,
            lessons = listOf(builtInLesson),
            builtInCaseStudyIds = setOf("case_builtin_01"),
        )
    }

    private fun sampleLesson(id: String, titleEn: String, categoryId: String = "digital_intelligence", url: String? = "https://www.oecd.org"): LessonRecord =
        LessonRecord(
            id = id,
            categoryId = categoryId,
            orderIndex = 10,
            estimatedMinutes = 6,
            localizations = mapOf(
                "id" to LessonLocalization(title = "$titleEn (ID)", summaryIntro = "Ringkasan materi paket terverifikasi."),
                "en" to LessonLocalization(
                    title = titleEn,
                    summaryIntro = "Verified remote pack lesson summary.",
                    references = if (url != null) {
                        listOf(LearningReference(title = "OECD", source = "OECD", license = "CC BY 4.0", url = url))
                    } else {
                        emptyList()
                    },
                ),
            ),
        )

    private fun sampleCaseStudy(id: String, titleEn: String, domainId: String = "world_civics_environment"): PublishedCaseStudyItem =
        PublishedCaseStudyItem(
            id = id,
            domainId = domainId,
            titleId = "$titleEn (ID)",
            titleEn = titleEn,
            summaryId = "Ringkasan studi kasus jarak jauh.",
            summaryEn = "Remote verified case study summary.",
            sourceName = "UNEP",
            sourceUrl = "https://www.unep.org",
            license = "CC BY 4.0",
        )

    @Test
    fun endToEndSignedSync_mergesIntoCatalogAndCaseLibraryPersistsRestartRollsBackAndRemoves() = runBlocking {
        val storeDir = tempFolder.newFolder("e2e_packs")
        val kpg = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }
        val keyPair = kpg.generateKeyPair()
        val ring = TrustedKeyRing(
            listOf(
                TrustedPublisherKey(
                    keyId = "cuya_pub_test_01",
                    publicKeyBase64 = Base64.getEncoder().encodeToString(keyPair.public.encoded),
                    validFromIso = "2026-12-01T00:00:00Z",
                ),
            ),
        )

        val v1Bytes = testJson.encodeToString(
            PublishedAdaptivePackBundle(
                packId = "studio31_pack",
                version = 1,
                lessons = listOf(sampleLesson("di_remote_01", "Remote Media Verification v1")),
                caseStudies = listOf(sampleCaseStudy("cs_remote_01", "Urban Cooling Policy v1")),
            ),
        ).toByteArray(Charsets.UTF_8)
        val v2Bytes = testJson.encodeToString(
            PublishedAdaptivePackBundle(
                packId = "studio31_pack",
                version = 2,
                lessons = listOf(sampleLesson("di_remote_01", "Remote Media Verification v2")),
                caseStudies = listOf(sampleCaseStudy("cs_remote_01", "Urban Cooling Policy v2")),
            ),
        ).toByteArray(Charsets.UTF_8)

        var serveVersion = 1
        val transport = object : RemoteManifestTransport {
            override suspend fun fetchManifest(url: String): Result<String> {
                val activeBytes = if (serveVersion == 1) v1Bytes else v2Bytes
                val unsigned = AdaptiveManifest(
                    manifestVersion = serveVersion,
                    generatedAtIso = "2026-12-12T08:00:00Z",
                    packs = listOf(
                        AdaptivePackDescriptor(
                            packId = "studio31_pack",
                            category = RemotePackCategory.LEARNING_LESSONS,
                            version = serveVersion,
                            title = "Studio 31 Civic Pack",
                            sourceName = "CUYA Open Lab",
                            license = "CC BY 4.0",
                            attribution = "CUYA Editorial Team",
                            contentUrl = "https://cdn.example.org/studio31_v$serveVersion.json",
                            sha256Hex = sha256Hex(activeBytes),
                            sizeBytes = activeBytes.size.toLong(),
                            updatedDate = "2026-12-12",
                        ),
                    ),
                )
                val sigBytes = Signature.getInstance("SHA256withECDSA").run {
                    initSign(keyPair.private)
                    update(canonicalManifestSigningPayload(unsigned))
                    sign()
                }
                val signed = unsigned.copy(
                    signature = ManifestSignatureEnvelope(
                        keyId = "cuya_pub_test_01",
                        algorithm = SignatureAlgorithm.ECDSA_P256_SHA256,
                        signatureBase64 = Base64.getEncoder().encodeToString(sigBytes),
                    ),
                )
                return Result.success(testJson.encodeToString(signed))
            }

            override suspend fun downloadChunk(url: String, existingOffsetBytes: Long, maxBytes: Long): Result<ByteArray> {
                val bytes = if (url.contains("_v1")) v1Bytes else v2Bytes
                return Result.success(bytes.copyOfRange(existingOffsetBytes.toInt(), bytes.size))
            }
        }

        val store = LocalPackStore(storeDir)
        val coordinator = AdaptiveUpdateCoordinator(
            store = store,
            transport = transport,
            keyRing = ring,
            signaturePolicy = ManifestSignaturePolicy.REQUIRE_TRUSTED_SIGNATURE,
        )
        val endpoint = UpdateEndpointConfig(isConfigured = true, manifestUrl = "https://cdn.example.org/manifest.json")

        val reportV1 = coordinator.checkAndSync(endpoint, isOnline = true, isMetered = false)
        assertEquals(AdaptiveUpdateStatus.APPLIED, reportV1.status)
        assertEquals("cuya_pub_test_01", reportV1.verifiedSignatureKeyId)

        val repo = builtInRepo()
        val diagV1 = repo.refreshRemotePacks(store)
        assertEquals(1, diagV1.activePacks.size)
        assertEquals(1, diagV1.totalRemoteLessons)
        assertEquals(1, diagV1.totalRemoteCaseStudies)
        assertEquals(2, repo.lessons.size)
        assertFalse(repo.isRemoteLesson("di_01"))
        assertTrue(repo.isRemoteLesson("di_remote_01"))
        val provV1 = repo.lessonProvenance("di_remote_01")
        assertNotNull(provV1)
        assertEquals("studio31_pack", provV1?.packId)
        assertEquals(1, provV1?.packVersion)
        assertEquals("CC BY 4.0", provV1?.license)
        assertEquals("Remote Media Verification v1", repo.getLessonRecord("di_remote_01")?.localizations?.get("en")?.title)
        assertEquals("Urban Cooling Policy v1", repo.remoteCaseStudies().single().caseStudy.titleEn)

        // Upgrade pack v1 -> v2
        serveVersion = 2
        val reportV2 = coordinator.checkAndSync(endpoint, isOnline = true, isMetered = false)
        assertEquals(AdaptiveUpdateStatus.APPLIED, reportV2.status)
        repo.refreshRemotePacks(store)
        assertEquals("Remote Media Verification v2", repo.getLessonRecord("di_remote_01")?.localizations?.get("en")?.title)
        assertEquals(2, repo.lessonProvenance("di_remote_01")?.packVersion)

        // Simulated app restart: fresh repository + fresh store from same disk folder
        val restartedRepo = builtInRepo()
        restartedRepo.refreshRemotePacks(LocalPackStore(storeDir))
        assertEquals("Remote Media Verification v2", restartedRepo.getLessonRecord("di_remote_01")?.localizations?.get("en")?.title)

        // Rollback v2 -> v1 restores v1 in catalog
        store.rollbackPack("studio31_pack").getOrThrow()
        repo.refreshRemotePacks(store)
        assertEquals("Remote Media Verification v1", repo.getLessonRecord("di_remote_01")?.localizations?.get("en")?.title)
        assertEquals("Urban Cooling Policy v1", repo.remoteCaseStudies().single().caseStudy.titleEn)

        // Remove pack cleans catalog while preserving built-in lessons
        store.removePack("studio31_pack").getOrThrow()
        val diagRemoved = repo.refreshRemotePacks(store)
        assertEquals(0, diagRemoved.activePacks.size)
        assertEquals(1, repo.lessons.size)
        assertNull(repo.getLessonRecord("di_remote_01"))
        assertTrue(repo.remoteCaseStudies().isEmpty())
        assertEquals("Built-in Fact Check", repo.getLessonRecord("di_01")?.localizations?.get("en")?.title)
    }

    @Test
    fun repositoryMerge_preservesBuiltInPrecedenceRejectsDuplicatesAndInvalidItems() = runBlocking {
        val storeDir = tempFolder.newFolder("precedence_packs")
        val store = LocalPackStore(storeDir)

        val packABytes = testJson.encodeToString(
            PublishedAdaptivePackBundle(
                packId = "pack_alpha",
                version = 1,
                lessons = listOf(
                    sampleLesson("di_01", "Attempted Built-in Overwrite"),
                    sampleLesson("shared_remote_id", "Alpha Wins"),
                    sampleLesson("bad_category_lesson", "Bad Category", categoryId = "unknown_domain"),
                ),
                caseStudies = listOf(
                    sampleCaseStudy("case_builtin_01", "Attempted Built-in Case Overwrite"),
                    sampleCaseStudy("cs_shared_id", "Alpha Case Wins"),
                ),
            ),
        ).toByteArray()
        store.installValidatedPack(
            AdaptivePackDescriptor(
                packId = "pack_alpha",
                category = RemotePackCategory.LEARNING_LESSONS,
                version = 1,
                title = "Alpha Pack",
                sourceName = "Alpha Org",
                license = "CC BY 4.0",
                attribution = "Alpha",
                contentUrl = "https://cdn.example.org/alpha.json",
                sha256Hex = sha256Hex(packABytes),
                sizeBytes = packABytes.size.toLong(),
            ),
            packABytes,
            nowEpochMs = 100L,
        ).getOrThrow()

        val packBBytes = testJson.encodeToString(
            PublishedAdaptivePackBundle(
                packId = "pack_beta",
                version = 1,
                lessons = listOf(
                    sampleLesson("shared_remote_id", "Beta Should Be Rejected"),
                    sampleLesson("beta_unique", "Beta Unique Valid"),
                ),
                caseStudies = listOf(
                    sampleCaseStudy("cs_shared_id", "Beta Case Rejected"),
                ),
            ),
        ).toByteArray()
        store.installValidatedPack(
            AdaptivePackDescriptor(
                packId = "pack_beta",
                category = RemotePackCategory.LEARNING_LESSONS,
                version = 1,
                title = "Beta Pack",
                sourceName = "Beta Org",
                license = "CC BY 4.0",
                attribution = "Beta",
                contentUrl = "https://cdn.example.org/beta.json",
                sha256Hex = sha256Hex(packBBytes),
                sizeBytes = packBBytes.size.toLong(),
            ),
            packBBytes,
            nowEpochMs = 200L,
        ).getOrThrow()

        val repo = builtInRepo()
        val diag = repo.refreshRemotePacks(store)
        assertEquals("Built-in Fact Check", repo.getLessonRecord("di_01")?.localizations?.get("en")?.title)
        assertEquals("Alpha Wins", repo.getLessonRecord("shared_remote_id")?.localizations?.get("en")?.title)
        assertEquals("Beta Unique Valid", repo.getLessonRecord("beta_unique")?.localizations?.get("en")?.title)
        assertNull(repo.getLessonRecord("bad_category_lesson"))
        assertEquals("Alpha Case Wins", repo.remoteCaseStudies().single().caseStudy.titleEn)
        assertTrue(diag.rejectedMessages.any { it.contains("collides with built-in lesson") })
        assertTrue(diag.rejectedMessages.any { it.contains("duplicate remote lesson id") })
        assertTrue(diag.rejectedMessages.any { it.contains("invalid or incomplete lesson record") })
    }

    @Test
    fun repositoryMerge_skipsCorruptPackOnDiskAndRemainsThreadSafeUnderConcurrency() = runBlocking {
        val storeDir = tempFolder.newFolder("corrupt_concurrent_packs")
        val store = LocalPackStore(storeDir)

        val validBytes = testJson.encodeToString(
            PublishedAdaptivePackBundle(
                packId = "valid_pack",
                version = 1,
                lessons = listOf(sampleLesson("remote_ok_1", "Valid Remote Topic")),
            ),
        ).toByteArray()
        store.installValidatedPack(
            AdaptivePackDescriptor(
                packId = "valid_pack",
                category = RemotePackCategory.LEARNING_LESSONS,
                version = 1,
                title = "Valid",
                sourceName = "CUYA",
                license = "CC BY 4.0",
                attribution = "CUYA",
                contentUrl = "https://cdn.example.org/valid.json",
                sha256Hex = sha256Hex(validBytes),
                sizeBytes = validBytes.size.toLong(),
            ),
            validBytes,
        ).getOrThrow()

        val corruptBytes = testJson.encodeToString(
            PublishedAdaptivePackBundle(
                packId = "corrupt_pack",
                version = 1,
                lessons = listOf(sampleLesson("remote_corrupt_1", "Will Corrupt On Disk")),
            ),
        ).toByteArray()
        store.installValidatedPack(
            AdaptivePackDescriptor(
                packId = "corrupt_pack",
                category = RemotePackCategory.LEARNING_LESSONS,
                version = 1,
                title = "Corrupt",
                sourceName = "CUYA",
                license = "CC BY 4.0",
                attribution = "CUYA",
                contentUrl = "https://cdn.example.org/corrupt.json",
                sha256Hex = sha256Hex(corruptBytes),
                sizeBytes = corruptBytes.size.toLong(),
            ),
            corruptBytes,
        ).getOrThrow()

        // Tamper one pack file on disk after install; valid_pack & built-in must still load cleanly
        File(storeDir, "packs/corrupt_pack_v1.json").writeText("{broken")
        val repo = builtInRepo()
        val diag = repo.refreshRemotePacks(store)
        assertEquals(1, diag.activePacks.size)
        assertEquals("valid_pack", diag.activePacks.single().packId)
        assertNotNull(repo.getLessonRecord("remote_ok_1"))
        assertNull(repo.getLessonRecord("remote_corrupt_1"))

        val entries = store.readActivePackBundleEntries()
        val jobs = (1..16).map { idx ->
            async(Dispatchers.Default) {
                if (idx % 2 == 0) {
                    repo.applyValidatedPackBundles(entries)
                } else {
                    repo.lessons.size
                    repo.remoteCaseStudies().size
                }
            }
        }
        jobs.awaitAll()
        assertEquals(2, repo.lessons.size)
    }
}
