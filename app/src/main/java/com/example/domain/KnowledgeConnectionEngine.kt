package com.example.domain

import com.example.model.AppLanguage
import com.example.model.CategorySummary
import com.example.model.GrowthActionRecord
import com.example.model.LessonStage
import com.example.model.LessonSummary
import com.example.model.MasteryStage
import com.example.model.StoredActivityData
import java.util.TimeZone

enum class RelationshipType {
    PREREQUISITE,
    BUILDS_ON,
    COMPLEMENTS,
    APPLIES_TO,
    CONTRASTS_WITH,
    CAUSES_OR_INFLUENCES,
}

enum class ConnectionRelevance {
    FOUNDATIONAL,
    HIGH,
    MEDIUM,
}

enum class TopicNodeStatus {
    NOT_STARTED,
    STARTED,
    COMPLETED,
    REVIEWED,
    RETAINED,
    MASTERED,
    NEEDS_REINFORCEMENT,
}

enum class CrossDomainRecommendationType {
    DUE_REVIEW,
    UNFINISHED_STARTED,
    PREREQUISITE_NEEDED,
    CONNECTED_EXPANSION,
    CROSS_DOMAIN_BRIDGE,
}

data class TopicConnectionSpec(
    val sourceTopicId: String,
    val targetTopicId: String,
    val relationshipType: RelationshipType,
    val relevance: ConnectionRelevance,
    val explanationId: String,
    val explanationEn: String,
    val evidenceBasisId: String,
    val evidenceBasisEn: String,
    val practicalExampleId: String? = null,
    val practicalExampleEn: String? = null,
)

data class ValidatedTopicConnection(
    val id: String,
    val sourceTopicId: String,
    val targetTopicId: String,
    val sourceCategoryId: String,
    val targetCategoryId: String,
    val relationshipType: RelationshipType,
    val relevance: ConnectionRelevance,
    val explanation: String,
    val evidenceBasis: String,
    val practicalExample: String?,
    val isCrossDomain: Boolean,
)

data class ConnectionValidationIssue(
    val sourceTopicId: String,
    val targetTopicId: String,
    val relationshipType: RelationshipType,
    val reason: String,
)

data class ConnectionValidationResult(
    val validConnections: List<ValidatedTopicConnection>,
    val rejectedIssues: List<ConnectionValidationIssue>,
)

data class ResolvedTopicConnection(
    val connection: ValidatedTopicConnection,
    val isOutgoingFromFocus: Boolean,
    val relatedLesson: LessonSummary,
    val relatedStatus: TopicNodeStatus,
)

data class KnowledgeGraphNode(
    val lesson: LessonSummary,
    val status: TopicNodeStatus,
    val masteryStage: MasteryStage,
    val isDueForReview: Boolean,
    val needsReinforcement: Boolean,
    val overdueDays: Int,
    val reviewCount: Int,
    val lastScorePercent: Int?,
    val outgoingCount: Int,
    val incomingCount: Int,
    val crossDomainNeighborCount: Int,
) {
    val totalConnectionCount: Int
        get() = outgoingCount + incomingCount

    val hasAnyActivity: Boolean
        get() = status != TopicNodeStatus.NOT_STARTED
}

data class DomainClusterSummary(
    val category: CategorySummary,
    val nodes: List<KnowledgeGraphNode>,
    val completedCount: Int,
    val retainedOrMasteredCount: Int,
    val startedCount: Int,
    val needsReinforcementCount: Int,
    val crossDomainLinksCount: Int,
) {
    val hasActivity: Boolean
        get() = nodes.any { it.hasAnyActivity }
}

data class KnowledgeGraphModel(
    val nodes: List<KnowledgeGraphNode>,
    val nodesById: Map<String, KnowledgeGraphNode>,
    val connections: List<ValidatedTopicConnection>,
    val validationIssues: List<ConnectionValidationIssue>,
    val domainClusters: List<DomainClusterSummary>,
    val crossDomainConnectionCount: Int,
    val activeDomainCount: Int,
    val exploredCrossDomainBridgesCount: Int,
    val completedCount: Int,
    val retainedCount: Int,
    val masteredCount: Int,
    val needsReinforcementCount: Int,
    val dueReviewCount: Int,
) {
    val totalTopicsCount: Int
        get() = nodes.size

    val totalConnectionsCount: Int
        get() = connections.size

    val hasAnyPersonalActivity: Boolean
        get() = nodes.any { it.hasAnyActivity }
}

data class CrossDomainRecommendation(
    val lesson: LessonSummary,
    val type: CrossDomainRecommendationType,
    val targetStage: LessonStage,
    val reason: String,
    val bridgeSourceLesson: LessonSummary? = null,
    val relationshipType: RelationshipType? = null,
    val isCrossDomain: Boolean = false,
)

data class CrossDomainInsight(
    val id: String,
    val claim: String,
    val reason: String,
    val localEvidence: String,
    val timeframeLabel: String,
    val dataSufficiency: InsightDataSufficiency,
    val actionLabel: String,
    val targetLessonId: String? = null,
    val targetCategoryId: String? = null,
    val opensKnowledgeMap: Boolean = false,
)

/**
 * Curated, evidence-grounded conceptual links across CUYA DAILY's 21 topics and 6 life areas.
 * Every link ties specific concepts verified in `lessons.json` and `growth_catalog.json` —
 * never generated from keyword overlap alone, and never forcing artificial links.
 */
val CURATED_TOPIC_CONNECTION_SPECS: List<TopicConnectionSpec> = listOf(
    TopicConnectionSpec(
        sourceTopicId = "di_01",
        targetTopicId = "st_02",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.FOUNDATIONAL,
        explanationId = "Verifikasi lateral SIFT adalah pertahanan praktis untuk mengecek klaim atau kutipan model bahasa AI yang terdengar meyakinkan tetapi bisa berhalusinasi.",
        explanationEn = "Lateral reading from SIFT provides the exact practical workflow to verify fluent claims or citations generated by language models.",
        evidenceBasisId = "Topik di_01 (Metode SIFT: Stop, Investigate, Find, Trace) → st_02 (batas halusinasi LLM).",
        evidenceBasisEn = "Links di_01 (SIFT lateral verification) to st_02 (LLM hallucination boundaries).",
        practicalExampleId = "Saat AI menyebut statistik atau nama penelitian, terapkan 'Find better coverage' dengan membuka sumber primer sebelum mengutipnya.",
        practicalExampleEn = "When an AI cites a statistic or paper, open a second primary tab ('Find better coverage') before trusting or sharing it.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "di_01",
        targetTopicId = "st_01",
        relationshipType = RelationshipType.COMPLEMENTS,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "SIFT melacak sumber klaim, sedangkan literasi kausalitas menilai apakah bukti di sumber primer itu benar-benar menunjukkan sebab-akibat.",
        explanationEn = "SIFT traces claims back to primary sources, while causation literacy tests whether that source's evidence supports cause-and-effect.",
        evidenceBasisId = "di_01 (Trace claims to context) melengkapi st_01 (korelasi vs kelompok pembanding).",
        evidenceBasisEn = "di_01 (trace claims to original context) complements st_01 (correlation vs controlled evidence).",
        practicalExampleId = "Setelah menemukan jurnal asli berita kesehatan lewat SIFT, cek apakah studinya memakai kelompok pembanding atau sekadar korelasi.",
        practicalExampleEn = "Once SIFT locates the original study behind a headline, check whether it used a control group or only observational correlation.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "di_02",
        targetTopicId = "st_02",
        relationshipType = RelationshipType.COMPLEMENTS,
        relevance = ConnectionRelevance.MEDIUM,
        explanationId = "Prinsip least-privilege dan kebersihan data pribadi di akun digital berlaku langsung saat memutuskan data apa yang aman dimasukkan ke alat AI.",
        explanationEn = "Least-privilege and personal data hygiene transfer directly to deciding which sensitive details should stay out of AI prompts.",
        evidenceBasisId = "di_02 (privasi data & least privilege) melengkapi penggunaan aman pada st_02.",
        evidenceBasisEn = "di_02 (data minimization & least privilege) complements safe AI verification habits in st_02.",
        practicalExampleId = "Hapus NIK, nomor rekening, dan data klien sebelum meminta alat AI merangkum atau mengedit teks.",
        practicalExampleEn = "Strip personal IDs, account numbers, and client names before asking an AI tool to summarize or rewrite text.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "di_03",
        targetTopicId = "lp_01",
        relationshipType = RelationshipType.CAUSES_OR_INFLUENCES,
        relevance = ConnectionRelevance.FOUNDATIONAL,
        explanationId = "Algoritma rekomendasi merekayasa pemicu (cue) dan imbalan tak terduga yang membentuk kebiasaan scroll otomatis bila lingkungan digital tidak didesain ulang.",
        explanationEn = "Recommendation feeds engineer high-frequency cues and variable rewards that shape automatic scrolling unless you redesign environmental friction.",
        evidenceBasisId = "di_03 (ekonomi perhatian & variable feed) memengaruhi pemicu kebiasaan di lp_01.",
        evidenceBasisEn = "di_03 (attention economy & feed triggers) directly drives habit cues examined in lp_01.",
        practicalExampleId = "Tambahkan friksi 20 detik (pindah aplikasi feed dari layar utama & matikan badge merah) untuk memutus pemicu scroll refleks.",
        practicalExampleEn = "Add 20 seconds of friction (remove feed apps from home screen & disable badges) to interrupt automatic cue-routine loops.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "di_03",
        targetTopicId = "lp_02",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Memahami cara feed mengejar retensi membantu Anda melindungi energi mental dan menyisakan jeda pemulihan perhatian.",
        explanationEn = "Seeing how feeds optimize for continuous retention explains why intentional breaks are needed to restore directed attention.",
        evidenceBasisId = "di_03 (fragmentasi perhatian oleh algoritma) → lp_02 (pemulihan fokus terarah).",
        evidenceBasisEn = "di_03 (algorithmic attention capture) connects directly to lp_02 (directed attention restoration).",
        practicalExampleId = "Ganti 5 menit jeda di antara tugas berat dengan berjalan atau melihat jauh ke luar jendela, bukan membuka umpan video singkat.",
        practicalExampleEn = "Replace 5-minute task breaks with a brief walk or distant view instead of opening a fast-paced recommendation feed.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "di_03",
        targetTopicId = "td_02",
        relationshipType = RelationshipType.CAUSES_OR_INFLUENCES,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Feed yang mempersonalisasi konten sesuai klik sebelumnya memperkuat bias konfirmasi dengan jarang menampilkan sudut pandang pembanding.",
        explanationEn = "Personalized feeds amplify confirmation bias by repeatedly serving viewpoints aligned with prior clicks.",
        evidenceBasisId = "di_03 (personalisasi feed berbasis interaksi) memicu penguatan td_02 (bias konfirmasi).",
        evidenceBasisEn = "di_03 (interaction-driven personalization) intensifies td_02 (confirmation bias).",
        practicalExampleId = "Saat melihat topik kontroversial mendominasi feed, cari sengaja satu argumen terkuat dari sisi berlawanan di luar feed.",
        practicalExampleEn = "When your feed clusters around one angle, actively read one strong counter-argument outside your recommendation stream.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "td_01",
        targetTopicId = "me_02",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.FOUNDATIONAL,
        explanationId = "Berpikir prinsip pertama memecah masalah ke akar kebutuhan nyata, mencegah Anda sekadar meniru fitur kompetitor saat memvalidasi ide.",
        explanationEn = "First-principles reasoning strips a problem down to root human constraints instead of copying competitor templates.",
        evidenceBasisId = "td_01 (dekomposisi ke kebenaran dasar) → me_02 (validasi masalah sebelum solusi).",
        evidenceBasisEn = "td_01 (decomposing assumptions to fundamentals) applies to me_02 (problem validation before building).",
        practicalExampleId = "Sebelum merancang produk, tuliskan 3 kendala biaya/waktu nyata pengguna alih-alih menyalin daftar fitur populer.",
        practicalExampleEn = "Before designing an offer, list three real time/cost bottlenecks users face rather than copying existing feature lists.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "td_01",
        targetTopicId = "me_01",
        relationshipType = RelationshipType.BUILDS_ON,
        relevance = ConnectionRelevance.MEDIUM,
        explanationId = "Memisahkan kebutuhan esensial dari kebiasaan belanja konvensional mempermudah alokasi arus kas dan melihat biaya peluang secara jernih.",
        explanationEn = "Questioning inherited spending norms from first principles clarifies cash-flow priorities and true opportunity costs.",
        evidenceBasisId = "td_01 (menguji asumsi warisan) mendasari evaluasi me_01 (arus kas & biaya peluang).",
        evidenceBasisEn = "td_01 (questioning conventional defaults) supports me_01 (cash flow & opportunity cost).",
        practicalExampleId = "Tinjau ulang 2 langganan rutin: apa fungsi dasarnya dan opsi lain apa yang bisa dibiayai dana tersebut?",
        practicalExampleEn = "Re-evaluate two recurring subscriptions from scratch: what core need do they serve and what else could that money fund?",
    ),
    TopicConnectionSpec(
        sourceTopicId = "td_02",
        targetTopicId = "me_02",
        relationshipType = RelationshipType.PREREQUISITE,
        relevance = ConnectionRelevance.FOUNDATIONAL,
        explanationId = "Mengenali bias konfirmasi wajib dikuasai sebelum wawancara validasi agar Anda tidak menjebak responden untuk sekadar memuji ide Anda.",
        explanationEn = "Recognizing confirmation bias is essential before customer interviews so you stop fishing for polite compliments on your idea.",
        evidenceBasisId = "td_02 (menghindari bukti pembenaran sepihak) menjadi prasyarat riset netral di me_02.",
        evidenceBasisEn = "td_02 (spotting one-sided confirmation traps) is prerequisite to neutral problem discovery in me_02.",
        practicalExampleId = "Ganti pertanyaan 'Apakah kamu suka ide ini?' menjadi 'Kapan terakhir masalah ini terjadi dan bagaimana kamu mengatasinya?'",
        practicalExampleEn = "Replace 'Would you use this?' with 'When did this problem last happen and how did you try to solve it?'",
    ),
    TopicConnectionSpec(
        sourceTopicId = "td_02",
        targetTopicId = "me_03",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Efek jangkar memengaruhi persepsi harga—menguji nilai nyata dan margin unit melindungi bisnis dari perang diskon atau harga asal tebak.",
        explanationEn = "Price anchoring shapes willingness to pay; pairing it with real value metrics and unit margins prevents arbitrary discounting.",
        evidenceBasisId = "td_02 (anchoring effect pada angka pertama) → me_03 (value pricing & margin unit).",
        evidenceBasisEn = "td_02 (anchoring on arbitrary initial numbers) applies to me_03 (value-based pricing & unit margins).",
        practicalExampleId = "Jangan pasang harga hanya karena angka kompetitor pertama; hitung biaya variabel per unit dan nilai yang dihemat pelanggan.",
        practicalExampleEn = "Avoid anchoring solely on a rival's sticker price; calculate variable cost per unit and concrete value delivered.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "td_02",
        targetTopicId = "st_01",
        relationshipType = RelationshipType.COMPLEMENTS,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Bias konfirmasi membuat kita mudah percaya kisah sukses kebetulan; kelompok pembanding memaksa kita menguji bukti yang bertentangan.",
        explanationEn = "Confirmation bias makes cherry-picked anecdotes feel convincing; control groups enforce disciplined testing of counter-evidence.",
        evidenceBasisId = "td_02 (kesalahan seleksi bukti) melengkapi st_01 (kelompok kontrol & sebab-akibat).",
        evidenceBasisEn = "td_02 (selective evidence bias) complements st_01 (control groups & causal inference).",
        practicalExampleId = "Sebelum menyimpulkan metode baru berhasil, catat juga kasus di mana metode itu gagal atau kelompok tanpa perlakuan.",
        practicalExampleEn = "Before crediting a new routine or campaign, check baseline cases where nothing changed.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "td_03",
        targetTopicId = "me_01",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.FOUNDATIONAL,
        explanationId = "Berpikir probabilistik membantu Anda membedakan probabilitas risiko rendah namun berdampak fatal, dasar logis membangun dana darurat.",
        explanationEn = "Probabilistic thinking distinguishes low-frequency from low-impact risks, grounding why emergency cash buffers protect against ruin.",
        evidenceBasisId = "td_03 (expected value & risiko ekor) → me_01 (penyangga darurat & ketahanan arus kas).",
        evidenceBasisEn = "td_03 (expected value & tail-risk awareness) applies directly to me_01 (emergency buffers).",
        practicalExampleId = "Meski peluang sakit atau kehilangan order bulan ini kecil, dampak berantainya besar—sisihkan penyangga kas sebelum investasi agresif.",
        practicalExampleEn = "Even if an income disruption is unlikely this month, its cascading downside justifies keeping a liquid buffer first.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "td_03",
        targetTopicId = "st_02",
        relationshipType = RelationshipType.PREREQUISITE,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Memahami probabilitas menjelaskan mengapa model bahasa memprediksi kata yang paling mungkin secara statistik, bukan memverifikasi kebenaran fakta.",
        explanationEn = "Understanding probability clarifies why language models predict statistically plausible tokens rather than verifying objective facts.",
        evidenceBasisId = "td_03 (estimasi peluang & ketidakpastian) mendasari pemahaman cara kerja probabilistik di st_02.",
        evidenceBasisEn = "td_03 (probabilistic prediction vs certainty) underpins how LLM token sampling works in st_02.",
        practicalExampleId = "Ingat bahwa jawaban AI yang lancar berarti pola kata itu berpeluang tinggi, bukan jaminan fakta terverifikasi.",
        practicalExampleEn = "Treat fluent AI prose as high-probability language patterns, not verified ground truth.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "lp_01",
        targetTopicId = "me_01",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Desain pemicu dan friksi dapat diterapkan langsung pada keuangan: otomatiskan transfer dana darurat dan tambah hambatan pada belanja impulsif.",
        explanationEn = "Cue and friction design works directly in personal finance: automate buffer transfers and add friction to impulse checkouts.",
        evidenceBasisId = "lp_01 (otomatisasi & friksi lingkungan) → me_01 (disiplin arus kas & dana darurat).",
        evidenceBasisEn = "lp_01 (cues & environmental friction) applies directly to me_01 (cash-flow routines).",
        practicalExampleId = "Hapus kartu tersimpan dari aplikasi belanja (naikkan friksi) dan jadwalkan transfer tabungan otomatis di tanggal gajian.",
        practicalExampleEn = "Remove saved payment cards from shopping apps (more friction) and automate a buffer transfer on payday.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "lp_01",
        targetTopicId = "lp_02",
        relationshipType = RelationshipType.COMPLEMENTS,
        relevance = ConnectionRelevance.MEDIUM,
        explanationId = "Kebiasaan yang terstruktur mengurangi beban keputusan berulang, sehingga energi mental lebih awet sepanjang hari.",
        explanationEn = "Well-designed habit cues reduce repetitive decision fatigue, preserving mental energy for demanding work.",
        evidenceBasisId = "lp_01 (desain rutinitas otomatis) melengkapi lp_02 (pengelolaan energi kognitif).",
        evidenceBasisEn = "lp_01 (environment cues reducing decision friction) complements lp_02 (mental energy preservation).",
        practicalExampleId = "Siapkan daftar prioritas 1 langkah di meja malam sebelumnya agar pagi tidak habis untuk memilih tugas.",
        practicalExampleEn = "Leave tomorrow's first priority visible on your desk at night to avoid spending morning mental energy deciding.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "lp_02",
        targetTopicId = "td_02",
        relationshipType = RelationshipType.CAUSES_OR_INFLUENCES,
        relevance = ConnectionRelevance.MEDIUM,
        explanationId = "Saat energi mental menipis, otak cenderung memakai jalan pintas cepat sehingga lebih rentan terjebak bias konfirmasi dan efek jangkar.",
        explanationEn = "When mental energy is depleted, the brain defaults to fast shortcuts, making confirmation bias and anchoring harder to catch.",
        evidenceBasisId = "lp_02 (kelelahan kognitif) memengaruhi kerentanan terhadap bias di td_02.",
        evidenceBasisEn = "lp_02 (cognitive depletion) increases susceptibility to biases studied in td_02.",
        practicalExampleId = "Tunda keputusan kontrak atau pembelian besar jika Anda baru saja menyelesaikan maraton rapat tanpa istirahat.",
        practicalExampleEn = "Defer major contracts or high-stakes purchases until after resting when coming off back-to-back cognitive work.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "lp_03",
        targetTopicId = "me_02",
        relationshipType = RelationshipType.COMPLEMENTS,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Mendengar aktif tanpa defensif memungkinkan Anda menangkap keluhan jujur calon pengguna saat mereka mengkritik asumsi produk Anda.",
        explanationEn = "Non-defensive listening helps founders hear candid user frustration instead of arguing to protect a pet idea.",
        evidenceBasisId = "lp_03 (bertanya eksploratif tanpa membela diri) melengkapi validasi di me_02.",
        evidenceBasisEn = "lp_03 (active non-defensive inquiry) complements user problem discovery in me_02.",
        practicalExampleId = "Saat calon pengguna bilang 'ribet', balas dengan 'bagian mana yang paling menghambat?' daripada menjelaskan fitur Anda.",
        practicalExampleEn = "When a user says 'too complicated', ask 'which step felt slowest?' instead of defending your design.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "lp_03",
        targetTopicId = "wc_01",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.MEDIUM,
        explanationId = "Tata kelola sumber daya bersama (Ostrom) hanya bertahan bila anggota komunitas mampu bermusyawarah tanpa sikap defensif.",
        explanationEn = "Community governance of shared resources succeeds only when participants can negotiate norms and resolve friction constructively.",
        evidenceBasisId = "lp_03 (komunikasi konstruktif) → wc_01 (kesepakatan aturan komunitas Ostrom).",
        evidenceBasisEn = "lp_03 (constructive dialogue) enables collective rule-making in wc_01 (Ostrom commons governance).",
        practicalExampleId = "Dalam kerja kelompok atau pengurus warga, rangkum kepentingan semua pihak sebelum mengusulkan aturan sanksi bertahap.",
        practicalExampleEn = "In team or neighborhood shared spaces, summarize every group's constraint before proposing shared rules.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "st_01",
        targetTopicId = "me_02",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.MEDIUM,
        explanationId = "Prinsip bukti terkendali membantu Anda membedakan perbaikan nyata produk dari kebetulan musiman atau sekadar korelasi angka.",
        explanationEn = "Controlled evidence principles help distinguish real product improvement from seasonal noise or coincidental metrics.",
        evidenceBasisId = "st_01 (membandingkan hasil terhadap baseline) → me_02 (uji validasi masalah/solusi).",
        evidenceBasisEn = "st_01 (baseline & comparison testing) applies to me_02 (evaluating real solution impact).",
        practicalExampleId = "Uji penawaran baru ke separuh daftar dulu sambil menjaga separuh lainnya sebagai pembanding baseline.",
        practicalExampleEn = "Pilot a workflow change with a small subgroup first while keeping baseline metrics as a reference.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "st_01",
        targetTopicId = "wc_02",
        relationshipType = RelationshipType.PREREQUISITE,
        relevance = ConnectionRelevance.FOUNDATIONAL,
        explanationId = "Mengevaluasi kebijakan publik menuntut pemahaman bahwa dua tren yang bergerak bersamaan belum tentu berarti kebijakan tersebut penyebabnya.",
        explanationEn = "Judging policy impact requires distinguishing correlation from causation so coincidental trends are not misread as policy success.",
        evidenceBasisId = "st_01 (korelasi vs kausalitas) mendasari evaluasi dampak nyata di wc_02.",
        evidenceBasisEn = "st_01 (correlation vs causation) is prerequisite to evaluating policy outcomes in wc_02.",
        practicalExampleId = "Saat angka kecelakaan turun setelah aturan baru, bandingkan juga dengan kota lain yang tidak mengubah aturan di periode yang sama.",
        practicalExampleEn = "When outcomes improve after a local rule change, compare trends against peer cities without the policy.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "st_03",
        targetTopicId = "lp_01",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Kebiasaan bekerja seperti putaran umpan balik (feedback loop): pemicu menguatkan rutinitas, dan gesekan kecil bertindak sebagai penyeimbang.",
        explanationEn = "Habits behave as feedback loops where cues amplify routines and intentional friction introduces a balancing loop.",
        evidenceBasisId = "st_03 (reinforcing & balancing feedback loops) → lp_01 (siklus kebiasaan harian).",
        evidenceBasisEn = "st_03 (reinforcing & balancing loops) maps directly onto habit loops in lp_01.",
        practicalExampleId = "Identifikasi satu 'bottleneck' pagi hari—misalnya menaruh sepatu lari di depan pintu—untuk menggerakkan loop kebiasaan sehat.",
        practicalExampleEn = "Fix one small bottleneck—like laying out walking shoes the night before—to shift a positive daily feedback loop.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "st_03",
        targetTopicId = "me_03",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Dalam usaha, mempercepat promosi saat kapasitas atau margin unit masih tersumbat justru memperbesar kerugian akibat bottleneck sistem.",
        explanationEn = "Scaling marketing when fulfillment or unit margins are the bottleneck only accelerates losses—systems thinking locates the real constraint.",
        evidenceBasisId = "st_03 (teori kendala/bottleneck & lag) → me_03 (titik impas & skala margin).",
        evidenceBasisEn = "st_03 (bottlenecks & system delays) applies to me_03 (unit margins & operational break-even).",
        practicalExampleId = "Audit titik antrean paling lambat dan komponen biaya terbesar sebelum menambah anggaran iklan.",
        practicalExampleEn = "Inspect your slowest delivery bottleneck and highest variable cost before scaling customer acquisition.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "st_03",
        targetTopicId = "wc_01",
        relationshipType = RelationshipType.BUILDS_ON,
        relevance = ConnectionRelevance.FOUNDATIONAL,
        explanationId = "Tragedi kepemilikan bersama terjadi saat putaran umpan balik pengurasan melampaui laju pemulihan sumber daya tanpa batas penyeimbang.",
        explanationEn = "The tragedy of the commons happens when reinforcing extraction loops outpace natural regeneration without balancing rules.",
        evidenceBasisId = "st_03 (stock, flow & delay) menjelaskan dinamika pengurasan bersama di wc_01.",
        evidenceBasisEn = "st_03 (stocks, regeneration lags, feedback loops) builds into commons dynamics in wc_01.",
        practicalExampleId = "Pantau indikator cadangan (mis. tinggi air tanah/stok ikan) sebelum gejala krisis tampak karena ada jeda waktu (delay).",
        practicalExampleEn = "Monitor stock replenishment rates early—system delays hide depletion until buffers collapse.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "st_03",
        targetTopicId = "wc_03",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Ekonomi sirkular menerapkan berpikir sistem untuk menutup rantai limbah linear menjadi umpan balik guna ulang dan mengurangi eksternalitas.",
        explanationEn = "Circular economy applies systems thinking to turn linear waste outputs back into restorative resource loops.",
        evidenceBasisId = "st_03 (desain sistem tertutup & dampak tunda) → wc_03 (ekonomi sirkular & eksternalitas).",
        evidenceBasisEn = "st_03 (closed-loop flows & downstream effects) applies to wc_03 (circular design & externalities).",
        practicalExampleId = "Nilai produk bukan hanya dari harga beli, melainkan mudah tidaknya diperbaiki atau didaur ulang di akhir masa pakai.",
        practicalExampleEn = "Evaluate purchases by repairability and end-of-life recovery rather than initial checkout price alone.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "me_01",
        targetTopicId = "wc_02",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.MEDIUM,
        explanationId = "Konsep biaya peluang (opportunity cost) membantu warga membaca anggaran publik: subsidi di satu pos berarti dana yang tak tersedia bagi pos lain.",
        explanationEn = "Opportunity cost scales from personal budgets to public policy: funding one subsidy always trades off resources elsewhere.",
        evidenceBasisId = "me_01 (biaya peluang alokasi dana) → wc_02 (trade-off insentif kebijakan publik).",
        evidenceBasisEn = "me_01 (opportunity cost of allocation) informs wc_02 (public policy trade-offs).",
        practicalExampleId = "Saat membaca janji program gratis, tanyakan sumber dananya dan program apa yang kemungkinan dipangkas atau ditunda.",
        practicalExampleEn = "When evaluating a new public subsidy, ask what competing priority is crowded out or how it is funded.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "me_03",
        targetTopicId = "wc_03",
        relationshipType = RelationshipType.CONTRASTS_WITH,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Margin unit akuntansi sering mengecualikan eksternalitas seperti limbah dan emisi; ekonomi sirkular memasukkan kembali biaya tersembunyi tersebut.",
        explanationEn = "Private unit margins often exclude environmental externalities like waste and emissions, whereas circular economics brings hidden costs into view.",
        evidenceBasisId = "me_03 (margin finansial internal) dikontraskan dengan wc_03 (biaya eksternalitas tersembunyi).",
        evidenceBasisEn = "me_03 (internal unit economics) contrasts with wc_03 (externalized social & environmental costs).",
        practicalExampleId = "Bandingkan produk kemasan sekali pakai yang tampak murah per unit dengan total biaya pengelolaan sampahnya bagi kota.",
        practicalExampleEn = "Compare seemingly cheap single-use packaging margins against the downstream municipal waste burden.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "wc_01",
        targetTopicId = "wc_02",
        relationshipType = RelationshipType.BUILDS_ON,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Tata kelola komunitas Ostrom memperlihatkan bagaimana aturan lokal selaras dengan insentif pengguna; kebijakan publik memperluas pola insentif itu ke skala lebih besar.",
        explanationEn = "Ostrom's commons principles reveal how local norms align incentives; public policy scales incentive design—and its unintended side effects—to society.",
        evidenceBasisId = "wc_01 (desain aturan bersama & pemantauan) → wc_02 (insentif kebijakan & efek samping).",
        evidenceBasisEn = "wc_01 (collective rules & monitoring) builds into wc_02 (macro policy incentives & side effects).",
        practicalExampleId = "Periksa apakah aturan publik mengandalkan pengawasan yang realistis atau malah mendorong pelanggaran terselubung.",
        practicalExampleEn = "Check whether a policy creates realistic compliance incentives or inadvertently pushes behavior underground.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "wc_02",
        targetTopicId = "wc_03",
        relationshipType = RelationshipType.BUILDS_ON,
        relevance = ConnectionRelevance.MEDIUM,
        explanationId = "Harga energi, pajak limbah, dan aturan kemasan membentuk struktur insentif kebijakan yang memengaruhi pilihan konsumsi berkelanjutan.",
        explanationEn = "Taxation, disposal fees, and repair standards are concrete policy incentives that shape circular consumption choices.",
        evidenceBasisId = "wc_02 (insentif mengubah perilaku) mendasari wc_03 (menginternalisasi biaya tersembunyi).",
        evidenceBasisEn = "wc_02 (how incentives reshape choices) builds into wc_03 (pricing hidden externalities).",
        practicalExampleId = "Kebijakan deposit botol atau hak perbaikan (right-to-repair) mengubah insentif konsumen dan produsen sekaligus.",
        practicalExampleEn = "Bottle-deposit schemes and right-to-repair standards align manufacturer and consumer incentives toward reuse.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "di_02",
        targetTopicId = "di_04",
        relationshipType = RelationshipType.BUILDS_ON,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Sandi unik dan 2FA melindungi akun secara teknis, sementara kewaspadaan rekayasa sosial mencegah Anda menyerahkan kode atau login secara sukarela ke tautan palsu.",
        explanationEn = "Unique passphrases and 2FA harden technical logins, while social-engineering awareness stops attackers from tricking you into handing over codes voluntarily.",
        evidenceBasisId = "di_02 (higiene akun & 2FA) meluas ke pertahanan perilaku di di_04.",
        evidenceBasisEn = "di_02 (account hygiene & 2FA) builds into behavioral defense in di_04.",
        practicalExampleId = "Jika 2FA aktif tetapi penipu menelepon meminta OTP, aturan kanal terpisah menjaga kode tetap aman.",
        practicalExampleEn = "Even with 2FA enabled, an out-of-band check stops callers from socially engineering your one-time code.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "di_04",
        targetTopicId = "td_02",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Rekayasa sosial sengaja mempercepat emosi dan menarget bias otoritas serta ketergesaan agar pemeriksaan fakta terlewati.",
        explanationEn = "Social engineering manufactures urgency to trigger fast cognitive shortcuts before deliberate verification catches mismatches.",
        evidenceBasisId = "di_04 (tekanan urgensi phishing) berkaitan erat dengan jebakan intuisi cepat di td_02.",
        evidenceBasisEn = "di_04 (urgency phishing tactics) connects directly to fast heuristic traps in td_02.",
        practicalExampleId = "Beri jeda 30 detik setiap pesan menyebut 'hari ini terakhir' atau 'akun dibekukan' agar pikiran analitis sempat bekerja.",
        practicalExampleEn = "Force a 30-second pause whenever a message threatens an urgent deadline so analytical checking catches up.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "di_04",
        targetTopicId = "me_01",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.MEDIUM,
        explanationId = "Ketahanan kas rumah tangga tidak hanya bergantung pada menabung, melainkan juga melindungi saldo dari penipuan transfer dan tautan tagihan palsu.",
        explanationEn = "Financial resilience depends on safeguarding liquid buffers from spoofed payment links and impersonation scams as much as budgeting.",
        evidenceBasisId = "di_04 (verifikasi kanal terpisah) melindungi penyangga kas di me_01.",
        evidenceBasisEn = "di_04 (out-of-band payment checks) safeguards liquid buffers in me_01.",
        practicalExampleId = "Sebelum mengirim dana darurat ke kenalan lewat pesan baru, telepon nomor lamanya yang tersimpan terlebih dahulu.",
        practicalExampleEn = "Before wiring urgent funds requested via a new chat, confirm through a previously saved phone number.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "lp_04",
        targetTopicId = "lp_01",
        relationshipType = RelationshipType.COMPLEMENTS,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Kebiasaan harian yang ringan (2–5 menit) menjaga ritme sesi belajar berjeda sehingga ingatan aktif bertahan tanpa beban kebut semalam.",
        explanationEn = "Small 2–5 minute daily habit anchors sustain spaced retrieval sessions effortlessly without last-minute cramming.",
        evidenceBasisId = "lp_04 (latihan berjeda) saling melengkapi dengan lp_01 (desain pemicu & konsistensi minimal).",
        evidenceBasisEn = "lp_04 (spaced retrieval) complements lp_01 (habit cues & minimum viable consistency).",
        practicalExampleId = "Kaitkan 1 sesi Review Retensi singkat setelah minum kopi pagi agar jeda antarhari tetap konsisten.",
        practicalExampleEn = "Anchor one short Retention Review check right after morning tea so spaced intervals stay automatic.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "lp_04",
        targetTopicId = "st_02",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Memahami ilusi kefasihan saat membaca membantu Anda sadar mengapa ringkasan AI yang rapi terasa meyakinkan meski Anda belum benar-benar menguasai atau memverifikasinya.",
        explanationEn = "Spotting the fluency illusion helps explain why polished AI summaries feel like understanding even before you recall or verify core facts.",
        evidenceBasisId = "lp_04 (ilusi kefasihan vs retrieval) → st_02 (verifikasi kritis hasil AI).",
        evidenceBasisEn = "lp_04 (fluency illusion vs. active recall) applies directly to st_02 (AI comprehension & verification).",
        practicalExampleId = "Setelah membaca ringkasan dari alat AI, tutup layarnya dan uji apakah Anda benar-benar memahami alur argumen dan sumbernya.",
        practicalExampleEn = "After reading an AI-drafted summary, close the output and verify you can explain the argument and check its primary source.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "me_01",
        targetTopicId = "me_04",
        relationshipType = RelationshipType.PREREQUISITE,
        relevance = ConnectionRelevance.FOUNDATIONAL,
        explanationId = "Memahami margin arus kas dan dana darurat menjadi fondasi wajib sebelum menilai efek majemuk, inflasi, dan batas aman cicilan BNPL.",
        explanationEn = "Knowing your monthly cash margin and emergency buffer is the necessary baseline before evaluating compounding returns, inflation, and BNPL debt.",
        evidenceBasisId = "me_01 (arus kas & penyangga darurat) menjadi prasyarat analisis biaya penuh di me_04.",
        evidenceBasisEn = "me_01 (cash margin & emergency reserve) is prerequisite to evaluating compounding and BNPL in me_04.",
        practicalExampleId = "Pastikan dana darurat minimal tetap aman sebelum mengikatkan kas bulanan pada cicilan jangka panjang.",
        practicalExampleEn = "Verify your liquid emergency reserve stays intact before locking monthly margin into multi-month installments.",
    ),
    TopicConnectionSpec(
        sourceTopicId = "td_03",
        targetTopicId = "me_04",
        relationshipType = RelationshipType.APPLIES_TO,
        relevance = ConnectionRelevance.HIGH,
        explanationId = "Berpikir probabilistik memperlihatkan bagaimana tumpukan cicilan tetap memperbesar risiko kebangkrutan arus kas saat terjadi kejutan hidup tak terduga.",
        explanationEn = "Probabilistic risk awareness shows how stacked monthly BNPL plans magnify downside vulnerability when unexpected life expenses hit.",
        evidenceBasisId = "td_03 (risiko ekor & asimetri dampak) → me_04 (ketahanan terhadap tumpukan cicilan).",
        evidenceBasisEn = "td_03 (downside asymmetry) applies directly to me_04 (stacked installment fragility).",
        practicalExampleId = "Meski peluang kejadian mendadak bulan ini kecil, menjaga ruang kas longgar melindungi Anda dari denda berantai.",
        practicalExampleEn = "Keeping monthly debt light protects against compounding late fees when low-odds surprise bills arrive.",
    ),
)

/**
 * Validates raw conceptual connections against real catalog lesson IDs:
 * - Rejects self-links, blank IDs, missing lesson IDs, blank bilingual explanations, and duplicate (source, target, type) tuples.
 * - Rejects any PREREQUISITE or BUILDS_ON edge that would introduce a directed cycle.
 */
fun validateTopicConnections(
    rawSpecs: List<TopicConnectionSpec>,
    lessons: List<LessonSummary>,
    language: AppLanguage,
): ConnectionValidationResult {
    val lessonById = lessons.associateBy { it.id }
    val seenKeys = HashSet<String>()
    val valid = mutableListOf<ValidatedTopicConnection>()
    val rejected = mutableListOf<ConnectionValidationIssue>()
    val directedAdj = mutableMapOf<String, MutableSet<String>>()

    fun createsDirectedCycle(src: String, dst: String): Boolean {
        if (src == dst) return true
        val visited = HashSet<String>()
        val stack = ArrayDeque<String>()
        stack.addLast(dst)
        while (stack.isNotEmpty()) {
            val node = stack.removeLast()
            if (node == src) return true
            if (visited.add(node)) {
                directedAdj[node]?.forEach { next ->
                    if (next !in visited) stack.addLast(next)
                }
            }
        }
        return false
    }

    val isId = language == AppLanguage.ID
    rawSpecs.forEach { spec ->
        val src = spec.sourceTopicId.trim()
        val dst = spec.targetTopicId.trim()
        if (src.isEmpty() || dst.isEmpty()) {
            rejected += ConnectionValidationIssue(spec.sourceTopicId, spec.targetTopicId, spec.relationshipType, "Blank topic ID")
            return@forEach
        }
        if (src == dst) {
            rejected += ConnectionValidationIssue(src, dst, spec.relationshipType, "Self-referential connection is not allowed")
            return@forEach
        }
        val srcLesson = lessonById[src]
        val dstLesson = lessonById[dst]
        if (srcLesson == null || dstLesson == null) {
            rejected += ConnectionValidationIssue(
                src,
                dst,
                spec.relationshipType,
                "Missing catalog lesson ID(s): sourceExists=${srcLesson != null}, targetExists=${dstLesson != null}",
            )
            return@forEach
        }
        if (spec.explanationId.isBlank() || spec.explanationEn.isBlank()) {
            rejected += ConnectionValidationIssue(src, dst, spec.relationshipType, "Bilingual explanation missing")
            return@forEach
        }
        val dedupKey = "$src->${dst}:${spec.relationshipType.name}"
        if (!seenKeys.add(dedupKey)) {
            rejected += ConnectionValidationIssue(src, dst, spec.relationshipType, "Duplicate connection")
            return@forEach
        }

        val isOrderingEdge = spec.relationshipType == RelationshipType.PREREQUISITE ||
            spec.relationshipType == RelationshipType.BUILDS_ON
        if (isOrderingEdge) {
            if (createsDirectedCycle(src, dst)) {
                rejected += ConnectionValidationIssue(src, dst, spec.relationshipType, "Circular dependency in PREREQUISITE/BUILDS_ON graph")
                return@forEach
            }
            directedAdj.getOrPut(src) { mutableSetOf() }.add(dst)
        }

        val id = "${src}_${dst}_${spec.relationshipType.name.lowercase()}"
        valid += ValidatedTopicConnection(
            id = id,
            sourceTopicId = src,
            targetTopicId = dst,
            sourceCategoryId = srcLesson.categoryId,
            targetCategoryId = dstLesson.categoryId,
            relationshipType = spec.relationshipType,
            relevance = spec.relevance,
            explanation = if (isId) spec.explanationId else spec.explanationEn,
            evidenceBasis = if (isId) spec.evidenceBasisId else spec.evidenceBasisEn,
            practicalExample = if (isId) spec.practicalExampleId else spec.practicalExampleEn,
            isCrossDomain = srcLesson.categoryId != dstLesson.categoryId,
        )
    }

    return ConnectionValidationResult(validConnections = valid, rejectedIssues = rejected)
}

/**
 * Derives an evidence-strict [TopicNodeStatus] from real [TopicReviewAssessment] and lesson activity.
 * Viewing/opening screens never advances status. Single-session completion never masquerades as mastery.
 */
fun resolveTopicNodeStatus(assessment: TopicReviewAssessment): TopicNodeStatus {
    val lesson = assessment.lesson
    if (assessment.status == TopicReviewStatus.NO_EVIDENCE) {
        return TopicNodeStatus.NOT_STARTED
    }
    if (assessment.needsReinforcement ||
        (assessment.reviewCount > 0 && assessment.isDueForReview && assessment.overdueDays > 0)
    ) {
        return TopicNodeStatus.NEEDS_REINFORCEMENT
    }
    if (assessment.masteryStage == MasteryStage.MASTERED) {
        return TopicNodeStatus.MASTERED
    }
    if (assessment.masteryStage == MasteryStage.RETAINED && lesson.isCompleted) {
        return TopicNodeStatus.RETAINED
    }
    if (assessment.reviewCount >= 1) {
        return TopicNodeStatus.REVIEWED
    }
    if (lesson.isCompleted) {
        return TopicNodeStatus.COMPLETED
    }
    return TopicNodeStatus.STARTED
}

fun buildPersonalKnowledgeGraph(
    categories: List<CategorySummary>,
    lessons: List<LessonSummary>,
    activity: StoredActivityData,
    growthLogs: List<GrowthActionRecord>,
    focusCategoryIds: List<String>,
    language: AppLanguage,
    connectionSpecs: List<TopicConnectionSpec> = CURATED_TOPIC_CONNECTION_SPECS,
    retentionAnalytics: RetentionAnalyticsSummary? = null,
    nowEpochMs: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
): KnowledgeGraphModel {
    val validation = validateTopicConnections(connectionSpecs, lessons, language)
    val connections = validation.validConnections

    val analytics = retentionAnalytics ?: computeRetentionAnalytics(
        lessons = lessons,
        activity = activity,
        growthLogs = growthLogs,
        focusCategoryIds = focusCategoryIds,
        nowEpochMs = nowEpochMs,
        timeZone = timeZone,
    )
    val assessmentByLessonId = analytics.assessments.associateBy { it.lesson.id }

    val outgoingByLesson = connections.groupBy { it.sourceTopicId }
    val incomingByLesson = connections.groupBy { it.targetTopicId }

    val nodes = lessons.map { lesson ->
        val assessment = assessmentByLessonId[lesson.id] ?: evaluateTopicReviewStatus(
            lesson = lesson,
            progress = activity.progress[lesson.id],
            reviewState = activity.reviewStates[lesson.id],
            growthLogsForLesson = growthLogs.filter { it.lessonId == lesson.id },
            focusCategoryIds = focusCategoryIds,
            nowEpochMs = nowEpochMs,
            timeZone = timeZone,
        )
        val status = resolveTopicNodeStatus(assessment)
        val outList = outgoingByLesson[lesson.id].orEmpty()
        val inList = incomingByLesson[lesson.id].orEmpty()
        val crossNeighbors = buildSet {
            outList.filter { it.isCrossDomain }.forEach { add(it.targetTopicId) }
            inList.filter { it.isCrossDomain }.forEach { add(it.sourceTopicId) }
        }
        KnowledgeGraphNode(
            lesson = lesson,
            status = status,
            masteryStage = assessment.masteryStage,
            isDueForReview = assessment.isDueForReview,
            needsReinforcement = assessment.needsReinforcement,
            overdueDays = assessment.overdueDays,
            reviewCount = assessment.reviewCount,
            lastScorePercent = assessment.lastScorePercent,
            outgoingCount = outList.size,
            incomingCount = inList.size,
            crossDomainNeighborCount = crossNeighbors.size,
        )
    }

    val nodesById = nodes.associateBy { it.lesson.id }

    val clusters = categories.map { cat ->
        val catNodes = nodes.filter { it.lesson.categoryId == cat.id }
        val catCrossLinks = connections.count {
            it.isCrossDomain && (it.sourceCategoryId == cat.id || it.targetCategoryId == cat.id)
        }
        DomainClusterSummary(
            category = cat,
            nodes = catNodes,
            completedCount = catNodes.count { it.lesson.isCompleted },
            retainedOrMasteredCount = catNodes.count {
                it.status == TopicNodeStatus.RETAINED || it.status == TopicNodeStatus.MASTERED
            },
            startedCount = catNodes.count { it.hasAnyActivity },
            needsReinforcementCount = catNodes.count { it.status == TopicNodeStatus.NEEDS_REINFORCEMENT },
            crossDomainLinksCount = catCrossLinks,
        )
    }

    val exploredBridges = connections.count { conn ->
        if (!conn.isCrossDomain) return@count false
        val srcActive = nodesById[conn.sourceTopicId]?.hasAnyActivity == true
        val dstActive = nodesById[conn.targetTopicId]?.hasAnyActivity == true
        srcActive && dstActive
    }

    return KnowledgeGraphModel(
        nodes = nodes,
        nodesById = nodesById,
        connections = connections,
        validationIssues = validation.rejectedIssues,
        domainClusters = clusters,
        crossDomainConnectionCount = connections.count { it.isCrossDomain },
        activeDomainCount = clusters.count { it.hasActivity },
        exploredCrossDomainBridgesCount = exploredBridges,
        completedCount = nodes.count { it.lesson.isCompleted },
        retainedCount = nodes.count { it.status == TopicNodeStatus.RETAINED || it.status == TopicNodeStatus.MASTERED },
        masteredCount = nodes.count { it.status == TopicNodeStatus.MASTERED },
        needsReinforcementCount = nodes.count { it.status == TopicNodeStatus.NEEDS_REINFORCEMENT },
        dueReviewCount = nodes.count { it.isDueForReview },
    )
}

fun connectionsForLesson(
    graph: KnowledgeGraphModel,
    lessonId: String,
): List<ResolvedTopicConnection> {
    if (graph.connections.isEmpty()) return emptyList()
    val result = mutableListOf<ResolvedTopicConnection>()
    graph.connections.forEach { conn ->
        when {
            conn.sourceTopicId == lessonId -> {
                val targetNode = graph.nodesById[conn.targetTopicId] ?: return@forEach
                result += ResolvedTopicConnection(
                    connection = conn,
                    isOutgoingFromFocus = true,
                    relatedLesson = targetNode.lesson,
                    relatedStatus = targetNode.status,
                )
            }
            conn.targetTopicId == lessonId -> {
                val sourceNode = graph.nodesById[conn.sourceTopicId] ?: return@forEach
                result += ResolvedTopicConnection(
                    connection = conn,
                    isOutgoingFromFocus = false,
                    relatedLesson = sourceNode.lesson,
                    relatedStatus = sourceNode.status,
                )
            }
        }
    }
    return result.sortedWith(
        compareBy<ResolvedTopicConnection>(
            { if (it.connection.isCrossDomain) 0 else 1 },
            { it.connection.relevance.ordinal },
            { if (it.isOutgoingFromFocus) 0 else 1 },
            { it.relatedLesson.id },
        )
    )
}

/**
 * Cross-domain recommendation engine preserving strict CUYA priority order:
 * 1. Review genuinely due (or weak needing reinforcement)
 * 2. Started but unfinished topic
 * 3. Missing prerequisite for a started/completed/focused topic
 * 4. Conceptually connected expansion from an already-learned topic
 * 5. Cross-domain exploration bridging to under-explored or focus areas
 *
 * Guarantees zero duplicate lesson IDs and respects [excludeLessonIds] so Home cards never collide.
 */
fun computeCrossDomainRecommendations(
    graph: KnowledgeGraphModel,
    retentionAnalytics: RetentionAnalyticsSummary,
    focusCategoryIds: List<String>,
    language: AppLanguage,
    excludeLessonIds: Set<String> = emptySet(),
    limit: Int = 3,
): List<CrossDomainRecommendation> {
    if (limit <= 0 || graph.nodes.isEmpty()) return emptyList()
    val isId = language == AppLanguage.ID
    val focusSet = focusCategoryIds.toSet()
    val chosenIds = HashSet<String>(excludeLessonIds)
    val results = mutableListOf<CrossDomainRecommendation>()

    fun tryAdd(rec: CrossDomainRecommendation): Boolean {
        if (results.size >= limit) return false
        if (!chosenIds.add(rec.lesson.id)) return false
        results += rec
        return true
    }

    // Priority 1: Review genuinely due or weak topic
    retentionAnalytics.prioritizedQueue
        .asSequence()
        .filter { it.isDueForReview || it.needsReinforcement }
        .forEach { assessment ->
            if (results.size >= limit) return results
            val reason = when {
                assessment.overdueDays > 0 && isId ->
                    "Jatuh tempo review ${assessment.overdueDays} hari — segarkan ingatan aktif sekarang"
                assessment.overdueDays > 0 ->
                    "Review overdue by ${assessment.overdueDays} day(s) — reinforce active recall now"
                assessment.needsReinforcement && isId ->
                    "Perlu penguatan agar konsep tetap kuat sebelum melangkah lebih jauh"
                assessment.needsReinforcement ->
                    "Needs reinforcement to solidify core understanding before advancing"
                isId ->
                    "Waktunya tinjauan retensi terjadwal"
                else ->
                    "Scheduled spaced-recall check is ready"
            }
            tryAdd(
                CrossDomainRecommendation(
                    lesson = assessment.lesson,
                    type = CrossDomainRecommendationType.DUE_REVIEW,
                    targetStage = LessonStage.LEARN,
                    reason = reason,
                    isCrossDomain = false,
                )
            )
        }

    // Priority 2: Started but unfinished
    graph.nodes
        .asSequence()
        .filter { !it.lesson.isCompleted && it.hasAnyActivity }
        .sortedBy { if (it.lesson.categoryId in focusSet) 0 else 1 }
        .forEach { node ->
            if (results.size >= limit) return results
            val lesson = node.lesson
            val nextStage = when {
                lesson.bestQuizScore == null -> LessonStage.QUIZ
                !lesson.isDecisionLabCompleted -> LessonStage.DECISION_LAB
                else -> LessonStage.REFLECT
            }
            val reason = if (isId) {
                "Sudah dimulai dan belum tuntas — selesaikan siklus topic ini"
            } else {
                "Already started and unfinished — complete this topic loop"
            }
            tryAdd(
                CrossDomainRecommendation(
                    lesson = lesson,
                    type = CrossDomainRecommendationType.UNFINISHED_STARTED,
                    targetStage = nextStage,
                    reason = reason,
                    isCrossDomain = false,
                )
            )
        }

    // Priority 3: Needed PREREQUISITE (or foundational BUILDS_ON) for a started/completed/focused topic
    val activeOrFocusedTargets = graph.nodes.filter {
        it.hasAnyActivity || it.lesson.categoryId in focusSet
    }.map { it.lesson.id }.toSet()

    graph.connections
        .asSequence()
        .filter {
            (it.relationshipType == RelationshipType.PREREQUISITE ||
                (it.relationshipType == RelationshipType.BUILDS_ON && it.relevance == ConnectionRelevance.FOUNDATIONAL)) &&
                it.targetTopicId in activeOrFocusedTargets
        }
        .sortedBy { it.relevance.ordinal }
        .forEach { conn ->
            if (results.size >= limit) return results
            val prereqNode = graph.nodesById[conn.sourceTopicId] ?: return@forEach
            val targetNode = graph.nodesById[conn.targetTopicId] ?: return@forEach
            if (prereqNode.lesson.isCompleted) return@forEach
            val reason = if (isId) {
                "Fondasi penting untuk memahami “${targetNode.lesson.title}” secara utuh"
            } else {
                "Key prerequisite that deepens “${targetNode.lesson.title}”"
            }
            tryAdd(
                CrossDomainRecommendation(
                    lesson = prereqNode.lesson,
                    type = CrossDomainRecommendationType.PREREQUISITE_NEEDED,
                    targetStage = LessonStage.LEARN,
                    reason = reason,
                    bridgeSourceLesson = targetNode.lesson,
                    relationshipType = conn.relationshipType,
                    isCrossDomain = conn.isCrossDomain,
                )
            )
        }

    // Priority 4: Conceptually connected expansion from active/completed topics
    val learnedNodes = graph.nodes.filter { it.hasAnyActivity }
    if (learnedNodes.isNotEmpty()) {
        val learnedIds = learnedNodes.map { it.lesson.id }.toSet()
        graph.connections
            .asSequence()
            .filter {
                (it.sourceTopicId in learnedIds && graph.nodesById[it.targetTopicId]?.lesson?.isCompleted == false) ||
                    (it.targetTopicId in learnedIds && graph.nodesById[it.sourceTopicId]?.lesson?.isCompleted == false)
            }
            .sortedWith(
                compareBy<ValidatedTopicConnection>(
                    { if (it.isCrossDomain) 0 else 1 },
                    { it.relevance.ordinal },
                )
            )
            .forEach { conn ->
                if (results.size >= limit) return results
                val sourceIsLearned = conn.sourceTopicId in learnedIds &&
                    graph.nodesById[conn.targetTopicId]?.lesson?.isCompleted == false
                val candidateNode = if (sourceIsLearned) graph.nodesById[conn.targetTopicId] else graph.nodesById[conn.sourceTopicId]
                val bridgeNode = if (sourceIsLearned) graph.nodesById[conn.sourceTopicId] else graph.nodesById[conn.targetTopicId]
                if (candidateNode == null || bridgeNode == null) return@forEach
                val reason = if (isId) {
                    "Terhubung langsung dengan “${bridgeNode.lesson.title}” — lihat penerapannya di ${candidateNode.lesson.categoryTitle}"
                } else {
                    "Connects directly to “${bridgeNode.lesson.title}” — apply it in ${candidateNode.lesson.categoryTitle}"
                }
                tryAdd(
                    CrossDomainRecommendation(
                        lesson = candidateNode.lesson,
                        type = CrossDomainRecommendationType.CONNECTED_EXPANSION,
                        targetStage = LessonStage.LEARN,
                        reason = reason,
                        bridgeSourceLesson = bridgeNode.lesson,
                        relationshipType = conn.relationshipType,
                        isCrossDomain = conn.isCrossDomain,
                    )
                )
            }
    }

    // Priority 5: Relevant cross-domain exploration (under-explored domains + focus areas)
    val underExploredDomainIds = graph.domainClusters
        .filter { !it.hasActivity }
        .map { it.category.id }
        .toSet()

    graph.nodes
        .asSequence()
        .filter { !it.lesson.isCompleted }
        .sortedWith(
            compareBy<KnowledgeGraphNode>(
                { if (it.lesson.categoryId in focusSet) 0 else 1 },
                { if (it.lesson.categoryId in underExploredDomainIds) 0 else 1 },
                { -it.crossDomainNeighborCount },
            )
        )
        .forEach { node ->
            if (results.size >= limit) return results
            val reason = when {
                node.lesson.categoryId in focusSet && isId ->
                    "Membuka bidang fokus Anda dengan ${node.crossDomainNeighborCount} koneksi lintas domain"
                node.lesson.categoryId in focusSet ->
                    "Matches your focus area with ${node.crossDomainNeighborCount} cross-domain bridge(s)"
                node.lesson.categoryId in underExploredDomainIds && isId ->
                    "Eksplorasi lintas domain baru untuk memperluas sudut pandang"
                node.lesson.categoryId in underExploredDomainIds ->
                    "Fresh cross-domain exploration to broaden perspective"
                isId ->
                    "Topik terhubung lintas bidang yang siap dipelajari"
                else ->
                    "Cross-domain topic ready to explore"
            }
            tryAdd(
                CrossDomainRecommendation(
                    lesson = node.lesson,
                    type = CrossDomainRecommendationType.CROSS_DOMAIN_BRIDGE,
                    targetStage = LessonStage.LEARN,
                    reason = reason,
                    isCrossDomain = true,
                )
            )
        }

    return results
}

/**
 * Generates strictly conservative, evidence-based cross-domain growth insights.
 * Never claims personality types, intelligence traits, or unverified histories.
 */
fun computeCrossDomainGrowthInsights(
    graph: KnowledgeGraphModel,
    language: AppLanguage,
): List<CrossDomainInsight> {
    val isId = language == AppLanguage.ID
    val activeNodes = graph.nodes.filter { it.hasAnyActivity }

    if (activeNodes.isEmpty()) {
        return listOf(
            CrossDomainInsight(
                id = "graph_insufficient_activity",
                claim = if (isId) {
                    "Peta pengetahuan pribadi siap dibangun"
                } else {
                    "Your personal knowledge graph is ready to grow"
                },
                reason = if (isId) {
                    "Struktur katalog sudah memiliki ${graph.totalConnectionsCount} hubungan konsep lintas 6 bidang, namun aktivitas pribadi Anda masih 0."
                } else {
                    "The catalog maps ${graph.totalConnectionsCount} verified concept links across 6 areas, while your personal activity is still 0."
                },
                localEvidence = if (isId) "0 dari ${graph.totalTopicsCount} topik dimulai di perangkat" else "0 of ${graph.totalTopicsCount} topics started locally",
                timeframeLabel = if (isId) "Semua waktu (data lokal)" else "All time (local data)",
                dataSufficiency = InsightDataSufficiency.INSUFFICIENT,
                actionLabel = if (isId) "Buka Peta Pengetahuan" else "Open Knowledge Map",
                opensKnowledgeMap = true,
            )
        )
    }

    val insights = mutableListOf<CrossDomainInsight>()
    val sufficiency = when {
        activeNodes.size >= 4 && graph.activeDomainCount >= 2 -> InsightDataSufficiency.GOOD
        else -> InsightDataSufficiency.LOW
    }

    // 1. Concrete active cross-domain bridge formed by user
    val activeBridge = graph.connections.firstOrNull { conn ->
        conn.isCrossDomain &&
            graph.nodesById[conn.sourceTopicId]?.hasAnyActivity == true &&
            graph.nodesById[conn.targetTopicId]?.hasAnyActivity == true
    }
    if (activeBridge != null) {
        val src = graph.nodesById[activeBridge.sourceTopicId]!!.lesson
        val dst = graph.nodesById[activeBridge.targetTopicId]!!.lesson
        insights += CrossDomainInsight(
            id = "bridge_${activeBridge.id}",
            claim = if (isId) {
                "Jembatan lintas domain aktif: ${src.categoryTitle} → ${dst.categoryTitle}"
            } else {
                "Active cross-domain bridge: ${src.categoryTitle} → ${dst.categoryTitle}"
            },
            reason = activeBridge.explanation,
            localEvidence = if (isId) {
                "Kedua topik tercatat aktif lokal: “${src.title}” dan “${dst.title}”"
            } else {
                "Both topics have local activity: “${src.title}” and “${dst.title}”"
            },
            timeframeLabel = if (isId) "Progres lokal terkini" else "Recent local progress",
            dataSufficiency = sufficiency,
            actionLabel = if (isId) "Lihat di Peta Konsep" else "Inspect in Map",
            targetLessonId = dst.id,
            opensKnowledgeMap = true,
        )
    }

    // 2. Missing prerequisite affecting a started/completed topic
    val missingPrereqConn = graph.connections.firstOrNull { conn ->
        conn.relationshipType == RelationshipType.PREREQUISITE &&
            graph.nodesById[conn.targetTopicId]?.hasAnyActivity == true &&
            graph.nodesById[conn.sourceTopicId]?.lesson?.isCompleted == false
    }
    if (missingPrereqConn != null) {
        val prereq = graph.nodesById[missingPrereqConn.sourceTopicId]!!.lesson
        val target = graph.nodesById[missingPrereqConn.targetTopicId]!!.lesson
        insights += CrossDomainInsight(
            id = "missing_prereq_${prereq.id}",
            claim = if (isId) {
                "Prasyarat konsep siap memperkuat “${target.title}”"
            } else {
                "Prerequisite concept can deepen “${target.title}”"
            },
            reason = missingPrereqConn.explanation,
            localEvidence = if (isId) {
                "“${target.title}” sudah dimulai/selesai, sementara fondasi “${prereq.title}” belum dituntaskan"
            } else {
                "“${target.title}” has activity, while foundation “${prereq.title}” is not yet completed"
            },
            timeframeLabel = if (isId) "Struktur prasyarat lokal" else "Local prerequisite check",
            dataSufficiency = sufficiency,
            actionLabel = if (isId) "Buka “${prereq.title}”" else "Open “${prereq.title}”",
            targetLessonId = prereq.id,
            targetCategoryId = prereq.categoryId,
        )
    }

    // 3. Ready next transfer from an already-completed or active topic to an unstarted cross-domain neighbor
    val readyTransfer = graph.connections.firstOrNull { conn ->
        conn.isCrossDomain &&
            graph.nodesById[conn.sourceTopicId]?.hasAnyActivity == true &&
            graph.nodesById[conn.targetTopicId]?.hasAnyActivity == false
    }
    if (readyTransfer != null) {
        val src = graph.nodesById[readyTransfer.sourceTopicId]!!.lesson
        val dst = graph.nodesById[readyTransfer.targetTopicId]!!.lesson
        insights += CrossDomainInsight(
            id = "transfer_${readyTransfer.id}",
            claim = if (isId) {
                "Terapkan wawasan “${src.title}” ke bidang ${dst.categoryTitle}"
            } else {
                "Transfer “${src.title}” into ${dst.categoryTitle}"
            },
            reason = readyTransfer.explanation,
            localEvidence = if (isId) {
                "Anda sudah beraktivitas di “${src.title}”; topik “${dst.title}” belum dimulai"
            } else {
                "You engaged with “${src.title}”; “${dst.title}” has 0 activity yet"
            },
            timeframeLabel = if (isId) "Berdasarkan progres saat ini" else "Based on current progress",
            dataSufficiency = sufficiency,
            actionLabel = if (isId) "Jelajahi “${dst.title}”" else "Explore “${dst.title}”",
            targetLessonId = dst.id,
            targetCategoryId = dst.categoryId,
        )
    }

    // 4. Conservative reinforcement insight if any topic needs reinforcement
    val weakNode = graph.nodes.firstOrNull { it.status == TopicNodeStatus.NEEDS_REINFORCEMENT }
    if (weakNode != null && insights.size < 3) {
        insights += CrossDomainInsight(
            id = "reinforce_${weakNode.lesson.id}",
            claim = if (isId) {
                "Perkuat fondasi “${weakNode.lesson.title}” (${weakNode.totalConnectionCount} koneksi)"
            } else {
                "Reinforce foundation “${weakNode.lesson.title}” (${weakNode.totalConnectionCount} connections)"
            },
            reason = if (isId) {
                "Konsep ini terhubung dengan ${weakNode.totalConnectionCount} topik lain dan saat ini membutuhkan penguatan retensi."
            } else {
                "This concept connects to ${weakNode.totalConnectionCount} other topics and currently needs recall reinforcement."
            },
            localEvidence = weakNode.lastScorePercent?.let {
                if (isId) "Skor terakhir: $it% • terhubung ke ${weakNode.crossDomainNeighborCount} topik lintas domain"
                else "Last score: $it% • linked to ${weakNode.crossDomainNeighborCount} cross-domain topic(s)"
            } ?: if (isId) "Jadwal tinjauan memerlukan penguatan" else "Review schedule indicates reinforcement needed",
            timeframeLabel = if (isId) "Jadwal retensi saat ini" else "Current retention schedule",
            dataSufficiency = sufficiency,
            actionLabel = if (isId) "Tinjau di Peta Pengetahuan" else "Review in Knowledge Map",
            targetLessonId = weakNode.lesson.id,
            opensKnowledgeMap = true,
        )
    }

    return insights.take(3)
}
