package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.game.ChassisConfig
import com.example.game.TankOption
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
    /** 0..1 progress of 8×4 forward pusher axle compressing left end of fuel bay. */
    forwardPusherProgress: Float = 0f,
    tankOption: TankOption,
    accentColor: Color,
    isDarkStyleFrame: Boolean = false,
) {
    val baseSlotLeft = headLeftPx + headW * anchors.tankStartX
    val slotRight = headLeftPx + headW * anchors.tankEndX
    val slotTop = headTopPx + headH * anchors.tankTopY
    val slotBottom = headTopPx + headH * anchors.tankBottomY
    val baseSlotW = (slotRight - baseSlotLeft).coerceAtLeast(18f)
    val slotH = (slotBottom - slotTop).coerceAtLeast(12f)

    // When 8×4 deploys a forward tridem pusher axle, compact tank bay forward past pusher tire + fender
    val wheelR = headH * anchors.wheelRadiusRatio
    val pusherRightEdge = headLeftPx + headW * anchors.forwardPusherAxleX + wheelR * 1.16f
    val pusherFrac = forwardPusherProgress.coerceIn(0f, 1f)
    val activeSlotLeft = maxOf(
        baseSlotLeft,
        baseSlotLeft + (pusherRightEdge - baseSlotLeft) * pusherFrac,
    ).coerceAtMost(slotRight - 14.dp.toPx())
    val activeSlotW = (slotRight - activeSlotLeft).coerceAtLeast(14.dp.toPx())

    // 1. Dark recessed chassis bay backing across full original bay (masks uncovered baked tank)
    drawRoundRect(
        brush = Brush.verticalGradient(
            0.0f to Color(0xFF0A0F17),
            0.35f to Color(0xFF131B26),
            1.0f to Color(0xFF05080D),
        ),
        topLeft = Offset(baseSlotLeft - 2f, slotTop - 2f),
        size = Size(baseSlotW + 4f, slotH + 4f),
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
 * Draws animated extra chassis axles, steel tandem/tridem bogie beams, rear chassis frame rail extension
 * with LED tail lamps & mudflap, and pneumatic lock cues when switching 4×2 / 6×2 / 6×4 / 8×4.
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
    /** 0f = hidden (4×2), 1f = fully deployed onto tarmac (6×2 / 6×4 / 8×4). */
    thirdAxleProgress: Float,
    /** 0f = hidden, 1f = fully deployed 4th forward tridem pusher axle (8×4). */
    fourthAxleProgress: Float,
    /** Target active chassis config (determines hub style, bogie beam & accent color). */
    chassis: ChassisConfig,
    /** Brief pulse (0..1) when chassis locks into place. */
    lockFlash: Float,
    /** True when showing subtle CAD callouts. */
    showCadOverlay: Boolean,
) {
    val wheelR = headH * anchors.wheelRadiusRatio
    val baseWheelCenterY = headTopPx + headH * anchors.wheelCenterY + idleBobPx * 0.25f + suspensionPx * 0.45f
    val rearWheelX = headLeftPx + headW * anchors.rearWheelX
    val rearTagX = headLeftPx + headW * anchors.rearTagAxleX
    val forwardPusherX = headLeftPx + headW * anchors.forwardPusherAxleX
    val railTop = headTopPx + headH * anchors.railTopY + idleBobPx + suspensionPx
    val railBottom = headTopPx + headH * anchors.railBottomY + idleBobPx + suspensionPx
    val railH = (railBottom - railTop).coerceAtLeast(4f)

    // 1. Extended Rear Ladder-Frame Steel Rail + Rear Crossmember Taillight Cap (6×2, 6×4, 8×4)
    val railIntensity = thirdAxleProgress.coerceIn(0f, 1f)
    if (railIntensity > 0.02f) {
        val beamStartX = rearTagX - wheelR * 1.18f
        val beamEndX = if (fourthAxleProgress > 0.05f) {
            forwardPusherX + wheelR * 0.88f
        } else {
            rearWheelX + wheelR * 0.35f
        }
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
        // Subtle rivet bolt line along extended heavy ballast beam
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
        // Rear steel bumper cap + LED brake/indicator taillight housing + rear mudflap
        val capW = 3.2.dp.toPx()
        drawRoundRect(
            color = Color(0xFF0F172A).copy(alpha = 0.96f * railIntensity),
            topLeft = Offset(beamStartX - 1f, railTop - 1.dp.toPx()),
            size = Size(capW, railH + 2.5.dp.toPx()),
            cornerRadius = CornerRadius(1.5f, 1.5f),
        )
        drawRect(
            color = Color(0xFFEF4444).copy(alpha = 0.92f * railIntensity),
            topLeft = Offset(beamStartX - 1.2f, railTop + railH * 0.14f),
            size = Size(2.2.dp.toPx(), railH * 0.48f),
        )
        drawRect(
            color = Color(0xFFF59E0B).copy(alpha = 0.90f * railIntensity),
            topLeft = Offset(beamStartX - 1.2f, railTop + railH * 0.66f),
            size = Size(2.2.dp.toPx(), railH * 0.24f),
        )
        // Hanging rubber mudflap behind rear tag wheel
        val flapX = rearTagX - wheelR * 1.12f
        drawRoundRect(
            color = Color(0xFF090D14).copy(alpha = 0.92f * railIntensity),
            topLeft = Offset(flapX, railBottom),
            size = Size(2.4.dp.toPx(), (baseWheelCenterY + wheelR * 0.62f - railBottom).coerceAtLeast(4f)),
            cornerRadius = CornerRadius(1f, 1f),
        )

        if (lockFlash > 0.04f) {
            drawRect(
                color = chassis.accent.copy(alpha = lockFlash * 0.78f),
                topLeft = Offset(beamStartX, railTop),
                size = Size((beamEndX - beamStartX).coerceAtLeast(10f), 2.dp.toPx()),
            )
        }
    }

    // 2. Added 3rd Axle (Rear Tag-Lift on 6×2, Twin-Drive on 6×4 & 8×4)
    if (thirdAxleProgress > 0.02f) {
        val dropOffset = (1f - thirdAxleProgress) * (-wheelR * 1.10f)
        val alpha = (thirdAxleProgress * 1.35f).coerceIn(0f, 1f)
        val isDriven = chassis.drivenAxles >= 2
        val isTagLift = chassis == ChassisConfig.CHASSIS_6X2

        // Heavy tandem / tridem bogie equalizer beam connecting rear axles
        if (isDriven || thirdAxleProgress > 0.65f) {
            val leftHub = rearTagX
            val rightHub = if (fourthAxleProgress > 0.5f) {
                lerpBogie(rearWheelX, forwardPusherX, fourthAxleProgress)
            } else {
                rearWheelX
            }
            drawRect(
                color = Color(0xFF0F172A).copy(alpha = 0.88f * alpha),
                topLeft = Offset(leftHub, baseWheelCenterY - wheelR * 0.14f + dropOffset * 0.5f),
                size = Size((rightHub - leftHub).coerceAtLeast(4f), wheelR * 0.28f),
            )
            if (isDriven) {
                drawLine(
                    color = chassis.accent.copy(alpha = 0.42f * alpha + lockFlash * 0.52f),
                    start = Offset(leftHub, baseWheelCenterY + dropOffset * 0.5f),
                    end = Offset(rearWheelX, baseWheelCenterY + dropOffset * 0.5f),
                    strokeWidth = 1.8.dp.toPx(),
                )
            }
        }

        drawHeavyTruckWheel(
            cx = rearTagX,
            cy = baseWheelCenterY + dropOffset,
            radius = wheelR,
            floorY = floorY,
            alpha = alpha,
            isDriven = isDriven,
            isLiftable = isTagLift,
            accentColor = chassis.accent,
            lockFlash = lockFlash,
            spinAngleDeg = (1f - thirdAxleProgress) * -90f,
            drawMudguard = true,
        )
    }

    // 3. Added 4th Tridem Axle (8×4 Heavy Ballast Pusher ahead of rear drive)
    if (fourthAxleProgress > 0.02f) {
        val dropOffset = (1f - fourthAxleProgress) * (-wheelR * 1.18f)
        val alpha = (fourthAxleProgress * 1.35f).coerceIn(0f, 1f)
        drawHeavyTruckWheel(
            cx = forwardPusherX,
            cy = baseWheelCenterY + dropOffset,
            radius = wheelR * 0.97f,
            floorY = floorY,
            alpha = alpha,
            isDriven = false,
            isLiftable = true,
            accentColor = chassis.accent,
            lockFlash = lockFlash,
            spinAngleDeg = (1f - fourthAxleProgress) * 110f,
            drawMudguard = true,
        )
    }

    // 4. Pneumatic Axle Lock Ring Pulse (brief flash on chassis change)
    if (lockFlash > 0.05f && thirdAxleProgress > 0.5f) {
        val ringR = wheelR * (1.02f + (1f - lockFlash) * 0.34f)
        drawCircle(
            color = chassis.accent.copy(alpha = lockFlash * 0.65f),
            radius = ringR,
            center = Offset(rearTagX, baseWheelCenterY),
            style = Stroke(width = 1.8.dp.toPx()),
        )
        if (fourthAxleProgress > 0.5f) {
            drawCircle(
                color = chassis.accent.copy(alpha = lockFlash * 0.65f),
                radius = ringR * 0.97f,
                center = Offset(forwardPusherX, baseWheelCenterY),
                style = Stroke(width = 1.8.dp.toPx()),
            )
        }
    }

    // 5. Optional subtle CAD axle centerlines when CAD Overlay is enabled
    if (showCadOverlay) {
        val allAxles = buildList {
            if (thirdAxleProgress > 0.5f) add(rearTagX)
            add(rearWheelX)
            if (fourthAxleProgress > 0.5f) add(forwardPusherX)
            add(headLeftPx + headW * anchors.frontWheelX)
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
 * Renders a realistic side-profile European heavy-duty commercial truck wheel + mudguard fender.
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
) {
    val rimR = radius * 0.56f
    val hubR = radius * 0.24f

    // 1. Grounded contact shadow patch beneath tire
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

    // 2. Curved matte-black composite mudguard fender over top wheel arch
    if (drawMudguard) {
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
        // Top rim highlight along mudguard arch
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

    rotate(degrees = spinAngleDeg, pivot = Offset(cx, cy)) {
        // 3. Vulcanized rubber tire body with realistic sidewall shading
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to Color(0xFF090C11).copy(alpha = alpha),
                0.56f to Color(0xFF1A2029).copy(alpha = alpha),
                0.76f to Color(0xFF28313D).copy(alpha = alpha),
                0.92f to Color(0xFF14181F).copy(alpha = alpha),
                1.0f to Color(0xFF06080C).copy(alpha = alpha),
                center = Offset(cx, cy),
                radius = radius,
            ),
            radius = radius,
            center = Offset(cx, cy),
        )

        // Subtle rubber sidewall specular ring
        drawCircle(
            color = Color.White.copy(alpha = 0.08f * alpha),
            radius = radius * 0.80f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx()),
        )

        // 4. Recessed Brushed-Steel 10-Lug Euro Commercial Alloy Rim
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

        // 10 cooling ventilation slots around steel dish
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

        // 5. Center Axle Hub (heavy planetary drive cap vs silver steerable/lift cap)
        drawCircle(
            color = if (isDriven) Color(0xFF1E293B).copy(alpha = alpha) else Color(0xFF64748B).copy(alpha = alpha),
            radius = hubR,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = when {
                lockFlash > 0.08f -> accentColor.copy(alpha = 0.85f * alpha)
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
