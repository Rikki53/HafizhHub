package io.github.sammynashed.emran.ui.design

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.QariPhotos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

private val AVATAR_COLORS = listOf(
    Color(0xFF14532D) to Color(0xFF0E3A3A),
    Color(0xFF1D2A5E) to Color(0xFF3B215E),
    Color(0xFF5E1F2E) to Color(0xFF5C3A14),
    Color(0xFF0F3D5C) to Color(0xFF14532D),
    Color(0xFF3B215E) to Color(0xFF5E1F2E),
    Color(0xFF5C3A14) to Color(0xFF14532D),
)

/** Inisial dua huruf pertama nama qari, untuk avatar tanpa foto. */
fun qariInitials(name: String): String {
    val words = name.split(Regex("[^A-Za-z]+")).filter { it.isNotBlank() }
    return words.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "Q" }
}

/**
 * Avatar qari bersama: foto Wikimedia Commons berlisensi bebas untuk qari terkenal
 * (lihat [QariPhotos]), inisial gradasi untuk qari lain dan selama foto belum
 * terunduh/gagal. Foto diunduh sekali lalu di-cache di penyimpanan aplikasi,
 * pola yang sama dengan latar video — tanpa dependensi image loader baru.
 */
@Composable
fun QariAvatar(name: String, size: Dp, modifier: Modifier = Modifier) {
    val photo = QariPhotos.forName(name)
    val bitmap = rememberQariPhoto(photo?.photoUrl)
    val colors = AVATAR_COLORS[(name.hashCode() and Int.MAX_VALUE) % AVATAR_COLORS.size]
    Box(
        modifier.size(size).clip(CircleShape)
            .background(Brush.linearGradient(listOf(colors.first, colors.second))),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap, contentDescription = name,
                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                // Wajah qari umumnya di sepertiga atas foto potret: bias ke atas
                // supaya crop lingkaran menengahkan wajah, bukan memotong dahi/dagu.
                alignment = BiasAlignment(horizontalBias = 0f, verticalBias = -0.35f),
            )
        } else {
            Text(
                qariInitials(name), color = Color.White,
                fontSize = (size.value * 0.36f).coerceIn(10f, 44f).sp,
                fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
            )
        }
    }
}

/** Foto qari dari URL Commons, dengan cache memori + disk. Null selama belum ada/gagal. */
@Composable
fun rememberQariPhoto(url: String?): ImageBitmap? {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = url?.let { memoryCache[it] }, url) {
        if (url == null) { value = null; return@produceState }
        memoryCache[url]?.let { value = it; return@produceState }
        value = withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, "qari-photos").apply { mkdirs() }
                val key = MessageDigest.getInstance("SHA-256")
                    .digest(url.toByteArray()).joinToString("") { "%02x".format(it) }
                val file = File(dir, "$key.img")
                if (!file.exists() || file.length() == 0L) {
                    val conn = URL(url).openConnection() as HttpURLConnection
                    conn.connectTimeout = 10_000
                    conn.readTimeout = 15_000
                    conn.setRequestProperty("User-Agent", "HafizhHub/1.0 (Android)")
                    try {
                        if (conn.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
                        val tmp = File(dir, "$key.tmp")
                        conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
                        if (!tmp.renameTo(file)) tmp.copyTo(file, overwrite = true)
                    } finally {
                        conn.disconnect()
                    }
                }
                BitmapFactory.decodeFile(file.path)?.asImageBitmap()
                    ?.also { memoryCache[url] = it }
            }.getOrNull()
        }
    }
    return bitmap
}

private val memoryCache = mutableMapOf<String, ImageBitmap>()
