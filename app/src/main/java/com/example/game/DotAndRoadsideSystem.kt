package com.example.game

import kotlin.math.abs

enum class DotStatus(val label: String) {
    COMPLIANT("PASS"),
    WARNING("WARNING"),
    OUT_OF_SERVICE("OOS"),
}

/**
 * Sophisticated Fuel, Hours-of-Service (HOS) Fatigue, Roadside Refueling,
 * and DOT (Department of Transportation) Compliance Inspection Engine.
 */
object DotAndRoadsideSystem {
    const val LOW_FUEL_ALERT_PCT = 20.0
    const val EMERGENCY_ROADSIDE_FUEL_PCT = 14.0
    const val ROADSIDE_PRICE_MARKUP = 1.35 // +35% vs owned hub storage tank
    const val MAX_DAILY_DRIVE_HOURS = 11.0
    const val CRITICAL_HOS_HOURS = 12.5

    /**
     * Realistic fatigue accumulation rate (pct per game hour) accounting for
     * night driving, hazardous weather, overspeeding, and vehicle cab ergonomics.
     */
    fun fatigueRatePerHour(
        unit: FleetUnit,
        hourOfDay: Double,
        weather: LocationWeather,
        isOverspeeding: Boolean,
        driver: DriverProfile? = null,
    ): Double {
        val base = 3.2 * unit.fatigueFactor
        val nightMult = if (hourOfDay >= 22.0 || hourOfDay < 5.0) 1.38 else 1.0
        val weatherMult = if (weather.condition.isHazardous) 1.28 else 1.0
        val speedMult = if (isOverspeeding) 1.22 else 1.0
        val hosMult = if (unit.drivingHoursSinceRest >= MAX_DAILY_DRIVE_HOURS * 0.85) 1.35 else 1.0
        val driverMult = DriverSystem.fatigueMultiplier(driver, hourOfDay)
        return base * nightMult * weatherMult * speedMult * hosMult * driverMult
    }

    /**
     * Realistic fuel burn modifier (pct per km) accounting for
     * overspeeding, hazardous weather headwind/drag, low condition, and driver eco traits/skills.
     */
    fun fuelBurnMultiplier(
        unit: FleetUnit,
        weather: LocationWeather,
        isOverspeeding: Boolean,
        driver: DriverProfile? = null,
    ): Double {
        val speedMult = if (isOverspeeding) 1.18 else 1.0
        val wxMult = when (weather.condition) {
            WeatherCondition.HIGH_WIND -> 1.15
            WeatherCondition.THUNDERSTORM, WeatherCondition.SNOW -> 1.12
            WeatherCondition.HEAVY_RAIN -> 1.08
            else -> 1.0
        }
        val condMult = if (unit.conditionPct < 50.0) 1.12 else 1.0
        val driverMult = DriverSystem.fuelBurnMultiplier(driver)
        return speedMult * wxMult * condMult * driverMult
    }

    /**
     * Computes live DOT compliance score (0..100) for a vehicle & assigned driver.
     */
    fun complianceScore(
        unit: FleetUnit,
        driver: DriverProfile? = null,
        equipmentType: EquipmentType? = null,
    ): Int {
        var score = 100
        if (!unit.isGovRegistered) score -= 18
        if (unit.conditionPct < 70.0) score -= ((70.0 - unit.conditionPct) * 0.65).toInt()
        if (unit.driverFatiguePct > 65.0) score -= ((unit.driverFatiguePct - 65.0) * 0.7).toInt()
        if (unit.drivingHoursSinceRest > MAX_DAILY_DRIVE_HOURS) {
            score -= ((unit.drivingHoursSinceRest - MAX_DAILY_DRIVE_HOURS) * 14.0).toInt()
        }
        if (unit.effectiveOperationalState == OperationalState.OVERSPEEDING) score -= 12
        score -= (unit.dotViolationsCount * 4).coerceAtMost(24)
        score += DriverSystem.dotComplianceBonus(driver, equipmentType ?: unit.resolvedEquipment)
        return score.coerceIn(0, 100)
    }

    /**
     * Evaluates DOT inspection status from live unit metrics and driver credentials.
     */
    fun evaluateDotStatus(
        unit: FleetUnit,
        driver: DriverProfile? = null,
        equipmentType: EquipmentType? = null,
    ): DotStatus {
        val score = complianceScore(unit, driver, equipmentType)
        return when {
            unit.conditionPct < 30.0 ||
                unit.drivingHoursSinceRest >= CRITICAL_HOS_HOURS ||
                unit.status == UnitStatus.BROKEN_DOWN ||
                score < 45 -> DotStatus.OUT_OF_SERVICE
            score < 74 || unit.driverFatiguePct > 80.0 || !unit.isGovRegistered -> DotStatus.WARNING
            else -> DotStatus.COMPLIANT
        }
    }

    /**
     * Remaining legal DOT driving hours before mandatory rest.
     */
    fun remainingHosHours(unit: FleetUnit): Double =
        (MAX_DAILY_DRIVE_HOURS - unit.drivingHoursSinceRest).coerceAtLeast(0.0)

    /**
     * Estimated roadside emergency top-up cost (to bring tank from current% to 85%).
     */
    fun estimateRoadsideRefuelCost(unit: FleetUnit, dieselPrice: Double, jetFuelPrice: Double): Pair<Double, Double> {
        val fillPct = (85.0 - unit.fuelPct).coerceAtLeast(0.0)
        val estTankLiters = when (unit.mode) {
            TransportMode.ROAD -> 800.0
            TransportMode.SEA -> 14_000.0
            TransportMode.AIR -> 18_000.0
        }
        val liters = estTankLiters * (fillPct / 100.0)
        val baseRate = if (unit.mode == TransportMode.AIR) jetFuelPrice else dieselPrice
        val cost = liters * baseRate * ROADSIDE_PRICE_MARKUP
        return liters to cost
    }
}
