package com.wstrap.core

data class FlagToggle(
    val id: String,
    val title: String,
    val desc: String,
    val flags: Map<String, Any>
)

data class FlagChoice(
    val id: String,
    val title: String,
    val desc: String,
    val labels: List<String>,
    val values: List<Map<String, Any>>
)

object FlagCatalog {

    val toggles: List<FlagToggle> = listOf(
        FlagToggle(
            id = "ff_postfx",
            title = "Без постобработки",
            desc = "Выключает блум, размытие и цветокоррекцию. Сильно разгружает GPU.",
            flags = mapOf("FFlagDisablePostFx" to true)
        ),
        FlagToggle(
            id = "ff_shadows",
            title = "Без теней",
            desc = "Отключает тени от объектов. Заметный прирост на слабых телефонах.",
            flags = mapOf("FIntRenderShadowIntensity" to 0)
        ),
        FlagToggle(
            id = "ff_voxel",
            title = "Лёгкое освещение",
            desc = "Принудительно включает простую систему освещения. Картинка проще, FPS выше.",
            flags = mapOf("DFFlagDebugRenderForceTechnologyVoxel" to true)
        ),
        FlagToggle(
            id = "ff_grass",
            title = "Убрать траву",
            desc = "Отключает траву на ландшафте. Помогает в открытых картах.",
            flags = mapOf(
                "FIntFRMMinGrassDistance" to 0,
                "FIntFRMMaxGrassDistance" to 0,
                "FIntRenderGrassDetailStrands" to 0
            )
        ),
        FlagToggle(
            id = "ff_lowstart",
            title = "Минимальная графика на старте",
            desc = "Игра стартует с самым низким уровнем качества.",
            flags = mapOf(
                "FIntRomarkStartWithGraphicQualityLevel" to 1,
                "DFIntDebugFRMQualityLevelOverride" to 1
            )
        )
    )

    val choices: List<FlagChoice> = listOf(
        FlagChoice(
            id = "ff_tex",
            title = "Качество текстур",
            desc = "Чем ниже, тем меньше памяти и нагрузки.",
            labels = listOf("Как в игре", "Минимум", "Низкое", "Среднее"),
            values = listOf(
                emptyMap<String, Any>(),
                mapOf("DFFlagTextureQualityOverrideEnabled" to true, "DFIntTextureQualityOverride" to 0),
                mapOf("DFFlagTextureQualityOverrideEnabled" to true, "DFIntTextureQualityOverride" to 1),
                mapOf("DFFlagTextureQualityOverrideEnabled" to true, "DFIntTextureQualityOverride" to 2)
            )
        ),
        FlagChoice(
            id = "ff_msaa",
            title = "Сглаживание (MSAA)",
            desc = "Выключи для максимального FPS.",
            labels = listOf("Как в игре", "Выкл", "2x", "4x"),
            values = listOf(
                emptyMap<String, Any>(),
                mapOf("FIntDebugForceMSAASamples" to 1),
                mapOf("FIntDebugForceMSAASamples" to 2),
                mapOf("FIntDebugForceMSAASamples" to 4)
            )
        ),
        FlagChoice(
            id = "ff_api",
            title = "Графический API",
            desc = "Если игра вылетает или глючит, верни «Авто».",
            labels = listOf("Авто", "Vulkan", "OpenGL ES"),
            values = listOf(
                emptyMap<String, Any>(),
                mapOf("FFlagDebugGraphicsPreferVulkan" to true),
                mapOf("FFlagDebugGraphicsPreferOpenGL" to true)
            )
        )
    )

    fun build(prefs: Prefs): Map<String, Any> {
        val out = LinkedHashMap<String, Any>()
        for (t in toggles) {
            if (prefs.bool(t.id)) out.putAll(t.flags)
        }
        for (c in choices) {
            val i = prefs.int(c.id, 0)
            if (i in 1 until c.values.size) out.putAll(c.values[i])
        }
        return out
    }
}
