package com.cuya.daily.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.strings.LocalAppStrings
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
    val strings = LocalAppStrings.current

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
                    onRetry = viewModel::retry
                )
            }
        }

        is ProfileSettingsUiState.Success -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(CuyaSpacing.Default),
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Large)
            ) {
                item(key = "profile_header") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(modifier = Modifier.padding(CuyaSpacing.Large)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PersonOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(CuyaSpacing.Medium)
                                            .size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.profileTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = strings.profileLocalBadge,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(CuyaSpacing.Medium))
                            Text(
                                text = strings.profileSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                item(key = "profile_stats") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                    ) {
                        ProfileStatCard(
                            value = state.completedLessonCount.toString(),
                            label = strings.profileCompletedStatLabel,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatCard(
                            value = state.bookmarkCount.toString(),
                            label = strings.profileBookmarksStatLabel,
                            modifier = Modifier.weight(1f)
                        )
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
                            icon = Icons.Outlined.TrendingUp,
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
