package com.example.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Core deterministic unit tests covering economy math, fuel markets,
 * DOT compliance/HOS enforcement, and reverse-auction bidding.
 */
class CoreSystemsUnitTest {

    private fun sampleRoadUnit(
        conditionPct: Double = 90.0,
        fatiguePct: Double = 20.0,
        hosHours: Double = 3.0,
        registered: Boolean = true,
        fuelPct: Double = 80.0,
    ): FleetUnit = FleetUnit(
        id = "u_test_1",
        callsign = "TEST-01",
        modelName = "Test Semi",
        mode = TransportMode.ROAD,
        equipmentType = EquipmentType.CURTAINSIDER,
        driverName = "Test Driver",
        homeHubCode = "RTM",
        currentHubCode = "RTM",
        payloadCapacityTons = 24.0,
        cruiseSpeedKmh = 88.0,
        maxRangeKm = 1_200,
        purchasePrice = 120_000.0,
        conditionPct = conditionPct,
        driverFatiguePct = fatiguePct,
        drivingHoursSinceRest = hosHours,
        fuelPct = fuelPct,
        isGovRegistered = registered,
    )

    @Test
    fun fuelBulkDiscountTiers_applyCorrectly() {
        assertEquals(0, fuelBulkDiscountPct(1_000.0))
        assertEquals(0, fuelBulkDiscountPct(4_999.0))
        assertEquals(5, fuelBulkDiscountPct(5_000.0))
        assertEquals(5, fuelBulkDiscountPct(14_999.0))
        assertEquals(9, fuelBulkDiscountPct(15_000.0))
        assertEquals(12, fuelBulkDiscountPct(25_000.0))
    }

    @Test
    fun dynamicCityFuelPrice_staysWithinReasonableBounds() {
        val hubs = WorldCatalog.hubs.take(10)
        for (hub in hubs) {
            for (day in 1..15) {
                val p = dynamicCityFuelPrice(hub, day, baseDieselPrice = 1.60)
                assertTrue("Price out of bounds for ${hub.code} day $day: $p", p in 0.95..3.20)
            }
        }
    }

    @Test
    fun dotCompliance_rewardsCleanUnitAndFlagsViolations() {
        val clean = sampleRoadUnit(conditionPct = 95.0, fatiguePct = 15.0, hosHours = 2.0, registered = true)
        assertEquals(DotStatus.COMPLIANT, DotAndRoadsideSystem.evaluateDotStatus(clean))
        assertEquals(100, DotAndRoadsideSystem.complianceScore(clean))

        val unregistered = sampleRoadUnit(registered = false)
        assertEquals(DotStatus.WARNING, DotAndRoadsideSystem.evaluateDotStatus(unregistered))

        val oos = sampleRoadUnit(conditionPct = 25.0, hosHours = 13.0, fatiguePct = 90.0)
        assertEquals(DotStatus.OUT_OF_SERVICE, DotAndRoadsideSystem.evaluateDotStatus(oos))
    }

    @Test
    fun remainingHosHours_clampsAtZero() {
        assertEquals(8.0, DotAndRoadsideSystem.remainingHosHours(sampleRoadUnit(hosHours = 3.0)), 0.001)
        assertEquals(0.0, DotAndRoadsideSystem.remainingHosHours(sampleRoadUnit(hosHours = 14.0)), 0.001)
    }

    @Test
    fun roadsideRefuelCost_hasMarkupAndScalesWithMissingFuel() {
        val low = sampleRoadUnit(fuelPct = 15.0)
        val mid = sampleRoadUnit(fuelPct = 55.0)
        val (litersLow, costLow) = DotAndRoadsideSystem.estimateRoadsideRefuelCost(low, 1.50, 1.20)
        val (litersMid, costMid) = DotAndRoadsideSystem.estimateRoadsideRefuelCost(mid, 1.50, 1.20)
        assertTrue(litersLow > litersMid)
        assertTrue(costLow > costMid)
        assertEquals(litersLow * 1.50 * DotAndRoadsideSystem.ROADSIDE_PRICE_MARKUP, costLow, 0.01)
    }

    @Test
    fun biddingSystem_createsReverseAuctionAndWonContract() {
        val contract = ContractOffer(
            id = "c_1",
            originCode = "RTM",
            destCode = "HAM",
            mode = TransportMode.ROAD,
            cargo = CargoType.GENERAL,
            payloadTons = 18.0,
            distanceKm = 460.0,
            basePayout = 4_000.0,
            urgentBonus = 500.0,
            penaltyFee = 800.0,
            slaHours = 16.0,
            expiresInHours = 12.0,
        )
        val auc = BiddingSystem.createAuctionFromContract(contract, nowMs = 1_000_000L)
        assertTrue(auc.startingBid > contract.basePayout)
        assertEquals(auc.startingBid, auc.currentBid, 0.001)
        assertEquals("none", auc.currentWinnerId)

        val won = BiddingSystem.toWonContract(auc.copy(currentBid = 3_600.0, currentWinnerId = "player"))
        assertTrue(won.productName.startsWith("[BID WON]"))
        assertTrue(won.basePayout >= 3_600.0)
        assertFalse(won.id.isBlank())
    }
}
