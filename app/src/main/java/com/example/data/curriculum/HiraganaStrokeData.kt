package com.example.data.curriculum

/**
 * Normalized [0f..1f] stroke-order polylines and Indonesian writing instructions
 * for all 46 basic Hiragana characters (あ–ん).
 */
internal object HiraganaStrokeData {
    private fun s(vararg pts: Pair<Float, Float>, tip: String, end: String = "Tome"): StrokeGuide =
        StrokeGuide(points = pts.toList(), tipId = tip, endingStyle = end)

    val specs: Map<Char, KanaStrokeSpec> = mapOf(
        // A-row
        'あ' to KanaStrokeSpec(
            "あ",
            listOf(
                s(0.24f to 0.28f, 0.50f to 0.26f, 0.74f to 0.24f, tip = "Tarik garis mendatar sedikit naik di bagian atas"),
                s(0.47f to 0.14f, 0.44f to 0.45f, 0.46f to 0.72f, 0.51f to 0.85f, tip = "Tarik garis tegak sedikit melengkung dari atas ke bawah"),
                s(0.66f to 0.38f, 0.54f to 0.58f, 0.36f to 0.77f, 0.22f to 0.76f, 0.23f to 0.58f, 0.42f to 0.46f, 0.67f to 0.48f, 0.80f to 0.63f, 0.73f to 0.81f, 0.55f to 0.88f, tip = "Buat lengkungan silang ke kiri bawah lalu memutar lebar ke kanan bawah", end = "Harai (sapuan halus)")
            ),
            "あ terdiri dari 3 goresan: mendatar atas, tegak tengah, lalu lengkungan memutar."
        ),
        'い' to KanaStrokeSpec(
            "い",
            listOf(
                s(0.26f to 0.24f, 0.24f to 0.52f, 0.28f to 0.74f, 0.38f to 0.81f, 0.46f to 0.69f, tip = "Tarik garis lengkung di kiri ke bawah lalu beri kait ke atas", end = "Hane (kait)"),
                s(0.66f to 0.28f, 0.75f to 0.46f, 0.78f to 0.66f, 0.76f to 0.74f, tip = "Buat garis lengkung lebih pendek di sisi kanan", end = "Tome")
            ),
            "い punya 2 goresan: sisi kiri lebih panjang dengan kait halus, sisi kanan lebih pendek."
        ),
        'う' to KanaStrokeSpec(
            "う",
            listOf(
                s(0.40f to 0.16f, 0.52f to 0.21f, 0.61f to 0.26f, tip = "Tarik garis pendek miring ke kanan bawah di atas"),
                s(0.32f to 0.46f, 0.54f to 0.38f, 0.70f to 0.44f, 0.72f to 0.62f, 0.60f to 0.78f, 0.40f to 0.88f, tip = "Buat lengkungan besar seperti telinga ke kanan lalu menyapu ke kiri bawah", end = "Harai")
            ),
            "う terdiri dari 2 goresan: topi miring di atas lalu lengkungan telinga di bawah."
        ),
        'え' to KanaStrokeSpec(
            "え",
            listOf(
                s(0.38f to 0.16f, 0.52f to 0.21f, 0.62f to 0.25f, tip = "Buat garis miring pendek di atas tengah"),
                s(0.26f to 0.42f, 0.64f to 0.36f, 0.46f to 0.58f, 0.24f to 0.82f, 0.45f to 0.66f, 0.55f to 0.70f, 0.62f to 0.81f, 0.80f to 0.80f, tip = "Tarik mendatar, turun diagonal seperti angka Z, lalu naik sedikit dan turun ke kanan", end = "Tome")
            ),
            "え hanya 2 goresan: garis pendek atas lalu bentuk zigzag mengalir tanpa mengangkat pena."
        ),
        'お' to KanaStrokeSpec(
            "お",
            listOf(
                s(0.22f to 0.30f, 0.42f to 0.28f, 0.58f to 0.25f, tip = "Tarik garis mendatar pendek di kiri atas"),
                s(0.40f to 0.15f, 0.40f to 0.75f, 0.28f to 0.82f, 0.21f to 0.72f, 0.30f to 0.58f, 0.54f to 0.49f, 0.74f to 0.56f, 0.78f to 0.72f, 0.65f to 0.85f, 0.50f to 0.86f, tip = "Tarik tegak ke bawah, belok membentuk simpul kiri, lalu lengkung besar ke kanan", end = "Harai"),
                s(0.68f to 0.22f, 0.76f to 0.29f, 0.81f to 0.36f, tip = "Tambahkan titik miring di kanan atas")
            ),
            "お terdiri dari 3 goresan. Jangan lupa titik kecil di kanan atas sebagai goresan terakhir."
        ),

        // KA-row
        'か' to KanaStrokeSpec(
            "か",
            listOf(
                s(0.20f to 0.40f, 0.48f to 0.35f, 0.58f to 0.42f, 0.55f to 0.70f, 0.48f to 0.82f, 0.38f to 0.76f, tip = "Tarik mendatar lalu turun membelok dan beri kait ke kiri", end = "Hane"),
                s(0.42f to 0.16f, 0.36f to 0.48f, 0.24f to 0.80f, tip = "Tarik garis miring panjang dari atas ke kiri bawah memotong goresan pertama", end = "Harai"),
                s(0.70f to 0.30f, 0.80f to 0.44f, 0.84f to 0.56f, tip = "Buat garis pendek melengkung di sisi kanan")
            ),
            "か ditulis 3 goresan: bagian berkait dulu, baru garis miring pemotong, lalu titik kanan."
        ),
        'き' to KanaStrokeSpec(
            "き",
            listOf(
                s(0.24f to 0.28f, 0.50f to 0.25f, 0.72f to 0.21f, tip = "Tarik garis mendatar pertama sedikit naik"),
                s(0.22f to 0.48f, 0.52f to 0.44f, 0.76f to 0.39f, tip = "Tarik garis mendatar kedua sejajar di bawahnya"),
                s(0.44f to 0.14f, 0.52f to 0.40f, 0.62f to 0.62f, tip = "Tarik garis miring dari atas memotong dua garis mendatar ke kanan bawah"),
                s(0.32f to 0.68f, 0.29f to 0.79f, 0.46f to 0.86f, 0.66f to 0.83f, tip = "Tulis lengkungan mangkuk di bagian bawah (tulisan tangan biasanya terpisah)")
            ),
            "き memiliki 4 goresan dalam tulisan tangan standar (bagian bawah terpisah dari batang miring)."
        ),
        'く' to KanaStrokeSpec(
            "く",
            listOf(
                s(0.62f to 0.16f, 0.42f to 0.38f, 0.32f to 0.50f, 0.46f to 0.66f, 0.66f to 0.86f, tip = "Satu tarikan tajam membentuk sudut paruh '<' dari kanan atas ke kiri tengah lalu ke kanan bawah")
            ),
            "く hanya 1 goresan sederhana membentuk sudut melengkung seperti paruh burung."
        ),
        'け' to KanaStrokeSpec(
            "け",
            listOf(
                s(0.26f to 0.20f, 0.23f to 0.52f, 0.26f to 0.79f, 0.33f to 0.72f, tip = "Tarik garis tegak sedikit melengkung di kiri lalu kait kecil di ujung", end = "Hane"),
                s(0.46f to 0.36f, 0.66f to 0.34f, 0.82f to 0.31f, tip = "Tarik garis mendatar di sisi kanan"),
                s(0.66f to 0.18f, 0.67f to 0.54f, 0.62f to 0.74f, 0.50f to 0.86f, tip = "Tarik garis tegak kanan ke bawah lalu melengkung ke kiri", end = "Harai")
            ),
            "け memiliki 3 goresan: batang kiri berkait, garis mendatar kanan, lalu batang tegak melengkung."
        ),
        'こ' to KanaStrokeSpec(
            "こ",
            listOf(
                s(0.28f to 0.27f, 0.54f to 0.26f, 0.71f to 0.30f, 0.65f to 0.37f, tip = "Buat garis mendatar atas yang sedikit melengkung dengan kait kecil di ujung"),
                s(0.25f to 0.66f, 0.30f to 0.78f, 0.54f to 0.82f, 0.76f to 0.79f, tip = "Buat lengkungan mendatar di bawah seperti mangkuk datar")
            ),
            "こ terdiri dari 2 goresan mendatar sejajar atas dan bawah."
        ),

        // SA-row
        'さ' to KanaStrokeSpec(
            "さ",
            listOf(
                s(0.24f to 0.34f, 0.52f to 0.30f, 0.76f to 0.25f, tip = "Tarik satu garis mendatar sedikit menanjak"),
                s(0.44f to 0.15f, 0.54f to 0.42f, 0.66f to 0.63f, tip = "Tarik garis miring memotong garis pertama ke kanan bawah"),
                s(0.32f to 0.66f, 0.28f to 0.78f, 0.45f to 0.86f, 0.68f to 0.83f, tip = "Tulis lengkungan bawah dari kiri ke kanan")
            ),
            "さ mirip き tetapi hanya punya 1 garis mendatar (total 3 goresan)."
        ),
        'し' to KanaStrokeSpec(
            "し",
            listOf(
                s(0.36f to 0.16f, 0.35f to 0.58f, 0.39f to 0.77f, 0.55f to 0.83f, 0.74f to 0.72f, 0.82f to 0.60f, tip = "Satu tarikan lurus ke bawah lalu melengkung lembut ke kanan atas seperti kail", end = "Harai")
            ),
            "し hanya 1 goresan mengalir lembut dari atas ke bawah lalu naik ke kanan."
        ),
        'す' to KanaStrokeSpec(
            "す",
            listOf(
                s(0.20f to 0.28f, 0.52f to 0.26f, 0.80f to 0.24f, tip = "Tarik garis mendatar panjang di bagian atas"),
                s(0.58f to 0.14f, 0.58f to 0.56f, 0.50f to 0.65f, 0.39f to 0.60f, 0.41f to 0.46f, 0.54f to 0.45f, 0.61f to 0.58f, 0.56f to 0.76f, 0.40f to 0.88f, tip = "Tarik tegak ke bawah, putar simpul lingkaran kecil, lalu sapu ke kiri bawah", end = "Harai")
            ),
            "す terdiri dari 2 goresan: garis mendatar atas, lalu garis tegak bersimpul yang melengkung ke kiri."
        ),
        'せ' to KanaStrokeSpec(
            "せ",
            listOf(
                s(0.18f to 0.44f, 0.52f to 0.40f, 0.84f to 0.36f, tip = "Tarik garis mendatar panjang di tengah"),
                s(0.68f to 0.18f, 0.68f to 0.50f, 0.64f to 0.62f, 0.56f to 0.58f, tip = "Tarik batang tegak kanan dengan kait kecil di ujung", end = "Hane"),
                s(0.36f to 0.22f, 0.35f to 0.66f, 0.40f to 0.80f, 0.62f to 0.82f, 0.78f to 0.79f, tip = "Tarik batang tegak kiri lalu belok mendatar panjang ke kanan")
            ),
            "せ ditulis 3 goresan: mendatar dulu, lalu batang kanan, terakhir batang kiri yang membelok ke kanan."
        ),
        'そ' to KanaStrokeSpec(
            "そ",
            listOf(
                s(0.32f to 0.22f, 0.64f to 0.19f, 0.44f to 0.36f, 0.22f to 0.50f, 0.54f to 0.44f, 0.78f to 0.42f, 0.54f to 0.56f, 0.46f to 0.72f, 0.56f to 0.84f, 0.74f to 0.85f, tip = "Satu tarikan zigzag Z di atas lalu melengkung ke kanan dan turun membentuk huruf C bawah")
            ),
            "そ ditulis dalam 1 goresan utuh: bentuk Z di atas langsung menyambung ke lengkungan C di bawah."
        ),

        // TA-row
        'た' to KanaStrokeSpec(
            "た",
            listOf(
                s(0.20f to 0.30f, 0.42f to 0.27f, 0.56f to 0.25f, tip = "Tarik garis mendatar pendek di kiri atas"),
                s(0.40f to 0.15f, 0.34f to 0.48f, 0.23f to 0.82f, tip = "Tarik garis miring panjang ke kiri bawah"),
                s(0.54f to 0.48f, 0.68f to 0.46f, 0.80f to 0.47f, tip = "Buat garis mendatar atas dari bentuk こ di sisi kanan"),
                s(0.52f to 0.70f, 0.56f to 0.80f, 0.72f to 0.82f, 0.84f to 0.80f, tip = "Buat lengkungan mendatar bawah di kanan")
            ),
            "た terdiri dari 4 goresan: salib miring di kiri, lalu bentuk こ di kanan bawah."
        ),
        'ち' to KanaStrokeSpec(
            "ち",
            listOf(
                s(0.24f to 0.29f, 0.50f to 0.27f, 0.74f to 0.23f, tip = "Tarik garis mendatar sedikit naik di atas"),
                s(0.46f to 0.14f, 0.40f to 0.44f, 0.34f to 0.56f, 0.56f to 0.48f, 0.75f to 0.55f, 0.76f to 0.72f, 0.62f to 0.84f, 0.42f to 0.88f, tip = "Tarik turun miring ke kiri, lalu lengkung lebar seperti angka 5 ke kanan dan berakhir ke bawah", end = "Harai")
            ),
            "ち hanya 2 goresan: garis mendatar atas lalu badan melengkung mirip angka 5."
        ),
        'つ' to KanaStrokeSpec(
            "つ",
            listOf(
                s(0.20f to 0.44f, 0.48f to 0.30f, 0.74f to 0.34f, 0.82f to 0.52f, 0.72f to 0.72f, 0.46f to 0.82f, tip = "Satu sapuan melengkung lebar ke kanan atas lalu turun memutar ke kiri bawah", end = "Harai")
            ),
            "つ hanya 1 goresan halus seperti ombak besar."
        ),
        'て' to KanaStrokeSpec(
            "て",
            listOf(
                s(0.20f to 0.28f, 0.52f to 0.24f, 0.78f to 0.22f, 0.54f to 0.38f, 0.42f to 0.56f, 0.45f to 0.74f, 0.60f to 0.84f, 0.76f to 0.84f, tip = "Tarik mendatar ke kanan atas, lalu belok tajam melengkung seperti huruf C ke bawah")
            ),
            "て hanya 1 goresan: garis atap mendatar lalu langsung membelok melengkung ke bawah."
        ),
        'と' to KanaStrokeSpec(
            "と",
            listOf(
                s(0.38f to 0.16f, 0.42f to 0.36f, 0.46f to 0.50f, tip = "Tarik garis miring ke kanan bawah dari kiri atas"),
                s(0.76f to 0.38f, 0.52f to 0.48f, 0.32f to 0.62f, 0.31f to 0.76f, 0.48f to 0.84f, 0.78f to 0.82f, tip = "Mulai dari kanan, lengkungkan ke kiri bawah lalu lurus ke kanan")
            ),
            "と terdiri dari 2 goresan: batang pendek miring lalu lengkungan C memanjang ke kanan."
        ),

        // NA-row
        'な' to KanaStrokeSpec(
            "な",
            listOf(
                s(0.20f to 0.30f, 0.40f to 0.27f, 0.54f to 0.25f, tip = "Tarik garis mendatar pendek di kiri atas"),
                s(0.38f to 0.14f, 0.32f to 0.42f, 0.22f to 0.64f, tip = "Tarik garis miring memotong ke kiri bawah"),
                s(0.64f to 0.28f, 0.74f to 0.34f, 0.80f to 0.40f, tip = "Buat titik miring pendek di kanan atas"),
                s(0.62f to 0.46f, 0.62f to 0.74f, 0.54f to 0.84f, 0.40f to 0.82f, 0.38f to 0.70f, 0.52f to 0.68f, 0.72f to 0.74f, 0.82f to 0.80f, tip = "Tarik ke bawah lalu buat simpul pita kecil di bawah")
            ),
            "な memiliki 4 goresan: tanda salib miring, titik kanan atas, lalu simpul pita di kanan bawah."
        ),
        'に' to KanaStrokeSpec(
            "に",
            listOf(
                s(0.26f to 0.20f, 0.22f to 0.52f, 0.26f to 0.80f, 0.33f to 0.72f, tip = "Tarik garis tegak melengkung di kiri dengan kait kecil di ujung", end = "Hane"),
                s(0.48f to 0.34f, 0.66f to 0.31f, 0.78f to 0.33f, tip = "Buat garis mendatar atas dari bentuk こ di sisi kanan"),
                s(0.46f to 0.66f, 0.52f to 0.78f, 0.68f to 0.80f, 0.82f to 0.78f, tip = "Buat lengkungan mendatar bawah di kanan")
            ),
            "に terdiri dari 3 goresan: batang kiri berkait diikuti bentuk こ di kanan."
        ),
        'ぬ' to KanaStrokeSpec(
            "ぬ",
            listOf(
                s(0.30f to 0.24f, 0.33f to 0.52f, 0.44f to 0.74f, 0.54f to 0.82f, tip = "Tarik garis melengkung dari kiri atas turun ke tengah bawah"),
                s(0.58f to 0.18f, 0.48f to 0.54f, 0.32f to 0.78f, 0.20f to 0.74f, 0.22f to 0.54f, 0.44f to 0.38f, 0.72f to 0.40f, 0.82f to 0.58f, 0.76f to 0.78f, 0.62f to 0.80f, 0.60f to 0.68f, 0.72f to 0.68f, 0.85f to 0.80f, tip = "Tarik turun menyilang, putar lingkaran besar ke kanan, lalu akhiri dengan simpul kecil di kanan bawah")
            ),
            "ぬ terdiri dari 2 goresan: lengkungan miring kiri lalu lingkaran besar bersimpul."
        ),
        'ね' to KanaStrokeSpec(
            "ね",
            listOf(
                s(0.30f to 0.16f, 0.30f to 0.52f, 0.30f to 0.86f, tip = "Tarik garis tegak lurus di sisi kiri"),
                s(0.18f to 0.38f, 0.40f to 0.33f, 0.20f to 0.66f, 0.44f to 0.40f, 0.68f to 0.36f, 0.78f to 0.54f, 0.74f to 0.76f, 0.62f to 0.82f, 0.54f to 0.72f, 0.64f to 0.66f, 0.82f to 0.78f, tip = "Zigzag melintasi batang kiri, melengkung tinggi ke kanan, lalu tutup dengan simpul ekor")
            ),
            "ね ditulis 2 goresan: batang tegak kiri dulu, lalu seluruh zigzag dan simpul kanan dalam 1 tarikan."
        ),
        'の' to KanaStrokeSpec(
            "の",
            listOf(
                s(0.52f to 0.24f, 0.46f to 0.56f, 0.32f to 0.76f, 0.20f to 0.66f, 0.24f to 0.40f, 0.46f to 0.22f, 0.72f to 0.26f, 0.84f to 0.48f, 0.76f to 0.74f, 0.54f to 0.86f, tip = "Mulai dari tengah atas, turun melengkung ke kiri bawah, naik memutar penuh lalu sapu ke bawah", end = "Harai")
            ),
            "の hanya 1 goresan memutar mulus seperti spiral."
        ),

        // HA-row
        'は' to KanaStrokeSpec(
            "は",
            listOf(
                s(0.24f to 0.20f, 0.21f to 0.52f, 0.25f to 0.80f, 0.32f to 0.72f, tip = "Tarik garis tegak melengkung di kiri dengan kait kecil", end = "Hane"),
                s(0.46f to 0.36f, 0.64f to 0.34f, 0.80f to 0.32f, tip = "Tarik garis mendatar di kanan"),
                s(0.66f to 0.18f, 0.66f to 0.72f, 0.58f to 0.82f, 0.44f to 0.80f, 0.44f to 0.68f, 0.58f to 0.67f, 0.76f to 0.75f, 0.84f to 0.80f, tip = "Tarik tegak kanan memotong garis mendatar lalu buat simpul di bawah")
            ),
            "は terdiri dari 3 goresan: batang kiri berkait, garis mendatar kanan, dan batang kanan bersimpul."
        ),
        'ひ' to KanaStrokeSpec(
            "ひ",
            listOf(
                s(0.20f to 0.30f, 0.38f to 0.24f, 0.28f to 0.54f, 0.30f to 0.76f, 0.48f to 0.84f, 0.66f to 0.72f, 0.70f to 0.40f, 0.66f to 0.26f, 0.76f to 0.46f, 0.84f to 0.64f, tip = "Satu tarikan: bahu kiri, turun membentuk senyuman U lebar, naik ke kanan atas lalu turun tipis ke kanan")
            ),
            "ひ hanya 1 goresan berbentuk mangkuk senyum lebar."
        ),
        'ふ' to KanaStrokeSpec(
            "ふ",
            listOf(
                s(0.44f to 0.16f, 0.54f to 0.22f, 0.58f to 0.28f, tip = "Buat titik miring kecil di puncak tengah"),
                s(0.42f to 0.40f, 0.56f to 0.48f, 0.60f to 0.64f, 0.52f to 0.78f, 0.40f to 0.76f, tip = "Tarik lengkungan S kecil di tengah lalu kait ke kiri", end = "Hane"),
                s(0.26f to 0.58f, 0.20f to 0.70f, 0.24f to 0.78f, tip = "Buat titik lengkung kecil di sisi kiri bawah"),
                s(0.72f to 0.52f, 0.80f to 0.62f, 0.84f to 0.74f, tip = "Buat titik miring kecil di sisi kanan bawah")
            ),
            "ふ memiliki 4 goresan: puncak atas, badan tengah, titik kiri, dan titik kanan."
        ),
        'へ' to KanaStrokeSpec(
            "へ",
            listOf(
                s(0.16f to 0.58f, 0.32f to 0.38f, 0.40f to 0.34f, 0.62f to 0.54f, 0.86f to 0.72f, tip = "Satu tarikan naik pendek ke puncak lalu turun panjang landai ke kanan bawah")
            ),
            "へ hanya 1 goresan seperti puncak gunung (sisi kiri lebih pendek dari sisi kanan)."
        ),
        'ほ' to KanaStrokeSpec(
            "ほ",
            listOf(
                s(0.22f to 0.20f, 0.20f to 0.52f, 0.24f to 0.80f, 0.30f to 0.72f, tip = "Tarik batang kiri sedikit melengkung dengan kait", end = "Hane"),
                s(0.44f to 0.26f, 0.64f to 0.24f, 0.80f to 0.22f, tip = "Tarik garis mendatar atas di sisi kanan"),
                s(0.44f to 0.48f, 0.64f to 0.46f, 0.80f to 0.44f, tip = "Tarik garis mendatar kedua di bawahnya"),
                s(0.64f to 0.25f, 0.64f to 0.72f, 0.56f to 0.82f, 0.42f to 0.80f, 0.42f to 0.68f, 0.56f to 0.67f, 0.76f to 0.75f, 0.84f to 0.80f, tip = "Tarik batang tegak kanan dari garis atas ke bawah lalu buat simpul (jangan tembus atap!)")
            ),
            "ほ terdiri dari 4 goresan seperti は bertopi dua garis (batang tegak tidak menembus garis atas)."
        ),

        // MA-row
        'ま' to KanaStrokeSpec(
            "ま",
            listOf(
                s(0.24f to 0.28f, 0.52f to 0.26f, 0.76f to 0.24f, tip = "Tarik garis mendatar atas lebih panjang"),
                s(0.28f to 0.48f, 0.52f to 0.46f, 0.72f to 0.44f, tip = "Tarik garis mendatar kedua sedikit lebih pendek"),
                s(0.52f to 0.14f, 0.52f to 0.72f, 0.44f to 0.84f, 0.28f to 0.80f, 0.29f to 0.68f, 0.46f to 0.67f, 0.68f to 0.75f, 0.80f to 0.82f, tip = "Tarik garis tegak tengah menembus kedua garis lalu buat simpul di bawah")
            ),
            "ま memiliki 3 goresan: dua garis mendatar sejajar lalu batang tegak bersimpul."
        ),
        'み' to KanaStrokeSpec(
            "み",
            listOf(
                s(0.28f to 0.24f, 0.52f to 0.21f, 0.44f to 0.48f, 0.34f to 0.74f, 0.22f to 0.76f, 0.20f to 0.64f, 0.34f to 0.54f, 0.62f to 0.56f, 0.82f to 0.68f, tip = "Tulis bentuk angka 2 bersimpul yang melengkung lebar ke kanan"),
                s(0.74f to 0.40f, 0.70f to 0.66f, 0.56f to 0.86f, tip = "Tarik garis lengkung pemotong dari kanan ke kiri bawah", end = "Harai")
            ),
            "み terdiri dari 2 goresan: tubuh seperti angka 2 lalu garis pemotong di kanan."
        ),
        'む' to KanaStrokeSpec(
            "む",
            listOf(
                s(0.20f to 0.32f, 0.40f to 0.30f, 0.56f to 0.28f, tip = "Tarik garis mendatar pendek di kiri atas"),
                s(0.38f to 0.16f, 0.38f to 0.62f, 0.28f to 0.68f, 0.22f to 0.58f, 0.32f to 0.48f, 0.40f to 0.56f, 0.38f to 0.78f, 0.56f to 0.84f, 0.76f to 0.80f, 0.78f to 0.64f, tip = "Tarik tegak, buat simpul kecil di kiri, turun lalu belok mendatar jauh ke kanan dan naik sedikit"),
                s(0.68f to 0.28f, 0.78f to 0.35f, 0.84f to 0.42f, tip = "Tambahkan titik miring di kanan atas")
            ),
            "む terdiri dari 3 goresan: garis mendatar, batang bersimpul panjang ke kanan, dan titik kanan atas."
        ),
        'め' to KanaStrokeSpec(
            "め",
            listOf(
                s(0.28f to 0.24f, 0.32f to 0.52f, 0.42f to 0.74f, 0.52f to 0.82f, tip = "Tarik garis melengkung turun dari kiri atas ke tengah bawah"),
                s(0.58f to 0.18f, 0.48f to 0.54f, 0.30f to 0.78f, 0.19f to 0.72f, 0.22f to 0.52f, 0.44f to 0.38f, 0.72f to 0.40f, 0.82f to 0.60f, 0.74f to 0.78f, 0.56f to 0.86f, tip = "Tarik turun menyilang lalu memutar besar ke kanan tanpa simpul akhir", end = "Harai")
            ),
            "め sama seperti ぬ (2 goresan), hanya saja ujung akhirnya menyapu halus tanpa simpul."
        ),
        'も' to KanaStrokeSpec(
            "も",
            listOf(
                s(0.46f to 0.15f, 0.40f to 0.56f, 0.42f to 0.76f, 0.56f to 0.85f, 0.74f to 0.78f, 0.78f to 0.60f, tip = "Tarik kail pancing dari atas ke bawah lalu melengkung naik ke kanan (goresan tegak duluan!)"),
                s(0.26f to 0.36f, 0.48f to 0.38f, 0.68f to 0.34f, tip = "Tarik garis mendatar pertama memotong batang kail"),
                s(0.26f to 0.56f, 0.48f to 0.58f, 0.68f to 0.54f, tip = "Tarik garis mendatar kedua di bawahnya")
            ),
            "Perhatian! Pada も, batang kail tegak ditulis PERTAMA, baru dua garis mendatarnya."
        ),

        // YA-row
        'や' to KanaStrokeSpec(
            "や",
            listOf(
                s(0.18f to 0.48f, 0.44f to 0.34f, 0.72f to 0.32f, 0.82f to 0.46f, 0.76f to 0.62f, 0.58f to 0.66f, tip = "Tarik lengkungan lebar dari kiri ke kanan atas lalu turun memutar"),
                s(0.54f to 0.16f, 0.60f to 0.24f, 0.64f to 0.32f, tip = "Buat titik miring kecil di bagian atas seperti tanduk"),
                s(0.32f to 0.20f, 0.40f to 0.52f, 0.50f to 0.86f, tip = "Tarik garis miring panjang dari kiri atas ke tengah bawah")
            ),
            "や terdiri dari 3 goresan: lengkungan besar, titik atas, lalu batang miring."
        ),
        'ゆ' to KanaStrokeSpec(
            "ゆ",
            listOf(
                s(0.24f to 0.24f, 0.22f to 0.58f, 0.26f to 0.76f, 0.36f to 0.50f, 0.56f to 0.32f, 0.76f to 0.36f, 0.82f to 0.56f, 0.72f to 0.74f, 0.52f to 0.78f, tip = "Tarik batang kiri ke bawah, pantul naik memutar lingkaran besar ke kanan"),
                s(0.56f to 0.16f, 0.58f to 0.54f, 0.54f to 0.76f, 0.44f to 0.88f, tip = "Tarik garis tegak memotong bagian kanan lingkaran hingga melengkung ke kiri bawah", end = "Harai")
            ),
            "ゆ terdiri dari 2 goresan: badan ikan melingkar lalu garis vertikal memotong di tengah-kanan."
        ),
        'よ' to KanaStrokeSpec(
            "よ",
            listOf(
                s(0.50f to 0.34f, 0.66f to 0.32f, 0.78f to 0.30f, tip = "Tarik garis mendatar pendek dari tengah ke kanan (duluan!)"),
                s(0.50f to 0.16f, 0.52f to 0.72f, 0.44f to 0.84f, 0.26f to 0.80f, 0.28f to 0.66f, 0.48f to 0.65f, 0.70f to 0.74f, 0.82f to 0.80f, tip = "Tarik garis tegak dari atas ke bawah lalu buat simpul pita di bawah")
            ),
            "よ terdiri dari 2 goresan: garis cabang mendatar dulu, baru batang tegak bersimpul."
        ),

        // RA-row
        'ら' to KanaStrokeSpec(
            "ら",
            listOf(
                s(0.38f to 0.16f, 0.52f to 0.21f, 0.62f to 0.27f, tip = "Buat garis miring pendek di bagian atas"),
                s(0.34f to 0.34f, 0.30f to 0.58f, 0.52f to 0.46f, 0.74f to 0.52f, 0.76f to 0.70f, 0.62f to 0.84f, 0.40f to 0.88f, tip = "Tarik turun di kiri lalu lengkung lebar ke kanan bawah seperti angka 5", end = "Harai")
            ),
            "ら memiliki 2 goresan: topi miring lalu lengkungan bawah mirip angka 5."
        ),
        'り' to KanaStrokeSpec(
            "り",
            listOf(
                s(0.32f to 0.20f, 0.30f to 0.52f, 0.34f to 0.68f, 0.42f to 0.58f, tip = "Tarik batang kiri ke bawah dengan kait kecil ke atas", end = "Hane"),
                s(0.66f to 0.18f, 0.69f to 0.50f, 0.64f to 0.74f, 0.48f to 0.88f, tip = "Tarik batang kanan lebih panjang melengkung halus ke kiri bawah", end = "Harai")
            ),
            "り terdiri dari 2 goresan sejajar; sisi kanan turun lebih panjang dan melengkung ke kiri."
        ),
        'る' to KanaStrokeSpec(
            "る",
            listOf(
                s(0.28f to 0.22f, 0.64f to 0.18f, 0.44f to 0.38f, 0.24f to 0.54f, 0.52f to 0.44f, 0.76f to 0.50f, 0.80f to 0.68f, 0.68f to 0.84f, 0.48f to 0.84f, 0.44f to 0.74f, 0.54f to 0.70f, 0.66f to 0.78f, tip = "Satu tarikan seperti angka 3 yang diakhiri dengan simpul lingkaran kecil di bawah")
            ),
            "る hanya 1 goresan seperti angka 3 dengan simpul bulat di ujung bawah."
        ),
        'れ' to KanaStrokeSpec(
            "れ",
            listOf(
                s(0.32f to 0.16f, 0.32f to 0.52f, 0.32f to 0.86f, tip = "Tarik garis tegak lurus di sisi kiri"),
                s(0.18f to 0.38f, 0.42f to 0.33f, 0.20f to 0.68f, 0.46f to 0.42f, 0.68f to 0.36f, 0.72f to 0.58f, 0.70f to 0.76f, 0.78f to 0.82f, 0.86f to 0.74f, tip = "Zigzag melintasi batang kiri, melengkung ke kanan lalu menjentik keluar di kanan bawah")
            ),
            "れ ditulis 2 goresan (mirip ね tetapi ujung akhirnya menjentik keluar, bukan melingkar)."
        ),
        'ろ' to KanaStrokeSpec(
            "ろ",
            listOf(
                s(0.28f to 0.22f, 0.64f to 0.18f, 0.44f to 0.38f, 0.24f to 0.54f, 0.54f to 0.46f, 0.76f to 0.54f, 0.76f to 0.74f, 0.58f to 0.85f, 0.36f to 0.86f, tip = "Satu tarikan seperti angka 3 yang berakhir menyapu halus tanpa simpul", end = "Harai")
            ),
            "ろ sama seperti る (1 goresan) tetapi tanpa simpul di ujung bawah."
        ),

        // WA-row + N
        'わ' to KanaStrokeSpec(
            "わ",
            listOf(
                s(0.30f to 0.16f, 0.30f to 0.52f, 0.30f to 0.86f, tip = "Tarik garis tegak lurus di sisi kiri"),
                s(0.18f to 0.38f, 0.42f to 0.33f, 0.20f to 0.68f, 0.48f to 0.40f, 0.72f to 0.38f, 0.82f to 0.56f, 0.74f to 0.76f, 0.52f to 0.86f, tip = "Zigzag melintasi batang kiri lalu buat perut melengkung lebar ke kanan bawah", end = "Harai")
            ),
            "わ terdiri dari 2 goresan (sekeluarga dengan ね dan れ, berujung perut bulat besar)."
        ),
        'を' to KanaStrokeSpec(
            "を",
            listOf(
                s(0.24f to 0.27f, 0.50f to 0.25f, 0.72f to 0.22f, tip = "Tarik garis mendatar di atas"),
                s(0.46f to 0.14f, 0.38f to 0.36f, 0.30f to 0.52f, 0.46f to 0.44f, 0.58f to 0.50f, 0.60f to 0.68f, tip = "Tarik turun miring ke kiri, naik sedikit lalu turun di tengah"),
                s(0.76f to 0.46f, 0.50f to 0.54f, 0.30f to 0.68f, 0.32f to 0.80f, 0.52f to 0.85f, 0.78f to 0.82f, tip = "Buat lengkungan huruf C lebar dari kanan memotong ke kiri bawah lalu lurus ke kanan")
            ),
            "を memiliki 3 goresan: garis mendatar, batang bertekuk tengah, lalu lengkungan C di bawah."
        ),
        'ん' to KanaStrokeSpec(
            "ん",
            listOf(
                s(0.48f to 0.16f, 0.36f to 0.48f, 0.22f to 0.80f, 0.38f to 0.58f, 0.52f to 0.54f, 0.58f to 0.68f, 0.64f to 0.80f, 0.78f to 0.76f, 0.86f to 0.62f, tip = "Satu tarikan miring dari atas ke kiri bawah, memantul naik sedikit lalu melengkung ke kanan atas", end = "Harai")
            ),
            "ん hanya 1 goresan mengalir mirip huruf 'h' kursif yang miring."
        )
    )
}
