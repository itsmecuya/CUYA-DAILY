package com.cuya.daily.core.domain

import com.cuya.daily.core.model.AppLanguage
import com.cuya.daily.core.model.DailyGrowthMission
import com.cuya.daily.core.model.GrowthPillar
import com.cuya.daily.core.model.LearningCategoryId
import com.cuya.daily.core.model.LessonSummary
import com.cuya.daily.core.model.MicroExperimentSpec
import com.cuya.daily.core.model.MissionTargetAction
import com.cuya.daily.core.model.ThinkExerciseKind
import com.cuya.daily.core.model.ThinkExerciseSpec
import com.cuya.daily.core.model.TopicComparisonSpec
import com.cuya.daily.core.model.VisualDiscoveryHighlight

/**
 * Rich, 100% offline bilingual catalog transforming CUYA DAILY from passive reading
 * into an interactive Everyday Growth Platform across Discover, Think, Decide, Do, and Grow.
 */
object GrowthExperienceCatalog {

    private val di = LearningCategoryId.DIGITAL_INTELLIGENCE.slug
    private val td = LearningCategoryId.THINKING_DECISION_MAKING.slug
    private val lp = LearningCategoryId.LIFE_PERSONAL_DEVELOPMENT.slug
    private val me = LearningCategoryId.MONEY_ENTREPRENEURSHIP.slug
    private val st = LearningCategoryId.SCIENCE_TECHNOLOGY.slug
    private val wc = LearningCategoryId.WORLD_CIVICS_ENVIRONMENT.slug

    fun comparisonForLesson(lessonId: String, language: AppLanguage): TopicComparisonSpec? {
        val id = language == AppLanguage.INDONESIAN
        return when (lessonId) {
            "di_01" -> TopicComparisonSpec(
                title = if (id) "Pola Reaktif vs. Metode SIFT" else "Reactive Habit vs. SIFT Check",
                instinctTitle = if (id) "Reaksi Impulsif" else "Impulse Reaction",
                instinctPoint = if (id) "Membaca di satu halaman saja, terpancing judul emosional, lalu langsung meneruskan." else "Reading only one page, reacting to emotional framing, and forwarding fast.",
                intentionalTitle = if (id) "Pembacaan Lateral" else "Lateral Verification",
                intentionalPoint = if (id) "Berhenti 30 detik, buka tab baru untuk cek reputasi sumber dan tanggal asli." else "Pause 30 seconds, open a new tab to verify source track record and original date."
            )
            "di_02" -> TopicComparisonSpec(
                title = if (id) "Jejak Pasif vs. Kebersihan Digital" else "Passive Footprint vs. Digital Hygiene",
                instinctTitle = if (id) "Asal Klik Setuju" else "Blind Consent",
                instinctPoint = if (id) "Pakai sandi yang sama di mana-mana dan izinkan semua pelacak tanpa sadar." else "Reusing one password everywhere and granting every permission automatically.",
                intentionalTitle = if (id) "Kontrol Sadar" else "Deliberate Control",
                intentionalPoint = if (id) "Gunakan sandi unik + 2FA, audit izin aplikasi, dan batasi data yang tidak perlu." else "Unique passphrases + 2FA, regular permission audits, and minimal data sharing."
            )
            "td_01" -> TopicComparisonSpec(
                title = if (id) "Tebakan Kabur vs. Pohon Keputusan" else "Fuzzy Guessing vs. Decision Tree",
                instinctTitle = if (id) "Terjebak Hasil Tunggal" else "Single-Outcome Trap",
                instinctPoint = if (id) "Hanya membayangkan skenario terbaik atau paling menakutkan tanpa struktur." else "Fixating only on the best-case or worst-case scenario without mapping options.",
                intentionalTitle = if (id) "Pemetaan Cabang & Mitigasi" else "Branching & Mitigation",
                intentionalPoint = if (id) "Petakan opsi, peluang, dampak terburuk yang bisa ditanggung, dan rencana cadangan." else "Map alternatives, realistic odds, survivable downside, and a clear fallback step."
            )
            "td_02" -> TopicComparisonSpec(
                title = if (id) "Bias Konfirmasi vs. Steelmanning" else "Confirmation Bias vs. Steelmanning",
                instinctTitle = if (id) "Mencari Pembenaran" else "Seeking Validation",
                instinctPoint = if (id) "Hanya membaca argumen yang menguatkan pendapat awal dan meremehkan kritik." else "Reading only what confirms your first hunch and dismissing weak counterarguments.",
                intentionalTitle = if (id) "Uji Versi Terkuat Lawan" else "Steelman Counter-Check",
                intentionalPoint = if (id) "Rumuskan argumen lawan dalam versi paling masuk akal sebelum memutuskan." else "Articulate the strongest version of the opposing view before committing."
            )
            "lp_01" -> TopicComparisonSpec(
                title = if (id) "Mengandalkan Niat vs. Desain Kebiasaan" else "Willpower Only vs. Habit Design",
                instinctTitle = if (id) "Menunggu Mood Sempurna" else "Waiting for Motivation",
                instinctPoint = if (id) "Membuat target besar sekaligus lalu berhenti total saat satu hari terlewat." else "Setting oversized goals and quitting completely after missing a single day.",
                intentionalTitle = if (id) "Isyarat Kecil & Lingkungan" else "Tiny Cues & Friction Design",
                intentionalPoint = if (id) "Mulai dengan versi 2 menit, kaitkan ke rutinitas yang ada, dan permudah langkah pertama." else "Shrink the start to 2 minutes, stack on an existing cue, and reduce friction."
            )
            "lp_02" -> TopicComparisonSpec(
                title = if (id) "Sibuk Terus vs. Manajemen Energi" else "Always Busy vs. Energy Stewardship",
                instinctTitle = if (id) "Multitasking Tanpa Jeda" else "Non-Stop Multitasking",
                instinctPoint = if (id) "Membalas pesan sambil bekerja berat sehingga fokus terpecah sepanjang hari." else "Context-switching constantly across notifications while trying to do deep work.",
                intentionalTitle = if (id) "Blok Fokus & Pemulihan" else "Focus Blocks & Recovery",
                intentionalPoint = if (id) "Lindungi 1 blok fokus tanpa gangguan dan jadwalkan jeda pemulihan sadar." else "Protect one distraction-free block daily and schedule deliberate recovery breaks."
            )
            "me_01" -> TopicComparisonSpec(
                title = if (id) "Uang Mengalir Tak Terasa vs. Arus Kas Sadar" else "Leaky Spending vs. Cashflow Clarity",
                instinctTitle = if (id) "Lupa Biaya Peluang" else "Invisible Trade-offs",
                instinctPoint = if (id) "Menganggap pengeluaran kecil berulang tidak berpengaruh pada ruang napas finansial." else "Treating small recurring leaks as harmless without comparing opportunity cost.",
                intentionalTitle = if (id) "Prioritas & Dana Penyangga" else "Priorities & Safety Buffer",
                intentionalPoint = if (id) "Pisahkan kebutuhan, cadangan darurat, dan pilihan gaya hidup dengan sadar." else "Separate essentials, emergency buffer, and intentional lifestyle choices."
            )
            "me_02" -> TopicComparisonSpec(
                title = if (id) "Jatuh Cinta pada Ide vs. Validasi Masalah" else "Solution-First vs. Problem Validation",
                instinctTitle = if (id) "Bangun Produk Dulu" else "Build First, Ask Later",
                instinctPoint = if (id) "Menghabiskan waktu dan biaya membuat fitur sebelum menguji apakah masalahnya nyata." else "Spending months building features before testing if real people feel the pain.",
                intentionalTitle = if (id) "Uji Hipotesis Terkecil" else "Smallest Real-World Test",
                intentionalPoint = if (id) "Wawancarai calon pengguna dan uji minat nyata lewat eksperimen berbiaya nol." else "Talk to real users and test genuine willingness to act with a zero-cost experiment."
            )
            "st_01" -> TopicComparisonSpec(
                title = if (id) "Angka Mentah vs. Membaca Konteks Data" else "Headline Numbers vs. Data Literacy",
                instinctTitle = if (id) "Korelasi = Sebab Akibat" else "Correlation = Causation",
                instinctPoint = if (id) "Langsung menyimpulkan satu hal menyebabkan hal lain hanya karena grafiknya sejajar." else "Assuming A caused B simply because two lines moved together on a chart.",
                intentionalTitle = if (id) "Cek Pembanding & Perancu" else "Check Baseline & Confounders",
                intentionalPoint = if (id) "Tanyakan ukuran sampel, faktor ketiga, dan apakah persentase menipu tanpa angka dasar." else "Inspect sample size, hidden third variables, and base rates before concluding."
            )
            "st_02" -> TopicComparisonSpec(
                title = if (id) "Percaya Buta pada AI vs. Verifikasi Manusia" else "Blind AI Trust vs. Human-in-the-Loop",
                instinctTitle = if (id) "Terima Jawaban Sekali Jadi" else "Copy-Paste First Output",
                instinctPoint = if (id) "Menganggap kalimat yang terdengar percaya diri pasti akurat secara faktual." else "Assuming fluent, confident wording guarantees factual accuracy.",
                intentionalTitle = if (id) "Alat Bantu + Cek Primer" else "Co-Pilot + Primary Verification",
                intentionalPoint = if (id) "Gunakan AI untuk draf atau ide awal, lalu verifikasi fakta dan angka ke sumber asli." else "Use AI for brainstorming or structure, then verify facts and numbers directly."
            )
            "wc_01" -> TopicComparisonSpec(
                title = if (id) "Ego Jangka Pendek vs. Merawat Ruang Bersama" else "Short-Term Extraction vs. Commons Care",
                instinctTitle = if (id) "Biar Orang Lain yang Jaga" else "Someone Else's Problem",
                instinctPoint = if (id) "Menganggap tindakan individu kecil tidak berdampak pada fasilitas dan komunitas." else "Assuming individual habits don't affect shared spaces and trust.",
                intentionalTitle = if (id) "Norma & Kepemilikan Bersama" else "Shared Stewardship Norms",
                intentionalPoint = if (id) "Bangun kesepakatan transparan, contoh nyata, dan rasa memiliki bersama." else "Build transparent norms, visible examples, and shared community accountability."
            )
            "wc_02" -> TopicComparisonSpec(
                title = if (id) "Slogan Hijau vs. Dampak Siklus Hidup" else "Green Slogans vs. Lifecycle Impact",
                instinctTitle = if (id) "Simbolisme Permukaan" else "Surface Symbolism",
                instinctPoint = if (id) "Memilih opsi bermerek ramah lingkungan tanpa melihat penggunaan ulang dan limbahnya." else "Choosing eco-labeled single-use items without checking durability or reuse.",
                intentionalTitle = if (id) "Kurangi & Pakai Ulang Nyata" else "Reduce & Reuse Impact",
                intentionalPoint = if (id) "Utamakan mengurangi konsumsi berlebih dan memakai barang yang ada lebih lama." else "Prioritize reducing excess consumption and extending the life of what you already own."
            )
            else -> null
        }
    }

    fun microExperiments(language: AppLanguage): List<MicroExperimentSpec> {
        val id = language == AppLanguage.INDONESIAN
        return listOf(
            MicroExperimentSpec(
                id = "exp_di_01",
                lessonId = "di_01",
                categoryId = di,
                title = if (id) "Jeda 30 Detik Sebelum Meneruskan" else "The 30-Second Verification Pause",
                context = if (id) "Latihan literasi informasi di kehidupan nyata hari ini." else "Practice calm media literacy in real conversations today.",
                actionSteps = if (id) listOf(
                    "Pilih satu kabar viral, kutipan, atau grafik yang muncul di linimasa Anda hari ini.",
                    "Buka tab baru dan cari siapa sumber atau lembaga pertamanya.",
                    "Catat satu fakta pembanding sebelum membagikan atau mengomentarinya."
                ) else listOf(
                    "Pick one surprising headline, quote, or chart from your feed today.",
                    "Open a fresh search and identify the original institution or primary source.",
                    "Note one verifying detail before sharing or commenting."
                ),
                estimatedMinutes = 3,
                reflectionPrompt = if (id) "Apa yang berubah saat Anda mengecek sumber aslinya?" else "What changed when you traced the original source?"
            ),
            MicroExperimentSpec(
                id = "exp_di_02",
                lessonId = "di_02",
                categoryId = di,
                title = if (id) "Audit 3 Izin Aplikasi di Ponsel" else "3-Minute App Permission Audit",
                context = if (id) "Kurangi kebocoran data yang tidak perlu dalam hitungan menit." else "Trim unnecessary background data exposure in three minutes.",
                actionSteps = if (id) listOf(
                    "Buka Pengaturan Aplikasi pada 3 aplikasi yang jarang Anda gunakan.",
                    "Cabut izin lokasi, mikrofon, atau kontak yang tidak relevan dengan fungsinya.",
                    "Pastikan akun utama Anda sudah memakai kata sandi unik atau 2FA."
                ) else listOf(
                    "Inspect permissions on 3 apps you rarely open.",
                    "Revoke location, mic, or contact access that the app does not genuinely need.",
                    "Confirm your main email uses a unique passphrase or 2FA."
                ),
                estimatedMinutes = 3,
                reflectionPrompt = if (id) "Izin apa yang paling mengejutkan saat Anda audit?" else "Which permission surprised you most?"
            ),
            MicroExperimentSpec(
                id = "exp_td_01",
                lessonId = "td_01",
                categoryId = td,
                title = if (id) "Gambar Pohon Keputusan 2 Cabang" else "Sketch a 2-Branch Decision Tree",
                context = if (id) "Ubah kebimbangan hari ini menjadi pilihan yang jernih." else "Turn one lingering hesitation today into clear trade-offs.",
                actionSteps = if (id) listOf(
                    "Ambil 1 keputusan tertunda minggu ini (pekerjaan, waktu, atau komitmen).",
                    "Tuliskan Opsi A dan Opsi B beserta risiko terburuk jika salah.",
                    "Tentukan 1 langkah mitigasi jika skenario kurang ideal terjadi."
                ) else listOf(
                    "Pick one pending decision this week (work, time, or personal commitment).",
                    "Write Option A and Option B along with their realistic downside.",
                    "Define one mitigation step if the downside occurs."
                ),
                estimatedMinutes = 4,
                reflectionPrompt = if (id) "Cabang mana yang paling jelas setelah dituliskan?" else "Which path became clearer once mapped?"
            ),
            MicroExperimentSpec(
                id = "exp_td_02",
                lessonId = "td_02",
                categoryId = td,
                title = if (id) "Latihan Steelman Sudut Pandang Lain" else "Steelman an Opposing Viewpoint",
                context = if (id) "Melatih kelenturan berpikir di tengah perbedaan pendapat." else "Sharpen intellectual honesty in a real disagreement.",
                actionSteps = if (id) listOf(
                    "Ingat satu topik atau keputusan kerja di mana orang lain tidak sepakat dengan Anda.",
                    "Tuliskan 2 alasan terkuat mengapa sudut pandang mereka masuk akal dari posisi mereka.",
                    "Temukan 1 titik temu atau informasi baru yang sebelumnya terlewat."
                ) else listOf(
                    "Recall one topic or decision where someone disagrees with you.",
                    "Write 2 strongest reasons their stance makes sense from their constraints.",
                    "Identify one blind spot or shared goal you had overlooked."
                ),
                estimatedMinutes = 4,
                reflectionPrompt = if (id) "Asumsi pribadi apa yang teruji dari latihan ini?" else "Which assumption of yours got tested?"
            ),
            MicroExperimentSpec(
                id = "exp_lp_01",
                lessonId = "lp_01",
                categoryId = lp,
                title = if (id) "Eksperimen Kebiasaan 2 Menit" else "The 2-Minute Friction Reset",
                context = if (id) "Bawa niat baik menjadi aksi kecil yang benar-benar terjadi hari ini." else "Turn an intention into an immediate 2-minute physical action.",
                actionSteps = if (id) listOf(
                    "Pilih 1 kebiasaan baik yang sering tertunda (membaca, peregangan, mencatat).",
                    "Perkecil targetnya menjadi versi 2 menit tepat setelah rutinitas harian (mis. setelah minum air).",
                    "Lakukan versi 2 menitnya hari ini juga dan siapkan lingkungan untuk besok."
                ) else listOf(
                    "Choose one good habit you keep postponing (reading, stretching, journaling).",
                    "Shrink it to a 2-minute version anchored to an existing cue (e.g. after coffee/water).",
                    "Complete those 2 minutes today and stage tomorrow's cue."
                ),
                estimatedMinutes = 2,
                reflectionPrompt = if (id) "Seberapa mudah memulai saat batasnya hanya 2 menit?" else "How easy was starting when capped at 2 minutes?"
            ),
            MicroExperimentSpec(
                id = "exp_lp_02",
                lessonId = "lp_02",
                categoryId = lp,
                title = if (id) "Satu Blok Fokus 15 Menit Tanpa Notifikasi" else "15-Minute Single-Task Focus Block",
                context = if (id) "Rasakan bedanya bekerja tanpa berpindah tab terus-menerus." else "Experience unbroken attention without context-switching.",
                actionSteps = if (id) listOf(
                    "Pilih 1 tugas bermakna yang sering tertunda.",
                    "Aktifkan mode senyap atau jauhkan notifikasi selama 15 menit.",
                    "Akhiri dengan 2 menit jeda napas/berdiri tanpa menatap layar."
                ) else listOf(
                    "Pick one meaningful task you've avoided.",
                    "Silence notifications and close unrelated tabs for 15 minutes.",
                    "Finish with a 2-minute screen-free stretch or breath."
                ),
                estimatedMinutes = 5,
                reflectionPrompt = if (id) "Apa yang berhasil diselesaikan dalam 15 menit penuh?" else "What moved forward in 15 uninterrupted minutes?"
            ),
            MicroExperimentSpec(
                id = "exp_me_01",
                lessonId = "me_01",
                categoryId = me,
                title = if (id) "Audit Biaya Peluang 1 Pengeluaran" else "Opportunity Cost Audit on 1 Purchase",
                context = if (id) "Membangun kesadaran arus kas tanpa rasa bersalah berlebihan." else "Build calm cashflow awareness around daily spending.",
                actionSteps = if (id) listOf(
                    "Lihat 1 pengeluaran non-esensial atau langganan dalam 7 hari terakhir.",
                    "Tanyakan: nilai/manfaat apa yang memberi kebahagiaan paling lama, dan mana yang sekadar impuls?",
                    "Alokasikan 1 pos kecil bulan ini ke dana cadangan atau tujuan prioritas."
                ) else listOf(
                    "Review one non-essential purchase or subscription from the past 7 days.",
                    "Ask: did it bring lasting value, or was it an impulse trade-off?",
                    "Redirect one small recurring amount toward your safety buffer or top goal."
                ),
                estimatedMinutes = 4,
                reflectionPrompt = if (id) "Keputusan pengeluaran apa yang terasa paling sepadan?" else "Which spending choice felt truly worth it?"
            ),
            MicroExperimentSpec(
                id = "exp_me_02",
                lessonId = "me_02",
                categoryId = me,
                title = if (id) "Uji 1 Masalah Nyata di Sekitarmu" else "Spot & Validate 1 Real Friction",
                context = if (id) "Berpikir seperti pencipta nilai mulai dari masalah nyata." else "Practice problem-first thinking before jumping to ideas.",
                actionSteps = if (id) listOf(
                    "Amati 1 keluhan berulang yang dialami teman, rekan, atau diri Anda minggu ini.",
                    "Bedakan gejalanya dengan akar masalah yang membuat orang rela mencari solusi.",
                    "Tuliskan 1 pertanyaan netral untuk menguji apakah masalah itu cukup mendesak."
                ) else listOf(
                    "Notice one recurring frustration experienced by a colleague, friend, or yourself this week.",
                    "Separate the surface symptom from the root bottleneck.",
                    "Draft one non-leading question to test whether people actively seek a fix."
                ),
                estimatedMinutes = 4,
                reflectionPrompt = if (id) "Akar masalah apa yang paling jelas terlihat?" else "What root bottleneck stood out?"
            ),
            MicroExperimentSpec(
                id = "exp_st_01",
                lessonId = "st_01",
                categoryId = st,
                title = if (id) "Bongkar 1 Grafik atau Statistik Berita" else "Interrogate 1 Chart or Headline Stat",
                context = if (id) "Latih literasi data agar tidak mudah terkecoh angka sensasional." else "Practice spotting missing baselines and confounders in everyday numbers.",
                actionSteps = if (id) listOf(
                    "Temukan 1 klaim angka seperti 'naik 200%' atau 'survei menunjukkan...' hari ini.",
                    "Periksa apakah angka dasarnya (baseline) dan jumlah sampelnya disebutkan.",
                    "Pikirkan 1 faktor perancu alternatif yang bisa menjelaskan pola tersebut."
                ) else listOf(
                    "Find one numeric claim today such as 'surged 200%' or 'a study shows...'.",
                    "Check if the baseline figure and sample size are actually disclosed.",
                    "Name one alternative explanation or third variable."
                ),
                estimatedMinutes = 3,
                reflectionPrompt = if (id) "Detail konteks apa yang tidak dicantumkan di judul?" else "What missing context changed the headline?"
            ),
            MicroExperimentSpec(
                id = "exp_st_02",
                lessonId = "st_02",
                categoryId = st,
                title = if (id) "Uji Ulang 1 Jawaban AI ke Sumber Primer" else "Verify 1 AI Output Against Primary Evidence",
                context = if (id) "Pastikan Anda tetap memegang kendali nalar saat memakai alat bantu AI." else "Keep human judgment in charge when using automated summaries.",
                actionSteps = if (id) listOf(
                    "Ambil 1 fakta, angka, atau ringkasan yang dihasilkan AI atau bot pencarian.",
                    "Verifikasi minimal 1 detail pentingnya langsung ke dokumentasi atau sumber primer.",
                    "Catat di mana ringkasannya akurat dan bagian mana yang terlalu menyederhanakan."
                ) else listOf(
                    "Pick one claim or summary produced by an AI tool or search snippet.",
                    "Cross-check at least one key detail against primary documentation.",
                    "Note what it summarized well versus where nuance was lost."
                ),
                estimatedMinutes = 4,
                reflectionPrompt = if (id) "Pelajaran apa yang Anda dapat soal batas keandalan AI?" else "What nuance did the automated summary miss?"
            ),
            MicroExperimentSpec(
                id = "exp_wc_01",
                lessonId = "wc_01",
                categoryId = wc,
                title = if (id) "Tindakan Kecil untuk Ruang Bersama" else "One Small Act for Shared Commons",
                context = if (id) "Menciptakan norma positif lewat tindakan nyata yang terlihat." else "Strengthen shared spaces through one visible positive norm.",
                actionSteps = if (id) listOf(
                    "Identifikasi 1 ruang bersama (rumah, kos, kantor, grup komunitas) yang sering terbengkalai.",
                    "Lakukan 1 perbaikan kecil selama 3 menit agar lebih rapi atau jelas bagi semua.",
                    "Bagikan contoh atau kesepakatan positif tanpa nada menyalahkan."
                ) else listOf(
                    "Notice one shared space (kitchen, desk area, community channel) suffering neglect.",
                    "Spend 3 minutes leaving it noticeably better or clearer for the next person.",
                    "Reinforce a constructive norm without lecturing."
                ),
                estimatedMinutes = 3,
                reflectionPrompt = if (id) "Bagaimana reaksi atau efek berantai dari langkah kecil ini?" else "How did one small visible norm shift the tone?"
            ),
            MicroExperimentSpec(
                id = "exp_wc_02",
                lessonId = "wc_02",
                categoryId = wc,
                title = if (id) "Audit Siklus Pakai Barang Harian" else "Everyday Reuse & Lifecycle Check",
                context = if (id) "Fokus pada dampak nyata, bukan sekadar label." else "Focus on real lifecycle reduction over surface eco-labels.",
                actionSteps = if (id) listOf(
                    "Perhatikan 1 barang sekali pakai yang paling sering Anda gunakan minggu ini.",
                    "Ganti dengan barang pakai ulang yang sudah Anda miliki (botol, tas, wadah).",
                    "Rawat satu barang lama agar masa pakainya bertambah panjang."
                ) else listOf(
                    "Spot one single-use item you reach for automatically this week.",
                    "Swap it with a durable item you already own (bottle, tote, container).",
                    "Maintain or repair one existing item instead of replacing it."
                ),
                estimatedMinutes = 3,
                reflectionPrompt = if (id) "Kebiasaan mana yang paling realistis dipertahankan?" else "Which swap feels easiest to keep every week?"
            )
        )
    }

    fun microExperimentForLesson(lessonId: String, language: AppLanguage): MicroExperimentSpec? =
        microExperiments(language).firstOrNull { it.lessonId == lessonId }

    fun thinkExercises(language: AppLanguage): List<ThinkExerciseSpec> {
        val id = language == AppLanguage.INDONESIAN
        return listOf(
            ThinkExerciseSpec(
                id = "think_verify_claims",
                lessonId = "di_01",
                categoryId = di,
                kind = ThinkExerciseKind.VERIFY_CLAIMS,
                title = if (id) "Uji 3 Klaim Belum Terverifikasi" else "Spot the Unverified Claims",
                context = if (id) "Latihan literasi informasi: pilih pernyataan yang paling perlu verifikasi sumber sebelum dipercaya." else "Information literacy drill: tap which claim most urgently needs primary source tracing.",
                prompt = if (id) "Manakah klaim di bawah ini yang mengandung tanda bahaya informasi paling kuat?" else "Which claim below carries the strongest warning signs of unverified framing?",
                promptsOrOptions = if (id) listOf(
                    "Laporan BPS tahun 2025 dengan tautan tabel resmi dan metodologi sampel.",
                    "\"Ilmuwan membuktikan 100% metode ini berhasil — sebarkan sebelum dihapus!\"",
                    "Rangkuman kebijakan yang mencantumkan nomor peraturan resmi dan tanggal rilis."
                ) else listOf(
                    "2025 census report linking to the official dataset and sampling methodology.",
                    "\"Scientists proved this works 100% — share fast before it gets deleted!\"",
                    "Policy brief citing the official regulation number and publication date."
                ),
                idealInsight = if (id) "Klaim absolut ('100%'), ketiadaan sumber primer, dan dorongan urgensi emosional ('sebarkan sebelum dihapus') adalah pola klasik manipulasi perhatian." else "Absolutist claims ('100%'), missing primary citations, and emotional urgency ('before it gets deleted') are classic manipulation signals.",
                estimatedMinutes = 2
            ),
            ThinkExerciseSpec(
                id = "think_two_perspectives",
                lessonId = "td_02",
                categoryId = td,
                kind = ThinkExerciseKind.TWO_PERSPECTIVES,
                title = if (id) "Analisis Dua Sudut Pandang" else "Analyze Two Perspectives",
                context = if (id) "Keputusan kerja jarak jauh vs. kerja di kantor penuh sering memicu debat hitam-putih." else "Remote flexibility vs. in-person collaboration often triggers black-and-white debates.",
                prompt = if (id) "Pilih fokus analisis Anda untuk melihat trade-off kedua sisi secara adil:" else "Select a lens to inspect the legitimate trade-offs on both sides:",
                promptsOrOptions = if (id) listOf(
                    "Sudut Pandang Fokus Mendalam & Keseimbangan (Fleksibel)",
                    "Sudut Pandang Mentoring Cepat & Budaya Tim (Tatap Muka)",
                    "Sintesis Hibrida: Atur ritme sesuai jenis pekerjaan"
                ) else listOf(
                    "Deep Focus & Autonomy Lens (Flexible)",
                    "Rapid Mentoring & Cohesion Lens (In-Person)",
                    "Hybrid Synthesis: Match setting to task type"
                ),
                idealInsight = if (id) "Kedua pihak melindungi nilai nyata—autonomi vs. koordinasi spontan. Solusi matang jarang memilih ekstrem; ia merancang kapan fokus individu dan kapan kolaborasi langsung dibutuhkan." else "Both sides protect real value—deep autonomy versus spontaneous coordination. Mature thinking designs when each mode fits best.",
                estimatedMinutes = 3
            ),
            ThinkExerciseSpec(
                id = "think_logic_trap",
                lessonId = "st_01",
                categoryId = st,
                kind = ThinkExerciseKind.LOGIC_TRAP,
                title = if (id) "Pecahkan Jebakan Logika Angka" else "Solve the Statistical Logic Trap",
                context = if (id) "Sebuah kota mencatat penjualan es krim dan kasus sengatan matahari naik bersamaan setiap Juli." else "A city observes ice cream sales and sunburn hospital visits rising together every July.",
                prompt = if (id) "Kesimpulan logis mana yang paling tepat dari pola data tersebut?" else "Which logical conclusion best fits this data pattern?",
                promptsOrOptions = if (id) listOf(
                    "Es krim menyebabkan kulit lebih rentan terbakar matahari",
                    "Ada variabel ketiga (suhu panas musim kemarau) yang memicu keduanya",
                    "Data pasti palsu karena tidak ada hubungan biologis"
                ) else listOf(
                    "Eating ice cream increases skin sensitivity to sunlight",
                    "A third confounding variable (hot sunny weather) drives both",
                    "The dataset must be fabricated because no direct link exists"
                ),
                idealInsight = if (id) "Korelasi tidak sama dengan sebab-akibat. Variabel perancu (cuaca panas/liburan luar ruang) sering membuat dua hal tampak berhubungan langsung." else "Correlation does not imply causation. A third confounding variable (hot outdoor weather) frequently moves two unrelated metrics together.",
                estimatedMinutes = 2
            ),
            ThinkExerciseSpec(
                id = "think_feynman_sift",
                lessonId = "me_01",
                categoryId = me,
                kind = ThinkExerciseKind.FEYNMAN_EXPLAIN,
                title = if (id) "Jelaskan dengan Kata-Katamu Sendiri" else "Explain Opportunity Cost Simply",
                context = if (id) "Teknik Feynman: konsep baru benar-benar dikuasai saat bisa dijelaskan sederhana kepada teman." else "Feynman check: you truly grasp an idea when you can explain it plainly in one breath.",
                prompt = if (id) "Coba tuliskan 1–2 kalimat sederhana: apa itu 'biaya peluang' dalam keputusan waktu atau uang sehari-hari?" else "Write 1–2 plain sentences: what is 'opportunity cost' in everyday time or money decisions?",
                promptsOrOptions = listOf(),
                idealInsight = if (id) "Inti biaya peluang: setiap pilihan 'ya' pada satu hal selalu berarti 'tidak' pada alternatif terbaik berikutnya yang waktunya atau dananya ikut terpakai." else "Core idea: every 'yes' to one option silently spends the time or money of the best alternative you gave up.",
                estimatedMinutes = 3
            ),
            ThinkExerciseSpec(
                id = "think_bias_sunk",
                lessonId = "td_01",
                categoryId = td,
                kind = ThinkExerciseKind.LOGIC_TRAP,
                title = if (id) "Kenali Jebakan Biaya Hangus" else "Spot the Sunk Cost Bias",
                context = if (id) "Anda sudah membeli tiket film, lalu turun hujan deras dan Anda sedang kelelahan." else "You already bought a non-refundable movie ticket, then heavy rain hits while you're exhausted.",
                prompt = if (id) "Pertimbangan mana yang bebas dari bias biaya hangus (sunk cost fallacy)?" else "Which reasoning is free from the sunk cost fallacy?",
                promptsOrOptions = if (id) listOf(
                    "Tetap pergi karena uang tiket sudah terlanjur keluar",
                    "Menilai mana yang lebih baik untuk malam ini: istirahat atau memaksakan pergi",
                    "Mengajak orang lain agar merasa tiket tidak sia-sia"
                ) else listOf(
                    "Force yourself to go purely so the spent money isn't 'wasted'",
                    "Evaluate tonight's well-being forward: rest vs. going out",
                    "Push someone else to go so the receipt feels justified"
                ),
                idealInsight = if (id) "Uang tiket sudah keluar dan tidak kembali apa pun pilihan Anda. Keputusan jernih selalu menimbang manfaat dan biaya ke depan, bukan masa lalu." else "The ticket cost is already gone either way. Clear thinking weighs future energy and value forward, not past unrecoverable costs.",
                estimatedMinutes = 2
            ),
            ThinkExerciseSpec(
                id = "think_ai_check",
                lessonId = "st_02",
                categoryId = st,
                kind = ThinkExerciseKind.VERIFY_CLAIMS,
                title = if (id) "Deteksi Halusinasi Referensi" else "Spot Automated Confidence vs. Fact",
                context = if (id) "Sebuah ringkasan otomatis terdengar sangat rapi, lengkap dengan kutipan angka dan nama ahli." else "An automated summary sounds crisp and authoritative, complete with numbers and citations.",
                prompt = if (id) "Kebiasaan berpikir mana yang paling menjaga kualitas keputusan Anda?" else "Which thinking habit best protects your decision quality?",
                promptsOrOptions = if (id) listOf(
                    "Menganggap format rapi dan nada yakin sebagai bukti kebenaran",
                    "Memverifikasi klaim kunci, kutipan, dan angka langsung ke sumber asli",
                    "Menghindari teknologi alat bantu sepenuhnya"
                ) else listOf(
                    "Treating confident tone and clean formatting as proof of accuracy",
                    "Verifying key claims, citations, and figures directly against primary sources",
                    "Avoiding modern digital tools completely"
                ),
                idealInsight = if (id) "Kefasihan bahasa bukan bukti akurasi faktual. Jadikan teknologi sebagai akselerator draf, tetap jadikan nalar manusia sebagai pengawas utama." else "Fluency is not factual accuracy. Use tools to accelerate drafts while keeping human verification as the final gate.",
                estimatedMinutes = 2
            )
        )
    }

    fun visualDiscoveries(language: AppLanguage): List<VisualDiscoveryHighlight> {
        val id = language == AppLanguage.INDONESIAN
        return listOf(
            VisualDiscoveryHighlight(
                id = "disc_lateral_reading",
                lessonId = "di_01",
                categoryId = di,
                categoryTitle = if (id) "Kecerdasan Digital" else "Digital Intelligence",
                badgeLabel = if (id) "Penemuan Harian" else "Daily Discovery",
                headline = if (id) "Pembacaan Lateral Mengalahkan Membaca Ulang" else "Lateral Reading Beats Deep Re-Reading",
                coreInsight = if (id) "Pemeriksa fakta profesional tidak menghabiskan waktu membaca satu situs mencurigakan dari atas ke bawah—mereka langsung membuka tab baru dalam 10 detik." else "Professional fact-checkers don't stare at a suspicious site top-to-bottom—they open a new tab within 10 seconds to inspect reputation.",
                visualCueTitle = if (id) "Aturan 30 Detik" else "The 30-Second Rule",
                visualCueMetric = "1 Tab → 3 Sumber",
                interactiveRevealPrompt = if (id) "Ketuk untuk melihat langkah instan" else "Tap to reveal instant move",
                practicalTakeaway = if (id) "Cari nama penerbit + kata 'kredibilitas' atau sumber beritanya di luar halaman itu sebelum percaya." else "Search the publisher's name outside the page before trusting any chart, quote, or urgent headline."
            ),
            VisualDiscoveryHighlight(
                id = "disc_two_minute_rule",
                lessonId = "lp_01",
                categoryId = lp,
                categoryTitle = if (id) "Pengembangan Diri" else "Personal Growth",
                badgeLabel = if (id) "Psikologi Kebiasaan" else "Habit Science",
                headline = if (id) "Mengapa Memulai Lebih Sulit Daripada Melanjutkan" else "Why Starting Beats Intensity Every Time",
                coreInsight = if (id) "Otak sering menolak tugas yang terasa terlalu besar. Mengecilkan awal kebiasaan menjadi versi 2 menit menurunkan hambatan mental secara drastis." else "Resistance spikes when a goal feels oversized. Shrinking the entry step to 2 minutes bypasses mental friction.",
                visualCueTitle = if (id) "Pintu Masuk Kebiasaan" else "Habit Entry Threshold",
                visualCueMetric = if (id) "2 Menit Awal" else "2-Min Entry",
                interactiveRevealPrompt = if (id) "Ketuk untuk melihat prinsipnya" else "Tap to reveal the principle",
                practicalTakeaway = if (id) "Standarkan konsistensi sebelum mengoptimalkan intensitas: sebuah kebiasaan harus berdiri dulu sebelum diperbesar." else "Standardize showing up before optimizing duration: a habit must exist before it can scale."
            ),
            VisualDiscoveryHighlight(
                id = "disc_steelman",
                lessonId = "td_02",
                categoryId = td,
                categoryTitle = if (id) "Berpikir & Keputusan" else "Thinking & Decisions",
                badgeLabel = if (id) "Model Mental" else "Mental Model",
                headline = if (id) "Uji Keputusan Lewat Perspektif Terkuat Lawan" else "Test Ideas Against Their Strongest Counter-View",
                coreInsight = if (id) "Berdebat dengan versi lemah dari pendapat lawan hanya memberi rasa menang palsu; steelmanning menguji apakah argumen kita benar-benar kokoh." else "Attacking a weak caricature feels good but teaches nothing; steelmanning reveals blind spots early.",
                visualCueTitle = if (id) "Filter Kualitas Nalar" else "Reasoning Check",
                visualCueMetric = "2 Sudut Pandang",
                interactiveRevealPrompt = if (id) "Ketuk untuk melihat cara pakainya" else "Tap to reveal how to apply",
                practicalTakeaway = if (id) "Sebelum memilih langkah besar, tulis 1 alasan terkuat mengapa langkah sebaliknya bisa tepat." else "Before locking in a big choice, name the strongest reason an opposite choice could succeed."
            ),
            VisualDiscoveryHighlight(
                id = "disc_opportunity_cost",
                lessonId = "me_01",
                categoryId = me,
                categoryTitle = if (id) "Keuangan & Usaha" else "Money & Craft",
                badgeLabel = if (id) "Kecerdasan Finansial" else "Money Clarity",
                headline = if (id) "Harga Sebenarnya Bukan Sekadar Nominal Rupiah" else "Every Purchase Costs What It Replaces",
                coreInsight = if (id) "Setiap rupiah dan jam yang dikunci pada satu hal diam-diam menutup peluang yang bisa dipakai untuk ruang napas atau tujuan lain." else "Every dollar and hour committed to one choice quietly closes off the next-best alternative.",
                visualCueTitle = if (id) "Lensa Trade-Off" else "Trade-Off Lens",
                visualCueMetric = if (id) "Harga + Alternatif" else "Price + Next-Best",
                interactiveRevealPrompt = if (id) "Ketuk untuk pertanyaan pemicu" else "Tap for the trigger question",
                practicalTakeaway = if (id) "Tanyakan sebelum transaksi impulsif: 'Apa satu hal penting yang tertunda jika saya membeli ini hari ini?'" else "Ask before an impulse buy: 'What meaningful priority am I delaying if I buy this today?'"
            ),
            VisualDiscoveryHighlight(
                id = "disc_confounders",
                lessonId = "st_01",
                categoryId = st,
                categoryTitle = if (id) "Sains & Teknologi" else "Science & Tech",
                badgeLabel = if (id) "Literasi Data" else "Data Thinking",
                headline = if (id) "Dua Grafik Naik Bersama Belum Tentu Saling Menyebabkan" else "Two Rising Charts Don't Prove Cause and Effect",
                coreInsight = if (id) "Banyak kesimpulan keliru lahir karena mengabaikan variabel ketiga (confounder) atau angka dasar yang kecil." else "Headline surprises often hide a third confounding variable or a tiny baseline sample.",
                visualCueTitle = if (id) "3 Pertanyaan Data" else "3 Data Questions",
                visualCueMetric = "Base • Sample • Cause",
                interactiveRevealPrompt = if (id) "Ketuk untuk lihat cek cepat" else "Tap for the quick check",
                practicalTakeaway = if (id) "Saat membaca persentase besar ('naik 300%'), selalu cari angka awalnya agar proporsinya nyata." else "Whenever you see a dramatic percentage ('up 300%'), look up the starting count to judge real scale."
            ),
            VisualDiscoveryHighlight(
                id = "disc_commons",
                lessonId = "wc_01",
                categoryId = wc,
                categoryTitle = if (id) "Dunia & Lingkungan" else "World & Civics",
                badgeLabel = if (id) "Wawasan Sosial" else "Society Insight",
                headline = if (id) "Kepercayaan Bersama Bertahan Lewat Norma Transparan" else "Shared Resources Thrive on Clear Norms",
                coreInsight = if (id) "Penelitian Elinor Ostrom membuktikan komunitas bisa menjaga sumber daya bersama tanpa privatisasi total jika aturannya adil dan terlihat." else "Elinor Ostrom's research showed communities sustain shared resources when rules are transparent, fair, and local.",
                visualCueTitle = if (id) "Prinsip Commons" else "Commons Principle",
                visualCueMetric = if (id) "Norma + Transparansi" else "Norms + Clarity",
                interactiveRevealPrompt = if (id) "Ketuk untuk penerapannya" else "Tap to reveal daily application",
                practicalTakeaway = if (id) "Di tim atau keluarga, kesepakatan sederhana yang jelas jauh lebih efektif daripada teguran berulang." else "In teams or households, clear shared agreements outperform repeated reminders."
            )
        )
    }

    fun buildDailyMissions(
        lessons: List<LessonSummary>,
        completedActionIds: Set<String>,
        language: AppLanguage,
        dayIndex: Long
    ): List<DailyGrowthMission> {
        if (lessons.isEmpty()) return emptyList()
        val id = language == AppLanguage.INDONESIAN
        val byId = lessons.associateBy { it.id }

        val experiments = microExperiments(language)
        val thinks = thinkExercises(language)
        val discoveries = visualDiscoveries(language)

        val discoverPick = discoveries[(dayIndex % discoveries.size).toInt().coerceAtLeast(0)]
        val discoverLesson = byId[discoverPick.lessonId] ?: lessons.firstOrNull()

        val thinkPick = thinks.firstOrNull { it.id !in completedActionIds }
            ?: thinks[(dayIndex % thinks.size).toInt().coerceAtLeast(0)]
        val thinkLesson = byId[thinkPick.lessonId] ?: lessons.firstOrNull()

        val decideLesson = lessons.firstOrNull { !it.isDecisionLabCompleted }
            ?: lessons[(dayIndex % lessons.size.coerceAtLeast(1)).toInt()]

        val doPick = experiments.firstOrNull { it.id !in completedActionIds }
            ?: experiments[(dayIndex % experiments.size).toInt().coerceAtLeast(0)]
        val doLesson = byId[doPick.lessonId] ?: lessons.firstOrNull()

        val growLesson = lessons.firstOrNull { !it.isCompleted } ?: lessons.firstOrNull()

        return buildList {
            if (doLesson != null) {
                add(
                    DailyGrowthMission(
                        id = doPick.id,
                        pillar = GrowthPillar.DO,
                        linkedLessonId = doLesson.id,
                        categoryId = doLesson.categoryId,
                        categoryTitle = doLesson.categoryTitle,
                        title = doPick.title,
                        purpose = doPick.context,
                        estimatedMinutes = doPick.estimatedMinutes,
                        ctaLabel = if (id) "Coba Eksperimen Hari Ini" else "Try Today's Experiment",
                        targetAction = MissionTargetAction.OPEN_MICRO_EXPERIMENT,
                        isCompleted = doPick.id in completedActionIds
                    )
                )
            }
            if (thinkLesson != null) {
                add(
                    DailyGrowthMission(
                        id = thinkPick.id,
                        pillar = GrowthPillar.THINK,
                        linkedLessonId = thinkLesson.id,
                        categoryId = thinkLesson.categoryId,
                        categoryTitle = thinkLesson.categoryTitle,
                        title = thinkPick.title,
                        purpose = thinkPick.context,
                        estimatedMinutes = thinkPick.estimatedMinutes,
                        ctaLabel = if (id) "Latih Cara Berpikir" else "Open Think Lab",
                        targetAction = MissionTargetAction.OPEN_THINK_CHALLENGE,
                        isCompleted = thinkPick.id in completedActionIds
                    )
                )
            }
            add(
                DailyGrowthMission(
                    id = "decide_${decideLesson.id}",
                    pillar = GrowthPillar.DECIDE,
                    linkedLessonId = decideLesson.id,
                    categoryId = decideLesson.categoryId,
                    categoryTitle = decideLesson.categoryTitle,
                    title = decideLesson.title,
                    purpose = if (id) {
                        "Hadapi skenario nyata, timbang konsekuensi, dan kenali bias di balik pilihan Anda."
                    } else {
                        "Explore a real-world dilemma, weigh trade-offs, and spot cognitive biases."
                    },
                    estimatedMinutes = decideLesson.estimatedMinutes,
                    ctaLabel = if (id) "Masuk Decision Lab" else "Enter Decision Lab",
                    targetAction = MissionTargetAction.OPEN_DECISION_LAB,
                    isCompleted = decideLesson.isDecisionLabCompleted
                )
            )
            if (discoverLesson != null) {
                add(
                    DailyGrowthMission(
                        id = discoverPick.id,
                        pillar = GrowthPillar.DISCOVER,
                        linkedLessonId = discoverLesson.id,
                        categoryId = discoverLesson.categoryId,
                        categoryTitle = discoverLesson.categoryTitle,
                        title = discoverPick.headline,
                        purpose = discoverPick.coreInsight,
                        estimatedMinutes = discoverLesson.estimatedMinutes,
                        ctaLabel = if (id) "Jelajahi Penemuan" else "Explore Discovery",
                        targetAction = MissionTargetAction.OPEN_DISCOVERY,
                        isCompleted = discoverLesson.isCompleted
                    )
                )
            }
            if (growLesson != null) {
                add(
                    DailyGrowthMission(
                        id = "reflect_${growLesson.id}",
                        pillar = GrowthPillar.GROW,
                        linkedLessonId = growLesson.id,
                        categoryId = growLesson.categoryId,
                        categoryTitle = growLesson.categoryTitle,
                        title = if (id) "Refleksi: ${growLesson.title}" else "Reflect: ${growLesson.title}",
                        purpose = if (id) {
                            "Ubah pemahaman hari ini menjadi komitmen pribadi yang jelas di catatan lokal Anda."
                        } else {
                            "Turn today's insight into a concrete personal takeaway stored privately."
                        },
                        estimatedMinutes = 3,
                        ctaLabel = if (id) "Tulis Refleksi" else "Write Reflection",
                        targetAction = MissionTargetAction.OPEN_REFLECTION,
                        isCompleted = growLesson.isCompleted
                    )
                )
            }
        }
    }
}
