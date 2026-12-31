package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.EquipmentType
import com.example.game.MeridianUiState
import com.example.game.RealTrailerCatalog
import com.example.game.TransportMode
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.media.RigSpriteLibrary
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Unified Obsidian Atelier Standalone Semi-Trailer Store (Road Division).
 * Shares the same spotlight stage, 4-column automotive spec ticker, elevated part cards,
 * and pinned Purchase Console as the flagship Truck Configurator.
 */
@Composable
fun StandaloneTrailerStoreContent(
    uiState: MeridianUiState,
    onBuyTrailer: (EquipmentType, String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val roadTrailers = remember { EquipmentType.forMode(TransportMode.ROAD) }
    var selectedEq by remember { mutableStateOf(roadTrailers.firstOrNull() ?: EquipmentType.CURTAINSIDER) }
    val ownedHubs = remember(uiState.unlockedHubCodes) {
        uiState.unlockedHubCodes.mapNotNull { WorldCatalog.hubsByCode[it] }
    }
    var selectedHubCode by remember(ownedHubs) {
        mutableStateOf(
            uiState.hqHubCode.takeIf { code -> ownedHubs.any { it.code == code } }
                ?: ownedHubs.firstOrNull()?.code
                ?: "RTM",
        )
    }
    var pendingFinance by remember { mutableStateOf<Boolean?>(null) }

    val spec = RealTrailerCatalog.specFor(selectedEq)
    val price = spec?.trailerPrice ?: selectedEq.upfitCost
    val downPayment = (price * 0.5).roundToInt().toDouble()
    val financedAmt = price - downPayment
    val availableCredit = (uiState.creditLimit - uiState.loanDebt).coerceAtLeast(0.0)
    val canBuyCash = uiState.cash >= price
    val canFinance = uiState.cash >= downPayment && availableCredit >= financedAmt

    val totalOwnedOfType = uiState.trailers.count { it.equipmentType == selectedEq }
    val spareOwnedOfType = uiState.trailers.count { it.equipmentType == selectedEq && it.hitchedToUnitId == null }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShowroomAbyss),
    ) {
        // 1. Monumental Spotlight Semi-Trailer Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.46f),
            contentAlignment = Alignment.Center,
        ) {
            ShowroomSpotlightBackdrop(accent = selectedEq.accent)

            AnimatedContent(
                targetState = selectedEq,
                transitionSpec = {
                    (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 5 } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(180)) { -it / 5 } + fadeOut(tween(140)))
                },
                label = "trailer_store_stage",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 18.dp, end = 18.dp, top = 74.dp, bottom = 58.dp),
            ) { eq ->
                val trSprite = RigSpriteLibrary.resolveTrailer(eq)
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (trSprite != null) {
                        Image(
                            painter = painterResource(id = trSprite.drawableRes),
                            contentDescription = eq.displayName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .height(176.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.LocalShipping,
                            contentDescription = eq.displayName,
                            tint = eq.accent,
                            modifier = Modifier.size(64.dp),
                        )
                    }
                }
            }

            // Editorial floor vignette
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xAA04070D),
                            0.24f to Color.Transparent,
                            0.68f to Color.Transparent,
                            0.90f to Color(0xCC05080E),
                            1.0f to ShowroomAbyss,
                        ),
                    ),
            )

            // Bottom Identity & Price Plaque
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = (spec?.oemName ?: "STANDALONE SEMI-TRAILER").uppercase(Locale.US),
                        style = MonoSmall.copy(
                            color = selectedEq.accent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp,
                            letterSpacing = 1.3.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = selectedEq.displayName,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        letterSpacing = (-0.4).sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "NO TRACTOR REQUIRED · ${if (totalOwnedOfType > 0) "OWNED $totalOwnedOfType ($spareOwnedOfType SPARE)" else "NOT IN YARD YET"}",
                        style = MonoSmall.copy(
                            color = if (spareOwnedOfType > 0) SignalEmerald else InkSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        maxLines = 1,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "TRAILER PRICE",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp),
                    )
                    Text(
                        text = "$${formatCompact(price)}",
                        style = MonoLarge.copy(color = InkWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "${"%.2f".format(selectedEq.rateBonus)}× RATE BONUS",
                        style = MonoSmall.copy(color = SignalEmerald, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold),
                    )
                }
            }
        }

        // 2. 4-Column Automotive Trailer Spec Ticker
        val maxTare = 12.0
        val trailerSpecs = remember(selectedEq, spec) {
            listOf(
                ShowroomSpecItem(
                    label = "PAYOUT",
                    value = "${"%.2f".format(selectedEq.rateBonus)}×",
                    sub = "Contract rate",
                    fraction = ((selectedEq.rateBonus - 0.85) / 0.55).toFloat().coerceIn(0.15f, 1f),
                    accent = SignalEmerald,
                ),
                ShowroomSpecItem(
                    label = "VOLUME",
                    value = "${(selectedEq.payloadMultiplier * 100).roundToInt()}%",
                    sub = "Payload mult.",
                    fraction = ((selectedEq.payloadMultiplier - 0.75) / 0.65).toFloat().coerceIn(0.15f, 1f),
                    accent = HighwayAmber,
                ),
                ShowroomSpecItem(
                    label = "TARE WT",
                    value = "${spec?.tareTons ?: 6.8}t",
                    sub = "Empty weight",
                    fraction = ((spec?.tareTons ?: 6.8) / maxTare).toFloat().coerceIn(0.2f, 1f),
                    accent = MaritimeCyan,
                ),
                ShowroomSpecItem(
                    label = "CHASSIS",
                    value = spec?.axleSpec?.substringBefore(" ") ?: "3-Axle",
                    sub = spec?.axleSpec?.substringAfter(" ", "Air") ?: "Air Spec",
                    fraction = if (selectedEq == EquipmentType.DOUBLE_TRAILER) 1f else if (selectedEq == EquipmentType.LOWBOY) 0.85f else 0.65f,
                    accent = selectedEq.accent,
                ),
            )
        }
        ShowroomSpecStrip(
            items = trailerSpecs,
            footerText = spec?.engineeringNote ?: selectedEq.tagline,
        )

        // 3. Trailer Lineup Header + Elevated Showcase Carousel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.32f)
                .background(ShowroomAbyss)
                .padding(top = 8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "SEMI-TRAILER CATALOG · ${roadTrailers.size} UNITS",
                    style = MonoSmall.copy(
                        color = InkMuted,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                    ),
                )
                Text(
                    text = "HITCH IN FLEET → WORKSHOP",
                    style = MonoSmall.copy(
                        color = SignalEmerald,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                    ),
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(roadTrailers, key = { it.name }) { eq ->
                    val eqSpec = RealTrailerCatalog.specFor(eq)
                    val eqSprite = RigSpriteLibrary.resolveTrailer(eq)
                    val eqPrice = eqSpec?.trailerPrice ?: eq.upfitCost
                    val isSel = eq == selectedEq
                    val spareCt = uiState.trailers.count { it.equipmentType == eq && it.hitchedToUnitId == null }

                    ShowroomPartCard(
                        eyebrow = eq.shortLabel,
                        title = eqSpec?.oemName ?: eq.displayName,
                        metric = "${eqSpec?.axleSpec ?: "3-Axle"} · ${"%.2f".format(eq.rateBonus)}× rate",
                        sub = "Tare ${eqSpec?.tareTons ?: 6.8}t · ${(eq.payloadMultiplier * 100).roundToInt()}% cap",
                        priceTag = "$${formatCompact(eqPrice)}",
                        accent = eq.accent,
                        selected = isSel,
                        thumbnailRes = eqSprite?.drawableRes,
                        thumbnailFit = true,
                        badgePill = if (spareCt > 0) "×$spareCt YARD" else null,
                        testTag = "trailer_store_card_${eq.name.lowercase(Locale.US)}",
                        onClick = { selectedEq = eq },
                    )
                }
            }
        }

        // 4. Unified Pinned Glass Purchase Console with Delivery Yard Dropdown
        ShowroomPurchaseDock(
            ownedHubs = ownedHubs,
            selectedHubCode = selectedHubCode,
            hqHubCode = uiState.hqHubCode,
            hubMetaText = { hub ->
                val spareCount = uiState.spareTrailersAt(hub.code).size
                "${hub.country} · $spareCount spare trailer${if (spareCount == 1) "" else "s"} in yard"
            },
            onSelectHub = { selectedHubCode = it },
            hubDropdownTag = "trailer_store_hub_dropdown",
            hubItemTag = { hub -> "trailer_yard_hub_${hub.code}" },
            primaryLabel = "BUY",
            primaryAmount = price,
            primarySub = "CASH TO $selectedHubCode YARD",
            primaryAccent = SignalEmerald,
            primaryEnabled = canBuyCash,
            primaryTag = "buy_trailer_cash",
            onPrimaryClick = { pendingFinance = false },
            secondaryLabel = "FINANCE",
            secondaryAmount = downPayment,
            secondarySub = "50% DOWN · 1.5%/DAY",
            secondaryEnabled = canFinance,
            secondaryTag = "buy_trailer_finance",
            onSecondaryClick = { pendingFinance = true },
            deliveryEyebrow = "YARD",
            rightBadgeText = "${uiState.spareTrailersAt(selectedHubCode).size} SPARE AT $selectedHubCode",
            rightBadgeColor = MaritimeCyan,
        )
    }

    pendingFinance?.let { isFinanced ->
        val payNow = if (isFinanced) downPayment else price
        val deliveryHub = WorldCatalog.hubsByCode[selectedHubCode]
        ConfirmSpendDialog(
            title = if (isFinanced) "Finance Semi-Trailer" else "Order Semi-Trailer",
            subtitle = selectedEq.displayName,
            confirmLabel = if (isFinanced) "Finance & Park" else "Buy & Park",
            accent = SignalEmerald,
            icon = if (isFinanced) Icons.Rounded.AccountBalance else Icons.Rounded.Payments,
            cashDelta = -payNow,
            currentCash = uiState.cash,
            details = buildList {
                add(SpendDetailLine("Model", spec?.oemName ?: selectedEq.displayName, selectedEq.accent))
                add(SpendDetailLine("Total Price", "$${formatCompact(price)}", InkWhite))
                add(
                    SpendDetailLine(
                        "Delivery Yard",
                        "${deliveryHub?.name ?: selectedHubCode} ($selectedHubCode)",
                        SignalEmerald,
                    ),
                )
                add(SpendDetailLine("Specs", "${spec?.axleSpec ?: "3-Axle"} · ${"%.2f".format(selectedEq.rateBonus)}× rate", InkSecondary))
                if (isFinanced) {
                    add(SpendDetailLine("50% Loan Added", "+$${formatCompact(financedAmt)}", HighwayAmber))
                }
            },
            warningText = "Standalone trailers park in your $selectedHubCode Trailer Yard. Hitch to any compatible tractor in Fleet → Workshop Bay.",
            onConfirm = {
                pendingFinance = null
                onBuyTrailer(selectedEq, selectedHubCode, isFinanced)
            },
            onDismiss = { pendingFinance = null },
            confirmTestTag = "confirm_trailer_buy_yes",
        )
    }
}
