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
import com.wstrap.core.FlagChoice
import com.wstrap.core.FlagToggle
import com.wstrap.core.Prefs
import com.wstrap.ui.theme.Ws

@Composable
fun GraphicsScreen(vm: MainViewModel) {
    val prefs = vm.prefs
    val ready = vm.shizuku == ShizukuStatus.READY

    TabColumn {
        ScreenHeader("Графика", "Флаги Roblox обычным языком")

        WsCard {
            CardTitle("Как это работает")
            Note("Roblox применяет только флаги из своего белого списка, остальные игнорирует. Раздел «Из белого списка» имеет больше всего шансов сработать. «Набор из Bloxstrap» и «Экспериментальные» почти целиком вне списка: на ПК они не действуют, как ведёт себя Android, неизвестно. Всё применяется при запуске через WSTRAP. Тумблеры с ⚠ включай по одному: они могут сломать игру.")
        }

        WsCard {
            CardTitle("Из белого списка")
            ToggleList(FlagCatalog.allowedToggles, prefs)
            Spacer(Modifier.height(12.dp))
            ChoiceList(FlagCatalog.allowedChoices, prefs)
        }

        WsCard {
            CardTitle("Набор из Bloxstrap (ПК)")
            Note("Флаги из присланного JSON, сгруппированные по смыслу. В белом списке из них только Vulkan, остальное на ПК игнорируется.")
            Spacer(Modifier.height(6.dp))
            ToggleList(FlagCatalog.bloxToggles, prefs)
        }

        WsCard {
            CardTitle("Экспериментальные")
            Note("Названия взяты из популярных списков. Могут не делать ничего.")
            Spacer(Modifier.height(6.dp))
            ToggleList(FlagCatalog.expToggles, prefs)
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

@Composable
private fun ToggleList(list: List<FlagToggle>, prefs: Prefs) {
    list.forEachIndexed { i, f ->
        if (i > 0) WsDivider()
        ToggleRow(f.title, f.desc, prefs.bool(f.id)) { prefs.setBool(f.id, it) }
    }
}

@Composable
private fun ChoiceList(list: List<FlagChoice>, prefs: Prefs) {
    list.forEachIndexed { i, c ->
        if (i > 0) Spacer(Modifier.height(16.dp))
        Text(c.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Text(c.desc, fontSize = 12.sp, color = Ws.p.dim)
        Spacer(Modifier.height(8.dp))
        ChipRow(
            items = c.labels.mapIndexed { idx, label -> label to idx },
            selected = prefs.int(c.id, 0),
            onSelect = { prefs.setInt(c.id, it) }
        )
    }
}
