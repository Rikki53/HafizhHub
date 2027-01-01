package io.github.sammynashed.emran.ui.screens

import android.content.Intent
import android.graphics.Matrix
import android.view.TextureView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import io.github.sammynashed.emran.data.QuranChapter
import io.github.sammynashed.emran.data.TafsirLibrary
import io.github.sammynashed.emran.data.audio.AudioStore
import io.github.sammynashed.emran.data.audio.AyahTiming
import io.github.sammynashed.emran.data.audio.Mp3Quran
import io.github.sammynashed.emran.data.audio.NatureSound
import io.github.sammynashed.emran.data.audio.NatureSounds
import io.github.sammynashed.emran.data.audio.Playlists
import io.github.sammynashed.emran.data.audio.QuranAudio
import io.github.sammynashed.emran.data.audio.Reciters
import io.github.sammynashed.emran.data.repository.QuranRepository
import io.github.sammynashed.emran.data.video.VideoBackgrounds
import io.github.sammynashed.emran.ui.design.ChoiceDialog
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.PillarFoot
import io.github.sammynashed.emran.ui.design.PillarTop
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.theme.ReadexFontFamily
import io.github.sammynashed.emran.ui.localization.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.sin

/**
 * Pemutar Al-Qur'an Hafizh Hub, tata letaknya mengikuti patokan Quranify yang
 * dipilih Riki: video alam layar penuh sesuai suara latar, pill suara latar
 * kiri atas, gear kanan atas, pemutar di sepertiga bawah (avatar qari (foto Wikimedia/inisial),
 * nama surah + qari, bintang + bagikan, 1x/prev/play/next/..., progress tipis
 * putih, waktu berjalan dan sisa, ikon bawah volume/ق/suara latar/antrean).
 *
 * Tombol ق menampilkan ayat: mode Standar mengalir (Arab rata kanan +
 * terjemahan Kemenag rata kiri, ayat aktif terang, chip surah:ayat, gulir
 * otomatis mengikuti penanda timing MP3Quran) atau Sinematik (satu ayat besar
 * di tengah). Latar video diburamkan saat ayat tampil. Pill surah:ayat kanan
 * atas membuka roda gulir "Ayat" untuk melompat ke ayat lain.
 *
 * Satu pemutar saja: murotal dari [QuranAudio], suara alam sinkron
 * play/pause-nya, video latar bisu berulang dari katalog CC0
 * [VideoBackgrounds] (diunduh saat dipilih; sebelum terunduh, latar Canvas
 * yang menggantikan, tanpa teks teknis ke pengguna). Bahasa Indonesia penuh.
 */
private enum class AyatDisplay { STANDAR, SINEMATIK }

private data class VerseLine(
    val ayah: Int,
    val arabic: String,
    val transliteration: String,
    val translationId: String,
)

/** Pasangan suara latar -> klip video alam CC0 (hujan/laut/hutan/langit). */
private fun clipForNature(natureId: String?): VideoBackgrounds.Clip {
    val id = when (natureId) {
        "rain" -> "alam-hujan"
        "thunder" -> "alam-hujan-badai"
        "waves" -> "alam-laut"
        "forest" -> "alam-hutan"
        "river" -> "alam-sungai"
        "fire" -> "alam-api"
        "wind" -> "alam-angin"
        else -> "alam-langit" // night dan tanpa suara
    }
    return VideoBackgrounds.NATURE.firstOrNull { it.id == id } ?: VideoBackgrounds.NATURE.first()
}

@Composable
fun QuranPlayerScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val now by QuranAudio.state.collectAsState()
    val repeat by QuranAudio.repeat.collectAsState()
    val speed by QuranAudio.speed.collectAsState()
    val natureSelected by NatureSounds.selected.collectAsState()
    val naturePlaying by NatureSounds.playing.collectAsState()
    val sleep by QuranAudio.sleep.collectAsState()

    val prefs = remember {
        context.getSharedPreferences("emran_settings", android.content.Context.MODE_PRIVATE)
    }
    // Pengaturan pemutar (gear), tersimpan dan langsung berpengaruh ke mode ق.
    var showAyat by remember { mutableStateOf(prefs.getBoolean("player_show_ayat", false)) }
    var scriptTranslit by remember {
        mutableStateOf(prefs.getString("player_ayat_script", "arab") == "translit")
    }
    var showTafsir by remember { mutableStateOf(prefs.getBoolean("player_show_tafsir", false)) }
    var tafsirEdition by remember {
        mutableStateOf(prefs.getString("player_tafsir_edition", TafsirLibrary.MUKHTASAR_ID) ?: TafsirLibrary.MUKHTASAR_ID)
    }
    var display by remember {
        mutableStateOf(
            if (prefs.getString("player_display", "standar") == "sinematik") AyatDisplay.SINEMATIK
            else AyatDisplay.STANDAR,
        )
    }
    var textScale by remember { mutableFloatStateOf(prefs.getFloat("player_text_scale", 1f).coerceIn(0.8f, 1.4f)) }
    fun saveShowAyat(v: Boolean) {
        showAyat = v; prefs.edit().putBoolean("player_show_ayat", v).apply()
    }

    val chapters by produceState<List<QuranChapter>>(emptyList()) {
        value = runCatching {
            QuranRepository(context.applicationContext).getChapters()
        }.getOrDefault(emptyList())
    }
    fun name(s: Int) = chapters.firstOrNull { it.id == s }?.transliteration ?: "Surah $s"
    fun arabicName(s: Int) = chapters.firstOrNull { it.id == s }?.name.orEmpty()
    val reciter = remember(now?.reciter) {
        now?.reciter?.let { Reciters.byId(context, it) } ?: Reciters.chosen(context)
    }
    val audioChanges by AudioStore.changes.collectAsState()
    val downloaded = remember(audioChanges, reciter) { AudioStore.installedSurahs(context, reciter.id) }

    // Posisi player dipolling 250 ms: cukup untuk penanda ayat, hemat baterai.
    var queue by remember { mutableStateOf(emptyList<Int>()) }
    var range by remember { mutableStateOf(IntRange.EMPTY) }
    var index by remember { mutableIntStateOf(0) }
    var itemPos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            QuranAudio.controllerOrNull()?.let { c ->
                queue = QuranAudio.queueSurahs()
                QuranAudio.state.value?.let { range = QuranAudio.indicesOf(it.surah) }
                index = c.currentMediaItemIndex
                itemPos = c.currentPosition
            }
            delay(100)
        }
    }
    val lengths by produceState(emptyList<Long>(), range) {
        value = if (range.isEmpty()) emptyList() else QuranAudio.lengths(context, range)
    }
    val total = lengths.sum()
    val inSurah = (index - range.first).coerceIn(0, (lengths.size - 1).coerceAtLeast(0))
    val position = if (lengths.isEmpty()) 0L else lengths.take(inSurah).sum() + itemPos
    fun seek(ms: Long) {
        val c = QuranAudio.controllerOrNull() ?: return
        var left = ms
        for ((i, len) in lengths.withIndex()) {
            if (left < len || i == lengths.lastIndex) {
                c.seekTo(range.first + i, left.coerceAtMost(len)); return
            }
            left -= len
        }
    }

    // Penanda ayat MP3Quran untuk surah+qari yang sedang diputar.
    val timings by produceState<List<AyahTiming>?>(null, now?.reciter, now?.surah) {
        value = null
        val n = QuranAudio.state.value
        value = if (n == null || !n.reciter.startsWith("mp3quran_")) emptyList()
        else {
            val code = Mp3Quran.recitationCodeFromReciterId(context, n.reciter)
            if (code == null) emptyList() else {
                var got = Mp3Quran.ayahTimings(context, code, n.surah)
                var tries = 0
                while (got.isEmpty() && tries < 3) {
                    delay(2000L * (tries + 1))
                    got = Mp3Quran.ayahTimings(context, code, n.surah)
                    tries++
                }
                got
            }
        }
    }
    val ayahTotal = now?.surah?.let { AudioStore.AYAH_COUNT[it - 1] } ?: 0
    val activeAyah: Int = run {
        val n = now ?: return@run 0
        when {
            n.ayah != QuranAudio.WHOLE -> n.ayah
            !timings.isNullOrEmpty() ->
                timings!!.lastOrNull { it.startMs <= itemPos }?.ayah ?: 0
            // Tanpa penanda: perkiraan proporsional, diam-diam saja.
            total > 0 && ayahTotal > 0 ->
                ((position.toFloat() / total) * ayahTotal).toInt().plus(1).coerceIn(1, ayahTotal)
            else -> 0
        }
    }

    // Teks ayat Arab + terjemahan Indonesia (Kemenag) per surah.
    val verses by produceState<List<VerseLine>>(emptyList(), now?.surah) {
        val surah = QuranAudio.state.value?.surah
        value = if (surah == null) emptyList() else withContext(Dispatchers.IO) {
            runCatching {
                val arabic = QuranRepository(context.applicationContext)
                    .getSurahVerses(surah).verses
                val translation = runCatching {
                    JSONObject(
                        context.assets.open("translation-id/$surah.json")
                            .bufferedReader().use { it.readText() },
                    ).optJSONArray("t")
                }.getOrNull()
                arabic.map { v ->
                    VerseLine(
                        v.id, v.text, v.transliteration.orEmpty(),
                        translation?.optString(v.id - 1).orEmpty(),
                    )
                }
            }.getOrDefault(emptyList())
        }
    }

    // Tafsir ayat aktif (data yang sudah dibundel), hanya bila toggle menyala.
    val tafsirText by produceState<String?>(null, now?.surah, activeAyah, showTafsir, tafsirEdition) {
        val surah = QuranAudio.state.value?.surah
        value = if (!showTafsir || surah == null || activeAyah < 1) null
        else withContext(Dispatchers.IO) {
            runCatching { TafsirLibrary.get(context, tafsirEdition, surah, activeAyah)?.text }
                .getOrNull()?.takeIf { it.isNotBlank() }
        }
    }

    // Video latar sesuai suara terpilih. Aturan Riki: saat latar sedang diunduh
    // JANGAN diputar. Ketuk suara yang videonya belum ada = unduh saja (suara
    // tidak berbunyi, video tidak jalan); setelah unduhan selesai, ketuk lagi
    // untuk memutar. Tidak ada unduh-otomatis saat layar dibuka.
    val clip = clipForNature(natureSelected?.id)
    var videoTick by remember { mutableIntStateOf(0) }
    var videoDownloadId by remember { mutableStateOf<String?>(null) }
    var videoDownloadProgress by remember { mutableStateOf(0f) }
    var downloadRequest by remember { mutableStateOf<VideoBackgrounds.Clip?>(null) }
    val clipReady = remember(clip.id, videoTick) { clip.isReady(context) }
    LaunchedEffect(downloadRequest?.id) {
        val target = downloadRequest ?: return@LaunchedEffect
        if (!target.isReady(context)) {
            videoDownloadId = target.id
            videoDownloadProgress = 0f
            var ok = VideoBackgrounds.download(context, target) { videoDownloadProgress = it }
            if (!ok) {
                delay(4000)
                videoDownloadProgress = 0f
                ok = VideoBackgrounds.download(context, target) { videoDownloadProgress = it }
            }
            videoDownloadId = null
            videoTick++
        }
        downloadRequest = null
    }

    // Favorit surah (kunci fav_surahs yang sama dengan daftar putar Favorit).
    var favTick by remember { mutableIntStateOf(0) }
    val favorites = remember(favTick) { Playlists.favoriteSurahs(context) }
    fun toggleFavorite(surah: Int) {
        val next = if (surah in favorites) favorites - surah else favorites + surah
        prefs.edit().putString("fav_surahs", next.joinToString(",")).apply()
        favTick++
    }

    var showQueue by remember { mutableStateOf(false) }
    var showNature by remember { mutableStateOf(false) }
    var showVolume by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showAyahWheel by remember { mutableStateOf(false) }
    var showMore by remember { mutableStateOf(false) }
    var showSleep by remember { mutableStateOf(false) }
    // Latar dari galeri HP (video/gambar pilihan pengguna), tersimpan persisten.
    var galleryBg by remember { mutableStateOf(prefs.getString("player_gallery_bg", null)) }
    var galleryIsVideo by remember { mutableStateOf(prefs.getBoolean("player_gallery_video", false)) }
    // Mode ayat (standar/sinematik): kontrol musik sembunyi otomatis, ketuk memunculkan.
    var controlsVisible by remember { mutableStateOf(true) }
    var clock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(sleep) {
        while (sleep?.endsAtMs != null) { clock = System.currentTimeMillis(); delay(1_000) }
    }
    LaunchedEffect(Unit) {
        NatureSounds.load(context)
        QuranAudio.loadVolume(context)
    }

    val verseListState = rememberLazyListState()
    LaunchedEffect(activeAyah, showAyat, display, verses.size) {
        if (showAyat && display == AyatDisplay.STANDAR && verses.isNotEmpty()) {
            val target = (activeAyah - 1).coerceIn(0, verses.lastIndex)
            runCatching { verseListState.animateScrollToItem(target, -180) }
        }
    }

    // Lompat ke ayat: timing MP3Quran bila ada, per-ayat bila itemnya per ayat,
    // selain itu proporsional. Senyap, tanpa teks teknis.
    fun jumpToAyah(ayah: Int) {
        val n = now ?: return
        val c = QuranAudio.controllerOrNull() ?: return
        if (range.isEmpty()) return
        val target = ayah.coerceIn(1, ayahTotal.coerceAtLeast(1))
        when {
            n.ayah != QuranAudio.WHOLE -> {
                // Item per ayat: petakan dari item yang sedang berbunyi
                // (ayat n.ayah di indeks index; basmalah = ayat 0).
                val firstAyahItem = if (n.ayah >= 1) index - (n.ayah - 1) else index + 1
                c.seekTo((firstAyahItem + target - 1).coerceIn(range.first, range.last), 0L)
            }
            else -> {
                val start = timings?.firstOrNull { it.ayah == target }?.startMs
                when {
                    start != null -> c.seekTo(index, start)
                    total > 0 && ayahTotal > 0 ->
                        seek((total * (target - 1) / ayahTotal).coerceAtLeast(0L))
                }
            }
        }
        if (!n.playing) QuranAudio.togglePause()
    }

    // Pemutar layar penuh: navigasi bawah menyingkir, kontrol tidak tertutup.
    val dockVisible = io.github.sammynashed.emran.LocalDockVisible.current
    DisposableEffect(Unit) {
        dockVisible.value = false
        onDispose { dockVisible.value = true }
    }

    val ayatVisible = showAyat && now != null
    val anySheetOpen = showNature || showSettings || showAyahWheel || showVolume ||
        showMore || showQueue || showSleep
    LaunchedEffect(ayatVisible, controlsVisible, anySheetOpen) {
        if (ayatVisible && controlsVisible && !anySheetOpen) {
            delay(3500)
            controlsVisible = false
        }
        if (!ayatVisible) controlsVisible = true
    }
    // Layar penuh sinematik/standar (r6): saat kontrol sembunyi, bar sistem ikut
    // hilang; ketuk layar memunculkan semuanya lagi. Sapuan tepi tetap bisa
    // memunculkan bar sistem sesaat (perilaku bawaan Android).
    val immersive = ayatVisible && !controlsVisible
    val view = LocalView.current
    DisposableEffect(immersive) {
        val window = (context as? android.app.Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (immersive) {
            controller?.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { controller?.show(WindowInsetsCompat.Type.systemBars()) }
    }
    Box(modifier.fillMaxSize().background(Color(0xFF0C211C))) {
        if (natureSelected == null && galleryBg == null) {
            // Pilihan latar "Tidak ada": wallpaper dinamis khas Hafizh Hub
            // (langit hidup satu tema Emran), bukan kosong/hitam dan bukan
            // klip malam yang harus diunduh.
            HafizhWallpaper(blurred = ayatVisible, modifier = Modifier.fillMaxSize())
        } else {
            VideoBackdrop(
                clip = clip,
                clipReady = clipReady,
                natureId = natureSelected?.id,
                playing = if (now != null) now!!.playing else naturePlaying,
                blurred = ayatVisible,
                galleryUri = galleryBg,
                galleryIsVideo = galleryIsVideo,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 2.dp),
        ) {
            // Baris atas: pill suara latar (kiri) · pill surah:ayat · gear (kanan).
            // Ikut hilang bersama kontrol bawah saat ayat tampil (layar penuh);
            // ketuk layar memunculkannya lagi.
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(320)) + slideInVertically(tween(320)) { -it / 3 },
                exit = fadeOut(tween(260)) + slideOutVertically(tween(260)) { -it / 3 },
            ) {
            Row(Modifier.fillMaxWidth().offset(y = (-14).dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
                        .clickable { showNature = true }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NatureGlyph(natureSelected?.id, Color.White, 19.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        natureSelected?.nameId ?: "Tidak ada",
                        color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.weight(1f))
                if (now != null) {
                    Row(
                        Modifier.clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
                            .clickable { showAyahWheel = true }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "${now!!.surah}:${activeAyah.coerceAtLeast(1)}",
                            color = Color.White, fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1,
                            bypassNumerals = true,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                }
                GlassCircle(Icons.Filled.Settings, "Pengaturan pemutar") { showSettings = true }
            }
            }

            val n = now
            if (n == null) {
                // Belum ada yang diputar: pilih surah, latar alam tetap hidup.
                Spacer(Modifier.height(22.dp))
                Text(
                    "Pilih surah untuk didengarkan", color = Color.White, fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                val pickable = if (reciter.wholeSurah) (1..114).filter { reciter.has(it) } else downloaded
                Text(
                    when {
                        reciter.wholeSurah -> "Dibacakan ${reciter.en}"
                        downloaded.isEmpty() ->
                            "Belum ada surah unduhan dengan suara ${reciter.en}. Unduh dari menu Qari di mushaf, atau dari halaman Qari."
                        else -> "Dibacakan ${reciter.en}"
                    },
                    color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp,
                    textAlign = TextAlign.Center, lineHeight = 20.sp,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 12.dp),
                )
                sleep?.endsAtMs?.let { endsAt ->
                    val mins = ((endsAt - clock + 59_999) / 60_000).coerceAtLeast(1)
                    Text(
                        "Suara berhenti dalam $mins menit",
                        color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .clickable { showSleep = true }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.30f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    itemsIndexed(pickable) { _, s ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                scope.launch { runCatching { QuranAudio.play(context, reciter, s, name(s)) } }
                            }.padding(vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("$s", color = Color.White.copy(alpha = 0.65f), fontSize = 14.sp, bypassNumerals = true)
                            Spacer(Modifier.width(14.dp))
                            Text(name(s), color = Color.White, fontSize = 17.sp, modifier = Modifier.weight(1f))
                            Text(arabicName(s), color = Color.White.copy(alpha = 0.85f), fontSize = 17.sp)
                        }
                    }
                }
                return@Column
            }

            // Isi tengah: ayat (ق) atau alam saja.
            Box(
                Modifier.weight(1f).fillMaxWidth()
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                    ) { if (ayatVisible) controlsVisible = !controlsVisible },
            ) {
                if (ayatVisible && verses.isNotEmpty()) {
                    if (display == AyatDisplay.SINEMATIK) {
                        CinematicAyat(
                            surah = n.surah,
                            line = verses.firstOrNull { it.ayah == activeAyah },
                            scriptTranslit = scriptTranslit,
                            textScale = textScale,
                            tafsir = if (showTafsir) tafsirText else null,
                        )
                    } else {
                        LazyColumn(
                            state = verseListState,
                            modifier = Modifier.fillMaxSize().padding(top = 6.dp),
                            contentPadding = PaddingValues(vertical = 70.dp),
                            verticalArrangement = Arrangement.spacedBy(28.dp),
                        ) {
                            itemsIndexed(verses, key = { _, line -> line.ayah }) { _, line ->
                                val active = line.ayah == activeAyah
                                VerseBlock(
                                    surah = n.surah,
                                    line = line,
                                    active = active,
                                    scriptTranslit = scriptTranslit,
                                    textScale = textScale,
                                    tafsir = if (active && showTafsir) tafsirText else null,
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(320)) + slideInVertically(tween(320)) { it / 3 },
                exit = fadeOut(tween(260)) + slideOutVertically(tween(260)) { it / 3 },
            ) {
            Column {
            // Sepertiga bawah: avatar qari (foto Wikimedia/inisial) + nama surah + nama qari,
            // bintang dan bagikan lingkaran kaca di kanan.
            Row(
                Modifier.fillMaxWidth().glassEntrance(0),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Foto Wikimedia Commons untuk qari terkenal, inisial untuk yang lain.
                io.github.sammynashed.emran.ui.design.QariAvatar(
                    reciter.en, 54.dp,
                    Modifier.border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        name(n.surah), color = Color.White, fontSize = 21.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        reciter.en, color = Color.White.copy(alpha = 0.82f), fontSize = 14.5.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    // Kredit foto qari (lisensi bebas Wikimedia Commons), kecil di bawah nama.
                    io.github.sammynashed.emran.data.QariPhotos.forName(reciter.en)?.creditLine?.let { credit ->
                        Text(
                            credit, color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                val isFav = n.surah in favorites
                GlassCircle(
                    if (isFav) Icons.Filled.Star else Icons.Filled.StarBorder,
                    if (isFav) "Hapus dari favorit" else "Tambah ke favorit",
                ) { toggleFavorite(n.surah) }
                Spacer(Modifier.width(10.dp))
                GlassCircle(Icons.Outlined.Share, "Bagikan") {
                    val ayahLabel = if (activeAyah >= 1) " ayat $activeAyah" else ""
                    val text = "Surah ${name(n.surah)}$ayahLabel — dibacakan ${reciter.en}"
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, text)
                    runCatching {
                        context.startActivity(
                            Intent.createChooser(send, "Bagikan")
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                }
            }

            // Penanda kecil hanya saat ulang/timer aktif.
            val chipText = when {
                sleep?.endsAtMs != null -> {
                    val mins = ((sleep!!.endsAtMs!! - clock + 59_999) / 60_000).coerceAtLeast(1)
                    "Berhenti dalam $mins menit"
                }
                sleep != null -> "Berhenti saat surah selesai"
                repeat == QuranAudio.Repeat.SURAH -> "Surah ini diulang terus"
                repeat == QuranAudio.Repeat.AYAH -> "Ayat ini diulang terus"
                else -> null
            }
            if (chipText != null) {
                Text(
                    chipText, color = Color.White, fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 10.dp).align(Alignment.Start)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { showMore = true }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            // Baris kontrol: 1x · prev · play/pause besar · next · ...
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(54.dp).clip(CircleShape)
                            .clickable {
                                val speeds = listOf(0.75f, 1f, 1.25f, 1.5f)
                                val at = speeds.indexOfFirst { it == speed }
                                QuranAudio.setSpeed(speeds[(at + 1).mod(speeds.size)])
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            (if (speed == 1f) "1" else speed.toString().trimEnd('0').trimEnd('.')) + "x",
                            color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                            bypassNumerals = true,
                        )
                    }
                    PlainIconButton(Icons.Filled.SkipPrevious, "Sebelumnya", 34.dp) {
                        QuranAudio.previous()
                    }
                    Box(
                        Modifier.size(76.dp).clip(CircleShape).background(Color.White)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                QuranAudio.togglePause()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (n.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            if (n.playing) "Jeda" else "Putar",
                            tint = Color(0xFF12312B), modifier = Modifier.size(40.dp),
                        )
                    }
                    PlainIconButton(Icons.Filled.SkipNext, "Berikutnya", 34.dp) {
                        QuranAudio.next()
                    }
                    PlainIconButton(Icons.Filled.MoreHoriz, "Lainnya", 30.dp) {
                        showMore = true
                    }
                }
            }

            // Progress tipis putih + waktu berjalan kiri, sisa kanan.
            val loop = when {
                total <= 0 || lengths.isEmpty() -> null
                repeat == QuranAudio.Repeat.SURAH -> 0f..1f
                repeat == QuranAudio.Repeat.AYAH -> {
                    val from = lengths.take(inSurah).sum().toFloat() / total
                    from..((from + (lengths.getOrElse(inSurah) { 0L }.toFloat() / total)).coerceAtMost(1f))
                }
                else -> null
            }
            ThinSeekBar(position, total, onSeek = ::seek, loop = loop)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 2.dp)) {
                    Text(
                        clock(position), color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.5.sp, bypassNumerals = true,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "-" + clock((total - position).coerceAtLeast(0)),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.5.sp, bypassNumerals = true,
                    )
                }
            }

            // Ikon bawah: volume · ق · suara latar · antrean.
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomIcon(Icons.Filled.VolumeUp, "Volume", active = false) { showVolume = true }
                Box(
                    Modifier.size(48.dp).clip(CircleShape)
                        .background(if (showAyat) Color.White else Color.Transparent)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            saveShowAyat(!showAyat)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "ق",
                        color = if (showAyat) Color(0xFF12312B) else Color.White,
                        fontSize = 24.sp, fontWeight = FontWeight.Bold,
                    )
                }
                BottomIcon(
                    Icons.Outlined.GraphicEq, "Suara latar",
                    active = natureSelected != null,
                ) { showNature = true }
                BottomIcon(
                    Icons.AutoMirrored.Filled.FormatListBulleted, "Antrean", active = false,
                ) { showQueue = true }
            }
            }
            }
        }

        if (immersive && !anySheetOpen) {
            Box(
                Modifier.fillMaxSize().clickable(
                    interactionSource = remember {
                        androidx.compose.foundation.interaction.MutableInteractionSource()
                    },
                    indication = null,
                ) { controlsVisible = true },
            )
        }
        if (showNature) {
            NatureSheet(
                videoTick = videoTick,
                downloadingClipId = videoDownloadId,
                downloadProgress = videoDownloadProgress,
                onRequestDownload = { downloadRequest = it },
                galleryActive = galleryBg != null,
                onGallery = { uri, isVideo ->
                    galleryBg = uri; galleryIsVideo = isVideo
                    prefs.edit().putString("player_gallery_bg", uri)
                        .putBoolean("player_gallery_video", isVideo).apply()
                    showNature = false
                },
                onClearGallery = {
                    galleryBg = null
                    prefs.edit().remove("player_gallery_bg").apply()
                },
                onDismiss = { showNature = false },
            )
        }
        if (showSettings) {
            SettingsSheet(
                showAyat = showAyat,
                onShowAyat = ::saveShowAyat,
                scriptTranslit = scriptTranslit,
                onScript = { translit ->
                    scriptTranslit = translit
                    prefs.edit().putString("player_ayat_script", if (translit) "translit" else "arab").apply()
                },
                showTafsir = showTafsir,
                onShowTafsir = { v ->
                    showTafsir = v; prefs.edit().putBoolean("player_show_tafsir", v).apply()
                },
                tafsirEdition = tafsirEdition,
                onTafsirEdition = { id ->
                    tafsirEdition = id
                    prefs.edit().putString("player_tafsir_edition", id).apply()
                },
                display = display,
                onDisplay = { d ->
                    display = d
                    prefs.edit().putString(
                        "player_display",
                        if (d == AyatDisplay.SINEMATIK) "sinematik" else "standar",
                    ).apply()
                },
                textScale = textScale,
                onTextScale = { v ->
                    textScale = v; prefs.edit().putFloat("player_text_scale", v).apply()
                },
                onDismiss = { showSettings = false },
            )
        }
        if (showAyahWheel && now != null) {
            AyahWheelSheet(
                surah = now!!.surah,
                ayahTotal = ayahTotal.coerceAtLeast(1),
                current = activeAyah.coerceAtLeast(1),
                onPick = { ayah ->
                    showAyahWheel = false
                    saveShowAyat(true)
                    jumpToAyah(ayah)
                },
                onDismiss = { showAyahWheel = false },
            )
        }
        if (showVolume) {
            VolumeSheet(onDismiss = { showVolume = false })
        }
        if (showMore) {
            MoreSheet(
                repeat = repeat,
                sleepActive = sleep != null,
                onRepeat = { QuranAudio.setRepeat(it) },
                onSleep = { showMore = false; showSleep = true },
                onStop = { showMore = false; QuranAudio.stop() },
                onDismiss = { showMore = false },
            )
        }
        if (showQueue) {
            QueueSheet(
                queue = queue,
                currentSurah = now?.surah,
                playing = now?.playing == true,
                choices = (if (reciter.wholeSurah) (1..114).filter { reciter.has(it) } else downloaded)
                    .filterNot { it in queue },
                name = ::name,
                arabicName = ::arabicName,
                onPlayInQueue = { QuranAudio.playSurahInQueue(it) },
                onRemove = { QuranAudio.removeFromQueue(it) },
                onEnqueue = { s ->
                    scope.launch { runCatching { QuranAudio.enqueue(context, reciter, s, name(s)) } }
                },
                onDismiss = { showQueue = false },
            )
        }
    }

    if (showSleep) {
        val key = when { sleep == null -> "off"; sleep?.surah != null -> "surah"; else -> "" }
        ChoiceDialog(
            title = "Timer tidur",
            subtitle = "Murotal dan suara latar mengecil perlahan, lalu berhenti",
            options = listOf(
                "off" to "Tanpa timer",
                "5" to "5 menit lagi",
                "10" to "10 menit lagi",
                "15" to "15 menit lagi",
                "30" to "30 menit lagi",
                "45" to "45 menit lagi",
                "60" to "1 jam lagi",
                "surah" to "Saat surah selesai",
            ),
            selectedKey = key,
            onPick = {
                when (it) {
                    "off" -> QuranAudio.cancelSleep()
                    "surah" -> QuranAudio.sleepAtEndOfSurah()
                    else -> QuranAudio.sleepAfterMinutes(it.toInt())
                }
                showSleep = false
            },
            onDismiss = { showSleep = false },
        )
    }
}

/** Satu ayat mode Standar: chip surah:ayat, Arab rata kanan, terjemahan rata kiri. */
@Composable
private fun VerseBlock(
    surah: Int,
    line: VerseLine,
    active: Boolean,
    scriptTranslit: Boolean,
    textScale: Float,
    tafsir: String?,
) {
    val useTranslit = scriptTranslit && line.transliteration.isNotBlank()
    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier.align(Alignment.End).clip(RoundedCornerShape(999.dp))
                .background(if (active) Color.White else Color.White.copy(alpha = 0.20f))
                .padding(horizontal = 10.dp, vertical = 3.dp),
        ) {
            Text(
                "$surah:${line.ayah}",
                color = if (active) Color(0xFF12312B) else Color.White,
                fontSize = 12.5.sp, fontWeight = FontWeight.Bold, bypassNumerals = true,
            )
        }
        Spacer(Modifier.height(8.dp))
        if (useTranslit) {
            Text(
                line.transliteration,
                color = Color.White.copy(alpha = if (active) 1f else 0.45f),
                fontSize = ((if (active) 21f else 18f) * textScale).sp,
                lineHeight = ((if (active) 30f else 26f) * textScale).sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Text(
                line.arabic,
                color = Color.White.copy(alpha = if (active) 1f else 0.45f),
                fontSize = ((if (active) 30f else 25f) * textScale).sp,
                lineHeight = ((if (active) 52f else 44f) * textScale).sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (line.translationId.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                line.translationId,
                color = Color.White.copy(alpha = if (active) 0.94f else 0.42f),
                fontSize = (15.5f * textScale).sp, lineHeight = (23f * textScale).sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (active && !tafsir.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text(
                    "Tafsir", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    tafsir, color = Color.White.copy(alpha = 0.92f),
                    fontSize = (14.5f * textScale).sp, lineHeight = (22f * textScale).sp,
                )
            }
        }
    }
}

/** Mode Sinematik: satu ayat Arab besar di tengah + terjemahan Kemenag di bawahnya. */
@Composable
private fun CinematicAyat(
    surah: Int,
    line: VerseLine?,
    scriptTranslit: Boolean,
    textScale: Float,
    tafsir: String?,
) {
    val useTranslit = scriptTranslit && !line?.transliteration.isNullOrBlank()
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            when {
                line == null -> "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
                useTranslit -> line.transliteration
                else -> line.arabic
            },
            color = Color.White,
            fontSize = ((if (useTranslit) 24f else 34f) * textScale).sp,
            lineHeight = ((if (useTranslit) 36f else 58f) * textScale).sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        Text(
            when {
                line == null -> "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang."
                else -> line.translationId
            },
            color = Color.White.copy(alpha = 0.88f),
            fontSize = (17f * textScale).sp, lineHeight = (26f * textScale).sp,
            textAlign = TextAlign.Center,
        )
        if (!tafsir.isNullOrBlank()) {
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text(
                    "Tafsir", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    tafsir, color = Color.White.copy(alpha = 0.92f),
                    fontSize = (14.5f * textScale).sp, lineHeight = (22f * textScale).sp,
                )
            }
        }
        if (line != null) {
            Spacer(Modifier.height(20.dp))
            Text(
                "$surah:${line.ayah}",
                color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, bypassNumerals = true,
            )
        }
    }
    }
}

@Composable
private fun GlassCircle(icon: ImageVector, label: String, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier.size(46.dp).clip(CircleShape)
            .background(Color.White.copy(alpha = 0.18f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick()
            },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(22.dp)) }
}

@Composable
private fun PlainIconButton(
    icon: ImageVector,
    label: String,
    iconSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier.size(54.dp).clip(CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick()
            },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(iconSize)) }
}

@Composable
private fun BottomIcon(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier.size(48.dp).clip(CircleShape)
            .background(if (active) Color.White.copy(alpha = 0.22f) else Color.Transparent)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick()
            },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(26.dp)) }
}

/**
 * Ikon suara latar, semuanya beda bentuk supaya terbaca sekilas (r6):
 * Tidak ada = speaker dicoret (bukan bulan), Malam = bulan+ bintang tidur,
 * Ombak = gelombang laut, Sungai = aliran berkelok digambar khusus di
 * [NatureGlyph] (bukan gelombang yang sama), Hujan = tetes, Hutan = pohon,
 * Petir = awan petir, Api = lidah api, Angin = hembusan.
 */
private fun natureIcon(id: String?): ImageVector = when (id) {
    "rain" -> Icons.Outlined.WaterDrop
    "forest" -> Icons.Outlined.Forest
    "waves" -> Icons.Outlined.Waves
    "thunder" -> Icons.Outlined.Thunderstorm
    "fire" -> Icons.Outlined.LocalFireDepartment
    "river" -> Icons.Outlined.Water // cadangan; tampilan memakai NatureGlyph
    "wind" -> Icons.Outlined.Air
    "night" -> Icons.Outlined.Bedtime
    else -> Icons.Outlined.VolumeOff // Tidak ada
}

/** Glyph suara latar: sungai digambar sebagai aliran S berkelok, sisanya ikon. */
@Composable
private fun NatureGlyph(id: String?, tint: Color, size: androidx.compose.ui.unit.Dp) {
    if (id != "river") {
        Icon(natureIcon(id), null, tint = tint, modifier = Modifier.size(size))
        return
    }
    Canvas(Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
        // Dua garis aliran sejajar berkelok dari atas ke bawah, seperti sungai
        // dilihat dari atas; jelas beda dari gelombang ombak yang mendatar.
        for (offset in listOf(0.30f, 0.62f)) {
            val path = Path().apply {
                moveTo(w * offset, h * 0.08f)
                cubicTo(w * (offset + 0.34f), h * 0.30f, w * (offset - 0.34f), h * 0.52f, w * offset, h * 0.74f)
                cubicTo(w * (offset + 0.22f), h * 0.86f, w * (offset + 0.10f), h * 0.90f, w * offset, h * 0.94f)
            }
            drawPath(path, tint, style = stroke)
        }
    }
}

/**
 * Satu tema menu pemutar Hafizh Hub/Emran (r6), dipakai semua sheet pemutar
 * (suara latar, pengaturan, ayat, volume, lainnya, antrean) — bukan Material
 * generik: permukaan kaca dari langit Emran yang sedang berlaku ([LocalSky]:
 * tanah/sheet/aksen waktu salat), tinta putih di atas tanah gelap, bentuk
 * membulat besar yang sama, tipografi Readex, tanda lima pilar Emran, dan
 * animasi masuk [glassEntrance] berurutan.
 */
private class PlayerPalette(
    val sheetTop: Color,
    val sheetBottom: Color,
    val glass: Color,
    val glassStrong: Color,
    val border: Color,
    val accent: Color,
    val onAccent: Color,
    val ink: Color,
    val inkSoft: Color,
    val previewTop: Color,
    val previewBottom: Color,
)

@Composable
private fun playerPalette(): PlayerPalette {
    val sky = LocalSky.current
    return PlayerPalette(
        sheetTop = sky.sheet,
        sheetBottom = sky.ground,
        glass = sky.ink.copy(alpha = 0.07f),
        glassStrong = sky.ink.copy(alpha = 0.14f),
        border = sky.ink.copy(alpha = 0.14f),
        accent = sky.accent,
        onAccent = sky.onWhite,
        ink = sky.ink,
        inkSoft = sky.inkSoft,
        previewTop = sky.far,
        previewBottom = sky.ground,
    )
}

/** Tanda lima pilar Emran kecil, gradasi indigo ke oranye seperti ikon aplikasi. */
@Composable
private fun EmranPillars(modifier: Modifier = Modifier) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(9, 13, 17, 13, 9).forEach { h ->
            Box(
                Modifier.width(4.dp).height(h.dp)
                    .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                    .background(Brush.verticalGradient(listOf(PillarTop, PillarFoot))),
            )
        }
    }
}

/** Sheet bawah tema Emran: meluncur naik dengan spring, isi masuk berurutan. */
@Composable
private fun PlayerSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val pal = playerPalette()
    BackHandler(onBack = onDismiss)
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = 300f)) }
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f * appear.value.coerceIn(0f, 1f)))
                .clickable { onDismiss() },
        )
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .graphicsLayer { translationY = (1f - appear.value) * 720f }
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Brush.verticalGradient(listOf(pal.sheetTop, pal.sheetBottom)))
                .border(
                    1.dp, pal.border,
                    RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .padding(bottom = 10.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EmranPillars()
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.size(width = 42.dp, height = 5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(pal.ink.copy(alpha = 0.30f)),
                )
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(32.dp))
            }
            Spacer(Modifier.height(14.dp))
            Column(Modifier.glassEntrance(1)) { content() }
        }
    }
}

/** Kepala sheet: X kiri, judul tengah, centang putih kanan (tutup/simpan). */
@Composable
private fun SheetHeader(title: String, onClose: () -> Unit) {
    val pal = playerPalette()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(CircleShape)
                .background(pal.glassStrong)
                .border(1.dp, pal.border, CircleShape)
                .clickable { onClose() },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Close, "Tutup", tint = pal.ink, modifier = Modifier.size(20.dp)) }
        Text(
            title, color = pal.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            fontFamily = ReadexFontFamily, letterSpacing = 0.2.sp,
            textAlign = TextAlign.Center, modifier = Modifier.weight(1f),
        )
        Box(
            Modifier.size(40.dp).clip(CircleShape)
                .background(pal.accent)
                .clickable { onClose() },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Check, "Selesai", tint = pal.onAccent, modifier = Modifier.size(22.dp)) }
    }
}

/**
 * Sheet Suara latar persis patokan: X kiri, judul tengah, centang putih kanan,
 * kolom cari, grid 3 kolom ikon + label Indonesia (8 suara + Tidak ada),
 * terpilih kotak abu + centang, video belum terunduh berikon download kecil.
 * Memilih langsung mengganti suara + video latar; sinkron play/pause tetap.
 */
@Composable
private fun NatureSheet(videoTick: Int, downloadingClipId: String?, downloadProgress: Float, onRequestDownload: (VideoBackgrounds.Clip) -> Unit, galleryActive: Boolean, onGallery: (String, Boolean) -> Unit, onClearGallery: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val pal = playerPalette()
    val selected by NatureSounds.selected.collectAsState()
    var query by remember { mutableStateOf("") }
    // Pemilih foto/video sistem: izin diberikan per berkas terpilih; izin media
    // juga diminta agar akses galeri jelas bagi pengguna.
    val pickMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val type = context.contentResolver.getType(uri).orEmpty()
            onGallery(uri.toString(), type.startsWith("video"))
        }
    }
    val mediaPerms = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        pickMedia.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
        )
    }
    PlayerSheet(onDismiss = onDismiss) {
        SheetHeader("Suara latar", onDismiss)
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(pal.glass)
                .border(1.dp, pal.border, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.Search, null, tint = Color.White.copy(alpha = 0.65f),
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        "Cari suara latar", color = Color.White.copy(alpha = 0.50f),
                        fontSize = 15.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Filled.Close, "Bersihkan pencarian",
                    tint = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp).clip(CircleShape)
                        .clickable { query = "" }.padding(2.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(if (galleryActive) pal.accent.copy(alpha = 0.24f) else pal.glass)
                .border(
                    1.dp,
                    if (galleryActive) pal.accent.copy(alpha = 0.60f) else pal.border,
                    RoundedCornerShape(16.dp),
                )
                .clickable {
                    mediaPerms.launch(
                        arrayOf(
                            android.Manifest.permission.READ_MEDIA_IMAGES,
                            android.Manifest.permission.READ_MEDIA_VIDEO,
                        ),
                    )
                }
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.PhotoLibrary, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                if (galleryActive) "Latar dari galeri (aktif) — ketuk untuk ganti" else "Latar dari galeri HP",
                color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (galleryActive) {
                Text(
                    "Hapus", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { onClearGallery() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        val cells: List<NatureSound?> = (listOf(null) + NatureSounds.ALL)
            .filter { query.isBlank() || (it?.nameId ?: "Tidak ada").contains(query, ignoreCase = true) }
        if (cells.isEmpty()) {
            Text(
                "Tidak ditemukan", color = Color.White.copy(alpha = 0.65f), fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            )
        }
        Column(Modifier.heightIn(max = 430.dp).verticalScroll(rememberScrollState())) {
            cells.chunked(3).forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEachIndexed { colIndex, sound ->
                        val on = selected?.id == sound?.id
                        // videoTick berubah setelah unduhan selesai: ikon download ikut segar.
                        val videoReady = videoTick >= 0 && clipForNature(sound?.id).isReady(context)
                        // Card sama rata: lebar sepertiga, tinggi tetap 112dp untuk
                        // semua (label 1 atau 2 baris tidak mengubah tinggi).
                        Column(
                            Modifier.weight(1f).height(112.dp)
                                .glassEntrance(rowIndex * 3 + colIndex)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (on) pal.accent.copy(alpha = 0.24f) else pal.glass,
                                )
                                .border(
                                    1.dp,
                                    if (on) pal.accent.copy(alpha = 0.65f) else pal.border,
                                    RoundedCornerShape(20.dp),
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    when {
                                        sound == null -> NatureSounds.stop()
                                        // Video latar belum terunduh: unduh saja, jangan
                                        // diputar. Selesai unduh, ketuk lagi untuk bunyi.
                                        !videoReady -> onRequestDownload(clipForNature(sound.id))
                                        else -> NatureSounds.play(context, sound)
                                    }
                                }
                                .padding(horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                Modifier.fillMaxWidth().height(34.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                NatureGlyph(sound?.id, pal.ink, 30.dp)
                                if (on) {
                                    Box(
                                        Modifier.align(Alignment.TopEnd).size(20.dp)
                                            .clip(CircleShape).background(pal.accent),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Filled.Check, null,
                                            tint = pal.onAccent,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                } else if (!videoReady) {
                                    Icon(
                                        Icons.Filled.Download, "Video latar belum terunduh",
                                        tint = pal.inkSoft,
                                        modifier = Modifier.align(Alignment.TopEnd).size(16.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Box(
                                Modifier.fillMaxWidth().height(36.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                val downloading = downloadingClipId != null &&
                                    clipForNature(sound?.id).id == downloadingClipId
                                if (downloading) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "Mengunduh ${(downloadProgress * 100).toInt()}%",
                                            color = pal.ink, fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = ReadexFontFamily, maxLines = 1,
                                        )
                                        Spacer(Modifier.height(5.dp))
                                        Box(
                                            Modifier.fillMaxWidth(0.82f).height(5.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(Color.White.copy(alpha = 0.18f)),
                                        ) {
                                            Box(
                                                Modifier.fillMaxWidth(downloadProgress.coerceIn(0f, 1f))
                                                    .height(5.dp).clip(RoundedCornerShape(3.dp))
                                                    .background(pal.accent),
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        sound?.nameId ?: "Tidak ada", color = pal.ink, fontSize = 13.sp,
                                        fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                                        fontFamily = ReadexFontFamily,
                                        textAlign = TextAlign.Center, lineHeight = 16.sp, maxLines = 2,
                                    )
                                }
                            }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

/**
 * Pengaturan pemutar dari gear, persis patokan: Tampilkan ayat (toggle +
 * Arab/Transliterasi), Tampilkan tafsir (toggle + Bahasa tafsir), Tampilan
 * Standar vs Sinematik (radio + pratinjau mini), Ukuran teks (slider +
 * pratinjau basmalah). Semua tersimpan dan berpengaruh ke mode ق.
 */
@Composable
private fun SettingsSheet(
    showAyat: Boolean,
    onShowAyat: (Boolean) -> Unit,
    scriptTranslit: Boolean,
    onScript: (Boolean) -> Unit,
    showTafsir: Boolean,
    onShowTafsir: (Boolean) -> Unit,
    tafsirEdition: String,
    onTafsirEdition: (String) -> Unit,
    display: AyatDisplay,
    onDisplay: (AyatDisplay) -> Unit,
    textScale: Float,
    onTextScale: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    val pal = playerPalette()
    var pickTafsirLang by remember { mutableStateOf(false) }
    PlayerSheet(onDismiss = onDismiss) {
        SheetHeader("Pengaturan pemutar", onDismiss)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.heightIn(max = 580.dp).verticalScroll(rememberScrollState())) {
            SettingToggleRow("Tampilkan ayat", showAyat, onShowAyat)
            Row(
                Modifier.fillMaxWidth().padding(bottom = 6.dp)
                    .graphicsLayer { alpha = if (showAyat) 1f else 0.45f },
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ScriptChoice("Arab", selected = !scriptTranslit, modifier = Modifier.weight(1f)) {
                    onScript(false)
                }
                ScriptChoice("Transliterasi", selected = scriptTranslit, modifier = Modifier.weight(1f)) {
                    onScript(true)
                }
            }
            SettingToggleRow("Tampilkan tafsir", showTafsir, onShowTafsir)
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .clickable { pickTafsirLang = !pickTafsirLang }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Bahasa tafsir", color = Color.White.copy(alpha = 0.65f), fontSize = 12.5.sp,
                    )
                    Text(
                        tafsirEditionLabel(tafsirEdition), color = Color.White, fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Text(
                    "Ubah", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                )
            }
            if (pickTafsirLang) {
                Spacer(Modifier.height(8.dp))
                listOf(
                    TafsirLibrary.MUKHTASAR_ID,
                    TafsirLibrary.MUKHTASAR_AR,
                    TafsirLibrary.MUKHTASAR_EN,
                ).forEach { id ->
                    val on = tafsirEdition == id
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(if (on) Color.White.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable { onTafsirEdition(id); pickTafsirLang = false }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            tafsirEditionLabel(id), color = Color.White, fontSize = 15.sp,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                        if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "Tampilan", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DisplayChoice(
                    label = "Standar", cinematic = false,
                    selected = display == AyatDisplay.STANDAR,
                    modifier = Modifier.weight(1f),
                ) { onDisplay(AyatDisplay.STANDAR) }
                DisplayChoice(
                    label = "Sinematik", cinematic = true,
                    selected = display == AyatDisplay.SINEMATIK,
                    modifier = Modifier.weight(1f),
                ) { onDisplay(AyatDisplay.SINEMATIK) }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "Ukuran teks", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
            )
            Text(
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                color = Color.White, textAlign = TextAlign.Center,
                fontSize = (24f * textScale).sp, lineHeight = (40f * textScale).sp,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            )
            Slider(
                value = textScale,
                onValueChange = onTextScale,
                valueRange = 0.8f..1.4f,
                colors = SliderDefaults.colors(
                    thumbColor = pal.accent, activeTrackColor = pal.accent,
                    inactiveTrackColor = pal.ink.copy(alpha = 0.25f),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth()) {
                Text("Kecil", color = Color.White.copy(alpha = 0.60f), fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text("Besar", color = Color.White.copy(alpha = 0.60f), fontSize = 12.sp)
            }
        }
    }
}

private fun tafsirEditionLabel(id: String): String = when (id) {
    TafsirLibrary.MUKHTASAR_AR -> "العربية (المختصر)"
    TafsirLibrary.MUKHTASAR_EN -> "English (Al-Mukhtasar)"
    else -> "Indonesia (Kemenag)"
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val pal = playerPalette()
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label, color = Color.White, fontSize = 16.5.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = pal.onAccent,
                checkedTrackColor = pal.accent,
                uncheckedThumbColor = pal.ink,
                uncheckedTrackColor = pal.ink.copy(alpha = 0.25f),
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun ScriptChoice(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val pal = playerPalette()
    Text(
        label,
        color = if (selected) pal.onAccent else pal.ink,
        fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
        modifier = modifier.clip(RoundedCornerShape(999.dp))
            .background(if (selected) pal.accent else pal.glassStrong)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
    )
}

/** Kartu radio Tampilan dengan pratinjau mini bentuk HP. */
@Composable
private fun DisplayChoice(
    label: String,
    cinematic: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val pal = playerPalette()
    Column(
        modifier.clip(RoundedCornerShape(20.dp))
            .background(if (selected) pal.accent.copy(alpha = 0.20f) else pal.glass)
            .border(
                1.dp,
                if (selected) pal.accent.copy(alpha = 0.65f) else pal.border,
                RoundedCornerShape(20.dp),
            )
            .clickable { onClick() }
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Pratinjau mini: bingkai HP, garis ayat, pemutar di bawah.
        Column(
            Modifier.width(74.dp).height(128.dp).clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(pal.previewTop, pal.previewBottom),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(horizontal = 9.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (cinematic) {
                Spacer(Modifier.weight(1f))
                PreviewLine(0.92f, 7.dp, 0.95f)
                Spacer(Modifier.height(5.dp))
                PreviewLine(0.70f, 4.dp, 0.75f)
                Spacer(Modifier.weight(1f))
            } else {
                PreviewLine(0.95f, 6.dp, 0.95f)
                Spacer(Modifier.height(4.dp))
                PreviewLine(0.75f, 3.5.dp, 0.70f)
                Spacer(Modifier.height(9.dp))
                PreviewLine(0.95f, 6.dp, 0.45f)
                Spacer(Modifier.height(4.dp))
                PreviewLine(0.65f, 3.5.dp, 0.40f)
                Spacer(Modifier.height(9.dp))
                PreviewLine(0.85f, 6.dp, 0.35f)
                Spacer(Modifier.weight(1f))
            }
            Box(
                Modifier.size(20.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.PlayArrow, null, tint = pal.previewBottom,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(20.dp).clip(CircleShape)
                    .border(2.dp, if (selected) pal.accent else pal.ink.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(pal.accent))
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                label, color = Color.White, fontSize = 15.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun PreviewLine(
    widthFraction: Float,
    height: androidx.compose.ui.unit.Dp,
    alpha: Float,
) {
    Box(
        Modifier.fillMaxWidth(widthFraction).height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.White.copy(alpha = alpha)),
    )
}

/** Indeks item terdekat ke tengah viewport roda gulir, null sebelum layout pertama. */
private fun wheelCentreIndex(state: LazyListState): Int? {
    val info = state.layoutInfo
    if (info.visibleItemsInfo.isEmpty()) return null
    val c = (info.viewportStartOffset + info.viewportEndOffset) / 2f
    return info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2f - c) }?.index
}

/**
 * Sheet "Ayat": roda gulir surah:ayat, yang di tengah besar putih, lain redup
 * mengecil. Tombol pill putih "Ubah ayat" melompatkan audio ke ayat itu.
 */
@Composable
private fun AyahWheelSheet(
    surah: Int,
    ayahTotal: Int,
    current: Int,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var picked by remember(surah) { mutableIntStateOf(current.coerceIn(1, ayahTotal)) }
    val state = rememberLazyListState(
        initialFirstVisibleItemIndex = (current - 1).coerceIn(0, ayahTotal - 1),
    )
    val pal = playerPalette()
    val pickedNow = rememberUpdatedState(picked)
    LaunchedEffect(state) {
        snapshotFlow { wheelCentreIndex(state) }.collect { idx ->
            if (idx != null && idx + 1 != pickedNow.value) {
                picked = idx + 1
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }
    PlayerSheet(onDismiss = onDismiss) {
        SheetHeader("Ayat", onDismiss)
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
            // Garis penanda tengah roda.
            Box(
                Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp))
                    .background(pal.accent.copy(alpha = 0.16f))
                    .border(1.dp, pal.accent.copy(alpha = 0.40f), RoundedCornerShape(16.dp)),
            )
            LazyColumn(
                state = state,
                flingBehavior = rememberSnapFlingBehavior(state),
                contentPadding = PaddingValues(vertical = 112.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items((1..ayahTotal).toList(), key = { it }) { ayah ->
                    val distance = abs(ayah - picked)
                    Box(
                        Modifier.fillMaxWidth().height(56.dp)
                            .clickable {
                                scope.launch { state.animateScrollToItem(ayah - 1) }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "$surah:$ayah",
                            color = Color.White.copy(
                                alpha = when (distance) {
                                    0 -> 1f
                                    1 -> 0.55f
                                    else -> 0.32f
                                },
                            ),
                            fontSize = when (distance) {
                                0 -> 30.sp
                                1 -> 22.sp
                                else -> 18.sp
                            },
                            fontWeight = if (distance == 0) FontWeight.Bold else FontWeight.Medium,
                            bypassNumerals = true,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Ubah ayat",
            color = pal.onAccent, fontSize = 16.5.sp, fontWeight = FontWeight.Bold,
            fontFamily = ReadexFontFamily,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp))
                .background(pal.accent)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPick(picked)
                }
                .padding(vertical = 15.dp),
        )
    }
}

/** Panel volume: dua slider terpisah, Al-Qur'an dan suara latar. */
@Composable
private fun VolumeSheet(onDismiss: () -> Unit) {
    val pal = playerPalette()
    val context = LocalContext.current
    val murotalVolume by QuranAudio.volume.collectAsState()
    val natureVolume by NatureSounds.volume.collectAsState()
    LaunchedEffect(Unit) {
        NatureSounds.load(context)
        QuranAudio.loadVolume(context)
    }
    PlayerSheet(onDismiss = onDismiss) {
        SheetHeader("Volume", onDismiss)
        Spacer(Modifier.height(14.dp))
        Text("Al-Qur'an", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = murotalVolume,
            onValueChange = { QuranAudio.setVolume(context, it) },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = pal.accent, activeTrackColor = pal.accent,
                inactiveTrackColor = pal.ink.copy(alpha = 0.25f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        Text("Suara latar", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = natureVolume,
            onValueChange = { NatureSounds.setVolume(context, it) },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = pal.accent, activeTrackColor = pal.accent,
                inactiveTrackColor = pal.ink.copy(alpha = 0.25f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Menu "...": pengulangan, timer tidur, berhenti. */
@Composable
private fun MoreSheet(
    repeat: QuranAudio.Repeat,
    sleepActive: Boolean,
    onRepeat: (QuranAudio.Repeat) -> Unit,
    onSleep: () -> Unit,
    onStop: () -> Unit,
    onDismiss: () -> Unit,
) {
    val pal = playerPalette()
    PlayerSheet(onDismiss = onDismiss) {
        SheetHeader("Lainnya", onDismiss)
        Spacer(Modifier.height(10.dp))
        Text(
            "Pengulangan", color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        listOf(
            Triple(QuranAudio.Repeat.OFF, Icons.Filled.Repeat, "Tanpa ulang"),
            Triple(QuranAudio.Repeat.AYAH, Icons.Filled.RepeatOne, "Ulang ayat"),
            Triple(QuranAudio.Repeat.SURAH, Icons.Filled.Repeat, "Ulang surah"),
        ).forEach { (mode, icon, label) ->
            val on = repeat == mode
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(if (on) pal.accent.copy(alpha = 0.20f) else Color.Transparent)
                    .clickable { onRepeat(mode) }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    label, color = Color.White, fontSize = 16.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                if (on) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .clickable { onSleep() }
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Outlined.Bedtime, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                "Timer tidur", color = Color.White, fontSize = 16.sp,
                fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f),
            )
            if (sleepActive) {
                Text(
                    "Aktif", color = Color.White.copy(alpha = 0.70f), fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .clickable { onStop() }
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Stop, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                "Berhenti", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium,
            )
        }
    }
}

/** Sheet antrean "Lanjut Memutar": surah aktif berpenanda, tambah/hapus surah. */
@Composable
private fun QueueSheet(
    queue: List<Int>,
    currentSurah: Int?,
    playing: Boolean,
    choices: List<Int>,
    name: (Int) -> String,
    arabicName: (Int) -> String,
    onPlayInQueue: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onEnqueue: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val pal = playerPalette()
    PlayerSheet(onDismiss = onDismiss) {
        SheetHeader("Lanjut Memutar", onDismiss)
        Spacer(Modifier.height(10.dp))
        Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
            if (queue.isEmpty()) {
                Text(
                    "Antrean masih kosong.", color = Color.White.copy(alpha = 0.70f),
                    fontSize = 15.sp, modifier = Modifier.padding(vertical = 12.dp),
                )
            }
            queue.forEach { s ->
                val current = s == currentSurah
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(if (current) pal.accent.copy(alpha = 0.20f) else Color.Transparent)
                        .clickable { onPlayInQueue(s) }
                        .padding(start = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (current) {
                        Icon(
                            if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            null, tint = Color.White, modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Text(
                            "$s", color = Color.White.copy(alpha = 0.60f), fontSize = 13.sp,
                            bypassNumerals = true,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            name(s), color = Color.White, fontSize = 17.sp,
                            fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
                        )
                        Text(
                            arabicName(s), color = Color.White.copy(alpha = 0.65f), fontSize = 14.sp,
                        )
                    }
                    if (queue.size > 1) {
                        Icon(
                            Icons.Filled.Close, "Hapus dari antrean",
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.clip(CircleShape)
                                .clickable { onRemove(s) }
                                .padding(12.dp).size(18.dp),
                        )
                    } else Spacer(Modifier.height(46.dp))
                }
            }
            if (choices.isNotEmpty()) {
                Text(
                    "Tambah surah", color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp, start = 4.dp),
                )
                choices.forEach { s ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .clickable { onEnqueue(s) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            name(s), color = Color.White, fontSize = 17.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            arabicName(s), color = Color.White.copy(alpha = 0.65f), fontSize = 15.sp,
                        )
                    }
                }
            }
        }
    }
}

private fun clock(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60)
    else "%d:%02d".format(s / 60, s % 60)
}

/** Progress tipis putih: ketuk/geser untuk melompat, rentang ulang ditandai samar. */
@Composable
private fun ThinSeekBar(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Long) -> Unit,
    loop: ClosedFloatingPointRange<Float>? = null,
) {
    var drag by remember { mutableStateOf<Float?>(null) }
    val duration by rememberUpdatedState(durationMs)
    val seek by rememberUpdatedState(onSeek)
    val frac = drag ?: if (durationMs > 0) {
        (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    } else 0f
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(
            Modifier.fillMaxWidth().height(30.dp)
                .pointerInput(Unit) {
                    detectTapGestures { o ->
                        if (duration > 0) {
                            seek(((o.x / size.width).coerceIn(0f, 1f) * duration).toLong())
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { o -> drag = (o.x / size.width).coerceIn(0f, 1f) },
                        onDragEnd = {
                            drag?.let { if (duration > 0) seek((it * duration).toLong()) }
                            drag = null
                        },
                        onDragCancel = { drag = null },
                        onHorizontalDrag = { c, dx ->
                            c.consume()
                            drag = ((drag ?: 0f) + dx / size.width).coerceIn(0f, 1f)
                        },
                    )
                },
        ) {
            val mid = size.height / 2
            val pad = 7.dp.toPx()
            val w = size.width - pad * 2
            val x = pad + w * frac
            loop?.let { l ->
                val x0 = pad + w * l.start
                val x1 = maxOf(pad + w * l.endInclusive, x0 + 4.dp.toPx())
                drawRoundRect(
                    Color.White.copy(alpha = 0.18f), Offset(x0, mid - 6.dp.toPx()),
                    Size(x1 - x0, 12.dp.toPx()), CornerRadius(6.dp.toPx()),
                )
            }
            drawLine(
                Color.White.copy(alpha = 0.35f), Offset(pad, mid),
                Offset(size.width - pad, mid), 3.dp.toPx(), StrokeCap.Round,
            )
            if (x > pad) {
                drawLine(
                    Color.White, Offset(pad, mid), Offset(x, mid),
                    3.dp.toPx(), StrokeCap.Round,
                )
            }
            drawCircle(Color.White, (if (drag != null) 8 else 6).dp.toPx(), Offset(x, mid))
        }
    }
}

/**
 * Latar video alam layar penuh sesuai suara latar terpilih: klip CC0 dari
 * [VideoBackgrounds], bisu dan berulang, diburamkan saat ayat tampil (blur
 * hanya jalan di Android 12+, di bawahnya peredup gelap yang bekerja).
 * Sebelum klip terunduh, latar Canvas di bawahnya yang tampil.
 */
@Composable
private fun VideoBackdrop(
    clip: VideoBackgrounds.Clip,
    clipReady: Boolean,
    natureId: String?,
    playing: Boolean,
    blurred: Boolean,
    galleryUri: String? = null,
    galleryIsVideo: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    // HP lemah: blur layar penuh itu mahal; peredup gelap saja yang bekerja,
    // dan klipnya sendiri sudah varian 480p (VideoBackgrounds.effectiveUrl).
    val weakPhone = remember {
        val am = context.getSystemService(android.content.Context.ACTIVITY_SERVICE)
            as? android.app.ActivityManager
        am?.isLowRamDevice == true
    }
    val blurRadius by animateFloatAsState(
        if (blurred && !weakPhone) 22f else 0f, tween(450), label = "blur",
    )
    val dim by animateFloatAsState(
        if (blurred) (if (weakPhone) 0.46f else 0.34f) else 0.10f,
        tween(450), label = "dim",
    )
    // Dekode VP9 gagal di sebagian HP: jatuh ke latar Canvas, jangan layar hitam.
    var videoFailed by remember { mutableStateOf(false) }
    val player = remember {
        ExoPlayer.Builder(context.applicationContext).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f
            addListener(object : Player.Listener {
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    videoFailed = true
                }
            })
        }
    }
    DisposableEffect(Unit) { onDispose { player.release() } }
    LaunchedEffect(clip.id, clipReady, galleryUri, galleryIsVideo) {
        videoFailed = false
        if (galleryUri != null && galleryIsVideo) {
            player.setMediaItem(MediaItem.fromUri(android.net.Uri.parse(galleryUri)))
            player.prepare()
        } else if (clipReady && galleryUri == null) {
            player.setMediaItem(MediaItem.fromUri(clip.uri(context)))
            player.prepare()
        } else {
            player.stop()
            player.clearMediaItems()
        }
    }
    LaunchedEffect(playing, clipReady, galleryUri) {
        if ((clipReady || galleryUri != null) && playing) player.play() else player.pause()
    }
    Box(modifier) {
        // Canvas hanya bergerak bila ia yang terlihat (video belum siap/gagal);
        // di bawah video ia diam supaya tidak membakar baterai percuma.
        NatureBackdrop(
            natureId = natureId,
            moving = playing && (videoFailed || (!clipReady && galleryUri == null)),
            modifier = Modifier.fillMaxSize(),
        )
        if (galleryUri != null && !galleryIsVideo) {
            val bmp by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, galleryUri) {
                value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(android.net.Uri.parse(galleryUri))?.use {
                            android.graphics.BitmapFactory.decodeStream(it)
                        }?.let { it.asImageBitmap() }
                    }.getOrNull()
                }
            }
            bmp?.let {
                androidx.compose.foundation.Image(
                    bitmap = it, contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().blur(blurRadius.dp),
                )
            }
        }
        if (!videoFailed && (clipReady || (galleryUri != null && galleryIsVideo))) {
            AndroidView(
                factory = { ctx -> TextureView(ctx).also { attachVideoCropped(player, it) } },
                modifier = Modifier.fillMaxSize().blur(blurRadius.dp),
            )
        }
        // Peredup: atas untuk pill/gear, bawah untuk pemutar, penuh saat ayat tampil.
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Color.Black.copy(alpha = dim))
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent),
                    startY = 0f, endY = size.height * 0.22f,
                ),
            )
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.48f)),
                    startY = size.height * 0.52f, endY = size.height,
                ),
            )
        }
    }
}

/** Putar video memenuhi TextureView seperti centre-crop (tanpa ini gambar melar). */
private fun attachVideoCropped(player: ExoPlayer, view: TextureView) {
    player.setVideoTextureView(view)
    fun apply(size: VideoSize) {
        val vw = view.width.toFloat()
        val vh = view.height.toFloat()
        if (size.width == 0 || size.height == 0 || vw == 0f || vh == 0f) return
        val videoAspect = size.width * size.pixelWidthHeightRatio / size.height
        val viewAspect = vw / vh
        val (sx, sy) = if (videoAspect > viewAspect) {
            (videoAspect / viewAspect) to 1f
        } else {
            1f to (viewAspect / videoAspect)
        }
        view.setTransform(Matrix().apply { setScale(sx, sy, vw / 2f, vh / 2f) })
    }
    player.addListener(object : Player.Listener {
        override fun onVideoSizeChanged(videoSize: VideoSize) = apply(videoSize)
    })
    view.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> apply(player.videoSize) }
}

/**
 * Wallpaper dinamis Hafizh Hub untuk pilihan latar "Tidak ada": langit hidup
 * satu tema Emran — gradasi hijau zamrud yang bernapas pelan mengikuti jam,
 * bintang berkelip, bulan sabit, awan melayang, dan siluet perbukitan dua
 * lapis. Selalu bergerak sangat halus (tidak menunggu murotal), tanpa unduhan.
 */
@Composable
private fun HafizhWallpaper(blurred: Boolean, modifier: Modifier = Modifier) {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) withFrameNanos { n ->
            if (last != 0L) t += (n - last) / 1e9f
            last = n
        }
    }
    val dim by animateFloatAsState(if (blurred) 0.42f else 0.08f, tween(450), label = "wallpaperDim")
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        // Langit bernapas: campuran dua gradasi zamrud bergeser sangat pelan.
        val breathe = 0.5f + 0.5f * sin(t * 0.05f)
        fun mix(a: Color, b: Color) = Color(
            red = a.red + (b.red - a.red) * breathe,
            green = a.green + (b.green - a.green) * breathe,
            blue = a.blue + (b.blue - a.blue) * breathe,
        )
        drawRect(
            Brush.verticalGradient(
                listOf(
                    mix(Color(0xFF0A2420), Color(0xFF0D2E33)),
                    mix(Color(0xFF175144), Color(0xFF1B5A52)),
                    mix(Color(0xFF0C211C), Color(0xFF10281F)),
                ),
            ),
        )
        // Cahaya lembut di ufuk, berdenyut pelan.
        val glow = 0.10f + 0.03f * sin(t * 0.11f)
        drawCircle(
            Brush.radialGradient(
                listOf(Color(0xFFF2D38A).copy(alpha = glow), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.72f), radius = w * 0.85f,
            ),
            radius = w * 0.85f, center = Offset(w * 0.5f, h * 0.72f),
        )
        // Bintang berkelip.
        for (i in 0 until 90) {
            val x = ((i * 137.5f) % 100f) / 100f * w
            val y = ((i * 89.3f) % 58f) / 100f * h
            val tw = 0.30f + 0.40f * (0.5f + 0.5f * sin(t * 0.8f + i * 1.7f))
            drawCircle(Color.White.copy(alpha = tw.coerceIn(0.08f, 0.75f)), 1.7f, Offset(x, y))
        }
        // Bulan sabit khas Hafizh Hub, melayang sangat pelan.
        val moonX = w * 0.78f + 6f * sin(t * 0.07f)
        val moonY = h * 0.15f + 4f * sin(t * 0.05f + 1f)
        drawCircle(Color(0xFFF7EFD2), w * 0.052f, Offset(moonX, moonY))
        drawCircle(mix(Color(0xFF0A2420), Color(0xFF0D2E33)).copy(alpha = 0.92f), w * 0.046f, Offset(moonX + w * 0.024f, moonY - w * 0.012f))
        // Awan melayang.
        for (i in 0 until 5) {
            val speed = 3f + i * 1.4f
            val cx = ((i * 0.27f * w + t * speed) % (w * 1.3f)) - w * 0.15f
            val cy = h * (0.12f + i * 0.06f)
            val cw = w * (0.36f + (i % 3) * 0.10f)
            val cloud = Color.White.copy(alpha = 0.07f)
            drawOval(cloud, Offset(cx, cy), Size(cw, cw * 0.28f))
            drawOval(cloud, Offset(cx + cw * 0.22f, cy - cw * 0.09f), Size(cw * 0.55f, cw * 0.28f))
        }
        // Siluet perbukitan dua lapis, bergeser berlawanan sangat pelan.
        fun ridge(baseY: Float, amp: Float, color: Color, phase: Float) {
            val path = Path()
            path.moveTo(0f, h)
            var x = 0f
            while (x <= w) {
                val y = baseY - amp * (0.5f + 0.5f * sin(x / w * 5.2f + phase)) -
                    amp * 0.35f * sin(x / w * 11f + phase * 2f)
                path.lineTo(x, y)
                x += w / 40f
            }
            path.lineTo(w, h)
            path.close()
            drawPath(path, color)
        }
        ridge(h * 0.76f, h * 0.15f, Color.Black.copy(alpha = 0.20f), 0.6f + t * 0.004f)
        ridge(h * 0.89f, h * 0.12f, Color.Black.copy(alpha = 0.36f), 2.4f - t * 0.003f)
        // Peredup saat ayat tampil + gradasi bawah untuk kontrol.
        drawRect(Color.Black.copy(alpha = dim))
        drawRect(
            Brush.verticalGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.48f)),
                startY = h * 0.52f, endY = h,
            ),
        )
    }
}

/**
 * Latar alam bergerak lambat, digambar Canvas: gradasi langit, siluet gunung,
 * awan melayang, dan unsur sesuai suara latar terpilih. Ini cadangan sebelum
 * video latar terunduh; berhenti bergerak saat tidak ada yang berbunyi.
 */
@Composable
private fun NatureBackdrop(natureId: String?, moving: Boolean, modifier: Modifier = Modifier) {
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(moving) {
        if (!moving) return@LaunchedEffect
        var last = 0L
        while (true) withFrameNanos { n ->
            if (last != 0L) t += (n - last) / 1e9f
            last = n
        }
    }
    val palette = when (natureId) {
        "fire" -> listOf(Color(0xFF2A1608), Color(0xFF4A2410), Color(0xFF1C0F06))
        "waves", "river" -> listOf(Color(0xFF0B2A3A), Color(0xFF14506B), Color(0xFF08202E))
        "night" -> listOf(Color(0xFF0A1026), Color(0xFF1B2547), Color(0xFF070B1A))
        "thunder" -> listOf(Color(0xFF1A2233), Color(0xFF2E3D57), Color(0xFF111826))
        "forest" -> listOf(Color(0xFF10281C), Color(0xFF1E4A33), Color(0xFF0A1C13))
        else -> listOf(Color(0xFF14302A), Color(0xFF26544A), Color(0xFF0C211C))
    }
    Canvas(modifier) {
        drawRect(Brush.verticalGradient(palette))
        val w = size.width
        val h = size.height

        if (natureId == "night" || natureId == null) {
            for (i in 0 until 60) {
                val x = ((i * 137.5f) % 100f) / 100f * w
                val y = ((i * 89.3f) % 55f) / 100f * h
                val tw = 0.35f + 0.35f * sin(t * 0.7f + i)
                drawCircle(Color.White.copy(alpha = tw.coerceIn(0.1f, 0.7f)), 1.6f, Offset(x, y))
            }
        }
        if (natureId == "night") {
            drawCircle(Color(0xFFF5EFD8), w * 0.055f, Offset(w * 0.80f, h * 0.14f))
            drawCircle(palette[0].copy(alpha = 0.55f), w * 0.048f, Offset(w * 0.825f, h * 0.125f))
        }

        // Awan melayang sangat lambat.
        for (i in 0 until 5) {
            val speed = 4f + i * 1.7f
            val cx = ((i * 0.27f * w + t * speed) % (w * 1.3f)) - w * 0.15f
            val cy = h * (0.10f + i * 0.055f)
            val cw = w * (0.34f + (i % 3) * 0.10f)
            val cloud = Color.White.copy(alpha = 0.10f)
            drawOval(cloud, Offset(cx, cy), Size(cw, cw * 0.30f))
            drawOval(cloud, Offset(cx + cw * 0.22f, cy - cw * 0.10f), Size(cw * 0.55f, cw * 0.30f))
        }

        // Siluet gunung dua lapis.
        fun ridge(baseY: Float, amp: Float, color: Color, phase: Float) {
            val path = Path()
            path.moveTo(0f, h)
            var x = 0f
            while (x <= w) {
                val y = baseY - amp * (0.5f + 0.5f * sin(x / w * 5.2f + phase)) -
                    amp * 0.35f * sin(x / w * 11f + phase * 2f)
                path.lineTo(x, y)
                x += w / 40f
            }
            path.lineTo(w, h)
            path.close()
            drawPath(path, color)
        }
        ridge(h * 0.78f, h * 0.16f, Color.Black.copy(alpha = 0.22f), 0.6f)
        ridge(h * 0.90f, h * 0.13f, Color.Black.copy(alpha = 0.34f), 2.4f)

        when (natureId) {
            "rain", "thunder" -> {
                val rain = Color.White.copy(alpha = 0.28f)
                for (i in 0 until 70) {
                    val speed = 260f + (i % 5) * 60f
                    val x = ((i * 61.7f) % 100f) / 100f * w
                    val y = ((i * 173.3f + t * speed) % (h * 1.1f)) - h * 0.05f
                    drawLine(rain, Offset(x, y), Offset(x - 7f, y + 30f), 1.6f, StrokeCap.Round)
                }
                if (natureId == "thunder" && sin(t * 0.23f) > 0.985f) {
                    drawRect(Color.White.copy(alpha = 0.10f))
                }
            }
            "waves", "river" -> {
                for (row in 0 until 5) {
                    val baseY = h * (0.80f + row * 0.045f)
                    val path = Path()
                    var x = 0f
                    path.moveTo(0f, baseY)
                    while (x <= w) {
                        path.lineTo(x, baseY + 7f * sin(x / 46f + t * (0.7f + row * 0.12f) + row))
                        x += 14f
                    }
                    drawPath(
                        path, Color.White.copy(alpha = 0.16f - row * 0.02f),
                        style = Stroke(2.4f, cap = StrokeCap.Round),
                    )
                }
            }
            "fire" -> {
                val glow = 0.20f + 0.05f * sin(t * 2.1f)
                drawCircle(
                    Brush.radialGradient(
                        listOf(Color(0xFFFF9A3C).copy(alpha = glow), Color.Transparent),
                        center = Offset(w / 2f, h * 0.92f), radius = w * 0.75f,
                    ),
                    radius = w * 0.75f, center = Offset(w / 2f, h * 0.92f),
                )
                for (i in 0 until 26) {
                    val x = w * 0.5f + ((i * 47.3f) % 60f - 30f) / 100f * w +
                        12f * sin(t * 1.3f + i)
                    val y = h - ((i * 91.7f + t * (26f + (i % 4) * 9f)) % (h * 0.45f))
                    drawCircle(Color(0xFFFFB35C).copy(alpha = 0.55f), 2.6f, Offset(x, y))
                }
            }
            "wind" -> {
                for (row in 0 until 4) {
                    val baseY = h * (0.30f + row * 0.13f)
                    val path = Path()
                    var x = 0f
                    path.moveTo(0f, baseY)
                    while (x <= w) {
                        path.lineTo(x, baseY + 16f * sin(x / 90f - t * 0.9f + row * 1.7f))
                        x += 16f
                    }
                    drawPath(
                        path, Color.White.copy(alpha = 0.13f),
                        style = Stroke(2.2f, cap = StrokeCap.Round),
                    )
                }
            }
            "forest" -> {
                for (i in 0 until 22) {
                    val x = ((i * 113.1f) % 100f) / 100f * w + 14f * sin(t * 0.5f + i * 2f)
                    val y = h * 0.55f + ((i * 67.9f) % 35f) / 100f * h + 10f * sin(t * 0.8f + i)
                    val a = 0.25f + 0.30f * (0.5f + 0.5f * sin(t * 1.1f + i * 1.3f))
                    drawCircle(Color(0xFFD8F79A).copy(alpha = a), 2.8f, Offset(x, y))
                }
            }
        }
    }
}
