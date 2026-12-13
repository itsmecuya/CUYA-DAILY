package com.example.data

import android.content.Context
import com.example.core.contracts.EpistemicStatus
import com.example.core.contracts.EvidenceRecord
import com.example.core.contracts.EvidenceType
import com.example.core.contracts.VerificationState
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.expansion.CaseStudySpec
import com.example.expansion.ExpansionContentLibrary
import com.example.model.AppLanguage
import com.example.model.CategoryMeta
import com.example.model.GrowthCatalogBundle
import com.example.model.LessonRecord
import com.example.model.MicroExperimentSpec
import com.example.model.RemoteContentProvenance
import com.example.model.ThinkExerciseSpec
import com.example.model.TopicComparisonSpec
import com.example.model.VisualDiscoveryHighlight
import com.example.updates.InstalledPackBundleEntry
import com.example.updates.LocalPackStore
import com.example.updates.UpdateCapabilityBoundary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.util.concurrent.atomic.AtomicLong

private const val MAX_LESSONS_PER_REMOTE_PACK = 50
private const val MAX_CASE_STUDIES_PER_REMOTE_PACK = 100
private const val MAX_TOTAL_REMOTE_LESSONS = 250
private const val MAX_TOTAL_REMOTE_CASE_STUDIES = 250

data class RemoteCaseStudyEntry(
    val caseStudy: CaseStudySpec,
    val provenance: RemoteContentProvenance,
)

data class ActiveRemotePackSummary(
    val packId: String,
    val version: Int,
    val title: String,
    val sourceName: String,
    val license: String,
    val lessonCount: Int,
    val caseStudyCount: Int,
)

data class CatalogRemoteDiagnostics(
    val revision: Long = 0L,
    val activePacks: List<ActiveRemotePackSummary> = emptyList(),
    val rejectedMessages: List<String> = emptyList(),
    val totalRemoteLessons: Int = 0,
    val totalRemoteCaseStudies: Int = 0,
)

private data class CatalogRuntimeSnapshot(
    val revision: Long,
    val mergedLessons: List<LessonRecord>,
    val mergedLessonsById: Map<String, LessonRecord>,
    val lessonProvenanceById: Map<String, RemoteContentProvenance>,
    val remoteCaseStudies: List<RemoteCaseStudyEntry>,
    val diagnostics: CatalogRemoteDiagnostics,
)

class CuyaCatalogRepository private constructor(
    private val context: Context?,
    private val preloadedCategories: List<CategoryMeta>?,
    private val preloadedLessons: List<LessonRecord>?,
    private val preloadedGrowthCatalog: GrowthCatalogBundle?,
    private val builtInCaseStudyIds: Set<String>,
) {
    constructor(context: Context) : this(
        context = context,
        preloadedCategories = null,
        preloadedLessons = null,
        preloadedGrowthCatalog = null,
        builtInCaseStudyIds = ExpansionContentLibrary.caseStudies.map { it.id }.toSet(),
    )

    companion object {
        fun createInMemoryForTesting(
            categories: List<CategoryMeta>,
            lessons: List<LessonRecord>,
            growthCatalog: GrowthCatalogBundle = GrowthCatalogBundle(),
            builtInCaseStudyIds: Set<String> = ExpansionContentLibrary.caseStudies.map { it.id }.toSet(),
        ): CuyaCatalogRepository = CuyaCatalogRepository(
            context = null,
            preloadedCategories = categories,
            preloadedLessons = lessons,
            preloadedGrowthCatalog = growthCatalog,
            builtInCaseStudyIds = builtInCaseStudyIds,
        )
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val mergeLock = Any()
    private val revisionCounter = AtomicLong(0L)

    val categories: List<CategoryMeta> by lazy {
        preloadedCategories ?: runCatching {
            val raw = context!!.assets.open("lessons/categories.json").bufferedReader().use { it.readText() }
            json.decodeFromString<List<CategoryMeta>>(raw)
        }.getOrDefault(emptyList())
    }

    private val builtInLessons: List<LessonRecord> by lazy {
        preloadedLessons ?: runCatching {
            val raw = context!!.assets.open("lessons/lessons.json").bufferedReader().use { it.readText() }
            json.decodeFromString<List<LessonRecord>>(raw)
        }.getOrDefault(emptyList())
    }

    val growthCatalog: GrowthCatalogBundle by lazy {
        preloadedGrowthCatalog ?: runCatching {
            val raw = context!!.assets.open("lessons/growth_catalog.json").bufferedReader().use { it.readText() }
            json.decodeFromString<GrowthCatalogBundle>(raw)
        }.getOrDefault(GrowthCatalogBundle())
    }

    private val categoriesById: Map<String, CategoryMeta> by lazy {
        categories.associateBy { it.id }
    }

    private val builtInLessonsById: Map<String, LessonRecord> by lazy {
        builtInLessons.associateBy { it.id }
    }

    @Volatile
    private var runtimeSnapshot: CatalogRuntimeSnapshot? = null

    private fun currentSnapshot(): CatalogRuntimeSnapshot {
        runtimeSnapshot?.let { return it }
        synchronized(mergeLock) {
            runtimeSnapshot?.let { return it }
            val builtIn = builtInLessons
            val initial = CatalogRuntimeSnapshot(
                revision = 0L,
                mergedLessons = builtIn,
                mergedLessonsById = builtInLessonsById,
                lessonProvenanceById = emptyMap(),
                remoteCaseStudies = emptyList(),
                diagnostics = CatalogRemoteDiagnostics(revision = 0L),
            )
            runtimeSnapshot = initial
            return initial
        }
    }

    val lessons: List<LessonRecord>
        get() = currentSnapshot().mergedLessons

    fun preloadAll() {
        categoriesById
        currentSnapshot()
        growthCatalog
    }

    suspend fun refreshRemotePacks(localPackStore: LocalPackStore): CatalogRemoteDiagnostics =
        withContext(Dispatchers.IO) {
            val entries = runCatching { localPackStore.readActivePackBundleEntries() }.getOrDefault(emptyList())
            applyValidatedPackBundles(entries)
        }

    fun applyValidatedPackBundles(entries: List<InstalledPackBundleEntry>): CatalogRemoteDiagnostics =
        synchronized(mergeLock) {
            preloadAll()
            val validCategoryIds = categoriesById.keys
            val builtInIds = builtInLessonsById.keys

            val acceptedRemoteLessons = mutableListOf<LessonRecord>()
            val acceptedLessonIds = HashSet<String>(builtInIds)
            val lessonProvenances = LinkedHashMap<String, RemoteContentProvenance>()

            val acceptedCaseStudies = mutableListOf<RemoteCaseStudyEntry>()
            val acceptedCaseIds = HashSet<String>(builtInCaseStudyIds)

            val packSummaries = mutableListOf<ActiveRemotePackSummary>()
            val rejectedMessages = mutableListOf<String>()

            entries.forEach { entry ->
                val rec = entry.record
                val bundle = entry.bundle
                val prov = RemoteContentProvenance(
                    packId = rec.packId,
                    packVersion = rec.activeVersion,
                    sourceName = rec.sourceName.ifBlank { rec.title.ifBlank { rec.packId } },
                    license = rec.license.ifBlank { "Declared in pack" },
                    attribution = rec.attribution.ifBlank { rec.sourceName },
                    updatedDate = rec.updatedDate.ifBlank { rec.publishedDate },
                )

                var packLessonCount = 0
                var packCaseCount = 0

                if (bundle.lessons.size > MAX_LESSONS_PER_REMOTE_PACK) {
                    rejectedMessages += "${rec.packId}: lesson count ${bundle.lessons.size} exceeds cap $MAX_LESSONS_PER_REMOTE_PACK"
                } else {
                    bundle.lessons.forEach { lesson ->
                        if (acceptedRemoteLessons.size >= MAX_TOTAL_REMOTE_LESSONS) {
                            rejectedMessages += "${rec.packId}/${lesson.id}: global remote lesson cap reached"
                            return@forEach
                        }
                        if (!isValidRemoteLesson(lesson, validCategoryIds)) {
                            rejectedMessages += "${rec.packId}/${lesson.id}: invalid or incomplete lesson record"
                            return@forEach
                        }
                        if (lesson.id in builtInIds) {
                            rejectedMessages += "${rec.packId}/${lesson.id}: collides with built-in lesson"
                            return@forEach
                        }
                        if (!acceptedLessonIds.add(lesson.id)) {
                            rejectedMessages += "${rec.packId}/${lesson.id}: duplicate remote lesson id"
                            return@forEach
                        }
                        acceptedRemoteLessons += lesson
                        lessonProvenances[lesson.id] = prov
                        packLessonCount++
                    }
                }

                if (bundle.caseStudies.size > MAX_CASE_STUDIES_PER_REMOTE_PACK) {
                    rejectedMessages += "${rec.packId}: case study count ${bundle.caseStudies.size} exceeds cap $MAX_CASE_STUDIES_PER_REMOTE_PACK"
                } else {
                    bundle.caseStudies.forEach { cs ->
                        if (acceptedCaseStudies.size >= MAX_TOTAL_REMOTE_CASE_STUDIES) {
                            rejectedMessages += "${rec.packId}/${cs.id}: global remote case cap reached"
                            return@forEach
                        }
                        if (!isValidRemoteCaseStudy(cs, validCategoryIds)) {
                            rejectedMessages += "${rec.packId}/${cs.id}: invalid or unsafe case study"
                            return@forEach
                        }
                        if (cs.id in builtInCaseStudyIds || !acceptedCaseIds.add(cs.id)) {
                            rejectedMessages += "${rec.packId}/${cs.id}: duplicate or built-in case study id"
                            return@forEach
                        }
                        val spec = CaseStudySpec(
                            id = cs.id,
                            domainId = cs.domainId,
                            linkedTopicIds = emptyList(),
                            titleId = cs.titleId.trim(),
                            titleEn = cs.titleEn.trim(),
                            contextId = cs.summaryId.trim(),
                            contextEn = cs.summaryEn.trim(),
                            verifiedFactsId = listOf(
                                "Paket konten terverifikasi: ${rec.packId} v${rec.activeVersion} (${cs.license.trim()})",
                            ),
                            verifiedFactsEn = listOf(
                                "Verified remote content pack: ${rec.packId} v${rec.activeVersion} (${cs.license.trim()})",
                            ),
                            keyAssumptionsId = listOf(
                                "Atribusi sumber eksternal: ${cs.sourceName.trim()} (${prov.attribution.ifBlank { cs.sourceName.trim() }})",
                            ),
                            keyAssumptionsEn = listOf(
                                "External attribution: ${cs.sourceName.trim()} (${prov.attribution.ifBlank { cs.sourceName.trim() }})",
                            ),
                            uncertaintiesId = listOf(
                                "Diimpor dari paket remote JSON; rujuk sumber asli untuk konteks kebijakan atau angka terbaru.",
                            ),
                            uncertaintiesEn = listOf(
                                "Delivered via remote JSON pack; consult the primary source URL for the latest figures or updates.",
                            ),
                            actionableLessonId = "Bandingkan klaim studi kasus ini dengan konteks lokal dan simpan catatan kritis ke Vault.",
                            actionableLessonEn = "Compare this case study with your local context and archive critical takeaways in your Vault.",
                            evidence = listOf(
                                EvidenceRecord(
                                    id = "remote_ev_${rec.packId}_${cs.id}",
                                    title = cs.titleEn.ifBlank { cs.titleId },
                                    sourceName = cs.sourceName.trim(),
                                    url = cs.sourceUrl.trim(),
                                    license = cs.license.trim(),
                                    evidenceType = EvidenceType.INSTITUTIONAL_GUIDE,
                                    epistemicStatus = EpistemicStatus.FACT,
                                    verificationState = VerificationState.VERIFIED,
                                    attribution = prov.attribution.ifBlank { "${rec.packId} v${rec.activeVersion}" },
                                ),
                            ),
                        )
                        acceptedCaseStudies += RemoteCaseStudyEntry(caseStudy = spec, provenance = prov)
                        packCaseCount++
                    }
                }

                packSummaries += ActiveRemotePackSummary(
                    packId = rec.packId,
                    version = rec.activeVersion,
                    title = rec.title.ifBlank { rec.packId },
                    sourceName = prov.sourceName,
                    license = prov.license,
                    lessonCount = packLessonCount,
                    caseStudyCount = packCaseCount,
                )
            }

            val nextRevision = revisionCounter.incrementAndGet()
            val merged = builtInLessons + acceptedRemoteLessons
            val diagnostics = CatalogRemoteDiagnostics(
                revision = nextRevision,
                activePacks = packSummaries,
                rejectedMessages = rejectedMessages,
                totalRemoteLessons = acceptedRemoteLessons.size,
                totalRemoteCaseStudies = acceptedCaseStudies.size,
            )
            runtimeSnapshot = CatalogRuntimeSnapshot(
                revision = nextRevision,
                mergedLessons = merged,
                mergedLessonsById = merged.associateBy { it.id },
                lessonProvenanceById = lessonProvenances,
                remoteCaseStudies = acceptedCaseStudies,
                diagnostics = diagnostics,
            )
            diagnostics
        }

    private fun isValidRemoteLesson(lesson: LessonRecord, validCategoryIds: Set<String>): Boolean {
        if (lesson.id.isBlank() || lesson.id.length > 80) return false
        if (lesson.categoryId !in validCategoryIds) return false
        if (lesson.estimatedMinutes !in 1..120) return false
        if (lesson.localizations.isEmpty()) return false
        val hasValidLocalization = lesson.localizations.values.any { loc ->
            loc.title.isNotBlank() && loc.summaryIntro.isNotBlank()
        }
        if (!hasValidLocalization) return false
        lesson.localizations.values.forEach { loc ->
            loc.references.forEach { ref ->
                val url = ref.url?.trim()
                if (!url.isNullOrEmpty()) {
                    if (!isValidSafeHttpsUrl(url) || UpdateCapabilityBoundary.isForbiddenExecutableReference(url)) {
                        return false
                    }
                }
            }
        }
        return true
    }

    private fun isValidRemoteCaseStudy(
        item: com.example.updates.PublishedCaseStudyItem,
        validCategoryIds: Set<String>,
    ): Boolean {
        if (item.id.isBlank() || item.id.length > 80) return false
        if (item.domainId !in validCategoryIds) return false
        if (item.titleId.isBlank() && item.titleEn.isBlank()) return false
        if (item.summaryId.isBlank() && item.summaryEn.isBlank()) return false
        if (item.sourceName.isBlank() || item.license.isBlank()) return false
        if (!isValidSafeHttpsUrl(item.sourceUrl) || UpdateCapabilityBoundary.isForbiddenExecutableReference(item.sourceUrl)) {
            return false
        }
        return true
    }

    fun catalogRevision(): Long = currentSnapshot().revision

    fun isRemoteLesson(lessonId: String): Boolean =
        currentSnapshot().lessonProvenanceById.containsKey(lessonId)

    fun lessonProvenance(lessonId: String): RemoteContentProvenance? =
        currentSnapshot().lessonProvenanceById[lessonId]

    fun remoteCaseStudies(): List<RemoteCaseStudyEntry> =
        currentSnapshot().remoteCaseStudies

    fun remoteDiagnostics(): CatalogRemoteDiagnostics =
        currentSnapshot().diagnostics

    fun getCategoryMeta(categoryId: String): CategoryMeta? =
        categoriesById[categoryId]

    fun getLessonRecord(lessonId: String): LessonRecord? =
        currentSnapshot().mergedLessonsById[lessonId]

    fun comparisonForLesson(lessonId: String, language: AppLanguage): TopicComparisonSpec? =
        growthCatalog.comparisons[language.code]?.get(lessonId)

    fun microExperiments(language: AppLanguage): List<MicroExperimentSpec> =
        growthCatalog.microExperiments[language.code].orEmpty()

    fun microExperimentForLesson(lessonId: String, language: AppLanguage): MicroExperimentSpec? =
        microExperiments(language).find { it.lessonId == lessonId }

    fun thinkExercises(language: AppLanguage): List<ThinkExerciseSpec> =
        growthCatalog.thinkExercises[language.code].orEmpty()

    fun thinkExerciseForLesson(lessonId: String, language: AppLanguage): ThinkExerciseSpec? =
        thinkExercises(language).find { it.lessonId == lessonId }

    fun visualDiscoveries(language: AppLanguage): List<VisualDiscoveryHighlight> =
        growthCatalog.visualDiscoveries[language.code].orEmpty()

    fun visualDiscoveryForLesson(lessonId: String, language: AppLanguage): VisualDiscoveryHighlight? =
        visualDiscoveries(language).find { it.lessonId == lessonId }
}

