
package com.wstrap

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wstrap.core.Bootstrapper
import com.wstrap.core.DisplayInfo
import com.wstrap.core.FastFlagCodec
import com.wstrap.core.K
import com.wstrap.core.Prefs
import com.wstrap.core.ShizukuShell
import com.wstrap.core.Tweaks
import com.wstrap.ui.theme.FontStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ShizukuStatus {
    OFF,
    NEED_PERMISSION,
    READY
}

class MainViewModel(app: Application) :
    AndroidViewModel(app) {

    val prefs: Prefs = Prefs.get(app)

    val rates: List<Int> = DisplayInfo.rates(app)

    val logs = mutableStateListOf<String>()

    var shizuku by mutableStateOf(ShizukuStatus.OFF)
        private set

    var busy by mutableStateOf(false)
        private set

    var robloxInstalled by mutableStateOf(false)
        private set

    var fontMessage by mutableStateOf("")
        private set

    var fastFlagMessage by mutableStateOf("")
        private set

    private val onBinder =
        Shizuku.OnBinderReceivedListener {
            refresh()
        }

    private val onDead =
        Shizuku.OnBinderDeadListener {
            refresh()
        }

    private val onPerm =
        Shizuku.OnRequestPermissionResultListener { _, _ ->
            refresh()
        }

    init {
        Shizuku.addBinderReceivedListenerSticky(onBinder)
        Shizuku.addBinderDeadListener(onDead)
        Shizuku.addRequestPermissionResultListener(onPerm)

        refresh()
    }

    override fun onCleared() {
        Shizuku.removeBinderReceivedListener(onBinder)
        Shizuku.removeBinderDeadListener(onDead)
        Shizuku.removeRequestPermissionResultListener(onPerm)

        super.onCleared()
    }

    fun refresh() {
        shizuku = try {
            if (!Shizuku.pingBinder()) {
                ShizukuStatus.OFF
            } else if (
                Shizuku.checkSelfPermission() ==
                PackageManager.PERMISSION_GRANTED
            ) {
                ShizukuStatus.READY
            } else {
                ShizukuStatus.NEED_PERMISSION
            }
        } catch (_: Throwable) {
            ShizukuStatus.OFF
        }

        robloxInstalled =
            Bootstrapper.isRobloxInstalled(
                getApplication<Application>()
            )
    }

    fun log(msg: String) {
        val time = SimpleDateFormat(
            "HH:mm:ss",
            Locale.getDefault()
        ).format(Date())

        logs.add(0, "$time  $msg")

        while (logs.size > 60) {
            logs.removeAt(logs.lastIndex)
        }
    }

    fun requestShizukuPermission() {
        try {
            if (Shizuku.pingBinder()) {
                Shizuku.requestPermission(1001)
            }
        } catch (t: Throwable) {
            log("Shizuku: ${t.message}")
        }
    }

    fun openShizuku() {
        val app = getApplication<Application>()

        val intent = app.packageManager
            .getLaunchIntentForPackage(
                "moe.shizuku.privileged.api"
            )

        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            app.startActivity(intent)
        } else {
            log("Shizuku не установлен")
        }
    }

    // ---------- Запуск Roblox ----------

    fun play() {
        if (busy) return

        viewModelScope.launch {
            busy = true

            try {
                Bootstrapper.run(
                    getApplication<Application>(),
                    prefs,
                    shizuku == ShizukuStatus.READY,
                    rates
                ) {
                    log(it)
                }
            } catch (t: Throwable) {
                log("Ошибка запуска: ${t.message}")
            } finally {
                busy = false
            }
        }
    }

    // ---------- Восстановление ----------

    fun restoreNow() {
        viewModelScope.launch {
            if (!ShizukuShell.isReady()) {
                log("Shizuku не готов")
                return@launch
            }

            Tweaks.restoreAll(prefs) {
                log(it)
            }

            log("Настройки восстановлены")
        }
    }

    // ---------- Запись FastFlags ----------

    fun writeFlagsNow() {
        viewModelScope.launch {
            if (!ShizukuShell.isReady()) {
                log("Shizuku не готов")
                return@launch
            }

            val flags = Bootstrapper.buildFlags(
                prefs,
                rates
            )

            val written = Tweaks.writeFlags(flags) {
                log(it)
            }

            if (written) {
                Tweaks.forceStopRoblox {
                    log(it)
                }

                log(
                    "Набор FastFlags применён: ${flags.size}"
                )
            }
        }
    }

    // ---------- Удаление FastFlags ----------

    fun clearFlagsNow() {
        viewModelScope.launch {
            if (!ShizukuShell.isReady()) {
                log("Shizuku не готов")
                return@launch
            }

            val cleared = Tweaks.clearFlags {
                log(it)
            }

            if (cleared) {
                Tweaks.forceStopRoblox {
                    log(it)
                }
            }
        }
    }

    // ---------- Импорт JSON ----------

    fun importFastFlags(uri: Uri) {
        viewModelScope.launch {
            fastFlagMessage = "Чтение JSON..."

            try {
                val source = withContext(Dispatchers.IO) {
                    readFastFlagFile(uri)
                }

                val result = withContext(Dispatchers.Default) {
                    FastFlagCodec.parse(source)
                }

                prefs.setStr(
                    K.IMPORTED_FASTFLAGS_JSON,
                    FastFlagCodec.toJson(result.flags)
                )

                fastFlagMessage = buildString {
                    append("Успешно импортировано: ")
                    append(result.flags.size)

                    if (result.skipped.isNotEmpty()) {
                        append("\nПропущено: ")
                        append(result.skipped.size)

                        result.skipped.take(5).forEach {
                            append("\n• ")
                            append(it)
                        }

                        if (result.skipped.size > 5) {
                            append(
                                "\nИ ещё ${result.skipped.size - 5}"
                            )
                        }
                    }
                }

                log(
                    "JSON импортирован: ${result.flags.size} " +
                        "флагов, пропущено ${result.skipped.size}"
                )

            } catch (t: Throwable) {
                val message =
                    t.message ?: t.javaClass.simpleName

                fastFlagMessage = "Ошибка: $message"

                log("Ошибка импорта JSON: $message")
            }
        }
    }

    private fun readFastFlagFile(uri: Uri): String {
        val resolver =
            getApplication<Application>().contentResolver

        val input = resolver.openInputStream(uri)
            ?: throw IllegalArgumentException(
                "Не удалось открыть файл"
            )

        val output = ByteArrayOutputStream()

        input.use { stream ->
            val buffer = ByteArray(8192)

            while (true) {
                val count = stream.read(buffer)

                if (count < 0) break

                if (
                    output.size() + count >
                    FastFlagCodec.MAX_JSON_BYTES
                ) {
                    throw IllegalArgumentException(
                        "Файл больше 1 МБ"
                    )
                }

                output.write(buffer, 0, count)
            }
        }

        return String(
            output.toByteArray(),
            Charsets.UTF_8
        )
    }

    fun clearImportedFastFlags() {
        prefs.setStr(
            K.IMPORTED_FASTFLAGS_JSON,
            ""
        )

        fastFlagMessage = "Импортированный набор очищен"

        log("Импортированные FastFlags удалены")
    }

    // ---------- Шрифты ----------

    fun importFont(uri: Uri) {
        viewModelScope.launch {
            val app = getApplication<Application>()

            val success = withContext(Dispatchers.IO) {
                FontStore.import(app, uri)
            }

            if (success) {
                prefs.setInt(
                    K.FONT_VER,
                    prefs.int(K.FONT_VER, 0) + 1
                )

                fontMessage = "Шрифт применён"
            } else {
                fontMessage =
                    "Не удалось импортировать .ttf/.otf"
            }
        }
    }

    fun resetFont() {
        FontStore.reset(
            getApplication<Application>()
        )

        prefs.setInt(
            K.FONT_VER,
            prefs.int(K.FONT_VER, 0) + 1
        )

        fontMessage = "Системный шрифт восстановлен"
    }
}
