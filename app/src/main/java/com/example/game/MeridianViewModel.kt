package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

class MeridianViewModel(application: Application) : AndroidViewModel(application) {
    private val saveStore = GameSaveStore(application.applicationContext)
    private var eventIdCounter = 1L
    private var contractIdCounter = 100L
    private var floatIdCounter = 1L
    private var lastSavedHourBucket = -1
    private var unitCounter = 102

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
                    detail = "MRD-101 rolling Rotterdam → Hamburg with Auto Components.",
                    severity = EventSeverity.INFO,
                ),
            ),
        )
        unitCounter = 101 + base.fleet.size
        val ownedModes = base.fleet.map { it.mode }.toSet()
        val contracts = buildContractsForHubs(base.unlockedHubCodes, ownedModes, base.dieselPrice, base.jetFuelPrice, base.openedRoutes)
        return base.copy(
            hasExistingSave = hasSave,
            showWelcomeScreen = true,
            showSetupWizard = false,
            activeRegion = WorldRegion.EUROPE,
            simSpeed = 3,
            contracts = contracts,
            storms = emptyList(),
            events = if (base.events.isEmpty()) {
                listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = base.gameDay,
                        hour = base.gameHourFloat.toInt(),
                        title = "Europe Shift Resumed",
                        detail = "${base.fleet.size} fleet units synced to live 3× GPS.",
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
    ): List<ContractOffer> = buildList {
        repeat(8) {
            add(WorldCatalog.generateContract(contractIdCounter++, unlockedHubs, ownedModes, dieselPrice, jetFuelPrice, TransportMode.ROAD, openedRoutes))
        }
        repeat(8) {
            add(WorldCatalog.generateContract(contractIdCounter++, unlockedHubs, ownedModes, dieselPrice, jetFuelPrice, TransportMode.SEA, openedRoutes))
        }
        repeat(4) {
            add(WorldCatalog.generateContract(contractIdCounter++, unlockedHubs, ownedModes, dieselPrice, jetFuelPrice, TransportMode.AIR, openedRoutes))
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
                val dtHours = (elapsedSec * REAL_TIME_MULTIPLIER) / 3600.0
                if (dtHours > 0.0) {
                    tickSimulation(dtHours = dtHours, prevPopups = updatedPopups)
                }
            }
        }
    }

    private fun tickSimulation(dtHours: Double, prevPopups: List<FloatingPayout>) {
        _uiState.update { s ->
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

            val hourCrossed = hourFloat.toInt() != s.gameHourFloat.toInt()
            if (hourFloat >= 24.0) {
                hourFloat -= 24.0
                day += 1
                if (s.loanDebt > 0.0) {
                    val interest = (s.loanDebt * 0.015).roundToInt().toDouble()
                    cash -= interest
                    intExp += interest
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

            // Dynamic fuel market & payroll every game hour
            if (hourCrossed) {
                diesel = (diesel + Random.nextDouble(-0.045, 0.048)).coerceIn(1.18, 2.38)
                jetFuel = (jetFuel + Random.nextDouble(-0.03, 0.032)).coerceIn(0.68, 1.54)
                dieselHist.add(diesel.toFloat())
                if (dieselHist.size > 14) dieselHist.removeAt(0)

                val payroll = s.fleet.sumOf { it.upkeepPerHour }
                cash -= payroll
                payExp += payroll

                nwHist.add(s.netWorth.toFloat())
                if (nwHist.size > 24) nwHist.removeAt(0)
            }

            // Weather storm fronts disabled per user request
            val storms = emptyList<WeatherStorm>()

            // Update fleet units with realistic transit physics
            val updatedFleet = s.fleet.map { unit ->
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
                                conditionPct = 100.0,
                                statusTimerHours = 0.0,
                            )
                        } else {
                            unit.copy(statusTimerHours = rem)
                        }
                    }

                    UnitStatus.RESTING -> {
                        val rem = unit.statusTimerHours - dtHours
                        if (rem <= 0.0) {
                            unit.copy(
                                status = UnitStatus.IDLE,
                                driverFatiguePct = 6.0,
                                statusTimerHours = 0.0,
                            )
                        } else {
                            unit.copy(
                                driverFatiguePct = (unit.driverFatiguePct - dtHours * 24.0).coerceAtLeast(6.0),
                                statusTimerHours = rem,
                            )
                        }
                    }

                    UnitStatus.EN_ROUTE, UnitStatus.DELAYED -> {
                        val asg = unit.assignment ?: return@map unit.copy(status = UnitStatus.IDLE)
                        val destHub = WorldCatalog.hubsByCode[asg.destCode]
                        val inStorm: WeatherStorm? = null
                        val weatherFactor = 1.0
                        val fatigueFactor = if (unit.driverFatiguePct > 78.0) 0.84 else 1.0
                        val condFactor = if (unit.conditionPct < 45.0) 0.86 else 1.0
                        val effectiveSpeed = unit.cruiseSpeedKmh * weatherFactor * fatigueFactor * condFactor
                        val stepKm = effectiveSpeed * dtHours
                        val nextTraveled = (asg.traveledKm + stepKm).coerceAtMost(asg.totalDistanceKm)
                        val nextElapsed = asg.elapsedHours + dtHours
                        val wearDelta = when (unit.mode) {
                            TransportMode.ROAD -> stepKm * 0.011
                            TransportMode.SEA -> stepKm * 0.0028
                            TransportMode.AIR -> stepKm * 0.0019
                        }
                        val nextCond = (unit.conditionPct - wearDelta).coerceAtLeast(6.0)
                        val nextFatigue = (unit.driverFatiguePct + dtHours * 3.1).coerceAtMost(100.0)

                        // Breakdown risk when condition < 28%
                        val breakdownRoll = if (nextCond < 28.0 && Random.nextDouble() < 0.012 * dtHours) true else false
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
                                status = UnitStatus.BROKEN_DOWN,
                                incidentsCount = unit.incidentsCount + 1,
                                ageRating = (unit.ageRating + 0.12).coerceAtMost(5.0),
                                assignment = asg.copy(traveledKm = nextTraveled, elapsedHours = nextElapsed),
                            )
                        }

                        if (nextTraveled >= asg.totalDistanceKm) {
                            // Delivery completed!
                            val onTime = nextElapsed <= asg.slaDeadlineHours
                            val payoutTotal = if (onTime) {
                                asg.payout + asg.urgentBonus
                            } else {
                                (asg.payout - asg.penaltyFee).coerceAtLeast(asg.payout * 0.5)
                            }
                            val netTrip = payoutTotal - asg.fuelCostPaid
                            val addedCo2 = (asg.payloadTons * asg.totalDistanceKm * unit.mode.co2KgPerTonKm) / 1000.0
                            cash += payoutTotal
                            rev += payoutTotal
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

                            newEvents.add(
                                0,
                                GameEvent(
                                    id = eventIdCounter++,
                                    day = day,
                                    hour = hourFloat.toInt(),
                                    title = "${unit.callsign} Delivered ${asg.destCode}",
                                    detail = if (onTime) {
                                        "+$${formatCompact(payoutTotal)} (incl. SLA bonus)"
                                    } else {
                                        "+$${formatCompact(payoutTotal)} (late penalty applied)"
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
                                status = UnitStatus.IDLE,
                                assignment = null,
                                lifetimeProfit = unit.lifetimeProfit + netTrip,
                                deliveriesCompleted = unit.deliveriesCompleted + 1,
                            )
                        } else {
                            unit.copy(
                                conditionPct = nextCond,
                                odometerKm = unit.odometerKm + stepKm,
                                driverFatiguePct = nextFatigue,
                                status = if (inStorm != null) UnitStatus.DELAYED else UnitStatus.EN_ROUTE,
                                assignment = asg.copy(
                                    traveledKm = nextTraveled,
                                    elapsedHours = nextElapsed,
                                    weatherImpacted = inStorm != null,
                                ),
                            )
                        }
                    }

                    UnitStatus.IDLE, UnitStatus.BROKEN_DOWN -> {
                        // Gentle crew recovery when parked idle
                        val recFatigue = if (unit.status == UnitStatus.IDLE) {
                            (unit.driverFatiguePct - dtHours * 6.5).coerceAtLeast(5.0)
                        } else unit.driverFatiguePct
                        unit.copy(driverFatiguePct = recFatigue)
                    }
                }
            }

            // Refresh expiring contracts
            val ownedModes = updatedFleet.map { it.mode }.toSet()
            val refreshedContracts = s.contracts
                .mapNotNull { c ->
                    val nextExp = c.expiresInHours - dtHours
                    if (nextExp <= 0.0) null else c.copy(expiresInHours = nextExp)
                }
                .toMutableList()
            // Keep a rich board of live contracts for Road & Sea (and background Air pool)
            TransportMode.entries.forEach { mode ->
                val minTarget = if (mode == TransportMode.AIR) 3 else 7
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
                        ),
                    )
                }
            }

            val nextState = s.copy(
                gameDay = day,
                gameHourFloat = hourFloat,
                cash = cash,
                gold = gold,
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
                contracts = refreshedContracts,
                storms = storms,
                events = newEvents.take(20),
                floatingPayouts = newPopups,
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
                _uiState.update {
                    it.copy(lastToast = "Welcome back! Synced ${mins}m real time (${String.format(java.util.Locale.US, "%.1f", offlineHours)}h at 3×).")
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
        region: WorldRegion = WorldRegion.EUROPE,
        freeHqCode: String,
        destCode: String,
        routeMode: TransportMode,
        starterTemplate: FleetTemplate,
    ) {
        val cleanName = companyName.trim().ifBlank { "Meridian Europe" }.take(28)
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
        val starterCargo = validCargo.firstOrNull { it != CargoType.GENERAL } ?: CargoType.GENERAL
        val estSpeed = starterTemplate.cruiseSpeedKmh.coerceAtLeast(35.0)
        val estHours = (firstRoute.distanceKm / estSpeed).coerceAtLeast(1.8)
        val estPayout = when (starterTemplate.mode) {
            TransportMode.ROAD -> (9_500.0 + firstRoute.distanceKm * 6.5).roundToInt().toDouble()
            TransportMode.SEA -> (28_000.0 + firstRoute.distanceKm * 18.0).roundToInt().toDouble()
            TransportMode.AIR -> (34_000.0 + firstRoute.distanceKm * 22.0).roundToInt().toDouble()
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
            driverFatiguePct = 6.0,
            status = UnitStatus.EN_ROUTE,
            assignment = ActiveAssignment(
                contractId = "cnt_launch_1",
                originCode = hqHub.code,
                destCode = destHub.code,
                cargo = starterCargo,
                payloadTons = starterPayload,
                totalDistanceKm = firstRoute.distanceKm,
                traveledKm = firstRoute.distanceKm * 0.06,
                payout = estPayout,
                urgentBonus = (estPayout * 0.18).roundToInt().toDouble(),
                penaltyFee = (estPayout * 0.12).roundToInt().toDouble(),
                elapsedHours = 0.25,
                slaDeadlineHours = estHours * starterCargo.urgencyHoursFactor + 2.0,
                fuelCostPaid = 0.0,
            ),
            purchasePrice = starterTemplate.purchasePrice,
            lifetimeProfit = 0.0,
            deliveriesCompleted = 0,
        )

        val starterHubs = setOf(hqHub.code)
        val routes = listOf(firstRoute)
        val ownedModes = setOf(starterTemplate.mode)
        val fresh = MeridianUiState(
            companyName = cleanName,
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
            fleet = listOf(starterUnit),
            contracts = buildContractsForHubs(starterHubs, ownedModes, 1.62, 0.94, routes),
            events = listOf(
                GameEvent(
                    id = eventIdCounter++,
                    day = 1,
                    hour = 6,
                    title = "$cleanName Launched",
                    detail = "Free HQ: ${hqHub.code} • First Route: ${hqHub.code} → ${destHub.code} • +$${formatCompact(founderBonusCash)} & +$founderBonusGold Gold bonus!",
                    severity = EventSeverity.SUCCESS,
                ),
            ),
            lastToast = "Founder Bonus +$${formatCompact(founderBonusCash)} & +$founderBonusGold Gold! ${starterUnit.callsign} rolling!",
        )
        saveStore.save(fresh)
        _uiState.value = fresh
    }

    fun openRoute(originCode: String, destCode: String, mode: TransportMode) {
        _uiState.update { s ->
            if (originCode !in s.unlockedHubCodes) {
                return@update s.copy(lastToast = "Unlock $originCode hub before opening routes from it.")
            }
            val quote = WorldCatalog.calculateRouteQuote(originCode, destCode, mode)
                ?: return@update s.copy(lastToast = "${mode.shortLabel} route unavailable between $originCode and $destCode.")
            val alreadyOpen = s.openedRoutes.any { rt ->
                rt.mode == mode && (
                    (rt.originCode == originCode && rt.destCode == destCode) ||
                        (rt.originCode == destCode && rt.destCode == originCode)
                    )
            }
            if (alreadyOpen) {
                return@update s.copy(lastToast = "${mode.shortLabel} corridor $originCode ↔ $destCode is already open.")
            }
            if (s.cash < quote.purchaseCost) {
                return@update s.copy(lastToast = "Need $${formatCompact(quote.purchaseCost)} to open $originCode → $destCode.")
            }
            val opened = quote.copy(openedDay = s.gameDay)
            val newRoutes = listOf(opened) + s.openedRoutes
            val ownedModes = s.fleet.map { it.mode }.toSet()
            val freshContracts = listOf(
                WorldCatalog.generateContract(contractIdCounter++, s.unlockedHubCodes, ownedModes, s.dieselPrice, s.jetFuelPrice, mode, listOf(opened)),
                WorldCatalog.generateContract(contractIdCounter++, s.unlockedHubCodes, ownedModes, s.dieselPrice, s.jetFuelPrice, mode, listOf(opened)),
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
                lastToast = "Opened ${mode.shortLabel} route $originCode ↔ $destCode!",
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
                lastToast = "Closed ${route.originCode} ↔ ${route.destCode} (+$${formatCompact(refund)} refund).",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun refreshDispatchBoard(mode: TransportMode, fee: Double = DISPATCH_REFRESH_FEE) {
        _uiState.update { s ->
            if (s.cash < fee) {
                return@update s.copy(lastToast = "Need $${formatCompact(fee)} to refresh dispatch wire.")
            }
            val ownedModes = s.fleet.map { it.mode }.toSet()
            val otherContracts = s.contracts.filterNot { it.mode == mode }
            val fresh = List(8) {
                WorldCatalog.generateContract(
                    idCounter = contractIdCounter++,
                    unlockedHubs = s.unlockedHubCodes,
                    ownedModes = ownedModes,
                    dieselPrice = s.dieselPrice,
                    jetFuelPrice = s.jetFuelPrice,
                    preferredMode = mode,
                    openedRoutes = s.openedRoutes,
                )
            }
            val updated = s.copy(
                cash = s.cash - fee,
                contracts = fresh + otherContracts,
                lastToast = "${mode.shortLabel} board refreshed with 8 new manifests (-$${formatCompact(fee)}).",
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
        completeSetupWizard(companyName, WorldRegion.EUROPE, hq, dest, TransportMode.ROAD, tpl)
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
            var nextIdx = if (s.guideStepIndex >= 5) -1 else s.guideStepIndex + 1
            // Skip Dispatch Board guide step while in Air division (scheduling hidden for planes)
            if (s.activeDivision == TransportMode.AIR && nextIdx == 1) {
                nextIdx = 2
            }
            val nextTab = when (nextIdx) {
                0 -> GameTab.MAP
                1 -> GameTab.CONTRACTS
                2 -> GameTab.FLEET
                3 -> GameTab.HUBS
                4 -> GameTab.FINANCE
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
            it.copy(
                activeDivision = mode,
                activeTab = safeTab,
                selectedUnitId = null,
                gpsInspectorUnitId = null,
                selectedContractForDispatch = null,
                selectedManufacturerId = null,
            )
        }
    }

    fun selectManufacturer(manufacturerId: String?) {
        _uiState.update { it.copy(selectedManufacturerId = manufacturerId) }
    }

    fun setShowProfileSheet(show: Boolean) {
        _uiState.update { it.copy(showProfileSheet = show) }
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
            val fuelCost = WorldCatalog.estimateFuelCost(unit, contract.distanceKm, s.dieselPrice, s.jetFuelPrice)
            val originHub = WorldCatalog.hubsByCode[contract.originCode]
            val handling = originHub?.handlingFee ?: 400.0
            val upfrontCost = fuelCost + handling
            if (s.cash < upfrontCost) {
                return@update s.copy(lastToast = "Insufficient cash for fuel & handling ($${formatCompact(upfrontCost)}).")
            }
            val updatedFleet = s.fleet.map {
                if (it.id == unitId) {
                    it.copy(
                        currentHubCode = contract.originCode,
                        status = UnitStatus.EN_ROUTE,
                        assignment = ActiveAssignment(
                            contractId = contract.id,
                            originCode = contract.originCode,
                            destCode = contract.destCode,
                            cargo = contract.cargo,
                            payloadTons = contract.payloadTons,
                            totalDistanceKm = contract.distanceKm,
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
            val updated = s.copy(
                cash = s.cash - upfrontCost,
                totalFuelExpense = s.totalFuelExpense + fuelCost,
                totalMaintenanceExpense = s.totalMaintenanceExpense + handling,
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
                        detail = "${contract.originCode} → ${contract.destCode} (${contract.cargo.label})",
                        severity = EventSeverity.INFO,
                    ),
                ) + s.events).take(20),
                lastToast = "${unit.callsign} dispatched to ${contract.destCode}!",
            )
            saveStore.save(updated)
            updated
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
                return@update s.copy(lastToast = "Need $${formatCompact(cost)} to service ${unit.callsign}.")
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
                    "${unit.callsign} entered bay service (-$${formatCompact(cost)})."
                },
            )
            saveStore.save(updated)
            updated
        }
    }

    fun restDriver(unitId: String) {
        _uiState.update { s ->
            val unit = s.fleet.firstOrNull { it.id == unitId } ?: return@update s
            if (unit.status != UnitStatus.IDLE) return@update s
            val updatedFleet = s.fleet.map {
                if (it.id == unitId) it.copy(status = UnitStatus.RESTING, statusTimerHours = 2.0) else it
            }
            val updated = s.copy(
                fleet = updatedFleet,
                lastToast = "${unit.driverName} taking mandatory rest break.",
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
                return@update s.copy(lastToast = "Need $${formatCompact(cost)} for Check A.")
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
                lastToast = "${unit.callsign} Check A complete (-$${formatCompact(cost)}).",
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
                    return@update s.copy(lastToast = "Need $goldCost Gold for instant Check D.")
                }
            } else {
                if (s.cash < cashCost) {
                    return@update s.copy(lastToast = "Need $${formatCompact(cashCost)} for Check D.")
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
                    "${unit.callsign} Check D Overhaul complete (-$goldCost Gold)!"
                } else {
                    "${unit.callsign} Check D Overhaul complete (-$${formatCompact(cashCost)})."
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
                return@update s.copy(lastToast = "Cannot sell ${unit.callsign} while active on a route.")
            }
            if (s.fleet.size <= 1) {
                return@update s.copy(lastToast = "Must keep at least 1 vehicle in your company.")
            }
            val salePrice = unit.resaleValue.roundToInt().toDouble()
            val next = s.copy(
                cash = s.cash + salePrice,
                fleet = s.fleet.filterNot { it.id == unitId },
                selectedUnitId = null,
                gpsInspectorUnitId = if (s.gpsInspectorUnitId == unitId) null else s.gpsInspectorUnitId,
                lastToast = "Sold ${unit.callsign} for $${formatCompact(salePrice)}.",
            )
            saveStore.save(next)
            next
        }
    }

    fun updateUnitLivery(unitId: String, liveryIndex: Int) {
        _uiState.update { s ->
            val next = s.copy(
                fleet = s.fleet.map {
                    if (it.id == unitId) it.copy(liveryIndex = liveryIndex.coerceIn(0, 4)) else it
                },
                lastToast = "Livery paint scheme updated.",
            )
            saveStore.save(next)
            next
        }
    }

    fun updateUnitCargoConfig(unitId: String, config: String) {
        _uiState.update { s ->
            val next = s.copy(
                fleet = s.fleet.map {
                    if (it.id == unitId) it.copy(cargoConfig = config) else it
                },
                lastToast = "Cargo bay reconfigured: $config.",
            )
            saveStore.save(next)
            next
        }
    }

    fun buyVehicle(template: FleetTemplate, financeHalf: Boolean = false) {
        _uiState.update { s ->
            if (s.reputationLevel < template.minReputation) {
                return@update s.copy(lastToast = "Requires Reputation Lv ${template.minReputation}.")
            }
            val downPayment = if (financeHalf) (template.purchasePrice * 0.5).roundToInt().toDouble() else template.purchasePrice
            val financedAmount = if (financeHalf) template.purchasePrice - downPayment else 0.0
            if (s.cash < downPayment) {
                return@update s.copy(
                    lastToast = if (financeHalf) {
                        "Need $${formatCompact(downPayment)} down payment."
                    } else {
                        "Need $${formatCompact(template.purchasePrice)} to purchase."
                    },
                )
            }
            if (financeHalf && s.loanDebt + financedAmount > s.creditLimit) {
                return@update s.copy(
                    lastToast = "Credit limit too low for $${formatCompact(financedAmount)} financing.",
                )
            }
            val callPrefix = when (template.mode) {
                TransportMode.ROAD -> "MRD"
                TransportMode.SEA -> "VSL"
                TransportMode.AIR -> "CRG"
            }
            val idNum = unitCounter++
            val homeHub = s.unlockedHubCodes.firstOrNull() ?: "RTM"
            val newUnit = FleetUnit(
                id = "unit_${idNum}_${System.currentTimeMillis() % 1000}",
                callsign = "$callPrefix-$idNum",
                templateId = template.modelId,
                modelName = template.modelName,
                mode = template.mode,
                payloadTons = template.payloadTons,
                cruiseSpeedKmh = template.cruiseSpeedKmh,
                fuelBurnPerKm = template.fuelBurnPerKm,
                upkeepPerHour = template.upkeepPerHour,
                currentHubCode = homeHub,
                driverName = WorldCatalog.pickDriverName(idNum),
                purchasePrice = template.purchasePrice,
            )
            val newFleet = s.fleet + newUnit
            val ownedModes = newFleet.map { it.mode }.toSet()
            // Inject a matching contract immediately so player can dispatch right away
            val freshContract = WorldCatalog.generateContract(
                idCounter = contractIdCounter++,
                unlockedHubs = s.unlockedHubCodes,
                ownedModes = ownedModes,
                dieselPrice = s.dieselPrice,
                jetFuelPrice = s.jetFuelPrice,
                preferredMode = template.mode,
                openedRoutes = s.openedRoutes,
            )
            val purchaseDetail = if (financeHalf) {
                "Acquired ${newUnit.modelName} (${newUnit.callsign}) — $${formatCompact(downPayment)} down + $${formatCompact(financedAmount)} financed."
            } else {
                "Acquired ${newUnit.modelName} (${newUnit.callsign})."
            }
            val updated = s.copy(
                cash = s.cash - downPayment,
                loanDebt = s.loanDebt + financedAmount,
                activeDivision = template.mode,
                fleet = newFleet,
                contracts = listOf(freshContract) + s.contracts,
                showShopSheet = false,
                selectedManufacturerId = null,
                selectedUnitId = newUnit.id,
                events = (listOf(
                    GameEvent(
                        id = eventIdCounter++,
                        day = s.gameDay,
                        hour = s.gameHourFloat.toInt(),
                        title = "Fleet Expansion",
                        detail = purchaseDetail,
                        severity = EventSeverity.SUCCESS,
                    ),
                ) + s.events).take(20),
                lastToast = "Delivered ${newUnit.callsign} to $homeHub!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun unlockHub(hub: Hub) {
        _uiState.update { s ->
            if (hub.code in s.unlockedHubCodes) return@update s
            if (s.cash < hub.unlockCost) {
                return@update s.copy(lastToast = "Need $${formatCompact(hub.unlockCost)} to open ${hub.name}.")
            }
            val newHubs = s.unlockedHubCodes + hub.code
            val ownedModes = s.fleet.map { it.mode }.toSet()
            val bonusContracts = listOf(
                WorldCatalog.generateContract(contractIdCounter++, newHubs, ownedModes, s.dieselPrice, s.jetFuelPrice, TransportMode.ROAD, s.openedRoutes),
                WorldCatalog.generateContract(contractIdCounter++, newHubs, ownedModes, s.dieselPrice, s.jetFuelPrice, TransportMode.AIR, s.openedRoutes),
            )
            val updated = s.copy(
                cash = s.cash - hub.unlockCost,
                gold = s.gold + 10,
                unlockedHubCodes = newHubs,
                hubLevels = s.hubLevels + (hub.code to 1),
                contracts = bonusContracts + s.contracts.take(6),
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
                lastToast = "${hub.name} terminal is now live!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun upgradeHub(hub: Hub) {
        _uiState.update { s ->
            if (hub.code !in s.unlockedHubCodes) {
                return@update s.copy(lastToast = "Unlock ${hub.name} before upgrading.")
            }
            val currentLv = s.hubLevelOf(hub.code)
            if (currentLv >= hub.maxLevel) {
                return@update s.copy(lastToast = "${hub.name} is already at max Level ${hub.maxLevel}.")
            }
            val cost = WorldCatalog.upgradeCostForHub(hub, currentLv)
            if (s.cash < cost) {
                return@update s.copy(lastToast = "Need $${formatCompact(cost)} to upgrade ${hub.name} to Lv ${currentLv + 1}.")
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
                lastToast = "${hub.name} upgraded to Level $newLv!",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun takeLoan(amount: Double) {
        _uiState.update { s ->
            if (s.loanDebt + amount > s.creditLimit) {
                return@update s.copy(lastToast = "Credit limit reached ($${formatCompact(s.creditLimit)}).")
            }
            val updated = s.copy(
                cash = s.cash + amount,
                loanDebt = s.loanDebt + amount,
                lastToast = "Borrowed $${formatCompact(amount)} at 1.5%/day.",
            )
            saveStore.save(updated)
            updated
        }
    }

    fun repayLoan(amount: Double) {
        _uiState.update { s ->
            val payment = amount.coerceAtMost(s.loanDebt).coerceAtMost(s.cash)
            if (payment <= 0.0) return@update s
            val updated = s.copy(
                cash = s.cash - payment,
                loanDebt = (s.loanDebt - payment).coerceAtLeast(0.0),
                lastToast = "Repaid $${formatCompact(payment)} of debt.",
            )
            saveStore.save(updated)
            updated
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

    fun consumeToast() {
        _uiState.update { it.copy(lastToast = null) }
    }

    companion object {
        const val REAL_TIME_MULTIPLIER = 3.0
        const val WIZARD_STARTUP_GRANT = 250_000.0
        const val WIZARD_STARTUP_GOLD = 75
        const val FOUNDER_BONUS_CASH = 25_000.0
        const val FOUNDER_BONUS_GOLD = 15
        const val DISPATCH_REFRESH_FEE = 500.0

        fun starterWizardPrice(template: FleetTemplate): Double = when (template.mode) {
            TransportMode.ROAD -> template.purchasePrice
            TransportMode.SEA -> (template.purchasePrice * 0.50).roundToInt().toDouble() // 50% Maritime Launch Subsidy
            TransportMode.AIR -> (template.purchasePrice * 0.30).roundToInt().toDouble() // 70% Aviation Launch Subsidy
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
