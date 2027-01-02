package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.DriverPermit
import com.example.game.DriverProfile
import com.example.game.DriverSkillType
import com.example.game.DriverSystem
import com.example.game.FleetUnit
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.formatCompact
import com.example.media.MediaLibrary
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

/**
 * Interactive Driver Owned Card modal — opens whenever a player taps any owned driver
 * in Fleet Unit Details, GPS Live Inspector, Terminal Crew bay, or Crew & Academy.
 */
@Composable
fun DriverProfileCardDialog(
    driver: DriverProfile,
    uiState: MeridianUiState,
    onTrainSkill: (String, DriverSkillType) -> Unit,
    onObtainPermit: (String, DriverPermit) -> Unit,
    onRunSimulatorCamp: (String) -> Unit,
    onAssignToUnit: (String, String?) -> Unit,
    onRestDriver: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val assignedUnit = remember(driver.assignedUnitId, uiState.fleet) {
        driver.assignedUnitId?.let { id -> uiState.fleet.firstOrNull { it.id == id } }
    }
    val driverMedia = remember(driver.name, assignedUnit?.mode) {
        MediaLibrary.Drivers.resolve(driver.name, assignedUnit?.mode ?: TransportMode.ROAD)
    }
    val primaryAccent = driver.traits.firstOrNull()?.accent ?: driverMedia.uniformAccent
    val fatigueColor = when {
        driver.fatiguePct >= 75.0 -> CriticalCoral
        driver.fatiguePct >= 45.0 -> HighwayAmber
        else -> SignalEmerald
    }
    val unitLockedInTransit = assignedUnit != null &&
        (assignedUnit.status == UnitStatus.EN_ROUTE || assignedUnit.status == UnitStatus.DELAYED)

    var showAssignPicker by remember { mutableStateOf(false) }

    AnimatedSheetOverlay(
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 670.dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF1B212C),
                        0.32f to Color(0xFF161B23),
                        1.0f to Color(0xFF11151C),
                    ),
                )
                .border(
                    width = 1.4.dp,
                    color = primaryAccent.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
                .testTag("driver_profile_card_modal"),
        ) {
            // Grab handle + top metallic accent stripe
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(primaryAccent.copy(alpha = 0.55f)),
                )
            }

            // Header identity band
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    MeridianAsyncImage(
                        modelRes = driverMedia.portraitRes,
                        contentDescription = driver.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(2.2.dp, primaryAccent, CircleShape),
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF11151C))
                            .border(1.dp, primaryAccent, RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = driver.nationalityCode,
                            style = MonoSmall.copy(color = primaryAccent, fontWeight = FontWeight.ExtraBold, fontSize = 8.sp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = driver.name,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = InkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(HighwayAmber.copy(alpha = 0.16f))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = HighwayAmber, modifier = Modifier.size(11.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", driver.rating),
                                style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp),
                            )
                        }
                    }

                    Text(
                        text = "LV ${driver.level} • ${driver.yearsExperience} YRS EXP • $${formatCompact(driver.effectiveDailySalary)}/DAY",
                        style = MonoSmall.copy(color = InkSecondary, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                    )

                    // XP bar
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF12161D)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(driver.levelProgress.coerceIn(0.05f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(primaryAccent),
                            )
                        }
                        Text(
                            text = "${driver.xp} XP",
                            style = MonoSmall.copy(color = primaryAccent, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("driver_card_close"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1F2631))
                            .border(1.dp, HairlineBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close driver card", tint = InkWhite, modifier = Modifier.size(18.dp))
                    }
                }
            }

            HorizontalDivider(color = HairlineBorder)

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Career Stats + Rig Assignment Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF151A22))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    DriverMiniMetric("TRIPS", "${driver.tripsCompleted}", SignalEmerald)
                    DriverMiniMetric("DISTANCE", "${formatCompact(driver.kmDriven)} km", MaritimeCyan)
                    DriverMiniMetric("FATIGUE", "${driver.fatiguePct.toInt()}%", fatigueColor)
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "ASSIGNED RIG",
                            style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp),
                        )
                        Text(
                            text = assignedUnit?.callsign ?: "BENCH RESERVE",
                            style = MonoSmall.copy(
                                color = if (assignedUnit != null) assignedUnit.mode.accent else HighwayAmber,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.5.sp,
                            ),
                        )
                    }
                }

                // Quick Actions: Swap Rig + Send to Rest
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GameSteelButton(
                        text = if (showAssignPicker) "Hide Rig Picker" else if (assignedUnit != null) "Swap / Bench" else "Assign Rig",
                        icon = Icons.Rounded.SwapHoriz,
                        accent = MaritimeCyan,
                        enabled = !unitLockedInTransit,
                        testTagName = "driver_assign_toggle",
                        onClick = { showAssignPicker = !showAssignPicker },
                        modifier = Modifier.weight(1f),
                    )
                    GameSteelButton(
                        text = if (driver.fatiguePct <= 10.0) "Rested (${driver.fatiguePct.toInt()}%)" else "Send to Rest",
                        icon = Icons.Rounded.Hotel,
                        accent = fatigueColor,
                        enabled = driver.fatiguePct > 10.0 && assignedUnit?.status != UnitStatus.RESTING,
                        testTagName = "driver_rest_btn",
                        onClick = { onRestDriver(driver.id) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (unitLockedInTransit) {
                    Text(
                        text = "Reassignment locked while ${assignedUnit?.callsign} is in transit.",
                        style = MonoSmall.copy(color = HighwayAmber, fontSize = 8.5.sp),
                    )
                }

                // Inline Rig Assignment / Swap Picker
                AnimatedVisibility(visible = showAssignPicker) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF141922))
                            .border(1.dp, MaritimeCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "SELECT VEHICLE ASSIGNMENT",
                            style = MonoSmall.copy(color = MaritimeCyan, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, letterSpacing = 0.7.sp),
                        )
                        if (driver.assignedUnitId != null) {
                            RigAssignOptionRow(
                                title = "Move to Crew Reserve Bench",
                                subtitle = "Recover fatigue quickly while off duty",
                                isSelected = false,
                                accent = HighwayAmber,
                                enabled = !unitLockedInTransit,
                                onClick = {
                                    onAssignToUnit(driver.id, null)
                                    showAssignPicker = false
                                },
                            )
                        }
                        uiState.fleet.forEach { u ->
                            val isCurrent = u.id == driver.assignedUnitId
                            val busy = u.status == UnitStatus.EN_ROUTE || u.status == UnitStatus.DELAYED
                            RigAssignOptionRow(
                                title = "${u.callsign} • ${u.modelName}",
                                subtitle = if (isCurrent) {
                                    "Currently assigned here"
                                } else if (busy) {
                                    "In transit (${u.assignment?.originCode}→${u.assignment?.destCode})"
                                } else {
                                    "At ${u.currentHubCode} • Current crew: ${u.driverName}"
                                },
                                isSelected = isCurrent,
                                accent = u.mode.accent,
                                enabled = !isCurrent && !busy,
                                onClick = {
                                    onAssignToUnit(driver.id, u.id)
                                    showAssignPicker = false
                                },
                            )
                        }
                    }
                }

                // Active Personality Traits (Affecting Real Physics & Payouts)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "TRAITS & LIVE PERFORMANCE EFFECTS",
                            style = MonoSmall.copy(color = InkMuted, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, letterSpacing = 0.8.sp),
                        )
                        Text(
                            text = "SIMULATOR ACTIVE",
                            style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 8.sp),
                        )
                    }
                    driver.traits.forEach { trait ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(trait.accent.copy(alpha = 0.10f))
                                .border(1.dp, trait.accent.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(trait.accent)
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = trait.badge,
                                    style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = trait.title,
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = InkWhite,
                                )
                                Text(
                                    text = trait.impactSummary,
                                    style = MonoSmall.copy(color = trait.accent, fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                                )
                            }
                        }
                    }
                }

                // 4 Upgradeable Skills (Lv 1..5)
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(
                        text = "DRIVER SKILLS (TAP UPGRADE TO TRAIN)",
                        style = MonoSmall.copy(color = InkMuted, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, letterSpacing = 0.8.sp),
                    )
                    DriverSkillType.entries.forEach { skill ->
                        val lv = driver.skillLevel(skill)
                        val isMax = lv >= DriverSystem.MAX_SKILL_LEVEL
                        val cost = DriverSystem.trainingCost(lv)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF181D25))
                                .border(1.dp, skill.accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "${skill.title} (Lv $lv/${DriverSystem.MAX_SKILL_LEVEL})",
                                        fontFamily = SpaceGroteskFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = InkWhite,
                                    )
                                }
                                Text(
                                    text = skill.perLevelEffect,
                                    style = MonoSmall.copy(color = InkSecondary, fontSize = 8.5.sp),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (step in 1..DriverSystem.MAX_SKILL_LEVEL) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (step <= lv) skill.accent else Color(0xFF252D3A),
                                                ),
                                        )
                                    }
                                }
                            }
                            if (isMax) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(SignalEmerald.copy(alpha = 0.16f))
                                        .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
                                        .padding(horizontal = 9.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = "MAXED",
                                        style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp),
                                    )
                                }
                            } else {
                                val canAfford = uiState.cash >= cost
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (canAfford) skill.accent else Color(0xFF252D3A),
                                        )
                                        .clickable(enabled = canAfford) {
                                            onTrainSkill(driver.id, skill)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                        .testTag("train_${skill.name}_${driver.id}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "+LV $${formatCompact(cost)}",
                                        style = MonoSmall.copy(
                                            color = if (canAfford) InkDark else InkMuted,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.5.sp,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                // Driver Endorsements & Permits
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "COMMERCIAL PERMITS & ENDORSEMENTS",
                            style = MonoSmall.copy(color = InkMuted, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, letterSpacing = 0.8.sp),
                        )
                        Text(
                            text = "${driver.permits.size}/${DriverPermit.entries.size} HELD",
                            style = MonoSmall.copy(color = MaritimeCyan, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                        )
                    }
                    DriverPermit.entries.forEach { permit ->
                        val held = permit in driver.permits
                        val canBuy = !held && uiState.cash >= permit.examFee
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (held) permit.accent.copy(alpha = 0.14f) else Color(0xFF181D25),
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (held) permit.accent.copy(alpha = 0.65f) else HairlineBorder,
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (held) Icons.Rounded.Verified else Icons.Rounded.Badge,
                                contentDescription = null,
                                tint = if (held) permit.accent else if (canBuy) InkWhite else InkMuted,
                                modifier = Modifier.size(18.dp),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${permit.code} • ${permit.title}",
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = InkWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = permit.benefitSummary,
                                    style = MonoSmall.copy(
                                        color = if (held) permit.accent else InkSecondary,
                                        fontSize = 8.2.sp,
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (held) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(SignalEmerald.copy(alpha = 0.16f))
                                        .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = "ACTIVE",
                                        style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (canBuy) permit.accent else Color(0xFF252D3A))
                                        .clickable(enabled = canBuy) {
                                            onObtainPermit(driver.id, permit)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                        .testTag("permit_${permit.code}_${driver.id}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "$${formatCompact(permit.examFee)}",
                                        style = MonoSmall.copy(
                                            color = if (canBuy) InkDark else InkMuted,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.5.sp,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                // Simulator Development Camp
                GameActionButton(
                    text = "Intensive Simulator Camp",
                    sublabel = "+160 XP & Full HOS Rest • $${formatCompact(DriverSystem.SIMULATOR_CAMP_COST)}",
                    icon = Icons.Rounded.School,
                    accent = primaryAccent,
                    enabled = uiState.cash >= DriverSystem.SIMULATOR_CAMP_COST,
                    testTagName = "driver_simulator_camp_btn",
                    onClick = { onRunSimulatorCamp(driver.id) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun DriverMiniMetric(
    label: String,
    value: String,
    color: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp),
        )
        Text(
            text = value,
            style = MonoMedium.copy(color = color, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp),
        )
    }
}

@Composable
private fun RigAssignOptionRow(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) accent.copy(alpha = 0.14f) else Color(0xFF0E1A2F))
            .border(1.dp, if (isSelected) accent else HairlineBorder, RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.LocalShipping,
            contentDescription = null,
            tint = if (enabled || isSelected) accent else InkMuted,
            modifier = Modifier.size(16.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (enabled || isSelected) InkWhite else InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MonoSmall.copy(color = InkSecondary, fontSize = 8.3.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
