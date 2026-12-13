package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.computeAchievements
import com.example.domain.computeRank
import com.example.domain.computeStreakSummary
import com.example.domain.mergeActivityTimestamps
import com.example.i18n.fmt1
import com.example.i18n.fmt2
import com.example.i18n.rankTitle
import com.example.model.GrowthPillar
import com.example.model.PrefLimits
import com.example.ui.CuyaUiState
import com.example.ui.components.AchievementBadgeCard
import com.example.ui.components.CategoryVisualEmblem
import com.example.ui.components.CuyaSectionHeader
import com.example.ui.components.DeveloperProfileCompactCard
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.categoryVisualPalette

import com.example.expansion.ExpansionLabId
import com.example.model.AppLanguage

@Composable
fun ProfileScreen(
    state: CuyaUiState,
    onSetLearnerName: (String) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onToggleFocusCategory: (String) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowNotice: (String) -> Unit,
    onOpenExpansionHub: () -> Unit = {},
    onOpenExpansionLab: (ExpansionLabId) -> Unit = {},
    onOpenDeveloperProfile: () -> Unit = {},
) {
    val strings = state.strings
    val exp = state.exp
    val prefs = state.preferences
    val extra = LocalCuyaColors.current

    var nameDraft by rememberSaveable(prefs.learnerName) { mutableStateOf(prefs.learnerName) }

    val mergedTimestamps = remember(state.activityTimestamps, prefs.growthActionLogs) {
        mergeActivityTimestamps(state.activityTimestamps, prefs.growthActionLogs)
    }
    val streak = remember(mergedTimestamps, prefs.language) {
        computeStreakSummary(mergedTimestamps, prefs.language)
    }
    val achievements = remember(state.lessons, streak) { computeAchievements(state.lessons, streak) }
    val rank = remember(state.completedLessonCount, state.lessons.size) {
        computeRank(state.completedLessonCount, state.lessons.size)
    }

    val quizDoneCount = state.lessons.count { it.bestQuizScore != null }
    val experimentsDoneCount = prefs.growthActionLogs.count { it.pillar == GrowthPillar.DO }
    val thinkDoneCount = prefs.growthActionLogs.count { it.pillar == GrowthPillar.THINK }

    val displayName = prefs.learnerName.trim().ifEmpty { exp.profileDefaultLearnerName }
    val initials = remember(displayName) {
        val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.isNotEmpty() -> parts[0].take(2).uppercase()
            else -> "CD"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column {
            Text(strings.profileTitle, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(strings.profileSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Identity Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(extra.heroBrush),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(initials, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(fmt2(exp.progressRankFormat, rank.level, rankTitle(exp, rank.level)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(displayName, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text(strings.profileLocalBadge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                Text(
                    text = "“${exp.platformIdentityMotto}”",
                    fontFamily = LoraFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Text(exp.profileLearnerNameLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { if (it.length <= 28) nameDraft = it },
                        placeholder = { Text(exp.profileLearnerNamePlaceholder) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            onSetLearnerName(nameDraft)
                            onShowNotice("${exp.profileLearnerNameSave}: ${nameDraft.trim().ifEmpty { exp.profileDefaultLearnerName }}")
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(exp.profileLearnerNameSave)
                    }
                }

                Text(exp.profileDailyGoalTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrefLimits.SUPPORTED_DAILY_GOALS.forEach { mins ->
                        val active = prefs.dailyGoalMinutes == mins
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else extra.surfaceTinted,
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { onSetDailyGoal(mins) },
                        ) {
                            Box(modifier = Modifier.heightIn(min = 48.dp).padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    fmt1(exp.profileDailyGoalOptionFormat, mins),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Focus Areas (Max 3)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CuyaSectionHeader(
                    title = exp.profileFocusAreasTitle,
                    subtitle = exp.profileFocusAreasSubtitle,
                    trailing = {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                "${prefs.focusCategoryIds.size}/3",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    },
                )
                state.categories.forEach { cat ->
                    val selected = cat.id in prefs.focusCategoryIds
                    val palette = categoryVisualPalette(cat.id, extra.isDark)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) palette.container.copy(alpha = 0.55f) else extra.surfaceTinted,
                        border = BorderStroke(1.dp, if (selected) palette.accent else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { onToggleFocusCategory(cat.id) },
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                CategoryVisualEmblem(cat.id, size = 34.dp, iconSize = 17.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cat.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${cat.completedLessons}/${cat.totalLessons} ${strings.completedLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) palette.accent else Color.Transparent)
                                    .then(
                                        if (!selected) Modifier.background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        // 6 Stat Cards (2 rows x 3 cols)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileStatTile(Icons.Rounded.CheckCircle, MaterialTheme.colorScheme.primary, "${state.completedLessonCount}", strings.profileCompletedStatLabel, Modifier.weight(1f))
                ProfileStatTile(Icons.Outlined.LocalFireDepartment, MaterialTheme.colorScheme.tertiary, "${streak.currentStreakDays}", exp.profileStreakStatLabel, Modifier.weight(1f))
                ProfileStatTile(Icons.Outlined.Science, MaterialTheme.colorScheme.secondary, "$experimentsDoneCount", exp.progressExperimentsCountLabel, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileStatTile(Icons.Outlined.Lightbulb, MaterialTheme.colorScheme.primary, "$thinkDoneCount", exp.progressThinkCountLabel, Modifier.weight(1f))
                ProfileStatTile(Icons.AutoMirrored.Outlined.HelpOutline, MaterialTheme.colorScheme.secondary, "$quizDoneCount", exp.profileQuizStatLabel, Modifier.weight(1f))
                ProfileStatTile(Icons.Outlined.BookmarkBorder, MaterialTheme.colorScheme.primary, "${state.bookmarkCount}", strings.profileBookmarksStatLabel, Modifier.weight(1f))
            }
        }

        // Achievements
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CuyaSectionHeader(title = exp.homeAchievementsTitle)
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                achievements.forEach { AchievementBadgeCard(it, exp) }
            }
        }

        // Quick Actions
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val isId = prefs.language == AppLanguage.ID
            CuyaSectionHeader(title = strings.profileQuickActionsTitle)
            QuickLinkCard(
                Icons.Outlined.Lightbulb,
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.primary,
                if (isId) "Studio & Lab Ekspansi CUYA (38 Lab)" else "CUYA Expansion Studios (38 Labs)",
                onOpenExpansionHub,
            )
            QuickLinkCard(
                Icons.Outlined.Science,
                MaterialTheme.colorScheme.secondaryContainer,
                MaterialTheme.colorScheme.secondary,
                if (isId) "Vault Pengetahuan Pribadi" else "Personal Knowledge Vault",
                { onOpenExpansionLab(ExpansionLabId.PERSONAL_KNOWLEDGE_VAULT) },
            )
            QuickLinkCard(
                Icons.Outlined.Shield,
                MaterialTheme.colorScheme.tertiaryContainer,
                MaterialTheme.colorScheme.tertiary,
                if (isId) "Aksesibilitas & Mode Tenang" else "Accessibility & Calm Mode",
                { onOpenExpansionLab(ExpansionLabId.ACCESSIBILITY_INCLUSIVE_LEARNING) },
            )
            QuickLinkCard(Icons.Outlined.BookmarkBorder, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, strings.profileOpenBookmarks, onOpenBookmarks)
            QuickLinkCard(Icons.AutoMirrored.Outlined.TrendingUp, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary, strings.profileOpenProgress, onOpenProgress)
            QuickLinkCard(Icons.Outlined.Settings, MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.tertiary, strings.profileOpenSettings, onOpenSettings)
        }

        DeveloperProfileCompactCard(
            isIndonesian = prefs.language == AppLanguage.ID,
            onOpenDeveloperProfile = onOpenDeveloperProfile,
        )

        // Privacy Guarantee
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = extra.surfaceTinted,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.profilePrivacyGuaranteeTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                }
                Text(strings.profilePrivacyGuaranteeBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(strings.developerCredit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ProfileStatTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickLinkCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    container: Color,
    tint: Color,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { onClick() },
    ) {
        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(container), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
                }
                Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}
