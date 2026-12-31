package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.getValue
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.game.MeridianUiState
import com.example.game.formatCompact
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder

private data class GuideStepInfo(
    val title: String,
    val hint: String,
    val targetLabel: String,
    val accent: Color,
    val icon: ImageVector,
)

private val guideSteps = listOf(
    GuideStepInfo(
        title = "LIVE MAP COMMAND",
        hint = "Your fleet runs continuously in 3× live time. Tap any moving vehicle on the map for live GPS telemetry & engine audio.",
        targetLabel = "MAP TAB",
        accent = SignalEmerald,
        icon = Icons.Rounded.Public,
    ),
    GuideStepInfo(
        title = "CARGO CONTRACTS",
        hint = "Dispatch idle units on eligible loads along your opened corridors. Every terminal enforces real cargo restrictions.",
        targetLabel = "LOADS TAB",
        accent = HighwayAmber,
        icon = Icons.Rounded.Inventory2,
    ),
    GuideStepInfo(
        title = "FLEET GARAGE",
        hint = "Perform Check A/D maintenance, customize liveries, track profit per unit, or visit manufacturers to expand.",
        targetLabel = "FLEET TAB",
        accent = HighwayAmber,
        icon = Icons.Rounded.LocalShipping,
    ),
    GuideStepInfo(
        title = "HUBS & ROUTES",
        hint = "Select your region, upgrade starter depots, buy premium mega-hubs like Rotterdam, and inspect route profit before opening.",
        targetLabel = "HUBS TAB",
        accent = MaritimeCyan,
        icon = Icons.Rounded.Hub,
    ),
    GuideStepInfo(
        title = "TREASURY LEDGER",
        hint = "Monitor net worth, P&L breakdown, diesel & Jet-A fuel markets, and credit loans across all divisions.",
        targetLabel = "LEDGER TAB",
        accent = SignalEmerald,
        icon = Icons.Rounded.Assessment,
    ),
    GuideStepInfo(
        title = "COMPANY PROFILE",
        hint = "Tap your emblem at the top-left anytime to switch between Road, Sea & Air divisions, toggle audio, or replay this guide.",
        targetLabel = "TOP-LEFT BADGE",
        accent = MaritimeCyan,
        icon = Icons.Rounded.Badge,
    ),
)

@Composable
fun WelcomeCommanderDialog(
    uiState: MeridianUiState,
    onStartGuide: () -> Unit,
    onSkip: () -> Unit,
) {
    Dialog(onDismissRequest = onSkip) {
        AnimatedModalCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF070E1B))
                    .border(1.5.dp, SignalEmerald.copy(alpha = 0.65f), RoundedCornerShape(20.dp)),
            ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
            ) {
                MeridianAsyncImage(
                    modelRes = R.drawable.img_splash_transport_1798661466494,
                    contentDescription = "Welcome to Meridian",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0x55060B15),
                                1.0f to Color(0xFF070E1B),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "OPERATIONS ONLINE  •  3× LIVE",
                        style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.5.sp, letterSpacing = 1.sp),
                    )
                    Text(
                        text = "Welcome, ${uiState.companyName}!",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Your free starter HQ (${uiState.hqHubCode}) and first corridor are live. Your Founder Bonus has been credited to your treasury.",
                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 12.sp),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SignalEmerald.copy(alpha = 0.12f))
                        .border(1.dp, SignalEmerald.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("BALANCE", style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp))
                        Text("$${formatCompact(uiState.cash)}", style = MonoMedium.copy(color = SignalEmerald, fontWeight = FontWeight.Bold))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("GOLD", style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp))
                        Text("${uiState.gold} G", style = MonoMedium.copy(color = HighwayAmber, fontWeight = FontWeight.Bold))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("STARTER HQ", style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp))
                        Text("${uiState.hqHubCode} LV ${uiState.hubLevelOf(uiState.hqHubCode)}", style = MonoMedium.copy(color = MaritimeCyan, fontWeight = FontWeight.Bold))
                    }
                }

                GameActionButton(
                    text = "Start Live Button Guide",
                    icon = Icons.Rounded.RocketLaunch,
                    accent = SignalEmerald,
                    contentColor = InkDark,
                    sublabel = "60-SEC INTERACTIVE WALKTHROUGH",
                    testTagName = "welcome_start_guide_button",
                    onClick = onStartGuide,
                    modifier = Modifier.fillMaxWidth(),
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onSkip)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Skip tour and jump in",
                        style = MonoSmall.copy(color = InkMuted, fontWeight = FontWeight.Bold, fontSize = 10.5.sp),
                    )
                }
            }
        }
        }
    }
}

@Composable
fun RealtimeButtonGuideBar(
    stepIndex: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visible = stepIndex in guideSteps.indices
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
        ),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = modifier,
    ) {
        val info = guideSteps[stepIndex.coerceIn(0, guideSteps.lastIndex)]
        val isLast = stepIndex == guideSteps.lastIndex
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xF511203A), Color(0xFA070D19)),
                    ),
                )
                .border(1.5.dp, info.accent.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("realtime_guide_bar"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(info.accent.copy(alpha = 0.22f))
                            .border(1.dp, info.accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(info.icon, contentDescription = null, tint = info.accent, modifier = Modifier.size(17.dp))
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "GUIDE ${stepIndex + 1}/${guideSteps.size}",
                                style = MonoSmall.copy(color = info.accent, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                            )
                            Text(
                                text = "→ ${info.targetLabel}",
                                style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 8.sp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(info.accent)
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                            )
                        }
                        Text(
                            text = info.title,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = InkWhite,
                        )
                    }
                }
                IconButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("guide_skip_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Dismiss guide", tint = InkMuted, modifier = Modifier.size(18.dp))
                }
            }

            AnimatedContent(
                targetState = stepIndex,
                transitionSpec = directionalSlideTransform(orderOf = { it }, durationMs = 220),
                label = "guide_step_slide",
            ) { sIdx ->
                val sInfo = guideSteps[sIdx.coerceIn(0, guideSteps.lastIndex)]
                Text(
                    text = sInfo.hint,
                    style = MaterialTheme.typography.bodySmall.copy(color = InkWhite.copy(alpha = 0.88f), fontSize = 11.5.sp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    guideSteps.indices.forEach { i ->
                        val dotWidth by animateDpAsState(
                            targetValue = if (i == stepIndex) 16.dp else 6.dp,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
                            label = "guide_dot_w_$i",
                        )
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(if (i <= stepIndex) info.accent else Color(0xFF22324F)),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(info.accent)
                            .clickable(onClick = onNext)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("guide_next_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (isLast) "GOT IT" else "NEXT",
                                style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 10.5.sp),
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = InkDark,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
