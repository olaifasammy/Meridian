package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.audio.GameSfx
import com.example.audio.MusicTrack
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald

enum class GameTab(val label: String) {
    MAP("Map"),
    CONTRACTS("Jobs"),
    FLEET("HQ Depot"),
}

enum class WorldRegion(
    val code: String,
    val displayName: String,
    val subtitle: String,
    val unlocked: Boolean,
) {
    EUROPE("EU", "Europe", "64 real ports, airports & highway hubs across Europe", true),
    NORTH_AMERICA("NA", "North America", "Transcontinental rail, port & I-80 corridors", false),
    AFRICA("AF", "Africa", "Atlantic, Mediterranean & Cape sea gateways", false),
    MIDDLE_EAST("ME", "Middle East", "Gulf air cargo & Suez maritime bridges", false),
    ASIA_PACIFIC("APAC", "Asia-Pacific", "Pacific mega-ports & manufacturing belts", false),
}

enum class TruckSegment(
    val label: String,
    val shortLabel: String,
    val badgeCode: String,
    val accent: Color,
) {
    EUROPE("Europe", "EUROPE", "EU", HighwayAmber),
    AMERICA("America", "AMERICA", "US", Color(0xFFEF4444)),
    ASIA("Asia", "ASIA", "ASIA", Color(0xFFFF7043)),
    ELECTRIC("E-Trucks", "E-TRUCKS", "EV", SignalEmerald),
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

enum class EquipmentType(
    val displayName: String,
    val shortLabel: String,
    val mode: TransportMode,
    val rateBonus: Double,
    val payloadMultiplier: Double,
    val upfitCost: Double,
    val accent: Color,
    val tagline: String,
) {
    // Highway Road Trailer & Rig Types
    CURTAINSIDER(
        displayName = "Curtain Side (Tautliner)",
        shortLabel = "CURTAIN SIDE",
        mode = TransportMode.ROAD,
        rateBonus = 1.00,
        payloadMultiplier = 1.00,
        upfitCost = 8_500.0,
        accent = HighwayAmber,
        tagline = "Side-loading tarpaulin trailer for Euro-pallets, beverages & industrial retail.",
    ),
    DRY_VAN(
        displayName = "Dry Box Van",
        shortLabel = "DRY VAN",
        mode = TransportMode.ROAD,
        rateBonus = 1.08,
        payloadMultiplier = 0.98,
        upfitCost = 9_600.0,
        accent = Color(0xFF90CAF9),
        tagline = "Sealed weatherproof box trailer for electronics, parcels & ambient pharma.",
    ),
    REEFER(
        displayName = "Refrigerated (Reefer)",
        shortLabel = "REEFER",
        mode = TransportMode.ROAD,
        rateBonus = 1.24,
        payloadMultiplier = 0.92,
        upfitCost = 16_800.0,
        accent = MaritimeCyan,
        tagline = "Active -30°C to +15°C thermal trailer for biologics, fresh seafood & produce.",
    ),
    FLATBED(
        displayName = "Flatbed / Open Deck",
        shortLabel = "FLATBED",
        mode = TransportMode.ROAD,
        rateBonus = 1.12,
        payloadMultiplier = 1.08,
        upfitCost = 11_200.0,
        accent = Color(0xFFFFB74D),
        tagline = "Open-deck lashing platform for steel coils, glulam timber, pipes & prefab.",
    ),
    LOWBOY(
        displayName = "Heavy Lowboy",
        shortLabel = "HEAVY LOWBOY",
        mode = TransportMode.ROAD,
        rateBonus = 1.32,
        payloadMultiplier = 1.26,
        upfitCost = 26_500.0,
        accent = Color(0xFFFF7043),
        tagline = "Drop-deck multi-axle low-loader for excavators, turbines & CNC presses.",
    ),
    DOUBLE_TRAILER(
        displayName = "Double Trailer (EcoCombi)",
        shortLabel = "DOUBLE TRAILER",
        mode = TransportMode.ROAD,
        rateBonus = 1.22,
        payloadMultiplier = 1.34,
        upfitCost = 22_000.0,
        accent = SignalEmerald,
        tagline = "25.25m high-volume articulated B-double for dense linehaul & JIT auto plants.",
    ),
    INTERMODAL(
        displayName = "Intermodal ISO Chassis",
        shortLabel = "INTERMODAL",
        mode = TransportMode.ROAD,
        rateBonus = 1.14,
        payloadMultiplier = 1.06,
        upfitCost = 12_800.0,
        accent = Color(0xFF4DD0E1),
        tagline = "Twistlock skeletal chassis for 20ft/40ft/45ft sea-rail-road ISO containers.",
    ),
    TANKER(
        displayName = "Bulk & Liquid Tanker",
        shortLabel = "TANKER / SILO",
        mode = TransportMode.ROAD,
        rateBonus = 1.20,
        payloadMultiplier = 1.05,
        upfitCost = 19_200.0,
        accent = Color(0xFFCE93D8),
        tagline = "Pressurized stainless barrel & dry-bulk silo for olive oil, wine, chemicals & flour.",
    ),

    // Maritime Sea Vessel Rig Types
    SEA_CONTAINER(
        displayName = "Cellular Container Vessel",
        shortLabel = "ISO VESSEL",
        mode = TransportMode.SEA,
        rateBonus = 1.05,
        payloadMultiplier = 1.00,
        upfitCost = 36_000.0,
        accent = MaritimeCyan,
        tagline = "20ft/40ft ISO container stacks linking deepwater terminals & feeder ports.",
    ),
    SEA_REEFER(
        displayName = "Reefer Container Carrier",
        shortLabel = "SEA REEFER",
        mode = TransportMode.SEA,
        rateBonus = 1.24,
        payloadMultiplier = 0.94,
        upfitCost = 48_000.0,
        accent = Color(0xFF80DEEA),
        tagline = "High-plug powered reefer slots for chilled seafood, citrus & cold pharma.",
    ),
    SEA_HEAVY_RORO(
        displayName = "Heavy-Lift / Ro-Ro Carrier",
        shortLabel = "HEAVY RO-RO",
        mode = TransportMode.SEA,
        rateBonus = 1.30,
        payloadMultiplier = 1.18,
        upfitCost = 58_000.0,
        accent = HighwayAmber,
        tagline = "Reinforced roll-on/roll-off deck for turbines, machinery, vehicles & steel.",
    ),

    // Air Cargo Deck Types
    AIR_ULD(
        displayName = "Main-Deck ULD Freighter",
        shortLabel = "AIR ULD",
        mode = TransportMode.AIR,
        rateBonus = 1.06,
        payloadMultiplier = 1.00,
        upfitCost = 44_000.0,
        accent = SignalEmerald,
        tagline = "Rapid AKE/PMC palletized air deck for electronics, semiconductors & urgent express.",
    ),
    AIR_ENVIROTAINER(
        displayName = "Active Pharma Envirotainer",
        shortLabel = "AIR REEFER",
        mode = TransportMode.AIR,
        rateBonus = 1.28,
        payloadMultiplier = 0.94,
        upfitCost = 62_000.0,
        accent = MaritimeCyan,
        tagline = "Temperature-stabilized active air pods for global biologics & cryo vaccines.",
    ),
    AIR_OUTSIZED(
        displayName = "Nose-Load Heavy Deck",
        shortLabel = "OUTSIZED AIR",
        mode = TransportMode.AIR,
        rateBonus = 1.34,
        payloadMultiplier = 1.15,
        upfitCost = 76_000.0,
        accent = HighwayAmber,
        tagline = "Reinforced nose-door airframe deck for jet engines, lithography & heavy turbines.",
    );

    fun canHaul(required: EquipmentType): Boolean = this == required

    companion object {
        fun forMode(mode: TransportMode): List<EquipmentType> = entries.filter { it.mode == mode }

        fun resolveFromConfig(config: String, mode: TransportMode, templateId: String): EquipmentType {
            runCatching { valueOf(config) }.getOrNull()?.takeIf { it.mode == mode }?.let { return it }
            return when (config.lowercase()) {
                "cold-chain" -> when (mode) {
                    TransportMode.ROAD -> REEFER
                    TransportMode.SEA -> SEA_REEFER
                    TransportMode.AIR -> AIR_ENVIROTAINER
                }
                "heavy bulk" -> when (mode) {
                    TransportMode.ROAD -> LOWBOY
                    TransportMode.SEA -> SEA_HEAVY_RORO
                    TransportMode.AIR -> AIR_OUTSIZED
                }
                "express tech" -> when (mode) {
                    TransportMode.ROAD -> DRY_VAN
                    TransportMode.SEA -> SEA_CONTAINER
                    TransportMode.AIR -> AIR_ULD
                }
                else -> WorldCatalog.templates.firstOrNull { it.modelId == templateId }?.defaultEquipment
                    ?: when (mode) {
                        TransportMode.ROAD -> CURTAINSIDER
                        TransportMode.SEA -> SEA_CONTAINER
                        TransportMode.AIR -> AIR_ULD
                    }
            }
        }
    }
}

@Immutable
data class FreightProduct(
    val id: String,
    val name: String,
    val category: CargoType,
    val equipmentType: EquipmentType,
    val handlingTag: String,
    val minTons: Int,
    val maxTons: Int,
    val rateMultiplier: Double = 1.0,
)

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
    val defaultEquipment: EquipmentType = when (mode) {
        TransportMode.ROAD -> EquipmentType.CURTAINSIDER
        TransportMode.SEA -> EquipmentType.SEA_CONTAINER
        TransportMode.AIR -> EquipmentType.AIR_ULD
    },
    val engineSpec: String = "Euro 6 Turbo Diesel",
    val co2Rating: String = "B+",
    val description: String = "Engineered for high-uptime commercial logistics.",
    val defaultChassis: ChassisConfig = ChassisConfig.CHASSIS_4X2,
    val defaultEngine: EngineOption = EngineOption.ENG_D13_460,
    val defaultCabin: CabinOption = CabinOption.CAB_SLEEPER,
    val defaultTank: TankOption = TankOption.TANK_1000,
    val defaultTire: TireOption = TireOption.TIRE_ALL_ROUTE,
    val segment: TruckSegment = TruckSegment.EUROPE,
    val isElectric: Boolean = false,
)

@Immutable
data class ActiveAssignment(
    val contractId: String,
    val originCode: String,
    val destCode: String,
    val cargo: CargoType,
    val equipmentType: EquipmentType = EquipmentType.CURTAINSIDER,
    val productName: String = "",
    val handlingTag: String = "",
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
    val displayProduct: String
        get() = productName.ifBlank { cargo.label }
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
    val driverId: String = "",
    val driverName: String,
    val driverFatiguePct: Double = 10.0,
    val status: UnitStatus = UnitStatus.IDLE,
    val statusTimerHours: Double = 0.0,
    val operationalState: OperationalState = OperationalState.STATIONED,
    val currentSpeedKmh: Double = 0.0,
    val targetSpeedKmh: Double = 0.0,
    val fuelPct: Double = 100.0,
    val engineRunning: Boolean = false,
    val phaseTimerHours: Double = 0.0,
    val drivingHoursSinceRest: Double = 0.0,
    val dotViolationsCount: Int = 0,
    val assignment: ActiveAssignment? = null,
    val lifetimeProfit: Double = 0.0,
    val deliveriesCompleted: Int = 0,
    val purchasePrice: Double = 0.0,
    val cumulativeMaintenanceCost: Double = 0.0,
    val incidentsCount: Int = 0,
    val ageRating: Double = 1.0,
    val liveryIndex: Int = 0,
    val cargoConfig: String = "Balanced",
    val chassis: ChassisConfig = ChassisConfig.CHASSIS_4X2,
    val engine: EngineOption = EngineOption.ENG_D13_460,
    val cabin: CabinOption = CabinOption.CAB_SLEEPER,
    val tank: TankOption = TankOption.TANK_1000,
    val tire: TireOption = TireOption.TIRE_ALL_ROUTE,
    val maxRangeKm: Int = 2400,
    val plateNumber: String = "",
    val isGovRegistered: Boolean = false,
    val isBobtail: Boolean = false,
) {
    val resolvedEquipment: EquipmentType
        get() = EquipmentType.resolveFromConfig(cargoConfig, mode, templateId)
    fun canHaul(required: EquipmentType): Boolean {
        if (mode != required.mode) return false
        if (mode == TransportMode.ROAD && isBobtail) return false
        return resolvedEquipment.canHaul(required)
    }
    val wearFactor: Double
        get() = if (mode == TransportMode.ROAD) {
            (chassis.wearFactor * engine.wearFactor * tire.wearFactor).coerceIn(0.55, 1.35)
        } else 1.0
    val fatigueFactor: Double
        get() = if (mode == TransportMode.ROAD) cabin.fatigueFactor.coerceIn(0.65, 1.25) else 1.0
    val gripSafetyFactor: Double
        get() = if (mode == TransportMode.ROAD) tire.gripSafetyFactor else 1.0
    val displayPlate: String
        get() = plateNumber.ifBlank { "EU-TMP-${id.takeLast(3).uppercase()}" }
    val effectivePurchasePrice: Double
        get() = if (purchasePrice > 0.0) purchasePrice
        else WorldCatalog.templates.firstOrNull { it.modelId == templateId }?.purchasePrice ?: 68_000.0
    val wearPct: Double get() = (100.0 - conditionPct).coerceIn(0.0, 100.0)
    val effectiveOperationalState: OperationalState
        get() = when {
            status == UnitStatus.BROKEN_DOWN -> OperationalState.BREAKDOWN
            status == UnitStatus.MAINTENANCE -> OperationalState.REPAIRING
            status == UnitStatus.RESTING -> if (operationalState == OperationalState.CHARGING) OperationalState.CHARGING else OperationalState.RESTING
            status == UnitStatus.IDLE -> when (operationalState) {
                OperationalState.OFFLOADING,
                OperationalState.REFUELING,
                OperationalState.CHARGING,
                OperationalState.RESTING,
                OperationalState.STATIONED,
                -> operationalState
                else -> OperationalState.STATIONED
            }
            status == UnitStatus.DELAYED -> OperationalState.DELAYED
            else -> operationalState
        }
    val isLiveMoving: Boolean
        get() = effectiveOperationalState.isMoving && currentSpeedKmh > 0.5
    val speedTrendSymbol: String
        get() = VehicleTelemetryPhysics.speedTrendLabel(currentSpeedKmh, targetSpeedKmh)
    val utilizationPct: Int
        get() = when (effectiveOperationalState) {
            OperationalState.CRUISING, OperationalState.EN_ROUTE, OperationalState.OVERSPEEDING -> 94
            OperationalState.DEPARTING, OperationalState.APPROACHING -> 82
            OperationalState.LOADING, OperationalState.OFFLOADING, OperationalState.STARTING_ENGINE -> 65
            OperationalState.DELAYED, OperationalState.CRAWLING -> 70
            OperationalState.REPAIRING, OperationalState.RESTING, OperationalState.REFUELING, OperationalState.CHARGING -> 35
            OperationalState.BREAKDOWN -> 12
            OperationalState.STATIONED -> 0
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
    val equipmentType: EquipmentType = when (mode) {
        TransportMode.ROAD -> EquipmentType.CURTAINSIDER
        TransportMode.SEA -> EquipmentType.SEA_CONTAINER
        TransportMode.AIR -> EquipmentType.AIR_ULD
    },
    val productName: String = cargo.label,
    val handlingTag: String = "STANDARD",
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
data class OwnedTrailer(
    val id: String,
    val code: String,
    val equipmentType: EquipmentType,
    val currentHubCode: String,
    val conditionPct: Double = 100.0,
    val purchasePrice: Double = 0.0,
    val hitchedToUnitId: String? = null,
) {
    val resaleValue: Double
        get() = purchasePrice * (0.45 + 0.30 * (conditionPct / 100.0))
}

@Immutable
data class PendingFuelOrder(
    val id: String,
    val hubCode: String,
    val liters: Double,
    val costPaid: Double,
    val discountPct: Int,
    val arrivalEpochMs: Long,
)

/**
 * Computes a realistic dynamic city diesel price using a regional multiplier and daily market wave.
 */
fun dynamicCityFuelPrice(hub: Hub, gameDay: Int, baseDieselPrice: Double): Double {
    val codeHash = (hub.code.hashCode() and 0x7FFF)
    val regionalOffset = ((codeHash % 29) - 14) * 0.014 // -19.6% .. +19.6%
    val dailyWave = kotlin.math.sin((gameDay * 0.65) + (codeHash % 17) * 0.41) * 0.09 // +/- 9%
    return (baseDieselPrice * (1.0 + regionalOffset + dailyWave)).coerceIn(0.95, 3.20)
}

/**
 * Returns bulk fuel purchase discount fraction based on liters ordered.
 */
fun fuelBulkDiscountPct(liters: Double): Int = when {
    liters >= 25_000.0 -> 12
    liters >= 15_000.0 -> 9
    liters >= 5_000.0 -> 5
    else -> 0
}

@Immutable
data class MeridianUiState(
    val companyName: String = "Meridian Europe",
    val companyLogoIndex: Int = 0,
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
    val loans: List<LoanFacility> = emptyList(),
    val savingsBalance: Double = 0.0,
    val savingsInterestEarned: Double = 0.0,
    val ledger: List<FinanceTransaction> = emptyList(),
    val dieselPrice: Double = 1.62,
    val jetFuelPrice: Double = 0.94,
    val dieselHistory: List<Float> = listOf(1.54f, 1.56f, 1.59f, 1.58f, 1.61f, 1.64f, 1.62f),
    val netWorthHistory: List<Float> = listOf(148500f, 148500f),
    val totalRevenue: Double = 0.0,
    val totalFuelExpense: Double = 0.0,
    val totalMaintenanceExpense: Double = 0.0,
    val totalPayrollExpense: Double = 0.0,
    val totalInterestExpense: Double = 0.0,
    val totalCapexExpense: Double = 0.0,
    val totalPermitExpense: Double = 0.0,
    val totalCo2Tons: Double = 0.0,
    val reputationXp: Int = 0,
    val totalDeliveries: Int = 0,
    val onTimeDeliveries: Int = 0,
    val unlockedHubCodes: Set<String> = setOf("WAW"),
    val hubLevels: Map<String, Int> = emptyMap(),
    val hubFuelStorageLiters: Map<String, Double> = emptyMap(),
    val pendingFuelOrders: List<PendingFuelOrder> = emptyList(),
    val hubChargingStations: Set<String> = emptySet(),
    val activePermits: Set<String> = emptySet(),
    val borderPreClearanceEnabled: Boolean = false,
    val openedRoutes: List<OpenedRoute> = emptyList(),
    val showSetupWizard: Boolean = false,
    val wizardCompleted: Boolean = false,
    val showWelcomeOverlay: Boolean = false,
    val guideStepIndex: Int = -1, // -1 = inactive/done, 0..5 = live coachmark guide
    val fleet: List<FleetUnit> = emptyList(),
    val trailers: List<OwnedTrailer> = emptyList(),
    val drivers: List<DriverProfile> = emptyList(),
    val hirePool: List<DriverCandidate> = emptyList(),
    val contracts: List<ContractOffer> = emptyList(),
    val activeAuctions: List<JobAuction> = emptyList(),
    val bidWinsCount: Int = 0,
    val storms: List<WeatherStorm> = emptyList(),
    val events: List<GameEvent> = emptyList(),
    val floatingPayouts: List<FloatingPayout> = emptyList(),
    val selectedUnitId: String? = null,
    val gpsInspectorUnitId: String? = null,
    val selectedContractForDispatch: ContractOffer? = null,
    val selectedManufacturerId: String? = null,
    val showProfileSheet: Boolean = false,
    val showAchievementsSheet: Boolean = false,
    val showShopSheet: Boolean = false,
    val showResetConfirm: Boolean = false,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val ambientEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val selectedMusicTrack: MusicTrack = MusicTrack.HORIZON_CRUISE,
    val sfxEvent: Pair<GameSfx, Long>? = null,
    val lastToast: String? = null,
    val claimedAchievementTiers: Map<String, Int> = emptyMap(),
    val claimedAchievementBadges: Set<String> = emptySet(),
) {
    fun hubLevelOf(code: String): Int = hubLevels[code] ?: 1
    fun hubFuelCapacityOf(code: String): Double = 25_000.0 + (hubLevelOf(code) - 1) * 18_000.0
    fun hubFuelStoredOf(code: String): Double = hubFuelStorageLiters[code] ?: 18_000.0
    fun hasChargingStation(code: String): Boolean = code in hubChargingStations
    val reputationLevel: Int get() = 1 + (reputationXp / 400)
    val reputationProgress: Float get() = (reputationXp % 400) / 400f
    val onTimeRatePct: Int
        get() = if (totalDeliveries == 0) 100 else ((onTimeDeliveries * 100) / totalDeliveries).coerceIn(0, 100)
    val totalExpenses: Double
        get() = totalFuelExpense + totalMaintenanceExpense + totalPayrollExpense + totalInterestExpense + totalPermitExpense
    val netOperatingProfit: Double get() = totalRevenue + savingsInterestEarned - totalExpenses
    val fleetBookValue: Double
        get() = fleet.sumOf { unit ->
            val base = WorldCatalog.templates.firstOrNull { it.modelId == unit.templateId }?.purchasePrice ?: 50_000.0
            base * (0.45 + 0.40 * (unit.conditionPct / 100.0))
        }
    val trailerBookValue: Double
        get() = trailers.filter { it.hitchedToUnitId == null }.sumOf { it.resaleValue }
    val spareTrailers: List<OwnedTrailer>
        get() = trailers.filter { it.hitchedToUnitId == null }
    fun spareTrailersAt(hubCode: String): List<OwnedTrailer> =
        trailers.filter { it.hitchedToUnitId == null && it.currentHubCode == hubCode }
    fun attachedTrailerFor(unitId: String): OwnedTrailer? =
        trailers.firstOrNull { it.hitchedToUnitId == unitId }
    fun driverForUnit(unit: FleetUnit): DriverProfile? =
        drivers.firstOrNull { it.id == unit.driverId }
            ?: drivers.firstOrNull { it.assignedUnitId == unit.id }
            ?: drivers.firstOrNull { it.name == unit.driverName }
    val benchDrivers: List<DriverProfile>
        get() = drivers.filter { it.assignedUnitId == null }
    val creditReport: CreditScoreReport get() = FinanceSystem.evaluateCredit(this)
    val totalDailyLoanPayment: Double get() = loans.sumOf { it.dailyTotalDue }
    val totalDailyInterestDue: Double get() = if (loans.isNotEmpty()) loans.sumOf { it.dailyInterest } else loanDebt * 0.015
    val netWorth: Double get() = cash + savingsBalance + fleetBookValue + trailerBookValue - loanDebt
    val creditLimit: Double get() = creditReport.maxLimit
    val divisionFleet: List<FleetUnit> get() = fleet.filter { it.mode == activeDivision }
    val divisionContracts: List<ContractOffer> get() = contracts.filter { it.mode == activeDivision }
    val divisionOpenedRoutes: List<OpenedRoute> get() = openedRoutes.filter { it.mode == activeDivision }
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
    val claimableAchievementsCount: Int
        get() = AchievementsCatalog.claimableCount(this)
}
