package com.example.ui.screens.expansion

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.contracts.EvidenceRecord
import com.example.expansion.ExpansionLabId
import com.example.model.AppLanguage
import com.example.ui.theme.LocalCuyaColors

@Composable
fun LabScaffoldHeader(
    title: String,
    subtitle: String,
    backCd: String,
    badgeLabel: String? = null,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("lab_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = backCd)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!badgeLabel.isNullOrBlank()) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}

@Composable
fun LabCard(
    modifier: Modifier = Modifier,
    tinted: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val extra = LocalCuyaColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (tinted) extra.surfaceTinted else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
fun EpistemicNoticeBanner(
    text: String,
    isWarning: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isWarning) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(
            1.dp,
            if (isWarning) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = if (isWarning) Icons.Outlined.Info else Icons.Outlined.VerifiedUser,
                contentDescription = null,
                tint = if (isWarning) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = if (isWarning) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
fun EvidenceRecordList(
    records: List<EvidenceRecord>,
    language: AppLanguage,
) {
    val context = LocalContext.current
    val isId = language == AppLanguage.ID
    if (records.isEmpty()) {
        Text(
            text = if (isId) "Belum ada rujukan eksternal tertaut." else "No linked external references attached.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        records.forEach { rec ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LocalCuyaColors.current.surfaceTinted,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(rec.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            "${rec.sourceName} • ${rec.license} • ${rec.epistemicStatus.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    val safeUrl = rec.url?.takeIf { it.startsWith("https://", ignoreCase = true) }
                    if (safeUrl != null) {
                        TextButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                                }
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isId) "Buka" else "Open", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LabPillRow(
    items: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEach { (key, label) ->
            val active = key == selectedKey
            Surface(
                shape = CircleShape,
                color = if (active) MaterialTheme.colorScheme.primaryContainer else LocalCuyaColors.current.surfaceTinted,
                border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                onClick = { onSelect(key) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

fun domainDisplayName(domainId: String, language: AppLanguage): String {
    val isId = language == AppLanguage.ID
    return when (domainId) {
        "digital_intelligence" -> if (isId) "Kecerdasan Digital" else "Digital Intelligence"
        "thinking_decision_making" -> if (isId) "Berpikir & Keputusan" else "Thinking & Decisions"
        "life_personal_development" -> if (isId) "Hidup & Pengembangan Diri" else "Life & Personal Growth"
        "money_entrepreneurship" -> if (isId) "Uang & Kewirausahaan" else "Money & Entrepreneurship"
        "science_technology" -> if (isId) "Sains & Teknologi" else "Science & Technology"
        else -> if (isId) "Dunia, Sipil & Lingkungan" else "World, Civics & Environment"
    }
}

fun labShortcutLabel(lab: ExpansionLabId, language: AppLanguage): String =
    "${lab.numberLabel}. ${lab.title(language)}"

@Composable
fun IntelligenceCoreBriefCard(
    title: String,
    actionLabel: String,
    response: com.example.intelligence.ReasoningResponse?,
    language: AppLanguage,
    onRunIntelligence: () -> Unit,
    onSaveBriefToVault: (com.example.intelligence.ReasoningResponse) -> Unit,
    actionTag: String = "intelligence_dispatch_button",
) {
    val isId = language == AppLanguage.ID
    LabCard(tinted = true) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        androidx.compose.material3.Button(
            onClick = onRunIntelligence,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(actionTag),
        ) {
            Text(actionLabel)
        }
        if (response != null) {
            if (response.fallbackTriggered && !response.fallbackReason.isNullOrBlank()) {
                EpistemicNoticeBanner(
                    text = (if (isId) "Fallback Aman Lokal: " else "Safe Local Fallback: ") + response.fallbackReason,
                    isWarning = true,
                )
            }
            Text(response.headline, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(
                "${response.providerId} (${response.modelIdUsed.ifBlank { response.providerKind.name }}) • ${response.epistemicStatus.name} • ${response.latencyMs}ms",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(response.answerText, style = MaterialTheme.typography.bodySmall)
            response.recommendedNextAction?.let { nextAct ->
                Text(
                    text = (if (isId) "Langkah berikutnya: " else "Next action: ") + nextAct,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(response.uncertaintyReason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
            Text(response.limitations, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            response.minimizationReport?.let { min ->
                Text(
                    text = if (isId) {
                        "Minimasi Konteks (~${min.estimatedPromptTokens} token): Masuk=[${min.includedFields.joinToString()}] • Dikecualikan=[${min.excludedFields.joinToString()}]"
                    } else {
                        "Context Minimization (~${min.estimatedPromptTokens} tokens): Sent=[${min.includedFields.joinToString()}] • Excluded=[${min.excludedFields.joinToString()}]"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (response.evidenceUsed.isNotEmpty()) {
                EvidenceRecordList(response.evidenceUsed, language)
            }
            androidx.compose.material3.OutlinedButton(
                onClick = { onSaveBriefToVault(response) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(if (isId) "Simpan Ringkasan ke Vault" else "Save Brief to Knowledge Vault")
            }
        }
    }
}

