package com.wstrap.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wstrap.MainViewModel
import com.wstrap.core.Bootstrapper
import com.wstrap.core.K

@Composable
fun FpsScreen(vm: MainViewModel) {
    val prefs = vm.prefs
    val maxHz = vm.rates.maxOrNull() ?: 60

    TabColumn {
        ScreenHeader("FPS и экран", "Частота, лимит и нагрузка на телефон")

        // Частота экрана
        WsCard {
            CardTitle("Частота экрана")
            val items = buildList<Pair<String, Int>> {
                add("Не менять" to 0)
                add("Максимум ($maxHz Гц)" to -1)
                vm.rates.forEach { add("$it Гц" to it) }
            }
            ChipRow(items, prefs.int(K.HZ_MODE, -1)) { prefs.setInt(K.HZ_MODE, it) }
            Spacer(Modifier.height(8.dp))
            Note("На время игры частота фиксируется, после игры возвращается как была.")
        }

        // Лимит FPS
        WsCard {
            CardTitle("Лимит FPS")
            val items = listOf(
                "Не менять" to 0,
                "Авто ($maxHz)" to -1,
                "30" to 30,
                "60" to 60,
                "90" to 90,
                "120" to 120,
                "144" to 144
            )
            ChipRow(items, prefs.int(K.FPS_MODE, -1)) { prefs.setInt(K.FPS_MODE, it) }
            Spacer(Modifier.height(8.dp))
            val fps = Bootstrapper.effectiveFps(prefs, vm.rates)
            Text(
                if (fps == 0) "Сейчас: лимит не трогаем" else "Сейчас получится: $fps FPS",
                fontSize = 14.sp
            )
            Spacer(Modifier.height(4.dp))
            Note("Авто: лимит равен частоте экрана (90 Гц = 90 FPS). Лимит идёт флагом Roblox и через Game Mode, результат зависит от телефона и версии игры.")
        }

        // Game Mode
        WsCard {
            CardTitle("Game Mode")
            ToggleRow(
                "Режим производительности",
                "Просит Android отдать игре максимум ресурсов (Android 12+).",
                prefs.bool(K.GAME_MODE)
            ) { prefs.setBool(K.GAME_MODE, it) }
        }

        // Разрешение
        WsCard {
            CardTitle("Разрешение")
            val items = listOf(
                "100%" to 100, "90%" to 90, "80%" to 80,
                "70%" to 70, "60%" to 60, "50%" to 50
            )
            ChipRow(items, prefs.int(K.DOWNSCALE, 100)) { prefs.setInt(K.DOWNSCALE, it) }
            Spacer(Modifier.height(8.dp))
            Note("На время игры уменьшается разрешение экрана телефона, Roblox занимает весь экран. Меньше разрешение даёт больше FPS, но картинка мягче. Размер интерфейса не меняется. После игры разрешение возвращается само, даже если автовозврат ниже выключен.")
        }

        // Перед и после
        WsCard {
            CardTitle("До и после игры")
            ToggleRow(
                "Закрывать фоновые приложения",
                "Освобождает память перед запуском.",
                prefs.bool(K.KILL_BG)
            ) { prefs.setBool(K.KILL_BG, it) }
            WsDivider()
            ToggleRow(
                "Возвращать настройки после игры",
                "Служба следит за Roblox и вернёт частоту и Game Mode.",
                prefs.bool(K.AUTO_RESTORE, true)
            ) { prefs.setBool(K.AUTO_RESTORE, it) }
            Spacer(Modifier.height(10.dp))
            WsButton("Вернуть частоту, разрешение и режим сейчас", Modifier.fillMaxWidth(), primary = false) {
                vm.restoreNow()
            }
        }
    }
}
