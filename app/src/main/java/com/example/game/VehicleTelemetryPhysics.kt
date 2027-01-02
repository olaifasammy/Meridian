package com.example.game

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Rich, real-world operational lifecycle states for trucks, vessels, and cargo aircraft.
 */
enum class OperationalState(
    val label: String,
    val shortLabel: String,
    val isMoving: Boolean,
) {
    STATIONED("STATIONED", "STATIONED", false),
    STARTING_ENGINE("STARTING ENGINE", "STARTING", false),
    LOADING("LOADING CARGO", "LOADING", false),
    DEPARTING("DEPARTING", "DEPARTING", true),
    EN_ROUTE("EN ROUTE", "EN ROUTE", true),
    CRUISING("CRUISING", "CRUISING", true),
    CRAWLING("CRAWLING", "CRAWLING", true),
    OVERSPEEDING("OVERSPEEDING", "OVERSPEED", true),
    APPROACHING("APPROACHING", "APPROACHING", true),
    OFFLOADING("OFFLOADING CARGO", "OFFLOADING", false),
    REFUELING("REFUELING", "REFUELING", false),
    CHARGING("CHARGING", "CHARGING", false),
    RESTING("RESTING", "RESTING", false),
    REPAIRING("REPAIRING", "REPAIRING", false),
    DELAYED("DELAYED", "DELAYED", true),
    BREAKDOWN("BREAKDOWN", "BREAKDOWN", false),
}

/**
 * Real-time speed acceleration/deceleration and operational state physics engine.
 */
object VehicleTelemetryPhysics {

    /**
     * How long (in in-game hours) loading takes after dispatch before engine start.
     * At 3x real-time, 0.015h = ~18 real seconds, so the player sees the full sequence quickly.
     */
    fun loadingDurationHours(mode: TransportMode): Double = when (mode) {
        TransportMode.ROAD -> 0.015
        TransportMode.SEA -> 0.030
        TransportMode.AIR -> 0.020
    }

    fun startingEngineDurationHours(mode: TransportMode): Double = when (mode) {
        TransportMode.ROAD -> 0.008
        TransportMode.SEA -> 0.015
        TransportMode.AIR -> 0.012
    }

    fun offloadingDurationHours(mode: TransportMode): Double = when (mode) {
        TransportMode.ROAD -> 0.015
        TransportMode.SEA -> 0.028
        TransportMode.AIR -> 0.018
    }

    /** Acceleration rate in km/h per real-time simulation second (feels authentic & lively on telemetry). */
    fun accelRateKmhPerSec(mode: TransportMode): Double = when (mode) {
        TransportMode.ROAD -> 4.6
        TransportMode.SEA -> 1.4
        TransportMode.AIR -> 28.0
    }

    /** Deceleration / braking rate in km/h per real-time simulation second. */
    fun decelRateKmhPerSec(mode: TransportMode): Double = when (mode) {
        TransportMode.ROAD -> 7.2
        TransportMode.SEA -> 1.9
        TransportMode.AIR -> 34.0
    }

    /**
     * Computes a realistic live target speed (km/h) based on route progress,
     * vehicle condition, driver fatigue, and smooth natural corridor/traffic/grade variation.
     */
    fun computeTargetSpeedKmh(
        unit: FleetUnit,
        asg: ActiveAssignment,
        elapsedSimSeconds: Double,
        inStorm: Boolean,
        hourOfDay: Double = 12.0,
        driver: DriverProfile? = null,
    ): Double {
        val cruise = unit.cruiseSpeedKmh.coerceAtLeast(10.0)
        val progress = asg.progress.toDouble().coerceIn(0.0, 1.0)
        val fatigueFactor = if (unit.driverFatiguePct > 78.0) 0.84 else 1.0
        val condFactor = if (unit.conditionPct < 45.0) 0.82 else 1.0
        val weatherFactor = if (inStorm) 0.62 else 1.0
        val driverSpeedMult = DriverSystem.speedMultiplier(driver, hourOfDay, inStorm)

        // Deterministic per-unit phase so fleet vehicles don't all pulse identically
        val unitSeed = (unit.id.hashCode() and 0xFF).toDouble() * 0.17
        // Smooth corridor wave: gentle hills / traffic / wind gusts (±8% to ±10%)
        val gradeWave = sin(elapsedSimSeconds * 0.075 + unitSeed) * 0.065 +
            sin(elapsedSimSeconds * 0.023 + unitSeed * 1.9) * 0.045
        // Occasional overspeed crest based on health, fatigue, progress, and driver risk traits
        val stormRiskTaker = inStorm && driverSpeedMult >= 1.08
        val canOverspeed = (!inStorm || stormRiskTaker) && unit.conditionPct >= 55.0 && unit.driverFatiguePct <= 75.0 &&
            progress in 0.12..0.86
        val dynamicMult = if (canOverspeed) {
            (1.0 + gradeWave).coerceIn(0.76, 1.095)
        } else {
            (1.0 + gradeWave.coerceAtMost(0.0)).coerceIn(0.68, 1.0)
        }

        // Terminal departure ramp (first 6% of trip)
        val departureFactor = when {
            progress < 0.015 -> 0.34 // Yard / harbor / taxi crawl
            progress < 0.06 -> 0.34 + ((progress - 0.015) / 0.045) * 0.66
            else -> 1.0
        }

        // Destination approach deceleration (last 10% of trip)
        val approachFactor = when {
            progress > 0.96 -> 0.28 // Final yard / berth / rollout crawl
            progress > 0.90 -> 0.28 + ((0.96 - progress) / 0.06) * 0.72
            else -> 1.0
        }

        // Periodic brief traffic/grade crawl mid-route (rare, smooth dip)
        val trafficDip = if (sin(elapsedSimSeconds * 0.019 + unitSeed * 2.7) < -0.92 && unit.mode == TransportMode.ROAD) {
            0.42
        } else {
            1.0
        }

        return (cruise * driverSpeedMult * fatigueFactor * condFactor * weatherFactor * dynamicMult *
            departureFactor * approachFactor * trafficDip)
            .coerceIn(0.0, cruise * 1.24)
    }

    /**
     * Smoothly steps current speed toward target speed using real-time acceleration/deceleration.
     */
    fun stepSpeedKmh(
        currentKmh: Double,
        targetKmh: Double,
        mode: TransportMode,
        realElapsedSec: Double,
    ): Double {
        if (realElapsedSec <= 0.0) return currentKmh
        val delta = targetKmh - currentKmh
        val maxStep = if (delta >= 0.0) {
            accelRateKmhPerSec(mode) * realElapsedSec
        } else {
            decelRateKmhPerSec(mode) * realElapsedSec
        }
        return if (abs(delta) <= maxStep) targetKmh else currentKmh + if (delta > 0.0) maxStep else -maxStep
    }

    /**
     * Classifies the live moving operational state from current speed, target, and route progress.
     */
    fun classifyMovingState(
        unit: FleetUnit,
        asg: ActiveAssignment,
        currentSpeedKmh: Double,
        inStorm: Boolean,
    ): OperationalState {
        if (inStorm) return OperationalState.DELAYED
        val cruise = unit.cruiseSpeedKmh.coerceAtLeast(10.0)
        val ratio = currentSpeedKmh / cruise
        val progress = asg.progress.toDouble()

        return when {
            ratio < 0.32 && progress < 0.08 -> OperationalState.CRAWLING
            progress < 0.07 -> OperationalState.DEPARTING
            progress > 0.89 && ratio < 0.30 -> OperationalState.CRAWLING
            progress > 0.89 -> OperationalState.APPROACHING
            ratio > 1.035 -> OperationalState.OVERSPEEDING
            ratio < 0.45 -> OperationalState.CRAWLING
            ratio in 0.90..1.035 -> OperationalState.CRUISING
            else -> OperationalState.EN_ROUTE
        }
    }

    /**
     * Determines the non-transit operational state when parked/servicing/resting.
     */
    fun classifyParkedState(
        unit: FleetUnit,
        nextFuelPct: Double,
    ): OperationalState {
        return when (unit.status) {
            UnitStatus.MAINTENANCE -> OperationalState.REPAIRING
            UnitStatus.BROKEN_DOWN -> OperationalState.BREAKDOWN
            UnitStatus.RESTING -> {
                if (unit.driverFatiguePct <= 22.0 && nextFuelPct < 99.0) OperationalState.CHARGING
                else OperationalState.RESTING
            }
            UnitStatus.IDLE -> when {
                nextFuelPct < 96.0 -> if (unit.engine.isElectric) OperationalState.CHARGING else OperationalState.REFUELING
                unit.driverFatiguePct > 28.0 -> OperationalState.RESTING
                unit.conditionPct < 99.5 && unit.mode == TransportMode.ROAD && unit.statusTimerHours > 0.0 -> OperationalState.CHARGING
                else -> OperationalState.STATIONED
            }
            else -> OperationalState.STATIONED
        }
    }

    /**
     * Computes instantaneous speed trend symbol for telemetry display.
     */
    fun speedTrendLabel(currentKmh: Double, targetKmh: Double): String {
        val diff = targetKmh - currentKmh
        return when {
            diff > 1.8 -> "▲"
            diff < -1.8 -> "▼"
            else -> "•"
        }
    }
}
