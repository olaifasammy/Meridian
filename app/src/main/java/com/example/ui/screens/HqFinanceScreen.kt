package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.formatCompact
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.EventTickerStrip
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.RadialArcGauge
import com.example.ui.components.ShowroomAbyss
import com.example.ui.components.ShowroomHairline
import com.example.ui.components.SparklineChart
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.directionalSlideTransform
import com.example.ui.components.gameCockpitBackground
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

private enum class FinanceSectionTab(val label: String) {
    VAULT("VAULT"),
    LEDGER("LEDGER"),
    BANK("BANK"),
    MARKETS("FUEL"),
}

private sealed interface PendingHqFinanceAction {
    data class TakeLoan(val amount: Double) : PendingHqFinanceAction
    data class RepayLoan(val amount: Double) : PendingHqFinanceAction
}

/**
 * Freight Executive Treasury Vault, Accounting Sheet, Commercial Credit Desk, and Fuel Spot Market.
 */
@Composable
fun HqFinanceHubScreen(
    uiState: MeridianUiState,
    onTakeLoan: (Double) -> Unit,
    onRepayLoan: (Double) -> Unit,
    onRequestReset: () -> Unit = {},
    onBack: () -> Unit,
) {
    var selectedTab by remember { mutableStateOf(FinanceSectionTab.VAULT) }
    var pendingAction by remember { mutableStateOf<PendingHqFinanceAction?>(null) }

    BackHandler(enabled = selectedTab != FinanceSectionTab.VAULT) {
        selectedTab = FinanceSectionTab.VAULT
    }

    val tabAccent = when (selectedTab) {
        FinanceSectionTab.VAULT -> SignalEmerald
        FinanceSectionTab.LEDGER -> MaritimeCyan
        FinanceSectionTab.BANK -> HighwayAmber
        FinanceSectionTab.MARKETS -> uiState.activeDivision.accent
    }

    val totalExpenses = uiState.totalFuelExpense +
        uiState.totalMaintenanceExpense +
        uiState.totalPayrollExpense +
        uiState.totalInterestExpense
    val profitMarginPct = if (uiState.totalRevenue > 1.0) {
        ((uiState.netOperatingProfit / uiState.totalRevenue) * 100.0).toInt().coerceIn(-99, 100)
    } else 0
    val creditLimit = uiState.creditLimit
    val availableCredit = (creditLimit - uiState.loanDebt).coerceAtLeast(0.0)
    val debtRatio = (uiState.loanDebt / creditLimit.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .gameCockpitBackground(tabAccent),
    ) {
        HqSubHeader(
            title = "Treasury Vault",
            subtitle = "DAY ${uiState.gameDay} • NET WORTH $${formatCompact(uiState.netWorth)}",
            accent = tabAccent,
            onBack = onBack,
            trailingBadge = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (uiState.loanDebt > 0) HighwayAmber.copy(alpha = 0.16f) else SignalEmerald.copy(alpha = 0.16f),
                        )
                        .border(
                            1.dp,
                            if (uiState.loanDebt > 0) HighwayAmber.copy(alpha = 0.55f) else SignalEmerald.copy(alpha = 0.55f),
                            RoundedCornerShape(6.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (uiState.loanDebt > 0) "DEBT $${formatCompact(uiState.loanDebt)}" else "DEBT FREE",
                        style = MonoSmall.copy(
                            color = if (uiState.loanDebt > 0) HighwayAmber else SignalEmerald,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.5.sp,
                        ),
                    )
                }
            },
        )

        GameHeroSceneBanner(
            imageRes = R.drawable.img_command_hero,
            eyebrow = "${uiState.companyName.ifBlank { "Meridian" }} Corporate Reserve",
            title = "$${formatCompact(uiState.cash)}",
            subtitle = "OPERATING PROFIT ${if (uiState.netOperatingProfit >= 0) "+" else ""}$${formatCompact(uiState.netOperatingProfit)} ($profitMarginPct% MARGIN)",
            accent = SignalEmerald,
            height = 132.dp,
            trailing = {
                RadialArcGauge(
                    label = "CORP LV ${uiState.reputationLevel}",
                    valueText = "${(uiState.reputationProgress * 100).toInt()}%",
                    fraction = uiState.reputationProgress,
                    color = HighwayAmber,
                    size = 62.dp,
                )
            },
        )

        GameSegmentBar(
            labels = FinanceSectionTab.entries.map { it.label },
            selectedIndex = selectedTab.ordinal,
            accent = tabAccent,
            onSelect = { idx -> selectedTab = FinanceSectionTab.entries[idx] },
        )

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = directionalSlideTransform(orderOf = { it.ordinal }, durationMs = 210),
            label = "hq_finance_tabs",
            modifier = Modifier.weight(1f),
        ) { tab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                when (tab) {
                    FinanceSectionTab.VAULT -> {
                        GameSectionStrip(
                            title = "Net Worth Telemetry",
                            accent = SignalEmerald,
                            trailing = "SLA ${uiState.onTimeRatePct}%",
                        )
                        GameTelemetryBand {
                            SparklineChart(
                                points = uiState.netWorthHistory,
                                lineColor = SignalEmerald,
                                height = 74.dp,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            HorizontalDivider(color = ShowroomHairline)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                MiniHqMetric("REVENUE", "+$${formatCompact(uiState.totalRevenue)}", SignalEmerald, Modifier.weight(1f))
                                MiniHqMetric("EXPENSES", "-$${formatCompact(totalExpenses)}", CriticalCoral, Modifier.weight(1f))
                                MiniHqMetric("FLEET VAL", "$${formatCompact(uiState.fleetBookValue)}", MaritimeCyan, Modifier.weight(1f))
                                MiniHqMetric("TRIPS", "${uiState.totalDeliveries}", InkWhite, Modifier.weight(1f))
                            }
                        }

                        GameSectionStrip(
                            title = "Division Profit Contribution",
                            accent = MaritimeCyan,
                            trailing = "${uiState.fleet.size} ASSETS",
                        )
                        val roadProfit = uiState.fleet.filter { it.mode == TransportMode.ROAD }.sumOf { it.lifetimeProfit }
                        val seaProfit = uiState.fleet.filter { it.mode == TransportMode.SEA }.sumOf { it.lifetimeProfit }
                        val airProfit = uiState.fleet.filter { it.mode == TransportMode.AIR }.sumOf { it.lifetimeProfit }
                        val roadUnits = uiState.fleet.count { it.mode == TransportMode.ROAD }
                        val seaUnits = uiState.fleet.count { it.mode == TransportMode.SEA }
                        val airUnits = uiState.fleet.count { it.mode == TransportMode.AIR }
                        val maxDiv = maxOf(roadProfit, seaProfit, airProfit, 1.0)

                        GameTelemetryBand(background = Color(0xFF081120)) {
                            DivisionBayProfitRow(
                                imageRes = R.drawable.img_fleet_truck,
                                title = "Road Trucking",
                                unitCount = "$roadUnits rigs",
                                profit = roadProfit,
                                fraction = (roadProfit / maxDiv).toFloat().coerceIn(0.05f, 1f),
                                accent = HighwayAmber,
                            )
                            DivisionBayProfitRow(
                                imageRes = R.drawable.img_fleet_ship,
                                title = "Maritime Shipping",
                                unitCount = "$seaUnits vessels",
                                profit = seaProfit,
                                fraction = (seaProfit / maxDiv).toFloat().coerceIn(0.05f, 1f),
                                accent = MaritimeCyan,
                            )
                            DivisionBayProfitRow(
                                imageRes = R.drawable.img_fleet_plane,
                                title = "Air Freight",
                                unitCount = "$airUnits aircraft",
                                profit = airProfit,
                                fraction = (airProfit / maxDiv).toFloat().coerceIn(0.05f, 1f),
                                accent = SignalEmerald,
                            )
                        }

                        GameSectionStrip(
                            title = "Treasury Actions",
                            accent = HighwayAmber,
                            trailing = "CREDIT $${formatCompact(availableCredit)}",
                        )
                        GameTelemetryBand {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GameActionButton(
                                    text = "Credit Bank",
                                    sublabel = "Borrow / Repay",
                                    icon = Icons.Rounded.AccountBalance,
                                    accent = HighwayAmber,
                                    onClick = { selectedTab = FinanceSectionTab.BANK },
                                    modifier = Modifier.weight(1f),
                                )
                                GameSteelButton(
                                    text = "Reset Career",
                                    sublabel = "Day 1 Fresh Start",
                                    icon = Icons.Rounded.RestartAlt,
                                    accent = CriticalCoral,
                                    testTagName = "reset_career_button",
                                    onClick = onRequestReset,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    FinanceSectionTab.LEDGER -> {
                        GameSectionStrip(
                            title = "Income Statement",
                            accent = MaritimeCyan,
                            trailing = "DAY ${uiState.gameDay}",
                        )
                        GameTelemetryBand {
                            HqLedgerRow("Gross Freight Revenue", "+$${formatCompact(uiState.totalRevenue)}", SignalEmerald)
                            HqLedgerRow("Diesel & Jet Fuel Burn", "-$${formatCompact(uiState.totalFuelExpense)}", CriticalCoral)
                            HqLedgerRow("Maintenance & Port Fees", "-$${formatCompact(uiState.totalMaintenanceExpense)}", CriticalCoral)
                            HqLedgerRow("Driver Payroll & Upkeep", "-$${formatCompact(uiState.totalPayrollExpense)}", CriticalCoral)
                            HqLedgerRow("Credit Facility Interest", "-$${formatCompact(uiState.totalInterestExpense)}", HighwayAmber)
                            HorizontalDivider(color = ShowroomHairline)
                            HqLedgerRow(
                                "Net Operating Profit",
                                "${if (uiState.netOperatingProfit >= 0) "+" else ""}$${formatCompact(uiState.netOperatingProfit)}",
                                if (uiState.netOperatingProfit >= 0) SignalEmerald else CriticalCoral,
                                highlighted = true,
                            )
                        }

                        GameSectionStrip(
                            title = "Corporate Balance Sheet",
                            accent = SignalEmerald,
                            trailing = "NET WORTH",
                        )
                        GameTelemetryBand(background = Color(0xFF081120)) {
                            HqLedgerRow("Treasury Cash", "$${formatCompact(uiState.cash)}", SignalEmerald)
                            HqLedgerRow("Fleet Book Value", "$${formatCompact(uiState.fleetBookValue)}", InkWhite)
                            HqLedgerRow("Owned Terminals (${uiState.unlockedHubCodes.size})", "${uiState.openedRoutes.size} Open Corridors", MaritimeCyan)
                            HqLedgerRow("Credit Liabilities", "-$${formatCompact(uiState.loanDebt)}", if (uiState.loanDebt > 0) CriticalCoral else InkSecondary)
                            HqLedgerRow("Fleet CO₂ Footprint", "${String.format(Locale.US, "%.1f", uiState.totalCo2Tons)} t", InkSecondary)
                            HorizontalDivider(color = ShowroomHairline)
                            HqLedgerRow("Total Company Valuation", "$${formatCompact(uiState.netWorth)}", HighwayAmber, highlighted = true)
                        }
                    }

                    FinanceSectionTab.BANK -> {
                        val dailyInterestDue = uiState.loanDebt * 0.015
                        GameSectionStrip(
                            title = "Meridian Commercial Bank",
                            accent = HighwayAmber,
                            trailing = "1.5% / DAY",
                        )
                        GameTelemetryBand {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                MeridianAsyncImage(
                                    modelRes = R.drawable.item_money,
                                    contentDescription = "Treasury Bank",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(48.dp),
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "FLEET EXPANSION CREDIT LINE",
                                        style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                    )
                                    Text(
                                        text = "Available: $${formatCompact(availableCredit)}",
                                        fontFamily = SpaceGroteskFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = InkWhite,
                                    )
                                    HqMeterBar(
                                        fraction = debtRatio,
                                        color = if (debtRatio > 0.7f) CriticalCoral else HighwayAmber,
                                    )
                                }
                                RadialArcGauge(
                                    label = "USED",
                                    valueText = "${(debtRatio * 100).toInt()}%",
                                    fraction = debtRatio,
                                    color = if (debtRatio > 0.7f) CriticalCoral else HighwayAmber,
                                    size = 58.dp,
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ShowroomAbyss)
                                    .border(0.5.dp, ShowroomHairline, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                MiniHqMetric("CREDIT LIMIT", "$${formatCompact(creditLimit)}", InkWhite, Modifier.weight(1f))
                                MiniHqMetric("ACTIVE DEBT", "$${formatCompact(uiState.loanDebt)}", if (uiState.loanDebt > 0) CriticalCoral else SignalEmerald, Modifier.weight(1f))
                                MiniHqMetric("DAILY INT.", "-$${formatCompact(dailyInterestDue)}", HighwayAmber, Modifier.weight(1f))
                            }
                        }

                        GameSectionStrip(
                            title = "Draw & Repayment Desk",
                            accent = SignalEmerald,
                        )
                        GameTelemetryBand(background = Color(0xFF081120)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GameActionButton(
                                    text = "Borrow $50K",
                                    sublabel = "1.5% / day",
                                    icon = Icons.Rounded.Payments,
                                    accent = HighwayAmber,
                                    enabled = availableCredit >= 50_000.0,
                                    onClick = { pendingAction = PendingHqFinanceAction.TakeLoan(50_000.0) },
                                    modifier = Modifier.weight(1f),
                                )
                                GameActionButton(
                                    text = "Borrow $150K",
                                    sublabel = "Fleet Loan",
                                    icon = Icons.Rounded.TrendingUp,
                                    accent = HighwayAmber,
                                    enabled = availableCredit >= 150_000.0,
                                    onClick = { pendingAction = PendingHqFinanceAction.TakeLoan(150_000.0) },
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GameSteelButton(
                                    text = "Repay $50K",
                                    accent = SignalEmerald,
                                    enabled = uiState.loanDebt > 0 && uiState.cash >= 1_000.0,
                                    onClick = {
                                        val pay = minOf(50_000.0, uiState.loanDebt, uiState.cash)
                                        pendingAction = PendingHqFinanceAction.RepayLoan(pay)
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                GameSteelButton(
                                    text = "Pay Off All",
                                    sublabel = if (uiState.loanDebt > 0) "$${formatCompact(uiState.loanDebt)}" else "Clear",
                                    accent = MaritimeCyan,
                                    enabled = uiState.loanDebt > 0 && uiState.cash >= uiState.loanDebt,
                                    onClick = { pendingAction = PendingHqFinanceAction.RepayLoan(uiState.loanDebt) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    FinanceSectionTab.MARKETS -> {
                        GameSectionStrip(
                            title = "Global Fuel Commodity Exchange",
                            accent = HighwayAmber,
                            trailing = "LIVE SPOT",
                        )
                        GameTelemetryBand {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ShowroomAbyss)
                                        .border(1.dp, HighwayAmber.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    MeridianAsyncImage(
                                        modelRes = R.drawable.item_fuel_pump,
                                        contentDescription = "ULSD Diesel",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(34.dp),
                                    )
                                    Column {
                                        Text("ULSD DIESEL", style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp))
                                        Text(
                                            "$${String.format(Locale.US, "%.2f", uiState.dieselPrice)}/L",
                                            style = MonoLarge.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 18.sp),
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ShowroomAbyss)
                                        .border(1.dp, MaritimeCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    MeridianAsyncImage(
                                        modelRes = R.drawable.item_oil_drum,
                                        contentDescription = "Jet-A1 Fuel",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(34.dp),
                                    )
                                    Column {
                                        Text("JET-A1 INDEX", style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp))
                                        Text(
                                            "$${String.format(Locale.US, "%.2f", uiState.jetFuelPrice)}/L",
                                            style = MonoLarge.copy(color = MaritimeCyan, fontWeight = FontWeight.Bold, fontSize = 18.sp),
                                        )
                                    }
                                }
                            }

                            SparklineChart(
                                points = uiState.dieselHistory,
                                lineColor = HighwayAmber,
                                height = 74.dp,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = "TIP: Dispatch fuel tankers to hub silos when ULSD spot dips below $1.35/L.",
                                style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                            )
                        }

                        GameSectionStrip(
                            title = "Operations Dispatch Log",
                            accent = InkSecondary,
                            trailing = "${uiState.events.size} EVENTS",
                        )
                        GameTelemetryBand(background = Color(0xFF081120)) {
                            if (uiState.events.isEmpty()) {
                                Text(
                                    text = "No dispatch alerts logged yet.",
                                    style = MonoSmall.copy(color = InkMuted, fontSize = 10.sp),
                                )
                            } else {
                                uiState.events.take(5).forEach { evt ->
                                    EventTickerStrip(event = evt)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    pendingAction?.let { action ->
        when (action) {
            is PendingHqFinanceAction.TakeLoan -> ConfirmSpendDialog(
                title = "Draw Credit Facility",
                subtitle = "Meridian Commercial Bank • 1.5% Daily Rate",
                confirmLabel = "Borrow $${formatCompact(action.amount)}",
                accent = HighwayAmber,
                icon = Icons.Rounded.AccountBalance,
                cashDelta = action.amount,
                currentCash = uiState.cash,
                details = listOf(
                    SpendDetailLine("New Total Debt", "$${formatCompact(uiState.loanDebt + action.amount)}", HighwayAmber),
                    SpendDetailLine("Added Daily Interest", "$${formatCompact(action.amount * 0.015)}/day", CriticalCoral),
                ),
                onConfirm = {
                    pendingAction = null
                    onTakeLoan(action.amount)
                },
                onDismiss = { pendingAction = null },
                confirmTestTag = "confirm_take_loan_yes",
            )

            is PendingHqFinanceAction.RepayLoan -> ConfirmSpendDialog(
                title = "Repay Credit Facility",
                subtitle = "Reduce Principal & Daily Interest Burn",
                confirmLabel = "Repay $${formatCompact(action.amount)}",
                accent = SignalEmerald,
                icon = Icons.Rounded.Payments,
                cashDelta = -action.amount,
                currentCash = uiState.cash,
                details = listOf(
                    SpendDetailLine("Remaining Debt", "$${formatCompact((uiState.loanDebt - action.amount).coerceAtLeast(0.0))}", SignalEmerald),
                    SpendDetailLine("Daily Interest Saved", "+$${formatCompact(action.amount * 0.015)}/day", SignalEmerald),
                ),
                onConfirm = {
                    pendingAction = null
                    onRepayLoan(action.amount)
                },
                onDismiss = { pendingAction = null },
                confirmTestTag = "confirm_repay_loan_yes",
            )
        }
    }
}

@Composable
private fun DivisionBayProfitRow(
    @DrawableRes imageRes: Int,
    title: String,
    unitCount: String,
    profit: Double,
    fraction: Float,
    accent: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ShowroomAbyss)
            .border(0.8.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MeridianAsyncImage(
            modelRes = imageRes,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp, 38.dp)
                .clip(RoundedCornerShape(7.dp))
                .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(7.dp)),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$title • $unitCount",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = InkWhite,
                )
                Text(
                    text = "${if (profit >= 0) "+" else ""}$${formatCompact(profit)}",
                    style = MonoMedium.copy(
                        color = if (profit >= 0) accent else CriticalCoral,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    ),
                )
            }
            HqMeterBar(fraction = fraction, color = accent)
        }
    }
}
