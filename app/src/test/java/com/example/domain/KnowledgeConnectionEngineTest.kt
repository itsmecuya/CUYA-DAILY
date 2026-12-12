package com.example.domain

import com.example.i18n.experienceStringsForLanguage
import com.example.i18n.relationshipTypeLabel
import com.example.i18n.topicNodeStatusLabel
import com.example.model.AppLanguage
import com.example.model.CategoryMeta
import com.example.model.CategorySummary
import com.example.model.GrowthActionRecord
import com.example.model.GrowthPillar
import com.example.model.LessonRecord
import com.example.model.LessonStage
import com.example.model.LessonSummary
import com.example.model.ReviewConfidence
import com.example.model.ReviewOutcome
import com.example.model.StoredActivityData
import com.example.model.TopicReviewState
import com.example.model.UserProgressRecord
import java.io.File
import java.util.Calendar
import java.util.TimeZone
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KnowledgeConnectionEngineTest {

    private val testTz = TimeZone.getTimeZone("Asia/Jakarta")
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun calMs(year: Int, monthZeroBased: Int, day: Int, hour: Int = 9): Long =
        Calendar.getInstance(testTz).apply {
            set(year, monthZeroBased, day, hour, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    private fun locateAsset(fileName: String): File {
        val candidates = listOf(
            File("src/main/assets/lessons/$fileName"),
            File("app/src/main/assets/lessons/$fileName"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate asset file $fileName from ${File(".").absolutePath}")
    }

    private fun loadRealCatalog(language: AppLanguage): Pair<List<CategorySummary>, List<LessonSummary>> {
        val langKey = language.code
        val categoriesMeta = json.decodeFromString<List<CategoryMeta>>(locateAsset("categories.json").readText())
        val lessonsMeta = json.decodeFromString<List<LessonRecord>>(locateAsset("lessons.json").readText())
        val categoryTitles = categoriesMeta.associate { it.id to (it.localizations[langKey]?.title ?: it.id) }

        val summaries = lessonsMeta.map { record ->
            val loc = record.localizations[langKey] ?: error("Missing $langKey localization for ${record.id}")
            LessonSummary(
                id = record.id,
                categoryId = record.categoryId,
                categoryTitle = categoryTitles[record.categoryId].orEmpty(),
                title = loc.title,
                summaryIntro = loc.summaryIntro,
                estimatedMinutes = record.estimatedMinutes,
                isCompleted = false,
                isBookmarked = false,
                bestQuizScore = null,
                totalQuizQuestions = record.quizQuestions[langKey]?.size ?: 0,
                isDecisionLabCompleted = false,
            )
        }
        val categorySummaries = categoriesMeta.sortedBy { it.sortOrder }.map { meta ->
            val loc = meta.localizations[langKey]!!
            CategorySummary(
                id = meta.id,
                sortOrder = meta.sortOrder,
                iconKey = meta.iconKey,
                accentHex = meta.accentHex,
                title = loc.title,
                subtitle = loc.subtitle,
                totalLessons = summaries.count { it.categoryId == meta.id },
                completedLessons = 0,
            )
        }
        return categorySummaries to summaries
    }

    private fun sampleLesson(
        id: String,
        categoryId: String,
        isCompleted: Boolean = false,
        bestQuizScore: Int? = null,
        totalQuizQuestions: Int = 3,
        isDecisionLabCompleted: Boolean = false,
    ) = LessonSummary(
        id = id,
        categoryId = categoryId,
        categoryTitle = categoryId,
        title = "Topic $id",
        summaryIntro = "Intro $id",
        estimatedMinutes = 4,
        isCompleted = isCompleted,
        isBookmarked = false,
        bestQuizScore = bestQuizScore,
        totalQuizQuestions = totalQuizQuestions,
        isDecisionLabCompleted = isDecisionLabCompleted,
    )

    @Test
    fun validateTopicConnections_rejectsInvalidSelfLoopMissingDuplicateBlankAndCycles() {
        val lessons = listOf(
            sampleLesson("di_01", "digital_intelligence"),
            sampleLesson("td_01", "thinking_decision_making"),
            sampleLesson("me_01", "money_entrepreneurship"),
            sampleLesson("st_02", "science_technology"),
        )
        val specs = listOf(
            TopicConnectionSpec("", "td_01", RelationshipType.APPLIES_TO, ConnectionRelevance.HIGH, "id", "en", "evId", "evEn"),
            TopicConnectionSpec("di_01", "di_01", RelationshipType.APPLIES_TO, ConnectionRelevance.HIGH, "id", "en", "evId", "evEn"),
            TopicConnectionSpec("di_01", "missing_id", RelationshipType.APPLIES_TO, ConnectionRelevance.HIGH, "id", "en", "evId", "evEn"),
            TopicConnectionSpec("di_01", "st_02", RelationshipType.COMPLEMENTS, ConnectionRelevance.HIGH, "", "en", "evId", "evEn"),
            TopicConnectionSpec("di_01", "st_02", RelationshipType.APPLIES_TO, ConnectionRelevance.FOUNDATIONAL, "Penjelasan valid", "Valid explanation", "evId", "evEn"),
            TopicConnectionSpec("di_01", "st_02", RelationshipType.APPLIES_TO, ConnectionRelevance.FOUNDATIONAL, "Duplikat", "Duplicate", "evId", "evEn"),
            TopicConnectionSpec("di_01", "td_01", RelationshipType.PREREQUISITE, ConnectionRelevance.FOUNDATIONAL, "Prasyarat 1", "Prereq 1", "evId", "evEn"),
            TopicConnectionSpec("td_01", "me_01", RelationshipType.BUILDS_ON, ConnectionRelevance.HIGH, "Lanjutan 2", "Builds 2", "evId", "evEn"),
            // Directed cycle back to di_01 -> must be rejected
            TopicConnectionSpec("me_01", "di_01", RelationshipType.PREREQUISITE, ConnectionRelevance.HIGH, "Siklus", "Cycle", "evId", "evEn"),
            // Non-ordering reverse link is valid conceptually and should not trigger prerequisite cycle rejection
            TopicConnectionSpec("st_02", "di_01", RelationshipType.CONTRASTS_WITH, ConnectionRelevance.MEDIUM, "Kontras valid", "Valid contrast", "evId", "evEn"),
        )

        val result = validateTopicConnections(specs, lessons, AppLanguage.EN)

        assertEquals(4, result.validConnections.size)
        assertEquals(6, result.rejectedIssues.size)
        assertTrue(result.rejectedIssues.any { it.reason.contains("Blank", ignoreCase = true) })
        assertTrue(result.rejectedIssues.any { it.reason.contains("Self-referential", ignoreCase = true) })
        assertTrue(result.rejectedIssues.any { it.reason.contains("Missing catalog", ignoreCase = true) })
        assertTrue(result.rejectedIssues.any { it.reason.contains("Bilingual explanation", ignoreCase = true) })
        assertTrue(result.rejectedIssues.any { it.reason.contains("Duplicate", ignoreCase = true) })
        assertTrue(result.rejectedIssues.any { it.reason.contains("Circular dependency", ignoreCase = true) })
    }

    @Test
    fun curatedSpecs_validateCleanlyAgainstAll18CatalogTopicsAndCoverAll6Domains() {
        val (categoriesEn, lessonsEn) = loadRealCatalog(AppLanguage.EN)
        val (categoriesId, lessonsId) = loadRealCatalog(AppLanguage.ID)

        val resultEn = validateTopicConnections(CURATED_TOPIC_CONNECTION_SPECS, lessonsEn, AppLanguage.EN)
        val resultId = validateTopicConnections(CURATED_TOPIC_CONNECTION_SPECS, lessonsId, AppLanguage.ID)

        assertTrue("Expected zero rejected specs in EN, got: ${resultEn.rejectedIssues}", resultEn.rejectedIssues.isEmpty())
        assertTrue("Expected zero rejected specs in ID, got: ${resultId.rejectedIssues}", resultId.rejectedIssues.isEmpty())
        assertEquals(CURATED_TOPIC_CONNECTION_SPECS.size, resultEn.validConnections.size)
        assertEquals(CURATED_TOPIC_CONNECTION_SPECS.size, resultId.validConnections.size)

        // Every RelationshipType represented
        assertEquals(
            RelationshipType.entries.toSet(),
            resultEn.validConnections.map { it.relationshipType }.toSet(),
        )

        val graph = buildPersonalKnowledgeGraph(
            categories = categoriesEn,
            lessons = lessonsEn,
            activity = StoredActivityData(),
            growthLogs = emptyList(),
            focusCategoryIds = emptyList(),
            language = AppLanguage.EN,
        )

        assertEquals(21, graph.totalTopicsCount)
        assertTrue(graph.crossDomainConnectionCount >= 24)
        assertEquals(35, CURATED_TOPIC_CONNECTION_SPECS.size)
        assertEquals(6, graph.domainClusters.size)
        assertTrue("All 6 domains must participate in cross-domain links", graph.domainClusters.all { it.crossDomainLinksCount > 0 })
        assertTrue("All 21 topics must have >=1 curated connection", graph.nodes.all { it.totalConnectionCount >= 1 })
    }

    @Test
    fun personalKnowledgeGraph_separatesStructureFromPersonalMasteryAndHonorsZeroActivity() {
        val now = calMs(2026, Calendar.DECEMBER, 12, 10)
        val (categories, lessons) = loadRealCatalog(AppLanguage.ID)

        // 1. Fresh user (0 activity) + one view-only empty UserProgressRecord -> still NOT_STARTED
        val viewOnlyActivity = StoredActivityData(
            progress = mapOf("di_01" to UserProgressRecord()),
        )
        val emptyGraph = buildPersonalKnowledgeGraph(
            categories = categories,
            lessons = lessons,
            activity = viewOnlyActivity,
            growthLogs = emptyList(),
            focusCategoryIds = emptyList(),
            language = AppLanguage.ID,
            nowEpochMs = now,
            timeZone = testTz,
        )

        assertEquals(21, emptyGraph.totalTopicsCount)
        assertEquals(CURATED_TOPIC_CONNECTION_SPECS.size, emptyGraph.totalConnectionsCount)
        assertFalse(emptyGraph.hasAnyPersonalActivity)
        assertEquals(0, emptyGraph.activeDomainCount)
        assertEquals(0, emptyGraph.exploredCrossDomainBridgesCount)
        assertTrue(emptyGraph.nodes.all { it.status == TopicNodeStatus.NOT_STARTED })

        // 2. Distinct real mastery tiers verified on real topics
        val adjustedLessons = lessons.map { l ->
            when (l.id) {
                "di_01" -> l.copy(bestQuizScore = l.totalQuizQuestions, isCompleted = false) // STARTED (clean passing quiz, Decision Lab left)
                "di_02" -> l.copy(isCompleted = true, bestQuizScore = l.totalQuizQuestions, isDecisionLabCompleted = true) // COMPLETED (once, 0 reviews)
                "td_01" -> l.copy(isCompleted = true, bestQuizScore = l.totalQuizQuestions, isDecisionLabCompleted = true) // RETAINED (1 passing review)
                "me_01" -> l.copy(isCompleted = true, bestQuizScore = l.totalQuizQuestions, isDecisionLabCompleted = true) // MASTERED (2 consecutive strong reviews, >=4d interval, reflection)
                "st_01" -> l.copy(isCompleted = true, bestQuizScore = 2, isDecisionLabCompleted = true) // NEEDS_REINFORCEMENT (weak review)
                "wc_01" -> l.copy(isCompleted = true, bestQuizScore = l.totalQuizQuestions, isDecisionLabCompleted = false) // COMPLETED (legacy record without reviewStates)
                else -> l
            }
        }
        val activity = StoredActivityData(
            progress = mapOf(
                "di_01" to UserProgressRecord(bestQuizScore = lessons.first { it.id == "di_01" }.totalQuizQuestions, updatedAtEpochMs = now),
                "di_02" to UserProgressRecord(isCompleted = true, bestQuizScore = lessons.first { it.id == "di_02" }.totalQuizQuestions, selectedDecisionOptionId = "opt_1", updatedAtEpochMs = now),
                "td_01" to UserProgressRecord(isCompleted = true, bestQuizScore = lessons.first { it.id == "td_01" }.totalQuizQuestions, selectedDecisionOptionId = "opt_1", updatedAtEpochMs = now),
                "me_01" to UserProgressRecord(isCompleted = true, bestQuizScore = lessons.first { it.id == "me_01" }.totalQuizQuestions, selectedDecisionOptionId = "opt_1", reflectionNote = "Applied emergency fund", updatedAtEpochMs = now),
                "st_01" to UserProgressRecord(isCompleted = true, bestQuizScore = 2, updatedAtEpochMs = now),
                "wc_01" to UserProgressRecord(isCompleted = true, bestQuizScore = lessons.first { it.id == "wc_01" }.totalQuizQuestions, updatedAtEpochMs = 0L),
            ),
            reviewStates = mapOf(
                "td_01" to TopicReviewState(
                    lessonId = "td_01",
                    intervalDays = 4,
                    nextReviewDueAtEpochMs = addLocalCalendarDays(now, 3, testTz),
                    reviewCount = 1,
                    consecutiveSuccessCount = 1,
                    totalSuccessCount = 1,
                    lastScorePercent = 85,
                    lastOutcome = ReviewOutcome.RECALLED_STRONG,
                ),
                "me_01" to TopicReviewState(
                    lessonId = "me_01",
                    intervalDays = 7,
                    nextReviewDueAtEpochMs = addLocalCalendarDays(now, 6, testTz),
                    reviewCount = 2,
                    consecutiveSuccessCount = 2,
                    totalSuccessCount = 2,
                    lastScorePercent = 100,
                    lastOutcome = ReviewOutcome.RECALLED_STRONG,
                ),
                "st_01" to TopicReviewState(
                    lessonId = "st_01",
                    intervalDays = 1,
                    nextReviewDueAtEpochMs = addLocalCalendarDays(now, -1, testTz),
                    reviewCount = 1,
                    consecutiveSuccessCount = 0,
                    totalSuccessCount = 0,
                    weakReviewCount = 1,
                    lastScorePercent = 50,
                    lastOutcome = ReviewOutcome.NEEDS_REINFORCEMENT,
                ),
            ),
        )

        val graph = buildPersonalKnowledgeGraph(
            categories = categories,
            lessons = adjustedLessons,
            activity = activity,
            growthLogs = emptyList(),
            focusCategoryIds = emptyList(),
            language = AppLanguage.ID,
            nowEpochMs = now,
            timeZone = testTz,
        )

        assertEquals(TopicNodeStatus.STARTED, graph.nodesById["di_01"]!!.status)
        assertEquals(TopicNodeStatus.COMPLETED, graph.nodesById["di_02"]!!.status)
        assertEquals(TopicNodeStatus.COMPLETED, graph.nodesById["wc_01"]!!.status)
        assertEquals(TopicNodeStatus.RETAINED, graph.nodesById["td_01"]!!.status)
        assertEquals(TopicNodeStatus.MASTERED, graph.nodesById["me_01"]!!.status)
        assertEquals(TopicNodeStatus.NEEDS_REINFORCEMENT, graph.nodesById["st_01"]!!.status)
        assertEquals(TopicNodeStatus.NOT_STARTED, graph.nodesById["lp_01"]!!.status)
        assertEquals(5, graph.activeDomainCount)
        assertEquals(1, graph.masteredCount)
        assertEquals(2, graph.retainedCount) // td_01 + me_01
    }

    @Test
    fun crossDomainRecommendations_enforceStrictPriorityOrderDeduplicationAndExcludeSet() {
        val now = calMs(2026, Calendar.DECEMBER, 15, 10)
        val categories = listOf(
            CategorySummary("c1", 1, "cpu", "#0284C7", "Domain 1", "Sub 1", 2, 0),
            CategorySummary("c2", 2, "brain", "#7C3AED", "Domain 2", "Sub 2", 2, 0),
            CategorySummary("c3", 3, "wallet", "#0D9488", "Domain 3", "Sub 3", 2, 0),
        )
        val lessons = listOf(
            sampleLesson("t_due", "c1", isCompleted = true, bestQuizScore = 3, isDecisionLabCompleted = true),
            sampleLesson("t_started", "c2", isCompleted = false, bestQuizScore = 3, isDecisionLabCompleted = false),
            sampleLesson("t_prereq", "c1", isCompleted = false),
            sampleLesson("t_done_source", "c1", isCompleted = true, bestQuizScore = 3, isDecisionLabCompleted = true),
            sampleLesson("t_connected_next", "c2", isCompleted = false),
            sampleLesson("t_focus_explore", "c3", isCompleted = false),
        )
        val specs = listOf(
            // t_prereq is prerequisite for t_started (which has activity)
            TopicConnectionSpec("t_prereq", "t_started", RelationshipType.PREREQUISITE, ConnectionRelevance.FOUNDATIONAL, "Prasyarat", "Prerequisite", "evId", "evEn"),
            // t_done_source applies to t_connected_next across domains
            TopicConnectionSpec("t_done_source", "t_connected_next", RelationshipType.APPLIES_TO, ConnectionRelevance.HIGH, "Terapan", "Applies", "evId", "evEn"),
            // t_focus_explore connects to unstarted t_connected_next -> Priority 5 CROSS_DOMAIN_BRIDGE
            TopicConnectionSpec("t_focus_explore", "t_connected_next", RelationshipType.COMPLEMENTS, ConnectionRelevance.MEDIUM, "Pelengkap", "Complements", "evId", "evEn"),
        )
        val activity = StoredActivityData(
            progress = mapOf(
                "t_due" to UserProgressRecord(isCompleted = true, bestQuizScore = 3, updatedAtEpochMs = addLocalCalendarDays(now, -5, testTz)),
                "t_started" to UserProgressRecord(isCompleted = false, bestQuizScore = 3, updatedAtEpochMs = now),
                "t_done_source" to UserProgressRecord(isCompleted = true, bestQuizScore = 3, selectedDecisionOptionId = "a", updatedAtEpochMs = now),
            ),
            reviewStates = mapOf(
                "t_due" to TopicReviewState(
                    lessonId = "t_due",
                    intervalDays = 2,
                    nextReviewDueAtEpochMs = addLocalCalendarDays(now, -1, testTz),
                    reviewCount = 1,
                    consecutiveSuccessCount = 1,
                    totalSuccessCount = 1,
                    lastScorePercent = 85,
                    lastOutcome = ReviewOutcome.RECALLED_STRONG,
                ),
                "t_done_source" to TopicReviewState(
                    lessonId = "t_done_source",
                    intervalDays = 4,
                    nextReviewDueAtEpochMs = addLocalCalendarDays(now, 4, testTz),
                    reviewCount = 1,
                    consecutiveSuccessCount = 1,
                    totalSuccessCount = 1,
                    lastScorePercent = 90,
                    lastOutcome = ReviewOutcome.RECALLED_STRONG,
                ),
            ),
        )

        val analytics = computeRetentionAnalytics(lessons, activity, emptyList(), listOf("c3"), now, testTz)
        val graph = buildPersonalKnowledgeGraph(
            categories = categories,
            lessons = lessons,
            activity = activity,
            growthLogs = emptyList(),
            focusCategoryIds = listOf("c3"),
            language = AppLanguage.EN,
            connectionSpecs = specs,
            retentionAnalytics = analytics,
            nowEpochMs = now,
            timeZone = testTz,
        )

        val recs = computeCrossDomainRecommendations(
            graph = graph,
            retentionAnalytics = analytics,
            focusCategoryIds = listOf("c3"),
            language = AppLanguage.EN,
            excludeLessonIds = emptySet(),
            limit = 6,
        )

        assertEquals(
            listOf(
                "t_due" to CrossDomainRecommendationType.DUE_REVIEW,
                "t_started" to CrossDomainRecommendationType.UNFINISHED_STARTED,
                "t_prereq" to CrossDomainRecommendationType.PREREQUISITE_NEEDED,
                "t_connected_next" to CrossDomainRecommendationType.CONNECTED_EXPANSION,
                "t_focus_explore" to CrossDomainRecommendationType.CROSS_DOMAIN_BRIDGE,
            ),
            recs.map { it.lesson.id to it.type },
        )
        assertEquals(LessonStage.DECISION_LAB, recs[1].targetStage)
        assertEquals(recs.size, recs.map { it.lesson.id }.toSet().size)

        // Exclude Home primary ("t_due") -> must shift cleanly without collision
        val nonColliding = computeCrossDomainRecommendations(
            graph = graph,
            retentionAnalytics = analytics,
            focusCategoryIds = listOf("c3"),
            language = AppLanguage.EN,
            excludeLessonIds = setOf("t_due"),
            limit = 3,
        )
        assertFalse(nonColliding.any { it.lesson.id == "t_due" })
        assertEquals("t_started", nonColliding.first().lesson.id)
    }

    @Test
    fun crossDomainInsights_remainConservativeAndEvidenceGrounded() {
        val now = calMs(2026, Calendar.DECEMBER, 15, 10)
        val (categories, lessons) = loadRealCatalog(AppLanguage.EN)

        // Empty activity -> INSUFFICIENT dataSufficiency, 0 claim, zero AI/personality hype
        val emptyGraph = buildPersonalKnowledgeGraph(
            categories = categories,
            lessons = lessons,
            activity = StoredActivityData(),
            growthLogs = emptyList(),
            focusCategoryIds = emptyList(),
            language = AppLanguage.EN,
            nowEpochMs = now,
            timeZone = testTz,
        )
        val emptyInsights = computeCrossDomainGrowthInsights(emptyGraph, AppLanguage.EN)
        assertEquals(1, emptyInsights.size)
        assertEquals(InsightDataSufficiency.INSUFFICIENT, emptyInsights.first().dataSufficiency)
        assertTrue(emptyInsights.first().localEvidence.contains("0"))
        assertFalse(Regex("\\b(AI|IQ|personality)\\b", RegexOption.IGNORE_CASE).containsMatchIn(emptyInsights.first().reason))

        // Real bridge di_01 + st_02 active, and me_02 active while prerequisite td_02 is incomplete
        val activeLessons = lessons.map { l ->
            when (l.id) {
                "di_01", "st_02", "me_02" -> l.copy(isCompleted = true, bestQuizScore = 3, isDecisionLabCompleted = true)
                else -> l
            }
        }
        val activeActivity = StoredActivityData(
            progress = mapOf(
                "di_01" to UserProgressRecord(isCompleted = true, bestQuizScore = 3, updatedAtEpochMs = now),
                "st_02" to UserProgressRecord(isCompleted = true, bestQuizScore = 3, updatedAtEpochMs = now),
                "me_02" to UserProgressRecord(isCompleted = true, bestQuizScore = 3, updatedAtEpochMs = now),
            ),
        )
        val activeGraph = buildPersonalKnowledgeGraph(
            categories = categories,
            lessons = activeLessons,
            activity = activeActivity,
            growthLogs = listOf(GrowthActionRecord("exp_di_01", GrowthPillar.DO, "di_01", now)),
            focusCategoryIds = emptyList(),
            language = AppLanguage.EN,
            nowEpochMs = now,
            timeZone = testTz,
        )
        val insights = computeCrossDomainGrowthInsights(activeGraph, AppLanguage.EN)
        assertTrue(insights.size >= 2)
        assertTrue(insights.any { it.id.startsWith("bridge_") && it.opensKnowledgeMap })
        assertTrue(insights.any { it.id == "missing_prereq_td_02" && it.targetLessonId == "td_02" })
        assertTrue(insights.all { it.localEvidence.isNotBlank() && it.timeframeLabel.isNotBlank() && it.actionLabel.isNotBlank() })
    }

    @Test
    fun bilingualLocalization_hasFullParityAndZeroMixedLanguageLeaks() {
        val expId = experienceStringsForLanguage(AppLanguage.ID)
        val expEn = experienceStringsForLanguage(AppLanguage.EN)

        RelationshipType.entries.forEach { rel ->
            val labelId = relationshipTypeLabel(expId, rel)
            val labelEn = relationshipTypeLabel(expEn, rel)
            assertTrue(labelId.isNotBlank() && labelEn.isNotBlank())
            assertNotEquals("Relationship $rel must differ between ID and EN", labelId, labelEn)
        }

        TopicNodeStatus.entries.forEach { status ->
            val labelId = topicNodeStatusLabel(expId, status)
            val labelEn = topicNodeStatusLabel(expEn, status)
            assertTrue(labelId.isNotBlank() && labelEn.isNotBlank())
            assertNotEquals("Status $status must differ between ID and EN", labelId, labelEn)
        }

        assertNotEquals(expId.crossDomain.knowledgeMapTitle, expEn.crossDomain.knowledgeMapTitle)
        assertNotEquals(expId.crossDomain.learnCrossDomainTitle, expEn.crossDomain.learnCrossDomainTitle)
        assertNotEquals(expId.crossDomain.progressCrossDomainInsightsTitle, expEn.crossDomain.progressCrossDomainInsightsTitle)

        val (catsId, lessonsId) = loadRealCatalog(AppLanguage.ID)
        val (catsEn, lessonsEn) = loadRealCatalog(AppLanguage.EN)

        val graphId = buildPersonalKnowledgeGraph(catsId, lessonsId, StoredActivityData(), emptyList(), emptyList(), AppLanguage.ID)
        val graphEn = buildPersonalKnowledgeGraph(catsEn, lessonsEn, StoredActivityData(), emptyList(), emptyList(), AppLanguage.EN)

        val di01ConnsId = connectionsForLesson(graphId, "di_01")
        val di01ConnsEn = connectionsForLesson(graphEn, "di_01")
        assertEquals(di01ConnsId.size, di01ConnsEn.size)
        di01ConnsId.zip(di01ConnsEn).forEach { (idConn, enConn) ->
            assertNotEquals(idConn.connection.explanation, enConn.connection.explanation)
            assertFalse(enConn.connection.explanation.contains("Anda ", ignoreCase = false))
            assertFalse(enConn.connection.explanation.contains("yang ", ignoreCase = true))
        }
    }

    @Test
    fun largeScaleAndEmptyGraph_buildAndRecommendQuicklyWithoutDuplicates() {
        val emptyGraph = buildPersonalKnowledgeGraph(
            categories = emptyList(),
            lessons = emptyList(),
            activity = StoredActivityData(),
            growthLogs = emptyList(),
            focusCategoryIds = emptyList(),
            language = AppLanguage.EN,
        )
        assertEquals(0, emptyGraph.totalTopicsCount)
        assertEquals(0, emptyGraph.totalConnectionsCount)
        assertTrue(connectionsForLesson(emptyGraph, "di_01").isEmpty())

        val emptyAnalytics = computeRetentionAnalytics(emptyList(), StoredActivityData(), emptyList(), emptyList())
        assertTrue(computeCrossDomainRecommendations(emptyGraph, emptyAnalytics, emptyList(), AppLanguage.EN).isEmpty())

        // Synthetic 120-node, 480-edge catalog
        val domains = (1..6).map { d ->
            CategorySummary("dom_$d", d, "cpu", "#0284C7", "Domain $d", "Sub $d", 20, 0)
        }
        val syntheticLessons = (0 until 120).map { i ->
            val dom = "dom_${(i % 6) + 1}"
            sampleLesson("topic_$i", dom, isCompleted = i < 30, bestQuizScore = if (i < 35) 3 else null)
        }
        val syntheticSpecs = (0 until 120).flatMap { i ->
            (1..4).map { offset ->
                val dstIdx = (i + offset * 7) % 120
                val rel = when (offset) {
                    1 -> if (i < dstIdx) RelationshipType.PREREQUISITE else RelationshipType.COMPLEMENTS
                    2 -> RelationshipType.APPLIES_TO
                    3 -> RelationshipType.CONTRASTS_WITH
                    else -> RelationshipType.CAUSES_OR_INFLUENCES
                }
                TopicConnectionSpec(
                    sourceTopicId = "topic_$i",
                    targetTopicId = "topic_$dstIdx",
                    relationshipType = rel,
                    relevance = ConnectionRelevance.HIGH,
                    explanationId = "Koneksi $i ke $dstIdx",
                    explanationEn = "Link $i to $dstIdx",
                    evidenceBasisId = "Dasar $i",
                    evidenceBasisEn = "Basis $i",
                )
            }
        }
        val activity = StoredActivityData(
            progress = (0 until 35).associate { i ->
                "topic_$i" to UserProgressRecord(isCompleted = i < 30, bestQuizScore = 3, updatedAtEpochMs = 1_760_000_000_000L)
            },
        )

        val startMs = System.currentTimeMillis()
        val largeAnalytics = computeRetentionAnalytics(syntheticLessons, activity, emptyList(), listOf("dom_2"))
        val largeGraph = buildPersonalKnowledgeGraph(
            categories = domains,
            lessons = syntheticLessons,
            activity = activity,
            growthLogs = emptyList(),
            focusCategoryIds = listOf("dom_2"),
            language = AppLanguage.EN,
            connectionSpecs = syntheticSpecs,
            retentionAnalytics = largeAnalytics,
        )
        val recs = computeCrossDomainRecommendations(largeGraph, largeAnalytics, listOf("dom_2"), AppLanguage.EN, limit = 10)
        val elapsedMs = System.currentTimeMillis() - startMs

        assertEquals(120, largeGraph.totalTopicsCount)
        assertTrue(largeGraph.totalConnectionsCount >= 400)
        assertEquals(10, recs.size)
        assertEquals(10, recs.map { it.lesson.id }.toSet().size)
        assertTrue("Expected <1000ms for 120-node graph, took ${elapsedMs}ms", elapsedMs < 1000L)
    }
}
