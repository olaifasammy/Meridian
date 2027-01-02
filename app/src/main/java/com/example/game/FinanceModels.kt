package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald
import kotlin.math.roundToInt

enum class FinanceTxnCategory(
    val label: String,
    val group: String,
    val isIncome: Boolean,
) {
    REVENUE("Freight Revenue", "INCOME", true),
    FUEL("Fuel & Energy", "OPS", false),
    MAINTENANCE("Maintenance", "OPS", false),
    PAYROLL("Payroll & Upkeep", "OPS", false),
    PERMITS("Permits & Compliance", "OPS", false),
    FLEET_PURCHASE("Fleet Purchase", "CAPEX", false),
    FLEET_SALE("Fleet Sale", "CAPEX", true),
    HUB_ROUTE("Hubs & Routes", "CAPEX", false),
    LOAN_DRAW("Loan Disbursement", "BANK", true),
    LOAN_REPAY("Loan Repayment", "BANK", false),
    INTEREST_PAID("Interest Expense", "BANK", false),
    INTEREST_EARNED("Bank Interest", "BANK", true),
    BANK_DEPOSIT("Savings Deposit", "BANK", false),
    BANK_WITHDRAW("Savings Withdrawal", "BANK", true),
}

data class FinanceTransaction(
    val id: Long,
    val day: Int,
    val hour: Int,
    val category: FinanceTxnCategory,
    val title: String,
    val detail: String,
    val amount: Double, // + inflow, - outflow
    val balanceAfter: Double,
    val mode: TransportMode? = null,
)

data class BankOffer(
    val id: String,
    val name: String,
    val shortCode: String,
    val tagline: String,
    val dailyRatePct: Double,
    val originationFeePct: Double,
    val minCreditScore: Int,
    val maxAmount: Double,
    val allowedTermsDays: List<Int>,
    val accentHex: Long,
) {
    val accent: Color get() = Color(accentHex)
}

data class LoanFacility(
    val id: String,
    val bankId: String,
    val bankName: String,
    val originalPrincipal: Double,
    val remainingBalance: Double,
    val dailyRatePct: Double,
    val originationDay: Int,
    val termDays: Int,
    val daysRemaining: Int,
    val autoPayEnabled: Boolean = true,
) {
    val dailyInterest: Double
        get() = remainingBalance * (dailyRatePct / 100.0)
    val dailyPrincipalShare: Double
        get() = (originalPrincipal / termDays.coerceAtLeast(1)).coerceAtMost(remainingBalance)
    val dailyTotalDue: Double
        get() = dailyPrincipalShare + dailyInterest
    val paidOffFraction: Float
        get() = if (originalPrincipal <= 0.0) 1f
        else ((originalPrincipal - remainingBalance) / originalPrincipal).toFloat().coerceIn(0f, 1f)
}

data class CreditScoreReport(
    val score: Int,
    val rating: String,
    val label: String,
    val color: Color,
    val maxLimit: Double,
    val debtRatioPct: Int,
)

object BankCatalog {
    const val SAVINGS_DAILY_YIELD_PCT = 0.35
    const val MAX_LEDGER_ENTRIES = 120

    val offers: List<BankOffer> = listOf(
        BankOffer(
            id = "meridian_cu",
            name = "Meridian Credit Union",
            shortCode = "MCU",
            tagline = "Fast starter working capital",
            dailyRatePct = 1.60,
            originationFeePct = 2.0,
            minCreditScore = 350,
            maxAmount = 200_000.0,
            allowedTermsDays = listOf(5, 7, 10),
            accentHex = 0xFFE5A93B,
        ),
        BankOffer(
            id = "continental_trust",
            name = "Continental Commercial Trust",
            shortCode = "CCT",
            tagline = "Balanced fleet expansion financing",
            dailyRatePct = 1.10,
            originationFeePct = 1.5,
            minCreditScore = 520,
            maxAmount = 500_000.0,
            allowedTermsDays = listOf(7, 14, 21),
            accentHex = 0xFF4B9CE2,
        ),
        BankOffer(
            id = "nordic_bank",
            name = "Nordic Freight Bank",
            shortCode = "NFB",
            tagline = "Low-rate corporate growth lines",
            dailyRatePct = 0.80,
            originationFeePct = 1.0,
            minCreditScore = 640,
            maxAmount = 950_000.0,
            allowedTermsDays = listOf(10, 14, 21, 30),
            accentHex = 0xFF2ECC71,
        ),
        BankOffer(
            id = "alpine_treasury",
            name = "Alpine Treasury Group",
            shortCode = "ATG",
            tagline = "Prime institutional credit facility",
            dailyRatePct = 0.60,
            originationFeePct = 0.75,
            minCreditScore = 740,
            maxAmount = 1_800_000.0,
            allowedTermsDays = listOf(14, 21, 30),
            accentHex = 0xFFF0B941,
        ),
    )

    fun offerById(id: String): BankOffer = offers.firstOrNull { it.id == id } ?: offers[1]
}

object FinanceSystem {
    fun evaluateCredit(state: MeridianUiState): CreditScoreReport {
        val assets = (state.cash + state.savingsBalance + state.fleetBookValue + state.trailerBookValue)
            .coerceAtLeast(1.0)
        val debtRatio = (state.loanDebt / assets).coerceIn(0.0, 2.0)

        var score = 560
        // Reputation & operating scale
        score += (state.reputationLevel - 1) * 18
        // On-time SLA track record
        if (state.totalDeliveries >= 1) {
            score += ((state.onTimeRatePct - 70) * 1.4).roundToInt()
        }
        // Profitable operating history bonus
        if (state.netOperatingProfit > 0.0) {
            score += (state.netOperatingProfit / 35_000.0).roundToInt().coerceIn(0, 60)
        } else if (state.netOperatingProfit < -25_000.0) {
            score -= 30
        }
        // Liquidity cushion (savings + cash vs debt)
        val liquidityRatio = ((state.cash + state.savingsBalance) / assets)
        if (liquidityRatio > 0.30) score += 28
        if (state.savingsBalance >= 25_000.0) score += 22
        // Debt utilization penalty
        score -= (debtRatio * 180.0).roundToInt().coerceIn(0, 210)

        val clamped = score.coerceIn(350, 850)
        val (rating, label, color) = when {
            clamped >= 790 -> Triple("AAA", "Prime Institutional", SignalEmerald)
            clamped >= 730 -> Triple("AA", "Superior Credit", SignalEmerald)
            clamped >= 670 -> Triple("A", "Strong Standing", MaritimeCyan)
            clamped >= 600 -> Triple("BBB", "Investment Grade", MaritimeCyan)
            clamped >= 520 -> Triple("BB", "Standard Risk", HighwayAmber)
            else -> Triple("B", "Subprime Watch", CriticalCoral)
        }

        val scoreMult = when {
            clamped >= 740 -> 1.45
            clamped >= 640 -> 1.15
            clamped >= 520 -> 0.90
            else -> 0.65
        }
        val baseLimit = 250_000.0 + (state.reputationLevel - 1) * 180_000.0 + state.fleetBookValue * 0.45 + state.savingsBalance * 0.5
        val maxLimit = (baseLimit * scoreMult).roundToInt().toDouble()

        return CreditScoreReport(
            score = clamped,
            rating = rating,
            label = label,
            color = color,
            maxLimit = maxLimit,
            debtRatioPct = ((state.loanDebt / maxLimit.coerceAtLeast(1.0)) * 100.0).roundToInt().coerceIn(0, 100),
        )
    }

    fun estimateLoanSummary(offer: BankOffer, amount: Double, termDays: Int): Triple<Double, Double, Double> {
        val fee = (amount * (offer.originationFeePct / 100.0)).roundToInt().toDouble()
        val dailyPrincipal = amount / termDays.coerceAtLeast(1)
        val avgBalance = amount * 0.55
        val totalInterest = (avgBalance * (offer.dailyRatePct / 100.0) * termDays).roundToInt().toDouble()
        val firstDayPayment = (dailyPrincipal + amount * (offer.dailyRatePct / 100.0)).roundToInt().toDouble()
        return Triple(fee, totalInterest, firstDayPayment)
    }

    fun appendTransaction(
        existing: List<FinanceTransaction>,
        id: Long,
        day: Int,
        hour: Int,
        category: FinanceTxnCategory,
        title: String,
        detail: String,
        amount: Double,
        balanceAfter: Double,
        mode: TransportMode? = null,
    ): List<FinanceTransaction> {
        if (kotlin.math.abs(amount) < 0.5) return existing
        val entry = FinanceTransaction(
            id = id,
            day = day,
            hour = hour.coerceIn(0, 23),
            category = category,
            title = title,
            detail = detail,
            amount = amount,
            balanceAfter = balanceAfter,
            mode = mode,
        )
        return (listOf(entry) + existing).take(BankCatalog.MAX_LEDGER_ENTRIES)
    }
}
