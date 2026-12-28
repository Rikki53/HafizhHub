package io.github.sammynashed.emran.data.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import java.io.File

/**
 * The nature clips a Qur'an video can sit on. They are the optional "video-bg" pack (data/packs/Packs.kt), a few
 * hundred KB to 2 MB each, kept in the app's private storage once downloaded.
 *
 * Each clip is muted and loops without a visible seam (made with ffmpeg: the first two seconds are faded over the
 * tail; a clip whose sun climbs keeps one frozen sky over its moving clouds instead), so the renderer can simply
 * lay copies end to end for as long as the recitation lasts.
 */
object VideoBackgrounds {
    class Clip(
        val id: String,
        val ar: String,
        val en: String,
        val category: String,
        /** Stage 9: a free-licence clip fetched on demand into the cache, instead of the pack. */
        val downloadUrl: String? = null,
        /** Latar dari perangkat pengguna: berkasnya sudah disalin ke penyimpanan aplikasi. */
        val localFile: File? = null,
        /** Latar gambar diam (bukan video): dirender sebagai satu gambar selama bacaan. */
        val isImage: Boolean = false,
    ) {
        /**
         * URL yang benar-benar diunduh di HP ini: 1080p VP9 sebagai bawaan, turunan
         * 480p Commons untuk HP lemah (RAM kecil) agar dekode VP9 tidak tersendat.
         */
        fun effectiveUrl(context: Context): String? {
            val url = downloadUrl ?: return null
            val am = context.getSystemService(Context.ACTIVITY_SERVICE)
                as? android.app.ActivityManager
            val weak = am?.isLowRamDevice == true || run {
                val info = android.app.ActivityManager.MemoryInfo()
                am?.getMemoryInfo(info)
                info.totalMem in 1 until 3_000_000_000L
            }
            return if (weak) url.replace(".1080p.vp9.webm", ".480p.vp9.webm") else url
        }

        fun file(context: Context): File = localFile
            ?: if (downloadUrl != null) {
                // Nama cache memuat hash URL: klip yang diganti katalognya (atau
                // varian 480p/1080p) tidak pernah tertukar dengan unduhan lama.
                val tag = effectiveUrl(context).hashCode().toUInt().toString(16)
                File(context.cacheDir, "nature-bg/$id-$tag." + if (downloadUrl.endsWith(".mp4")) "mp4" else "webm")
            } else File(context.filesDir, "packs/video-bg/$id.mp4")

        fun uri(context: Context): String = android.net.Uri.fromFile(file(context)).toString()
        fun name(ar: Boolean) = if (ar) this.ar else en
        val downloadable: Boolean get() = downloadUrl != null
        fun isReady(context: Context): Boolean = file(context).let { it.exists() && it.length() > 0 }
    }

    class Category(val id: String, val ar: String, val en: String, val idName: String = en) {
        fun name(ar: Boolean) = if (ar) this.ar else en
        fun name(lang: String) = when (lang) { "ar" -> ar; "id" -> idName; else -> en }
    }

    val CATEGORIES = listOf(
        Category("all", "الكل", "All", "Semua"),
        Category("alam", "طبيعة", "Nature", "Alam"),
        Category("sun", "شروق وغروب", "Sunrise & sunset", "Terbit & terbenam"),
        Category("water", "ماء وشلالات", "Water", "Air & air terjun"),
        Category("sky", "سماء وغيوم", "Sky & clouds", "Langit & awan"),
    )

    /**
     * Stage 9 nature backgrounds: CC0 clips from Wikimedia Commons, downloaded one at a
     * time into the cache when chosen (never bundled). Source, author and licence for
     * each file are recorded in assets/licenses/nature-videos.txt. The URLs are the
     * Commons 1080p VP9 transcodes (480p on weak phones, see [Clip.effectiveUrl]).
     *
     * R6 audit (28 Dec 2026): every file below was re-verified CC0 per file through the
     * Commons API (licence, author, 1080p+ original) and frame-checked start/middle/end
     * for a fixed single angle — no timelapse, no pan, no people. Replaced then: the
     * cloud timelapse (now a real-time moon), Fire 01 (a man tending the fire, camera
     * moving; now the static flame close-up Fire 10), beach-wind ii (panning; now i,
     * same beach, fixed) and the Mt Nimrod waterfall (panning; now a fixed portrait
     * waterfall). Unlike the pack clips these are not loop-trimmed, so the join where
     * a clip repeats can be visible.
     */
    val NATURE = listOf(
        Clip(
            "alam-hujan", "مطر", "Hujan", "alam",
            "https://github.com/Rikki53/HafizhHub/releases/download/latar-qari-v1/hujan-9x16.mp4",
        ),
        Clip(
            "alam-hujan-badai", "مطر وعاصفة", "Hujan badai", "alam",
            "https://github.com/Rikki53/HafizhHub/releases/download/latar-qari-v1/hujan-badai-9x16.mp4",
        ),
        Clip(
            "alam-laut", "بحر", "Laut", "alam",
            "https://upload.wikimedia.org/wikipedia/commons/transcoded/5/5d/Ocean_in_Sommaroy.webm/Ocean_in_Sommaroy.webm.1080p.vp9.webm",
        ),
        Clip(
            "alam-hutan", "غابة وشلال", "Hutan & air terjun", "alam",
            "https://upload.wikimedia.org/wikipedia/commons/transcoded/8/86/Guide_Falls.webm/Guide_Falls.webm.1080p.vp9.webm",
        ),
        Clip(
            "alam-langit", "قمر", "Bulan malam", "alam",
            "https://upload.wikimedia.org/wikipedia/commons/transcoded/e/e6/Video-ofthemoon-from-japan-hd-jan14-2014.ogv/Video-ofthemoon-from-japan-hd-jan14-2014.ogv.1080p.vp9.webm",
        ),
        Clip(
            "alam-sungai", "نهر", "Sungai berkabut", "alam",
            "https://upload.wikimedia.org/wikipedia/commons/transcoded/9/9e/Misty_river_47_seconds.webm/Misty_river_47_seconds.webm.1080p.vp9.webm",
        ),
        Clip(
            "alam-api", "نار", "Api", "alam",
            "https://github.com/Rikki53/HafizhHub/releases/download/latar-qari-v1/api-9x16.mp4",
        ),
        Clip(
            "alam-angin", "ريح", "Angin", "alam",
            "https://github.com/Rikki53/HafizhHub/releases/download/latar-qari-v1/angin-9x16.mp4",
        ),
        Clip(
            "alam-salju", "ثلج", "Hutan bersalju", "alam",
            "https://upload.wikimedia.org/wikipedia/commons/transcoded/e/e4/Snow_falls_on_evergreens_protected_by_a_rocky_outcrop.webm/Snow_falls_on_evergreens_protected_by_a_rocky_outcrop.webm.1080p.vp9.webm",
        ),
        Clip(
            "alam-terjun-potret", "شلال", "Air terjun", "alam",
            "https://upload.wikimedia.org/wikipedia/commons/transcoded/d/d3/Ajdovscina%2C_waterfall_near_the_Hubelj_Ironworks_01.webm/Ajdovscina%2C_waterfall_near_the_Hubelj_Ironworks_01.webm.1080p.vp9.webm",
        ),
    )

    val ALL = NATURE + listOf(
        Clip("desert-sunset", "غروب الصحراء", "Senja gurun", "sun"),
        Clip("cloud-sea-sunrise", "شروق فوق الغيوم", "Terbit di atas awan", "sun"),
        Clip("misty-lake", "بحيرة الضباب", "Danau berkabut", "water"),
        Clip("jungle-waterfall", "شلال الغابة", "Air terjun hutan", "water"),
        Clip("beach-waves", "موج الشاطئ", "Ombak pantai", "water"),
        Clip("drifting-clouds", "غيوم عابرة", "Awan berarak", "sky"),
    )

    /**
     * Downloads one nature clip into the cache. Returns true when the file is ready.
     * Writes to a .part file first so a cancelled download never looks complete.
     */
    suspend fun download(context: Context, clip: Clip, onProgress: (Float) -> Unit): Boolean {
        val url = clip.effectiveUrl(context) ?: return clip.isReady(context)
        if (clip.isReady(context)) return true
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                val dest = clip.file(context)
                dest.parentFile?.mkdirs()
                val part = File(dest.parentFile, dest.name + ".part")
                val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 20_000
                conn.readTimeout = 30_000
                conn.setRequestProperty("User-Agent", "HafizhHub/1.0 (Android; nature background)")
                conn.connect()
                if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
                val total = conn.contentLengthLong
                var done = 0L
                conn.inputStream.use { input ->
                    part.outputStream().use { output ->
                        val buf = ByteArray(64 * 1024)
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            output.write(buf, 0, n)
                            done += n
                            if (total > 0) onProgress(done.toFloat() / total)
                        }
                    }
                }
                if (done <= 0) error("empty download")
                if (dest.exists()) dest.delete()
                check(part.renameTo(dest)) { "could not store clip" }
                true
            }.getOrDefault(false)
        }
    }

    fun byId(id: String?) = ALL.firstOrNull { it.id == id } ?: ALL.first()

    /** A still from the clip for the picker grid, cached after the first time. Call off the main thread. */
    fun thumbnail(context: Context, clip: Clip): Bitmap? {
        if (clip.isImage) return runCatching {
            val full = BitmapFactory.decodeFile(clip.file(context).path) ?: return@runCatching null
            val w = 270
            Bitmap.createScaledBitmap(full, w, (full.height * w / full.width.coerceAtLeast(1)).coerceAtLeast(1), true)
        }.getOrNull()
        val f = File(context.cacheDir, "video_bg_thumbs/${clip.id}-${clip.file(context).name.hashCode().toUInt().toString(16)}.jpg")
        if (f.exists()) BitmapFactory.decodeFile(f.path)?.let { return it }
        if (!clip.isReady(context)) {
            val poster = clip.downloadUrl?.let { url ->
                val marker = "/transcoded/"
                val start = url.indexOf(marker)
                if (start < 0) null else {
                    val rest = url.substring(start + marker.length)
                    val file = rest.substringAfterLast('/')
                    val original = file.substringBefore(".1080p.vp9.webm")
                    val dir = rest.substringBeforeLast('/')
                    "https://thumb.wikimedia.org/wikipedia/commons/thumb/$dir/960px-$original.jpg"
                }
            }
            if (poster != null) runCatching {
                val conn = java.net.URL(poster).openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 15_000; conn.readTimeout = 15_000
                conn.setRequestProperty("User-Agent", "HafizhHub/1.0 (Android; nature background)")
                conn.inputStream.use { input ->
                    val full = BitmapFactory.decodeStream(input) ?: error("poster")
                    val w = 360
                    val small = Bitmap.createScaledBitmap(full, w, (full.height * w / full.width.coerceAtLeast(1)).coerceAtLeast(1), true)
                    f.parentFile?.mkdirs()
                    f.outputStream().use { small.compress(Bitmap.CompressFormat.JPEG, 86, it) }
                    return small
                }
            }
            return null
        }
        return runCatching {
            val r = MediaMetadataRetriever()
            r.setDataSource(clip.file(context).path)
            val frame = r.getFrameAtTime(1_500_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            r.release()
            frame?.let { full ->
                val w = 270
                val small = Bitmap.createScaledBitmap(full, w, full.height * w / full.width, true)
                f.parentFile?.mkdirs()
                f.outputStream().use { small.compress(Bitmap.CompressFormat.JPEG, 86, it) }
                small
            }
        }.getOrNull()
    }

    /** Length of one copy of the clip in microseconds. */
    fun durationUs(context: Context, clip: Clip): Long = runCatching {
        val r = MediaMetadataRetriever()
        r.setDataSource(clip.file(context).path)
        val ms = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 8000L
        r.release()
        ms * 1000
    }.getOrDefault(8_000_000L)
}
