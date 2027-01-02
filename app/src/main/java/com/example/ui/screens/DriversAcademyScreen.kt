package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.R
import com.example.game.DriverCandidate
import com.example.game.DriverPermit
import com.example.game.DriverProfile
import com.example.game.DriverSkillType
import com.example.game.DriverSystem
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.formatCompact
import com.example.media.MediaLibrary
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.RadialArcGauge
import com.example.ui.components.ShowroomAbyss
import com.example.ui.components.ShowroomHairline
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
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

private enum class AcademyTab(val label: String) {
    OWNED("OWNED CREW"),
    HIRE("RECRUIT"),
    TRAINING("TRAINING"),
}

private enum class DriverPickerFilter(val label: String) {
    NEEDS_UPGRADE("NEEDS UPGRADE"),
    BENCH("BENCH"),
    ACTIVE("ACTIVE"),
    ALL("ALL"),
}

private fun DriverProfile.needsTrainingOrPermit(): Boolean {
    val hasMissingPermit = permits.size < DriverPermit.entries.size
    val hasUpgradeableSkill = DriverSkillType.entries.any { skillLevel(it) < DriverSystem.MAX_SKILL_LEVEL }
    return hasMissingPermit || hasUpgradeableSkill
}

/**
 * Crew HQ, Recruiting Agency & Driver Development Academy.
 */
@Composable
fun DriversAcademyScreen(
    uiState: MeridianUiState,
    onInspectDriver: (String) -> Unit,
    onHireDriver: (String, String?) -> Unit,
    onRefreshHirePool: () -> Unit,
    onTrainSkill: (String, DriverSkillType) -> Unit,
    onObtainPermit: (String, DriverPermit) -> Unit,
    onRunSimulatorCamp: (String) -> Unit,
    onBack: () -> Unit,
) {
    val accent = MaritimeCyan
    var selectedTab by remember { mutableStateOf(AcademyTab.OWNED) }
    var selectedTrainingDriverId by remember {
        mutableStateOf(
            uiState.drivers.firstOrNull { it.needsTrainingOrPermit() }?.id
                ?: uiState.drivers.firstOrNull()?.id,
        )
    }
    var showDriverPicker by remember { mutableStateOf(false) }
    var pickerFilter by remember { mutableStateOf(DriverPickerFilter.NEEDS_UPGRADE) }
    var pickerSearch by remember { mutableStateOf("") }
    var candidateToHire by remember { mutableStateOf<DriverCandidate?>(null) }
    var hireAssignUnitId by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = selectedTab != AcademyTab.OWNED) {
        selectedTab = AcademyTab.OWNED
    }

    val activeDrivers = remember(uiState.drivers) { uiState.drivers.filter { it.assignedUnitId != null } }
    val benchDrivers = remember(uiState.drivers) { uiState.drivers.filter { it.assignedUnitId == null } }
    val avgRating = remember(uiState.drivers) {
        if (uiState.drivers.isEmpty()) 4.0 else uiState.drivers.map { it.rating }.average()
    }
    val totalDailyPayroll = remember(uiState.drivers) {
        uiState.drivers.sumOf { it.effectiveDailySalary }
    }
    val trainingDriver = uiState.drivers.firstOrNull { it.id == selectedTrainingDriverId }
        ?: uiState.drivers.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .gameCockpitBackground(accent),
    ) {
        HqSubHeader(
            title = "Crew & Academy",
            subtitle = "${uiState.drivers.size} DRIVERS • $${formatCompact(totalDailyPayroll)}/DAY PAYROLL",
            accent = accent,
            onBack = onBack,
            trailingBadge = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "${activeDrivers.size} ACTIVE • ${benchDrivers.size} BENCH",
                        style = MonoSmall.copy(color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                    )
                }
            },
        )

        GameHeroSceneBanner(
            imageRes = R.drawable.img_driver_crew_portrait_1798679020914,
            eyebrow = "MERIDIAN DRIVER ACADEMY",
            title = "Crew, Permits & Traits",
            subtitle = "AVG RATING ${String.format(Locale.US, "%.1f", avgRating)}★ • TRAITS GOVERN LIVE SPEED, FUEL, HOS & DOT",
            accent = accent,
            height = 116.dp,
            trailing = {
                RadialArcGauge(
                    label = "RATING",
                    valueText = String.format(Locale.US, "%.1f★", avgRating),
                    fraction = ((avgRating - 3.0) / 2.0).toFloat().coerceIn(0.2f, 1f),
                    color = HighwayAmber,
                    size = 56.dp,
                )
            },
        )

        GameSegmentBar(
            labels = AcademyTab.entries.map { it.label },
            selectedIndex = selectedTab.ordinal,
            accent = accent,
            onSelect = { selectedTab = AcademyTab.entries[it] },
        )

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = directionalSlideTransform(orderOf = { it.ordinal }, durationMs = 200),
            label = "academy_tabs",
            modifier = Modifier.weight(1f),
        ) { tab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                when (tab) {
                    AcademyTab.OWNED -> {
                        // Compact 4-column Crew Readiness telemetry strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF12161D))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            MiniHqMetric("TOTAL CREW", "${uiState.drivers.size}", accent, Modifier.weight(1f))
                            MiniHqMetric("ON RIGS", "${activeDrivers.size}", SignalEmerald, Modifier.weight(1f))
                            MiniHqMetric("STANDBY", "${benchDrivers.size}", HighwayAmber, Modifier.weight(1f))
                            MiniHqMetric("PAYROLL", "$${formatCompact(totalDailyPayroll)}/d", MaritimeCyan, Modifier.weight(1f))
                        }
                        HorizontalDivider(color = ShowroomHairline)

                        GameSectionStrip(
                            title = "Assigned Fleet Crew",
                            accent = SignalEmerald,
                            trailing = "${activeDrivers.size} ON RIGS",
                        )
                        if (activeDrivers.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.Person,
                                title = "No Assigned Drivers",
                                body = "Hire a driver from Recruit or assign a standby driver to one of your vehicles.",
                                accent = accent,
                            )
                        } else {
                            activeDrivers.forEachIndexed { idx, drv ->
                                val unit = uiState.fleet.firstOrNull { it.id == drv.assignedUnitId }
                                OwnedDriverRosterRow(
                                    driver = drv,
                                    unitCallsign = unit?.callsign ?: "UNASSIGNED",
                                    unitModel = unit?.modelName ?: "",
                                    unitMode = unit?.mode ?: TransportMode.ROAD,
                                    oddRow = idx % 2 == 1,
                                    onClick = { onInspectDriver(drv.id) },
                                )
                                HorizontalDivider(color = ShowroomHairline)
                            }
                        }

                        GameSectionStrip(
                            title = "Reserve Bench Crew",
                            accent = HighwayAmber,
                            trailing = "${benchDrivers.size} STANDBY",
                        )
                        if (benchDrivers.isEmpty()) {
                            GameTelemetryBand(background = Color(0xFF151A22)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = "No Standby Drivers on Bench",
                                            fontFamily = SpaceGroteskFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = InkWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "Recruit relief drivers for crew rotation & special permits",
                                            style = MonoSmall.copy(color = InkSecondary, fontSize = 8.5.sp),
                                            maxLines = 2,
                                        )
                                    }
                                    GameActionButton(
                                        text = "Recruit",
                                        icon = Icons.Rounded.PersonAdd,
                                        accent = accent,
                                        compact = true,
                                        testTagName = "bench_go_recruit_btn",
                                        onClick = { selectedTab = AcademyTab.HIRE },
                                    )
                                }
                            }
                        } else {
                            benchDrivers.forEachIndexed { idx, drv ->
                                OwnedDriverRosterRow(
                                    driver = drv,
                                    unitCallsign = "BENCH RESERVE",
                                    unitModel = "Tap to assign rig",
                                    unitMode = TransportMode.ROAD,
                                    oddRow = idx % 2 == 1,
                                    onClick = { onInspectDriver(drv.id) },
                                )
                                HorizontalDivider(color = ShowroomHairline)
                            }
                        }
                    }

                    AcademyTab.HIRE -> {
                        GameTelemetryBand(background = Color(0xFF141922)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "Verified Freight Recruiting Desk",
                                        fontFamily = SpaceGroteskFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = InkWhite,
                                    )
                                    Text(
                                        text = "Sign drivers with proven traits & permits to boost fleet telemetry",
                                        style = MonoSmall.copy(color = InkSecondary, fontSize = 8.5.sp),
                                    )
                                }
                                GameActionButton(
                                    text = "Refresh",
                                    sublabel = "$${formatCompact(DriverSystem.AGENCY_REFRESH_COST)}",
                                    icon = Icons.Rounded.Refresh,
                                    accent = MaritimeCyan,
                                    compact = true,
                                    enabled = uiState.cash >= DriverSystem.AGENCY_REFRESH_COST,
                                    testTagName = "refresh_hire_pool_btn",
                                    onClick = onRefreshHirePool,
                                )
                            }
                        }

                        GameSectionStrip(
                            title = "Available Agency Candidates",
                            accent = accent,
                            trailing = "${uiState.hirePool.size} APPLICANTS",
                        )

                        uiState.hirePool.forEachIndexed { idx, cand ->
                            val driverMedia = MediaLibrary.Drivers.resolve(cand.name, TransportMode.ROAD)
                            val tierColor = when (cand.tierLabel) {
                                "ELITE" -> HighwayAmber
                                "PRO" -> MaritimeCyan
                                else -> SignalEmerald
                            }
                            val canAfford = uiState.cash >= cand.hireCost
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (idx % 2 == 1) Color(0xFF141922) else Color(0xFF181D25))
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("candidate_card_${cand.id}"),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    MeridianAsyncImage(
                                        modelRes = driverMedia.portraitRes,
                                        contentDescription = cand.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .border(1.8.dp, tierColor, CircleShape),
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "${cand.name} [${cand.nationalityCode}]",
                                                fontFamily = SpaceGroteskFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = InkWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            Text(
                                                text = cand.tierLabel,
                                                style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.ExtraBold, fontSize = 8.sp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(tierColor)
                                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                        Text(
                                            text = "Age ${cand.age} • ${cand.yearsExperience} yrs exp • Wage $${formatCompact(cand.dailySalary)}/day",
                                            style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                                        )
                                    }
                                }

                                cand.traits.forEach { t ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(t.accent.copy(alpha = 0.10f))
                                            .border(0.8.dp, t.accent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = t.badge,
                                            style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.ExtraBold, fontSize = 8.sp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(t.accent)
                                                .padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                        Text(
                                            text = "${t.title}: ${t.impactSummary}",
                                            style = MonoSmall.copy(color = t.accent, fontSize = 8.5.sp, fontWeight = FontWeight.SemiBold),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "SKILLS ECO ${cand.ecoDrivingLv} • HOS ${cand.enduranceLv} • SAF ${cand.safetyCareLv} • PACE ${cand.logisticsPaceLv}",
                                        style = MonoSmall.copy(color = InkSecondary, fontSize = 8.2.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = cand.permits.joinToString("+") { it.code },
                                        style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(SignalEmerald.copy(alpha = 0.14f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }

                                GameActionButton(
                                    text = "Sign Driver",
                                    sublabel = "Signing Fee $${formatCompact(cand.hireCost)}",
                                    icon = Icons.Rounded.PersonAdd,
                                    accent = tierColor,
                                    enabled = canAfford,
                                    testTagName = "hire_candidate_${cand.id}",
                                    onClick = {
                                        hireAssignUnitId = null
                                        candidateToHire = cand
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            HorizontalDivider(color = ShowroomHairline)
                        }
                    }

                    AcademyTab.TRAINING -> {
                        if (trainingDriver == null) {
                            HqEmptyState(
                                icon = Icons.Rounded.School,
                                title = "No Crew Enrolled",
                                body = "Acquire a vehicle or recruit a driver to enroll them in skills & permit courses.",
                                accent = accent,
                            )
                        } else {
                            // Smart Focused Active Driver Selector Bar (scales cleanly to large fleets)
                            val assignedRig = uiState.fleet.firstOrNull { it.id == trainingDriver.assignedUnitId }
                            val tMedia = MediaLibrary.Drivers.resolve(trainingDriver.name, assignedRig?.mode ?: TransportMode.ROAD)
                            val missingPermits = (DriverPermit.entries.size - trainingDriver.permits.size).coerceAtLeast(0)
                            val needsUpgradeCount = remember(uiState.drivers) { uiState.drivers.count { it.needsTrainingOrPermit() } }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF141922))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                MeridianAsyncImage(
                                    modelRes = tMedia.portraitRes,
                                    contentDescription = trainingDriver.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, accent.copy(alpha = 0.7f), CircleShape),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "${trainingDriver.name} [${trainingDriver.nationalityCode}]",
                                            fontFamily = SpaceGroteskFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = InkWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        Text(
                                            text = "LV ${trainingDriver.level}",
                                            style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.ExtraBold, fontSize = 8.2.sp),
                                        )
                                    }
                                    Text(
                                        text = "${assignedRig?.callsign ?: "BENCH RESERVE"} • ${trainingDriver.permits.size}/${DriverPermit.entries.size} PERMITS" +
                                            if (missingPermits > 0) " ($missingPermits left)" else " (FULL)",
                                        style = MonoSmall.copy(
                                            color = if (missingPermits == 0) SignalEmerald else InkSecondary,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                GameSteelButton(
                                    text = "Switch",
                                    sublabel = "$needsUpgradeCount open",
                                    icon = Icons.Rounded.SwapHoriz,
                                    accent = accent,
                                    testTagName = "open_smart_driver_picker",
                                    onClick = { showDriverPicker = true },
                                    modifier = Modifier.width(104.dp),
                                )
                            }
                            HorizontalDivider(color = ShowroomHairline)

                            // Selected Driver Courses Header
                            GameSectionStrip(
                                title = "Skill Courses — ${trainingDriver.name}",
                                accent = accent,
                                trailing = "LV ${trainingDriver.level} (${trainingDriver.xp} XP)",
                            )
                            GameTelemetryBand {
                                DriverSkillType.entries.forEach { skill ->
                                    val lv = trainingDriver.skillLevel(skill)
                                    val isMax = lv >= DriverSystem.MAX_SKILL_LEVEL
                                    val cost = DriverSystem.trainingCost(lv)
                                    val canTrain = !isMax && uiState.cash >= cost
                                    val skillIcon = when (skill) {
                                        DriverSkillType.ECO_DRIVING -> Icons.Rounded.Bolt
                                        DriverSkillType.ENDURANCE -> Icons.Rounded.Person
                                        DriverSkillType.SAFETY_CARE -> Icons.Rounded.Shield
                                        DriverSkillType.LOGISTICS_PACE -> Icons.Rounded.Speed
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(ShowroomAbyss)
                                            .border(1.dp, skill.accent.copy(alpha = 0.35f), RoundedCornerShape(11.dp))
                                            .padding(horizontal = 11.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(skill.accent.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(skillIcon, contentDescription = null, tint = skill.accent, modifier = Modifier.size(18.dp))
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = skill.title,
                                                    fontFamily = SpaceGroteskFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp,
                                                    color = InkWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false),
                                                )
                                                Text(
                                                    text = "LV $lv/${DriverSystem.MAX_SKILL_LEVEL}",
                                                    style = MonoSmall.copy(
                                                        color = skill.accent,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 8.2.sp,
                                                    ),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(skill.accent.copy(alpha = 0.14f))
                                                        .padding(horizontal = 5.dp, vertical = 1.dp),
                                                )
                                            }
                                            Text(
                                                text = skill.perLevelEffect,
                                                style = MonoSmall.copy(color = InkSecondary, fontSize = 8.3.sp),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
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
                                                    .width(92.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(SignalEmerald.copy(alpha = 0.16f))
                                                    .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                                    .padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "MAXED",
                                                    style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp),
                                                )
                                            }
                                        } else {
                                            GameSteelButton(
                                                text = "TRAIN",
                                                sublabel = "$${formatCompact(cost)}",
                                                accent = skill.accent,
                                                enabled = canTrain,
                                                testTagName = "academy_train_${skill.name}",
                                                onClick = { onTrainSkill(trainingDriver.id, skill) },
                                                modifier = Modifier.width(94.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            // Symmetric 2x2 Permit & Endorsement Grid (matches RegulationDepotScreen)
                            GameSectionStrip(
                                title = "Permit & Endorsement Exams",
                                accent = MaritimeCyan,
                                trailing = "${trainingDriver.permits.size}/${DriverPermit.entries.size} HELD",
                            )
                            GameTelemetryBand(background = Color(0xFF141922)) {
                                // Standard included Class CE notice
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF19202B))
                                        .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = SignalEmerald, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "CE — Standard Commercial Rig License",
                                            style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 9.2.sp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = "INCLUDED",
                                        style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 8.2.sp),
                                    )
                                }

                                val specialistPermits = DriverPermit.entries.filter { it != DriverPermit.CLASS_CE }
                                specialistPermits.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        pair.forEach { permit ->
                                            val held = permit in trainingDriver.permits
                                            val canBuy = !held && uiState.cash >= permit.examFee
                                            val pColor = if (held) SignalEmerald else permit.accent
                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(ShowroomAbyss)
                                                    .border(
                                                        1.1.dp,
                                                        pColor.copy(alpha = if (held) 0.6f else 0.35f),
                                                        RoundedCornerShape(12.dp),
                                                    )
                                                    .padding(11.dp),
                                                verticalArrangement = Arrangement.spacedBy(7.dp),
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(32.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(pColor.copy(alpha = 0.16f)),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Icon(
                                                            imageVector = if (held) Icons.Rounded.Verified else Icons.Rounded.Badge,
                                                            contentDescription = null,
                                                            tint = pColor,
                                                            modifier = Modifier.size(18.dp),
                                                        )
                                                    }
                                                    Text(
                                                        text = permit.code,
                                                        style = MonoSmall.copy(color = pColor, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(pColor.copy(alpha = 0.14f))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                                    )
                                                }
                                                Text(
                                                    text = permit.title,
                                                    fontFamily = SpaceGroteskFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = InkWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = permit.benefitSummary,
                                                    style = MonoSmall.copy(color = if (held) SignalEmerald else InkSecondary, fontSize = 8.3.sp),
                                                    minLines = 2,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (held) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(48.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(SignalEmerald.copy(alpha = 0.14f))
                                                            .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SignalEmerald, modifier = Modifier.size(15.dp))
                                                        Spacer(Modifier.size(5.dp))
                                                        Text(
                                                            text = "CERTIFIED",
                                                            style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 9.5.sp),
                                                        )
                                                    }
                                                } else {
                                                    GameSteelButton(
                                                        text = "CERTIFY",
                                                        sublabel = "$${formatCompact(permit.examFee)}",
                                                        accent = permit.accent,
                                                        enabled = canBuy,
                                                        testTagName = "academy_permit_${permit.code}",
                                                        onClick = { onObtainPermit(trainingDriver.id, permit) },
                                                        modifier = Modifier.fillMaxWidth(),
                                                    )
                                                }
                                            }
                                        }
                                        if (pair.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            // Dedicated Simulator Development Camp Section
                            GameSectionStrip(
                                title = "Simulator Development Camp",
                                accent = accent,
                                trailing = "$${formatCompact(DriverSystem.SIMULATOR_CAMP_COST)}",
                            )
                            GameTelemetryBand {
                                Text(
                                    text = "Enroll ${trainingDriver.name} in an intensive hazardous-weather & HOS recovery bootcamp (+160 XP and reset fatigue to 0%).",
                                    style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                                )
                                GameActionButton(
                                    text = "Simulator Camp — ${trainingDriver.name}",
                                    sublabel = "+160 XP & Reset Fatigue • $${formatCompact(DriverSystem.SIMULATOR_CAMP_COST)}",
                                    icon = Icons.Rounded.School,
                                    accent = accent,
                                    enabled = uiState.cash >= DriverSystem.SIMULATOR_CAMP_COST,
                                    testTagName = "academy_simulator_camp_btn",
                                    onClick = { onRunSimulatorCamp(trainingDriver.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showDriverPicker) {
        val rigsById = remember(uiState.fleet) { uiState.fleet.associateBy { it.id } }
        val filteredDrivers = remember(uiState.drivers, pickerFilter, pickerSearch, rigsById) {
            val q = pickerSearch.trim().lowercase(Locale.US)
            uiState.drivers.filter { d ->
                val matchesFilter = when (pickerFilter) {
                    DriverPickerFilter.NEEDS_UPGRADE -> d.needsTrainingOrPermit()
                    DriverPickerFilter.BENCH -> d.assignedUnitId == null
                    DriverPickerFilter.ACTIVE -> d.assignedUnitId != null
                    DriverPickerFilter.ALL -> true
                }
                val rigCallsign = d.assignedUnitId?.let { rigsById[it]?.callsign }.orEmpty()
                val matchesQuery = q.isEmpty() ||
                    d.name.lowercase(Locale.US).contains(q) ||
                    d.nationalityCode.lowercase(Locale.US).contains(q) ||
                    rigCallsign.lowercase(Locale.US).contains(q)
                matchesFilter && matchesQuery
            }
        }
        AlertDialog(
            onDismissRequest = { showDriverPicker = false },
            containerColor = Color(0xFF181D25),
            title = {
                Text(
                    text = "Select Driver (${filteredDrivers.size}/${uiState.drivers.size})",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = InkWhite,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pickerSearch,
                        onValueChange = { pickerSearch = it },
                        placeholder = { Text("Search name, country, or rig...", fontSize = 12.sp, color = InkMuted) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = InkWhite,
                            unfocusedTextColor = InkWhite,
                            cursorColor = accent,
                            focusedContainerColor = Color(0xFF12161D),
                            unfocusedContainerColor = Color(0xFF12161D),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_picker_search"),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DriverPickerFilter.entries.forEach { f ->
                            val selected = pickerFilter == f
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (selected) accent else Color(0xFF1F2632))
                                    .border(1.dp, if (selected) accent else HairlineBorder, RoundedCornerShape(7.dp))
                                    .clickable { pickerFilter = f }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                    .testTag("driver_picker_filter_${f.name}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = f.label,
                                    style = MonoSmall.copy(
                                        color = if (selected) InkDark else InkSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 8.4.sp,
                                    ),
                                )
                            }
                        }
                    }

                    if (filteredDrivers.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xFF141922))
                                .border(1.dp, HairlineBorder, RoundedCornerShape(9.dp))
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "No drivers match this filter",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = InkWhite,
                            )
                            Text(
                                text = "Try showing all crew members or clearing the search term.",
                                style = MonoSmall.copy(color = InkMuted, fontSize = 8.3.sp),
                            )
                            TextButton(
                                onClick = {
                                    pickerFilter = DriverPickerFilter.ALL
                                    pickerSearch = ""
                                },
                            ) {
                                Text("SHOW ALL (${uiState.drivers.size})", color = accent, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 310.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            itemsIndexed(filteredDrivers, key = { _, d -> d.id }) { _, d ->
                                val isSelected = d.id == trainingDriver?.id
                                val rig = d.assignedUnitId?.let { rigsById[it] }
                                val media = MediaLibrary.Drivers.resolve(d.name, rig?.mode ?: TransportMode.ROAD)
                                val missingCount = DriverPermit.entries.size - d.permits.size
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(if (isSelected) accent.copy(alpha = 0.14f) else Color(0xFF141922))
                                        .border(1.dp, if (isSelected) accent else HairlineBorder, RoundedCornerShape(9.dp))
                                        .clickable {
                                            selectedTrainingDriverId = d.id
                                            showDriverPicker = false
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                        .testTag("driver_picker_item_${d.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                                ) {
                                    MeridianAsyncImage(
                                        modelRes = media.portraitRes,
                                        contentDescription = d.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .border(1.2.dp, if (isSelected) accent else HairlineBorder, CircleShape),
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${d.name} [${d.nationalityCode}] • LV ${d.level}",
                                            fontFamily = SpaceGroteskFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = InkWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${rig?.callsign ?: "BENCH"} • ${d.permits.size}/${DriverPermit.entries.size} permits" +
                                                if (missingCount > 0) " • Needs upgrade" else " • Maxed",
                                            style = MonoSmall.copy(
                                                color = if (missingCount > 0) HighwayAmber else SignalEmerald,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = accent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDriverPicker = false }) {
                    Text("CLOSE", color = accent, fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    candidateToHire?.let { cand ->
        AlertDialog(
            onDismissRequest = { candidateToHire = null },
            containerColor = Color(0xFF181D25),
            title = {
                Text(
                    text = "Sign ${cand.name}?",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    color = InkWhite,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Signing bonus: $${formatCompact(cand.hireCost)} • Daily salary: $${formatCompact(cand.dailySalary)}/day",
                        style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    )
                    Text(
                        text = "Choose initial assignment:",
                        style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (hireAssignUnitId == null) SignalEmerald.copy(alpha = 0.16f) else Color(0xFF141922))
                            .border(1.dp, if (hireAssignUnitId == null) SignalEmerald else HairlineBorder, RoundedCornerShape(8.dp))
                            .clickable { hireAssignUnitId = null }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = if (hireAssignUnitId == null) SignalEmerald else InkMuted, modifier = Modifier.size(16.dp))
                        Text("Crew Reserve Bench (Standby)", color = InkWhite, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    uiState.fleet.filter { it.status != UnitStatus.EN_ROUTE && it.status != UnitStatus.DELAYED }.take(4).forEach { unit ->
                        val selected = hireAssignUnitId == unit.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) MaritimeCyan.copy(alpha = 0.16f) else Color(0xFF141922))
                                .border(1.dp, if (selected) MaritimeCyan else HairlineBorder, RoundedCornerShape(8.dp))
                                .clickable { hireAssignUnitId = unit.id }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = if (selected) MaritimeCyan else unit.mode.accent, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${unit.callsign} • ${unit.modelName}",
                                color = InkWhite,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onHireDriver(cand.id, hireAssignUnitId)
                        candidateToHire = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald, contentColor = InkDark),
                ) {
                    Text("SIGN ($${formatCompact(cand.hireCost)})", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { candidateToHire = null }) {
                    Text("CANCEL", color = InkMuted)
                }
            },
        )
    }
}

@Composable
private fun OwnedDriverRosterRow(
    driver: DriverProfile,
    unitCallsign: String,
    unitModel: String,
    unitMode: TransportMode,
    oddRow: Boolean,
    onClick: () -> Unit,
) {
    val media = MediaLibrary.Drivers.resolve(driver.name, unitMode)
    val trait = driver.traits.firstOrNull()
    val accent = trait?.accent ?: media.uniformAccent
    val fatigueColor = when {
        driver.fatiguePct >= 75.0 -> CriticalCoral
        driver.fatiguePct >= 45.0 -> HighwayAmber
        else -> SignalEmerald
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .background(if (oddRow) Color(0xFF141922) else Color(0xFF181D25))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("owned_driver_row_${driver.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MeridianAsyncImage(
            modelRes = media.portraitRes,
            contentDescription = driver.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(1.8.dp, accent, CircleShape),
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Line 1: Driver Name + Level Badge | Star Rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${driver.name} [${driver.nationalityCode}]",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(
                        text = "LV ${driver.level}",
                        style = MonoSmall.copy(color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 8.sp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
                Spacer(Modifier.width(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = HighwayAmber, modifier = Modifier.size(12.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", driver.rating),
                        style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                    )
                }
            }

            // Line 2: Assigned Rig / Model on left | Trait badge on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (unitModel.isNotBlank() && driver.assignedUnitId != null) "$unitCallsign • $unitModel" else unitCallsign,
                    style = MonoSmall.copy(
                        color = if (driver.assignedUnitId != null) unitMode.accent else HighwayAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.8.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (trait != null) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = trait.badge,
                        style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.ExtraBold, fontSize = 7.6.sp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(trait.accent)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }

            // Line 3: Energy / Fatigue meter bar | Permit codes pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "FATIGUE ${driver.fatiguePct.toInt()}%",
                    style = MonoSmall.copy(color = fatigueColor, fontSize = 8.2.sp, fontWeight = FontWeight.Bold),
                )
                HqMeterBar(
                    fraction = ((100.0 - driver.fatiguePct) / 100.0).toFloat(),
                    color = fatigueColor,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = driver.permits.joinToString("+") { it.code },
                    style = MonoSmall.copy(color = InkSecondary, fontSize = 8.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Open driver card",
            tint = InkMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}
