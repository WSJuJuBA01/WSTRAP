package com.wstrap.core

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf

object K {
    const val ANIM = "anim"
    const val AMOLED = "amoled"
    const val ACCENT = "accent"
    const val FONT_VER = "font_ver"

    // 0 = не трогать, -1 = максимум экрана, N = конкретные Гц
    const val HZ_MODE = "hz_mode"

    // 0 = не трогать, -1 = авто (равен частоте экрана), N = конкретный лимит
    const val FPS_MODE = "fps_mode"

    const val GAME_MODE = "game_mode"
    const val DOWNSCALE = "downscale"
    const val KILL_BG = "kill_bg"
    const val AUTO_RESTORE = "auto_restore"

    const val ORIG_SAVED = "orig_saved"
    const val ORIG_PEAK = "orig_peak"
    const val ORIG_MIN = "orig_min"
    const val GM_APPLIED = "gm_applied"
}

class Prefs private constructor(ctx: Context) {
    private val sp = ctx.getSharedPreferences("wstrap_prefs", Context.MODE_PRIVATE)
    private val bools = mutableStateMapOf<String, Boolean>()
    private val ints = mutableStateMapOf<String, Int>()
    private val strings = mutableStateMapOf<String, String>()

    init {
        for ((k, v) in sp.all) {
            when (v) {
                is Boolean -> bools[k] = v
                is Int -> ints[k] = v
                is String -> strings[k] = v
            }
        }
    }

    fun bool(key: String, def: Boolean = false): Boolean = bools[key] ?: def
    fun int(key: String, def: Int = 0): Int = ints[key] ?: def
    fun str(key: String, def: String = ""): String = strings[key] ?: def

    fun setBool(key: String, v: Boolean) {
        bools[key] = v
        sp.edit().putBoolean(key, v).apply()
    }

    fun setInt(key: String, v: Int) {
        ints[key] = v
        sp.edit().putInt(key, v).apply()
    }

    fun setStr(key: String, v: String) {
        strings[key] = v
        sp.edit().putString(key, v).apply()
    }

    companion object {
        @Volatile
        private var inst: Prefs? = null

        fun get(ctx: Context): Prefs =
            inst ?: synchronized(this) {
                inst ?: Prefs(ctx.applicationContext).also { inst = it }
            }
    }
}
