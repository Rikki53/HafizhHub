package io.github.sammynashed.emran.data.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import io.github.sammynashed.emran.data.assets.AdhkarItem
import io.github.sammynashed.emran.data.assets.AdhkarRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import java.util.Locale

/**
 * Daftar putar pilihan Hafizh Hub (isi persis catatan referensi 27 Des 2026).
 *
 * Tiap entri menunjuk surah (+ rentang ayat opsional) dan nama qari target.
 * Qari dicari di katalog MP3Quran berdasarkan nama Latin (fuzzy); bila tidak
 * ketemu, dipakai qari pilihan pengguna dan hasilnya ditandai jujur
 * ([ResolvedEntry.reciterFound] = false) supaya UI bisa mengatakannya.
 *
 * Potongan ayat (mis. Al-Ma'idah 27-120) hanya bisa diputar persis bila
 * penanda waktu ayat MP3Quran tersedia: lompat ke awal ayat pertama dan
 * jeda di akhir ayat terakhir. Bila penanda tidak ada, surah diputar utuh
 * dan [PlayResult.rangeApplied] = false — UI wajib menyatakannya apa adanya.
 *
 * Doa Pagi/Petang bukan audio qari: teks dzikir pagi/petang dari aset
 * adhkar (Hisnul Muslim) dibacakan suara HP (TTS Indonesia). Tidak ada
 * klaim penyembuhan apa pun di sini.
 */
enum class DzikirKind { PAGI, PETANG }

data class PlaylistEntry(
    /** Nomor surah 1..114; null hanya untuk entri dzikir. */
    val surah: Int?,
    val ayahFrom: Int? = null,
    val ayahTo: Int? = null,
    /** Nama qari target seperti di daftar putar referensi. */
    val reciterName: String,
    /** Judul khusus bila bukan nama surah biasa (mis. "Ayat Kursi", "Doa Pagi"). */
    val titleId: String? = null,
    val dzikir: DzikirKind? = null,
) {
    val isRange get() = ayahFrom != null && ayahTo != null
}

data class Playlist(
    val id: String,
    val titleId: String,
    val descriptionId: String,
    val entries: List<PlaylistEntry>,
    /** true untuk Favorit: isinya dari simpanan pengguna, bukan daftar tetap. */
    val isFavorites: Boolean = false,
)

/** Entri yang sudah dicarikan qari aslinya di katalog. */
data class ResolvedEntry(
    val entry: PlaylistEntry,
    val reciter: Reciter,
    /** false = qari target tidak ketemu, [reciter] adalah qari pengganti. */
    val reciterFound: Boolean,
)

data class PlayResult(
    val reciterFound: Boolean,
    /** true bila rentang ayat benar-benar diputar sebagai potongan. */
    val rangeApplied: Boolean,
    /** Catatan jujur untuk ditampilkan (null bila semua sesuai daftar). */
    val noteId: String? = null,
)

object Playlists {

    private fun e(surah: Int, reciter: String) = PlaylistEntry(surah, reciterName = reciter)
    private fun r(surah: Int, from: Int, to: Int, reciter: String) =
        PlaylistEntry(surah, from, to, reciter)

    /** Enam daftar putar, urutan seperti di referensi. Favorit diisi dinamis. */
    val ALL: List<Playlist> = listOf(
        Playlist(
            id = "favorit",
            titleId = "Favorit",
            descriptionId = "Surah-surah yang Ibu simpan sendiri, terkumpul di satu tempat.",
            entries = emptyList(),
            isFavorites = true,
        ),
        Playlist(
            id = "fokus-kerja",
            titleId = "Fokus & Kerja",
            descriptionId = "Lantunan tenang untuk menemani bekerja dan belajar.",
            entries = listOf(
                e(2, "Maher Al-Muaiqly"),
                e(12, "Maher Al-Muaiqly"),
                e(18, "Mishary Alafasy"),
                e(18, "Islam Sobhi"),
                e(36, "Mishary Alafasy"),
                e(67, "Maher Al-Muaiqly"),
                e(67, "Mishary Alafasy"),
                e(67, "Islam Sobhi"),
            ),
        ),
        Playlist(
            id = "bacaan-terindah",
            titleId = "Bacaan Terindah",
            descriptionId = "Pilihan bacaan paling merdu dari berbagai qari.",
            entries = listOf(
                e(86, "Mahdi"),
                e(1, "Hazza"),
                e(9, "Raad Al Kurdi"),
                e(19, "Raad Al Kurdi"),
                e(2, "Yasser Al-Dosari"),
                e(9, "Mahdi"),
                e(12, "Hazza"),
                e(18, "Raad Al Kurdi"),
                e(25, "Yasser Al-Dosari"),
                e(55, "Mahdi"),
                r(33, 35, 35, "Muhammadloiq"),
                e(20, "Hazza"),
                e(75, "Raad Al Kurdi"),
                e(55, "Yasser Al-Dosari"),
                e(69, "Mahdi"),
                e(68, "Saud Al-Shuraim"),
                e(55, "Hazza"),
                e(78, "Mahdi"),
                e(93, "Ibrahim"),
                r(5, 27, 120, "Siratullo"),
                r(27, 59, 93, "Abdul Rahman Mossad"),
                e(19, "Omar Hisham"),
                r(10, 11, 36, "Abdul Rahman Mossad"),
            ),
        ),
        Playlist(
            id = "mode-tidur",
            titleId = "Mode Tidur",
            descriptionId = "Bacaan lembut pengantar tidur; padukan dengan timer tidur di pemutar.",
            entries = listOf(
                e(67, "Arbi ash-Shishani"),
                r(10, 11, 65, "Abdul Rahman Mossad"),
                r(19, 65, 98, "Abdul Rahman Mossad"),
                e(56, "Omar Hisham"),
            ),
        ),
        Playlist(
            id = "doa-ruqyah",
            titleId = "Doa & Ruqyah",
            descriptionId = "Ayat-ayat doa dan perlindungan untuk dibaca dan didengarkan dengan tenang.",
            entries = listOf(
                e(1, "Hazza"),
                PlaylistEntry(2, 255, 255, "Hazza", titleId = "Ayat Kursi"),
                r(2, 285, 286, "Hazza"),
                e(112, "Hazza"),
                e(113, "Hazza"),
                e(114, "Hazza"),
                e(36, "Hazza"),
                PlaylistEntry(null, reciterName = "Omar Hisham", titleId = "Doa Pagi", dzikir = DzikirKind.PAGI),
                PlaylistEntry(null, reciterName = "Omar Hisham", titleId = "Doa Petang", dzikir = DzikirKind.PETANG),
            ),
        ),
        Playlist(
            id = "penuh-penghayatan",
            titleId = "Lantunan Penuh Penghayatan",
            descriptionId = "Bacaan yang dalam dan menyentuh hati, untuk direnungkan perlahan.",
            entries = listOf(
                e(78, "Fatih Seferagic"),
                e(35, "Nasser Al-Qatami"),
                e(69, "Abdur Rahman Al-Ossi"),
                e(43, "Maher Al-Muaiqly"),
                e(11, "Mishary Alafasy"),
                e(50, "Muhammad Al-Luhaidan"),
                e(19, "Yasser Al-Dosari"),
                e(37, "Yasser Al-Dosari"),
                r(36, 55, 70, "Yussef Al-Suqair"),
            ),
        ),
    )

    fun byId(id: String): Playlist? = ALL.firstOrNull { it.id == id }

    /** Catatan jujur terakhir (mis. potongan ayat tidak tersedia) untuk pemutar. */
    val lastNote = MutableStateFlow<String?>(null)

    /**
     * Surah favorit pengguna dari SharedPreferences `fav_surahs`.
     * Formatnya belum ditetapkan fitur lain, jadi terima beberapa bentuk:
     * set string, string "2,18,36" / "[2,18]", atau satu angka.
     */
    fun favoriteSurahs(context: Context): List<Int> {
        val prefs = context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE)
        val raw = runCatching { prefs.all["fav_surahs"] }.getOrNull() ?: return emptyList()
        val numbers: List<Int> = when (raw) {
            is Set<*> -> raw.mapNotNull { it.toString().toIntOrNull() }
            is String -> Regex("\\d+").findAll(raw).map { it.value.toInt() }.toList()
            is Int -> listOf(raw)
            else -> emptyList()
        }
        return numbers.filter { it in 1..114 }.distinct()
    }

    /** Entri nyata sebuah daftar putar (Favorit dibaca dari simpanan pengguna). */
    fun entriesOf(context: Context, playlist: Playlist): List<PlaylistEntry> =
        if (!playlist.isFavorites) playlist.entries
        else favoriteSurahs(context).map { PlaylistEntry(it, reciterName = Reciters.chosen(context).en) }

    // ---- Resolusi qari ---------------------------------------------------

    /** Kata kunci pencarian katalog untuk nama target yang singkat/berbeda ejaan. */
    private fun searchTerms(target: String): List<String> = when (target.lowercase()) {
        "mahdi" -> listOf("mahdi")
        "hazza" -> listOf("hazza", "haza")
        "ibrahim" -> listOf("ibrahim")
        "muhammadloiq" -> listOf("muhammadloiq", "muhammad loiq", "loiq")
        "siratullo" -> listOf("siratullo", "sirotullo")
        "abdul rahman mossad" -> listOf("mossad", "abdul rahman mossad", "abdulrahman mossad")
        "arbi ash-shishani" -> listOf("shishani", "arbi")
        "abdur rahman al-ossi" -> listOf("ossi", "al-ossi", "abdulrahman alossi")
        "yussef al-suqair" -> listOf("suqair", "yussef", "yousef")
        "omar hisham" -> listOf("omar hisham")
        "fatih seferagic" -> listOf("seferagic", "fatih")
        "muhammad al-luhaidan" -> listOf("luhaidan")
        else -> listOf(target.lowercase())
    }

    private fun norm(s: String) = s.lowercase().replace(Regex("[^a-z0-9 ]"), " ")
        .replace(Regex("\\s+"), " ").trim()

    /** Skor kecocokan nama katalog dengan kata kunci; 0 = tidak cocok. */
    private fun matchScore(nameLatin: String, term: String): Int {
        val name = norm(nameLatin)
        val t = norm(term)
        if (t.isBlank()) return 0
        if (name == t) return 100
        if (name.contains(t)) return 80
        val tokens = t.split(' ').filter { it.length > 2 }
        if (tokens.isNotEmpty() && tokens.all { name.contains(it) }) return 60
        if (tokens.any { it.length > 3 && name.contains(it) }) return 30
        return 0
    }

    private val resolvedCache = mutableMapOf<String, ResolvedEntry>()

    /**
     * Cari qari target di katalog MP3Quran, ambil riwayatnya (utamakan yang
     * punya surah ini dan, untuk potongan ayat, yang punya penanda ayat),
     * lalu jadikan [Reciter] biasa. Tidak ketemu / jaringan gagal: qari
     * pilihan pengguna dengan [ResolvedEntry.reciterFound] = false.
     */
    suspend fun resolve(context: Context, entry: PlaylistEntry): ResolvedEntry {
        val key = entry.reciterName + "|" + (entry.surah ?: 0) + "|" + entry.isRange
        resolvedCache[key]?.let { return it }
        val fallback = ResolvedEntry(entry, Reciters.chosen(context), reciterFound = false)
        if (entry.dzikir != null) return fallback
        val resolved = runCatching {
            val catalog = Mp3Quran.reciters(context)
            val terms = searchTerms(entry.reciterName)
            val best = catalog.reciters
                .map { reciter -> reciter to terms.maxOf { matchScore(reciter.nameLatin, it) } }
                .filter { it.second >= 60 }
                .sortedWith(compareByDescending<Pair<Mp3Reciter, Int>> { it.second }
                    .thenBy { it.first.nameLatin.length })
                .firstOrNull()?.first ?: return@runCatching fallback
            val recitations = Mp3Quran.recitations(context, best.code)
            val surah = entry.surah ?: 1
            val chosen = recitations
                .filter { surah in it.surahs }
                .sortedWith(compareByDescending<Mp3Recitation> { entry.isRange && it.hasAyahTimings }
                    .thenByDescending { it.hasAyahTimings }
                    .thenByDescending { it.surahs.size })
                .firstOrNull() ?: return@runCatching fallback
            val reciter = chosen.toReciter(best)
            Reciters.remember(context, reciter)
            ResolvedEntry(entry, reciter, reciterFound = true)
        }.getOrDefault(fallback)
        // Hanya ingat keberhasilan; kegagalan jaringan boleh dicoba lagi nanti.
        if (resolved.reciterFound) resolvedCache[key] = resolved
        return resolved
    }

    suspend fun resolveAll(context: Context, entries: List<PlaylistEntry>): List<ResolvedEntry> =
        entries.map { resolve(context, it) }

    // ---- Memutar ---------------------------------------------------------

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var rangeJob: Job? = null

    /**
     * Putar satu entri. [surahName] nama tampilan surah (dari katalog surah UI).
     * Potongan ayat: lompat + jeda di akhir rentang bila penanda ada; bila
     * tidak, surah utuh dan catatannya jujur di [PlayResult.noteId]/[lastNote].
     */
    suspend fun playEntry(context: Context, entry: PlaylistEntry, surahName: String): PlayResult {
        rangeJob?.cancel()
        if (entry.dzikir != null) {
            val ok = DzikirTts.speak(context, entry.dzikir)
            val note = if (ok) {
                "Doa ${if (entry.dzikir == DzikirKind.PAGI) "pagi" else "petang"} dibacakan suara HP " +
                    "dari teks dzikir Hisnul Muslim di aplikasi."
            } else {
                "Suara bahasa Indonesia di HP belum tersedia, jadi doa ini belum bisa dibacakan."
            }
            lastNote.value = note
            return PlayResult(reciterFound = false, rangeApplied = false, noteId = note)
        }
        val surah = entry.surah ?: return PlayResult(false, false, "Surah tidak ditemukan.")
        val resolved = resolve(context, entry)
        QuranAudio.play(context, resolved.reciter, surah, surahName)

        var rangeApplied = false
        var note: String? = null
        if (!resolved.reciterFound) {
            note = "Qari ${entry.reciterName} belum ketemu di katalog, " +
                "jadi diputar dengan qari pilihan Ibu (${resolved.reciter.en})."
        }
        if (entry.isRange) {
            val timings = if (Mp3Quran.isMp3Quran(resolved.reciter)) {
                val code = Mp3Quran.recitationCodeFromReciterId(context, resolved.reciter.id)
                if (code != null) Mp3Quran.ayahTimings(context, code, surah) else emptyList()
            } else emptyList()
            val start = timings.firstOrNull { it.ayah == entry.ayahFrom }?.startMs
            val end = timings.lastOrNull { it.ayah == entry.ayahTo }?.endMs
            if (start != null && end != null && end > start) {
                rangeApplied = true
                watchRange(resolved.reciter.id, surah, start, end)
            } else {
                val rangeNote = "Potongan ayat ${entry.ayahFrom}–${entry.ayahTo} belum bisa diputar persis " +
                    "untuk qari ini, jadi surahnya diputar utuh."
                note = listOfNotNull(note, rangeNote).joinToString(" ")
            }
        }
        lastNote.value = note
        return PlayResult(resolved.reciterFound, rangeApplied, note)
    }

    /** Lompat ke awal rentang begitu player siap, lalu jeda tepat di akhirnya. */
    private fun watchRange(reciterId: String, surah: Int, startMs: Long, endMs: Long) {
        rangeJob?.cancel()
        rangeJob = scope.launch {
            // Tunggu item yang benar termuat, baru lompat (streaming butuh waktu).
            var waited = 0L
            while (waited < 20_000) {
                val now = QuranAudio.state.value
                if (now != null && now.reciter == reciterId && now.surah == surah) break
                delay(250); waited += 250
            }
            QuranAudio.seekToPosition(startMs)
            while (true) {
                delay(250)
                val now = QuranAudio.state.value ?: break
                if (now.reciter != reciterId || now.surah != surah) break
                val pos = QuranAudio.controllerOrNull()?.currentPosition ?: break
                if (pos >= endMs) {
                    QuranAudio.pause()
                    break
                }
            }
        }
    }

    /**
     * Putar seluruh daftar (atau acak): entri pertama diputar, sisanya masuk
     * antrean surah yang sama seperti antrean pemutar. Potongan ayat dalam
     * mode antrean diputar utuh — dinyatakan di catatan, tidak diam-diam.
     * [surahName] memetakan nomor surah ke nama tampilan.
     */
    suspend fun playAll(
        context: Context,
        entries: List<PlaylistEntry>,
        shuffle: Boolean,
        surahName: (Int) -> String,
    ): PlayResult {
        val ordered = if (shuffle) entries.shuffled() else entries
        val playable = ordered.filter { it.surah != null }
        if (playable.isEmpty()) {
            val first = ordered.firstOrNull()
                ?: return PlayResult(false, false, "Daftar putar ini masih kosong.")
            return playEntry(context, first, first.titleId ?: "")
        }
        val first = playable.first()
        val result = playEntry(context, first, surahName(first.surah!!))
        var skipped = 0
        for (entry in playable.drop(1)) {
            val resolved = resolve(context, entry)
            // Antrean hanya untuk rekaman surah utuh; qari per-ayat yang belum
            // diunduh akan gagal di tengah jalan, jadi lewati dengan jujur.
            if (resolved.reciter.wholeSurah && resolved.reciter.has(entry.surah!!)) {
                runCatching { QuranAudio.enqueue(context, resolved.reciter, entry.surah, surahName(entry.surah)) }
            } else skipped++
        }
        val notes = mutableListOf<String>()
        result.noteId?.let { notes += it }
        if (playable.any { it.isRange } && playable.size > 1) {
            notes += "Dalam mode putar semua, potongan ayat diputar sebagai surah utuh."
        }
        if (skipped > 0) notes += "$skipped surah dilewati dari antrean karena belum bisa diputar langsung."
        val note = notes.joinToString(" ").ifBlank { null }
        lastNote.value = note
        return result.copy(noteId = note)
    }

    /** Teks dzikir pagi/petang dari aset adhkar (Hisnul Muslim), untuk ditampilkan. */
    suspend fun dzikirItems(context: Context, kind: DzikirKind): List<AdhkarItem> =
        withContext(Dispatchers.IO) {
            val folderId = if (kind == DzikirKind.PAGI) "morning" else "evening"
            AdhkarRepository.loadAdhkar(context)
                .firstOrNull { it.id == folderId }?.items.orEmpty()
        }
}

/**
 * Pembaca dzikir pagi/petang dengan suara HP (pola TTS Kisah Nabi):
 * bahasa Indonesia id-ID, tempo pelan, tanpa jaringan. Bila suara Indonesia
 * tidak terpasang, [speak] mengembalikan false supaya UI jujur — bukan
 * membaca bahasa Indonesia dengan aksen asing.
 */
object DzikirTts {
    private var engine: TextToSpeech? = null
    private var ready = false
    private var pending: List<String>? = null

    val speaking = MutableStateFlow(false)

    /** Mulai membacakan; false bila suara Indonesia tidak tersedia di HP. */
    suspend fun speak(context: Context, kind: DzikirKind): Boolean {
        val items = Playlists.dzikirItems(context, kind)
        if (items.isEmpty()) return false
        val title = if (kind == DzikirKind.PAGI) "Doa pagi." else "Doa petang."
        val lines = listOf(title) + items.map { it.textFor("id") }.filter { it.isNotBlank() }
        val existing = engine
        if (existing != null && ready) {
            return withContext(Dispatchers.Main) {
                speakLines(existing, lines)
                true
            }
        }
        // Mesin baru: tunggu hasil pemeriksaan bahasa Indonesia dulu (maks 4 dtk)
        // supaya jawaban "bisa dibacakan" jujur, bukan tebakan.
        pending = lines
        val ok = withTimeoutOrNull(4_000) {
            suspendCancellableCoroutine { cont ->
                var created: TextToSpeech? = null
                created = TextToSpeech(context.applicationContext) { status ->
                    val eng = created
                    var success = false
                    if (status == TextToSpeech.SUCCESS && eng != null) {
                        val result = eng.setLanguage(Locale("id", "ID"))
                        if (result != TextToSpeech.LANG_MISSING_DATA &&
                            result != TextToSpeech.LANG_NOT_SUPPORTED
                        ) {
                            eng.setSpeechRate(0.92f)
                            eng.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                                override fun onStart(utteranceId: String?) { speaking.value = true }
                                override fun onDone(utteranceId: String?) {
                                    if (utteranceId == "dzikir-terakhir") speaking.value = false
                                }
                                @Deprecated("Deprecated in Java")
                                override fun onError(utteranceId: String?) { speaking.value = false }
                                override fun onError(utteranceId: String?, errorCode: Int) {
                                    speaking.value = false
                                }
                            })
                            ready = true
                            success = true
                        }
                    }
                    if (!success) {
                        ready = false
                        pending = null
                    }
                    if (cont.isActive) cont.resume(success)
                }
                engine = created
            }
        } ?: false
        if (ok) {
            withContext(Dispatchers.Main) {
                engine?.let { eng -> pending?.let { speakLines(eng, it) } }
                pending = null
            }
        }
        return ok
    }

    private fun speakLines(engine: TextToSpeech, lines: List<String>) {
        speaking.value = true
        lines.forEachIndexed { i, line ->
            engine.speak(
                line,
                if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                null,
                if (i == lines.lastIndex) "dzikir-terakhir" else "dzikir-$i",
            )
        }
    }

    fun stop() {
        engine?.stop()
        speaking.value = false
        pending = null
    }
}
