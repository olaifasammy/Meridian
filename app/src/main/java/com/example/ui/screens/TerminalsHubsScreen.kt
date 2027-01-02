package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material.icons.rounded.Warehouse
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.game.dynamicCityFuelPrice
import com.example.game.formatCompact
import com.example.game.fuelBulkDiscountPct
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.HubFuelStorageTankBayCanvas
import com.example.ui.components.ManufacturerLogoBadge
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.ShowroomAbyss
import com.example.ui.components.ShowroomElevated
import com.example.ui.components.ShowroomHairline
import com.example.ui.components.ShowroomHairlineStrong
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.directionalSlideTransform
import com.example.ui.components.gameCockpitBackground
import com.example.ui.components.resolveLiveryAccent
import com.example.ui.theme.CriticalCoral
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
import java.util.Locale

private enum class OwnedHubFilter(val label: String) {
    ALL("ALL"),
    FUEL_LOW("FUEL <35%"),
    EV_ONLINE("EV ONLINE"),
    HAS_PARKED("WITH UNITS"),
}

private enum class HubWorkspaceTab(val label: String) {
    OVERVIEW("OVERVIEW"),
    STORAGE("FUEL BAY"),
    VEHICLES("PARKED"),
    DRIVERS("CREW"),
    WORKSHOP("WORKSHOP"),
    TERMINALS("ROUTES"),
}

private sealed interface PendingTerminalSpend {
    data class UpgradeHub(val hub: Hub, val currentTier: Int, val cost: Double) : PendingTerminalSpend
    data class BuildCharger(val hub: Hub, val cost: Double) : PendingTerminalSpend
    data class BuyFuel(val hub: Hub, val liters: Double, val cost: Double, val discountPct: Int) : PendingTerminalSpend
}

/**
 * Terminals & Hubs Executive Manager.
 * Displays owned network KPIs, search/filtering, per-terminal fuel & EV status,
 * and opens a full-page Terminal Operations workspace with confirmation dialogs.
 */
@Composable
fun OwnedTerminalsHubsScreen(
    uiState: MeridianUiState,
    onUpgradeHub: (Hub) -> Unit,
    onBuyHubFuel: (Hub, Double) -> Unit,
    onBuildChargingStation: (Hub) -> Unit,
    onOpenUnitDetails: (String) -> Unit,
    onOpenBuyHubs: () -> Unit = {},
    onBack: () -> Unit,
) {
    val ownedHubs = remember(uiState.unlockedHubCodes) {
        uiState.unlockedHubCodes.mapNotNull { WorldCatalog.hubsByCode[it] }.sortedBy { it.name }
    }
    val accent = MaritimeCyan
    var activeHubCode by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(OwnedHubFilter.ALL) }

    BackHandler(enabled = activeHubCode != null) {
        activeHubCode = null
    }

    val selectedHub = activeHubCode?.let { WorldCatalog.hubsByCode[it] }

    AnimatedContent(
        targetState = selectedHub,
        transitionSpec = directionalSlideTransform(orderOf = { if (it == null) 0 else 1 }, durationMs = 240),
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
                onBack = { activeHubCode = null },
            )
        } else {
            val totalParked = remember(uiState.fleet, uiState.unlockedHubCodes) {
                uiState.fleet.count {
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

            val filteredHubs = remember(ownedHubs, search, filter, uiState.fleet, uiState.hubFuelStorageLiters, uiState.hubChargingStations) {
                val q = search.trim()
                ownedHubs.filter { hub ->
                    val searchOk = q.isEmpty() ||
                        hub.name.contains(q, true) ||
                        hub.code.contains(q, true) ||
                        hub.country.contains(q, true)
                    val fuelPct = ((uiState.hubFuelStoredOf(hub.code) / uiState.hubFuelCapacityOf(hub.code).coerceAtLeast(1.0)) * 100.0).toInt()
                    val parked = uiState.fleet.count {
                        it.currentHubCode == hub.code &&
                            it.assignment == null &&
                            it.status != UnitStatus.EN_ROUTE &&
                            it.status != UnitStatus.DELAYED
                    }
                    val filterOk = when (filter) {
                        OwnedHubFilter.ALL -> true
                        OwnedHubFilter.FUEL_LOW -> fuelPct < 35
                        OwnedHubFilter.EV_ONLINE -> uiState.hasChargingStation(hub.code)
                        OwnedHubFilter.HAS_PARKED -> parked > 0
                    }
                    searchOk && filterOk
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .gameCockpitBackground(accent),
            ) {
                HqSubHeader(
                    title = "Terminals & Hubs",
                    subtitle = "${ownedHubs.size} OWNED FACILITIES • ${uiState.openedRoutes.size} CORRIDORS",
                    accent = accent,
                    onBack = onBack,
                    trailingBadge = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SignalEmerald.copy(alpha = 0.16f))
                                .border(1.dp, SignalEmerald.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "HQ ${uiState.hqHubCode}",
                                style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                            )
                        }
                    },
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Network Summary Banner Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF10243C), Color(0xFF0A1424)),
                                ),
                            )
                            .border(1.1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                MiniHqMetric("OWNED HUBS", "${ownedHubs.size}", accent)
                                MiniHqMetric("PARKED UNITS", "$totalParked", InkWhite)
                                MiniHqMetric("AVG FUEL", "$avgFuelPct%", if (avgFuelPct < 35) HighwayAmber else SignalEmerald)
                                MiniHqMetric("EV BAYS", "$evOnlineCount/${ownedHubs.size}", SignalEmerald)
                            }
                            HorizontalDivider(color = ShowroomHairline)
                            GameActionButton(
                                text = "Expand Network • Buy Hubs & Routes",
                                sublabel = "${WorldCatalog.activeRegionHubs.size - ownedHubs.size} AVAILABLE IN ${uiState.activeRegion.code}",
                                icon = Icons.Rounded.AddBusiness,
                                accent = SignalEmerald,
                                contentColor = InkDark,
                                testTagName = "open_hubs_marketplace_btn",
                                onClick = onOpenBuyHubs,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    // Search & Quick Filter Strip
                    if (ownedHubs.size > 2 || search.isNotEmpty()) {
                        HqSearchBar(
                            query = search,
                            onQueryChange = { search = it },
                            placeholder = "Search terminal name, code or country...",
                            accent = accent,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OwnedHubFilter.entries.forEach { f ->
                            HqFilterChip(
                                label = f.label,
                                selected = filter == f,
                                accent = accent,
                                onClick = { filter = f },
                            )
                        }
                    }

                    GameSectionStrip(
                        title = "Owned Terminal Facilities",
                        accent = accent,
                        trailing = "${filteredHubs.size} SHOWN",
                    )

                    if (filteredHubs.isEmpty()) {
                        HqEmptyState(
                            icon = Icons.Rounded.Hub,
                            title = if (ownedHubs.isEmpty()) "No Terminals Owned Yet" else "No Matching Terminals",
                            body = if (ownedHubs.isEmpty()) {
                                "Unlock your first regional freight hub to store discounted diesel, station vehicles, and build EV charging bays."
                            } else {
                                "No owned hubs match the selected filter."
                            },
                            accent = accent,
                            actionLabel = if (ownedHubs.isEmpty()) "Browse Hubs Marketplace" else "Reset Filter",
                            onAction = {
                                if (ownedHubs.isEmpty()) onOpenBuyHubs()
                                else {
                                    search = ""
                                    filter = OwnedHubFilter.ALL
                                }
                            },
                        )
                    } else {
                        filteredHubs.forEach { hub ->
                            val isHq = hub.code == uiState.hqHubCode
                            val tier = uiState.hubLevelOf(hub.code)
                            val stationedCount = uiState.fleet.count {
                                it.currentHubCode == hub.code &&
                                    it.assignment == null &&
                                    it.status != UnitStatus.EN_ROUTE &&
                                    it.status != UnitStatus.DELAYED
                            }
                            val fuelStored = uiState.hubFuelStoredOf(hub.code)
                            val fuelCap = uiState.hubFuelCapacityOf(hub.code).coerceAtLeast(1.0)
                            val fuelRatio = (fuelStored / fuelCap).toFloat().coerceIn(0f, 1f)
                            val fuelPct = (fuelRatio * 100f).toInt().coerceIn(0, 100)
                            val hasCharger = uiState.hasChargingStation(hub.code)
                            val wx = DynamicWeatherSystem.weatherForHub(hub, uiState.gameDay, uiState.gameHourFloat, uiState.storms)
                            val fuelColor = if (fuelPct < 25) CriticalCoral else if (fuelPct < 50) HighwayAmber else SignalEmerald

                            HqGlassCard(
                                accent = if (isHq) SignalEmerald.copy(alpha = 0.6f) else accent.copy(alpha = 0.38f),
                                onClick = { activeHubCode = hub.code },
                                modifier = Modifier.testTag("owned_hub_card_${hub.code}"),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(accent.copy(alpha = 0.25f), Color(0xFF0A1424)),
                                                    ),
                                                )
                                                .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = hub.code,
                                                style = MonoMedium.copy(color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp),
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = hub.name,
                                                    fontFamily = SpaceGroteskFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.5.sp,
                                                    color = InkWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (isHq) {
                                                    Text(
                                                        text = "HQ",
                                                        style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.ExtraBold, fontSize = 7.5.sp),
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(SignalEmerald)
                                                            .padding(horizontal = 5.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "${hub.country} • Tier $tier/${hub.maxLevel} • ${wx.condition.label} ${wx.temperatureC}°C",
                                                style = MonoSmall.copy(
                                                    color = if (wx.condition.isHazardous) HighwayAmber else InkSecondary,
                                                    fontSize = 9.sp,
                                                ),
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = "LV.$tier",
                                                style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(if (tier >= hub.maxLevel) HighwayAmber else accent)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                            Text(
                                                text = "MANAGE →",
                                                style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                            )
                                        }
                                    }

                                    // Fuel Tank Mini-Bar & Capability Pills
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(Icons.Rounded.LocalGasStation, contentDescription = null, tint = fuelColor, modifier = Modifier.size(14.dp))
                                        HqMeterBar(fraction = fuelRatio, color = fuelColor, modifier = Modifier.weight(1f))
                                        Text(
                                            text = "$fuelPct% FUEL",
                                            style = MonoSmall.copy(color = fuelColor, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            TerminalCapChip(Icons.Rounded.LocalShipping, "ROAD", true, HighwayAmber)
                                            if (hub.supportsSea) TerminalCapChip(Icons.Rounded.DirectionsBoat, "SEA", true, MaritimeCyan)
                                            if (hub.supportsAir) TerminalCapChip(Icons.Rounded.AirplanemodeActive, "AIR", true, SignalEmerald)
                                            if (hasCharger) TerminalCapChip(Icons.Rounded.Bolt, "EV BAY", true, SignalEmerald)
                                        }
                                        Text(
                                            text = "$stationedCount PARKED",
                                            style = MonoSmall.copy(color = if (stationedCount > 0) InkWhite else InkMuted, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun TerminalCapChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(if (active) color.copy(alpha = 0.14f) else ShowroomElevated)
            .border(0.7.dp, if (active) color.copy(alpha = 0.45f) else ShowroomHairline, RoundedCornerShape(5.dp))
            .padding(horizontal = 6.dp, vertical = 2.5.dp),
    ) {
        Icon(icon, contentDescription = null, tint = if (active) color else InkMuted, modifier = Modifier.size(11.dp))
        Text(
            text = label,
            style = MonoSmall.copy(color = if (active) color else InkMuted, fontWeight = FontWeight.Bold, fontSize = 7.8.sp),
        )
    }
}

@Composable
private fun OwnedHubFullPage(
    hub: Hub,
    uiState: MeridianUiState,
    onUpgradeHub: (Hub) -> Unit,
    onBuyHubFuel: (Hub, Double) -> Unit,
    onBuildChargingStation: (Hub) -> Unit,
    onOpenUnitDetails: (String) -> Unit,
    onBack: () -> Unit,
) {
    val accent = MaritimeCyan
    var tab by remember { mutableStateOf(HubWorkspaceTab.OVERVIEW) }
    var pendingSpend by remember { mutableStateOf<PendingTerminalSpend?>(null) }

    val tier = uiState.hubLevelOf(hub.code)
    val upgradeCost = WorldCatalog.upgradeCostForHub(hub, tier)
    val stationedUnits = uiState.fleet.filter {
        it.currentHubCode == hub.code &&
            it.assignment == null &&
            it.status != UnitStatus.EN_ROUTE &&
            it.status != UnitStatus.DELAYED
    }
    val outboundUnits = uiState.fleet.filter { it.assignment?.originCode == hub.code }
    val inboundUnits = uiState.fleet.filter { it.assignment?.destCode == hub.code }
    val wx = DynamicWeatherSystem.weatherForHub(hub, uiState.gameDay, uiState.gameHourFloat, uiState.storms)

    val fuelStored = uiState.hubFuelStoredOf(hub.code)
    val fuelCap = uiState.hubFuelCapacityOf(hub.code)
    val cityDieselPrice = dynamicCityFuelPrice(hub, uiState.gameDay, uiState.dieselPrice)
    val pendingForHub = uiState.pendingFuelOrders.filter { it.hubCode == hub.code }
    val pendingLiters = pendingForHub.sumOf { it.liters }
    val availSpace = (fuelCap - fuelStored - pendingLiters).coerceAtLeast(0.0)
    val buy5kDiscount = fuelBulkDiscountPct(5_000.0)
    val buy5kCost = 5_000.0 * cityDieselPrice * (1.0 - buy5kDiscount / 100.0)
    val fillDiscount = fuelBulkDiscountPct(availSpace)
    val fillCost = availSpace * cityDieselPrice * (1.0 - fillDiscount / 100.0)

    val hasCharger = uiState.hasChargingStation(hub.code)
    val reqCompanyLv = 6
    val reqHubLv = 3
    val chargerCost = 285_000.0
    val chargerUnlocked = uiState.reputationLevel >= reqCompanyLv && tier >= reqHubLv

    val connectedHubCodes = remember(uiState.openedRoutes, uiState.unlockedHubCodes, hub.code) {
        val fromRoutes = uiState.openedRoutes
            .filter { it.originCode == hub.code || it.destCode == hub.code }
            .map { if (it.originCode == hub.code) it.destCode else it.originCode }
        (fromRoutes + uiState.unlockedHubCodes.filter { it != hub.code }).distinct()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .gameCockpitBackground(accent),
    ) {
        // Atmospheric Terminal Banner Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp),
        ) {
            MeridianAsyncImage(
                modelRes = R.drawable.img_terminal_hub_1798665311660,
                contentDescription = hub.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x88050B16),
                            0.55f to Color(0xBA060E1D),
                            1.0f to ObsidianCanvas,
                        ),
                    ),
            )
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .testTag("hub_detail_back"),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC0B1322))
                        .border(1.dp, ShowroomHairlineStrong, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkWhite, modifier = Modifier.size(18.dp))
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${hub.country.uppercase(Locale.US)} • ${hub.terminalTier.uppercase(Locale.US)} • TIER $tier/${hub.maxLevel}",
                        style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 0.7.sp),
                    )
                    Text(
                        text = "${hub.name} (${hub.code})",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = InkWhite,
                    )
                }
                Text(
                    text = "DEM ${WorldCatalog.effectiveDemand(hub, tier)}/100",
                    style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SignalEmerald.copy(alpha = 0.16f))
                        .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        HqCapsuleTabBar(
            labels = HubWorkspaceTab.entries.map { it.label },
            selectedIndex = tab.ordinal,
            accent = accent,
            onSelect = { idx -> tab = HubWorkspaceTab.entries[idx] },
        )
        HorizontalDivider(color = accent.copy(alpha = 0.28f))

        AnimatedContent(
            targetState = tab,
            transitionSpec = directionalSlideTransform(orderOf = { it.ordinal }, durationMs = 200),
            label = "hub_workspace_tab_body",
            modifier = Modifier.weight(1f),
        ) { activeTab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (activeTab) {
                    HubWorkspaceTab.OVERVIEW -> {
                        // Traffic & Handling KPIs
                        HqGlassCard(accent = accent.copy(alpha = 0.4f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                MiniHqMetric("PARKED", "${stationedUnits.size}", InkWhite)
                                MiniHqMetric("INBOUND", "${inboundUnits.size}", accent)
                                MiniHqMetric("OUTBOUND", "${outboundUnits.size}", HighwayAmber)
                                MiniHqMetric("HANDLING", "$${WorldCatalog.effectiveHandlingFee(hub, tier).toInt()}", SignalEmerald)
                            }
                        }

                        // Live Weather Conditions Card
                        HqGlassCard(accent = if (wx.condition.isHazardous) HighwayAmber.copy(alpha = 0.55f) else accent.copy(alpha = 0.35f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background((if (wx.condition.isHazardous) HighwayAmber else accent).copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Cloud,
                                        contentDescription = null,
                                        tint = if (wx.condition.isHazardous) HighwayAmber else accent,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Live Terminal Weather",
                                        fontFamily = SpaceGroteskFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = InkWhite,
                                    )
                                    Text(
                                        text = "${wx.condition.label} • ${wx.temperatureC}°C • Wind ${wx.windKmh} km/h • Vis ${String.format(Locale.US, "%.1f", wx.visibilityKm)} km",
                                        style = MonoSmall.copy(
                                            color = if (wx.condition.isHazardous) HighwayAmber else InkSecondary,
                                            fontSize = 9.2.sp,
                                        ),
                                    )
                                }
                            }
                        }

                        // Terminal Level & Upgrade Card
                        HqGlassCard(accent = if (tier < hub.maxLevel) SignalEmerald.copy(alpha = 0.45f) else HighwayAmber.copy(alpha = 0.45f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = "Terminal Infrastructure",
                                            fontFamily = SpaceGroteskFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.5.sp,
                                            color = InkWhite,
                                        )
                                        Text(
                                            text = if (tier >= hub.maxLevel) "Maximum Terminal Tier Reached"
                                            else "Next Tier boosts Demand +6%, cuts Congestion -2% & Handling -6%",
                                            style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                                        )
                                    }
                                }
                                HqMeterBar(
                                    fraction = (tier.toFloat() / hub.maxLevel.coerceAtLeast(1)),
                                    color = if (tier >= hub.maxLevel) HighwayAmber else SignalEmerald,
                                )
                                GameActionButton(
                                    text = if (tier >= hub.maxLevel) "Max Terminal Level ($tier/${hub.maxLevel})" else "Upgrade To Level ${tier + 1}",
                                    sublabel = if (tier >= hub.maxLevel) null else "$${formatCompact(upgradeCost)} • +5 Gold",
                                    icon = Icons.Rounded.Upgrade,
                                    accent = if (tier >= hub.maxLevel) HighwayAmber else SignalEmerald,
                                    contentColor = InkDark,
                                    enabled = tier < hub.maxLevel && uiState.cash >= upgradeCost,
                                    testTagName = "upgrade_terminal_btn_${hub.code}",
                                    onClick = { pendingSpend = PendingTerminalSpend.UpgradeHub(hub, tier, upgradeCost) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        // EV Megawatt Charging Station Card
                        HqGlassCard(accent = if (hasCharger) SignalEmerald.copy(alpha = 0.5f) else accent.copy(alpha = 0.35f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = if (hasCharger) SignalEmerald else accent, modifier = Modifier.size(20.dp))
                                        Text("Megawatt EV Charging Bay", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkWhite)
                                    }
                                    if (hasCharger) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SignalEmerald, modifier = Modifier.size(15.dp))
                                            Text("ONLINE", style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp))
                                        }
                                    }
                                }
                                Text(
                                    text = when {
                                        hasCharger -> "High-voltage megawatt chargers active for Tesla Semi, Freightliner eCascadia, and Euro EV tractors."
                                        chargerUnlocked -> "Ready for construction to fast-charge electric heavy trucks."
                                        else -> "Requires Company Level $reqCompanyLv (now ${uiState.reputationLevel}) & Hub Tier $reqHubLv (now $tier)."
                                    },
                                    style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                                )
                                if (!hasCharger) {
                                    GameActionButton(
                                        text = if (chargerUnlocked) "Build EV Charging Station" else "Locked (Co Lv $reqCompanyLv • Hub Lv $reqHubLv)",
                                        sublabel = if (chargerUnlocked) "$${formatCompact(chargerCost)}" else null,
                                        icon = Icons.Rounded.Bolt,
                                        accent = accent,
                                        enabled = chargerUnlocked && uiState.cash >= chargerCost,
                                        onClick = { pendingSpend = PendingTerminalSpend.BuildCharger(hub, chargerCost) },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }

                    HubWorkspaceTab.STORAGE -> {
                        HubFuelStorageTankBayCanvas(
                            hubCode = hub.code,
                            tierLabel = "TIER $tier BULK FUEL TANK",
                            fuelStoredLiters = fuelStored,
                            fuelCapacityLiters = fuelCap,
                            dieselPricePerLiter = cityDieselPrice,
                        )
                        HqGlassCard(accent = HighwayAmber.copy(alpha = 0.45f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text("${hub.name} Diesel Supply", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = InkWhite)
                                        Text("Bulk discounts: -5% (5kL) • -9% (15kL) • -12% (25kL+)", style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp))
                                    }
                                    Text(
                                        text = "$${String.format(Locale.US, "%.2f", cityDieselPrice)}/L",
                                        style = MonoMedium.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 14.sp),
                                    )
                                }
                                if (pendingForHub.isNotEmpty()) {
                                    val firstEta = ((pendingForHub.minOf { it.arrivalEpochMs } - System.currentTimeMillis()) / 1000L).coerceAtLeast(1L)
                                    HqLedgerRow("Tanker En Route", "+${pendingLiters.toInt()}L arriving in ~${firstEta}s", accent, highlighted = true)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GameSteelButton(
                                        text = "+5,000 L (-$buy5kDiscount%)",
                                        sublabel = "$${formatCompact(buy5kCost)}",
                                        accent = HighwayAmber,
                                        enabled = availSpace > 10.0 && uiState.cash >= buy5kCost.coerceAtMost(availSpace * cityDieselPrice),
                                        onClick = { pendingSpend = PendingTerminalSpend.BuyFuel(hub, 5_000.0, buy5kCost, buy5kDiscount) },
                                        modifier = Modifier.weight(1f),
                                    )
                                    GameActionButton(
                                        text = "Fill Tank (-$fillDiscount%)",
                                        sublabel = if (availSpace > 10.0) "$${formatCompact(fillCost)}" else "FULL",
                                        accent = SignalEmerald,
                                        enabled = availSpace > 10.0 && uiState.cash >= fillCost,
                                        onClick = { pendingSpend = PendingTerminalSpend.BuyFuel(hub, availSpace, fillCost, fillDiscount) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                        HqGlassCard(accent = ShowroomHairlineStrong) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.Warehouse, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                                Column {
                                    Text("Cargo Warehouse & Parts Reserve", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = InkWhite)
                                    Text("Bay capacity scales with Terminal Tier ($tier/${hub.maxLevel}).", style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp))
                                }
                            }
                        }
                    }

                    HubWorkspaceTab.VEHICLES -> {
                        GameSectionStrip(title = "Vehicles Parked at ${hub.code}", accent = accent, trailing = "${stationedUnits.size} IDLE")
                        if (stationedUnits.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.LocalShipping,
                                title = "Bay Clear",
                                body = "No idle vehicles parked at ${hub.code}. En-route trucks appear once they arrive.",
                                accent = accent,
                            )
                        } else {
                            val tplMap = remember { WorldCatalog.templates.associateBy { it.modelId } }
                            stationedUnits.forEach { unit ->
                                val tpl = tplMap[unit.templateId]
                                val liveryColor = resolveLiveryAccent(unit.liveryIndex, accent)
                                HqGlassCard(
                                    accent = accent.copy(alpha = 0.35f),
                                    onClick = { onOpenUnitDetails(unit.id) },
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        ManufacturerLogoBadge(manufacturerId = tpl?.manufacturerId, size = 30.dp, ringColor = liveryColor)
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text("${unit.callsign} • ${unit.modelName}", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkWhite)
                                            Text(
                                                text = "PLATE ${unit.displayPlate} • COND ${unit.conditionPct.toInt()}% • FUEL ${unit.fuelPct.toInt()}%",
                                                style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                                            )
                                        }
                                        Text("INSPECT →", style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 9.sp))
                                    }
                                }
                            }
                        }
                    }

                    HubWorkspaceTab.DRIVERS -> {
                        GameSectionStrip(title = "Driver & Crew Roster", accent = SignalEmerald, trailing = "${stationedUnits.size} AT HUB")
                        if (stationedUnits.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.Person,
                                title = "No Crew Stationed Here",
                                body = "Drivers rest and reset HOS hours when parked at ${hub.code}.",
                                accent = SignalEmerald,
                            )
                        } else {
                            stationedUnits.forEach { unit ->
                                val hosRem = DotAndRoadsideSystem.remainingHosHours(unit)
                                val hosFraction = (hosRem / 11.0).toFloat().coerceIn(0f, 1f)
                                val hosColor = if (hosRem < 2.5) CriticalCoral else SignalEmerald
                                HqGlassCard(accent = hosColor.copy(alpha = 0.35f)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Column {
                                                Text(unit.driverName.ifBlank { "${unit.callsign} Crew" }, fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkWhite)
                                                Text("${unit.callsign} • Fatigue ${unit.driverFatiguePct.toInt()}%", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp))
                                            }
                                            Text("HOS ${String.format(Locale.US, "%.1f", hosRem)}h / 11h", style = MonoSmall.copy(color = hosColor, fontWeight = FontWeight.Bold, fontSize = 10.sp))
                                        }
                                        HqMeterBar(fraction = hosFraction, color = hosColor)
                                    }
                                }
                            }
                        }
                    }

                    HubWorkspaceTab.WORKSHOP -> {
                        GameSectionStrip(title = "Terminal Service Bays", accent = HighwayAmber, trailing = "${stationedUnits.size} PARKED")
                        if (stationedUnits.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.Build,
                                title = "Service Bays Empty",
                                body = "Park a truck at ${hub.code} to inspect condition and schedule repairs.",
                                accent = HighwayAmber,
                            )
                        } else {
                            stationedUnits.forEach { unit ->
                                val needsWork = unit.conditionPct < 80.0 || unit.status == UnitStatus.BROKEN_DOWN
                                val condColor = if (unit.conditionPct >= 75.0) SignalEmerald else if (unit.conditionPct >= 45.0) HighwayAmber else CriticalCoral
                                HqGlassCard(
                                    accent = condColor.copy(alpha = 0.45f),
                                    onClick = { onOpenUnitDetails(unit.id) },
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text("${unit.callsign} • ${unit.modelName}", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkWhite)
                                                Text("ODO ${formatCompact(unit.odometerKm)} km • Wear ${String.format(Locale.US, "%.1f", unit.wearPct)}%", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp))
                                            }
                                            Text(
                                                text = if (needsWork) "SERVICE →" else "HEALTHY",
                                                style = MonoSmall.copy(color = condColor, fontWeight = FontWeight.ExtraBold, fontSize = 9.5.sp),
                                            )
                                        }
                                        HqMeterBar(fraction = (unit.conditionPct / 100.0).toFloat(), color = condColor)
                                    }
                                }
                            }
                        }
                    }

                    HubWorkspaceTab.TERMINALS -> {
                        GameSectionStrip(title = "Linked Corridors & Hubs", accent = accent, trailing = "${connectedHubCodes.size} LINKS")
                        if (connectedHubCodes.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.AltRoute,
                                title = "No Connected Terminals",
                                body = "Open new corridors or unlock neighboring hubs to build your freight network.",
                                accent = accent,
                            )
                        } else {
                            connectedHubCodes.forEach { code ->
                                val target = WorldCatalog.hubsByCode[code] ?: return@forEach
                                val dist = WorldCatalog.distanceKm(hub.code, target.code).toInt()
                                HqGlassCard(accent = accent.copy(alpha = 0.35f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(accent.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Rounded.AltRoute, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                            }
                                            Column {
                                                Text("${hub.code} ↔ ${target.code}", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkWhite)
                                                Text("${target.name}, ${target.country} • $dist km", style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp))
                                            }
                                        }
                                        Text("LINKED", style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.sp))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    pendingSpend?.let { action ->
        when (action) {
            is PendingTerminalSpend.UpgradeHub -> ConfirmSpendDialog(
                title = "Upgrade ${action.hub.name}",
                subtitle = "Terminal Tier ${action.currentTier} → ${action.currentTier + 1}",
                confirmLabel = "Upgrade Tier ${action.currentTier + 1}",
                accent = SignalEmerald,
                icon = Icons.Rounded.Upgrade,
                cashDelta = -action.cost,
                currentCash = uiState.cash,
                goldDelta = 5,
                currentGold = uiState.gold,
                details = listOf(
                    SpendDetailLine("Demand Boost", "+6% Terminal Freight", SignalEmerald),
                    SpendDetailLine("Congestion & Fee", "-2% Delay • -6% Fee", accent),
                    SpendDetailLine("Bonus", "+5 Gold & +120 XP", HighwayAmber),
                ),
                onConfirm = {
                    pendingSpend = null
                    onUpgradeHub(action.hub)
                },
                onDismiss = { pendingSpend = null },
                confirmTestTag = "confirm_terminal_upgrade_yes",
            )

            is PendingTerminalSpend.BuildCharger -> ConfirmSpendDialog(
                title = "Build EV Charging Bay",
                subtitle = "${action.hub.name} (${action.hub.code})",
                confirmLabel = "Construct Bay",
                accent = accent,
                icon = Icons.Rounded.Bolt,
                cashDelta = -action.cost,
                currentCash = uiState.cash,
                details = listOf(
                    SpendDetailLine("Facility", "Megawatt DC Fast-Charge", accent),
                    SpendDetailLine("Reward", "+250 Corporate XP", SignalEmerald),
                ),
                onConfirm = {
                    pendingSpend = null
                    onBuildChargingStation(action.hub)
                },
                onDismiss = { pendingSpend = null },
                confirmTestTag = "confirm_build_ev_yes",
            )

            is PendingTerminalSpend.BuyFuel -> ConfirmSpendDialog(
                title = "Order Bulk Fuel Tanker",
                subtitle = "${action.hub.name} (${action.hub.code}) • +${action.liters.toInt()} L",
                confirmLabel = "Order Fuel",
                accent = HighwayAmber,
                icon = Icons.Rounded.LocalGasStation,
                cashDelta = -action.cost,
                currentCash = uiState.cash,
                details = listOf(
                    SpendDetailLine("Bulk Discount", "-${action.discountPct}% Applied", SignalEmerald),
                    SpendDetailLine("Delivery Window", "25–85s In-Transit Tanker", accent),
                ),
                onConfirm = {
                    pendingSpend = null
                    onBuyHubFuel(action.hub, action.liters)
                },
                onDismiss = { pendingSpend = null },
                confirmTestTag = "confirm_buy_hub_fuel_yes",
            )
        }
    }
}
