package io.github.sammynashed.emran.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

/**
 * Wawasan dengar murotal (gaya Quranify, bahasa dan rasa Hafizh Hub): berapa detik
 * didengar tiap hari, target harian, rentetan hari target tercapai, dan status
 * Senin–Minggu minggu ini.
 *
 * Semuanya disimpan lokal di SharedPreferences "emran_settings" yang sama dengan
 * pengaturan lain, satu kunci per hari: `listen_seconds_2026-12-27`. Tidak ada akun,
 * tidak ada yang dikirim ke mana pun. Target dibaca dari kunci `daily_goal_minutes`
 * yang ditulis onboarding (bawaan 5 menit).
 *
 * Pencatatan di-wire pemanggilnya (pemutar): panggil [tick] berkala selagi murotal
 * benar-benar berbunyi, atau [recordSeconds] dengan selisih waktu yang terukur.
 * Keduanya aman dipanggil dari thread mana pun dan sesering apa pun yang wajar;
 * hari ditentukan ulang tiap panggilan, jadi lewat tengah malam tidak nyangkut
 * di hari kemarin.
 */
object ListenInsights {
    private const val PREFS = "emran_settings"
    private const val KEY_GOAL = "daily_goal_minutes"
    private const val KEY_PREFIX = "listen_seconds_"
    const val DEFAULT_GOAL_MINUTES = 5

    private val dayFormat: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private val _changes = MutableStateFlow(0L)

    /**
     * Naik tiap ada detik baru tercatat (atau target berubah). Layar yang menampilkan
     * wawasan meng-collect ini supaya angkanya ikut bergerak selagi murotal berbunyi,
     * tanpa harus dibuka ulang.
     */
    val changes: StateFlow<Long> = _changes.asStateFlow()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun key(date: LocalDate) = KEY_PREFIX + date.format(dayFormat)

    /** Target dengar harian dalam menit (dari onboarding; bawaan 5). */
    fun goalMinutes(context: Context): Int =
        prefs(context).getInt(KEY_GOAL, DEFAULT_GOAL_MINUTES).coerceIn(1, 24 * 60)

    /** Ubah target harian; dipakai onboarding dan, nanti, Pengaturan. */
    fun setGoalMinutes(context: Context, minutes: Int) {
        prefs(context).edit().putInt(KEY_GOAL, minutes.coerceIn(1, 24 * 60)).apply()
        _changes.value += 1
        // Widget streak menampilkan target ini; segarkan segera.
        io.github.sammynashed.emran.glance.WidgetUpdater.requestRefresh(context.applicationContext)
    }

    /**
     * Catat [seconds] detik dengar untuk hari ini. Nilai nol/negatif diabaikan, dan
     * satu panggilan dibatasi sehari penuh supaya selisih waktu yang kacau (jam HP
     * berubah, proses lama tertidur) tidak menggelembungkan catatan.
     */
    @Synchronized
    fun recordSeconds(context: Context, seconds: Int) {
        val add = seconds.coerceIn(0, 24 * 60 * 60)
        if (add == 0) return
        val p = prefs(context)
        val k = key(LocalDate.now())
        val before = p.getInt(k, 0)
        val after = before + add
        p.edit().putInt(k, after).apply()
        _changes.value += 1
        // Widget streak hanya perlu digambar ulang saat angka menitnya berubah
        // atau target baru tercapai, bukan tiap detak 5 detik.
        val goalSec = goalMinutes(context) * 60
        if (before / 60 != after / 60 || (before < goalSec && after >= goalSec)) {
            io.github.sammynashed.emran.glance.WidgetUpdater.requestRefresh(context.applicationContext)
        }
    }

    /**
     * Satu detak pencatatan: catat satu detik bila [playing]. Aman dipanggil tiap
     * detik (atau tiap beberapa detik dengan [seconds] sebesar jaraknya) dari
     * pemutar; berhenti sendiri mencatat begitu murotal dijeda.
     */
    fun tick(context: Context, playing: Boolean = true, seconds: Int = 1) {
        if (playing) recordSeconds(context, seconds)
    }

    /** Detik dengar pada [date] (0 bila hari itu tidak ada catatan). */
    fun secondsOn(context: Context, date: LocalDate): Int =
        prefs(context).getInt(key(date), 0).coerceAtLeast(0)

    /** Detik dengar hari ini. */
    fun todaySeconds(context: Context): Int = secondsOn(context, LocalDate.now())

    /** Detik dengar minggu ini, Senin sampai Minggu (hari yang belum tiba = 0). */
    fun weekSeconds(context: Context): Int = weekStatus(context).sumOf { it.seconds }

    /** Apakah target hari [date] sudah tercapai. */
    fun goalReached(context: Context, date: LocalDate): Boolean =
        secondsOn(context, date) >= goalMinutes(context) * 60

    /**
     * Rentetan hari target tercapai yang sedang berjalan. Hari ini yang belum
     * tercapai tidak memutus rentetan sampai harinya benar-benar lewat: hitungan
     * mulai dari kemarin bila hari ini belum tercapai.
     */
    fun streakDays(context: Context): Int {
        val goal = goalMinutes(context) * 60
        var day = LocalDate.now()
        if (secondsOn(context, day) < goal) day = day.minusDays(1)
        var streak = 0
        while (secondsOn(context, day) >= goal) {
            streak += 1
            day = day.minusDays(1)
        }
        return streak
    }

    /**
     * Rekor rentetan hari target tercapai, yang terpanjang yang pernah tercatat.
     * Dihitung dari seluruh catatan harian yang tersimpan.
     */
    fun recordDays(context: Context): Int {
        val goal = goalMinutes(context) * 60
        val reached = prefs(context).all.entries
            .mapNotNull { (k, v) ->
                if (!k.startsWith(KEY_PREFIX)) return@mapNotNull null
                val date = runCatching { LocalDate.parse(k.removePrefix(KEY_PREFIX), dayFormat) }.getOrNull()
                    ?: return@mapNotNull null
                val seconds = (v as? Number)?.toInt() ?: return@mapNotNull null
                if (seconds >= goal) date else null
            }
            .toSortedSet()
        var best = 0
        var run = 0
        var previous: LocalDate? = null
        for (date in reached) {
            run = if (previous != null && date == previous.plusDays(1)) run + 1 else 1
            if (run > best) best = run
            previous = date
        }
        return best
    }

    /** Satu hari dalam status minggu ini. */
    data class DayStatus(
        val date: LocalDate,
        /** "Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min". */
        val label: String,
        val seconds: Int,
        val goalReached: Boolean,
        val isToday: Boolean,
        val isFuture: Boolean,
    )

    private val LABELS = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    /** Status Senin–Minggu minggu ini, berurutan dari Senin. */
    fun weekStatus(context: Context): List<DayStatus> {
        val today = LocalDate.now()
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val goal = goalMinutes(context) * 60
        return (0..6).map { i ->
            val date = monday.plusDays(i.toLong())
            val seconds = secondsOn(context, date)
            DayStatus(
                date = date,
                label = LABELS[i],
                seconds = seconds,
                goalReached = seconds >= goal,
                isToday = date == today,
                isFuture = date.isAfter(today),
            )
        }
    }
}
