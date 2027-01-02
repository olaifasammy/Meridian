package com.example.game

import android.content.Context
import com.example.audio.MusicTrack
import org.json.JSONArray
import org.json.JSONObject

class GameSaveStore(context: Context) {
    private val prefs = context.getSharedPreferences("meridian_save_v1", Context.MODE_PRIVATE)

    fun hasSavedCompany(): Boolean = prefs.contains(KEY_SAVE)

    fun save(state: MeridianUiState) {
        val nowMs = System.currentTimeMillis()
        val root = JSONObject().apply {
            put(KEY_SCHEMA_VERSION, CURRENT_SCHEMA_VERSION)
            put("companyName", state.companyName)
            put("logoIdx", state.companyLogoIndex)
            put("hq", state.hqHubCode)
            put("region", state.activeRegion.name)
            put("activeDiv", state.activeDivision.name)
            put("savedAt", nowMs)
            put("day", state.gameDay)
            put("hour", state.gameHourFloat)
            put("cash", state.cash)
            put("gold", state.gold)
            put("debt", state.loanDebt)
            put("savingsBal", state.savingsBalance)
            put("savingsInt", state.savingsInterestEarned)
            put("loans", JSONArray().apply {
                state.loans.forEach { ln ->
                    put(JSONObject().apply {
                        put("id", ln.id)
                        put("bankId", ln.bankId)
                        put("bankName", ln.bankName)
                        put("origP", ln.originalPrincipal)
                        put("remB", ln.remainingBalance)
                        put("rate", ln.dailyRatePct)
                        put("origDay", ln.originationDay)
                        put("term", ln.termDays)
                        put("daysRem", ln.daysRemaining)
                        put("autoPay", ln.autoPayEnabled)
                    })
                }
            })
            put("ledger", JSONArray().apply {
                state.ledger.take(100).forEach { tx ->
                    put(JSONObject().apply {
                        put("id", tx.id)
                        put("day", tx.day)
                        put("hour", tx.hour)
                        put("cat", tx.category.name)
                        put("title", tx.title)
                        put("detail", tx.detail)
                        put("amt", tx.amount)
                        put("bal", tx.balanceAfter)
                        if (tx.mode != null) put("mode", tx.mode.name)
                    })
                }
            })
            put("diesel", state.dieselPrice)
            put("jetFuel", state.jetFuelPrice)
            put("rev", state.totalRevenue)
            put("fuelExp", state.totalFuelExpense)
            put("maintExp", state.totalMaintenanceExpense)
            put("payExp", state.totalPayrollExpense)
            put("intExp", state.totalInterestExpense)
            put("capexExp", state.totalCapexExpense)
            put("permitExp", state.totalPermitExpense)
            put("co2", state.totalCo2Tons)
            put("xp", state.reputationXp)
            put("deliv", state.totalDeliveries)
            put("onTime", state.onTimeDeliveries)
            put("hubs", JSONArray(state.unlockedHubCodes.toList()))
            put("hubLv", JSONObject().apply {
                state.hubLevels.forEach { (code, lv) -> put(code, lv) }
            })
            put("hubFuel", JSONObject().apply {
                state.hubFuelStorageLiters.forEach { (code, liters) -> put(code, liters) }
            })
            put("hubChargers", JSONArray(state.hubChargingStations.toList()))
            put("pendingFuelOrders", JSONArray().apply {
                state.pendingFuelOrders.forEach { o ->
                    put(JSONObject().apply {
                        put("id", o.id)
                        put("hubCode", o.hubCode)
                        put("liters", o.liters)
                        put("costPaid", o.costPaid)
                        put("discountPct", o.discountPct)
                        put("arrivalEpochMs", o.arrivalEpochMs)
                    })
                }
            })
            put("activePermits", JSONArray(state.activePermits.toList()))
            put("borderPreClearance", state.borderPreClearanceEnabled)
            put("routes", JSONArray().apply {
                state.openedRoutes.forEach { rt ->
                    put(JSONObject().apply {
                        put("id", rt.id)
                        put("o", rt.originCode)
                        put("d", rt.destCode)
                        put("mode", rt.mode.name)
                        put("dist", rt.distanceKm)
                        put("cost", rt.purchaseCost)
                        put("tons", rt.dailyDemandTons)
                        put("score", rt.demandScore)
                        put("day", rt.openedDay)
                    })
                }
            })
            put("wizDone", state.wizardCompleted)
            put("welcomePop", state.showWelcomeOverlay)
            put("guideIdx", state.guideStepIndex)
            put("fleet", JSONArray().apply {
                state.fleet.forEach { put(encodeUnit(it)) }
            })
            put("trailers", JSONArray().apply {
                state.trailers.forEach { tr ->
                    put(JSONObject().apply {
                        put("id", tr.id)
                        put("code", tr.code)
                        put("eq", tr.equipmentType.name)
                        put("hub", tr.currentHubCode)
                        put("cond", tr.conditionPct)
                        put("pp", tr.purchasePrice)
                        if (tr.hitchedToUnitId != null) {
                            put("hitched", tr.hitchedToUnitId)
                        }
                    })
                }
            })
            put("drivers", JSONArray().apply {
                state.drivers.forEach { d -> put(encodeDriver(d)) }
            })
            put("hirePool", JSONArray().apply {
                state.hirePool.forEach { c -> put(encodeCandidate(c)) }
            })
            put("nwHist", JSONArray(state.netWorthHistory.takeLast(24).map { it.toDouble() }))
            put("sound", state.soundEnabled)
            put("musicOn", state.musicEnabled)
            put("ambOn", state.ambientEnabled)
            put("sfxOn", state.sfxEnabled)
            put("musicTrack", state.selectedMusicTrack.name)
            put("achTiers", JSONObject().apply {
                state.claimedAchievementTiers.forEach { (k, v) -> put(k, v) }
            })
            put("achBadges", JSONArray(state.claimedAchievementBadges.toList()))
        }
        prefs.edit().putString(KEY_SAVE, root.toString()).apply()
    }

    fun load(): MeridianUiState? {
        val raw = prefs.getString(KEY_SAVE, null) ?: return null
        return runCatching {
            val root = migrateIfNeeded(JSONObject(raw))
            val hubs = mutableSetOf<String>()
            val hubsArr = root.optJSONArray("hubs")
            if (hubsArr != null) {
                for (i in 0 until hubsArr.length()) {
                    val code = hubsArr.getString(i)
                    if (code in WorldCatalog.hubsByCode) hubs.add(code)
                }
            }
            val fleet = mutableListOf<FleetUnit>()
            val fleetArr = root.optJSONArray("fleet")
            if (fleetArr != null) {
                for (i in 0 until fleetArr.length()) {
                    fleet.add(decodeUnit(fleetArr.getJSONObject(i)))
                }
            }
            if (fleet.isEmpty()) return null
            val trailers = mutableListOf<OwnedTrailer>()
            val trailersArr = root.optJSONArray("trailers")
            if (trailersArr != null) {
                for (i in 0 until trailersArr.length()) {
                    val to = trailersArr.getJSONObject(i)
                    runCatching {
                        val eq = EquipmentType.valueOf(to.getString("eq"))
                        val hub = to.optString("hub", hqFallback(root)).takeIf { it in WorldCatalog.hubsByCode } ?: hqFallback(root)
                        trailers.add(
                            OwnedTrailer(
                                id = to.getString("id"),
                                code = to.optString("code", "TRL-${i + 100}"),
                                equipmentType = eq,
                                currentHubCode = hub,
                                conditionPct = to.optDouble("cond", 100.0),
                                purchasePrice = to.optDouble("pp", eq.upfitCost),
                                hitchedToUnitId = to.optString("hitched", "").ifBlank { null },
                            ),
                        )
                    }
                }
            }
            val loadedDrivers = mutableListOf<DriverProfile>()
            root.optJSONArray("drivers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { decodeDriver(it)?.let(loadedDrivers::add) }
                }
            }
            val (reconciledFleet, reconciledDrivers) = DriverSystem.reconcileFleetDrivers(fleet, loadedDrivers)
            val loadedPool = mutableListOf<DriverCandidate>()
            root.optJSONArray("hirePool")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { decodeCandidate(it)?.let(loadedPool::add) }
                }
            }
            val loadedDay = root.optInt("day", 1)
            val finalPool = loadedPool.ifEmpty {
                DriverSystem.generateHirePool(seed = loadedDay * 7 + reconciledFleet.size, day = loadedDay)
            }
            val nwHist = mutableListOf<Float>()
            val nwArr = root.optJSONArray("nwHist")
            if (nwArr != null) {
                for (i in 0 until nwArr.length()) nwHist.add(nwArr.getDouble(i).toFloat())
            }
            val regionName = root.optString("region", WorldRegion.EUROPE.name)
            val region = runCatching { WorldRegion.valueOf(regionName) }.getOrDefault(WorldRegion.EUROPE)
            val hq = root.optString("hq", "RTM").takeIf { it in WorldCatalog.hubsByCode } ?: "RTM"
            val routes = mutableListOf<OpenedRoute>()
            val routesArr = root.optJSONArray("routes")
            if (routesArr != null) {
                for (i in 0 until routesArr.length()) {
                    val ro = routesArr.getJSONObject(i)
                    runCatching {
                        routes.add(
                            OpenedRoute(
                                id = ro.getString("id"),
                                originCode = ro.getString("o"),
                                destCode = ro.getString("d"),
                                mode = TransportMode.valueOf(ro.getString("mode")),
                                distanceKm = ro.getDouble("dist"),
                                purchaseCost = ro.getDouble("cost"),
                                dailyDemandTons = ro.optInt("tons", 100),
                                demandScore = ro.optInt("score", 80),
                                openedDay = ro.optInt("day", 1),
                            ),
                        )
                    }
                }
            }
            val hubLevels = mutableMapOf<String, Int>()
            val hubLvObj = root.optJSONObject("hubLv")
            if (hubLvObj != null) {
                val keys = hubLvObj.keys()
                while (keys.hasNext()) {
                    val code = keys.next()
                    if (code in WorldCatalog.hubsByCode) {
                        hubLevels[code] = hubLvObj.optInt(code, 1).coerceAtLeast(1)
                    }
                }
            }
            val hubFuel = mutableMapOf<String, Double>()
            root.optJSONObject("hubFuel")?.let { obj ->
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val code = keys.next()
                    if (code in WorldCatalog.hubsByCode) {
                        hubFuel[code] = obj.optDouble(code, 18_000.0).coerceAtLeast(0.0)
                    }
                }
            }
            val hubChargers = mutableSetOf<String>()
            root.optJSONArray("hubChargers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val code = arr.optString(i)
                    if (code in WorldCatalog.hubsByCode) hubChargers.add(code)
                }
            }
            val legacyDebt = root.optDouble("debt", 0.0)
            val savedLoans = buildList {
                root.optJSONArray("loans")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val lo = arr.optJSONObject(i) ?: continue
                        val rem = lo.optDouble("remB", 0.0)
                        if (rem <= 0.5) continue
                        add(
                            LoanFacility(
                                id = lo.optString("id", "ln_$i"),
                                bankId = lo.optString("bankId", "continental_trust"),
                                bankName = lo.optString("bankName", "Continental Commercial Trust"),
                                originalPrincipal = lo.optDouble("origP", rem).coerceAtLeast(rem),
                                remainingBalance = rem,
                                dailyRatePct = lo.optDouble("rate", 1.10),
                                originationDay = lo.optInt("origDay", 1),
                                termDays = lo.optInt("term", 14).coerceAtLeast(1),
                                daysRemaining = lo.optInt("daysRem", 14).coerceAtLeast(1),
                                autoPayEnabled = lo.optBoolean("autoPay", true),
                            ),
                        )
                    }
                }
            }
            val migratedLoans = if (savedLoans.isEmpty() && legacyDebt > 1.0) {
                listOf(
                    LoanFacility(
                        id = "ln_legacy",
                        bankId = "continental_trust",
                        bankName = "Continental Commercial Trust",
                        originalPrincipal = legacyDebt,
                        remainingBalance = legacyDebt,
                        dailyRatePct = 1.10,
                        originationDay = root.optInt("day", 1),
                        termDays = 14,
                        daysRemaining = 14,
                        autoPayEnabled = true,
                    ),
                )
            } else savedLoans
            val effectiveDebt = if (migratedLoans.isNotEmpty()) migratedLoans.sumOf { it.remainingBalance } else 0.0
            val savedLedger = buildList {
                root.optJSONArray("ledger")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val tx = arr.optJSONObject(i) ?: continue
                        val cat = runCatching { FinanceTxnCategory.valueOf(tx.optString("cat")) }.getOrNull() ?: continue
                        val modeStr = tx.optString("mode", "")
                        val mode = if (modeStr.isNotBlank()) runCatching { TransportMode.valueOf(modeStr) }.getOrNull() else null
                        add(
                            FinanceTransaction(
                                id = tx.optLong("id", i.toLong()),
                                day = tx.optInt("day", 1),
                                hour = tx.optInt("hour", 0),
                                category = cat,
                                title = tx.optString("title"),
                                detail = tx.optString("detail"),
                                amount = tx.optDouble("amt", 0.0),
                                balanceAfter = tx.optDouble("bal", 0.0),
                                mode = mode,
                            ),
                        )
                    }
                }
            }
            val savedActiveDiv = runCatching {
                val rawDiv = root.optString("activeDiv", "")
                if (rawDiv.isNotBlank()) TransportMode.valueOf(rawDiv)
                else reconciledFleet.firstOrNull()?.mode ?: TransportMode.ROAD
            }.getOrDefault(reconciledFleet.firstOrNull()?.mode ?: TransportMode.ROAD)
            MeridianUiState(
                companyName = root.optString("companyName", "Meridian Europe").ifBlank { "Meridian Europe" },
                companyLogoIndex = root.optInt("logoIdx", 0).coerceIn(0, CompanyLogoCatalog.presets.lastIndex),
                hqHubCode = hq,
                activeRegion = region,
                activeDivision = savedActiveDiv,
                hasExistingSave = true,
                showWelcomeScreen = true,
                wizardCompleted = root.optBoolean("wizDone", true),
                showWelcomeOverlay = root.optBoolean("welcomePop", false),
                guideStepIndex = root.optInt("guideIdx", -1),
                lastSavedEpochMs = root.optLong("savedAt", System.currentTimeMillis()),
                simSpeed = 3,
                gameDay = root.optInt("day", 1),
                gameHourFloat = root.optDouble("hour", 6.0),
                cash = root.optDouble("cash", 148_500.0),
                gold = root.optInt("gold", 75),
                loanDebt = effectiveDebt,
                loans = migratedLoans,
                savingsBalance = root.optDouble("savingsBal", 0.0).coerceAtLeast(0.0),
                savingsInterestEarned = root.optDouble("savingsInt", 0.0).coerceAtLeast(0.0),
                ledger = savedLedger,
                dieselPrice = root.optDouble("diesel", 1.62),
                jetFuelPrice = root.optDouble("jetFuel", 0.94),
                totalRevenue = root.optDouble("rev", 0.0),
                totalFuelExpense = root.optDouble("fuelExp", 0.0),
                totalMaintenanceExpense = root.optDouble("maintExp", 0.0),
                totalPayrollExpense = root.optDouble("payExp", 0.0),
                totalInterestExpense = root.optDouble("intExp", 0.0),
                totalCapexExpense = root.optDouble("capexExp", 0.0),
                totalPermitExpense = root.optDouble("permitExp", 0.0),
                totalCo2Tons = root.optDouble("co2", 0.0),
                reputationXp = root.optInt("xp", 0),
                totalDeliveries = root.optInt("deliv", 0),
                onTimeDeliveries = root.optInt("onTime", 0),
                unlockedHubCodes = if (hubs.isEmpty()) setOf(hq) else hubs,
                hubLevels = hubLevels,
                hubFuelStorageLiters = hubFuel,
                pendingFuelOrders = buildList {
                    root.optJSONArray("pendingFuelOrders")?.let { arr ->
                        for (i in 0 until arr.length()) {
                            val o = arr.optJSONObject(i) ?: continue
                            add(
                                PendingFuelOrder(
                                    id = o.optString("id"),
                                    hubCode = o.optString("hubCode"),
                                    liters = o.optDouble("liters", 0.0),
                                    costPaid = o.optDouble("costPaid", 0.0),
                                    discountPct = o.optInt("discountPct", 0),
                                    arrivalEpochMs = o.optLong("arrivalEpochMs", 0L),
                                ),
                            )
                        }
                    }
                },
                hubChargingStations = hubChargers,
                activePermits = buildSet {
                    root.optJSONArray("activePermits")?.let { arr ->
                        for (i in 0 until arr.length()) add(arr.optString(i))
                    }
                },
                borderPreClearanceEnabled = root.optBoolean("borderPreClearance", false),
                openedRoutes = routes,
                fleet = reconciledFleet,
                trailers = trailers,
                drivers = reconciledDrivers,
                hirePool = finalPool,
                netWorthHistory = if (nwHist.isEmpty()) listOf(148500f, 148500f) else nwHist,
                soundEnabled = root.optBoolean("sound", true),
                musicEnabled = root.optBoolean("musicOn", true),
                ambientEnabled = root.optBoolean("ambOn", true),
                sfxEnabled = root.optBoolean("sfxOn", true),
                selectedMusicTrack = runCatching {
                    MusicTrack.valueOf(root.optString("musicTrack", MusicTrack.HORIZON_CRUISE.name))
                }.getOrDefault(MusicTrack.HORIZON_CRUISE),
                claimedAchievementTiers = buildMap {
                    root.optJSONObject("achTiers")?.let { obj ->
                        val keys = obj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = obj.optInt(k, 0)
                            if (v > 0) put(k, v)
                        }
                    }
                },
                claimedAchievementBadges = buildSet {
                    root.optJSONArray("achBadges")?.let { arr ->
                        for (i in 0 until arr.length()) {
                            val id = arr.optString(i)
                            if (id.isNotBlank()) add(id)
                        }
                    }
                },
            )
        }.getOrNull()
    }

    fun clear() {
        prefs.edit().remove(KEY_SAVE).apply()
    }

    private fun encodeUnit(u: FleetUnit): JSONObject = JSONObject().apply {
        put("id", u.id)
        put("call", u.callsign)
        put("tpl", u.templateId)
        put("name", u.modelName)
        put("mode", u.mode.name)
        put("pay", u.payloadTons)
        put("spd", u.cruiseSpeedKmh)
        put("burn", u.fuelBurnPerKm)
        put("upkeep", u.upkeepPerHour)
        put("hub", u.currentHubCode)
        put("cond", u.conditionPct)
        put("odo", u.odometerKm)
        put("drvId", u.driverId)
        put("drv", u.driverName)
        put("fat", u.driverFatiguePct)
        put("st", u.status.name)
        put("stT", u.statusTimerHours)
        put("opSt", u.operationalState.name)
        put("curSpd", u.currentSpeedKmh)
        put("tgtSpd", u.targetSpeedKmh)
        put("fuelPct", u.fuelPct)
        put("engOn", u.engineRunning)
        put("phT", u.phaseTimerHours)
        put("hosH", u.drivingHoursSinceRest)
        put("dotV", u.dotViolationsCount)
        put("lp", u.lifetimeProfit)
        put("dc", u.deliveriesCompleted)
        put("pp", u.purchasePrice)
        put("cmc", u.cumulativeMaintenanceCost)
        put("inc", u.incidentsCount)
        put("age", u.ageRating)
        put("liv", u.liveryIndex)
        put("cfg", u.cargoConfig)
        put("chs", u.chassis.name)
        put("eng", u.engine.name)
        put("cab", u.cabin.name)
        put("tnk", u.tank.name)
        put("tir", u.tire.name)
        put("rng", u.maxRangeKm)
        put("plt", u.plateNumber)
        put("greg", u.isGovRegistered)
        put("bob", u.isBobtail)
        u.assignment?.let { a ->
            put("asg", JSONObject().apply {
                put("cid", a.contractId)
                put("o", a.originCode)
                put("d", a.destCode)
                put("cargo", a.cargo.name)
                put("eqType", a.equipmentType.name)
                put("prodName", a.productName)
                put("prodTag", a.handlingTag)
                put("p", a.payloadTons)
                put("td", a.totalDistanceKm)
                put("tr", a.traveledKm)
                put("payout", a.payout)
                put("bonus", a.urgentBonus)
                put("pen", a.penaltyFee)
                put("el", a.elapsedHours)
                put("sla", a.slaDeadlineHours)
                put("fuel", a.fuelCostPaid)
                put("wx", a.weatherImpacted)
            })
        }
    }

    private fun decodeUnit(o: JSONObject): FleetUnit {
        val unitMode = TransportMode.valueOf(o.getString("mode"))
        val tplId = o.getString("tpl")
        val unitCfg = o.optString("cfg", "Balanced")
        val fallbackEq = EquipmentType.resolveFromConfig(unitCfg, unitMode, tplId)
        val asg = o.optJSONObject("asg")?.let { a ->
            val eqStr = a.optString("eqType", "")
            val resolvedEq = runCatching { EquipmentType.valueOf(eqStr) }.getOrNull() ?: fallbackEq
            ActiveAssignment(
                contractId = a.getString("cid"),
                originCode = a.getString("o"),
                destCode = a.getString("d"),
                cargo = CargoType.valueOf(a.getString("cargo")),
                equipmentType = resolvedEq,
                productName = a.optString("prodName", ""),
                handlingTag = a.optString("prodTag", ""),
                payloadTons = a.getDouble("p"),
                totalDistanceKm = a.getDouble("td"),
                traveledKm = a.getDouble("tr"),
                payout = a.getDouble("payout"),
                urgentBonus = a.getDouble("bonus"),
                penaltyFee = a.getDouble("pen"),
                elapsedHours = a.getDouble("el"),
                slaDeadlineHours = a.getDouble("sla"),
                fuelCostPaid = a.getDouble("fuel"),
                weatherImpacted = a.optBoolean("wx", false),
            )
        }
        return FleetUnit(
            id = o.getString("id"),
            callsign = o.getString("call"),
            templateId = o.getString("tpl"),
            modelName = o.getString("name"),
            mode = TransportMode.valueOf(o.getString("mode")),
            payloadTons = o.getDouble("pay"),
            cruiseSpeedKmh = o.getDouble("spd"),
            fuelBurnPerKm = o.getDouble("burn"),
            upkeepPerHour = o.getDouble("upkeep"),
            currentHubCode = o.getString("hub"),
            conditionPct = o.optDouble("cond", 95.0),
            odometerKm = o.optDouble("odo", 0.0),
            driverId = o.optString("drvId", ""),
            driverName = o.optString("drv", "A. Crew"),
            driverFatiguePct = o.optDouble("fat", 10.0),
            status = UnitStatus.valueOf(o.optString("st", UnitStatus.IDLE.name)),
            statusTimerHours = o.optDouble("stT", 0.0),
            operationalState = runCatching {
                OperationalState.valueOf(o.optString("opSt", OperationalState.STATIONED.name))
            }.getOrDefault(OperationalState.STATIONED),
            currentSpeedKmh = o.optDouble("curSpd", 0.0),
            targetSpeedKmh = o.optDouble("tgtSpd", 0.0),
            fuelPct = o.optDouble("fuelPct", 100.0).coerceIn(0.0, 100.0),
            engineRunning = o.optBoolean("engOn", false),
            phaseTimerHours = o.optDouble("phT", 0.0),
            drivingHoursSinceRest = o.optDouble("hosH", 0.0).coerceAtLeast(0.0),
            dotViolationsCount = o.optInt("dotV", 0).coerceAtLeast(0),
            assignment = asg,
            lifetimeProfit = o.optDouble("lp", 0.0),
            deliveriesCompleted = o.optInt("dc", 0),
            purchasePrice = o.optDouble("pp", 0.0),
            cumulativeMaintenanceCost = o.optDouble("cmc", 0.0),
            incidentsCount = o.optInt("inc", 0),
            ageRating = o.optDouble("age", 1.0),
            liveryIndex = o.optInt("liv", 0),
            cargoConfig = o.optString("cfg", "Balanced"),
            chassis = runCatching { ChassisConfig.valueOf(o.optString("chs", "")) }.getOrNull() ?: ChassisConfig.CHASSIS_4X2,
            engine = runCatching { EngineOption.valueOf(o.optString("eng", "")) }.getOrNull() ?: EngineOption.ENG_D13_460,
            cabin = runCatching { CabinOption.valueOf(o.optString("cab", "")) }.getOrNull() ?: CabinOption.CAB_SLEEPER,
            tank = runCatching { TankOption.valueOf(o.optString("tnk", "")) }.getOrNull() ?: TankOption.TANK_1000,
            tire = runCatching { TireOption.valueOf(o.optString("tir", "")) }.getOrNull() ?: TireOption.TIRE_ALL_ROUTE,
            maxRangeKm = o.optInt("rng", 2400),
            plateNumber = o.optString("plt", ""),
            isGovRegistered = o.optBoolean("greg", false),
            isBobtail = o.optBoolean("bob", false),
        )
    }

    private fun encodeDriver(d: DriverProfile): JSONObject = JSONObject().apply {
        put("id", d.id)
        put("name", d.name)
        put("nat", d.nationalityCode)
        put("age", d.age)
        put("exp", d.yearsExperience)
        put("seed", d.portraitSeed)
        if (d.assignedUnitId != null) put("unit", d.assignedUnitId)
        put("traits", JSONArray(d.traits.map { it.name }))
        put("permits", JSONArray(d.permits.map { it.name }))
        put("eco", d.ecoDrivingLv)
        put("end", d.enduranceLv)
        put("saf", d.safetyCareLv)
        put("pace", d.logisticsPaceLv)
        put("sal", d.dailySalary)
        put("xp", d.xp)
        put("trips", d.tripsCompleted)
        put("km", d.kmDriven)
        put("fat", d.fatiguePct)
    }

    private fun decodeDriver(o: JSONObject): DriverProfile? = runCatching {
        val traits = buildList {
            o.optJSONArray("traits")?.let { arr ->
                for (i in 0 until arr.length()) {
                    runCatching { DriverTrait.valueOf(arr.getString(i)) }.getOrNull()?.let(::add)
                }
            }
        }.ifEmpty { listOf(DriverTrait.IRON_STAMINA) }
        val permits = buildSet {
            add(DriverPermit.CLASS_CE)
            o.optJSONArray("permits")?.let { arr ->
                for (i in 0 until arr.length()) {
                    runCatching { DriverPermit.valueOf(arr.getString(i)) }.getOrNull()?.let(::add)
                }
            }
        }
        DriverProfile(
            id = o.getString("id"),
            name = o.getString("name"),
            nationalityCode = o.optString("nat", "SE"),
            age = o.optInt("age", 34),
            yearsExperience = o.optInt("exp", 5),
            portraitSeed = o.optInt("seed", 0),
            assignedUnitId = o.optString("unit", "").ifBlank { null },
            traits = traits,
            permits = permits,
            ecoDrivingLv = o.optInt("eco", 1).coerceIn(1, 5),
            enduranceLv = o.optInt("end", 1).coerceIn(1, 5),
            safetyCareLv = o.optInt("saf", 1).coerceIn(1, 5),
            logisticsPaceLv = o.optInt("pace", 1).coerceIn(1, 5),
            dailySalary = o.optDouble("sal", 240.0),
            xp = o.optInt("xp", 0),
            tripsCompleted = o.optInt("trips", 0),
            kmDriven = o.optDouble("km", 0.0),
            fatiguePct = o.optDouble("fat", 8.0),
        )
    }.getOrNull()

    private fun encodeCandidate(c: DriverCandidate): JSONObject = JSONObject().apply {
        put("id", c.id)
        put("name", c.name)
        put("nat", c.nationalityCode)
        put("age", c.age)
        put("exp", c.yearsExperience)
        put("seed", c.portraitSeed)
        put("traits", JSONArray(c.traits.map { it.name }))
        put("permits", JSONArray(c.permits.map { it.name }))
        put("eco", c.ecoDrivingLv)
        put("end", c.enduranceLv)
        put("saf", c.safetyCareLv)
        put("pace", c.logisticsPaceLv)
        put("cost", c.hireCost)
        put("sal", c.dailySalary)
        put("tier", c.tierLabel)
    }

    private fun decodeCandidate(o: JSONObject): DriverCandidate? = runCatching {
        val traits = buildList {
            o.optJSONArray("traits")?.let { arr ->
                for (i in 0 until arr.length()) {
                    runCatching { DriverTrait.valueOf(arr.getString(i)) }.getOrNull()?.let(::add)
                }
            }
        }.ifEmpty { listOf(DriverTrait.IRON_STAMINA) }
        val permits = buildSet {
            add(DriverPermit.CLASS_CE)
            o.optJSONArray("permits")?.let { arr ->
                for (i in 0 until arr.length()) {
                    runCatching { DriverPermit.valueOf(arr.getString(i)) }.getOrNull()?.let(::add)
                }
            }
        }
        DriverCandidate(
            id = o.getString("id"),
            name = o.getString("name"),
            nationalityCode = o.optString("nat", "SE"),
            age = o.optInt("age", 30),
            yearsExperience = o.optInt("exp", 3),
            portraitSeed = o.optInt("seed", 0),
            traits = traits,
            permits = permits,
            ecoDrivingLv = o.optInt("eco", 1).coerceIn(1, 5),
            enduranceLv = o.optInt("end", 1).coerceIn(1, 5),
            safetyCareLv = o.optInt("saf", 1).coerceIn(1, 5),
            logisticsPaceLv = o.optInt("pace", 1).coerceIn(1, 5),
            hireCost = o.optDouble("cost", 2_500.0),
            dailySalary = o.optDouble("sal", 220.0),
            tierLabel = o.optString("tier", "PRO"),
        )
    }.getOrNull()

    /**
     * Upgrades legacy save JSON payloads to [CURRENT_SCHEMA_VERSION] in-place so updates
     * never silently drop player progress or crash on newly introduced keys.
     */
    internal fun migrateIfNeeded(root: JSONObject): JSONObject {
        val version = root.optInt(KEY_SCHEMA_VERSION, 1)
        if (version < 2) {
            if (!root.has("pendingFuelOrders")) root.put("pendingFuelOrders", JSONArray())
            if (!root.has("activePermits")) root.put("activePermits", JSONArray())
            if (!root.has("borderPreClearance")) root.put("borderPreClearance", false)
            if (!root.has("hubFuel")) root.put("hubFuel", JSONObject())
            if (!root.has("hubChargers")) root.put("hubChargers", JSONArray())
            root.put(KEY_SCHEMA_VERSION, 2)
        }
        return root
    }

    private fun hqFallback(root: JSONObject): String =
        root.optString("hq", "RTM").takeIf { it in WorldCatalog.hubsByCode } ?: "RTM"

    private companion object {
        const val KEY_SAVE = "state_json"
        const val KEY_SCHEMA_VERSION = "schemaVersion"
        const val CURRENT_SCHEMA_VERSION = 2
    }
}
