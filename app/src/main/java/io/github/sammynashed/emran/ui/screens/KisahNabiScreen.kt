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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.ui.design.GlassButton
import io.github.sammynashed.emran.ui.design.GlassDivider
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
import java.util.Locale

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
 * Kisah Nabi (stage 6): the 25 prophets in simple Indonesian, big readable type, with a
 * "Dengarkan" button that reads the story aloud with the phone's own Indonesian voice
 * (Android TextToSpeech, id-ID). No account, no network: the text ships in assets.
 */
@Composable
fun KisahNabiScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val sky = LocalSky.current
    io.github.sammynashed.emran.ui.design.InnerPage()
    val kisah by produceState<List<KisahNabi>>(emptyList()) { value = loadKisah(context.applicationContext) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = kisah.firstOrNull { it.id == selectedId }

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
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = Space.screen, end = Space.screen, bottom = 120.dp),
                    ) {
                        itemsIndexed(kisah, key = { _, k -> k.id }) { index, k ->
                            Row(
                                Modifier
                                    .glassEntrance(minOf(index, 12))
                                    .fillMaxWidth()
                                    .pressRow({ selectedId = k.id })
                                    .heightIn(min = 68.dp)
                                    .padding(horizontal = 4.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "${index + 1}",
                                    color = sky.ink.copy(alpha = 0.58f),
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    modifier = Modifier.width(38.dp),
                                )
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(k.nama, color = sky.ink, fontSize = 19.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                                    Text(k.judul, color = sky.inkSoft, fontSize = 14.sp, lineHeight = 19.sp, maxLines = 2)
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = sky.inkSoft,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            GlassDivider()
                        }
                    }
                }
            }
        } else {
            KisahNabiDetail(nabi) { selectedId = null }
        }
    }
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
