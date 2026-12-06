package com.wstrap.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wstrap.MainViewModel
import com.wstrap.ShizukuStatus
import com.wstrap.core.FlagCatalog
import com.wstrap.ui.theme.Ws

@Composable
fun GraphicsScreen(vm: MainViewModel) {
    val p = Ws.p
    val prefs = vm.prefs
    val ready = vm.shizuku == ShizukuStatus.READY

    TabColumn {
        ScreenHeader("Графика", "Флаги Roblox обычным языком")

        WsCard {
            CardTitle("Это эксперимент")
            Note("Названия флагов взяты из ПК-версии. Читает ли их Android-версия Roblox, заранее неизвестно, часть может игнорироваться. Все тумблеры выключены по умолчанию. Применяются при запуске через WSTRAP. Проверяй по картинке и FPS.")
        }

        WsCard {
            CardTitle("Тумблеры")
            FlagCatalog.toggles.forEachIndexed { i, f ->
                if (i > 0) WsDivider()
                ToggleRow(f.title, f.desc, prefs.bool(f.id)) { prefs.setBool(f.id, it) }
            }
        }

        WsCard {
            CardTitle("Качество")
            FlagCatalog.choices.forEachIndexed { i, c ->
                if (i > 0) Spacer(Modifier.height(16.dp))
                Text(c.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(c.desc, fontSize = 12.sp, color = p.dim)
                Spacer(Modifier.height(8.dp))
                ChipRow(
                    items = c.labels.mapIndexed { idx, label -> label to idx },
                    selected = prefs.int(c.id, 0),
                    onSelect = { prefs.setInt(c.id, it) }
                )
            }
        }

        WsCard {
            CardTitle("Файл флагов")
            Row(Modifier.fillMaxWidth()) {
                WsButton("Записать сейчас", Modifier.weight(1f), enabled = ready) {
                    vm.writeFlagsNow()
                }
                Spacer(Modifier.width(10.dp))
                WsButton("Сбросить", Modifier.weight(1f), primary = false, enabled = ready) {
                    vm.clearFlagsNow()
                }
            }
            Spacer(Modifier.height(8.dp))
            Note(if (ready) "Результат записи смотри в журнале на главной." else "Нужен запущенный Shizuku с выданным доступом.")
        }
    }
}
