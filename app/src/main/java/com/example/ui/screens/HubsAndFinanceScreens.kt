package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.components.SparklineChart
import com.example.ui.components.SpendDetailLine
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
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

private sealed interface PendingFinanceAction {
    data class TakeLoan(val amount: Double) : PendingFinanceAction
    data class RepayLoan(val amount: Double) : PendingFinanceAction
}

@Composable
fun FinanceScreen(
    uiState: MeridianUiState,
    onTakeLoan: (Double) -> Unit,
    onRepayLoan: (Double) -> Unit,
    onRequestReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeDiv = uiState.activeDivision
    var pendingAction by remember { mutableStateOf<PendingFinanceAction?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .gameCockpitBackground(activeDiv.accent)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(activeDiv.accent.copy(alpha = 0.14f), Color.Transparent),
                    ),
                )
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = "UNIFIED TREASURY",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp,
                        color = SignalEmerald,
                    )
                    Text(
                        text = "$${formatCompact(uiState.cash)}",
                        style = MonoLarge.copy(color = InkWhite, fontSize = 30.sp, fontWeight = FontWeight.Bold),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("NET WORTH", style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontSize = 9.sp))
                    Text(
                        text = "$${formatCompact(uiState.netWorth)}",
                        style = MonoMedium.copy(color = activeDiv.accent, fontWeight = FontWeight.Bold, fontSize = 16.sp),
                    )
                }
            }
            SparklineChart(
                points = uiState.netWorthHistory,
                lineColor = SignalEmerald,
                height = 64.dp,
            )
        }
        HorizontalDivider(color = HairlineBorder)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A1220))
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            InlineStat("PROFIT", "$${formatCompact(uiState.netOperatingProfit)}", if (uiState.netOperatingProfit >= 0) SignalEmerald else CriticalCoral)
            InlineStat("CO₂", "${String.format(Locale.US, "%.1f", uiState.totalCo2Tons)}t", MaritimeCyan)
            InlineStat("TRIPS", "${uiState.totalDeliveries}", InkWhite)
            InlineStat("SLA", "${uiState.onTimeRatePct}%", if (uiState.onTimeRatePct >= 85) SignalEmerald else HighwayAmber)
        }
        HorizontalDivider(color = HairlineBorder)

        GameSectionStrip(
            title = "${activeDiv.shortLabel} DIVISION & RANK",
            accent = activeDiv.accent,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RadialArcGauge(
                label = "REP LV ${uiState.reputationLevel}",
                valueText = "${(uiState.reputationProgress * 100).toInt()}%",
                fraction = uiState.reputationProgress,
                color = HighwayAmber,
                size = 64.dp,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                LedgerRow("${activeDiv.shortLabel} Assets", "${uiState.divisionFleet.size} ($${formatCompact(uiState.divisionBookValue)})", InkWhite)
                LedgerRow("${activeDiv.shortLabel} Deliveries", "${uiState.divisionDeliveries}", activeDiv.accent)
                LedgerRow("${activeDiv.shortLabel} Trip Profit", "+$${formatCompact(uiState.divisionLifetimeProfit)}", SignalEmerald)
            }
        }
        HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))

        GameSectionStrip(
            title = if (activeDiv == TransportMode.AIR) "JET-A FUEL MARKET" else "DIESEL FUEL MARKET",
            accent = if (activeDiv == TransportMode.AIR) SignalEmerald else HighwayAmber,
            trailing = "$${String.format(Locale.US, "%.2f", if (activeDiv == TransportMode.AIR) uiState.jetFuelPrice else uiState.dieselPrice)} / L",
        )
        if (activeDiv != TransportMode.AIR) {
            SparklineChart(
                points = uiState.dieselHistory,
                lineColor = HighwayAmber,
                height = 50.dp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
        } else {
            Text(
                text = "Jet-A fluctuates hourly based on global cargo volume.",
                style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
        HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))

        GameSectionStrip(title = "UNIFIED P&L LEDGER", accent = SignalEmerald)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            LedgerRow("Freight Revenue", "+$${formatCompact(uiState.totalRevenue)}", SignalEmerald)
            LedgerRow("Fuel Costs", "-$${formatCompact(uiState.totalFuelExpense)}", CriticalCoral)
            LedgerRow("Maintenance & Port Fees", "-$${formatCompact(uiState.totalMaintenanceExpense)}", CriticalCoral)
            LedgerRow("Crew Payroll & Upkeep", "-$${formatCompact(uiState.totalPayrollExpense)}", CriticalCoral)
            LedgerRow("Credit Interest", "-$${formatCompact(uiState.totalInterestExpense)}", HighwayAmber)
        }
        HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))

        GameSectionStrip(
            title = "CREDIT FACILITY (1.5%/DAY)",
            accent = MaritimeCyan,
            trailing = "DEBT $${formatCompact(uiState.loanDebt)}",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = MaritimeCyan, modifier = Modifier.size(16.dp))
                Text(
                    text = "Limit $${formatCompact(uiState.creditLimit)}  •  Available $${formatCompact((uiState.creditLimit - uiState.loanDebt).coerceAtLeast(0.0))}",
                    style = MonoSmall.copy(color = InkSecondary),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameActionButton(
                    text = "+$50K",
                    accent = MaritimeCyan,
                    enabled = uiState.loanDebt + 50_000.0 <= uiState.creditLimit,
                    bevelDepth = 3.dp,
                    testTagName = "borrow_50k_button",
                    onClick = { pendingAction = PendingFinanceAction.TakeLoan(50_000.0) },
                    modifier = Modifier.weight(1f),
                )
                GameActionButton(
                    text = "+$150K",
                    accent = MaritimeCyan,
                    enabled = uiState.loanDebt + 150_000.0 <= uiState.creditLimit,
                    bevelDepth = 3.dp,
                    testTagName = "borrow_150k_button",
                    onClick = { pendingAction = PendingFinanceAction.TakeLoan(150_000.0) },
                    modifier = Modifier.weight(1f),
                )
                GameSteelButton(
                    text = "REPAY",
                    accent = SignalEmerald,
                    enabled = uiState.loanDebt > 0 && uiState.cash > 0,
                    testTagName = "repay_loan_button",
                    onClick = {
                        val repayAmt = 50_000.0.coerceAtMost(uiState.loanDebt).coerceAtMost(uiState.cash)
                        pendingAction = PendingFinanceAction.RepayLoan(repayAmt)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (uiState.events.isNotEmpty()) {
            GameSectionStrip(title = "OPERATIONS LOG", accent = InkSecondary)
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                uiState.events.take(5).forEach { ev ->
                    EventTickerStrip(event = ev)
                }
            }
        }

        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            GameSteelButton(
                text = "RESET CAREER",
                icon = Icons.Rounded.RestartAlt,
                accent = CriticalCoral,
                testTagName = "reset_career_button",
                onClick = onRequestReset,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    pendingAction?.let { act ->
        when (act) {
            is PendingFinanceAction.TakeLoan -> {
                val dailyInterest = act.amount * 0.015
                ConfirmSpendDialog(
                    title = "Take Credit Loan",
                    subtitle = "Borrow $${formatCompact(act.amount)} at 1.5% daily interest",
                    confirmLabel = "Borrow $${formatCompact(act.amount)}",
                    accent = HighwayAmber,
                    icon = Icons.Rounded.AccountBalance,
                    cashDelta = act.amount,
                    currentCash = uiState.cash,
                    details = listOf(
                        SpendDetailLine("Daily Interest Fee", "-$${formatCompact(dailyInterest)} / day", CriticalCoral),
                        SpendDetailLine("Debt After", "$${formatCompact(uiState.loanDebt + act.amount)}", HighwayAmber),
                    ),
                    warningText = "Loan interest is charged automatically every game day at 00:00.",
                    onConfirm = {
                        pendingAction = null
                        onTakeLoan(act.amount)
                    },
                    onDismiss = { pendingAction = null },
                    confirmTestTag = "confirm_take_loan_yes",
                )
            }

            is PendingFinanceAction.RepayLoan -> {
                ConfirmSpendDialog(
                    title = "Repay Loan",
                    subtitle = "Reduce credit debt using treasury cash",
                    confirmLabel = "Repay $${formatCompact(act.amount)}",
                    accent = SignalEmerald,
                    icon = Icons.Rounded.Payments,
                    cashDelta = -act.amount,
                    currentCash = uiState.cash,
                    details = listOf(
                        SpendDetailLine("Current Debt", "$${formatCompact(uiState.loanDebt)}", HighwayAmber),
                        SpendDetailLine("Debt After", "$${formatCompact((uiState.loanDebt - act.amount).coerceAtLeast(0.0))}", SignalEmerald),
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
private fun InlineStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontSize = 8.5.sp, letterSpacing = 0.6.sp))
        Text(text = value, style = MonoMedium.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp), maxLines = 1)
    }
}

@Composable
private fun LedgerRow(label: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary))
        Text(value, style = MonoSmall.copy(color = color, fontWeight = FontWeight.Bold))
    }
}

@Composable
fun ResetCareerDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = { Text("Start New Career?", color = InkWhite, fontFamily = SpaceGroteskFont) },
        text = { Text("This clears your fleet, cash, hubs, and progress.", color = InkSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Reset", color = CriticalCoral) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = InkWhite) }
        },
    )
}
