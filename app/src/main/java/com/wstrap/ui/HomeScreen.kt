package com.wstrap.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wstrap.MainViewModel
import com.wstrap.ShizukuStatus
import com.wstrap.core.Bootstrapper
import com.wstrap.core.K
import com.wstrap.core.Presets
import com.wstrap.ui.theme.LocalAnim
import com.wstrap.ui.theme.Ws

@Composable
fun HomeScreen(vm: MainViewModel) {
    val p = Ws.p
    val prefs = vm.prefs
    val anim = LocalAnim.current

    val transition = rememberInfiniteTransition(label = "pulse")
    val pulseRaw by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val canPlay = vm.robloxInstalled && !vm.busy
    val pulse = if (anim && canPlay) pulseRaw else 1f

    TabColumn {
        Text(
            "WSTRAP",
            style = LocalTextStyle.current.copy(
                brush = Brush.linearGradient(listOf(p.accent, p.accent2)),
                fontSize = 40.sp,
                fontWeight = FontWeight.Black
            ),
            modifier = Modifier.padding(start = 6.dp)
        )

        // Кнопка запуска
        Box(
            Modifier
                .fillMaxWidth()
                .scale(pulse)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    if (vm.robloxInstalled) Brush.horizontalGradient(listOf(p.accent, p.accent2))
                    else Brush.horizontalGradient(listOf(p.surfaceHigh, p.surfaceHigh))
                )
                .clickable(enabled = canPlay) { vm.play() }
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (vm.busy) "Готовлю…" else "ИГРАТЬ",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = if (vm.robloxInstalled) Color(0xFF0A0A12) else p.dim
            )
        }

        // Пресеты
        val active = Presets.all.firstOrNull { Presets.isActive(it, prefs) }
        WsCard {
            CardTitle("Пресеты")
            ChipRow(
                items = Presets.all.map { it.title to it.id },
                selected = active?.id ?: "",
                onSelect = { id ->
                    Presets.all.firstOrNull { it.id == id }?.let { Presets.apply(it, prefs) }
                }
            )
            Spacer(Modifier.height(8.dp))
            Note(active?.desc ?: "Свои настройки: ты поменял что-то вручную.")
        }

        // Статус
        WsCard {
            CardTitle("Статус")
            StatusRow(
                "Shizuku",
                when (vm.shizuku) {
                    ShizukuStatus.READY -> "готов"
                    ShizukuStatus.NEED_PERMISSION -> "нужен доступ"
                    ShizukuStatus.OFF -> "не запущен"
                },
                vm.shizuku == ShizukuStatus.READY
            )
            StatusRow(
                "Roblox",
                if (vm.robloxInstalled) "найден" else "не установлен",
                vm.robloxInstalled
            )
            StatusRow(
                "Экран",
                vm.rates.joinToString(" / ") { "$it Гц" },
                true
            )
            when (vm.shizuku) {
                ShizukuStatus.READY -> {}
                ShizukuStatus.NEED_PERMISSION -> {
                    Spacer(Modifier.height(8.dp))
                    WsButton("Выдать доступ Shizuku", Modifier.fillMaxWidth()) {
                        vm.requestShizukuPermission()
                    }
                }
                ShizukuStatus.OFF -> {
                    Spacer(Modifier.height(8.dp))
                    WsButton("Открыть Shizuku", Modifier.fillMaxWidth(), primary = false) {
                        vm.openShizuku()
                    }
                }
            }
        }

        // Что применится
        val hzMode = prefs.int(K.HZ_MODE, -1)
        val hz = Bootstrapper.effectiveHz(prefs, vm.rates)
        val fps = Bootstrapper.effectiveFps(prefs, vm.rates)
        val flags = Bootstrapper.buildFlags(prefs, vm.rates).size
        WsCard {
            CardTitle("При запуске применится")
            Text("Экран: ${if (hzMode == 0) "не меняем" else "$hz Гц"}", fontSize = 14.sp)
            Text("Лимит FPS: ${if (fps == 0) "не меняем" else "$fps"}", fontSize = 14.sp)
            Text("Game Mode: ${if (prefs.bool(K.GAME_MODE)) "вкл" else "выкл"}", fontSize = 14.sp)
            Text("Флагов Roblox: $flags", fontSize = 14.sp)
            Spacer(Modifier.height(10.dp))
            WsButton("Вернуть настройки сейчас", Modifier.fillMaxWidth(), primary = false) {
                vm.restoreNow()
            }
        }

        // Лог
        WsCard {
            CardTitle("Журнал")
            if (vm.logs.isEmpty()) {
                Note("Пока пусто. Нажми «Играть».")
            } else {
                vm.logs.take(10).forEach {
                    Text(it, fontSize = 12.sp, color = p.dim, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun StatusRow(label: String, value: String, ok: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(if (ok) Color(0xFF3DDC84) else Color(0xFFFF6B6B))
        )
        Spacer(Modifier.width(10.dp))
        Text(label, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(value, fontSize = 14.sp, color = Ws.p.dim)
    }
}
