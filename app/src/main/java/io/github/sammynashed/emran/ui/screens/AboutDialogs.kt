package io.github.sammynashed.emran.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.BuildConfig
import io.github.sammynashed.emran.data.update.UpdateChecker
import io.github.sammynashed.emran.ui.design.Brand
import io.github.sammynashed.emran.ui.design.EmranMark
import io.github.sammynashed.emran.ui.design.GlassButton
import io.github.sammynashed.emran.ui.design.GlassDialog
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.PrimaryButton
import io.github.sammynashed.emran.ui.design.Radius
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.design.pressRow
import io.github.sammynashed.emran.ui.localization.LocalAppLanguage
import io.github.sammynashed.emran.ui.localization.Text
import kotlinx.coroutines.launch

/**
 * Keluarga dialog "Tentang" Hafizh Hub, dalam bahasa visual yang sama dengan
 * seluruh aplikasi: langit hidup (LocalSky), permukaan kaca tipis, bentuk
 * membulat Radius, tipografi tenang, dan animasi Emran — dialog membuka dengan
 * spring GlassDialog, isi naik berurutan dengan glassEntrance, pergantian
 * tahap update meluncur slide+fade NavEase 320 ms. Bukan kartu/dialog M3 generik.
 *
 * Isinya data Hafizh Hub sendiri (pengembang Riki Nurjaman, rilis GitHub
 * Rikki53/HafizhHub). Kredit Emran sebagai proyek asal berlisensi GPL tetap
 * utuh di dialog Sumber terbuka.
 */

/** Bahasa dialog: "id" (bawaan), "en", atau "ar" dari pemanggil lama. */
@Composable
private fun aboutLang(ar: Boolean): String =
    if (ar) "ar" else LocalAppLanguage.current.takeIf { it == "en" } ?: "id"

private fun tr(lang: String, id: String, en: String, ar: String): String = when (lang) {
    "ar" -> ar
    "en" -> en
    else -> id
}

/** Pelambatan lembut yang sama dengan dorongan layar aplikasi (NavEase). */
private val AboutNavEase = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

private fun Context.openUrl(url: String): Boolean = try {
    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (_: Exception) {
    false
}

/** Kartu inset kaca di dalam dialog: judul kecil opsional, lalu isinya. Naik dengan spring kaca. */
@Composable
private fun InfoCard(
    heading: String? = null,
    enterIndex: Int? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sky = LocalSky.current
    Column(
        Modifier
            .then(if (enterIndex != null) Modifier.glassEntrance(enterIndex) else Modifier)
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.row))
            .background(sky.ink.copy(alpha = 0.07f))
            .border(1.dp, sky.ink.copy(alpha = 0.10f), RoundedCornerShape(Radius.row))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (heading != null) {
            Text(heading, color = Brand.lampOrange, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }
        content()
    }
}

@Composable
private fun Body(text: String) {
    Text(text, color = LocalSky.current.ink, fontSize = 15.sp, lineHeight = 22.sp)
}

@Composable
private fun Fine(text: String) {
    Text(text, color = LocalSky.current.inkSoft, fontSize = 13.sp, lineHeight = 19.sp)
}

@Composable
private fun FeatureLine(icon: ImageVector, text: String) {
    val sky = LocalSky.current
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(sky.ink.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = sky.accent, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(text, color = sky.ink, fontSize = 15.sp, lineHeight = 20.sp)
    }
}

/** Pil tautan selebar penuh yang tenang; memberi di bawah jari seperti baris kaca lain. */
@Composable
private fun LinkPill(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val sky = LocalSky.current
    Box(
        modifier
            .heightIn(min = 48.dp)
            .background(sky.ink.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
            .pressRow(onClick, corner = 24.dp)
            .border(1.dp, sky.ink.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label, color = sky.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center, bypassNumerals = true,
        )
    }
}

/** Bilah kemajuan kaca: rel tipis warna tinta, isi aksen langit yang bergerak dengan spring. */
@Composable
private fun GlassProgress(progress: Float) {
    val sky = LocalSky.current
    val shown by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 420f),
        label = "updateProgress",
    )
    Box(
        Modifier.fillMaxWidth().padding(top = 12.dp).height(6.dp)
            .clip(RoundedCornerShape(3.dp)).background(sky.ink.copy(alpha = 0.14f)),
    ) {
        Box(
            Modifier.fillMaxHeight().fillMaxWidth(shown.coerceAtLeast(0.02f))
                .clip(RoundedCornerShape(3.dp)).background(sky.accent),
        )
    }
}

private fun formatMb(bytes: Long, lang: String): String {
    val value = bytes / 1048576.0
    val text = if (value < 10) "%.1f".format(java.util.Locale.US, value)
    else "%.0f".format(java.util.Locale.US, value)
    return if (lang == "ar") "$text ميغا" else "$text MB"
}

/**
 * Kartu "Pembaruan aplikasi" di Tentang: memeriksa rilis GitHub
 * Rikki53/HafizhHub (termasuk pre-release beta/debug), menampilkan versi yang
 * terpasang dan yang terbit, mengunduh APK ke penyimpanan aplikasi lalu
 * membuka installer Android. Gagal/sudah terbaru dikatakan apa adanya, dengan
 * jalan keluar membuka halaman rilis di peramban.
 */
@Composable
private fun UpdateCheckCard(lang: String, enterIndex: Int? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // idle -> checking -> uptodate | available -> downloading -> waiting; atau permission/failed.
    var stage by remember { mutableStateOf("idle") }
    var found by remember { mutableStateOf<UpdateChecker.Result.Available?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }
    var failure by remember { mutableStateOf<String?>(null) }

    fun downloadAndInstall() {
        val release = found ?: return
        if (release.apkUrl == null) {
            stage = "noapk"
            return
        }
        if (!UpdateChecker.canInstall(context)) {
            stage = "permission"
            return
        }
        stage = "downloading"
        progress = 0f
        failure = null
        scope.launch {
            val apk = UpdateChecker.downloadApk(context, release) { progress = it }
            if (apk == null) {
                failure = tr(
                    lang,
                    "Unduhan gagal atau berkasnya tidak utuh, jadi tidak ada yang berubah di aplikasi. Periksa internet lalu coba lagi, atau unduh dari halaman rilis.",
                    "The download failed or arrived incomplete, so nothing in the app changed. Check your connection and try again, or download from the releases page.",
                    "فشل التنزيل أو وصل ناقصًا، فلم يتغيّر شيء في التطبيق. تحقق من الاتصال وحاول مرة أخرى، أو نزّل من صفحة الإصدارات.",
                )
                stage = "failed"
                return@launch
            }
            stage = "waiting"
            if (!UpdateChecker.installApk(context, apk)) {
                failure = tr(
                    lang,
                    "APK sudah terunduh di penyimpanan aplikasi, tetapi installer Android tidak bisa dibuka. Unduh lewat peramban dari halaman rilis lalu pasang berkasnya.",
                    "The APK downloaded into the app's storage, but Android's installer could not be opened. Download it in the browser from the releases page and install that file.",
                    "نُزّل ملف APK في تخزين التطبيق، لكن تعذّر فتح مثبّت أندرويد. نزّله بالمتصفح من صفحة الإصدارات ثم ثبّت الملف.",
                )
                stage = "failed"
            }
        }
    }

    fun check() {
        if (stage == "checking" || stage == "downloading") return
        stage = "checking"
        failure = null
        scope.launch {
            when (val result = UpdateChecker.check(context, lang == "ar")) {
                is UpdateChecker.Result.Available -> {
                    found = result
                    stage = "available"
                }
                UpdateChecker.Result.UpToDate -> stage = "uptodate"
                UpdateChecker.Result.Offline -> {
                    failure = tr(
                        lang,
                        "Tidak bisa menjangkau GitHub. Periksa internet Anda lalu coba lagi; versi yang terpasang tetap bisa dipakai seperti biasa.",
                        "GitHub could not be reached. Check your connection and try again; the installed version keeps working as usual.",
                        "تعذّر الوصول إلى GitHub. تحقق من الاتصال وحاول مرة أخرى؛ الإصدار المثبّت يعمل كالمعتاد.",
                    )
                    stage = "failed"
                }
                UpdateChecker.Result.Failed -> {
                    failure = tr(
                        lang,
                        "GitHub terjangkau, tetapi daftar rilis Hafizh Hub belum bisa dibaca (rilis mungkin belum diterbitkan). Coba lagi nanti, atau lihat halaman rilisnya.",
                        "GitHub was reached, but Hafizh Hub's release list could not be read (a release may not be published yet). Try again later, or look at the releases page.",
                        "تم الوصول إلى GitHub، لكن تعذّرت قراءة قائمة إصدارات Hafizh Hub (ربما لم يُنشر إصدار بعد). حاول لاحقًا، أو انظر صفحة الإصدارات.",
                    )
                    stage = "failed"
                }
            }
        }
    }

    // Kembali dari halaman "pasang aplikasi tidak dikenal": lanjut sendiri bila sudah diizinkan.
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, stage) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME &&
                stage == "permission" && UpdateChecker.canInstall(context)
            ) downloadAndInstall()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    InfoCard(
        heading = tr(lang, "Pembaruan aplikasi", "App update", "تحديث التطبيق"),
        enterIndex = enterIndex,
    ) {
        AnimatedContent(
            targetState = stage,
            transitionSpec = {
                (slideInHorizontally(tween(320, easing = AboutNavEase)) { width -> width / 5 } +
                    fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(320, easing = AboutNavEase)) { width -> -width / 8 } +
                        fadeOut(tween(180)))
            },
            label = "aboutUpdate",
        ) { current ->
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                when (current) {
                    "checking" -> {
                        Body(
                            tr(
                                lang,
                                "Memeriksa rilis terbaru di GitHub…",
                                "Checking the newest release on GitHub…",
                                "جارٍ التحقق من أحدث إصدار على GitHub…",
                            ),
                        )
                        Fine(
                            tr(
                                lang,
                                "Versi terpasang: v${BuildConfig.VERSION_NAME}",
                                "Installed version: v${BuildConfig.VERSION_NAME}",
                                "الإصدار المثبّت: v${BuildConfig.VERSION_NAME}",
                            ),
                        )
                    }
                    "uptodate" -> {
                        Body(
                            tr(
                                lang,
                                "Sudah versi terbaru.",
                                "You're up to date.",
                                "عندك أحدث نسخة.",
                            ),
                        )
                        Fine(
                            tr(
                                lang,
                                "Hafizh Hub v${BuildConfig.VERSION_NAME} yang terpasang adalah rilis terbaru di GitHub, termasuk beta.",
                                "The installed Hafizh Hub v${BuildConfig.VERSION_NAME} is the newest release on GitHub, beta included.",
                                "إصدار Hafizh Hub v${BuildConfig.VERSION_NAME} المثبّت هو أحدث إصدار على GitHub، بما فيه التجريبي.",
                            ),
                        )
                        Spacer(Modifier.height(4.dp))
                        LinkPill(
                            tr(lang, "Periksa lagi", "Check again", "تحقّق مرة أخرى"),
                            Modifier.fillMaxWidth(),
                        ) { check() }
                    }
                    "available", "noapk" -> {
                        val release = found
                        if (release == null) {
                            Body(tr(lang, "Ada versi baru.", "A new version is out.", "يوجد إصدار جديد."))
                        } else {
                            Body(
                                tr(
                                    lang,
                                    "Versi baru: v${release.versionName}" +
                                        (if (release.prerelease) " (beta)" else "") +
                                        " — terpasang v${BuildConfig.VERSION_NAME}.",
                                    "New version: v${release.versionName}" +
                                        (if (release.prerelease) " (beta)" else "") +
                                        " — installed v${BuildConfig.VERSION_NAME}.",
                                    "إصدار جديد: v${release.versionName}" +
                                        (if (release.prerelease) " (تجريبي)" else "") +
                                        " — المثبّت v${BuildConfig.VERSION_NAME}.",
                                ),
                            )
                            if (release.apkSize > 0) {
                                Fine(
                                    tr(
                                        lang,
                                        "Ukuran unduhan sekitar ${formatMb(release.apkSize, lang)}.",
                                        "Download size about ${formatMb(release.apkSize, lang)}.",
                                        "حجم التنزيل نحو ${formatMb(release.apkSize, lang)}.",
                                    ),
                                )
                            }
                            if (release.notes.isNotBlank()) {
                                Fine(release.notes.take(600))
                            }
                            Spacer(Modifier.height(4.dp))
                            if (current == "noapk" || release.apkUrl == null) {
                                Fine(
                                    tr(
                                        lang,
                                        "Rilis ini belum membawa berkas APK, jadi belum bisa dipasang dari sini. Buka halaman rilis untuk melihatnya.",
                                        "This release carries no APK file yet, so it cannot be installed from here. Open the releases page to see it.",
                                        "هذا الإصدار لا يحمل ملف APK بعد، فلا يمكن تثبيته من هنا. افتح صفحة الإصدارات لرؤيته.",
                                    ),
                                )
                                LinkPill(
                                    tr(lang, "Buka halaman rilis", "Open the releases page", "افتح صفحة الإصدارات"),
                                    Modifier.fillMaxWidth(),
                                ) { context.openUrl(release.releaseUrl) }
                            } else {
                                PrimaryButton(
                                    label = tr(
                                        lang,
                                        "Unduh & pasang v${release.versionName}",
                                        "Download & install v${release.versionName}",
                                        "نزّل وثبّت v${release.versionName}",
                                    ),
                                    onClick = { downloadAndInstall() },
                                    modifier = Modifier.fillMaxWidth(),
                                    icon = Icons.Outlined.SystemUpdate,
                                )
                                LinkPill(
                                    tr(lang, "Lihat rilis di GitHub", "See the release on GitHub", "انظر الإصدار على GitHub"),
                                    Modifier.fillMaxWidth(),
                                ) { context.openUrl(release.releaseUrl) }
                            }
                        }
                    }
                    "downloading" -> {
                        Body(
                            tr(
                                lang,
                                "Mengunduh pembaruan… ${(progress * 100).toInt()}%",
                                "Downloading the update… ${(progress * 100).toInt()}%",
                                "جارٍ تنزيل التحديث… ${(progress * 100).toInt()}%",
                            ),
                        )
                        GlassProgress(progress)
                        Fine(
                            tr(
                                lang,
                                "Jangan tutup aplikasi sampai unduhan selesai.",
                                "Please keep the app open until the download finishes.",
                                "لا تغلق التطبيق حتى يكتمل التنزيل.",
                            ),
                        )
                    }
                    "waiting" -> {
                        Body(
                            tr(
                                lang,
                                "Ketuk \"Perbarui\" di layar Android. Hafizh Hub tertutup sebentar lalu kembali sebagai versi baru; data Anda tetap.",
                                "Tap \"Update\" on Android's screen. Hafizh Hub closes for a moment and comes back as the new version; your data stays.",
                                "اضغط «تحديث» في شاشة أندرويد. يُغلق Hafizh Hub لحظة ثم يعود بالإصدار الجديد؛ بياناتك تبقى.",
                            ),
                        )
                    }
                    "permission" -> {
                        Body(
                            tr(
                                lang,
                                "Satu langkah dulu: izinkan Hafizh Hub memasang pembaruan (sekali saja). Nyalakan \"Izinkan dari sumber ini\", lalu kembali — unduhan lanjut sendiri.",
                                "One step first: let Hafizh Hub install updates (only once). Turn on \"Allow from this source\", then come back — the download carries on by itself.",
                                "خطوة واحدة أولًا: اسمح لـ Hafizh Hub بتثبيت التحديثات (مرة واحدة). فعّل «السماح من هذا المصدر» ثم ارجع — وسيكمل التنزيل وحده.",
                            ),
                        )
                        Spacer(Modifier.height(4.dp))
                        PrimaryButton(
                            label = tr(lang, "Buka pengaturan izin", "Open permission settings", "افتح إعدادات الإذن"),
                            onClick = { UpdateChecker.openInstallPermission(context) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        LinkPill(
                            tr(lang, "Unduh lewat peramban saja", "Download in the browser instead", "نزّل بالمتصفح بدلًا من ذلك"),
                            Modifier.fillMaxWidth(),
                        ) {
                            val url = found?.apkUrl ?: found?.releaseUrl ?: UpdateChecker.RELEASES_URL
                            if (!context.openUrl(url)) {
                                Toast.makeText(
                                    context,
                                    tr(lang, "Peramban tidak bisa dibuka", "Couldn't open the browser", "تعذّر فتح المتصفح"),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        }
                    }
                    "failed" -> {
                        Body(
                            failure ?: tr(
                                lang,
                                "Pemeriksaan pembaruan gagal. Coba lagi nanti.",
                                "The update check failed. Please try again later.",
                                "فشل التحقق من التحديث. حاول مرة أخرى لاحقًا.",
                            ),
                        )
                        Spacer(Modifier.height(4.dp))
                        PrimaryButton(
                            label = tr(lang, "Coba lagi", "Try again", "حاول مرة أخرى"),
                            onClick = { if (found != null) downloadAndInstall() else check() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        LinkPill(
                            tr(lang, "Buka halaman rilis", "Open the releases page", "افتح صفحة الإصدارات"),
                            Modifier.fillMaxWidth(),
                        ) { context.openUrl(found?.releaseUrl ?: UpdateChecker.RELEASES_URL) }
                    }
                    else -> {
                        Fine(
                            tr(
                                lang,
                                "Versi terpasang: v${BuildConfig.VERSION_NAME}" +
                                    (if (BuildConfig.DEBUG) " (beta/debug)" else "") +
                                    ". Pembaruan diambil dari rilis GitHub Rikki53/HafizhHub, termasuk beta. " +
                                    "Aplikasi juga memeriksanya saat dibuka dan berkala, lalu memberi notifikasi bila ada yang baru.",
                                "Installed version: v${BuildConfig.VERSION_NAME}" +
                                    (if (BuildConfig.DEBUG) " (beta/debug)" else "") +
                                    ". Updates come from the GitHub releases of Rikki53/HafizhHub, beta included. " +
                                    "The app also checks when it opens and periodically, and notifies you when a new one is out.",
                                "الإصدار المثبّت: v${BuildConfig.VERSION_NAME}" +
                                    (if (BuildConfig.DEBUG) " (تجريبي)" else "") +
                                    ". التحديثات من إصدارات GitHub ‏Rikki53/HafizhHub، بما فيها التجريبي. " +
                                    "يتحقق التطبيق أيضًا عند فتحه ودوريًا، ويُعلمك عند صدور جديد.",
                            ),
                        )
                        Spacer(Modifier.height(4.dp))
                        PrimaryButton(
                            label = tr(lang, "Periksa pembaruan", "Check for updates", "تحقّق من التحديثات"),
                            onClick = { check() },
                            modifier = Modifier.fillMaxWidth(),
                            icon = Icons.Outlined.SystemUpdate,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AboutEmranDialog(ar: Boolean, onDismiss: () -> Unit) {
    val lang = aboutLang(ar)
    val context = LocalContext.current
    val sky = LocalSky.current
    GlassDialog(
        onDismiss = onDismiss,
        title = tr(lang, "Tentang Hafizh Hub", "About Hafizh Hub", "حول Hafizh Hub"),
        dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
    ) {
        Column(
            Modifier.fillMaxWidth().glassEntrance(0),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EmranMark(72.dp)
            Spacer(Modifier.height(10.dp))
            Text("Hafizh Hub", color = sky.ink, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text(
                tr(
                    lang,
                    "Teman ibadah harian dalam bahasa Indonesia",
                    "A daily worship companion, in Indonesian first",
                    "رفيق عبادة يومي، بالإندونيسية أولًا",
                ),
                color = sky.inkSoft, fontSize = 14.sp, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(sky.ink.copy(alpha = 0.10f))
                    .border(1.dp, sky.ink.copy(alpha = 0.10f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    "v${BuildConfig.VERSION_NAME}" + if (BuildConfig.DEBUG) " · beta" else "",
                    color = sky.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Medium,
                    bypassNumerals = true,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(Modifier.glassEntrance(1)) {
            Body(
                tr(
                    lang,
                    "Hafizh Hub adalah aplikasi Islam sumber terbuka untuk keluarga Indonesia: waktu salat dan azan yang mengikuti lokasi Anda, Al-Qur'an dan hafalan, murotal dan daftar putar, hadis terjemahan Indonesia, kisah para nabi, dzikir, dan wawasan mendengar — dengan langit hidup yang mengikuti waktu salat.",
                    "Hafizh Hub is an open-source Islamic app for Indonesian families: prayer times and adhan that follow where you are, the Qur'an and memorisation, recitation and playlists, hadith in Indonesian, stories of the prophets, dhikr, and listening insights — under a living sky that follows the prayers.",
                    "Hafizh Hub تطبيق إسلامي مفتوح المصدر للعائلات الإندونيسية: مواقيت صلاة وأذان يتبعان موقعك، والقرآن والحفظ، والتلاوة وقوائم التشغيل، والحديث بالإندونيسية، وقصص الأنبياء، والأذكار — تحت سماء حيّة تتبع الصلوات.",
                ),
            )
        }
        Spacer(Modifier.height(6.dp))
        InfoCard(enterIndex = 2) {
            FeatureLine(Icons.Outlined.WbTwilight, tr(lang, "Langit hidup yang mengikuti waktu salat", "A living sky that follows the prayers", "سماء حيّة تتبع أوقات الصلاة"))
            FeatureLine(Icons.Outlined.NotificationsActive, tr(lang, "Azan tepat waktu, lokasi mengikuti Anda", "Adhan on time, location follows you", "أذان في وقته، والموقع يتبعك"))
            FeatureLine(Icons.AutoMirrored.Outlined.MenuBook, tr(lang, "Mushaf dengan warna tajwid dan hafalan", "The muṣḥaf with tajweed colours and Hifz", "المصحف بأحكام التجويد والحفظ"))
            FeatureLine(Icons.Outlined.Mic, tr(lang, "Hafalan: mendengar bacaan dan membuka kata", "Hifz: listens and reveals the words", "الحفظ: يسمع تلاوتك ويكشف الكلمات"))
            FeatureLine(Icons.Outlined.Explore, tr(lang, "Kompas kiblat dan kamera", "Qibla compass and camera", "بوصلة القبلة والكاميرا"))
            FeatureLine(Icons.Outlined.TouchApp, tr(lang, "Tasbih, dzikir, hadis, dan kisah nabi", "Tasbeeh, dhikr, hadith and prophets' stories", "التسبيح والأذكار والحديث وقصص الأنبياء"))
            FeatureLine(Icons.Outlined.WifiOff, tr(lang, "Bekerja tanpa internet untuk ibadah harian", "Works offline for daily worship", "يعمل دون إنترنت للعبادة اليومية"))
            FeatureLine(Icons.Outlined.Language, tr(lang, "Bahasa Indonesia, Inggris, dan Arab", "In Indonesian, English and Arabic", "بالإندونيسية والإنجليزية والعربية"))
        }
        Spacer(Modifier.height(6.dp))
        InfoCard(
            heading = tr(lang, "Pengembang", "Developer", "المطوّر"),
            enterIndex = 3,
        ) {
            Body("Riki Nurjaman")
            Fine(
                tr(
                    lang,
                    "Hafizh Hub dikembangkan oleh Riki Nurjaman. Kode dan rilisnya ada di GitHub Rikki53/HafizhHub.",
                    "Hafizh Hub is developed by Riki Nurjaman. Its code and releases live on GitHub at Rikki53/HafizhHub.",
                    "يُطوّر Hafizh Hub ‏Riki Nurjaman. الكود والإصدارات على GitHub ‏Rikki53/HafizhHub.",
                ),
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LinkPill("GitHub Rikki53", Modifier.weight(1f)) {
                    context.openUrl("https://github.com/Rikki53")
                }
                LinkPill("Rikki53/HafizhHub", Modifier.weight(1f)) {
                    context.openUrl("https://github.com/Rikki53/HafizhHub")
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        UpdateCheckCard(lang = lang, enterIndex = 4)
    }
}

@Composable
fun AboutDeveloperDialog(ar: Boolean, onDismiss: () -> Unit) {
    val lang = aboutLang(ar)
    val context = LocalContext.current
    GlassDialog(
        onDismiss = onDismiss,
        title = tr(lang, "Tentang pengembang", "About the developer", "عن المطوّر"),
        dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
    ) {
        Column(Modifier.glassEntrance(0)) {
            Body(
                tr(
                    lang,
                    "Hafizh Hub dikembangkan oleh Riki Nurjaman, untuk membantu keluarga Indonesia beribadah dengan tenang: waktu salat yang mengikuti lokasi, Al-Qur'an dan murotal, hadis dan kisah nabi dalam bahasa sederhana — gratis, tanpa iklan, dan menghormati privasi.",
                    "Hafizh Hub is developed by Riki Nurjaman, to help Indonesian families worship calmly: prayer times that follow where you are, the Qur'an and recitation, hadith and prophets' stories in simple language — free, without ads, and respectful of privacy.",
                    "يُطوّر Hafizh Hub ‏Riki Nurjaman، لمساعدة العائلات الإندونيسية على العبادة بهدوء: مواقيت تتبع موقعك، والقرآن والتلاوة، والحديث وقصص الأنبياء بلغة بسيطة — مجانًا، دون إعلانات، وباحترام للخصوصية.",
                ),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth().glassEntrance(1),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LinkPill("GitHub Rikki53", Modifier.weight(1f)) {
                context.openUrl("https://github.com/Rikki53")
            }
            LinkPill("Rikki53/HafizhHub", Modifier.weight(1f)) {
                context.openUrl("https://github.com/Rikki53/HafizhHub")
            }
        }
        Spacer(Modifier.height(6.dp))
        InfoCard(enterIndex = 2) {
            Fine(
                tr(
                    lang,
                    "Hafizh Hub adalah pengembangan dari Emran, proyek sumber terbuka berlisensi GNU GPL v3. Kredit lengkapnya ada di menu Sumber terbuka.",
                    "Hafizh Hub is developed from Emran, an open-source project under the GNU GPL v3. Full credit is in the Open source menu.",
                    "Hafizh Hub مطوّر من Emran، مشروع مفتوح المصدر بترخيص GNU GPL v3. الاعتماد الكامل في قائمة مفتوح المصدر.",
                ),
            )
        }
    }
}

@Composable
fun OpenSourceDialog(ar: Boolean, onDismiss: () -> Unit) {
    val lang = aboutLang(ar)
    val context = LocalContext.current
    GlassDialog(
        onDismiss = onDismiss,
        title = tr(lang, "Sumber terbuka", "Open source", "مفتوح المصدر"),
        dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
    ) {
        Column(Modifier.glassEntrance(0)) {
            Body(
                tr(
                    lang,
                    "Hafizh Hub sumber terbuka: kodenya bisa dibaca, diperiksa, dan ikut dikembangkan. Aplikasi ini adalah fork dan pengembangan dari Emran.",
                    "Hafizh Hub is open source: its code can be read, checked, and contributed to. It is a fork and further development of Emran.",
                    "Hafizh Hub مفتوح المصدر: يمكن قراءة كوده والتحقق منه والمساهمة فيه. وهو تطوير متفرّع من Emran.",
                ),
            )
        }
        Spacer(Modifier.height(6.dp))
        InfoCard(
            heading = tr(lang, "Kredit Emran (proyek asal)", "Emran credit (upstream project)", "اعتماد Emran (المشروع الأصل)"),
            enterIndex = 1,
        ) {
            Body("Emran — Sammy Nashed")
            Fine(
                tr(
                    lang,
                    "Langit hidup, waktu salat, mushaf, hafalan, dan fondasi aplikasi ini berasal dari Emran karya Sammy Nashed, berlisensi GNU GPL v3. Terima kasih atas karya terbukanya; kredit ini tetap dipertahankan sesuai lisensi.",
                    "The living sky, prayer times, muṣḥaf, Hifz, and this app's foundation come from Emran by Sammy Nashed, licensed under the GNU GPL v3. Thank you for the open work; this credit is kept as the licence requires.",
                    "السماء الحيّة ومواقيت الصلاة والمصحف والحفظ وأساس هذا التطبيق من Emran بقلم Sammy Nashed، بترخيص GNU GPL v3. شكرًا على العمل المفتوح؛ ويبقى هذا الاعتماد كما يقتضي الترخيص.",
                ),
            )
            Spacer(Modifier.height(6.dp))
            LinkPill("github.com/SammyNashed/Emran", Modifier.fillMaxWidth()) {
                context.openUrl("https://github.com/SammyNashed/Emran")
            }
        }
        InfoCard(
            heading = tr(lang, "Lisensi", "Licence", "الترخيص"),
            enterIndex = 2,
        ) {
            Body("GNU GPL v3")
            Fine(
                tr(
                    lang,
                    "Anda bebas memakai, mempelajari, mengubah, dan membagikannya, asalkan versi ubahan yang Anda bagikan tetap sumber terbuka dengan lisensi yang sama.",
                    "You're free to use, study, change and share it, as long as any changed version you share stays open source under the same licence.",
                    "لك أن تستخدمه وتدرسه وتعدّله وتشاركه بحرية، بشرط أن تبقى أي نسخة معدّلة تنشرها مفتوحة المصدر بالترخيص نفسه.",
                ),
            )
        }
        InfoCard(
            heading = tr(lang, "Kode Hafizh Hub", "Hafizh Hub code", "كود Hafizh Hub"),
            enterIndex = 3,
        ) {
            Fine(
                tr(
                    lang,
                    "Pengembangan Hafizh Hub oleh Riki Nurjaman, termasuk bahasa Indonesia, hadis terjemahan Indonesia, kisah nabi, daftar putar, dan pembaruan dari GitHub.",
                    "Hafizh Hub development by Riki Nurjaman, including Indonesian language, Indonesian hadith translation, prophets' stories, playlists, and GitHub updates.",
                    "تطوير Hafizh Hub بقلم Riki Nurjaman، بما فيه الإندونيسية وترجمة الحديث وقصص الأنبياء وقوائم التشغيل وتحديثات GitHub.",
                ),
            )
            Spacer(Modifier.height(6.dp))
            LinkPill("github.com/Rikki53/HafizhHub", Modifier.fillMaxWidth()) {
                context.openUrl("https://github.com/Rikki53/HafizhHub")
            }
        }
        InfoCard(
            heading = tr(lang, "Teks dan huruf", "Text and fonts", "النص والخطوط"),
            enterIndex = 4,
        ) {
            Fine(
                tr(
                    lang,
                    "Teks dan huruf mushaf: King Fahd Glorious Qur'an Printing Complex. Tafsir ayat hari ini: Al-Mukhtasar, Tafsir Center for Quranic Studies (QuranEnc.com). Terjemahan Inggris: Saheeh International. Terjemahan hadis Indonesia: Hadith API oleh gadingnst (MIT), dari tafsirq.com. Katalog qari: MP3Quran. Huruf Amiri, Noto Naskh, Readex Pro, Outfit, dan Scheherazade New berlisensi SIL OFL 1.1.",
                    "Muṣḥaf text and font: King Fahd Glorious Qur'an Printing Complex. Ayah-of-the-day tafsir: Al-Mukhtasar, Tafsir Center for Quranic Studies (QuranEnc.com). English translation: Saheeh International. Indonesian hadith translation: Hadith API by gadingnst (MIT), from tafsirq.com. Reciter catalogue: MP3Quran. Amiri, Noto Naskh, Readex Pro, Outfit and Scheherazade New fonts under the SIL OFL 1.1.",
                    "نص المصحف وخطه: مجمع الملك فهد لطباعة المصحف الشريف. تفسير آية اليوم: المختصر في تفسير القرآن الكريم، مركز تفسير للدراسات القرآنية (QuranEnc.com). الترجمة الإنجليزية: صحيح إنترناشيونال. خطوط Amiri وNoto Naskh وReadex Pro وOutfit وScheherazade New بترخيص SIL OFL 1.1.",
                ),
            )
        }
        InfoCard(
            heading = tr(lang, "Dibangun dengan", "Built with", "مبني بـ"),
            enterIndex = 5,
        ) {
            Fine("Kotlin · Jetpack Compose · Room · WorkManager · Glance · Moshi · Coil · ONNX Runtime")
        }
    }
}

@Composable
fun PrivacyDialog(ar: Boolean, onDismiss: () -> Unit) {
    val lang = aboutLang(ar)
    GlassDialog(
        onDismiss = onDismiss,
        title = tr(lang, "Privasi Anda", "Your privacy", "خصوصيتك"),
        subtitle = tr(
            lang,
            "Urusan Anda dengan Allah tetap milik Anda.",
            "What's between you and your Lord stays yours.",
            "ما بينك وبين ربك يبقى لك.",
        ),
        dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
    ) {
        val items = when (lang) {
            "ar" -> listOf(
                "لا تتبّع" to "لا يتتبع Hafizh Hub طريقة استخدامك. موقعك يُستخدم على هاتفك فقط لحساب المواقيت.",
                "الموقع بإذنك" to "إن سمحت بالموقع، يعمل «تتبّع موقعي» تلقائيًا حتى تتبع المواقيت مكانك. يمكنك إيقافه متى شئت من إعدادات حساب المواقيت، ولن يعمل من تلقاء نفسه بعدها.",
                "لا تحليلات ولا إعلانات" to "لا أدوات تحليل، ولا تقارير أعطال، ولا إعلانات.",
                "لا حساب" to "لا بريد ولا كلمة مرور. تفتح التطبيق وتبدأ.",
                "على هاتفك فقط" to "إعداداتك وأذكارك الخاصة وعلاماتك تبقى على جهازك.",
                "تلاوتك لا تغادر هاتفك" to "في وضع الحفظ يُحلَّل صوتك على جهازك فقط، ولا يُرسَل ولا يُحفَظ.",
                "دون إنترنت" to "العبادة اليومية تعمل دون إنترنت. لا يتصل التطبيق إلا لما تطلبه أو توافق عليه: تنزيل تلاوة أو كتاب حديث، والتحقق من تحديثات Hafizh Hub على GitHub عند فتح التطبيق ودوريًا (طلب صغير لقائمة الإصدارات، دون أي بيانات عنك؛ يمكن إيقافه من الإعدادات ← التحديثات).",
            )
            "en" -> listOf(
                "No tracking" to "Hafizh Hub doesn't track how you use it. Your location is used on your phone only, to work out prayer times.",
                "Location with your permission" to "If you allow location, \"Follow my location\" is on by default so prayer times follow where you are. You can switch it off any time in Prayer calculation settings, and it will not turn itself back on.",
                "No analytics, no ads" to "No analytics, no crash reports, no adverts.",
                "No account" to "No email, no password. Open it and start.",
                "On your phone only" to "Your settings, your own dhikrs and your bookmarks stay on your device.",
                "Your recitation stays on your phone" to "In Hifz mode your voice is analysed on your device only. It is never sent or saved.",
                "Offline" to "Daily worship works offline. The app only goes online for what you ask for or agree to: downloading a recitation or hadith book, and checking GitHub for Hafizh Hub updates when the app opens and periodically (one small request for the release list, nothing about you; switch it off in Settings > Updates).",
            )
            else -> listOf(
                "Tanpa pelacakan" to "Hafizh Hub tidak melacak cara Anda memakainya. Lokasi hanya dipakai di HP Anda untuk menghitung waktu salat.",
                "Lokasi seizin Anda" to "Bila izin lokasi diberikan, \"Ikuti lokasi saya\" aktif secara bawaan agar waktu salat mengikuti tempat Anda. Bisa dimatikan kapan saja di pengaturan Perhitungan waktu salat, dan tidak akan menyala sendiri lagi sesudahnya.",
                "Tanpa analitik, tanpa iklan" to "Tidak ada alat analitik, laporan kerusakan, atau iklan.",
                "Tanpa akun" to "Tanpa email dan kata sandi. Buka aplikasi, langsung mulai.",
                "Hanya di HP Anda" to "Pengaturan, dzikir pribadi, dan penanda Anda tetap di perangkat Anda.",
                "Bacaan Anda tidak meninggalkan HP" to "Di mode hafalan, suara Anda dianalisis hanya di perangkat Anda. Tidak dikirim dan tidak disimpan.",
                "Tanpa internet" to "Ibadah harian bekerja tanpa internet. Aplikasi hanya memakai internet untuk yang Anda minta atau setujui: mengunduh murotal atau kitab hadis, dan memeriksa pembaruan Hafizh Hub di GitHub saat aplikasi dibuka dan berkala (satu permintaan kecil daftar rilis, tanpa data tentang Anda; bisa dimatikan di Pengaturan > Pembaruan).",
            )
        }
        items.forEachIndexed { index, (title, detail) ->
            InfoCard(title, enterIndex = index) { Fine(detail) }
        }
    }
}

/**
 * Versi baru sudah terbit di GitHub. Dialog ini mengunduh APK-nya ke
 * penyimpanan aplikasi lalu menyerahkannya ke installer Android; bila itu
 * gagal, halaman rilis di peramban adalah jalan keluarnya.
 */
@Composable
fun UpdateDialog(
    ar: Boolean,
    found: UpdateChecker.Result.Available,
    onDismiss: () -> Unit,
) {
    val lang = aboutLang(ar)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var stage by remember(found.tag) { mutableStateOf("idle") }
    var progress by remember(found.tag) { mutableFloatStateOf(0f) }

    fun start() {
        if (found.apkUrl == null) {
            context.openUrl(found.releaseUrl)
            return
        }
        if (!UpdateChecker.canInstall(context)) {
            stage = "permission"
            return
        }
        stage = "downloading"
        progress = 0f
        scope.launch {
            val apk = UpdateChecker.downloadApk(context, found) { progress = it }
            if (apk == null) {
                stage = "failed"
                return@launch
            }
            stage = "waiting"
            if (!UpdateChecker.installApk(context, apk)) stage = "failed"
        }
    }

    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, stage) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME &&
                stage == "permission" && UpdateChecker.canInstall(context)
            ) start()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    // Dialognya sendiri membuka dengan spring GlassDialog tiap tahap berganti;
    // AnimatedContent di sini akan menumpuk dua jendela dialog sesaat.
    when (stage) {
            "downloading" -> GlassDialog(
                onDismiss = {},
                title = tr(lang, "Memperbarui ke v${found.versionName}", "Updating to v${found.versionName}", "تحديث إلى v${found.versionName}"),
            ) {
                Body(
                    tr(
                        lang,
                        "Mengunduh… ${(progress * 100).toInt()}%",
                        "Downloading… ${(progress * 100).toInt()}%",
                        "جارٍ التنزيل… ${(progress * 100).toInt()}%",
                    ),
                )
                GlassProgress(progress)
            }
            "waiting" -> GlassDialog(
                onDismiss = onDismiss,
                title = tr(lang, "Memperbarui ke v${found.versionName}", "Updating to v${found.versionName}", "تحديث إلى v${found.versionName}"),
                dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
            ) {
                Body(
                    tr(
                        lang,
                        "Ketuk \"Perbarui\" di layar Android. Hafizh Hub tertutup sebentar lalu kembali sebagai versi baru; data Anda tetap.",
                        "Tap \"Update\" on Android's screen. Hafizh Hub closes for a moment and comes back as the new version; your data stays.",
                        "اضغط «تحديث» في شاشة أندرويد. يُغلق Hafizh Hub لحظة ثم يعود بالإصدار الجديد؛ بياناتك تبقى.",
                    ),
                )
            }
            "permission" -> GlassDialog(
                onDismiss = onDismiss,
                title = tr(lang, "Satu langkah dulu", "One step first", "خطوة واحدة أولًا"),
                confirmLabel = tr(lang, "Buka pengaturan", "Open settings", "افتح الإعدادات"),
                onConfirm = { UpdateChecker.openInstallPermission(context) },
                dismissLabel = tr(lang, "Batal", "Cancel", "إلغاء"),
            ) {
                Body(
                    tr(
                        lang,
                        "Izinkan Hafizh Hub memasang pembaruan (sekali saja): nyalakan \"Izinkan dari sumber ini\", lalu kembali dan pembaruan lanjut sendiri.",
                        "Let Hafizh Hub install updates (only once): turn on \"Allow from this source\", then come back and the update carries on by itself.",
                        "اسمح لـ Hafizh Hub بتثبيت التحديثات (مرة واحدة): فعّل «السماح من هذا المصدر» ثم ارجع، وسيكمل التحديث وحده.",
                    ),
                )
            }
            "failed" -> GlassDialog(
                onDismiss = onDismiss,
                title = tr(lang, "Pembaruan gagal", "Couldn't update", "تعذّر التحديث"),
                confirmLabel = tr(lang, "Coba lagi", "Try again", "حاول مرة أخرى"),
                onConfirm = { start() },
                dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
            ) {
                Body(
                    tr(
                        lang,
                        "Unduhan berhenti atau berkasnya tidak utuh, jadi tidak ada yang berubah di aplikasi. Coba lagi, atau unduh APK dari halaman rilis GitHub.",
                        "The download stopped or arrived incomplete, so nothing in the app changed. Try again, or download the APK from the GitHub releases page.",
                        "انقطع التنزيل أو وصل ناقصًا، فلم يتغيّر شيء في التطبيق. حاول مرة أخرى، أو نزّل APK من صفحة إصدارات GitHub.",
                    ),
                )
                Spacer(Modifier.height(10.dp))
                GlassButton(
                    label = tr(lang, "Buka halaman rilis", "Open the releases page", "افتح صفحة الإصدارات"),
                    onClick = { context.openUrl(found.releaseUrl) },
                    filled = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            else -> GlassDialog(
                onDismiss = onDismiss,
                title = tr(lang, "Versi baru Hafizh Hub", "A new Hafizh Hub version", "إصدار جديد من Hafizh Hub"),
                subtitle = "v${found.versionName}" + if (found.prerelease) " (beta)" else "",
                confirmLabel = when {
                    found.apkUrl == null -> tr(lang, "Buka halaman rilis", "Open the releases page", "افتح صفحة الإصدارات")
                    found.apkSize > 0 -> tr(
                        lang,
                        "Unduh & pasang (${formatMb(found.apkSize, lang)})",
                        "Download & install (${formatMb(found.apkSize, lang)})",
                        "نزّل وثبّت (${formatMb(found.apkSize, lang)})",
                    )
                    else -> tr(lang, "Unduh & pasang", "Download & install", "نزّل وثبّت")
                },
                onConfirm = { start() },
                dismissLabel = tr(lang, "Nanti saja", "Later", "لاحقًا"),
            ) {
                Column(Modifier.glassEntrance(0), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Fine(
                        tr(
                            lang,
                            "Terpasang v${BuildConfig.VERSION_NAME}, terbit v${found.versionName} di GitHub Rikki53/HafizhHub.",
                            "Installed v${BuildConfig.VERSION_NAME}, published v${found.versionName} on GitHub Rikki53/HafizhHub.",
                            "المثبّت v${BuildConfig.VERSION_NAME}، والمنشور v${found.versionName} على GitHub ‏Rikki53/HafizhHub.",
                        ),
                    )
                    if (found.notes.isNotBlank()) Body(found.notes.take(900))
                    if (found.apkUrl == null) {
                        Fine(
                            tr(
                                lang,
                                "Rilis ini belum membawa berkas APK, jadi belum bisa dipasang dari sini.",
                                "This release carries no APK file yet, so it cannot be installed from here.",
                                "هذا الإصدار لا يحمل ملف APK بعد، فلا يمكن تثبيته من هنا.",
                            ),
                        )
                    }
                }
            }
    }
}

/**
 * Pemeriksaan pembaruan tidak bisa menjangkau GitHub (tanpa internet, atau
 * jaringan memblokirnya). Halaman rilis lewat peramban tetap ditawarkan.
 */
@Composable
fun UpdateUnreachableDialog(ar: Boolean, onDismiss: () -> Unit) {
    val lang = aboutLang(ar)
    val context = LocalContext.current
    GlassDialog(
        onDismiss = onDismiss,
        title = tr(lang, "Tidak bisa memeriksa pembaruan", "Couldn't check for updates", "تعذّر التحقق من التحديثات"),
        confirmLabel = tr(lang, "Buka halaman rilis", "Open the releases page", "افتح صفحة الإصدارات"),
        onConfirm = {
            onDismiss()
            if (!UpdateChecker.openReleases(context)) {
                Toast.makeText(
                    context,
                    tr(lang, "Peramban tidak bisa dibuka", "Couldn't open the browser", "تعذّر فتح المتصفح"),
                    Toast.LENGTH_SHORT,
                ).show()
            }
        },
        dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
    ) {
        Column(Modifier.glassEntrance(0)) {
            Body(
                tr(
                    lang,
                    "GitHub tidak terjangkau dari jaringan ini, jadi belum diketahui ada versi baru atau tidak — bukan berarti sudah terbaru. Buka halaman rilis Hafizh Hub untuk melihatnya; bila ada APK lebih baru, pasang di atas yang sekarang dan data Anda tetap.",
                    "GitHub could not be reached from this network, so whether a newer version exists is unknown — that does not mean you're up to date. Open Hafizh Hub's releases page to see; if a newer APK is there, install it over this one and your data stays.",
                    "تعذّر الوصول إلى GitHub من هذه الشبكة، فلا يُعرف إن كان هناك إصدار أحدث — وهذا لا يعني أن عندك الأحدث. افتح صفحة إصدارات Hafizh Hub لترى؛ وإن وجدت APK أحدث ثبّته فوق الحالي وبياناتك تبقى.",
                ),
            )
        }
    }
}

/**
 * Versi, apa adanya. Tujuh ketukan pada kartu menampilkan rincian yang
 * dibutuhkan laporan masalah (metode, lokasi, perangkat).
 */
@Composable
fun VersionDialog(
    ar: Boolean,
    method: String,
    school: String,
    location: String,
    lat: Double,
    lon: Double,
    onDismiss: () -> Unit,
) {
    val lang = aboutLang(ar)
    val sky = LocalSky.current
    val haptic = LocalHapticFeedback.current
    var taps by remember { mutableIntStateOf(0) }
    GlassDialog(
        onDismiss = onDismiss,
        title = tr(lang, "Versi Hafizh Hub", "Hafizh Hub version", "إصدار Hafizh Hub"),
        dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
    ) {
        Column(
            Modifier
                .glassEntrance(0)
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.row))
                .background(sky.ink.copy(alpha = 0.07f))
                .border(1.dp, sky.ink.copy(alpha = 0.10f), RoundedCornerShape(Radius.row))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    taps++
                }
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EmranMark(48.dp)
            Spacer(Modifier.height(8.dp))
            Text(
                "Hafizh Hub v${BuildConfig.VERSION_NAME}",
                color = sky.ink, fontSize = 24.sp, fontWeight = FontWeight.SemiBold,
                bypassNumerals = true, textAlign = TextAlign.Center,
            )
            Text(
                tr(lang, "Build ", "Build ", "البناء ") + BuildConfig.VERSION_CODE +
                    if (BuildConfig.DEBUG) " · beta/debug" else "",
                color = sky.inkSoft, fontSize = 13.sp, bypassNumerals = true,
                textAlign = TextAlign.Center,
            )
            Text(
                tr(lang, "oleh Riki Nurjaman", "by Riki Nurjaman", "بقلم Riki Nurjaman"),
                color = sky.inkSoft, fontSize = 13.sp,
            )
        }
        Spacer(Modifier.height(6.dp))
        UpdateCheckCard(lang = lang, enterIndex = 1)
        if (taps >= 7) {
            Spacer(Modifier.height(6.dp))
            InfoCard(
                heading = tr(lang, "Rincian untuk laporan masalah", "Details for a bug report", "تفاصيل لبلاغ مشكلة"),
                enterIndex = 2,
            ) {
                listOf(
                    "Method" to method, "Asr" to school, "Location" to location,
                    "Coordinates" to "%.4f, %.4f".format(java.util.Locale.US, lat, lon),
                    "Android" to "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                    "Device" to "${Build.MANUFACTURER} ${Build.MODEL}",
                ).forEach { (key, value) -> Fine("$key: $value") }
            }
        }
    }
}

@Composable
fun ExitDialog(ar: Boolean, onExit: () -> Unit, onDismiss: () -> Unit) {
    val lang = aboutLang(ar)
    GlassDialog(
        onDismiss = onDismiss,
        title = tr(lang, "Keluar dari Hafizh Hub?", "Leave Hafizh Hub?", "الخروج من Hafizh Hub؟"),
        subtitle = tr(
            lang,
            "Azan tetap sampai tepat waktu seperti biasa.",
            "The adhan will still reach you on time.",
            "سيصلك الأذان في وقته كالمعتاد.",
        ),
        confirmLabel = tr(lang, "Keluar", "Leave", "خروج"),
        onConfirm = onExit,
        dismissLabel = tr(lang, "Tetap di sini", "Stay", "البقاء"),
    ) { }
}

/**
 * Berkas pembaruan kecil format lama (.emran, dari Telegram atau dipilih di
 * Pengaturan): dibaca, dikatakan apa adanya cocok atau tidak untuk HP ini,
 * versi baru dibangun ulang dari yang terpasang, lalu diserahkan ke Android.
 * Jalur utama pembaruan sekarang adalah APK rilis GitHub di Tentang; ini tetap
 * ada agar berkas lama tidak jadi jalan buntu.
 */
@Composable
fun PatchUpdateHost(ar: Boolean) {
    val lang = aboutLang(ar)
    val uri = io.github.sammynashed.emran.data.update.PatchUpdate.incoming.value ?: return
    val patch = io.github.sammynashed.emran.data.update.PatchUpdate
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var check by remember(uri) {
        mutableStateOf<io.github.sammynashed.emran.data.update.PatchUpdate.Check?>(null)
    }
    var building by remember(uri) { mutableStateOf(false) }
    var progress by remember(uri) { mutableFloatStateOf(0f) }
    var failed by remember(uri) { mutableStateOf(false) }
    var waitingForAndroid by remember(uri) { mutableStateOf(false) }
    var needPermission by remember(uri) { mutableStateOf(false) }
    val installError = patch.installError.value

    LaunchedEffect(uri) { check = patch.check(context, uri) }
    LaunchedEffect(installError) { if (installError != null) waitingForAndroid = false }

    fun close() {
        patch.incoming.value = null
        patch.installError.value = null
        if (!building) patch.cleanUp(context)
    }

    fun start(ready: io.github.sammynashed.emran.data.update.PatchUpdate.Check.Ready) {
        if (!patch.canInstall(context)) {
            needPermission = true
            return
        }
        needPermission = false
        building = true
        failed = false
        patch.installError.value = null
        scope.launch {
            val apk = patch.build(context, ready.file) { progress = it }
            building = false
            if (apk == null) {
                failed = true
                return@launch
            }
            waitingForAndroid = true
            runCatching { patch.install(context, apk) }
                .onFailure { waitingForAndroid = false; failed = true }
        }
    }

    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, needPermission) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME &&
                needPermission && patch.canInstall(context)
            ) {
                (check as? io.github.sammynashed.emran.data.update.PatchUpdate.Check.Ready)
                    ?.let { start(it) }
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val here = BuildConfig.VERSION_NAME
    when (val current = check) {
        null -> GlassDialog(
            onDismiss = {},
            title = tr(lang, "Berkas pembaruan", "Update file", "ملف تحديث"),
        ) {
            Body(tr(lang, "Membaca berkas…", "Reading the file…", "جارٍ قراءة الملف…"))
        }
        io.github.sammynashed.emran.data.update.PatchUpdate.Check.NotAPatch -> GlassDialog(
            onDismiss = ::close,
            title = tr(lang, "Bukan berkas pembaruan", "Not an update file", "ليس ملف تحديث"),
            dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
        ) {
            Body(
                tr(
                    lang,
                    "Berkas ini bukan pembaruan Hafizh Hub. Pembaruan resmi ada di halaman rilis GitHub Rikki53/HafizhHub.",
                    "This file isn't a Hafizh Hub update. Official updates are on the GitHub releases page of Rikki53/HafizhHub.",
                    "هذا الملف ليس تحديثًا لـ Hafizh Hub. التحديثات الرسمية في صفحة إصدارات GitHub ‏Rikki53/HafizhHub.",
                ),
            )
        }
        io.github.sammynashed.emran.data.update.PatchUpdate.Check.AlreadyUpToDate -> GlassDialog(
            onDismiss = ::close,
            title = tr(lang, "Sudah versi terbaru", "Already up to date", "عندك أحدث نسخة"),
            dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
        ) {
            Body(
                tr(
                    lang,
                    "Hafizh Hub Anda versi $here, dan berkas ini tidak membawa yang lebih baru.",
                    "You have Hafizh Hub $here; this file has nothing newer.",
                    "عندك Hafizh Hub $here، وهذا الملف لا يضيف شيئًا جديدًا.",
                ),
            )
        }
        is io.github.sammynashed.emran.data.update.PatchUpdate.Check.WrongVersion -> GlassDialog(
            onDismiss = ::close,
            title = tr(lang, "Berkas ini untuk versi lain", "This file is for another version", "هذا الملف لإصدار آخر"),
            confirmLabel = tr(lang, "Buka halaman rilis", "Open the releases page", "افتح صفحة الإصدارات"),
            onConfirm = { close(); UpdateChecker.openReleases(context) },
            dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
        ) {
            val from = current.header.fromVersionName.ifBlank { "?" }
            Body(
                tr(
                    lang,
                    "Berkas ini memperbarui $from ke ${current.header.toVersionName}, sedangkan Anda memakai $here. Unduh APK penuh dari halaman rilis GitHub dan pasang di atas yang sekarang; data Anda tetap.",
                    "This file updates $from to ${current.header.toVersionName}, and you have $here. Download the full APK from the GitHub releases page and install it over this one; your data stays.",
                    "هذا الملف يحدّث $from إلى ${current.header.toVersionName}، وعندك $here. نزّل APK الكامل من صفحة إصدارات GitHub وثبّته فوق الحالي؛ بياناتك تبقى.",
                ),
            )
        }
        is io.github.sammynashed.emran.data.update.PatchUpdate.Check.Ready -> {
            val to = current.header.toVersionName
            when {
                building -> GlassDialog(
                    onDismiss = {},
                    title = tr(lang, "Memperbarui ke v$to", "Updating to v$to", "تحديث إلى v$to"),
                ) {
                    Body(
                        tr(
                            lang,
                            "Menyiapkan pembaruan… ${(progress * 100).toInt()}%",
                            "Preparing the update… ${(progress * 100).toInt()}%",
                            "جارٍ تجهيز التحديث… ${(progress * 100).toInt()}%",
                        ),
                    )
                    GlassProgress(progress)
                }
                waitingForAndroid -> GlassDialog(
                    onDismiss = ::close,
                    title = tr(lang, "Memperbarui ke v$to", "Updating to v$to", "تحديث إلى v$to"),
                    dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
                ) {
                    Body(
                        tr(
                            lang,
                            "Ketuk \"Perbarui\" di layar Android. Hafizh Hub tertutup sebentar lalu kembali sebagai versi baru; data Anda tetap.",
                            "Tap \"Update\" on Android's screen. Hafizh Hub closes for a moment and comes back as the new version; your data stays.",
                            "اضغط «تحديث» في شاشة أندرويد. يُغلق Hafizh Hub لحظة ثم يعود بالإصدار الجديد؛ بياناتك تبقى.",
                        ),
                    )
                }
                failed -> GlassDialog(
                    onDismiss = ::close,
                    title = tr(lang, "Pembaruan gagal", "Couldn't update", "تعذّر التحديث"),
                    confirmLabel = tr(lang, "Buka halaman rilis", "Open the releases page", "افتح صفحة الإصدارات"),
                    onConfirm = { close(); UpdateChecker.openReleases(context) },
                    dismissLabel = tr(lang, "Tutup", "Close", "إغلاق"),
                ) {
                    Body(
                        tr(
                            lang,
                            "Berkasnya tidak utuh atau rusak, jadi tidak ada yang berubah di aplikasi. Unduh APK penuh dari halaman rilis GitHub.",
                            "The file is incomplete or damaged, so nothing in the app changed. Download the full APK from the GitHub releases page.",
                            "الملف ناقص أو تالف، فلم يتغيّر شيء في التطبيق. نزّل APK الكامل من صفحة إصدارات GitHub.",
                        ),
                    )
                }
                needPermission -> GlassDialog(
                    onDismiss = ::close,
                    title = tr(lang, "Satu langkah dulu", "One step first", "خطوة واحدة أولًا"),
                    confirmLabel = tr(lang, "Buka pengaturan", "Open settings", "افتح الإعدادات"),
                    onConfirm = { patch.openInstallPermission(context) },
                    dismissLabel = tr(lang, "Batal", "Cancel", "إلغاء"),
                ) {
                    Body(
                        tr(
                            lang,
                            "Izinkan Hafizh Hub memasang pembaruan (sekali saja): nyalakan \"Izinkan dari sumber ini\", lalu kembali dan pembaruan lanjut sendiri.",
                            "Let Hafizh Hub install updates (only once): turn on \"Allow from this source\", then come back and the update carries on by itself.",
                            "اسمح لـ Hafizh Hub بتثبيت التحديثات (مرة واحدة): فعّل «السماح من هذا المصدر» ثم ارجع، وسيكمل التحديث وحده.",
                        ),
                    )
                }
                else -> GlassDialog(
                    onDismiss = ::close,
                    title = tr(lang, "Perbarui ke v$to", "Update to v$to", "تحديث إلى v$to"),
                    subtitle = tr(lang, "Dari versi $here", "From version $here", "من الإصدار $here"),
                    confirmLabel = tr(lang, "Perbarui sekarang", "Update now", "حدّث الآن"),
                    onConfirm = { start(current) },
                    dismissLabel = tr(lang, "Nanti saja", "Later", "لاحقًا"),
                ) {
                    Body(
                        tr(
                            lang,
                            "Berkas ini kecil karena hanya membawa yang baru; sisanya diambil dari Hafizh Hub yang sudah terpasang. Data dan pengaturan Anda tetap.",
                            "The file is small because it carries only what's new; the rest comes from the Hafizh Hub already on your phone. Your data and settings stay as they are.",
                            "الملف صغير لأنه يحمل الجديد فقط، والباقي يؤخذ من Hafizh Hub المثبّت عندك. بياناتك وإعداداتك تبقى كما هي.",
                        ),
                    )
                    if (installError != null && installError != "aborted") {
                        Fine(
                            tr(
                                lang,
                                "Android belum menyelesaikan pemasangan sebelumnya. Coba lagi.",
                                "Android didn't finish the install last time. Try again.",
                                "أندرويد لم يكمل التثبيت في المرة السابقة. جرّب مرة أخرى.",
                            ),
                        )
                    }
                }
            }
        }
    }
}
