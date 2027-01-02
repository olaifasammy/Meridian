package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.game.ComputedVehicleSpecs
import com.example.game.TransportMode
import com.example.game.TruckBuildConfig
import com.example.media.MediaLibrary

data class RigLiveryPreset(
    val name: String,
    val paintColor: Color,
    val uiAccent: Color = paintColor,
    val isFactoryOem: Boolean = false,
    val finishTag: String = "Metallic Clearcoat",
)

val VEHICLE_LIVERY_DETAILS: List<RigLiveryPreset> = listOf(
    RigLiveryPreset(
        name = "Factory OEM",
        paintColor = Color(0xFF64748B),
        uiAccent = Color(0xFF94A3B8),
        isFactoryOem = true,
        finishTag = "Signature Manufacturer Coat",
    ),
    RigLiveryPreset("Meridian Amber", Color(0xFFF5A623)),
    RigLiveryPreset("Alpine Emerald", Color(0xFF10B981)),
    RigLiveryPreset("Nordic Cyan", Color(0xFF0EA5E9)),
    RigLiveryPreset("Express Crimson", Color(0xFFEF4444)),
    RigLiveryPreset("Glacier Pearl", Color(0xFFF1F5F9)),
    RigLiveryPreset("Royal Cobalt", Color(0xFF2563EB)),
    RigLiveryPreset(
        name = "Obsidian Stealth",
        paintColor = Color(0xFF1B222D),
        uiAccent = Color(0xFF64748B),
        finishTag = "Satin Matte Clearcoat",
    ),
)

val VEHICLE_LIVERY_PRESETS: List<Pair<String, Color>> =
    VEHICLE_LIVERY_DETAILS.map { it.name to it.uiAccent }

fun resolveLiveryAccent(liveryIndex: Int, fallbackBrandAccent: Color? = null): Color {
    val preset = VEHICLE_LIVERY_DETAILS.getOrElse(liveryIndex) { VEHICLE_LIVERY_DETAILS.first() }
    return if (preset.isFactoryOem && fallbackBrandAccent != null) fallbackBrandAccent else preset.uiAccent
}

@DrawableRes
fun studioRenderFor(manufacturerId: String?, mode: TransportMode): Int =
    MediaLibrary.Trucks.studioDrawable(manufacturerId, mode)

@DrawableRes
fun studioRenderForModel(template: com.example.game.FleetTemplate): Int =
    MediaLibrary.Trucks.studioDrawableForModel(
        modelId = template.modelId,
        manufacturerId = template.manufacturerId,
        mode = template.mode,
        isElectric = template.isElectric,
    )

/**
 * Interactive Modular Rig Bay Stage.
 * Replaces the legacy 2D vector drawing with real photorealistic side-profile bare tractor heads
 * and semi-trailers featuring live hitch/detach animations, air-brake SFX, mirrored studio
 * floor reflections, volumetric headlights, and an optional translucent CAD engineering overlay.
 */
@Composable
fun TruckBlueprintStage(
    config: TruckBuildConfig,
    specs: ComputedVehicleSpecs,
    manufacturerId: String,
    modelId: String? = null,
    isElectric: Boolean = false,
    platePreview: String,
    isGovRegistered: Boolean = false,
    onPlateClick: (() -> Unit)? = null,
    initialDetached: Boolean = false,
    showTopTelemetry: Boolean = true,
    modifier: Modifier = Modifier,
) {
    ModularRigStage(
        config = config,
        specs = specs,
        manufacturerId = manufacturerId,
        modelId = modelId,
        isElectric = isElectric,
        platePreview = platePreview,
        isGovRegistered = isGovRegistered,
        onPlateClick = onPlateClick,
        initialDetached = initialDetached,
        showTopTelemetry = showTopTelemetry,
        modifier = modifier,
    )
}
