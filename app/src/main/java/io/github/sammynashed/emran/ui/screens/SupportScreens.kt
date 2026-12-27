package io.github.sammynashed.emran.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.SupportNudge
import io.github.sammynashed.emran.ui.design.GlassDialog
import io.github.sammynashed.emran.ui.design.GlassDivider
import io.github.sammynashed.emran.ui.design.GlassGroup
import io.github.sammynashed.emran.ui.design.GlassSegmented
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.SettingsRow
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.localization.LocalAppLanguage
import io.github.sammynashed.emran.ui.localization.Text

/**
 * Halaman dukungan dalam satu tema Hafizh Hub/Emran: baris kaca di atas langit
 * hidup, tipografi aplikasi (bukan Text M3 mentah), dan isi yang naik
 * berurutan dengan glassEntrance spring. Dialog pengingat membuka dengan
 * spring GlassDialog yang sama seperti dialog lain.
 *
 * Tujuan dukungannya tetap apa adanya: Ko-fi dan ShamCash milik pengembang
 * Emran, proyek asal Hafizh Hub — bukan rekening Hafizh Hub/Riki. Teksnya
 * mengatakan itu dengan jelas agar tidak ada yang salah kirim.
 */

@Composable
private fun supportLang(ar: Boolean): String =
    if (ar) "ar" else LocalAppLanguage.current.takeIf { it == "en" } ?: "id"

private fun supportLeadLang(lang: String): String = when (lang) {
    "ar" -> "Hafizh Hub مجاني وسيبقى كذلك. إن نفعك وأحببت دعم استمرار أصله Emran ومطوّره، فهذه طرق الدعم."
    "en" -> "Hafizh Hub is free and will stay free. If it helped you and you'd like to support Emran, the upstream project it is built on, and its developer, here's how."
    else -> "Hafizh Hub gratis dan akan tetap gratis. Bila bermanfaat dan Anda ingin mendukung Emran — proyek asal aplikasi ini — beserta pengembangnya, inilah caranya."
}

/** Kalimat pembuka dukungan. Tanda tangan lama dipertahankan untuk pemanggil lama. */
fun supportLead(ar: Boolean): String = supportLeadLang(if (ar) "ar" else "id")

private fun openKofi(context: Context) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(SupportNudge.KOFI)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

private fun copySham(context: Context, lang: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("ShamCash", SupportNudge.SHAM))
    Toast.makeText(
        context,
        when (lang) {
            "ar" -> "تم نسخ العنوان"
            "en" -> "Address copied"
            else -> "Alamat disalin"
        },
        Toast.LENGTH_SHORT,
    ).show()
}

/** Dua cara mendukung pengembang Emran: Ko-fi (kartu/PayPal) dan ShamCash (Suriah). */
@Composable
fun SupportOptionsGroup(ar: Boolean) {
    val lang = supportLang(ar)
    val context = LocalContext.current
    GlassGroup {
        SettingsRow(
            icon = Icons.Outlined.CreditCard, minHeight = 50.dp,
            title = "Ko-fi (Emran)",
            value = when (lang) {
                "ar" -> "بالبطاقة أو PayPal"
                "en" -> "Card or PayPal"
                else -> "Kartu atau PayPal"
            },
            onClick = { openKofi(context) },
        )
        GlassDivider()
        SettingsRow(
            icon = Icons.Outlined.AccountBalanceWallet, minHeight = 50.dp,
            title = when (lang) {
                "ar" -> "شام كاش (سوريا)"
                "en" -> "ShamCash (Syria)"
                else -> "ShamCash (Suriah)"
            },
            value = when (lang) {
                "ar" -> "انسخ العنوان"
                "en" -> "Copy address"
                else -> "Salin alamat"
            },
            onClick = { copySham(context, lang) },
        )
    }
}

/** Pengaturan > Bantuan & tentang > Dukung. */
@Composable
fun SupportPageContent() {
    val ar = LocalAppLanguage.current == "ar"
    val lang = supportLang(ar)
    val context = LocalContext.current
    val sky = LocalSky.current
    var remind by remember { mutableStateOf(SupportNudge.enabled(context)) }
    Text(
        supportLeadLang(lang),
        color = sky.inkSoft, fontSize = 15.sp, lineHeight = 22.sp,
        modifier = Modifier.glassEntrance(0).padding(horizontal = 4.dp, vertical = 2.dp),
    )
    Spacer(Modifier.height(16.dp))
    ColumnEntrance(index = 1) { SupportOptionsGroup(ar) }
    Spacer(Modifier.height(16.dp))
    GlassGroup(Modifier.glassEntrance(2)) {
        SettingsRow(
            icon = Icons.Outlined.NotificationsNone, minHeight = 50.dp,
            title = when (lang) {
                "ar" -> "تذكير هادئ"
                "en" -> "A quiet reminder"
                else -> "Pengingat yang tenang"
            },
            onClick = null,
            trailing = {
                GlassSegmented(
                    // Kontrolnya kiri-ke-kanan; dalam bahasa Arab pilihan pertama di kanan.
                    options = listOf(
                        "on" to when (lang) {
                            "ar" -> "مفعّل"
                            "en" -> "On"
                            else -> "Aktif"
                        },
                        "off" to when (lang) {
                            "ar" -> "متوقف"
                            "en" -> "Off"
                            else -> "Mati"
                        },
                    ).let { if (ar) it.reversed() else it },
                    selectedKey = if (remind) "on" else "off",
                    onSelect = { remind = it == "on"; SupportNudge.setEnabled(context, remind) },
                    modifier = Modifier.width(if (ar) 150.dp else 132.dp),
                )
            },
        )
    }
}

/** Pembungkus animasi masuk kaca untuk sekelompok baris. */
@Composable
private fun ColumnEntrance(index: Int, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Column(Modifier.glassEntrance(index)) { content() }
}

/**
 * Beranda menampung ini. Sekali, setelah tiga minggu pemakaian (dan paling
 * banyak sekali lagi 60 hari kemudian), kartu yang bisa ditutup mengatakan
 * Hafizh Hub gratis dan cara mendukung proyek asalnya. "Nanti saja" menutupnya;
 * "Jangan ingatkan lagi" mematikan pengingat selamanya.
 */
@Composable
fun SupportNudgeHost() {
    val context = LocalContext.current
    val ar = LocalAppLanguage.current == "ar"
    val lang = supportLang(ar)
    var show by remember { mutableStateOf(SupportNudge.due(context)) }
    if (!show) return
    LaunchedEffect(Unit) { SupportNudge.markShown(context) }
    GlassDialog(
        onDismiss = { show = false },
        title = when (lang) {
            "ar" -> "ادعم Emran"
            "en" -> "Support Emran"
            else -> "Dukung Emran"
        },
        dismissLabel = when (lang) {
            "ar" -> "ليس الآن"
            "en" -> "Not now"
            else -> "Nanti saja"
        },
    ) {
        Text(
            supportLeadLang(lang),
            color = LocalSky.current.inkSoft, fontSize = 15.sp, lineHeight = 22.sp,
            modifier = Modifier.glassEntrance(0),
        )
        Spacer(Modifier.height(14.dp))
        ColumnEntrance(index = 1) { SupportOptionsGroup(ar) }
        Spacer(Modifier.height(10.dp))
        GlassGroup(Modifier.glassEntrance(2)) {
            SettingsRow(
                icon = Icons.Outlined.NotificationsNone, minHeight = 46.dp, chevron = false,
                title = when (lang) {
                    "ar" -> "لا تذكّرني مرة أخرى"
                    "en" -> "Don't remind me again"
                    else -> "Jangan ingatkan saya lagi"
                },
                onClick = { SupportNudge.setEnabled(context, false); show = false },
            )
        }
    }
}
