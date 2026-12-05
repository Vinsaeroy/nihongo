package com.example.data.curriculum

import com.example.data.model.ExamBlueprint
import com.example.data.model.ExamQuestion
import com.example.data.model.ExamSectionRule

/**
 * Bank soal simulasi resmi lengkap untuk seluruh 6 bidang SSW (Tokutei Ginou / Specified Skilled Worker):
 * 1. SSW Kaigo (介護) — Skills Evaluation Test + Nursing Care Japanese (2 seksi resmi, lulus >= 60% tiap seksi)
 * 2. SSW Pengolahan Makanan (飲食料品製造業) — Sanitasi HACCP Pabrik, Proses Produksi K3, Mutu & Benda Asing (lulus >= 65%)
 * 3. SSW Restoran / Gaishoku (外食業) — Hygiene Control, Food Prep, Customer Service (lulus >= 65%)
 * 4. SSW Pertanian / Nougyou (農業 ASAT) — Budidaya, Pestisida, Greenhouse & K3 (lulus >= 60%)
 * 5. SSW Manufaktur & K3 Pabrik / Seizou (製造) — K3 Darurat, 5S, QC & Ho-Ren-So (lulus >= 65%)
 * 6. SSW Perhotelan / Shukuhaku (宿泊業) — Front Desk, Housekeeping, Hospitality & Keluhan (lulus >= 65%)
 */
object SswExamBank {

    val sswExams: List<ExamBlueprint> = listOf(
        // 1. SSW KAIGO (Perawat Lansia)
        ExamBlueprint(
            examType = "SSW_KAIGO",
            title = "Simulasi SSW Kaigo (介護)",
            shortBadge = "SSW KAIGO",
            description = "Kisi-kisi resmi Nursing Care Skills Evaluation Test (Dasar, Mekanisme Tubuh, Komunikasi, Praktik) & Nursing Care Japanese Test.",
            durationMinutes = 25,
            maxScore = 100,
            passingScore = 60,
            categoryGroup = "SSW",
            officialBlueprintNote = "2 Sesi Resmi Kaigo (Skills ≥ 36/60 & Bahasa Kaigo ≥ 24/40) • Lulus Total ≥ 60/100",
            sectionRules = listOf(
                ExamSectionRule("KAIGO_SKILLS", "Nursing Care Skills (介護技能)", maxScore = 60, passingScore = 36),
                ExamSectionRule("KAIGO_JP", "Nursing Care Japanese (介護日本語)", maxScore = 40, passingScore = 24)
            ),
            questions = listOf(
                ExamQuestion(
                    id = "sk_1",
                    section = "Kaigo Skills",
                    scoringGroup = "KAIGO_SKILLS",
                    subTypeLabel = "Mobilitas & Keselamatan (移動介護)",
                    promptId = "Saat memindahkan lansia dari tempat tidur ke kursi roda (移乗), hal pertama yang WAJIB dicek pada kursi roda adalah:",
                    japanesePrompt = "ベッドから車椅子へ移乗するとき、最初に確認すべきことはどれですか。",
                    options = listOf(
                        "Memastikan rem kursi roda terkunci (ブレーキ確認)",
                        "Langsung mengangkat tubuh lansia dari belakang",
                        "Menaruh bantal di atas pijakan kaki",
                        "Memutar kursi roda menjauhi tempat tidur"
                    ),
                    correctIndex = 0,
                    explanationId = "Selalu kunci rem (ブレーキ) dan naikkan footrest sebelum perpindahan agar kursi roda tidak tergelincir."
                ),
                ExamQuestion(
                    id = "sk_2",
                    section = "Kaigo Skills",
                    scoringGroup = "KAIGO_SKILLS",
                    subTypeLabel = "Bantuan Makan (食事介護)",
                    promptId = "Posisi yang tepat untuk mencegah tersedak (誤嚥) saat membantu lansia makan adalah:",
                    japanesePrompt = "食事介助で誤嚥（ごえん）を防ぐために正しい姿勢はどれですか。",
                    options = listOf(
                        "Berbaring telentang rata",
                        "Duduk sedikit condong ke depan dengan dagu agak menunduk (あごを引く)",
                        "Kepala mendongak ke atas",
                        "Makan sambil berbicara cepat"
                    ),
                    correctIndex = 1,
                    explanationId = "Dagu sedikit menunduk (あごを引く) menutup saluran trakea dan mempermudah makanan masuk ke kerongkongan."
                ),
                ExamQuestion(
                    id = "sk_3",
                    section = "Kaigo Skills",
                    scoringGroup = "KAIGO_SKILLS",
                    subTypeLabel = "Bantuan Berpakaian (身じたく)",
                    promptId = "Saat memakaikan baju pada lansia yang sisi kanannya lumpuh (右片麻痺), prinsip 'Dakken-Chakkan' (脱健着患) berarti:",
                    japanesePrompt = "右側に麻痺がある利用者の着替えで、正しい順番はどれですか。",
                    options = listOf(
                        "Melepas dari sisi kiri (sehat), memakai dari sisi kanan (sakit)",
                        "Melepas dari sisi kanan (sakit), memakai dari sisi kiri (sehat)",
                        "Keduanya dari sisi kanan",
                        "Bebas tergantung arah pintu"
                    ),
                    correctIndex = 0,
                    explanationId = "脱健着患 (Dakken-Chakkan): Lepas mulai dari sisi sehat (kiri), pakai mulai dari sisi lumpuh (kanan)."
                ),
                ExamQuestion(
                    id = "sk_4",
                    section = "Kaigo Skills",
                    scoringGroup = "KAIGO_SKILLS",
                    subTypeLabel = "Prinsip Dasar Kaigo (介護の基本)",
                    promptId = "Apa tujuan utama dari prinsip 'Jiritsu Shien' (自立支援) dalam keperawatan Jepang?",
                    japanesePrompt = "介護の基本「自立支援（じりつしえん）」の意味として正しいものはどれですか。",
                    options = listOf(
                        "Melakukan semua hal untuk lansia meski mereka masih bisa melakukannya",
                        "Mendukung kemandirian dengan memanfaatkan kemampuan yang masih dimiliki lansia",
                        "Membiarkan lansia sendirian tanpa pengawasan",
                        "Mengutamakan kecepatan kerja di atas kenyamanan"
                    ),
                    correctIndex = 1,
                    explanationId = "自立支援 (Jiritsu Shien) berfokus mendukung lansia tetap mandiri menggunakan fungsi tubuh yang tersisa."
                ),
                ExamQuestion(
                    id = "sk_5",
                    section = "Kaigo Skills",
                    scoringGroup = "KAIGO_SKILLS",
                    subTypeLabel = "Mekanisme Tubuh (ボディメカニクス)",
                    promptId = "Agar perawat tidak mengalami nyeri pinggang (腰痛予防) saat membantu lansia berpindah, sikap tubuh yang benar adalah:",
                    japanesePrompt = "介護職員の腰痛を予防するための正しい姿勢はどれですか。",
                    options = listOf(
                        "Berdiri dengan kaki rapat dan membungkukkan punggung saja",
                        "Membuka kaki selebar bahu, menurunkan pusat gravitasi (tekuk lutut), dan merapatkan tubuh ke lansia",
                        "Mengangkat dengan posisi lengan terentang jauh",
                        "Memutar pinggang secara mendadak sambil mengangkat"
                    ),
                    correctIndex = 1,
                    explanationId = "Prinsip Body Mechanics: perlebar bidang tumpu (buka kaki), turunkan pinggul, dan dekatkan pusat gravitasi dengan lansia."
                ),
                ExamQuestion(
                    id = "sk_6",
                    section = "Kaigo Skills",
                    scoringGroup = "KAIGO_SKILLS",
                    subTypeLabel = "Pencegahan Infeksi (感染対策)",
                    promptId = "Saat membersihkan muntahan lansia yang diduga terinfeksi Norovirus, disinfektan yang efektif digunakan adalah:",
                    japanesePrompt = "ノロウイルスによる嘔吐物を処理するときに有効な消毒液はどれですか。",
                    options = listOf(
                        "Air dingin biasa saja",
                        "Larutan natrium hipoklorit (次亜塩素酸ナトリウム / pemutih terkonsentrasi)",
                        "Minyak kayu putih",
                        "Sabun cuci piring wangi"
                    ),
                    correctIndex = 1,
                    explanationId = "Alkohol kurang efektif terhadap Norovirus; standar Kaigo menggunakan 次亜塩素酸ナトリウム (natrium hipoklorit)."
                ),
                ExamQuestion(
                    id = "sk_7",
                    section = "Kaigo Japanese",
                    scoringGroup = "KAIGO_JP",
                    subTypeLabel = "Kosakata Medis Kaigo (介護の言葉)",
                    promptId = "Apa arti istilah medis Kaigo 「褥瘡」(じょくそう)?",
                    japanesePrompt = "介護の言葉「褥瘡（じょくそう）」の意味はどれですか。",
                    options = listOf("Tekanan darah tinggi", "Luka baring / Dekubitus", "Demensia ringan", "Keseleo pergelangan kaki"),
                    correctIndex = 1,
                    explanationId = "褥瘡 (jokusou) adalah luka dekubitus akibat tekanan lama pada posisi tidur yang sama."
                ),
                ExamQuestion(
                    id = "sk_8",
                    section = "Kaigo Japanese",
                    scoringGroup = "KAIGO_JP",
                    subTypeLabel = "Komunikasi Koe-kake (介護の会話)",
                    promptId = "Putar audio perawat berikut! Apa yang ditanyakan kepada lansia?",
                    japanesePrompt = "介護職員は何と言っていますか。",
                    audioScriptJp = "山田さん、お湯の温度はちょうどいいですか。熱かったらすぐ教えてくださいね。",
                    options = listOf(
                        "Menanyakan apakah suhu air mandi sudah pas",
                        "Meminta makan obat sebelum tidur",
                        "Mengajak berjalan di taman",
                        "Menanyakan jadwal kunjungan keluarga"
                    ),
                    correctIndex = 0,
                    explanationId = "お湯の温度はちょうどいいですか = Apakah suhu air panasnya sudah pas?"
                ),
                ExamQuestion(
                    id = "sk_9",
                    section = "Kaigo Japanese",
                    scoringGroup = "KAIGO_JP",
                    subTypeLabel = "Catatan Keperawatan (介護記録)",
                    promptId = "Baca catatan shift Kaigo berikut. Apa kondisi Tuan Sato siang ini?",
                    japanesePrompt = "【介護記録】佐藤様：昼食は主食を全量摂取。食後にむせ込みなし。水分200ml摂取。",
                    options = listOf(
                        "Tidak nafsu makan dan tersedak setelah makan",
                        "Menghabiskan seluruh makanan pokok tanpa tersedak dan minum 200ml air",
                        "Hanya minum air tanpa makan siang",
                        "Demam tinggi setelah makan siang"
                    ),
                    correctIndex = 1,
                    explanationId = "主食を全量摂取 (habis seluruh makanan pokok), むせ込みなし (tidak tersedak), 水分200ml摂取 (minum 200ml)."
                ),
                ExamQuestion(
                    id = "sk_10",
                    section = "Kaigo Japanese",
                    scoringGroup = "KAIGO_JP",
                    subTypeLabel = "Komunikasi Demensia (認知症対応)",
                    promptId = "Lansia penderita demensia berkata 'Saya mau pulang sekarang' padahal sudah di panti. Respon perawat yang benar:",
                    japanesePrompt = "認知症の利用者が「家に帰りたい」と言っています。適切な声かけはどれですか。",
                    options = listOf(
                        "「ここは家じゃありません。絶対に帰れません！」",
                        "「ご自宅が恋しいのですね。少しお茶を飲みながらお話ししましょうか。」",
                        "「さっきも言いましたよ、忘れたんですか。」",
                        "Mengabaikan perkataannya dan pergi meninggalkan ruangan"
                    ),
                    correctIndex = 1,
                    explanationId = "Dalam perawatan demensia, jangan membantah (否定しない). Terima perasaannya dulu lalu alihkan dengan lembut."
                )
            )
        ),

        // 2. SSW PENGOLAHAN MAKANAN (飲食料品製造業 — OTAFF)
        ExamBlueprint(
            examType = "SSW_FOOD_PROC",
            title = "Simulasi SSW Pengolahan Makanan (食品製造)",
            shortBadge = "SSW PANGAN",
            description = "Kisi-kisi resmi OTAFF Inshokuryouhin Seizou: Sanitasi & HACCP Pabrik, Proses Produksi & K3 Mesin, serta Kontrol Mutu & Benda Asing.",
            durationMinutes = 80,
            maxScore = 100,
            passingScore = 65,
            categoryGroup = "SSW",
            officialBlueprintNote = "3 Bidang Resmi OTAFF Pabrik Pangan • Sanitasi HACCP, Produksi K3 & Mutu (Lulus ≥ 65/100)",
            sectionRules = listOf(
                ExamSectionRule("FP_HYGIENE", "Sanitasi & HACCP Pabrik (衛生管理)", maxScore = 40, passingScore = 0),
                ExamSectionRule("FP_PROCESS", "Proses Produksi & K3 (製造・安全)", maxScore = 30, passingScore = 0),
                ExamSectionRule("FP_QUALITY", "Mutu & Benda Asing (品質・異物)", maxScore = 30, passingScore = 0)
            ),
            questions = listOf(
                ExamQuestion(
                    id = "sfp_1",
                    section = "Sanitasi & HACCP",
                    scoringGroup = "FP_HYGIENE",
                    subTypeLabel = "Standar Pakaian Higienis (衛生服)",
                    promptId = "Sebelum masuk ke ruang produksi pabrik makanan, hal wajib pada seragam kerja (衛生服) adalah:",
                    japanesePrompt = "食品工場の作業室に入る前、衛生服の着用で正しいのはどれですか。",
                    options = listOf(
                        "Memastikan rambut tertutup penuh di dalam topi/hairnet dan membersihkan baju dengan roller perekat (粘着ローラー)",
                        "Membiarkan poni rambut keluar agar nyaman melihat",
                        "Menyimpan ponsel pribadi di saku dada seragam",
                        "Menggulung lengan baju kerja di atas siku"
                    ),
                    correctIndex = 0,
                    explanationId = "Rambut adalah penyebab utama 異物混入 (kontaminasi benda asing); tutup penuh dengan hairnet/topi dan pakai 粘着ローラー."
                ),
                ExamQuestion(
                    id = "sfp_2",
                    section = "Sanitasi & HACCP",
                    scoringGroup = "FP_HYGIENE",
                    subTypeLabel = "Kontrol Suhu Sterilisasi (加熱殺菌)",
                    promptId = "Standar umum pemanasan inti makanan (中心温度) untuk memusnahkan bakteri patogen utama di pabrik pangan adalah:",
                    japanesePrompt = "食中毒菌を死滅させるための一般的な加熱基準（中心温度）はどれですか。",
                    options = listOf("55°C selama 10 detik", "75°C atau lebih selama minimal 1 menit", "45°C selama 5 menit", "30°C selama 10 menit"),
                    correctIndex = 1,
                    explanationId = "Standar HACCP Jepang: suhu inti minimal 75°C selama ≥1 menit (85–90°C ≥90 detik untuk Norovirus)."
                ),
                ExamQuestion(
                    id = "sfp_3",
                    section = "Sanitasi & HACCP",
                    scoringGroup = "FP_HYGIENE",
                    subTypeLabel = "Air Shower & Cuci Tangan",
                    promptId = "Fungsi utama melewati 'Air Shower' (エアシャワー) sebelum masuk ruang produksi bersih adalah:",
                    japanesePrompt = "製造室に入る前に「エアシャワー」を通る主な目的はどれですか。",
                    options = listOf(
                        "Meniup dan membersihkan debu serta rambut halus yang masih menempel di seragam",
                        "Mengeringkan makanan yang baru dicuci",
                        "Mendinginkan suhu badan saat musim panas saja",
                        "Menggantikan kewajiban mencuci tangan dengan sabun"
                    ),
                    correctIndex = 0,
                    explanationId = "Air shower membantu membersihkan debu/rambut di seragam setelah roller perekat, tetapi TIDAK menggantikan cuci tangan."
                ),
                ExamQuestion(
                    id = "sfp_4",
                    section = "Sanitasi & HACCP",
                    scoringGroup = "FP_HYGIENE",
                    subTypeLabel = "Pengendalian Hama Pabrik",
                    promptId = "Salah satu langkah penting mencegah serangga/tikus (防虫・防鼠) masuk ke pabrik makanan adalah:",
                    japanesePrompt = "食品工場で害虫やねずみの侵入を防ぐための正しい対策はどれですか。",
                    options = listOf(
                        "Membiarkan pintu luar pabrik terbuka lebar sepanjang shift",
                        "Menutup rapat pintu/celah, menjaga kebersihan saluran air (排水溝), dan membuang sampah tertutup",
                        "Menumpuk kardus bahan mentah tepat di depan pintu bersih",
                        "Menyimpan sisa makanan terbuka di lantai semalaman"
                    ),
                    correctIndex = 1,
                    explanationId = "Tutup pintu rapat, bersihkan saluran air, dan hindari kardus kotor masuk zona bersih untuk mencegah hama."
                ),
                ExamQuestion(
                    id = "sfp_5",
                    section = "Produksi & K3",
                    scoringGroup = "FP_PROCESS",
                    subTypeLabel = "K3 Konveyor & Mesin",
                    promptId = "Saat bahan makanan tersangkut di ban berjalan (ベルトコンベア) yang masih bergerak, tindakan yang benar adalah:",
                    japanesePrompt = "動いているベルトコンベアに食品や袋が挟まったとき、正しい対応はどれですか。",
                    options = listOf(
                        "Langsung menariknya dengan tangan saat konveyor berjalan",
                        "Menekan tombol berhenti/darurat untuk menghentikan mesin total lalu melapor leader",
                        "Mendorongnya dengan pisau baja sambil berjalan",
                        "Membiarkannya sampai mesin rusak sendiri"
                    ),
                    correctIndex = 1,
                    explanationId = "Prinsip K3 pabrik pangan: 止める (hentikan mesin), 呼ぶ (panggil leader), 待つ (tunggu instruksi) agar tangan tidak terjepit."
                ),
                ExamQuestion(
                    id = "sfp_6",
                    section = "Produksi & K3",
                    scoringGroup = "FP_PROCESS",
                    subTypeLabel = "Kontrol Suhu Ruang Dingin",
                    promptId = "Mengapa suhu ruang pengolahan bento/daging di pabrik makanan Jepang dijaga dingin (sekitar 10–15°C atau ruang dingin ≤10°C)?",
                    japanesePrompt = "食品工場の作業場や冷蔵庫を低温に保つ主な理由はどれですか。",
                    options = listOf(
                        "Menekan perkembangbiakan bakteri perusak dan bakteri penyebab keracunan makanan",
                        "Supaya mesin pengemas bekerja lebih lambat",
                        "Agar pekerja tidak perlu memakai sarung tangan",
                        "Karena semua bakteri langsung mati pada suhu 10°C"
                    ),
                    correctIndex = 0,
                    explanationId = "Suhu dingin menghambat pertumbuhan bakteri (増やさない), bukan membunuhnya; tetap wajib sanitasi dan pemanasan tepat."
                ),
                ExamQuestion(
                    id = "sfp_7",
                    section = "Produksi & K3",
                    scoringGroup = "FP_PROCESS",
                    subTypeLabel = "Pencatatan Produksi (記録)",
                    promptId = "Jika suhu kulkas penyimpanan ternyata naik melewati batas standar pada pengecekan pagi, tindakan yang benar adalah:",
                    japanesePrompt = "冷蔵庫の温度が基準より高くなっていることに気づいたとき、どうすべきですか。",
                    options = listOf(
                        "Tetap menulis angka normal palsu agar tidak dimarahi",
                        "Mencatat suhu sebenarnya dan segera melaporkan ke pemimpin lini (報連相)",
                        "Membiarkan pintu kulkas terbuka lebih lebar",
                        "Menunggu hingga besok untuk melihat apakah turun sendiri"
                    ),
                    correctIndex = 1,
                    explanationId = "Pemalsuan catatan HACCP adalah pelanggaran serius; catat fakta sebenarnya dan segera lakukan 報連相."
                ),
                ExamQuestion(
                    id = "sfp_8",
                    section = "Mutu & Benda Asing",
                    scoringGroup = "FP_QUALITY",
                    subTypeLabel = "Inspeksi Detektor Logam",
                    promptId = "Alat yang digunakan di akhir lini pengemasan pabrik makanan untuk mendeteksi serpihan besi atau baja tahan karat adalah:",
                    japanesePrompt = "包装された製品の中に金属片が混入していないか検査する機械はどれですか。",
                    options = listOf("金属探知機 (Detektor Logam)", "エアコン (Pendingin Udara)", "電子レンジ (Microwave)", "冷蔵庫 (Kulkas)"),
                    correctIndex = 0,
                    explanationId = "金属探知機 (kinzoku tanchiki) dan X線異物検査機 adalah perangkat CCP utama untuk mencegah kontaminasi benda asing."
                ),
                ExamQuestion(
                    id = "sfp_9",
                    section = "Mutu & Benda Asing",
                    scoringGroup = "FP_QUALITY",
                    subTypeLabel = "Pengecekan Tanggal Kemasan",
                    promptId = "Saat bertugas mengecek cetakan tanggal kedaluwarsa (賞味期限印字) di lini kemasan, hal yang wajib diperiksa adalah:",
                    japanesePrompt = "商品の「賞味期限印字」のチェックで確認すべき点はどれですか。",
                    options = listOf(
                        "Tanggal benar sesuai jadwal produksi, cetak jelas tidak buram, dan posisinya tepat",
                        "Hanya warna plastik kemasannya saja",
                        "Tidak perlu dicek setelah produk pertama selesai",
                        "Boleh dibiarkan jika 1 digit angka terpotong"
                    ),
                    correctIndex = 0,
                    explanationId = "Tanggal salah atau buram dapat mengakibatkan produk ditarik massal (リコール) dari pasaran."
                ),
                ExamQuestion(
                    id = "sfp_10",
                    section = "Mutu & Benda Asing",
                    scoringGroup = "FP_QUALITY",
                    subTypeLabel = "Pencegahan Kontaminasi Alergen",
                    promptId = "Bila ada bahan mengandung telur atau gandum (alergen wajib) di pabrik, cara penyimpanannya yang tepat adalah:",
                    japanesePrompt = "アレルゲン（卵・小麦など）を含む原材料の保管方法として正しいのはどれですか。",
                    options = listOf(
                        "Dipisahkan tempatnya, diberi label jelas, dan wadah/sendok takarnya dibedakan dari bahan lain",
                        "Dicampur terbuka dalam satu rak bersama bahan non-alergen",
                        "Disimpan tanpa penutup di bawah rak tepung gandum",
                        "Menggunakan timbangan yang sama tanpa dibersihkan"
                    ),
                    correctIndex = 0,
                    explanationId = "Pemisahan penyimpanan, pelabelan warna jelas, dan pemisahan alat takar mencegah kontaminasi alergen (アレルゲン混入)."
                )
            )
        ),

        // 3. SSW GAISHOKU (Restoran & F&B)
        ExamBlueprint(
            examType = "SSW_FOOD",
            title = "Simulasi SSW Restoran (外食業)",
            shortBadge = "SSW FOOD",
            description = "Kisi-kisi resmi OTAFF Gaishoku: Manajemen Sanitasi HACCP, Preparasi Makanan, dan Pelayanan Pelanggan (Sekkyaku).",
            durationMinutes = 25,
            maxScore = 100,
            passingScore = 65,
            categoryGroup = "SSW",
            officialBlueprintNote = "3 Bidang Resmi OTAFF Gaishoku • Sanitasi, Preparasi & Layanan (Lulus ≥ 65/100)",
            sectionRules = listOf(
                ExamSectionRule("FOOD_HYGIENE", "Sanitasi & HACCP (衛生管理)", maxScore = 40, passingScore = 0),
                ExamSectionRule("FOOD_PREP", "Preparasi Masakan (飲食物調理)", maxScore = 30, passingScore = 0),
                ExamSectionRule("FOOD_SERVICE", "Pelayanan Pelanggan (接客全般)", maxScore = 30, passingScore = 0)
            ),
            questions = listOf(
                ExamQuestion(
                    id = "sf_1",
                    section = "Hygiene Control",
                    scoringGroup = "FOOD_HYGIENE",
                    subTypeLabel = "HACCP & Suhu Masak",
                    promptId = "Untuk membunuh bakteri berbahaya seperti Campylobacter & Salmonella, suhu inti daging wajib dipanaskan minimal:",
                    japanesePrompt = "食中毒を防ぐため、肉の中心温度と加熱時間の基準はどれですか。",
                    options = listOf("50°C selama 30 detik", "75°C atau lebih selama minimal 1 menit", "60°C selama 10 detik", "40°C selama 5 menit"),
                    correctIndex = 1,
                    explanationId = "Standar resmi HACCP Jepang: suhu inti minimal 75°C selama >= 1 menit (untuk Norovirus pada kerang: 85–90°C selama >= 90 detik)."
                ),
                ExamQuestion(
                    id = "sf_2",
                    section = "Hygiene Control",
                    scoringGroup = "FOOD_HYGIENE",
                    subTypeLabel = "Zona Bahaya Bakteri",
                    promptId = "Apa kisaran suhu zona bahaya (危険温度帯) di mana bakteri berkembang biak paling cepat?",
                    japanesePrompt = "細菌が最も増えやすい「危険温度帯」はどれですか。",
                    options = listOf("-18°C sampai 0°C", "10°C sampai 60°C", "75°C sampai 100°C", "0°C sampai 4°C"),
                    correctIndex = 1,
                    explanationId = "Zona bahaya pertumbuhan bakteri adalah 10°C–60°C. Makanan dingin wajib <=10°C, panas >=65°C."
                ),
                ExamQuestion(
                    id = "sf_3",
                    section = "Hygiene Control",
                    scoringGroup = "FOOD_HYGIENE",
                    subTypeLabel = "3 Prinsip Cegah Keracunan",
                    promptId = "Apa 3 prinsip pencegahan keracunan makanan bakteri (食中毒予防の三原則)?",
                    japanesePrompt = "細菌性食中毒予防の三原則として正しい組み合わせはどれですか。",
                    options = listOf(
                        "Jangan tempelkan (つけない) • Jangan biakkan (増やさない) • Musnahkan (やっつける)",
                        "Cuci • Goreng • Sajikan",
                        "Beli murah • Simpan lama • Jual cepat",
                        "Dinginkan • Bekukan • Cairkan ulang"
                    ),
                    correctIndex = 0,
                    explanationId = "3 prinsip wajib ujian Gaishoku: つけない (jangan mengontaminasi), 増やさない (simpan di suhu aman), やっつける (panaskan tuntas)."
                ),
                ExamQuestion(
                    id = "sf_4",
                    section = "Hygiene Control",
                    scoringGroup = "FOOD_HYGIENE",
                    subTypeLabel = "Kontaminasi Silang (交差汚染)",
                    promptId = "Tindakan paling tepat untuk mencegah kontaminasi silang (交差汚染) di dapur adalah:",
                    japanesePrompt = "交差汚染（こうさおせん）を防ぐための正しい方法はどれですか。",
                    options = listOf(
                        "Memotong salad langsung di talenan bekas daging ayam mentah",
                        "Memisahkan pisau dan talenan khusus bahan mentah dengan makanan siap saji",
                        "Menaruh daging mentah di rak paling atas kulkas",
                        "Mengelap semua meja dengan satu kain basah tanpa dicuci"
                    ),
                    correctIndex = 1,
                    explanationId = "Pisahkan alat masak (まな板・包丁) untuk bahan mentah dan matang, serta simpan daging mentah di rak bawah."
                ),
                ExamQuestion(
                    id = "sf_5",
                    section = "Food Prep",
                    scoringGroup = "FOOD_PREP",
                    subTypeLabel = "Penyimpanan Bahan (先入れ先出し)",
                    promptId = "Mengapa prinsip FIFO (先入れ先出し / Saki-ire Saki-dashi) diterapkan di gudang dapur?",
                    japanesePrompt = "食材保管の「先入れ先出し」の意味はどれですか。",
                    options = listOf(
                        "Memasak bahan termahal terlebih dahulu",
                        "Menggunakan bahan yang lebih dulu masuk agar tidak kedaluwarsa",
                        "Membuang semua bahan setiap malam",
                        "Menyimpan bahan mentah di atas makanan matang"
                    ),
                    correctIndex = 1,
                    explanationId = "先入れ先出し (First In First Out) memastikan bahan yang masuk lebih awal dipakai terlebih dahulu."
                ),
                ExamQuestion(
                    id = "sf_6",
                    section = "Food Prep",
                    scoringGroup = "FOOD_PREP",
                    subTypeLabel = "Pencairan Bahan Beku (解凍)",
                    promptId = "Cara mencairkan (thawing) daging beku yang paling aman secara higienis adalah:",
                    japanesePrompt = "冷凍肉を衛生的に解凍する正しい方法はどれですか。",
                    options = listOf(
                        "Dibiarkan di suhu ruang dapur semalaman",
                        "Dicairkan perlahan di dalam lemari pendingin (冷蔵庫内解凍) atau air mengalir dingin",
                        "Direndam dalam air panas 50°C selama 2 jam",
                        "Diletakkan di dekat kompor yang menyala"
                    ),
                    correctIndex = 1,
                    explanationId = "Pencairan di dalam kulkas (<=10°C) mencegah permukaan daging masuk ke zona bahaya pertumbuhan bakteri."
                ),
                ExamQuestion(
                    id = "sf_7",
                    section = "Food Prep",
                    scoringGroup = "FOOD_PREP",
                    subTypeLabel = "Keselamatan Pisau & Api",
                    promptId = "Saat membawa pisau dapur berjalan melewati rekan kerja di dapur, posisi yang benar adalah:",
                    japanesePrompt = "厨房で包丁を持って歩くときの正しい持ち方はどれですか。",
                    options = listOf(
                        "Ujung pisau menghadap ke depan sambil berlari",
                        "Ujung mata pisau mengarah ke bawah rapat di samping kaki sambil memberi aba-aba",
                        "Diangkat setinggi bahu",
                        "Diselipkan di saku celemek"
                    ),
                    correctIndex = 1,
                    explanationId = "Bawa pisau dengan mata pisau menghadap ke bawah/belakang rapat ke tubuh dan beri suara peringatan ('通ります')."
                ),
                ExamQuestion(
                    id = "sf_8",
                    section = "Customer Service",
                    scoringGroup = "FOOD_SERVICE",
                    subTypeLabel = "Penanganan Alergi (食物アレルギー)",
                    promptId = "Pelanggan bertanya apakah menu mengandung udang karena alergi. Tindakan staf yang benar:",
                    japanesePrompt = "お客様から「この料理にエビは入っていますか」と聞かれました。正しい対応は？",
                    options = listOf(
                        "Menjawab 'mungkin tidak ada' berdasarkan perkiraan",
                        "Memastikan secara akurat ke dapur/daftar alergen sebelum menjawab",
                        "Menyuruh pelanggan mencicipi sedikit dulu",
                        "Mengatakan semua menu aman"
                    ),
                    correctIndex = 1,
                    explanationId = "Udang (えび) termasuk 8 alergen wajib lapor di Jepang; wajib pastikan akurat ke daftar bahan/koki."
                ),
                ExamQuestion(
                    id = "sf_9",
                    section = "Customer Service",
                    scoringGroup = "FOOD_SERVICE",
                    subTypeLabel = "Choukai Pesanan Pelanggan",
                    promptId = "Putar audio pesanan pelanggan berikut! Apa yang diminta pelanggan?",
                    japanesePrompt = "お客様の注文を聞いて答えてください。",
                    audioScriptJp = "すみません、ランチセットを二つお願いします。一つはご飯少なめで、飲み物は両方ともアイスコーヒーにしてください。",
                    options = listOf(
                        "2 set makan siang, satu porsi nasi sedikit, 2 es kopi",
                        "1 set makan siang dan 2 teh hangat",
                        "2 set makan siang, nasi porsi besar semua",
                        "Membatalkan pesanan es kopi"
                    ),
                    correctIndex = 0,
                    explanationId = "ランチセットを二つ (2 lunch set), 一つはご飯少なめ (1 nasi sedikit), 両方ともアイスコーヒー (keduanya es kopi)."
                ),
                ExamQuestion(
                    id = "sf_10",
                    section = "Customer Service",
                    scoringGroup = "FOOD_SERVICE",
                    subTypeLabel = "Penanganan Keluhan (クレーム対応)",
                    promptId = "Jika pesanan pelanggan datang terlambat atau salah menu, langkah pertama yang tepat adalah:",
                    japanesePrompt = "お客様の注文と違う料理を出してしまいました。最初の対応は？",
                    options = listOf(
                        "Menyalahkan dapur di depan pelanggan",
                        "Segera meminta maaf dengan tulus ('大変申し訳ございません'), menarik piring, dan segera menyiapkan pesanan yang benar",
                        "Meminta pelanggan tetap memakan menu yang salah",
                        "Diam saja dan pergi ke belakang"
                    ),
                    correctIndex = 1,
                    explanationId = "Prinsip layanan Jepang: segera minta maaf dengan sopan (お詫び), dengarkan pelanggan, dan segera perbaiki."
                )
            )
        ),

        // 3. SSW NOUGYOU (Pertanian & Peternakan — ASAT)
        ExamBlueprint(
            examType = "SSW_AGRI",
            title = "Simulasi SSW Pertanian (農業 ASAT)",
            shortBadge = "SSW TANI",
            description = "Kisi-kisi resmi ASAT (Agriculture Skill Assessment Test): budidaya tanaman, pestisida & pupuk, rumah kaca, dan K3 pertanian.",
            durationMinutes = 25,
            maxScore = 100,
            passingScore = 60,
            categoryGroup = "SSW",
            officialBlueprintNote = "Ujian Resmi ASAT Pertanian • Budidaya, Pestisida, Greenhouse & K3 (Lulus ≥ 60/100)",
            sectionRules = listOf(
                ExamSectionRule("AGRI_CROP", "Budidaya & Tanah (栽培管理)", maxScore = 50, passingScore = 0),
                ExamSectionRule("AGRI_SAFE", "Pestisida & K3 Pertanian (安全・農薬)", maxScore = 50, passingScore = 0)
            ),
            questions = listOf(
                ExamQuestion(
                    id = "sa_1",
                    section = "Budidaya",
                    scoringGroup = "AGRI_CROP",
                    subTypeLabel = "Tiga Unsur Utama Pupuk (肥料の三要素)",
                    promptId = "Tiga unsur hara makro utama dalam pupuk (肥料の三要素) adalah:",
                    japanesePrompt = "肥料の三要素（さんようそ）の組み合わせとして正しいものはどれですか。",
                    options = listOf(
                        "Nitrogen (窒素 N) • Fosfor (リン酸 P) • Kalium (カリウム K)",
                        "Garam • Gula • Cuka",
                        "Besi • Emas • Perak",
                        "Oksigen • Helium • Neon"
                    ),
                    correctIndex = 0,
                    explanationId = "Soal wajib ASAT: 窒素 (N - daun), リン酸 (P - bunga/buah), カリウム (K - akar)."
                ),
                ExamQuestion(
                    id = "sa_2",
                    section = "Budidaya",
                    scoringGroup = "AGRI_CROP",
                    subTypeLabel = "Pengaturan Rumah Kaca (ビニールハウス)",
                    promptId = "Mengapa ventilasi (換気 / kanki) pada rumah kaca (ビニールハウス) sangat penting di siang hari cerah?",
                    japanesePrompt = "晴れた日の昼間にビニールハウスを換気（かんき）する主な理由は？",
                    options = listOf(
                        "Agar suhu dan kelembapan di dalam tidak terlalu tinggi serta menyuplai CO₂ bagi tanaman",
                        "Supaya rumput liar tumbuh lebih cepat",
                        "Agar hama serangga bisa masuk bebas",
                        "Untuk memadamkan lampu listrik"
                    ),
                    correctIndex = 0,
                    explanationId = "Ventilasi mencegah suhu ekstrem/penyakit jamur akibat lembap berlebih dan menjaga sirkulasi CO₂ untuk fotosintesis."
                ),
                ExamQuestion(
                    id = "sa_3",
                    section = "Budidaya",
                    scoringGroup = "AGRI_CROP",
                    subTypeLabel = "Penyakit & Gulma (病害虫・雑草)",
                    promptId = "Apa tujuan utama penyiangan gulma (除草 / josou) di lahan pertanian?",
                    japanesePrompt = "畑で除草（じょそう）を行う理由として正しいものはどれですか。",
                    options = listOf(
                        "Mencegah perebutan nutrisi/cahaya dan mengurangi sarang hama penyakit",
                        "Menambah berat tanah agar keras",
                        "Mengurangi hasil panen",
                        "Menghambat penyerapan air hujan"
                    ),
                    correctIndex = 0,
                    explanationId = "Gulma merebut pupuk, air, cahaya matahari, serta menjadi tempat berkembang biak hama serangga."
                ),
                ExamQuestion(
                    id = "sa_4",
                    section = "Budidaya",
                    scoringGroup = "AGRI_CROP",
                    subTypeLabel = "Pemupukan Dasar vs Susulan",
                    promptId = "Dalam istilah pertanian Jepang, pupuk yang diberikan SEBELUM menanam bibit disebut:",
                    japanesePrompt = "種まきや植え付けの前に与える肥料を何と言いますか。",
                    options = listOf("元肥 (もとごえ / Motogoe)", "追肥 (ついひ / Tsuihi)", "収穫 (しゅうかく)", "出荷 (しゅっか)"),
                    correctIndex = 0,
                    explanationId = "元肥 (motogoe) = pupuk dasar sebelum tanam; 追肥 (tsuihi) = pupuk susulan selama pertumbuhan."
                ),
                ExamQuestion(
                    id = "sa_5",
                    section = "Budidaya",
                    scoringGroup = "AGRI_CROP",
                    subTypeLabel = "Pascapanen & Pengiriman (出荷)",
                    promptId = "Setelah memanen sayuran daun (seperti bayam/selada) di musim panas, penanganan terbaik sebelum pengiriman adalah:",
                    japanesePrompt = "夏に葉物野菜を収穫した後、鮮度を保つための正しい管理は？",
                    options = listOf(
                        "Dijemur langsung di bawah matahari terik",
                        "Segera didinginkan di ruang sejuk/pre-cooling (予冷) agar tetap segar",
                        "Ditumpuk rapat di ruang mesin panas",
                        "Disimpan di dekat bahan bakar traktor"
                    ),
                    correctIndex = 1,
                    explanationId = "予冷 (yorei / pre-cooling) menurunkan suhu panas lapangan sayuran segera setelah panen."
                ),
                ExamQuestion(
                    id = "sa_6",
                    section = "Pestisida & K3",
                    scoringGroup = "AGRI_SAFE",
                    subTypeLabel = "Penggunaan Pestisida Aman (農薬散布)",
                    promptId = "Saat menyemprot pestisida (農薬), arah berdiri pekerja terhadap angin yang benar adalah:",
                    japanesePrompt = "農薬を散布するとき、風に対してどの位置に立つべきですか。",
                    options = listOf(
                        "Menghadap angin agar kabut menyemprot ke wajah",
                        "Membelakangi arah angin (風上 / dari sisi hulu angin) agar semprotan menjauh dari tubuh",
                        "Bebas tanpa masker",
                        "Menyemprot saat badai kencang"
                    ),
                    correctIndex = 1,
                    explanationId = "Selalu semprot dari sisi 風上 (kazakami / hulu angin) sambil memakai masker, kacamata pelindung, dan sarung tangan."
                ),
                ExamQuestion(
                    id = "sa_7",
                    section = "Pestisida & K3",
                    scoringGroup = "AGRI_SAFE",
                    subTypeLabel = "Aturan Label Pestisida",
                    promptId = "Mengapa wajib mematuhi 'masa tunggu sebelum panen' (使用時期) pada label pestisida?",
                    japanesePrompt = "農薬ラベルの「収穫前日数（使用時期）」を守る理由はどれですか。",
                    options = listOf(
                        "Agar residu pestisida pada hasil panen tidak melebihi batas aman pangan",
                        "Agar warna botol tidak pudar",
                        "Supaya pestisida cepat habis",
                        "Agar tanah menjadi kering"
                    ),
                    correctIndex = 0,
                    explanationId = "Kepatuhan dosis, pengenceran, dan masa tunggu panen mencegah residu pestisida berbahaya bagi konsumen."
                ),
                ExamQuestion(
                    id = "sa_8",
                    section = "Pestisida & K3",
                    scoringGroup = "AGRI_SAFE",
                    subTypeLabel = "Pencegahan Heatstroke (熱中症予防)",
                    promptId = "Tindakan paling tepat mencegah heatstroke (熱中症) saat bekerja di kebun musim panas:",
                    japanesePrompt = "夏の農作業で熱中症を防ぐための正しい対策はどれですか。",
                    options = listOf(
                        "Menunggu sampai sangat haus baru minum air",
                        "Minum air & garam/elektrolit secara berkala, istirahat di tempat teduh, dan pakai topi",
                        "Memakai jaket tebal kedap udara",
                        "Bekerja nonstop tanpa istirahat di siang terik"
                    ),
                    correctIndex = 1,
                    explanationId = "Minum air dan asupan garam (水分・塩分補給) secara rutin SEBELUM merasa haus mencegah heatstroke."
                ),
                ExamQuestion(
                    id = "sa_9",
                    section = "Pestisida & K3",
                    scoringGroup = "AGRI_SAFE",
                    subTypeLabel = "Keselamatan Mesin Pertanian",
                    promptId = "Jika pisau mesin pemotong rumput atau traktor tersangkut ranting, langkah pertama yang wajib dilakukan adalah:",
                    japanesePrompt = "草刈り機やトラクターに草が絡まったとき、最初にすべきことは？",
                    options = listOf(
                        "Menarik ranting dengan tangan saat mesin menyala",
                        "Mematikan mesin total (エンジンを止める) dan menunggu pisau berhenti berputar sepenuhnya",
                        "Menambah gas mesin",
                        "Menendang bagian pisau dengan sepatu"
                    ),
                    correctIndex = 1,
                    explanationId = "Wajib matikan mesin (エンジン停止) sebelum membersihkan bagian bergerak apa pun."
                ),
                ExamQuestion(
                    id = "sa_10",
                    section = "Pestisida & K3",
                    scoringGroup = "AGRI_SAFE",
                    subTypeLabel = "Choukai Instruksi Kebun",
                    promptId = "Putar audio instruksi mandor kebun berikut! Tugas apa yang dilakukan hari ini?",
                    japanesePrompt = "今日の作業内容を聞いて答えてください。",
                    audioScriptJp = "おはようございます。今日は午前中にハウスのトマトを収穫して、赤いものだけ緑のコンテナに入れてください。午後は草取りをします。",
                    options = listOf(
                        "Pagi panen tomat merah ke kontainer hijau, siang menyiangi rumput",
                        "Pagi menyemprot pestisida, siang mencuci traktor",
                        "Pagi menanam padi, siang memanen kubis",
                        "Libur sepanjang hari karena hujan"
                    ),
                    correctIndex = 0,
                    explanationId = "午前中にトマトを収穫 (pagi panen tomat merah ke kontainer hijau), 午後は草取り (siang mencabut rumput)."
                )
            )
        ),

        // 4. SSW SEIZOU (Manufaktur & K3 Pabrik)
        ExamBlueprint(
            examType = "SSW_TECH",
            title = "Simulasi SSW Pabrik & K3 (製造)",
            shortBadge = "SSW PABRIK",
            description = "Kisi-kisi resmi SSW Bidang Industri Manufaktur: Keselamatan K3, 5S, QC Inspeksi, Ho-Ren-So, dan Choukai instruksi lini.",
            durationMinutes = 25,
            maxScore = 100,
            passingScore = 65,
            categoryGroup = "SSW",
            officialBlueprintNote = "Ujian SSW Manufaktur • K3 Darurat, 5S, QC & Ho-Ren-So (Lulus ≥ 65/100)",
            sectionRules = listOf(
                ExamSectionRule("TECH_SAFETY", "Keselamatan Kerja K3 (安全衛生)", maxScore = 50, passingScore = 0),
                ExamSectionRule("TECH_QC", "5S, QC & Komunikasi Kerja (品質・報連相)", maxScore = 50, passingScore = 0)
            ),
            questions = listOf(
                ExamQuestion(
                    id = "st_1",
                    section = "Keselamatan K3",
                    scoringGroup = "TECH_SAFETY",
                    subTypeLabel = "Prosedur Darurat Mesin",
                    promptId = "Apa yang harus dilakukan PERTAMA KALI jika mesin produksi mengalami macet/abnormalitas?",
                    japanesePrompt = "機械に異常が起きたとき、最初にすべきことはどれですか。",
                    options = listOf(
                        "Memasukkan tangan untuk menarik bahan saat mesin masih menyala",
                        "Menekan tombol stop/matikan mesin lalu lapor ke atasan (止める・呼ぶ・待つ)",
                        "Membiarkannya dan pindah ke lini lain",
                        "Memperbaiki sendiri tanpa izin supervisor"
                    ),
                    correctIndex = 1,
                    explanationId = "Prinsip emas K3 pabrik Jepang: 止める (Matikan), 呼ぶ (Panggil atasan), 待つ (Tunggu instruksi)."
                ),
                ExamQuestion(
                    id = "st_2",
                    section = "Keselamatan K3",
                    scoringGroup = "TECH_SAFETY",
                    subTypeLabel = "Keselamatan Mesin Putar",
                    promptId = "Mengapa sarung tangan kain (軍手 / gunte) DILARANG saat mengoperasikan mesin bor berputar (ボール盤)?",
                    japanesePrompt = "回転する機械（ボール盤など）を使うとき、軍手を使ってはいけない理由は？",
                    options = listOf(
                        "Karena cepat kotor oleh oli",
                        "Karena berisiko terlilit masuk ke putaran mesin (巻き込まれ事故)",
                        "Karena harganya mahal",
                        "Karena terlalu licin saat mengetik"
                    ),
                    correctIndex = 1,
                    explanationId = "巻き込まれ (terlilit mesin berputar) adalah kecelakaan paling berbahaya di industri manufaktur."
                ),
                ExamQuestion(
                    id = "st_3",
                    section = "Keselamatan K3",
                    scoringGroup = "TECH_SAFETY",
                    subTypeLabel = "Hiyari Hatto (ヒヤリハット)",
                    promptId = "Apa tujuan utama melaporkan insiden 'Hiyari Hatto' (nyaris celaka) meski belum terjadi cedera?",
                    japanesePrompt = "けががなくても「ヒヤリハット」を共有する目的はどれですか。",
                    options = listOf(
                        "Untuk menghukum pekerja yang ceroboh",
                        "Mencegah kecelakaan besar di masa depan melalui perbaikan bahaya sejak dini",
                        "Menambah pekerjaan administrasi",
                        "Menunda jam pulang kerja"
                    ),
                    correctIndex = 1,
                    explanationId = "Berdasarkan Hukum Heinrich (1:29:300), menangani 300 kejadian nyaris celaka mencegah 1 kecelakaan fatal."
                ),
                ExamQuestion(
                    id = "st_4",
                    section = "Keselamatan K3",
                    scoringGroup = "TECH_SAFETY",
                    subTypeLabel = "APD & Pelindung (保護具)",
                    promptId = "Pekerjaan menggerinda logam yang memercikkan serpihan (グラインダー作業) WAJIB mengenakan:",
                    japanesePrompt = "火花や切粉が飛ぶグラインダー作業で、目を守るために着用する保護具は？",
                    options = listOf("Kacamata pelindung (保護メガネ)", "Kacamata hitam santai", "Sandal terbuka", "Topi kain biasa"),
                    correctIndex = 0,
                    explanationId = "保護メガネ (kacamata safety) melindungi mata dari percikan api dan gram logam."
                ),
                ExamQuestion(
                    id = "st_5",
                    section = "Keselamatan K3",
                    scoringGroup = "TECH_SAFETY",
                    subTypeLabel = "Keselamatan Forklift",
                    promptId = "Saat berjalan di jalur pabrik tempat forklift melintas, aturan keselamatan yang wajib dipatuhi adalah:",
                    japanesePrompt = "フォークリフトが通る工場内の通路を歩くとき、正しい行動は？",
                    options = listOf(
                        "Berjalan di jalur khusus pejalan kaki (歩道) dan berhenti/menengok kiri-kanan di persimpangan",
                        "Berjalan sambil menatap layar HP di jalur forklift",
                        "Berlari menyeberang tepat di belakang forklift yang mundur",
                        "Menumpang di garpu forklift"
                    ),
                    correctIndex = 0,
                    explanationId = "Selalu gunakan jalur pejalan kaki dan lakukan 指差し確認 (tunjuk & lihat kanan-kiri) di persimpangan."
                ),
                ExamQuestion(
                    id = "st_6",
                    section = "5S & QC",
                    scoringGroup = "TECH_QC",
                    subTypeLabel = "Budaya Kerja 5S (整理)",
                    promptId = "Dalam budaya kerja 5S Jepang, apa arti 「整理」(せいり / Seiri)?",
                    japanesePrompt = "5S活動の「整理（せいり）」の意味はどれですか。",
                    options = listOf(
                        "Memisahkan barang yang perlu dan tidak perlu, lalu menyingkirkan yang tidak perlu",
                        "Menyapu lantai pabrik setiap pagi",
                        "Memakai helm pengaman",
                        "Mencatat jam lembur karyawan"
                    ),
                    correctIndex = 0,
                    explanationId = "整理 (Seiri) = memilah barang perlu vs tidak perlu. 整頓 (Seiton) = menata rapi pada tempatnya."
                ),
                ExamQuestion(
                    id = "st_7",
                    section = "5S & QC",
                    scoringGroup = "TECH_QC",
                    subTypeLabel = "Ho-Ren-So (報連相)",
                    promptId = "Kepanjangan dari 「報連相」(ほうれんそう) dalam etos kerja Jepang adalah:",
                    japanesePrompt = "「報連相」の正しい組み合わせはどれですか。",
                    options = listOf(
                        "報告 (Lapor) ・ 連絡 (Hubungi) ・ 相談 (Konsultasi)",
                        "放送 ・ 練習 ・ 掃除",
                        "方法 ・ 連続 ・ 倉庫",
                        "保険 ・ 連絡 ・ 相場"
                    ),
                    correctIndex = 0,
                    explanationId = "報連相 = 報告 (Houkoku), 連絡 (Renraku), 相談 (Soudan) — dasar kerja tim di perusahaan Jepang."
                ),
                ExamQuestion(
                    id = "st_8",
                    section = "5S & QC",
                    scoringGroup = "TECH_QC",
                    subTypeLabel = "Choukai Instruksi QC Lini",
                    promptId = "Putar audio instruksi mandor berikut! Barang cacat harus diletakkan di mana?",
                    japanesePrompt = "不良品はどこに入れますか。",
                    audioScriptJp = "検品が終わったら、良品は青いケースに入れてください。キズがある不良品は必ず赤いケースに分けて入れてください。",
                    options = listOf("Kotak biru", "Kotak merah", "Kotak kuning", "Langsung dibuang ke tempat sampah"),
                    correctIndex = 1,
                    explanationId = "良品 (bagus) -> 青いケース (biru). 不良品 (cacat) -> 赤いケース (merah)."
                ),
                ExamQuestion(
                    id = "st_9",
                    section = "5S & QC",
                    scoringGroup = "TECH_QC",
                    subTypeLabel = "Alat Ukur Presisi",
                    promptId = "Alat ukur yang umum digunakan di pabrik untuk mengukur diameter/ketebalan benda dengan ketelitian 0.05 mm adalah:",
                    japanesePrompt = "部品の外径や内径、深さを精密に測る道具はどれですか。",
                    options = listOf("Jangka sorong / Vernier Caliper (ノギス)", "Penggaris kayu biasa", "Gunting kertas", "Timbangan badan"),
                    correctIndex = 0,
                    explanationId = "ノギス (nogisu / jangka sorong) dan マイクロメーター adalah alat ukur standar inspeksi manufaktur."
                ),
                ExamQuestion(
                    id = "st_10",
                    section = "5S & QC",
                    scoringGroup = "TECH_QC",
                    subTypeLabel = "Standar Operasi (作業手順書)",
                    promptId = "Jika Anda merasa punya cara kerja lebih cepat namun berbeda dari SOP (作業手順書), tindakan yang benar adalah:",
                    japanesePrompt = "作業手順書と違うやり方のほうが早いと思いました。どうすべきですか。",
                    options = listOf(
                        "Langsung mengubah cara kerja diam-diam tanpa melapor",
                        "Tetap ikuti SOP yang berlaku, lalu konsultasikan usulan perbaikan (改善提案) ke atasan terlebih dahulu",
                        "Mengabaikan langkah pengecekan kualitas",
                        "Menyuruh rekan baru mengikuti cara sendiri"
                    ),
                    correctIndex = 1,
                    explanationId = "Mengubah SOP sepihak berisiko memicu cacat produk atau kecelakaan; selalu ajukan lewat 相談 / 改善提案."
                )
            )
        ),

        // 5. SSW SHUKUHAKU (Perhotelan / Accommodation)
        ExamBlueprint(
            examType = "SSW_HOTEL",
            title = "Simulasi SSW Perhotelan (宿泊業)",
            shortBadge = "SSW HOTEL",
            description = "Kisi-kisi resmi Accommodation Skills Proficiency Test: Front Desk & Keigo, Housekeeping, Hospitality, dan Penanganan Darurat Tamu.",
            durationMinutes = 25,
            maxScore = 100,
            passingScore = 65,
            categoryGroup = "SSW",
            officialBlueprintNote = "Ujian Resmi SSW Perhotelan • Front Desk, Housekeeping & Hospitality (Lulus ≥ 65/100)",
            sectionRules = listOf(
                ExamSectionRule("HOTEL_FRONT", "Front Desk & Hospitality (フロント・接客)", maxScore = 50, passingScore = 0),
                ExamSectionRule("HOTEL_HOUSE", "Housekeeping & Keselamatan (客室・安全)", maxScore = 50, passingScore = 0)
            ),
            questions = listOf(
                ExamQuestion(
                    id = "sh_1",
                    section = "Front Desk",
                    scoringGroup = "HOTEL_FRONT",
                    subTypeLabel = "Keigo Resepsionis (敬語)",
                    promptId = "Ungkapan sopan (Keigo) yang paling tepat saat menjawab permintaan tamu hotel adalah:",
                    japanesePrompt = "お客様からの依頼を承るとき、最も適切な敬語表現はどれですか。",
                    options = listOf("了解しました", "かしこまりました", "わかったよ", "無理です"),
                    correctIndex = 1,
                    explanationId = "「かしこまりました」 adalah bentuk sopan standar industri perhotelan Jepang (hindari 了解しました untuk tamu)."
                ),
                ExamQuestion(
                    id = "sh_2",
                    section = "Front Desk",
                    scoringGroup = "HOTEL_FRONT",
                    subTypeLabel = "Prosedur Check-in Tamu Asing",
                    promptId = "Berdasarkan hukum perhotelan Jepang (旅館業法), saat tamu asing yang tidak berdomisili di Jepang melakukan check-in, hotel WAJIB:",
                    japanesePrompt = "日本に住所を持たない外国人宿泊客のチェックイン時、ホテルが必ず行うことは？",
                    options = listOf(
                        "Meminta paspor untuk dicatat & difotokopi sesuai peraturan hukum",
                        "Menahan paspor tamu sampai hari check-out",
                        "Meminta nomor PIN ATM tamu",
                        "Tidak perlu mencatat identitas apa pun"
                    ),
                    correctIndex = 0,
                    explanationId = "Sesuai Ryokan-gyou-hou, hotel wajib meminta dan menyalin paspor tamu asing non-residen, lalu segera mengembalikannya."
                ),
                ExamQuestion(
                    id = "sh_3",
                    section = "Front Desk",
                    scoringGroup = "HOTEL_FRONT",
                    subTypeLabel = "Privasi & Keamanan Tamu",
                    promptId = "Seseorang menelepon menanyakan nomor kamar tamu yang sedang menginap. Tindakan resepsionis yang benar:",
                    japanesePrompt = "外部から「宿泊客の部屋番号を教えてください」と電話がありました。正しい対応は？",
                    options = listOf(
                        "Langsung menyebutkan nomor kamar tamu tersebut",
                        "Tidak memberitahukan nomor kamar demi keamanan privasi, lalu tawarkan menitipkan pesan",
                        "Memberikan kunci cadangan jika penelepon datang",
                        "Menutup telepon tanpa bicara"
                    ),
                    correctIndex = 1,
                    explanationId = "Menjaga kerahasiaan data dan nomor kamar tamu adalah aturan keselamatan utama di perhotelan."
                ),
                ExamQuestion(
                    id = "sh_4",
                    section = "Front Desk",
                    scoringGroup = "HOTEL_FRONT",
                    subTypeLabel = "Choukai Layanan Resepsionis",
                    promptId = "Putar audio percakapan tamu di front desk berikut! Apa yang diminta tamu?",
                    japanesePrompt = "お客様の要望を聞いて答えてください。",
                    audioScriptJp = "すみません、チェックアウトは十時ですが、荷物を夕方五時までフロントで預かってもらえますか。",
                    options = listOf(
                        "Meminta sarapan diantar ke kamar jam 10",
                        "Menitipkan koper/barang di front desk sampai jam 5 sore setelah check-out",
                        "Memperpanjang masa menginap sampai minggu depan",
                        "Meminta ganti kamar ke lantai 5"
                    ),
                    correctIndex = 1,
                    explanationId = "荷物を夕方五時までフロントで預かってもらえますか = Meminta menitipkan barang di front desk sampai jam 5 sore."
                ),
                ExamQuestion(
                    id = "sh_5",
                    section = "Front Desk",
                    scoringGroup = "HOTEL_FRONT",
                    subTypeLabel = "Etika Menunjuk Arah",
                    promptId = "Saat menunjukkan arah lift atau restoran kepada tamu hotel, gestur tangan yang benar adalah:",
                    japanesePrompt = "お客様にエレベーターの方向をご案内するときの正しい手の出し方は？",
                    options = listOf(
                        "Menunjuk dengan satu jari telunjuk",
                        "Mengarahkan dengan kelima jari rapat dan telapak tangan terbuka menghadap atas ('あちらでございます')",
                        "Menunjuk dengan dagu saja",
                        "Membelakangi tamu"
                    ),
                    correctIndex = 1,
                    explanationId = "Menunjuk dengan telapak tangan terbuka rapi adalah standar Omotenashi di Jepang."
                ),
                ExamQuestion(
                    id = "sh_6",
                    section = "Housekeeping",
                    scoringGroup = "HOTEL_HOUSE",
                    subTypeLabel = "Masuk Kamar Tamu (入室手順)",
                    promptId = "Langkah wajib staf housekeeping sebelum masuk membersihkan kamar hotel adalah:",
                    japanesePrompt = "客室清掃のため部屋に入るとき、最初に行う正しい手順は？",
                    options = listOf(
                        "Langsung membuka pintu dengan master key tanpa mengetuk",
                        "Cek tanda DND (Do Not Disturb), ketuk pintu 3 kali sambil menyapa '失礼いたします', tunggu respon baru masuk",
                        "Berteriak dari ujung lorong",
                        "Mengetuk sekali lalu langsung mendorong pintu keras"
                    ),
                    correctIndex = 1,
                    explanationId = "Selalu cek tanda DND/Make Up Room, ketuk 3 kali, sapa sopan, dan pastikan tidak ada tamu di dalam."
                ),
                ExamQuestion(
                    id = "sh_7",
                    section = "Housekeeping",
                    scoringGroup = "HOTEL_HOUSE",
                    subTypeLabel = "Barang Tertinggal (忘れ物対応)",
                    promptId = "Jika Anda menemukan jam tangan atau dompet tamu tertinggal setelah check-out, tindakan yang benar:",
                    japanesePrompt = "チェックアウト後の客室で忘れ物を見つけました。正しい対応は？",
                    options = listOf(
                        "Menyimpannya di loker pribadi dulu",
                        "Segera lapor ke supervisor/front desk dengan mencatat nomor kamar, waktu, dan lokasi penemuan",
                        "Membuangnya jika tidak ada yang menelepon dalam 1 jam",
                        "Membawanya pulang"
                    ),
                    correctIndex = 1,
                    explanationId = "Barang tertinggal (忘れ物 / 遺失物) wajib segera dicatat dan diserahkan ke Front Desk/Supervisor."
                ),
                ExamQuestion(
                    id = "sh_8",
                    section = "Housekeeping",
                    scoringGroup = "HOTEL_HOUSE",
                    subTypeLabel = "Urutan Pembersihan Kamar",
                    promptId = "Agar debu tidak jatuh mengotori area yang sudah bersih, urutan membersihkan kamar yang efisien adalah:",
                    japanesePrompt = "客室清掃の効率的で衛生的な順番はどれですか。",
                    options = listOf(
                        "Dari lantai dulu baru mengelap lampu dan rak atas",
                        "Dari bagian atas ke bawah dan dari sudut terdalam menuju pintu keluar",
                        "Bebas melompat-lompat",
                        "Menyedot debu sebelum merapikan sprei"
                    ),
                    correctIndex = 1,
                    explanationId = "Prinsip housekeeping: 上から下へ (atas ke bawah) dan 奥から手前へ (dari dalam ke pintu)."
                ),
                ExamQuestion(
                    id = "sh_9",
                    section = "Housekeeping",
                    scoringGroup = "HOTEL_HOUSE",
                    subTypeLabel = "Keamanan Kunci Master",
                    promptId = "Mengapa kartu/kunci master (マスターキー) TIDAK BOLEH diletakkan di atas troli pembersihan tanpa pengawasan?",
                    japanesePrompt = "マスターキーを清掃ワゴンに置きっぱなしにしてはいけない理由は？",
                    options = listOf(
                        "Karena bisa dicuri dan membahayakan keamanan seluruh kamar tamu",
                        "Karena warnanya mirip handuk",
                        "Karena membuat troli terlalu berat",
                        "Karena baterainya cepat habis"
                    ),
                    correctIndex = 0,
                    explanationId = "Master key dapat membuka banyak kamar; wajib selalu menempel aman pada tubuh staf."
                ),
                ExamQuestion(
                    id = "sh_10",
                    section = "Housekeeping",
                    scoringGroup = "HOTEL_HOUSE",
                    subTypeLabel = "Evakuasi Kebakaran/Gempa",
                    promptId = "Jika terjadi kebakaran atau gempa besar di hotel, jalur evakuasi yang harus diarahkan kepada tamu adalah:",
                    japanesePrompt = "ホテルで火災や大きな地震が発生したとき、お客様をどこへ誘導しますか。",
                    options = listOf(
                        "Menggunakan lift agar cepat turun",
                        "Mengarahkan dengan tenang melalui tangga darurat (非常階段) menuju titik kumpul aman",
                        "Meminta tamu tetap mengunci diri di kamar mandi",
                        "Meminta tamu mengambil semua koper berat terlebih dulu"
                    ),
                    correctIndex = 1,
                    explanationId = "Saat kebakaran/gempa, JANGAN gunakan lift; arahkan tamu lewat tangga darurat (非常階段)."
                )
            )
        )
    )
}
