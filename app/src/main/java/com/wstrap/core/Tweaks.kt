package com.wstrap.core

import android.util.Base64
import org.json.JSONObject

object Tweaks {
    const val ROBLOX = "com.roblox.client"

    private const val FLAG_DIR = "/sdcard/Android/data/$ROBLOX/files"

    // Эксперимент: пишем сразу в оба вероятных места
    private val FLAG_FILES = listOf(
        "$FLAG_DIR/ClientSettings/ClientAppSettings.json",
        "$FLAG_DIR/ClientAppSettings.json"
    )

    private fun brief(r: ShellResult): String =
        if (r.ok) "ok" else (r.err.ifBlank { r.out }.lineSequence().firstOrNull() ?: "ошибка ${r.code}")

    // ---------- Частота экрана ----------

    suspend fun applyRefresh(prefs: Prefs, hz: Int, log: (String) -> Unit) {
        if (!prefs.bool(K.ORIG_SAVED)) {
            val peak = ShizukuShell.run("settings get system peak_refresh_rate").out.ifBlank { "null" }
            val min = ShizukuShell.run("settings get system min_refresh_rate").out.ifBlank { "null" }
            prefs.setStr(K.ORIG_PEAK, peak)
            prefs.setStr(K.ORIG_MIN, min)
            prefs.setBool(K.ORIG_SAVED, true)
        }
        val a = ShizukuShell.run("settings put system peak_refresh_rate ${hz}.0")
        val b = ShizukuShell.run("settings put system min_refresh_rate ${hz}.0")
        log("Экран $hz Гц: peak ${brief(a)}, min ${brief(b)}")
    }

    suspend fun restoreRefresh(prefs: Prefs, log: (String) -> Unit) {
        if (!prefs.bool(K.ORIG_SAVED)) return
        val pairs = listOf(
            "peak_refresh_rate" to K.ORIG_PEAK,
            "min_refresh_rate" to K.ORIG_MIN
        )
        for ((key, saved) in pairs) {
            val v = prefs.str(saved, "null")
            val r = if (v == "null") {
                ShizukuShell.run("settings delete system $key")
            } else {
                ShizukuShell.run("settings put system $key $v")
            }
            log("Возврат $key: ${brief(r)}")
        }
        prefs.setBool(K.ORIG_SAVED, false)
    }

    // ---------- Game Mode ----------

    suspend fun applyGameMode(prefs: Prefs, fps: Int, log: (String) -> Unit) {
        val scale = prefs.int(K.DOWNSCALE, 100)
        val sb = StringBuilder("cmd game set --mode 2")
        if (scale in 30..95) sb.append(" --downscale ${scale / 100.0}")
        if (fps in listOf(30, 45, 60, 90, 120)) sb.append(" --fps $fps")
        sb.append(" $ROBLOX")

        var r = ShizukuShell.run(sb.toString())
        if (!r.ok) {
            r = ShizukuShell.run("cmd game mode performance $ROBLOX")
        }
        prefs.setBool(K.GM_APPLIED, true)
        log("Game Mode: ${brief(r)}")
    }

    // ---------- Фон ----------

    suspend fun killBackground(log: (String) -> Unit) {
        val r = ShizukuShell.run("am kill-all")
        log("Закрытие фона: ${brief(r)}")
    }

    // ---------- Флаги ----------

    suspend fun writeFlags(flags: Map<String, Any>, log: (String) -> Unit) {
        if (flags.isEmpty()) {
            clearFlags(log)
            return
        }
        // Значения пишем строками ("True", "4"), как в популярных списках флагов
        val obj = JSONObject()
        for ((k, v) in flags) {
            obj.put(k, if (v is Boolean) (if (v) "True" else "False") else v.toString())
        }
        val json = obj.toString(2)
        val b64 = Base64.encodeToString(json.toByteArray(), Base64.NO_WRAP)
        for (path in FLAG_FILES) {
            val dir = path.substringBeforeLast('/')
            val r = ShizukuShell.run("mkdir -p '$dir' && echo '$b64' | base64 -d > '$path'")
            log("Флаги (${flags.size}) → ${path.removePrefix("/sdcard/Android/data/")}: ${brief(r)}")
        }
    }

    suspend fun clearFlags(log: (String) -> Unit) {
        val files = FLAG_FILES.joinToString(" ") { "'$it'" }
        val r = ShizukuShell.run("rm -f $files")
        log("Флаги сброшены: ${brief(r)}")
    }

    // ---------- Слежение ----------

    suspend fun isRobloxRunning(): Boolean {
        val r = ShizukuShell.run("pidof $ROBLOX")
        return r.ok && r.out.isNotBlank()
    }

    suspend fun restoreAll(prefs: Prefs, log: (String) -> Unit) {
        restoreRefresh(prefs, log)
        if (prefs.bool(K.GM_APPLIED)) {
            val r = ShizukuShell.run("cmd game reset $ROBLOX")
            prefs.setBool(K.GM_APPLIED, false)
            log("Сброс Game Mode: ${brief(r)}")
        }
    }
}
