package com.example.game

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Realistic personality & operational traits that directly govern vehicle physics,
 * fuel burn, HOS fatigue, DOT inspection safety, and freight payouts.
 */
enum class DriverTrait(
    val title: String,
    val badge: String,
    val impactSummary: String,
    val accent: Color,
    val speedMult: Double = 1.0,
    val fuelMult: Double = 1.0,
    val fatigueMult: Double = 1.0,
    val wearMult: Double = 1.0,
    val nightFatigueMult: Double = 1.0,
    val nightSpeedMult: Double = 1.0,
    val stormSpeedRetention: Double = 1.0,
    val weatherWearMult: Double = 1.0,
    val payoutMult: Double = 1.0,
    val reeferPayoutMult: Double = 1.0,
    val dotBonus: Int = 0,
    val salaryMult: Double = 1.0,
    val xpMult: Double = 1.0,
) {
    ECO_HYPERMILER(
        title = "Eco Hypermiler",
        badge = "ECO -12%",
        impactSummary = "-12% Fuel/kWh Burn • -6% Drivetrain Wear",
        accent = SignalEmerald,
        fuelMult = 0.88,
        wearMult = 0.94,
    ),
    NIGHT_OWL(
        title = "Night Corridor Pro",
        badge = "NIGHT PRO",
        impactSummary = "-32% Night Fatigue • +4% Night Speed (22:00–05:00)",
        accent = Color(0xFFA78BFA),
        nightFatigueMult = 0.68,
        nightSpeedMult = 1.04,
    ),
    ALPINE_MASTER(
        title = "Storm & Alpine Veteran",
        badge = "ALL-WX",
        impactSummary = "+16% Storm Speed Retention • -22% Weather Wear",
        accent = MaritimeCyan,
        stormSpeedRetention = 1.16,
        weatherWearMult = 0.78,
    ),
    IRON_STAMINA(
        title = "Iron Endurance",
        badge = "HOS -22%",
        impactSummary = "-22% HOS Driver Fatigue Across All Shifts",
        accent = Color(0xFF38BDF8),
        fatigueMult = 0.78,
    ),
    EXPRESS_SPRINTER(
        title = "Express Sprinter",
        badge = "PACE +7%",
        impactSummary = "+7% Cruise Speed • +6% Payout • +8% Fuel Burn",
        accent = HighwayAmber,
        speedMult = 1.07,
        fuelMult = 1.08,
        wearMult = 1.06,
        payoutMult = 1.06,
    ),
    SAFETY_AUDITOR(
        title = "Zero-Defect Inspector",
        badge = "DOT +15",
        impactSummary = "+15 DOT Inspection Score • -7% Component Wear",
        accent = Color(0xFF4ADE80),
        wearMult = 0.93,
        dotBonus = 15,
    ),
    COLD_CHAIN_ACE(
        title = "Cold-Chain Specialist",
        badge = "ATP +12%",
        impactSummary = "+12% Payout on Reefer, Pharma & Liquid Tankers",
        accent = Color(0xFF67E8F9),
        reeferPayoutMult = 1.12,
    ),
    ROOKIE_HOTSHOT(
        title = "Hungry Rookie",
        badge = "-25% PAY",
        impactSummary = "-25% Daily Wage • +20% Skill XP Gain • +10% Fatigue",
        accent = CriticalCoral,
        fatigueMult = 1.10,
        salaryMult = 0.75,
        xpMult = 1.20,
    ),
}

enum class DriverSkillType(
    val title: String,
    val shortLabel: String,
    val perLevelEffect: String,
    val accent: Color,
) {
    ECO_DRIVING("Eco-Driving", "ECO", "-3.5% Fuel Burn / Lv", SignalEmerald),
    ENDURANCE("Long-Haul HOS", "HOS", "-6% Fatigue Rate / Lv", MaritimeCyan),
    SAFETY_CARE("Chassis & DOT", "SAFETY", "-5% Wear & +4 DOT / Lv", Color(0xFF4ADE80)),
    LOGISTICS_PACE("Express Pace", "PACE", "+2.5% Speed & Payout / Lv", HighwayAmber),
}

enum class DriverPermit(
    val code: String,
    val title: String,
    val examFee: Double,
    val benefitSummary: String,
    val accent: Color,
) {
    CLASS_CE("CE", "Commercial Rig", 0.0, "Standard highway tractor & dry freight", Color(0xFF94A3B8)),
    ADR_HAZMAT("ADR", "HazMat Tanker", 2_800.0, "+10% Tanker/Fuel payout & DOT HazMat pass", HighwayAmber),
    HEAVY_OSW("OSW", "Heavy Oversize", 3_200.0, "+10% Flatbed/Lowboy payout & -10% axle wear", CriticalCoral),
    ATP_REEFER("ATP", "Cold-Chain ATP", 2_400.0, "+10% Reefer & Pharma payout bonus", MaritimeCyan),
    INTL_TIR("TIR", "Int'l TIR Passport", 2_600.0, "+6% Cross-border delivery payout", SignalEmerald),
}

@Immutable
data class DriverProfile(
    val id: String,
    val name: String,
    val nationalityCode: String,
    val age: Int = 34,
    val yearsExperience: Int = 5,
    val portraitSeed: Int = 0,
    val assignedUnitId: String? = null,
    val traits: List<DriverTrait> = listOf(DriverTrait.IRON_STAMINA),
    val permits: Set<DriverPermit> = setOf(DriverPermit.CLASS_CE),
    val ecoDrivingLv: Int = 1,
    val enduranceLv: Int = 1,
    val safetyCareLv: Int = 1,
    val logisticsPaceLv: Int = 1,
    val dailySalary: Double = 240.0,
    val xp: Int = 0,
    val tripsCompleted: Int = 0,
    val kmDriven: Double = 0.0,
    val fatiguePct: Double = 8.0,
) {
    val level: Int get() = 1 + (xp / 250)
    val levelProgress: Float get() = (xp % 250) / 250f
    val rating: Double
        get() = (3.9 + ((ecoDrivingLv + enduranceLv + safetyCareLv + logisticsPaceLv - 4) * 0.065) +
            (tripsCompleted * 0.015).coerceAtMost(0.35)).coerceIn(3.5, 5.0)
    val effectiveDailySalary: Double
        get() {
            val traitMult = traits.fold(1.0) { acc, t -> acc * t.salaryMult }
            val skillAdd = (ecoDrivingLv + enduranceLv + safetyCareLv + logisticsPaceLv - 4) * 14.0
            return ((dailySalary + skillAdd) * traitMult).roundToInt().toDouble()
        }

    fun skillLevel(skill: DriverSkillType): Int = when (skill) {
        DriverSkillType.ECO_DRIVING -> ecoDrivingLv
        DriverSkillType.ENDURANCE -> enduranceLv
        DriverSkillType.SAFETY_CARE -> safetyCareLv
        DriverSkillType.LOGISTICS_PACE -> logisticsPaceLv
    }

    fun withSkillUpgraded(skill: DriverSkillType): DriverProfile = when (skill) {
        DriverSkillType.ECO_DRIVING -> copy(ecoDrivingLv = (ecoDrivingLv + 1).coerceAtMost(5))
        DriverSkillType.ENDURANCE -> copy(enduranceLv = (enduranceLv + 1).coerceAtMost(5))
        DriverSkillType.SAFETY_CARE -> copy(safetyCareLv = (safetyCareLv + 1).coerceAtMost(5))
        DriverSkillType.LOGISTICS_PACE -> copy(logisticsPaceLv = (logisticsPaceLv + 1).coerceAtMost(5))
    }
}

@Immutable
data class DriverCandidate(
    val id: String,
    val name: String,
    val nationalityCode: String,
    val age: Int,
    val yearsExperience: Int,
    val portraitSeed: Int,
    val traits: List<DriverTrait>,
    val permits: Set<DriverPermit>,
    val ecoDrivingLv: Int,
    val enduranceLv: Int,
    val safetyCareLv: Int,
    val logisticsPaceLv: Int,
    val hireCost: Double,
    val dailySalary: Double,
    val tierLabel: String,
) {
    fun toProfile(assignedUnitId: String? = null): DriverProfile = DriverProfile(
        id = id,
        name = name,
        nationalityCode = nationalityCode,
        age = age,
        yearsExperience = yearsExperience,
        portraitSeed = portraitSeed,
        assignedUnitId = assignedUnitId,
        traits = traits,
        permits = permits,
        ecoDrivingLv = ecoDrivingLv,
        enduranceLv = enduranceLv,
        safetyCareLv = safetyCareLv,
        logisticsPaceLv = logisticsPaceLv,
        dailySalary = dailySalary,
    )
}

object DriverSystem {

    const val MAX_SKILL_LEVEL = 5
    const val AGENCY_REFRESH_COST = 800.0
    const val SIMULATOR_CAMP_COST = 1_650.0

    fun trainingCost(currentLevel: Int): Double = when (currentLevel) {
        1 -> 2_200.0
        2 -> 4_500.0
        3 -> 8_500.0
        4 -> 14_500.0
        else -> 0.0
    }

    fun speedMultiplier(driver: DriverProfile?, hourOfDay: Double, inStorm: Boolean): Double {
        if (driver == null) return 1.0
        val skillBoost = 1.0 + (driver.logisticsPaceLv - 1) * 0.025
        val isNight = hourOfDay >= 22.0 || hourOfDay < 5.0
        var mult = skillBoost
        driver.traits.forEach { t ->
            mult *= t.speedMult
            if (isNight) mult *= t.nightSpeedMult
            if (inStorm) mult *= t.stormSpeedRetention
        }
        return mult.coerceIn(0.85, 1.32)
    }

    fun fuelBurnMultiplier(driver: DriverProfile?): Double {
        if (driver == null) return 1.0
        val skillMult = (1.0 - (driver.ecoDrivingLv - 1) * 0.035).coerceAtLeast(0.75)
        val traitMult = driver.traits.fold(1.0) { acc, t -> acc * t.fuelMult }
        return (skillMult * traitMult).coerceIn(0.68, 1.25)
    }

    fun fatigueMultiplier(driver: DriverProfile?, hourOfDay: Double): Double {
        if (driver == null) return 1.0
        val skillMult = (1.0 - (driver.enduranceLv - 1) * 0.06).coerceAtLeast(0.68)
        val isNight = hourOfDay >= 22.0 || hourOfDay < 5.0
        var traitMult = 1.0
        driver.traits.forEach { t ->
            traitMult *= t.fatigueMult
            if (isNight) traitMult *= t.nightFatigueMult
        }
        return (skillMult * traitMult).coerceIn(0.50, 1.30)
    }

    fun wearMultiplier(
        driver: DriverProfile?,
        inStorm: Boolean,
        equipmentType: EquipmentType? = null,
    ): Double {
        if (driver == null) return 1.0
        val skillMult = (1.0 - (driver.safetyCareLv - 1) * 0.05).coerceAtLeast(0.72)
        var traitMult = 1.0
        driver.traits.forEach { t ->
            traitMult *= t.wearMult
            if (inStorm) traitMult *= t.weatherWearMult
        }
        val heavyBonus = if ((equipmentType == EquipmentType.FLATBED || equipmentType == EquipmentType.LOWBOY) &&
            DriverPermit.HEAVY_OSW in driver.permits
        ) 0.90 else 1.0
        return (skillMult * traitMult * heavyBonus).coerceIn(0.58, 1.25)
    }

    fun dotComplianceBonus(driver: DriverProfile?, equipmentType: EquipmentType? = null): Int {
        if (driver == null) return 0
        var bonus = (driver.safetyCareLv - 1) * 4
        driver.traits.forEach { bonus += it.dotBonus }
        if (equipmentType == EquipmentType.TANKER && DriverPermit.ADR_HAZMAT in driver.permits) bonus += 6
        if (equipmentType == EquipmentType.REEFER && DriverPermit.ATP_REEFER in driver.permits) bonus += 6
        return bonus.coerceIn(0, 35)
    }

    fun payoutMultiplier(driver: DriverProfile?, asg: ActiveAssignment): Double {
        if (driver == null) return 1.0
        var mult = 1.0 + (driver.logisticsPaceLv - 1) * 0.025
        val isColdOrLiquid = asg.equipmentType == EquipmentType.REEFER ||
            asg.equipmentType == EquipmentType.SEA_REEFER ||
            asg.equipmentType == EquipmentType.AIR_ENVIROTAINER ||
            asg.equipmentType == EquipmentType.TANKER ||
            asg.cargo == CargoType.COLD_CHAIN ||
            asg.cargo == CargoType.AGRI_BULK
        driver.traits.forEach { t ->
            mult *= t.payoutMult
            if (isColdOrLiquid) mult *= t.reeferPayoutMult
        }
        if (asg.equipmentType == EquipmentType.TANKER && DriverPermit.ADR_HAZMAT in driver.permits) mult *= 1.10
        if ((asg.equipmentType == EquipmentType.FLATBED || asg.equipmentType == EquipmentType.LOWBOY) &&
            DriverPermit.HEAVY_OSW in driver.permits
        ) mult *= 1.10
        if (asg.equipmentType == EquipmentType.REEFER && DriverPermit.ATP_REEFER in driver.permits) mult *= 1.10
        val originHub = WorldCatalog.hubsByCode[asg.originCode]
        val destHub = WorldCatalog.hubsByCode[asg.destCode]
        if (originHub != null && destHub != null && originHub.country != destHub.country &&
            DriverPermit.INTL_TIR in driver.permits
        ) {
            mult *= 1.06
        }
        return mult.coerceIn(1.0, 1.48)
    }

    fun xpEarnedMultiplier(driver: DriverProfile?): Double =
        driver?.traits?.fold(1.0) { acc, t -> acc * t.xpMult } ?: 1.0

    private val nationalityPool = listOf("SE", "DE", "NL", "FR", "US", "CA", "JP", "PL", "GB", "ES", "NO", "KR")
    private val recruitNames = listOf(
        "E. Lindholm", "M. Van Dijk", "J. Vance", "K. Takahashi", "S. Weber",
        "L. Moreau", "D. Nowak", "A. Osei", "R. Delgado", "N. Sorensen",
        "C. Gallagher", "H. Park", "T. Rossi", "F. Almeida", "V. Petrov",
        "P. Lindstrom", "G. Kovacs", "B. Dubois", "I. Larsen", "Y. Sato",
    )

    fun createStarterDriver(unit: FleetUnit, seed: Int = 1): DriverProfile {
        val nat = nationalityPool[abs(unit.driverName.hashCode() + seed) % nationalityPool.size]
        val traits = when (seed % 4) {
            0 -> listOf(DriverTrait.ECO_HYPERMILER)
            1 -> listOf(DriverTrait.IRON_STAMINA)
            2 -> listOf(DriverTrait.ALPINE_MASTER)
            else -> listOf(DriverTrait.SAFETY_AUDITOR)
        }
        return DriverProfile(
            id = "drv_${unit.id}",
            name = unit.driverName,
            nationalityCode = nat,
            age = 31 + (abs(seed * 7) % 14),
            yearsExperience = 4 + (abs(seed) % 9),
            portraitSeed = abs(unit.driverName.hashCode()),
            assignedUnitId = unit.id,
            traits = traits,
            permits = setOf(DriverPermit.CLASS_CE),
            ecoDrivingLv = 1,
            enduranceLv = 1,
            safetyCareLv = 1,
            logisticsPaceLv = 1,
            dailySalary = 220.0,
            xp = unit.deliveriesCompleted * 35,
            tripsCompleted = unit.deliveriesCompleted,
            kmDriven = unit.odometerKm,
            fatiguePct = unit.driverFatiguePct,
        )
    }

    fun generateHirePool(seed: Int, day: Int): List<DriverCandidate> {
        val allTraits = DriverTrait.entries
        return List(6) { idx ->
            val h = abs(seed * 31 + day * 17 + idx * 97)
            val name = recruitNames[h % recruitNames.size]
            val nat = nationalityPool[(h / 3) % nationalityPool.size]
            val tier = idx % 3 // 0 Rookie, 1 Regional Pro, 2 Elite Veteran
            when (tier) {
                0 -> {
                    val tr = if (idx == 0) listOf(DriverTrait.ROOKIE_HOTSHOT) else listOf(DriverTrait.ROOKIE_HOTSHOT, allTraits[(h + 2) % allTraits.size])
                    DriverCandidate(
                        id = "cand_${day}_${seed}_$idx",
                        name = name,
                        nationalityCode = nat,
                        age = 23 + (h % 5),
                        yearsExperience = 1 + (h % 2),
                        portraitSeed = h,
                        traits = tr.distinct(),
                        permits = setOf(DriverPermit.CLASS_CE),
                        ecoDrivingLv = 1,
                        enduranceLv = 1,
                        safetyCareLv = 1,
                        logisticsPaceLv = 1,
                        hireCost = 1_800.0 + (h % 5) * 150.0,
                        dailySalary = 175.0,
                        tierLabel = "ROOKIE",
                    )
                }

                1 -> {
                    val tr1 = allTraits[h % (allTraits.size - 1)]
                    val extraPermit = DriverPermit.entries[1 + (h % (DriverPermit.entries.size - 1))]
                    DriverCandidate(
                        id = "cand_${day}_${seed}_$idx",
                        name = name,
                        nationalityCode = nat,
                        age = 30 + (h % 10),
                        yearsExperience = 5 + (h % 6),
                        portraitSeed = h,
                        traits = listOf(tr1),
                        permits = setOf(DriverPermit.CLASS_CE, extraPermit),
                        ecoDrivingLv = 1 + (h % 2),
                        enduranceLv = 2,
                        safetyCareLv = 1 + ((h + 1) % 2),
                        logisticsPaceLv = 2,
                        hireCost = 4_800.0 + (h % 4) * 450.0,
                        dailySalary = 265.0,
                        tierLabel = "PRO",
                    )
                }

                else -> {
                    val tr1 = allTraits[h % (allTraits.size - 1)]
                    val tr2 = allTraits[(h + 3) % (allTraits.size - 1)]
                    val p1 = DriverPermit.entries[1 + (h % (DriverPermit.entries.size - 1))]
                    val p2 = DriverPermit.entries[1 + ((h + 2) % (DriverPermit.entries.size - 1))]
                    DriverCandidate(
                        id = "cand_${day}_${seed}_$idx",
                        name = name,
                        nationalityCode = nat,
                        age = 37 + (h % 11),
                        yearsExperience = 10 + (h % 10),
                        portraitSeed = h,
                        traits = listOf(tr1, tr2).distinct(),
                        permits = setOf(DriverPermit.CLASS_CE, p1, p2),
                        ecoDrivingLv = 2 + (h % 2),
                        enduranceLv = 3,
                        safetyCareLv = 2 + ((h + 1) % 2),
                        logisticsPaceLv = 2 + (h % 2),
                        hireCost = 9_600.0 + (h % 4) * 900.0,
                        dailySalary = 360.0,
                        tierLabel = "ELITE",
                    )
                }
            }
        }
    }

    /**
     * Ensures every FleetUnit has a matching DriverProfile (for fresh or migrated saves).
     */
    fun reconcileFleetDrivers(
        fleet: List<FleetUnit>,
        existingDrivers: List<DriverProfile>,
    ): Pair<List<FleetUnit>, List<DriverProfile>> {
        val driversById = existingDrivers.associateBy { it.id }.toMutableMap()
        val updatedFleet = fleet.mapIndexed { idx, unit ->
            val matched = driversById[unit.driverId]
                ?: driversById.values.firstOrNull { it.assignedUnitId == unit.id }
                ?: driversById.values.firstOrNull { it.name == unit.driverName && it.assignedUnitId == null }
            val ensured = if (matched != null) {
                val synced = matched.copy(
                    assignedUnitId = unit.id,
                    fatiguePct = unit.driverFatiguePct,
                )
                driversById[synced.id] = synced
                synced
            } else {
                val created = createStarterDriver(unit, seed = idx + 1)
                driversById[created.id] = created
                created
            }
            if (unit.driverId != ensured.id || unit.driverName != ensured.name) {
                unit.copy(driverId = ensured.id, driverName = ensured.name)
            } else unit
        }
        return updatedFleet to driversById.values.toList()
    }
}
