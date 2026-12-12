package com.cuya.daily.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cuya.daily.core.model.ConceptSection
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.MicroExperimentSpec
import com.cuya.daily.core.model.ThinkExerciseKind
import com.cuya.daily.core.model.ThinkExerciseSpec
import com.cuya.daily.core.model.TopicComparisonSpec
import com.cuya.daily.core.model.VisualDiscoveryHighlight
import com.cuya.daily.core.ui.strings.LocalAppStrings
import com.cuya.daily.core.ui.strings.LocalExperienceStrings
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.core.ui.theme.LocalIsDarkTheme
import com.cuya.daily.core.ui.theme.LocalReaderFontScale
import com.cuya.daily.core.ui.theme.categoryVisualPalette
import com.cuya.daily.core.ui.theme.createEditorialBodyStyle
import com.cuya.daily.core.ui.theme.createEditorialQuoteStyle
import com.cuya.daily.core.ui.theme.pillarVisualPalette

/**
 * Interactive 5-Pillar Growth Strip (DISCOVER, THINK, DECIDE, DO, GROW) for the Home Hub.
 */
@Composable
fun FivePillarsExplorerRow(
    onSelectPillar: (GrowthPillar) -> Unit,
    modifier: Modifier = Modifier
) {
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = CuyaSpacing.Default),
        horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
    ) {
        items(GrowthPillar.entries, key = { it.name }) { pillar ->
            val palette = pillarVisualPalette(pillar, isDark)
            OutlinedCard(
                onClick = { onSelectPillar(pillar) },
                modifier = Modifier
                    .width(172.dp)
                    .testTag("pillar_card_${pillar.name.lowercase()}"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f))
            ) {
                Column(
                    modifier = Modifier.padding(CuyaSpacing.Default),
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                ) {
                    GrowthPillarEmblem(pillar = pillar, size = 38.dp)
                    Text(
                        text = exp.pillarTitle(pillar),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = exp.pillarDescription(pillar),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Interactive Visual Discovery Card with metric visual cue and tap-to-reveal practical move.
 */
@Composable
fun InteractiveVisualDiscoveryCard(
    discovery: VisualDiscoveryHighlight,
    onOpenTopic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val palette = categoryVisualPalette(discovery.categoryId, isDark)
    var revealed by rememberSaveable(discovery.id) { mutableStateOf(false) }

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.34f))
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = palette.container
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = palette.onContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${discovery.badgeLabel} • ${discovery.categoryTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                CategoryVisualEmblem(categoryId = discovery.categoryId, size = 34.dp)
            }

            Text(
                text = discovery.headline,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )

            Text(
                text = discovery.coreInsight,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = palette.container.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CuyaSpacing.Default, vertical = CuyaSpacing.Small),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = discovery.visualCueTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.onContainer
                    )
                    Text(
                        text = discovery.visualCueMetric,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accent
                    )
                }
            }

            Surface(
                onClick = { revealed = !revealed },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("visual_discovery_reveal_toggle"),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(CuyaSpacing.Medium),
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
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
                                text = if (revealed) {
                                    exp.homeVisualDiscoveryTakeawayLabel
                                } else {
                                    discovery.interactiveRevealPrompt
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = if (revealed) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = if (revealed) exp.homeVisualDiscoveryHide else exp.homeVisualDiscoveryTapReveal,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedVisibility(visible = revealed) {
                        Text(
                            text = discovery.practicalTakeaway,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            CuyaSecondaryActionButton(
                text = exp.exploreOpenTopicAction,
                onClick = onOpenTopic,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("visual_discovery_open_topic")
            )
        }
    }
}

/**
 * Interactive Comparison Card contrasting default instinct vs. intentional action.
 */
@Composable
fun TopicComparisonCard(
    comparison: TopicComparisonSpec,
    categoryId: String,
    modifier: Modifier = Modifier
) {
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val palette = categoryVisualPalette(categoryId, isDark)
    var selectedTab by rememberSaveable(comparison.title) { mutableIntStateOf(1) }

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CompareArrows,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exp.exploreComparisonHeader,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent
                    )
                    Text(
                        text = comparison.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
            ) {
                Surface(
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    color = if (selectedTab == 0) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    }
                ) {
                    Text(
                        text = comparison.instinctTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selectedTab == 0) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
                Surface(
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    color = if (selectedTab == 1) {
                        palette.container
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    }
                ) {
                    Text(
                        text = comparison.intentionalTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selectedTab == 1) {
                            palette.onContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = if (selectedTab == 0) {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.36f)
                } else {
                    palette.container.copy(alpha = 0.45f)
                }
            ) {
                Text(
                    text = if (selectedTab == 0) comparison.instinctPoint else comparison.intentionalPoint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(CuyaSpacing.Default)
                )
            }
        }
    }
}

/**
 * Interactive 1->2->3 Concept Node Explorer replacing passive vertical stacks of identical text cards.
 */
@Composable
fun InteractiveConceptExplorer(
    sections: List<ConceptSection>,
    categoryId: String,
    modifier: Modifier = Modifier
) {
    if (sections.isEmpty()) return

    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val fontScale = LocalReaderFontScale.current
    val editorialBody = createEditorialBodyStyle(fontScale)
    val palette = categoryVisualPalette(categoryId, isDark)

    var selectedIndex by rememberSaveable(sections.size, categoryId) { mutableIntStateOf(0) }
    val safeIndex = selectedIndex.coerceIn(0, sections.lastIndex)
    val currentSection = sections[safeIndex]
    var practicalExpanded by rememberSaveable(safeIndex, currentSection.heading) { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
    ) {
        if (sections.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
            ) {
                sections.forEachIndexed { idx, _ ->
                    val active = idx == safeIndex
                    Surface(
                        onClick = { selectedIndex = idx },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("concept_node_$idx"),
                        shape = MaterialTheme.shapes.medium,
                        color = if (active) palette.accent else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (active) palette.accent else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = exp.lessonDiagramStepPrefix.replace("%d", (idx + 1).toString()),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.30f))
        ) {
            Column(
                modifier = Modifier.padding(CuyaSpacing.Large),
                verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
            ) {
                ConceptFlowHeader(
                    stepIndex = safeIndex,
                    totalSteps = sections.size,
                    categoryId = categoryId,
                    heading = currentSection.heading
                )

                Text(
                    text = currentSection.body,
                    style = editorialBody,
                    color = MaterialTheme.colorScheme.onSurface
                )

                currentSection.practicalExample?.takeIf { it.isNotBlank() }?.let { example ->
                    Surface(
                        onClick = { practicalExpanded = !practicalExpanded },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_practical_case_toggle_$safeIndex"),
                        shape = MaterialTheme.shapes.medium,
                        color = palette.container.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f))
                    ) {
                        Column(
                            modifier = Modifier.padding(CuyaSpacing.Medium),
                            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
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
                                        text = if (practicalExpanded) {
                                            strings.lessonPracticalExampleLabel
                                        } else {
                                            exp.lessonInteractiveCheckReveal
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.onContainer
                                    )
                                }
                                Icon(
                                    imageVector = if (practicalExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = if (practicalExpanded) {
                                        exp.lessonInteractiveCheckHide
                                    } else {
                                        exp.lessonInteractiveCheckReveal
                                    },
                                    tint = palette.onContainer
                                )
                            }

                            AnimatedVisibility(visible = practicalExpanded) {
                                Text(
                                    text = example,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive 2-5 minute Micro-Experiment card allowing users to try concepts in real life
 * and persist completion + optional note locally.
 */
@Composable
fun MicroExperimentActionCard(
    experiment: MicroExperimentSpec,
    isCompleted: Boolean,
    savedNote: String,
    onToggleComplete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val palette = pillarVisualPalette(GrowthPillar.DO, isDark)
    var noteDraft by remember(experiment.id, savedNote) { mutableStateOf(savedNote) }

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isCompleted) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isCompleted) 1.5.dp else 1.dp,
            color = if (isCompleted) MaterialTheme.colorScheme.secondary else palette.accent.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = palette.container
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayCircle,
                            contentDescription = null,
                            tint = palette.onContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${exp.pillarDoTitle} • ${strings.formatMinutes(experiment.estimatedMinutes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onContainer
                        )
                    }
                }
                if (isCompleted) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = exp.experimentTriedBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Text(
                text = experiment.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = experiment.context,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.padding(CuyaSpacing.Medium),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = exp.experimentStepsHeader,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    experiment.actionSteps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = experiment.reflectionPrompt,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("experiment_note_${experiment.id}"),
                placeholder = { Text(exp.experimentNotePlaceholder) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            if (isCompleted) {
                CuyaSecondaryActionButton(
                    text = exp.experimentTriedBadge,
                    onClick = { onToggleComplete(noteDraft) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("experiment_toggle_${experiment.id}")
                )
            } else {
                CuyaPrimaryActionButton(
                    text = exp.experimentMarkTriedAction,
                    onClick = { onToggleComplete(noteDraft) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("experiment_toggle_${experiment.id}")
                )
            }
        }
    }
}

/**
 * Interactive Critical Thinking Lab card supporting Verify Claims, Two Perspectives,
 * Logic Trap, and Feynman Explanation formats.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThinkExerciseCard(
    exercise: ThinkExerciseSpec,
    isCompleted: Boolean,
    savedNote: String,
    onToggleComplete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val exp = LocalExperienceStrings.current
    val isDark = LocalIsDarkTheme.current
    val fontScale = LocalReaderFontScale.current
    val quoteStyle = createEditorialQuoteStyle(fontScale)
    val palette = pillarVisualPalette(GrowthPillar.THINK, isDark)

    var selectedOptionIndex by rememberSaveable(exercise.id) { mutableIntStateOf(-1) }
    var feynmanNote by remember(exercise.id, savedNote) { mutableStateOf(savedNote) }
    var insightRevealed by rememberSaveable(exercise.id) { mutableStateOf(false) }

    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isCompleted) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.22f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isCompleted) 1.5.dp else 1.dp,
            color = if (isCompleted) MaterialTheme.colorScheme.secondary else palette.accent.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(CuyaSpacing.Default),
            verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = palette.container
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = when (exercise.kind) {
                                ThinkExerciseKind.VERIFY_CLAIMS -> Icons.Outlined.Science
                                ThinkExerciseKind.TWO_PERSPECTIVES -> Icons.Outlined.CompareArrows
                                ThinkExerciseKind.LOGIC_TRAP -> Icons.Outlined.Psychology
                                ThinkExerciseKind.FEYNMAN_EXPLAIN -> Icons.Outlined.Lightbulb
                            },
                            contentDescription = null,
                            tint = palette.onContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${exp.pillarThinkTitle} • ${strings.formatMinutes(exercise.estimatedMinutes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onContainer
                        )
                    }
                }
                if (isCompleted) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = exp.thinkCompletedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = exercise.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = exercise.context,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = palette.container.copy(alpha = 0.42f)
            ) {
                Text(
                    text = exercise.prompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(CuyaSpacing.Medium)
                )
            }

            if (exercise.kind == ThinkExerciseKind.FEYNMAN_EXPLAIN) {
                OutlinedTextField(
                    value = feynmanNote,
                    onValueChange = { feynmanNote = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("think_feynman_${exercise.id}"),
                    placeholder = { Text(exp.thinkFeynmanPlaceholder) },
                    minLines = 2,
                    maxLines = 4,
                    shape = MaterialTheme.shapes.medium
                )
            } else if (exercise.promptsOrOptions.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(CuyaSpacing.Small),
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Small)
                ) {
                    exercise.promptsOrOptions.forEachIndexed { idx, option ->
                        val picked = selectedOptionIndex == idx
                        Surface(
                            onClick = { selectedOptionIndex = idx },
                            shape = MaterialTheme.shapes.medium,
                            color = if (picked) palette.accent else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (picked) palette.accent else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (picked) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            CuyaSecondaryActionButton(
                text = if (insightRevealed) exp.thinkCheckHideAction else exp.thinkCheckRevealAction,
                onClick = { insightRevealed = !insightRevealed },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("think_reveal_${exercise.id}")
            )

            AnimatedVisibility(visible = insightRevealed) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(CuyaSpacing.Medium),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = exp.thinkIdealInsightLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accent
                        )
                        Text(
                            text = exercise.idealInsight,
                            style = quoteStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            val noteToSave = if (exercise.kind == ThinkExerciseKind.FEYNMAN_EXPLAIN) {
                feynmanNote
            } else {
                exercise.promptsOrOptions.getOrElse(selectedOptionIndex) { "" }
            }

            CuyaPrimaryActionButton(
                text = if (isCompleted) exp.thinkCompletedLabel else exp.thinkMarkDoneAction,
                onClick = { onToggleComplete(noteToSave) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("think_complete_${exercise.id}")
            )
        }
    }
}
