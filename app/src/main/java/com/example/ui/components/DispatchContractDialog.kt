package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.ContractOffer
import com.example.game.FleetUnit
import com.example.game.MeridianUiState
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder
import java.util.Locale

private enum class DispatchOriginFilter {
    ALL_READY,
    AT_ORIGIN,
    EXACT_RIG,
}

/**
 * Clean, scalable Dispatch Modal engineered for large fleets (up to hundreds of units).
 * Filters strictly to IDLE vehicles whose equipment/trailer rig can legally haul the cargo,
 * supports instant search + origin filtering, and pins live financial telemetry at the bottom.
 */
@Composable
fun DispatchContractDialog(
    contract: ContractOffer,
    uiState: MeridianUiState,
    onAssign: (FleetUnit) -> Unit,
    onOpenShop: () -> Unit,
    onOpenFleet: () -> Unit = onDismissFallback@{},
    onDismiss: () -> Unit,
) {
    val compatibleDivisionUnits = remember(uiState.divisionFleet, contract.mode, contract.equipmentType) {
        uiState.divisionFleet.filter { unit ->
            unit.canHaul(contract.equipmentType)
        }
    }

    val readyCompatible = remember(compatibleDivisionUnits, contract.originCode, contract.equipmentType) {
        compatibleDivisionUnits
            .filter { it.status == UnitStatus.IDLE }
            .sortedWith(
                compareByDescending<FleetUnit> { it.currentHubCode == contract.originCode }
                    .thenByDescending { it.resolvedEquipment == contract.equipmentType }
                    .thenByDescending { it.conditionPct }
                    .thenBy { it.driverFatiguePct },
            )
    }

    val busyCompatibleCount = remember(compatibleDivisionUnits, readyCompatible) {
        (compatibleDivisionUnits.size - readyCompatible.size).coerceAtLeast(0)
    }

    val originHub = WorldCatalog.hubsByCode[contract.originCode]
    val destHub = WorldCatalog.hubsByCode[contract.destCode]
    val originFee = originHub?.handlingFee ?: 400.0
    val accent = contract.mode.accent
    val eqAccent = contract.equipmentType.accent

    var searchQuery by remember(contract.id) { mutableStateOf("") }
    var originFilter by remember(contract.id) { mutableStateOf(DispatchOriginFilter.ALL_READY) }
    var selectedUnitId by remember(contract.id) { mutableStateOf(readyCompatible.firstOrNull()?.id) }
    var pendingConfirmUnit by remember { mutableStateOf<FleetUnit?>(null) }

    val atOriginCount = remember(readyCompatible, contract.originCode) {
        readyCompatible.count { it.currentHubCode == contract.originCode }
    }
    val exactRigCount = remember(readyCompatible, contract.equipmentType) {
        readyCompatible.count { it.resolvedEquipment == contract.equipmentType }
    }

    val filteredUnits = remember(readyCompatible, searchQuery, originFilter, contract.originCode, contract.equipmentType) {
        val q = searchQuery.trim().lowercase(Locale.US)
        readyCompatible.filter { unit ->
            val filterOk = when (originFilter) {
                DispatchOriginFilter.ALL_READY -> true
                DispatchOriginFilter.AT_ORIGIN -> unit.currentHubCode == contract.originCode
                DispatchOriginFilter.EXACT_RIG -> unit.resolvedEquipment == contract.equipmentType
            }
            val searchOk = if (q.isEmpty()) {
                true
            } else {
                val hubName = WorldCatalog.hubsByCode[unit.currentHubCode]?.name.orEmpty().lowercase(Locale.US)
                unit.callsign.lowercase(Locale.US).contains(q) ||
                    unit.modelName.lowercase(Locale.US).contains(q) ||
                    unit.currentHubCode.lowercase(Locale.US).contains(q) ||
                    hubName.contains(q) ||
                    unit.resolvedEquipment.shortLabel.lowercase(Locale.US).contains(q)
            }
            filterOk && searchOk
        }
    }

    LaunchedEffect(filteredUnits) {
        if (filteredUnits.none { it.id == selectedUnitId }) {
            selectedUnitId = filteredUnits.firstOrNull()?.id
        }
    }

    val selectedUnit = remember(filteredUnits, selectedUnitId) {
        filteredUnits.firstOrNull { it.id == selectedUnitId } ?: filteredUnits.firstOrNull()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val sheetMaxHeight = (maxHeight * 0.86f).coerceAtLeast(360.dp)
            val listMaxHeight = (maxHeight * 0.42f).coerceIn(190.dp, 400.dp)

            AnimatedSheetOverlay(onDismiss = onDismiss) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                    .heightIn(max = sheetMaxHeight)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF14223B), DeepOcean)))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .clickable(enabled = false, onClick = {})
                    .navigationBarsPadding(),
            ) {
                // Sheet Handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(StrongBorder),
                    )
                }

                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    JobTypeIconBadge(
                        equipmentType = contract.equipmentType,
                        cargoType = contract.cargo,
                        productName = contract.productName,
                        iconSize = 28.dp,
                        showLabel = true,
                        modifier = Modifier
                            .width(58.dp)
                            .height(56.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "DISPATCH VEHICLE",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.2.sp,
                                color = accent,
                            )
                            Text(
                                text = contract.equipmentType.shortLabel,
                                style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(eqAccent)
                                    .padding(horizontal = 6.dp, vertical = 1.5.dp),
                            )
                            if (contract.handlingTag.isNotBlank()) {
                                Text(
                                    text = contract.handlingTag,
                                    style = MonoSmall.copy(color = eqAccent, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(eqAccent.copy(alpha = 0.14f))
                                        .border(0.6.dp, eqAccent.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }

                        Text(
                            text = contract.productName.ifBlank { contract.cargo.label },
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = InkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Text(
                            text = "${originHub?.name ?: contract.originCode} (${contract.originCode}) → ${destHub?.name ?: contract.destCode} (${contract.destCode})",
                            style = MonoSmall.copy(color = InkSecondary, fontSize = 10.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_dispatch_modal"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkWhite, modifier = Modifier.size(20.dp))
                    }
                }

                // Contract Financial & Telemetry Summary Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF070E1B))
                        .border(width = 0.8.dp, color = HairlineBorder.copy(alpha = 0.55f))
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    ModalStat("DIST", "${contract.distanceKm.toInt()} km", InkWhite)
                    ModalStat("LOAD", "${contract.payloadTons.toInt()}t", eqAccent)
                    ModalStat("SLA", "${String.format(Locale.US, "%.1fh", contract.slaHours)}", HighwayAmber)
                    ModalStat("MAX PAY", "$${formatCompact(contract.basePayout + contract.urgentBonus)}", SignalEmerald)
                    ModalStat("PENALTY", "-$${formatCompact(contract.penaltyFee)}", CriticalCoral)
                }

                if (compatibleDivisionUnits.isEmpty()) {
                    // Case 1: Zero vehicles in fleet have a compatible trailer/rig
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(eqAccent.copy(alpha = 0.14f))
                                .border(1.dp, eqAccent.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = eqAccent, modifier = Modifier.size(26.dp))
                        }
                        Text(
                            text = "NO MATCHING ${contract.equipmentType.shortLabel} TRAILER",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = InkWhite,
                        )
                        Text(
                            text = "This load strictly requires ${contract.equipmentType.displayName}. Attach a matching trailer in Fleet or buy one in the Showroom.",
                            style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            GameSteelButton(
                                text = "Refit In Fleet",
                                icon = Icons.Rounded.Build,
                                accent = eqAccent,
                                onClick = {
                                    onDismiss()
                                    onOpenFleet()
                                },
                                modifier = Modifier.weight(1f),
                            )
                            GameActionButton(
                                text = "Showroom",
                                icon = Icons.Rounded.Storefront,
                                accent = accent,
                                onClick = {
                                    onDismiss()
                                    onOpenShop()
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else if (readyCompatible.isEmpty()) {
                    // Case 2: Compatible units exist in fleet, all currently en route / maintenance
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(HighwayAmber.copy(alpha = 0.14f))
                                .border(1.dp, HighwayAmber.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = HighwayAmber, modifier = Modifier.size(26.dp))
                        }
                        Text(
                            text = "ALL $busyCompatibleCount COMPATIBLE UNITS BUSY",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = InkWhite,
                        )
                        Text(
                            text = "You own $busyCompatibleCount ${contract.equipmentType.displayName} unit(s), all currently in transit or servicing. Wait for a return or add capacity.",
                            style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            GameSteelButton(
                                text = "Close",
                                accent = InkMuted,
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f),
                            )
                            GameActionButton(
                                text = "Buy Unit",
                                icon = Icons.Rounded.Storefront,
                                accent = accent,
                                onClick = {
                                    onDismiss()
                                    onOpenShop()
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    // Case 3: Scalable compatible IDLE vehicle selector (optimized for 1..500+ units)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0A1323))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "COMPATIBLE READY (${readyCompatible.size})",
                                style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.8.sp),
                            )
                            if (busyCompatibleCount > 0) {
                                Text(
                                    text = "$busyCompatibleCount BUSY HIDDEN",
                                    style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp),
                                )
                            }
                        }

                        // Compact Search Input (always handy when fleet grows into dozens/hundreds)
                        if (readyCompatible.size > 4 || searchQuery.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF060B15))
                                    .border(1.dp, StrongBorder.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp),
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = InkMuted, modifier = Modifier.size(16.dp))
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search callsign, model or hub...",
                                            style = MonoSmall.copy(color = InkMuted, fontSize = 10.5.sp),
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = MonoSmall.copy(color = InkWhite, fontSize = 11.sp),
                                        cursorBrush = SolidColor(accent),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("dispatch_unit_search"),
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable { searchQuery = "" },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = InkSecondary, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }

                        // Quick Origin & Rig Match Chips
                        if (atOriginCount > 0 || exactRigCount < readyCompatible.size) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ModalFilterChip(
                                    label = "ALL READY (${readyCompatible.size})",
                                    selected = originFilter == DispatchOriginFilter.ALL_READY,
                                    accent = accent,
                                    onClick = { originFilter = DispatchOriginFilter.ALL_READY },
                                )
                                if (atOriginCount > 0) {
                                    ModalFilterChip(
                                        label = "AT ${contract.originCode} ($atOriginCount)",
                                        selected = originFilter == DispatchOriginFilter.AT_ORIGIN,
                                        accent = SignalEmerald,
                                        onClick = {
                                            originFilter = if (originFilter == DispatchOriginFilter.AT_ORIGIN) {
                                                DispatchOriginFilter.ALL_READY
                                            } else {
                                                DispatchOriginFilter.AT_ORIGIN
                                            }
                                        },
                                    )
                                }
                                if (exactRigCount in 1 until readyCompatible.size) {
                                    ModalFilterChip(
                                        label = "EXACT ${contract.equipmentType.shortLabel} ($exactRigCount)",
                                        selected = originFilter == DispatchOriginFilter.EXACT_RIG,
                                        accent = eqAccent,
                                        onClick = {
                                            originFilter = if (originFilter == DispatchOriginFilter.EXACT_RIG) {
                                                DispatchOriginFilter.ALL_READY
                                            } else {
                                                DispatchOriginFilter.EXACT_RIG
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.7f))

                    if (filteredUnits.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .padding(20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "No compatible vehicles match \"$searchQuery\"",
                                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                                )
                                GameSteelButton(
                                    text = "Reset Filter",
                                    accent = accent,
                                    onClick = {
                                        searchQuery = ""
                                        originFilter = DispatchOriginFilter.ALL_READY
                                    },
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = listMaxHeight),
                            contentPadding = PaddingValues(vertical = 4.dp),
                        ) {
                            itemsIndexed(filteredUnits, key = { _, u -> u.id }) { idx, unit ->
                                val fuelCost = WorldCatalog.estimateFuelCost(unit, contract.distanceKm, uiState.dieselPrice, uiState.jetFuelPrice)
                                val upfront = fuelCost + originFee
                                val netMargin = contract.basePayout + contract.urgentBonus - upfront
                                val estHours = contract.distanceKm / unit.cruiseSpeedKmh.coerceAtLeast(1.0)
                                val isSelected = selectedUnit?.id == unit.id
                                CompatibleDispatchUnitRow(
                                    unit = unit,
                                    originCode = contract.originCode,
                                    slaHours = contract.slaHours,
                                    estHours = estHours,
                                    netMargin = netMargin,
                                    selected = isSelected,
                                    zebra = idx % 2 == 1,
                                    accent = accent,
                                    onClick = { selectedUnitId = unit.id },
                                )
                                HorizontalDivider(color = HairlineBorder.copy(alpha = 0.45f))
                            }
                        }
                    }

                    // Pinned Bottom Action Dock for Selected Unit
                    selectedUnit?.let { unit ->
                        val fuelCost = WorldCatalog.estimateFuelCost(unit, contract.distanceKm, uiState.dieselPrice, uiState.jetFuelPrice)
                        val upfront = fuelCost + originFee
                        val netMargin = contract.basePayout + contract.urgentBonus - upfront
                        val atOrigin = unit.currentHubCode == contract.originCode
                        val canAfford = uiState.cash >= upfront

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF0D182C), Color(0xFF070C17)),
                                    ),
                                )
                                .border(width = 1.dp, color = accent.copy(alpha = 0.35f))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${unit.callsign} • ${unit.resolvedEquipment.shortLabel}",
                                        style = MonoMedium.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Fuel -$${formatCompact(fuelCost)} + Port -$${formatCompact(originFee)} = -$${formatCompact(upfront)}",
                                        style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp),
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("EST. NET", style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp))
                                    Text(
                                        text = "+$${formatCompact(netMargin)}",
                                        style = MonoMedium.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 14.5.sp),
                                    )
                                }
                            }

                            if (!atOrigin || unit.conditionPct < 35.0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = HighwayAmber, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = buildString {
                                            if (!atOrigin) append("Repositioning from ${unit.currentHubCode} to ${contract.originCode}. ")
                                            if (unit.conditionPct < 35.0) append("Low condition (${unit.conditionPct.toInt()}%).")
                                        }.trim(),
                                        style = MonoSmall.copy(color = HighwayAmber, fontSize = 8.8.sp),
                                    )
                                }
                            }

                            GameActionButton(
                                text = if (canAfford) "DISPATCH ${unit.callsign}" else "INSUFFICIENT CASH",
                                sublabel = if (canAfford) "OUTLAY -$${formatCompact(upfront)}" else "NEED $${formatCompact(upfront)}",
                                icon = Icons.Rounded.PlayArrow,
                                enabled = canAfford,
                                accent = SignalEmerald,
                                testTagName = "confirm_dispatch_${unit.callsign}",
                                onClick = { pendingConfirmUnit = unit },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
            }
        }
    }

    pendingConfirmUnit?.let { unit ->
        val fuelCost = WorldCatalog.estimateFuelCost(unit, contract.distanceKm, uiState.dieselPrice, uiState.jetFuelPrice)
        val upfront = fuelCost + originFee
        val netMargin = contract.basePayout + contract.urgentBonus - upfront
        ConfirmSpendDialog(
            title = "Confirm Dispatch",
            subtitle = "${unit.callsign} • ${contract.productName.ifBlank { contract.cargo.label }}",
            confirmLabel = "Dispatch Now",
            accent = SignalEmerald,
            icon = Icons.Rounded.AltRoute,
            cashDelta = -upfront,
            currentCash = uiState.cash,
            details = listOf(
                SpendDetailLine("Vehicle", "${unit.callsign} (${unit.modelName})", InkWhite),
                SpendDetailLine("Corridor", "${contract.originCode} → ${contract.destCode}", InkWhite),
                SpendDetailLine("Trailer / Rig", unit.resolvedEquipment.displayName, unit.resolvedEquipment.accent),
                SpendDetailLine("Fuel & Handling", "-$${formatCompact(upfront)}", CriticalCoral),
                SpendDetailLine("Gross Payout + Bonus", "+$${formatCompact(contract.basePayout + contract.urgentBonus)}", SignalEmerald),
                SpendDetailLine("Estimated Net Profit", "+$${formatCompact(netMargin)}", SignalEmerald),
            ),
            warningText = if (unit.conditionPct < 35.0) "Low vehicle condition (${unit.conditionPct.toInt()}%) — risk of breakdown en route." else null,
            onConfirm = {
                pendingConfirmUnit = null
                onAssign(unit)
            },
            onDismiss = { pendingConfirmUnit = null },
            confirmTestTag = "confirm_dispatch_pay_yes",
        )
    }
}

@Composable
private fun CompatibleDispatchUnitRow(
    unit: FleetUnit,
    originCode: String,
    slaHours: Double,
    estHours: Double,
    netMargin: Double,
    selected: Boolean,
    zebra: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val unitRig = unit.resolvedEquipment
    val atOrigin = unit.currentHubCode == originCode
    val onTime = estHours <= slaHours
    val rowBg = when {
        selected -> accent.copy(alpha = 0.14f)
        zebra -> Color(0xFF0A1426)
        else -> SlateSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
            .padding(end = 14.dp)
            .testTag("dispatch_unit_${unit.callsign}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(46.dp)
                .background(if (selected) SignalEmerald else if (atOrigin) SignalEmerald.copy(alpha = 0.4f) else Color.Transparent),
        )
        Spacer(Modifier.width(10.dp))

        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = if (selected) "Selected" else null,
            tint = if (selected) SignalEmerald else InkMuted.copy(alpha = 0.35f),
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val unitTpl = remember(unit.templateId) {
                    com.example.game.WorldCatalog.templates.firstOrNull { it.modelId == unit.templateId }
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ManufacturerLogoBadge(
                        manufacturerId = unitTpl?.manufacturerId,
                        size = 18.dp,
                        ringColor = resolveLiveryAccent(unit.liveryIndex, accent),
                    )
                    Text(
                        text = "${unit.callsign} • ${unit.modelName}",
                        style = MonoMedium.copy(
                            color = InkWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (atOrigin) "AT $originCode" else "AT ${unit.currentHubCode}",
                    style = MonoSmall.copy(
                        color = if (atOrigin) InkDark else HighwayAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (atOrigin) SignalEmerald else HighwayAmber.copy(alpha = 0.16f))
                        .padding(horizontal = 6.dp, vertical = 1.5.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = unitRig.shortLabel,
                        style = MonoSmall.copy(color = unitRig.accent, fontWeight = FontWeight.Bold, fontSize = 8.2.sp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(unitRig.accent.copy(alpha = 0.14f))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                    Text(
                        text = "COND ${unit.conditionPct.toInt()}%",
                        style = MonoSmall.copy(
                            color = if (unit.conditionPct < 40.0) CriticalCoral else InkSecondary,
                            fontSize = 8.8.sp,
                        ),
                    )
                    Text(
                        text = "ETA ${String.format(Locale.US, "%.1fh", estHours)}",
                        style = MonoSmall.copy(
                            color = if (onTime) SignalEmerald else CriticalCoral,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.8.sp,
                        ),
                    )
                }

                Text(
                    text = "+$${formatCompact(netMargin)}",
                    style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 10.5.sp),
                )
            }
        }
    }
}

@Composable
private fun ModalStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp, letterSpacing = 0.4.sp))
        Text(value, style = MonoMedium.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp))
    }
}

@Composable
private fun ModalFilterChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else Color(0xFF0F1B30))
            .border(1.dp, if (selected) accent else HairlineBorder, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MonoSmall.copy(
                color = if (selected) accent else InkSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 8.8.sp,
            ),
        )
    }
}
