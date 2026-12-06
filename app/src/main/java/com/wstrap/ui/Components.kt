package com.wstrap.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wstrap.ui.theme.LocalAnim
import com.wstrap.ui.theme.Ws

@Composable
fun TabColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
fun ScreenHeader(title: String, subtitle: String) {
    Column(Modifier.padding(start = 6.dp, bottom = 4.dp)) {
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text(subtitle, fontSize = 13.sp, color = Ws.p.dim)
    }
}

@Composable
fun WsCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Ws.p.surface)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun CardTitle(text: String) {
    Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
}

@Composable
fun Note(text: String) {
    Text(text, fontSize = 12.sp, color = Ws.p.dim, lineHeight = 16.sp)
}

@Composable
fun WsDivider() {
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Ws.p.surfaceHigh)
    )
}

@Composable
fun WsSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = Ws.p
    val ms = if (LocalAnim.current) 180 else 0
    val thumbX by animateDpAsState(if (checked) 22.dp else 2.dp, tween(ms), label = "thumb")
    val track by animateColorAsState(if (checked) p.accent else p.surfaceHigh, tween(ms), label = "track")
    Box(
        Modifier
            .size(width = 48.dp, height = 28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(track)
            .clickable { onChange(!checked) }
    ) {
        Box(
            Modifier
                .offset(x = thumbX, y = 2.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun ToggleRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(desc, fontSize = 12.sp, color = Ws.p.dim, lineHeight = 16.sp)
        }
        Spacer(Modifier.width(12.dp))
        WsSwitch(checked, onChange)
    }
}

@Composable
fun WsButton(
    text: String,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val p = Ws.p
    val bg = if (primary && enabled) {
        Brush.horizontalGradient(listOf(p.accent, p.accent2))
    } else {
        Brush.horizontalGradient(listOf(p.surfaceHigh, p.surfaceHigh))
    }
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                !enabled -> p.dim
                primary -> Color(0xFF0A0A12)
                else -> p.text
            }
        )
    }
}

@Composable
fun WsChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val p = Ws.p
    val ms = if (LocalAnim.current) 180 else 0
    val bg by animateColorAsState(if (selected) p.accent else p.surfaceHigh, tween(ms), label = "chip")
    Box(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color(0xFF0A0A12) else p.text
        )
    }
}

@Composable
fun <T> ChipRow(items: List<Pair<String, T>>, selected: T, onSelect: (T) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (label, value) ->
            WsChip(label, value == selected) { onSelect(value) }
        }
    }
}
