package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import com.example.audio.MeridianAudioManager
import com.example.game.DotAndRoadsideSystem
import com.example.game.DotStatus
import com.example.game.DynamicWeatherSystem
import com.example.game.FleetUnit
import com.example.game.OperationalState
import com.example.game.RealRouteRepository
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.media.MediaLibrary
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Real-world style GPS Live Vehicle Inspector overlay triggered when tapping any moving
 * plane, ship, or truck icon on the 3D Globe or flat world map.
 * Plays procedural vehicle engine audio synced to division & motion state.
 */
@Composable
fun VehicleGpsInspector(
    unit: FleetUnit,
    soundEnabled: Boolean,
    currentCash: Double? = null,
    onToggleSound: () -> Unit,
    onLocateOnMap: (FleetUnit) -> Unit,
    onRepair: (String) -> Unit,
    onRoadsideRefuel: (String) -> Unit = {},
    onRestDriver: (String) -> Unit = {},
    onInspectDriver: (String) -> Unit = {},
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val opState = unit.effectiveOperationalState
    val isMoving = opState.isMoving && unit.currentSpeedKmh > 0.5
    var showRepairConfirm by remember { mutableStateOf(false) }

    val engineActive = isMoving || unit.engineRunning
    val shouldPlayAmbient = soundEnabled && engineActive
    LaunchedEffect(unit.id, unit.mode, isMoving, shouldPlayAmbient) {
        if (shouldPlayAmbient) {
            MeridianAudioManager.startDivisionAmbient(unit.mode, isMoving)
        } else {
            MeridianAudioManager.stopAmbient()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            MeridianAudioManager.stopAmbient()
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "gps_live_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Reverse),
        label = "gps_alpha",
    )

    val asg = unit.assignment
    val originHub = asg?.let { WorldCatalog.hubsByCode[it.originCode] }
    val destHub = asg?.let { WorldCatalog.hubsByCode[it.destCode] }
    val parkedHub = WorldCatalog.hubsByCode[unit.currentHubCode]

    val routeVer by RealRouteRepository.version.collectAsState()
    val liveLat: Double
    val liveLon: Double
    val headingDeg: Int
    if (asg != null && originHub != null && destHub != null) {
        val p = asg.progress.toDouble()
        val route = remember(originHub.code, destHub.code, unit.mode, routeVer) {
            RealRouteRepository.getRoute(originHub, destHub, unit.mode)
        }
        val gp = route.sampleAt(p)
        liveLat = gp.lat
        liveLon = gp.lon
        headingDeg = route.sampleBearingDeg(p).toInt()
    } else {
        liveLat = parkedHub?.lat ?: 51.9
        liveLon = parkedHub?.lon ?: 4.5
        headingDeg = 0
    }

    val latDir = if (liveLat >= 0) "N" else "S"
    val lonDir = if (liveLon >= 0) "E" else "W"
    val coordText = String.format(
        Locale.US,
        "%.2f°%s  %.2f°%s",
        kotlin.math.abs(liveLat),
        latDir,
        kotlin.math.abs(liveLon),
        lonDir,
    )

    val liveSpeedValue = unit.currentSpeedKmh
    val speedTrend = unit.speedTrendSymbol
    val speedLabel = when {
        !isMoving && unit.mode == TransportMode.SEA -> "0.0 kts"
        !isMoving -> "0 km/h"
        unit.mode == TransportMode.SEA -> "${String.format(Locale.US, "%.1f", liveSpeedValue * 0.539957)} kts $speedTrend"
        else -> "${String.format(Locale.US, "%.0f", liveSpeedValue)} km/h $speedTrend"
    }
    val altitudeLabel = when (unit.mode) {
        TransportMode.AIR -> when (opState) {
            OperationalState.DEPARTING -> "CLIMBING"
            OperationalState.APPROACHING -> "DESCENDING"
            OperationalState.CRUISING, OperationalState.EN_ROUTE, OperationalState.OVERSPEEDING -> "FL350 (35,000 ft)"
            else -> "GROUND"
        }
        TransportMode.SEA -> "0 m MSL"
        TransportMode.ROAD -> when (opState) {
            OperationalState.CRUISING, OperationalState.EN_ROUTE, OperationalState.OVERSPEEDING -> "HIGHWAY"
            OperationalState.CRAWLING -> "TRAFFIC / YARD"
            OperationalState.DEPARTING, OperationalState.APPROACHING -> "TERMINAL ROAD"
            else -> "DEPOT"
        }
    }

    val statusColor = when (opState) {
        OperationalState.CRUISING, OperationalState.EN_ROUTE -> SignalEmerald
        OperationalState.DEPARTING, OperationalState.APPROACHING -> MaritimeCyan
        OperationalState.OVERSPEEDING, OperationalState.BREAKDOWN -> CriticalCoral
        OperationalState.CRAWLING, OperationalState.DELAYED, OperationalState.LOADING,
        OperationalState.OFFLOADING, OperationalState.STARTING_ENGINE -> HighwayAmber
        OperationalState.REFUELING, OperationalState.CHARGING, OperationalState.RESTING,
        OperationalState.REPAIRING -> MaritimeCyan
        OperationalState.STATIONED -> InkSecondary
    }

    val modeIcon = when (unit.mode) {
        TransportMode.ROAD -> Icons.Rounded.LocalShipping
        TransportMode.SEA -> Icons.Rounded.DirectionsBoat
        TransportMode.AIR -> Icons.Rounded.Flight
    }

    val conditionColor = when {
        unit.conditionPct >= 65 -> SignalEmerald
        unit.conditionPct >= 35 -> HighwayAmber
        else -> CriticalCoral
    }
    val fatigueColor = when {
        unit.driverFatiguePct <= 50 -> MaritimeCyan
        unit.driverFatiguePct <= 80 -> HighwayAmber
        else -> CriticalCoral
    }

    AnimatedSheetOverlay(
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xF5122038),
                        0.35f to Color(0xFA0B1424),
                        1.0f to Color(0xFF11151C),
                    ),
                )
                .border(
                    width = 1.dp,
                    color = unit.mode.accent.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Grab handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(StrongBorder),
            )

            // Header: Icon + Callsign + Live Pulse + Sound Toggle + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(unit.mode.accent.copy(alpha = 0.18f))
                            .border(1.5.dp, unit.mode.accent, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = modeIcon,
                            contentDescription = unit.mode.label,
                            tint = unit.mode.accent,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = unit.callsign,
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = InkWhite,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(statusColor.copy(alpha = 0.16f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .alpha(if (isMoving) pulseAlpha else 1f)
                                        .clip(CircleShape)
                                        .background(statusColor),
                                )
                                Text(
                                    text = opState.label,
                                    style = MonoSmall.copy(
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.5.sp,
                                    ),
                                )
                            }
                        }
                        val driverAsset = remember(unit.driverName, unit.mode) {
                            MediaLibrary.Drivers.resolve(unit.driverName, unit.mode)
                        }
                        val headerTpl = remember(unit.templateId) {
                            WorldCatalog.templates.firstOrNull { it.modelId == unit.templateId }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = unit.driverId.isNotBlank()) {
                                    onInspectDriver(unit.driverId)
                                }
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                                .testTag("gps_inspect_driver"),
                        ) {
                            ManufacturerLogoBadge(
                                manufacturerId = headerTpl?.manufacturerId,
                                size = 18.dp,
                                ringColor = resolveLiveryAccent(unit.liveryIndex, unit.mode.accent),
                            )
                            MeridianAsyncImage(
                                modelRes = driverAsset.portraitRes,
                                contentDescription = driverAsset.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, driverAsset.uniformAccent, CircleShape),
                            )
                            Text(
                                text = "${unit.modelName}  •  ${driverAsset.displayName}",
                                style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("gps_audio_toggle"),
                    ) {
                        val audioOnNow = soundEnabled && engineActive
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (audioOnNow) unit.mode.accent.copy(alpha = 0.2f) else Color(0xFF1F2631))
                                .border(1.dp, if (audioOnNow) unit.mode.accent else HairlineBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (audioOnNow) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = when {
                                    !engineActive -> "Engine off — parked"
                                    soundEnabled -> "Mute engine audio"
                                    else -> "Unmute engine audio"
                                },
                                tint = if (audioOnNow) unit.mode.accent else InkMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("gps_close_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1F2631))
                                .border(1.dp, HairlineBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close GPS tracker",
                                tint = InkWhite,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)

            // Route Departure → Arrival + Load Detail
            if (asg != null) {
                val remainingKm = (asg.totalDistanceKm - asg.traveledKm).coerceAtLeast(0.0)
                val etaHours = remainingKm / liveSpeedValue.coerceAtLeast(1.0)
                val etaText = if (!isMoving) {
                    opState.shortLabel
                } else if (etaHours < 1.0) {
                    "${(etaHours * 60).toInt().coerceAtLeast(1)}m"
                } else {
                    String.format(Locale.US, "%.1fh", etaHours)
                }
                val unitTpl = remember(unit.templateId) {
                    WorldCatalog.templates.firstOrNull { it.modelId == unit.templateId }
                }
                val headSprite = remember(unitTpl?.modelId, unitTpl?.manufacturerId, unitTpl?.isElectric, unit.mode) {
                    if (unit.mode == TransportMode.ROAD) {
                        com.example.media.RigSpriteLibrary.resolveHeadForModel(
                            modelId = unitTpl?.modelId,
                            manufacturerId = unitTpl?.manufacturerId,
                            isElectric = unitTpl?.isElectric == true,
                        )
                    } else null
                }
                val trailerSprite = remember(asg.equipmentType, unit.mode) {
                    if (unit.mode == TransportMode.ROAD) {
                        com.example.media.RigSpriteLibrary.resolveTrailer(asg.equipmentType)
                    } else null
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color(0xFF141922),
                                    0.55f to Color(0xFF181D25),
                                    1.0f to Color(0xFF141922),
                                ),
                            )
                            .border(1.dp, unit.mode.accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                        Box(
                            modifier = Modifier
                                .width(114.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0F1319))
                                .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            if (headSprite != null && trailerSprite != null) {
                                val paintedMiniHead = rememberPaintedHeadBitmap(
                                    rigKey = headSprite.rigKey,
                                    drawableRes = headSprite.drawableRes,
                                    liveryIndex = unit.liveryIndex,
                                )
                                // Live mini layered tractor + hitched trailer thumbnail
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    MeridianAsyncImage(
                                        modelRes = trailerSprite.drawableRes,
                                        contentDescription = asg.equipmentType.displayName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .weight(0.68f)
                                            .height(34.dp),
                                    )
                                    if (paintedMiniHead != null) {
                                        Image(
                                            painter = remember(paintedMiniHead) { BitmapPainter(paintedMiniHead) },
                                            contentDescription = unit.modelName,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .weight(0.36f)
                                                .height(36.dp),
                                        )
                                    } else {
                                        MeridianAsyncImage(
                                            modelRes = headSprite.drawableRes,
                                            contentDescription = unit.modelName,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .weight(0.36f)
                                                .height(36.dp),
                                        )
                                    }
                                }
                            } else {
                                MeridianAsyncImage(
                                    modelRes = MediaLibrary.Trucks.studioDrawableForModel(
                                        modelId = unitTpl?.modelId,
                                        manufacturerId = unitTpl?.manufacturerId,
                                        mode = unit.mode,
                                        isElectric = unitTpl?.isElectric == true,
                                    ),
                                    contentDescription = unit.modelName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            1.0f to Color(0xCC040912),
                                        ),
                                    )
                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = asg.equipmentType.shortLabel,
                                    style = MonoSmall.copy(
                                        color = asg.equipmentType.accent,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "ACTIVE DISPATCH",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = unit.mode.accent,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                ),
                            )
                            Text(
                                text = asg.displayProduct,
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = InkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.0f", asg.payloadTons)} t  •  ${asg.equipmentType.displayName}",
                                style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        JobTypeIconBadge(
                            equipmentType = asg.equipmentType,
                            cargoType = asg.cargo,
                            productName = asg.displayProduct,
                            iconSize = 24.dp,
                            showLabel = false,
                            modifier = Modifier.size(44.dp),
                        )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = asg.originCode,
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = InkWhite,
                            )
                            Text(
                                text = originHub?.name ?: "Departure",
                                style = MaterialTheme.typography.bodySmall.copy(color = InkMuted, fontSize = 10.sp),
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "ETA $etaText",
                                style = MonoSmall.copy(
                                    color = unit.mode.accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                ),
                            )
                            Spacer(Modifier.height(3.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "to",
                                tint = unit.mode.accent,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${(asg.progress * 100).toInt()}%  •  ${String.format(Locale.US, "%.0f", remainingKm)} km left",
                                style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = asg.destCode,
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = InkWhite,
                            )
                            Text(
                                text = destHub?.name ?: "Arrival",
                                style = MaterialTheme.typography.bodySmall.copy(color = InkMuted, fontSize = 10.sp),
                            )
                        }
                    }

                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(ObsidianCanvas),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(asg.progress.coerceIn(0f, 1f))
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (unit.status == UnitStatus.BROKEN_DOWN) CriticalCoral else unit.mode.accent,
                                ),
                        )
                    }

                    // Load details row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "MANIFEST LOAD",
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                                )
                                Text(
                                    text = asg.equipmentType.shortLabel,
                                    style = MonoSmall.copy(color = asg.equipmentType.accent, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                )
                                if (asg.handlingTag.isNotBlank()) {
                                    Text(
                                        text = asg.handlingTag,
                                        style = MonoSmall.copy(color = InkSecondary, fontSize = 8.sp),
                                    )
                                }
                            }
                            Text(
                                text = "${asg.displayProduct}  •  ${String.format(Locale.US, "%.0f", asg.payloadTons)} t",
                                style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 10.5.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "PAYOUT",
                                style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                            )
                            Text(
                                text = "$${formatCompact(asg.payout)}" + if (asg.urgentBonus > 0) " +$${formatCompact(asg.urgentBonus)}" else "",
                                style = MonoMedium.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (unit.mode == TransportMode.ROAD) "PARKED IN GARAGE" else "STATIONED AT HUB",
                            style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontSize = 9.sp),
                        )
                        Text(
                            text = "${unit.currentHubCode}  •  ${parkedHub?.name ?: "Terminal"}",
                            style = MonoLarge.copy(color = InkWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = "Engine off • No active dispatch",
                            style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                        )
                    }
                    Text(
                        text = "${String.format(Locale.US, "%.0f", unit.payloadTons)} t cap",
                        style = MonoSmall.copy(color = unit.mode.accent, fontWeight = FontWeight.Bold),
                    )
                }
            }

            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)

            // Live GPS Telemetry Grid + Radial Gauges
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TelemetryReadout("SPEED", speedLabel, if (opState == OperationalState.OVERSPEEDING) CriticalCoral else unit.mode.accent)
                        TelemetryReadout("STATE", opState.shortLabel, statusColor)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TelemetryReadout(
                            "HEADING",
                            if (asg == null) "PARKED" else String.format(Locale.US, "%03d°", headingDeg),
                            if (asg == null) InkSecondary else InkWhite,
                        )
                        TelemetryReadout("FUEL", "${unit.fuelPct.toInt()}% • ${if (unit.engineRunning) "ENG ON" else "ENG OFF"}", if (unit.fuelPct < 20) CriticalCoral else SignalEmerald)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TelemetryReadout("GPS COORDS", coordText, MaritimeCyan)
                        TelemetryReadout("LEVEL", altitudeLabel, InkSecondary)
                    }
                    val liveWx = remember(unit.id, unit.currentHubCode, unit.assignment?.progress) {
                        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
                        val dayOfYear = cal.get(java.util.Calendar.DAY_OF_YEAR)
                        val hourUtc = cal.get(java.util.Calendar.HOUR_OF_DAY) + cal.get(java.util.Calendar.MINUTE) / 60.0
                        DynamicWeatherSystem.weatherForUnit(unit, dayOfYear, hourUtc, DynamicWeatherSystem.initialStormFronts())
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TelemetryReadout(
                            "WEATHER",
                            "${liveWx.condition.label} ${liveWx.temperatureC}°C",
                            if (liveWx.condition.isHazardous) HighwayAmber else SignalEmerald,
                        )
                        TelemetryReadout(
                            "WIND / VIS",
                            "${liveWx.windKmh} km/h • ${String.format(Locale.US, "%.1f", liveWx.visibilityKm)} km",
                            if (liveWx.visibilityKm < 5.0) CriticalCoral else InkSecondary,
                        )
                    }
                    val dotStatus = DotAndRoadsideSystem.evaluateDotStatus(unit)
                    val dotScore = DotAndRoadsideSystem.complianceScore(unit)
                    val hosRem = DotAndRoadsideSystem.remainingHosHours(unit)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TelemetryReadout(
                            "DOT STATUS",
                            "${dotStatus.label} ($dotScore/100)",
                            when (dotStatus) {
                                DotStatus.COMPLIANT -> SignalEmerald
                                DotStatus.WARNING -> HighwayAmber
                                DotStatus.OUT_OF_SERVICE -> CriticalCoral
                            },
                        )
                        TelemetryReadout(
                            "HOS LEFT",
                            "${String.format(Locale.US, "%.1f", hosRem)}h / 11h",
                            if (hosRem < 2.0) CriticalCoral else InkWhite,
                        )
                    }
                    val needsRest = unit.assignment != null &&
                        (unit.status == UnitStatus.EN_ROUTE || unit.status == UnitStatus.DELAYED) &&
                        (hosRem <= 2.5 || unit.driverFatiguePct >= 65.0)
                    if (needsRest) {
                        Button(
                            onClick = { onRestDriver(unit.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaritimeCyan,
                                contentColor = InkDark,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "PULL OVER TO REST (3.5h • Reset HOS)",
                                style = MonoSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            )
                        }
                    }
                    if (unit.fuelPct <= DotAndRoadsideSystem.LOW_FUEL_ALERT_PCT && unit.assignment != null) {
                        val (estLiters, estCost) = DotAndRoadsideSystem.estimateRoadsideRefuelCost(unit, 1.65, 1.25)
                        Button(
                            onClick = { onRoadsideRefuel(unit.id) },
                            enabled = (currentCash ?: Double.MAX_VALUE) >= estCost,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HighwayAmber,
                                contentColor = InkDark,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "ROADSIDE REFUEL (+${estLiters.toInt()}L) • $${formatCompact(estCost)}",
                                style = MonoSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val fuelColor = when {
                        unit.fuelPct <= DotAndRoadsideSystem.LOW_FUEL_ALERT_PCT -> CriticalCoral
                        unit.fuelPct <= 40.0 -> HighwayAmber
                        else -> SignalEmerald
                    }
                    RadialArcGauge(
                        label = "FUEL",
                        valueText = "${unit.fuelPct.toInt()}%",
                        fraction = (unit.fuelPct / 100.0).toFloat(),
                        color = fuelColor,
                        size = 44.dp,
                    )
                    RadialArcGauge(
                        label = "HULL",
                        valueText = "${unit.conditionPct.toInt()}%",
                        fraction = (unit.conditionPct / 100.0).toFloat(),
                        color = conditionColor,
                        size = 44.dp,
                    )
                    RadialArcGauge(
                        label = "CREW",
                        valueText = "${unit.driverFatiguePct.toInt()}%",
                        fraction = (unit.driverFatiguePct / 100.0).toFloat(),
                        color = fatigueColor,
                        size = 44.dp,
                    )
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GameSteelButton(
                    text = if (asg == null) "View Depot" else "Locate On Map",
                    icon = if (asg == null) Icons.Rounded.LocationOn else Icons.Rounded.MyLocation,
                    accent = if (asg == null) InkSecondary else unit.mode.accent,
                    testTagName = "gps_locate_button",
                    onClick = { onLocateOnMap(unit) },
                    modifier = Modifier.weight(1f),
                )
                if (unit.status == UnitStatus.BROKEN_DOWN) {
                    GameActionButton(
                        text = "Roadside Fix",
                        icon = Icons.Rounded.Build,
                        accent = CriticalCoral,
                        contentColor = InkWhite,
                        testTagName = "gps_repair_button",
                        onClick = { showRepairConfirm = true },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    if (showRepairConfirm) {
        val repairCost = ((100.0 - unit.conditionPct) * when (unit.mode) {
            TransportMode.ROAD -> 85.0
            TransportMode.SEA -> 280.0
            TransportMode.AIR -> 420.0
        } + 2200.0).roundToInt().toDouble()
        ConfirmSpendDialog(
            title = "Roadside Repair",
            subtitle = "${unit.callsign} • Emergency crew dispatch",
            confirmLabel = "Pay $${formatCompact(repairCost)}",
            accent = CriticalCoral,
            icon = Icons.Rounded.Build,
            cashDelta = -repairCost,
            currentCash = currentCash,
            details = listOf(
                SpendDetailLine("Condition Now", "${unit.conditionPct.toInt()}%", CriticalCoral),
                SpendDetailLine("Restored To", "88% (Resumes Trip)", SignalEmerald),
                SpendDetailLine("Repair Cost", "-$${formatCompact(repairCost)}", CriticalCoral),
            ),
            onConfirm = {
                showRepairConfirm = false
                onRepair(unit.id)
            },
            onDismiss = { showRepairConfirm = false },
            confirmTestTag = "confirm_gps_repair_yes",
        )
    }
}

@Composable
private fun TelemetryReadout(
    label: String,
    value: String,
    color: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = InkMuted,
                fontSize = 8.5.sp,
                letterSpacing = 0.7.sp,
            ),
        )
        Text(
            text = value,
            style = MonoSmall.copy(
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
            ),
            maxLines = 1,
        )
    }
}

private fun computeBearingDeg(lat1Deg: Double, lon1Deg: Double, lat2Deg: Double, lon2Deg: Double): Int {
    val lat1 = Math.toRadians(lat1Deg)
    val lat2 = Math.toRadians(lat2Deg)
    val dLon = Math.toRadians(lon2Deg - lon1Deg)
    val y = sin(dLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    val deg = Math.toDegrees(atan2(y, x))
    return ((deg + 360.0) % 360.0).toInt()
}
