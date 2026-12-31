package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.FleetUnit
import com.example.game.Hub
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.ui.components.ActiveJobsSideDrawer
import com.example.ui.components.GameActionButton
import com.example.ui.components.GlobeMapController
import com.example.ui.components.MeridianGlobeWebView
import com.example.ui.components.NativeGlobeCanvas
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
import com.example.ui.theme.SlateSurface
import java.util.Locale

private data class MapStyleOption(val key: String, val label: String)

private val MAP_STYLES = listOf(
    MapStyleOption("dark", "DARK"),
    MapStyleOption("liberty", "ROADS"),
    MapStyleOption("fiord", "SAT"),
)

@Composable
fun DispatchMapScreen(
    uiState: MeridianUiState,
    onSelectUnit: (String) -> Unit,
    onInspectUnit: (String) -> Unit,
    onRepairUnit: (String) -> Unit,
    onGoToContracts: () -> Unit,
    onOpenShop: () -> Unit,
    locateUnitRequest: Pair<String, Long>? = null,
    modifier: Modifier = Modifier,
) {
    val mapController = remember { GlobeMapController() }
    var showGlobe by remember { mutableStateOf(true) }
    var webMapUnavailable by remember { mutableStateOf(false) }
    var styleIdx by remember { mutableIntStateOf(0) }
    var currentZoom by remember { mutableDoubleStateOf(6.0) }
    var jobsDrawerOpen by remember { mutableStateOf(false) }
    val activeDiv = uiState.activeDivision
    val activeJobs = uiState.fleet.filter { it.assignment != null }

    val flyToUnit: (FleetUnit) -> Unit = { unit ->
        onSelectUnit(unit.id)
        webMapUnavailable = false
        showGlobe = false
        val asg = unit.assignment
        if (asg != null) {
            val o = WorldCatalog.hubsByCode[asg.originCode]
            val d = WorldCatalog.hubsByCode[asg.destCode]
            if (o != null && d != null) {
                val lon = o.lon + (d.lon - o.lon) * asg.progress
                val lat = o.lat + (d.lat - o.lat) * asg.progress
                val targetZoom = when (unit.mode) {
                    TransportMode.ROAD -> 8.0
                    TransportMode.SEA -> 5.0
                    TransportMode.AIR -> 4.0
                }
                mapController.flyTo(lon, lat, targetZoom)
            }
        } else {
            val hub = WorldCatalog.hubsByCode[unit.currentHubCode]
            if (hub != null) {
                mapController.flyTo(hub.lon, hub.lat, 8.5)
            }
        }
    }

    LaunchedEffect(locateUnitRequest) {
        val req = locateUnitRequest ?: return@LaunchedEffect
        val target = uiState.fleet.firstOrNull { it.id == req.first }
        if (target != null) {
            flyToUnit(target)
        }
    }

    // Full-screen edge-to-edge real-world map + native 3D Globe
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
    ) {
        Crossfade(
            targetState = showGlobe || webMapUnavailable,
            label = "map_projection_switch",
            modifier = Modifier.fillMaxSize(),
        ) { useGlobe ->
            if (useGlobe) {
                NativeGlobeCanvas(
                    uiState = uiState,
                    onUnitSelected = { id ->
                        onSelectUnit(id)
                        onInspectUnit(id)
                    },
                    onHubSelected = { },
                    onDiveToFlatMap = {
                        webMapUnavailable = false
                        showGlobe = false
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                MeridianGlobeWebView(
                    uiState = uiState,
                    controller = mapController,
                    onUnitClicked = { id ->
                        onSelectUnit(id)
                        onInspectUnit(id)
                    },
                    onZoomChanged = { zoom ->
                        currentZoom = zoom
                    },
                    onRendererCrashed = {
                        // Graceful zero-crash fallback to native 3D globe
                        webMapUnavailable = true
                        showGlobe = true
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // Floating Top Controls over Map (Clean — no event ticker banner!)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = SlateSurface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HairlineBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TinyDot(
                            color = activeDiv.accent,
                            label = when (activeDiv) {
                                TransportMode.ROAD -> "ROAD NETWORK"
                                TransportMode.SEA -> "SEA LANES"
                                TransportMode.AIR -> "AIR CORRIDORS"
                            },
                        )
                        if (!showGlobe && !webMapUnavailable) {
                            Text(
                                text = "Z${String.format(Locale.US, "%.0f", currentZoom)}",
                                style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp),
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Toggle Native 3D Globe ↔ Flat Real-World Roads
                    Surface(
                        color = SlateSurface.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (showGlobe) SignalEmerald.copy(alpha = 0.65f) else HairlineBorder,
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (showGlobe || webMapUnavailable) {
                                    webMapUnavailable = false
                                    showGlobe = false
                                } else {
                                    showGlobe = true
                                }
                            }
                            .testTag("toggle_globe_projection"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (showGlobe || webMapUnavailable) Icons.Rounded.Public else Icons.Rounded.Map,
                                contentDescription = "Toggle 3D Globe or Flat Road Map",
                                tint = SignalEmerald,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (showGlobe || webMapUnavailable) "3D GLOBE" else "ROADS",
                                style = MonoSmall.copy(color = InkWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                    }

                    // Layer switcher (Dark / Real Streets / Satellite)
                    if (!showGlobe && !webMapUnavailable) {
                        val style = MAP_STYLES[styleIdx]
                        Surface(
                            color = SlateSurface.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    styleIdx = (styleIdx + 1) % MAP_STYLES.size
                                    mapController.setStyleKey(MAP_STYLES[styleIdx].key)
                                }
                                .testTag("cycle_map_style"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Layers,
                                    contentDescription = "Switch map layer",
                                    tint = HighwayAmber,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = style.label,
                                    style = MonoSmall.copy(color = InkWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            if (showGlobe || webMapUnavailable) {
                                webMapUnavailable = false
                                showGlobe = false
                            } else {
                                showGlobe = true
                            }
                        },
                        modifier = Modifier.testTag("reset_orbit_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SlateSurface.copy(alpha = 0.90f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = "Switch between orbit globe and roads",
                                tint = InkWhite,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // Sleek right-edge slide-out Active Jobs Drawer with pagination & inline telemetry
        ActiveJobsSideDrawer(
            jobs = activeJobs,
            activeAccent = activeDiv.accent,
            isOpen = jobsDrawerOpen,
            onToggleOpen = { jobsDrawerOpen = it },
            onLocateUnit = { unit -> flyToUnit(unit) },
            onOpenGpsInspector = { unitId ->
                onSelectUnit(unitId)
                onInspectUnit(unitId)
            },
        )
    }
}

@Composable
private fun TinyDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MonoSmall.copy(color = InkWhite.copy(alpha = 0.92f), fontSize = 9.sp, fontWeight = FontWeight.Bold),
        )
    }
}
