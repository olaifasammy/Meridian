package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.CargoType
import com.example.game.ContractOffer
import com.example.game.FleetUnit
import com.example.game.MeridianUiState
import com.example.game.MeridianViewModel
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.RouteTrackGraphic
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.gameCockpitBackground
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.DeepOcean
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
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder
import java.util.Locale
import kotlin.math.roundToInt

private enum class DispatchFilter(val label: String) {
    ALL("ALL"),
    CORRIDOR("MY ROUTES"),
    READY("READY NOW"),
    URGENT("URGENT"),
    HIGH_PAY("HIGH PAY"),
}

private enum class DispatchSort(val label: String) {
    NET_PROFIT("NET"),
    RATE_KM("$/KM"),
    DISTANCE("SHORT"),
    EXPIRY("EXPIRES"),
}

/**
 * Full-featured Operations Dispatch Board for Road & Sea divisions.
 * Air scheduling is intentionally hidden until flight-slot scheduling is added.
 */
@Composable
fun ContractsScreen(
    uiState: MeridianUiState,
    onSelectContract: (ContractOffer) -> Unit,
    onRefreshBoard: () -> Unit,
    onGoToMap: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val activeDiv = uiState.activeDivision
    if (activeDiv == TransportMode.AIR) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .gameCockpitBackground(activeDiv.accent)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Rounded.Flight, contentDescription = null, tint = activeDiv.accent, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(12.dp))
            Text("AIR SCHEDULING COMING SOON", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkWhite)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Flight slot & timetable scheduling for cargo aircraft is scheduled for a later update.",
                style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
            )
            Spacer(Modifier.height(18.dp))
            GameActionButton(
                text = "Return To Map",
                accent = activeDiv.accent,
                contentColor = InkDark,
                onClick = onGoToMap,
            )
        }
        return
    }

    var activeFilter by remember(activeDiv) { mutableStateOf(DispatchFilter.ALL) }
    var sortBy by remember(activeDiv) { mutableStateOf(DispatchSort.NET_PROFIT) }
    var hubFilter by remember(activeDiv) { mutableStateOf("ALL") }
    var showRefreshConfirm by remember { mutableStateOf(false) }

    val divFleet = uiState.divisionFleet
    val readyUnits = divFleet.filter { it.status == UnitStatus.IDLE }
    val enRouteCount = divFleet.count { it.status == UnitStatus.EN_ROUTE || it.status == UnitStatus.DELAYED }
    val openedKeys = remember(uiState.openedRoutes, activeDiv) {
        uiState.openedRoutes
            .filter { it.mode == activeDiv }
            .flatMap { listOf("${it.originCode}_${it.destCode}", "${it.destCode}_${it.originCode}") }
            .toSet()
    }
    val allHubCodes = remember(uiState.divisionContracts) {
        listOf("ALL") + uiState.divisionContracts.map { it.originCode }.distinct().sorted()
    }

    val estimatedNet: (ContractOffer) -> Double = remember(uiState.dieselPrice, uiState.jetFuelPrice) {
        { c ->
            val fuelBurnRef = if (c.mode == TransportMode.SEA) 4.0 else 0.35
            val estFuel = c.distanceKm * fuelBurnRef * uiState.dieselPrice
            val portFee = WorldCatalog.hubsByCode[c.originCode]?.handlingFee ?: 400.0
            (c.basePayout + c.urgentBonus - estFuel - portFee).roundToInt().toDouble()
        }
    }

    val displayed = remember(uiState.divisionContracts, activeFilter, sortBy, hubFilter, readyUnits, openedKeys, uiState.dieselPrice) {
        uiState.divisionContracts
            .filter { c ->
                val isCorridor = "${c.originCode}_${c.destCode}" in openedKeys
                val hasUnitAtOrigin = readyUnits.any { it.currentHubCode == c.originCode }
                val hubOk = hubFilter == "ALL" || c.originCode == hubFilter
                val filterOk = when (activeFilter) {
                    DispatchFilter.ALL -> true
                    DispatchFilter.CORRIDOR -> isCorridor
                    DispatchFilter.READY -> hasUnitAtOrigin
                    DispatchFilter.URGENT -> c.expiresInHours < 26.0
                    DispatchFilter.HIGH_PAY -> estimatedNet(c) >= if (activeDiv == TransportMode.SEA) 38_000.0 else 11_000.0
                }
                hubOk && filterOk
            }
            .let { list ->
                when (sortBy) {
                    DispatchSort.NET_PROFIT -> list.sortedByDescending { estimatedNet(it) }
                    DispatchSort.RATE_KM -> list.sortedByDescending { estimatedNet(it) / it.distanceKm.coerceAtLeast(1.0) }
                    DispatchSort.DISTANCE -> list.sortedBy { it.distanceKm }
                    DispatchSort.EXPIRY -> list.sortedBy { it.expiresInHours }
                }
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .gameCockpitBackground(activeDiv.accent),
    ) {
        // Header + Live Operations KPI Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                Text(
                    text = if (activeDiv == TransportMode.ROAD) "DISPATCH BOARD" else "MARITIME MANIFEST",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    letterSpacing = 1.1.sp,
                    color = InkWhite,
                )
                Text(
                    text = if (activeDiv == TransportMode.ROAD) {
                        "Live road contracts • Tap load to assign rig"
                    } else {
                        "Active port charters • Tap load to assign vessel"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.sp),
                )
            }

            // Refresh Board wire button (with spend confirmation!)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF13223A))
                    .border(1.dp, activeDiv.accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .clickable { showRefreshConfirm = true }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("dispatch_refresh_button"),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh contracts", tint = activeDiv.accent, modifier = Modifier.size(16.dp))
                Column {
                    Text("REFRESH", style = MonoSmall.copy(color = InkWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold))
                    Text("$${MeridianViewModel.DISPATCH_REFRESH_FEE.toInt()}", style = MonoSmall.copy(color = activeDiv.accent, fontSize = 8.sp, fontWeight = FontWeight.Bold))
                }
            }
        }

        // Live KPI Telemetry Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A1426))
                .border(width = 1.dp, color = HairlineBorder.copy(alpha = 0.5f))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            BoardKpi("OPEN", "${displayed.size}/${uiState.divisionContracts.size}", activeDiv.accent)
            BoardKpi("READY", "${readyUnits.size}", if (readyUnits.isNotEmpty()) SignalEmerald else InkMuted)
            BoardKpi("IN TRANSIT", "$enRouteCount", MaritimeCyan)
            BoardKpi("ROUTES", "${openedKeys.size / 2}", HighwayAmber)
        }

        // Filter Chips + Hub & Sort Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF070D19))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DispatchFilter.entries.forEach { f ->
                val sel = f == activeFilter
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) activeDiv.accent.copy(alpha = 0.22f) else Color(0xFF0F1B30))
                        .border(1.dp, if (sel) activeDiv.accent else HairlineBorder, RoundedCornerShape(8.dp))
                        .clickable { activeFilter = f }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                        .testTag("dispatch_filter_${f.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = f.label,
                        style = MonoSmall.copy(
                            color = if (sel) activeDiv.accent else InkWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                        ),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF070D19))
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Origin Hub Filter cycle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFF101D33))
                    .border(1.dp, StrongBorder, RoundedCornerShape(7.dp))
                    .clickable {
                        val next = (allHubCodes.indexOf(hubFilter) + 1) % allHubCodes.size
                        hubFilter = allHubCodes[next]
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("dispatch_hub_filter"),
            ) {
                Text("ORIGIN:", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp))
                Text(hubFilter, style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
            }

            // Sort toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFF101D33))
                    .border(1.dp, activeDiv.accent.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
                    .clickable {
                        val vals = DispatchSort.entries
                        sortBy = vals[(vals.indexOf(sortBy) + 1) % vals.size]
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("dispatch_sort_button"),
            ) {
                Icon(Icons.Rounded.SwapVert, contentDescription = "Sort manifests", tint = activeDiv.accent, modifier = Modifier.size(14.dp))
                Text("SORT: ${sortBy.label}", style = MonoSmall.copy(color = activeDiv.accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
            }
        }

        GameSectionStrip(
            title = "${activeDiv.shortLabel} MANIFEST FEED",
            accent = activeDiv.accent,
            trailing = if (activeFilter == DispatchFilter.ALL && hubFilter == "ALL") "${displayed.size} LIVE" else "FILTERED",
        )
        HorizontalDivider(color = activeDiv.accent.copy(alpha = 0.30f))

        if (displayed.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = InkMuted, modifier = Modifier.size(38.dp))
                    Text("No contracts match this filter", fontFamily = SpaceGroteskFont, color = InkWhite, fontWeight = FontWeight.Bold)
                    Text("Clear filters or refresh the wire for new offers.", style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary))
                    GameSteelButton(
                        text = "Reset Filters",
                        accent = activeDiv.accent,
                        onClick = {
                            activeFilter = DispatchFilter.ALL
                            hubFilter = "ALL"
                        },
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 18.dp),
            ) {
                itemsIndexed(displayed, key = { _, c -> c.id }) { idx, contract ->
                    val atOrigin = readyUnits.count { it.currentHubCode == contract.originCode }
                    val otherReady = readyUnits.count { it.currentHubCode != contract.originCode }
                    val isCorridor = "${contract.originCode}_${contract.destCode}" in openedKeys
                    val estNet = estimatedNet(contract)
                    ManifestRow(
                        contract = contract,
                        estNet = estNet,
                        isCorridor = isCorridor,
                        atOriginReady = atOrigin,
                        otherReady = otherReady,
                        zebra = idx % 2 == 1,
                        onClick = { onSelectContract(contract) },
                    )
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.65f))
                }
            }
        }
    }

    if (showRefreshConfirm) {
        ConfirmSpendDialog(
            title = "Refresh Dispatch Wire",
            subtitle = "Replace all current ${activeDiv.shortLabel} spot offers with 8 fresh loads",
            confirmLabel = "Refresh Board",
            accent = activeDiv.accent,
            icon = Icons.Rounded.Refresh,
            cashDelta = -MeridianViewModel.DISPATCH_REFRESH_FEE,
            currentCash = uiState.cash,
            details = listOf(
                SpendDetailLine("Division", activeDiv.label, activeDiv.accent),
                SpendDetailLine("New Offers", "8 fresh manifests", SignalEmerald),
                SpendDetailLine("Current Open", "${uiState.divisionContracts.size} offers replaced", InkSecondary),
            ),
            onConfirm = {
                showRefreshConfirm = false
                onRefreshBoard()
            },
            onDismiss = { showRefreshConfirm = false },
            confirmTestTag = "confirm_dispatch_refresh",
        )
    }
}

@Composable
private fun BoardKpi(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp, letterSpacing = 0.5.sp))
        Text(value, style = MonoMedium.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp))
    }
}

@Composable
private fun ManifestRow(
    contract: ContractOffer,
    estNet: Double,
    isCorridor: Boolean,
    atOriginReady: Int,
    otherReady: Int,
    zebra: Boolean,
    onClick: () -> Unit,
) {
    val accent = contract.mode.accent
    val actionLabel = if (contract.mode == TransportMode.SEA) "SAIL" else "HAUL"
    val ratePerKm = estNet / contract.distanceKm.coerceAtLeast(1.0)
    val urgent = contract.expiresInHours < 22.0
    val totalReady = atOriginReady + otherReady
    val beaconColor = when {
        atOriginReady > 0 -> SignalEmerald
        urgent -> CriticalCoral
        totalReady > 0 -> accent
        else -> HairlineBorder
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (zebra) Color(0xFF0A1220) else Color(0xFF070C17))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
            .padding(start = 0.dp, end = 12.dp)
            .testTag("contract_card_${contract.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(74.dp)
                .background(beaconColor),
        )
        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            // Top Line: Cargo icon + type + Corridor badge + Timer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = cargoIcon(contract.cargo),
                    contentDescription = contract.cargo.label,
                    tint = accent,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = contract.cargo.label.uppercase(Locale.US),
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    letterSpacing = 0.4.sp,
                    color = accent,
                )
                if (isCorridor) {
                    Text(
                        text = "ROUTE",
                        style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 8.sp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SignalEmerald)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (urgent) CriticalCoral else InkMuted,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.0fh", contract.expiresInHours)}",
                        style = MonoSmall.copy(
                            color = if (urgent) CriticalCoral else InkMuted,
                            fontSize = 9.sp,
                            fontWeight = if (urgent) FontWeight.Bold else FontWeight.Normal,
                        ),
                    )
                }
            }

            // Route Track Visual
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(0.95f),
            ) {
                Text(contract.originCode, style = MonoLarge.copy(color = InkWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold))
                RouteTrackGraphic(accent = accent, modifier = Modifier.weight(1f))
                Text(contract.destCode, style = MonoLarge.copy(color = InkWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold))
            }

            // Telemetry + Readiness line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${formatCompact(contract.distanceKm)} km  •  ${contract.payloadTons.toInt()}t  •  $${String.format(Locale.US, "%.1f", ratePerKm)}/km",
                    style = MonoSmall.copy(color = InkSecondary, fontSize = 9.2.sp),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when {
                    atOriginReady > 0 -> Text(
                        text = "$atOriginReady AT ${contract.originCode}",
                        style = MonoSmall.copy(color = SignalEmerald, fontSize = 8.8.sp, fontWeight = FontWeight.Bold),
                    )
                    otherReady > 0 -> Text(
                        text = "$otherReady IDLE ELSEWHERE",
                        style = MonoSmall.copy(color = HighwayAmber, fontSize = 8.8.sp, fontWeight = FontWeight.Bold),
                    )
                    else -> Text(
                        text = "NO IDLE UNIT",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 8.8.sp),
                    )
                }
                Text(
                    text = "SLA ${String.format(Locale.US, "%.1fh", contract.slaHours)}",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 8.8.sp),
                )
            }
        }

        // Right Payout + Tactile Dispatch Button
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "NET $${formatCompact(estNet)}",
                    style = MonoMedium.copy(color = SignalEmerald, fontSize = 14.5.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "GROSS $${formatCompact(contract.basePayout)} +$${formatCompact(contract.urgentBonus)}",
                    style = MonoSmall.copy(color = HighwayAmber, fontSize = 8.sp, fontWeight = FontWeight.Bold),
                )
            }
            GameActionButton(
                text = actionLabel,
                icon = Icons.Rounded.PlayArrow,
                accent = if (totalReady > 0) accent else Color(0xFF334A70),
                contentColor = if (totalReady > 0) InkDark else InkWhite,
                compact = true,
                bevelDepth = 3.dp,
                onClick = onClick,
            )
        }
    }
}

private fun cargoIcon(cargo: CargoType): ImageVector = when (cargo) {
    CargoType.COLD_CHAIN -> Icons.Rounded.AcUnit
    CargoType.AUTO_PARTS -> Icons.Rounded.DirectionsCar
    CargoType.ELECTRONICS -> Icons.Rounded.Memory
    CargoType.INDUSTRIAL -> Icons.Rounded.Construction
    CargoType.AGRI_BULK -> Icons.Rounded.Grass
    CargoType.GENERAL -> Icons.Rounded.Inventory2
}

@Composable
fun DispatchContractDialog(
    contract: ContractOffer,
    uiState: MeridianUiState,
    onAssign: (FleetUnit) -> Unit,
    onOpenShop: () -> Unit,
    onDismiss: () -> Unit,
) {
    val compatible = remember(uiState.divisionFleet, contract.mode, contract.originCode) {
        uiState.divisionFleet
            .filter { it.mode == contract.mode }
            .sortedWith(
                compareByDescending<FleetUnit> { it.status == UnitStatus.IDLE }
                    .thenByDescending { it.currentHubCode == contract.originCode }
                    .thenByDescending { it.conditionPct },
            )
    }
    val originHub = WorldCatalog.hubsByCode[contract.originCode]
    val destHub = WorldCatalog.hubsByCode[contract.destCode]
    val originFee = originHub?.handlingFee ?: 400.0
    val accent = contract.mode.accent
    var pendingUnit by remember { mutableStateOf<FleetUnit?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianCanvas.copy(alpha = 0.90f)),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF132036), DeepOcean)))
                    .border(1.dp, accent.copy(alpha = 0.50f), RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .padding(bottom = 20.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "ASSIGN DISPATCH",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = 1.0.sp,
                            color = accent,
                        )
                        Text(
                            text = "${originHub?.name ?: contract.originCode} → ${destHub?.name ?: contract.destCode}",
                            style = MonoSmall.copy(color = InkWhite, fontSize = 10.5.sp),
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkWhite)
                    }
                }

                // Contract Financial Manifest Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF070E1B))
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    BoardKpi("DIST", "${contract.distanceKm.toInt()} km", InkWhite)
                    BoardKpi("LOAD", "${contract.payloadTons.toInt()}t", accent)
                    BoardKpi("SLA", "${String.format(Locale.US, "%.1fh", contract.slaHours)}", HighwayAmber)
                    BoardKpi("MAX PAY", "$${formatCompact(contract.basePayout + contract.urgentBonus)}", SignalEmerald)
                    BoardKpi("PENALTY", "-$${formatCompact(contract.penaltyFee)}", CriticalCoral)
                }
                HorizontalDivider(color = accent.copy(alpha = 0.30f))

                if (compatible.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = accent, modifier = Modifier.size(38.dp))
                        Text("NO ${contract.mode.shortLabel} UNIT ASSIGNED", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkWhite)
                        Text("Acquire a ${contract.mode.label.lowercase(Locale.US)} from the showroom to run this route.", style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary))
                        GameActionButton(
                            text = "Open Showroom",
                            icon = Icons.Rounded.Storefront,
                            accent = accent,
                            onClick = {
                                onDismiss()
                                onOpenShop()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        compatible.forEachIndexed { idx, unit ->
                            val isIdle = unit.status == UnitStatus.IDLE
                            val fuelCost = WorldCatalog.estimateFuelCost(unit, contract.distanceKm, uiState.dieselPrice, uiState.jetFuelPrice)
                            val upfront = fuelCost + originFee
                            val netMargin = contract.basePayout + contract.urgentBonus - upfront
                            val estHours = (contract.distanceKm / unit.cruiseSpeedKmh.coerceAtLeast(1.0))
                            val atOrigin = unit.currentHubCode == contract.originCode
                            val canAfford = uiState.cash >= upfront

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (idx % 2 == 1) Color(0xFF0A1426) else SlateSurface)
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "${unit.callsign} • ${unit.modelName}",
                                            style = MonoMedium.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                                        )
                                        if (atOrigin && isIdle) {
                                            Text(
                                                text = "AT HUB",
                                                style = MonoSmall.copy(color = InkDark, fontSize = 7.5.sp, fontWeight = FontWeight.Bold),
                                                modifier = Modifier.clip(RoundedCornerShape(3.dp)).background(SignalEmerald).padding(horizontal = 4.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Cond ${unit.conditionPct.toInt()}% • Fatigue ${unit.driverFatiguePct.toInt()}% • ETA ${String.format(Locale.US, "%.1fh", estHours)}",
                                        style = MonoSmall.copy(color = InkSecondary, fontSize = 9.2.sp),
                                    )
                                    Text(
                                        text = "Upfront -$${formatCompact(upfront)} (Fuel $${formatCompact(fuelCost)} + Port $${formatCompact(originFee)})",
                                        style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp),
                                    )
                                    Text(
                                        text = if (isIdle) "EST. NET +$${formatCompact(netMargin)}" else "STATUS: ${unit.status.label}",
                                        style = MonoSmall.copy(
                                            color = if (isIdle) SignalEmerald else HighwayAmber,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                        ),
                                    )
                                    if (!atOrigin && isIdle) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = HighwayAmber, modifier = Modifier.size(12.dp))
                                            Text("Currently at ${unit.currentHubCode} — crew will reposition.", style = MonoSmall.copy(color = HighwayAmber, fontSize = 8.5.sp))
                                        }
                                    }
                                }
                                GameActionButton(
                                    text = "SEND",
                                    sublabel = "-$${formatCompact(upfront)}",
                                    enabled = isIdle && canAfford,
                                    accent = SignalEmerald,
                                    compact = true,
                                    bevelDepth = 3.dp,
                                    testTagName = "confirm_dispatch_${unit.callsign}",
                                    onClick = { pendingUnit = unit },
                                )
                            }
                            HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }
    }

    pendingUnit?.let { unit ->
        val fuelCost = WorldCatalog.estimateFuelCost(unit, contract.distanceKm, uiState.dieselPrice, uiState.jetFuelPrice)
        val upfront = fuelCost + originFee
        val netMargin = contract.basePayout + contract.urgentBonus - upfront
        ConfirmSpendDialog(
            title = "Confirm Dispatch",
            subtitle = "${unit.callsign} • ${contract.originCode} → ${contract.destCode} (${contract.cargo.label})",
            confirmLabel = "Dispatch Now",
            accent = SignalEmerald,
            icon = Icons.Rounded.AltRoute,
            cashDelta = -upfront,
            currentCash = uiState.cash,
            details = listOf(
                SpendDetailLine("Fuel Cost", "-$${formatCompact(fuelCost)}", CriticalCoral),
                SpendDetailLine("Origin Handling Fee", "-$${formatCompact(originFee)}", CriticalCoral),
                SpendDetailLine("Gross Payout + Bonus", "+$${formatCompact(contract.basePayout + contract.urgentBonus)}", SignalEmerald),
                SpendDetailLine("Estimated Net Profit", "+$${formatCompact(netMargin)}", SignalEmerald),
            ),
            warningText = if (unit.conditionPct < 35.0) "Low vehicle condition (${unit.conditionPct.toInt()}%) — risk of breakdown en route." else null,
            onConfirm = {
                pendingUnit = null
                onAssign(unit)
            },
            onDismiss = { pendingUnit = null },
            confirmTestTag = "confirm_dispatch_pay_yes",
        )
    }
}
