package io.github.sammynashed.emran.data.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import io.github.sammynashed.emran.BuildConfig
import io.github.sammynashed.emran.MainActivity
import io.github.sammynashed.emran.R
import java.util.concurrent.TimeUnit

/**
 * Memberi tahu pengguna, lewat satu notifikasi tenang, bahwa Hafizh Hub yang
 * lebih baru sudah terbit di GitHub (Rikki53/HafizhHub, termasuk pre-release
 * beta/debug) — supaya build yang baru selesai tidak menunggu ditemukan manual.
 *
 * Dua pemicu, satu pekerja yang sama:
 *  - saat aplikasi dibuka: [schedule] (dipanggil MainActivity) mengantrekan
 *    pemeriksaan sekali jalan, dibatasi paling sering 15 menit sekali agar
 *    membuka-tutup aplikasi tidak menghabiskan kuota API GitHub;
 *  - berkala: WorkManager tiap 1 jam saat ada jaringan dan baterai tidak lemah.
 *
 * Satu notifikasi per tag rilis. Mengetuknya membuka Hafizh Hub dengan
 * penanda "hafizhhub_open_update"; unduh dan pasang tetap ketukan pengguna
 * sendiri di Tentang Hafizh Hub > Pembaruan aplikasi. Bisa dimatikan di sana.
 *
 * Build beta/debug selalu ikut (itulah gunanya), build rilis hanya varian
 * self-update; rilis F-Droid tetap diperbarui F-Droid sendiri.
 */
object UpdateWatch {
    private const val PREFS = "hafizhhub_update"
    private const val LEGACY_PREFS = "emran_update"
    private const val KEY_ON = "watch_on"
    private const val KEY_TOLD_TAG = "told_tag"
    private const val KEY_LAST_OPEN_CHECK = "last_open_check_at"
    private const val CHANNEL = "hafizhhub_update_v1"
    private const val WORK_PERIODIC = "hafizhhub_update_watch"
    private const val WORK_ON_OPEN = "hafizhhub_update_on_open"
    private const val OPEN_THROTTLE_MS = 15 * 60_000L

    fun enabled(context: Context): Boolean {
        if (!BuildConfig.SELF_UPDATE && !BuildConfig.DEBUG) return false
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.contains(KEY_ON)) return prefs.getBoolean(KEY_ON, true)
        // Pilihan lama dari masa Emran tetap dihormati.
        return context.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ON, true)
    }

    fun setEnabled(context: Context, on: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_ON, on).apply()
        schedule(context)
    }

    /**
     * Idempoten dan murah dipanggil tiap aplikasi dibuka: memasang pekerjaan
     * berkala (KEEP) dan mengantrekan pemeriksaan saat-dibuka. Pekerja sendiri
     * yang menahan diri bila pemeriksaan terakhir masih segar.
     */
    fun schedule(context: Context) {
        val wm = WorkManager.getInstance(context)
        if (!enabled(context)) {
            wm.cancelUniqueWork(WORK_PERIODIC)
            wm.cancelUniqueWork(WORK_ON_OPEN)
            return
        }
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()
        val periodic = PeriodicWorkRequestBuilder<Worker>(1, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        wm.enqueueUniquePeriodicWork(WORK_PERIODIC, ExistingPeriodicWorkPolicy.KEEP, periodic)
        checkOnOpen(context)
    }

    /** Pemeriksaan sekali jalan saat aplikasi dibuka (dibatasi di dalam [Worker]). */
    fun checkOnOpen(context: Context) {
        if (!enabled(context)) return
        val request = OneTimeWorkRequestBuilder<Worker>()
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build(),
            )
            .setInputData(workDataOf(KEY_ON_OPEN to true))
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_ON_OPEN, ExistingWorkPolicy.KEEP, request)
    }

    private const val KEY_ON_OPEN = "on_open"

    class Worker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            val context = applicationContext
            if (!enabled(context)) return Result.success()
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (inputData.getBoolean(KEY_ON_OPEN, false)) {
                val now = System.currentTimeMillis()
                if (now - prefs.getLong(KEY_LAST_OPEN_CHECK, 0L) < OPEN_THROTTLE_MS) {
                    return Result.success()
                }
                prefs.edit().putLong(KEY_LAST_OPEN_CHECK, now).apply()
            }
            val lang = context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE)
                .getString("current_language", "id") ?: "id"
            val result = UpdateChecker.check(context, lang == "ar")
            android.util.Log.d("UpdateWatch", "check -> $result")
            val found = result as? UpdateChecker.Result.Available ?: return Result.success()
            if (prefs.getString(KEY_TOLD_TAG, null) == found.tag) return Result.success()
            val posted = notify(context, found, lang)
            android.util.Log.d("UpdateWatch", "notice for ${found.tag} posted=$posted")
            if (posted) prefs.edit().putString(KEY_TOLD_TAG, found.tag).apply()
            return Result.success()
        }
    }

    private fun notify(context: Context, found: UpdateChecker.Result.Available, lang: String): Boolean {
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) return false
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL,
                    when (lang) {
                        "ar" -> "تحديثات Hafizh Hub"
                        "en" -> "Hafizh Hub updates"
                        else -> "Pembaruan Hafizh Hub"
                    },
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )
        }
        val open = PendingIntent.getActivity(
            context,
            7410,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra("hafizhhub_open_update", true),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val mb = found.apkSize.takeIf { it > 0 }?.let { "%.1f".format(java.util.Locale.US, it / 1048576.0) }
        val beta = if (found.prerelease) " (beta)" else ""
        val title = when (lang) {
            "ar" -> "إصدار جديد من Hafizh Hub: ${found.versionName}$beta"
            "en" -> "Hafizh Hub ${found.versionName}$beta is out"
            else -> "Hafizh Hub ${found.versionName}$beta sudah terbit"
        }
        // Jalur beta dinyatakan apa adanya: pre-release GitHub, bukan rilis resmi.
        val betaNote = if (found.prerelease || BuildConfig.DEBUG) when (lang) {
            "ar" -> " هذا إصدار تجريبي، ليس إصدارًا رسميًا."
            "en" -> " This is a beta, not an official release."
            else -> " Ini beta, bukan rilis resmi."
        } else ""
        val text = when (lang) {
            "ar" -> "افتح «حول Hafizh Hub» ← «تحديث التطبيق» للتنزيل والتثبيت مباشرة" + (mb?.let { " (نحو $it ميغا)" } ?: "") + betaNote
            "en" -> "Open About Hafizh Hub > App update to download and install directly" + (mb?.let { " (about $it MB)" } ?: "") + betaNote
            else -> "Buka Tentang Hafizh Hub > Pembaruan aplikasi untuk mengunduh dan memasang langsung" + (mb?.let { " (sekitar $it MB)" } ?: "") + betaNote
        }
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_emran)
            .setColor(io.github.sammynashed.emran.service.NOTIF_ACCENT)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        return runCatching { NotificationManagerCompat.from(context).notify(7410, notification) }.isSuccess
    }
}
