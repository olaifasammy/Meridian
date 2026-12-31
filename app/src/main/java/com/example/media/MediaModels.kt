package com.example.media

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.game.CargoType
import com.example.game.EquipmentType
import com.example.game.TransportMode

enum class MediaCategory(val title: String) {
    TRUCKS("Trucks & Rigs"),
    TRAILERS("Semi-Trailers"),
    PARTS("Powertrain & Parts"),
    DRIVERS("Drivers & Crew"),
    CARGO("Cargo & Freight"),
    WORLD("Hubs & Corridors"),
}

@Immutable
data class TruckMediaAsset(
    val id: String,
    val manufacturerId: String,
    val mode: TransportMode,
    val title: String,
    val studioSubtitle: String,
    @param:DrawableRes val studioRes: Int,
    @param:DrawableRes val highwayRes: Int,
    val brandAccent: Color,
    val countryCode: String,
)

@Immutable
data class TrailerMediaAsset(
    val equipmentType: EquipmentType,
    val title: String,
    val oemLabel: String,
    val categoryBadge: String,
    @param:DrawableRes val previewRes: Int,
    val accent: Color,
)

@Immutable
data class PartMediaAsset(
    val partKey: String,
    val partGroup: String,
    val title: String,
    val specBadge: String,
    @param:DrawableRes val previewRes: Int,
    val icon: ImageVector,
    val accent: Color,
)

@Immutable
data class DriverMediaAsset(
    val id: String,
    val displayName: String,
    val nationalityCode: String,
    val licenseTier: String,
    val roleTitle: String,
    @param:DrawableRes val portraitRes: Int,
    val uniformAccent: Color,
)

@Immutable
data class CargoMediaAsset(
    val cargoType: CargoType,
    val label: String,
    val handlingBadge: String,
    @param:DrawableRes val bannerRes: Int,
    val accent: Color,
)

@Immutable
data class WorldSceneAsset(
    val id: String,
    val title: String,
    val subtitle: String,
    @param:DrawableRes val imageRes: Int,
)

@Immutable
data class MediaInventorySummary(
    val trucksCount: Int,
    val trailersCount: Int,
    val partsCount: Int,
    val driversCount: Int,
    val worldScenesCount: Int,
) {
    val totalCount: Int
        get() = trucksCount + trailersCount + partsCount + driversCount + worldScenesCount
}
