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
 * (`links.next`, 50 per halaman, total 247 qari saat dicek), tiap qari punya `code`,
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

object Mp3Quran {
    private const val API = "https://api.mp3quran.net/v4"
    private const val CACHE_MS = 7L * 24 * 60 * 60 * 1000

    fun isMp3Quran(reciter: Reciter) = reciter.id.startsWith("mp3quran_")

    private fun cacheDir(context: Context) = File(context.filesDir, "mp3quran").apply { mkdirs() }
    private fun recitersCache(context: Context) = File(cacheDir(context), "reciters.json")
    private fun recitationsCache(context: Context, code: String) =
        File(cacheDir(context), "recitations-" + code.replace(Regex("[^A-Za-z0-9_-]"), "_") + ".json")

    private fun fresh(file: File) = file.exists() && System.currentTimeMillis() - file.lastModified() < CACHE_MS

    /** Semua qari MP3Quran; dari cache lokal bila masih segar, jaringan hanya bila perlu. */
    suspend fun reciters(context: Context, forceRefresh: Boolean = false): List<Mp3Reciter> =
        withContext(Dispatchers.IO) {
            val cache = recitersCache(context)
            if (!forceRefresh && fresh(cache)) {
                runCatching { parseReciters(JSONArray(cache.readText())) }.getOrNull()
                    ?.takeIf { it.isNotEmpty() }?.let { return@withContext it }
            }
            try {
                val all = JSONArray()
                var next: String? = "/reciters"
                var guard = 0
                while (next != null && guard++ < 20) {
                    val page = JSONObject(fetch(API.removeSuffix("/v4") + next))
                    val data = page.optJSONArray("data") ?: JSONArray()
                    for (i in 0 until data.length()) all.put(data.getJSONObject(i))
                    next = page.optJSONObject("links")?.optString("next")?.takeIf { it.isNotBlank() }
                }
                val parsed = parseReciters(all)
                if (parsed.isEmpty()) throw IOException("MP3Quran returned no reciters")
                runCatching { cache.writeText(all.toString()) }
                parsed
            } catch (e: Exception) {
                // Jaringan gagal: cache basi jauh lebih baik daripada layar kosong.
                if (cache.exists()) {
                    runCatching { parseReciters(JSONArray(cache.readText())) }.getOrNull()
                        ?.takeIf { it.isNotEmpty() }?.let { return@withContext it }
                }
                throw e
            }
        }

    /** Riwayat/gaya bacaan satu qari (biasanya satu; sebagian punya beberapa). */
    suspend fun recitations(context: Context, reciterCode: String): List<Mp3Recitation> =
        withContext(Dispatchers.IO) {
            val cache = recitationsCache(context, reciterCode)
            if (fresh(cache)) {
                runCatching { parseRecitations(JSONArray(cache.readText())) }.getOrNull()
                    ?.takeIf { it.isNotEmpty() }?.let { return@withContext it }
            }
            try {
                val url = "$API/recitations?reciter=" + URLEncoder.encode(reciterCode, "UTF-8")
                val data = JSONObject(fetch(url)).optJSONArray("data") ?: JSONArray()
                val parsed = parseRecitations(data)
                if (parsed.isEmpty()) throw IOException("MP3Quran returned no recitations for $reciterCode")
                runCatching { cache.writeText(data.toString()) }
                parsed
            } catch (e: Exception) {
                if (cache.exists()) {
                    runCatching { parseRecitations(JSONArray(cache.readText())) }.getOrNull()
                        ?.takeIf { it.isNotEmpty() }?.let { return@withContext it }
                }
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
                ),
            )
        }
    }

    private fun fetch(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15_000
        c.readTimeout = 20_000
        c.setRequestProperty("Accept", "application/json")
        c.setRequestProperty("User-Agent", "HafizhHub (Android)")
        try {
            if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode} for $url")
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }
}
