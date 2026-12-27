package io.github.sammynashed.emran.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.audio.AudioDownloadWorker
import io.github.sammynashed.emran.data.audio.AudioStore
import io.github.sammynashed.emran.data.audio.Mp3Quran
import io.github.sammynashed.emran.data.audio.Mp3Recitation
import io.github.sammynashed.emran.data.audio.Mp3Reciter
import io.github.sammynashed.emran.data.audio.Reciter
import io.github.sammynashed.emran.data.audio.Reciters
import io.github.sammynashed.emran.ui.design.GlassDialog
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.localization.LocalAppLanguage
import io.github.sammynashed.emran.ui.localization.Text
import kotlinx.coroutines.launch

/**
 * Katalog qari MP3Quran di bawah 11 qari bawaan, di layar Qari yang sama: cari nama,
 * dengar pratinjau Al-Fatihah (streaming), ketuk untuk memilih. Qari terpilih menjadi
 * qari aplikasi seperti qari bawaan — surah diputar streaming, atau diunduh per surah
 * untuk didengar tanpa internet. Daftarnya di-cache lokal oleh [Mp3Quran].
 */
@Composable
fun Mp3QuranCatalog(
    chosenId: String,
    onChoose: (Reciter) -> Unit,
    onWhole: (Reciter) -> Unit,
    onDelete: (Reciter) -> Unit,
    /** Ketuk baris qari membuka halaman detailnya; null = perilaku lama (langsung memilih). */
    onOpenDetail: ((Mp3Reciter) -> Unit)? = null,
    /** true di halaman Qari yang gelap: teks putih, bukan warna langit. */
    dark: Boolean = false,
) {
    val lang = LocalAppLanguage.current
    val ar = lang == "ar"
    val context = LocalContext.current
    val sky = LocalSky.current
    val ink = if (dark) androidx.compose.ui.graphics.Color.White else sky.ink
    val inkSoft = if (dark) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.62f) else sky.inkSoft
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    fun t(arText: String, enText: String, idText: String) = when (lang) {
        "ar" -> arText; "id" -> idText; else -> enText
    }

    var reciters by remember { mutableStateOf<List<Mp3Reciter>?>(null) }
    var fromFallback by remember { mutableStateOf(false) }
    var errorNote by remember { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf(false) }
    var reload by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var limit by remember { mutableIntStateOf(50) }
    var busyCode by remember { mutableStateOf<String?>(null) }
    var pickFor by remember { mutableStateOf<Pair<Mp3Reciter, List<Mp3Recitation>>?>(null) }
    var playing by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    val changes by AudioStore.changes.collectAsState()

    LaunchedEffect(reload) {
        failed = false
        runCatching { Mp3Quran.reciters(context, forceRefresh = reload > 0) }
            .onSuccess { reciters = it.reciters; fromFallback = it.fromFallback; errorNote = it.errorNote }
            .onFailure { if (reciters == null) failed = true }
    }
    DisposableEffect(Unit) { onDispose { runCatching { player?.release() } } }

    fun stopPreview() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        playing = null
    }

    fun choose(reciter: Mp3Reciter, recitation: Mp3Recitation) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val r = recitation.toReciter(reciter)
        Reciters.choose(context, r)
        onChoose(r)
        AudioStore.notifyChanged()
    }

    /** Ketuk qari: ambil riwayatnya; satu riwayat langsung dipilih, beberapa ditanyakan dulu. */
    fun pick(reciter: Mp3Reciter, preview: Boolean) {
        if (preview && playing == reciter.code) { stopPreview(); return }
        if (busyCode != null) return
        busyCode = reciter.code
        scope.launch {
            val list = runCatching { Mp3Quran.recitations(context, reciter.code) }.getOrNull()
            busyCode = null
            if (list.isNullOrEmpty()) { failed = reciters == null; return@launch }
            if (preview) {
                stopPreview()
                runCatching {
                    val mp = MediaPlayer()
                    mp.setDataSource(list.first().toReciter(reciter).surahFileUrl(1))
                    mp.setOnPreparedListener { it.start() }
                    mp.setOnCompletionListener { if (player === mp) stopPreview() }
                    mp.setOnErrorListener { _, _, _ -> if (player === mp) stopPreview(); true }
                    mp.prepareAsync()
                    player = mp
                    playing = reciter.code
                }
            } else if (list.size == 1) {
                choose(reciter, list.first())
            } else {
                pickFor = reciter to list
            }
        }
    }

    Column(Modifier.fillMaxWidth().glassEntrance(2)) {
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(ink.copy(alpha = 0.12f)))
        Spacer(Modifier.height(14.dp))
        Text(
            t("كتالوج MP3Quran", "MP3Quran catalogue", "Katalog qari MP3Quran"),
            color = ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
        )
        Text(
            t(
                "مئات القرّاء للبثّ أو التنزيل. الإنترنت هنا للتلاوة فقط: بلا حساب وبلا تتبّع، وبياناتك تبقى على هاتفك.",
                "Hundreds more voices. Tap a name to choose, tap play to hear a sample. Stream, or download per surah.",
                "Ratusan qari tambahan. Ketuk nama untuk memilih, ketuk tombol putar untuk mendengar contohnya. Bisa didengar langsung atau diunduh per surah.",
            ),
            color = inkSoft, fontSize = 13.5.sp, lineHeight = 19.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
        )

        // Qari katalog yang sedang terpilih: unduhan dan hapusnya di sini, seperti qari bawaan.
        val chosenMp3 = remember(chosenId, changes) {
            if (chosenId.startsWith("mp3quran_")) Reciters.byId(context, chosenId) else null
        }
        if (chosenMp3 != null) {
            val surahsHere = remember(changes, chosenMp3) { AudioStore.installedSurahs(context, chosenMp3.id).size }
            val progressFlow = remember(chosenMp3) { AudioDownloadWorker.progress(context, chosenMp3) }
            val progress by progressFlow.collectAsState(initial = null)
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if (ar) chosenMp3.ar else chosenMp3.en, color = ink, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Text(
                        t("قارئك · من كتالوج MP3Quran", "Your reciter · from the MP3Quran catalogue", "Qari Anda · dari katalog MP3Quran"),
                        color = inkSoft, fontSize = 14.sp,
                    )
                }
                Icon(Icons.Filled.Check, contentDescription = null, tint = ink)
            }
            ReciterStorage(chosenMp3, ar, surahsHere, progress, onWhole = { onWhole(chosenMp3) }, onDelete = { onDelete(chosenMp3) })
            Spacer(Modifier.height(6.dp))
        }

        // Cari nama qari (Latin atau Arab).
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(ink.copy(alpha = 0.07f)).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Search, null, tint = inkSoft, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            androidx.compose.foundation.layout.Box(Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        t("ابحث عن قارئ…", "Search a reciter…", "Cari nama qari…"),
                        color = inkSoft, fontSize = 16.sp,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it; limit = 50 },
                    singleLine = true,
                    textStyle = TextStyle(color = ink, fontSize = 16.sp),
                    cursorBrush = SolidColor(ink),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    Icons.Filled.Close, t("مسح", "Clear", "Bersihkan"), tint = inkSoft,
                    modifier = Modifier.size(20.dp).clickable { query = "" },
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        when {
            reciters == null && !failed -> Row(
                Modifier.fillMaxWidth().padding(vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(color = ink, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                Spacer(Modifier.width(12.dp))
                Text(
                    t("جارٍ جلب قائمة القرّاء…", "Fetching the reciter list…", "Mengambil daftar qari…"),
                    color = inkSoft, fontSize = 14.sp,
                )
            }
            failed -> Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                Text(
                    t(
                        "تعذّر جلب الكتالوج. تحقّق من الإنترنت ثم حاول مجددًا.",
                        "The catalogue could not be fetched. Check your internet, then try again.",
                        "Katalog tidak bisa diambil. Periksa internet Anda, lalu coba lagi.",
                    ),
                    color = inkSoft, fontSize = 14.sp, lineHeight = 20.sp,
                )
                TextButton(onClick = { reload++ }) {
                    Text(t("حاول مجددًا", "Try again", "Coba lagi"), color = ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            else -> {
                val all = reciters.orEmpty()
                val shown = all.filter {
                    query.isBlank() || it.nameLatin.contains(query, ignoreCase = true) || it.nameAr.contains(query)
                }
                Text(
                    t("${shown.size} قارئًا", "${shown.size} reciters", "${shown.size} qari"),
                    color = inkSoft, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp),
                )
                if (fromFallback || errorNote != null) {
                    val reason = when (errorNote) {
                        "timeout" -> t("الخادم بطيء جدًا", "the server was too slow", "servernya terlalu lambat")
                        "no-dns" -> t("لا يمكن الوصول إلى الخادم", "the server could not be reached", "servernya tidak terjangkau")
                        else -> if (errorNote?.startsWith("HTTP") == true)
                            t("ردّ الخادم بخطأ ($errorNote)", "the server replied with an error ($errorNote)", "servernya membalas error ($errorNote)")
                        else t("الاتصال انقطع", "the connection dropped", "koneksinya terputus")
                    }
                    Text(
                        if (fromFallback) t(
                            "تعذّر جلب القائمة الكاملة ($reason). هذه قائمة القرّاء المشهورين المدمجة، ويمكنك اختيارهم كالمعتاد.",
                            "The full list could not be fetched ($reason). These are the built-in popular reciters; you can still choose them.",
                            "Daftar lengkap tidak bisa diambil ($reason). Ini daftar qari populer bawaan aplikasi, tetap bisa Anda pilih seperti biasa.",
                        ) else t(
                            "جزء من القائمة لم يصل ($reason).",
                            "Part of the list did not arrive ($reason).",
                            "Sebagian daftar belum sampai ($reason).",
                        ),
                        color = inkSoft, fontSize = 13.5.sp, lineHeight = 19.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
                    )
                    TextButton(onClick = { reload++ }) {
                        Text(t("حاول مجددًا", "Try again", "Coba ambil lagi"), color = ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                shown.take(limit).forEach { reciter ->
                    val isChosen = chosenMp3 != null &&
                        chosenId.startsWith("mp3quran_" + reciter.code.replace('-', '_') + "_")
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 64.dp)
                            .clickable { if (onOpenDetail != null) onOpenDetail(reciter) else pick(reciter, preview = false) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(48.dp).clip(androidx.compose.foundation.shape.CircleShape)
                                .background(ink.copy(alpha = 0.08f))
                                .clickable { pick(reciter, preview = true) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                if (playing == reciter.code) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                t("استماع", "Preview", "Dengarkan contoh"),
                                tint = ink, modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        io.github.sammynashed.emran.ui.design.QariAvatar(reciter.nameLatin, 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (ar) reciter.nameAr else reciter.nameLatin,
                                color = ink, fontSize = 17.sp, lineHeight = 23.sp,
                                fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                            )
                            Text(
                                when {
                                    busyCode == reciter.code ->
                                        t("جارٍ التحميل…", "Loading…", "Memuat…")
                                    isChosen ->
                                        t("قارئك", "Your reciter", "Qari Anda")
                                    reciter.recitationCount > 1 ->
                                        t(
                                            "${reciter.recitationCount} روايات · بثّ أو تنزيل لكل سورة",
                                            "${reciter.recitationCount} recitations · stream or download per surah",
                                            "${reciter.recitationCount} riwayat/gaya · streaming atau unduh per surah",
                                        )
                                    else ->
                                        t("بثّ أو تنزيل لكل سورة", "Stream or download per surah", "Streaming atau unduh per surah")
                                },
                                color = inkSoft, fontSize = 13.sp, lineHeight = 18.sp,
                            )
                        }
                        if (isChosen) Icon(Icons.Filled.Check, contentDescription = null, tint = ink)
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(ink.copy(alpha = 0.12f)))
                }
                if (shown.size > limit) {
                    TextButton(onClick = { limit += 50 }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            t("عرض المزيد", "Show more", "Tampilkan lebih banyak"),
                            color = ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }

    pickFor?.let { (reciter, list) ->
        GlassDialog(
            onDismiss = { pickFor = null },
            title = if (ar) reciter.nameAr else reciter.nameLatin,
            subtitle = t("اختر الرواية أو الأسلوب", "Pick the riwayah or style", "Pilih riwayat atau gaya bacaan"),
            dismissLabel = t("إلغاء", "Cancel", "Batal"),
        ) {
            list.forEach { recitation ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .clickable { choose(reciter, recitation); pickFor = null }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            listOf(recitation.riwayahAr, styleLabel(recitation.style, lang))
                                .filter { it.isNotBlank() }.joinToString(" · ")
                                .ifBlank { recitation.code },
                            color = ink, fontSize = 16.sp, fontWeight = FontWeight.Medium,
                        )
                        Text(
                            t(
                                "${recitation.surahs.size} سورة",
                                "${recitation.surahs.size} surahs",
                                "${recitation.surahs.size} surah tersedia",
                            ),
                            color = inkSoft, fontSize = 13.sp,
                        )
                    }
                }
            }
        }
    }
}

/** Nama gaya bacaan dari API ("murattal", "mujawwad", …) dalam bahasa layar. */
private fun styleLabel(style: String, lang: String): String = when (style.lowercase()) {
    "murattal" -> when (lang) { "ar" -> "مرتّل"; "id" -> "Murattal"; else -> "Murattal" }
    "mujawwad" -> when (lang) { "ar" -> "مجوّد"; "id" -> "Mujawwad"; else -> "Mujawwad" }
    "muallim" -> when (lang) { "ar" -> "معلّم"; "id" -> "Muallim (pengajaran)"; else -> "Muallim (teaching)" }
    else -> style.replaceFirstChar { it.uppercase() }
}
