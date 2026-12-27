package io.github.sammynashed.emran.data.hadith

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Hadis terjemahan Bahasa Indonesia untuk bahasa aplikasi "id".
 *
 * Sumber: Hadith API oleh gadingnst (MIT, https://api.hadith.gading.dev), teks Arab +
 * terjemahan Indonesia dari tafsirq.com. Sembilan kitab. Polanya sama seperti kitab
 * Inggris/Arab yang sudah ada: unduh per kitab saat diketuk, lalu disimpan di HP dan
 * dibaca tanpa internet. API membatasi satu permintaan range maks 300 hadis, jadi
 * unduhan berjalan dalam potongan 300 (`/books/{id}?range=1-300`, dst).
 *
 * Jumlah hadis per kitab tidak ditulis di sini (tidak mengarang): diambil dari
 * `GET /books` (`available`) saat unduhan dimulai; bila itu gagal, potongan diambil
 * terus sampai API mengembalikan potongan kosong/pendek.
 *
 * Catatan verifikasi 27 Des 2026: API tidak terjangkau dari VM pengembangan
 * (curl: empty reply / TLS berhenti), jadi bentuk respons di-parse defensif
 * (data objek/array, kunci hadiths, field number/arab/id) sesuai dokumentasi
 * gadingnst/hadith-api. Kredit sumber ditampilkan di layar Hadis dan Tentang.
 */
data class HadithIdBook(val id: String, val title: String, val titleAr: String)

data class HadithIdItem(val number: Int, val arab: String, val indonesia: String)

sealed class HadithIdState {
    object Idle : HadithIdState()
    /** [fraction] 0..1 bila total diketahui, -1 bila belum. */
    data class Downloading(val fraction: Float, val done: Int) : HadithIdState()
    data class Failed(val note: String) : HadithIdState()
}

object HadithId {
    const val CREDIT = "Terjemahan Indonesia: Hadith API (gadingnst, MIT) dari tafsirq.com"
    private const val API = "https://api.hadith.gading.dev"
    private const val CHUNK = 300

    val books = listOf(
        HadithIdBook("bukhari", "Sahih Bukhari", "صحيح البخاري"),
        HadithIdBook("muslim", "Sahih Muslim", "صحيح مسلم"),
        HadithIdBook("abu-daud", "Sunan Abu Daud", "سنن أبي داود"),
        HadithIdBook("tirmidzi", "Sunan Tirmidzi", "جامع الترمذي"),
        HadithIdBook("nasai", "Sunan Nasai", "سنن النسائي"),
        HadithIdBook("ibnu-majah", "Sunan Ibnu Majah", "سنن ابن ماجه"),
        HadithIdBook("ahmad", "Musnad Ahmad", "مسند أحمد"),
        HadithIdBook("darimi", "Sunan Darimi", "سنن الدارمي"),
        HadithIdBook("malik", "Muwatta Malik", "موطأ مالك"),
    )

    fun book(id: String): HadithIdBook? = books.firstOrNull { it.id == id }

    private val _states = MutableStateFlow<Map<String, HadithIdState>>(emptyMap())
    val states: StateFlow<Map<String, HadithIdState>> = _states

    private fun dir(context: Context) = File(context.filesDir, "hadith-id").apply { mkdirs() }
    private fun file(context: Context, id: String) = File(dir(context), "$id.json")

    fun isDownloaded(context: Context, id: String): Boolean =
        file(context, id).let { it.isFile && it.length() > 2 }

    fun downloadedBytes(context: Context): Long =
        books.sumOf { file(context, it.id).takeIf { f -> f.isFile }?.length() ?: 0L }

    fun delete(context: Context, id: String) {
        file(context, id).delete()
        cache.remove(id)
        setState(id, HadithIdState.Idle)
    }

    private val cache = HashMap<String, List<HadithIdItem>>()

    /** Isi kitab yang sudah diunduh; kosong bila belum ada. */
    suspend fun load(context: Context, id: String): List<HadithIdItem> = withContext(Dispatchers.IO) {
        cache[id]?.let { return@withContext it }
        val f = file(context, id)
        if (!f.isFile) return@withContext emptyList()
        val items = runCatching { parseItems(JSONArray(f.readText())) }.getOrDefault(emptyList())
        if (items.isNotEmpty()) cache[id] = items
        items
    }

    /** Cari di semua kitab Indonesia yang sudah diunduh (teks Indonesia atau nomor). */
    suspend fun search(context: Context, query: String, limit: Int = 120): List<Pair<HadithIdBook, HadithIdItem>> =
        withContext(Dispatchers.Default) {
            val q = query.trim().lowercase()
            if (q.length < 2 && q.toIntOrNull() == null) return@withContext emptyList()
            val words = q.split(' ').filter { it.isNotEmpty() }
            val out = ArrayList<Pair<HadithIdBook, HadithIdItem>>()
            for (book in books) {
                if (!isDownloaded(context, book.id)) continue
                for (item in load(context, book.id)) {
                    val hit = if (q.toIntOrNull() != null) item.number.toString() == q
                    else words.all { item.indonesia.lowercase().contains(it) }
                    if (hit) {
                        out += book to item
                        if (out.size >= limit) return@withContext out
                    }
                }
            }
            out
        }

    /**
     * Unduh satu kitab dalam potongan range maks 300, simpan lokal.
     * Berjalan di IO; keadaan dilaporkan lewat [states].
     */
    suspend fun download(context: Context, book: HadithIdBook) = withContext(Dispatchers.IO) {
        if (_states.value[book.id] is HadithIdState.Downloading) return@withContext
        setState(book.id, HadithIdState.Downloading(-1f, 0))
        try {
            val total = runCatching { fetchTotal(book.id) }.getOrNull()
            val all = JSONArray()
            var start = 1
            var guard = 0
            while (guard++ < 60) {
                if (total != null && start > total) break
                val end = if (total != null) minOf(start + CHUNK - 1, total) else start + CHUNK - 1
                val items = fetchRange(book.id, start, end)
                if (items.length() == 0) break
                for (i in 0 until items.length()) all.put(items.getJSONObject(i))
                setState(
                    book.id,
                    HadithIdState.Downloading(
                        if (total != null && total > 0) all.length().toFloat() / total else -1f,
                        all.length(),
                    ),
                )
                if (items.length() < end - start + 1) break
                start = end + 1
            }
            if (all.length() == 0) throw IOException("empty")
            val tmp = File(dir(context), "${book.id}.json.tmp")
            tmp.writeText(all.toString())
            val dest = file(context, book.id)
            dest.delete()
            check(tmp.renameTo(dest)) { "rename" }
            cache.remove(book.id)
            setState(book.id, HadithIdState.Idle)
        } catch (e: Exception) {
            setState(book.id, HadithIdState.Failed(errorNote(e)))
        }
    }

    private fun setState(id: String, state: HadithIdState) {
        _states.value = _states.value + (id to state)
    }

    private fun errorNote(e: Exception): String = when (e) {
        is java.net.UnknownHostException -> "Server hadis tidak terjangkau. Periksa internet, lalu coba lagi."
        is java.net.SocketTimeoutException -> "Server hadis terlalu lambat. Coba lagi sebentar lagi."
        is IOException -> e.message?.takeIf { it.startsWith("HTTP ") }
            ?.let { "Server hadis membalas error ($it). Coba lagi sebentar lagi." }
            ?: "Unduhan gagal. Periksa internet, lalu coba lagi."
        else -> "Unduhan gagal. Coba lagi."
    }

    /** `GET /books` -> available untuk kitab ini. */
    private fun fetchTotal(id: String): Int? {
        val root = JSONObject(fetch("$API/books"))
        val data = root.optJSONArray("data") ?: return null
        for (i in 0 until data.length()) {
            val o = data.optJSONObject(i) ?: continue
            if (o.optString("id") == id) return o.optInt("available").takeIf { it > 0 }
        }
        return null
    }

    /** Satu potongan range; mengembalikan array hadis mentah dari API. */
    private fun fetchRange(id: String, start: Int, end: Int): JSONArray {
        val root = JSONObject(fetch("$API/books/$id?range=$start-$end"))
        val data = root.opt("data")
        return when (data) {
            is JSONObject -> data.optJSONArray("hadiths") ?: JSONArray()
            is JSONArray -> data
            else -> JSONArray()
        }
    }

    private fun parseItems(arr: JSONArray): List<HadithIdItem> = buildList {
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val number = o.optInt("number", i + 1)
            val arab = o.optString("arab")
            val id = o.optString("id")
            if (arab.isBlank() && id.isBlank()) continue
            add(HadithIdItem(number, arab, id))
        }
    }.sortedBy { it.number }

    private fun fetch(url: String): String {
        var last: Exception? = null
        for (attempt in 0 until 3) {
            try {
                val c = URL(url).openConnection() as HttpURLConnection
                c.connectTimeout = 12_000
                c.readTimeout = 30_000
                c.setRequestProperty("Accept", "application/json")
                c.setRequestProperty("User-Agent", "HafizhHub (Android)")
                try {
                    if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode}")
                    return c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } finally {
                    c.disconnect()
                }
            } catch (e: Exception) {
                last = e
                if (e is IOException && e.message?.startsWith("HTTP 4") == true) throw e
                if (attempt < 2) Thread.sleep(if (attempt == 0) 700 else 1800)
            }
        }
        throw last ?: IOException("network")
    }
}

/** Penanda hadis Indonesia yang disimpan pengguna ("bukhari:1"), di HP saja. */
object HadithIdBookmarks {
    private const val PREFS = "hafizh_hadith_id_bookmarks"
    private val _all = MutableStateFlow<List<String>>(emptyList())
    val all: StateFlow<List<String>> = _all
    private var loaded = false

    fun ensureLoaded(context: Context) {
        if (loaded) return
        loaded = true
        _all.value = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet("keys", emptySet())?.toList()?.sorted() ?: emptyList()
    }

    fun toggle(context: Context, bookId: String, number: Int) {
        ensureLoaded(context)
        val key = "$bookId:$number"
        val next = if (key in _all.value) _all.value - key else _all.value + key
        _all.value = next.sorted()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet("keys", next.toSet()).apply()
    }
}
