package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val JOBS_PER_PAGE = 8

/**
 * Classy Obsidian-Atelier slide-out drawer docked to the right edge of the Home Map screen.
 * Displays live dispatched jobs with executive transit summary, route corridor track,
 * animated progress indicators, and an expandable live telemetry instrument deck.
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
    val totalValueInTransit = remember(jobs) { jobs.sumOf { it.assignment?.payout ?: 0.0 } }
    val delayedCount = remember(jobs) {
        jobs.count {
            it.status == UnitStatus.DELAYED ||
                it.status == UnitStatus.BROKEN_DOWN ||
                it.effectiveOperationalState == OperationalState.DELAYED
        }
    }
    val onScheduleCount = (jobs.size - delayedCount).coerceAtLeast(0)

    Box(modifier = modifier.fillMaxSize()) {
        // Floating luxury glass handle docked on right edge when drawer is closed
        AnimatedVisibility(
            visible = !isOpen,
            enter = fadeIn() + slideInHorizontally(initialOffsetX = { it }),
            exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(bottom = 24.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xF00D1729), Color(0xFA060B15)),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(activeAccent.copy(alpha = 0.78f), ShowroomHairlineStrong, activeAccent.copy(alpha = 0.45f)),
                        ),
                        shape = RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp),
                    )
                    .clickable { onToggleOpen(true) }
                    .padding(start = 10.dp, end = 8.dp, top = 14.dp, bottom = 14.dp)
                    .testTag("active_jobs_drawer_tab"),
            ) {
                // Vertical glowing accent reed
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(activeAccent, activeAccent.copy(alpha = 0.35f)),
                            ),
                        ),
                )
                Spacer(Modifier.width(7.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Radar,
                        contentDescription = "Open active jobs drawer",
                        tint = activeAccent,
                        modifier = Modifier.size(17.dp),
                    )
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(activeAccent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${jobs.size}",
                            style = MonoSmall.copy(
                                color = InkDark,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                            ),
                        )
                    }
                    Text(
                        text = "JOBS",
                        style = MonoSmall.copy(
                            color = InkSecondary,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        ),
                    )
                }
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
                    .background(Color(0x7A02050B))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onToggleOpen(false) },
                    ),
            )
        }

        // Classy Obsidian-Atelier Slide-Out Drawer Panel
        AnimatedVisibility(
            visible = isOpen,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f),
            ) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(316.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 64.dp, bottom = 10.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFA0C1423),
                            0.45f to Color(0xFC070C16),
                            1.0f to Color(0xFF04070D),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(activeAccent.copy(alpha = 0.65f), ShowroomHairlineStrong, activeAccent.copy(alpha = 0.30f)),
                        ),
                        shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp),
                    ),
            ) {
                // Editorial Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(activeAccent.copy(alpha = 0.25f), activeAccent.copy(alpha = 0.08f)),
                                    ),
                                )
                                .border(1.dp, activeAccent.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Radar,
                                contentDescription = null,
                                tint = activeAccent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "ACTIVE DISPATCH",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                letterSpacing = 1.1.sp,
                                color = InkWhite,
                            )
                            Text(
                                text = if (jobs.isEmpty()) "STANDBY" else "${jobs.size} LIVE CORRIDORS",
                                style = MonoSmall.copy(
                                    color = activeAccent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.7.sp,
                                ),
                            )
                        }
                    }
                    IconButton(
                        onClick = { onToggleOpen(false) },
                        modifier = Modifier.testTag("active_jobs_close_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(ShowroomElevated)
                                .border(1.dp, ShowroomHairlineStrong, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close jobs drawer",
                                tint = InkSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                // Executive Summary Bar
                if (jobs.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ShowroomSurface)
                            .border(1.dp, ShowroomHairline, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DrawerSummaryMetric("ON TIME", "$onScheduleCount/${jobs.size}", SignalEmerald)
                        Box(Modifier.width(1.dp).height(20.dp).background(ShowroomHairline))
                        DrawerSummaryMetric("IN TRANSIT", "$${formatCompact(totalValueInTransit)}", GoldHighlight)
                        Box(Modifier.width(1.dp).height(20.dp).background(ShowroomHairline))
                        DrawerSummaryMetric(
                            "ALERTS",
                            "$delayedCount",
                            if (delayedCount > 0) CriticalCoral else InkMuted,
                        )
                    }
                }

                HorizontalDivider(color = ShowroomHairline, thickness = 1.dp)

                // Paginated Classy Job Cards
                if (jobs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(ShowroomElevated)
                                    .border(1.dp, ShowroomHairlineStrong, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Inventory2,
                                    contentDescription = null,
                                    tint = activeAccent,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Text(
                                text = "NO ACTIVE DISPATCHES",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                letterSpacing = 0.8.sp,
                                color = InkWhite,
                            )
                            Text(
                                text = "Assign a freight contract from the Jobs board to monitor live route telemetry here.",
                                style = MaterialTheme.typography.bodySmall.copy(color = InkMuted, fontSize = 11.5.sp),
                            )
                        }
                    }
                } else {
                    // Compact column header strip (mirrors Fleet List)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1F2631))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "UNIT / ROUTE",
                            style = MonoSmall.copy(color = InkSecondary, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                            modifier = Modifier.weight(1.55f),
                        )
                        Text(
                            text = "PROG",
                            style = MonoSmall.copy(color = InkSecondary, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                            modifier = Modifier.width(68.dp),
                        )
                        Text(
                            text = "PAY",
                            style = MonoSmall.copy(color = InkSecondary, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                            modifier = Modifier.width(50.dp),
                        )
                        Spacer(Modifier.width(26.dp))
                    }
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        visibleJobs.forEachIndexed { idx, unit ->
                            val isExpanded = expandedUnitId == unit.id
                            DrawerJobCard(
                                unit = unit,
                                zebra = idx % 2 == 0,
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
                            )
                            HorizontalDivider(color = HairlineBorder.copy(alpha = 0.45f))
                        }
                    }
                }

                // Classy Pagination Footer
                HorizontalDivider(color = ShowroomHairline, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ShowroomAbyss)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = { if (page > 0) page-- },
                        enabled = page > 0,
                        modifier = Modifier.testTag("jobs_page_prev"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (page > 0) ShowroomElevated else Color.Transparent)
                                .border(1.dp, if (page > 0) ShowroomHairlineStrong else ShowroomHairline, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous page",
                                tint = if (page > 0) InkWhite else InkMuted.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .background(ShowroomElevated)
                            .border(1.dp, ShowroomHairline, RoundedCornerShape(100.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "PAGE ${page + 1}",
                            style = MonoSmall.copy(
                                color = activeAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                            ),
                        )
                        Text(
                            text = "/ $totalPages",
                            style = MonoSmall.copy(
                                color = InkMuted,
                                fontSize = 10.sp,
                            ),
                        )
                    }

                    IconButton(
                        onClick = { if (page < totalPages - 1) page++ },
                        enabled = page < totalPages - 1,
                        modifier = Modifier.testTag("jobs_page_next"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (page < totalPages - 1) ShowroomElevated else Color.Transparent)
                                .border(1.dp, if (page < totalPages - 1) ShowroomHairlineStrong else ShowroomHairline, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next page",
                                tint = if (page < totalPages - 1) InkWhite else InkMuted.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerSummaryMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MonoSmall.copy(color = InkMuted, fontSize = 7.5.sp, letterSpacing = 0.6.sp),
        )
        Text(
            text = value,
            style = MonoSmall.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 11.sp),
        )
    }
}

@Composable
private fun DrawerJobCard(
    unit: FleetUnit,
    zebra: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onLocate: () -> Unit,
    onOpenGps: () -> Unit,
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
    val etaText = if (!opState.isMoving || speedVal <= 0.5) {
        opState.shortLabel
    } else if (etaHours < 1.0) {
        "${(etaHours * 60).toInt().coerceAtLeast(1)}m"
    } else {
        String.format(Locale.US, "%.1fh", etaHours)
    }
    val progressAnim by animateFloatAsState(
        targetValue = asg.progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 240f),
        label = "drawer_prog_${unit.id}",
    )
    val pct = (asg.progress * 100).toInt().coerceIn(0, 100)
    val rowBg = when {
        expanded -> Color(0xFF1C232E)
        zebra -> Color(0xFF141922)
        else -> Color(0xFF181D25)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onToggle)
            .testTag("drawer_job_${unit.callsign}"),
    ) {
        // Compact Fleet-List-style single row (min 56dp touch height)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Small status-ringed icon badge (mirrors ManufacturerLogoBadge)
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1F2631))
                    .border(1.4.dp, statusColor, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = modeIcon,
                    contentDescription = unit.mode.label,
                    tint = statusColor,
                    modifier = Modifier.size(16.dp),
                )
            }

            // Callsign + Route pair + single-line status/product
            Column(
                modifier = Modifier.weight(1.55f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = unit.callsign,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = InkWhite,
                        maxLines = 1,
                    )
                    Text(
                        text = asg.originCode,
                        style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "to",
                        tint = statusColor,
                        modifier = Modifier.size(10.dp),
                    )
                    Text(
                        text = asg.destCode,
                        style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(statusColor),
                    )
                    Text(
                        text = "${opState.shortLabel} • ${asg.displayProduct}",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 8.3.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Inline pill progress bar (exact mirror of Fleet List USE bar)
            Box(
                modifier = Modifier
                    .width(62.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF11151C))
                    .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (progressAnim > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressAnim.coerceIn(0.08f, 1f))
                            .height(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor),
                    )
                }
                Text(
                    text = "$pct%",
                    style = MonoSmall.copy(
                        color = if (pct > 45) InkDark else InkWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp,
                    ),
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            // Payout & ETA column
            Column(
                modifier = Modifier.width(50.dp),
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    text = "+$${formatCompact(asg.payout)}",
                    style = MonoSmall.copy(
                        color = SignalEmerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = etaText,
                    style = MonoSmall.copy(
                        color = if (opState.isMoving) InkMuted else statusColor,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                )
            }

            // Expand / Collapse Chevron Box (mirrors Fleet List chevron)
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (expanded) unit.mode.accent.copy(alpha = 0.22f) else Color(0xFF232B38))
                    .border(
                        width = 1.dp,
                        color = if (expanded) unit.mode.accent.copy(alpha = 0.65f) else StrongBorder,
                        shape = RoundedCornerShape(6.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse details" else "Expand details",
                    tint = if (expanded) unit.mode.accent else InkWhite,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Expanded Live Telemetry Instrument Deck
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
                    .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF11151C))
                    .border(1.dp, unit.mode.accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    JobTypeIconBadge(
                        equipmentType = asg.equipmentType,
                        cargoType = asg.cargo,
                        productName = asg.displayProduct,
                        iconSize = 20.dp,
                        showLabel = false,
                        modifier = Modifier
                            .width(36.dp)
                            .height(34.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = asg.displayProduct,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = InkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${asg.equipmentType.shortLabel} • ${String.format(Locale.US, "%.0f", asg.payloadTons)}t • ETA $etaText",
                            style = MonoSmall.copy(color = asg.equipmentType.accent, fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                    }
                }
                HorizontalDivider(color = HairlineBorder.copy(alpha = 0.7f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MiniTelItem(Icons.Rounded.Speed, "SPEED", speedLabel, unit.mode.accent)
                    MiniTelItem(Icons.Rounded.CompassCalibration, "HDG", String.format(Locale.US, "%03d°", hdg), InkWhite)
                    MiniTelItem(Icons.Rounded.Schedule, "LEFT", "${String.format(Locale.US, "%.0f", remainingKm)} km", MaritimeCyan)
                }
                HorizontalDivider(color = HairlineBorder.copy(alpha = 0.7f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = String.format(Locale.US, "GPS %.2f°N  %.2f°E", lat, lon),
                        style = MonoSmall.copy(color = InkSecondary, fontSize = 8.5.sp),
                    )
                    Text(
                        text = "FUEL ${unit.fuelPct.toInt()}% • WEAR ${String.format(Locale.US, "%.1f", unit.wearPct)}%",
                        style = MonoSmall.copy(
                            color = if (unit.wearPct > 45 || unit.fuelPct < 20) HighwayAmber else SignalEmerald,
                            fontSize = 8.3.sp,
                            fontWeight = FontWeight.Bold,
                        ),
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
                            .background(Color(0xFF1F2631))
                            .border(1.dp, StrongBorder, RoundedCornerShape(8.dp))
                            .clickable(onClick = onLocate)
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = "Locate on map", tint = InkWhite, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("LOCATE", style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(unit.mode.accent.copy(alpha = 0.22f))
                            .border(1.dp, unit.mode.accent.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenGps)
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Open GPS Telemetry", tint = unit.mode.accent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("GPS LIVE", style = MonoSmall.copy(color = unit.mode.accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniTelItem(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
        Column {
            Text(label, style = MonoSmall.copy(color = InkMuted, fontSize = 7.5.sp))
            Text(value, style = MonoSmall.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 10.sp))
        }
    }
}
