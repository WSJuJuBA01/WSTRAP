package com.wstrap.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wstrap.MainViewModel
import com.wstrap.core.K
import com.wstrap.ui.theme.AccentPresets
import com.wstrap.ui.theme.FontStore
import com.wstrap.ui.theme.Ws

@Composable
fun LookScreen(vm: MainViewModel) {
    val p = Ws.p
    val prefs = vm.prefs
    val ctx = LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importFont(uri)
    }

    TabColumn {
        ScreenHeader("Вид", "Цвета, анимации и шрифт")

        WsCard {
            CardTitle("Цвет акцента")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AccentPresets.forEachIndexed { i, (_, a1, a2) ->
                    val selected = prefs.int(K.ACCENT, 0) == i
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(a1, a2)))
                            .then(
                                if (selected) Modifier.border(3.dp, p.text, CircleShape) else Modifier
                            )
                            .clickable { prefs.setInt(K.ACCENT, i) }
                    )
                }
            }
        }

        WsCard {
            CardTitle("Интерфейс")
            ToggleRow(
                "Анимации",
                "Пульс кнопки, плавные переключения. Выключи для экономии батареи.",
                prefs.bool(K.ANIM, true)
            ) { prefs.setBool(K.ANIM, it) }
            WsDivider()
            ToggleRow(
                "AMOLED-чёрный фон",
                "Чистый чёрный фон для экранов OLED.",
                prefs.bool(K.AMOLED)
            ) { prefs.setBool(K.AMOLED, it) }
        }

        WsCard {
            CardTitle("Свой шрифт")
            val has = prefs.int(K.FONT_VER, 0) > 0 && FontStore.load(ctx) != null
            Text(if (has) "Свой шрифт включён" else "Сейчас системный шрифт", fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Text("Aa Бб Вв 0123 · 120 Гц", fontSize = 20.sp)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                WsButton("Выбрать файл", Modifier.weight(1f)) {
                    picker.launch(arrayOf("*/*"))
                }
                Spacer(Modifier.width(10.dp))
                WsButton("Сбросить", Modifier.weight(1f), primary = false) {
                    vm.resetFont()
                }
            }
            if (vm.fontMessage.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Note(vm.fontMessage)
            }
            Spacer(Modifier.height(8.dp))
            Note("Подходят файлы .ttf и .otf. Шрифт меняет только интерфейс WSTRAP: внутри Roblox на Android его не заменить.")
        }
    }
}
