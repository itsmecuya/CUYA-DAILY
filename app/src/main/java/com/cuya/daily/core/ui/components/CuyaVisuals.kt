package com.cuya.daily.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.HeatmapDayCell
import com.cuya.daily.core.model.LearningCategoryId
import com.cuya.daily.core.ui.theme.CuyaSpacing
import com.cuya.daily.core.ui.theme.LocalIsDarkTheme
import com.cuya.daily.core.ui.theme.LocalPrefersReducedMotion
import com.cuya.daily.core.ui.theme.OceanBluePalette
import com.cuya.daily.core.ui.theme.categoryVisualPalette
import com.cuya.daily.core.ui.theme.pillarVisualPalette

@Composable
fun AnimatedProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    strokeWidth: Dp = 7.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    indicatorColor: Color = MaterialTheme.colorScheme.primary,
    centerContent: @Composable BoxScope.() -> Unit = {}
) {
    val target = progress.coerceIn(0f, 1f)
    val reducedMotion = LocalPrefersReducedMotion.current
    val animatedProgress by animateFloatAsState(
        targetValue = target,
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "progress_ring"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = indicatorColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

/**
 * Custom Canvas emblem unique to each of the 6 CUYA DAILY knowledge pillars.
 * Zero bitmap overhead, sharp on Android 6.0 through 17.
 */
@Composable
fun CategoryVisualEmblem(
    categoryId: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val isDark = LocalIsDarkTheme.current
    val palette = categoryVisualPalette(categoryId, isDark)

    Surface(
        modifier = modifier.size(size),
        shape = MaterialTheme.shapes.medium,
        color = palette.container
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val stroke = Stroke(width = (w * 0.085f).coerceAtLeast(2f), cap = StrokeCap.Round)
            val accent = palette.accent

            when (categoryId) {
                LearningCategoryId.DIGITAL_INTELLIGENCE.slug -> {
                    // Concentric verification radar + core check node
                    drawCircle(accent.copy(alpha = 0.28f), radius = w * 0.44f, style = stroke)
                    drawCircle(accent.copy(alpha = 0.65f), radius = w * 0.27f, style = stroke)
                    drawCircle(accent, radius = w * 0.12f)
                    drawLine(
                        color = accent,
                        start = Offset(cx, cy),
                        end = Offset(cx + w * 0.34f, cy - h * 0.28f),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                }

                LearningCategoryId.THINKING_DECISION_MAKING.slug -> {
                    // Branching decision fork nodes
                    val base = Offset(w * 0.16f, cy)
                    val mid = Offset(w * 0.45f, cy)
                    val topEnd = Offset(w * 0.84f, h * 0.22f)
                    val bottomEnd = Offset(w * 0.84f, h * 0.78f)
                    drawLine(accent, base, mid, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawLine(accent, mid, topEnd, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawLine(accent.copy(alpha = 0.55f), mid, bottomEnd, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawCircle(accent, radius = w * 0.09f, center = base)
                    drawCircle(accent, radius = w * 0.11f, center = topEnd)
                    drawCircle(accent.copy(alpha = 0.55f), radius = w * 0.09f, center = bottomEnd)
                }

                LearningCategoryId.LIFE_PERSONAL_DEVELOPMENT.slug -> {
                    // Rising serene horizon arcs
                    drawArc(
                        color = accent.copy(alpha = 0.35f),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.08f, h * 0.26f),
                        size = Size(w * 0.84f, h * 0.84f),
                        style = stroke
                    )
                    drawArc(
                        color = accent.copy(alpha = 0.7f),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(w * 0.23f, h * 0.41f),
                        size = Size(w * 0.54f, h * 0.54f),
                        style = stroke
                    )
                    drawCircle(accent, radius = w * 0.12f, center = Offset(cx, h * 0.24f))
                }

                LearningCategoryId.MONEY_ENTREPRENEURSHIP.slug -> {
                    // Ascending stepped growth bars + spark dot
                    val barWidth = w * 0.20f
                    val gap = w * 0.10f
                    drawRoundRect(
                        color = accent.copy(alpha = 0.42f),
                        topLeft = Offset(w * 0.10f, h * 0.58f),
                        size = Size(barWidth, h * 0.34f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = accent.copy(alpha = 0.70f),
                        topLeft = Offset(w * 0.10f + barWidth + gap, h * 0.38f),
                        size = Size(barWidth, h * 0.54f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(w * 0.10f + (barWidth + gap) * 2f, h * 0.16f),
                        size = Size(barWidth, h * 0.76f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }

                LearningCategoryId.SCIENCE_TECHNOLOGY.slug -> {
                    // Orbital ellipses + nucleus
                    rotate(degrees = 32f, pivot = Offset(cx, cy)) {
                        drawOval(
                            color = accent.copy(alpha = 0.75f),
                            topLeft = Offset(w * 0.06f, h * 0.30f),
                            size = Size(w * 0.88f, h * 0.40f),
                            style = stroke
                        )
                    }
                    rotate(degrees = -32f, pivot = Offset(cx, cy)) {
                        drawOval(
                            color = accent.copy(alpha = 0.45f),
                            topLeft = Offset(w * 0.06f, h * 0.30f),
                            size = Size(w * 0.88f, h * 0.40f),
                            style = stroke
                        )
                    }
                    drawCircle(accent, radius = w * 0.12f, center = Offset(cx, cy))
                }

                else -> {
                    // Globe parallels & meridian
                    drawCircle(accent, radius = w * 0.42f, style = stroke)
                    drawOval(
                        color = accent.copy(alpha = 0.65f),
                        topLeft = Offset(cx - w * 0.20f, cy - h * 0.42f),
                        size = Size(w * 0.40f, h * 0.84f),
                        style = stroke
                    )
                    drawLine(
                        color = accent.copy(alpha = 0.65f),
                        start = Offset(cx - w * 0.40f, cy),
                        end = Offset(cx + w * 0.40f, cy),
                        strokeWidth = stroke.width * 0.85f
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingHeroIllustration(
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = if (isDark) OceanBluePalette.AmberLight else OceanBluePalette.AmberTertiary

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft layered wave horizon at bottom
            val wavePath = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.25f, h * 0.52f, w * 0.55f, h * 0.92f, w, h * 0.60f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(wavePath, color = primary.copy(alpha = 0.16f))

            val innerWave = Path().apply {
                moveTo(0f, h * 0.82f)
                cubicTo(w * 0.35f, h * 0.65f, w * 0.70f, h * 0.96f, w, h * 0.74f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(innerWave, color = secondary.copy(alpha = 0.18f))

            // Ascending constellation of 4 learning stages (Concept -> Quiz -> Decision -> Reflect)
            val nodes = listOf(
                Offset(w * 0.18f, h * 0.54f),
                Offset(w * 0.39f, h * 0.38f),
                Offset(w * 0.62f, h * 0.48f),
                Offset(w * 0.82f, h * 0.26f)
            )
            for (i in 0 until nodes.lastIndex) {
                drawLine(
                    color = primary.copy(alpha = 0.45f),
                    start = nodes[i],
                    end = nodes[i + 1],
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            nodes.forEachIndexed { index, pt ->
                val nodeColor = when (index) {
                    0 -> primary
                    1 -> secondary
                    2 -> tertiary
                    else -> primary
                }
                drawCircle(
                    color = nodeColor.copy(alpha = 0.22f),
                    radius = if (index == nodes.lastIndex) 18.dp.toPx() else 13.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = nodeColor,
                    radius = if (index == nodes.lastIndex) 8.dp.toPx() else 6.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}

enum class EmptyVisualKind {
    SEARCH,
    BOOKMARKS,
    HISTORY,
    CHALLENGES
}

@Composable
fun EmptyStateIllustration(
    kind: EmptyVisualKind,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Canvas(modifier = modifier.size(72.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)

        drawCircle(color = primary.copy(alpha = 0.12f), radius = w * 0.46f)
        when (kind) {
            EmptyVisualKind.SEARCH -> {
                drawCircle(
                    color = primary,
                    radius = w * 0.22f,
                    center = Offset(w * 0.43f, h * 0.43f),
                    style = stroke
                )
                drawLine(
                    color = secondary,
                    start = Offset(w * 0.59f, h * 0.59f),
                    end = Offset(w * 0.76f, h * 0.76f),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            EmptyVisualKind.BOOKMARKS -> {
                val path = Path().apply {
                    moveTo(w * 0.34f, h * 0.24f)
                    lineTo(w * 0.66f, h * 0.24f)
                    lineTo(w * 0.66f, h * 0.76f)
                    lineTo(cx, h * 0.62f)
                    lineTo(w * 0.34f, h * 0.76f)
                    close()
                }
                drawPath(path, color = primary, style = stroke)
            }
            EmptyVisualKind.HISTORY -> {
                drawArc(
                    color = primary,
                    startAngle = -60f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.24f),
                    size = Size(w * 0.52f, h * 0.52f),
                    style = stroke
                )
                drawLine(primary, Offset(cx, cy), Offset(cx, h * 0.34f), strokeWidth = 2.8.dp.toPx(), cap = StrokeCap.Round)
                drawLine(secondary, Offset(cx, cy), Offset(w * 0.62f, h * 0.54f), strokeWidth = 2.8.dp.toPx(), cap = StrokeCap.Round)
            }
            EmptyVisualKind.CHALLENGES -> {
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(w * 0.28f, h * 0.24f),
                    size = Size(w * 0.44f, h * 0.46f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = stroke
                )
                drawCircle(secondary, radius = w * 0.08f, center = Offset(cx, h * 0.47f))
            }
        }
    }
}

@Composable
fun CelebrationOverlay(
    visible: Boolean,
    title: String,
    subtitle: String,
    dismissLabel: String,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val reducedMotion = LocalPrefersReducedMotion.current
    val burstProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(visible, reducedMotion) {
        if (visible) {
            if (reducedMotion) {
                burstProgress.snapTo(1f)
            } else {
                burstProgress.snapTo(0f)
                burstProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(if (reducedMotion) 0 else 220)) +
                scaleIn(
                    initialScale = if (reducedMotion) 1f else 0.9f,
                    animationSpec = tween(if (reducedMotion) 0 else 240)
                ),
            exit = fadeOut()
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .padding(CuyaSpacing.Large),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
            ) {
                Column(
                    modifier = Modifier.padding(CuyaSpacing.ExtraLarge),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(CuyaSpacing.Medium)
                ) {
                    val primary = MaterialTheme.colorScheme.primary
                    val secondary = MaterialTheme.colorScheme.secondary
                    val amber = OceanBluePalette.AmberTertiary

                    Box(
                        modifier = Modifier.size(96.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val p = burstProgress.value
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = (size.minDimension / 2f) * 0.85f * p
                            drawCircle(
                                color = primary.copy(alpha = (1f - p * 0.7f) * 0.22f),
                                radius = radius
                            )
                            val angles = listOf(0, 45, 90, 135, 180, 225, 270, 315)
                            angles.forEachIndexed { idx, deg ->
                                val rad = Math.toRadians(deg.toDouble())
                                val dotRadius = (4.dp.toPx() * (1.2f - 0.35f * p)).coerceAtLeast(2.dp.toPx())
                                val dist = radius * 0.92f
                                val pt = Offset(
                                    x = center.x + (kotlin.math.cos(rad) * dist).toFloat(),
                                    y = center.y + (kotlin.math.sin(rad) * dist).toFloat()
                                )
                                drawCircle(
                                    color = when (idx % 3) {
                                        0 -> primary
                                        1 -> secondary
                                        else -> amber
                                    },
                                    radius = dotRadius,
                                    center = pt
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(CuyaSpacing.ExtraSmall))
                    CuyaPrimaryActionButton(
                        text = dismissLabel,
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Custom vector Canvas emblem for each of CUYA DAILY's 5 Everyday Growth Pillars.
 */
@Composable
fun GrowthPillarEmblem(
    pillar: GrowthPillar,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val isDark = LocalIsDarkTheme.current
    val palette = pillarVisualPalette(pillar, isDark)

    Surface(
        modifier = modifier.size(size),
        shape = MaterialTheme.shapes.medium,
        color = palette.container
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val stroke = Stroke(width = (w * 0.09f).coerceAtLeast(2f), cap = StrokeCap.Round)
            val accent = palette.accent

            when (pillar) {
                GrowthPillar.DISCOVER -> {
                    // Compass diamond inside clean lens circle
                    drawCircle(accent.copy(alpha = 0.30f), radius = w * 0.44f, style = stroke)
                    val path = Path().apply {
                        moveTo(cx, h * 0.14f)
                        lineTo(w * 0.66f, cy)
                        lineTo(cx, h * 0.86f)
                        lineTo(w * 0.34f, cy)
                        close()
                    }
                    drawPath(path, color = accent, style = stroke)
                    drawCircle(accent, radius = w * 0.09f, center = Offset(cx, cy))
                }

                GrowthPillar.THINK -> {
                    // Interconnected dual-perspective mind nodes
                    val left = Offset(w * 0.24f, cy)
                    val top = Offset(cx, h * 0.22f)
                    val right = Offset(w * 0.76f, cy)
                    val bottom = Offset(cx, h * 0.78f)
                    drawLine(accent.copy(alpha = 0.6f), left, top, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawLine(accent.copy(alpha = 0.6f), top, right, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawLine(accent.copy(alpha = 0.45f), left, bottom, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawLine(accent.copy(alpha = 0.45f), bottom, right, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawCircle(accent, radius = w * 0.11f, center = left)
                    drawCircle(accent, radius = w * 0.11f, center = right)
                    drawCircle(accent, radius = w * 0.12f, center = top)
                }

                GrowthPillar.DECIDE -> {
                    // Choice bifurcation paths converging cleanly
                    val origin = Offset(w * 0.16f, cy)
                    val fork = Offset(w * 0.46f, cy)
                    val pathA = Offset(w * 0.84f, h * 0.22f)
                    val pathB = Offset(w * 0.84f, h * 0.78f)
                    drawLine(accent, origin, fork, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawLine(accent, fork, pathA, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawLine(accent.copy(alpha = 0.55f), fork, pathB, strokeWidth = stroke.width, cap = StrokeCap.Round)
                    drawCircle(accent, radius = w * 0.11f, center = pathA)
                    drawCircle(accent.copy(alpha = 0.55f), radius = w * 0.09f, center = pathB)
                }

                GrowthPillar.DO -> {
                    // Forward action chevron + pulse node
                    val path = Path().apply {
                        moveTo(w * 0.22f, h * 0.24f)
                        lineTo(w * 0.62f, cy)
                        lineTo(w * 0.22f, h * 0.76f)
                    }
                    drawPath(path, color = accent, style = stroke)
                    drawLine(
                        color = accent,
                        start = Offset(w * 0.68f, h * 0.76f),
                        end = Offset(w * 0.88f, h * 0.76f),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                }

                GrowthPillar.GROW -> {
                    // Ascending trajectory curve + milestone apex
                    val path = Path().apply {
                        moveTo(w * 0.14f, h * 0.78f)
                        lineTo(w * 0.44f, h * 0.54f)
                        lineTo(w * 0.62f, h * 0.62f)
                        lineTo(w * 0.84f, h * 0.22f)
                    }
                    drawPath(path, color = accent, style = stroke)
                    drawCircle(accent.copy(alpha = 0.24f), radius = w * 0.16f, center = Offset(w * 0.84f, h * 0.22f))
                    drawCircle(accent, radius = w * 0.10f, center = Offset(w * 0.84f, h * 0.22f))
                }
            }
        }
    }
}

/**
 * Interactive visual situation node diagram for CUYA DAILY's 8-step Decision Lab simulation.
 */
@Composable
fun DecisionSituationDiagram(
    optionCount: Int,
    selectedIndex: Int?,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val outline = MaterialTheme.colorScheme.outlineVariant
    val safeOptions = optionCount.coerceIn(2, 4)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val w = size.width
        val h = size.height
        val start = Offset(w * 0.12f, h * 0.5f)
        val fork = Offset(w * 0.36f, h * 0.5f)

        drawLine(
            color = primary.copy(alpha = 0.75f),
            start = start,
            end = fork,
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        for (i in 0 until safeOptions) {
            val fraction = if (safeOptions == 1) 0.5f else (i.toFloat() / (safeOptions - 1).toFloat())
            val y = h * (0.20f + 0.60f * fraction)
            val end = Offset(w * 0.86f, y)
            val isSelected = selectedIndex == i
            val lineColor = when {
                isSelected -> secondary
                selectedIndex != null -> outline
                else -> primary.copy(alpha = 0.45f)
            }
            val ctrl1 = Offset(w * 0.54f, fork.y)
            val ctrl2 = Offset(w * 0.66f, y)
            val curve = Path().apply {
                moveTo(fork.x, fork.y)
                cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, end.x, end.y)
            }
            drawPath(
                path = curve,
                color = lineColor,
                style = Stroke(width = if (isSelected) 4.dp.toPx() else 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(
                color = if (isSelected) secondary.copy(alpha = 0.22f) else lineColor.copy(alpha = 0.16f),
                radius = if (isSelected) 14.dp.toPx() else 10.dp.toPx(),
                center = end
            )
            drawCircle(
                color = if (isSelected) secondary else lineColor,
                radius = if (isSelected) 7.dp.toPx() else 5.dp.toPx(),
                center = end
            )
        }

        drawCircle(color = primary.copy(alpha = 0.20f), radius = 14.dp.toPx(), center = start)
        drawCircle(color = primary, radius = 7.dp.toPx(), center = start)
        drawCircle(color = primary, radius = 5.dp.toPx(), center = fork)
    }
}

/**
 * 28-Day Consistency Heatmap Grid built strictly from local activity timestamps.
 */
@Composable
fun ConsistencyHeatmapGrid(
    cells: List<HeatmapDayCell>,
    lessLabel: String,
    moreLabel: String,
    modifier: Modifier = Modifier
) {
    val rows = cells.chunked(7)
    val baseColor = MaterialTheme.colorScheme.primary
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    val todayOutline = MaterialTheme.colorScheme.secondary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        rows.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                week.forEach { cell ->
                    val fill = when {
                        cell.activityCount <= 0 -> emptyColor
                        cell.activityCount == 1 -> baseColor.copy(alpha = 0.36f)
                        cell.activityCount == 2 -> baseColor.copy(alpha = 0.65f)
                        else -> baseColor
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.35f),
                        shape = MaterialTheme.shapes.extraSmall,
                        color = fill,
                        border = if (cell.isToday) {
                            BorderStroke(1.5.dp, todayOutline)
                        } else {
                            null
                        }
                    ) {}
                }
                repeat((7 - week.size).coerceAtLeast(0)) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = lessLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            listOf(
                emptyColor,
                baseColor.copy(alpha = 0.36f),
                baseColor.copy(alpha = 0.65f),
                baseColor
            ).forEach { swatch ->
                Surface(
                    modifier = Modifier.size(11.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = swatch
                ) {}
                Spacer(modifier = Modifier.width(3.dp))
            }
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = moreLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
