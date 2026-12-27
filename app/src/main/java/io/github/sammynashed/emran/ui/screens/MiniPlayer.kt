package io.github.sammynashed.emran.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.audio.QuranAudio
import io.github.sammynashed.emran.data.audio.Reciters
import io.github.sammynashed.emran.data.repository.QuranRepository
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.localization.Text

/**
 * Mini-player melayang gaya Quranify: pill kaca berisi surah dan qari yang sedang
 * berbunyi, tombol putar/jeda, ketuk untuk membuka pemutar penuh ([onOpen]).
 *
 * Hanya tampil bila ada murotal yang termuat ([QuranAudio.state] tidak null);
 * bila tidak ada, tidak menggambar apa-apa. Penempatannya (di atas navigasi bawah)
 * urusan pemanggil lewat [modifier].
 *
 * Nama surah dari katalog aplikasi sendiri ([QuranRepository.getChapters],
 * transliterasi Latinnya); nama qari dari [Reciters.byId] supaya qari katalog
 * MP3Quran yang pernah dipilih ikut dikenal.
 */
@Composable
fun MiniPlayer(
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now by QuranAudio.state.collectAsState()
    val state = now ?: return

    val context = LocalContext.current
    val sky = LocalSky.current
    val haptic = LocalHapticFeedback.current

    val surahNames by produceState<Map<Int, String>>(emptyMap()) {
        value = runCatching {
            QuranRepository(context.applicationContext).getChapters()
                .associate { it.id to it.transliteration }
        }.getOrDefault(emptyMap())
    }
    val surahName = surahNames[state.surah]?.takeIf { it.isNotBlank() } ?: "Surah ${state.surah}"
    val reciterName = remember(state.reciter) {
        Reciters.byId(context, state.reciter)?.en?.takeIf { it.isNotBlank() }
            ?: state.reciter.removePrefix("mp3quran_").replace('_', ' ').trim()
                .replaceFirstChar { it.uppercaseChar() }
                .ifBlank { "Qari" }
    }
    val ayahLabel = when {
        state.ayah > 0 -> "Ayat ${state.ayah}"
        state.ayah == 0 -> "Bismillah"
        else -> "Surah utuh"
    }

    Row(
        modifier
            .glassEntrance(0)
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(50), clip = false)
            .clip(RoundedCornerShape(50))
            .background(sky.ground.copy(alpha = 0.94f))
            .border(1.dp, sky.ink.copy(alpha = 0.16f), RoundedCornerShape(50))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpen()
            }
            .heightIn(min = 64.dp)
            .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Lingkaran nomor surah, pengganti foto qari.
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(sky.accent.copy(alpha = 0.85f), sky.far))),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "${state.surah}", color = Color.White, fontSize = 16.sp,
                fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                surahName, color = sky.ink, fontSize = 16.5.sp, lineHeight = 21.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "$reciterName · $ayahLabel",
                color = sky.inkSoft, fontSize = 13.sp, lineHeight = 17.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    QuranAudio.togglePause()
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (state.playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (state.playing) "Jeda murotal" else "Putar murotal",
                tint = sky.onWhite, modifier = Modifier.size(26.dp),
            )
        }
    }
}
