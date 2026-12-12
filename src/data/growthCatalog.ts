import type {
  AppLanguage,
  DailyGrowthMission,
  LessonSummary,
  MicroExperimentSpec,
  ThinkExerciseSpec,
  TopicComparisonSpec,
  VisualDiscoveryHighlight,
} from '../types/learning';

export function comparisonForLesson(
  lessonId: string,
  language: AppLanguage,
): TopicComparisonSpec | null {
  const id = language === 'id';
  switch (lessonId) {
    case 'di_01':
      return {
        title: id ? 'Pola Reaktif vs. Metode SIFT' : 'Reactive Habit vs. SIFT Check',
        instinctTitle: id ? 'Reaksi Impulsif' : 'Impulse Reaction',
        instinctPoint: id
          ? 'Membaca di satu halaman saja, terpancing judul emosional, lalu langsung meneruskan.'
          : 'Reading only one page, reacting to emotional framing, and forwarding fast.',
        intentionalTitle: id ? 'Pembacaan Lateral' : 'Lateral Verification',
        intentionalPoint: id
          ? 'Berhenti 30 detik, buka tab baru untuk cek reputasi sumber dan tanggal asli.'
          : 'Pause 30 seconds, open a new tab to verify source track record and original date.',
      };
    case 'di_02':
      return {
        title: id ? 'Jejak Pasif vs. Kebersihan Digital' : 'Passive Footprint vs. Digital Hygiene',
        instinctTitle: id ? 'Asal Klik Setuju' : 'Blind Consent',
        instinctPoint: id
          ? 'Pakai sandi yang sama di mana-mana dan izinkan semua pelacak tanpa sadar.'
          : 'Reusing one password everywhere and granting every permission automatically.',
        intentionalTitle: id ? 'Kontrol Sadar' : 'Deliberate Control',
        intentionalPoint: id
          ? 'Gunakan sandi unik + 2FA, audit izin aplikasi, dan batasi data yang tidak perlu.'
          : 'Unique passphrases + 2FA, regular permission audits, and minimal data sharing.',
      };
    case 'td_01':
      return {
        title: id ? 'Tebakan Kabur vs. Pohon Keputusan' : 'Fuzzy Guessing vs. Decision Tree',
        instinctTitle: id ? 'Terjebak Hasil Tunggal' : 'Single-Outcome Trap',
        instinctPoint: id
          ? 'Hanya membayangkan skenario terbaik atau paling menakutkan tanpa struktur.'
          : 'Fixating only on the best-case or worst-case scenario without mapping options.',
        intentionalTitle: id ? 'Pemetaan Cabang & Mitigasi' : 'Branching & Mitigation',
        intentionalPoint: id
          ? 'Petakan opsi, peluang, dampak terburuk yang bisa ditanggung, dan rencana cadangan.'
          : 'Map alternatives, realistic odds, survivable downside, and a clear fallback step.',
      };
    case 'td_02':
      return {
        title: id ? 'Bias Konfirmasi vs. Steelmanning' : 'Confirmation Bias vs. Steelmanning',
        instinctTitle: id ? 'Mencari Pembenaran' : 'Seeking Validation',
        instinctPoint: id
          ? 'Hanya membaca argumen yang menguatkan pendapat awal dan meremehkan kritik.'
          : 'Reading only what confirms your first hunch and dismissing weak counterarguments.',
        intentionalTitle: id ? 'Uji Versi Terkuat Lawan' : 'Steelman Counter-Check',
        intentionalPoint: id
          ? 'Rumuskan argumen lawan dalam versi paling masuk akal sebelum memutuskan.'
          : 'Articulate the strongest version of the opposing view before committing.',
      };
    case 'lp_01':
      return {
        title: id ? 'Mengandalkan Niat vs. Desain Kebiasaan' : 'Willpower Only vs. Habit Design',
        instinctTitle: id ? 'Menunggu Mood Sempurna' : 'Waiting for Motivation',
        instinctPoint: id
          ? 'Membuat target besar sekaligus lalu berhenti total saat satu hari terlewat.'
          : 'Setting oversized goals and quitting completely after missing a single day.',
        intentionalTitle: id ? 'Isyarat Kecil & Lingkungan' : 'Tiny Cues & Friction Design',
        intentionalPoint: id
          ? 'Mulai dengan versi 2 menit, kaitkan ke rutinitas yang ada, dan permudah langkah pertama.'
          : 'Shrink the start to 2 minutes, stack on an existing cue, and reduce friction.',
      };
    case 'lp_02':
      return {
        title: id ? 'Sibuk Terus vs. Manajemen Energi' : 'Always Busy vs. Energy Stewardship',
        instinctTitle: id ? 'Multitasking Tanpa Jeda' : 'Non-Stop Multitasking',
        instinctPoint: id
          ? 'Membalas pesan sambil bekerja berat sehingga fokus terpecah sepanjang hari.'
          : 'Context-switching constantly across notifications while trying to do deep work.',
        intentionalTitle: id ? 'Blok Fokus & Pemulihan' : 'Focus Blocks & Recovery',
        intentionalPoint: id
          ? 'Lindungi 1 blok fokus tanpa gangguan dan jadwalkan jeda pemulihan sadar.'
          : 'Protect one distraction-free block daily and schedule deliberate recovery breaks.',
      };
    case 'me_01':
      return {
        title: id ? 'Uang Mengalir Tak Terasa vs. Arus Kas Sadar' : 'Leaky Spending vs. Cashflow Clarity',
        instinctTitle: id ? 'Lupa Biaya Peluang' : 'Invisible Trade-offs',
        instinctPoint: id
          ? 'Menganggap pengeluaran kecil berulang tidak berpengaruh pada ruang napas finansial.'
          : 'Treating small recurring leaks as harmless without comparing opportunity cost.',
        intentionalTitle: id ? 'Prioritas & Dana Penyangga' : 'Priorities & Safety Buffer',
        intentionalPoint: id
          ? 'Pisahkan kebutuhan, cadangan darurat, dan pilihan gaya hidup dengan sadar.'
          : 'Separate essentials, emergency buffer, and intentional lifestyle choices.',
      };
    case 'me_02':
      return {
        title: id ? 'Jatuh Cinta pada Ide vs. Validasi Masalah' : 'Solution-First vs. Problem Validation',
        instinctTitle: id ? 'Bangun Produk Dulu' : 'Build First, Ask Later',
        instinctPoint: id
          ? 'Menghabiskan waktu dan biaya membuat fitur sebelum menguji apakah masalahnya nyata.'
          : 'Spending months building features before testing if real people feel the pain.',
        intentionalTitle: id ? 'Uji Hipotesis Terkecil' : 'Smallest Real-World Test',
        intentionalPoint: id
          ? 'Wawancarai calon pengguna dan uji minat nyata lewat eksperimen berbiaya nol.'
          : 'Talk to real users and test genuine willingness to act with a zero-cost experiment.',
      };
    case 'st_01':
      return {
        title: id ? 'Angka Mentah vs. Membaca Konteks Data' : 'Headline Numbers vs. Data Literacy',
        instinctTitle: id ? 'Korelasi = Sebab Akibat' : 'Correlation = Causation',
        instinctPoint: id
          ? 'Langsung menyimpulkan satu hal menyebabkan hal lain hanya karena grafiknya sejajar.'
          : 'Assuming A caused B simply because two lines moved together on a chart.',
        intentionalTitle: id ? 'Cek Pembanding & Perancu' : 'Check Baseline & Confounders',
        intentionalPoint: id
          ? 'Tanyakan ukuran sampel, faktor ketiga, dan apakah persentase menipu tanpa angka dasar.'
          : 'Inspect sample size, hidden third variables, and base rates before concluding.',
      };
    case 'st_02':
      return {
        title: id ? 'Percaya Buta pada AI vs. Verifikasi Manusia' : 'Blind AI Trust vs. Human-in-the-Loop',
        instinctTitle: id ? 'Terima Jawaban Sekali Jadi' : 'Copy-Paste First Output',
        instinctPoint: id
          ? 'Menganggap kalimat yang terdengar percaya diri pasti akurat secara faktual.'
          : 'Assuming fluent, confident wording guarantees factual accuracy.',
        intentionalTitle: id ? 'Alat Bantu + Cek Primer' : 'Co-Pilot + Primary Verification',
        intentionalPoint: id
          ? 'Gunakan AI untuk draf atau ide awal, lalu verifikasi fakta dan angka ke sumber asli.'
          : 'Use AI for brainstorming or structure, then verify facts and numbers directly.',
      };
    case 'wc_01':
      return {
        title: id ? 'Ego Jangka Pendek vs. Merawat Ruang Bersama' : 'Short-Term Extraction vs. Commons Care',
        instinctTitle: id ? 'Biar Orang Lain yang Jaga' : "Someone Else's Problem",
        instinctPoint: id
          ? 'Menganggap tindakan individu kecil tidak berdampak pada fasilitas dan komunitas.'
          : "Assuming individual habits don't affect shared spaces and trust.",
        intentionalTitle: id ? 'Norma & Kepemilikan Bersama' : 'Shared Stewardship Norms',
        intentionalPoint: id
          ? 'Bangun kesepakatan transparan, contoh nyata, dan rasa memiliki bersama.'
          : 'Build transparent norms, visible examples, and shared community accountability.',
      };
    case 'wc_02':
      return {
        title: id ? 'Slogan Hijau vs. Dampak Siklus Hidup' : 'Green Slogans vs. Lifecycle Impact',
        instinctTitle: id ? 'Simbolisme Permukaan' : 'Surface Symbolism',
        instinctPoint: id
          ? 'Memilih opsi bermerek ramah lingkungan tanpa melihat penggunaan ulang dan limbahnya.'
          : 'Choosing eco-labeled single-use items without checking durability or reuse.',
        intentionalTitle: id ? 'Kurangi & Pakai Ulang Nyata' : 'Reduce & Reuse Impact',
        intentionalPoint: id
          ? 'Utamakan mengurangi konsumsi berlebih dan memakai barang yang ada lebih lama.'
          : 'Prioritize reducing excess consumption and extending the life of what you already own.',
      };
    default:
      return null;
  }
}

export function microExperiments(language: AppLanguage): MicroExperimentSpec[] {
  const id = language === 'id';
  return [
    {
      id: 'exp_di_01',
      lessonId: 'di_01',
      categoryId: 'digital_intelligence',
      title: id ? 'Jeda 30 Detik Sebelum Meneruskan' : 'The 30-Second Verification Pause',
      context: id
        ? 'Latihan literasi informasi di kehidupan nyata hari ini.'
        : 'Practice calm media literacy in real conversations today.',
      actionSteps: id
        ? [
            'Pilih satu kabar viral, kutipan, atau grafik yang muncul di linimasa Anda hari ini.',
            'Buka tab baru dan cari siapa sumber atau lembaga pertamanya.',
            'Catat satu fakta pembanding sebelum membagikan atau mengomentarinya.',
          ]
        : [
            'Pick one surprising headline, quote, or chart from your feed today.',
            'Open a fresh search and identify the original institution or primary source.',
            'Note one verifying detail before sharing or commenting.',
          ],
      estimatedMinutes: 3,
      reflectionPrompt: id
        ? 'Apa yang berubah saat Anda mengecek sumber aslinya?'
        : 'What changed when you traced the original source?',
    },
    {
      id: 'exp_di_02',
      lessonId: 'di_02',
      categoryId: 'digital_intelligence',
      title: id ? 'Audit 3 Izin Aplikasi di Ponsel' : '3-Minute App Permission Audit',
      context: id
        ? 'Kurangi kebocoran data yang tidak perlu dalam hitungan menit.'
        : 'Trim unnecessary background data exposure in three minutes.',
      actionSteps: id
        ? [
            'Buka Pengaturan Aplikasi pada 3 aplikasi yang jarang Anda gunakan.',
            'Cabut izin lokasi, mikrofon, atau kontak yang tidak relevan dengan fungsinya.',
            'Pastikan akun utama Anda sudah memakai kata sandi unik atau 2FA.',
          ]
        : [
            'Inspect permissions on 3 apps you rarely open.',
            'Revoke location, mic, or contact access that the app does not genuinely need.',
            'Confirm your main email uses a unique passphrase or 2FA.',
          ],
      estimatedMinutes: 3,
      reflectionPrompt: id
        ? 'Izin apa yang paling mengejutkan saat Anda audit?'
        : 'Which permission surprised you most?',
    },
    {
      id: 'exp_td_01',
      lessonId: 'td_01',
      categoryId: 'thinking_decision_making',
      title: id ? 'Gambar Pohon Keputusan 2 Cabang' : 'Sketch a 2-Branch Decision Tree',
      context: id
        ? 'Ubah kebimbangan hari ini menjadi pilihan yang jernih.'
        : 'Turn one lingering hesitation today into clear trade-offs.',
      actionSteps: id
        ? [
            'Ambil 1 keputusan tertunda minggu ini (pekerjaan, waktu, atau komitmen).',
            'Tuliskan Opsi A dan Opsi B beserta risiko terburuk jika salah.',
            'Tentukan 1 langkah mitigasi jika skenario kurang ideal terjadi.',
          ]
        : [
            'Pick one pending decision this week (work, time, or personal commitment).',
            'Write Option A and Option B along with their realistic downside.',
            'Define one mitigation step if the downside occurs.',
          ],
      estimatedMinutes: 4,
      reflectionPrompt: id
        ? 'Cabang mana yang paling jelas setelah dituliskan?'
        : 'Which path became clearer once mapped?',
    },
    {
      id: 'exp_td_02',
      lessonId: 'td_02',
      categoryId: 'thinking_decision_making',
      title: id ? 'Latihan Steelman Sudut Pandang Lain' : 'Steelman an Opposing Viewpoint',
      context: id
        ? 'Melatih kelenturan berpikir di tengah perbedaan pendapat.'
        : 'Sharpen intellectual honesty in a real disagreement.',
      actionSteps: id
        ? [
            'Ingat satu topik atau keputusan kerja di mana orang lain tidak sepakat dengan Anda.',
            'Tuliskan 2 alasan terkuat mengapa sudut pandang mereka masuk akal dari posisi mereka.',
            'Temukan 1 titik temu atau informasi baru yang sebelumnya terlewat.',
          ]
        : [
            'Recall one topic or decision where someone disagrees with you.',
            'Write 2 strongest reasons their stance makes sense from their constraints.',
            'Identify one blind spot or shared goal you had overlooked.',
          ],
      estimatedMinutes: 4,
      reflectionPrompt: id
        ? 'Asumsi pribadi apa yang teruji dari latihan ini?'
        : 'Which assumption of yours got tested?',
    },
    {
      id: 'exp_lp_01',
      lessonId: 'lp_01',
      categoryId: 'life_personal_development',
      title: id ? 'Eksperimen Kebiasaan 2 Menit' : 'The 2-Minute Friction Reset',
      context: id
        ? 'Bawa niat baik menjadi aksi kecil yang benar-benar terjadi hari ini.'
        : 'Turn an intention into an immediate 2-minute physical action.',
      actionSteps: id
        ? [
            'Pilih 1 kebiasaan baik yang sering tertunda (membaca, peregangan, mencatat).',
            'Perkecil targetnya menjadi versi 2 menit tepat setelah rutinitas harian (mis. setelah minum air).',
            'Lakukan versi 2 menitnya hari ini juga dan siapkan lingkungan untuk besok.',
          ]
        : [
            'Choose one good habit you keep postponing (reading, stretching, journaling).',
            'Shrink it to a 2-minute version anchored to an existing cue (e.g. after coffee/water).',
            "Complete those 2 minutes today and stage tomorrow's cue.",
          ],
      estimatedMinutes: 2,
      reflectionPrompt: id
        ? 'Seberapa mudah memulai saat batasnya hanya 2 menit?'
        : 'How easy was starting when capped at 2 minutes?',
    },
    {
      id: 'exp_lp_02',
      lessonId: 'lp_02',
      categoryId: 'life_personal_development',
      title: id ? 'Satu Blok Fokus 15 Menit Tanpa Notifikasi' : '15-Minute Single-Task Focus Block',
      context: id
        ? 'Rasakan bedanya bekerja tanpa berpindah tab terus-menerus.'
        : 'Experience unbroken attention without context-switching.',
      actionSteps: id
        ? [
            'Pilih 1 tugas bermakna yang sering tertunda.',
            'Aktifkan mode senyap atau jauhkan notifikasi selama 15 menit.',
            'Akhiri dengan 2 menit jeda napas/berdiri tanpa menatap layar.',
          ]
        : [
            "Pick one meaningful task you've avoided.",
            'Silence notifications and close unrelated tabs for 15 minutes.',
            'Finish with a 2-minute screen-free stretch or breath.',
          ],
      estimatedMinutes: 5,
      reflectionPrompt: id
        ? 'Apa yang berhasil diselesaikan dalam 15 menit penuh?'
        : 'What moved forward in 15 uninterrupted minutes?',
    },
    {
      id: 'exp_me_01',
      lessonId: 'me_01',
      categoryId: 'money_entrepreneurship',
      title: id ? 'Audit Biaya Peluang 1 Pengeluaran' : 'Opportunity Cost Audit on 1 Purchase',
      context: id
        ? 'Membangun kesadaran arus kas tanpa rasa bersalah berlebihan.'
        : 'Build calm cashflow awareness around daily spending.',
      actionSteps: id
        ? [
            'Lihat 1 pengeluaran non-esensial atau langganan dalam 7 hari terakhir.',
            'Tanyakan: nilai/manfaat apa yang memberi kebahagiaan paling lama, dan mana yang sekadar impuls?',
            'Alokasikan 1 pos kecil bulan ini ke dana cadangan atau tujuan prioritas.',
          ]
        : [
            'Review one non-essential purchase or subscription from the past 7 days.',
            'Ask: did it bring lasting value, or was it an impulse trade-off?',
            'Redirect one small recurring amount toward your safety buffer or top goal.',
          ],
      estimatedMinutes: 4,
      reflectionPrompt: id
        ? 'Keputusan pengeluaran apa yang terasa paling sepadan?'
        : 'Which spending choice felt truly worth it?',
    },
    {
      id: 'exp_me_02',
      lessonId: 'me_02',
      categoryId: 'money_entrepreneurship',
      title: id ? 'Uji 1 Masalah Nyata di Sekitarmu' : 'Spot & Validate 1 Real Friction',
      context: id
        ? 'Berpikir seperti pencipta nilai mulai dari masalah nyata.'
        : 'Practice problem-first thinking before jumping to ideas.',
      actionSteps: id
        ? [
            'Amati 1 keluhan berulang yang dialami teman, rekan, atau diri Anda minggu ini.',
            'Bedakan gejalanya dengan akar masalah yang membuat orang rela mencari solusi.',
            'Tuliskan 1 pertanyaan netral untuk menguji apakah masalah itu cukup mendesak.',
          ]
        : [
            'Notice one recurring frustration experienced by a colleague, friend, or yourself this week.',
            'Separate the surface symptom from the root bottleneck.',
            'Draft one non-leading question to test whether people actively seek a fix.',
          ],
      estimatedMinutes: 4,
      reflectionPrompt: id
        ? 'Akar masalah apa yang paling jelas terlihat?'
        : 'What root bottleneck stood out?',
    },
    {
      id: 'exp_st_01',
      lessonId: 'st_01',
      categoryId: 'science_technology',
      title: id ? 'Bongkar 1 Grafik atau Statistik Berita' : 'Interrogate 1 Chart or Headline Stat',
      context: id
        ? 'Latih literasi data agar tidak mudah terkecoh angka sensasional.'
        : 'Practice spotting missing baselines and confounders in everyday numbers.',
      actionSteps: id
        ? [
            "Temukan 1 klaim angka seperti 'naik 200%' atau 'survei menunjukkan...' hari ini.",
            'Periksa apakah angka dasarnya (baseline) dan jumlah sampelnya disebutkan.',
            'Pikirkan 1 faktor perancu alternatif yang bisa menjelaskan pola tersebut.',
          ]
        : [
            "Find one numeric claim today such as 'surged 200%' or 'a study shows...'.",
            'Check if the baseline figure and sample size are actually disclosed.',
            'Name one alternative explanation or third variable.',
          ],
      estimatedMinutes: 3,
      reflectionPrompt: id
        ? 'Detail konteks apa yang tidak dicantumkan di judul?'
        : 'What missing context changed the headline?',
    },
    {
      id: 'exp_st_02',
      lessonId: 'st_02',
      categoryId: 'science_technology',
      title: id
        ? 'Uji Ulang 1 Jawaban AI ke Sumber Primer'
        : 'Verify 1 AI Output Against Primary Evidence',
      context: id
        ? 'Pastikan Anda tetap memegang kendali nalar saat memakai alat bantu AI.'
        : 'Keep human judgment in charge when using automated summaries.',
      actionSteps: id
        ? [
            'Ambil 1 fakta, angka, atau ringkasan yang dihasilkan AI atau bot pencarian.',
            'Verifikasi minimal 1 detail pentingnya langsung ke dokumentasi atau sumber primer.',
            'Catat di mana ringkasannya akurat dan bagian mana yang terlalu menyederhanakan.',
          ]
        : [
            'Pick one claim or summary produced by an AI tool or search snippet.',
            'Cross-check at least one key detail against primary documentation.',
            'Note what it summarized well versus where nuance was lost.',
          ],
      estimatedMinutes: 4,
      reflectionPrompt: id
        ? 'Pelajaran apa yang Anda dapat soal batas keandalan AI?'
        : 'What nuance did the automated summary miss?',
    },
    {
      id: 'exp_wc_01',
      lessonId: 'wc_01',
      categoryId: 'world_civics_environment',
      title: id ? 'Tindakan Kecil untuk Ruang Bersama' : 'One Small Act for Shared Commons',
      context: id
        ? 'Menciptakan norma positif lewat tindakan nyata yang terlihat.'
        : 'Strengthen shared spaces through one visible positive norm.',
      actionSteps: id
        ? [
            'Identifikasi 1 ruang bersama (rumah, kos, kantor, grup komunitas) yang sering terbengkalai.',
            'Lakukan 1 perbaikan kecil selama 3 menit agar lebih rapi atau jelas bagi semua.',
            'Bagikan contoh atau kesepakatan positif tanpa nada menyalahkan.',
          ]
        : [
            'Notice one shared space (kitchen, desk area, community channel) suffering neglect.',
            'Spend 3 minutes leaving it noticeably better or clearer for the next person.',
            'Reinforce a constructive norm without lecturing.',
          ],
      estimatedMinutes: 3,
      reflectionPrompt: id
        ? 'Bagaimana reaksi atau efek berantai dari langkah kecil ini?'
        : 'How did one small visible norm shift the tone?',
    },
    {
      id: 'exp_wc_02',
      lessonId: 'wc_02',
      categoryId: 'world_civics_environment',
      title: id ? 'Audit Siklus Pakai Barang Harian' : 'Everyday Reuse & Lifecycle Check',
      context: id
        ? 'Fokus pada dampak nyata, bukan sekadar label.'
        : 'Focus on real lifecycle reduction over surface eco-labels.',
      actionSteps: id
        ? [
            'Perhatikan 1 barang sekali pakai yang paling sering Anda gunakan minggu ini.',
            'Ganti dengan barang pakai ulang yang sudah Anda miliki (botol, tas, wadah).',
            'Rawat satu barang lama agar masa pakainya bertambah panjang.',
          ]
        : [
            'Spot one single-use item you reach for automatically this week.',
            'Swap it with a durable item you already own (bottle, tote, container).',
            'Maintain or repair one existing item instead of replacing it.',
          ],
      estimatedMinutes: 3,
      reflectionPrompt: id
        ? 'Kebiasaan mana yang paling realistis dipertahankan?'
        : 'Which swap feels easiest to keep every week?',
    },
  ];
}

export function microExperimentForLesson(
  lessonId: string,
  language: AppLanguage,
): MicroExperimentSpec | undefined {
  return microExperiments(language).find((e) => e.lessonId === lessonId);
}

export function thinkExercises(language: AppLanguage): ThinkExerciseSpec[] {
  const id = language === 'id';
  return [
    {
      id: 'think_verify_claims',
      lessonId: 'di_01',
      categoryId: 'digital_intelligence',
      kind: 'VERIFY_CLAIMS',
      title: id ? 'Uji 3 Klaim Belum Terverifikasi' : 'Spot the Unverified Claims',
      context: id
        ? 'Latihan literasi informasi: pilih pernyataan yang paling perlu verifikasi sumber sebelum dipercaya.'
        : 'Information literacy drill: tap which claim most urgently needs primary source tracing.',
      prompt: id
        ? 'Manakah klaim di bawah ini yang mengandung tanda bahaya informasi paling kuat?'
        : 'Which claim below carries the strongest warning signs of unverified framing?',
      promptsOrOptions: id
        ? [
            'Laporan BPS tahun 2025 dengan tautan tabel resmi dan metodologi sampel.',
            '"Ilmuwan membuktikan 100% metode ini berhasil — sebarkan sebelum dihapus!"',
            'Rangkuman kebijakan yang mencantumkan nomor peraturan resmi dan tanggal rilis.',
          ]
        : [
            '2025 census report linking to the official dataset and sampling methodology.',
            '"Scientists proved this works 100% — share fast before it gets deleted!"',
            'Policy brief citing the official regulation number and publication date.',
          ],
      idealInsight: id
        ? "Klaim absolut ('100%'), ketiadaan sumber primer, dan dorongan urgensi emosional ('sebarkan sebelum dihapus') adalah pola klasik manipulasi perhatian."
        : "Absolutist claims ('100%'), missing primary citations, and emotional urgency ('before it gets deleted') are classic manipulation signals.",
      estimatedMinutes: 2,
    },
    {
      id: 'think_two_perspectives',
      lessonId: 'td_02',
      categoryId: 'thinking_decision_making',
      kind: 'TWO_PERSPECTIVES',
      title: id ? 'Analisis Dua Sudut Pandang' : 'Analyze Two Perspectives',
      context: id
        ? 'Keputusan kerja jarak jauh vs. kerja di kantor penuh sering memicu debat hitam-putih.'
        : 'Remote flexibility vs. in-person collaboration often triggers black-and-white debates.',
      prompt: id
        ? 'Pilih fokus analisis Anda untuk melihat trade-off kedua sisi secara adil:'
        : 'Select a lens to inspect the legitimate trade-offs on both sides:',
      promptsOrOptions: id
        ? [
            'Sudut Pandang Fokus Mendalam & Keseimbangan (Fleksibel)',
            'Sudut Pandang Mentoring Cepat & Budaya Tim (Tatap Muka)',
            'Sintesis Hibrida: Atur ritme sesuai jenis pekerjaan',
          ]
        : [
            'Deep Focus & Autonomy Lens (Flexible)',
            'Rapid Mentoring & Cohesion Lens (In-Person)',
            'Hybrid Synthesis: Match setting to task type',
          ],
      idealInsight: id
        ? 'Kedua pihak melindungi nilai nyata—autonomi vs. koordinasi spontan. Solusi matang jarang memilih ekstrem; ia merancang kapan fokus individu dan kapan kolaborasi langsung dibutuhkan.'
        : 'Both sides protect real value—deep autonomy versus spontaneous coordination. Mature thinking designs when each mode fits best.',
      estimatedMinutes: 3,
    },
    {
      id: 'think_logic_trap',
      lessonId: 'st_01',
      categoryId: 'science_technology',
      kind: 'LOGIC_TRAP',
      title: id ? 'Pecahkan Jebakan Logika Angka' : 'Solve the Statistical Logic Trap',
      context: id
        ? 'Sebuah kota mencatat penjualan es krim dan kasus sengatan matahari naik bersamaan setiap Juli.'
        : 'A city observes ice cream sales and sunburn hospital visits rising together every July.',
      prompt: id
        ? 'Kesimpulan logis mana yang paling tepat dari pola data tersebut?'
        : 'Which logical conclusion best fits this data pattern?',
      promptsOrOptions: id
        ? [
            'Es krim menyebabkan kulit lebih rentan terbakar matahari',
            'Ada variabel ketiga (suhu panas musim kemarau) yang memicu keduanya',
            'Data pasti palsu karena tidak ada hubungan biologis',
          ]
        : [
            'Eating ice cream increases skin sensitivity to sunlight',
            'A third confounding variable (hot sunny weather) drives both',
            'The dataset must be fabricated because no direct link exists',
          ],
      idealInsight: id
        ? 'Korelasi tidak sama dengan sebab-akibat. Variabel perancu (cuaca panas/liburan luar ruang) sering membuat dua hal tampak berhubungan langsung.'
        : 'Correlation does not imply causation. A third confounding variable (hot outdoor weather) frequently moves two unrelated metrics together.',
      estimatedMinutes: 2,
    },
    {
      id: 'think_feynman_sift',
      lessonId: 'me_01',
      categoryId: 'money_entrepreneurship',
      kind: 'FEYNMAN_EXPLAIN',
      title: id ? 'Jelaskan dengan Kata-Katamu Sendiri' : 'Explain Opportunity Cost Simply',
      context: id
        ? 'Teknik Feynman: konsep baru benar-benar dikuasai saat bisa dijelaskan sederhana kepada teman.'
        : 'Feynman check: you truly grasp an idea when you can explain it plainly in one breath.',
      prompt: id
        ? "Coba tuliskan 1–2 kalimat sederhana: apa itu 'biaya peluang' dalam keputusan waktu atau uang sehari-hari?"
        : "Write 1–2 plain sentences: what is 'opportunity cost' in everyday time or money decisions?",
      promptsOrOptions: [],
      idealInsight: id
        ? "Inti biaya peluang: setiap pilihan 'ya' pada satu hal selalu berarti 'tidak' pada alternatif terbaik berikutnya yang waktunya atau dananya ikut terpakai."
        : "Core idea: every 'yes' to one option silently spends the time or money of the best alternative you gave up.",
      estimatedMinutes: 3,
    },
    {
      id: 'think_bias_sunk',
      lessonId: 'td_01',
      categoryId: 'thinking_decision_making',
      kind: 'LOGIC_TRAP',
      title: id ? 'Kenali Jebakan Biaya Hangus' : 'Spot the Sunk Cost Bias',
      context: id
        ? 'Anda sudah membeli tiket film, lalu turun hujan deras dan Anda sedang kelelahan.'
        : "You already bought a non-refundable movie ticket, then heavy rain hits while you're exhausted.",
      prompt: id
        ? 'Pertimbangan mana yang bebas dari bias biaya hangus (sunk cost fallacy)?'
        : 'Which reasoning is free from the sunk cost fallacy?',
      promptsOrOptions: id
        ? [
            'Tetap pergi karena uang tiket sudah terlanjur keluar',
            'Menilai mana yang lebih baik untuk malam ini: istirahat atau memaksakan pergi',
            'Mengajak orang lain agar merasa tiket tidak sia-sia',
          ]
        : [
            "Force yourself to go purely so the spent money isn't 'wasted'",
            "Evaluate tonight's well-being forward: rest vs. going out",
            'Push someone else to go so the receipt feels justified',
          ],
      idealInsight: id
        ? 'Uang tiket sudah keluar dan tidak kembali apa pun pilihan Anda. Keputusan jernih selalu menimbang manfaat dan biaya ke depan, bukan masa lalu.'
        : 'The ticket cost is already gone either way. Clear thinking weighs future energy and value forward, not past unrecoverable costs.',
      estimatedMinutes: 2,
    },
    {
      id: 'think_ai_check',
      lessonId: 'st_02',
      categoryId: 'science_technology',
      kind: 'VERIFY_CLAIMS',
      title: id ? 'Deteksi Halusinasi Referensi' : 'Spot Automated Confidence vs. Fact',
      context: id
        ? 'Sebuah ringkasan otomatis terdengar sangat rapi, lengkap dengan kutipan angka dan nama ahli.'
        : 'An automated summary sounds crisp and authoritative, complete with numbers and citations.',
      prompt: id
        ? 'Kebiasaan berpikir mana yang paling menjaga kualitas keputusan Anda?'
        : 'Which thinking habit best protects your decision quality?',
      promptsOrOptions: id
        ? [
            'Menganggap format rapi dan nada yakin sebagai bukti kebenaran',
            'Memverifikasi klaim kunci, kutipan, dan angka langsung ke sumber asli',
            'Menghindari teknologi alat bantu sepenuhnya',
          ]
        : [
            'Treating confident tone and clean formatting as proof of accuracy',
            'Verifying key claims, citations, and figures directly against primary sources',
            'Avoiding modern digital tools completely',
          ],
      idealInsight: id
        ? 'Kefasihan bahasa bukan bukti akurasi faktual. Jadikan teknologi sebagai akselerator draf, tetap jadikan nalar manusia sebagai pengawas utama.'
        : 'Fluency is not factual accuracy. Use tools to accelerate drafts while keeping human verification as the final gate.',
      estimatedMinutes: 2,
    },
  ];
}

export function visualDiscoveries(language: AppLanguage): VisualDiscoveryHighlight[] {
  const id = language === 'id';
  return [
    {
      id: 'disc_lateral_reading',
      lessonId: 'di_01',
      categoryId: 'digital_intelligence',
      categoryTitle: id ? 'Kecerdasan Digital' : 'Digital Intelligence',
      badgeLabel: id ? 'Penemuan Harian' : 'Daily Discovery',
      headline: id
        ? 'Pembacaan Lateral Mengalahkan Membaca Ulang'
        : 'Lateral Reading Beats Deep Re-Reading',
      coreInsight: id
        ? 'Pemeriksa fakta profesional tidak menghabiskan waktu membaca satu situs mencurigakan dari atas ke bawah—mereka langsung membuka tab baru dalam 10 detik.'
        : "Professional fact-checkers don't stare at a suspicious site top-to-bottom—they open a new tab within 10 seconds to inspect reputation.",
      visualCueTitle: id ? 'Aturan 30 Detik' : 'The 30-Second Rule',
      visualCueMetric: '1 Tab → 3 Sumber',
      interactiveRevealPrompt: id ? 'Ketuk untuk melihat langkah instan' : 'Tap to reveal instant move',
      practicalTakeaway: id
        ? "Cari nama penerbit + kata 'kredibilitas' atau sumber beritanya di luar halaman itu sebelum percaya."
        : "Search the publisher's name outside the page before trusting any chart, quote, or urgent headline.",
    },
    {
      id: 'disc_two_minute_rule',
      lessonId: 'lp_01',
      categoryId: 'life_personal_development',
      categoryTitle: id ? 'Pengembangan Diri' : 'Personal Growth',
      badgeLabel: id ? 'Psikologi Kebiasaan' : 'Habit Science',
      headline: id
        ? 'Mengapa Memulai Lebih Sulit Daripada Melanjutkan'
        : 'Why Starting Beats Intensity Every Time',
      coreInsight: id
        ? 'Otak sering menolak tugas yang terasa terlalu besar. Mengecilkan awal kebiasaan menjadi versi 2 menit menurunkan hambatan mental secara drastis.'
        : 'Resistance spikes when a goal feels oversized. Shrinking the entry step to 2 minutes bypasses mental friction.',
      visualCueTitle: id ? 'Pintu Masuk Kebiasaan' : 'Habit Entry Threshold',
      visualCueMetric: id ? '2 Menit Awal' : '2-Min Entry',
      interactiveRevealPrompt: id ? 'Ketuk untuk melihat prinsipnya' : 'Tap to reveal the principle',
      practicalTakeaway: id
        ? 'Standarkan konsistensi sebelum mengoptimalkan intensitas: sebuah kebiasaan harus berdiri dulu sebelum diperbesar.'
        : 'Standardize showing up before optimizing duration: a habit must exist before it can scale.',
    },
    {
      id: 'disc_steelman',
      lessonId: 'td_02',
      categoryId: 'thinking_decision_making',
      categoryTitle: id ? 'Berpikir & Keputusan' : 'Thinking & Decisions',
      badgeLabel: id ? 'Model Mental' : 'Mental Model',
      headline: id
        ? 'Uji Keputusan Lewat Perspektif Terkuat Lawan'
        : 'Test Ideas Against Their Strongest Counter-View',
      coreInsight: id
        ? 'Berdebat dengan versi lemah dari pendapat lawan hanya memberi rasa menang palsu; steelmanning menguji apakah argumen kita benar-benar kokoh.'
        : 'Attacking a weak caricature feels good but teaches nothing; steelmanning reveals blind spots early.',
      visualCueTitle: id ? 'Filter Kualitas Nalar' : 'Reasoning Check',
      visualCueMetric: id ? '2 Sudut Pandang' : '2 Perspectives',
      interactiveRevealPrompt: id ? 'Ketuk untuk melihat cara pakainya' : 'Tap to reveal how to apply',
      practicalTakeaway: id
        ? 'Sebelum memilih langkah besar, tulis 1 alasan terkuat mengapa langkah sebaliknya bisa tepat.'
        : 'Before locking in a big choice, name the strongest reason an opposite choice could succeed.',
    },
    {
      id: 'disc_opportunity_cost',
      lessonId: 'me_01',
      categoryId: 'money_entrepreneurship',
      categoryTitle: id ? 'Keuangan & Usaha' : 'Money & Craft',
      badgeLabel: id ? 'Kecerdasan Finansial' : 'Money Clarity',
      headline: id
        ? 'Harga Sebenarnya Bukan Sekadar Nominal Rupiah'
        : 'Every Purchase Costs What It Replaces',
      coreInsight: id
        ? 'Setiap rupiah dan jam yang dikunci pada satu hal diam-diam menutup peluang yang bisa dipakai untuk ruang napas atau tujuan lain.'
        : 'Every dollar and hour committed to one choice quietly closes off the next-best alternative.',
      visualCueTitle: id ? 'Lensa Trade-Off' : 'Trade-Off Lens',
      visualCueMetric: id ? 'Harga + Alternatif' : 'Price + Next-Best',
      interactiveRevealPrompt: id ? 'Ketuk untuk pertanyaan pemicu' : 'Tap for the trigger question',
      practicalTakeaway: id
        ? "Tanyakan sebelum transaksi impulsif: 'Apa satu hal penting yang tertunda jika saya membeli ini hari ini?'"
        : "Ask before an impulse buy: 'What meaningful priority am I delaying if I buy this today?'",
    },
    {
      id: 'disc_confounders',
      lessonId: 'st_01',
      categoryId: 'science_technology',
      categoryTitle: id ? 'Sains & Teknologi' : 'Science & Tech',
      badgeLabel: id ? 'Literasi Data' : 'Data Thinking',
      headline: id
        ? 'Dua Grafik Naik Bersama Belum Tentu Saling Menyebabkan'
        : "Two Rising Charts Don't Prove Cause and Effect",
      coreInsight: id
        ? 'Banyak kesimpulan keliru lahir karena mengabaikan variabel ketiga (confounder) atau angka dasar yang kecil.'
        : 'Headline surprises often hide a third confounding variable or a tiny baseline sample.',
      visualCueTitle: id ? '3 Pertanyaan Data' : '3 Data Questions',
      visualCueMetric: 'Base • Sample • Cause',
      interactiveRevealPrompt: id ? 'Ketuk untuk lihat cek cepat' : 'Tap for the quick check',
      practicalTakeaway: id
        ? "Saat membaca persentase besar ('naik 300%'), selalu cari angka awalnya agar proporsinya nyata."
        : "Whenever you see a dramatic percentage ('up 300%'), look up the starting count to judge real scale.",
    },
    {
      id: 'disc_commons',
      lessonId: 'wc_01',
      categoryId: 'world_civics_environment',
      categoryTitle: id ? 'Dunia & Lingkungan' : 'World & Civics',
      badgeLabel: id ? 'Wawasan Sosial' : 'Society Insight',
      headline: id
        ? 'Kepercayaan Bersama Bertahan Lewat Norma Transparan'
        : 'Shared Resources Thrive on Clear Norms',
      coreInsight: id
        ? 'Penelitian Elinor Ostrom membuktikan komunitas bisa menjaga sumber daya bersama tanpa privatisasi total jika aturannya adil dan terlihat.'
        : "Elinor Ostrom's research showed communities sustain shared resources when rules are transparent, fair, and local.",
      visualCueTitle: id ? 'Prinsip Commons' : 'Commons Principle',
      visualCueMetric: id ? 'Norma + Transparansi' : 'Norms + Clarity',
      interactiveRevealPrompt: id ? 'Ketuk untuk penerapannya' : 'Tap to reveal daily application',
      practicalTakeaway: id
        ? 'Di tim atau keluarga, kesepakatan sederhana yang jelas jauh lebih efektif daripada teguran berulang.'
        : 'In teams or households, clear shared agreements outperform repeated reminders.',
    },
  ];
}

export function buildDailyMissions(
  lessons: LessonSummary[],
  completedActionIds: Set<string>,
  language: AppLanguage,
  dayIndex: number,
): DailyGrowthMission[] {
  if (lessons.length === 0) return [];
  const id = language === 'id';
  const byId = new Map(lessons.map((l) => [l.id, l]));

  const experiments = microExperiments(language);
  const thinks = thinkExercises(language);
  const discoveries = visualDiscoveries(language);

  const safeDay = Math.max(0, dayIndex);
  const discoverPick = discoveries[safeDay % discoveries.length];
  const discoverLesson = byId.get(discoverPick.lessonId) ?? lessons[0];

  const thinkPick =
    thinks.find((t) => !completedActionIds.has(t.id)) ?? thinks[safeDay % thinks.length];
  const thinkLesson = byId.get(thinkPick.lessonId) ?? lessons[0];

  const decideLesson =
    lessons.find((l) => !l.isDecisionLabCompleted) ?? lessons[safeDay % lessons.length];

  const doPick =
    experiments.find((e) => !completedActionIds.has(e.id)) ??
    experiments[safeDay % experiments.length];
  const doLesson = byId.get(doPick.lessonId) ?? lessons[0];

  const growLesson = lessons.find((l) => !l.isCompleted) ?? lessons[0];

  const missions: DailyGrowthMission[] = [];

  if (doLesson) {
    missions.push({
      id: doPick.id,
      pillar: 'DO',
      linkedLessonId: doLesson.id,
      categoryId: doLesson.categoryId,
      categoryTitle: doLesson.categoryTitle,
      title: doPick.title,
      purpose: doPick.context,
      estimatedMinutes: doPick.estimatedMinutes,
      ctaLabel: id ? 'Coba Eksperimen Hari Ini' : "Try Today's Experiment",
      targetAction: 'OPEN_MICRO_EXPERIMENT',
      isCompleted: completedActionIds.has(doPick.id),
    });
  }

  if (thinkLesson) {
    missions.push({
      id: thinkPick.id,
      pillar: 'THINK',
      linkedLessonId: thinkLesson.id,
      categoryId: thinkLesson.categoryId,
      categoryTitle: thinkLesson.categoryTitle,
      title: thinkPick.title,
      purpose: thinkPick.context,
      estimatedMinutes: thinkPick.estimatedMinutes,
      ctaLabel: id ? 'Latih Cara Berpikir' : 'Open Think Lab',
      targetAction: 'OPEN_THINK_CHALLENGE',
      isCompleted: completedActionIds.has(thinkPick.id),
    });
  }

  missions.push({
    id: `decide_${decideLesson.id}`,
    pillar: 'DECIDE',
    linkedLessonId: decideLesson.id,
    categoryId: decideLesson.categoryId,
    categoryTitle: decideLesson.categoryTitle,
    title: decideLesson.title,
    purpose: id
      ? 'Hadapi skenario nyata, timbang konsekuensi, dan kenali bias di balik pilihan Anda.'
      : 'Explore a real-world dilemma, weigh trade-offs, and spot cognitive biases.',
    estimatedMinutes: decideLesson.estimatedMinutes,
    ctaLabel: id ? 'Masuk Decision Lab' : 'Enter Decision Lab',
    targetAction: 'OPEN_DECISION_LAB',
    isCompleted: decideLesson.isDecisionLabCompleted,
  });

  if (discoverLesson) {
    missions.push({
      id: discoverPick.id,
      pillar: 'DISCOVER',
      linkedLessonId: discoverLesson.id,
      categoryId: discoverLesson.categoryId,
      categoryTitle: discoverLesson.categoryTitle,
      title: discoverPick.headline,
      purpose: discoverPick.coreInsight,
      estimatedMinutes: discoverLesson.estimatedMinutes,
      ctaLabel: id ? 'Jelajahi Penemuan' : 'Explore Discovery',
      targetAction: 'OPEN_DISCOVERY',
      isCompleted: discoverLesson.isCompleted,
    });
  }

  if (growLesson) {
    missions.push({
      id: `reflect_${growLesson.id}`,
      pillar: 'GROW',
      linkedLessonId: growLesson.id,
      categoryId: growLesson.categoryId,
      categoryTitle: growLesson.categoryTitle,
      title: id ? `Refleksi: ${growLesson.title}` : `Reflect: ${growLesson.title}`,
      purpose: id
        ? 'Ubah pemahaman hari ini menjadi komitmen pribadi yang jelas di catatan lokal Anda.'
        : "Turn today's insight into a concrete personal takeaway stored privately.",
      estimatedMinutes: 3,
      ctaLabel: id ? 'Tulis Refleksi' : 'Write Reflection',
      targetAction: 'OPEN_REFLECTION',
      isCompleted: growLesson.isCompleted,
    });
  }

  return missions;
}
