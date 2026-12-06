package com.wstrap.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.ui.text.font.FontFamily
import java.io.File

object FontStore {

    private fun target(ctx: Context) = File(ctx.filesDir, "custom_font.ttf")

    fun load(ctx: Context): FontFamily? {
        val f = target(ctx)
        if (!f.exists()) return null
        return try {
            FontFamily(Typeface.createFromFile(f))
        } catch (t: Throwable) {
            null
        }
    }

    fun import(ctx: Context, uri: Uri): Boolean {
        return try {
            val tmp = File(ctx.cacheDir, "font_tmp")
            val input = ctx.contentResolver.openInputStream(uri) ?: return false
            input.use { i -> tmp.outputStream().use { o -> i.copyTo(o) } }
            Typeface.createFromFile(tmp) // бросит исключение, если это не шрифт
            tmp.copyTo(target(ctx), overwrite = true)
            tmp.delete()
            true
        } catch (t: Throwable) {
            false
        }
    }

    fun reset(ctx: Context) {
        target(ctx).delete()
    }
}
