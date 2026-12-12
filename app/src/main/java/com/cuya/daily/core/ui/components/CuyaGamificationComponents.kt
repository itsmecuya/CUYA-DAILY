package com.cuya.daily.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cuya.daily.core.model.AchievementId
import com.cuya.daily.core.model.AchievementMilestone
import com.cuya.daily.core.model.DailyInsightModel
import com.cuya.daily.core.model.LearningStreakSummary
import com.cuya.daily.core.model.WeeklyActivityDay
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.core.ui.theme.LocalIsDarkTheme
import com.cuya.daily.core.ui.theme.LocalReaderFontScale
import com.cuya.daily.core.ui.theme.OceanBluePalette
import com.cuya.daily.core.ui.theme.categoryVisualPalette
import com.cuya.daily.core.ui.theme.createEditorialQuoteStyle

/**
 * Dramatic Deep Ocean Hero container for Home's primary daily learning mission.
 */
@Composable
fun DailyMissionHeroSurface(
    badgeLabel: String,
    goalLabel: String,
    title: String,
    subtitle: String,
    estimatedMinutesLabel: String,
    progressRatio: Float,
    progressSummaryLabel: String,
    ctaLabel: String,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val gradientColors = if (isDark) {
        listOf(OceanBluePalette.HeroStartDark, OceanBluePalette.HeroMidDark, OceanBluePalette.HeroEndDark)
    } else {
        listOf(OceanBluePalette.HeroStartLight, OceanBluePalette.HeroMidLight, OceanBluePalette.HeroEndLight)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(0.dp)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRect(brush = Brush.linearGradient(colors = gradientColors))
                // Subtle organic horizon circles for depth without visual noise
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.maxDimension * 0.45f,
                    center = Offset(size.width * 0.92f, size.height * 0.14f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = size.maxDimension * 0.34f,
                    center = Offset(size.width * 0.10f, size.height * 0.96f)
                )
            }

            Column(
                modifier = Modifier.padding(CuyaSpacing.Large),
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = Color.White.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = "$estimatedMinutesLabel • $goalLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Default),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.ExtraSmall)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.86f),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    AnimatedProgressRing(
                        progress = progressRatio,
                        size = 70.dp,
                        strokeWidth = 6.dp,
                        trackColor = Color.White.copy(alpha = 0.22f),
                        indicatorColor = OceanBluePalette.AmberLight
                    ) {
                        Text(
                            text = "${(progressRatio.coerceIn(0f, 1f) * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                    Text(
                        text = progressSummaryLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                    Surface(
                        onClick = onPrimaryAction,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = CuyaSpacing.Default, vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ctaLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = OceanBluePalette.DeepAbyss,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Honest Learning Streak & 7-Day Activity Strip powered solely by local Room timestamps.
 */
@Composable
fun StreakIndicatorCard(
    streak: LearningStreakSummary,
    modifier: Modifier = Modifier
) {
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val amberAccent = if (isDark) OceanBluePalette.AmberLight else OceanBluePalette.AmberTertiary

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (streak.currentStreakDays > 0) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (streak.currentStreakDays > 0) amberAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (streak.currentStreakDays > 0) {
                            exp.streakDaysFormat.replace("%d", streak.currentStreakDays.toString())
                        } else {
                            exp.streakZeroTitle
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = exp.streakBestFormat.replace("%d", streak.longestStreakDays.toString()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (streak.isActiveToday) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    }
                ) {
                    Text(
                        text = if (streak.isActiveToday) exp.streakActiveToday else exp.streakReadyToday,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (streak.isActiveToday) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                streak.weeklyDays.forEach { day ->
                    val active = day.activityCount > 0
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        color = when {
                            active -> MaterialTheme.colorScheme.primary
                            day.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = if (day.isToday && !active) {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                        } else {
                            null
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = day.dayShortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1
                            )
                            Text(
                                text = if (active) "✓" else day.dayOfMonthLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Editorial Daily Insight card presenting one real curriculum takeaway in Lora serif.
 */
@Composable
fun DailyInsightCard(
    insight: DailyInsightModel,
    onOpenLesson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val fontScale = LocalReaderFontScale.current
    val quoteStyle = createEditorialQuoteStyle(fontScale)
    val palette = categoryVisualPalette(insight.categoryId, isDark)

    Surface(
        onClick = onOpenLesson,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = palette.container.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${exp.dailyInsightTitle} • ${insight.categoryTitle}",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accent
                )
            }

            Text(
                text = "“${insight.insightText}”",
                style = quoteStyle,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${insight.lessonTitle} → ${exp.dailyInsightAction}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Real achievement milestone card computed strictly from Room local progress & streak data.
 */
@Composable
fun AchievementBadgeCard(
    milestone: AchievementMilestone,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val unlockedColor = if (isDark) OceanBluePalette.AmberLight else OceanBluePalette.AmberTertiary
    val progressRatio = if (milestone.targetProgress > 0) {
        milestone.currentProgress.toFloat() / milestone.targetProgress.toFloat()
    } else {
        0f
    }
    val icon: ImageVector = when (milestone.id) {
        AchievementId.FIRST_SPARK -> Icons.Outlined.AutoAwesome
        AchievementId.QUIZ_SHARPSHOOTER -> Icons.Outlined.Verified
        AchievementId.DECISION_EXPLORER -> Icons.Outlined.Psychology
        AchievementId.STREAK_RHYTHM -> Icons.Outlined.LocalFireDepartment
        AchievementId.CROSS_PILLAR -> Icons.Outlined.Explore
        AchievementId.CORE_MASTER -> Icons.Outlined.WorkspacePremium
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = if (milestone.isUnlocked) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = if (milestone.isUnlocked) 1.5.dp else 1.dp,
            color = if (milestone.isUnlocked) {
                unlockedColor.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedProgressRing(
                    progress = progressRatio,
                    size = 44.dp,
                    strokeWidth = 4.dp,
                    indicatorColor = if (milestone.isUnlocked) unlockedColor else MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = if (milestone.isUnlocked) icon else Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = if (milestone.isUnlocked) unlockedColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(CuyaSpacing.Small))

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (milestone.isUnlocked) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (milestone.isUnlocked) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = if (milestone.isUnlocked) {
                                exp.badgeUnlockedLabel
                            } else {
                                "${milestone.currentProgress}/${milestone.targetProgress}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (milestone.isUnlocked) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            Text(
                text = exp.badgeTitle(milestone.id),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!compact) {
                Text(
                    text = exp.badgeDescription(milestone.id),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Honest 7-Day Activity Bar Chart computed strictly from local Room timestamps.
 */
@Composable
fun WeeklyActivityBarChart(
    days: List<WeeklyActivityDay>,
    emptyMessage: String,
    modifier: Modifier = Modifier
) {
    val maxCount = days.maxOfOrNull { it.activityCount } ?: 0

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        if (maxCount == 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(CuyaSpacing.Large),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
            ) {
                EmptyStateIllustration(kind = EmptyVisualKind.HISTORY)
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val primary = MaterialTheme.colorScheme.primary
            val track = MaterialTheme.colorScheme.surfaceVariant
            val todayBar = MaterialTheme.colorScheme.secondary

            Column(
                modifier = Modifier.padding(CuyaSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                ) {
                    val slotWidth = size.width / days.size.coerceAtLeast(1)
                    val barWidth = (slotWidth * 0.42f).coerceIn(10.dp.toPx(), 26.dp.toPx())
                    val maxBarH = size.height - 16.dp.toPx()

                    days.forEachIndexed { idx, day ->
                        val centerX = slotWidth * idx + slotWidth / 2f
                        val left = centerX - barWidth / 2f

                        // Background track pill
                        drawRoundRect(
                            color = track.copy(alpha = 0.65f),
                            topLeft = Offset(left, 8.dp.toPx()),
                            size = Size(barWidth, maxBarH),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )

                        if (day.activityCount > 0) {
                            val ratio = (day.activityCount.toFloat() / maxCount.toFloat()).coerceIn(0.18f, 1f)
                            val barH = maxBarH * ratio
                            val top = 8.dp.toPx() + (maxBarH - barH)
                            drawRoundRect(
                                color = if (day.isToday) todayBar else primary,
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barH),
                                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    days.forEach { day ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = day.activityCount.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (day.activityCount > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Text(
                                text = day.dayShortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (day.isToday) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact visual step diagram header inside Lesson Concept cards so ideas visually connect.
 */
@Composable
fun ConceptFlowHeader(
    stepIndex: Int,
    totalSteps: Int,
    categoryId: String,
    heading: String,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val palette = categoryVisualPalette(categoryId, isDark)
    val exp = LocalExperienceStrings.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = palette.container
            ) {
                Text(
                    text = "${exp.lessonDiagramStepPrefix.replace("%d", (stepIndex + 1).toString())} / $totalSteps",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            LinearProgressIndicator(
                progress = { ((stepIndex + 1).toFloat() / totalSteps.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .weight(1f)
                    .height(5.dp),
                strokeCap = StrokeCap.Round,
                color = palette.accent,
                trackColor = palette.container.copy(alpha = 0.5f)
            )
        }
        Text(
            text = heading,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )
    }
}
