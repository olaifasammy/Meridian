package com.example.game

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald
import kotlin.math.roundToInt

/**
 * Real-life axle & frame configurations. Every chassis physically changes GCW limit,
 * max payload capacity, fuel rolling losses, frame wear, and grade traction.
 */
enum class ChassisConfig(
    val displayName: String,
    val shortLabel: String,
    val axles: Int,
    val drivenAxles: Int,
    val gcwLimitTons: Double,
    val payloadBonusTons: Double,
    val fuelFactor: Double,
    val wearFactor: Double,
    val tractionRating: Int,
    val cost: Double,
    val accent: Color,
    val engineeringNote: String,
) {
    CHASSIS_4X2(
        displayName = "4×2 Euro Tractor",
        shortLabel = "4×2",
        axles = 2,
        drivenAxles = 1,
        gcwLimitTons = 40.0,
        payloadBonusTons = 0.0,
        fuelFactor = 0.96,
        wearFactor = 1.04,
        tractionRating = 74,
        cost = 0.0,
        accent = Color(0xFF90CAF9),
        engineeringNote = "Lightest curb weight and lowest driveline drag for standard 40t EU motorway freight.",
    ),
    CHASSIS_6X2(
        displayName = "6×2 Tag-Lift Pusher",
        shortLabel = "6×2",
        axles = 3,
        drivenAxles = 1,
        gcwLimitTons = 44.0,
        payloadBonusTons = 4.0,
        fuelFactor = 1.01,
        wearFactor = 0.93,
        tractionRating = 84,
        cost = 18_500.0,
        accent = MaritimeCyan,
        engineeringNote = "Liftable pusher axle handles 44t intermodal & heavy reefer loads while sparing rear tire scrub.",
    ),
    CHASSIS_6X4(
        displayName = "6×4 Twin-Drive Heavy",
        shortLabel = "6×4",
        axles = 3,
        drivenAxles = 2,
        gcwLimitTons = 62.0,
        payloadBonusTons = 8.5,
        fuelFactor = 1.09,
        wearFactor = 0.85,
        tractionRating = 95,
        cost = 36_000.0,
        accent = HighwayAmber,
        engineeringNote = "Dual-drive tandem bogie delivers mountain grade traction and high structural longevity.",
    ),
    CHASSIS_8X4(
        displayName = "8×4 Heavy Ballast",
        shortLabel = "8×4",
        axles = 4,
        drivenAxles = 2,
        gcwLimitTons = 90.0,
        payloadBonusTons = 15.0,
        fuelFactor = 1.18,
        wearFactor = 0.77,
        tractionRating = 99,
        cost = 58_000.0,
        accent = Color(0xFFFF7043),
        engineeringNote = "Quad-axle reinforced ballast frame certified for lowboy turbines, excavators & 60t+ charters.",
    ),
}

/**
 * Real-world European diesel powertrains with authentic Horsepower (HP), Torque (Nm),
 * displacement, climb/cruise velocity delta, and thermal wear characteristics.
 */
enum class EngineOption(
    val displayName: String,
    val shortLabel: String,
    val hp: Int,
    val torqueNm: Int,
    val displacementL: Double,
    val speedBonusKmh: Double,
    val fuelFactor: Double,
    val wearFactor: Double,
    val cost: Double,
    val euroStandard: String,
    val engineeringNote: String,
) {
    ENG_D13_460(
        displayName = "Volvo D13K 460",
        shortLabel = "460 HP",
        hp = 460,
        torqueNm = 2300,
        displacementL = 12.8,
        speedBonusKmh = -2.0,
        fuelFactor = 0.89,
        wearFactor = 0.94,
        cost = 0.0,
        euroStandard = "Euro 6 Step-E",
        engineeringNote = "Thrifty 12.8L inline-6 tuned for maximum profit margin on flat regional & retail corridors.",
    ),
    ENG_D13TC_500(
        displayName = "Volvo D13TC 500 I-Save",
        shortLabel = "500 HP",
        hp = 500,
        torqueNm = 2800,
        displacementL = 12.8,
        speedBonusKmh = 1.5,
        fuelFactor = 0.85,
        wearFactor = 0.91,
        cost = 13_500.0,
        euroStandard = "Euro 6 Turbo-Compound",
        engineeringNote = "Exhaust energy recovery turbine boosts low-RPM torque while achieving industry-best fuel economy.",
    ),
    ENG_MAN_520(
        displayName = "MAN D2676 LF78 520",
        shortLabel = "520 HP",
        hp = 520,
        torqueNm = 2650,
        displacementL = 12.4,
        speedBonusKmh = 2.0,
        fuelFactor = 0.91,
        wearFactor = 0.92,
        cost = 16_000.0,
        euroStandard = "Euro 6e",
        engineeringNote = "Lightweight German long-haul six with crisp Predictive Cruise response and low maintenance drag.",
    ),
    ENG_OM471_530(
        displayName = "Mercedes OM 471 Gen-3 530",
        shortLabel = "530 HP",
        hp = 530,
        torqueNm = 2600,
        displacementL = 12.8,
        speedBonusKmh = 3.0,
        fuelFactor = 0.92,
        wearFactor = 0.93,
        cost = 18_500.0,
        euroStandard = "Euro 6e",
        engineeringNote = "Asymmetric twin-scroll turbo delivers rapid motorway acceleration for tight reefer SLAs.",
    ),
    ENG_DC13_560(
        displayName = "Scania Super 13L 560",
        shortLabel = "560 HP",
        hp = 560,
        torqueNm = 2800,
        displacementL = 12.7,
        speedBonusKmh = 4.0,
        fuelFactor = 0.90,
        wearFactor = 0.89,
        cost = 24_500.0,
        euroStandard = "Euro 6 Super",
        engineeringNote = "Dual-overhead-camshaft Swedish powerhouse delivering 50%+ thermal efficiency at high cruise speeds.",
    ),
    ENG_MAN_640(
        displayName = "MAN D3876 Heavy 640",
        shortLabel = "640 HP",
        hp = 640,
        torqueNm = 3000,
        displacementL = 15.2,
        speedBonusKmh = 5.5,
        fuelFactor = 1.06,
        wearFactor = 0.89,
        cost = 34_500.0,
        euroStandard = "Euro 6d Heavy",
        engineeringNote = "Big-bore 15.2L torque monster engineered to haul 25.25m doubles & heavy steel up Alpine grades.",
    ),
    ENG_D16K_750(
        displayName = "Volvo D16K 750 Flagship",
        shortLabel = "750 HP",
        hp = 750,
        torqueNm = 3550,
        displacementL = 16.1,
        speedBonusKmh = 7.0,
        fuelFactor = 1.14,
        wearFactor = 0.88,
        cost = 47_500.0,
        euroStandard = "Euro 6 Heavy",
        engineeringNote = "16.1L heavy haul benchmark pulling 44t+ payloads at full highway pace without losing momentum.",
    ),
    ENG_DC16_770(
        displayName = "Scania DC16 V8 770",
        shortLabel = "770 HP V8",
        hp = 770,
        torqueNm = 3700,
        displacementL = 16.4,
        speedBonusKmh = 8.5,
        fuelFactor = 1.18,
        wearFactor = 0.85,
        cost = 56_000.0,
        euroStandard = "Euro 6 V8 Flagship",
        engineeringNote = "Europe's most powerful production V8—unrivaled 3,700 Nm pulling force for oversize lowboys & express runs.",
    );

    companion object {
        fun forBrand(manufacturerId: String): List<EngineOption> = when (manufacturerId) {
            "volvo" -> listOf(ENG_D13_460, ENG_D13TC_500, ENG_D16K_750, ENG_DC16_770)
            "mercedes" -> listOf(ENG_D13_460, ENG_OM471_530, ENG_MAN_640, ENG_D16K_750)
            "scania" -> listOf(ENG_D13TC_500, ENG_DC13_560, ENG_D16K_750, ENG_DC16_770)
            "man" -> listOf(ENG_D13_460, ENG_MAN_520, ENG_MAN_640, ENG_D16K_750)
            else -> entries
        }
    }
}

/**
 * Tractor cabin styles affecting aerodynamic drag (fuel) and driver fatigue rate on live runs.
 */
enum class CabinOption(
    val displayName: String,
    val shortLabel: String,
    val aeroFuelFactor: Double,
    val fatigueFactor: Double,
    val sleeperBunks: Int,
    val roofHeightRatio: Float,
    val cost: Double,
    val engineeringNote: String,
) {
    CAB_DAY(
        displayName = "Day / Low-Roof Cab",
        shortLabel = "DAY CAB",
        aeroFuelFactor = 1.04,
        fatigueFactor = 1.18,
        sleeperBunks = 0,
        roofHeightRatio = 0.72f,
        cost = 0.0,
        engineeringNote = "Light regional cab with zero sleeper berth; drivers accumulate fatigue 18% faster.",
    ),
    CAB_SLEEPER(
        displayName = "Continental Sleeper",
        shortLabel = "SLEEPER",
        aeroFuelFactor = 1.00,
        fatigueFactor = 1.00,
        sleeperBunks = 1,
        roofHeightRatio = 0.86f,
        cost = 7_800.0,
        engineeringNote = "Single-bunk sleeper with standard roof spoiler for multi-day domestic routes.",
    ),
    CAB_HIGHLINE(
        displayName = "Aero High-Roof Sleeper",
        shortLabel = "AERO HIGH",
        aeroFuelFactor = 0.94,
        fatigueFactor = 0.84,
        sleeperBunks = 2,
        roofHeightRatio = 1.00f,
        cost = 17_800.0,
        engineeringNote = "Wind-tunnel roof deflector slices aerodynamic drag by 6% and eases crew fatigue by 16%.",
    ),
    CAB_XXL_COMMANDER(
        displayName = "XXL Executive Longline",
        shortLabel = "XXL CAB",
        aeroFuelFactor = 0.93,
        fatigueFactor = 0.72,
        sleeperBunks = 2,
        roofHeightRatio = 1.08f,
        cost = 29_500.0,
        engineeringNote = "Extended flat-floor cabin with pneumatic seat isolation; slashes driver fatigue by 28%.",
    ),
}

/**
 * Chassis fuel tank configurations determining real fuel reserve & maximum operating range (km).
 */
enum class TankOption(
    val displayName: String,
    val shortLabel: String,
    val liters: Int,
    val weightPenaltyTons: Double,
    val visualLengthRatio: Float,
    val cost: Double,
    val engineeringNote: String,
) {
    TANK_600(
        displayName = "600L Single Aluminum",
        shortLabel = "600 L",
        liters = 600,
        weightPenaltyTons = 0.0,
        visualLengthRatio = 0.50f,
        cost = 0.0,
        engineeringNote = "Compact lightweight single tank maximizing payload (~1,800 km range).",
    ),
    TANK_1000(
        displayName = "1,000L Dual Long-Haul",
        shortLabel = "1,000 L",
        liters = 1000,
        weightPenaltyTons = 0.4,
        visualLengthRatio = 0.76f,
        cost = 8_600.0,
        engineeringNote = "Twin side saddle tanks built for seamless cross-border corridors (~3,000 km range).",
    ),
    TANK_1450(
        displayName = "1,450L Expedition Twin",
        shortLabel = "1,450 L",
        liters = 1450,
        weightPenaltyTons = 0.8,
        visualLengthRatio = 1.00f,
        cost = 15_200.0,
        engineeringNote = "Maximum European transcontinental reserve (~4,200+ km range) with minimal refueling downtime.",
    ),
}

/**
 * Commercial tire compounds impacting rolling fuel efficiency, cruise speed, wear rate, and blowout safety.
 */
enum class TireOption(
    val displayName: String,
    val shortLabel: String,
    val rollingFuelFactor: Double,
    val gripSafetyFactor: Double,
    val wearFactor: Double,
    val speedDeltaKmh: Double,
    val cost: Double,
    val rimAccent: Color,
    val engineeringNote: String,
) {
    TIRE_ALL_ROUTE(
        displayName = "Continental EcoPlus All-Route",
        shortLabel = "ALL-ROUTE",
        rollingFuelFactor = 1.00,
        gripSafetyFactor = 1.00,
        wearFactor = 1.00,
        speedDeltaKmh = 0.0,
        cost = 0.0,
        rimAccent = Color(0xFFB0BEC5),
        engineeringNote = "Balanced OEM highway rubber offering predictable wet braking and standard wear.",
    ),
    TIRE_ECO_ROLL(
        displayName = "Michelin X Line Energy (AAA)",
        shortLabel = "ECO ROLL",
        rollingFuelFactor = 0.92,
        gripSafetyFactor = 0.98,
        wearFactor = 1.04,
        speedDeltaKmh = 1.5,
        cost = 6_400.0,
        rimAccent = SignalEmerald,
        engineeringNote = "Ultra-low rolling resistance compound cuts diesel burn by 8% on long motorway legs.",
    ),
    TIRE_HEAVY_GRIP(
        displayName = "Bridgestone M-Steer Heavy Grip",
        shortLabel = "HEAVY GRIP",
        rollingFuelFactor = 1.05,
        gripSafetyFactor = 1.24,
        wearFactor = 0.84,
        speedDeltaKmh = -1.0,
        cost = 9_600.0,
        rimAccent = HighwayAmber,
        engineeringNote = "Steel-belted reinforced carcass reduces wear by 16% and cuts mechanical breakdown risk by 24%.",
    ),
    TIRE_HIGH_SPEED(
        displayName = "Pirelli Serie 02 Long-Haul Pro",
        shortLabel = "PRO LINE",
        rollingFuelFactor = 0.96,
        gripSafetyFactor = 1.14,
        wearFactor = 0.88,
        speedDeltaKmh = 2.5,
        cost = 12_800.0,
        rimAccent = MaritimeCyan,
        engineeringNote = "Precision directional tread supports higher sustained speeds with cool-running casing durability.",
    ),
}

/**
 * Authentic real-world semi-trailer specifications pairing with Road EquipmentType.
 */
@Immutable
data class RealTrailerSpec(
    val equipmentType: EquipmentType,
    val oemName: String,
    val tareTons: Double,
    val aeroDragFactor: Double,
    val speedDeltaKmh: Double,
    val trailerPrice: Double,
    val axleSpec: String,
    val engineeringNote: String,
)

object RealTrailerCatalog {
    val roadTrailers: Map<EquipmentType, RealTrailerSpec> = mapOf(
        EquipmentType.CURTAINSIDER to RealTrailerSpec(
            equipmentType = EquipmentType.CURTAINSIDER,
            oemName = "Krone Profi Liner XL",
            tareTons = 6.4,
            aeroDragFactor = 1.00,
            speedDeltaKmh = 0.0,
            trailerPrice = 34_000.0,
            axleSpec = "3-Axle BPW Air",
            engineeringNote = "EN 12642 Code XL sliding-tarp deck with 34 Euro-pallet capacity and fast side-forklift loading.",
        ),
        EquipmentType.DRY_VAN to RealTrailerSpec(
            equipmentType = EquipmentType.DRY_VAN,
            oemName = "Schmitz S.KO Express",
            tareTons = 7.0,
            aeroDragFactor = 0.96,
            speedDeltaKmh = 1.5,
            trailerPrice = 39_500.0,
            axleSpec = "3-Axle Rotos Disc",
            engineeringNote = "Aerodynamic hard-wall Ferroplast box cuts drag 4% and locks in high-value electronics & parcels.",
        ),
        EquipmentType.REEFER to RealTrailerSpec(
            equipmentType = EquipmentType.REEFER,
            oemName = "Schmitz S.KO COOL V7",
            tareTons = 8.4,
            aeroDragFactor = 1.06,
            speedDeltaKmh = 0.5,
            trailerPrice = 58_000.0,
            axleSpec = "3-Axle Thermal Spec",
            engineeringNote = "Carrier Vector HE 19 dual-evaporator cooling (-30°C to +15°C) draws slight diesel overhead.",
        ),
        EquipmentType.FLATBED to RealTrailerSpec(
            equipmentType = EquipmentType.FLATBED,
            oemName = "Kögel Multi-Plateau Coil",
            tareTons = 6.2,
            aeroDragFactor = 1.04,
            speedDeltaKmh = -1.0,
            trailerPrice = 42_500.0,
            axleSpec = "3-Axle Reinforced",
            engineeringNote = "Heavy steel coil trough + 16 stanchion pockets for structural steel beams, timber & machinery.",
        ),
        EquipmentType.LOWBOY to RealTrailerSpec(
            equipmentType = EquipmentType.LOWBOY,
            oemName = "Faymonville MegaMAX 4-Axle",
            tareTons = 11.6,
            aeroDragFactor = 1.15,
            speedDeltaKmh = -5.5,
            trailerPrice = 78_500.0,
            axleSpec = "4-Axle Pendle Hydraulic",
            engineeringNote = "Detachable hydraulic gooseneck low-loader built for 40t+ excavators, transformers & wind nacelles.",
        ),
        EquipmentType.DOUBLE_TRAILER to RealTrailerSpec(
            equipmentType = EquipmentType.DOUBLE_TRAILER,
            oemName = "Krone 25.25m EcoCombi",
            tareTons = 10.8,
            aeroDragFactor = 1.08,
            speedDeltaKmh = -2.0,
            trailerPrice = 68_000.0,
            axleSpec = "5-Axle Dolly Tandem",
            engineeringNote = "Articulated Nordic/Dutch B-double tandem combination expanding legal volume by 50%.",
        ),
        EquipmentType.INTERMODAL to RealTrailerSpec(
            equipmentType = EquipmentType.INTERMODAL,
            oemName = "Kögel Port 45 Twistlock",
            tareTons = 5.4,
            aeroDragFactor = 1.02,
            speedDeltaKmh = 0.0,
            trailerPrice = 44_000.0,
            axleSpec = "3-Axle Pneumatic Slide",
            engineeringNote = "Telescopic rear-slide skeletal chassis carrying 20ft, 40ft HC & 45ft rail/maritime ISO boxes.",
        ),
        EquipmentType.TANKER to RealTrailerSpec(
            equipmentType = EquipmentType.TANKER,
            oemName = "Feldbinder ADR 37m³ Silo/Tank",
            tareTons = 7.2,
            aeroDragFactor = 0.99,
            speedDeltaKmh = -1.5,
            trailerPrice = 62_000.0,
            axleSpec = "3-Axle Baffle Steer",
            engineeringNote = "Pressurized 316L stainless tank with internal wave-baffles for food oils, wine, cement & ADR chem.",
        ),
    )

    fun specFor(eq: EquipmentType): RealTrailerSpec? = roadTrailers[eq]
}

@Immutable
data class TruckBuildConfig(
    val equipmentType: EquipmentType = EquipmentType.CURTAINSIDER,
    val chassis: ChassisConfig = ChassisConfig.CHASSIS_4X2,
    val engine: EngineOption = EngineOption.ENG_D13_460,
    val cabin: CabinOption = CabinOption.CAB_SLEEPER,
    val tank: TankOption = TankOption.TANK_1000,
    val tire: TireOption = TireOption.TIRE_ALL_ROUTE,
    val liveryIndex: Int = 0,
    val plateNumber: String = "",
)

@Immutable
data class ComputedVehicleSpecs(
    val totalPurchasePrice: Double,
    val payloadTons: Double,
    val cruiseSpeedKmh: Double,
    val fuelBurnPerKm: Double,
    val maxRangeKm: Int,
    val upkeepPerHour: Double,
    val wearFactor: Double,
    val fatigueFactor: Double,
    val gripSafetyFactor: Double,
    val horsepower: Int,
    val torqueNm: Int,
    val gcwTons: Double,
)

object VehiclePhysics {
    fun compute(
        template: FleetTemplate,
        config: TruckBuildConfig,
    ): ComputedVehicleSpecs {
        if (template.mode != TransportMode.ROAD) {
            return ComputedVehicleSpecs(
                totalPurchasePrice = template.purchasePrice,
                payloadTons = template.payloadTons,
                cruiseSpeedKmh = template.cruiseSpeedKmh,
                fuelBurnPerKm = template.fuelBurnPerKm,
                maxRangeKm = template.maxRangeKm,
                upkeepPerHour = template.upkeepPerHour,
                wearFactor = 1.0,
                fatigueFactor = 1.0,
                gripSafetyFactor = 1.0,
                horsepower = 0,
                torqueNm = 0,
                gcwTons = template.payloadTons,
            )
        }

        val defaultCfg = defaultConfigFor(template)
        val defaultTrailerPrice = RealTrailerCatalog.specFor(defaultCfg.equipmentType)?.trailerPrice ?: 34_000.0
        val selectedTrailerSpec = RealTrailerCatalog.specFor(config.equipmentType)
        val trailerPriceDelta = (selectedTrailerSpec?.trailerPrice ?: defaultTrailerPrice) - defaultTrailerPrice
        val partDelta =
            trailerPriceDelta +
                (config.chassis.cost - defaultCfg.chassis.cost) +
                (config.engine.cost - defaultCfg.engine.cost) +
                (config.cabin.cost - defaultCfg.cabin.cost) +
                (config.tank.cost - defaultCfg.tank.cost) +
                (config.tire.cost - defaultCfg.tire.cost)

        val totalPrice = (template.purchasePrice + partDelta).coerceAtLeast(85_000.0)

        // Payload depends on chassis GCW rating, trailer tare & multiplier, and fuel tank weight
        val basePayload = template.payloadTons
        val chassisAdjusted = basePayload + (config.chassis.payloadBonusTons - defaultCfg.chassis.payloadBonusTons)
        val eqRatio = config.equipmentType.payloadMultiplier / defaultCfg.equipmentType.payloadMultiplier.coerceAtLeast(0.5)
        val tankDeltaWeight = config.tank.weightPenaltyTons - defaultCfg.tank.weightPenaltyTons
        val computedPayload = (chassisAdjusted * eqRatio - tankDeltaWeight)
            .coerceIn(14.0, (config.chassis.gcwLimitTons - (selectedTrailerSpec?.tareTons ?: 7.0) - 7.5).coerceAtLeast(22.0))

        // Speed depends on Engine HP, Tire rolling characteristics, and Trailer drag/mass
        val trailerSpeedDelta = (selectedTrailerSpec?.speedDeltaKmh ?: 0.0) -
            (RealTrailerCatalog.specFor(defaultCfg.equipmentType)?.speedDeltaKmh ?: 0.0)
        val engineSpeedDelta = config.engine.speedBonusKmh - defaultCfg.engine.speedBonusKmh
        val tireSpeedDelta = config.tire.speedDeltaKmh - defaultCfg.tire.speedDeltaKmh
        val computedSpeed = (template.cruiseSpeedKmh + engineSpeedDelta + tireSpeedDelta + trailerSpeedDelta)
            .coerceIn(68.0, 98.0)

        // Fuel Burn combines Engine efficiency, Chassis drivetrain drag, Cabin aero, Tire rolling, Trailer drag
        val trailerDragRatio = (selectedTrailerSpec?.aeroDragFactor ?: 1.0) /
            (RealTrailerCatalog.specFor(defaultCfg.equipmentType)?.aeroDragFactor ?: 1.0)
        val combinedFuelRatio =
            (config.engine.fuelFactor / defaultCfg.engine.fuelFactor) *
                (config.chassis.fuelFactor / defaultCfg.chassis.fuelFactor) *
                (config.cabin.aeroFuelFactor / defaultCfg.cabin.aeroFuelFactor) *
                (config.tire.rollingFuelFactor / defaultCfg.tire.rollingFuelFactor) *
                trailerDragRatio

        val computedBurn = ((template.fuelBurnPerKm * combinedFuelRatio) * 1000.0).roundToInt() / 1000.0
        val safeBurn = computedBurn.coerceIn(0.19, 0.72)

        // Operating range is directly derived from fuel tank liters / fuel burn per km
        val computedRange = (config.tank.liters / safeBurn).roundToInt().coerceIn(850, 7500)

        val wearFactor = (config.chassis.wearFactor * config.engine.wearFactor * config.tire.wearFactor)
            .coerceIn(0.55, 1.35)
        val fatigueFactor = config.cabin.fatigueFactor.coerceIn(0.65, 1.25)
        val gripSafety = config.tire.gripSafetyFactor
        val computedUpkeep = (template.upkeepPerHour * (0.85 + 0.15 * (totalPrice / template.purchasePrice.coerceAtLeast(1.0))))
            .roundToInt().toDouble()

        return ComputedVehicleSpecs(
            totalPurchasePrice = totalPrice,
            payloadTons = (computedPayload * 10.0).roundToInt() / 10.0,
            cruiseSpeedKmh = computedSpeed,
            fuelBurnPerKm = safeBurn,
            maxRangeKm = computedRange,
            upkeepPerHour = computedUpkeep,
            wearFactor = wearFactor,
            fatigueFactor = fatigueFactor,
            gripSafetyFactor = gripSafety,
            horsepower = config.engine.hp,
            torqueNm = config.engine.torqueNm,
            gcwTons = config.chassis.gcwLimitTons,
        )
    }

    fun defaultConfigFor(template: FleetTemplate): TruckBuildConfig = TruckBuildConfig(
        equipmentType = template.defaultEquipment,
        chassis = template.defaultChassis,
        engine = template.defaultEngine,
        cabin = template.defaultCabin,
        tank = template.defaultTank,
        tire = template.defaultTire,
    )

    fun normalizePlate(raw: String): String =
        raw.trim().uppercase().replace(Regex("[^A-Z0-9-]"), "").take(12)

    fun workshopSwapCost(unit: FleetUnit, next: TruckBuildConfig): Double {
        var total = 0.0
        val currentEq = unit.resolvedEquipment
        if (next.equipmentType != currentEq) {
            total += next.equipmentType.upfitCost
        }
        if (unit.mode == TransportMode.ROAD) {
            if (next.chassis != unit.chassis) {
                total += (next.chassis.cost - unit.chassis.cost).coerceAtLeast(0.0) + 4_500.0
            }
            if (next.engine != unit.engine) {
                total += (next.engine.cost - unit.engine.cost).coerceAtLeast(0.0) + 3_600.0
            }
            if (next.cabin != unit.cabin) {
                total += (next.cabin.cost - unit.cabin.cost).coerceAtLeast(0.0) + 2_800.0
            }
            if (next.tank != unit.tank) {
                total += (next.tank.cost - unit.tank.cost).coerceAtLeast(0.0) + 1_400.0
            }
            if (next.tire != unit.tire) {
                total += (next.tire.cost - unit.tire.cost).coerceAtLeast(0.0) + 1_800.0
            }
            val cleanNewPlate = normalizePlate(next.plateNumber)
            val cleanOldPlate = normalizePlate(unit.plateNumber)
            if (cleanNewPlate.isNotBlank() && cleanNewPlate != cleanOldPlate) {
                total += 950.0
            }
        }
        return total.roundToInt().toDouble()
    }

    fun generatePlateNumber(hubCode: String, unitNum: Int): String {
        val countryPrefix = when (WorldCatalog.hubsByCode[hubCode]?.country) {
            "Netherlands" -> "NL"
            "Germany" -> "D"
            "Sweden" -> "S"
            "France" -> "F"
            "Poland" -> "PL"
            "United Kingdom" -> "UK"
            "Belgium" -> "B"
            "Italy" -> "I"
            "Spain" -> "E"
            "Switzerland" -> "CH"
            "Austria" -> "A"
            "Denmark" -> "DK"
            "Norway" -> "N"
            "Finland" -> "FIN"
            "Czechia" -> "CZ"
            "Portugal" -> "P"
            "Greece" -> "GR"
            "Ireland" -> "IRL"
            "Romania" -> "RO"
            "Hungary" -> "H"
            else -> "EU"
        }
        val numPart = ((unitNum * 37 + hubCode.hashCode().let { kotlin.math.abs(it) % 900 }) % 900) + 100
        return "$countryPrefix-$hubCode-$numPart"
    }
}
