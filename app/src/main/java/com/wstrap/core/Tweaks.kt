package com.wstrap.core

import android.util.Base64
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

object Tweaks {

    const val ROBLOX = "com.roblox.client"

    private const val FLAG_PATH =
        "/data/local/tmp/ClientAppSettings.json"

    private const val TEMP_PATH =
        "/data/local/tmp/ClientAppSettings.json.new"

    private const val FPS_PROPERTY =
        "debug.graphics.game_default_frame_rate.disabled"

    // Флаг одноразовой полной очистки старого Game Mode downscale.
    private const val GM_CLEAN_V2 = "gm_clean_v2"

    // Старые файлы предыдущей реализации WSTRAP.
    private val LEGACY_PATHS = listOf(
        "/sdcard/Android/data/$ROBLOX/files/ClientSettings/ClientAppSettings.json",
        "/sdcard/Android/data/$ROBLOX/files/ClientAppSettings.json"
    )

    private val SIZE_PHYSICAL = Regex("""Physical size:\s*(\d+)x(\d+)""")
    private val SIZE_OVERRIDE = Regex("""Override size:\s*(\d+)x(\d+)""")
    private val DENSITY_PHYSICAL = Regex("""Physical density:\s*(\d+)""")
    private val DENSITY_OVERRIDE = Regex("""Override density:\s*(\d+)""")

    private fun brief(result: ShellResult): String {
        if (result.ok) return "ok"

        return (result.err.ifBlank { result.out })
            .lineSequence()
            .firstOrNull()
            ?.ifBlank { "ошибка ${result.code}" }
            ?: "ошибка ${result.code}"
    }

    // ---------- Частота экрана ----------

    suspend fun applyRefresh(
        prefs: Prefs,
        hz: Int,
        log: (String) -> Unit
    ) {
        if (!prefs.bool(K.ORIG_SAVED)) {
            val peak = ShizukuShell.run(
                "settings get system peak_refresh_rate"
            ).out.ifBlank { "null" }

            val min = ShizukuShell.run(
                "settings get system min_refresh_rate"
            ).out.ifBlank { "null" }

            prefs.setStr(K.ORIG_PEAK, peak)
            prefs.setStr(K.ORIG_MIN, min)
            prefs.setBool(K.ORIG_SAVED, true)
        }

        val a = ShizukuShell.run(
            "settings put system peak_refresh_rate ${hz}.0"
        )

        val b = ShizukuShell.run(
            "settings put system min_refresh_rate ${hz}.0"
        )

        log("Экран $hz Гц: peak ${brief(a)}, min ${brief(b)}")
    }

    suspend fun restoreRefresh(
        prefs: Prefs,
        log: (String) -> Unit
    ) {
        if (!prefs.bool(K.ORIG_SAVED)) return

        val pairs = listOf(
            "peak_refresh_rate" to K.ORIG_PEAK,
            "min_refresh_rate" to K.ORIG_MIN
        )

        for ((key, savedKey) in pairs) {
            val value = prefs.str(savedKey, "null")

            val result = if (value == "null") {
                ShizukuShell.run(
                    "settings delete system $key"
                )
            } else {
                ShizukuShell.run(
                    "settings put system $key $value"
                )
            }

            log("Возврат $key: ${brief(result)}")
        }

        prefs.setBool(K.ORIG_SAVED, false)
    }

    // ---------- Разрешение экрана (wm size / wm density) ----------

    private fun even(value: Double): Int = (value.roundToInt() / 2) * 2

    /**
     * Уменьшает разрешение экрана на время игры.
     * Плотность уменьшается в той же пропорции, чтобы размер
     * интерфейса в dp не менялся. Оригинальные значения
     * сохраняются и возвращаются в restoreResolution.
     */
    suspend fun applyResolution(
        prefs: Prefs,
        percent: Int,
        log: (String) -> Unit
    ): Boolean {
        if (percent !in 40..99) return false

        val sizeOut = ShizukuShell.run("wm size").out
        val densityOut = ShizukuShell.run("wm density").out

        val physical = SIZE_PHYSICAL.find(sizeOut)

        val physDensity = DENSITY_PHYSICAL
            .find(densityOut)
            ?.groupValues
            ?.get(1)
            ?.toIntOrNull()

        if (physical == null || physDensity == null) {
            log("Разрешение: не удалось прочитать размер экрана")
            return false
        }

        val physW = physical.groupValues[1].toInt()
        val physH = physical.groupValues[2].toInt()

        // Сохраняем оригинал только один раз.
        if (!prefs.bool(K.WM_APPLIED)) {
            val origSize = SIZE_OVERRIDE.find(sizeOut)
                ?.let { "${it.groupValues[1]}x${it.groupValues[2]}" }
                ?: "null"

            val origDensity = DENSITY_OVERRIDE.find(densityOut)
                ?.groupValues
                ?.get(1)
                ?: "null"

            prefs.setStr(K.WM_ORIG_SIZE, origSize)
            prefs.setStr(K.WM_ORIG_DENSITY, origDensity)
            prefs.setBool(K.WM_APPLIED, true)
        }

        val newW = even(physW * percent / 100.0)
        val newH = even(physH * percent / 100.0)

        val newDensity = (physDensity * percent / 100.0)
            .roundToInt()
            .coerceAtLeast(120)

        val sizeResult = ShizukuShell.run("wm size ${newW}x${newH}")
        val densityResult = ShizukuShell.run("wm density $newDensity")

        log(
            "Разрешение $percent%: ${newW}x${newH}, " +
                "dpi $newDensity (size ${brief(sizeResult)}, " +
                "dpi ${brief(densityResult)})"
        )

        if (!sizeResult.ok) {
            restoreResolution(prefs, log)
            return false
        }

        return true
    }

    suspend fun restoreResolution(
        prefs: Prefs,
        log: (String) -> Unit
    ) {
        if (!prefs.bool(K.WM_APPLIED)) return

        val size = prefs.str(K.WM_ORIG_SIZE, "null")
        val density = prefs.str(K.WM_ORIG_DENSITY, "null")

        val a = ShizukuShell.run(
            if (size == "null") "wm size reset" else "wm size $size"
        )

        val b = ShizukuShell.run(
            if (density == "null") "wm density reset"
            else "wm density $density"
        )

        // Флаг снимаем только если всё вернулось.
        if (a.ok && b.ok) {
            prefs.setBool(K.WM_APPLIED, false)
        }

        log("Возврат разрешения: size ${brief(a)}, dpi ${brief(b)}")
    }

    // ---------- FPS override FastStrap ----------

    suspend fun setFpsOverride(
        enabled: Boolean,
        log: (String) -> Unit
    ) {
        val expected = enabled.toString()

        val result = ShizukuShell.run(
            "setprop $FPS_PROPERTY $expected"
        )

        val actual = ShizukuShell.run(
            "getprop $FPS_PROPERTY"
        ).out.trim()

        if (actual.equals(expected, ignoreCase = true)) {
            log(
                "FastStrap FPS override: " +
                    if (enabled) "ON" else "OFF"
            )
        } else {
            log(
                "FPS override не подтверждён: " +
                    "${brief(result)}, значение=$actual"
            )
        }
    }

    // ---------- Game Mode ----------

    /**
     * Нужна ли очистка старого Game Mode: либо прошлый запуск
     * не восстановил настройки, либо очистка ещё ни разу не делалась.
     */
    fun needsGameModeCleanup(prefs: Prefs): Boolean =
        prefs.bool(K.GM_APPLIED) || !prefs.bool(GM_CLEAN_V2)

    /**
     * Полный сброс Game Mode для Roblox, включая старый downscale.
     * Недостаточно одного "cmd game reset": режим Performance
     * остаётся выбранным, и масштаб может держаться.
     */
    suspend fun resetGameMode(
        prefs: Prefs,
        log: (String) -> Unit
    ) {
        // 1. Явно отключаем downscale и лимит FPS в override.
        val a = ShizukuShell.run(
            "cmd game set --mode 2 --downscale disable " +
                "--fps disable $ROBLOX"
        )

        // 2. Удаляем override.
        val b = ShizukuShell.run("cmd game reset $ROBLOX")

        // 3. Возвращаем стандартный режим, это снимает compat scale.
        val c = ShizukuShell.run("cmd game mode standard $ROBLOX")

        prefs.setBool(K.GM_APPLIED, false)
        prefs.setBool(GM_CLEAN_V2, true)

        log(
            "Сброс Game Mode: set ${brief(a)}, " +
                "reset ${brief(b)}, standard ${brief(c)}"
        )

        // Диагностика: что осталось в конфигурации.
        val cfg = ShizukuShell.run("cmd game list-configs $ROBLOX")

        val cfgText = (cfg.out.ifBlank { cfg.err })
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(4)
            .joinToString(" | ")
            .ifBlank { "пусто" }

        log("Game configs: $cfgText")
    }

    suspend fun applyGameMode(
        prefs: Prefs,
        fps: Int,
        log: (String) -> Unit
    ) {
        val command = StringBuilder(
            "cmd game set --mode 2 --downscale disable"
        )

        if (fps in listOf(30, 45, 60, 90, 120)) {
            command.append(" --fps $fps")
        }

        command.append(" $ROBLOX")

        var result = ShizukuShell.run(command.toString())

        if (!result.ok) {
            result = ShizukuShell.run(
                "cmd game mode performance $ROBLOX"
            )
        }

        prefs.setBool(K.GM_APPLIED, true)

        log("Game Mode: ${brief(result)}")
    }

    // ---------- Фон ----------

    suspend fun killBackground(log: (String) -> Unit) {
        val result = ShizukuShell.run("am kill-all")
        log("Закрытие фона: ${brief(result)}")
    }

    // ---------- ЯДРО FASTSTRAP INJECTOR ----------

    /**
     * Записывает ClientAppSettings.json в /data/local/tmp.
     *
     * Последовательность:
     * 1. JSON -> Base64.
     * 2. Создание временного файла.
     * 3. Base64 decode.
     * 4. chmod 0644.
     * 5. Атомарный mv.
     * 6. Удаление старых файлов WSTRAP.
     * 7. Чтение результата и проверка содержимого.
     */
    suspend fun writeFlags(
        flags: Map<String, Any>,
        log: (String) -> Unit
    ): Boolean {
        if (flags.isEmpty()) {
            return clearFlags(log)
        }

        val json = FastFlagCodec.toJson(flags)

        val encoded = Base64.encodeToString(
            json.toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )

        val legacy = LEGACY_PATHS.joinToString(" ") {
            "'$it'"
        }

        val command = """
            mkdir -p '/data/local/tmp' &&
            printf '%s' '$encoded' | base64 -d > '$TEMP_PATH' &&
            chmod 0644 '$TEMP_PATH' &&
            mv -f '$TEMP_PATH' '$FLAG_PATH' &&
            chmod 0644 '$FLAG_PATH' &&
            rm -f $legacy
        """.trimIndent()

        val write = ShizukuShell.run(command)

        if (!write.ok) {
            log(
                "FastStrap injector: ошибка записи: ${brief(write)}"
            )
            return false
        }

        // Проверяем существование и читаемость файла.
        val read = ShizukuShell.run(
            "test -r '$FLAG_PATH' && cat '$FLAG_PATH'"
        )

        if (!read.ok) {
            log(
                "FastFlags записаны, но чтение не удалось: " +
                    brief(read)
            )
            return false
        }

        val actual = try {
            FastFlagCodec.parse(read.out).flags
        } catch (e: Exception) {
            log(
                "Ошибка проверки JSON: ${e.message}"
            )
            return false
        }

        if (!FastFlagCodec.equivalent(flags, actual)) {
            log(
                "FastFlags: содержимое после записи отличается!"
            )
            return false
        }

        log(
            "FastStrap injector: SUCCESS\n" +
                "Флагов: ${actual.size}\n" +
                "Файл: $FLAG_PATH"
        )

        return true
    }

    // ---------- Просмотр файла ----------

    suspend fun viewFlags(
        log: (String) -> Unit
    ) {
        val result = ShizukuShell.run(
            "if [ -f '$FLAG_PATH' ]; then " +
                "cat '$FLAG_PATH'; " +
                "else echo 'NO_FLAGS_FILE'; fi"
        )

        if (result.ok) {
            log(
                "ClientAppSettings.json:\n${result.out}"
            )
        } else {
            log("Просмотр FastFlags: ${brief(result)}")
        }
    }

    // ---------- Удаление файла ----------

    suspend fun clearFlags(
        log: (String) -> Unit
    ): Boolean {
        val paths = (
            listOf(FLAG_PATH, TEMP_PATH) + LEGACY_PATHS
        ).joinToString(" ") {
            "'$it'"
        }

        val result = ShizukuShell.run(
            "rm -f $paths"
        )

        if (result.ok) {
            log("FastFlags удалены")
            return true
        }

        log("Ошибка удаления FastFlags: ${brief(result)}")
        return false
    }

    // ---------- Перезапуск Roblox ----------

    suspend fun forceStopRoblox(
        log: (String) -> Unit
    ) {
        val result = ShizukuShell.run(
            "am force-stop $ROBLOX"
        )

        log("Roblox force-stop: ${brief(result)}")
    }

    // ---------- Проверка процесса ----------

    suspend fun isRobloxRunning(): Boolean {
        val result = ShizukuShell.run(
            "pidof $ROBLOX"
        )

        return result.ok && result.out.isNotBlank()
    }

    // ---------- Полное восстановление ----------

    suspend fun restoreAll(
        prefs: Prefs,
        log: (String) -> Unit
    ) {
        // Сначала возвращаем экран.
        restoreResolution(prefs, log)

        restoreRefresh(prefs, log)

        // Поведение соответствует fpsOffScript FastStrap.
        setFpsOverride(false, log)

        // Game Mode сбрасываем всегда, чтобы не оставался
        // старый downscale.
        resetGameMode(prefs, log)

        // Compat scale применяется при старте процесса,
        // поэтому Roblox нужно закрыть.
        delay(300)
        forceStopRoblox(log)
    }
}
