package com.example.ui.screens

import com.example.R
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Badge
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
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import com.example.game.CabinOption
import com.example.game.ChassisConfig
import com.example.game.EngineOption
import com.example.game.EquipmentType
import com.example.game.FleetUnit
import com.example.game.MeridianUiState
import com.example.game.RealTrailerCatalog
import com.example.game.TankOption
import com.example.game.TireOption
import com.example.game.TransportMode
import com.example.game.TruckBuildConfig
import com.example.game.UnitStatus
import com.example.game.VehiclePhysics
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.media.MediaLibrary
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.ManufacturerLogoBadge
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.PlateStampDialog
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.TruckBlueprintStage
import com.example.ui.components.VEHICLE_LIVERY_DETAILS
import com.example.ui.components.VEHICLE_LIVERY_PRESETS
import com.example.ui.components.gameCockpitBackground
import com.example.ui.components.resolveLiveryAccent
import com.example.ui.components.studioRenderFor
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.ElevatedCard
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

private enum class GarageView {
    HUB,
    LIST,
    DETAILS,
    MAINTENANCE_BOOK,
    LIVERY_STUDIO,
}

private enum class WorkshopTab(val label: String) {
    TRAILER("TRAILER"),
    ENGINE("ENGINE HP"),
    CHASSIS("CHASSIS"),
    CAB_TANKS("CAB & TANKS"),
    TIRES("TIRES"),
    PAINT_PLATE("PAINT & PLATE"),
}

private enum class FleetSort(val label: String) {
    NAME("Name A-Z"),
    WEAR("Wear High"),
    PROFIT("Profit"),
    USE("Use %"),
}

private val LIVERY_PRESETS = VEHICLE_LIVERY_PRESETS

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
    onUpdateMechanics: (String, TruckBuildConfig) -> Unit,
    onRestDriver: (String) -> Unit,
    onInspectGps: (String) -> Unit,
    onGoToContracts: () -> Unit,
    onOpenShop: () -> Unit,
    onAttachTrailer: (String, String) -> Unit = { _, _ -> },
    onDetachTrailer: (String) -> Unit = {},
    onSellTrailer: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val activeDiv = uiState.activeDivision
    val divisionFleet = uiState.divisionFleet
    var view by remember { mutableStateOf(GarageView.HUB) }
    var selectedUnitId by remember { mutableStateOf<String?>(null) }
    var initialWorkshopTab by remember { mutableStateOf(WorkshopTab.TRAILER) }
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

    AnimatedContent(
        targetState = view,
        transitionSpec = com.example.ui.components.directionalSlideTransform(orderOf = { it.ordinal }, durationMs = 240),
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
                onOpenLivery = {
                    initialWorkshopTab = WorkshopTab.TRAILER
                    view = GarageView.LIVERY_STUDIO
                },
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
                        onUpdateLivery = { livIdx -> onUpdateLivery(unit.id, livIdx) },
                        onConfigure = {
                            initialWorkshopTab = WorkshopTab.TRAILER
                            view = GarageView.LIVERY_STUDIO
                        },
                        onOpenPaintStudio = {
                            initialWorkshopTab = WorkshopTab.PAINT_PLATE
                            view = GarageView.LIVERY_STUDIO
                        },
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
                initialTab = initialWorkshopTab,
                currentCash = uiState.cash,
                accent = activeDiv.accent,
                ownedTrailers = uiState.trailers,
                onBack = { view = GarageView.HUB },
                onUpdateMechanics = onUpdateMechanics,
                onAttachTrailer = onAttachTrailer,
                onDetachTrailer = onDetachTrailer,
                onSellTrailer = onSellTrailer,
                onOpenShop = onOpenShop,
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
                    imageRes = when (activeDiv) {
                        TransportMode.ROAD -> R.drawable.img_trailers_logistics_bay_1798679022697
                        TransportMode.SEA -> R.drawable.img_fleet_ship
                        TransportMode.AIR -> R.drawable.img_fleet_plane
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
                    imageRes = when (activeDiv) {
                        TransportMode.ROAD -> R.drawable.truck_volvo_fh16_studio_1798678369868
                        TransportMode.SEA -> R.drawable.img_fleet_ship
                        TransportMode.AIR -> R.drawable.img_fleet_plane
                    },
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
                    imageRes = R.drawable.part_engine_v8,
                    accent = SignalEmerald,
                    badge = if (alerts > 0) "$alerts!" else null,
                    badgeColor = CriticalCoral,
                    testTagName = "garage_tile_maintenance",
                    onClick = onOpenMaintenance,
                    modifier = Modifier.weight(1f),
                )
                GarageModuleTile(
                    title = "Workshop Bay",
                    subtitle = "Parts, paint & plates",
                    imageRes = R.drawable.part_chassis_frame,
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
    @androidx.annotation.DrawableRes imageRes: Int,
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
            .height(156.dp)
            .clip(shape)
            .background(Color(0xFF07111F))
            .border(1.4.dp, accent.copy(alpha = 0.60f), shape)
            .clickable(onClick = onClick)
            .testTag(testTagName),
    ) {
        // Full-bleed photorealistic studio image
        MeridianAsyncImage(
            modelRes = imageRes,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Rich dark bottom gradient scrim so typography pops effortlessly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x28050B16),
                        0.45f to Color(0x55060E1E),
                        0.76f to Color(0xCE060D1A),
                        1.0f to Color(0xF5040811),
                    ),
                ),
        )
        // Top metallic accent strip
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(3.dp)
                .background(
                    Brush.horizontalGradient(
                        0.0f to accent.copy(alpha = 0.2f),
                        0.5f to accent,
                        1.0f to accent.copy(alpha = 0.2f),
                    ),
                ),
        )

        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
                    .border(1.dp, Color(0xAAFFFFFF), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = badge,
                    style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFFEAF2FB), Color(0xFFB7CAE0))),
                    )
                    .padding(vertical = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = title.uppercase(Locale.US),
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    letterSpacing = 0.6.sp,
                    color = InkDark,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MonoSmall.copy(color = InkWhite.copy(alpha = 0.88f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                maxLines = 1,
            )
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
            val templatesById = remember { WorldCatalog.templates.associateBy { it.modelId } }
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
                    val tpl = templatesById[unit.templateId]
                    val liveryColor = resolveLiveryAccent(unit.liveryIndex, activeDiv.accent)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (idx % 2 == 0) Color(0xFF0B1424) else Color(0xFF101D33))
                            .clickable { onSelectUnit(unit.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("fleet_row_${unit.callsign}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Manufacturer Logo + Livery Ring + Model / Callsign
                        Row(
                            modifier = Modifier.weight(1.65f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ManufacturerLogoBadge(
                                manufacturerId = tpl?.manufacturerId,
                                size = 30.dp,
                                ringColor = liveryColor,
                            )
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
                                    text = "${unit.callsign} • ${unit.resolvedEquipment.shortLabel} • ${unit.payloadTons.toInt()}t",
                                    style = MonoSmall.copy(color = unit.resolvedEquipment.accent, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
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
    onUpdateLivery: (Int) -> Unit,
    onConfigure: () -> Unit,
    onOpenPaintStudio: () -> Unit,
    onRequestSell: () -> Unit,
) {
    val liveryPreset = VEHICLE_LIVERY_DETAILS.getOrElse(unit.liveryIndex) { VEHICLE_LIVERY_DETAILS.first() }
    val liveryColor = resolveLiveryAccent(unit.liveryIndex, unit.mode.accent)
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

    val tpl = WorldCatalog.templates.firstOrNull { it.modelId == unit.templateId }
    var showDetailXray by remember(unit.id, unit.mode) { mutableStateOf(unit.mode == TransportMode.ROAD) }
    val unitConfig = remember(unit) {
        TruckBuildConfig(
            equipmentType = unit.resolvedEquipment,
            chassis = unit.chassis,
            engine = unit.engine,
            cabin = unit.cabin,
            tank = unit.tank,
            tire = unit.tire,
            liveryIndex = unit.liveryIndex,
            plateNumber = unit.displayPlate,
        )
    }
    val unitSpecs = remember(unit, tpl) {
        if (tpl != null) VehiclePhysics.compute(tpl, unitConfig)
        else com.example.game.ComputedVehicleSpecs(
            totalPurchasePrice = unit.effectivePurchasePrice,
            payloadTons = unit.payloadTons,
            cruiseSpeedKmh = unit.cruiseSpeedKmh,
            fuelBurnPerKm = unit.fuelBurnPerKm,
            maxRangeKm = unit.maxRangeKm,
            upkeepPerHour = unit.upkeepPerHour,
            wearFactor = unit.wearFactor,
            fatigueFactor = unit.fatigueFactor,
            gripSafetyFactor = unit.gripSafetyFactor,
            horsepower = unit.engine.hp,
            torqueNm = unit.engine.torqueNm,
            gcwTons = unit.chassis.gcwLimitTons,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Top Header Bar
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

        // Vehicle Showcase Stage (Photorealistic Modular Rig Bay <-> 3D Studio Render)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(272.dp)
                .background(Color(0xFF040912)),
        ) {
            if (unit.mode == TransportMode.ROAD && showDetailXray) {
                TruckBlueprintStage(
                    config = unitConfig,
                    specs = unitSpecs,
                    manufacturerId = tpl?.manufacturerId ?: "volvo",
                    platePreview = unit.displayPlate,
                    isGovRegistered = unit.isGovRegistered,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 34.dp, bottom = 46.dp),
                )
            } else {
                MeridianAsyncImage(
                    modelRes = studioRenderFor(tpl?.manufacturerId, unit.mode),
                    contentDescription = unit.modelName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0x99050B16),
                                0.55f to Color(0x28050B16),
                                1.0f to ObsidianCanvas,
                            ),
                        ),
                )
            }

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
                    ManufacturerLogoBadge(
                        manufacturerId = tpl?.manufacturerId,
                        size = 24.dp,
                        ringColor = liveryColor,
                    )
                    Text(
                        text = "${unit.modelName} / ${unit.callsign}",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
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

            if (unit.mode == TransportMode.ROAD) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!showDetailXray) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = Color(0xFFF3F6FA),
                            border = BorderStroke(1.2.dp, Color(0xFF0F172A)),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .width(14.dp)
                                        .height(20.dp)
                                        .background(if (unit.isGovRegistered) Color(0xFF1D4ED8) else Color(0xFFD97706)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(if (unit.isGovRegistered) "EU" else "TR", color = Color.White, fontSize = 6.5.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Text(
                                    text = unit.displayPlate,
                                    color = Color(0xFF0F172A),
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }

                    Surface(
                        onClick = { showDetailXray = !showDetailXray },
                        shape = RoundedCornerShape(8.dp),
                        color = if (showDetailXray) MaritimeCyan.copy(alpha = 0.25f) else Color(0xCC060C18),
                        border = BorderStroke(1.dp, if (showDetailXray) MaritimeCyan else HairlineBorder),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Visibility,
                                contentDescription = "Toggle X-Ray CAD",
                                tint = if (showDetailXray) MaritimeCyan else InkWhite,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = if (showDetailXray) "3D STUDIO" else "RIG BAY",
                                style = MonoSmall.copy(
                                    color = if (showDetailXray) MaritimeCyan else InkWhite,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Quick 1-Tap Paint Booth Bar (live metallic cab repainting anytime — even en route!)
        if (unit.mode == TransportMode.ROAD) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF08101E))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "CAB PAINT · ${liveryPreset.name.uppercase(Locale.US)}",
                        style = MonoSmall.copy(
                            color = liveryColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.8.sp,
                        ),
                    )
                    Surface(
                        onClick = onOpenPaintStudio,
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF13223A),
                        border = BorderStroke(1.dp, Color(0xFFB388FF).copy(alpha = 0.55f)),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text(
                            text = "PAINT STUDIO",
                            style = MonoSmall.copy(
                                color = Color(0xFFB388FF),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VEHICLE_LIVERY_DETAILS.forEachIndexed { idx, preset ->
                        val isSel = unit.liveryIndex == idx
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        0.0f to preset.paintColor.copy(alpha = 0.82f),
                                        0.35f to Color.White.copy(alpha = 0.45f),
                                        0.62f to preset.paintColor,
                                        1.0f to Color(0xFF050810),
                                    ),
                                )
                                .border(
                                    width = if (isSel) 2.2.dp else 1.dp,
                                    color = if (isSel) Color.White else Color.White.copy(alpha = 0.28f),
                                    shape = CircleShape,
                                )
                                .clickable { onUpdateLivery(idx) }
                                .testTag("quick_paint_swatch_$idx"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (preset.isFactoryOem) {
                                Text(
                                    text = "OEM",
                                    style = MonoSmall.copy(
                                        color = InkWhite,
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = HairlineBorder)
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
            val driverMedia = remember(unit.driverName, unit.mode) {
                MediaLibrary.Drivers.resolve(unit.driverName, unit.mode)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF091222))
                    .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MeridianAsyncImage(
                    modelRes = driverMedia.portraitRes,
                    contentDescription = driverMedia.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, driverMedia.uniformAccent, CircleShape),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${driverMedia.displayName} • [${driverMedia.nationalityCode}]",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = InkWhite,
                    )
                    Text(
                        text = "${driverMedia.roleTitle} • ${driverMedia.licenseTier}",
                        style = MonoSmall.copy(color = driverMedia.uniformAccent, fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                    )
                }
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

        // Payload Configuration, Mechanical Spec & Sell Footer
        val unitEq = unit.resolvedEquipment
        GameSectionStrip("Mechanical Spec & Registry", accent = unitEq.accent, trailing = unitEq.shortLabel)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val activeLoad = unit.assignment?.payloadTons ?: 0.0
            LedgerDetailRow(
                "Payload capacity",
                "${String.format(Locale.US, "%.1f", activeLoad)} / ${String.format(Locale.US, "%.1f", unit.payloadTons)} t",
                InkWhite,
            )
            LedgerDetailRow("Trailer / Rig class", unitEq.displayName, unitEq.accent)
            if (unit.mode == TransportMode.ROAD) {
                LedgerDetailRow("Engine", "${unit.engine.displayName} (${unit.engine.torqueNm} Nm)", HighwayAmber)
                LedgerDetailRow("Chassis & Axles", "${unit.chassis.displayName} (GCW ${unit.chassis.gcwLimitTons.toInt()}t)", MaritimeCyan)
                LedgerDetailRow("Cabin & Fuel Tank", "${unit.cabin.shortLabel} • ${unit.tank.shortLabel} (${unit.maxRangeKm} km)", InkSecondary)
                LedgerDetailRow("Tires", unit.tire.displayName, unit.tire.rimAccent)
                LedgerDetailRow(
                    "Plate & Gov Status",
                    "${unit.displayPlate} • ${if (unit.isGovRegistered) "REGISTERED" else "TEMP (GOV PENDING)"}",
                    if (unit.isGovRegistered) SignalEmerald else HighwayAmber,
                )
            }
            LedgerDetailRow("Resale value", "$${formatCompact(unit.resaleValue)}", HighwayAmber)

            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GameSteelButton(
                    text = "Workshop",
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

        val maintenanceTemplatesById = remember { WorldCatalog.templates.associateBy { it.modelId } }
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
                val unitTpl = maintenanceTemplatesById[unit.templateId]
                val liveryColor = resolveLiveryAccent(unit.liveryIndex, unit.mode.accent)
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            ManufacturerLogoBadge(
                                manufacturerId = unitTpl?.manufacturerId,
                                size = 26.dp,
                                ringColor = liveryColor,
                            )
                            Column {
                                Text("${unit.callsign} • ${unit.modelName}", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = InkWhite)
                                Text("Age ${String.format(Locale.US, "%.2f", unit.ageRating)}/5 • Incidents ${unit.incidentsCount}", style = MonoSmall.copy(color = InkSecondary, fontSize = 9.5.sp))
                            }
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
    initialTab: WorkshopTab = WorkshopTab.TRAILER,
    currentCash: Double,
    accent: Color,
    ownedTrailers: List<com.example.game.OwnedTrailer> = emptyList(),
    onBack: () -> Unit,
    onUpdateMechanics: (String, TruckBuildConfig) -> Unit,
    onAttachTrailer: (String, String) -> Unit = { _, _ -> },
    onDetachTrailer: (String) -> Unit = {},
    onSellTrailer: (String) -> Unit = {},
    onOpenShop: () -> Unit = {},
) {
    var activeUnitId by remember { mutableStateOf(initialUnitId ?: divisionFleet.firstOrNull()?.id) }
    val unit = divisionFleet.firstOrNull { it.id == activeUnitId } ?: divisionFleet.firstOrNull()

    if (unit == null) {
        Column(modifier = Modifier.fillMaxSize().background(ObsidianCanvas)) {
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
                    "RIG & MECHANICS BAY",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                    color = InkWhite,
                )
                Spacer(Modifier.width(40.dp))
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Buy a vehicle to customize parts, livery, and plates.", color = InkMuted)
            }
        }
        return
    }

    val tpl = WorldCatalog.templates.firstOrNull { it.modelId == unit.templateId }
    val isMoving = unit.status == UnitStatus.EN_ROUTE || unit.status == UnitStatus.DELAYED
    var draftConfig by remember(unit.id, unit.resolvedEquipment, unit.chassis, unit.engine, unit.cabin, unit.tank, unit.tire, unit.liveryIndex, unit.plateNumber) {
        mutableStateOf(
            TruckBuildConfig(
                equipmentType = unit.resolvedEquipment,
                chassis = unit.chassis,
                engine = unit.engine,
                cabin = unit.cabin,
                tank = unit.tank,
                tire = unit.tire,
                liveryIndex = unit.liveryIndex,
                plateNumber = unit.displayPlate,
            ),
        )
    }
    val availableTabs = if (unit.mode == TransportMode.ROAD) {
        WorkshopTab.entries
    } else {
        listOf(WorkshopTab.TRAILER, WorkshopTab.PAINT_PLATE)
    }
    var activeWorkshopTab by remember(unit.mode, initialTab) {
        mutableStateOf(if (initialTab in availableTabs) initialTab else WorkshopTab.TRAILER)
    }
    var showXrayStage by remember(unit.mode) { mutableStateOf(unit.mode == TransportMode.ROAD) }
    var showPlateDialog by remember { mutableStateOf(false) }
    var showConfirmUpgrade by remember { mutableStateOf(false) }

    val previewSpecs = remember(tpl, draftConfig, unit.id) {
        if (tpl != null) VehiclePhysics.compute(tpl, draftConfig)
        else com.example.game.ComputedVehicleSpecs(
            totalPurchasePrice = unit.effectivePurchasePrice,
            payloadTons = unit.payloadTons,
            cruiseSpeedKmh = unit.cruiseSpeedKmh,
            fuelBurnPerKm = unit.fuelBurnPerKm,
            maxRangeKm = unit.maxRangeKm,
            upkeepPerHour = unit.upkeepPerHour,
            wearFactor = unit.wearFactor,
            fatigueFactor = unit.fatigueFactor,
            gripSafetyFactor = unit.gripSafetyFactor,
            horsepower = unit.engine.hp,
            torqueNm = unit.engine.torqueNm,
            gcwTons = unit.chassis.gcwLimitTons,
        )
    }

    val normalizedDraftPlate = VehiclePhysics.normalizePlate(draftConfig.plateNumber).ifBlank { unit.displayPlate }
    val swapCost = VehiclePhysics.workshopSwapCost(
        unit = unit,
        next = draftConfig.copy(plateNumber = normalizedDraftPlate),
    )
    val hasChanges = draftConfig.equipmentType != unit.resolvedEquipment ||
        draftConfig.liveryIndex != unit.liveryIndex ||
        (unit.mode == TransportMode.ROAD && (
            draftConfig.chassis != unit.chassis ||
                draftConfig.engine != unit.engine ||
                draftConfig.cabin != unit.cabin ||
                draftConfig.tank != unit.tank ||
                draftConfig.tire != unit.tire ||
                normalizedDraftPlate != unit.displayPlate
            ))
    val onlyPaintChange = hasChanges && swapCost <= 0.0
    val availableRigs = remember(unit.mode) { EquipmentType.forMode(unit.mode) }
    val liveryColor = resolveLiveryAccent(draftConfig.liveryIndex, accent)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
    ) {
        // === 1. FULL-BLEED WORKSHOP STAGE (3D STUDIO <-> X-RAY CAD) ===
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.43f),
        ) {
            if (unit.mode == TransportMode.ROAD && showXrayStage) {
                androidx.compose.runtime.key(unit.id, unit.isBobtail) {
                    TruckBlueprintStage(
                        config = draftConfig,
                        specs = previewSpecs,
                        manufacturerId = tpl?.manufacturerId ?: "volvo",
                        platePreview = normalizedDraftPlate,
                        isGovRegistered = unit.isGovRegistered,
                        initialDetached = unit.isBobtail,
                        onPlateClick = if (!isMoving) ({ showPlateDialog = true }) else null,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 82.dp, bottom = 32.dp),
                    )
                }
            } else {
                MeridianAsyncImage(
                    modelRes = studioRenderFor(tpl?.manufacturerId, unit.mode),
                    contentDescription = unit.modelName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Dramatic Workshop Vignette
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xCC040914),
                            0.32f to Color(0x18040914),
                            0.74f to Color(0x88040914),
                            1.0f to ObsidianCanvas,
                        ),
                    ),
            )

            // Top Floating HUD + Vehicle Switcher Pills
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(onClick = onBack) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xCC060C18))
                                    .border(1.dp, HairlineBorder, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkWhite, modifier = Modifier.size(18.dp))
                            }
                        }
                        ManufacturerLogoBadge(
                            manufacturerId = tpl?.manufacturerId,
                            size = 24.dp,
                            ringColor = liveryColor,
                        )
                        Column {
                            Text(
                                text = "TUNING & MECHANICS BAY",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                letterSpacing = 1.sp,
                                color = InkWhite,
                            )
                            Text(
                                text = "${unit.callsign} • ${unit.modelName}",
                                style = MonoSmall.copy(color = liveryColor, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(end = 6.dp),
                    ) {
                        if (unit.mode == TransportMode.ROAD) {
                            Surface(
                                onClick = { showXrayStage = !showXrayStage },
                                shape = RoundedCornerShape(8.dp),
                                color = if (showXrayStage) MaritimeCyan.copy(alpha = 0.25f) else Color(0xCC060C18),
                                border = BorderStroke(1.dp, if (showXrayStage) MaritimeCyan else HairlineBorder),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Visibility,
                                        contentDescription = "Toggle X-Ray CAD",
                                        tint = if (showXrayStage) MaritimeCyan else InkWhite,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = if (showXrayStage) "3D STUDIO" else "RIG BAY",
                                        style = MonoSmall.copy(
                                            color = if (showXrayStage) MaritimeCyan else InkWhite,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                }
                            }
                        }
                        Text(
                            text = "$${formatCompact(currentCash)}",
                            style = MonoMedium.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xCC060A12))
                                .border(1.dp, SignalEmerald.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }
                }

                // Owned Vehicle Switcher Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    divisionFleet.forEach { u ->
                        val sel = u.id == unit.id
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { activeUnitId = u.id },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${u.callsign} • ${u.resolvedEquipment.shortLabel}",
                                style = MonoSmall.copy(
                                    color = if (sel) InkDark else InkWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) accent else Color(0xBB08101E))
                                    .border(1.dp, if (sel) Color.White.copy(alpha = 0.65f) else HairlineBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }

            // Bottom Stage Identity & Clickable Plate Stamp Overlay
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (isMoving) {
                        Text(
                            text = "EN ROUTE — PAINT ONLY (PARTS LOCKED)",
                            style = MonoSmall.copy(
                                color = CriticalCoral,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CriticalCoral.copy(alpha = 0.18f))
                                .border(1.dp, CriticalCoral.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = if (unit.mode == TransportMode.ROAD) {
                            "${draftConfig.engine.hp} HP • ${draftConfig.chassis.shortLabel} • ${draftConfig.equipmentType.shortLabel}"
                        } else {
                            "${unit.modelName} • ${draftConfig.equipmentType.shortLabel}"
                        },
                        style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 10.5.sp),
                    )
                }

                if (unit.mode == TransportMode.ROAD && !showXrayStage) {
                    Surface(
                        onClick = { if (!isMoving) showPlateDialog = true },
                        shape = RoundedCornerShape(5.dp),
                        color = Color(0xFFF3F6FA),
                        border = BorderStroke(1.5.dp, Color(0xFF0F172A)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("workshop_plate_badge"),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(22.dp)
                                    .background(if (unit.isGovRegistered) Color(0xFF1D4ED8) else Color(0xFFD97706)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(if (unit.isGovRegistered) "EU" else "TR", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Text(
                                text = normalizedDraftPlate,
                                color = Color(0xFF0F172A),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }

        // === 2. LIVE TELEMETRY DIFF CONSOLE (Cockpit HUD Strip) ===
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF070E1A))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            WorkshopTelemetryDelta(
                label = "PAYLOAD",
                value = "${previewSpecs.payloadTons.toInt()}t",
                delta = previewSpecs.payloadTons - unit.payloadTons,
                accent = SignalEmerald,
            )
            WorkshopTelemetryDelta(
                label = "CRUISE",
                value = "${previewSpecs.cruiseSpeedKmh.roundToInt()} km/h",
                delta = previewSpecs.cruiseSpeedKmh - unit.cruiseSpeedKmh,
                accent = MaritimeCyan,
            )
            WorkshopTelemetryDelta(
                label = "RANGE",
                value = "${previewSpecs.maxRangeKm} km",
                delta = (previewSpecs.maxRangeKm - unit.maxRangeKm).toDouble(),
                accent = HighwayAmber,
            )
            WorkshopTelemetryDelta(
                label = "WEAR / GRIP",
                value = "${(previewSpecs.wearFactor * 100).roundToInt()}% / ${(previewSpecs.gripSafetyFactor * 100).roundToInt()}%",
                delta = 0.0,
                accent = Color(0xFFB388FF),
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))

        // === 3. COMPONENT CATEGORY TABS ===
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF070F1B))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            availableTabs.forEach { tab ->
                val active = activeWorkshopTab == tab
                Surface(
                    onClick = { activeWorkshopTab = tab },
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) Color(0xFFB388FF).copy(alpha = 0.22f) else ElevatedCard,
                    border = BorderStroke(1.dp, if (active) Color(0xFFB388FF) else HairlineBorder),
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text(
                        tab.label,
                        color = if (active) Color(0xFFB388FF) else InkSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
            }
        }

        // === 4. HORIZONTAL TUNING BAY CAROUSEL (GamePartTiles) ===
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.28f)
                .background(ObsidianCanvas),
        ) {
            when (activeWorkshopTab) {
                WorkshopTab.TRAILER -> {
                    val spareTrailers = remember(ownedTrailers) {
                        ownedTrailers.filter { it.hitchedToUnitId == null }
                    }
                    var selectedYardTrailer by remember { mutableStateOf<com.example.game.OwnedTrailer?>(null) }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Quick Detach / Bobtail status tile for Road tractors
                        if (unit.mode == TransportMode.ROAD) {
                            item(key = "bobtail_action") {
                                GamePartTile(
                                    badge = if (unit.isBobtail) "TRACTOR ONLY" else "FIFTH-WHEEL",
                                    title = if (unit.isBobtail) "Bobtail Active" else "Detach Trailer",
                                    metric = if (unit.isBobtail) "No trailer hitched" else "Park at ${unit.currentHubCode} yard",
                                    sub = if (unit.isBobtail) "Tap any spare or dealer trailer below to hitch." else "Keep your trailer saved in your Trailer Yard.",
                                    priceTag = if (unit.isBobtail) "BOBTAIL" else "DETACH",
                                    accent = if (unit.isBobtail) HighwayAmber else MaritimeCyan,
                                    selected = unit.isBobtail,
                                    thumbnailRes = null,
                                    onClick = {
                                        if (!isMoving && !unit.isBobtail) {
                                            onDetachTrailer(unit.id)
                                        }
                                    },
                                )
                            }
                        }

                        // Owned Spare Trailers in Player's Trailer Yard (Free Hitch at same hub!)
                        if (unit.mode == TransportMode.ROAD && spareTrailers.isNotEmpty()) {
                            items(spareTrailers, key = { "yard_${it.id}" }) { tr ->
                                val sameHub = tr.currentHubCode == unit.currentHubCode
                                val transferFee = if (sameHub) 0.0 else {
                                    (com.example.game.WorldCatalog.distanceKm(tr.currentHubCode, unit.currentHubCode) * 0.75)
                                        .roundToInt().toDouble().coerceIn(350.0, 2_500.0)
                                }
                                val trSprite = com.example.media.RigSpriteLibrary.resolveTrailer(tr.equipmentType)
                                GamePartTile(
                                    badge = "YARD • ${tr.code} @ ${tr.currentHubCode}",
                                    title = tr.equipmentType.displayName,
                                    metric = "${tr.conditionPct.toInt()}% cond • Resale $${formatCompact(tr.resaleValue)}",
                                    sub = if (sameHub) "Parked at this hub — hitch for free or sell." else "Located at ${tr.currentHubCode} — move fee applies.",
                                    priceTag = if (sameHub) "FREE HITCH" else "MOVE $${formatCompact(transferFee)}",
                                    accent = SignalEmerald,
                                    selected = false,
                                    thumbnailRes = trSprite?.drawableRes,
                                    thumbnailFit = true,
                                    onClick = { if (!isMoving) selectedYardTrailer = tr },
                                )
                            }
                        }

                        // Dealer Upfit / Buy New Trailer options
                        items(availableRigs, key = { it.name }) { eq ->
                            val isCurrent = !unit.isBobtail && unit.resolvedEquipment == eq
                            val spec = RealTrailerCatalog.specFor(eq)
                            val trSprite = com.example.media.RigSpriteLibrary.resolveTrailer(eq)
                            GamePartTile(
                                badge = spec?.oemName?.uppercase(Locale.US) ?: eq.shortLabel,
                                title = eq.displayName,
                                metric = "${spec?.axleSpec ?: eq.shortLabel} • ${"%.2f".format(eq.rateBonus)}× rate",
                                sub = eq.tagline,
                                priceTag = if (isCurrent) "HITCHED" else "$${formatCompact(eq.upfitCost)}",
                                accent = eq.accent,
                                selected = draftConfig.equipmentType == eq,
                                thumbnailRes = trSprite?.drawableRes,
                                thumbnailFit = true,
                                onClick = { if (!isMoving) draftConfig = draftConfig.copy(equipmentType = eq) },
                            )
                        }

                        // Shortcut to buy standalone trailers in Dealership
                        if (unit.mode == TransportMode.ROAD) {
                            item(key = "buy_standalone_shortcut") {
                                GamePartTile(
                                    badge = "DEALERSHIP",
                                    title = "Trailer Store",
                                    metric = "Buy standalone trailers",
                                    sub = "Deliver spare trailers to any owned hub yard.",
                                    priceTag = "OPEN STORE",
                                    accent = SignalEmerald,
                                    selected = false,
                                    thumbnailRes = null,
                                    onClick = onOpenShop,
                                )
                            }
                        }
                    }

                    selectedYardTrailer?.let { yardTr ->
                        val sameHub = yardTr.currentHubCode == unit.currentHubCode
                        val moveFee = if (sameHub) 0.0 else {
                            (com.example.game.WorldCatalog.distanceKm(yardTr.currentHubCode, unit.currentHubCode) * 0.75)
                                .roundToInt().toDouble().coerceIn(350.0, 2_500.0)
                        }
                        AlertDialog(
                            onDismissRequest = { selectedYardTrailer = null },
                            containerColor = Color(0xFF0E182A),
                            title = {
                                Text(
                                    text = "${yardTr.code} • ${yardTr.equipmentType.shortLabel}",
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.Bold,
                                    color = InkWhite,
                                )
                            },
                            text = {
                                Text(
                                    text = "Parked at ${yardTr.currentHubCode} yard (${yardTr.conditionPct.toInt()}% condition).\n\n" +
                                        if (sameHub) {
                                            "Hitch to ${unit.callsign} for FREE (your previous trailer will stay safely parked at ${unit.currentHubCode})."
                                        } else {
                                            "Reposition from ${yardTr.currentHubCode} to ${unit.currentHubCode} ($${formatCompact(moveFee)}) and hitch to ${unit.callsign}."
                                        },
                                    color = InkSecondary,
                                    fontSize = 13.sp,
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        selectedYardTrailer = null
                                        onAttachTrailer(unit.id, yardTr.id)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald, contentColor = InkDark),
                                ) {
                                    Text(if (sameHub) "HITCH FREE" else "MOVE & HITCH", fontWeight = FontWeight.ExtraBold)
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = {
                                        selectedYardTrailer = null
                                        onSellTrailer(yardTr.id)
                                    },
                                ) {
                                    Text("SELL $${formatCompact(yardTr.resaleValue)}", color = CriticalCoral, fontWeight = FontWeight.Bold)
                                }
                            },
                        )
                    }
                }

                WorkshopTab.ENGINE -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(EngineOption.entries, key = { it.name }) { eng ->
                            val isCurrent = eng == unit.engine
                            val fee = if (isCurrent) 0.0 else (eng.cost - unit.engine.cost).coerceAtLeast(0.0) + 1_800.0
                            val spdSign = if (eng.speedBonusKmh >= 0) "+" else ""
                            GamePartTile(
                                badge = "${eng.hp} HP • ${eng.shortLabel}",
                                title = eng.displayName,
                                metric = "${eng.torqueNm} Nm • $spdSign${eng.speedBonusKmh.toInt()} km/h",
                                sub = "Burn ${(eng.fuelFactor * 100).roundToInt()}% • ${eng.engineeringNote}",
                                priceTag = if (isCurrent) "INSTALLED" else "$${formatCompact(fee)}",
                                accent = HighwayAmber,
                                selected = draftConfig.engine == eng,
                                thumbnailRes = com.example.media.MediaLibrary.Parts.forEngine(eng).previewRes,
                                onClick = { if (!isMoving) draftConfig = draftConfig.copy(engine = eng) },
                            )
                        }
                    }
                }

                WorkshopTab.CHASSIS -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(ChassisConfig.entries, key = { it.name }) { ch ->
                            val isCurrent = ch == unit.chassis
                            val fee = if (isCurrent) 0.0 else (ch.cost - unit.chassis.cost).coerceAtLeast(0.0) + 2_200.0
                            GamePartTile(
                                badge = ch.shortLabel,
                                title = ch.displayName,
                                metric = "GCW ${ch.gcwLimitTons.toInt()}t • +${ch.payloadBonusTons.toInt()}t",
                                sub = "Wear ${(ch.wearFactor * 100).roundToInt()}% • Grip ${ch.tractionRating}",
                                priceTag = if (isCurrent) "INSTALLED" else "$${formatCompact(fee)}",
                                accent = ch.accent,
                                selected = draftConfig.chassis == ch,
                                thumbnailRes = com.example.media.MediaLibrary.Parts.forChassis(ch).previewRes,
                                onClick = { if (!isMoving) draftConfig = draftConfig.copy(chassis = ch) },
                            )
                        }
                    }
                }

                WorkshopTab.CAB_TANKS -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(CabinOption.entries, key = { "cab_${it.name}" }) { cab ->
                            val isCurrent = cab == unit.cabin
                            val fee = if (isCurrent) 0.0 else (cab.cost - unit.cabin.cost).coerceAtLeast(0.0) + 1_400.0
                            GamePartTile(
                                badge = "CAB • ${cab.sleeperBunks} BUNK",
                                title = cab.displayName,
                                metric = "Fatigue ${(cab.fatigueFactor * 100).roundToInt()}% • Aero ${(cab.aeroFuelFactor * 100).roundToInt()}%",
                                sub = cab.engineeringNote,
                                priceTag = if (isCurrent) "INSTALLED" else "$${formatCompact(fee)}",
                                accent = SignalEmerald,
                                selected = draftConfig.cabin == cab,
                                thumbnailRes = com.example.media.MediaLibrary.Parts.forCabin(cab).previewRes,
                                onClick = { if (!isMoving) draftConfig = draftConfig.copy(cabin = cab) },
                            )
                        }
                        items(TankOption.entries, key = { "tnk_${it.name}" }) { tnk ->
                            val isCurrent = tnk == unit.tank
                            val fee = if (isCurrent) 0.0 else (tnk.cost - unit.tank.cost).coerceAtLeast(0.0) + 650.0
                            GamePartTile(
                                badge = "FUEL TANK",
                                title = tnk.displayName,
                                metric = "${tnk.liters} Liters Diesel Reserve",
                                sub = tnk.engineeringNote,
                                priceTag = if (isCurrent) "INSTALLED" else "$${formatCompact(fee)}",
                                accent = HighwayAmber,
                                selected = draftConfig.tank == tnk,
                                thumbnailRes = com.example.media.MediaLibrary.Parts.forTank(tnk).previewRes,
                                onClick = { if (!isMoving) draftConfig = draftConfig.copy(tank = tnk) },
                            )
                        }
                    }
                }

                WorkshopTab.TIRES -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(TireOption.entries, key = { it.name }) { tir ->
                            val isCurrent = tir == unit.tire
                            val fee = if (isCurrent) 0.0 else (tir.cost - unit.tire.cost).coerceAtLeast(0.0) + 900.0
                            GamePartTile(
                                badge = "TIRE • ${tir.shortLabel}",
                                title = tir.displayName,
                                metric = "Safety ${(tir.gripSafetyFactor * 100).roundToInt()}% • Burn ${(tir.rollingFuelFactor * 100).roundToInt()}%",
                                sub = tir.engineeringNote,
                                priceTag = if (isCurrent) "INSTALLED" else "$${formatCompact(fee)}",
                                accent = tir.rimAccent,
                                selected = draftConfig.tire == tir,
                                thumbnailRes = com.example.media.MediaLibrary.Parts.forTire(tir).previewRes,
                                onClick = { if (!isMoving) draftConfig = draftConfig.copy(tire = tir) },
                            )
                        }
                    }
                }

                WorkshopTab.PAINT_PLATE -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(VEHICLE_LIVERY_DETAILS.indices.toList(), key = { "liv_$it" }) { idx ->
                            val preset = VEHICLE_LIVERY_DETAILS[idx]
                            val cardAccent = if (preset.isFactoryOem) accent else preset.uiAccent
                            GamePartTile(
                                badge = if (preset.isFactoryOem) "OEM STOCK" else "CAB PAINT",
                                title = preset.name,
                                metric = preset.finishTag,
                                sub = when {
                                    unit.liveryIndex == idx -> "Current Coat"
                                    isMoving -> "Instant En-Route Repaint"
                                    else -> "Tap to Preview"
                                },
                                priceTag = if (preset.isFactoryOem) "OEM" else "FREE",
                                accent = cardAccent,
                                selected = draftConfig.liveryIndex == idx,
                                paintSwatch = preset.paintColor,
                                onClick = { draftConfig = draftConfig.copy(liveryIndex = idx) },
                            )
                        }
                        if (unit.mode == TransportMode.ROAD) {
                            item(key = "workshop_plate_tile") {
                                GamePartTile(
                                    badge = if (unit.isGovRegistered) "GOV REGISTERED" else "TRANSIT PLATE",
                                    title = normalizedDraftPlate,
                                    metric = if (isMoving) "Parked Required to Re-Stamp" else "Tap to Stamp New Plate",
                                    sub = "Permits unlock at Gov Center",
                                    priceTag = if (normalizedDraftPlate == unit.displayPlate) "CURRENT" else "$450",
                                    accent = HighwayAmber,
                                    selected = true,
                                    thumbnailRes = com.example.media.MediaLibrary.World.govCenter.imageRes,
                                    testTag = "workshop_plate_input",
                                    onClick = { if (!isMoving) showPlateDialog = true },
                                )
                            }
                        }
                    }
                }
            }
        }

        // === 5. BOTTOM DOCKED INSTALL / PAINT ACTION BAR ===
        HorizontalDivider(color = Color(0xFFB388FF).copy(alpha = 0.35f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF060C18))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (!hasChanges) "NO PENDING CHANGES"
                    else if (onlyPaintChange) "FREE COSMETIC REPAINT"
                    else "WORKSHOP REFIT FEE",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    if (!hasChanges) "${unit.callsign} • Ready"
                    else "$${formatCompact(swapCost)} • ${previewSpecs.payloadTons.toInt()}t • ${previewSpecs.cruiseSpeedKmh.roundToInt()} km/h",
                    style = MonoMedium.copy(
                        color = if (!hasChanges) InkSecondary else if (currentCash >= swapCost) SignalEmerald else CriticalCoral,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    ),
                )
            }
            GameActionButton(
                text = if (onlyPaintChange) "SAVE PAINT" else "INSTALL PARTS",
                sublabel = if (swapCost > 0.0) "$${formatCompact(swapCost)}" else "FREE",
                icon = Icons.Rounded.Build,
                accent = Color(0xFFB388FF),
                enabled = hasChanges && currentCash >= swapCost && (!isMoving || onlyPaintChange),
                onClick = {
                    if (onlyPaintChange) {
                        onUpdateMechanics(unit.id, draftConfig.copy(plateNumber = normalizedDraftPlate))
                    } else {
                        showConfirmUpgrade = true
                    }
                },
                testTagName = "workshop_apply_button",
                modifier = Modifier.width(156.dp),
            )
        }
    }

    if (showPlateDialog) {
        PlateStampDialog(
            initialPlate = normalizedDraftPlate,
            autoPlate = unit.displayPlate,
            feeNote = "Re-stamping incurs $450 tag fee",
            onApply = { stamped ->
                draftConfig = draftConfig.copy(plateNumber = stamped)
                showPlateDialog = false
            },
            onDismiss = { showPlateDialog = false },
        )
    }

    if (showConfirmUpgrade) {
        ConfirmSpendDialog(
            title = "Confirm Workshop Refit",
            subtitle = "${unit.callsign} • ${unit.modelName}",
            confirmLabel = "Install & Pay",
            accent = Color(0xFFB388FF),
            icon = Icons.Rounded.Tune,
            cashDelta = -swapCost,
            currentCash = currentCash,
            details = buildList {
                add(SpendDetailLine("Trailer", draftConfig.equipmentType.displayName, draftConfig.equipmentType.accent))
                if (unit.mode == TransportMode.ROAD) {
                    add(SpendDetailLine("Engine", "${draftConfig.engine.displayName} (${draftConfig.engine.hp} HP)", HighwayAmber))
                    add(SpendDetailLine("Chassis", "${draftConfig.chassis.displayName} (${draftConfig.chassis.gcwLimitTons.toInt()}t)", MaritimeCyan))
                    add(SpendDetailLine("Cabin & Tank", "${draftConfig.cabin.shortLabel} • ${draftConfig.tank.shortLabel}", InkWhite))
                    add(SpendDetailLine("Tires & Plate", "${draftConfig.tire.shortLabel} • $normalizedDraftPlate", SignalEmerald))
                    add(
                        SpendDetailLine(
                            "New Spec",
                            "${previewSpecs.payloadTons.toInt()}t • ${previewSpecs.cruiseSpeedKmh.roundToInt()} km/h • ${previewSpecs.maxRangeKm} km",
                            SignalEmerald,
                        ),
                    )
                }
            },
            onConfirm = {
                showConfirmUpgrade = false
                onUpdateMechanics(unit.id, draftConfig.copy(plateNumber = normalizedDraftPlate))
            },
            onDismiss = { showConfirmUpgrade = false },
            confirmTestTag = "confirm_workshop_refit_yes",
        )
    }
}

@Composable
private fun WorkshopTelemetryDelta(
    label: String,
    value: String,
    delta: Double,
    accent: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MonoMedium.copy(color = accent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold))
            if (kotlin.math.abs(delta) >= 0.5) {
                val up = delta > 0
                Text(
                    text = "${if (up) "+" else ""}${delta.roundToInt()}",
                    style = MonoSmall.copy(
                        color = if (up) SignalEmerald else CriticalCoral,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                )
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
