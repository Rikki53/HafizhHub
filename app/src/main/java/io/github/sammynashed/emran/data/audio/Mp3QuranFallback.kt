package io.github.sammynashed.emran.data.audio

/**
 * Katalog cadangan bawaan: qari populer MP3Quran beserta riwayatnya, diambil dari
 * api.mp3quran.net/v4 pada 27 Des 2026. Dipakai hanya bila katalog daring tidak bisa
 * diambil dan belum ada cache lokal, supaya layar Qari tidak kosong dan qari populer
 * tetap bisa dipilih/didengar. Daftar lengkap tetap diambil dari API bila internet jalan.
 */
object Mp3QuranFallback {
    val reciters: List<Mp3Reciter> = listOf(
        Mp3Reciter("mishary-alafasy", "مشاري العفاسي", "Mishary Alafasi", 2),
        Mp3Reciter("abdulrahman-sudais", "عبدالرحمن السديس", "Abdulrahman Alsudaes", 1),
        Mp3Reciter("yasser-dosari", "ياسر الدوسري", "Yasser Al-Dosari", 1),
        Mp3Reciter("maher-muaiqly", "ماهر المعيقلي", "Maher Al Meaqli", 3),
        Mp3Reciter("saud-shuraim", "سعود الشريم", "Saud Al-Shuraim", 1),
        Mp3Reciter("abdullah-juhani", "عبدالله عواد الجهني", "Abdullah Al-Johany", 1),
        Mp3Reciter("salah-budair", "صلاح البدير", "Salah Albudair", 1),
        Mp3Reciter("nasser-qatami", "ناصر القطامي", "Nasser Alqatami", 1),
        Mp3Reciter("saad-ghamdi", "سعد الغامدي", "Saad Al-Ghamdi", 1),
        Mp3Reciter("ahmad-ajmi", "أحمد بن علي العجمي", "Ahmad Al-Ajmy", 1),
        Mp3Reciter("abubakr-shatri", "شيخ أبو بكر الشاطري", "Shaik Abu Bakr Al Shatri", 1),
        Mp3Reciter("fares-abbad", "فارس عباد", "Fares Abbad", 1),
        Mp3Reciter("hani-rifai", "هاني الرفاعي", "Hani Arrifai", 1),
        Mp3Reciter("muhammad-ayyub", "محمد أيوب", "Mohammed Ayyub", 2),
        Mp3Reciter("ali-hudhaifi", "علي بن عبدالرحمن الحذيفي", "Ali Alhuthaifi", 3),
        Mp3Reciter("abdullah-basfar", "عبدالله بصفر", "Abdullah Basfer", 1),
        Mp3Reciter("khalid-jalil", "خالد الجليل", "Khalid Al-Jileel", 1),
        Mp3Reciter("islam-sobhi", "إسلام صبحي", "Islam Sobhi", 1),
        Mp3Reciter("raad-kurdi", "رعد محمد الكردي", "Raad Al Kurdi", 1),
        Mp3Reciter("abdulbasit-abdulsamad", "عبدالباسط عبدالصمد", "Abdulbasit Abdulsamad", 3),
        Mp3Reciter("mahmoud-husary", "محمود خليل الحصري", "Mahmoud Khalil Al-Hussary", 6),
        Mp3Reciter("muhammad-minshawi", "محمد صديق المنشاوي", "Mohammed Siddiq Al-Minshawi", 4),
        Mp3Reciter("muammar-za", "معمر الأندونيسي", "Muamar (From Indonesia)", 1),
        Mp3Reciter("idrees-abkar", "إدريس أبكر", "Idrees Abkr", 1),
    )

    private fun all(): Set<Int> = (1..114).toSet()

    val recitations: Map<String, List<Mp3Recitation>> = mapOf(
        "mishary-alafasy" to listOf(
            Mp3Recitation("mishary-alafasy/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server8.mp3quran.net/afs/"),
            Mp3Recitation("mishary-alafasy/r2", "الدُّورِي عَن الكِسَائِي", "murattal", setOf(12,14,25,87,97,99), "https://server8.mp3quran.net/afs/Rewayat-AlDorai-A-n-Al-Kisa-ai/"),
        ),
        "abdulrahman-sudais" to listOf(
            Mp3Recitation("abdulrahman-sudais/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server11.mp3quran.net/sds/"),
        ),
        "yasser-dosari" to listOf(
            Mp3Recitation("yasser-dosari/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server11.mp3quran.net/yasser/"),
        ),
        "maher-muaiqly" to listOf(
            Mp3Recitation("maher-muaiqly/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server12.mp3quran.net/maher/"),
            Mp3Recitation("maher-muaiqly/r2", "حَفْص عَن عَاصِم", "muallim", setOf(1,78,79,80,81,82,83,84,85,86,87,88,89,90,91,92,93,94,95,96,97,98,99,100,101,102,103,104,105,106,107,108,109,110,111,112,113,114), "https://server12.mp3quran.net/maher/Almusshaf-Al-Mo-lim/"),
            Mp3Recitation("maher-muaiqly/r3", "حَفْص عَن عَاصِم", "mujawwad", all(), "https://server12.mp3quran.net/maher/Almusshaf-Al-Mojawwad/"),
        ),
        "saud-shuraim" to listOf(
            Mp3Recitation("saud-shuraim/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server7.mp3quran.net/shur/"),
        ),
        "abdullah-juhani" to listOf(
            Mp3Recitation("abdullah-juhani/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server13.mp3quran.net/jhn/"),
        ),
        "salah-budair" to listOf(
            Mp3Recitation("salah-budair/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server6.mp3quran.net/s_bud/"),
        ),
        "nasser-qatami" to listOf(
            Mp3Recitation("nasser-qatami/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server6.mp3quran.net/qtm/"),
        ),
        "saad-ghamdi" to listOf(
            Mp3Recitation("saad-ghamdi/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server7.mp3quran.net/s_gmd/"),
        ),
        "ahmad-ajmi" to listOf(
            Mp3Recitation("ahmad-ajmi/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server10.mp3quran.net/ajm/"),
        ),
        "abubakr-shatri" to listOf(
            Mp3Recitation("abubakr-shatri/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server11.mp3quran.net/shatri/"),
        ),
        "fares-abbad" to listOf(
            Mp3Recitation("fares-abbad/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server8.mp3quran.net/frs_a/"),
        ),
        "hani-rifai" to listOf(
            Mp3Recitation("hani-rifai/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server8.mp3quran.net/hani/"),
        ),
        "muhammad-ayyub" to listOf(
            Mp3Recitation("muhammad-ayyub/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server8.mp3quran.net/ayyub/"),
            Mp3Recitation("muhammad-ayyub/r2", "حَفْص عَن عَاصِم", "featured", all(), "https://server16.mp3quran.net/ayyoub2/Rewayat-Hafs-A-n-Assem/"),
        ),
        "ali-hudhaifi" to listOf(
            Mp3Recitation("ali-hudhaifi/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server9.mp3quran.net/hthfi/"),
            Mp3Recitation("ali-hudhaifi/r2", "قَالُون عَن نَافِع", "murattal", all(), "https://server9.mp3quran.net/huthifi_qalon/"),
            Mp3Recitation("ali-hudhaifi/r3", "شُعْبَة عَن عَاصِم", "murattal", all(), "https://server9.mp3quran.net/hthfi/Rewayat-Sho-bah-A-n-Asim/"),
        ),
        "abdullah-basfar" to listOf(
            Mp3Recitation("abdullah-basfar/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server6.mp3quran.net/bsfr/"),
        ),
        "khalid-jalil" to listOf(
            Mp3Recitation("khalid-jalil/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server10.mp3quran.net/jleel/"),
        ),
        "islam-sobhi" to listOf(
            Mp3Recitation("islam-sobhi/r1", "حَفْص عَن عَاصِم", "murattal", setOf(1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,32,33,34,35,36,38,41,42,43,44,46,47,48,49,50,51,52,53,54,55,56,57,58,59,60,61,62,63,64,66,67,68,69,70,71,72,73,74,75,76,77,78,79,80,81,82,83,84,85,86,87,88,89,90,91,92,93,94,95,96,97,98,99,100,101,102,103,104,105,106,107,108,109,110,111,112,113,114), "https://server14.mp3quran.net/islam/Rewayat-Hafs-A-n-Assem/"),
        ),
        "raad-kurdi" to listOf(
            Mp3Recitation("raad-kurdi/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server6.mp3quran.net/kurdi/"),
        ),
        "abdulbasit-abdulsamad" to listOf(
            Mp3Recitation("abdulbasit-abdulsamad/r1", "حَفْص عَن عَاصِم", "mujawwad", all(), "https://server7.mp3quran.net/basit/Almusshaf-Al-Mojawwad/"),
            Mp3Recitation("abdulbasit-abdulsamad/r2", "وَرْش عَن نَافِع", "murattal", all(), "https://server7.mp3quran.net/basit/Rewayat-Warsh-A-n-Nafi/"),
            Mp3Recitation("abdulbasit-abdulsamad/r3", "حَفْص عَن عَاصِم", "murattal", all(), "https://server7.mp3quran.net/basit/"),
        ),
        "mahmoud-husary" to listOf(
            Mp3Recitation("mahmoud-husary/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server13.mp3quran.net/husr/"),
            Mp3Recitation("mahmoud-husary/r2", "حَفْص عَن عَاصِم", "mujawwad", all(), "https://server13.mp3quran.net/husr/Almusshaf-Al-Mojawwad/"),
            Mp3Recitation("mahmoud-husary/r3", "وَرْش عَن نَافِع", "murattal", all(), "https://server13.mp3quran.net/husr/Rewayat-Warsh-A-n-Nafi/"),
            Mp3Recitation("mahmoud-husary/r4", "الدُّورِي عَن أَبِي عَمْرو", "murattal", all(), "https://server13.mp3quran.net/husr/Rewayat-Aldori-A-n-Abi-Amr/"),
            Mp3Recitation("mahmoud-husary/r5", "قَالُون عَن نَافِع", "murattal", all(), "https://server13.mp3quran.net/husr/Rewayat-Qalon-A-n-Nafi/"),
            Mp3Recitation("mahmoud-husary/r6", "حَفْص عَن عَاصِم", "muallim", all(), "https://server13.mp3quran.net/husr/Almusshaf-Al-Mo-lim/"),
        ),
        "muhammad-minshawi" to listOf(
            Mp3Recitation("muhammad-minshawi/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server10.mp3quran.net/minsh/"),
            Mp3Recitation("muhammad-minshawi/r2", "حَفْص عَن عَاصِم", "mujawwad", all(), "https://server10.mp3quran.net/minsh/Almusshaf-Al-Mojawwad/"),
            Mp3Recitation("muhammad-minshawi/r3", "حَفْص عَن عَاصِم", "muallim", all(), "https://server10.mp3quran.net/minsh/Almusshaf-Al-Mo-lim/"),
            Mp3Recitation("muhammad-minshawi/r4", "حَفْص عَن عَاصِم", "archival", setOf(1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,17,18,19,20,21,22,25,26,27,28,29,30,31,32,33,36,37,38,39,40,41,42,43,44,45,46,47,48,49,50,51,52,53,54,55,56,57,58,59,60,61,62,63,64,65,66,67,68,69,70,71,72,73,74,75,76,77,78,79,80,81,82,83,84,85,86,87,88,89,90,91,92,93,94,95,96,97,98,99,100,101,102,103,104,105,106,107,108,109,110,111,112,113,114), "https://server10.mp3quran.net/minsh1387/"),
        ),
        "muammar-za" to listOf(
            Mp3Recitation("muammar-za/r1", "حَفْص عَن عَاصِم", "murattal", setOf(36,93,94,97,101,109,110,111), "https://server6.mp3quran.net/muamr/"),
        ),
        "idrees-abkar" to listOf(
            Mp3Recitation("idrees-abkar/r1", "حَفْص عَن عَاصِم", "murattal", all(), "https://server6.mp3quran.net/abkr/"),
        ),
    )
}
