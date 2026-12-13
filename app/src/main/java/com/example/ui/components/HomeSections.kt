package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.HomeReviewSpotlightState
import com.example.domain.InsightDataSufficiency
import com.example.domain.PersonalInsight
import com.example.domain.RecommendedLesson
import com.example.i18n.AppStrings
import com.example.i18n.ExperienceStrings
import com.example.i18n.fmt1
import com.example.i18n.fmt2
import com.example.i18n.fmt3
import com.example.i18n.pillarTitle
import com.example.model.AppLanguage
import com.example.model.CategorySummary
import com.example.model.ChallengeFocus
import com.example.model.DailyInsightModel
import com.example.model.GrowthPillar
import com.example.model.LearningStreakSummary
import com.example.model.LessonStage
import com.example.model.LessonSummary
import com.example.model.VisualDiscoveryHighlight
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.categoryVisualPalette
import com.example.ui.theme.pillarVisualPalette
import com.example.visuals.extractConciseEssence

data class SecondaryNextStep(
    val lesson: LessonSummary,
    val reason: String,
    val targetStage: LessonStage,
)

data class GrowthLoopQuickMetrics(
    val totalTopicsCount: Int,
    val pendingThinkCount: Int,
    val pendingDecisionCount: Int,
    val pendingDoCount: Int,
    val decisionSpotlight: LessonSummary?,
)

@Composable
fun HomeHeader(
    greeting: String,
    rankLabel: String,
    dailyGoalMinutes: Int,
    bookmarkCount: Int,
    strings: AppStrings,
    exp: ExperienceStrings,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$rankLabel • ${fmt1(exp.heroDailyTargetFormat, dailyGoalMinutes)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    IconButton(
                        onClick = onOpenBookmarks,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_bookmarks_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = strings.homeBookmarksCd,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (bookmarkCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp, end = 8.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = strings.homeSettingsCd,
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
fun PrimaryFocusCard(
    recommendation: RecommendedLesson?,
    completedCount: Int,
    totalCount: Int,
    strings: AppStrings,
    exp: ExperienceStrings,
    isWideLayout: Boolean,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (recommendation == null) {
        EmptyStateCard(
            icon = Icons.Outlined.Explore,
            title = exp.homeEmptyTitle,
            subtitle = exp.homeEmptySubtitle,
            actionLabel = strings.homeBrowseCatalogAction,
            onAction = onOpenExplore,
            modifier = modifier,
        )
        return
    }

    val extra = LocalCuyaColors.current
    val lesson = recommendation.lesson
    val allCompleted = lesson.isCompleted && !recommendation.isInProgress
    val eyebrow = when {
        allCompleted -> exp.homePrimaryReviewEyebrow
        recommendation.isInProgress -> exp.homePrimaryResumeEyebrow
        else -> exp.homePrimaryFocusEyebrow
    }
    val ctaLabel = when {
        allCompleted -> exp.homePrimaryCtaReview
        recommendation.targetStage == LessonStage.QUIZ -> exp.homePrimaryCtaQuiz
        recommendation.targetStage == LessonStage.DECISION_LAB -> exp.homePrimaryCtaDecision
        recommendation.targetStage == LessonStage.REFLECT -> exp.homePrimaryCtaReflect
        else -> exp.homePrimaryCtaLearn
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(extra.heroBrush),
    ) {
        Image(
            painter = painterResource(id = R.drawable.hero_cuya_companion),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(0.16f),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            extra.heroStart.copy(alpha = 0.88f),
                            extra.heroMid.copy(alpha = 0.80f),
                            extra.heroEnd.copy(alpha = 0.84f),
                        )
                    )
                ),
        )

        if (isWideLayout) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1.3f)) {
                    PrimaryFocusTopMeta(
                        eyebrow = eyebrow,
                        categoryTitle = lesson.categoryTitle,
                        estimatedMinutes = lesson.estimatedMinutes,
                        strings = strings,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.92f),
                        ) {
                            DomainMotifBadge(
                                categoryId = lesson.categoryId,
                                modifier = Modifier.size(50.dp),
                            )
                        }
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = extractConciseEssence(lesson.summaryIntro, 130),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE0F2FE),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryReasonLine(
                        prefix = exp.homePrimaryReasonPrefix,
                        reason = recommendation.reason,
                    )
                }

                Column(
                    modifier = Modifier.weight(0.9f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    LessonLoopStepStrip(
                        lesson = lesson,
                        targetStage = recommendation.targetStage,
                        strings = strings,
                        completedCount = completedCount,
                        totalCount = totalCount,
                    )
                    Button(
                        onClick = { onOpenLesson(lesson.id, recommendation.targetStage) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF004E82),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("start_mission_button"),
                    ) {
                        Text(ctaLabel, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.padding(20.dp)) {
                PrimaryFocusTopMeta(
                    eyebrow = eyebrow,
                    categoryTitle = lesson.categoryTitle,
                    estimatedMinutes = lesson.estimatedMinutes,
                    strings = strings,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.92f),
                    ) {
                        DomainMotifBadge(
                            categoryId = lesson.categoryId,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = extractConciseEssence(lesson.summaryIntro, 130),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE0F2FE),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(10.dp))
                PrimaryReasonLine(
                    prefix = exp.homePrimaryReasonPrefix,
                    reason = recommendation.reason,
                )
                Spacer(Modifier.height(14.dp))
                LessonLoopStepStrip(
                    lesson = lesson,
                    targetStage = recommendation.targetStage,
                    strings = strings,
                    completedCount = completedCount,
                    totalCount = totalCount,
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { onOpenLesson(lesson.id, recommendation.targetStage) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF004E82),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("start_mission_button"),
                ) {
                    Text(ctaLabel, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PrimaryFocusTopMeta(
    eyebrow: String,
    categoryTitle: String,
    estimatedMinutes: Int,
    strings: AppStrings,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.18f),
        ) {
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "$categoryTitle • ${fmt1(strings.minutesReadFormat, estimatedMinutes)}",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFBAE6FD),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
private fun PrimaryReasonLine(
    prefix: String,
    reason: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = Color(0xFFFDE68A),
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = "$prefix $reason",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFFDE68A),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonLoopStepStrip(
    lesson: LessonSummary,
    targetStage: LessonStage,
    strings: AppStrings,
    completedCount: Int,
    totalCount: Int,
) {
    val stages = listOf(
        Triple(LessonStage.LEARN, strings.lessonStageLearn, lesson.isCompleted || lesson.bestQuizScore != null || lesson.isDecisionLabCompleted),
        Triple(LessonStage.QUIZ, strings.lessonStageQuiz, lesson.bestQuizScore != null),
        Triple(LessonStage.DECISION_LAB, strings.lessonStageDecisionLab, lesson.isDecisionLabCompleted),
        Triple(LessonStage.REFLECT, strings.lessonStageReflect, lesson.isCompleted),
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.12f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                stages.forEach { (stage, label, done) ->
                    val isNext = !lesson.isCompleted && stage == targetStage
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        done -> Color(0xFF6EE7B7)
                                        isNext -> Color(0xFFFDE68A)
                                        else -> Color.White.copy(alpha = 0.35f)
                                    }
                                ),
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                isNext -> Color.White
                                done -> Color(0xFFD1FAE5)
                                else -> Color.White.copy(alpha = 0.72f)
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
            if (totalCount > 0) {
                Text(
                    text = "$completedCount/$totalCount ${strings.completedLabel.lowercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = Color(0xFFBAE6FD),
                )
            }
        }
    }
}

@Composable
fun SecondaryJourneySection(
    nextStep: SecondaryNextStep?,
    loopMetrics: GrowthLoopQuickMetrics,
    strings: AppStrings,
    exp: ExperienceStrings,
    isFourColumnLoop: Boolean,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenLearn: (String?) -> Unit,
    onOpenChallenge: (ChallengeFocus) -> Unit,
    modifier: Modifier = Modifier,
    reviewSpotlight: HomeReviewSpotlightState = HomeReviewSpotlightState.NoEvidenceYet,
    onOpenReview: (String) -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CuyaSectionHeader(title = exp.homeSecondaryTitle)

        if (nextStep != null) {
            val isDark = LocalCuyaColors.current.isDark
            val palette = categoryVisualPalette(nextStep.lesson.categoryId, isDark)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onOpenLesson(nextStep.lesson.id, nextStep.targetStage) }
                    .testTag("home_next_step_card"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CategoryVisualEmblem(
                        categoryId = nextStep.lesson.categoryId,
                        size = 42.dp,
                        iconSize = 20.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nextStep.reason,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = nextStep.lesson.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${nextStep.lesson.categoryTitle} • ${fmt1(strings.minutesReadFormat, nextStep.lesson.estimatedMinutes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = strings.homeContinueLessonAction,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        HomeAdaptiveReviewCard(
            spotlight = reviewSpotlight,
            exp = exp,
            onOpenReview = onOpenReview,
            onOpenQueue = { onOpenLearn(null) },
        )

        Text(
            text = exp.homeLoopQuickTitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
        )

        val loopTiles = listOf(
            LoopTileSpec(
                testTag = "home_loop_discover",
                pillar = GrowthPillar.DISCOVER,
                icon = Icons.Outlined.Explore,
                title = pillarTitle(exp, GrowthPillar.DISCOVER),
                subtitle = fmt1(exp.homeLoopCatalogCountFormat, loopMetrics.totalTopicsCount),
                onClick = { onOpenLearn(null) },
            ),
            LoopTileSpec(
                testTag = "home_loop_think",
                pillar = GrowthPillar.THINK,
                icon = Icons.Outlined.Lightbulb,
                title = pillarTitle(exp, GrowthPillar.THINK),
                subtitle = if (loopMetrics.pendingThinkCount > 0) {
                    fmt1(exp.homeLoopPendingFormat, loopMetrics.pendingThinkCount)
                } else {
                    exp.homeLoopAllDoneLabel
                },
                onClick = { onOpenChallenge(ChallengeFocus.THINK) },
            ),
            LoopTileSpec(
                testTag = "home_loop_decide",
                pillar = GrowthPillar.DECIDE,
                icon = Icons.Rounded.AccountTree,
                title = pillarTitle(exp, GrowthPillar.DECIDE),
                subtitle = loopMetrics.decisionSpotlight?.takeIf { !it.isDecisionLabCompleted }?.title
                    ?: if (loopMetrics.pendingDecisionCount > 0) {
                        fmt1(exp.homeLoopPendingFormat, loopMetrics.pendingDecisionCount)
                    } else {
                        exp.homeLoopAllDoneLabel
                    },
                onClick = {
                    val spotlight = loopMetrics.decisionSpotlight
                    if (spotlight != null && !spotlight.isDecisionLabCompleted) {
                        onOpenLesson(spotlight.id, LessonStage.DECISION_LAB)
                    } else {
                        onOpenChallenge(ChallengeFocus.DECIDE)
                    }
                },
            ),
            LoopTileSpec(
                testTag = "home_loop_do",
                pillar = GrowthPillar.DO,
                icon = Icons.Rounded.FlashOn,
                title = pillarTitle(exp, GrowthPillar.DO),
                subtitle = if (loopMetrics.pendingDoCount > 0) {
                    fmt1(exp.homeLoopPendingFormat, loopMetrics.pendingDoCount)
                } else {
                    exp.homeLoopAllDoneLabel
                },
                onClick = { onOpenChallenge(ChallengeFocus.DO) },
            ),
        )

        if (isFourColumnLoop) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                loopTiles.forEach { tile ->
                    GrowthLoopQuickTile(
                        spec = tile,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                loopTiles.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { tile ->
                            GrowthLoopQuickTile(
                                spec = tile,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeAdaptiveReviewCard(
    spotlight: HomeReviewSpotlightState,
    exp: ExperienceStrings,
    onOpenReview: (String) -> Unit,
    onOpenQueue: () -> Unit,
) {
    val extra = LocalCuyaColors.current
    when (spotlight) {
        is HomeReviewSpotlightState.DueReady -> {
            val item = spotlight.topItem
            val palette = categoryVisualPalette(item.lesson.categoryId, extra.isDark)
            val badgeCount = maxOf(1, spotlight.totalDueCount, spotlight.totalWeakCount)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = extra.surfaceTinted,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onOpenReview(item.lesson.id) }
                    .testTag("home_review_due_card"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.container),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${exp.homeReviewBadge} • ${fmt1(exp.homeReviewDueTitleFormat, badgeCount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.lesson.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val timingText = when {
                            item.overdueDays > 0 -> fmt1(exp.learnReviewOverdueFormat, item.overdueDays)
                            item.needsReinforcement -> exp.learnReviewWeakBadge
                            else -> exp.learnReviewDueNowBadge
                        }
                        Text(
                            text = "${item.lesson.categoryTitle} • $timingText",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.accent,
                    ) {
                        Text(
                            text = exp.homeReviewDueCta,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        is HomeReviewSpotlightState.CoveredByCurrentFocus -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_review_covered_card"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = fmt1(exp.homeReviewCoveredByFocusFormat, spotlight.lessonTitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        is HomeReviewSpotlightState.AllCaughtUp -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenQueue() }
                    .testTag("home_review_caught_up_card"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = exp.homeReviewCaughtUpTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val subtitle = if (spotlight.nextDueDays != null) {
                            fmt1(exp.homeReviewCaughtUpNextFormat, spotlight.nextDueDays)
                        } else {
                            exp.homeReviewCaughtUpUnscheduled
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        HomeReviewSpotlightState.NoEvidenceYet -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_review_empty_card"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = exp.homeReviewEmptyTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = exp.homeReviewEmptySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private data class LoopTileSpec(
    val testTag: String,
    val pillar: GrowthPillar,
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val onClick: () -> Unit,
)

@Composable
private fun GrowthLoopQuickTile(
    spec: LoopTileSpec,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalCuyaColors.current.isDark
    val palette = pillarVisualPalette(spec.pillar, isDark)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .heightIn(min = 68.dp)
            .clickable { spec.onClick() }
            .testTag(spec.testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.container),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = spec.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun TertiaryGrowthSection(
    streak: LearningStreakSummary,
    completedLessons: Int,
    totalLessons: Int,
    unlockedBadges: Int,
    totalBadges: Int,
    insight: PersonalInsight?,
    reflectionTargetLesson: LessonSummary?,
    language: AppLanguage,
    strings: AppStrings,
    exp: ExperienceStrings,
    reflectExpanded: Boolean,
    onToggleReflect: () -> Unit,
    quickReflection: String,
    onQuickReflectionChange: (String) -> Unit,
    savedTopicTitle: String?,
    onSavedTopicTitleChange: (String?) -> Unit,
    onOpenProgress: () -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenCategory: (String) -> Unit,
    onSaveReflection: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCuyaColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CuyaSectionHeader(
            title = exp.homeTertiaryTitle,
            trailing = {
                TextButton(
                    onClick = onOpenProgress,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_progress_summary_button"),
                ) {
                    Text(exp.homeTertiaryViewDetails, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                }
            },
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // 1. Compact Progress Metrics Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompactStatColumn(
                        icon = if (streak.currentStreakDays > 0) Icons.Rounded.LocalFireDepartment else Icons.Outlined.LocalFireDepartment,
                        tint = MaterialTheme.colorScheme.tertiary,
                        value = if (streak.currentStreakDays > 0) "${streak.currentStreakDays}d" else "0d",
                        label = exp.homeTertiaryStreakLabel,
                        modifier = Modifier.weight(1f),
                    )
                    CompactStatColumn(
                        icon = Icons.Outlined.Explore,
                        tint = MaterialTheme.colorScheme.primary,
                        value = "$completedLessons/$totalLessons",
                        label = exp.homeTertiaryTopicsLabel,
                        modifier = Modifier.weight(1f),
                    )
                    CompactStatColumn(
                        icon = Icons.Outlined.EmojiEvents,
                        tint = MaterialTheme.colorScheme.secondary,
                        value = "$unlockedBadges/$totalBadges",
                        label = exp.homeTertiaryBadgesLabel,
                        modifier = Modifier.weight(1f),
                    )
                }

                // 2. Concise Personal Insight (data-honest, never contradicting Primary)
                if (insight != null) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 14.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    val sufficiencyText = when (insight.dataSufficiency) {
                        InsightDataSufficiency.INSUFFICIENT -> exp.homeInsightDataInsufficient
                        InsightDataSufficiency.LOW -> exp.homeInsightDataLow
                        InsightDataSufficiency.GOOD -> exp.homeInsightDataGood
                    }
                    val canTapInsight = insight.targetLessonId != null || insight.targetCategoryId != null
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(extra.surfaceTinted)
                            .then(
                                if (canTapInsight) {
                                    Modifier
                                        .clickable {
                                            val lessonId = insight.targetLessonId
                                            val catId = insight.targetCategoryId
                                            if (lessonId != null) {
                                                onOpenLesson(lessonId, LessonStage.LEARN)
                                            } else if (catId != null) {
                                                onOpenCategory(catId)
                                            }
                                        }
                                        .testTag("home_insight_card")
                                } else {
                                    Modifier
                                }
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Psychology,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = insight.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = sufficiencyText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = insight.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (canTapInsight && !insight.actionLabel.isNullOrBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = insight.actionLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                        }
                    }
                }

                // 3. Contextual Quick Reflection (Progressive Disclosure)
                if (reflectionTargetLesson != null) {
                    HorizontalDivider(
                        modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleReflect() }
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .testTag("home_quick_reflect_toggle"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Column {
                                Text(
                                    text = exp.homeQuickReflectTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (language == AppLanguage.ID) {
                                        "Topik: ${reflectionTargetLesson.title}"
                                    } else {
                                        "Topic: ${reflectionTargetLesson.title}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Icon(
                            imageVector = if (reflectExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = exp.homeQuickReflectTitle,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    AnimatedVisibility(visible = reflectExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedTextField(
                                value = quickReflection,
                                onValueChange = {
                                    onQuickReflectionChange(it)
                                    onSavedTopicTitleChange(null)
                                },
                                placeholder = {
                                    Text(
                                        text = strings.lessonReflectPlaceholder,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quick_reflection_input"),
                                shape = RoundedCornerShape(14.dp),
                                minLines = 2,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (savedTopicTitle != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = fmt1(exp.homeQuickReflectSavedBadge, savedTopicTitle),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                } else {
                                    Text(
                                        text = fmt1(exp.homeTodayCountFormat, streak.todayActivityCount),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Button(
                                    enabled = quickReflection.isNotBlank(),
                                    onClick = {
                                        onSaveReflection(reflectionTargetLesson.id, quickReflection)
                                        onQuickReflectionChange("")
                                        onSavedTopicTitleChange(reflectionTargetLesson.title)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(strings.lessonSaveReflection)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStatColumn(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoverySection(
    dailyDiscovery: VisualDiscoveryHighlight?,
    dailyInsight: DailyInsightModel?,
    categories: List<CategorySummary>,
    focusCategoryIds: List<String>,
    unlockedBadges: Int,
    totalBadges: Int,
    strings: AppStrings,
    exp: ExperienceStrings,
    isWideLayout: Boolean,
    moreExpanded: Boolean,
    onToggleMore: () -> Unit,
    sparkRevealed: Boolean,
    onToggleSparkReveal: () -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
    onOpenLearn: (String?) -> Unit,
    onOpenProgress: () -> Unit,
    modifier: Modifier = Modifier,
    totalConnectionsCount: Int = 0,
    onOpenKnowledgeMap: (String?, String?) -> Unit = { _, _ -> },
    practicalScenariosCount: Int = 0,
    practicalExperimentsCount: Int = 0,
    onOpenDecisionSimulator: ((String?, String?) -> Unit)? = null,
) {
    val extra = LocalCuyaColors.current

    val sparkBlock: (@Composable (Modifier) -> Unit)? = when {
        dailyDiscovery != null -> { mod ->
            MergedDailySparkCard(
                badgeLabel = dailyDiscovery.badgeLabel,
                categoryId = dailyDiscovery.categoryId,
                categoryTitle = dailyDiscovery.categoryTitle,
                headline = dailyDiscovery.headline,
                body = dailyDiscovery.coreInsight,
                revealPrompt = dailyDiscovery.interactiveRevealPrompt,
                hidePrompt = exp.homeVisualDiscoveryHide,
                takeawayLabel = exp.homeVisualDiscoveryTakeawayLabel,
                takeawayText = dailyDiscovery.practicalTakeaway,
                actionLabel = exp.dailyInsightAction,
                revealed = sparkRevealed,
                onToggleReveal = onToggleSparkReveal,
                onOpenTopic = { onOpenLesson(dailyDiscovery.lessonId, LessonStage.LEARN) },
                modifier = mod,
            )
        }
        dailyInsight != null -> { mod ->
            MergedDailySparkCard(
                badgeLabel = exp.dailyInsightTitle,
                categoryId = dailyInsight.categoryId,
                categoryTitle = dailyInsight.categoryTitle,
                headline = dailyInsight.lessonTitle,
                body = "“${dailyInsight.insightText}”",
                useSerifBody = true,
                revealPrompt = exp.homeVisualDiscoveryTapReveal,
                hidePrompt = exp.homeVisualDiscoveryHide,
                takeawayLabel = exp.homeVisualDiscoveryTakeawayLabel,
                takeawayText = dailyInsight.practicalTip,
                actionLabel = exp.dailyInsightAction,
                revealed = sparkRevealed,
                onToggleReveal = onToggleSparkReveal,
                onOpenTopic = { onOpenLesson(dailyInsight.lessonId, LessonStage.LEARN) },
                modifier = mod,
            )
        }
        else -> null
    }

    val lifeAreasBlock: (@Composable (Modifier) -> Unit)? = if (categories.isNotEmpty()) {
        { mod ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = mod,
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleMore() }
                            .padding(vertical = 4.dp)
                            .testTag("home_discovery_toggle"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exp.homeDiscoveryMoreTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = fmt3(
                                    exp.homeDiscoveryMoreSubtitleFormat,
                                    categories.size,
                                    unlockedBadges,
                                    totalBadges,
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = if (moreExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = exp.homeDiscoveryMoreTitle,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    AnimatedVisibility(visible = moreExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 10.dp, bottom = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                categories.forEach { cat ->
                                    val isFocus = cat.id in focusCategoryIds
                                    val palette = categoryVisualPalette(cat.id, extra.isDark)
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isFocus) palette.container.copy(alpha = 0.65f) else extra.surfaceTinted,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isFocus) palette.accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clickable { onOpenLearn(cat.id) },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                imageVector = categoryIcon(cat.id),
                                                contentDescription = null,
                                                tint = palette.accent,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = cat.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${cat.completedLessons}/${cat.totalLessons}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.accent,
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenProgress() }
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = exp.homeDiscoveryViewAchievements,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    } else null

    if (sparkBlock == null && lifeAreasBlock == null) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CuyaSectionHeader(
            title = exp.homeDiscoverySectionTitle,
            trailing = {
                TextButton(
                    onClick = { onOpenLearn(null) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.homeBrowseCatalogAction, style = MaterialTheme.typography.labelMedium)
                }
            },
        )

        if (isWideLayout && sparkBlock != null && lifeAreasBlock != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top,
            ) {
                sparkBlock(Modifier.weight(1.05f))
                lifeAreasBlock(Modifier.weight(0.95f))
            }
        } else {
            sparkBlock?.invoke(Modifier.fillMaxWidth())
            lifeAreasBlock?.invoke(Modifier.fillMaxWidth())
        }

        if (totalConnectionsCount > 0) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onOpenKnowledgeMap(null, null) }
                    .testTag("home_knowledge_map_card"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Hub,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exp.crossDomain.homeKnowledgeMapAction,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = fmt1(exp.crossDomain.homeKnowledgeMapSubtitleFormat, totalConnectionsCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = exp.crossDomain.homeKnowledgeMapAction,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        if (onOpenDecisionSimulator != null && practicalScenariosCount > 0) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onOpenDecisionSimulator(null, null) }
                    .testTag("home_practical_cue_card"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountTree,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exp.practical.homePracticalCueTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = fmt2(
                                exp.practical.homePracticalCueSubtitleFormat,
                                practicalScenariosCount,
                                practicalExperimentsCount,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = exp.practical.homePracticalCueTitle,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MergedDailySparkCard(
    badgeLabel: String,
    categoryId: String,
    categoryTitle: String,
    headline: String,
    body: String,
    revealPrompt: String,
    hidePrompt: String,
    takeawayLabel: String,
    takeawayText: String?,
    actionLabel: String,
    revealed: Boolean,
    onToggleReveal: () -> Unit,
    onOpenTopic: () -> Unit,
    modifier: Modifier = Modifier,
    useSerifBody: Boolean = false,
) {
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(categoryId, extra.isDark)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = palette.container) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = categoryTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DomainMotifBadge(categoryId = categoryId, modifier = Modifier.size(46.dp))
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
            if (useSerifBody) {
                Text(
                    text = extractConciseEssence(body, 150),
                    fontFamily = LoraFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = extractConciseEssence(body, 150),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!takeawayText.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extra.surfaceTinted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { onToggleReveal() },
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (revealed) hidePrompt else revealPrompt,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accent,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = if (revealed) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = palette.accent,
                            )
                        }
                        AnimatedVisibility(visible = revealed) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                Text(
                                    text = takeawayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = takeawayText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onOpenTopic,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}
