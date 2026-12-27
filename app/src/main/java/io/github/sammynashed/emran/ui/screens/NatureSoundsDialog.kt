package io.github.sammynashed.emran.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.audio.NatureSounds
import io.github.sammynashed.emran.data.audio.QuranAudio
import io.github.sammynashed.emran.ui.design.GlassDialog
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.localization.LocalAppLanguage
import io.github.sammynashed.emran.ui.localization.Text

/**
 * Suara alam bersama murotal: pilih satu suara (hujan, ombak, …) yang berputar terus,
 * atur volume murotal dan volume alam sendiri-sendiri. Dialog kaca yang sama dengan
 * dialog lain di Emran (spring yang sama), bahasa mengikuti aplikasi.
 */
@Composable
fun NatureSoundsDialog(onDismiss: () -> Unit) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val sky = LocalSky.current
    val haptic = LocalHapticFeedback.current
    fun t(arText: String, enText: String, idText: String) = when (lang) {
        "ar" -> arText; "id" -> idText; else -> enText
    }
    val selected by NatureSounds.selected.collectAsState()
    val naturePlaying by NatureSounds.playing.collectAsState()
    val natureVolume by NatureSounds.volume.collectAsState()
    val murotalVolume by QuranAudio.volume.collectAsState()

    LaunchedEffect(Unit) {
        NatureSounds.load(context)
        QuranAudio.loadVolume(context)
    }

    GlassDialog(
        onDismiss = onDismiss,
        title = t("أصوات الطبيعة", "Nature sounds", "Suara alam"),
        subtitle = t(
            "تُسمَع مع التلاوة وتتكرّر بهدوء. مؤقّت النوم يخفّضهما معًا ثم يوقفهما.",
            "Plays along with the recitation, looping gently. The sleep timer fades both out together.",
            "Berbunyi bersama murotal dan berputar terus. Timer tidur mengecilkan keduanya lalu menghentikannya.",
        ),
        dismissLabel = t("إغلاق", "Close", "Tutup"),
    ) {
        // Delapan suara, dua per baris, tombol besar untuk ibu-ibu.
        NatureSounds.ALL.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { sound ->
                    val on = selected?.id == sound.id && naturePlaying
                    Row(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .background(if (on) sky.accent.copy(alpha = 0.22f) else sky.ink.copy(alpha = 0.06f))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (on) NatureSounds.stop() else NatureSounds.play(context, sound)
                            }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            when (lang) { "ar" -> sound.nameAr; "id" -> sound.nameId; else -> sound.nameEn },
                            color = sky.ink, fontSize = 15.5.sp,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
        }
        if (selected != null) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Color.Transparent)
                    .clickable { NatureSounds.stop() }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(
                    t("إيقاف صوت الطبيعة", "Turn nature sound off", "Matikan suara alam"),
                    color = sky.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        VolumeRow(
            label = t("حجم التلاوة", "Recitation volume", "Volume murotal"),
            value = murotalVolume,
            onChange = { QuranAudio.setVolume(context, it) },
        )
        VolumeRow(
            label = t("حجم الطبيعة", "Nature volume", "Volume suara alam"),
            value = natureVolume,
            onChange = { NatureSounds.setVolume(context, it) },
        )
        Text(
            t(
                "الأصوات مجانية برخصة CC0 ومضمّنة في التطبيق، تعمل بلا إنترنت.",
                "The sounds are CC0 and bundled in the app, so they work offline.",
                "Suara-suara ini gratis berlisensi CC0 dan sudah ada di dalam aplikasi, jadi bisa tanpa internet.",
            ),
            color = sky.inkSoft, fontSize = 12.5.sp, lineHeight = 17.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun VolumeRow(label: String, value: Float, onChange: (Float) -> Unit) {
    val sky = LocalSky.current
    Column(Modifier.fillMaxWidth()) {
        Text(label, color = sky.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = sky.ink,
                activeTrackColor = sky.accent,
                inactiveTrackColor = sky.ink.copy(alpha = 0.18f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
