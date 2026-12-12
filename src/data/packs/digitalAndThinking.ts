import type { LessonRecord } from '../../types/learning';

export const DIGITAL_AND_THINKING_LESSONS: LessonRecord[] = [
  {
    id: 'di_01',
    categoryId: 'digital_intelligence',
    orderIndex: 1,
    estimatedMinutes: 4,
    localizations: {
      id: {
        title: 'Verifikasi Informasi Cepat dengan Metode SIFT',
        summaryIntro:
          'Memeriksa kebenaran klaim digital dalam hitungan menit tanpa terjebak tampilan situs yang meyakinkan.',
        conceptSections: [
          {
            heading: 'Mengapa Membaca Mendalam Saja Tidak Cukup',
            body: 'Banyak orang menilai kredibilitas sebuah artikel hanya dari desain situs, daftar pustaka, atau gaya bahasa yang formal. Padahal, situs disinformasi sering meniru tampilan media tepercaya. Pemeriksaan lateral—keluar dari halaman itu untuk melihat reputasi sumbernya di luar—jauh lebih akurat daripada sekadar membaca ulang isi halaman.',
            practicalExample:
              'Saat melihat tangkapan layar grafik ekonomi yang viral, jangan langsung menganalisis angkanya di tempat; buka tab baru dan cari lembaga pembuat data aslinya.',
          },
          {
            heading: 'Empat Langkah SIFT',
            body: 'Metode SIFT terdiri dari empat kebiasaan singkat: Stop (berhenti sejenak sebelum bereaksi atau membagikan), Investigate the source (kenali siapa penerbit dan rekam jejaknya), Find better coverage (cari liputan independen dari sumber tepercaya lain), dan Trace claims (lacak kutipan atau gambar ke konteks aslinya).',
            practicalExample:
              "Jika berita mengutip 'studi universitas ternama', klik tautan rujukan hingga menemukan judul makalah dan tahun terbit aslinya.",
          },
          {
            heading: 'Konteks Waktu dan Potongan Media',
            body: 'Sebagian besar hoaks modern bukan rekayasa total, melainkan foto, video, atau statistik nyata yang dicabut dari konteks waktu dan lokasinya. Memeriksa tanggal terbit asli sering langsung mematahkan klaim yang sengaja dibuat seolah terjadi hari ini.',
          },
        ],
        keyTakeaways: [
          'Berhenti sejenak saat sebuah kabar memicu emosi kuat seperti marah atau panik.',
          'Lakukan pembacaan lateral untuk memeriksa reputasi penerbit dari sumber luar.',
          'Lacak klaim, kutipan, dan visual kembali ke sumber primer dan tanggal aslinya.',
        ],
        references: [
          {
            title: 'Four Moves (SIFT Method)',
            source: 'Mike Caulfield — Hapgood / Check, Please!',
            license: 'CC BY 4.0',
            url: 'https://hapgood.us/2019/06/19/sift-the-four-moves/',
          },
          {
            title: 'Media and Information Literacy Curriculum',
            source: 'UNESCO',
            license: 'CC BY-SA 3.0 IGO',
            url: 'https://www.unesco.org/en/media-information-literacy',
          },
        ],
        reflectionPrompt:
          'Kabar atau unggahan apa minggu ini yang sempat Anda percaya sekilas sebelum memeriksa sumber aslinya, dan langkah SIFT mana yang paling membantu Anda?',
      },
      en: {
        title: 'Rapid Information Verification with the SIFT Method',
        summaryIntro:
          'Evaluate digital claims in under two minutes without being fooled by polished formatting or emotional framing.',
        conceptSections: [
          {
            heading: 'Why Vertical Reading Falls Short',
            body: 'Evaluating a webpage solely by its layout, tone, or internal citations—called vertical reading—often fails because misleading sites imitate credible publications. Lateral reading means leaving the page immediately to verify what independent, reputable sources say about the publisher.',
            practicalExample:
              'When you see a viral screenshot of a dramatic chart, open a new search first to find the original statistical agency behind it.',
          },
          {
            heading: 'The Four Moves of SIFT',
            body: 'SIFT structures four practical habits: Stop before reacting or sharing; Investigate the source to learn who runs it; Find better coverage from independent outlets; and Trace claims, quotes, and media back to their primary context.',
            practicalExample:
              "If a post claims 'a major university study proved this', follow the citation until you verify the actual paper title, sample, and publication year.",
          },
          {
            heading: 'De-contextualized Media and Timestamps',
            body: 'Much modern misinformation recycles authentic photos, clips, or older headlines stripped of their original date and place. Checking publication timestamps quickly resolves misleading urgency.',
          },
        ],
        keyTakeaways: [
          'Pause whenever a headline triggers strong outrage, fear, or instant triumph.',
          "Use lateral reading to check the publisher's reputation outside its own site.",
          'Trace quotes, numbers, and visuals back to their original date and primary source.',
        ],
        references: [
          {
            title: 'Four Moves (SIFT Method)',
            source: 'Mike Caulfield — Hapgood / Check, Please!',
            license: 'CC BY 4.0',
            url: 'https://hapgood.us/2019/06/19/sift-the-four-moves/',
          },
          {
            title: 'Media and Information Literacy Curriculum',
            source: 'UNESCO',
            license: 'CC BY-SA 3.0 IGO',
            url: 'https://www.unesco.org/en/media-information-literacy',
          },
        ],
        reflectionPrompt:
          'Which post or headline caught your attention recently before you checked its origin, and which SIFT move would have clarified it fastest?',
      },
    },
    quizQuestions: {
      id: [
        {
          id: 'di_01_id_q1',
          orderIndex: 1,
          questionText:
            'Apa perbedaan utama antara membaca lateral dan membaca vertikal saat memverifikasi situs berita?',
          options: [
            'Membaca lateral keluar dari halaman untuk mengecek reputasi sumber di tempat lain',
            'Membaca lateral hanya membaca judul dan subjudul halaman dari kiri ke kanan',
            'Membaca lateral menilai kredibilitas dari keindahan desain dan warna situs',
            'Membaca lateral melarang penggunaan mesin pencari eksternal',
          ],
          correctOptionIndex: 0,
          explanationText:
            'Membaca lateral berarti meninggalkan halaman tersebut sebentar untuk menelusuri apa kata sumber independen lain mengenai reputasi penerbitnya.',
        },
        {
          id: 'di_01_id_q2',
          orderIndex: 2,
          questionText: "Huruf 'S' pada metode SIFT mengingatkan pengguna untuk...",
          options: [
            'Segera membagikan berita ke grup agar orang lain ikut menilai',
            'Berhenti sejenak (Stop) sebelum bereaksi atau menyebarkan informasi',
            'Menyimpan semua tangkapan layar tanpa memeriksa tanggal',
            'Menghapus aplikasi berita ketika menemukan klaim kontroversial',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Langkah pertama SIFT adalah Stop: memberi jeda emosional agar Anda tidak menyebarkan klaim sebelum sempat memeriksanya.',
        },
        {
          id: 'di_01_id_q3',
          orderIndex: 3,
          questionText:
            'Mengapa memeriksa tanggal terbit dan konteks asli foto atau video sangat penting?',
          options: [
            'Karena gambar beresolusi rendah pasti selalu palsu',
            'Karena banyak disinformasi memakai media asli dari peristiwa lama dengan narasi baru',
            'Karena tanggal terbit menentukan ukuran file gambar di ponsel',
            'Karena media sosial hanya menampilkan berita kurang dari 24 jam',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Banyak konten menyesatkan menggunakan rekaman nyata dari waktu atau lokasi berbeda agar tampak seolah baru saja terjadi.',
        },
        {
          id: 'di_01_id_q4',
          orderIndex: 4,
          questionText: "Langkah 'Trace claims' paling tepat dicontohkan oleh tindakan...",
          options: [
            'Menghitung jumlah komentar yang setuju dengan unggahan tersebut',
            'Mengklik rujukan berantai hingga menemukan laporan riset atau data primernya',
            'Mengikuti akun penyebar rumor untuk melihat unggahan berikutnya',
            'Membaca ulang paragraf pembuka artikel sebanyak tiga kali',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Melacak klaim berarti menelusuri kutipan atau grafik hingga ke sumber aslinya untuk memastikan tidak dipelintir.',
        },
      ],
      en: [
        {
          id: 'di_01_en_q1',
          orderIndex: 1,
          questionText:
            'What distinguishes lateral reading from vertical reading when checking an unfamiliar article?',
          options: [
            "Lateral reading leaves the page to verify the publisher's reputation elsewhere",
            'Lateral reading inspects only the headline and visual layout',
            'Lateral reading focuses on memorizing every footnote inside the same page',
            'Lateral reading avoids using external search tools',
          ],
          correctOptionIndex: 0,
          explanationText:
            "Lateral reading means opening a new tab to check independent sources about the publisher instead of trusting the page's self-presentation.",
        },
        {
          id: 'di_01_en_q2',
          orderIndex: 2,
          questionText: "What is the purpose of the 'S' (Stop) move in the SIFT framework?",
          options: [
            'Share the post immediately so friends can fact-check it for you',
            'Pause before reacting emotionally or forwarding unverified claims',
            'Skip checking dates if the source has a professional logo',
            'Stop reading any topic that contains statistics',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Stopping creates a brief pause between emotional reaction and sharing, giving you space to run quick verification checks.',
        },
        {
          id: 'di_01_en_q3',
          orderIndex: 3,
          questionText:
            'Why is verifying original timestamps and context vital for viral photos or clips?',
          options: [
            'Low-resolution images are always AI-generated',
            'Authentic older media is frequently recycled under false current-event claims',
            'Timestamps change the color profile of screenshots',
            'Only articles under 300 words require date checks',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Recycling genuine media from an earlier date or unrelated location is one of the most common forms of misinformation.',
        },
        {
          id: 'di_01_en_q4',
          orderIndex: 4,
          questionText:
            "Which action best illustrates 'Trace claims, quotes, and media to original context'?",
          options: [
            'Counting how many likes a viral post received',
            'Following nested links back to the primary dataset or full original quote',
            'Re-reading the first paragraph of the blog post',
            'Checking whether the website uses dark mode',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Tracing means walking backward to the primary study, statement, or uncropped footage to verify accuracy.',
        },
      ],
    },
    decisionScenario: {
      id: {
        id: 'di_01_id_dec',
        title: 'Pesan Berantai Kesehatan di Grup Keluarga',
        contextPrompt:
          'Seorang anggota keluarga yang Anda hormati meneruskan pesan panjang berisi klaim pengobatan instan disertai foto dokter tanpa nama dan tautan blog yang belum pernah Anda dengar, lalu meminta semua orang segera menyebarkannya.',
        reflectionQuestion:
          'Bagaimana Anda merespons situasi ini agar informasi tetap akurat tanpa mempermalukan pengirimnya?',
        options: [
          {
            id: 'di_01_opt_verify_first',
            label: 'Cek SIFT dulu 2 menit, lalu balas dengan ringkasan fakta yang santun',
            rationaleAnalysis:
              'Anda memisahkan hubungan sosial yang baik dari akurasi informasi dengan memverifikasi sumber sebelum meluruskan klaim.',
            likelyConsequences:
              'Mencegah penyebaran kabar keliru lebih lanjut; jika disampaikan empatik, penerima cenderung mau membaca rujukan resmi.',
            alternativePerspective:
              'Jika pesan tidak mendesak atau berisiko rendah, mengoreksi di grup publik kadang tetap memicu rasa tersinggung sehingga pesan pribadi bisa lebih halus.',
            cognitiveBiases: ['Authority Bias', 'Social Proof'],
          },
          {
            id: 'di_01_opt_silent_ignore',
            label: 'Tidak ikut menyebarkan dan diam saja agar tidak memicu debat di grup',
            rationaleAnalysis:
              'Anda menghindari konflik antaranggota keluarga dan setidaknya menghentikan rantai penyebaran dari sisi Anda.',
            likelyConsequences:
              'Hubungan grup tetap tenang dalam jangka pendek, tetapi anggota lain yang kurang kritis berisiko memercayai klaim tersebut.',
            alternativePerspective:
              'Diam menjaga harmoni, namun pada klaim kesehatan yang berpotensi membahayakan, koreksi lembut lewat chat pribadi bisa melindungi orang terdekat.',
            cognitiveBiases: ['Status Quo Bias', 'Conflict Avoidance'],
          },
          {
            id: 'di_01_opt_forward_disclaimer',
            label: "Teruskan lagi dengan tambahan kalimat 'entah benar atau tidak, jaga-jaga saja'",
            rationaleAnalysis:
              'Anda merasa niat berbagi membantu dan disclaimer sudah cukup melepaskan tanggung jawab jika kabar itu keliru.',
            likelyConsequences:
              'Secara psikologis, pembaca sering melupakan disclaimer dan hanya mengingat klaim utamanya (illusory truth effect).',
            alternativePerspective:
              "Meski niatnya peduli, berbagi klaim belum terverifikasi justru memperluas jangkauan kabar yang mungkin salah.",
            cognitiveBiases: ['Illusory Truth Effect', 'Action Bias'],
          },
        ],
      },
      en: {
        id: 'di_01_en_dec',
        title: 'An Urgent Health Forward in a Family Chat',
        contextPrompt:
          'A respected relative forwards a dramatic message claiming a miracle remedy, paired with an uncredited photo and an unfamiliar blog link, urging everyone to share it immediately.',
        reflectionQuestion: 'How do you balance information accuracy with family harmony?',
        options: [
          {
            id: 'di_01_opt_verify_first',
            label: 'Run a 2-minute SIFT check and reply calmly with verified context',
            rationaleAnalysis:
              'You separate respect for the sender from verification of the claim before responding.',
            likelyConsequences:
              'Slows down misinformation; when phrased gently, relatives often appreciate a trustworthy primary source.',
            alternativePerspective:
              'Public corrections in group chats can sometimes feel embarrassing—sending a warm private note may work even better.',
            cognitiveBiases: ['Authority Bias', 'Social Proof'],
          },
          {
            id: 'di_01_opt_silent_ignore',
            label: 'Refuse to forward it and stay silent to avoid group friction',
            rationaleAnalysis:
              'You avoid an awkward debate while refusing to amplify an unverified link yourself.',
            likelyConsequences:
              'Short-term peace holds, though other readers in the chat may still act on the unverified advice.',
            alternativePerspective:
              'Silence works for harmless trivia, but for potentially risky health claims a gentle private follow-up can protect loved ones.',
            cognitiveBiases: ['Status Quo Bias', 'Conflict Avoidance'],
          },
          {
            id: 'di_01_opt_forward_disclaimer',
            label: "Forward it anyway with 'not sure if true, just sharing in case'",
            rationaleAnalysis:
              'You feel helpful while assuming a disclaimer shifts responsibility away from you.',
            likelyConsequences:
              'Readers quickly forget caveats and remember the core claim through repetition.',
            alternativePerspective:
              "Good intentions do not undo amplification; pausing to verify protects people better than 'just-in-case' forwarding.",
            cognitiveBiases: ['Illusory Truth Effect', 'Action Bias'],
          },
        ],
      },
    },
  },
  {
    id: 'di_02',
    categoryId: 'digital_intelligence',
    orderIndex: 2,
    estimatedMinutes: 4,
    localizations: {
      id: {
        title: 'Kebersihan Keamanan Akun & Privasi Data Pribadi',
        summaryIntro:
          'Membangun pertahanan akun harian yang realistis terhadap peretasan kata sandi ulang dan pelacakan berlebihan.',
        conceptSections: [
          {
            heading: 'Bahaya Kata Sandi yang Dipakai Ulang',
            body: 'Mayoritas pengambilalihan akun bukan terjadi karena peretas menebak sandi secara acak, melainkan credential stuffing—pelaku mengambil bocoran email dan kata sandi dari satu layanan lama yang lemah, lalu mencobanya otomatis ke akun email, perbankan, atau media sosial Anda.',
          },
          {
            heading: 'Kata Sandi Panjang Unik dan Autentikasi Dua Faktor',
            body: 'Standar identitas digital modern menekankan keunikan dan panjang frasa sandi (passphrase) dibandingkan simbol rumit yang mudah dilupakan. Mengaktifkan autentikasi dua faktor berbasis aplikasi autentikator atau kunci keamanan jauh lebih tahan terhadap penyadapan SIM dibanding SMS OTP.',
            practicalExample:
              'Pisahkan sandi email utama dari semua akun lain, lalu aktifkan aplikasi autentikator pada email dan layanan keuangan terlebih dahulu.',
          },
          {
            heading: 'Prinsip Minimisasi Data',
            body: 'Setiap izin aplikasi yang tidak relevan—seperti aplikasi catatan yang meminta akses kontak atau lokasi presisi—memperluas permukaan risiko privasi. Membatasi izin dan menolak pelacakan yang tidak dibutuhkan menjaga data Anda tetap proporsional dengan fungsi alatnya.',
          },
        ],
        keyTakeaways: [
          'Satu kebocoran data membahayakan seluruh akun jika Anda memakai kata sandi yang sama.',
          'Prioritaskan frasa sandi unik per layanan dan 2FA non-SMS untuk akun utama.',
          'Tinjau izin aplikasi secara berkala dengan prinsip hak akses minimum.',
        ],
        references: [
          {
            title: 'Digital Identity Guidelines (SP 800-63B)',
            source: 'NIST (National Institute of Standards and Technology)',
            license: 'Public Domain (U.S. Government Work)',
            url: 'https://pages.nist.gov/800-63-3/sp800-63b.html',
          },
          {
            title: 'Surveillance Self-Defense: Creating Strong Passwords',
            source: 'Electronic Frontier Foundation (EFF)',
            license: 'CC BY 3.0',
            url: 'https://ssd.eff.org/module/creating-strong-passwords',
          },
        ],
        reflectionPrompt:
          'Akun paling penting apa yang saat ini masih memakai kata sandi serupa dengan layanan lain, dan langkah kecil apa yang bisa Anda lakukan hari ini?',
      },
      en: {
        title: 'Account Security Hygiene & Personal Data Privacy',
        summaryIntro:
          'Build practical daily defenses against password reuse attacks and unnecessary personal data exposure.',
        conceptSections: [
          {
            heading: 'Why Password Reuse Is the Real Weak Link',
            body: 'Most account takeovers happen through credential stuffing: attackers take leaked email-and-password pairs from one breached site and test them automatically against your primary email, banking, and social accounts.',
          },
          {
            heading: 'Unique Passphrases and Resilient 2FA',
            body: 'Modern digital identity guidelines favor long, unique passphrases stored safely rather than short, complex passwords reused everywhere. Pairing unique passwords with authenticator-app 2FA or passkeys protects better against SIM-swap interception than SMS codes alone.',
            practicalExample:
              'Start by giving your primary email a completely unique passphrase and enabling app-based 2FA on email and financial accounts first.',
          },
          {
            heading: 'Data Minimization in Everyday Apps',
            body: "Permissions unrelated to an app's core job—such as an offline utility requesting contacts or precise background location—increase privacy exposure. Reviewing permissions periodically keeps data collection proportional to actual utility.",
          },
        ],
        keyTakeaways: [
          'Reusing one password turns a minor breach elsewhere into a major risk for primary accounts.',
          'Use unique passphrases per service plus app-based 2FA or passkeys on critical accounts.',
          'Audit app permissions using least-privilege principles.',
        ],
        references: [
          {
            title: 'Digital Identity Guidelines (SP 800-63B)',
            source: 'NIST (National Institute of Standards and Technology)',
            license: 'Public Domain (U.S. Government Work)',
            url: 'https://pages.nist.gov/800-63-3/sp800-63b.html',
          },
          {
            title: 'Surveillance Self-Defense: Creating Strong Passwords',
            source: 'Electronic Frontier Foundation (EFF)',
            license: 'CC BY 3.0',
            url: 'https://ssd.eff.org/module/creating-strong-passwords',
          },
        ],
        reflectionPrompt:
          'Which critical account in your life still shares a password pattern with lower-priority services, and how can you isolate it today?',
      },
    },
    quizQuestions: {
      id: [
        {
          id: 'di_02_id_q1',
          orderIndex: 1,
          questionText: 'Apa yang dimaksud dengan serangan credential stuffing?',
          options: [
            'Mengirimkan pembaruan sistem palsu melalui Bluetooth',
            'Mencoba pasangan email dan kata sandi dari kebocoran situs lain ke banyak layanan',
            'Menghapus cache peramban pengguna secara otomatis',
            'Mengenkripsi file ponsel untuk meminta tebusan',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Credential stuffing memanfaatkan kebiasaan memakai kata sandi yang sama di banyak akun menggunakan data bocoran dari layanan lain.',
        },
        {
          id: 'di_02_id_q2',
          orderIndex: 2,
          questionText:
            'Mengapa 2FA berbasis aplikasi autentikator umumnya lebih disarankan daripada SMS OTP untuk akun penting?',
          options: [
            'Karena aplikasi autentikator selalu memerlukan kuota internet saat membuat kode',
            'Karena SMS OTP rentan terhadap penyadapan atau pengalihan nomor SIM (SIM swap)',
            'Karena SMS OTP tidak dapat digunakan di Android',
            'Karena aplikasi autentikator menggantikan kebutuhan kata sandi unik',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Kode TOTP dari aplikasi autentikator dihasilkan secara lokal di perangkat dan tidak melewati jaringan SMS operator yang rentan SIM swap.',
        },
        {
          id: 'di_02_id_q3',
          orderIndex: 3,
          questionText: 'Prinsip minimisasi data dalam memilih atau mengatur aplikasi berarti...',
          options: [
            'Memberikan semua izin di awal agar aplikasi tidak sering bertanya',
            'Hanya memberi izin akses yang benar-benar diperlukan oleh fungsi utama aplikasi',
            'Menghapus seluruh aplikasi lokal dan menyimpan semuanya di media sosial',
            'Menggunakan kata sandi pendek agar cepat diketik',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Hak akses minimum membatasi data yang dapat dikumpulkan aplikasi hanya pada hal yang relevan dengan kegunaannya.',
        },
      ],
      en: [
        {
          id: 'di_02_en_q1',
          orderIndex: 1,
          questionText: 'What is credential stuffing?',
          options: [
            'Testing leaked email-password pairs from one breach across multiple unrelated services',
            'Compressing large password lists to save storage space',
            'Sending fake Bluetooth firmware updates',
            'Deleting browser cookies after signing out',
          ],
          correctOptionIndex: 0,
          explanationText:
            'Credential stuffing exploits password reuse by replaying breached login pairs on high-value services.',
        },
        {
          id: 'di_02_en_q2',
          orderIndex: 2,
          questionText:
            'Why is authenticator-app 2FA generally stronger than SMS OTP for critical accounts?',
          options: [
            'Authenticator apps require high-speed internet for every code',
            'SMS codes are vulnerable to SIM-swap and telecom interception risks',
            'SMS codes cannot be used with email accounts',
            'Authenticator apps remove the need for unique passphrases',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Time-based codes generated on-device avoid carrier SMS routing risks such as SIM swapping.',
        },
        {
          id: 'di_02_en_q3',
          orderIndex: 3,
          questionText: 'What does data minimization mean when configuring app permissions?',
          options: [
            'Granting all permissions up front to skip prompts',
            "Allowing only permissions strictly necessary for the app's intended function",
            'Using identical passwords so fewer logins are stored',
            'Uploading local notes to public cloud folders',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Least-privilege permissions keep personal data exposure proportional to what the tool genuinely needs.',
        },
      ],
    },
    decisionScenario: {
      id: {
        id: 'di_02_id_dec',
        title: 'Aplikasi Gratis Meminta Izin Penuh',
        contextPrompt:
          'Anda baru mengunduh aplikasi pemindai dokumen gratis untuk kebutuhan mendesak. Saat dibuka, aplikasi meminta akses Kontak, Lokasi Latar Belakang, dan mewajibkan login media sosial sebelum bisa dipakai.',
        reflectionQuestion:
          'Langkah apa yang paling proporsional dengan kebutuhan mendesak dan privasi data Anda?',
        options: [
          {
            id: 'di_02_opt_reject_find_alt',
            label: 'Tolak izin tak relevan dan cari alat lokal/open-source tanpa pelacakan',
            rationaleAnalysis:
              'Anda menerapkan prinsip minimisasi data dengan menilai izin tersebut tidak masuk akal untuk fungsi pemindai dokumen.',
            likelyConsequences:
              'Menambah waktu 5–10 menit mencari alternatif, tetapi melindungi daftar kontak dan pola lokasi Anda secara permanen.',
            alternativePerspective:
              'Jika batas waktu hanya tersisa 2 menit untuk dokumen krusial, kadang diperlukan solusi sementara sambil segera mencabut izin setelah selesai.',
            cognitiveBiases: ['Privacy Paradox', 'Present Bias'],
          },
          {
            id: 'di_02_opt_allow_once_revoke',
            label: 'Batasi izin seminimal mungkin lalu hapus akun & aplikasi begitu selesai',
            rationaleAnalysis:
              'Anda mengutamakan ketuntasan tugas mendesak sambil tetap berupaya membatasi durasi paparan.',
            likelyConsequences:
              'Tugas cepat selesai, tetapi data yang sudah sempat tersinkron saat izin diberikan mungkin sudah tersalin ke server pihak ketiga.',
            alternativePerspective:
              'Membatasi izin sementara lebih baik daripada membiarkannya aktif selamanya, meski pencegahan sebelum mengizinkan tetap lebih kuat.',
            cognitiveBiases: ['Urgency Effect', 'Optimism Bias'],
          },
          {
            id: 'di_02_opt_accept_all',
            label: "Izinkan semua dan login cepat karena 'semua aplikasi memang begitu'",
            rationaleAnalysis:
              'Anda memilih kenyamanan instan karena merasa risiko privasi bersifat abstrak dan terjadi pada semua orang.',
            likelyConsequences:
              'Cepat di detik ini, namun memperluas profil pelacakan serta risiko jika layanan tersebut mengalami kebocoran data.',
            alternativePerspective:
              'Tidak semua aplikasi memang begitu—banyak alat utilitas resmi dan open-source bekerja murni offline tanpa akses kontak atau akun.',
            cognitiveBiases: ['Default Effect', 'Normalcy Bias'],
          },
        ],
      },
      en: {
        id: 'di_02_en_dec',
        title: 'A Free Utility App Asks for Excessive Access',
        contextPrompt:
          'You install a free document-scanning app for an urgent task. On launch, it demands Contacts, Background Location, and a mandatory social login before scanning anything.',
        reflectionQuestion:
          'What response best balances immediate practicality with personal data protection?',
        options: [
          {
            id: 'di_02_opt_reject_find_alt',
            label: 'Decline excessive permissions and switch to an offline or open-source tool',
            rationaleAnalysis:
              'You enforce data minimization because a scanner has no legitimate need for your contacts or continuous location.',
            likelyConsequences:
              'Costs 5–10 extra minutes now, while preventing unnecessary third-party data harvesting.',
            alternativePerspective:
              'Under a strict two-minute deadline, an immediate workaround may feel tempting—though built-in OS camera/PDF tools often already exist offline.',
            cognitiveBiases: ['Privacy Paradox', 'Present Bias'],
          },
          {
            id: 'di_02_opt_allow_once_revoke',
            label: 'Grant minimal temporary access and uninstall right after finishing',
            rationaleAnalysis:
              'You prioritize meeting the deadline while trying to limit long-term exposure.',
            likelyConsequences:
              'Finishes fast, yet any contact or identity data uploaded during initial login cannot be easily retrieved once synced.',
            alternativePerspective:
              'Revoking afterward beats leaving permissions on indefinitely, though avoiding initial upload is stronger.',
            cognitiveBiases: ['Urgency Effect', 'Optimism Bias'],
          },
          {
            id: 'di_02_opt_accept_all',
            label: "Accept everything quickly because 'every app asks for this anyway'",
            rationaleAnalysis: 'You trade abstract future privacy risks for zero friction right now.',
            likelyConsequences:
              'Instant convenience today, paired with broader tracking and higher exposure if that vendor is breached later.',
            alternativePerspective:
              'Not all apps behave this way—many minimal offline tools require camera/storage access only.',
            cognitiveBiases: ['Default Effect', 'Normalcy Bias'],
          },
        ],
      },
    },
  },
  {
    id: 'td_01',
    categoryId: 'thinking_decision_making',
    orderIndex: 1,
    estimatedMinutes: 4,
    localizations: {
      id: {
        title: 'Berpikir Prinsip Pertama vs Penalaran Analogi',
        summaryIntro:
          'Membedakan kapan meniru pola yang sudah ada sudah cukup dan kapan masalah menuntut pembongkaran hingga fakta dasar.',
        conceptSections: [
          {
            heading: 'Kekuatan dan Batas Penalaran Analogi',
            body: 'Sebagian besar keputusan harian menggunakan analogi: melihat cara orang lain menyelesaikan masalah lalu menerapkannya dengan sedikit penyesuaian. Analogi hemat energi dan efektif untuk situasi rutin yang stabil, tetapi berbahaya ketika kondisi dasar sudah berubah.',
          },
          {
            heading: 'Membongkar ke Prinsip Pertama',
            body: "Berpikir prinsip pertama (first-principles reasoning) berarti mengurai persoalan hingga fakta atau kendala yang benar-benar tidak dapat disangkal, lalu merakit solusi baru dari fondasi itu. Teknik ini membantu kita membedakan antara 'hukum alam/kendala nyata' dan sekadar 'kebiasaan lama yang dianggap wajib'.",
            practicalExample:
              "Daripada bertanya 'aplikasi belajar lain menjual langganan apa?', tanyakan 'apa komponen minimum agar seseorang benar-benar paham dan menerapkan satu konsep per hari tanpa biaya server?'.",
          },
          {
            heading: 'Kapan Memilih Keduanya secara Seimbang',
            body: 'Tidak semua hal perlu dibangun dari nol. Gunakan analogi untuk bagian yang sudah teruji dan stabil, serta gunakan prinsip pertama pada hambatan biaya, waktu, atau asumsi lama yang menghalangi inovasi.',
          },
        ],
        keyTakeaways: [
          'Analogi mempercepat keputusan rutin, tetapi dapat mewarisi asumsi usang.',
          'Prinsip pertama memisahkan kendala nyata dari sekadar konvensi kebiasaan.',
          'Kombinasikan keduanya: pakai standar teruji untuk hal umum, bongkar ulang pada titik hambatan utama.',
        ],
        references: [
          {
            title: 'Introduction to Philosophy: Logic and Reasoning',
            source: 'OpenStax',
            license: 'CC BY 4.0',
            url: 'https://openstax.org/books/introduction-philosophy/pages/5-introduction',
          },
        ],
        reflectionPrompt:
          "Aturan atau kebiasaan kerja apa yang selama ini Anda ikuti hanya karena 'memang dari dulu begitu', dan seperti apa bentuknya jika diurai dari kebutuhan dasarnya?",
      },
      en: {
        title: 'First-Principles Thinking vs. Reasoning by Analogy',
        summaryIntro:
          'Know when copying proven patterns saves time and when a problem demands stripping assumptions down to fundamental constraints.',
        conceptSections: [
          {
            heading: 'Where Analogy Shines—and Where It Breaks',
            body: 'Most daily decisions rely on analogy: observing how others solved a similar problem and adapting it slightly. Reasoning by analogy conserves cognitive energy in stable routines, but it silently carries hidden assumptions when underlying conditions shift.',
          },
          {
            heading: 'Deconstructing to First Principles',
            body: 'First-principles thinking strips a problem down to verifiable facts and non-negotiable constraints, then rebuilds a solution from the ground up. It separates genuine physical, financial, or logical limits from inherited conventions.',
            practicalExample:
              "Instead of asking 'what subscription tiers do other learning apps copy?', ask 'what is the minimum structure needed for a learner to understand, test, and apply one idea daily at zero recurring cost?'.",
          },
          {
            heading: 'Balancing Speed and Depth',
            body: 'Rebuilding everything from scratch is exhausting and unnecessary. Use analogy for reliable infrastructure, and reserve first-principles analysis for bottlenecks, inflated costs, or stagnant habits.',
          },
        ],
        keyTakeaways: [
          'Analogy speeds up routine execution but can preserve outdated assumptions.',
          'First principles distinguish true constraints from arbitrary conventions.',
          'Apply first principles selectively where standard templates create friction or bloat.',
        ],
        references: [
          {
            title: 'Introduction to Philosophy: Logic and Reasoning',
            source: 'OpenStax',
            license: 'CC BY 4.0',
            url: 'https://openstax.org/books/introduction-philosophy/pages/5-introduction',
          },
        ],
        reflectionPrompt:
          'Which rule in your study or work routine have you followed purely out of habit, and how would it change if rebuilt from its core purpose?',
      },
    },
    quizQuestions: {
      id: [
        {
          id: 'td_01_id_q1',
          orderIndex: 1,
          questionText:
            'Apa risiko utama jika selalu mengandalkan penalaran analogi dalam situasi baru?',
          options: [
            'Membutuhkan waktu lebih lama daripada analisis ilmiah',
            'Dapat mewarisi asumsi lama yang tidak lagi sesuai dengan kondisi saat ini',
            'Tidak pernah berhasil untuk pekerjaan harian',
            'Membuat proses pengambilan keputusan menjadi terlalu objektif',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Meniru pola lama memang cepat, tetapi jika kondisi dasarnya berubah, asumsi tersembunyi ikut terbawa.',
        },
        {
          id: 'td_01_id_q2',
          orderIndex: 2,
          questionText: 'Apa inti dari berpikir prinsip pertama (first-principles thinking)?',
          options: [
            'Mengikuti pendapat tokoh yang paling populer',
            'Mengurai masalah hingga kendala dasar yang tak terbantahkan lalu membangun solusi baru',
            'Menolak seluruh pengalaman masa lalu tanpa kecuali',
            'Memilih solusi termahal karena dianggap paling aman',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Prinsip pertama memisahkan batas nyata dari sekadar konvensi, lalu menyusun solusi dari fondasi fakta tersebut.',
        },
        {
          id: 'td_01_id_q3',
          orderIndex: 3,
          questionText: 'Kapan penalaran analogi justru paling tepat digunakan?',
          options: [
            'Pada tugas rutin dengan kondisi stabil yang sudah memiliki standar teruji',
            'Saat seluruh biaya dan teknologi dasar berubah drastis',
            'Ketika kita ingin menyembunyikan asumsi yang tidak pasti',
            'Saat tidak ada kesamaan situasi sama sekali',
          ],
          correctOptionIndex: 0,
          explanationText:
            'Menggunakan pola teruji pada hal rutin menghemat waktu dan energi mental untuk persoalan yang benar-benar baru.',
        },
      ],
      en: [
        {
          id: 'td_01_en_q1',
          orderIndex: 1,
          questionText:
            'What is the main pitfall of relying purely on analogy in a changing environment?',
          options: [
            'It is always slower than building from scratch',
            'It can silently carry forward outdated assumptions from older contexts',
            'It never works for routine daily tasks',
            'It eliminates every creative option automatically',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Analogy works well in stable contexts, but hidden assumptions break when underlying constraints shift.',
        },
        {
          id: 'td_01_en_q2',
          orderIndex: 2,
          questionText: 'Which statement best defines first-principles thinking?',
          options: [
            'Adopting whichever template competitors use most',
            'Breaking a problem down to undeniable core constraints and rebuilding from there',
            'Rejecting all historical knowledge regardless of validity',
            'Choosing the most complex architecture available',
          ],
          correctOptionIndex: 1,
          explanationText:
            'First-principles reasoning isolates foundational facts from conventions before designing a solution.',
        },
        {
          id: 'td_01_en_q3',
          orderIndex: 3,
          questionText: 'When is reasoning by analogy most effective?',
          options: [
            'For stable, well-understood tasks where proven patterns save time',
            'When core cost or technology constraints have radically changed',
            'Whenever you want to avoid questioning conventions',
            'Only when no prior examples exist',
          ],
          correctOptionIndex: 0,
          explanationText:
            'Analogy preserves mental bandwidth on well-tested routines so deeper reasoning can target key bottlenecks.',
        },
      ],
    },
    decisionScenario: {
      id: {
        id: 'td_01_id_dec',
        title: 'Memilih Format Belajar untuk Skill Baru',
        contextPrompt:
          "Anda ingin menguasai keterampilan analisis data dasar dalam 6 minggu dengan waktu luang 30 menit per hari. Semua teman Anda menyarankan membeli kursus video berdurasi 40 jam karena 'itu jalur standar yang diikuti semua orang'.",
        reflectionQuestion:
          'Bagaimana Anda menentukan rencana belajar berdasarkan kendala waktu nyata Anda?',
        options: [
          {
            id: 'td_01_opt_first_principles',
            label: 'Hitung kapasitas nyata (21 jam total) lalu susun proyek praktik mini harian',
            rationaleAnalysis:
              'Anda menggunakan prinsip pertama: menyesuaikan strategi dengan kendala waktu aktual (30 menit x 42 hari = 21 jam) dan kebutuhan retensi aktif.',
            likelyConsequences:
              'Materi lebih terfokus dan langsung diterapkan, meski menuntut Anda memilih sumber terbuka atau silabus ringkas secara mandiri.',
            alternativePerspective:
              'Kurikulum terstruktur dari kursus tetap berguna sebagai peta awal agar Anda tidak bingung menentukan urutan topik.',
            cognitiveBiases: ['Bandwagon Effect', 'Planning Fallacy'],
          },
          {
            id: 'td_01_opt_follow_crowd',
            label: 'Ikuti kursus 40 jam yang sama persis dengan teman agar aman',
            rationaleAnalysis:
              'Anda mengandalkan analogi sosial karena jalur yang populer memberi rasa aman dan panduan siap pakai.',
            likelyConsequences:
              'Secara matematika kursus 40 jam tidak muat dalam 21 jam tanpa dipercepat atau molor, sehingga berisiko berhenti di tengah jalan.',
            alternativePerspective:
              'Mengambil hanya modul inti (misal 15 jam pertama) dari kursus tersebut bisa menggabungkan struktur siap pakai dengan batas waktu Anda.',
            cognitiveBiases: ['Social Proof', 'Optimism Bias'],
          },
          {
            id: 'td_01_opt_collect_resources',
            label: 'Kumpulkan dulu 5 ebook dan 3 playlist video terbaik sebelum mulai',
            rationaleAnalysis:
              'Anda ingin memastikan tidak melewatkan referensi terbaik sebelum mengambil langkah pertama.',
            likelyConsequences:
              'Sering memicu kelelahan memilih (analysis paralysis) dan menunda praktik nyata selama minggu pertama.',
            alternativePerspective:
              'Memilih maksimal satu sumber utama selama 2 minggu pertama memberi umpan balik nyata lebih cepat daripada mengoleksi materi.',
            cognitiveBiases: ['Analysis Paralysis', "Collector's Fallacy"],
          },
        ],
      },
      en: {
        id: 'td_01_en_dec',
        title: 'Designing a 6-Week Learning Plan',
        contextPrompt:
          "You have 30 minutes a day for 6 weeks to learn foundational data analysis. Peers recommend a popular 40-hour video course because 'that is what everyone takes'.",
        reflectionQuestion: 'How do you design your learning path around your real constraints?',
        options: [
          {
            id: 'td_01_opt_first_principles',
            label:
              'Calculate real capacity (~21 hours) and build daily hands-on micro-exercises',
            rationaleAnalysis:
              'You reason from first principles: fitting the method to your true 21-hour budget and prioritizing active recall.',
            likelyConsequences:
              'Higher completion and practical skill transfer, though you must curate a lean syllabus rather than relying on a pre-packaged marathon.',
            alternativePerspective:
              'Borrowing just a syllabus outline from an established course can prevent blind spots while keeping your scope realistic.',
            cognitiveBiases: ['Bandwagon Effect', 'Planning Fallacy'],
          },
          {
            id: 'td_01_opt_follow_crowd',
            label: 'Enroll in the full 40-hour course verbatim because peers vouch for it',
            rationaleAnalysis:
              'Social proof reduces uncertainty and gives you an off-the-shelf path.',
            likelyConsequences:
              '40 hours of passive video will not fit inside 21 total hours, raising the risk of mid-course abandonment.',
            alternativePerspective:
              'Selecting only the foundational 12–15 hours of that course could blend structure with realistic pacing.',
            cognitiveBiases: ['Social Proof', 'Optimism Bias'],
          },
          {
            id: 'td_01_opt_collect_resources',
            label: 'Gather five top textbooks and three playlists first so nothing is missed',
            rationaleAnalysis: 'You aim to optimize resource quality before investing effort.',
            likelyConsequences:
              'Often stalls momentum in comparison shopping before practicing a single problem.',
            alternativePerspective:
              'Committing to one solid open resource for the first two weeks produces real feedback far faster.',
            cognitiveBiases: ['Analysis Paralysis', "Collector's Fallacy"],
          },
        ],
      },
    },
  },
  {
    id: 'td_02',
    categoryId: 'thinking_decision_making',
    orderIndex: 2,
    estimatedMinutes: 5,
    localizations: {
      id: {
        title: 'Mengenali Bias Konfirmasi & Efek Jangkar',
        summaryIntro:
          'Memahami dua jebakan kognitif paling sering dalam menilai informasi baru dan membuat estimasi keputusan.',
        conceptSections: [
          {
            heading: 'Bias Konfirmasi: Mencari Pembenaran, Bukan Kebenaran',
            body: 'Bias konfirmasi terjadi ketika otak kita secara otomatis lebih mudah menerima bukti yang mendukung keyakinan awal, sambil meremehkan atau mengabaikan fakta yang berlawanan. Bahkan orang yang sangat terdidik tetap rentan karena kecerdasan justru dapat dipakai untuk membangun argumen pembenaran yang semakin rapi.',
          },
          {
            heading: 'Efek Jangkar (Anchoring Effect)',
            body: "Angka atau informasi pertama yang kita dengar sering menjadi 'jangkar' psikologis yang menarik penilaian kita selanjutnya, bahkan ketika angka awal itu tidak relevan atau sekadar harga coret pemasaran. Dalam negosiasi atau estimasi proyek, angka pertama diam-diam membentuk batas kewajaran.",
            practicalExample:
              "Sebelum melihat diskon harga 'Rp500.000 menjadi Rp199.000', tentukan dulu nilai manfaat barang tersebut bagi Anda secara terpisah.",
          },
          {
            heading: 'Penawar Praktis dalam Keputusan Penting',
            body: 'Bias kognitif tidak bisa dihapus total hanya dengan niat baik, tetapi dampaknya bisa ditekan dengan prosedur: tuliskan argumen terbaik dari pihak yang tidak sependapat dengan Anda (steel-manning), dan lakukan estimasi angka secara independen sebelum melihat angka pembanding.',
          },
        ],
        keyTakeaways: [
          'Bias konfirmasi membuat kita menyaring bukti agar selaras dengan kesimpulan awal.',
          'Efek jangkar memengaruhi estimasi melalui angka pertama yang muncul.',
          "Gunakan prosedur 'cari alasan mengapa saya bisa salah' sebelum keputusan besar.",
        ],
        references: [
          {
            title: 'Psychology 2e — Thinking, Problem Solving, and Decision Biases',
            source: 'OpenStax',
            license: 'CC BY 4.0',
            url: 'https://openstax.org/books/psychology-2e/pages/7-3-problem-solving',
          },
          {
            title: 'Judgment under Uncertainty: Heuristics and Biases',
            source: 'Tversky & Kahneman (Science, 1974)',
            license: 'Academic Reference',
            url: 'https://www.science.org/doi/10.1126/science.185.4157.1124',
          },
        ],
        reflectionPrompt:
          'Keputusan mana baru-baru ini yang sangat dipengaruhi oleh kesan atau angka pertama yang Anda lihat, dan bukti pembanding apa yang terlewat?',
      },
      en: {
        title: 'Recognizing Confirmation Bias & The Anchoring Effect',
        summaryIntro:
          'Spot two common cognitive traps that distort how we weigh evidence and estimate value or risk.',
        conceptSections: [
          {
            heading: 'Confirmation Bias: Seeking Validation Over Accuracy',
            body: 'Confirmation bias leads us to notice, remember, and trust evidence that supports what we already believe while discounting contradictory facts. High analytical skill alone does not immunize us—it can simply help us rationalize initial instincts more eloquently.',
          },
          {
            heading: 'The Anchoring Effect in Everyday Estimates',
            body: "The first number or framing we encounter acts as a mental anchor that pulls subsequent judgments toward it, even when that anchor is arbitrary—such as inflated 'original prices' next to a discount tag.",
            practicalExample:
              "Before reacting to a '70% off' markdown, decide independently what the item is genuinely worth to your budget and needs.",
          },
          {
            heading: 'Debiasing Habits That Actually Work',
            body: "Awareness alone rarely removes cognitive bias; structured habits work better. Write down the strongest counter-argument to your preferred choice, and form independent estimates before looking at someone else's benchmark.",
          },
        ],
        keyTakeaways: [
          'Confirmation bias filters incoming evidence to protect prior beliefs.',
          'Anchoring skews numerical and risk judgments toward the first reference point.',
          "Structured pre-checks—asking 'what would prove me wrong?'—reduce blind spots.",
        ],
        references: [
          {
            title: 'Psychology 2e — Thinking, Problem Solving, and Decision Biases',
            source: 'OpenStax',
            license: 'CC BY 4.0',
            url: 'https://openstax.org/books/psychology-2e/pages/7-3-problem-solving',
          },
          {
            title: 'Judgment under Uncertainty: Heuristics and Biases',
            source: 'Tversky & Kahneman (Science, 1974)',
            license: 'Academic Reference',
            url: 'https://www.science.org/doi/10.1126/science.185.4157.1124',
          },
        ],
        reflectionPrompt:
          'Recall a recent estimate or purchase shaped by the first number you saw—what independent benchmark would have given you a clearer view?',
      },
    },
    quizQuestions: {
      id: [
        {
          id: 'td_02_id_q1',
          orderIndex: 1,
          questionText: 'Bagaimana bias konfirmasi memengaruhi cara seseorang meneliti suatu topik?',
          options: [
            'Membuat seseorang hanya mencari bukti yang memperkuat keyakinan awalnya',
            'Membuat seseorang melupakan semua pengalaman pribadinya',
            'Mendorong seseorang selalu setuju dengan angka pertama yang muncul',
            'Menjamin seseorang berubah pikiran setiap kali membaca artikel baru',
          ],
          correctOptionIndex: 0,
          explanationText:
            'Bias konfirmasi membuat kita memberi bobot lebih besar pada informasi yang sejalan dengan dugaan awal.',
        },
        {
          id: 'td_02_id_q2',
          orderIndex: 2,
          questionText: 'Contoh paling tepat dari efek jangkar (anchoring effect) adalah...',
          options: [
            "Menilai harga barang 'Rp200.000' terasa murah semata-mata karena tertulis coretan 'Rp800.000'",
            'Membaca dua buku dari penulis berbeda sebelum menyimpulkan',
            'Memeriksa catatan pengeluaran bulanan sebelum berbelanja',
            'Menunda pembelian besar selama 48 jam',
          ],
          correctOptionIndex: 0,
          explanationText:
            "Angka pertama ('Rp800.000') menjadi jangkar psikologis yang membuat angka kedua tampak wajar atau murah.",
        },
        {
          id: 'td_02_id_q3',
          orderIndex: 3,
          questionText:
            'Prosedur apa yang efektif menekan bias konfirmasi sebelum mengambil keputusan penting?',
          options: [
            'Menanyakan pendapat hanya kepada teman yang selalu setuju',
            'Menuliskan alasan terbaik mengapa keputusan awal kita bisa keliru',
            'Mempercepat keputusan agar tidak sempat ragu',
            'Menghapus data pembanding yang membingungkan',
          ],
          correctOptionIndex: 1,
          explanationText:
            "Secara sadar menguji skenario 'mengapa saya bisa salah' memaksa otak mempertimbangkan bukti yang sebelumnya diabaikan.",
        },
      ],
      en: [
        {
          id: 'td_02_en_q1',
          orderIndex: 1,
          questionText: 'How does confirmation bias skew research or evaluation?',
          options: [
            'It nudges us to favor evidence supporting our prior belief and discount counter-evidence',
            'It forces us to anchor on random prices',
            'It prevents people from remembering past mistakes',
            'It makes every new article change our mind instantly',
          ],
          correctOptionIndex: 0,
          explanationText:
            'Confirmation bias selectively filters evidence to defend an existing hypothesis.',
        },
        {
          id: 'td_02_en_q2',
          orderIndex: 2,
          questionText: 'Which situation best demonstrates the anchoring effect?',
          options: [
            'Judging a $60 item as a bargain mainly because a crossed-out $200 price sits beside it',
            'Comparing two independent consumer reports before buying',
            'Calculating monthly budget impact before checkout',
            'Waiting 48 hours before making a non-urgent purchase',
          ],
          correctOptionIndex: 0,
          explanationText:
            'The initial $200 figure anchors perception, making $60 feel like a deal regardless of intrinsic value.',
        },
        {
          id: 'td_02_en_q3',
          orderIndex: 3,
          questionText:
            'Which practical procedure helps counter confirmation bias before major choices?',
          options: [
            'Consulting only peers who already share your conclusion',
            'Writing down the strongest argument for why your initial choice could fail',
            'Deciding in under ten seconds to trust intuition',
            'Ignoring contradictory metrics as statistical noise',
          ],
          correctOptionIndex: 1,
          explanationText:
            'Deliberately articulating the strongest opposing case exposes blind spots.',
        },
      ],
    },
    decisionScenario: {
      id: {
        id: 'td_02_id_dec',
        title: 'Evaluasi Tawaran Kemitraan atau Proyek Baru',
        contextPrompt:
          'Anda sangat antusias dengan tawaran proyek baru yang menjanjikan eksposur besar. Ketika seorang rekan menunjukkan dua kendala anggaran yang mengganjal, Anda langsung merasa rekan tersebut hanya kurang visioner.',
        reflectionQuestion:
          'Bagaimana Anda menguji antusiasme Anda secara objektif tanpa kehilangan keberanian bertindak?',
        options: [
          {
            id: 'td_02_opt_steelman',
            label:
              'Tulis skenario kegagalan anggaran rekan tersebut secara serius lalu cek angkanya',
            rationaleAnalysis:
              'Anda sengaja menahan bias konfirmasi dengan menguji argumen lawan secara jujur sebelum menandatangani komitmen.',
            likelyConsequences:
              'Bisa menunda keputusan beberapa hari, tetapi mengungkap apakah proyek benar-benar layak atau butuh syarat ulang.',
            alternativePerspective:
              'Menguji asumsi kritis tidak berarti bersikap pesimis—justru memperkuat kesiapan jika proyek tetap dijalankan.',
            cognitiveBiases: ['Confirmation Bias', 'Overconfidence Effect'],
          },
          {
            id: 'td_02_opt_anchor_upside',
            label: 'Fokus pada proyeksi keuntungan terbaik karena semua proyek memang berisiko',
            rationaleAnalysis:
              'Anda berpegang pada visi jangka panjang dan angka potensi pendapatan yang pertama kali ditawarkan.',
            likelyConsequences:
              'Keputusan cepat dan penuh semangat, tetapi berisiko menanggung defisit kas jika kendala anggaran rekan terbukti nyata.',
            alternativePerspective:
              'Risiko memang bagian dari usaha, namun membedakan risiko terhitung dan titik buta tetap krusial.',
            cognitiveBiases: ['Anchoring Effect', 'Optimism Bias'],
          },
          {
            id: 'td_02_opt_cancel_all',
            label: 'Langsung batalkan seluruh rencana karena adanya kritik tersebut',
            rationaleAnalysis:
              'Anda bereaksi defensif terhadap ketidakpastian dengan memilih mundur total untuk menghindari kerugian.',
            likelyConsequences:
              'Terhindar dari potensi rugi, tetapi berpeluang melewatkan proyek bagus yang sebenarnya hanya perlu penyesuaian kontrak.',
            alternativePerspective:
              'Kritik anggaran adalah bahan negosiasi atau perbaikan struktur, bukan otomatis tanda bahwa peluang harus dibuang.',
            cognitiveBiases: ['Loss Aversion', 'Zero-Risk Bias'],
          },
        ],
      },
      en: {
        id: 'td_02_en_dec',
        title: 'Evaluating an Exciting Project Proposal',
        contextPrompt:
          'You feel excited about a new project offer promising big visibility. When a teammate flags two budget gaps, your first instinct is to dismiss them as overly cautious.',
        reflectionQuestion:
          'How do you test your own conviction objectively without killing healthy momentum?',
        options: [
          {
            id: 'td_02_opt_steelman',
            label: "Map out your teammate's budget concern seriously and verify the unit numbers",
            rationaleAnalysis:
              'You counteract confirmation bias by steel-manning the counter-argument before committing.',
            likelyConsequences:
              'Adds a short review window while revealing whether the project needs renegotiated terms or a pass.',
            alternativePerspective:
              'Stress-testing assumptions is not pessimism—it improves execution odds if you proceed.',
            cognitiveBiases: ['Confirmation Bias', 'Overconfidence Effect'],
          },
          {
            id: 'td_02_opt_anchor_upside',
            label: 'Anchor on the upside pitch because every meaningful opportunity carries risk',
            rationaleAnalysis:
              'You stay anchored to the headline upside numbers presented at the start.',
            likelyConsequences:
              'Fast momentum, yet high vulnerability to cash shortfalls if the flagged gaps materialize.',
            alternativePerspective:
              'Taking calculated risks differs from ignoring specific verifiable cost gaps.',
            cognitiveBiases: ['Anchoring Effect', 'Optimism Bias'],
          },
          {
            id: 'td_02_opt_cancel_all',
            label: 'Walk away immediately at the first sign of budget criticism',
            rationaleAnalysis:
              'You prioritize avoiding any downside loss over negotiating clearer terms.',
            likelyConsequences:
              'Zero project risk, though you may forfeit viable opportunities that only needed scope adjustments.',
            alternativePerspective:
              'A flagged flaw is often raw material for better terms rather than an automatic rejection.',
            cognitiveBiases: ['Loss Aversion', 'Zero-Risk Bias'],
          },
        ],
      },
    },
  },
];
