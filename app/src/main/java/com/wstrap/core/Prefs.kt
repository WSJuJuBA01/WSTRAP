package com.wstrap.core

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf

object K {
    const val ANIM = "anim"
    const val AMOLED = "amoled"
    const val ACCENT = "accent"
    const val FONT_VER = "font_ver"

    const val HZ_MODE = "hz_mode"
    const val FPS_MODE = "fps_mode"

    const val GAME_MODE = "game_mode"
    const val DOWNSCALE = "downscale"
    const val KILL_BG = "kill_bg"
    const val AUTO_RESTORE = "auto_restore"

    // FastFlags
    const val USE_BASE_FASTFLAGS = "use_base_fastflags"
    const val IMPORTED_FASTFLAGS_JSON = "imported_fastflags_json"

    const val ORIG_SAVED = "orig_saved"
    const val ORIG_PEAK = "orig_peak"
    const val ORIG_MIN = "orig_min"
    const val GM_APPLIED = "gm_applied"

    // Разрешение через wm size / wm density
    const val WM_APPLIED = "wm_applied"
    const val WM_ORIG_SIZE = "wm_orig_size"
    const val WM_ORIG_DENSITY = "wm_orig_density"

    // Одноразовая очистка старого Game Mode downscale
    const val GM_LEGACY_CLEANED = "gm_legacy_cleaned"
}

class Prefs private constructor(ctx: Context) {

    private val sp = ctx.getSharedPreferences(
        "wstrap_prefs",
        Context.MODE_PRIVATE
    )

    private val bools = mutableStateMapOf<String, Boolean>()
    private val ints = mutableStateMapOf<String, Int>()
    private val strings = mutableStateMapOf<String, String>()

    init {
        for ((key, value) in sp.all) {
            when (value) {
                is Boolean -> bools[key] = value
                is Int -> ints[key] = value
                is String -> strings[key] = value
            }
        }
    }

    fun bool(key: String, def: Boolean = false): Boolean =
        bools[key] ?: def

    fun int(key: String, def: Int = 0): Int =
        ints[key] ?: def

    fun str(key: String, def: String = ""): String =
        strings[key] ?: def

    fun setBool(key: String, value: Boolean) {
        bools[key] = value
        sp.edit().putBoolean(key, value).apply()
    }

    fun setInt(key: String, value: Int) {
        ints[key] = value
        sp.edit().putInt(key, value).apply()
    }

    fun setStr(key: String, value: String) {
        strings[key] = value
        sp.edit().putString(key, value).apply()
    }

    companion object {
        @Volatile
        private var inst: Prefs? = null

        fun get(ctx: Context): Prefs =
            inst ?: synchronized(this) {
                inst ?: Prefs(ctx.applicationContext).also {
                    inst = it
                }
            }
    }
}
