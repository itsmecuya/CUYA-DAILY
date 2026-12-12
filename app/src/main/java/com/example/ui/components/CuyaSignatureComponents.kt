package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AdventureStep
import com.example.domain.CrossDomainInsight
import com.example.domain.InsightDataSufficiency
import com.example.domain.MindMapNode
import com.example.domain.PersonalInsight
import com.example.i18n.ExperienceStrings
import com.example.i18n.pillarTitle
import com.example.model.AppLanguage
import com.example.model.GrowthPillar
import com.example.model.LessonStage
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.categoryVisualPalette
import com.example.ui.theme.pillarVisualPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CuyaMindMapCard(
    nodes: List<MindMapNode>,
    language: AppLanguage,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
    onOpenFullMap: (() -> Unit)? = null,
    openFullMapLabel: String? = null,
    crossDomainSubtitle: String? = null,
) {
    val isId = language == AppLanguage.ID
    val extra = LocalCuyaColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val nodeColors = nodes.map { categoryVisualPalette(it.categoryId, extra.isDark).accent }
    val exploredCount = nodes.count { it.isExplored }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Hub,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isId) "CUYA Mind Map" else "CUYA Mind Map",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = crossDomainSubtitle ?: if (isId) {
                                "$exploredCount/${nodes.size} bidang kehidupan mulai terhubung"
                            } else {
                                "$exploredCount/${nodes.size} life areas connected from your activity"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (onOpenFullMap != null && !openFullMapLabel.isNullOrBlank()) {
                    androidx.compose.material3.TextButton(
                        onClick = onOpenFullMap,
                        modifier = Modifier.testTag("mindmap_open_full_button"),
                    ) {
                        Text(openFullMapLabel, style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            // Lightweight interactive radial canvas
            val mapDesc = if (isId) {
                "Peta pengetahuan CUYA: $exploredCount dari ${nodes.size} bidang kehidupan mulai terhubung."
            } else {
                "CUYA knowledge map: $exploredCount of ${nodes.size} life areas explored."
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(extra.surfaceTinted)
                    .semantics { contentDescription = mapDesc },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radiusX = (size.width * 0.34f).coerceAtMost(150.dp.toPx())
                    val radiusY = (size.height * 0.35f).coerceAtMost(68.dp.toPx())
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

                    val positions = nodes.indices.map { i ->
                        val angle = (-PI / 2.0) + (2.0 * PI * i / nodes.size.coerceAtLeast(1))
                        Offset(
                            x = center.x + (cos(angle) * radiusX).toFloat(),
                            y = center.y + (sin(angle) * radiusY).toFloat(),
                        )
                    }

                    // Draw connections from center core to each real category node
                    nodes.forEachIndexed { idx, node ->
                        val end = positions[idx]
                        val accent = nodeColors.getOrElse(idx) { primaryColor }
                        drawLine(
                            color = if (node.isExplored) accent.copy(alpha = 0.85f) else outlineColor,
                            start = center,
                            end = end,
                            strokeWidth = if (node.isExplored) 5f else 3f,
                            cap = StrokeCap.Round,
                            pathEffect = if (node.isExplored) null else dashEffect,
                        )
                    }

                    // Draw subtle ring connecting adjacent explored nodes
                    for (i in nodes.indices) {
                        val next = (i + 1) % nodes.size
                        if (nodes[i].isExplored && nodes[next].isExplored) {
                            drawLine(
                                color = primaryColor.copy(alpha = 0.28f),
                                start = positions[i],
                                end = positions[next],
                                strokeWidth = 2.5f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }

                    // Draw category nodes
                    nodes.forEachIndexed { idx, node ->
                        val pos = positions[idx]
                        val accent = nodeColors.getOrElse(idx) { primaryColor }
                        val outerR = if (node.isExplored) 16.dp.toPx() else 12.dp.toPx()
                        drawCircle(
                            color = if (node.isExplored) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.55f),
                            radius = outerR,
                            center = pos,
                        )
                        drawCircle(
                            color = if (node.isExplored) accent else outlineColor,
                            radius = (8.dp.toPx() + (node.masteryRatio * 5.dp.toPx())),
                            center = pos,
                        )
                    }

                    // Center CUYA core node
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.18f),
                        radius = 26.dp.toPx(),
                        center = center,
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 16.dp.toPx(),
                        center = center,
                    )
                }

                Text(
                    text = "CUYA",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }

            // Accessible clickable chips for each life area
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                nodes.forEach { node ->
                    val palette = categoryVisualPalette(node.categoryId, extra.isDark)
                    Surface(
                        shape = CircleShape,
                        color = if (node.isExplored) palette.container else extra.surfaceTinted,
                        border = BorderStroke(
                            1.dp,
                            if (node.isExplored) palette.accent.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .clickable { onSelectCategory(node.categoryId) }
                            .testTag("mindmap_node_${node.categoryId}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (node.isExplored) palette.accent else MaterialTheme.colorScheme.outline),
                            )
                            Text(
                                text = "${node.title} (${node.completedLessons}/${node.totalLessons})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (node.isExplored) palette.onContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalIntelligenceCard(
    insights: List<PersonalInsight>,
    language: AppLanguage,
    onOpenCategory: (String) -> Unit,
    onOpenLesson: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val isId = language == AppLanguage.ID
    val extra = LocalCuyaColors.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column {
                    Text(
                        text = if (isId) "Analisis Aktivitas & Insight" else "Personal Insights",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isId) {
                            "Berbasis aturan lokal — hanya dari aktivitas di perangkat ini"
                        } else {
                            "Rule-based local analysis — derived only from on-device activity"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            insights.forEach { insight ->
                val hasAction = (insight.targetLessonId != null && onOpenLesson != null) || insight.targetCategoryId != null
                val sufficiencyLabel = when (insight.dataSufficiency) {
                    InsightDataSufficiency.GOOD -> if (isId) "Data cukup" else "Sufficient data"
                    InsightDataSufficiency.LOW -> if (isId) "Data terbatas" else "Limited data"
                    InsightDataSufficiency.INSUFFICIENT -> if (isId) "Data belum cukup" else "Insufficient data"
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extra.surfaceTinted,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (hasAction) {
                                Modifier.clickable {
                                    val lessonId = insight.targetLessonId
                                    if (lessonId != null && onOpenLesson != null) {
                                        onOpenLesson(lessonId)
                                    } else if (insight.targetCategoryId != null) {
                                        onOpenCategory(insight.targetCategoryId)
                                    }
                                }
                            } else {
                                Modifier
                            }
                        ),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = insight.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            if (hasAction) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = insight.actionLabel,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Text(
                            text = insight.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 2.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = insight.reason,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (insight.timeframeLabel.isNotBlank() || insight.actionLabel != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = buildString {
                                        if (insight.timeframeLabel.isNotBlank()) append(insight.timeframeLabel)
                                        if (insight.timeframeLabel.isNotBlank()) append(" • ")
                                        append(sufficiencyLabel)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (insight.actionLabel != null && hasAction) {
                                    Text(
                                        text = insight.actionLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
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
fun CrossDomainInsightsCard(
    insights: List<CrossDomainInsight>,
    exp: ExperienceStrings,
    language: AppLanguage,
    onOpenLesson: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenKnowledgeMap: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (insights.isEmpty()) return
    val isId = language == AppLanguage.ID
    val extra = LocalCuyaColors.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("progress_cross_domain_insights_card"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.Hub,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exp.crossDomain.progressCrossDomainInsightsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = exp.crossDomain.progressCrossDomainInsightsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            insights.forEach { insight ->
                val sufficiencyLabel = when (insight.dataSufficiency) {
                    InsightDataSufficiency.GOOD -> if (isId) "Data cukup" else "Sufficient data"
                    InsightDataSufficiency.LOW -> if (isId) "Data terbatas" else "Limited data"
                    InsightDataSufficiency.INSUFFICIENT -> if (isId) "Data belum cukup" else "Insufficient data"
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extra.surfaceTinted,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            when {
                                insight.opensKnowledgeMap -> onOpenKnowledgeMap(insight.targetLessonId)
                                insight.targetLessonId != null -> onOpenLesson(insight.targetLessonId)
                                insight.targetCategoryId != null -> onOpenCategory(insight.targetCategoryId)
                            }
                        },
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = insight.claim,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = insight.actionLabel,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = insight.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = insight.localEvidence,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${insight.timeframeLabel} • $sufficiencyLabel",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Text(
                                text = insight.actionLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SevenDayAdventureCard(
    steps: List<AdventureStep>,
    exp: ExperienceStrings,
    language: AppLanguage,
    onOpenLesson: (String, LessonStage) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (steps.isEmpty()) return
    val isId = language == AppLanguage.ID
    val extra = LocalCuyaColors.current
    val doneCount = steps.count { it.isCompleted }
    val progress = doneCount.toFloat() / steps.size.coerceAtLeast(1)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.tertiaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column {
                        Text(
                            text = if (isId) "CUYA Adventure • 7 Langkah" else "CUYA Adventure • 7 Steps",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (isId) {
                                "Opsional, tanpa penalti jeda — maju sesuai ritme Anda"
                            } else {
                                "Optional, zero break penalties — move at your own pace"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = "$doneCount/${steps.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                steps.forEach { step ->
                    val palette = pillarVisualPalette(step.pillar, extra.isDark)
                    val targetStage = when (step.pillar) {
                        GrowthPillar.DISCOVER -> LessonStage.LEARN
                        GrowthPillar.THINK -> LessonStage.QUIZ
                        GrowthPillar.DECIDE -> LessonStage.DECISION_LAB
                        GrowthPillar.DO -> LessonStage.LEARN
                        GrowthPillar.GROW -> LessonStage.REFLECT
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (step.isCompleted) palette.container.copy(alpha = 0.55f) else extra.surfaceTinted,
                        border = BorderStroke(
                            1.dp,
                            if (step.isCompleted) palette.accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenLesson(step.lessonId, targetStage) }
                            .testTag("adventure_step_${step.dayNumber}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (step.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (step.isCompleted) palette.accent else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${if (isId) "Hari" else "Day"} ${step.dayNumber} • ${pillarTitle(exp, step.pillar)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent,
                                )
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = step.objective,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
