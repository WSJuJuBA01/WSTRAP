package com.wstrap.core

data class Preset(
    val id: String,
    val title: String,
    val desc: String,
    val ints: Map<String, Int>,
    val bools: Map<String, Boolean>
)

object Presets {

    private val intDefaults = mapOf(
        K.HZ_MODE to -1,
        K.FPS_MODE to -1,
        K.DOWNSCALE to 100
    )

    private val boolDefaults = mapOf(
        K.GAME_MODE to false,
        K.KILL_BG to false
    )

    val all: List<Preset> = listOf(
        Preset(
            id = "ultra",
            title = "Ультра-лайт",
            desc = "Максимум FPS: разрешение 60%, Game Mode, минимум графики, все лёгкие флаги. Картинка заметно проще.",
            ints = mapOf(
                K.HZ_MODE to -1,
                K.FPS_MODE to -1,
                K.DOWNSCALE to 60,
                "ff_frm" to 1,
                "ff_msaa" to 1,
                "ff_tex" to 1
            ),
            bools = mapOf(
                K.GAME_MODE to true,
                K.KILL_BG to true,
                "ff_grass" to true,
                "ff_postfx" to true,
                "ff_shadows" to true,
                "ff_shadowmap" to true,
                "ff_voxel" to true,
                "ff_lights" to true,
                "ff_terrain" to true,
                "ff_threading" to true
            )
        ),
        Preset(
            id = "balance",
            title = "Баланс",
            desc = "Разрешение 80%, Game Mode, низкая графика без теней и постобработки.",
            ints = mapOf(
                K.HZ_MODE to -1,
                K.FPS_MODE to -1,
                K.DOWNSCALE to 80,
                "ff_frm" to 3,
                "ff_msaa" to 1,
                "ff_tex" to 2
            ),
            bools = mapOf(
                K.GAME_MODE to true,
                K.KILL_BG to true,
                "ff_postfx" to true,
                "ff_shadows" to true
            )
        ),
        Preset(
            id = "quality",
            title = "Качество",
            desc = "Только максимальная частота экрана, ничего не урезаем.",
            ints = mapOf(
                K.HZ_MODE to -1,
                K.FPS_MODE to -1,
                K.DOWNSCALE to 100
            ),
            bools = mapOf(
                K.GAME_MODE to false,
                K.KILL_BG to false
            )
        ),
        Preset(
            id = "stock",
            title = "Стандарт",
            desc = "WSTRAP ничего не меняет, просто запускает Roblox.",
            ints = mapOf(
                K.HZ_MODE to 0,
                K.FPS_MODE to 0,
                K.DOWNSCALE to 100
            ),
            bools = mapOf(
                K.GAME_MODE to false,
                K.KILL_BG to false
            )
        ),
        Preset(
            id = "flex",
            title = "Флекс FPS",
            desc = "Весь набор из JSON Bloxstrap одним тапом: все его флаги, серое небо, уровень графики 1, Game Mode. Есть флаги с ⚠: если игра ломается, выбери другой пресет.",
            ints = mapOf(
                K.HZ_MODE to -1,
                K.FPS_MODE to -1,
                K.DOWNSCALE to 100,
                "ff_frm" to 1
            ),
            bools = mapOf(
                K.GAME_MODE to true,
                K.KILL_BG to true,
                "ff_graysky" to true,
                "ff_b_vulkan" to true,
                "ff_b_d3d" to true,
                "ff_b_softphys" to true,
                "ff_b_partphys" to true,
                "ff_b_skin" to true,
                "ff_b_terrain" to true,
                "ff_b_csg" to true,
                "ff_b_nolight" to true,
                "ff_b_shadowmaps" to true,
                "ff_b_water" to true,
                "ff_b_lightopt" to true,
                "ff_b_net" to true,
                "ff_b_fps2402" to true,
                "ff_b_guiblur" to true
            )
        )
    )

    fun apply(p: Preset, prefs: Prefs) {
        for (id in FlagCatalog.allToggleIds()) prefs.setBool(id, false)
        for (id in FlagCatalog.allChoiceIds()) prefs.setInt(id, 0)
        for ((k, v) in p.ints) prefs.setInt(k, v)
        for ((k, v) in p.bools) prefs.setBool(k, v)
    }

    fun isActive(p: Preset, prefs: Prefs): Boolean {
        for ((k, v) in p.ints) {
            if (prefs.int(k, intDefaults[k] ?: 0) != v) return false
        }
        for ((k, v) in p.bools) {
            if (prefs.bool(k, boolDefaults[k] ?: false) != v) return false
        }
        for (id in FlagCatalog.allToggleIds()) {
            if (id !in p.bools && prefs.bool(id)) return false
        }
        for (id in FlagCatalog.allChoiceIds()) {
            if (id !in p.ints && prefs.int(id, 0) != 0) return false
        }
        return true
    }
}
