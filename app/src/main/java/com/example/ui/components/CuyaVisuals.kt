package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CompassCalibration
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GrowthPillar
import com.example.model.HeatmapDayCell
import com.example.model.WeeklyActivityDay
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.categoryVisualPalette
import com.example.ui.theme.pillarVisualPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun categoryIcon(categoryId: String): ImageVector = when (categoryId) {
    "digital_intelligence" -> Icons.Outlined.Shield
    "thinking_decision_making" -> Icons.Outlined.Psychology
    "life_personal_development" -> Icons.Outlined.SelfImprovement
    "money_entrepreneurship" -> Icons.Outlined.AccountBalanceWallet
    "science_technology" -> Icons.Outlined.Science
    "world_civics_environment" -> Icons.Outlined.Public
    else -> Icons.Outlined.CompassCalibration
}

fun pillarIcon(pillar: GrowthPillar): ImageVector = when (pillar) {
    GrowthPillar.DISCOVER -> Icons.Outlined.Explore
    GrowthPillar.THINK -> Icons.Outlined.Lightbulb
    GrowthPillar.DECIDE -> Icons.Rounded.AccountTree
    GrowthPillar.DO -> Icons.Rounded.FlashOn
    GrowthPillar.GROW -> Icons.Rounded.Spa
}

fun pillarDrawableRes(pillar: GrowthPillar): Int = when (pillar) {
    GrowthPillar.DISCOVER -> R.drawable.pillar_discover
    GrowthPillar.THINK -> R.drawable.pillar_think
    GrowthPillar.DECIDE -> R.drawable.pillar_decide
    GrowthPillar.DO -> R.drawable.pillar_do
    GrowthPillar.GROW -> R.drawable.pillar_grow
}

@Composable
fun CategoryVisualEmblem(
    categoryId: String,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalCuyaColors.current.isDark
    val palette = categoryVisualPalette(categoryId, isDark)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = categoryIcon(categoryId),
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun GrowthPillarEmblem(
    pillar: GrowthPillar,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalCuyaColors.current.isDark
    val palette = pillarVisualPalette(pillar, isDark)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(11.dp))
            .background(palette.container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = pillarIcon(pillar),
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun PillarArtwork(
    pillar: GrowthPillar,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = pillarDrawableRes(pillar)),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(14.dp)),
    )
}

@Composable
fun AnimatedProgressRing(
    progress: Float,
    size: Dp = 84.dp,
    strokeWidth: Dp = 7.dp,
    trackColor: Color = Color.White.copy(alpha = 0.22f),
    indicatorColor: Color = Color.White,
    content: @Composable () -> Unit,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "progress_ring",
    )
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = indicatorColor,
                startAngle = -90f,
                sweepAngle = animated * 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        content()
    }
}

@Composable
fun WeeklyActivityBarChart(
    days: List<WeeklyActivityDay>,
    emptyMessage: String,
    modifier: Modifier = Modifier,
) {
    val maxCount = (days.maxOfOrNull { it.activityCount } ?: 0).coerceAtLeast(1)
    val total = days.sumOf { it.activityCount }

    Column(modifier = modifier.fillMaxWidth()) {
        if (total == 0) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            days.forEach { day ->
                val ratio = if (day.activityCount > 0) (day.activityCount.toFloat() / maxCount).coerceIn(0.18f, 1f) else 0.08f
                val barColor = when {
                    day.activityCount > 0 && day.isToday -> MaterialTheme.colorScheme.primary
                    day.activityCount > 0 -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    if (day.activityCount > 0) {
                        Text(
                            text = day.activityCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height((64f * ratio).dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(barColor),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = day.dayShortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun ConsistencyHeatmapGrid(
    cells: List<HeatmapDayCell>,
    lessLabel: String,
    moreLabel: String,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val secondary = MaterialTheme.colorScheme.secondary

    fun cellColor(count: Int): Color = when {
        count <= 0 -> surfaceVariant
        count == 1 -> primary.copy(alpha = 0.35f)
        count == 2 -> primary.copy(alpha = 0.65f)
        else -> secondary
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val rows = cells.chunked(7)
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                row.forEach { cell ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(cellColor(cell.activityCount))
                            .then(
                                if (cell.isToday) {
                                    Modifier.border(1.5.dp, primary, RoundedCornerShape(7.dp))
                                } else {
                                    Modifier
                                }
                            ),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(lessLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            listOf(0, 1, 2, 3).forEach { level ->
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(cellColor(level)),
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(moreLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

data class RadarPoint(
    val pillar: GrowthPillar,
    val label: String,
    val pct: Int,
    val color: Color,
)

@Composable
fun PillarRadarBalanceChart(
    data: List<RadarPoint>,
    modifier: Modifier = Modifier,
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    val strokeColor = MaterialTheme.colorScheme.primary

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(180.dp)) {
            if (data.size < 3) return@Canvas
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.4f
            val count = data.size

            listOf(0.33f, 0.66f, 1f).forEach { level ->
                val ringPath = Path()
                for (i in 0 until count) {
                    val angle = -PI / 2 + (2 * PI * i / count)
                    val x = center.x + (radius * level * cos(angle)).toFloat()
                    val y = center.y + (radius * level * sin(angle)).toFloat()
                    if (i == 0) ringPath.moveTo(x, y) else ringPath.lineTo(x, y)
                }
                ringPath.close()
                drawPath(ringPath, gridColor, style = Stroke(width = 1.5f))
            }

            for (i in 0 until count) {
                val angle = -PI / 2 + (2 * PI * i / count)
                val endX = center.x + (radius * cos(angle)).toFloat()
                val endY = center.y + (radius * sin(angle)).toFloat()
                drawLine(gridColor, center, Offset(endX, endY), strokeWidth = 1.2f)
            }

            val dataPath = Path()
            data.forEachIndexed { i, point ->
                val frac = (point.pct / 100f).coerceIn(0.12f, 1f)
                val angle = -PI / 2 + (2 * PI * i / count)
                val x = center.x + (radius * frac * cos(angle)).toFloat()
                val y = center.y + (radius * frac * sin(angle)).toFloat()
                if (i == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
            }
            dataPath.close()
            drawPath(dataPath, fillColor)
            drawPath(dataPath, strokeColor, style = Stroke(width = 3f, cap = StrokeCap.Round))

            data.forEachIndexed { i, point ->
                val frac = (point.pct / 100f).coerceIn(0.12f, 1f)
                val angle = -PI / 2 + (2 * PI * i / count)
                val x = center.x + (radius * frac * cos(angle)).toFloat()
                val y = center.y + (radius * frac * sin(angle)).toFloat()
                drawCircle(point.color, radius = 6f, center = Offset(x, y))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            data.forEach { item ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(item.color),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.label.take(3).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${item.pct}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    open: Boolean,
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    destructive: Boolean = false,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    if (!open) return
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title, style = MaterialTheme.typography.titleMedium) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(cancelLabel)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (destructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
            ) {
                Text(confirmLabel)
            }
        },
    )
}

@Composable
fun CelebrationDialog(
    open: Boolean,
    title: String,
    subtitle: String,
    dismissLabel: String,
    onDismiss: () -> Unit,
) {
    if (!open) return
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Celebration,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(30.dp),
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
        },
        text = {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        },
        confirmButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(dismissLabel)
            }
        },
    )
}
