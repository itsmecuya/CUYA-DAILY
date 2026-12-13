package com.example.expansion

import com.example.core.contracts.DomainEventCategory
import com.example.core.contracts.EpistemicStatus
import com.example.core.contracts.EvidenceRecord
import com.example.domain.CURATED_PRACTICAL_SCENARIO_SPECS
import com.example.domain.RetentionAnalyticsSummary
import com.example.domain.TopicReviewStatus
import com.example.intelligence.IntelligenceContextAssembler
import com.example.intelligence.IntelligenceTaskKind
import com.example.intelligence.ReasoningRequest
import com.example.intelligence.ReasoningResponse
import com.example.model.AppLanguage
import com.example.model.DecisionCalibrationEntry
import com.example.model.ExperimentLifecycleStatus
import com.example.model.IntelligenceBenchmarkSnapshot
import com.example.model.LessonRecord
import com.example.model.LessonSummary
import com.example.model.StoredActivityData
import com.example.model.StoredDomainEventRecord
import com.example.model.StoredProjectMilestoneRecord
import com.example.model.StoredProjectRecord
import com.example.model.StoredProjectTaskRecord
import com.example.model.StoredSimulationRecord
import com.example.model.StoredSimulationStepRecord
import com.example.model.UserPreferences
import com.example.model.VaultNoteRecord
import com.example.projects.ExternalActionChannel
import com.example.projects.ProjectActionEngine
import com.example.projects.ProjectMilestone
import com.example.projects.ProjectPlan
import com.example.projects.ProjectProgressSnapshot
import com.example.projects.ProjectTask
import com.example.projects.ProjectTaskStatus
import com.example.simulation.GeneralizedSimulationEngine
import com.example.simulation.SimulationDefinition
import com.example.simulation.SimulationRunState
import com.example.simulation.SimulationStepHistoryItem
import com.example.skills.SkillAssessmentEvaluator
import com.example.skills.SkillAssessmentResult
import com.example.skills.SkillDefinition
import com.example.skills.SkillEvidenceItem
import com.example.skills.SkillEvidenceKind
import com.example.skills.SkillProgressionTier
import com.example.skills.localizedLabel
import kotlin.math.pow
import kotlin.math.roundToInt

data class ExpertLensAnalysis(
    val lensTitle: String,
    val framingQuestion: String,
    val structuredInsight: String,
    val blindSpotCheck: String,
    val epistemicStatus: EpistemicStatus = EpistemicStatus.PRACTICAL_GUIDANCE,
)

data class ExpertCouncilDossier(
    val topicQuery: String,
    val lenses: List<ExpertLensAnalysis>,
    val evidenceFound: List<EvidenceRecord>,
    val nonImpersonationDisclosure: String,
)

data class DecisionMatrixCriterion(
    val name: String,
    val weight1to5: Int,
    val optionAScore1to5: Int,
    val optionBScore1to5: Int,
)

data class DecisionMatrixEvaluation(
    val optionATotal: Int,
    val optionBTotal: Int,
    val winnerLabel: String,
    val preMortemPrompt: String,
    val reversibilityNote: String,
)

data class FinancialHealthEvaluation(
    val emergencyRunwayMonths: Double,
    val savingsRatePercent: Int,
    val debtLoadPercent: Int,
    val projectedFiveYearCompound: Long,
    val resilienceStatus: String,
    val disclaimer: String,
)

data class MultiPerspectiveSynthesis(
    val topic: String,
    val analyticalLenses: List<ExpertLensAnalysis>,
    val steelmanCounterPosition: String,
    val preMortemFailureMode: String,
    val evidenceSources: List<EvidenceRecord>,
    val uncertaintyDisclosure: String,
)

data class LongitudinalIntelligenceReport(
    val hasSufficientData: Boolean,
    val evidencePointsCount: Int,
    val requiredMinimumPoints: Int,
    val headline: String,
    val observedPatterns: List<String>,
    val blindSpots: List<String>,
    val recommendedNextFocus: String,
)

data class OpportunityRadarMatch(
    val id: String,
    val title: String,
    val domainId: String,
    val categoryBadge: String,
    val rationale: String,
    val nextConcreteStep: String,
    val matchScorePercent: Int,
)

data class KnowledgeToActionProposal(
    val proposalId: String,
    val sourceLabel: String,
    val targetGoalTitle: String,
    val domainId: String,
    val suggestedSteps: List<String>,
    val requiresExplicitUserConfirmation: Boolean = true,
)

data class AdaptiveExperiencePlan(
    val recommendedMinutes: Int,
    val cognitiveLoadLabel: String,
    val suggestCalmMode: Boolean,
    val primaryFocusReason: String,
    val nextStepLabel: String,
)

data class DailyGrowthPulse(
    val readinessScorePercent: Int,
    val streakOrActiveDays: Int,
    val activeExperimentsCount: Int,
    val activeProjectTasksCount: Int,
    val pendingCalibrationsCount: Int,
    val vaultNotesCount: Int,
    val headline: String,
    val suggestedMicroAction: String,
    val targetLabId: ExpansionLabId,
)

object CrossModuleIntelligenceEngine {
    fun buildExpertCouncil(
        query: String,
        lessonRecords: List<LessonRecord>,
        language: AppLanguage,
    ): ExpertCouncilDossier {
        val isId = language == AppLanguage.ID
        val clean = query.trim().ifBlank {
            if (isId) "Keputusan pertumbuhan & produktivitas pribadi" else "Personal growth & high-stakes decision"
        }
        val lower = clean.lowercase()
        val matchedTopics = lessonRecords.filter { rec ->
            val loc = rec.localizations[language.code] ?: rec.localizations["id"]
            val text = "${loc?.title.orEmpty()} ${loc?.summaryIntro.orEmpty()}".lowercase()
            lower.split(Regex("\\s+")).any { token -> token.length >= 3 && token in text }
        }.map { it.id }.toSet()

        val evidence = IntelligenceContextAssembler.gatherEvidenceFromLessons(
            lessons = lessonRecords,
            topicIds = matchedTopics,
            language = language,
            maxItems = 4,
        ) + ExpansionContentLibrary.caseStudies
            .filter { cs ->
                lower.split(Regex("\\s+")).any { tok -> tok.length >= 3 && (tok in cs.titleId.lowercase() || tok in cs.titleEn.lowercase()) }
            }
            .flatMap { it.evidence }
            .take(3)

        val lenses = listOf(
            ExpertLensAnalysis(
                lensTitle = if (isId) "1. Lensa Prinsip Dasar (First Principles)" else "1. First Principles Lens",
                framingQuestion = if (isId) "Komponen fakta apa yang benar-benar tidak dapat dinegosiasikan pada '$clean'?" else "Which physical/factual constraints are non-negotiable in '$clean'?",
                structuredInsight = if (isId) "Pisahkan batasan nyata (waktu, modal, bukti) dari kebiasaan lama yang hanya diwariskan." else "Separate hard constraints (time, capital, verified evidence) from inherited conventions.",
                blindSpotCheck = if (isId) "Apakah Anda menyamakan 'cara yang biasa dilakukan' dengan 'syarat wajib'?" else "Are you mistaking a familiar habit for an unbreakable constraint?",
            ),
            ExpertLensAnalysis(
                lensTitle = if (isId) "2. Lensa Sistem & Efek Orde Kedua" else "2. Systems & Second-Order Lens",
                framingQuestion = if (isId) "Apa konsekuensi lanjutan 3–12 bulan setelah langkah pertama diambil?" else "What happens 3–12 months after the first move succeeds?",
                structuredInsight = if (isId) "Periksa umpan balik insentif, kelelahan, dan dampak ke pihak lain di luar metrik jangka pendek." else "Trace incentive loops, burnout drag, and downstream impacts beyond immediate metrics.",
                blindSpotCheck = if (isId) "Apakah solusi cepat hari ini menciptakan hambatan baru bulan depan?" else "Does today's quick fix silently create next month's bottleneck?",
            ),
            ExpertLensAnalysis(
                lensTitle = if (isId) "3. Lensa Perilaku & Audit Bias" else "3. Behavioral & Bias Audit Lens",
                framingQuestion = if (isId) "Bias apa yang paling mungkin membelokkan penilaian Anda sekarang?" else "Which cognitive bias is most likely distorting your current judgment?",
                structuredInsight = if (isId) "Uji risiko overconfidence, sunk-cost, atau bias konfirmasi dengan menetapkan syarat kegagalan sebelumnya." else "Test for overconfidence, sunk-cost fallacy, or confirmation bias with pre-committed failure triggers.",
                blindSpotCheck = if (isId) "Apa bukti konkret yang akan membuat Anda mengubah pikiran?" else "What specific evidence would make you reverse your current stance?",
            ),
            ExpertLensAnalysis(
                lensTitle = if (isId) "4. Lensa Bukti Empiris & Sumber" else "4. Empirical Evidence Lens",
                framingQuestion = if (isId) "Seberapa kuat data primer yang tersedia untuk '$clean'?" else "How strong is primary empirical support around '$clean'?",
                structuredInsight = if (evidence.isNotEmpty()) {
                    if (isId) "Ditemukan ${evidence.size} rujukan institusi/materi terkait (mis. ${evidence.first().sourceName})." else "Found ${evidence.size} grounded references (e.g., ${evidence.first().sourceName})."
                } else {
                    if (isId) "Belum ada rujukan langsung yang cocok—perlakukan klaim sebagai hipotesis kerja untuk diuji." else "No direct matching references attached—treat conclusions as testable hypotheses."
                },
                blindSpotCheck = if (isId) "Pastikan membedakan korelasi, opini, dan bukti teruji." else "Explicitly separate correlation, anecdote, and controlled verification.",
            ),
            ExpertLensAnalysis(
                lensTitle = if (isId) "5. Lensa Eksekusi & Reversibilitas" else "5. Execution & Reversibility Lens",
                framingQuestion = if (isId) "Versi uji kecil apa yang bisa dilakukan dalam 48 jam dengan risiko rendah?" else "What small, reversible 48-hour test validates the core assumption?",
                structuredInsight = if (isId) "Ubah rencana besar menjadi eksperimen 2 minggu dengan biaya terbatas dan tenggat evaluasi." else "Convert sweeping plans into a bounded 2-week trial with an explicit review date.",
                blindSpotCheck = if (isId) "Jangan mengunci komitmen permanen sebelum uji kecil berjalan." else "Avoid irreversible commitments before running a low-cost trial.",
            ),
        )

        val disclosure = if (isId) {
            "Dewan Analitis CUYA adalah kerangka berpikir multi-lensa deterministik lokal—bukan penasihat manusia, bukan tokoh ahli nyata, dan bukan saran medis/hukum/keuangan."
        } else {
            "CUYA Expert Council is a local deterministic multi-lens analytical framework—never impersonating living human experts and never providing medical/legal/financial counsel."
        }

        return ExpertCouncilDossier(
            topicQuery = clean,
            lenses = lenses,
            evidenceFound = evidence,
            nonImpersonationDisclosure = disclosure,
        )
    }

    fun buildStudioReasoningRequest(
        taskKind: IntelligenceTaskKind,
        query: String,
        prefs: UserPreferences,
        activity: StoredActivityData,
        retention: RetentionAnalyticsSummary,
        lessonRecords: List<LessonRecord>,
        topicIds: Set<String> = emptySet(),
        nowEpochMs: Long = System.currentTimeMillis(),
    ): ReasoningRequest {
        val weakIds = retention.prioritizedQueue
            .filter { it.status == TopicReviewStatus.WEAK_REINFORCEMENT || it.isDueForReview }
            .take(4)
            .map { it.lesson.id }
        val allowExternal = prefs.consentGrants[com.example.identity.ConsentScope.EXTERNAL_AI_PROVIDER.name] == true
        val allowNotes = prefs.consentGrants[com.example.identity.ConsentScope.PERSONAL_NOTES_IN_AI_CONTEXT.name] == true
        val latestNoteSummary = if (allowNotes) {
            val latestVault = activity.vaultNotes.firstOrNull()
            if (latestVault != null) {
                "${latestVault.title}: ${latestVault.body}".take(200)
            } else {
                activity.progress.values.firstOrNull { !it.reflectionNote.isNullOrBlank() }?.reflectionNote.orEmpty().take(200)
            }
        } else {
            ""
        }
        val context = IntelligenceContextAssembler.assembleProfileContext(
            preferences = prefs,
            activity = activity,
            weakTopicIds = weakIds,
            activeSkillIds = ExpansionCatalog.curatedSkills().map { it.skillId },
            includeApprovedNotesSummary = allowNotes && latestNoteSummary.isNotBlank(),
            redactedNoteSummary = latestNoteSummary,
        )
        val filterTopics = topicIds.ifEmpty { weakIds.toSet() }
        val evidence = IntelligenceContextAssembler.gatherEvidenceFromLessons(
            lessons = lessonRecords,
            topicIds = filterTopics,
            language = prefs.language,
            maxItems = 4,
        )
        val defaultQuery = if (prefs.language == AppLanguage.ID) {
            "prioritas belajar dan tindak lanjut minggu ini"
        } else {
            "learning focus and weekly follow-through"
        }
        return ReasoningRequest(
            requestId = "${taskKind.name.lowercase()}_$nowEpochMs",
            taskKind = taskKind,
            query = query.trim().ifBlank { defaultQuery },
            language = prefs.language,
            profileContext = context,
            knowledgeContext = evidence,
            allowExternalAi = allowExternal,
            explicitUserConsentGranted = allowExternal,
            preferredProviderId = prefs.preferredAiProviderId.ifBlank { "cuya_local_rules" },
            allowPersonalNotesSummary = allowNotes,
            requestedModelId = prefs.externalAiModelId.trim().takeIf { it.isNotEmpty() },
        )
    }

    fun buildReasoningRequestForMentor(
        query: String,
        prefs: UserPreferences,
        activity: StoredActivityData,
        retention: RetentionAnalyticsSummary,
        lessonRecords: List<LessonRecord>,
    ): ReasoningRequest = buildStudioReasoningRequest(
        taskKind = IntelligenceTaskKind.MENTOR_REFLECTION_PROMPT,
        query = query,
        prefs = prefs,
        activity = activity,
        retention = retention,
        lessonRecords = lessonRecords,
    )

    fun evaluateDecisionMatrix(
        optionALabel: String,
        optionBLabel: String,
        criteria: List<DecisionMatrixCriterion>,
        isTwoWayDoor: Boolean,
        language: AppLanguage,
    ): DecisionMatrixEvaluation {
        val isId = language == AppLanguage.ID
        val totalA = criteria.sumOf { it.weight1to5.coerceIn(1, 5) * it.optionAScore1to5.coerceIn(1, 5) }
        val totalB = criteria.sumOf { it.weight1to5.coerceIn(1, 5) * it.optionBScore1to5.coerceIn(1, 5) }
        val winner = when {
            totalA > totalB -> optionALabel.ifBlank { if (isId) "Opsi A" else "Option A" }
            totalB > totalA -> optionBLabel.ifBlank { if (isId) "Opsi B" else "Option B" }
            else -> if (isId) "Imbang (butuh uji pembeda)" else "Tie (design a tie-breaking test)"
        }
        val preMortem = if (isId) {
            "Pre-Mortem: Bayangkan 6 bulan lagi keputusan '$winner' gagal. Penyebab paling mungkin: asumsi yang tidak diuji atau kurangnya mitigasi batas waktu/biaya."
        } else {
            "Pre-Mortem: Imagine '$winner' fails 6 months from now. Most likely root cause: an untested baseline assumption or unbuffered cost/time overrun."
        }
        val revNote = if (isTwoWayDoor) {
            if (isId) "Pintu dua arah (reversible): jalankan eksperimen cepat, lalu tinjau ulang dengan data nyata." else "Two-way door (reversible): execute a small trial quickly and review real-world feedback."
        } else {
            if (isId) "Pintu satu arah (sulit dibalik): perlambat eksekusi, verifikasi asumsi kritis, dan catat prediksi ke Decision Calibration Journal." else "One-way door (hard to reverse): slow down, verify critical assumptions, and log a prediction in Decision Calibration Journal."
        }
        return DecisionMatrixEvaluation(totalA, totalB, winner, preMortem, revNote)
    }

    fun evaluateFinancialModel(
        monthlyIncome: Double,
        monthlyEssentials: Double,
        monthlyDebtPayment: Double,
        liquidSavings: Double,
        monthlySavingsContribution: Double,
        expectedAnnualReturnPercent: Double,
        language: AppLanguage,
    ): FinancialHealthEvaluation {
        val isId = language == AppLanguage.ID
        val safeIncome = monthlyIncome.coerceAtLeast(1.0)
        val safeEssentials = monthlyEssentials.coerceAtLeast(1.0)
        val runway = ((liquidSavings.coerceAtLeast(0.0) / safeEssentials) * 10.0).roundToInt() / 10.0
        val savingsRate = ((monthlySavingsContribution.coerceAtLeast(0.0) / safeIncome) * 100.0).roundToInt().coerceIn(0, 100)
        val debtRatio = ((monthlyDebtPayment.coerceAtLeast(0.0) / safeIncome) * 100.0).roundToInt().coerceIn(0, 100)

        val rMonthly = (expectedAnnualReturnPercent.coerceIn(0.0, 15.0) / 100.0) / 12.0
        var balance = liquidSavings.coerceAtLeast(0.0)
        repeat(60) {
            balance = balance * (1.0 + rMonthly) + monthlySavingsContribution.coerceAtLeast(0.0)
        }

        val status = when {
            debtRatio > 40 -> if (isId) "Waspada: rasio cicilan di atas 40% membatasi fleksibilitas arus kas." else "Caution: debt obligations above 40% squeeze monthly flexibility."
            runway < 3.0 -> if (isId) "Prioritaskan membangun penyangga dana darurat minimal 3 bulan pengeluaran pokok." else "Priority: build emergency runway toward 3+ months of essentials first."
            else -> if (isId) "Penyangga dasar >= 3 bulan dan rasio utang terkendali dalam model edukatif ini." else "Baseline >= 3 months runway and bounded debt ratio in this educational model."
        }
        val disclaimer = if (isId) {
            "Model matematika edukatif deterministik—bukan nasihat investasi, pajak, atau keuangan berlisensi. Imbal hasil masa depan tidak dijamin."
        } else {
            "Deterministic educational math model—not licensed financial, tax, or investment advice. Future returns are uncertain."
        }
        return FinancialHealthEvaluation(
            emergencyRunwayMonths = runway,
            savingsRatePercent = savingsRate,
            debtLoadPercent = debtRatio,
            projectedFiveYearCompound = balance.toLong(),
            resilienceStatus = status,
            disclaimer = disclaimer,
        )
    }

    fun evaluateAllSkills(
        activity: StoredActivityData,
        lessons: List<LessonSummary>,
    ): List<Pair<SkillDefinition, SkillAssessmentResult>> {
        val definitions = ExpansionCatalog.curatedSkills()
        val evidence = mutableListOf<SkillEvidenceItem>()
        val lessonById = lessons.associateBy { it.id }

        definitions.forEach { def ->
            def.linkedTopicIds.forEach { topicId ->
                val summary = lessonById[topicId]
                val prog = activity.progress[topicId]
                if (prog?.isCompleted == true) {
                    evidence += SkillEvidenceItem(
                        evidenceId = "open_$topicId",
                        skillId = def.skillId,
                        kind = SkillEvidenceKind.CONTENT_OPENED,
                        linkedEntityId = topicId,
                        recordedAtEpochMs = prog.updatedAtEpochMs,
                    )
                }
                val bestQuiz = prog?.bestQuizScore
                val totalQ = summary?.totalQuizQuestions ?: 0
                if (bestQuiz != null && totalQ > 0) {
                    val pct = ((bestQuiz * 100f) / totalQ).roundToInt().coerceIn(0, 100)
                    evidence += SkillEvidenceItem(
                        evidenceId = "quiz_$topicId",
                        skillId = def.skillId,
                        kind = SkillEvidenceKind.QUIZ_COMPLETED,
                        scorePercent = pct,
                        linkedEntityId = topicId,
                        recordedAtEpochMs = prog.updatedAtEpochMs,
                    )
                }
                val rev = activity.reviewStates[topicId]
                if (rev != null && rev.totalSuccessCount > 0) {
                    repeat(rev.totalSuccessCount.coerceAtMost(4)) { idx ->
                        evidence += SkillEvidenceItem(
                            evidenceId = "rev_${topicId}_$idx",
                            skillId = def.skillId,
                            kind = SkillEvidenceKind.SPACED_REVIEW_STRONG,
                            scorePercent = rev.lastScorePercent,
                            linkedEntityId = topicId,
                            recordedAtEpochMs = rev.lastReviewedAtEpochMs,
                        )
                    }
                }
            }

            activity.decisionSimulations.values
                .filter { it.domainId == def.domainId && !it.selectedOptionId.isNullOrBlank() }
                .forEach { sim ->
                    evidence += SkillEvidenceItem(
                        evidenceId = "dsim_${sim.scenarioId}",
                        skillId = def.skillId,
                        kind = SkillEvidenceKind.PRACTICAL_SIMULATION,
                        scorePercent = 85,
                        linkedEntityId = sim.scenarioId,
                        recordedAtEpochMs = sim.updatedAtEpochMs,
                    )
                }

            activity.storedSimulations.values
                .filter { it.isCompleted && mapSimDomainToCategory(it.domainTypeKey) == def.domainId }
                .forEach { gsim ->
                    evidence += SkillEvidenceItem(
                        evidenceId = "gsim_${gsim.simulationId}",
                        skillId = def.skillId,
                        kind = SkillEvidenceKind.PRACTICAL_SIMULATION,
                        scorePercent = if (gsim.constraintViolations.isEmpty()) 90 else 75,
                        linkedEntityId = gsim.simulationId,
                        recordedAtEpochMs = gsim.updatedAtEpochMs,
                    )
                }

            activity.actionExperiments.values
                .filter { it.domainId == def.domainId && it.status == ExperimentLifecycleStatus.EVALUATED }
                .forEach { exp ->
                    evidence += SkillEvidenceItem(
                        evidenceId = "exp_${exp.experimentId}",
                        skillId = def.skillId,
                        kind = SkillEvidenceKind.EXPERIMENT_EVALUATED,
                        scorePercent = 85,
                        linkedEntityId = exp.experimentId,
                        recordedAtEpochMs = exp.updatedAtEpochMs,
                    )
                }

            activity.storedProjects.values
                .filter { it.domainId == def.domainId && it.tasks.any { t -> t.statusKey == ProjectTaskStatus.DONE.name } }
                .forEach { proj ->
                    evidence += SkillEvidenceItem(
                        evidenceId = "proj_${proj.projectId}",
                        skillId = def.skillId,
                        kind = SkillEvidenceKind.PROJECT_MILESTONE_VERIFIED,
                        scorePercent = 90,
                        linkedEntityId = proj.projectId,
                        recordedAtEpochMs = proj.updatedAtEpochMs,
                    )
                }
        }

        return definitions.map { def ->
            val selfRating = activity.skillSelfRatings[def.skillId]
            def to SkillAssessmentEvaluator.evaluate(def, evidence, selfAssessmentPercent = selfRating)
        }
    }

    fun mapSimDomainToCategory(domainTypeKey: String): String = when (domainTypeKey) {
        "FINANCIAL", "BUSINESS", "CAREER", "NEGOTIATION" -> "money_entrepreneurship"
        "CONFLICT_RESOLUTION" -> "life_personal_development"
        "CRISIS_EDUCATION", "STRATEGIC_FORESIGHT" -> "world_civics_environment"
        "SCIENTIFIC_EXPERIMENT", "SYSTEMS_THINKING" -> "science_technology"
        else -> "thinking_decision_making"
    }

    fun toProjectPlan(record: StoredProjectRecord): ProjectPlan = ProjectPlan(
        projectId = record.projectId,
        goalTitle = record.goalTitle,
        domainId = record.domainId,
        linkedTopicIds = record.linkedTopicIds,
        deadlineEpochMs = record.deadlineEpochMs,
        milestones = record.milestones.map { m ->
            ProjectMilestone(m.milestoneId, m.title, m.targetSkillIds)
        },
        tasks = record.tasks.map { t ->
            ProjectTask(
                taskId = t.taskId,
                milestoneId = t.milestoneId,
                title = t.title,
                dependsOnTaskIds = t.dependsOnTaskIds,
                dueAtEpochMs = t.dueAtEpochMs,
                status = ProjectTaskStatus.entries.find { it.name == t.statusKey } ?: ProjectTaskStatus.TODO,
                obstacleNote = t.obstacleNote,
                outcomeNote = t.outcomeNote,
                externalActionChannel = ExternalActionChannel.entries.find { it.name == t.externalChannelKey }
                    ?: ExternalActionChannel.NONE,
                requiresExplicitUserConfirmation = t.requiresExplicitUserConfirmation,
            )
        },
        reflectionNote = record.reflectionNote,
        createdAtEpochMs = record.createdAtEpochMs,
    )

    fun computeProjectSnapshot(record: StoredProjectRecord, nowEpochMs: Long = System.currentTimeMillis()): ProjectProgressSnapshot =
        ProjectActionEngine.computeProgress(toProjectPlan(record), nowEpochMs)

    fun toSimulationRunState(record: StoredSimulationRecord): SimulationRunState = SimulationRunState(
        simulationId = record.simulationId,
        currentNodeId = record.currentNodeId,
        variables = record.variables,
        constraintViolations = record.constraintViolations,
        steps = record.steps.map { s ->
            SimulationStepHistoryItem(s.nodeId, s.chosenOptionId, s.consequenceSummary, s.timestampEpochMs)
        },
        isCompleted = record.isCompleted,
        reflectionNote = record.reflectionNote,
    )

    fun toStoredSimulationRecord(
        definition: SimulationDefinition,
        runState: SimulationRunState,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): StoredSimulationRecord = StoredSimulationRecord(
        simulationId = definition.simulationId,
        domainTypeKey = definition.domainType.name,
        currentNodeId = runState.currentNodeId,
        variables = runState.variables,
        constraintViolations = runState.constraintViolations,
        steps = runState.steps.map { s ->
            StoredSimulationStepRecord(s.nodeId, s.chosenOptionId, s.consequenceSummary, s.timestampEpochMs)
        },
        isCompleted = runState.isCompleted,
        reflectionNote = runState.reflectionNote,
        updatedAtEpochMs = nowEpochMs,
    )

    /** #33 CUYA Multi-Perspective Reasoning */
    fun buildMultiPerspectiveSynthesis(
        topic: String,
        lessonRecords: List<LessonRecord>,
        language: AppLanguage,
    ): MultiPerspectiveSynthesis {
        val isId = language == AppLanguage.ID
        val dossier = buildExpertCouncil(topic, lessonRecords, language)
        val steelman = if (isId) {
            "Argumen tandingan terkuat (Steelman) terhadap '$topic': keberhasilan bergantung pada biaya peluang waktu, resistensi manusia saat eksekusi, dan kondisi ketika asumsi utama meleset."
        } else {
            "Strongest counter-case (Steelman) on '$topic': success hinges on time opportunity cost, human coordination friction, and failure sensitivity if primary assumptions miss."
        }
        val preMortem = if (isId) {
            "Pre-mortem kegagalan: mengandalkan teori pasif tanpa uji lapangan berbatas 14 hari atau mengabaikan umpan balik negatif awal."
        } else {
            "Pre-mortem failure mode: relying on passive theory without a 14-day bounded field test or dismissing early disconfirming feedback."
        }
        val uncertainty = if (isId) {
            "Sintesis lintas-modul lokal tanpa AI eksternal; periksa setiap sumber primer dan validasi dengan konteks unik Anda."
        } else {
            "Local cross-module synthesis without external AI; verify primary sources and validate against your concrete constraints."
        }
        return MultiPerspectiveSynthesis(
            topic = dossier.topicQuery,
            analyticalLenses = dossier.lenses,
            steelmanCounterPosition = steelman,
            preMortemFailureMode = preMortem,
            evidenceSources = dossier.evidenceFound,
            uncertaintyDisclosure = uncertainty,
        )
    }

    /** #34 CUYA Long-Term Personal Intelligence */
    fun buildLongTermPersonalIntelligence(
        prefs: UserPreferences,
        activity: StoredActivityData,
        retention: RetentionAnalyticsSummary,
        skillResults: List<Pair<SkillDefinition, SkillAssessmentResult>>,
        calibrationSummary: DecisionCalibrationSummary,
    ): LongitudinalIntelligenceReport {
        val isId = prefs.language == AppLanguage.ID
        val reflectionsCount = activity.progress.values.count { !it.reflectionNote.isNullOrBlank() }
        val completedSims = activity.storedSimulations.values.count { it.isCompleted } + activity.decisionSimulations.size
        val evaluatedExperiments = activity.actionExperiments.values.count { it.status == ExperimentLifecycleStatus.EVALUATED }
        val evidencePoints = retention.completedCount +
            reflectionsCount +
            completedSims +
            evaluatedExperiments +
            calibrationSummary.resolvedCount +
            activity.vaultNotes.size
        val minimumRequired = 5
        val sufficient = evidencePoints >= minimumRequired

        if (!sufficient) {
            return LongitudinalIntelligenceReport(
                hasSufficientData = false,
                evidencePointsCount = evidencePoints,
                requiredMinimumPoints = minimumRequired,
                headline = if (isId) "Data Longitudinal Belum Mencukupi ($evidencePoints/$minimumRequired)" else "Insufficient Longitudinal Data ($evidencePoints/$minimumRequired)",
                observedPatterns = listOf(
                    if (isId) "CUYA tidak mengarang pola kepribadian dari aktivitas minimal. Selesaikan beberapa topik, simulasi, refleksi, atau kalibrasi terlebih dahulu." else "CUYA refuses to fabricate personality narratives from sparse data. Complete a few topics, simulations, reflections, or calibrations first.",
                ),
                blindSpots = emptyList(),
                recommendedNextFocus = if (isId) "Lanjutkan 1 topik fokus dan 1 eksperimen praktis berdurasi 5 menit." else "Complete 1 focus topic and 1 five-minute practical experiment.",
            )
        }

        val retainedTotal = retention.retainedOnlyCount + retention.masteredCount
        val patterns = mutableListOf<String>()
        patterns += if (isId) {
            "Retensi terukur: $retainedTotal/${retention.totalTopics.coerceAtLeast(1)} topik bertahan kuat (${retention.passedReviewAttempts} ulasan lulus)."
        } else {
            "Measured retention: $retainedTotal/${retention.totalTopics.coerceAtLeast(1)} topics solidly retained (${retention.passedReviewAttempts} passed reviews)."
        }
        val competenceSkills = skillResults.count {
            it.second.tier == SkillProgressionTier.DEMONSTRATED_COMPETENCE || it.second.tier == SkillProgressionTier.MASTERY
        }
        patterns += if (isId) {
            "$competenceSkills/${skillResults.size} kompetensi mencapai tahap Kompetensi Terbukti/Penguasaan; $evaluatedExperiments eksperimen tuntas dievaluasi."
        } else {
            "$competenceSkills/${skillResults.size} skills at Demonstrated Competence/Mastery; $evaluatedExperiments practical experiments evaluated."
        }
        if (calibrationSummary.brierScore != null) {
            patterns += if (isId) {
                "Kalibrasi keputusan: Skor Brier ${calibrationSummary.brierScore} dari ${calibrationSummary.resolvedCount} prediksi selesai."
            } else {
                "Decision calibration: Brier score ${calibrationSummary.brierScore} across ${calibrationSummary.resolvedCount} resolved predictions."
            }
        }

        val blindSpots = mutableListOf<String>()
        if (reflectionsCount < 2) {
            blindSpots += if (isId) "Refleksi tertulis masih minim—pelajaran berisiko berhenti di pemahaman pasif." else "Written reflections remain sparse—insights risk staying passive."
        }
        if (evaluatedExperiments == 0) {
            blindSpots += if (isId) "Belum ada eksperimen nyata yang dievaluasi; konversi wawasan menjadi tindakan terukur." else "No evaluated real-world experiments yet; convert reading into a measurable trial."
        }
        if (calibrationSummary.resolvedCount < 3) {
            blindSpots += if (isId) "Resolusi prediksi di Decision Calibration Journal masih < 3 entri." else "Fewer than 3 resolved predictions in Decision Calibration Journal."
        }

        return LongitudinalIntelligenceReport(
            hasSufficientData = true,
            evidencePointsCount = evidencePoints,
            requiredMinimumPoints = minimumRequired,
            headline = if (isId) "Sintesis Longitudinal Berdasarkan $evidencePoints Titik Bukti Nyata" else "Longitudinal Synthesis Across $evidencePoints Real Evidence Points",
            observedPatterns = patterns,
            blindSpots = blindSpots,
            recommendedNextFocus = if (blindSpots.isNotEmpty()) blindSpots.first() else if (isId) "Pertahankan siklus mingguan simulasi → proyek → kalibrasi." else "Maintain weekly simulate → project → calibrate cadence.",
        )
    }

    /** #35 CUYA Real-World Opportunity Radar */
    fun computeOpportunityRadar(
        prefs: UserPreferences,
        skillResults: List<Pair<SkillDefinition, SkillAssessmentResult>>,
        activity: StoredActivityData,
    ): List<OpportunityRadarMatch> {
        val isId = prefs.language == AppLanguage.ID
        val focusSet = prefs.focusCategoryIds.toSet()
        val tracks = listOf(
            Triple("opp_cashflow_audit", "money_entrepreneurship", if (isId) "Audit Arus Kas & Proyek Mikro 14 Hari" else "14-Day Personal Cashflow & Micro-Validation Sprint"),
            Triple("opp_fact_check_club", "digital_intelligence", if (isId) "Audit Verifikasi Berita & Literasi AI Komunitas" else "Local Media & AI Claims Verification Practice"),
            Triple("opp_scientific_trial", "science_technology", if (isId) "Uji Eksperimen Kebiasaan N=1 dengan Kontrol Jelas" else "Controlled N=1 Habit Experiment With Falsification"),
            Triple("opp_civic_resilience", "world_civics_environment", if (isId) "Peta Kontinjensi Keluarga & Aksi Lingkungan RW" else "Household Contingency Plan & Neighborhood Audit"),
            Triple("opp_career_artifact", "thinking_decision_making", if (isId) "Portofolio Studi Kasus Keputusan Nyata" else "Real-World Decision Case Study Artifact"),
            Triple("opp_bilingual_brief", "life_personal_development", if (isId) "Lingkar Diskusi Dwibahasa & Resolusi Konflik" else "Bilingual Circle & Constructive Feedback Lab"),
        )
        return tracks.map { (id, domainId, title) ->
            val inFocus = domainId in focusSet
            val matchingSkill = skillResults.firstOrNull { it.first.domainId == domainId }
            val hasPractice = matchingSkill?.second?.verifiedPracticeCount ?: 0 > 0
            val score = 55 + (if (inFocus) 25 else 0) + (if (hasPractice) 15 else 0) + (if (activity.storedProjects.values.any { it.domainId == domainId }) 5 else 0)
            OpportunityRadarMatch(
                id = id,
                title = title,
                domainId = domainId,
                categoryBadge = if (inFocus) (if (isId) "Fokus Aktif" else "Active Focus") else (if (isId) "Jembatan Lintas Domain" else "Cross-Domain Bridge"),
                rationale = if (isId) {
                    "Cocok dengan status kompetensi ${(matchingSkill?.second?.tier ?: SkillProgressionTier.EXPOSURE).localizedLabel(AppLanguage.ID)} dan fokus prioritas Anda."
                } else {
                    "Aligned with your ${(matchingSkill?.second?.tier ?: SkillProgressionTier.EXPOSURE).localizedLabel(AppLanguage.EN)} evidence tier and active priorities."
                },
                nextConcreteStep = if (isId) "Kirim ke Project Execution Studio untuk langkah terstruktur." else "Send to Project Execution Studio to break into tracked tasks.",
                matchScorePercent = score.coerceIn(50, 99),
            )
        }.sortedByDescending { it.matchScorePercent }
    }

    /** #36 CUYA Knowledge-to-Action Bridge */
    fun buildProposalsFromActivity(
        language: AppLanguage,
        activity: StoredActivityData,
    ): List<KnowledgeToActionProposal> {
        val isId = language == AppLanguage.ID
        val list = mutableListOf<KnowledgeToActionProposal>()

        // 1) Recent completed Domain Decision Scenarios from core curriculum
        activity.decisionSimulations.values
            .filter { !it.selectedOptionId.isNullOrBlank() }
            .sortedByDescending { it.updatedAtEpochMs }
            .take(2)
            .forEach { dec ->
                val spec = CURATED_PRACTICAL_SCENARIO_SPECS.find { it.id == dec.scenarioId }
                val scenarioTitle = spec?.let {
                    if (isId) it.titleId else it.titleEn
                } ?: dec.scenarioId
                val domainId = spec?.domainId ?: dec.domainId.ifBlank { "thinking_decision_making" }
                list += KnowledgeToActionProposal(
                    proposalId = "prop_dec_${dec.scenarioId}",
                    sourceLabel = if (isId) "Lab Keputusan: $scenarioTitle" else "Decision Lab: $scenarioTitle",
                    targetGoalTitle = if (isId) "Eksekusi Pilihan Terbaik: $scenarioTitle" else "Execute Chosen Option: $scenarioTitle",
                    domainId = domainId,
                    suggestedSteps = if (isId) {
                        listOf(
                            "Dokumentasikan asumsi utama di balik opsi ${dec.selectedOptionId}",
                            "Jalankan langkah percobaan berisiko rendah selama 72 jam",
                            "Catat prediksi hasil di Decision Calibration Journal (#38)",
                        )
                    } else {
                        listOf(
                            "Document the core assumption behind option ${dec.selectedOptionId}",
                            "Run a low-risk 72-hour trial of the chosen path",
                            "Log outcome expectation in Decision Calibration Journal (#38)",
                        )
                    },
                )
            }

        // 2) Pending Calibration predictions ready for real-world testing
        activity.calibrationEntries
            .filter { it.outcomeStatus == com.example.model.CalibrationOutcomeStatus.PENDING }
            .sortedByDescending { it.createdAtEpochMs }
            .take(2)
            .forEach { cal ->
                list += KnowledgeToActionProposal(
                    proposalId = "prop_cal_${cal.id}",
                    sourceLabel = if (isId) "Kalibrasi Terbuka (${cal.confidencePercent}%): ${cal.title}" else "Pending Calibration (${cal.confidencePercent}%): ${cal.title}",
                    targetGoalTitle = if (isId) "Uji & Verifikasi Prediksi: ${cal.title}" else "Test & Verify Prediction: ${cal.title}",
                    domainId = cal.domainId,
                    suggestedSteps = if (isId) {
                        listOf(
                            "Kumpulkan bukti objektif untuk menguji: ${cal.predictionStatement.take(80)}",
                            "Tetapkan tanggal evaluasi lalu perbarui status di Calibration Journal (#38)",
                        )
                    } else {
                        listOf(
                            "Gather objective evidence to test: ${cal.predictionStatement.take(80)}",
                            "Set an evaluation date and resolve status in Calibration Journal (#38)",
                        )
                    },
                )
            }

        // 3) Completed Generalized Simulations (#09)
        activity.storedSimulations.values.filter { it.isCompleted }.take(2).forEach { sim ->
            list += KnowledgeToActionProposal(
                proposalId = "prop_sim_${sim.simulationId}",
                sourceLabel = if (isId) "Hasil Simulasi: ${sim.simulationId}" else "Simulation Outcome: ${sim.simulationId}",
                targetGoalTitle = if (isId) "Tindak lanjut eksperimen dari ${sim.simulationId}" else "Action follow-through from ${sim.simulationId}",
                domainId = mapSimDomainToCategory(sim.domainTypeKey),
                suggestedSteps = if (isId) {
                    listOf(
                        "Uji pilihan simulasi dalam skala kecil selama 7 hari",
                        "Catat asumsi ke Decision Calibration Journal (#38)",
                    )
                } else {
                    listOf(
                        "Test your simulated choice at small scale for 7 days",
                        "Log key assumption in Decision Calibration Journal (#38)",
                    )
                },
            )
        }

        // 4) Recent Vault Notes (#15) ready to become concrete projects
        activity.vaultNotes
            .sortedByDescending { it.updatedAtEpochMs }
            .take(2)
            .forEach { note ->
                list += KnowledgeToActionProposal(
                    proposalId = "prop_vault_${note.id}",
                    sourceLabel = if (isId) "Catatan Vault: ${note.title}" else "Vault Note: ${note.title}",
                    targetGoalTitle = if (isId) "Terapkan Gagasan: ${note.title}" else "Apply Insight: ${note.title}",
                    domainId = note.domainId,
                    suggestedSteps = if (isId) {
                        listOf(
                            "Pilih satu tindakan konkret 15 menit dari catatan '${note.title}'",
                            "Selesaikan aksi pertama dan catat hasilnya di Project Studio",
                        )
                    } else {
                        listOf(
                            "Pick one 15-minute concrete action from '${note.title}'",
                            "Complete the first step and record results in Project Studio",
                        )
                    },
                )
            }

        // 5) Curated Case Studies fallback / evergreen baseline
        ExpansionContentLibrary.caseStudies.take(3).forEach { cs ->
            list += KnowledgeToActionProposal(
                proposalId = "prop_${cs.id}",
                sourceLabel = if (isId) "Studi Kasus: ${cs.titleId}" else "Case Study: ${cs.titleEn}",
                targetGoalTitle = if (isId) "Terapkan: ${cs.actionableLessonId}" else "Apply: ${cs.actionableLessonEn}",
                domainId = cs.domainId,
                suggestedSteps = if (isId) {
                    listOf(
                        "Catat baseline kondisi saat ini selama 3 hari",
                        cs.actionableLessonId,
                        "Evaluasi hasil & catat pembelajaran di Vault",
                    )
                } else {
                    listOf(
                        "Record 3-day current baseline",
                        cs.actionableLessonEn,
                        "Review results and archive reflection in Vault",
                    )
                },
            )
        }
        return list.distinctBy { it.proposalId }
    }

    /** #37 Intelligence Benchmark Snapshot Builder */
    fun captureBenchmarkSnapshot(
        activity: StoredActivityData,
        retention: RetentionAnalyticsSummary,
        skillResults: List<Pair<SkillDefinition, SkillAssessmentResult>>,
        calibrationSummary: DecisionCalibrationSummary,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): IntelligenceBenchmarkSnapshot {
        val competenceCount = skillResults.count {
            it.second.tier == SkillProgressionTier.DEMONSTRATED_COMPETENCE || it.second.tier == SkillProgressionTier.MASTERY
        }
        val allProjectTasks = activity.storedProjects.values.flatMap { it.tasks }
        val doneTasks = allProjectTasks.count { it.statusKey == ProjectTaskStatus.DONE.name }
        val totalActionItems = allProjectTasks.size + activity.actionExperiments.size
        val completedActionItems = doneTasks + activity.actionExperiments.values.count {
            it.status == ExperimentLifecycleStatus.COMPLETED || it.status == ExperimentLifecycleStatus.EVALUATED
        }
        val followThrough = if (totalActionItems == 0) 0 else ((completedActionItems * 100f) / totalActionItems).roundToInt().coerceIn(0, 100)

        return IntelligenceBenchmarkSnapshot(
            id = "bench_$nowEpochMs",
            recordedAtEpochMs = nowEpochMs,
            completedTopicsCount = retention.completedCount,
            retainedOrMasteredCount = retention.retainedOnlyCount + retention.masteredCount,
            competenceSkillCount = competenceCount,
            evaluatedExperimentsCount = activity.actionExperiments.values.count { it.status == ExperimentLifecycleStatus.EVALUATED },
            calibrationBrierScore = calibrationSummary.brierScore,
            resolvedCalibrationsCount = calibrationSummary.resolvedCount,
            actionFollowThroughPercent = followThrough,
        )
    }

    /** #12 Adaptive Experience Engine */
    fun evaluateAdaptiveExperience(
        prefs: UserPreferences,
        retention: RetentionAnalyticsSummary,
        overdueProjectsCount: Int,
    ): AdaptiveExperiencePlan {
        val isId = prefs.language == AppLanguage.ID
        val loadHigh = retention.dueReviewsCount >= 4 || overdueProjectsCount >= 2 || retention.weakTopicsCount >= 3
        val recommendedMins = if (loadHigh) 5 else prefs.dailyGoalMinutes
        val loadLabel = when {
            loadHigh -> if (isId) "Beban Kognitif Tinggi — Kurangi Target Sesi" else "High Cognitive Load — Shorten Session"
            retention.dueReviewsCount > 0 -> if (isId) "Beban Seimbang — Prioritaskan Retensi" else "Balanced Load — Refresh Due Topics"
            else -> if (isId) "Kapasitas Stabil — Siap Eksplorasi Baru" else "Steady Capacity — Ready for New Exploration"
        }
        val reason = when {
            retention.dueReviewsCount > 0 -> if (isId) {
                "${retention.dueReviewsCount} topik menunggu ulasan ringan agar tidak mudah lupa."
            } else {
                "${retention.dueReviewsCount} topic(s) due for lightweight spaced recall."
            }
            overdueProjectsCount > 0 -> if (isId) {
                "$overdueProjectsCount proyek punya tugas melewati jadwal; sederhanakan atau pecah jadi 1 langkah."
            } else {
                "$overdueProjectsCount project(s) have overdue tasks; simplify or run one next micro-step."
            }
            else -> if (isId) {
                "Ritme belajar tenang tanpa tekanan berlebih."
            } else {
                "Calm pacing aligned with your ${prefs.dailyGoalMinutes}-min goal."
            }
        }
        val nextStep = if (loadHigh) {
            if (isId) "Aktifkan Mode Tenang atau selesaikan 1 ulasan singkat 3 menit." else "Enable Calm Mode or finish one 3-minute recall session."
        } else {
            if (isId) "Jalankan 1 simulasi atau konversi 1 wawasan ke Project Studio." else "Run one domain simulation or turn an insight into a Project task."
        }
        return AdaptiveExperiencePlan(
            recommendedMinutes = recommendedMins,
            cognitiveLoadLabel = loadLabel,
            suggestCalmMode = loadHigh && !prefs.accessibleCalmMode,
            primaryFocusReason = reason,
            nextStepLabel = nextStep,
        )
    }

    /** #11 Daily Growth Pulse Synthesizer */
    fun computeDailyGrowthPulse(
        prefs: UserPreferences,
        activity: StoredActivityData,
        retention: RetentionAnalyticsSummary,
        calibrationSummary: DecisionCalibrationSummary,
    ): DailyGrowthPulse {
        val isId = prefs.language == AppLanguage.ID
        val activeDays = prefs.growthActionLogs.map { it.timestampEpochMs / 86_400_000L }.distinct().size
        val activeExperiments = activity.actionExperiments.values.count {
            it.status == ExperimentLifecycleStatus.STARTED || it.status == ExperimentLifecycleStatus.PLANNED
        }
        val openTasks = activity.storedProjects.values
            .flatMap { it.tasks }
            .count { it.statusKey != ProjectTaskStatus.DONE.name }
        val pendingCal = calibrationSummary.pendingCount
        val vaultCount = activity.vaultNotes.size

        val baseScore = 30 +
            (retention.completedCount.coerceAtMost(8) * 3) +
            (activeExperiments.coerceAtMost(3) * 5) +
            (openTasks.coerceAtMost(4) * 3) +
            (vaultCount.coerceAtMost(5) * 2) +
            (calibrationSummary.resolvedCount.coerceAtMost(3) * 4) -
            (retention.dueReviewsCount.coerceAtMost(4) * 3)
        val readiness = baseScore.coerceIn(15, 98)

        val (headline, nextAction, targetLab) = when {
            retention.dueReviewsCount >= 3 -> Triple(
                if (isId) "Prioritaskan Konsolidasi Memori" else "Prioritize Memory Consolidation",
                if (isId) "${retention.dueReviewsCount} topik menunggu ulasan ringan agar pemahaman bertahan lama." else "${retention.dueReviewsCount} topic(s) due for lightweight recall before starting heavy new material.",
                ExpansionLabId.PERSONAL_MENTOR,
            )
            pendingCal > 0 -> Triple(
                if (isId) "Uji Kalibrasi Prediksi Anda" else "Verify Open Decision Predictions",
                if (isId) "Ada $pendingCal prediksi menunggu verifikasi di Calibration Journal." else "$pendingCal prediction(s) waiting for real-world resolution in Calibration Journal.",
                ExpansionLabId.DECISION_CALIBRATION_JOURNAL,
            )
            openTasks > 0 -> Triple(
                if (isId) "Lanjutkan Eksekusi Proyek Aktif" else "Advance Active Project Execution",
                if (isId) "$openTasks langkah proyek siap dijalankan agar wawasan menjadi dampak nyata." else "$openTasks project task(s) ready to turn knowledge into tangible progress.",
                ExpansionLabId.PROJECT_EXECUTION_STUDIO,
            )
            vaultCount == 0 -> Triple(
                if (isId) "Bangun Aset Pengetahuan Pertama" else "Capture Your First Knowledge Asset",
                if (isId) "Simpan satu catatan atau kerangka keputusan penting ke Personal Knowledge Vault." else "Archive one high-value insight or framework into your Personal Knowledge Vault.",
                ExpansionLabId.PERSONAL_KNOWLEDGE_VAULT,
            )
            else -> Triple(
                if (isId) "Ritme Pertumbuhan Seimbang" else "Balanced Growth Rhythm",
                if (isId) "Ubah wawasan hari ini menjadi eksperimen terukur lewat Knowledge-to-Action Bridge." else "Convert today's top insight into a tracked experiment via Knowledge-to-Action Bridge.",
                ExpansionLabId.KNOWLEDGE_TO_ACTION_AUTOMATION,
            )
        }

        return DailyGrowthPulse(
            readinessScorePercent = readiness,
            streakOrActiveDays = activeDays,
            activeExperimentsCount = activeExperiments,
            activeProjectTasksCount = openTasks,
            pendingCalibrationsCount = pendingCal,
            vaultNotesCount = vaultCount,
            headline = headline,
            suggestedMicroAction = nextAction,
            targetLabId = targetLab,
        )
    }

    fun buildStoredEvent(
        category: DomainEventCategory,
        eventType: String,
        sourceModule: String,
        summary: String,
        relatedIds: List<String> = emptyList(),
        nowEpochMs: Long = System.currentTimeMillis(),
    ): StoredDomainEventRecord = StoredDomainEventRecord(
        eventId = "ev_${nowEpochMs}_${(100..999).random()}",
        categoryKey = category.name,
        eventType = eventType,
        sourceModule = sourceModule,
        summary = summary.trim().take(160),
        relatedEntityIds = relatedIds.distinct().take(6),
        timestampEpochMs = nowEpochMs,
    )
}
