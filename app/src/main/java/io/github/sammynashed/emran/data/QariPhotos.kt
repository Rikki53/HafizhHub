package io.github.sammynashed.emran.data

/**
 * Foto qari dari Wikimedia Commons (lisensi bebas), diverifikasi satu per satu
 * lewat Commons API (27 Des 2026, ditambah 11 qari katalog pada 2 Jan 2027 dari
 * 188 qari yang belum berfoto; sisanya tidak ada foto bebas terverifikasi
 * identitasnya di Commons/Wikidata): judul berkas, lisensi, dan atribusi di
 * bawah ini persis seperti metadata berkasnya. Total 48 qari berfoto. Qari yang
 * tidak ada di sini tetap tampil dengan avatar inisial.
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
        // Tambahan 2 Jan 2027: foto Commons terverifikasi per berkas (lisensi +
        // atribusi) dan identitas via Wikidata; lihat daftar di workspace.
        QariPhoto(
            name = "Abdul Aziz Al-Ahmad",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a0/%D8%B5%D9%88%D8%B1%D8%A9_%D8%B4%D8%AE%D8%B5%D9%8A%D8%A9_%D8%B9%D8%A8%D8%AF_%D8%A7%D9%84%D8%B9%D8%B2%D9%8A%D8%B2_%D8%A7%D9%84%D8%A3%D8%AD%D9%85%D8%AF.jpg/500px-%D8%B5%D9%88%D8%B1%D8%A9_%D8%B4%D8%AE%D8%B5%D9%8A%D8%A9_%D8%B9%D8%A8%D8%AF_%D8%A7%D9%84%D8%B9%D8%B2%D9%8A%D8%B2_%D8%A7%D9%84%D8%A3%D8%AD%D9%85%D8%AF.jpg",
            commonsFile = "File:صورة شخصية عبد العزيز الأحمد.jpg",
            attribution = "Ayman dhū alghiná",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Abdul Aziz Al-Ahmad adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("abdul"), surnames = setOf("ahmad"),
        ),
        QariPhoto(
            name = "Abdelbari Al-Toubayti",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/f/ff/Abdulbari_ath-Thubaity_delivering_sermon_at_Prophet%27s_Mosque_Medina.jpg/500px-Abdulbari_ath-Thubaity_delivering_sermon_at_Prophet%27s_Mosque_Medina.jpg",
            commonsFile = "File:Abdulbari ath-Thubaity delivering sermon at Prophet's Mosque Medina.jpg",
            attribution = "Unknown author",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Abdelbari Al-Toubayti adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("abdelbari"), surnames = setOf("toubayti"),
        ),
        QariPhoto(
            name = "Abdulbasit Abdulsamad",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b9/Abdul_Basit_Abd_us-Samad_in_South_Africa_in_1966_%283%29_%28cropped%29.jpg/500px-Abdul_Basit_Abd_us-Samad_in_South_Africa_in_1966_%283%29_%28cropped%29.jpg",
            commonsFile = "File:Abdul Basit Abd us-Samad in South Africa in 1966 (3) (cropped).jpg",
            attribution = "Unknown author",
            license = "Public domain",
            countryId = "Mesir", countryEn = "Egypt",
            bioId = "Abdulbasit Abdulsamad adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("abdulbasit"), surnames = setOf("abdulsamad"),
        ),
        QariPhoto(
            name = "Abdulhadi Kanakeri",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/18/Kanakery.tif/lossless-page1-500px-Kanakery.tif.png",
            commonsFile = "File:Kanakery.tif",
            attribution = "Radwanadeen",
            license = "CC BY-SA 4.0",
            countryId = "Suriah", countryEn = "Syria",
            bioId = "Abdulhadi Kanakeri adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("abdulhadi"), surnames = setOf("kanakeri"),
        ),
        QariPhoto(
            name = "Abdullah Al-Mattrod",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/4/41/Abdullah_Al_Matroud.jpg",
            commonsFile = "File:Abdullah Al Matroud.jpg",
            attribution = "Unknown author",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Abdullah Al-Mattrod adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("abdullah"), surnames = setOf("mattrod"),
        ),
        QariPhoto(
            name = "Abdulmohsen Al-Qasim",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a7/Abdulmohsen_Al-Qasim_3.png/500px-Abdulmohsen_Al-Qasim_3.png",
            commonsFile = "File:Abdulmohsen Al-Qasim 3.png",
            attribution = "Lectures from Al-Masjid Al-Haram",
            license = "CC BY 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Abdulmohsen Al-Qasim adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("abdulmohsen"), surnames = setOf("qasim"),
        ),
        QariPhoto(
            name = "Adel Al-Khalbany",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/82/Kalbani.jpg/500px-Kalbani.jpg",
            commonsFile = "File:Kalbani.jpg",
            attribution = "I3bdulghani",
            license = "CC BY-SA 3.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Adel Al-Khalbany adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("adel"), surnames = setOf("khalbany"),
        ),
        QariPhoto(
            name = "Ahmed Amer",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d1/%D8%A3%D8%AD%D9%85%D8%AF_%D8%B9%D8%A7%D9%85%D8%B1_%D9%81%D9%8A_%D8%A3%D8%AD%D8%AF_%D9%84%D9%82%D8%A7%D8%A1%D8%A7%D8%AA_%D8%A7%D9%84%D8%AA%D9%84%D8%A7%D9%88%D8%A9_%D8%A8%D9%82%D9%86%D8%A7%D8%A9_%D8%AF%D8%B1%D9%8A%D9%85.jpg/500px-%D8%A3%D8%AD%D9%85%D8%AF_%D8%B9%D8%A7%D9%85%D8%B1_%D9%81%D9%8A_%D8%A3%D8%AD%D8%AF_%D9%84%D9%82%D8%A7%D8%A1%D8%A7%D8%AA_%D8%A7%D9%84%D8%AA%D9%84%D8%A7%D9%88%D8%A9_%D8%A8%D9%82%D9%86%D8%A7%D8%A9_%D8%AF%D8%B1%D9%8A%D9%85.jpg",
            commonsFile = "File:أحمد عامر في أحد لقاءات التلاوة بقناة دريم.jpg",
            attribution = "درعمي",
            license = "CC0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Ahmed Amer adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("ahmed"), surnames = setOf("amer"),
        ),
        QariPhoto(
            name = "Ahmad Alhuthaifi",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/c7/Ahmad_Ali_al-Hudhaify_2.png/500px-Ahmad_Ali_al-Hudhaify_2.png",
            commonsFile = "File:Ahmad Ali al-Hudhaify 2.png",
            attribution = "Lectures from Al-Masjid Al-Haram",
            license = "CC BY 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Ahmad Alhuthaifi adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("ahmad"), surnames = setOf("huthaifi"),
        ),
        QariPhoto(
            name = "Ahmad Talib bin Humaid",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/74/%D8%A3%D8%AD%D9%85%D8%AF_%D8%A8%D9%86_%D8%B7%D8%A7%D9%84%D8%A8.jpg/500px-%D8%A3%D8%AD%D9%85%D8%AF_%D8%A8%D9%86_%D8%B7%D8%A7%D9%84%D8%A8.jpg",
            commonsFile = "File:أحمد بن طالب.jpg",
            attribution = "SirAbdulbarr",
            license = "CC0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Ahmad Talib bin Humaid adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("ahmad"), surnames = setOf("humaid"),
        ),
        QariPhoto(
            name = "Ahmad Nauina",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a9/DrAhmedNeinaa.jpg/500px-DrAhmedNeinaa.jpg",
            commonsFile = "File:DrAhmedNeinaa.jpg",
            attribution = "NeinaaQari",
            license = "CC BY-SA 4.0",
            countryId = "Mesir", countryEn = "Egypt",
            bioId = "Ahmad Nauina adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("ahmad"), surnames = setOf("nauina"),
        ),
        QariPhoto(
            name = "Ali Alhuthaifi",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/d/d7/Huthaify.jpg",
            commonsFile = "File:Huthaify.jpg",
            attribution = "Km.jahiruddin md. Babur",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Ali Alhuthaifi adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("ali"), surnames = setOf("huthaifi"),
        ),
        QariPhoto(
            name = "Ali Jaber",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/7c/%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%B9%D9%84%D9%8A_%D8%AC%D8%A7%D8%A8%D8%B1.png/500px-%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%B9%D9%84%D9%8A_%D8%AC%D8%A7%D8%A8%D8%B1.png",
            commonsFile = "File:الشيخ علي جابر.png",
            attribution = "Engalali9",
            license = "CC0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Ali Jaber adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("ali"), surnames = setOf("jaber"),
        ),
        QariPhoto(
            name = "Ayman Rushdi Swaid",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e2/Aymen_souaid.jpg/500px-Aymen_souaid.jpg",
            commonsFile = "File:Aymen souaid.jpg",
            attribution = "propagerlislam.net",
            license = "Public domain",
            countryId = "Suriah", countryEn = "Syria",
            bioId = "Ayman Rushdi Swaid adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("ayman"), surnames = setOf("swaid"),
        ),
        QariPhoto(
            name = "Bandar Balilah",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/8/87/Bandar_Baleela.jpg/500px-Bandar_Baleela.jpg",
            commonsFile = "File:Bandar Baleela.jpg",
            attribution = "محبين يحيى الزعبي",
            license = "CC BY-SA 3.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Bandar Balilah adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("bandar"), surnames = setOf("balilah"),
        ),
        QariPhoto(
            name = "Hazza Al-Balushi",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/61/Hazza_Al_Balushi_portrait.jpg/500px-Hazza_Al_Balushi_portrait.jpg",
            commonsFile = "File:Hazza Al Balushi portrait.jpg",
            attribution = "Hazza Al Balushi official team",
            license = "CC BY-SA 4.0",
            countryId = "Oman", countryEn = "Oman",
            bioId = "Hazza Al-Balushi adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("hazza"), surnames = setOf("balushi"),
        ),
        QariPhoto(
            name = "Khalid Almohana",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/c/ca/Khalid_al-Muhanna.png/500px-Khalid_al-Muhanna.png",
            commonsFile = "File:Khalid al-Muhanna.png",
            attribution = "Lectures from Al-Masjid Al-Haram",
            license = "CC BY 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Khalid Almohana adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("khalid"), surnames = setOf("mohana"),
        ),
        QariPhoto(
            name = "Aloyoon Al-Koshi",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/5/5e/%D8%B5%D9%88%D8%B1%D8%A9_%D9%84%D9%84%D9%82%D8%A7%D8%B1%D8%A6_%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%A7%D9%84%D8%B9%D9%8A%D9%88%D9%86_%D8%A7%D9%84%D9%83%D9%88%D8%B4%D9%8A.jpeg/500px-%D8%B5%D9%88%D8%B1%D8%A9_%D9%84%D9%84%D9%82%D8%A7%D8%B1%D8%A6_%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%A7%D9%84%D8%B9%D9%8A%D9%88%D9%86_%D8%A7%D9%84%D9%83%D9%88%D8%B4%D9%8A.jpeg",
            commonsFile = "File:صورة للقارئ الشيخ العيون الكوشي.jpeg",
            attribution = "Hamdaouiabde",
            license = "CC BY-SA 4.0",
            countryId = "Maroko", countryEn = "Morocco",
            bioId = "Aloyoon Al-Koshi adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("aloyoon"), surnames = setOf("koshi"),
        ),
        QariPhoto(
            name = "Mahmoud Ali Albanna",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/0/0c/President_Sadat_welcomes_Sheikh_Mahmoud_Ali_al-Banna_at_a_religious_celebration_%28cropped%29.jpg",
            commonsFile = "File:President Sadat welcomes Sheikh Mahmoud Ali al-Banna at a religious celebration (cropped).jpg",
            attribution = "Unknown author",
            license = "Public domain",
            countryId = "Mesir", countryEn = "Egypt",
            bioId = "Mahmoud Ali Albanna adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("mahmoud"), surnames = setOf("banna"),
        ),
        QariPhoto(
            name = "Mahmoud Khalil Al-Hussary",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/7/70/Hussary.jpg",
            commonsFile = "File:Hussary.jpg",
            attribution = "Zubairkhan1",
            license = "Public domain",
            countryId = "Mesir", countryEn = "Egypt",
            bioId = "Mahmoud Khalil Al-Hussary adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("mahmoud"), surnames = setOf("hussary"),
        ),
        QariPhoto(
            name = "Muamar (From Indonesia)",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/a/aa/Muammar_za.jpg",
            commonsFile = "File:Muammar za.jpg",
            attribution = "AWG97",
            license = "CC BY-SA 4.0",
            countryId = "Indonesia", countryEn = "Indonesia",
            bioId = "Muamar (From Indonesia) adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("muamar"), surnames = setOf("indonesia"),
        ),
        QariPhoto(
            name = "Mohammed Jibreel",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/3/32/Qari_Muhammad_Jebril%2C_Ramadan_2019.png",
            commonsFile = "File:Qari Muhammad Jebril, Ramadan 2019.png",
            attribution = "Alhidaya Croydon",
            license = "CC BY 3.0",
            countryId = "Mesir", countryEn = "Egypt",
            bioId = "Mohammed Jibreel adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("mohammed"), surnames = setOf("jibreel"),
        ),
        QariPhoto(
            name = "Mohammed Siddiq Al-Minshawi",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/e/ee/Elminshwey.jpg",
            commonsFile = "File:Elminshwey.jpg",
            attribution = "Unknown author",
            license = "Public domain",
            countryId = "Mesir", countryEn = "Egypt",
            bioId = "Mohammed Siddiq Al-Minshawi adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("mohammed"), surnames = setOf("minshawi"),
        ),
        QariPhoto(
            name = "Mohammad Refat",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/0/0e/Great_Rifat.jpg",
            commonsFile = "File:Great Rifat.jpg",
            attribution = "(tidak tercantum di Commons)",
            license = "CC BY-SA 3.0",
            countryId = "Mesir", countryEn = "Egypt",
            bioId = "Mohammad Refat adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("mohammad"), surnames = setOf("refat"),
        ),
        QariPhoto(
            name = "Mustafa Ismail",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/5/55/Mostafa_Ismaeel.jpg",
            commonsFile = "File:Mostafa Ismaeel.jpg",
            attribution = "Riad Shehata",
            license = "Public domain",
            countryId = "Mesir", countryEn = "Egypt",
            bioId = "Mustafa Ismail adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("mustafa"), surnames = setOf("ismail"),
        ),
        QariPhoto(
            name = "Raad Al Kurdi",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/d/d7/Raad_Mohammad_Al_Kurdi.png",
            commonsFile = "File:Raad Mohammad Al Kurdi.png",
            attribution = "Radi omar",
            license = "CC BY-SA 4.0",
            countryId = "Irak", countryEn = "Iraq",
            bioId = "Raad Al Kurdi adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("raad"), surnames = setOf("kurdi"),
        ),
        QariPhoto(
            name = "Salah Albudair",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/d/df/Salah_Ibn_Mohammed_Al_Budair.jpg/500px-Salah_Ibn_Mohammed_Al_Budair.jpg",
            commonsFile = "File:Salah Ibn Mohammed Al Budair.jpg",
            attribution = "Salah Al Budair",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Salah Albudair adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("salah"), surnames = setOf("budair"),
        ),
        QariPhoto(
            name = "Saleh Al-Talib",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b7/%D8%B5%D9%88%D8%B1%D8%A9_%D8%B4%D8%AE%D8%B5%D9%8A%D8%A9_%D8%B5%D8%A7%D9%84%D8%AD_%D8%A2%D9%84_%D8%B7%D8%A7%D9%84%D8%A8.jpg/500px-%D8%B5%D9%88%D8%B1%D8%A9_%D8%B4%D8%AE%D8%B5%D9%8A%D8%A9_%D8%B5%D8%A7%D9%84%D8%AD_%D8%A2%D9%84_%D8%B7%D8%A7%D9%84%D8%A8.jpg",
            commonsFile = "File:صورة شخصية صالح آل طالب.jpg",
            attribution = "Ayman dhū alghiná",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Saleh Al-Talib adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("saleh"), surnames = setOf("talib"),
        ),
        // Tambahan 2 Jan 2027: 11 qari katalog lagi berfoto bebas terverifikasi
        // identitas + lisensi per berkas (Wikidata/Commons). Total 48 berfoto.
        QariPhoto(
            name = "Abdullah Albuajan",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/96/Abdullah_Al-Baijan.jpg/500px-Abdullah_Al-Baijan.jpg",
            commonsFile = "File:Abdullah Al-Baijan.jpg",
            attribution = "ثورة صرمان 2025 (Wikimedia Commons)",
            license = "CC0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Abdullah Albuajan adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("abdullah"), surnames = setOf("buajan"),
        ),
        QariPhoto(
            name = "Abdulrasheed Soufi",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0a/Abdul-Rachid_Soufi.png/500px-Abdul-Rachid_Soufi.png",
            commonsFile = "File:Abdul-Rachid Soufi.png",
            attribution = "Abdul Rachid Soufi (Wikimedia Commons)",
            license = "Public domain",
            countryId = "Somalia", countryEn = "Somalia",
            bioId = "Abdulrasheed Soufi adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("abdulrasheed"), surnames = setOf("soufi"),
        ),
        QariPhoto(
            name = "Adel Ryyan",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/4/40/%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%B9%D8%A7%D8%AF%D9%84_%D8%B1%D9%8A%D8%A7%D9%86_2013-11-02_16-56.jpg/500px-%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%B9%D8%A7%D8%AF%D9%84_%D8%B1%D9%8A%D8%A7%D9%86_2013-11-02_16-56.jpg",
            commonsFile = "File:الشيخ عادل ريان 2013-11-02 16-56.jpg",
            attribution = "أبو عبيد الحضرمي (Wikimedia Commons)",
            license = "CC BY-SA 3.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Adel Ryyan adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("adel"), surnames = setOf("ryyan"),
        ),
        QariPhoto(
            name = "Ahmad Shaheen",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e0/%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%A3%D8%AD%D9%85%D8%AF_%D8%AE%D9%84%D9%8A%D9%84_%D8%B4%D8%A7%D9%87%D9%8A%D9%86.jpg/500px-%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%A3%D8%AD%D9%85%D8%AF_%D8%AE%D9%84%D9%8A%D9%84_%D8%B4%D8%A7%D9%87%D9%8A%D9%86.jpg",
            commonsFile = "File:الشيخ أحمد خليل شاهين.jpg",
            attribution = "Ahmed khalil shahin",
            license = "CC BY-SA 4.0",
            countryId = "", countryEn = "",
            bioId = "Ahmad Shaheen adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("ahmad"), surnames = setOf("shaheen"),
        ),
        QariPhoto(
            name = "Alzain Mohammad Ahmad",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/9e/%D8%A7%D9%84%D8%B2%D9%8A%D9%86_%D9%85%D8%AD%D9%85%D8%AF_%D8%A3%D8%AD%D9%85%D8%AF.png/500px-%D8%A7%D9%84%D8%B2%D9%8A%D9%86_%D9%85%D8%AD%D9%85%D8%AF_%D8%A3%D8%AD%D9%85%D8%AF.png",
            commonsFile = "File:الزين محمد أحمد.png",
            attribution = "Hammam haom",
            license = "CC BY-SA 4.0",
            countryId = "Sudan", countryEn = "Sudan",
            bioId = "Alzain Mohammad Ahmad adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("zain"), surnames = setOf("ahmad"),
        ),
        QariPhoto(
            name = "Bader Alturki",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/7/7d/Photo_of_badr_al-turki_in_2023.jpg/500px-Photo_of_badr_al-turki_in_2023.jpg",
            commonsFile = "File:Photo of badr al-turki in 2023.jpg",
            attribution = "Abo.ibrahim0",
            license = "CC0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Bader Alturki adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("bader"), surnames = setOf("turki"),
        ),
        QariPhoto(
            name = "Khalid Algamdi",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/9/99/%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%AE%D8%A7%D9%84%D8%AF_%D8%A7%D9%84%D8%BA%D8%A7%D9%85%D8%AF%D9%8A.jpg/500px-%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%AE%D8%A7%D9%84%D8%AF_%D8%A7%D9%84%D8%BA%D8%A7%D9%85%D8%AF%D9%8A.jpg",
            commonsFile = "File:الشيخ خالد الغامدي.jpg",
            attribution = "الشيخ هيثم الدخين",
            license = "CC BY-SA 4.0",
            countryId = "Arab Saudi", countryEn = "Saudi Arabia",
            bioId = "Khalid Algamdi adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("khalid"), surnames = setOf("gamdi"),
        ),
        QariPhoto(
            name = "Mohammad AlMonshed",
            photoUrl = "https://upload.wikimedia.org/wikipedia/commons/f/f0/%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D9%85%D8%AD%D9%85%D8%AF_%D8%A7%D9%84%D9%85%D9%86%D8%B4%D8%AF.webp",
            commonsFile = "File:الشيخ محمد المنشد.webp",
            attribution = "Ibn hesham",
            license = "CC BY-SA 4.0",
            countryId = "Mesir", countryEn = "Egypt",
            bioId = "Mohammad AlMonshed adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("mohammad"), surnames = setOf("monshed"),
        ),
        QariPhoto(
            name = "Mukhtar Al-Haj",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b9/%D8%A7%D9%84%D9%82%D8%A7%D8%B1%D8%A6_%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D9%85%D8%AE%D8%AA%D8%A7%D8%B1_%D8%A7%D9%84%D8%AD%D8%A7%D8%AC.jpg/500px-%D8%A7%D9%84%D9%82%D8%A7%D8%B1%D8%A6_%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D9%85%D8%AE%D8%AA%D8%A7%D8%B1_%D8%A7%D9%84%D8%AD%D8%A7%D8%AC.jpg",
            commonsFile = "File:القارئ الشيخ مختار الحاج.jpg",
            attribution = "Mukhtar-alhaaj",
            license = "CC BY-SA 4.0",
            countryId = "", countryEn = "",
            bioId = "Mukhtar Al-Haj adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("mukhtar"), surnames = setOf("haj"),
        ),
        QariPhoto(
            name = "Shirazad Taher",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/e/ed/%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%A7%D9%84%D9%85%D9%82%D8%B1%D8%A6_%D8%B4%D9%8A%D8%B1%D8%B2%D8%A7%D8%AF_%D8%B9%D8%A8%D8%AF%D8%A7%D9%84%D8%B1%D8%AD%D9%85%D9%86_%D8%B7%D8%A7%D9%87%D8%B1_%D8%A7%D9%84%D8%A3%D9%85%D9%8A%D9%86_%D8%A7%D9%84%D8%B9%D8%A7%D9%85_%D9%84%D9%85%D8%AC%D9%85%D8%B9_%D8%A7%D9%84%D9%82%D8%B1%D8%A7%D9%86_%D8%A7%D9%84%D9%83%D8%B1%D9%8A%D9%85_%D8%A8%D8%A7%D9%84%D8%B4%D8%A7%D8%B1%D9%82%D8%A9.jpg/500px-%D8%A7%D9%84%D8%B4%D9%8A%D8%AE_%D8%A7%D9%84%D9%85%D9%82%D8%B1%D8%A6_%D8%B4%D9%8A%D8%B1%D8%B2%D8%A7%D8%AF_%D8%B9%D8%A8%D8%AF%D8%A7%D9%84%D8%B1%D8%AD%D9%85%D9%86_%D8%B7%D8%A7%D9%87%D8%B1_%D8%A7%D9%84%D8%A3%D9%85%D9%8A%D9%86_%D8%A7%D9%84%D8%B9%D8%A7%D9%85_%D9%84%D9%85%D8%AC%D9%85%D8%B9_%D8%A7%D9%84%D9%82%D8%B1%D8%A7%D9%86_%D8%A7%D9%84%D9%83%D8%B1%D9%8A%D9%85_%D8%A8%D8%A7%D9%84%D8%B4%D8%A7%D8%B1%D9%82%D8%A9.jpg",
            commonsFile = "File:الشيخ المقرئ شيرزاد عبدالرحمن طاهر الأمين العام لمجمع القران الكريم بالشارقة.jpg",
            attribution = "Sherzaad1 (Wikimedia Commons)",
            license = "CC BY-SA 4.0",
            countryId = "", countryEn = "",
            bioId = "Shirazad Taher adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("shirazad"), surnames = setOf("taher"),
        ),
        QariPhoto(
            name = "Yahya Hawwa",
            photoUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1f/%D9%8A%D8%AD%D9%8A%D9%89_%D8%AD%D9%88%D9%89.jpg/500px-%D9%8A%D8%AD%D9%8A%D9%89_%D8%AD%D9%88%D9%89.jpg",
            commonsFile = "File:يحيى حوى.jpg",
            attribution = "Kouider bounama",
            license = "CC BY-SA 4.0",
            countryId = "Suriah", countryEn = "Syria",
            bioId = "Yahya Hawwa adalah qari yang rekaman murotalnya tersedia di katalog MP3Quran Hafizh Hub. Dengarkan bacaannya lewat tombol putar di halaman ini.",
            firstNames = setOf("yahya"), surnames = setOf("hawwa"),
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
