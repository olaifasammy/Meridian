package com.example.ui.screens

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CargoType
import com.example.game.ContractOffer
import com.example.game.EquipmentType
import com.example.game.JobAuction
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
import com.example.ui.components.JobTypeIconBadge
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.equipmentTypeIcon
import com.example.ui.components.gameCockpitBackground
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
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder
import java.util.Locale
import kotlin.math.roundToInt

private enum class DispatchFilter(val label: String) {
    ALL("ALL"),
    MY_RIGS("MY RIGS"),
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
    onPlaceBid: (String, Double) -> Unit = { _, _ -> },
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
    var equipmentFilter by remember(activeDiv) { mutableStateOf<EquipmentType?>(null) }
    var sortBy by remember(activeDiv) { mutableStateOf(DispatchSort.NET_PROFIT) }
    var hubFilter by remember(activeDiv) { mutableStateOf("ALL") }
    var showRefreshConfirm by remember { mutableStateOf(false) }
    var showBidBoard by remember { mutableStateOf(false) }

    val divFleet = uiState.divisionFleet
    val readyUnits = divFleet.filter { it.status == UnitStatus.IDLE }
    val enRouteCount = divFleet.count { it.status == UnitStatus.EN_ROUTE || it.status == UnitStatus.DELAYED }
    val divEquipmentTypes = remember(activeDiv) { EquipmentType.forMode(activeDiv) }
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

    val displayed = remember(uiState.divisionContracts, activeFilter, equipmentFilter, sortBy, hubFilter, readyUnits, divFleet, openedKeys, uiState.dieselPrice) {
        uiState.divisionContracts
            .filter { c ->
                val isCorridor = "${c.originCode}_${c.destCode}" in openedKeys
                val hasCompatibleRigInFleet = divFleet.any { it.canHaul(c.equipmentType) }
                val hasReadyCompatibleAtOrigin = readyUnits.any {
                    it.currentHubCode == c.originCode && it.canHaul(c.equipmentType)
                }
                val hubOk = hubFilter == "ALL" || c.originCode == hubFilter
                val eqOk = equipmentFilter == null || c.equipmentType == equipmentFilter
                val filterOk = when (activeFilter) {
                    DispatchFilter.ALL -> true
                    DispatchFilter.MY_RIGS -> hasCompatibleRigInFleet
                    DispatchFilter.CORRIDOR -> isCorridor
                    DispatchFilter.READY -> hasReadyCompatibleAtOrigin
                    DispatchFilter.URGENT -> c.expiresInHours < 26.0
                    DispatchFilter.HIGH_PAY -> estimatedNet(c) >= if (activeDiv == TransportMode.SEA) 38_000.0 else 11_000.0
                }
                hubOk && eqOk && filterOk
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
                    text = when (activeDiv) {
                        TransportMode.ROAD -> "JOBS BOARD"
                        TransportMode.SEA -> "MARITIME JOBS"
                        TransportMode.AIR -> "AIR FREIGHT"
                    },
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    letterSpacing = 1.1.sp,
                    color = InkWhite,
                )
                Text(
                    text = when (activeDiv) {
                        TransportMode.ROAD -> "Standard loads & live reverse-auction freight bids"
                        TransportMode.SEA -> "ISO Containers, Reefer Slots & Heavy Ro-Ro port charters"
                        TransportMode.AIR -> "Priority air cargo corridors & express charters"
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
                    .background(Color(0xFF1F2631))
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
                .background(Color(0xFF141922))
                .border(width = 1.dp, color = HairlineBorder.copy(alpha = 0.5f))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            BoardKpi("OPEN", "${displayed.size}/${uiState.divisionContracts.size}", activeDiv.accent)
            BoardKpi("LIVE BIDS", "${uiState.activeAuctions.size}", HighwayAmber)
            BoardKpi("READY", "${readyUnits.size}", if (readyUnits.isNotEmpty()) SignalEmerald else InkMuted)
            BoardKpi("IN TRANSIT", "$enRouteCount", MaritimeCyan)
        }

        // Standard Jobs vs Bid House (Reverse Auction) Toggle
        if (activeDiv == TransportMode.ROAD) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF12161D))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(false to "JOBS (${displayed.size})", true to "LIVE BIDS (${uiState.activeAuctions.size})").forEach { (isBids, label) ->
                    val selected = showBidBoard == isBids
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) (if (isBids) HighwayAmber.copy(alpha = 0.22f) else activeDiv.accent.copy(alpha = 0.22f)) else Color(0xFF1F2631))
                            .border(1.dp, if (selected) (if (isBids) HighwayAmber else activeDiv.accent) else HairlineBorder, RoundedCornerShape(8.dp))
                            .clickable { showBidBoard = isBids }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MonoSmall.copy(
                                color = if (selected) (if (isBids) HighwayAmber else activeDiv.accent) else InkWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            ),
                        )
                    }
                }
            }
        }

        if (showBidBoard && activeDiv == TransportMode.ROAD) {
            LiveBidBoardSection(
                auctions = uiState.activeAuctions,
                onPlaceBid = onPlaceBid,
                modifier = Modifier.weight(1f),
            )
            return@Column
        }

        // Drop-down Filter & Sort Console
        var filterMenuOpen by remember { mutableStateOf(false) }
        var rigMenuOpen by remember { mutableStateOf(false) }
        var hubMenuOpen by remember { mutableStateOf(false) }
        var sortMenuOpen by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF12161D))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // 1. Operational Filter Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    JobsDropdownTrigger(
                        label = "FILTER",
                        valueText = activeFilter.label,
                        leadingIcon = Icons.Rounded.FilterList,
                        accent = if (activeFilter != DispatchFilter.ALL) activeDiv.accent else InkSecondary,
                        isHighlighted = activeFilter != DispatchFilter.ALL,
                        testTag = "dispatch_filter_dropdown",
                        onClick = { filterMenuOpen = true },
                    )
                    DropdownMenu(
                        expanded = filterMenuOpen,
                        onDismissRequest = { filterMenuOpen = false },
                        containerColor = Color(0xFF181D25),
                    ) {
                        DispatchFilter.entries.forEach { f ->
                            val selected = f == activeFilter
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = f.label,
                                        style = MonoSmall.copy(
                                            color = if (selected) activeDiv.accent else InkWhite,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.sp,
                                        ),
                                    )
                                },
                                trailingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = activeDiv.accent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else null,
                                onClick = {
                                    activeFilter = f
                                    filterMenuOpen = false
                                },
                                modifier = Modifier.testTag("dispatch_filter_${f.name.lowercase()}"),
                            )
                        }
                    }
                }

                // 2. Trailer / Rig Equipment Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    val eqSel = equipmentFilter
                    JobsDropdownTrigger(
                        label = "TRAILER / RIG",
                        valueText = eqSel?.shortLabel ?: "ALL RIGS",
                        leadingIcon = eqSel?.let { equipmentTypeIcon(it) } ?: Icons.Rounded.LocalShipping,
                        accent = eqSel?.accent ?: InkSecondary,
                        isHighlighted = eqSel != null,
                        testTag = "dispatch_rig_dropdown",
                        onClick = { rigMenuOpen = true },
                    )
                    DropdownMenu(
                        expanded = rigMenuOpen,
                        onDismissRequest = { rigMenuOpen = false },
                        containerColor = Color(0xFF181D25),
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "ALL RIGS",
                                    style = MonoSmall.copy(
                                        color = if (equipmentFilter == null) activeDiv.accent else InkWhite,
                                        fontWeight = if (equipmentFilter == null) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp,
                                    ),
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.LocalShipping,
                                    contentDescription = null,
                                    tint = if (equipmentFilter == null) activeDiv.accent else InkMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            trailingIcon = if (equipmentFilter == null) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = activeDiv.accent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            } else null,
                            onClick = {
                                equipmentFilter = null
                                rigMenuOpen = false
                            },
                        )
                        divEquipmentTypes.forEach { eq ->
                            val selected = equipmentFilter == eq
                            val hasRig = divFleet.any { it.canHaul(eq) }
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = eq.displayName,
                                            style = MonoSmall.copy(
                                                color = if (selected) eq.accent else if (hasRig) InkWhite else InkMuted,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 11.sp,
                                            ),
                                        )
                                        if (hasRig) {
                                            Text(
                                                text = "OWNED IN FLEET",
                                                style = MonoSmall.copy(color = SignalEmerald, fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                            )
                                        }
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = equipmentTypeIcon(eq),
                                        contentDescription = null,
                                        tint = if (selected || hasRig) eq.accent else InkMuted,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                trailingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = eq.accent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else null,
                                onClick = {
                                    equipmentFilter = eq
                                    rigMenuOpen = false
                                },
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // 3. Origin Hub Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    val hubDisplay = if (hubFilter == "ALL") {
                        "ALL HUBS"
                    } else {
                        val hubName = WorldCatalog.hubsByCode[hubFilter]?.name
                        if (hubName != null) "$hubFilter • $hubName" else hubFilter
                    }
                    JobsDropdownTrigger(
                        label = "ORIGIN",
                        valueText = hubDisplay,
                        leadingIcon = Icons.Rounded.LocationOn,
                        accent = if (hubFilter != "ALL") MaritimeCyan else InkSecondary,
                        isHighlighted = hubFilter != "ALL",
                        testTag = "dispatch_hub_filter",
                        onClick = { hubMenuOpen = true },
                    )
                    DropdownMenu(
                        expanded = hubMenuOpen,
                        onDismissRequest = { hubMenuOpen = false },
                        containerColor = Color(0xFF181D25),
                    ) {
                        allHubCodes.forEach { code ->
                            val selected = hubFilter == code
                            val label = if (code == "ALL") {
                                "ALL HUBS"
                            } else {
                                val name = WorldCatalog.hubsByCode[code]?.name
                                if (name != null) "$code • $name" else code
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        style = MonoSmall.copy(
                                            color = if (selected) MaritimeCyan else InkWhite,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.sp,
                                        ),
                                    )
                                },
                                trailingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = MaritimeCyan,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else null,
                                onClick = {
                                    hubFilter = code
                                    hubMenuOpen = false
                                },
                            )
                        }
                    }
                }

                // 4. Sort By Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    JobsDropdownTrigger(
                        label = "SORT BY",
                        valueText = sortBy.label,
                        leadingIcon = Icons.Rounded.SwapVert,
                        accent = activeDiv.accent,
                        isHighlighted = true,
                        testTag = "dispatch_sort_button",
                        onClick = { sortMenuOpen = true },
                    )
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false },
                        containerColor = Color(0xFF181D25),
                    ) {
                        DispatchSort.entries.forEach { s ->
                            val selected = s == sortBy
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = s.label,
                                        style = MonoSmall.copy(
                                            color = if (selected) activeDiv.accent else InkWhite,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.sp,
                                        ),
                                    )
                                },
                                trailingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = activeDiv.accent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else null,
                                onClick = {
                                    sortBy = s
                                    sortMenuOpen = false
                                },
                            )
                        }
                    }
                }
            }
        }

        GameSectionStrip(
            title = "${activeDiv.shortLabel} MANIFEST FEED",
            accent = activeDiv.accent,
            trailing = if (activeFilter == DispatchFilter.ALL && hubFilter == "ALL" && equipmentFilter == null) {
                "${displayed.size} LIVE"
            } else {
                "FILTERED"
            },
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
                            equipmentFilter = null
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
                    val compatibleReady = readyUnits.filter { it.canHaul(contract.equipmentType) }
                    val atOriginCompatible = compatibleReady.count { it.currentHubCode == contract.originCode }
                    val otherCompatible = compatibleReady.count { it.currentHubCode != contract.originCode }
                    val fleetHasRig = divFleet.any { it.canHaul(contract.equipmentType) }
                    val isCorridor = "${contract.originCode}_${contract.destCode}" in openedKeys
                    val estNet = estimatedNet(contract)
                    ManifestRow(
                        contract = contract,
                        estNet = estNet,
                        isCorridor = isCorridor,
                        atOriginReady = atOriginCompatible,
                        otherReady = otherCompatible,
                        fleetHasRig = fleetHasRig,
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
            subtitle = "Replace all current ${activeDiv.shortLabel} spot offers with fresh freight loads",
            confirmLabel = "Refresh Board",
            accent = activeDiv.accent,
            icon = Icons.Rounded.Refresh,
            cashDelta = -MeridianViewModel.DISPATCH_REFRESH_FEE,
            currentCash = uiState.cash,
            details = listOf(
                SpendDetailLine("Division", activeDiv.label, activeDiv.accent),
                SpendDetailLine("New Offers", "Fresh products & trailer rigs", SignalEmerald),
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
private fun LiveBidBoardSection(
    auctions: List<JobAuction>,
    onPlaceBid: (String, Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    if (auctions.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth().padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Preparing live reverse-auction tenders…",
                style = MonoSmall.copy(color = InkMuted, fontSize = 11.sp),
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "REVERSE AUCTION • LOWEST BID WINS WHEN TIMER HITS 00:00",
                style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 9.sp),
            )
        }
        itemsIndexed(auctions, key = { _, a -> a.id }) { _, auc ->
            val remSec = ((auc.expiresAtMs - nowMs) / 1000L).coerceAtLeast(0L)
            val mm = remSec / 60L
            val ss = remSec % 60L
            val isWinning = auc.currentWinnerId == "player"
            val bid1 = ((auc.currentBid * 0.97) / 50.0).toInt() * 50.0
            val bid2 = ((auc.currentBid * 0.94) / 50.0).toInt() * 50.0
            val floor = auc.startingBid * 0.55

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isWinning) Color(0xFF0C221A) else Color(0xFF181D25),
                border = BorderStroke(1.dp, if (isWinning) SignalEmerald.copy(alpha = 0.7f) else if (remSec < 20) CriticalCoral.copy(alpha = 0.7f) else HighwayAmber.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JobTypeIconBadge(
                            equipmentType = auc.equipmentType,
                            cargoType = auc.cargoType,
                            productName = auc.cargoName,
                            iconSize = 24.dp,
                            showLabel = true,
                            modifier = Modifier
                                .width(58.dp)
                                .height(54.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${auc.originName} → ${auc.destName}",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = InkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${auc.cargoName} • ${auc.equipmentType.shortLabel} • ${auc.distanceKm.toInt()} km • ${auc.weightTons.toInt()}t",
                                style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (remSec < 20) CriticalCoral.copy(alpha = 0.22f) else Color(0xFF1F2631),
                            border = BorderStroke(1.dp, if (remSec < 20) CriticalCoral else StrongBorder),
                        ) {
                            Text(
                                text = String.format(Locale.US, "%02d:%02d", mm, ss),
                                style = MonoSmall.copy(
                                    color = if (remSec < 20) CriticalCoral else InkWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("CURRENT LOW BID", style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp))
                            Text(
                                text = "$${formatCompact(auc.currentBid)}",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (isWinning) SignalEmerald else HighwayAmber,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isWinning) "LEADING" else "LEADER",
                                style = MonoSmall.copy(color = if (isWinning) SignalEmerald else InkMuted, fontWeight = FontWeight.Bold, fontSize = 8.sp),
                            )
                            Text(
                                text = auc.currentWinnerName,
                                style = MonoSmall.copy(color = if (isWinning) SignalEmerald else InkWhite, fontSize = 9.5.sp),
                            )
                            Text(
                                text = "Start $${formatCompact(auc.startingBid)}",
                                style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp),
                            )
                        }
                    }

                    if (auc.bidHistory.isNotEmpty()) {
                        val last = auc.bidHistory.first()
                        Text(
                            text = "Latest: ${last.bidderName} bid $${formatCompact(last.amount)} (${auc.bidHistory.size} bids)",
                            style = MonoSmall.copy(color = InkSecondary, fontSize = 8.5.sp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { onPlaceBid(auc.id, bid1) },
                            enabled = remSec > 0 && bid1 >= floor && bid1 < auc.currentBid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HighwayAmber.copy(alpha = 0.24f),
                                contentColor = HighwayAmber,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("-3% • $${formatCompact(bid1)}", style = MonoSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                        }
                        Button(
                            onClick = { onPlaceBid(auc.id, bid2) },
                            enabled = remSec > 0 && bid2 >= floor && bid2 < auc.currentBid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SignalEmerald.copy(alpha = 0.22f),
                                contentColor = SignalEmerald,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("-6% • $${formatCompact(bid2)}", style = MonoSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                        }
                    }
                }
            }
        }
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
    fleetHasRig: Boolean,
    zebra: Boolean,
    onClick: () -> Unit,
) {
    val accent = contract.mode.accent
    val eqAccent = contract.equipmentType.accent
    val actionLabel = if (contract.mode == TransportMode.SEA) "SAIL" else "HAUL"
    val ratePerKm = estNet / contract.distanceKm.coerceAtLeast(1.0)
    val urgent = contract.expiresInHours < 22.0
    val totalReady = atOriginReady + otherReady
    val beaconColor = when {
        atOriginReady > 0 -> SignalEmerald
        totalReady > 0 -> accent
        urgent -> CriticalCoral
        else -> HairlineBorder
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (zebra) Color(0xFF141922) else Color(0xFF181D25))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp)
            .padding(start = 0.dp, end = 12.dp)
            .testTag("contract_card_${contract.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(80.dp)
                .background(beaconColor),
        )
        Spacer(Modifier.width(10.dp))

        JobTypeIconBadge(
            equipmentType = contract.equipmentType,
            cargoType = contract.cargo,
            productName = contract.productName,
            iconSize = 26.dp,
            showLabel = true,
            modifier = Modifier
                .width(56.dp)
                .height(66.dp),
        )
        Spacer(Modifier.width(10.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Line 1: Clean Origin → Destination pill pair + distance (no horizontal connector line)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF1F2631))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = contract.originCode,
                        style = MonoMedium.copy(
                            color = InkWhite,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "to",
                    tint = accent,
                    modifier = Modifier.size(13.dp),
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF1F2631))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = contract.destCode,
                        style = MonoMedium.copy(
                            color = InkWhite,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                Text(
                    text = "${formatCompact(contract.distanceKm)} km",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                )
                if (isCorridor) {
                    Text(
                        text = "ROUTE",
                        style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 7.5.sp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SignalEmerald)
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
            }

            // Line 2: Authentic Commodity / Product Name
            Text(
                text = contract.productName.ifBlank { contract.cargo.label },
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = InkWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // Line 3: Equipment Rig Badge + Handling Tag + Telemetry
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = contract.equipmentType.shortLabel,
                    style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 8.sp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(eqAccent)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
                if (contract.handlingTag.isNotBlank()) {
                    Text(
                        text = contract.handlingTag,
                        style = MonoSmall.copy(color = eqAccent, fontWeight = FontWeight.Bold, fontSize = 8.sp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(eqAccent.copy(alpha = 0.14f))
                            .border(0.6.dp, eqAccent.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
                Text(
                    text = "${contract.payloadTons.toInt()}t • $${String.format(Locale.US, "%.1f", ratePerKm)}/km • SLA ${String.format(Locale.US, "%.1fh", contract.slaHours)}",
                    style = MonoSmall.copy(color = InkSecondary, fontSize = 8.5.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Line 4: Readiness status + Expiry timer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(beaconColor),
                    )
                    when {
                        atOriginReady > 0 -> Text(
                            text = "$atOriginReady READY AT ${contract.originCode}",
                            style = MonoSmall.copy(color = SignalEmerald, fontSize = 8.4.sp, fontWeight = FontWeight.Bold),
                        )
                        otherReady > 0 -> Text(
                            text = "$otherReady COMPATIBLE READY",
                            style = MonoSmall.copy(color = HighwayAmber, fontSize = 8.4.sp, fontWeight = FontWeight.Bold),
                        )
                        !fleetHasRig -> Text(
                            text = "NEEDS ${contract.equipmentType.shortLabel}",
                            style = MonoSmall.copy(color = CriticalCoral, fontSize = 8.4.sp, fontWeight = FontWeight.Bold),
                        )
                        else -> Text(
                            text = "UNITS BUSY",
                            style = MonoSmall.copy(color = InkMuted, fontSize = 8.4.sp),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (urgent) CriticalCoral else InkMuted,
                        modifier = Modifier.size(10.dp),
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.0fh", contract.expiresInHours)}",
                        style = MonoSmall.copy(
                            color = if (urgent) CriticalCoral else InkMuted,
                            fontSize = 8.4.sp,
                            fontWeight = if (urgent) FontWeight.Bold else FontWeight.Normal,
                        ),
                    )
                }
            }
        }

        Spacer(Modifier.width(8.dp))

        // Right Payout + Flat Dispatch Button
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "NET $${formatCompact(estNet)}",
                    style = MonoMedium.copy(color = SignalEmerald, fontSize = 14.5.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = if (contract.urgentBonus > 0) {
                        "+$${formatCompact(contract.urgentBonus)} urgent"
                    } else {
                        "Gross $${formatCompact(contract.basePayout)}"
                    },
                    style = MonoSmall.copy(
                        color = if (contract.urgentBonus > 0) HighwayAmber else InkMuted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
            GameActionButton(
                text = actionLabel,
                icon = Icons.Rounded.PlayArrow,
                accent = if (totalReady > 0) accent else Color(0xFF2B3444),
                contentColor = if (totalReady > 0) InkDark else InkWhite,
                compact = true,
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
private fun JobsDropdownTrigger(
    label: String,
    valueText: String,
    leadingIcon: ImageVector,
    accent: Color,
    isHighlighted: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (isHighlighted) Color(0xFF1F2631) else Color(0xFF141922))
            .border(
                width = 1.dp,
                color = if (isHighlighted) accent.copy(alpha = 0.65f) else HairlineBorder,
                shape = RoundedCornerShape(9.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(15.dp),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                style = MonoSmall.copy(color = InkMuted, fontSize = 7.5.sp, letterSpacing = 0.5.sp),
                maxLines = 1,
            )
            Text(
                text = valueText,
                style = MonoSmall.copy(
                    color = if (isHighlighted) accent else InkWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ArrowDropDown,
            contentDescription = "Select $label",
            tint = if (isHighlighted) accent else InkSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}

