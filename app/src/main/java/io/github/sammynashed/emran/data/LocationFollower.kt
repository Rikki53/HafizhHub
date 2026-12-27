package io.github.sammynashed.emran.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import io.github.sammynashed.emran.ui.screens.nearestKnownPlace
import io.github.sammynashed.emran.ui.screens.providersToTry
import io.github.sammynashed.emran.ui.screens.reverseGeocode
import io.github.sammynashed.emran.ui.viewmodel.PrayerViewModel
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * "Ikuti lokasi saya": saat Hafizh Hub dibuka dan HP sudah berpindah, waktu salat
 * ikut berpindah.
 *
 * Aktif secara bawaan begitu izin lokasi diberikan — pengguna tidak perlu
 * menyalakannya sendiri di Pengaturan. Pilihan eksplisit selalu menang: sekali
 * pengguna mematikannya sendiri, bawaan ini tidak pernah menyalakannya lagi
 * (kuncinya adalah ada/tidaknya pref "follow_location", bukan nilainya).
 *
 * Sengaja sederhana agar tetap luring dan privat: hanya bertanya ke lokasi
 * bawaan platform (tanpa Google Play Services) saat aplikasi di layar, paling
 * sering 20 menit sekali, dan hanya bertindak setelah berpindah 25 km dari
 * tempat waktu terakhir diatur. Tidak ada yang dikirim ke mana pun. Android
 * tidak memberi lokasi latar tanpa izin yang jauh lebih kuat, jadi perjalanan
 * jauh tertangkap saat Hafizh Hub berikutnya dibuka (zona waktu yang berubah
 * menandainya untuk segera diperiksa).
 */
object LocationFollower {
    private const val MIN_MOVE_KM = 25.0
    private const val THROTTLE_MS = 20 * 60_000L
    private const val FRESH_MS = 30 * 60_000L

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    /** Pernahkah pengguna memilih sendiri? Sekali memilih (termasuk mematikan), bawaan tidak ikut campur. */
    fun explicitlyChosen(context: Context): Boolean =
        context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE).contains("follow_location")

    /**
     * Keadaan efektif "Ikuti lokasi saya": menyala bila pengguna menyalakannya,
     * atau — bawaan Hafizh Hub — bila izin lokasi sudah diberikan dan pengguna
     * belum pernah memilih sendiri.
     */
    fun effectiveEnabled(context: Context, vm: PrayerViewModel): Boolean =
        vm.followLocation.value || (!explicitlyChosen(context) && hasPermission(context))

    /**
     * Mewujudkan bawaan itu ke [PrayerViewModel] agar baris Pengaturan ikut
     * menunjukkan "Aktif". Mengembalikan true hanya pada perwujudan pertama,
     * supaya pemanggil tahu lokasi perlu diambil sekarang juga.
     */
    fun materializeDefault(context: Context, vm: PrayerViewModel): Boolean {
        if (vm.followLocation.value || explicitlyChosen(context) || !hasPermission(context)) return false
        vm.setFollowLocation(true)
        return true
    }

    /** Called when the phone's time zone changes (travel): look again at the next opportunity. */
    fun flagMoved(context: Context) {
        context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE).edit().putBoolean("follow_dirty", true).apply()
    }

    /**
     * True bila waktu dipindah ke tempat baru. [force] melewati jeda dan aturan
     * 25 km (tombol "perbarui sekarang"). Perwujudan pertama bawaan aktif juga
     * melewatinya: izin baru diberikan berarti lokasi sekarang yang dipakai,
     * bukan menunggu berpindah 25 km dulu.
     */
    suspend fun refresh(context: Context, vm: PrayerViewModel, force: Boolean = false): Boolean {
        if (!hasPermission(context)) return false
        val firstDefault = !force && materializeDefault(context, vm)
        val effectiveForce = force || firstDefault
        if (!vm.followLocation.value && !effectiveForce) return false
        val prefs = context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (!effectiveForce && !prefs.getBoolean("follow_dirty", false) && now - prefs.getLong("follow_checked_at", 0L) < THROTTLE_MS) return false

        val fix = currentFix(context) ?: return false
        prefs.edit().putLong("follow_checked_at", now).putBoolean("follow_dirty", false).apply()

        val km = distanceKm(vm.latitude.value, vm.longitude.value, fix.latitude, fix.longitude)
        if (km < MIN_MOVE_KM && !effectiveForce) return false

        val name = withContext(Dispatchers.IO) {
            reverseGeocode(context, fix.latitude, fix.longitude) ?: nearestKnownPlace(fix.latitude, fix.longitude)
        } ?: String.format(Locale.US, "%.3f, %.3f", fix.latitude, fix.longitude)
        // The device's own zone: someone standing at these coordinates is in it.
        vm.setLocation(name, fix.latitude, fix.longitude, TimeZone.getDefault().id)
        if (prefs.getBoolean("follow_auto_method", false)) {
            suggestedMethod(fix.latitude, fix.longitude)?.let { if (it != vm.calculationMethod.value) vm.setCalculationMethod(it) }
        }
        return true
    }

    private suspend fun currentFix(context: Context): Location? = withContext(Dispatchers.Main) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
        val providers = try { providersToTry(manager) } catch (e: Exception) { emptyList() }
        val cached = providers.mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }.maxByOrNull { it.time }
        if (cached != null && System.currentTimeMillis() - cached.time < FRESH_MS) return@withContext cached
        val provider = providers.firstOrNull() ?: return@withContext cached
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return@withContext cached
        val fresh = withTimeoutOrNull(12_000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val cancel = CancellationSignal()
                cont.invokeOnCancellation { cancel.cancel() }
                try {
                    manager.getCurrentLocation(provider, cancel, ContextCompat.getMainExecutor(context)) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                } catch (e: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
        fresh ?: cached
    }

    /**
     * The usual calculation method where these coordinates are, judged by the nearest bundled
     * city's country. Only a suggestion for the "pick the method for me" switch; a place far from
     * every bundled city (500 km) gets none.
     */
    fun suggestedMethod(lat: Double, lon: Double): String? {
        val near = LocationPresets.list
            .map { it to distanceKm(lat, lon, it.latitude, it.longitude) }
            .minByOrNull { it.second }
            ?.takeIf { it.second <= 500.0 } ?: return null
        return when (near.first.name.substringAfterLast(',').trim()) {
            "Egypt", "Sudan", "Libya" -> "EGYPTIAN"
            "Tunisia" -> "TUNISIA"
            "Jordan" -> "JORDAN"
            "Morocco" -> "MOROCCO"
            "Saudi Arabia", "Yemen" -> "UMM_AL_QURA"
            "UAE", "Oman" -> "DUBAI"
            "Qatar" -> "QATAR"
            "Kuwait" -> "KUWAIT"
            "Pakistan", "India", "Bangladesh", "Sri Lanka" -> "KARACHI"
            "United States", "Canada", "Mexico" -> "ISNA"
            "Turkey" -> "TURKEY"
            "Singapore", "Brunei" -> "SINGAPORE"
            "Malaysia" -> "JAKIM"
            "Indonesia" -> "KEMENAG"
            "Iran" -> "TEHRAN"
            else -> "MWL"
        }
    }

    private fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2).let { it * it } +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2).let { it * it }
        return 2 * 6371.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    }
}
