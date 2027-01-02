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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.audio.AmbientScene
import com.example.audio.GameSfx
import com.example.audio.MeridianAudioManager
import com.example.audio.MusicTrack
import com.example.game.AchievementsCatalog
import com.example.game.CompanyLogoCatalog
import com.example.game.MeridianUiState
import com.example.game.MeridianViewModel
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.formatCompact
import com.example.media.MediaLibrary
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.RadialArcGauge
import com.example.ui.components.gameCockpitBackground
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldHighlight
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
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder

@Composable
fun CompanyProfileScreen(
    uiState: MeridianUiState,
    onSelectDivision: (TransportMode) -> Unit,
    onSelectCompanyLogo: (Int) -> Unit = {},
    onRenameCompany: (String) -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit = {},
    onToggleAmbient: () -> Unit = {},
    onToggleSfx: () -> Unit = {},
    onSelectMusicTrack: (MusicTrack) -> Unit = {},
    onReplayGuide: () -> Unit = {},
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    val activeDiv = uiState.activeDivision
    val scrollState = rememberScrollState()
    val currentLogo = CompanyLogoCatalog.forIndex(uiState.companyLogoIndex)
    var showRenameDialog by remember { mutableStateOf(false) }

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
                            .background(Color(0xFF141922))
                            .border(3.dp, currentLogo.accent, CircleShape)
                            .padding(3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        MeridianAsyncImage(
                            modelRes = currentLogo.drawableRes,
                            contentDescription = "${uiState.companyName} Emblem",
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            IconButton(
                                onClick = { showRenameDialog = true },
                                modifier = Modifier.testTag("profile_rename_company_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Rename company",
                                    tint = HighwayAmber,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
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

            // CORPORATE BRANDING: 10 LOGOS + GOLD-PRICED RENAME
            GameSectionStrip(
                title = "Company Emblem & Name",
                accent = HighwayAmber,
                trailing = currentLogo.name.uppercase(),
            )

            // Rename Company Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = uiState.companyName,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Corporate charter rename  •  You have ${uiState.gold} Gold",
                        style = MonoSmall.copy(color = InkSecondary, fontSize = 9.5.sp),
                    )
                }
                Surface(
                    onClick = { showRenameDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    color = HighwayAmber.copy(alpha = 0.16f),
                    border = BorderStroke(1.2.dp, HighwayAmber),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("profile_open_rename_dialog_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Gold cost",
                            tint = HighwayAmber,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "RENAME • ${MeridianViewModel.COMPANY_RENAME_GOLD_COST}G",
                            style = MonoSmall.copy(
                                color = HighwayAmber,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                            ),
                        )
                    }
                }
            }

            // 10 Realistic Company Logo Selector Grid (5 x 2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CompanyLogoCatalog.presets.chunked(5).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowPresets.forEach { preset ->
                            val selected = preset.index == uiState.companyLogoIndex
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) preset.accent.copy(alpha = 0.18f) else SlateSurface)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) preset.accent else HairlineBorder,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable { onSelectCompanyLogo(preset.index) }
                                    .padding(horizontal = 4.dp, vertical = 8.dp)
                                    .testTag("profile_logo_option_${preset.index}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF11151C))
                                            .border(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) preset.accent else StrongBorder.copy(alpha = 0.55f),
                                                shape = CircleShape,
                                            )
                                            .padding(2.dp),
                                    ) {
                                        MeridianAsyncImage(
                                            modelRes = preset.drawableRes,
                                            contentDescription = preset.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape),
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Equipped",
                                            tint = preset.accent,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(ObsidianCanvas),
                                        )
                                    }
                                }
                                Text(
                                    text = preset.name.substringBefore(" "),
                                    style = MonoSmall.copy(
                                        color = if (selected) InkWhite else InkSecondary,
                                        fontSize = 8.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // HONORS & ACHIEVEMENTS PORTAL CARD
            val totalTiersCleared = remember(uiState.claimedAchievementTiers) {
                uiState.claimedAchievementTiers.values.sum()
            }
            val claimedBadges = uiState.claimedAchievementBadges.size
            val readyHonors = uiState.claimableAchievementsCount
            Surface(
                onClick = onOpenAchievements,
                shape = RoundedCornerShape(16.dp),
                color = SlateSurface,
                border = BorderStroke(
                    width = if (readyHonors > 0) 1.4.dp else 1.dp,
                    color = if (readyHonors > 0) GoldHighlight.copy(alpha = 0.8f) else GoldHighlight.copy(alpha = 0.35f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 18.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("profile_open_achievements_button"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    GoldHighlight.copy(alpha = 0.14f),
                                    Color.Transparent,
                                ),
                            ),
                        )
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GoldHighlight.copy(alpha = 0.18f))
                            .border(1.dp, GoldHighlight.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Honours & Achievements",
                            tint = GoldHighlight,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Honours & Achievements",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = InkWhite,
                            maxLines = 1,
                        )
                        Text(
                            text = "$totalTiersCleared tiers cleared • $claimedBadges/${AchievementsCatalog.totalBadgeCount} badges",
                            style = MonoSmall.copy(color = InkSecondary, fontSize = 9.5.sp),
                            maxLines = 1,
                        )
                    }
                    if (readyHonors > 0) {
                        Text(
                            text = "$readyHonors READY",
                            style = MonoSmall.copy(
                                color = InkDark,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.5.sp,
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GoldHighlight)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open Achievements",
                        tint = GoldHighlight,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // ACTIVE BUSINESS DIVISION SELECTOR (moved here from top header!)
            GameSectionStrip(
                title = "Active Business Division",
                accent = activeDiv.accent,
                trailing = "${activeDiv.shortLabel} ACTIVE",
            )

            Text(
                text = "Select your active division. All depot, dispatch, hub, route, and finance views show only this division.",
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
                InlineEmpireStat("FLEET", "${uiState.divisionFleet.size}", InkWhite)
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
                InlineEmpireStat("DELIVERIES", "${uiState.divisionDeliveries}", InkWhite)
                InlineEmpireStat("LIVE NOW", "${uiState.divisionActiveCount}", activeDiv.accent)
                InlineEmpireStat("PROFIT", "$${formatCompact(uiState.divisionLifetimeProfit)}", if (uiState.divisionLifetimeProfit >= 0) SignalEmerald else CriticalCoral)
                InlineEmpireStat("DEBT", "$${formatCompact(uiState.loanDebt)}", if (uiState.loanDebt > 0) CriticalCoral else InkMuted)
            }

            Spacer(Modifier.height(10.dp))

            // ACTIVE DIVISION PERFORMANCE LEDGER
            GameSectionStrip(
                title = "Active Division",
                accent = activeDiv.accent,
                trailing = "${activeDiv.shortLabel} ONLY",
            )

            listOf(activeDiv).forEach { mode ->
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

            // AUDIO & MEDIA STUDIO
            var auditioningScene by remember { mutableStateOf<AmbientScene?>(null) }
            DisposableEffect(Unit) {
                onDispose {
                    if (auditioningScene != null) {
                        MeridianAudioManager.stopAmbient()
                    }
                }
            }

            GameSectionStrip(
                title = "Audio & Sound Studio",
                accent = MaritimeCyan,
                trailing = if (uiState.soundEnabled) "LIVE MIXER" else "MUTED",
            )

            // Channel Switcher Pills (Master, 4-Track Music, Ambient, Action/Reaction SFX)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AudioChannelChip(
                    label = "MASTER",
                    enabled = uiState.soundEnabled,
                    accent = SignalEmerald,
                    onClick = onToggleSound,
                    testTagName = "profile_sound_toggle",
                    modifier = Modifier.weight(1f),
                )
                AudioChannelChip(
                    label = "MUSIC",
                    enabled = uiState.soundEnabled && uiState.musicEnabled,
                    accent = HighwayAmber,
                    onClick = onToggleMusic,
                    testTagName = "profile_music_toggle",
                    modifier = Modifier.weight(1f),
                )
                AudioChannelChip(
                    label = "AMBIENT",
                    enabled = uiState.soundEnabled && uiState.ambientEnabled,
                    accent = MaritimeCyan,
                    onClick = onToggleAmbient,
                    testTagName = "profile_ambient_toggle",
                    modifier = Modifier.weight(1f),
                )
                AudioChannelChip(
                    label = "FX",
                    enabled = uiState.soundEnabled && uiState.sfxEnabled,
                    accent = MaritimeCyan,
                    onClick = onToggleSfx,
                    testTagName = "profile_sfx_toggle",
                    modifier = Modifier.weight(1f),
                )
            }

            // 4 Seamless Loopable Music Tracks
            Text(
                text = "LOOPABLE SOUNDTRACKS (${MusicTrack.entries.size} TRACKS)",
                style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                items(MusicTrack.entries, key = { it.name }) { track ->
                    val active = uiState.selectedMusicTrack == track && uiState.soundEnabled && uiState.musicEnabled
                    Surface(
                        onClick = { onSelectMusicTrack(track) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) track.accent.copy(alpha = 0.18f) else SlateSurface,
                        border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) track.accent else HairlineBorder),
                        modifier = Modifier
                            .width(166.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("music_track_${track.name.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (active) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = if (active) track.accent else InkSecondary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = if (active) "LOOPING" else "${track.bpm.toInt()} BPM",
                                    style = MonoSmall.copy(
                                        color = if (active) track.accent else InkMuted,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                )
                            }
                            Text(
                                text = track.title,
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = InkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = track.subtitle,
                                color = InkSecondary,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // 5 Vehicle & Environment Ambient Soundboard
            Text(
                text = "CABIN, ENGINE & WORLD SOUNDSCAPES (TAP TO PREVIEW)",
                style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
            )
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                items(AmbientScene.entries, key = { it.name }) { scene ->
                    val playing = auditioningScene == scene && uiState.soundEnabled && uiState.ambientEnabled
                    Surface(
                        onClick = {
                            if (playing) {
                                auditioningScene = null
                                MeridianAudioManager.stopAmbient()
                            } else {
                                auditioningScene = scene
                                MeridianAudioManager.startAmbientScene(scene, isMoving = true)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (playing) scene.accent.copy(alpha = 0.20f) else ElevatedCard,
                        border = BorderStroke(if (playing) 1.5.dp else 1.dp, if (playing) scene.accent else HairlineBorder),
                        modifier = Modifier
                            .width(156.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("ambient_scene_${scene.name.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (playing) "PLAYING" else "LISTEN",
                                    style = MonoSmall.copy(
                                        color = if (playing) scene.accent else InkMuted,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                )
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = scene.label,
                                    tint = if (playing) scene.accent else InkWhite,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = scene.label,
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = InkWhite,
                                maxLines = 1,
                            )
                            Text(
                                text = scene.detail,
                                color = InkSecondary,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Action & Reaction Sound Effects Preview Strip
            Text(
                text = "ACTION & REACTION EFFECTS (${GameSfx.entries.size} SOUNDPOOL FX)",
                style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
            )
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(GameSfx.entries, key = { it.name }) { sfx ->
                    val fxColor = if (sfx.isReaction) HighwayAmber else MaritimeCyan
                    Surface(
                        onClick = { MeridianAudioManager.playSfx(sfx) },
                        shape = RoundedCornerShape(10.dp),
                        color = SlateSurface,
                        border = BorderStroke(1.dp, fxColor.copy(alpha = 0.45f)),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        ) {
                            Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = fxColor, modifier = Modifier.size(13.dp))
                            Text(
                                text = sfx.label,
                                style = MonoSmall.copy(color = InkWhite, fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // MODULAR MEDIA LIBRARY VAULT
            val mediaSummary = remember { MediaLibrary.inventorySummary() }
            GameSectionStrip(
                title = "Media Asset Library",
                accent = HighwayAmber,
                trailing = "${mediaSummary.totalCount} ASSETS",
            )
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "media_trucks") {
                    MediaModuleTile(
                        title = "Trucks & Fleet",
                        countLabel = "${mediaSummary.trucksCount} STUDIOS",
                        subtitle = "Volvo, Actros, Scania, MAN",
                        imageRes = R.drawable.truck_volvo_fh16_studio_1798678369868,
                        accent = HighwayAmber,
                    )
                }
                item(key = "media_trailers") {
                    MediaModuleTile(
                        title = "Semi-Trailers",
                        countLabel = "${mediaSummary.trailersCount} RIGS",
                        subtitle = "Reefer, Lowboy, Tanker, Double",
                        imageRes = R.drawable.img_trailers_logistics_bay_1798679022697,
                        accent = MaritimeCyan,
                    )
                }
                item(key = "media_parts") {
                    MediaModuleTile(
                        title = "Powertrain & Parts",
                        countLabel = "${mediaSummary.partsCount} MODULES",
                        subtitle = "Engines, Axles, Cabs, Tanks, Tires",
                        imageRes = R.drawable.img_parts_powertrain_studio_1798679022006,
                        accent = MaritimeCyan,
                    )
                }
                item(key = "media_drivers") {
                    MediaModuleTile(
                        title = "Drivers & Crew",
                        countLabel = "${mediaSummary.driversCount} PROFILES",
                        subtitle = "Licensed Euro/Sea/Air Crews",
                        imageRes = R.drawable.img_driver_crew_portrait_1798679020914,
                        accent = SignalEmerald,
                    )
                }
                item(key = "media_world") {
                    MediaModuleTile(
                        title = "Terminals & World",
                        countLabel = "${mediaSummary.worldScenesCount} SCENES",
                        subtitle = "Ports, Hubs & Motorway Corridors",
                        imageRes = R.drawable.img_terminal_hub_1798665311660,
                        accent = Color(0xFF90CAF9),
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

        if (showRenameDialog) {
            RenameCompanyDialog(
                currentName = uiState.companyName,
                currentGold = uiState.gold,
                goldCost = MeridianViewModel.COMPANY_RENAME_GOLD_COST,
                onConfirm = { newName ->
                    onRenameCompany(newName)
                    showRenameDialog = false
                },
                onDismiss = { showRenameDialog = false },
            )
        }
    }
}

@Composable
private fun RenameCompanyDialog(
    currentName: String,
    currentGold: Int,
    goldCost: Int,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var draftName by remember(currentName) { mutableStateOf(currentName) }
    val trimmed = draftName.trim()
    val hasEnoughGold = currentGold >= goldCost
    val validLength = trimmed.length >= 2
    val isChanged = trimmed != currentName
    val canSubmit = hasEnoughGold && validLength && isChanged

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SlateSurface,
            border = BorderStroke(1.2.dp, HighwayAmber.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "RENAME COMPANY",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.8.sp,
                        color = InkWhite,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(HighwayAmber.copy(alpha = 0.16f))
                            .border(1.dp, HighwayAmber.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Gold cost",
                            tint = HighwayAmber,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "$goldCost GOLD",
                            style = MonoSmall.copy(
                                color = HighwayAmber,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                            ),
                        )
                    }
                }

                Text(
                    text = "Update your company name across the map, fleet registry, and leaderboard. Current balance: $currentGold Gold.",
                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.5.sp),
                )

                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 28) draftName = it },
                    label = { Text("New Company Name", style = MonoSmall.copy(color = InkSecondary)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighwayAmber,
                        unfocusedBorderColor = StrongBorder,
                        focusedTextColor = InkWhite,
                        unfocusedTextColor = InkWhite,
                        cursorColor = HighwayAmber,
                        focusedContainerColor = ObsidianCanvas,
                        unfocusedContainerColor = ObsidianCanvas,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_company_input"),
                )

                val statusText: String
                val statusColor: Color
                when {
                    !hasEnoughGold -> {
                        statusText = "You need $goldCost Gold to rename your company."
                        statusColor = CriticalCoral
                    }
                    !validLength -> {
                        statusText = "Enter at least 2 characters."
                        statusColor = CriticalCoral
                    }
                    !isChanged -> {
                        statusText = "Enter a different name from your current company name."
                        statusColor = InkSecondary
                    }
                    else -> {
                        statusText = "Ready to rename to $trimmed for $goldCost Gold."
                        statusColor = SignalEmerald
                    }
                }
                Text(
                    text = statusText,
                    style = MonoSmall.copy(color = statusColor, fontSize = 10.sp),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("cancel_rename_company_button"),
                    ) {
                        Text(
                            text = "Cancel",
                            style = MonoSmall.copy(color = InkSecondary, fontWeight = FontWeight.Bold),
                        )
                    }
                    Button(
                        onClick = { onConfirm(trimmed) },
                        enabled = canSubmit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HighwayAmber,
                            contentColor = InkDark,
                            disabledContainerColor = HairlineBorder,
                            disabledContentColor = InkMuted,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("confirm_rename_company_button"),
                    ) {
                        Text(
                            text = "Rename (-${goldCost}G)",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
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
    val lip = if (active) lerp(accent, Color.Black, 0.48f) else Color(0xFF11151C)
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

@Composable
private fun AudioChannelChip(
    label: String,
    enabled: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (enabled) accent.copy(alpha = 0.18f) else SlateSurface,
        border = BorderStroke(1.2.dp, if (enabled) accent else HairlineBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTagName),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MonoSmall.copy(
                    color = if (enabled) InkWhite else InkMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                ),
                maxLines = 1,
            )
            Text(
                text = if (enabled) "ON" else "OFF",
                style = MonoSmall.copy(
                    color = if (enabled) accent else InkMuted,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
private fun MediaModuleTile(
    title: String,
    countLabel: String,
    subtitle: String,
    imageRes: Int,
    accent: Color,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SlateSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier.width(170.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
            ) {
                MeridianAsyncImage(
                    modelRes = imageRes,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                1.0f to ObsidianCanvas.copy(alpha = 0.85f),
                            ),
                        ),
                )
                Text(
                    text = countLabel,
                    style = MonoSmall.copy(
                        color = InkDark,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(accent)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = InkWhite,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    color = InkSecondary,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

