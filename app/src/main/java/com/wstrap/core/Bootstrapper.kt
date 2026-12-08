package com.wstrap.core

import android.content.Context
import android.content.Intent
import com.wstrap.WatchService

object Bootstrapper {

    fun isRobloxInstalled(ctx: Context): Boolean {
        return ctx.packageManager.getLaunchIntentForPackage(
            Tweaks.ROBLOX
        ) != null
    }

    fun effectiveHz(
        prefs: Prefs,
        rates: List<Int>
    ): Int {
        val mode = prefs.int(K.HZ_MODE, -1)

        return if (mode > 0) {
            mode
        } else {
            rates.maxOrNull() ?: 60
        }
    }

    fun effectiveFps(
        prefs: Prefs,
        rates: List<Int>
    ): Int {
        val mode = prefs.int(K.FPS_MODE, -1)

        return when {
            mode == 0 -> 0
            mode < 0 -> effectiveHz(prefs, rates)
            else -> mode
        }
    }

    /**
     * Собирает полный набор FastFlags.
     */
    fun buildFlags(
        prefs: Prefs,
        rates: List<Int>
    ): Map<String, Any> {

        val output = LinkedHashMap<String, Any>()

        // 1. Основной пользовательский набор.
        if (prefs.bool(K.USE_BASE_FASTFLAGS, true)) {
            output.putAll(FastFlagDefaults.flags)
        }

        // 2. Встроенные настройки WSTRAP.
        output.putAll(
            FlagCatalog.build(prefs)
        )

        // 3. FPS.
        val fps = effectiveFps(prefs, rates)

        if (fps > 0) {
            output["DFIntTaskSchedulerTargetFps"] = fps
        }

        // 4. Импортированный JSON.
        output.putAll(
            FastFlagCodec.fromStored(
                prefs.str(K.IMPORTED_FASTFLAGS_JSON)
            )
        )

        return output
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

        if (shizukuReady) {

            // Прошлые версии меняли разрешение всего телефона.
            // Если что-то осталось, возвращаем.
            if (prefs.bool(K.WM_APPLIED)) {
                Tweaks.restoreResolution(prefs, log)
            }

            // Чистим старый Game Mode downscale, который мог
            // остаться от прошлых версий или прошлого запуска.
            if (Tweaks.needsGameModeCleanup(prefs)) {
                Tweaks.resetGameMode(prefs, log)
            }

            if (prefs.bool(K.KILL_BG)) {
                Tweaks.killBackground(log)
            }

            // Сборка общего JSON.
            val flags = buildFlags(prefs, rates)

            log(
                "Подготовка FastFlags: ${flags.size} записей"
            )

            // Применение ядром FastStrap.
            val written = Tweaks.writeFlags(
                flags,
                log
            )

            if (!written) {
                log(
                    "ОСТАНОВКА: FastFlags не прошли проверку"
                )
                return
            }

            // FPS override FastStrap.
            val fps = effectiveFps(prefs, rates)

            Tweaks.setFpsOverride(
                enabled = fps > 0,
                log = log
            )

            var needWatch = fps > 0

            // Частота экрана.
            if (prefs.int(K.HZ_MODE, -1) != 0) {
                Tweaks.applyRefresh(
                    prefs,
                    effectiveHz(prefs, rates),
                    log
                )

                needWatch = true
            }

            // Game Mode и разрешение игры. Действует только
            // на Roblox, остальной телефон не затрагивается.
            val scale = prefs.int(K.DOWNSCALE, 100)

            if (prefs.bool(K.GAME_MODE) || scale in 30..95) {
                Tweaks.applyGameMode(
                    prefs,
                    fps,
                    scale,
                    log
                )

                needWatch = true
            }

            // Обязательно закрываем старый Roblox,
            // чтобы новый процесс прочитал настройки.
            Tweaks.forceStopRoblox(log)

            if (
                needWatch &&
                prefs.bool(K.AUTO_RESTORE, true)
            ) {
                WatchService.start(ctx)
            }

        } else {
            log(
                "Shizuku не готов: запуск без применения FastFlags"
            )
        }

        val intent = ctx.packageManager.getLaunchIntentForPackage(
            Tweaks.ROBLOX
        )

        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(intent)

            log("Roblox запущен")
        }
    }
}
