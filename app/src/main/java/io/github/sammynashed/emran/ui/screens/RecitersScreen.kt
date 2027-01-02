package io.github.sammynashed.emran.ui.screens

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.QariPhoto
import io.github.sammynashed.emran.data.QariPhotos
import io.github.sammynashed.emran.data.QuranChapter
import io.github.sammynashed.emran.data.audio.AudioDownloadWorker
import io.github.sammynashed.emran.data.audio.AudioStore
import io.github.sammynashed.emran.data.audio.Mp3Quran
import io.github.sammynashed.emran.data.audio.Mp3Recitation
import io.github.sammynashed.emran.data.audio.Mp3Reciter
import io.github.sammynashed.emran.data.audio.QuranAudio
import io.github.sammynashed.emran.data.audio.Reciter
import io.github.sammynashed.emran.data.audio.Reciters
import io.github.sammynashed.emran.data.repository.QuranRepository
import io.github.sammynashed.emran.ui.design.GlassDialog
import io.github.sammynashed.emran.ui.design.InnerPage
import io.github.sammynashed.emran.ui.design.LocalOpenSky
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.QariAvatar
import io.github.sammynashed.emran.ui.design.rememberQariPhoto
import io.github.sammynashed.emran.ui.design.SkyStage
import io.github.sammynashed.emran.ui.design.Space
import io.github.sammynashed.emran.ui.design.ValleyScene
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.localization.LocalAppLanguage
import io.github.sammynashed.emran.ui.localization.Text
import kotlinx.coroutines.launch

/**
 * Halaman Qari, tata letaknya mengikuti patokan Quranify pilihan Riki (27 Des 2026):
 * judul besar, pill "Cari qari", kartu "Qari pilihan" berisi 3 foto lingkaran
 * seragam sama besar, kartu "Qari acak" tombol Coba, "Favorit Anda" + Lihat semua
 * berupa grid foto+nama (lencana BARU untuk qari dari katalog MP3Quran), lalu qari
 * bawaan dan katalog MP3Quran. Ketuk qari membuka detailnya (foto besar, negara,
 * acak/Putar/bintang, bio, daftar surah), dan dari detail bisa membuka sheet biodata.
 *
 * Klaim "populer bulan ini" tidak dikarang: kartu atas berlabel jujur "Qari pilihan"
 * dan isinya qari yang sedang dipilih + favorit pengguna sendiri. Tidak ada mini
 * player — pemutar tetap satu, dibuka lewat tombol Putar/ketuk surah.
 *
 * Foto qari terkenal dari Wikimedia Commons berlisensi bebas ([QariPhotos]) dengan
 * kredit di detail/biodata/pemutar. SEMUA qari ditampilkan — bawaan dan seluruh
 * katalog MP3Quran: yang berfoto memakai fotonya (di-preload + cache disk/memori
 * [rememberQariPhoto]), yang tidak memakai avatar inisial rapi, bukan headset.
 * Semua lingkaran qari satu ukuran seragam per baris/grid dan selalu persegi
 * (tidak oval). Pencarian qari hanya satu, pill di atas. Detail qari
 * tidak memakai foto sebagai latar: latarnya wallpaper dinamis Sky/Valley seperti
 * beranda, foto qari tampil sebagai lingkaran. Putar selalu streaming dulu;
 * unduh hanya opsi eksplisit (ikon/menu unduh), tidak pernah otomatis.
 */

// Kurva gerak navigasi Emran yang sama dengan NavHost (slide+fade 320ms);
// salinan di sini karena NavEase di MainActivity private.
private val QariNavEase = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

// Palet gelap patokan di atas wallpaper Sky/Valley (latar halaman tidak dicat opak).
private val QariBg = Color.Transparent
private val QariCard = Color.White.copy(alpha = 0.08f)
private val QariCardSoft = Color.White.copy(alpha = 0.12f)
// Lembar Qari mengikuti halaman Al-Qur'an: tanpa cat hitam pekat, isi duduk
// langsung di atas lukisan lembah zamrud host (SkyHost/InnerPage). Permukaan
// pencarian kaca hijau transparan seperti QuranSearchField.
private val QariSearch = Color.White.copy(alpha = 0.10f)
private val QariInk = Color.White
private val QariInkSoft = Color.White.copy(alpha = 0.62f)
private val QariBlue = Color(0xFFFFD9A8)
private val QariGreen = Color(0xFF8FD6A4)
private val QariYellow = Color(0xFFFFD34D)

/**
 * Lingkaran qari yang selalu persegi: kotak [size]×[size] di-clip lingkaran, jadi
 * avatar tidak pernah oval walau kolomnya sempit. Foto termuat dari cache
 * [QariAvatar]; selagi belum ada/gagal, fallback inisial gradasi yang rapi.
 */
@Composable
private fun QariCircle(name: String, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(size).aspectRatio(1f).clip(CircleShape)
            .background(QariCardSoft),
        contentAlignment = Alignment.Center,
    ) {
        QariAvatar(name, size)
    }
}

/** Kerangka baris qari selagi katalog diambil: isi segera, bukan layar hitam kosong. */
@Composable
private fun QariSkeletonRows(label: String) {
    Column(Modifier.fillMaxWidth().padding(top = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(color = QariInk, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
            Spacer(Modifier.width(10.dp))
            Text(label, color = QariInkSoft, fontSize = 14.sp)
        }
        repeat(3) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f)))
                Spacer(Modifier.width(14.dp))
                Box(
                    Modifier.fillMaxWidth(0.5f).height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.14f)),
                )
            }
        }
    }
}

/** Satu qari yang bisa dibuka detailnya: bawaan aplikasi atau katalog MP3Quran. */
private sealed interface QariTarget {
    val nameLatin: String
    val nameAr: String
    /** Kunci favorit di SharedPreferences `fav_qari_codes`. */
    val favKey: String
    val fromCatalog: Boolean

    data class BuiltIn(val reciter: Reciter) : QariTarget {
        override val nameLatin get() = reciter.en
        override val nameAr get() = reciter.ar
        override val favKey get() = reciter.id
        override val fromCatalog get() = false
    }

    data class Catalog(val reciter: Mp3Reciter) : QariTarget {
        override val nameLatin get() = reciter.nameLatin
        override val nameAr get() = reciter.nameAr
        override val favKey get() = reciter.code
        override val fromCatalog get() = true
    }
}

/** Tanggal Hijriah hari ini dalam Bahasa Indonesia, untuk kanan atas hero Qari. */
private fun hijriTodayId(): String {
    val months = listOf(
        "Muharam", "Safar", "Rabiulawal", "Rabiulakhir", "Jumadilawal", "Jumadilakhir",
        "Rajab", "Syakban", "Ramadan", "Syawal", "Zulkaidah", "Zulhijah",
    )
    val h = java.time.chrono.HijrahDate.now()
    val day = h.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
    val month = h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)
    val year = h.get(java.time.temporal.ChronoField.YEAR)
    return "$day ${months.getOrElse(month - 1) { "" }} $year H"
}

/** Garis putus-putus pemisah, pola halaman Al-Qur'an. */
@Composable
private fun DashedDivider() {
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(1.dp)) {
        val dash = 8.dp.toPx()
        val gap = 7.dp.toPx()
        var x = 0f
        while (x < size.width) {
            drawLine(
                Color.White.copy(alpha = 0.16f),
                androidx.compose.ui.geometry.Offset(x, 0f),
                androidx.compose.ui.geometry.Offset(minOf(x + dash, size.width), 0f),
                strokeWidth = 1.dp.toPx(),
            )
            x += dash + gap
        }
    }
}

/** Satu item daftar Qari di atas lembah zamrud host, pola halaman Al-Qur'an:
 * tanpa lembar hitam pekat, wallpaper memudar menyatu di belakang isi. */
@Composable
private fun SheetBox(content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .padding(horizontal = Space.screen),
    ) { content() }
}

private fun loadFavKeys(context: Context): List<String> =
    context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE)
        .getString("fav_qari_codes", "").orEmpty()
        .split(",").map { it.trim() }.filter { it.isNotBlank() }

private fun saveFavKeys(context: Context, keys: List<String>) {
    context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE)
        .edit().putString("fav_qari_codes", keys.joinToString(",")).apply()
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecitersScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenPlayer: () -> Unit = {},
) {
    val lang = LocalAppLanguage.current
    val ar = lang == "ar"
    fun t(arText: String, enText: String, idText: String) = when (lang) {
        "ar" -> arText; "id" -> idText; else -> enText
    }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var chosen by remember { mutableStateOf(Reciters.chosen(context).id) }
    var playing by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    val changes by AudioStore.changes.collectAsState()
    var confirmWhole by remember { mutableStateOf<Reciter?>(null) }
    var confirmDelete by remember { mutableStateOf<Reciter?>(null) }
    var query by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf<QariTarget?>(null) }
    var favKeys by remember { mutableStateOf(loadFavKeys(context)) }
    var showAllFavs by remember { mutableStateOf(false) }
    var catalog by remember { mutableStateOf<List<Mp3Reciter>>(emptyList()) }
    var catalogLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        runCatching { Mp3Quran.reciters(context) }
            .onSuccess { catalog = it.reciters }
            .onFailure { catalog = emptyList() }
        catalogLoaded = true
    }

    fun toggleFav(key: String) {
        favKeys = if (key in favKeys) favKeys - key else favKeys + key
        saveFavKeys(context, favKeys)
    }

    fun stop() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        playing = null
    }
    fun togglePreview(r: Reciter) {
        if (playing == r.id) { stop(); return }
        stop()
        runCatching {
            context.assets.openFd(r.previewAsset).use { fd ->
                val mp = MediaPlayer()
                mp.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                mp.setOnCompletionListener { if (player === mp) stop() }
                mp.prepare()
                mp.start()
                player = mp
                playing = r.id
            }
        }
    }
    DisposableEffect(Unit) { onDispose { runCatching { player?.release() } } }

    // Detail qari menggantikan halaman daftar (satu layar, tombol kembali ke daftar).
    detail?.let { target ->
        BackHandler { detail = null }
        QariDetail(
            target = target,
            isFavorite = target.favKey in favKeys,
            onToggleFavorite = { toggleFav(target.favKey) },
            onBack = { detail = null },
            onOpenPlayer = onOpenPlayer,
            onWhole = { confirmWhole = it },
            onChosen = { chosen = it },
            modifier = modifier,
        )
        QariConfirmDialogs(
            confirmWhole, confirmDelete, ar,
            onDismissWhole = { confirmWhole = null },
            onDismissDelete = { confirmDelete = null },
        )
        return
    }

    // SEMUA qari tampil (pencarian, pilihan, acak, favorit, daftar, katalog):
    // bawaan + seluruh katalog MP3Quran. Yang tanpa foto avatarnya inisial rapi.
    val builtIns = Reciters.ALL.map { QariTarget.BuiltIn(it) }
    val catalogTargets = catalog.map { QariTarget.Catalog(it) }
    val allTargets = builtIns + catalogTargets
    fun resolveFav(key: String): QariTarget? =
        allTargets.firstOrNull { it.favKey == key }
    val favorites = favKeys.mapNotNull { resolveFav(it) }
    val chosenTarget = allTargets.firstOrNull {
        (it is QariTarget.BuiltIn && it.reciter.id == chosen) ||
            (it is QariTarget.Catalog && chosen.startsWith("mp3quran_" + it.reciter.code.replace('-', '_') + "_"))
    }
    // Kartu atas: qari terpilih + favorit sendiri, dilengkapi qari bawaan.
    val picks = buildList {
        chosenTarget?.let { add(it) }
        favorites.forEach { if (it !in this) add(it) }
        builtIns.forEach { if (size < 3 && it !in this) add(it) }
    }.take(3)
    val searching = query.isNotBlank()
    val results = if (!searching) emptyList() else allTargets.filter {
        it.nameLatin.contains(query, ignoreCase = true) || it.nameAr.contains(query)
    }.take(300)

    // Preload foto qari yang akan terlihat (pilihan, favorit, bawaan) supaya
    // lingkaran langsung berisi foto, bukan inisial dulu baru berganti.
    val preloadUrls = remember(picks, favorites, builtIns) {
        (picks + favorites + builtIns)
            .mapNotNull { QariPhotos.forName(it.nameLatin)?.photoUrl }
            .distinct()
    }
    preloadUrls.forEach { url -> key(url) { rememberQariPhoto(url) } }

    // Perilaku scroll meniru menu Al-Qur'an (QuranHome): satu LazyColumn layar
    // penuh, hero wallpaper jadi item pertama yang tergulir menyusut ke atas,
    // lalu lembar gelap mengambil alih layar penuh. Saat sudah scroll jauh
    // (atau sedang mencari) InnerPage menurunkan kamera wallpaper host seperti
    // di Al-Qur'an. Tanpa tombol kembali di daftar Qari (full screen, perintah
    // Riki 2 Jan 2027); kembali lewat navigasi bawah/gesture sistem.
    val listState = rememberLazyListState()
    val farPx = with(androidx.compose.ui.platform.LocalDensity.current) { 90.dp.roundToPx() }
    val low by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                listState.firstVisibleItemScrollOffset > farPx
        }
    }
    if (low || searching) InnerPage()
    LaunchedEffect(searching) { if (searching) listState.scrollToItem(1) }

    Box(modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            state = listState,
        ) {
            // Hero wallpaper malam host (sama beranda/Al-Qur'an): tanggal
            // Hijriah kanan atas, judul besar tipis, subjudul, pill Putar acak.
            item(key = "hero") {
                Column(
                    Modifier.fillMaxWidth().statusBarsPadding()
                        .padding(horizontal = Space.screen, vertical = 10.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.weight(1f))
                        Text(hijriTodayId(), color = QariInkSoft, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Text(
                        t("القرّاء", "Reciters", "Qari"),
                        color = QariInk, fontSize = 52.sp, fontWeight = FontWeight.Light,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Text(
                        t("استمع إلى قرّائك المفضلين", "Listen to your favourite reciters", "Dengarkan murottal dari qari pilihan Anda"),
                        color = QariInkSoft, fontSize = 15.sp,
                    )
                    Row(
                        Modifier.padding(top = 14.dp, bottom = 16.dp).clip(RoundedCornerShape(50))
                            .background(Color.White)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val pool = allTargets.ifEmpty { builtIns }
                                detail = pool.random()
                            }
                            .padding(horizontal = 22.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Shuffle, null, tint = Color.Black, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(t("تشغيل عشوائي", "Play random", "Putar acak"), color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            // Pencarian menempel paling atas lembar gelap saat scroll: sudut
            // atas membulat saat di posisi awal, persegi saat sudah menempel
            // jadi layar penuh.
            stickyHeader(key = "search") {
                Box(
                    Modifier.fillMaxWidth()
                        .clip(
                            if (low) RoundedCornerShape(0.dp)
                            else RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                        )
                        .background(LocalSky.current.ground.copy(alpha = 0.96f))
                        .then(if (low) Modifier.statusBarsPadding() else Modifier)
                        .padding(horizontal = Space.screen),
                ) {
                // Satu pill pencarian saja di lembar gelap.
                Row(
                    Modifier.fillMaxWidth().padding(top = if (low) 6.dp else 10.dp, bottom = 10.dp).height(54.dp)
                        .clip(RoundedCornerShape(27.dp))
                        .background(QariSearch)
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(27.dp))
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Search, null, tint = QariInkSoft, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                t("ابحث عن اسم القارئ", "Search reciter name", "Cari nama qari"),
                                color = QariInkSoft, fontSize = 17.sp,
                            )
                        }
                        BasicTextField(
                            value = query, onValueChange = { query = it }, singleLine = true,
                            textStyle = TextStyle(color = QariInk, fontSize = 17.sp, fontFamily = io.github.sammynashed.emran.ui.theme.ReadexFontFamily),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(QariInk),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            Icons.Filled.Close, t("مسح", "Clear", "Bersihkan"),
                            tint = QariInkSoft,
                            modifier = Modifier.size(20.dp).clickable { query = "" },
                        )
                    }
                }
                }
            }

            if (!catalogLoaded && !searching) {
                item(key = "catalog-skeleton") {
                  SheetBox {
                    QariSkeletonRows(
                        t("جارٍ جلب قائمة القرّاء…", "Fetching the reciter list…", "Mengambil daftar qari…"),
                    )
                  }
                }
            }

            if (searching) {
                item(key = "results-label") {
                  SheetBox {
                    Text(
                        t("${results.size} قارئًا", "${results.size} reciters", "${results.size} qari ditemukan"),
                        color = QariInkSoft, fontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 6.dp),
                    )
                  }
                }
                items(results, key = { it.favKey + it.nameLatin }) { target ->
                    QariRow(
                        target = target,
subtitle = "",
                        ar = ar,
                    ) { detail = target }
                }
            } else {
                // Kartu Qari pilihan: 3 lingkaran seragam sama besar.
                if (picks.size == 3) item(key = "picks") {
                  SheetBox {
                    Column(
                        Modifier.glassEntrance(2).fillMaxWidth().padding(top = 22.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                t("قرّاء مختارون", "Chosen reciters", "Qari pilihan"),
                                color = QariInk, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                t("عرض الكل", "See all", "Lihat semua"),
                                color = QariBlue, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                                modifier = Modifier.clickable { query = " " }.padding(vertical = 8.dp, horizontal = 4.dp),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        // Tiga lingkaran SERAGAM sama besar (tengah tidak lebih
                        // besar, tidak oval inisial): ukuran dibatasi lebar kolom
                        // sepertiga kartu dikurangi padding, jadi selalu persegi
                        // juga di HP sempit.
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            val circleSize = minOf(96.dp, maxWidth / 3 - 12.dp)
                                .coerceAtLeast(56.dp)
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                picks.forEach { target ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f)
                                                .clickable { detail = target }
                                                .padding(horizontal = 4.dp),
                                        ) {
                                            QariCircle(target.nameLatin, circleSize)
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                if (ar) target.nameAr else target.nameLatin,
                                                color = QariInk, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                            Text(
                                                QariPhotos.forName(target.nameLatin)?.let { if (ar) it.countryEn else it.countryId } ?: "",
                                                color = QariInkSoft, fontSize = 12.sp,
                                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        DashedDivider()
                    }
                  }
                }

                // Favorit Anda + Lihat semua, grid foto+nama+lencana BARU.
                item(key = "favs-head") {
                  SheetBox {
                    Column {
                    Row(
                        Modifier.glassEntrance(4).fillMaxWidth().padding(top = 30.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Star, null, tint = QariYellow, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            t("المفضلة لديك", "Your favourites", "Favorit Anda"),
                            color = QariInk, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        if (favorites.size > 6) {
                            Text(
                                if (showAllFavs) t("إخفاء", "Show less", "Sembunyikan")
                                else t("عرض الكل", "See all", "Lihat semua"),
                                color = QariBlue, fontSize = 16.sp, fontWeight = FontWeight.Medium,
                                modifier = Modifier.clickable { showAllFavs = !showAllFavs }
                                    .padding(vertical = 6.dp),
                            )
                        }
                    }
                    if (favorites.isEmpty()) {
                        Text(
                            t(
                                "اضغط النجمة في صفحة القارئ لإضافته إلى المفضلة.",
                                "Tap the star on a reciter's page to add them here.",
                                "Ketuk bintang di halaman detail qari untuk menambahkannya ke favorit.",
                            ),
                            color = QariInkSoft, fontSize = 15.sp, lineHeight = 21.sp,
                        )
                    }
                    }
                  }
                }
                val shownFavs = if (showAllFavs) favorites else favorites.take(6)
                items(shownFavs.chunked(3), key = { row -> row.joinToString { it.favKey } }) { row ->
                    Row(Modifier.glassEntrance(4).fillMaxWidth().padding(horizontal = Space.screen).padding(bottom = 20.dp)) {
                        row.forEach { target ->
                            QariGridCell(target, ar, Modifier.weight(1f)) { detail = target }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }

                // Semua qari: bawaan + katalog MP3Quran di bawahnya.
                item(key = "builtin-head") {
                  SheetBox {
                    Column {
                    Text(
                        t("كل القرّاء", "All reciters", "Semua qari") + if (catalog.isNotEmpty()) " · ${builtIns.size + catalog.size}" else "",
                        color = QariInk, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.glassEntrance(5).padding(top = 16.dp, bottom = 4.dp),
                    )
                    Text(
                        t("قرّاء التطبيق", "Built-in reciters", "Qari bawaan"),
                        color = QariInk, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.glassEntrance(5).padding(top = 16.dp, bottom = 4.dp),
                    )
                    Text(
                        t(
                            "اسمع الفاتحة بصوت كل قارئ، ثم اختر صوتك",
                            "Hear Al-Fatiha in each voice, then pick yours",
                            "Dengarkan Al-Fatihah dari tiap qari, lalu pilih qari Anda",
                        ),
                        color = QariInkSoft, fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    }
                  }
                }
                items(builtIns, key = { it.reciter.id }) { target ->
                    val r = target.reciter
                    val isChosen = chosen == r.id
                    val surahsHere = remember(changes, r) { AudioStore.installedSurahs(context, r.id).size }
                    val progressFlow = remember(r) { AudioDownloadWorker.progress(context, r) }
                    val progress by progressFlow.collectAsState(initial = null)
                    Column(Modifier.fillMaxWidth().padding(horizontal = Space.screen)) {
                        Row(
                            Modifier.glassEntrance(6).fillMaxWidth().heightIn(min = 72.dp)
                                .clickable { detail = target }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            QariCircle(r.en, 52.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (ar) r.ar else r.en,
                                    color = QariInk, fontSize = 18.sp, lineHeight = 24.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                if (isChosen) {
                                    Text(
                                        t("قارئك", "Your reciter", "Qari Anda"),
                                        color = QariInkSoft, fontSize = 14.sp, lineHeight = 19.sp,
                                    )
                                }
                                if (r.wholeSurah) {
                                    Text(
                                        if (r.surahCount < 114) {
                                            t(
                                                "${r.surahCount} سورة · تُتلى السورة كاملة بلا تظليل للآيات",
                                                "${r.surahCount} surahs · plays whole surahs, no ayah marking",
                                                "${r.surahCount} surah · diputar utuh per surah, tanpa penanda ayat",
                                            )
                                        } else {
                                            t(
                                                "تُتلى السورة كاملة بلا تظليل للآيات",
                                                "Plays whole surahs, no ayah marking",
                                                "Diputar utuh per surah, tanpa penanda ayat",
                                            )
                                        },
                                        color = QariInkSoft, fontSize = 12.5.sp, lineHeight = 17.sp,
                                    )
                                }
                            }
                            if (isChosen) {
                                Icon(Icons.Filled.Check, null, tint = QariInk, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(6.dp))
                            }
                            Box(
                                Modifier.size(48.dp).clip(CircleShape).background(QariCardSoft)
                                    .clickable { togglePreview(r) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    if (playing == r.id) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    t("استماع", "Preview", "Dengarkan contoh"),
                                    tint = QariInk, modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        if (isChosen || surahsHere > 0 || progress != null) {
                            ReciterStorage(
                                r, ar, surahsHere, progress,
                                onWhole = { confirmWhole = r },
                                onDelete = { confirmDelete = r },
                            )
                        }
                    }
                }

                // Katalog MP3Quran: ratusan qari tambahan, streaming atau unduh per surah.
                item(key = "catalog") {
                  SheetBox {
                    Mp3QuranCatalog(
                        chosenId = chosen,
                        onChoose = { chosen = it.id },
                        onWhole = { confirmWhole = it },
                        onDelete = { confirmDelete = it },
                        onOpenDetail = { detail = QariTarget.Catalog(it) },
                        dark = true,
                    )
                  }
                }
            }
            item(key = "sheet-bottom") {
                Box(Modifier.fillMaxWidth().height(140.dp))
            }
        }
    }

    QariConfirmDialogs(
        confirmWhole, confirmDelete, ar,
        onDismissWhole = { confirmWhole = null },
        onDismissDelete = { confirmDelete = null },
    )
}

/** Baris qari hasil pencarian: avatar lingkaran + nama + keterangan. */
@Composable
private fun QariRow(
    target: QariTarget,
    subtitle: String,
    ar: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier.glassEntrance(2).fillMaxWidth()
            .padding(horizontal = Space.screen).heightIn(min = 72.dp)
            .clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QariCircle(target.nameLatin, 52.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (ar) target.nameAr else target.nameLatin,
                color = QariInk, fontSize = 18.sp, fontWeight = FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotEmpty()) Text(subtitle, color = QariInkSoft, fontSize = 14.sp)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
            tint = QariInkSoft, modifier = Modifier.size(24.dp),
        )
    }
}

/** Sel grid favorit: foto lingkaran besar, lencana BARU untuk qari katalog, nama di bawah. */
@Composable
private fun QariGridCell(
    target: QariTarget,
    ar: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(onClick = onClick).padding(horizontal = 4.dp),
    ) {
        Box {
            // Ukuran mengikuti lebar sel (maks 92dp) supaya lingkaran tidak
            // terjepit jadi oval di HP sempit; semua sel grid sama besar.
            BoxWithConstraints {
                QariCircle(target.nameLatin, minOf(92.dp, maxWidth - 8.dp).coerceAtLeast(48.dp))
            }
            if (target.fromCatalog) {
                Box(
                    Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-2).dp)
                        .clip(RoundedCornerShape(50)).background(QariGreen)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text("BARU", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (ar) target.nameAr else target.nameLatin,
            color = QariInk, fontSize = 15.sp, lineHeight = 19.sp,
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Dialog unduh seluruh Al-Qur'an / hapus unduhan, sama seperti sebelumnya. */
@Composable
private fun QariConfirmDialogs(
    confirmWhole: Reciter?,
    confirmDelete: Reciter?,
    ar: Boolean,
    onDismissWhole: () -> Unit,
    onDismissDelete: () -> Unit,
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    fun t(arText: String, enText: String, idText: String) = when (lang) {
        "ar" -> arText; "id" -> idText; else -> enText
    }
    confirmWhole?.let { r ->
        GlassDialog(
            onDismiss = onDismissWhole,
            title = t("القرآن كاملًا بصوت ${r.ar}", "The whole Qur'an by ${r.en}", "Al-Qur'an lengkap suara ${r.en}"),
            confirmLabel = t("نزّل", "Download", "Unduh"),
            onConfirm = {
                AudioDownloadWorker.enqueue(context, r, (1..114).toList())
                onDismissWhole()
            },
            dismissLabel = t("إلغاء", "Cancel", "Batal"),
        ) {
            val size = sizeLabel(AudioStore.wholeQuranBytes(r), ar)
            Text(
                t(
                    "الحجم نحو $size. يُفضَّل التنزيل على شبكة واي فاي. يكمل وحده لو أغلقت التطبيق، ويمكنك إيقافه من هنا.",
                    "About $size. Wi-Fi is best. It carries on if you close the app, and you can stop it here.",
                    "Ukurannya sekitar $size. Sebaiknya unduh memakai Wi-Fi. Unduhan berjalan sendiri walau aplikasi ditutup, dan bisa dihentikan dari sini.",
                ),
                color = LocalSky.current.ink, fontSize = 15.sp, lineHeight = 22.sp,
            )
        }
    }
    confirmDelete?.let { r ->
        GlassDialog(
            onDismiss = onDismissDelete,
            title = t("حذف تلاوة ${r.ar}؟", "Delete ${r.en}'s audio?", "Hapus murotal ${r.en}?"),
            confirmLabel = t("احذف", "Delete", "Hapus"),
            onConfirm = {
                AudioDownloadWorker.cancel(context, r)
                if (QuranAudio.state.value?.reciter == r.id) QuranAudio.stop()
                AudioStore.remove(context, r.id)
                onDismissDelete()
            },
            dismissLabel = t("إلغاء", "Cancel", "Batal"),
        ) {
            val size = sizeLabel(AudioStore.bytesUsed(context, r.id), ar)
            Text(
                t(
                    "تُحذف كل السور المنزّلة بصوته من هاتفك ($size). يمكنك تنزيلها من جديد متى شئت.",
                    "Every surah downloaded in this voice leaves your phone ($size). You can download them again any time.",
                    "Semua surah yang sudah diunduh dengan suara ini dihapus dari HP Anda ($size). Bisa diunduh lagi kapan saja.",
                ),
                color = LocalSky.current.ink, fontSize = 15.sp, lineHeight = 22.sp,
            )
        }
    }
}

/** Arti nama 114 surah dalam bahasa Indonesia (nama baku Kemenag). */
private val SURAH_MEANINGS_ID = listOf(
    "Pembuka", "Sapi Betina", "Keluarga Imran", "Wanita", "Hidangan", "Binatang Ternak",
    "Tempat Tertinggi", "Rampasan Perang", "Pengampunan", "Yunus", "Hud", "Yusuf", "Guruh",
    "Ibrahim", "Hijr", "Lebah", "Memperjalankan Malam Hari", "Gua", "Maryam", "Thaha",
    "Para Nabi", "Haji", "Orang-Orang Mukmin", "Cahaya", "Pembeda", "Para Penyair", "Semut",
    "Kisah-Kisah", "Laba-Laba", "Bangsa Romawi", "Luqman", "Sujud", "Golongan yang Bersekutu",
    "Saba", "Pencipta", "Yasin", "Barisan-Barisan", "Shad", "Rombongan", "Maha Pengampun",
    "Dijelaskan", "Musyawarah", "Perhiasan", "Kabut", "Berlutut", "Bukit Pasir", "Muhammad",
    "Kemenangan", "Kamar-Kamar", "Qaf", "Angin yang Menerbangkan", "Bukit", "Bintang", "Bulan",
    "Maha Pengasih", "Hari Kiamat", "Besi", "Wanita yang Menggugat", "Pengusiran",
    "Wanita yang Diuji", "Barisan", "Jumat", "Orang-Orang Munafik",
    "Hari Dinampakkan Kesalahan", "Talak", "Pengharaman", "Kerajaan", "Pena", "Hari Kiamat",
    "Tempat Naik", "Nuh", "Jin", "Orang yang Berselimut", "Orang yang Berkemul", "Hari Kiamat",
    "Manusia", "Malaikat yang Diutus", "Berita Besar", "Malaikat yang Mencabut", "Bermuka Masam",
    "Penggulungan", "Terbelah", "Orang-Orang yang Curang", "Terbelah", "Gugusan Bintang",
    "Yang Datang di Malam Hari", "Maha Tinggi", "Hari Pembalasan", "Fajar", "Negeri", "Matahari",
    "Malam", "Waktu Duha", "Lapang", "Buah Tin", "Segumpal Darah", "Kemuliaan", "Bukti Nyata",
    "Guncangan", "Kuda Perang yang Berlari Kencang", "Hari Kiamat", "Bermegah-Megahan", "Masa",
    "Pengumpat", "Gajah", "Suku Quraisy", "Barang-Barang yang Berguna", "Nikmat yang Banyak",
    "Orang-Orang Kafir", "Pertolongan", "Sabut", "Ikhlas", "Waktu Subuh", "Manusia",
)

/**
 * Detail qari: TANPA foto latar — latarnya wallpaper dinamis Sky/Valley seperti
 * beranda ([SkyStage] adegan Today, cahaya mengikuti waktu salat), foto qari
 * tampil sebagai lingkaran besar di tengah. Kembali + bagikan lingkaran gelap,
 * nama + negara, tombol acak / Putar putih / bintang, bio singkat dengan
 * "Lainnya", "114 surah direkam" (hanya bila katalog memang 114), daftar surah
 * nomor + nama + Arab + arti Indonesia + unduh per surah (opsi saja).
 * Masuknya slide+fade 320ms kurva navigasi Emran, isinya glassEntrance spring.
 * Ketuk nama/foto atau "Lainnya" membuka sheet biodata.
 */
@Composable
private fun QariDetail(
    target: QariTarget,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
    onWhole: (Reciter) -> Unit,
    onChosen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val ar = lang == "ar"
    fun t(arText: String, enText: String, idText: String) = when (lang) {
        "ar" -> arText; "id" -> idText; else -> enText
    }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val info: QariPhoto? = remember(target.nameLatin) { QariPhotos.forName(target.nameLatin) }
    var showBio by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    val audioChanges by AudioStore.changes.collectAsState()

    // Riwayat qari katalog diambil dari MP3Quran; qari bawaan langsung dikenal.
    var recitations by remember(target) { mutableStateOf<List<Mp3Recitation>?>(null) }
    var recitationIndex by remember(target) { mutableStateOf(0) }
    LaunchedEffect(target) {
        if (target is QariTarget.Catalog) {
            recitations = runCatching { Mp3Quran.recitations(context, target.reciter.code) }
                .getOrDefault(emptyList())
        }
    }
    val reciter: Reciter? = when (target) {
        is QariTarget.BuiltIn -> target.reciter
        is QariTarget.Catalog -> recitations?.getOrNull(recitationIndex)
            ?.toReciter(target.reciter)
    }
    val surahs: List<Int> = reciter?.let { r -> (1..114).filter { r.has(it) } }.orEmpty()
    val chapters by produceState<List<QuranChapter>>(emptyList()) {
        value = runCatching {
            QuranRepository(context.applicationContext).getChapters()
        }.getOrDefault(emptyList())
    }
    val chaptersById = remember(chapters) { chapters.associateBy { it.id } }
    fun surahName(s: Int) = chaptersById[s]?.transliteration ?: "Surah $s"
    fun surahArabic(s: Int) = chaptersById[s]?.name.orEmpty()
    val installedSurahs = remember(audioChanges, reciter?.id) {
        reciter?.let { AudioStore.installedSurahs(context, it.id).toSet() }.orEmpty()
    }
    var menuSurah by remember(target) { mutableStateOf<Int?>(null) }

    /**
     * Rekaman yang bisa diputar SEKARANG untuk [surah] tanpa menunggu unduhan:
     * qari surah-utuh (katalog MP3Quran) streaming dari URL-nya di QuranAudio,
     * qari per-ayat yang surahnya sudah terunduh diputar dari berkas lokal.
     * Qari bawaan per-ayat yang belum terunduh: pakai rekaman surah-utuh qari
     * yang sama dari katalog MP3Quran supaya Putar langsung streaming — unduh
     * tidak pernah otomatis, hanya opsi ikon/menu unduh. Null bila streaming
     * memang tidak bisa (mis. katalog tidak terjangkau).
     */
    suspend fun playableReciter(r: Reciter, surah: Int): Reciter? {
        if (r.wholeSurah || AudioStore.isInstalled(context, r.id, surah)) return r
        val person = info?.name ?: return null
        val catalogReciter = runCatching { Mp3Quran.reciters(context) }.getOrNull()
            ?.reciters?.firstOrNull { QariPhotos.forName(it.nameLatin)?.name == person }
            ?: return null
        val recitations = runCatching { Mp3Quran.recitations(context, catalogReciter.code) }
            .getOrDefault(emptyList())
        val pick = recitations.filter { surah in it.surahs }
            .minByOrNull { if (it.style.equals("murattal", ignoreCase = true)) 0 else 1 }
            ?: return null
        return pick.toReciter(catalogReciter)
    }

    fun play(surah: Int) {
        val r = reciter ?: return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        note = null
        scope.launch {
            // Streaming dulu saat Putar; unduh hanya opsi eksplisit pengguna.
            val playable = playableReciter(r, surah)
            if (playable == null) {
                note = t(
                    "تعذّر البثّ الآن. تحقّق من الإنترنت، أو نزّل السورة من زر التنزيل.",
                    "Streaming is not available right now. Check your internet, or download the surah with the download button.",
                    "Streaming belum bisa sekarang. Periksa internet Anda, atau unduh surah ini lewat tombol unduh.",
                )
                return@launch
            }
            Reciters.choose(context, playable)
            onChosen(playable.id)
            AudioStore.notifyChanged()
            runCatching { QuranAudio.play(context, playable, surah, surahName(surah)) }
            onOpenPlayer()
        }
    }

    Box(modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 124.dp)) {
            item(key = "hero") {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().statusBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        // Tombol kembali detail adalah overlay tetap di akhir
                        // SkyStage (tidak ikut tergulir hilang); di sini hanya bagikan.
                        Box(
                            Modifier.size(52.dp).clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .clickable {
                                    val text = t(
                                        "استمع إلى تلاوة ${target.nameAr}",
                                        "Listen to ${target.nameLatin}'s recitation",
                                        "Dengarkan murotal ${target.nameLatin}",
                                    )
                                    val send = Intent(Intent.ACTION_SEND)
                                        .setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
                                    runCatching {
                                        context.startActivity(
                                            Intent.createChooser(send, t("مشاركة", "Share", "Bagikan"))
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Filled.Share, t("مشاركة", "Share", "Bagikan"),
                                tint = QariInk, modifier = Modifier.size(23.dp),
                            )
                        }
                    }
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Foto qari sebagai lingkaran di atas wallpaper, bukan latar.
                        Box(Modifier.clickable { showBio = true }) {
                            QariCircle(target.nameLatin, 168.dp)
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            if (ar) target.nameAr else target.nameLatin,
                            color = QariInk, fontSize = 28.sp, lineHeight = 34.sp,
                            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                            modifier = Modifier.glassEntrance(2).clickable { showBio = true },
                        )
                        val country = when {
                            info != null -> if (lang == "id") info.countryId else info.countryEn
                            target.fromCatalog -> t("من كتالوج MP3Quran", "MP3Quran catalogue", "Katalog MP3Quran")
                            else -> t("قارئ مدمج", "Built-in reciter", "Qari bawaan aplikasi")
                        }
                        Text(
                            country + if (surahs.isNotEmpty()) " · ${surahs.size} " + t("سورة", "surahs", "surah") else "",
                            color = QariInk.copy(alpha = 0.85f), fontSize = 17.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(
                            Modifier.glassEntrance(3),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Box(
                                Modifier.size(58.dp).clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .clickable(enabled = surahs.isNotEmpty()) {
                                        surahs.randomOrNull()?.let { play(it) }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Filled.Shuffle,
                                    t("عشوائي", "Shuffle", "Acak"),
                                    tint = QariInk, modifier = Modifier.size(26.dp),
                                )
                            }
                            Row(
                                Modifier.height(58.dp).clip(RoundedCornerShape(50))
                                    .background(Color.White)
                                    .clickable(enabled = surahs.isNotEmpty()) {
                                        surahs.firstOrNull()?.let { play(it) }
                                    }
                                    .padding(horizontal = 30.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Filled.PlayArrow, null,
                                    tint = Color.Black, modifier = Modifier.size(26.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    t("تشغيل", "Play", "Putar"),
                                    color = Color.Black, fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Box(
                                Modifier.size(58.dp).clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleFavorite()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                                    t("المفضلة", "Favourite", "Favorit"),
                                    tint = if (isFavorite) QariYellow else QariInk,
                                    modifier = Modifier.size(27.dp),
                                )
                            }
                        }
                    }
                }
            }

            item(key = "chips") {
                Row(
                    Modifier.fillMaxWidth().padding(top = 18.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    val whole = reciter?.wholeSurah == true
                    Box(
                        Modifier.height(40.dp).clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (whole) t("تلاوة كاملة", "Whole surahs", "Murottal utuh")
                            else t("آية آية", "Per ayah", "Per ayat"),
                            color = QariInk, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Row(
                        Modifier.height(40.dp).clip(RoundedCornerShape(50))
                            .background(if (isFavorite) QariYellow.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.14f))
                            .clickable { onToggleFavorite() }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                            null, tint = if (isFavorite) QariYellow else QariInk,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(t("المفضلة", "Favourite", "Favorit"), color = QariInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            item(key = "bio") {
                Column(Modifier.glassEntrance(4).padding(horizontal = Space.screen)) {
                    val bio = info?.bioId
                    if (bio != null && lang == "id") {
                        val short = if (bio.length > 130) bio.take(130).trimEnd() + "… " else "$bio "
                        Text(
                            buildAnnotatedString {
                                append(short)
                                withStyle(SpanStyle(color = QariBlue, fontWeight = FontWeight.Medium)) {
                                    append("Lainnya")
                                }
                            },
                            color = QariInkSoft, fontSize = 15.sp, lineHeight = 22.sp,
                            modifier = Modifier.padding(top = 18.dp)
                                .clickable { showBio = true },
                        )
                    } else {
                        Text(
                            t("السيرة", "Biography", "Biodata"),
                            color = QariBlue, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 18.dp)
                                .clickable { showBio = true },
                        )
                    }
                    // Kredit sumber foto (perintah Riki 2 Jan 2027): rapi di
                    // bawah biodata, sumber + fotografer/pemilik + lisensi.
                    info?.creditLine?.let { credit ->
                        Text(
                            credit, color = QariInkSoft.copy(alpha = 0.75f),
                            fontSize = 12.sp, lineHeight = 17.sp,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    }
                    note?.let {
                        Text(
                            it, color = QariYellow, fontSize = 14.sp, lineHeight = 20.sp,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                    // Rincian hanya di detail (daftar cukup nama): cara dengar + riwayat.
                    Text(
                        t(
                            "بثّ أو تنزيل لكل سورة",
                            "Stream or download per surah",
                            "Streaming atau unduh per surah" +
                                (recitations?.size?.takeIf { it > 1 }
                                    ?.let { " · $it riwayat/gaya" } ?: ""),
                        ),
                        color = QariInkSoft, fontSize = 14.sp,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    // Pilihan riwayat/gaya bila katalog punya lebih dari satu.
                    val recs = recitations.orEmpty()
                    if (target is QariTarget.Catalog && recs.size > 1) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            t("اختر الرواية أو الأسلوب", "Pick the riwayah or style", "Pilih riwayat atau gaya bacaan"),
                            color = QariInkSoft, fontSize = 14.sp,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            recs.forEachIndexed { i, rec ->
                                val label = listOf(rec.riwayahAr, rec.style)
                                    .filter { it.isNotBlank() }.joinToString(" · ")
                                    .ifBlank { rec.code }
                                Box(
                                    Modifier.height(40.dp).clip(RoundedCornerShape(50))
                                        .background(
                                            if (i == recitationIndex) Color.White
                                            else Color.White.copy(alpha = 0.14f),
                                        )
                                        .clickable { recitationIndex = i }
                                        .padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        label,
                                        color = if (i == recitationIndex) Color.Black else QariInk,
                                        fontSize = 14.sp, lineHeight = 18.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1, softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "count") {
                Column(Modifier.padding(start = Space.screen, end = Space.screen, top = 22.dp)) { DashedDivider() }
                Row(
                    Modifier.glassEntrance(5).fillMaxWidth()
                        .padding(start = Space.screen, end = Space.screen, top = 26.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        when {
                            reciter == null -> t("جارٍ التحميل…", "Loading…", "Memuat daftar surah…")
                            surahs.size == 114 -> t("السورة · 114", "Surahs · 114", "Surah · 114")
                            else -> t(
                                "${surahs.size} سورة متاحة",
                                "${surahs.size} surahs available",
                                "${surahs.size} surah tersedia",
                            )
                        },
                        color = QariInk, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    if (reciter != null) {
                        Row(
                            Modifier.heightIn(min = 48.dp).clickable { reciter?.let { onWhole(it) } }
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.CloudDownload,
                                t("تنزيل الكل", "Download all", "Unduh semua"),
                                tint = QariBlue, modifier = Modifier.size(24.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                t("تنزيل الكل", "Download all", "Unduh semua"),
                                color = QariBlue, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
                if (target is QariTarget.Catalog && recitations != null && recitations!!.isEmpty()) {
                    Text(
                        t(
                            "تعذّر جلب قائمة السور. تحقق من الإنترنت ثم حاول مجددًا.",
                            "The surah list could not be fetched. Check your internet, then try again.",
                            "Daftar surah tidak bisa diambil. Periksa internet Anda, lalu coba lagi.",
                        ),
                        color = QariInkSoft, fontSize = 15.sp, lineHeight = 21.sp,
                        modifier = Modifier.padding(horizontal = Space.screen),
                    )
                }
            }

            if (reciter == null && target is QariTarget.Catalog && recitations == null) {
                item(key = "surahs-loading") {
                    Row(
                        Modifier.fillMaxWidth().padding(24.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(color = QariInk, modifier = Modifier.size(26.dp))
                    }
                }
            }
            items(surahs, key = { it }) { surah ->
                        val installed = surah in installedSurahs
                        val menu = menuSurah == surah
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = 4.dp)
                                .clip(RoundedCornerShape(18.dp)).background(QariCard)
                                .clickable { play(surah) }
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
                                    .background(QariCardSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "$surah", color = QariInk, fontSize = 18.sp, fontFamily = io.github.sammynashed.emran.ui.theme.InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    buildAnnotatedString {
                                        append(surahName(surah))
                                        val arabic = surahArabic(surah)
                                        if (arabic.isNotBlank()) {
                                            withStyle(SpanStyle(color = QariInkSoft)) {
                                                append(" ($arabic)")
                                            }
                                        }
                                    },
                                    color = QariInk, fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    SURAH_MEANINGS_ID.getOrNull(surah - 1).orEmpty(),
                                    color = QariInkSoft, fontSize = 14.sp,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                            Icon(
                                if (installed) Icons.Filled.Check else Icons.Filled.CloudDownload,
                                if (installed) t("تم التنزيل", "Downloaded", "Sudah diunduh")
                                else t("تنزيل", "Download", "Unduh surah ini"),
                                tint = if (installed) QariGreen else QariInk,
                                modifier = Modifier.size(27.dp).clickable(enabled = !installed) {
                                    reciter?.let { r ->
                                        AudioDownloadWorker.enqueue(context, r, listOf(surah))
                                        note = t(
                                            "جارٍ تنزيل ${surahName(surah)}.",
                                            "Downloading ${surahName(surah)}.",
                                            "Mengunduh surah ${surahName(surah)} untuk didengar tanpa internet.",
                                        )
                                    }
                                },
                            )
                            Spacer(Modifier.width(14.dp))
                            Box {
                                Icon(
                                    Icons.Filled.MoreHoriz,
                                    t("المزيد", "More", "Lainnya"),
                                    tint = QariInk,
                                    modifier = Modifier.size(27.dp).clickable { menuSurah = surah },
                                )
                                if (menu) DropdownMenu(expanded = true, onDismissRequest = { menuSurah = null }) {
                                    DropdownMenuItem(
                                        text = { Text(t("تشغيل", "Play", "Putar")) },
                                        onClick = { menuSurah = null; play(surah) },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(t("تنزيل", "Download", "Unduh surah ini")) },
                                        onClick = {
                                            menuSurah = null
                                            reciter?.let { AudioDownloadWorker.enqueue(context, it, listOf(surah)) }
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(t("إضافة إلى القائمة", "Add to queue", "Tambah ke antrean")) },
                                        onClick = {
                                            menuSurah = null
                                            val r = reciter
                                            if (r != null) {
                                                // Antrean juga streaming dulu, bukan unduh dulu.
                                                scope.launch {
                                                    val playable = playableReciter(r, surah)
                                                    if (playable != null) {
                                                        runCatching {
                                                            QuranAudio.enqueue(context, playable, surah, surahName(surah))
                                                        }
                                                        note = t(
                                                            "أُضيفت ${surahName(surah)} إلى القائمة.",
                                                            "${surahName(surah)} added to the queue.",
                                                            "Surah ${surahName(surah)} ditambah ke antrean.",
                                                        )
                                                    } else {
                                                        note = t(
                                                            "تعذّر البثّ الآن. تحقّق من الإنترنت، أو نزّل السورة من زر التنزيل.",
                                                            "Streaming is not available right now. Check your internet, or download the surah with the download button.",
                                                            "Streaming belum bisa sekarang. Periksa internet Anda, atau unduh surah ini lewat tombol unduh.",
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
            }
            item(key = "photo-credit") {
                info?.creditLine?.let { credit ->
                    Text(
                        credit, color = QariInkSoft.copy(alpha = 0.7f), fontSize = 11.sp,
                        modifier = Modifier.padding(
                            start = Space.screen, end = Space.screen, top = 14.dp,
                        ),
                    )
                }
            }
        }
    }

    if (showBio) {
        QariBioSheet(
            target = target,
            info = info,
            reciter = reciter,
            surahCount = surahs.size,
            onDismiss = { showBio = false },
        )
    }
}

/**
 * Sheet biodata qari: foto lingkaran, nama, negara, akun resmi yang terverifikasi,
 * biografi bahasa Indonesia tulisan sendiri untuk qari terkenal; qari lain hanya
 * data katalog yang memang ada. Kredit foto ditampilkan di bawah.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QariBioSheet(
    target: QariTarget,
    info: QariPhoto?,
    reciter: Reciter?,
    surahCount: Int,
    onDismiss: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    val ar = lang == "ar"
    fun t(arText: String, enText: String, idText: String) = when (lang) {
        "ar" -> arText; "id" -> idText; else -> enText
    }
    val uriHandler = LocalUriHandler.current
    // Spring dialog Emran yang sama dengan GlassDialog: skala 0,9 -> 1, fade.
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 320f)) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = LocalSky.current.sheet,
        contentColor = QariInk,
    ) {
        Column(
            Modifier.fillMaxWidth()
                .graphicsLayer {
                    val p = appear.value
                    alpha = p.coerceIn(0f, 1f)
                    val sc = 0.9f + 0.1f * p
                    scaleX = sc; scaleY = sc
                }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp)
                .padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            QariCircle(target.nameLatin, 118.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                if (ar) target.nameAr else target.nameLatin,
                color = QariInk, fontSize = 27.sp, lineHeight = 33.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            )
            if (target.nameAr.isNotBlank() && !ar) {
                Text(
                    target.nameAr, color = QariInkSoft, fontSize = 17.sp,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
            val country = when {
                info != null -> if (lang == "id") info.countryId else info.countryEn
                target.fromCatalog -> t("من كتالوج MP3Quran", "MP3Quran catalogue", "Katalog MP3Quran")
                else -> t("قارئ مدمج", "Built-in reciter", "Qari bawaan aplikasi")
            }
            Text(
                country, color = QariInkSoft, fontSize = 16.sp,
                modifier = Modifier.padding(top = 6.dp),
            )
            if (surahCount > 0) {
                Text(
                    if (surahCount == 114) {
                        t("114 سورة مسجلة", "114 surahs recorded", "114 surah direkam")
                    } else {
                        t("$surahCount سورة متاحة", "$surahCount surahs available", "$surahCount surah tersedia")
                    },
                    color = QariInkSoft, fontSize = 15.sp,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
            // Akun resmi hanya yang terverifikasi dari sumber publik (Wikidata).
            if (!info?.officialAccounts.isNullOrEmpty()) {
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    info!!.officialAccounts.forEach { (label, url) ->
                        Box(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.12f))
                                .clickable { runCatching { uriHandler.openUri(url) } }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        ) {
                            Text(label, color = QariInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                when {
                    info != null && lang == "id" -> info.bioId
                    info != null -> t(
                        "قارئ معروف، تلاوته متاحة في التطبيق.",
                        "A well-known reciter whose recitation is available in the app.",
                        info.bioId,
                    )
                    target.fromCatalog -> t(
                        "بيانات هذا القارئ من كتالوج MP3Quran: الاسم وعدد السور المتاحة كما في الأعلى.",
                        "This reciter's details come from the MP3Quran catalogue: the name and available surahs shown above.",
                        "Data qari ini dari katalog MP3Quran: nama dan jumlah surah yang tersedia seperti di atas. Biodata lengkapnya belum ada di aplikasi.",
                    )
                    else -> t(
                        "قارئ مدمج في التطبيق.",
                        "A reciter built into the app.",
                        "Qari bawaan aplikasi. Biodata lengkapnya belum ada di aplikasi.",
                    )
                },
                color = QariInk.copy(alpha = 0.88f), fontSize = 16.sp, lineHeight = 25.sp,
            )
            info?.creditLine?.let { credit ->
                Spacer(Modifier.height(22.dp))
                Text(
                    credit, color = QariInkSoft.copy(alpha = 0.75f), fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(24.dp))
            Box(
                Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(50))
                    .background(Color.White).clickable { onDismiss() },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    t("إغلاق", "Close", "Tutup"),
                    color = Color.Black, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

private fun sizeLabel(bytes: Long, ar: Boolean): String {
    val mb = bytes / 1_000_000.0
    return if (mb >= 1000) "%.1f".format(java.util.Locale.US, mb / 1000) + (if (ar) " غ.ب" else " GB")
    else "${Math.round(mb).coerceAtLeast(1)}" + (if (ar) " م.ب" else " MB")
}

/** A reciter's audio on this phone: what is here, what is downloading, and what you can do. */
@Composable
internal fun ReciterStorage(
    r: Reciter,
    ar: Boolean,
    surahsHere: Int,
    progress: Pair<Int, Int>?,
    onWhole: () -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    fun t(arText: String, enText: String, idText: String) = when (lang) {
        "ar" -> arText; "id" -> idText; else -> enText
    }
    Column(Modifier.fillMaxWidth().padding(start = 66.dp, bottom = 10.dp)) {
        if (progress != null) {
            val (done, total) = progress
            val pct = if (total > 0) done * 100 / total else 0
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    t("جارٍ التنزيل… $pct%", "Downloading… $pct%", "Mengunduh… $pct%"),
                    color = QariInkSoft, fontSize = 14.sp, modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { AudioDownloadWorker.cancel(context, r) }) {
                    Text(t("إيقاف", "Stop", "Berhenti"), color = QariInk, fontSize = 14.sp)
                }
            }
            LinearProgressIndicator(
                progress = { if (total > 0) done.toFloat() / total else 0f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = QariInk, trackColor = QariInk.copy(alpha = 0.15f),
            )
            return@Column
        }
        if (surahsHere > 0) {
            Text(
                if (surahsHere == 114) {
                    t("القرآن كاملًا على هاتفك", "The whole Qur'an is on your phone", "Al-Qur'an lengkap sudah di HP Anda")
                } else {
                    t(
                        "$surahsHere سورة على هاتفك",
                        if (surahsHere == 1) "1 surah on your phone" else "$surahsHere surahs on your phone",
                        "$surahsHere surah sudah di HP Anda",
                    )
                },
                color = QariInkSoft, fontSize = 14.sp,
            )
        }
        Column {
            if (surahsHere < 114) {
                TextButton(onClick = onWhole, contentPadding = PaddingValues(0.dp)) {
                    Text(
                        t(
                            "نزّل القرآن كاملًا · نحو ",
                            "Download the whole Qur'an · about ",
                            "Unduh Al-Qur'an lengkap · sekitar ",
                        ) + sizeLabel(AudioStore.wholeQuranBytes(r), ar),
                        color = QariInk, fontSize = 14.sp,
                    )
                }
            }
            if (surahsHere > 0) {
                TextButton(onClick = onDelete, contentPadding = PaddingValues(0.dp)) {
                    Text(t("حذف", "Delete", "Hapus unduhan"), color = QariInk, fontSize = 14.sp)
                }
            }
        }
    }
}
