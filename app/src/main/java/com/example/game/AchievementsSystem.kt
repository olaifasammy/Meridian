package com.example.game

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald
import kotlin.math.pow
import kotlin.math.roundToInt

enum class AchievementCategory(val label: String) {
    ALL("All"),
    OPERATIONS("Operations"),
    FLEET("Fleet"),
    NETWORK("Network"),
    FINANCE("Finance"),
}

@Immutable
data class AchievementReward(
    val cash: Double,
    val gold: Int,
    val xp: Int,
)

@Immutable
data class EndlessMissionStatus(
    val trackId: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val accent: Color,
    val currentTier: Int, // 1-based next claimable tier
    val currentValue: Long,
    val targetValue: Long,
    val isCurrency: Boolean,
    val unitSuffix: String,
    val reward: AchievementReward,
    val totalClaimedTiers: Int,
) {
    val progress: Float
        get() = if (targetValue <= 0L) 1f else (currentValue.toDouble() / targetValue.toDouble()).toFloat().coerceIn(0f, 1f)
    val isReadyToClaim: Boolean
        get() = currentValue >= targetValue
}

@Immutable
data class MilestoneBadgeStatus(
    val badgeId: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val accent: Color,
    val currentValue: Long,
    val targetValue: Long,
    val reward: AchievementReward,
    val isClaimed: Boolean,
) {
    val progress: Float
        get() = if (targetValue <= 0L) 1f else (currentValue.toDouble() / targetValue.toDouble()).toFloat().coerceIn(0f, 1f)
    val isUnlocked: Boolean
        get() = currentValue >= targetValue
    val isReadyToClaim: Boolean
        get() = isUnlocked && !isClaimed
}

private data class EndlessTrackDef(
    val id: String,
    val title: String,
    val verbTemplate: String,
    val category: AchievementCategory,
    val accent: Color,
    val thresholds: List<Long>,
    val endlessStep: Long,
    val endlessMult: Double?,
    val baseCashReward: Double,
    val baseGoldReward: Int,
    val baseXpReward: Int,
    val isCurrency: Boolean = false,
    val unitSuffix: String = "",
    val metricExtractor: (MeridianUiState) -> Long,
)

private data class MilestoneBadgeDef(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val accent: Color,
    val targetValue: Long,
    val reward: AchievementReward,
    val metricExtractor: (MeridianUiState) -> Long,
)

object AchievementsCatalog {

    private val endlessTracks: List<EndlessTrackDef> = listOf(
        EndlessTrackDef(
            id = "track_deliveries",
            title = "Freight Throughput",
            verbTemplate = "Complete %s total freight deliveries",
            category = AchievementCategory.OPERATIONS,
            accent = SignalEmerald,
            thresholds = listOf(1L, 5L, 15L, 35L, 70L, 125L, 220L, 380L, 620L, 1_000L),
            endlessStep = 450L,
            endlessMult = null,
            baseCashReward = 1_800.0,
            baseGoldReward = 2,
            baseXpReward = 65,
            metricExtractor = { it.totalDeliveries.toLong() },
        ),
        EndlessTrackDef(
            id = "track_sla",
            title = "Clockwork Precision",
            verbTemplate = "Deliver %s shipments on time within SLA",
            category = AchievementCategory.OPERATIONS,
            accent = MaritimeCyan,
            thresholds = listOf(2L, 8L, 20L, 45L, 90L, 160L, 280L, 450L, 750L),
            endlessStep = 320L,
            endlessMult = null,
            baseCashReward = 2_200.0,
            baseGoldReward = 2,
            baseXpReward = 75,
            metricExtractor = { it.onTimeDeliveries.toLong() },
        ),
        EndlessTrackDef(
            id = "track_revenue",
            title = "Freight Turnover",
            verbTemplate = "Generate %s in gross freight revenue",
            category = AchievementCategory.FINANCE,
            accent = GoldHighlight,
            thresholds = listOf(12_000L, 40_000L, 100_000L, 250_000L, 600_000L, 1_400_000L, 3_000_000L, 6_500_000L),
            endlessStep = 0L,
            endlessMult = 1.55,
            baseCashReward = 2_500.0,
            baseGoldReward = 2,
            baseXpReward = 80,
            isCurrency = true,
            metricExtractor = { it.totalRevenue.toLong().coerceAtLeast(0L) },
        ),
        EndlessTrackDef(
            id = "track_fleet",
            title = "Fleet Mobilization",
            verbTemplate = "Operate %s active vehicles in your fleet",
            category = AchievementCategory.FLEET,
            accent = HighwayAmber,
            thresholds = listOf(2L, 4L, 7L, 11L, 16L, 22L, 30L, 40L, 55L),
            endlessStep = 15L,
            endlessMult = null,
            baseCashReward = 3_200.0,
            baseGoldReward = 3,
            baseXpReward = 95,
            unitSuffix = " units",
            metricExtractor = { it.fleet.size.toLong() },
        ),
        EndlessTrackDef(
            id = "track_hubs",
            title = "Terminal Footprint",
            verbTemplate = "Unlock %s strategic terminals & ports",
            category = AchievementCategory.NETWORK,
            accent = MaritimeCyan,
            thresholds = listOf(2L, 4L, 7L, 11L, 16L, 24L, 34L, 48L),
            endlessStep = 14L,
            endlessMult = null,
            baseCashReward = 3_500.0,
            baseGoldReward = 3,
            baseXpReward = 110,
            unitSuffix = " hubs",
            metricExtractor = { it.unlockedHubCodes.size.toLong() },
        ),
        EndlessTrackDef(
            id = "track_routes",
            title = "Corridor Architect",
            verbTemplate = "Open %s dedicated trade corridors",
            category = AchievementCategory.NETWORK,
            accent = SignalEmerald,
            thresholds = listOf(2L, 5L, 10L, 17L, 26L, 38L, 54L),
            endlessStep = 16L,
            endlessMult = null,
            baseCashReward = 2_800.0,
            baseGoldReward = 2,
            baseXpReward = 90,
            unitSuffix = " routes",
            metricExtractor = { it.openedRoutes.size.toLong() },
        ),
        EndlessTrackDef(
            id = "track_distance",
            title = "Transcontinental Miles",
            verbTemplate = "Accumulate %s fleet kilometers logged",
            category = AchievementCategory.FLEET,
            accent = HighwayAmber,
            thresholds = listOf(1_500L, 6_000L, 18_000L, 45_000L, 100_000L, 220_000L, 480_000L, 950_000L),
            endlessStep = 450_000L,
            endlessMult = null,
            baseCashReward = 2_000.0,
            baseGoldReward = 2,
            baseXpReward = 70,
            unitSuffix = " km",
            metricExtractor = { it.fleet.sumOf { u -> u.odometerKm }.toLong().coerceAtLeast(0L) },
        ),
        EndlessTrackDef(
            id = "track_tenders",
            title = "Tender Strategist",
            verbTemplate = "Win %s competitive reverse-auction tenders",
            category = AchievementCategory.FINANCE,
            accent = GoldHighlight,
            thresholds = listOf(1L, 3L, 7L, 14L, 25L, 42L, 65L),
            endlessStep = 25L,
            endlessMult = null,
            baseCashReward = 2_600.0,
            baseGoldReward = 3,
            baseXpReward = 85,
            unitSuffix = " tenders",
            metricExtractor = { it.bidWinsCount.toLong() },
        ),
    )

    private val milestoneBadges: List<MilestoneBadgeDef> = listOf(
        MilestoneBadgeDef(
            id = "badge_first_dispatch",
            title = "Engines Hot",
            description = "Dispatch your first live freight contract on the network.",
            category = AchievementCategory.OPERATIONS,
            accent = SignalEmerald,
            targetValue = 1L,
            reward = AchievementReward(cash = 1_500.0, gold = 2, xp = 50),
            metricExtractor = { s ->
                val activeOrDone = s.totalDeliveries + s.fleet.count { it.assignment != null }
                activeOrDone.toLong().coerceAtMost(1L)
            },
        ),
        MilestoneBadgeDef(
            id = "badge_multimodal",
            title = "Intermodal Carrier",
            description = "Operate vehicles across at least 2 divisions (Road, Sea, or Air).",
            category = AchievementCategory.FLEET,
            accent = MaritimeCyan,
            targetValue = 2L,
            reward = AchievementReward(cash = 5_000.0, gold = 5, xp = 130),
            metricExtractor = { s -> s.fleet.map { it.mode }.distinct().size.toLong() },
        ),
        MilestoneBadgeDef(
            id = "badge_compliance_pro",
            title = "Certified Carrier",
            description = "Register 2+ units with DMV plates and hold an operating permit.",
            category = AchievementCategory.OPERATIONS,
            accent = HighwayAmber,
            targetValue = 3L,
            reward = AchievementReward(cash = 3_200.0, gold = 3, xp = 95),
            metricExtractor = { s ->
                val regs = s.fleet.count { it.isGovRegistered }.coerceAtMost(2)
                val perm = if (s.activePermits.isNotEmpty()) 1 else 0
                (regs + perm).toLong()
            },
        ),
        MilestoneBadgeDef(
            id = "badge_customs_fastlane",
            title = "Priority Customs",
            description = "Activate Border Pre-Clearance in HQ Regulation Depot.",
            category = AchievementCategory.NETWORK,
            accent = MaritimeCyan,
            targetValue = 1L,
            reward = AchievementReward(cash = 2_400.0, gold = 3, xp = 80),
            metricExtractor = { s -> if (s.borderPreClearanceEnabled) 1L else 0L },
        ),
        MilestoneBadgeDef(
            id = "badge_trailer_yard",
            title = "Trailer Yard Master",
            description = "Maintain at least 2 owned semi-trailers across your fleet.",
            category = AchievementCategory.FLEET,
            accent = HighwayAmber,
            targetValue = 2L,
            reward = AchievementReward(cash = 3_600.0, gold = 3, xp = 95),
            metricExtractor = { s -> s.trailers.size.toLong() },
        ),
        MilestoneBadgeDef(
            id = "badge_hub_tier_3",
            title = "Regional Anchor",
            description = "Upgrade any owned logistics terminal to Level 3 or higher.",
            category = AchievementCategory.NETWORK,
            accent = SignalEmerald,
            targetValue = 3L,
            reward = AchievementReward(cash = 4_800.0, gold = 4, xp = 120),
            metricExtractor = { s -> (s.hubLevels.values.maxOrNull() ?: 1).toLong() },
        ),
        MilestoneBadgeDef(
            id = "badge_ev_pioneer",
            title = "Megawatt Pioneer",
            description = "Construct an EV Charging Station at an owned hub.",
            category = AchievementCategory.NETWORK,
            accent = SignalEmerald,
            targetValue = 1L,
            reward = AchievementReward(cash = 11_000.0, gold = 7, xp = 200),
            metricExtractor = { s -> s.hubChargingStations.size.toLong().coerceAtMost(1L) },
        ),
        MilestoneBadgeDef(
            id = "badge_debt_free_scale",
            title = "Solvency Sovereign",
            description = "Reach $500K Net Worth while holding zero bank debt.",
            category = AchievementCategory.FINANCE,
            accent = GoldHighlight,
            targetValue = 500_000L,
            reward = AchievementReward(cash = 9_500.0, gold = 8, xp = 240),
            metricExtractor = { s ->
                if (s.loanDebt <= 0.0) s.netWorth.toLong().coerceAtLeast(0L) else 0L
            },
        ),
    )

    private fun targetForTier(def: EndlessTrackDef, tierIndex1Based: Int): Long {
        val idx = tierIndex1Based - 1
        if (idx < def.thresholds.size) return def.thresholds[idx]
        val overflow = idx - def.thresholds.size + 1
        val anchor = def.thresholds.last()
        val mult = def.endlessMult
        return if (mult != null) {
            (anchor.toDouble() * mult.pow(overflow.toDouble())).toLong()
        } else {
            anchor + overflow * def.endlessStep
        }
    }

    private fun rewardForTier(def: EndlessTrackDef, tierIndex1Based: Int): AchievementReward {
        // Balanced progression: gentle growth capped so rewards feel earned without inflating cash.
        val cashMult = (1.0 + (tierIndex1Based - 1) * 0.58).coerceAtMost(14.0)
        val cash = ((def.baseCashReward * cashMult) / 100.0).roundToInt() * 100.0
        val gold = (def.baseGoldReward + ((tierIndex1Based - 1) / 2)).coerceAtMost(10)
        val xp = def.baseXpReward + (tierIndex1Based - 1) * 30
        return AchievementReward(cash = cash, gold = gold, xp = xp)
    }

    fun formatMetricValue(value: Long, isCurrency: Boolean, suffix: String): String {
        return if (isCurrency) {
            "$${formatCompact(value.toDouble())}"
        } else if (value >= 10_000L) {
            "${formatCompact(value.toDouble())}$suffix"
        } else {
            "${String.format(java.util.Locale.US, "%,d", value)}$suffix"
        }
    }

    fun evaluateEndless(state: MeridianUiState): List<EndlessMissionStatus> {
        return endlessTracks.map { def ->
            val claimedTiers = (state.claimedAchievementTiers[def.id] ?: 0).coerceAtLeast(0)
            val nextTier = claimedTiers + 1
            val target = targetForTier(def, nextTier)
            val current = def.metricExtractor(state).coerceAtLeast(0L)
            val targetLabel = formatMetricValue(target, def.isCurrency, def.unitSuffix)
            EndlessMissionStatus(
                trackId = def.id,
                title = def.title,
                description = String.format(java.util.Locale.US, def.verbTemplate, targetLabel),
                category = def.category,
                accent = def.accent,
                currentTier = nextTier,
                currentValue = current,
                targetValue = target,
                isCurrency = def.isCurrency,
                unitSuffix = def.unitSuffix,
                reward = rewardForTier(def, nextTier),
                totalClaimedTiers = claimedTiers,
            )
        }
    }

    fun evaluateBadges(state: MeridianUiState): List<MilestoneBadgeStatus> {
        return milestoneBadges.map { def ->
            val current = def.metricExtractor(state).coerceAtLeast(0L)
            MilestoneBadgeStatus(
                badgeId = def.id,
                title = def.title,
                description = def.description,
                category = def.category,
                accent = def.accent,
                currentValue = current.coerceAtMost(def.targetValue),
                targetValue = def.targetValue,
                reward = def.reward,
                isClaimed = def.id in state.claimedAchievementBadges,
            )
        }
    }

    fun claimableCount(state: MeridianUiState): Int {
        val tierReady = evaluateEndless(state).count { it.isReadyToClaim }
        val badgeReady = evaluateBadges(state).count { it.isReadyToClaim }
        return tierReady + badgeReady
    }

    fun trackRewardFor(state: MeridianUiState, trackId: String): EndlessMissionStatus? =
        evaluateEndless(state).firstOrNull { it.trackId == trackId && it.isReadyToClaim }

    fun badgeRewardFor(state: MeridianUiState, badgeId: String): MilestoneBadgeStatus? =
        evaluateBadges(state).firstOrNull { it.badgeId == badgeId && it.isReadyToClaim }

    val totalBadgeCount: Int get() = milestoneBadges.size
}
