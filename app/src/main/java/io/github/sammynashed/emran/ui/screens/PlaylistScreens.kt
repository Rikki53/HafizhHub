package io.github.sammynashed.emran.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.QuranChapter
import io.github.sammynashed.emran.data.audio.AudioDownloadWorker
import io.github.sammynashed.emran.data.audio.AudioStore
import io.github.sammynashed.emran.data.audio.DzikirTts
import io.github.sammynashed.emran.data.audio.Playlist
import io.github.sammynashed.emran.data.audio.PlaylistEntry
import io.github.sammynashed.emran.data.audio.Playlists
import io.github.sammynashed.emran.data.audio.ResolvedEntry
import io.github.sammynashed.emran.data.repository.QuranRepository
import io.github.sammynashed.emran.ui.design.Brand
import io.github.sammynashed.emran.ui.design.GlassIconButton
import io.github.sammynashed.emran.ui.design.InnerPage
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.PrimaryButton
import io.github.sammynashed.emran.ui.design.Radius
import io.github.sammynashed.emran.ui.design.ScreenHeader
import io.github.sammynashed.emran.ui.design.SkyState
import io.github.sammynashed.emran.ui.design.Space
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.design.pressRow
import io.github.sammynashed.emran.ui.localization.Text
import kotlinx.coroutines.launch

/**
 * Daftar Putar Hafizh Hub: enam daftar pilihan (sampul gradasi + ikon buatan
 * sendiri, tanpa gambar luar dan tanpa foto qari), bahasa Indonesia penuh,
 * tombol besar untuk ibu-ibu. Isi daftar ada di [Playlists].
 */

/** Pelambatan yang sama dengan dorongan layar aplikasi (NavEase). */
private val PlaylistNavEase = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

/**
 * Warna sampul tiap daftar, diturunkan dari langit hidup saat ini (LocalSky)
 * dan warna merek Emran — bukan palet gradasi asing. Tiap daftar mengambil
 * pasangan langit yang berbeda, digelapkan ke arah ground agar tulisan putih
 * tetap terbaca di siang hari sekalipun. Satu tema dengan seluruh aplikasi.
 */
private fun coverColors(id: String, sky: SkyState): Pair<Color, Color> {
    fun shade(color: Color, towardGround: Float = 0.48f) = lerp(color, sky.ground, towardGround)
    return when (id) {
        "favorit" -> shade(lerp(sky.low, Brand.lampOrange, 0.38f)) to shade(lerp(sky.mid, Brand.lampOrange, 0.18f), 0.34f)
        "fokus-kerja" -> shade(sky.far) to shade(lerp(sky.mid, sky.accent, 0.30f), 0.36f)
        "bacaan-terindah" -> shade(lerp(sky.top, Brand.indigoLight, 0.30f)) to shade(sky.mid, 0.34f)
        "mode-tidur" -> shade(sky.top, 0.30f) to shade(lerp(sky.top, Brand.indigoLight, 0.22f), 0.42f)
        "doa-ruqyah" -> shade(lerp(sky.far, sky.glow, 0.30f)) to shade(lerp(sky.low, sky.accent, 0.25f), 0.38f)
        else -> shade(lerp(sky.mid, Brand.indigoLight, 0.28f)) to shade(lerp(sky.low, Brand.lampOrange, 0.22f), 0.36f)
    }
}

private fun coverIcon(id: String): ImageVector = when (id) {
    "favorit" -> Icons.Filled.Favorite
    "fokus-kerja" -> Icons.Outlined.WorkOutline
    "bacaan-terindah" -> Icons.Outlined.MenuBook
    "mode-tidur" -> Icons.Outlined.Bedtime
    "doa-ruqyah" -> Icons.Outlined.SelfImprovement
    else -> Icons.Outlined.LocalFlorist
}

@Composable
fun PlaylistHomeScreen(
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Satu tema: kamera lembah halaman dalam, kartu kaca naik berurutan, dan
    // daftar <-> detail meluncur slide+fade NavEase 320 ms seperti layar lain.
    InnerPage()
    var openId by remember { mutableStateOf<String?>(null) }
    AnimatedContent(
        targetState = openId,
        transitionSpec = {
            val dir = if (targetState != null) 1 else -1
            (slideInHorizontally(tween(320, easing = PlaylistNavEase)) { width -> dir * width / 5 } +
                fadeIn(tween(260))) togetherWith
                (slideOutHorizontally(tween(320, easing = PlaylistNavEase)) { width -> -dir * width / 8 } +
                    fadeOut(tween(180)))
        },
        label = "playlistNav",
        modifier = modifier.fillMaxSize(),
    ) { id ->
        if (id != null) {
            PlaylistDetailScreen(
                playlistId = id,
                onBack = { openId = null },
                onOpenPlayer = onOpenPlayer,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            val context = LocalContext.current
            val sky = LocalSky.current
            val favoriteCount = remember { Playlists.favoriteSurahs(context).size }
            Column(Modifier.fillMaxSize().navigationBarsPadding()) {
                ScreenHeader(
                    title = "Daftar Putar",
                    subtitle = "Pilihan lantunan dari Hafizh Hub",
                    onBack = onBack,
                    modifier = Modifier.padding(horizontal = Space.screen),
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = Space.screen, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(Playlists.ALL) { index, playlist ->
                        val count = if (playlist.isFavorites) favoriteCount else playlist.entries.size
                        PlaylistCard(playlist, count, Modifier.glassEntrance(index)) {
                            openId = playlist.id
                        }
                    }
                }
                Text(
                    "dari Hafizh Hub",
                    color = sky.inkSoft, fontSize = 13.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun PlaylistCard(playlist: Playlist, count: Int, modifier: Modifier, onClick: () -> Unit) {
    val sky = LocalSky.current
    val (top, bottom) = coverColors(playlist.id, sky)
    Column(
        modifier
            .background(Brush.verticalGradient(listOf(top, bottom)), RoundedCornerShape(Radius.panel))
            .pressRow(onClick, corner = Radius.panel)
            .border(1.dp, sky.ink.copy(alpha = 0.12f), RoundedCornerShape(Radius.panel))
            .padding(18.dp),
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(coverIcon(playlist.id), null, tint = Color.White.copy(alpha = 0.94f), modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(26.dp))
        Text(
            playlist.titleId, color = Color.White, fontSize = 19.sp, lineHeight = 24.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            when {
                playlist.isFavorites && count == 0 -> "Masih kosong"
                playlist.isFavorites -> "$count surah favorit"
                else -> "$count bacaan"
            },
            color = Color.White.copy(alpha = 0.85f), fontSize = 13.5.sp,
        )
        Text("dari Hafizh Hub", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
    }
}

private enum class PlaylistFilter(val label: String) {
    SEMUA("Semua"),
    SURAH("Berdasarkan Surah"),
    QARI("Berdasarkan Qari"),
}

@Composable
fun PlaylistDetailScreen(
    playlistId: String,
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val sky = LocalSky.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val playlist = Playlists.byId(playlistId)
    if (playlist == null) {
        Column(modifier.fillMaxSize().padding(horizontal = Space.screen)) {
            ScreenHeader(title = "Daftar Putar", onBack = onBack)
            Text("Daftar putar ini tidak ditemukan.", color = sky.inkSoft, fontSize = 16.sp)
        }
        return
    }

    val entries = remember(playlistId) { Playlists.entriesOf(context, playlist) }
    val chapters by produceState<List<QuranChapter>>(emptyList()) {
        value = runCatching {
            QuranRepository(context.applicationContext).getChapters()
        }.getOrDefault(emptyList())
    }
    fun chapter(surah: Int?) = chapters.firstOrNull { it.id == surah }
    fun surahName(entry: PlaylistEntry): String =
        entry.titleId ?: chapter(entry.surah)?.transliteration ?: "Surah ${entry.surah ?: ""}"

    // Qari tiap entri dicarikan di katalog; selama menunggu, nama target tampil apa adanya.
    val resolved by produceState<List<ResolvedEntry>?>(null, playlistId) {
        value = runCatching { Playlists.resolveAll(context, entries) }.getOrNull()
    }
    val resolvedByEntry = remember(resolved) { resolved?.associateBy { it.entry } ?: emptyMap() }

    var filter by remember { mutableStateOf(PlaylistFilter.SEMUA) }
    val shown = remember(entries, filter) {
        when (filter) {
            PlaylistFilter.SEMUA -> entries
            PlaylistFilter.SURAH -> entries.sortedBy { it.surah ?: Int.MAX_VALUE }
            PlaylistFilter.QARI -> entries.sortedBy { it.reciterName.lowercase() }
        }
    }
    var note by remember { mutableStateOf<String?>(null) }
    val dzikirSpeaking by DzikirTts.speaking.collectAsState()
    val audioChanges by AudioStore.changes.collectAsState()

    fun playOne(entry: PlaylistEntry) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (entry.dzikir != null) {
            if (dzikirSpeaking) {
                DzikirTts.stop()
                note = null
            } else {
                scope.launch {
                    val result = runCatching {
                        Playlists.playEntry(context, entry, surahName(entry))
                    }.getOrNull()
                    note = result?.noteId
                }
            }
            return
        }
        scope.launch {
            runCatching { Playlists.playEntry(context, entry, surahName(entry)) }
            onOpenPlayer()
        }
    }

    fun playAll(shuffle: Boolean) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            runCatching {
                Playlists.playAll(context, entries, shuffle) { s ->
                    chapter(s)?.transliteration ?: "Surah $s"
                }
            }
            onOpenPlayer()
        }
    }

    val (top, bottom) = coverColors(playlist.id, sky)
    LazyColumn(
        modifier.fillMaxSize().navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            // Sampul gradasi dengan tombol kembali kaca di atasnya.
            Box(
                Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(top, bottom)))
                    .padding(horizontal = Space.screen, vertical = 18.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlassIconButton(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", onBack)
                        Spacer(Modifier.weight(1f))
                        Icon(
                            coverIcon(playlist.id), null,
                            tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(40.dp),
                        )
                    }
                    Spacer(Modifier.height(34.dp))
                    Text(
                        playlist.titleId, color = Color.White, fontSize = 32.sp, lineHeight = 38.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        playlist.descriptionId, color = Color.White.copy(alpha = 0.88f),
                        fontSize = 15.sp, lineHeight = 21.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "dari Hafizh Hub · ${entries.size} bacaan",
                        color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp,
                    )
                }
            }
        }

        if (entries.isEmpty()) {
            item {
                Column(
                    Modifier.fillMaxWidth().glassEntrance(0).padding(horizontal = Space.screen, vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        Icons.Outlined.FavoriteBorder, null, tint = sky.inkSoft,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Belum ada surah — Kumpulkan surah favorit",
                        color = sky.ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center, lineHeight = 25.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Surah yang Ibu tandai sebagai favorit akan terkumpul di sini.",
                        color = sky.inkSoft, fontSize = 14.5.sp, textAlign = TextAlign.Center,
                        lineHeight = 21.sp,
                    )
                }
            }
            return@LazyColumn
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PrimaryButton(
                    label = "Putar",
                    onClick = { playAll(shuffle = false) },
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.PlayArrow,
                )
                Row(
                    Modifier.weight(1f)
                        .background(sky.ink.copy(alpha = 0.10f), RoundedCornerShape(999.dp))
                        .pressRow({ playAll(shuffle = true) }, corner = 999.dp)
                        .border(1.dp, sky.ink.copy(alpha = 0.10f), RoundedCornerShape(999.dp))
                        .padding(vertical = 15.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Shuffle, null, tint = sky.ink, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Acak", color = sky.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Space.screen),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PlaylistFilter.entries.forEach { f ->
                    val on = filter == f
                    val chipBg by animateColorAsState(
                        targetValue = if (on) sky.ink else sky.ink.copy(alpha = 0.10f),
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f),
                        label = "playlistFilterBg",
                    )
                    val chipInk by animateColorAsState(
                        targetValue = if (on) sky.onWhite else sky.ink,
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f),
                        label = "playlistFilterInk",
                    )
                    Text(
                        f.label,
                        color = chipInk,
                        fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
                        modifier = Modifier.background(chipBg, RoundedCornerShape(999.dp))
                            .pressRow({ filter = f }, corner = 999.dp)
                            .border(1.dp, sky.ink.copy(alpha = 0.10f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
            }
            note?.let {
                Text(
                    it, color = sky.inkSoft, fontSize = 13.5.sp, lineHeight = 19.sp,
                    modifier = Modifier.padding(horizontal = Space.screen, vertical = 12.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        items(shown.size) { i ->
            val entry = shown[i]
            val res = resolvedByEntry[entry]
            val surah = entry.surah
            val installed = remember(audioChanges, res?.reciter?.id, surah) {
                surah != null && res != null && AudioStore.isInstalled(context, res.reciter.id, surah)
            }
            Row(
                Modifier.fillMaxWidth().glassEntrance(i.coerceAtMost(8))
                    .pressRow({ playOne(entry) }, corner = Radius.row)
                    .padding(horizontal = Space.screen, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(sky.ink.copy(alpha = 0.08f))
                        .border(1.dp, sky.ink.copy(alpha = 0.10f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${i + 1}", color = sky.inkSoft, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.width(12.dp))
                // Foto qari (Wikimedia Commons) atau inisial, di samping nomor urut.
                if (entry.dzikir == null) {
                    io.github.sammynashed.emran.ui.design.QariAvatar(
                        res?.reciter?.en ?: entry.reciterName, 38.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                }
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            surahName(entry), color = sky.ink, fontSize = 17.5.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        chapter(surah)?.name?.let { arabic ->
                            Spacer(Modifier.width(8.dp))
                            Text(arabic, color = sky.inkSoft, fontSize = 17.sp, maxLines = 1)
                        }
                    }
                    val rangeLabel = when {
                        entry.dzikir != null -> "Dzikir dari Hisnul Muslim, dibacakan suara HP"
                        entry.isRange && entry.ayahFrom == entry.ayahTo -> "Ayat ${entry.ayahFrom}"
                        entry.isRange -> "Ayat ${entry.ayahFrom}–${entry.ayahTo}"
                        else -> null
                    }
                    Text(
                        listOfNotNull(
                            rangeLabel,
                            when {
                                entry.dzikir != null -> null
                                res == null -> entry.reciterName
                                res.reciterFound -> res.reciter.en
                                else -> "${entry.reciterName} (belum ketemu, diganti ${res.reciter.en})"
                            },
                        ).joinToString(" · "),
                        color = sky.inkSoft, fontSize = 13.5.sp, lineHeight = 18.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                }
                if (surah != null) {
                    Box(
                        Modifier.size(46.dp)
                            .pressRow(
                                if (res != null && !installed) {
                                    {
                                        val r = res
                                        if (r != null) {
                                            AudioDownloadWorker.enqueue(context, r.reciter, listOf(surah))
                                            note = "Mengunduh ${surahName(entry)} untuk didengar tanpa internet."
                                        }
                                    }
                                } else null,
                                corner = 23.dp,
                            )
                            .background(sky.ink.copy(alpha = 0.07f), CircleShape)
                            .border(1.dp, sky.ink.copy(alpha = 0.10f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (installed) Icons.Filled.Check else Icons.Filled.Download,
                            if (installed) "Sudah diunduh" else "Unduh surah ini",
                            tint = if (installed) sky.accent else sky.ink,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}
