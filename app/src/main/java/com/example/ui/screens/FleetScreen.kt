package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.FleetUnit
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.SpendDetailLine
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
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder
import java.util.Locale
import kotlin.math.roundToInt

private enum class GarageView {
    HUB,
    LIST,
    DETAILS,
    MAINTENANCE_BOOK,
    LIVERY_STUDIO,
}

private enum class FleetSort(val label: String) {
    NAME("Name A-Z"),
    WEAR("Wear High"),
    PROFIT("Profit"),
    USE("Use %"),
}

private val LIVERY_PRESETS = listOf(
    "Meridian Amber" to Color(0xFFF5A623),
    "Alpine Emerald" to Color(0xFF10D98D),
    "Nordic Cyan" to Color(0xFF29B6F6),
    "Royal Steel" to Color(0xFF94A3B8),
    "Express Coral" to Color(0xFFF25F5C),
)

private val CARGO_CONFIGS = listOf("Balanced", "Cold-Chain", "Express Tech", "Heavy Bulk")

/**
 * Playrion Airlines Manager-inspired 3-tier Fleet Garage Management Console:
 * - Tier 1 (HUB): Atmospheric garage hero + 4 big tactile module tiles
 *   (My Fleet, Acquisition, Maintenance Book, Livery & Config)
 * - Tier 2 (LIST): Dense telemetry fleet roster table with Search, Hub filter, Sort & Use bars
 * - Tier 3 (DETAILS): Deep unit inspection console with Prev/Next arrows, Financial Ledger,
 *   Check A / Check D (Cash or Gold), Incidents, Age Rating, Schedule, Payload Config & Sell
 */
@Composable
fun FleetScreen(
    uiState: MeridianUiState,
    onRepairUnit: (String) -> Unit,
    onCheckA: (String) -> Unit,
    onCheckD: (String, Boolean) -> Unit,
    onSellUnit: (String) -> Unit,
    onUpdateLivery: (String, Int) -> Unit,
    onUpdateCargoConfig: (String, String) -> Unit,
    onRestDriver: (String) -> Unit,
    onInspectGps: (String) -> Unit,
    onGoToContracts: () -> Unit,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeDiv = uiState.activeDivision
    val divisionFleet = uiState.divisionFleet
    var view by remember { mutableStateOf(GarageView.HUB) }
    var selectedUnitId by remember { mutableStateOf<String?>(null) }
    var unitToSell by remember { mutableStateOf<FleetUnit?>(null) }
    var showCheckDConfirm by remember { mutableStateOf<FleetUnit?>(null) }
    var pendingCheckA by remember { mutableStateOf<FleetUnit?>(null) }
    var pendingRepair by remember { mutableStateOf<FleetUnit?>(null) }

    BackHandler(enabled = view != GarageView.HUB) {
        view = when (view) {
            GarageView.DETAILS -> GarageView.LIST
            else -> GarageView.HUB
        }
    }

    Crossfade(
        targetState = view,
        label = "garage_tier_switch",
        modifier = modifier
            .fillMaxSize()
            .gameCockpitBackground(activeDiv.accent),
    ) { currentView ->
        when (currentView) {
            GarageView.HUB -> GarageHubLanding(
                uiState = uiState,
                divisionFleet = divisionFleet,
                onOpenList = { view = GarageView.LIST },
                onOpenShop = onOpenShop,
                onOpenMaintenance = { view = GarageView.MAINTENANCE_BOOK },
                onOpenLivery = { view = GarageView.LIVERY_STUDIO },
            )

            GarageView.LIST -> GarageFleetTable(
                uiState = uiState,
                divisionFleet = divisionFleet,
                onBack = { view = GarageView.HUB },
                onSelectUnit = { id ->
                    selectedUnitId = id
                    view = GarageView.DETAILS
                },
                onOpenShop = onOpenShop,
            )

            GarageView.DETAILS -> {
                val activeList = if (divisionFleet.isNotEmpty()) divisionFleet else uiState.fleet
                val currentIdx = activeList.indexOfFirst { it.id == selectedUnitId }.coerceAtLeast(0)
                val unit = activeList.getOrNull(currentIdx)
                if (unit == null) {
                    view = GarageView.LIST
                } else {
                    GarageUnitDetails(
                        unit = unit,
                        gold = uiState.gold,
                        cash = uiState.cash,
                        canCycle = activeList.size > 1,
                        onPrevUnit = {
                            val prev = if (currentIdx == 0) activeList.lastIndex else currentIdx - 1
                            selectedUnitId = activeList[prev].id
                        },
                        onNextUnit = {
                            val next = (currentIdx + 1) % activeList.size
                            selectedUnitId = activeList[next].id
                        },
                        onBack = { view = GarageView.LIST },
                        onSchedule = onGoToContracts,
                        onOpenGps = { onInspectGps(unit.id) },
                        onCheckA = { pendingCheckA = unit },
                        onRequestCheckD = { showCheckDConfirm = unit },
                        onRestDriver = { onRestDriver(unit.id) },
                        onConfigure = { view = GarageView.LIVERY_STUDIO },
                        onRequestSell = { unitToSell = unit },
                    )
                }
            }

            GarageView.MAINTENANCE_BOOK -> GarageMaintenanceBook(
                uiState = uiState,
                divisionFleet = divisionFleet,
                onBack = { view = GarageView.HUB },
                onCheckA = { id ->
                    divisionFleet.firstOrNull { it.id == id }?.let { pendingCheckA = it }
                },
                onRequestCheckD = { showCheckDConfirm = it },
                onRepairFallback = { id ->
                    divisionFleet.firstOrNull { it.id == id }?.let { pendingRepair = it }
                },
            )

            GarageView.LIVERY_STUDIO -> GarageLiveryStudio(
                divisionFleet = divisionFleet.ifEmpty { uiState.fleet },
                initialUnitId = selectedUnitId,
                accent = activeDiv.accent,
                onBack = { view = GarageView.HUB },
                onSelectLivery = onUpdateLivery,
                onSelectConfig = onUpdateCargoConfig,
            )
        }
    }

    unitToSell?.let { unit ->
        AlertDialog(
            onDismissRequest = { unitToSell = null },
            containerColor = Color(0xFF0E182A),
            title = {
                Text(
                    "Sell ${unit.callsign}?",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    color = InkWhite,
                )
            },
            text = {
                Text(
                    "Fair resale value based on ${unit.conditionPct.toInt()}% condition: $${formatCompact(unit.resaleValue)}. This removes ${unit.modelName} from your fleet.",
                    color = InkSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSellUnit(unit.id)
                        unitToSell = null
                        view = GarageView.LIST
                    },
                ) {
                    Text("SELL FOR $${formatCompact(unit.resaleValue)}", color = CriticalCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { unitToSell = null }) {
                    Text("CANCEL", color = InkMuted)
                }
            },
        )
    }

    showCheckDConfirm?.let { unit ->
        val cashCost = (unit.effectivePurchasePrice * 0.095).roundToInt().toDouble()
        AlertDialog(
            onDismissRequest = { showCheckDConfirm = null },
            containerColor = Color(0xFF0E182A),
            title = {
                Text(
                    "Check D Overhaul — ${unit.callsign}",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    color = InkWhite,
                )
            },
            text = {
                Text(
                    "Full structural rebuild restores condition to 100%, resets age rating to 1.0/5, and refreshes crew readiness.\n\nPay $${formatCompact(cashCost)} cash or 15 Gold for instant workshop priority.",
                    color = InkSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCheckD(unit.id, true)
                        showCheckDConfirm = null
                    },
                ) {
                    Text("15 GOLD", color = Color(0xFFFFDF7A), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onCheckD(unit.id, false)
                        showCheckDConfirm = null
                    },
                ) {
                    Text("$${formatCompact(cashCost)}", color = SignalEmerald, fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    pendingCheckA?.let { unit ->
        val cost = ((unit.wearPct * when (unit.mode) {
            TransportMode.ROAD -> 95.0
            TransportMode.SEA -> 310.0
            TransportMode.AIR -> 460.0
        }) + 450.0).roundToInt().toDouble()
        ConfirmSpendDialog(
            title = "Confirm Check A",
            subtitle = "${unit.callsign} • ${unit.modelName}",
            confirmLabel = "Run Check A",
            accent = SignalEmerald,
            icon = Icons.Rounded.Build,
            cashDelta = -cost,
            currentCash = uiState.cash,
            details = listOf(
                SpendDetailLine("Current Wear", "${String.format(Locale.US, "%.1f", unit.wearPct)}%", HighwayAmber),
                SpendDetailLine("After Service", "2.5% wear (97.5% cond)", SignalEmerald),
            ),
            onConfirm = {
                pendingCheckA = null
                onCheckA(unit.id)
            },
            onDismiss = { pendingCheckA = null },
            confirmTestTag = "confirm_check_a_yes",
        )
    }

    pendingRepair?.let { unit ->
        val cost = ((100.0 - unit.conditionPct) * when (unit.mode) {
            TransportMode.ROAD -> 85.0
            TransportMode.SEA -> 280.0
            TransportMode.AIR -> 420.0
        } + if (unit.status == UnitStatus.BROKEN_DOWN) 2200.0 else 400.0).roundToInt().toDouble()
        ConfirmSpendDialog(
            title = "Confirm Repair",
            subtitle = "${unit.callsign} • Emergency / Bay Service",
            confirmLabel = "Pay & Repair",
            accent = CriticalCoral,
            icon = Icons.Rounded.Build,
            cashDelta = -cost,
            currentCash = uiState.cash,
            details = listOf(
                SpendDetailLine("Current Status", unit.status.label, CriticalCoral),
                SpendDetailLine("Condition After", if (unit.status == UnitStatus.BROKEN_DOWN) "88% (Resumes Trip)" else "100% (Bay Service)", SignalEmerald),
            ),
            onConfirm = {
                pendingRepair = null
                onRepairUnit(unit.id)
            },
            onDismiss = { pendingRepair = null },
            confirmTestTag = "confirm_repair_yes",
        )
    }
}

@Composable
private fun GarageHubLanding(
    uiState: MeridianUiState,
    divisionFleet: List<FleetUnit>,
    onOpenList: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenMaintenance: () -> Unit,
    onOpenLivery: () -> Unit,
) {
    val activeDiv = uiState.activeDivision
    val avgWear = if (divisionFleet.isEmpty()) 0.0 else divisionFleet.map { it.wearPct }.average()
    val alerts = divisionFleet.count { it.wearPct > 35.0 || it.status == UnitStatus.BROKEN_DOWN }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Playrion-style atmospheric Garage Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.9f),
        ) {
            MeridianAsyncImage(
                modelRes = activeDiv.imageRes,
                contentDescription = "${activeDiv.shortLabel} Garage",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x44050B16),
                            0.5f to Color(0x99060E1E),
                            1.0f to ObsidianCanvas,
                        ),
                    ),
            )
            // Gold accent stripe like Playrion top header
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(activeDiv.accent),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = when (activeDiv) {
                        TransportMode.ROAD -> "TRUCK GARAGE"
                        TransportMode.SEA -> "MARITIME DRYDOCK"
                        TransportMode.AIR -> "AIRCRAFT HANGAR"
                    },
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    letterSpacing = 1.4.sp,
                    color = InkWhite,
                )
                Text(
                    text = "${divisionFleet.size} UNITS  •  VALUE $${formatCompact(uiState.divisionBookValue)}  •  AVG WEAR ${String.format(Locale.US, "%.1f", avgWear)}%",
                    style = MonoSmall.copy(color = activeDiv.accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // 4 Iconic Playrion Garage Module Tiles (2×2 Grid tailored for portrait mobile)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GarageModuleTile(
                    title = "My Fleet",
                    subtitle = "${divisionFleet.size} owned",
                    icon = when (activeDiv) {
                        TransportMode.ROAD -> Icons.Rounded.LocalShipping
                        TransportMode.SEA -> Icons.Rounded.DirectionsBoat
                        TransportMode.AIR -> Icons.Rounded.Flight
                    },
                    accent = MaritimeCyan,
                    badge = if (divisionFleet.isNotEmpty()) "${divisionFleet.size}" else null,
                    testTagName = "garage_tile_my_fleet",
                    onClick = onOpenList,
                    modifier = Modifier.weight(1f),
                )
                GarageModuleTile(
                    title = "Acquisition",
                    subtitle = "Dealerships",
                    icon = Icons.Rounded.ShoppingBag,
                    accent = HighwayAmber,
                    badge = null,
                    testTagName = "garage_tile_acquisition",
                    onClick = onOpenShop,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GarageModuleTile(
                    title = "Maintenance",
                    subtitle = "Check A / D book",
                    icon = Icons.Rounded.MenuBook,
                    accent = SignalEmerald,
                    badge = if (alerts > 0) "$alerts!" else null,
                    badgeColor = CriticalCoral,
                    testTagName = "garage_tile_maintenance",
                    onClick = onOpenMaintenance,
                    modifier = Modifier.weight(1f),
                )
                GarageModuleTile(
                    title = "Livery & Bay",
                    subtitle = "Paint & cargo setup",
                    icon = Icons.Rounded.Palette,
                    accent = Color(0xFFB388FF),
                    badge = null,
                    testTagName = "garage_tile_livery",
                    onClick = onOpenLivery,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Quick Operational Summary Strip below tiles
        GameSectionStrip(
            title = "Division Readiness",
            accent = activeDiv.accent,
            trailing = "${divisionFleet.count { it.status == UnitStatus.IDLE }} IDLE",
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            MiniGarageStat("EN ROUTE", "${uiState.divisionActiveCount}", SignalEmerald)
            MiniGarageStat("DELIVERIES", "${uiState.divisionDeliveries}", InkWhite)
            MiniGarageStat("PROFIT", "$${formatCompact(uiState.divisionLifetimeProfit)}", if (uiState.divisionLifetimeProfit >= 0) SignalEmerald else CriticalCoral)
            MiniGarageStat("ALERTS", "$alerts", if (alerts > 0) CriticalCoral else InkMuted)
        }
    }
}

@Composable
private fun GarageModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    badge: String?,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
    badgeColor: Color = accent,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(148.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    0.0f to accent.copy(alpha = 0.24f),
                    0.65f to Color(0xFF10203A),
                    1.0f to Color(0xFF0A1426),
                ),
            )
            .border(1.5.dp, accent.copy(alpha = 0.55f), shape)
            .clickable(onClick = onClick)
            .testTag(testTagName),
    ) {
        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(
                    text = badge,
                    style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x66060C18))
                    .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(32.dp),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFFE2ECF7), Color(0xFFB1C4D9))),
                        )
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = title,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = InkDark,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun GarageFleetTable(
    uiState: MeridianUiState,
    divisionFleet: List<FleetUnit>,
    onBack: () -> Unit,
    onSelectUnit: (String) -> Unit,
    onOpenShop: () -> Unit,
) {
    val activeDiv = uiState.activeDivision
    var search by remember { mutableStateOf("") }
    var hubFilter by remember { mutableStateOf("ALL") }
    var sortBy by remember { mutableStateOf(FleetSort.NAME) }

    val availableHubs = listOf("ALL") + divisionFleet.map { it.currentHubCode }.distinct().sorted()
    val filtered = divisionFleet
        .filter { u ->
            (hubFilter == "ALL" || u.currentHubCode == hubFilter) &&
                (search.isBlank() || u.callsign.contains(search, true) || u.modelName.contains(search, true))
        }
        .let { list ->
            when (sortBy) {
                FleetSort.NAME -> list.sortedBy { it.modelName }
                FleetSort.WEAR -> list.sortedByDescending { it.wearPct }
                FleetSort.PROFIT -> list.sortedByDescending { it.lifetimeProfit }
                FleetSort.USE -> list.sortedByDescending { it.utilizationPct }
            }
        }

    Column(modifier = Modifier.fillMaxSize()) {
        // Playrion Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A1629))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("fleet_list_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to garage", tint = InkWhite)
            }
            Text(
                text = "${activeDiv.shortLabel} FLEET LIST (${filtered.size})",
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                color = InkWhite,
            )
            IconButton(onClick = onOpenShop, modifier = Modifier.testTag("fleet_list_buy")) {
                Icon(Icons.Rounded.ShoppingBag, contentDescription = "Buy vehicle", tint = HighwayAmber)
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(activeDiv.accent))

        // Column Header Strip (mirrors Playrion Screenshot 2)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF142A4A))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("MODEL / ID", style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.sp), modifier = Modifier.weight(1.65f))
            Text("HUB", style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.sp), modifier = Modifier.width(42.dp))
            Text("USE", style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.sp), modifier = Modifier.weight(1f))
            Text("WEAR", style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.sp), modifier = Modifier.width(48.dp))
            Spacer(Modifier.width(26.dp))
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("No vehicles match your filter.", color = InkSecondary)
                    GameActionButton(
                        text = "Open Dealerships",
                        accent = activeDiv.accent,
                        compact = true,
                        onClick = onOpenShop,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                itemsIndexed(filtered, key = { _, u -> u.id }) { idx, unit ->
                    val wearColor = when {
                        unit.wearPct < 18 -> SignalEmerald
                        unit.wearPct < 45 -> HighwayAmber
                        else -> CriticalCoral
                    }
                    val liveryColor = LIVERY_PRESETS.getOrElse(unit.liveryIndex) { LIVERY_PRESETS.first() }.second
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (idx % 2 == 0) Color(0xFF0B1424) else Color(0xFF101D33))
                            .clickable { onSelectUnit(unit.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("fleet_row_${unit.callsign}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Category / Livery Badge + Model / Callsign
                        Row(
                            modifier = Modifier.weight(1.65f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(liveryColor),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${unit.deliveriesCompleted + 1}",
                                    style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                )
                            }
                            Column {
                                Text(
                                    text = unit.modelName,
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = InkWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${unit.callsign} • ${unit.payloadTons.toInt()}t",
                                    style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                                    maxLines = 1,
                                )
                            }
                        }

                        // Hub Code
                        Text(
                            text = unit.currentHubCode,
                            style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            modifier = Modifier.width(42.dp),
                        )

                        // Utilization bar (Playrion green bar)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF060C18))
                                .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (unit.utilizationPct > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((unit.utilizationPct / 100f).coerceIn(0.08f, 1f))
                                        .height(16.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (unit.status == UnitStatus.BROKEN_DOWN) CriticalCoral else SignalEmerald),
                                )
                            }
                            Text(
                                text = "${unit.utilizationPct}%",
                                style = MonoSmall.copy(
                                    color = if (unit.utilizationPct > 45) InkDark else InkWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp,
                                ),
                                modifier = Modifier.align(Alignment.Center),
                            )
                        }

                        // Wear %
                        Text(
                            text = "${String.format(Locale.US, "%.1f", unit.wearPct)}%",
                            style = MonoSmall.copy(color = wearColor, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            modifier = Modifier.width(48.dp),
                        )

                        // Details Chevron
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF213B63))
                                .border(1.dp, StrongBorder, RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "View details",
                                tint = InkWhite,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.4f))
                }
            }
        }

        // Bottom Filter / Search / Sort Console Toolbar (mirrors Playrion bottom bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A1629))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search...", style = MonoSmall.copy(color = InkMuted, fontSize = 10.sp)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InkMuted, modifier = Modifier.size(16.dp)) },
                singleLine = true,
                textStyle = MonoSmall.copy(color = InkWhite, fontSize = 11.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activeDiv.accent,
                    unfocusedBorderColor = HairlineBorder,
                    focusedContainerColor = Color(0xFF060C18),
                    unfocusedContainerColor = Color(0xFF060C18),
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            )
            // Hub filter cycle pill
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF152946))
                    .border(1.dp, StrongBorder, RoundedCornerShape(10.dp))
                    .clickable {
                        val nextIdx = (availableHubs.indexOf(hubFilter) + 1) % availableHubs.size
                        hubFilter = availableHubs[nextIdx]
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(hubFilter, style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 10.sp))
            }
            // Sort cycle pill
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF152946))
                    .border(1.dp, activeDiv.accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .clickable {
                        val vals = FleetSort.entries
                        sortBy = vals[(vals.indexOf(sortBy) + 1) % vals.size]
                    }
                    .padding(horizontal = 9.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(Icons.Rounded.SwapVert, contentDescription = "Sort", tint = activeDiv.accent, modifier = Modifier.size(14.dp))
                Text(sortBy.label.substringBefore(" "), style = MonoSmall.copy(color = activeDiv.accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
            }
        }
    }
}

@Composable
private fun GarageUnitDetails(
    unit: FleetUnit,
    gold: Int,
    cash: Double,
    canCycle: Boolean,
    onPrevUnit: () -> Unit,
    onNextUnit: () -> Unit,
    onBack: () -> Unit,
    onSchedule: () -> Unit,
    onOpenGps: () -> Unit,
    onCheckA: () -> Unit,
    onRequestCheckD: () -> Unit,
    onRestDriver: () -> Unit,
    onConfigure: () -> Unit,
    onRequestSell: () -> Unit,
) {
    val liveryColor = LIVERY_PRESETS.getOrElse(unit.liveryIndex) { LIVERY_PRESETS.first() }.second
    val wearColor = when {
        unit.wearPct < 18 -> SignalEmerald
        unit.wearPct < 45 -> HighwayAmber
        else -> CriticalCoral
    }
    val checkACost = ((unit.wearPct * when (unit.mode) {
        TransportMode.ROAD -> 95.0
        TransportMode.SEA -> 310.0
        TransportMode.AIR -> 460.0
    }) + 450.0).roundToInt().toDouble()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Top Header Bar (Playrion "Vehicle details")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A1629))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("unit_detail_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkWhite)
            }
            Text(
                text = "VEHICLE DETAILS",
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                color = InkWhite,
            )
            Text(
                text = unit.currentHubCode,
                style = MonoMedium.copy(color = unit.mode.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                modifier = Modifier.padding(end = 12.dp),
            )
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(liveryColor))

        // Vehicle Showcase Stage with Prev/Next arrows
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp),
        ) {
            MeridianAsyncImage(
                modelRes = unit.mode.imageRes,
                contentDescription = unit.modelName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x88050B16),
                            0.65f to Color(0x44050B16),
                            1.0f to ObsidianCanvas,
                        ),
                    ),
            )
            // Identity bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(liveryColor)
                            .border(1.dp, Color.White, CircleShape),
                    )
                    Text(
                        text = "${unit.modelName} / ${unit.callsign}",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = InkWhite,
                    )
                }
                Text(
                    text = unit.status.label,
                    style = MonoSmall.copy(
                        color = if (unit.status == UnitStatus.BROKEN_DOWN) CriticalCoral else SignalEmerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                    ),
                )
            }

            if (canCycle) {
                IconButton(
                    onClick = onPrevUnit,
                    modifier = Modifier.align(Alignment.CenterStart).testTag("detail_prev_unit"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous vehicle", tint = InkWhite, modifier = Modifier.size(32.dp))
                }
                IconButton(
                    onClick = onNextUnit,
                    modifier = Modifier.align(Alignment.CenterEnd).testTag("detail_next_unit"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next vehicle", tint = InkWhite, modifier = Modifier.size(32.dp))
                }
            }
        }

        // Financial Performance Ledger (mirrors Playrion middle-left blue ledger)
        GameSectionStrip("Financial Ledger", accent = Color(0xFFFFDF7A), trailing = "${unit.deliveriesCompleted} RUNS")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0C182D))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            LedgerDetailRow("Purchase price", "$${formatCompact(unit.effectivePurchasePrice)}", Color(0xFFFFDF7A))
            LedgerDetailRow("Cumulative profit", "$${formatCompact(unit.lifetimeProfit)}", if (unit.lifetimeProfit >= 0) SignalEmerald else CriticalCoral)
            LedgerDetailRow("Cumulative maintenance", "$${formatCompact(unit.cumulativeMaintenanceCost)}", InkSecondary)
            LedgerDetailRow("Profitability", "${unit.profitabilityPct}%", if (unit.profitabilityPct >= 10) SignalEmerald else CriticalCoral)
            LedgerDetailRow("Odometer", "${String.format(Locale.US, "%,.0f", unit.odometerKm)} km", MaritimeCyan)
        }

        // Schedule & Live Ops Row (mirrors Playrion top-right Schedule + Flights buttons)
        GameSectionStrip("Schedule & Operations", accent = MaritimeCyan, trailing = "${unit.utilizationPct}% USED")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF060C18))
                    .border(1.dp, HairlineBorder, CircleShape),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((unit.utilizationPct / 100f).coerceIn(0f, 1f))
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(if (unit.status == UnitStatus.BROKEN_DOWN) CriticalCoral else SignalEmerald),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (unit.mode != TransportMode.AIR) {
                    GameSteelButton(
                        text = "Schedule",
                        icon = Icons.Rounded.CalendarMonth,
                        accent = MaritimeCyan,
                        onClick = onSchedule,
                        modifier = Modifier.weight(1f),
                    )
                }
                GameSteelButton(
                    text = "GPS Live",
                    icon = Icons.Rounded.FlightTakeoff,
                    accent = unit.mode.accent,
                    onClick = onOpenGps,
                    modifier = Modifier.weight(1f),
                )
            }
            if (unit.mode == TransportMode.AIR) {
                Text(
                    text = "Aircraft slot scheduling will be unlocked in a future update.",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp),
                )
            }
        }

        // Wear, Age Rating, Incidents & Check A / Check D Bay
        GameSectionStrip("Wear & Maintenance Bay", accent = wearColor, trailing = "INCIDENTS (${unit.incidentsCount})")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0C182D))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MiniGarageStat("WEAR", "${String.format(Locale.US, "%.2f", unit.wearPct)}%", wearColor)
                MiniGarageStat("AGE RATING", "${String.format(Locale.US, "%.2f", unit.ageRating)}/5", if (unit.ageRating > 3.2) HighwayAmber else SignalEmerald)
                MiniGarageStat("CREW FATIGUE", "${unit.driverFatiguePct.toInt()}%", if (unit.driverFatiguePct > 75) CriticalCoral else MaritimeCyan)
                MiniGarageStat("INCIDENTS", "${unit.incidentsCount}", if (unit.incidentsCount > 0) CriticalCoral else SignalEmerald)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GameActionButton(
                    text = "Check A",
                    sublabel = "$${formatCompact(checkACost)}",
                    icon = Icons.Rounded.Build,
                    accent = SignalEmerald,
                    enabled = cash >= checkACost && unit.wearPct >= 1.0,
                    onClick = onCheckA,
                    testTagName = "check_a_button",
                    modifier = Modifier.weight(1f),
                )
                GameActionButton(
                    text = "Check D",
                    sublabel = "15 G or Cash",
                    icon = Icons.Rounded.Tune,
                    accent = Color(0xFFF5B82E),
                    enabled = gold >= 15 || cash >= unit.effectivePurchasePrice * 0.095,
                    onClick = onRequestCheckD,
                    testTagName = "check_d_button",
                    modifier = Modifier.weight(1f),
                )
            }
            if (unit.status == UnitStatus.IDLE) {
                GameSteelButton(
                    text = "Rest Crew (${unit.driverName})",
                    icon = Icons.Rounded.Hotel,
                    accent = MaritimeCyan,
                    onClick = onRestDriver,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Payload Configuration & Sell Footer (mirrors Playrion bottom-right panel)
        GameSectionStrip("Payload & Configuration", accent = Color(0xFFB388FF), trailing = unit.cargoConfig.uppercase())
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val activeLoad = unit.assignment?.payloadTons ?: 0.0
            LedgerDetailRow(
                "Payload capacity",
                "${String.format(Locale.US, "%.1f", activeLoad)} / ${String.format(Locale.US, "%.1f", unit.payloadTons)} t",
                InkWhite,
            )
            LedgerDetailRow("Bay setup", unit.cargoConfig, Color(0xFFB388FF))
            LedgerDetailRow("Resale value", "$${formatCompact(unit.resaleValue)}", HighwayAmber)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GameSteelButton(
                    text = "Configure",
                    icon = Icons.Rounded.Palette,
                    accent = Color(0xFFB388FF),
                    onClick = onConfigure,
                    modifier = Modifier.weight(1f),
                )
                GameActionButton(
                    text = "Sell",
                    sublabel = "$${formatCompact(unit.resaleValue)}",
                    icon = Icons.Rounded.Sell,
                    accent = CriticalCoral,
                    contentColor = InkWhite,
                    enabled = unit.status != UnitStatus.EN_ROUTE && unit.status != UnitStatus.DELAYED,
                    onClick = onRequestSell,
                    testTagName = "sell_unit_button",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun GarageMaintenanceBook(
    uiState: MeridianUiState,
    divisionFleet: List<FleetUnit>,
    onBack: () -> Unit,
    onCheckA: (String) -> Unit,
    onRequestCheckD: (FleetUnit) -> Unit,
    onRepairFallback: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A1629))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkWhite)
            }
            Text(
                text = "MAINTENANCE BOOK",
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                color = InkWhite,
            )
            Text("${uiState.gold} G", style = MonoSmall.copy(color = Color(0xFFFFDF7A), fontWeight = FontWeight.Bold), modifier = Modifier.padding(end = 12.dp))
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(SignalEmerald))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(divisionFleet.ifEmpty { uiState.fleet }, key = { _, u -> u.id }) { _, unit ->
                val wearColor = when {
                    unit.wearPct < 18 -> SignalEmerald
                    unit.wearPct < 45 -> HighwayAmber
                    else -> CriticalCoral
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0D192E))
                        .border(1.dp, wearColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("${unit.callsign} • ${unit.modelName}", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = InkWhite)
                            Text("Age ${String.format(Locale.US, "%.2f", unit.ageRating)}/5 • Incidents ${unit.incidentsCount}", style = MonoSmall.copy(color = InkSecondary, fontSize = 9.5.sp))
                        }
                        Text("WEAR ${String.format(Locale.US, "%.1f", unit.wearPct)}%", style = MonoMedium.copy(color = wearColor, fontWeight = FontWeight.Bold, fontSize = 12.sp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GameSteelButton(
                            text = "Check A",
                            accent = SignalEmerald,
                            onClick = { onCheckA(unit.id) },
                            modifier = Modifier.weight(1f),
                        )
                        GameActionButton(
                            text = "Check D",
                            sublabel = "15 G / Cash",
                            accent = Color(0xFFF5B82E),
                            compact = true,
                            onClick = { onRequestCheckD(unit) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (unit.status == UnitStatus.BROKEN_DOWN) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = CriticalCoral, modifier = Modifier.size(14.dp))
                            Text("Breakdown active — service immediately.", style = MonoSmall.copy(color = CriticalCoral, fontSize = 9.5.sp))
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { onRepairFallback(unit.id) }) {
                                Text("FIX NOW", color = CriticalCoral, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GarageLiveryStudio(
    divisionFleet: List<FleetUnit>,
    initialUnitId: String?,
    accent: Color,
    onBack: () -> Unit,
    onSelectLivery: (String, Int) -> Unit,
    onSelectConfig: (String, String) -> Unit,
) {
    var activeUnitId by remember { mutableStateOf(initialUnitId ?: divisionFleet.firstOrNull()?.id) }
    val unit = divisionFleet.firstOrNull { it.id == activeUnitId } ?: divisionFleet.firstOrNull()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A1629))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkWhite)
            }
            Text("LIVERY & BAY STUDIO", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp, color = InkWhite)
            Spacer(Modifier.size(48.dp))
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFFB388FF)))

        if (unit == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Buy a vehicle to customize livery.", color = InkMuted)
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Vehicle Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                divisionFleet.forEach { u ->
                    val sel = u.id == unit.id
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) accent else Color(0xFF13223A))
                            .clickable { activeUnitId = u.id }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            u.callsign,
                            style = MonoSmall.copy(color = if (sel) InkDark else InkWhite, fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }

            // Preview Stage with livery tint stripe
            val liveryColor = LIVERY_PRESETS.getOrElse(unit.liveryIndex) { LIVERY_PRESETS.first() }.second
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.9f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, liveryColor, RoundedCornerShape(16.dp)),
            ) {
                MeridianAsyncImage(
                    modelRes = unit.mode.imageRes,
                    contentDescription = unit.modelName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(liveryColor.copy(alpha = 0.88f), Color.Transparent)))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text("${unit.callsign}  •  ${LIVERY_PRESETS.getOrElse(unit.liveryIndex) { LIVERY_PRESETS.first() }.first}", style = MonoMedium.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 12.sp))
                }
            }

            GameSectionStrip("Paint Livery", accent = liveryColor)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LIVERY_PRESETS.forEachIndexed { idx, (name, color) ->
                    val selected = unit.liveryIndex == idx
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) color.copy(alpha = 0.2f) else Color(0xFF0E1A2F))
                            .border(if (selected) 1.5.dp else 1.dp, if (selected) color else HairlineBorder, RoundedCornerShape(12.dp))
                            .clickable { onSelectLivery(unit.id, idx) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(Modifier.size(22.dp).clip(CircleShape).background(color).border(1.dp, Color.White, CircleShape))
                            Text(name, fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, color = InkWhite, fontSize = 13.sp)
                        }
                        if (selected) Text("APPLIED", style = MonoSmall.copy(color = color, fontWeight = FontWeight.Bold))
                    }
                }
            }

            GameSectionStrip("Cargo Bay Configuration", accent = Color(0xFFB388FF))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CARGO_CONFIGS.forEach { cfg ->
                    val sel = unit.cargoConfig == cfg
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) Color(0xFFB388FF) else Color(0xFF0E1A2F))
                            .border(1.dp, if (sel) Color.White else HairlineBorder, RoundedCornerShape(10.dp))
                            .clickable { onSelectConfig(unit.id, cfg) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                    ) {
                        Text(cfg, style = MonoSmall.copy(color = if (sel) InkDark else InkWhite, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerDetailRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 12.sp))
        Text(value, style = MonoMedium.copy(color = valueColor, fontWeight = FontWeight.Bold, fontSize = 13.sp))
    }
}

@Composable
private fun MiniGarageStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp))
        Text(value, style = MonoLarge.copy(color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold))
    }
}
