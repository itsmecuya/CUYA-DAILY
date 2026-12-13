package com.example.ui.screens.expansion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
                "${result.tier.name} • ${if (isId) "Bukti" else "Evidence"}: ${result.evidenceCount} • ${if (isId) "Praktik" else "Practice"}: ${result.verifiedPracticeCount}",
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
            Text(result.rationale, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                LabCard {
                    Text("${task.title} [${task.statusKey}]", style = MaterialTheme.typography.labelLarge)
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
                            Button(
                                enabled = isReady,
                                onClick = { onUpdateTaskStatus(proj.projectId, task.taskId, ProjectTaskStatus.DONE, "") },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            ) {
                                Text(if (isId) "Selesai" else "Mark Done")
                            }
                            OutlinedButton(
                                onClick = {
                                    onUpdateTaskStatus(
                                        proj.projectId,
                                        task.taskId,
                                        ProjectTaskStatus.BLOCKED,
                                        if (isId) "Hambatan dicatat" else "Obstacle noted",
                                    )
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
    lang: AppLanguage,
    labKind: String,
) {
    val isId = lang == AppLanguage.ID
    when (labKind) {
        "CAREER" -> {
            EpistemicNoticeBanner(
                text = if (isId) "Panduan kemampuan karier edukatif—hindari ketergantungan pada klaim sensasional." else "Educational skill resilience tracks—grounded against hype or guaranteed placement claims.",
            )
            ExpansionContentLibrary.careerTracks.forEach { track ->
                LabCard {
                    Text(if (isId) track.titleId else track.titleEn, style = MaterialTheme.typography.titleMedium)
                    Text(if (isId) track.coreHumanEdgeId else track.coreHumanEdgeEn, style = MaterialTheme.typography.bodySmall)
                    Text(
                        (if (isId) "Kebiasaan Verifikasi: " else "Verification Habit: ") +
                            (if (isId) track.verificationHabitId else track.verificationHabitEn),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        "CULTURAL" -> {
            ExpansionContentLibrary.culturalScenarios.forEach { scen ->
                LabCard {
                    Text(if (isId) scen.titleId else scen.titleEn, style = MaterialTheme.typography.titleMedium)
                    Text(if (isId) scen.contextId else scen.contextEn, style = MaterialTheme.typography.bodySmall)
                    LabCard(tinted = true) {
                        Text("ID: ${scen.diplomaticIdPhrase}", style = MaterialTheme.typography.bodySmall)
                        Text("EN: ${scen.directEnPhrase}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(if (isId) scen.nuanceNoteId else scen.nuanceNoteEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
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
                LabCard {
                    Text(if (isId) ex.titleId else ex.titleEn, style = MaterialTheme.typography.titleMedium)
                    Text(if (isId) ex.scenarioId else ex.scenarioEn, style = MaterialTheme.typography.bodySmall)
                    (if (isId) ex.cluesId else ex.cluesEn).forEach {
                        Text("• $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                    Text(if (isId) ex.guidanceId else ex.guidanceEn, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
