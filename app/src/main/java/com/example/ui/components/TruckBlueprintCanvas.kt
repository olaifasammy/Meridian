package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ComputedVehicleSpecs
import com.example.game.EquipmentType
import com.example.game.RealTrailerCatalog
import com.example.game.TransportMode
import com.example.game.TruckBuildConfig
import com.example.media.MediaLibrary
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.StrongBorder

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
 * Interactive 3D-inspired CAD Telemetry Blueprint Canvas that reacts live to every chassis,
 * engine HP, cabin roof height, diesel tank volume, tire compound, semi-trailer, paint livery,
 * and EU license plate modification.
 */
@Composable
fun TruckBlueprintStage(
    config: TruckBuildConfig,
    specs: ComputedVehicleSpecs,
    manufacturerId: String,
    platePreview: String,
    isGovRegistered: Boolean = false,
    onPlateClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val liveryPair = VEHICLE_LIVERY_PRESETS.getOrElse(config.liveryIndex) { VEHICLE_LIVERY_PRESETS.first() }
    val animLivery by animateColorAsState(
        targetValue = liveryPair.second,
        animationSpec = tween(260),
        label = "blueprint_livery",
    )
    val animTireRim by animateColorAsState(
        targetValue = config.tire.rimAccent,
        animationSpec = tween(240),
        label = "blueprint_rim",
    )
    val animRoofRatio by animateFloatAsState(
        targetValue = config.cabin.roofHeightRatio,
        animationSpec = tween(280, easing = FastOutSlowInEasing),
        label = "blueprint_roof",
    )
    val animTankRatio by animateFloatAsState(
        targetValue = config.tank.visualLengthRatio,
        animationSpec = tween(280, easing = FastOutSlowInEasing),
        label = "blueprint_tank",
    )
    val engineCoreColor by animateColorAsState(
        targetValue = when {
            config.engine.hp >= 700 -> Color(0xFFFF6D3B)
            config.engine.hp >= 580 -> HighwayAmber
            else -> MaritimeCyan
        },
        animationSpec = tween(260),
        label = "engine_heat_core",
    )
    val infiniteTransition = rememberInfiniteTransition(label = "blueprint_wind_tunnel")
    val windPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 64f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wind_phase",
    )
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "engine_pulse",
    )

    val trailerSpec = RealTrailerCatalog.specFor(config.equipmentType)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF040B16), Color(0xFF091628), Color(0xFF050A14)),
                ),
            ),
    ) {
        // Full-bleed CAD Hologram Drawing
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 18.dp, bottom = 22.dp),
        ) {
            // Perspective blueprint grid + floor reflection glow
            val step = 20.dp.toPx()
            var gx = 0f
            while (gx < size.width) {
                drawLine(
                    color = Color(0xFF17304D).copy(alpha = 0.42f),
                    start = Offset(gx, 0f),
                    end = Offset(gx, size.height),
                    strokeWidth = 1f,
                )
                gx += step
            }
            var gy = 0f
            while (gy < size.height) {
                drawLine(
                    color = Color(0xFF17304D).copy(alpha = 0.35f),
                    start = Offset(0f, gy),
                    end = Offset(size.width, gy),
                    strokeWidth = 1f,
                )
                gy += step
            }

            val roadY = size.height * 0.80f

            // Floor spotlight glow beneath vehicle
            drawRect(
                brush = Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.25f to animLivery.copy(alpha = 0.14f),
                    0.75f to MaritimeCyan.copy(alpha = 0.16f),
                    1.0f to Color.Transparent,
                ),
                topLeft = Offset(0f, roadY),
                size = Size(size.width, size.height - roadY),
            )
            drawLine(
                color = StrongBorder,
                start = Offset(8.dp.toPx(), roadY),
                end = Offset(size.width - 8.dp.toPx(), roadY),
                strokeWidth = 2.dp.toPx(),
            )

            val wheelRadius = 10.dp.toPx()
            val wheelY = roadY - wheelRadius

            val tractorRightX = size.width * 0.93f
            val tractorLeftX = size.width * 0.63f
            val tractorWidth = tractorRightX - tractorLeftX
            val chassisY = wheelY - 6.dp.toPx()

            // Animated wind-tunnel aerodynamic streamlines curving over cabin & trailer
            val cabTopPreviewY = (chassisY - 4.dp.toPx()) - (54.dp.toPx() * animRoofRatio)
            val aeroDash = PathEffect.dashPathEffect(floatArrayOf(22f, 18f), phase = -windPhase)
            listOf(-14.dp.toPx(), -6.dp.toPx()).forEachIndexed { idx, yOff ->
                val aeroPath = Path().apply {
                    moveTo(tractorRightX + 18.dp.toPx(), cabTopPreviewY + 26.dp.toPx() - idx * 8.dp.toPx())
                    cubicTo(
                        tractorRightX - 10.dp.toPx(),
                        cabTopPreviewY + yOff,
                        tractorLeftX - 10.dp.toPx(),
                        cabTopPreviewY - 6.dp.toPx() + yOff * 0.4f,
                        size.width * 0.04f,
                        cabTopPreviewY - 4.dp.toPx() + yOff * 0.4f,
                    )
                }
                drawPath(
                    path = aeroPath,
                    color = (if (config.cabin.aeroFuelFactor <= 0.95) SignalEmerald else MaritimeCyan).copy(alpha = 0.45f),
                    style = Stroke(width = 1.6.dp.toPx(), pathEffect = aeroDash),
                )
            }

            // Tractor heavy steel frame rail
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(tractorLeftX - 8.dp.toPx(), chassisY - 4.dp.toPx()),
                size = Size(tractorWidth + 8.dp.toPx(), 7.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )

            // Semi-Trailer attached to fifth wheel
            val fifthWheelX = tractorLeftX + tractorWidth * 0.28f
            drawSemiTrailer(
                eq = config.equipmentType,
                leftX = size.width * 0.05f,
                rightX = fifthWheelX + 4.dp.toPx(),
                chassisY = chassisY,
                wheelY = wheelY,
                wheelRadius = wheelRadius,
                liveryColor = animLivery,
                rimColor = animTireRim,
            )

            // Dual Diesel Fuel Tanks scaled dynamically by TankOption
            val steerX = tractorRightX - tractorWidth * 0.21f
            val driveBaseX = tractorLeftX + tractorWidth * 0.14f
            val tankSpanMax = (steerX - driveBaseX) * 0.68f
            val tankWidth = tankSpanMax * animTankRatio
            val tankX = steerX - wheelRadius - 5.dp.toPx() - tankWidth
            if (tankWidth > 4f) {
                drawRoundRect(
                    color = Color(0xFFD1D9E6),
                    topLeft = Offset(tankX, chassisY - 11.dp.toPx()),
                    size = Size(tankWidth, 12.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                )
                // Inner fuel energy strip
                drawRoundRect(
                    color = HighwayAmber.copy(alpha = 0.65f),
                    topLeft = Offset(tankX + 3.dp.toPx(), chassisY - 7.dp.toPx()),
                    size = Size((tankWidth - 6.dp.toPx()).coerceAtLeast(2f), 4.dp.toPx()),
                    cornerRadius = CornerRadius(1.dp.toPx()),
                )
                drawLine(
                    color = Color(0xFF475569),
                    start = Offset(tankX + tankWidth * 0.35f, chassisY - 11.dp.toPx()),
                    end = Offset(tankX + tankWidth * 0.35f, chassisY + 1.dp.toPx()),
                    strokeWidth = 1.6f,
                )
                drawLine(
                    color = Color(0xFF475569),
                    start = Offset(tankX + tankWidth * 0.70f, chassisY - 11.dp.toPx()),
                    end = Offset(tankX + tankWidth * 0.70f, chassisY + 1.dp.toPx()),
                    strokeWidth = 1.6f,
                )
            }

            // Tractor Cabin (height scaled dynamically by CabinOption + styled by OEM)
            val cabBaseY = chassisY - 4.dp.toPx()
            val cabRightX = tractorRightX - 2.dp.toPx()
            val cabLength = tractorWidth * if (config.cabin.sleeperBunks == 0) 0.50f else if (config.cabin.sleeperBunks == 2) 0.69f else 0.59f
            val cabLeftX = cabRightX - cabLength
            val cabHeight = 54.dp.toPx() * animRoofRatio
            val cabTopY = cabBaseY - cabHeight

            val cabColor = when (manufacturerId) {
                "volvo" -> Color(0xFF1D3B5E)
                "mercedes" -> Color(0xFF1E2633)
                "scania" -> Color(0xFF331B29)
                "man" -> Color(0xFF282D3A)
                else -> Color(0xFF243044)
            }

            val cabPath = Path().apply {
                moveTo(cabLeftX, cabBaseY)
                lineTo(cabLeftX, cabTopY + 7.dp.toPx())
                lineTo(cabLeftX + 7.dp.toPx(), cabTopY)
                lineTo(cabRightX - 13.dp.toPx(), cabTopY)
                lineTo(cabRightX - 3.dp.toPx(), cabTopY + cabHeight * 0.43f)
                lineTo(cabRightX, cabBaseY - 4.dp.toPx())
                lineTo(cabRightX - 3.dp.toPx(), cabBaseY)
                close()
            }
            drawPath(path = cabPath, color = cabColor)
            drawPath(
                path = cabPath,
                color = animLivery.copy(alpha = 0.85f),
                style = Stroke(width = 1.6.dp.toPx()),
            )

            // X-Ray Powertrain Heat Core inside tractor nose (proportional to HP!)
            val engineBoxW = cabLength * 0.44f
            val engineBoxH = 14.dp.toPx()
            drawCircle(
                color = engineCoreColor.copy(alpha = 0.25f * pulseGlow),
                radius = 15.dp.toPx(),
                center = Offset(cabRightX - engineBoxW * 0.55f, cabBaseY - 9.dp.toPx()),
            )
            drawRoundRect(
                color = engineCoreColor.copy(alpha = 0.82f * pulseGlow),
                topLeft = Offset(cabRightX - engineBoxW - 6.dp.toPx(), cabBaseY - 16.dp.toPx()),
                size = Size(engineBoxW, engineBoxH),
                cornerRadius = CornerRadius(3.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx()),
            )

            // Glowing DRL Headlight beam
            drawCircle(
                color = Color(0xFFE0F2FE),
                radius = 3.2.dp.toPx(),
                center = Offset(cabRightX - 2.dp.toPx(), cabBaseY - 8.dp.toPx()),
            )
            drawPath(
                path = Path().apply {
                    moveTo(cabRightX, cabBaseY - 8.dp.toPx())
                    lineTo(size.width, cabBaseY - 18.dp.toPx())
                    lineTo(size.width, roadY)
                    close()
                },
                color = Color(0xFFE0F2FE).copy(alpha = 0.08f),
            )

            // Livery stripe along cab flank
            drawLine(
                color = animLivery,
                start = Offset(cabLeftX + 2.dp.toPx(), cabBaseY - cabHeight * 0.28f),
                end = Offset(cabRightX - 2.dp.toPx(), cabBaseY - cabHeight * 0.28f),
                strokeWidth = 3.2.dp.toPx(),
            )

            // Windshield glass
            val glassPath = Path().apply {
                moveTo(cabRightX - 20.dp.toPx(), cabTopY + 8.dp.toPx())
                lineTo(cabRightX - 12.dp.toPx(), cabTopY + 8.dp.toPx())
                lineTo(cabRightX - 5.dp.toPx(), cabTopY + cabHeight * 0.41f)
                lineTo(cabRightX - 20.dp.toPx(), cabTopY + cabHeight * 0.41f)
                close()
            }
            drawPath(path = glassPath, color = MaritimeCyan.copy(alpha = 0.72f))

            // Tractor Axles driven by ChassisConfig.axles (2 = 4x2, 3 = 6x2/6x4, 4 = 8x4)
            drawTruckWheel(Offset(steerX, wheelY), wheelRadius, animTireRim, isDriven = false)
            when (config.chassis.axles) {
                2 -> drawTruckWheel(Offset(driveBaseX, wheelY), wheelRadius, animTireRim, isDriven = true)
                3 -> {
                    drawTruckWheel(Offset(driveBaseX, wheelY), wheelRadius, animTireRim, isDriven = true)
                    drawTruckWheel(Offset(driveBaseX + 21.dp.toPx(), wheelY), wheelRadius, animTireRim, isDriven = config.chassis.drivenAxles >= 2)
                }
                else -> {
                    drawTruckWheel(Offset(steerX - 21.dp.toPx(), wheelY), wheelRadius, animTireRim, isDriven = false)
                    drawTruckWheel(Offset(driveBaseX, wheelY), wheelRadius, animTireRim, isDriven = true)
                    drawTruckWheel(Offset(driveBaseX + 21.dp.toPx(), wheelY), wheelRadius, animTireRim, isDriven = true)
                }
            }
        }

        // Top Floating Telemetry Overlay (EU Plate Badge + HP/Torque Readout)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Clickable 3D EU License Plate Stamp
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = Color(0xFFF3F6FA),
                    border = BorderStroke(1.2.dp, Color(0xFF0F172A)),
                    modifier = Modifier
                        .then(
                            if (onPlateClick != null) {
                                Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onPlateClick() }
                            } else Modifier,
                        ),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(13.dp)
                                .height(20.dp)
                                .background(Color(0xFF1D4ED8)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("EU", color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Text(
                            text = platePreview.ifBlank { "EU-TMP-101" },
                            color = Color(0xFF0F172A),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = if (isGovRegistered) "GOV REGISTERED" else "TEMP PLATE",
                    color = if (isGovRegistered) SignalEmerald else HighwayAmber,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                )
            }
            Text(
                text = "${specs.horsepower} HP • ${specs.torqueNm} Nm • ${config.chassis.shortLabel}",
                color = engineCoreColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        // Bottom Floating Trailer OEM Callout Strip
        trailerSpec?.let { tr ->
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(Color(0xAA050A14))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${tr.oemName} • ${tr.axleSpec}",
                    color = config.equipmentType.accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${liveryPair.first} • ${specs.maxRangeKm} km",
                    color = InkSecondary,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private fun DrawScope.drawTruckWheel(
    center: Offset,
    radius: Float,
    rimAccent: Color,
    isDriven: Boolean,
) {
    drawCircle(color = Color(0xFF0A0E14), radius = radius, center = center)
    drawCircle(
        color = rimAccent.copy(alpha = 0.9f),
        radius = radius * 0.64f,
        center = center,
        style = Stroke(width = 1.8.dp.toPx()),
    )
    drawCircle(
        color = if (isDriven) HighwayAmber else Color(0xFFCBD5E1),
        radius = radius * 0.30f,
        center = center,
    )
}

private fun DrawScope.drawSemiTrailer(
    eq: EquipmentType,
    leftX: Float,
    rightX: Float,
    chassisY: Float,
    wheelY: Float,
    wheelRadius: Float,
    liveryColor: Color,
    rimColor: Color,
) {
    val width = rightX - leftX
    when (eq) {
        EquipmentType.LOWBOY -> {
            val gooseneckX = rightX - width * 0.24f
            val deckLowY = wheelY - 1.dp.toPx()
            drawLine(Color(0xFF475569), Offset(rightX, chassisY), Offset(gooseneckX, chassisY), strokeWidth = 4.dp.toPx())
            drawLine(Color(0xFF475569), Offset(gooseneckX, chassisY), Offset(gooseneckX - 10.dp.toPx(), deckLowY), strokeWidth = 4.dp.toPx())
            drawRoundRect(
                color = Color(0xFF334155),
                topLeft = Offset(leftX, deckLowY - 4.dp.toPx()),
                size = Size(gooseneckX - 10.dp.toPx() - leftX, 5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
            drawRoundRect(
                color = HighwayAmber.copy(alpha = 0.88f),
                topLeft = Offset(leftX + width * 0.22f, deckLowY - 26.dp.toPx()),
                size = Size(width * 0.34f, 20.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx()),
            )
            drawRoundRect(
                color = Color(0xFF1E293B),
                topLeft = Offset(leftX + width * 0.18f, deckLowY - 9.dp.toPx()),
                size = Size(width * 0.42f, 5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
            repeat(4) { i ->
                drawTruckWheel(Offset(leftX + 16.dp.toPx() + i * 17.dp.toPx(), wheelY), wheelRadius * 0.86f, rimColor, false)
            }
        }

        EquipmentType.FLATBED -> {
            drawRoundRect(Color(0xFF334155), Offset(leftX, chassisY - 4.dp.toPx()), Size(width, 5.dp.toPx()), CornerRadius(2.dp.toPx()))
            drawRect(liveryColor, Offset(rightX - 5.dp.toPx(), chassisY - 32.dp.toPx()), Size(4.dp.toPx(), 28.dp.toPx()))
            drawRoundRect(Color(0xFF64748B), Offset(leftX + 10.dp.toPx(), chassisY - 18.dp.toPx()), Size(width - 24.dp.toPx(), 13.dp.toPx()), CornerRadius(2.dp.toPx()))
            repeat(4) { i ->
                val sx = leftX + (i + 1) * (width / 5f)
                drawLine(liveryColor, Offset(sx, chassisY - 24.dp.toPx()), Offset(sx, chassisY - 4.dp.toPx()), strokeWidth = 2.dp.toPx())
            }
            repeat(3) { i ->
                drawTruckWheel(Offset(leftX + 20.dp.toPx() + i * 20.dp.toPx(), wheelY), wheelRadius, rimColor, false)
            }
        }

        EquipmentType.TANKER -> {
            drawRoundRect(Color(0xFF334155), Offset(leftX, chassisY - 3.dp.toPx()), Size(width, 4.dp.toPx()), CornerRadius(2.dp.toPx()))
            drawRoundRect(Color(0xFFDCE4EE), Offset(leftX + 2.dp.toPx(), chassisY - 48.dp.toPx()), Size(width - 6.dp.toPx(), 45.dp.toPx()), CornerRadius(21.dp.toPx()))
            drawLine(liveryColor, Offset(leftX + 10.dp.toPx(), chassisY - 24.dp.toPx()), Offset(rightX - 12.dp.toPx(), chassisY - 24.dp.toPx()), strokeWidth = 4.dp.toPx())
            drawRect(HighwayAmber, Offset(leftX + 14.dp.toPx(), chassisY - 36.dp.toPx()), Size(13.dp.toPx(), 7.dp.toPx()))
            repeat(3) { i ->
                drawTruckWheel(Offset(leftX + 20.dp.toPx() + i * 20.dp.toPx(), wheelY), wheelRadius, rimColor, false)
            }
        }

        EquipmentType.DOUBLE_TRAILER -> {
            val midGap = 6.dp.toPx()
            val subW = (width - midGap) / 2f
            drawRoundRect(Color(0xFF1D2B3D), Offset(leftX, chassisY - 52.dp.toPx()), Size(subW, 48.dp.toPx()), CornerRadius(3.dp.toPx()))
            drawRoundRect(Color(0xFF1D2B3D), Offset(leftX + subW + midGap, chassisY - 52.dp.toPx()), Size(subW, 48.dp.toPx()), CornerRadius(3.dp.toPx()))
            drawLine(Color(0xFF64748B), Offset(leftX + subW, chassisY - 4.dp.toPx()), Offset(leftX + subW + midGap, chassisY - 4.dp.toPx()), strokeWidth = 3.dp.toPx())
            drawLine(liveryColor, Offset(leftX + 4.dp.toPx(), chassisY - 15.dp.toPx()), Offset(leftX + subW - 4.dp.toPx(), chassisY - 15.dp.toPx()), strokeWidth = 4.dp.toPx())
            drawLine(liveryColor, Offset(leftX + subW + midGap + 4.dp.toPx(), chassisY - 15.dp.toPx()), Offset(rightX - 4.dp.toPx(), chassisY - 15.dp.toPx()), strokeWidth = 4.dp.toPx())
            listOf(0.10f, 0.21f, 0.42f, 0.62f, 0.74f).forEach { pct ->
                drawTruckWheel(Offset(leftX + width * pct, wheelY), wheelRadius * 0.92f, rimColor, false)
            }
        }

        EquipmentType.INTERMODAL -> {
            drawRoundRect(Color(0xFF334155), Offset(leftX, chassisY - 4.dp.toPx()), Size(width, 5.dp.toPx()), CornerRadius(2.dp.toPx()))
            drawRoundRect(MaritimeCyan.copy(alpha = 0.85f), Offset(leftX + 4.dp.toPx(), chassisY - 54.dp.toPx()), Size(width - 8.dp.toPx(), 49.dp.toPx()), CornerRadius(2.dp.toPx()))
            val ribs = 12
            repeat(ribs) { idx ->
                val rx = leftX + 10.dp.toPx() + idx * ((width - 20.dp.toPx()) / ribs)
                drawLine(Color(0xFF0A2540).copy(alpha = 0.48f), Offset(rx, chassisY - 51.dp.toPx()), Offset(rx, chassisY - 8.dp.toPx()), strokeWidth = 2.dp.toPx())
            }
            repeat(3) { i ->
                drawTruckWheel(Offset(leftX + 20.dp.toPx() + i * 20.dp.toPx(), wheelY), wheelRadius, rimColor, false)
            }
        }

        else -> {
            val bodyColor = when (eq) {
                EquipmentType.REEFER -> Color(0xFFE2E8F0)
                EquipmentType.DRY_VAN -> Color(0xFF1F2D42)
                else -> Color(0xFF283548)
            }
            drawRoundRect(bodyColor, Offset(leftX, chassisY - 56.dp.toPx()), Size(width - 3.dp.toPx(), 52.dp.toPx()), CornerRadius(3.dp.toPx()))
            drawLine(liveryColor, Offset(leftX + 4.dp.toPx(), chassisY - 15.dp.toPx()), Offset(rightX - 7.dp.toPx(), chassisY - 15.dp.toPx()), strokeWidth = 4.dp.toPx())
            if (eq == EquipmentType.REEFER) {
                drawRoundRect(Color(0xFF0EA5E9), Offset(rightX - 12.dp.toPx(), chassisY - 53.dp.toPx()), Size(10.dp.toPx(), 20.dp.toPx()), CornerRadius(2.dp.toPx()))
            } else if (eq == EquipmentType.CURTAINSIDER) {
                repeat(7) { idx ->
                    val sx = leftX + 12.dp.toPx() + idx * ((width - 24.dp.toPx()) / 7f)
                    drawLine(Color(0xFF475569), Offset(sx, chassisY - 52.dp.toPx()), Offset(sx, chassisY - 19.dp.toPx()), strokeWidth = 1.4.dp.toPx())
                }
            }
            repeat(3) { i ->
                drawTruckWheel(Offset(leftX + 20.dp.toPx() + i * 20.dp.toPx(), wheelY), wheelRadius, rimColor, false)
            }
        }
    }
}
