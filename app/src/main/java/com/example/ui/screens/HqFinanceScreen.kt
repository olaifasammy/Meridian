package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.BankCatalog
import com.example.game.BankOffer
import com.example.game.FinanceSystem
import com.example.game.FinanceTransaction
import com.example.game.FinanceTxnCategory
import com.example.game.LoanFacility
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.formatCompact
import com.example.ui.components.EventTickerStrip
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.RadialArcGauge
import com.example.ui.components.SparklineChart
import com.example.ui.components.directionalSlideTransform
import com.example.ui.components.gameCockpitBackground
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val FinCanvas = Color(0xFF11151C)
private val FinSurface = Color(0xFF141922)
private val FinSurfaceAlt = Color(0xFF181D25)
private val FinElevated = Color(0xFF1F2631)

private enum class FinanceTab(val label: String) {
    OVERVIEW("OVERVIEW"),
    STATEMENTS("STATEMENTS"),
    LEDGER("LEDGER"),
    BANK("BANK"),
}

private enum class LedgerFilter(val label: String, val group: String?) {
    ALL("ALL", null),
    INCOME("INCOME", "INCOME"),
    OPS("OPS", "OPS"),
    BANK("BANK", "BANK"),
    CAPEX("CAPEX", "CAPEX"),
}

/**
 * Executive Finance Console, Financial Statements, Transaction Ledger, and Multi-Bank Credit Desk.
 */
@Composable
fun HqFinanceHubScreen(
    uiState: MeridianUiState,
    onOpenBankLoan: (bankId: String, amount: Double, termDays: Int) -> Unit,
    onRepayLoanFacility: (loanId: String, amount: Double) -> Unit,
    onToggleLoanAutoPay: (loanId: String) -> Unit,
    onDepositSavings: (amount: Double) -> Unit,
    onWithdrawSavings: (amount: Double) -> Unit,
    onRequestReset: () -> Unit = {},
    onBack: () -> Unit,
) {
    var selectedTab by remember { mutableStateOf(FinanceTab.OVERVIEW) }
    var activeLoanOffer by remember { mutableStateOf<BankOffer?>(null) }

    BackHandler(enabled = selectedTab != FinanceTab.OVERVIEW) {
        selectedTab = FinanceTab.OVERVIEW
    }

    val activeDiv = uiState.activeDivision
    val credit = uiState.creditReport
    val availableCredit = (credit.maxLimit - uiState.loanDebt).coerceAtLeast(0.0)
    val profitMarginPct = if (uiState.totalRevenue > 1.0) {
        ((uiState.netOperatingProfit / uiState.totalRevenue) * 100.0).roundToInt().coerceIn(-99, 100)
    } else 0

    val tabAccent = when (selectedTab) {
        FinanceTab.OVERVIEW -> SignalEmerald
        FinanceTab.STATEMENTS -> MaritimeCyan
        FinanceTab.LEDGER -> Color(0xFF8FB4E8)
        FinanceTab.BANK -> HighwayAmber
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .gameCockpitBackground(tabAccent),
    ) {
        HqSubHeader(
            title = "Finance & Bank",
            subtitle = "${activeDiv.shortLabel.uppercase(Locale.US)} TREASURY • DAY ${uiState.gameDay}",
            accent = tabAccent,
            onBack = onBack,
            trailingBadge = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(credit.color.copy(alpha = 0.14f))
                        .border(1.dp, credit.color.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "${credit.rating} ${credit.score}",
                        style = MonoSmall.copy(
                            color = credit.color,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.5.sp,
                        ),
                    )
                }
            },
        )

        GameHeroSceneBanner(
            imageRes = R.drawable.img_hq_finance_1798912986448,
            eyebrow = "CORPORATE TREASURY DESK",
            title = "$${formatCompact(uiState.netWorth)}",
            subtitle = "CASH $${formatCompact(uiState.cash)} • VAULT $${formatCompact(uiState.savingsBalance)} • DEBT $${formatCompact(uiState.loanDebt)}",
            accent = tabAccent,
            height = 108.dp,
            trailing = {
                RadialArcGauge(
                    label = "CREDIT",
                    valueText = "${credit.score}",
                    fraction = ((credit.score - 350) / 500f).coerceIn(0f, 1f),
                    color = credit.color,
                    size = 58.dp,
                )
            },
        )

        GameSegmentBar(
            labels = FinanceTab.entries.map { it.label },
            selectedIndex = selectedTab.ordinal,
            accent = tabAccent,
            onSelect = { selectedTab = FinanceTab.entries[it] },
        )

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = directionalSlideTransform(orderOf = { it.ordinal }, durationMs = 200),
            label = "hq_finance_tabs",
            modifier = Modifier.weight(1f),
        ) { tab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FinCanvas)
                    .verticalScroll(rememberScrollState()),
            ) {
                when (tab) {
                    FinanceTab.OVERVIEW -> FinanceOverviewTab(
                        uiState = uiState,
                        profitMarginPct = profitMarginPct,
                        onRequestReset = onRequestReset,
                    )

                    FinanceTab.STATEMENTS -> FinanceStatementsTab(
                        uiState = uiState,
                        profitMarginPct = profitMarginPct,
                    )

                    FinanceTab.LEDGER -> FinanceLedgerTab(
                        ledger = uiState.ledger,
                    )

                    FinanceTab.BANK -> FinanceBankTab(
                        uiState = uiState,
                        availableCredit = availableCredit,
                        onDepositSavings = onDepositSavings,
                        onWithdrawSavings = onWithdrawSavings,
                        onApplyLoan = { offer -> activeLoanOffer = offer },
                        onRepayLoanFacility = onRepayLoanFacility,
                        onToggleLoanAutoPay = onToggleLoanAutoPay,
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    val offerToShow = activeLoanOffer
    if (offerToShow != null) {
        LoanApplicationDialog(
            offer = offerToShow,
            availableCredit = availableCredit,
            currentCash = uiState.cash,
            onConfirm = { amount, termDays ->
                activeLoanOffer = null
                onOpenBankLoan(offerToShow.id, amount, termDays)
            },
            onDismiss = { activeLoanOffer = null },
        )
    }
}

@Composable
private fun FinanceOverviewTab(
    uiState: MeridianUiState,
    profitMarginPct: Int,
    onRequestReset: () -> Unit,
) {
    val activeDiv = uiState.activeDivision
    val totalAssets = uiState.cash + uiState.savingsBalance + uiState.fleetBookValue + uiState.trailerBookValue
    val debtToEquityPct = if (uiState.netWorth > 1.0) {
        ((uiState.loanDebt / uiState.netWorth) * 100.0).roundToInt().coerceIn(0, 999)
    } else 0
    val credit = uiState.creditReport

    GameSectionStrip(
        title = "Treasury Snapshot",
        accent = SignalEmerald,
        trailing = if (uiState.netOperatingProfit >= 0) "PROFITABLE" else "DEFICIT",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FinSurface)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Net Worth Trend Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(FinSurfaceAlt)
                .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "NET WORTH TRAJECTORY",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, letterSpacing = 0.8.sp),
                    )
                    Text(
                        text = "$${formatCompact(uiState.netWorth)}",
                        style = MonoLarge.copy(
                            color = InkWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background((if (profitMarginPct >= 0) SignalEmerald else CriticalCoral).copy(alpha = 0.14f))
                        .border(
                            1.dp,
                            (if (profitMarginPct >= 0) SignalEmerald else CriticalCoral).copy(alpha = 0.45f),
                            RoundedCornerShape(6.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "OP MARGIN ${if (profitMarginPct >= 0) "+" else ""}$profitMarginPct%",
                        style = MonoSmall.copy(
                            color = if (profitMarginPct >= 0) SignalEmerald else CriticalCoral,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.5.sp,
                        ),
                    )
                }
            }
            SparklineChart(
                points = uiState.netWorthHistory,
                lineColor = if (uiState.netWorth >= 100_000.0) SignalEmerald else HighwayAmber,
                height = 54.dp,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // 2x2 KPI Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FinanceKpiTile(
                label = "LIQUID CASH",
                value = "$${formatCompact(uiState.cash)}",
                sub = "Ready for dispatch",
                accent = SignalEmerald,
                modifier = Modifier.weight(1f),
            )
            FinanceKpiTile(
                label = "SAVINGS VAULT",
                value = "$${formatCompact(uiState.savingsBalance)}",
                sub = "${String.format(Locale.US, "%.2f", BankCatalog.SAVINGS_DAILY_YIELD_PCT)}%/day yield",
                accent = MaritimeCyan,
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FinanceKpiTile(
                label = "TOTAL ASSETS",
                value = "$${formatCompact(totalAssets)}",
                sub = "Fleet + cash + vault",
                accent = InkWhite,
                modifier = Modifier.weight(1f),
            )
            FinanceKpiTile(
                label = "LOAN DEBT",
                value = "$${formatCompact(uiState.loanDebt)}",
                sub = if (uiState.loans.isEmpty()) "Debt-free" else "${uiState.loans.size} active facility",
                accent = if (uiState.loanDebt > 0.0) HighwayAmber else SignalEmerald,
                modifier = Modifier.weight(1f),
            )
        }

        // Ratios Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(FinElevated)
                .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp))
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RatioCell("MARGIN", "$profitMarginPct%", if (profitMarginPct >= 0) SignalEmerald else CriticalCoral, Modifier.weight(1f))
            RatioCell("DEBT/EQ", "$debtToEquityPct%", if (debtToEquityPct <= 40) SignalEmerald else HighwayAmber, Modifier.weight(1f))
            RatioCell("DAILY DUE", "$${formatCompact(uiState.totalDailyLoanPayment)}", if (uiState.totalDailyLoanPayment > 0) CriticalCoral else InkSecondary, Modifier.weight(1f))
            RatioCell("CREDIT USED", "${credit.debtRatioPct}%", credit.color, Modifier.weight(1f))
        }
    }

    GameSectionStrip(
        title = "Active Division P&L",
        accent = activeDiv.accent,
        trailing = activeDiv.shortLabel.uppercase(Locale.US),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FinSurface)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val divImage = when (activeDiv) {
            TransportMode.ROAD -> R.drawable.img_fleet_truck
            TransportMode.SEA -> R.drawable.img_fleet_ship
            TransportMode.AIR -> R.drawable.img_fleet_plane
        }
        val divTitle = when (activeDiv) {
            TransportMode.ROAD -> "Road Trucking Division"
            TransportMode.SEA -> "Maritime Shipping Division"
            TransportMode.AIR -> "Air Freight Division"
        }
        val divUnits = uiState.divisionFleet.size
        val divProfit = uiState.divisionLifetimeProfit
        val divDeliveries = uiState.divisionDeliveries
        val profitBar = if (abs(divProfit) < 1.0) 0.1f else (abs(divProfit) / 250_000.0).toFloat().coerceIn(0.08f, 1f)

        DivisionProfitCard(
            imageRes = divImage,
            title = divTitle,
            meta = "$divUnits units • $divDeliveries completed • ${uiState.divisionOpenedRoutes.size} corridors",
            profit = divProfit,
            fraction = profitBar,
            accent = activeDiv.accent,
        )

        val latest = uiState.events.firstOrNull()
        if (latest != null) {
            EventTickerStrip(latest)
        }

        HorizontalDivider(color = HairlineBorder, thickness = 1.dp)

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            TextButton(
                onClick = onRequestReset,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("finance_reset_career_btn"),
            ) {
                Text(
                    text = "Reset Company Career",
                    style = MonoSmall.copy(
                        color = CriticalCoral.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun FinanceStatementsTab(
    uiState: MeridianUiState,
    profitMarginPct: Int,
) {
    val activeDiv = uiState.activeDivision
    val fuelLabel = when (activeDiv) {
        TransportMode.ROAD -> "ULSD Diesel Burn"
        TransportMode.SEA -> "Marine Bunker Fuel"
        TransportMode.AIR -> "Jet-A1 Aviation Fuel"
    }
    val opsLabel = when (activeDiv) {
        TransportMode.ROAD -> "Maintenance & Tolls"
        TransportMode.SEA -> "Maintenance & Port Fees"
        TransportMode.AIR -> "Maintenance & Landing Fees"
    }
    val totalInflow = uiState.totalRevenue + uiState.savingsInterestEarned

    GameSectionStrip(
        title = "Income Statement",
        accent = MaritimeCyan,
        trailing = "CUMULATIVE P&L",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FinSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        StatementRow("Freight Revenue", uiState.totalRevenue, SignalEmerald, isPositive = true)
        StatementRow("Bank Interest Earned", uiState.savingsInterestEarned, MaritimeCyan, isPositive = true)
        HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 4.dp))
        StatementRow("Total Revenue", totalInflow, InkWhite, isPositive = true, bold = true)
        Spacer(Modifier.height(6.dp))
        StatementRow(fuelLabel, uiState.totalFuelExpense, CriticalCoral, isPositive = false)
        StatementRow(opsLabel, uiState.totalMaintenanceExpense, CriticalCoral, isPositive = false)
        StatementRow("Payroll & Fleet Upkeep", uiState.totalPayrollExpense, CriticalCoral, isPositive = false)
        StatementRow("Permits & Compliance", uiState.totalPermitExpense, HighwayAmber, isPositive = false)
        StatementRow("Loan Interest Expense", uiState.totalInterestExpense, CriticalCoral, isPositive = false)
        HorizontalDivider(color = StrongBorder, modifier = Modifier.padding(vertical = 6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(FinElevated)
                .border(
                    1.dp,
                    (if (uiState.netOperatingProfit >= 0) SignalEmerald else CriticalCoral).copy(alpha = 0.5f),
                    RoundedCornerShape(8.dp),
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "NET OPERATING PROFIT",
                    style = MonoSmall.copy(color = InkSecondary, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                )
                Text(
                    text = "Margin ${if (profitMarginPct >= 0) "+" else ""}$profitMarginPct% • CapEx $${formatCompact(uiState.totalCapexExpense)}",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                )
            }
            Text(
                text = "${if (uiState.netOperatingProfit >= 0) "+" else "-"}$${formatCompact(abs(uiState.netOperatingProfit))}",
                style = MonoMedium.copy(
                    color = if (uiState.netOperatingProfit >= 0) SignalEmerald else CriticalCoral,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                ),
            )
        }
    }

    GameSectionStrip(
        title = "Balance Sheet",
        accent = SignalEmerald,
        trailing = "ASSETS vs LIABILITIES",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FinSurface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        StatementRow("Operating Cash", uiState.cash, SignalEmerald, isPositive = true)
        StatementRow("High-Yield Savings Vault", uiState.savingsBalance, MaritimeCyan, isPositive = true)
        StatementRow("Fleet Book Value (${uiState.fleet.size} units)", uiState.fleetBookValue, InkWhite, isPositive = true)
        if (activeDiv == TransportMode.ROAD || uiState.trailerBookValue > 0.0) {
            StatementRow("Spare Trailer Assets", uiState.trailerBookValue, InkSecondary, isPositive = true)
        }
        StatementRow(
            "Active Network Corridors (${uiState.divisionOpenedRoutes.size})",
            0.0,
            InkMuted,
            isPositive = true,
            valueOverride = "${uiState.divisionOpenedRoutes.size} ROUTES",
        )
        HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 4.dp))
        StatementRow("Less: Loan Principal Debt", uiState.loanDebt, CriticalCoral, isPositive = false)
        HorizontalDivider(color = StrongBorder, modifier = Modifier.padding(vertical = 6.dp))
        StatementRow(
            "TOTAL EQUITY / NET WORTH",
            uiState.netWorth,
            if (uiState.netWorth >= 0) SignalEmerald else CriticalCoral,
            isPositive = uiState.netWorth >= 0,
            bold = true,
        )
    }

    // Mode-specific fuel index ONLY (never leaks other divisions' fuel types)
    val indexTitle = when (activeDiv) {
        TransportMode.ROAD -> "ULSD Diesel Spot Index"
        TransportMode.SEA -> "Marine Bunker Spot Index"
        TransportMode.AIR -> "Jet-A1 Spot Index"
    }
    val indexPrice = when (activeDiv) {
        TransportMode.ROAD -> String.format(Locale.US, "$%.2f / L", uiState.dieselPrice)
        TransportMode.SEA -> String.format(Locale.US, "$%.2f / L", uiState.dieselPrice * 0.78)
        TransportMode.AIR -> String.format(Locale.US, "$%.2f / L", uiState.jetFuelPrice)
    }
    val indexHint = when (activeDiv) {
        TransportMode.ROAD -> "Benchmark European highway diesel across unlocked depots"
        TransportMode.SEA -> "Low-sulfur marine bunker rate indexed to port bunkering hubs"
        TransportMode.AIR -> "Aviation turbine fuel benchmark across cargo airport hubs"
    }

    GameSectionStrip(
        title = indexTitle,
        accent = activeDiv.accent,
        trailing = "LIVE BENCHMARK",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FinSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(FinSurfaceAlt)
                .border(1.dp, activeDiv.accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(activeDiv.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalGasStation,
                    contentDescription = indexTitle,
                    tint = activeDiv.accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = indexTitle,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = InkWhite,
                )
                Text(
                    text = indexHint,
                    style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                )
            }
            Text(
                text = indexPrice,
                style = MonoMedium.copy(
                    color = activeDiv.accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                ),
            )
        }

        if (activeDiv != TransportMode.AIR && uiState.dieselHistory.size >= 2) {
            val series = if (activeDiv == TransportMode.SEA) {
                uiState.dieselHistory.map { it * 0.78f }
            } else uiState.dieselHistory
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(FinSurfaceAlt)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "7-DAY SPOT TREND",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp, letterSpacing = 0.7.sp),
                )
                SparklineChart(
                    points = series,
                    lineColor = activeDiv.accent,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun FinanceLedgerTab(
    ledger: List<FinanceTransaction>,
) {
    var selectedFilter by remember { mutableStateOf(LedgerFilter.ALL) }
    val filtered = remember(ledger, selectedFilter) {
        val group = selectedFilter.group
        if (group == null) ledger else ledger.filter { it.category.group == group }
    }
    val totalIn = remember(filtered) { filtered.filter { it.amount > 0 }.sumOf { it.amount } }
    val totalOut = remember(filtered) { filtered.filter { it.amount < 0 }.sumOf { abs(it.amount) } }

    GameSectionStrip(
        title = "Transaction Ledger",
        accent = Color(0xFF8FB4E8),
        trailing = "${filtered.size} ENTRIES",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FinSurface),
    ) {
        // Filter chips (48.dp min touch targets)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LedgerFilter.entries.forEach { f ->
                val selected = f == selectedFilter
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (selected) Color(0xFF8FB4E8) else FinElevated)
                        .border(
                            1.dp,
                            if (selected) Color(0xFF8FB4E8) else HairlineBorder,
                            RoundedCornerShape(7.dp),
                        )
                        .clickable { selectedFilter = f }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("ledger_filter_${f.label.lowercase(Locale.US)}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = f.label,
                        style = MonoSmall.copy(
                            color = if (selected) InkDark else InkSecondary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.5.sp,
                        ),
                    )
                }
            }
        }

        // Inflow/Outflow summary bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(FinElevated)
                .border(1.dp, HairlineBorder)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "INFLOW +$${formatCompact(totalIn)}",
                style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
            )
            Text(
                text = "OUTFLOW -$${formatCompact(totalOut)}",
                style = MonoSmall.copy(color = CriticalCoral, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
            )
        }

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ReceiptLong,
                    contentDescription = "No ledger entries",
                    tint = InkMuted,
                    modifier = Modifier.size(34.dp),
                )
                Text(
                    text = "No Transactions Recorded",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = InkWhite,
                )
                Text(
                    text = "Dispatches, deliveries, fuel purchases, and banking operations appear here automatically.",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 9.5.sp),
                )
            }
        } else {
            filtered.forEachIndexed { idx, txn ->
                LedgerEntryRow(
                    txn = txn,
                    background = if (idx % 2 == 0) FinSurface else FinSurfaceAlt,
                )
                HorizontalDivider(color = HairlineBorder, thickness = 0.6.dp)
            }
        }
    }
}

@Composable
private fun FinanceBankTab(
    uiState: MeridianUiState,
    availableCredit: Double,
    onDepositSavings: (Double) -> Unit,
    onWithdrawSavings: (Double) -> Unit,
    onApplyLoan: (BankOffer) -> Unit,
    onRepayLoanFacility: (String, Double) -> Unit,
    onToggleLoanAutoPay: (String) -> Unit,
) {
    val credit = uiState.creditReport

    // 1. Credit Profile Card
    GameSectionStrip(
        title = "Corporate Credit Profile",
        accent = credit.color,
        trailing = "${credit.rating} • ${credit.label.uppercase(Locale.US)}",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FinSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(FinSurfaceAlt)
                .border(1.dp, credit.color.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RadialArcGauge(
                label = credit.rating,
                valueText = "${credit.score}",
                fraction = ((credit.score - 350) / 500f).coerceIn(0f, 1f),
                color = credit.color,
                size = 64.dp,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "CREDIT LIMIT",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                    )
                    Text(
                        text = "$${formatCompact(credit.maxLimit)}",
                        style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                    )
                }
                HqMeterBar(
                    fraction = (credit.debtRatioPct / 100f).coerceIn(0f, 1f),
                    color = if (credit.debtRatioPct > 75) CriticalCoral else credit.color,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "DRAWN $${formatCompact(uiState.loanDebt)}",
                        style = MonoSmall.copy(color = HighwayAmber, fontSize = 8.5.sp),
                    )
                    Text(
                        text = "AVAIL $${formatCompact(availableCredit)}",
                        style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                    )
                }
            }
        }
    }

    // 2. High-Yield Savings Vault
    GameSectionStrip(
        title = "High-Yield Savings Vault",
        accent = MaritimeCyan,
        trailing = "${String.format(Locale.US, "%.2f", BankCatalog.SAVINGS_DAILY_YIELD_PCT)}% / DAY",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FinSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(FinSurfaceAlt)
                .border(1.dp, MaritimeCyan.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaritimeCyan.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Savings,
                    contentDescription = "Savings vault",
                    tint = MaritimeCyan,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$${formatCompact(uiState.savingsBalance)}",
                    style = MonoLarge.copy(color = InkWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "LIFETIME EARNED +$${formatCompact(uiState.savingsInterestEarned)} • LIQUID RESERVE",
                    style = MonoSmall.copy(color = MaritimeCyan, fontSize = 8.5.sp),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+$${formatCompact(uiState.savingsBalance * (BankCatalog.SAVINGS_DAILY_YIELD_PCT / 100.0))}",
                    style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                )
                Text(
                    text = "EST / DAY",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp),
                )
            }
        }

        // Single Deposit / Withdraw toggle + numeric amount input
        var isDeposit by remember { mutableStateOf(true) }
        var vaultAmountText by remember { mutableStateOf("") }
        val maxTransfer = if (isDeposit) uiState.cash else uiState.savingsBalance
        val parsedAmount = parseDollarInput(vaultAmountText) ?: 0.0
        val canSubmit = parsedAmount >= 100.0 && parsedAmount <= maxTransfer + 0.01
        val vaultAccent = if (isDeposit) SignalEmerald else MaritimeCyan

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(FinElevated)
                .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(true to "DEPOSIT", false to "WITHDRAW").forEach { (depMode, label) ->
                val active = isDeposit == depMode
                val segColor = if (depMode) SignalEmerald else MaritimeCyan
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) segColor.copy(alpha = 0.2f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (active) segColor.copy(alpha = 0.6f) else Color.Transparent,
                            RoundedCornerShape(6.dp),
                        )
                        .clickable {
                            isDeposit = depMode
                            vaultAmountText = ""
                        }
                        .testTag("vault_mode_${label.lowercase(Locale.US)}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MonoSmall.copy(
                            color = if (active) segColor else InkMuted,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.5.sp,
                        ),
                    )
                }
            }
        }

        FinanceAmountField(
            value = vaultAmountText,
            onValueChange = { vaultAmountText = sanitizeNumericInput(it) },
            placeholder = if (isDeposit) "Amount from cash (min $100)" else "Amount to cash (min $100)",
            maxLabel = "MAX",
            maxAmount = maxTransfer,
            accent = vaultAccent,
            testTagName = "vault_amount_input",
            supportingText = if (isDeposit) {
                "Available cash: $${formatCompact(uiState.cash)}"
            } else {
                "Available in vault: $${formatCompact(uiState.savingsBalance)}"
            },
        )

        GameActionButton(
            text = when {
                parsedAmount >= 100.0 && isDeposit -> "Deposit $${formatCompact(parsedAmount)}"
                parsedAmount >= 100.0 && !isDeposit -> "Withdraw $${formatCompact(parsedAmount)}"
                isDeposit -> "Deposit to Vault"
                else -> "Withdraw to Cash"
            },
            icon = Icons.Rounded.Savings,
            accent = vaultAccent,
            enabled = canSubmit,
            testTagName = "vault_submit_button",
            onClick = {
                val safeAmt = parsedAmount.coerceAtMost(maxTransfer)
                if (isDeposit) onDepositSavings(safeAmt) else onWithdrawSavings(safeAmt)
                vaultAmountText = ""
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }

    // 3. Active Loan Facilities
    GameSectionStrip(
        title = "Active Loan Facilities",
        accent = HighwayAmber,
        trailing = "${uiState.loans.size} OPEN",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FinSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (uiState.loans.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(FinSurfaceAlt)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = "Debt free",
                    tint = SignalEmerald,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "No active debt obligations. Your credit capacity is fully available below.",
                    style = MonoSmall.copy(color = InkSecondary, fontSize = 9.5.sp),
                )
            }
        } else {
            uiState.loans.forEach { loan ->
                ActiveLoanCard(
                    loan = loan,
                    currentCash = uiState.cash,
                    onToggleAutoPay = { onToggleLoanAutoPay(loan.id) },
                    onRepay = { amount -> onRepayLoanFacility(loan.id, amount) },
                )
            }
        }
    }

    // 4. Commercial Lenders Marketplace
    GameSectionStrip(
        title = "Commercial Lenders",
        accent = SignalEmerald,
        trailing = "${BankCatalog.offers.size} BANKS",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FinSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BankCatalog.offers.forEach { offer ->
            val eligible = credit.score >= offer.minCreditScore && availableCredit >= 10_000.0
            BankOfferCard(
                offer = offer,
                creditScore = credit.score,
                availableCredit = availableCredit,
                eligible = eligible,
                onApply = { onApplyLoan(offer) },
            )
        }
    }
}

@Composable
private fun ActiveLoanCard(
    loan: LoanFacility,
    currentCash: Double,
    onToggleAutoPay: () -> Unit,
    onRepay: (Double) -> Unit,
) {
    var payExpanded by remember(loan.id) { mutableStateOf(false) }
    var repayText by remember(loan.id) { mutableStateOf("") }
    val maxPay = loan.remainingBalance.coerceAtMost(currentCash)
    val parsedPay = parseDollarInput(repayText) ?: 0.0
    val canPay = parsedPay >= 1.0 && parsedPay <= maxPay + 0.01

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(FinSurfaceAlt)
            .border(1.dp, HighwayAmber.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = loan.bankName,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = InkWhite,
                )
                Text(
                    text = "${String.format(Locale.US, "%.2f", loan.dailyRatePct)}%/day • ${loan.daysRemaining}d left • Due $${formatCompact(loan.dailyTotalDue)}/d",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${formatCompact(loan.remainingBalance)}",
                    style = MonoMedium.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 14.sp),
                )
                Text(
                    text = "OF $${formatCompact(loan.originalPrincipal)}",
                    style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp),
                )
            }
        }

        HqMeterBar(fraction = loan.paidOffFraction, color = SignalEmerald)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onToggleAutoPay() },
            ) {
                Switch(
                    checked = loan.autoPayEnabled,
                    onCheckedChange = { onToggleAutoPay() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = InkDark,
                        checkedTrackColor = SignalEmerald,
                        uncheckedThumbColor = InkSecondary,
                        uncheckedTrackColor = FinElevated,
                    ),
                )
                Text(
                    text = if (loan.autoPayEnabled) "AUTO-PAY" else "MANUAL",
                    style = MonoSmall.copy(
                        color = if (loan.autoPayEnabled) SignalEmerald else InkMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.5.sp,
                    ),
                )
            }

            TextButton(
                onClick = { payExpanded = !payExpanded },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("loan_toggle_pay_${loan.id}"),
            ) {
                Text(
                    text = if (payExpanded) "CLOSE" else "MAKE PAYMENT",
                    style = MonoSmall.copy(
                        color = MaritimeCyan,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp,
                    ),
                )
            }
        }

        if (payExpanded) {
            HorizontalDivider(color = HairlineBorder)
            FinanceAmountField(
                value = repayText,
                onValueChange = { repayText = sanitizeNumericInput(it) },
                placeholder = "Payment amount",
                maxLabel = "FULL",
                maxAmount = maxPay,
                accent = SignalEmerald,
                testTagName = "loan_pay_input_${loan.id}",
                supportingText = "Balance $${formatCompact(loan.remainingBalance)} • Cash $${formatCompact(currentCash)}",
            )
            GameActionButton(
                text = if (parsedPay >= 1.0) "Pay $${formatCompact(parsedPay)}" else "Confirm Payment",
                accent = SignalEmerald,
                enabled = canPay,
                testTagName = "loan_pay_submit_${loan.id}",
                onClick = {
                    onRepay(parsedPay.coerceAtMost(maxPay))
                    repayText = ""
                    payExpanded = false
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun BankOfferCard(
    offer: BankOffer,
    creditScore: Int,
    availableCredit: Double,
    eligible: Boolean,
    onApply: () -> Unit,
) {
    val effectiveMax = offer.maxAmount.coerceAtMost(availableCredit)
    val lockedByScore = creditScore < offer.minCreditScore

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(FinSurfaceAlt)
            .border(
                1.dp,
                if (eligible) offer.accent.copy(alpha = 0.45f) else HairlineBorder,
                RoundedCornerShape(10.dp),
            )
            .clickable(enabled = eligible) { onApply() }
            .padding(12.dp)
            .testTag("bank_apply_${offer.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(offer.accent.copy(alpha = if (eligible) 0.16f else 0.08f))
                    .border(1.dp, offer.accent.copy(alpha = if (eligible) 0.5f else 0.2f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = offer.shortCode,
                    style = MonoSmall.copy(
                        color = if (eligible) offer.accent else InkMuted,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                    ),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = offer.name,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = if (eligible) InkWhite else InkSecondary,
                )
                Text(
                    text = when {
                        lockedByScore -> "Requires credit score ${offer.minCreditScore}+"
                        effectiveMax < 10_000.0 -> "Insufficient credit headroom"
                        else -> "Tap to apply • Up to $${formatCompact(effectiveMax)}"
                    },
                    style = MonoSmall.copy(
                        color = if (eligible) offer.accent else InkMuted,
                        fontSize = 8.5.sp,
                    ),
                )
            }
            if (eligible) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Apply at ${offer.name}",
                    tint = offer.accent,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = InkMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(7.dp))
                .background(FinElevated)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OfferSpec("DAILY RATE", "${String.format(Locale.US, "%.2f", offer.dailyRatePct)}%", offer.accent)
            OfferSpec("FEE", "${String.format(Locale.US, "%.2f", offer.originationFeePct)}%", InkSecondary)
            OfferSpec("MAX CAP", "$${formatCompact(offer.maxAmount)}", InkWhite)
            OfferSpec("TERMS", "${offer.allowedTermsDays.first()}–${offer.allowedTermsDays.last()}d", InkSecondary)
        }
    }
}

@Composable
private fun LoanApplicationDialog(
    offer: BankOffer,
    availableCredit: Double,
    currentCash: Double,
    onConfirm: (amount: Double, termDays: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val maxDraw = offer.maxAmount.coerceAtMost(availableCredit).coerceAtLeast(10_000.0)
    val minDraw = 10_000.0.coerceAtMost(maxDraw)
    var amountText by remember(offer.id, maxDraw) {
        mutableStateOf((25_000.0.coerceAtMost(maxDraw)).roundToInt().toString())
    }
    val parsedAmount = parseDollarInput(amountText) ?: 0.0
    val selectedAmount = parsedAmount.coerceIn(0.0, maxDraw)
    val validAmount = parsedAmount >= minDraw && parsedAmount <= maxDraw + 0.01
    var selectedTerm by remember(offer.id) { mutableIntStateOf(offer.allowedTermsDays.first()) }

    val (originationFee, estTotalInterest, firstDayPayment) = remember(offer, selectedAmount, selectedTerm) {
        FinanceSystem.estimateLoanSummary(offer, selectedAmount, selectedTerm)
    }
    val netDisbursed = (selectedAmount - originationFee).coerceAtLeast(0.0)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(FinSurface)
                .border(1.dp, StrongBorder, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = offer.name,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = InkWhite,
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.2f", offer.dailyRatePct)}%/day • ${String.format(Locale.US, "%.2f", offer.originationFeePct)}% origination fee",
                        style = MonoSmall.copy(color = offer.accent, fontSize = 9.sp),
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = InkSecondary,
                    )
                }
            }

            HorizontalDivider(color = HairlineBorder)

            Text(
                text = "PRINCIPAL AMOUNT",
                style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp, letterSpacing = 0.7.sp),
            )
            FinanceAmountField(
                value = amountText,
                onValueChange = { amountText = sanitizeNumericInput(it) },
                placeholder = "Enter loan amount",
                maxLabel = "MAX",
                maxAmount = maxDraw,
                accent = offer.accent,
                testTagName = "loan_amount_input",
                supportingText = if (parsedAmount > maxDraw + 0.01) {
                    "Exceeds limit of $${formatCompact(maxDraw)}"
                } else {
                    "Range: $${formatCompact(minDraw)} – $${formatCompact(maxDraw)}"
                },
                isError = amountText.isNotEmpty() && !validAmount,
            )

            Text(
                text = "REPAYMENT TERM",
                style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp, letterSpacing = 0.7.sp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                offer.allowedTermsDays.forEach { term ->
                    val active = selectedTerm == term
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (active) MaritimeCyan else FinElevated)
                            .border(1.dp, if (active) MaritimeCyan else HairlineBorder, RoundedCornerShape(7.dp))
                            .clickable { selectedTerm = term }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${term}d",
                            style = MonoSmall.copy(
                                color = if (active) InkDark else InkWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                            ),
                        )
                    }
                }
            }

            // Summary Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(FinSurfaceAlt)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                DialogLine("Gross Principal", "$${formatCompact(selectedAmount)}", InkWhite)
                DialogLine("Origination Fee", "-$${formatCompact(originationFee)}", CriticalCoral)
                DialogLine("Net Cash Disbursed", "+$${formatCompact(netDisbursed)}", SignalEmerald)
                HorizontalDivider(color = HairlineBorder)
                DialogLine("First-Day Due", "$${formatCompact(firstDayPayment)}/day", HighwayAmber)
                DialogLine("Est. Total Interest", "$${formatCompact(estTotalInterest)}", InkSecondary)
                DialogLine("Projected Cash", "$${formatCompact(currentCash + netDisbursed)}", SignalEmerald)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .weight(0.8f),
                ) {
                    Text(
                        text = "Cancel",
                        style = MonoSmall.copy(color = InkSecondary, fontWeight = FontWeight.Bold, fontSize = 10.5.sp),
                    )
                }
                GameActionButton(
                    text = "Draw Loan",
                    sublabel = "+$${formatCompact(netDisbursed)}",
                    icon = Icons.Rounded.AccountBalance,
                    accent = offer.accent,
                    enabled = validAmount,
                    testTagName = "confirm_open_bank_loan",
                    onClick = { onConfirm(parsedAmount.coerceAtMost(maxDraw), selectedTerm) },
                    modifier = Modifier.weight(1.4f),
                )
            }
        }
    }
}

private fun sanitizeNumericInput(raw: String): String =
    raw.filter { it.isDigit() }.take(10)

private fun parseDollarInput(raw: String): Double? =
    raw.replace(",", "").trim().toDoubleOrNull()

@Composable
private fun FinanceAmountField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    maxLabel: String,
    maxAmount: Double,
    accent: Color,
    testTagName: String,
    supportingText: String,
    isError: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            isError = isError,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MonoSmall.copy(color = InkMuted, fontSize = 11.sp),
                )
            },
            prefix = {
                Text(
                    text = "$ ",
                    style = MonoMedium.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp),
                )
            },
            trailingIcon = {
                TextButton(
                    onClick = {
                        val maxInt = maxAmount.toLong().coerceAtLeast(0L)
                        onValueChange(if (maxInt > 0L) maxInt.toString() else "")
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text(
                        text = maxLabel,
                        style = MonoSmall.copy(color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 9.5.sp),
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = MonoMedium.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FinCanvas,
                unfocusedContainerColor = FinCanvas,
                focusedBorderColor = accent,
                unfocusedBorderColor = HairlineBorder,
                errorBorderColor = CriticalCoral,
                cursorColor = accent,
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTagName),
        )
        Text(
            text = supportingText,
            style = MonoSmall.copy(
                color = if (isError) CriticalCoral else InkMuted,
                fontSize = 8.5.sp,
            ),
        )
    }
}

@Composable
private fun FinanceKpiTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(FinSurfaceAlt)
            .border(1.dp, HairlineBorder, RoundedCornerShape(9.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp, letterSpacing = 0.6.sp),
            maxLines = 1,
        )
        Text(
            text = value,
            style = MonoMedium.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 15.sp),
            maxLines = 1,
        )
        Text(
            text = sub,
            style = MonoSmall.copy(color = InkSecondary, fontSize = 8.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RatioCell(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MonoSmall.copy(color = color, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
        )
        Text(
            text = label,
            style = MonoSmall.copy(color = InkMuted, fontSize = 7.5.sp),
        )
    }
}

@Composable
private fun StatementRow(
    label: String,
    amount: Double,
    color: Color,
    isPositive: Boolean,
    bold: Boolean = false,
    valueOverride: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = SpaceGroteskFont,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            fontSize = if (bold) 12.5.sp else 12.sp,
            color = if (bold) InkWhite else InkSecondary,
            modifier = Modifier.weight(1f),
        )
        val formatted = valueOverride ?: run {
            val sign = if (amount < 0.01) "" else if (isPositive) "+" else "-"
            "$sign$${formatCompact(abs(amount))}"
        }
        Text(
            text = formatted,
            style = MonoSmall.copy(
                color = color,
                fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = if (bold) 12.sp else 11.sp,
            ),
        )
    }
}

@Composable
private fun LedgerEntryRow(
    txn: FinanceTransaction,
    background: Color,
) {
    val isIn = txn.amount >= 0
    val amountColor = if (isIn) SignalEmerald else CriticalCoral
    val catColor = when (txn.category) {
        FinanceTxnCategory.REVENUE, FinanceTxnCategory.FLEET_SALE -> SignalEmerald
        FinanceTxnCategory.INTEREST_EARNED, FinanceTxnCategory.BANK_WITHDRAW, FinanceTxnCategory.BANK_DEPOSIT -> MaritimeCyan
        FinanceTxnCategory.LOAN_DRAW, FinanceTxnCategory.LOAN_REPAY, FinanceTxnCategory.INTEREST_PAID -> HighwayAmber
        else -> InkSecondary
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(catColor.copy(alpha = 0.14f))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = txn.category.group,
                        style = MonoSmall.copy(color = catColor, fontWeight = FontWeight.ExtraBold, fontSize = 7.5.sp),
                    )
                }
                Text(
                    text = txn.title,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = InkWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "D${txn.day} ${String.format(Locale.US, "%02d:00", txn.hour)} • ${txn.detail}",
                style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "${if (isIn) "+" else "-"}$${formatCompact(abs(txn.amount))}",
                style = MonoSmall.copy(color = amountColor, fontWeight = FontWeight.Bold, fontSize = 11.sp),
            )
            Text(
                text = "BAL $${formatCompact(txn.balanceAfter)}",
                style = MonoSmall.copy(color = InkMuted, fontSize = 7.8.sp),
            )
        }
    }
}

@Composable
private fun BankPresetButton(
    label: String,
    accent: Color,
    enabled: Boolean,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(7.dp))
            .background(if (enabled) accent.copy(alpha = 0.16f) else FinElevated)
            .border(
                1.dp,
                if (enabled) accent.copy(alpha = 0.55f) else HairlineBorder,
                RoundedCornerShape(7.dp),
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTagName),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MonoSmall.copy(
                color = if (enabled) accent else InkMuted,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.5.sp,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun OfferSpec(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MonoSmall.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 10.sp),
        )
        Text(
            text = label,
            style = MonoSmall.copy(color = InkMuted, fontSize = 7.5.sp),
        )
    }
}

@Composable
private fun DialogLine(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MonoSmall.copy(color = InkSecondary, fontSize = 9.5.sp),
        )
        Text(
            text = value,
            style = MonoSmall.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 10.sp),
        )
    }
}

@Composable
private fun DivisionProfitCard(
    @DrawableRes imageRes: Int,
    title: String,
    meta: String,
    profit: Double,
    fraction: Float,
    accent: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(FinSurfaceAlt)
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MeridianAsyncImage(
            modelRes = imageRes,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp, 42.dp)
                .clip(RoundedCornerShape(7.dp))
                .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(7.dp)),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = meta,
                        style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${if (profit >= 0) "+" else "-"}$${formatCompact(abs(profit))}",
                    style = MonoMedium.copy(
                        color = if (profit >= 0) accent else CriticalCoral,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    ),
                )
            }
            HqMeterBar(fraction = fraction, color = accent)
        }
    }
}
