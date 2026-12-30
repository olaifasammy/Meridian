package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald

enum class GameTab(val label: String) {
    MAP("Map"),
    CONTRACTS("Loads"),
    FLEET("Fleet"),
    HUBS("Hubs"),
    FINANCE("Ledger"),
}

enum class WorldRegion(
    val code: String,
    val displayName: String,
    val subtitle: String,
    val unlocked: Boolean,
) {
    EUROPE("EU", "Europe", "10 real ports, airports & autobahn hubs", true),
    NORTH_AMERICA("NA", "North America", "Transcontinental rail, port & I-80 corridors", false),
    AFRICA("AF", "Africa", "Atlantic, Mediterranean & Cape sea gateways", false),
    MIDDLE_EAST("ME", "Middle East", "Gulf air cargo & Suez maritime bridges", false),
    ASIA_PACIFIC("APAC", "Asia-Pacific", "Pacific mega-ports & manufacturing belts", false),
}

enum class TransportMode(
    val label: String,
    val shortLabel: String,
    val accent: Color,
    val fuelName: String,
    val co2KgPerTonKm: Double,
    @param:DrawableRes val imageRes: Int,
) {
    ROAD(
        label = "Highway Truck",
        shortLabel = "ROAD",
        accent = HighwayAmber,
        fuelName = "Diesel",
        co2KgPerTonKm = 0.085,
        imageRes = R.drawable.img_fleet_truck,
    ),
    SEA(
        label = "Container Ship",
        shortLabel = "SEA",
        accent = MaritimeCyan,
        fuelName = "Diesel",
        co2KgPerTonKm = 0.014,
        imageRes = R.drawable.img_fleet_ship,
    ),
    AIR(
        label = "Cargo Freighter",
        shortLabel = "AIR",
        accent = SignalEmerald,
        fuelName = "Jet-A",
        co2KgPerTonKm = 0.520,
        imageRes = R.drawable.img_fleet_plane,
    ),
}

enum class CargoType(
    val label: String,
    val rateMultiplier: Double,
    val urgencyHoursFactor: Double,
) {
    GENERAL("General Freight", 1.0, 1.35),
    AUTO_PARTS("Auto Components", 1.25, 1.18),
    COLD_CHAIN("Cold-Chain Pharma", 1.65, 0.92),
    ELECTRONICS("Precision Electronics", 1.55, 1.02),
    INDUSTRIAL("Heavy Machinery", 1.35, 1.45),
    AGRI_BULK("Food & Produce", 1.12, 1.12),
}

enum class UnitStatus(val label: String) {
    IDLE("IDLE"),
    EN_ROUTE("EN ROUTE"),
    DELAYED("WEATHER DELAY"),
    BROKEN_DOWN("BREAKDOWN"),
    MAINTENANCE("SERVICE"),
    RESTING("CREW REST"),
}

enum class EventSeverity {
    INFO,
    SUCCESS,
    WARNING,
    CRITICAL,
}

@Immutable
data class Hub(
    val code: String,
    val name: String,
    val country: String,
    val lat: Double,
    val lon: Double,
    val mapX: Float, // Normalized world map position [0..1]
    val mapY: Float,
    val congestionPct: Int,
    val handlingFee: Double,
    val unlockCost: Double,
    val specialty: String,
    val region: WorldRegion = WorldRegion.EUROPE,
    val supportsRoadHubs: List<String> = emptyList(),
    val supportsSea: Boolean = true,
    val supportsAir: Boolean = true,
    val demandRating: Int = 78, // 0..100 overall cargo demand score
    val allowedCargo: List<CargoType> = CargoType.entries,
    val restrictedCargo: List<CargoType> = emptyList(),
    val terminalTier: String = "Tier 1 Hub",
    val demandProfileNote: String = "Balanced intermodal freight demand.",
    val isStarterHub: Boolean = false,
    val maxLevel: Int = 3,
    val baseUpgradeCost: Double = 32_000.0,
)

@Immutable
data class OpenedRoute(
    val id: String,
    val originCode: String,
    val destCode: String,
    val mode: TransportMode,
    val distanceKm: Double,
    val purchaseCost: Double,
    val dailyDemandTons: Int,
    val demandScore: Int, // 0..100
    val openedDay: Int = 1,
)

@Immutable
data class RouteQuoteDetail(
    val route: OpenedRoute,
    val estimatedHours: Double,
    val estimatedFuelCost: Double,
    val handlingFees: Double,
    val estimatedPayout: Double,
    val estimatedNetProfit: Double,
    val sharedCargo: List<CargoType>,
    val isLongDistanceWarning: Boolean,
    val recommendedRelayHub: Hub?,
    val distanceWarningText: String?,
)

@Immutable
data class ManufacturerBrand(
    val id: String,
    val name: String,
    val country: String,
    val founded: Int,
    val tagline: String,
    val mode: TransportMode,
    val summary: String,
)

@Immutable
data class FleetTemplate(
    val modelId: String,
    val modelName: String,
    val manufacturerId: String,
    val mode: TransportMode,
    val purchasePrice: Double,
    val payloadTons: Double,
    val cruiseSpeedKmh: Double,
    val fuelBurnPerKm: Double, // Liters per km
    val maxRangeKm: Int,
    val upkeepPerHour: Double,
    val minReputation: Int = 1,
    val specTag: String,
    val engineSpec: String = "Euro 6 Turbo Diesel",
    val co2Rating: String = "B+",
    val description: String = "Engineered for high-uptime commercial logistics.",
)

@Immutable
data class ActiveAssignment(
    val contractId: String,
    val originCode: String,
    val destCode: String,
    val cargo: CargoType,
    val payloadTons: Double,
    val totalDistanceKm: Double,
    val traveledKm: Double,
    val payout: Double,
    val urgentBonus: Double,
    val penaltyFee: Double,
    val elapsedHours: Double,
    val slaDeadlineHours: Double,
    val fuelCostPaid: Double,
    val weatherImpacted: Boolean = false,
) {
    val progress: Float
        get() = (traveledKm / totalDistanceKm.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
}

@Immutable
data class FleetUnit(
    val id: String,
    val callsign: String,
    val templateId: String,
    val modelName: String,
    val mode: TransportMode,
    val payloadTons: Double,
    val cruiseSpeedKmh: Double,
    val fuelBurnPerKm: Double,
    val upkeepPerHour: Double,
    val currentHubCode: String,
    val conditionPct: Double = 100.0,
    val odometerKm: Double = 0.0,
    val driverName: String,
    val driverFatiguePct: Double = 10.0,
    val status: UnitStatus = UnitStatus.IDLE,
    val statusTimerHours: Double = 0.0,
    val assignment: ActiveAssignment? = null,
    val lifetimeProfit: Double = 0.0,
    val deliveriesCompleted: Int = 0,
    val purchasePrice: Double = 0.0,
    val cumulativeMaintenanceCost: Double = 0.0,
    val incidentsCount: Int = 0,
    val ageRating: Double = 1.0,
    val liveryIndex: Int = 0,
    val cargoConfig: String = "Balanced",
) {
    val effectivePurchasePrice: Double
        get() = if (purchasePrice > 0.0) purchasePrice
        else WorldCatalog.templates.firstOrNull { it.modelId == templateId }?.purchasePrice ?: 68_000.0
    val wearPct: Double get() = (100.0 - conditionPct).coerceIn(0.0, 100.0)
    val utilizationPct: Int
        get() = when (status) {
            UnitStatus.EN_ROUTE -> 92
            UnitStatus.DELAYED -> 74
            UnitStatus.MAINTENANCE, UnitStatus.RESTING -> 35
            UnitStatus.BROKEN_DOWN -> 12
            UnitStatus.IDLE -> 0
        }
    val resaleValue: Double
        get() = effectivePurchasePrice * (0.42 + 0.36 * (conditionPct / 100.0))
    val profitabilityPct: Int
        get() = ((lifetimeProfit / effectivePurchasePrice.coerceAtLeast(1.0)) * 100.0).toInt()
}

@Immutable
data class ContractOffer(
    val id: String,
    val originCode: String,
    val destCode: String,
    val mode: TransportMode,
    val cargo: CargoType,
    val payloadTons: Double,
    val distanceKm: Double,
    val basePayout: Double,
    val urgentBonus: Double,
    val penaltyFee: Double,
    val slaHours: Double,
    val expiresInHours: Double,
)

@Immutable
data class WeatherStorm(
    val id: String,
    val name: String,
    val mapX: Float,
    val mapY: Float,
    val radius: Float, // normalized map radius
    val velocityX: Float,
    val severity: Double, // 0.25..0.55 speed reduction
)

@Immutable
data class GameEvent(
    val id: Long,
    val day: Int,
    val hour: Int,
    val title: String,
    val detail: String,
    val severity: EventSeverity,
)

@Immutable
data class FloatingPayout(
    val id: Long,
    val mapX: Float,
    val mapY: Float,
    val text: String,
    val isPositive: Boolean,
    val age: Float = 0f, // 0f..1f
)

@Immutable
data class MeridianUiState(
    val companyName: String = "Meridian Europe",
    val hqHubCode: String = "RTM",
    val activeRegion: WorldRegion = WorldRegion.EUROPE,
    val hasExistingSave: Boolean = false,
    val showWelcomeScreen: Boolean = true,
    val lastSavedEpochMs: Long = 0L,
    val activeTab: GameTab = GameTab.MAP,
    val activeDivision: TransportMode = TransportMode.ROAD,
    val simSpeed: Int = 3, // Fixed 3x real-world time progression
    val gameDay: Int = 1,
    val gameHourFloat: Double = 6.0,
    val cash: Double = 148_500.0,
    val gold: Int = 75,
    val loanDebt: Double = 0.0,
    val dieselPrice: Double = 1.62,
    val jetFuelPrice: Double = 0.94,
    val dieselHistory: List<Float> = listOf(1.54f, 1.56f, 1.59f, 1.58f, 1.61f, 1.64f, 1.62f),
    val netWorthHistory: List<Float> = listOf(148500f, 148500f),
    val totalRevenue: Double = 0.0,
    val totalFuelExpense: Double = 0.0,
    val totalMaintenanceExpense: Double = 0.0,
    val totalPayrollExpense: Double = 0.0,
    val totalInterestExpense: Double = 0.0,
    val totalCo2Tons: Double = 0.0,
    val reputationXp: Int = 0,
    val totalDeliveries: Int = 0,
    val onTimeDeliveries: Int = 0,
    val unlockedHubCodes: Set<String> = setOf("WAW"),
    val hubLevels: Map<String, Int> = emptyMap(),
    val openedRoutes: List<OpenedRoute> = emptyList(),
    val showSetupWizard: Boolean = false,
    val wizardCompleted: Boolean = false,
    val showWelcomeOverlay: Boolean = false,
    val guideStepIndex: Int = -1, // -1 = inactive/done, 0..5 = live coachmark guide
    val fleet: List<FleetUnit> = emptyList(),
    val contracts: List<ContractOffer> = emptyList(),
    val storms: List<WeatherStorm> = emptyList(),
    val events: List<GameEvent> = emptyList(),
    val floatingPayouts: List<FloatingPayout> = emptyList(),
    val selectedUnitId: String? = null,
    val gpsInspectorUnitId: String? = null,
    val selectedContractForDispatch: ContractOffer? = null,
    val selectedManufacturerId: String? = null,
    val showProfileSheet: Boolean = false,
    val showShopSheet: Boolean = false,
    val showResetConfirm: Boolean = false,
    val soundEnabled: Boolean = true,
    val lastToast: String? = null,
) {
    fun hubLevelOf(code: String): Int = hubLevels[code] ?: 1
    val reputationLevel: Int get() = 1 + (reputationXp / 400)
    val reputationProgress: Float get() = (reputationXp % 400) / 400f
    val onTimeRatePct: Int
        get() = if (totalDeliveries == 0) 100 else ((onTimeDeliveries * 100) / totalDeliveries).coerceIn(0, 100)
    val totalExpenses: Double
        get() = totalFuelExpense + totalMaintenanceExpense + totalPayrollExpense + totalInterestExpense
    val netOperatingProfit: Double get() = totalRevenue - totalExpenses
    val fleetBookValue: Double
        get() = fleet.sumOf { unit ->
            val base = WorldCatalog.templates.firstOrNull { it.modelId == unit.templateId }?.purchasePrice ?: 50_000.0
            base * (0.45 + 0.40 * (unit.conditionPct / 100.0))
        }
    val netWorth: Double get() = cash + fleetBookValue - loanDebt
    val creditLimit: Double get() = (250_000.0 + (reputationLevel - 1) * 180_000.0 + fleetBookValue * 0.4)
    val divisionFleet: List<FleetUnit> get() = fleet.filter { it.mode == activeDivision }
    val divisionContracts: List<ContractOffer> get() = contracts.filter { it.mode == activeDivision }
    val divisionActiveCount: Int
        get() = divisionFleet.count { it.status == UnitStatus.EN_ROUTE || it.status == UnitStatus.DELAYED }
    val divisionBookValue: Double
        get() = divisionFleet.sumOf { unit ->
            val base = WorldCatalog.templates.firstOrNull { it.modelId == unit.templateId }?.purchasePrice ?: 50_000.0
            base * (0.45 + 0.40 * (unit.conditionPct / 100.0))
        }
    val divisionDeliveries: Int get() = divisionFleet.sumOf { it.deliveriesCompleted }
    val divisionLifetimeProfit: Double get() = divisionFleet.sumOf { it.lifetimeProfit }
    val activeUnitsCount: Int
        get() = fleet.count { it.status == UnitStatus.EN_ROUTE || it.status == UnitStatus.DELAYED }
    val alertUnitsCount: Int
        get() = divisionFleet.count { it.status == UnitStatus.BROKEN_DOWN || it.conditionPct < 30.0 || it.driverFatiguePct > 85.0 }
}
