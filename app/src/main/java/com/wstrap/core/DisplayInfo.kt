package com.wstrap.core

import android.content.Context
import android.hardware.display.DisplayManager
import android.view.Display

object DisplayInfo {

    /** Поддерживаемые экраном частоты обновления, по возрастанию (например 60, 90). */
    fun rates(ctx: Context): List<Int> {
        return try {
            val dm = ctx.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            val d = dm.getDisplay(Display.DEFAULT_DISPLAY)
            val list = d.supportedModes
                .map { Math.round(it.refreshRate) }
                .filter { it > 0 }
                .distinct()
                .sorted()
            if (list.isEmpty()) listOf(60) else list
        } catch (t: Throwable) {
            listOf(60)
        }
    }
}
