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
    ) {
        fun file(context: Context): File =
            if (downloadUrl != null) File(context.cacheDir, "nature-bg/$id.webm")
            else File(context.filesDir, "packs/video-bg/$id.mp4")

        fun uri(context: Context): String = android.net.Uri.fromFile(file(context)).toString()
        fun name(ar: Boolean) = if (ar) this.ar else en
        val downloadable: Boolean get() = downloadUrl != null
        fun isReady(context: Context): Boolean = file(context).let { it.exists() && it.length() > 0 }
    }

    class Category(val id: String, val ar: String, val en: String) {
        fun name(ar: Boolean) = if (ar) this.ar else en
    }

    val CATEGORIES = listOf(
        Category("all", "الكل", "All"),
        Category("alam", "طبيعة", "Nature"),
        Category("sun", "شروق وغروب", "Sunrise & sunset"),
        Category("water", "ماء وشلالات", "Water"),
        Category("sky", "سماء وغيوم", "Sky & clouds"),
    )

    /**
     * Stage 9 nature backgrounds: CC0 clips from Wikimedia Commons, downloaded one at a
     * time into the cache when chosen (never bundled). Source, author and licence for
     * each file are recorded in assets/licenses/nature-videos.txt. The URLs are the
     * Commons VP9 transcodes; most phones decode VP9, and the maker reports plainly
     * when one cannot. Unlike the pack clips these are not loop-trimmed, so the join
     * where a clip repeats can be visible.
     */
    val NATURE = listOf(
        Clip(
            "alam-hujan", "مطر", "Rain", "alam",
            "https://upload.wikimedia.org/wikipedia/commons/transcoded/b/bc/20141103Regen.ogv/20141103Regen.ogv.720p.vp9.webm",
        ),
        Clip(
            "alam-laut", "بحر", "Sea", "alam",
            "https://upload.wikimedia.org/wikipedia/commons/transcoded/8/86/Forster_breakwater_and_beach.webm/Forster_breakwater_and_beach.webm.480p.vp9.webm",
        ),
        Clip(
            "alam-hutan", "غابة وشلال", "Forest waterfall", "alam",
            "https://upload.wikimedia.org/wikipedia/commons/transcoded/d/da/Wodogrzmoty_Mickiewicza_video.webm/Wodogrzmoty_Mickiewicza_video.webm.720p.vp9.webm",
        ),
        Clip(
            "alam-langit", "سماء", "Sky", "alam",
            "https://upload.wikimedia.org/wikipedia/commons/transcoded/a/a4/Awan_Seperti_Membentuk_Wajah.webm/Awan_Seperti_Membentuk_Wajah.webm.720p.vp9.webm",
        ),
    )

    val ALL = NATURE + listOf(
        Clip("desert-sunset", "غروب الصحراء", "Desert sunset", "sun"),
        Clip("cloud-sea-sunrise", "شروق فوق الغيوم", "Sunrise over the clouds", "sun"),
        Clip("misty-lake", "بحيرة الضباب", "Misty lake", "water"),
        Clip("jungle-waterfall", "شلال الغابة", "Forest waterfall", "water"),
        Clip("beach-waves", "موج الشاطئ", "Beach waves", "water"),
        Clip("drifting-clouds", "غيوم عابرة", "Drifting clouds", "sky"),
    )

    /**
     * Downloads one nature clip into the cache. Returns true when the file is ready.
     * Writes to a .part file first so a cancelled download never looks complete.
     */
    suspend fun download(context: Context, clip: Clip, onProgress: (Float) -> Unit): Boolean {
        val url = clip.downloadUrl ?: return clip.isReady(context)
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
        val f = File(context.cacheDir, "video_bg_thumbs/${clip.id}.jpg")
        if (f.exists()) BitmapFactory.decodeFile(f.path)?.let { return it }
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
