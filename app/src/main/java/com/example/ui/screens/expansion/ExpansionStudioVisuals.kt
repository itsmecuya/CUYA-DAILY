package com.example.ui.screens.expansion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expansion.ExpansionLabCategory
import com.example.expansion.ExpansionLabId
import com.example.skills.SkillProgressionTier
import com.example.ui.CuyaUiState
import com.example.ui.components.DomainMotifBadge
import com.example.ui.theme.LocalCuyaColors
import com.example.ui.theme.categoryVisualPalette
import com.example.ui.theme.pillarVisualPalette

private data class StudioBlueprintSpec(
    val metrics: List<Pair<String, String>>,
    val steps: List<String>,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioVisualBlueprintCard(
    labId: ExpansionLabId,
    state: CuyaUiState,
    isId: Boolean,
    modifier: Modifier = Modifier,
) {
    val extra = LocalCuyaColors.current
    val palette = pillarVisualPalette(labId.pillar, extra.isDark)
    val domainPalette = categoryVisualPalette(labId.domainId, extra.isDark)
    val spec = remember(
        labId,
        isId,
        state.completedLessonCount,
        state.activity.vaultNotes.size,
        state.activity.storedProjects.size,
        state.activity.storedSimulations.size,
        state.calibrationSummary.resolvedCount,
        state.calibrationSummary.brierScore,
        state.skillAssessments.size,
        state.consentLedger.records.size,
        state.knowledgeGraph.totalConnectionsCount,
    ) {
        buildStudioBlueprintSpec(labId, state, isId)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("studio_visual_blueprint_${labId.numberLabel}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!state.preferences.readingGuidedFocus) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 104.dp, height = 68.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        palette.container,
                                        domainPalette.accent.copy(alpha = 0.22f),
                                    ),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        val mutedRing = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
                        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                            drawStudioCategoryCanvas(
                                category = labId.category,
                                primary = palette.accent,
                                secondary = domainPalette.accent,
                                muted = mutedRing,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            DomainMotifBadge(categoryId = labId.domainId, modifier = Modifier.size(22.dp))
                            Text(
                                text = if (isId) "ALUR VISUAL STUDIO #${labId.numberLabel}" else "STUDIO #${labId.numberLabel} VISUAL FLOW",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            spec.steps.forEachIndexed { idx, stepLabel ->
                                Surface(
                                    shape = CircleShape,
                                    color = extra.surfaceTinted,
                                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.24f)),
                                ) {
                                    Text(
                                        text = "${idx + 1}. $stepLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                spec.metrics.take(3).forEach { (value, label) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extra.surfaceTinted,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = value,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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

private fun DrawScope.drawStudioCategoryCanvas(
    category: ExpansionLabCategory,
    primary: Color,
    secondary: Color,
    muted: Color,
) {
    val w = size.width
    val h = size.height
    val cy = h * 0.5f

    when (category) {
        ExpansionLabCategory.INTELLIGENCE_COUNSEL -> {
            // Multi-perspective triangulation diagram converging on synthesis core
            val topLeft = Offset(w * 0.16f, h * 0.22f)
            val botLeft = Offset(w * 0.16f, h * 0.78f)
            val topRight = Offset(w * 0.52f, h * 0.18f)
            val centerOut = Offset(w * 0.84f, cy)
            drawLine(muted, topLeft, topRight, strokeWidth = 2.5f)
            drawLine(primary.copy(alpha = 0.65f), topLeft, centerOut, strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(secondary.copy(alpha = 0.7f), botLeft, centerOut, strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(primary, topRight, centerOut, strokeWidth = 3f, cap = StrokeCap.Round)
            drawCircle(primary, radius = 5.5f, center = topLeft)
            drawCircle(secondary, radius = 5.5f, center = botLeft)
            drawCircle(primary.copy(alpha = 0.85f), radius = 5.5f, center = topRight)
            drawCircle(secondary, radius = 8f, center = centerOut)
        }

        ExpansionLabCategory.SIMULATION_DECISION -> {
            // Divergence trajectories + calibration target arc
            val origin = Offset(w * 0.12f, cy)
            val pathUp = Path().apply {
                moveTo(origin.x, origin.y)
                quadraticTo(w * 0.45f, h * 0.22f, w * 0.86f, h * 0.18f)
            }
            val pathMid = Path().apply {
                moveTo(origin.x, origin.y)
                quadraticTo(w * 0.48f, h * 0.48f, w * 0.86f, h * 0.50f)
            }
            val pathDown = Path().apply {
                moveTo(origin.x, origin.y)
                quadraticTo(w * 0.45f, h * 0.78f, w * 0.86f, h * 0.84f)
            }
            drawPath(pathUp, primary, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            drawPath(pathMid, secondary, style = Stroke(width = 2.5f, cap = StrokeCap.Round))
            drawPath(pathDown, muted, style = Stroke(width = 2.5f, cap = StrokeCap.Round))
            drawCircle(primary, radius = 6f, center = origin)
            drawCircle(primary, radius = 5.5f, center = Offset(w * 0.86f, h * 0.18f))
            drawCircle(secondary, radius = 5f, center = Offset(w * 0.86f, h * 0.50f))
        }

        ExpansionLabCategory.SKILLS_EXECUTION -> {
            // Progressive competency staircase / 5 mastery steps
            val steps = listOf(0.24f, 0.40f, 0.56f, 0.76f, 0.94f)
            val barW = w * 0.13f
            steps.forEachIndexed { idx, frac ->
                val x = w * (0.08f + idx * 0.18f)
                val barH = h * 0.78f * frac
                drawRoundRect(
                    color = when {
                        idx >= 3 -> primary
                        idx >= 1 -> secondary.copy(alpha = 0.75f)
                        else -> muted
                    },
                    topLeft = Offset(x, h * 0.90f - barH),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
        }

        ExpansionLabCategory.KNOWLEDGE_CREATION -> {
            // Interlinked Zettelkasten vault lattice
            val n1 = Offset(w * 0.2f, h * 0.28f)
            val n2 = Offset(w * 0.5f, h * 0.22f)
            val n3 = Offset(w * 0.8f, h * 0.34f)
            val n4 = Offset(w * 0.32f, h * 0.76f)
            val n5 = Offset(w * 0.68f, h * 0.76f)
            listOf(n1 to n2, n2 to n3, n1 to n4, n2 to n4, n2 to n5, n3 to n5, n4 to n5).forEach { (a, b) ->
                drawLine(primary.copy(alpha = 0.45f), a, b, strokeWidth = 2.5f)
            }
            listOf(n1, n2, n3, n4, n5).forEachIndexed { idx, pt ->
                drawCircle(if (idx == 1) secondary else primary, radius = if (idx == 1) 7f else 5.5f, center = pt)
            }
        }

        ExpansionLabCategory.GOVERNANCE_ECOSYSTEM -> {
            // Layered trust & offline safety rings
            val center = Offset(w * 0.5f, cy)
            val r = minOf(w, h) * 0.44f
            drawCircle(muted, radius = r, center = center, style = Stroke(width = 2.5f))
            drawCircle(secondary.copy(alpha = 0.55f), radius = r * 0.7f, center = center, style = Stroke(width = 3f))
            drawCircle(primary, radius = r * 0.38f, center = center)
            drawCircle(Color.White.copy(alpha = 0.9f), radius = 4f, center = center)
        }
    }
}

private fun buildStudioBlueprintSpec(
    labId: ExpansionLabId,
    state: CuyaUiState,
    isId: Boolean,
): StudioBlueprintSpec {
    val activeSkillsCount = state.skillAssessments.count { it.second.tier.ordinal >= SkillProgressionTier.PRACTICE.ordinal }
    val grantedConsentCount = state.consentLedger.records.values.count { it.granted }
    val brierText = state.calibrationSummary.brierScore?.toString() ?: "—"

    val steps = when (labId.category) {
        ExpansionLabCategory.INTELLIGENCE_COUNSEL -> if (isId) {
            listOf("Urai Masalah", "Uji Bukti", "Simpan Inti")
        } else {
            listOf("Frame Query", "Test Evidence", "Save Brief")
        }
        ExpansionLabCategory.SIMULATION_DECISION -> if (isId) {
            listOf("Set Asumsi", "Uji Cabang", "Evaluasi Risiko")
        } else {
            listOf("Set Inputs", "Test Branches", "Weigh Risk")
        }
        ExpansionLabCategory.SKILLS_EXECUTION -> if (isId) {
            listOf("Cek Bukti", "Susun Langkah", "Eksekusi Nyata")
        } else {
            listOf("Audit Proof", "Plan Steps", "Execute")
        }
        ExpansionLabCategory.KNOWLEDGE_CREATION -> if (isId) {
            listOf("Tangkap Ide", "Tautkan Domain", "Tinjau Tren")
        } else {
            listOf("Capture Note", "Link Domains", "Track Trend")
        }
        ExpansionLabCategory.GOVERNANCE_ECOSYSTEM -> if (isId) {
            listOf("Atur Izin", "Audit Lokal", "Kontrol Penuh")
        } else {
            listOf("Set Consent", "Local Audit", "Full Control")
        }
    }

    val metrics = when (labId) {
        ExpansionLabId.EXPERT_COUNCIL,
        ExpansionLabId.MULTI_PERSPECTIVE_REASONING -> listOf(
            "4" to if (isId) "Lensa Ahli" else "Lenses",
            "${state.knowledgeGraph.totalConnectionsCount}" to if (isId) "Jembatan" else "Links",
            "${state.activity.vaultNotes.size}" to "Vault",
        )
        ExpansionLabId.LIFE_SIMULATOR,
        ExpansionLabId.CRISIS_RESILIENCE_SIMULATOR,
        ExpansionLabId.SCIENTIFIC_METHOD_EXPERIMENT_LAB,
        ExpansionLabId.SYSTEMS_THINKING_FORESIGHT -> listOf(
            "9" to if (isId) "Domain Sim" else "Domains",
            "${state.activity.storedSimulations.size}" to (if (isId) "Dijalankan" else "Runs"),
            (if (!state.preferences.onlineExplorerEnabled && !state.preferences.aiCompanionEnabled) "100%" else "Hybrid") to "Offline",
        )
        ExpansionLabId.DECISION_CALIBRATION_JOURNAL -> listOf(
            brierText to "Brier",
            "${state.calibrationSummary.resolvedCount}/${state.calibrationSummary.totalEntries}" to if (isId) "Selesai" else "Resolved",
            "${state.calibrationSummary.empiricalAccuracyPercent ?: "—"}%" to if (isId) "Akurasi" else "Accuracy",
        )
        ExpansionLabId.SKILL_FORGE,
        ExpansionLabId.BENCHMARK_SELF_ASSESSMENT -> listOf(
            "$activeSkillsCount/${state.skillAssessments.size}" to if (isId) "Praktik+" else "Practice+",
            "${state.completedLessonCount}" to if (isId) "Topik" else "Topics",
            "${state.retentionAnalytics.reviewedTopicsCount}" to if (isId) "Ulasan" else "Reviews",
        )
        ExpansionLabId.PROJECT_EXECUTION_STUDIO,
        ExpansionLabId.KNOWLEDGE_TO_ACTION_AUTOMATION -> listOf(
            "${state.activity.storedProjects.size}" to if (isId) "Proyek" else "Projects",
            "${state.activity.actionExperiments.size}" to if (isId) "Aksi" else "Actions",
            "0" to if (isId) "Auto-Lock" else "Auto-Lock",
        )
        ExpansionLabId.PERSONAL_KNOWLEDGE_VAULT,
        ExpansionLabId.KNOWLEDGE_CREATOR_PUBLISHING_STUDIO -> listOf(
            "${state.activity.vaultNotes.size}" to if (isId) "Catatan" else "Notes",
            "${state.activity.creatorDrafts.size}" to if (isId) "Draf Paket" else "Drafts",
            "SHA-256" to if (isId) "Verifikasi" else "Integrity",
        )
        ExpansionLabId.TRUST_AI_GOVERNANCE,
        ExpansionLabId.MODULAR_ECOSYSTEM,
        ExpansionLabId.ACCESSIBILITY_INCLUSIVE_LEARNING,
        ExpansionLabId.DATA_OWNERSHIP_ARCHIVE -> listOf(
            "$grantedConsentCount" to if (isId) "Izin Aktif" else "Consents",
            "${38 - state.preferences.disabledModuleIds.size}/38" to if (isId) "Studio" else "Studios",
            "Rp0" to if (isId) "Tanpa Iklan" else "Zero-Cost",
        )
        else -> listOf(
            "${state.completedLessonCount}/${state.lessons.size}" to if (isId) "Topik" else "Topics",
            "${state.activity.vaultNotes.size}" to "Vault",
            "${state.activity.storedProjects.size}" to if (isId) "Proyek" else "Projects",
        )
    }

    return StudioBlueprintSpec(metrics = metrics, steps = steps)
}
