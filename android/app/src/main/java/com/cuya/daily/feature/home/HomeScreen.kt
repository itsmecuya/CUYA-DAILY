package com.cuya.daily.feature.home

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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuya.daily.core.ui.components.CuyaCategoryCard
import com.cuya.daily.core.ui.components.CuyaEmptyState
import com.cuya.daily.core.ui.components.CuyaErrorState
import com.cuya.daily.core.ui.components.CuyaLessonCard
import com.cuya.daily.core.ui.components.CuyaLoadingState
import com.cuya.daily.core.ui.components.CuyaOfflineBanner
import com.cuya.daily.core.ui.components.CuyaPrimaryActionButton
import com.cuya.daily.core.ui.components.CuyaProgressHeroCard
import com.cuya.daily.core.ui.components.CuyaSectionHeader
import com.cuya.daily.core.ui.components.CuyaTonalActionButton
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenLesson: (String) -> Unit,
    onOpenDecisionLab: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenLearn: () -> Unit,
    onOpenChallenge: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current

    when (val state = uiState) {
        HomeUiState.Loading -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(CuyaSpacing.Default),
                verticalArrangement = Arrangement.Center
            ) {
                CuyaLoadingState()
            }
        }

        HomeUiState.Empty -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(CuyaSpacing.Default),
                verticalArrangement = Arrangement.Center
            ) {
                CuyaEmptyState(
                    title = strings.learnEmptyCatalogTitle,
                    subtitle = strings.learnEmptyCatalogSubtitle,
                    actionLabel = strings.retryLabel,
                    onAction = viewModel::retry
                )
            }
        }

        is HomeUiState.Error -> {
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

        is HomeUiState.Success -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = CuyaSpacing.Default,
                    vertical = CuyaSpacing.Default
                ),
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Large)
            ) {
                item(key = "header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.homeGreetingTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.homeGreetingSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onOpenBookmarks,
                            modifier = Modifier.sizeIn(
                                minWidth = CuyaSpacing.MinTouchTarget,
                                minHeight = CuyaSpacing.MinTouchTarget
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkBorder,
                                contentDescription = strings.homeBookmarksCd,
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.sizeIn(
                                minWidth = CuyaSpacing.MinTouchTarget,
                                minHeight = CuyaSpacing.MinTouchTarget
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = strings.homeSettingsCd,
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                if (state.isOfflineCoreActive) {
                    item(key = "offline_banner") {
                        CuyaOfflineBanner()
                    }
                }

                item(key = "progress_hero") {
                    CuyaProgressHeroCard(
                        title = strings.homeProgressOverviewTitle,
                        subtitle = strings.tagline,
                        progressRatio = state.overallProgressRatio,
                        progressSummaryLabel = "${
                            strings.formatProgressSummary(
                                state.completedLessonCount,
                                state.totalLessonCount
                            )
                        } • ${strings.formatBookmarksCount(state.bookmarkCount)}"
                    )
                }

                item(key = "recommended_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)) {
                        CuyaSectionHeader(title = strings.homeRecommendedTitle)
                        CuyaLessonCard(
                            lesson = state.recommendedLesson,
                            onOpenLesson = { onOpenLesson(state.recommendedLesson.id) },
                            onToggleBookmark = { viewModel.toggleBookmark(state.recommendedLesson.id) }
                        )
                        CuyaPrimaryActionButton(
                            text = if (state.recommendedLesson.isCompleted) {
                                strings.homeContinueLessonAction
                            } else {
                                strings.homeStartLessonAction
                            },
                            onClick = { onOpenLesson(state.recommendedLesson.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                state.decisionLabSpotlight?.let { spotlight ->
                    item(key = "decision_spotlight") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(CuyaSpacing.Default)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Psychology,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier
                                                .padding(CuyaSpacing.Small)
                                                .size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(CuyaSpacing.Medium))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.homeDecisionSpotlightTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = spotlight.categoryTitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(CuyaSpacing.Small))
                                Text(
                                    text = spotlight.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
                                Text(
                                    text = strings.homeDecisionSpotlightSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(CuyaSpacing.Medium))
                                CuyaTonalActionButton(
                                    text = strings.homeOpenDecisionLabAction,
                                    onClick = { onOpenDecisionLab(spotlight.id) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                item(key = "quick_nav") {
                    Column(verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)) {
                        CuyaSectionHeader(title = strings.homeQuickNavTitle)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                        ) {
                            QuickNavButton(
                                icon = Icons.Outlined.MenuBook,
                                label = strings.homeBrowseCatalogAction,
                                onClick = onOpenLearn,
                                modifier = Modifier.weight(1f)
                            )
                            QuickNavButton(
                                icon = Icons.Outlined.Quiz,
                                label = strings.homeOpenChallengesAction,
                                onClick = onOpenChallenge,
                                modifier = Modifier.weight(1f)
                            )
                            QuickNavButton(
                                icon = Icons.Outlined.BookmarkBorder,
                                label = strings.homeSavedBookmarksAction,
                                onClick = onOpenBookmarks,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item(key = "categories_header") {
                    CuyaSectionHeader(
                        title = strings.homeCategoriesTitle,
                        subtitle = strings.learningPrinciple
                    )
                }

                items(
                    items = state.categories,
                    key = { it.id }
                ) { category ->
                    CuyaCategoryCard(
                        category = category,
                        onClick = { onOpenCategory(category.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickNavButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 64.dp),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = CuyaSpacing.Small, vertical = CuyaSpacing.Small)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
