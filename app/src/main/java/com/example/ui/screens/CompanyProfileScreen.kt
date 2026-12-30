package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.formatCompact
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.RadialArcGauge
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
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder

@Composable
fun CompanyProfileScreen(
    uiState: MeridianUiState,
    onSelectDivision: (TransportMode) -> Unit,
    onToggleSound: () -> Unit,
    onReplayGuide: () -> Unit = {},
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    val activeDiv = uiState.activeDivision
    val scrollState = rememberScrollState()

    val rankTitle = when {
        uiState.reputationLevel >= 12 -> "GLOBAL TITAN"
        uiState.reputationLevel >= 8 -> "EXECUTIVE DIRECTOR"
        uiState.reputationLevel >= 5 -> "FLEET ADMIRAL"
        uiState.reputationLevel >= 3 -> "REGIONAL COMMANDER"
        else -> "DISPATCH COMMANDER"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .gameCockpitBackground(activeDiv.accent),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 104.dp),
        ) {
            // Full-bleed hero command header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp),
            ) {
                MeridianAsyncImage(
                    modelRes = R.drawable.img_command_hero,
                    contentDescription = "Meridian Command Headquarters",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0xBB040812),
                                0.45f to Color(0x88081224),
                                0.85f to ObsidianCanvas.copy(alpha = 0.94f),
                                1.0f to ObsidianCanvas,
                            ),
                        ),
                )

                // Top bar inside hero
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("profile_back_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xB3091224))
                                .border(1.dp, StrongBorder, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to command",
                                tint = InkWhite,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Text(
                        text = "COMPANY PROFILE",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 1.6.sp,
                        color = InkWhite.copy(alpha = 0.92f),
                    )

                    Spacer(Modifier.size(48.dp))
                }

                // Emblem + Company Identity + XP Radial Dial
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0A1426))
                            .border(3.dp, activeDiv.accent, CircleShape)
                            .padding(3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        MeridianAsyncImage(
                            modelRes = R.drawable.ic_meridian_icon,
                            contentDescription = "Meridian Logistics Emblem",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = uiState.companyName.uppercase(),
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            letterSpacing = 0.6.sp,
                            color = InkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(activeDiv.accent),
                            )
                            Text(
                                text = "LV ${uiState.reputationLevel}  •  $rankTitle",
                                style = MonoSmall.copy(
                                    color = activeDiv.accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.7.sp,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "HQ ${uiState.hqHubCode} (EUROPE)  •  $${formatCompact(uiState.cash)}  •  DAY ${uiState.gameDay}",
                            style = MonoSmall.copy(color = InkSecondary, fontSize = 9.5.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    RadialArcGauge(
                        label = "XP",
                        valueText = "${(uiState.reputationProgress * 100).toInt()}%",
                        fraction = uiState.reputationProgress,
                        color = activeDiv.accent,
                        size = 56.dp,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // ACTIVE BUSINESS DIVISION SELECTOR (moved here from top header!)
            GameSectionStrip(
                title = "Active Business Division",
                accent = activeDiv.accent,
                trailing = "${activeDiv.shortLabel} ACTIVE",
            )

            Text(
                text = "Choose which division you are actively commanding. Cash treasury stays unified across Road, Sea, and Air.",
                style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DivisionCommandTile(
                    mode = TransportMode.ROAD,
                    icon = Icons.Rounded.LocalShipping,
                    label = "ROAD",
                    unitCount = uiState.fleet.count { it.mode == TransportMode.ROAD },
                    liveCount = uiState.fleet.count { it.mode == TransportMode.ROAD && (it.status == UnitStatus.EN_ROUTE || it.status == UnitStatus.DELAYED) },
                    active = activeDiv == TransportMode.ROAD,
                    accent = HighwayAmber,
                    testTagName = "profile_division_road",
                    onClick = { onSelectDivision(TransportMode.ROAD) },
                    modifier = Modifier.weight(1f),
                )
                DivisionCommandTile(
                    mode = TransportMode.SEA,
                    icon = Icons.Rounded.DirectionsBoat,
                    label = "SEA",
                    unitCount = uiState.fleet.count { it.mode == TransportMode.SEA },
                    liveCount = uiState.fleet.count { it.mode == TransportMode.SEA && (it.status == UnitStatus.EN_ROUTE || it.status == UnitStatus.DELAYED) },
                    active = activeDiv == TransportMode.SEA,
                    accent = MaritimeCyan,
                    testTagName = "profile_division_sea",
                    onClick = { onSelectDivision(TransportMode.SEA) },
                    modifier = Modifier.weight(1f),
                )
                DivisionCommandTile(
                    mode = TransportMode.AIR,
                    icon = Icons.Rounded.Flight,
                    label = "AIR",
                    unitCount = uiState.fleet.count { it.mode == TransportMode.AIR },
                    liveCount = uiState.fleet.count { it.mode == TransportMode.AIR && (it.status == UnitStatus.EN_ROUTE || it.status == UnitStatus.DELAYED) },
                    active = activeDiv == TransportMode.AIR,
                    accent = SignalEmerald,
                    testTagName = "profile_division_air",
                    onClick = { onSelectDivision(TransportMode.AIR) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(22.dp))

            // EMPIRE TELEMETRY STRIP (Open console layout, no cards)
            GameSectionStrip(
                title = "Empire Snapshot",
                accent = SignalEmerald,
                trailing = "LV ${uiState.reputationLevel}",
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                InlineEmpireStat("NET WORTH", "$${formatCompact(uiState.netWorth)}", SignalEmerald)
                InlineEmpireStat("FLEET", "${uiState.fleet.size}", InkWhite)
                InlineEmpireStat("HUBS", "${uiState.unlockedHubCodes.size}", MaritimeCyan)
                InlineEmpireStat("SLA", "${uiState.onTimeRatePct}%", HighwayAmber)
            }

            HorizontalDivider(color = HairlineBorder, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                InlineEmpireStat("DELIVERIES", "${uiState.totalDeliveries}", InkWhite)
                InlineEmpireStat("LIVE NOW", "${uiState.activeUnitsCount}", activeDiv.accent)
                InlineEmpireStat("PROFIT", "$${formatCompact(uiState.netOperatingProfit)}", if (uiState.netOperatingProfit >= 0) SignalEmerald else CriticalCoral)
                InlineEmpireStat("DEBT", "$${formatCompact(uiState.loanDebt)}", if (uiState.loanDebt > 0) CriticalCoral else InkMuted)
            }

            Spacer(Modifier.height(10.dp))

            // DIVISION PERFORMANCE LEDGER
            GameSectionStrip(
                title = "Division Operations",
                accent = activeDiv.accent,
                trailing = "UNIFIED CASH",
            )

            TransportMode.entries.forEach { mode ->
                val units = uiState.fleet.filter { it.mode == mode }
                val live = units.count { it.status == UnitStatus.EN_ROUTE || it.status == UnitStatus.DELAYED }
                val profit = units.sumOf { it.lifetimeProfit }
                val deliveries = units.sumOf { it.deliveriesCompleted }
                val isCurrent = activeDiv == mode

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isCurrent) mode.accent.copy(alpha = 0.08f) else Color.Transparent)
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectDivision(mode) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(mode.accent.copy(alpha = if (isCurrent) 0.25f else 0.12f))
                                .border(1.dp, mode.accent.copy(alpha = if (isCurrent) 0.9f else 0.35f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = when (mode) {
                                    TransportMode.ROAD -> Icons.Rounded.LocalShipping
                                    TransportMode.SEA -> Icons.Rounded.DirectionsBoat
                                    TransportMode.AIR -> Icons.Rounded.Flight
                                },
                                contentDescription = mode.shortLabel,
                                tint = mode.accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "${mode.shortLabel} DIVISION",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isCurrent) mode.accent else InkWhite,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                text = "${units.size} units  •  $live live  •  $deliveries runs",
                                style = MonoSmall.copy(color = InkSecondary, fontSize = 10.sp),
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$${formatCompact(profit)}",
                            style = MonoMedium.copy(
                                color = if (profit >= 0) SignalEmerald else CriticalCoral,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            ),
                        )
                        Text(
                            text = if (isCurrent) "COMMANDING" else "TAP TO SWITCH",
                            style = MonoSmall.copy(
                                color = if (isCurrent) mode.accent else InkMuted,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
                HorizontalDivider(color = HairlineBorder, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))
            }

            Spacer(Modifier.height(14.dp))

            // AUDIO & GPS SETTINGS
            GameSectionStrip(
                title = "Cockpit Audio",
                accent = MaritimeCyan,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggleSound)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("profile_sound_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (uiState.soundEnabled) MaritimeCyan.copy(alpha = 0.18f) else Color(0xFF141D2D))
                            .border(1.dp, if (uiState.soundEnabled) MaritimeCyan else HairlineBorder, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (uiState.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "Toggle engine audio",
                            tint = if (uiState.soundEnabled) MaritimeCyan else InkMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "LIVE ENGINE & GPS AUDIO",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = InkWhite,
                            letterSpacing = 0.7.sp,
                        )
                        Text(
                            text = "Synthesized diesel, marine & jet turbine sound",
                            style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.sp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (uiState.soundEnabled) SignalEmerald.copy(alpha = 0.22f) else Color(0xFF141D2D))
                        .border(1.dp, if (uiState.soundEnabled) SignalEmerald else HairlineBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = if (uiState.soundEnabled) "ON" else "OFF",
                        style = MonoSmall.copy(
                            color = if (uiState.soundEnabled) SignalEmerald else InkMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                        ),
                    )
                }
            }

            HorizontalDivider(color = HairlineBorder, thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onReplayGuide)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("profile_replay_guide"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "REPLAY LIVE BUTTON GUIDE",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = SignalEmerald,
                        letterSpacing = 0.7.sp,
                    )
                    Text(
                        text = "Walk through every control & button again",
                        style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.sp),
                    )
                }
                Text(
                    text = "START",
                    style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SignalEmerald)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        // Pinned tactile Return button at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.3f to ObsidianCanvas.copy(alpha = 0.94f),
                        1.0f to ObsidianCanvas,
                    ),
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            GameActionButton(
                text = "Return To ${activeDiv.shortLabel} Command",
                accent = activeDiv.accent,
                contentColor = InkDark,
                testTagName = "profile_return_button",
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun DivisionCommandTile(
    mode: TransportMode,
    icon: ImageVector,
    label: String,
    unitCount: Int,
    liveCount: Int,
    active: Boolean,
    accent: Color,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgTop by animateColorAsState(
        targetValue = if (active) lerp(accent, Color.White, 0.22f) else Color(0xFF1B2942),
        label = "div_top_${mode.name}",
    )
    val bgBottom by animateColorAsState(
        targetValue = if (active) lerp(accent, Color.Black, 0.16f) else Color(0xFF0E1728),
        label = "div_bot_${mode.name}",
    )
    val lip = if (active) lerp(accent, Color.Black, 0.48f) else Color(0xFF060A12)
    val shape = RoundedCornerShape(14.dp)
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTagName)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
    ) {
        // 3D base lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .padding(top = 5.dp)
                .clip(shape)
                .background(lip),
        )
        // Raised face
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(101.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                .border(
                    width = if (active) 1.5.dp else 1.dp,
                    color = if (active) Color.White.copy(alpha = 0.65f) else StrongBorder.copy(alpha = 0.6f),
                    shape = shape,
                )
                .padding(vertical = 11.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = icon,
                    contentDescription = "$label division",
                    tint = if (active) InkDark else accent,
                    modifier = Modifier
                        .size(28.dp)
                        .align(Alignment.Center),
                )
                if (active) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Active",
                        tint = InkDark,
                        modifier = Modifier
                            .size(14.dp)
                            .align(Alignment.TopEnd),
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp,
                    color = if (active) InkDark else InkWhite,
                    maxLines = 1,
                )
                Text(
                    text = "$unitCount units • $liveCount live",
                    style = MonoSmall.copy(
                        color = if (active) InkDark.copy(alpha = 0.85f) else InkSecondary,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun InlineEmpireStat(
    label: String,
    value: String,
    accent: Color,
) {
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = InkMuted,
                fontSize = 9.sp,
                letterSpacing = 0.8.sp,
            ),
            maxLines = 1,
        )
        Text(
            text = value,
            style = MonoLarge.copy(
                color = accent,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}
