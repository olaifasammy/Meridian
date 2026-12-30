package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.FleetTemplate
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSteelButton
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.TelemetryGaugeBar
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
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Full-screen Vehicle Showroom Stage — modeled after native mobile transport/racing games
 * rather than a scrollable web catalog of cards.
 */
@Composable
fun DealershipScreen(
    uiState: MeridianUiState,
    onSelectManufacturer: (String) -> Unit,
    onBuyCash: (FleetTemplate) -> Unit,
    onFinanceHalf: (FleetTemplate) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    val division = uiState.activeDivision
    val accent = division.accent
    val brands = WorldCatalog.manufacturers.filter { it.mode == division }
    val activeBrand = brands.firstOrNull { it.id == uiState.selectedManufacturerId } ?: brands.first()
    val brandModels = WorldCatalog.templates.filter {
        it.mode == division && it.manufacturerId == activeBrand.id
    }
    var selectedModelIdx by remember(activeBrand.id) { mutableIntStateOf(0) }
    var pendingPurchase by remember { mutableStateOf<Pair<FleetTemplate, Boolean>?>(null) }
    val activeModel = brandModels.getOrElse(selectedModelIdx) { brandModels.first() }
    val availableCredit = (uiState.creditLimit - uiState.loanDebt).coerceAtLeast(0.0)

    val levelOk = uiState.reputationLevel >= activeModel.minReputation
    val downPayment = (activeModel.purchasePrice * 0.5).roundToInt().toDouble()
    val financedAmt = activeModel.purchasePrice - downPayment
    val canBuyCash = levelOk && uiState.cash >= activeModel.purchasePrice
    val canFinance = levelOk && uiState.cash >= downPayment && availableCredit >= financedAmt

    // Normalized performance bar values against all templates in this division
    val divModels = WorldCatalog.templates.filter { it.mode == division }
    val maxPayload = divModels.maxOfOrNull { it.payloadTons } ?: 1.0
    val maxSpeed = divModels.maxOfOrNull { it.cruiseSpeedKmh } ?: 1.0
    val maxRange = divModels.maxOfOrNull { it.maxRangeKm } ?: 1
    val minBurn = divModels.minOfOrNull { it.fuelBurnPerKm } ?: 1.0

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Full-bleed Showroom Stage Backdrop (Top 44% of screen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.45f),
            ) {
                Crossfade(targetState = activeModel.modelId, label = "showroom_stage") { _ ->
                    MeridianAsyncImage(
                        modelRes = division.imageRes,
                        contentDescription = activeModel.modelName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                // Cinematic Spotlight Vignette fading to cockpit floor
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0xBB050B16),
                                0.35f to Color(0x22050B16),
                                0.72f to Color(0xAA060A12),
                                1.0f to ObsidianCanvas,
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                0.0f to accent.copy(alpha = 0.22f),
                                0.75f to Color.Transparent,
                            ),
                        ),
                )

                // Floating Top Game Header Bar over Artwork
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier.testTag("close_dealership_button"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xAA060A12))
                                        .border(1.dp, HairlineBorder, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back",
                                        tint = InkWhite,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = when (division) {
                                        TransportMode.ROAD -> "TRUCK SHOWROOM"
                                        TransportMode.SEA -> "NAVAL SHIPYARD"
                                        TransportMode.AIR -> "AIRCRAFT HANGAR"
                                    },
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    letterSpacing = 1.1.sp,
                                    color = InkWhite,
                                )
                                Text(
                                    text = "${activeBrand.country}  •  EST. ${activeBrand.founded}",
                                    style = MonoSmall.copy(color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                )
                            }
                        }

                        // Compact Gold Cash HUD Counter
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xCC060A12))
                                .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "$${formatCompact(uiState.cash)}",
                                style = MonoMedium.copy(color = SignalEmerald, fontSize = 13.5.sp, fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "CR $${formatCompact(availableCredit)}",
                                style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp),
                            )
                        }
                    }

                    // Sleek Manufacturer Selector Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        brands.forEach { brand ->
                            val selected = brand.id == activeBrand.id
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        onSelectManufacturer(brand.id)
                                        selectedModelIdx = 0
                                    }
                                    .testTag("dealer_brand_${brand.id}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) accent else Color(0xBB0A1426))
                                        .border(
                                            1.dp,
                                            if (selected) Color.White.copy(alpha = 0.5f) else HairlineBorder,
                                            RoundedCornerShape(8.dp),
                                        )
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = if (selected) InkDark else accent,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = brand.name.uppercase(Locale.US),
                                        fontFamily = SpaceGroteskFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.6.sp,
                                        color = if (selected) InkDark else InkWhite,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Overlay on Stage: Model Hero Name + Price + Spec Badges
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = activeModel.specTag,
                            style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(Icons.Rounded.Eco, contentDescription = null, tint = SignalEmerald, modifier = Modifier.size(12.dp))
                            Text(
                                text = "CO₂ ${activeModel.co2Rating}",
                                style = MonoSmall.copy(color = SignalEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                        if (!levelOk) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = HighwayAmber, modifier = Modifier.size(12.dp))
                                Text(
                                    text = "LV ${activeModel.minReputation} REQ",
                                    style = MonoSmall.copy(color = HighwayAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeModel.modelName,
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = InkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = activeModel.engineSpec,
                                style = MonoSmall.copy(color = InkSecondary, fontSize = 10.sp),
                            )
                        }
                        Text(
                            text = "$${formatCompact(activeModel.purchasePrice)}",
                            style = MonoLarge.copy(color = InkWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }

            // Interactive Model Switcher Bar (Edge-to-Edge underline game tabs!)
            if (brandModels.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0A1322)),
                ) {
                    brandModels.forEachIndexed { idx, model ->
                        val active = idx == selectedModelIdx
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { selectedModelIdx = idx }
                                .padding(top = 10.dp),
                        ) {
                            Text(
                                text = model.modelName.substringBefore(" "),
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                letterSpacing = 0.6.sp,
                                color = if (active) accent else InkMuted,
                                maxLines = 1,
                            )
                            Text(
                                text = "$${formatCompact(model.purchasePrice)}",
                                style = MonoSmall.copy(color = if (active) InkWhite else InkMuted, fontSize = 9.sp),
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(if (active) accent else Color.Transparent),
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = accent.copy(alpha = 0.30f))

            // Open Showroom Spec Sheet (NO CARDS!)
            Column(
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = activeModel.description,
                    style = MaterialTheme.typography.bodySmall.copy(color = InkWhite.copy(alpha = 0.85f)),
                )

                // Garage-style comparative performance bars drawn directly on the canvas
                TelemetryGaugeBar(
                    label = "PAYLOAD CAPACITY",
                    valueText = "${activeModel.payloadTons.toInt()} TONS",
                    fraction = (activeModel.payloadTons / maxPayload).toFloat(),
                    color = accent,
                )
                TelemetryGaugeBar(
                    label = "CRUISE SPEED",
                    valueText = "${activeModel.cruiseSpeedKmh.toInt()} KM/H",
                    fraction = (activeModel.cruiseSpeedKmh / maxSpeed).toFloat(),
                    color = SignalEmerald,
                )
                TelemetryGaugeBar(
                    label = "OPERATING RANGE",
                    valueText = "${formatCompact(activeModel.maxRangeKm.toDouble())} KM",
                    fraction = (activeModel.maxRangeKm.toDouble() / maxRange).toFloat(),
                    color = MaritimeCyan,
                )
                TelemetryGaugeBar(
                    label = "FUEL EFFICIENCY",
                    valueText = "${activeModel.fuelBurnPerKm} L/KM",
                    fraction = (minBurn / activeModel.fuelBurnPerKm.coerceAtLeast(0.01)).toFloat(),
                    color = HighwayAmber,
                )

                HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "UPKEEP $${activeModel.upkeepPerHour.toInt()}/HR",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 10.sp),
                    )
                    Text(
                        text = "FUEL: ${activeModel.mode.fuelName.uppercase(Locale.US)}",
                        style = MonoSmall.copy(color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "DELIVERS TO ${uiState.unlockedHubCodes.firstOrNull() ?: "RTM"}",
                        style = MonoSmall.copy(color = SignalEmerald, fontSize = 10.sp),
                    )
                }
            }

            // Pinned Bottom Purchase Dock with Beveled 3D Game Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0A1426), Color(0xFF050912)),
                        ),
                    )
                    .navigationBarsPadding(),
            ) {
                HorizontalDivider(color = accent.copy(alpha = 0.35f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GameActionButton(
                        text = "BUY CASH",
                        sublabel = "$${formatCompact(activeModel.purchasePrice)}",
                        icon = Icons.Rounded.Payments,
                        accent = accent,
                        enabled = canBuyCash,
                        testTagName = "buy_cash_${activeModel.modelId}",
                        onClick = { pendingPurchase = activeModel to false },
                        modifier = Modifier.weight(1f),
                    )
                    GameSteelButton(
                        text = "FINANCE 50%",
                        sublabel = "$${formatCompact(downPayment)} DOWN",
                        icon = Icons.Rounded.AccountBalance,
                        accent = MaritimeCyan,
                        enabled = canFinance,
                        testTagName = "finance_50_${activeModel.modelId}",
                        onClick = { pendingPurchase = activeModel to true },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    pendingPurchase?.let { (model, isFinance) ->
        val payNow = if (isFinance) (model.purchasePrice * 0.5).roundToInt().toDouble() else model.purchasePrice
        val loanAdded = if (isFinance) model.purchasePrice - payNow else 0.0
        val dailyInt = loanAdded * 0.015
        ConfirmSpendDialog(
            title = if (isFinance) "Confirm Financing" else "Confirm Purchase",
            subtitle = "${model.modelName} (${model.mode.label})",
            confirmLabel = if (isFinance) "Finance & Buy" else "Buy Vehicle",
            accent = accent,
            icon = if (isFinance) Icons.Rounded.AccountBalance else Icons.Rounded.Payments,
            cashDelta = -payNow,
            currentCash = uiState.cash,
            details = buildList {
                add(SpendDetailLine("Sticker Price", "$${formatCompact(model.purchasePrice)}", InkWhite))
                add(SpendDetailLine("Delivery Hub", uiState.unlockedHubCodes.firstOrNull() ?: "RTM", SignalEmerald))
                add(SpendDetailLine("Payload / Speed", "${model.payloadTons.toInt()}t • ${model.cruiseSpeedKmh.toInt()} km/h", accent))
                if (isFinance) {
                    add(SpendDetailLine("50% Loan Added", "+$${formatCompact(loanAdded)}", HighwayAmber))
                    add(SpendDetailLine("Est. Interest", "-$${formatCompact(dailyInt)} / day", com.example.ui.theme.CriticalCoral))
                }
            },
            warningText = if (isFinance) "Financed balance accrues 1.5% daily interest until repaid in Ledger." else null,
            onConfirm = {
                pendingPurchase = null
                if (isFinance) onFinanceHalf(model) else onBuyCash(model)
            },
            onDismiss = { pendingPurchase = null },
            confirmTestTag = "confirm_vehicle_buy_yes",
        )
    }
}
