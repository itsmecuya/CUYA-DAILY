package com.cuya.daily.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cuya.daily.core.model.CategorySummary
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing

@Composable
fun CuyaSectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = categoryVectorIcon(category.iconKey),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(CuyaSpacing.Small)
                            .size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${category.completedLessons}/${category.totalLessons}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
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
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.categoryTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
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
                            MaterialTheme.colorScheme.primary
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
                    MetaBadge(icon = null, text = quizText)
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

@Composable
private fun MetaBadge(
    icon: ImageVector?,
    text: String,
    isSuccess: Boolean = false
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (isSuccess) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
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
                    tint = if (isSuccess) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (isSuccess) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
