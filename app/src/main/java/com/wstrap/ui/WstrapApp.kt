package com.wstrap.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.wstrap.MainViewModel
import com.wstrap.core.K
import com.wstrap.ui.theme.FontStore
import com.wstrap.ui.theme.LocalAnim
import com.wstrap.ui.theme.Ws
import com.wstrap.ui.theme.WstrapTheme

enum class Tab(val title: String, val icon: String) {
    HOME("Главная", "🏠"),
    FPS("FPS и экран", "⚡"),
    GFX("Графика", "🎮"),
    LOOK("Вид", "🎨")
}

@Composable
fun WstrapApp(vm: MainViewModel) {
    val ctx = LocalContext.current
    val prefs = vm.prefs

    val fontVer = prefs.int(K.FONT_VER, 0)
    val font = remember(fontVer) { FontStore.load(ctx) }

    WstrapTheme(
        accentIdx = prefs.int(K.ACCENT, 0),
        amoled = prefs.bool(K.AMOLED),
        anim = prefs.bool(K.ANIM, true),
        font = font
    ) {
        var tab by remember { mutableStateOf(Tab.HOME) }
        val anim = LocalAnim.current

        val notifLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }
        LaunchedEffect(Unit) {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .background(Ws.p.bg)
                .systemBarsPadding()
        ) {
            Box(Modifier.weight(1f)) {
                Crossfade(
                    targetState = tab,
                    animationSpec = tween(if (anim) 220 else 0),
                    label = "tabs"
                ) { t ->
                    when (t) {
                        Tab.HOME -> HomeScreen(vm)
                        Tab.FPS -> FpsScreen(vm)
                        Tab.GFX -> GraphicsScreen(vm)
                        Tab.LOOK -> LookScreen(vm)
                    }
                }
            }
            BottomBar(tab) { tab = it }
        }
    }
}

@Composable
private fun BottomBar(current: Tab, onSelect: (Tab) -> Unit) {
    val p = Ws.p
    val ms = if (LocalAnim.current) 200 else 0
    Row(
        Modifier
            .fillMaxWidth()
            .background(p.surface)
            .padding(vertical = 8.dp)
    ) {
        Tab.values().forEach { t ->
            val selected = t == current
            val color by animateColorAsState(
                if (selected) p.accent else p.dim,
                tween(ms),
                label = "tabColor"
            )
            Column(
                Modifier
                    .weight(1f)
                    .clickable { onSelect(t) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(t.icon, fontSize = 20.sp)
                Text(
                    t.title,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = color
                )
            }
        }
    }
}
