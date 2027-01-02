package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GameSfx
import com.example.audio.MusicTrack
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random
import java.util.Locale

class MeridianViewModel(application: Application) : AndroidViewModel(application) {
    private val saveStore = GameSaveStore(application.applicationContext)
    private var eventIdCounter = 1L
    private var contractIdCounter = 100L
    private var floatIdCounter = 1L
    private var lastSavedHourBucket = -1
    private var unitCounter = 102
    private var trailerCounter = 201
    private var ledgerIdCounter = 1L
    private var loanIdCounter = 1L
    private var elapsedSimWallSec = 0.0

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<MeridianUiState> = _uiState.asStateFlow()

    init {
        startSimulationLoop()
    }

    private fun buildInitialState(
        loadedOverride: MeridianUiState? = saveStore.load(),
    ): MeridianUiState {
        val loaded = loadedOverride
        val hasSave = loaded != null
        val base = loaded ?: MeridianUiState(
            companyName = "Meridian Europe",
            hqHubCode = "RTM",
            activeRegion = WorldRegion.EUROPE,
            hasExistingSave = false,
            showWelcomeScreen = true,
            simSpeed = 3,
            fleet = WorldCatalog.starterFleet("RTM"),
            events = listOf(
                GameEvent(
                    id = eventIdCounter++,
                    day = 1,
                    hour = 6,
                    title = "Europe Ops Ready",
                    detail = "MRD-101 parked & ready at Rotterdam. Open Loads to dispatch your first haul.",
                    severity = EventSeverity.INFO,
                ),
            ),
        )
        unitCounter = 101 + base.fleet.size
        ledgerIdCounter = (base.ledger.maxOfOrNull { it.id } ?: 0L) + 1L
        loanIdCounter = base.loans.size.toLong() + 1L
        val (reconciledFleet, reconciledDrivers) = DriverSystem.reconcileFleetDrivers(base.fleet, base.drivers)
        val initialHirePool = base.hirePool.ifEmpty {
            DriverSystem.generateHirePool(seed = base.gameDay * 7 + reconciledFleet.size, day = base.gameDay)
        }
        val ownedModes = reconciledFleet.map { it.mode }.toSet()
        val ownedEquipment = reconciledFleet.map { it.resolvedEquipment }.toSet()
        val contracts = buildContractsForHubs(base.unlockedHubCodes, ownedModes, base.dieselPrice, base.jetFuelPrice, base.openedRoutes, ownedEquipment)
        return base.copy(
            hasExistingSave = hasSave,
            showWelcomeScreen = true,
            showSetupWizard = false,
            activeRegion = WorldRegion.EUROPE,
            simSpeed = 3,
            fleet = reconciledFleet,
            drivers = reconciledDrivers,
            hirePool = initialHirePool,
            contracts = contracts,
            storms = emptyList(),
            events = if (base.events.isEmpty()) {
                listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = base.gameDay,
                        hour = base.gameHourFloat.toInt(),
                        title = "Operations Resumed",
                        detail = "${reconciledFleet.size} fleet vehicles ready on the map.",
                        severity = EventSeverity.INFO,
                    ),
                )
            } else {
                base.events
            },
        )
    }

    private fun buildContractsForHubs(
        unlockedHubs: Set<String>,
        ownedModes: Set<TransportMode>,
        dieselPrice: Double,
        jetFuelPrice: Double,
        openedRoutes: List<OpenedRoute> = emptyList(),
        ownedEquipment: Set<EquipmentType> = emptySet(),
    ): List<ContractOffer> = buildList {
        repeat(10) {
            add(WorldCatalog.generateContract(contractIdCounter++, unlockedHubs, ownedModes, dieselPrice, jetFuelPrice, TransportMode.ROAD, openedRoutes, ownedEquipment))
        }
        repeat(8) {
            add(WorldCatalog.generateContract(contractIdCounter++, unlockedHubs, ownedModes, dieselPrice, jetFuelPrice, TransportMode.SEA, openedRoutes, ownedEquipment))
        }
        repeat(4) {
            add(WorldCatalog.generateContract(contractIdCounter++, unlockedHubs, ownedModes, dieselPrice, jetFuelPrice, TransportMode.AIR, openedRoutes, ownedEquipment))
        }
    }

    private fun startSimulationLoop() {
        viewModelScope.launch {
            var lastWallMs = System.currentTimeMillis()
            while (true) {
                delay(500L)
                val nowMs = System.currentTimeMillis()
                val elapsedSec = ((nowMs - lastWallMs) / 1000.0).coerceIn(0.0, 5.0)
                lastWallMs = nowMs

                val current = _uiState.value
                val updatedPopups = current.floatingPayouts
                    .mapNotNull { fp ->
                        val nextAge = fp.age + 0.045f
                        if (nextAge >= 1f) null else fp.copy(age = nextAge)
                    }
                if (current.showWelcomeScreen || current.showSetupWizard) {
                    continue
                }
                // Exact 3x real-world time progression: 1 real second = 3 game seconds
                elapsedSimWallSec += elapsedSec
                val dtHours = (elapsedSec * REAL_TIME_MULTIPLIER) / 3600.0
                if (dtHours > 0.0) {
                    tickSimulation(dtHours = dtHours, realElapsedSec = elapsedSec, prevPopups = updatedPopups)
                }
            }
        }
    }

    private fun tickSimulation(
        dtHours: Double,
        realElapsedSec: Double = (dtHours * 3600.0) / REAL_TIME_MULTIPLIER,
        prevPopups: List<FloatingPayout>,
    ) {
        _uiState.update { s ->
            // Deliver any fuel tanker orders that have arrived at owned hubs
            val nowEpoch = System.currentTimeMillis()
            val (arrivedFuel, stillPendingFuel) = s.pendingFuelOrders.partition { it.arrivalEpochMs <= nowEpoch }
            val updatedHubFuel = if (arrivedFuel.isNotEmpty()) {
                val map = s.hubFuelStorageLiters.toMutableMap()
                for (ord in arrivedFuel) {
                    val cap = s.hubFuelCapacityOf(ord.hubCode)
                    val cur = map[ord.hubCode] ?: s.hubFuelStoredOf(ord.hubCode)
                    map[ord.hubCode] = (cur + ord.liters).coerceAtMost(cap)
                }
                map
            } else {
                s.hubFuelStorageLiters
            }
            val arrivedFuelToast = if (arrivedFuel.isNotEmpty()) {
                val first = arrivedFuel.first()
                "Fuel tanker delivered +${first.liters.toInt()}L to ${first.hubCode}."
            } else null

            var cash = s.cash
            var gold = s.gold
            var day = s.gameDay
            var hourFloat = s.gameHourFloat + dtHours
            var diesel = s.dieselPrice
            var jetFuel = s.jetFuelPrice
            val dieselHist = s.dieselHistory.toMutableList()
            val nwHist = s.netWorthHistory.toMutableList()
            var rev = s.totalRevenue
            var maintExp = s.totalMaintenanceExpense
            var payExp = s.totalPayrollExpense
            var intExp = s.totalInterestExpense
            var co2 = s.totalCo2Tons
            var xp = s.reputationXp
            var deliveries = s.totalDeliveries
            var onTimeCount = s.onTimeDeliveries
            val newEvents = s.events.toMutableList()
            val newPopups = prevPopups.toMutableList()

            var ledger = s.ledger
            var loans = s.loans
            var savingsBal = s.savingsBalance
            var savingsIntEarned = s.savingsInterestEarned
            var loanDebt = if (loans.isNotEmpty()) loans.sumOf { it.remainingBalance } else s.loanDebt

            val hourCrossed = hourFloat.toInt() != s.gameHourFloat.toInt()
            if (hourCrossed) {
                // Keep ledger id strictly monotonic across ticks
            }
            if (hourFloat >= 24.0) {
                hourFloat -= 24.0
                day += 1

                // High-yield savings interest accrued daily
                if (savingsBal > 1.0) {
                    val earned = (savingsBal * (BankCatalog.SAVINGS_DAILY_YIELD_PCT / 100.0)).roundToInt().toDouble()
                    if (earned > 0.0) {
                        savingsBal += earned
                        savingsIntEarned += earned
                        ledger = FinanceSystem.appendTransaction(
                            existing = ledger,
                            id = ledgerIdCounter++,
                            day = day,
                            hour = 0,
                            category = FinanceTxnCategory.INTEREST_EARNED,
                            title = "Savings Daily Yield",
                            detail = "${String.format(Locale.US, "%.2f", BankCatalog.SAVINGS_DAILY_YIELD_PCT)}% daily reserve yield",
                            amount = earned,
                            balanceAfter = cash,
                        )
                    }
                }

                // Process individual bank loan facilities (interest + optional auto-pay principal)
                if (loans.isNotEmpty()) {
                    var totalInterestCharged = 0.0
                    var totalPrincipalPaid = 0.0
                    val updatedLoans = mutableListOf<LoanFacility>()
                    for (ln in loans) {
                        val interest = (ln.remainingBalance * (ln.dailyRatePct / 100.0)).roundToInt().toDouble()
                        cash -= interest
                        intExp += interest
                        totalInterestCharged += interest

                        var nextBal = ln.remainingBalance
                        val nextDays = (ln.daysRemaining - 1).coerceAtLeast(0)
                        if (ln.autoPayEnabled && cash > 0.0) {
                            val scheduledPrincipal = (ln.originalPrincipal / ln.termDays.coerceAtLeast(1))
                                .roundToInt().toDouble()
                                .coerceAtMost(nextBal)
                                .coerceAtMost(cash)
                            if (scheduledPrincipal > 0.0) {
                                cash -= scheduledPrincipal
                                nextBal = (nextBal - scheduledPrincipal).coerceAtLeast(0.0)
                                totalPrincipalPaid += scheduledPrincipal
                            }
                        }
                        if (nextBal > 1.0) {
                            updatedLoans.add(ln.copy(remainingBalance = nextBal, daysRemaining = nextDays.coerceAtLeast(1)))
                        }
                    }
                    loans = updatedLoans
                    loanDebt = loans.sumOf { it.remainingBalance }
                    if (totalInterestCharged > 0.0) {
                        ledger = FinanceSystem.appendTransaction(
                            existing = ledger,
                            id = ledgerIdCounter++,
                            day = day,
                            hour = 0,
                            category = FinanceTxnCategory.INTEREST_PAID,
                            title = "Bank Loan Interest",
                            detail = "Daily interest across ${s.loans.size} facility(ies)",
                            amount = -totalInterestCharged,
                            balanceAfter = cash,
                        )
                        newEvents.add(
                            0,
                            GameEvent(
                                id = eventIdCounter++,
                                day = day,
                                hour = 0,
                                title = "Loan Interest Charged",
                                detail = "-$${formatCompact(totalInterestCharged)} daily banking fee.",
                                severity = EventSeverity.WARNING,
                            ),
                        )
                    }
                    if (totalPrincipalPaid > 0.0) {
                        ledger = FinanceSystem.appendTransaction(
                            existing = ledger,
                            id = ledgerIdCounter++,
                            day = day,
                            hour = 0,
                            category = FinanceTxnCategory.LOAN_REPAY,
                            title = "Auto-Pay Principal",
                            detail = "Scheduled daily principal installment",
                            amount = -totalPrincipalPaid,
                            balanceAfter = cash,
                        )
                    }
                } else if (s.loanDebt > 0.0) {
                    val interest = (s.loanDebt * 0.015).roundToInt().toDouble()
                    cash -= interest
                    intExp += interest
                    ledger = FinanceSystem.appendTransaction(
                        existing = ledger,
                        id = ledgerIdCounter++,
                        day = day,
                        hour = 0,
                        category = FinanceTxnCategory.INTEREST_PAID,
                        title = "Credit Line Interest",
                        detail = "1.5% daily interest fee",
                        amount = -interest,
                        balanceAfter = cash,
                    )
                    newEvents.add(
                        0,
                        GameEvent(
                            id = eventIdCounter++,
                            day = day,
                            hour = 0,
                            title = "Loan Interest Charged",
                            detail = "-$${formatCompact(interest)} daily credit facility fee.",
                            severity = EventSeverity.WARNING,
                        ),
                    )
                }
            }

            val driversById = s.drivers.associateBy { it.id }.toMutableMap()

            // Dynamic fuel market & payroll every game hour
            if (hourCrossed) {
                diesel = (diesel + Random.nextDouble(-0.045, 0.048)).coerceIn(1.18, 2.38)
                jetFuel = (jetFuel + Random.nextDouble(-0.03, 0.032)).coerceIn(0.68, 1.54)
                dieselHist.add(diesel.toFloat())
                if (dieselHist.size > 14) dieselHist.removeAt(0)

                val unitUpkeep = s.fleet.sumOf { it.upkeepPerHour }
                val driverWages = driversById.values.sumOf { it.effectiveDailySalary / 24.0 }
                val payroll = unitUpkeep + driverWages
                cash -= payroll
                payExp += payroll

                nwHist.add(s.netWorth.toFloat())
                if (nwHist.size > 24) nwHist.removeAt(0)
            }

            // Recover fatigue gradually for bench reserve drivers
            driversById.entries.toList().forEach { (dId, dProf) ->
                if (dProf.assignedUnitId == null && dProf.fatiguePct > 4.0) {
                    driversById[dId] = dProf.copy(fatiguePct = (dProf.fatiguePct - dtHours * 8.0).coerceAtLeast(4.0))
                }
            }

            // Advance dynamic global weather fronts realistically across locations
            val storms = DynamicWeatherSystem.advanceStorms(s.storms, dtHours, day)

            // Update fleet units with realistic transit physics
            val updatedFleet = s.fleet.map { unit ->
                val unitDriver = s.driverForUnit(unit) ?: driversById[unit.driverId]
                when (unit.status) {
                    UnitStatus.MAINTENANCE -> {
                        val rem = unit.statusTimerHours - dtHours
                        if (rem <= 0.0) {
                            newEvents.add(
                                0,
                                GameEvent(
                                    id = eventIdCounter++,
                                    day = day,
                                    hour = hourFloat.toInt(),
                                    title = "${unit.callsign} Service Complete",
                                    detail = "Restored to 100% mechanical readiness.",
                                    severity = EventSeverity.INFO,
                                ),
                            )
                            unit.copy(
                                status = UnitStatus.IDLE,
                                operationalState = OperationalState.STATIONED,
                                currentSpeedKmh = 0.0,
                                targetSpeedKmh = 0.0,
                                engineRunning = false,
                                conditionPct = 100.0,
                                statusTimerHours = 0.0,
                                phaseTimerHours = 0.0,
                            )
                        } else {
                            unit.copy(
                                operationalState = OperationalState.REPAIRING,
                                currentSpeedKmh = 0.0,
                                targetSpeedKmh = 0.0,
                                engineRunning = false,
                                statusTimerHours = rem,
                            )
                        }
                    }

                    UnitStatus.RESTING -> {
                        val rem = unit.statusTimerHours - dtHours
                        val hasAssignment = unit.assignment != null
                        val nextFuel = if (hasAssignment) {
                            unit.fuelPct
                        } else {
                            (unit.fuelPct + dtHours * 22.0).coerceAtMost(100.0)
                        }
                        if (rem <= 0.0) {
                            if (hasAssignment) {
                                unit.copy(
                                    status = UnitStatus.EN_ROUTE,
                                    operationalState = OperationalState.STARTING_ENGINE,
                                    currentSpeedKmh = 0.0,
                                    targetSpeedKmh = unit.cruiseSpeedKmh * 0.35,
                                    engineRunning = true,
                                    fuelPct = nextFuel,
                                    driverFatiguePct = 8.0,
                                    drivingHoursSinceRest = 0.0,
                                    statusTimerHours = 0.0,
                                    phaseTimerHours = VehicleTelemetryPhysics.startingEngineDurationHours(unit.mode),
                                )
                            } else {
                                unit.copy(
                                    status = UnitStatus.IDLE,
                                    operationalState = if (nextFuel < 98.0) OperationalState.REFUELING else OperationalState.STATIONED,
                                    currentSpeedKmh = 0.0,
                                    targetSpeedKmh = 0.0,
                                    engineRunning = false,
                                    fuelPct = nextFuel,
                                    driverFatiguePct = 6.0,
                                    drivingHoursSinceRest = 0.0,
                                    statusTimerHours = 0.0,
                                )
                            }
                        } else {
                            val nextFatigue = (unit.driverFatiguePct - dtHours * 24.0).coerceAtLeast(6.0)
                            unitDriver?.let { driversById[it.id] = it.copy(fatiguePct = nextFatigue) }
                            unit.copy(
                                operationalState = if (!hasAssignment && unit.driverFatiguePct <= 22.0 && nextFuel < 99.0) {
                                    OperationalState.CHARGING
                                } else {
                                    OperationalState.RESTING
                                },
                                currentSpeedKmh = 0.0,
                                targetSpeedKmh = 0.0,
                                engineRunning = false,
                                fuelPct = nextFuel,
                                driverFatiguePct = nextFatigue,
                                statusTimerHours = rem,
                            )
                        }
                    }

                    UnitStatus.EN_ROUTE, UnitStatus.DELAYED -> {
                        val asg = unit.assignment ?: return@map unit.copy(
                            status = UnitStatus.IDLE,
                            operationalState = OperationalState.STATIONED,
                            currentSpeedKmh = 0.0,
                            targetSpeedKmh = 0.0,
                            engineRunning = false,
                        )
                        val destHub = WorldCatalog.hubsByCode[asg.destCode]
                        val unitWeather = DynamicWeatherSystem.weatherForUnit(unit, day, hourFloat, storms)
                        val isSevereDelay = unitWeather.condition == WeatherCondition.THUNDERSTORM ||
                            unitWeather.condition == WeatherCondition.SNOW ||
                            unitWeather.condition == WeatherCondition.HIGH_WIND ||
                            unitWeather.speedFactor <= 0.80
                        val inStorm = if (isSevereDelay) {
                            WeatherStorm("wx_${unit.id}", unitWeather.condition.label, 0f, 0f, 0f, 0f, 1.0 - unitWeather.speedFactor)
                        } else null

                        // Pre-departure phased sequence: LOADING -> STARTING_ENGINE -> DEPARTING
                        if (asg.traveledKm <= 0.0 && unit.phaseTimerHours > 0.0) {
                            val nextPhase = (unit.phaseTimerHours - dtHours).coerceAtLeast(0.0)
                            val nextElapsed = asg.elapsedHours + dtHours
                            if (unit.operationalState == OperationalState.LOADING) {
                                return@map if (nextPhase <= 0.0) {
                                    unit.copy(
                                        operationalState = OperationalState.STARTING_ENGINE,
                                        currentSpeedKmh = 0.0,
                                        targetSpeedKmh = 0.0,
                                        engineRunning = true,
                                        phaseTimerHours = VehicleTelemetryPhysics.startingEngineDurationHours(unit.mode),
                                        assignment = asg.copy(elapsedHours = nextElapsed),
                                    )
                                } else {
                                    unit.copy(
                                        operationalState = OperationalState.LOADING,
                                        currentSpeedKmh = 0.0,
                                        targetSpeedKmh = 0.0,
                                        engineRunning = false,
                                        phaseTimerHours = nextPhase,
                                        assignment = asg.copy(elapsedHours = nextElapsed),
                                    )
                                }
                            } else if (unit.operationalState == OperationalState.STARTING_ENGINE) {
                                return@map if (nextPhase <= 0.0) {
                                    unit.copy(
                                        operationalState = OperationalState.DEPARTING,
                                        currentSpeedKmh = 0.0,
                                        targetSpeedKmh = unit.cruiseSpeedKmh * 0.34,
                                        engineRunning = true,
                                        phaseTimerHours = 0.0,
                                        assignment = asg.copy(elapsedHours = nextElapsed),
                                    )
                                } else {
                                    unit.copy(
                                        operationalState = OperationalState.STARTING_ENGINE,
                                        currentSpeedKmh = 0.0,
                                        targetSpeedKmh = 0.0,
                                        engineRunning = true,
                                        phaseTimerHours = nextPhase,
                                        assignment = asg.copy(elapsedHours = nextElapsed),
                                    )
                                }
                            }
                        }

                        // Real-time speed acceleration/deceleration physics
                        val targetSpeedKmh = VehicleTelemetryPhysics.computeTargetSpeedKmh(
                            unit = unit,
                            asg = asg,
                            elapsedSimSeconds = elapsedSimWallSec,
                            inStorm = inStorm != null,
                            hourOfDay = hourFloat,
                            driver = unitDriver,
                        )
                        val liveSpeedKmh = VehicleTelemetryPhysics.stepSpeedKmh(
                            currentKmh = unit.currentSpeedKmh,
                            targetKmh = targetSpeedKmh,
                            mode = unit.mode,
                            realElapsedSec = realElapsedSec.coerceIn(0.05, 5.0),
                        )
                        val avgStepSpeed = ((unit.currentSpeedKmh + liveSpeedKmh) * 0.5).coerceAtLeast(1.0)
                        val stepKm = avgStepSpeed * dtHours
                        val nextTraveled = (asg.traveledKm + stepKm).coerceAtMost(asg.totalDistanceKm)
                        val nextElapsed = asg.elapsedHours + dtHours
                        val isOverspeeding = liveSpeedKmh > unit.cruiseSpeedKmh * 1.035
                        val fuelMult = DotAndRoadsideSystem.fuelBurnMultiplier(unit, unitWeather, isOverspeeding, unitDriver)
                        val fuelUsedPct = (stepKm / unit.maxRangeKm.coerceAtLeast(450).toDouble()) * 100.0 * fuelMult
                        val nextFuelPct = (unit.fuelPct - fuelUsedPct).coerceAtLeast(0.0)
                        val baseWearDelta = when (unit.mode) {
                            TransportMode.ROAD -> stepKm * 0.011 * unit.wearFactor
                            TransportMode.SEA -> stepKm * 0.0028
                            TransportMode.AIR -> stepKm * 0.0019
                        }
                        val overspeedWearMult = if (isOverspeeding) 1.35 else 1.0
                        val driverWearMult = DriverSystem.wearMultiplier(unitDriver, inStorm != null, asg.equipmentType)
                        val nextCond = (unit.conditionPct - baseWearDelta * overspeedWearMult * unitWeather.wearFactor * driverWearMult).coerceAtLeast(6.0)
                        val fatigueRate = DotAndRoadsideSystem.fatigueRatePerHour(unit, hourFloat, unitWeather, isOverspeeding, unitDriver)
                        val nextFatigue = (unit.driverFatiguePct + dtHours * fatigueRate).coerceAtMost(100.0)
                        val nextHosHours = unit.drivingHoursSinceRest + dtHours
                        var nextDotViolations = unit.dotViolationsCount

                        // Random roadside DOT weighbridge / compliance inspection check for Road units
                        if (unit.mode == TransportMode.ROAD && Random.nextDouble() < 0.008 * dtHours) {
                            val candidate = unit.copy(
                                conditionPct = nextCond,
                                driverFatiguePct = nextFatigue,
                                drivingHoursSinceRest = nextHosHours,
                                dotViolationsCount = nextDotViolations,
                            )
                            val dotRes = DotAndRoadsideSystem.evaluateDotStatus(candidate, unitDriver, asg.equipmentType)
                            if (dotRes == DotStatus.OUT_OF_SERVICE || dotRes == DotStatus.WARNING) {
                                val fine = if (dotRes == DotStatus.OUT_OF_SERVICE) 4_800.0 else 1_250.0
                                cash = (cash - fine).coerceAtLeast(0.0)
                                nextDotViolations += 1
                                val forcedRestHours = if (dotRes == DotStatus.OUT_OF_SERVICE) 6.0 else 3.5
                                val hosOrFatigueViolation =
                                    nextHosHours > DotAndRoadsideSystem.MAX_DAILY_DRIVE_HOURS ||
                                        nextFatigue > 78.0 ||
                                        dotRes == DotStatus.OUT_OF_SERVICE
                                newEvents.add(
                                    0,
                                    GameEvent(
                                        id = eventIdCounter++,
                                        day = day,
                                        hour = hourFloat.toInt(),
                                        title = "DOT ${dotRes.label}: ${unit.callsign}",
                                        detail = "Fine (-$${formatCompact(fine)})" +
                                            (if (hosOrFatigueViolation) " • Forced ${forcedRestHours}h rest" else "") +
                                            " • HOS ${String.format(java.util.Locale.US, "%.1f", nextHosHours)}h • Cond ${nextCond.toInt()}%",
                                        severity = if (dotRes == DotStatus.OUT_OF_SERVICE) EventSeverity.CRITICAL else EventSeverity.WARNING,
                                    ),
                                )
                                if (hosOrFatigueViolation) {
                                    return@map unit.copy(
                                        conditionPct = nextCond,
                                        odometerKm = unit.odometerKm + stepKm,
                                        driverFatiguePct = nextFatigue,
                                        drivingHoursSinceRest = nextHosHours,
                                        dotViolationsCount = nextDotViolations,
                                        fuelPct = nextFuelPct,
                                        currentSpeedKmh = 0.0,
                                        targetSpeedKmh = 0.0,
                                        engineRunning = false,
                                        operationalState = OperationalState.RESTING,
                                        status = UnitStatus.RESTING,
                                        statusTimerHours = forcedRestHours,
                                        assignment = asg.copy(traveledKm = nextTraveled, elapsedHours = nextElapsed),
                                    )
                                }
                            }
                        }

                        // Emergency fuel exhaustion stall
                        if (nextFuelPct <= 0.5) {
                            newEvents.add(
                                0,
                                GameEvent(
                                    id = eventIdCounter++,
                                    day = day,
                                    hour = hourFloat.toInt(),
                                    title = "${unit.callsign} OUT OF FUEL",
                                    detail = "Stalled en route to ${asg.destCode}. Use Roadside Refuel in telemetry.",
                                    severity = EventSeverity.CRITICAL,
                                ),
                            )
                            return@map unit.copy(
                                conditionPct = nextCond,
                                odometerKm = unit.odometerKm + stepKm,
                                driverFatiguePct = nextFatigue,
                                drivingHoursSinceRest = nextHosHours,
                                dotViolationsCount = nextDotViolations,
                                fuelPct = 0.5,
                                currentSpeedKmh = 0.0,
                                targetSpeedKmh = 0.0,
                                engineRunning = false,
                                operationalState = OperationalState.BREAKDOWN,
                                status = UnitStatus.BROKEN_DOWN,
                                assignment = asg.copy(traveledKm = nextTraveled, elapsedHours = nextElapsed),
                            )
                        }

                        // Breakdown risk when condition < 28%, actively reduced by heavy-grip / pro tires
                        val breakdownChance = (0.012 * dtHours) / unit.gripSafetyFactor.coerceAtLeast(0.75)
                        val breakdownRoll = nextCond < 28.0 && Random.nextDouble() < breakdownChance
                        if (breakdownRoll) {
                            newEvents.add(
                                0,
                                GameEvent(
                                    id = eventIdCounter++,
                                    day = day,
                                    hour = hourFloat.toInt(),
                                    title = "${unit.callsign} BREAKDOWN",
                                    detail = "Mechanical fault near ${asg.destCode}. Dispatch repair crew.",
                                    severity = EventSeverity.CRITICAL,
                                ),
                            )
                            return@map unit.copy(
                                conditionPct = nextCond,
                                odometerKm = unit.odometerKm + stepKm,
                                driverFatiguePct = nextFatigue,
                                fuelPct = nextFuelPct,
                                currentSpeedKmh = 0.0,
                                targetSpeedKmh = 0.0,
                                engineRunning = false,
                                operationalState = OperationalState.BREAKDOWN,
                                status = UnitStatus.BROKEN_DOWN,
                                incidentsCount = unit.incidentsCount + 1,
                                ageRating = (unit.ageRating + 0.12).coerceAtMost(5.0),
                                assignment = asg.copy(traveledKm = nextTraveled, elapsedHours = nextElapsed),
                            )
                        }

                        if (nextTraveled >= asg.totalDistanceKm) {
                            // Delivery completed! Transition smoothly to OFFLOADING at destination hub
                            val onTime = nextElapsed <= asg.slaDeadlineHours
                            val rawPayout = if (onTime) {
                                asg.payout + asg.urgentBonus
                            } else {
                                (asg.payout - asg.penaltyFee).coerceAtLeast(asg.payout * 0.5)
                            }
                            val driverPayoutMult = DriverSystem.payoutMultiplier(unitDriver, asg)
                            val payoutTotal = (rawPayout * driverPayoutMult).roundToInt().toDouble()
                            val netTrip = payoutTotal - asg.fuelCostPaid
                            val addedCo2 = (asg.payloadTons * asg.totalDistanceKm * unit.mode.co2KgPerTonKm) / 1000.0
                            cash += payoutTotal
                            rev += payoutTotal
                            ledger = FinanceSystem.appendTransaction(
                                existing = ledger,
                                id = ledgerIdCounter++,
                                day = day,
                                hour = hourFloat.toInt(),
                                category = FinanceTxnCategory.REVENUE,
                                title = "${unit.callsign} Delivery",
                                detail = "${asg.originCode} → ${asg.destCode}${if (onTime) " • On-time" else " • Late"}",
                                amount = payoutTotal,
                                balanceAfter = cash,
                                mode = unit.mode,
                            )
                            co2 += addedCo2
                            deliveries += 1
                            if (onTime) {
                                onTimeCount += 1
                                gold += when (unit.mode) {
                                    TransportMode.ROAD -> 2
                                    TransportMode.SEA -> 5
                                    TransportMode.AIR -> 6
                                }
                            }
                            xp += if (onTime) {
                                when (unit.mode) {
                                    TransportMode.ROAD -> 45
                                    TransportMode.SEA -> 110
                                    TransportMode.AIR -> 130
                                }
                            } else 18

                            unitDriver?.let { drv ->
                                val baseDriverXp = if (onTime) 55 else 24
                                val gainedDriverXp = (baseDriverXp * DriverSystem.xpEarnedMultiplier(drv)).roundToInt().coerceAtLeast(10)
                                driversById[drv.id] = drv.copy(
                                    xp = drv.xp + gainedDriverXp,
                                    tripsCompleted = drv.tripsCompleted + 1,
                                    kmDriven = drv.kmDriven + stepKm,
                                    fatiguePct = nextFatigue,
                                )
                            }

                            newEvents.add(
                                0,
                                GameEvent(
                                    id = eventIdCounter++,
                                    day = day,
                                    hour = hourFloat.toInt(),
                                    title = "${unit.callsign} Delivered ${asg.destCode}",
                                    detail = if (onTime) {
                                        "+$${formatCompact(payoutTotal)} (incl. SLA bonus) • Offloading"
                                    } else {
                                        "+$${formatCompact(payoutTotal)} (late penalty applied) • Offloading"
                                    },
                                    severity = if (onTime) EventSeverity.SUCCESS else EventSeverity.WARNING,
                                ),
                            )
                            if (destHub != null) {
                                newPopups.add(
                                    FloatingPayout(
                                        id = floatIdCounter++,
                                        mapX = destHub.mapX,
                                        mapY = destHub.mapY,
                                        text = "+$${formatCompact(payoutTotal)}",
                                        isPositive = onTime,
                                    ),
                                )
                            }
                            unit.copy(
                                currentHubCode = asg.destCode,
                                conditionPct = nextCond,
                                odometerKm = unit.odometerKm + stepKm,
                                driverFatiguePct = nextFatigue,
                                fuelPct = nextFuelPct,
                                currentSpeedKmh = 0.0,
                                targetSpeedKmh = 0.0,
                                engineRunning = false,
                                operationalState = OperationalState.OFFLOADING,
                                phaseTimerHours = VehicleTelemetryPhysics.offloadingDurationHours(unit.mode),
                                status = UnitStatus.IDLE,
                                assignment = null,
                                lifetimeProfit = unit.lifetimeProfit + netTrip,
                                deliveriesCompleted = unit.deliveriesCompleted + 1,
                            )
                        } else {
                            unitDriver?.let { drv ->
                                driversById[drv.id] = drv.copy(
                                    kmDriven = drv.kmDriven + stepKm,
                                    fatiguePct = nextFatigue,
                                )
                            }
                            val nextOpState = VehicleTelemetryPhysics.classifyMovingState(
                                unit = unit,
                                asg = asg.copy(traveledKm = nextTraveled, elapsedHours = nextElapsed),
                                currentSpeedKmh = liveSpeedKmh,
                                inStorm = inStorm != null,
                            )
                        val nextStatus = when {
                            inStorm != null && liveSpeedKmh < unit.cruiseSpeedKmh * 0.55 -> UnitStatus.DELAYED
                            else -> UnitStatus.EN_ROUTE
                        }
                        unit.copy(
                            conditionPct = nextCond,
                            odometerKm = unit.odometerKm + stepKm,
                            driverFatiguePct = nextFatigue,
                            drivingHoursSinceRest = nextHosHours,
                            dotViolationsCount = nextDotViolations,
                            fuelPct = nextFuelPct,
                            currentSpeedKmh = liveSpeedKmh,
                            targetSpeedKmh = targetSpeedKmh,
                            engineRunning = true,
                            operationalState = nextOpState,
                            status = nextStatus,
                            assignment = asg.copy(
                                traveledKm = nextTraveled,
                                elapsedHours = nextElapsed,
                                weatherImpacted = inStorm != null,
                            ),
                        )
                        }
                    }

                    UnitStatus.IDLE, UnitStatus.BROKEN_DOWN -> {
                        if (unit.status == UnitStatus.BROKEN_DOWN) {
                            unit.copy(
                                currentSpeedKmh = 0.0,
                                targetSpeedKmh = 0.0,
                                engineRunning = false,
                                operationalState = OperationalState.BREAKDOWN,
                            )
                        } else if (unit.operationalState == OperationalState.OFFLOADING && unit.phaseTimerHours > 0.0) {
                            val nextPhase = (unit.phaseTimerHours - dtHours).coerceAtLeast(0.0)
                            if (nextPhase <= 0.0) {
                                unit.copy(
                                    operationalState = if (unit.fuelPct < 96.0) OperationalState.REFUELING else OperationalState.STATIONED,
                                    phaseTimerHours = 0.0,
                                    currentSpeedKmh = 0.0,
                                    targetSpeedKmh = 0.0,
                                    engineRunning = false,
                                )
                            } else {
                                unit.copy(
                                    phaseTimerHours = nextPhase,
                                    currentSpeedKmh = 0.0,
                                    targetSpeedKmh = 0.0,
                                    engineRunning = false,
                                )
                            }
                        } else {
                            // Automatic hub turnaround: REFUELING -> RESTING -> STATIONED
                            val nextFuel = (unit.fuelPct + dtHours * 180.0).coerceAtMost(100.0)
                            val recFatigue = (unit.driverFatiguePct - dtHours * 6.5).coerceAtLeast(5.0)
                            val recHos = (unit.drivingHoursSinceRest - dtHours * 1.4).coerceAtLeast(0.0)
                            val nextOpState = VehicleTelemetryPhysics.classifyParkedState(unit, nextFuel)
                            unitDriver?.let { drv -> driversById[drv.id] = drv.copy(fatiguePct = recFatigue) }
                            unit.copy(
                                driverFatiguePct = recFatigue,
                                drivingHoursSinceRest = recHos,
                                fuelPct = nextFuel,
                                currentSpeedKmh = 0.0,
                                targetSpeedKmh = 0.0,
                                engineRunning = false,
                                operationalState = nextOpState,
                            )
                        }
                    }
                }
            }

            // Refresh expiring contracts
            val ownedModes = updatedFleet.map { it.mode }.toSet()
            val ownedEquipment = updatedFleet.map { it.resolvedEquipment }.toSet()
            val refreshedContracts = s.contracts
                .mapNotNull { c ->
                    val nextExp = c.expiresInHours - dtHours
                    if (nextExp <= 0.0) null else c.copy(expiresInHours = nextExp)
                }
                .toMutableList()
            // Refresh expiring contracts for active division & any mode with owned fleet units
            val activeModes = ownedModes + s.activeDivision
            activeModes.forEach { mode ->
                val minTarget = when (mode) {
                    TransportMode.ROAD -> 10
                    TransportMode.SEA -> 8
                    TransportMode.AIR -> 4
                }
                while (refreshedContracts.count { it.mode == mode } < minTarget) {
                    refreshedContracts.add(
                        WorldCatalog.generateContract(
                            idCounter = contractIdCounter++,
                            unlockedHubs = s.unlockedHubCodes,
                            ownedModes = ownedModes,
                            dieselPrice = diesel,
                            jetFuelPrice = jetFuel,
                            preferredMode = mode,
                            openedRoutes = s.openedRoutes,
                            ownedEquipment = ownedEquipment,
                        ),
                    )
                }
            }

            val hadDelivery = deliveries > s.totalDeliveries
            val hadBreakdown = updatedFleet.count { it.status == UnitStatus.BROKEN_DOWN } >
                s.fleet.count { it.status == UnitStatus.BROKEN_DOWN }
            val tickSfx = when {
                hadBreakdown -> GameSfx.REACTION_ALERT to System.nanoTime()
                hadDelivery -> GameSfx.CASH_EARNED to System.nanoTime()
                else -> s.sfxEvent
            }

            // Keep any hitched trailer's location synced with its tractor's current hub
            val unitHubsById = updatedFleet.associate { it.id to it.currentHubCode }
            val updatedTrailers = if (s.trailers.isEmpty()) {
                s.trailers
            } else {
                s.trailers.map { tr ->
                    val uHub = tr.hitchedToUnitId?.let { unitHubsById[it] }
                    if (uHub != null && uHub != tr.currentHubCode) tr.copy(currentHubCode = uHub) else tr
                }
            }

            // Advance live reverse-auction job bids
            val nowMs = System.currentTimeMillis()
            var nextBidWins = s.bidWinsCount
            var bidToast: String? = null
            var nextContractsList: List<ContractOffer> = refreshedContracts
            val survivingAuctions = mutableListOf<JobAuction>()
            for (auc in s.activeAuctions) {
                if (nowMs >= auc.expiresAtMs) {
                    if (auc.currentWinnerId == "player") {
                        nextBidWins += 1
                        val wonContract = BiddingSystem.toWonContract(auc)
                        if (nextContractsList.none { it.id == wonContract.id }) {
                            nextContractsList = listOf(wonContract) + nextContractsList
                        }
                        bidToast = "WON TENDER: ${auc.originCode} → ${auc.destCode} ($${formatCompact(wonContract.basePayout)})"
                        newEvents.add(
                            0,
                            GameEvent(
                                id = eventIdCounter++,
                                day = day,
                                hour = hourFloat.toInt(),
                                title = "BID WON: ${auc.originCode} → ${auc.destCode}",
                                detail = "Added to Jobs board at $${formatCompact(wonContract.basePayout)} • ${auc.cargoName}",
                                severity = EventSeverity.INFO,
                            ),
                        )
                    }
                } else {
                    val timeLeft = auc.expiresAtMs - nowMs
                    var chance = 0.045
                    if (timeLeft < 15_000L) chance = 0.16
                    else if (timeLeft < 45_000L) chance = 0.09
                    if (auc.currentWinnerId == "player") chance += 0.04
                    if (Random.nextDouble() < chance) {
                        val (updatedAuc, outbidPlayer) = BiddingSystem.simulateCompetitorBid(auc, nextBidWins, nowMs)
                        if (updatedAuc != auc && outbidPlayer) {
                            bidToast = "Outbid on ${auc.originCode} → ${auc.destCode} at $${formatCompact(updatedAuc.currentBid)}"
                        }
                        survivingAuctions.add(updatedAuc)
                    } else {
                        survivingAuctions.add(auc)
                    }
                }
            }
            val nextAuctions = BiddingSystem.ensureActiveAuctions(survivingAuctions, nextContractsList, nowMs)

            val nextState = s.copy(
                gameDay = day,
                gameHourFloat = hourFloat,
                cash = cash,
                gold = gold,
                loanDebt = loanDebt,
                loans = loans,
                savingsBalance = savingsBal,
                savingsInterestEarned = savingsIntEarned,
                ledger = ledger,
                dieselPrice = diesel,
                jetFuelPrice = jetFuel,
                dieselHistory = dieselHist,
                netWorthHistory = nwHist,
                totalRevenue = rev,
                totalMaintenanceExpense = maintExp,
                totalPayrollExpense = payExp,
                totalInterestExpense = intExp,
                totalCo2Tons = co2,
                reputationXp = xp,
                totalDeliveries = deliveries,
                onTimeDeliveries = onTimeCount,
                fleet = updatedFleet,
                trailers = updatedTrailers,
                drivers = driversById.values.toList(),
                contracts = nextContractsList,
                activeAuctions = nextAuctions,
                bidWinsCount = nextBidWins,
                storms = storms,
                events = newEvents.take(20),
                floatingPayouts = newPopups,
                hubFuelStorageLiters = updatedHubFuel,
                pendingFuelOrders = stillPendingFuel,
                lastToast = arrivedFuelToast ?: bidToast ?: s.lastToast,
                sfxEvent = tickSfx,
            )

            // Auto-save every 2 simulated hours
            val hourBucket = day * 24 + hourFloat.toInt() / 2
            if (hourBucket != lastSavedHourBucket) {
                lastSavedHourBucket = hourBucket
                saveStore.save(nextState)
            }

            nextState
        }
    }

    fun selectTab(tab: GameTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun continueExistingCompany() {
        val current = _uiState.value
        val nowMs = System.currentTimeMillis()
        val elapsedRealSec = if (current.lastSavedEpochMs > 0L) {
            ((nowMs - current.lastSavedEpochMs) / 1000.0).coerceAtLeast(0.0)
        } else 0.0
        val offlineHours = ((elapsedRealSec * REAL_TIME_MULTIPLIER) / 3600.0).coerceAtMost(72.0)

        _uiState.update { it.copy(showWelcomeScreen = false, lastSavedEpochMs = nowMs) }
        if (offlineHours >= 0.05) {
            // Advance returning company smoothly by real elapsed time × 3
            val steps = (offlineHours / 0.25).toInt().coerceIn(1, 24)
            val stepDt = offlineHours / steps
            repeat(steps) {
                tickSimulation(dtHours = stepDt, prevPopups = emptyList())
            }
            val mins = (elapsedRealSec / 60.0).toInt()
            if (mins >= 1) {
                val hoursAway = String.format(java.util.Locale.US, "%.1f", offlineHours)
                _uiState.update {
                    it.copy(lastToast = "Welcome back! Your fleet stayed active for $hoursAway in-game hours while you were away.")
                }
            }
        }
        saveStore.save(_uiState.value)
    }

    fun openSetupWizard() {
        _uiState.update {
            it.copy(
                showWelcomeScreen = false,
                showSetupWizard = true,
            )
        }
    }

    fun cancelSetupWizard() {
        _uiState.update {
            it.copy(
                showSetupWizard = false,
                showWelcomeScreen = true,
            )
        }
    }

    fun completeSetupWizard(
        companyName: String,
        companyLogoIndex: Int = 0,
        region: WorldRegion = WorldRegion.EUROPE,
        freeHqCode: String,
        destCode: String,
        routeMode: TransportMode,
        starterTemplate: FleetTemplate,
    ) {
        val cleanName = companyName.trim().ifBlank { "Meridian Europe" }.take(28)
        val safeLogoIndex = companyLogoIndex.coerceIn(0, CompanyLogoCatalog.presets.lastIndex)
        val hqHub = WorldCatalog.hubsByCode[freeHqCode] ?: WorldCatalog.hubsByCode.getValue("WAW")
        val destHub = WorldCatalog.hubsByCode[destCode]?.takeIf { it.code != hqHub.code }
            ?: WorldCatalog.activeRegionHubs.first { it.code != hqHub.code }

        // Ensure chosen route mode is physically supported by both terminals
        val safeMode = when (routeMode) {
            TransportMode.SEA -> if (hqHub.supportsSea && destHub.supportsSea) TransportMode.SEA else TransportMode.ROAD
            TransportMode.AIR -> if (hqHub.supportsAir && destHub.supportsAir) TransportMode.AIR else TransportMode.ROAD
            TransportMode.ROAD -> TransportMode.ROAD
        }
        val firstRoute = WorldCatalog.calculateRouteQuote(hqHub.code, destHub.code, safeMode)?.copy(openedDay = 1)
            ?: WorldCatalog.calculateRouteQuote(hqHub.code, destHub.code, TransportMode.ROAD)!!.copy(openedDay = 1)

        val vehicleCost = starterWizardPrice(starterTemplate)
        val founderBonusCash = FOUNDER_BONUS_CASH
        val founderBonusGold = FOUNDER_BONUS_GOLD
        val startingCash = (WIZARD_STARTUP_GRANT - firstRoute.purchaseCost - vehicleCost + founderBonusCash)
            .coerceAtLeast(35_000.0)
        val startingGold = WIZARD_STARTUP_GOLD + founderBonusGold

        saveStore.clear()
        eventIdCounter = 1L
        contractIdCounter = 100L
        unitCounter = 102
        lastSavedHourBucket = -1

        val callPrefix = when (starterTemplate.mode) {
            TransportMode.ROAD -> "MRD"
            TransportMode.SEA -> "VSL"
            TransportMode.AIR -> "CRG"
        }
        val validCargo = WorldCatalog.allowedCargoBetween(hqHub.code, destHub.code)
        val starterProduct = ProductCatalog.pickProduct(
            mode = starterTemplate.mode,
            allowedCategories = validCargo,
            preferredEquipment = starterTemplate.defaultEquipment,
        )
        val starterCargo = starterProduct.category
        val estSpeed = starterTemplate.cruiseSpeedKmh.coerceAtLeast(35.0)
        val estHours = (firstRoute.distanceKm / estSpeed).coerceAtLeast(1.8)
        val estPayout = when (starterTemplate.mode) {
            TransportMode.ROAD -> ((9_500.0 + firstRoute.distanceKm * 6.5) * starterProduct.equipmentType.rateBonus).roundToInt().toDouble()
            TransportMode.SEA -> ((28_000.0 + firstRoute.distanceKm * 18.0) * starterProduct.equipmentType.rateBonus).roundToInt().toDouble()
            TransportMode.AIR -> ((34_000.0 + firstRoute.distanceKm * 22.0) * starterProduct.equipmentType.rateBonus).roundToInt().toDouble()
        }
        val starterPayload = when (starterTemplate.mode) {
            TransportMode.ROAD -> (starterTemplate.payloadTons * 0.85).coerceAtLeast(12.0)
            TransportMode.SEA -> (starterTemplate.payloadTons * 0.78).coerceAtLeast(180.0)
            TransportMode.AIR -> (starterTemplate.payloadTons * 0.80).coerceAtLeast(20.0)
        }
        val starterUnit = FleetUnit(
            id = "unit_starter_1",
            callsign = "$callPrefix-101",
            templateId = starterTemplate.modelId,
            modelName = starterTemplate.modelName,
            mode = starterTemplate.mode,
            payloadTons = starterTemplate.payloadTons,
            cruiseSpeedKmh = starterTemplate.cruiseSpeedKmh,
            fuelBurnPerKm = starterTemplate.fuelBurnPerKm,
            upkeepPerHour = starterTemplate.upkeepPerHour,
            currentHubCode = hqHub.code,
            conditionPct = 100.0,
            odometerKm = 0.0,
            driverName = WorldCatalog.pickDriverName(1),
            driverFatiguePct = 0.0,
            status = UnitStatus.IDLE,
            cargoConfig = starterTemplate.defaultEquipment.name,
            assignment = null,
            purchasePrice = starterTemplate.purchasePrice,
            lifetimeProfit = 0.0,
            deliveriesCompleted = 0,
            chassis = starterTemplate.defaultChassis,
            engine = starterTemplate.defaultEngine,
            cabin = starterTemplate.defaultCabin,
            tank = starterTemplate.defaultTank,
            tire = starterTemplate.defaultTire,
            maxRangeKm = starterTemplate.maxRangeKm,
            plateNumber = if (starterTemplate.mode == TransportMode.ROAD) {
                VehiclePhysics.generatePlateNumber(hqHub.code, 101)
            } else "",
        )

        val starterHubs = setOf(hqHub.code)
        val routes = listOf(firstRoute)
        val ownedModes = setOf(starterTemplate.mode)
        val ownedEquipment = setOf(starterTemplate.defaultEquipment)
        val starterContract = ContractOffer(
            id = "cnt_${contractIdCounter++}",
            originCode = hqHub.code,
            destCode = destHub.code,
            mode = safeMode,
            cargo = starterCargo,
            equipmentType = starterProduct.equipmentType,
            productName = starterProduct.name,
            handlingTag = starterProduct.handlingTag,
            payloadTons = starterPayload,
            distanceKm = firstRoute.distanceKm,
            basePayout = (estPayout * 0.70).roundToInt().toDouble(),
            urgentBonus = (estPayout * 0.70 * 0.18).roundToInt().toDouble(),
            penaltyFee = (estPayout * 0.12).roundToInt().toDouble(),
            slaHours = estHours * starterCargo.urgencyHoursFactor + 2.0,
            expiresInHours = 36.0,
        )
        val initialContracts = (listOf(starterContract) + buildContractsForHubs(starterHubs, ownedModes, 1.62, 0.94, routes, ownedEquipment))
        val starterDriver = DriverSystem.createStarterDriver(starterUnit, seed = 1)
        val syncedStarterUnit = starterUnit.copy(driverId = starterDriver.id, driverName = starterDriver.name)
        val fresh = MeridianUiState(
            companyName = cleanName,
            companyLogoIndex = safeLogoIndex,
            hqHubCode = hqHub.code,
            activeRegion = region,
            activeDivision = starterTemplate.mode,
            hasExistingSave = true,
            showWelcomeScreen = false,
            showSetupWizard = false,
            wizardCompleted = true,
            showWelcomeOverlay = true,
            guideStepIndex = 0,
            lastSavedEpochMs = System.currentTimeMillis(),
            simSpeed = 3,
            cash = startingCash,
            gold = startingGold,
            netWorthHistory = listOf(startingCash.toFloat(), startingCash.toFloat()),
            unlockedHubCodes = starterHubs,
            hubLevels = mapOf(hqHub.code to 1),
            openedRoutes = routes,
            fleet = listOf(syncedStarterUnit),
            drivers = listOf(starterDriver),
            hirePool = DriverSystem.generateHirePool(seed = 1, day = 1),
            contracts = initialContracts,
            events = listOf(
                GameEvent(
                    id = eventIdCounter++,
                    day = 1,
                    hour = 6,
                    title = "$cleanName Launched",
                    detail = "Free HQ: ${hqHub.code} • ${firstRoute.originCode}↔${firstRoute.destCode} open • ${syncedStarterUnit.callsign} ready for dispatch!",
                    severity = EventSeverity.SUCCESS,
                ),
            ),
            lastToast = "Company launched! +$${formatCompact(founderBonusCash)} & +$founderBonusGold Gold bonus — ${syncedStarterUnit.callsign} is ready at ${hqHub.name}.",
        )
        saveStore.save(fresh)
        _uiState.value = fresh
    }

    fun selectCompanyLogo(logoIndex: Int) {
        _uiState.update { s ->
            val safeIdx = logoIndex.coerceIn(0, CompanyLogoCatalog.presets.lastIndex)
            if (s.companyLogoIndex == safeIdx) return@update s
            val preset = CompanyLogoCatalog.forIndex(safeIdx)
            val updated = s.copy(
                companyLogoIndex = safeIdx,
                sfxEvent = GameSfx.TAP_CLICK to System.nanoTime(),
                lastToast = "Company emblem updated to ${preset.name}.",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun renameCompany(newName: String) {
        _uiState.update { s ->
            val cleanName = newName.trim().take(28)
            if (cleanName.length < 2) {
                return@update s.copy(
                    sfxEvent = GameSfx.REACTION_ALERT to System.nanoTime(),
                    lastToast = "Enter at least 2 characters for your company name.",
                )
            }
            if (cleanName == s.companyName) {
                return@update s.copy(
                    sfxEvent = GameSfx.REACTION_ALERT to System.nanoTime(),
                    lastToast = "Choose a different name from your current company name.",
                )
            }
            if (s.gold < COMPANY_RENAME_GOLD_COST) {
                return@update s.copy(
                    sfxEvent = GameSfx.REACTION_ALERT to System.nanoTime(),
                    lastToast = "You need $COMPANY_RENAME_GOLD_COST Gold to rename your company.",
                )
            }
            val updated = s.copy(
                companyName = cleanName,
                gold = s.gold - COMPANY_RENAME_GOLD_COST,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Company Renamed: $cleanName",
                        detail = "Corporate charter updated (-$COMPANY_RENAME_GOLD_COST Gold).",
                        severity = EventSeverity.INFO,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.CASH_EARNED to System.nanoTime(),
                lastToast = "Company renamed to $cleanName (-$COMPANY_RENAME_GOLD_COST Gold).",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun openRoute(originCode: String, destCode: String, mode: TransportMode) {
        _uiState.update { s ->
            if (originCode !in s.unlockedHubCodes) {
                return@update s.copy(lastToast = "Open the $originCode hub first before starting routes from it.")
            }
            val quote = WorldCatalog.calculateRouteQuote(originCode, destCode, mode)
                ?: return@update s.copy(lastToast = "No ${mode.shortLabel.lowercase()} route is available between $originCode and $destCode.")
            val alreadyOpen = s.openedRoutes.any { rt ->
                rt.mode == mode && (
                    (rt.originCode == originCode && rt.destCode == destCode) ||
                        (rt.originCode == destCode && rt.destCode == originCode)
                    )
            }
            if (alreadyOpen) {
                return@update s.copy(lastToast = "The route between $originCode and $destCode is already open.")
            }
            if (s.cash < quote.purchaseCost) {
                return@update s.copy(lastToast = "You need $${formatCompact(quote.purchaseCost)} to open the $originCode → $destCode route.")
            }
            val opened = quote.copy(openedDay = s.gameDay)
            val newRoutes = listOf(opened) + s.openedRoutes
            val ownedModes = s.fleet.map { it.mode }.toSet()
            val ownedEquipment = s.fleet.map { it.resolvedEquipment }.toSet()
            val freshContracts = listOf(
                WorldCatalog.generateContract(contractIdCounter++, s.unlockedHubCodes, ownedModes, s.dieselPrice, s.jetFuelPrice, mode, listOf(opened), ownedEquipment),
                WorldCatalog.generateContract(contractIdCounter++, s.unlockedHubCodes, ownedModes, s.dieselPrice, s.jetFuelPrice, mode, listOf(opened), ownedEquipment),
            )
            val updated = s.copy(
                cash = s.cash - opened.purchaseCost,
                openedRoutes = newRoutes,
                contracts = freshContracts + s.contracts.take(10),
                reputationXp = s.reputationXp + 80,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Route Opened: $originCode ↔ $destCode",
                        detail = "${mode.shortLabel} • ${opened.distanceKm.toInt()} km • ${opened.dailyDemandTons}t/day demand",
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                lastToast = "New route opened between $originCode and $destCode!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun closeRoute(routeId: String) {
        _uiState.update { s ->
            val route = s.openedRoutes.firstOrNull { it.id == routeId } ?: return@update s
            val refund = (route.purchaseCost * 0.45).roundToInt().toDouble()
            val updated = s.copy(
                cash = s.cash + refund,
                openedRoutes = s.openedRoutes.filterNot { it.id == routeId },
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Route Closed: ${route.originCode} ↔ ${route.destCode}",
                        detail = "${route.mode.shortLabel} slot released • Refunded +$${formatCompact(refund)}",
                        severity = EventSeverity.INFO,
                    ),
                ) + s.events).take(20),
                lastToast = "Closed the ${route.originCode} – ${route.destCode} route (+$${formatCompact(refund)} refunded).",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun refreshDispatchBoard(mode: TransportMode, fee: Double = DISPATCH_REFRESH_FEE) {
        _uiState.update { s ->
            if (s.cash < fee) {
                return@update s.copy(lastToast = "You need $${formatCompact(fee)} to refresh available jobs.")
            }
            val ownedModes = s.fleet.map { it.mode }.toSet()
            val ownedEquipment = s.fleet.map { it.resolvedEquipment }.toSet()
            val otherContracts = s.contracts.filterNot { it.mode == mode }
            val fresh = List(if (mode == TransportMode.ROAD) 10 else 8) {
                WorldCatalog.generateContract(
                    idCounter = contractIdCounter++,
                    unlockedHubs = s.unlockedHubCodes,
                    ownedModes = ownedModes,
                    dieselPrice = s.dieselPrice,
                    jetFuelPrice = s.jetFuelPrice,
                    preferredMode = mode,
                    openedRoutes = s.openedRoutes,
                    ownedEquipment = ownedEquipment,
                )
            }
            val updated = s.copy(
                cash = s.cash - fee,
                contracts = fresh + otherContracts,
                lastToast = "Loaded ${fresh.size} new jobs (-$${formatCompact(fee)}).",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun createNewCompany(companyName: String, hqHubCode: String) {
        val hq = WorldCatalog.hubsByCode[hqHubCode]?.code ?: "WAW"
        val dest = WorldCatalog.starterRoutesForHub(hq, TransportMode.ROAD).firstOrNull()?.destCode
            ?: WorldCatalog.activeRegionHubs.first { it.code != hq }.code
        val tpl = WorldCatalog.templates.first { it.modelId == "trk_fh16" }
        completeSetupWizard(companyName, 0, WorldRegion.EUROPE, hq, dest, TransportMode.ROAD, tpl)
    }

    fun dismissWelcomeOverlay() {
        _uiState.update { s ->
            val next = s.copy(
                showWelcomeOverlay = false,
                guideStepIndex = if (s.guideStepIndex < 0) 0 else s.guideStepIndex,
            )
            saveStore.save(next)
            next
        }
    }

    fun advanceGuideStep() {
        _uiState.update { s ->
            var nextIdx = if (s.guideStepIndex >= 3) -1 else s.guideStepIndex + 1
            // Skip Dispatch Board guide step while in Air division (scheduling hidden for planes)
            if (s.activeDivision == TransportMode.AIR && nextIdx == 1) {
                nextIdx = 2
            }
            val nextTab = when (nextIdx) {
                0 -> GameTab.MAP
                1 -> GameTab.CONTRACTS
                2 -> GameTab.FLEET
                else -> s.activeTab
            }
            val next = s.copy(guideStepIndex = nextIdx, activeTab = nextTab)
            saveStore.save(next)
            next
        }
    }

    fun skipGuide() {
        _uiState.update { s ->
            val next = s.copy(showWelcomeOverlay = false, guideStepIndex = -1)
            saveStore.save(next)
            next
        }
    }

    fun replayGuide() {
        _uiState.update { s ->
            val next = s.copy(
                showProfileSheet = false,
                showAchievementsSheet = false,
                showWelcomeOverlay = false,
                activeTab = GameTab.MAP,
                guideStepIndex = 0,
            )
            saveStore.save(next)
            next
        }
    }

    fun selectUnit(unitId: String?) {
        _uiState.update { it.copy(selectedUnitId = unitId) }
    }

    fun openDispatchSheet(contract: ContractOffer?) {
        _uiState.update { it.copy(selectedContractForDispatch = contract) }
    }

    fun setActiveDivision(mode: TransportMode) {
        _uiState.update {
            if (it.activeDivision == mode) return@update it
            val safeTab = if (mode == TransportMode.AIR && it.activeTab == GameTab.CONTRACTS) {
                GameTab.MAP
            } else {
                it.activeTab
            }
            val updated = it.copy(
                activeDivision = mode,
                activeTab = safeTab,
                selectedUnitId = null,
                gpsInspectorUnitId = null,
                selectedContractForDispatch = null,
                selectedManufacturerId = null,
            )
            saveStore.save(updated)
            updated
        }
    }

    fun selectManufacturer(manufacturerId: String?) {
        _uiState.update { it.copy(selectedManufacturerId = manufacturerId) }
    }

    fun setShowProfileSheet(show: Boolean) {
        _uiState.update {
            it.copy(
                showProfileSheet = show,
                showAchievementsSheet = if (!show) false else it.showAchievementsSheet,
            )
        }
    }

    fun setShowAchievementsSheet(show: Boolean) {
        _uiState.update { it.copy(showAchievementsSheet = show) }
    }

    fun openGpsInspector(unitId: String?) {
        _uiState.update {
            it.copy(
                selectedUnitId = unitId ?: it.selectedUnitId,
                gpsInspectorUnitId = unitId,
            )
        }
    }

    fun toggleSound() {
        _uiState.update {
            val next = it.copy(soundEnabled = !it.soundEnabled)
            saveStore.save(next)
            next
        }
    }

    fun toggleMusic() {
        _uiState.update {
            val next = it.copy(musicEnabled = !it.musicEnabled)
            saveStore.save(next)
            next
        }
    }

    fun toggleAmbient() {
        _uiState.update {
            val next = it.copy(ambientEnabled = !it.ambientEnabled)
            saveStore.save(next)
            next
        }
    }

    fun toggleSfx() {
        _uiState.update {
            val next = it.copy(sfxEnabled = !it.sfxEnabled)
            saveStore.save(next)
            next
        }
    }

    fun selectMusicTrack(track: MusicTrack) {
        _uiState.update {
            val next = it.copy(
                selectedMusicTrack = track,
                musicEnabled = true,
                soundEnabled = true,
                sfxEvent = GameSfx.TAP_CLICK to System.nanoTime(),
            )
            saveStore.save(next)
            next
        }
    }

    fun consumeSfxEvent() {
        _uiState.update { it.copy(sfxEvent = null) }
    }

    fun setShowShopSheet(show: Boolean) {
        _uiState.update {
            it.copy(
                showShopSheet = show,
                selectedManufacturerId = if (show) it.selectedManufacturerId else null,
            )
        }
    }

    fun setShowResetConfirm(show: Boolean) {
        _uiState.update { it.copy(showResetConfirm = show) }
    }

    fun dispatchUnit(unitId: String, contract: ContractOffer) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            if (unit.status != UnitStatus.IDLE) return@update s
            if (unit.mode == TransportMode.ROAD && unit.isBobtail) {
                return@update s.copy(
                    lastToast = "${unit.callsign} needs a trailer first. Attach one in the Garage Workshop.",
                )
            }
            val unitRig = unit.resolvedEquipment
            if (!unit.canHaul(contract.equipmentType)) {
                return@update s.copy(
                    lastToast = "${unit.callsign}'s ${unitRig.shortLabel} trailer can't haul ${contract.equipmentType.displayName} cargo. Attach a matching trailer in Garage.",
                )
            }
            val effectiveDistKm = if (unit.mode == TransportMode.ROAD) {
                RealRouteRepository.peekDistanceKm(contract.originCode, contract.destCode) ?: contract.distanceKm
            } else {
                contract.distanceKm
            }
            val fuelCost = WorldCatalog.estimateFuelCost(unit, effectiveDistKm, s.dieselPrice, s.jetFuelPrice)
            val originHub = WorldCatalog.hubsByCode[contract.originCode]
            val handling = originHub?.handlingFee ?: 400.0
            val upfrontCost = fuelCost + handling
            if (s.cash < upfrontCost) {
                return@update s.copy(lastToast = "Not enough cash for fuel and loading ($${formatCompact(upfrontCost)}).")
            }
            val updatedFleet = s.fleet.map {
                if (it.id == unitId) {
                    it.copy(
                        currentHubCode = contract.originCode,
                        status = UnitStatus.EN_ROUTE,
                        operationalState = OperationalState.LOADING,
                        currentSpeedKmh = 0.0,
                        targetSpeedKmh = 0.0,
                        engineRunning = false,
                        fuelPct = 100.0,
                        phaseTimerHours = VehicleTelemetryPhysics.loadingDurationHours(it.mode),
                        assignment = ActiveAssignment(
                            contractId = contract.id,
                            originCode = contract.originCode,
                            destCode = contract.destCode,
                            cargo = contract.cargo,
                            equipmentType = contract.equipmentType,
                            productName = contract.productName,
                            handlingTag = contract.handlingTag,
                            payloadTons = contract.payloadTons,
                            totalDistanceKm = effectiveDistKm,
                            traveledKm = 0.0,
                            payout = contract.basePayout,
                            urgentBonus = contract.urgentBonus,
                            penaltyFee = contract.penaltyFee,
                            elapsedHours = 0.0,
                            slaDeadlineHours = contract.slaHours,
                            fuelCostPaid = upfrontCost,
                        ),
                    )
                } else it
            }
            // Draw refill fuel from the origin hub's Fuel & Oil storage tank
            val originCode = contract.originCode
            val neededLiters = when (unit.mode) {
                TransportMode.ROAD -> (effectiveDistKm * 0.34).coerceIn(120.0, 1200.0)
                TransportMode.SEA -> (effectiveDistKm * 2.2).coerceIn(1500.0, 18000.0)
                TransportMode.AIR -> (effectiveDistKm * 3.1).coerceIn(2000.0, 22000.0)
            }
            val storedAtOrigin = s.hubFuelStoredOf(originCode)
            val drawnFromTank = neededLiters.coerceAtMost(storedAtOrigin)
            val updatedHubFuel = s.hubFuelStorageLiters + (originCode to (storedAtOrigin - drawnFromTank).coerceAtLeast(0.0))
            val tankNote = if (drawnFromTank >= neededLiters * 0.99) {
                "Refueled ${drawnFromTank.toInt()}L from $originCode tank"
            } else {
                "Tank low! Drew ${drawnFromTank.toInt()}L from $originCode, topped up on market"
            }
            val nextCash = s.cash - upfrontCost
            val updated = s.copy(
                cash = nextCash,
                totalFuelExpense = s.totalFuelExpense + fuelCost,
                totalMaintenanceExpense = s.totalMaintenanceExpense + handling,
                ledger = FinanceSystem.appendTransaction(
                    existing = s.ledger,
                    id = ledgerIdCounter++,
                    day = s.gameDay,
                    hour = s.gameHourFloat.toInt(),
                    category = FinanceTxnCategory.FUEL,
                    title = "${unit.callsign} Dispatch Fuel & Fees",
                    detail = "${contract.originCode} → ${contract.destCode}",
                    amount = -upfrontCost,
                    balanceAfter = nextCash,
                    mode = unit.mode,
                ),
                hubFuelStorageLiters = updatedHubFuel,
                fleet = updatedFleet,
                contracts = s.contracts.filterNot { it.id == contract.id },
                selectedContractForDispatch = null,
                selectedUnitId = unitId,
                activeTab = GameTab.MAP,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "${unit.callsign} Dispatched",
                        detail = "${contract.originCode} → ${contract.destCode} • $tankNote",
                        severity = EventSeverity.INFO,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.AIR_BRAKE_DISPATCH to System.nanoTime(),
                lastToast = "${unit.callsign} departing ${contract.originCode} • $tankNote",
            )
            saveStore.save(updated)
            updated
        }
    }

    /**
     * Smoothly updates matching active ROAD assignments and contracts with real OSRM driving
     * distances once fetched, keeping every moving truck at its exact progress ratio (zero jumps!).
     */
    fun syncAssignmentRealDistance(originCode: String, destCode: String, realKm: Double) {
        if (realKm <= 10.0) return
        _uiState.update { s ->
            var changed = false
            val matchesCorridor: (String, String) -> Boolean = { a, b ->
                (a == originCode && b == destCode) || (a == destCode && b == originCode)
            }
            val updatedFleet = s.fleet.map { u ->
                val asg = u.assignment
                if (u.mode == TransportMode.ROAD && asg != null && matchesCorridor(asg.originCode, asg.destCode)) {
                    if (kotlin.math.abs(asg.totalDistanceKm - realKm) > 1.5) {
                        changed = true
                        val ratio = asg.progress.toDouble().coerceIn(0.0, 1.0)
                        u.copy(assignment = asg.copy(totalDistanceKm = realKm, traveledKm = realKm * ratio))
                    } else u
                } else u
            }
            val updatedContracts = s.contracts.map { c ->
                if (c.mode == TransportMode.ROAD && matchesCorridor(c.originCode, c.destCode)) {
                    if (kotlin.math.abs(c.distanceKm - realKm) > 1.5) {
                        changed = true
                        c.copy(distanceKm = realKm)
                    } else c
                } else c
            }
            val updatedRoutes = s.openedRoutes.map { r ->
                if (r.mode == TransportMode.ROAD && matchesCorridor(r.originCode, r.destCode)) {
                    if (kotlin.math.abs(r.distanceKm - realKm) > 1.5) {
                        changed = true
                        r.copy(distanceKm = realKm)
                    } else r
                } else r
            }
            if (!changed) return@update s
            s.copy(fleet = updatedFleet, contracts = updatedContracts, openedRoutes = updatedRoutes)
        }
    }

    fun repairUnit(unitId: String) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            val cost = ((100.0 - unit.conditionPct) * when (unit.mode) {
                TransportMode.ROAD -> 85.0
                TransportMode.SEA -> 280.0
                TransportMode.AIR -> 420.0
            } + if (unit.status == UnitStatus.BROKEN_DOWN) 2200.0 else 400.0).roundToInt().toDouble()
            if (s.cash < cost) {
                return@update s.copy(lastToast = "You need $${formatCompact(cost)} to repair ${unit.callsign}.")
            }
            val updatedFleet = s.fleet.map {
                if (it.id == unitId) {
                    if (it.status == UnitStatus.BROKEN_DOWN && it.assignment != null) {
                        // Roadside repair gets unit back rolling immediately at 88% condition
                        it.copy(conditionPct = 88.0, status = UnitStatus.EN_ROUTE)
                    } else {
                        it.copy(status = UnitStatus.MAINTENANCE, statusTimerHours = 1.6)
                    }
                } else it
            }
            val updated = s.copy(
                cash = s.cash - cost,
                totalMaintenanceExpense = s.totalMaintenanceExpense + cost,
                fleet = updatedFleet,
                lastToast = if (unit.status == UnitStatus.BROKEN_DOWN) {
                    "Roadside crew repaired ${unit.callsign} (-$${formatCompact(cost)})."
                } else {
                    "${unit.callsign} is in the service bay for repairs (-$${formatCompact(cost)})."
                },
            )
            saveStore.save(updated)
            updated
        }
    }

    fun placeJobBid(auctionId: String, bidAmount: Double) {
        _uiState.update { s ->
            val nowMs = System.currentTimeMillis()
            val target = s.activeAuctions.firstOrNull { it.id == auctionId } ?: return@update s
            if (nowMs >= target.expiresAtMs) {
                return@update s.copy(lastToast = "This tender has already closed.")
            }
            if (bidAmount >= target.currentBid) {
                return@update s.copy(lastToast = "Reverse auction: bid must be lower than $${formatCompact(target.currentBid)}.")
            }
            val minFloor = target.startingBid * 0.55
            if (bidAmount < minFloor) {
                return@update s.copy(lastToast = "Bid below operating floor ($${formatCompact(minFloor)}).")
            }
            val entry = BidHistoryItem(
                bidderId = "player",
                bidderName = s.companyName.ifBlank { "Your Company" },
                amount = bidAmount,
                timeEpochMs = nowMs,
            )
            val updatedAuctions = s.activeAuctions.map { a ->
                if (a.id == auctionId) {
                    a.copy(
                        currentBid = bidAmount,
                        currentWinnerId = "player",
                        currentWinnerName = s.companyName.ifBlank { "Your Company" },
                        bidHistory = (listOf(entry) + a.bidHistory).take(10),
                    )
                } else a
            }
            val updated = s.copy(
                activeAuctions = updatedAuctions,
                lastToast = "Placed leading bid $${formatCompact(bidAmount)} on ${target.originCode} → ${target.destCode}",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun restDriver(unitId: String) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            if (unit.status != UnitStatus.IDLE &&
                unit.status != UnitStatus.EN_ROUTE &&
                unit.status != UnitStatus.DELAYED
            ) return@update s
            val isEnRoute = unit.assignment != null
            val restHours = if (isEnRoute) 3.5 else 2.0
            val updatedFleet = s.fleet.map {
                if (it.id == unitId) {
                    it.copy(
                        status = UnitStatus.RESTING,
                        operationalState = OperationalState.RESTING,
                        currentSpeedKmh = 0.0,
                        targetSpeedKmh = 0.0,
                        engineRunning = false,
                        statusTimerHours = restHours,
                    )
                } else {
                    it
                }
            }
            val updated = s.copy(
                fleet = updatedFleet,
                lastToast = if (isEnRoute) {
                    "${unit.driverName} pulled over for a ${restHours}h rest stop."
                } else {
                    "${unit.driverName} is resting before the next trip."
                },
            )
            saveStore.save(updated)
            updated
        }
    }

    fun performCheckA(unitId: String) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            val cost = ((unit.wearPct * when (unit.mode) {
                TransportMode.ROAD -> 95.0
                TransportMode.SEA -> 310.0
                TransportMode.AIR -> 460.0
            }) + 450.0).roundToInt().toDouble()
            if (s.cash < cost) {
                return@update s.copy(lastToast = "You need $${formatCompact(cost)} for maintenance.")
            }
            val next = s.copy(
                cash = s.cash - cost,
                totalMaintenanceExpense = s.totalMaintenanceExpense + cost,
                fleet = s.fleet.map {
                    if (it.id == unitId) {
                        it.copy(
                            conditionPct = 97.5,
                            status = if (it.status == UnitStatus.BROKEN_DOWN && it.assignment != null) UnitStatus.EN_ROUTE else it.status,
                            cumulativeMaintenanceCost = it.cumulativeMaintenanceCost + cost,
                        )
                    } else it
                },
                lastToast = "${unit.callsign} maintenance service complete (-$${formatCompact(cost)}).",
            )
            saveStore.save(next)
            next
        }
    }

    fun performCheckD(unitId: String, useGold: Boolean) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            val goldCost = 15
            val cashCost = (unit.effectivePurchasePrice * 0.095).roundToInt().toDouble()
            if (useGold) {
                if (s.gold < goldCost) {
                    return@update s.copy(lastToast = "You need $goldCost Gold for a full overhaul.")
                }
            } else {
                if (s.cash < cashCost) {
                    return@update s.copy(lastToast = "You need $${formatCompact(cashCost)} for a full overhaul.")
                }
            }
            val next = s.copy(
                cash = if (useGold) s.cash else s.cash - cashCost,
                gold = if (useGold) s.gold - goldCost else s.gold,
                totalMaintenanceExpense = if (useGold) s.totalMaintenanceExpense else s.totalMaintenanceExpense + cashCost,
                fleet = s.fleet.map {
                    if (it.id == unitId) {
                        it.copy(
                            conditionPct = 100.0,
                            ageRating = 1.0,
                            driverFatiguePct = 8.0,
                            status = if (it.status == UnitStatus.BROKEN_DOWN && it.assignment != null) UnitStatus.EN_ROUTE else it.status,
                            cumulativeMaintenanceCost = it.cumulativeMaintenanceCost + if (useGold) 0.0 else cashCost,
                        )
                    } else it
                },
                lastToast = if (useGold) {
                    "${unit.callsign} full overhaul complete (-$goldCost Gold)!"
                } else {
                    "${unit.callsign} full overhaul complete (-$${formatCompact(cashCost)})."
                },
            )
            saveStore.save(next)
            next
        }
    }

    fun sellUnit(unitId: String) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            if (unit.status == UnitStatus.EN_ROUTE || unit.status == UnitStatus.DELAYED) {
                return@update s.copy(lastToast = "Wait until ${unit.callsign} finishes its delivery before selling.")
            }
            if (s.fleet.size <= 1) {
                return@update s.copy(lastToast = "You must keep at least 1 vehicle in your fleet.")
            }
            val salePrice = unit.resaleValue.roundToInt().toDouble()
            // Never lose a trailer when selling its tractor — detach & park it at the hub yard!
            var detachedNote = ""
            val updatedTrailers = if (unit.mode == TransportMode.ROAD && !unit.isBobtail) {
                val existing = s.attachedTrailerFor(unitId)
                if (existing != null) {
                    detachedNote = " Parked ${existing.code} at ${unit.currentHubCode}."
                    s.trailers.map {
                        if (it.id == existing.id) it.copy(hitchedToUnitId = null, currentHubCode = unit.currentHubCode) else it
                    }
                } else {
                    val trId = trailerCounter++
                    val trEq = unit.resolvedEquipment
                    val trCode = "TRL-$trId"
                    val trPrice = RealTrailerCatalog.specFor(trEq)?.trailerPrice ?: trEq.upfitCost
                    detachedNote = " Parked $trCode at ${unit.currentHubCode}."
                    s.trailers + OwnedTrailer(
                        id = "trl_${trId}_${System.currentTimeMillis() % 1000}",
                        code = trCode,
                        equipmentType = trEq,
                        currentHubCode = unit.currentHubCode,
                        conditionPct = 92.0,
                        purchasePrice = trPrice,
                        hitchedToUnitId = null,
                    )
                }
            } else s.trailers

            val updatedDrivers = s.drivers.map { d ->
                if (d.id == unit.driverId || d.assignedUnitId == unitId) {
                    d.copy(assignedUnitId = null)
                } else d
            }
            val nextCash = s.cash + salePrice
            val next = s.copy(
                cash = nextCash,
                ledger = FinanceSystem.appendTransaction(
                    existing = s.ledger,
                    id = ledgerIdCounter++,
                    day = s.gameDay,
                    hour = s.gameHourFloat.toInt(),
                    category = FinanceTxnCategory.FLEET_SALE,
                    title = "Sold ${unit.callsign}",
                    detail = unit.modelName,
                    amount = salePrice,
                    balanceAfter = nextCash,
                    mode = unit.mode,
                ),
                fleet = s.fleet.filterNot { it.id == unitId },
                trailers = updatedTrailers,
                drivers = updatedDrivers,
                selectedUnitId = null,
                gpsInspectorUnitId = if (s.gpsInspectorUnitId == unitId) null else s.gpsInspectorUnitId,
                lastToast = "Sold ${unit.callsign} for $${formatCompact(salePrice)}. Crew moved to reserve bench.$detachedNote",
            )
            saveStore.save(next)
            next
        }
    }

    /** Buy a standalone semi-trailer (no tractor required) and park it in an owned hub's Trailer Yard. */
    fun buyTrailer(
        equipmentType: EquipmentType,
        deliveryHubCode: String,
        financeHalf: Boolean = false,
    ) {
        _uiState.update { s ->
            if (equipmentType.mode != TransportMode.ROAD) {
                return@update s.copy(lastToast = "Trailers are only available for Road trucks.")
            }
            val safeHubCode = deliveryHubCode.takeIf { it in s.unlockedHubCodes }
                ?: s.hqHubCode.takeIf { it in s.unlockedHubCodes }
                ?: s.unlockedHubCodes.firstOrNull()
                ?: "RTM"
            val spec = RealTrailerCatalog.specFor(equipmentType)
            val totalPrice = spec?.trailerPrice ?: equipmentType.upfitCost
            val downPayment = if (financeHalf) (totalPrice * 0.5).roundToInt().toDouble() else totalPrice
            val financedAmount = if (financeHalf) totalPrice - downPayment else 0.0
            if (s.cash < downPayment) {
                return@update s.copy(
                    lastToast = "You need $${formatCompact(downPayment)} to buy this trailer.",
                )
            }
            if (financeHalf && s.loanDebt + financedAmount > s.creditLimit) {
                return@update s.copy(
                    lastToast = "Not enough credit available to finance this trailer.",
                )
            }
            val trNum = trailerCounter++
            val newTrailer = OwnedTrailer(
                id = "trl_${trNum}_${System.currentTimeMillis() % 1000}",
                code = "TRL-$trNum",
                equipmentType = equipmentType,
                currentHubCode = safeHubCode,
                conditionPct = 100.0,
                purchasePrice = totalPrice,
                hitchedToUnitId = null,
            )
            val hubLabel = WorldCatalog.hubsByCode[safeHubCode]?.let { "${it.name} (${it.code})" } ?: safeHubCode
            val ownedModes = s.fleet.map { it.mode }.toSet().ifEmpty { setOf(TransportMode.ROAD) }
            val ownedEq = s.fleet.map { it.resolvedEquipment }.toSet() + equipmentType
            val freshContract = WorldCatalog.generateContract(
                idCounter = contractIdCounter++,
                unlockedHubs = s.unlockedHubCodes,
                ownedModes = ownedModes,
                dieselPrice = s.dieselPrice,
                jetFuelPrice = s.jetFuelPrice,
                preferredMode = TransportMode.ROAD,
                openedRoutes = s.openedRoutes,
                ownedEquipment = ownedEq,
            )
            val nextLoans = if (financeHalf && financedAmount > 0.0) {
                val offer = BankCatalog.offerById("continental_trust")
                s.loans + LoanFacility(
                    id = "ln_trl_${loanIdCounter++}",
                    bankId = offer.id,
                    bankName = offer.name,
                    originalPrincipal = financedAmount,
                    remainingBalance = financedAmount,
                    dailyRatePct = offer.dailyRatePct,
                    originationDay = s.gameDay,
                    termDays = 14,
                    daysRemaining = 14,
                    autoPayEnabled = true,
                )
            } else s.loans
            val nextCash = s.cash - downPayment
            val updated = s.copy(
                cash = nextCash,
                loans = nextLoans,
                loanDebt = nextLoans.sumOf { it.remainingBalance },
                totalCapexExpense = s.totalCapexExpense + totalPrice,
                ledger = FinanceSystem.appendTransaction(
                    existing = s.ledger,
                    id = ledgerIdCounter++,
                    day = s.gameDay,
                    hour = s.gameHourFloat.toInt(),
                    category = FinanceTxnCategory.FLEET_PURCHASE,
                    title = "Trailer ${newTrailer.code}",
                    detail = "${equipmentType.shortLabel} at $safeHubCode",
                    amount = -downPayment,
                    balanceAfter = nextCash,
                    mode = TransportMode.ROAD,
                ),
                trailers = s.trailers + newTrailer,
                contracts = listOf(freshContract) + s.contracts,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Trailer Purchased: ${newTrailer.code}",
                        detail = "${equipmentType.displayName} parked at $hubLabel yard (-$${formatCompact(downPayment)}).",
                        severity = EventSeverity.INFO,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.AIR_BRAKE_DISPATCH to System.nanoTime(),
                lastToast = "New ${equipmentType.shortLabel} trailer (${newTrailer.code}) delivered to $safeHubCode!",
            )
            saveStore.save(updated)
            updated
        }
    }

    /** Detach a truck's current trailer into the hub's Trailer Yard so the tractor runs bobtail. */
    fun detachTrailer(unitId: String) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            if (unit.mode != TransportMode.ROAD) return@update s
            if (unit.status == UnitStatus.EN_ROUTE || unit.status == UnitStatus.DELAYED) {
                return@update s.copy(lastToast = "Finish the current delivery before detaching ${unit.callsign}'s trailer.")
            }
            if (unit.isBobtail) {
                return@update s.copy(lastToast = "${unit.callsign} doesn't have a trailer attached.")
            }
            val existing = s.attachedTrailerFor(unitId)
            val detachedCode: String
            val updatedTrailers = if (existing != null) {
                detachedCode = existing.code
                s.trailers.map {
                    if (it.id == existing.id) it.copy(hitchedToUnitId = null, currentHubCode = unit.currentHubCode) else it
                }
            } else {
                // Materialize legacy unit's trailer cleanly into the Trailer Yard so nothing is lost
                val trNum = trailerCounter++
                detachedCode = "TRL-$trNum"
                val trEq = unit.resolvedEquipment
                val trPrice = RealTrailerCatalog.specFor(trEq)?.trailerPrice ?: trEq.upfitCost
                s.trailers + OwnedTrailer(
                    id = "trl_${trNum}_${System.currentTimeMillis() % 1000}",
                    code = detachedCode,
                    equipmentType = trEq,
                    currentHubCode = unit.currentHubCode,
                    conditionPct = 95.0,
                    purchasePrice = trPrice,
                    hitchedToUnitId = null,
                )
            }
            val updatedFleet = s.fleet.map {
                if (it.id == unitId) it.copy(isBobtail = true) else it
            }
            val updated = s.copy(
                fleet = updatedFleet,
                trailers = updatedTrailers,
                sfxEvent = GameSfx.AIR_BRAKE_DISPATCH to System.nanoTime(),
                lastToast = "Parked $detachedCode at ${unit.currentHubCode}. ${unit.callsign} now has no trailer.",
            )
            saveStore.save(updated)
            updated
        }
    }

    /** Hitch a spare owned trailer from the Trailer Yard onto an idle road tractor. */
    fun attachTrailer(unitId: String, trailerId: String) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            val trailer = s.trailers.firstOrNull { it.id == trailerId } ?: return@update s
            if (unit.mode != TransportMode.ROAD) return@update s
            if (unit.status == UnitStatus.EN_ROUTE || unit.status == UnitStatus.DELAYED) {
                return@update s.copy(lastToast = "Wait until ${unit.callsign} finishes its trip before attaching a trailer.")
            }
            if (trailer.hitchedToUnitId != null && trailer.hitchedToUnitId != unitId) {
                return@update s.copy(lastToast = "${trailer.code} is already attached to another truck.")
            }
            val transferFee = if (trailer.currentHubCode != unit.currentHubCode) {
                val distKm = WorldCatalog.distanceKm(trailer.currentHubCode, unit.currentHubCode)
                (distKm * 0.75).roundToInt().toDouble().coerceIn(350.0, 2_500.0)
            } else 0.0
            if (s.cash < transferFee) {
                return@update s.copy(
                    lastToast = "You need $${formatCompact(transferFee)} to move ${trailer.code} to ${unit.currentHubCode}.",
                )
            }

            // Safely park the truck's previous trailer (if any) at its current hub
            var nextTrailers = s.trailers
            if (!unit.isBobtail) {
                val prev = s.attachedTrailerFor(unitId)
                if (prev != null && prev.id != trailerId) {
                    nextTrailers = nextTrailers.map {
                        if (it.id == prev.id) it.copy(hitchedToUnitId = null, currentHubCode = unit.currentHubCode) else it
                    }
                } else if (prev == null) {
                    val trNum = trailerCounter++
                    val prevEq = unit.resolvedEquipment
                    nextTrailers = nextTrailers + OwnedTrailer(
                        id = "trl_${trNum}_${System.currentTimeMillis() % 1000}",
                        code = "TRL-$trNum",
                        equipmentType = prevEq,
                        currentHubCode = unit.currentHubCode,
                        conditionPct = 95.0,
                        purchasePrice = RealTrailerCatalog.specFor(prevEq)?.trailerPrice ?: prevEq.upfitCost,
                        hitchedToUnitId = null,
                    )
                }
            }
            nextTrailers = nextTrailers.map {
                if (it.id == trailerId) it.copy(hitchedToUnitId = unitId, currentHubCode = unit.currentHubCode) else it
            }

            val tpl = WorldCatalog.templates.firstOrNull { it.modelId == unit.templateId }
            val nextCfg = TruckBuildConfig(
                equipmentType = trailer.equipmentType,
                chassis = unit.chassis,
                engine = unit.engine,
                cabin = unit.cabin,
                tank = unit.tank,
                tire = unit.tire,
                liveryIndex = unit.liveryIndex,
                plateNumber = unit.plateNumber,
            )
            val specs = tpl?.let { VehiclePhysics.compute(it, nextCfg) }
            val updatedFleet = s.fleet.map {
                if (it.id == unitId) {
                    it.copy(
                        isBobtail = false,
                        cargoConfig = trailer.equipmentType.name,
                        payloadTons = specs?.payloadTons ?: it.payloadTons,
                        cruiseSpeedKmh = specs?.cruiseSpeedKmh ?: it.cruiseSpeedKmh,
                        fuelBurnPerKm = specs?.fuelBurnPerKm ?: it.fuelBurnPerKm,
                        maxRangeKm = specs?.maxRangeKm ?: it.maxRangeKm,
                        upkeepPerHour = specs?.upkeepPerHour ?: it.upkeepPerHour,
                    )
                } else it
            }

            val feeNote = if (transferFee > 0.0) " (move fee -$${formatCompact(transferFee)})" else ""
            val updated = s.copy(
                cash = s.cash - transferFee,
                totalMaintenanceExpense = s.totalMaintenanceExpense + transferFee,
                fleet = updatedFleet,
                trailers = nextTrailers,
                sfxEvent = GameSfx.WRENCH_INSTALL to System.nanoTime(),
                lastToast = "Attached ${trailer.code} to ${unit.callsign}$feeNote.",
            )
            saveStore.save(updated)
            updated
        }
    }

    /** Sell a spare (unhitched) trailer from the Trailer Yard. */
    fun sellTrailer(trailerId: String) {
        _uiState.update { s ->
            val trailer = s.trailers.firstOrNull { it.id == trailerId } ?: return@update s
            if (trailer.hitchedToUnitId != null) {
                return@update s.copy(lastToast = "Detach ${trailer.code} from its truck before selling it.")
            }
            val salePrice = trailer.resaleValue.roundToInt().toDouble()
            val updated = s.copy(
                cash = s.cash + salePrice,
                trailers = s.trailers.filterNot { it.id == trailerId },
                sfxEvent = GameSfx.CASH_EARNED to System.nanoTime(),
                lastToast = "Sold ${trailer.code} for $${formatCompact(salePrice)}.",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun updateUnitMechanics(unitId: String, config: TruckBuildConfig) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            val tpl = WorldCatalog.templates.firstOrNull { it.modelId == unit.templateId }
            val safeEq = if (config.equipmentType.mode == unit.mode) config.equipmentType else unit.resolvedEquipment
            val currentEq = unit.resolvedEquipment
            val normalizedPlate = if (unit.mode == TransportMode.ROAD) {
                VehiclePhysics.normalizePlate(config.plateNumber).ifBlank { unit.displayPlate }
            } else unit.plateNumber

            val onlyVisualLiveryChange = safeEq == currentEq &&
                (unit.mode != TransportMode.ROAD || (
                    config.chassis == unit.chassis &&
                        config.engine == unit.engine &&
                        config.cabin == unit.cabin &&
                        config.tank == unit.tank &&
                        config.tire == unit.tire &&
                        normalizedPlate == unit.plateNumber
                    ))

            if (!onlyVisualLiveryChange && (unit.status == UnitStatus.EN_ROUTE || unit.status == UnitStatus.DELAYED)) {
                return@update s.copy(lastToast = "Wait until ${unit.callsign} arrives before upgrading parts.")
            }

            val totalCost = VehiclePhysics.workshopSwapCost(
                unit = unit,
                next = config.copy(equipmentType = safeEq, plateNumber = normalizedPlate),
            )
            if (s.cash < totalCost) {
                return@update s.copy(
                    lastToast = "You need $${formatCompact(totalCost)} to upgrade ${unit.callsign}.",
                )
            }

            val computed = if (tpl != null && unit.mode == TransportMode.ROAD) {
                VehiclePhysics.compute(tpl, config.copy(equipmentType = safeEq))
            } else null

            val nextPayload = computed?.payloadTons ?: run {
                val basePayload = tpl?.payloadTons ?: unit.payloadTons
                val baseMult = (tpl?.defaultEquipment?.payloadMultiplier ?: 1.0).coerceAtLeast(0.5)
                ((basePayload * (safeEq.payloadMultiplier / baseMult))).roundToInt().toDouble()
            }
            val nextSpeed = computed?.cruiseSpeedKmh ?: unit.cruiseSpeedKmh
            val nextBurn = computed?.fuelBurnPerKm ?: unit.fuelBurnPerKm
            val nextRange = computed?.maxRangeKm ?: unit.maxRangeKm
            val nextUpkeep = computed?.upkeepPerHour ?: unit.upkeepPerHour

            val changingTrailer = unit.mode == TransportMode.ROAD && safeEq != currentEq
            val updatedFleet = s.fleet.map {
                if (it.id == unitId) {
                    it.copy(
                        liveryIndex = config.liveryIndex.coerceIn(0, 7),
                        cargoConfig = safeEq.name,
                        isBobtail = if (changingTrailer) false else it.isBobtail,
                        payloadTons = nextPayload,
                        cruiseSpeedKmh = nextSpeed,
                        fuelBurnPerKm = nextBurn,
                        maxRangeKm = nextRange,
                        upkeepPerHour = nextUpkeep,
                        chassis = if (unit.mode == TransportMode.ROAD) config.chassis else it.chassis,
                        engine = if (unit.mode == TransportMode.ROAD) config.engine else it.engine,
                        cabin = if (unit.mode == TransportMode.ROAD) config.cabin else it.cabin,
                        tank = if (unit.mode == TransportMode.ROAD) config.tank else it.tank,
                        tire = if (unit.mode == TransportMode.ROAD) config.tire else it.tire,
                        plateNumber = if (unit.mode == TransportMode.ROAD) normalizedPlate else it.plateNumber,
                        cumulativeMaintenanceCost = it.cumulativeMaintenanceCost + totalCost,
                    )
                } else it
            }

            val updatedTrailers = if (changingTrailer) {
                val parked = s.trailers.map { tr ->
                    if (tr.hitchedToUnitId == unitId) {
                        tr.copy(hitchedToUnitId = null, currentHubCode = unit.currentHubCode)
                    } else tr
                }
                val trNum = trailerCounter++
                val newTrailer = OwnedTrailer(
                    id = "trl_${trNum}_${System.currentTimeMillis() % 1000}",
                    code = "TRL-$trNum",
                    equipmentType = safeEq,
                    currentHubCode = unit.currentHubCode,
                    conditionPct = 100.0,
                    purchasePrice = RealTrailerCatalog.specFor(safeEq)?.trailerPrice ?: safeEq.upfitCost,
                    hitchedToUnitId = unitId,
                )
                parked + newTrailer
            } else s.trailers

            val updatedContracts = if (safeEq != currentEq) {
                val ownedModes = updatedFleet.map { it.mode }.toSet()
                val ownedEquipment = updatedFleet.map { it.resolvedEquipment }.toSet()
                val bonusOffer = WorldCatalog.generateContract(
                    idCounter = contractIdCounter++,
                    unlockedHubs = s.unlockedHubCodes,
                    ownedModes = ownedModes,
                    dieselPrice = s.dieselPrice,
                    jetFuelPrice = s.jetFuelPrice,
                    preferredMode = unit.mode,
                    openedRoutes = s.openedRoutes,
                    ownedEquipment = setOf(safeEq) + ownedEquipment,
                )
                listOf(bonusOffer) + s.contracts.take(22)
            } else s.contracts

            val toastMsg = if (totalCost <= 0.0) {
                "Updated ${unit.callsign}'s paint color."
            } else {
                "Upgraded ${unit.callsign} (-$${formatCompact(totalCost)})."
            }
            val next = s.copy(
                cash = s.cash - totalCost,
                totalMaintenanceExpense = s.totalMaintenanceExpense + totalCost,
                fleet = updatedFleet,
                trailers = updatedTrailers,
                contracts = updatedContracts,
                events = if (totalCost > 0.0) {
                    (listOf(
                        GameEvent(
                            id = eventIdCounter++,
                            day = s.gameDay,
                            hour = s.gameHourFloat.toInt(),
                            title = "Workshop Refit: ${unit.callsign}",
                            detail = "${config.chassis.shortLabel} • ${config.engine.shortLabel} • ${safeEq.shortLabel} • Plate $normalizedPlate (-$${formatCompact(totalCost)})",
                            severity = EventSeverity.INFO,
                        ),
                    ) + s.events).take(20)
                } else s.events,
                sfxEvent = (if (totalCost > 0.0) GameSfx.WRENCH_INSTALL else GameSfx.TAP_CLICK) to System.nanoTime(),
                lastToast = toastMsg,
            )
            saveStore.save(next)
            next
        }
    }

    fun updateUnitLivery(unitId: String, liveryIndex: Int) {
        _uiState.update { s ->
            val next = s.copy(
                fleet = s.fleet.map {
                    if (it.id == unitId) it.copy(liveryIndex = liveryIndex.coerceIn(0, 7)) else it
                },
                lastToast = "Cab paint updated!",
            )
            saveStore.save(next)
            next
        }
    }

    fun updateUnitCargoConfig(unitId: String, config: String) {
        val unit = _uiState.value.fleet.firstOrNull { it.id == unitId } ?: return
        val newEq = EquipmentType.resolveFromConfig(config, unit.mode, unit.templateId)
        updateUnitMechanics(
            unitId = unitId,
            config = TruckBuildConfig(
                equipmentType = newEq,
                chassis = unit.chassis,
                engine = unit.engine,
                cabin = unit.cabin,
                tank = unit.tank,
                tire = unit.tire,
                liveryIndex = unit.liveryIndex,
                plateNumber = unit.plateNumber,
            ),
        )
    }

    fun buyVehicle(template: FleetTemplate, financeHalf: Boolean = false) {
        val current = _uiState.value
        val defaultHub = current.hqHubCode.takeIf { it in current.unlockedHubCodes }
            ?: current.unlockedHubCodes.firstOrNull()
            ?: "RTM"
        buyConfiguredVehicle(
            template = template,
            buildConfig = VehiclePhysics.defaultConfigFor(template),
            deliveryHubCode = defaultHub,
            financeHalf = financeHalf,
        )
    }

    fun buyConfiguredVehicle(
        template: FleetTemplate,
        buildConfig: TruckBuildConfig,
        deliveryHubCode: String,
        financeHalf: Boolean = false,
    ) {
        _uiState.update { s ->
            if (s.reputationLevel < template.minReputation) {
                return@update s.copy(lastToast = "Reach Company Level ${template.minReputation} to unlock this vehicle.")
            }
            val safeHubCode = deliveryHubCode.takeIf { it in s.unlockedHubCodes }
                ?: s.hqHubCode.takeIf { it in s.unlockedHubCodes }
                ?: s.unlockedHubCodes.firstOrNull()
                ?: "RTM"
            val deliveryHub = WorldCatalog.hubsByCode[safeHubCode]
            val safeEquipment = if (buildConfig.equipmentType.mode == template.mode) {
                buildConfig.equipmentType
            } else {
                template.defaultEquipment
            }
            val normalizedCfg = buildConfig.copy(equipmentType = safeEquipment)
            val specs = VehiclePhysics.compute(template, normalizedCfg)

            val totalPrice = specs.totalPurchasePrice
            val downPayment = if (financeHalf) (totalPrice * 0.5).roundToInt().toDouble() else totalPrice
            val financedAmount = if (financeHalf) totalPrice - downPayment else 0.0
            if (s.cash < downPayment) {
                return@update s.copy(
                    lastToast = if (financeHalf) {
                        "You need $${formatCompact(downPayment)} for the down payment."
                    } else {
                        "You need $${formatCompact(totalPrice)} to buy this vehicle."
                    },
                )
            }
            if (financeHalf && s.loanDebt + financedAmount > s.creditLimit) {
                return@update s.copy(
                    lastToast = "Not enough credit available to finance this purchase.",
                )
            }
            val callPrefix = when (template.mode) {
                TransportMode.ROAD -> "MRD"
                TransportMode.SEA -> "VSL"
                TransportMode.AIR -> "CRG"
            }
            val idNum = unitCounter++
            val generatedPlate = if (template.mode == TransportMode.ROAD) {
                VehiclePhysics.normalizePlate(normalizedCfg.plateNumber)
                    .ifBlank { VehiclePhysics.generatePlateNumber(safeHubCode, idNum) }
            } else ""

            val customModelLabel = if (template.mode == TransportMode.ROAD) {
                "${template.modelName.substringBefore(" •")} • ${normalizedCfg.engine.shortLabel}"
            } else template.modelName

            val unitBaseId = "unit_${idNum}_${System.currentTimeMillis() % 1000}"
            val assignedBench = s.benchDrivers.firstOrNull()
            val newUnitDraft = FleetUnit(
                id = unitBaseId,
                callsign = "$callPrefix-$idNum",
                templateId = template.modelId,
                modelName = customModelLabel,
                mode = template.mode,
                payloadTons = specs.payloadTons,
                cruiseSpeedKmh = specs.cruiseSpeedKmh,
                fuelBurnPerKm = specs.fuelBurnPerKm,
                upkeepPerHour = specs.upkeepPerHour,
                currentHubCode = safeHubCode,
                driverId = assignedBench?.id ?: "",
                driverName = assignedBench?.name ?: WorldCatalog.pickDriverName(idNum),
                driverFatiguePct = assignedBench?.fatiguePct ?: 10.0,
                purchasePrice = totalPrice,
                liveryIndex = normalizedCfg.liveryIndex.coerceIn(0, 7),
                cargoConfig = safeEquipment.name,
                chassis = if (template.mode == TransportMode.ROAD) normalizedCfg.chassis else template.defaultChassis,
                engine = if (template.mode == TransportMode.ROAD) normalizedCfg.engine else template.defaultEngine,
                cabin = if (template.mode == TransportMode.ROAD) normalizedCfg.cabin else template.defaultCabin,
                tank = if (template.mode == TransportMode.ROAD) normalizedCfg.tank else template.defaultTank,
                tire = if (template.mode == TransportMode.ROAD) normalizedCfg.tire else template.defaultTire,
                maxRangeKm = specs.maxRangeKm,
                plateNumber = generatedPlate,
                isGovRegistered = false,
            )
            val (newUnit, nextDrivers) = if (assignedBench != null) {
                newUnitDraft to s.drivers.map { d ->
                    if (d.id == assignedBench.id) d.copy(assignedUnitId = newUnitDraft.id) else d
                }
            } else {
                val createdDrv = DriverSystem.createStarterDriver(newUnitDraft, seed = idNum)
                newUnitDraft.copy(driverId = createdDrv.id, driverName = createdDrv.name) to (s.drivers + createdDrv)
            }
            val newFleet = s.fleet + newUnit
            val nextTrailers = if (template.mode == TransportMode.ROAD) {
                val trNum = trailerCounter++
                val trPrice = RealTrailerCatalog.specFor(safeEquipment)?.trailerPrice ?: safeEquipment.upfitCost
                s.trailers + OwnedTrailer(
                    id = "trl_${trNum}_${System.currentTimeMillis() % 1000}",
                    code = "TRL-$trNum",
                    equipmentType = safeEquipment,
                    currentHubCode = safeHubCode,
                    conditionPct = 100.0,
                    purchasePrice = trPrice,
                    hitchedToUnitId = newUnit.id,
                )
            } else s.trailers
            val ownedModes = newFleet.map { it.mode }.toSet()
            val ownedEquipment = newFleet.map { it.resolvedEquipment }.toSet()
            // Inject a matching contract immediately so player can dispatch right away from delivery hub
            val freshContract = WorldCatalog.generateContract(
                idCounter = contractIdCounter++,
                unlockedHubs = s.unlockedHubCodes,
                ownedModes = ownedModes,
                dieselPrice = s.dieselPrice,
                jetFuelPrice = s.jetFuelPrice,
                preferredMode = template.mode,
                openedRoutes = s.openedRoutes,
                ownedEquipment = setOf(safeEquipment) + ownedEquipment,
            )
            val hubLabel = deliveryHub?.let { "${it.name} (${it.code})" } ?: safeHubCode
            val rigTag = if (template.mode == TransportMode.ROAD) {
                "${normalizedCfg.chassis.shortLabel} • ${normalizedCfg.engine.shortLabel} • ${safeEquipment.shortLabel}"
            } else {
                safeEquipment.shortLabel
            }
            val purchaseDetail = if (financeHalf) {
                "Delivered ${newUnit.callsign} [$rigTag] to $hubLabel — $${formatCompact(downPayment)} down + $${formatCompact(financedAmount)} financed."
            } else {
                "Delivered ${newUnit.callsign} [$rigTag] to $hubLabel ($${formatCompact(totalPrice)})."
            }
            val nextLoans = if (financeHalf && financedAmount > 0.0) {
                val offer = BankCatalog.offerById("continental_trust")
                s.loans + LoanFacility(
                    id = "ln_veh_${loanIdCounter++}",
                    bankId = offer.id,
                    bankName = offer.name,
                    originalPrincipal = financedAmount,
                    remainingBalance = financedAmount,
                    dailyRatePct = offer.dailyRatePct,
                    originationDay = s.gameDay,
                    termDays = 14,
                    daysRemaining = 14,
                    autoPayEnabled = true,
                )
            } else s.loans
            val nextCash = s.cash - downPayment
            val updated = s.copy(
                cash = nextCash,
                loans = nextLoans,
                loanDebt = nextLoans.sumOf { it.remainingBalance },
                totalCapexExpense = s.totalCapexExpense + totalPrice,
                ledger = FinanceSystem.appendTransaction(
                    existing = s.ledger,
                    id = ledgerIdCounter++,
                    day = s.gameDay,
                    hour = s.gameHourFloat.toInt(),
                    category = FinanceTxnCategory.FLEET_PURCHASE,
                    title = "Bought ${newUnit.callsign}",
                    detail = "${template.modelName}${if (financeHalf) " (50% Financed)" else ""}",
                    amount = -downPayment,
                    balanceAfter = nextCash,
                    mode = template.mode,
                ),
                activeDivision = template.mode,
                fleet = newFleet,
                trailers = nextTrailers,
                drivers = nextDrivers,
                contracts = listOf(freshContract) + s.contracts,
                showShopSheet = false,
                selectedManufacturerId = null,
                selectedUnitId = newUnit.id,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Delivered to $safeHubCode: ${newUnit.callsign}",
                        detail = purchaseDetail,
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.REACTION_POSITIVE to System.nanoTime(),
                lastToast = "${newUnit.callsign} has been delivered to $hubLabel!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun unlockHub(hub: Hub) {
        _uiState.update { s ->
            if (hub.code in s.unlockedHubCodes) return@update s
            if (s.cash < hub.unlockCost) {
                return@update s.copy(lastToast = "You need $${formatCompact(hub.unlockCost)} to open ${hub.name}.")
            }
            val newHubs = s.unlockedHubCodes + hub.code
            val ownedModes = s.fleet.map { it.mode }.toSet()
            val ownedEquipment = s.fleet.map { it.resolvedEquipment }.toSet()
            val bonusContracts = listOf(
                WorldCatalog.generateContract(contractIdCounter++, newHubs, ownedModes, s.dieselPrice, s.jetFuelPrice, s.activeDivision, s.openedRoutes, ownedEquipment),
                WorldCatalog.generateContract(contractIdCounter++, newHubs, ownedModes, s.dieselPrice, s.jetFuelPrice, s.activeDivision, s.openedRoutes, ownedEquipment),
            )
            val nextCash = s.cash - hub.unlockCost
            val updated = s.copy(
                cash = nextCash,
                totalCapexExpense = s.totalCapexExpense + hub.unlockCost,
                ledger = FinanceSystem.appendTransaction(
                    existing = s.ledger,
                    id = ledgerIdCounter++,
                    day = s.gameDay,
                    hour = s.gameHourFloat.toInt(),
                    category = FinanceTxnCategory.HUB_ROUTE,
                    title = "Opened Hub ${hub.code}",
                    detail = hub.name,
                    amount = -hub.unlockCost,
                    balanceAfter = nextCash,
                    mode = s.activeDivision,
                ),
                gold = s.gold + 10,
                unlockedHubCodes = newHubs,
                hubLevels = s.hubLevels + (hub.code to 1),
                contracts = bonusContracts + s.contracts.take(8),
                reputationXp = s.reputationXp + 180,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Hub Opened: ${hub.name} (${hub.code})",
                        detail = "Global intermodal corridors unlocked!",
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.REACTION_POSITIVE to System.nanoTime(),
                lastToast = "Opened the ${hub.name} hub!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun buyHubFuel(hub: Hub, liters: Double) {
        _uiState.update { s ->
            if (hub.code !in s.unlockedHubCodes) return@update s
            val capacity = s.hubFuelCapacityOf(hub.code)
            val current = s.hubFuelStoredOf(hub.code)
            val pendingForHub = s.pendingFuelOrders.filter { it.hubCode == hub.code }.sumOf { it.liters }
            val space = (capacity - current - pendingForHub).coerceAtLeast(0.0)
            val addLiters = liters.coerceAtMost(space)
            if (addLiters <= 1.0) {
                return@update s.copy(
                    lastToast = if (pendingForHub > 0.0) {
                        "${hub.code} has ${pendingForHub.toInt()}L fuel tanker already en route."
                    } else {
                        "${hub.code} fuel storage tank is already full."
                    },
                )
            }
            val cityPrice = dynamicCityFuelPrice(hub, s.gameDay, s.dieselPrice)
            val discountPct = fuelBulkDiscountPct(addLiters)
            val cost = addLiters * cityPrice * (1.0 - discountPct / 100.0)
            if (s.cash < cost) {
                return@update s.copy(
                    sfxEvent = GameSfx.REACTION_ALERT to System.nanoTime(),
                    lastToast = "Need $${formatCompact(cost)} to order ${addLiters.toInt()}L fuel.",
                )
            }
            // Realistic tanker transit delay: 25s base + 1s per 1,000L ordered
            val delaySec = 25L + (addLiters / 1_000.0).toLong().coerceIn(5L, 60L)
            val order = PendingFuelOrder(
                id = "fuel_${hub.code}_${System.currentTimeMillis()}",
                hubCode = hub.code,
                liters = addLiters,
                costPaid = cost,
                discountPct = discountPct,
                arrivalEpochMs = System.currentTimeMillis() + delaySec * 1_000L,
            )
            val updated = s.copy(
                cash = s.cash - cost,
                totalFuelExpense = s.totalFuelExpense + cost,
                pendingFuelOrders = s.pendingFuelOrders + order,
                sfxEvent = GameSfx.CASH_EARNED to System.nanoTime(),
                lastToast = "Ordered ${addLiters.toInt()}L tanker for ${hub.code} (-$discountPct% bulk) • ETA ${delaySec}s.",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun roadsideRefuelUnit(unitId: String) {
        _uiState.update { s ->
            val unit = s.fleet.find { it.id == unitId } ?: return@update s
            val (liters, cost) = DotAndRoadsideSystem.estimateRoadsideRefuelCost(
                unit = unit,
                dieselPrice = s.dieselPrice,
                jetFuelPrice = s.jetFuelPrice,
            )
            if (liters <= 5.0) {
                return@update s.copy(lastToast = "${unit.callsign} tank is already sufficiently full.")
            }
            if (s.cash < cost) {
                return@update s.copy(
                    sfxEvent = GameSfx.REACTION_ALERT to System.nanoTime(),
                    lastToast = "Need $${formatCompact(cost)} for emergency roadside refuel.",
                )
            }
            val updatedFleet = s.fleet.map {
                if (it.id == unitId) {
                    val resume = it.assignment != null && it.fuelPct <= 1.0 && it.status == UnitStatus.BROKEN_DOWN
                    it.copy(
                        fuelPct = 85.0,
                        status = if (resume) UnitStatus.EN_ROUTE else it.status,
                        operationalState = if (resume) OperationalState.DEPARTING else it.operationalState,
                        engineRunning = if (resume) true else it.engineRunning,
                    )
                } else it
            }
            val updated = s.copy(
                cash = s.cash - cost,
                totalFuelExpense = s.totalFuelExpense + cost,
                fleet = updatedFleet,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Roadside Refuel: ${unit.callsign}",
                        detail = "+${liters.toInt()}L emergency delivery (-$${formatCompact(cost)}, +35% markup)",
                        severity = EventSeverity.INFO,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.CASH_EARNED to System.nanoTime(),
                lastToast = "${unit.callsign} refueled to 85% via roadside tanker ($${formatCompact(cost)}).",
            )
            saveStore.save(updated)
            updated
        }
    }

    /**
     * Government Regulatory Depot actions: vehicle registration, plate issuance,
     * operating permits, and border customs pre-clearance.
     */
    fun registerVehicleGov(unitId: String, customPlate: String? = null) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            val fee = if (unit.isGovRegistered) 150.0 else 450.0
            if (s.cash < fee) {
                return@update s.copy(lastToast = "Need $${formatCompact(fee)} for DMV registration.")
            }
            val cleanedPlate = customPlate
                ?.trim()
                ?.uppercase(java.util.Locale.US)
                ?.filter { it.isLetterOrDigit() || it == '-' || it == ' ' }
                ?.take(12)
                ?.ifBlank { unit.displayPlate }
                ?: unit.displayPlate
            val updatedFleet = s.fleet.map { u ->
                if (u.id == unitId) u.copy(isGovRegistered = true, plateNumber = cleanedPlate) else u
            }
            val ev = GameEvent(
                id = System.currentTimeMillis() + s.events.size,
                day = s.gameDay,
                hour = s.gameHourFloat.toInt(),
                title = "Vehicle Registered",
                detail = "${unit.callsign} issued official plate $cleanedPlate (-$${formatCompact(fee)})",
                severity = EventSeverity.SUCCESS,
            )
            val updated = s.copy(
                cash = s.cash - fee,
                fleet = updatedFleet,
                events = (listOf(ev) + s.events).take(40),
                lastToast = "${unit.callsign} registered with plate $cleanedPlate.",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun toggleOperatingPermit(permitId: String, title: String, cost: Double) {
        _uiState.update { s ->
            if (permitId in s.activePermits) {
                return@update s.copy(lastToast = "$title is already active.")
            }
            if (s.cash < cost) {
                return@update s.copy(lastToast = "Need $${formatCompact(cost)} to issue $title.")
            }
            val ev = GameEvent(
                id = System.currentTimeMillis() + s.events.size,
                day = s.gameDay,
                hour = s.gameHourFloat.toInt(),
                title = "Permit Issued: $title",
                detail = "Active government operating authority (-$${formatCompact(cost)})",
                severity = EventSeverity.SUCCESS,
            )
            val updated = s.copy(
                cash = s.cash - cost,
                activePermits = s.activePermits + permitId,
                events = (listOf(ev) + s.events).take(40),
                lastToast = "$title approved and active.",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun enableBorderPreClearance() {
        _uiState.update { s ->
            if (s.borderPreClearanceEnabled) {
                return@update s.copy(lastToast = "Border Pre-Clearance is already active.")
            }
            val cost = 4_500.0
            if (s.cash < cost) {
                return@update s.copy(lastToast = "Need $${formatCompact(cost)} for Customs Fast-Lane.")
            }
            val ev = GameEvent(
                id = System.currentTimeMillis() + s.events.size,
                day = s.gameDay,
                hour = s.gameHourFloat.toInt(),
                title = "Customs Fast-Lane Active",
                detail = "Border Pre-Clearance enabled across fleet (-$${formatCompact(cost)})",
                severity = EventSeverity.SUCCESS,
            )
            val updated = s.copy(
                cash = s.cash - cost,
                borderPreClearanceEnabled = true,
                events = (listOf(ev) + s.events).take(40),
                lastToast = "Border Pre-Clearance enabled.",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun buildHubChargingStation(hub: Hub) {
        _uiState.update { s ->
            if (hub.code !in s.unlockedHubCodes) return@update s
            if (s.hasChargingStation(hub.code)) {
                return@update s.copy(lastToast = "${hub.code} already has an EV Charging Station.")
            }
            val reqCompanyLv = 6
            val reqHubLv = 3
            val buildCost = 285_000.0
            if (s.reputationLevel < reqCompanyLv || s.hubLevelOf(hub.code) < reqHubLv) {
                return@update s.copy(
                    sfxEvent = GameSfx.REACTION_ALERT to System.nanoTime(),
                    lastToast = "Requires Company Lv $reqCompanyLv & Hub Lv $reqHubLv to build.",
                )
            }
            if (s.cash < buildCost) {
                return@update s.copy(
                    sfxEvent = GameSfx.REACTION_ALERT to System.nanoTime(),
                    lastToast = "Need $${formatCompact(buildCost)} to build EV Charging Station.",
                )
            }
            val updated = s.copy(
                cash = s.cash - buildCost,
                hubChargingStations = s.hubChargingStations + hub.code,
                reputationXp = s.reputationXp + 250,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "EV Charging Station Built: ${hub.code}",
                        detail = "High-voltage megawatt bays online at ${hub.name}.",
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.REACTION_POSITIVE to System.nanoTime(),
                lastToast = "EV Charging Station built at ${hub.name}!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun upgradeHub(hub: Hub) {
        _uiState.update { s ->
            if (hub.code !in s.unlockedHubCodes) {
                return@update s.copy(lastToast = "Open ${hub.name} first before upgrading it.")
            }
            val currentLv = s.hubLevelOf(hub.code)
            if (currentLv >= hub.maxLevel) {
                return@update s.copy(lastToast = "${hub.name} is already at max level.")
            }
            val cost = WorldCatalog.upgradeCostForHub(hub, currentLv)
            if (s.cash < cost) {
                return@update s.copy(
                    sfxEvent = GameSfx.REACTION_ALERT to System.nanoTime(),
                    lastToast = "You need $${formatCompact(cost)} to upgrade ${hub.name}.",
                )
            }
            val newLv = currentLv + 1
            val updated = s.copy(
                cash = s.cash - cost,
                gold = s.gold + 5,
                hubLevels = s.hubLevels + (hub.code to newLv),
                reputationXp = s.reputationXp + 120,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Terminal Upgraded: ${hub.code} Lv $newLv",
                        detail = "${hub.name} demand +6%, congestion -2%, handling fee -6%.",
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.REACTION_POSITIVE to System.nanoTime(),
                lastToast = "Upgraded ${hub.name} to Level $newLv!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun openBankLoan(bankId: String, amount: Double, termDays: Int) {
        _uiState.update { s ->
            val offer = BankCatalog.offerById(bankId)
            val credit = s.creditReport
            if (credit.score < offer.minCreditScore) {
                return@update s.copy(lastToast = "${offer.name} requires credit score ${offer.minCreditScore}+.")
            }
            val safeAmount = amount.coerceIn(10_000.0, offer.maxAmount).roundToInt().toDouble()
            if (s.loanDebt + safeAmount > credit.maxLimit) {
                return@update s.copy(lastToast = "Exceeds your $${formatCompact(credit.maxLimit)} total credit limit.")
            }
            val safeTerm = termDays.coerceIn(5, 30)
            val originationFee = (safeAmount * (offer.originationFeePct / 100.0)).roundToInt().toDouble()
            val netDisbursed = (safeAmount - originationFee).coerceAtLeast(0.0)
            val loan = LoanFacility(
                id = "ln_${loanIdCounter++}_${System.currentTimeMillis() % 1000}",
                bankId = offer.id,
                bankName = offer.name,
                originalPrincipal = safeAmount,
                remainingBalance = safeAmount,
                dailyRatePct = offer.dailyRatePct,
                originationDay = s.gameDay,
                termDays = safeTerm,
                daysRemaining = safeTerm,
                autoPayEnabled = true,
            )
            val nextLoans = s.loans + loan
            val nextCash = s.cash + netDisbursed
            val updated = s.copy(
                cash = nextCash,
                loans = nextLoans,
                loanDebt = nextLoans.sumOf { it.remainingBalance },
                totalInterestExpense = s.totalInterestExpense + originationFee,
                ledger = FinanceSystem.appendTransaction(
                    existing = s.ledger,
                    id = ledgerIdCounter++,
                    day = s.gameDay,
                    hour = s.gameHourFloat.toInt(),
                    category = FinanceTxnCategory.LOAN_DRAW,
                    title = "${offer.shortCode} Loan Disbursed",
                    detail = "$safeTerm-day term @ ${offer.dailyRatePct}%/d (fee $${formatCompact(originationFee)})",
                    amount = netDisbursed,
                    balanceAfter = nextCash,
                ),
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Loan Approved: ${offer.name}",
                        detail = "+$${formatCompact(netDisbursed)} net disbursed • ${safeTerm}d @ ${offer.dailyRatePct}%/day",
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.REACTION_POSITIVE to System.nanoTime(),
                lastToast = "Approved $${formatCompact(safeAmount)} from ${offer.name}!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun repayLoanFacility(loanId: String, amount: Double) {
        _uiState.update { s ->
            val target = s.loans.firstOrNull { it.id == loanId } ?: return@update s
            val payment = amount.coerceAtMost(target.remainingBalance).coerceAtMost(s.cash)
            if (payment <= 0.0) return@update s
            val nextLoans = s.loans.mapNotNull { ln ->
                if (ln.id != loanId) ln
                else {
                    val rem = (ln.remainingBalance - payment).coerceAtLeast(0.0)
                    if (rem <= 1.0) null else ln.copy(remainingBalance = rem)
                }
            }
            val paidOff = nextLoans.none { it.id == loanId }
            val nextCash = s.cash - payment
            val updated = s.copy(
                cash = nextCash,
                loans = nextLoans,
                loanDebt = nextLoans.sumOf { it.remainingBalance },
                ledger = FinanceSystem.appendTransaction(
                    existing = s.ledger,
                    id = ledgerIdCounter++,
                    day = s.gameDay,
                    hour = s.gameHourFloat.toInt(),
                    category = FinanceTxnCategory.LOAN_REPAY,
                    title = if (paidOff) "Loan Paid Off" else "Loan Repayment",
                    detail = target.bankName,
                    amount = -payment,
                    balanceAfter = nextCash,
                ),
                sfxEvent = GameSfx.REACTION_POSITIVE to System.nanoTime(),
                lastToast = if (paidOff) "Paid off ${target.bankName} loan!" else "Paid $${formatCompact(payment)} toward ${target.bankName}.",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun toggleLoanAutoPay(loanId: String) {
        _uiState.update { s ->
            val nextLoans = s.loans.map { if (it.id == loanId) it.copy(autoPayEnabled = !it.autoPayEnabled) else it }
            val updated = s.copy(loans = nextLoans)
            saveStore.save(updated)
            updated
        }
    }

    fun depositToSavings(amount: Double) {
        _uiState.update { s ->
            val dep = amount.coerceAtMost(s.cash).roundToInt().toDouble()
            if (dep <= 0.0) return@update s
            val nextCash = s.cash - dep
            val updated = s.copy(
                cash = nextCash,
                savingsBalance = s.savingsBalance + dep,
                ledger = FinanceSystem.appendTransaction(
                    existing = s.ledger,
                    id = ledgerIdCounter++,
                    day = s.gameDay,
                    hour = s.gameHourFloat.toInt(),
                    category = FinanceTxnCategory.BANK_DEPOSIT,
                    title = "Savings Deposit",
                    detail = "Earning ${BankCatalog.SAVINGS_DAILY_YIELD_PCT}% daily yield",
                    amount = -dep,
                    balanceAfter = nextCash,
                ),
                lastToast = "Deposited $${formatCompact(dep)} into Savings Vault.",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun withdrawFromSavings(amount: Double) {
        _uiState.update { s ->
            val wd = amount.coerceAtMost(s.savingsBalance).roundToInt().toDouble()
            if (wd <= 0.0) return@update s
            val nextCash = s.cash + wd
            val updated = s.copy(
                cash = nextCash,
                savingsBalance = (s.savingsBalance - wd).coerceAtLeast(0.0),
                ledger = FinanceSystem.appendTransaction(
                    existing = s.ledger,
                    id = ledgerIdCounter++,
                    day = s.gameDay,
                    hour = s.gameHourFloat.toInt(),
                    category = FinanceTxnCategory.BANK_WITHDRAW,
                    title = "Savings Withdrawal",
                    detail = "Transferred to operating treasury",
                    amount = wd,
                    balanceAfter = nextCash,
                ),
                lastToast = "Withdrew $${formatCompact(wd)} to operating cash.",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun takeLoan(amount: Double) = openBankLoan("continental_trust", amount, 14)

    fun repayLoan(amount: Double) {
        val first = _uiState.value.loans.firstOrNull()
        if (first != null) {
            repayLoanFacility(first.id, amount)
        } else {
            _uiState.update { s ->
                val payment = amount.coerceAtMost(s.loanDebt).coerceAtMost(s.cash)
                if (payment <= 0.0) return@update s
                val updated = s.copy(
                    cash = s.cash - payment,
                    loanDebt = (s.loanDebt - payment).coerceAtLeast(0.0),
                    lastToast = "Paid $${formatCompact(payment)} toward your loan.",
                )
                saveStore.save(updated)
                updated
            }
        }
    }

    fun resetCareer() {
        saveStore.clear()
        eventIdCounter = 1L
        contractIdCounter = 100L
        unitCounter = 102
        lastSavedHourBucket = -1
        _uiState.value = buildInitialState(loadedOverride = null).copy(showWelcomeScreen = true)
    }

    fun claimAchievementTier(trackId: String) {
        _uiState.update { s ->
            val mission = AchievementsCatalog.trackRewardFor(s, trackId) ?: return@update s
            val reward = mission.reward
            val updatedTiers = s.claimedAchievementTiers + (trackId to mission.currentTier)
            val updated = s.copy(
                cash = s.cash + reward.cash,
                gold = s.gold + reward.gold,
                reputationXp = s.reputationXp + reward.xp,
                claimedAchievementTiers = updatedTiers,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Milestone Tier ${mission.currentTier}: ${mission.title}",
                        detail = "+$${formatCompact(reward.cash)} • +${reward.gold} Gold • +${reward.xp} XP",
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.CASH_EARNED to System.nanoTime(),
                lastToast = "Claimed ${mission.title} Tier ${mission.currentTier}: +$${formatCompact(reward.cash)} & +${reward.gold} Gold!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun claimAchievementBadge(badgeId: String) {
        _uiState.update { s ->
            val badge = AchievementsCatalog.badgeRewardFor(s, badgeId) ?: return@update s
            val reward = badge.reward
            val updatedBadges = s.claimedAchievementBadges + badgeId
            val updated = s.copy(
                cash = s.cash + reward.cash,
                gold = s.gold + reward.gold,
                reputationXp = s.reputationXp + reward.xp,
                claimedAchievementBadges = updatedBadges,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Badge Unlocked: ${badge.title}",
                        detail = "+$${formatCompact(reward.cash)} • +${reward.gold} Gold • +${reward.xp} XP",
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.CASH_EARNED to System.nanoTime(),
                lastToast = "Unlocked ${badge.title}: +$${formatCompact(reward.cash)} & +${reward.gold} Gold!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun claimAllAchievements() {
        _uiState.update { s ->
            var cur = s
            var totalCash = 0.0
            var totalGold = 0
            var totalXp = 0
            var count = 0

            val nextTiers = cur.claimedAchievementTiers.toMutableMap()
            var progressMade = true
            while (progressMade) {
                progressMade = false
                val ready = AchievementsCatalog.evaluateEndless(cur).filter { it.isReadyToClaim }
                for (m in ready) {
                    nextTiers[m.trackId] = m.currentTier
                    totalCash += m.reward.cash
                    totalGold += m.reward.gold
                    totalXp += m.reward.xp
                    count++
                    progressMade = true
                }
                cur = cur.copy(claimedAchievementTiers = nextTiers.toMap())
            }

            val readyBadges = AchievementsCatalog.evaluateBadges(cur).filter { it.isReadyToClaim }
            val nextBadges = cur.claimedAchievementBadges.toMutableSet()
            for (b in readyBadges) {
                nextBadges.add(b.badgeId)
                totalCash += b.reward.cash
                totalGold += b.reward.gold
                totalXp += b.reward.xp
                count++
            }

            if (count == 0) return@update s
            val updated = cur.copy(
                cash = s.cash + totalCash,
                gold = s.gold + totalGold,
                reputationXp = s.reputationXp + totalXp,
                claimedAchievementTiers = nextTiers,
                claimedAchievementBadges = nextBadges,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Claimed $count Milestone Rewards",
                        detail = "+$${formatCompact(totalCash)} • +$totalGold Gold • +$totalXp XP",
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.CASH_EARNED to System.nanoTime(),
                lastToast = "Claimed $count awards: +$${formatCompact(totalCash)} & +$totalGold Gold!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun hireDriver(candidateId: String, assignUnitId: String? = null) {
        _uiState.update { s ->
            val candidate = s.hirePool.firstOrNull { it.id == candidateId } ?: return@update s
            if (s.cash < candidate.hireCost) {
                return@update s.copy(lastToast = "You need $${formatCompact(candidate.hireCost)} to sign ${candidate.name}.")
            }
            val targetUnit = assignUnitId?.let { id -> s.fleet.firstOrNull { it.id == id } }
            val newDriver = candidate.toProfile(assignedUnitId = targetUnit?.id)
            // Unassign any previous driver who was on targetUnit
            val updatedDrivers = s.drivers.map { d ->
                if (targetUnit != null && (d.id == targetUnit.driverId || d.assignedUnitId == targetUnit.id)) {
                    d.copy(assignedUnitId = null)
                } else d
            } + newDriver
            val updatedFleet = if (targetUnit != null) {
                s.fleet.map { u ->
                    if (u.id == targetUnit.id) {
                        u.copy(driverId = newDriver.id, driverName = newDriver.name, driverFatiguePct = newDriver.fatiguePct)
                    } else u
                }
            } else s.fleet
            val remainingPool = s.hirePool.filterNot { it.id == candidateId }
            val nextPool = remainingPool.ifEmpty {
                DriverSystem.generateHirePool(seed = (System.currentTimeMillis() % 997).toInt(), day = s.gameDay)
            }
            val updated = s.copy(
                cash = s.cash - candidate.hireCost,
                drivers = updatedDrivers,
                fleet = updatedFleet,
                hirePool = nextPool,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Driver Signed: ${newDriver.name}",
                        detail = "${candidate.tierLabel} • ${newDriver.traits.joinToString { it.title }} (-$${formatCompact(candidate.hireCost)})",
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                sfxEvent = GameSfx.REACTION_POSITIVE to System.nanoTime(),
                lastToast = if (targetUnit != null) {
                    "Hired ${newDriver.name} and assigned to ${targetUnit.callsign}!"
                } else {
                    "Hired ${newDriver.name} to Crew Reserve Bench."
                },
            )
            saveStore.save(updated)
            updated
        }
    }

    fun refreshHirePool() {
        _uiState.update { s ->
            val cost = DriverSystem.AGENCY_REFRESH_COST
            if (s.cash < cost) {
                return@update s.copy(lastToast = "Need $${formatCompact(cost)} to refresh recruiting agency.")
            }
            val newPool = DriverSystem.generateHirePool(
                seed = ((System.currentTimeMillis() / 17L) % 9999L).toInt(),
                day = s.gameDay,
            )
            val updated = s.copy(
                cash = s.cash - cost,
                hirePool = newPool,
                sfxEvent = GameSfx.TAP_CLICK to System.nanoTime(),
                lastToast = "Refreshed driver agency pool (-$${formatCompact(cost)}).",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun trainDriverSkill(driverId: String, skill: DriverSkillType) {
        _uiState.update { s ->
            val drv = s.drivers.firstOrNull { it.id == driverId } ?: return@update s
            val curLv = drv.skillLevel(skill)
            if (curLv >= DriverSystem.MAX_SKILL_LEVEL) {
                return@update s.copy(lastToast = "${drv.name} already mastered ${skill.title} (Lv 5).")
            }
            val cost = DriverSystem.trainingCost(curLv)
            if (s.cash < cost) {
                return@update s.copy(lastToast = "Need $${formatCompact(cost)} for ${skill.title} Lv ${curLv + 1}.")
            }
            val upgraded = drv.withSkillUpgraded(skill).copy(xp = drv.xp + 75)
            val updated = s.copy(
                cash = s.cash - cost,
                drivers = s.drivers.map { if (it.id == driverId) upgraded else it },
                sfxEvent = GameSfx.CASH_EARNED to System.nanoTime(),
                lastToast = "${drv.name}: ${skill.title} upgraded to Lv ${curLv + 1} (-$${formatCompact(cost)})!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun obtainDriverPermit(driverId: String, permit: DriverPermit) {
        _uiState.update { s ->
            val drv = s.drivers.firstOrNull { it.id == driverId } ?: return@update s
            if (permit in drv.permits) {
                return@update s.copy(lastToast = "${drv.name} already holds ${permit.code} endorsement.")
            }
            if (s.cash < permit.examFee) {
                return@update s.copy(lastToast = "Need $${formatCompact(permit.examFee)} for ${permit.title} certification.")
            }
            val updatedDriver = drv.copy(
                permits = drv.permits + permit,
                xp = drv.xp + 90,
            )
            val updated = s.copy(
                cash = s.cash - permit.examFee,
                drivers = s.drivers.map { if (it.id == driverId) updatedDriver else it },
                sfxEvent = GameSfx.REACTION_POSITIVE to System.nanoTime(),
                lastToast = "${drv.name} earned ${permit.code} (${permit.title}) endorsement!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun runDriverTrainingCamp(driverId: String) {
        _uiState.update { s ->
            val drv = s.drivers.firstOrNull { it.id == driverId } ?: return@update s
            val cost = DriverSystem.SIMULATOR_CAMP_COST
            if (s.cash < cost) {
                return@update s.copy(lastToast = "Need $${formatCompact(cost)} for Intensive Simulator Camp.")
            }
            val updatedDriver = drv.copy(
                xp = drv.xp + 160,
                fatiguePct = 5.0,
            )
            val updatedFleet = drv.assignedUnitId?.let { uId ->
                s.fleet.map { u -> if (u.id == uId) u.copy(driverFatiguePct = 5.0, drivingHoursSinceRest = 0.0) else u }
            } ?: s.fleet
            val updated = s.copy(
                cash = s.cash - cost,
                drivers = s.drivers.map { if (it.id == driverId) updatedDriver else it },
                fleet = updatedFleet,
                sfxEvent = GameSfx.REACTION_POSITIVE to System.nanoTime(),
                lastToast = "${drv.name} completed Simulator Camp: +160 XP & HOS fatigue reset!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun assignDriverToUnit(driverId: String, unitId: String?) {
        _uiState.update { s ->
            val drv = s.drivers.firstOrNull { it.id == driverId } ?: return@update s
            if (drv.assignedUnitId == unitId) return@update s
            val oldUnit = drv.assignedUnitId?.let { id -> s.fleet.firstOrNull { it.id == id } }
            if (oldUnit != null && (oldUnit.status == UnitStatus.EN_ROUTE || oldUnit.status == UnitStatus.DELAYED)) {
                return@update s.copy(lastToast = "Wait until ${oldUnit.callsign} finishes its delivery before reassigning ${drv.name}.")
            }
            val targetUnit = unitId?.let { id -> s.fleet.firstOrNull { it.id == id } }
            if (targetUnit != null && (targetUnit.status == UnitStatus.EN_ROUTE || targetUnit.status == UnitStatus.DELAYED)) {
                return@update s.copy(lastToast = "${targetUnit.callsign} is currently in transit.")
            }
            val displacedDriver = targetUnit?.let { tu -> s.driverForUnit(tu) }
            val updatedDrivers = s.drivers.map { d ->
                when (d.id) {
                    drv.id -> d.copy(assignedUnitId = targetUnit?.id)
                    displacedDriver?.id -> d.copy(assignedUnitId = oldUnit?.id)
                    else -> d
                }
            }
            val updatedFleet = s.fleet.map { u ->
                when (u.id) {
                    targetUnit?.id -> u.copy(
                        driverId = drv.id,
                        driverName = drv.name,
                        driverFatiguePct = drv.fatiguePct,
                    )
                    oldUnit?.id -> if (displacedDriver != null) {
                        u.copy(
                            driverId = displacedDriver.id,
                            driverName = displacedDriver.name,
                            driverFatiguePct = displacedDriver.fatiguePct,
                        )
                    } else {
                        u.copy(driverId = "", driverName = "Reserve Pending")
                    }
                    else -> u
                }
            }
            val updated = s.copy(
                drivers = updatedDrivers,
                fleet = updatedFleet,
                sfxEvent = GameSfx.TAP_CLICK to System.nanoTime(),
                lastToast = if (targetUnit != null) {
                    "Assigned ${drv.name} to ${targetUnit.callsign}."
                } else {
                    "Moved ${drv.name} to crew reserve bench."
                },
            )
            saveStore.save(updated)
            updated
        }
    }

    fun restDriverById(driverId: String) {
        _uiState.update { s ->
            val drv = s.drivers.firstOrNull { it.id == driverId } ?: return@update s
            val assignedUnitId = drv.assignedUnitId
            if (assignedUnitId != null) {
                val unit = s.fleet.firstOrNull { it.id == assignedUnitId }
                if (unit != null) {
                    val isEnRoute = unit.assignment != null
                    val restHours = if (isEnRoute) 3.5 else 2.0
                    val updatedFleet = s.fleet.map {
                        if (it.id == unit.id) {
                            it.copy(
                                status = UnitStatus.RESTING,
                                operationalState = OperationalState.RESTING,
                                currentSpeedKmh = 0.0,
                                targetSpeedKmh = 0.0,
                                engineRunning = false,
                                statusTimerHours = restHours,
                            )
                        } else it
                    }
                    val updated = s.copy(
                        fleet = updatedFleet,
                        lastToast = "${drv.name} started a ${restHours}h HOS rest cycle.",
                    )
                    saveStore.save(updated)
                    return@update updated
                }
            }
            val updated = s.copy(
                drivers = s.drivers.map { if (it.id == driverId) it.copy(fatiguePct = 4.0) else it },
                lastToast = "${drv.name} rested on reserve bench (4% fatigue).",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun consumeToast() {
        _uiState.update { it.copy(lastToast = null) }
    }

    companion object {
        const val REAL_TIME_MULTIPLIER = 3.0
        const val WIZARD_STARTUP_GRANT = 250_000.0
        const val WIZARD_STARTUP_GOLD = 75
        const val FOUNDER_BONUS_CASH = 25_000.0
        const val FOUNDER_BONUS_GOLD = 15
        const val COMPANY_RENAME_GOLD_COST = 15
        const val DISPATCH_REFRESH_FEE = 500.0

        fun starterWizardPrice(template: FleetTemplate): Double = when (template.mode) {
            TransportMode.ROAD -> (template.purchasePrice * 0.55).roundToInt().toDouble() // 45% Founder Launch Subsidy
            TransportMode.SEA -> (template.purchasePrice * 0.28).roundToInt().toDouble() // 72% Maritime Launch Subsidy
            TransportMode.AIR -> (template.purchasePrice * 0.16).roundToInt().toDouble() // 84% Aviation Launch Subsidy
        }
    }
}

fun formatCompact(value: Double): String {
    val abs = kotlin.math.abs(value)
    val sign = if (value < 0) "-" else ""
    return when {
        abs >= 1_000_000 -> "$sign${String.format(java.util.Locale.US, "%.2fM", abs / 1_000_000.0)}"
        abs >= 10_000 -> "$sign${String.format(java.util.Locale.US, "%.1fK", abs / 1_000.0)}"
        else -> "$sign${String.format(java.util.Locale.US, "%,.0f", abs)}"
    }
}

fun formatCurrency(value: Double): String {
    val sign = if (value < 0) "-" else ""
    return "$sign$${String.format(java.util.Locale.US, "%,.0f", kotlin.math.abs(value))}"
}
