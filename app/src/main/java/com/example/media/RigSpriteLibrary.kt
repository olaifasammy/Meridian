package com.example.media

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.game.EquipmentType
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald

/**
 * Verified millimeter-aligned side-profile tractor head & semi-trailer sprite catalog.
 *
 * IMPORTANT FOR CATALOG EXPANSION:
 * Read `VEHICLE_RIG_PIPELINE.md` in the repository root before adding new trucks or trailers.
 * Key invariants enforced by [com.example.ui.components.ModularRigStage] and [com.example.ui.components.drawChassisAxleOverlay]:
 * - All tractor heads face RIGHT as 4×2 base units with bottom tires flush near y = 0.995.
 * - Extra axles (6×2 / 6×4 / 8×4) ALWAYS deploy forward of [RigChassisAnchors.rearWheelX] (never rearward)
 *   using [RigChassisAnchors.chassisSplitX] + [RigChassisAnchors.ballastStretchRatio] on 8×4 so hitched
 *   trailers never overlap the rearmost drive tire.
 * - Every trailer must satisfy cab-gap (>= 0.08*headH), landing-gear clearance (>= 0.01*headH), and
 *   flush fifth-wheel saddle seating via [RigTrailerSprite.wheelBottomY] & [RigTrailerSprite.apronBottomY].
 */
data class RigChassisAnchors(
    /** Baked rear drive tire horizontal center (0..1 of head width). */
    val rearWheelX: Float,
    /** Baked front steer tire horizontal center (0..1 of head width). */
    val frontWheelX: Float,
    /** Exact baked tire center Y (0..1 of head height) matching WebP contact patch. */
    val wheelCenterY: Float,
    /** Tire outer radius expressed as fraction of head height. */
    val wheelRadiusRatio: Float,
    /** Top/bottom Y edges of the steel ladder chassis rail (0..1 of head height). */
    val railTopY: Float,
    val railBottomY: Float,
    /** Fuel tank bay horizontal span (between rear mudguard & AdBlue/exhaust box). */
    val tankStartX: Float,
    val tankEndX: Float,
    val tankTopY: Float,
    val tankBottomY: Float,
    /** Horizontal center for the added 3rd axle ahead of the rear drive tire (6×2 / 6×4 / 8×4). */
    val forwardPusherAxleX: Float,
    /** Clean open chassis rail split X (0..1) where cab & front axle telescope forward on 8×4. */
    val chassisSplitX: Float,
    /** Normalized frame stretch added ahead of chassisSplitX in 8×4 (1 axle bay). */
    val ballastStretchRatio: Float,
    /** Exact upper rear cab wall X (0..1) for compact V8 vertical exhaust stacks. */
    val cabRearWallX: Float,
    /** Lower front radiator grille edge X and vertical slot span (0..1) above headlamps. */
    val grilleX: Float,
    val grilleTopY: Float,
    val grilleBottomY: Float,
    /** Normalized lower-cowl engine bay box (0..1) directly above front steer wheel arch for brief X-ray cutaway. */
    val hoodX: Float,
    val hoodY: Float,
    val hoodW: Float,
    val hoodH: Float,
)

data class RigHeadSprite(
    val manufacturerId: String,
    val displayName: String,
    @param:DrawableRes val drawableRes: Int,
    /** Native trimmed width / height ratio. */
    val aspectRatio: Float,
    /** Horizontal position of the fifth-wheel kingpin latch center from LEFT edge (0..1). */
    val fifthWheelXFraction: Float,
    /** Vertical position of the fifth-wheel saddle top plate measured from BOTTOM edge (0..1). */
    val fifthWheelHeightFromBottom: Float,
    /** Horizontal position of the rear cab wall / air deflector from LEFT edge (0..1). */
    val cabBackXFraction: Float,
    /** Headlight beam emitter coordinate from top-left (0..1). */
    val headlightX: Float,
    val headlightY: Float,
    /** Subtle factory trim accent used when spotlighting the showroom bay. */
    val brandAccent: Color,
    /** Exact axle, frame rail, and fuel tank coordinates for Option-A hardware overlays. */
    val chassisAnchors: RigChassisAnchors,
)

/**
 * Verified millimeter-aligned side-profile semi-trailer sprite descriptor.
 * All trailers have rear doors on the LEFT and kingpin / gooseneck nose on the RIGHT.
 * [wheelBottomY] anchors the trailer tires flush onto floorY, while [apronBottomY] and
 * [relativeHeightToHead] dock the gooseneck skid plate flush onto the tractor's fifth wheel.
 */
data class RigTrailerSprite(
    val equipmentType: EquipmentType,
    val oemLabel: String,
    @param:DrawableRes val drawableRes: Int,
    /** Native trimmed width / height ratio. */
    val aspectRatio: Float,
    /** Overlap fraction measured from the trailer's RIGHT edge back to the kingpin latch center. */
    val kingpinFromRightFraction: Float,
    /** Normalized Y of the bottom of the trailer's rubber tires (0..1 from top). */
    val wheelBottomY: Float,
    /** Normalized Y of the front gooseneck / kingpin skid plate underside (0..1 from top). */
    val apronBottomY: Float,
    /** Trailer height relative to the tractor head's height (calibrated for 0.323 fifth-wheel saddle). */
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
            fifthWheelHeightFromBottom = 0.318f,
            cabBackXFraction = 0.530f,
            headlightX = 0.985f,
            headlightY = 0.855f,
            brandAccent = HighwayAmber,
            chassisAnchors = RigChassisAnchors(
                rearWheelX = 0.148f,
                frontWheelX = 0.769f,
                wheelCenterY = 0.867f,
                wheelRadiusRatio = 0.126f,
                railTopY = 0.728f,
                railBottomY = 0.778f,
                tankStartX = 0.344f,
                tankEndX = 0.610f,
                tankTopY = 0.746f,
                tankBottomY = 0.918f,
                forwardPusherAxleX = 0.334f,
                chassisSplitX = 0.435f,
                ballastStretchRatio = 0.180f,
                cabRearWallX = 0.568f,
                grilleX = 0.990f,
                grilleTopY = 0.540f,
                grilleBottomY = 0.720f,
                hoodX = 0.655f,
                hoodY = 0.565f,
                hoodW = 0.235f,
                hoodH = 0.135f,
            ),
        ),
        "mercedes" to RigHeadSprite(
            manufacturerId = "mercedes",
            displayName = "Mercedes-Benz Actros L",
            drawableRes = R.drawable.rig_head_mercedes,
            aspectRatio = 900f / 551f,
            fifthWheelXFraction = 0.270f,
            fifthWheelHeightFromBottom = 0.323f,
            cabBackXFraction = 0.585f,
            headlightX = 0.985f,
            headlightY = 0.805f,
            brandAccent = MaritimeCyan,
            chassisAnchors = RigChassisAnchors(
                rearWheelX = 0.160f,
                frontWheelX = 0.775f,
                wheelCenterY = 0.868f,
                wheelRadiusRatio = 0.128f,
                railTopY = 0.730f,
                railBottomY = 0.776f,
                tankStartX = 0.328f,
                tankEndX = 0.506f,
                tankTopY = 0.744f,
                tankBottomY = 0.918f,
                forwardPusherAxleX = 0.331f,
                chassisSplitX = 0.425f,
                ballastStretchRatio = 0.168f,
                cabRearWallX = 0.594f,
                grilleX = 0.990f,
                grilleTopY = 0.535f,
                grilleBottomY = 0.715f,
                hoodX = 0.665f,
                hoodY = 0.570f,
                hoodW = 0.235f,
                hoodH = 0.135f,
            ),
        ),
        "scania" to RigHeadSprite(
            manufacturerId = "scania",
            displayName = "Scania S770 V8",
            drawableRes = R.drawable.rig_head_scania,
            aspectRatio = 900f / 504f,
            fifthWheelXFraction = 0.335f,
            fifthWheelHeightFromBottom = 0.333f,
            cabBackXFraction = 0.594f,
            headlightX = 0.975f,
            headlightY = 0.785f,
            brandAccent = Color(0xFFFF7043),
            chassisAnchors = RigChassisAnchors(
                rearWheelX = 0.247f,
                frontWheelX = 0.788f,
                wheelCenterY = 0.866f,
                wheelRadiusRatio = 0.130f,
                railTopY = 0.722f,
                railBottomY = 0.774f,
                tankStartX = 0.372f,
                tankEndX = 0.552f,
                tankTopY = 0.738f,
                tankBottomY = 0.916f,
                forwardPusherAxleX = 0.405f,
                chassisSplitX = 0.488f,
                ballastStretchRatio = 0.156f,
                cabRearWallX = 0.603f,
                grilleX = 0.980f,
                grilleTopY = 0.530f,
                grilleBottomY = 0.700f,
                hoodX = 0.675f,
                hoodY = 0.560f,
                hoodW = 0.230f,
                hoodH = 0.135f,
            ),
        ),
        "man" to RigHeadSprite(
            manufacturerId = "man",
            displayName = "MAN TGX 18.640 Lion S",
            drawableRes = R.drawable.rig_head_man,
            aspectRatio = 900f / 541f,
            fifthWheelXFraction = 0.280f,
            fifthWheelHeightFromBottom = 0.325f,
            cabBackXFraction = 0.578f,
            headlightX = 0.972f,
            headlightY = 0.790f,
            brandAccent = SignalEmerald,
            chassisAnchors = RigChassisAnchors(
                rearWheelX = 0.180f,
                frontWheelX = 0.764f,
                wheelCenterY = 0.869f,
                wheelRadiusRatio = 0.128f,
                railTopY = 0.732f,
                railBottomY = 0.778f,
                tankStartX = 0.285f,
                tankEndX = 0.530f,
                tankTopY = 0.745f,
                tankBottomY = 0.916f,
                forwardPusherAxleX = 0.351f,
                chassisSplitX = 0.440f,
                ballastStretchRatio = 0.165f,
                cabRearWallX = 0.578f,
                grilleX = 0.974f,
                grilleTopY = 0.525f,
                grilleBottomY = 0.690f,
                hoodX = 0.655f,
                hoodY = 0.565f,
                hoodW = 0.235f,
                hoodH = 0.135f,
            ),
        ),
    )

    val trailersByEquipment: Map<EquipmentType, RigTrailerSprite> = mapOf(
        EquipmentType.REEFER to RigTrailerSprite(
            equipmentType = EquipmentType.REEFER,
            oemLabel = "Schmitz Cargobull • Thermo King SLXi",
            drawableRes = R.drawable.rig_trailer_reefer,
            aspectRatio = 1100f / 428f,
            kingpinFromRightFraction = 0.096f,
            wheelBottomY = 0.995f,
            apronBottomY = 0.701f,
            relativeHeightToHead = 1.035f,
            combinedLengthMeters = 16.5f,
            axleLabel = "3-Axle Reefer",
            accent = MaritimeCyan,
        ),
        EquipmentType.CURTAINSIDER to RigTrailerSprite(
            equipmentType = EquipmentType.CURTAINSIDER,
            oemLabel = "Krone Profi Liner Tautliner",
            drawableRes = R.drawable.rig_trailer_curtain,
            aspectRatio = 1100f / 401f,
            kingpinFromRightFraction = 0.100f,
            wheelBottomY = 0.975f,
            apronBottomY = 0.691f,
            relativeHeightToHead = 1.060f,
            combinedLengthMeters = 16.5f,
            axleLabel = "3-Axle Mega",
            accent = HighwayAmber,
        ),
        EquipmentType.DRY_VAN to RigTrailerSprite(
            equipmentType = EquipmentType.DRY_VAN,
            oemLabel = "Kögel Box Aero Dry Van",
            drawableRes = R.drawable.rig_trailer_dryvan,
            aspectRatio = 1100f / 401f,
            kingpinFromRightFraction = 0.086f,
            wheelBottomY = 0.998f,
            apronBottomY = 0.691f,
            relativeHeightToHead = 1.030f,
            combinedLengthMeters = 16.5f,
            axleLabel = "3-Axle Aero",
            accent = Color(0xFF94A3B8),
        ),
        EquipmentType.TANKER to RigTrailerSprite(
            equipmentType = EquipmentType.TANKER,
            oemLabel = "Feldbinder Stainless ADR Tank",
            drawableRes = R.drawable.rig_trailer_tanker,
            aspectRatio = 1100f / 384f,
            kingpinFromRightFraction = 0.110f,
            wheelBottomY = 0.997f,
            apronBottomY = 0.656f,
            relativeHeightToHead = 0.920f,
            combinedLengthMeters = 16.0f,
            axleLabel = "3-Axle ADR",
            accent = Color(0xFFFF7043),
        ),
        EquipmentType.LOWBOY to RigTrailerSprite(
            equipmentType = EquipmentType.LOWBOY,
            oemLabel = "Faymonville Lowboy • Excavator Load",
            drawableRes = R.drawable.rig_trailer_lowboy,
            aspectRatio = 1100f / 343f,
            kingpinFromRightFraction = 0.082f,
            wheelBottomY = 0.997f,
            apronBottomY = 0.586f,
            relativeHeightToHead = 0.765f,
            combinedLengthMeters = 18.8f,
            axleLabel = "3-Axle Lowbed",
            accent = HighwayAmber,
        ),
        EquipmentType.FLATBED to RigTrailerSprite(
            equipmentType = EquipmentType.FLATBED,
            oemLabel = "Kögel Cargo Flatbed • Steel Load",
            drawableRes = R.drawable.rig_trailer_flatbed,
            aspectRatio = 1100f / 291f,
            kingpinFromRightFraction = 0.100f,
            wheelBottomY = 0.997f,
            apronBottomY = 0.615f,
            relativeHeightToHead = 0.815f,
            combinedLengthMeters = 16.5f,
            axleLabel = "3-Axle Flat",
            accent = Color(0xFFCBD5E1),
        ),
        EquipmentType.INTERMODAL to RigTrailerSprite(
            equipmentType = EquipmentType.INTERMODAL,
            oemLabel = "40ft High-Cube ISO Chassis",
            drawableRes = R.drawable.rig_trailer_intermodal,
            aspectRatio = 1100f / 392f,
            kingpinFromRightFraction = 0.094f,
            wheelBottomY = 0.997f,
            apronBottomY = 0.694f,
            relativeHeightToHead = 1.020f,
            combinedLengthMeters = 16.5f,
            axleLabel = "3-Axle ISO",
            accent = MaritimeCyan,
        ),
        EquipmentType.DOUBLE_TRAILER to RigTrailerSprite(
            equipmentType = EquipmentType.DOUBLE_TRAILER,
            oemLabel = "EcoCombi 25.25m B-Double",
            drawableRes = R.drawable.rig_trailer_double,
            aspectRatio = 1100f / 218f,
            kingpinFromRightFraction = 0.056f,
            wheelBottomY = 0.995f,
            apronBottomY = 0.716f,
            relativeHeightToHead = 1.065f,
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
