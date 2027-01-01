package io.github.sammynashed.emran.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Matrix
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.view.TextureView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import io.github.sammynashed.emran.data.LocationPreset
import io.github.sammynashed.emran.data.LocationPresets
import io.github.sammynashed.emran.data.audio.Mp3Catalog
import io.github.sammynashed.emran.data.audio.Mp3Quran
import io.github.sammynashed.emran.data.audio.NatureSounds
import io.github.sammynashed.emran.data.video.VideoBackgrounds
import io.github.sammynashed.emran.service.AdhanPolicy
import io.github.sammynashed.emran.ui.design.GlassDivider
import io.github.sammynashed.emran.ui.design.GlassSegmented
import io.github.sammynashed.emran.ui.design.LocalOpenSky
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.SkyHost
import io.github.sammynashed.emran.ui.design.Space
import io.github.sammynashed.emran.ui.design.dialogPanelColor
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.design.pressRow
import io.github.sammynashed.emran.ui.localization.Text
import io.github.sammynashed.emran.ui.viewmodel.PrayerViewModel
import kotlinx.coroutines.launch

private const val STEPS = 8

/** Deselerasi lembut yang sama dengan dorongan layar aplikasi (NavEase di MainActivity). */
private val OnboardingNavEase = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

private class AdhanChoice(val key: String, val label: String)
private val ADHAN_CHOICES = listOf(
    AdhanChoice("default", "Suara bawaan HP"),
    AdhanChoice("ahmad_alnafees", "Ahmad Alnafys"),
    AdhanChoice("mishary_alafasy", "Mishary Alafasy"),
    AdhanChoice("saad_alghamdi", "Saad Alghamdy"),
)

private fun onboardingPrefs(context: Context) =
    context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE)

// Status izin dibaca ulang dari sistem tiap masuk langkah dan tiap kembali ke
// aplikasi, supaya izin yang sudah diberikan tidak pernah diminta lagi.
private fun notificationsGranted(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

private fun locationGranted(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

private fun batteryUnrestricted(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    return pm?.isIgnoringBatteryOptimizations(context.packageName) == true
}

/** Tiga bahasa aplikasi; Indonesia bawaan terpilih, sisanya mengikuti pilihan tersimpan. */
private class LanguageChoice(val code: String, val label: String)
private val LANGUAGE_CHOICES = listOf(
    LanguageChoice("id", "Bahasa Indonesia"),
    LanguageChoice("en", "English"),
    LanguageChoice("ar", "العربية"),
)

/**
 * Delapan suara latar dipetakan ke empat klip alam CC0 yang ada
 * (hujan/laut/hutan/langit di VideoBackgrounds.NATURE), yang paling dekat:
 * petir ikut hujan, sungai dan api perapian ikut hutan (air terjun dan api
 * unggun), angin dan malam ikut langit.
 */
private fun clipForNature(soundId: String?): VideoBackgrounds.Clip? {
    val clipId = when (soundId) {
        "rain" -> "alam-hujan"
        "thunder" -> "alam-hujan-badai"
        "waves" -> "alam-laut"
        "forest" -> "alam-hutan"
        "river" -> "alam-sungai"
        "fire" -> "alam-api"
        "wind" -> "alam-angin"
        "night" -> "alam-langit"
        else -> return null
    }
    return VideoBackgrounds.NATURE.firstOrNull { it.id == clipId }
}

/**
 * Pemakaian pertama: delapan langkah tenang di langit dan kaca yang sama dengan
 * seluruh aplikasi, semua bahasa Indonesia untuk ibu-ibu.
 *   1. Bahasa (Indonesia bawaan, English, العربية) dan Mode Sederhana.
 *   2. Izin lokasi untuk jadwal salat dan kiblat, metode Kemenag; boleh dilewati
 *      (sementara Jakarta) atau pilih kota sendiri.
 *   3. Gaya azan: izin notifikasi, suara azan, dan cara azan sampai.
 *   4. Qari favorit dari katalog MP3Quran (foto Wikimedia Commons untuk qari terkenal, inisial untuk yang lain).
 *   5. Suara latar alam di atas video alam layar penuh, dengan contoh bunyi.
 *   6. Target dengar harian.
 *   7. Pengingat konsistensi, boleh dilewati.
 *   8. Izin baterai, terakhir, supaya azan tidak dimatikan HP.
 *
 * Pilihan langkah 4–7 disimpan langsung ke SharedPreferences "emran_settings"
 * (fav_qari_codes, nature_selected, daily_goal_minutes, reminder_consistency)
 * supaya tetap tersimpan walau aplikasi ditutup di tengah jalan.
 */
@Composable
fun OnboardingScreen(
    viewModel: PrayerViewModel,
    currentLanguage: String = "id",
    onLanguageSelect: (String) -> Unit = {},
    onFinished: (themePreset: String, location: LocationPreset, notificationsEnabled: Boolean, calculationMethod: String, asrSchool: String, defaultAdhanSound: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val prefs = remember(context) { onboardingPrefs(context) }

    // rememberSaveable: putar layar / proses dibuat ulang tidak mengulang
    // onboarding dari awal dan tidak meminta izin yang sama dua kali.
    var step by rememberSaveable { mutableIntStateOf(0) }
    var location by rememberSaveable(
        stateSaver = listSaver<LocationPreset?, Any>(
            save = { if (it == null) emptyList() else listOf(it.name, it.latitude, it.longitude, it.zoneId) },
            restore = {
                if (it.size < 4) null
                else LocationPreset(it[0] as String, it[1] as Double, it[2] as Double, it[3] as String)
            },
        ),
    ) { mutableStateOf<LocationPreset?>(null) }
    var sound by rememberSaveable { mutableStateOf("default") }
    // Cara azan sampai: ikuti HP (bawaan), siang tenang, atau bangunkan untuk Subuh.
    var behavior by rememberSaveable { mutableStateOf("phone") }
    var notifications by remember { mutableStateOf(notificationsGranted(context)) }
    // Izin notifikasi cukup diminta sekali selama onboarding, walau aplikasi
    // ditutup di tengah jalan: tandanya disimpan, bukan hanya di ingatan.
    var asked by remember { mutableStateOf(prefs.getBoolean("onboarding_notif_asked", false)) }
    // Penjaga klik ganda/recomposition: launcher izin tidak pernah dipicu dua kali.
    var askingNotifications by remember { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        askingNotifications = false
        notifications = ok || notificationsGranted(context)
        asked = true
        prefs.edit().putBoolean("onboarding_notif_asked", true).apply()
    }
    // Kembali dari pengaturan sistem / dialog izin: baca ulang statusnya,
    // jangan tampilkan permintaan untuk izin yang ternyata sudah diberikan.
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                notifications = notificationsGranted(context)
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    var favQari by remember {
        mutableStateOf(
            prefs.getString("fav_qari_codes", "").orEmpty()
                .split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
        )
    }
    var qariCatalog by remember { mutableStateOf<Mp3Catalog?>(null) }
    var qariLoading by remember { mutableStateOf(false) }
    var natureId by remember { mutableStateOf(prefs.getString("nature_selected", null)?.takeIf { it.isNotBlank() }) }
    var goalMinutes by remember { mutableIntStateOf(prefs.getInt("daily_goal_minutes", 5).coerceIn(1, 120)) }
    var reminder by remember { mutableStateOf(prefs.getBoolean("reminder_consistency", false)) }

    fun saveFav(codes: Set<String>) {
        favQari = codes
        prefs.edit().putString("fav_qari_codes", codes.joinToString(",")).apply()
    }
    fun saveNature(id: String?) {
        natureId = id
        prefs.edit().putString("nature_selected", id ?: "").apply()
    }
    fun saveGoal(minutes: Int) {
        goalMinutes = minutes.coerceIn(1, 120)
        // Lewat ListenInsights supaya streak + widget ikut segar.
        io.github.sammynashed.emran.data.ListenInsights.setGoalMinutes(context, goalMinutes)
    }
    fun saveReminder(on: Boolean) {
        reminder = on
        prefs.edit().putBoolean("reminder_consistency", on).apply()
    }

    // Latar video langkah suara latar: klip CC0 diunduh sekali saat suaranya
    // dipilih (mekanisme VideoBackgrounds.download yang sama dengan layar
    // video Al-Qur'an), lalu diputar bisu berulang di belakang langkah itu.
    // Unduhan jalan di scope layar ini, bukan terikat langkah, supaya pindah
    // langkah di tengah unduhan tidak membatalkannya dan tidak mengunduh ulang.
    val scope = rememberCoroutineScope()
    val selectedNatureClip = clipForNature(natureId)
    var natureDlFor by remember { mutableStateOf<String?>(null) }
    var natureDlProgress by remember { mutableStateOf(0f) }
    var natureDlFailedFor by remember { mutableStateOf<String?>(null) }
    var natureClipVersion by remember { mutableIntStateOf(0) }
    var natureRetry by remember { mutableIntStateOf(0) }
    LaunchedEffect(step, selectedNatureClip?.id, natureRetry) {
        val clip = selectedNatureClip ?: return@LaunchedEffect
        if (step != 4 || clip.isReady(context) || natureDlFor == clip.id) return@LaunchedEffect
        natureDlFor = clip.id
        natureDlProgress = 0f
        natureDlFailedFor = null
        scope.launch {
            val ok = VideoBackgrounds.download(context.applicationContext, clip) { progress ->
                if (natureDlFor == clip.id) natureDlProgress = progress
            }
            if (natureDlFor == clip.id) natureDlFor = null
            if (ok) natureClipVersion++ else natureDlFailedFor = clip.id
        }
    }

    // Katalog qari baru diambil saat langkahnya tiba, sekali saja.
    // Sekalian baca ulang izin notifikasi tiap masuk langkah: yang sudah
    // diberikan langsung tampil sebagai beres, tanpa permintaan lagi.
    LaunchedEffect(step) {
        notifications = notificationsGranted(context)
        if (step == 3 && qariCatalog == null && !qariLoading) {
            qariLoading = true
            qariCatalog = runCatching { Mp3Quran.reciters(context) }.getOrNull()
            qariLoading = false
        }
    }

    BackHandler(enabled = step > 0) { step -= 1 }

    // Penyiapan adalah satu hari di lembah: mulai saat matahari terbit, tiap jawaban
    // menggerakkan matahari, sampai malam dan selesai.
    val minute = floatArrayOf(405f, 480f, 570f, 660f, 790f, 905f, 1035f, 1210f)[step]
    val scenes = io.github.sammynashed.emran.ui.design.ValleyScene.Companion
    SkyHost(viewModel = viewModel, modifier = modifier, scene = if (step == 0 || step == STEPS - 1) scenes.Today else scenes.Setup, minute = minute) {
        Box(Modifier.fillMaxSize()) {
            // Langkah suara latar ala Quranify: video alam layar penuh di belakang
            // semuanya (bilah atas dan tombol Lanjutkan ikut di atas video),
            // tanpa kartu/kotak kaca. Muncul/hilang dengan fade lembut Emran.
            AnimatedVisibility(
                visible = step == 4,
                modifier = Modifier.fillMaxSize(),
                enter = fadeIn(tween(420)),
                exit = fadeOut(tween(300)),
            ) {
                NatureVideoBackdrop(natureId, natureClipVersion, Modifier.fillMaxSize())
            }
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = Space.screen),
        ) {
            OnboardingTopBar(step = step, onBack = if (step > 0) ({ step -= 1 }) else null)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        val fwd = targetState > initialState
                        (slideInHorizontally(tween(320, easing = OnboardingNavEase)) { if (fwd) it / 4 else -it / 4 } + fadeIn(tween(320))) togetherWith
                            (slideOutHorizontally(tween(220, easing = OnboardingNavEase)) { if (fwd) -it / 4 else it / 4 } + fadeOut(tween(160)))
                    },
                    label = "onboarding",
                ) { s ->
                    when (s) {
                        0 -> WelcomeStep(currentLanguage, onLanguageSelect)
                        1 -> PlaceStep(location) { location = it }
                        2 -> ReminderStep(notifications, asked, sound, { sound = it }, behavior, { behavior = it })
                        3 -> QariStep(qariCatalog, qariLoading, favQari) { code ->
                            saveFav(if (code in favQari) favQari - code else favQari + code)
                        }
                        4 -> NatureStep(
                            natureId, ::saveNature,
                            downloading = selectedNatureClip != null && natureDlFor == selectedNatureClip.id,
                            downloadProgress = natureDlProgress,
                            downloadFailed = selectedNatureClip != null && natureDlFailedFor == selectedNatureClip.id,
                            onRetryDownload = { natureDlFailedFor = null; natureRetry++ },
                        )
                        5 -> GoalStep(goalMinutes, ::saveGoal)
                        6 -> ConsistencyStep(reminder, goalMinutes, ::saveReminder)
                        else -> BatteryStep(location, favQari.size, goalMinutes)
                    }
                }
            }

            Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
                val last = step == STEPS - 1
                val needsPlace = step == 1 && location == null
                val toAllow = step == 2 && !notifications && !asked
                BigButton(
                    label = when {
                        toAllow -> "Izinkan notifikasi"
                        last -> "Mulai pakai Hafizh Hub"
                        else -> "Lanjutkan"
                    },
                    enabled = !needsPlace,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (toAllow && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        // Cek dulu sebelum meminta: sudah diberikan = langsung
                        // lanjut tanpa dialog; sedang meminta / sudah pernah
                        // diminta = jangan picu launcher lagi.
                        when {
                            notificationsGranted(context) -> { notifications = true; step += 1 }
                            askingNotifications || asked -> Unit
                            else -> {
                                askingNotifications = true
                                ask.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    } else if (last) {
                        NatureSounds.stop()
                        // Simpan sekali lagi, termasuk bawaan yang tidak pernah disentuh.
                        prefs.edit()
                            .putString("fav_qari_codes", favQari.joinToString(","))
                            .putString("nature_selected", natureId ?: "")
                            .putInt("daily_goal_minutes", goalMinutes)
                            .putBoolean("reminder_consistency", reminder)
                            .apply()
                        val loc = location
                            ?: LocationPresets.list.firstOrNull { it.name.startsWith("Jakarta") }
                            ?: LocationPresets.list[0]
                        AdhanPolicy.apply {
                            setWakeForFajr(context, behavior == "wake")
                            val quiet = behavior == "quiet"
                            listOf("Dhuhr", "Asr").forEach { setMode(context, it, if (quiet) AdhanPolicy.Mode.VIBRATE else AdhanPolicy.Mode.ADHAN) }
                        }
                        // Metode Kemenag dan mazhab Syafi'i: bawaan Indonesia.
                        onFinished("EXPRESSIVE", loc, notifications, "KEMENAG", "SHAFII", sound)
                    } else step += 1
                }
                // Jalan pintas yang tenang: lewati langkah yang boleh dilewati.
                Box(Modifier.fillMaxWidth().height(46.dp), contentAlignment = Alignment.Center) {
                    when {
                        needsPlace -> QuietAction("Lewati dulu") {
                            location = LocationPresets.list.firstOrNull { it.name.startsWith("Jakarta") }
                            step += 1
                        }
                        toAllow -> QuietAction("Nanti saja") {
                            // Dilewati = jangan ditanya lagi di onboarding ini.
                            asked = true
                            prefs.edit().putBoolean("onboarding_notif_asked", true).apply()
                            step += 1
                        }
                        step == 3 || step == 4 -> QuietAction("Lewati dulu") { step += 1 }
                        step == 6 -> QuietAction("Lewati dulu") { saveReminder(false); step += 1 }
                    }
                }
            }
            }
        }
    }
}

/** Bilah atas: tombol kembali lingkaran kaca, progress bar, dan "Langkah X dari 8". */
@Composable
private fun OnboardingTopBar(step: Int, onBack: (() -> Unit)?) {
    val sky = LocalSky.current
    val fraction by animateFloatAsState((step + 1).toFloat() / STEPS, tween(320, easing = OnboardingNavEase), label = "progress")
    Row(
        Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(
                Modifier.size(48.dp).clip(CircleShape)
                    .background(sky.ink.copy(alpha = 0.12f))
                    .border(1.dp, sky.ink.copy(alpha = 0.20f), CircleShape)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Kembali", tint = sky.ink, modifier = Modifier.size(26.dp))
            }
        } else {
            Spacer(Modifier.size(48.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Box(
                Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    .background(sky.ink.copy(alpha = 0.20f)),
            ) {
                Box(
                    Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(6.dp)
                        .clip(RoundedCornerShape(3.dp)).background(sky.ink),
                )
            }
            Text(
                "Langkah ${step + 1} dari $STEPS",
                color = sky.inkSoft, fontSize = 12.5.sp, maxLines = 1,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

// ---- 1. Bahasa + Mode Sederhana ------------------------------------------------------

@Composable
private fun WelcomeStep(currentLanguage: String, onLanguage: (String) -> Unit) {
    val sky = LocalSky.current
    val open = LocalOpenSky.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    // Bahasa Indonesia bawaan terpilih; pilihan lain yang sudah tersimpan
    // (current_language di PrayerViewModel) ditampilkan apa adanya.
    // Ketuk pilihan langsung mengganti bahasa aplikasi lewat onLanguage,
    // yang menyimpan current_language dan mengganti LocalAppLanguage.
    val selectedLanguage = currentLanguage.takeIf { code -> LANGUAGE_CHOICES.any { it.code == code } } ?: "id"
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(18.dp))
        Text(
            "Hafizh Hub", color = open.ink, fontSize = cappedSp(54f, 1.1f), lineHeight = cappedSp(64f, 1.1f),
            fontWeight = FontWeight.Light, letterSpacing = (-1.5).sp, maxLines = 1, softWrap = false,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 4.dp),
        )
        Text(
            "Salat, Al-Qur'an, dan dzikir,\ndengan tenang dan mudah.",
            color = open.ink, fontSize = 20.sp, lineHeight = 29.sp, fontWeight = FontWeight.Light,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        )
        Spacer(Modifier.weight(1f))
        Text(
            "Bahasa", color = sky.inkSoft, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 6.dp, bottom = 4.dp),
        )
        LANGUAGE_CHOICES.forEachIndexed { index, choice ->
            val on = choice.code == selectedLanguage
            Row(
                Modifier.fillMaxWidth().pressRow({
                    if (!on) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onLanguage(choice.code)
                    }
                }).heightIn(min = 58.dp).padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        choice.label,
                        color = if (on) sky.ink else sky.inkSoft,
                        fontSize = 21.sp, lineHeight = 26.sp,
                        fontWeight = if (on) FontWeight.Medium else FontWeight.Light,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                if (on) Icon(Icons.Default.Check, "Terpilih", tint = sky.ink, modifier = Modifier.size(24.dp))
                else Spacer(Modifier.size(24.dp))
            }
            if (index < LANGUAGE_CHOICES.lastIndex) GlassDivider()
        }
        GlassDivider()
        // Mode Sederhana ditawarkan sejak awal: tulisan lebih besar, menu seperlunya saja.
        Row(
            Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    "Mode Sederhana", color = sky.ink, fontSize = 19.sp, fontWeight = FontWeight.Medium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "Tulisan lebih besar, menu seperlunya saja",
                    color = sky.inkSoft, fontSize = 14.sp, lineHeight = 19.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
            val simple = io.github.sammynashed.emran.data.SimpleMode.on
            GlassSegmented(
                options = listOf("off" to "Mati", "on" to "Nyala"),
                selectedKey = if (simple) "on" else "off",
                onSelect = { io.github.sammynashed.emran.data.SimpleMode.set(context, it == "on") },
                modifier = Modifier.width(150.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

// ---- 2. Lokasi salat/kiblat, metode Kemenag -----------------------------------------------------

@Composable
private fun PlaceStep(selected: LocationPreset?, onPick: (LocationPreset) -> Unit) {
    val sky = LocalSky.current
    val context = LocalContext.current
    // Cek izin lokasi saat masuk langkah dan saat kembali ke aplikasi:
    // yang sudah diberikan tidak diminta lagi (tombol di bawah langsung
    // memakai lokasi tanpa dialog izin), langkah ini tinggal memilih kota.
    var locGranted by remember { mutableStateOf(locationGranted(context)) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                locGranted = locationGranted(context)
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    var query by remember { mutableStateOf("") }
    val shown = remember(query) {
        if (query.isBlank()) LocationPresets.list
        else LocationPresets.list.filter { it.name.contains(query, ignoreCase = true) }
    }
    Column(Modifier.fillMaxSize()) {
        Header(
            selected?.name ?: "Di mana Anda tinggal?",
            "Untuk jadwal salat dan arah kiblat. Hitungan waktunya memakai metode Kemenag (Indonesia).",
            compact = true,
        )
        CurrentLocationButton(lang = "id", onLocationResolved = onPick)
        if (locGranted) {
            Text(
                "Izin lokasi sudah diberikan, jadi tidak ditanya lagi.",
                color = sky.inkSoft, fontSize = 13.sp, lineHeight = 18.sp,
                modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 2.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Atau pilih kota sendiri",
            color = sky.inkSoft, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 6.dp, bottom = 2.dp),
        )
        Text(
            "Belum mau memilih sekarang? Ketuk Lewati dulu di bawah — sementara memakai Jakarta, bisa diubah nanti di Pengaturan.",
            color = sky.inkSoft, fontSize = 13.sp, lineHeight = 18.sp,
            modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 6.dp),
        )
        Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, null, tint = sky.inkSoft, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) Text("Cari kota atau negara", color = sky.inkSoft, fontSize = 16.sp)
                BasicTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    textStyle = TextStyle(color = sky.ink, fontSize = 16.sp),
                    cursorBrush = SolidColor(sky.ink), modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        GlassDivider()
        Box(
            Modifier.fillMaxWidth().weight(1f).drawWithContent {
                drawContent()
                val edge = 44.dp.toPx()
                drawRect(
                    Brush.verticalGradient(listOf(sky.ground.copy(alpha = 0f), sky.ground), size.height - edge, size.height),
                    Offset(0f, size.height - edge), Size(size.width, edge),
                )
            },
        ) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 6.dp, bottom = 44.dp),
            ) {
                items(shown, key = { it.name }) { p ->
                    val on = selected?.name == p.name
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 50.dp)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onPick(p) }
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            p.name,
                            color = if (on) sky.ink else sky.inkSoft, fontSize = 16.sp,
                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        if (on) Icon(Icons.Default.Check, null, tint = sky.ink, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

// ---- 3. Gaya azan --------------------------------------------------------------------------------

@Composable
private fun ReminderStep(
    granted: Boolean,
    asked: Boolean,
    sound: String,
    onSound: (String) -> Unit,
    behavior: String,
    onBehavior: (String) -> Unit,
) {
    val sky = LocalSky.current
    val context = LocalContext.current
    var playing by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    fun stop() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        playing = null
    }
    DisposableEffect(Unit) { onDispose { stop() } }
    fun preview(key: String) {
        if (playing == key) { stop(); return }
        stop()
        runCatching {
            val p = if (key == "default") {
                MediaPlayer().apply {
                    setDataSource(context, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                    setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    prepare()
                }
            } else {
                val res = context.resources.getIdentifier(key, "raw", context.packageName)
                if (res != 0) MediaPlayer.create(context, res) else null
            }
            if (p != null) {
                p.setOnCompletionListener { stop() }
                player = p; playing = key; p.start()
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Header(
            "Gaya azan",
            "Hafizh Hub mengingatkan tiap waktu salat, dan tidak mengirim apa-apa ke mana pun.",
            compact = true,
        )
        if (!granted) {
            Text(
                if (asked) "Notifikasi belum diizinkan. Bisa dihidupkan nanti di pengaturan HP."
                else "Ketuk Izinkan notifikasi di bawah supaya azan bisa berbunyi.",
                color = sky.ink, fontSize = 16.sp, lineHeight = 24.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            )
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text(
                "Pilih suara azan",
                color = sky.inkSoft, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
            )
            ADHAN_CHOICES.forEach { v ->
                val on = sound == v.key
                Row(
                    Modifier.fillMaxWidth().pressRow({ onSound(v.key) }).heightIn(min = 60.dp).padding(start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        v.label, color = if (on) sky.ink else sky.inkSoft, fontSize = 17.sp,
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f), maxLines = 2,
                    )
                    if (on) Icon(Icons.Default.Check, null, tint = sky.ink, modifier = Modifier.size(20.dp))
                    Box(
                        Modifier.size(48.dp).clip(CircleShape)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { preview(v.key) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (playing == v.key) Icons.Default.Stop else Icons.Default.PlayArrow,
                            "Dengarkan contoh", tint = sky.ink, modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Bagaimana azan sampai ke Anda?",
                color = sky.inkSoft, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
            )
            GlassSegmented(
                options = listOf("phone" to "Ikuti HP", "quiet" to "Siang tenang", "wake" to "Bangunkan saya"),
                selectedKey = behavior,
                onSelect = onBehavior,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                when (behavior) {
                    "quiet" -> "Zuhur dan Asar hanya bergetar; yang lain tetap azan. Mode senyap selalu dihormati."
                    "wake" -> "Azan Subuh berbunyi penuh sekeras alarm, walau HP senyap. Bisa diubah kapan saja di Pengaturan."
                    else -> "Azan mengikuti volume notifikasi HP, mode senyap, dan Jangan Ganggu."
                },
                color = sky.inkSoft, fontSize = 14.sp, lineHeight = 20.sp,
                modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 12.dp),
            )
        }
    }
}

// ---- 4. Qari favorit MP3Quran ---------------------------------------------------------------------

@Composable
private fun QariStep(
    catalog: Mp3Catalog?,
    loading: Boolean,
    selected: Set<String>,
    onToggle: (String) -> Unit,
) {
    val sky = LocalSky.current
    var query by remember { mutableStateOf("") }
    val all = catalog?.reciters.orEmpty()
    val shown = remember(query, all) {
        if (query.isBlank()) all
        else all.filter {
            it.nameLatin.contains(query, ignoreCase = true) ||
                it.nameAr.contains(query) || it.code.contains(query, ignoreCase = true)
        }
    }
    Column(Modifier.fillMaxSize()) {
        Header(
            "Qari favorit Anda",
            "Pilih satu atau beberapa. Nanti mudah ditemukan saat dengar murotal.",
            compact = true,
        )
        Row(
            Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(27.dp))
                .background(sky.ink.copy(alpha = 0.08f))
                .border(1.dp, sky.ink.copy(alpha = 0.14f), RoundedCornerShape(27.dp))
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Search, null, tint = sky.inkSoft, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) Text("Cari nama qari", color = sky.inkSoft, fontSize = 16.sp)
                BasicTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    textStyle = TextStyle(color = sky.ink, fontSize = 16.sp),
                    cursorBrush = SolidColor(sky.ink), modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { query = "" },
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Default.Close, "Bersihkan pencarian", tint = sky.inkSoft, modifier = Modifier.size(19.dp)) }
            }
        }
        if (selected.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                selected.forEach { code ->
                    val name = all.firstOrNull { it.code == code }?.nameLatin ?: code
                    Row(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(sky.ink.copy(alpha = 0.14f))
                            .border(1.dp, sky.ink.copy(alpha = 0.22f), RoundedCornerShape(50))
                            .padding(start = 6.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        io.github.sammynashed.emran.ui.design.QariAvatar(name, 30.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            name, color = sky.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 150.dp),
                        )
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onToggle(code) },
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Default.Close, "Hapus $name dari favorit", tint = sky.ink, modifier = Modifier.size(17.dp)) }
                    }
                }
            }
        } else {
            Spacer(Modifier.height(12.dp))
        }
        when {
            loading && all.isEmpty() -> Row(
                Modifier.fillMaxWidth().padding(vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(color = sky.ink, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text("Memuat daftar qari…", color = sky.inkSoft, fontSize = 15.sp)
            }
            catalog?.fromFallback == true -> Text(
                "Internet belum terjangkau, jadi ini qari populer yang sudah ada di aplikasi. Daftar lengkap muncul saat internet tersambung.",
                color = sky.inkSoft, fontSize = 13.5.sp, lineHeight = 19.sp,
                modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp),
            )
        }
        if (shown.isEmpty() && !loading) {
            Text(
                if (all.isEmpty()) "Daftar qari belum bisa dimuat. Boleh dilewati dulu, bisa dipilih nanti."
                else "Tidak ada qari dengan nama itu.",
                color = sky.inkSoft, fontSize = 15.sp, lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            )
        }
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            items(shown, key = { it.code }) { reciter ->
                val on = reciter.code in selected
                Row(
                    Modifier.fillMaxWidth().pressRow({ onToggle(reciter.code) })
                        .heightIn(min = 66.dp).padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    io.github.sammynashed.emran.ui.design.QariAvatar(reciter.nameLatin, 46.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            reciter.nameLatin,
                            color = if (on) sky.ink else sky.ink.copy(alpha = 0.88f),
                            fontSize = 16.5.sp, lineHeight = 21.sp,
                            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                        if (reciter.nameAr.isNotBlank()) {
                            Text(
                                reciter.nameAr, color = sky.inkSoft, fontSize = 13.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        Modifier.size(28.dp).clip(RoundedCornerShape(8.dp))
                            .background(if (on) Color.White else Color.Transparent)
                            .border(1.5.dp, if (on) Color.White else sky.ink.copy(alpha = 0.35f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (on) Icon(Icons.Default.Check, "Terpilih", tint = sky.onWhite, modifier = Modifier.size(18.dp))
                    }
                }
                GlassDivider()
            }
        }
    }
}

// ---- 5. Suara latar --------------------------------------------------------------------------------

private fun natureIcon(id: String): ImageVector = when (id) {
    "rain" -> Icons.Default.Cloud
    "forest" -> Icons.Default.Forest
    "waves" -> Icons.Default.Waves
    "thunder" -> Icons.Default.Thunderstorm
    "fire" -> Icons.Default.Whatshot
    "river" -> Icons.Default.Water
    "wind" -> Icons.Default.Air
    else -> Icons.Default.NightsStay
}

/** Warna latar tiap suara: hujan kelabu-biru, api jingga, malam nila, dan seterusnya. */
private fun natureColors(id: String?): Pair<Color, Color> = when (id) {
    "rain" -> Color(0xFF33566E) to Color(0xFF16283A)
    "forest" -> Color(0xFF2E6B3E) to Color(0xFF12301D)
    "waves" -> Color(0xFF16697A) to Color(0xFF0A3542)
    "thunder" -> Color(0xFF3D3A5E) to Color(0xFF1B1930)
    "fire" -> Color(0xFF8A3B12) to Color(0xFF3D1A08)
    "river" -> Color(0xFF1F7A6D) to Color(0xFF0D3A34)
    "wind" -> Color(0xFF7A8B6F) to Color(0xFF3E4A38)
    "night" -> Color(0xFF23255E) to Color(0xFF0D0E2E)
    else -> Color(0xFF33566E) to Color(0xFF16283A)
}

/**
 * Latar video alam layar penuh untuk langkah suara latar, pola yang sama
 * dengan pratinjau QuranVideoScreen: ExoPlayer media3 bisu dan berulang,
 * ditempel ke TextureView dengan potong-tengah (centre-crop). Klip yang
 * belum terunduh / gagal diputar jatuh ke gradien warna suara yang sama
 * seperti sebelumnya. Player dilepas saat langkah ini ditinggalkan.
 */
@Composable
private fun NatureVideoBackdrop(soundId: String?, clipVersion: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val clip = clipForNature(soundId)
    val (topTarget, bottomTarget) = natureColors(soundId)
    val top by animateColorAsState(topTarget, tween(420), label = "natureTop")
    val bottom by animateColorAsState(bottomTarget, tween(420), label = "natureBottom")
    var playerErrorFor by remember { mutableStateOf<String?>(null) }
    val currentClipId by rememberUpdatedState(clip?.id)
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f
        }
    }
    val textureView = remember { TextureView(context) }
    DisposableEffect(player, textureView) {
        attachNatureVideo(player, textureView) { playerErrorFor = currentClipId }
        onDispose {
            player.clearVideoTextureView(textureView)
            player.release()
        }
    }
    LaunchedEffect(clip?.id, clipVersion) {
        if (clip == null || !clip.isReady(context)) {
            player.stop()
            player.clearMediaItems()
            return@LaunchedEffect
        }
        playerErrorFor = null
        player.setMediaItem(MediaItem.fromUri(clip.uri(context)))
        player.volume = 0f
        player.prepare()
        player.play()
    }
    Box(modifier.background(Brush.verticalGradient(listOf(top, bottom)))) {
        if (clip != null && clip.isReady(context) && playerErrorFor != clip.id) {
            AndroidView(factory = { textureView }, modifier = Modifier.fillMaxSize())
        }
        // Scrim tipis atas-bawah supaya judul, ikon, dan tombol tetap terbaca
        // di atas video terang sekalipun; tengahnya dibiarkan jernih.
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.38f),
                    0.32f to Color.Transparent,
                    0.62f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.48f),
                ),
            ),
        )
    }
}

/** Tempel [player] ke [view] memenuhi layar seperti centre-crop; pola attachCropped QuranVideoScreen. */
private fun attachNatureVideo(player: ExoPlayer, view: TextureView, onError: () -> Unit) {
    player.setVideoTextureView(view)
    fun apply(size: VideoSize) {
        val vw = view.width.toFloat(); val vh = view.height.toFloat()
        if (size.width == 0 || size.height == 0 || vw == 0f || vh == 0f) return
        val videoAspect = size.width * size.pixelWidthHeightRatio / size.height
        val viewAspect = vw / vh
        val (sx, sy) = if (videoAspect > viewAspect) (videoAspect / viewAspect) to 1f else 1f to (viewAspect / videoAspect)
        view.setTransform(Matrix().apply { setScale(sx, sy, vw / 2f, vh / 2f) })
    }
    player.addListener(object : Player.Listener {
        override fun onVideoSizeChanged(videoSize: VideoSize) = apply(videoSize)
        override fun onPlayerError(error: androidx.media3.common.PlaybackException) = onError()
    })
    view.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> apply(player.videoSize) }
}

@Composable
private fun NatureStep(
    selectedId: String?,
    onPick: (String?) -> Unit,
    downloading: Boolean,
    downloadProgress: Float,
    downloadFailed: Boolean,
    onRetryDownload: () -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val naturePlaying by NatureSounds.playing.collectAsState()
    // Contoh bunyi berhenti saat meninggalkan langkah ini; pilihannya tetap tersimpan.
    DisposableEffect(Unit) { onDispose { NatureSounds.stop() } }

    // Tanpa kartu/kotak kaca: judul, ikon lingkaran, dan teks langsung di
    // atas video layar penuh (NatureVideoBackdrop di belakang layar ini).
    Column(
        Modifier.fillMaxSize().glassEntrance(0).padding(horizontal = 4.dp, vertical = 8.dp),
    ) {
        Text("Suara latar", color = Color.White, fontSize = 34.sp, lineHeight = 42.sp, fontWeight = FontWeight.Light, maxLines = 2)
        Text(
            "Teman murotal: hujan, ombak, dan suara alam lain. Ketuk ikon untuk mendengar contohnya, latarnya ikut berubah.",
            color = Color.White.copy(alpha = 0.92f), fontSize = 15.5.sp, lineHeight = 22.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.weight(1f))
        NatureSounds.ALL.chunked(4).forEach { rowSounds ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                rowSounds.forEach { sound ->
                    val on = sound.id == selectedId
                    Column(
                        Modifier.weight(1f).pressRow({
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when {
                                // Latar gagal diunduh: ketuk lagi ikon yang sama
                                // untuk mencoba unduh lagi, bukan mematikan suara.
                                on && downloadFailed -> onRetryDownload()
                                // Sudah dipilih tapi belum berbunyi (baru selesai
                                // diunduh): ketuk untuk memutar contohnya.
                                on && !naturePlaying && !downloading -> {
                                    val clip = clipForNature(sound.id)
                                    if (clip == null || clip.isReady(context)) {
                                        NatureSounds.play(context, sound)
                                    }
                                }
                                on -> {
                                    NatureSounds.stop()
                                    onPick(null)
                                }
                                else -> {
                                    // Aturan Riki: latar sedang diunduh jangan diputar.
                                    // Bila videonya belum ada, pilihan dicatat dan
                                    // unduhan jalan, tapi suara belum berbunyi;
                                    // ketuk lagi setelah selesai untuk mendengar.
                                    val clip = clipForNature(sound.id)
                                    if (clip == null || clip.isReady(context)) {
                                        NatureSounds.play(context, sound)
                                    } else {
                                        NatureSounds.stop()
                                    }
                                    onPick(sound.id)
                                }
                            }
                        }, corner = 20.dp).padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.size(62.dp).clip(CircleShape)
                                .background(if (on) Color.White else Color.White.copy(alpha = 0.16f))
                                .border(1.dp, Color.White.copy(alpha = if (on) 0.9f else 0.35f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                natureIcon(sound.id), sound.nameId,
                                tint = if (on) natureColors(sound.id).second else Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.height(7.dp))
                        Text(
                            sound.nameId, color = Color.White, fontSize = 12.sp, lineHeight = 15.sp,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center, maxLines = 2,
                            modifier = Modifier.heightIn(min = 30.dp).padding(horizontal = 2.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.weight(1f))
        val chosen = NatureSounds.ALL.firstOrNull { it.id == selectedId }
        Text(
            when {
                chosen != null && downloading ->
                    "Mengunduh latar ${chosen.nameId}… ${(downloadProgress * 100).toInt().coerceIn(0, 100)}%. Belum diputar; ketuk lagi ikonnya setelah selesai."
                chosen != null && downloadFailed ->
                    "Latar ${chosen.nameId} belum bisa diunduh. Periksa internet, lalu ketuk lagi ikonnya untuk mencoba lagi."
                chosen != null -> "Pilihan Anda: ${chosen.nameId}. Akan berbunyi bersama murotal."
                else -> "Belum ada suara latar yang dipilih."
            },
            color = Color.White.copy(alpha = 0.94f), fontSize = 14.5.sp, lineHeight = 20.sp,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
        )
        if (chosen != null) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "Tanpa suara latar",
                    color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            NatureSounds.stop()
                            onPick(null)
                        }
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                )
            }
        } else {
            Spacer(Modifier.height(44.dp))
        }
    }
}

// ---- 6. Target dengar harian ------------------------------------------------------------------------

@Composable
private fun GoalStep(minutes: Int, onChange: (Int) -> Unit) {
    val sky = LocalSky.current
    Column(Modifier.fillMaxSize()) {
        Header(
            "Target dengar harian",
            "Sedikit tapi setiap hari lebih baik daripada banyak tapi jarang.",
            compact = true,
        )
        Column(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StepperButton(Icons.Default.Remove, "Kurangi target", enabled = minutes > 1) {
                    onChange(minutes - 1)
                }
                Column(
                    Modifier.width(168.dp).padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "%02d:00".format(minutes),
                        color = sky.ink, fontSize = 56.sp, lineHeight = 64.sp,
                        fontWeight = FontWeight.Light, maxLines = 1, softWrap = false,
                    )
                    Text("menit setiap hari", color = sky.inkSoft, fontSize = 15.sp, maxLines = 1)
                }
                StepperButton(Icons.Default.Add, "Tambah target", enabled = minutes < 120) {
                    onChange(minutes + 1)
                }
            }
            Spacer(Modifier.height(30.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15, 30).forEach { preset ->
                    val on = minutes == preset
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(50))
                            .background(if (on) Color.White else sky.ink.copy(alpha = 0.10f))
                            .border(1.dp, if (on) Color.White else sky.ink.copy(alpha = 0.22f), RoundedCornerShape(50))
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onChange(preset) }
                            .padding(horizontal = 6.dp, vertical = 11.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "$preset menit",
                            color = if (on) sky.onWhite else sky.ink,
                            fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false,
                        )
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
            Text(
                "Target ini yang tampil di kartu Wawasan Beranda. Bisa diubah kapan saja di Pengaturan.",
                color = sky.inkSoft, fontSize = 14.5.sp, lineHeight = 21.sp,
                textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
    }
}

@Composable
private fun StepperButton(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    val sky = LocalSky.current
    Box(
        Modifier.size(60.dp).clip(CircleShape)
            .background(sky.ink.copy(alpha = if (enabled) 0.12f else 0.05f))
            .border(1.dp, sky.ink.copy(alpha = if (enabled) 0.22f else 0.10f), CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() }, indication = null,
                enabled = enabled, onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, tint = sky.ink.copy(alpha = if (enabled) 1f else 0.35f), modifier = Modifier.size(28.dp))
    }
}

// ---- 7. Pengingat konsistensi ------------------------------------------------------------------------

@Composable
private fun ConsistencyStep(on: Boolean, goalMinutes: Int, onChange: (Boolean) -> Unit) {
    val sky = LocalSky.current
    Column(Modifier.fillMaxSize()) {
        Header(
            "Pengingat konsistensi",
            "Pengingat lembut supaya target dengar $goalMinutes menit tidak terlewat.",
            compact = true,
        )
        Column(
            Modifier.fillMaxWidth().glassEntrance(0).clip(RoundedCornerShape(24.dp))
                .background(sky.ink.copy(alpha = 0.07f))
                .border(1.dp, sky.ink.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(52.dp).clip(CircleShape).background(sky.ink.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Notifications, null, tint = sky.ink, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Ingatkan saya setiap hari", color = sky.ink, fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold, lineHeight = 24.sp, maxLines = 2,
                    )
                    Text(
                        "Satu pengingat saja, tidak berisik.",
                        color = sky.inkSoft, fontSize = 14.sp, lineHeight = 20.sp, maxLines = 2,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            GlassSegmented(
                options = listOf("off" to "Mati", "on" to "Nyala"),
                selectedKey = if (on) "on" else "off",
                onSelect = { onChange(it == "on") },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "Pilihan Anda disimpan sekarang. Pengingat dengar harian belum aktif di versi ini, " +
                "jadi belum ada notifikasi baru yang dijadwalkan. Pengingat Al-Kahf hari Jumat " +
                "sudah ada tersendiri, dan pilihan ini nanti bisa diubah di Pengaturan.",
            color = sky.inkSoft, fontSize = 14.5.sp, lineHeight = 21.sp,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
        Spacer(Modifier.weight(1f))
        Text(
            "Boleh dilewati — ketuk Lewati dulu di bawah.",
            color = sky.inkSoft, fontSize = 14.sp,
            modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 12.dp),
        )
    }
}

// ---- 8. Izin baterai (terakhir) -----------------------------------------------------------------------

@Composable
private fun BatteryStep(location: LocationPreset?, favCount: Int, goalMinutes: Int) {
    val sky = LocalSky.current
    val context = LocalContext.current
    val prefs = remember(context) { onboardingPrefs(context) }
    // Sudah diizinkan = permintaan tidak ditampilkan lagi, tinggal ringkasan
    // dan tombol Mulai. Status dibaca ulang saat masuk langkah dan saat
    // kembali dari pengaturan sistem.
    var done by remember { mutableStateOf(batteryUnrestricted(context)) }
    // Cukup diminta sekali selama onboarding (tandanya disimpan), dan
    // launcher tidak dipicu dua kali oleh klik ganda.
    var askedBattery by remember { mutableStateOf(prefs.getBoolean("onboarding_battery_asked", false)) }
    var askingBattery by remember { mutableStateOf(false) }
    val askBattery = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        askingBattery = false
        done = batteryUnrestricted(context)
        askedBattery = true
        prefs.edit().putBoolean("onboarding_battery_asked", true).apply()
    }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                done = batteryUnrestricted(context)
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    fun launchBatteryRequest() {
        if (done || askedBattery || askingBattery) return
        if (batteryUnrestricted(context)) { done = true; return }
        askingBattery = true
        runCatching {
            askBattery.launch(
                Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:${context.packageName}"),
                ),
            )
        }.onFailure {
            runCatching {
                askBattery.launch(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }.onFailure { askingBattery = false }
        }
    }
    Column(Modifier.fillMaxSize()) {
        Header(
            "Satu langkah terakhir",
            "HP Anda menghemat baterai dengan mematikan aplikasi yang lama tidak dibuka. " +
                "Kalau Hafizh Hub ikut dimatikan, azan bisa tidak berbunyi. Ini hanya semenit, dan cukup sekali saja.",
            compact = true,
        )
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(
                Modifier.fillMaxWidth().glassEntrance(0).clip(RoundedCornerShape(24.dp))
                    .background(sky.ink.copy(alpha = 0.07f))
                    .border(1.dp, sky.ink.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .padding(20.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Jangan batasi baterai Hafizh Hub",
                        color = sky.ink, fontSize = 18.sp, lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 2,
                    )
                    if (done) Icon(Icons.Default.Check, "Sudah diizinkan", tint = sky.ink, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        done -> "Sudah diizinkan. Azan dan murotal aman."
                        askedBattery -> "Belum diizinkan. Tidak ditanya lagi di sini; bisa diatur nanti di Pengaturan."
                        else -> "HP akan bertanya. Pilih Izinkan."
                    },
                    color = sky.inkSoft, fontSize = 15.sp, lineHeight = 21.sp,
                )
                if (!done && !askedBattery) {
                    Spacer(Modifier.height(16.dp))
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 54.dp).clip(RoundedCornerShape(27.dp))
                            .background(Color.White)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                launchBatteryRequest()
                            }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "Izinkan sekarang", color = sky.onWhite, fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "Boleh dilewati: ketuk Mulai pakai Hafizh Hub di bawah. Bisa diatur nanti di Pengaturan.",
                color = sky.inkSoft, fontSize = 14.5.sp, lineHeight = 21.sp,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
            Spacer(Modifier.height(22.dp))
            GlassDivider()
            SummaryRow("Kota", location?.name ?: "Jakarta, Indonesia")
            SummaryRow("Qari favorit", if (favCount == 0) "Belum dipilih" else "$favCount qari")
            SummaryRow("Target dengar", "$goalMinutes menit setiap hari")
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    val sky = LocalSky.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = sky.inkSoft, fontSize = 14.sp, modifier = Modifier.width(118.dp), maxLines = 1)
        Text(
            value, color = sky.ink, fontSize = 16.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
    }
}

// ---- bersama -------------------------------------------------------------------------------------------

@Composable
private fun Header(title: String, sub: String, compact: Boolean = false) {
    val open = LocalOpenSky.current
    Column(
        Modifier.fillMaxWidth().heightIn(min = if (compact) 138.dp else 196.dp)
            .padding(horizontal = 4.dp).padding(top = 14.dp, bottom = 16.dp),
    ) {
        Text(
            title, color = open.ink, fontSize = cappedSp(38f, 1.1f), lineHeight = cappedSp(48f, 1.1f),
            fontWeight = FontWeight.Light, maxLines = 2,
        )
        Text(
            sub, color = open.ink, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Light,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun QuietAction(label: String, onClick: () -> Unit) {
    Box(
        Modifier.heightIn(min = 46.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = LocalSky.current.ink, fontSize = 16.sp, maxLines = 1) }
}

@Composable
private fun BigButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    val sky = LocalSky.current
    Box(
        Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(29.dp))
            .background(sky.ink.copy(alpha = if (enabled) 1f else 0.3f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label, color = dialogPanelColor(), fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 18.dp),
        )
    }
}
