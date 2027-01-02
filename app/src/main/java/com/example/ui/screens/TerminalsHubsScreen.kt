package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material.icons.rounded.Warehouse
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.DotAndRoadsideSystem
import com.example.game.DynamicWeatherSystem
import com.example.game.Hub
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.game.dynamicCityFuelPrice
import com.example.game.formatCompact
import com.example.game.fuelBulkDiscountPct
import com.example.media.MediaLibrary
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.HubFuelStorageTankBayCanvas
import com.example.ui.components.ManufacturerLogoBadge
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.RadialArcGauge
import com.example.ui.components.ShowroomAbyss
import com.example.ui.components.ShowroomHairline
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.directionalSlideTransform
import com.example.ui.components.gameCockpitBackground
import com.example.ui.components.resolveLiveryAccent
import com.example.ui.components.studioRenderFor
import com.example.ui.components.studioRenderForModel
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

private enum class HubStationTab(val label: String) {
    YARD("YARD"),
    FUEL("FUEL SILO"),
    CREW("CREW"),
    ROUTES("ROUTES"),
}

private enum class OwnedHubFilter(val label: String) {
    ALL("ALL"),
    FUEL_LOW("LOW FUEL"),
    EV_ONLINE("EV BAY"),
    HAS_PARKED("PARKED"),
}

private sealed interface PendingTerminalSpend {
    data class Upgrade(val hub: Hub, val nextLevel: Int, val cost: Double) : PendingTerminalSpend
    data class BuildEv(val hub: Hub, val cost: Double) : PendingTerminalSpend
    data class BuyFuel(val hub: Hub, val liters: Double, val cost: Double, val cityPrice: Double, val discountPct: Int) : PendingTerminalSpend
}

/**
 * Operations Dispatch Terminal Yard & Base Management.
 */
@Composable
fun OwnedTerminalsHubsScreen(
    uiState: MeridianUiState,
    onUpgradeHub: (Hub) -> Unit,
    onBuyHubFuel: (String, Double) -> Unit,
    onBuildChargingStation: (String) -> Unit,
    onOpenUnitDetails: (String) -> Unit,
    onInspectDriver: (String) -> Unit = {},
    onOpenBuyHubs: () -> Unit,
    onBack: () -> Unit,
) {
    val activeDiv = uiState.activeDivision
    val accent = activeDiv.accent
    val ownedHubs = remember(uiState.unlockedHubCodes, activeDiv) {
        WorldCatalog.hubs.filter {
            it.code in uiState.unlockedHubCodes && when (activeDiv) {
                TransportMode.ROAD -> true
                TransportMode.SEA -> it.supportsSea
                TransportMode.AIR -> it.supportsAir
            }
        }
    }
    var activeHubCode by remember { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf(OwnedHubFilter.ALL) }
    val selectedHub = ownedHubs.firstOrNull { it.code == activeHubCode }

    BackHandler(enabled = selectedHub != null) {
        activeHubCode = null
    }

    AnimatedContent(
        targetState = selectedHub,
        transitionSpec = directionalSlideTransform(orderOf = { if (it == null) 0 else 1 }, durationMs = 220),
        label = "owned_hub_detail",
    ) { hubDetail ->
        if (hubDetail != null) {
            OwnedHubFullPage(
                hub = hubDetail,
                uiState = uiState,
                onUpgradeHub = onUpgradeHub,
                onBuyHubFuel = onBuyHubFuel,
                onBuildChargingStation = onBuildChargingStation,
                onOpenUnitDetails = onOpenUnitDetails,
                onInspectDriver = onInspectDriver,
                onBack = { activeHubCode = null },
            )
        } else {
            val totalParked = remember(uiState.divisionFleet, uiState.unlockedHubCodes) {
                uiState.divisionFleet.count {
                    it.currentHubCode in uiState.unlockedHubCodes &&
                        it.assignment == null &&
                        it.status != UnitStatus.EN_ROUTE &&
                        it.status != UnitStatus.DELAYED
                }
            }
            val evOnlineCount = remember(ownedHubs, uiState.hubChargingStations) {
                ownedHubs.count { uiState.hasChargingStation(it.code) }
            }
            val avgFuelPct = remember(ownedHubs, uiState.hubFuelStorageLiters, uiState.hubLevels) {
                if (ownedHubs.isEmpty()) 0
                else ownedHubs.map { h ->
                    val stored = uiState.hubFuelStoredOf(h.code)
                    val cap = uiState.hubFuelCapacityOf(h.code).coerceAtLeast(1.0)
                    ((stored / cap) * 100.0).coerceIn(0.0, 100.0)
                }.average().toInt()
            }

            val filteredHubs = remember(ownedHubs, filter, uiState.divisionFleet, uiState.hubFuelStorageLiters, uiState.hubChargingStations) {
                ownedHubs.filter { hub ->
                    val fuelPct = ((uiState.hubFuelStoredOf(hub.code) / uiState.hubFuelCapacityOf(hub.code).coerceAtLeast(1.0)) * 100.0).toInt()
                    val parked = uiState.divisionFleet.count {
                        it.currentHubCode == hub.code &&
                            it.assignment == null &&
                            it.status != UnitStatus.EN_ROUTE &&
                            it.status != UnitStatus.DELAYED
                    }
                    when (filter) {
                        OwnedHubFilter.ALL -> true
                        OwnedHubFilter.FUEL_LOW -> fuelPct < 35
                        OwnedHubFilter.EV_ONLINE -> activeDiv == TransportMode.ROAD && uiState.hasChargingStation(hub.code)
                        OwnedHubFilter.HAS_PARKED -> parked > 0
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .gameCockpitBackground(accent),
            ) {
                val stagedNoun = when (activeDiv) {
                    TransportMode.ROAD -> "RIGS"
                    TransportMode.SEA -> "VESSELS"
                    TransportMode.AIR -> "AIRCRAFT"
                }
                HqSubHeader(
                    title = "Terminal Network",
                    subtitle = "${ownedHubs.size} BASES ACTIVE • $totalParked $stagedNoun STAGED",
                    accent = accent,
                    onBack = onBack,
                    trailingBadge = if (activeDiv == TransportMode.ROAD) {
                        {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SignalEmerald.copy(alpha = 0.16f))
                                    .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = "$evOnlineCount EV BAY",
                                    style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                                )
                            }
                        }
                    } else null,
                )

                GameHeroSceneBanner(
                    imageRes = when (activeDiv) {
                        TransportMode.ROAD -> R.drawable.img_terminal_hub_1798665311660
                        TransportMode.SEA -> R.drawable.img_fleet_ship
                        TransportMode.AIR -> R.drawable.img_fleet_plane
                    },
                    eyebrow = "${activeDiv.shortLabel.uppercase(java.util.Locale.US)} DISPATCH BASES",
                    title = "${ownedHubs.size} ${activeDiv.shortLabel} Terminals",
                    subtitle = "AVG SILO $avgFuelPct% • ${uiState.divisionOpenedRoutes.size} CORRIDORS • $totalParked STAGED",
                    accent = accent,
                    height = 132.dp,
                    trailing = {
                        RadialArcGauge(
                            label = "AVG FUEL",
                            valueText = "$avgFuelPct%",
                            fraction = (avgFuelPct / 100f).coerceIn(0f, 1f),
                            color = if (avgFuelPct < 30) HighwayAmber else SignalEmerald,
                            size = 60.dp,
                        )
                    },
                )

                val visibleFilters = remember(activeDiv) {
                    OwnedHubFilter.entries.filter { activeDiv == TransportMode.ROAD || it != OwnedHubFilter.EV_ONLINE }
                }
                val activeFilter = if (filter in visibleFilters) filter else OwnedHubFilter.ALL
                GameSegmentBar(
                    labels = visibleFilters.map { it.label },
                    selectedIndex = visibleFilters.indexOf(activeFilter).coerceAtLeast(0),
                    accent = accent,
                    onSelect = { filter = visibleFilters[it] },
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    GameTelemetryBand(background = Color(0xFF12161D)) {
                        GameActionButton(
                            text = "Expand Network — Buy Hubs & Routes",
                            sublabel = "${WorldCatalog.hubs.size - ownedHubs.size} terminals available worldwide",
                            icon = Icons.Rounded.AddBusiness,
                            accent = SignalEmerald,
                            testTagName = "open_buy_hubs_market",
                            onClick = onOpenBuyHubs,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    GameSectionStrip(
                        title = "Owned Facility Bays",
                        accent = accent,
                        trailing = "${filteredHubs.size} STATIONS",
                    )

                    if (filteredHubs.isEmpty()) {
                        HqEmptyState(
                            icon = Icons.Rounded.Hub,
                            title = "No matching terminals",
                            body = "Switch bay filter or expand your global terminal network.",
                            accent = accent,
                            actionLabel = if (filter != OwnedHubFilter.ALL) "Show All Terminals" else "Open Hub Market",
                            onAction = {
                                if (filter != OwnedHubFilter.ALL) filter = OwnedHubFilter.ALL else onOpenBuyHubs()
                            },
                        )
                    } else {
                        filteredHubs.forEachIndexed { idx, hub ->
                            val lvl = uiState.hubLevelOf(hub.code)
                            val parked = uiState.divisionFleet.count {
                                it.currentHubCode == hub.code &&
                                    it.assignment == null &&
                                    it.status != UnitStatus.EN_ROUTE &&
                                    it.status != UnitStatus.DELAYED
                            }
                            val fuelStored = uiState.hubFuelStoredOf(hub.code)
                            val fuelCap = uiState.hubFuelCapacityOf(hub.code).coerceAtLeast(1.0)
                            val fuelPct = ((fuelStored / fuelCap) * 100.0).toInt().coerceIn(0, 100)
                            val fuelColor = when {
                                fuelPct < 25 -> CriticalCoral
                                fuelPct < 55 -> HighwayAmber
                                else -> SignalEmerald
                            }
                            val hasEv = activeDiv == TransportMode.ROAD && uiState.hasChargingStation(hub.code)
                            val weather = DynamicWeatherSystem.weatherForHub(hub, uiState.gameDay, uiState.gameHourFloat, uiState.storms)
                            val routesCount = uiState.divisionOpenedRoutes.count { it.originCode == hub.code || it.destCode == hub.code }

                            TerminalBayFacilityRow(
                                hub = hub,
                                activeMode = activeDiv,
                                level = lvl,
                                parkedCount = parked,
                                fuelPct = fuelPct,
                                fuelColor = fuelColor,
                                hasEv = hasEv,
                                weatherLabel = weather.condition.label,
                                routesCount = routesCount,
                                accent = accent,
                                oddRow = idx % 2 == 1,
                                onClick = { activeHubCode = hub.code },
                            )
                            HorizontalDivider(color = ShowroomHairline)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun TerminalBayFacilityRow(
    hub: Hub,
    activeMode: TransportMode,
    level: Int,
    parkedCount: Int,
    fuelPct: Int,
    fuelColor: Color,
    hasEv: Boolean,
    weatherLabel: String,
    routesCount: Int,
    accent: Color,
    oddRow: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (oddRow) Color(0xFF141922) else Color(0xFF181D25))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("owned_hub_card_${hub.code}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Hub Visual Stamp Tile with Terminal Artwork
        Box(
            modifier = Modifier
                .size(72.dp, 64.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
        ) {
            MeridianAsyncImage(
                modelRes = when (activeMode) {
                    TransportMode.ROAD -> R.drawable.img_terminal_hub_1798665311660
                    TransportMode.SEA -> R.drawable.img_fleet_ship
                    TransportMode.AIR -> R.drawable.img_fleet_plane
                },
                contentDescription = hub.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88060D19)),
            )
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = hub.code,
                    style = MonoMedium.copy(color = InkWhite, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp),
                )
                Text(
                    text = "LV $level",
                    style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${hub.name}, ${hub.country}",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = InkWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "$parkedCount STAGED",
                    style = MonoSmall.copy(
                        color = if (parkedCount > 0) SignalEmerald else InkMuted,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                    ),
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SILO $fuelPct%",
                    style = MonoSmall.copy(color = fuelColor, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                )
                HqMeterBar(
                    fraction = (fuelPct / 100f).coerceIn(0f, 1f),
                    color = fuelColor,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$routesCount ROUTES • $weatherLabel",
                    style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                HubModeTag(activeMode.shortLabel, activeMode.accent)
                if (activeMode == TransportMode.ROAD && hasEv) HubModeTag("EV", Color(0xFF4ADE80))
            }
        }
    }
}

@Composable
private fun HubModeTag(label: String, color: Color) {
    Text(
        text = label,
        style = MonoSmall.copy(color = color, fontWeight = FontWeight.ExtraBold, fontSize = 8.sp),
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.14f))
            .border(0.7.dp, color.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 1.5.dp),
    )
}

@Composable
private fun OwnedHubFullPage(
    hub: Hub,
    uiState: MeridianUiState,
    onUpgradeHub: (Hub) -> Unit,
    onBuyHubFuel: (String, Double) -> Unit,
    onBuildChargingStation: (String) -> Unit,
    onOpenUnitDetails: (String) -> Unit,
    onInspectDriver: (String) -> Unit,
    onBack: () -> Unit,
) {
    var tab by remember { mutableStateOf(HubStationTab.YARD) }
    var pendingSpend by remember { mutableStateOf<PendingTerminalSpend?>(null) }

    BackHandler(enabled = tab != HubStationTab.YARD) {
        tab = HubStationTab.YARD
    }

    val lvl = uiState.hubLevelOf(hub.code)
    val upgradeCost = hub.baseUpgradeCost * (0.62 * lvl)
    val tierLabel = when {
        lvl >= 4 -> "Mega Logistics Terminal"
        lvl == 3 -> "International Hub"
        lvl == 2 -> "Regional Freight Yard"
        else -> "Local Dispatch Depot"
    }
    val hasEv = uiState.hasChargingStation(hub.code)
    val evBuildCost = 42_000.0
    val fuelStored = uiState.hubFuelStoredOf(hub.code)
    val fuelCap = uiState.hubFuelCapacityOf(hub.code)
    val weather = DynamicWeatherSystem.weatherForHub(hub, uiState.gameDay, uiState.gameHourFloat, uiState.storms)
    val activeDiv = uiState.activeDivision
    val parkedUnits = uiState.divisionFleet.filter { it.currentHubCode == hub.code }
    val hubRoutes = uiState.divisionOpenedRoutes.filter { it.originCode == hub.code || it.destCode == hub.code }
    val templatesById = remember { WorldCatalog.templates.associateBy { it.modelId } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .gameCockpitBackground(MaritimeCyan),
    ) {
        HqSubHeader(
            title = hub.name,
            subtitle = "${hub.code} • LEVEL $lvl ${tierLabel.uppercase()}",
            accent = MaritimeCyan,
            onBack = onBack,
            trailingBadge = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(HighwayAmber.copy(alpha = 0.16f))
                        .border(1.dp, HighwayAmber.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "${parkedUnits.size} UNITS",
                        style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                    )
                }
            },
        )

        GameHeroSceneBanner(
            imageRes = when (activeDiv) {
                TransportMode.ROAD -> R.drawable.img_terminal_hub_1798665311660
                TransportMode.SEA -> R.drawable.img_fleet_ship
                TransportMode.AIR -> R.drawable.img_fleet_plane
            },
            eyebrow = "${hub.country} • ${weather.condition.label}",
            title = "${hub.code} Operations Yard",
            subtitle = "FUEL SILO ${formatCompact(fuelStored)}/${formatCompact(fuelCap)} L • ${hubRoutes.size} CORRIDORS",
            accent = activeDiv.accent,
            height = 128.dp,
            trailing = {
                RadialArcGauge(
                    label = "TIER",
                    valueText = "L$lvl",
                    fraction = (lvl / 5f).coerceIn(0.2f, 1f),
                    color = HighwayAmber,
                    size = 58.dp,
                )
            },
        )

        GameSegmentBar(
            labels = HubStationTab.entries.map { it.label },
            selectedIndex = tab.ordinal,
            accent = MaritimeCyan,
            onSelect = { tab = HubStationTab.entries[it] },
        )

        AnimatedContent(
            targetState = tab,
            transitionSpec = directionalSlideTransform(orderOf = { it.ordinal }, durationMs = 200),
            label = "hub_detail_tabs",
            modifier = Modifier.weight(1f),
        ) { currentTab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                when (currentTab) {
                    HubStationTab.YARD -> {
                        if (activeDiv == TransportMode.ROAD) {
                            GameSectionStrip(
                                title = "EV Megawatt Charging Bay",
                                accent = if (hasEv) SignalEmerald else HighwayAmber,
                                trailing = if (hasEv) "ONLINE" else "OFFLINE",
                            )
                            GameTelemetryBand {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    MeridianAsyncImage(
                                        modelRes = R.drawable.part_ev_battery,
                                        contentDescription = "EV Charging Bay",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ShowroomAbyss)
                                            .border(1.dp, (if (hasEv) SignalEmerald else HighwayAmber).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                            .padding(6.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = if (hasEv) "High-Power DC Chargers Active" else "Install 1.2 MW EV Fast Chargers",
                                            fontFamily = SpaceGroteskFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = InkWhite,
                                        )
                                        Text(
                                            text = if (hasEv) "Zero-fee express turnaround for all E-Trucks" else "Required for rapid turnaround & grid charging",
                                            style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                                        )
                                    }
                                }
                                if (!hasEv) {
                                    GameActionButton(
                                        text = "Build EV Charging Station",
                                        sublabel = "$${formatCompact(evBuildCost)}",
                                        icon = Icons.Rounded.Bolt,
                                        accent = SignalEmerald,
                                        enabled = uiState.cash >= evBuildCost,
                                        testTagName = "build_ev_station_${hub.code}",
                                        onClick = { pendingSpend = PendingTerminalSpend.BuildEv(hub, evBuildCost) },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }

                        GameSectionStrip(
                            title = "Terminal Expansion & Workshop",
                            accent = HighwayAmber,
                            trailing = "LEVEL $lvl / 5",
                        )
                        GameTelemetryBand(background = Color(0xFF141922)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                MeridianAsyncImage(
                                    modelRes = R.drawable.img_trailers_logistics_bay_1798679022697,
                                    contentDescription = "Terminal Bay",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp, 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, HighwayAmber.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (lvl < 5) "Upgrade to Level ${lvl + 1}" else "Maximum Terminal Capacity",
                                        fontFamily = SpaceGroteskFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = InkWhite,
                                    )
                                    Text(
                                        text = "+18,000 L tank capacity & -12% dock fees per level",
                                        style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                                    )
                                    HqMeterBar(fraction = (lvl / 5f).coerceIn(0.2f, 1f), color = HighwayAmber)
                                }
                            }
                            if (lvl < 5) {
                                GameActionButton(
                                    text = "Upgrade Facility to Level ${lvl + 1}",
                                    sublabel = "$${formatCompact(upgradeCost)}",
                                    icon = Icons.Rounded.Upgrade,
                                    accent = HighwayAmber,
                                    enabled = uiState.cash >= upgradeCost,
                                    onClick = { pendingSpend = PendingTerminalSpend.Upgrade(hub, lvl + 1, upgradeCost) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            } else {
                                HqLedgerRow("Facility Rating", "MAX TIER • MEGA TERMINAL", SignalEmerald, highlighted = true)
                            }
                        }

                        GameSectionStrip(
                            title = "Parked Vehicles & Bay Queue",
                            accent = MaritimeCyan,
                            trailing = "${parkedUnits.size} UNITS",
                        )
                        if (parkedUnits.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.LocalShipping,
                                title = "Bay Clear",
                                body = "No units are currently staged at ${hub.name}.",
                                accent = MaritimeCyan,
                            )
                        } else {
                            parkedUnits.forEach { u ->
                                val tpl = templatesById[u.templateId]
                                val livery = resolveLiveryAccent(u.liveryIndex, u.mode.accent)
                                val dot = DotAndRoadsideSystem.evaluateDotStatus(u)
                                val renderRes = tpl?.let { studioRenderForModel(it) } ?: studioRenderFor(tpl?.manufacturerId, u.mode)
                                val statusColor = when (u.status) {
                                    UnitStatus.EN_ROUTE -> SignalEmerald
                                    UnitStatus.DELAYED -> HighwayAmber
                                    UnitStatus.BROKEN_DOWN -> CriticalCoral
                                    UnitStatus.MAINTENANCE -> MaritimeCyan
                                    UnitStatus.RESTING -> MaritimeCyan
                                    UnitStatus.IDLE -> InkSecondary
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF141922))
                                        .clickable { onOpenUnitDetails(u.id) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp, 44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ShowroomAbyss)
                                            .border(1.dp, livery.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        MeridianAsyncImage(
                                            modelRes = renderRes,
                                            contentDescription = u.modelName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            ManufacturerLogoBadge(manufacturerId = tpl?.manufacturerId, size = 18.dp, ringColor = livery)
                                            Text(
                                                text = "${u.callsign} • ${u.modelName}",
                                                fontFamily = SpaceGroteskFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = InkWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text = "COND ${u.conditionPct.toInt()}% • FUEL ${u.fuelPct.toInt()}% • DOT ${dot.label}",
                                            style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                                        )
                                    }
                                    Text(
                                        text = u.status.label,
                                        style = MonoSmall.copy(color = statusColor, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp),
                                    )
                                }
                                HorizontalDivider(color = ShowroomHairline)
                            }
                        }
                    }

                    HubStationTab.FUEL -> {
                        val cityPrice = dynamicCityFuelPrice(hub, uiState.gameDay, uiState.dieselPrice)
                        val pendingFuelOrder = uiState.pendingFuelOrders.firstOrNull { it.hubCode == hub.code }
                        val roomLeft = (fuelCap - fuelStored).coerceAtLeast(0.0)

                        GameSectionStrip(
                            title = "Bulk Fuel & Oil Silos",
                            accent = HighwayAmber,
                            trailing = "$${String.format(Locale.US, "%.2f", cityPrice)}/L",
                        )
                        GameTelemetryBand {
                            HubFuelStorageTankBayCanvas(
                                hubCode = hub.code,
                                tierLabel = tierLabel,
                                fuelStoredLiters = fuelStored,
                                fuelCapacityLiters = fuelCap,
                                dieselPricePerLiter = cityPrice,
                                oilReservePct = (0.76f + (lvl * 0.05f)).coerceIn(0.6f, 0.98f),
                            )

                            if (pendingFuelOrder != null) {
                                val remSec = ((pendingFuelOrder.arrivalEpochMs - System.currentTimeMillis()).coerceAtLeast(0L) / 1000L)
                                HqLedgerRow(
                                    label = "Tanker En Route (+${formatCompact(pendingFuelOrder.liters)} L)",
                                    value = if (remSec > 0L) "ETA ${remSec}s" else "UNLOADING",
                                    valueColor = HighwayAmber,
                                    highlighted = true,
                                )
                            } else {
                                val batches = listOf(5_000.0, 12_000.0, roomLeft.coerceAtMost(25_000.0).coerceAtLeast(2_000.0))
                                    .distinct()
                                    .filter { it <= roomLeft + 250.0 }
                                if (roomLeft < 500.0) {
                                    HqLedgerRow("Bulk Silo Tank Status", "100% FULL", SignalEmerald, highlighted = true)
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        batches.forEach { liters ->
                                            val discount = fuelBulkDiscountPct(liters)
                                            val orderCost = liters * cityPrice * (1.0 - discount / 100.0)
                                            GameActionButton(
                                                text = "+${formatCompact(liters)}L",
                                                sublabel = "$${formatCompact(orderCost)}",
                                                accent = HighwayAmber,
                                                compact = true,
                                                enabled = uiState.cash >= orderCost,
                                                onClick = {
                                                    pendingSpend = PendingTerminalSpend.BuyFuel(hub, liters, orderCost, cityPrice, discount)
                                                },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HubStationTab.CREW -> {
                        GameSectionStrip(
                            title = "Stationed Crew & HOS Readiness",
                            accent = MaritimeCyan,
                            trailing = "${parkedUnits.size} DRIVERS",
                        )
                        if (parkedUnits.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.Person,
                                title = "No Stationed Crew",
                                body = "Assign units to ${hub.name} to view driver fatigue & HOS telemetry.",
                                accent = MaritimeCyan,
                            )
                        } else {
                            parkedUnits.forEach { u ->
                                val driverProfile = uiState.driverForUnit(u)
                                val driverMedia = MediaLibrary.Drivers.resolve(u.driverName, u.mode)
                                val fatigueColor = when {
                                    u.driverFatiguePct >= 75 -> CriticalCoral
                                    u.driverFatiguePct >= 45 -> HighwayAmber
                                    else -> SignalEmerald
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF181D25))
                                        .clickable {
                                            if (driverProfile != null) onInspectDriver(driverProfile.id)
                                            else onOpenUnitDetails(u.id)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    MeridianAsyncImage(
                                        modelRes = driverMedia.portraitRes,
                                        contentDescription = driverMedia.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, driverMedia.uniformAccent, CircleShape),
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "${driverMedia.displayName} • ${driverMedia.nationalityCode}",
                                                fontFamily = SpaceGroteskFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                                color = InkWhite,
                                            )
                                            Text(
                                                text = "${u.driverFatiguePct.toInt()}% FATIGUE",
                                                style = MonoSmall.copy(color = fatigueColor, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                            )
                                        }
                                        val traitText = driverProfile?.traits?.firstOrNull()?.badge
                                        Text(
                                            text = "${u.callsign} • ${driverMedia.roleTitle}" +
                                                (if (traitText != null) " • $traitText" else " (${driverMedia.licenseTier})"),
                                            style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                                        )
                                        HqMeterBar(fraction = ((100.0 - u.driverFatiguePct) / 100.0).toFloat(), color = fatigueColor)
                                    }
                                }
                                HorizontalDivider(color = ShowroomHairline)
                            }
                        }
                    }

                    HubStationTab.ROUTES -> {
                        GameHeroSceneBanner(
                            imageRes = R.drawable.img_route_corridor_1798665311464,
                            eyebrow = "ACTIVE FREIGHT LANES",
                            title = "${hubRoutes.size} Open Corridors",
                            subtitle = "Originating or terminating at ${hub.name} (${hub.code})",
                            accent = SignalEmerald,
                            height = 112.dp,
                        )
                        GameSectionStrip(
                            title = "Corridor Registry",
                            accent = SignalEmerald,
                            trailing = "${hubRoutes.size} LANES",
                        )
                        if (hubRoutes.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.AltRoute,
                                title = "No Corridors Opened",
                                body = "Open freight routes from ${hub.name} in the Hubs & Route Network market.",
                                accent = SignalEmerald,
                            )
                        } else {
                            hubRoutes.forEach { route ->
                                val otherCode = if (route.originCode == hub.code) route.destCode else route.originCode
                                val otherHub = WorldCatalog.hubsByCode[otherCode]
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF141922))
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(route.mode.accent.copy(alpha = 0.16f))
                                            .border(1.dp, route.mode.accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = when (route.mode) {
                                                com.example.game.TransportMode.ROAD -> Icons.Rounded.LocalShipping
                                                com.example.game.TransportMode.SEA -> Icons.Rounded.DirectionsBoat
                                                com.example.game.TransportMode.AIR -> Icons.Rounded.AirplanemodeActive
                                            },
                                            contentDescription = null,
                                            tint = route.mode.accent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${hub.code} ↔ $otherCode (${otherHub?.name ?: otherCode})",
                                            fontFamily = SpaceGroteskFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = InkWhite,
                                        )
                                        Text(
                                            text = "${route.distanceKm.toInt()} km • ${route.mode.shortLabel} Corridor",
                                            style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                                        )
                                    }
                                    Text(
                                        text = "OPEN",
                                        style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp),
                                    )
                                }
                                HorizontalDivider(color = ShowroomHairline)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    pendingSpend?.let { spend ->
        when (spend) {
            is PendingTerminalSpend.Upgrade -> ConfirmSpendDialog(
                title = "Upgrade ${spend.hub.name}",
                subtitle = "Expand to Level ${spend.nextLevel} Terminal",
                confirmLabel = "Upgrade ($${formatCompact(spend.cost)})",
                accent = HighwayAmber,
                icon = Icons.Rounded.Upgrade,
                cashDelta = -spend.cost,
                currentCash = uiState.cash,
                details = listOf(
                    SpendDetailLine("Added Fuel Capacity", "+18,000 L Silo", SignalEmerald),
                    SpendDetailLine("Dock & Handling Fee", "-12% Per Dispatch", MaritimeCyan),
                ),
                onConfirm = {
                    pendingSpend = null
                    onUpgradeHub(spend.hub)
                },
                onDismiss = { pendingSpend = null },
                confirmTestTag = "confirm_hub_upgrade_yes",
            )

            is PendingTerminalSpend.BuildEv -> ConfirmSpendDialog(
                title = "Install EV Charging Bay",
                subtitle = "${spend.hub.name} (${spend.hub.code}) • 1.2 MW DC Grid",
                confirmLabel = "Install ($${formatCompact(spend.cost)})",
                accent = SignalEmerald,
                icon = Icons.Rounded.Bolt,
                cashDelta = -spend.cost,
                currentCash = uiState.cash,
                details = listOf(
                    SpendDetailLine("Charging Speed", "1.2 MW Express Turnaround", SignalEmerald),
                    SpendDetailLine("Grid Power Fee", "Zero surcharge for E-Trucks", MaritimeCyan),
                ),
                onConfirm = {
                    pendingSpend = null
                    onBuildChargingStation(spend.hub.code)
                },
                onDismiss = { pendingSpend = null },
                confirmTestTag = "confirm_ev_build_yes",
            )

            is PendingTerminalSpend.BuyFuel -> ConfirmSpendDialog(
                title = "Dispatch Bulk Fuel Tanker",
                subtitle = "${spend.hub.name} (${spend.hub.code}) • +${formatCompact(spend.liters)} L",
                confirmLabel = "Order ($${formatCompact(spend.cost)})",
                accent = HighwayAmber,
                icon = Icons.Rounded.LocalGasStation,
                cashDelta = -spend.cost,
                currentCash = uiState.cash,
                details = listOf(
                    SpendDetailLine("Spot Price", "$${String.format(Locale.US, "%.2f", spend.cityPrice)}/L", InkWhite),
                    SpendDetailLine("Bulk Savings", "-${spend.discountPct}% Volume Discount", SignalEmerald),
                ),
                onConfirm = {
                    pendingSpend = null
                    onBuyHubFuel(spend.hub.code, spend.liters)
                },
                onDismiss = { pendingSpend = null },
                confirmTestTag = "confirm_bulk_fuel_yes",
            )
        }
    }
}
