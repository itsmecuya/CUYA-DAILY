package com.cuya.daily.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.core.ui.theme.LocalIsDarkTheme
import com.cuya.daily.core.ui.theme.categoryVisualPalette

@Composable
fun CuyaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun categoryVectorIcon(iconKey: String): ImageVector = when (iconKey) {
    "shield_search" -> Icons.Outlined.Security
    "psychology" -> Icons.Outlined.Psychology
    "self_improvement" -> Icons.Outlined.SelfImprovement
    "account_balance_wallet" -> Icons.Outlined.AccountBalanceWallet
    "science" -> Icons.Outlined.Science
    "public" -> Icons.Outlined.Public
    else -> Icons.Outlined.Public
}

@Composable
fun CuyaCategoryCard(
    category: CategorySummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val palette = categoryVisualPalette(category.id, isDark)
    val progress = if (category.totalLessons > 0) {
        (category.completedLessons.toFloat() / category.totalLessons.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    OutlinedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.24f))
    ) {
        Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryVisualEmblem(
                    categoryId = category.id,
                    size = 46.dp
                )
                Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = palette.container
                    ) {
                        Text(
                            text = "${category.completedLessons}/${category.totalLessons}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(CuyaSpacing.Small))
            Text(
                text = category.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(CuyaSpacing.Medium))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                strokeCap = StrokeCap.Round,
                color = palette.accent,
                trackColor = palette.container.copy(alpha = 0.45f)
            )
        }
    }
}

@Composable
fun CuyaLessonCard(
    lesson: LessonSummary,
    onOpenLesson: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val palette = categoryVisualPalette(lesson.categoryId, isDark)
    val inProgress = !lesson.isCompleted && (lesson.bestQuizScore != null || lesson.isDecisionLabCompleted)

    val bookmarkCd = if (lesson.isBookmarked) {
        strings.removeBookmarkCd.replace("%s", lesson.title)
    } else {
        strings.addBookmarkCd.replace("%s", lesson.title)
    }

    OutlinedCard(
        onClick = onOpenLesson,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (lesson.isCompleted) 1.25.dp else 1.dp,
            color = if (lesson.isCompleted) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(palette.accent.copy(alpha = if (lesson.isCompleted) 0.9f else 0.65f))
            )
            Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                            )
                            Text(
                                text = lesson.categoryTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.sizeIn(
                            minWidth = CuyaSpacing.MinTouchTarget,
                            minHeight = CuyaSpacing.MinTouchTarget
                        )
                    ) {
                        Icon(
                            imageVector = if (lesson.isBookmarked) {
                                Icons.Filled.Bookmark
                            } else {
                                Icons.Outlined.BookmarkBorder
                            },
                            contentDescription = bookmarkCd,
                            tint = if (lesson.isBookmarked) {
                                palette.accent
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
                Text(
                    text = lesson.summaryIntro,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(CuyaSpacing.Medium))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small),
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.ExtraSmall)
                ) {
                    MetaBadge(
                        icon = Icons.Outlined.Schedule,
                        text = strings.formatMinutes(lesson.estimatedMinutes)
                    )
                    if (lesson.totalQuizQuestions > 0) {
                        val quizText = lesson.bestQuizScore?.let { best ->
                            strings.formatQuizScore(best, lesson.totalQuizQuestions)
                        } ?: strings.formatQuizCount(lesson.totalQuizQuestions)
                        MetaBadge(
                            icon = Icons.Outlined.Quiz,
                            text = quizText,
                            isSuccess = lesson.bestQuizScore == lesson.totalQuizQuestions
                        )
                    }
                    MetaBadge(
                        icon = null,
                        text = exp.exploreFormatMapBadge
                    )
                    MetaBadge(
                        icon = null,
                        text = exp.exploreFormatExperimentBadge
                    )
                    if (lesson.isDecisionLabCompleted) {
                        MetaBadge(
                            icon = Icons.Outlined.Psychology,
                            text = strings.decisionLabBadge,
                            isSuccess = true
                        )
                    }
                    if (inProgress) {
                        MetaBadge(
                            icon = null,
                            text = exp.learnInProgressBadge,
                            isAccent = true
                        )
                    }
                    if (lesson.isCompleted) {
                        MetaBadge(
                            icon = Icons.Outlined.CheckCircle,
                            text = strings.completedLabel,
                            isSuccess = true
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaBadge(
    icon: ImageVector?,
    text: String,
    isSuccess: Boolean = false,
    isAccent: Boolean = false
) {
    val bg = when {
        isSuccess -> MaterialTheme.colorScheme.secondaryContainer
        isAccent -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = when {
        isSuccess -> MaterialTheme.colorScheme.onSecondaryContainer
        isAccent -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = fg
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = fg
            )
        }
    }
}
