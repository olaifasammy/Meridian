package com.example.media

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirlineSeatFlat
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.game.CabinOption
import com.example.game.CargoType
import com.example.game.ChassisConfig
import com.example.game.EngineOption
import com.example.game.EquipmentType
import com.example.game.RealTrailerCatalog
import com.example.game.TankOption
import com.example.game.TireOption
import com.example.game.TransportMode
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald
import kotlin.math.abs

/**
 * Centralized, modular Media Library for Meridian.
 * Organizes Trucks, Trailers, Mechanical Parts, Drivers, Cargo, and World scenes in
 * dedicated registries so new artwork can be swapped in per-asset without editing UI code.
 */
object MediaLibrary {

    object Trucks {
        val byManufacturer: Map<String, TruckMediaAsset> = mapOf(
            "volvo" to TruckMediaAsset(
                id = "truck_volvo_fh16",
                manufacturerId = "volvo",
                mode = TransportMode.ROAD,
                title = "Volvo FH16 Aero",
                studioSubtitle = "Gothenburg Aero Flagship",
                studioRes = R.drawable.truck_volvo_fh16_studio_1798678369868,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = HighwayAmber,
                countryCode = "SE",
            ),
            "mercedes" to TruckMediaAsset(
                id = "truck_mercedes_actros",
                manufacturerId = "mercedes",
                mode = TransportMode.ROAD,
                title = "Mercedes-Benz Actros L",
                studioSubtitle = "Wörth ProCabin Aero",
                studioRes = R.drawable.truck_actros_reefer_studio_1798678370169,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = MaritimeCyan,
                countryCode = "DE",
            ),
            "scania" to TruckMediaAsset(
                id = "truck_scania_s770",
                manufacturerId = "scania",
                mode = TransportMode.ROAD,
                title = "Scania S770 V8",
                studioSubtitle = "Södertälje V8 King",
                studioRes = R.drawable.truck_scania_v8_studio_1798678370160,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = Color(0xFFFF7043),
                countryCode = "SE",
            ),
            "man" to TruckMediaAsset(
                id = "truck_man_tgx",
                manufacturerId = "man",
                mode = TransportMode.ROAD,
                title = "MAN TGX Lion S",
                studioSubtitle = "Munich Individual Edition",
                studioRes = R.drawable.truck_man_lions_studio_1798678370122,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = SignalEmerald,
                countryCode = "DE",
            ),
            // AMERICA
            "freightliner" to TruckMediaAsset(
                id = "truck_freightliner_cascadia",
                manufacturerId = "freightliner",
                mode = TransportMode.ROAD,
                title = "Freightliner Cascadia",
                studioSubtitle = "Portland Highway Flagship",
                studioRes = R.drawable.img_truck_us_aero_1798831412096,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = Color(0xFF94A3B8),
                countryCode = "US",
            ),
            "kenworth" to TruckMediaAsset(
                id = "truck_kenworth_w990",
                manufacturerId = "kenworth",
                mode = TransportMode.ROAD,
                title = "Kenworth W990",
                studioSubtitle = "Pacific Northwest Legend",
                studioRes = R.drawable.img_truck_us_longnose_1798831411763,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = Color(0xFFEF4444),
                countryCode = "US",
            ),
            "peterbilt" to TruckMediaAsset(
                id = "truck_peterbilt_389",
                manufacturerId = "peterbilt",
                mode = TransportMode.ROAD,
                title = "Peterbilt 389",
                studioSubtitle = "Denton Red Oval Classic",
                studioRes = R.drawable.img_truck_us_longnose_1798831411763,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = Color(0xFFDC2626),
                countryCode = "US",
            ),
            "mack" to TruckMediaAsset(
                id = "truck_mack_anthem",
                manufacturerId = "mack",
                mode = TransportMode.ROAD,
                title = "Mack Anthem",
                studioSubtitle = "Greensboro Heavy Muscle",
                studioRes = R.drawable.img_truck_us_aero_1798831412096,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = HighwayAmber,
                countryCode = "US",
            ),
            "western_star" to TruckMediaAsset(
                id = "truck_western_star_57x",
                manufacturerId = "western_star",
                mode = TransportMode.ROAD,
                title = "Western Star X-Series",
                studioSubtitle = "North American Severe Duty",
                studioRes = R.drawable.img_truck_us_aero_1798831412096,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = MaritimeCyan,
                countryCode = "US",
            ),
            // ASIA
            "fuso" to TruckMediaAsset(
                id = "truck_fuso_supergreat",
                manufacturerId = "fuso",
                mode = TransportMode.ROAD,
                title = "Fuso Super Great",
                studioSubtitle = "Kawasaki Precision COE",
                studioRes = R.drawable.img_truck_asia_coe_1798831411756,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = Color(0xFFEF4444),
                countryCode = "JP",
            ),
            "hino" to TruckMediaAsset(
                id = "truck_hino_profia",
                manufacturerId = "hino",
                mode = TransportMode.ROAD,
                title = "Hino Profia",
                studioSubtitle = "Tokyo Express Reliability",
                studioRes = R.drawable.img_truck_asia_coe_1798831411756,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = Color(0xFFF97316),
                countryCode = "JP",
            ),
            "isuzu" to TruckMediaAsset(
                id = "truck_isuzu_giga",
                manufacturerId = "isuzu",
                mode = TransportMode.ROAD,
                title = "Isuzu Giga Max",
                studioSubtitle = "Yokohama Port Specialist",
                studioRes = R.drawable.img_truck_asia_coe_1798831411756,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = Color(0xFFDC2626),
                countryCode = "JP",
            ),
            "ud_trucks" to TruckMediaAsset(
                id = "truck_ud_quon",
                manufacturerId = "ud_trucks",
                mode = TransportMode.ROAD,
                title = "UD Quon",
                studioSubtitle = "Ageo Escot-VI COE",
                studioRes = R.drawable.img_truck_asia_coe_1798831411756,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = Color(0xFFCBD5E1),
                countryCode = "JP",
            ),
            "sinotruk" to TruckMediaAsset(
                id = "truck_sinotruk_howo",
                manufacturerId = "sinotruk",
                mode = TransportMode.ROAD,
                title = "Sinotruk HOWO-TH7",
                studioSubtitle = "Jinan Continental Heavy",
                studioRes = R.drawable.img_truck_asia_coe_1798831411756,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = HighwayAmber,
                countryCode = "CN",
            ),
            // ELECTRIC
            "tesla" to TruckMediaAsset(
                id = "truck_tesla_semi",
                manufacturerId = "tesla",
                mode = TransportMode.ROAD,
                title = "Tesla Semi",
                studioSubtitle = "All-Electric Tri-Motor",
                studioRes = R.drawable.img_truck_ev_semi_1798831412822,
                highwayRes = R.drawable.img_route_corridor_1798665311464,
                brandAccent = SignalEmerald,
                countryCode = "US",
            ),
        )

        private val seaAsset = TruckMediaAsset(
            id = "vessel_sea_default",
            manufacturerId = "maersk",
            mode = TransportMode.SEA,
            title = "Container & Ro-Ro Vessel",
            studioSubtitle = "Deep-Sea Marine Fleet",
            studioRes = R.drawable.img_fleet_ship,
            highwayRes = R.drawable.img_terminal_hub_1798665311660,
            brandAccent = MaritimeCyan,
            countryCode = "EU",
        )

        private val airAsset = TruckMediaAsset(
            id = "aircraft_air_default",
            manufacturerId = "airbus",
            mode = TransportMode.AIR,
            title = "Heavy Cargo Freighter",
            studioSubtitle = "High-Altitude Air Corridor",
            studioRes = R.drawable.img_fleet_plane,
            highwayRes = R.drawable.img_command_hero,
            brandAccent = SignalEmerald,
            countryCode = "EU",
        )

        private val defaultRoadAsset = TruckMediaAsset(
            id = "truck_road_default",
            manufacturerId = "generic",
            mode = TransportMode.ROAD,
            title = "Heavy Euro Tractor",
            studioSubtitle = "Continental Highway Tractor",
            studioRes = R.drawable.img_fleet_truck,
            highwayRes = R.drawable.img_route_corridor_1798665311464,
            brandAccent = HighwayAmber,
            countryCode = "EU",
        )

        fun resolve(manufacturerId: String?, mode: TransportMode): TruckMediaAsset = when (mode) {
            TransportMode.ROAD -> byManufacturer[manufacturerId] ?: defaultRoadAsset
            TransportMode.SEA -> seaAsset
            TransportMode.AIR -> airAsset
        }

        @DrawableRes
        fun studioDrawable(manufacturerId: String?, mode: TransportMode): Int =
            resolve(manufacturerId, mode).studioRes

        @DrawableRes
        fun studioDrawableForModel(
            modelId: String?,
            manufacturerId: String?,
            mode: TransportMode,
            isElectric: Boolean = false,
        ): Int {
            if (mode != TransportMode.ROAD) return studioDrawable(manufacturerId, mode)
            return when (modelId) {
                "trk_freightliner_122sd",
                "trk_kenworth_w990",
                "trk_peterbilt_389",
                "trk_mack_pinnacle",
                "trk_wstar_49x" -> R.drawable.img_truck_us_longnose_1798831411763

                "trk_freightliner_cascadia",
                "trk_kenworth_t680",
                "trk_peterbilt_579",
                "trk_mack_anthem",
                "trk_wstar_57x" -> R.drawable.img_truck_us_aero_1798831412096

                "trk_tesla_semi",
                "trk_freightliner_ecascadia" -> R.drawable.img_truck_ev_semi_1798831412822

                "trk_volvo_fh_ev",
                "trk_mercedes_eactros",
                "trk_scania_45r_ev" -> R.drawable.img_truck_ev_euro_1798831414855

                else -> if (isElectric) R.drawable.img_truck_ev_euro_1798831414855 else studioDrawable(manufacturerId, mode)
            }
        }
    }

    object Trailers {
        val byEquipment: Map<EquipmentType, TrailerMediaAsset> = EquipmentType.entries.associateWith { eq ->
            val realSpec = RealTrailerCatalog.specFor(eq)
            val rigSprite = RigSpriteLibrary.resolveTrailer(eq)
            val preview = when {
                rigSprite != null -> rigSprite.drawableRes
                eq.mode == TransportMode.SEA -> R.drawable.img_fleet_ship
                eq.mode == TransportMode.AIR -> R.drawable.img_fleet_plane
                else -> R.drawable.img_trailers_logistics_bay_1798679022697
            }
            TrailerMediaAsset(
                equipmentType = eq,
                title = eq.displayName,
                oemLabel = rigSprite?.oemLabel ?: realSpec?.oemName ?: eq.shortLabel,
                categoryBadge = eq.shortLabel,
                previewRes = preview,
                accent = eq.accent,
            )
        }

        fun resolve(equipmentType: EquipmentType): TrailerMediaAsset =
            byEquipment[equipmentType] ?: TrailerMediaAsset(
                equipmentType = equipmentType,
                title = equipmentType.displayName,
                oemLabel = equipmentType.shortLabel,
                categoryBadge = equipmentType.shortLabel,
                previewRes = R.drawable.img_trailers_logistics_bay_1798679022697,
                accent = equipmentType.accent,
            )
    }

    object Parts {
        val engines: Map<EngineOption, PartMediaAsset> = EngineOption.entries.associateWith { eng ->
            PartMediaAsset(
                partKey = eng.name,
                partGroup = if (eng.isElectric) "E-DRIVE" else "ENGINE",
                title = eng.displayName,
                specBadge = if (eng.isElectric) "${eng.hp} HP EV • ${eng.torqueNm} Nm" else "${eng.hp} HP • ${eng.torqueNm} Nm",
                previewRes = if (eng.isElectric) R.drawable.part_ev_motor else R.drawable.part_engine_v8,
                icon = if (eng.isElectric) Icons.Rounded.ElectricBolt else Icons.Rounded.Speed,
                accent = if (eng.isElectric) SignalEmerald else HighwayAmber,
            )
        }

        val chassis: Map<ChassisConfig, PartMediaAsset> = ChassisConfig.entries.associateWith { ch ->
            PartMediaAsset(
                partKey = ch.name,
                partGroup = "CHASSIS",
                title = ch.displayName,
                specBadge = "${ch.shortLabel} • ${ch.gcwLimitTons.toInt()}t GCW",
                previewRes = R.drawable.part_chassis_frame,
                icon = Icons.Rounded.Settings,
                accent = ch.accent,
            )
        }

        val electricChassis: Map<ChassisConfig, PartMediaAsset> = ChassisConfig.entries.associateWith { ch ->
            PartMediaAsset(
                partKey = "${ch.name}_EV",
                partGroup = "E-CHASSIS",
                title = "${ch.shortLabel} Electric Frame",
                specBadge = "${ch.shortLabel} • ${ch.gcwLimitTons.toInt()}t GCW",
                previewRes = R.drawable.part_ev_chassis,
                icon = Icons.Rounded.ElectricBolt,
                accent = SignalEmerald,
            )
        }

        val cabins: Map<CabinOption, PartMediaAsset> = CabinOption.entries.associateWith { cab ->
            PartMediaAsset(
                partKey = cab.name,
                partGroup = "CABIN",
                title = cab.displayName,
                specBadge = cab.shortLabel,
                previewRes = R.drawable.part_cabin_sleeper,
                icon = Icons.Rounded.AirlineSeatFlat,
                accent = SignalEmerald,
            )
        }

        val tanks: Map<TankOption, PartMediaAsset> = TankOption.entries.associateWith { tnk ->
            PartMediaAsset(
                partKey = tnk.name,
                partGroup = "FUEL TANK",
                title = tnk.displayName,
                specBadge = "${tnk.liters} L",
                previewRes = R.drawable.part_fuel_tank,
                icon = Icons.Rounded.LocalGasStation,
                accent = HighwayAmber,
            )
        }

        val batteryPacks: Map<TankOption, PartMediaAsset> = TankOption.entries.associateWith { tnk ->
            val (title, kwhBadge) = when (tnk) {
                TankOption.TANK_600 -> "550 kWh Regional Pack" to "550 kWh LFP"
                TankOption.TANK_1000 -> "780 kWh Long-Range Pack" to "780 kWh NMC"
                TankOption.TANK_1450 -> "980 kWh MCS Max Pack" to "980 kWh MCS"
            }
            PartMediaAsset(
                partKey = "${tnk.name}_EV",
                partGroup = "BATTERY PACK",
                title = title,
                specBadge = kwhBadge,
                previewRes = R.drawable.part_ev_battery,
                icon = Icons.Rounded.BatteryChargingFull,
                accent = SignalEmerald,
            )
        }

        val tires: Map<TireOption, PartMediaAsset> = TireOption.entries.associateWith { tir ->
            PartMediaAsset(
                partKey = tir.name,
                partGroup = "TIRES",
                title = tir.displayName,
                specBadge = tir.shortLabel,
                previewRes = R.drawable.part_tires_alloy,
                icon = Icons.Rounded.TireRepair,
                accent = tir.rimAccent,
            )
        }

        val allCount: Int
            get() = engines.size + chassis.size + cabins.size + tanks.size + batteryPacks.size + tires.size

        fun forEngine(engine: EngineOption): PartMediaAsset = engines.getValue(engine)
        fun forChassis(config: ChassisConfig, isElectric: Boolean = false): PartMediaAsset =
            if (isElectric) electricChassis.getValue(config) else chassis.getValue(config)
        fun forCabin(cabin: CabinOption): PartMediaAsset = cabins.getValue(cabin)
        fun forTank(tank: TankOption, isElectric: Boolean = false): PartMediaAsset =
            if (isElectric) batteryPacks.getValue(tank) else tanks.getValue(tank)
        fun forTire(tire: TireOption): PartMediaAsset = tires.getValue(tire)
    }

    object Drivers {
        private val profileArchetypes = listOf(
            DriverMediaAsset("drv_nordic", "Nordic Heavy Crew", "SE", "CE+ADR", "Long-Haul Specialist", R.drawable.driver_nordic_heavy, SignalEmerald),
            DriverMediaAsset("drv_alpine", "Alpine Express Crew", "DE", "CE+OVER", "Mountain Corridor Lead", R.drawable.driver_alpine_express, HighwayAmber),
            DriverMediaAsset("drv_benelux", "Rotterdam Port Crew", "NL", "CE+ISO", "Port Shuttle Veteran", R.drawable.driver_port_veteran, MaritimeCyan),
            DriverMediaAsset("drv_atlantic", "Atlantic Cold-Chain", "FR", "CE+ATP", "Pharma Reefer Captain", R.drawable.driver_coldchain_lead, Color(0xFFB388FF)),
        )

        fun resolve(driverName: String, mode: TransportMode = TransportMode.ROAD): DriverMediaAsset {
            val base = profileArchetypes[abs(driverName.hashCode()) % profileArchetypes.size]
            val role = when (mode) {
                TransportMode.ROAD -> base.roleTitle
                TransportMode.SEA -> "Master Mariner"
                TransportMode.AIR -> "Cargo Flight Captain"
            }
            return base.copy(displayName = driverName, roleTitle = role)
        }

        val archetypeCount: Int get() = profileArchetypes.size
    }

    object Cargo {
        val byType: Map<CargoType, CargoMediaAsset> = mapOf(
            CargoType.GENERAL to CargoMediaAsset(CargoType.GENERAL, "General Freight", "PALLET / XL", R.drawable.cargo_general_pallets, HighwayAmber),
            CargoType.AUTO_PARTS to CargoMediaAsset(CargoType.AUTO_PARTS, "Auto Components", "JIT TIMED", R.drawable.cargo_auto_parts, Color(0xFF90CAF9)),
            CargoType.COLD_CHAIN to CargoMediaAsset(CargoType.COLD_CHAIN, "Cold-Chain Pharma", "-25°C ATP", R.drawable.cargo_cold_pharma, MaritimeCyan),
            CargoType.ELECTRONICS to CargoMediaAsset(CargoType.ELECTRONICS, "Precision Electronics", "SEALED", R.drawable.cargo_electronics, Color(0xFFB388FF)),
            CargoType.INDUSTRIAL to CargoMediaAsset(CargoType.INDUSTRIAL, "Heavy Machinery", "OVERSIZE", R.drawable.cargo_heavy_machinery, Color(0xFFFF7043)),
            CargoType.AGRI_BULK to CargoMediaAsset(CargoType.AGRI_BULK, "Food & Produce", "FRESH", R.drawable.cargo_fresh_produce, SignalEmerald),
        )

        fun resolve(type: CargoType): CargoMediaAsset = byType.getValue(type)
    }

    object World {
        val splashHero = WorldSceneAsset("splash", "Meridian Command", "Global Logistics Network", R.drawable.img_splash_transport_1798661466494)
        val commandHero = WorldSceneAsset("command_hq", "Operations HQ", "Executive Telemetry Deck", R.drawable.img_command_hero)
        val terminalHub = WorldSceneAsset("terminal_hub", "Freight Terminal", "Intermodal Port & Rail Hub", R.drawable.img_terminal_hub_1798665311660)
        val highwayCorridor = WorldSceneAsset("highway", "European Corridor", "Trans-European Highway Artery", R.drawable.img_route_corridor_1798665311464)
        val govCenter = WorldSceneAsset("gov_center", "Transport Registry", "Plates, Permits & Inspections", R.drawable.world_gov_center)
        val partsStudio = WorldSceneAsset("parts_bay", "Powertrain Studio", "Engine, Tank & Tire Engineering", R.drawable.img_parts_powertrain_studio_1798679022006)
        val trailerYard = WorldSceneAsset("trailer_yard", "Trailer Yard", "Commercial Semi-Trailer Lineup", R.drawable.img_trailers_logistics_bay_1798679022697)

        val allScenes: List<WorldSceneAsset> = listOf(
            splashHero,
            commandHero,
            terminalHub,
            highwayCorridor,
            govCenter,
            partsStudio,
            trailerYard,
        )
    }

    fun inventorySummary(): MediaInventorySummary = MediaInventorySummary(
        trucksCount = Trucks.byManufacturer.size + 2,
        trailersCount = Trailers.byEquipment.size,
        partsCount = Parts.allCount,
        driversCount = Drivers.archetypeCount,
        worldScenesCount = World.allScenes.size,
    )
}
