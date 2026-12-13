package com.example.ui.screens.expansion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CuyaCatalogRepository
import com.example.expansion.CrossModuleIntelligenceEngine
import com.example.expansion.ExpansionContentLibrary
import com.example.expansion.ExpansionLabId
import com.example.intelligence.ReasoningResponse
import com.example.model.AppLanguage
import com.example.model.LessonStage
import com.example.ui.CuyaUiState

@Composable
fun ExpertCouncilLab(
    state: CuyaUiState,
    catalog: CuyaCatalogRepository,
    studioResponse: ReasoningResponse? = null,
    onAskSynthesisVault: (String, String, String, List<String>) -> Unit,
    onDispatchIntelligence: (String) -> Unit = {},
    onSaveBriefToVault: (ReasoningResponse, String) -> Unit = { _, _ -> },
    onOpenLab: (ExpansionLabId) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var topicInput by rememberSaveable { mutableStateOf("") }
    val dossier = remember(topicInput, lang, state.catalogRevision) {
        CrossModuleIntelligenceEngine.buildExpertCouncil(topicInput, catalog.lessons, lang)
    }

    EpistemicNoticeBanner(dossier.nonImpersonationDisclosure, isWarning = true)

    LabCard {
        Text(
            text = if (isId) "Topik atau Dilema yang Ingin Dianalisis" else "Topic or Dilemma to Analyze",
            style = MaterialTheme.typography.titleSmall,
        )
        OutlinedTextField(
            value = topicInput,
            onValueChange = { topicInput = it },
            placeholder = {
                Text(if (isId) "Mis. pindah karier, dana darurat, literasi AI..." else "e.g., career pivot, cashflow buffer, AI literacy...")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("expert_council_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val summary = dossier.lenses.joinToString("\n") { "${it.lensTitle}: ${it.framingQuestion}" }
                    onAskSynthesisVault(
                        if (isId) "Analisis Dewan: ${dossier.topicQuery}" else "Council Dossier: ${dossier.topicQuery}",
                        summary,
                        "thinking_decision_making",
                        listOf("expert-council", "multi-lens"),
                    )
                    onShowNotice(if (isId) "Disimpan ke Personal Knowledge Vault" else "Saved to Personal Knowledge Vault")
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(if (isId) "Simpan ke Vault" else "Save to Vault")
            }
            OutlinedButton(
                onClick = { onOpenLab(ExpansionLabId.MULTI_PERSPECTIVE_REASONING) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(if (isId) "Sintesis Lintas Modul" else "Cross-Module View")
            }
        }
    }

    dossier.lenses.forEach { lens ->
        LabCard(tinted = true) {
            Text(lens.lensTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(lens.framingQuestion, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(lens.structuredInsight, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = (if (isId) "Uji Titik Buta: " else "Blind-Spot Check: ") + lens.blindSpotCheck,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }

    IntelligenceCoreBriefCard(
        title = if (isId) "Sintesis CUYA Intelligence Core" else "CUYA Intelligence Core Synthesis",
        actionLabel = if (isId) "Sintesis Lintas Lensa" else "Run Cross-Lens Synthesis",
        response = studioResponse,
        language = lang,
        onRunIntelligence = { onDispatchIntelligence(dossier.topicQuery) },
        onSaveBriefToVault = { resp -> onSaveBriefToVault(resp, "thinking_decision_making") },
        actionTag = "expert_council_intel_button",
    )

    LabCard {
        Text(if (isId) "Referensi Institusi Terkait" else "Grounded References", style = MaterialTheme.typography.titleSmall)
        EvidenceRecordList(dossier.evidenceFound, lang)
    }
}

@Composable
fun PersonalMentorLab(
    state: CuyaUiState,
    mentorResponse: ReasoningResponse?,
    onAskMentor: (String) -> Unit,
    onSaveBriefToVault: (ReasoningResponse, String) -> Unit = { _, _ -> },
    onOpenLab: (ExpansionLabId) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var promptDraft by rememberSaveable { mutableStateOf("") }

    EpistemicNoticeBanner(
        text = if (isId) {
            "Personal Mentor berjalan lokal secara default via IntelligenceRouter (Rp0). AI awan hanya aktif dengan persetujuan dan otorisasi terpisah."
        } else {
            "Personal Mentor runs locally by default via IntelligenceRouter (Rp0). External AI activates only with explicit opt-in consent and authorization."
        },
    )

    LabCard {
        Text(if (isId) "Tanyakan Prioritas Minggu Ini" else "Ask About This Week's Focus", style = MaterialTheme.typography.titleSmall)
        OutlinedTextField(
            value = promptDraft,
            onValueChange = { promptDraft = it },
            placeholder = {
                Text(if (isId) "Mis. fokus retensi, proyek tertunda, kalibrasi..." else "e.g., due reviews, stalled project, calibration...")
            },
            modifier = Modifier.fillMaxWidth().testTag("mentor_prompt_input"),
        )
        Button(
            onClick = { onAskMentor(promptDraft) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("mentor_ask_button"),
        ) {
            Text(if (isId) "Hasilkan Panduan Mentor (${state.preferences.preferredAiProviderId})" else "Generate Mentor Brief (${state.preferences.preferredAiProviderId})")
        }
    }

    if (mentorResponse != null) {
        IntelligenceCoreBriefCard(
            title = if (isId) "Respon Mentor Terstruktur" else "Structured Mentor Brief",
            actionLabel = if (isId) "Perbarui Panduan" else "Refresh Brief",
            response = mentorResponse,
            language = lang,
            onRunIntelligence = { onAskMentor(promptDraft) },
            onSaveBriefToVault = { resp -> onSaveBriefToVault(resp, "life_personal_development") },
            actionTag = "mentor_refresh_button",
        )
    }

    LabCard {
        Text(if (isId) "Jalur Cepat Refleksi & Aksi" else "Quick Mentoring Shortcuts", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onOpenLab(ExpansionLabId.PERSONAL_KNOWLEDGE_VAULT) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text(if (isId) "Buka Vault" else "Open Vault")
            }
            OutlinedButton(onClick = { onOpenLab(ExpansionLabId.ADAPTIVE_EXPERIENCE_ENGINE) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                Text(if (isId) "Cek Beban" else "Pacing Check")
            }
        }
    }
}

@Composable
fun KnowledgeUniverseLab(
    state: CuyaUiState,
    onOpenKnowledgeMap: (String?, String?) -> Unit,
    onOpenLesson: (String, LessonStage) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var selectedDomain by rememberSaveable { mutableStateOf("ALL") }

    val domainChips = remember(state.categories, isId) {
        listOf("ALL" to (if (isId) "Semua Area" else "All Areas")) +
            state.categories.map { it.id to it.title }
    }

    LabPillRow(items = domainChips, selectedKey = selectedDomain, onSelect = { selectedDomain = it })

    LabCard(tinted = true) {
        Text(
            text = if (isId) "Grafik Pengetahuan Pribadi: ${state.knowledgeGraph.nodes.size} Topik • ${state.knowledgeGraph.crossDomainConnectionCount} Jembatan" else "Personal Knowledge Graph: ${state.knowledgeGraph.nodes.size} Topics • ${state.knowledgeGraph.crossDomainConnectionCount} Bridges",
            style = MaterialTheme.typography.titleSmall,
        )
        Text(
            text = if (isId) "Setiap node menghubungkan konsep inti lintas 6 area hidup dengan tingkat penguasaan aktual." else "Every node maps real mastery across 6 life areas and highlights cross-domain bridges.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = { onOpenKnowledgeMap(null, selectedDomain.takeIf { it != "ALL" }) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(if (isId) "Buka Peta Pengetahuan Interaktif" else "Open Interactive Knowledge Map")
        }
    }

    val filteredLessons = remember(state.lessons, selectedDomain) {
        state.lessons.filter { selectedDomain == "ALL" || it.categoryId == selectedDomain }
    }
    filteredLessons.take(12).forEach { lesson ->
        LabCard {
            Text(lesson.title, style = MaterialTheme.typography.titleSmall)
            Text(
                buildString {
                    append("${lesson.categoryTitle} • ${lesson.estimatedMinutes} min")
                    if (lesson.isRemoteContent && !lesson.sourcePackLabel.isNullOrBlank()) {
                        append(" • ${lesson.sourcePackLabel}")
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(lesson.summaryIntro, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(
                onClick = { onOpenLesson(lesson.id, LessonStage.LEARN) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(if (isId) "Pelajari Topik" else "Explore Topic")
            }
        }
    }
}

@Composable
fun RealWorldCaseLibraryLab(
    state: CuyaUiState,
    onCreateProjectFromCase: (String, String, String, List<String>) -> Unit,
    onSaveVaultNote: (String, String, String, List<String>, String) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var domainFilter by rememberSaveable { mutableStateOf("ALL") }

    val domains = remember(state.categories, isId) {
        listOf("ALL" to (if (isId) "Semua" else "All")) + state.categories.map { it.id to it.title }
    }
    LabPillRow(items = domains, selectedKey = domainFilter, onSelect = { domainFilter = it })

    val casesWithOrigin = remember(domainFilter, state.catalogRevision, state.activeRemoteCaseStudies) {
        val builtIn = ExpansionContentLibrary.caseStudies.map { it to null }
        val remote = state.activeRemoteCaseStudies.map { it.caseStudy to it.provenance }
        (builtIn + remote).filter { (cs, _) ->
            domainFilter == "ALL" || cs.domainId == domainFilter
        }
    }

    casesWithOrigin.forEach { (cs, remoteProv) ->
        LabCard {
            Text(if (isId) cs.titleId else cs.titleEn, style = MaterialTheme.typography.titleMedium)
            val originLabel = if (remoteProv != null) {
                if (isId) {
                    "Paket Remote: ${remoteProv.packId} v${remoteProv.packVersion} • ${remoteProv.sourceName} (${remoteProv.license})"
                } else {
                    "Remote Pack: ${remoteProv.packId} v${remoteProv.packVersion} • ${remoteProv.sourceName} (${remoteProv.license})"
                }
            } else {
                if (isId) "Bawaan Terkurasi" else "Built-in Curated"
            }
            Text("${domainDisplayName(cs.domainId, lang)} • $originLabel", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(if (isId) cs.contextId else cs.contextEn, style = MaterialTheme.typography.bodySmall)

            Text(if (isId) "Fakta Terverifikasi:" else "Verified Facts:", style = MaterialTheme.typography.labelLarge)
            (if (isId) cs.verifiedFactsId else cs.verifiedFactsEn).forEach { fact ->
                Text("• $fact", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Text(if (isId) "Asumsi & Ketidakpastian:" else "Assumptions & Uncertainties:", style = MaterialTheme.typography.labelLarge)
            (if (isId) cs.keyAssumptionsId + cs.uncertaintiesId else cs.keyAssumptionsEn + cs.uncertaintiesEn).forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
            }

            EvidenceRecordList(cs.evidence, lang)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onCreateProjectFromCase(
                            if (isId) "Aksi Kasus: ${cs.titleId}" else "Case Action: ${cs.titleEn}",
                            cs.domainId,
                            if (isId) "Uji Lapangan" else "Field Trial",
                            listOf(if (isId) cs.actionableLessonId else cs.actionableLessonEn),
                        )
                        onShowNotice(if (isId) "Dikirim ke Project Execution Studio" else "Sent to Project Execution Studio")
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Jadikan Proyek" else "To Project")
                }
                OutlinedButton(
                    onClick = {
                        onSaveVaultNote(
                            if (isId) cs.titleId else cs.titleEn,
                            if (isId) "${cs.contextId}\n\nAksi: ${cs.actionableLessonId}" else "${cs.contextEn}\n\nLesson: ${cs.actionableLessonEn}",
                            cs.domainId,
                            listOf("case-study", cs.domainId),
                            cs.id,
                        )
                        onShowNotice(if (isId) "Tersimpan ke Knowledge Vault" else "Saved to Knowledge Vault")
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Simpan ke Vault" else "Save to Vault")
                }
            }
        }
    }
}

@Composable
fun DebateArenaLab(
    state: CuyaUiState,
    studioResponse: ReasoningResponse? = null,
    onDispatchIntelligence: (String) -> Unit = {},
    onSaveBriefToVault: (ReasoningResponse, String) -> Unit = { _, _ -> },
    onSaveVaultNote: (String, String, String, List<String>) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var selectedTopicId by rememberSaveable { mutableStateOf(ExpansionContentLibrary.debateTopics.first().id) }
    var chosenSide by rememberSaveable(selectedTopicId) { mutableStateOf("A") }
    var steelmanDraft by rememberSaveable(selectedTopicId) { mutableStateOf("") }

    val topic = remember(selectedTopicId) {
        ExpansionContentLibrary.debateTopics.find { it.id == selectedTopicId } ?: ExpansionContentLibrary.debateTopics.first()
    }

    LabPillRow(
        items = ExpansionContentLibrary.debateTopics.map { it.id to (if (isId) it.motionId.take(26) + "…" else it.motionEn.take(26) + "…") },
        selectedKey = topic.id,
        onSelect = { selectedTopicId = it },
    )

    LabCard {
        Text(if (isId) topic.motionId else topic.motionEn, style = MaterialTheme.typography.titleMedium)
        Text(if (isId) "Posisi A vs Posisi B (Steelman Dua Sisi):" else "Position A vs Position B (Two-Sided Steelman):", style = MaterialTheme.typography.labelLarge)
        LabCard(tinted = true) {
            Text("A: " + (if (isId) topic.sideAId else topic.sideAEn), style = MaterialTheme.typography.bodySmall)
        }
        LabCard(tinted = true) {
            Text("B: " + (if (isId) topic.sideBId else topic.sideBEn), style = MaterialTheme.typography.bodySmall)
        }
        LabPillRow(
            items = listOf("A" to (if (isId) "Pilih Sisi A" else "Pick Side A"), "B" to (if (isId) "Pilih Sisi B" else "Pick Side B")),
            selectedKey = chosenSide,
            onSelect = { chosenSide = it },
        )
        Text(if (isId) topic.steelmanPromptId else topic.steelmanPromptEn, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        OutlinedTextField(
            value = steelmanDraft,
            onValueChange = { steelmanDraft = it },
            placeholder = { Text(if (isId) "Tulis argumen terkuat lawan bicara..." else "Write the strongest opposing steelman...") },
            modifier = Modifier.fillMaxWidth().testTag("debate_steelman_input"),
        )
        EpistemicNoticeBanner(if (isId) topic.fallacyWatchId else topic.fallacyWatchEn, isWarning = true)
        Button(
            onClick = {
                if (steelmanDraft.trim().length < 8) {
                    onShowNotice(if (isId) "Tulis minimal 8 karakter argumen steelman terlebih dahulu." else "Write at least 8 characters for your steelman first.")
                } else {
                    val noteBody = if (isId) {
                        "Posisi Dipilih: $chosenSide\nArgumen Steelman Lawan: ${steelmanDraft.trim()}"
                    } else {
                        "Chosen Side: $chosenSide\nSteelman Counter: ${steelmanDraft.trim()}"
                    }
                    onSaveVaultNote(
                        if (isId) "Debat Steelman: ${topic.motionId.take(60)}" else "Debate Steelman: ${topic.motionEn.take(60)}",
                        noteBody,
                        topic.domainId,
                        listOf("debate", "steelman"),
                    )
                    steelmanDraft = ""
                    onShowNotice(if (isId) "Argumen steelman disimpan ke Vault." else "Steelman argument saved to Vault.")
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(if (isId) "Simpan Latihan Steelman ke Vault" else "Save Steelman Practice to Vault")
        }
    }

    IntelligenceCoreBriefCard(
        title = if (isId) "Uji Argumen dengan Intelligence Core" else "Test Arguments with Intelligence Core",
        actionLabel = if (isId) "Audit Steelman & Bukti" else "Run Counter-Argument & Evidence Audit",
        response = studioResponse,
        language = lang,
        onRunIntelligence = {
            onDispatchIntelligence("${if (isId) topic.motionId else topic.motionEn} | ${steelmanDraft.take(120)}")
        },
        onSaveBriefToVault = { resp -> onSaveBriefToVault(resp, topic.domainId) },
        actionTag = "debate_intel_button",
    )
}

@Composable
fun WorldIntelligenceLab(
    state: CuyaUiState,
    onSaveVaultNote: (String, String, String, List<String>) -> Unit = { _, _, _, _ -> },
    onShowNotice: (String) -> Unit = {},
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var selectedRegion by rememberSaveable { mutableStateOf("ALL") }

    val regionChips = remember(isId) {
        listOf("ALL" to (if (isId) "Semua Wilayah" else "All Regions")) +
            ExpansionContentLibrary.worldBriefs.map { it.regionTag }.distinct().map { it to it }
    }

    EpistemicNoticeBanner(
        text = if (isId) {
            "Ringkasan analitis lokal dengan atribusi sumber resmi HTTPS terbuka; bukan berita real-time atau nasihat kebijakan/investasi."
        } else {
            "Offline-ready institutional synthesis briefs with open HTTPS provenance; not live wire feeds or policy/investment advice."
        },
    )

    LabPillRow(
        items = regionChips,
        selectedKey = selectedRegion,
        onSelect = { selectedRegion = it },
    )

    val visibleBriefs = remember(selectedRegion) {
        ExpansionContentLibrary.worldBriefs.filter { selectedRegion == "ALL" || it.regionTag == selectedRegion }
    }

    visibleBriefs.forEach { brief ->
        var sourceVerified by rememberSaveable(brief.id) { mutableStateOf(false) }
        LabCard {
            Text(brief.regionTag, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(if (isId) brief.titleId else brief.titleEn, style = MaterialTheme.typography.titleMedium)
            Text(if (isId) brief.summaryId else brief.summaryEn, style = MaterialTheme.typography.bodySmall)
            Text(if (isId) "Pendorong Utama:" else "Key Drivers:", style = MaterialTheme.typography.labelLarge)
            (if (isId) brief.driversId else brief.driversEn).forEach {
                Text("• $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(if (isId) "Ketidakpastian Terbuka:" else "Open Uncertainties:", style = MaterialTheme.typography.labelLarge)
            (if (isId) brief.uncertaintiesId else brief.uncertaintiesEn).forEach {
                Text("• $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
            }
            EvidenceRecordList(brief.evidence, lang)
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Checkbox(
                    checked = sourceVerified,
                    onCheckedChange = { sourceVerified = it },
                    modifier = Modifier.testTag("world_brief_verify_${brief.id}"),
                )
                Text(
                    text = if (sourceVerified) {
                        if (isId) "Sumber & Ketidakpastian Terverifikasi" else "Sources & Uncertainties Verified"
                    } else {
                        if (isId) "Tandai Terverifikasi Setelah Tinjau" else "Mark Verified After Review"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (sourceVerified) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedButton(
                onClick = {
                    val title = if (isId) brief.titleId else brief.titleEn
                    val summary = if (isId) brief.summaryId else brief.summaryEn
                    val drivers = (if (isId) brief.driversId else brief.driversEn).joinToString("; ")
                    val uncertainties = (if (isId) brief.uncertaintiesId else brief.uncertaintiesEn).joinToString("; ")
                    val verifiedFlag = if (sourceVerified) {
                        if (isId) "Terverifikasi pengguna" else "User verified"
                    } else {
                        if (isId) "Belum ditinjau penuh" else "Pending full review"
                    }
                    onSaveVaultNote(
                        if (isId) "Ringkasan Dunia: $title" else "World Brief: $title",
                        "$summary\n\n${if (isId) "Pendorong" else "Drivers"}: $drivers\n${if (isId) "Ketidakpastian" else "Uncertainties"}: $uncertainties\nStatus: $verifiedFlag",
                        brief.domainId,
                        listOf("world-intelligence", brief.regionTag.lowercase().replace(" ", "")),
                    )
                    onShowNotice(if (isId) "Ringkasan disimpan ke Knowledge Vault." else "Brief saved to Knowledge Vault.")
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("world_brief_save_${brief.id}"),
            ) {
                Text(if (isId) "Simpan Ringkasan ke Vault" else "Save Brief to Vault")
            }
        }
    }
}

@Composable
fun MultiPerspectiveReasoningLab(
    state: CuyaUiState,
    catalog: CuyaCatalogRepository,
    studioResponse: ReasoningResponse? = null,
    onDispatchIntelligence: (String) -> Unit = {},
    onSaveBriefToVault: (ReasoningResponse, String) -> Unit = { _, _ -> },
    onSaveVaultNote: (String, String, String, List<String>) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var topic by rememberSaveable { mutableStateOf("") }
    val synthesis = remember(topic, lang, state.catalogRevision) {
        CrossModuleIntelligenceEngine.buildMultiPerspectiveSynthesis(
            topic = topic.ifBlank { if (isId) "Keputusan strategis pribadi" else "Personal strategic decision" },
            lessonRecords = catalog.lessons,
            language = lang,
        )
    }

    LabCard {
        Text(if (isId) "Penalaran Lintas Modul (Fitur #33)" else "Cross-Module Multi-Perspective Reasoning (#33)", style = MaterialTheme.typography.titleSmall)
        OutlinedTextField(
            value = topic,
            onValueChange = { topic = it },
            placeholder = { Text(if (isId) "Masukkan keputusan atau isu kompleks..." else "Enter a complex question or decision...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("multi_perspective_input"),
        )
        Text(synthesis.uncertaintyDisclosure, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    synthesis.analyticalLenses.forEach { lens ->
        LabCard(tinted = true) {
            Text(lens.lensTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(lens.framingQuestion, style = MaterialTheme.typography.bodySmall)
        }
    }

    IntelligenceCoreBriefCard(
        title = if (isId) "Sintesis Intelligence Core (#33)" else "Intelligence Core Synthesis (#33)",
        actionLabel = if (isId) "Jalankan Penalaran Terpadu" else "Run Unified Reasoning",
        response = studioResponse,
        language = lang,
        onRunIntelligence = { onDispatchIntelligence(synthesis.topic) },
        onSaveBriefToVault = { resp -> onSaveBriefToVault(resp, "thinking_decision_making") },
        actionTag = "multi_perspective_intel_button",
    )

    LabCard {
        Text(if (isId) "Steelman & Pre-Mortem Terpadu" else "Unified Steelman & Pre-Mortem", style = MaterialTheme.typography.titleSmall)
        Text(synthesis.steelmanCounterPosition, style = MaterialTheme.typography.bodySmall)
        Text(synthesis.preMortemFailureMode, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
        EvidenceRecordList(synthesis.evidenceSources, lang)
        Button(
            onClick = {
                onSaveVaultNote(
                    if (isId) "Sintesis: ${synthesis.topic}" else "Synthesis: ${synthesis.topic}",
                    "${synthesis.steelmanCounterPosition}\n\n${synthesis.preMortemFailureMode}",
                    "thinking_decision_making",
                    listOf("multi-perspective", "pre-mortem"),
                )
                onShowNotice(if (isId) "Sintesis disimpan ke Vault." else "Synthesis saved to Vault.")
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(if (isId) "Simpan Sintesis ke Vault" else "Archive Synthesis to Vault")
        }
    }
}
