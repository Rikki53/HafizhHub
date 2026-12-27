package io.github.sammynashed.emran.data.audio

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import io.github.sammynashed.emran.service.QuranAudioService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * What screens use to play recitations, and what is playing right now. The playlist holds one
 * item per ayah, surah after surah (the "queue"); ayah 0 is the Bismillah that opens a surah (not
 * an ayah of it, so nothing is marked on the page while it plays).
 */
object QuranAudio {
    data class Now(val reciter: String, val surah: Int, val ayah: Int, val playing: Boolean)

    /** Off, the ayah again and again, or the surah again and again (for memorising). */
    enum class Repeat { OFF, AYAH, SURAH }

    /** [Now.ayah] of a whole-surah recording, which has no ayah timings: nothing is marked on the page. */
    const val WHOLE = -1

    /** The ayah sounding now (or paused on); null when nothing is loaded. */
    val state = MutableStateFlow<Now?>(null)
    val repeat = MutableStateFlow(Repeat.OFF)

    /** Volume murotal 0..1, terpisah dari volume suara alam ([NatureSounds]). */
    val volume = MutableStateFlow(1f)
    private var fadeFactor = 1f

    fun loadVolume(context: Context) {
        appContext = context.applicationContext
        volume.value = context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE)
            .getFloat("murotal_volume", 1f).coerceIn(0f, 1f)
        applyVolume()
    }

    fun setVolume(context: Context, value: Float) {
        volume.value = value.coerceIn(0f, 1f)
        context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE)
            .edit().putFloat("murotal_volume", volume.value).apply()
        applyVolume()
    }

    private fun applyVolume() {
        runCatching { controllerOrNull()?.volume = volume.value * fadeFactor }
    }

    /** Kecepatan putar murotal (1 = normal); player mendukungnya lewat MediaController. */
    val speed = MutableStateFlow(1f)

    fun setSpeed(value: Float) {
        speed.value = value.coerceIn(0.5f, 2f)
        runCatching { controllerOrNull()?.setPlaybackSpeed(speed.value) }
    }

    /** Konteks aplikasi terakhir, untuk menyinkronkan suara alam tanpa parameter baru. */
    private var appContext: Context? = null
    private var natureSyncStarted = false

    /**
     * Suara alam mengikuti murotal: jeda murotal = alam ikut diam, putar lagi =
     * alam ikut bunyi bila ada pilihan. State dari service (termasuk jeda dari
     * notifikasi) dipantau di sini; pilihan suara alam tidak pernah dihapus
     * oleh sinkron ini. Timer tidur tetap seperti semula.
     */
    private fun startNatureSync() {
        if (natureSyncStarted) return
        natureSyncStarted = true
        sleepScope.launch {
            var hadNow = false
            state.collect { n ->
                val ctx = appContext ?: return@collect
                if (n != null) {
                    hadNow = true
                    NatureSounds.syncWithMurotal(ctx, n.playing)
                } else if (hadNow) {
                    hadNow = false
                    NatureSounds.syncWithMurotal(ctx, false)
                }
            }
        }
    }

    private fun syncNature(playing: Boolean) {
        appContext?.let { NatureSounds.syncWithMurotal(it, playing) }
    }

    private var controller: MediaController? = null
    /** The connected controller, for screens that show position and the queue. */
    fun controllerOrNull(): MediaController? = controller?.takeIf { it.isConnected }

    fun parse(mediaId: String): Now? {
        val p = mediaId.split(':')
        if (p.size != 3) return null
        return Now(p[0], p[1].toIntOrNull() ?: return null, p[2].toIntOrNull() ?: return null, playing = false)
    }

    suspend fun connect(context: Context): MediaController {
        appContext = context.applicationContext
        startNatureSync()
        controllerOrNull()?.let { return it }
        val app = context.applicationContext
        val future = MediaController.Builder(app, SessionToken(app, ComponentName(app, QuranAudioService::class.java))).buildAsync()
        return suspendCancellableCoroutine { cont ->
            future.addListener({
                runCatching { future.get() }
                    .onSuccess {
                        controller = it
                        loadVolume(app)
                        it.repeatMode = if (repeat.value == Repeat.AYAH) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                        cont.resume(it)
                    }
                    .onFailure { cont.resumeWithException(it) }
            }, ContextCompat.getMainExecutor(app))
            cont.invokeOnCancellation { future.cancel(true) }
        }
    }

    /** The playlist items for one surah, from [fromAyah] to its end (Bismillah first when starting at the top). */
    private fun itemsFor(context: Context, r: Reciter, surah: Int, surahName: String, fromAyah: Int = 1) = buildList {
        if (r.wholeSurah) { // one file, played from its start whatever ayah was asked for
            // Sudah diunduh: putar dari berkas lokal. Belum: streaming langsung dari
            // MP3Quran (ExoPlayer memutar URL-nya), tanpa menunggu unduhan selesai.
            val file = AudioStore.surahFile(context, r.id, surah)
            val uri = if (file.exists()) Uri.fromFile(file) else Uri.parse(r.surahFileUrl(surah))
            add(item(r, surah, WHOLE, uri, surahName))
            return@buildList
        }
        if (fromAyah <= 1 && surah != 1 && surah != 9) {
            val b = AudioStore.bismillahFile(context, r.id)
            if (b.exists()) add(item(r, surah, 0, b, surahName))
        }
        for (a in fromAyah.coerceAtLeast(1)..AudioStore.AYAH_COUNT[surah - 1]) {
            add(item(r, surah, a, AudioStore.ayahFile(context, r.id, surah, a), surahName))
        }
    }

    /**
     * Plays [surah] by [r] from [fromAyah]; it replaces the queue. Per-ayah voices must be
     * downloaded first; a whole-surah voice (MP3Quran catalogue) streams when its file is
     * not on the phone yet, and plays from the local file once downloaded.
     */
    suspend fun play(context: Context, r: Reciter, surah: Int, surahName: String, fromAyah: Int = 1) {
        val c = connect(context)
        val items = itemsFor(context, r, surah, surahName, fromAyah)
        // Some files end with the next ayah's first letter, cut mid-sound: end those items before it.
        // The first few are checked now, the rest in the background (results are cached beside the files).
        val quick = withContext(Dispatchers.IO) { items.mapIndexed { i, it -> if (i < 6) trimmed(it) else it } }
        c.setMediaItems(quick)
        c.prepare()
        runCatching { c.setPlaybackSpeed(speed.value) }
        c.play()
        syncNature(true)
        CoroutineScope(Dispatchers.IO).launch {
            for (i in 6 until items.size) {
                val t = trimmed(items[i])
                if (t === items[i]) continue
                withContext(Dispatchers.Main) {
                    if (i < c.mediaItemCount && c.getMediaItemAt(i).mediaId == t.mediaId && i != c.currentMediaItemIndex) c.replaceMediaItem(i, t)
                }
            }
        }
    }

    private fun trimmed(it: MediaItem): MediaItem {
        val id = it.mediaId.split(":")
        if (id.getOrNull(2)?.toIntOrNull()?.let { a -> a <= 0 } != false) return it
        val f = File(it.localConfiguration?.uri?.path ?: return it)
        val end = io.github.sammynashed.emran.data.video.RecitationJoiner.playbackEndUs(f) ?: return it
        return it.buildUpon().setClippingConfiguration(MediaItem.ClippingConfiguration.Builder().setEndPositionUs(end).build()).build()
    }

    /** Adds a downloaded surah to the end of the queue (starts playing if nothing was). */
    suspend fun enqueue(context: Context, r: Reciter, surah: Int, surahName: String) {
        val c = connect(context)
        if (c.mediaItemCount == 0) { play(context, r, surah, surahName); return }
        c.addMediaItems(withContext(Dispatchers.IO) { itemsFor(context, r, surah, surahName).mapIndexed { i, it -> if (i < 6) trimmed(it) else it } })
    }

    /** The surahs in the queue, in order (each once). */
    fun queueSurahs(): List<Int> {
        val c = controllerOrNull() ?: return emptyList()
        val out = mutableListOf<Int>()
        for (i in 0 until c.mediaItemCount) {
            val s = parse(c.getMediaItemAt(i).mediaId)?.surah ?: continue
            if (out.lastOrNull() != s) out += s
        }
        return out
    }

    /** Playlist indices of [surah]'s items in the queue, or empty. */
    fun indicesOf(surah: Int): IntRange {
        val c = controllerOrNull() ?: return IntRange.EMPTY
        var first = -1; var last = -1
        for (i in 0 until c.mediaItemCount) {
            if (parse(c.getMediaItemAt(i).mediaId)?.surah == surah) { if (first < 0) first = i; last = i }
            else if (first >= 0) break
        }
        return if (first < 0) IntRange.EMPTY else first..last
    }

    /** Jumps to the start of [surah] in the queue. */
    fun playSurahInQueue(surah: Int) {
        val c = controllerOrNull() ?: return
        val r = indicesOf(surah)
        if (!r.isEmpty()) { c.seekTo(r.first, 0); c.play(); syncNature(true) }
    }

    /** Removes [surah] from the queue (stops if it was the only one). */
    fun removeFromQueue(surah: Int) {
        val c = controllerOrNull() ?: return
        val r = indicesOf(surah)
        if (r.isEmpty()) return
        if (queueSurahs().size <= 1) { stop(); return }
        c.removeMediaItems(r.first, r.last + 1)
    }

    fun setRepeat(mode: Repeat) {
        repeat.value = mode
        controllerOrNull()?.repeatMode = if (mode == Repeat.AYAH) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    private fun item(r: Reciter, surah: Int, ayah: Int, file: File, surahName: String, endUs: Long? = null) =
        item(r, surah, ayah, Uri.fromFile(file), surahName, endUs)

    private fun item(r: Reciter, surah: Int, ayah: Int, uri: Uri, surahName: String, endUs: Long? = null) = MediaItem.Builder()
        .setMediaId("${r.id}:$surah:$ayah")
        .setUri(uri)
        .apply { if (endUs != null) setClippingConfiguration(MediaItem.ClippingConfiguration.Builder().setEndPositionUs(endUs).build()) }
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(if (ayah <= 0) "سورة $surahName" else "سورة $surahName · $ayah")
                .setArtist(r.ar)
                .build(),
        )
        .build()

    fun togglePause() {
        controller?.let {
            if (it.isPlaying) { it.pause(); syncNature(false) } else { it.play(); syncNature(true) }
        }
    }

    /** Jeda murotal (dan suara alam ikut diam); pilihan suara alam tetap. */
    fun pause() { controller?.pause(); syncNature(false) }

    /** Lanjutkan murotal (dan suara alam ikut bunyi bila ada pilihan). */
    fun resume() { controller?.play(); syncNature(true) }

    /** Lompat ke posisi [ms] di item yang sedang diputar (potongan ayat daftar putar). */
    fun seekToPosition(ms: Long) { controllerOrNull()?.seekTo(ms.coerceAtLeast(0)) }
    fun next() { controller?.let { if (it.hasNextMediaItem()) it.seekToNextMediaItem() } }
    fun previous() { controller?.let { if (it.hasPreviousMediaItem()) it.seekToPreviousMediaItem() } }
    fun stop() {
        cancelSleep()
        controller?.run { stop(); clearMediaItems() }
        state.value = null
        syncNature(false)
    }

    // ---- Sleep timer: pause after a while, or when this surah ends. The last 12 s fade out, so it never cuts a word. ----
    /** [endsAtMs] for a timed stop, [surah] for "when this surah ends". */
    data class Sleep(val endsAtMs: Long? = null, val surah: Int? = null)
    val sleep = MutableStateFlow<Sleep?>(null)
    private var sleepJob: Job? = null
    private val sleepScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private const val FADE_MS = 12_000L

    fun sleepAfterMinutes(minutes: Int) = startSleep(Sleep(endsAtMs = System.currentTimeMillis() + minutes * 60_000L))
    fun sleepAtEndOfSurah() { val s = state.value?.surah ?: return; startSleep(Sleep(surah = s)) }
    fun cancelSleep() {
        sleepJob?.cancel(); sleepJob = null; sleep.value = null
        fadeFactor = 1f
        applyVolume()
        NatureSounds.setFadeFactor(1f)
    }

    private fun startSleep(s: Sleep) {
        sleepJob?.cancel()
        fadeFactor = 1f
        applyVolume()
        NatureSounds.setFadeFactor(1f)
        sleep.value = s
        sleepJob = sleepScope.launch {
            if (s.endsAtMs != null) {
                while (true) {
                    val left = s.endsAtMs - System.currentTimeMillis()
                    if (left <= 0) break
                    if (left <= FADE_MS) {
                        // Murotal dan suara alam mengecil bersama, lalu berhenti.
                        fadeFactor = (left.toFloat() / FADE_MS).coerceIn(0f, 1f)
                        applyVolume()
                        NatureSounds.setFadeFactor(fadeFactor)
                    }
                    delay(if (left <= FADE_MS) 150 else minOf(left - FADE_MS, 1_000))
                }
            } else {
                // Ends when another surah starts, the queue runs out, or a repeated surah wraps back to its start.
                var last = Int.MIN_VALUE
                state.first { n ->
                    val done = n == null || n.surah != s.surah || (last > 0 && n.ayah in 0 until last) ||
                        (!n.playing && controllerOrNull()?.playbackState == Player.STATE_ENDED)
                    if (n != null) last = n.ayah
                    done
                }
            }
            runCatching { controllerOrNull()?.pause() }
            NatureSounds.pauseForSleep()
            fadeFactor = 1f
            applyVolume()
            sleep.value = null
        }
    }

    // ---- Lengths, so the seekbar can span a whole surah rather than one ayah. ----

    private val lengths = ConcurrentHashMap<String, Long>()

    /** Length of one audio file in ms (read once, then remembered). */
    fun lengthOf(file: File): Long = lengths.getOrPut(file.path) {
        runCatching {
            val m = MediaMetadataRetriever()
            try { m.setDataSource(file.path); m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0L } finally { m.release() }
        }.getOrDefault(0L)
    }

    /** Lengths of the playlist items at [range], measured off the main thread. */
    suspend fun lengths(context: Context, range: IntRange): List<Long> {
        val c = controllerOrNull() ?: return emptyList()
        // From the item's id, not its uri: a controller may not be handed the uri back.
        val files = range.map { i ->
            parse(c.getMediaItemAt(i).mediaId)?.let { n ->
                when (n.ayah) {
                    WHOLE -> AudioStore.surahFile(context, n.reciter, n.surah)
                    0 -> AudioStore.bismillahFile(context, n.reciter)
                    else -> AudioStore.ayahFile(context, n.reciter, n.surah, n.ayah)
                }
            }
        }
        val measured = withContext(Dispatchers.IO) { files.map { f -> if (f != null && f.exists()) lengthOf(f) else 0L } }
        // Streaming (belum diunduh): panjangnya hanya diketahui player untuk item yang
        // sedang diputar; item lain 0 sampai gilirannya tiba.
        if (measured.all { it == 0L } && c.currentMediaItemIndex in range) {
            val d = c.duration
            if (d > 0) return measured.mapIndexed { i, v -> if (range.first + i == c.currentMediaItemIndex) d else v }
        }
        return measured
    }
}
