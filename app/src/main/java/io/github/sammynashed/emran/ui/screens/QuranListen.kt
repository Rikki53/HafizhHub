package io.github.sammynashed.emran.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.audio.AudioDownloadWorker
import io.github.sammynashed.emran.data.audio.AudioStore
import io.github.sammynashed.emran.data.audio.QuranAudio
import io.github.sammynashed.emran.data.audio.Reciters
import kotlinx.coroutines.launch

/**
 * Listen mushaf asli Emran: dengarkan sambil membaca, per ayat, dari panel
 * mushaf. Suaranya qari bawaan per-ayat Emran dan dipilih di tempat ini juga;
 * tidak masuk halaman Qari (Qari untuk mendengarkan saja di pemutar).
 */
@Composable
fun QuranListenRow(
    surah: Int,
    surahName: String,
    /** Words in the surah, for the download size. */
    surahWords: Int,
    /** First ayah of this surah on the page in view, where "play" starts. */
    startAyah: Int,
    theme: QuranThemeMode,
    lang: String,
) {
    val ar = lang == "ar"
    val id = lang == "id"
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val changes by AudioStore.changes.collectAsState()
    var voiceTick by remember { mutableStateOf(0) }
    var choosingVoice by remember { mutableStateOf(false) }
    val reciter = remember(changes, voiceTick) {
        val saved = context.getSharedPreferences("emran_settings", android.content.Context.MODE_PRIVATE)
            .getString("listen_reciter", null)
        Reciters.ALL.firstOrNull { it.id == saved && !it.wholeSurah }
            ?: Reciters.chosen(context).takeIf { !it.wholeSurah }
            ?: Reciters.ALL.first()
    }
    val installed = remember(changes, reciter, surah) { AudioStore.isInstalled(context, reciter.id, surah) }
    val progressFlow = remember(reciter) { AudioDownloadWorker.progress(context, reciter) }
    val progress by progressFlow.collectAsState(initial = null)
    val now by QuranAudio.state.collectAsState()
    val ink = theme.textColor

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = ink.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                if (ar) reciter.ar else reciter.en,
                color = ink.copy(alpha = 0.85f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f), maxLines = 1,
            )
            TextButton(onClick = { choosingVoice = !choosingVoice }) {
                Text(when { ar -> "تغيير القارئ"; id -> "Ganti suara"; else -> "Change voice" }, color = ink.copy(alpha = 0.75f), fontSize = 13.sp)
            }
        }

        if (choosingVoice) {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 240.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Reciters.ALL.filter { !it.wholeSurah }.forEach { voice ->
                    Row(
                        Modifier.fillMaxWidth()
                            .clickable {
                                context.getSharedPreferences(
                                    "emran_settings", android.content.Context.MODE_PRIVATE,
                                ).edit().putString("listen_reciter", voice.id).apply()
                                choosingVoice = false
                                voiceTick++
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            if (ar) voice.ar else voice.en,
                            color = ink, fontSize = 15.sp,
                            fontWeight = if (voice.id == reciter.id) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f), maxLines = 1,
                        )
                        if (voice.id == reciter.id) {
                            Icon(Icons.Filled.Check, null, tint = ink, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        val playingHere = now?.let { it.surah == surah && it.reciter == reciter.id } == true
        when {
            !reciter.has(surah) -> Text(
                when {
                    ar -> "هذه السورة غير مسجّلة بصوت ${reciter.ar}. اختر قارئًا آخر لها."
                    id -> "Surah ini tidak ada rekamannya oleh ${reciter.en}. Pilih qari lain untuk surah ini."
                    else -> "${reciter.en} has no recording of this surah. Pick another voice for it."
                },
                color = ink.copy(alpha = 0.8f), fontSize = 13.sp, lineHeight = 19.sp,
            )
            playingHere -> {
                // Media controls read left-to-right in every language, like on any player.
                androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { QuranAudio.stop() }) {
                            Icon(Icons.Filled.Close, if (ar) "إيقاف" else "Stop", tint = ink)
                        }
                        // In Arabic the next ayah sits to the left, as pages turn.
                        IconButton(onClick = { if (ar) QuranAudio.next() else QuranAudio.previous() }) {
                            Icon(Icons.Filled.SkipPrevious, if (ar) "الآية التالية" else "Previous ayah", tint = ink)
                        }
                        Button(
                            onClick = { QuranAudio.togglePause() },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = ink, contentColor = theme.backgroundColor),
                            modifier = Modifier.height(52.dp).width(88.dp),
                        ) {
                            Icon(if (now?.playing == true) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (ar) "إيقاف مؤقت" else "Pause")
                        }
                        IconButton(onClick = { if (ar) QuranAudio.previous() else QuranAudio.next() }) {
                            Icon(Icons.Filled.SkipNext, if (ar) "الآية السابقة" else "Next ayah", tint = ink)
                        }
                        Spacer(Modifier.size(48.dp))
                    }
                }
            }
            installed -> Button(
                onClick = { scope.launch { runCatching { QuranAudio.play(context, reciter, surah, surahName, startAyah) } } },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = ink, contentColor = theme.backgroundColor),
            ) {
                Icon(Icons.Filled.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    // A whole-surah recording has no ayah timings: it can only start at the top.
                    when {
                        startAyah > 1 && !reciter.wholeSurah ->
                            when { ar -> "استمع من الآية $startAyah"; id -> "Dengarkan dari ayat $startAyah"; else -> "Listen from ayah $startAyah" }
                        id -> "Dengarkan surah ini"
                        ar -> "استمع إلى السورة"
                        else -> "Listen to the surah"
                    },
                    fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                )
            }
            progress != null -> {
                val (done, total) = progress!!
                Text(
                    when {
                        ar -> "جارٍ التنزيل… ${if (total > 0) done * 100 / total else 0}%"
                        id -> "Mengunduh… ${if (total > 0) done * 100 / total else 0}%"
                        else -> "Downloading… ${if (total > 0) done * 100 / total else 0}%"
                    },
                    color = ink.copy(alpha = 0.8f), fontSize = 13.sp,
                )
                LinearProgressIndicator(
                    progress = { if (total > 0) done.toFloat() / total else 0f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = ink, trackColor = ink.copy(alpha = 0.15f),
                )
            }
            else -> {
                val mb = (AudioStore.surahBytes(reciter, surahWords) / 1_000_000.0).let { if (it < 1) 1 else Math.round(it).toInt() }
                Button(
                    onClick = { AudioDownloadWorker.enqueue(context, reciter, listOf(surah)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = ink.copy(alpha = 0.08f), contentColor = ink),
                ) {
                    Icon(Icons.Filled.Download, null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            ar -> "نزّل السورة · $mb م.ب"
                            id -> "Unduh surah ini · sekitar $mb MB"
                            else -> "Download · $mb MB"
                        },
                        fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
