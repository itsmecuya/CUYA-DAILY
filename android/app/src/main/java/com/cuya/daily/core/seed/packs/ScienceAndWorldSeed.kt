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

internal object ScienceAndWorldSeed {

    private val st = LearningCategoryId.SCIENCE_TECHNOLOGY.slug
    private val wc = LearningCategoryId.WORLD_CIVICS_ENVIRONMENT.slug

    fun build(): CategoryPackSlice = CategoryPackSlice(
        lessons = lessons,
        lessonLocalizations = lessonLocalizations,
        quizQuestions = quizQuestions,
        decisionScenarios = decisionScenarios
    )

    private val lessons = listOf(
        LessonEntity(
            id = "st_01",
            categoryId = st,
            orderIndex = 1,
            estimatedMinutes = 4,
            origin = ContentOrigin.BUNDLED_OFFLINE,
            sourcePackId = CoreCategoriesCatalog.CORE_PACK_ID,
            contentVersion = CoreCategoriesCatalog.CORE_CONTENT_VERSION,
            updatedAtEpochMs = CoreCategoriesCatalog.SEED_UPDATED_EPOCH_MS
        ),
        LessonEntity(
            id = "st_02",
            categoryId = st,
            orderIndex = 2,
            estimatedMinutes = 5,
            origin = ContentOrigin.BUNDLED_OFFLINE,
            sourcePackId = CoreCategoriesCatalog.CORE_PACK_ID,
            contentVersion = CoreCategoriesCatalog.CORE_CONTENT_VERSION,
            updatedAtEpochMs = CoreCategoriesCatalog.SEED_UPDATED_EPOCH_MS
        ),
        LessonEntity(
            id = "wc_01",
            categoryId = wc,
            orderIndex = 1,
            estimatedMinutes = 4,
            origin = ContentOrigin.BUNDLED_OFFLINE,
            sourcePackId = CoreCategoriesCatalog.CORE_PACK_ID,
            contentVersion = CoreCategoriesCatalog.CORE_CONTENT_VERSION,
            updatedAtEpochMs = CoreCategoriesCatalog.SEED_UPDATED_EPOCH_MS
        ),
        LessonEntity(
            id = "wc_02",
            categoryId = wc,
            orderIndex = 2,
            estimatedMinutes = 4,
            origin = ContentOrigin.BUNDLED_OFFLINE,
            sourcePackId = CoreCategoriesCatalog.CORE_PACK_ID,
            contentVersion = CoreCategoriesCatalog.CORE_CONTENT_VERSION,
            updatedAtEpochMs = CoreCategoriesCatalog.SEED_UPDATED_EPOCH_MS
        )
    )

    private val lessonLocalizations = listOf(
        // ---------------- st_01 (ID & EN) ----------------
        LessonLocalizationEntity(
            lessonId = "st_01",
            languageCode = "id",
            title = "Korelasi, Kausalitas & Kekuatan Kelompok Pembanding",
            summaryIntro = "Membaca klaim ilmiah atau statistik secara jernih agar tidak menyamakan kejadian bersamaan dengan hubungan sebab-akibat.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Mengapa Dua Hal yang Naik Bersama Belum Tentu Saling Menyebabkan",
                    body = "Korelasi berarti dua variabel bergerak beriringan, misalnya penjualan es krim dan kasus tenggelam meningkat pada bulan yang sama. Namun es krim tidak menyebabkan orang tenggelam—keduanya dipicu oleh variabel ketiga (faktor pengganggu/confounding variable), yaitu cuaca panas musim kemarau atau liburan."
                ),
                ConceptSection(
                    heading = "Peran Kelompok Pembanding dan Randomisasi",
                    body = "Untuk menguji hubungan sebab-akibat secara kuat, peneliti membandingkan kelompok perlakuan dengan kelompok kontrol yang memiliki kondisi awal serupa. Pengacakan (randomization) membantu memastikan perbedaan hasil benar-benar berasal dari intervensi, bukan perbedaan latar belakang peserta.",
                    practicalExample = "Jika sebuah kursus mengklaim '90% lulusannya mendapat kerja', periksa siapa yang mendaftar dan berapa tingkat kelulusan pencari kerja serupa tanpa kursus itu."
                ),
                ConceptSection(
                    heading = "Membaca Ukuran Sampel dan Batas Studi",
                    body = "Studi kecil dengan 12 responden dapat menjadi sinyal awal yang menarik, namun rentan terhadap kebetulan statistik. Ilmu pengetahuan yang sehat selalu terbuka pada replikasi independen dan menjelaskan keterbatasan metodenya."
                )
            ),
            keyTakeaways = listOf(
                "Korelasi tidak otomatis membuktikan hubungan sebab-akibat.",
                "Selalu cari kemungkinan variabel ketiga (confounder) dan keberadaan kelompok kontrol.",
                "Kualitas metode dan ukuran sampel lebih penting daripada judul berita yang sensasional."
            ),
            references = listOf(
                LearningReference(
                    title = "Biology 2e — The Process of Science",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/biology-2e/pages/1-1-the-science-of-biology"
                ),
                LearningReference(
                    title = "Introductory Statistics 2e — Experimental Design",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/introductory-statistics-2e/pages/1-4-experimental-design-and-ethics"
                )
            ),
            reflectionPrompt = "Klaim 'terbukti secara ilmiah' apa yang pernah Anda lihat di iklan atau media sosial, dan kelompok pembanding apa yang seharusnya ditanyakan?"
        ),
        LessonLocalizationEntity(
            lessonId = "st_01",
            languageCode = "en",
            title = "Correlation, Causation & Controlled Evidence",
            summaryIntro = "Read scientific and statistical headlines critically without mistaking co-occurring trends for proven cause and effect.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Why Co-Occurring Trends Do Not Prove Causation",
                    body = "Correlation measures whether two variables move together—for instance, ice cream sales and swimming rescues both rise in warmer months. Neither causes the other; both are driven by a third confounding variable: hot weather."
                ),
                ConceptSection(
                    heading = "Control Groups and Randomization",
                    body = "To isolate causation, controlled experiments compare an intervention group against a comparable control group. Random assignment balances pre-existing differences so outcome gaps reflect the tested factor rather than self-selection.",
                    practicalExample = "If a program boasts '90% of graduates got hired', ask how comparable applicants performed without the program and whether dropouts were excluded."
                ),
                ConceptSection(
                    heading = "Sample Size and Replication",
                    body = "Small pilot studies can highlight hypotheses worth testing, yet remain vulnerable to random noise. Credible science publishes its limitations and relies on independent replication."
                )
            ),
            keyTakeaways = listOf(
                "Correlation alone never proves causation.",
                "Look for confounding variables, baseline comparisons, and control groups.",
                "Study design and sample rigor outweigh dramatic headline claims."
            ),
            references = listOf(
                LearningReference(
                    title = "Biology 2e — The Process of Science",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/biology-2e/pages/1-1-the-science-of-biology"
                ),
                LearningReference(
                    title = "Introductory Statistics 2e — Experimental Design",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/introductory-statistics-2e/pages/1-4-experimental-design-and-ethics"
                )
            ),
            reflectionPrompt = "Which 'scientifically proven' product claim caught your eye recently, and what control group question would test it?"
        ),

        // ---------------- st_02 (ID & EN) ----------------
        LessonLocalizationEntity(
            lessonId = "st_02",
            languageCode = "id",
            title = "Cara Kerja Model Bahasa AI & Batas Halusinasi",
            summaryIntro = "Memahami mengapa AI generatif mampu menulis dengan sangat meyakinkan namun tetap bisa mengarang fakta secara percaya diri.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Prediksi Token Statistik, Bukan Basis Data Kebenaran",
                    body = "Model bahasa besar (LLM) dilatih untuk memprediksi kata atau bagian kata (token) berikutnya yang paling mungkin secara statistik berdasarkan pola teks pelatihan dan konteks pertanyaan. Karena fokus utamanya adalah kelancaran bahasa dan relevansi pola, model bisa menghasilkan kalimat yang sangat rapi sekaligus keliru secara faktual."
                ),
                ConceptSection(
                    heading = "Mengapa Terjadi 'Halusinasi' yang Meyakinkan",
                    body = "Halusinasi—atau fabrikasi informasi—terjadi ketika model mengisi celah pengetahuan dengan pola kalimat yang terdengar masuk akal, seperti mengarang nomor pasal undang-undang, kutipan buku, atau tautan URL yang sebenarnya tidak ada. AI tidak otomatis memeriksa kebenaran ke dunia nyata kecuali dihubungkan dengan alat pencarian terverifikasi.",
                    practicalExample = "Jika memakai AI untuk merangkum referensi hukum atau medis, selalu buka sumber aslinya langsung karena nomor pasal atau dosis bisa tertukar."
                ),
                ConceptSection(
                    heading = "Posisi Sehat: AI sebagai Alat Bantu Opsional, Bukan Penentu Akhir",
                    body = "AI bermanfaat untuk memicu sudut pandang awal, menyusun draf struktur, atau berlatih tanya-jawab. Namun tanggung jawab verifikasi fakta, keputusan etis, dan pemahaman pribadi tetap berada di tangan pengguna."
                )
            ),
            keyTakeaways = listOf(
                "LLM memprediksi urutan bahasa yang probabilistik, bukan memverifikasi fakta secara bawaan.",
                "Kefasihan bahasa tidak menjamin kebenaran rujukan, angka, atau kutipan.",
                "Gunakan AI sebagai pendamping eksplorasi, sambil tetap memverifikasi ke sumber primer."
            ),
            references = listOf(
                LearningReference(
                    title = "Artificial Intelligence Risk Management Framework (AI RMF 1.0)",
                    source = "NIST (National Institute of Standards and Technology)",
                    license = "Public Domain (U.S. Government Work)",
                    url = "https://www.nist.gov/itl/ai-risk-management-framework"
                ),
                LearningReference(
                    title = "On the Dangers of Stochastic Parrots (Bender et al., 2021)",
                    source = "ACM FAccT Proceedings",
                    license = "Open Access / Academic Reference",
                    url = "https://doi.org/10.1145/3442188.3445922"
                )
            ),
            reflectionPrompt = "Untuk tugas belajar apa AI paling aman membantu Anda sebagai asisten awal, dan di area mana Anda tidak boleh memercayainya tanpa verifikasi manual?"
        ),
        LessonLocalizationEntity(
            lessonId = "st_02",
            languageCode = "en",
            title = "How Language Models Work & Why Hallucinations Happen",
            summaryIntro = "Understand why generative AI sounds fluent and authoritative even when inventing citations, statistics, or facts.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Probabilistic Token Prediction, Not a Fact Database",
                    body = "Large Language Models (LLMs) generate responses by predicting likely sequences of tokens given training patterns and your prompt. Because they optimize for linguistic plausibility rather than ground-truth verification, polished prose does not guarantee factual accuracy."
                ),
                ConceptSection(
                    heading = "Why Fluent Hallucinations Occur",
                    body = "When asked about obscure citations, exact legal clauses, or specific numbers not anchored in verified context, models may seamlessly fabricate plausible-looking paper titles, URLs, or quotes unless grounded by verified retrieval tools.",
                    practicalExample = "Never copy an AI-generated citation or medical dosage straight into important work—verify the primary source directly."
                ),
                ConceptSection(
                    heading = "Healthy Boundaries: Optional Companion, Human Accountability",
                    body = "AI excels as an optional brainstorming or explanation companion, helping reframe concepts or generate practice questions. Final verification, critical thinking, and judgment always remain human responsibilities."
                )
            ),
            keyTakeaways = listOf(
                "LLMs predict plausible language patterns rather than inherently checking real-world truth.",
                "Fluent confidence is not a signal of factual reliability.",
                "Treat AI as an optional thinking aid while verifying claims against primary sources."
            ),
            references = listOf(
                LearningReference(
                    title = "Artificial Intelligence Risk Management Framework (AI RMF 1.0)",
                    source = "NIST (National Institute of Standards and Technology)",
                    license = "Public Domain (U.S. Government Work)",
                    url = "https://www.nist.gov/itl/ai-risk-management-framework"
                ),
                LearningReference(
                    title = "On the Dangers of Stochastic Parrots (Bender et al., 2021)",
                    source = "ACM FAccT Proceedings",
                    license = "Open Access / Academic Reference",
                    url = "https://doi.org/10.1145/3442188.3445922"
                )
            ),
            reflectionPrompt = "Where can an optional AI companion genuinely accelerate your learning, and where must you always verify facts independently?"
        ),

        // ---------------- wc_01 (ID & EN) ----------------
        LessonLocalizationEntity(
            lessonId = "wc_01",
            languageCode = "id",
            title = "Tragedi Kepemilikan Bersama & Tata Kelola Komunitas",
            summaryIntro = "Memahami mengapa sumber daya bersama mudah rusak jika dibiarkan tanpa aturan—serta bagaimana komunitas bisa mengelolanya secara berkelanjutan.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Dilema Sumber Daya Bersama (Commons)",
                    body = "Ketika suatu sumber daya dapat diakses bersama tanpa batas jelas—seperti perikanan, air tanah, atau ruang publik—setiap individu meraih manfaat penuh dari pemanfaatan ekstra, sementara biaya kerusakannya ditanggung bersama oleh semua orang. Jika tiap pihak bertindak mengejar keuntungan jangka pendek sendiri, sumber daya itu dapat habis bagi seluruh komunitas."
                ),
                ConceptSection(
                    heading = "Temuan Elinor Ostrom: Komunitas Tidak Selalu Gagal",
                    body = "Penerima Nobel Ekonomi Elinor Ostrom membuktikan di banyak negara bahwa sumber daya bersama tidak selalu harus diprivatisasi penuh atau dikontrol total dari pusat agar lestari. Komunitas lokal sering berhasil menjaga hutan, irigasi, dan perikanan secara adil melalui aturan bersama.",
                    practicalExample = "Sistem irigasi tradisional Subak di Bali adalah contoh klasik bagaimana aturan lokal, pemantauan bersama, dan sanksi bertahap menjaga keadilan air selama berabad-abad."
                ),
                ConceptSection(
                    heading = "Prinsip Inti Tata Kelola Berkelanjutan",
                    body = "Ostrom mencatat prinsip penting keberhasilan pengelolaan bersama: batas pengguna yang jelas, aturan sesuai kondisi lokal, partisipasi pembuat aturan, pemantauan transparan, dan sanksi bertahap yang proporsional bagi pelanggar."
                )
            ),
            keyTakeaways = listOf(
                "Tanpa aturan bersama, kepentingan individu jangka pendek dapat menguras sumber daya publik.",
                "Riset Elinor Ostrom menunjukkan tata kelola komunitas yang jelas dapat menjaga kelestarian secara adil.",
                "Transparansi, partisipasi lokal, dan sanksi bertahap menjadi kunci keberlanjutan."
            ),
            references = listOf(
                LearningReference(
                    title = "Beyond Markets and States: Polycentric Governance of Complex Economic Systems",
                    source = "Elinor Ostrom — Nobel Prize Lecture (2009)",
                    license = "Nobel Foundation Open Lecture",
                    url = "https://www.nobelprize.org/prizes/economic-sciences/2009/ostrom/lecture/"
                ),
                LearningReference(
                    title = "Principles of Economics 3e — Public Goods and Common Resources",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/principles-economics-3e/pages/13-2-public-goods"
                )
            ),
            reflectionPrompt = "Ruang atau fasilitas bersama apa di lingkungan sekitar Anda yang terbengkalai—dan aturan sederhana apa yang bisa membantu menjaganya bersama?"
        ),
        LessonLocalizationEntity(
            lessonId = "wc_01",
            languageCode = "en",
            title = "The Tragedy of the Commons & Community Governance",
            summaryIntro = "See why shared resources degrade without clear stewardship—and how communities successfully govern commons sustainably.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "The Shared-Resource Dilemma",
                    body = "When a shared resource—such as groundwater, fisheries, or neighborhood parks—is open without clear limits, each user captures the full benefit of taking a little more while the depletion cost spreads across everyone. Rational short-term self-interest can exhaust the resource for all."
                ),
                ConceptSection(
                    heading = "Elinor Ostrom's Breakthrough on Collective Action",
                    body = "Nobel laureate Elinor Ostrom documented real-world communities worldwide that avoided collapse without resorting solely to full privatization or rigid distant bureaucracy. Local groups frequently sustained forests, pastures, and irrigation systems for generations.",
                    practicalExample = "Traditional community irrigation networks—like Bali's Subak system—demonstrate how transparent local rules and shared monitoring preserve scarce water."
                ),
                ConceptSection(
                    heading = "Design Principles for Resilient Commons",
                    body = "Successful shared governance relies on clear boundaries, rules matched to local realities, user participation in rule-making, transparent peer monitoring, and graduated sanctions rather than harsh zero-tolerance jumps."
                )
            ),
            keyTakeaways = listOf(
                "Unregulated shared resources suffer when individual gains outweigh shared costs.",
                "Elinor Ostrom proved community self-governance can succeed with clear institutional rules.",
                "Participation, transparency, and graduated accountability sustain shared spaces."
            ),
            references = listOf(
                LearningReference(
                    title = "Beyond Markets and States: Polycentric Governance of Complex Economic Systems",
                    source = "Elinor Ostrom — Nobel Prize Lecture (2009)",
                    license = "Nobel Foundation Open Lecture",
                    url = "https://www.nobelprize.org/prizes/economic-sciences/2009/ostrom/lecture/"
                ),
                LearningReference(
                    title = "Principles of Economics 3e — Public Goods and Common Resources",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/principles-economics-3e/pages/13-2-public-goods"
                )
            ),
            reflectionPrompt = "Which shared resource in your school, workplace, or neighborhood struggles with neglect, and what transparent norm could help?"
        ),

        // ---------------- wc_02 (ID & EN) ----------------
        LessonLocalizationEntity(
            lessonId = "wc_02",
            languageCode = "id",
            title = "Literasi Kebijakan Publik: Insentif & Dampak Tak Terduga",
            summaryIntro = "Menilai kebijakan publik atau aturan organisasi bukan hanya dari niat baiknya, melainkan dari insentif dan efek lanjutan yang ditimbulkan.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Niat Baik vs Struktur Insentif",
                    body = "Setiap aturan atau kebijakan mengubah insentif—apa yang menjadi lebih menguntungkan atau lebih berisiko bagi masyarakat dan pelaksana. Kebijakan yang dirancang hanya berdasarkan niat moral tanpa memetakan bagaimana orang akan beradaptasi sering menghasilkan dampak yang bertolak belakang."
                ),
                ConceptSection(
                    heading = "Berpikir Tingkat Kedua (Second-Order Effects)",
                    body = "Dampak tingkat pertama adalah efek langsung yang tampak segera. Dampak tingkat kedua adalah reaksi lanjutan ketika individu atau pasar menyesuaikan perilakunya terhadap aturan baru tersebut.",
                    practicalExample = "Jika aturan kantor memberi bonus semata berdasarkan jumlah baris kode atau jumlah tiket yang ditutup cepat, pegawai bisa terdorong memecah pekerjaan kecil-kecil sehingga kualitas justru turun."
                ),
                ConceptSection(
                    heading = "Pentingnya Uji Coba Terbatas dan Evaluasi Data",
                    body = "Kebijakan yang matang diuji dalam skala kecil lebih dulu, memantau indikator sampingan (bukan hanya satu angka target), serta membuka ruang revisi jika timbul dampak tak terduga."
                )
            ),
            keyTakeaways = listOf(
                "Evaluasi kebijakan dari insentif nyatanya, bukan hanya judul atau niat baiknya.",
                "Selalu tanyakan 'lalu setelah orang beradaptasi, apa efek tingkat keduanya?'.",
                "Uji coba terbatas dan pemantauan efek samping mencegah kegagalan skala besar."
            ),
            references = listOf(
                LearningReference(
                    title = "American Government 3e — Understanding Public Policy",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/american-government-3e/pages/16-1-what-is-public-policy"
                ),
                LearningReference(
                    title = "Principles of Economics 3e — How Incentives Matter",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/principles-economics-3e/pages/1-1-what-is-economics-and-why-is-it-important"
                )
            ),
            reflectionPrompt = "Aturan di sekolah, tempat kerja, atau kota Anda mana yang berniat baik tetapi memicu perilaku akal-akalan atau efek samping tak terduga?"
        ),
        LessonLocalizationEntity(
            lessonId = "wc_02",
            languageCode = "en",
            title = "Public Policy Literacy: Incentives & Unintended Effects",
            summaryIntro = "Evaluate public rules and workplace policies by the real incentives they create—not just their stated intentions.",
            conceptSections = listOf(
                ConceptSection(
                    heading = "Good Intentions vs. Actual Incentives",
                    body = "Every rule reshapes incentives—changing what pays off and what becomes costly. Policies built purely around admirable goals without mapping how people adapt frequently backfire."
                ),
                ConceptSection(
                    heading = "Thinking in Second-Order Effects",
                    body = "First-order effects are immediate and obvious; second-order effects emerge as citizens, businesses, or teams adjust behavior around the new constraint.",
                    practicalExample = "Rewarding support teams solely by ticket count closes tickets faster—but often encourages splitting one real issue into three quick fragments."
                ),
                ConceptSection(
                    heading = "Pilots, Side-Effect Metrics, and Iteration",
                    body = "Effective policy design tests changes via small pilots, tracks balancing side-effect metrics alongside headline targets, and builds in clear review checkpoints."
                )
            ),
            keyTakeaways = listOf(
                "Judge rules by the behaviors they incentivize, not merely by stated intent.",
                "Ask 'after people adapt, what second-order consequences follow?'.",
                "Small pilots and balancing metrics catch unintended harm early."
            ),
            references = listOf(
                LearningReference(
                    title = "American Government 3e — Understanding Public Policy",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/american-government-3e/pages/16-1-what-is-public-policy"
                ),
                LearningReference(
                    title = "Principles of Economics 3e — How Incentives Matter",
                    source = "OpenStax",
                    license = "CC BY 4.0",
                    url = "https://openstax.org/books/principles-economics-3e/pages/1-1-what-is-economics-and-why-is-it-important"
                )
            ),
            reflectionPrompt = "Recall a rule at work, school, or in public life meant to help, that accidentally encouraged gaming or side effects—why did that happen?"
        )
    )

    private val quizQuestions = listOf(
        // st_01 ID
        QuizQuestionEntity(
            id = "st_01_id_q1",
            lessonId = "st_01",
            languageCode = "id",
            orderIndex = 1,
            questionText = "Apa yang dimaksud dengan variabel pengganggu (confounding variable)?",
            options = listOf(
                "Variabel ketiga yang memengaruhi kedua hal yang tampak berkorelasi",
                "Kesalahan pengetikan pada tabel laporan",
                "Jumlah responden yang menjawab lengkap",
                "Nama penulis utama dalam jurnal ilmiah"
            ),
            correctOptionIndex = 0,
            explanationText = "Variabel pengganggu dapat membuat dua hal tampak berhubungan sebab-akibat padahal keduanya dipicu faktor ketiga."
        ),
        QuizQuestionEntity(
            id = "st_01_id_q2",
            lessonId = "st_01",
            languageCode = "id",
            orderIndex = 2,
            questionText = "Mengapa pengacakan (randomization) ke kelompok perlakuan dan kontrol sangat penting dalam eksperimen?",
            options = listOf(
                "Agar kelompok pembanding memiliki karakteristik awal yang seimbang",
                "Agar peneliti bebas memilih peserta yang paling sehat saja",
                "Agar ukuran sampel tidak perlu dicatat",
                "Agar eksperimen selalu selesai dalam satu hari"
            ),
            correctOptionIndex = 0,
            explanationText = "Pengacakan membantu memastikan perbedaan hasil berasal dari perlakuan, bukan bias seleksi peserta."
        ),
        QuizQuestionEntity(
            id = "st_01_id_q3",
            lessonId = "st_01",
            languageCode = "id",
            orderIndex = 3,
            questionText = "Sikap kritis yang tepat ketika melihat hasil studi berjumlah sampel sangat kecil (misal 10 orang) adalah...",
            options = listOf(
                "Langsung menyatakannya sebagai hukum pasti untuk jutaan orang",
                "Memandangnya sebagai indikasi awal yang tetap memerlukan replikasi sampel lebih besar",
                "Menolak semua penelitian sains tanpa memeriksa metodenya",
                "Mengabaikan kelompok pembanding"
            ),
            correctOptionIndex = 1,
            explanationText = "Sampel kecil rentan terhadap kebetulan statistik dan memerlukan replikasi lebih luas."
        ),

        // st_01 EN
        QuizQuestionEntity(
            id = "st_01_en_q1",
            lessonId = "st_01",
            languageCode = "en",
            orderIndex = 1,
            questionText = "What is a confounding variable?",
            options = listOf(
                "An underlying third factor influencing both correlated variables",
                "A formatting typo inside a spreadsheet",
                "The sample size of a control group",
                "The lead author's institution"
            ),
            correctOptionIndex = 0,
            explanationText = "Confounders create misleading correlations between two factors that do not cause one another."
        ),
        QuizQuestionEntity(
            id = "st_01_en_q2",
            lessonId = "st_01",
            languageCode = "en",
            orderIndex = 2,
            questionText = "Why do researchers use random assignment between treatment and control groups?",
            options = listOf(
                "To balance pre-existing differences so outcome gaps reflect the tested intervention",
                "To ensure only enthusiastic participants enter the treatment group",
                "To avoid measuring sample size",
                "To skip peer review"
            ),
            correctOptionIndex = 0,
            explanationText = "Randomization reduces selection bias across comparison groups."
        ),
        QuizQuestionEntity(
            id = "st_01_en_q3",
            lessonId = "st_01",
            languageCode = "en",
            orderIndex = 3,
            questionText = "How should a reader interpret an encouraging study with only 10 participants?",
            options = listOf(
                "As universal proof applicable to every population immediately",
                "As an early exploratory signal that still needs larger replication",
                "As proof that statistics never work",
                "Without checking whether a control group existed"
            ),
            correctOptionIndex = 1,
            explanationText = "Small pilots generate hypotheses but carry higher random variance."
        ),

        // st_02 ID
        QuizQuestionEntity(
            id = "st_02_id_q1",
            lessonId = "st_02",
            languageCode = "id",
            orderIndex = 1,
            questionText = "Secara mendasar, bagaimana model bahasa besar (LLM) menghasilkan teks jawaban?",
            options = listOf(
                "Mengambil seluruh jawaban dari satu buku resmi yang selalu benar",
                "Memprediksi urutan token berikutnya yang paling mungkin secara statistik sesuai konteks",
                "Menghubungi ahli manusia secara langsung di balik layar",
                "Melakukan eksperimen laboratorium sebelum menjawab"
            ),
            correctOptionIndex = 1,
            explanationText = "LLM bekerja dengan prediksi probabilistik urutan kata/token, bukan pemeriksaan fakta bawaan."
        ),
        QuizQuestionEntity(
            id = "st_02_id_q2",
            lessonId = "st_02",
            languageCode = "id",
            orderIndex = 2,
            questionText = "Mengapa 'halusinasi AI' sering sulit disadari oleh pengguna awam?",
            options = listOf(
                "Karena AI selalu memberi tanda peringatan merah setiap kali menebak",
                "Karena jawaban keliru sering disampaikan dengan tata bahasa yang sangat fasih dan meyakinkan",
                "Karena halusinasi hanya terjadi pada angka ganjil",
                "Karena AI hanya mengarang jika diminta dalam bahasa asing"
            ),
            correctOptionIndex = 1,
            explanationText = "Kefasihan gaya bahasa sering menipu pembaca seolah-olah fakta dan rujukannya juga akurat."
        ),
        QuizQuestionEntity(
            id = "st_02_id_q3",
            lessonId = "st_02",
            languageCode = "id",
            orderIndex = 3,
            questionText = "Penggunaan AI Companion yang paling bertanggung jawab dalam belajar adalah...",
            options = listOf(
                "Menyalin kutipan hukum atau medis dari AI tanpa mengecek sumber aslinya",
                "Memakainya sebagai bantuan opsional untuk diskusi/latihan sambil memverifikasi fakta penting ke sumber primer",
                "Menggantikan seluruh materi belajar offline dengan jawaban AI",
                "Menganggap semua tautan yang dibuat AI pasti aktif"
            ),
            correctOptionIndex = 1,
            explanationText = "AI dapat memperkaya sudut pandang atau latihan, tetapi verifikasi faktual tetap menjadi tanggung jawab manusia."
        ),

        // st_02 EN
        QuizQuestionEntity(
            id = "st_02_en_q1",
            lessonId = "st_02",
            languageCode = "en",
            orderIndex = 1,
            questionText = "At their core, how do Large Language Models generate responses?",
            options = listOf(
                "By querying a single verified encyclopedia entry per question",
                "By predicting statistically likely next tokens given training patterns and context",
                "By asking live human experts in real time",
                "By running physical lab experiments"
            ),
            correctOptionIndex = 1,
            explanationText = "LLMs optimize probabilistic token continuation rather than innate factual verification."
        ),
        QuizQuestionEntity(
            id = "st_02_en_q2",
            lessonId = "st_02",
            languageCode = "en",
            orderIndex = 2,
            questionText = "Why are AI hallucinations easy to miss at first glance?",
            options = listOf(
                "Models highlight every guessed fact in red",
                "Fabricated facts are phrased with the same confident, fluent prose as true ones",
                "Hallucinations only happen in mathematics",
                "Models never invent citations"
            ),
            correctOptionIndex = 1,
            explanationText = "Fluency creates an illusion of authority even when citations or facts are invented."
        ),
        QuizQuestionEntity(
            id = "st_02_en_q3",
            lessonId = "st_02",
            languageCode = "en",
            orderIndex = 3,
            questionText = "What is the healthiest role for an optional AI learning companion?",
            options = listOf(
                "Using unverified AI legal or medical citations verbatim",
                "Using it for alternative explanations or practice while checking critical facts against primary sources",
                "Replacing all offline curated materials",
                "Assuming every AI-generated URL exists"
            ),
            correctOptionIndex = 1,
            explanationText = "AI aids exploration best when paired with independent primary-source checks."
        ),

        // wc_01 ID
        QuizQuestionEntity(
            id = "wc_01_id_q1",
            lessonId = "wc_01",
            languageCode = "id",
            orderIndex = 1,
            questionText = "Apa inti dilema pada 'Tragedi Kepemilikan Bersama' (Tragedy of the Commons)?",
            options = listOf(
                "Setiap pengguna meraih manfaat penuh dari pemanfaatan berlebih, sedangkan biaya kerusakannya ditanggung bersama",
                "Sumber daya bersama selalu lebih cepat pulih tanpa aturan apa pun",
                "Tidak ada yang mau memakai fasilitas umum gratis",
                "Semua warga otomatis menyepakati kuota sejak hari pertama"
            ),
            correctOptionIndex = 0,
            explanationText = "Ketidakseimbangan antara keuntungan pribadi langsung dan kerugian kolektif jangka panjang mendorong eksploitasi berlebih."
        ),
        QuizQuestionEntity(
            id = "wc_01_id_q2",
            lessonId = "wc_01",
            languageCode = "id",
            orderIndex = 2,
            questionText = "Temuan penting Elinor Ostrom tentang pengelolaan sumber daya bersama menunjukkan bahwa...",
            options = listOf(
                "Hanya privatisasi total yang bisa mencegah kerusakan lingkungan",
                "Komunitas lokal dapat mengelola sumber daya bersama secara lestari dengan aturan jelas dan partisipatif",
                "Sanksi pelanggaran harus selalu langsung hukuman maksimal",
                "Aturan dari jauh tanpa masukan warga selalu paling efektif"
            ),
            correctOptionIndex = 1,
            explanationText = "Ostrom membuktikan tata kelola lokal dengan batas jelas, pemantauan, dan sanksi bertahap mampu bertahan jangka panjang."
        ),
        QuizQuestionEntity(
            id = "wc_01_id_q3",
            lessonId = "wc_01",
            languageCode = "id",
            orderIndex = 3,
            questionText = "Mengapa sanksi bertahap (graduated sanctions) lebih efektif daripada hukuman ekstrem tunggal pada komunitas?",
            options = listOf(
                "Karena memberi peringatan proporsional bagi pelanggaran kecil tanpa langsung memutus kohesi sosial",
                "Karena sanksi bertahap berarti tidak ada aturan sama sekali",
                "Karena hanya berlaku untuk tamu dari luar kota",
                "Karena tidak memerlukan pemantauan apa pun"
            ),
            correctOptionIndex = 0,
            explanationText = "Sanksi bertahap menjaga keadilan sekaligus memberi kesempatan perbaikan bagi anggota yang khilaf."
        ),

        // wc_01 EN
        QuizQuestionEntity(
            id = "wc_01_en_q1",
            lessonId = "wc_01",
            languageCode = "en",
            orderIndex = 1,
            questionText = "What drives the 'Tragedy of the Commons' dilemma?",
            options = listOf(
                "Individuals capture full short-term gains from overuse while depletion costs spread across everyone",
                "Shared resources replenish faster when unregulated",
                "Nobody ever uses free public spaces",
                "Communities automatically enforce quotas with zero agreements"
            ),
            correctOptionIndex = 0,
            explanationText = "Concentrated private gain paired with diffused collective cost leads to overuse."
        ),
        QuizQuestionEntity(
            id = "wc_01_en_q2",
            lessonId = "wc_01",
            languageCode = "en",
            orderIndex = 2,
            questionText = "What did Elinor Ostrom's empirical research establish about shared resources?",
            options = listOf(
                "Only total privatization prevents collapse",
                "Local communities can govern commons sustainably through clear, participatory rules",
                "Every violation requires maximum immediate punishment",
                "Distant rules without local input always outperform local stewardship"
            ),
            correctOptionIndex = 1,
            explanationText = "Ostrom showed communities govern shared resources effectively with clear boundaries, monitoring, and graduated accountability."
        ),
        QuizQuestionEntity(
            id = "wc_01_en_q3",
            lessonId = "wc_01",
            languageCode = "en",
            orderIndex = 3,
            questionText = "Why do graduated sanctions support long-term community stewardship?",
            options = listOf(
                "They keep accountability proportional to the infraction without tearing apart trust",
                "They eliminate all boundaries",
                "They apply only once every decade",
                "They remove peer monitoring"
            ),
            correctOptionIndex = 0,
            explanationText = "Proportional consequences correct mistakes fairly while preserving cooperation."
        ),

        // wc_02 ID
        QuizQuestionEntity(
            id = "wc_02_id_q1",
            lessonId = "wc_02",
            languageCode = "id",
            orderIndex = 1,
            questionText = "Apa yang dimaksud dengan 'efek tingkat kedua' (second-order effect) dalam kebijakan?",
            options = listOf(
                "Reaksi lanjutan ketika masyarakat atau organisasi menyesuaikan perilaku terhadap aturan baru",
                "Judul resmi peraturan yang diumumkan pemerintah",
                "Biaya cetak dokumen kebijakan",
                "Jumlah tanda tangan pada naskah aturan"
            ),
            correctOptionIndex = 0,
            explanationText = "Kebijakan mengubah insentif sehingga respons adaptif sering memunculkan dampak lanjutan yang tidak langsung terlihat."
        ),
        QuizQuestionEntity(
            id = "wc_02_id_q2",
            lessonId = "wc_02",
            languageCode = "id",
            orderIndex = 2,
            questionText = "Jika sebuah tim hanya dinilai berdasarkan 'jumlah tiket layanan yang ditutup per hari', risiko tak terduga apa yang mungkin muncul?",
            options = listOf(
                "Masalah rumit bisa dipecah-pecah atau ditutup terburu-buru tanpa benar-benar selesai",
                "Seluruh anggota tim akan berhenti memakai komputer",
                "Jumlah masalah pelanggan otomatis turun menjadi nol",
                "Kualitas dokumentasi selalu meningkat drastis"
            ),
            correctOptionIndex = 0,
            explanationText = "Ketika satu angka dijadikan satu-satunya target insentif, orang cenderung mengoptimalkan angka itu mengorbankan kualitas substansi."
        ),
        QuizQuestionEntity(
            id = "wc_02_id_q3",
            lessonId = "wc_02",
            languageCode = "id",
            orderIndex = 3,
            questionText = "Mengapa uji coba skala kecil dan metrik penyeimbang dianjurkan sebelum menerapkan kebijakan secara luas?",
            options = listOf(
                "Untuk mendeteksi dampak tak terduga dan celah insentif sebelum biaya kesalahan membesar",
                "Agar kebijakan tidak pernah dievaluasi setelah berlaku",
                "Untuk menyembunyikan aturan dari publik",
                "Agar tidak perlu memikirkan tujuan utama kebijakan"
            ),
            correctOptionIndex = 0,
            explanationText = "Pilot terbatas dan metrik penyeimbang memungkinkan perbaikan berbasis bukti nyata."
        ),

        // wc_02 EN
        QuizQuestionEntity(
            id = "wc_02_en_q1",
            lessonId = "wc_02",
            languageCode = "en",
            orderIndex = 1,
            questionText = "What are 'second-order effects' when analyzing a policy?",
            options = listOf(
                "Follow-on outcomes triggered as people adapt their behavior to the new rule",
                "The formal press headline announcing the policy",
                "Document printing expenses",
                "The number of pages in a regulation"
            ),
            correctOptionIndex = 0,
            explanationText = "Rules shift incentives, causing behavioral adaptations beyond the immediate first-order target."
        ),
        QuizQuestionEntity(
            id = "wc_02_en_q2",
            lessonId = "wc_02",
            languageCode = "en",
            orderIndex = 2,
            questionText = "If an organization rewards staff strictly by 'tickets closed per day', what unintended effect often follows?",
            options = listOf(
                "Complex issues may be rushed or split superficially to inflate ticket counts",
                "Every customer issue disappears permanently",
                "Documentation depth automatically doubles",
                "Staff stop using ticketing software"
            ),
            correctOptionIndex = 0,
            explanationText = "Narrow single-metric incentives invite gaming at the expense of real resolution quality."
        ),
        QuizQuestionEntity(
            id = "wc_02_en_q3",
            lessonId = "wc_02",
            languageCode = "en",
            orderIndex = 3,
            questionText = "Why do small pilots and balancing metrics improve policy rollouts?",
            options = listOf(
                "They surface unintended adaptations early while correction costs are still low",
                "They eliminate future policy reviews",
                "They hide rules from affected stakeholders",
                "They replace clear objectives"
            ),
            correctOptionIndex = 0,
            explanationText = "Testing small and watching side effects prevents costly large-scale backfires."
        )
    )

    private val decisionScenarios = listOf(
        // st_01 ID & EN
        DecisionScenarioEntity(
            id = "st_01_id_dec",
            lessonId = "st_01",
            languageCode = "id",
            title = "Berita Viral: 'Kebiasaan X Meningkatkan Produktivitas 40%'",
            contextPrompt = "Sebuah artikel populer mengutip survei online 200 orang sukarelawan yang menunjukkan bahwa pengguna alat kerja mahal memiliki gaji lebih tinggi 40%, lalu menyimpulkan alat tersebut menyebabkan kenaikan gaji.",
            reflectionQuestion = "Bagaimana Anda menilai kesimpulan artikel ini sebelum ikut membeli atau merekomendasikannya?",
            options = listOf(
                DecisionOption(
                    id = "st_01_opt_check_confounder",
                    label = "Tahan kesimpulan sebab-akibat; periksa apakah penghasilan tinggi justru memampukan orang membeli alat itu",
                    rationaleAnalysis = "Anda mengidentifikasi potensi kausalitas terbalik dan variabel pengganggu (status penghasilan/bidang pekerjaan) sebelum percaya.",
                    likelyConsequences = "Menghindarkan Anda dari pembelian berbasis klaim statistik rapuh serta melatih ketelitian membaca data.",
                    alternativePerspective = "Alat yang tepat memang bisa memberi efisiensi tambahan pada pekerjaan tertentu—tetapi survei tanpa kelompok pembanding tidak cukup membuktikan besaran 40% itu.",
                    cognitiveBiases = listOf("Correlation-Causation Fallacy", "Selection Bias")
                ),
                DecisionOption(
                    id = "st_01_opt_trust_number",
                    label = "Terima kesimpulannya karena sudah mencantumkan angka persentase dan survei 200 orang",
                    rationaleAnalysis = "Angka spesifik dan kata 'survei' memberi kesan ilmiah yang langsung meyakinkan.",
                    likelyConsequences = "Mudah terdorong mengambil keputusan atau membagikan kesimpulan yang sebenarnya belum teruji kausalitasnya.",
                    alternativePerspective = "Survei korelasional bisa memberi petunjuk tren, namun tetap memerlukan bukti kontrol sebelum disebut penyebab.",
                    cognitiveBiases = listOf("Quantification Bias", "Authority Bias")
                ),
                DecisionOption(
                    id = "st_01_opt_dismiss_all",
                    label = "Anggap semua data survei sama sekali tidak berguna dalam pengambilan keputusan",
                    rationaleAnalysis = "Anda memilih menolak seluruh bukti statistik agar tidak pernah tertipu klaim pemasaran.",
                    likelyConsequences = "Terhindar dari klaim lemah, namun berisiko mengabaikan data observasi yang sah ketika memang belum memungkinkan eksperimen acak.",
                    alternativePerspective = "Data observasi tetap bernilai sebagai petunjuk awal selama kita jujur membedakan korelasi dari bukti sebab-akibat.",
                    cognitiveBiases = listOf("Cynicism Bias", "Black-and-White Thinking")
                )
            )
        ),
        DecisionScenarioEntity(
            id = "st_01_en_dec",
            lessonId = "st_01",
            languageCode = "en",
            title = "Viral Headline: 'Tool X Boosts Income by 40%'",
            contextPrompt = "A popular blog surveys 200 voluntary subscribers and finds owners of an expensive productivity tool earn 40% more, concluding the tool causes higher income.",
            reflectionQuestion = "How do you evaluate this claim before buying or recommending it?",
            options = listOf(
                DecisionOption(
                    id = "st_01_opt_check_confounder",
                    label = "Question causation: check whether higher earners simply afford the tool or work in higher-paying fields",
                    rationaleAnalysis = "You spot potential reverse causation and selection confounders before accepting the headline.",
                    likelyConsequences = "Protects your budget from weak causal marketing while sharpening evidence literacy.",
                    alternativePerspective = "Great tools can still aid efficiency—this survey simply lacks a proper control comparison to prove a 40% causal gain.",
                    cognitiveBiases = listOf("Correlation-Causation Fallacy", "Selection Bias")
                ),
                DecisionOption(
                    id = "st_01_opt_trust_number",
                    label = "Accept the claim because it cites an exact percentage and 200 survey respondents",
                    rationaleAnalysis = "Specific numbers create an immediate impression of scientific precision.",
                    likelyConsequences = "Increases risk of acting on marketing correlation disguised as causal proof.",
                    alternativePerspective = "Surveys reveal associations worth exploring, yet association alone is not causal proof.",
                    cognitiveBiases = listOf("Quantification Bias", "Authority Bias")
                ),
                DecisionOption(
                    id = "st_01_opt_dismiss_all",
                    label = "Dismiss all survey statistics as useless across every topic",
                    rationaleAnalysis = "Rejecting observational data outright feels like safe armor against hype.",
                    likelyConsequences = "Avoids weak claims while potentially discarding helpful observational patterns where controlled trials are impractical.",
                    alternativePerspective = "Observational data remains useful for framing hypotheses as long as we avoid overstating causation.",
                    cognitiveBiases = listOf("Cynicism Bias", "Black-and-White Thinking")
                )
            )
        ),

        // st_02 ID & EN
        DecisionScenarioEntity(
            id = "st_02_id_dec",
            lessonId = "st_02",
            languageCode = "id",
            title = "Rujukan Cepat dari Asisten AI untuk Presentasi",
            contextPrompt = "Anda memakai AI untuk membantu menyusun kerangka presentasi besok pagi. AI memberikan dua kutipan statistik lengkap dengan nama penulis dan tahun terbit yang tampak sangat cocok mendukung argumen Anda.",
            reflectionQuestion = "Apa langkah terbaik sebelum memasukkan kutipan tersebut ke materi presentasi resmi?",
            options = listOf(
                DecisionOption(
                    id = "st_02_opt_verify_primary",
                    label = "Verifikasi kedua kutipan ke makalah aslinya; jika tidak ditemukan, hapus dan ganti dengan sumber yang terverifikasi",
                    rationaleAnalysis = "Anda memahami risiko halusinasi kutipan pada LLM dan memprioritaskan akurasi di atas kecepatan instan.",
                    likelyConsequences = "Menambah waktu cek 5–10 menit, namun menjaga kredibilitas Anda jika audiens menanyakan sumber data.",
                    alternativePerspective = "Jika waktu benar-benar sempit dan sumber asli belum terverifikasi, lebih jujur menyampaikan konsepnya tanpa menempelkan angka atau nama kutipan palsu.",
                    cognitiveBiases = listOf("Automation Bias", "Confirmation Bias")
                ),
                DecisionOption(
                    id = "st_02_opt_keep_as_is",
                    label = "Langsung pakai karena nama penulis dan tahunnya terlihat sangat spesifik dan logis",
                    rationaleAnalysis = "Detail yang rapi membuat Anda yakin model mengambilnya dari arsip terpercaya.",
                    likelyConsequences = "Presentasi selesai cepat, tetapi berisiko besar membawa rujukan fiktif yang dapat merusak kepercayaan audiens.",
                    alternativePerspective = "Justru detail spesifik seperti tahun dan halaman adalah bagian yang paling sering tercampur atau dikarang oleh model bahasa.",
                    cognitiveBiases = listOf("Automation Bias", "Fluency Heuristic")
                ),
                DecisionOption(
                    id = "st_02_opt_ban_ai",
                    label = "Berhenti memakai AI sama sekali bahkan untuk brainstorming struktur",
                    rationaleAnalysis = "Anda memilih menghindari risiko kesalahan AI dengan menolak seluruh fungsinya.",
                    likelyConsequences = "Zero risiko halusinasi, namun melewatkan manfaat legal seperti menyusun pertanyaan latihan atau menantang alur presentasi Anda.",
                    alternativePerspective = "Dengan batas yang tepat—AI untuk struktur/pertanyaan, manusia untuk verifikasi fakta—risiko dapat ditekan tanpa kehilangan manfaatnya.",
                    cognitiveBiases = listOf("Zero-Risk Bias", "Overcorrection")
                )
            )
        ),
        DecisionScenarioEntity(
            id = "st_02_en_dec",
            lessonId = "st_02",
            languageCode = "en",
            title = "Polished AI Citations Before a Morning Talk",
            contextPrompt = "An optional AI assistant helps outline your presentation for tomorrow morning and includes two crisp academic statistics complete with author names and years that fit your argument cleanly.",
            reflectionQuestion = "What is your best step before putting those citations on your slides?",
            options = listOf(
                DecisionOption(
                    id = "st_02_opt_verify_primary",
                    label = "Verify both citations in the original papers; drop or replace any claim you cannot confirm",
                    rationaleAnalysis = "You account for LLM citation fabrication and prioritize accuracy over convenience.",
                    likelyConsequences = "Takes 5–10 extra minutes while protecting your credibility during Q&A.",
                    alternativePerspective = "If you lack time or connectivity to verify a specific quote, state the general principle transparently without attaching unverified statistics.",
                    cognitiveBiases = listOf("Automation Bias", "Confirmation Bias")
                ),
                DecisionOption(
                    id = "st_02_opt_keep_as_is",
                    label = "Use them directly because the author names and years look highly specific",
                    rationaleAnalysis = "Specific formatting triggers trust that the citation must be genuine.",
                    likelyConsequences = "Saves minutes tonight while risking fabricated references on public slides.",
                    alternativePerspective = "Specific years and author pairings are among the most common hallucination failure points in LLMs.",
                    cognitiveBiases = listOf("Automation Bias", "Fluency Heuristic")
                ),
                DecisionOption(
                    id = "st_02_opt_ban_ai",
                    label = "Reject AI completely even for brainstorming structure or practice questions",
                    rationaleAnalysis = "Avoiding the tool entirely guarantees zero AI hallucination risk.",
                    likelyConsequences = "Eliminates fabrication risk while giving up useful brainstorming and structural feedback.",
                    alternativePerspective = "Clear division of labor—AI for ideation, humans for fact verification—captures upside safely.",
                    cognitiveBiases = listOf("Zero-Risk Bias", "Overcorrection")
                )
            )
        ),

        // wc_01 ID & EN
        DecisionScenarioEntity(
            id = "wc_01_id_dec",
            lessonId = "wc_01",
            languageCode = "id",
            title = "Ruang Belajar Bersama di Lingkungan Mulai Penuh & Bising",
            contextPrompt = "Ruang baca gratis di komunitas Anda semakin sering penuh barang pribadi yang ditinggalkan seharian sebagai 'penanda kursi' dan beberapa pengunjung memutar audio tanpa earphone.",
            reflectionQuestion = "Pendekatan tata kelola mana yang paling berkelanjutan untuk menjaga kenyamanan ruang bersama ini?",
            options = listOf(
                DecisionOption(
                    id = "wc_01_opt_ostrom_norms",
                    label = "Ajak pengguna rutin merumuskan 3 aturan jelas bersama + papan pengingat ramah & mekanisme teguran bertahap",
                    rationaleAnalysis = "Anda menerapkan prinsip Ostrom: aturan dibuat bersama pengguna, batas jelas, dan akuntabilitas proporsional.",
                    likelyConsequences = "Meningkatkan rasa memiliki sehingga aturan ditaati sukarela tanpa membutuhkan penjaga penuh waktu.",
                    alternativePerspective = "Tetap diperlukan satu penanggung jawab bergilir atau kontak pengelola untuk menangani pelanggaran berulang yang membandel.",
                    cognitiveBiases = listOf("Bystander Effect", "Authority Dependence")
                ),
                DecisionOption(
                    id = "wc_01_opt_lock_paid",
                    label = "Tutup akses gratis dan ubah menjadi ruang berbayar ketat dengan denda besar seketika",
                    rationaleAnalysis = "Anda mengasumsikan hanya biaya masuk dan hukuman keras yang bisa menertibkan ruang publik.",
                    likelyConsequences = "Kebisingan cepat turun, namun menyingkirkan warga berpenghasilan rendah yang paling membutuhkan akses belajar gratis.",
                    alternativePerspective = "Iuran sukarela atau sistem reservasi sederhana tanpa tarif komersial bisa menertibkan kapasitas tanpa menutup akses.",
                    cognitiveBiases = listOf("Binary Thinking", "Punitive Bias")
                ),
                DecisionOption(
                    id = "wc_01_opt_do_nothing",
                    label = "Biarkan saja karena ruang gratis memang wajar berantakan",
                    rationaleAnalysis = "Anda menghindari usaha koordinasi karena menganggap perubahan sulit terjadi.",
                    likelyConsequences = "Pengguna yang tertib perlahan meninggalkan ruang tersebut sehingga kondisi makin memburuk.",
                    alternativePerspective = "Intervensi kecil yang disepakati pengguna sering cukup membalikkan tren tanpa konflik besar.",
                    cognitiveBiases = listOf("Learned Helplessness", "Status Quo Bias")
                )
            )
        ),
        DecisionScenarioEntity(
            id = "wc_01_en_dec",
            lessonId = "wc_01",
            languageCode = "en",
            title = "Overcrowding and Noise in a Free Community Study Room",
            contextPrompt = "A free neighborhood study room increasingly suffers from unattended bags reserving empty seats for hours and visitors playing audio without headphones.",
            reflectionQuestion = "Which governance approach best restores fairness without shutting people out?",
            options = listOf(
                DecisionOption(
                    id = "wc_01_opt_ostrom_norms",
                    label = "Co-create three clear norms with regular users, post visible reminders, and use gentle graduated nudges",
                    rationaleAnalysis = "You apply Ostrom's commons principles: participatory rules, clear boundaries, and proportional accountability.",
                    likelyConsequences = "Builds shared ownership and voluntary compliance without needing full-time security guards.",
                    alternativePerspective = "Having a rotating volunteer coordinator still helps resolve rare persistent conflicts.",
                    cognitiveBiases = listOf("Bystander Effect", "Authority Dependence")
                ),
                DecisionOption(
                    id = "wc_01_opt_lock_paid",
                    label = "End free access and convert it into a paid room with steep instant fines",
                    rationaleAnalysis = "You assume only price barriers and harsh penalties enforce order.",
                    likelyConsequences = "Reduces crowding quickly while excluding lower-income learners who rely on open community space.",
                    alternativePerspective = "Simple time-limited seat markers or free sign-in slots manage capacity without paywalls.",
                    cognitiveBiases = listOf("Binary Thinking", "Punitive Bias")
                ),
                DecisionOption(
                    id = "wc_01_opt_do_nothing",
                    label = "Do nothing because free shared spaces inevitably deteriorate",
                    rationaleAnalysis = "You assume collective action will fail before trying.",
                    likelyConsequences = "Considerate learners drift away, accelerating decline.",
                    alternativePerspective = "Small shared norms often reverse commons erosion surprisingly fast.",
                    cognitiveBiases = listOf("Learned Helplessness", "Status Quo Bias")
                )
            )
        ),

        // wc_02 ID & EN
        DecisionScenarioEntity(
            id = "wc_02_id_dec",
            lessonId = "wc_02",
            languageCode = "id",
            title = "Mengusulkan Aturan Pengurangan Sampah Plastik di Komunitas",
            contextPrompt = "Anda memimpin panitia acara komunitas yang ingin mengurangi sampah botol plastik sekali pakai. Satu usulan adalah langsung melarang membawa botol apa pun dari luar tanpa menyediakan stasiun isi ulang air.",
            reflectionQuestion = "Bagaimana Anda memetakan dampak tingkat kedua sebelum menetapkan aturan acara?",
            options = listOf(
                DecisionOption(
                    id = "wc_02_opt_refill_incentive",
                    label = "Sediakan galon isi ulang air gratis + beri insentif membawa tumbler sebelum membatasi botol sekali pakai",
                    rationaleAnalysis = "Anda menyelaraskan aturan dengan alternatif praktis agar perilaku peserta berubah alami tanpa rasa terhukum.",
                    likelyConsequences = "Sampah plastik turun drastis dan peserta merasa nyaman karena akses air minum mudah.",
                    alternativePerspective = "Tetap siapkan rencana cadangan botol ramah daur ulang dalam jumlah terbatas untuk peserta yang lupa agar tidak dehidrasi di cuaca panas.",
                    cognitiveBiases = listOf("First-Order Thinking", "Availability Bias")
                ),
                DecisionOption(
                    id = "wc_02_opt_ban_only",
                    label = "Tetapkan larangan membawa botol dari luar tanpa titik isi ulang agar acara tampak tegas",
                    rationaleAnalysis = "Anda mengutamakan ketegasan aturan di atas kertas dengan harapan peserta otomatis patuh.",
                    likelyConsequences = "Peserta tetap haus lalu membeli minuman kemasan di luar area atau meninggalkan acara lebih cepat.",
                    alternativePerspective = "Larangan tanpa fasilitas pengganti memindahkan masalah ke luar gerbang alih-alih menyelesaikannya.",
                    cognitiveBiases = listOf("Good-Intentions Fallacy", "Tunnel Vision")
                ),
                DecisionOption(
                    id = "wc_02_opt_drop_goal",
                    label = "Batalkan target pengurangan plastik karena terlalu rumit memikirkan dampaknya",
                    rationaleAnalysis = "Kerumitan logistik membuat Anda memilih kembali ke kebiasaan lama yang paling mudah.",
                    likelyConsequences = "Persiapan panitia ringan, namun tumpukan sampah plastik sekali pakai tetap terulang.",
                    alternativePerspective = "Uji coba sederhana di satu titik acara sudah cukup memberi pembelajaran tanpa beban logistik besar.",
                    cognitiveBiases = listOf("Status Quo Bias", "Effort Aversion")
                )
            )
        ),
        DecisionScenarioEntity(
            id = "wc_02_en_dec",
            lessonId = "wc_02",
            languageCode = "en",
            title = "Designing a Plastic-Reduction Rule for a Local Event",
            contextPrompt = "You are organizing a community event and want to cut single-use plastic bottles. One proposal bans attendees from bringing any outside bottles without adding water refill stations.",
            reflectionQuestion = "How do you anticipate second-order effects before finalizing the policy?",
            options = listOf(
                DecisionOption(
                    id = "wc_02_opt_refill_incentive",
                    label = "Provide free water refill stations and encourage reusable tumblers before restricting disposables",
                    rationaleAnalysis = "You align the policy with practical infrastructure so sustainable behavior becomes the easiest path.",
                    likelyConsequences = "Single-use waste drops markedly while keeping attendees hydrated and supportive.",
                    alternativePerspective = "Keeping a modest backup of recyclable cups prevents dehydration for visitors who forget a bottle.",
                    cognitiveBiases = listOf("First-Order Thinking", "Availability Bias")
                ),
                DecisionOption(
                    id = "wc_02_opt_ban_only",
                    label = "Enforce a strict outside-bottle ban with no refill stations to signal strong commitment",
                    rationaleAnalysis = "You focus on visible rule strictness assuming behavior will comply cleanly.",
                    likelyConsequences = "Thirsty attendees either leave early or buy packaged drinks outside the gate—shifting waste instead of reducing it.",
                    alternativePerspective = "Restrictions without viable alternatives usually trigger evasion or backlash.",
                    cognitiveBiases = listOf("Good-Intentions Fallacy", "Tunnel Vision")
                ),
                DecisionOption(
                    id = "wc_02_opt_drop_goal",
                    label = "Drop plastic-reduction goals altogether because mapping side effects feels tedious",
                    rationaleAnalysis = "Logistics complexity pushes a retreat to familiar habits.",
                    likelyConsequences = "Easy setup today alongside the usual pile of single-use waste.",
                    alternativePerspective = "Piloting one refill hub tests feasibility without overwhelming organizers.",
                    cognitiveBiases = listOf("Status Quo Bias", "Effort Aversion")
                )
            )
        )
    )
}
