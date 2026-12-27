package io.github.sammynashed.emran.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.ui.design.GlassButton
import io.github.sammynashed.emran.ui.design.GlassPanel
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.ScreenHeader
import io.github.sammynashed.emran.ui.design.Space
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.design.pressRow
import io.github.sammynashed.emran.ui.localization.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.LocalDate
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** One prophet's story, from assets/kisah/kisah-nabi.json (written for Hafizh Hub, simple Indonesian). */
private class KisahNabi(
    val id: String,
    val nama: String,
    val judul: String,
    val paragraf: List<String>,
    val hikmah: String,
    val rujukan: String,
)

private suspend fun loadKisah(context: android.content.Context): List<KisahNabi> = withContext(Dispatchers.IO) {
    runCatching {
        val root = JSONObject(
            context.assets.open("kisah/kisah-nabi.json").bufferedReader().use { it.readText() }
        )
        val arr = root.getJSONArray("nabi")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val p = o.getJSONArray("paragraf")
            KisahNabi(
                id = o.getString("id"),
                nama = o.getString("nama"),
                judul = o.getString("judul"),
                paragraf = (0 until p.length()).map { p.getString(it) },
                hikmah = o.getString("hikmah"),
                rujukan = o.getString("rujukan"),
            )
        }
    }.getOrDefault(emptyList())
}

/** Same soft deceleration as the app's screen pushes (MainActivity's NavEase). */
private val KisahNavEase = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

/**
 * Kisah Nabi: 25 nabi dalam bahasa Indonesia sederhana, tulisan besar yang enak
 * dibaca ibu-ibu. Di atas ada kartu "Populer hari ini" (berganti tiap hari) dengan
 * sampul yang digambar sendiri — gradasi dan ornamen, tanpa wajah nabi dan tanpa
 * gambar dari aplikasi lain — lalu grid Para Nabi bersampul mini berbeda warna.
 * Detailnya punya tombol "Dengarkan" yang membacakan kisah dengan suara bahasa
 * Indonesia HP sendiri (Android TextToSpeech, id-ID). Tanpa akun, tanpa internet:
 * teksnya sudah ada di dalam aplikasi.
 */
@Composable
fun KisahNabiScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val sky = LocalSky.current
    io.github.sammynashed.emran.ui.design.InnerPage()
    val kisah by produceState<List<KisahNabi>>(emptyList()) { value = loadKisah(context.applicationContext) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = kisah.firstOrNull { it.id == selectedId }
    // Kisah yang pernah dibuka: tombol kartu populer jadi "Lanjutkan", bukan "Mulai".
    var opened by remember {
        mutableStateOf(
            context.getSharedPreferences("emran_settings", android.content.Context.MODE_PRIVATE)
                .getStringSet("kisah_dibuka", emptySet())?.toSet() ?: emptySet(),
        )
    }
    fun open(k: KisahNabi) {
        if (k.id !in opened) {
            opened = opened + k.id
            context.getSharedPreferences("emran_settings", android.content.Context.MODE_PRIVATE)
                .edit().putStringSet("kisah_dibuka", opened).apply()
        }
        selectedId = k.id
    }

    BackHandler(enabled = selected != null) { selectedId = null }

    AnimatedContent(
        targetState = selected,
        transitionSpec = {
            val dir = if (targetState != null) 1 else -1
            (slideInHorizontally(tween(320, easing = KisahNavEase)) { w -> dir * w / 5 } + fadeIn(tween(260))) togetherWith
                (slideOutHorizontally(tween(320, easing = KisahNavEase)) { w -> -dir * w / 8 } + fadeOut(tween(180)))
        },
        label = "kisahNabi",
        modifier = Modifier.fillMaxSize(),
    ) { nabi ->
        if (nabi == null) {
            Column(Modifier.fillMaxSize()) {
                ScreenHeader(
                    title = "Kisah Nabi",
                    subtitle = "25 nabi, diceritakan dengan bahasa sederhana",
                    onBack = onBack,
                    modifier = Modifier.padding(horizontal = Space.screen),
                )
                if (kisah.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Memuat kisah…", color = sky.inkSoft, fontSize = 16.sp)
                    }
                } else {
                    val popularIndex = remember(kisah.size) {
                        LocalDate.now().dayOfYear % kisah.size
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = Space.screen, end = Space.screen, top = 6.dp, bottom = 120.dp,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        item(span = { GridItemSpan(2) }) {
                            PopularKisahCard(
                                kisah = kisah[popularIndex],
                                index = popularIndex,
                                started = kisah[popularIndex].id in opened,
                                onOpen = { open(kisah[popularIndex]) },
                            )
                        }
                        item(span = { GridItemSpan(2) }) {
                            Column(Modifier.padding(top = 4.dp)) {
                                Text(
                                    "Para Nabi", color = sky.ink, fontSize = 21.sp,
                                    fontWeight = FontWeight.SemiBold, maxLines = 1,
                                )
                                Text(
                                    "Ketuk sampul untuk membaca atau mendengarkan kisahnya",
                                    color = sky.inkSoft, fontSize = 13.5.sp, lineHeight = 19.sp, maxLines = 2,
                                )
                            }
                        }
                        itemsIndexed(kisah, key = { _, k -> k.id }) { index, k ->
                            KisahGridCard(kisah = k, index = index, onOpen = { open(k) })
                        }
                    }
                }
            }
        } else {
            KisahNabiDetail(nabi) { selectedId = null }
        }
    }
}

/** Kartu besar "Populer hari ini": sampul buatan sendiri, sinopsis, tombol Mulai/Lanjutkan. */
@Composable
private fun PopularKisahCard(kisah: KisahNabi, index: Int, started: Boolean, onOpen: () -> Unit) {
    val sky = LocalSky.current
    val haptic = LocalHapticFeedback.current
    Column(
        Modifier
            .glassEntrance(0)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(sky.ink.copy(alpha = 0.06f))
            .border(1.dp, sky.ink.copy(alpha = 0.10f), RoundedCornerShape(24.dp)),
    ) {
        Box(Modifier.fillMaxWidth().height(208.dp)) {
            Canvas(Modifier.fillMaxSize()) { drawKisahCover(index, big = true) }
            Column(
                Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        "Populer hari ini", color = Color.White, fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    kisah.nama, color = Color.White, fontSize = 29.sp, lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold, maxLines = 2,
                )
                Text(
                    kisah.judul, color = Color.White.copy(alpha = 0.88f), fontSize = 15.sp,
                    lineHeight = 21.sp, maxLines = 2,
                )
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(
                kisah.paragraf.firstOrNull().orEmpty(),
                color = sky.ink, fontSize = 15.5.sp, lineHeight = 23.sp,
                maxLines = 3, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Baca di Al-Qur'an: ${kisah.rujukan}",
                color = sky.inkSoft, fontSize = 12.5.sp, lineHeight = 18.sp, maxLines = 2,
            )
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(27.dp))
                    .background(Color.White)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpen()
                    }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = sky.onWhite, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (started) "Lanjutkan" else "Mulai",
                    color = sky.onWhite, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
                )
            }
        }
    }
}

/** Satu sampul mini di grid Para Nabi. */
@Composable
private fun KisahGridCard(kisah: KisahNabi, index: Int, onOpen: () -> Unit) {
    val sky = LocalSky.current
    Column(
        Modifier
            .glassEntrance(minOf(index + 1, 10))
            .fillMaxWidth()
            .pressRow(onOpen, corner = 18.dp)
            .padding(4.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(16.dp)),
        ) {
            Canvas(Modifier.fillMaxSize()) { drawKisahCover(index, big = false) }
            Text(
                "${index + 1}",
                color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 10.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            kisah.nama, color = sky.ink, fontSize = 16.sp, lineHeight = 21.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 2,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Text(
            kisah.judul, color = sky.inkSoft, fontSize = 12.5.sp, lineHeight = 17.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

// ---- Sampul buatan sendiri: gradasi + ornamen, tanpa wajah, tanpa gambar orang lain. ----

private class KisahPalette(val top: Color, val bottom: Color, val ornament: Color)

private val KISAH_PALETTES = listOf(
    KisahPalette(Color(0xFF0E3A3A), Color(0xFF06201F), Color(0xFFE8C877)),
    KisahPalette(Color(0xFF1D2A5E), Color(0xFF0B1230), Color(0xFFF0D9A0)),
    KisahPalette(Color(0xFF5E1F2E), Color(0xFF2A0D16), Color(0xFFF2C894)),
    KisahPalette(Color(0xFF14532D), Color(0xFF07271A), Color(0xFFEAD9A4)),
    KisahPalette(Color(0xFF3B215E), Color(0xFF1B0F30), Color(0xFFE6CFF2)),
    KisahPalette(Color(0xFF0F3D5C), Color(0xFF072236), Color(0xFFBFE3F2)),
    KisahPalette(Color(0xFF5C3A14), Color(0xFF2E1C08), Color(0xFFF5D9A8)),
    KisahPalette(Color(0xFF334155), Color(0xFF141E2E), Color(0xFFD8E2F0)),
)

/**
 * Sampul satu kisah. Motifnya berganti-ganti (bulan sabit, ombak, lengkung pintu,
 * matahari terbit) dan warnanya berbeda per nabi, tetapi selalu ornamen dan alam —
 * tidak pernah wajah atau sosok nabi.
 */
private fun DrawScope.drawKisahCover(index: Int, big: Boolean) {
    val palette = KISAH_PALETTES[index % KISAH_PALETTES.size]
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(palette.top, palette.bottom)))
    // Cahaya lembut dari atas.
    drawCircle(
        Brush.radialGradient(
            listOf(palette.ornament.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(w * 0.78f, h * 0.10f), radius = w * 0.55f,
        ),
        radius = w * 0.55f, center = Offset(w * 0.78f, h * 0.10f),
    )
    // Bintang/titik ornamen, tetap sama untuk nabi yang sama.
    val random = Random(index * 7919 + 13)
    repeat(if (big) 42 else 24) {
        val x = random.nextFloat() * w
        val y = random.nextFloat() * h * 0.72f
        val r = (if (big) 2.6f else 2f) * (0.5f + random.nextFloat())
        drawCircle(Color.White.copy(alpha = 0.25f + random.nextFloat() * 0.5f), r, Offset(x, y))
    }

    val gold = palette.ornament
    when (index % 4) {
        0 -> { // Bulan sabit.
            val c = Offset(w * 0.76f, h * 0.30f)
            val r = h * 0.17f
            drawCircle(gold.copy(alpha = 0.92f), r, c)
            drawCircle(palette.top.copy(alpha = 0.92f), r * 0.86f, Offset(c.x + r * 0.45f, c.y - r * 0.28f))
        }
        1 -> { // Ombak berlapis.
            for (row in 0..2) {
                val baseY = h * (0.52f + row * 0.13f)
                val path = Path().apply {
                    moveTo(-w * 0.05f, baseY)
                    var x = -w * 0.05f
                    var up = row % 2 == 0
                    while (x < w * 1.05f) {
                        val step = w * 0.18f
                        quadraticBezierTo(x + step / 2f, baseY + if (up) -h * 0.07f else h * 0.07f, x + step, baseY)
                        x += step
                        up = !up
                    }
                }
                drawPath(path, gold.copy(alpha = 0.55f - row * 0.14f), style = Stroke(width = if (big) 3.4f else 2.6f))
            }
        }
        2 -> { // Lengkung pintu berlapis.
            for (layer in 0..2) {
                val inset = w * (0.30f + layer * 0.055f)
                val top = h * (0.16f + layer * 0.07f)
                val path = Path().apply {
                    moveTo(inset, h * 0.94f)
                    lineTo(inset, top + (w - inset * 2f) / 2f)
                    arcTo(
                        rect = androidx.compose.ui.geometry.Rect(inset, top, w - inset, top + (w - inset * 2f)),
                        startAngleDegrees = 180f, sweepAngleDegrees = 180f, forceMoveTo = false,
                    )
                    lineTo(w - inset, h * 0.94f)
                }
                drawPath(path, gold.copy(alpha = 0.75f - layer * 0.2f), style = Stroke(width = if (big) 3.2f else 2.4f))
            }
        }
        else -> { // Matahari terbit dengan sinar pendek.
            val c = Offset(w * 0.74f, h * 0.34f)
            val r = h * 0.13f
            drawCircle(gold.copy(alpha = 0.95f), r, c)
            for (i in 0 until 12) {
                val angle = i * PI / 6.0
                val inner = r * 1.45f
                val outer = r * 1.95f
                drawLine(
                    gold.copy(alpha = 0.75f),
                    Offset(c.x + (cos(angle) * inner).toFloat(), c.y + (sin(angle) * inner).toFloat()),
                    Offset(c.x + (cos(angle) * outer).toFloat(), c.y + (sin(angle) * outer).toFloat()),
                    strokeWidth = if (big) 3.4f else 2.6f,
                )
            }
        }
    }

    // Bukit gelap di bawah, seperti sampul buku.
    val hill = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.84f)
        quadraticBezierTo(w * 0.30f, h * 0.68f, w * 0.58f, h * 0.84f)
        quadraticBezierTo(w * 0.82f, h * 0.96f, w, h * 0.86f)
        lineTo(w, h)
        close()
    }
    drawPath(hill, Color.Black.copy(alpha = 0.30f))
    // Garis tepi ganda ala sampul buku.
    val edge = if (big) 12f else 9f
    drawRoundRect(
        gold.copy(alpha = 0.55f),
        topLeft = Offset(edge, edge), size = Size(w - edge * 2f, h - edge * 2f),
        cornerRadius = CornerRadius(14f, 14f), style = Stroke(width = 2f),
    )
    drawRoundRect(
        gold.copy(alpha = 0.28f),
        topLeft = Offset(edge + 6f, edge + 6f), size = Size(w - (edge + 6f) * 2f, h - (edge + 6f) * 2f),
        cornerRadius = CornerRadius(10f, 10f), style = Stroke(width = 1.4f),
    )
    // Gelapkan bawah supaya tulisan di atas sampul terbaca.
    drawRect(
        Brush.verticalGradient(
            listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f)),
            startY = h * 0.45f, endY = h,
        ),
    )
}

@Composable
private fun KisahNabiDetail(nabi: KisahNabi, onBack: () -> Unit) {
    val context = LocalContext.current
    val sky = LocalSky.current

    // The phone's own voice, in Indonesian. If the phone has no Indonesian voice installed,
    // say so plainly instead of reading Indonesian words with a foreign accent.
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    var ttsNoIndonesian by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }

    DisposableEffect(nabi.id) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = engine?.setLanguage(Locale("id", "ID"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    ttsNoIndonesian = true
                } else {
                    engine?.setSpeechRate(0.92f)
                    engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) { speaking = true }
                        override fun onDone(utteranceId: String?) {
                            if (utteranceId == "kisah-terakhir") speaking = false
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) { speaking = false }
                        override fun onError(utteranceId: String?, errorCode: Int) { speaking = false }
                    })
                    ttsReady = true
                }
            } else {
                ttsNoIndonesian = true
            }
        }
        tts = engine
        onDispose {
            engine?.stop()
            engine?.shutdown()
            speaking = false
        }
    }

    fun dengarkan() {
        val engine = tts ?: return
        speaking = true
        val bagian = listOf(nabi.nama + ". " + nabi.judul + ".") + nabi.paragraf +
            listOf("Hikmahnya: " + nabi.hikmah)
        bagian.forEachIndexed { i, teks ->
            engine.speak(
                teks,
                if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                null,
                if (i == bagian.lastIndex) "kisah-terakhir" else "kisah-$i",
            )
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = nabi.nama,
            subtitle = nabi.judul,
            onBack = onBack,
            modifier = Modifier.padding(horizontal = Space.screen),
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.screen)
                .padding(bottom = 120.dp),
        ) {
            // Listen / stop: big, clear buttons for older readers.
            if (ttsNoIndonesian) {
                GlassPanel(Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Text(
                        "Suara bahasa Indonesia belum ada di HP ini, jadi kisah belum bisa dibacakan. " +
                            "Bisa diaktifkan di Pengaturan HP, bagian Bahasa dan masukan, lalu keluaran teks ke ucapan.",
                        color = sky.ink,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    )
                }
                Spacer(Modifier.height(Space.lg))
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassButton(
                        label = if (speaking) "Sedang dibacakan…" else "Dengarkan",
                        onClick = { if (ttsReady && !speaking) dengarkan() },
                        filled = true,
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                    )
                    if (speaking) {
                        GlassButton(
                            label = "Berhenti",
                            onClick = { tts?.stop(); speaking = false },
                            filled = false,
                            modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                        )
                    }
                }
                Spacer(Modifier.height(Space.lg))
            }

            nabi.paragraf.forEachIndexed { i, teks ->
                Text(
                    teks,
                    color = sky.ink,
                    fontSize = 19.sp,
                    lineHeight = 30.sp,
                    modifier = Modifier.glassEntrance(minOf(i, 8)).padding(horizontal = 4.dp),
                )
                Spacer(Modifier.height(Space.lg))
            }

            GlassPanel(Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Text("Hikmah", color = sky.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(nabi.hikmah, color = sky.ink, fontSize = 18.sp, lineHeight = 28.sp)
                }
            }
            Spacer(Modifier.height(Space.lg))
            Text(
                "Baca di Al-Qur'an: ${nabi.rujukan}",
                color = sky.inkSoft,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}
