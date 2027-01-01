package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.FleetUnit
import com.example.game.OperationalState
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val JOBS_PER_PAGE = 4

/**
 * Modern native mobile game slide-out drawer docked to the right edge of the Home Map screen.
 * Displays active jobs across the fleet with simple pagination, rich icons, and inline expandable
 * live telemetry when tapping any job row.
 */
@Composable
fun ActiveJobsSideDrawer(
    jobs: List<FleetUnit>,
    activeAccent: Color,
    isOpen: Boolean,
    onToggleOpen: (Boolean) -> Unit,
    onLocateUnit: (FleetUnit) -> Unit,
    onOpenGpsInspector: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var page by remember { mutableIntStateOf(0) }
    var expandedUnitId by remember { mutableStateOf<String?>(null) }

    val totalPages = ((jobs.size + JOBS_PER_PAGE - 1) / JOBS_PER_PAGE).coerceAtLeast(1)
    if (page >= totalPages) page = totalPages - 1
    val visibleJobs = jobs.drop(page * JOBS_PER_PAGE).take(JOBS_PER_PAGE)

    Box(modifier = modifier.fillMaxSize()) {
        // Floating right-edge pull handle tab when drawer is closed
        AnimatedVisibility(
            visible = !isOpen,
            enter = fadeIn() + slideInHorizontally(initialOffsetX = { it }),
            exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(bottom = 24.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xEE10203A), Color(0xF5081120)),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        color = activeAccent.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                    )
                    .clickable { onToggleOpen(true) }
                    .padding(horizontal = 9.dp, vertical = 14.dp)
                    .testTag("active_jobs_drawer_tab"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Radar,
                    contentDescription = "Open active jobs drawer",
                    tint = activeAccent,
                    modifier = Modifier.size(18.dp),
                )
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(activeAccent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${jobs.size}",
                        style = MonoSmall.copy(
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = InkWhite.copy(alpha = 0.75f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Scrim behind open drawer
        AnimatedVisibility(
            visible = isOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x6602050B))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onToggleOpen(false) },
                    ),
            )
        }

        // Sleek Game-Console Slide-Out Drawer Panel
        AnimatedVisibility(
            visible = isOpen,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(296.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 64.dp, bottom = 10.dp)
                    .clip(RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp))
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xF50F1E36),
                            0.45f to Color(0xFA091222),
                            1.0f to Color(0xFC050A14),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        color = activeAccent.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp),
                    ),
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(activeAccent.copy(alpha = 0.2f))
                                .border(1.dp, activeAccent.copy(alpha = 0.6f), RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Radar,
                                contentDescription = null,
                                tint = activeAccent,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "ACTIVE JOBS",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 1.sp,
                                color = InkWhite,
                            )
                            Text(
                                text = "${jobs.size} DISPATCHED",
                                style = MonoSmall.copy(color = activeAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                    IconButton(
                        onClick = { onToggleOpen(false) },
                        modifier = Modifier.testTag("active_jobs_close_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close jobs drawer", tint = InkSecondary)
                    }
                }

                HorizontalDivider(color = activeAccent.copy(alpha = 0.28f), thickness = 1.dp)

                // Paginated Jobs List
                if (jobs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = "NO ACTIVE RUNS",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = InkWhite.copy(alpha = 0.8f),
                            )
                            Text(
                                text = "Assign a contract from the Loads tab to track live telemetry here.",
                                style = MaterialTheme.typography.bodySmall.copy(color = InkMuted),
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        visibleJobs.forEachIndexed { idx, unit ->
                            val isExpanded = expandedUnitId == unit.id
                            DrawerJobRow(
                                unit = unit,
                                expanded = isExpanded,
                                onToggle = {
                                    expandedUnitId = if (isExpanded) null else unit.id
                                },
                                onLocate = {
                                    onToggleOpen(false)
                                    onLocateUnit(unit)
                                },
                                onOpenGps = {
                                    onToggleOpen(false)
                                    onOpenGpsInspector(unit.id)
                                },
                                altBg = idx % 2 == 1,
                            )
                            HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f), thickness = 1.dp)
                        }
                    }
                }

                // Clean Pagination Footer
                HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = { if (page > 0) page-- },
                        enabled = page > 0,
                        modifier = Modifier.testTag("jobs_page_prev"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous page",
                            tint = if (page > 0) InkWhite else InkMuted.copy(alpha = 0.4f),
                        )
                    }
                    Text(
                        text = "${page + 1} / $totalPages",
                        style = MonoMedium.copy(
                            color = activeAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        ),
                    )
                    IconButton(
                        onClick = { if (page < totalPages - 1) page++ },
                        enabled = page < totalPages - 1,
                        modifier = Modifier.testTag("jobs_page_next"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next page",
                            tint = if (page < totalPages - 1) InkWhite else InkMuted.copy(alpha = 0.4f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerJobRow(
    unit: FleetUnit,
    expanded: Boolean,
    onToggle: () -> Unit,
    onLocate: () -> Unit,
    onOpenGps: () -> Unit,
    altBg: Boolean,
) {
    val asg = unit.assignment ?: return
    val opState = unit.effectiveOperationalState
    val statusColor = when (opState) {
        OperationalState.CRUISING, OperationalState.EN_ROUTE -> SignalEmerald
        OperationalState.DEPARTING, OperationalState.APPROACHING -> MaritimeCyan
        OperationalState.OVERSPEEDING, OperationalState.BREAKDOWN -> CriticalCoral
        OperationalState.CRAWLING, OperationalState.DELAYED, OperationalState.LOADING,
        OperationalState.OFFLOADING, OperationalState.STARTING_ENGINE -> HighwayAmber
        else -> MaritimeCyan
    }
    val modeIcon = when (unit.mode) {
        TransportMode.ROAD -> Icons.Rounded.LocalShipping
        TransportMode.SEA -> Icons.Rounded.DirectionsBoat
        TransportMode.AIR -> Icons.Rounded.Flight
    }
    val remainingKm = (asg.totalDistanceKm - asg.traveledKm).coerceAtLeast(0.0)
    val speedVal = unit.currentSpeedKmh
    val etaHours = remainingKm / speedVal.coerceAtLeast(1.0)
    val etaText = if (!opState.isMoving || speedVal <= 0.5) opState.shortLabel else if (etaHours < 1.0) "${(etaHours * 60).toInt().coerceAtLeast(1)}m" else String.format(Locale.US, "%.1fh", etaHours)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                when {
                    expanded -> unit.mode.accent.copy(alpha = 0.11f)
                    altBg -> Color(0x550C172B)
                    else -> Color.Transparent
                },
            )
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("drawer_job_${unit.callsign}"),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(unit.mode.accent.copy(alpha = 0.2f))
                        .border(1.dp, unit.mode.accent.copy(alpha = 0.65f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(modeIcon, contentDescription = unit.mode.label, tint = unit.mode.accent, modifier = Modifier.size(16.dp))
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = unit.callsign,
                            style = MonoMedium.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Text(
                            text = opState.shortLabel,
                            style = MonoSmall.copy(color = statusColor, fontSize = 8.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(asg.originCode, style = MonoSmall.copy(color = InkSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = unit.mode.accent, modifier = Modifier.size(11.dp))
                        Text(asg.destCode, style = MonoSmall.copy(color = InkSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        Text(
                            text = "• ${asg.equipmentType.shortLabel}",
                            style = MonoSmall.copy(color = asg.equipmentType.accent, fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                    Text(
                        text = asg.displayProduct,
                        style = MaterialTheme.typography.bodySmall.copy(color = InkMuted, fontSize = 9.5.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${formatCompact(asg.payout)}",
                    style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 10.5.sp),
                )
                Text(
                    text = "ETA $etaText",
                    style = MonoSmall.copy(color = unit.mode.accent, fontSize = 9.sp),
                )
            }
        }

        // Thin live progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(ObsidianCanvas),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(asg.progress.coerceIn(0f, 1f))
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(statusColor),
            )
        }

        // Expanded Live Telemetry Panel when user toggles the job!
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            val o = WorldCatalog.hubsByCode[asg.originCode]
            val d = WorldCatalog.hubsByCode[asg.destCode]
            val lat = if (o != null && d != null) o.lat + (d.lat - o.lat) * asg.progress else 51.9
            val lon = if (o != null && d != null) o.lon + (d.lon - o.lon) * asg.progress else 4.5
            val hdg = if (o != null && d != null) {
                val lat1 = Math.toRadians(o.lat)
                val lat2 = Math.toRadians(d.lat)
                val dLon = Math.toRadians(d.lon - o.lon)
                ((Math.toDegrees(atan2(sin(dLon) * cos(lat2), cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon))) + 360) % 360).toInt()
            } else 0
            val speedLabel = if (unit.mode == TransportMode.SEA) {
                "${String.format(Locale.US, "%.1f", speedVal * 0.54)} kts ${unit.speedTrendSymbol}"
            } else {
                "${String.format(Locale.US, "%.0f", speedVal)} km/h ${unit.speedTrendSymbol}"
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x99060C18))
                    .border(1.dp, unit.mode.accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MiniTelItem(Icons.Rounded.Speed, "SPEED", speedLabel, unit.mode.accent)
                    MiniTelItem(Icons.Rounded.CompassCalibration, "HDG", String.format(Locale.US, "%03d°", hdg), InkWhite)
                    MiniTelItem(Icons.Rounded.Schedule, "LEFT", "${String.format(Locale.US, "%.0f", remainingKm)} km", MaritimeCyan)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = String.format(Locale.US, "GPS %.2f°N  %.2f°E", lat, lon),
                        style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                    )
                    Text(
                        text = "FUEL ${unit.fuelPct.toInt()}% • ${if (unit.engineRunning) "ENG ON" else "OFF"} • WEAR ${String.format(Locale.US, "%.1f", unit.wearPct)}%",
                        style = MonoSmall.copy(color = if (unit.wearPct > 45 || unit.fuelPct < 20) HighwayAmber else SignalEmerald, fontSize = 8.5.sp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF152540))
                            .border(1.dp, StrongBorder, RoundedCornerShape(8.dp))
                            .clickable(onClick = onLocate)
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = "Locate", tint = InkWhite, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("LOCATE", style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(unit.mode.accent.copy(alpha = 0.2f))
                            .border(1.dp, unit.mode.accent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenGps)
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "GPS + Sound", tint = unit.mode.accent, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("GPS LIVE", style = MonoSmall.copy(color = unit.mode.accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniTelItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
        Column {
            Text(label, style = MonoSmall.copy(color = InkMuted, fontSize = 7.5.sp))
            Text(value, style = MonoSmall.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 10.sp))
        }
    }
}
