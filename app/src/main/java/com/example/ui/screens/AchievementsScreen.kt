package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AchievementCategory
import com.example.game.AchievementReward
import com.example.game.AchievementsCatalog
import com.example.game.EndlessMissionStatus
import com.example.game.MeridianUiState
import com.example.game.MilestoneBadgeStatus
import com.example.game.formatCompact
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.RadialArcGauge
import com.example.ui.components.ShowroomAbyss
import com.example.ui.components.ShowroomElevated
import com.example.ui.components.ShowroomHairline
import com.example.ui.components.ShowroomHairlineStrong
import com.example.ui.components.ShowroomSurface
import com.example.ui.components.gameCockpitBackground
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
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

@Composable
fun AchievementsScreen(
    uiState: MeridianUiState,
    onClaimTier: (String) -> Unit,
    onClaimBadge: (String) -> Unit,
    onClaimAll: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    var selectedCategory by remember { mutableStateOf(AchievementCategory.ALL) }

    val activeDiv = uiState.activeDivision
    val endlessTracks = remember(uiState) { AchievementsCatalog.evaluateEndless(uiState) }
    val badges = remember(uiState) { AchievementsCatalog.evaluateBadges(uiState) }

    val totalClaimedTiers = remember(endlessTracks) { endlessTracks.sumOf { it.totalClaimedTiers } }
    val claimedBadgesCount = remember(badges) { badges.count { it.isClaimed } }
    val readyCount = remember(endlessTracks, badges) {
        endlessTracks.count { it.isReadyToClaim } + badges.count { it.isReadyToClaim }
    }

    val filteredTracks = remember(endlessTracks, selectedCategory) {
        val list = if (selectedCategory == AchievementCategory.ALL) endlessTracks
        else endlessTracks.filter { it.category == selectedCategory }
        list.sortedByDescending { it.isReadyToClaim }
    }
    val filteredBadges = remember(badges, selectedCategory) {
        val list = if (selectedCategory == AchievementCategory.ALL) badges
        else badges.filter { it.category == selectedCategory }
        list.sortedWith(compareByDescending<MilestoneBadgeStatus> { it.isReadyToClaim }.thenBy { it.isClaimed })
    }

    val badgeCompletionFraction = if (AchievementsCatalog.totalBadgeCount == 0) 0f
    else claimedBadgesCount.toFloat() / AchievementsCatalog.totalBadgeCount.toFloat()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .gameCockpitBackground(activeDiv.accent)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        // Luxury Career Distinction Header Banner
        item(key = "achievements_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFF1F2631),
                            0.65f to ShowroomSurface,
                            1.0f to ShowroomAbyss,
                        ),
                    )
                    .then(if (onBack != null) Modifier.statusBarsPadding() else Modifier)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (onBack != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("achievements_back_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xB3091224))
                                    .border(1.dp, ShowroomHairlineStrong, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to Company Profile",
                                    tint = InkWhite,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Text(
                            text = "CAREER ACHIEVEMENTS",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.6.sp,
                            color = InkWhite.copy(alpha = 0.92f),
                        )
                        Spacer(Modifier.size(48.dp))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(GoldHighlight.copy(alpha = 0.25f), HighwayAmber.copy(alpha = 0.12f)),
                                    ),
                                )
                                .border(1.2.dp, GoldHighlight.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Career Achievements",
                                tint = GoldHighlight,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "HONORS & MILESTONES",
                                style = MonoSmall.copy(
                                    color = GoldHighlight,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp,
                                    letterSpacing = 1.2.sp,
                                ),
                            )
                            Text(
                                text = uiState.companyName,
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = InkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Endless tiers & career badges • Balanced corporate grants",
                                style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.sp),
                            )
                        }
                    }

                    RadialArcGauge(
                        label = "BADGES",
                        valueText = "$claimedBadgesCount/${AchievementsCatalog.totalBadgeCount}",
                        fraction = badgeCompletionFraction,
                        color = GoldHighlight,
                        size = 58.dp,
                    )
                }

                // Executive Summary KPI Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ShowroomElevated)
                        .border(1.dp, ShowroomHairlineStrong, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AchievementKpi("TIERS CLEARED", "$totalClaimedTiers", SignalEmerald)
                    AchievementDivider()
                    AchievementKpi("BADGES", "$claimedBadgesCount/${AchievementsCatalog.totalBadgeCount}", GoldHighlight)
                    AchievementDivider()
                    AchievementKpi(
                        "READY",
                        "$readyCount",
                        if (readyCount > 0) SignalEmerald else InkMuted,
                    )
                    AchievementDivider()
                    AchievementKpi("REP LV", "${uiState.reputationLevel}", MaritimeCyan)
                }

                if (readyCount > 0) {
                    GameActionButton(
                        text = "Claim All Ready ($readyCount)",
                        sublabel = "COLLECT CASH, GOLD & REPUTATION XP",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = GoldHighlight,
                        contentColor = InkDark,
                        testTagName = "claim_all_achievements_button",
                        onClick = onClaimAll,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            HorizontalDivider(color = ShowroomHairline)
        }

        // Category Filter Pill Strip
        item(key = "achievements_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF070C15))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AchievementCategory.entries.forEach { cat ->
                    val selected = cat == selectedCategory
                    val chipBg by animateColorAsState(
                        targetValue = if (selected) activeDiv.accent.copy(alpha = 0.22f) else ShowroomElevated,
                        animationSpec = tween(180),
                        label = "ach_cat_bg_${cat.name}",
                    )
                    val chipBorder by animateColorAsState(
                        targetValue = if (selected) activeDiv.accent else ShowroomHairline,
                        animationSpec = tween(180),
                        label = "ach_cat_bd_${cat.name}",
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(100.dp))
                            .background(chipBg)
                            .border(1.dp, chipBorder, RoundedCornerShape(100.dp))
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("ach_filter_${cat.name.lowercase(Locale.US)}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = cat.label.uppercase(Locale.US),
                            style = MonoSmall.copy(
                                color = if (selected) InkWhite else InkSecondary,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 10.sp,
                                letterSpacing = 0.7.sp,
                            ),
                        )
                    }
                }
            }
            HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
        }

        // Section 1: Endless Progression Tracks
        item(key = "section_endless") {
            Spacer(Modifier.height(4.dp))
            GameSectionStrip(
                title = "Endless Career Missions (${filteredTracks.size})",
                accent = SignalEmerald,
                trailing = "CONTINUOUS TIERS",
            )
            Spacer(Modifier.height(6.dp))
        }

        items(filteredTracks, key = { it.trackId }) { mission ->
            EndlessMissionCard(
                mission = mission,
                onClaim = { onClaimTier(mission.trackId) },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }

        // Section 2: Career Distinction Badges
        item(key = "section_badges") {
            Spacer(Modifier.height(10.dp))
            GameSectionStrip(
                title = "Operations Distinctions (${filteredBadges.size})",
                accent = GoldHighlight,
                trailing = "ONE-TIME HONORS",
            )
            Spacer(Modifier.height(6.dp))
        }

        items(filteredBadges, key = { it.badgeId }) { badge ->
            MilestoneBadgeCard(
                badge = badge,
                onClaim = { onClaimBadge(badge.badgeId) },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun EndlessMissionCard(
    mission: EndlessMissionStatus,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progressAnim by animateFloatAsState(
        targetValue = mission.progress,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 240f),
        label = "endless_prog_${mission.trackId}",
    )
    val accent = if (mission.isReadyToClaim) GoldHighlight else mission.accent
    val borderColor = if (mission.isReadyToClaim) GoldHighlight.copy(alpha = 0.78f) else ShowroomHairlineStrong
    val cardBg = if (mission.isReadyToClaim) Color(0xFF1F2631) else ShowroomElevated

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(if (mission.isReadyToClaim) 1.4.dp else 1.dp, borderColor),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .border(1.dp, accent.copy(alpha = 0.48f), RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = iconForTrack(mission.trackId),
                            contentDescription = mission.title,
                            tint = accent,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = mission.title,
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = InkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "TIER ${mission.currentTier}",
                                style = MonoSmall.copy(
                                    color = InkDark,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accent)
                                    .padding(horizontal = 5.dp, vertical = 1.5.dp),
                            )
                        }
                        Text(
                            text = mission.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.5.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Progress bar & numeric meter
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val curText = AchievementsCatalog.formatMetricValue(
                        mission.currentValue.coerceAtMost(mission.targetValue),
                        mission.isCurrency,
                        mission.unitSuffix,
                    )
                    val tgtText = AchievementsCatalog.formatMetricValue(
                        mission.targetValue,
                        mission.isCurrency,
                        mission.unitSuffix,
                    )
                    Text(
                        text = "$curText / $tgtText",
                        style = MonoSmall.copy(
                            color = if (mission.isReadyToClaim) GoldHighlight else InkWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                        ),
                    )
                    Text(
                        text = "${(mission.progress * 100).toInt()}%",
                        style = MonoSmall.copy(
                            color = if (mission.isReadyToClaim) SignalEmerald else InkMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        ),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(ShowroomAbyss),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressAnim.coerceIn(0.02f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(accent.copy(alpha = 0.65f), accent),
                                ),
                            ),
                    )
                }
            }

            // Reward strip + Claim button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RewardChipRow(reward = mission.reward)

                if (mission.isReadyToClaim) {
                    GameActionButton(
                        text = "Claim",
                        accent = GoldHighlight,
                        contentColor = InkDark,
                        compact = true,
                        bevelDepth = 3.dp,
                        testTagName = "claim_track_${mission.trackId}",
                        onClick = onClaim,
                    )
                } else {
                    Text(
                        text = if (mission.totalClaimedTiers > 0) "${mission.totalClaimedTiers} CLEARED" else "IN PROGRESS",
                        style = MonoSmall.copy(
                            color = InkMuted,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneBadgeCard(
    badge: MilestoneBadgeStatus,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = when {
        badge.isClaimed -> SignalEmerald
        badge.isReadyToClaim -> GoldHighlight
        else -> badge.accent
    }
    val progressAnim by animateFloatAsState(
        targetValue = badge.progress,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 240f),
        label = "badge_prog_${badge.badgeId}",
    )

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = if (badge.isClaimed) Color(0xFF0A141E) else ShowroomElevated,
        border = BorderStroke(
            width = if (badge.isReadyToClaim) 1.4.dp else 1.dp,
            color = when {
                badge.isReadyToClaim -> GoldHighlight.copy(alpha = 0.78f)
                badge.isClaimed -> SignalEmerald.copy(alpha = 0.35f)
                else -> ShowroomHairline
            },
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = if (badge.isClaimed) 0.22f else 0.14f))
                            .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (badge.isClaimed) Icons.Rounded.Verified else Icons.Rounded.MilitaryTech,
                            contentDescription = badge.title,
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = badge.title,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = InkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = badge.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (badge.isClaimed) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SignalEmerald.copy(alpha = 0.14f))
                            .border(1.dp, SignalEmerald.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SignalEmerald, modifier = Modifier.size(13.dp))
                        Text(
                            text = "EARNED",
                            style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                        )
                    }
                }
            }

            if (!badge.isClaimed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(ShowroomAbyss),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressAnim.coerceIn(0.02f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(accent),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RewardChipRow(reward = badge.reward)

                if (badge.isReadyToClaim) {
                    GameActionButton(
                        text = "Claim",
                        accent = GoldHighlight,
                        contentColor = InkDark,
                        compact = true,
                        bevelDepth = 3.dp,
                        testTagName = "claim_badge_${badge.badgeId}",
                        onClick = onClaim,
                    )
                } else if (!badge.isClaimed) {
                    Text(
                        text = "${(badge.progress * 100).toInt()}% DONE",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardChipRow(reward: AchievementReward) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(SignalEmerald.copy(alpha = 0.14f))
                .border(0.75.dp, SignalEmerald.copy(alpha = 0.40f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
        ) {
            Text(
                text = "+$${formatCompact(reward.cash)}",
                style = MonoSmall.copy(color = SignalEmerald, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold),
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(GoldHighlight.copy(alpha = 0.14f))
                .border(0.75.dp, GoldHighlight.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
        ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(11.dp))
            Text(
                text = "+${reward.gold}G",
                style = MonoSmall.copy(color = GoldHighlight, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold),
            )
        }
        Text(
            text = "+${reward.xp} XP",
            style = MonoSmall.copy(color = MaritimeCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold),
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(MaritimeCyan.copy(alpha = 0.12f))
                .padding(horizontal = 5.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun AchievementKpi(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp, letterSpacing = 0.6.sp),
        )
        Text(
            text = value,
            style = MonoLarge.copy(color = color, fontSize = 15.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
        )
    }
}

@Composable
private fun AchievementDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(26.dp)
            .background(ShowroomHairline),
    )
}

private fun iconForTrack(trackId: String): ImageVector = when (trackId) {
    "track_deliveries" -> Icons.Rounded.Inventory2
    "track_sla" -> Icons.Rounded.Schedule
    "track_revenue" -> Icons.Rounded.Paid
    "track_fleet" -> Icons.Rounded.LocalShipping
    "track_hubs" -> Icons.Rounded.Hub
    "track_routes" -> Icons.Rounded.AltRoute
    "track_distance" -> Icons.Rounded.Route
    "track_tenders" -> Icons.Rounded.Gavel
    else -> Icons.Rounded.EmojiEvents
}
