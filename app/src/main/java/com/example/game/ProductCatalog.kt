package com.example.game

import com.example.game.CargoType.AGRI_BULK
import com.example.game.CargoType.AUTO_PARTS
import com.example.game.CargoType.COLD_CHAIN
import com.example.game.CargoType.ELECTRONICS
import com.example.game.CargoType.GENERAL
import com.example.game.CargoType.INDUSTRIAL
import com.example.game.EquipmentType.AIR_ENVIROTAINER
import com.example.game.EquipmentType.AIR_OUTSIZED
import com.example.game.EquipmentType.AIR_ULD
import com.example.game.EquipmentType.CURTAINSIDER
import com.example.game.EquipmentType.DOUBLE_TRAILER
import com.example.game.EquipmentType.DRY_VAN
import com.example.game.EquipmentType.FLATBED
import com.example.game.EquipmentType.INTERMODAL
import com.example.game.EquipmentType.LOWBOY
import com.example.game.EquipmentType.REEFER
import com.example.game.EquipmentType.SEA_CONTAINER
import com.example.game.EquipmentType.SEA_HEAVY_RORO
import com.example.game.EquipmentType.SEA_REEFER
import com.example.game.EquipmentType.TANKER

/**
 * Comprehensive European & international commodity catalog featuring 285+ authentic
 * freight products grouped across Trailer / Vessel / Air-Deck equipment types and CargoTypes.
 */
object ProductCatalog {

    private fun spec(
        prefix: String,
        cat: CargoType,
        eq: EquipmentType,
        tag: String,
        minT: Int,
        maxT: Int,
        mult: Double,
        names: List<String>,
    ): List<FreightProduct> = names.mapIndexed { idx, title ->
        FreightProduct(
            id = "${prefix}_${idx + 1}",
            name = title,
            category = cat,
            equipmentType = eq,
            handlingTag = tag,
            minTons = minT,
            maxTons = maxT,
            rateMultiplier = mult,
        )
    }

    val allProducts: List<FreightProduct> = buildList {
        // =====================================================================
        // 1. CURTAINSIDER (TAUTLINER) — 38 Products
        // =====================================================================
        addAll(
            spec(
                "cur_gen", GENERAL, CURTAINSIDER, "EUR-PAL", 14, 24, 1.00,
                listOf(
                    "IKEA Flat-Pack Furniture Pallets",
                    "Alpine Bottled Mineral Water Cases",
                    "Belgian Craft Beer Kegs (EUR-Pallet)",
                    "Corrugated Cardboard Packaging Reels",
                    "Ceramic Floor & Wall Tiles (Italy)",
                    "Commercial Tissue & Hygiene Paper",
                    "Pressed Hardwood Laminate Flooring",
                    "PET Bottle Preform Gaylords",
                    "Supermarket Dry Grocery Consolidation",
                    "Hardware Store Fastener Cartons",
                    "Baled Recycled Kraft Fiber",
                    "Home Appliance Retail Crates",
                ),
            ),
        )
        addAll(
            spec(
                "cur_auto", AUTO_PARTS, CURTAINSIDER, "STILLAGE", 14, 23, 1.06,
                listOf(
                    "All-Season Passenger Tire Stacks",
                    "OEM Windscreen Glass Racks",
                    "Exhaust Muffler & Catalytic Stillages",
                    "Interior Seat Cushion Assemblies",
                    "Stamped Alloy Wheel Pallets",
                    "Brake Rotor & Caliper Crates",
                    "EV Thermal Coolant Hose Kits",
                    "Commercial Truck Mudguard Bundles",
                    "Rubber Weatherseal Extrusion Coils",
                ),
            ),
        )
        addAll(
            spec(
                "cur_agri", AGRI_BULK, CURTAINSIDER, "BIG-BAG", 16, 25, 1.02,
                listOf(
                    "Artisanal Durum Wheat Pasta Cases",
                    "Roasted Coffee Bean Burlap Pallets",
                    "Brewery Pale Malt 1t Mega-Sacks",
                    "Spanish Canned Tomato & Bean Trays",
                    "Bagged Greenhouse Peat & Soil",
                    "Refined Sugar 25kg Pallet Stacks",
                    "Cold-Pressed Sunflower Oil Drums",
                    "Dry Pet Food Kibble Master Pallets",
                    "Canned Sparkling Beverage Trays",
                ),
            ),
        )
        addAll(
            spec(
                "cur_ind", INDUSTRIAL, CURTAINSIDER, "SIDE-LOAD", 16, 24, 1.08,
                listOf(
                    "Palletized Portland Cement Bags",
                    "Industrial Lubricant 208L Steel Drums",
                    "Rockwool Acoustic Insulation Batts",
                    "Solar Junction Box & Conduit Crates",
                    "Waterproofing Bitumen Membrane Rolls",
                    "Drywall Gypsum Board Packs",
                    "Warehouse Heavy-Duty Pallet Racking",
                    "Municipal Streetlight Fixture Crates",
                ),
            ),
        )

        // =====================================================================
        // 2. DRY BOX VAN — 35 Products
        // =====================================================================
        addAll(
            spec(
                "dry_elec", ELECTRONICS, DRY_VAN, "HIGH-VAL", 10, 20, 1.14,
                listOf(
                    "Enterprise Rack Server Cabinets",
                    "OLED Smart TV Display Pallets",
                    "German Precision Optical Lenses",
                    "5G Telecom Base Station Transceivers",
                    "Industrial PLC Automation Cabinets",
                    "EV Fast-Charger Power Electronics",
                    "Medical MRI Imaging Coil Consoles",
                    "Smart Grid Substation Relay Units",
                    "Laptop & Workstation Seal Cartons",
                    "Precision Robotics Servo Controllers",
                    "lithium-Ion UPS Backup Modules (ADR-9)",
                    "Microchip Cleanroom Wafer Handling Cases",
                ),
            ),
        )
        addAll(
            spec(
                "dry_gen", GENERAL, DRY_VAN, "SEALED", 12, 22, 1.04,
                listOf(
                    "Ambient OTC Pharmaceutical Blisters",
                    "Express E-Commerce Parcel Roll Cages",
                    "Luxury Footwear & Leather Goods",
                    "French Cosmetics & Fragrance Cartons",
                    "Fine Bordeaux & Rioja Vintage Cases",
                    "Hospital Sterile Surgical Consumables",
                    "High-Security Currency & Mint Paper",
                    "Precision Watchmaking Components",
                    "Specialty Printing Toner & Inks",
                    "Sealed Retail Fashion Hanging Garments",
                ),
            ),
        )
        addAll(
            spec(
                "dry_auto", AUTO_PARTS, DRY_VAN, "JIT-SEAL", 12, 21, 1.10,
                listOf(
                    "ECU & ADAS Radar Sensor Modules",
                    "LED Matrix Headlamp Assemblies",
                    "High-Voltage EV Wiring Harnesses",
                    "Dual-Clutch Transmission Gearboxes",
                    "Dashboard Infotainment Glass Cockpits",
                    "Airbag Inflator & Safety Kits (ADR-9)",
                    "Turbocharger Precision Rotors",
                    "Hybrid Traction Inverter Units",
                ),
            ),
        )
        addAll(
            spec(
                "dry_cold", COLD_CHAIN, DRY_VAN, "15-25°C", 10, 18, 1.08,
                listOf(
                    "Controlled-Ambient IV Saline Packs",
                    "Sterile Dialysis Filter Cartridges",
                    "Diagnostic PCR Reagent Kits",
                    "Hospital Dental Implant Trays",
                    "Optical Contact Lens Solutions",
                ),
            ),
        )

        // =====================================================================
        // 3. REFRIGERATED (REEFER) — 36 Products
        // =====================================================================
        addAll(
            spec(
                "rf_cold", COLD_CHAIN, REEFER, "-20°C BIO", 10, 21, 1.20,
                listOf(
                    "mRNA Biologic Vaccine Vials (-20°C)",
                    "Monoclonal Antibody Cold Packs (+4°C)",
                    "Cryo-Preserved Blood Plasma Units (-30°C)",
                    "Pre-Filled Insulin Injection Pens (+4°C)",
                    "Cell Therapy Cryo Dewar Shippers",
                    "Recombinant Factor VIII Vials (+2°C)",
                    "Veterinary Cold-Chain Vaccines (+5°C)",
                    "Oncology Infusion Cold Kits (+3°C)",
                    "Clinical Trial Bio-Sample Containers",
                    "Lyophilized Peptide Bio-Batches (-18°C)",
                ),
            ),
        )
        addAll(
            spec(
                "rf_agri_fresh", AGRI_BULK, REEFER, "+2°C FRESH", 14, 23, 1.10,
                listOf(
                    "Norwegian Atlantic Salmon Fillets (0°C)",
                    "Dutch Cut Tulips & Lilies (+4°C)",
                    "French Artisanal Aged Cheeses (+6°C)",
                    "Spanish Strawberries & Raspberries (+2°C)",
                    "Danish Chilled Pork Loins (+1°C)",
                    "Scottish Langoustines on Flake Ice (0°C)",
                    "Greek Strained Yogurt Tubs (+4°C)",
                    "Italian Fresh Mozzarella & Burrata (+4°C)",
                    "Irish Grass-Fed Chilled Beef Cuts (+1°C)",
                    "Belgian Craft Praline Chocolates (+14°C)",
                    "Dutch Greenhouse Vine Tomatoes (+10°C)",
                    "Fresh Wild Atlantic Cod Loins (0°C)",
                ),
            ),
        )
        addAll(
            spec(
                "rf_agri_froz", AGRI_BULK, REEFER, "-22°C FRZ", 15, 24, 1.08,
                listOf(
                    "Italian Gelato & Sorbet Tubs (-22°C)",
                    "French Frozen Croissant Dough (-18°C)",
                    "Baltic Frozen Herring & Sprats (-20°C)",
                    "Belgian Par-Fried Potato Fries (-18°C)",
                    "Nordic Frozen Wild Blueberries (-20°C)",
                    "Frozen Poultry Breast Filets (-18°C)",
                    "Deep-Frozen Artisan Pizza Crusts (-18°C)",
                    "Frozen Black Tiger Shrimp Cartons (-20°C)",
                ),
            ),
        )
        addAll(
            spec(
                "rf_elec", ELECTRONICS, REEFER, "+18°C DRY", 10, 18, 1.15,
                listOf(
                    "Photoresist EUV Lithography Resins (+5°C)",
                    "Aerospace Carbon Prepreg Rolls (-18°C)",
                    "Thermal-Sensitive Battery Electrolytes (+12°C)",
                    "Optical Fiber Drawing Preforms (+18°C)",
                    "Precision Adhesive Epoxies (-15°C)",
                    "Laser Diode Cryo Modules (+8°C)",
                ),
            ),
        )

        // =====================================================================
        // 4. FLATBED / OPEN DECK — 32 Products
        // =====================================================================
        addAll(
            spec(
                "flt_ind", INDUSTRIAL, FLATBED, "CHAIN-TIE", 18, 28, 1.12,
                listOf(
                    "Hot-Rolled Structural Steel Coils",
                    "HEB Galvanized Steel I-Beams",
                    "Precast Concrete Bridge Culverts",
                    "Ductile Iron Municipal Water Pipes",
                    "Wind Tower Flange & Anchor Rings",
                    "Industrial High-Voltage Cable Reels",
                    "Modular Steel Scaffolding Bundles",
                    "Welded Steel Sheet Piling Sections",
                    "Heavy Quarry Granite Kerb Blocks",
                    "Aluminum Extrusion Foundry Ingots",
                    "Solar Ground-Mount Steel Racking",
                    "Fabricated Refinery Pipe Spools",
                ),
            ),
        )
        addAll(
            spec(
                "flt_gen", GENERAL, FLATBED, "STRAPPED", 16, 26, 1.04,
                listOf(
                    "Scandinavian Glulam Timber Beams",
                    "Cross-Laminated Timber (CLT) Panels",
                    "Prefabricated Roof Truss Kits",
                    "Kiln-Dried Spruce Lumber Bundles",
                    "Pressure-Treated Utility Poles",
                    "Modular Timber Guardrail Posts",
                    "Crated Architectural Curtain Wall Frames",
                    "Commercial HVAC Rooftop Chiller Skids",
                    "Sheet Metal Roofing Corrugations",
                    "Pre-Assembled Fire Escape Stair Flights",
                ),
            ),
        )
        addAll(
            spec(
                "flt_auto", AUTO_PARTS, FLATBED, "RACKED", 16, 25, 1.10,
                listOf(
                    "Heavy Truck Ladder Chassis Rails",
                    "Forged Locomotive Wheelsets",
                    "Commercial Trailer Axle Assemblies",
                    "Tractor Roll-Over Protection Frames",
                    "Steel Stamping Press Die Plates",
                    "Cast Iron Marine Engine Blocks",
                    "Containerized Diesel Genset Skids",
                    "Railway Turnout & Switch Blades",
                    "Forklift Counterweight Castings",
                    "Excavator Bucket & Boom Weldments",
                ),
            ),
        )

        // =====================================================================
        // 5. HEAVY LOWBOY / LOW-LOADER — 28 Products
        // =====================================================================
        addAll(
            spec(
                "low_ind", INDUSTRIAL, LOWBOY, "OVERSIZE", 24, 44, 1.24,
                listOf(
                    "34t Tracked Hydraulic Excavator",
                    "4MW Offshore Wind Turbine Nacelle",
                    "5-Axis Aerospace CNC Machining Center",
                    "220kV Grid Power Transformer (42t)",
                    "Hard-Rock Tunnel Boring Cutterhead",
                    "38t Articulated Quarry Dump Truck",
                    "45t Port Reach-Stacker Chassis",
                    "High-Tonnage Injection Molding Press",
                    "Mobile Jaw Quarry Crushing Plant",
                    "40t Crawler Tower Crane Base",
                    "V16 Marine Propulsion Engine (36t)",
                    "Hydroelectric Francis Runner Turbine",
                    "Heavy Steel Mill Rolling Stand",
                    "Tracked Asphalt Road Paver",
                    "44t Electric Sub-Station Switchgear",
                    "Harbor Straddle Carrier Frame",
                ),
            ),
        )
        addAll(
            spec(
                "low_agri", AGRI_BULK, LOWBOY, "WIDE-LOAD", 22, 36, 1.15,
                listOf(
                    "Self-Propelled Combine Harvester",
                    "Sugar Beet 6-Row Harvester Rig",
                    "Articulated 620HP Tracked Tractor",
                    "Industrial Forestry Forwarder",
                    "Self-Propelled Forage Harvester",
                    "High-Capacity Grain Silo Auger Rig",
                ),
            ),
        )
        addAll(
            spec(
                "low_auto", AUTO_PARTS, LOWBOY, "HEAVY-JIT", 22, 38, 1.18,
                listOf(
                    "Automotive 2,000t Hydroforming Press",
                    "Paint-Shop Robotic Dip-Tank Module",
                    "Battery Gigafactory Electrode Coater",
                    "EV Cast Megapress Platen Assembly",
                    "Wind-Tunnel Chassis Dynamometer",
                    "Railway Bogie Grinding Machine",
                ),
            ),
        )

        // =====================================================================
        // 6. DOUBLE TRAILER (ECOCOMBI 25.25M) — 26 Products
        // =====================================================================
        addAll(
            spec(
                "dbl_auto", AUTO_PARTS, DOUBLE_TRAILER, "25.25M", 26, 38, 1.16,
                listOf(
                    "JIT Stamped Car Body-in-White Panels",
                    "Double-Stack Automotive Door Frames",
                    "OEM Truck Cab Assembly Shells",
                    "B-Double Commercial Tire Distribution",
                    "EV Skateboard Battery Pack Enclosures",
                    "Automated Seat Frame Linehaul Sets",
                    "High-Volume Powertrain Crated Engines",
                    "Bumper Fascia Injection Molded Racks",
                ),
            ),
        )
        addAll(
            spec(
                "dbl_gen", GENERAL, DOUBLE_TRAILER, "ECOCOMBI", 25, 36, 1.12,
                listOf(
                    "Dual-Trailer Supermarket Cage Linehaul",
                    "Nordic Newsprint & Kraft Jumbo Rolls",
                    "Mega-Hub Parcel Hub-to-Hub Shuttle",
                    "High-Volume Canned Beverage Linehaul",
                    "IKEA Mega-Distribution Flatpack Double",
                    "25m Paper & Pulp Bale Linehaul",
                    "Bulk PET Bottle Blow-Molded Pallets",
                    "Wholesale Home Improvement Mix Load",
                    "Continental Retail DC Replenishment",
                ),
            ),
        )
        addAll(
            spec(
                "dbl_agri", AGRI_BULK, DOUBLE_TRAILER, "HIGH-VOL", 26, 38, 1.10,
                listOf(
                    "B-Double Bagged Seed & Grain Sacks",
                    "Bulk Bottled Olive Oil & Vinegar Cases",
                    "Cereal & Oat Mega-Pallet Consolidation",
                    "Baled Straw & Animal Feed Pellets",
                    "European Sugar Beet Pulp Briquettes",
                    "Wholesale Pasta & Dry Rice Linehaul",
                    "Multi-Deck Wooden Crated Apples (+6°C)",
                    "Bulk Compost & Horticultural Pallets",
                    "Commercial Brewery Can-Pack Double",
                ),
            ),
        )

        // =====================================================================
        // 7. INTERMODAL ISO CHASSIS — 28 Products
        // =====================================================================
        addAll(
            spec(
                "iso_gen", GENERAL, INTERMODAL, "ISO 40ft", 18, 28, 1.10,
                listOf(
                    "40ft HC Port Import Textile Container",
                    "45ft Pallet-Wide Rail-Road Swap Body",
                    "40ft Household Goods Export Box",
                    "20ft Hardware & Hand-Tool Container",
                    "40ft Furniture & Lighting Import Box",
                    "20ft Industrial Valve & Fitting Box",
                    "40ft E-Commerce Fulfillment Swap Body",
                    "20ft Specialty Paper Roll Container",
                ),
            ),
        )
        addAll(
            spec(
                "iso_elec", ELECTRONICS, INTERMODAL, "SEAL-40ft", 14, 24, 1.16,
                listOf(
                    "40ft HC Consumer Electronics Import",
                    "40ft Solar PV Panels & Inverters",
                    "20ft Server Hardware Transit Box",
                    "40ft EV Lithium Battery Cell Container",
                    "40ft Smart Home Appliance Import Box",
                    "20ft Precision CNC Instrumentation",
                    "40ft Medical Device Consolidation Box",
                ),
            ),
        )
        addAll(
            spec(
                "iso_auto", AUTO_PARTS, INTERMODAL, "CKD-BOX", 18, 27, 1.14,
                listOf(
                    "40ft Automotive CKD Assembly Kits",
                    "20ft Forged Crankshaft Export Box",
                    "40ft EV Traction Motor Container",
                    "20ft High-Tensile Fastener Export",
                    "40ft Port-to-Plant Bumper & Trim Box",
                    "40ft Gearbox Housing Intermodal Box",
                    "20ft Precision Ball-Bearing Container",
                ),
            ),
        )
        addAll(
            spec(
                "iso_ind", INDUSTRIAL, INTERMODAL, "ISO 20ft", 20, 29, 1.12,
                listOf(
                    "20ft Copper Cathode Export Container",
                    "20ft Ferro-Alloy & Nickel Ingot Box",
                    "40ft Prefabricated Switchroom Box",
                    "20ft Hydraulic Pump Export Container",
                    "40ft Wind Blade Root Hardware Box",
                    "20ft Compressed Air Receiver Container",
                ),
            ),
        )

        // =====================================================================
        // 8. BULK & LIQUID TANKER / SILO — 26 Products
        // =====================================================================
        addAll(
            spec(
                "tnk_agri", AGRI_BULK, TANKER, "FOOD-GRADE", 20, 28, 1.14,
                listOf(
                    "Extra Virgin Olive Oil Stainless Tank",
                    "Raw Dairy Farm-to-Creamery Milk Tank",
                    "Bulk Rioja & Languedoc Table Wine",
                    "Liquid Glucose & Fructose Food Syrup",
                    "Food-Grade Milling Wheat Flour Silo",
                    "Edible Rapeseed & Canola Oil Tank",
                    "Concentrated Apple & Citrus Juice Tank",
                    "Refined Liquid Sugar Tanker",
                    "Malting Barley Pneumatic Grain Silo",
                    "Brewery Liquid Yeast & Wort Tanker",
                ),
            ),
        )
        addAll(
            spec(
                "tnk_ind", INDUSTRIAL, TANKER, "ADR / SILO", 20, 29, 1.22,
                listOf(
                    "Bulk Portland Cement Pneumatic Silo",
                    "AdBlue / DEF Urea Solution Tanker",
                    "Polymer HDPE Plastic Pellets Silo",
                    "Industrial Bio-Ethanol Tanker (ADR-3)",
                    "Liquid Nitrogen Cryogenic Tank (ADR-2)",
                    "Sodium Hydroxide Industrial Caustic",
                    "Calcium Carbonate Slurry Tanker",
                    "Synthetic Hydraulic Base Oil Tanker",
                    "Refinery Polyol Polyurethane Tanker",
                    "Silica Glass-Making Sand Silo",
                ),
            ),
        )
        addAll(
            spec(
                "tnk_cold", COLD_CHAIN, TANKER, "THERM-TANK", 18, 25, 1.26,
                listOf(
                    "Insulated Liquid Chocolate Tank (+45°C)",
                    "Pharma-Grade USP Purified Water Tank",
                    "Cryo Liquid Argon Medical Gas Tank",
                    "Chilled Liquid Egg Pasteurized Tank (+3°C)",
                    "Liquid Omega-3 Fish Oil Tanker (+8°C)",
                    "Sterile Fermentation Broth Tank (+4°C)",
                ),
            ),
        )

        // =====================================================================
        // 9. MARITIME VESSEL CARGOES — 30 Products
        // =====================================================================
        addAll(
            spec(
                "sea_cnt_gen", GENERAL, SEA_CONTAINER, "TEU STACK", 240, 620, 1.04,
                listOf(
                    "320× 40ft Retail Consumer Goods Stack",
                    "280× 40ft European Furniture Exports",
                    "410× 20ft Ceramic & Stone Port Lots",
                    "260× 40ft Bottled Beverage Maritime Lot",
                    "350× 40ft Textile & Apparel Containers",
                    "300× 20ft Paper & Pulp Export TEUs",
                ),
            ),
        )
        addAll(
            spec(
                "sea_cnt_auto", AUTO_PARTS, SEA_CONTAINER, "CKD-TEU", 240, 580, 1.12,
                listOf(
                    "240× 40ft Knockdown Auto Assembly TEUs",
                    "310× 20ft Powertrain & Gearbox Port Lot",
                    "220× 40ft EV Battery Pack Container Lot",
                    "290× 20ft Commercial Tire Maritime Lot",
                ),
            ),
        )
        addAll(
            spec(
                "sea_cnt_elec", ELECTRONICS, SEA_CONTAINER, "HIGH-VAL", 200, 480, 1.18,
                listOf(
                    "210× 40ft Consumer Tech Container Block",
                    "260× 40ft Solar PV Inverter Export Lot",
                    "180× 40ft Industrial Robotics Port Lot",
                    "240× 20ft Telecom Switchgear TEUs",
                ),
            ),
        )
        addAll(
            spec(
                "sea_rf_cold", COLD_CHAIN, SEA_REEFER, "REEFER-TEU", 210, 500, 1.24,
                listOf(
                    "180× 40ft Powered Biopharma Reefer Pods",
                    "220× 40ft Cryo Plasma Maritime Reefers",
                    "195× 40ft Controlled-Temp Diagnostic Lots",
                    "240× 40ft Chilled Reagent Port Containers",
                ),
            ),
        )
        addAll(
            spec(
                "sea_rf_agri", AGRI_BULK, SEA_REEFER, "CA-REEFER", 250, 580, 1.12,
                listOf(
                    "280× 40ft North Sea Frozen Whitefish Lot",
                    "310× 40ft Iberian Citrus & Olive Reefers",
                    "260× 40ft Nordic Salmon Maritime Reefers",
                    "290× 40ft Frozen Poultry & Dairy TEUs",
                    "320× 40ft Controlled-Atmosphere Produce",
                ),
            ),
        )
        addAll(
            spec(
                "sea_roro", INDUSTRIAL, SEA_HEAVY_RORO, "PROJECT-RO", 320, 780, 1.28,
                listOf(
                    "Offshore Wind Turbine Monopiles Charter",
                    "1,100t Rolled Hot-Strip Steel Coil Hold",
                    "Heavy Tunnel-Boring & Dredger Project Deck",
                    "Passenger & Commercial Vehicle Ro-Ro Deck",
                    "Railroad Locomotives & Tramway Roll-On",
                    "Refinery Pressure Vessels & Crane Booms",
                    "Maritime Gas Turbine & Transformer Charter",
                ),
            ),
        )

        // =====================================================================
        // 10. AIR CARGO DECKS — 18 Products
        // =====================================================================
        addAll(
            spec(
                "air_uld_e", ELECTRONICS, AIR_ULD, "AKE/PMC", 22, 54, 1.10,
                listOf(
                    "EUV Wafer Fab Optics & Chip Wafers",
                    "5G Core Router Emergency Replenishment",
                    "Overnight Express Courier AKE Containers",
                    "Aerospace Avionics Flight-Computer Lot",
                    "OLED Flagship Smartphone Launch Batch",
                    "JIT Automotive ECU Air Charter",
                ),
            ),
        )
        addAll(
            spec(
                "air_env", COLD_CHAIN, AIR_ENVIROTAINER, "CRYO-POD", 20, 48, 1.24,
                listOf(
                    "Active-Thermal mRNA Biologics Air Pods",
                    "Cryo-Preserved Cell Therapy Air Lot",
                    "Urgent Organ-Preservation Biotech Kit",
                    "High-Value Insulin Cold Air Shipment",
                    "Fresh Scottish Langoustine Express Pods",
                    "Dutch Rare Botanical Air Freight",
                ),
            ),
        )
        addAll(
            spec(
                "air_out", INDUSTRIAL, AIR_OUTSIZED, "NOSE-DECK", 30, 88, 1.32,
                listOf(
                    "Widebody Turbofan Jet Engine Module",
                    "Lithography Laser Source Assembly",
                    "Offshore Platform Valve Tree Emergency Air",
                    "High-Voltage Substation Breaker Skid",
                    "Motorsport Prototype Garages & Chassis",
                    "Precision Satellite Bus Structural Frame",
                ),
            ),
        )
    }

    val byEquipment: Map<EquipmentType, List<FreightProduct>> = allProducts.groupBy { it.equipmentType }
    val byCategory: Map<CargoType, List<FreightProduct>> = allProducts.groupBy { it.category }

    fun pickProduct(
        mode: TransportMode,
        allowedCategories: List<CargoType>,
        preferredEquipment: EquipmentType? = null,
    ): FreightProduct {
        val catSet = allowedCategories.toSet().ifEmpty { CargoType.entries.toSet() }

        // 1. Try matching preferred equipment + hub-allowed categories
        if (preferredEquipment != null && preferredEquipment.mode == mode) {
            val exact = byEquipment[preferredEquipment].orEmpty().filter { it.category in catSet }
            if (exact.isNotEmpty()) return exact.random()
        }

        // 2. Pick from all products for this transport mode whose category is allowed at BOTH terminals
        val modePool = allProducts.filter { it.equipmentType.mode == mode && it.category in catSet }
        if (modePool.isNotEmpty()) return modePool.random()

        // 3. Fallback to any product for the transport mode
        return allProducts.firstOrNull { it.equipmentType.mode == mode } ?: allProducts.first()
    }
}
