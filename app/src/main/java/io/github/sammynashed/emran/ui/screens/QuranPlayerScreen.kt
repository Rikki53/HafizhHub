package io.github.sammynashed.emran.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.QuranChapter
import io.github.sammynashed.emran.data.audio.AudioStore
import io.github.sammynashed.emran.data.audio.AyahTiming
import io.github.sammynashed.emran.data.audio.Mp3Quran
import io.github.sammynashed.emran.data.audio.NatureSound
import io.github.sammynashed.emran.data.audio.NatureSounds
import io.github.sammynashed.emran.data.audio.Playlists
import io.github.sammynashed.emran.data.audio.QuranAudio
import io.github.sammynashed.emran.data.audio.Reciters
import io.github.sammynashed.emran.data.repository.QuranRepository
import io.github.sammynashed.emran.ui.design.ChoiceDialog
import io.github.sammynashed.emran.ui.design.GlassDialog
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.Space
import io.github.sammynashed.emran.ui.design.drawEmranMark
import io.github.sammynashed.emran.ui.localization.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.sin

/**
 * Pemutar Al-Qur'an Hafizh Hub: layar penuh di atas latar alam yang bergerak
 * lambat (digambar sendiri dengan Canvas, tanpa gambar luar), pill kaca suara
 * latar di atas, mode lirik dengan penanda ayat MP3Quran, mode sinematik satu
 * ayat, panel volume terpisah, antrean surah, kecepatan, dan timer tidur.
 * Bahasa Indonesia penuh; tombol besar untuk ibu-ibu.
 */
private enum class PlayerMode { STANDAR, LIRIK, SINEMATIK }

private data class VerseLine(val ayah: Int, val arabic: String, val translationId: String)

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
    val playlistNote by Playlists.lastNote.collectAsState()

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
            delay(250)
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

    // Penanda ayat MP3Quran untuk surah+qari yang sedang diputar (null = sedang dicari).
    val timings by produceState<List<AyahTiming>?>(null, now?.reciter, now?.surah) {
        value = null
        val n = QuranAudio.state.value
        value = if (n == null || !n.reciter.startsWith("mp3quran_")) emptyList()
        else {
            val code = Mp3Quran.recitationCodeFromReciterId(context, n.reciter)
            if (code == null) emptyList() else Mp3Quran.ayahTimings(context, code, n.surah)
        }
    }
    val isMp3 = now?.reciter?.startsWith("mp3quran_") == true
    val activeAyah: Int = run {
        val n = now ?: return@run 0
        when {
            n.ayah != QuranAudio.WHOLE -> n.ayah
            !timings.isNullOrEmpty() ->
                timings!!.lastOrNull { it.startMs <= itemPos }?.ayah ?: 0
            else -> 0
        }
    }

    // Teks ayat Arab + terjemahan Indonesia per surah (aset yang sudah ada;
    // terjemahan dibaca per berkas surah, bukan seluruh Al-Qur'an sekaligus).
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
                    VerseLine(v.id, v.text, translation?.optString(v.id - 1).orEmpty())
                }
            }.getOrDefault(emptyList())
        }
    }

    var modeOverride by remember { mutableStateOf<PlayerMode?>(null) }
    val mode = modeOverride
        ?: if (!timings.isNullOrEmpty() || (now != null && now!!.ayah != QuranAudio.WHOLE)) {
            PlayerMode.LIRIK
        } else PlayerMode.STANDAR

    var showQueue by remember { mutableStateOf(false) }
    var showRepeat by remember { mutableStateOf(false) }
    var showSleep by remember { mutableStateOf(false) }
    var showNature by remember { mutableStateOf(false) }
    var showVolume by remember { mutableStateOf(false) }
    var clock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(sleep) {
        while (sleep?.endsAtMs != null) { clock = System.currentTimeMillis(); delay(1_000) }
    }
    LaunchedEffect(Unit) {
        NatureSounds.load(context)
        QuranAudio.loadVolume(context)
    }

    // Pemutar layar penuh: navigasi bawah menyingkir, kontrol tidak tertutup.
    val dockVisible = io.github.sammynashed.emran.LocalDockVisible.current
    DisposableEffect(Unit) {
        dockVisible.value = false
        onDispose { dockVisible.value = true }
    }

    Box(modifier.fillMaxSize()) {
        NatureBackdrop(
            natureId = natureSelected?.id,
            moving = (now?.playing == true) || naturePlaying,
            modifier = Modifier.fillMaxSize(),
        )

        if (mode == PlayerMode.SINEMATIK && now != null) {
            // Satu ayat besar di tengah latar, tanpa kontrol; ketuk untuk keluar.
            Box(
                Modifier.fillMaxSize().clickable { modeOverride = PlayerMode.LIRIK }
                    .statusBarsPadding().navigationBarsPadding()
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                val line = verses.firstOrNull { it.ayah == activeAyah }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        when {
                            activeAyah <= 0 -> "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
                            else -> line?.arabic.orEmpty()
                        },
                        color = Color.White, fontSize = 34.sp, lineHeight = 56.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))
                    Text(
                        when {
                            activeAyah <= 0 -> "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang."
                            else -> line?.translationId.orEmpty()
                        },
                        color = Color.White.copy(alpha = 0.85f), fontSize = 17.sp,
                        lineHeight = 25.sp, textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(28.dp))
                    Text(
                        "Ketuk untuk menampilkan kontrol",
                        color = Color.White.copy(alpha = 0.55f), fontSize = 13.sp,
                    )
                }
            }
            return@Box
        }

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = Space.screen, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Baris atas: kembali · pill suara latar · timer tidur · berhenti.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GlassCircle(Icons.AutoMirrored.Filled.ArrowBack, "Kembali") { onBack() }
                Spacer(Modifier.width(10.dp))
                Row(
                    Modifier.weight(1f).clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { showNature = true }
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        natureIcon(natureSelected?.id), null, tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        natureSelected?.nameId ?: "Suara latar: Tidak ada",
                        color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.width(10.dp))
                GlassCircle(Icons.Outlined.Bedtime, "Timer tidur") { showSleep = true }
                if (now != null) {
                    Spacer(Modifier.width(8.dp))
                    GlassCircle(Icons.Filled.Stop, "Berhenti") { QuranAudio.stop() }
                }
            }

            val n = now
            if (n == null) {
                Spacer(Modifier.height(18.dp))
                Text(
                    "Pilih surah untuk didengarkan", color = Color.White, fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                )
                val pickable = if (reciter.wholeSurah) (1..114).filter { reciter.has(it) } else downloaded
                Text(
                    when {
                        reciter.wholeSurah -> "Dibacakan ${reciter.en} · langsung dengar atau dari unduhan"
                        downloaded.isEmpty() ->
                            "Belum ada surah unduhan dengan suara ${reciter.en}. Unduh dari menu Dengarkan di mushaf, atau dari halaman Qari."
                        else -> "Dibacakan ${reciter.en}"
                    },
                    color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp,
                    textAlign = TextAlign.Center, lineHeight = 20.sp,
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                )
                sleep?.endsAtMs?.let { endsAt ->
                    val mins = ((endsAt - clock + 59_999) / 60_000).coerceAtLeast(1)
                    Text(
                        "Suara berhenti dalam $mins menit",
                        color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .clickable { showSleep = true }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.28f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    itemsIndexed(pickable) { _, s ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                scope.launch { runCatching { QuranAudio.play(context, reciter, s, name(s)) } }
                            }.padding(vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("$s", color = Color.White.copy(alpha = 0.65f), fontSize = 14.sp)
                            Spacer(Modifier.width(14.dp))
                            Text(name(s), color = Color.White, fontSize = 17.sp, modifier = Modifier.weight(1f))
                            Text(arabicName(s), color = Color.White.copy(alpha = 0.8f), fontSize = 17.sp)
                        }
                    }
                }
                return@Column
            }

            // Pilihan tampilan: Standar · Ayat (lirik) · Sinematik.
            Row(
                Modifier.padding(top = 14.dp).clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.30f)).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(
                    PlayerMode.STANDAR to "Standar",
                    PlayerMode.LIRIK to "Ayat",
                    PlayerMode.SINEMATIK to "Sinematik",
                ).forEach { (m, label) ->
                    val on = mode == m
                    Text(
                        label,
                        color = if (on) Color(0xFF12312B) else Color.White,
                        fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clip(RoundedCornerShape(999.dp))
                            .background(if (on) Color.White else Color.Transparent)
                            .clickable { modeOverride = m }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }

            // Isi tengah: lirik ayat yang mengikuti lantunan, atau sampul logo.
            if (mode == PlayerMode.LIRIK && verses.isNotEmpty()) {
                val listState = rememberLazyListState()
                LaunchedEffect(activeAyah) {
                    val target = (activeAyah - 1).coerceIn(0, verses.lastIndex)
                    runCatching { listState.animateScrollToItem(target, -220) }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 10.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(26.dp),
                ) {
                    itemsIndexed(verses) { _, line ->
                        val active = line.ayah == activeAyah
                        Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End,
                        ) {
                            Box(
                                Modifier.clip(RoundedCornerShape(999.dp))
                                    .background(
                                        if (active) Color.White else Color.White.copy(alpha = 0.18f),
                                    )
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    "${line.ayah}",
                                    color = if (active) Color(0xFF12312B) else Color.White,
                                    fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                line.arabic,
                                color = Color.White.copy(alpha = if (active) 1f else 0.42f),
                                fontSize = if (active) 30.sp else 25.sp,
                                lineHeight = if (active) 50.sp else 42.sp,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (line.translationId.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    line.translationId,
                                    color = Color.White.copy(alpha = if (active) 0.92f else 0.40f),
                                    fontSize = 15.sp, lineHeight = 22.sp,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            } else {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmranCover(
                        playing = n.playing,
                        modifier = Modifier.fillMaxWidth(0.72f)
                            .aspectRatio(1f, matchHeightConstraintsFirst = true),
                    )
                }
            }

            // Judul + posisi ayat, bahasa Indonesia.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    name(n.surah), color = Color.White, fontSize = 28.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1,
                )
                if (arabicName(n.surah).isNotBlank()) {
                    Spacer(Modifier.width(10.dp))
                    Text(arabicName(n.surah), color = Color.White.copy(alpha = 0.85f), fontSize = 22.sp)
                }
            }
            val ayahTotal = AudioStore.AYAH_COUNT[n.surah - 1]
            Text(
                (when {
                    activeAyah in 1..ayahTotal -> "Ayat $activeAyah dari $ayahTotal"
                    activeAyah == 0 && (n.ayah == 0 || !timings.isNullOrEmpty()) -> "Basmalah"
                    else -> "Surah utuh"
                }) + " · " + reciter.en,
                color = Color.White.copy(alpha = 0.85f), fontSize = 14.5.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
            if (isMp3 && timings != null && timings!!.isEmpty()) {
                Text(
                    "Penanda ayat belum tersedia untuk qari ini",
                    color = Color.White.copy(alpha = 0.65f), fontSize = 12.5.sp,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
            playlistNote?.let {
                Text(
                    it, color = Color.White.copy(alpha = 0.75f), fontSize = 12.5.sp,
                    lineHeight = 17.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, start = 8.dp, end = 8.dp),
                )
            }
            if (repeat != QuranAudio.Repeat.OFF) {
                Text(
                    when {
                        repeat == QuranAudio.Repeat.SURAH || n.ayah == QuranAudio.WHOLE ->
                            "Surah ini diulang terus"
                        n.ayah == 0 -> "Basmalah diulang terus"
                        else -> "Ayat ${n.ayah} diulang terus"
                    },
                    color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 6.dp).clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.18f))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            sleep?.let { sl ->
                val text = if (sl.endsAtMs != null) {
                    val mins = ((sl.endsAtMs - clock + 59_999) / 60_000).coerceAtLeast(1)
                    "Berhenti dalam $mins menit"
                } else "Berhenti saat surah selesai"
                Text(
                    text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 6.dp).clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { showSleep = true }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }

            val loop = when {
                total <= 0 || lengths.isEmpty() -> null
                repeat == QuranAudio.Repeat.SURAH -> 0f..1f
                repeat == QuranAudio.Repeat.AYAH -> {
                    val from = lengths.take(inSurah).sum().toFloat() / total
                    from..((from + (lengths.getOrElse(inSurah) { 0L }.toFloat() / total)).coerceAtMost(1f))
                }
                else -> null
            }
            QuranSeekBar(position, total, n.playing, onSeek = ::seek, loop = loop)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
                    Text(clock(position), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, bypassNumerals = true)
                    Spacer(Modifier.weight(1f))
                    Text("-" + clock((total - position).coerceAtLeast(0)), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, bypassNumerals = true)
                }
            }

            // Kontrol utama: kecepatan · sebelumnya · putar/jeda · berikutnya · antrean.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(56.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                val speeds = listOf(0.75f, 1f, 1.25f, 1.5f)
                                val at = speeds.indexOfFirst { it == speed }
                                QuranAudio.setSpeed(speeds[(at + 1).mod(speeds.size)])
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            (if (speed == 1f) "1" else speed.toString().trimEnd('0').trimEnd('.')) + "×",
                            color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                    RoundGlass(Icons.Filled.SkipPrevious, "Sebelumnya") { QuranAudio.previous() }
                    Box(
                        Modifier.size(82.dp).clip(CircleShape).background(Color.White)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                QuranAudio.togglePause()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (n.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            if (n.playing) "Jeda" else "Putar",
                            tint = Color(0xFF12312B), modifier = Modifier.size(42.dp),
                        )
                    }
                    RoundGlass(Icons.Filled.SkipNext, "Berikutnya") { QuranAudio.next() }
                    RoundGlass(Icons.AutoMirrored.Filled.FormatListBulleted, "Antrean") { showQueue = true }
                }
            }

            // Baris bawah: volume · ayat · suara latar · ulang.
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomAction(Icons.Filled.VolumeUp, "Volume") { showVolume = true }
                BottomAction(Icons.Outlined.MenuBook, "Ayat") {
                    modeOverride = if (mode == PlayerMode.LIRIK) PlayerMode.STANDAR else PlayerMode.LIRIK
                }
                BottomAction(natureIcon(natureSelected?.id), "Suara latar") { showNature = true }
                BottomAction(
                    if (repeat == QuranAudio.Repeat.AYAH) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                    "Ulang",
                ) { showRepeat = true }
            }
        }
    }

    if (showNature) {
        NatureSheet(onDismiss = { showNature = false })
    }
    if (showVolume) {
        VolumePanel(onDismiss = { showVolume = false })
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
    if (showRepeat) {
        val sky = LocalSky.current
        GlassDialog(onDismiss = { showRepeat = false }, title = "Pengulangan", dismissLabel = "Tutup") {
            listOf(
                Triple(QuranAudio.Repeat.OFF, "Tanpa ulang", "Bacaan berjalan sampai selesai"),
                Triple(QuranAudio.Repeat.AYAH, "Ulang ayat", "Ayat yang sama berulang, untuk menghafal"),
                Triple(QuranAudio.Repeat.SURAH, "Ulang surah", "Surah mulai lagi dari awal saat selesai"),
            ).forEach { (m, title, sub) ->
                val on = repeat == m
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(if (on) sky.ink.copy(alpha = 0.12f) else Color.Transparent)
                        .clickable { QuranAudio.setRepeat(m); showRepeat = false }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(title, color = sky.ink, fontSize = 17.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium)
                        Text(sub, color = sky.inkSoft, fontSize = 13.sp)
                    }
                    if (on) Icon(Icons.Filled.Check, null, tint = sky.ink)
                }
            }
        }
    }
    if (showQueue) {
        val sky = LocalSky.current
        val choices = (if (reciter.wholeSurah) (1..114).filter { reciter.has(it) } else downloaded)
            .filterNot { it in queue }
        GlassDialog(onDismiss = { showQueue = false }, title = "Lanjut Memutar", dismissLabel = "Tutup") {
            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState())) {
                if (queue.isEmpty()) {
                    Text("Antrean masih kosong.", color = sky.inkSoft, fontSize = 15.sp)
                }
                queue.forEach { s ->
                    val current = s == now?.surah
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(if (current) sky.ink.copy(alpha = 0.12f) else Color.Transparent)
                            .clickable { QuranAudio.playSurahInQueue(s) }
                            .padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (current) {
                            Icon(Icons.Filled.PlayArrow, null, tint = sky.ink, modifier = Modifier.size(18.dp))
                        } else {
                            Text("$s", color = sky.inkSoft, fontSize = 13.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                name(s), color = sky.ink, fontSize = 17.sp,
                                fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
                            )
                            Text(arabicName(s), color = sky.inkSoft, fontSize = 14.sp)
                        }
                        if (queue.size > 1) {
                            Icon(
                                Icons.Filled.Close, "Hapus dari antrean", tint = sky.inkSoft,
                                modifier = Modifier.clip(CircleShape)
                                    .clickable { QuranAudio.removeFromQueue(s) }
                                    .padding(12.dp).size(18.dp),
                            )
                        } else Spacer(Modifier.height(42.dp))
                    }
                }
                if (choices.isNotEmpty()) {
                    Text(
                        "Tambah surah", color = sky.inkSoft, fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 14.dp, bottom = 4.dp, start = 4.dp),
                    )
                    choices.forEach { s ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    scope.launch {
                                        runCatching { QuranAudio.enqueue(context, reciter, s, name(s)) }
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Add, null, tint = sky.ink, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(name(s), color = sky.ink, fontSize = 17.sp, modifier = Modifier.weight(1f))
                            Text(arabicName(s), color = sky.inkSoft, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassCircle(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(46.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(23.dp)) }
}

@Composable
private fun RoundGlass(icon: ImageVector, label: String, onClick: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier.size(58.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick()
            },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = Color.White, modifier = Modifier.size(30.dp)) }
}

@Composable
private fun BottomAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(16.dp)).clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, label, tint = Color.White, modifier = Modifier.size(25.dp))
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun natureIcon(id: String?): ImageVector = when (id) {
    "rain" -> Icons.Outlined.WaterDrop
    "forest" -> Icons.Outlined.Forest
    "waves" -> Icons.Outlined.Waves
    "thunder" -> Icons.Outlined.Thunderstorm
    "fire" -> Icons.Outlined.LocalFireDepartment
    "river" -> Icons.Outlined.Waves
    "wind" -> Icons.Outlined.Cloud
    "night" -> Icons.Outlined.Nightlight
    else -> Icons.Outlined.LocalFlorist
}

/** Sheet suara latar: grid 3 kolom, "Tidak ada" + 8 suara, label Indonesia. */
@Composable
private fun NatureSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val sky = LocalSky.current
    val haptic = LocalHapticFeedback.current
    val selected by NatureSounds.selected.collectAsState()
    GlassDialog(
        onDismiss = onDismiss,
        title = "Suara latar",
        subtitle = "Berbunyi bersama murotal; jeda murotal, suara latar ikut diam.",
        dismissLabel = "Tutup",
    ) {
        val cells: List<NatureSound?> = listOf(null) + NatureSounds.ALL
        cells.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { sound ->
                    val on = selected?.id == sound?.id
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                            .background(if (on) sky.accent.copy(alpha = 0.25f) else sky.ink.copy(alpha = 0.07f))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (sound == null || on) NatureSounds.stop()
                                else NatureSounds.play(context, sound)
                            }
                            .padding(vertical = 16.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                if (sound == null) Icons.Outlined.DarkMode else natureIcon(sound.id),
                                null, tint = sky.ink, modifier = Modifier.size(30.dp),
                            )
                            if (on) {
                                Icon(
                                    Icons.Filled.Check, null, tint = sky.accent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            sound?.nameId ?: "Tidak ada", color = sky.ink, fontSize = 13.sp,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center, lineHeight = 16.sp, maxLines = 2,
                        )
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(10.dp))
        }
        Text(
            "Suara-suara ini gratis berlisensi CC0 dan sudah ada di dalam aplikasi, jadi bisa tanpa internet.",
            color = sky.inkSoft, fontSize = 12.5.sp, lineHeight = 17.sp,
        )
    }
}

/** Panel volume: dua slider terpisah, Al-Qur'an dan suara latar. */
@Composable
private fun VolumePanel(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val sky = LocalSky.current
    val murotalVolume by QuranAudio.volume.collectAsState()
    val natureVolume by NatureSounds.volume.collectAsState()
    LaunchedEffect(Unit) {
        NatureSounds.load(context)
        QuranAudio.loadVolume(context)
    }
    GlassDialog(onDismiss = onDismiss, title = "Volume", dismissLabel = "Tutup") {
        Text("Al-Qur'an", color = sky.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = murotalVolume,
            onValueChange = { QuranAudio.setVolume(context, it) },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = sky.ink, activeTrackColor = sky.accent,
                inactiveTrackColor = sky.ink.copy(alpha = 0.18f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text("Suara latar", color = sky.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = natureVolume,
            onValueChange = { NatureSounds.setVolume(context, it) },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = sky.ink, activeTrackColor = sky.accent,
                inactiveTrackColor = sky.ink.copy(alpha = 0.18f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun clock(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60)
    else "%d:%02d".format(s / 60, s % 60)
}

/**
 * Latar alam bergerak lambat, digambar Canvas: gradasi langit, siluet gunung,
 * awan melayang, dan unsur sesuai suara latar terpilih (hujan miring, ombak,
 * bintang malam, bara api, garis angin). Tanpa gambar luar; berhenti bergerak
 * saat tidak ada yang berbunyi.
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

        // Bintang / kunang-kunang malam.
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
                // Kunang-kunang hijau kekuningan di antara pepohonan.
                for (i in 0 until 22) {
                    val x = ((i * 113.1f) % 100f) / 100f * w + 14f * sin(t * 0.5f + i * 2f)
                    val y = h * 0.55f + ((i * 67.9f) % 35f) / 100f * h + 10f * sin(t * 0.8f + i)
                    val a = 0.25f + 0.30f * (0.5f + 0.5f * sin(t * 1.1f + i * 1.3f))
                    drawCircle(Color(0xFFD8F79A).copy(alpha = a), 2.8f, Offset(x, y))
                }
            }
        }

        // Peredup bawah supaya kontrol selalu terbaca.
        drawRect(
            Brush.verticalGradient(
                listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f)),
                startY = h * 0.55f, endY = h,
            ),
        )
    }
}

/**
 * Sampul logo Hafizh Hub sebagai visualizer: pilar-pilarnya mengikuti suara
 * qari saat berbunyi dan kembali ke bentuk logo saat jeda.
 */
@Composable
fun EmranCover(playing: Boolean, modifier: Modifier = Modifier) {
    val bands by io.github.sammynashed.emran.data.audio.RecitationLevels.levels.collectAsState()
    val isPlaying by rememberUpdatedState(playing)
    val order = intArrayOf(4, 2, 1, 0, 3)
    val h = remember { FloatArray(5) { 1f } }
    var frame by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            var moving = false
            for (i in 0 until 5) {
                val raw = bands.getOrElse(order[i]) { 0f }
                val level = Math.pow(
                    ((raw - GATE) / (1f - GATE)).coerceIn(0f, 1f).toDouble(), 0.85,
                ).toFloat()
                val target = if (isPlaying) FLOOR + (1f - FLOOR) * level else 1f
                val rate = when {
                    !isPlaying -> 0.07f
                    target > h[i] -> 0.14f
                    else -> 0.07f
                }
                val step = (target - h[i]) * rate
                if (kotlin.math.abs(step) > 0.0004f) moving = true
                h[i] += step
            }
            if (moving) { frame++; withFrameNanos { } } else delay(120)
        }
    }
    Canvas(modifier) {
        @Suppress("UNUSED_EXPRESSION") frame
        drawEmranMark(center, size.minDimension) { i -> h[i] }
    }
}

private const val FLOOR = 0.08f
private const val GATE = 0.22f

/** Bilah geser posisi: bagian terputar berupa gelombang lembut di atas latar. */
@Composable
fun QuranSeekBar(
    positionMs: Long,
    durationMs: Long,
    playing: Boolean,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    loop: ClosedFloatingPointRange<Float>? = null,
) {
    var drag by remember { mutableStateOf<Float?>(null) }
    val amp by animateFloatAsState(if (playing && drag == null) 1f else 0f, tween(450), label = "amp")
    var phase by remember { mutableFloatStateOf(0f) }
    val moving by rememberUpdatedState(amp > 0f)
    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        var last = 0L
        while (true) withFrameNanos { n ->
            if (last != 0L && moving) {
                phase = (phase + (n - last) / 1e9f * 2f * PI.toFloat() * 0.9f) % (2f * PI.toFloat())
            }
            last = n
        }
    }
    val duration by rememberUpdatedState(durationMs)
    val seek by rememberUpdatedState(onSeek)
    val frac = drag ?: if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Canvas(
            modifier.fillMaxWidth().height(44.dp)
                .pointerInput(Unit) {
                    detectTapGestures { o ->
                        if (duration > 0) seek(((o.x / size.width).coerceIn(0f, 1f) * duration).toLong())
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
            val stroke = 4.dp.toPx()
            val pad = 10.dp.toPx()
            val mid = size.height / 2
            val w = size.width - pad * 2
            val x = pad + w * frac
            val gap = 6.dp.toPx()
            val waveLen = 30.dp.toPx()
            val a = 3.5.dp.toPx() * amp
            loop?.let { l ->
                val x0 = pad + w * l.start
                val x1 = maxOf(pad + w * l.endInclusive, x0 + 4.dp.toPx())
                val bh = 18.dp.toPx()
                drawRoundRect(
                    Color.White.copy(alpha = 0.22f), Offset(x0, mid - bh / 2),
                    Size(x1 - x0, bh), CornerRadius(bh / 2),
                )
            }
            if (x + gap < size.width - pad) {
                drawLine(
                    Color.White.copy(alpha = 0.35f), Offset(x + gap, mid),
                    Offset(size.width - pad, mid), stroke, StrokeCap.Round,
                )
            }
            if (x - gap > pad) {
                val path = Path()
                var px = pad
                path.moveTo(px, mid)
                while (px <= x - gap) {
                    val ease = ((px - pad) / (waveLen / 2)).coerceAtMost(1f)
                    path.lineTo(px, mid + sin((px / waveLen) * 2f * PI.toFloat() - phase) * a * ease)
                    px += 2f
                }
                drawPath(path, SolidColor(Color.White), style = Stroke(stroke, cap = StrokeCap.Round))
            }
            val tw = (if (drag != null) 8 else 6).dp.toPx()
            val th = 24.dp.toPx()
            drawRoundRect(Color.White, Offset(x - tw / 2, mid - th / 2), Size(tw, th), CornerRadius(tw / 2))
        }
    }
}
