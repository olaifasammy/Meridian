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
    val isElectric: Boolean = false,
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
    ENG_MAN_470(
        displayName = "MAN D2676 Eco 470",
        shortLabel = "470 HP",
        hp = 470,
        torqueNm = 2400,
        displacementL = 12.4,
        speedBonusKmh = -0.5,
        fuelFactor = 0.87,
        wearFactor = 0.91,
        cost = 0.0,
        euroStandard = "Euro 6e",
        engineeringNote = "Refined Munich fleet workhorse balancing low fuel consumption with dependable uptime.",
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
    ENG_OM471_460(
        displayName = "Mercedes OM 471 Eco 460",
        shortLabel = "460 HP",
        hp = 460,
        torqueNm = 2300,
        displacementL = 12.8,
        speedBonusKmh = -1.0,
        fuelFactor = 0.88,
        wearFactor = 0.92,
        cost = 0.0,
        euroStandard = "Euro 6e",
        engineeringNote = "Efficiency-tuned Stuttgart inline-6 engineered for low-burn dry van & express retail runs.",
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
    ENG_OM473_625(
        displayName = "Mercedes OM 473 Heavy 625",
        shortLabel = "625 HP",
        hp = 625,
        torqueNm = 3000,
        displacementL = 15.6,
        speedBonusKmh = 5.5,
        fuelFactor = 1.04,
        wearFactor = 0.88,
        cost = 33_500.0,
        euroStandard = "Euro 6 Heavy",
        engineeringNote = "Mercedes-Benz's flagship 15.6L heavy-duty six for ADR tankers and steep continental gradients.",
    ),
    ENG_DC13_460(
        displayName = "Scania Super 13L 460",
        shortLabel = "460 HP",
        hp = 460,
        torqueNm = 2500,
        displacementL = 12.7,
        speedBonusKmh = 0.5,
        fuelFactor = 0.85,
        wearFactor = 0.90,
        cost = 0.0,
        euroStandard = "Euro 6 Super",
        engineeringNote = "Ultra-efficient Swedish 13L twin-cam engine setting class benchmarks for motorway fuel economy.",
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
    ),
    // American Diesel Powertrains
    ENG_PACCAR_MX13_455(
        displayName = "PACCAR MX-13 455",
        shortLabel = "455 HP",
        hp = 455,
        torqueNm = 2237,
        displacementL = 12.9,
        speedBonusKmh = 2.0,
        fuelFactor = 0.88,
        wearFactor = 0.92,
        cost = 8_500.0,
        euroStandard = "EPA 2024 US",
        engineeringNote = "American highway efficiency staple tuned for interstate cruising at low RPM.",
    ),
    ENG_DETROIT_DD15_505(
        displayName = "Detroit DD15 Gen-5 505",
        shortLabel = "505 HP",
        hp = 505,
        torqueNm = 2508,
        displacementL = 14.8,
        speedBonusKmh = 4.0,
        fuelFactor = 0.89,
        wearFactor = 0.90,
        cost = 15_500.0,
        euroStandard = "EPA 2024 US",
        engineeringNote = "Long-stroke 14.8L turbo-compound inline-6 engineered for cross-country I-80 & I-10 linehaul.",
    ),
    ENG_MACK_MP7_445(
        displayName = "Mack MP7 445E",
        shortLabel = "445 HP",
        hp = 445,
        torqueNm = 2115,
        displacementL = 10.8,
        speedBonusKmh = 1.0,
        fuelFactor = 0.87,
        wearFactor = 0.89,
        cost = 0.0,
        euroStandard = "EPA 2024 US",
        engineeringNote = "Compact lightweight Mack 11L diesel maximizing legal payload on regional port & intermodal shuttles.",
    ),
    ENG_MACK_MP8_505(
        displayName = "Mack MP8 505C",
        shortLabel = "505 HP",
        hp = 505,
        torqueNm = 2520,
        displacementL = 12.8,
        speedBonusKmh = 3.0,
        fuelFactor = 0.91,
        wearFactor = 0.88,
        cost = 16_800.0,
        euroStandard = "EPA 2024 US",
        engineeringNote = "Rugged vocational-grade US inline-6 built for steep grades and heavy intermodal pulls.",
    ),
    ENG_CUMMINS_X15_565(
        displayName = "Cummins X15 565",
        shortLabel = "565 HP",
        hp = 565,
        torqueNm = 2508,
        displacementL = 14.9,
        speedBonusKmh = 6.0,
        fuelFactor = 0.97,
        wearFactor = 0.88,
        cost = 26_500.0,
        euroStandard = "EPA Heavy US",
        engineeringNote = "Classic big-block American long-nose engine famed for unstoppable climbing power.",
    ),
    ENG_DETROIT_DD16_600(
        displayName = "Detroit DD16 Heavy 600",
        shortLabel = "600 HP",
        hp = 600,
        torqueNm = 2780,
        displacementL = 15.6,
        speedBonusKmh = 6.5,
        fuelFactor = 1.04,
        wearFactor = 0.87,
        cost = 33_000.0,
        euroStandard = "EPA Severe US",
        engineeringNote = "Severe-duty 15.6L heavy-haul flagship built for flatbed steel and lowboy machinery.",
    ),
    ENG_CUMMINS_X15_605(
        displayName = "Cummins X15 605 Flagship",
        shortLabel = "605 HP",
        hp = 605,
        torqueNm = 2779,
        displacementL = 14.9,
        speedBonusKmh = 7.5,
        fuelFactor = 1.06,
        wearFactor = 0.86,
        cost = 38_000.0,
        euroStandard = "EPA Performance US",
        engineeringNote = "Top-output North American 15L icon pairing effortless high-speed cruise with deep torque.",
    ),
    // Asian Heavy Diesel Powertrains
    ENG_HINO_A09C_360(
        displayName = "Hino A09C 360",
        shortLabel = "360 HP",
        hp = 360,
        torqueNm = 1667,
        displacementL = 8.9,
        speedBonusKmh = -3.5,
        fuelFactor = 0.82,
        wearFactor = 0.88,
        cost = 0.0,
        euroStandard = "Japan pPNLT",
        engineeringNote = "Featherweight 8.9L city-express inline-6 maximizing payload and fuel savings in dense urban corridors.",
    ),
    ENG_HINO_E13C_410(
        displayName = "Hino E13C 410",
        shortLabel = "410 HP",
        hp = 410,
        torqueNm = 2157,
        displacementL = 12.9,
        speedBonusKmh = -1.5,
        fuelFactor = 0.86,
        wearFactor = 0.90,
        cost = 7_500.0,
        euroStandard = "Post-New-Long-Term",
        engineeringNote = "Ultra-reliable Japanese 12.9L inline-6 optimized for dense regional freight and minimal upkeep.",
    ),
    ENG_FUSO_6R20_394(
        displayName = "Fuso 6R20 Eco 394",
        shortLabel = "394 HP",
        hp = 394,
        torqueNm = 2000,
        displacementL = 10.7,
        speedBonusKmh = -2.0,
        fuelFactor = 0.83,
        wearFactor = 0.89,
        cost = 0.0,
        euroStandard = "Japan pPNLT",
        engineeringNote = "Lean Japanese highway spec tuned for minimal operating cost on coastal port shuttles.",
    ),
    ENG_FUSO_6R20_460(
        displayName = "Fuso 6R20 460",
        shortLabel = "460 HP",
        hp = 460,
        torqueNm = 2200,
        displacementL = 10.7,
        speedBonusKmh = 1.0,
        fuelFactor = 0.87,
        wearFactor = 0.91,
        cost = 9_500.0,
        euroStandard = "Japan pPNLT",
        engineeringNote = "Compact 10.7L lightweight powerhouse shaving chassis mass for extra legal payload.",
    ),
    ENG_UD_GH11_410(
        displayName = "UD GH11 410",
        shortLabel = "410 HP",
        hp = 410,
        torqueNm = 1950,
        displacementL = 10.8,
        speedBonusKmh = -1.0,
        fuelFactor = 0.85,
        wearFactor = 0.89,
        cost = 0.0,
        euroStandard = "Japan pPNLT",
        engineeringNote = "Smooth-running Japanese 11L diesel tuned for quiet cold-chain regional loops.",
    ),
    ENG_UD_GH11_460(
        displayName = "UD GH11 Escot-VI 460",
        shortLabel = "460 HP",
        hp = 460,
        torqueNm = 2200,
        displacementL = 10.8,
        speedBonusKmh = 1.5,
        fuelFactor = 0.88,
        wearFactor = 0.90,
        cost = 11_000.0,
        euroStandard = "Japan pPNLT",
        engineeringNote = "Refined Japanese-Swedish turbo diesel paired with fast-shifting Escot-VI automated gearbox.",
    ),
    ENG_ISUZU_6UZ1_380(
        displayName = "Isuzu 6UZ1-TC 380",
        shortLabel = "380 HP",
        hp = 380,
        torqueNm = 1765,
        displacementL = 9.8,
        speedBonusKmh = -2.0,
        fuelFactor = 0.84,
        wearFactor = 0.86,
        cost = 0.0,
        euroStandard = "Japan pPNLT",
        engineeringNote = "Durable 9.8L port-drayage six delivering legendary reliability and low overhaul cost.",
    ),
    ENG_ISUZU_6WG1_520(
        displayName = "Isuzu 6WG1-TC 520",
        shortLabel = "520 HP",
        hp = 520,
        torqueNm = 2256,
        displacementL = 15.7,
        speedBonusKmh = 3.0,
        fuelFactor = 0.94,
        wearFactor = 0.87,
        cost = 19_500.0,
        euroStandard = "Japan Heavy",
        engineeringNote = "Bulletproof 15.7L Japanese workhorse famous for million-kilometer durability on port corridors.",
    ),
    ENG_SINO_MC11_440(
        displayName = "Sinotruk MC11 440",
        shortLabel = "440 HP",
        hp = 440,
        torqueNm = 2100,
        displacementL = 10.5,
        speedBonusKmh = -0.5,
        fuelFactor = 0.88,
        wearFactor = 0.91,
        cost = 0.0,
        euroStandard = "China VI-B",
        engineeringNote = "Cost-effective 10.5L fleet engine engineered for high-uptime regional flatbed hauls.",
    ),
    ENG_SINO_MC13H_540(
        displayName = "Sinotruk MC13H 540",
        shortLabel = "540 HP",
        hp = 540,
        torqueNm = 2500,
        displacementL = 12.9,
        speedBonusKmh = 3.5,
        fuelFactor = 0.93,
        wearFactor = 0.91,
        cost = 17_500.0,
        euroStandard = "China VI-B",
        engineeringNote = "High-efficiency 12.9L continental engine built for long-distance trans-Asian freight.",
    ),
    // Zero-Emission Electric Powertrains
    ENG_EV_ECASCADIA_470(
        displayName = "Detroit ePowertrain Dual 470",
        shortLabel = "470 HP EV",
        hp = 470,
        torqueNm = 2200,
        displacementL = 0.0,
        speedBonusKmh = 2.0,
        fuelFactor = 0.72,
        wearFactor = 0.76,
        cost = 24_000.0,
        euroStandard = "Zero-Emission EV",
        engineeringNote = "Dual integrated eAxle zero-emission drive with instant torque and regenerative braking.",
        isElectric = true,
    ),
    ENG_EV_SCANIA_610(
        displayName = "Scania Triple-Motor 610 EV",
        shortLabel = "610 HP EV",
        hp = 610,
        torqueNm = 2800,
        displacementL = 0.0,
        speedBonusKmh = 4.0,
        fuelFactor = 0.74,
        wearFactor = 0.74,
        cost = 36_000.0,
        euroStandard = "Zero-Emission EV",
        engineeringNote = "450 kW continuous electric powertrain with 6-speed integrated e-transmission.",
        isElectric = true,
    ),
    ENG_EV_VOLVO_666(
        displayName = "Volvo Tri-Motor 666 EV",
        shortLabel = "666 HP EV",
        hp = 666,
        torqueNm = 2400,
        displacementL = 0.0,
        speedBonusKmh = 4.5,
        fuelFactor = 0.70,
        wearFactor = 0.74,
        cost = 40_000.0,
        euroStandard = "Zero-Emission EV",
        engineeringNote = "Three electric motors paired with I-Shift torque vectoring for near-silent 44t climbs.",
        isElectric = true,
    ),
    ENG_EV_EACTROS_805(
        displayName = "Mercedes 800V eAxle 805",
        shortLabel = "805 HP EV",
        hp = 805,
        torqueNm = 3100,
        displacementL = 0.0,
        speedBonusKmh = 6.0,
        fuelFactor = 0.68,
        wearFactor = 0.72,
        cost = 48_000.0,
        euroStandard = "Zero-Emission EV",
        engineeringNote = "800-volt dual-motor eAxle delivering 600 kW peak output and megawatt MCS fast charging.",
        isElectric = true,
    ),
    ENG_EV_TESLA_1000(
        displayName = "Tri-Motor Plaid eDrive 1000",
        shortLabel = "1,000 HP EV",
        hp = 1000,
        torqueNm = 3800,
        displacementL = 0.0,
        speedBonusKmh = 9.0,
        fuelFactor = 0.64,
        wearFactor = 0.70,
        cost = 62_000.0,
        euroStandard = "Zero-Emission EV",
        engineeringNote = "1000-volt tri-motor architecture conquering 6% mountain grades at full highway speed.",
        isElectric = true,
    );

    companion object {
        fun forBrand(manufacturerId: String): List<EngineOption> = when (manufacturerId.lowercase()) {
            "volvo" -> listOf(ENG_D13_460, ENG_D13TC_500, ENG_D16K_750)
            "mercedes" -> listOf(ENG_OM471_460, ENG_OM471_530, ENG_OM473_625)
            "scania" -> listOf(ENG_DC13_460, ENG_DC13_560, ENG_DC16_770)
            "man" -> listOf(ENG_MAN_470, ENG_MAN_520, ENG_MAN_640)
            "freightliner" -> listOf(ENG_DETROIT_DD15_505, ENG_DETROIT_DD16_600, ENG_CUMMINS_X15_565)
            "kenworth" -> listOf(ENG_PACCAR_MX13_455, ENG_CUMMINS_X15_565, ENG_CUMMINS_X15_605)
            "peterbilt" -> listOf(ENG_PACCAR_MX13_455, ENG_CUMMINS_X15_565, ENG_CUMMINS_X15_605)
            "mack" -> listOf(ENG_MACK_MP7_445, ENG_MACK_MP8_505)
            "western_star" -> listOf(ENG_DETROIT_DD15_505, ENG_DETROIT_DD16_600, ENG_CUMMINS_X15_605)
            "fuso" -> listOf(ENG_FUSO_6R20_394, ENG_FUSO_6R20_460)
            "hino" -> listOf(ENG_HINO_A09C_360, ENG_HINO_E13C_410)
            "isuzu" -> listOf(ENG_ISUZU_6UZ1_380, ENG_ISUZU_6WG1_520)
            "ud_trucks" -> listOf(ENG_UD_GH11_410, ENG_UD_GH11_460)
            "sinotruk" -> listOf(ENG_SINO_MC11_440, ENG_SINO_MC13H_540)
            "tesla" -> listOf(ENG_EV_TESLA_1000)
            else -> listOf(ENG_D13_460, ENG_D13TC_500)
        }
    }
}

/**
 * Real-world OEM powertrain & running-gear compatibility rules.
 * Ensures every truck keeps its authentic brand identity, diesel vs electric separation,
 * chassis axle rating, cabin architecture, fuel/battery envelope, and trailer GCW limits.
 */
object VehicleCompatibility {

    fun enginesFor(
        modelId: String?,
        manufacturerId: String?,
        isElectric: Boolean = false,
        currentlyInstalled: EngineOption? = null,
    ): List<EngineOption> {
        val id = modelId?.lowercase().orEmpty()
        val mfr = manufacturerId?.lowercase().orEmpty()
        val allowed = when (id) {
            // Electric zero-emission tractors — strictly locked to factory e-drive
            "trk_tesla_semi" -> listOf(EngineOption.ENG_EV_TESLA_1000)
            "trk_volvo_fh_ev" -> listOf(EngineOption.ENG_EV_VOLVO_666)
            "trk_mercedes_eactros" -> listOf(EngineOption.ENG_EV_EACTROS_805)
            "trk_freightliner_ecascadia" -> listOf(EngineOption.ENG_EV_ECASCADIA_470)
            "trk_scania_45r_ev" -> listOf(EngineOption.ENG_EV_SCANIA_610)
            // Europe — authentic OEM families & trim limits
            "trk_fm_eco" -> listOf(EngineOption.ENG_D13_460, EngineOption.ENG_D13TC_500)
            "trk_fh16" -> listOf(EngineOption.ENG_D13TC_500, EngineOption.ENG_D16K_750)
            "trk_volvo_double" -> listOf(EngineOption.ENG_D16K_750)
            "trk_mercedes_dryvan" -> listOf(EngineOption.ENG_OM471_460, EngineOption.ENG_OM471_530)
            "trk_actros_reefer" -> listOf(EngineOption.ENG_OM471_460, EngineOption.ENG_OM471_530)
            "trk_mercedes_tanker" -> listOf(EngineOption.ENG_OM471_530, EngineOption.ENG_OM473_625)
            "trk_scania_flatbed" -> listOf(EngineOption.ENG_DC13_460, EngineOption.ENG_DC13_560)
            "trk_scania_s770" -> listOf(EngineOption.ENG_DC13_560, EngineOption.ENG_DC16_770)
            "trk_man_tgx520" -> listOf(EngineOption.ENG_MAN_470, EngineOption.ENG_MAN_520)
            "trk_man_tgx640" -> listOf(EngineOption.ENG_MAN_520, EngineOption.ENG_MAN_640)
            // America — Daimler/Detroit, PACCAR/Cummins, Volvo/Mack real-life pairings
            "trk_freightliner_cascadia" -> listOf(EngineOption.ENG_DETROIT_DD15_505, EngineOption.ENG_CUMMINS_X15_565)
            "trk_freightliner_122sd" -> listOf(EngineOption.ENG_DETROIT_DD15_505, EngineOption.ENG_DETROIT_DD16_600, EngineOption.ENG_CUMMINS_X15_565)
            "trk_kenworth_t680" -> listOf(EngineOption.ENG_PACCAR_MX13_455, EngineOption.ENG_CUMMINS_X15_565)
            "trk_kenworth_w990" -> listOf(EngineOption.ENG_PACCAR_MX13_455, EngineOption.ENG_CUMMINS_X15_565, EngineOption.ENG_CUMMINS_X15_605)
            "trk_peterbilt_579" -> listOf(EngineOption.ENG_PACCAR_MX13_455, EngineOption.ENG_CUMMINS_X15_565)
            "trk_peterbilt_389" -> listOf(EngineOption.ENG_CUMMINS_X15_565, EngineOption.ENG_CUMMINS_X15_605)
            "trk_mack_anthem" -> listOf(EngineOption.ENG_MACK_MP7_445, EngineOption.ENG_MACK_MP8_505)
            "trk_mack_pinnacle" -> listOf(EngineOption.ENG_MACK_MP8_505)
            "trk_wstar_57x" -> listOf(EngineOption.ENG_DETROIT_DD15_505, EngineOption.ENG_DETROIT_DD16_600)
            "trk_wstar_49x" -> listOf(EngineOption.ENG_DETROIT_DD15_505, EngineOption.ENG_DETROIT_DD16_600, EngineOption.ENG_CUMMINS_X15_605)
            // Asia — strictly proprietary Japanese/Chinese OEM blocks
            "trk_fuso_supergreat" -> listOf(EngineOption.ENG_FUSO_6R20_394, EngineOption.ENG_FUSO_6R20_460)
            "trk_hino_profia" -> listOf(EngineOption.ENG_HINO_A09C_360, EngineOption.ENG_HINO_E13C_410)
            "trk_isuzu_giga" -> listOf(EngineOption.ENG_ISUZU_6UZ1_380, EngineOption.ENG_ISUZU_6WG1_520)
            "trk_ud_quon" -> listOf(EngineOption.ENG_UD_GH11_410, EngineOption.ENG_UD_GH11_460)
            "trk_sinotruk_howo" -> listOf(EngineOption.ENG_SINO_MC11_440, EngineOption.ENG_SINO_MC13H_540)
            else -> if (isElectric) {
                EngineOption.entries.filter { it.isElectric }.take(1)
            } else {
                EngineOption.forBrand(mfr)
            }
        }
        return if (currentlyInstalled != null && currentlyInstalled !in allowed) {
            listOf(currentlyInstalled) + allowed
        } else {
            allowed
        }
    }

    fun chassisFor(
        modelId: String?,
        currentlyInstalled: ChassisConfig? = null,
    ): List<ChassisConfig> {
        val allowed = when (modelId?.lowercase().orEmpty()) {
            // Light/regional highway tractors — 4×2 & 6×2 only (no 6×4/8×4 heavy ballast)
            "trk_fm_eco", "trk_mercedes_dryvan", "trk_actros_reefer", "trk_man_tgx520",
            "trk_fuso_supergreat", "trk_hino_profia", "trk_ud_quon",
            "trk_volvo_fh_ev", "trk_mercedes_eactros", "trk_freightliner_ecascadia",
            -> listOf(ChassisConfig.CHASSIS_4X2, ChassisConfig.CHASSIS_6X2)

            // Mid-heavy European / Asian tractors — 4×2 to 6×4
            "trk_mercedes_tanker", "trk_scania_flatbed", "trk_isuzu_giga", "trk_sinotruk_howo",
            -> listOf(ChassisConfig.CHASSIS_4X2, ChassisConfig.CHASSIS_6X2, ChassisConfig.CHASSIS_6X4)

            // North American highway aero tandems — 6×2 & 6×4 standard (no 4×2 / no 8×4)
            "trk_freightliner_cascadia", "trk_kenworth_t680", "trk_peterbilt_579",
            "trk_mack_anthem", "trk_wstar_57x", "trk_tesla_semi", "trk_scania_45r_ev",
            -> listOf(ChassisConfig.CHASSIS_6X2, ChassisConfig.CHASSIS_6X4)

            // Heavy-haul Euro flagship Volvo FH16 & road-train
            "trk_fh16", "trk_volvo_double",
            -> listOf(ChassisConfig.CHASSIS_6X2, ChassisConfig.CHASSIS_6X4, ChassisConfig.CHASSIS_8X4)

            // Severe-duty, long-nose & heavy ballast icons — 6×4 & 8×4 only
            "trk_scania_s770", "trk_man_tgx640",
            "trk_freightliner_122sd", "trk_kenworth_w990", "trk_peterbilt_389",
            "trk_mack_pinnacle", "trk_wstar_49x",
            -> listOf(ChassisConfig.CHASSIS_6X4, ChassisConfig.CHASSIS_8X4)

            else -> ChassisConfig.entries
        }
        return if (currentlyInstalled != null && currentlyInstalled !in allowed) {
            listOf(currentlyInstalled) + allowed
        } else {
            allowed
        }
    }

    fun cabinsFor(
        modelId: String?,
        currentlyInstalled: CabinOption? = null,
    ): List<CabinOption> {
        val allowed = when (modelId?.lowercase().orEmpty()) {
            // Compact Japanese COEs & fixed-aero electric semis (no XXL mansion extension)
            "trk_fuso_supergreat", "trk_hino_profia", "trk_isuzu_giga", "trk_ud_quon",
            "trk_freightliner_ecascadia", "trk_tesla_semi",
            -> listOf(CabinOption.CAB_DAY, CabinOption.CAB_SLEEPER, CabinOption.CAB_HIGHLINE)

            // Long-haul sleeper flagships (always sleeper+)
            "trk_freightliner_cascadia", "trk_kenworth_t680", "trk_peterbilt_579",
            "trk_mack_anthem", "trk_wstar_57x", "trk_kenworth_w990", "trk_peterbilt_389",
            "trk_scania_s770", "trk_man_tgx640", "trk_fh16", "trk_volvo_double",
            -> listOf(CabinOption.CAB_SLEEPER, CabinOption.CAB_HIGHLINE, CabinOption.CAB_XXL_COMMANDER)

            // Vocational / severe-duty day or sleeper options
            "trk_freightliner_122sd", "trk_mack_pinnacle", "trk_wstar_49x",
            -> listOf(CabinOption.CAB_DAY, CabinOption.CAB_SLEEPER, CabinOption.CAB_HIGHLINE)

            else -> CabinOption.entries
        }
        return if (currentlyInstalled != null && currentlyInstalled !in allowed) {
            listOf(currentlyInstalled) + allowed
        } else {
            allowed
        }
    }

    fun tanksFor(
        modelId: String?,
        isElectric: Boolean = false,
        currentlyInstalled: TankOption? = null,
    ): List<TankOption> {
        val allowed = when (modelId?.lowercase().orEmpty()) {
            // Regional short-range EVs — no 980 kWh MCS megawatt pack
            "trk_freightliner_ecascadia", "trk_volvo_fh_ev",
            -> listOf(TankOption.TANK_600, TankOption.TANK_1000)

            // Long-range flagship EVs — big packs only
            "trk_tesla_semi", "trk_mercedes_eactros", "trk_scania_45r_ev",
            -> listOf(TankOption.TANK_1000, TankOption.TANK_1450)

            // Compact regional diesels — no 1,450L expedition twins
            "trk_fm_eco", "trk_hino_profia", "trk_fuso_supergreat", "trk_ud_quon",
            -> listOf(TankOption.TANK_600, TankOption.TANK_1000)

            // Cross-continent US sleepers — dual long-haul tanks standard
            "trk_freightliner_cascadia", "trk_kenworth_t680", "trk_peterbilt_579",
            "trk_kenworth_w990", "trk_peterbilt_389", "trk_wstar_57x", "trk_volvo_double",
            -> listOf(TankOption.TANK_1000, TankOption.TANK_1450)

            else -> if (isElectric) listOf(TankOption.TANK_600, TankOption.TANK_1000) else TankOption.entries
        }
        return if (currentlyInstalled != null && currentlyInstalled !in allowed) {
            listOf(currentlyInstalled) + allowed
        } else {
            allowed
        }
    }

    /** Real-life GCW & horsepower coupling rules so light tractors cannot tow 90t lowboys or 25.25m doubles. */
    fun trailerLockReason(
        equipmentType: EquipmentType,
        chassis: ChassisConfig,
        engine: EngineOption,
    ): String? = when (equipmentType) {
        EquipmentType.LOWBOY -> when {
            chassis.gcwLimitTons < 62.0 -> "Requires 6×4 or 8×4 chassis (62t+ GCW)"
            engine.hp < 500 -> "Requires 500+ HP heavy powertrain"
            else -> null
        }
        EquipmentType.DOUBLE_TRAILER -> when {
            chassis.gcwLimitTons < 44.0 -> "Requires 6×2+ tandem chassis (44t+ GCW)"
            engine.hp < 460 -> "Requires 460+ HP highway powertrain"
            else -> null
        }
        EquipmentType.TANKER -> when {
            !engine.isElectric && engine.hp < 440 -> "Requires 440+ HP torque rating"
            else -> null
        }
        else -> null
    }

    fun specialtyTag(modelId: String?): String = when (modelId?.lowercase().orEmpty()) {
        "trk_scania_s770" -> "V8 770 Exclusive · 8×4 Heavy"
        "trk_volvo_double" -> "25.25m B-Double Specialist"
        "trk_fh16" -> "D16K 750 Heavy Flagship"
        "trk_fm_eco" -> "I-Save Eco Margin Leader"
        "trk_actros_reefer" -> "ProCabin Cold-Chain Aero"
        "trk_mercedes_tanker" -> "ADR 625 HP Bulk Specialist"
        "trk_man_tgx640" -> "Lion S 640 XXL Heavy"
        "trk_freightliner_cascadia" -> "Detroit DD15 Interstate King"
        "trk_freightliner_122sd" -> "DD16 Severe-Duty Workhorse"
        "trk_kenworth_w990" -> "Cummins X15 605 Long-Nose"
        "trk_peterbilt_389" -> "Classic Chrome Big-Block 605"
        "trk_mack_anthem" -> "Mack MP8 Proprietary Muscle"
        "trk_mack_pinnacle" -> "Turnpike Heavy Tandem MP8"
        "trk_wstar_49x" -> "8×4 Vocational Severe-Duty"
        "trk_tesla_semi" -> "1000V Tri-Motor Plaid EV"
        "trk_mercedes_eactros" -> "800V LFP Megawatt eAxle"
        "trk_volvo_fh_ev" -> "Urban Zero-Emission Tri-Motor"
        "trk_freightliner_ecascadia" -> "Port Drayage Zero-Emission EV"
        "trk_scania_45r_ev" -> "64t Regional Electric Heavy"
        "trk_isuzu_giga" -> "15.7L Million-km Port Workhorse"
        "trk_hino_profia" -> "Ultra-Low Upkeep City Express"
        "trk_fuso_supergreat" -> "Lightweight Payload Maximizer"
        "trk_ud_quon" -> "Escot-VI Cold-Chain Specialist"
        "trk_sinotruk_howo" -> "High-Tonnage Value Heavy"
        else -> "OEM Factory Spec"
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
        val safeBurn = if (template.isElectric || config.engine.isElectric) {
            computedBurn.coerceIn(0.08, 0.32)
        } else {
            computedBurn.coerceIn(0.19, 0.72)
        }

        // Operating range derives from diesel liters / burn, or battery pack tier for electric trucks
        val computedRange = if (template.isElectric || config.engine.isElectric) {
            val packScale = when (config.tank) {
                TankOption.TANK_600 -> 0.85
                TankOption.TANK_1000 -> 1.00
                TankOption.TANK_1450 -> 1.25
            }
            val aeroScale = (template.fuelBurnPerKm / safeBurn.coerceAtLeast(0.08)).coerceIn(0.75, 1.35)
            (template.maxRangeKm * packScale * aeroScale).roundToInt().coerceIn(280, 1200)
        } else {
            (config.tank.liters / safeBurn).roundToInt().coerceIn(850, 7500)
        }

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
