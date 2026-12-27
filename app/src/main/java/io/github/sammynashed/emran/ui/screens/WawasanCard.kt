package io.github.sammynashed.emran.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.ListenInsights
import io.github.sammynashed.emran.ui.design.GlassPanel
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.localization.Text

/**
 * Kartu Wawasan di Beranda (gaya Quranify): rentetan hari, menit minggu ini, rekor
 * hari, busur "Dengar hari ini" terhadap target, dan status Senin–Minggu.
 *
 * Status harinya lembut untuk ibu-ibu: hari tercapai lingkaran penuh bercentang,
 * hari belum tercapai lingkaran kosong redup — tanpa X merah yang terasa
 * menghakimi. Hari ini ditandai lingkaran bertepi terang.
 *
 * Angkanya membaca [ListenInsights] dan ikut bergerak selagi murotal berbunyi
 * (lewat [ListenInsights.changes]). [onContinueListening] membuka pemutar/lanjutan
 * dengar; pemanggilnya yang menentukan ke mana.
 */
@Composable
fun WawasanCard(
    onContinueListening: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val sky = LocalSky.current
    val haptic = LocalHapticFeedback.current
    val changes by ListenInsights.changes.collectAsState()

    val data = remember(changes) {
        object {
            val streak = ListenInsights.streakDays(context)
            val weekMinutes = ListenInsights.weekSeconds(context) / 60
            val record = ListenInsights.recordDays(context)
            val today = ListenInsights.todaySeconds(context)
            val goal = ListenInsights.goalMinutes(context)
            val week = ListenInsights.weekStatus(context)
        }
    }
    val fraction = (data.today.toFloat() / (data.goal * 60).coerceAtLeast(1)).coerceIn(0f, 1f)
    val reached = data.today >= data.goal * 60

    GlassPanel(modifier.glassEntrance(2).fillMaxWidth(), cornerRadius = 24.dp) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text("Wawasan", color = sky.ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(
                "Dengar murotal Anda, sedikit demi sedikit",
                color = sky.inkSoft, fontSize = 13.5.sp, lineHeight = 19.sp, maxLines = 2,
            )

            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth()) {
                WawasanStat("${data.streak}", "Rentetan hari", Modifier.weight(1f))
                WawasanStat("${data.weekMinutes}", "Menit minggu ini", Modifier.weight(1f))
                WawasanStat("${data.record}", "Rekor hari", Modifier.weight(1f))
            }

            Spacer(Modifier.height(10.dp))
            // Busur setengah lingkaran: progres dengar hari ini terhadap target.
            Box(Modifier.fillMaxWidth().height(132.dp), contentAlignment = Alignment.BottomCenter) {
                Canvas(Modifier.fillMaxWidth().height(132.dp)) {
                    val stroke = 14.dp.toPx()
                    val arcWidth = minOf(size.width - stroke, (size.height - stroke) * 2f)
                    val left = (size.width - arcWidth) / 2f
                    val top = stroke / 2f
                    val arcSize = Size(arcWidth, arcWidth)
                    drawArc(
                        color = sky.ink.copy(alpha = 0.14f),
                        startAngle = 180f, sweepAngle = 180f, useCenter = false,
                        topLeft = Offset(left, top), size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                    if (fraction > 0f) {
                        drawArc(
                            color = sky.accent,
                            startAngle = 180f, sweepAngle = 180f * fraction, useCenter = false,
                            topLeft = Offset(left, top), size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Dengar hari ini", color = sky.inkSoft, fontSize = 13.5.sp, maxLines = 1)
                    Text(
                        formatMinutesSeconds(data.today),
                        color = sky.ink, fontSize = 34.sp, lineHeight = 40.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false,
                    )
                    Text(
                        "dari target ${data.goal} menit",
                        color = sky.inkSoft, fontSize = 13.5.sp, maxLines = 1,
                    )
                }
            }
            Text(
                if (reached) "Target hari ini tercapai, alhamdulillah."
                else "Tidak apa-apa pelan-pelan, yang penting setiap hari.",
                color = sky.inkSoft, fontSize = 13.5.sp, lineHeight = 19.sp,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            )

            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                data.week.forEach { day ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            day.label,
                            color = if (day.isToday) sky.ink else sky.inkSoft,
                            fontSize = 12.5.sp,
                            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1, softWrap = false,
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        day.goalReached -> sky.accent
                                        day.isToday -> sky.ink.copy(alpha = 0.10f)
                                        else -> Color.Transparent
                                    },
                                )
                                .border(
                                    width = if (day.isToday && !day.goalReached) 2.dp else 1.5.dp,
                                    color = when {
                                        day.goalReached -> sky.accent
                                        day.isToday -> sky.accent
                                        else -> sky.ink.copy(alpha = if (day.isFuture) 0.12f else 0.22f)
                                    },
                                    shape = CircleShape,
                                )
                                .semantics {
                                    contentDescription = when {
                                        day.goalReached -> "${day.label}: target tercapai"
                                        day.isToday -> "${day.label}: hari ini, belum tercapai"
                                        day.isFuture -> "${day.label}: belum tiba"
                                        else -> "${day.label}: belum tercapai"
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                day.goalReached -> Icon(
                                    Icons.Default.Check, contentDescription = null,
                                    tint = sky.onWhite, modifier = Modifier.size(19.dp),
                                )
                                day.isToday -> Box(
                                    Modifier.size(7.dp).clip(CircleShape).background(sky.accent),
                                )
                            }
                        }
                        if (day.isToday) {
                            Spacer(Modifier.height(4.dp))
                            Text("hari ini", color = sky.inkSoft, fontSize = 10.5.sp, maxLines = 1, softWrap = false)
                        } else {
                            Spacer(Modifier.height(19.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(27.dp))
                    .background(Color.White)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onContinueListening()
                    }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = sky.onWhite, modifier = Modifier.size(22.dp))
                Spacer(Modifier.size(8.dp))
                Text(
                    "Lanjut dengar", color = sky.onWhite, fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun WawasanStat(value: String, label: String, modifier: Modifier = Modifier) {
    val sky = LocalSky.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value, color = sky.ink, fontSize = 26.sp, lineHeight = 32.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false,
        )
        Text(
            label, color = sky.inkSoft, fontSize = 12.5.sp, lineHeight = 17.sp,
            textAlign = TextAlign.Center, maxLines = 2,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

/** "1:37" — menit:detik, menit boleh lebih dari 59. */
private fun formatMinutesSeconds(totalSeconds: Int): String {
    val s = totalSeconds.coerceAtLeast(0)
    return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
}
