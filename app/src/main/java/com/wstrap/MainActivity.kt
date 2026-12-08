package com.wstrap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.wstrap.core.K
import com.wstrap.core.Prefs
import com.wstrap.core.ShizukuShell
import com.wstrap.core.Tweaks
import com.wstrap.ui.WstrapApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WstrapApp(vm) }
    }

    override fun onResume() {
        super.onResume()
        vm.refresh()
        rescueDisplay()
    }

    /**
     * Если прошлая версия WSTRAP изменила размер и dpi всего экрана,
     * возвращаем их при открытии приложения.
     */
    private fun rescueDisplay() {
        val prefs = Prefs.get(applicationContext)

        if (!prefs.bool(K.WM_APPLIED)) return

        CoroutineScope(Dispatchers.IO).launch {
            if (!ShizukuShell.isReady()) return@launch

            Tweaks.restoreResolution(prefs) { }
        }
    }
}
