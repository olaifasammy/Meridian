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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreVert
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.game.DotAndRoadsideSystem
import com.example.game.DotStatus
import com.example.game.DriverPermit
import com.example.game.DriverProfile
import com.example.game.DriverSkillType
import com.example.game.EngineOption
import com.example.game.EquipmentType
import com.example.game.OperationalState
import com.example.game.FleetUnit
import com.example.game.MeridianUiState
import com.example.game.RealTrailerCatalog
import com.example.game.TankOption
import com.example.game.TireOption
import com.example.game.TransportMode
import com.example.game.TruckBuildConfig
import com.example.game.UnitStatus
import com.example.game.VehicleCompatibility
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
import com.example.ui.components.RadialArcGauge
import com.example.ui.components.ShowroomAbyss
import com.example.ui.components.ShowroomHairline
import com.example.ui.components.ShowroomHairlineStrong
import com.example.ui.components.ShowroomSpecItem
import com.example.ui.components.ShowroomSpotlightBackdrop
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.StudioCategoryTabBar
import com.example.ui.components.StudioCompactSpecBar
import com.example.ui.components.StudioOptionRow
import com.example.ui.components.StudioPaintAndPlatePanel
import com.example.ui.components.StudioSubSectionPills
import com.example.ui.components.TruckBlueprintStage
import com.example.ui.components.VEHICLE_LIVERY_DETAILS
import com.example.ui.components.VEHICLE_LIVERY_PRESETS
import com.example.ui.components.gameCockpitBackground
import com.example.ui.components.resolveLiveryAccent
import com.example.ui.components.studioRenderFor
import com.example.ui.components.studioRenderForModel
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
    TERMINALS_HUBS,
    HUBS_MARKET,
    HQ_FINANCE,
    REGULATION_DEPOT,
    DRIVERS_ACADEMY,
}

private enum class WorkshopTab(val label: String) {
    SETUP("SETUP"),
    POWER("POWER"),
    RIG_TIRES("RIG & TIRES"),
    PAINT_ID("PAINT & ID"),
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
    onUpgradeHub: (com.example.game.Hub) -> Unit = {},
    onBuyHubFuel: (com.example.game.Hub, Double) -> Unit = { _, _ -> },
    onBuildChargingStation: (com.example.game.Hub) -> Unit = {},
    onTakeLoan: (Double) -> Unit = {},
    onRepayLoan: (Double) -> Unit = {},
    onOpenBankLoan: (String, Double, Int) -> Unit = { _, _, _ -> },
    onRepayLoanFacility: (String, Double) -> Unit = { _, _ -> },
    onToggleLoanAutoPay: (String) -> Unit = {},
    onDepositSavings: (Double) -> Unit = {},
    onWithdrawSavings: (Double) -> Unit = {},
    onRegisterVehicle: (String, String?) -> Unit = { _, _ -> },
    onBuyPermit: (String, String, Double) -> Unit = { _, _, _ -> },
    onEnableBorderPreClearance: () -> Unit = {},
    onUnlockHub: (com.example.game.Hub) -> Unit = {},
    onOpenRoute: (String, String, TransportMode) -> Unit = { _, _, _ -> },
    onCloseRoute: (String) -> Unit = {},
    onGoToDispatch: (TransportMode) -> Unit = {},
    onRequestReset: () -> Unit = {},
    onInspectDriver: (String) -> Unit = {},
    onHireDriver: (String, String?) -> Unit = { _, _ -> },
    onRefreshHirePool: () -> Unit = {},
    onTrainDriverSkill: (String, DriverSkillType) -> Unit = { _, _ -> },
    onObtainDriverPermit: (String, DriverPermit) -> Unit = { _, _ -> },
    onRunSimulatorCamp: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val activeDiv = uiState.activeDivision
    val divisionFleet = uiState.divisionFleet
    var view by remember { mutableStateOf(GarageView.HUB) }
    var selectedUnitId by remember { mutableStateOf<String?>(null) }
    var initialWorkshopTab by remember { mutableStateOf(WorkshopTab.SETUP) }
    var unitToSell by remember { mutableStateOf<FleetUnit?>(null) }
    var showCheckDConfirm by remember { mutableStateOf<FleetUnit?>(null) }
    var pendingCheckA by remember { mutableStateOf<FleetUnit?>(null) }
    var pendingRepair by remember { mutableStateOf<FleetUnit?>(null) }

    BackHandler(enabled = view != GarageView.HUB) {
        view = when (view) {
            GarageView.DETAILS -> GarageView.LIST
            GarageView.HUBS_MARKET -> GarageView.TERMINALS_HUBS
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
                    initialWorkshopTab = WorkshopTab.SETUP
                    view = GarageView.LIVERY_STUDIO
                },
                onOpenTerminals = { view = GarageView.TERMINALS_HUBS },
                onOpenFinance = { view = GarageView.HQ_FINANCE },
                onOpenRegulation = { view = GarageView.REGULATION_DEPOT },
                onOpenCrewAcademy = { view = GarageView.DRIVERS_ACADEMY },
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
                val activeList = divisionFleet
                val currentIdx = activeList.indexOfFirst { it.id == selectedUnitId }.coerceAtLeast(0)
                val unit = activeList.getOrNull(currentIdx)
                if (unit == null) {
                    view = GarageView.LIST
                } else {
                    val unitDriver = uiState.driverForUnit(unit)
                    GarageUnitDetails(
                        unit = unit,
                        driverProfile = unitDriver,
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
                        onOpenMaintenance = { view = GarageView.MAINTENANCE_BOOK },
                        onRestDriver = { onRestDriver(unit.id) },
                        onInspectDriver = { unitDriver?.id?.let(onInspectDriver) },
                        onUpdateLivery = { livIdx -> onUpdateLivery(unit.id, livIdx) },
                        onConfigure = {
                            initialWorkshopTab = WorkshopTab.SETUP
                            view = GarageView.LIVERY_STUDIO
                        },
                        onOpenPaintStudio = {
                            initialWorkshopTab = WorkshopTab.PAINT_ID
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
                    uiState.fleet.firstOrNull { it.id == id }?.let { pendingCheckA = it }
                },
                onRequestCheckD = { showCheckDConfirm = it },
                onRepairFallback = { id ->
                    uiState.fleet.firstOrNull { it.id == id }?.let { pendingRepair = it }
                },
                onInspectUnit = { id ->
                    selectedUnitId = id
                    view = GarageView.DETAILS
                },
            )

            GarageView.LIVERY_STUDIO -> GarageLiveryStudio(
                divisionFleet = divisionFleet,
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

            GarageView.TERMINALS_HUBS -> OwnedTerminalsHubsScreen(
                uiState = uiState,
                onUpgradeHub = onUpgradeHub,
                onBuyHubFuel = { hubCode, liters ->
                    WorldCatalog.hubsByCode[hubCode]?.let { onBuyHubFuel(it, liters) }
                },
                onBuildChargingStation = { hubCode ->
                    WorldCatalog.hubsByCode[hubCode]?.let(onBuildChargingStation)
                },
                onOpenUnitDetails = { unitId ->
                    selectedUnitId = unitId
                    view = GarageView.DETAILS
                },
                onInspectDriver = onInspectDriver,
                onOpenBuyHubs = { view = GarageView.HUBS_MARKET },
                onBack = { view = GarageView.HUB },
            )

            GarageView.HUBS_MARKET -> Column(modifier = Modifier.fillMaxSize()) {
                HqSubHeader(
                    title = "Hubs & Route Network",
                    subtitle = "${uiState.unlockedHubCodes.size} OWNED HUBS • ${uiState.divisionOpenedRoutes.size} ROUTES OPEN",
                    accent = activeDiv.accent,
                    onBack = { view = GarageView.TERMINALS_HUBS },
                )
                HubsScreen(
                    uiState = uiState,
                    onUnlockHub = onUnlockHub,
                    onUpgradeHub = onUpgradeHub,
                    onOpenRoute = onOpenRoute,
                    onCloseRoute = onCloseRoute,
                    onGoToDispatch = onGoToDispatch,
                    modifier = Modifier.weight(1f),
                )
            }

            GarageView.HQ_FINANCE -> HqFinanceHubScreen(
                uiState = uiState,
                onOpenBankLoan = onOpenBankLoan,
                onRepayLoanFacility = onRepayLoanFacility,
                onToggleLoanAutoPay = onToggleLoanAutoPay,
                onDepositSavings = onDepositSavings,
                onWithdrawSavings = onWithdrawSavings,
                onRequestReset = onRequestReset,
                onBack = { view = GarageView.HUB },
            )

            GarageView.REGULATION_DEPOT -> RegulationDepotScreen(
                uiState = uiState,
                onRegisterVehicle = onRegisterVehicle,
                onBuyPermit = onBuyPermit,
                onEnableBorderPreClearance = onEnableBorderPreClearance,
                onBack = { view = GarageView.HUB },
            )

            GarageView.DRIVERS_ACADEMY -> DriversAcademyScreen(
                uiState = uiState,
                onInspectDriver = onInspectDriver,
                onHireDriver = onHireDriver,
                onRefreshHirePool = onRefreshHirePool,
                onTrainSkill = onTrainDriverSkill,
                onObtainPermit = onObtainDriverPermit,
                onRunSimulatorCamp = onRunSimulatorCamp,
                onBack = { view = GarageView.HUB },
            )
        }
    }

    unitToSell?.let { unit ->
        AlertDialog(
            onDismissRequest = { unitToSell = null },
            containerColor = Color(0xFF181D25),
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
            containerColor = Color(0xFF181D25),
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
    onOpenTerminals: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenRegulation: () -> Unit,
    onOpenCrewAcademy: () -> Unit,
) {
    val activeDiv = uiState.activeDivision
    val avgWear = if (divisionFleet.isEmpty()) 0.0 else divisionFleet.map { it.wearPct }.average()
    val alerts = divisionFleet.count { it.wearPct > 35.0 || it.status == UnitStatus.BROKEN_DOWN }
    val idleCount = divisionFleet.count { it.status == UnitStatus.IDLE }
    val govFlaggedCount = remember(divisionFleet, uiState.drivers) {
        divisionFleet.count { unit ->
            val dot = DotAndRoadsideSystem.evaluateDotStatus(unit, uiState.driverForUnit(unit))
            !unit.isGovRegistered || dot != DotStatus.COMPLIANT || unit.dotViolationsCount > 0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
    ) {
        // Slim mature Depot Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(98.dp),
        ) {
            MeridianAsyncImage(
                modelRes = activeDiv.imageRes,
                contentDescription = "${activeDiv.shortLabel} Depot",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x660E1218),
                            0.55f to Color(0xB811151C),
                            1.0f to ObsidianCanvas,
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(HairlineBorder),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = when (activeDiv) {
                        TransportMode.ROAD -> "TRUCK DEPOT"
                        TransportMode.SEA -> "MARITIME DRYDOCK"
                        TransportMode.AIR -> "AIRCRAFT HANGAR"
                    },
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 1.sp,
                    color = InkWhite,
                )
                Text(
                    text = "VALUE $${formatCompact(uiState.divisionBookValue)}  •  AVG WEAR ${String.format(Locale.US, "%.1f", avgWear)}%  •  ${uiState.divisionActiveCount} EN ROUTE",
                    style = MonoSmall.copy(color = activeDiv.accent, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Section 1: Fleet Operations
            Text(
                text = "FLEET OPERATIONS",
                style = MonoSmall.copy(
                    color = InkMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                ),
                modifier = Modifier.padding(horizontal = 2.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                GarageModuleTile(
                    title = "My Fleet",
                    subtitle = "Roster & specs",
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
                    title = "Dealerships",
                    subtitle = "Buy rigs & trailers",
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
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                GarageModuleTile(
                    title = "Maintenance",
                    subtitle = "Checks & repairs",
                    imageRes = R.drawable.part_engine_v8,
                    accent = SignalEmerald,
                    badge = if (alerts > 0) "$alerts due" else null,
                    badgeColor = CriticalCoral,
                    testTagName = "garage_tile_maintenance",
                    onClick = onOpenMaintenance,
                    modifier = Modifier.weight(1f),
                )
                GarageModuleTile(
                    title = "Workshop Bay",
                    subtitle = "Parts, paint & ID",
                    imageRes = R.drawable.img_parts_powertrain_studio_1798679022006,
                    accent = MaritimeCyan,
                    badge = null,
                    testTagName = "garage_tile_livery",
                    onClick = onOpenLivery,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(2.dp))

            // Section 2: Company HQ
            Text(
                text = "COMPANY HQ",
                style = MonoSmall.copy(
                    color = InkMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                ),
                modifier = Modifier.padding(horizontal = 2.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                GarageModuleTile(
                    title = "Terminals & Hubs",
                    subtitle = "Bases & fuel bays",
                    imageRes = R.drawable.img_terminal_hub_1798665311660,
                    accent = MaritimeCyan,
                    badge = "${uiState.unlockedHubCodes.size}",
                    testTagName = "hq_tile_terminals",
                    onClick = onOpenTerminals,
                    modifier = Modifier.weight(1f),
                )
                GarageModuleTile(
                    title = "Finance",
                    subtitle = "Ledger & loans",
                    imageRes = R.drawable.img_hq_finance_1798912986448,
                    accent = SignalEmerald,
                    badge = if (uiState.loanDebt > 0) "LOAN" else null,
                    badgeColor = HighwayAmber,
                    testTagName = "hq_tile_finance",
                    onClick = onOpenFinance,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                GarageModuleTile(
                    title = "Crew & Academy",
                    subtitle = "Hire, permits & skills",
                    imageRes = R.drawable.img_driver_crew_portrait_1798679020914,
                    accent = MaritimeCyan,
                    badge = "${uiState.drivers.size}",
                    testTagName = "hq_tile_crew_academy",
                    onClick = onOpenCrewAcademy,
                    modifier = Modifier.weight(1f),
                )
                GarageModuleTile(
                    title = "Regulation Depot",
                    subtitle = "Plates & DOT status",
                    imageRes = R.drawable.world_gov_center,
                    accent = HighwayAmber,
                    badge = if (govFlaggedCount > 0) "$govFlaggedCount due" else null,
                    badgeColor = CriticalCoral,
                    testTagName = "hq_tile_regulation",
                    onClick = onOpenRegulation,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(4.dp))

            // Compact non-repetitive Division Summary card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF141922))
                    .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1F2631))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "PERFORMANCE SUMMARY",
                        style = MonoSmall.copy(color = InkSecondary, fontWeight = FontWeight.Bold, fontSize = 8.5.sp, letterSpacing = 0.7.sp),
                    )
                    Text(
                        text = activeDiv.shortLabel.uppercase(Locale.US),
                        style = MonoSmall.copy(color = activeDiv.accent, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MiniGarageStat("IDLE UNITS", "$idleCount", if (idleCount > 0) HighwayAmber else InkMuted)
                    MiniGarageStat("DELIVERIES", "${uiState.divisionDeliveries}", InkWhite)
                    MiniGarageStat(
                        "NET PROFIT",
                        "$${formatCompact(uiState.divisionLifetimeProfit)}",
                        if (uiState.divisionLifetimeProfit >= 0) SignalEmerald else CriticalCoral,
                    )
                }
            }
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
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .height(98.dp)
            .clip(shape)
            .background(Color(0xFF141922))
            .border(1.dp, HairlineBorder, shape)
            .clickable(onClick = onClick)
            .testTag(testTagName),
    ) {
        MeridianAsyncImage(
            modelRes = imageRes,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Smooth matte graphite scrim for crisp legible text directly on photo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x380E1218),
                        0.45f to Color(0x9A11151C),
                        1.0f to Color(0xF00E1218),
                    ),
                ),
        )
        // Subtle 2dp accent hairline along top edge
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(2.dp)
                .background(accent.copy(alpha = 0.72f)),
        )

        if (badge != null) {
            val isAlert = badgeColor == CriticalCoral || badgeColor == HighwayAmber
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(if (isAlert) badgeColor else Color(0xCC141922))
                    .border(
                        width = 0.8.dp,
                        color = if (isAlert) badgeColor else accent.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(5.dp),
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = badge,
                    style = MonoSmall.copy(
                        color = if (isAlert) InkDark else InkWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp,
                    ),
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = InkWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MonoSmall.copy(
                        color = InkSecondary,
                        fontSize = 8.6.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = accent.copy(alpha = 0.85f),
                modifier = Modifier.size(16.dp),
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
                .background(Color(0xFF141922))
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
                .background(Color(0xFF1F2631))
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
                    val statusStripe = when (unit.effectiveOperationalState) {
                        OperationalState.BREAKDOWN, OperationalState.OVERSPEEDING -> CriticalCoral
                        OperationalState.DELAYED, OperationalState.CRAWLING, OperationalState.LOADING, OperationalState.OFFLOADING -> HighwayAmber
                        else -> if (unit.wearPct >= 45) CriticalCoral else SignalEmerald
                    }
                    val tpl = templatesById[unit.templateId]
                    val liveryColor = resolveLiveryAccent(unit.liveryIndex, activeDiv.accent)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (idx % 2 == 0) Color(0xFF141922) else Color(0xFF181D25))
                            .clickable { onSelectUnit(unit.id) }
                            .padding(end = 12.dp)
                            .testTag("fleet_row_${unit.callsign}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Subtle left operational status stripe
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(54.dp)
                                .background(statusStripe.copy(alpha = 0.85f)),
                        )
                        Spacer(Modifier.width(9.dp))

                        // Manufacturer Logo + Livery Ring + Model / Callsign
                        Row(
                            modifier = Modifier
                                .weight(1.65f)
                                .padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ManufacturerLogoBadge(
                                manufacturerId = tpl?.manufacturerId,
                                size = 30.dp,
                                ringColor = liveryColor,
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = unit.modelName,
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    color = InkWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${unit.callsign} • ${unit.resolvedEquipment.shortLabel} • ${unit.payloadTons.toInt()}t",
                                    style = MonoSmall.copy(color = InkMuted, fontSize = 8.8.sp, fontWeight = FontWeight.Medium),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        // Hub Code
                        Text(
                            text = unit.currentHubCode,
                            style = MonoSmall.copy(color = InkSecondary, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            modifier = Modifier.width(42.dp),
                        )

                        // Sleek utilization bar
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "${unit.utilizationPct}%",
                                style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0E1218)),
                            ) {
                                if (unit.utilizationPct > 0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth((unit.utilizationPct / 100f).coerceIn(0.06f, 1f))
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(if (unit.status == UnitStatus.BROKEN_DOWN) CriticalCoral else SignalEmerald),
                                    )
                                }
                            }
                        }

                        // Wear %
                        Text(
                            text = "${String.format(Locale.US, "%.1f", unit.wearPct)}%",
                            style = MonoSmall.copy(color = wearColor, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            modifier = Modifier.width(44.dp),
                        )

                        // Clean quiet chevron (no heavy button box)
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "View details",
                            tint = InkMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.55f), thickness = 0.7.dp)
                }
            }
        }

        // Bottom Filter / Search / Sort Console Toolbar (mirrors Playrion bottom bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141922))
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
                    focusedContainerColor = Color(0xFF11151C),
                    unfocusedContainerColor = Color(0xFF11151C),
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
                    .background(Color(0xFF232B38))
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
                    .background(Color(0xFF232B38))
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
    driverProfile: DriverProfile?,
    gold: Int,
    cash: Double,
    canCycle: Boolean,
    onPrevUnit: () -> Unit,
    onNextUnit: () -> Unit,
    onBack: () -> Unit,
    onSchedule: () -> Unit,
    onOpenGps: () -> Unit,
    onOpenMaintenance: () -> Unit,
    onRestDriver: () -> Unit,
    onInspectDriver: () -> Unit,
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

    var actionsMenuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141922))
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = unit.currentHubCode,
                    style = MonoMedium.copy(color = unit.mode.accent, fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
                )
                Box {
                    IconButton(
                        onClick = { actionsMenuOpen = true },
                        modifier = Modifier.testTag("unit_detail_more_menu"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Vehicle actions",
                            tint = InkWhite,
                        )
                    }
                    DropdownMenu(
                        expanded = actionsMenuOpen,
                        onDismissRequest = { actionsMenuOpen = false },
                        modifier = Modifier.background(Color(0xFF181D25)),
                    ) {
                        if (unit.status == UnitStatus.IDLE) {
                            DropdownMenuItem(
                                text = { Text("Rest Crew (${unit.driverName})", color = InkWhite, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Rounded.Hotel, contentDescription = null, tint = MaritimeCyan) },
                                onClick = {
                                    actionsMenuOpen = false
                                    onRestDriver()
                                },
                            )
                        }
                        if (unit.mode == TransportMode.ROAD) {
                            DropdownMenuItem(
                                text = { Text("Paint Studio", color = InkWhite, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null, tint = liveryColor) },
                                onClick = {
                                    actionsMenuOpen = false
                                    onOpenPaintStudio()
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Workshop & Upgrades", color = InkWhite, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaritimeCyan) },
                            onClick = {
                                actionsMenuOpen = false
                                onConfigure()
                            },
                        )
                        val canSell = unit.status != UnitStatus.EN_ROUTE && unit.status != UnitStatus.DELAYED
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Sell ($${formatCompact(unit.resaleValue)})",
                                    color = if (canSell) CriticalCoral else InkMuted,
                                    fontSize = 13.sp,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Sell,
                                    contentDescription = null,
                                    tint = if (canSell) CriticalCoral else InkMuted,
                                )
                            },
                            enabled = canSell,
                            onClick = {
                                actionsMenuOpen = false
                                onRequestSell()
                            },
                            modifier = Modifier.testTag("sell_unit_button"),
                        )
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(liveryColor))

        // Vehicle Showcase Stage (Photorealistic Modular Rig Bay <-> 3D Studio Render)
        // Identity & View Switch bar sits cleanly ABOVE the image so it NEVER overlaps DETACH / CAD controls
        val statusColor = when (unit.effectiveOperationalState) {
            OperationalState.BREAKDOWN, OperationalState.OVERSPEEDING -> CriticalCoral
            OperationalState.DELAYED, OperationalState.CRAWLING, OperationalState.LOADING, OperationalState.OFFLOADING -> HighwayAmber
            else -> SignalEmerald
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141922))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                ManufacturerLogoBadge(
                    manufacturerId = tpl?.manufacturerId,
                    size = 26.dp,
                    ringColor = liveryColor,
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = unit.modelName,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = unit.callsign,
                            style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        )
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Text(
                            text = unit.effectiveOperationalState.label,
                            style = MonoSmall.copy(color = statusColor, fontWeight = FontWeight.Bold, fontSize = 8.8.sp),
                        )
                    }
                }
            }

            if (unit.mode == TransportMode.ROAD) {
                // Clean 3D / BAY pill placed in the header bar so it NEVER overlays the bottom Detach bar
                Surface(
                    onClick = { showDetailXray = !showDetailXray },
                    shape = RoundedCornerShape(7.dp),
                    color = if (showDetailXray) MaritimeCyan.copy(alpha = 0.16f) else Color(0xFF1F2631),
                    border = BorderStroke(1.dp, if (showDetailXray) MaritimeCyan.copy(alpha = 0.6f) else HairlineBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("unit_detail_toggle_3d"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Visibility,
                            contentDescription = "Toggle 3D Studio or Rig Bay",
                            tint = if (showDetailXray) MaritimeCyan else InkSecondary,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = if (showDetailXray) "3D STUDIO" else "RIG BAY",
                            style = MonoSmall.copy(
                                color = if (showDetailXray) MaritimeCyan else InkWhite,
                                fontSize = 8.8.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(Color(0xFF0F1319)),
        ) {
            if (unit.mode == TransportMode.ROAD && showDetailXray) {
                TruckBlueprintStage(
                    config = unitConfig,
                    specs = unitSpecs,
                    manufacturerId = tpl?.manufacturerId ?: "volvo",
                    modelId = tpl?.modelId,
                    isElectric = tpl?.isElectric == true,
                    platePreview = unit.displayPlate,
                    isGovRegistered = unit.isGovRegistered,
                    showTopTelemetry = false,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                MeridianAsyncImage(
                    modelRes = if (tpl != null) studioRenderForModel(tpl) else studioRenderFor(null, unit.mode),
                    contentDescription = unit.modelName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.84f to Color.Transparent,
                                1.0f to ObsidianCanvas,
                            ),
                        ),
                )
                if (unit.mode == TransportMode.ROAD) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = Color(0xFFF3F6FA),
                        border = BorderStroke(1.2.dp, Color(0xFF0F172A)),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                }
            }

            if (canCycle) {
                IconButton(
                    onClick = onPrevUnit,
                    modifier = Modifier.align(Alignment.CenterStart).testTag("detail_prev_unit"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous vehicle", tint = InkWhite, modifier = Modifier.size(30.dp))
                }
                IconButton(
                    onClick = onNextUnit,
                    modifier = Modifier.align(Alignment.CenterEnd).testTag("detail_next_unit"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next vehicle", tint = InkWhite, modifier = Modifier.size(30.dp))
                }
            }
        }

        // Compact 4-KPI Executive Telemetry Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF181D25))
                .border(1.dp, HairlineBorder)
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            CompactUnitKpi(
                label = "PROFIT",
                value = "${if (unit.lifetimeProfit >= 0) "+" else "-"}$${formatCompact(kotlin.math.abs(unit.lifetimeProfit))}",
                color = if (unit.lifetimeProfit >= 0) SignalEmerald else CriticalCoral,
                modifier = Modifier.weight(1f),
            )
            CompactUnitKpi(
                label = "ODOMETER",
                value = "${formatCompact(unit.odometerKm)} km",
                color = InkWhite,
                modifier = Modifier.weight(1f),
            )
            CompactUnitKpi(
                label = "MARGIN",
                value = "${unit.profitabilityPct}%",
                color = if (unit.profitabilityPct >= 10) SignalEmerald else HighwayAmber,
                modifier = Modifier.weight(1f),
            )
            CompactUnitKpi(
                label = "RUNS",
                value = "${unit.deliveriesCompleted}",
                color = MaritimeCyan,
                modifier = Modifier.weight(1f),
            )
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
                    .background(Color(0xFF11151C))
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
            val activeTrip = unit.assignment
            val hasActiveTrip = activeTrip != null ||
                unit.status == UnitStatus.EN_ROUTE ||
                unit.status == UnitStatus.DELAYED
            val isInService = unit.status == UnitStatus.BROKEN_DOWN ||
                unit.status == UnitStatus.MAINTENANCE
            if (hasActiveTrip && activeTrip != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(unit.mode.accent.copy(alpha = 0.12f))
                        .border(1.dp, unit.mode.accent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "ON JOB: ${activeTrip.originCode} → ${activeTrip.destCode}",
                        style = MonoSmall.copy(color = unit.mode.accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    )
                    Text(
                        text = "${(activeTrip.progress * 100).toInt()}% COMPLETE",
                        style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!hasActiveTrip && !isInService && unit.mode != TransportMode.AIR) {
                    GameSteelButton(
                        text = "Schedule",
                        icon = Icons.Rounded.CalendarMonth,
                        accent = MaritimeCyan,
                        onClick = onSchedule,
                        modifier = Modifier.weight(1f),
                    )
                }
                GameSteelButton(
                    text = if (hasActiveTrip) "GPS Live" else "Depot GPS",
                    icon = if (hasActiveTrip) Icons.Rounded.GpsFixed else Icons.Rounded.LocationOn,
                    accent = if (hasActiveTrip) unit.mode.accent else InkSecondary,
                    onClick = onOpenGps,
                    modifier = Modifier.weight(1f),
                )
            }
            if (isInService) {
                Text(
                    text = "Scheduling is locked while this unit is in maintenance.",
                    style = MonoSmall.copy(color = HighwayAmber, fontSize = 9.sp),
                )
            } else if (unit.mode == TransportMode.AIR && !hasActiveTrip) {
                Text(
                    text = "Aircraft slot scheduling will be unlocked in a future update.",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp),
                )
            }
        }

        // Condition & Health Summary (service actions live in the Mechanic Workshop)
        GameSectionStrip("Condition & Health", accent = wearColor, trailing = "INCIDENTS (${unit.incidentsCount})")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF181D25))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MiniGarageStat("WEAR", "${String.format(Locale.US, "%.1f", unit.wearPct)}%", wearColor)
                MiniGarageStat("AGE RATING", "${String.format(Locale.US, "%.1f", unit.ageRating)}/5", if (unit.ageRating > 3.2) HighwayAmber else SignalEmerald)
                MiniGarageStat("CREW FATIGUE", "${unit.driverFatiguePct.toInt()}%", if (unit.driverFatiguePct > 75) CriticalCoral else MaritimeCyan)
                MiniGarageStat("MAINT SPENT", "$${formatCompact(unit.cumulativeMaintenanceCost)}", InkSecondary)
            }
            // Quiet single-row link to the dedicated Mechanic Workshop
            val needsService = unit.wearPct >= 30.0 || unit.incidentsCount > 0 || unit.status == UnitStatus.BROKEN_DOWN
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF141922))
                    .border(
                        1.dp,
                        if (needsService) HighwayAmber.copy(alpha = 0.55f) else HairlineBorder,
                        RoundedCornerShape(8.dp),
                    )
                    .clickable { onOpenMaintenance() }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("unit_detail_open_workshop"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Build,
                        contentDescription = "Mechanic workshop",
                        tint = if (needsService) HighwayAmber else InkSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (needsService) "Service recommended in Mechanic Workshop" else "Manage servicing in Mechanic Workshop",
                        style = MonoSmall.copy(
                            color = if (needsService) HighwayAmber else InkSecondary,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open Mechanic Workshop",
                    tint = if (needsService) HighwayAmber else InkMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
            val driverName = driverProfile?.name ?: unit.driverName
            val driverMedia = remember(driverName, unit.mode) {
                MediaLibrary.Drivers.resolve(driverName, unit.mode)
            }
            val primaryTrait = driverProfile?.traits?.firstOrNull()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF141922))
                    .border(
                        width = 1.dp,
                        color = if (driverProfile != null) (primaryTrait?.accent ?: driverMedia.uniformAccent).copy(alpha = 0.55f) else HairlineBorder,
                        shape = RoundedCornerShape(10.dp),
                    )
                    .clickable(enabled = driverProfile != null) { onInspectDriver() }
                    .padding(horizontal = 10.dp, vertical = 9.dp)
                    .testTag("unit_detail_inspect_driver"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MeridianAsyncImage(
                    modelRes = driverMedia.portraitRes,
                    contentDescription = driverName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, primaryTrait?.accent ?: driverMedia.uniformAccent, CircleShape),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "$driverName • [${driverProfile?.nationalityCode ?: driverMedia.nationalityCode}]",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = InkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (driverProfile != null) {
                            Text(
                                text = "LV ${driverProfile.level}",
                                style = MonoSmall.copy(
                                    color = HighwayAmber,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                            )
                        }
                    }
                    Text(
                        text = buildString {
                            append(driverMedia.roleTitle)
                            if (primaryTrait != null) {
                                append(" • ")
                                append(primaryTrait.title)
                            } else {
                                append(" • ")
                                append(driverMedia.licenseTier)
                            }
                        },
                        style = MonoSmall.copy(
                            color = primaryTrait?.accent ?: driverMedia.uniformAccent,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (driverProfile != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "CARD",
                            style = MonoSmall.copy(
                                color = MaritimeCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open driver profile",
                            tint = MaritimeCyan,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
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

            if (unit.mode == TransportMode.ROAD) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF141922))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
    onInspectUnit: (String) -> Unit,
) {
    val baseFleet = remember(divisionFleet, uiState.fleet) {
        (divisionFleet.ifEmpty { uiState.fleet }).sortedWith(
            compareByDescending<FleetUnit> { it.status == UnitStatus.BROKEN_DOWN }
                .thenByDescending { it.wearPct },
        )
    }
    var selectedUnitId by remember(baseFleet) {
        mutableStateOf(baseFleet.firstOrNull()?.id)
    }
    val selectedUnit = baseFleet.firstOrNull { it.id == selectedUnitId } ?: baseFleet.firstOrNull()

    val brokenCount = baseFleet.count { it.status == UnitStatus.BROKEN_DOWN }
    val avgCondition = if (baseFleet.isEmpty()) 100.0 else baseFleet.sumOf { it.conditionPct } / baseFleet.size
    val templatesById = remember { WorldCatalog.templates.associateBy { it.modelId } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .gameCockpitBackground(SignalEmerald),
    ) {
        HqSubHeader(
            title = "Maintenance Pit Bay",
            subtitle = "${uiState.activeDivision.label} HANGAR • FLEET AVG ${avgCondition.roundToInt()}%${if (brokenCount > 0) " • $brokenCount FAULT" else ""}",
            accent = SignalEmerald,
            onBack = onBack,
            trailingBadge = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1F190A))
                        .border(1.dp, Color(0xFFFFDF7A).copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "${uiState.gold} G",
                        style = MonoSmall.copy(color = Color(0xFFFFDF7A), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                    )
                }
            },
        )

        if (selectedUnit == null) {
            HqEmptyState(
                icon = Icons.Rounded.Build,
                title = "Empty Service Bay",
                body = "Acquire a vehicle in the dealership to unlock pit bay diagnostics and overhauls.",
                accent = SignalEmerald,
            )
            return@Column
        }

        // Horizontal Pit Bay Vehicle Selector Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF11151C))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            baseFleet.forEach { u ->
                val active = u.id == selectedUnit.id
                val uTpl = templatesById[u.templateId]
                val uColor = when {
                    u.status == UnitStatus.BROKEN_DOWN -> CriticalCoral
                    u.conditionPct < 80.0 -> HighwayAmber
                    else -> SignalEmerald
                }
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (active) {
                                Brush.verticalGradient(listOf(uColor.copy(alpha = 0.28f), Color(0xFF1F2631)))
                            } else {
                                Brush.verticalGradient(listOf(Color(0xFF1F2631), Color(0xFF141922)))
                            },
                        )
                        .border(
                            width = if (active) 1.4.dp else 1.dp,
                            color = if (active) uColor else Color(0xFF21314B),
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable { selectedUnitId = u.id }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    ManufacturerLogoBadge(
                        manufacturerId = uTpl?.manufacturerId,
                        size = 20.dp,
                        ringColor = uColor,
                    )
                    Column {
                        Text(
                            text = u.callsign,
                            style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                        )
                        Text(
                            text = if (u.status == UnitStatus.BROKEN_DOWN) "FAULT" else "${u.conditionPct.roundToInt()}%",
                            style = MonoSmall.copy(color = uColor, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                        )
                    }
                }
            }
        }

        val unitTpl = templatesById[selectedUnit.templateId]
        val isEv = unitTpl?.isElectric == true
        val liveryColor = resolveLiveryAccent(selectedUnit.liveryIndex, selectedUnit.mode.accent)
        val wearColor = when {
            selectedUnit.status == UnitStatus.BROKEN_DOWN -> CriticalCoral
            selectedUnit.wearPct < 18 -> SignalEmerald
            selectedUnit.wearPct < 45 -> HighwayAmber
            else -> CriticalCoral
        }
        val condColor = when {
            selectedUnit.conditionPct >= 80.0 -> SignalEmerald
            selectedUnit.conditionPct >= 55.0 -> HighwayAmber
            else -> CriticalCoral
        }
        val renderRes = unitTpl?.let { studioRenderForModel(it) } ?: studioRenderFor(unitTpl?.manufacturerId, selectedUnit.mode)
        val checkACost = ((selectedUnit.wearPct * when (selectedUnit.mode) {
            TransportMode.ROAD -> 95.0
            TransportMode.SEA -> 310.0
            TransportMode.AIR -> 460.0
        }) + 450.0).roundToInt().toDouble()
        val checkDCashCost = (selectedUnit.effectivePurchasePrice * 0.095).roundToInt().toDouble()
        val repairCost = ((100.0 - selectedUnit.conditionPct) * when (selectedUnit.mode) {
            TransportMode.ROAD -> 85.0
            TransportMode.SEA -> 280.0
            TransportMode.AIR -> 420.0
        } + if (selectedUnit.status == UnitStatus.BROKEN_DOWN) 2200.0 else 400.0).roundToInt().toDouble()

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            // Hydraulic Service Lift Stage with 3D Studio Rig Render
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
            ) {
                ShowroomSpotlightBackdrop(accent = wearColor)

                MeridianAsyncImage(
                    modelRes = renderRes,
                    contentDescription = selectedUnit.modelName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.74f)
                        .height(130.dp),
                )

                // Top-left rig callsign + embossed plate
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ManufacturerLogoBadge(
                        manufacturerId = unitTpl?.manufacturerId,
                        size = 28.dp,
                        ringColor = liveryColor,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${selectedUnit.callsign} • ${selectedUnit.modelName}",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = InkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        EmbossedLicensePlate(
                            plateText = selectedUnit.displayPlate,
                            isGovRegistered = selectedUnit.isGovRegistered,
                            compact = true,
                        )
                    }
                }

                // Top-right bay status tag
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(wearColor.copy(alpha = 0.18f))
                        .border(1.dp, wearColor.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = selectedUnit.status.label,
                        style = MonoSmall.copy(color = wearColor, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp),
                    )
                }

                // Floor Cockpit Instrument Dials
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    RadialArcGauge(
                        label = "CONDITION",
                        valueText = "${selectedUnit.conditionPct.roundToInt()}%",
                        fraction = (selectedUnit.conditionPct / 100.0).toFloat(),
                        color = condColor,
                        size = 56.dp,
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "WEAR ${String.format(Locale.US, "%.1f", selectedUnit.wearPct)}%  •  INCIDENTS ${selectedUnit.incidentsCount}",
                            style = MonoSmall.copy(color = wearColor, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                        )
                        Text(
                            text = "${formatCompact(selectedUnit.odometerKm)} KM  •  HUB ${selectedUnit.currentHubCode}",
                            style = MonoSmall.copy(color = InkSecondary, fontSize = 8.5.sp),
                        )
                    }
                    RadialArcGauge(
                        label = "AGE",
                        valueText = "${String.format(Locale.US, "%.1f", selectedUnit.ageRating)}/5",
                        fraction = ((5.0 - selectedUnit.ageRating) / 4.0).toFloat().coerceIn(0.1f, 1f),
                        color = if (selectedUnit.ageRating >= 3.5) HighwayAmber else MaritimeCyan,
                        size = 56.dp,
                    )
                }
            }

            // Visual Hardware Inspection Row (Diesel vs EV parts)
            if (selectedUnit.mode == TransportMode.ROAD) {
                val engMedia = MediaLibrary.Parts.forEngine(selectedUnit.engine)
                val chsMedia = MediaLibrary.Parts.forChassis(selectedUnit.chassis, isEv)
                val tireMedia = MediaLibrary.Parts.forTire(selectedUnit.tire)
                GameSectionStrip(
                    title = "Hardware Bay Inspection",
                    accent = wearColor,
                    trailing = if (isEv) "EV POWERTRAIN" else "DIESEL POWERTRAIN",
                )
                GameTelemetryBand(background = Color(0xFF141922)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PitPartTile(
                            imageRes = engMedia.previewRes,
                            label = if (isEv) "E-DRIVE" else "ENGINE",
                            partName = selectedUnit.engine.shortLabel,
                            wearFraction = (1.0 - selectedUnit.wearPct / 100.0).toFloat(),
                            accent = condColor,
                            modifier = Modifier.weight(1f),
                        )
                        PitPartTile(
                            imageRes = chsMedia.previewRes,
                            label = "CHASSIS",
                            partName = selectedUnit.chassis.shortLabel,
                            wearFraction = ((5.0 - selectedUnit.ageRating) / 4.0).toFloat(),
                            accent = MaritimeCyan,
                            modifier = Modifier.weight(1f),
                        )
                        PitPartTile(
                            imageRes = tireMedia.previewRes,
                            label = "TIRES",
                            partName = selectedUnit.tire.shortLabel,
                            wearFraction = (1.0 - (selectedUnit.wearPct * 1.15) / 100.0).toFloat(),
                            accent = if (selectedUnit.wearPct > 35) HighwayAmber else SignalEmerald,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Service Ticket Buttons
            GameSectionStrip(
                title = "Workshop Service Ticket",
                accent = SignalEmerald,
                trailing = "SPENT $${formatCompact(selectedUnit.cumulativeMaintenanceCost)}",
            )
            GameTelemetryBand {
                if (selectedUnit.status == UnitStatus.BROKEN_DOWN) {
                    GameActionButton(
                        text = "Dispatch Roadside Rescue Crew",
                        sublabel = "FIX BREAKDOWN NOW • $${formatCompact(repairCost)}",
                        icon = Icons.Rounded.Warning,
                        accent = CriticalCoral,
                        onClick = { onRepairFallback(selectedUnit.id) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GameActionButton(
                        text = "Check A",
                        sublabel = if (selectedUnit.wearPct > 2.6 || selectedUnit.status == UnitStatus.BROKEN_DOWN) "$${formatCompact(checkACost)} • 97.5%" else "Optimal",
                        icon = Icons.Rounded.Build,
                        accent = SignalEmerald,
                        compact = true,
                        enabled = selectedUnit.wearPct > 2.6 || selectedUnit.status == UnitStatus.BROKEN_DOWN,
                        onClick = { onCheckA(selectedUnit.id) },
                        modifier = Modifier.weight(1f),
                    )
                    GameActionButton(
                        text = "Check D",
                        sublabel = "15 G / $${formatCompact(checkDCashCost)}",
                        icon = Icons.Rounded.Tune,
                        accent = Color(0xFFF5B82E),
                        compact = true,
                        enabled = selectedUnit.wearPct >= 1.0 || selectedUnit.ageRating > 1.05 || selectedUnit.status == UnitStatus.BROKEN_DOWN,
                        onClick = { onRequestCheckD(selectedUnit) },
                        modifier = Modifier.weight(1f),
                    )
                }

                GameSteelButton(
                    text = "Open Full Vehicle Telemetry",
                    icon = Icons.Rounded.Visibility,
                    accent = liveryColor,
                    onClick = { onInspectUnit(selectedUnit.id) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Fleet Pit Queue
            GameSectionStrip(
                title = "Fleet Pit Lane Queue",
                accent = MaritimeCyan,
                trailing = "${baseFleet.size} VEHICLES",
            )
            baseFleet.forEachIndexed { idx, unit ->
                val tpl = templatesById[unit.templateId]
                val uRender = tpl?.let { studioRenderForModel(it) } ?: studioRenderFor(tpl?.manufacturerId, unit.mode)
                val uColor = when {
                    unit.status == UnitStatus.BROKEN_DOWN -> CriticalCoral
                    unit.conditionPct < 80.0 -> HighwayAmber
                    else -> SignalEmerald
                }
                val isSelected = unit.id == selectedUnit.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            when {
                                isSelected -> uColor.copy(alpha = 0.14f)
                                idx % 2 == 1 -> Color(0xFF141922)
                                else -> Color(0xFF181D25)
                            },
                        )
                        .clickable { selectedUnitId = unit.id }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp, 38.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(ShowroomAbyss)
                            .border(1.dp, uColor.copy(alpha = 0.5f), RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        MeridianAsyncImage(
                            modelRes = uRender,
                            contentDescription = unit.modelName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${unit.callsign} • ${unit.modelName}",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = InkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = if (unit.status == UnitStatus.BROKEN_DOWN) "BREAKDOWN" else "${unit.conditionPct.roundToInt()}% COND",
                                style = MonoSmall.copy(color = uColor, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp),
                            )
                        }
                        HqMeterBar(fraction = (unit.conditionPct / 100.0).toFloat(), color = uColor)
                    }
                }
                HorizontalDivider(color = ShowroomHairline)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PitPartTile(
    @androidx.annotation.DrawableRes imageRes: Int,
    label: String,
    partName: String,
    wearFraction: Float,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ShowroomAbyss)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        MeridianAsyncImage(
            modelRes = imageRes,
            contentDescription = label,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(44.dp),
        )
        Text(
            text = label,
            style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold),
        )
        Text(
            text = partName,
            style = MonoSmall.copy(color = InkWhite, fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        HqMeterBar(fraction = wearFraction.coerceIn(0.05f, 1f), color = accent)
    }
}

@Composable
private fun GarageLiveryStudio(
    divisionFleet: List<FleetUnit>,
    initialUnitId: String?,
    initialTab: WorkshopTab = WorkshopTab.SETUP,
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
    val workshopAccent = MaritimeCyan

    if (unit == null) {
        Column(modifier = Modifier.fillMaxSize().background(ShowroomAbyss)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF141922))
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

    val templatesById = remember { WorldCatalog.templates.associateBy { it.modelId } }
    val tpl = templatesById[unit.templateId]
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
        listOf(WorkshopTab.SETUP, WorkshopTab.RIG_TIRES, WorkshopTab.PAINT_ID)
    }
    var activeWorkshopTab by remember(unit.mode, initialTab) {
        mutableStateOf(if (initialTab in availableTabs) initialTab else WorkshopTab.SETUP)
    }
    var powerSubTab by remember { mutableIntStateOf(0) } // 0 = Engine, 1 = Chassis, 2 = Fuel Tank
    var rigSubTab by remember { mutableIntStateOf(0) }   // 0 = Trailer, 1 = Cabin, 2 = Tires
    var unitMenuOpen by remember { mutableStateOf(false) }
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
    val activeLiveryPreset = VEHICLE_LIVERY_DETAILS.getOrElse(draftConfig.liveryIndex) { VEHICLE_LIVERY_DETAILS.first() }

    val payloadDelta = previewSpecs.payloadTons - unit.payloadTons
    val cruiseDelta = previewSpecs.cruiseSpeedKmh - unit.cruiseSpeedKmh
    val rangeDelta = (previewSpecs.maxRangeKm - unit.maxRangeKm).toDouble()
    val gripDelta = (previewSpecs.gripSafetyFactor - unit.gripSafetyFactor) * 100.0

    fun formatSignedDelta(delta: Double): String? =
        if (kotlin.math.abs(delta) >= 0.5) "${if (delta > 0) "+" else ""}${delta.roundToInt()}" else null

    val compactSpecItems = remember(previewSpecs, payloadDelta, cruiseDelta, rangeDelta, gripDelta) {
        listOf(
            ShowroomSpecItem(
                label = "PAYLOAD",
                value = "${previewSpecs.payloadTons.toInt()}t",
                sub = "",
                fraction = 1f,
                accent = SignalEmerald,
                delta = formatSignedDelta(payloadDelta),
                deltaPositive = payloadDelta >= 0.0,
            ),
            ShowroomSpecItem(
                label = "CRUISE",
                value = "${previewSpecs.cruiseSpeedKmh.roundToInt()} km/h",
                sub = "",
                fraction = 1f,
                accent = MaritimeCyan,
                delta = formatSignedDelta(cruiseDelta),
                deltaPositive = cruiseDelta >= 0.0,
            ),
            ShowroomSpecItem(
                label = "RANGE",
                value = "${previewSpecs.maxRangeKm} km",
                sub = "",
                fraction = 1f,
                accent = HighwayAmber,
                delta = formatSignedDelta(rangeDelta),
                deltaPositive = rangeDelta >= 0.0,
            ),
            ShowroomSpecItem(
                label = "GRIP",
                value = "${(previewSpecs.gripSafetyFactor * 100).roundToInt()}%",
                sub = "",
                fraction = 1f,
                accent = workshopAccent,
                delta = formatSignedDelta(gripDelta),
                deltaPositive = gripDelta >= 0.0,
            ),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShowroomAbyss),
    ) {
        // === 1. DEDICATED TOP WORKSHOP HEADER (Fleet Unit Dropdown above stage) ===
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141922))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("workshop_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkWhite)
                }

                Box(modifier = Modifier.weight(1f, fill = false)) {
                    Surface(
                        onClick = { if (divisionFleet.size > 1) unitMenuOpen = true },
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1F2631),
                        border = BorderStroke(1.dp, ShowroomHairlineStrong),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("workshop_unit_selector"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        ) {
                            ManufacturerLogoBadge(
                                manufacturerId = tpl?.manufacturerId,
                                size = 20.dp,
                                ringColor = liveryColor,
                            )
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = "${unit.callsign} · ${unit.modelName}",
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = InkWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${unit.resolvedEquipment.shortLabel} · ${unit.currentHubCode}",
                                    style = MonoSmall.copy(color = liveryColor, fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (divisionFleet.size > 1) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Switch fleet unit",
                                    tint = InkSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    DropdownMenu(
                        expanded = unitMenuOpen,
                        onDismissRequest = { unitMenuOpen = false },
                        modifier = Modifier
                            .background(Color(0xFF181D25))
                            .border(1.dp, ShowroomHairlineStrong, RoundedCornerShape(8.dp)),
                    ) {
                        divisionFleet.forEach { fleetUnit ->
                            val isSel = fleetUnit.id == unit.id
                            val fleetTpl = templatesById[fleetUnit.templateId]
                            val fleetRing = resolveLiveryAccent(fleetUnit.liveryIndex, accent)
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        ManufacturerLogoBadge(
                                            manufacturerId = fleetTpl?.manufacturerId,
                                            size = 20.dp,
                                            ringColor = fleetRing,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${fleetUnit.callsign} · ${fleetUnit.modelName}",
                                                color = if (isSel) SignalEmerald else InkWhite,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 12.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${fleetUnit.resolvedEquipment.shortLabel} · ${fleetUnit.status.label}",
                                                style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp),
                                            )
                                        }
                                        if (isSel) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Active",
                                                tint = SignalEmerald,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    activeUnitId = fleetUnit.id
                                    unitMenuOpen = false
                                },
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 6.dp, end = 4.dp),
            ) {
                if (unit.mode == TransportMode.ROAD) {
                    Surface(
                        onClick = { showXrayStage = !showXrayStage },
                        shape = RoundedCornerShape(8.dp),
                        color = if (showXrayStage) MaritimeCyan.copy(alpha = 0.22f) else Color(0xFF1F2631),
                        border = BorderStroke(1.dp, if (showXrayStage) MaritimeCyan else ShowroomHairlineStrong),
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
                                text = if (showXrayStage) "3D" else "BAY",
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
                    style = MonoMedium.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0A1422))
                        .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                )
            }
        }
        HorizontalDivider(color = ShowroomHairline)

        if (isMoving) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CriticalCoral.copy(alpha = 0.14f))
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Warning, contentDescription = null, tint = CriticalCoral, modifier = Modifier.size(13.dp))
                Text(
                    text = "EN ROUTE — EXTERIOR PAINT AVAILABLE · PARTS & PLATE LOCKED",
                    style = MonoSmall.copy(color = CriticalCoral, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Top compact control strip sits cleanly ABOVE the image so it never covers the 3D render
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF11151C))
                .padding(horizontal = 12.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (unit.mode == TransportMode.ROAD) {
                    "${draftConfig.engine.hp} HP · ${draftConfig.chassis.shortLabel} · ${if (unit.isBobtail && draftConfig.equipmentType == unit.resolvedEquipment) "Bobtail" else draftConfig.equipmentType.shortLabel}"
                } else {
                    "${unit.modelName} · ${draftConfig.equipmentType.shortLabel}"
                },
                style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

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

        // === 2. UNOBSTRUCTED SHOWCASE STAGE ===
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.30f),
        ) {
            ShowroomSpotlightBackdrop(accent = liveryColor)

            if (unit.mode == TransportMode.ROAD && showXrayStage) {
                androidx.compose.runtime.key(unit.id, unit.isBobtail) {
                    TruckBlueprintStage(
                        config = draftConfig,
                        specs = previewSpecs,
                        manufacturerId = tpl?.manufacturerId ?: "volvo",
                        modelId = tpl?.modelId,
                        isElectric = tpl?.isElectric == true,
                        platePreview = normalizedDraftPlate,
                        isGovRegistered = unit.isGovRegistered,
                        initialDetached = unit.isBobtail,
                        onPlateClick = if (!isMoving) ({ showPlateDialog = true }) else null,
                        showTopTelemetry = false,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                MeridianAsyncImage(
                    modelRes = if (tpl != null) studioRenderForModel(tpl) else studioRenderFor(null, unit.mode),
                    contentDescription = unit.modelName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.86f to Color.Transparent,
                                1.0f to ShowroomAbyss,
                            ),
                        ),
                )
            }
        }

        // === 3. SLIM TELEMETRY DIFF STRIP ===
        StudioCompactSpecBar(items = compactSpecItems)

        // === 4. 4-PILLAR STUDIO TAB BAR ===
        val selectedTabIdx = availableTabs.indexOf(activeWorkshopTab).coerceAtLeast(0)
        StudioCategoryTabBar(
            labels = availableTabs.map { it.label },
            selectedIdx = selectedTabIdx,
            accent = workshopAccent,
            testTagPrefix = "workshop_tab",
            onSelect = { activeWorkshopTab = availableTabs[it] },
        )

        // === 5. SPACIOUS WORKSPACE BODY ===
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.41f)
                .background(ShowroomAbyss),
        ) {
            val isEvUnit = tpl?.isElectric == true || unit.engine.isElectric || draftConfig.engine.isElectric
            val unitMfrId = tpl?.manufacturerId
            when (activeWorkshopTab) {
                WorkshopTab.SETUP -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item(key = "ws_overview_trailer") {
                            val trailerTitle = if (unit.isBobtail && draftConfig.equipmentType == unit.resolvedEquipment) {
                                "Bobtail Tractor (No Trailer)"
                            } else {
                                draftConfig.equipmentType.displayName
                            }
                            val trSprite = com.example.media.RigSpriteLibrary.resolveTrailer(draftConfig.equipmentType)
                            StudioOptionRow(
                                eyebrow = "TRAILER HITCH",
                                title = trailerTitle,
                                specLine = "${previewSpecs.payloadTons.toInt()}t payload · ${"%.2f".format(draftConfig.equipmentType.rateBonus)}× rate",
                                priceTag = "CHANGE",
                                accent = draftConfig.equipmentType.accent,
                                selected = draftConfig.equipmentType != unit.resolvedEquipment,
                                thumbnailRes = trSprite?.drawableRes,
                                thumbnailFit = true,
                                onClick = {
                                    rigSubTab = 0
                                    activeWorkshopTab = WorkshopTab.RIG_TIRES
                                },
                            )
                        }

                        if (unit.mode == TransportMode.ROAD) {
                            item(key = "ws_overview_power") {
                                val packSummary = if (isEvUnit) {
                                    when (draftConfig.tank) {
                                        TankOption.TANK_600 -> "550 kWh pack"
                                        TankOption.TANK_1000 -> "780 kWh pack"
                                        TankOption.TANK_1450 -> "980 kWh pack"
                                    }
                                } else {
                                    draftConfig.tank.shortLabel
                                }
                                StudioOptionRow(
                                    eyebrow = if (isEvUnit) "E-DRIVE & CHASSIS" else "POWERTRAIN & CHASSIS",
                                    title = "${draftConfig.engine.displayName} · ${draftConfig.chassis.shortLabel}",
                                    specLine = "${draftConfig.engine.hp} HP · $packSummary (${previewSpecs.maxRangeKm} km range)",
                                    priceTag = "TUNE",
                                    accent = if (isEvUnit) SignalEmerald else HighwayAmber,
                                    selected = draftConfig.engine != unit.engine || draftConfig.chassis != unit.chassis || draftConfig.tank != unit.tank,
                                    thumbnailRes = MediaLibrary.Parts.forEngine(draftConfig.engine).previewRes,
                                    onClick = {
                                        powerSubTab = 0
                                        activeWorkshopTab = WorkshopTab.POWER
                                    },
                                )
                            }

                            item(key = "ws_overview_cab_tires") {
                                StudioOptionRow(
                                    eyebrow = "CABIN & TIRES",
                                    title = "${draftConfig.cabin.displayName} · ${draftConfig.tire.shortLabel}",
                                    specLine = "Fatigue ${(draftConfig.cabin.fatigueFactor * 100).roundToInt()}% · Grip ${(previewSpecs.gripSafetyFactor * 100).roundToInt()}%",
                                    priceTag = "CUSTOMIZE",
                                    accent = SignalEmerald,
                                    selected = draftConfig.cabin != unit.cabin || draftConfig.tire != unit.tire,
                                    thumbnailRes = MediaLibrary.Parts.forTire(draftConfig.tire).previewRes,
                                    onClick = {
                                        rigSubTab = 2
                                        activeWorkshopTab = WorkshopTab.RIG_TIRES
                                    },
                                )
                            }
                        }

                        item(key = "ws_overview_paint") {
                            StudioOptionRow(
                                eyebrow = "EXTERIOR PAINT & PLATE",
                                title = "${activeLiveryPreset.name} · $normalizedDraftPlate",
                                specLine = "${activeLiveryPreset.finishTag} · ${if (unit.isGovRegistered) "Gov Registered" else "Transit Tag"}",
                                priceTag = "PAINT",
                                accent = liveryColor,
                                selected = draftConfig.liveryIndex != unit.liveryIndex || normalizedDraftPlate != unit.displayPlate,
                                onClick = { activeWorkshopTab = WorkshopTab.PAINT_ID },
                            )
                        }
                    }
                }

                WorkshopTab.POWER -> {
                    val compatibleEngines = remember(unit.templateId, unitMfrId, tpl?.isElectric, unit.engine) {
                        VehicleCompatibility.enginesFor(unit.templateId, unitMfrId, tpl?.isElectric == true, unit.engine)
                    }
                    val compatibleChassis = remember(unit.templateId, unit.chassis) {
                        VehicleCompatibility.chassisFor(unit.templateId, unit.chassis)
                    }
                    val compatibleTanks = remember(unit.templateId, isEvUnit, unit.tank) {
                        VehicleCompatibility.tanksFor(unit.templateId, isEvUnit, unit.tank)
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        StudioSubSectionPills(
                            labels = listOf(if (isEvUnit) "E-Drive" else "Engine", "Chassis", if (isEvUnit) "Battery" else "Fuel Tank"),
                            selectedIdx = powerSubTab,
                            accent = when (powerSubTab) {
                                0 -> if (isEvUnit) SignalEmerald else HighwayAmber
                                1 -> MaritimeCyan
                                else -> if (isEvUnit) SignalEmerald else HighwayAmber
                            },
                            onSelect = { powerSubTab = it },
                        )
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            when (powerSubTab) {
                                0 -> {
                                    items(compatibleEngines, key = { it.name }) { eng ->
                                        val isCurrent = eng == unit.engine
                                        val fee = if (isCurrent) 0.0 else (eng.cost - unit.engine.cost).coerceAtLeast(0.0) + 1_800.0
                                        val spdSign = if (eng.speedBonusKmh >= 0) "+" else ""
                                        val displLabel = if (eng.isElectric) "Electric eAxle" else "${eng.displacementL}L"
                                        StudioOptionRow(
                                            eyebrow = "${eng.hp} HP · ${eng.shortLabel}",
                                            title = eng.displayName,
                                            specLine = "${eng.torqueNm} Nm · $displLabel · $spdSign${eng.speedBonusKmh.toInt()} km/h · Burn ${(eng.fuelFactor * 100).roundToInt()}%",
                                            priceTag = if (isCurrent) "INSTALLED" else "$${formatCompact(fee)}",
                                            accent = if (eng.isElectric) SignalEmerald else HighwayAmber,
                                            selected = draftConfig.engine == eng,
                                            enabled = !isMoving,
                                            thumbnailRes = MediaLibrary.Parts.forEngine(eng).previewRes,
                                            onClick = {
                                                val safeEq = if (
                                                    draftConfig.equipmentType != unit.resolvedEquipment &&
                                                    VehicleCompatibility.trailerLockReason(draftConfig.equipmentType, draftConfig.chassis, eng) != null
                                                ) {
                                                    unit.resolvedEquipment.takeIf {
                                                        VehicleCompatibility.trailerLockReason(it, draftConfig.chassis, eng) == null
                                                    } ?: EquipmentType.CURTAINSIDER
                                                } else {
                                                    draftConfig.equipmentType
                                                }
                                                draftConfig = draftConfig.copy(engine = eng, equipmentType = safeEq)
                                            },
                                        )
                                    }
                                    item(key = "ws_oem_specialty") {
                                        StudioOptionRow(
                                            eyebrow = "OEM CERTIFIED SPEC",
                                            title = VehicleCompatibility.specialtyTag(unit.templateId),
                                            specLine = if (isEvUnit) {
                                                "Factory zero-emission e-drive & HV frame only — no diesel swaps"
                                            } else {
                                                "Authentic factory-matched powertrains only — no cross-brand swaps"
                                            },
                                            priceTag = "FACTORY",
                                            accent = if (isEvUnit) SignalEmerald else MaritimeCyan,
                                            selected = false,
                                            enabled = false,
                                            onClick = {},
                                        )
                                    }
                                }

                                1 -> items(compatibleChassis, key = { it.name }) { ch ->
                                    val isCurrent = ch == unit.chassis
                                    val fee = if (isCurrent) 0.0 else (ch.cost - unit.chassis.cost).coerceAtLeast(0.0) + 2_200.0
                                    StudioOptionRow(
                                        eyebrow = if (isEvUnit) "${ch.shortLabel} EV FRAME" else ch.shortLabel,
                                        title = if (isEvUnit) "${ch.shortLabel} Electric Frame" else ch.displayName,
                                        specLine = "GCW ${ch.gcwLimitTons.toInt()}t · +${ch.payloadBonusTons.toInt()}t · Grip ${ch.tractionRating}",
                                        priceTag = if (isCurrent) "INSTALLED" else "$${formatCompact(fee)}",
                                        accent = if (isEvUnit) SignalEmerald else ch.accent,
                                        selected = draftConfig.chassis == ch,
                                        enabled = !isMoving,
                                        thumbnailRes = MediaLibrary.Parts.forChassis(ch, isElectric = isEvUnit).previewRes,
                                        onClick = {
                                            val safeEq = if (
                                                draftConfig.equipmentType != unit.resolvedEquipment &&
                                                VehicleCompatibility.trailerLockReason(draftConfig.equipmentType, ch, draftConfig.engine) != null
                                            ) {
                                                unit.resolvedEquipment.takeIf {
                                                    VehicleCompatibility.trailerLockReason(it, ch, draftConfig.engine) == null
                                                } ?: EquipmentType.CURTAINSIDER
                                            } else {
                                                draftConfig.equipmentType
                                            }
                                            draftConfig = draftConfig.copy(chassis = ch, equipmentType = safeEq)
                                        },
                                    )
                                }

                                else -> items(compatibleTanks, key = { it.name }) { tnk ->
                                    val isCurrent = tnk == unit.tank
                                    val fee = if (isCurrent) 0.0 else (tnk.cost - unit.tank.cost).coerceAtLeast(0.0) + 650.0
                                    val eyebrow = if (isEvUnit) {
                                        when (tnk) {
                                            TankOption.TANK_600 -> "STD PACK · 550 KWH LFP"
                                            TankOption.TANK_1000 -> "LR PACK · 780 KWH NMC"
                                            TankOption.TANK_1450 -> "MAX PACK · 980 KWH MCS"
                                        }
                                    } else {
                                        "FUEL TANK"
                                    }
                                    val title = if (isEvUnit) {
                                        when (tnk) {
                                            TankOption.TANK_600 -> "550 kWh Regional Battery Pack"
                                            TankOption.TANK_1000 -> "780 kWh Long-Range Battery Pack"
                                            TankOption.TANK_1450 -> "980 kWh Max-Range MCS Pack"
                                        }
                                    } else {
                                        tnk.displayName
                                    }
                                    val note = if (isEvUnit) {
                                        when (tnk) {
                                            TankOption.TANK_600 -> "Lightweight urban & regional pack optimizing legal payload capacity."
                                            TankOption.TANK_1000 -> "Balanced multi-module underframe pack for interstate corridor runs."
                                            TankOption.TANK_1450 -> "High-density 1000V megawatt-charge pack delivering maximum zero-emission range."
                                        }
                                    } else {
                                        "${tnk.liters}L Diesel Reserve · ${tnk.engineeringNote}"
                                    }
                                    StudioOptionRow(
                                        eyebrow = eyebrow,
                                        title = title,
                                        specLine = note,
                                        priceTag = if (isCurrent) "INSTALLED" else "$${formatCompact(fee)}",
                                        accent = if (isEvUnit) SignalEmerald else HighwayAmber,
                                        selected = draftConfig.tank == tnk,
                                        enabled = !isMoving,
                                        thumbnailRes = MediaLibrary.Parts.forTank(tnk, isElectric = isEvUnit).previewRes,
                                        onClick = { draftConfig = draftConfig.copy(tank = tnk) },
                                    )
                                }
                            }
                        }
                    }
                }

                WorkshopTab.RIG_TIRES -> {
                    val spareTrailers = remember(ownedTrailers) {
                        ownedTrailers.filter { it.hitchedToUnitId == null }
                    }
                    val compatibleCabins = remember(unit.templateId, unit.cabin) {
                        VehicleCompatibility.cabinsFor(unit.templateId, unit.cabin)
                    }
                    var selectedYardTrailer by remember { mutableStateOf<com.example.game.OwnedTrailer?>(null) }

                    Column(modifier = Modifier.fillMaxSize()) {
                        if (unit.mode == TransportMode.ROAD) {
                            StudioSubSectionPills(
                                labels = listOf("Trailer", "Cabin", "Tires"),
                                selectedIdx = rigSubTab,
                                accent = workshopAccent,
                                onSelect = { rigSubTab = it },
                            )
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            if (unit.mode != TransportMode.ROAD || rigSubTab == 0) {
                                if (unit.mode == TransportMode.ROAD) {
                                    item(key = "bobtail_action") {
                                        StudioOptionRow(
                                            eyebrow = if (unit.isBobtail) "TRACTOR ONLY" else "FIFTH-WHEEL",
                                            title = if (unit.isBobtail) "Bobtail Active" else "Detach Trailer",
                                            specLine = if (unit.isBobtail) "No trailer hitched — select a spare or dealer trailer below" else "Park current trailer safely at ${unit.currentHubCode} yard",
                                            priceTag = if (unit.isBobtail) "BOBTAIL" else "DETACH",
                                            accent = if (unit.isBobtail) HighwayAmber else MaritimeCyan,
                                            selected = unit.isBobtail,
                                            enabled = !isMoving && !unit.isBobtail,
                                            onClick = { onDetachTrailer(unit.id) },
                                        )
                                    }
                                }

                                if (unit.mode == TransportMode.ROAD && spareTrailers.isNotEmpty()) {
                                    items(spareTrailers, key = { "yard_${it.id}" }) { tr ->
                                        val sameHub = tr.currentHubCode == unit.currentHubCode
                                        val transferFee = if (sameHub) 0.0 else {
                                            (WorldCatalog.distanceKm(tr.currentHubCode, unit.currentHubCode) * 0.75)
                                                .roundToInt().toDouble().coerceIn(350.0, 2_500.0)
                                        }
                                        val trSprite = com.example.media.RigSpriteLibrary.resolveTrailer(tr.equipmentType)
                                        val lockReason = VehicleCompatibility.trailerLockReason(tr.equipmentType, draftConfig.chassis, draftConfig.engine)
                                        StudioOptionRow(
                                            eyebrow = "YARD SPARE · ${tr.code} @ ${tr.currentHubCode}",
                                            title = tr.equipmentType.displayName,
                                            specLine = if (lockReason != null) {
                                                "$lockReason · ${tr.conditionPct.toInt()}% cond"
                                            } else {
                                                "${tr.conditionPct.toInt()}% cond · Resale $${formatCompact(tr.resaleValue)}"
                                            },
                                            priceTag = when {
                                                lockReason != null -> "LOCKED"
                                                sameHub -> "FREE HITCH"
                                                else -> "MOVE $${formatCompact(transferFee)}"
                                            },
                                            accent = if (lockReason != null) Color(0xFF64748B) else SignalEmerald,
                                            selected = false,
                                            enabled = !isMoving && lockReason == null,
                                            thumbnailRes = trSprite?.drawableRes,
                                            thumbnailFit = true,
                                            onClick = { if (lockReason == null) selectedYardTrailer = tr },
                                        )
                                    }
                                }

                                items(availableRigs, key = { it.name }) { eq ->
                                    val isCurrent = !unit.isBobtail && unit.resolvedEquipment == eq
                                    val spec = RealTrailerCatalog.specFor(eq)
                                    val trSprite = com.example.media.RigSpriteLibrary.resolveTrailer(eq)
                                    val lockReason = if (unit.mode == TransportMode.ROAD && !isCurrent) {
                                        VehicleCompatibility.trailerLockReason(eq, draftConfig.chassis, draftConfig.engine)
                                    } else {
                                        null
                                    }
                                    StudioOptionRow(
                                        eyebrow = spec?.oemName?.uppercase(Locale.US) ?: eq.shortLabel,
                                        title = eq.displayName,
                                        specLine = if (lockReason != null) {
                                            "$lockReason · ${"%.2f".format(eq.rateBonus)}× rate"
                                        } else {
                                            "${spec?.axleSpec ?: eq.shortLabel} · ${"%.2f".format(eq.rateBonus)}× rate · ${eq.tagline}"
                                        },
                                        priceTag = when {
                                            isCurrent -> "HITCHED"
                                            lockReason != null -> "LOCKED"
                                            else -> "$${formatCompact(eq.upfitCost)}"
                                        },
                                        accent = if (lockReason != null) Color(0xFF64748B) else eq.accent,
                                        selected = draftConfig.equipmentType == eq,
                                        enabled = !isMoving && (isCurrent || lockReason == null),
                                        thumbnailRes = trSprite?.drawableRes,
                                        thumbnailFit = true,
                                        onClick = {
                                            if (isCurrent || lockReason == null) {
                                                draftConfig = draftConfig.copy(equipmentType = eq)
                                            }
                                        },
                                    )
                                }

                                if (unit.mode == TransportMode.ROAD) {
                                    item(key = "buy_standalone_shortcut") {
                                        StudioOptionRow(
                                            eyebrow = "DEALERSHIP",
                                            title = "Trailer Store",
                                            specLine = "Buy standalone spare trailers for any owned hub yard",
                                            priceTag = "OPEN",
                                            accent = SignalEmerald,
                                            selected = false,
                                            onClick = onOpenShop,
                                        )
                                    }
                                }
                            } else if (rigSubTab == 1) {
                                items(compatibleCabins, key = { "cab_${it.name}" }) { cab ->
                                    val isCurrent = cab == unit.cabin
                                    val fee = if (isCurrent) 0.0 else (cab.cost - unit.cabin.cost).coerceAtLeast(0.0) + 1_400.0
                                    StudioOptionRow(
                                        eyebrow = "CAB · ${cab.sleeperBunks} BUNK",
                                        title = cab.displayName,
                                        specLine = "Fatigue ${(cab.fatigueFactor * 100).roundToInt()}% · Aero ${(cab.aeroFuelFactor * 100).roundToInt()}% · ${cab.engineeringNote}",
                                        priceTag = if (isCurrent) "INSTALLED" else "$${formatCompact(fee)}",
                                        accent = SignalEmerald,
                                        selected = draftConfig.cabin == cab,
                                        enabled = !isMoving,
                                        thumbnailRes = MediaLibrary.Parts.forCabin(cab).previewRes,
                                        onClick = { draftConfig = draftConfig.copy(cabin = cab) },
                                    )
                                }
                            } else {
                                items(TireOption.entries, key = { it.name }) { tir ->
                                    val isCurrent = tir == unit.tire
                                    val fee = if (isCurrent) 0.0 else (tir.cost - unit.tire.cost).coerceAtLeast(0.0) + 900.0
                                    StudioOptionRow(
                                        eyebrow = "TIRE · ${tir.shortLabel}",
                                        title = tir.displayName,
                                        specLine = "Safety ${(tir.gripSafetyFactor * 100).roundToInt()}% · Burn ${(tir.rollingFuelFactor * 100).roundToInt()}% · ${tir.engineeringNote}",
                                        priceTag = if (isCurrent) "INSTALLED" else "$${formatCompact(fee)}",
                                        accent = tir.rimAccent,
                                        selected = draftConfig.tire == tir,
                                        enabled = !isMoving,
                                        thumbnailRes = MediaLibrary.Parts.forTire(tir).previewRes,
                                        onClick = { draftConfig = draftConfig.copy(tire = tir) },
                                    )
                                }
                            }
                        }
                    }

                    selectedYardTrailer?.let { yardTr ->
                        val sameHub = yardTr.currentHubCode == unit.currentHubCode
                        val moveFee = if (sameHub) 0.0 else {
                            (WorldCatalog.distanceKm(yardTr.currentHubCode, unit.currentHubCode) * 0.75)
                                .roundToInt().toDouble().coerceIn(350.0, 2_500.0)
                        }
                        AlertDialog(
                            onDismissRequest = { selectedYardTrailer = null },
                            containerColor = Color(0xFF181D25),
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

                WorkshopTab.PAINT_ID -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        StudioPaintAndPlatePanel(
                            selectedLiveryIndex = draftConfig.liveryIndex,
                            brandAccent = accent,
                            platePreview = normalizedDraftPlate,
                            isGovRegistered = unit.isGovRegistered,
                            plateEnabled = unit.mode == TransportMode.ROAD && !isMoving,
                            plateSubLabel = when {
                                unit.mode != TransportMode.ROAD -> "Road tractors only"
                                isMoving -> "Return to hub to stamp new plate"
                                else -> "Tap to stamp custom tag • Permits at Gov Center"
                            },
                            platePriceLabel = if (normalizedDraftPlate == unit.displayPlate) "CURRENT" else "$450",
                            plateTestTag = "workshop_plate_input",
                            onSelectLivery = { idx -> draftConfig = draftConfig.copy(liveryIndex = idx) },
                            onPlateClick = { if (unit.mode == TransportMode.ROAD && !isMoving) showPlateDialog = true },
                        )
                    }
                }
            }
        }

        // === 6. BOTTOM DOCKED INSTALL / PAINT ACTION BAR ===
        HorizontalDivider(color = workshopAccent.copy(alpha = 0.35f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF11151C))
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
                accent = workshopAccent,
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
            accent = workshopAccent,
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

@Composable
private fun CompactUnitKpi(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MonoSmall.copy(color = color, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp),
            maxLines = 1,
        )
        Text(
            text = label,
            style = MonoSmall.copy(color = InkMuted, fontSize = 7.5.sp, letterSpacing = 0.6.sp),
            maxLines = 1,
        )
    }
}
