package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.formatCompact
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont

@Immutable
data class SpendDetailLine(
    val label: String,
    val value: String,
    val color: Color = InkWhite,
)

/**
 * Reusable game-styled financial confirmation dialog preventing accidental spending
 * of cash, gold, or credit across purchases, upgrades, repairs, dispatches, loans, and routes.
 */
@Composable
fun ConfirmSpendDialog(
    title: String,
    subtitle: String,
    confirmLabel: String,
    accent: Color = SignalEmerald,
    icon: ImageVector = Icons.Rounded.AccountBalanceWallet,
    cashDelta: Double = 0.0, // negative for expense, positive for refund/loan
    currentCash: Double? = null,
    goldDelta: Int = 0,
    currentGold: Int? = null,
    details: List<SpendDetailLine> = emptyList(),
    warningText: String? = null,
    confirmEnabled: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmTestTag: String = "confirm_spend_yes",
    cancelTestTag: String = "confirm_spend_cancel",
) {
    val projectedCash = if (currentCash != null) currentCash + cashDelta else null
    val projectedGold = if (currentGold != null) currentGold + goldDelta else null
    val affordableCash = projectedCash == null || projectedCash >= 0.0
    val affordableGold = projectedGold == null || projectedGold >= 0
    val canProceed = confirmEnabled && affordableCash && affordableGold

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF122038), Color(0xFF070D19)),
                        ),
                    )
                    .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    .testTag("confirm_spend_dialog"),
            ) {
                // Header strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.20f))
                            .border(1.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title.uppercase(),
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            letterSpacing = 0.8.sp,
                            color = InkWhite,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.sp),
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkMuted)
                    }
                }
                HorizontalDivider(color = accent.copy(alpha = 0.30f))

                // Cost & Details Breakdown
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (details.isNotEmpty() || currentCash != null || currentGold != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianCanvas)
                                .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            details.forEach { line ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = line.label,
                                        style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.5.sp),
                                    )
                                    Text(
                                        text = line.value,
                                        style = MonoSmall.copy(color = line.color, fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
                                    )
                                }
                            }

                            if (details.isNotEmpty() && (currentCash != null || currentGold != null)) {
                                HorizontalDivider(color = HairlineBorder.copy(alpha = 0.7f))
                            }

                            if (currentCash != null && projectedCash != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("Cash Now", style = MonoSmall.copy(color = InkMuted, fontSize = 10.sp))
                                    Text("$${formatCompact(currentCash)}", style = MonoSmall.copy(color = InkWhite, fontSize = 10.5.sp))
                                }
                                if (cashDelta != 0.0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = if (cashDelta < 0) "Transaction Cost" else "Credit / Refund",
                                            style = MonoSmall.copy(color = InkSecondary, fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                                        )
                                        Text(
                                            text = if (cashDelta < 0) "-$${formatCompact(-cashDelta)}" else "+$${formatCompact(cashDelta)}",
                                            style = MonoMedium.copy(
                                                color = if (cashDelta < 0) CriticalCoral else SignalEmerald,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("Cash After", style = MonoSmall.copy(color = InkWhite, fontSize = 10.5.sp, fontWeight = FontWeight.Bold))
                                        Text(
                                            text = "$${formatCompact(projectedCash)}",
                                            style = MonoMedium.copy(
                                                color = when {
                                                    projectedCash < 0.0 -> CriticalCoral
                                                    projectedCash < 10_000.0 -> HighwayAmber
                                                    else -> SignalEmerald
                                                },
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        )
                                    }
                                }
                            }

                            if (currentGold != null && projectedGold != null && goldDelta != 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("Gold After", style = MonoSmall.copy(color = Color(0xFFFFDF7A), fontSize = 10.5.sp, fontWeight = FontWeight.Bold))
                                    Text(
                                        text = "$currentGold G → $projectedGold G",
                                        style = MonoSmall.copy(
                                            color = if (projectedGold < 0) CriticalCoral else Color(0xFFFFDF7A),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    if (!warningText.isNullOrBlank() || !affordableCash || !affordableGold) {
                        val msg = when {
                            !affordableCash -> "Insufficient cash to complete this transaction."
                            !affordableGold -> "Insufficient Gold to complete this transaction."
                            else -> warningText!!
                        }
                        val warnColor = if (!affordableCash || !affordableGold) CriticalCoral else HighwayAmber
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(warnColor.copy(alpha = 0.14f))
                                .border(1.dp, warnColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                .padding(9.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = warnColor, modifier = Modifier.size(16.dp))
                            Text(msg, style = MaterialTheme.typography.bodySmall.copy(color = warnColor, fontSize = 10.5.sp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GameSteelButton(
                            text = "Cancel",
                            accent = InkSecondary,
                            onClick = onDismiss,
                            testTagName = cancelTestTag,
                            modifier = Modifier.weight(0.9f),
                        )
                        GameActionButton(
                            text = confirmLabel,
                            accent = if (canProceed) accent else Color(0xFF334A70),
                            contentColor = if (accent == CriticalCoral) InkWhite else InkDark,
                            enabled = canProceed,
                            onClick = onConfirm,
                            testTagName = confirmTestTag,
                            modifier = Modifier.weight(1.3f),
                        )
                    }
                }
            }
        }
    }
}
