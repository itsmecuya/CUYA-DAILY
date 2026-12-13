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
import androidx.compose.material3.OutlinedButton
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
import com.example.core.architecture.CuyaModuleLayer
import com.example.core.contracts.EvidenceRecord
import com.example.expansion.ExpansionLabId
import com.example.i18n.epistemicStatusLabel
import com.example.i18n.providerKindLabel
import com.example.identity.ConsentScope
import com.example.intelligence.ProviderCostTier
import com.example.model.AppLanguage
import com.example.model.CalibrationOutcomeStatus
import com.example.model.GrowthPillar
import com.example.projects.ProjectTaskStatus
import com.example.simulation.SimulationDomainType
import com.example.ui.theme.LocalCuyaColors
import com.example.updates.AdaptiveUpdateStatus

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
                            "${rec.sourceName} • ${rec.license} • ${epistemicStatusLabel(rec.epistemicStatus, language)}",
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
                "${response.providerId} (${response.modelIdUsed.ifBlank { providerKindLabel(response.providerKind, language) }}) • ${epistemicStatusLabel(response.epistemicStatus, language)} • ${response.latencyMs}ms",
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
            OutlinedButton(
                onClick = { onSaveBriefToVault(response) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(if (isId) "Simpan Ringkasan ke Vault" else "Save Brief to Knowledge Vault")
            }
        }
    }
}

@Composable
fun StudioEmptyStateCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    LabCard(tinted = true) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            OutlinedButton(
                onClick = onAction,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(actionLabel)
            }
        }
    }
}

fun pillarDisplayName(pillar: GrowthPillar, language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (pillar) {
        GrowthPillar.DISCOVER -> "Temukan"
        GrowthPillar.THINK -> "Pikirkan"
        GrowthPillar.DECIDE -> "Putuskan"
        GrowthPillar.DO -> "Lakukan"
        GrowthPillar.GROW -> "Bertumbuh"
    }
} else {
    when (pillar) {
        GrowthPillar.DISCOVER -> "Discover"
        GrowthPillar.THINK -> "Think"
        GrowthPillar.DECIDE -> "Decide"
        GrowthPillar.DO -> "Do"
        GrowthPillar.GROW -> "Grow"
    }
}

fun simDomainLabel(domain: SimulationDomainType, language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (domain) {
        SimulationDomainType.FINANCIAL -> "Literasi Keuangan"
        SimulationDomainType.BUSINESS -> "Ekonomi & Bisnis"
        SimulationDomainType.CAREER -> "Strategi Karier"
        SimulationDomainType.NEGOTIATION -> "Negosiasi"
        SimulationDomainType.CONFLICT_RESOLUTION -> "Resolusi Konflik"
        SimulationDomainType.CRISIS_EDUCATION -> "Kesiapsiagaan Krisis"
        SimulationDomainType.SCIENTIFIC_EXPERIMENT -> "Eksperimen Sains"
        SimulationDomainType.SYSTEMS_THINKING -> "Berpikir Sistem"
        SimulationDomainType.STRATEGIC_FORESIGHT -> "Tinjauan Masa Depan"
    }
} else {
    when (domain) {
        SimulationDomainType.FINANCIAL -> "Financial Literacy"
        SimulationDomainType.BUSINESS -> "Business Strategy"
        SimulationDomainType.CAREER -> "Career Strategy"
        SimulationDomainType.NEGOTIATION -> "Negotiation"
        SimulationDomainType.CONFLICT_RESOLUTION -> "Conflict Resolution"
        SimulationDomainType.CRISIS_EDUCATION -> "Crisis Readiness"
        SimulationDomainType.SCIENTIFIC_EXPERIMENT -> "Scientific Experiment"
        SimulationDomainType.SYSTEMS_THINKING -> "Systems Thinking"
        SimulationDomainType.STRATEGIC_FORESIGHT -> "Strategic Foresight"
    }
}

fun calibrationStatusLabel(status: CalibrationOutcomeStatus, language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (status) {
        CalibrationOutcomeStatus.PENDING -> "Menunggu Hasil"
        CalibrationOutcomeStatus.OCCURRED -> "Terjadi"
        CalibrationOutcomeStatus.PARTIAL -> "Terjadi Sebagian"
        CalibrationOutcomeStatus.DID_NOT_OCCUR -> "Tidak Terjadi"
        CalibrationOutcomeStatus.AMBIGUOUS_SKIPPED -> "Ambigu (Dilewati)"
    }
} else {
    when (status) {
        CalibrationOutcomeStatus.PENDING -> "Pending Outcome"
        CalibrationOutcomeStatus.OCCURRED -> "Occurred"
        CalibrationOutcomeStatus.PARTIAL -> "Partial"
        CalibrationOutcomeStatus.DID_NOT_OCCUR -> "Did Not Occur"
        CalibrationOutcomeStatus.AMBIGUOUS_SKIPPED -> "Ambiguous (Skipped)"
    }
}

fun projectTaskStatusLabel(status: ProjectTaskStatus, language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (status) {
        ProjectTaskStatus.TODO -> "Siap"
        ProjectTaskStatus.IN_PROGRESS -> "Berjalan"
        ProjectTaskStatus.BLOCKED -> "Terhambat"
        ProjectTaskStatus.DONE -> "Selesai"
        ProjectTaskStatus.DEFERRED -> "Ditunda"
    }
} else {
    when (status) {
        ProjectTaskStatus.TODO -> "To Do"
        ProjectTaskStatus.IN_PROGRESS -> "In Progress"
        ProjectTaskStatus.BLOCKED -> "Blocked"
        ProjectTaskStatus.DONE -> "Done"
        ProjectTaskStatus.DEFERRED -> "Deferred"
    }
}

fun consentScopeTitle(scope: ConsentScope, language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (scope) {
        ConsentScope.LOCAL_LEARNING_STORAGE -> "Penyimpanan Belajar Lokal"
        ConsentScope.OPEN_KNOWLEDGE_NETWORK -> "Penjelajah Pengetahuan Terbuka"
        ConsentScope.GOOGLE_IDENTITY_PROFILE -> "Profil Identitas Google Opsional"
        ConsentScope.GOOGLE_DRIVE_APPDATA -> "Cadangan Tersembunyi Google Drive (appDataFolder)"
        ConsentScope.EXTERNAL_AI_PROVIDER -> "Penyedia AI Eksternal (Opt-in)"
        ConsentScope.REMOTE_CONTENT_UPDATES -> "Pembaruan Paket Konten HTTPS"
        ConsentScope.MULTI_DEVICE_SYNC -> "Sinkronisasi Multi-Perangkat Opsional"
        ConsentScope.PERSONAL_NOTES_IN_AI_CONTEXT -> "Ringkasan Catatan di Konteks AI"
    }
} else {
    when (scope) {
        ConsentScope.LOCAL_LEARNING_STORAGE -> "Local Learning Storage"
        ConsentScope.OPEN_KNOWLEDGE_NETWORK -> "Open Knowledge Web Explorer"
        ConsentScope.GOOGLE_IDENTITY_PROFILE -> "Optional Google Identity Profile"
        ConsentScope.GOOGLE_DRIVE_APPDATA -> "Google Drive Hidden App Backup (appDataFolder)"
        ConsentScope.EXTERNAL_AI_PROVIDER -> "External AI Provider (Opt-in)"
        ConsentScope.REMOTE_CONTENT_UPDATES -> "Signed HTTPS Content Updates"
        ConsentScope.MULTI_DEVICE_SYNC -> "Optional Multi-Device Sync"
        ConsentScope.PERSONAL_NOTES_IN_AI_CONTEXT -> "Redacted Notes in AI Context"
    }
}

fun consentScopeDescription(scope: ConsentScope, language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (scope) {
        ConsentScope.LOCAL_LEARNING_STORAGE -> "Menyimpan progres, catatan Vault, dan kalibrasi secara privat di perangkat."
        ConsentScope.OPEN_KNOWLEDGE_NETWORK -> "Mengambil ringkasan sumber terbuka HTTPS saat dipicu manual."
        ConsentScope.GOOGLE_IDENTITY_PROFILE -> "Menampilkan alias akun Google lokal tanpa wajib login."
        ConsentScope.GOOGLE_DRIVE_APPDATA -> "Mengizinkan cadangan/pemulihan terisolasi aplikasi saja di drive.appdata (tidak pernah membaca file Drive pribadi)."
        ConsentScope.EXTERNAL_AI_PROVIDER -> "Mengirim permintaan terkurasi ke API AI eksternal memakai token Anda."
        ConsentScope.REMOTE_CONTENT_UPDATES -> "Memeriksa manifes JSON bertanda tangan ECDSA P-256 via HTTPS."
        ConsentScope.MULTI_DEVICE_SYNC -> "Mengaktifkan sinkronisasi cadangan terkelola saat backend tersedia."
        ConsentScope.PERSONAL_NOTES_IN_AI_CONTEXT -> "Menyertakan ringkasan catatan tersensor saat meminta bantuan AI eksternal."
    }
} else {
    when (scope) {
        ConsentScope.LOCAL_LEARNING_STORAGE -> "Keeps progress, Vault notes, and calibration strictly private on-device."
        ConsentScope.OPEN_KNOWLEDGE_NETWORK -> "Fetches public HTTPS open-knowledge summaries when requested."
        ConsentScope.GOOGLE_IDENTITY_PROFILE -> "Displays optional Google sign-in alias without mandatory login."
        ConsentScope.GOOGLE_DRIVE_APPDATA -> "Allows app-owned backup/restore only inside drive.appdata (never accesses personal Drive files)."
        ConsentScope.EXTERNAL_AI_PROVIDER -> "Sends minimized queries to external AI APIs using your own token."
        ConsentScope.REMOTE_CONTENT_UPDATES -> "Checks ECDSA P-256 signed static JSON manifests over HTTPS."
        ConsentScope.MULTI_DEVICE_SYNC -> "Enables optional remote sync when configured by app owner."
        ConsentScope.PERSONAL_NOTES_IN_AI_CONTEXT -> "Includes redacted note summaries when calling external AI providers."
    }
}

fun updateStatusLabel(status: AdaptiveUpdateStatus, language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (status) {
        AdaptiveUpdateStatus.IDLE -> "Siaga"
        AdaptiveUpdateStatus.ENDPOINT_NOT_CONFIGURED -> "URL Belum Dikonfigurasi"
        AdaptiveUpdateStatus.OFFLINE_FALLBACK -> "Mode Offline (Fallback Lokal)"
        AdaptiveUpdateStatus.SKIPPED_METERED_NETWORK -> "Dilewati (Jaringan Terukur)"
        AdaptiveUpdateStatus.UP_TO_DATE -> "Sudah Mutakhir"
        AdaptiveUpdateStatus.UPDATE_AVAILABLE -> "Pembaruan Tersedia"
        AdaptiveUpdateStatus.PARTIAL_DOWNLOAD_SAVED -> "Unduhan Dijeda Aman"
        AdaptiveUpdateStatus.APPLIED -> "Berhasil Diterapkan"
        AdaptiveUpdateStatus.ROLLED_BACK -> "Dikembalikan ke Versi Sebelumnya"
        AdaptiveUpdateStatus.ERROR -> "Gagal Memproses"
    }
} else {
    when (status) {
        AdaptiveUpdateStatus.IDLE -> "Idle"
        AdaptiveUpdateStatus.ENDPOINT_NOT_CONFIGURED -> "Endpoint Not Configured"
        AdaptiveUpdateStatus.OFFLINE_FALLBACK -> "Offline (Local Fallback)"
        AdaptiveUpdateStatus.SKIPPED_METERED_NETWORK -> "Skipped (Metered Network)"
        AdaptiveUpdateStatus.UP_TO_DATE -> "Up to Date"
        AdaptiveUpdateStatus.UPDATE_AVAILABLE -> "Update Available"
        AdaptiveUpdateStatus.PARTIAL_DOWNLOAD_SAVED -> "Download Paused Safely"
        AdaptiveUpdateStatus.APPLIED -> "Applied"
        AdaptiveUpdateStatus.ROLLED_BACK -> "Rolled Back"
        AdaptiveUpdateStatus.ERROR -> "Error"
    }
}

fun providerCostTierLabel(tier: ProviderCostTier, language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (tier) {
        ProviderCostTier.RP0_OFFLINE_FREE -> "Rp0 Gratis Offline"
        ProviderCostTier.FREE_TIER_WITH_QUOTA_RISK -> "Gratis Terbatas (Risiko Kuota)"
        ProviderCostTier.USER_OR_OWNER_BILLING_RISK -> "Berbayar / Risiko Tagihan"
    }
} else {
    when (tier) {
        ProviderCostTier.RP0_OFFLINE_FREE -> "Rp0 Free Offline"
        ProviderCostTier.FREE_TIER_WITH_QUOTA_RISK -> "Free Tier (Quota Limit)"
        ProviderCostTier.USER_OR_OWNER_BILLING_RISK -> "Billing Applies"
    }
}

fun layerDisplayName(layer: CuyaModuleLayer, language: AppLanguage): String = if (language == AppLanguage.ID) {
    when (layer) {
        CuyaModuleLayer.CORE_CONTRACTS -> "Kontrak Inti"
        CuyaModuleLayer.DOMAIN -> "Domain Belajar"
        CuyaModuleLayer.DATA_PERSISTENCE -> "Penyimpanan Lokal"
        CuyaModuleLayer.CONTENT_KNOWLEDGE -> "Konten & Pengetahuan"
        CuyaModuleLayer.INTELLIGENCE -> "Inti Kecerdasan"
        CuyaModuleLayer.INTEGRATIONS -> "Integrasi Opsional"
        CuyaModuleLayer.RUNTIME_INFRA -> "Infrastruktur Runtime"
        CuyaModuleLayer.UI_PRESENTATION -> "Antarmuka UI"
        CuyaModuleLayer.OPTIONAL_EXPANSION -> "Studio Ekspansi"
    }
} else {
    when (layer) {
        CuyaModuleLayer.CORE_CONTRACTS -> "Core Contracts"
        CuyaModuleLayer.DOMAIN -> "Domain Logic"
        CuyaModuleLayer.DATA_PERSISTENCE -> "Local Persistence"
        CuyaModuleLayer.CONTENT_KNOWLEDGE -> "Content & Knowledge"
        CuyaModuleLayer.INTELLIGENCE -> "Intelligence Core"
        CuyaModuleLayer.INTEGRATIONS -> "Optional Integrations"
        CuyaModuleLayer.RUNTIME_INFRA -> "Runtime Infra"
        CuyaModuleLayer.UI_PRESENTATION -> "UI Presentation"
        CuyaModuleLayer.OPTIONAL_EXPANSION -> "Expansion Studio"
    }
}

