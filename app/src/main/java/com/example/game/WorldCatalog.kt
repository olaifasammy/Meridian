package com.example.game

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

object WorldCatalog {

    val hubs: List<Hub> = listOf(
        // === REGION 1: EUROPE ===
        // --- 4 PREMIUM MEGA-HUBS (High purchase price, max Lv 5!) ---
        Hub(
            code = "RTM",
            name = "Rotterdam",
            country = "Netherlands",
            lat = 51.9244,
            lon = 4.4777,
            mapX = 0.512f,
            mapY = 0.212f,
            congestionPct = 14,
            handlingFee = 420.0,
            unlockCost = 480_000.0,
            specialty = "Europoort Mega-Port & A15/A12 Highway Hub",
            region = WorldRegion.EUROPE,
            supportsRoadHubs = listOf("HAM", "ANT", "FRA", "PAR", "MIL", "MAD", "WAW", "CPH"),
            supportsSea = true,
            supportsAir = true,
            demandRating = 98,
            allowedCargo = listOf(CargoType.GENERAL, CargoType.INDUSTRIAL, CargoType.AUTO_PARTS, CargoType.COLD_CHAIN, CargoType.ELECTRONICS, CargoType.AGRI_BULK),
            restrictedCargo = emptyList(),
            terminalTier = "Premium Mega-Hub",
            demandProfileNote = "Europe's highest container & heavy industrial volume.",
            isStarterHub = false,
            maxLevel = 5,
            baseUpgradeCost = 180_000.0,
        ),
        Hub(
            code = "HAM",
            name = "Hamburg",
            country = "Germany",
            lat = 53.5511,
            lon = 9.9937,
            mapX = 0.528f,
            mapY = 0.202f,
            congestionPct = 18,
            handlingFee = 390.0,
            unlockCost = 265_000.0,
            specialty = "Elbe Port & A1/A7 Autobahn Freight Terminal",
            region = WorldRegion.EUROPE,
            supportsRoadHubs = listOf("RTM", "FRA", "WAW", "CPH", "ANT", "PAR", "MIL"),
            supportsSea = true,
            supportsAir = true,
            demandRating = 91,
            allowedCargo = listOf(CargoType.GENERAL, CargoType.INDUSTRIAL, CargoType.AUTO_PARTS, CargoType.ELECTRONICS, CargoType.AGRI_BULK),
            restrictedCargo = listOf(CargoType.COLD_CHAIN),
            terminalTier = "Regional Port Hub",
            demandProfileNote = "Strong heavy machinery & auto manufacturing demand; limited pharma reefer bays.",
            isStarterHub = false,
            maxLevel = 4,
            baseUpgradeCost = 92_000.0,
        ),
        // --- 3 SMALL & CHEAP STARTER HUBS (1 FREE in Setup Wizard, max Lv 3!) ---
        Hub(
            code = "ANT",
            name = "Antwerp",
            country = "Belgium",
            lat = 51.2194,
            lon = 4.4025,
            mapX = 0.511f,
            mapY = 0.215f,
            congestionPct = 16,
            handlingFee = 380.0,
            unlockCost = 68_000.0,
            specialty = "Coastal Feeder Port & Highway Gateway",
            region = WorldRegion.EUROPE,
            supportsRoadHubs = listOf("RTM", "PAR", "FRA", "LON", "HAM", "MIL"),
            supportsSea = true,
            supportsAir = false,
            demandRating = 76,
            allowedCargo = listOf(CargoType.GENERAL, CargoType.INDUSTRIAL, CargoType.AUTO_PARTS, CargoType.AGRI_BULK),
            restrictedCargo = listOf(CargoType.ELECTRONICS, CargoType.COLD_CHAIN),
            terminalTier = "Starter Feeder Port",
            demandProfileNote = "Compact industrial feeder port — affordable launch base, no widebody runway.",
            isStarterHub = true,
            maxLevel = 3,
            baseUpgradeCost = 35_000.0,
        ),
        Hub(
            code = "FRA",
            name = "Frankfurt",
            country = "Germany",
            lat = 50.0379,
            lon = 8.5622,
            mapX = 0.524f,
            mapY = 0.222f,
            congestionPct = 21,
            handlingFee = 510.0,
            unlockCost = 385_000.0,
            specialty = "Europe's Premier Air Cargo Hub (EDDF)",
            region = WorldRegion.EUROPE,
            supportsRoadHubs = listOf("RTM", "HAM", "ANT", "PAR", "MIL", "WAW", "MAD"),
            supportsSea = false,
            supportsAir = true,
            demandRating = 95,
            allowedCargo = listOf(CargoType.ELECTRONICS, CargoType.COLD_CHAIN, CargoType.AUTO_PARTS, CargoType.GENERAL),
            restrictedCargo = listOf(CargoType.INDUSTRIAL, CargoType.AGRI_BULK),
            terminalTier = "Premium Air Mega-Hub",
            demandProfileNote = "Landlocked air express powerhouse — no sea port or oversized heavy bulk yards.",
            isStarterHub = false,
            maxLevel = 5,
            baseUpgradeCost = 145_000.0,
        ),
        Hub(
            code = "PAR",
            name = "Paris CDG",
            country = "France",
            lat = 49.0097,
            lon = 2.5479,
            mapX = 0.507f,
            mapY = 0.228f,
            congestionPct = 25,
            handlingFee = 540.0,
            unlockCost = 340_000.0,
            specialty = "Continental Express Air & A1 Freight Corridor",
            region = WorldRegion.EUROPE,
            supportsRoadHubs = listOf("ANT", "RTM", "FRA", "LON", "MAD", "MIL", "HAM"),
            supportsSea = false,
            supportsAir = true,
            demandRating = 92,
            allowedCargo = listOf(CargoType.ELECTRONICS, CargoType.COLD_CHAIN, CargoType.GENERAL, CargoType.AGRI_BULK),
            restrictedCargo = listOf(CargoType.INDUSTRIAL, CargoType.AUTO_PARTS),
            terminalTier = "Premium Air & Road",
            demandProfileNote = "High-margin pharma & consumer tech; strict urban noise limits ban heavy industrial.",
            isStarterHub = false,
            maxLevel = 5,
            baseUpgradeCost = 125_000.0,
        ),
        Hub(
            code = "LON",
            name = "London Gateway",
            country = "United Kingdom",
            lat = 51.5055,
            lon = 0.0553,
            mapX = 0.500f,
            mapY = 0.214f,
            congestionPct = 29,
            handlingFee = 620.0,
            unlockCost = 440_000.0,
            specialty = "Deep-Sea Thames Port & Channel Tunnel Link",
            region = WorldRegion.EUROPE,
            supportsRoadHubs = listOf("PAR", "ANT", "RTM"),
            supportsSea = true,
            supportsAir = true,
            demandRating = 94,
            allowedCargo = listOf(CargoType.GENERAL, CargoType.ELECTRONICS, CargoType.COLD_CHAIN, CargoType.AGRI_BULK),
            restrictedCargo = listOf(CargoType.INDUSTRIAL),
            terminalTier = "Premium Gateway Hub",
            demandProfileNote = "Huge consumer import demand; ultra-low-emission zone restricts heavy machinery hauls.",
            isStarterHub = false,
            maxLevel = 5,
            baseUpgradeCost = 165_000.0,
        ),
        Hub(
            code = "MIL",
            name = "Milan",
            country = "Italy",
            lat = 45.4642,
            lon = 9.1900,
            mapX = 0.526f,
            mapY = 0.248f,
            congestionPct = 20,
            handlingFee = 460.0,
            unlockCost = 225_000.0,
            specialty = "Lombardy Industrial & Alpine Freight Gateway",
            region = WorldRegion.EUROPE,
            supportsRoadHubs = listOf("FRA", "PAR", "RTM", "MAD", "HAM", "ANT"),
            supportsSea = false,
            supportsAir = true,
            demandRating = 86,
            allowedCargo = listOf(CargoType.AUTO_PARTS, CargoType.INDUSTRIAL, CargoType.ELECTRONICS, CargoType.GENERAL),
            restrictedCargo = listOf(CargoType.AGRI_BULK),
            terminalTier = "Regional Industrial Hub",
            demandProfileNote = "Major automotive & precision engineering zone; inland (no direct sea vessels).",
            isStarterHub = false,
            maxLevel = 4,
            baseUpgradeCost = 78_000.0,
        ),
        Hub(
            code = "MAD",
            name = "Madrid",
            country = "Spain",
            lat = 40.4168,
            lon = -3.7038,
            mapX = 0.490f,
            mapY = 0.276f,
            congestionPct = 17,
            handlingFee = 440.0,
            unlockCost = 195_000.0,
            specialty = "Iberian Air Cargo & Highway Crossroads",
            region = WorldRegion.EUROPE,
            supportsRoadHubs = listOf("PAR", "MIL", "RTM", "FRA"),
            supportsSea = false,
            supportsAir = true,
            demandRating = 82,
            allowedCargo = listOf(CargoType.AGRI_BULK, CargoType.COLD_CHAIN, CargoType.GENERAL, CargoType.ELECTRONICS),
            restrictedCargo = listOf(CargoType.INDUSTRIAL),
            terminalTier = "Regional Air & Road",
            demandProfileNote = "Rich fresh produce & pharma exports; no coastal port or heavy steel cranes.",
            isStarterHub = false,
            maxLevel = 4,
            baseUpgradeCost = 68_000.0,
        ),
        Hub(
            code = "WAW",
            name = "Warsaw",
            country = "Poland",
            lat = 52.2297,
            lon = 21.0122,
            mapX = 0.558f,
            mapY = 0.210f,
            congestionPct = 15,
            handlingFee = 320.0,
            unlockCost = 55_000.0,
            specialty = "Low-Cost Eastern Road Distribution Depot",
            region = WorldRegion.EUROPE,
            supportsRoadHubs = listOf("HAM", "FRA", "RTM"),
            supportsSea = false,
            supportsAir = true,
            demandRating = 72,
            allowedCargo = listOf(CargoType.GENERAL, CargoType.AUTO_PARTS, CargoType.AGRI_BULK, CargoType.INDUSTRIAL),
            restrictedCargo = listOf(CargoType.COLD_CHAIN),
            terminalTier = "Starter Regional Depot",
            demandProfileNote = "Lowest handling fees in Europe — great starter base; no sea port or pharma cold-storage.",
            isStarterHub = true,
            maxLevel = 3,
            baseUpgradeCost = 28_000.0,
        ),
        Hub(
            code = "CPH",
            name = "Copenhagen",
            country = "Denmark",
            lat = 55.6761,
            lon = 12.5683,
            mapX = 0.535f,
            mapY = 0.191f,
            congestionPct = 13,
            handlingFee = 360.0,
            unlockCost = 62_000.0,
            specialty = "Nordic Baltic Sea & Øresund Bridge Depot",
            region = WorldRegion.EUROPE,
            supportsRoadHubs = listOf("HAM", "RTM"),
            supportsSea = true,
            supportsAir = true,
            demandRating = 74,
            allowedCargo = listOf(CargoType.COLD_CHAIN, CargoType.ELECTRONICS, CargoType.GENERAL, CargoType.AGRI_BULK),
            restrictedCargo = listOf(CargoType.INDUSTRIAL, CargoType.AUTO_PARTS),
            terminalTier = "Starter Green Port",
            demandProfileNote = "Compact Nordic eco-certified port — heavy industrial freight prohibited.",
            isStarterHub = true,
            maxLevel = 3,
            baseUpgradeCost = 32_000.0,
        ),
    )

    val hubsByCode: Map<String, Hub> = hubs.associateBy { it.code }
    val activeRegionHubs: List<Hub> get() = hubs.filter { it.region == WorldRegion.EUROPE }

    /**
     * Strictly 3 small & affordable starter hubs offered during initial onboarding.
     */
    fun starterHubsForRegion(region: WorldRegion = WorldRegion.EUROPE): List<Hub> =
        hubs.filter { it.region == region && it.isStarterHub }.take(3)

    /**
     * Strictly 3 shortest, lowest-cost starter corridors from the selected starter HQ hub.
     */
    fun starterRoutesForHub(originCode: String, mode: TransportMode): List<OpenedRoute> =
        activeRegionHubs
            .filter { it.code != originCode }
            .mapNotNull { calculateRouteQuote(originCode, it.code, mode) }
            .sortedBy { it.purchaseCost }
            .take(3)

    fun upgradeCostForHub(hub: Hub, currentLevel: Int): Double =
        (hub.baseUpgradeCost * (1.0 + (currentLevel - 1) * 0.65)).roundToInt().toDouble()

    fun effectiveDemand(hub: Hub, level: Int): Int =
        (hub.demandRating + (level - 1) * 6).coerceAtMost(100)

    fun effectiveHandlingFee(hub: Hub, level: Int): Double =
        (hub.handlingFee * (1.0 - (level - 1) * 0.06).coerceAtLeast(0.65)).roundToInt().toDouble()

    fun effectiveCongestion(hub: Hub, level: Int): Int =
        (hub.congestionPct - (level - 1) * 2).coerceAtLeast(4)

    /**
     * Computes realistic route opening cost & daily demand between ANY two European terminals.
     */
    fun calculateRouteQuote(originCode: String, destCode: String, mode: TransportMode): OpenedRoute? {
        if (originCode == destCode) return null
        val o = hubsByCode[originCode] ?: return null
        val d = hubsByCode[destCode] ?: return null
        if (mode == TransportMode.SEA && (!o.supportsSea || !d.supportsSea)) return null
        if (mode == TransportMode.AIR && (!o.supportsAir || !d.supportsAir)) return null
        val dist = distanceKm(originCode, destCode).roundToInt().toDouble()
        val combinedDemand = ((o.demandRating + d.demandRating) / 2.0).roundToInt().coerceIn(50, 99)
        val cost = when (mode) {
            TransportMode.ROAD -> (8_500.0 + dist * 16.0).roundToInt().toDouble()
            TransportMode.SEA -> (16_000.0 + dist * 12.0).roundToInt().toDouble()
            TransportMode.AIR -> (24_000.0 + dist * 22.0).roundToInt().toDouble()
        }
        val dailyTons = when (mode) {
            TransportMode.ROAD -> (45 + combinedDemand * 1.4).roundToInt()
            TransportMode.SEA -> 420 + combinedDemand * 14
            TransportMode.AIR -> (38 + combinedDemand * 1.1).roundToInt()
        }
        return OpenedRoute(
            id = "rt_${originCode}_${destCode}_${mode.name}",
            originCode = originCode,
            destCode = destCode,
            mode = mode,
            distanceKm = dist,
            purchaseCost = cost,
            dailyDemandTons = dailyTons,
            demandScore = combinedDemand,
        )
    }

    /**
     * Full pre-purchase corridor intel including estimated trip profit, duration, fuel,
     * and realistic long-distance relay-hub recommendation warnings.
     */
    fun calculateRouteDetail(
        originCode: String,
        destCode: String,
        mode: TransportMode,
        dieselPrice: Double = 1.62,
        jetFuelPrice: Double = 0.94,
        hubLevels: Map<String, Int> = emptyMap(),
    ): RouteQuoteDetail? {
        val base = calculateRouteQuote(originCode, destCode, mode) ?: return null
        val o = hubsByCode[originCode] ?: return null
        val d = hubsByCode[destCode] ?: return null
        val oLv = hubLevels[originCode] ?: 1
        val dLv = hubLevels[destCode] ?: 1
        val boostedDemand = ((effectiveDemand(o, oLv) + effectiveDemand(d, dLv)) / 2.0).roundToInt().coerceIn(50, 99)
        val route = base.copy(
            demandScore = boostedDemand,
            dailyDemandTons = (base.dailyDemandTons * (1.0 + (oLv + dLv - 2) * 0.05)).roundToInt(),
        )
        val refSpeed = when (mode) {
            TransportMode.ROAD -> 86.0
            TransportMode.SEA -> 40.0
            TransportMode.AIR -> 820.0
        }
        val fuelBurnRef = when (mode) {
            TransportMode.ROAD -> 0.34
            TransportMode.SEA -> 4.0
            TransportMode.AIR -> 5.4
        }
        val fuelRate = if (mode == TransportMode.AIR) jetFuelPrice else dieselPrice
        val estHours = (route.distanceKm / refSpeed).coerceAtLeast(1.5)
        val estFuel = (route.distanceKm * fuelBurnRef * fuelRate).roundToInt().toDouble()
        val fees = effectiveHandlingFee(o, oLv) + effectiveHandlingFee(d, dLv)
        val estMargin = when (mode) {
            TransportMode.ROAD -> 6_500.0 + route.distanceKm * 6.8 + boostedDemand * 22.0
            TransportMode.SEA -> 24_000.0 + route.distanceKm * 18.0 + boostedDemand * 95.0
            TransportMode.AIR -> 32_000.0 + route.distanceKm * 24.0 + boostedDemand * 110.0
        }
        val estPayout = ((estFuel + fees + estMargin) / 100.0).roundToInt() * 100.0
        val estNet = (estPayout - estFuel - fees).roundToInt().toDouble()

        val warnThreshold = when (mode) {
            TransportMode.ROAD -> 950.0
            TransportMode.SEA -> 1_300.0
            TransportMode.AIR -> 1_400.0
        }
        val isTooLong = route.distanceKm >= warnThreshold
        val relayHub = if (isTooLong) {
            activeRegionHubs
                .filter { it.code != originCode && it.code != destCode }
                .minByOrNull { mid ->
                    val d1 = distanceKm(originCode, mid.code)
                    val d2 = distanceKm(mid.code, destCode)
                    (d1 + d2) + kotlin.math.abs(d1 - d2) * 0.25
                }
        } else null
        val warnText = if (isTooLong) {
            if (relayHub != null) {
                "Long corridor (${route.distanceKm.toInt()} km): Higher fuel burn & SLA delay risk. Consider unlocking an intermediate relay hub like ${relayHub.name} (${relayHub.code}) first."
            } else {
                "Long corridor (${route.distanceKm.toInt()} km): Higher fuel burn, wear & SLA delay risk."
            }
        } else null

        return RouteQuoteDetail(
            route = route,
            estimatedHours = estHours,
            estimatedFuelCost = estFuel,
            handlingFees = fees,
            estimatedPayout = estPayout,
            estimatedNetProfit = estNet,
            sharedCargo = allowedCargoBetween(originCode, destCode),
            isLongDistanceWarning = isTooLong,
            recommendedRelayHub = relayHub,
            distanceWarningText = warnText,
        )
    }

    fun allowedCargoBetween(originCode: String, destCode: String): List<CargoType> {
        val o = hubsByCode[originCode] ?: return CargoType.entries
        val d = hubsByCode[destCode] ?: return CargoType.entries
        val shared = o.allowedCargo.intersect(d.allowedCargo.toSet()).toList()
        return shared.ifEmpty { listOf(CargoType.GENERAL) }
    }

    val manufacturers: List<ManufacturerBrand> = listOf(
        // ROAD
        ManufacturerBrand(
            id = "volvo",
            name = "Volvo Trucks",
            country = "Gothenburg, Sweden",
            founded = 1928,
            tagline = "Precision Heavy Haul Engineering",
            mode = TransportMode.ROAD,
            summary = "Industry-leading long-haul powertrains engineered for low fuel burn and extreme highway reliability.",
        ),
        ManufacturerBrand(
            id = "mercedes",
            name = "Mercedes-Benz",
            country = "Stuttgart, Germany",
            founded = 1896,
            tagline = "Cold-Chain & Intermodal Performance",
            mode = TransportMode.ROAD,
            summary = "Advanced telemetry-assisted highway fleets specializing in refrigerated pharma and heavy freight.",
        ),
        ManufacturerBrand(
            id = "scania",
            name = "Scania",
            country = "Södertälje, Sweden",
            founded = 1891,
            tagline = "V8 Torque & High-Payload Endurance",
            mode = TransportMode.ROAD,
            summary = "Flagship continental haulers renowned for maximum uptime and top resale value.",
        ),
        // SEA
        ManufacturerBrand(
            id = "maersk_yard",
            name = "Nordic Marine Yards",
            country = "Copenhagen, Denmark",
            founded = 1918,
            tagline = "Agile Feeder & Coastal Vessels",
            mode = TransportMode.SEA,
            summary = "Fast, fuel-optimized container feeder ships connecting secondary ports to global mega-hubs.",
        ),
        ManufacturerBrand(
            id = "hyundai_marine",
            name = "Hyundai Heavy Marine",
            country = "Ulsan, South Korea",
            founded = 1972,
            tagline = "Transoceanic Panamax Architecture",
            mode = TransportMode.SEA,
            summary = "High-capacity container vessels engineered for ultra-low cost per ton-kilometer across oceans.",
        ),
        // AIR
        ManufacturerBrand(
            id = "boeing_cargo",
            name = "Boeing Cargo",
            country = "Seattle, United States",
            founded = 1916,
            tagline = "Iconic Intercontinental Freighters",
            mode = TransportMode.AIR,
            summary = "Proven widebody cargo aircraft built for urgent pharmaceuticals, electronics, and nose-load machinery.",
        ),
        ManufacturerBrand(
            id = "airbus_cargo",
            name = "Airbus Freight",
            country = "Toulouse, France",
            founded = 1970,
            tagline = "Next-Gen Efficient Air Logistics",
            mode = TransportMode.AIR,
            summary = "Composite-wing freighters delivering dramatic Jet-A fuel savings on high-margin express routes.",
        ),
    )

    val templates: List<FleetTemplate> = listOf(
        // ROAD
        FleetTemplate(
            modelId = "trk_fh16",
            modelName = "FH16 750 Globetrotter",
            manufacturerId = "volvo",
            mode = TransportMode.ROAD,
            purchasePrice = 68_000.0,
            payloadTons = 26.0,
            cruiseSpeedKmh = 88.0,
            fuelBurnPerKm = 0.34,
            maxRangeKm = 2400,
            upkeepPerHour = 24.0,
            minReputation = 1,
            specTag = "EUR6 • 750 HP",
            engineSpec = "D16K Inline-6 • 3,550 Nm",
            co2Rating = "B",
            description = "The benchmark European long-haul semi built for consistent highway schedules and low maintenance.",
        ),
        FleetTemplate(
            modelId = "trk_fm_eco",
            modelName = "FM EcoLine 500",
            manufacturerId = "volvo",
            mode = TransportMode.ROAD,
            purchasePrice = 54_000.0,
            payloadTons = 22.0,
            cruiseSpeedKmh = 84.0,
            fuelBurnPerKm = 0.27,
            maxRangeKm = 2100,
            upkeepPerHour = 19.0,
            minReputation = 1,
            specTag = "ECO • LOW BURN",
            engineSpec = "D13TC Turbo Compound",
            co2Rating = "A",
            description = "Entry-tier highway runner designed to maximize fuel margin on regional distribution corridors.",
        ),
        FleetTemplate(
            modelId = "trk_actros_reefer",
            modelName = "Actros L Cold-Chain",
            manufacturerId = "mercedes",
            mode = TransportMode.ROAD,
            purchasePrice = 112_000.0,
            payloadTons = 32.0,
            cruiseSpeedKmh = 92.0,
            fuelBurnPerKm = 0.39,
            maxRangeKm = 2800,
            upkeepPerHour = 32.0,
            minReputation = 1,
            specTag = "REEFER • -20°C",
            engineSpec = "OM 473 • Dual Thermal Unit",
            co2Rating = "B+",
            description = "Climate-controlled semi-trailer engineered for high-payout cold-chain pharma and fresh produce.",
        ),
        FleetTemplate(
            modelId = "trk_scania_s770",
            modelName = "S770 V8 Flagship",
            manufacturerId = "scania",
            mode = TransportMode.ROAD,
            purchasePrice = 148_000.0,
            payloadTons = 38.0,
            cruiseSpeedKmh = 98.0,
            fuelBurnPerKm = 0.43,
            maxRangeKm = 3200,
            upkeepPerHour = 36.0,
            minReputation = 2,
            specTag = "V8 • 770 HP",
            engineSpec = "DC16 16.4L V8 • 3,700 Nm",
            co2Rating = "B",
            description = "Commanding flagship heavy hauler delivering unmatched speed and payload across major highways.",
        ),
        // SEA
        FleetTemplate(
            modelId = "ship_feeder",
            modelName = "Baltic Feeder 1800",
            manufacturerId = "maersk_yard",
            mode = TransportMode.SEA,
            purchasePrice = 240_000.0,
            payloadTons = 480.0,
            cruiseSpeedKmh = 38.0,
            fuelBurnPerKm = 3.8,
            maxRangeKm = 18000,
            upkeepPerHour = 140.0,
            minReputation = 1,
            specTag = "1,800 TEU",
            engineSpec = "Low-Sulfur 2-Stroke Diesel",
            co2Rating = "A+",
            description = "Nimble coastal container carrier built for fast turnaround between European and African ports.",
        ),
        FleetTemplate(
            modelId = "ship_atlantic_exp",
            modelName = "Atlantic Express 3200",
            manufacturerId = "maersk_yard",
            mode = TransportMode.SEA,
            purchasePrice = 380_000.0,
            payloadTons = 840.0,
            cruiseSpeedKmh = 41.0,
            fuelBurnPerKm = 4.9,
            maxRangeKm = 21000,
            upkeepPerHour = 185.0,
            minReputation = 2,
            specTag = "3,200 TEU",
            engineSpec = "Hybrid Methanol-Ready",
            co2Rating = "A+",
            description = "Long-range liner optimized for steady North Atlantic and Mediterranean container voyages.",
        ),
        FleetTemplate(
            modelId = "ship_panamax",
            modelName = "Panamax Horizon 4500",
            manufacturerId = "hyundai_marine",
            mode = TransportMode.SEA,
            purchasePrice = 520_000.0,
            payloadTons = 1250.0,
            cruiseSpeedKmh = 43.0,
            fuelBurnPerKm = 6.2,
            maxRangeKm = 24000,
            upkeepPerHour = 245.0,
            minReputation = 2,
            specTag = "4,500 TEU",
            engineSpec = "MAN B&W 12K98ME",
            co2Rating = "A",
            description = "Ocean giant maximizing freight revenue per voyage across intercontinental trade lanes.",
        ),
        // AIR
        FleetTemplate(
            modelId = "air_a330f",
            modelName = "A330-200F Regional",
            manufacturerId = "airbus_cargo",
            mode = TransportMode.AIR,
            purchasePrice = 390_000.0,
            payloadTons = 62.0,
            cruiseSpeedKmh = 835.0,
            fuelBurnPerKm = 4.8,
            maxRangeKm = 13500,
            upkeepPerHour = 250.0,
            minReputation = 1,
            specTag = "MID-HAUL • 62T",
            engineSpec = "Dual RR Trent 700",
            co2Rating = "A",
            description = "Versatile twin-engine freighter engineered for rapid high-margin regional and continental air links.",
        ),
        FleetTemplate(
            modelId = "air_767f",
            modelName = "767-300F Freighter",
            manufacturerId = "boeing_cargo",
            mode = TransportMode.AIR,
            purchasePrice = 440_000.0,
            payloadTons = 54.0,
            cruiseSpeedKmh = 815.0,
            fuelBurnPerKm = 5.4,
            maxRangeKm = 14000,
            upkeepPerHour = 290.0,
            minReputation = 1,
            specTag = "LONG-HAUL JET",
            engineSpec = "GE CF6-80C2B6F",
            co2Rating = "B+",
            description = "Global express workhorse powering overnight parcel and high-value electronics corridors.",
        ),
        FleetTemplate(
            modelId = "air_a350f",
            modelName = "A350F NextGen",
            manufacturerId = "airbus_cargo",
            mode = TransportMode.AIR,
            purchasePrice = 760_000.0,
            payloadTons = 109.0,
            cruiseSpeedKmh = 905.0,
            fuelBurnPerKm = 7.1,
            maxRangeKm = 17500,
            upkeepPerHour = 410.0,
            minReputation = 3,
            specTag = "COMPOSITE • 109T",
            engineSpec = "Trent XWB-97",
            co2Rating = "A",
            description = "Carbon-fiber widebody freighter cutting Jet-A burn dramatically on ultra-long-haul routes.",
        ),
        FleetTemplate(
            modelId = "air_747f",
            modelName = "747-8F Supercargo",
            manufacturerId = "boeing_cargo",
            mode = TransportMode.AIR,
            purchasePrice = 890_000.0,
            payloadTons = 134.0,
            cruiseSpeedKmh = 895.0,
            fuelBurnPerKm = 9.8,
            maxRangeKm = 18500,
            upkeepPerHour = 480.0,
            minReputation = 3,
            specTag = "NOSE-LOAD • 134T",
            engineSpec = "4× GEnx-2B67B",
            co2Rating = "B",
            description = "The undisputed queen of global air cargo capable of lifting outsized machinery worldwide.",
        ),
    )

    private val driverNames = listOf(
        "M. Lindqvist", "T. Okafor", "R. Fernandez", "K. Mensah", "A. Novak",
        "H. Takahashi", "D. Kowalski", "S. Al-Mansoor", "L. Vance", "C. Dubois",
        "B. Adeyemi", "J. Mercer", "N. Patel", "E. Becker", "P. Osei",
    )

    fun pickDriverName(seed: Int): String = driverNames[seed % driverNames.size]

    fun distanceKm(fromCode: String, toCode: String): Double {
        val a = hubsByCode[fromCode] ?: return 500.0
        val b = hubsByCode[toCode] ?: return 500.0
        val r = 6371.0
        val dLat = (b.lat - a.lat) * PI / 180.0
        val dLon = (b.lon - a.lon) * PI / 180.0
        val lat1 = a.lat * PI / 180.0
        val lat2 = b.lat * PI / 180.0
        val h = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        val raw = 2 * r * atan2(sqrt(h), sqrt(1 - h))
        return (raw * 1.12).coerceAtLeast(360.0) // realistic road/sea routing curvature
    }

    fun initialStorms(): List<WeatherStorm> = listOf(
        WeatherStorm(
            id = "storm_atl",
            name = "North Atlantic Gale",
            mapX = 0.36f,
            mapY = 0.33f,
            radius = 0.085f,
            velocityX = 0.004f,
            severity = 0.32,
        ),
        WeatherStorm(
            id = "storm_ind",
            name = "Monsoon Squall",
            mapX = 0.70f,
            mapY = 0.56f,
            radius = 0.075f,
            velocityX = -0.003f,
            severity = 0.38,
        ),
    )

    fun estimateFuelCost(
        unit: FleetUnit,
        distanceKm: Double,
        dieselPrice: Double,
        jetFuelPrice: Double,
    ): Double {
        val fuelRate = if (unit.mode == TransportMode.AIR) jetFuelPrice else dieselPrice
        return (distanceKm * unit.fuelBurnPerKm * fuelRate).roundToInt().toDouble()
    }

    fun generateContract(
        idCounter: Long,
        unlockedHubs: Set<String>,
        ownedModes: Set<TransportMode>,
        dieselPrice: Double,
        jetFuelPrice: Double,
        preferredMode: TransportMode? = null,
        openedRoutes: List<OpenedRoute> = emptyList(),
    ): ContractOffer {
        val hubList = unlockedHubs.mapNotNull { hubsByCode[it] }.ifEmpty { hubs.take(2) }
        val mode = preferredMode ?: run {
            val pool = mutableListOf(TransportMode.ROAD, TransportMode.ROAD)
            if (hubList.size >= 2 && TransportMode.SEA in ownedModes) {
                pool.add(TransportMode.SEA); pool.add(TransportMode.SEA)
            } else if (hubList.size >= 3) {
                pool.add(TransportMode.SEA)
            }
            if (hubList.size >= 2 && TransportMode.AIR in ownedModes) {
                pool.add(TransportMode.AIR); pool.add(TransportMode.AIR)
            } else if (hubList.size >= 3) {
                pool.add(TransportMode.AIR)
            }
            pool.random()
        }

        // Prefer player's actually opened routes for this division (realistic tycoon network!)
        val modeRoutes = openedRoutes.filter { it.mode == mode }
        val (origin, dest) = if (modeRoutes.isNotEmpty()) {
            val rt = modeRoutes.random()
            val o = hubsByCode[rt.originCode] ?: hubs.first()
            val d = hubsByCode[rt.destCode] ?: hubs[1]
            if (Random.nextBoolean()) o to d else d to o
        } else {
            val anchor = hubList.random()
            val candidates = activeRegionHubs.filter { h ->
                h.code != anchor.code && when (mode) {
                    TransportMode.ROAD -> true
                    TransportMode.SEA -> anchor.supportsSea && h.supportsSea
                    TransportMode.AIR -> anchor.supportsAir && h.supportsAir
                }
            }
            val destHub = candidates.randomOrNull() ?: hubs.first { it.code != anchor.code }
            anchor to destHub
        }

        val dist = distanceKm(origin.code, dest.code)
        // Enforce realistic terminal cargo restrictions (no heavy industrial at Copenhagen/Frankfurt/etc.)
        val validCargo = allowedCargoBetween(origin.code, dest.code)
        val cargo = validCargo.random()
        val payload = when (mode) {
            TransportMode.ROAD -> Random.nextInt(14, 27).toDouble()
            TransportMode.SEA -> Random.nextInt(220, 480).toDouble()
            TransportMode.AIR -> Random.nextInt(24, 55).toDouble()
        }
        val refSpeed = when (mode) {
            TransportMode.ROAD -> 86.0
            TransportMode.SEA -> 40.0
            TransportMode.AIR -> 820.0
        }
        val fuelBurnRef = when (mode) {
            TransportMode.ROAD -> 0.35
            TransportMode.SEA -> 4.1
            TransportMode.AIR -> 5.8
        }
        val fuelPrice = if (mode == TransportMode.AIR) jetFuelPrice else dieselPrice
        val estFuel = dist * fuelBurnRef * fuelPrice
        val estHours = (dist / refSpeed).coerceAtLeast(1.8)
        val handling = origin.handlingFee + dest.handlingFee
        val baseMargin = when (mode) {
            TransportMode.ROAD -> Random.nextDouble(6_800.0, 14_200.0)
            TransportMode.SEA -> Random.nextDouble(28_000.0, 62_000.0)
            TransportMode.AIR -> Random.nextDouble(34_000.0, 74_000.0)
        }
        val basePayout = ((estFuel + handling + baseMargin * cargo.rateMultiplier) / 100.0).roundToInt() * 100.0
        val urgentBonus = ((basePayout * 0.18) / 50.0).roundToInt() * 50.0
        val penaltyFee = ((basePayout * 0.12) / 50.0).roundToInt() * 50.0
        val slaHours = estHours * cargo.urgencyHoursFactor + 1.5

        return ContractOffer(
            id = "cnt_$idCounter",
            originCode = origin.code,
            destCode = dest.code,
            mode = mode,
            cargo = cargo,
            payloadTons = payload,
            distanceKm = dist.roundToInt().toDouble(),
            basePayout = basePayout,
            urgentBonus = urgentBonus,
            penaltyFee = penaltyFee,
            slaHours = slaHours,
            expiresInHours = Random.nextDouble(18.0, 56.0),
        )
    }

    fun starterFleet(hqHubCode: String = "RTM"): List<FleetUnit> {
        val origin = if (hqHubCode == "HAM") "HAM" else "RTM"
        val dest = if (origin == "HAM") "RTM" else "HAM"
        val dist = distanceKm(origin, dest)
        return listOf(
            FleetUnit(
                id = "unit_starter_1",
                callsign = "MRD-101",
                templateId = "trk_fh16",
                modelName = "FH16 Heavy Semi",
                mode = TransportMode.ROAD,
                payloadTons = 26.0,
                cruiseSpeedKmh = 88.0,
                fuelBurnPerKm = 0.34,
                upkeepPerHour = 24.0,
                currentHubCode = origin,
                conditionPct = 92.0,
                odometerKm = 48_210.0,
                driverName = "M. Lindqvist",
                driverFatiguePct = 18.0,
                status = UnitStatus.EN_ROUTE,
                assignment = ActiveAssignment(
                    contractId = "cnt_init_1",
                    originCode = origin,
                    destCode = dest,
                    cargo = CargoType.AUTO_PARTS,
                    payloadTons = 22.0,
                    totalDistanceKm = dist,
                    traveledKm = dist * 0.28,
                    payout = 11_800.0,
                    urgentBonus = 2_100.0,
                    penaltyFee = 1_400.0,
                    elapsedHours = 1.6,
                    slaDeadlineHours = 7.8,
                    fuelCostPaid = 290.0,
                ),
                lifetimeProfit = 0.0,
                deliveriesCompleted = 0,
            ),
        )
    }
}
