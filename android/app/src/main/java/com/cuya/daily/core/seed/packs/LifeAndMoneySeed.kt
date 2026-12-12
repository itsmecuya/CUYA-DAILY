package com.cuya.daily.core.seed.packs

import com.cuya.daily.core.database.entity.DecisionScenarioEntity
import com.cuya.daily.core.database.entity.LessonEntity
import com.cuya.daily.core.database.entity.LessonLocalizationEntity
import com.cuya.daily.core.database.entity.QuizQuestionEntity
import com.cuya.daily.core.model.ConceptSection
import com.cuya.daily.core.model.ContentOrigin
import com.cuya.daily.core.model.DecisionOption
import com.cuya.daily.core.model.LearningCategoryId
import com.cuya.daily.core.model.LearningReference
import com.cuya.daily.core.seed.CategoryPackSlice
import com.cuya.daily.core.seed.CoreCategoriesCatalog

internal object LifeAndMoneySeed {

    private val lp = LearningCategoryId.LIFE_PERSONAL_DEVELOPMENT.slug
    private val me = LearningCategoryId.MONEY_ENTREPRENEURSHIP.slug

    fun build(): CategoryPackSlice = CategoryPackSlice(
        lessons = lessons,
        lessonLocalizations = lessonLocalizations,
        quizQuestions = quizQuestions,
        decisionScenarios = decisionScenarios
    )

    private val lessons = listOf(
        LessonEntity(
            id = "lp_01",
            categoryId = lp,
            orderIndex = 1,
            estimatedMinutes = 4,
            origin = ContentOrigin.BUNDLED_OFFLINE,
            sourcePackId = CoreCategoriesCatalog.CORE_PACK_ID,
            contentVersion = CoreCategoriesCatalog.CORE_CONTENT_VERSION,
            updatedAtEpochMs = CoreCategoriesCatalog.SEED_UPDATED_EPOCH_MS
        ),
        LessonEntity(
            id = "lp_02",
            categoryId = lp,
            orderIndex = 2,
            estimatedMinutes = 4,
            origin = ContentOrigin.BUNDLED_OFFLINE,
            sourcePackId = CoreCategoriesCatalog.CORE_PACK_ID,
            contentVersion = CoreCategoriesCatalog.CORE_CONTENT_VERSION,
            updatedAtEpochMs = CoreCategoriesCatalog.SEED_UPDATED_EPOCH_MS
        ),
        LessonEntity(
            id = "me_01",
            categoryId = me,
            orderIndex = 1,
            estimatedMinutes = 4,
            origin = ContentOrigin.BUNDLED_OFFLINE,
            sourcePackId = CoreCategoriesCatalog.CORE_PACK_ID,
            contentVersion = CoreCategoriesCatalog.CORE_CONTENT_VERSION,
            updatedAtEpochMs = CoreCategoriesCatalog.SEED_UPDATED_EPOCH_MS
        ),
        LessonEntity(
            id = "me_02",
            categoryId = me,
            orderIndex = 2,
            estimatedMinutes = 5,
            origin = ContentOrigin.BUNDLED_OFFLINE,
            sourcePackId = CoreCategoriesCatalog.CORE_PACK_ID,
            contentVersion = CoreCategoriesCatalog.CORE_CONTENT_VERSION,
            updatedAtEpochMs = CoreCategoriesCatalog.SEED_UPDATED_EPOCH_MS
        )
    )

    private val lessonLocalizations = listOf(
        // ---------------- lp_01 (ID & EN) ----------------
        LessonLocalizationEntity(
            lessonId = "lp_01",
            languageCode = "id",
            title = "Arsitektur Kebiasaan: Pemicu, Rutinitas, dan Lingkungan",
            summaryIntro = "Merancang kebiasaan positif yang bertahan lama dengan mengubah lingkungan dan gesekan, bukan mengandalkan motivasi semata.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Anatomi Lingkaran Kebiasaan",
                    body = "Dalam psikologi perilaku, kebiasaan terbentuk melalui siklus tiga tahap: Pemicu (konteks waktu, tempat, atau emosi), Rutinitas (perilaku yang otomatis dijalankan), dan Imbalan (rasa lega atau kepuasan yang memperkuat jalur tersebut). Mengubah kebiasaan hampir selalu lebih efektif dengan mengganti rutinitas pada pemicu yang sama atau mengubah pemicunya."
                ),
                ConceptSection(
                    heading = "Mengelola Gesekan Lingkungan",
                    body = "Motivasi bersifat fluktuatif—tinggi di pagi hari yang segar, rendah saat lelah di malam hari. Karena itu, arsitektur lingkungan bekerja lebih konsisten: kurangi langkah yang diperlukan untuk kebiasaan baik dan tambahkan gesekan kecil untuk kebiasaan yang ingin dikurangi.",
                    practicalExample = "Letakkan buku atau catatan belajar di meja sebelum tidur, dan pindahkan aplikasi hiburan keluar dari layar utama ponsel."
                ),
                ConceptSection(
                    heading = "Aturan Skala Minimum pada Hari Berat",
                    body = "Kebiasaan jarang putus karena satu hari sibuk; ia putus ketika standar 'sempurna' membuat kita berhenti total saat energi turun. Memiliki versi minimum 5 menit menjaga kesinambungan identitas belajar tanpa menekan mental."
                )
            ),
            keyTakeaways = listOf(
                "Kebiasaan digerakkan oleh pemicu konteks dan imbalan, bukan sekadar tekad kuat.",
                "Desain lingkungan menurunkan kebutuhan disiplin mental harian.",
                "Tetapkan versi minimum 5 menit agar konsistensi tidak patah saat hari sibuk."
            ),
            references = listOf(
                LearningReference(
                    title = "Psychology 2e — Learning and Operant Conditioning",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/psychology-2e/pages/6-3-operant-conditioning"
                ),
                LearningReference(
                    title = "Psychology of Habit (Wood & Rünger, 2016)",
                    source = "Annual Review of Psychology",
                    license = "Academic Reference",
                    url = "https://doi.org/10.1146/annurev-psych-122414-033417"
                )
            ),
            reflectionPrompt = "Kebiasaan positif apa yang paling sering gagal karena standar awal Anda terlalu berat, dan seperti apa versi 5 menitnya?"
        ),
        LessonLocalizationEntity(
            lessonId = "lp_01",
            languageCode = "en",
            title = "Habit Architecture: Cues, Friction, and Environment Design",
            summaryIntro = "Build durable daily habits by reshaping context cues and friction rather than relying on willpower spikes.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "The Cue–Routine–Reward Loop",
                    body = "Behavioral psychology shows habits run on a three-part loop: a contextual cue (time, location, or emotional state), a routine, and a reward that reinforces the loop. Replacing the routine around an existing cue—or removing the cue—works far better than abstract self-criticism."
                ),
                ConceptSection(
                    heading = "Designing Friction Intentionally",
                    body = "Willpower fluctuates across the day, dropping sharply under fatigue or stress. Environment design bypasses that volatility: reduce steps toward desired actions and add slight friction to distractions.",
                    practicalExample = "Place tomorrow's notebook on your desk at night and move social feeds off your phone's home screen."
                ),
                ConceptSection(
                    heading = "Minimum Viable Consistency",
                    body = "Habits rarely break from one busy day; they collapse when all-or-nothing perfectionism turns a missed hour into total abandonment. A 5-minute fallback preserves continuity on exhausting days."
                )
            ),
            keyTakeaways = listOf(
                "Context cues and rewards sustain habits more reliably than bursts of motivation.",
                "Adding friction to distractions and removing friction from learning saves willpower.",
                "A 5-minute floor keeps momentum alive during demanding weeks."
            ),
            references = listOf(
                LearningReference(
                    title = "Psychology 2e — Learning and Operant Conditioning",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/psychology-2e/pages/6-3-operant-conditioning"
                ),
                LearningReference(
                    title = "Psychology of Habit (Wood & Rünger, 2016)",
                    source = "Annual Review of Psychology",
                    license = "Academic Reference",
                    url = "https://doi.org/10.1146/annurev-psych-122414-033417"
                )
            ),
            reflectionPrompt = "Which helpful habit collapsed in the past because your daily minimum was too ambitious, and what would a 5-minute floor look like?"
        ),

        // ---------------- lp_02 (ID & EN) ----------------
        LessonLocalizationEntity(
            lessonId = "lp_02",
            languageCode = "id",
            title = "Manajemen Energi Mental & Pemulihan Perhatian",
            summaryIntro = "Memahami batas kapasitas fokus terarah dan cara memulihkan ketajaman berpikir tanpa menunggu kelelahan kronis.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Perhatian Terarah adalah Sumber Daya Terbatas",
                    body = "Berbeda dengan keyakinan bahwa kita bisa memaksa fokus selama 12 jam penuh, perhatian terarah (directed attention) untuk berpikir analitis mengalami kelelahan seiring beban kerja. Saat kelelahan menumpuk, kualitas keputusan turun dan kita lebih mudah tergoda tugas dangkal."
                ),
                ConceptSection(
                    heading = "Istirahat Pasif vs Pemulihan Perhatian",
                    body = "Menggulir linimasa media sosial saat jeda kerja sering terasa seperti istirahat, padahal otak tetap memproses banjir rangsangan baru yang menghambat pemulihan. Teori Pemulihan Perhatian (Attention Restoration Theory) menunjukkan jeda tanpa layar, berjalan kaki singkat, atau melihat lingkungan alami jauh lebih cepat menyegarkan fokus.",
                    practicalExample = "Setelah satu blok kerja mendalam 45 menit, berdiri dan lihat pemandangan luar atau lakukan peregangan 5 menit tanpa memeriksa notifikasi."
                ),
                ConceptSection(
                    heading = "Mengenali Sinyal Awal Kelelahan Kronis",
                    body = "WHO mendefinisikan burnout sebagai fenomena pekerjaan akibat stres kronis yang tidak terkelola dengan baik, ditandai oleh kelelahan energi, jarak emosional, dan penurunan efektivitas. Menjadwal ulang beban kerja saat sinyal awal muncul jauh lebih murah daripada memulihkan kelelahan berat."
                )
            ),
            keyTakeaways = listOf(
                "Kualitas fokus menurun bila perhatian terarah dipaksa tanpa jeda pemulihan.",
                "Beralih ke layar lain saat istirahat sering tetap menguras kapasitas kognitif.",
                "Pemulihan singkat bebas notifikasi menjaga kejernihan berpikir jangka panjang."
            ),
            references = listOf(
                LearningReference(
                    title = "Burn-out an 'occupational phenomenon' (ICD-11)",
                    source = "World Health Organization (WHO)",
                    license = "WHO Public Information",
                    url = "https://www.who.int/news/item/28-05-2019-burn-out-an-occupational-phenomenon-international-classification-of-diseases"
                ),
                LearningReference(
                    title = "The Restorative Benefits of Nature (Attention Restoration Theory)",
                    source = "Kaplan, S. (Journal of Environmental Psychology, 1995)",
                    license = "Academic Reference",
                    url = "https://doi.org/10.1016/0272-4944(95)90001-2"
                )
            ),
            reflectionPrompt = "Bagaimana cara Anda beristirahat saat jeda kerja selama ini—apakah benar-benar memulihkan kejernihan pikiran atau justru membuat lebih lelah?"
        ),
        LessonLocalizationEntity(
            lessonId = "lp_02",
            languageCode = "en",
            title = "Mental Energy Management & Attention Restoration",
            summaryIntro = "Respect the limits of directed focus and use real cognitive recovery before exhaustion erodes judgment.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Directed Attention Depletes Over Time",
                    body = "Analytical problem-solving draws on directed attention—a finite cognitive resource. Pushing through depleted attention lowers decision quality, increases impulsivity, and creates the illusion of busyness without meaningful output."
                ),
                ConceptSection(
                    heading = "Passive Screen Breaks vs. True Restoration",
                    body = "Scrolling fast-paced feeds during a break keeps attentional circuits firing continuously. Attention Restoration Theory finds that brief screen-free pauses, light walking, or looking at natural scenes allow directed attention mechanisms to reset.",
                    practicalExample = "After a focused 45-minute block, step away for a 5-minute walk or window break without checking notifications."
                ),
                ConceptSection(
                    heading = "Catching Early Burnout Signals",
                    body = "The World Health Organization describes burnout as unmanaged chronic workplace stress marked by energy depletion, mental distance, and reduced efficacy. Adjusting scope and recovery early prevents prolonged downturns."
                )
            ),
            keyTakeaways = listOf(
                "Directed attention has finite daily capacity and degrades under continuous strain.",
                "Rapid feed-scrolling during breaks still taxes cognitive processing.",
                "Short screen-free pauses restore judgment faster than passive multitasking."
            ),
            references = listOf(
                LearningReference(
                    title = "Burn-out an 'occupational phenomenon' (ICD-11)",
                    source = "World Health Organization (WHO)",
                    license = "WHO Public Information",
                    url = "https://www.who.int/news/item/28-05-2019-burn-out-an-occupational-phenomenon-international-classification-of-diseases"
                ),
                LearningReference(
                    title = "The Restorative Benefits of Nature (Attention Restoration Theory)",
                    source = "Kaplan, S. (Journal of Environmental Psychology, 1995)",
                    license = "Academic Reference",
                    url = "https://doi.org/10.1016/0272-4944(95)90001-2"
                )
            ),
            reflectionPrompt = "Look at your typical break between tasks—does it genuinely restore your clarity, or leave your mind noisier?"
        ),

        // ---------------- me_01 (ID & EN) ----------------
        LessonLocalizationEntity(
            lessonId = "me_01",
            languageCode = "id",
            title = "Arus Kas Pribadi, Dana Darurat & Biaya Peluang",
            summaryIntro = "Memahami selisih kas nyata, fungsi penyangga darurat, dan biaya tersembunyi di balik setiap pilihan pengeluaran.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Mengapa Arus Kas Lebih Penting daripada Sekadar Besar Penghasilan",
                    body = "Stabilitas keuangan pribadi ditentukan oleh selisih antara arus kas masuk dan keluar secara konsisten, bukan semata angka pendapatan kotor. Ketika pengeluaran gaya hidup otomatis naik mengikuti setiap kenaikan penghasilan (lifestyle creep), kerentanan finansial tetap tinggi."
                ),
                ConceptSection(
                    heading = "Biaya Peluang (Opportunity Cost)",
                    body = "Dalam ilmu ekonomi, biaya suatu keputusan bukan hanya harga uang yang dibayarkan, melainkan nilai alternatif terbaik yang harus dilepaskan. Cicilan jangka panjang untuk barang konsumtif tidak hanya memotong gaji bulan ini, tetapi juga mengorbankan fleksibilitas untuk pendidikan, kesehatan, atau cadangan darurat di masa depan.",
                    practicalExample = "Sebelum menambah langganan bulanan baru, hitung nilainya selama 12 bulan penuh lalu bandingkan dengan kebutuhan prioritas lain."
                ),
                ConceptSection(
                    heading = "Fungsi Penyangga Dana Darurat",
                    body = "Dana darurat yang likuid bukanlah instrumen pencari keuntungan tinggi, melainkan asuransi ketenangan agar guncangan tak terduga—seperti kerusakan alat kerja atau kebutuhan medis—tidak memaksa Anda berutang dengan bunga tinggi."
                )
            ),
            keyTakeaways = listOf(
                "Kesehatan finansial bertumpu pada selisih arus kas bersih, bukan hanya pendapatan.",
                "Setiap komitmen pengeluaran membawa biaya peluang atas fleksibilitas masa depan.",
                "Dana darurat melindungi keputusan jangka panjang dari tekanan krisis mendadak."
            ),
            references = listOf(
                LearningReference(
                    title = "Principles of Economics 3e — Scarcity and Opportunity Cost",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/principles-economics-3e/pages/2-1-how-individuals-make-choices-based-on-their-budget-constraint"
                ),
                LearningReference(
                    title = "OECD/INFE Core Competencies Framework on Financial Literacy",
                    source = "OECD",
                    license = "OECD Open Reference",
                    url = "https://www.oecd.org/finance/financial-education/"
                )
            ),
            reflectionPrompt = "Pengeluaran rutin apa bulan ini yang jika dilihat dalam total 12 bulan sebenarnya mengorbankan tujuan pribadi yang lebih penting?"
        ),
        LessonLocalizationEntity(
            lessonId = "me_01",
            languageCode = "en",
            title = "Personal Cash Flow, Emergency Buffers & Opportunity Cost",
            summaryIntro = "Evaluate cash-flow resilience, liquid emergency buffers, and the hidden trade-offs behind recurring spending.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Net Cash Flow Beats Headline Income",
                    body = "Personal financial stability depends on the steady margin between inflow and outflow rather than gross income alone. When recurring expenses rise in lockstep with income—lifestyle creep—vulnerability remains unchanged."
                ),
                ConceptSection(
                    heading = "Understanding Opportunity Cost",
                    body = "Economically, the true cost of any choice is the highest-value alternative you give up. Taking on recurring fixed payments trades away future flexibility for skill-building, health buffers, or career transitions.",
                    practicalExample = "Multiply any new monthly subscription by 12 before signing up, and compare that annual figure to your top priority goal."
                ),
                ConceptSection(
                    heading = "Why Emergency Buffers Exist",
                    body = "A liquid emergency buffer is not meant to maximize yield—it buys decision stability so unexpected disruptions do not force high-interest debt or panic choices."
                )
            ),
            keyTakeaways = listOf(
                "Sustainable cash flow margin matters more than headline earnings.",
                "Every fixed cost carries an opportunity cost across future options.",
                "Liquid emergency reserves protect long-term choices during sudden shocks."
            ),
            references = listOf(
                LearningReference(
                    title = "Principles of Economics 3e — Scarcity and Opportunity Cost",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/principles-economics-3e/pages/2-1-how-individuals-make-choices-based-on-their-budget-constraint"
                ),
                LearningReference(
                    title = "OECD/INFE Core Competencies Framework on Financial Literacy",
                    source = "OECD",
                    license = "OECD Open Reference",
                    url = "https://www.oecd.org/finance/financial-education/"
                )
            ),
            reflectionPrompt = "Which recurring expense in your monthly budget looks small today, yet represents a significant opportunity cost over 12 months?"
        ),

        // ---------------- me_02 (ID & EN) ----------------
        LessonLocalizationEntity(
            lessonId = "me_02",
            languageCode = "id",
            title = "Validasi Masalah Nyata Sebelum Membangun Solusi",
            summaryIntro = "Menghindari pemborosan waktu dan biaya dengan menguji apakah masalah benar-benar menyakitkan bagi pengguna sebelum membangun produk penuh.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Kesalahan Terbesar Pemula: Jatuh Cinta pada Solusi",
                    body = "Banyak proyek usaha atau produk digital gagal bukan karena eksekusi teknis yang buruk, melainkan karena membangun sesuatu yang tidak benar-benar dibutuhkan atau dicari orang. Penulis produk sering menghabiskan berbulan-bulan menyempurnakan fitur sebelum pernah berbicara dengan lima calon pengguna nyata."
                ),
                ConceptSection(
                    heading = "Menggali Perilaku Masa Lalu, Bukan Janji Masa Depan",
                    body = "Jika Anda bertanya 'apakah Anda mau memakai aplikasi ini?', banyak orang menjawab 'ya' demi bersikap sopan. Pertanyaan validasi yang jujur menanyakan perilaku nyata di masa lalu: 'kapan terakhir kali masalah ini terjadi, dan apa yang sudah Anda lakukan atau bayar untuk mengatasinya?'",
                    practicalExample = "Sebelum membuat aplikasi catatan belanja kompleks, amati bagaimana 5 kenalan mencatat belanja minggu lalu—di kertas, chat ke diri sendiri, atau tidak sama sekali."
                ),
                ConceptSection(
                    heading = "MVP yang Benar-Benar Minimal dan Nol Pemborosan",
                    body = "Produk Layak Minimum (Minimum Viable Product) bukan versi produk yang asal jadi, melainkan eksperimen terkecil untuk menguji apakah solusi benar-benar memberi nilai nyata dengan risiko biaya mendekati nol."
                )
            ),
            keyTakeaways = listOf(
                "Validasi kekuatan masalah sebelum berinvestasi besar pada pembangunan solusi.",
                "Bukti perilaku masa lalu jauh lebih jujur daripada pujian hipotesis ('nanti saya pakai').",
                "Gunakan eksperimen berbiaya minimal untuk menguji nilai nyata."
            ),
            references = listOf(
                LearningReference(
                    title = "Entrepreneurship — Problem Identification and Customer Validation",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/entrepreneurship/pages/5-1-identifying-entrepreneurial-opportunity"
                )
            ),
            reflectionPrompt = "Jika Anda punya ide usaha atau produk saat ini, bukti nyata apa yang menunjukkan orang sudah berupaya menyelesaikan masalah itu hari ini?"
        ),
        LessonLocalizationEntity(
            lessonId = "me_02",
            languageCode = "en",
            title = "Validating Real Problems Before Building Solutions",
            summaryIntro = "Avoid wasted months and budget by testing whether a problem hurts enough for real users before building at full scale.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "The Builder's Trap: Falling in Love with Features",
                    body = "Many new ventures fail not from poor craftsmanship, but from solving a problem nobody feels urgently enough to adopt or pay for. Builders often polish features for months before interviewing five potential users."
                ),
                ConceptSection(
                    heading = "Ask About Past Behavior, Not Polite Promises",
                    body = "Asking 'would you use this?' usually produces polite yeses that vanish at launch. Reliable discovery focuses on concrete past behavior: when the problem last occurred, what workarounds they tried, and what cost—time or money—it created.",
                    practicalExample = "Before coding a complex task tool, ask five peers to show how they actually tracked tasks over the last seven days."
                ),
                ConceptSection(
                    heading = "Lean, Zero-Bloat MVP Testing",
                    body = "A Minimum Viable Product is not a sloppy release—it is the smallest focused test capable of proving real value while keeping financial and engineering risk near zero."
                )
            ),
            keyTakeaways = listOf(
                "Confirm problem urgency before investing heavily in full-scale solutions.",
                "Observed past workarounds beat hypothetical praise.",
                "Design minimal experiments that prove utility at near-zero cost."
            ),
            references = listOf(
                LearningReference(
                    title = "Entrepreneurship — Problem Identification and Customer Validation",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/entrepreneurship/pages/5-1-identifying-entrepreneurial-opportunity"
                )
            ),
            reflectionPrompt = "Think of an idea you want to build—what concrete evidence shows people are already trying to work around that problem today?"
        )
    )

    private val quizQuestions = listOf(
        // lp_01 ID
        QuizQuestionEntity(
            id = "lp_01_id_q1",
            lessonId = "lp_01",
            languageCode = "id",
            orderIndex = 1,
            questionText = "Tiga komponen utama dalam lingkaran kebiasaan menurut psikologi perilaku adalah...",
            options = listOf(
                "Pemicu, Rutinitas, dan Imbalan",
                "Target, Hukuman, dan Evaluasi Tahunan",
                "Motivasi, Bakat, dan Keberuntungan",
                "Jadwal, Pengingat, dan Denda"
            ),
            correctOptionIndex = 0,
            explanationText = "Kebiasaan bekerja melalui siklus Pemicu (konteks), Rutinitas (tindakan), dan Imbalan (penguatan)."
        ),
        QuizQuestionEntity(
            id = "lp_01_id_q2",
            lessonId = "lp_01",
            languageCode = "id",
            orderIndex = 2,
            questionText = "Mengapa desain lingkungan sering lebih andal daripada sekadar mengandalkan motivasi?",
            options = listOf(
                "Karena motivasi manusia berfluktuasi mengikuti energi dan kelelahan harian",
                "Karena lingkungan membuat seseorang tidak perlu berpikir sama sekali",
                "Karena motivasi tidak pernah membantu memulai kebiasaan apa pun",
                "Karena desain lingkungan hanya berlaku pada pagi hari"
            ),
            correctOptionIndex = 0,
            explanationText = "Saat lelah di akhir hari, tekad menurun; lingkungan dengan gesekan rendah memudahkan kebiasaan baik tetap berjalan."
        ),
        QuizQuestionEntity(
            id = "lp_01_id_q3",
            lessonId = "lp_01",
            languageCode = "id",
            orderIndex = 3,
            questionText = "Tujuan utama memiliki versi minimum 5 menit pada hari sibuk adalah...",
            options = listOf(
                "Menggantikan seluruh sesi belajar selamanya",
                "Menjaga kesinambungan kebiasaan agar tidak berhenti total akibat standar perfeksionis",
                "Menghindari mempelajari topik yang sulit",
                "Membuat jadwal harian terlihat penuh"
            ),
            correctOptionIndex = 1,
            explanationText = "Standar minimum menjaga rantai konsistensi tetap hidup saat energi terbatas."
        ),

        // lp_01 EN
        QuizQuestionEntity(
            id = "lp_01_en_q1",
            lessonId = "lp_01",
            languageCode = "en",
            orderIndex = 1,
            questionText = "What are the three core parts of a habit loop?",
            options = listOf(
                "Cue, Routine, and Reward",
                "Goal, Punishment, and Annual Review",
                "Talent, Willpower, and Luck",
                "Alarm, Checklist, and Penalty"
            ),
            correctOptionIndex = 0,
            explanationText = "Behavioral psychology models habits around a contextual cue triggering a routine reinforced by a reward."
        ),
        QuizQuestionEntity(
            id = "lp_01_en_q2",
            lessonId = "lp_01",
            languageCode = "en",
            orderIndex = 2,
            questionText = "Why does environment design outperform willpower alone over the long run?",
            options = listOf(
                "Willpower fluctuates sharply with fatigue and daily stress",
                "Environment design removes all personal goals",
                "Willpower only works once a month",
                "Environment design only applies to athletes"
            ),
            correctOptionIndex = 0,
            explanationText = "Shaping friction around cues keeps good actions easy even when energy drops."
        ),
        QuizQuestionEntity(
            id = "lp_01_en_q3",
            lessonId = "lp_01",
            languageCode = "en",
            orderIndex = 3,
            questionText = "Why is a 5-minute fallback useful on demanding days?",
            options = listOf(
                "It replaces deep learning permanently",
                "It prevents all-or-nothing perfectionism from breaking continuity",
                "It lets you skip reflection forever",
                "It removes the need for cues"
            ),
            correctOptionIndex = 1,
            explanationText = "A realistic minimum floor keeps the habit unbroken during hectic weeks."
        ),

        // lp_02 ID
        QuizQuestionEntity(
            id = "lp_02_id_q1",
            lessonId = "lp_02",
            languageCode = "id",
            orderIndex = 1,
            questionText = "Mengapa menggulir media sosial saat istirahat kerja sering kurang memulihkan fokus?",
            options = listOf(
                "Karena otak tetap memproses arus informasi dan rangsangan baru secara intensif",
                "Karena ponsel selalu menurunkan kecepatan memori perangkat",
                "Karena istirahat hanya boleh dilakukan sambil tidur siang 2 jam",
                "Karena media sosial tidak memiliki konten edukatif"
            ),
            correctOptionIndex = 0,
            explanationText = "Arus rangsangan cepat membuat sistem perhatian tetap bekerja alih-alih pulih."
        ),
        QuizQuestionEntity(
            id = "lp_02_id_q2",
            lessonId = "lp_02",
            languageCode = "id",
            orderIndex = 2,
            questionText = "Menurut Attention Restoration Theory, aktivitas jeda mana yang paling mendukung pemulihan perhatian?",
            options = listOf(
                "Membuka 10 tab berita sekaligus",
                "Berjalan singkat atau menatap pemandangan alami tanpa notifikasi",
                "Membalas seluruh email mendesak sambil makan siang",
                "Menonton dua rapat rekaman secara bersamaan"
            ),
            correctOptionIndex = 1,
            explanationText = "Jeda bebas layar di lingkungan tenang memberi kesempatan mekanisme perhatian terarah untuk beristirahat."
        ),
        QuizQuestionEntity(
            id = "lp_02_id_q3",
            lessonId = "lp_02",
            languageCode = "id",
            orderIndex = 3,
            questionText = "Salah satu tanda awal burnout yang perlu ditangani sejak dini adalah...",
            options = listOf(
                "Rasa ingin tahu tinggi terhadap topik baru",
                "Kelelahan energi berkepanjangan disertai jarak emosional terhadap pekerjaan",
                "Kebutuhan tidur normal 7–8 jam per malam",
                "Meningkatnya ketelitian dalam mengevaluasi risiko"
            ),
            correctOptionIndex = 1,
            explanationText = "WHO mencatat kelelahan energi dan jarak emosional akibat stres kronis tak terkelola sebagai ciri utama burnout."
        ),

        // lp_02 EN
        QuizQuestionEntity(
            id = "lp_02_en_q1",
            lessonId = "lp_02",
            languageCode = "en",
            orderIndex = 1,
            questionText = "Why does rapid feed-scrolling rarely restore directed attention during a break?",
            options = listOf(
                "Continuous novel stimuli keep attentional circuits engaged rather than resting",
                "Phones disable short-term memory during daylight",
                "Recovery requires two-hour naps after every task",
                "Digital screens cannot display calm colors"
            ),
            correctOptionIndex = 0,
            explanationText = "Fast-switching feeds still demand cognitive processing, preventing attentional reset."
        ),
        QuizQuestionEntity(
            id = "lp_02_en_q2",
            lessonId = "lp_02",
            languageCode = "en",
            orderIndex = 2,
            questionText = "Which break best matches Attention Restoration Theory?",
            options = listOf(
                "Skimming ten news feeds rapidly",
                "A brief screen-free walk or quiet view of natural scenery",
                "Clearing an inbox during lunch",
                "Switching immediately to a harder spreadsheet"
            ),
            correctOptionIndex = 1,
            explanationText = "Unstructured, notification-free pauses let directed-attention systems recover."
        ),
        QuizQuestionEntity(
            id = "lp_02_en_q3",
            lessonId = "lp_02",
            languageCode = "en",
            orderIndex = 3,
            questionText = "Which combination reflects core burnout dimensions noted by the WHO?",
            options = listOf(
                "High curiosity and steady energy",
                "Energy depletion, mental distance, and reduced professional efficacy",
                "Sleeping 7–8 hours nightly",
                "Taking scheduled 5-minute pauses"
            ),
            correctOptionIndex = 1,
            explanationText = "Unmanaged chronic stress manifests as exhaustion, cynicism/distance, and lower efficacy."
        ),

        // me_01 ID
        QuizQuestionEntity(
            id = "me_01_id_q1",
            lessonId = "me_01",
            languageCode = "id",
            orderIndex = 1,
            questionText = "Apa yang dimaksud dengan biaya peluang (opportunity cost) dalam keputusan keuangan?",
            options = listOf(
                "Biaya administrasi bank saat membuka rekening baru",
                "Nilai alternatif terbaik yang harus dilepaskan ketika memilih suatu keputusan",
                "Potongan pajak otomatis dari gaji bulanan",
                "Keuntungan bunga tabungan berjangka"
            ),
            correctOptionIndex = 1,
            explanationText = "Biaya peluang mengukur pengorbanan alternatif terbaik lain akibat komitmen uang atau waktu pada satu pilihan."
        ),
        QuizQuestionEntity(
            id = "me_01_id_q2",
            lessonId = "me_01",
            languageCode = "id",
            orderIndex = 2,
            questionText = "Mengapa kenaikan gaji tidak selalu menghasilkan ketahanan finansial yang lebih baik?",
            options = listOf(
                "Karena inflasi selalu menghapus seluruh gaji dalam seminggu",
                "Karena gaya hidup dan komitmen pengeluaran rutin sering ikut naik seiring pendapatan (lifestyle creep)",
                "Karena tabungan tunai dilarang dimiliki lebih dari satu bulan",
                "Karena pengeluaran kecil tidak memengaruhi arus kas"
            ),
            correctOptionIndex = 1,
            explanationText = "Tanpa menjaga selisih arus kas bersih, kenaikan pendapatan habis terserap oleh pengeluaran tetap baru."
        ),
        QuizQuestionEntity(
            id = "me_01_id_q3",
            lessonId = "me_01",
            languageCode = "id",
            orderIndex = 3,
            questionText = "Apa peran utama dana darurat yang disimpan secara likuid?",
            options = listOf(
                "Mengejar imbal hasil tertinggi jangka pendek",
                "Menjadi penyangga guncangan tak terduga agar tidak terpaksa mengambil utang mahal",
                "Menggantikan anggaran kebutuhan makan harian",
                "Digunakan untuk diskon belanja musiman"
            ),
            correctOptionIndex = 1,
            explanationText = "Dana darurat menjaga fleksibilitas dan mencegah keputusan panik saat keadaan tak terduga terjadi."
        ),

        // me_01 EN
        QuizQuestionEntity(
            id = "me_01_en_q1",
            lessonId = "me_01",
            languageCode = "en",
            orderIndex = 1,
            questionText = "What is opportunity cost in personal finance?",
            options = listOf(
                "Monthly bank maintenance fees",
                "The value of the next-best alternative sacrificed when committing resources to one choice",
                "Mandatory payroll tax deductions",
                "Savings account interest payouts"
            ),
            correctOptionIndex = 1,
            explanationText = "Every fixed commitment trades away other priorities those resources could have funded."
        ),
        QuizQuestionEntity(
            id = "me_01_en_q2",
            lessonId = "me_01",
            languageCode = "en",
            orderIndex = 2,
            questionText = "Why does higher income fail to improve security when lifestyle creep sets in?",
            options = listOf(
                "Recurring expenses expand to absorb the new income, leaving net cash margin flat",
                "Savings accounts refuse deposits above a fixed salary",
                "Small recurring subscriptions never accumulate over a year",
                "Emergency buffers automatically shrink when income rises"
            ),
            correctOptionIndex = 0,
            explanationText = "Resilience comes from the gap between income and outflow, not gross earnings alone."
        ),
        QuizQuestionEntity(
            id = "me_01_en_q3",
            lessonId = "me_01",
            languageCode = "en",
            orderIndex = 3,
            questionText = "What is the primary purpose of a liquid emergency buffer?",
            options = listOf(
                "Maximizing speculative short-term returns",
                "Absorbing sudden shocks without forcing high-interest debt",
                "Funding impulse seasonal upgrades",
                "Replacing normal grocery budgets"
            ),
            correctOptionIndex = 1,
            explanationText = "Liquid reserves buy stability and prevent forced borrowing during disruptions."
        ),

        // me_02 ID
        QuizQuestionEntity(
            id = "me_02_id_q1",
            lessonId = "me_02",
            languageCode = "id",
            orderIndex = 1,
            questionText = "Mengapa pertanyaan 'apakah Anda mau memakai aplikasi ini?' sering menghasilkan data validasi yang bias?",
            options = listOf(
                "Karena responden cenderung menjawab sopan terhadap hal hipotetis tanpa komitmen nyata",
                "Karena calon pengguna tidak boleh mengetahui rencana produk",
                "Karena survei hanya valid jika berjumlah lebih dari 10.000 orang",
                "Karena produk digital tidak membutuhkan wawancara"
            ),
            correctOptionIndex = 0,
            explanationText = "Janji masa depan bersifat bebas biaya; bukti perilaku masa lalu jauh lebih jujur."
        ),
        QuizQuestionEntity(
            id = "me_02_id_q2",
            lessonId = "me_02",
            languageCode = "id",
            orderIndex = 2,
            questionText = "Pertanyaan mana yang paling kuat untuk memvalidasi masalah nyata pengguna?",
            options = listOf(
                "'Apakah Anda suka desain warna biru kami?'",
                "'Kapan terakhir masalah ini terjadi dan cara apa yang sudah Anda coba untuk mengatasinya?'",
                "'Seberapa keren ide fitur otomatis kami menurut Anda?'",
                "'Berapa bintang yang akan Anda beri jika produk ini gratis?'"
            ),
            correctOptionIndex = 1,
            explanationText = "Menggali kejadian nyata dan usaha solusi yang sudah dilakukan membuktikan apakah masalah cukup menyakitkan."
        ),
        QuizQuestionEntity(
            id = "me_02_id_q3",
            lessonId = "me_02",
            languageCode = "id",
            orderIndex = 3,
            questionText = "Apa tujuan sebenarnya dari Minimum Viable Product (MVP)?",
            options = listOf(
                "Merilis produk yang penuh bug agar cepat selesai",
                "Menguji nilai inti solusi dengan eksperimen terkecil dan biaya risiko minimal",
                "Menambahkan fitur sebanyak mungkin pada versi 1.0",
                "Menunda umpan balik pengguna sampai produk sempurna"
            ),
            correctOptionIndex = 1,
            explanationText = "MVP menguji apakah nilai inti benar-benar berguna sebelum investasi waktu dan biaya membesar."
        ),

        // me_02 EN
        QuizQuestionEntity(
            id = "me_02_en_q1",
            lessonId = "me_02",
            languageCode = "en",
            orderIndex = 1,
            questionText = "Why does asking 'would you use this app?' often mislead early builders?",
            options = listOf(
                "People give polite hypothetical yeses that rarely predict actual adoption",
                "Users never understand software descriptions",
                "Interviews are useless below 10,000 responses",
                "Digital products do not require problem validation"
            ),
            correctOptionIndex = 0,
            explanationText = "Hypothetical compliments cost nothing; past behavior reveals real urgency."
        ),
        QuizQuestionEntity(
            id = "me_02_en_q2",
            lessonId = "me_02",
            languageCode = "en",
            orderIndex = 2,
            questionText = "Which discovery question gives the strongest validation signal?",
            options = listOf(
                "'Do you like our brand color palette?'",
                "'When did this problem last happen and what workaround did you try?'",
                "'Wouldn't an AI button here be impressive?'",
                "'Would you rate a free app five stars?'"
            ),
            correctOptionIndex = 1,
            explanationText = "Examining past incidents and active workarounds verifies whether the pain is genuine."
        ),
        QuizQuestionEntity(
            id = "me_02_en_q3",
            lessonId = "me_02",
            languageCode = "en",
            orderIndex = 3,
            questionText = "What is the true goal of a Minimum Viable Product (MVP)?",
            options = listOf(
                "Shipping sloppy code with missing checks",
                "Testing core user value via the smallest practical experiment at minimal risk",
                "Packing every possible feature into version 1.0",
                "Avoiding user feedback until next year"
            ),
            correctOptionIndex = 1,
            explanationText = "An MVP validates value with minimal wasted engineering or capital."
        )
    )

    private val decisionScenarios = listOf(
        // lp_01 ID & EN
        DecisionScenarioEntity(
            id = "lp_01_id_dec",
            lessonId = "lp_01",
            languageCode = "id",
            title = "Memulai Rutinitas Membaca Setelah Jam Kerja",
            contextPrompt = "Anda ingin membangun kebiasaan belajar 30 menit setiap malam, tetapi selama dua minggu terakhir selalu berakhir lelah dan membuka video singkat selama sejam di sofa.",
            reflectionQuestion = "Pendekatan mana yang paling realistis untuk mengubah pola minggu depan?",
            options = listOf(
                DecisionOption(
                    id = "lp_01_opt_env_5min",
                    label = "Turunkan target awal ke 5 menit + taruh bahan bacaan di meja sebelum ponsel diisi daya di kamar lain",
                    rationaleAnalysis = "Anda menggabungkan pengurangan gesekan belajar dengan penambahan gesekan pada gangguan, serta target minimum yang aman saat lelah.",
                    likelyConsequences = "Tingkat keberhasilan harian naik tajam; setelah mulai 5 menit, sesi sering berlanjut alami menjadi 15–20 menit.",
                    alternativePerspective = "Jika waktu benar-benar padat, sesi pagi 10 menit sebelum lelah menumpuk kadang jauh lebih mudah dipertahankan daripada sesi malam.",
                    cognitiveBiases = listOf("All-or-Nothing Thinking", "Restraint Bias")
                ),
                DecisionOption(
                    id = "lp_01_opt_strict_60min",
                    label = "Tetapkan target disiplin 60 menit penuh dan larang diri menyentuh ponsel sama sekali",
                    rationaleAnalysis = "Anda mengandalkan komitmen keras untuk mengejar ketertinggalan dua minggu terakhir.",
                    likelyConsequences = "Berhasil 1–2 hari saat semangat tinggi, tetapi rentan runtuh begitu menghadapi hari kerja berat.",
                    alternativePerspective = "Komitmen ambisius bisa terasa memotivasi sesaat, namun tanpa penyesuaian beban energi sering memicu rasa bersalah saat gagal.",
                    cognitiveBiases = listOf("Overconfidence Bias", "Planning Fallacy")
                ),
                DecisionOption(
                    id = "lp_01_opt_wait_monday",
                    label = "Tunggu bulan depan ketika jadwal kerja diprediksi lebih longgar",
                    rationaleAnalysis = "Anda menunda hingga kondisi dirasa ideal agar tidak gagal lagi.",
                    likelyConsequences = "Menunda pembentukan pemicu kebiasaan; jadwal kerja jarang benar-benar kosong secara tiba-tiba.",
                    alternativePerspective = "Memulai dengan versi super ringan justru paling berharga saat jadwal padat karena melatih ketahanan sistem.",
                    cognitiveBiases = listOf("Fresh Start Fallacy", "Present Bias")
                )
            )
        ),
        DecisionScenarioEntity(
            id = "lp_01_en_dec",
            lessonId = "lp_01",
            languageCode = "en",
            title = "Building an Evening Learning Routine",
            contextPrompt = "You want to study 30 minutes each evening, but for two weeks fatigue has pushed you onto the couch scrolling short videos for an hour instead.",
            reflectionQuestion = "Which adjustment gives the strongest shot at real consistency next week?",
            options = listOf(
                DecisionOption(
                    id = "lp_01_opt_env_5min",
                    label = "Shrink the floor to 5 minutes, prep materials at the desk, and charge your phone across the room",
                    rationaleAnalysis = "You pair lower learning friction with higher distraction friction and an achievable fatigue-proof minimum.",
                    likelyConsequences = "Daily completion rises dramatically; starting 5 minutes often leads naturally into 15–20 minutes.",
                    alternativePerspective = "If evenings remain exhausted, shifting the 10-minute cue to the morning before decision fatigue peaks can work even better.",
                    cognitiveBiases = listOf("All-or-Nothing Thinking", "Restraint Bias")
                ),
                DecisionOption(
                    id = "lp_01_opt_strict_60min",
                    label = "Commit to a strict 60-minute marathon daily to catch up fast",
                    rationaleAnalysis = "You try to counter two missed weeks with a bold willpower pledge.",
                    likelyConsequences = "May hold for one or two motivated evenings before collapsing on the next stressful workday.",
                    alternativePerspective = "Ambitious goals feel energizing initially, yet mismatched energy budgets turn small slips into quitting.",
                    cognitiveBiases = listOf("Overconfidence Bias", "Planning Fallacy")
                ),
                DecisionOption(
                    id = "lp_01_opt_wait_monday",
                    label = "Pause until next month when your schedule looks calmer",
                    rationaleAnalysis = "You wait for ideal circumstances to avoid another disappointing week.",
                    likelyConsequences = "Delays cue formation indefinitely because workloads rarely clear up cleanly on cue.",
                    alternativePerspective = "Practicing a 5-minute routine during busy weeks builds far more durable resilience than waiting for calm ones.",
                    cognitiveBiases = listOf("Fresh Start Fallacy", "Present Bias")
                )
            )
        ),

        // lp_02 ID & EN
        DecisionScenarioEntity(
            id = "lp_02_id_dec",
            lessonId = "lp_02",
            languageCode = "id",
            title = "Tenggat Proyek Padat di Tengah Kelelahan Sore",
            contextPrompt = "Pukul 16.00 Anda masih memiliki satu laporan analitis penting untuk esok pagi. Kepala mulai terasa berat dan Anda sudah membaca paragraf yang sama tiga kali tanpa menyerap isinya.",
            reflectionQuestion = "Pilihan mana yang paling menjaga ketepatan hasil kerja sekaligus energi Anda?",
            options = listOf(
                DecisionOption(
                    id = "lp_02_opt_restore_10m",
                    label = "Berhenti 10 menit keluar ruangan tanpa layar, minum air, lalu selesaikan kerangka utama dulu",
                    rationaleAnalysis = "Anda mengakui batas perhatian terarah dan memulihkannya sebentar agar 45 menit berikutnya efektif.",
                    likelyConsequences = "Mengorbankan 10 menit jam kerja, tetapi mengurangi risiko kesalahan analitis dan mempercepat penyelesaian setelah kembali.",
                    alternativePerspective = "Jika rapat tinjauan dimulai dalam 15 menit, tentu jeda harus diperpendek menjadi 2 menit bernapas dan fokus pada 3 poin inti saja.",
                    cognitiveBiases = listOf("Sunk Cost Fallacy", "Busyness Bias")
                ),
                DecisionOption(
                    id = "lp_02_opt_push_caffeine",
                    label = "Paksa terus tanpa jeda sambil minum kopi kedua agar cepat tuntas",
                    rationaleAnalysis = "Anda merasa berhenti 10 menit akan membuang waktu berharga menjelang tenggat.",
                    likelyConsequences = "Jam duduk bertambah, namun laju salah ketik dan kesimpulan kabur meningkat serta berisiko mengganggu tidur malam.",
                    alternativePerspective = "Kafein menyamarkan rasa kantuk sementara, tetapi tidak menggantikan pemulihan fokus analitis mendalam.",
                    cognitiveBiases = listOf("Present Bias", "Illusion of Productivity")
                ),
                DecisionOption(
                    id = "lp_02_opt_switch_inbox",
                    label = "Beralih membalas pesan chat ringan dan berita sambil membiarkan laporan terbuka",
                    rationaleAnalysis = "Anda merasa tetap produktif dengan membereskan hal kecil sambil 'beristirahat'.",
                    likelyConsequences = "Perhatian makin terpecah (attention residue) dan laporan tetap belum bergerak mendekati selesai.",
                    alternativePerspective = "Membereskan tugas administratif ringan memang berguna—tetapi sebaiknya setelah atau terpisah jelas dari blok pemulihan 10 menit.",
                    cognitiveBiases = listOf("Multitasking Illusion", "Procrastination Rationalization")
                )
            )
        ),
        DecisionScenarioEntity(
            id = "lp_02_en_dec",
            lessonId = "lp_02",
            languageCode = "en",
            title = "Late-Afternoon Fatigue Before a Morning Deadline",
            contextPrompt = "At 4:00 PM you still have an analytical report due tomorrow morning. Your head feels foggy and you have re-read the same paragraph three times without absorbing it.",
            reflectionQuestion = "Which response protects both accuracy and sustainable stamina?",
            options = listOf(
                DecisionOption(
                    id = "lp_02_opt_restore_10m",
                    label = "Step away screen-free for 10 minutes, hydrate, then draft the core outline first",
                    rationaleAnalysis = "You respect depleted directed attention and invest 10 minutes to restore clarity for the next focused sprint.",
                    likelyConsequences = "Costs 10 clock minutes while cutting rework errors and speeding up drafting once back.",
                    alternativePerspective = "If a live review starts in 15 minutes, compress the reset to 2 minutes and lock down the top three takeaways first.",
                    cognitiveBiases = listOf("Sunk Cost Fallacy", "Busyness Bias")
                ),
                DecisionOption(
                    id = "lp_02_opt_push_caffeine",
                    label = "Force through non-stop with extra caffeine to finish faster",
                    rationaleAnalysis = "Pausing feels wasteful when a deadline looms.",
                    likelyConsequences = "More desk time with slower comprehension, higher error rates, and poorer sleep recovery tonight.",
                    alternativePerspective = "Stimulants mask drowsiness briefly without restoring deep analytical synthesis.",
                    cognitiveBiases = listOf("Present Bias", "Illusion of Productivity")
                ),
                DecisionOption(
                    id = "lp_02_opt_switch_inbox",
                    label = "Keep the report open while clearing casual chats and news feeds",
                    rationaleAnalysis = "Checking off quick replies feels productive while giving the report a pause.",
                    likelyConsequences = "Builds heavy attention residue without resting cognitive circuits or advancing the report.",
                    alternativePerspective = "Batching quick messages works best as its own dedicated block after a true screen-free reset.",
                    cognitiveBiases = listOf("Multitasking Illusion", "Procrastination Rationalization")
                )
            )
        ),

        // me_01 ID & EN
        DecisionScenarioEntity(
            id = "me_01_id_dec",
            lessonId = "me_01",
            languageCode = "id",
            title = "Bonus Akhir Tahun vs Cicilan Gadget Baru",
            contextPrompt = "Anda menerima bonus setara 1 bulan gaji. Ponsel Anda saat ini masih berfungsi baik untuk kerja, namun ada promo cicilan 0% selama 12 bulan untuk model terbaru yang menghabiskan seluruh bonus plus cicilan bulanan baru.",
            reflectionQuestion = "Bagaimana Anda menimbang kenyamanan jangka pendek terhadap biaya peluang dan dana darurat?",
            options = listOf(
                DecisionOption(
                    id = "me_01_opt_buffer_first",
                    label = "Alokasikan 70% ke dana darurat/tujuan inti dan 30% untuk apresiasi diri tunai tanpa cicilan baru",
                    rationaleAnalysis = "Anda memperkuat penyangga darurat, menghindari komitmen arus kas 12 bulan, dan tetap memberi ruang penghargaan diri yang sehat.",
                    likelyConsequences = "Fleksibilitas anggaran tahun depan tetap longgar; keinginan ganti ponsel bisa ditunda sampai perangkat lama benar-benar menghambat kerja.",
                    alternativePerspective = "Jika perangkat lama sering macet dan langsung menurunkan produktivitas kerja harian, memperbarui alat kerja dengan batas anggaran tunai tetap masuk akal.",
                    cognitiveBiases = listOf("Mental Accounting", "Present Bias")
                ),
                DecisionOption(
                    id = "me_01_opt_zero_installment",
                    label = "Ambil promo cicilan 0% karena tidak ada bunga yang dibayarkan",
                    rationaleAnalysis = "Anda berfokus pada label '0% bunga' yang tampak tidak merugikan secara biaya pinjaman.",
                    likelyConsequences = "Meski bunganya 0%, arus kas bulanan terkunci selama 12 bulan sehingga mengurangi ruang napas jika ada kebutuhan darurat.",
                    alternativePerspective = "Cicilan 0% hanya aman jika barang benar-benar esensial dan dana tunainya sebenarnya sudah tersedia tanpa mengganggu cadangan.",
                    cognitiveBiases = listOf("Zero-Interest Illusion", "Anchoring Effect")
                ),
                DecisionOption(
                    id = "me_01_opt_save_100_austere",
                    label = "Simpan 100% tanpa sisakan sepeser pun untuk kesenangan pribadi",
                    rationaleAnalysis = "Anda mengejar keamanan maksimal dengan menahan seluruh dorongan belanja.",
                    likelyConsequences = "Tabungan bertambah cepat, namun disiplin terlalu ketat kadang memicu belanja impulsif balasan beberapa bulan kemudian.",
                    alternativePerspective = "Menyisihkan porsi kecil terencana untuk apresiasi diri membuat anggaran lebih realistis dijalankan jangka panjang.",
                    cognitiveBiases = listOf("Hyperbolic Tightness", "Loss Aversion")
                )
            )
        ),
        DecisionScenarioEntity(
            id = "me_01_en_dec",
            lessonId = "me_01",
            languageCode = "en",
            title = "Year-End Bonus vs. A 0% Installment Upgrade",
            contextPrompt = "You receive a bonus equal to one month's pay. Your current phone works reliably for daily tasks, yet a 12-month '0% interest' promotion tempts you to upgrade, locking in new monthly payments.",
            reflectionQuestion = "How do you weigh upgrade enjoyment against emergency resilience and opportunity cost?",
            options = listOf(
                DecisionOption(
                    id = "me_01_opt_buffer_first",
                    label = "Direct 70% to emergency/core goals and keep 30% as debt-free personal enjoyment",
                    rationaleAnalysis = "You expand cash resilience, avoid a 12-month fixed obligation, and still reward your effort sustainably.",
                    likelyConsequences = "Preserves monthly flexibility across the year while keeping upgrades tied to genuine tool need.",
                    alternativePerspective = "If an aging phone genuinely crashes during income-generating work, budgeting a cash upgrade can be a practical productivity investment.",
                    cognitiveBiases = listOf("Mental Accounting", "Present Bias")
                ),
                DecisionOption(
                    id = "me_01_opt_zero_installment",
                    label = "Take the 0% installment plan because there is no interest cost",
                    rationaleAnalysis = "You focus on the zero financing fee while overlooking cash-flow lock-in.",
                    likelyConsequences = "Even at 0% APR, fixed monthly commitments shrink safety margins and carry opportunity cost across all 12 months.",
                    alternativePerspective = "Zero-interest financing is least risky only for essential tools when cash reserves already cover the full amount.",
                    cognitiveBiases = listOf("Zero-Interest Illusion", "Anchoring Effect")
                ),
                DecisionOption(
                    id = "me_01_opt_save_100_austere",
                    label = "Lock away 100% with zero allowance for personal enjoyment",
                    rationaleAnalysis = "You maximize savings velocity by eliminating all discretionary spending.",
                    likelyConsequences = "Fastest reserve growth now, though overly rigid budgets can trigger rebound impulse spending later.",
                    alternativePerspective = "Planned modest rewards help keep long-term budgeting sustainable.",
                    cognitiveBiases = listOf("Hyperbolic Tightness", "Loss Aversion")
                )
            )
        ),

        // me_02 ID & EN
        DecisionScenarioEntity(
            id = "me_02_id_dec",
            lessonId = "me_02",
            languageCode = "id",
            title = "Ide Usaha Katering Bekal Kantor",
            contextPrompt = "Anda yakin pekerja kantoran di sekitar Anda butuh katering makan siang sehat. Sebelum menyewa dapur dan mencetak kemasan, dua teman menyarankan Anda memasak dulu 10 porsi uji coba, namun Anda merasa malu jika tampilannya belum seperti merek profesional.",
            reflectionQuestion = "Langkah mana yang paling cerdas untuk menguji permintaan nyata dengan risiko modal Rp0/minimal?",
            options = listOf(
                DecisionOption(
                    id = "me_02_opt_micro_test",
                    label = "Uji 10–15 porsi nyata dari dapur rumah ke pembeli nyata yang membayar penuh untuk melihat repeat order",
                    rationaleAnalysis = "Anda mengutamakan bukti kesediaan membayar dan kepuasan rasa nyata sebelum mengikat modal tetap.",
                    likelyConsequences = "Cepat mengungkap menu favorit, biaya bahan riil, dan kendala pengiriman tanpa risiko utang sewa tempat.",
                    alternativePerspective = "Kemasan bersih dan aman tetap penting sejak uji coba pertama, tetapi tidak perlu pencetakan massal ribuan kotak lebih dulu.",
                    cognitiveBiases = listOf("Perfectionism Bias", "Premature Scaling")
                ),
                DecisionOption(
                    id = "me_02_opt_survey_only",
                    label = "Sebar kuesioner Google Form ke 100 orang dulu untuk menanyakan apakah mereka berminat",
                    rationaleAnalysis = "Anda ingin data angka besar tanpa perlu repot memasak atau menjual langsung.",
                    likelyConsequences = "Risiko nol di awal, tetapi jawaban 'berminat' di formulir sering tidak berubah menjadi pembelian nyata.",
                    alternativePerspective = "Survei bisa membantu memetakan alergi atau rentang harga kasar, selama diikuti uji transaksi kecil.",
                    cognitiveBiases = listOf("Hypothetical Bias", "Action Avoidance")
                ),
                DecisionOption(
                    id = "me_02_opt_rent_full",
                    label = "Langsung sewa dapur dan desain merek lengkap agar tampil meyakinkan sejak hari pertama",
                    rationaleAnalysis = "Anda percaya kesan profesional di awal otomatis mendatangkan pelanggan setia.",
                    likelyConsequences = "Beban biaya tetap langsung berjalan setiap bulan sebelum permintaan berulang terbukti.",
                    alternativePerspective = "Tampilan merek memang mendukung kepercayaan, namun lebih sehat dibangun setelah unit ekonomi kecil terbukti.",
                    cognitiveBiases = listOf("Halo Effect", "Optimism Bias")
                )
            )
        ),
        DecisionScenarioEntity(
            id = "me_02_en_dec",
            lessonId = "me_02",
            languageCode = "en",
            title = "Testing a Healthy Office Lunch Idea",
            contextPrompt = "You believe nearby office workers want healthy homemade lunches. Peers suggest testing 10 paid portions from your own kitchen first, yet you feel hesitant without professional kitchen branding.",
            reflectionQuestion = "Which step validates real demand while protecting your capital?",
            options = listOf(
                DecisionOption(
                    id = "me_02_opt_micro_test",
                    label = "Run a small 10–15 paid-portion pilot to test genuine taste, unit cost, and repeat orders",
                    rationaleAnalysis = "You prioritize paid behavioral proof and real operational learning before locking into fixed rent.",
                    likelyConsequences = "Reveals true ingredient margins, delivery bottlenecks, and repeat demand with near-zero capital risk.",
                    alternativePerspective = "Clean food-safe packaging still matters from day one, without needing custom bulk print runs first.",
                    cognitiveBiases = listOf("Perfectionism Bias", "Premature Scaling")
                ),
                DecisionOption(
                    id = "me_02_opt_survey_only",
                    label = "Send a 100-person online poll asking if they would buy healthy lunches",
                    rationaleAnalysis = "Polls feel organized and avoid the vulnerability of early real sales.",
                    likelyConsequences = "Fast numbers, yet hypothetical survey interest often overstates real repeat buying.",
                    alternativePerspective = "Short polls can check dietary constraints if followed quickly by a small paid pilot.",
                    cognitiveBiases = listOf("Hypothetical Bias", "Action Avoidance")
                ),
                DecisionOption(
                    id = "me_02_opt_rent_full",
                    label = "Sign a kitchen lease and print full branding upfront to look established on day one",
                    rationaleAnalysis = "You assume polished presentation guarantees customer retention.",
                    likelyConsequences = "High fixed overhead burns cash every week before repeat demand is verified.",
                    alternativePerspective = "Brand polish helps retention later, once core food-market fit is proven small-scale.",
                    cognitiveBiases = listOf("Halo Effect", "Optimism Bias")
                )
            )
        )
    )
}
