package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.game.ComputedVehicleSpecs
import com.example.game.TransportMode
import com.example.game.TruckBuildConfig
import com.example.media.MediaLibrary

val VEHICLE_LIVERY_PRESETS: List<Pair<String, Color>> = listOf(
    "Meridian Amber" to Color(0xFFF5A623),
    "Alpine Emerald" to Color(0xFF10D98D),
    "Nordic Cyan" to Color(0xFF29B6F6),
    "Royal Steel" to Color(0xFF94A3B8),
    "Express Coral" to Color(0xFFF25F5C),
)

@DrawableRes
fun studioRenderFor(manufacturerId: String?, mode: TransportMode): Int =
    MediaLibrary.Trucks.studioDrawable(manufacturerId, mode)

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
        platePreview = platePreview,
        isGovRegistered = isGovRegistered,
        onPlateClick = onPlateClick,
        initialDetached = initialDetached,
        showTopTelemetry = showTopTelemetry,
        modifier = modifier,
    )
}
