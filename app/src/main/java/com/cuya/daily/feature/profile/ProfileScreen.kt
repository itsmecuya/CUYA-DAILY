package com.cuya.daily.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.preferences.UserPreferences
import com.cuya.daily.core.ui.components.AchievementBadgeCard
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaFilterChip
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing

@Composable
fun ProfileScreen(
    viewModel: ProfileAndSettingsViewModel,
    onOpenBookmarks: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScreenContent(
        uiState = uiState,
        onRetry = viewModel::retry,
        onOpenBookmarks = onOpenBookmarks,
        onOpenProgress = onOpenProgress,
        onOpenSettings = onOpenSettings,
        onSetLearnerName = viewModel::setLearnerName,
        onSetDailyGoalMinutes = viewModel::setDailyGoalMinutes,
        modifier = modifier
    )
}

@Composable
internal fun ProfileScreenContent(
    uiState: ProfileSettingsUiState,
    onRetry: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onSetLearnerName: (String) -> Unit = {},
    onSetDailyGoalMinutes: (Int) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current

    when (val state = uiState) {
        ProfileSettingsUiState.Loading -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(CuyaSpacing.Default),
                verticalArrangement = Arrangement.Center
            ) {
                CuyaLoadingState()
            }
        }

        is ProfileSettingsUiState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(CuyaSpacing.Default),
                verticalArrangement = Arrangement.Center
            ) {
                CuyaErrorState(
                    message = state.message,
                    onRetry = onRetry
                )
            }
        }

        is ProfileSettingsUiState.Success -> {
            val prefs = state.preferences
            val displayName = prefs.learnerName.trim().ifEmpty { exp.profileDefaultLearnerName }
            val initials = rememberInitials(displayName)
            val rankTitle = exp.rankTitle(state.learnerRank.level)
            var isEditingName by rememberSaveable { mutableStateOf(false) }
            var nameDraft by rememberSaveable(prefs.learnerName) { mutableStateOf(prefs.learnerName) }

            if (isEditingName) {
                AlertDialog(
                    onDismissRequest = { isEditingName = false },
                    title = { Text(text = exp.profileLearnerNameLabel) },
                    text = {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { nameDraft = it },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            placeholder = { Text(text = exp.profileLearnerNamePlaceholder) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                onSetLearnerName(nameDraft)
                                isEditingName = false
                            }
                        ) {
                            Text(text = exp.profileLearnerNameSave)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { isEditingName = false }) {
                            Text(text = strings.settingsDeleteDialogCancel)
                        }
                    }
                )
            }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(CuyaSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Large)
            ) {
                item(key = "profile_header") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(CuyaSpacing.Large),
                            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.semantics { heading() }
                                    )
                                    Text(
                                        text = exp.progressRankFormat
                                            .replace("%1\$d", state.learnerRank.level.toString())
                                            .replace("%2\$s", rankTitle),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        nameDraft = prefs.learnerName
                                        isEditingName = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = exp.profileLearnerNameLabel,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                            ) {
                                Text(
                                    text = "${strings.profileLocalBadge} • ${
                                        exp.heroDailyTargetFormat.replace("%d", prefs.dailyGoalMinutes.toString())
                                    }",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }

                            Text(
                                text = exp.platformIdentityMotto,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = strings.profileSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                item(key = "daily_goal_picker") {
                    Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                        CuyaSectionHeader(title = exp.profileDailyGoalTitle)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                        ) {
                            UserPreferences.SUPPORTED_DAILY_GOALS.forEach { goal ->
                                CuyaFilterChip(
                                    selected = prefs.dailyGoalMinutes == goal,
                                    label = exp.profileDailyGoalOptionFormat.replace("%d", goal.toString()),
                                    onClick = { onSetDailyGoalMinutes(goal) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                item(key = "profile_stats") {
                    Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                        ) {
                            ProfileStatCard(
                                value = "${state.completedLessonCount}/${state.totalLessonCount}",
                                label = strings.profileCompletedStatLabel,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            ProfileStatCard(
                                value = "${state.streakSummary.currentStreakDays}",
                                label = exp.profileStreakStatLabel,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                        ) {
                            ProfileStatCard(
                                value = state.experimentsCompletedCount.toString(),
                                label = exp.progressExperimentsCountLabel,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            ProfileStatCard(
                                value = state.thinkExercisesCompletedCount.toString(),
                                label = exp.progressThinkCountLabel,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                        ) {
                            ProfileStatCard(
                                value = state.quizzesCompletedCount.toString(),
                                label = exp.profileQuizStatLabel,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            ProfileStatCard(
                                value = state.bookmarkCount.toString(),
                                label = strings.profileBookmarksStatLabel,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }

                if (state.achievements.isNotEmpty()) {
                    item(key = "profile_badges") {
                        Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                            CuyaSectionHeader(
                                title = exp.homeAchievementsTitle,
                                subtitle = exp.homeAchievementsUnlockedFormat
                                    .replace("%1\$d", state.achievements.count { it.isUnlocked }.toString())
                                    .replace("%2\$d", state.achievements.size.toString())
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)) {
                                items(
                                    items = state.achievements,
                                    key = { "prof_badge_${it.id.name}" }
                                ) { milestone ->
                                    AchievementBadgeCard(
                                        milestone = milestone,
                                        compact = true,
                                        modifier = Modifier.width(196.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "profile_actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                        CuyaSectionHeader(title = strings.profileQuickActionsTitle)
                        Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
                        ProfileActionRow(
                            icon = Icons.Outlined.BookmarkBorder,
                            title = strings.profileOpenBookmarks,
                            onClick = onOpenBookmarks
                        )
                        ProfileActionRow(
                            icon = Icons.AutoMirrored.Outlined.TrendingUp,
                            title = strings.profileOpenProgress,
                            onClick = onOpenProgress
                        )
                        ProfileActionRow(
                            icon = Icons.Outlined.Settings,
                            title = strings.profileOpenSettings,
                            onClick = onOpenSettings
                        )
                    }
                }

                item(key = "privacy_guarantee") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ) {
                        Row(
                            modifier = Modifier.padding(CuyaSpacing.Default),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.profilePrivacyGuaranteeTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.profilePrivacyGuaranteeBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = strings.developerCredit,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun rememberInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "CD"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

@Composable
private fun ProfileStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = CuyaSpacing.MinTouchTarget),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = CuyaSpacing.Default,
                vertical = CuyaSpacing.Medium
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
