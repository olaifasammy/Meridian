package com.example.game

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Reverse-auction freight tender system ported from truckgame's BiddingEngine.
 * Lowest bid wins the contract when the auction timer expires.
 */
data class BidHistoryItem(
    val bidderId: String,
    val bidderName: String,
    val amount: Double,
    val timeEpochMs: Long,
)

data class JobAuction(
    val id: String,
    val originCode: String,
    val destCode: String,
    val originName: String,
    val destName: String,
    val cargoName: String,
    val cargoType: CargoType,
    val equipmentType: EquipmentType,
    val mode: TransportMode,
    val distanceKm: Double,
    val weightTons: Double,
    val startingBid: Double,
    val currentBid: Double,
    val currentWinnerId: String,
    val currentWinnerName: String,
    val expiresAtMs: Long,
    val durationMs: Long = 120_000L,
    val bidHistory: List<BidHistoryItem> = emptyList(),
)

data class CompetitorBidder(
    val id: String,
    val name: String,
    val region: String, // EU | NA | AF | AS
    val aggression: Double,
)

object BiddingSystem {
    const val AUCTION_DURATION_MS = 120_000L
    const val WON_JOB_EXPIRY_HOURS = 18.0
    const val MAX_ACTIVE_AUCTIONS = 5
    const val DAILY_FREE_BID_WINS = 5

    private val competitors = listOf(
        // Europe
        CompetitorBidder("eu_1", "Vanguard Trans-European", "EU", 0.95),
        CompetitorBidder("eu_2", "Kuehne & Nordic Line", "EU", 1.15),
        CompetitorBidder("eu_3", "Bavarian Intermodal", "EU", 0.85),
        CompetitorBidder("eu_4", "Rotterdam Port Haulage", "EU", 1.25),
        CompetitorBidder("eu_5", "Alpine Express Transit", "EU", 1.05),
        // North America
        CompetitorBidder("na_1", "Great Lakes Freightways", "NA", 1.20),
        CompetitorBidder("na_2", "Interstate 80 Heavy Haul", "NA", 1.10),
        CompetitorBidder("na_3", "Lone Star Overland", "NA", 0.90),
        CompetitorBidder("na_4", "Rocky Mountain Transit", "NA", 1.00),
        // Africa
        CompetitorBidder("af_1", "Trans-Sahara Corridor", "AF", 1.05),
        CompetitorBidder("af_2", "Atlas Maritime & Road", "AF", 1.15),
        CompetitorBidder("af_3", "Savannah Heavy Express", "AF", 0.92),
        // Asia
        CompetitorBidder("as_1", "Silk Road Intermodal", "AS", 1.18),
        CompetitorBidder("as_2", "Pacific Rim Carriers", "AS", 1.10),
        CompetitorBidder("as_3", "Indus Heavy Logistics", "AS", 0.96),
    )

    private fun regionOfHub(hubCode: String): String {
        val hub = WorldCatalog.hubsByCode[hubCode] ?: return "EU"
        val r = hub.region.name.uppercase()
        return when {
            "AFRICA" in r -> "AF"
            "AMERICA" in r -> "NA"
            "ASIA" in r || "MIDDLE" in r || "OCEANIA" in r -> "AS"
            else -> "EU"
        }
    }

    private fun pickCompetitor(region: String): CompetitorBidder {
        val pool = competitors.filter { it.region == region }.ifEmpty { competitors }
        return pool[Random.nextInt(pool.size)]
    }

    fun createAuctionFromContract(
        contract: ContractOffer,
        nowMs: Long = System.currentTimeMillis(),
        durationMs: Long = AUCTION_DURATION_MS,
    ): JobAuction {
        val base = (contract.basePayout + contract.urgentBonus).coerceAtLeast(1_500.0)
        // Reverse-auction starting tender sits 12–22% above standard board pay
        val startingBid = ((base * (1.12 + Random.nextDouble() * 0.10)) / 50.0).roundToInt() * 50.0
        val originName = WorldCatalog.hubsByCode[contract.originCode]?.name ?: contract.originCode
        val destName = WorldCatalog.hubsByCode[contract.destCode]?.name ?: contract.destCode
        return JobAuction(
            id = "auc_${contract.id}_${nowMs % 100_000}",
            originCode = contract.originCode,
            destCode = contract.destCode,
            originName = originName,
            destName = destName,
            cargoName = contract.productName,
            cargoType = contract.cargo,
            equipmentType = contract.equipmentType,
            mode = contract.mode,
            distanceKm = contract.distanceKm,
            weightTons = contract.payloadTons,
            startingBid = startingBid,
            currentBid = startingBid,
            currentWinnerId = "none",
            currentWinnerName = "Awaiting tenders",
            expiresAtMs = nowMs + durationMs,
            durationMs = durationMs,
            bidHistory = emptyList(),
        )
    }

    fun ensureActiveAuctions(
        existing: List<JobAuction>,
        contracts: List<ContractOffer>,
        nowMs: Long = System.currentTimeMillis(),
    ): List<JobAuction> {
        if (existing.size >= MAX_ACTIVE_AUCTIONS) return existing
        val pool = contracts.filter { c ->
            c.mode == TransportMode.ROAD && existing.none { it.originCode == c.originCode && it.destCode == c.destCode }
        }.ifEmpty { contracts.filter { it.mode == TransportMode.ROAD } }
        if (pool.isEmpty()) return existing
        val result = existing.toMutableList()
        val shuffled = pool.shuffled()
        for (c in shuffled) {
            if (result.size >= MAX_ACTIVE_AUCTIONS) break
            // Stagger durations slightly so timers feel live and organic
            val dur = AUCTION_DURATION_MS - Random.nextLong(0, 35_000L)
            result.add(createAuctionFromContract(c, nowMs, dur))
        }
        return result
    }

    fun simulateCompetitorBid(
        auc: JobAuction,
        playerWins: Int,
        nowMs: Long = System.currentTimeMillis(),
    ): Pair<JobAuction, Boolean> {
        val timeLeft = auc.expiresAtMs - nowMs
        if (timeLeft <= 0L) return auc to false

        val competitor = pickCompetitor(regionOfHub(auc.originCode))
        val pressure = (playerWins * 0.02).coerceAtMost(0.08)
        val profitFloor = auc.startingBid * (0.68 - pressure + Random.nextDouble() * 0.08)
        if (auc.currentBid <= profitFloor) return auc to false

        val dropPct = 0.01 + (Random.nextDouble() * 0.025 * competitor.aggression)
        var newBid = (auc.currentBid * (1.0 - dropPct)).roundToInt().toDouble()
        if (timeLeft < 12_000L) {
            newBid = auc.currentBid - floor(120.0 + Random.nextDouble() * 380.0)
        }
        newBid = max(newBid, profitFloor.roundToInt().toDouble())

        if (newBid < auc.currentBid && auc.currentWinnerId != competitor.id) {
            val wasPlayer = auc.currentWinnerId == "player"
            val entry = BidHistoryItem(
                bidderId = competitor.id,
                bidderName = competitor.name,
                amount = newBid,
                timeEpochMs = nowMs,
            )
            return auc.copy(
                currentBid = newBid,
                currentWinnerId = competitor.id,
                currentWinnerName = competitor.name,
                bidHistory = (listOf(entry) + auc.bidHistory).take(10),
            ) to wasPlayer
        }
        return auc to false
    }

    fun toWonContract(auc: JobAuction): ContractOffer {
        val payout = (auc.currentBid * 1.03).roundToInt().toDouble()
        val deadlineH = (auc.distanceKm / 65.0) + 14.0
        return ContractOffer(
            id = "bidwon_${auc.id}",
            originCode = auc.originCode,
            destCode = auc.destCode,
            mode = auc.mode,
            cargo = auc.cargoType,
            equipmentType = auc.equipmentType,
            productName = "[BID WON] ${auc.cargoName}",
            handlingTag = "TENDER",
            payloadTons = auc.weightTons,
            distanceKm = auc.distanceKm,
            basePayout = payout,
            urgentBonus = 0.0,
            penaltyFee = (payout * 0.18).roundToInt().toDouble(),
            slaHours = deadlineH,
            expiresInHours = WON_JOB_EXPIRY_HOURS,
        )
    }
}
