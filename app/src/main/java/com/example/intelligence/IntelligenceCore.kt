package com.example.intelligence

import com.example.core.contracts.EpistemicStatus
import com.example.core.contracts.EvidenceRecord
import com.example.core.contracts.ProvenanceValidator
import com.example.core.contracts.UserApprovedProfileContext
import com.example.core.contracts.toEvidenceRecord
import com.example.model.AppLanguage
import com.example.model.LessonRecord
import com.example.model.StoredActivityData
import com.example.model.UserPreferences

object IntelligenceProviderCatalog {
    val LOCAL_RULE_BASED = AiProviderDescriptor(
        providerId = "cuya_local_rules",
        displayName = "CUYA Deterministic Local Engine",
        kind = IntelligenceProviderKind.LOCAL_RULE_BASED,
        authMethod = ProviderAuthMethod.NONE_REQUIRED,
        requiresSeparateProviderAuth = false,
        requiresUserConsent = false,
        availableModels = listOf("deterministic-rules-v1"),
        quotaNote = "Unlimited local execution (device CPU only).",
        usageLimits = "Bounded by local curated catalog and device storage.",
        pricingDisclosure = "Rp0 — always free and offline.",
        dataRetentionPolicy = "Zero external transmission; stays strictly inside device memory/DataStore.",
        revocationMethod = "Always available locally; no account or network binding.",
        availabilityState = ProviderAvailabilityState.READY,
        supportsOffline = true,
    )

    val ON_DEVICE_SLM_SLOT = AiProviderDescriptor(
        providerId = "on_device_slm",
        displayName = "On-Device Local Model (Future)",
        kind = IntelligenceProviderKind.ON_DEVICE_MODEL,
        authMethod = ProviderAuthMethod.NONE_REQUIRED,
        requiresSeparateProviderAuth = false,
        requiresUserConsent = true,
        availableModels = emptyList(),
        quotaNote = "Device hardware dependent (RAM >= 6 GB recommended; not bundled in 3 GB RAM baseline APK).",
        usageLimits = "Offline execution only when an approved local model runtime is installed.",
        pricingDisclosure = "Rp0 (no cloud inference fee).",
        dataRetentionPolicy = "On-device only; prompts never leave the phone.",
        revocationMethod = "Toggle off in Settings -> AI & Privacy.",
        availabilityState = ProviderAvailabilityState.UNSUPPORTED_IN_BUILD,
        supportsOffline = true,
    )

    val GEMINI_OFFICIAL_SLOT = AiProviderDescriptor(
        providerId = "gemini_official",
        displayName = "Google Gemini (Official API / User-Authorized)",
        kind = IntelligenceProviderKind.GEMINI_API,
        authMethod = ProviderAuthMethod.OFFICIAL_USER_API_KEY,
        requiresSeparateProviderAuth = true,
        requiresUserConsent = true,
        requiredScopes = listOf("explicit-user-gemini-authorization"),
        availableModels = listOf("gemini-2.5-flash"),
        quotaNote = "Subject to official Google AI Studio / Gemini API free-tier or user-configured quota. Consumer Google login alone does NOT unlock Gemini API access.",
        usageLimits = "Strict user opt-in; never auto-triggered on app launch.",
        pricingDisclosure = "Free-tier limits or user-owned billing depending on official Google AI Studio setup; Rp0 default remains inactive.",
        dataRetentionPolicy = "Controlled by Google Gemini API terms for the configured authorization method; personal notes excluded unless explicitly approved.",
        revocationMethod = "Disconnect or revoke API authorization inside CUYA Settings and Google AI Studio.",
        availabilityState = ProviderAvailabilityState.REQUIRES_SEPARATE_AUTHORIZATION,
        supportsOffline = false,
    )

    val EXTERNAL_PROVIDER_SLOT = AiProviderDescriptor(
        providerId = "external_official_provider",
        displayName = "External AI Provider (Provider-Agnostic Slot)",
        kind = IntelligenceProviderKind.EXTERNAL_OFFICIAL_PROVIDER,
        authMethod = ProviderAuthMethod.OFFICIAL_OAUTH_GRANT,
        requiresSeparateProviderAuth = true,
        requiresUserConsent = true,
        availableModels = emptyList(),
        quotaNote = "Defined by the connected provider's official OAuth/API policy. Consumer chat subscriptions do not grant third-party API quota unless officially stated.",
        usageLimits = "Explicit per-request approval and sanitized context only.",
        pricingDisclosure = "Opt-in only; never enabled by default.",
        dataRetentionPolicy = "Governed by the selected provider's API privacy policy.",
        revocationMethod = "Revoke OAuth token and clear local token vault entry.",
        availabilityState = ProviderAvailabilityState.REQUIRES_SEPARATE_AUTHORIZATION,
        supportsOffline = false,
    )

    fun defaults(): List<AiProviderDescriptor> = listOf(
        LOCAL_RULE_BASED,
        ON_DEVICE_SLM_SLOT,
        GEMINI_OFFICIAL_SLOT,
        EXTERNAL_PROVIDER_SLOT,
    )
}

object IntelligenceContextAssembler {
    fun assembleProfileContext(
        preferences: UserPreferences,
        activity: StoredActivityData,
        weakTopicIds: List<String> = emptyList(),
        activeSkillIds: List<String> = emptyList(),
        includeApprovedNotesSummary: Boolean = false,
        redactedNoteSummary: String = "",
    ): UserApprovedProfileContext {
        val completedIds = activity.progress.filterValues { it.isCompleted }.keys.toList()
        return UserApprovedProfileContext(
            languageCode = preferences.language.code,
            learnerAlias = preferences.learnerName,
            focusDomainIds = preferences.focusCategoryIds,
            dailyGoalMinutes = preferences.dailyGoalMinutes,
            completedTopicIds = completedIds,
            weakTopicIds = weakTopicIds,
            activeSkillIds = activeSkillIds,
            approvedPersonalNotesIncluded = includeApprovedNotesSummary && redactedNoteSummary.isNotBlank(),
            redactedSummaryNote = if (includeApprovedNotesSummary) redactedNoteSummary else "",
        ).sanitized()
    }

    fun gatherEvidenceFromLessons(
        lessons: List<LessonRecord>,
        topicIds: Set<String>,
        language: AppLanguage,
        maxItems: Int = 6,
    ): List<EvidenceRecord> {
        if (lessons.isEmpty() || maxItems <= 0) return emptyList()
        val langCode = language.code
        return lessons
            .asSequence()
            .filter { topicIds.isEmpty() || it.id in topicIds }
            .flatMap { lesson ->
                val refs = lesson.localizations[langCode]?.references.orEmpty()
                refs.mapIndexed { idx, ref ->
                    ref.toEvidenceRecord(id = "${lesson.id}_ref_$idx")
                }.asSequence()
            }
            .filter { ProvenanceValidator.validate(it).isValid }
            .distinctBy { it.url ?: it.title }
            .take(maxItems)
            .toList()
    }
}

class LocalRuleBasedIntelligenceProvider : CuyaIntelligenceProvider {
    override val descriptor: AiProviderDescriptor = IntelligenceProviderCatalog.LOCAL_RULE_BASED

    override fun supports(taskKind: IntelligenceTaskKind): Boolean = true

    override suspend fun reason(request: ReasoningRequest): Result<ReasoningResponse> = runCatching {
        val isId = request.language == AppLanguage.ID
        val validEvidence = request.knowledgeContext.filter { ProvenanceValidator.validate(it).isValid }
        val cleanQuery = request.query.trim().take(240)
        val focusSummary = request.profileContext.focusDomainIds.joinToString(", ").ifBlank {
            if (isId) "lintas domain umum" else "general cross-domain"
        }

        val (headline, answer, nextAction) = when (request.taskKind) {
            IntelligenceTaskKind.CROSS_DOMAIN_SYNTHESIS -> Triple(
                if (isId) "Sintesis Lintas Domain Lokal" else "Local Cross-Domain Synthesis",
                if (isId) {
                    "Analisis deterministik memetakan topik '$cleanQuery' ke fokus [$focusSummary] dengan ${validEvidence.size} referensi tervalidasi dan ${request.profileContext.completedTopicIds.size} topik selesai."
                } else {
                    "Deterministic synthesis connects '$cleanQuery' to focus areas [$focusSummary] across ${validEvidence.size} verified references and ${request.profileContext.completedTopicIds.size} completed topics."
                },
                if (isId) "Buka Peta Pengetahuan untuk melihat jembatan antar-topik." else "Open the Knowledge Map to inspect cross-topic bridges.",
            )
            IntelligenceTaskKind.DECISION_TRADEOFF_ASSIST -> Triple(
                if (isId) "Kerangka Trade-Off Keputusan (Aturan Lokal)" else "Decision Trade-Off Frame (Local Rules)",
                if (isId) {
                    "Untuk '$cleanQuery', pisahkan fakta yang diketahui, asumsi yang belum teruji, batas waktu/biaya, serta dampak jangka pendek vs dampak yang sulit dibalik."
                } else {
                    "For '$cleanQuery', separate known facts, untested assumptions, time/budget constraints, and short-term vs hard-to-reverse consequences."
                },
                if (isId) "Uji opsi Anda di Simulator Keputusan." else "Test your options in the Decision Simulator.",
            )
            IntelligenceTaskKind.EVIDENCE_CHECK -> Triple(
                if (isId) "Pemeriksaan Bukti & Sumber Lokal" else "Local Evidence & Provenance Check",
                if (validEvidence.isEmpty()) {
                    if (isId) "Belum ada sumber terverifikasi terpasang untuk '$cleanQuery'. Perlakukan klaim ini sebagai hipotesis sementara hingga sumber primer ditemukan."
                    else "No verified sources are attached for '$cleanQuery' yet. Treat this claim as provisional until checked against a primary source."
                } else {
                    if (isId) "Tersedia ${validEvidence.size} catatan sumber tervalidasi (${validEvidence.first().sourceName}) untuk meninjau '$cleanQuery'."
                    else "Found ${validEvidence.size} validated evidence records (including ${validEvidence.first().sourceName}) to ground '$cleanQuery'."
                },
                if (isId) "Periksa sumber primer dan keterbatasan klaim." else "Inspect primary sources and stated limitations.",
            )
            IntelligenceTaskKind.MENTOR_REFLECTION_PROMPT -> Triple(
                if (isId) "Pertanyaan Refleksi Terarah" else "Guided Reflection Prompt",
                if (isId) {
                    "Apa satu pola kecil yang berhasil pada topik '$cleanQuery', dan hambatan paling realistis apa yang ingin Anda antisipasi minggu ini?"
                } else {
                    "What is one small pattern that worked around '$cleanQuery', and which practical obstacle do you want to plan for this week?"
                },
                if (isId) "Catat refleksi singkat 1–2 kalimat secara lokal." else "Save a concise 1–2 sentence local reflection.",
            )
            IntelligenceTaskKind.RESEARCH_QUESTION_FRAME -> Triple(
                if (isId) "Rumusan Pertanyaan Riset" else "Research Question Framing",
                if (isId) {
                    "Ubah '$cleanQuery' menjadi pertanyaan yang dapat diuji: apa variabel pembandingnya, rentang waktunya, dan bukti yang dapat membantahnya?"
                } else {
                    "Turn '$cleanQuery' into a testable question: what is the comparison baseline, timeframe, and evidence that could falsify your hypothesis?"
                },
                if (isId) "Cari sumber terbuka via Penjelajah Pengetahuan Terbuka." else "Query open references via the Open Knowledge Explorer.",
            )
            IntelligenceTaskKind.SKILL_NEXT_STEP -> Triple(
                if (isId) "Langkah Latihan Kompetensi Berikutnya" else "Next Skill Practice Step",
                if (isId) {
                    "Fokus aktif [$focusSummary]. Terapkan satu micro-experiment terukur sebelum menganggap keterampilan '$cleanQuery' sudah dikuasai."
                } else {
                    "Active focus [$focusSummary]. Run one measurable micro-experiment before treating '$cleanQuery' as mastered."
                },
                if (isId) "Pilih eksperimen 5–15 menit di Hub Tantangan." else "Start a 5–15 minute experiment in the Challenge Hub.",
            )
        }

        ReasoningResponse(
            requestId = request.requestId,
            providerId = descriptor.providerId,
            providerKind = IntelligenceProviderKind.LOCAL_RULE_BASED,
            isGenerativeAi = false,
            headline = headline,
            answerText = answer,
            epistemicStatus = EpistemicStatus.PRACTICAL_GUIDANCE,
            uncertainty = if (validEvidence.isNotEmpty()) {
                UncertaintyLevel.MODERATE_HEURISTIC
            } else {
                UncertaintyLevel.HIGH_UNCERTAINTY_EXPLORATORY
            },
            uncertaintyReason = if (isId) {
                "Dihasilkan oleh aturan deterministik lokal tanpa model generatif atau saran profesional."
            } else {
                "Produced by deterministic local rules without generative AI or professional advice."
            },
            evidenceUsed = validEvidence,
            recommendedNextAction = nextAction,
            limitations = if (isId) {
                "Bukan saran medis, hukum, atau keuangan; tidak mengakses AI eksternal."
            } else {
                "Educational framing only, not medical/legal/financial advice; zero external AI calls used."
            },
            fallbackTriggered = false,
            modelIdUsed = "deterministic-rules-v1",
        )
    }
}

data class AiRouterDiagnosticEntry(
    val timestampEpochMs: Long,
    val requestId: String,
    val requestedProviderId: String,
    val resolvedProviderId: String,
    val fallbackTriggered: Boolean,
    val reasonCode: String,
    val latencyMs: Long,
    val estimatedPromptTokens: Int,
)

class IntelligenceRouter(
    private val providers: List<CuyaIntelligenceProvider>,
    private val fallbackProvider: CuyaIntelligenceProvider = LocalRuleBasedIntelligenceProvider(),
    private val clockEpochMs: () -> Long = { System.currentTimeMillis() },
) {
    private val diagnosticLock = Any()
    private val diagnosticBuffer = ArrayDeque<AiRouterDiagnosticEntry>()

    fun listDescriptors(): List<AiProviderDescriptor> =
        (providers.map { it.descriptor } + fallbackProvider.descriptor).distinctBy { it.providerId }

    suspend fun listCurrentDescriptors(nowEpochMs: Long = clockEpochMs()): List<AiProviderDescriptor> {
        val current = providers.map { it.currentDescriptor(nowEpochMs) } + fallbackProvider.currentDescriptor(nowEpochMs)
        return current.distinctBy { it.providerId }
    }

    fun recentDiagnostics(): List<AiRouterDiagnosticEntry> = synchronized(diagnosticLock) {
        diagnosticBuffer.toList()
    }

    private fun recordDiagnostic(entry: AiRouterDiagnosticEntry) {
        synchronized(diagnosticLock) {
            if (diagnosticBuffer.size >= 40) {
                diagnosticBuffer.removeFirst()
            }
            diagnosticBuffer.addLast(entry)
        }
    }

    suspend fun dispatch(
        request: ReasoningRequest,
        isOnline: Boolean,
    ): Result<ReasoningResponse> {
        val startedMs = clockEpochMs()
        val rawCtx = request.profileContext.sanitized()
        val sanitizedCtx = if (request.allowPersonalNotesSummary) {
            rawCtx
        } else {
            rawCtx.copy(approvedPersonalNotesIncluded = false, redactedSummaryNote = "")
        }
        val safeRequest = request.copy(
            profileContext = sanitizedCtx,
            knowledgeContext = request.knowledgeContext.filter { ProvenanceValidator.validate(it).isValid },
        )
        val (_, minimizationReport) = buildMinimizedPromptPayload(safeRequest)

        val preferredId = safeRequest.preferredProviderId?.trim()?.takeIf { it.isNotEmpty() }
        val preferred = preferredId?.let { id ->
            providers.find { it.descriptor.providerId == id }
        }

        var denyReason: String? = null
        if (preferred != null && preferred.descriptor.providerId != fallbackProvider.descriptor.providerId) {
            val availability = preferred.evaluateAvailability(startedMs)
            when {
                !preferred.supports(safeRequest.taskKind) ->
                    denyReason = "Selected provider does not support ${safeRequest.taskKind.name}."
                preferred.descriptor.requiresUserConsent &&
                    (!safeRequest.allowExternalAi || !safeRequest.explicitUserConsentGranted) ->
                    denyReason = "External AI consent not granted."
                !preferred.descriptor.supportsOffline && !isOnline ->
                    denyReason = "Device is offline; external AI skipped."
                availability != ProviderAvailabilityState.READY ->
                    denyReason = "Provider not ready (${availability.name})."
                else -> {
                    val result = try {
                        preferred.reason(safeRequest)
                    } catch (cancel: kotlinx.coroutines.CancellationException) {
                        throw cancel
                    } catch (t: Throwable) {
                        Result.failure(t)
                    }
                    val response = result.getOrNull()
                    if (response != null && response.validate().isValid) {
                        val elapsed = (clockEpochMs() - startedMs).coerceAtLeast(0L)
                        val enriched = response.copy(
                            minimizationReport = response.minimizationReport ?: minimizationReport,
                            latencyMs = elapsed,
                        )
                        recordDiagnostic(
                            AiRouterDiagnosticEntry(
                                timestampEpochMs = clockEpochMs(),
                                requestId = safeRequest.requestId,
                                requestedProviderId = preferred.descriptor.providerId,
                                resolvedProviderId = enriched.providerId,
                                fallbackTriggered = false,
                                reasonCode = "PROVIDER_SUCCESS",
                                latencyMs = elapsed,
                                estimatedPromptTokens = minimizationReport.estimatedPromptTokens,
                            ),
                        )
                        return Result.success(enriched)
                    } else {
                        denyReason = result.exceptionOrNull()?.message
                            ?: response?.validate()?.issues?.joinToString("; ")
                            ?: "Provider response validation failed."
                    }
                }
            }
        } else if (preferredId != null && preferredId != fallbackProvider.descriptor.providerId) {
            denyReason = "Provider '$preferredId' unavailable in build; fell back to local rules."
        }

        val fellBack = preferredId != null && preferredId != fallbackProvider.descriptor.providerId
        return fallbackProvider.reason(safeRequest).map { response ->
            val elapsed = (clockEpochMs() - startedMs).coerceAtLeast(0L)
            val resolved = response.copy(
                fallbackTriggered = fellBack,
                fallbackReason = if (fellBack) denyReason else null,
                minimizationReport = minimizationReport,
                latencyMs = elapsed,
            )
            recordDiagnostic(
                AiRouterDiagnosticEntry(
                    timestampEpochMs = clockEpochMs(),
                    requestId = safeRequest.requestId,
                    requestedProviderId = preferredId ?: fallbackProvider.descriptor.providerId,
                    resolvedProviderId = resolved.providerId,
                    fallbackTriggered = fellBack,
                    reasonCode = if (fellBack) (denyReason ?: "FALLBACK_TO_LOCAL") else "LOCAL_DEFAULT",
                    latencyMs = elapsed,
                    estimatedPromptTokens = minimizationReport.estimatedPromptTokens,
                ),
            )
            resolved
        }
    }
}
