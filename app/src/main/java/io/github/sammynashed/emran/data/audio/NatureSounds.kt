package io.github.sammynashed.emran.data.audio

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Suara alam (gaya Quranify): hujan, hutan/burung, ombak, petir, api, sungai, angin,
 * dan malam, diputar berulang (loop) bersamaan dengan murotal, dengan volume sendiri.
 * Berkasnya dibundel di `assets/nature/` (CC0, lihat `assets/licenses/nature-sounds.txt`),
 * jadi tidak butuh internet. Player-nya terpisah dari player murotal dan tidak merebut
 * audio focus, supaya keduanya bisa berbunyi bersama; timer tidur di [QuranAudio]
 * mengecilkan dan menghentikan keduanya.
 */
data class NatureSound(
    val id: String,
    val nameId: String,
    val nameEn: String,
    val nameAr: String,
) {
    val asset get() = "nature/$id.mp3"
}

object NatureSounds {
    val ALL = listOf(
        NatureSound("rain", "Hujan", "Rain", "مطر"),
        NatureSound("forest", "Hutan & burung", "Forest & birds", "غابة وطيور"),
        NatureSound("waves", "Ombak laut", "Ocean waves", "أمواج البحر"),
        NatureSound("thunder", "Petir & badai", "Thunderstorm", "رعد وعاصفة"),
        NatureSound("fire", "Api perapian", "Fireplace", "نار المدفأة"),
        NatureSound("river", "Sungai", "River", "نهر"),
        NatureSound("wind", "Angin", "Wind", "ريح"),
        NatureSound("night", "Malam (jangkrik)", "Night crickets", "ليل وصراصير"),
    )

    /** Suara yang dipilih (null = mati). */
    val selected = MutableStateFlow<NatureSound?>(null)
    val playing = MutableStateFlow(false)

    /** Volume suara alam 0..1, terpisah dari volume murotal. */
    val volume = MutableStateFlow(0.5f)

    private var player: ExoPlayer? = null
    private var fadeFactor = 1f

    /** Konteks aplikasi terakhir yang menyentuh suara alam, untuk sinkron murotal. */
    private var appContext: Context? = null

    /** Suara yang sedang termuat di player (untuk resume tanpa memuat ulang). */
    private var loadedId: String? = null

    private fun prefs(context: Context) =
        context.getSharedPreferences("emran_settings", Context.MODE_PRIVATE)

    /** Muat volume tersimpan (dipanggil saat layar player dibuka). */
    fun load(context: Context) {
        appContext = context.applicationContext
        volume.value = prefs(context).getFloat("nature_volume", 0.5f).coerceIn(0f, 1f)
        applyVolume()
    }

    private fun ensurePlayer(context: Context): ExoPlayer {
        player?.let { return it }
        val p = ExoPlayer.Builder(context.applicationContext)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                // Jangan rebut audio focus dari murotal: keduanya berbunyi bersama.
                /* handleAudioFocus = */ false,
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
        p.repeatMode = Player.REPEAT_MODE_ONE
        p.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playing.value = isPlaying
            }
        })
        player = p
        return p
    }

    /** Putar [sound] berulang; ketuk suara yang sama lagi untuk mematikannya (di UI). */
    fun play(context: Context, sound: NatureSound) {
        load(context)
        fadeFactor = 1f
        val p = ensurePlayer(context)
        if (loadedId != sound.id) {
            p.setMediaItem(MediaItem.fromUri("asset:///${sound.asset}"))
            p.prepare()
            loadedId = sound.id
        }
        selected.value = sound
        applyVolume()
        p.play()
    }

    /**
     * Jeda suara alam TANPA menghapus pilihan: murotal dijeda, suara alam ikut diam;
     * [resume] membunyikannya lagi. Pilihan hanya hilang lewat [stop] (ketuk
     * "Tidak ada" / suara yang sama di sheet).
     */
    fun pause() {
        player?.pause()
        playing.value = false
    }

    /** Bunyikan lagi pilihan yang ada (bila ada); tidak memilihkan suara baru. */
    fun resume() {
        val sound = selected.value ?: return
        val context = appContext ?: return
        fadeFactor = 1f
        val p = ensurePlayer(context)
        if (loadedId != sound.id) {
            p.setMediaItem(MediaItem.fromUri("asset:///${sound.asset}"))
            p.prepare()
            loadedId = sound.id
        }
        applyVolume()
        p.play()
    }

    /**
     * Sinkron dengan murotal: murotal bunyi -> suara alam ikut bunyi (bila ada
     * pilihan), murotal jeda/berhenti -> suara alam ikut diam. Dipanggil
     * [QuranAudio] pada setiap perubahan state putar; timer tidur tidak
     * disentuh di sini (fade + jedanya tetap jalan seperti sebelumnya).
     */
    fun syncWithMurotal(context: Context, murotalPlaying: Boolean) {
        appContext = context.applicationContext
        if (murotalPlaying) resume() else pause()
    }

    fun stop() {
        player?.run { pause(); clearMediaItems() }
        loadedId = null
        selected.value = null
        playing.value = false
        fadeFactor = 1f
    }

    /** Timer tidur selesai: berhenti, tapi pilihan suara tetap diingat di layar. */
    fun pauseForSleep() {
        pause()
        fadeFactor = 1f
        applyVolume()
    }

    fun setVolume(context: Context, value: Float) {
        volume.value = value.coerceIn(0f, 1f)
        prefs(context).edit().putFloat("nature_volume", volume.value).apply()
        applyVolume()
    }

    /** Faktor fade timer tidur (1 = normal, 0 = senyap), diatur [QuranAudio]. */
    fun setFadeFactor(factor: Float) {
        fadeFactor = factor.coerceIn(0f, 1f)
        applyVolume()
    }

    private fun applyVolume() {
        player?.volume = volume.value * fadeFactor
    }
}
