package com.wstrap.core

import android.content.Context
import android.content.Intent
import com.wstrap.WatchService

object Bootstrapper {

    fun isRobloxInstalled(ctx: Context): Boolean =
        ctx.packageManager.getLaunchIntentForPackage(Tweaks.ROBLOX) != null

    /** Частота, которую применим (или максимум экрана, если «не менять»). */
    fun effectiveHz(prefs: Prefs, rates: List<Int>): Int {
        val m = prefs.int(K.HZ_MODE, -1)
        return if (m > 0) m else (rates.maxOrNull() ?: 60)
    }

    /** Лимит FPS: 0 = не менять, «авто» = частота экрана. */
    fun effectiveFps(prefs: Prefs, rates: List<Int>): Int {
        val m = prefs.int(K.FPS_MODE, -1)
        return when {
            m == 0 -> 0
            m < 0 -> effectiveHz(prefs, rates)
            else -> m
        }
    }

    fun buildFlags(prefs: Prefs, rates: List<Int>): Map<String, Any> {
        val flags = LinkedHashMap<String, Any>(FlagCatalog.build(prefs))
        val fps = effectiveFps(prefs, rates)
        if (fps > 0) flags["DFIntTaskSchedulerTargetFps"] = fps
        return flags
    }

    suspend fun run(
        ctx: Context,
        prefs: Prefs,
        shizukuReady: Boolean,
        rates: List<Int>,
        log: (String) -> Unit
    ) {
        if (!isRobloxInstalled(ctx)) {
            log("Roblox не установлен")
            return
        }

        var needWatch = false

        if (shizukuReady) {
            if (prefs.bool(K.KILL_BG)) Tweaks.killBackground(log)

            if (prefs.int(K.HZ_MODE, -1) != 0) {
                Tweaks.applyRefresh(prefs, effectiveHz(prefs, rates), log)
                needWatch = true
            }
            if (prefs.bool(K.GAME_MODE)) {
                Tweaks.applyGameMode(prefs, effectiveFps(prefs, rates), log)
                needWatch = true
            }
            Tweaks.writeFlags(buildFlags(prefs, rates), log)

            if (needWatch && prefs.bool(K.AUTO_RESTORE, true)) {
                WatchService.start(ctx)
            }
        } else {
            log("Shizuku не готов, запускаю без твиков")
        }

        val intent = ctx.packageManager.getLaunchIntentForPackage(Tweaks.ROBLOX)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(intent)
            log("Roblox запущен")
        }
    }
}
