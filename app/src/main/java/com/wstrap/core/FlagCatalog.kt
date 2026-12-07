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
            desc = "Красит небо в серый и убирает звёзды. Только для игр со стандартным небом.",
            flags = mapOf("FFlagDebugSkyGray" to true)
        )
    )

    val allowedChoices: List<FlagChoice> = listOf(
        FlagChoice(
            id = "ff_frm",
            title = "Уровень графики",
            desc = "Принудительное качество, как ползунок графики в игре. Самый сильный рычаг FPS из разрешённых.",
            labels = listOf(
                "Как в игре", "1 (минимум)", "2", "3", "4", "5", "6", "7", "8", "9", "10 (максимум)"
            ),
            values = listOf(emptyMap<String, Any>()) +
                (1..10).map { mapOf<String, Any>("DFIntDebugFRMQualityLevelOverride" to it) }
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
        ),
        FlagChoice(
            id = "ff_tex",
            title = "Качество текстур",
            desc = "Чем ниже, тем меньше памяти и нагрузки.",
            labels = listOf("Как в игре", "Минимум", "Низкое", "Среднее", "Высокое"),
            values = listOf(
                emptyMap<String, Any>(),
                mapOf("DFFlagTextureQualityOverrideEnabled" to true, "DFIntTextureQualityOverride" to 0),
                mapOf("DFFlagTextureQualityOverrideEnabled" to true, "DFIntTextureQualityOverride" to 1),
                mapOf("DFFlagTextureQualityOverrideEnabled" to true, "DFIntTextureQualityOverride" to 2),
                mapOf("DFFlagTextureQualityOverrideEnabled" to true, "DFIntTextureQualityOverride" to 3)
            )
        ),
        FlagChoice(
            id = "ff_lodq",
            title = "Качество моделей (LOD)",
            desc = "Модели раньше переключаются на упрощённую версию. Больше FPS, но вблизи грубее. В максимальном режиме значки и текстуры могут стать мыльными.",
            labels = listOf("Как в игре", "Упрощённые", "Максимально упрощённые"),
            values = listOf(
                emptyMap<String, Any>(),
                mapOf(
                    "DFIntCSGLevelOfDetailSwitchingDistance" to 0,
                    "DFIntCSGLevelOfDetailSwitchingDistanceL12" to 0
                ),
                mapOf(
                    "DFIntCSGLevelOfDetailSwitchingDistance" to 0,
                    "DFIntCSGLevelOfDetailSwitchingDistanceL12" to 0,
                    "DFIntCSGLevelOfDetailSwitchingDistanceL23" to 0,
                    "DFIntCSGLevelOfDetailSwitchingDistanceL34" to 0
                )
            )
        )
    )

    // ---------- Набор из списка Bloxstrap (ПК) ----------
    // Значения взяты из присланного JSON. В белом списке из них только Vulkan.

    val bloxToggles: List<FlagToggle> = listOf(
        FlagToggle(
            id = "ff_b_vulkan",
            title = "Vulkan и GPU-оптимизации",
            desc = "Просит Vulkan, снимает запрет на Vulkan, убирает предпочтение OpenGL, включает GPU-оптимизации. Если игра вылетает, выключи.",
            flags = mapOf(
                "FFlagDebugGraphicsPreferVulkan" to true,
                "FFlagDebugGraphicsDisableVulkan" to false,
                "FFlagDebugGraphicsPreferOpenGL" to false,
                "FFlagDebugGraphicsEnableGPUOptimizations" to true
            )
        ),
        FlagToggle(
            id = "ff_b_d3d",
            title = "Флаги Direct3D (только ПК)",
            desc = "Отключает D3D9 и просит D3D12. На Android этих API нет, тумблер ничего не даст.",
            flags = mapOf(
                "FFlagDebugGraphicsDisableDirect3D9" to true,
                "FFlagDebugGraphicsPreferDirect3D12" to true
            )
        ),
        FlagToggle(
            id = "ff_b_softphys",
            title = "Без мягкой физики",
            desc = "Отключает физику ткани, жидкостей, верёвок, частиц и ветра. Одежда и эффекты могут застыть.",
            flags = mapOf(
                "FFlagDisableClothPhysics" to true,
                "FFlagDisableFluidPhysics" to true,
                "FFlagDisableRopePhysics" to true,
                "FFlagDisableParticlePhysics" to true,
                "FFlagDisableWind" to true
            )
        ),
        FlagToggle(
            id = "ff_b_partphys",
            title = "⚠ Без физики деталей",
            desc = "Отключает физику деталей и ограничения шарниров. Если сработает, персонаж может не ходить.",
            flags = mapOf(
                "FFlagDisablePartPhysics" to true,
                "FFlagDisableJointLimits" to true
            )
        ),
        FlagToggle(
            id = "ff_b_skin",
            title = "Без скиннинга",
            desc = "Отключает деформацию моделей по костям. Аватары и NPC могут выглядеть странно.",
            flags = mapOf("FFlagDisableSkinning" to true)
        ),
        FlagToggle(
            id = "ff_b_terrain",
            title = "⚠ Без ландшафта",
            desc = "Отключает ландшафт. Земля и вода могут пропасть.",
            flags = mapOf(
                "FFlagDisableTerrain" to true,
                "FFlagTerrainEnabled" to false
            )
        ),
        FlagToggle(
            id = "ff_b_csg",
            title = "⚠ Без CSG-объектов",
            desc = "Отключает объединённые детали (Union). Часть объектов может исчезнуть.",
            flags = mapOf(
                "FFlagDisableCSG" to true,
                "FFlagRenderCSGByDefault" to false
            )
        ),
        FlagToggle(
            id = "ff_b_nolight",
            title = "⚠ Без освещения",
            desc = "Отключает освещение. Картинка может стать тёмной или плоской.",
            flags = mapOf("FFlagDisableLighting" to true)
        ),
        FlagToggle(
            id = "ff_b_shadowmaps",
            title = "Карты теней: выкл (набор)",
            desc = "Отключает карты теней и ставит нулевое разрешение теней.",
            flags = mapOf(
                "FFlagDisableShadowMaps" to true,
                "FIntRenderShadowResolution" to 0
            )
        ),
        FlagToggle(
            id = "ff_b_water",
            title = "Без эффектов воды",
            desc = "Отключает отражения, преломления, рябь и волны на воде.",
            flags = mapOf(
                "FFlagDisableWaterReflection" to true,
                "FFlagDisableWaterRefraction" to true,
                "FFlagDisableWaterRipples" to true,
                "FFlagDisableWaterWave" to true
            )
        ),
        FlagToggle(
            id = "ff_b_lightopt",
            title = "Быстрый расчёт света",
            desc = "Ускоренное отсечение света и новая формула затухания света.",
            flags = mapOf(
                "FFlagFastGPULightCulling3" to true,
                "FFlagNewLightAttenuation" to true
            )
        ),
        FlagToggle(
            id = "ff_b_net",
            title = "Сетевые оптимизации",
            desc = "Включает набор сетевых флагов и увеличивает буфер повторной отправки. Влияет на пинг, не на FPS.",
            flags = mapOf(
                "FFlagOptimizeNetwork" to true,
                "FFlagOptimizeNetworkRouting" to true,
                "FFlagOptimizeNetworkTransport" to true,
                "FIntRakNetResendBufferArrayLength" to 128
            )
        ),
        FlagToggle(
            id = "ff_b_fps2402",
            title = "Снять лимит 240 FPS",
            desc = "Отключает жёсткий потолок 240 FPS. На телефоне почти не нужно.",
            flags = mapOf("FFlagTaskSchedulerLimitTargetFpsTo2402" to false)
        ),
        FlagToggle(
            id = "ff_b_guiblur",
            title = "Без размытия интерфейса",
            desc = "Убирает размытие за окнами интерфейса.",
            flags = mapOf("FIntRobloxGuiBlurIntensity" to 0)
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
        ),
        FlagToggle(
            id = "ff_telemetry",
            title = "Отключить телеметрию",
            desc = "Отключает сбор аналитики, меньше фоновой работы. Названия флагов приведены по памяти и не проверены.",
            flags = mapOf(
                "FFlagDebugDisableTelemetryEphemeralCounter" to true,
                "FFlagDebugDisableTelemetryEphemeralStat" to true,
                "FFlagDebugDisableTelemetryEventIngest" to true,
                "FFlagDebugDisableTelemetryPoint" to true,
                "FFlagDebugDisableTelemetryV2Counter" to true,
                "FFlagDebugDisableTelemetryV2Event" to true,
                "FFlagDebugDisableTelemetryV2Stat" to true
            )
        )
    )

    // ---------- Общее ----------

    fun allToggles(): List<FlagToggle> = allowedToggles + bloxToggles + expToggles
    fun allChoices(): List<FlagChoice> = allowedChoices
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
