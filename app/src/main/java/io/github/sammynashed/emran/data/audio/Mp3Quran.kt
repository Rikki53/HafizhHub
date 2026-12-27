package io.github.sammynashed.emran.data.audio

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Katalog qari tambahan dari MP3Quran (api.mp3quran.net/v4, gratis, tanpa kunci).
 *
 * Respons nyata API (dicek 27 Des 2026): `GET /v4/reciters` terhalaman dengan kursor
 * (`links.next`, bawaan 50 per halaman, total 247 qari saat dicek; parameter `limit`
 * menerima sampai 200, jadi katalog lengkap cukup 2 permintaan berurutan, bukan 5 —
 * di HP dengan internet lambat 5 permintaan berurutan yang gagal satu saja membuat
 * seluruh katalog gagal, dan itulah penyebab "Katalog tidak bisa diambil" padahal
 * internet ada), tiap qari punya `code`,
 * `name` (Arab), `name_latin`, dan `recitation_count`. `GET /v4/recitations?reciter=<code>`
 * memberi daftar riwayat/gaya: `code` ("<qari>/r1"), `riwayahs[].name`, `style`,
 * `coverage.surahs` (surah yang tersedia), dan `audio.base` — berkas surah adalah
 * `<base>%03d.mp3` (mis. https://server6.mp3quran.net/akdr/001.mp3).
 *
 * Daftar qari dan riwayatnya di-cache lokal (seminggu) supaya tidak fetch tiap membuka
 * layar; cache basi tetap dipakai bila jaringan gagal. Internet hanya dipakai untuk
 * katalog ini, streaming, dan unduhan murotal yang diminta pengguna — tanpa akun,
 * tanpa pelacakan, dan data pribadi tetap di HP.
 */
data class Mp3Reciter(
    val code: String,
    val nameAr: String,
    val nameLatin: String,
    val recitationCount: Int,
)

data class Mp3Recitation(
    /** "<qari>/r1" dari API. */
    val code: String,
    val riwayahAr: String,
    val style: String,
    val surahs: Set<Int>,
    val baseUrl: String,
    /**
     * `has_ayah_timings` dari API: penanda waktu per ayat tersedia untuk riwayat ini.
     * Cache lama yang belum punya kolom ini terbaca false (aman: UI menyatakan penanda
     * belum tersedia, bukan mengarang), dan terisi sendiri saat katalog diambil ulang.
     */
    val hasAyahTimings: Boolean = false,
) {
    /**
     * Sebagai [Reciter] surah-utuh biasa, jadi player, antrean, timer tidur, dan
     * pengunduh yang sudah ada langsung bisa memakainya. Id aman untuk nama folder
     * dan mediaId (tanpa ':' atau '/').
     */
    fun toReciter(reciter: Mp3Reciter): Reciter = Reciter(
        id = "mp3quran_" + code.replace('/', '_').replace('-', '_'),
        ar = reciter.nameAr,
        en = reciter.nameLatin,
        folder = "",
        // Perkiraan kasar saja untuk label ukuran unduhan (berkas MP3Quran umumnya
        // 64–128 kbps); angka pastinya baru diketahui setelah berkas tiba.
        bytesPerWord = 18_000,
        surahUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/",
        missing = (1..114).filter { it !in surahs }.toSet(),
    )
}

/**
 * Penanda waktu satu ayat di dalam berkas surah utuh MP3Quran.
 * [ayah] 0 = basmalah pembuka, -1 = isti'adzah; ayat biasa mulai dari 1.
 * Urutan daftar mengikuti waktu dan satu ayat bisa muncul berulang
 * (qari mengulang ayat), jadi jangan jadikan [ayah] kunci unik.
 */
data class AyahTiming(
    val ayah: Int,
    val startMs: Long,
    val endMs: Long,
)

/** Hasil ambil katalog: daftar qari, dan dari mana daftar itu datang. */
data class Mp3Catalog(
    val reciters: List<Mp3Reciter>,
    /** true bila ini daftar populer bawaan karena katalog daring gagal diambil. */
    val fromFallback: Boolean = false,
    /** Alasan kegagalan daring dalam bahasa sederhana (untuk ditampilkan apa adanya). */
    val errorNote: String? = null,
)

object Mp3Quran {
    private const val HOST = "https://api.mp3quran.net"
    private const val API = "$HOST/v4"
    private const val CACHE_MS = 7L * 24 * 60 * 60 * 1000

    /** Penanda ayat nyaris tidak pernah berubah; cache sebulan menghemat data ibu-ibu. */
    private const val TIMING_CACHE_MS = 30L * 24 * 60 * 60 * 1000

    fun isMp3Quran(reciter: Reciter) = reciter.id.startsWith("mp3quran_")

    /** Id [Reciter] dari kode riwayat, persis seperti [Mp3Recitation.toReciter]. */
    fun reciterIdFor(recitationCode: String) =
        "mp3quran_" + recitationCode.replace('/', '_').replace('-', '_')

    /**
     * Balikan [reciterIdFor] tanpa konteks — HANYA tebakan terbaik, karena transformasinya
     * tidak satu-satu: kode qari berstrip ("mishary-alafasy") dan kode bergaris bawah
     * sama-sama menjadi garis bawah di id. Di sini garis bawah dianggap strip (kode
     * MP3Quran memang lazim berstrip) dan segmen terakhir "_r<angka>" dianggap "/r<angka>".
     * Untuk hasil pasti pakai [recitationCodeFromReciterId] versi Context, yang mencari
     * pemetaan tersimpan/cache katalog dulu sebelum menebak.
     */
    fun recitationCodeFromReciterId(id: String): String? {
        if (!id.startsWith("mp3quran_")) return null
        val rest = id.removePrefix("mp3quran_")
        val m = Regex("^(.+)_r(\\d+)$").matchEntire(rest) ?: return null
        return m.groupValues[1].replace('_', '-') + "/r" + m.groupValues[2]
    }

    /**
     * Kode riwayat ("<qari>/r1") dari id [Reciter] MP3Quran, dicari berurutan:
     * pemetaan yang pernah disimpan saat riwayat diambil, cache riwayat di disk,
     * daftar qari populer bawaan, terakhir tebakan [recitationCodeFromReciterId].
     * Null bila id bukan qari MP3Quran.
     */
    suspend fun recitationCodeFromReciterId(context: Context, id: String): String? =
        withContext(Dispatchers.IO) {
            if (!id.startsWith("mp3quran_")) return@withContext null
            runCatching {
                val map = JSONObject(idMapCache(context).takeIf { it.exists() }?.readText() ?: "{}")
                map.optString(id).takeIf { it.isNotBlank() }
            }.getOrNull()?.let { return@withContext it }
            // Cache riwayat per qari: cocokkan transformasi maju tiap kode di dalamnya.
            runCatching {
                cacheDir(context).listFiles { f -> f.name.startsWith("recitations-") }
                    ?.forEach { f ->
                        val arr = runCatching { JSONArray(f.readText()) }.getOrNull() ?: return@forEach
                        for (i in 0 until arr.length()) {
                            val code = arr.optJSONObject(i)?.optString("code").orEmpty()
                            if (code.isNotBlank() && reciterIdFor(code) == id) return@withContext code
                        }
                    }
            }
            Mp3QuranFallback.recitations.values.flatten()
                .firstOrNull { reciterIdFor(it.code) == id }?.let { return@withContext it.code }
            recitationCodeFromReciterId(id)
        }

    private fun idMapCache(context: Context) = File(cacheDir(context), "id-map.json")

    /** Ingat pasangan id -> kode riwayat selagi kodenya ada di tangan (lihat di atas). */
    private fun rememberIdMappings(context: Context, recitations: List<Mp3Recitation>) {
        if (recitations.isEmpty()) return
        runCatching {
            val f = idMapCache(context)
            val map = runCatching { JSONObject(if (f.exists()) f.readText() else "{}") }
                .getOrDefault(JSONObject())
            var changed = false
            for (r in recitations) {
                if (r.code.isBlank()) continue
                val id = reciterIdFor(r.code)
                if (map.optString(id) != r.code) { map.put(id, r.code); changed = true }
            }
            if (changed) f.writeText(map.toString())
        }
    }

    private fun timingsCache(context: Context, recitationCode: String, surah: Int) = File(
        cacheDir(context),
        "timings-" + recitationCode.replace(Regex("[^A-Za-z0-9_-]"), "_") + "-$surah.json",
    )

    /**
     * Penanda waktu ayat untuk satu surah dari satu riwayat MP3Quran
     * (`GET /v4/recitations/{qari}/r{n}/surahs/{surah}/ayah-timings`, terverifikasi
     * 27 Des 2026). Hasil di-cache lokal 30 hari; cache basi tetap dipakai bila
     * jaringan gagal. HTTP 404 artinya qari ini memang tidak punya penanda untuk
     * surah itu: kembalikan daftar kosong (dan ingat sebulan, supaya tidak
     * ditanyakan berulang) — pemanggil menampilkan catatan jujur, bukan tebakan.
     * Kegagalan jaringan tanpa cache juga daftar kosong, bukan pengecualian:
     * highlight ayat tidak boleh menggagalkan pemutaran.
     */
    suspend fun ayahTimings(context: Context, recitationCode: String, surah: Int): List<AyahTiming> =
        withContext(Dispatchers.IO) {
            if (surah !in 1..114) return@withContext emptyList()
            val parts = recitationCode.split('/')
            if (parts.size != 2 || parts.any { it.isBlank() }) return@withContext emptyList()
            val cache = timingsCache(context, recitationCode, surah)
            fun fromCache(): List<AyahTiming>? =
                if (cache.exists()) runCatching { parseTimings(cache.readText()) }.getOrNull() else null
            if (cache.exists() && System.currentTimeMillis() - cache.lastModified() < TIMING_CACHE_MS) {
                fromCache()?.let { return@withContext it }
            }
            val url = "$API/recitations/" + URLEncoder.encode(parts[0], "UTF-8") +
                "/" + URLEncoder.encode(parts[1], "UTF-8") + "/surahs/$surah/ayah-timings"
            try {
                val body = fetch(url)
                val parsed = parseTimings(body)
                runCatching { cache.writeText(body) }
                parsed
            } catch (e: Exception) {
                if (e is IOException && e.message == "HTTP 404") {
                    // Tidak ada penanda: simpan jawaban kosong agar tidak fetch berulang.
                    runCatching { cache.writeText("{\"data\":{\"surah\":$surah,\"complete\":false,\"ayahs\":[]}}") }
                    return@withContext emptyList()
                }
                fromCache() ?: emptyList()
            }
        }

    /** Parse defensif: baris rusak dilewati, bukan menggagalkan seluruh daftar. */
    private fun parseTimings(body: String): List<AyahTiming> {
        val ayahs = JSONObject(body).optJSONObject("data")?.optJSONArray("ayahs") ?: return emptyList()
        return buildList {
            for (i in 0 until ayahs.length()) {
                val row = ayahs.optJSONArray(i) ?: continue
                if (row.length() < 3) continue
                val ayah = row.optInt(0, Int.MIN_VALUE)
                val start = row.optLong(1, -1L)
                val end = row.optLong(2, -1L)
                if (ayah == Int.MIN_VALUE || start < 0 || end < start) continue
                add(AyahTiming(ayah, start, end))
            }
        }.sortedBy { it.startMs }
    }

    private fun cacheDir(context: Context) = File(context.filesDir, "mp3quran").apply { mkdirs() }
    private fun recitersCache(context: Context) = File(cacheDir(context), "reciters.json")
    private fun recitationsCache(context: Context, code: String) =
        File(cacheDir(context), "recitations-" + code.replace(Regex("[^A-Za-z0-9_-]"), "_") + ".json")

    private fun fresh(file: File) = file.exists() && System.currentTimeMillis() - file.lastModified() < CACHE_MS

    /** Semua qari MP3Quran; dari cache lokal bila masih segar, jaringan hanya bila perlu. */
    suspend fun reciters(context: Context, forceRefresh: Boolean = false): Mp3Catalog =
        withContext(Dispatchers.IO) {
            val cache = recitersCache(context)
            if (!forceRefresh && fresh(cache)) {
                runCatching { parseReciters(JSONArray(cache.readText())) }.getOrNull()
                    ?.takeIf { it.isNotEmpty() }?.let { return@withContext Mp3Catalog(it) }
            }
            val all = JSONArray()
            var failure: Exception? = null
            try {
                // limit=200: katalog lengkap 2 halaman, bukan 5 (lihat catatan di atas).
                var next: String? = "/v4/reciters?limit=200"
                var guard = 0
                while (next != null && guard++ < 10) {
                    val page = JSONObject(fetchWithRetry(HOST + next))
                    val data = page.optJSONArray("data") ?: JSONArray()
                    for (i in 0 until data.length()) all.put(data.getJSONObject(i))
                    next = page.optJSONObject("links")?.optString("next")?.takeIf { it.isNotBlank() }
                }
            } catch (e: Exception) {
                failure = e
            }
            val parsed = parseReciters(all)
            if (failure == null && parsed.isNotEmpty()) {
                runCatching { cache.writeText(all.toString()) }
                return@withContext Mp3Catalog(parsed)
            }
            // Sebagian halaman berhasil: tampilkan yang ada (jangan cache sebagai lengkap).
            if (parsed.size >= 50) {
                return@withContext Mp3Catalog(parsed, errorNote = errorNote(failure))
            }
            // Jaringan gagal total: cache basi jauh lebih baik daripada layar kosong.
            if (cache.exists()) {
                runCatching { parseReciters(JSONArray(cache.readText())) }.getOrNull()
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { return@withContext Mp3Catalog(it, errorNote = errorNote(failure)) }
            }
            // Terakhir: qari populer bawaan, supaya layar tidak kosong dan tetap bisa dipilih.
            Mp3Catalog(
                Mp3QuranFallback.reciters.sortedBy { it.nameLatin.lowercase() },
                fromFallback = true,
                errorNote = errorNote(failure),
            )
        }

    /** Alasan gagal yang jujur dan sederhana, untuk ibu-ibu: bukan "periksa internet" untuk semua hal. */
    private fun errorNote(e: Exception?): String? = when (e) {
        null -> null
        is java.net.UnknownHostException -> "no-dns"
        is java.net.SocketTimeoutException -> "timeout"
        is IOException -> e.message?.takeIf { it.startsWith("HTTP ") } ?: "network"
        else -> "network"
    }

    /** Riwayat/gaya bacaan satu qari (biasanya satu; sebagian punya beberapa). */
    suspend fun recitations(context: Context, reciterCode: String): List<Mp3Recitation> =
        withContext(Dispatchers.IO) {
            val cache = recitationsCache(context, reciterCode)
            if (fresh(cache)) {
                runCatching { parseRecitations(JSONArray(cache.readText())) }.getOrNull()
                    ?.takeIf { it.isNotEmpty() }?.let { rememberIdMappings(context, it); return@withContext it }
            }
            try {
                val url = "$API/recitations?reciter=" + URLEncoder.encode(reciterCode, "UTF-8")
                val data = JSONObject(fetchWithRetry(url)).optJSONArray("data") ?: JSONArray()
                val parsed = parseRecitations(data)
                if (parsed.isEmpty()) throw IOException("MP3Quran returned no recitations for $reciterCode")
                runCatching { cache.writeText(data.toString()) }
                rememberIdMappings(context, parsed)
                parsed
            } catch (e: Exception) {
                if (cache.exists()) {
                    runCatching { parseRecitations(JSONArray(cache.readText())) }.getOrNull()
                        ?.takeIf { it.isNotEmpty() }?.let { return@withContext it }
                }
                // Qari populer bawaan tetap bisa dipilih walau API tidak terjangkau.
                Mp3QuranFallback.recitations[reciterCode]?.let { return@withContext it }
                throw e
            }
        }

    private fun parseReciters(data: JSONArray): List<Mp3Reciter> = buildList {
        for (i in 0 until data.length()) {
            val o = data.optJSONObject(i) ?: continue
            val code = o.optString("code").takeIf { it.isNotBlank() } ?: continue
            add(
                Mp3Reciter(
                    code = code,
                    nameAr = o.optString("name"),
                    nameLatin = o.optString("name_latin").ifBlank { o.optString("name") },
                    recitationCount = o.optInt("recitation_count", 1),
                ),
            )
        }
    }.sortedBy { it.nameLatin.lowercase() }

    private fun parseRecitations(data: JSONArray): List<Mp3Recitation> = buildList {
        for (i in 0 until data.length()) {
            val o = data.optJSONObject(i) ?: continue
            val base = o.optJSONObject("audio")?.optString("base")?.takeIf { it.isNotBlank() } ?: continue
            val surahs = o.optJSONObject("coverage")?.optJSONArray("surahs")
                ?.let { arr -> (0 until arr.length()).mapNotNull { arr.optInt(it).takeIf { s -> s in 1..114 } }.toSet() }
                ?: (1..114).toSet()
            val riwayah = o.optJSONArray("riwayahs")?.optJSONObject(0)?.optString("name").orEmpty()
            add(
                Mp3Recitation(
                    code = o.optString("code"),
                    riwayahAr = riwayah,
                    style = o.optString("style"),
                    surahs = surahs,
                    baseUrl = base,
                    hasAyahTimings = o.optBoolean("has_ayah_timings", false),
                ),
            )
        }
    }

    /** Satu halaman boleh gagal sesaat di internet HP; coba lagi sebelum menyerah. */
    private fun fetchWithRetry(url: String): String {
        var last: Exception? = null
        for (attempt in 0 until 3) {
            try {
                return fetch(url)
            } catch (e: Exception) {
                last = e
                // HTTP 4xx tidak akan berubah dengan mencoba lagi.
                if (e is IOException && e.message?.startsWith("HTTP 4") == true) throw e
                if (attempt < 2) Thread.sleep(if (attempt == 0) 700 else 1800)
            }
        }
        throw last ?: IOException("network")
    }

    private fun fetch(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 12_000
        c.readTimeout = 25_000
        c.setRequestProperty("Accept", "application/json")
        // Nama Arab + name_latin yang stabil, apa pun bahasa HP-nya.
        c.setRequestProperty("Accept-Language", "ar")
        c.setRequestProperty("User-Agent", "HafizhHub (Android)")
        try {
            if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode}")
            return c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            c.disconnect()
        }
    }
}
