package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppStrings
import com.example.i18n.ExperienceStrings
import com.example.i18n.fmt1
import com.example.model.LessonSummary
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.categoryVisualPalette
import com.example.visuals.VisualDiagramArchetype
import com.example.visuals.archetypeForCategory
import com.example.visuals.extractConciseEssence
import com.example.visuals.rememberPrefersReducedMotion
import com.example.visuals.resolveDiagramNodesForLesson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom lightweight Compose Canvas diagram tailored to each of the 6 CUYA life domains.
 * Renders crisply at zero bitmap memory overhead and respects reduced-motion preferences.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopicConceptDiagram(
    categoryId: String,
    title: String,
    nodeLabels: List<String>,
    isIndonesian: Boolean,
    accessibleCalmMode: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(categoryId, extra.isDark)
    val archetype = remember(categoryId) { archetypeForCategory(categoryId) }
    val resolvedNodes = remember(categoryId, nodeLabels, isIndonesian) {
        resolveDiagramNodesForLesson(categoryId, nodeLabels, isIndonesian)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.container.copy(alpha = if (extra.isDark) 0.52f else 0.72f),
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth().testTag("topic_concept_diagram"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 112.dp, height = 78.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    palette.accent.copy(alpha = 0.22f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val secondaryAccent = MaterialTheme.colorScheme.secondary
                    val surfaceRingColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        drawDomainArchetypeGraphic(
                            archetype = archetype,
                            accent = palette.accent,
                            secondary = secondaryAccent,
                            surfaceRing = surfaceRingColor,
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (isIndonesian) "PETA VISUAL KONSEP" else "VISUAL CONCEPT MAP",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (resolvedNodes.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    resolvedNodes.forEachIndexed { idx, label ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.3f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(palette.accent),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        color = Color.White,
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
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
}

/**
 * Compact geometric motif used inside domain collection tiles, home previews, and studio visualizers.
 */
@Composable
fun DomainMotifBadge(
    categoryId: String,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(categoryId, extra.isDark)
    val archetype = remember(categoryId) { archetypeForCategory(categoryId) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        palette.container,
                        palette.accent.copy(alpha = 0.22f),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        val secondaryAccent = MaterialTheme.colorScheme.secondary
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            drawDomainArchetypeGraphic(
                archetype = archetype,
                accent = palette.accent,
                secondary = secondaryAccent,
                surfaceRing = palette.accent.copy(alpha = 0.22f),
            )
        }
    }
}

private fun DrawScope.drawDomainArchetypeGraphic(
    archetype: VisualDiagramArchetype,
    accent: Color,
    secondary: Color,
    surfaceRing: Color,
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val minR = minOf(w, h) * 0.42f

    when (archetype) {
        VisualDiagramArchetype.SHIELD_SIGNAL -> {
            // Radar wave + protective shield hex
            drawCircle(surfaceRing, radius = minR * 0.95f, center = Offset(cx, cy), style = Stroke(width = 2f))
            drawCircle(accent.copy(alpha = 0.35f), radius = minR * 0.62f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
            val shield = Path().apply {
                moveTo(cx, cy - minR * 0.65f)
                lineTo(cx + minR * 0.48f, cy - minR * 0.35f)
                lineTo(cx + minR * 0.40f, cy + minR * 0.25f)
                lineTo(cx, cy + minR * 0.65f)
                lineTo(cx - minR * 0.40f, cy + minR * 0.25f)
                lineTo(cx - minR * 0.48f, cy - minR * 0.35f)
                close()
            }
            drawPath(shield, accent.copy(alpha = 0.22f))
            drawPath(shield, accent, style = Stroke(width = 3f, cap = StrokeCap.Round))
            drawCircle(secondary, radius = 5f, center = Offset(cx, cy))
        }

        VisualDiagramArchetype.DECISION_TREE -> {
            val root = Offset(w * 0.16f, cy)
            val midTop = Offset(w * 0.52f, h * 0.26f)
            val midBot = Offset(w * 0.52f, h * 0.74f)
            val leafTop = Offset(w * 0.86f, h * 0.22f)
            val leafMid = Offset(w * 0.86f, h * 0.52f)
            val leafBot = Offset(w * 0.86f, h * 0.82f)
            drawLine(accent, root, midTop, strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(surfaceRing, root, midBot, strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(accent, midTop, leafTop, strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(secondary, midTop, leafMid, strokeWidth = 2.5f, cap = StrokeCap.Round)
            drawLine(surfaceRing, midBot, leafBot, strokeWidth = 2.5f, cap = StrokeCap.Round)
            drawCircle(accent, radius = 6.5f, center = root)
            drawCircle(accent, radius = 5.5f, center = midTop)
            drawCircle(secondary, radius = 5.5f, center = leafTop)
            drawCircle(surfaceRing.copy(alpha = 0.55f), radius = 5f, center = midBot)
            drawCircle(surfaceRing.copy(alpha = 0.55f), radius = 4.5f, center = leafBot)
        }

        VisualDiagramArchetype.COMPASS_LOOP -> {
            drawArc(
                color = accent,
                startAngle = -140f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(cx - minR * 0.8f, cy - minR * 0.8f),
                size = Size(minR * 1.6f, minR * 1.6f),
                style = Stroke(width = 4f, cap = StrokeCap.Round),
            )
            drawArc(
                color = secondary.copy(alpha = 0.65f),
                startAngle = 120f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = Offset(cx - minR * 0.8f, cy - minR * 0.8f),
                size = Size(minR * 1.6f, minR * 1.6f),
                style = Stroke(width = 3f, cap = StrokeCap.Round),
            )
            val needle = Path().apply {
                moveTo(cx, cy - minR * 0.45f)
                lineTo(cx + minR * 0.22f, cy + minR * 0.08f)
                lineTo(cx, cy + minR * 0.45f)
                lineTo(cx - minR * 0.22f, cy + minR * 0.08f)
                close()
            }
            drawPath(needle, accent.copy(alpha = 0.28f))
            drawPath(needle, accent, style = Stroke(width = 2.5f))
            drawCircle(secondary, radius = 4.5f, center = Offset(cx, cy))
        }

        VisualDiagramArchetype.CASHFLOW_CURVE -> {
            // Bar columns + upward compounding arc
            val barWidths = w * 0.11f
            val heights = listOf(0.28f, 0.44f, 0.64f, 0.84f)
            heights.forEachIndexed { idx, frac ->
                val x = w * (0.14f + idx * 0.2f)
                val barH = h * 0.72f * frac
                drawRoundRect(
                    color = if (idx >= 2) accent else accent.copy(alpha = 0.45f),
                    topLeft = Offset(x, h * 0.86f - barH),
                    size = Size(barWidths, barH),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
            val curve = Path().apply {
                moveTo(w * 0.14f, h * 0.72f)
                quadraticTo(w * 0.52f, h * 0.58f, w * 0.84f, h * 0.16f)
            }
            drawPath(curve, secondary, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            drawCircle(secondary, radius = 5.5f, center = Offset(w * 0.84f, h * 0.16f))
        }

        VisualDiagramArchetype.ORBIT_HYPOTHESIS -> {
            drawCircle(accent, radius = 7f, center = Offset(cx, cy))
            listOf(0.55f, 0.92f).forEachIndexed { idx, scale ->
                drawCircle(
                    color = if (idx == 0) accent.copy(alpha = 0.6f) else secondary.copy(alpha = 0.5f),
                    radius = minR * scale,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.5f),
                )
            }
            listOf(-0.5, 1.3, 3.3).forEachIndexed { idx, angle ->
                val rad = minR * if (idx == 0) 0.55f else 0.92f
                val px = cx + (rad * cos(angle)).toFloat()
                val py = cy + (rad * sin(angle)).toFloat()
                drawCircle(if (idx == 1) secondary else accent, radius = 5.5f, center = Offset(px, py))
            }
        }

        VisualDiagramArchetype.ECOSYSTEM_NODES -> {
            val pts = listOf(
                Offset(cx, h * 0.2f),
                Offset(w * 0.2f, h * 0.72f),
                Offset(w * 0.8f, h * 0.72f),
                Offset(cx, cy + minR * 0.12f),
            )
            for (i in 0..2) {
                drawLine(accent.copy(alpha = 0.45f), pts[i], pts[(i + 1) % 3], strokeWidth = 2.5f)
                drawLine(secondary.copy(alpha = 0.65f), pts[i], pts[3], strokeWidth = 2.5f)
            }
            pts.forEachIndexed { idx, pt ->
                drawCircle(if (idx == 3) secondary else accent, radius = if (idx == 3) 7f else 5.5f, center = pt)
            }
        }
    }
}

/**
 * Compact 1-sentence core visual summary card replacing prose-heavy lesson intros.
 */
@Composable
fun VisualSummaryCard(
    categoryId: String,
    title: String,
    coreSummary: String,
    estimatedMinutes: Int,
    stepsCount: Int,
    strings: AppStrings,
    readerScale: Float,
    isIndonesian: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(categoryId, extra.isDark)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth().testTag("visual_summary_card"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                CategoryVisualEmblem(categoryId, size = 44.dp, iconSize = 22.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = palette.accent, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(fmt1(strings.minutesReadFormat, estimatedMinutes), style = MaterialTheme.typography.labelSmall, color = palette.accent)
                        }
                        if (stepsCount > 0) {
                            Surface(shape = CircleShape, color = palette.container) {
                                Text(
                                    text = if (isIndonesian) "$stepsCount gagasan" else "$stepsCount concepts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
            Surface(shape = RoundedCornerShape(14.dp), color = extra.surfaceTinted, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = extractConciseEssence(coreSummary, 220),
                    fontSize = (14f * readerScale).sp,
                    lineHeight = (20f * readerScale).sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}

/**
 * Interactive step-by-step concept card with default concise essence and optional "Read Deep Dive" reveal.
 */
@Composable
fun InteractiveLearningCard(
    stepNumber: Int,
    heading: String,
    body: String,
    practicalExample: String?,
    categoryId: String,
    readerScale: Float,
    accessibleCalmMode: Boolean,
    strings: AppStrings,
    exp: ExperienceStrings,
    isIndonesian: Boolean,
    initiallyDeepDiveExpanded: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(categoryId, extra.isDark)
    val prefersReducedMotion = rememberPrefersReducedMotion(accessibleCalmMode)
    val essence = remember(body) { extractConciseEssence(body, 148) }
    val hasExtraProse = body.trim().length > essence.length + 12

    var deepDiveExpanded by rememberSaveable(stepNumber, heading) { mutableStateOf(initiallyDeepDiveExpanded) }
    var showExample by rememberSaveable(stepNumber, heading, "example") { mutableStateOf(stepNumber == 1) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth().testTag("interactive_learning_step_$stepNumber"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = palette.container) {
                    Text(
                        text = fmt1(exp.lessonDiagramStepPrefix, stepNumber),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                if (hasExtraProse) {
                    Surface(
                        shape = CircleShape,
                        color = if (deepDiveExpanded) palette.accent else extra.surfaceTinted,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { deepDiveExpanded = !deepDiveExpanded }
                            .testTag("step_deep_dive_toggle_$stepNumber"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = when {
                                    deepDiveExpanded && isIndonesian -> "Ringkas"
                                    deepDiveExpanded -> "Collapse"
                                    isIndonesian -> "Baca Mendalam"
                                    else -> "Read Deep Dive"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (deepDiveExpanded) Color.White else palette.accent,
                            )
                            Icon(
                                imageVector = if (deepDiveExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = if (deepDiveExpanded) Color.White else palette.accent,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            Text(
                text = heading,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Concise core essence always readable cleanly without fatigue
            Text(
                text = if (deepDiveExpanded || !hasExtraProse) body else essence,
                fontSize = (14.5f * readerScale).sp,
                lineHeight = (22f * readerScale).sp,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (!practicalExample.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extra.surfaceTinted,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { showExample = !showExample },
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (showExample) exp.lessonInteractiveCheckHide else exp.lessonInteractiveCheckReveal,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accent,
                                )
                            }
                            Icon(
                                imageVector = if (showExample) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = palette.accent,
                            )
                        }
                        if (prefersReducedMotion) {
                            if (showExample) {
                                Column(modifier = Modifier.padding(top = 8.dp)) {
                                    Text(strings.lessonPracticalExampleLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.height(2.dp))
                                    Text(practicalExample, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        } else {
                            AnimatedVisibility(
                                visible = showExample,
                                enter = fadeIn() + expandVertically(animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy)),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                Column(modifier = Modifier.padding(top = 8.dp)) {
                                    Text(strings.lessonPracticalExampleLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.height(2.dp))
                                    Text(practicalExample, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Visual infographic progression strip showing step flow cleanly without long paragraphs.
 */
@Composable
fun InfographicCard(
    title: String,
    items: List<Pair<String, String>>,
    categoryId: String,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(categoryId, extra.isDark)
    if (items.isEmpty()) return

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = palette.accent)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items.take(3).forEach { (metric, caption) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.container.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(metric, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.accent, maxLines = 1)
                            Text(caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Storytelling Before -> Shift visual framing card.
 */
@Composable
fun StorytellingCard(
    eyebrow: String,
    beforeLabel: String,
    beforeText: String,
    shiftLabel: String,
    shiftText: String,
    categoryId: String,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(categoryId, extra.isDark)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = extra.surfaceTinted,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(eyebrow.uppercase(), style = MaterialTheme.typography.labelSmall, color = palette.accent)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(beforeLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                        Text(beforeText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.container.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(shiftLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = palette.accent)
                        Text(shiftText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

/**
 * Visual topic preview card showcasing 4-stage mastery status dots & domain artwork motif.
 */
@Composable
fun KnowledgePreviewCard(
    lesson: LessonSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCuyaColors.current
    val palette = categoryVisualPalette(lesson.categoryId, extra.isDark)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DomainMotifBadge(categoryId = lesson.categoryId, modifier = Modifier.size(54.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(lesson.categoryTitle, style = MaterialTheme.typography.labelSmall, color = palette.accent, maxLines = 1)
                Text(lesson.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(extractConciseEssence(lesson.summaryIntro, 80), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = lesson.title, tint = palette.accent, modifier = Modifier.size(18.dp))
        }
    }
}

/**
 * Reusable visual comparison strip showing two values side-by-side with clear proportional bars.
 */
@Composable
fun ComparisonVisualCard(
    title: String,
    leftLabel: String,
    leftRatio: Float,
    leftValueText: String,
    rightLabel: String,
    rightRatio: Float,
    rightValueText: String,
    accessibleCalmMode: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val prefersReduced = rememberPrefersReducedMotion(accessibleCalmMode)
    val leftTarget = leftRatio.coerceIn(0f, 1f)
    val rightTarget = rightRatio.coerceIn(0f, 1f)
    val leftAnim by animateFloatAsState(
        targetValue = leftTarget,
        animationSpec = if (prefersReduced) spring(stiffness = Spring.StiffnessHigh) else spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "comp_left",
    )
    val rightAnim by animateFloatAsState(
        targetValue = rightTarget,
        animationSpec = if (prefersReduced) spring(stiffness = Spring.StiffnessHigh) else spring(dampingRatio = Spring.DampingRatioNoBouncy),
        label = "comp_right",
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LocalCuyaColors.current.surfaceTinted,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(leftLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(leftValueText, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                LinearProgressIndicator(
                    progress = { if (prefersReduced) leftTarget else leftAnim },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(rightLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(rightValueText, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
                LinearProgressIndicator(
                    progress = { if (prefersReduced) rightTarget else rightAnim },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }
    }
}

@Composable
fun ActionInsightCard(
    eyebrow: String,
    insight: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { onAction() },
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(eyebrow.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(insight, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                Text(actionLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = actionLabel, tint = MaterialTheme.colorScheme.primary)
        }
    }
}
