package com.example.data.curriculum

import com.example.data.model.VocabEntry

/**
 * Bank Kosakata (Kotoba) lengkap lintas N5–N1, JFT-Basic A2, dan SSW Kerja.
 * Menggabungkan kosakata inti tambahan dengan seluruh kosakata dari kurikulum JLPT, JFT, dan SSW.
 */
object KotobaBank {
    private val extraCoreVocab: List<VocabEntry> = listOf(
        // N5 Essential Daily
        VocabEntry("kb_n5_1", "おはよう", "おはよう", "ohayou", "Selamat pagi (kasual)", "N5", "KOTOBA", "おはよう、今日もがんばろう！", "Selamat pagi, ayo semangat hari ini!"),
        VocabEntry("kb_n5_2", "ありがとう", "ありがとう", "arigatou", "Terima kasih", "N5", "KOTOBA", "手伝ってくれて、ありがとうございます。", "Terima kasih sudah membantu saya."),
        VocabEntry("kb_n5_3", "食べる", "たべる", "taberu", "Makan", "N5", "KOTOBA", "毎朝7時にパンを食べます。", "Setiap pagi jam 7 saya makan roti."),
        VocabEntry("kb_n5_4", "飲む", "のむ", "nomu", "Minum", "N5", "KOTOBA", "冷たいお茶を飲みませんか。", "Mau minum teh dingin?"),
        VocabEntry("kb_n5_5", "行く", "いく", "iku", "Pergi", "N5", "KOTOBA", "週末に友達と京都へ行きます。", "Akhir pekan saya pergi ke Kyoto bersama teman."),
        VocabEntry("kb_n5_6", "来る", "くる", "kuru", "Datang", "N5", "KOTOBA", "来月、母が日本へ来ます。", "Bulan depan ibu datang ke Jepang."),
        VocabEntry("kb_n5_7", "買う", "かう", "kau", "Membeli", "N5", "KOTOBA", "スーパーで野菜と肉を買いました。", "Saya membeli sayur dan daging di supermarket."),
        VocabEntry("kb_n5_8", "読む", "よむ", "yomu", "Membaca", "N5", "KOTOBA", "毎日日本語のニュースを読みます。", "Setiap hari saya membaca berita bahasa Jepang."),
        VocabEntry("kb_n5_9", "書く", "かく", "kaku", "Menulis", "N5", "KOTOBA", "ここに名前と住所を書いてください。", "Tolong tulis nama dan alamat di sini."),
        VocabEntry("kb_n5_10", "聞く", "きく", "kiku", "Mendengar / Bertanya", "N5", "KOTOBA", "分からないことは先生に聞きます。", "Hal yang tidak dipahami saya tanyakan ke guru."),
        VocabEntry("kb_n5_11", "時間", "じかん", "jikan", "Waktu / Jam", "N5", "KOTOBA", "約束の時間に遅れないでください。", "Jangan terlambat dari waktu janji."),
        VocabEntry("kb_n5_12", "天気", "てんき", "tenki", "Cuaca", "N5", "KOTOBA", "今日はとてもいい天気ですね。", "Hari ini cuacanya sangat cerah ya."),
        VocabEntry("kb_n5_13", "駅", "えき", "eki", "Stasiun kereta", "N5", "KOTOBA", "家から駅まで歩いて十分です。", "Dari rumah ke stasiun jalan kaki 10 menit."),
        VocabEntry("kb_n5_14", "病院", "びょういん", "byouin", "Rumah sakit / Klinik", "N5", "KOTOBA", "熱があるので病院へ行きました。", "Karena demam, saya pergi ke rumah sakit."),
        VocabEntry("kb_n5_15", "お金", "おかね", "okane", "Uang", "N5", "KOTOBA", "将来のために少しずつお金を貯めています。", "Demi masa depan, saya menabung sedikit demi sedikit."),

        // N4 Everyday & Living in Japan
        VocabEntry("kb_n4_1", "予定", "よてい", "yotei", "Rencana / Jadwal", "N4", "KOTOBA", "来週の予定をメールで送ってください。", "Tolong kirim jadwal minggu depan lewat email."),
        VocabEntry("kb_n4_2", "準備", "じゅんび", "junbi", "Persiapan", "N4", "KOTOBA", "出発の準備はもう終わりましたか。", "Apakah persiapan keberangkatan sudah selesai?"),
        VocabEntry("kb_n4_3", "約束", "やくそく", "yakusoku", "Janji", "N4", "KOTOBA", "大事な約束を忘れないようにメモします。", "Saya mencatat agar tidak lupa janji penting."),
        VocabEntry("kb_n4_4", "故障", "こしょう", "koshou", "Rusak / Gangguan mesin", "N4", "KOTOBA", "エレベーターが故障しています。", "Lift sedang rusak."),
        VocabEntry("kb_n4_5", "連絡", "れんらく", "renraku", "Menghubungi / Kontak", "N4", "KOTOBA", "遅れるときは必ず連絡してください。", "Jika terlambat, wajib menghubungi."),
        VocabEntry("kb_n4_6", "習慣", "しゅうかん", "shuukan", "Kebiasaan / Adat", "N4", "KOTOBA", "日本の生活習慣に少しずつ慣れました。", "Sedikit demi sedikit saya terbiasa dengan kebiasaan hidup di Jepang."),
        VocabEntry("kb_n4_7", "経験", "けいけん", "keiken", "Pengalaman", "N4", "KOTOBA", "日本で働く経験はとても貴重です。", "Pengalaman bekerja di Jepang sangat berharga."),
        VocabEntry("kb_n4_8", "安全", "あんぜん", "anzen", "Aman / Keselamatan", "N4", "KOTOBA", "安全第一で作業を進めましょう。", "Mari kerjakan tugas dengan mengutamakan keselamatan."),

        // N3 Intermediate & Workplace
        VocabEntry("kb_n3_1", "確認", "かくにん", "kakunin", "Konfirmasi / Pengecekan", "N3", "KOTOBA", "提出する前に内容を確認してください。", "Mohon periksa isinya sebelum diserahkan."),
        VocabEntry("kb_n3_2", "責任", "せきにん", "sekinin", "Tanggung jawab", "N3", "KOTOBA", "最後まで責任を持ってやり遂げます。", "Saya akan menuntaskan dengan penuh tanggung jawab sampai akhir."),
        VocabEntry("kb_n3_3", "延期", "えんき", "enki", "Penundaan", "N3", "KOTOBA", "台風のためイベントは来週に延期されました。", "Karena topan, acara ditunda ke minggu depan."),
        VocabEntry("kb_n3_4", "節約", "せつやく", "setsuyaku", "Penghematan", "N3", "KOTOBA", "自炊を始めて食費を節約しています。", "Saya mulai memasak sendiri untuk menghemat biaya makan."),
        VocabEntry("kb_n3_5", "相談", "そうだん", "soudan", "Konsultasi / Berdiskusi", "N3", "KOTOBA", "困ったことがあればいつでも相談してください。", "Jika ada kesulitan, silakan berkonsultasi kapan saja."),
        VocabEntry("kb_n3_6", "習慣化", "しゅうかんか", "shuukanka", "Membiasakan secara rutin", "N3", "KOTOBA", "毎日15分の音読を習慣化しました。", "Saya membiasakan membaca nyaring 15 menit setiap hari."),

        // N2 Business & Formal
        VocabEntry("kb_n2_1", "効率", "こうりつ", "kouritsu", "Efisiensi", "N2", "KOTOBA", "手順を改善して作業効率を高めました。", "Saya memperbaiki prosedur untuk meningkatkan efisiensi kerja."),
        VocabEntry("kb_n2_2", "概要", "がいよう", "gaiyou", "Ringkasan / Garis besar", "N2", "KOTOBA", "まずはプロジェクトの概要をご説明します。", "Pertama-tama saya jelaskan garis besar proyek."),
        VocabEntry("kb_n2_3", "改善", "かいぜん", "kaizen", "Perbaikan berkelanjutan", "N2", "KOTOBA", "現場の小さな改善が大きな成果につながる。", "Perbaikan kecil di lapangan menghasilkan dampak besar."),
        VocabEntry("kb_n2_4", "提案", "ていあん", "teian", "Usulan / Proposal", "N2", "KOTOBA", "会議で新しい販売戦略を提案しました。", "Saya mengusulkan strategi penjualan baru dalam rapat."),
        VocabEntry("kb_n2_5", "把握", "はあく", "haaku", "Memahami / Menguasai situasi", "N2", "KOTOBA", "正確な在庫状況を把握する必要があります。", "Perlu memahami kondisi stok secara akurat."),

        // N1 Advanced & Academic
        VocabEntry("kb_n1_1", "曖昧", "あいまい", "aimai", "Ambigu / Samar-samar", "N1", "KOTOBA", "曖昧な表現を避け、明確に伝えてください。", "Hindari ungkapan ambigu dan sampaikan dengan jelas."),
        VocabEntry("kb_n1_2", "顕著", "けんちょ", "kencho", "Mencolok / Sangat nyata", "N1", "KOTOBA", "都市部への人口集中が顕著になっている。", "Konsentrasi penduduk ke perkotaan semakin mencolok."),
        VocabEntry("kb_n1_3", "頓挫", "とんざ", "tonza", "Kandas / Macet di tengah jalan", "N1", "KOTOBA", "予算削減により開発計画が頓挫した。", "Rencana pengembangan kandas karena pemotongan anggaran."),
        VocabEntry("kb_n1_4", "昇華", "しょうか", "shouka", "Meningkat ke taraf lebih tinggi", "N1", "KOTOBA", "失敗の経験を次なる革新へと昇華させる。", "Mengangkat pengalaman gagal menjadi inovasi berikutnya.")
    )

    val allVocab: List<VocabEntry> by lazy {
        val merged = buildList {
            addAll(extraCoreVocab)
            addAll(JlptCurriculum.vocabList)
            addAll(JftSswCurriculum.jftModules.flatMap { it.keyExpressions })
            addAll(JftSswCurriculum.sswSectors.flatMap { it.vocabList })
            addAll(DriveModul6VerbsAdjsBank.entries)
            addAll(DriveModul6NounsBank.entries)
            addAll(DriveModul5ExpressionsBank.entries)
        }
        merged.distinctBy { it.japanese }
    }
}
