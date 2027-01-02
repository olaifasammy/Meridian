package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.game.ChassisConfig
import com.example.game.EngineOption
import com.example.game.TankOption
import com.example.game.TireOption
import com.example.media.RigChassisAnchors
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws the animated side-mounted fuel tank module inside the tractor's chassis bay.
 *
 * When a player switches between 600L / 1,000L / 1,450L:
 * - A recessed dark-steel chassis backing fills the bay so smaller tanks visually *shrink*.
 * - A photorealistic brushed-aluminum cylindrical tank smoothly expands/contracts with spring physics.
 * - Rubber-lined mounting straps (2 / 3 / 4), filler caps, side step ribs, and bolt-lock sparks update live.
 * - A crisp metallic light sweep glides across the aluminum shell after each swap.
 */
fun DrawScope.drawFuelTankOverlay(
    anchors: RigChassisAnchors,
    headLeftPx: Float,
    headTopPx: Float,
    headW: Float,
    headH: Float,
    /** Animated width fraction (0.48 = 600L, 0.76 = 1,000L, 1.00 = 1,450L). */
    animatedLengthRatio: Float,
    /** Animated strap/bolt opacity & sheen sweep phase (0..1, 0 = idle). */
    sheenProgress: Float,
    /** Brief lock flare intensity (0..1) triggered when tank snaps into place. */
    lockFlash: Float,
    /** 0..1 progress of 3rd mid-axle (6×2 / 6×4 / 8×4). */
    thirdAxleProgress: Float = 0f,
    /** 0..1 progress of 4th ballast axle + cab frame stretch (8×4). */
    fourthAxleProgress: Float = 0f,
    tankOption: TankOption,
    accentColor: Color,
    isDarkStyleFrame: Boolean = false,
    isElectric: Boolean = false,
) {
    val wheelR = headH * anchors.wheelRadiusRatio
    val stretchFrac = fourthAxleProgress.coerceIn(0f, 1f)
    val stretchPx = headW * anchors.ballastStretchRatio * stretchFrac

    val baseSlotLeft = headLeftPx + headW * anchors.tankStartX
    val slotRight = headLeftPx + headW * anchors.tankEndX + stretchPx
    val slotTop = headTopPx + headH * anchors.tankTopY
    val slotBottom = headTopPx + headH * anchors.tankBottomY
    val baseSlotW = (slotRight - baseSlotLeft).coerceAtLeast(18f)
    val slotH = (slotBottom - slotTop).coerceAtLeast(12f)

    // Clear bay left edge forward of active mid-pusher axles (3rd at forwardPusher, 4th at +ballastStretch)
    val thirdFrac = thirdAxleProgress.coerceIn(0f, 1f)
    val pusherRightEdge = headLeftPx + headW * anchors.forwardPusherAxleX + stretchPx + wheelR * 1.16f
    val activeSlotLeft = maxOf(
        baseSlotLeft,
        baseSlotLeft + (pusherRightEdge - baseSlotLeft) * thirdFrac,
    ).coerceAtMost(slotRight - 14.dp.toPx())
    val activeSlotW = (slotRight - activeSlotLeft).coerceAtLeast(14.dp.toPx())

    // 1. Dark recessed chassis bay backing across full bay + stretched rail (masks baked tank cleanly)
    drawRoundRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFF0A0F17),
            0.35f to Color(0xFF131B26),
            1.0f to Color(0xFF05080D),
        ),
        topLeft = Offset(baseSlotLeft - 2f, slotTop - 2f),
        size = Size(baseSlotW + 4f, slotH + 6f),
        cornerRadius = CornerRadius(4f, 4f),
    )

    // Internal frame crossmember & air-brake hose behind empty bay space
    val railMidY = slotTop + slotH * 0.24f
    drawRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(baseSlotLeft, railMidY),
        size = Size(baseSlotW, slotH * 0.22f),
    )
    drawLine(
        color = Color(0xFF334155),
        start = Offset(baseSlotLeft + 4f, slotTop + slotH * 0.62f),
        end = Offset(slotRight - 4f, slotTop + slotH * 0.62f),
        strokeWidth = (slotH * 0.09f).coerceAtLeast(1.5f),
    )

    // 2. Compute animated tank cylinder bounds inside collision-free activeSlotLeft..slotRight
    val clampedRatio = animatedLengthRatio.coerceIn(0.42f, 1.04f)
    if (isElectric) {
        // Sleek high-voltage modular battery pack bay (no diesel cylinder or filler cap!)
        val packW = (activeSlotW * clampedRatio).coerceIn(
            (activeSlotW * 0.44f).coerceAtLeast(14.dp.toPx()),
            activeSlotW * 1.01f,
        )
        val packRight = slotRight - activeSlotW * 0.01f
        val packLeft = (packRight - packW).coerceAtLeast(activeSlotLeft)
        val finalPackW = (packRight - packLeft).coerceAtLeast(12.dp.toPx())
        val packH = slotH * (if (clampedRatio >= 0.88f) 1.0f else if (clampedRatio >= 0.64f) 0.93f else 0.85f)
        val packTop = slotBottom - packH
        val pCorner = (packH * 0.10f).coerceIn(3f, 8f)

        // Recessed shadow backing
        drawRoundRect(
            color = Color(0xFF060B12).copy(alpha = 0.88f),
            topLeft = Offset(baseSlotLeft - 1f, slotTop - 1f),
            size = Size(baseSlotW + 2f, slotH + 3f),
            cornerRadius = CornerRadius(pCorner, pCorner),
        )
        // Armored anodized matte-graphite HV battery casing
        drawRoundRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF334155),
                0.22f to Color(0xFF1F2937),
                0.78f to Color(0xFF111827),
                1.0f to Color(0xFF090D16),
                startY = packTop,
                endY = packTop + packH,
            ),
            topLeft = Offset(packLeft, packTop),
            size = Size(finalPackW, packH),
            cornerRadius = CornerRadius(pCorner, pCorner),
        )
        drawRoundRect(
            color = SignalEmerald.copy(alpha = 0.45f + lockFlash * 0.45f),
            topLeft = Offset(packLeft, packTop),
            size = Size(finalPackW, packH),
            cornerRadius = CornerRadius(pCorner, pCorner),
            style = Stroke(width = 1.dp.toPx()),
        )
        // Modular cell bay segments (2 = STD, 3 = LR, 4 = MAX)
        val cellCount = when (tankOption) {
            TankOption.TANK_600 -> 2
            TankOption.TANK_1000 -> 3
            TankOption.TANK_1450 -> 4
        }
        val gap = 2.5.dp.toPx()
        val cellW = ((finalPackW - gap * (cellCount + 1)) / cellCount).coerceAtLeast(4f)
        val ledY = packTop + packH * 0.24f
        for (i in 0 until cellCount) {
            val cx = packLeft + gap + i * (cellW + gap)
            drawRoundRect(
                color = Color(0xFF0F172A).copy(alpha = 0.72f),
                topLeft = Offset(cx, packTop + packH * 0.14f),
                size = Size(cellW, packH * 0.72f),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
            // High-voltage emerald-cyan busbar status strip inside each pack
            drawLine(
                color = SignalEmerald.copy(alpha = 0.85f),
                start = Offset(cx + cellW * 0.18f, ledY),
                end = Offset(cx + cellW * 0.82f, ledY),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round,
            )
            // Cooling fin seam line
            drawLine(
                color = Color(0xFF475569).copy(alpha = 0.55f),
                start = Offset(cx + cellW * 0.16f, packTop + packH * 0.56f),
                end = Offset(cx + cellW * 0.84f, packTop + packH * 0.56f),
                strokeWidth = 1.dp.toPx(),
            )
        }
        // Subtle metallic sweep shimmer on battery pack upgrade
        if (sheenProgress in 0.01f..0.99f) {
            val sx = packLeft - finalPackW * 0.2f + finalPackW * 1.4f * sheenProgress
            val sw = (finalPackW * 0.24f).coerceAtLeast(10f)
            val a = sin(sheenProgress * PI).toFloat().coerceIn(0f, 1f) * 0.52f
            drawRect(
                brush = Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.5f to SignalEmerald.copy(alpha = a),
                    1.0f to Color.Transparent,
                    startX = sx - sw,
                    endX = sx + sw,
                ),
                topLeft = Offset(packLeft, packTop),
                size = Size(finalPackW, packH),
            )
        }
        if (lockFlash > 0.02f) {
            drawRoundRect(
                color = SignalEmerald.copy(alpha = lockFlash * 0.85f),
                topLeft = Offset(packLeft - 1.5f, packTop - 1.5f),
                size = Size(finalPackW + 3f, packH + 3f),
                cornerRadius = CornerRadius(pCorner + 1.5f, pCorner + 1.5f),
                style = Stroke(width = 2.dp.toPx()),
            )
        }
        return
    }
    val tankW = (activeSlotW * clampedRatio).coerceIn(
        (activeSlotW * 0.44f).coerceAtLeast(11.dp.toPx()),
        activeSlotW * 1.01f,
    )
    val tankRight = slotRight - activeSlotW * 0.01f
    val tankLeft = (tankRight - tankW).coerceAtLeast(activeSlotLeft)
    val finalTankW = (tankRight - tankLeft).coerceAtLeast(10.dp.toPx())
    val isTwin = clampedRatio >= 0.88f
    val heightScale = when {
        isTwin -> 1.00f
        clampedRatio >= 0.64f -> 0.94f
        else -> 0.84f
    }
    val tankH = slotH * heightScale
    val tankTop = slotBottom - tankH
    val corner = (tankH * 0.19f).coerceIn(3f, 14f).coerceAtMost(finalTankW * 0.35f)

    // 3. Drop shadow under aluminum tank shell
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(tankLeft + 1f, tankTop + 3f),
        size = Size(finalTankW, tankH + 1f),
        cornerRadius = CornerRadius(corner, corner),
    )

    // 4. Photorealistic Brushed-Aluminum (or Gunmetal for MAN) cylindrical body shading
    val bodyBrush = if (isDarkStyleFrame) {
        Brush.verticalGradient(
            0.0f to Color(0xFF64748B),
            0.16f to Color(0xFF475569),
            0.42f to Color(0xFF334155),
            0.78f to Color(0xFF1E293B),
            1.0f to Color(0xFF0F172A),
            startY = tankTop,
            endY = tankTop + tankH,
        )
    } else {
        Brush.verticalGradient(
            0.0f to Color(0xFFCBD5E1),
            0.14f to Color(0xFFF1F5F9),
            0.30f to Color(0xFFB8C4D4),
            0.55f to Color(0xFF8E9CB0),
            0.82f to Color(0xFF566376),
            1.0f to Color(0xFF283241),
            startY = tankTop,
            endY = tankTop + tankH,
        )
    }
    drawRoundRect(
        brush = bodyBrush,
        topLeft = Offset(tankLeft, tankTop),
        size = Size(finalTankW, tankH),
        cornerRadius = CornerRadius(corner, corner),
    )

    // Subtle crisp metallic edge outline
    drawRoundRect(
        color = Color.White.copy(alpha = if (isDarkStyleFrame) 0.16f else 0.30f),
        topLeft = Offset(tankLeft, tankTop),
        size = Size(finalTankW, tankH),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 1.dp.toPx()),
    )

    // Specular horizontal highlight streak along upper cylinder crown
    if (finalTankW > corner * 1.4f) {
        drawLine(
            brush = Brush.horizontalGradient(
                0.0f to Color.Transparent,
                0.15f to Color.White.copy(alpha = 0.55f),
                0.85f to Color.White.copy(alpha = 0.45f),
                1.0f to Color.Transparent,
                startX = tankLeft,
                endX = tankRight,
            ),
            start = Offset(tankLeft + corner * 0.6f, tankTop + tankH * 0.18f),
            end = Offset(tankRight - corner * 0.6f, tankTop + tankH * 0.18f),
            strokeWidth = (tankH * 0.08f).coerceAtLeast(1.2f),
        )
    }

    // Twin-tank center weld seam when 1,450L Expedition Twin is installed
    if (isTwin && finalTankW >= 22.dp.toPx()) {
        val seamX = tankLeft + finalTankW * 0.50f
        drawLine(
            color = Color(0xFF0F172A).copy(alpha = 0.85f),
            start = Offset(seamX, tankTop + 1f),
            end = Offset(seamX, tankTop + tankH - 1f),
            strokeWidth = 2.dp.toPx(),
        )
        drawLine(
            color = Color.White.copy(alpha = 0.25f),
            start = Offset(seamX + 1.4.dp.toPx(), tankTop + 2f),
            end = Offset(seamX + 1.4.dp.toPx(), tankTop + tankH - 2f),
            strokeWidth = 0.8.dp.toPx(),
        )
    }

    // Recessed side step-plate grip (drawn when bay has room)
    if (finalTankW >= baseSlotW * 0.52f) {
        val stepW = (finalTankW * 0.17f).coerceAtLeast(8f)
        val stepH = tankH * 0.30f
        val stepX = tankRight - stepW - finalTankW * 0.12f
        val stepY = tankTop + tankH * 0.36f
        drawRoundRect(
            color = Color(0xFF1E293B).copy(alpha = 0.55f),
            topLeft = Offset(stepX, stepY),
            size = Size(stepW, stepH),
            cornerRadius = CornerRadius(3f, 3f),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.28f),
            topLeft = Offset(stepX, stepY),
            size = Size(stepW, stepH),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(width = 0.9.dp.toPx()),
        )
    }

    // 5. Heavy Black Rubber-Lined Stainless Mounting Straps (2 / 3 / 4 straps by capacity)
    val strapFractions = when {
        finalTankW < 20.dp.toPx() -> listOf(0.28f, 0.72f)
        tankOption == TankOption.TANK_600 -> listOf(0.24f, 0.76f)
        tankOption == TankOption.TANK_1000 -> listOf(0.18f, 0.50f, 0.82f)
        else -> listOf(0.13f, 0.38f, 0.63f, 0.87f)
    }
    val strapW = minOf((tankH * 0.085f).coerceIn(2.4f, 6.0f), finalTankW * 0.10f).coerceAtLeast(1.6f)
    strapFractions.forEach { frac ->
        val sx = tankLeft + finalTankW * frac - strapW * 0.5f
        drawRect(
            brush = Brush.horizontalGradient(
                0.0f to Color(0xFF090D14),
                0.5f to Color(0xFF263142),
                1.0f to Color(0xFF090D14),
                startX = sx,
                endX = sx + strapW,
            ),
            topLeft = Offset(sx, tankTop - 1f),
            size = Size(strapW, tankH + 2f),
        )
        drawCircle(
            color = if (lockFlash > 0.05f) accentColor.copy(alpha = 0.65f + 0.35f * lockFlash) else Color(0xFF94A3B8),
            radius = (strapW * 0.42f).coerceAtLeast(1.2f),
            center = Offset(sx + strapW * 0.5f, tankTop + tankH - strapW * 0.6f),
        )
    }

    // 6. Chrome Diesel Cap + Blue AdBlue/Twin Auxiliary Cap on top crown
    val capHalfW = minOf(3.8.dp.toPx(), finalTankW * 0.16f)
    val dieselCapX = tankLeft + finalTankW * (if (isTwin && finalTankW >= 22.dp.toPx()) 0.25f else 0.44f)
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(dieselCapX - capHalfW, tankTop - 3.dp.toPx()),
        size = Size(capHalfW * 2f, 4.dp.toPx()),
        cornerRadius = CornerRadius(2f, 2f),
    )
    drawRoundRect(
        color = Color(0xFFE2E8F0),
        topLeft = Offset(dieselCapX - capHalfW * 0.75f, tankTop - 2.6.dp.toPx()),
        size = Size(capHalfW * 1.5f, 2.2.dp.toPx()),
        cornerRadius = CornerRadius(1f, 1f),
    )
    if (isTwin && finalTankW >= 22.dp.toPx()) {
        val auxCapX = tankLeft + finalTankW * 0.74f
        drawRoundRect(
            color = Color(0xFF0284C7),
            topLeft = Offset(auxCapX - capHalfW * 0.85f, tankTop - 3.dp.toPx()),
            size = Size(capHalfW * 1.7f, 3.6.dp.toPx()),
            cornerRadius = CornerRadius(2f, 2f),
        )
    }

    // 7. Animated Diagonal Specular Sheen Sweep on Tank Upgrade
    if (sheenProgress in 0.01f..0.99f) {
        val sheenX = tankLeft - finalTankW * 0.25f + (finalTankW * 1.50f) * sheenProgress
        val sheenHalf = (finalTankW * 0.22f).coerceAtLeast(10f)
        val alpha = sin(sheenProgress * PI).toFloat().coerceIn(0f, 1f) * 0.62f
        val sheenPath = Path().apply {
            moveTo(sheenX - sheenHalf * 0.35f, tankTop)
            lineTo(sheenX + sheenHalf * 0.65f, tankTop)
            lineTo(sheenX + sheenHalf * 0.15f, tankTop + tankH)
            lineTo(sheenX - sheenHalf * 0.85f, tankTop + tankH)
            close()
        }
        drawPath(
            path = sheenPath,
            brush = Brush.horizontalGradient(
                0.0f to Color.Transparent,
                0.5f to Color.White.copy(alpha = alpha),
                1.0f to Color.Transparent,
                startX = sheenX - sheenHalf,
                endX = sheenX + sheenHalf,
            ),
        )
    }

    // 8. Wrench-Lock Accent Glow Border when snapped into place
    if (lockFlash > 0.02f) {
        drawRoundRect(
            color = accentColor.copy(alpha = lockFlash * 0.85f),
            topLeft = Offset(tankLeft - 1.5f, tankTop - 1.5f),
            size = Size(finalTankW + 3f, tankH + 3f),
            cornerRadius = CornerRadius(corner + 1.5f, corner + 1.5f),
            style = Stroke(width = 2.dp.toPx()),
        )
    }
}

/**
 * Draws animated 3rd (6×2 / 6×4) & 4th (8×4) mid-chassis axles ahead of the rear drive wheel,
 * seamless stretched steel ladder-frame rails on 8×4, tandem/tridem drive bogie beams,
 * and pneumatic lock pulses while keeping the rearmost tire 100% clear of any hitched trailer.
 */
fun DrawScope.drawChassisAxleOverlay(
    anchors: RigChassisAnchors,
    headLeftPx: Float,
    headTopPx: Float,
    headW: Float,
    headH: Float,
    floorY: Float,
    suspensionPx: Float,
    idleBobPx: Float,
    /** 0f = hidden (4×2), 1f = deployed 3rd mid-axle ahead of rear drive (6×2 / 6×4 / 8×4). */
    thirdAxleProgress: Float,
    /** 0f = hidden, 1f = stretched frame + deployed 4th tridem axle (8×4). */
    fourthAxleProgress: Float,
    /** Target active chassis config (determines hub style, bogie beam & accent color). */
    chassis: ChassisConfig,
    /** Brief pulse (0..1) when chassis locks into place. */
    lockFlash: Float,
    /** True when showing subtle CAD callouts. */
    showCadOverlay: Boolean,
    /** Active tire compound so procedural mid/tridem axles match front & rear wheels. */
    tireOption: TireOption = TireOption.TIRE_ALL_ROUTE,
    /** Staggered tire swap progress (0..1, 1f = settled). */
    tireSwapProgress: Float = 1f,
    /** Brief bolt torque flash (0..1) on tire change. */
    tireTorqueFlash: Float = 0f,
) {
    val wheelR = headH * anchors.wheelRadiusRatio
    val baseWheelCenterY = headTopPx + headH * anchors.wheelCenterY + idleBobPx * 0.25f + suspensionPx * 0.45f
    val stretchFrac = fourthAxleProgress.coerceIn(0f, 1f)
    val stretchPx = headW * anchors.ballastStretchRatio * stretchFrac

    val rearWheelX = headLeftPx + headW * anchors.rearWheelX
    val thirdAxleX = headLeftPx + headW * anchors.forwardPusherAxleX
    val fourthAxleX = thirdAxleX + headW * anchors.ballastStretchRatio
    val frontSteerX = headLeftPx + headW * anchors.frontWheelX + stretchPx

    val railTop = headTopPx + headH * anchors.railTopY + idleBobPx + suspensionPx
    val railBottom = headTopPx + headH * anchors.railBottomY + idleBobPx + suspensionPx
    val railH = (railBottom - railTop).coerceAtLeast(4f)

    // 1. Heavy-Duty Steel Ladder-Frame Gusset & 8×4 Stretched Rail Extension
    val railIntensity = thirdAxleProgress.coerceIn(0f, 1f)
    if (railIntensity > 0.02f) {
        val beamStartX = rearWheelX - wheelR * 0.45f
        val beamEndX = maxOf(
            thirdAxleX + wheelR * 0.72f,
            headLeftPx + headW * anchors.chassisSplitX + stretchPx + wheelR * 0.55f,
        )
        drawRoundRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF475569).copy(alpha = 0.88f * railIntensity),
                0.5f to Color(0xFF1E293B).copy(alpha = 0.94f * railIntensity),
                1.0f to Color(0xFF0B111C).copy(alpha = 0.96f * railIntensity),
                startY = railTop,
                endY = railBottom,
            ),
            topLeft = Offset(beamStartX, railTop),
            size = Size((beamEndX - beamStartX).coerceAtLeast(10f), railH),
            cornerRadius = CornerRadius(2f, 2f),
        )
        // Subtle rivet bolt line along reinforced ballast beam
        val rivetStep = (wheelR * 0.40f).coerceAtLeast(7f)
        var rx = beamStartX + rivetStep * 0.55f
        while (rx < beamEndX - 5f) {
            drawCircle(
                color = Color(0xFF94A3B8).copy(alpha = 0.55f * railIntensity),
                radius = 1.05.dp.toPx(),
                center = Offset(rx, railTop + railH * 0.5f),
            )
            rx += rivetStep
        }
        if (lockFlash > 0.04f) {
            drawRect(
                color = chassis.accent.copy(alpha = lockFlash * 0.78f),
                topLeft = Offset(beamStartX, railTop),
                size = Size((beamEndX - beamStartX).coerceAtLeast(10f), 2.dp.toPx()),
            )
        }
    }

    // 2. Added 3rd Axle ahead of rear drive wheel (6×2 Mid-Lift Pusher, 6×4 & 8×4 Twin-Drive)
    if (thirdAxleProgress > 0.02f) {
        val dropOffset = (1f - thirdAxleProgress) * (-wheelR * 1.12f)
        val alpha = (thirdAxleProgress * 1.35f).coerceIn(0f, 1f)
        val isDriven = chassis.drivenAxles >= 2
        val isLiftable = chassis == ChassisConfig.CHASSIS_6X2

        // Heavy tandem / tridem bogie equalizer beam connecting rear drive wheel forward to mid axles
        if (isDriven || thirdAxleProgress > 0.65f) {
            val rightHub = lerpBogie(thirdAxleX, fourthAxleX, fourthAxleProgress)
            drawRect(
                color = Color(0xFF0F172A).copy(alpha = 0.88f * alpha),
                topLeft = Offset(rearWheelX, baseWheelCenterY - wheelR * 0.14f + dropOffset * 0.5f),
                size = Size((rightHub - rearWheelX).coerceAtLeast(4f), wheelR * 0.28f),
            )
            if (isDriven) {
                drawLine(
                    color = chassis.accent.copy(alpha = 0.44f * alpha + lockFlash * 0.52f),
                    start = Offset(rearWheelX, baseWheelCenterY + dropOffset * 0.5f),
                    end = Offset(thirdAxleX, baseWheelCenterY + dropOffset * 0.5f),
                    strokeWidth = 1.9.dp.toPx(),
                )
            }
        }

        val midSwapLocal = ((tireSwapProgress - 0.14f) / 0.68f).coerceIn(0f, 1f)
        val midSpin = (1f - thirdAxleProgress) * -90f + (1f - midSwapLocal) * -180f

        drawHeavyTruckWheel(
            cx = thirdAxleX,
            cy = baseWheelCenterY + dropOffset,
            radius = wheelR,
            floorY = floorY,
            alpha = alpha,
            isDriven = isDriven,
            isLiftable = isLiftable,
            accentColor = if (tireTorqueFlash > 0.08f) tireOption.rimAccent else chassis.accent,
            lockFlash = maxOf(lockFlash, tireTorqueFlash),
            spinAngleDeg = midSpin,
            drawMudguard = true,
            tireOption = tireOption,
        )
    }

    // 3. Added 4th Tridem Mid-Steer Pusher Axle inside stretched 8×4 chassis bay
    if (fourthAxleProgress > 0.02f) {
        val dropOffset = (1f - fourthAxleProgress) * (-wheelR * 1.18f)
        val alpha = (fourthAxleProgress * 1.35f).coerceIn(0f, 1f)
        val midSwapLocal = ((tireSwapProgress - 0.14f) / 0.68f).coerceIn(0f, 1f)
        val fourthSpin = (1f - fourthAxleProgress) * 110f + (1f - midSwapLocal) * -180f
        drawHeavyTruckWheel(
            cx = fourthAxleX,
            cy = baseWheelCenterY + dropOffset,
            radius = wheelR * 0.98f,
            floorY = floorY,
            alpha = alpha,
            isDriven = false,
            isLiftable = true,
            accentColor = if (tireTorqueFlash > 0.08f) tireOption.rimAccent else chassis.accent,
            lockFlash = maxOf(lockFlash, tireTorqueFlash),
            spinAngleDeg = fourthSpin,
            drawMudguard = true,
            tireOption = tireOption,
        )
    }

    // 4. Pneumatic Axle Lock Ring Pulse (brief flash on chassis change)
    if (lockFlash > 0.05f && thirdAxleProgress > 0.5f) {
        val ringR = wheelR * (1.02f + (1f - lockFlash) * 0.34f)
        drawCircle(
            color = chassis.accent.copy(alpha = lockFlash * 0.65f),
            radius = ringR,
            center = Offset(thirdAxleX, baseWheelCenterY),
            style = Stroke(width = 1.8.dp.toPx()),
        )
        if (fourthAxleProgress > 0.5f) {
            drawCircle(
                color = chassis.accent.copy(alpha = lockFlash * 0.65f),
                radius = ringR * 0.98f,
                center = Offset(fourthAxleX, baseWheelCenterY),
                style = Stroke(width = 1.8.dp.toPx()),
            )
        }
    }

    // 5. Optional subtle CAD axle centerlines when CAD Overlay is enabled
    if (showCadOverlay) {
        val allAxles = buildList {
            add(rearWheelX)
            if (thirdAxleProgress > 0.5f) add(thirdAxleX)
            if (fourthAxleProgress > 0.5f) add(fourthAxleX)
            add(frontSteerX)
        }
        allAxles.forEach { ax ->
            drawLine(
                color = (if (chassis.drivenAxles >= 2) HighwayAmber else MaritimeCyan).copy(alpha = 0.68f),
                start = Offset(ax, baseWheelCenterY - wheelR * 1.15f),
                end = Offset(ax, floorY + 7.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
}

private fun lerpBogie(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction.coerceIn(0f, 1f)

/**
 * Draws strictly circular-clipped tire & alloy rim upgrades directly over the baked front steer
 * and rear drive axles, preserving factory wheel arches 100% and keeping OEM All-Route untouched
 * at rest. Animates staggered wheel rotation, pneumatic jack-stand floor pulses, and torque flashes.
 */
fun DrawScope.drawBaseAxleTireOverlays(
    anchors: RigChassisAnchors,
    headLeftPx: Float,
    headTopPx: Float,
    headW: Float,
    headH: Float,
    floorY: Float,
    suspensionPx: Float,
    idleBobPx: Float,
    fourthAxleProgress: Float,
    thirdAxleProgress: Float,
    activeTire: TireOption,
    previousTire: TireOption,
    /** 0f -> 1f staggered swap progress (1f = settled). */
    tireSwapProgress: Float,
    /** Brief lug-bolt torque flash (0..1). */
    tireTorqueFlash: Float,
) {
    val wheelR = headH * anchors.wheelRadiusRatio
    val baseWheelCenterY = headTopPx + headH * anchors.wheelCenterY + idleBobPx * 0.25f + suspensionPx * 0.45f
    val stretchPx = headW * anchors.ballastStretchRatio * fourthAxleProgress.coerceIn(0f, 1f)

    val rearWheelX = headLeftPx + headW * anchors.rearWheelX
    val frontSteerX = headLeftPx + headW * anchors.frontWheelX + stretchPx
    val thirdAxleX = headLeftPx + headW * anchors.forwardPusherAxleX
    val fourthAxleX = thirdAxleX + headW * anchors.ballastStretchRatio

    val frontLocal = (tireSwapProgress / 0.68f).coerceIn(0f, 1f)
    val midLocal = ((tireSwapProgress - 0.14f) / 0.68f).coerceIn(0f, 1f)
    val rearLocal = ((tireSwapProgress - 0.28f) / 0.72f).coerceIn(0f, 1f)

    // 1. Subtle floor jack-stand glow pads beneath active axles during workshop swap
    if (tireSwapProgress in 0.02f..0.96f) {
        val jackAxles = buildList {
            add(rearWheelX to rearLocal)
            if (thirdAxleProgress > 0.5f) add(thirdAxleX to midLocal)
            if (fourthAxleProgress > 0.5f) add(fourthAxleX to midLocal)
            add(frontSteerX to frontLocal)
        }
        jackAxles.forEach { (ax, localP) ->
            val glowAlpha = sin(localP * PI).toFloat().coerceIn(0f, 1f) * 0.55f
            if (glowAlpha > 0.02f) {
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            activeTire.rimAccent.copy(alpha = glowAlpha),
                            Color.Transparent,
                        ),
                        center = Offset(ax, floorY + 1f),
                        radius = wheelR * 1.15f,
                    ),
                    topLeft = Offset(ax - wheelR * 1.05f, floorY - 3.dp.toPx()),
                    size = Size(wheelR * 2.10f, 8.dp.toPx()),
                )
            }
        }
    }

    // 2. Render strictly clipped circular overlays on baked base axles (Front Steer + Rear Drive)
    val drawAxleOverlay = { cx: Float, isDriven: Boolean, localP: Float ->
        val returningToOem = activeTire == TireOption.TIRE_ALL_ROUTE
        val overlayAlpha = if (returningToOem) {
            if (localP >= 0.99f) 0f else (1f - localP).coerceIn(0f, 1f)
        } else {
            1f
        }
        if (overlayAlpha > 0.01f) {
            val compound = if (returningToOem && localP < 0.45f) previousTire else activeTire
            val spinDeg = (1f - localP) * -180f
            val clipCircle = Path().apply {
                addOval(Rect(cx - wheelR, baseWheelCenterY - wheelR, cx + wheelR, baseWheelCenterY + wheelR))
            }
            clipPath(clipCircle) {
                drawHeavyTruckWheel(
                    cx = cx,
                    cy = baseWheelCenterY,
                    radius = wheelR,
                    floorY = floorY,
                    alpha = overlayAlpha,
                    isDriven = isDriven,
                    isLiftable = false,
                    accentColor = activeTire.rimAccent,
                    lockFlash = tireTorqueFlash,
                    spinAngleDeg = spinDeg,
                    drawMudguard = false,
                    tireOption = compound,
                )
            }
        }

        // Crisp 10-lug perimeter torque ring flash when each axle locks in
        if (tireTorqueFlash > 0.04f && localP > 0.72f) {
            val ringR = wheelR * (0.62f + (1f - tireTorqueFlash) * 0.28f)
            drawCircle(
                color = activeTire.rimAccent.copy(alpha = tireTorqueFlash * 0.80f),
                radius = ringR,
                center = Offset(cx, baseWheelCenterY),
                style = Stroke(width = 1.6.dp.toPx()),
            )
        }
    }

    drawAxleOverlay(frontSteerX, false, frontLocal)
    drawAxleOverlay(rearWheelX, true, rearLocal)

    // Mid-axle lock ring flash too when chassis has 3+ axles
    if (tireTorqueFlash > 0.04f && midLocal > 0.72f) {
        val ringR = wheelR * (0.62f + (1f - tireTorqueFlash) * 0.28f)
        if (thirdAxleProgress > 0.5f) {
            drawCircle(
                color = activeTire.rimAccent.copy(alpha = tireTorqueFlash * 0.80f),
                radius = ringR,
                center = Offset(thirdAxleX, baseWheelCenterY),
                style = Stroke(width = 1.6.dp.toPx()),
            )
        }
        if (fourthAxleProgress > 0.5f) {
            drawCircle(
                color = activeTire.rimAccent.copy(alpha = tireTorqueFlash * 0.80f),
                radius = ringR * 0.98f,
                center = Offset(fourthAxleX, baseWheelCenterY),
                style = Stroke(width = 1.6.dp.toPx()),
            )
        }
    }
}

/**
 * Draws non-intrusive, brand-calibrated engine hardware visuals over the tractor cab:
 * - Compact twin vertical perforated chrome V8 exhaust stacks hugging `cabRearWallX` (640+ HP).
 * - Subtle recessed radiator grille intake edge accent (`520+ HP`).
 * - Brief (`1.5s` auto-dissolving) translucent `I6` / `V8` X-ray engine cutaway inside the lower cab cowl.
 */
fun DrawScope.drawPowertrainVisuals(
    anchors: RigChassisAnchors,
    headLeftPx: Float,
    headTopPx: Float,
    headW: Float,
    headH: Float,
    suspensionPx: Float,
    idleBobPx: Float,
    fourthAxleProgress: Float,
    engine: EngineOption,
    /** 0f = stowed, 1f = deployed twin V8 vertical chrome stacks behind cab wall. */
    exhaustStackProgress: Float,
    /** 0..1 animation progress for soft rising exhaust heat wisps on upgrade. */
    exhaustPuffProgress: Float,
    /** 0..1 opacity for temporary 1.5s hood engine-bay X-ray silhouette (0f at rest). */
    engineXrayAlpha: Float,
    isEngineUpgrade: Boolean,
    hasBakedExhaustStacks: Boolean = false,
) {
    val stretchPx = headW * anchors.ballastStretchRatio * fourthAxleProgress.coerceIn(0f, 1f)
    val cabY = headTopPx + idleBobPx + suspensionPx
    val isV8 = !engine.isElectric && engine.hp >= 640
    val isTouring = !engine.isElectric && engine.hp in 520 until 640

    // 1. Compact Twin Perforated Chrome Exhaust Stacks hugging cabRearWallX (diesel without baked stacks only)
    val stackFrac = if (engine.isElectric || hasBakedExhaustStacks) 0f else exhaustStackProgress.coerceIn(0f, 1f)
    if (stackFrac > 0.02f) {
        val stackWallX = headLeftPx + headW * anchors.cabRearWallX + stretchPx
        // Constrained strictly <= 0.026 * headW behind cab wall so trailer air-gap stays wide open
        val stackW = (headW * 0.014f).coerceIn(3.5.dp.toPx(), 7.5.dp.toPx())
        val stackRight = stackWallX - 0.8.dp.toPx()
        val stackLeft = stackRight - stackW
        val stackBottom = cabY + headH * 0.655f
        val fullHeight = headH * 0.545f
        val visibleHeight = fullHeight * stackFrac
        val stackTop = stackBottom - visibleHeight

        // Far-side twin companion stack subtly recessed behind near stack
        drawRoundRect(
            brush = Brush.horizontalGradient(
                0.0f to Color(0xFF1E293B).copy(alpha = 0.85f * stackFrac),
                0.5f to Color(0xFF94A3B8).copy(alpha = 0.85f * stackFrac),
                1.0f to Color(0xFF0F172A).copy(alpha = 0.90f * stackFrac),
                startX = stackLeft - stackW * 0.48f,
                endX = stackLeft + stackW * 0.35f,
            ),
            topLeft = Offset(stackLeft - stackW * 0.48f, stackTop + 2.dp.toPx()),
            size = Size(stackW * 0.82f, (visibleHeight - 2.dp.toPx()).coerceAtLeast(2f)),
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
        )

        // Primary near-side chrome exhaust stack
        drawRoundRect(
            brush = Brush.horizontalGradient(
                0.0f to Color(0xFF475569).copy(alpha = stackFrac),
                0.35f to Color(0xFFF8FAFC).copy(alpha = stackFrac),
                0.68f to Color(0xFFCBD5E1).copy(alpha = stackFrac),
                1.0f to Color(0xFF1E293B).copy(alpha = stackFrac),
                startX = stackLeft,
                endX = stackRight,
            ),
            topLeft = Offset(stackLeft, stackTop),
            size = Size(stackW, visibleHeight.coerceAtLeast(2f)),
            cornerRadius = CornerRadius(1.8.dp.toPx(), 1.8.dp.toPx()),
        )

        // Dark chamfered miter-cut exhaust outlet tip
        if (visibleHeight > 8.dp.toPx()) {
            val tipPath = Path().apply {
                moveTo(stackLeft, stackTop + 2.5.dp.toPx())
                lineTo(stackRight, stackTop)
                lineTo(stackRight, stackTop + 3.dp.toPx())
                lineTo(stackLeft, stackTop + 4.5.dp.toPx())
                close()
            }
            drawPath(tipPath, color = Color(0xFF090D14).copy(alpha = 0.92f * stackFrac))
        }

        // Perforated stainless heat-shield sleeve along lower-mid cab wall
        if (visibleHeight > fullHeight * 0.45f) {
            val shieldTop = stackBottom - visibleHeight * 0.56f
            val shieldH = visibleHeight * 0.44f
            drawRoundRect(
                color = Color(0xFF334155).copy(alpha = 0.65f * stackFrac),
                topLeft = Offset(stackLeft - 0.6.dp.toPx(), shieldTop),
                size = Size(stackW + 1.2.dp.toPx(), shieldH),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
            )
            val perfStep = 3.2.dp.toPx()
            var py = shieldTop + 2.5.dp.toPx()
            while (py < shieldTop + shieldH - 2.dp.toPx()) {
                drawCircle(
                    color = Color(0xFF0F172A).copy(alpha = 0.78f * stackFrac),
                    radius = 0.75.dp.toPx(),
                    center = Offset(stackLeft + stackW * 0.5f, py),
                )
                py += perfStep
            }
        }

        // Soft rising heat-smoke wisps when upgraded into/within V8 tier
        if (exhaustPuffProgress in 0.01f..0.98f) {
            val puffAlpha = sin(exhaustPuffProgress * PI).toFloat().coerceIn(0f, 1f) * 0.36f
            for (i in 0 until 3) {
                val p = (exhaustPuffProgress + i * 0.14f).coerceIn(0f, 1f)
                val wispX = stackLeft + stackW * 0.35f - p * headW * 0.042f - i * 2.dp.toPx()
                val wispY = stackTop - p * headH * 0.13f - i * 1.5.dp.toPx()
                val wispR = (3.5f + p * 7.5f).dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFCBD5E1).copy(alpha = puffAlpha * (1f - p * 0.4f)),
                            Color.Transparent,
                        ),
                        center = Offset(wispX, wispY),
                        radius = wispR,
                    ),
                    radius = wispR,
                    center = Offset(wispX, wispY),
                )
            }
        }
    }

    // 2. Subtle Recessed Radiator Grille Intake Edge Accent (Touring 520+ HP & V8 640+ HP)
    if (isV8 || isTouring) {
        val grilleX = headLeftPx + headW * anchors.grilleX + stretchPx - 1.5.dp.toPx()
        val gTop = cabY + headH * anchors.grilleTopY
        val gBot = cabY + headH * anchors.grilleBottomY
        val grilleColor = if (isV8) Color(0xFFFF7043) else MaritimeCyan
        val grilleAlpha = if (isV8) 0.56f else 0.40f
        drawLine(
            brush = Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.22f to grilleColor.copy(alpha = grilleAlpha),
                0.78f to grilleColor.copy(alpha = grilleAlpha),
                1.0f to Color.Transparent,
                startY = gTop,
                endY = gBot,
            ),
            start = Offset(grilleX, gTop),
            end = Offset(grilleX, gBot),
            strokeWidth = (if (isV8) 1.7.dp else 1.3.dp).toPx(),
            cap = StrokeCap.Round,
        )
        // Subtle recessed horizontal intake louver ticks strictly inside radiator bounds
        val louverCount = if (isV8) 4 else 3
        for (i in 1..louverCount) {
            val ly = gTop + (gBot - gTop) * (i / (louverCount + 1f))
            drawLine(
                color = grilleColor.copy(alpha = grilleAlpha * 0.85f),
                start = Offset(grilleX - 3.dp.toPx(), ly),
                end = Offset(grilleX, ly),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }

    // 3. Temporary 1.5s Auto-Dissolving Hood X-Ray Engine Bay Cutaway (Fades to 0f cleanly at rest)
    val xrayAlpha = engineXrayAlpha.coerceIn(0f, 1f)
    if (xrayAlpha > 0.015f) {
        val bayLeft = headLeftPx + headW * anchors.hoodX + stretchPx
        val bayTop = cabY + headH * anchors.hoodY
        val bayW = (headW * anchors.hoodW).coerceAtLeast(18.dp.toPx())
        val bayH = (headH * anchors.hoodH).coerceAtLeast(12.dp.toPx())
        val xrayAccent = when {
            engine.isElectric -> SignalEmerald
            !isEngineUpgrade -> MaritimeCyan
            isV8 -> Color(0xFFFF7043)
            else -> HighwayAmber
        }

        // Translucent dark-blueprint engine bay cutaway window
        drawRoundRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF060E1B).copy(alpha = 0.84f * xrayAlpha),
                0.5f to Color(0xFF0B182C).copy(alpha = 0.88f * xrayAlpha),
                1.0f to Color(0xFF050A14).copy(alpha = 0.84f * xrayAlpha),
                startY = bayTop,
                endY = bayTop + bayH,
            ),
            topLeft = Offset(bayLeft, bayTop),
            size = Size(bayW, bayH),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
        )
        drawRoundRect(
            color = xrayAccent.copy(alpha = 0.72f * xrayAlpha),
            topLeft = Offset(bayLeft, bayTop),
            size = Size(bayW, bayH),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            style = Stroke(width = 1.2.dp.toPx()),
        )

        if (engine.isElectric) {
            // Zero-Emission 800V Inverter + Dual Copper-Wound e-Motor Stator Cutaway
            val invLeft = bayLeft + bayW * 0.14f
            val invW = bayW * 0.42f
            val invTop = bayTop + bayH * 0.24f
            val invH = bayH * 0.52f
            drawRoundRect(
                color = SignalEmerald.copy(alpha = 0.20f * xrayAlpha),
                topLeft = Offset(invLeft, invTop),
                size = Size(invW, invH),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            )
            drawRoundRect(
                color = SignalEmerald.copy(alpha = 0.88f * xrayAlpha),
                topLeft = Offset(invLeft, invTop),
                size = Size(invW, invH),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )
            // High-voltage bus lines
            drawLine(
                color = MaritimeCyan.copy(alpha = 0.85f * xrayAlpha),
                start = Offset(invLeft + invW, bayTop + bayH * 0.38f),
                end = Offset(bayLeft + bayW * 0.74f, bayTop + bayH * 0.38f),
                strokeWidth = 1.3.dp.toPx(),
            )
            drawLine(
                color = SignalEmerald.copy(alpha = 0.85f * xrayAlpha),
                start = Offset(invLeft + invW, bayTop + bayH * 0.62f),
                end = Offset(bayLeft + bayW * 0.74f, bayTop + bayH * 0.62f),
                strokeWidth = 1.3.dp.toPx(),
            )
            // Spinning permanent-magnet e-motor rotor
            val motorCenter = Offset(bayLeft + bayW * 0.79f, bayTop + bayH * 0.50f)
            val motorR = (bayH * 0.26f).coerceAtLeast(4.dp.toPx())
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SignalEmerald.copy(alpha = 0.75f * xrayAlpha), Color.Transparent),
                    center = motorCenter,
                    radius = motorR * 1.4f,
                ),
                radius = motorR * 1.4f,
                center = motorCenter,
            )
            drawCircle(
                color = SignalEmerald.copy(alpha = 0.92f * xrayAlpha),
                radius = motorR,
                center = motorCenter,
                style = Stroke(width = 1.3.dp.toPx()),
            )
            rotate(degrees = xrayAlpha * 300f, pivot = motorCenter) {
                for (a in 0 until 3) {
                    val ang = a * 60f
                    rotate(degrees = ang, pivot = motorCenter) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.85f * xrayAlpha),
                            start = Offset(motorCenter.x - motorR * 0.62f, motorCenter.y),
                            end = Offset(motorCenter.x + motorR * 0.62f, motorCenter.y),
                            strokeWidth = 0.9.dp.toPx(),
                        )
                    }
                }
            }
            return
        }

        // Internal Diesel Cylinder Block + Glowing Turbocharger Snail Schematic
        val blockLeft = bayLeft + bayW * 0.14f
        val blockW = bayW * 0.56f
        val blockTop = bayTop + bayH * (if (isV8) 0.20f else 0.26f)
        val blockH = bayH * (if (isV8) 0.62f else 0.52f)

        drawRoundRect(
            color = xrayAccent.copy(alpha = 0.22f * xrayAlpha),
            topLeft = Offset(blockLeft, blockTop),
            size = Size(blockW, blockH),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
        )
        drawRoundRect(
            color = xrayAccent.copy(alpha = 0.82f * xrayAlpha),
            topLeft = Offset(blockLeft, blockTop),
            size = Size(blockW, blockH),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = Stroke(width = 1.dp.toPx()),
        )

        if (isV8) {
            // Dual-bank V8 cylinder heads + 4 manifold header runners
            val splitY = blockTop + blockH * 0.44f
            drawLine(
                color = xrayAccent.copy(alpha = 0.78f * xrayAlpha),
                start = Offset(blockLeft + 2.dp.toPx(), splitY),
                end = Offset(blockLeft + blockW - 2.dp.toPx(), splitY),
                strokeWidth = 1.dp.toPx(),
            )
            for (c in 0 until 4) {
                val cx = blockLeft + blockW * (0.16f + c * 0.22f)
                drawCircle(
                    color = HighwayAmber.copy(alpha = 0.90f * xrayAlpha),
                    radius = (blockH * 0.11f).coerceAtLeast(1.4f),
                    center = Offset(cx, blockTop + blockH * 0.24f),
                )
                drawCircle(
                    color = Color(0xFFFF7043).copy(alpha = 0.90f * xrayAlpha),
                    radius = (blockH * 0.11f).coerceAtLeast(1.4f),
                    center = Offset(cx, blockTop + blockH * 0.69f),
                )
            }
        } else {
            // Inline-6 six cylinder heads along top bank
            for (c in 0 until 6) {
                val cx = blockLeft + blockW * (0.12f + c * 0.152f)
                drawCircle(
                    color = xrayAccent.copy(alpha = 0.90f * xrayAlpha),
                    radius = (blockH * 0.11f).coerceAtLeast(1.2f),
                    center = Offset(cx, blockTop + blockH * 0.36f),
                )
            }
        }

        // Glowing Turbocharger Snail & Intercooler Boost Pipe on front edge of block
        val turboCenter = Offset(bayLeft + bayW * 0.82f, bayTop + bayH * 0.50f)
        val turboR = (bayH * 0.24f).coerceAtLeast(4.dp.toPx())
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    xrayAccent.copy(alpha = 0.88f * xrayAlpha),
                    xrayAccent.copy(alpha = 0.18f * xrayAlpha),
                    Color.Transparent,
                ),
                center = turboCenter,
                radius = turboR * 1.45f,
            ),
            radius = turboR * 1.45f,
            center = turboCenter,
        )
        drawCircle(
            color = xrayAccent.copy(alpha = 0.92f * xrayAlpha),
            radius = turboR,
            center = turboCenter,
            style = Stroke(width = 1.2.dp.toPx()),
        )
        drawLine(
            color = xrayAccent.copy(alpha = 0.78f * xrayAlpha),
            start = Offset(blockLeft + blockW, turboCenter.y),
            end = Offset(turboCenter.x - turboR, turboCenter.y),
            strokeWidth = 1.3.dp.toPx(),
        )
        // Spinning impeller blades inside turbo housing
        rotate(degrees = xrayAlpha * 240f, pivot = turboCenter) {
            drawLine(
                color = Color.White.copy(alpha = 0.85f * xrayAlpha),
                start = Offset(turboCenter.x - turboR * 0.65f, turboCenter.y),
                end = Offset(turboCenter.x + turboR * 0.65f, turboCenter.y),
                strokeWidth = 1.dp.toPx(),
            )
            drawLine(
                color = Color.White.copy(alpha = 0.85f * xrayAlpha),
                start = Offset(turboCenter.x, turboCenter.y - turboR * 0.65f),
                end = Offset(turboCenter.x, turboCenter.y + turboR * 0.65f),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
}

/**
 * Renders a realistic side-profile European heavy-duty commercial truck wheel + optional mudguard fender
 * styled distinctly per [TireOption].
 */
private fun DrawScope.drawHeavyTruckWheel(
    cx: Float,
    cy: Float,
    radius: Float,
    floorY: Float,
    alpha: Float,
    isDriven: Boolean,
    isLiftable: Boolean,
    accentColor: Color,
    lockFlash: Float,
    spinAngleDeg: Float,
    drawMudguard: Boolean,
    tireOption: TireOption = TireOption.TIRE_ALL_ROUTE,
) {
    val rimR = radius * 0.56f
    val hubR = radius * 0.24f

    // 1. Grounded contact shadow patch & optional curved composite mudguard ONLY on procedural axles
    if (drawMudguard) {
        val distFromFloor = (floorY - (cy + radius)).coerceAtLeast(0f)
        val shadowFactor = (1f - distFromFloor / (radius * 1.4f)).coerceIn(0.15f, 1f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = 0.72f * alpha * shadowFactor), Color.Transparent),
                center = Offset(cx, floorY + 1f),
                radius = radius * 1.15f,
            ),
            topLeft = Offset(cx - radius * 1.10f, floorY - 5.dp.toPx()),
            size = Size(radius * 2.20f, 11.dp.toPx()),
        )

        val fenderR = radius * 1.14f
        drawArc(
            color = Color(0xFF0A0F17).copy(alpha = 0.94f * alpha),
            startAngle = 192f,
            sweepAngle = 156f,
            useCenter = false,
            topLeft = Offset(cx - fenderR, cy - fenderR),
            size = Size(fenderR * 2f, fenderR * 2f),
            style = Stroke(width = (radius * 0.22f).coerceAtLeast(4f), cap = StrokeCap.Round),
        )
        drawArc(
            color = Color(0xFF64748B).copy(alpha = 0.58f * alpha),
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(cx - fenderR * 1.04f, cy - fenderR * 1.04f),
            size = Size(fenderR * 2.08f, fenderR * 2.08f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
        )
    }

    // Stationary brake disc + Maritime Cyan caliper behind Pro Line 5-twin-spoke wheel
    if (tireOption == TireOption.TIRE_HIGH_SPEED) {
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFF1E293B).copy(alpha = alpha),
                0.70f to Color(0xFF94A3B8).copy(alpha = alpha),
                1.0f to Color(0xFF475569).copy(alpha = alpha),
                center = Offset(cx, cy),
                radius = rimR * 0.88f,
            ),
            radius = rimR * 0.88f,
            center = Offset(cx, cy),
        )
        drawArc(
            color = MaritimeCyan.copy(alpha = 0.92f * alpha),
            startAngle = -38f,
            sweepAngle = 62f,
            useCenter = false,
            topLeft = Offset(cx - rimR * 0.66f, cy - rimR * 0.66f),
            size = Size(rimR * 1.32f, rimR * 1.32f),
            style = Stroke(width = (rimR * 0.24f).coerceAtLeast(2.5f), cap = StrokeCap.Round),
        )
    }

    rotate(degrees = spinAngleDeg, pivot = Offset(cx, cy)) {
        // 2. Vulcanized rubber tire body shaded per compound
        val outerRubberBrush = when (tireOption) {
            TireOption.TIRE_HEAVY_GRIP -> Brush.radialGradient(
                0.0f to Color(0xFF07090D).copy(alpha = alpha),
                0.56f to Color(0xFF181E27).copy(alpha = alpha),
                0.78f to Color(0xFF2D3642).copy(alpha = alpha),
                0.93f to Color(0xFF12161D).copy(alpha = alpha),
                1.0f to Color(0xFF05070A).copy(alpha = alpha),
                center = Offset(cx, cy),
                radius = radius,
            )
            TireOption.TIRE_ECO_ROLL -> Brush.radialGradient(
                0.0f to Color(0xFF0A0F15).copy(alpha = alpha),
                0.56f to Color(0xFF171F29).copy(alpha = alpha),
                0.76f to Color(0xFF25303C).copy(alpha = alpha),
                0.92f to Color(0xFF131920).copy(alpha = alpha),
                1.0f to Color(0xFF06080C).copy(alpha = alpha),
                center = Offset(cx, cy),
                radius = radius,
            )
            else -> Brush.radialGradient(
                0.0f to Color(0xFF090C11).copy(alpha = alpha),
                0.56f to Color(0xFF1A2029).copy(alpha = alpha),
                0.76f to Color(0xFF28313D).copy(alpha = alpha),
                0.92f to Color(0xFF14181F).copy(alpha = alpha),
                1.0f to Color(0xFF06080C).copy(alpha = alpha),
                center = Offset(cx, cy),
                radius = radius,
            )
        }
        drawCircle(
            brush = outerRubberBrush,
            radius = radius,
            center = Offset(cx, cy),
        )

        // Compound-specific rubber sidewall & inner tread pattern (all strictly <= radius)
        when (tireOption) {
            TireOption.TIRE_ECO_ROLL -> {
                // Clean Signal Emerald low-rolling-resistance pinstripe
                drawCircle(
                    color = SignalEmerald.copy(alpha = 0.78f * alpha),
                    radius = radius * 0.78f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.3.dp.toPx()),
                )
            }
            TireOption.TIRE_HEAVY_GRIP -> {
                // Reinforced perimeter shoulder lug notches clipped cleanly inside outer tire edge
                for (i in 0 until 20) {
                    val angle = i * (2.0 * PI / 20.0)
                    val innerR = radius * 0.89f
                    val outerR = radius * 0.985f
                    drawLine(
                        color = Color(0xFF07090D).copy(alpha = 0.88f * alpha),
                        start = Offset(cx + (cos(angle) * innerR).toFloat(), cy + (sin(angle) * innerR).toFloat()),
                        end = Offset(cx + (cos(angle) * outerR).toFloat(), cy + (sin(angle) * outerR).toFloat()),
                        strokeWidth = 1.1.dp.toPx(),
                        cap = StrokeCap.Butt,
                    )
                }
                drawCircle(
                    color = HighwayAmber.copy(alpha = 0.42f * alpha),
                    radius = radius * 0.79f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            TireOption.TIRE_HIGH_SPEED -> {
                // Crisp dual directional shoulder grooves + subtle Maritime Cyan sidewall trim
                drawCircle(
                    color = MaritimeCyan.copy(alpha = 0.48f * alpha),
                    radius = radius * 0.82f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx()),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.12f * alpha),
                    radius = radius * 0.72f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 0.9.dp.toPx()),
                )
            }
            TireOption.TIRE_ALL_ROUTE -> {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f * alpha),
                    radius = radius * 0.80f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
        }

        // 3. Alloy Rim & Cooling/Spoke Architecture per TireOption
        when (tireOption) {
            TireOption.TIRE_ECO_ROLL -> {
                // Smooth mirror-alloy aerodynamic disc wheel cover
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF94A3B8).copy(alpha = alpha),
                        0.42f to Color(0xFFF1F5F9).copy(alpha = alpha),
                        0.78f to Color(0xFFCBD5E1).copy(alpha = alpha),
                        0.93f to Color(0xFF64748B).copy(alpha = alpha),
                        1.0f to Color(0xFF1E293B).copy(alpha = alpha),
                        center = Offset(cx, cy),
                        radius = rimR,
                    ),
                    radius = rimR,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = SignalEmerald.copy(alpha = 0.55f * alpha),
                    radius = rimR * 0.84f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            TireOption.TIRE_HEAVY_GRIP -> {
                // Dark forged gunmetal heavy dish + Highway Amber 10-lug perimeter nuts
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF1E293B).copy(alpha = alpha),
                        0.48f to Color(0xFF475569).copy(alpha = alpha),
                        0.82f to Color(0xFF334155).copy(alpha = alpha),
                        0.95f to Color(0xFF1E293B).copy(alpha = alpha),
                        1.0f to Color(0xFF0F172A).copy(alpha = alpha),
                        center = Offset(cx, cy),
                        radius = rimR,
                    ),
                    radius = rimR,
                    center = Offset(cx, cy),
                )
                val boltRingR = rimR * 0.68f
                for (i in 0 until 10) {
                    val angle = i * (2.0 * PI / 10.0)
                    val vx = cx + (cos(angle) * boltRingR).toFloat()
                    val vy = cy + (sin(angle) * boltRingR).toFloat()
                    drawCircle(
                        color = HighwayAmber.copy(alpha = 0.90f * alpha),
                        radius = (rimR * 0.088f).coerceAtLeast(1.4f),
                        center = Offset(vx, vy),
                    )
                }
            }
            TireOption.TIRE_HIGH_SPEED -> {
                // Outer gloss-black rim lip + 5 crisp twin-spokes over the brake rotor
                drawCircle(
                    color = Color(0xFF0B1017).copy(alpha = alpha),
                    radius = rimR,
                    center = Offset(cx, cy),
                    style = Stroke(width = (rimR * 0.22f).coerceAtLeast(2.2f)),
                )
                for (i in 0 until 5) {
                    val baseA = i * (2.0 * PI / 5.0)
                    for (offsetDeg in listOf(-0.14, 0.14)) {
                        val a = baseA + offsetDeg
                        drawLine(
                            color = Color(0xFF111827).copy(alpha = 0.96f * alpha),
                            start = Offset(cx + (cos(a) * hubR * 0.7f).toFloat(), cy + (sin(a) * hubR * 0.7f).toFloat()),
                            end = Offset(cx + (cos(a) * rimR * 0.92f).toFloat(), cy + (sin(a) * rimR * 0.92f).toFloat()),
                            strokeWidth = (rimR * 0.11f).coerceAtLeast(1.5f),
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = Color(0xFF64748B).copy(alpha = 0.45f * alpha),
                            start = Offset(cx + (cos(a) * hubR * 0.8f).toFloat(), cy + (sin(a) * hubR * 0.8f).toFloat()),
                            end = Offset(cx + (cos(a) * rimR * 0.88f).toFloat(), cy + (sin(a) * rimR * 0.88f).toFloat()),
                            strokeWidth = 0.8.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
            TireOption.TIRE_ALL_ROUTE -> {
                // Recessed Brushed-Steel 10-Lug Euro Commercial Alloy Rim
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color(0xFF475569).copy(alpha = alpha),
                        0.45f to Color(0xFF94A3B8).copy(alpha = alpha),
                        0.78f to Color(0xFFCBD5E1).copy(alpha = alpha),
                        0.92f to Color(0xFF64748B).copy(alpha = alpha),
                        1.0f to Color(0xFF1E293B).copy(alpha = alpha),
                        center = Offset(cx, cy),
                        radius = rimR,
                    ),
                    radius = rimR,
                    center = Offset(cx, cy),
                )
                val slotRingR = rimR * 0.68f
                for (i in 0 until 10) {
                    val angle = i * (2.0 * PI / 10.0)
                    val vx = cx + (cos(angle) * slotRingR).toFloat()
                    val vy = cy + (sin(angle) * slotRingR).toFloat()
                    drawCircle(
                        color = Color(0xFF0F172A).copy(alpha = 0.82f * alpha),
                        radius = (rimR * 0.095f).coerceAtLeast(1.4f),
                        center = Offset(vx, vy),
                    )
                }
            }
        }

        // 4. Center Axle Hub & Lock Cap
        drawCircle(
            color = when (tireOption) {
                TireOption.TIRE_ECO_ROLL -> Color(0xFF94A3B8).copy(alpha = alpha)
                TireOption.TIRE_HEAVY_GRIP -> Color(0xFF1E293B).copy(alpha = alpha)
                TireOption.TIRE_HIGH_SPEED -> Color(0xFF0F172A).copy(alpha = alpha)
                TireOption.TIRE_ALL_ROUTE -> if (isDriven) Color(0xFF1E293B).copy(alpha = alpha) else Color(0xFF64748B).copy(alpha = alpha)
            },
            radius = hubR,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = when {
                lockFlash > 0.08f -> accentColor.copy(alpha = 0.90f * alpha)
                tireOption != TireOption.TIRE_ALL_ROUTE -> tireOption.rimAccent.copy(alpha = 0.82f * alpha)
                isDriven -> HighwayAmber.copy(alpha = 0.72f * alpha)
                isLiftable -> MaritimeCyan.copy(alpha = 0.65f * alpha)
                else -> Color(0xFFCBD5E1).copy(alpha = 0.65f * alpha)
            },
            radius = hubR * 0.56f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx()),
        )
        drawCircle(
            color = Color(0xFF0B111C).copy(alpha = alpha),
            radius = hubR * 0.30f,
            center = Offset(cx, cy),
        )
    }
}
