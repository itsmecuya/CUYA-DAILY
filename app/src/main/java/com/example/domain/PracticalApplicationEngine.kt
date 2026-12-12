package com.example.domain

import com.example.model.ActionExperimentRecord
import com.example.model.ActionHistoryEvent
import com.example.model.ActionHistoryEventType
import com.example.model.AppLanguage
import com.example.model.DecisionSimulationRecord
import com.example.model.ExperimentEvaluationOutcome
import com.example.model.ExperimentLifecycleStatus
import com.example.model.LessonSummary
import com.example.model.RiskToleranceLevel
import com.example.model.StoredActivityData

data class PracticalValidationIssue(
    val entityId: String,
    val reason: String,
)

data class PracticalCatalogValidationResult(
    val validScenarios: List<PracticalScenarioBilingualSpec>,
    val validExperiments: List<PracticalExperimentBilingualSpec>,
    val issues: List<PracticalValidationIssue>,
)

fun validatePracticalCatalog(
    scenarios: List<PracticalScenarioBilingualSpec> = CURATED_PRACTICAL_SCENARIO_SPECS,
    experiments: List<PracticalExperimentBilingualSpec> = CURATED_PRACTICAL_EXPERIMENT_SPECS,
    validTopicIds: Set<String>,
): PracticalCatalogValidationResult {
    val issues = mutableListOf<PracticalValidationIssue>()
    val seenScenarioIds = mutableSetOf<String>()
    val validScenarios = mutableListOf<PracticalScenarioBilingualSpec>()

    scenarios.forEach { s ->
        when {
            s.id.isBlank() -> issues += PracticalValidationIssue(s.id, "Blank scenario ID")
            !seenScenarioIds.add(s.id) -> issues += PracticalValidationIssue(s.id, "Duplicate scenario ID")
            s.relatedTopicIds.isEmpty() || s.relatedTopicIds.any { it !in validTopicIds } ->
                issues += PracticalValidationIssue(s.id, "Invalid or empty relatedTopicIds: ${s.relatedTopicIds}")
            s.titleId.isBlank() || s.titleEn.isBlank() ||
                s.situationId.isBlank() || s.situationEn.isBlank() ||
                s.problemStatementId.isBlank() || s.problemStatementEn.isBlank() ->
                issues += PracticalValidationIssue(s.id, "Missing bilingual scenario headline/situation/problem")
            s.knownFactsId.isEmpty() || s.knownFactsEn.isEmpty() ||
                s.assumptionsId.isEmpty() || s.assumptionsEn.isEmpty() ||
                s.uncertainOutcomesId.isEmpty() || s.uncertainOutcomesEn.isEmpty() ->
                issues += PracticalValidationIssue(s.id, "Missing facts, assumptions, or uncertain outcomes")
            s.options.size < 2 -> issues += PracticalValidationIssue(s.id, "Scenario needs at least 2 options")
            s.options.any {
                it.id.isBlank() || it.labelId.isBlank() || it.labelEn.isBlank() ||
                    it.benefitsId.isBlank() || it.benefitsEn.isBlank() ||
                    it.risksId.isBlank() || it.risksEn.isBlank() ||
                    it.shortTermId.isBlank() || it.shortTermEn.isBlank() ||
                    it.longTermId.isBlank() || it.longTermEn.isBlank() ||
                    it.reversibleEffectsId.isBlank() || it.reversibleEffectsEn.isBlank() ||
                    it.hardToReverseEffectsId.isBlank() || it.hardToReverseEffectsEn.isBlank() ||
                    it.tradeOffSummaryId.isBlank() || it.tradeOffSummaryEn.isBlank()
            } -> issues += PracticalValidationIssue(s.id, "Option missing bilingual trade-off or consequence fields")
            else -> validScenarios += s
        }
    }

    val validScenarioIds = validScenarios.map { it.id }.toSet()
    val seenExpIds = mutableSetOf<String>()
    val validExperiments = mutableListOf<PracticalExperimentBilingualSpec>()

    experiments.forEach { exp ->
        when {
            exp.id.isBlank() -> issues += PracticalValidationIssue(exp.id, "Blank experiment ID")
            !seenExpIds.add(exp.id) -> issues += PracticalValidationIssue(exp.id, "Duplicate experiment ID")
            exp.relatedTopicIds.isEmpty() || exp.relatedTopicIds.any { it !in validTopicIds } ->
                issues += PracticalValidationIssue(exp.id, "Invalid relatedTopicIds: ${exp.relatedTopicIds}")
            exp.relatedScenarioIds.any { it !in validScenarioIds } ->
                issues += PracticalValidationIssue(exp.id, "Unknown relatedScenarioIds: ${exp.relatedScenarioIds}")
            exp.titleId.isBlank() || exp.titleEn.isBlank() ||
                exp.hypothesisId.isBlank() || exp.hypothesisEn.isBlank() ||
                exp.intendedActionId.isBlank() || exp.intendedActionEn.isBlank() ||
                exp.durationConditionId.isBlank() || exp.durationConditionEn.isBlank() ||
                exp.measurementCriteriaId.isBlank() || exp.measurementCriteriaEn.isBlank() ->
                issues += PracticalValidationIssue(exp.id, "Missing bilingual experiment metadata")
            else -> validExperiments += exp
        }
    }

    return PracticalCatalogValidationResult(
        validScenarios = validScenarios,
        validExperiments = validExperiments,
        issues = issues,
    )
}

enum class PriorityAlignmentState {
    ALIGNED,
    PARTIAL_TRADEOFF,
    TENSION,
    NO_PRIORITY_SELECTED,
}

data class DecisionEvaluationResult(
    val scenarioId: String,
    val chosenOption: PracticalOption,
    val matchedPriorities: List<String>,
    val unmetPriorities: List<String>,
    val alignmentState: PriorityAlignmentState,
    val alignmentSummary: String,
    val riskToleranceNote: String,
    val constraintCheckNote: String,
    val tradeOffGuidance: String,
    val highImpactCaveat: String?,
)

fun evaluateDecisionSimulation(
    scenario: PracticalScenario,
    chosenOption: PracticalOption,
    selectedPriorities: List<String>,
    riskTolerance: RiskToleranceLevel,
    language: AppLanguage,
): DecisionEvaluationResult {
    val isId = language == AppLanguage.ID
    val cleanPriorities = selectedPriorities.distinct()
    val matched = cleanPriorities.filter { it in chosenOption.supportedPriorities }
    val unmet = cleanPriorities.filter { it !in chosenOption.supportedPriorities }

    val alignmentState = when {
        cleanPriorities.isEmpty() -> PriorityAlignmentState.NO_PRIORITY_SELECTED
        unmet.isEmpty() -> PriorityAlignmentState.ALIGNED
        matched.isNotEmpty() -> PriorityAlignmentState.PARTIAL_TRADEOFF
        else -> PriorityAlignmentState.TENSION
    }

    val alignmentSummary = when (alignmentState) {
        PriorityAlignmentState.NO_PRIORITY_SELECTED -> if (isId) {
            "Anda belum memilih prioritas pribadi. Pilihan ini paling kuat melayani: ${chosenOption.supportedPriorities.joinToString(", ").ifBlank { "-" }}."
        } else {
            "No personal priorities selected yet. This option mainly serves: ${chosenOption.supportedPriorities.joinToString(", ").ifBlank { "-" }}."
        }
        PriorityAlignmentState.ALIGNED -> if (isId) {
            "Opsi ini selaras dengan seluruh ${matched.size} prioritas yang Anda pilih, namun konsekuensi jangka pendek/panjangnya tetap perlu dimitigasi."
        } else {
            "This option aligns with all ${matched.size} selected priorities, while still carrying short- vs. long-term trade-offs."
        }
        PriorityAlignmentState.PARTIAL_TRADEOFF -> if (isId) {
            "Opsi ini memenuhi ${matched.size} prioritas Anda, tetapi menuntut kompromi pada ${unmet.size} prioritas lainnya."
        } else {
            "This choice supports ${matched.size} of your priorities while trading off ${unmet.size} other priority area(s)."
        }
        PriorityAlignmentState.TENSION -> if (isId) {
            "Perhatian: opsi ini tidak menonjol pada prioritas utama yang Anda tandai — tinjau kembali apakah alasan Anda memang mengutamakan kenyamanan atau kecepatan sesaat."
        } else {
            "Heads-up: this choice tensions against the priorities you marked — check whether short-term ease is overriding your stated goals."
        }
    }

    val riskToleranceNote = when {
        riskTolerance == chosenOption.riskLevel -> if (isId) {
            "Tingkat risiko opsi selaras dengan toleransi risiko yang Anda pilih."
        } else {
            "Option risk profile matches your chosen risk tolerance."
        }
        riskTolerance == RiskToleranceLevel.CAUTIOUS && chosenOption.riskLevel == RiskToleranceLevel.EXPLORATORY -> if (isId) {
            "Toleransi Anda berhati-hati, sedangkan opsi ini membawa konsekuensi paling sulit dibalik — pertimbangkan batas pengaman tambahan."
        } else {
            "Your tolerance is cautious while this path carries harder-to-reverse risk — consider tightening safeguards first."
        }
        else -> if (isId) {
            "Toleransi risiko Anda berbeda sedikit dari karakter opsi ini — perhatikan perbedaan dampak jangka pendek dan jangka panjangnya."
        } else {
            "Your tolerance differs slightly from this path's profile — inspect the short-term vs. long-term spread closely."
        }
    }

    val constraintCheckNote = if (scenario.constraints.isNotEmpty()) {
        if (isId) {
            "Uji kembali terhadap kendala nyata: ${scenario.constraints.joinToString(" • ")}"
        } else {
            "Check against active constraints: ${scenario.constraints.joinToString(" • ")}"
        }
    } else ""

    val highImpactCaveat = if (scenario.highImpactAdvisoryRequired) {
        if (isId) {
            "Catatan kehati-hatian: Skenario berdampak tinggi ini melatih struktur penilaian, bukan pengganti saran medis, keuangan, atau hukum profesional."
        } else {
            "High-impact caveat: This simulation exercises judgment structure and never replaces licensed medical, financial, or legal advice."
        }
    } else {
        null
    }

    return DecisionEvaluationResult(
        scenarioId = scenario.id,
        chosenOption = chosenOption,
        matchedPriorities = matched,
        unmetPriorities = unmet,
        alignmentState = alignmentState,
        alignmentSummary = alignmentSummary,
        riskToleranceNote = riskToleranceNote,
        constraintCheckNote = constraintCheckNote,
        tradeOffGuidance = chosenOption.tradeOffSummary,
        highImpactCaveat = highImpactCaveat,
    )
}

data class ExperimentTransitionOutcome(
    val updatedRecord: ActionExperimentRecord?,
    val historyEvent: ActionHistoryEvent?,
    val wasDuplicateOrNoOp: Boolean,
    val validationError: String? = null,
)

/**
 * Deterministic state machine for voluntary practical experiments.
 * Strictly guards lifecycle timestamps, prevents duplicate status history, never frames abandonment
 * as personal failure, and NEVER alters lesson completion or topic mastery.
 */
fun applyExperimentLifecycleTransition(
    spec: PracticalExperimentSpec,
    existing: ActionExperimentRecord?,
    targetStatus: ExperimentLifecycleStatus,
    actualOutcomeNote: String = existing?.actualOutcomeNote.orEmpty(),
    evaluationOutcome: ExperimentEvaluationOutcome? = existing?.evaluationOutcome,
    obstacleNote: String = existing?.obstacleNote.orEmpty(),
    reflectionNote: String = existing?.reflectionNote.orEmpty(),
    abandonedReason: String = existing?.abandonedReason.orEmpty(),
    nowEpochMs: Long = System.currentTimeMillis(),
    language: AppLanguage = AppLanguage.ID,
): ExperimentTransitionOutcome {
    val isId = language == AppLanguage.ID
    val cleanOutcome = actualOutcomeNote.trim().take(280)
    val cleanObstacle = obstacleNote.trim().take(200)
    val cleanReflection = reflectionNote.trim().take(280)
    val cleanAbandoned = abandonedReason.trim().take(180)

    if (targetStatus == ExperimentLifecycleStatus.EVALUATED &&
        evaluationOutcome == null &&
        cleanOutcome.isEmpty()
    ) {
        return ExperimentTransitionOutcome(
            updatedRecord = null,
            historyEvent = null,
            wasDuplicateOrNoOp = true,
            validationError = if (isId) {
                "Pilih hasil evaluasi atau tulis catatan hasil nyata sebelum menandai Dievaluasi."
            } else {
                "Pick an evaluation outcome or record what happened before marking Evaluated."
            },
        )
    }

    val sameStatusAndNotes = existing != null &&
        existing.status == targetStatus &&
        existing.actualOutcomeNote == cleanOutcome &&
        existing.evaluationOutcome == evaluationOutcome &&
        existing.obstacleNote == cleanObstacle &&
        existing.reflectionNote == cleanReflection &&
        existing.abandonedReason == cleanAbandoned

    if (sameStatusAndNotes) {
        return ExperimentTransitionOutcome(
            updatedRecord = existing,
            historyEvent = null,
            wasDuplicateOrNoOp = true,
        )
    }

    val nextRecord = ActionExperimentRecord(
        experimentId = spec.id,
        domainId = spec.domainId,
        relatedLessonIds = spec.relatedTopicIds,
        category = spec.category,
        status = targetStatus,
        plannedAtEpochMs = existing?.plannedAtEpochMs
            ?: if (targetStatus == ExperimentLifecycleStatus.PLANNED) nowEpochMs else null,
        startedAtEpochMs = existing?.startedAtEpochMs
            ?: if (targetStatus == ExperimentLifecycleStatus.STARTED || targetStatus == ExperimentLifecycleStatus.COMPLETED || targetStatus == ExperimentLifecycleStatus.EVALUATED) {
                nowEpochMs
            } else {
                null
            },
        completedAtEpochMs = existing?.completedAtEpochMs
            ?: if (targetStatus == ExperimentLifecycleStatus.COMPLETED || targetStatus == ExperimentLifecycleStatus.EVALUATED) {
                nowEpochMs
            } else {
                null
            },
        evaluatedAtEpochMs = if (targetStatus == ExperimentLifecycleStatus.EVALUATED) {
            existing?.evaluatedAtEpochMs ?: nowEpochMs
        } else {
            existing?.evaluatedAtEpochMs
        },
        abandonedAtEpochMs = if (targetStatus == ExperimentLifecycleStatus.ABANDONED) {
            nowEpochMs
        } else {
            null
        },
        actualOutcomeNote = cleanOutcome,
        evaluationOutcome = evaluationOutcome,
        obstacleNote = cleanObstacle,
        reflectionNote = cleanReflection,
        abandonedReason = cleanAbandoned,
        updatedAtEpochMs = nowEpochMs,
    )

    val eventType = when (targetStatus) {
        ExperimentLifecycleStatus.PLANNED -> ActionHistoryEventType.EXPERIMENT_PLANNED
        ExperimentLifecycleStatus.STARTED -> ActionHistoryEventType.EXPERIMENT_STARTED
        ExperimentLifecycleStatus.COMPLETED -> ActionHistoryEventType.EXPERIMENT_COMPLETED
        ExperimentLifecycleStatus.EVALUATED -> ActionHistoryEventType.EXPERIMENT_EVALUATED
        ExperimentLifecycleStatus.ABANDONED -> ActionHistoryEventType.EXPERIMENT_ABANDONED
    }

    val summary = when (targetStatus) {
        ExperimentLifecycleStatus.PLANNED -> spec.durationCondition
        ExperimentLifecycleStatus.STARTED -> spec.intendedAction.take(120)
        ExperimentLifecycleStatus.COMPLETED -> cleanOutcome.ifBlank { spec.measurementCriteria.take(120) }
        ExperimentLifecycleStatus.EVALUATED -> cleanOutcome.ifBlank { cleanReflection.take(120) }
        ExperimentLifecycleStatus.ABANDONED -> cleanAbandoned.ifBlank {
            if (isId) "Dijeda / disesuaikan ulang tanpa beban" else "Paused / adjusted gently"
        }
    }

    val statusChanged = existing?.status != targetStatus
    val historyEvent = if (statusChanged) {
        ActionHistoryEvent(
            id = nowEpochMs + (0..999).random(),
            domainId = spec.domainId,
            topicIds = spec.relatedTopicIds,
            entityId = spec.id,
            eventType = eventType,
            title = spec.title,
            summary = summary,
            statusTag = targetStatus.name,
            timestampEpochMs = nowEpochMs,
        )
    } else {
        null
    }

    return ExperimentTransitionOutcome(
        updatedRecord = nextRecord,
        historyEvent = historyEvent,
        wasDuplicateOrNoOp = false,
    )
}

enum class ActionDateRangeFilter {
    ALL,
    LAST_7_DAYS,
    LAST_30_DAYS,
}

fun filterActionHistory(
    events: List<ActionHistoryEvent>,
    domainId: String? = null,
    statusFilter: ExperimentLifecycleStatus? = null,
    topicId: String? = null,
    dateRange: ActionDateRangeFilter = ActionDateRangeFilter.ALL,
    nowEpochMs: Long = System.currentTimeMillis(),
): List<ActionHistoryEvent> {
    val dayMs = 24L * 60L * 60L * 1000L
    val cutoffMs = when (dateRange) {
        ActionDateRangeFilter.ALL -> Long.MIN_VALUE
        ActionDateRangeFilter.LAST_7_DAYS -> nowEpochMs - 7L * dayMs
        ActionDateRangeFilter.LAST_30_DAYS -> nowEpochMs - 30L * dayMs
    }
    return events
        .filter { ev ->
            (domainId.isNullOrBlank() || ev.domainId == domainId) &&
                (topicId.isNullOrBlank() || topicId in ev.topicIds) &&
                (statusFilter == null || ev.statusTag == statusFilter.name) &&
                ev.timestampEpochMs >= cutoffMs
        }
        .sortedByDescending { it.timestampEpochMs }
}

/**
 * Separated metrics keeping learning completion, retention, decision simulations,
 * action completion, and outcome evaluations strictly separate — never merged into a single score.
 */
data class PracticalMetricsSummary(
    val totalScenarios: Int,
    val simulatedDecisionsCount: Int,
    val decisionsWithReflectionCount: Int,
    val totalExperiments: Int,
    val plannedCount: Int,
    val startedCount: Int,
    val completedCount: Int,
    val evaluatedCount: Int,
    val abandonedCount: Int,
    val evaluatedHelpfulCount: Int,
) {
    val hasAnyPracticalActivity: Boolean
        get() = simulatedDecisionsCount > 0 ||
            plannedCount > 0 ||
            startedCount > 0 ||
            completedCount > 0 ||
            evaluatedCount > 0 ||
            abandonedCount > 0
}

fun computePracticalMetricsSummary(
    activity: StoredActivityData,
    totalScenarios: Int = CURATED_PRACTICAL_SCENARIO_SPECS.size,
    totalExperiments: Int = CURATED_PRACTICAL_EXPERIMENT_SPECS.size,
): PracticalMetricsSummary {
    val sims = activity.decisionSimulations.values.filter { !it.selectedOptionId.isNullOrBlank() }
    val expRecords = activity.actionExperiments.values
    return PracticalMetricsSummary(
        totalScenarios = totalScenarios,
        simulatedDecisionsCount = sims.size,
        decisionsWithReflectionCount = sims.count { it.reflectionNote.isNotBlank() },
        totalExperiments = totalExperiments,
        plannedCount = expRecords.count { it.status == ExperimentLifecycleStatus.PLANNED },
        startedCount = expRecords.count { it.status == ExperimentLifecycleStatus.STARTED },
        completedCount = expRecords.count { it.status == ExperimentLifecycleStatus.COMPLETED },
        evaluatedCount = expRecords.count { it.status == ExperimentLifecycleStatus.EVALUATED },
        abandonedCount = expRecords.count { it.status == ExperimentLifecycleStatus.ABANDONED },
        evaluatedHelpfulCount = expRecords.count {
            it.status == ExperimentLifecycleStatus.EVALUATED &&
                it.evaluationOutcome == ExperimentEvaluationOutcome.HELPFUL_KEEP
        },
    )
}

data class PracticalGrowthInsight(
    val id: String,
    val claim: String,
    val evidence: String,
    val timeframeLabel: String,
    val dataSufficiency: InsightDataSufficiency,
    val suggestedActionLabel: String,
    val targetScenarioId: String? = null,
    val targetLessonId: String? = null,
    val opensActionHistory: Boolean = false,
)

/**
 * Generates strictly conservative, non-diagnostic practical insights grounded only in recorded
 * decisions, experiment lifecycles, and reflections. Never infers personality, IQ, or financial status.
 */
fun computePracticalGrowthInsights(
    activity: StoredActivityData,
    lessons: List<LessonSummary>,
    language: AppLanguage,
    nowEpochMs: Long = System.currentTimeMillis(),
): List<PracticalGrowthInsight> {
    val isId = language == AppLanguage.ID
    val metrics = computePracticalMetricsSummary(activity)
    val scenariosById = CURATED_PRACTICAL_SCENARIO_SPECS.associateBy { it.id }
    val experimentsById = CURATED_PRACTICAL_EXPERIMENT_SPECS.associateBy { it.id }
    val lessonsById = lessons.associateBy { it.id }

    if (!metrics.hasAnyPracticalActivity) {
        val starter = CURATED_PRACTICAL_SCENARIO_SPECS.firstOrNull()
        return listOf(
            PracticalGrowthInsight(
                id = "practical_insufficient",
                claim = if (isId) {
                    "Belum ada simulasi keputusan atau eksperimen nyata yang tercatat."
                } else {
                    "No practical decision simulations or experiments recorded yet."
                },
                evidence = if (isId) {
                    "Berdasarkan data lokal perangkat: 0 skenario disimulasikan & 0 eksperimen aksi."
                } else {
                    "Local device record: 0 scenarios simulated & 0 action experiments."
                },
                timeframeLabel = if (isId) "Semua waktu" else "All time",
                dataSufficiency = InsightDataSufficiency.INSUFFICIENT,
                suggestedActionLabel = if (isId) "Coba 1 Skenario Keputusan" else "Try 1 Decision Scenario",
                targetScenarioId = starter?.id,
            )
        )
    }

    val insights = mutableListOf<PracticalGrowthInsight>()
    val sufficiency = if (
        metrics.evaluatedCount + metrics.completedCount + metrics.decisionsWithReflectionCount >= 3
    ) {
        InsightDataSufficiency.GOOD
    } else {
        InsightDataSufficiency.LOW
    }

    // 1. Started or Completed experiment waiting for actual outcome evaluation
    val awaitingEvaluation = activity.actionExperiments.values
        .filter {
            it.status == ExperimentLifecycleStatus.STARTED ||
                it.status == ExperimentLifecycleStatus.COMPLETED
        }
        .minByOrNull { it.updatedAtEpochMs }
    if (awaitingEvaluation != null) {
        val expSpec = experimentsById[awaitingEvaluation.experimentId]
        val title = expSpec?.let { if (isId) it.titleId else it.titleEn } ?: awaitingEvaluation.experimentId
        val daysWaiting = ((nowEpochMs - awaitingEvaluation.updatedAtEpochMs) / (24L * 60L * 60L * 1000L))
            .coerceAtLeast(0L)
        insights += PracticalGrowthInsight(
            id = "practical_eval_pending",
            claim = if (isId) {
                "Eksperimen '$title' siap dievaluasi hasil nyatanya."
            } else {
                "Experiment '$title' is ready for an honest outcome evaluation."
            },
            evidence = if (isId) {
                "Status saat ini: ${awaitingEvaluation.status.name} (diperbarui $daysWaiting hari lalu)."
            } else {
                "Current lifecycle state: ${awaitingEvaluation.status.name} (updated $daysWaiting day(s) ago)."
            },
            timeframeLabel = if (isId) "Siklus aktif" else "Active cycle",
            dataSufficiency = InsightDataSufficiency.LOW,
            suggestedActionLabel = if (isId) "Catat Hasil di Riwayat Aksi" else "Log Outcome in Action History",
            targetLessonId = expSpec?.relatedTopicIds?.firstOrNull(),
            opensActionHistory = true,
        )
    }

    // 2. Simulated decisions without reflection note yet
    val unreflectedSim = activity.decisionSimulations.values
        .firstOrNull { !it.selectedOptionId.isNullOrBlank() && it.reflectionNote.isBlank() }
    if (unreflectedSim != null) {
        val sc = scenariosById[unreflectedSim.scenarioId]
        val title = sc?.let { if (isId) it.titleId else it.titleEn } ?: unreflectedSim.scenarioId
        insights += PracticalGrowthInsight(
            id = "practical_decision_reflect",
            claim = if (isId) {
                "Simulasi '$title' sudah memilih opsi, belum disertai refleksi pribadi."
            } else {
                "Simulation '$title' has a chosen path without a reflection note yet."
            },
            evidence = if (isId) {
                "Tercatat ${metrics.simulatedDecisionsCount} simulasi keputusan, ${metrics.decisionsWithReflectionCount} memiliki catatan refleksi."
            } else {
                "${metrics.simulatedDecisionsCount} simulated decision(s) recorded, ${metrics.decisionsWithReflectionCount} with reflection."
            },
            timeframeLabel = if (isId) "Riwayat simulasi lokal" else "Local simulation log",
            dataSufficiency = sufficiency,
            suggestedActionLabel = if (isId) "Lengkapi Refleksi Skenario" else "Complete Scenario Reflection",
            targetScenarioId = unreflectedSim.scenarioId,
        )
    }

    // 3. Evaluated experiment ready to connect back to an unfinished topic
    val evaluatedExp = activity.actionExperiments.values
        .firstOrNull { it.status == ExperimentLifecycleStatus.EVALUATED }
    if (evaluatedExp != null) {
        val expSpec = experimentsById[evaluatedExp.experimentId]
        val uncompletedRelated = expSpec?.relatedTopicIds
            ?.mapNotNull { lessonsById[it] }
            ?.firstOrNull { !it.isCompleted }
        if (uncompletedRelated != null) {
            insights += PracticalGrowthInsight(
                id = "practical_transfer_to_topic",
                claim = if (isId) {
                    "Hasil eksperimen nyata Anda terhubung langsung ke topik '${uncompletedRelated.title}'."
                } else {
                    "Your evaluated experiment connects directly to topic '${uncompletedRelated.title}'."
                },
                evidence = if (isId) {
                    "${metrics.evaluatedCount} eksperimen sudah dievaluasi; topik terkait masih belum selesai."
                } else {
                    "${metrics.evaluatedCount} evaluated experiment(s); related concept topic is still unfinished."
                },
                timeframeLabel = if (isId) "Pengetahuan ↔ Tindakan" else "Knowledge ↔ Action",
                dataSufficiency = sufficiency,
                suggestedActionLabel = if (isId) "Buka Topik Terkait" else "Open Linked Topic",
                targetLessonId = uncompletedRelated.id,
            )
        }
    }

    // 4. Neutral normalization when user paused/abandoned experiments
    if (metrics.abandonedCount > 0 && insights.size < 3) {
        insights += PracticalGrowthInsight(
            id = "practical_neutral_adjustment",
            claim = if (isId) {
                "${metrics.abandonedCount} eksperimen dijeda atau disesuaikan ulang—informasi ini membantu memilih ukuran langkah yang lebih cocok."
            } else {
                "${metrics.abandonedCount} experiment(s) were paused or adjusted—this feedback helps pick better-sized steps next."
            },
            evidence = if (isId) {
                "${metrics.completedCount + metrics.evaluatedCount} selesai/dievaluasi vs ${metrics.abandonedCount} disesuaikan ulang."
            } else {
                "${metrics.completedCount + metrics.evaluatedCount} completed/evaluated vs. ${metrics.abandonedCount} adjusted."
            },
            timeframeLabel = if (isId) "Semua waktu" else "All time",
            dataSufficiency = sufficiency,
            suggestedActionLabel = if (isId) "Tinjau Riwayat Aksi" else "Review Action History",
            opensActionHistory = true,
        )
    }

    if (insights.isEmpty()) {
        insights += PracticalGrowthInsight(
            id = "practical_steady_loop",
            claim = if (isId) {
                "Alur Keputusan → Tindakan → Evaluasi berjalan selaras pada data lokal Anda."
            } else {
                "Your Decision → Action → Evaluation loop is active in local records."
            },
            evidence = if (isId) {
                "${metrics.simulatedDecisionsCount} simulasi keputusan • ${metrics.evaluatedCount} eksperimen dievaluasi."
            } else {
                "${metrics.simulatedDecisionsCount} decision simulation(s) • ${metrics.evaluatedCount} evaluated experiment(s)."
            },
            timeframeLabel = if (isId) "Data lokal saat ini" else "Current local records",
            dataSufficiency = sufficiency,
            suggestedActionLabel = if (isId) "Lihat Riwayat Aksi" else "Open Action History",
            opensActionHistory = true,
        )
    }

    return insights.take(3)
}

fun scenariosForLesson(
    lessonId: String,
    language: AppLanguage,
): List<PracticalScenario> = CURATED_PRACTICAL_SCENARIO_SPECS
    .filter { lessonId in it.relatedTopicIds }
    .map { it.localize(language) }

fun experimentsForLesson(
    lessonId: String,
    language: AppLanguage,
): List<PracticalExperimentSpec> = CURATED_PRACTICAL_EXPERIMENT_SPECS
    .filter { lessonId in it.relatedTopicIds }
    .map { it.localize(language) }
