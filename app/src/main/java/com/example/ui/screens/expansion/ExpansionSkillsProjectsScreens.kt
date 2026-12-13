package com.example.ui.screens.expansion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.connectivity.ConnectivityState
import com.example.expansion.CrossModuleIntelligenceEngine
import com.example.expansion.ExpansionContentLibrary
import com.example.integrations.launchCalendarSchedule
import com.example.integrations.launchGmailDraft
import com.example.knowledge.OpenKnowledgeRepository
import com.example.model.AppLanguage
import com.example.projects.ProjectTaskStatus
import com.example.skills.SkillProgressionTier
import com.example.skills.localizedLabel
import com.example.skills.localizedRationale
import com.example.ui.CuyaUiState
import com.example.ui.components.ComparisonVisualCard
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.OpenKnowledgeExplorerCard
import kotlin.math.roundToInt

@Composable
fun SkillForgeLab(
    state: CuyaUiState,
    isBenchmarkAuditMode: Boolean = false,
    onSetSelfRating: (String, Int) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID

    EpistemicNoticeBanner(
        text = if (isBenchmarkAuditMode) {
            if (isId) {
                "Audit Kesenjangan Benchmark (#30): membandingkan penilaian diri terhadap bukti terverifikasi untuk mendeteksi overestimasi atau rendah diri."
            } else {
                "Benchmark & Self-Assessment Gap Audit (#30): compares self-ratings against verified evidence tiers to surface overestimation or undervaluation."
            }
        } else {
            if (isId) {
                "Skill Forge menghitung tahap kompetensi secara ketat dari bukti nyata (kuis, simulasi, eksperimen, review, milestone)—nilai diri sendiri tidak pernah menggelembungkan tahap Mastery."
            } else {
                "Skill Forge computes progression strictly from verified evidence (quizzes, simulations, evaluated experiments, strong reviews, milestones)—self-ratings never inflate Mastery."
            }
        },
    )

    if (isBenchmarkAuditMode) {
        val competentCount = state.skillAssessments.count { it.second.tier.ordinal >= SkillProgressionTier.PRACTICE.ordinal }
        val overEstimateCount = state.skillAssessments.count { (_, res) ->
            (res.selfAssessmentPercent ?: 0) >= 65 && res.tier.ordinal <= SkillProgressionTier.EXPOSURE.ordinal
        }
        LabCard(tinted = true) {
            Text(
                text = if (isId) "Ringkasan Audit Diri vs Bukti" else "Self-Assessment vs. Evidence Summary",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = if (isId) {
                    "Keterampilan tahap Praktik+: $competentCount/${state.skillAssessments.size} • Potensi overestimasi tanpa bukti: $overEstimateCount"
                } else {
                    "Skills at Practice+ tier: $competentCount/${state.skillAssessments.size} • Unverified high self-ratings: $overEstimateCount"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }

    state.skillAssessments.forEach { (def, result) ->
        val progress = when (result.tier) {
            SkillProgressionTier.NOT_EXPOSED -> 0f
            SkillProgressionTier.EXPOSURE -> 0.2f
            SkillProgressionTier.PARTICIPATION -> 0.4f
            SkillProgressionTier.PRACTICE -> 0.6f
            SkillProgressionTier.DEMONSTRATED_COMPETENCE -> 0.82f
            SkillProgressionTier.MASTERY -> 1f
        }
        var sliderVal by rememberSaveable(def.skillId, result.selfAssessmentPercent) {
            mutableIntStateOf(result.selfAssessmentPercent ?: 30)
        }
        val evidencePercent = (progress * 100f).roundToInt()
        val gap = sliderVal - evidencePercent
        LabCard {
            Text(if (isId) def.titleId else def.titleEn, style = MaterialTheme.typography.titleMedium)
            Text(
                "${result.tier.localizedLabel(lang)} • ${if (isId) "Bukti" else "Evidence"}: ${result.evidenceCount} • ${if (isId) "Praktik" else "Practice"}: ${result.verifiedPracticeCount}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            ComparisonVisualCard(
                title = if (isId) "Bukti Terverifikasi vs Persepsi Diri" else "Verified Evidence vs Self-Perception",
                leftLabel = if (isId) "Bukti Terverifikasi" else "Verified Evidence",
                leftRatio = progress,
                leftValueText = "${evidencePercent}%",
                rightLabel = if (isId) "Skala Diri" else "Self-Rating",
                rightRatio = (sliderVal / 100f).coerceIn(0f, 1f),
                rightValueText = "$sliderVal%",
                accessibleCalmMode = state.preferences.accessibleCalmMode,
            )
            if (isBenchmarkAuditMode) {
                val gapLabel = when {
                    gap >= 30 && result.tier.ordinal <= SkillProgressionTier.EXPOSURE.ordinal ->
                        if (isId) "Celah: Penilaian diri +${gap}% di atas bukti terverifikasi" else "Gap: Self-rating +${gap}% above verified evidence"
                    gap <= -20 ->
                        if (isId) "Terverifikasi kuat: Bukti melampaui persepsi diri" else "Underestimated: Verified evidence exceeds self-rating"
                    else ->
                        if (isId) "Selaras dengan bukti saat ini ($evidencePercent%)" else "Aligned with current verified evidence ($evidencePercent%)"
                }
                Text(gapLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            }
            Text(result.localizedRationale(lang), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = (if (isId) "Kalibrasi Penilaian Diri: " else "Self-Rating Check: ") + "$sliderVal%",
                style = MaterialTheme.typography.labelSmall,
            )
            Slider(
                value = sliderVal.toFloat(),
                onValueChange = { sliderVal = it.roundToInt() },
                onValueChangeFinished = { onSetSelfRating(def.skillId, sliderVal) },
                valueRange = 0f..100f,
            )
        }
    }
}

@Composable
fun ResearchAndFactCheckLab(
    state: CuyaUiState,
    openKnowledgeRepository: OpenKnowledgeRepository,
    connectivity: ConnectivityState,
    studioResponse: com.example.intelligence.ReasoningResponse? = null,
    onDispatchIntelligence: (String) -> Unit = {},
    onSaveBriefToVault: (com.example.intelligence.ReasoningResponse, String) -> Unit = { _, _ -> },
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var claimToCheck by rememberSaveable { mutableStateOf("") }

    LabCard {
        Text(if (isId) "Uji Klaim via CUYA Intelligence Core" else "Check a Claim via CUYA Intelligence Core", style = MaterialTheme.typography.titleSmall)
        OutlinedTextField(
            value = claimToCheck,
            onValueChange = { claimToCheck = it },
            placeholder = { Text(if (isId) "Masukkan klaim atau pertanyaan riset untuk diperiksa..." else "Enter a claim or research question to verify...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("research_claim_input"),
        )
        IntelligenceCoreBriefCard(
            title = if (isId) "Kerangka Verifikasi & Bukti" else "Evidence & Hypothesis Verification",
            actionLabel = if (isId) "Audit Klaim & Pertanyaan Riset" else "Run Evidence & Hypothesis Check",
            response = studioResponse,
            language = lang,
            onRunIntelligence = {
                onDispatchIntelligence(claimToCheck.ifBlank { if (isId) "klaim viral tanpa sumber primer" else "viral claim lacking primary sources" })
            },
            onSaveBriefToVault = { resp -> onSaveBriefToVault(resp, "digital_intelligence") },
            actionTag = "research_intel_button",
        )
    }

    ExpansionContentLibrary.factCheckExercises.forEach { fc ->
        var revealed by rememberSaveable(fc.id) { mutableStateOf(false) }
        LabCard {
            Text(if (isId) fc.claimId else fc.claimEn, style = MaterialTheme.typography.titleSmall)
            OutlinedButton(onClick = { revealed = !revealed }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (revealed) (if (isId) "Sembunyikan Audit" else "Hide Audit") else (if (isId) "Periksa Red Flags & Bacaan Lateral" else "Reveal Red Flags & Lateral Checks"))
            }
            if (revealed) {
                (if (isId) fc.redFlagsId else fc.redFlagsEn).forEach {
                    Text("• $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                }
                (if (isId) fc.lateralChecksId else fc.lateralChecksEn).forEach {
                    Text("✓ $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }

    OpenKnowledgeExplorerCard(
        repository = openKnowledgeRepository,
        connectivity = connectivity,
        language = lang,
        onlineEnabled = state.preferences.onlineExplorerEnabled,
    )
}

@Composable
fun ProjectExecutionStudioLab(
    state: CuyaUiState,
    onCreateProject: (String, String, String, List<String>) -> Boolean,
    onUpdateTaskStatus: (String, String, ProjectTaskStatus, String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    val context = LocalContext.current

    var goalTitle by rememberSaveable { mutableStateOf("") }
    var milestoneTitle by rememberSaveable { mutableStateOf("") }
    var taskLines by rememberSaveable { mutableStateOf("") }
    var selectedDomain by rememberSaveable { mutableStateOf("money_entrepreneurship") }
    var confirmExternalKind by rememberSaveable { mutableStateOf<Pair<String, String>?>(null) }
    var blockingTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var obstacleNoteDraft by rememberSaveable { mutableStateOf("") }

    LabPillRow(
        items = state.categories.map { it.id to it.title },
        selectedKey = selectedDomain,
        onSelect = { selectedDomain = it },
    )

    LabCard {
        Text(if (isId) "Buat Proyek & Rantai Dependensi" else "Create Project & Dependency Chain", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = goalTitle,
            onValueChange = { goalTitle = it },
            label = { Text(if (isId) "Tujuan Proyek" else "Project Goal") },
            modifier = Modifier.fillMaxWidth().testTag("project_goal_input"),
        )
        OutlinedTextField(
            value = milestoneTitle,
            onValueChange = { milestoneTitle = it },
            label = { Text(if (isId) "Nama Milestone" else "Milestone Title") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = taskLines,
            onValueChange = { taskLines = it },
            label = { Text(if (isId) "Langkah berurutan (1 baris = 1 tugas)" else "Ordered tasks (1 per line)") },
            modifier = Modifier.fillMaxWidth().testTag("project_tasks_input"),
        )
        Button(
            onClick = {
                val lines = taskLines.lines().map { it.trim() }.filter { it.isNotEmpty() }
                if (onCreateProject(goalTitle, selectedDomain, milestoneTitle, lines)) {
                    goalTitle = ""
                    milestoneTitle = ""
                    taskLines = ""
                    onShowNotice(if (isId) "Proyek dibuat dengan validasi graf bebas-siklus" else "Project created with cycle-validated task graph")
                } else {
                    onShowNotice(if (isId) "Isi tujuan dan minimal 1 tugas." else "Provide goal and at least 1 task.")
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("project_create_button"),
        ) {
            Text(if (isId) "Buat Proyek" else "Create Project")
        }
    }

    if (state.activity.storedProjects.isEmpty()) {
        StudioEmptyStateCard(
            title = if (isId) "Belum Ada Proyek Aktif" else "No Active Projects Yet",
            subtitle = if (isId) {
                "Ubah ide menjadi langkah berurutan bebas-siklus atau isi contoh proyek awal untuk mencoba rantai dependensi."
            } else {
                "Turn a goal into an ordered dependency chain or prefill a starter project template to try it out."
            },
            actionLabel = if (isId) "Isi Contoh Proyek Awal" else "Prefill Starter Project",
            onAction = {
                selectedDomain = "money_entrepreneurship"
                goalTitle = if (isId) "Audit Arus Kas Mingguan 14 Hari" else "14-Day Weekly Cashflow Audit"
                milestoneTitle = if (isId) "Validasi Saldo & Margin" else "Ledger & Margin Baseline"
                taskLines = if (isId) {
                    "Catat pengeluaran 7 hari terakhir\nPisahkan kategori pokok vs opsional\nTinjau peluang hemat teratas"
                } else {
                    "Log last 7 days of expenses\nSeparate essentials from discretionary items\nReview top 1 savings lever"
                }
                onShowNotice(if (isId) "Contoh proyek diisi—ketuk Buat Proyek." else "Starter template prefilled—tap Create Project.")
            },
        )
    }

    state.activity.storedProjects.values.sortedByDescending { it.updatedAtEpochMs }.forEach { proj ->
        val snap = remember(proj) { CrossModuleIntelligenceEngine.computeProjectSnapshot(proj) }
        LabCard(tinted = true) {
            Text(proj.goalTitle, style = MaterialTheme.typography.titleMedium)
            Text(
                "${domainDisplayName(proj.domainId, lang)} • ${snap.completedTasks}/${snap.totalTasks} (${snap.completionPercent}%)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            LinearProgressIndicator(progress = { snap.completionPercent / 100f }, modifier = Modifier.fillMaxWidth())

            proj.tasks.forEach { task ->
                val isReady = task.taskId in snap.readyTaskIds || task.statusKey == ProjectTaskStatus.IN_PROGRESS.name
                val isBlocked = task.statusKey == ProjectTaskStatus.BLOCKED.name
                val statusEnum = ProjectTaskStatus.entries.find { it.name == task.statusKey } ?: ProjectTaskStatus.TODO
                LabCard {
                    Text("${task.title} [${projectTaskStatusLabel(statusEnum, lang)}]", style = MaterialTheme.typography.labelLarge)
                    if (isBlocked && task.obstacleNote.isNotBlank()) {
                        Text(task.obstacleNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (isBlocked) {
                            Button(
                                onClick = {
                                    onUpdateTaskStatus(proj.projectId, task.taskId, ProjectTaskStatus.TODO, "")
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) {
                                Text(if (isId) "Buka Hambatan & Lanjut" else "Unblock & Resume")
                            }
                        } else if (task.statusKey != ProjectTaskStatus.DONE.name) {
                            if (task.statusKey == ProjectTaskStatus.TODO.name && isReady) {
                                OutlinedButton(
                                    onClick = { onUpdateTaskStatus(proj.projectId, task.taskId, ProjectTaskStatus.IN_PROGRESS, "") },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                ) {
                                    Text(if (isId) "Mulai" else "Start")
                                }
                            }
                            Button(
                                enabled = isReady,
                                onClick = { onUpdateTaskStatus(proj.projectId, task.taskId, ProjectTaskStatus.DONE, "") },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) {
                                Text(if (isId) "Selesai" else "Mark Done")
                            }
                            OutlinedButton(
                                onClick = {
                                    obstacleNoteDraft = ""
                                    blockingTarget = proj.projectId to task.taskId
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) {
                                Text(if (isId) "Terhambat" else "Blocked")
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { confirmExternalKind = "CALENDAR" to proj.goalTitle },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Jadwal Kalender" else "Calendar Handoff")
                }
                OutlinedButton(
                    onClick = { confirmExternalKind = "EMAIL" to proj.goalTitle },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Draf Email" else "Email Draft")
                }
                OutlinedButton(
                    onClick = { onDeleteProject(proj.projectId) },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Hapus" else "Delete")
                }
            }
        }
    }

    val pendingObstacle = blockingTarget
    if (pendingObstacle != null) {
        AlertDialog(
            onDismissRequest = { blockingTarget = null },
            title = { Text(if (isId) "Catat Hambatan Tugas" else "Log Task Obstacle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isId) {
                            "Tuliskan hambatan nyata agar Anda bisa menyelesaikannya nanti."
                        } else {
                            "Capture the specific blocker so you can resolve it intentionally."
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = obstacleNoteDraft,
                        onValueChange = { obstacleNoteDraft = it },
                        label = { Text(if (isId) "Catatan hambatan (opsional)" else "Obstacle note (optional)") },
                        modifier = Modifier.fillMaxWidth().testTag("project_obstacle_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val (projId, taskId) = pendingObstacle
                        val note = obstacleNoteDraft.trim().ifBlank {
                            if (isId) "Hambatan dicatat" else "Obstacle noted"
                        }
                        onUpdateTaskStatus(projId, taskId, ProjectTaskStatus.BLOCKED, note)
                        blockingTarget = null
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Simpan Hambatan" else "Save Blocker")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { blockingTarget = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(state.strings.settingsDeleteDialogCancel)
                }
            },
        )
    }

    val pendingExternal = confirmExternalKind
    ConfirmDialog(
        open = pendingExternal != null,
        title = if (isId) "Konfirmasi Aksi Eksternal" else "Confirm External App Handoff",
        body = if (isId) {
            "CUYA tidak pernah mengirim data secara diam-diam. Membuka aplikasi eksternal untuk '${pendingExternal?.second.orEmpty()}'?"
        } else {
            "CUYA never sends data silently. Open external app for '${pendingExternal?.second.orEmpty()}'?"
        },
        confirmLabel = if (isId) "Buka Aplikasi" else "Open App",
        cancelLabel = state.strings.settingsDeleteDialogCancel,
        onCancel = { confirmExternalKind = null },
        onConfirm = {
            val (kind, title) = pendingExternal!!
            val ok = if (kind == "CALENDAR") {
                launchCalendarSchedule(context, "CUYA: $title", title, 30)
            } else {
                launchGmailDraft(context, "CUYA Project Plan: $title", title)
            }
            if (!ok) {
                onShowNotice(if (isId) "Tidak ada aplikasi tujuan tersedia." else "No compatible app found on device.")
            }
            confirmExternalKind = null
        },
    )
}

@Composable
fun CareerAndCulturalAndMediaLabs(
    state: CuyaUiState,
    labKind: String,
    onSetSkillSelfRating: (String, Int) -> Unit = { _, _ -> },
    onCreateProject: (String, String, String, List<String>) -> Boolean = { _, _, _, _ -> false },
    onSaveVaultNote: (String, String, String, List<String>) -> Unit = { _, _, _, _ -> },
    onShowNotice: (String) -> Unit = {},
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    when (labKind) {
        "CAREER" -> {
            EpistemicNoticeBanner(
                text = if (isId) "Panduan kemampuan karier edukatif—hindari ketergantungan pada klaim sensasional." else "Educational skill resilience tracks—grounded against hype or guaranteed placement claims.",
            )
            ExpansionContentLibrary.careerTracks.forEach { track ->
                val linkedAssessment = state.skillAssessments.find { (def, _) -> def.skillId == track.linkedSkillId }
                val linkedResult = linkedAssessment?.second
                var readinessSlider by rememberSaveable(track.id, linkedResult?.selfAssessmentPercent) {
                    mutableIntStateOf(linkedResult?.selfAssessmentPercent ?: 40)
                }
                LabCard {
                    Text(if (isId) track.titleId else track.titleEn, style = MaterialTheme.typography.titleMedium)
                    if (linkedResult != null) {
                        Text(
                            text = "${if (isId) "Tahap Bukti" else "Verified Tier"}: ${linkedResult.tier.localizedLabel(lang)} (${linkedResult.evidenceCount} ${if (isId) "bukti" else "evidence"})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Text(if (isId) track.coreHumanEdgeId else track.coreHumanEdgeEn, style = MaterialTheme.typography.bodySmall)
                    Text(
                        (if (isId) "Kebiasaan Verifikasi: " else "Verification Habit: ") +
                            (if (isId) track.verificationHabitId else track.verificationHabitEn),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${if (isId) "Kesiapan Saat Ini" else "Current Readiness Check"}: $readinessSlider%",
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Slider(
                        value = readinessSlider.toFloat(),
                        onValueChange = { readinessSlider = it.roundToInt() },
                        onValueChangeFinished = { onSetSkillSelfRating(track.linkedSkillId, readinessSlider) },
                        valueRange = 0f..100f,
                    )
                    OutlinedButton(
                        onClick = {
                            val trackTitle = if (isId) track.titleId else track.titleEn
                            val habit = if (isId) track.verificationHabitId else track.verificationHabitEn
                            val created = onCreateProject(
                                if (isId) "Latihan Karier: $trackTitle" else "Career Practice: $trackTitle",
                                "money_entrepreneurship",
                                if (isId) "Bukti Praktik Terverifikasi" else "Verified Practice Evidence",
                                listOf(habit, if (isId) "Dokumentasikan 1 studi kasus nyata di Vault" else "Document 1 real case artifact in Vault"),
                            )
                            if (created) {
                                onShowNotice(if (isId) "Proyek latihan karier dibuat di Studio #14." else "Career practice project created in Studio #14.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("career_to_project_${track.id}"),
                    ) {
                        Text(if (isId) "Latih di Project Studio (#14)" else "Practice in Project Studio (#14)")
                    }
                }
            }
        }
        "CULTURAL" -> {
            ExpansionContentLibrary.culturalScenarios.forEach { scen ->
                var practiceDraft by rememberSaveable(scen.id) { mutableStateOf("") }
                LabCard {
                    Text(if (isId) scen.titleId else scen.titleEn, style = MaterialTheme.typography.titleMedium)
                    Text(if (isId) scen.contextId else scen.contextEn, style = MaterialTheme.typography.bodySmall)
                    LabCard(tinted = true) {
                        Text("ID: ${scen.diplomaticIdPhrase}", style = MaterialTheme.typography.bodySmall)
                        Text("EN: ${scen.directEnPhrase}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(if (isId) scen.nuanceNoteId else scen.nuanceNoteEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    OutlinedTextField(
                        value = practiceDraft,
                        onValueChange = { practiceDraft = it },
                        label = { Text(if (isId) "Tulis versi kalimat Anda sendiri" else "Draft your own adaptive phrasing") },
                        modifier = Modifier.fillMaxWidth().testTag("cultural_draft_${scen.id}"),
                    )
                    Button(
                        onClick = {
                            if (practiceDraft.trim().length < 6) {
                                onShowNotice(if (isId) "Tulis minimal 6 karakter kalimat latihan Anda." else "Write at least 6 characters in your practice draft.")
                            } else {
                                val title = if (isId) scen.titleId else scen.titleEn
                                onSaveVaultNote(
                                    if (isId) "Latihan Lintas Budaya: $title" else "Cultural Phrasing: $title",
                                    "Draft: ${practiceDraft.trim()}\nID Reference: ${scen.diplomaticIdPhrase}\nEN Reference: ${scen.directEnPhrase}",
                                    "life_personal_development",
                                    listOf("cultural-intelligence", "communication"),
                                )
                                practiceDraft = ""
                                onShowNotice(if (isId) "Latihan kalimat disimpan ke Vault." else "Phrasing practice saved to Vault.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text(if (isId) "Simpan Latihan ke Vault" else "Save Practice to Vault")
                    }
                }
            }
        }
        else -> {
            EpistemicNoticeBanner(
                text = if (isId) {
                    "PENTING: Modul ini adalah daftar periksa literasi media manusia—BUKAN detektor deepfake AI otomatis dan tidak mengklaim akurasi forensik."
                } else {
                    "HONESTY DISCLOSURE: This is a human media-literacy triage checklist—NOT an automated AI deepfake detector or forensic classifier."
                },
                isWarning = true,
            )
            ExpansionContentLibrary.mediaVerificationExercises.forEach { ex ->
                val clues = if (isId) ex.cluesId else ex.cluesEn
                var checkedMask by rememberSaveable(ex.id) { mutableIntStateOf(0) }
                val checkedCount = clues.indices.count { idx -> (checkedMask and (1 shl idx)) != 0 }
                LabCard {
                    Text(if (isId) ex.titleId else ex.titleEn, style = MaterialTheme.typography.titleMedium)
                    Text(if (isId) ex.scenarioId else ex.scenarioEn, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = if (isId) "Pemeriksaan Selesai: $checkedCount/${clues.size}" else "Checklist Verified: $checkedCount/${clues.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    clues.forEachIndexed { idx, clue ->
                        val isChecked = (checkedMask and (1 shl idx)) != 0
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    checkedMask = if (checked) checkedMask or (1 shl idx) else checkedMask and (1 shl idx).inv()
                                },
                            )
                            Text(clue, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        }
                    }
                    Text(if (isId) ex.guidanceId else ex.guidanceEn, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    OutlinedButton(
                        onClick = {
                            val title = if (isId) ex.titleId else ex.titleEn
                            val guidance = if (isId) ex.guidanceId else ex.guidanceEn
                            onSaveVaultNote(
                                if (isId) "Audit Media ($checkedCount/${clues.size}): $title" else "Media Audit ($checkedCount/${clues.size}): $title",
                                "${if (isId) ex.scenarioId else ex.scenarioEn}\n\nGuidance: $guidance",
                                "digital_intelligence",
                                listOf("media-literacy", "verification"),
                            )
                            onShowNotice(if (isId) "Audit literasi media diarsipkan ke Vault." else "Media audit archived to Vault.")
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text(if (isId) "Arsipkan Audit ke Vault" else "Archive Audit to Vault")
                    }
                }
            }
        }
    }
}
