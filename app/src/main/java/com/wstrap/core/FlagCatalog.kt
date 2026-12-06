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

    // ---------- Из белого списка Roblox ----------

    val allowedToggles: List<FlagToggle> = listOf(
        FlagToggle(
            id = "ff_grass",
            title = "Убрать траву",
            desc = "Отключает отрисовку травы на ландшафте. Помогает на открытых картах.",
            flags = mapOf(
                "FIntFRMMinGrassDistance" to 0,
                "FIntFRMMaxGrassDistance" to 0
            )
        ),
        FlagToggle(
            id = "ff_voxelpause",
            title = "Лёгкое освещение (пауза воксельного)",
            desc = "Останавливает воксельное освещение. Меньше нагрузки, но свет может выглядеть плоским.",
            flags = mapOf("DFFlagDebugPauseVoxelizer" to true)
        ),
        FlagToggle(
            id = "ff_graysky",
            title = "Серое небо",
            desc = "Красит небо в серый и убирает звёзды. Только для игр со стандартным небом, в остальных ничего не изменится.",
            flags = mapOf("FFlagDebugSkyGray" to true)
        )
    )

    val allowedChoices: List<FlagChoice> = listOf(
        FlagChoice(
            id = "ff_frm",
            title = "Уровень графики",
            desc = "Принудительное качество, как ползунок графики в игре. Самый сильный рычаг FPS из разрешённых.",
            labels = listOf("Как в игре", "1 (минимум)", "2", "3", "5", "8"),
            values = listOf(
                emptyMap<String, Any>(),
                mapOf("DFIntDebugFRMQualityLevelOverride" to 1),
                mapOf("DFIntDebugFRMQualityLevelOverride" to 2),
                mapOf("DFIntDebugFRMQualityLevelOverride" to 3),
                mapOf("DFIntDebugFRMQualityLevelOverride" to 5),
                mapOf("DFIntDebugFRMQualityLevelOverride" to 8)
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

    // ---------- Экспериментальные (скорее всего игнорируются) ----------

    val expToggles: List<FlagToggle> = listOf(
        FlagToggle(
            id = "ff_postfx",
            title = "Без постобработки",
            desc = "Выключает блум, размытие и цветокоррекцию.",
            flags = mapOf("FFlagDisablePostFx" to true)
        ),
        FlagToggle(
            id = "ff_shadows",
            title = "Без теней",
            desc = "Отключает тени от объектов и игроков.",
            flags = mapOf("FIntRenderShadowIntensity" to 0)
        ),
        FlagToggle(
            id = "ff_shadowmap",
            title = "Без карт теней",
            desc = "Отсекает расчёт карт теней. Работает вместе с «Без теней».",
            flags = mapOf(
                "DFIntCullFactorPixelThresholdShadowMapHighQuality" to 2147483647,
                "DFIntCullFactorPixelThresholdShadowMapLowQuality" to 2147483647
            )
        ),
        FlagToggle(
            id = "ff_voxel",
            title = "Принудительно простое освещение",
            desc = "Форсирует лёгкую технологию освещения. Картинка проще, FPS выше.",
            flags = mapOf("DFFlagDebugRenderForceTechnologyVoxel" to true)
        ),
        FlagToggle(
            id = "ff_lights",
            title = "Меньше обновлений света",
            desc = "Урезает обновление локальных источников света.",
            flags = mapOf(
                "FIntRenderLocalLightUpdatesMax" to 1,
                "FIntRenderLocalLightUpdatesMin" to 1
            )
        ),
        FlagToggle(
            id = "ff_terrain",
            title = "Лёгкая текстура земли",
            desc = "Снижает качество текстур ландшафта.",
            flags = mapOf("FIntTerrainArraySliceSize" to 4)
        ),
        FlagToggle(
            id = "ff_threading",
            title = "Оптимизация рендер-потока",
            desc = "Переносит часть подготовки кадра, может разгрузить CPU. Эффект не гарантирован.",
            flags = mapOf(
                "FFlagMovePrerenderV2" to true,
                "FFlagRenderDebugCheckThreading2" to true
            )
        ),
        FlagToggle(
            id = "ff_avatartex",
            title = "Без текстур аватаров",
            desc = "Аватары без текстур, меньше нагрузки в людных серверах. Выглядит странно.",
            flags = mapOf("DFIntTextureCompositorActiveJobs" to 0)
        ),
        FlagToggle(
            id = "ff_lowstart",
            title = "Минимальная графика на старте",
            desc = "Игра стартует с самым низким уровнем качества.",
            flags = mapOf("FIntRomarkStartWithGraphicQualityLevel" to 1)
        )
    )

    val expChoices: List<FlagChoice> = listOf(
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
        )
    )

    // ---------- Общее ----------

    fun allToggles(): List<FlagToggle> = allowedToggles + expToggles
    fun allChoices(): List<FlagChoice> = allowedChoices + expChoices
    fun allToggleIds(): List<String> = allToggles().map { it.id }
    fun allChoiceIds(): List<String> = allChoices().map { it.id }

    fun build(prefs: Prefs): Map<String, Any> {
        val out = LinkedHashMap<String, Any>()
        for (t in allToggles()) {
            if (prefs.bool(t.id)) out.putAll(t.flags)
        }
        for (c in allChoices()) {
            val i = prefs.int(c.id, 0)
            if (i in 1 until c.values.size) out.putAll(c.values[i])
        }
        return out
    }
}
