package io.github.sammynashed.emran.data

/**
 * Foto qari terkenal dari Wikimedia Commons (lisensi bebas), diverifikasi satu per satu
 * lewat Commons API pada 27 Des 2026: judul berkas, lisensi, dan atribusi di bawah ini
 * persis seperti metadata berkasnya. Qari yang tidak ada di sini (atau fotonya tidak
 * ketemu di Commons, mis. Idris Abkar) tetap tampil dengan avatar inisial.
 *
 * Hanya qari berfoto di sini yang ditampilkan di halaman Qari dan katalog
 * tampilan (keputusan Riki 28 Des 2026): qari avatar generik/inisial tidak
 * ditampilkan lagi di sana, tetapi data audionya tidak dihapus dan tetap bisa
 * diputar dari tempat lain. Lihat [QariPhotos.hasPhoto].
 *
 * Kredit wajib ditampilkan di aplikasi dengan format
 * "Foto: [atribusi], [lisensi], Wikimedia Commons" — lihat [QariPhoto.creditLine].
 * Biografi ditulis sendiri dalam bahasa Indonesia dari fakta umum (Wikipedia),
 * bukan salinan teks aplikasi lain. Akun resmi hanya yang tercatat di Wikidata.
 */
data class QariPhoto(
    /** Nama tampil baku. */
    val name: String,
    /** URL thumbnail Wikimedia Commons (terverifikasi dari Commons API), null bila tidak ada foto bebas. */
    val photoUrl: String?,
    /** Judul berkas di Commons, untuk jejak verifikasi. */
    val commonsFile: String?,
    /** Nama fotografer/pemilik hak cipta sesuai metadata Commons. */
    val attribution: String?,
    /** Lisensi, mis. "CC BY-SA 4.0". */
    val license: String?,
    val countryId: String,
    val countryEn: String,
    /** Biografi singkat bahasa Indonesia, tulisan sendiri. */
    val bioId: String,
    /** Akun resmi terverifikasi (Wikidata): label -> URL. Kosong bila tidak terverifikasi. */
    val officialAccounts: List<Pair<String, String>> = emptyList(),
    /** Token nama depan (ternormalisasi) untuk pencocokan nama dari katalog. */
    val firstNames: Set<String>,
    /** Token nama belakang (ternormalisasi, awalan "al" dibuang). */
    val surnames: Set<String>,
) {
    val creditLine: String?
        get() = if (photoUrl != null && attribution != null && license != null)
            "Foto: $attribution, $license, Wikimedia Commons" else null
}

object QariPhotos {

    val ALL: List<QariPhoto> = listOf(
        QariPhoto(
            name = "Mishary Rashid Alafasy",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/99/Mishary_Rashid_Alafasy_portrait_blue_background.jpg/500px-Mishary_Rashid_Alafasy_portrait_blue_background.jpg",
            commonsFile = "File:Mishary Rashid Alafasy portrait blue background.jpg",
            attribution = "Mishary Rashid Alafasy",
            license = "CC BY-SA 4.0",
            countryId = "Kuwait", countryEn = "Kuwait",
            bioId = "Mishary Rashid Alafasy adalah qari asal Kuwait kelahiran 1976. Ia dikenal luas di dunia Muslim lewat rekaman murotalnya yang jernih dan tartil, dan pernah menjadi imam di Masjid Agung Kuwait. Selain tilawah, ia juga dikenal membawakan nasyid.",
            officialAccounts = listOf(
                "Instagram @alafasy" to "https://www.instagram.com/alafasy",
                "X @alafasy" to "https://x.com/alafasy",
            ),
            firstNames = setOf("mishary", "mishari"), surnames = setOf("afasy", "afasi"),
        ),
        QariPhoto(
            name = "Maher Al-Muaiqly",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/9/90/Maher_Al_Mueaqly.png",
            commonsFile = "File:Maher Al Mueaqly.png",
            attribution = "وليد أيوب",
            license = "CC BY-SA 3.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Maher Al-Muaiqly adalah qari asal Arab Saudi dan salah satu imam Masjidil Haram di Makkah. Bacaan murattalnya yang tenang dan jelas membuatnya termasuk qari yang paling sering didengar, terutama rekaman salat tarawih dari Masjidil Haram.",
            firstNames = setOf("maher"), surnames = setOf("muaiqly", "meaqli", "mueaqly", "muaiqli"),
        ),
        QariPhoto(
            name = "Abdul Rahman Al-Sudais",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/18/Abdul-Rahman_Al-Sudais_%28Cropped%2C_2011%29.jpg/500px-Abdul-Rahman_Al-Sudais_%28Cropped%2C_2011%29.jpg",
            commonsFile = "File:Abdul-Rahman Al-Sudais (Cropped, 2011).jpg",
            attribution = "Prime Minister's Office",
            license = "GODL-India",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Abdul Rahman Al-Sudais adalah imam dan khatib Masjidil Haram di Makkah sejak tahun 1984. Ia termasuk qari paling dikenal di dunia; rekaman tilawah dan doa qunutnya pada malam-malam Ramadan didengar jutaan orang setiap tahun.",
            firstNames = setOf("abdulrahman", "abdurrahman", "abdul", "abdur"),
            surnames = setOf("sudais", "sudaes"),
        ),
        QariPhoto(
            name = "Saud Al-Shuraim",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/5/5d/Saud_Shuraim_doing_the_Khutbah.png",
            commonsFile = "File:Saud Shuraim doing the Khutbah.png",
            attribution = "Sobi2203",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Saud Al-Shuraim adalah qari asal Arab Saudi yang lama menjadi imam dan khatib Masjidil Haram di Makkah. Suaranya yang khas dan bacaannya yang cepat namun jelas dikenal dari rekaman salat tarawih dan tahajud di Masjidil Haram.",
            firstNames = setOf("saud"), surnames = setOf("shuraim"),
        ),
        QariPhoto(
            name = "Saad Al-Ghamdi",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/43/Saad_al_Ghamdi.jpg/500px-Saad_al_Ghamdi.jpg",
            commonsFile = "File:Saad al Ghamdi.jpg",
            attribution = "الشيخ هيثم الدخين",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Saad Al-Ghamdi adalah qari asal Arab Saudi yang dikenal dengan bacaan tartil yang pelan, jernih, dan mudah diikuti. Rekaman murotalnya sering dipilih untuk belajar dan menghafal Al-Qur'an karena pelafalan tiap ayatnya sangat jelas.",
            firstNames = setOf("saad"), surnames = setOf("ghamdi"),
        ),
        QariPhoto(
            name = "Abdullah Awad Al-Juhani",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/2/25/Abdullah_Al_Juhany_%28Cropped%29.png/500px-Abdullah_Al_Juhany_%28Cropped%29.png",
            commonsFile = "File:Abdullah Al Juhany (Cropped).png",
            attribution = "الشيخ هيثم الدخين",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Abdullah Awad Al-Juhani adalah qari asal Arab Saudi dan salah satu imam Masjidil Haram di Makkah. Ia dikenal dengan suara yang lembut dan bacaan yang khusyuk, terutama pada salat tarawih dan tahajud Ramadan.",
            firstNames = setOf("abdullah", "abdullaah"),
            surnames = setOf("juhany", "johany", "juhani", "juhaynee", "juhaini"),
        ),
        QariPhoto(
            name = "Yasser Al-Dosari",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/8b/Yasser_Al-Dosari_%28cropped%29.jpg/500px-Yasser_Al-Dosari_%28cropped%29.jpg",
            commonsFile = "File:Yasser Al-Dosari (cropped).jpg",
            attribution = "MAL MALDIVE",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Yasser Al-Dosari adalah qari asal Arab Saudi kelahiran 1980 dan salah satu imam Masjidil Haram di Makkah. Ia dikenal dengan suara yang kuat dan bacaan yang penuh penghayatan, dan rekaman tilawahnya sangat populer di kalangan pendengar muda.",
            officialAccounts = listOf(
                "X @yasseraldosry" to "https://x.com/yasseraldosry",
            ),
            firstNames = setOf("yasser", "yaser"), surnames = setOf("dosari", "dossari", "dussary", "dosary"),
        ),
        QariPhoto(
            name = "Nasser Al-Qatami",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/ca/%D8%B5%D9%88%D8%B1%D8%A9_%D8%B4%D8%AE%D8%B5%D9%8A%D8%A9_%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D9%86%D8%A7%D8%B5%D8%B1_%D8%A7%D9%84%D9%82%D8%B7%D8%A7%D9%85%D9%8A.jpg/500px-%D8%B5%D9%88%D8%B1%D8%A9_%D8%B4%D8%AE%D8%B5%D9%8A%D8%A9_%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D9%86%D8%A7%D8%B5%D8%B1_%D8%A7%D9%84%D9%82%D8%B7%D8%A7%D9%85%D9%8A.jpg",
            commonsFile = "File:صورة شخصية الشيخ ناصر القطامي.jpg",
            attribution = "Ayman dhū alghiná",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Nasser Al-Qatami adalah qari asal Arab Saudi yang dikenal dengan bacaan yang lembut dan menyentuh. Rekaman murotalnya, terutama surah-surah pendek dan ayat-ayat doa, banyak didengar untuk ketenangan dan perenungan.",
            firstNames = setOf("nasser", "naser"), surnames = setOf("qatami"),
        ),
        QariPhoto(
            name = "Ahmad Al-Ajmy",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/e/e5/Ahmad_bin_Ali_Al-Ajmi.png",
            commonsFile = "File:Ahmad bin Ali Al-Ajmi.png",
            attribution = "أحمد زين",
            license = "CC BY-SA 3.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Ahmad Al-Ajmy adalah qari asal Arab Saudi yang dikenal dengan bacaan murattal yang sederhana dan jernih. Rekamannya termasuk yang paling lama beredar dan sering dipakai untuk mendengar Al-Qur'an secara rutin.",
            firstNames = setOf("ahmad", "ahmed"), surnames = setOf("ajmy", "ajmi"),
        ),
        // Foto bebasnya tidak ketemu di Wikimedia Commons (dicek 27 Des 2026): tetap inisial.
        QariPhoto(
            name = "Idris Abkar",
            photoUrl = null, commonsFile = null, attribution = null, license = null,
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Idris Abkar adalah qari asal Arab Saudi yang dikenal dengan bacaan yang khusyuk dan penuh penghayatan, terutama pada ayat-ayat tentang akhirat.",
            firstNames = setOf("idris", "idrees"), surnames = setOf("abkar", "abkr"),
        ),
    )

    private fun tokens(name: String): Set<String> =
        name.lowercase()
            .split(Regex("[^a-z]+"))
            .filter { it.isNotBlank() }
            .map { if (it.length > 4 && it.startsWith("al")) it.removePrefix("al") else it }
            .toSet()

    /**
     * Cari data foto/bio dari nama qari apa pun sumbernya (bawaan, katalog MP3Quran,
     * daftar putar): cocok bila nama depan DAN nama belakangnya sama-sama ada, jadi
     * qari lain bermarga sama tidak ikut tertukar. Null bila bukan qari terkenal di atas.
     */
    /** True bila qari ini punya foto bebas yang bisa ditampilkan (gerbang tampilan halaman Qari/katalog). */
    fun hasPhoto(name: String): Boolean = forName(name)?.photoUrl != null

    fun forName(name: String): QariPhoto? {
        val t = tokens(name)
        if (t.isEmpty()) return null
        return ALL.firstOrNull { q ->
            q.firstNames.any { it in t } && q.surnames.any { it in t }
        }
    }
}
