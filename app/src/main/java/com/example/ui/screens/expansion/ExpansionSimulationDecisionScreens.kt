package com.example.ui.screens.expansion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import com.example.expansion.CrossModuleIntelligenceEngine
import com.example.expansion.DecisionMatrixCriterion
import com.example.expansion.ExpansionCatalog
import com.example.model.AppLanguage
import com.example.model.CalibrationOutcomeStatus
import com.example.simulation.SimulationDomainType
import com.example.ui.CuyaUiState
import com.example.ui.components.ComparisonVisualCard
import kotlin.math.roundToInt

@Composable
fun LifeSimulatorLab(
    state: CuyaUiState,
    initialDomainFilter: SimulationDomainType? = null,
    onStepSimulation: (String, String?) -> Unit,
    onResetSimulation: (String) -> Unit,
    onSaveReflection: (String, String) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    val sims = remember(lang) { ExpansionCatalog.localizedSimulations(lang) }
    val initialId = remember(initialDomainFilter, sims) {
        sims.find { it.domainType == initialDomainFilter }?.simulationId ?: sims.first().simulationId
    }
    var selectedSimId by rememberSaveable(initialId) { mutableStateOf(initialId) }
    val def = remember(sims, selectedSimId) { sims.find { it.simulationId == selectedSimId } ?: sims.first() }
    val stored = state.activity.storedSimulations[def.simulationId]

    LabPillRow(
        items = sims.map { it.simulationId to simDomainLabel(it.domainType, lang) },
        selectedKey = def.simulationId,
        onSelect = { selectedSimId = it },
    )

    EpistemicNoticeBanner(def.educationalNonAdvisoryNotice, isWarning = true)

    LabCard {
        Text(def.title, style = MaterialTheme.typography.titleMedium)
        Text(if (isId) "Asumsi Eksplisit:" else "Explicit Assumptions:", style = MaterialTheme.typography.labelLarge)
        def.assumptions.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        def.constraintsDescription.forEach { Text("• $it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary) }

        val vars = stored?.variables ?: def.variables.associate { it.key to it.initialValue }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            def.variables.forEach { spec ->
                val v = vars[spec.key] ?: spec.initialValue
                LabCard(tinted = true, modifier = Modifier.weight(1f)) {
                    Text("${((v * 10.0).roundToInt() / 10.0)}${spec.unit}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(spec.label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        if (stored == null) {
            Button(
                onClick = { onStepSimulation(def.simulationId, null) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("start_sim_button"),
            ) {
                Text(if (isId) "Mulai Simulasi" else "Start Simulation")
            }
        } else if (!stored.isCompleted && stored.currentNodeId != null) {
            val node = def.nodes.find { it.nodeId == stored.currentNodeId }
            if (node != null) {
                Text(node.prompt, style = MaterialTheme.typography.bodyMedium)
                node.options.forEach { opt ->
                    LabCard(tinted = true) {
                        Text(opt.label, style = MaterialTheme.typography.labelLarge)
                        Text(
                            (if (opt.reversible) (if (isId) "Reversible • " else "Reversible • ") else (if (isId) "Sulit Dibalik • " else "Hard to Reverse • ")) + opt.uncertaintyNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { onStepSimulation(def.simulationId, opt.optionId) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sim_opt_${opt.optionId}"),
                        ) {
                            Text(if (isId) "Pilih Langkah Ini" else "Choose This Branch")
                        }
                    }
                }
            }
        } else {
            Text(if (isId) "Simulasi Selesai" else "Simulation Complete", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            if (stored.constraintViolations.isNotEmpty()) {
                EpistemicNoticeBanner(stored.constraintViolations.joinToString("\n"), isWarning = true)
            }
            stored.steps.forEachIndexed { idx, step ->
                Text("${idx + 1}. ${step.consequenceSummary}", style = MaterialTheme.typography.bodySmall)
            }
            var reflection by rememberSaveable(def.simulationId, stored.reflectionNote) { mutableStateOf(stored.reflectionNote) }
            OutlinedTextField(
                value = reflection,
                onValueChange = { reflection = it },
                placeholder = { Text(if (isId) "Catatan pelajaran atau trade-off..." else "Takeaway or trade-off note...") },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (reflection.isBlank()) {
                            onShowNotice(if (isId) "Tulis catatan refleksi terlebih dahulu." else "Write a takeaway note before saving.")
                        } else {
                            onSaveReflection(def.simulationId, reflection)
                            onShowNotice(if (isId) "Refleksi simulasi tersimpan" else "Simulation reflection saved")
                        }
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Simpan Refleksi" else "Save Reflection")
                }
                OutlinedButton(
                    onClick = { onResetSimulation(def.simulationId) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Ulangi" else "Restart")
                }
            }
        }
    }
}

@Composable
fun DecisionIntelligenceLab(
    state: CuyaUiState,
    studioResponse: com.example.intelligence.ReasoningResponse? = null,
    onDispatchIntelligence: (String) -> Unit = {},
    onSaveBriefToVault: (com.example.intelligence.ReasoningResponse, String) -> Unit = { _, _ -> },
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var optionA by rememberSaveable { mutableStateOf(if (isId) "Opsi Konservatif" else "Low-Risk Path") }
    var optionB by rememberSaveable { mutableStateOf(if (isId) "Opsi Ekspansi" else "Stretch Path") }
    var impactA by rememberSaveable { mutableIntStateOf(4) }
    var impactB by rememberSaveable { mutableIntStateOf(5) }
    var riskA by rememberSaveable { mutableIntStateOf(5) }
    var riskB by rememberSaveable { mutableIntStateOf(2) }
    var timeA by rememberSaveable { mutableIntStateOf(4) }
    var timeB by rememberSaveable { mutableIntStateOf(3) }
    var twoWayDoor by rememberSaveable { mutableStateOf(true) }

    val eval = remember(optionA, optionB, impactA, impactB, riskA, riskB, timeA, timeB, twoWayDoor, lang) {
        CrossModuleIntelligenceEngine.evaluateDecisionMatrix(
            optionALabel = optionA,
            optionBLabel = optionB,
            criteria = listOf(
                DecisionMatrixCriterion(if (isId) "Dampak" else "Impact", 5, impactA, impactB),
                DecisionMatrixCriterion(if (isId) "Keamanan Risiko" else "Downside Safety", 4, riskA, riskB),
                DecisionMatrixCriterion(if (isId) "Kecepatan Uji" else "Speed to Test", 3, timeA, timeB),
            ),
            isTwoWayDoor = twoWayDoor,
            language = lang,
        )
    }

    LabCard {
        Text(if (isId) "Matriks Bobot & Pre-Mortem Keputusan" else "Weighted Decision Matrix & Pre-Mortem", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = optionA, onValueChange = { optionA = it }, label = { Text("A") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = optionB, onValueChange = { optionB = it }, label = { Text("B") }, modifier = Modifier.weight(1f))
        }
        ScoreSliderRow(if (isId) "Dampak (A=$impactA vs B=$impactB)" else "Impact (A=$impactA vs B=$impactB)", impactA, { impactA = it }, impactB, { impactB = it })
        ScoreSliderRow(if (isId) "Keamanan (A=$riskA vs B=$riskB)" else "Safety (A=$riskA vs B=$riskB)", riskA, { riskA = it }, riskB, { riskB = it })
        ScoreSliderRow(if (isId) "Kecepatan (A=$timeA vs B=$timeB)" else "Speed (A=$timeA vs B=$timeB)", timeA, { timeA = it }, timeB, { timeB = it })
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (isId) "Keputusan mudah dibalik (two-way door)?" else "Reversible decision (two-way door)?", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Switch(checked = twoWayDoor, onCheckedChange = { twoWayDoor = it })
        }
    }

    LabCard(tinted = true) {
        Text("${eval.winnerLabel} (${eval.optionATotal} vs ${eval.optionBTotal})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(eval.reversibilityNote, style = MaterialTheme.typography.bodySmall)
        Text(eval.preMortemPrompt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
    }

    IntelligenceCoreBriefCard(
        title = if (isId) "Bantuan Trade-Off Intelligence Core" else "Intelligence Core Trade-Off Assist",
        actionLabel = if (isId) "Tinjau Trade-Off Keputusan" else "Analyze Decision Trade-Offs",
        response = studioResponse,
        language = lang,
        onRunIntelligence = {
            onDispatchIntelligence("$optionA vs $optionB (twoWayDoor=$twoWayDoor)")
        },
        onSaveBriefToVault = { resp -> onSaveBriefToVault(resp, "thinking_decision_making") },
        actionTag = "decision_intel_button",
    )
}

@Composable
private fun ScoreSliderRow(
    label: String,
    aVal: Int,
    onA: (Int) -> Unit,
    bVal: Int,
    onB: (Int) -> Unit,
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Slider(value = aVal.toFloat(), onValueChange = { onA(it.roundToInt()) }, valueRange = 1f..5f, steps = 3, modifier = Modifier.weight(1f))
            Slider(value = bVal.toFloat(), onValueChange = { onB(it.roundToInt()) }, valueRange = 1f..5f, steps = 3, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun FinancialIntelligenceLab(state: CuyaUiState) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var incomeStr by rememberSaveable { mutableStateOf("8000000") }
    var essentialsStr by rememberSaveable { mutableStateOf("4500000") }
    var debtStr by rememberSaveable { mutableStateOf("1000000") }
    var savingsStr by rememberSaveable { mutableStateOf("12000000") }
    var contribStr by rememberSaveable { mutableStateOf("1500000") }
    var ratePercent by rememberSaveable { mutableIntStateOf(5) }

    val eval = remember(incomeStr, essentialsStr, debtStr, savingsStr, contribStr, ratePercent, lang) {
        CrossModuleIntelligenceEngine.evaluateFinancialModel(
            monthlyIncome = incomeStr.toDoubleOrNull() ?: 1.0,
            monthlyEssentials = essentialsStr.toDoubleOrNull() ?: 1.0,
            monthlyDebtPayment = debtStr.toDoubleOrNull() ?: 0.0,
            liquidSavings = savingsStr.toDoubleOrNull() ?: 0.0,
            monthlySavingsContribution = contribStr.toDoubleOrNull() ?: 0.0,
            expectedAnnualReturnPercent = ratePercent.toDouble(),
            language = lang,
        )
    }

    EpistemicNoticeBanner(eval.disclaimer, isWarning = true)

    LabCard {
        Text(if (isId) "Kalkulator Edukatif Arus Kas & Dana Darurat" else "Educational Cashflow & Runway Model", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = incomeStr, onValueChange = { incomeStr = it.filter(Char::isDigit) }, label = { Text(if (isId) "Pendapatan/bln" else "Income/mo") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = essentialsStr, onValueChange = { essentialsStr = it.filter(Char::isDigit) }, label = { Text(if (isId) "Kebutuhan Pokok" else "Essentials") }, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = debtStr, onValueChange = { debtStr = it.filter(Char::isDigit) }, label = { Text(if (isId) "Cicilan/bln" else "Debt/mo") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = savingsStr, onValueChange = { savingsStr = it.filter(Char::isDigit) }, label = { Text(if (isId) "Tabungan Likuid" else "Liquid Cash") }, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = contribStr, onValueChange = { contribStr = it.filter(Char::isDigit) }, label = { Text(if (isId) "Tabungan Rutin/bln" else "Monthly Save") }, modifier = Modifier.fillMaxWidth())
        Text((if (isId) "Asumsi imbal hasil tahunan (simulasi): " else "Simulated annual rate assumption: ") + "$ratePercent%", style = MaterialTheme.typography.labelSmall)
        Slider(value = ratePercent.toFloat(), onValueChange = { ratePercent = it.roundToInt() }, valueRange = 0f..12f, steps = 11)
    }

    LabCard(tinted = true) {
        Text(
            text = if (isId) "Runway Darurat: ${eval.emergencyRunwayMonths} bulan • Rasio Cicilan: ${eval.debtLoadPercent}% • Tabungan: ${eval.savingsRatePercent}%" else "Emergency Runway: ${eval.emergencyRunwayMonths} mo • Debt Load: ${eval.debtLoadPercent}% • Save Rate: ${eval.savingsRatePercent}%",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = if (isId) "Proyeksi 5 Tahun (model deterministik): ${eval.projectedFiveYearCompound}" else "5-Year Deterministic Projection: ${eval.projectedFiveYearCompound}",
            style = MaterialTheme.typography.bodyMedium,
        )
        ComparisonVisualCard(
            title = if (isId) "Visualisasi Rasio Tabungan vs Beban Cicilan" else "Savings Rate vs Debt Load Visual",
            leftLabel = if (isId) "Rasio Tabungan" else "Savings Rate",
            leftRatio = (eval.savingsRatePercent / 100f).coerceIn(0f, 1f),
            leftValueText = "${eval.savingsRatePercent}%",
            rightLabel = if (isId) "Beban Cicilan" else "Debt Load",
            rightRatio = (eval.debtLoadPercent / 100f).coerceIn(0f, 1f),
            rightValueText = "${eval.debtLoadPercent}%",
            accessibleCalmMode = state.preferences.accessibleCalmMode,
        )
        Text(eval.resilienceStatus, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun NegotiationAndCommunicationLab(
    state: CuyaUiState,
    onSaveVaultNote: (String, String, String, List<String>) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    var goalDraft by rememberSaveable { mutableStateOf("") }
    var batnaDraft by rememberSaveable { mutableStateOf("") }
    var counterpartNeedDraft by rememberSaveable { mutableStateOf("") }

    LabCard {
        Text(if (isId) "Kanvas Persiapan BATNA & Kepentingan" else "BATNA & Mutual-Interest Prep Canvas", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = goalDraft, onValueChange = { goalDraft = it }, label = { Text(if (isId) "Tujuan Inti Anda" else "Your Core Objective") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = batnaDraft, onValueChange = { batnaDraft = it }, label = { Text(if (isId) "Alternatif Terbaik Jika Tanpa Kesepakatan (BATNA)" else "Best Alternative (BATNA)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = counterpartNeedDraft, onValueChange = { counterpartNeedDraft = it }, label = { Text(if (isId) "Kepentingan Pihak Lain" else "Counterparty's Core Need") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                if (goalDraft.isNotBlank() && batnaDraft.isNotBlank()) {
                    val body = if (isId) {
                        "Tujuan: ${goalDraft.trim()}\nBATNA: ${batnaDraft.trim()}\nKebutuhan Pihak Lain: ${counterpartNeedDraft.trim()}"
                    } else {
                        "Goal: ${goalDraft.trim()}\nBATNA: ${batnaDraft.trim()}\nOther Side Need: ${counterpartNeedDraft.trim()}"
                    }
                    onSaveVaultNote(
                        if (isId) "Persiapan Negosiasi: ${goalDraft.trim().take(50)}" else "Negotiation Prep: ${goalDraft.trim().take(50)}",
                        body,
                        "money_entrepreneurship",
                        listOf("negotiation", "batna"),
                    )
                    goalDraft = ""
                    batnaDraft = ""
                    counterpartNeedDraft = ""
                    onShowNotice(if (isId) "Draf BATNA disimpan ke Vault" else "BATNA canvas saved to Vault")
                } else {
                    onShowNotice(if (isId) "Isi Tujuan Inti dan BATNA terlebih dahulu." else "Enter both your Core Objective and BATNA first.")
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(if (isId) "Simpan Kanvas ke Vault" else "Save Canvas to Vault")
        }
    }
}

@Composable
fun DecisionCalibrationJournalLab(
    state: CuyaUiState,
    onAddEntry: (String, String, String, Int, String, String, String) -> Result<Unit>,
    onResolveEntry: (String, CalibrationOutcomeStatus, String) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val lang = state.preferences.language
    val isId = lang == AppLanguage.ID
    val summary = state.calibrationSummary

    var title by rememberSaveable { mutableStateOf("") }
    var selectedDomain by rememberSaveable { mutableStateOf("thinking_decision_making") }
    var prediction by rememberSaveable { mutableStateOf("") }
    var confidence by rememberSaveable { mutableIntStateOf(70) }
    var reasoning by rememberSaveable { mutableStateOf("") }
    var assumptions by rememberSaveable { mutableStateOf("") }
    var expectedOutcome by rememberSaveable { mutableStateOf("") }

    EpistemicNoticeBanner(summary.privacyGuarantee)

    LabCard(tinted = true) {
        Text(if (isId) "Ringkasan Kalibrasi Pribadi" else "Personal Calibration Overview", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LabCard(modifier = Modifier.weight(1f)) {
                Text(summary.brierScore?.toString() ?: "—", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text(if (isId) "Skor Brier" else "Brier Score", style = MaterialTheme.typography.labelSmall)
            }
            LabCard(modifier = Modifier.weight(1f)) {
                Text("${summary.resolvedCount}/${summary.totalEntries}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
                Text(if (isId) "Terselesaikan" else "Resolved", style = MaterialTheme.typography.labelSmall)
            }
            LabCard(modifier = Modifier.weight(1f)) {
                Text("${summary.empiricalAccuracyPercent ?: "—"}%", style = MaterialTheme.typography.titleLarge)
                Text(if (isId) "Realisasi" else "Actual Rate", style = MaterialTheme.typography.labelSmall)
            }
        }
        if (summary.resolvedCount in 1..4) {
            Text(
                text = if (isId) {
                    "Catatan kehati-hatian: sampel terselesaikan masih kecil (n=${summary.resolvedCount} < 5); interpretasikan Skor Brier sebagai indikasi awal saja."
                } else {
                    "Caution: resolved sample is still small (n=${summary.resolvedCount} < 5); treat Brier Score as preliminary only."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
        Text(summary.narrativeSummary, style = MaterialTheme.typography.bodySmall)
        summary.buckets.filter { it.resolvedCount > 0 }.forEach { b ->
            ComparisonVisualCard(
                title = "${b.label} (n=${b.resolvedCount})",
                leftLabel = if (isId) "Keyakinan Rata-rata" else "Avg Confidence",
                leftRatio = b.avgConfidencePercent / 100f,
                leftValueText = "${b.avgConfidencePercent}%",
                rightLabel = if (isId) "Realisasi Aktual" else "Empirical Actual",
                rightRatio = b.empiricalAccuracyPercent / 100f,
                rightValueText = "${b.empiricalAccuracyPercent}%",
                accessibleCalmMode = state.preferences.accessibleCalmMode,
            )
        }
    }

    LabCard {
        Text(if (isId) "Catat Prediksi Baru (1%–99%)" else "Log New Prediction (1%–99%)", style = MaterialTheme.typography.titleSmall)
        LabPillRow(
            items = state.categories.map { it.id to it.title },
            selectedKey = selectedDomain,
            onSelect = { selectedDomain = it },
        )
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(if (isId) "Judul Keputusan/Prediksi" else "Decision / Prediction Title") },
            modifier = Modifier.fillMaxWidth().testTag("calibration_title_input"),
        )
        OutlinedTextField(
            value = prediction,
            onValueChange = { prediction = it },
            label = { Text(if (isId) "Pernyataan Hasil yang Dapat Diuji" else "Testable Outcome Statement") },
            modifier = Modifier.fillMaxWidth().testTag("calibration_statement_input"),
        )
        Text((if (isId) "Tingkat Keyakinan: " else "Stated Confidence: ") + "$confidence%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Slider(value = confidence.toFloat(), onValueChange = { confidence = it.roundToInt().coerceIn(1, 99) }, valueRange = 1f..99f)
        OutlinedTextField(
            value = reasoning,
            onValueChange = { reasoning = it },
            label = { Text(if (isId) "Alasan & Bukti Utama (opsional)" else "Core Reasoning & Evidence (optional)") },
            modifier = Modifier.fillMaxWidth().testTag("calibration_reasoning_input"),
        )
        OutlinedTextField(
            value = assumptions,
            onValueChange = { assumptions = it },
            label = { Text(if (isId) "Asumsi Kunci & Pengamatan" else "Key Assumptions") },
            modifier = Modifier.fillMaxWidth().testTag("calibration_assumptions_input"),
        )
        OutlinedTextField(
            value = expectedOutcome,
            onValueChange = { expectedOutcome = it },
            label = { Text(if (isId) "Kriteria Hasil Nyata / Batas Waktu" else "Expected Outcome Criteria / Horizon") },
            modifier = Modifier.fillMaxWidth().testTag("calibration_expected_outcome_input"),
        )
        Button(
            onClick = {
                val res = onAddEntry(title, selectedDomain, prediction, confidence, reasoning, assumptions, expectedOutcome)
                res.onSuccess {
                    title = ""
                    prediction = ""
                    reasoning = ""
                    assumptions = ""
                    expectedOutcome = ""
                    onShowNotice(if (isId) "Prediksi tercatat di Jurnal Kalibrasi" else "Prediction logged in Calibration Journal")
                }.onFailure { err ->
                    onShowNotice(err.message ?: "Invalid entry")
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("calibration_add_button"),
        ) {
            Text(if (isId) "Simpan Prediksi Kalibrasi" else "Record Calibrated Prediction")
        }
    }

    if (state.activity.calibrationEntries.isEmpty()) {
        StudioEmptyStateCard(
            title = if (isId) "Belum Ada Catatan Kalibrasi" else "No Calibration Predictions Yet",
            subtitle = if (isId) {
                "Catat satu prediksi dengan tingkat keyakinan (1%–99%), lalu evaluasi hasilnya nanti untuk mengukur ketepatan penilaian Anda."
            } else {
                "Log one prediction with an explicit confidence level (1%–99%), then resolve it later to calibrate your judgment."
            },
            actionLabel = if (isId) "Isi Contoh Prediksi" else "Prefill Sample Prediction",
            onAction = {
                selectedDomain = "thinking_decision_making"
                title = if (isId) "Disiplin Sesi Fokus 14 Hari" else "14-Day Focus Block Discipline"
                prediction = if (isId) {
                    "Menyelesaikan minimal 10 dari 14 hari sesi belajar 15 menit tanpa gangguan."
                } else {
                    "Complete at least 10 of 14 daily 15-minute distraction-free learning blocks."
                }
                confidence = 70
                assumptions = if (isId) "Notifikasi ponsel dimatikan saat pagi hari" else "Phone notifications muted during morning block"
                expectedOutcome = if (isId) "Tercatat >= 10 sesi dalam log progres 2 minggu" else ">= 10 logged sessions after 14 days"
                onShowNotice(if (isId) "Contoh prediksi diisi di formulir di atas" else "Sample prediction prefilled above")
            },
        )
    }

    state.activity.calibrationEntries.forEach { entry ->
        var resolutionNote by rememberSaveable(entry.id) { mutableStateOf("") }
        LabCard {
            Text("${entry.title} (${entry.confidencePercent}%)", style = MaterialTheme.typography.titleSmall)
            Text(domainDisplayName(entry.domainId, lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(entry.predictionStatement, style = MaterialTheme.typography.bodySmall)
            if (entry.reasoning.isNotBlank()) {
                Text(
                    text = (if (isId) "Alasan: " else "Reasoning: ") + entry.reasoning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (entry.assumptions.isNotBlank()) {
                Text(
                    text = (if (isId) "Asumsi: " else "Assumptions: ") + entry.assumptions,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (entry.expectedOutcome.isNotBlank()) {
                Text(
                    text = (if (isId) "Kriteria: " else "Criteria: ") + entry.expectedOutcome,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Text("Status: ${calibrationStatusLabel(entry.outcomeStatus, lang)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            if (entry.outcomeStatus == CalibrationOutcomeStatus.PENDING) {
                OutlinedTextField(
                    value = resolutionNote,
                    onValueChange = { resolutionNote = it },
                    placeholder = { Text(if (isId) "Catatan apa yang sebenarnya terjadi..." else "Note what actually happened...") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            onResolveEntry(entry.id, CalibrationOutcomeStatus.OCCURRED, resolutionNote)
                            resolutionNote = ""
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) { Text(if (isId) "Terjadi" else "Occurred") }
                    OutlinedButton(
                        onClick = {
                            onResolveEntry(entry.id, CalibrationOutcomeStatus.PARTIAL, resolutionNote)
                            resolutionNote = ""
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) { Text(if (isId) "Sebagian" else "Partial") }
                    OutlinedButton(
                        onClick = {
                            onResolveEntry(entry.id, CalibrationOutcomeStatus.DID_NOT_OCCUR, resolutionNote)
                            resolutionNote = ""
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) { Text(if (isId) "Tidak" else "Missed") }
                }
                OutlinedButton(
                    onClick = {
                        onResolveEntry(entry.id, CalibrationOutcomeStatus.AMBIGUOUS_SKIPPED, resolutionNote)
                        resolutionNote = ""
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(if (isId) "Ambigu / Tidak Dinilai (Brier Diabaikan)" else "Ambiguous / Skip Scoring")
                }
            } else if (entry.actualOutcomeNote.isNotBlank()) {
                Text(entry.actualOutcomeNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
