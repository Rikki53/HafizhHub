package io.github.sammynashed.emran.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import io.github.sammynashed.emran.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * "Ada Hafizh Hub yang lebih baru?" — dijawab dari rilis GitHub Rikki53/HafizhHub,
 * termasuk pre-release (beta/debug), bukan lagi dari situs/kanal Emran.
 *
 * Alurnya jujur dan tetap di tangan pengguna:
 *  1. [check] membaca daftar rilis (API publik GitHub, tanpa token, tanpa data
 *     pengguna) dan membandingkan tag rilis dengan [BuildConfig.VERSION_NAME].
 *  2. Bila ada yang lebih baru dan membawa aset .apk, [downloadApk] mengunduhnya
 *     ke penyimpanan aplikasi sendiri (filesDir/update), memeriksa ukuran dan
 *     SHA-256 bila GitHub menyediakannya.
 *  3. [installApk] menyerahkan berkas itu ke installer Android lewat FileProvider
 *     (ACTION_VIEW, application/vnd.android.package-archive). Android yang
 *     menampilkan layar konfirmasi; aplikasi tidak pernah memasang diam-diam.
 *
 * Catatan untuk koordinator (di luar berkas ini): manifest perlu
 * `<uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />`
 * agar pengguna bisa mengizinkan "pasang aplikasi tidak dikenal" untuk Hafizh Hub,
 * dan res/xml/share_paths.xml sebaiknya menambah
 * `<files-path name="update" path="update/" />`. Tanpa baris share_paths itu kode
 * di bawah tetap jalan: berkas disalin ke cacheDir/share/update (sudah tercakup
 * provider yang ada) sebelum diserahkan ke installer.
 */
object UpdateChecker {

    const val REPO = "Rikki53/HafizhHub"
    const val RELEASES_URL = "https://github.com/Rikki53/HafizhHub/releases"

    /** Nama lama dipertahankan untuk pemanggil lama; sekarang menunjuk rilis Hafizh Hub. */
    const val CHANNEL_URL = RELEASES_URL
    const val SITE_URL = RELEASES_URL

    private const val API_URL = "https://api.github.com/repos/Rikki53/HafizhHub/releases?per_page=20"
    private const val PREFS = "hafizhhub_update"
    private const val KEY_DOWNLOADED_TAG = "downloaded_tag"

    /** Membuka halaman rilis di peramban. False bila tidak ada peramban yang bisa dibuka. */
    fun openReleases(context: Context): Boolean = openUrl(context, RELEASES_URL)

    /** Pemanggil lama (tombol "buka kanal"): sekarang membuka rilis GitHub Hafizh Hub. */
    fun openChannel(context: Context): Boolean = openReleases(context)

    fun openUrl(context: Context, url: String): Boolean = try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        true
    } catch (_: Exception) {
        false
    }

    /**
     * Satu berkas yang bisa diunduh: di mana dan seberapa besar. [sha256] diperiksa
     * setelah unduhan selesai bila tersedia. [parts] dipertahankan dari format lama
     * (berkas besar yang dipecah); rilis GitHub selalu satu bagian.
     */
    data class Remote(
        val url: String,
        val size: Long,
        val sha256: String? = null,
        val parts: List<String> = listOf(url),
    )

    /** Cara mencapai versi terbaru. Rilis GitHub selalu APK penuh; [Patches] hanya untuk berkas .emran lama. */
    sealed interface Plan {
        val size: Long
        data class Patches(val files: List<Remote>) : Plan { override val size get() = files.sumOf { it.size } }
        data class FullApk(val file: Remote) : Plan { override val size get() = file.size }
    }

    sealed interface Result {
        data object UpToDate : Result

        /**
         * Ada rilis yang lebih baru. [versionName] adalah versi dari tag (tanpa "v"
         * di depan bila ada), [tag] tag aslinya, [apkUrl] tautan unduh aset .apk
         * (null bila rilis tidak membawa APK — UI lalu menawarkan halaman rilis).
         */
        data class Available(
            val versionName: String,
            val notes: String,
            val plan: Plan?,
            val tag: String = versionName,
            val releaseUrl: String = RELEASES_URL,
            val apkUrl: String? = null,
            val apkName: String? = null,
            val apkSize: Long = 0L,
            val apkSha256: String? = null,
            val prerelease: Boolean = false,
            val publishedAt: String? = null,
        ) : Result

        /** Tidak bisa menjangkau GitHub sama sekali (tidak ada data/wifi, DNS gagal). */
        data object Offline : Result

        /** GitHub terjangkau tetapi jawabannya tidak bisa dipakai (404 repo/rilis belum ada, batas API, JSON rusak, tidak ada APK). */
        data object Failed : Result
    }

    private data class Candidate(
        val tag: String,
        val versionName: String,
        val notes: String,
        val releaseUrl: String,
        val apk: JSONObject?,
        val prerelease: Boolean,
        val publishedAt: String?,
        val publishedMs: Long,
    )

    /**
     * Memeriksa rilis GitHub. Pre-release ikut dihitung (beta/debug harus bisa
     * menerima build berikutnya); draft tidak pernah terlihat tanpa token.
     * [isArabic] dipertahankan untuk tanda tangan lama — catatan rilis ditampilkan
     * apa adanya dari GitHub.
     */
    suspend fun check(context: Context, @Suppress("UNUSED_PARAMETER") isArabic: Boolean): Result =
        withContext(Dispatchers.IO) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 15_000
                    instanceFollowRedirects = true
                    useCaches = false
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                    setRequestProperty("User-Agent", "HafizhHub/${BuildConfig.VERSION_NAME} (Android)")
                }
                when (conn.responseCode) {
                    HttpURLConnection.HTTP_OK -> Unit
                    // Repo/rilis belum diterbitkan: itu kegagalan yang harus dikatakan apa adanya,
                    // bukan "sudah terbaru".
                    else -> return@withContext Result.Failed
                }
                val releases = JSONArray(conn.inputStream.bufferedReader().use { it.readText() })
                val candidates = (0 until releases.length())
                    .mapNotNull { releases.optJSONObject(it) }
                    .filter { !it.optBoolean("draft", false) }
                    .mapNotNull { release ->
                        val tag = release.optString("tag_name").trim()
                        if (tag.isBlank()) return@mapNotNull null
                        val publishedAt = release.optString("published_at").ifBlank { null }
                        Candidate(
                            tag = tag,
                            versionName = tag.removePrefix("v").removePrefix("V"),
                            notes = release.optString("body").trim(),
                            releaseUrl = release.optString("html_url").ifBlank { RELEASES_URL },
                            apk = pickApkAsset(release.optJSONArray("assets")),
                            prerelease = release.optBoolean("prerelease", false),
                            publishedAt = publishedAt,
                            publishedMs = publishedAt?.let { parseIsoMs(it) } ?: 0L,
                        )
                    }
                if (candidates.isEmpty()) return@withContext Result.Failed

                // Yang tertinggi versinya; seri dipecahkan oleh yang paling baru diterbitkan.
                val newest = candidates.maxWithOrNull { a, b ->
                    val byVersion = compareVersions(a.tag, b.tag)
                    if (byVersion != 0) byVersion else a.publishedMs.compareTo(b.publishedMs)
                } ?: return@withContext Result.Failed

                if (!isNewer(context, newest)) return@withContext Result.UpToDate

                val apk = newest.apk
                val apkUrl = apk?.optString("browser_download_url")?.ifBlank { null }
                val apkSize = apk?.optLong("size") ?: 0L
                val apkSha = apk?.optString("digest")
                    ?.removePrefix("sha256:")?.takeIf { it.length == 64 }
                Result.Available(
                    versionName = newest.versionName,
                    notes = newest.notes,
                    plan = apkUrl?.let { Plan.FullApk(Remote(it, apkSize, apkSha)) },
                    tag = newest.tag,
                    releaseUrl = newest.releaseUrl,
                    apkUrl = apkUrl,
                    apkName = apk?.optString("name")?.ifBlank { null },
                    apkSize = apkSize,
                    apkSha256 = apkSha,
                    prerelease = newest.prerelease,
                    publishedAt = newest.publishedAt,
                )
            } catch (e: java.io.IOException) {
                Result.Offline
            } catch (e: Exception) {
                android.util.Log.w("UpdateChecker", "GitHub release check failed", e)
                Result.Failed
            } finally {
                conn?.disconnect()
            }
        }

    /**
     * Lebih baru dari yang terpasang? Utamanya perbandingan tag vs
     * [BuildConfig.VERSION_NAME]. Dua pengecualian jujur untuk build beta/debug
     * yang versionName-nya tidak selalu naik:
     *  - tag yang sama persis dengan yang terakhir diunduh dari sini bukan update;
     *  - rilis pre-release berversi sama tetapi diterbitkan setelah aplikasi ini
     *    terakhir diperbarui di HP dianggap build baru (setelah dipasang,
     *    lastUpdateTime melewati waktu terbitnya, jadi tidak berputar selamanya).
     */
    private fun isNewer(context: Context, candidate: Candidate): Boolean {
        val downloadedTag = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DOWNLOADED_TAG, null)
        val cmp = compareVersions(candidate.tag, BuildConfig.VERSION_NAME)
        if (cmp > 0) return candidate.tag != downloadedTag || candidate.publishedMs > lastUpdateMs(context)
        if (cmp < 0) return false
        if (candidate.tag == downloadedTag) return false
        if (!candidate.prerelease && !isDebugLike(candidate.tag)) return false
        val updated = lastUpdateMs(context)
        return updated > 0L && candidate.publishedMs > updated + 5 * 60_000L
    }

    /** Waktu terbit GitHub ("2026-12-28T01:02:03Z") ke epoch ms, tanpa java.time (minSdk 24). */
    private fun parseIsoMs(value: String): Long = try {
        java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.parse(value)?.time ?: 0L
    } catch (_: Exception) {
        0L
    }

    private fun isDebugLike(tag: String): Boolean {
        val t = tag.lowercase()
        return "beta" in t || "debug" in t || "nightly" in t || "pre" in t
    }

    private fun lastUpdateMs(context: Context): Long = try {
        val info = if (Build.VERSION.SDK_INT >= 33) {
            context.packageManager.getPackageInfo(
                context.packageName,
                android.content.pm.PackageManager.PackageInfoFlags.of(0),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
        info.lastUpdateTime
    } catch (_: Exception) {
        0L
    }

    /**
     * Memilih aset .apk yang cocok untuk HP ini: ABI yang sama lebih dulu, lalu
     * universal/tanpa ABI; build debug memilih aset debug, build biasa menghindari
     * aset debug bila ada pilihan lain; varian "full" didahulukan dari "fdroid"
     * karena hanya full yang membawa updater ini.
     */
    private fun pickApkAsset(assets: JSONArray?): JSONObject? {
        if (assets == null) return null
        val apks = (0 until assets.length())
            .mapNotNull { assets.optJSONObject(it) }
            .filter { it.optString("name").lowercase().endsWith(".apk") }
            .filter { it.optString("browser_download_url").isNotBlank() }
        if (apks.isEmpty()) return null
        fun score(asset: JSONObject): Int {
            val name = asset.optString("name").lowercase()
            var s = 0
            val abis = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")
            val namedAbi = abis.firstOrNull { it in name }
            when {
                namedAbi != null && namedAbi in Build.SUPPORTED_ABIS -> s += 40
                namedAbi == null || "universal" in name -> s += 20
                else -> s -= 40
            }
            val debugAsset = "debug" in name
            if (BuildConfig.DEBUG == debugAsset) s += 10 else if (debugAsset) s -= 10
            if ("fdroid" in name) s -= 5
            if ("full" in name) s += 3
            if ("hafizh" in name) s += 2
            return s
        }
        return apks.maxByOrNull { score(it) }
    }

    // ---- Perbandingan versi tag vs BuildConfig ---------------------------------

    private class ParsedVersion(val core: List<Long>, val suffix: List<Any>)

    /**
     * "v2.4.0-beta.2" -> inti [2,4,0], akhiran [beta, 2]. Tag seperti "debug-19"
     * terbaca inti [19]. Tanpa angka sama sekali -> null (tidak bisa dibandingkan).
     */
    private fun parseVersion(raw: String): ParsedVersion? {
        val trimmed = raw.trim().removePrefix("v").removePrefix("V")
        val start = trimmed.indexOfFirst { it.isDigit() }
        if (start < 0) return null
        val rest = trimmed.substring(start)
        val coreMatch = Regex("""^\d+(?:\.\d+)*""").find(rest) ?: return null
        val core = coreMatch.value.split('.').map { it.toLongOrNull() ?: 0L }
        val suffix = rest.substring(coreMatch.value.length)
            .split('.', '-', '_', '+')
            .filter { it.isNotBlank() }
            .map { token -> token.toLongOrNull() ?: token.lowercase() }
        return ParsedVersion(core, suffix)
    }

    /**
     * >0 bila [a] lebih baru dari [b]. Aturan semver untuk akhiran: rilis penuh
     * (tanpa akhiran) lebih baru dari pre-release berversi inti sama
     * (2.4.0 > 2.4.0-beta.2 > 2.4.0-beta.1). Yang tak terbaca dianggap sama.
     */
    internal fun compareVersions(a: String, b: String): Int {
        val pa = parseVersion(a) ?: return 0
        val pb = parseVersion(b) ?: return 0
        val len = maxOf(pa.core.size, pb.core.size)
        for (i in 0 until len) {
            val x = pa.core.getOrElse(i) { 0L }
            val y = pb.core.getOrElse(i) { 0L }
            if (x != y) return x.compareTo(y)
        }
        if (pa.suffix.isEmpty() && pb.suffix.isEmpty()) return 0
        if (pa.suffix.isEmpty()) return 1
        if (pb.suffix.isEmpty()) return -1
        val slen = maxOf(pa.suffix.size, pb.suffix.size)
        for (i in 0 until slen) {
            val x = pa.suffix.getOrNull(i) ?: return -1
            val y = pb.suffix.getOrNull(i) ?: return 1
            val cmp = when {
                x is Long && y is Long -> x.compareTo(y)
                x is Long -> -1 // angka < kata, seperti semver
                y is Long -> 1
                else -> x.toString().compareTo(y.toString())
            }
            if (cmp != 0) return cmp
        }
        return 0
    }

    // ---- Unduh + pasang --------------------------------------------------------

    /**
     * Mengunduh APK rilis ke penyimpanan aplikasi (filesDir/update). Berkas
     * ditulis sebagai .part dulu dan hanya diganti nama setelah ukuran dan
     * SHA-256 (bila GitHub memberikannya) cocok; unduhan gagal tidak meninggalkan
     * APK setengah jadi. [progress] 0..1. Null bila gagal — UI mengatakannya apa adanya.
     */
    suspend fun downloadApk(
        context: Context,
        found: Result.Available,
        progress: (Float) -> Unit,
    ): File? = withContext(Dispatchers.IO) {
        val url = found.apkUrl ?: return@withContext null
        val dir = File(context.filesDir, "update").apply { mkdirs() }
        val safeTag = found.tag.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val target = File(dir, "HafizhHub-$safeTag.apk")
        val part = File(dir, target.name + ".part")
        try {
            downloadTo(url, part, found.apkSize, found.apkSha256, progress)
            if (target.exists()) target.delete()
            if (!part.renameTo(target)) {
                part.copyTo(target, overwrite = true)
                part.delete()
            }
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_DOWNLOADED_TAG, found.tag).apply()
            target
        } catch (e: Exception) {
            android.util.Log.w("UpdateChecker", "APK download failed", e)
            part.delete()
            null
        }
    }

    /**
     * Unduhan format lama untuk [Plan] (dipakai jalur patch .emran). APK penuh
     * dari GitHub sebaiknya lewat [downloadApk] agar mendarat di filesDir.
     */
    suspend fun download(context: Context, plan: Plan, progress: (Float) -> Unit): List<File>? =
        withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "update").apply { mkdirs() }
            val remotes = when (plan) {
                is Plan.Patches -> plan.files
                is Plan.FullApk -> listOf(plan.file)
            }
            val total = plan.size.coerceAtLeast(1)
            var done = 0L
            val out = mutableListOf<File>()
            try {
                remotes.forEachIndexed { i, remote ->
                    val file = File(dir, if (plan is Plan.FullApk) "download.apk" else "step-$i.emran")
                    val part = File(dir, file.name + ".part")
                    // Bagian-bagian digabung berurutan; ukuran/hash untuk keseluruhan.
                    val digest = MessageDigest.getInstance("SHA-256")
                    part.outputStream().buffered(1 shl 16).use { output ->
                        for (piece in remote.parts) {
                            openConnection(piece).useStream { input ->
                                val buf = ByteArray(1 shl 16)
                                while (true) {
                                    val n = input.read(buf)
                                    if (n < 0) break
                                    output.write(buf, 0, n)
                                    digest.update(buf, 0, n)
                                    done += n
                                    progress((done.toFloat() / total).coerceIn(0f, 1f))
                                }
                            }
                        }
                    }
                    if (remote.size > 0 && part.length() != remote.size) error("size")
                    if (remote.sha256 != null && digest.digest().toHex() != remote.sha256) error("sha")
                    if (file.exists()) file.delete()
                    if (!part.renameTo(file)) {
                        part.copyTo(file, overwrite = true)
                        part.delete()
                    }
                    out += file
                }
                out
            } catch (e: Exception) {
                android.util.Log.w("UpdateChecker", "download failed", e)
                out.forEach { it.delete() }
                dir.listFiles()?.filter { it.name.startsWith("step-") || it.name.startsWith("download.apk") }
                    ?.forEach { it.delete() }
                null
            }
        }

    private fun downloadTo(url: String, target: File, size: Long, sha256: String?, progress: (Float) -> Unit) {
        val digest = MessageDigest.getInstance("SHA-256")
        var done = 0L
        target.outputStream().buffered(1 shl 16).use { output ->
            openConnection(url).useStream { input ->
                val buf = ByteArray(1 shl 16)
                while (true) {
                    val n = input.read(buf)
                    if (n < 0) break
                    output.write(buf, 0, n)
                    digest.update(buf, 0, n)
                    done += n
                    if (size > 0) progress((done.toFloat() / size).coerceIn(0f, 1f))
                }
            }
        }
        if (size > 0 && target.length() != size) error("size ${target.length()} != $size")
        if (sha256 != null && digest.digest().toHex() != sha256) error("sha256 mismatch")
        progress(1f)
    }

    private fun openConnection(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "HafizhHub/${BuildConfig.VERSION_NAME} (Android)")
        }.also { conn ->
            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                val code = conn.responseCode
                conn.disconnect()
                error("HTTP $code")
            }
        }

    private inline fun HttpURLConnection.useStream(block: (java.io.InputStream) -> Unit) {
        try {
            inputStream.use(block)
        } finally {
            disconnect()
        }
    }

    /** Bolehkah Hafizh Hub meminta Android memasang APK? (Android 8+: izin sekali per aplikasi.) */
    fun canInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    fun openInstallPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                context.startActivity(
                    Intent(
                        android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${context.packageName}"),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
        }
    }

    /**
     * Menyerahkan APK terunduh ke installer Android (FileProvider + ACTION_VIEW).
     * False bila installer tidak bisa dibuka — pemanggil lalu menawarkan unduhan
     * lewat peramban, bukan diam saja.
     */
    fun installApk(context: Context, apk: File): Boolean {
        if (!apk.isFile) return false
        val authority = "${context.packageName}.share"
        val uri = try {
            FileProvider.getUriForFile(context, authority, apk)
        } catch (_: IllegalArgumentException) {
            // share_paths.xml belum mencakup filesDir/update: salin ke cacheDir/share
            // (sudah tercakup provider yang ada) lalu coba lagi.
            try {
                val dir = File(context.cacheDir, "share/update").apply { mkdirs() }
                val copy = File(dir, apk.name)
                apk.copyTo(copy, overwrite = true)
                FileProvider.getUriForFile(context, authority, copy)
            } catch (_: Exception) {
                return false
            }
        } catch (_: Exception) {
            return false
        }
        return try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    internal fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { stream ->
            val buf = ByteArray(1 shl 16)
            while (true) {
                val n = stream.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
        return digest.digest().toHex()
    }

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
}
