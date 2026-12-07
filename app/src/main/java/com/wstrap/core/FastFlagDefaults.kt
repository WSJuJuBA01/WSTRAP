
package com.wstrap.core

object FastFlagDefaults {

    val flags: Map<String, Any> = linkedMapOf(
        "FFlagDebugGraphicsDisableDirect3D9" to true,
        "FFlagDebugGraphicsDisableVulkan" to false,
        "FFlagDebugGraphicsEnableGPUOptimizations" to true,
        "FFlagDebugGraphicsPreferDirect3D12" to true,
        "FFlagDebugGraphicsPreferOpenGL" to false,
        "FFlagDebugGraphicsPreferVulkan" to true,

        "FFlagDebugSkyGray" to true,

        "FFlagDisableClothPhysics" to true,
        "FFlagDisableCSG" to true,
        "FFlagDisableFluidPhysics" to true,
        "FFlagDisableJointLimits" to true,
        "FFlagDisableLighting" to true,
        "FFlagDisableParticlePhysics" to true,
        "FFlagDisablePartPhysics" to true,
        "FFlagDisableRopePhysics" to true,
        "FFlagDisableShadowMaps" to true,
        "FFlagDisableSkinning" to true,
        "FFlagDisableTerrain" to true,

        "FFlagDisableWaterReflection" to true,
        "FFlagDisableWaterRefraction" to true,
        "FFlagDisableWaterRipples" to true,
        "FFlagDisableWaterWave" to true,
        "FFlagDisableWind" to true,

        "FFlagFastGPULightCulling3" to true,
        "FFlagNewLightAttenuation" to true,

        "FFlagOptimizeNetwork" to true,
        "FFlagOptimizeNetworkRouting" to true,
        "FFlagOptimizeNetworkTransport" to true,

        "FFlagRenderCSGByDefault" to false,
        "FFlagTaskSchedulerLimitTargetFpsTo2402" to false,
        "FFlagTerrainEnabled" to false,

        // Сохраняю имя именно из присланного JSON.
        "FIntDebugFRMQualityLevelOverride" to 1,

        "FIntRakNetResendBufferArrayLength" to 128,
        "FIntRenderShadowResolution" to 0,
        "FIntRobloxGuiBlurIntensity" to 0
    )
}
