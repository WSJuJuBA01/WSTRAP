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
import com.wstrap.core.K
import com.wstrap.core.Prefs
import com.wstrap.core.ShizukuShell
import com.wstrap.core.Tweaks
import com.wstrap.ui.theme.FontStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ShizukuStatus { OFF, NEED_PERMISSION, READY }

class MainViewModel(app: Application) : AndroidViewModel(app) {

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

    private val onBinder = Shizuku.OnBinderReceivedListener { refresh() }
    private val onDead = Shizuku.OnBinderDeadListener { refresh() }
    private val onPerm = Shizuku.OnRequestPermissionResultListener { _, _ -> refresh() }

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
            } else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                ShizukuStatus.READY
            } else {
                ShizukuStatus.NEED_PERMISSION
            }
        } catch (t: Throwable) {
            ShizukuStatus.OFF
        }
        robloxInstalled = Bootstrapper.isRobloxInstalled(getApplication<Application>())
    }

    fun log(msg: String) {
        val t = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        logs.add(0, "$t  $msg")
        while (logs.size > 60) logs.removeAt(logs.lastIndex)
    }

    fun requestShizukuPermission() {
        try {
            if (Shizuku.pingBinder()) Shizuku.requestPermission(1001)
        } catch (t: Throwable) {
            log("Shizuku: ${t.message}")
        }
    }

    fun openShizuku() {
        val app = getApplication<Application>()
        val i = app.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
        if (i != null) {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            app.startActivity(i)
        } else {
            log("Shizuku не установлен")
        }
    }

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
                ) { log(it) }
            } catch (t: Throwable) {
                log("Ошибка: ${t.message}")
            } finally {
                busy = false
            }
        }
    }

    fun restoreNow() {
        viewModelScope.launch {
            if (!ShizukuShell.isReady()) {
                log("Shizuku не готов")
                return@launch
            }
            Tweaks.restoreAll(prefs) { log(it) }
            log("Настройки возвращены")
        }
    }

    fun writeFlagsNow() {
        viewModelScope.launch {
            if (!ShizukuShell.isReady()) {
                log("Shizuku не готов")
                return@launch
            }
            Tweaks.writeFlags(Bootstrapper.buildFlags(prefs, rates)) { log(it) }
        }
    }

    fun clearFlagsNow() {
        viewModelScope.launch {
            if (!ShizukuShell.isReady()) {
                log("Shizuku не готов")
                return@launch
            }
            Tweaks.clearFlags { log(it) }
        }
    }

    fun importFont(uri: Uri) {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val ok = withContext(Dispatchers.IO) { FontStore.import(app, uri) }
            if (ok) {
                prefs.setInt(K.FONT_VER, prefs.int(K.FONT_VER, 0) + 1)
                fontMessage = "Шрифт применён"
            } else {
                fontMessage = "Не вышло: файл не похож на .ttf или .otf"
            }
        }
    }

    fun resetFont() {
        FontStore.reset(getApplication<Application>())
        prefs.setInt(K.FONT_VER, prefs.int(K.FONT_VER, 0) + 1)
        fontMessage = "Вернули системный шрифт"
    }
}
