package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.formatCompact
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.EventTickerStrip
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.RadialArcGauge
import com.example.ui.components.ShowroomAbyss
import com.example.ui.components.ShowroomHairline
import com.example.ui.components.SparklineChart
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.directionalSlideTransform
import com.example.ui.components.gameCockpitBackground
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HairlineBorder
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
    OVERVIEW("OVERVIEW"),
    LEDGER("P&L LEDGER"),
    BANK("CREDIT BANK"),
    MARKETS("FUEL & LOGS"),
}

private sealed interface PendingHqFinanceAction {
    data class TakeLoan(val amount: Double) : PendingHqFinanceAction
    data class RepayLoan(val amount: Double) : PendingHqFinanceAction
}

/**
 * Executive Treasury, P&L Accounting, Commercial Credit Bank, and Fuel Market Console.
 */
@Composable
fun HqFinanceHubScreen(
    uiState: MeridianUiState,
    onTakeLoan: (Double) -> Unit,
    onRepayLoan: (Double) -> Unit,
    onRequestReset: () -> Unit = {},
    onBack: () -> Unit,
) {
    var selectedTab by remember { mutableStateOf(FinanceSectionTab.OVERVIEW) }
    var pendingAction by remember { mutableStateOf<PendingHqFinanceAction?>(null) }

    BackHandler(enabled = selectedTab != FinanceSectionTab.OVERVIEW) {
        selectedTab = FinanceSectionTab.OVERVIEW
    }

    val tabAccent = when (selectedTab) {
        FinanceSectionTab.OVERVIEW -> SignalEmerald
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
            title = "Treasury & Finance",
            subtitle = "CASH $${formatCompact(uiState.cash)} • NET WORTH $${formatCompact(uiState.netWorth)}",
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

        HqCapsuleTabBar(
            labels = FinanceSectionTab.entries.map { it.label },
            selectedIndex = selectedTab.ordinal,
            accent = tabAccent,
            onSelect = { idx -> selectedTab = FinanceSectionTab.entries[idx] },
        )
        HorizontalDivider(color = tabAccent.copy(alpha = 0.25f))

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = directionalSlideTransform(orderOf = { it.ordinal }, durationMs = 220),
            label = "hq_finance_tabs",
            modifier = Modifier.weight(1f),
        ) { tab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (tab) {
                    FinanceSectionTab.OVERVIEW -> {
                        // Hero Liquidity & Net Worth Sparkline Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF10253A), Color(0xFF0A1424), Color(0xFF070C16)),
                                    ),
                                )
                                .border(1.2.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                .padding(16.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "AVAILABLE TREASURY CASH",
                                            style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 0.8.sp),
                                        )
                                        Text(
                                            text = "$${formatCompact(uiState.cash)}",
                                            style = MonoLarge.copy(color = InkWhite, fontSize = 29.sp, fontWeight = FontWeight.Bold),
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("MARGIN", style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp))
                                        Text(
                                            text = "$profitMarginPct%",
                                            style = MonoMedium.copy(
                                                color = if (profitMarginPct >= 0) SignalEmerald else CriticalCoral,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                            ),
                                        )
                                    }
                                }

                                SparklineChart(
                                    points = uiState.netWorthHistory,
                                    lineColor = SignalEmerald,
                                    height = 68.dp,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                HorizontalDivider(color = ShowroomHairline)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    MiniHqMetric(
                                        "OPERATING NET",
                                        "${if (uiState.netOperatingProfit >= 0) "+" else ""}$${formatCompact(uiState.netOperatingProfit)}",
                                        if (uiState.netOperatingProfit >= 0) SignalEmerald else CriticalCoral,
                                    )
                                    MiniHqMetric("FLEET VALUE", "$${formatCompact(uiState.fleetBookValue)}", MaritimeCyan)
                                    MiniHqMetric("SLA RATE", "${uiState.onTimeRatePct}%", if (uiState.onTimeRatePct >= 85) SignalEmerald else HighwayAmber)
                                    MiniHqMetric("TRIPS", "${uiState.totalDeliveries}", InkWhite)
                                }
                            }
                        }

                        // Corporate Rank & Division Readiness Card
                        HqGlassCard(accent = HighwayAmber.copy(alpha = 0.4f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                RadialArcGauge(
                                    label = "CORP LV ${uiState.reputationLevel}",
                                    valueText = "${(uiState.reputationProgress * 100).toInt()}%",
                                    fraction = uiState.reputationProgress,
                                    color = HighwayAmber,
                                    size = 64.dp,
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "${uiState.companyName.ifBlank { "Meridian" }} Financial Standing",
                                        fontFamily = SpaceGroteskFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = InkWhite,
                                    )
                                    HqLedgerRow("Freight Revenue", "+$${formatCompact(uiState.totalRevenue)}", SignalEmerald)
                                    HqLedgerRow("Total Expenses", "-$${formatCompact(totalExpenses)}", CriticalCoral)
                                }
                            }
                        }

                        // Quick Navigation Cards to Specialized Sub-Modules
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FinanceQuickCard(
                                title = "P&L Ledger",
                                value = "$${formatCompact(uiState.totalRevenue)} Rev",
                                icon = Icons.Rounded.TableChart,
                                accent = MaritimeCyan,
                                onClick = { selectedTab = FinanceSectionTab.LEDGER },
                                modifier = Modifier.weight(1f),
                            )
                            FinanceQuickCard(
                                title = "Credit Bank",
                                value = "Avail $${formatCompact(availableCredit)}",
                                icon = Icons.Rounded.AccountBalance,
                                accent = HighwayAmber,
                                onClick = { selectedTab = FinanceSectionTab.BANK },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        // Danger Zone tucked cleanly at bottom
                        HqGlassCard(accent = CriticalCoral.copy(alpha = 0.35f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Start Fresh Career",
                                        fontFamily = SpaceGroteskFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = InkWhite,
                                    )
                                    Text(
                                        text = "Reset fleet, hubs, treasury & telemetry back to Day 1",
                                        style = MaterialTheme.typography.bodySmall.copy(color = InkMuted, fontSize = 11.sp),
                                    )
                                }
                                Spacer(Modifier.size(10.dp))
                                GameSteelButton(
                                    text = "Reset",
                                    icon = Icons.Rounded.RestartAlt,
                                    accent = CriticalCoral,
                                    testTagName = "reset_career_button",
                                    onClick = onRequestReset,
                                    modifier = Modifier.weight(0.55f),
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
                        HqGlassCard(accent = MaritimeCyan.copy(alpha = 0.4f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                HqLedgerRow("Gross Freight Revenue", "+$${formatCompact(uiState.totalRevenue)}", SignalEmerald)
                                HqLedgerRow("Diesel & Jet Fuel Burn", "-$${formatCompact(uiState.totalFuelExpense)}", CriticalCoral)
                                HqLedgerRow("Maintenance & Port Fees", "-$${formatCompact(uiState.totalMaintenanceExpense)}", CriticalCoral)
                                HqLedgerRow("Driver Payroll & Upkeep", "-$${formatCompact(uiState.totalPayrollExpense)}", CriticalCoral)
                                HqLedgerRow("Credit Facility Interest", "-$${formatCompact(uiState.totalInterestExpense)}", HighwayAmber)
                                HorizontalDivider(color = ShowroomHairline, modifier = Modifier.padding(vertical = 2.dp))
                                HqLedgerRow(
                                    "Net Operating Profit",
                                    "${if (uiState.netOperatingProfit >= 0) "+" else ""}$${formatCompact(uiState.netOperatingProfit)}",
                                    if (uiState.netOperatingProfit >= 0) SignalEmerald else CriticalCoral,
                                    highlighted = true,
                                )
                            }
                        }

                        GameSectionStrip(
                            title = "Division Breakdown",
                            accent = SignalEmerald,
                            trailing = "${uiState.fleet.size} ASSETS",
                        )
                        val roadProfit = uiState.fleet.filter { it.mode == TransportMode.ROAD }.sumOf { it.lifetimeProfit }
                        val seaProfit = uiState.fleet.filter { it.mode == TransportMode.SEA }.sumOf { it.lifetimeProfit }
                        val airProfit = uiState.fleet.filter { it.mode == TransportMode.AIR }.sumOf { it.lifetimeProfit }
                        val roadUnits = uiState.fleet.count { it.mode == TransportMode.ROAD }
                        val seaUnits = uiState.fleet.count { it.mode == TransportMode.SEA }
                        val airUnits = uiState.fleet.count { it.mode == TransportMode.AIR }
                        val maxDiv = maxOf(roadProfit, seaProfit, airProfit, 1.0)

                        HqGlassCard(accent = SignalEmerald.copy(alpha = 0.35f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                                DivisionProfitBar(
                                    label = "Road Freight ($roadUnits units)",
                                    profit = roadProfit,
                                    fraction = (roadProfit / maxDiv).toFloat().coerceIn(0.04f, 1f),
                                    icon = Icons.Rounded.LocalShipping,
                                    accent = HighwayAmber,
                                )
                                DivisionProfitBar(
                                    label = "Maritime Fleet ($seaUnits vessels)",
                                    profit = seaProfit,
                                    fraction = (seaProfit / maxDiv).toFloat().coerceIn(0.04f, 1f),
                                    icon = Icons.Rounded.DirectionsBoat,
                                    accent = MaritimeCyan,
                                )
                                DivisionProfitBar(
                                    label = "Air Cargo ($airUnits aircraft)",
                                    profit = airProfit,
                                    fraction = (airProfit / maxDiv).toFloat().coerceIn(0.04f, 1f),
                                    icon = Icons.Rounded.AirplanemodeActive,
                                    accent = SignalEmerald,
                                )
                            }
                        }

                        GameSectionStrip(title = "Balance Sheet Snapshot", accent = InkSecondary)
                        HqGlassCard(accent = HairlineBorder) {
                            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                HqLedgerRow("Treasury Cash", "$${formatCompact(uiState.cash)}", SignalEmerald)
                                HqLedgerRow("Fleet Book Value", "$${formatCompact(uiState.fleetBookValue)}", InkWhite)
                                HqLedgerRow("Owned Terminals (${uiState.unlockedHubCodes.size})", "${uiState.openedRoutes.size} Open Corridors", MaritimeCyan)
                                HqLedgerRow("Credit Liabilities", "-$${formatCompact(uiState.loanDebt)}", if (uiState.loanDebt > 0) CriticalCoral else InkSecondary)
                                HqLedgerRow("Total Net Worth", "$${formatCompact(uiState.netWorth)}", HighwayAmber, highlighted = true)
                                HqLedgerRow("Fleet CO₂ Footprint", "${String.format(Locale.US, "%.1f", uiState.totalCo2Tons)} t", InkSecondary)
                            }
                        }
                    }

                    FinanceSectionTab.BANK -> {
                        val dailyInterestDue = uiState.loanDebt * 0.015
                        HqGlassCard(accent = HighwayAmber.copy(alpha = 0.55f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(HighwayAmber.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = HighwayAmber, modifier = Modifier.size(21.dp))
                                        }
                                        Column {
                                            Text("Meridian Commercial Bank", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkWhite)
                                            Text("REVOLVING CREDIT • 1.5% DAILY APR", style = MonoSmall.copy(color = HighwayAmber, fontSize = 8.5.sp, fontWeight = FontWeight.Bold))
                                        }
                                    }
                                    Text(
                                        text = "${(debtRatio * 100).toInt()}% USED",
                                        style = MonoSmall.copy(
                                            color = if (debtRatio > 0.75f) CriticalCoral else InkSecondary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.5.sp,
                                        ),
                                    )
                                }

                                HqMeterBar(
                                    fraction = debtRatio,
                                    color = if (debtRatio > 0.75f) CriticalCoral else HighwayAmber,
                                )

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    MiniHqMetric("CREDIT LIMIT", "$${formatCompact(creditLimit)}", InkWhite)
                                    MiniHqMetric("USED DEBT", "$${formatCompact(uiState.loanDebt)}", if (uiState.loanDebt > 0) CriticalCoral else InkMuted)
                                    MiniHqMetric("AVAILABLE", "$${formatCompact(availableCredit)}", SignalEmerald)
                                }

                                if (uiState.loanDebt > 0) {
                                    HqLedgerRow(
                                        label = "Daily Interest Charge (00:00 UTC)",
                                        value = "-$${formatCompact(dailyInterestDue)} / day",
                                        valueColor = HighwayAmber,
                                    )
                                }
                            }
                        }

                        GameSectionStrip(title = "Draw Working Capital", accent = MaritimeCyan, trailing = "1.5% / DAY")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GameActionButton(
                                text = "Borrow $50K",
                                sublabel = "+$750/day fee",
                                icon = Icons.Rounded.TrendingUp,
                                accent = MaritimeCyan,
                                enabled = availableCredit >= 50_000.0,
                                testTagName = "borrow_50k_button",
                                onClick = { pendingAction = PendingHqFinanceAction.TakeLoan(50_000.0) },
                                modifier = Modifier.weight(1f),
                            )
                            GameActionButton(
                                text = "Borrow $150K",
                                sublabel = "+$2.2K/day",
                                icon = Icons.Rounded.AccountBalance,
                                accent = HighwayAmber,
                                enabled = availableCredit >= 150_000.0,
                                testTagName = "borrow_150k_button",
                                onClick = { pendingAction = PendingHqFinanceAction.TakeLoan(150_000.0) },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        GameSectionStrip(title = "Debt Repayment", accent = SignalEmerald)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val repay50 = 50_000.0.coerceAtMost(uiState.loanDebt).coerceAtMost(uiState.cash)
                            val repayAll = uiState.loanDebt.coerceAtMost(uiState.cash)
                            GameSteelButton(
                                text = "Repay $50K",
                                sublabel = if (repay50 > 0) "-$${formatCompact(repay50)}" else null,
                                icon = Icons.Rounded.Payments,
                                accent = SignalEmerald,
                                enabled = uiState.loanDebt > 0 && uiState.cash >= 1.0,
                                testTagName = "repay_loan_button",
                                onClick = { pendingAction = PendingHqFinanceAction.RepayLoan(repay50) },
                                modifier = Modifier.weight(1f),
                            )
                            GameActionButton(
                                text = if (uiState.loanDebt <= 0) "Debt Free" else "Pay Off All",
                                sublabel = if (uiState.loanDebt > 0) "$${formatCompact(repayAll)}" else null,
                                icon = Icons.Rounded.Payments,
                                accent = SignalEmerald,
                                enabled = uiState.loanDebt > 0 && uiState.cash >= uiState.loanDebt,
                                testTagName = "repay_all_loan_button",
                                onClick = { pendingAction = PendingHqFinanceAction.RepayLoan(uiState.loanDebt) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    FinanceSectionTab.MARKETS -> {
                        GameSectionStrip(
                            title = "Global Fuel Indices",
                            accent = HighwayAmber,
                            trailing = "LIVE MARKET",
                        )
                        HqGlassCard(accent = HighwayAmber.copy(alpha = 0.45f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.LocalGasStation, contentDescription = null, tint = HighwayAmber, modifier = Modifier.size(20.dp))
                                        Column {
                                            Text("ULSD Diesel Index", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkWhite)
                                            Text("Road & Marine Bunker Reference", style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp))
                                        }
                                    }
                                    Text(
                                        text = String.format(Locale.US, "$%.2f / L", uiState.dieselPrice),
                                        style = MonoMedium.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 15.sp),
                                    )
                                }
                                SparklineChart(
                                    points = uiState.dieselHistory,
                                    lineColor = HighwayAmber,
                                    height = 58.dp,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                HqLedgerRow("Jet-A1 Aviation Index", String.format(Locale.US, "$%.2f / L", uiState.jetFuelPrice), MaritimeCyan)
                                HqLedgerRow("Active Hub Discounts", "Buy bulk in Terminal Storage (-5% to -12%)", SignalEmerald)
                            }
                        }

                        GameSectionStrip(
                            title = "Treasury & Operations Feed",
                            accent = MaritimeCyan,
                            trailing = "${uiState.events.size} LOGS",
                        )
                        if (uiState.events.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.Payments,
                                title = "No Ledger Events Yet",
                                body = "Completed contracts, fuel deliveries, and interest charges appear here.",
                                accent = MaritimeCyan,
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                uiState.events.take(8).forEach { ev ->
                                    EventTickerStrip(event = ev)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    pendingAction?.let { act ->
        when (act) {
            is PendingHqFinanceAction.TakeLoan -> {
                val dailyInterest = act.amount * 0.015
                ConfirmSpendDialog(
                    title = "Draw Credit Loan",
                    subtitle = "Borrow $${formatCompact(act.amount)} at 1.5% daily APR",
                    confirmLabel = "Borrow $${formatCompact(act.amount)}",
                    accent = HighwayAmber,
                    icon = Icons.Rounded.AccountBalance,
                    cashDelta = act.amount,
                    currentCash = uiState.cash,
                    details = listOf(
                        SpendDetailLine("Daily Interest Charge", "-$${formatCompact(dailyInterest)} / day", CriticalCoral),
                        SpendDetailLine("Debt After Draw", "$${formatCompact(uiState.loanDebt + act.amount)}", HighwayAmber),
                    ),
                    warningText = "Loan interest is deducted automatically at 00:00 each in-game day.",
                    onConfirm = {
                        pendingAction = null
                        onTakeLoan(act.amount)
                    },
                    onDismiss = { pendingAction = null },
                    confirmTestTag = "confirm_take_loan_yes",
                )
            }

            is PendingHqFinanceAction.RepayLoan -> {
                ConfirmSpendDialog(
                    title = "Repay Credit Debt",
                    subtitle = "Pay down commercial facility balance",
                    confirmLabel = "Repay $${formatCompact(act.amount)}",
                    accent = SignalEmerald,
                    icon = Icons.Rounded.Payments,
                    cashDelta = -act.amount,
                    currentCash = uiState.cash,
                    details = listOf(
                        SpendDetailLine("Current Debt", "$${formatCompact(uiState.loanDebt)}", HighwayAmber),
                        SpendDetailLine("Remaining Debt", "$${formatCompact((uiState.loanDebt - act.amount).coerceAtLeast(0.0))}", SignalEmerald),
                    ),
                    onConfirm = {
                        pendingAction = null
                        onRepayLoan(act.amount)
                    },
                    onDismiss = { pendingAction = null },
                    confirmTestTag = "confirm_repay_loan_yes",
                )
            }
        }
    }
}

@Composable
private fun FinanceQuickCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xD90C1526))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Text(
            text = title,
            fontFamily = SpaceGroteskFont,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = InkWhite,
        )
        Text(
            text = "$value  →",
            style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
        )
    }
}

@Composable
private fun DivisionProfitBar(
    label: String,
    profit: Double,
    fraction: Float,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Text(label, style = MaterialTheme.typography.bodySmall.copy(color = InkWhite, fontWeight = FontWeight.SemiBold))
            }
            Text(
                text = "${if (profit >= 0) "+" else ""}$${formatCompact(profit)}",
                style = MonoSmall.copy(
                    color = if (profit >= 0) SignalEmerald else CriticalCoral,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                ),
            )
        }
        HqMeterBar(fraction = fraction, color = accent)
    }
}
