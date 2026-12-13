package com.example.expansion

import com.example.model.AppLanguage
import com.example.model.CalibrationOutcomeStatus
import com.example.model.DecisionCalibrationEntry
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

data class CalibrationBucketStats(
    val label: String,
    val resolvedCount: Int,
    val avgConfidencePercent: Int,
    val empiricalAccuracyPercent: Int,
    val calibrationGapPercent: Int,
)

enum class CalibrationBiasSignal {
    INSUFFICIENT_DATA,
    WELL_CALIBRATED,
    OVERCONFIDENT,
    UNDERCONFIDENT,
}

data class DecisionCalibrationSummary(
    val totalEntries: Int,
    val pendingCount: Int,
    val resolvedCount: Int,
    val brierScore: Double?,
    val meanConfidencePercent: Int?,
    val empiricalAccuracyPercent: Int?,
    val biasSignal: CalibrationBiasSignal,
    val buckets: List<CalibrationBucketStats>,
    val narrativeSummary: String,
    val privacyGuarantee: String,
)

object DecisionCalibrationEngine {
    fun validateNewEntry(
        title: String,
        predictionStatement: String,
        confidencePercent: Int,
    ): Result<Unit> = runCatching {
        require(title.trim().isNotEmpty()) { "Prediction title must not be blank." }
        require(predictionStatement.trim().length >= 8) { "Prediction statement must be specific (>= 8 chars)." }
        require(confidencePercent in 1..99) { "Confidence must be strictly calibrated between 1% and 99% (never absolute 0% or 100%)." }
    }

    fun outcomeNumericValue(status: CalibrationOutcomeStatus): Double? = when (status) {
        CalibrationOutcomeStatus.PENDING,
        CalibrationOutcomeStatus.AMBIGUOUS_SKIPPED -> null
        CalibrationOutcomeStatus.OCCURRED -> 1.0
        CalibrationOutcomeStatus.PARTIAL -> 0.5
        CalibrationOutcomeStatus.DID_NOT_OCCUR -> 0.0
    }

    fun computeBrierForEntry(entry: DecisionCalibrationEntry): Double? {
        val actual = outcomeNumericValue(entry.outcomeStatus) ?: return null
        val p = entry.confidencePercent.coerceIn(1, 99) / 100.0
        return (p - actual).pow(2)
    }

    fun summarize(
        entries: List<DecisionCalibrationEntry>,
        language: AppLanguage,
    ): DecisionCalibrationSummary {
        val isId = language == AppLanguage.ID
        val pendingCount = entries.count { it.outcomeStatus == CalibrationOutcomeStatus.PENDING }
        val resolved = entries.filter { outcomeNumericValue(it.outcomeStatus) != null }
        val resolvedCount = resolved.size

        val brierScores = resolved.mapNotNull { computeBrierForEntry(it) }
        val brierScore = if (brierScores.isEmpty()) {
            null
        } else {
            val raw = brierScores.average()
            (raw * 1000.0).roundToInt() / 1000.0
        }

        val meanConf = if (resolved.isEmpty()) null else resolved.map { it.confidencePercent }.average().roundToInt()
        val outcomeValues = resolved.mapNotNull { outcomeNumericValue(it.outcomeStatus) }
        val empiricalAcc = if (outcomeValues.isEmpty()) {
            null
        } else {
            (outcomeValues.average() * 100.0).roundToInt()
        }

        val biasSignal = when {
            resolvedCount < 3 || meanConf == null || empiricalAcc == null -> CalibrationBiasSignal.INSUFFICIENT_DATA
            meanConf - empiricalAcc >= 12 -> CalibrationBiasSignal.OVERCONFIDENT
            empiricalAcc - meanConf >= 12 -> CalibrationBiasSignal.UNDERCONFIDENT
            else -> CalibrationBiasSignal.WELL_CALIBRATED
        }

        val bucketDefs = listOf(
            "1–39%" to (1..39),
            "40–59%" to (40..59),
            "60–79%" to (60..79),
            "80–99%" to (80..99),
        )
        val buckets = bucketDefs.map { (label, range) ->
            val items = resolved.filter { it.confidencePercent in range }
            if (items.isEmpty()) {
                CalibrationBucketStats(
                    label = label,
                    resolvedCount = 0,
                    avgConfidencePercent = 0,
                    empiricalAccuracyPercent = 0,
                    calibrationGapPercent = 0,
                )
            } else {
                val avgC = items.map { it.confidencePercent }.average().roundToInt()
                val emp = (items.mapNotNull { outcomeNumericValue(it.outcomeStatus) }.average() * 100.0).roundToInt()
                CalibrationBucketStats(
                    label = label,
                    resolvedCount = items.size,
                    avgConfidencePercent = avgC,
                    empiricalAccuracyPercent = emp,
                    calibrationGapPercent = avgC - emp,
                )
            }
        }

        val narrative = when (biasSignal) {
            CalibrationBiasSignal.INSUFFICIENT_DATA -> if (isId) {
                "Baru ada $resolvedCount prediksi yang diselesaikan hasil aktualnya. Selesaikan minimal 3 prediksi untuk menghitung arah bias kepercayaan secara jujur."
            } else {
                "Only $resolvedCount prediction(s) have resolved outcomes. Resolve at least 3 entries to measure confidence bias reliably."
            }
            CalibrationBiasSignal.WELL_CALIBRATED -> if (isId) {
                "Kalibrasi seimbang: rata-rata keyakinan ${meanConf}% mendekati realisasi ${empiricalAcc}% (Skor Brier $brierScore)."
            } else {
                "Well calibrated: mean confidence ${meanConf}% tracks empirical realization ${empiricalAcc}% (Brier $brierScore)."
            }
            CalibrationBiasSignal.OVERCONFIDENT -> if (isId) {
                "Sinyal overconfidence (+${abs((meanConf ?: 0) - (empiricalAcc ?: 0))}%): perkiraan keyakinan lebih tinggi daripada kejadian nyata. Tambahkan analisis pre-mortem."
            } else {
                "Overconfidence signal (+${abs((meanConf ?: 0) - (empiricalAcc ?: 0))}%): stated confidence exceeds realized outcomes. Run a pre-mortem before high-conviction bets."
            }
            CalibrationBiasSignal.UNDERCONFIDENT -> if (isId) {
                "Sinyal underconfidence (-${abs((meanConf ?: 0) - (empiricalAcc ?: 0))}%): penilaian Anda sebenarnya lebih akurat dari tingkat keyakinan yang Anda catat."
            } else {
                "Underconfidence signal (-${abs((meanConf ?: 0) - (empiricalAcc ?: 0))}%): your judgment outperforms your conservative confidence estimates."
            }
        }

        val privacyNote = if (isId) {
            "Catatan kalibrasi & asumsi bersifat lokal-eksklusif di perangkat Anda; tidak dikirim ke cloud tanpa ekspor manual Anda."
        } else {
            "All predictions, assumptions, and error reflections stay strictly local on your device unless you manually export them."
        }

        return DecisionCalibrationSummary(
            totalEntries = entries.size,
            pendingCount = pendingCount,
            resolvedCount = resolvedCount,
            brierScore = brierScore,
            meanConfidencePercent = meanConf,
            empiricalAccuracyPercent = empiricalAcc,
            biasSignal = biasSignal,
            buckets = buckets,
            narrativeSummary = narrative,
            privacyGuarantee = privacyNote,
        )
    }
}
