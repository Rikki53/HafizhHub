package io.github.sammynashed.emran.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.graphics.Bitmap
import android.graphics.Matrix
import android.view.TextureView
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import io.github.sammynashed.emran.data.QuranChapter
import io.github.sammynashed.emran.data.audio.Reciters
import io.github.sammynashed.emran.data.repository.QuranRepository
import io.github.sammynashed.emran.data.video.QuranVideoMaker
import io.github.sammynashed.emran.data.video.VideoBackgrounds
import io.github.sammynashed.emran.data.video.VideoCard
import io.github.sammynashed.emran.ui.design.ChoiceRow
import io.github.sammynashed.emran.ui.design.GlassButton
import io.github.sammynashed.emran.ui.design.GlassDialog
import io.github.sammynashed.emran.ui.design.GlassDivider
import io.github.sammynashed.emran.ui.design.GlassGroup
import io.github.sammynashed.emran.ui.design.GlassPanel
import io.github.sammynashed.emran.ui.design.GlassSectionLabel
import io.github.sammynashed.emran.ui.design.GlassSegmented
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.ScreenHeader
import io.github.sammynashed.emran.ui.design.SettingsRow
import io.github.sammynashed.emran.ui.design.Space
import io.github.sammynashed.emran.ui.localization.Text
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val PREFS = "emran_video"

private sealed interface Work {
    data object Idle : Work
    data class Downloading(val done: Int, val total: Int) : Work
    data class Rendering(val percent: Int) : Work
    data class Done(val file: File) : Work
    data class Failed(val message: String) : Work
}

/**
 * "اصنع فيديو قرآني": choose ayat and a reciter, a nature clip, what shows on it, then make an MP4 on the phone.
 * The live preview at the top is drawn by the same painter as the export, over the real looping clip.
 */
@OptIn(UnstableApi::class)
@Composable
fun QuranVideoScreen(lang: String, startSurah: Int?, startAyah: Int?, onBack: () -> Unit) {
    val ar = lang == "ar"
    val sky = LocalSky.current
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    // The pack clips are optional. Stage 9 nature clips (hujan/laut/hutan/langit) download
    // one at a time into the cache, so the screen works even before the pack is fetched;
    // tapping a pack clip without the pack offers the pack download instead.
    val packChanges by io.github.sammynashed.emran.data.packs.Packs.changes.collectAsState()
    val bgReady = remember(packChanges) { io.github.sammynashed.emran.data.packs.Packs.isInstalled(context, "video-bg") }
    var showPack by remember { mutableStateOf(false) }
    if (showPack && !bgReady) {
        PackDownloadDialog(
            packId = "video-bg", ar = ar,
            why = if (ar) "تحتاج فيديوهات الآيات إلى مقاطع الطبيعة التي تُعرض خلف الآية." else "Ayah videos need the nature clips that play behind the verse.",
            onReady = { showPack = false }, onDismiss = { showPack = false },
        )
    }

    val chapters by produceState<List<QuranChapter>>(emptyList()) {
        value = withContext(Dispatchers.IO) { runCatching { QuranRepository(context.applicationContext).getChapters() }.getOrDefault(emptyList()) }
    }
    val reciters = remember { Reciters.ALL.filter { !it.wholeSurah } }

    var surah by remember { mutableIntStateOf(startSurah ?: prefs.getInt("surah", 93)) }
    var from by remember { mutableIntStateOf(startAyah ?: prefs.getInt("from", 1)) }
    var to by remember { mutableIntStateOf(if (startAyah != null) startAyah else prefs.getInt("to", 5)) }
    var reciterId by remember { mutableStateOf(prefs.getString("reciter", null) ?: Reciters.chosen(context).id) }
    var clipId by remember {
        mutableStateOf(
            prefs.getString("clip", null)
                ?: if (io.github.sammynashed.emran.data.packs.Packs.isInstalled(context, "video-bg")) "desert-sunset" else "alam-langit"
        )
    }
    // Stage 9: one nature clip downloading at a time, with its progress for the tile label.
    var downloadingId by remember { mutableStateOf<String?>(null) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var clipVersion by remember { mutableIntStateOf(0) }
    var category by remember { mutableStateOf("all") }
    var explainId by remember { mutableStateOf(prefs.getString("explain", null)?.takeIf { QuranVideoMaker.explainAvailable(context, it) } ?: QuranVideoMaker.defaultExplain(lang)) }
    var showReciter by remember { mutableStateOf(prefs.getBoolean("show_reciter", true)) }
    var aspectKey by remember { mutableStateOf(prefs.getString("aspect", null) ?: "9:16") }
    var quality by remember { mutableIntStateOf(prefs.getInt("quality", 720)) }

    val chapter = chapters.firstOrNull { it.id == surah }
    val ayahCount = chapter?.total_verses ?: 286
    // Keep the range inside the surah, and from <= to.
    LaunchedEffect(surah, ayahCount) {
        if (chapter != null) {
            from = from.coerceIn(1, ayahCount)
            to = to.coerceIn(from, ayahCount)
        }
    }
    val reciter = reciters.firstOrNull { it.id == reciterId } ?: reciters.first()
    // Latar dari perangkat (gambar/video galeri), disalin ke penyimpanan aplikasi
    // saat dipilih supaya pratinjau dan render tidak bergantung izin galeri lagi.
    var customClip by remember {
        mutableStateOf<VideoBackgrounds.Clip?>(
            prefs.getString("custom_bg_path", null)?.let { path ->
                val f = File(path)
                if (f.exists() && f.length() > 0) VideoBackgrounds.Clip(
                    "custom-device", "من جهازك", "Dari perangkat", "custom",
                    localFile = f, isImage = prefs.getBoolean("custom_bg_image", false),
                ) else null
            },
        )
    }
    var showBackground by remember { mutableStateOf(false) }
    var copyingBg by remember { mutableStateOf(false) }
    val clip = customClip ?: VideoBackgrounds.byId(clipId)
    val clipReady = remember(clip.id, customClip, clipVersion, bgReady) { clip.isReady(context) }

    fun chooseClip(c: VideoBackgrounds.Clip) {
        when {
            c.isReady(context) -> { customClip = null; clipId = c.id }
            c.downloadable -> {
                if (downloadingId != null) return
                customClip = null
                clipId = c.id
                downloadingId = c.id
                downloadProgress = 0f
                scope.launch {
                    val ok = VideoBackgrounds.download(context.applicationContext, c) { p -> downloadProgress = p }
                    downloadingId = null
                    clipVersion++
                    if (!ok) Toast.makeText(
                        context,
                        if (ar) "تعذّر تنزيل الخلفية. تأكد من الاتصال بالإنترنت."
                        else if (lang == "id") "Latar belum bisa diunduh. Periksa koneksi internet, lalu coba lagi."
                        else "Couldn't download the background. Check your connection.",
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
            else -> showPack = true
        }
    }
    val aspect = QuranVideoMaker.Aspect.of(aspectKey)

    fun saveChoices() {
        prefs.edit().putInt("surah", surah).putInt("from", from).putInt("to", to).putString("reciter", reciter.id)
            .putString("clip", clipId).putString("explain", explainId).putBoolean("show_reciter", showReciter)
            .putString("aspect", aspect.key).putInt("quality", quality).apply()
    }

    val spec = QuranVideoMaker.Spec(surah, from, to, reciter, clip, explainId, showReciter, aspect, quality, lang)

    // Rough length from the words and the reciter's bytes per word (only to keep videos under five minutes).
    val estimateSec by produceState(0, surah, from, to, reciter.id) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val verses = QuranRepository(context.applicationContext).getSurahVerses(surah).verses
                val words = (from..to).sumOf { a -> verses.getOrNull(a - 1)?.text?.split(' ')?.count { it.isNotBlank() } ?: 0 }
                val kbps = Regex("(\\d+)kbps").find(reciter.folder)?.groupValues?.get(1)?.toIntOrNull() ?: 128
                (words.toLong() * reciter.bytesPerWord / (kbps * 125L)).toInt() + (if (spec.withBasmala) 6 else 0)
            }.getOrDefault(0)
        }
    }
    val tooLong = estimateSec > 330

    var work by remember { mutableStateOf<Work>(Work.Idle) }
    val scroll = rememberScrollState()
    var job by remember { mutableStateOf<Job?>(null) }
    val busy = work is Work.Downloading || work is Work.Rendering
    DisposableEffect(busy) {
        view.keepScreenOn = busy
        onDispose { view.keepScreenOn = false }
    }
    // Any change after a finished video means the next press makes a new one.
    LaunchedEffect(surah, from, to, reciter.id, clip.id, customClip, explainId, showReciter, aspect, quality) {
        if (work is Work.Done || work is Work.Failed) work = Work.Idle
    }

    fun make() {
        saveChoices()
        val name = chapter?.name ?: "$surah"
        val nameEn = chapter?.transliteration ?: "$surah"
        // Progress and the finished video show at the top, in the preview: take the person there.
        scope.launch { scroll.animateScrollTo(0) }
        job = scope.launch {
            try {
                work = Work.Downloading(0, 1)
                val files = QuranVideoMaker.prepareAudio(context, spec) { d, t -> work = Work.Downloading(d, t) }
                // One seamless track: separate files left a ~30 ms dropout at every join.
                val joined = QuranVideoMaker.joinAudio(context, files)
                val segs = QuranVideoMaker.segments(context, spec, files, joined?.durationsUs)
                if (segs.last().endUs > QuranVideoMaker.MAX_US + 30_000_000L) {
                    work = Work.Failed(if (ar) "التلاوة أطول من ٥ دقائق. اختر آيات أقل." else "The recitation is longer than 5 minutes. Choose fewer ayat.")
                    return@launch
                }
                work = Work.Rendering(0)
                val out = File(QuranVideoMaker.outputDir(context), "HafizhHub-${chapter?.transliteration?.replace(Regex("[^A-Za-z-]"), "") ?: surah}-$from-$to.mp4")
                QuranVideoMaker.render(context, spec, name, nameEn, joined?.let { listOf(it.file) } ?: files, segs, out) { work = Work.Rendering(it) }
                work = Work.Done(out)
            } catch (e: CancellationException) {
                work = Work.Idle
                throw e
            } catch (e: java.io.IOException) {
                android.util.Log.e("QuranVideo", "recitation download failed", e)
                // Name the site: when one network blocks it, the person can tell it isn't their phone.
                work = Work.Failed(if (ar) "تعذّر تنزيل التلاوة من everyayah.com. تأكد من الاتصال، أو جرّب شبكة أخرى." else "Couldn't download the recitation from everyayah.com. Check your connection, or try another network.")
            } catch (e: Exception) {
                android.util.Log.e("QuranVideo", "export failed", e)
                work = Work.Failed(if (ar) "تعذّر إنشاء الفيديو على هذا الهاتف." else "Couldn't make the video on this phone.")
            }
        }
    }

    // ---- pilih gambar/video dari perangkat.
    // Izin foto/video diminta hanya bila belum diberikan; bila sudah granted
    // (termasuk akses sebagian Android 14) pemilih langsung dibuka, tanpa
    // meminta izin berulang. Pemilih sistem sendiri tetap bisa dipakai walau
    // izin luas ditolak, karena berkas terpilih disalin ke aplikasi.
    val pickMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            copyingBg = true
            scope.launch {
                val made = withContext(Dispatchers.IO) {
                    runCatching {
                        val type = context.contentResolver.getType(uri).orEmpty()
                        val isImage = type.startsWith("image")
                        val ext = android.webkit.MimeTypeMap.getSingleton()
                            .getExtensionFromMimeType(type) ?: if (isImage) "jpg" else "mp4"
                        val dir = File(context.filesDir, "video-bg-custom").apply { mkdirs() }
                        dir.listFiles()?.forEach { it.delete() }
                        val dest = File(dir, "background.$ext")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            dest.outputStream().use { input.copyTo(it) }
                        } ?: error("no stream")
                        check(dest.length() > 0) { "empty" }
                        VideoBackgrounds.Clip(
                            "custom-device", "من جهازك", "Dari perangkat", "custom",
                            localFile = dest, isImage = isImage,
                        )
                    }.getOrNull()
                }
                copyingBg = false
                if (made != null) {
                    customClip = made
                    prefs.edit()
                        .putString("custom_bg_path", made.file(context).path)
                        .putBoolean("custom_bg_image", made.isImage)
                        .apply()
                    showBackground = false
                } else {
                    Toast.makeText(
                        context,
                        if (ar) "تعذّر نسخ الخلفية من الجهاز."
                        else if (lang == "id") "Latar dari perangkat belum bisa disalin. Coba berkas lain."
                        else "Couldn't copy that background from your device.",
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }
    val mediaPerms = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        pickMedia.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
        )
    }
    fun openGallery() {
        if (busy || copyingBg) return
        if (hasMediaPermission(context)) {
            pickMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
            )
        } else {
            mediaPerms.launch(
                arrayOf(
                    android.Manifest.permission.READ_MEDIA_IMAGES,
                    android.Manifest.permission.READ_MEDIA_VIDEO,
                ),
            )
        }
    }

    // ---- live preview: the real clip looping (or the finished video), with the card drawn over it
    val player = remember {
        ExoPlayer.Builder(context).build().apply { repeatMode = Player.REPEAT_MODE_ONE; volume = 0f }
    }
    DisposableEffect(Unit) { onDispose { player.release() } }
    val done = work as? Work.Done
    LaunchedEffect(clip.id, clip.isImage, customClip, done?.file, clipVersion) {
        // Latar gambar diam digambar sebagai Image di bawah; pemutar video berhenti.
        if (done == null && clip.isImage) { player.stop(); return@LaunchedEffect }
        // A nature clip that is still downloading has no file yet: preview stays dark until it lands.
        if (done == null && !clip.isReady(context)) { player.stop(); return@LaunchedEffect }
        val uri = done?.file?.let { android.net.Uri.fromFile(it).toString() } ?: clip.uri(context)
        player.setMediaItem(MediaItem.fromUri(uri))
        player.volume = if (done != null) 1f else 0f
        player.prepare()
        player.play()
    }

    // ---- hear a reciter read the chosen ayat before making anything
    var listeningTo by remember { mutableStateOf<String?>(null) }
    var listenLoading by remember { mutableStateOf(false) }
    var listenJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val listener = remember {
        ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) { if (state == Player.STATE_ENDED) listeningTo = null }
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    listeningTo = null
                    Toast.makeText(context, if (ar) "تعذّر تشغيل التلاوة. تأكد من الاتصال بالإنترنت." else "Couldn't play the recitation. Check your connection.", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
    DisposableEffect(Unit) { onDispose { listener.release() } }
    fun listen(r: io.github.sammynashed.emran.data.audio.Reciter) {
        if (listeningTo == r.id) { listenJob?.cancel(); listener.stop(); listeningTo = null; listenLoading = false; return }
        player.pause()
        listeningTo = r.id
        listenLoading = true
        listenJob?.cancel()
        listenJob = scope.launch {
            val f = QuranVideoMaker.previewAudio(context, r, surah, from, to)
            listenLoading = false
            if (f == null) {
                listeningTo = null
                Toast.makeText(context, if (ar) "تعذّر تشغيل التلاوة. تأكد من الاتصال بالإنترنت." else "Couldn't play the recitation. Check your connection.", Toast.LENGTH_SHORT).show()
            } else {
                listener.setMediaItem(MediaItem.fromUri(android.net.Uri.fromFile(f)))
                listener.prepare(); listener.play()
            }
        }
    }
    // A different range means a different preview: stop the old one.
    LaunchedEffect(surah, from, to) { if (listeningTo != null) { listenJob?.cancel(); listener.stop(); listeningTo = null; listenLoading = false } }
    LaunchedEffect(busy) { if (busy && listeningTo != null) { listenJob?.cancel(); listener.stop(); listeningTo = null; listenLoading = false } }

    var showSurah by remember { mutableStateOf(false) }
    var showFrom by remember { mutableStateOf(false) }
    var showTo by remember { mutableStateOf(false) }
    var showReciterPick by remember { mutableStateOf(false) }
    var showExplain by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides if (ar) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(
                title = if (ar) "اصنع فيديو قرآني" else if (lang == "id") "Buat video Al-Qur'an" else "Make a Qur'an video",
                subtitle = if (ar) "بتلاوة قارئك المفضل، على خلفية من الطبيعة" else if (lang == "id") "Bacaan qari pilihan, di atas latar alam atau dari perangkat Anda" else "Your favourite reciter, over a scene from nature",
                onBack = { job?.cancel(); onBack() },
                modifier = Modifier.padding(horizontal = Space.screen),
            )
            Column(
                Modifier.weight(1f).verticalScroll(scroll)
                    .padding(horizontal = Space.screen).padding(bottom = Space.lg),
            ) {
                // ---- preview
                val previewWidth = when (aspect) {
                    QuranVideoMaker.Aspect.PORTRAIT -> 0.62f
                    QuranVideoMaker.Aspect.SQUARE -> 0.86f
                    QuranVideoMaker.Aspect.LANDSCAPE -> 1f
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BoxWithConstraints(
                        Modifier.fillMaxWidth(previewWidth).aspectRatio(aspect.wr / aspect.hr.toFloat())
                            .clip(RoundedCornerShape(22.dp)).background(Color.Black)
                            .border(1.dp, sky.ink.copy(alpha = 0.18f), RoundedCornerShape(22.dp))
                            .clickable(enabled = done != null) { if (player.isPlaying) player.pause() else player.play() },
                    ) {
                        val wPx = with(LocalDensity.current) { maxWidth.toPx().toInt() }
                        val hPx = with(LocalDensity.current) { maxHeight.toPx().toInt() }
                        AndroidView(
                            factory = { ctx -> TextureView(ctx).also { tv -> attachCropped(player, tv) } },
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (done == null && clip.isImage) {
                            val bg by produceState<Bitmap?>(null, clip.file(context).path) {
                                value = withContext(Dispatchers.IO) { decodeSampled(clip.file(context), 720) }
                            }
                            bg?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                        }
                        if (done == null) {
                            val card by produceState<Bitmap?>(null, wPx, hPx, surah, from, to, explainId, showReciter, reciter.id, chapter?.name, lang) {
                                value = withContext(Dispatchers.Default) {
                                    if (wPx <= 0 || hPx <= 0 || chapter == null) return@withContext null
                                    runCatching {
                                        val verses = QuranRepository(context.applicationContext).getSurahVerses(surah).verses
                                        val seg = VideoCard.Segment(0, 1, from, verses.getOrNull(from - 1)?.text.orEmpty(),
                                            QuranVideoMaker.explainText(context, explainId, surah, from))
                                        VideoCard(context).render(wPx, hPx, QuranVideoMaker.style(spec, chapter.name, chapter.transliteration), seg, 1f)
                                    }.getOrNull()
                                }
                            }
                            card?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds) }
                        }
                    }
                }
                Spacer(Modifier.height(Space.lg))

                // ---- result / progress
                WorkCard(work, ar, lang, onCancel = { job?.cancel() }, onRetry = { work = Work.Idle })
                (work as? Work.Done)?.let { d ->
                    Row(Modifier.fillMaxWidth().padding(bottom = Space.md), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassButton(if (ar) "حفظ" else if (lang == "id") "Simpan" else "Save", {
                            scope.launch {
                                val ok = QuranVideoMaker.saveToGallery(context, d.file)
                                Toast.makeText(context, if (ok) (if (ar) "حُفظ في المعرض (Movies/Hafizh Hub)" else "Saved to the gallery (Movies/Hafizh Hub)")
                                else (if (ar) "استخدم «مشاركة» لحفظه على هذا الهاتف" else "Use Share to keep it on this phone"), Toast.LENGTH_LONG).show()
                            }
                        }, filled = true, modifier = Modifier.weight(1f))
                        // Outlined, so it reads as a button and not a caption (elder-friendly rule: no chrome-less buttons).
                        GlassButton(if (ar) "مشاركة" else if (lang == "id") "Bagikan" else "Share", {
                            context.startActivity(QuranVideoMaker.shareIntent(context, d.file, lang))
                        }, filled = false, modifier = Modifier.weight(1f).border(1.2.dp, sky.ink.copy(alpha = 0.45f), RoundedCornerShape(22.dp)))
                    }
                }

                // ---- 1. ayat and recitation
                GlassSectionLabel(if (ar) "١ · الآيات والتلاوة" else if (lang == "id") "1 · AYAT DAN BACAAN" else "1 · AYAT AND RECITATION")
                GlassGroup {
                    SettingsRow(Icons.Default.MenuBook, if (ar) "السورة" else "Surah",
                        { if (!busy) showSurah = true }, value = chapter?.let { if (ar) it.name else it.transliteration } ?: "…", minHeight = 50.dp)
                    GlassDivider()
                    SettingsRow(Icons.Default.FormatListNumbered, if (ar) "من الآية" else if (lang == "id") "Dari ayat" else "From ayah",
                        { if (!busy) showFrom = true }, value = num(from, ar), minHeight = 50.dp)
                    GlassDivider()
                    SettingsRow(Icons.Default.FormatListNumbered, if (ar) "إلى الآية" else if (lang == "id") "Sampai ayat" else "To ayah",
                        { if (!busy) showTo = true }, value = num(to, ar), minHeight = 50.dp)
                    GlassDivider()
                    SettingsRow(Icons.Default.GraphicEq, if (ar) "القارئ" else if (lang == "id") "Qari" else "Reciter",
                        { if (!busy) showReciterPick = true }, value = if (ar) reciter.ar else reciter.en, minHeight = 50.dp,
                        trailing = { Spacer(Modifier.width(8.dp)); ListenButton(listeningTo == reciter.id, listenLoading, ar) { if (!busy) listen(reciter) } })
                }
                Text(
                    when {
                        estimateSec <= 0 -> ""
                        tooLong -> if (ar) "المدة نحو ${mmss(estimateSec, ar)}: الحد ٥ دقائق، اختر آيات أقل." else "About ${mmss(estimateSec, ar)}: the limit is 5 minutes, choose fewer ayat."
                        else -> if (ar) "المدة نحو ${mmss(estimateSec, ar)} · حتى ٥ دقائق. تُنزَّل الآيات غير المحمّلة فقط." else "About ${mmss(estimateSec, ar)} · up to 5 minutes. Only ayat you haven't downloaded are fetched."
                    },
                    color = if (tooLong) Color(0xFFFFB4A8) else sky.inkSoft, fontSize = 13.sp, lineHeight = 19.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                )

                // ---- 2. background: satu tombol Latar; pilihannya di dialog,
                // supaya halaman tidak panjang dan tombol Buat tetap dekat.
                Spacer(Modifier.height(Space.sm))
                GlassSectionLabel(if (ar) "٢ · الخلفية" else if (lang == "id") "2 · LATAR" else "2 · BACKGROUND")
                GlassGroup {
                    SettingsRow(
                        Icons.Default.PhotoLibrary,
                        if (ar) "الخلفية" else if (lang == "id") "Latar" else "Background",
                        { if (!busy) showBackground = true },
                        value = when {
                            copyingBg -> if (lang == "id") "Menyalin…" else "Copying…"
                            downloadingId != null -> (if (lang == "id") "Mengunduh " else "Downloading ") +
                                "${(downloadProgress * 100).toInt()}%"
                            customClip != null -> if (lang == "id") {
                                if (clip.isImage) "Gambar dari perangkat" else "Video dari perangkat"
                            } else clip.name(ar)
                            else -> clip.name(ar)
                        },
                        minHeight = 50.dp,
                    )
                }

                // ---- 3. design
                Spacer(Modifier.height(Space.sm))
                GlassSectionLabel(if (ar) "٣ · التصميم" else if (lang == "id") "3 · TAMPILAN" else "3 · DESIGN")
                GlassGroup {
                    SettingsRow(Icons.Default.AutoStories, if (ar) "التفسير تحت الآية" else if (lang == "id") "Penjelasan di bawah ayat" else "Under the ayah",
                        { if (!busy) showExplain = true },
                        value = QuranVideoMaker.EXPLAINS.first { it.id == explainId }.name(ar), minHeight = 50.dp)
                    GlassDivider()
                    SettingsRow(Icons.Default.Person, if (ar) "اسم القارئ" else if (lang == "id") "Nama qari" else "Reciter's name",
                        { if (!busy) showReciter = !showReciter },
                        value = onOff(showReciter, ar), minHeight = 50.dp, chevron = false)
                }

                // ---- ukuran & kualitas, ringkas; tombol Buat menempel di bawah layar.
                Spacer(Modifier.height(Space.lg))
                GlassSegmented(
                    options = listOf("9:16" to (if (ar) "طولي ٩:١٦" else "Tall 9:16"), "1:1" to (if (ar) "مربع ١:١" else "Square 1:1"), "16:9" to (if (ar) "عرضي ١٦:٩" else "Wide 16:9")),
                    selectedKey = aspect.key, onSelect = { if (!busy) aspectKey = it },
                )
                Spacer(Modifier.height(10.dp))
                GlassSegmented(
                    options = listOf("720" to (if (ar) "720p · حجم أخف" else "720p · smaller"), "1080" to (if (ar) "1080p · أوضح" else "1080p · sharper")),
                    selectedKey = quality.toString(), onSelect = { if (!busy) quality = it.toInt() },
                )
            }
            // Tombol Buat selalu terlihat di bawah, tidak perlu menggulir jauh.
            Column(
                Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = 10.dp),
            ) {
                GlassButton(
                    when {
                        busy -> if (ar) "جارٍ الإنشاء…" else if (lang == "id") "Sedang dibuat…" else "Making it…"
                        copyingBg -> if (lang == "id") "Menyalin latar…" else "Copying background…"
                        downloadingId != null -> if (lang == "id") "Mengunduh latar…" else "Downloading background…"
                        !clipReady -> if (lang == "id") "Pilih latar dulu" else "Choose a background first"
                        work is Work.Done -> if (ar) "أنشئ فيديو آخر" else if (lang == "id") "Buat video lain" else "Make another"
                        else -> if (ar) "إنشاء الفيديو" else if (lang == "id") "Buat video" else "Make the video"
                    },
                    {
                        if (busy || copyingBg || tooLong || chapter == null || !clipReady) return@GlassButton
                        if (work is Work.Done) work = Work.Idle
                        make()
                    },
                    filled = true, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                )
                Text(
                    if (ar) "يُصنع الفيديو على هاتفك بصيغة MP4، مع علامة Hafizh Hub. ابقَ في هذه الصفحة حتى ينتهي."
                    else if (lang == "id") "Video MP4 dibuat di HP Anda, dengan tanda air Hafizh Hub. Tetap di halaman ini sampai selesai."
                    else "The MP4 is made on your phone, with the Hafizh Hub watermark. Stay on this page until it's done.",
                    color = sky.inkSoft, fontSize = 13.sp, lineHeight = 19.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                )
            }
        }
    }

    // ---- pickers
    if (showBackground) {
        GlassDialog(
            onDismiss = { showBackground = false },
            title = if (ar) "الخلفية" else if (lang == "id") "Latar" else "Background",
            subtitle = if (ar) "اختر خلفية طبيعية، أو صورة أو فيديو من جهازك"
                else if (lang == "id") "Pilih latar alam, atau gambar/video dari perangkat Anda"
                else "Choose a nature background, or an image/video from your device",
            dismissLabel = if (ar) "إغلاق" else if (lang == "id") "Tutup" else "Close",
        ) {
            GlassButton(
                if (copyingBg) (if (lang == "id") "Menyalin latar…" else "Copying…")
                else if (ar) "اختر صورة أو فيديو من الجهاز"
                else if (lang == "id") "Pilih gambar/video dari perangkat"
                else "Choose an image/video from your device",
                { openGallery() },
                filled = true, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            )
            if (customClip != null) {
                Spacer(Modifier.height(8.dp))
                GlassButton(
                    if (ar) "إزالة خلفية الجهاز" else if (lang == "id") "Hapus latar dari perangkat" else "Remove device background",
                    {
                        customClip = null
                        prefs.edit().remove("custom_bg_path").remove("custom_bg_image").apply()
                    },
                    filled = false, modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(Space.md))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VideoBackgrounds.CATEGORIES.forEach { c ->
                    val on = c.id == category
                    Box(
                        Modifier.clip(CircleShape)
                            .background(if (on) sky.ink.copy(alpha = 0.9f) else sky.ink.copy(alpha = 0.10f))
                            .border(1.dp, sky.ink.copy(alpha = if (on) 0f else 0.22f), CircleShape)
                            .clickable { category = c.id }
                            .heightIn(min = 40.dp).padding(horizontal = 16.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(c.name(lang), color = if (on) Color(0xFF14161F) else sky.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(Modifier.height(Space.md))
            val shown = VideoBackgrounds.ALL.filter { category == "all" || it.category == category }
            shown.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { c ->
                        val status = when {
                            downloadingId == c.id -> (if (lang == "id") "Mengunduh " else "Downloading ") +
                                "${(downloadProgress * 100).toInt()}%"
                            c.isReady(context) -> null
                            c.downloadable -> if (lang == "id") "Ketuk untuk unduh" else "Tap to download"
                            else -> if (lang == "id") "Paket latar" else "Background pack"
                        }
                        ClipTile(
                            c, customClip == null && c.id == clip.id, ar, Modifier.weight(1f),
                            status = status, lang = lang,
                            progress = if (downloadingId == c.id) downloadProgress else null,
                        ) {
                            if (!busy) {
                                chooseClip(c)
                                if (c.isReady(context) || c.downloadable) showBackground = false
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            if (lang == "id") Text(
                "Latar Hujan, Laut, Hutan, dan Langit diunduh sekali saat dipilih (lisensi bebas CC0 dari Wikimedia Commons), lalu tersimpan di HP. Gambar/video dari perangkat disalin ke aplikasi dan hanya dipakai sebagai latar video ini.",
                color = sky.inkSoft, fontSize = 13.sp, lineHeight = 19.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }
    }
    if (showSurah) {
        var query by remember { mutableStateOf("") }
        val q = query.trim()
        val shown = remember(chapters, q) {
            if (q.isEmpty()) chapters else {
                val nq = normalizeArabic(q); val lq = q.lowercase().replace("-", " ").replace("'", "")
                chapters.filter { c ->
                    c.id.toString() == q || normalizeArabic(c.name).contains(nq) ||
                        c.transliteration.lowercase().replace("-", " ").replace("'", "").contains(lq)
                }
            }
        }
        val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState(initialFirstVisibleItemIndex = ((surah - 1) / 2 - 1).coerceAtLeast(0) * 2)
        GlassDialog(onDismiss = { showSurah = false }, title = if (ar) "السورة" else "Surah") {
            val sky = LocalSky.current
            QuranSearchField(query, { query = it }, if (ar) "ابحث عن سورة" else "Search a surah")
            Spacer(Modifier.height(10.dp))
            if (shown.isEmpty()) {
                Text(if (ar) "لا توجد نتيجة" else "No match", color = sky.inkSoft, fontSize = 15.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp))
            } else androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2), state = gridState,
                modifier = Modifier.heightIn(max = 380.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(shown.size, key = { shown[it].id }) { idx ->
                    val c = shown[idx]
                    val sel = c.id == surah
                    Row(
                        Modifier.clip(RoundedCornerShape(14.dp))
                            .background(sky.ink.copy(alpha = if (sel) 0.22f else 0.08f))
                            .border(1.dp, sky.ink.copy(alpha = if (sel) 0.45f else 0.10f), RoundedCornerShape(14.dp))
                            .clickable { surah = c.id; from = 1; to = minOf(c.total_verses, 5); showSurah = false }
                            .heightIn(min = 52.dp).padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(num(c.id, ar), color = sky.inkSoft, fontSize = 13.sp, maxLines = 1, softWrap = false, modifier = Modifier.width(30.dp))
                        Text(if (ar) c.name else c.transliteration, color = sky.ink, fontSize = 15.sp, maxLines = 2, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
    if (showFrom || showTo) {
        val picking = if (showFrom) from else to
        val range = if (showFrom) 1..ayahCount else from..ayahCount
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = (picking - range.first - 3).coerceAtLeast(0))
        GlassDialog(onDismiss = { showFrom = false; showTo = false }, title = if (showFrom) (if (ar) "من الآية" else if (lang == "id") "Dari ayat" else "From ayah") else (if (ar) "إلى الآية" else if (lang == "id") "Sampai ayat" else "To ayah")) {
            LazyColumn(Modifier.heightIn(max = 420.dp), state = listState) {
                items(range.toList()) { n ->
                    ChoiceRow(label = num(n, ar), selected = n == picking, onClick = {
                        if (showFrom) { from = n; if (to < n) to = n } else to = n
                        showFrom = false; showTo = false
                    })
                }
            }
        }
    }
    if (showReciterPick) {
        GlassDialog(
            onDismiss = { showReciterPick = false; listener.stop(); listeningTo = null },
            title = if (ar) "القارئ" else "Reciter",
            subtitle = if (ar) "اضغط ▶ لتسمع الآيات التي اخترتها بصوت كل قارئ" else "Tap ▶ to hear your chosen ayat in each voice",
        ) {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(reciters, key = { it.id }) { r ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChoiceRow(
                            label = if (ar) r.ar else r.en, selected = r.id == reciter.id,
                            onClick = { reciterId = r.id; showReciterPick = false; listener.stop(); listeningTo = null },
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(6.dp))
                        ListenButton(listeningTo == r.id, listenLoading, ar) { listen(r) }
                    }
                }
            }
        }
    }
    if (showExplain) {
        GlassDialog(onDismiss = { showExplain = false }, title = if (ar) "التفسير تحت الآية" else "Explanation under the ayah") {
            QuranVideoMaker.EXPLAINS.filter { QuranVideoMaker.explainAvailable(context, it.id) }.forEach { e ->
                ChoiceRow(label = e.name(ar), selected = e.id == explainId, onClick = { explainId = e.id; showExplain = false })
            }
        }
    }
}

/** ▶ / ■ in a soft disc: plays the chosen ayat in a reciter's voice. 44 dp so it is easy to hit. */
@Composable
private fun ListenButton(playing: Boolean, loading: Boolean, ar: Boolean, onClick: () -> Unit) {
    val sky = LocalSky.current
    Box(
        Modifier.size(44.dp).clip(CircleShape)
            .background(sky.ink.copy(alpha = if (playing) 0.85f else 0.12f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (playing && loading) androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = sky.onWhite,
        ) else Icon(
            if (playing) Icons.Default.Stop else Icons.Default.PlayArrow,
            contentDescription = if (playing) (if (ar) "إيقاف" else "Stop") else (if (ar) "استمع" else "Listen"),
            tint = if (playing) sky.onWhite else sky.ink, modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun WorkCard(work: Work, ar: Boolean, lang: String = "en", onCancel: () -> Unit, onRetry: () -> Unit) {
    val sky = LocalSky.current
    if (work is Work.Idle) return
    GlassPanel(Modifier.fillMaxWidth().padding(bottom = Space.md), lens = false) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
            val (line, fraction) = when (work) {
                is Work.Downloading -> (if (ar) "تنزيل التلاوة… ${num(work.done, ar)} من ${num(work.total, ar)}" else if (lang == "id") "Mengunduh bacaan… ${work.done} dari ${work.total}" else "Downloading the recitation… ${work.done} of ${work.total}") to
                    (work.done / work.total.coerceAtLeast(1).toFloat()) * 0.15f
                is Work.Rendering -> (if (ar) "إنشاء الفيديو… ${num(work.percent, ar)}٪" else if (lang == "id") "Membuat video… ${work.percent}%" else "Making the video… ${work.percent}%") to
                    (0.15f + work.percent / 100f * 0.85f)
                is Work.Done -> (if (ar) "فيديوك جاهز ✓  اضغط عليه لتشغيله" else if (lang == "id") "Video Anda siap ✓  Ketuk untuk memutar" else "Your video is ready ✓  Tap it to play") to 1f
                is Work.Failed -> work.message to 0f
                Work.Idle -> "" to 0f
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (work is Work.Done) Icon(Icons.Default.CheckCircle, null, tint = sky.ink, modifier = Modifier.size(20.dp).padding(end = 0.dp))
                if (work is Work.Done) Spacer(Modifier.width(8.dp))
                Text(line, color = sky.ink, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                if (work is Work.Downloading || work is Work.Rendering) {
                    Text(if (ar) "إلغاء" else if (lang == "id") "Batal" else "Cancel", color = sky.inkSoft, fontSize = 14.sp,
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onCancel).padding(horizontal = 10.dp, vertical = 8.dp))
                }
                if (work is Work.Failed) {
                    Text(if (ar) "حسنًا" else "OK", color = sky.ink, fontSize = 14.sp,
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = onRetry).padding(horizontal = 10.dp, vertical = 8.dp))
                }
            }
            if (work is Work.Downloading || work is Work.Rendering) {
                val f by animateFloatAsState(fraction, label = "progress")
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(sky.ink.copy(alpha = 0.14f))) {
                    Box(Modifier.fillMaxWidth(f.coerceIn(0.02f, 1f)).height(6.dp).clip(CircleShape).background(sky.ink.copy(alpha = 0.85f)))
                }
            }
        }
    }
}

@Composable
private fun ClipTile(
    clip: VideoBackgrounds.Clip,
    selected: Boolean,
    ar: Boolean,
    modifier: Modifier,
    status: String? = null,
    lang: String = "en",
    progress: Float? = null,
    onClick: () -> Unit,
) {
    val sky = LocalSky.current
    val context = LocalContext.current
    // Re-read the thumbnail once a download lands (status clears), not just on first show.
    val thumb by produceState<Bitmap?>(null, clip.id, status) {
        value = withContext(Dispatchers.IO) { VideoBackgrounds.thumbnail(context.applicationContext, clip) }
    }
    val shape = RoundedCornerShape(18.dp)
    Column(modifier) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(0.8f).clip(shape).background(sky.ink.copy(alpha = 0.08f))
                .border(BorderStroke(if (selected) 2.5.dp else 1.dp, sky.ink.copy(alpha = if (selected) 0.95f else 0.18f)), shape)
                .clickable(onClick = onClick),
        ) {
            val shownThumb = thumb
            if (shownThumb != null) {
                Image(shownThumb.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(sky.accent.copy(alpha = 0.28f), sky.ground.copy(alpha = 0.72f)),
                        ),
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.PlayArrow, null,
                        tint = Color.White.copy(alpha = 0.72f), modifier = Modifier.size(34.dp),
                    )
                }
            }
            if (progress != null) {
                Box(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.42f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Box(
                        Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                            .background(Color.White.copy(alpha = 0.24f)),
                    ) {
                        Box(
                            Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(6.dp)
                                .clip(RoundedCornerShape(3.dp)).background(sky.accent),
                        )
                    }
                }
            }
            if (selected) Icon(
                Icons.Default.CheckCircle, null, tint = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(24.dp),
            ) else Icon(
                Icons.Default.PlayArrow, null, tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(20.dp),
            )
        }
        Text(
            clip.name(ar), color = sky.ink, fontSize = 14.sp, maxLines = 1, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        )
        if (status != null) Text(
            status, color = sky.inkSoft, fontSize = 12.sp, maxLines = 1, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        )
    }
}

/** Plays [player] into [view] filling it like centre-crop (TextureView alone would stretch the picture). */
private fun attachCropped(player: ExoPlayer, view: TextureView) {
    player.setVideoTextureView(view)
    fun apply(size: VideoSize) {
        val vw = view.width.toFloat(); val vh = view.height.toFloat()
        if (size.width == 0 || size.height == 0 || vw == 0f || vh == 0f) return
        val videoAspect = size.width * size.pixelWidthHeightRatio / size.height
        val viewAspect = vw / vh
        val (sx, sy) = if (videoAspect > viewAspect) (videoAspect / viewAspect) to 1f else 1f to (viewAspect / videoAspect)
        view.setTransform(Matrix().apply { setScale(sx, sy, vw / 2f, vh / 2f) })
    }
    player.addListener(object : Player.Listener {
        override fun onVideoSizeChanged(videoSize: VideoSize) = apply(videoSize)
    })
    view.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> apply(player.videoSize) }
}

/**
 * Izin media sudah diberikan? Android 13+ butuh READ_MEDIA_IMAGES+VIDEO;
 * akses sebagian Android 14 (READ_MEDIA_VISUAL_USER_SELECTED) dihitung cukup
 * supaya izin tidak diminta berulang. Di bawah Android 13 pemilih sistem
 * tidak butuh izin ini.
 */
private fun hasMediaPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < 33) return true
    fun granted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    if (granted(android.Manifest.permission.READ_MEDIA_IMAGES) &&
        granted(android.Manifest.permission.READ_MEDIA_VIDEO)
    ) return true
    return Build.VERSION.SDK_INT >= 34 &&
        granted("android.permission.READ_MEDIA_VISUAL_USER_SELECTED")
}

/** Decode gambar latar secukupnya untuk pratinjau, bukan ukuran penuh kamera. */
private fun decodeSampled(file: File, maxSide: Int): Bitmap? = runCatching {
    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeFile(file.path, bounds)
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
    android.graphics.BitmapFactory.decodeFile(
        file.path,
        android.graphics.BitmapFactory.Options().apply { inSampleSize = sample },
    )
}.getOrNull()

private fun num(n: Int, ar: Boolean) = n.toString()
private fun mmss(sec: Int, ar: Boolean) = num(sec / 60, ar) + ":" + "%02d".format(java.util.Locale.US, sec % 60)
private fun onOff(on: Boolean, ar: Boolean) = if (on) (if (ar) "يظهر" else "Shown") else (if (ar) "مخفي" else "Hidden")
