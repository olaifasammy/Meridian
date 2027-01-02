package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.DotAndRoadsideSystem
import com.example.game.DotStatus
import com.example.game.DynamicWeatherSystem
import com.example.game.Hub
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.HubFuelStorageTankBayCanvas
import com.example.ui.components.SparklineChart
import com.example.ui.components.gameCockpitBackground
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

private enum class HqFinanceSubView {
    CARDS,
    SPREADSHEET,
    CASHFLOW,
    BANKS,
}

@Composable
private fun HqSubHeader(
    title: String,
    subtitle: String,
    accent: Color,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF060B14))
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = InkWhite,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InkWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MonoSmall.copy(color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold),
            )
        }
    }
    HorizontalDivider(color = accent.copy(alpha = 0.25f))
}

/**
 * Manages ONLY owned hubs & terminals (separate from the Hub Purchase page).
 * Tapping any owned hub opens its dedicated FULL-PAGE Terminal Operations workspace.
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
    val accent = uiState.activeDivision.accent
    var activeHubCode by remember { mutableStateOf<String?>(null) }
    val selectedHub = activeHubCode?.let { WorldCatalog.hubsByCode[it] }

    AnimatedContent(targetState = selectedHub, label = "owned_hub_detail") { hubDetail ->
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .gameCockpitBackground(accent)
                    .verticalScroll(rememberScrollState()),
            ) {
                HqSubHeader(
                    title = "Terminals & Hubs",
                    subtitle = "${ownedHubs.size} OWNED FACILITIES • TAP A HUB TO MANAGE",
                    accent = accent,
                    onBack = onBack,
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .clickable { onOpenBuyHubs() },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                "Unlock & Buy More Hubs",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = InkWhite,
                            )
                            Text(
                                "Expand network to new cities & global terminals",
                                style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                            )
                        }
                        Text(
                            "OPEN →",
                            style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (ownedHubs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No owned hubs yet. Tap Unlock & Buy More Hubs above to expand your terminal network.",
                            color = InkSecondary,
                            fontSize = 13.sp,
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ownedHubs.forEach { hub ->
                            val tier = uiState.hubLevelOf(hub.code)
                            val stationedCount = uiState.fleet.count {
                                it.currentHubCode == hub.code &&
                                    it.assignment == null &&
                                    it.status != UnitStatus.EN_ROUTE &&
                                    it.status != UnitStatus.DELAYED
                            }
                            val fuelStored = uiState.hubFuelStoredOf(hub.code)
                            val fuelCap = uiState.hubFuelCapacityOf(hub.code)
                            val fuelPct = ((fuelStored / fuelCap.coerceAtLeast(1.0)) * 100.0).toInt().coerceIn(0, 100)
                            val hasCharger = uiState.hasChargingStation(hub.code)
                            val wx = DynamicWeatherSystem.weatherForHub(hub, uiState.gameDay, uiState.gameHourFloat, uiState.storms)

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xCC0A1322),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeHubCode = hub.code },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Hub, null, tint = accent, modifier = Modifier.size(22.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "${hub.name} (${hub.code})",
                                            fontFamily = SpaceGroteskFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = InkWhite,
                                        )
                                        Text(
                                            text = "LV.$tier • $stationedCount Parked • Fuel $fuelPct% • ${if (hasCharger) "EV Online" else "No EV"}",
                                            style = MonoSmall.copy(color = InkSecondary, fontSize = 8.5.sp),
                                        )
                                        Text(
                                            text = "${wx.condition.label} ${wx.temperatureC}°C • ${wx.windKmh} km/h",
                                            style = MonoSmall.copy(
                                                color = if (wx.condition.isHazardous) HighwayAmber else InkMuted,
                                                fontSize = 8.sp,
                                            ),
                                        )
                                    }
                                    Text(
                                        text = "MANAGE →",
                                        style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

private enum class HubWorkspaceTab(val label: String) {
    OVERVIEW("OVERVIEW"),
    VEHICLES("PARKED"),
    DRIVERS("DRIVERS"),
    STORAGE("STORAGE"),
    WORKSHOP("WORKSHOP"),
    TERMINALS("ROUTES"),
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
    val accent = uiState.activeDivision.accent
    var tab by remember { mutableStateOf(HubWorkspaceTab.OVERVIEW) }

    val tier = uiState.hubLevelOf(hub.code)
    val upgradeCost = (hub.unlockCost * (0.65 * tier)).coerceAtLeast(15_000.0)
    // En-route trucks are NEVER stationed at any hub until they arrive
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
    val fuelRatio = (fuelStored / fuelCap.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    val cityDieselPrice = com.example.game.dynamicCityFuelPrice(hub, uiState.gameDay, uiState.dieselPrice)
    val pendingForHub = uiState.pendingFuelOrders.filter { it.hubCode == hub.code }
    val pendingLiters = pendingForHub.sumOf { it.liters }
    val availSpace = (fuelCap - fuelStored - pendingLiters).coerceAtLeast(0.0)
    val buy5kDiscount = com.example.game.fuelBulkDiscountPct(5_000.0)
    val buy5kCost = 5_000.0 * cityDieselPrice * (1.0 - buy5kDiscount / 100.0)
    val fillDiscount = com.example.game.fuelBulkDiscountPct(availSpace)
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
            .gameCockpitBackground(accent)
            .verticalScroll(rememberScrollState()),
    ) {
        HqSubHeader(
            title = "${hub.name} (${hub.code})",
            subtitle = "${hub.country} • TIER $tier TERMINAL • CO LV ${uiState.reputationLevel}",
            accent = accent,
            onBack = onBack,
        )

        // Full-page sub-section navigation tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF070E1A))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            HubWorkspaceTab.entries.forEach { t ->
                val selected = tab == t
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) accent else Color(0xFF0F1B2D))
                        .clickable { tab = t }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = t.label,
                        style = MonoSmall.copy(
                            color = if (selected) InkDark else InkSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 7.5.sp,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (tab) {
                HubWorkspaceTab.OVERVIEW -> {
                    // Live Weather Panel
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xCC0A1322),
                        border = BorderStroke(1.dp, if (wx.condition.isHazardous) HighwayAmber.copy(alpha = 0.45f) else MaritimeCyan.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Icon(Icons.Rounded.Cloud, null, tint = if (wx.condition.isHazardous) HighwayAmber else MaritimeCyan, modifier = Modifier.size(22.dp))
                            Column {
                                Text("LIVE TERMINAL WEATHER", style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp))
                                Text(
                                    text = "${wx.condition.label} • ${wx.temperatureC}°C • Wind ${wx.windKmh} km/h • Vis ${String.format(Locale.US, "%.1f", wx.visibilityKm)} km",
                                    style = MonoSmall.copy(color = if (wx.condition.isHazardous) HighwayAmber else InkWhite, fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }

                    // Key KPIs
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xCC0A1322),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            MiniHqMetric("PARKED", "${stationedUnits.size}", InkWhite)
                            MiniHqMetric("INBOUND", "${inboundUnits.size}", MaritimeCyan)
                            MiniHqMetric("OUTBOUND", "${outboundUnits.size}", HighwayAmber)
                            MiniHqMetric("HANDLING", "$${formatCompact(hub.handlingFee)}", SignalEmerald)
                        }
                    }

                    // EV Charging Station upgrade
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xCC0A1322),
                        border = BorderStroke(1.dp, if (hasCharger) SignalEmerald.copy(alpha = 0.45f) else MaritimeCyan.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("EV CHARGING STATION", style = MonoSmall.copy(color = if (hasCharger) SignalEmerald else MaritimeCyan, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                                Text(
                                    text = when {
                                        hasCharger -> "ONLINE • Megawatt fast-charge bays active"
                                        chargerUnlocked -> "Ready to construct • $${formatCompact(chargerCost)}"
                                        else -> "Locked: Requires Co. Lv $reqCompanyLv & Hub Lv $reqHubLv"
                                    },
                                    style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                                )
                            }
                            if (hasCharger) {
                                Text("BUILT", style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 10.sp))
                            } else {
                                Button(
                                    onClick = { onBuildChargingStation(hub) },
                                    enabled = chargerUnlocked && uiState.cash >= chargerCost,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaritimeCyan, contentColor = InkDark, disabledContainerColor = Color(0xFF1A2536), disabledContentColor = InkMuted),
                                    shape = RoundedCornerShape(8.dp),
                                ) { Text("BUILD", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }

                    Button(
                        onClick = { onUpgradeHub(hub) },
                        enabled = uiState.cash >= upgradeCost && tier < 5,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = InkDark, disabledContainerColor = Color(0xFF1A2536), disabledContentColor = InkMuted),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (tier >= 5) "MAX TERMINAL LEVEL" else "UPGRADE TERMINAL TO LV.${tier + 1} • $${formatCompact(upgradeCost)}",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                        )
                    }
                }

                HubWorkspaceTab.VEHICLES -> {
                    Text(
                        text = "VEHICLES PARKED AT ${hub.code} (${stationedUnits.size})",
                        style = MonoSmall.copy(color = InkMuted, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    )
                    if (stationedUnits.isEmpty()) {
                        Text(
                            text = "No vehicles currently stationed here. En-route units are not parked at any hub until arrival.",
                            color = InkSecondary,
                            fontSize = 12.sp,
                        )
                    } else {
                        stationedUnits.forEach { unit ->
                            val stState = unit.effectiveOperationalState
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xCC0A1322),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenUnitDetails(unit.id) },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${unit.callsign} • ${unit.modelName}", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkWhite)
                                        Text("PLATE ${unit.displayPlate} • COND ${unit.conditionPct.toInt()}% • FUEL ${unit.fuelPct.toInt()}%", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp))
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(stState.shortLabel, style = MonoSmall.copy(color = if (unit.status == UnitStatus.BROKEN_DOWN) CriticalCoral else SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.sp))
                                        Text("DETAILS →", style = MonoSmall.copy(color = accent, fontSize = 8.5.sp))
                                    }
                                }
                            }
                        }
                    }
                }

                HubWorkspaceTab.DRIVERS -> {
                    Text("DRIVER & CREW ROSTER (${stationedUnits.size} AT HUB)", style = MonoSmall.copy(color = InkMuted, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                    if (stationedUnits.isEmpty()) {
                        Text("No drivers currently resting or stationed at ${hub.code}.", color = InkSecondary, fontSize = 12.sp)
                    } else {
                        stationedUnits.forEach { unit ->
                            val hosRem = DotAndRoadsideSystem.remainingHosHours(unit)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xCC0A1322),
                                border = BorderStroke(1.dp, InkMuted.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(unit.driverName.ifBlank { "${unit.callsign} Crew" }, fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = InkWhite)
                                        Text("Assigned: ${unit.callsign} • Fatigue ${unit.driverFatiguePct.toInt()}%", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp))
                                    }
                                    Text(
                                        text = "HOS ${String.format(Locale.US, "%.1f", hosRem)}h",
                                        style = MonoSmall.copy(color = if (hosRem < 2.5) CriticalCoral else SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    )
                                }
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
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xCC0A1322),
                        border = BorderStroke(1.dp, HighwayAmber.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "${hub.name.uppercase(Locale.US)} FUEL MARKET",
                                    style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                                )
                                Text(
                                    "$${String.format(Locale.US, "%.2f", cityDieselPrice)}/L",
                                    style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                )
                            }
                            Text(
                                "Dynamic local diesel rate • Bulk discounts: 5% (5kL) • 9% (15kL) • 12% (25kL+). Tanker delivery takes 25–85s.",
                                style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                            )
                            if (pendingForHub.isNotEmpty()) {
                                val firstEta = ((pendingForHub.minOf { it.arrivalEpochMs } - System.currentTimeMillis()) / 1000L).coerceAtLeast(1L)
                                Text(
                                    "EN ROUTE: +${pendingLiters.toInt()}L tanker arriving in ~${firstEta}s",
                                    style = MonoSmall.copy(color = MaritimeCyan, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onBuyHubFuel(hub, 5_000.0) },
                                    enabled = availSpace > 10.0 && uiState.cash >= buy5kCost.coerceAtMost(availSpace * cityDieselPrice),
                                    colors = ButtonDefaults.buttonColors(containerColor = HighwayAmber.copy(alpha = 0.25f), contentColor = HighwayAmber),
                                    modifier = Modifier.weight(1f),
                                ) { Text("+5kL (-$buy5kDiscount%) • $${formatCompact(buy5kCost)}", fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                                Button(
                                    onClick = { onBuyHubFuel(hub, availSpace) },
                                    enabled = availSpace > 10.0 && uiState.cash >= fillCost,
                                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald.copy(alpha = 0.22f), contentColor = SignalEmerald),
                                    modifier = Modifier.weight(1f),
                                ) { Text("FILL (-$fillDiscount%) • $${formatCompact(fillCost)}", fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xCC0A1322),
                        border = BorderStroke(1.dp, InkMuted.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("CARGO WAREHOUSE & SPARE PARTS BAY", style = MonoSmall.copy(color = MaritimeCyan, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                            Text("Capacity scales with Terminal Tier ($tier/5). Ready for future pallet & container inventory.", style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp))
                        }
                    }
                }

                HubWorkspaceTab.WORKSHOP -> {
                    Text("HUB MECHANICS WORKSHOP (${stationedUnits.size} VEHICLES)", style = MonoSmall.copy(color = InkMuted, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                    if (stationedUnits.isEmpty()) {
                        Text("Park a vehicle at ${hub.code} to inspect or service it in this workshop.", color = InkSecondary, fontSize = 12.sp)
                    } else {
                        stationedUnits.forEach { unit ->
                            val needsWork = unit.conditionPct < 80.0 || unit.status == UnitStatus.BROKEN_DOWN
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xCC0A1322),
                                border = BorderStroke(1.dp, if (needsWork) HighwayAmber.copy(alpha = 0.5f) else SignalEmerald.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenUnitDetails(unit.id) },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text("${unit.callsign} • ${unit.modelName}", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = InkWhite)
                                        Text("Condition ${unit.conditionPct.toInt()}% • ODO ${formatCompact(unit.odometerKm)} km", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp))
                                    }
                                    Text(
                                        text = if (needsWork) "SERVICE →" else "HEALTHY",
                                        style = MonoSmall.copy(color = if (needsWork) HighwayAmber else SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                    )
                                }
                            }
                        }
                    }
                }

                HubWorkspaceTab.TERMINALS -> {
                    Text("CONNECTED TERMINALS & ROUTES (${connectedHubCodes.size})", style = MonoSmall.copy(color = InkMuted, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                    if (connectedHubCodes.isEmpty()) {
                        Text("No connected terminals yet. Open routes or unlock more hubs.", color = InkSecondary, fontSize = 12.sp)
                    } else {
                        connectedHubCodes.forEach { code ->
                            val target = WorldCatalog.hubsByCode[code] ?: return@forEach
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xCC0A1322),
                                border = BorderStroke(1.dp, MaritimeCyan.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text("${hub.code} ↔ ${target.code}", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = InkWhite)
                                        Text("${target.name}, ${target.country}", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp))
                                    }
                                    Text("LINKED", style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.sp))
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

/**
 * HQ Finance portal comprising card links for Spreadsheet, Cashflow, and Banks.
 */
@Composable
fun HqFinanceHubScreen(
    uiState: MeridianUiState,
    onTakeLoan: (Double) -> Unit,
    onRepayLoan: (Double) -> Unit,
    onRequestReset: () -> Unit = {},
    onBack: () -> Unit,
) {
    var subView by remember { mutableStateOf(HqFinanceSubView.CARDS) }
    val accent = SignalEmerald

    AnimatedContent(targetState = subView, label = "hq_finance_sub") { current ->
        when (current) {
            HqFinanceSubView.CARDS -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .gameCockpitBackground(accent)
                    .verticalScroll(rememberScrollState()),
            ) {
                HqSubHeader(
                    title = "HQ Finance",
                    subtitle = "CASH $${formatCompact(uiState.cash)} • DEBT $${formatCompact(uiState.loanDebt)}",
                    accent = accent,
                    onBack = onBack,
                )
                Spacer(Modifier.height(14.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FinancePortalCard(
                        title = "Spreadsheet",
                        subtitle = "Division P&L ledger, fleet book value, revenue vs upkeep matrix.",
                        icon = Icons.Rounded.TableChart,
                        accent = MaritimeCyan,
                        valueText = "REV $${formatCompact(uiState.totalRevenue)}",
                        onClick = { subView = HqFinanceSubView.SPREADSHEET },
                    )
                    FinancePortalCard(
                        title = "Cashflow",
                        subtitle = "Live cash balance, fuel & lease burn, daily net operating margin.",
                        icon = Icons.Rounded.Payments,
                        accent = SignalEmerald,
                        valueText = "$${formatCompact(uiState.cash)}",
                        onClick = { subView = HqFinanceSubView.CASHFLOW },
                    )
                    FinancePortalCard(
                        title = "Banks",
                        subtitle = "Corporate credit facilities, draw working capital, repay debt.",
                        icon = Icons.Rounded.AccountBalance,
                        accent = HighwayAmber,
                        valueText = if (uiState.loanDebt > 0) "DEBT $${formatCompact(uiState.loanDebt)}" else "DEBT FREE",
                        onClick = { subView = HqFinanceSubView.BANKS },
                    )
                    Spacer(Modifier.height(4.dp))
                    GameSteelButton(
                        text = "RESET CAREER",
                        icon = Icons.Rounded.RestartAlt,
                        accent = CriticalCoral,
                        testTagName = "reset_career_button",
                        onClick = onRequestReset,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(28.dp))
            }

            HqFinanceSubView.SPREADSHEET -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .gameCockpitBackground(MaritimeCyan)
                    .verticalScroll(rememberScrollState()),
            ) {
                HqSubHeader("Spreadsheet", "P&L LEDGER BY DIVISION", MaritimeCyan) { subView = HqFinanceSubView.CARDS }
                Spacer(Modifier.height(12.dp))
                Column(modifier = Modifier.padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SpreadsheetRow("METRIC", "VALUE", MaritimeCyan, isHeader = true)
                    SpreadsheetRow("Total Revenue", "$${formatCompact(uiState.totalRevenue)}", SignalEmerald)
                    SpreadsheetRow("Fleet Book Value", "$${formatCompact(uiState.fleetBookValue)}", InkWhite)
                    SpreadsheetRow("Active Fleet Units", "${uiState.fleet.size}", InkWhite)
                    SpreadsheetRow("Owned Hubs", "${uiState.unlockedHubCodes.size}", InkWhite)
                    SpreadsheetRow("Total Deliveries", "${uiState.totalDeliveries}", InkWhite)
                    SpreadsheetRow("On-Time Rate", "${if (uiState.totalDeliveries > 0) (uiState.onTimeDeliveries * 100 / uiState.totalDeliveries) else 100}%", SignalEmerald)
                    SpreadsheetRow("Road Division Profit", "$${formatCompact(uiState.fleet.filter { it.mode == TransportMode.ROAD }.sumOf { it.lifetimeProfit })}", HighwayAmber)
                    SpreadsheetRow("Sea Division Profit", "$${formatCompact(uiState.fleet.filter { it.mode == TransportMode.SEA }.sumOf { it.lifetimeProfit })}", MaritimeCyan)
                    SpreadsheetRow("Air Division Profit", "$${formatCompact(uiState.fleet.filter { it.mode == TransportMode.AIR }.sumOf { it.lifetimeProfit })}", Color(0xFFB388FF))
                    SpreadsheetRow("CO₂ Footprint", "${String.format(Locale.US, "%.1f", uiState.totalCo2Tons)} t", InkSecondary)
                }
                Spacer(Modifier.height(28.dp))
            }

            HqFinanceSubView.CASHFLOW -> {
                val avgProfit = uiState.fleet.sumOf { it.lifetimeProfit }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .gameCockpitBackground(SignalEmerald)
                        .verticalScroll(rememberScrollState()),
                ) {
                    HqSubHeader("Cashflow", "LIQUIDITY & BURN RATE", SignalEmerald) { subView = HqFinanceSubView.CARDS }
                    Spacer(Modifier.height(12.dp))
                    Column(modifier = Modifier.padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xCC0A1322),
                            border = BorderStroke(1.dp, SignalEmerald.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("AVAILABLE LIQUIDITY", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp))
                                Text("$${formatCompact(uiState.cash)}", style = MonoLarge.copy(color = SignalEmerald, fontSize = 26.sp, fontWeight = FontWeight.Bold))
                                Text("Lifetime Fleet Profit: $${formatCompact(avgProfit)}", style = MonoSmall.copy(color = InkSecondary, fontSize = 10.sp))
                                if (uiState.netWorthHistory.size >= 2) {
                                    Spacer(Modifier.height(4.dp))
                                    SparklineChart(
                                        points = uiState.netWorthHistory,
                                        lineColor = SignalEmerald,
                                        height = 46.dp,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                        SpreadsheetRow("Diesel Index", String.format(Locale.US, "$%.2f / L", uiState.dieselPrice), HighwayAmber)
                        SpreadsheetRow("Jet-A1 Index", String.format(Locale.US, "$%.2f / L", uiState.jetFuelPrice), MaritimeCyan)
                        SpreadsheetRow("Net Operating Profit", "$${formatCompact(uiState.netOperatingProfit)}", if (uiState.netOperatingProfit >= 0) SignalEmerald else CriticalCoral)
                        SpreadsheetRow("Outstanding Debt", "$${formatCompact(uiState.loanDebt)}", if (uiState.loanDebt > 0) CriticalCoral else SignalEmerald)
                    }
                    Spacer(Modifier.height(28.dp))
                }
            }

            HqFinanceSubView.BANKS -> {
                val creditLimit = (uiState.fleet.size * 85_000.0 + uiState.unlockedHubCodes.size * 65_000.0).coerceAtLeast(150_000.0)
                val available = (creditLimit - uiState.loanDebt).coerceAtLeast(0.0)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .gameCockpitBackground(HighwayAmber)
                        .verticalScroll(rememberScrollState()),
                ) {
                    HqSubHeader("Banks", "CORPORATE CREDIT FACILITIES", HighwayAmber) { subView = HqFinanceSubView.CARDS }
                    Spacer(Modifier.height(12.dp))
                    Column(modifier = Modifier.padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xCC0A1322),
                            border = BorderStroke(1.dp, HighwayAmber.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("MERIDIAN COMMERCIAL BANK", style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    MiniHqMetric("CREDIT LIMIT", "$${formatCompact(creditLimit)}", InkWhite)
                                    MiniHqMetric("USED DEBT", "$${formatCompact(uiState.loanDebt)}", CriticalCoral)
                                    MiniHqMetric("AVAILABLE", "$${formatCompact(available)}", SignalEmerald)
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onTakeLoan(50_000.0) },
                                enabled = available >= 50_000.0,
                                colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald, contentColor = InkDark),
                                modifier = Modifier.weight(1f),
                            ) { Text("BORROW $50K", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                            Button(
                                onClick = { onTakeLoan(100_000.0) },
                                enabled = available >= 100_000.0,
                                colors = ButtonDefaults.buttonColors(containerColor = HighwayAmber, contentColor = InkDark),
                                modifier = Modifier.weight(1f),
                            ) { Text("BORROW $100K", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onRepayLoan(50_000.0) },
                                enabled = uiState.loanDebt > 0 && uiState.cash >= 50_000.0,
                                colors = ButtonDefaults.buttonColors(containerColor = MaritimeCyan, contentColor = InkDark),
                                modifier = Modifier.weight(1f),
                            ) { Text("REPAY $50K", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                            Button(
                                onClick = { onRepayLoan(uiState.loanDebt) },
                                enabled = uiState.loanDebt > 0 && uiState.cash >= uiState.loanDebt,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB388FF), contentColor = InkDark),
                                modifier = Modifier.weight(1f),
                            ) { Text("PAY OFF ALL", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                }
            }
        }
    }
}

/**
 * Government Regulatory Authority: operating permits, border customs control,
 * vehicle registrations, and license plate issuance.
 */
@Composable
fun RegulationDepotScreen(
    uiState: MeridianUiState,
    onRegisterVehicle: (String, String?) -> Unit,
    onBuyPermit: (String, String, Double) -> Unit,
    onEnableBorderPreClearance: () -> Unit,
    onBack: () -> Unit,
) {
    val accent = Color(0xFF38BDF8)
    val govRegCount = uiState.fleet.count { it.isGovRegistered }
    val permitCount = uiState.activePermits.size
    var plateDialogUnit by remember { mutableStateOf<com.example.game.FleetUnit?>(null) }
    var plateDraft by remember { mutableStateOf("") }

    data class PermitDef(val id: String, val title: String, val code: String, val detail: String, val fee: Double)
    val permits = listOf(
        PermitDef("INTL_TRANSIT", "Cross-Border Freight Permit", "TIR-INTL", "Authorizes international highway & customs transit", 2_500.0),
        PermitDef("HAZMAT", "HazMat / Tanker Authority", "ADR-HZM", "Required for fuel, chemical & pressurized loads", 3_800.0),
        PermitDef("OVERSIZE", "Heavy & Oversize Load Permit", "OSW-44T", "Allows high-tonnage flatbed & equipment haulage", 3_200.0),
        PermitDef("REEFER_CHAIN", "Cold-Chain Health Certificate", "HACCP-R", "Approves pharma & refrigerated perishable cargo", 1_900.0),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .gameCockpitBackground(accent)
            .verticalScroll(rememberScrollState()),
    ) {
        HqSubHeader(
            title = "Regulatory Authority",
            subtitle = "$govRegCount/${uiState.fleet.size} REGISTERED • $permitCount/${permits.size} PERMITS ACTIVE",
            accent = accent,
            onBack = onBack,
        )
        Spacer(Modifier.height(10.dp))

        // 1. Border Controls & Customs Clearance
        GameSectionStrip(
            title = "Border Controls & Customs",
            accent = HighwayAmber,
            trailing = if (uiState.borderPreClearanceEnabled) "FAST-LANE" else "STANDARD",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xCC0A1322),
                border = BorderStroke(1.dp, (if (uiState.borderPreClearanceEnabled) SignalEmerald else HighwayAmber).copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Customs Fast-Lane Pre-Clearance",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = InkWhite,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (uiState.borderPreClearanceEnabled)
                                "ACTIVE • Automated e-Manifest & priority border crossing enabled fleet-wide"
                            else
                                "Enables automated customs declarations & priority border lanes for all registered units",
                            style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    if (uiState.borderPreClearanceEnabled) {
                        Text(
                            "ACTIVE",
                            style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                        )
                    } else {
                        Button(
                            onClick = onEnableBorderPreClearance,
                            colors = ButtonDefaults.buttonColors(containerColor = HighwayAmber, contentColor = Color(0xFF0A101D)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text("$4,500", fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // 2. Government Operating Permits
        GameSectionStrip(
            title = "Operating Permits & Licenses",
            accent = accent,
            trailing = "$permitCount/${permits.size} ISSUED",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            permits.forEach { p ->
                val isActive = p.id in uiState.activePermits
                val pColor = if (isActive) SignalEmerald else accent
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xCC0A1322),
                    border = BorderStroke(1.dp, pColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${p.title}  •  ${p.code}",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = InkWhite,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = p.detail,
                                style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        if (isActive) {
                            Text(
                                "ISSUED",
                                style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                            )
                        } else {
                            Button(
                                onClick = { onBuyPermit(p.id, p.title, p.fee) },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF061221)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text("$${formatCompact(p.fee)}", fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // 3. Vehicle Registrations & Plate Numbers
        GameSectionStrip(
            title = "Vehicle Registrations & Plates",
            accent = SignalEmerald,
            trailing = "$govRegCount/${uiState.fleet.size} REGISTERED",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            uiState.fleet.forEach { unit ->
                val regColor = if (unit.isGovRegistered) SignalEmerald else HighwayAmber
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xCC0A1322),
                    border = BorderStroke(1.dp, regColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${unit.callsign} • ${unit.modelName}",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = InkWhite,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "PLATE: ${unit.displayPlate} • HUB: ${unit.currentHubCode} • ${if (unit.isGovRegistered) "GOV REGISTERED" else "TEMP PERMIT"}",
                                style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                plateDraft = unit.displayPlate
                                plateDialogUnit = unit
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (unit.isGovRegistered) Color(0xFF16273B) else SignalEmerald,
                                contentColor = if (unit.isGovRegistered) InkWhite else Color(0xFF04140D),
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                if (unit.isGovRegistered) "EDIT PLATE" else "REGISTER $450",
                                fontFamily = JetBrainsMonoFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(28.dp))
    }

    val activeDialogUnit = plateDialogUnit
    if (activeDialogUnit != null) {
        val unit = activeDialogUnit
        val feeLabel = if (unit.isGovRegistered) "$150" else "$450"
        AlertDialog(
            onDismissRequest = { plateDialogUnit = null },
            containerColor = Color(0xFF0E182A),
            title = {
                Text(
                    if (unit.isGovRegistered) "Reissue Plate — ${unit.callsign}" else "Register Vehicle — ${unit.callsign}",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    color = InkWhite,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Assign an official government license plate number for ${unit.modelName}. Filing fee: $feeLabel.",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 9.5.sp),
                    )
                    OutlinedTextField(
                        value = plateDraft,
                        onValueChange = { plateDraft = it.uppercase(Locale.US).take(12) },
                        singleLine = true,
                        label = { Text("License Plate No.", fontFamily = JetBrainsMonoFont, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SignalEmerald,
                            unfocusedBorderColor = Color(0xFF334A66),
                            focusedTextColor = InkWhite,
                            unfocusedTextColor = InkWhite,
                        ),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRegisterVehicle(unit.id, plateDraft)
                        plateDialogUnit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald, contentColor = Color(0xFF04140D)),
                ) {
                    Text("SUBMIT ($feeLabel)", fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { plateDialogUnit = null }) {
                    Text("Cancel", color = InkMuted)
                }
            },
        )
    }
}

@Composable
private fun FinancePortalCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    valueText: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xCC0A1322),
        border = BorderStroke(1.3.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InkWhite,
                )
                Text(
                    text = subtitle,
                    color = InkSecondary,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = valueText,
                style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 10.sp),
            )
        }
    }
}

@Composable
private fun SpreadsheetRow(
    label: String,
    value: String,
    valueColor: Color,
    isHeader: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isHeader) Color(0xFF101C2E) else Color(0xAA08111F))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MonoSmall.copy(
                color = if (isHeader) InkMuted else InkWhite,
                fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.sp,
            ),
        )
        Text(
            text = value,
            style = MonoSmall.copy(
                color = valueColor,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
            ),
        )
    }
}

@Composable
private fun MiniHqMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, style = MonoSmall.copy(color = InkMuted, fontSize = 7.5.sp))
        Text(value, style = MonoMedium.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp))
    }
}
