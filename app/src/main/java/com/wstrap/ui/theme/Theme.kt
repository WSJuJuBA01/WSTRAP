package com.wstrap.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

data class WsPalette(
    val bg: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val accent: Color,
    val accent2: Color,
    val text: Color,
    val dim: Color
)

val AccentPresets: List<Triple<String, Color, Color>> = listOf(
    Triple("Фиолет", Color(0xFF7C5CFF), Color(0xFF29D3FF)),
    Triple("Океан", Color(0xFF2979FF), Color(0xFF29D3FF)),
    Triple("Лайм", Color(0xFF7CFF5C), Color(0xFF29FFC4)),
    Triple("Огонь", Color(0xFFFF5C5C), Color(0xFFFFB029)),
    Triple("Розовый", Color(0xFFFF5CC8), Color(0xFFB05CFF)),
    Triple("Мята", Color(0xFF2DD4A8), Color(0xFF7CFFB2))
)

fun makePalette(idx: Int, amoled: Boolean): WsPalette {
    val a = AccentPresets[idx.coerceIn(0, AccentPresets.lastIndex)]
    return WsPalette(
        bg = if (amoled) Color.Black else Color(0xFF0A0A12),
        surface = if (amoled) Color(0xFF0E0E14) else Color(0xFF14141F),
        surfaceHigh = if (amoled) Color(0xFF1A1A22) else Color(0xFF1D1D2C),
        accent = a.second,
        accent2 = a.third,
        text = Color(0xFFF2F2F8),
        dim = Color(0xFF9A9AB0)
    )
}

val LocalPalette = staticCompositionLocalOf { makePalette(0, false) }
val LocalAnim = staticCompositionLocalOf { true }

object Ws {
    val p: WsPalette
        @Composable get() = LocalPalette.current
}

@Composable
fun WstrapTheme(
    accentIdx: Int,
    amoled: Boolean,
    anim: Boolean,
    font: FontFamily?,
    content: @Composable () -> Unit
) {
    val palette = remember(accentIdx, amoled) { makePalette(accentIdx, amoled) }
    CompositionLocalProvider(
        LocalPalette provides palette,
        LocalAnim provides anim
    ) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = palette.accent,
                background = palette.bg,
                surface = palette.surface
            )
        ) {
            ProvideTextStyle(
                TextStyle(color = palette.text, fontFamily = font ?: FontFamily.Default)
            ) {
                content()
            }
        }
    }
}
