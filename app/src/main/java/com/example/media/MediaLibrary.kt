package com.example.media

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirlineSeatFlat
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsCar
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
    }

    object Trailers {
        val byEquipment: Map<EquipmentType, TrailerMediaAsset> = EquipmentType.entries.associateWith { eq ->
            val realSpec = RealTrailerCatalog.specFor(eq)
            val preview = when (eq.mode) {
                TransportMode.ROAD -> R.drawable.img_trailers_logistics_bay_1798679022697
                TransportMode.SEA -> R.drawable.img_fleet_ship
                TransportMode.AIR -> R.drawable.img_fleet_plane
            }
            TrailerMediaAsset(
                equipmentType = eq,
                title = eq.displayName,
                oemLabel = realSpec?.oemName ?: eq.shortLabel,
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
                partGroup = "ENGINE",
                title = eng.displayName,
                specBadge = "${eng.hp} HP • ${eng.torqueNm} Nm",
                previewRes = R.drawable.img_parts_powertrain_studio_1798679022006,
                icon = Icons.Rounded.Speed,
                accent = HighwayAmber,
            )
        }

        val chassis: Map<ChassisConfig, PartMediaAsset> = ChassisConfig.entries.associateWith { ch ->
            PartMediaAsset(
                partKey = ch.name,
                partGroup = "CHASSIS",
                title = ch.displayName,
                specBadge = "${ch.shortLabel} • ${ch.gcwLimitTons.toInt()}t GCW",
                previewRes = R.drawable.img_parts_powertrain_studio_1798679022006,
                icon = Icons.Rounded.Settings,
                accent = ch.accent,
            )
        }

        val cabins: Map<CabinOption, PartMediaAsset> = CabinOption.entries.associateWith { cab ->
            PartMediaAsset(
                partKey = cab.name,
                partGroup = "CABIN",
                title = cab.displayName,
                specBadge = cab.shortLabel,
                previewRes = R.drawable.img_driver_crew_portrait_1798679020914,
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
                previewRes = R.drawable.img_parts_powertrain_studio_1798679022006,
                icon = Icons.Rounded.LocalGasStation,
                accent = HighwayAmber,
            )
        }

        val tires: Map<TireOption, PartMediaAsset> = TireOption.entries.associateWith { tir ->
            PartMediaAsset(
                partKey = tir.name,
                partGroup = "TIRES",
                title = tir.displayName,
                specBadge = tir.shortLabel,
                previewRes = R.drawable.img_parts_powertrain_studio_1798679022006,
                icon = Icons.Rounded.TireRepair,
                accent = tir.rimAccent,
            )
        }

        val allCount: Int
            get() = engines.size + chassis.size + cabins.size + tanks.size + tires.size

        fun forEngine(engine: EngineOption): PartMediaAsset = engines.getValue(engine)
        fun forChassis(config: ChassisConfig): PartMediaAsset = chassis.getValue(config)
        fun forCabin(cabin: CabinOption): PartMediaAsset = cabins.getValue(cabin)
        fun forTank(tank: TankOption): PartMediaAsset = tanks.getValue(tank)
        fun forTire(tire: TireOption): PartMediaAsset = tires.getValue(tire)
    }

    object Drivers {
        private val profileArchetypes = listOf(
            DriverMediaAsset("drv_nordic", "Nordic Heavy Crew", "SE", "CE+ADR", "Long-Haul Specialist", R.drawable.img_driver_crew_portrait_1798679020914, SignalEmerald),
            DriverMediaAsset("drv_alpine", "Alpine Express Crew", "DE", "CE+OVER", "Mountain Corridor Lead", R.drawable.img_driver_crew_portrait_1798679020914, HighwayAmber),
            DriverMediaAsset("drv_benelux", "Rotterdam Port Crew", "NL", "CE+ISO", "Port Shuttle Veteran", R.drawable.img_driver_crew_portrait_1798679020914, MaritimeCyan),
            DriverMediaAsset("drv_atlantic", "Atlantic Cold-Chain", "FR", "CE+ATP", "Pharma Reefer Captain", R.drawable.img_driver_crew_portrait_1798679020914, Color(0xFFB388FF)),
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
            CargoType.GENERAL to CargoMediaAsset(CargoType.GENERAL, "General Freight", "PALLET / XL", R.drawable.img_trailers_logistics_bay_1798679022697, HighwayAmber),
            CargoType.AUTO_PARTS to CargoMediaAsset(CargoType.AUTO_PARTS, "Auto Components", "JIT TIMED", R.drawable.img_parts_powertrain_studio_1798679022006, Color(0xFF90CAF9)),
            CargoType.COLD_CHAIN to CargoMediaAsset(CargoType.COLD_CHAIN, "Cold-Chain Pharma", "-25°C ATP", R.drawable.img_trailers_logistics_bay_1798679022697, MaritimeCyan),
            CargoType.ELECTRONICS to CargoMediaAsset(CargoType.ELECTRONICS, "Precision Electronics", "SEALED", R.drawable.img_terminal_hub_1798665311660, Color(0xFFB388FF)),
            CargoType.INDUSTRIAL to CargoMediaAsset(CargoType.INDUSTRIAL, "Heavy Machinery", "OVERSIZE", R.drawable.img_trailers_logistics_bay_1798679022697, Color(0xFFFF7043)),
            CargoType.AGRI_BULK to CargoMediaAsset(CargoType.AGRI_BULK, "Food & Produce", "FRESH", R.drawable.img_route_corridor_1798665311464, SignalEmerald),
        )

        fun resolve(type: CargoType): CargoMediaAsset = byType.getValue(type)
    }

    object World {
        val splashHero = WorldSceneAsset("splash", "Meridian Command", "Global Logistics Network", R.drawable.img_splash_transport_1798661466494)
        val commandHero = WorldSceneAsset("command_hq", "Operations HQ", "Executive Telemetry Deck", R.drawable.img_command_hero)
        val terminalHub = WorldSceneAsset("terminal_hub", "Freight Terminal", "Intermodal Port & Rail Hub", R.drawable.img_terminal_hub_1798665311660)
        val highwayCorridor = WorldSceneAsset("highway", "European Corridor", "Trans-European Highway Artery", R.drawable.img_route_corridor_1798665311464)
        val partsStudio = WorldSceneAsset("parts_bay", "Powertrain Studio", "Engine, Tank & Tire Engineering", R.drawable.img_parts_powertrain_studio_1798679022006)
        val trailerYard = WorldSceneAsset("trailer_yard", "Trailer Yard", "Commercial Semi-Trailer Lineup", R.drawable.img_trailers_logistics_bay_1798679022697)

        val allScenes: List<WorldSceneAsset> = listOf(
            splashHero,
            commandHero,
            terminalHub,
            highwayCorridor,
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
