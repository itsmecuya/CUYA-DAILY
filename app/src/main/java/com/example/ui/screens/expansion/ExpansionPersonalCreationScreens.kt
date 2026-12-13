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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.core.contracts.isValidSafeHttpsUrl
import com.example.expansion.CrossModuleIntelligenceEngine
import com.example.expansion.ExpansionContentLibrary
import com.example.expansion.ExpansionLabId
import com.example.expansion.KnowledgeToActionProposal
import com.example.knowledge.sha256Hex
import com.example.model.AppLanguage
import com.example.model.LearningReference
import com.example.model.LessonLocalization
import com.example.model.LessonRecord
import com.example.ui.CuyaUiState
import com.example.ui.components.ConfirmDialog
import com.example.updates.PublishedAdaptivePackBundle
import kotlinx.serialization.json.Json

private val prettyPackJson = Json {
    prettyPrint = true
    encodeDefaults = true
}

@Composable
fun CreativeStudioLab(
    state: CuyaUiState,
    studioResponse: com.example.intelligence.ReasoningResponse? = null,
    onDispatchIntelligence: (String) -> Unit = {},
    onSaveBriefToVault: (com.example.intelligence.ReasoningResponse, String) -> Unit = { _, _ -> },
    onSaveVaultNote: (String, String, String, List<String>) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var domainA by rememberSaveable { mutableStateOf("science_technology") }
    var domainB by rememberSaveable { mutableStateOf("money_entrepreneurship") }
    var problemPrompt by rememberSaveable { mutableStateOf("") }

    val analogyIdea = remember(domainA, domainB, problemPrompt, lang) {
        val a = domainDisplayName(domainA, lang)
        val b = domainDisplayName(domainB, lang)
        val p = problemPrompt.trim().ifBlank { if (isId) "mengatasi kebiasaan sulit" else "breaking a stubborn bottleneck" }
        if (isId) {
            "Jembatan Analogi ($a × $b) untuk '$p': Gunakan prinsip umpan balik & kontrol variabel dari $a untuk mendesain insentif berbiaya rendah di $b (SCAMPER: Combine + Adapt)."
        } else {
            "Analogy Bridge ($a × $b) for '$p': Borrow feedback-control mechanics from $a to design low-downside incentives inside $b (SCAMPER: Combine + Adapt)."
        }
    }

    LabCard {
        Text(if (isId) "Generator Analogi Lintas Domain & SCAMPER" else "Cross-Domain Analogy & SCAMPER Studio", style = MaterialTheme.typography.titleMedium)
        LabPillRow(items = state.categories.map { it.id to it.title }, selectedKey = domainA, onSelect = { domainA = it })
        LabPillRow(items = state.categories.map { it.id to it.title }, selectedKey = domainB, onSelect = { domainB = it })
        OutlinedTextField(
            value = problemPrompt,
            onValueChange = { problemPrompt = it },
            placeholder = { Text(if (isId) "Tantangan kreatif yang ingin dipecahkan..." else "Creative challenge to reframe...") },
            modifier = Modifier.fillMaxWidth(),
        )
        LabCard(tinted = true) {
            Text(analogyIdea, style = MaterialTheme.typography.bodySmall)
        }
        Button(
            onClick = {
                onSaveVaultNote(
                    if (isId) "Ide Kreatif: ${problemPrompt.ifBlank { domainA }}" else "Creative Synthesis: ${problemPrompt.ifBlank { domainA }}",
                    analogyIdea,
                    domainB,
                    listOf("creative-studio", "scamper"),
                )
                onShowNotice(if (isId) "Konsep disimpan ke Personal Knowledge Vault" else "Concept archived to Vault")
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(if (isId) "Kirim ke Knowledge Vault" else "Save Concept to Vault")
        }
    }

    IntelligenceCoreBriefCard(
        title = if (isId) "Sintesis Ide Lintas Domain (Intelligence Core)" else "Cross-Domain Ideation (Intelligence Core)",
        actionLabel = if (isId) "Perluas Analogi & Langkah Uji" else "Expand Analogy & Validation Step",
        response = studioResponse,
        language = lang,
        onRunIntelligence = {
            onDispatchIntelligence("${domainDisplayName(domainA, lang)} x ${domainDisplayName(domainB, lang)}: ${problemPrompt.ifBlank { "experiment" }}")
        },
        onSaveBriefToVault = { resp -> onSaveBriefToVault(resp, domainB) },
        actionTag = "creative_intel_button",
    )
}

@Composable
fun PersonalLifeDashboardAndAdaptiveLab(
    state: CuyaUiState,
    isAdaptiveModeView: Boolean,
    onSetCalmMode: (Boolean) -> Unit,
    onOpenLab: (ExpansionLabId) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    val plan = state.adaptiveExperiencePlan

    LabCard(tinted = true) {
        Text(
            text = if (isAdaptiveModeView) (if (isId) "Kalibrasi Ritme Adaptif" else "Adaptive Pacing Calibration") else (if (isId) "Kokpit Kesehatan Hidup & Belajar" else "Personal Life & Learning Cockpit"),
            style = MaterialTheme.typography.titleMedium,
        )
        if (plan != null) {
            Text(plan.cognitiveLoadLabel, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(plan.primaryFocusReason, style = MaterialTheme.typography.bodySmall)
            Text(
                "${if (isId) "Target sesi disarankan" else "Suggested session target"}: ${plan.recommendedMinutes} min • ${plan.nextStepLabel}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            if (plan.suggestCalmMode) {
                Button(onClick = { onSetCalmMode(true) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(if (isId) "Aktifkan Mode Tenang" else "Activate Calm Mode")
                }
            }
        }
    }

    val pulse = state.dailyGrowthPulse
    if (pulse != null) {
        LabCard(tinted = true) {
            Text(
                text = if (isId) "Denyut Pertumbuhan Harian (${pulse.readinessScorePercent}%)" else "Daily Growth Pulse (${pulse.readinessScorePercent}%)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(pulse.headline, style = MaterialTheme.typography.titleMedium)
            Text(
                text = if (isId) {
                    "Hari aktif: ${pulse.streakOrActiveDays}/7 • Eksperimen aktif: ${pulse.activeExperimentsCount} • Tugas terbuka: ${pulse.activeProjectTasksCount} • Kalibrasi tertunda: ${pulse.pendingCalibrationsCount} • Catatan Vault: ${pulse.vaultNotesCount}"
                } else {
                    "Active days: ${pulse.streakOrActiveDays}/7 • Active labs: ${pulse.activeExperimentsCount} • Open tasks: ${pulse.activeProjectTasksCount} • Pending calibrations: ${pulse.pendingCalibrationsCount} • Vault notes: ${pulse.vaultNotesCount}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(pulse.suggestedMicroAction, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = { onOpenLab(pulse.targetLabId) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("daily_pulse_action_button"),
            ) {
                Text(if (isId) "Jalankan Langkah Fokus Berikutnya" else "Open Priority Studio")
            }
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LabCard(modifier = Modifier.weight(1f)) {
            Text("${state.retentionAnalytics.retainedOnlyCount + state.retentionAnalytics.masteredCount}/${state.retentionAnalytics.totalTopics}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text(if (isId) "Retensi" else "Retained", style = MaterialTheme.typography.labelSmall)
        }
        LabCard(modifier = Modifier.weight(1f)) {
            Text("${state.activity.vaultNotes.size}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
            Text("Vault", style = MaterialTheme.typography.labelSmall)
        }
        LabCard(modifier = Modifier.weight(1f)) {
            Text(state.calibrationSummary.brierScore?.toString() ?: "—", style = MaterialTheme.typography.titleLarge)
            Text("Brier", style = MaterialTheme.typography.labelSmall)
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { onOpenLab(ExpansionLabId.PROJECT_EXECUTION_STUDIO) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
            Text(if (isId) "Proyek" else "Projects")
        }
        OutlinedButton(onClick = { onOpenLab(ExpansionLabId.DECISION_CALIBRATION_JOURNAL) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
            Text(if (isId) "Kalibrasi" else "Calibration")
        }
    }
}

@Composable
fun PersonalKnowledgeVaultLab(
    state: CuyaUiState,
    onSaveNote: (String, String, String, List<String>) -> Boolean,
    onDeleteNote: (String) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var noteTitle by rememberSaveable { mutableStateOf("") }
    var noteBody by rememberSaveable { mutableStateOf("") }
    var tagsText by rememberSaveable { mutableStateOf("") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedDomain by rememberSaveable { mutableStateOf("digital_intelligence") }

    LabPillRow(items = state.categories.map { it.id to it.title }, selectedKey = selectedDomain, onSelect = { selectedDomain = it })

    LabCard {
        Text(if (isId) "Catatan Baru di Personal Vault" else "New Personal Knowledge Vault Note", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = noteTitle, onValueChange = { noteTitle = it }, label = { Text(if (isId) "Judul Catatan" else "Note Title") }, modifier = Modifier.fillMaxWidth().testTag("vault_title_input"))
        OutlinedTextField(value = noteBody, onValueChange = { noteBody = it }, label = { Text(if (isId) "Wawasan, fakta, atau sintesis..." else "Insight, evidence, or synthesis...") }, modifier = Modifier.fillMaxWidth().testTag("vault_body_input"))
        OutlinedTextField(value = tagsText, onValueChange = { tagsText = it }, label = { Text(if (isId) "Tag (pisahkan koma)" else "Tags (comma-separated)") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                val tags = tagsText.split(',').map { it.trim() }.filter { it.isNotEmpty() }
                if (onSaveNote(noteTitle, noteBody, selectedDomain, tags)) {
                    noteTitle = ""
                    noteBody = ""
                    tagsText = ""
                    onShowNotice(if (isId) "Catatan tersimpan lokal di Vault" else "Note saved locally to Vault")
                } else {
                    onShowNotice(if (isId) "Judul dan isi wajib diisi." else "Title and body are required.")
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("vault_save_button"),
        ) {
            Text(if (isId) "Simpan Catatan" else "Save Vault Note")
        }
    }

    OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        label = { Text(if (isId) "Cari judul, isi, atau tag Vault..." else "Search Vault notes or tags...") },
        modifier = Modifier.fillMaxWidth(),
    )

    val visibleNotes = remember(state.activity.vaultNotes, searchQuery) {
        val q = searchQuery.trim().lowercase()
        state.activity.vaultNotes.filter {
            q.isEmpty() || it.title.lowercase().contains(q) || it.body.lowercase().contains(q) || it.tags.any { t -> t.lowercase().contains(q) }
        }
    }
    if (visibleNotes.isEmpty()) {
        if (searchQuery.isNotBlank()) {
            StudioEmptyStateCard(
                title = if (isId) "Tidak Ada Catatan yang Cocok" else "No Matching Vault Notes",
                subtitle = if (isId) "Coba kata kunci lain atau tampilkan semua catatan di Vault." else "Try another keyword or clear your search filter.",
                actionLabel = if (isId) "Atur Ulang Pencarian" else "Reset Search",
                onAction = { searchQuery = "" },
            )
        } else {
            StudioEmptyStateCard(
                title = if (isId) "Personal Knowledge Vault Masih Kosong" else "Your Personal Knowledge Vault Is Empty",
                subtitle = if (isId) "Simpan wawasan pelajaran, analisis Dewan Pakar, atau catatan bebas agar mudah ditelusuri kembali." else "Save lesson insights, studio briefs, or notes above so they remain searchable offline.",
            )
        }
    }
    visibleNotes.forEach { note ->
        LabCard(tinted = true) {
            Text(note.title, style = MaterialTheme.typography.titleSmall)
            Text(domainDisplayName(note.domainId, lang) + if (note.tags.isNotEmpty()) " • #${note.tags.joinToString(" #")}" else "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(note.body, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { onDeleteNote(note.id) }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (isId) "Hapus Catatan" else "Delete Note")
            }
        }
    }
}

@Composable
fun OfflineLibraryAndLifeArchitectAndFamilyLabs(
    state: CuyaUiState,
    mode: String,
    onCreateProject: (String, String, String, List<String>) -> Boolean,
    onCreateGroupSession: (String, String, String, List<String>, Boolean) -> Boolean,
    onAddGroupNote: (String, String, String) -> Unit,
    onSaveVaultNote: (String, String, String, List<String>) -> Unit = { _, _, _, _ -> },
    onOpenLab: (ExpansionLabId) -> Unit = {},
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID

    when (mode) {
        "OFFLINE_LIB" -> {
            var searchText by rememberSaveable { mutableStateOf("") }
            var selectedDomain by rememberSaveable { mutableStateOf("ALL") }
            val domainFilters = remember(state.categories, isId) {
                listOf("ALL" to (if (isId) "Semua Domain" else "All Domains")) +
                    ExpansionContentLibrary.handbookEntries.map { it.domainId }.distinct().map { id -> id to domainDisplayName(id, lang) }
            }
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text(if (isId) "Cari panduan luring..." else "Search offline guides...") },
                modifier = Modifier.fillMaxWidth().testTag("offline_lib_search"),
            )
            LabPillRow(items = domainFilters, selectedKey = selectedDomain, onSelect = { selectedDomain = it })
            val visibleEntries = remember(searchText, selectedDomain, isId) {
                val q = searchText.trim().lowercase()
                ExpansionContentLibrary.handbookEntries.filter { entry ->
                    val domainMatch = selectedDomain == "ALL" || entry.domainId == selectedDomain
                    val title = if (isId) entry.titleId else entry.titleEn
                    val summary = if (isId) entry.summaryId else entry.summaryEn
                    domainMatch && (q.isEmpty() || title.lowercase().contains(q) || summary.lowercase().contains(q))
                }
            }
            if (visibleEntries.isEmpty()) {
                StudioEmptyStateCard(
                    title = if (isId) "Panduan Tidak Ditemukan" else "No Matching Guides",
                    subtitle = if (isId) "Atur ulang filter atau kata kunci pencarian untuk melihat panduan luring." else "Reset filters or search terms to view built-in offline guides.",
                    actionLabel = if (isId) "Atur Ulang Filter" else "Reset Filters",
                    onAction = {
                        searchText = ""
                        selectedDomain = "ALL"
                    },
                )
            }
            visibleEntries.forEach { entry ->
                val checklist = if (isId) entry.checklistId else entry.checklistEn
                var checkMask by rememberSaveable(entry.id) { mutableIntStateOf(0) }
                LabCard {
                    Text(if (isId) entry.titleId else entry.titleEn, style = MaterialTheme.typography.titleMedium)
                    Text(domainDisplayName(entry.domainId, lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(if (isId) entry.summaryId else entry.summaryEn, style = MaterialTheme.typography.bodySmall)
                    checklist.forEachIndexed { idx, item ->
                        val checked = (checkMask and (1 shl idx)) != 0
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    checkMask = if (isChecked) checkMask or (1 shl idx) else checkMask and (1 shl idx).inv()
                                },
                            )
                            Text(item, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val title = if (isId) entry.titleId else entry.titleEn
                            val summary = if (isId) entry.summaryId else entry.summaryEn
                            onSaveVaultNote(
                                title,
                                "$summary\n\n${checklist.joinToString("\n")}",
                                entry.domainId,
                                listOf("offline-handbook"),
                            )
                            onShowNotice(if (isId) "Panduan disimpan ke Vault." else "Guide saved to Vault.")
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text(if (isId) "Simpan Panduan ke Vault" else "Save Guide to Vault")
                    }
                }
            }
        }
        "LIFE_ARCHITECT" -> {
            var horizonGoal by rememberSaveable { mutableStateOf("") }
            var coreValue by rememberSaveable { mutableStateOf("") }
            LabCard {
                Text(if (isId) "Cetak Biru 90 Hari (Life Architect)" else "90-Day Life Architect Blueprint", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = coreValue, onValueChange = { coreValue = it }, label = { Text(if (isId) "Nilai Utama" else "Core Value Anchor") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = horizonGoal, onValueChange = { horizonGoal = it }, label = { Text(if (isId) "Target Nyata 90 Hari" else "90-Day Concrete Goal") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (horizonGoal.isBlank() || coreValue.isBlank()) {
                            onShowNotice(if (isId) "Isi Nilai Utama dan Target 90 Hari terlebih dahulu." else "Fill in both Core Value and 90-Day Goal first.")
                        } else if (
                            onCreateProject(
                                horizonGoal.trim(),
                                "life_personal_development",
                                coreValue.trim(),
                                listOf(
                                    if (isId) "Audit energi mingguan (10 menit)" else "Weekly energy audit (10 min)",
                                    if (isId) "Eksekusi langkah inti pertama" else "Execute first core habit step",
                                ),
                            )
                        ) {
                            horizonGoal = ""
                            coreValue = ""
                            onShowNotice(if (isId) "Cetak biru diubah menjadi proyek aktif" else "Blueprint converted to active project")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Ubah Jadi Proyek 90 Hari" else "Convert to 90-Day Project")
                }
            }
            val lifeProjects = remember(state.activity.storedProjects) {
                state.activity.storedProjects.values
                    .filter { it.domainId == "life_personal_development" }
                    .sortedByDescending { it.updatedAtEpochMs }
            }
            if (lifeProjects.isNotEmpty()) {
                LabCard(tinted = true) {
                    Text(if (isId) "Cetak Biru 90 Hari Aktif" else "Active 90-Day Blueprints", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    lifeProjects.forEach { proj ->
                        val snap = CrossModuleIntelligenceEngine.computeProjectSnapshot(proj)
                        Text("• ${proj.goalTitle} (${snap.completedTasks}/${snap.totalTasks} • ${snap.completionPercent}%)", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = { onOpenLab(ExpansionLabId.PROJECT_EXECUTION_STUDIO) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text(if (isId) "Buka Project Studio (#14)" else "Open Project Studio (#14)")
                    }
                }
            }
        }
        else -> {
            var sessionTitle by rememberSaveable { mutableStateOf("") }
            var question by rememberSaveable { mutableStateOf("") }
            var participantsStr by rememberSaveable { mutableStateOf("") }
            var shareConsent by rememberSaveable { mutableStateOf(false) }

            EpistemicNoticeBanner(
                text = if (isId) "Lingkar belajar keluarga/grup bersifat luring di perangkat; berbagi ke luar membutuhkan persetujuan eksplisit." else "Family/group circles stay offline on-device; any external export requires explicit share consent.",
            )
            LabCard {
                Text(if (isId) "Buat Sesi Lingkar Belajar" else "Start Group Discussion Circle", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = sessionTitle, onValueChange = { sessionTitle = it }, label = { Text(if (isId) "Judul Sesi" else "Session Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text(if (isId) "Pertanyaan Pemicu Diskusi" else "Discussion Prompt") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = participantsStr, onValueChange = { participantsStr = it }, label = { Text(if (isId) "Peserta (pisah koma)" else "Participants (comma-separated)") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isId) "Izinkan catatan sesi diekspor manual?" else "Allow manual export of circle notes?", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Switch(checked = shareConsent, onCheckedChange = { shareConsent = it })
                }
                Button(
                    onClick = {
                        val parts = participantsStr.split(',').map { it.trim() }.filter { it.isNotEmpty() }
                        if (onCreateGroupSession(sessionTitle, "world_civics_environment", question, parts, shareConsent)) {
                            sessionTitle = ""
                            question = ""
                            participantsStr = ""
                            onShowNotice(if (isId) "Sesi diskusi dibuat" else "Discussion circle created")
                        } else {
                            onShowNotice(if (isId) "Isi judul, pertanyaan diskusi, dan minimal 1 peserta." else "Provide title, discussion prompt, and at least 1 participant.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Buat Lingkar Diskusi" else "Create Circle")
                }
            }
            if (state.activity.groupSessions.isEmpty()) {
                StudioEmptyStateCard(
                    title = if (isId) "Belum Ada Sesi Lingkar Belajar" else "No Group Learning Circles Yet",
                    subtitle = if (isId) {
                        "Buat satu sesi diskusi keluarga atau kelompok belajar di atas—seluruh catatan tetap tersimpan lokal di perangkat."
                    } else {
                        "Create a family or peer discussion circle above—all notes stay private on-device by default."
                    },
                )
            }
            state.activity.groupSessions.forEach { sess ->
                var selectedParticipant by rememberSaveable(sess.id) {
                    mutableStateOf(sess.participants.firstOrNull().orEmpty())
                }
                var participantNote by rememberSaveable(sess.id) { mutableStateOf("") }
                LabCard(tinted = true) {
                    Text(sess.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = if (sess.explicitShareConsentGranted) {
                            if (isId) "Izin ekspor manual aktif" else "Manual export consent granted"
                        } else {
                            if (isId) "Hanya luring di perangkat" else "On-device offline only"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(sess.promptQuestion, style = MaterialTheme.typography.bodySmall)
                    sess.notesByParticipant.forEach { (who, text) ->
                        Text("$who: $text", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    if (sess.participants.isNotEmpty()) {
                        val activeParticipant = selectedParticipant.takeIf { it in sess.participants } ?: sess.participants.first()
                        if (sess.participants.size > 1) {
                            LabPillRow(
                                items = sess.participants.map { it to it },
                                selectedKey = activeParticipant,
                                onSelect = { selectedParticipant = it },
                            )
                        }
                        OutlinedTextField(
                            value = participantNote,
                            onValueChange = { participantNote = it },
                            label = { Text(if (isId) "Catatan $activeParticipant" else "$activeParticipant note") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedButton(
                            onClick = {
                                if (participantNote.isBlank()) {
                                    onShowNotice(if (isId) "Tulis catatan terlebih dahulu." else "Write a note first.")
                                } else {
                                    onAddGroupNote(sess.id, activeParticipant, participantNote)
                                    participantNote = ""
                                }
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(if (isId) "Tambah Catatan" else "Add Note")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreatorStudioAndCrossModuleLabs(
    state: CuyaUiState,
    labId: ExpansionLabId,
    onSaveCreatorDraft: (String, String, String, String, String, String, String) -> Boolean,
    onDeleteCreatorDraft: (String) -> Unit,
    onRecordBenchmark: () -> Unit,
    onConfirmProposalToProject: (KnowledgeToActionProposal) -> Unit,
    onCreateProject: (String, String, String, List<String>) -> Boolean = { _, _, _, _ -> false },
    onOpenLab: (ExpansionLabId) -> Unit = {},
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID

    when (labId) {
        ExpansionLabId.KNOWLEDGE_CREATOR_PUBLISHING_STUDIO -> {
            var selectedDomain by rememberSaveable { mutableStateOf("digital_intelligence") }
            var titleId by rememberSaveable { mutableStateOf("") }
            var titleEn by rememberSaveable { mutableStateOf("") }
            var summaryId by rememberSaveable { mutableStateOf("") }
            var summaryEn by rememberSaveable { mutableStateOf("") }
            var sourceTitle by rememberSaveable { mutableStateOf("") }
            var sourceUrl by rememberSaveable { mutableStateOf("") }

            LabPillRow(
                items = state.categories.map { it.id to it.title },
                selectedKey = selectedDomain,
                onSelect = { selectedDomain = it },
            )

            LabCard {
                Text(if (isId) "Studio Penulis Paket Konten Statis" else "Static Content Pack Authoring Studio", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = titleId, onValueChange = { titleId = it }, label = { Text("Judul (ID)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summaryId, onValueChange = { summaryId = it }, label = { Text("Ringkasan (ID)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summaryEn, onValueChange = { summaryEn = it }, label = { Text("Summary (EN)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sourceTitle, onValueChange = { sourceTitle = it }, label = { Text(if (isId) "Nama Sumber" else "Source Attribution") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sourceUrl, onValueChange = { sourceUrl = it }, label = { Text("HTTPS Source URL") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        val urlTrimmed = sourceUrl.trim()
                        if (urlTrimmed.isNotEmpty() && !isValidSafeHttpsUrl(urlTrimmed)) {
                            onShowNotice(if (isId) "URL sumber harus HTTPS publik yang valid." else "Source URL must be a valid public HTTPS address.")
                        } else if (onSaveCreatorDraft(selectedDomain, titleId, titleEn, summaryId, summaryEn, sourceTitle, sourceUrl)) {
                            titleId = ""
                            titleEn = ""
                            summaryId = ""
                            summaryEn = ""
                            sourceTitle = ""
                            sourceUrl = ""
                            onShowNotice(if (isId) "Draf paket statis disimpan & siap SHA-256" else "Static pack draft saved & SHA-256 hashed")
                        } else {
                            onShowNotice(if (isId) "Judul (ID) dan Title (EN) wajib diisi." else "Both Title (ID) and Title (EN) are required.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Simpan Draf Paket" else "Save Pack Draft")
                }
            }
            if (state.activity.creatorDrafts.isEmpty()) {
                StudioEmptyStateCard(
                    title = if (isId) "Belum Ada Draf Paket Konten" else "No Content Pack Drafts Yet",
                    subtitle = if (isId) {
                        "Tulis paket pembelajaran dwibahasa dengan atribusi sumber terbuka HTTPS—CUYA menghasilkan JSON siap SHA-256."
                    } else {
                        "Author a bilingual static content pack above with HTTPS attribution to inspect its SHA-256 JSON bundle."
                    },
                )
            }
            state.activity.creatorDrafts.forEach { draft ->
                var showJson by rememberSaveable(draft.id) { mutableStateOf(false) }
                val refList = remember(draft) {
                    if (draft.sourceTitle.isNotBlank() || draft.sourceUrl.isNotBlank()) {
                        listOf(
                            LearningReference(
                                title = draft.titleEn.ifBlank { draft.titleId },
                                source = draft.sourceTitle.ifBlank { "Author Reference" },
                                license = "Attribution Required",
                                url = draft.sourceUrl.takeIf { it.isNotBlank() },
                            ),
                        )
                    } else {
                        emptyList()
                    }
                }
                val bundle = remember(draft, refList) {
                    PublishedAdaptivePackBundle(
                        packId = draft.id,
                        version = 1,
                        lessons = listOf(
                            LessonRecord(
                                id = "${draft.id}_lesson_1",
                                categoryId = draft.domainId,
                                localizations = mapOf(
                                    "id" to LessonLocalization(
                                        title = draft.titleId,
                                        summaryIntro = draft.summaryId.ifBlank { draft.titleId },
                                        references = refList,
                                    ),
                                    "en" to LessonLocalization(
                                        title = draft.titleEn,
                                        summaryIntro = draft.summaryEn.ifBlank { draft.titleEn },
                                        references = refList,
                                    ),
                                ),
                            ),
                        ),
                    )
                }
                val jsonPreview = remember(bundle) { prettyPackJson.encodeToString(bundle) }
                val digest = remember(jsonPreview) { sha256Hex(jsonPreview.toByteArray(Charsets.UTF_8)) }
                LabCard(tinted = true) {
                    Text("${draft.titleId} / ${draft.titleEn}", style = MaterialTheme.typography.titleSmall)
                    Text("${domainDisplayName(draft.domainId, lang)} • ${jsonPreview.toByteArray(Charsets.UTF_8).size} bytes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Text("SHA-256: ${digest.take(24)}…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showJson = !showJson }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text(if (showJson) (if (isId) "Tutup JSON" else "Hide JSON") else (if (isId) "Pratinjau JSON" else "Preview JSON"))
                        }
                        OutlinedButton(onClick = { onDeleteCreatorDraft(draft.id) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Text(if (isId) "Hapus Draf" else "Delete Draft")
                        }
                    }
                    if (showJson) {
                        Text(jsonPreview, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        ExpansionLabId.LONG_TERM_PERSONAL_INTELLIGENCE -> {
            val report = state.longTermIntelligence
            if (report != null) {
                EpistemicNoticeBanner(report.headline, isWarning = !report.hasSufficientData)
                LabCard {
                    report.observedPatterns.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    if (report.blindSpots.isNotEmpty()) {
                        Text(if (isId) "Area Perhatian:" else "Blind Spots:", style = MaterialTheme.typography.labelLarge)
                        report.blindSpots.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary) }
                    }
                    Text(report.recommendedNextFocus, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        ExpansionLabId.REAL_WORLD_OPPORTUNITY_RADAR -> {
            state.opportunityRadar.forEach { match ->
                LabCard {
                    Text("${match.title} (${match.matchScorePercent}%)", style = MaterialTheme.typography.titleSmall)
                    Text(match.categoryBadge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(match.rationale, style = MaterialTheme.typography.bodySmall)
                    Text(match.nextConcreteStep, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    OutlinedButton(
                        onClick = {
                            val created = onCreateProject(
                                match.title,
                                "money_entrepreneurship",
                                if (isId) "Aksi Peluang Nyata" else "Opportunity Action",
                                listOf(match.nextConcreteStep, if (isId) "Tinjau kemajuan 7 hari di Studio #14" else "Review 7-day progress in Studio #14"),
                            )
                            if (created) {
                                onShowNotice(if (isId) "Peluang diubah menjadi proyek di Studio #14." else "Opportunity converted to project in Studio #14.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("radar_to_project_${match.id}"),
                    ) {
                        Text(if (isId) "Jadikan Proyek (#14)" else "Convert to Project (#14)")
                    }
                }
            }
        }
        ExpansionLabId.KNOWLEDGE_TO_ACTION_AUTOMATION -> {
            var pendingProposal by remember { mutableStateOf<KnowledgeToActionProposal?>(null) }
            val proposals = remember(
                lang,
                state.activity.storedSimulations,
                state.activity.decisionSimulations,
                state.activity.calibrationEntries,
                state.activity.vaultNotes,
            ) {
                CrossModuleIntelligenceEngine.buildProposalsFromActivity(lang, state.activity)
            }
            EpistemicNoticeBanner(
                text = if (isId) "Semua jembatan Pengetahuan-ke-Aksi memerlukan konfirmasi eksplisit Anda sebelum membuat tugas." else "Every Knowledge-to-Action bridge requires your explicit confirmation before creating project tasks.",
            )
            proposals.forEach { prop ->
                LabCard {
                    Text(prop.sourceLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(prop.targetGoalTitle, style = MaterialTheme.typography.titleSmall)
                    prop.suggestedSteps.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    Button(
                        onClick = { pendingProposal = prop },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text(if (isId) "Konversi ke Proyek" else "Convert to Project")
                    }
                }
            }
            ConfirmDialog(
                open = pendingProposal != null,
                title = if (isId) "Konfirmasi Buat Proyek" else "Confirm Project Creation",
                body = pendingProposal?.targetGoalTitle.orEmpty(),
                confirmLabel = if (isId) "Buat Proyek" else "Create Project",
                cancelLabel = state.strings.settingsDeleteDialogCancel,
                onCancel = { pendingProposal = null },
                onConfirm = {
                    pendingProposal?.let(onConfirmProposalToProject)
                    pendingProposal = null
                    onShowNotice(if (isId) "Proyek dibuat di Execution Studio" else "Project created in Execution Studio")
                },
            )
        }
        else -> {
            // INTELLIGENCE_BENCHMARK_OVER_TIME & BENCHMARK_SELF_ASSESSMENT
            LabCard(tinted = true) {
                Text(if (isId) "Benchmark Kecerdasan Terukur Sepanjang Waktu" else "Longitudinal Intelligence Benchmark", style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = {
                        onRecordBenchmark()
                        onShowNotice(if (isId) "Cuplikan benchmark tersimpan" else "Benchmark snapshot recorded")
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Rekam Cuplikan Benchmark Sekarang" else "Capture Benchmark Snapshot Now")
                }
            }
            if (state.activity.benchmarkSnapshots.isEmpty()) {
                StudioEmptyStateCard(
                    title = if (isId) "Belum Ada Cuplikan Benchmark" else "No Benchmark Snapshots Yet",
                    subtitle = if (isId) {
                        "Rekam cuplikan pertama sekarang untuk mulai membandingkan retensi, kompetensi bukti, dan Skor Brier dari waktu ke waktu."
                    } else {
                        "Capture your first snapshot above to track retention, verified skill competence, and Brier calibration over time."
                    },
                )
            }
            state.activity.benchmarkSnapshots.forEach { snap ->
                LabCard {
                    Text(
                        if (isId) "Retensi: ${snap.retainedOrMasteredCount} • Kompetensi: ${snap.competenceSkillCount} • Tindak Lanjut: ${snap.actionFollowThroughPercent}%"
                        else "Retained: ${snap.retainedOrMasteredCount} • Competent Skills: ${snap.competenceSkillCount} • Follow-Through: ${snap.actionFollowThroughPercent}%",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        "Brier: ${snap.calibrationBrierScore ?: "—"} (${snap.resolvedCalibrationsCount} resolved) • Topics: ${snap.completedTopicsCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
