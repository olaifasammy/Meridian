package com.example.media

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.game.EquipmentType
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald

/**
 * Verified millimeter-aligned side-profile tractor head sprite descriptor.
 * All tractor heads face RIGHT with their bare chassis frame and fifth-wheel plate on the LEFT.
 * Bottom edge (y = 1.0f) corresponds directly to the tire-to-road contact patch.
 */
data class RigHeadSprite(
    val manufacturerId: String,
    val displayName: String,
    @param:DrawableRes val drawableRes: Int,
    /** Native trimmed width / height ratio. */
    val aspectRatio: Float,
    /** Horizontal position of the fifth-wheel kingpin latch center from LEFT edge (0..1). */
    val fifthWheelXFraction: Float,
    /** Vertical position of the fifth-wheel top plate measured from BOTTOM edge (0..1). */
    val fifthWheelHeightFromBottom: Float,
    /** Headlight beam emitter coordinate from top-left (0..1). */
    val headlightX: Float,
    val headlightY: Float,
    /** Subtle factory trim accent used when spotlighting the showroom bay. */
    val brandAccent: Color,
)

/**
 * Verified millimeter-aligned side-profile semi-trailer sprite descriptor.
 * All trailers have rear doors on the LEFT and kingpin / gooseneck nose on the RIGHT.
 * Bottom edge (y = 1.0f) corresponds directly to the tire-to-road contact patch.
 */
data class RigTrailerSprite(
    val equipmentType: EquipmentType,
    val oemLabel: String,
    @param:DrawableRes val drawableRes: Int,
    /** Native trimmed width / height ratio. */
    val aspectRatio: Float,
    /** Overlap fraction measured from the trailer's RIGHT edge back to the kingpin latch center. */
    val kingpinFromRightFraction: Float,
    /** Trailer height relative to the tractor head's height (matches real 4.0m EU height & tire scale). */
    val relativeHeightToHead: Float,
    /** Real-world combined length in meters (used by the CAD telemetry ruler overlay). */
    val combinedLengthMeters: Float,
    val axleLabel: String,
    val accent: Color,
)

/**
 * Modular catalog of photorealistic orthographic side-profile tractor heads and semi-trailers
 * composited at runtime inside [com.example.ui.components.ModularRigStage].
 */
object RigSpriteLibrary {

    val headsByManufacturer: Map<String, RigHeadSprite> = mapOf(
        "volvo" to RigHeadSprite(
            manufacturerId = "volvo",
            displayName = "Volvo FH16 Aero",
            drawableRes = R.drawable.rig_head_volvo,
            aspectRatio = 821f / 548f,
            fifthWheelXFraction = 0.255f,
            fifthWheelHeightFromBottom = 0.315f,
            headlightX = 0.985f,
            headlightY = 0.855f,
            brandAccent = HighwayAmber,
        ),
        "mercedes" to RigHeadSprite(
            manufacturerId = "mercedes",
            displayName = "Mercedes-Benz Actros L",
            drawableRes = R.drawable.rig_head_mercedes,
            aspectRatio = 900f / 551f,
            fifthWheelXFraction = 0.265f,
            fifthWheelHeightFromBottom = 0.320f,
            headlightX = 0.985f,
            headlightY = 0.805f,
            brandAccent = MaritimeCyan,
        ),
        "scania" to RigHeadSprite(
            manufacturerId = "scania",
            displayName = "Scania S770 V8",
            drawableRes = R.drawable.rig_head_scania,
            aspectRatio = 900f / 504f,
            fifthWheelXFraction = 0.335f,
            fifthWheelHeightFromBottom = 0.318f,
            headlightX = 0.975f,
            headlightY = 0.785f,
            brandAccent = Color(0xFFFF7043),
        ),
        "man" to RigHeadSprite(
            manufacturerId = "man",
            displayName = "MAN TGX 18.640 Lion S",
            drawableRes = R.drawable.rig_head_man,
            aspectRatio = 900f / 541f,
            fifthWheelXFraction = 0.310f,
            fifthWheelHeightFromBottom = 0.320f,
            headlightX = 0.972f,
            headlightY = 0.790f,
            brandAccent = SignalEmerald,
        ),
    )

    val trailersByEquipment: Map<EquipmentType, RigTrailerSprite> = mapOf(
        EquipmentType.REEFER to RigTrailerSprite(
            equipmentType = EquipmentType.REEFER,
            oemLabel = "Schmitz Cargobull • Thermo King SLXi",
            drawableRes = R.drawable.rig_trailer_reefer,
            aspectRatio = 1100f / 428f,
            kingpinFromRightFraction = 0.115f,
            relativeHeightToHead = 0.93f,
            combinedLengthMeters = 16.5f,
            axleLabel = "3-Axle Reefer",
            accent = MaritimeCyan,
        ),
        EquipmentType.CURTAINSIDER to RigTrailerSprite(
            equipmentType = EquipmentType.CURTAINSIDER,
            oemLabel = "Krone Profi Liner Tautliner",
            drawableRes = R.drawable.rig_trailer_curtain,
            aspectRatio = 1100f / 401f,
            kingpinFromRightFraction = 0.105f,
            relativeHeightToHead = 0.91f,
            combinedLengthMeters = 16.5f,
            axleLabel = "3-Axle Mega",
            accent = HighwayAmber,
        ),
        EquipmentType.DRY_VAN to RigTrailerSprite(
            equipmentType = EquipmentType.DRY_VAN,
            oemLabel = "Kögel Box Aero Dry Van",
            drawableRes = R.drawable.rig_trailer_dryvan,
            aspectRatio = 1100f / 401f,
            kingpinFromRightFraction = 0.120f,
            relativeHeightToHead = 0.92f,
            combinedLengthMeters = 16.5f,
            axleLabel = "3-Axle Aero",
            accent = Color(0xFF94A3B8),
        ),
        EquipmentType.TANKER to RigTrailerSprite(
            equipmentType = EquipmentType.TANKER,
            oemLabel = "Feldbinder Stainless ADR Tank",
            drawableRes = R.drawable.rig_trailer_tanker,
            aspectRatio = 1100f / 384f,
            kingpinFromRightFraction = 0.130f,
            relativeHeightToHead = 0.90f,
            combinedLengthMeters = 16.0f,
            axleLabel = "3-Axle ADR",
            accent = Color(0xFFFF7043),
        ),
        EquipmentType.LOWBOY to RigTrailerSprite(
            equipmentType = EquipmentType.LOWBOY,
            oemLabel = "Faymonville Lowboy • Excavator Load",
            drawableRes = R.drawable.rig_trailer_lowboy,
            aspectRatio = 1100f / 343f,
            kingpinFromRightFraction = 0.105f,
            relativeHeightToHead = 0.81f,
            combinedLengthMeters = 18.8f,
            axleLabel = "3-Axle Lowbed",
            accent = HighwayAmber,
        ),
        EquipmentType.FLATBED to RigTrailerSprite(
            equipmentType = EquipmentType.FLATBED,
            oemLabel = "Kögel Cargo Flatbed • Steel Load",
            drawableRes = R.drawable.rig_trailer_flatbed,
            aspectRatio = 1100f / 291f,
            kingpinFromRightFraction = 0.110f,
            relativeHeightToHead = 0.67f,
            combinedLengthMeters = 16.5f,
            axleLabel = "3-Axle Flat",
            accent = Color(0xFFCBD5E1),
        ),
        EquipmentType.INTERMODAL to RigTrailerSprite(
            equipmentType = EquipmentType.INTERMODAL,
            oemLabel = "40ft High-Cube ISO Chassis",
            drawableRes = R.drawable.rig_trailer_intermodal,
            aspectRatio = 1100f / 392f,
            kingpinFromRightFraction = 0.120f,
            relativeHeightToHead = 0.91f,
            combinedLengthMeters = 16.5f,
            axleLabel = "3-Axle ISO",
            accent = MaritimeCyan,
        ),
        EquipmentType.DOUBLE_TRAILER to RigTrailerSprite(
            equipmentType = EquipmentType.DOUBLE_TRAILER,
            oemLabel = "EcoCombi 25.25m B-Double",
            drawableRes = R.drawable.rig_trailer_double,
            aspectRatio = 1100f / 218f,
            kingpinFromRightFraction = 0.085f,
            relativeHeightToHead = 0.82f,
            combinedLengthMeters = 25.25f,
            axleLabel = "6-Axle B-Double",
            accent = SignalEmerald,
        ),
    )

    fun resolveHead(manufacturerId: String?): RigHeadSprite =
        headsByManufacturer[manufacturerId?.lowercase()] ?: headsByManufacturer.getValue("volvo")

    fun resolveTrailer(equipmentType: EquipmentType?): RigTrailerSprite? =
        equipmentType?.let { trailersByEquipment[it] }
}
