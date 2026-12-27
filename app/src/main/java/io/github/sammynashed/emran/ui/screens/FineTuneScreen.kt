package io.github.sammynashed.emran.ui.screens

import androidx.compose.material.icons.outlined.NoFood
import io.github.sammynashed.emran.ui.design.GlassDialog

import android.content.Intent
import android.net.Uri
import io.github.sammynashed.emran.BuildConfig
import io.github.sammynashed.emran.data.update.UpdateChecker
import kotlinx.coroutines.launch

import android.widget.Toast
import androidx.activity.compose.BackHandler

import androidx.compose.animation.*
import androidx.compose.foundation.background

import io.github.sammynashed.emran.service.rememberNotificationHealth

import androidx.compose.foundation.layout.*

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.automirrored.outlined.MenuBook

import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.Alignment
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

import io.github.sammynashed.emran.data.LocationPresets
import io.github.sammynashed.emran.data.PrayerTimeCalculator
import io.github.sammynashed.emran.ui.localization.LocalAppLanguage
import io.github.sammynashed.emran.ui.design.GlassDivider
import io.github.sammynashed.emran.ui.design.ChoiceDialog
import io.github.sammynashed.emran.ui.design.GlassGroup
import io.github.sammynashed.emran.ui.design.RichRow
import io.github.sammynashed.emran.ui.design.GlassSectionLabel
import io.github.sammynashed.emran.ui.design.GlassSegmented
import io.github.sammynashed.emran.ui.design.GlassTile
import androidx.compose.animation.core.tween
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.pressRow
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.CalendarMonth
import io.github.sammynashed.emran.ui.design.SettingsRow
import io.github.sammynashed.emran.ui.design.Space
import io.github.sammynashed.emran.ui.design.glassEntrance

import io.github.sammynashed.emran.ui.viewmodel.PrayerViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.net.URLEncoder

@Composable
fun FineTuneScreen(
    viewModel: PrayerViewModel,
    modifier: Modifier = Modifier,
    onOpenAcknowledgements: () -> Unit = {},
    onOpenAdhanBehavior: () -> Unit = {},
    onOpenCalculation: () -> Unit = {},
    onOpenReliableAlerts: () -> Unit = {},
    onOpenFloatingDhikr: () -> Unit = {},
    onOpenStorage: () -> Unit = {},
    onOpenPrayerStatus: () -> Unit = {},
    onBackToToday: () -> Unit = {},
    onOpenHadith: () -> Unit = {},
    onOpenAdhkar: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenKisahNabi: () -> Unit = {},
    onOpenPlaylists: () -> Unit = {},
    // Mode Sederhana essentials, wired by MainActivity to the tabs/player/prayer times.
    onOpenQuran: () -> Unit = {},
    onOpenListen: () -> Unit = {},
    onOpenPrayerTimes: () -> Unit = {},
) {
    val lang = LocalAppLanguage.current
    // Tentang luar adalah data Hafizh Hub (Riki Nurjaman); kredit Emran hanya di Sumber terbuka.
    fun tr(id: String, en: String, arText: String): String = when (lang) {
        "ar" -> arText
        "en" -> en
        else -> id
    }
    // Build beta tidak menampilkan nomor versi warisan Emran sebagai identitasnya.
    val shownVersion = if (BuildConfig.DEBUG) tr("beta", "beta", "تجريبي") else "v${BuildConfig.VERSION_NAME}"
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val offsets by viewModel.offsets.collectAsState()
    val activeLocationName by viewModel.locationName.collectAsState()
    val activeLat by viewModel.latitude.collectAsState()
    val activeLon by viewModel.longitude.collectAsState()
    val activeZoneId by viewModel.zoneId.collectAsState()
    val activeMethod by viewModel.calculationMethod.collectAsState()
    val activeSchool by viewModel.asrSchool.collectAsState()
    val activeHighLatRule by viewModel.highLatitudeRule.collectAsState()
    val currentAdhanFromFlow by viewModel.defaultAdhanSound.collectAsState()
    val health = rememberNotificationHealth()

    // Dialog triggering states
    
    // Immersive dialog states
    var showAboutMenu by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var showAboutEmranDialog by remember { mutableStateOf(false) }
    var showAboutDeveloperDialog by remember { mutableStateOf(false) }
    var showOpenSourceDialog by remember { mutableStateOf(false) }
    var showPrivacyFirstDialog by remember { mutableStateOf(false) }
    var showVersionDialog by remember { mutableStateOf(false) }
    // Update check: null = never asked this visit; a tap runs it once and shows the answer.
    var updateChecking by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateChecker.Result?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showUpdateUnreachable by remember { mutableStateOf(false) }
    val updateScope = rememberCoroutineScope()
    var showUpdateChoice by remember { mutableStateOf(false) }

    val formatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    var reminderDialogFor by remember { mutableStateOf<io.github.sammynashed.emran.service.AdhkarReminders.Kind?>(null) }
    var reminderVersion by remember { mutableStateOf(0) }
    // Which card's page is open inside Settings (null = the hub).
    var settingsPage by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    val askedPage = SettingsDebug.page
    LaunchedEffect(askedPage) { if (askedPage != null) { settingsPage = askedPage.takeIf { it != "hub" }; SettingsDebug.page = null } }

    BackHandler(enabled = true) {
        if (reminderDialogFor != null) {
            reminderDialogFor = null
        } else if (showAboutEmranDialog) {
            showAboutEmranDialog = false
        } else if (showAboutDeveloperDialog) {
            showAboutDeveloperDialog = false
        } else if (showOpenSourceDialog) {
            showOpenSourceDialog = false
        } else if (showPrivacyFirstDialog) {
            showPrivacyFirstDialog = false
        } else if (showUpdateChoice) {
            showUpdateChoice = false
        } else if (showUpdateDialog) {
            showUpdateDialog = false
        } else if (showUpdateUnreachable) {
            showUpdateUnreachable = false
        } else if (showVersionDialog) {
            showVersionDialog = false
        } else if (showAboutMenu) {
            showAboutMenu = false
        } else if (settingsPage == "support") {
            settingsPage = "help"
        } else if (settingsPage != null) {
            settingsPage = null
        } else {
            onBackToToday()
        }
    }

    // Satu tema Hafizh Hub (langit hidup LocalSky): tidak ada pemilih tema/preset di sini.

    // The page: everything that matters is on one screen, nothing to hunt for. Frequent things
    // (the adhan, the language) are one tap or fewer; the rest sit in four short groups.
    val sky = LocalSky.current
    val ar = lang == "ar"
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Settings is a hub that never scrolls: a fixed grid of cards, each showing where it stands.
        // New features go INSIDE a card's page, never as new rows here, so this screen always fits.
        // (Room for 8 cards; the grid shrinks its cards rather than ever scrolling.)
        val adhanLabel = when (currentAdhanFromFlow) {
            "AL_AQSA" -> if (ar) "المسجد الأقصى" else "Al-Aqsa"
            "MAKKAH" -> if (ar) "مكة المكرمة" else "Makkah"
            "MADINAH" -> if (ar) "المدينة المنورة" else "Madinah"
            "default" -> if (ar) "صوت النظام" else "System sound"
            "ahmad_alnafees" -> if (ar) "أحمد النفيس" else "Ahmad Alnafys"
            "mishary_alafasy" -> if (ar) "مشاري العفاسي" else "Mishary Alafasy"
            "saad_alghamdi" -> if (ar) "سعد الغامدي" else "Saad Alghamdy"
            else -> adhanDisplayName(currentAdhanFromFlow, ar)
        }
        val rKinds = io.github.sammynashed.emran.service.AdhkarReminders.Kind.values()
        val fd = io.github.sammynashed.emran.service.FloatingDhikr
        val remindersOn = reminderVersion.let { rKinds.count { io.github.sammynashed.emran.service.AdhkarReminders.isOn(context, it) } } +
            (if (fd.isOn(context)) 1 else 0)
        val updateValue = when {
            updateResult is UpdateChecker.Result.Available -> tr("Baru!", "New!", "جديد!")
            updateResult is UpdateChecker.Result.UpToDate -> tr("Terbaru", "Up to date", "محدّث")
            updateResult is UpdateChecker.Result.Offline -> tr("Tidak ada koneksi", "Offline", "لا اتصال")
            updateResult is UpdateChecker.Result.Failed -> tr("Gagal memeriksa", "Failed", "تعذّر")
            else -> null
        }
        val waMessage = { text: String ->
            try {
                val url = io.github.sammynashed.emran.data.SupportContact.whatsappUrl(text)
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: Exception) {
                Toast.makeText(context, if (ar) "فشل فتح واتساب" else "Failed to open WhatsApp", Toast.LENGTH_SHORT).show()
            }
        }

        AnimatedContent(
            targetState = settingsPage,
            transitionSpec = {
                val inward = targetState != null
                val dir = (if (inward) 1 else -1) * (if (ar) -1 else 1)
                (slideInHorizontally(tween(320)) { w -> dir * w / 5 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(320)) { w -> -dir * w / 8 } + fadeOut(tween(180)))
            },
            label = "settingsPage",
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            when (page) {
                // Three places to go, written across the sky like the prayer on Today, and the settings in four plain
                // lines on the ground. Rule: a new setting goes INSIDE one of the four, never as a new line here.
                null -> androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
                    val open = io.github.sammynashed.emran.ui.design.LocalOpenSky.current
                    val full = this.maxHeight
                    val tall = full > 560.dp
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Space.screen).padding(bottom = 100.dp)) {
                        Row(Modifier.fillMaxWidth().padding(top = Space.sm), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                tr("Lainnya", "More", "المزيد"), color = open.ink,
                                fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                            )
                        }
                        // Mode Sederhana (stage 7): only the essentials stand on the sky, in big
                        // words; the advanced lines below hide, except App (where the toggle
                        // also lives) and the toggle line itself, so it can always be undone.
                        val simple = io.github.sammynashed.emran.data.SimpleMode.on
                        Column(Modifier.heightIn(min = if (tall && !simple) full * 0.60f else 0.dp).padding(top = if (tall) 40.dp else 0.dp)) {
                            val bigLines = if (simple) listOf(
                                (if (ar) "القرآن" else "Quran") to onOpenQuran,
                                (if (ar) "الاستماع" else "Listen to recitation") to onOpenListen,
                                (if (ar) "قوائم التشغيل" else "Playlists") to onOpenPlaylists,
                                (if (ar) "قصص الأنبياء" else "Prophet stories") to onOpenKisahNabi,
                                (if (ar) "الأذكار" else "Adhkar") to onOpenAdhkar,
                                (if (ar) "مواقيت الصلاة" else "Prayer times") to onOpenPrayerTimes,
                            ) else listOf(
                                (if (ar) "الأحاديث" else "Hadith") to onOpenHadith,
                                (if (ar) "الأذكار" else "Adhkar") to onOpenAdhkar,
                                // Kisah Nabi (stage 6): the 25 prophets in simple Indonesian, read aloud on request.
                                (if (ar) "قصص الأنبياء" else "Prophet stories") to onOpenKisahNabi,
                                (if (ar) "قوائم التشغيل" else "Playlists") to onOpenPlaylists,
                                (if (ar) "التقويم" else "Calendar") to onOpenCalendar,
                            )
                            bigLines.forEach { (name, go) ->
                                Text(
                                    name, color = open.ink, fontSize = cappedSp(40f, 1.15f), lineHeight = cappedSp(if (ar) 60f else 52f, 1.15f),
                                    fontWeight = FontWeight.Light, maxLines = 1,
                                    modifier = Modifier.fillMaxWidth().pressRow(go).padding(horizontal = 4.dp, vertical = if (ar) 4.dp else if (simple) 14.dp else 8.dp),
                                )
                            }
                        }
                        if (!simple) {
                            HubLine(
                                if (ar) "الأذان والتذكيرات" else "Adhan and reminders",
                                note = if (health.allGood) null else (if (ar) "يحتاج انتباهك" else "Needs attention"), warn = !health.allGood,
                            ) { settingsPage = "reminders" }
                            GlassDivider()
                            HubLine(if (ar) "المواقيت" else "Prayer times", note = LocationPresets.getLocalizedName(activeLocationName, lang), onClick = onOpenCalculation)
                            GlassDivider()
                        }
                        HubLine(if (ar) "التطبيق" else "App") { settingsPage = "app" }
                        GlassDivider()
                        // The Mode Sederhana toggle, right here in Lainnya as well as in Settings.
                        HubLine(
                            if (ar) "الوضع البسيط" else "Simple mode",
                            note = if (simple) (if (ar) "مفعّل" else "On") else (if (ar) "متوقف" else "Off"),
                        ) { io.github.sammynashed.emran.data.SimpleMode.set(context, !simple) }
                        if (!simple) {
                            GlassDivider()
                            val fresh = updateResult is UpdateChecker.Result.Available
                            HubLine(
                                tr("Bantuan & tentang", "Help and about", "المساعدة وحول"),
                                note = if (fresh) tr("Pembaruan baru", "Update", "تحديث جديد") else null, warn = fresh,
                            ) { settingsPage = "help" }
                        }
                    }
                }

                "reminders" -> SettingsSubPage(
                    title = if (ar) "الأذان والتذكيرات" else "Adhan and reminders",
                    subtitle = null,
                    onBack = { settingsPage = null },
                ) {
                    GlassGroup {
                        SettingsRow(
                            minHeight = 50.dp,
                            icon = Icons.Outlined.Notifications,
                            title = if (ar) "الأذان" else "Adhan",
                            value = adhanLabel,
                            onClick = onOpenAdhanBehavior,
                        )
                        GlassDivider()
                        SettingsRow(
                            minHeight = 50.dp,
                            icon = Icons.Outlined.Schedule,
                            title = if (ar) "المواقيت في الإشعارات" else "Prayer times in notifications",
                            value = if (io.github.sammynashed.emran.service.PrayerStatus.isOn(context)) (if (ar) "مفعّل" else "On") else (if (ar) "متوقف" else "Off"),
                            onClick = onOpenPrayerStatus,
                        )
                        GlassDivider()
                        SettingsRow(
                            minHeight = 50.dp,
                            icon = Icons.Outlined.Alarm,
                            title = if (ar) "وصول التنبيه" else "Reliable alerts",
                            onClick = onOpenReliableAlerts,
                            trailing = {
                                val ok = health.allGood
                                Box(Modifier.size(8.dp).background(if (ok) Color(0xFF5BD58A) else Color(0xFFFFB74D), CircleShape))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (ok) (if (ar) "جاهز" else "All set") else (if (ar) "يحتاج انتباهك" else "Needs attention"),
                                    color = sky.inkSoft, fontSize = 14.sp,
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = sky.inkSoft, modifier = Modifier.size(22.dp))
                            },
                        )
                    }
                    Spacer(Modifier.height(Space.md))
                    GlassGroup {
                        rKinds.forEachIndexed { i, kind ->
                            if (i > 0) GlassDivider()
                            val on = reminderVersion.let { io.github.sammynashed.emran.service.AdhkarReminders.isOn(context, kind) }
                            val minute = reminderVersion.let { io.github.sammynashed.emran.service.AdhkarReminders.minute(context, kind) }
                            val t = io.github.sammynashed.emran.data.TimeFormat.full(java.time.LocalTime.of(minute / 60, minute % 60), ar)
                            SettingsRow(
                                icon = when (kind) {
                                    io.github.sammynashed.emran.service.AdhkarReminders.Kind.MORNING -> Icons.Outlined.WbSunny
                                    io.github.sammynashed.emran.service.AdhkarReminders.Kind.EVENING -> Icons.Outlined.NightsStay
                                    io.github.sammynashed.emran.service.AdhkarReminders.Kind.KAHF -> Icons.AutoMirrored.Outlined.MenuBook
                                    io.github.sammynashed.emran.service.AdhkarReminders.Kind.FAST -> Icons.Outlined.NoFood
                                },
                                minHeight = 50.dp,
                                title = kind.title(ar),
                                value = if (!on) (if (ar) "متوقف" else "Off") else if (kind.fridayOnly) (if (ar) "الجمعة $t" else "Fri $t") else t,
                                onClick = { reminderDialogFor = kind },
                            )
                        }
                    }
                    Spacer(Modifier.height(Space.md))
                    GlassGroup {
                        SettingsRow(
                            icon = Icons.Default.Layers,
                            minHeight = 50.dp,
                            title = if (ar) "الذكر العائم" else "Floating dhikr",
                            value = if (!fd.isOn(context)) (if (ar) "متوقف" else "Off") else when (fd.everyMinutes(context)) {
                                15 -> if (ar) "كل ربع ساعة" else "Every 15 min"
                                30 -> if (ar) "كل نصف ساعة" else "Every 30 min"
                                60 -> if (ar) "كل ساعة" else "Every hour"
                                120 -> if (ar) "كل ساعتين" else "Every 2 hours"
                                else -> if (ar) "كل ٣ ساعات" else "Every 3 hours"
                            },
                            onClick = onOpenFloatingDhikr,
                        )
                    }
                }

                "app" -> SettingsSubPage(
                    title = if (ar) "التطبيق" else "App",
                    subtitle = if (ar) "اللغة والوقت والخلفية والتخزين" else "Language, clock, background and storage",
                    onBack = { settingsPage = null },
                ) {
                    GlassGroup {
                        SettingsRow(
                            icon = Icons.Default.Language,
                            minHeight = 50.dp,
                            title = if (ar) "اللغة" else "Language",
                            onClick = null,
                            trailing = {
                                GlassSegmented(
                                    options = listOf("id" to "Indonesia", "en" to "English", "ar" to "العربية"),
                                    selectedKey = lang,
                                    onSelect = { viewModel.setCurrentLanguage(it) },
                                    modifier = Modifier.width(segW(246)),
                                )
                            },
                        )
                        GlassDivider()
                        // Mode Sederhana (stage 7): bigger type, bigger targets, essentials only.
                        SettingsRow(
                            icon = Icons.Outlined.Lightbulb,
                            minHeight = 50.dp,
                            title = if (ar) "الوضع البسيط" else "Simple mode",
                            onClick = null,
                            trailing = {
                                val simple = io.github.sammynashed.emran.data.SimpleMode.on
                                GlassSegmented(
                                    options = listOf("off" to (if (ar) "متوقف" else "Off"), "on" to (if (ar) "مفعّل" else "On"))
                                        .let { if (ar) it.reversed() else it },
                                    selectedKey = if (simple) "on" else "off",
                                    onSelect = { io.github.sammynashed.emran.data.SimpleMode.set(context, it == "on") },
                                    modifier = Modifier.width(segW(150)),
                                )
                            },
                        )
                        GlassDivider()
                        SettingsRow(
                            icon = Icons.Outlined.Schedule,
                            minHeight = 50.dp,
                            title = if (ar) "صيغة الوقت" else "Clock",
                            onClick = null,
                            trailing = {
                                GlassSegmented(
                                    options = listOf("12" to "12", "24" to "24"),
                                    selectedKey = if (io.github.sammynashed.emran.data.TimeFormat.use24) "24" else "12",
                                    onSelect = {
                                        io.github.sammynashed.emran.data.TimeFormat.set(context, it == "24")
                                        updateScope.launch { runCatching { io.github.sammynashed.emran.glance.WidgetUpdater.updateAllWidgets(context.applicationContext) } }
                                    },
                                    modifier = Modifier.width(segW(132)),
                                )
                            },
                        )
                        GlassDivider()
                        SettingsRow(
                            icon = Icons.Outlined.WbTwilight,
                            minHeight = 50.dp,
                            title = if (ar) "الخلفية" else "Background",
                            onClick = null,
                            trailing = {
                                GlassSegmented(
                                    // The control lays out left to right; in Arabic the first choice belongs on the right.
                                    options = listOf("live" to (if (ar) "حيّة" else "Live"), "calm" to (if (ar) "هادئة" else "Calm"))
                                        .let { if (ar) it.reversed() else it },
                                    selectedKey = if (io.github.sammynashed.emran.ui.design.SkySettings.calm) "calm" else "live",
                                    onSelect = { io.github.sammynashed.emran.ui.design.SkySettings.set(context, it == "calm") },
                                    modifier = Modifier.width(segW(if (ar) 172 else 150)),
                                )
                            },
                        )
                        GlassDivider()
                        // Local moon sighting can be a day off Umm al-Qura: everything Hijri in the app follows this.
                        SettingsRow(
                            icon = Icons.Outlined.NightsStay,
                            minHeight = 50.dp,
                            title = if (ar) "التاريخ الهجري" else "Hijri date",
                            onClick = null,
                            trailing = {
                                var adj by remember { mutableStateOf(io.github.sammynashed.emran.data.HijriAdjust.days) }
                                GlassSegmented(
                                    options = listOf("-1" to (if (ar) "−١" else "−1"), "0" to (if (ar) "٠" else "0"), "1" to (if (ar) "+١" else "+1"))
                                        .let { if (ar) it.reversed() else it },
                                    selectedKey = adj.toString(),
                                    onSelect = {
                                        adj = it.toInt()
                                        io.github.sammynashed.emran.data.HijriAdjust.set(context, adj)
                                        io.github.sammynashed.emran.service.AdhkarReminders.scheduleAll(context)
                                        updateScope.launch { runCatching { io.github.sammynashed.emran.glance.WidgetUpdater.updateAllWidgets(context.applicationContext) } }
                                    },
                                    modifier = Modifier.width(segW(150)),
                                )
                            },
                        )
                        GlassDivider()
                        SettingsRow(
                            icon = androidx.compose.material.icons.Icons.Default.Storage,
                            minHeight = 50.dp,
                            title = if (ar) "التخزين والتنزيلات" else "Storage & downloads",
                            onClick = onOpenStorage,
                        )
                    }
                }

                "support" -> SettingsSubPage(
                    title = tr("Dukung Hafizh Hub", "Support Hafizh Hub", "ادعم Hafizh Hub"),
                    subtitle = tr("Gratis, tanpa iklan", "Free, no ads", "مجاني وبلا إعلانات"),
                    onBack = { settingsPage = "help" },
                ) { SupportPageContent() }

                else -> SettingsSubPage(
                    title = tr("Bantuan & tentang", "Help & about", "المساعدة وحول"),
                    subtitle = tr(
                        "Hubungi kami, perbarui aplikasi, dan kenali Hafizh Hub",
                        "Reach us, update the app, and meet Hafizh Hub",
                        "راسلنا، حدّث التطبيق، وتعرّف على Hafizh Hub",
                    ),
                    onBack = { settingsPage = null },
                ) {
                    GlassGroup {
                        // Only builds that carry a contact number can send these.
                        if (io.github.sammynashed.emran.data.SupportContact.available) {
                            SettingsRow(
                                icon = Icons.Outlined.BugReport, minHeight = 50.dp,
                                title = tr("Laporkan masalah", "Report a problem", "أبلغ عن مشكلة"),
                                onClick = { waMessage(tr("Assalamu'alaikum, saya menemukan masalah di Hafizh Hub: ", "Assalamu Alaikum, I found an issue in Hafizh Hub: ", "السلام عليكم، واجهتني مشكلة في تطبيق Hafizh Hub: ")) },
                            )
                            GlassDivider()
                            SettingsRow(
                                icon = Icons.Outlined.Lightbulb, minHeight = 50.dp,
                                title = tr("Usulkan fitur", "Suggest a feature", "اقترح ميزة"),
                                onClick = { waMessage(tr("Assalamu'alaikum, saya ingin mengusulkan fitur untuk Hafizh Hub: ", "Assalamu Alaikum, I would like to suggest a feature for Hafizh Hub: ", "السلام عليكم، أود اقتراح ميزة لتطبيق Hafizh Hub: ")) },
                            )
                            GlassDivider()
                        }
                        // Beta/debug dan build self-update memeriksa rilis GitHub Hafizh Hub
                        // (termasuk pre-release beta, bukan rilis resmi). Rilis F-Droid
                        // diperbarui F-Droid sendiri, jadi baris ini tidak tampil di sana.
                        if (BuildConfig.SELF_UPDATE || BuildConfig.DEBUG) {
                            SettingsRow(
                                icon = Icons.Outlined.SystemUpdate, minHeight = 50.dp,
                                title = tr("Pembaruan aplikasi", "App update", "تحديث التطبيق"),
                                value = if (updateChecking) tr("Memeriksa…", "Checking…", "تحقق…") else updateValue,
                                onClick = { showUpdateChoice = true },
                            )
                            GlassDivider()
                        }
                        SettingsRow(
                            icon = androidx.compose.material.icons.Icons.Outlined.FavoriteBorder, minHeight = 50.dp,
                            title = tr("Dukung Hafizh Hub", "Support Hafizh Hub", "ادعم Hafizh Hub"),
                            onClick = { settingsPage = "support" },
                        )
                        GlassDivider()
                        SettingsRow(
                            icon = Icons.Outlined.Info, minHeight = 50.dp,
                            title = tr("Tentang Hafizh Hub", "About Hafizh Hub", "حول Hafizh Hub"),
                            onClick = { showAboutMenu = true },
                        )
                    }
                }
            }
        }

    // ==========================================
    // ============ DIALOGS & OVERLAYS ==========
    // ==========================================

    // About: a hero (mark, name, version) and then rows that each say what they open.
    if (showAboutMenu) {
        GlassDialog(
            onDismiss = { showAboutMenu = false },
            title = tr("Tentang Hafizh Hub", "About Hafizh Hub", "حول Hafizh Hub"),
            dismissLabel = tr("Tutup", "Close", "إغلاق"),
        ) {
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                io.github.sammynashed.emran.ui.design.EmranMark(56.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("Hafizh Hub", color = sky.ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(10.dp))
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).background(sky.ink.copy(alpha = 0.10f)).padding(horizontal = 10.dp, vertical = 3.dp),
                        ) { Text(shownVersion, color = sky.ink, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                    }
                    Text(
                        tr("oleh Riki Nurjaman", "by Riki Nurjaman", "بقلم Riki Nurjaman"),
                        color = sky.inkSoft, fontSize = 13.5.sp,
                    )
                }
            }
            Column(
                Modifier.fillMaxWidth(),
            ) {
                data class Item(val icon: androidx.compose.ui.graphics.vector.ImageVector, val title: String, val sub: String, val open: () -> Unit)
                listOf(
                    Item(Icons.Default.Info, tr("Tentang aplikasi", "About the app", "عن التطبيق"),
                        tr("Apa itu Hafizh Hub dan isinya", "What Hafizh Hub is and what it does", "ما هو Hafizh Hub وما فيه")) { showAboutEmranDialog = true },
                    // Pembaruan tampil di Tentang luar: cek rilis GitHub (beta ikut),
                    // lalu unduh + pasang langsung dari dialog pembaruan.
                    Item(Icons.Outlined.SystemUpdate, tr("Pembaruan aplikasi", "App update", "تحديث التطبيق"),
                        when {
                            updateChecking -> tr("Memeriksa…", "Checking…", "تحقق…")
                            updateValue != null -> updateValue!!
                            BuildConfig.DEBUG -> tr("Beta dari GitHub, bukan rilis resmi", "Beta from GitHub, not an official release", "تجريبي من GitHub، ليس إصدارًا رسميًا")
                            else -> tr("Periksa rilis terbaru di GitHub", "Check the newest GitHub release", "تحقق من أحدث إصدار على GitHub")
                        }) { showAboutMenu = false; showUpdateChoice = true },
                    Item(Icons.Default.FavoriteBorder, tr("Terima kasih untuk penguji", "Thanks to our testers", "شكرًا للمختبرين"),
                        tr("Penguji awal kami dan kata mereka", "Our early testers and what they said", "مختبرونا الأوائل وآراؤهم")) { onOpenAcknowledgements() },
                    Item(Icons.Default.Person, tr("Pengembang", "Developer", "المطوّر"),
                        tr("Riki Nurjaman", "Riki Nurjaman", "Riki Nurjaman")) { showAboutDeveloperDialog = true },
                    Item(Icons.Default.Code, tr("Sumber terbuka", "Open source", "مفتوح المصدر"),
                        tr("Lisensi, pustaka, dan huruf", "Licence, libraries and fonts", "الرخصة والمكتبات والخطوط")) { showOpenSourceDialog = true },
                    Item(Icons.Default.Security, tr("Privasi", "Privacy", "الخصوصية"),
                        tr("Tanpa pelacakan, tanpa akun, bisa offline", "No tracking, no account, offline", "لا تتبّع، ولا حساب، ودون إنترنت")) { showPrivacyFirstDialog = true },
                    Item(Icons.Default.PhoneAndroid, tr("Versi", "Version", "الإصدار"),
                        tr("Nomor versi dan build", "Version and build number", "رقم الإصدار والبناء")) { showVersionDialog = true },
                ).forEachIndexed { i, it ->
                    if (i > 0) GlassDivider()
                    RichRow(
                        icon = it.icon, title = it.title, subtitle = it.sub,
                        onClick = { it.open() },
                    )
                }
            }
        }
    }

    // ---- Dialogs in the glass style (see SettingsDialogs.kt) ----
    if (showAboutEmranDialog) AboutEmranDialog(ar = ar, onDismiss = { showAboutEmranDialog = false })
    if (showAboutDeveloperDialog) AboutDeveloperDialog(ar = ar, onDismiss = { showAboutDeveloperDialog = false })
    if (showOpenSourceDialog) OpenSourceDialog(ar = ar, onDismiss = { showOpenSourceDialog = false })
    if (showPrivacyFirstDialog) PrivacyDialog(ar = ar, onDismiss = { showPrivacyFirstDialog = false })
    (updateResult as? UpdateChecker.Result.Available)?.let { found ->
        if (showUpdateDialog) {
            UpdateDialog(ar = ar, found = found, onDismiss = { showUpdateDialog = false })
        }
    }
    if (showUpdateChoice) {
        GlassDialog(
            onDismiss = { showUpdateChoice = false },
            title = tr("Pembaruan Hafizh Hub", "Update Hafizh Hub", "تحديث Hafizh Hub"),
            subtitle = tr(
                "Terpasang: $shownVersion. Pembaruan diambil dari rilis GitHub Rikki53/HafizhHub" +
                    if (BuildConfig.DEBUG) ", termasuk pre-release beta — jalur beta ini bukan rilis resmi." else ".",
                "Installed: $shownVersion. Updates come from the GitHub releases of Rikki53/HafizhHub" +
                    if (BuildConfig.DEBUG) ", beta pre-releases included — this beta channel is not an official release." else ".",
                "المثبّت: $shownVersion. التحديثات من إصدارات GitHub ‏Rikki53/HafizhHub" +
                    if (BuildConfig.DEBUG) "، بما فيها التجريبي — هذه القناة التجريبية ليست إصدارًا رسميًا." else ".",
            ),
            dismissLabel = tr("Tutup", "Close", "إغلاق"),
        ) {
            io.github.sammynashed.emran.ui.design.GlassButton(
                label = if (updateChecking) tr("Memeriksa…", "Checking…", "جارٍ التحقق…") else tr("Periksa pembaruan", "Check for updates", "تحقّق من التحديثات"),
                onClick = {
                    if (updateResult is UpdateChecker.Result.Available) {
                        showUpdateChoice = false; showUpdateDialog = true
                    } else if (!updateChecking) {
                        updateChecking = true
                        updateScope.launch {
                            val r = UpdateChecker.check(context, ar)
                            updateResult = r
                            updateChecking = false
                            showUpdateChoice = false
                            if (r is UpdateChecker.Result.Available) showUpdateDialog = true
                            if (r is UpdateChecker.Result.Offline || r is UpdateChecker.Result.Failed) showUpdateUnreachable = true
                            if (r is UpdateChecker.Result.UpToDate) Toast.makeText(context, tr("Sudah versi terbaru", "You're up to date", "أنت على آخر إصدار"), Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                filled = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            var watchOn by remember { mutableStateOf(io.github.sammynashed.emran.data.update.UpdateWatch.enabled(context)) }
            io.github.sammynashed.emran.ui.design.GlassButton(
                label = tr("Notifikasi versi baru: ", "Tell me about new versions: ", "إشعار بالإصدار الجديد: ") +
                    (if (watchOn) tr("Aktif", "On", "مفعّل") else tr("Nonaktif", "Off", "متوقف")),
                onClick = { watchOn = !watchOn; io.github.sammynashed.emran.data.update.UpdateWatch.setEnabled(context, watchOn) },
                filled = false,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            io.github.sammynashed.emran.ui.design.GlassButton(
                label = tr("Buka halaman rilis GitHub", "Open the GitHub releases page", "افتح صفحة إصدارات GitHub"),
                onClick = { showUpdateChoice = false; io.github.sammynashed.emran.data.update.UpdateChecker.openChannel(context) },
                filled = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (showUpdateUnreachable) UpdateUnreachableDialog(ar = ar, onDismiss = { showUpdateUnreachable = false })
    if (showVersionDialog) {
        VersionDialog(
            ar = ar, method = activeMethod, school = activeSchool, location = activeLocationName,
            lat = activeLat, lon = activeLon, onDismiss = { showVersionDialog = false },
        )
    }

    reminderDialogFor?.let { kind ->
        AdhkarReminderDialog(
            title = kind.title(ar),
            subtitle = if (!kind.fridayOnly) null
            else if (ar) "كل جمعة في هذا الوقت، بحديث فضل سورة الكهف. الضغط على الإشعار يفتح السورة."
            else "Every Friday at this time, with the hadith on reading al-Kahf. Tapping it opens the surah.",
            repeatLabel = if (!kind.fridayOnly) null else if (ar) "كل جمعة" else "Every Friday",
            initialOn = io.github.sammynashed.emran.service.AdhkarReminders.isOn(context, kind),
            initialMinute = io.github.sammynashed.emran.service.AdhkarReminders.minute(context, kind),
            defaultMinute = kind.defaultMinute,
            onDismiss = { reminderDialogFor = null },
            onSave = { on, minute ->
                io.github.sammynashed.emran.service.AdhkarReminders.set(context, kind, on, minute)
                reminderVersion++
                reminderDialogFor = null
            },
        )
    }
    }
}

// ==========================================
// ============ REUSABLE COMPONENTS ==========
// ==========================================



private val HUB_ROW = 50.dp

/** A switch's width in dp, growing with the user's font size so its labels never collide (up to 1.6x). */
@androidx.compose.runtime.Composable
private fun segW(base: Int): androidx.compose.ui.unit.Dp =
    (base * (androidx.compose.ui.platform.LocalDensity.current.fontScale / 1.15f).coerceIn(1f, 1.3f)).dp


/** A card's page inside Settings: a header with Back, then its rows (these pages may grow and scroll; the hub never does). */
@androidx.compose.runtime.Composable
private fun SettingsSubPage(title: String, subtitle: String?, onBack: () -> Unit, content: @androidx.compose.runtime.Composable ColumnScope.() -> Unit) {
    io.github.sammynashed.emran.ui.design.InnerPage()
    Column(Modifier.fillMaxSize()) {
        io.github.sammynashed.emran.ui.design.ScreenHeader(
            title = title, subtitle = subtitle, onBack = onBack,
            modifier = Modifier.padding(horizontal = Space.screen),
        )
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = Space.screen).padding(bottom = 120.dp),
            content = content,
        )
    }
}

/** One plain line of the More page: a name, and only when it matters a quiet note beside it. */
@Composable
private fun HubLine(title: String, note: String? = null, warn: Boolean = false, onClick: () -> Unit) {
    val sky = LocalSky.current
    Row(Modifier.fillMaxWidth().pressRow(onClick).heightIn(min = 58.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = sky.ink, fontSize = 18.sp, modifier = Modifier.weight(1f))
        if (warn) { Box(Modifier.size(8.dp).background(Color(0xFFFFB74D), CircleShape)); Spacer(Modifier.width(8.dp)) }
        if (note != null) Text(note, color = sky.inkSoft, fontSize = 15.sp, maxLines = 1)
    }
}

/** For screenshots: `--es ROUTE more --es SETTINGS_PAGE app` opens a page of Settings directly (hub = the list itself). */
object SettingsDebug { var page by androidx.compose.runtime.mutableStateOf<String?>(null) }
