package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Anchor
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.OilBarrel
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CargoType
import com.example.game.EquipmentType
import com.example.ui.theme.MonoSmall
import java.util.Locale

fun equipmentTypeIcon(equipmentType: EquipmentType): ImageVector = when (equipmentType) {
    EquipmentType.CURTAINSIDER -> Icons.Rounded.LocalShipping
    EquipmentType.DRY_VAN -> Icons.Rounded.Inventory2
    EquipmentType.REEFER -> Icons.Rounded.AcUnit
    EquipmentType.FLATBED -> Icons.Rounded.Layers
    EquipmentType.LOWBOY -> Icons.Rounded.PrecisionManufacturing
    EquipmentType.DOUBLE_TRAILER -> Icons.Rounded.DynamicFeed
    EquipmentType.INTERMODAL -> Icons.Rounded.ViewInAr
    EquipmentType.TANKER -> Icons.Rounded.OilBarrel
    EquipmentType.SEA_CONTAINER -> Icons.Rounded.DirectionsBoat
    EquipmentType.SEA_REEFER -> Icons.Rounded.AcUnit
    EquipmentType.SEA_HEAVY_RORO -> Icons.Rounded.Anchor
    EquipmentType.AIR_ULD -> Icons.Rounded.Flight
    EquipmentType.AIR_ENVIROTAINER -> Icons.Rounded.AcUnit
    EquipmentType.AIR_OUTSIZED -> Icons.Rounded.FlightTakeoff
}

fun cargoTypeIcon(cargo: CargoType): ImageVector = when (cargo) {
    CargoType.COLD_CHAIN -> Icons.Rounded.AcUnit
    CargoType.AUTO_PARTS -> Icons.Rounded.DirectionsCar
    CargoType.ELECTRONICS -> Icons.Rounded.Memory
    CargoType.INDUSTRIAL -> Icons.Rounded.Construction
    CargoType.AGRI_BULK -> Icons.Rounded.Grass
    CargoType.GENERAL -> Icons.Rounded.Inventory2
}

/**
 * Resolves the exact real-world object icon drawable (transparent 3D item graphic)
 * representing the actual commodity/load being transported, with smart category & rig fallbacks.
 */
@DrawableRes
fun resolveLoadItemDrawable(
    productName: String,
    cargoType: CargoType,
    equipmentType: EquipmentType,
): Int {
    val p = productName.trim().lowercase(Locale.US)
    if (p.isNotEmpty()) {
        // 1. Pharma / Biologics / Medical Cold-Chain
        when {
            "vaccine" in p || "insulin" in p || "injection" in p || "surgical" in p || "syring" in p -> return R.drawable.item_syringe
            "blood" in p || "plasma" in p -> return R.drawable.item_blood
            "dna" in p || "biologic" in p || "antibody" in p || "cell therapy" in p || "peptide" in p || "oncology" in p || "recombinant" in p -> return R.drawable.item_dna
            "reagent" in p || "pcr" in p || "bio-sample" in p || "fermentation" in p || "organ-preservation" in p || "diagnostic" in p || "saline" in p || "dialysis" in p -> return R.drawable.item_test_tube
            "mri" in p || "optical lens" in p || "contact lens" in p -> return R.drawable.item_camera_lens
            "pharmaceutical" in p || "pharma" in p || "blister" in p || "medical" in p || "dental" in p -> return R.drawable.item_pill
            "cryo" in p && ("dewar" in p || "pod" in p) -> return R.drawable.item_ice
        }

        // 2. Fresh & Frozen Food / Seafood / Dairy / Produce / Beverages
        when {
            "salmon" in p || "cod " in p || "herring" in p || "whitefish" in p || "fish oil" in p -> return R.drawable.item_fish
            "shrimp" in p -> return R.drawable.item_shrimp
            "langoustine" in p || "lobster" in p -> return R.drawable.item_lobster
            "pork" in p || "beef" in p -> return R.drawable.item_meat
            "poultry" in p -> return R.drawable.item_poultry
            "cheese" in p || "mozzarella" in p || "burrata" in p -> return R.drawable.item_cheese
            "milk" in p || "yogurt" in p || "dairy" in p -> return R.drawable.item_milk
            "egg" in p -> return R.drawable.item_egg
            "strawberr" in p || "raspberr" in p -> return R.drawable.item_strawberry
            "blueberr" in p -> return R.drawable.item_blueberries
            "tomato" in p -> return R.drawable.item_tomato
            "apple" in p -> return R.drawable.item_apple
            "citrus" in p || "orange" in p -> return R.drawable.item_citrus
            "olive" in p -> return R.drawable.item_olive
            "tulip" in p || "lilies" in p || "botanical" in p -> return R.drawable.item_tulip
            "sunflower" in p -> return R.drawable.item_sunflower
            "gelato" in p || "sorbet" in p || "ice cream" in p -> return R.drawable.item_ice_cream
            "chocolate" in p || "praline" in p -> return R.drawable.item_chocolate
            "croissant" in p -> return R.drawable.item_croissant
            "pizza" in p -> return R.drawable.item_pizza
            "potato" in p || "fries" in p -> return R.drawable.item_fries
            "pasta" in p || "spaghetti" in p -> return R.drawable.item_spaghetti
            "coffee" in p -> return R.drawable.item_coffee
            "wine" in p || "bordeaux" in p || "rioja" in p -> return R.drawable.item_wine
            "beer" in p || "brewery" in p || "yeast" in p -> return R.drawable.item_beer
            "champagne" in p || "sparkling" in p -> return R.drawable.item_champagne
            "mineral water" in p || "purified water" in p -> return R.drawable.item_water
            "canned" in p || "syrup" in p || "sugar" in p || "vinegar" in p || "canola" in p || "juice" in p -> return R.drawable.item_canned_food
            "pet food" in p || "kibble" in p -> return R.drawable.item_bone
            "bean" in p || "peat" in p || "compost" in p || "horticult" in p -> return R.drawable.item_beans
            "wheat" in p || "flour" in p || "barley" in p || "malt" in p || "grain" in p || "seed" in p || "oat" in p || "cereal" in p || "rice" in p || "straw" in p || "produce" in p -> return R.drawable.item_grain
        }

        // 3. Aerospace, Rail, Maritime & Agricultural Machinery
        when {
            "combine harvester" in p || "harvester" in p || "tractor" in p || "forestry forwarder" in p || "grain silo auger" in p -> return R.drawable.item_tractor
            "locomotive" in p || "railway" in p || "railroad" in p || "tramway" in p || "bogie" in p -> return R.drawable.item_locomotive
            "jet engine" in p || "avionics" in p -> return R.drawable.item_airplane
            "satellite" in p -> return R.drawable.item_satellite
            "marine propulsion" in p || "marine engine" in p || "offshore platform" in p -> return R.drawable.item_ship
            "excavator" in p || "crane" in p || "tunnel" in p || "dredger" in p || "reach-stacker" in p || "straddle carrier" in p || "paver" in p || "dump truck" in p || "crushing" in p || "forklift" in p -> return R.drawable.item_crane
        }

        // 4. Electronics, EV & Telecom
        when {
            "oled" in p && "smart tv" in p -> return R.drawable.item_tv
            "smartphone" in p -> return R.drawable.item_phone
            "laptop" in p || "workstation" in p -> return R.drawable.item_laptop
            "server" in p || "plc" in p || "wafer" in p || "chip" in p || "infotainment" in p || "consumer tech" in p || "electronics" in p || "instrumentation" in p || "laser" in p -> return R.drawable.item_desktop
            "robotic" in p || "robotics" in p -> return R.drawable.item_robot
            "5g" in p || "telecom" in p || "router" in p || "radar" in p || "ecu" in p -> return R.drawable.item_satellite_dish
            "solar" in p -> return R.drawable.item_sun_solar
            "battery" in p || "lithium" in p || "ups" in p || "electrode" in p || "electrolyte" in p -> return R.drawable.item_battery
            "headlamp" in p || "streetlight" in p || "lighting" in p -> return R.drawable.item_light_bulb
            "charger" in p || "transformer" in p || "switchgear" in p || "switchroom" in p || "high-voltage" in p || "smart grid" in p || "breaker" in p || "inverter" in p || "sub-station" in p || "substation" in p || "turbine" in p || "cable reel" in p -> return R.drawable.item_high_voltage
        }

        // 5. Energy, Chemicals, Industrial Steel & Construction
        when {
            "ethanol" in p || "adblue" in p || "urea" in p || "hydraulic" in p -> return R.drawable.item_fuel_pump
            "lubricant" in p || "oil drum" in p || "steel drum" in p || "polyol" in p -> return R.drawable.item_oil_drum
            "nitrogen" in p || "argon" in p || "sodium" in p || "calcium" in p || "polymer" in p || "resin" in p || "epoxy" in p || "toner" in p -> return R.drawable.item_alembic
            "timber" in p || "lumber" in p || "flooring" in p || "truss" in p || "utility pole" in p || "guardrail" in p -> return R.drawable.item_wood
            "cement" in p || "concrete" in p || "tile" in p || "gypsum" in p || "drywall" in p || "rockwool" in p || "brick" in p -> return R.drawable.item_brick
            "granite" in p || "quarry" in p || "sand" in p || "ingot" in p || "cathode" in p -> return R.drawable.item_rock
            "windscreen" in p || "curtain wall" in p -> return R.drawable.item_window
            "steel coil" in p || "i-beam" in p || "sheet piling" in p || "scaffolding" in p || "flange" in p || "racking" in p || "stair" in p || "corrugation" in p || "roofing" in p -> return R.drawable.item_chains
            "pipe" in p || "valve" in p || "pump" in p || "fastener" in p || "hand-tool" in p || "hardware" in p || "hvac" in p -> return R.drawable.item_wrench
            "cnc" in p || "press" in p || "rolling stand" in p || "dynamometer" in p || "genset" in p || "compressed air" in p || "prepreg" in p -> return R.drawable.item_factory
        }

        // 6. Automotive Parts & Vehicles
        when {
            "motorsport" in p || "ro-ro" in p -> return R.drawable.item_racing_car
            "truck cab" in p || "chassis rail" in p -> return R.drawable.item_pickup_truck
            "tire" in p || "wheel" in p || "axle" in p || "door frame" in p || "body-in-white" in p || "bumper" in p || "mudguard" in p || "seat cushion" in p -> return R.drawable.item_automobile
            "gearbox" in p || "transmission" in p || "powertrain" in p || "crankshaft" in p || "turbocharger" in p || "ball-bearing" in p || "brake" in p || "exhaust" in p || "traction motor" in p || "ckd" in p || "knockdown" in p -> return R.drawable.item_gear
            "airbag" in p || "fire" in p -> return R.drawable.item_fire_ext
        }

        // 7. General Consumer, Retail, Fashion & Paper
        when {
            "furniture" in p || "flat-pack" in p || "flatpack" in p -> return R.drawable.item_couch
            "footwear" in p -> return R.drawable.item_shoe
            "garment" in p || "textile" in p || "apparel" in p -> return R.drawable.item_coat
            "cosmetic" in p || "fragrance" in p || "pet bottle" in p -> return R.drawable.item_lotion
            "watchmaking" in p -> return R.drawable.item_watch
            "currency" in p || "mint paper" in p -> return R.drawable.item_money
            "newsprint" in p -> return R.drawable.item_newspaper
            "paper" in p || "cardboard" in p || "tissue" in p || "kraft" in p || "bitumen" in p -> return R.drawable.item_paper_roll
            "grocery" in p || "retail" in p || "supermarket" in p || "household" in p || "home improvement" in p || "beverage" in p -> return R.drawable.item_shopping_bags
        }
    }

    // Fallback by Equipment & Cargo category
    return when {
        equipmentType == EquipmentType.LOWBOY || equipmentType == EquipmentType.SEA_HEAVY_RORO -> R.drawable.item_crane
        equipmentType == EquipmentType.TANKER && cargoType == CargoType.INDUSTRIAL -> R.drawable.item_oil_drum
        equipmentType == EquipmentType.TANKER && cargoType == CargoType.COLD_CHAIN -> R.drawable.item_milk
        equipmentType == EquipmentType.TANKER -> R.drawable.item_fuel_pump
        equipmentType == EquipmentType.FLATBED && cargoType == CargoType.GENERAL -> R.drawable.item_wood
        equipmentType == EquipmentType.FLATBED -> R.drawable.item_chains
        cargoType == CargoType.COLD_CHAIN -> R.drawable.item_syringe
        cargoType == CargoType.AUTO_PARTS -> R.drawable.item_gear
        cargoType == CargoType.ELECTRONICS -> R.drawable.item_desktop
        cargoType == CargoType.INDUSTRIAL -> R.drawable.item_factory
        cargoType == CargoType.AGRI_BULK -> R.drawable.item_grain
        else -> R.drawable.item_package
    }
}

/**
 * Clean floating real-world 3D object icon displaying the actual cargo item being hauled,
 * with an optional compact equipment tag underneath and zero card borders.
 */
@Composable
fun JobTypeIconBadge(
    equipmentType: EquipmentType,
    cargoType: CargoType,
    modifier: Modifier = Modifier,
    productName: String = "",
    iconSize: Dp = 36.dp,
    showLabel: Boolean = true,
    showCargoSubIcon: Boolean = true,
) {
    val accent = equipmentType.accent
    val itemDrawable = remember(productName, cargoType, equipmentType) {
        resolveLoadItemDrawable(productName, cargoType, equipmentType)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .size(iconSize + 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = itemDrawable),
                contentDescription = productName.ifBlank { cargoType.label },
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (showLabel) {
            Text(
                text = equipmentType.shortLabel,
                style = MonoSmall.copy(
                    color = accent,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
