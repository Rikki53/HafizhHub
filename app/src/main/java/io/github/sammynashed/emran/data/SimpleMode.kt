package io.github.sammynashed.emran.data

import android.content.Context
import androidx.compose.runtime.mutableStateOf

/**
 * Mode Sederhana (stage 7): for older readers. When on, the whole UI's type grows
 * (MainActivity raises the font scale), the tab targets grow, and the More tab keeps
 * only the essentials: Al-Qur'an, Dengar Murotal, Kisah Nabi, Dzikir, Jadwal Salat
 * (plus the way back here to turn it off). Off by default; the toggle lives in the
 * More tab and in Settings > App.
 */
object SimpleMode {
    private val state = mutableStateOf(false)

    val on: Boolean get() = state.value

    /** How much bigger the type gets. Modest on purpose: layouts were tuned at 1.0. */
    const val FONT_BOOST = 1.18f

    private var loaded = false

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences("emran_settings", Context.MODE_PRIVATE)

    fun ensureLoaded(context: Context) {
        if (loaded) return
        loaded = true
        state.value = prefs(context).getBoolean("simple_mode", false)
    }

    fun set(context: Context, on: Boolean) {
        loaded = true
        state.value = on
        prefs(context).edit().putBoolean("simple_mode", on).apply()
    }
}
