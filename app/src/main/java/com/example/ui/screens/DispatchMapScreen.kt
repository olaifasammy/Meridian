package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.FleetUnit
import com.example.game.MeridianUiState
import com.example.game.RealRouteRepository
import com.example.game.TransportMode
import com.example.game.WorldCatalog
import com.example.ui.components.ActiveJobsSideDrawer
import com.example.ui.map.MapProjection
import com.example.ui.map.MeridianFlatMap
import com.example.ui.map.MeridianLeafletMap
import com.example.ui.map.MeridianGlobe3D
import com.example.ui.map.MeridianMapController
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SlateSurface
import java.util.Locale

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
    val hqHub = WorldCatalog.hubsByCode[uiState.hqHubCode]
    val hqLon = hqHub?.lon ?: 7.0
    val hqLat = hqHub?.lat ?: 49.0

    val controller = remember {
        MeridianMapController(initialLon = hqLon, initialLat = hqLat)
    }
    var jobsDrawerOpen by remember { mutableStateOf(false) }

    val activeDiv = uiState.activeDivision
    val activeJobs = uiState.fleet.filter { it.assignment != null && it.mode == activeDiv }
    val isGlobe = controller.projection == MapProjection.GLOBE_3D

    val flyToUnit: (FleetUnit) -> Unit = { unit ->
        onSelectUnit(unit.id)
        val asg = unit.assignment
        if (asg != null) {
            val o = WorldCatalog.hubsByCode[asg.originCode]
            val d = WorldCatalog.hubsByCode[asg.destCode]
            if (o != null && d != null) {
                val gp = RealRouteRepository.samplePosition(o, d, unit.mode, asg.progress.toDouble())
                val targetFlatZoom = when (unit.mode) {
                    TransportMode.ROAD -> 10.5
                    TransportMode.SEA -> 4.6
                    TransportMode.AIR -> 3.2
                }
                controller.flyTo(
                    lon = gp.lon,
                    lat = gp.lat,
                    targetFlatZoom = targetFlatZoom,
                    switchToFlat = true,
                )
            }
        } else {
            val hub = WorldCatalog.hubsByCode[unit.currentHubCode]
            if (hub != null) {
                controller.flyTo(
                    lon = hub.lon,
                    lat = hub.lat,
                    targetFlatZoom = 6.0,
                    switchToFlat = true,
                )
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

    // Full-screen edge-to-edge offline GPU 3D Globe & 2D Flat World Map
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
    ) {
        Crossfade(
            targetState = controller.projection,
            label = "map_projection_switch",
            modifier = Modifier.fillMaxSize(),
        ) { projection ->
            when (projection) {
                MapProjection.GLOBE_3D -> {
                    MeridianGlobe3D(
                        uiState = uiState,
                        controller = controller,
                        onUnitSelected = { id ->
                            onSelectUnit(id)
                            onInspectUnit(id)
                        },
                        onHubSelected = { },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                MapProjection.FLAT_2D -> {
                    MeridianLeafletMap(
                        uiState = uiState,
                        controller = controller,
                        onUnitSelected = { id: String ->
                            onSelectUnit(id)
                            onInspectUnit(id)
                        },
                        onHubSelected = { },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        // Floating Top Controls over Map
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
                        val zoomValue = if (isGlobe) controller.globeZoom else controller.flatZoom
                        Text(
                            text = "Z${String.format(Locale.US, "%.1f", zoomValue)}",
                            style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp),
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Toggle GPU 3D Globe ↔ Flat World Map
                    Surface(
                        color = SlateSurface.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isGlobe) SignalEmerald.copy(alpha = 0.65f) else HairlineBorder,
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { controller.toggleProjection() }
                            .testTag("toggle_globe_projection"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (isGlobe) Icons.Rounded.Public else Icons.Rounded.Map,
                                contentDescription = "Toggle 3D Globe or Flat World Map",
                                tint = SignalEmerald,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (isGlobe) "3D GLOBE" else "FLAT MAP",
                                style = MonoSmall.copy(
                                    color = InkWhite,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }

                    // Flat map layer switcher (Dark Ops / Satellite / Chart)
                    if (!isGlobe) {
                        Surface(
                            color = SlateSurface.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { controller.cycleFlatStyle() }
                                .testTag("cycle_map_style"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Layers,
                                    contentDescription = "Switch map layer style",
                                    tint = HighwayAmber,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = controller.flatStyle.label,
                                    style = MonoSmall.copy(
                                        color = InkWhite,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { controller.resetOrToggleFocus(hubLon = hqLon, hubLat = hqLat) },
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
                                imageVector = if (controller.isZoomedIn) Icons.Rounded.ZoomOutMap else Icons.Rounded.MyLocation,
                                contentDescription = if (controller.isZoomedIn) "Zoom out to world overview" else "Zoom in on HQ hub",
                                tint = if (controller.isZoomedIn) SignalEmerald else InkWhite,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // Bottom-left tactile + / - Zoom controls (accessible single-finger / emulator zooming)
        Surface(
            color = SlateSurface.copy(alpha = 0.90f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, HairlineBorder),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 18.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IconButton(
                    onClick = { controller.zoomBy(1.85) },
                    modifier = Modifier.testTag("map_zoom_in"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Zoom in",
                        tint = InkWhite,
                        modifier = Modifier.size(20.dp),
                    )
                }
                HorizontalDivider(
                    color = HairlineBorder,
                    modifier = Modifier.width(28.dp),
                )
                IconButton(
                    onClick = { controller.zoomBy(1.0 / 1.85) },
                    modifier = Modifier.testTag("map_zoom_out"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Zoom out",
                        tint = InkWhite,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // Right-edge slide-out Active Jobs Drawer with pagination & inline telemetry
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
            style = MonoSmall.copy(
                color = InkWhite.copy(alpha = 0.92f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}
