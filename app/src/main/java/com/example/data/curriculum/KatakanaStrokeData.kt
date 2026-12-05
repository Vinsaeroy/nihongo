package com.example.data.curriculum

/**
 * Normalized [0f..1f] stroke-order polylines and Indonesian writing instructions
 * for all 46 basic Katakana characters (ア–ン).
 */
internal object KatakanaStrokeData {
    private fun s(vararg pts: Pair<Float, Float>, tip: String, end: String = "Tome"): StrokeGuide =
        StrokeGuide(points = pts.toList(), tipId = tip, endingStyle = end)

    val specs: Map<Char, KanaStrokeSpec> = mapOf(
        // A-row
        'ア' to KanaStrokeSpec(
            "ア",
            listOf(
                s(0.20f to 0.24f, 0.78f to 0.24f, 0.66f to 0.40f, 0.56f to 0.50f, tip = "Tarik mendatar ke kanan lalu sapu tajam ke kiri bawah", end = "Harai"),
                s(0.48f to 0.40f, 0.46f to 0.66f, 0.34f to 0.86f, tip = "Tarik dari tengah ke bawah lalu melengkung ke kiri", end = "Harai")
            ),
            "ア memiliki 2 goresan tegas: atap menyudut dan kaki melengkung ke kiri."
        ),
        'イ' to KanaStrokeSpec(
            "イ",
            listOf(
                s(0.68f to 0.16f, 0.46f to 0.38f, 0.22f to 0.56f, tip = "Tarik garis miring melengkung dari kanan atas ke kiri tengah", end = "Harai"),
                s(0.52f to 0.38f, 0.52f to 0.64f, 0.52f to 0.86f, tip = "Tarik garis tegak lurus ke bawah dari tengah goresan pertama")
            ),
            "イ terdiri dari 2 goresan: miring ke kiri lalu garis tegak lurus."
        ),
        'ウ' to KanaStrokeSpec(
            "ウ",
            listOf(
                s(0.50f to 0.14f, 0.50f to 0.30f, tip = "Tarik garis tegak pendek di puncak tengah"),
                s(0.24f to 0.30f, 0.24f to 0.50f, tip = "Tarik garis tegak pendek di sisi kiri"),
                s(0.24f to 0.32f, 0.76f to 0.30f, 0.72f to 0.56f, 0.56f to 0.76f, 0.36f to 0.88f, tip = "Tarik mendatar ke kanan lalu turun melengkung ke kiri bawah", end = "Harai")
            ),
            "ウ memiliki 3 goresan: puncak tengah, tiang kiri, lalu atap yang melengkung ke kiri bawah."
        ),
        'エ' to KanaStrokeSpec(
            "エ",
            listOf(
                s(0.26f to 0.26f, 0.74f to 0.26f, tip = "Tarik garis mendatar atas"),
                s(0.50f to 0.26f, 0.50f to 0.76f, tip = "Tarik garis tegak lurus di tengah"),
                s(0.18f to 0.76f, 0.82f to 0.76f, tip = "Tarik garis mendatar bawah lebih panjang dari garis atas")
            ),
            "エ terdiri dari 3 goresan tegas seperti huruf kapital 'I'."
        ),
        'オ' to KanaStrokeSpec(
            "オ",
            listOf(
                s(0.20f to 0.34f, 0.80f to 0.34f, tip = "Tarik garis mendatar panjang"),
                s(0.58f to 0.16f, 0.58f to 0.84f, 0.44f to 0.76f, tip = "Tarik garis tegak lurus ke bawah lalu beri kait ke kiri", end = "Hane"),
                s(0.56f to 0.36f, 0.38f to 0.58f, 0.20f to 0.74f, tip = "Tarik garis miring dari perpotongan ke kiri bawah", end = "Harai")
            ),
            "オ memiliki 3 goresan: mendatar, tegak berkait, lalu sapuan miring ke kiri bawah."
        ),

        // KA-row
        'カ' to KanaStrokeSpec(
            "カ",
            listOf(
                s(0.20f to 0.36f, 0.76f to 0.34f, 0.70f to 0.70f, 0.62f to 0.84f, 0.48f to 0.76f, tip = "Tarik mendatar, belok turun tegas, lalu beri kait ke kiri", end = "Hane"),
                s(0.48f to 0.16f, 0.40f to 0.54f, 0.22f to 0.84f, tip = "Tarik garis miring panjang dari atas ke kiri bawah", end = "Harai")
            ),
            "カ mirip Hiragana か (2 goresan bersudut tegas tanpa titik kanan)."
        ),
        'キ' to KanaStrokeSpec(
            "キ",
            listOf(
                s(0.24f to 0.34f, 0.74f to 0.28f, tip = "Tarik garis mendatar pertama sedikit miring ke atas"),
                s(0.18f to 0.58f, 0.82f to 0.50f, tip = "Tarik garis mendatar kedua lebih panjang sejajar di bawahnya"),
                s(0.46f to 0.14f, 0.54f to 0.54f, 0.60f to 0.86f, tip = "Tarik garis tegak sedikit miring menembus kedua garis")
            ),
            "キ terdiri dari 3 goresan: dua garis mendatar sejajar lalu batang tegak miring."
        ),
        'ク' to KanaStrokeSpec(
            "ク",
            listOf(
                s(0.46f to 0.16f, 0.34f to 0.36f, 0.22f to 0.52f, tip = "Tarik garis miring pendek dari atas ke kiri", end = "Harai"),
                s(0.40f to 0.28f, 0.74f to 0.26f, 0.64f to 0.58f, 0.46f to 0.78f, 0.28f to 0.88f, tip = "Tarik mendatar lalu turun melengkung panjang ke kiri bawah", end = "Harai")
            ),
            "ク memiliki 2 goresan (beda dengan タ karena tidak ada garis pemotong di tengah)."
        ),
        'ケ' to KanaStrokeSpec(
            "ケ",
            listOf(
                s(0.40f to 0.16f, 0.30f to 0.38f, 0.20f to 0.56f, tip = "Tarik garis miring dari kiri atas ke kiri tengah", end = "Harai"),
                s(0.34f to 0.34f, 0.80f to 0.32f, tip = "Tarik garis mendatar panjang ke kanan"),
                s(0.58f to 0.34f, 0.54f to 0.64f, 0.36f to 0.86f, tip = "Tarik garis melengkung dari tengah garis mendatar ke kiri bawah", end = "Harai")
            ),
            "ケ terdiri dari 3 goresan bersudut rapi."
        ),
        'コ' to KanaStrokeSpec(
            "コ",
            listOf(
                s(0.24f to 0.26f, 0.74f to 0.26f, 0.74f to 0.76f, tip = "Tarik mendatar ke kanan lalu belok tajam tegak ke bawah"),
                s(0.24f to 0.76f, 0.74f to 0.76f, tip = "Tarik garis mendatar bawah bertemu sudut kanan bawah")
            ),
            "コ memiliki 2 goresan tegas membentuk kotak terbuka di sisi kiri."
        ),

        // SA-row
        'サ' to KanaStrokeSpec(
            "サ",
            listOf(
                s(0.18f to 0.36f, 0.82f to 0.36f, tip = "Tarik garis mendatar panjang"),
                s(0.34f to 0.20f, 0.34f to 0.56f, tip = "Tarik tiang tegak kiri yang lebih pendek"),
                s(0.64f to 0.16f, 0.64f to 0.54f, 0.56f to 0.74f, 0.38f to 0.86f, tip = "Tarik tiang tegak kanan lebih panjang lalu melengkung ke kiri bawah", end = "Harai")
            ),
            "サ memiliki 3 goresan: garis mendatar, tiang pendek kiri, dan tiang panjang melengkung kanan."
        ),
        'シ' to KanaStrokeSpec(
            "シ",
            listOf(
                s(0.26f to 0.22f, 0.38f to 0.29f, tip = "Buat titik miring atas agak mendatar (arah kiri ke kanan)"),
                s(0.20f to 0.44f, 0.33f to 0.51f, tip = "Buat titik miring kedua di bawahnya"),
                s(0.28f to 0.82f, 0.54f to 0.66f, 0.80f to 0.32f, tip = "PENTING: Sapu dari KIRI BAWAH naik melengkung ke KANAN ATAS!", end = "Harai")
            ),
            "Beda シ vs ツ: pada シ, dua titik tersusun vertikal dan goresan ke-3 menyapu NAIK dari kiri bawah ke kanan atas."
        ),
        'ス' to KanaStrokeSpec(
            "ス",
            listOf(
                s(0.26f to 0.24f, 0.74f to 0.22f, 0.58f to 0.54f, 0.38f to 0.74f, 0.20f to 0.86f, tip = "Tarik mendatar lalu turun menyapu panjang ke kiri bawah", end = "Harai"),
                s(0.56f to 0.54f, 0.70f to 0.68f, 0.82f to 0.82f, tip = "Tarik garis kaki miring ke kanan bawah")
            ),
            "ス terdiri dari 2 goresan seperti orang melangkah."
        ),
        'セ' to KanaStrokeSpec(
            "セ",
            listOf(
                s(0.18f to 0.44f, 0.80f to 0.34f, 0.68f to 0.50f, 0.58f to 0.58f, tip = "Tarik mendatar sedikit naik lalu kait tajam ke kiri bawah", end = "Harai"),
                s(0.38f to 0.18f, 0.38f to 0.74f, 0.46f to 0.82f, 0.80f to 0.82f, tip = "Tarik tegak dari atas, belok sudut di bawah lalu lurus panjang ke kanan")
            ),
            "セ hanya 2 goresan (lebih ringkas dari Hiragana せ)."
        ),
        'ソ' to KanaStrokeSpec(
            "ソ",
            listOf(
                s(0.28f to 0.22f, 0.34f to 0.36f, 0.38f to 0.44f, tip = "Buat garis pendek agak tegak di kiri atas"),
                s(0.76f to 0.20f, 0.64f to 0.54f, 0.46f to 0.76f, 0.30f to 0.86f, tip = "PENTING: Sapu TURUN dari kanan atas ke kiri bawah!", end = "Harai")
            ),
            "Beda ソ vs ン: pada ソ, goresan ke-2 menyapu TURUN dari atas ke bawah."
        ),

        // TA-row
        'タ' to KanaStrokeSpec(
            "タ",
            listOf(
                s(0.46f to 0.16f, 0.34f to 0.36f, 0.22f to 0.52f, tip = "Tarik garis miring ke kiri atas", end = "Harai"),
                s(0.40f to 0.26f, 0.74f to 0.24f, 0.64f to 0.56f, 0.44f to 0.78f, 0.26f to 0.88f, tip = "Tarik mendatar lalu turun melengkung panjang ke kiri bawah", end = "Harai"),
                s(0.38f to 0.44f, 0.50f to 0.52f, 0.58f to 0.58f, tip = "Tambahkan garis pendek miring di bagian dalam tengah")
            ),
            "タ sama seperti ク (2 goresan) ditambah 1 garis pendek di tengah (total 3 goresan)."
        ),
        'チ' to KanaStrokeSpec(
            "チ",
            listOf(
                s(0.68f to 0.18f, 0.48f to 0.24f, 0.28f to 0.28f, tip = "Tarik garis miring pendek dari kanan atas ke kiri", end = "Harai"),
                s(0.18f to 0.50f, 0.82f to 0.50f, tip = "Tarik garis mendatar panjang di tengah"),
                s(0.52f to 0.24f, 0.52f to 0.60f, 0.44f to 0.78f, 0.30f to 0.88f, tip = "Tarik tegak dari atas ke bawah lalu melengkung ke kiri", end = "Harai")
            ),
            "チ terdiri dari 3 goresan seperti karakter 千 (seribu)."
        ),
        'ツ' to KanaStrokeSpec(
            "ツ",
            listOf(
                s(0.24f to 0.24f, 0.30f to 0.38f, 0.33f to 0.44f, tip = "Buat garis pendek agak tegak pertama di kiri atas"),
                s(0.46f to 0.20f, 0.51f to 0.34f, 0.54f to 0.40f, tip = "Buat garis pendek agak tegak kedua di tengah atas"),
                s(0.80f to 0.22f, 0.68f to 0.56f, 0.48f to 0.76f, 0.30f to 0.86f, tip = "PENTING: Sapu TURUN dari kanan atas ke kiri bawah!", end = "Harai")
            ),
            "Pada ツ, dua titik berjajar mendatar di atas dan goresan ke-3 menyapu TURUN dari atas ke bawah."
        ),
        'テ' to KanaStrokeSpec(
            "テ",
            listOf(
                s(0.26f to 0.24f, 0.74f to 0.24f, tip = "Tarik garis mendatar atas"),
                s(0.18f to 0.48f, 0.82f to 0.48f, tip = "Tarik garis mendatar tengah lebih panjang"),
                s(0.52f to 0.48f, 0.50f to 0.70f, 0.36f to 0.88f, tip = "Tarik dari tengah garis kedua ke bawah lalu melengkung ke kiri", end = "Harai")
            ),
            "テ terdiri dari 3 goresan: dua garis mendatar sejajar dan kaki melengkung ke kiri."
        ),
        'ト' to KanaStrokeSpec(
            "ト",
            listOf(
                s(0.40f to 0.16f, 0.40f to 0.86f, tip = "Tarik garis tegak lurus dari atas ke bawah"),
                s(0.40f to 0.44f, 0.58f to 0.52f, 0.74f to 0.62f, tip = "Tarik garis cabang miring ke kanan bawah dari tengah batang")
            ),
            "ト sangat mudah: hanya 2 goresan (batang tegak + cabang kanan)."
        ),

        // NA-row
        'ナ' to KanaStrokeSpec(
            "ナ",
            listOf(
                s(0.18f to 0.38f, 0.82f to 0.38f, tip = "Tarik garis mendatar panjang"),
                s(0.52f to 0.16f, 0.50f to 0.56f, 0.38f to 0.76f, 0.24f to 0.86f, tip = "Tarik garis tegak memotong tengah lalu melengkung ke kiri bawah", end = "Harai")
            ),
            "ナ terdiri dari 2 goresan: mendatar panjang lalu batang tegak melengkung ke kiri."
        ),
        'ニ' to KanaStrokeSpec(
            "ニ",
            listOf(
                s(0.28f to 0.32f, 0.72f to 0.32f, tip = "Tarik garis mendatar atas lebih pendek"),
                s(0.18f to 0.72f, 0.82f to 0.72f, tip = "Tarik garis mendatar bawah lebih panjang")
            ),
            "ニ hanya 2 garis mendatar (sama seperti kanji angka dua 二)."
        ),
        'ヌ' to KanaStrokeSpec(
            "ヌ",
            listOf(
                s(0.24f to 0.24f, 0.74f to 0.24f, 0.58f to 0.58f, 0.38f to 0.78f, 0.20f to 0.86f, tip = "Tarik mendatar lalu sapu panjang ke kiri bawah", end = "Harai"),
                s(0.36f to 0.42f, 0.58f to 0.62f, 0.78f to 0.80f, tip = "Tarik garis silang memotong dari kiri tengah ke kanan bawah")
            ),
            "ヌ memiliki 2 goresan (mirip ス tetapi goresan kedua menembus ke atas-kiri)."
        ),
        'ネ' to KanaStrokeSpec(
            "ネ",
            listOf(
                s(0.46f to 0.14f, 0.54f to 0.22f, tip = "Buat titik miring kecil di puncak"),
                s(0.22f to 0.34f, 0.74f to 0.32f, 0.52f to 0.54f, 0.22f to 0.70f, tip = "Tarik mendatar lalu menyapu tajam ke kiri bawah", end = "Harai"),
                s(0.50f to 0.52f, 0.50f to 0.88f, tip = "Tarik garis tegak lurus ke bawah"),
                s(0.56f to 0.54f, 0.70f to 0.64f, 0.82f to 0.74f, tip = "Tambahkan kaki pendek miring ke kanan bawah")
            ),
            "ネ terdiri dari 4 goresan: puncak, atap menyapu, tiang tengah, dan kaki kanan."
        ),
        'ノ' to KanaStrokeSpec(
            "ノ",
            listOf(
                s(0.68f to 0.18f, 0.56f to 0.52f, 0.38f to 0.74f, 0.24f to 0.86f, tip = "Satu sapuan melengkung tegas dari kanan atas ke kiri bawah", end = "Harai")
            ),
            "ノ hanya 1 goresan sapuan miring ke kiri bawah."
        ),

        // HA-row
        'ハ' to KanaStrokeSpec(
            "ハ",
            listOf(
                s(0.38f to 0.26f, 0.30f to 0.56f, 0.18f to 0.80f, tip = "Tarik kaki kiri melengkung ke kiri bawah", end = "Harai"),
                s(0.60f to 0.26f, 0.70f to 0.56f, 0.84f to 0.80f, tip = "Tarik kaki kanan terbuka ke kanan bawah")
            ),
            "ハ terdiri dari 2 goresan seperti angka delapan (八) terbuka ke bawah."
        ),
        'ヒ' to KanaStrokeSpec(
            "ヒ",
            listOf(
                s(0.76f to 0.34f, 0.52f to 0.42f, 0.30f to 0.48f, tip = "Tarik garis miring dari kanan atas ke kiri tengah"),
                s(0.30f to 0.18f, 0.30f to 0.74f, 0.38f to 0.82f, 0.80f to 0.82f, tip = "Tarik garis tegak kiri lalu belok lurus panjang ke kanan")
            ),
            "ヒ terdiri dari 2 goresan: garis cabang dulu, lalu bentuk huruf L."
        ),
        'フ' to KanaStrokeSpec(
            "フ",
            listOf(
                s(0.22f to 0.26f, 0.76f to 0.26f, 0.64f to 0.58f, 0.46f to 0.78f, 0.28f to 0.86f, tip = "Satu tarikan mendatar ke kanan lalu turun melengkung ke kiri bawah", end = "Harai")
            ),
            "フ hanya 1 goresan tajam seperti angka 7 melengkung."
        ),
        'ヘ' to KanaStrokeSpec(
            "ヘ",
            listOf(
                s(0.16f to 0.58f, 0.32f to 0.38f, 0.40f to 0.34f, 0.62f to 0.54f, 0.86f to 0.72f, tip = "Satu tarikan naik pendek lalu turun panjang ke kanan bawah (sama dengan Hiragana へ)")
            ),
            "ヘ identik dengan Hiragana へ (1 goresan puncak bukit)."
        ),
        'ホ' to KanaStrokeSpec(
            "ホ",
            listOf(
                s(0.20f to 0.34f, 0.80f to 0.34f, tip = "Tarik garis mendatar"),
                s(0.50f to 0.16f, 0.50f to 0.86f, 0.40f to 0.78f, tip = "Tarik batang tegak tengah lalu beri kait kecil ke kiri", end = "Hane"),
                s(0.32f to 0.52f, 0.24f to 0.66f, 0.18f to 0.76f, tip = "Buat titik miring ke kiri bawah"),
                s(0.68f to 0.52f, 0.76f to 0.66f, 0.82f to 0.76f, tip = "Buat titik miring ke kanan bawah")
            ),
            "ホ terdiri dari 4 goresan seperti pohon (木) dengan dua titik di bawah."
        ),

        // MA-row
        'マ' to KanaStrokeSpec(
            "マ",
            listOf(
                s(0.20f to 0.28f, 0.80f to 0.26f, 0.64f to 0.48f, 0.52f to 0.62f, tip = "Tarik mendatar ke kanan lalu turun miring ke tengah", end = "Harai"),
                s(0.40f to 0.56f, 0.54f to 0.68f, 0.66f to 0.82f, tip = "Buat garis miring pendek di bawah bertemu ujung goresan pertama")
            ),
            "マ hanya 2 goresan bersudut rapi."
        ),
        'ミ' to KanaStrokeSpec(
            "ミ",
            listOf(
                s(0.30f to 0.22f, 0.52f to 0.28f, 0.70f to 0.34f, tip = "Tarik garis miring pertama di atas"),
                s(0.28f to 0.48f, 0.52f to 0.54f, 0.72f to 0.60f, tip = "Tarik garis miring kedua di tengah"),
                s(0.24f to 0.72f, 0.54f to 0.80f, 0.78f to 0.86f, tip = "Tarik garis miring ketiga paling panjang di bawah")
            ),
            "ミ terdiri dari 3 garis miring sejajar turun ke kanan."
        ),
        'ム' to KanaStrokeSpec(
            "ム",
            listOf(
                s(0.50f to 0.18f, 0.36f to 0.50f, 0.22f to 0.76f, 0.50f to 0.72f, 0.76f to 0.68f, tip = "Tarik miring dari atas ke kiri bawah lalu belok mendatar ke kanan"),
                s(0.66f to 0.50f, 0.76f to 0.66f, 0.84f to 0.82f, tip = "Tarik garis miring pendek mengunci sisi kanan bawah")
            ),
            "ム memiliki 2 goresan membentuk segitiga miring."
        ),
        'メ' to KanaStrokeSpec(
            "メ",
            listOf(
                s(0.66f to 0.18f, 0.52f to 0.52f, 0.36f to 0.74f, 0.22f to 0.86f, tip = "Tarik garis panjang melengkung dari kanan atas ke kiri bawah", end = "Harai"),
                s(0.32f to 0.36f, 0.54f to 0.54f, 0.74f to 0.72f, tip = "Tarik garis miring memotong dari kiri atas ke kanan bawah")
            ),
            "メ terdiri dari 2 goresan menyilang seperti huruf X."
        ),
        'モ' to KanaStrokeSpec(
            "モ",
            listOf(
                s(0.26f to 0.26f, 0.74f to 0.26f, tip = "Tarik garis mendatar atas"),
                s(0.18f to 0.52f, 0.82f to 0.52f, tip = "Tarik garis mendatar tengah lebih panjang"),
                s(0.46f to 0.26f, 0.46f to 0.74f, 0.54f to 0.82f, 0.78f to 0.82f, tip = "Tarik tegak dari garis pertama ke bawah lalu belok mendatar ke kanan")
            ),
            "モ terdiri dari 3 goresan: dua garis mendatar lalu huruf L dari garis pertama."
        ),

        // YA-row
        'ヤ' to KanaStrokeSpec(
            "ヤ",
            listOf(
                s(0.18f to 0.46f, 0.80f to 0.34f, 0.68f to 0.52f, 0.58f to 0.62f, tip = "Tarik mendatar sedikit naik lalu tekuk tajam ke kiri bawah", end = "Harai"),
                s(0.38f to 0.18f, 0.46f to 0.54f, 0.54f to 0.86f, tip = "Tarik garis miring panjang dari kiri atas ke tengah bawah")
            ),
            "ヤ hanya 2 goresan (versi tajam dari Hiragana や tanpa titik atas)."
        ),
        'ユ' to KanaStrokeSpec(
            "ユ",
            listOf(
                s(0.28f to 0.30f, 0.70f to 0.30f, 0.66f to 0.76f, tip = "Tarik mendatar ke kanan lalu belok turun tegas"),
                s(0.18f to 0.76f, 0.84f to 0.76f, tip = "Tarik garis dasar mendatar panjang melewati kanan")
            ),
            "ユ mirip コ (2 goresan) dengan garis bawah lebih panjang ke kanan."
        ),
        'ヨ' to KanaStrokeSpec(
            "ヨ",
            listOf(
                s(0.26f to 0.24f, 0.74f to 0.24f, 0.74f to 0.78f, tip = "Tarik mendatar atas lalu belok turun tegak di sisi kanan"),
                s(0.28f to 0.50f, 0.74f to 0.50f, tip = "Tarik garis mendatar tengah"),
                s(0.24f to 0.78f, 0.74f to 0.78f, tip = "Tarik garis mendatar bawah menutup sudut kanan")
            ),
            "ヨ terdiri dari 3 goresan seperti huruf E menghadap kiri."
        ),

        // RA-row
        'ラ' to KanaStrokeSpec(
            "ラ",
            listOf(
                s(0.28f to 0.24f, 0.72f to 0.24f, tip = "Tarik garis mendatar pendek di atas"),
                s(0.20f to 0.46f, 0.78f to 0.44f, 0.66f to 0.68f, 0.48f to 0.82f, 0.32f to 0.88f, tip = "Tarik garis mendatar kedua lalu turun melengkung ke kiri bawah", end = "Harai")
            ),
            "ラ terdiri dari 2 goresan: topi mendatar lalu bentuk フ di bawahnya."
        ),
        'リ' to KanaStrokeSpec(
            "リ",
            listOf(
                s(0.32f to 0.22f, 0.32f to 0.58f, tip = "Tarik garis tegak lurus pendek di sisi kiri"),
                s(0.66f to 0.18f, 0.66f to 0.56f, 0.58f to 0.76f, 0.42f to 0.88f, tip = "Tarik garis tegak kanan lebih panjang lalu melengkung ke kiri bawah", end = "Harai")
            ),
            "リ memiliki 2 goresan tegak sejajar yang tegas."
        ),
        'ル' to KanaStrokeSpec(
            "ル",
            listOf(
                s(0.36f to 0.24f, 0.34f to 0.62f, 0.22f to 0.84f, tip = "Tarik garis kiri tegak lalu melengkung keluar ke kiri bawah", end = "Harai"),
                s(0.58f to 0.20f, 0.58f to 0.80f, 0.74f to 0.70f, 0.86f to 0.54f, tip = "Tarik garis kanan lurus ke bawah lalu naik tajam ke kanan atas", end = "Hane")
            ),
            "ル terdiri dari 2 goresan: kaki kiri melengkung ke kiri, kaki kanan melenting ke kanan atas."
        ),
        'レ' to KanaStrokeSpec(
            "レ",
            listOf(
                s(0.32f to 0.20f, 0.32f to 0.80f, 0.56f to 0.68f, 0.80f to 0.48f, tip = "Satu tarikan tegak ke bawah lalu melenting tajam ke kanan atas", end = "Harai")
            ),
            "レ hanya 1 goresan tajam (seperti separuh kanan dari ル)."
        ),
        'ロ' to KanaStrokeSpec(
            "ロ",
            listOf(
                s(0.24f to 0.26f, 0.26f to 0.78f, tip = "Tarik sisi tegak kiri dari atas ke bawah"),
                s(0.24f to 0.26f, 0.76f to 0.26f, 0.74f to 0.78f, tip = "Tarik sisi atas lalu belok turun membentuk sisi kanan"),
                s(0.26f to 0.76f, 0.74f to 0.76f, tip = "Tutup bagian bawah dari kiri ke kanan")
            ),
            "ロ ditulis 3 goresan kotak (sama seperti urutan menulis kanji mulut 口)."
        ),

        // WA-row + N
        'ワ' to KanaStrokeSpec(
            "ワ",
            listOf(
                s(0.24f to 0.26f, 0.24f to 0.52f, tip = "Tarik garis tegak pendek di kiri atas"),
                s(0.24f to 0.28f, 0.76f to 0.26f, 0.68f to 0.58f, 0.52f to 0.78f, 0.34f to 0.88f, tip = "Tarik mendatar ke kanan lalu turun melengkung ke kiri bawah", end = "Harai")
            ),
            "ワ mirip ウ (2 goresan) tetapi tanpa puncak kecil di atas."
        ),
        'ヲ' to KanaStrokeSpec(
            "ヲ",
            listOf(
                s(0.22f to 0.26f, 0.78f to 0.26f, tip = "Tarik garis mendatar atas"),
                s(0.24f to 0.50f, 0.70f to 0.50f, tip = "Tarik garis mendatar tengah"),
                s(0.76f to 0.26f, 0.68f to 0.58f, 0.52f to 0.78f, 0.32f to 0.88f, tip = "Tarik sisi kanan turun melengkung panjang ke kiri bawah", end = "Harai")
            ),
            "ヲ terdiri dari 3 goresan: dua garis mendatar lalu sapuan melengkung di kanan."
        ),
        'ン' to KanaStrokeSpec(
            "ン",
            listOf(
                s(0.24f to 0.28f, 0.36f to 0.36f, 0.42f to 0.41f, tip = "Buat titik miring agak mendatar di kiri atas"),
                s(0.26f to 0.82f, 0.54f to 0.66f, 0.82f to 0.30f, tip = "PENTING: Sapu NAIK dari KIRI BAWAH ke KANAN ATAS!", end = "Harai")
            ),
            "Beda ン vs ソ: pada ン, titik atas lebih mendatar dan goresan ke-2 menyapu NAIK dari kiri bawah ke kanan atas."
        )
    )
}
