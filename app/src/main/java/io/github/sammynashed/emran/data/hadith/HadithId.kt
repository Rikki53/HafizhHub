package io.github.sammynashed.emran.data.hadith

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.EOFException
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/**
 * Hadis terjemahan Bahasa Indonesia untuk bahasa aplikasi "id".
 *
 * Sumber data: Hadith API oleh gadingnst (MIT), teks Arab + terjemahan Indonesia dari
 * tafsirq.com. Sembilan kitab, diunduh per kitab saat diketuk, lalu disimpan di HP dan
 * dibaca tanpa internet.
 *
 * Jalur unduh (diperbaiki 27 Des 2026 setelah unduhan di HP Riki gagal padahal internet
 * ada): server API https://api.hadith.gading.dev MATI — terverifikasi dari VM dan jalur
 * fetch lain: HTTPS putus tanpa balasan (curl "Empty reply from server", TLS berhenti
 * di tengah), HTTP membalas 404. Di HP itu muncul sebagai IOException umum sehingga
 * pesan lama menyesatkan ("Periksa internet"). Karena itu jalur utama sekarang berkas
 * data repo yang sama persis (MIT): `books/{id}.json` di GitHub gadingnst/hadith-api,
 * terverifikasi terjangkau dari VM (HTTP 200/206, bentuk array {number, arab, id} —
 * sama dengan format simpanan lama). Unduhan di-stream ke berkas .part dengan progres
 * byte dan bisa dilanjutkan (HTTP Range) bila putus. API range lama tetap jadi
 * cadangan kedua bila GitHub tidak terjangkau, dengan progres parsial tersimpan.
 *
 * Jumlah hadis per kitab tidak ditulis di sini (tidak mengarang).
 * Kredit sumber ditampilkan di layar Hadis dan Tentang.
 */
data class HadithIdBook(val id: String, val title: String, val titleAr: String)

data class HadithIdItem(val number: Int, val arab: String, val indonesia: String)

sealed class HadithIdState {
    object Idle : HadithIdState()
    /** [fraction] 0..1 bila total diketahui, -1 bila belum; [done] hadis terkumpul (0 saat stream berkas). */
    data class Downloading(val fraction: Float, val done: Int) : HadithIdState()
    data class Failed(val note: String) : HadithIdState()
}

object HadithId {
    const val CREDIT = "Terjemahan Indonesia: Hadith API (gadingnst, MIT) dari tafsirq.com"
    private const val API = "https://api.hadith.gading.dev"
    private const val RAW = "https://raw.githubusercontent.com/gadingnst/hadith-api/master/books"
    private const val CHUNK = 300
    private const val MAX_ATTEMPTS = 4 // 1 percobaan + 3 retry, backoff di bawah
    private val BACKOFF_MS = longArrayOf(700, 1_800, 4_000)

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
    private fun partFile(context: Context, id: String) = File(dir(context), "$id.json.part")
    private fun apiPartialFile(context: Context, id: String) = File(dir(context), "$id.api-partial.json")

    fun isDownloaded(context: Context, id: String): Boolean =
        file(context, id).let { it.isFile && it.length() > 2 }

    fun downloadedBytes(context: Context): Long =
        books.sumOf { file(context, it.id).takeIf { f -> f.isFile }?.length() ?: 0L }

    fun delete(context: Context, id: String) {
        file(context, id).delete()
        partFile(context, id).delete()
        apiPartialFile(context, id).delete()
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
     * Unduh satu kitab: berkas data GitHub dulu (stream + lanjutkan bila putus),
     * API range sebagai cadangan. Berjalan di IO; keadaan dilaporkan lewat [states].
     */
    suspend fun download(context: Context, book: HadithIdBook) = withContext(Dispatchers.IO) {
        if (_states.value[book.id] is HadithIdState.Downloading) return@withContext
        setState(book.id, HadithIdState.Downloading(-1f, 0))
        try {
            try {
                downloadRawFile(context, book)
            } catch (rawFailure: Exception) {
                if (rawFailure is CancellationException) throw rawFailure
                // Tidak ada internet sama sekali: sumber cadangan pun pasti gagal, jangan buang waktu.
                if (rawFailure is UnknownHostException) throw rawFailure
                try {
                    downloadViaApi(context, book)
                } catch (apiFailure: Exception) {
                    if (apiFailure is CancellationException) throw apiFailure
                    throw pickFailure(rawFailure, apiFailure)
                }
            }
            apiPartialFile(context, book.id).delete()
            cache.remove(book.id)
            setState(book.id, HadithIdState.Idle)
        } catch (e: CancellationException) {
            setState(book.id, HadithIdState.Idle)
            throw e
        } catch (e: Exception) {
            setState(book.id, HadithIdState.Failed(errorNote(e)))
        }
    }

    private fun setState(id: String, state: HadithIdState) {
        _states.value = _states.value + (id to state)
    }

    /** HTTP bukan 200/206; [code] dipakai untuk pesan jujur dan keputusan retry. */
    private class HttpFailure(val code: Int) : IOException("HTTP $code")

    /** Data selesai diunduh tapi isinya bukan kitab yang terbaca. */
    private class BadDataFailure : IOException("bad-data")

    private fun pickFailure(raw: Exception, api: Exception): Exception = when {
        raw is UnknownHostException && api is UnknownHostException -> raw
        // Berkas utama yang menentukan; kegagalan API mati tidak menutupi sebab aslinya.
        else -> raw
    }

    /** Pesan jujur: bedakan tidak ada internet / server diam / data rusak. */
    private fun errorNote(e: Exception): String = when (e) {
        is UnknownHostException ->
            "Tidak ada koneksi internet (server hadis tidak terjangkau). Periksa koneksi Anda, lalu coba lagi."
        is SocketTimeoutException ->
            "Server hadis terlalu lambat menjawab. Coba lagi sebentar lagi."
        is SSLException, is EOFException, is ConnectException, is SocketException ->
            "Server hadis tidak menjawab (koneksi terputus dari sisi server). " +
                "Ini bukan masalah internet Anda; coba lagi sebentar lagi."
        is BadDataFailure, is JSONException ->
            "Data kitab dari server tidak terbaca. Coba unduh lagi; bila tetap gagal, beri tahu kami."
        is HttpFailure ->
            "Server hadis membalas error (HTTP ${e.code}). Coba lagi sebentar lagi."
        is IOException ->
            "Unduhan terputus di tengah jalan. Ketuk lagi untuk melanjutkannya."
        else -> "Unduhan gagal (${e.javaClass.simpleName}). Coba lagi."
    }

    private fun isRetryable(e: Exception): Boolean = when (e) {
        is HttpFailure -> e.code == 408 || e.code == 429 || e.code >= 500
        is UnknownHostException -> false
        else -> true
    }

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 30_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "HafizhHub (Android)")
        }

    // ---- jalur utama: berkas books/{id}.json dari repo gadingnst (MIT) ----

    /**
     * Stream satu berkas kitab ke `.part` (2–13 MB, tidak ditahan di memori),
     * lanjutkan dari byte terakhir bila putus, validasi JSON, baru jadikan kitab.
     */
    private fun downloadRawFile(context: Context, book: HadithIdBook) {
        val part = partFile(context, book.id)
        var last: Exception? = null
        for (attempt in 0 until MAX_ATTEMPTS) {
            try {
                streamRawOnce(book, part)
                validateAndInstall(context, book, part)
                return
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                last = e
                if (!isRetryable(e) || attempt == MAX_ATTEMPTS - 1) throw e
                Thread.sleep(BACKOFF_MS[attempt])
            }
        }
        throw last ?: IOException("network")
    }

    private fun streamRawOnce(book: HadithIdBook, part: File) {
        val have = if (part.isFile) part.length() else 0L
        val c = open("$RAW/${book.id}.json")
        if (have > 0) c.setRequestProperty("Range", "bytes=$have-")
        try {
            when (c.responseCode) {
                200 -> Unit // server mengabaikan Range: mulai dari awal
                206 -> Unit // lanjutkan dari byte [have]
                416 -> { // .part sudah sepanjang/lebih dari berkas asli: buang, ulangi bersih
                    part.delete()
                    throw IOException("range-not-satisfiable")
                }
                else -> throw HttpFailure(c.responseCode)
            }
            val append = c.responseCode == 206 && have > 0
            val base = if (append) have else 0L
            val total = c.contentLengthLong.takeIf { it > 0 }?.plus(base) ?: -1L
            var written = base
            var lastReport = 0L
            c.inputStream.use { input ->
                FileOutputStream(part, append).use { out ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        written += n
                        if (written - lastReport >= 256 * 1024) {
                            lastReport = written
                            setState(
                                book.id,
                                HadithIdState.Downloading(
                                    if (total > 0) (written.toFloat() / total).coerceIn(0f, 1f) else -1f,
                                    0,
                                ),
                            )
                        }
                    }
                }
            }
            if (total > 0 && written < total) throw EOFException("short-body")
        } finally {
            c.disconnect()
        }
    }

    private fun validateAndInstall(context: Context, book: HadithIdBook, part: File) {
        val items = try {
            parseItems(JSONArray(part.readText()))
        } catch (e: JSONException) {
            part.delete() // isi rusak/truncated tanpa total diketahui: jangan dilanjutkan
            throw BadDataFailure()
        }
        if (items.isEmpty()) {
            part.delete()
            throw BadDataFailure()
        }
        val dest = file(context, book.id)
        dest.delete()
        check(part.renameTo(dest)) { "rename" }
    }

    // ---- cadangan: API range lama (api.hadith.gading.dev), potongan 300 ----

    private fun downloadViaApi(context: Context, book: HadithIdBook) {
        val partial = apiPartialFile(context, book.id)
        val all = runCatching { JSONArray(partial.readText()) }.getOrDefault(JSONArray())
        var start = 1
        for (i in 0 until all.length()) {
            start = maxOf(start, all.optJSONObject(i)?.optInt("number", 0)?.plus(1) ?: 1)
        }
        val total = runCatching { fetchTotal(book.id) }.getOrNull()
        var guard = 0
        while (guard++ < 60) {
            if (total != null && start > total) break
            val end = if (total != null) minOf(start + CHUNK - 1, total) else start + CHUNK - 1
            val items = fetchRange(book.id, start, end)
            if (items.length() == 0) break
            for (i in 0 until items.length()) all.put(items.getJSONObject(i))
            partial.writeText(all.toString()) // progres parsial: putus di tengah tidak mengulang dari nol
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
        if (all.length() == 0 || parseItems(all).isEmpty()) throw BadDataFailure()
        val tmp = File(dir(context), "${book.id}.json.tmp")
        tmp.writeText(all.toString())
        val dest = file(context, book.id)
        dest.delete()
        check(tmp.renameTo(dest)) { "rename" }
        partial.delete()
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
        for (attempt in 0 until MAX_ATTEMPTS) {
            try {
                val c = open(url)
                try {
                    if (c.responseCode != 200) throw HttpFailure(c.responseCode)
                    return c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } finally {
                    c.disconnect()
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                last = e
                if (!isRetryable(e) || attempt == MAX_ATTEMPTS - 1) throw e
                Thread.sleep(BACKOFF_MS[attempt])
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
