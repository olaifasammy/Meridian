package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.DotAndRoadsideSystem
import com.example.game.DotStatus
import com.example.game.FleetUnit
import com.example.game.MeridianUiState
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.ManufacturerLogoBadge
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.RadialArcGauge
import com.example.ui.components.ShowroomAbyss
import com.example.ui.components.ShowroomHairline
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.directionalSlideTransform
import com.example.ui.components.gameCockpitBackground
import com.example.ui.components.resolveLiveryAccent
import com.example.ui.components.studioRenderFor
import com.example.ui.components.studioRenderForModel
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

private enum class RegSectionTab(val label: String) {
    PERMITS("PERMITS & CUSTOMS"),
    PLATES("PLATE REGISTRY"),
}

private data class PermitSpec(
    val id: String,
    val title: String,
    val code: String,
    val detail: String,
    val fee: Double,
    val icon: ImageVector,
)

private sealed interface PendingRegSpend {
    data object PreClearance : PendingRegSpend
    data class Permit(val spec: PermitSpec) : PendingRegSpend
}

/**
 * Federal & EU Ministry of Transport:
 * Official License Vault, Customs Fast-Lane Gate Pass, and Physical Stamped Metal License Plates.
 */
@Composable
fun RegulationDepotScreen(
    uiState: MeridianUiState,
    onRegisterVehicle: (String, String?) -> Unit,
    onBuyPermit: (String, String, Double) -> Unit,
    onEnableBorderPreClearance: () -> Unit,
    onBack: () -> Unit,
) {
    val accent = Color(0xFF38BDF8)
    val permits = remember {
        listOf(
            PermitSpec("INTL_TRANSIT", "Cross-Border Freight", "TIR-INTL", "International border & customs authority", 2_500.0, Icons.Rounded.Public),
            PermitSpec("HAZMAT", "HazMat / Tanker", "ADR-HZM", "Fuel & pressurized vessel certification", 3_800.0, Icons.Rounded.LocalGasStation),
            PermitSpec("OVERSIZE", "Heavy & Oversize", "OSW-44T", "High-tonnage flatbed & heavy machinery", 3_200.0, Icons.Rounded.Construction),
            PermitSpec("REEFER_CHAIN", "Cold-Chain HACCP", "HACCP-R", "Biopharma & reefer temperature cargo", 1_900.0, Icons.Rounded.AcUnit),
        )
    }

    val govRegCount = uiState.fleet.count { it.isGovRegistered }
    val permitCount = uiState.activePermits.size
    val totalChecks = (uiState.fleet.size + permits.size + 1).coerceAtLeast(1)
    val passedChecks = govRegCount + permitCount + (if (uiState.borderPreClearanceEnabled) 1 else 0)
    val complianceRatio = (passedChecks.toFloat() / totalChecks.toFloat()).coerceIn(0f, 1f)
    val compliancePct = (complianceRatio * 100f).toInt()

    var selectedTab by remember { mutableStateOf(RegSectionTab.PERMITS) }
    var plateDialogUnit by remember { mutableStateOf<FleetUnit?>(null) }
    var plateDraft by remember { mutableStateOf("") }
    var pendingSpend by remember { mutableStateOf<PendingRegSpend?>(null) }
    var showAllVehicles by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedTab != RegSectionTab.PERMITS) {
        selectedTab = RegSectionTab.PERMITS
    }

    val templatesById = remember { WorldCatalog.templates.associateBy { it.modelId } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .gameCockpitBackground(accent),
    ) {
        HqSubHeader(
            title = "Transport Ministry",
            subtitle = "$govRegCount/${uiState.fleet.size} PLATED • $permitCount/${permits.size} PERMITS ISSUED",
            accent = accent,
            onBack = onBack,
            trailingBadge = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (compliancePct >= 80) SignalEmerald.copy(alpha = 0.16f) else HighwayAmber.copy(alpha = 0.16f))
                        .border(1.dp, if (compliancePct >= 80) SignalEmerald.copy(alpha = 0.55f) else HighwayAmber.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "$compliancePct% COMPLIANT",
                        style = MonoSmall.copy(
                            color = if (compliancePct >= 80) SignalEmerald else HighwayAmber,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 8.5.sp,
                        ),
                    )
                }
            },
        )

        GameHeroSceneBanner(
            imageRes = R.drawable.world_gov_center,
            eyebrow = "FEDERAL & EU AUTHORITY",
            title = "Licensing & Stamps",
            subtitle = "PLATES $govRegCount/${uiState.fleet.size} • PERMITS $permitCount/${permits.size} • CUSTOMS ${if (uiState.borderPreClearanceEnabled) "FAST-LANE" else "STD"}",
            accent = accent,
            height = 132.dp,
            trailing = {
                RadialArcGauge(
                    label = "AUDIT",
                    valueText = "$compliancePct%",
                    fraction = complianceRatio,
                    color = if (compliancePct >= 80) SignalEmerald else accent,
                    size = 62.dp,
                )
            },
        )

        GameSegmentBar(
            labels = RegSectionTab.entries.map { it.label },
            selectedIndex = selectedTab.ordinal,
            accent = accent,
            onSelect = { selectedTab = RegSectionTab.entries[it] },
        )

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = directionalSlideTransform(orderOf = { it.ordinal }, durationMs = 200),
            label = "reg_tabs",
            modifier = Modifier.weight(1f),
        ) { tab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                when (tab) {
                    RegSectionTab.PERMITS -> {
                        GameSectionStrip(
                            title = "Customs & Border Gate Pass",
                            accent = HighwayAmber,
                            trailing = if (uiState.borderPreClearanceEnabled) "FAST-LANE" else "STANDARD",
                        )
                        GameTelemetryBand {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                (if (uiState.borderPreClearanceEnabled) SignalEmerald else HighwayAmber).copy(alpha = 0.14f),
                                                ShowroomAbyss,
                                            ),
                                        ),
                                    )
                                    .border(
                                        1.dp,
                                        (if (uiState.borderPreClearanceEnabled) SignalEmerald else HighwayAmber).copy(alpha = 0.45f),
                                        RoundedCornerShape(12.dp),
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background((if (uiState.borderPreClearanceEnabled) SignalEmerald else HighwayAmber).copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = if (uiState.borderPreClearanceEnabled) SignalEmerald else HighwayAmber,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Customs Fast-Lane Pre-Clearance",
                                        fontFamily = SpaceGroteskFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = InkWhite,
                                    )
                                    Text(
                                        text = if (uiState.borderPreClearanceEnabled) {
                                            "Automated e-Manifest active across all international corridors"
                                        } else {
                                            "Skip international border delays with automated e-Manifest filing"
                                        },
                                        style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                                    )
                                }
                            }

                            if (uiState.borderPreClearanceEnabled) {
                                HqLedgerRow("Border Crossing Priority", "STAMPED ACTIVE • FLEET-WIDE", SignalEmerald, highlighted = true)
                            } else {
                                GameActionButton(
                                    text = "Activate Border Fast-Lane",
                                    sublabel = "$4,500 ONE-TIME STAMP",
                                    icon = Icons.Rounded.Gavel,
                                    accent = HighwayAmber,
                                    enabled = uiState.cash >= 4_500.0,
                                    testTagName = "enable_border_preclearance_btn",
                                    onClick = { pendingSpend = PendingRegSpend.PreClearance },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        GameSectionStrip(
                            title = "Official Operating Permits",
                            accent = accent,
                            trailing = "$permitCount/${permits.size} SEALED",
                        )
                        GameTelemetryBand(background = Color(0xFF141922)) {
                            permits.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    pair.forEach { p ->
                                        val isActive = p.id in uiState.activePermits
                                        val pColor = if (isActive) SignalEmerald else accent
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(ShowroomAbyss)
                                                .border(1.1.dp, pColor.copy(alpha = if (isActive) 0.6f else 0.35f), RoundedCornerShape(12.dp))
                                                .padding(11.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(pColor.copy(alpha = 0.16f)),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(p.icon, contentDescription = null, tint = pColor, modifier = Modifier.size(19.dp))
                                                }
                                                Text(
                                                    text = p.code,
                                                    style = MonoSmall.copy(color = pColor, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(pColor.copy(alpha = 0.14f))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                            Text(
                                                text = p.title,
                                                fontFamily = SpaceGroteskFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = InkWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = p.detail,
                                                style = MonoSmall.copy(color = InkSecondary, fontSize = 8.5.sp),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (isActive) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(7.dp))
                                                        .background(SignalEmerald.copy(alpha = 0.14f))
                                                        .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
                                                        .padding(vertical = 8.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SignalEmerald, modifier = Modifier.size(14.dp))
                                                    Spacer(Modifier.size(5.dp))
                                                    Text(
                                                        text = "STAMPED",
                                                        style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 9.5.sp),
                                                    )
                                                }
                                            } else {
                                                GameSteelButton(
                                                    text = "$${formatCompact(p.fee)}",
                                                    accent = accent,
                                                    enabled = uiState.cash >= p.fee,
                                                    testTagName = "buy_permit_${p.id}",
                                                    onClick = { pendingSpend = PendingRegSpend.Permit(p) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    RegSectionTab.PLATES -> {
                        val flaggedUnits = remember(uiState.fleet, uiState.drivers) {
                            uiState.fleet.filter { unit ->
                                val dot = DotAndRoadsideSystem.evaluateDotStatus(unit, uiState.driverForUnit(unit))
                                !unit.isGovRegistered || dot != DotStatus.COMPLIANT || unit.dotViolationsCount > 0
                            }
                        }
                        val displayedUnits = if (showAllVehicles) uiState.fleet else flaggedUnits
                        val hiddenCompliantCount = (uiState.fleet.size - flaggedUnits.size).coerceAtLeast(0)

                        GameSectionStrip(
                            title = if (showAllVehicles) "All Fleet Vehicles" else "Action Required Registry",
                            accent = if (flaggedUnits.isNotEmpty()) HighwayAmber else SignalEmerald,
                            trailing = if (showAllVehicles) "${uiState.fleet.size} TOTAL" else "${flaggedUnits.size} FLAGGED",
                        )

                        if (uiState.fleet.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF12161D))
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (showAllVehicles) {
                                        "Showing all ${uiState.fleet.size} fleet vehicles"
                                    } else {
                                        "$hiddenCompliantCount compliant & plated hidden"
                                    },
                                    style = MonoSmall.copy(
                                        color = if (flaggedUnits.isEmpty()) SignalEmerald else InkSecondary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (showAllVehicles) accent.copy(alpha = 0.2f) else Color(0xFF132238))
                                        .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
                                        .clickable { showAllVehicles = !showAllVehicles }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("toggle_all_reg_vehicles"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (showAllVehicles) "FLAGGED ONLY" else "SHOW ALL (${uiState.fleet.size})",
                                        style = MonoSmall.copy(color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                                    )
                                }
                            }
                            HorizontalDivider(color = ShowroomHairline)
                        }

                        if (uiState.fleet.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.Badge,
                                title = "No Fleet Vehicles",
                                body = "Purchase a truck, vessel, or aircraft to stamp official plates.",
                                accent = accent,
                            )
                        } else if (displayedUnits.isEmpty()) {
                            HqEmptyState(
                                icon = Icons.Rounded.CheckCircle,
                                title = "All ${uiState.fleet.size} Units Compliant & Plated",
                                body = "Zero unplated vehicles, DOT warnings, or pending inspections. Screen stays clean automatically.",
                                accent = SignalEmerald,
                                actionLabel = "Inspect All Fleet Plates",
                                onAction = { showAllVehicles = true },
                            )
                        } else {
                            displayedUnits.forEachIndexed { idx, unit ->
                                val tpl = templatesById[unit.templateId]
                                val livery = resolveLiveryAccent(unit.liveryIndex, unit.mode.accent)
                                val dot = DotAndRoadsideSystem.evaluateDotStatus(unit, uiState.driverForUnit(unit))
                                val regAccent = if (unit.isGovRegistered) SignalEmerald else HighwayAmber
                                val renderRes = tpl?.let { studioRenderForModel(it) } ?: studioRenderFor(tpl?.manufacturerId, unit.mode)
                                val dotColor = when (dot) {
                                    DotStatus.COMPLIANT -> SignalEmerald
                                    DotStatus.WARNING -> HighwayAmber
                                    DotStatus.OUT_OF_SERVICE -> CriticalCoral
                                }
                                val attentionReason = buildList {
                                    if (!unit.isGovRegistered) add("UNPLATED")
                                    if (dot != DotStatus.COMPLIANT) add("DOT ${dot.label}")
                                    if (unit.dotViolationsCount > 0) add("${unit.dotViolationsCount} VIOLATIONS")
                                }.joinToString(" • ").ifBlank { "COMPLIANT" }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (idx % 2 == 1) Color(0xFF141922) else Color(0xFF181D25))
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(62.dp, 42.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(ShowroomAbyss)
                                                .border(1.dp, regAccent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            MeridianAsyncImage(
                                                modelRes = renderRes,
                                                contentDescription = unit.modelName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                ManufacturerLogoBadge(manufacturerId = tpl?.manufacturerId, size = 18.dp, ringColor = livery)
                                                Text(
                                                    text = "${unit.callsign} • ${unit.modelName}",
                                                    fontFamily = SpaceGroteskFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.5.sp,
                                                    color = InkWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Text(
                                                text = "$attentionReason • ${if (unit.isGovRegistered) "GOV REGISTERED" else "TEMPORARY TRANSIT"}",
                                                style = MonoSmall.copy(color = dotColor, fontWeight = FontWeight.Bold, fontSize = 8.8.sp),
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        EmbossedLicensePlate(
                                            plateText = unit.displayPlate,
                                            isGovRegistered = unit.isGovRegistered,
                                            regionTag = if (unit.isGovRegistered) "GOV" else "TMP",
                                            compact = false,
                                        )
                                        Spacer(Modifier.size(10.dp))
                                        GameSteelButton(
                                            text = if (unit.isGovRegistered) "Reissue ($150)" else "Stamp ($450)",
                                            icon = Icons.Rounded.Badge,
                                            accent = if (unit.isGovRegistered) accent else SignalEmerald,
                                            testTagName = "register_vehicle_${unit.id}",
                                            onClick = {
                                                plateDraft = unit.displayPlate
                                                plateDialogUnit = unit
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                                HorizontalDivider(color = ShowroomHairline)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    pendingSpend?.let { action ->
        when (action) {
            is PendingRegSpend.PreClearance -> ConfirmSpendDialog(
                title = "Activate Customs Fast-Lane",
                subtitle = "Automated e-Manifest & Border Priority",
                confirmLabel = "Activate ($4,500)",
                accent = HighwayAmber,
                icon = Icons.Rounded.Gavel,
                cashDelta = -4_500.0,
                currentCash = uiState.cash,
                details = listOf(
                    SpendDetailLine("Coverage", "All current & future fleet units", SignalEmerald),
                    SpendDetailLine("Effect", "Eliminates customs border hold queues", InkWhite),
                ),
                onConfirm = {
                    pendingSpend = null
                    onEnableBorderPreClearance()
                },
                onDismiss = { pendingSpend = null },
                confirmTestTag = "confirm_preclearance_yes",
            )

            is PendingRegSpend.Permit -> ConfirmSpendDialog(
                title = "Issue Operating Permit",
                subtitle = "${action.spec.title} (${action.spec.code})",
                confirmLabel = "Issue ($${formatCompact(action.spec.fee)})",
                accent = accent,
                icon = action.spec.icon,
                cashDelta = -action.spec.fee,
                currentCash = uiState.cash,
                details = listOf(
                    SpendDetailLine("Authority", action.spec.code, accent),
                    SpendDetailLine("Scope", action.spec.detail, InkWhite),
                ),
                onConfirm = {
                    pendingSpend = null
                    onBuyPermit(action.spec.id, action.spec.title, action.spec.fee)
                },
                onDismiss = { pendingSpend = null },
                confirmTestTag = "confirm_permit_${action.spec.id}_yes",
            )
        }
    }

    val activeDialogUnit = plateDialogUnit
    if (activeDialogUnit != null) {
        val unit = activeDialogUnit
        val feeLabel = if (unit.isGovRegistered) "$150" else "$450"
        AlertDialog(
            onDismissRequest = { plateDialogUnit = null },
            containerColor = Color(0xFF181D25),
            title = {
                Text(
                    if (unit.isGovRegistered) "Reissue Plate — ${unit.callsign}" else "Stamp Plate — ${unit.callsign}",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    color = InkWhite,
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "Mint an official stamped metal plate for ${unit.modelName}. Filing fee: $feeLabel.",
                        style = MonoSmall.copy(color = InkSecondary, fontSize = 9.8.sp),
                    )
                    EmbossedLicensePlate(
                        plateText = plateDraft.ifBlank { unit.displayPlate },
                        isGovRegistered = true,
                        regionTag = "GOV",
                    )
                    OutlinedTextField(
                        value = plateDraft,
                        onValueChange = { plateDraft = it.uppercase(Locale.US).take(12) },
                        singleLine = true,
                        label = { Text("License Plate No.", fontFamily = JetBrainsMonoFont, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SignalEmerald,
                            unfocusedBorderColor = Color(0xFF334A66),
                            focusedTextColor = InkWhite,
                            unfocusedTextColor = InkWhite,
                        ),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRegisterVehicle(unit.id, plateDraft)
                        plateDialogUnit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SignalEmerald, contentColor = InkDark),
                ) {
                    Text("STAMP ($feeLabel)", fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { plateDialogUnit = null }) {
                    Text("Cancel", color = InkMuted)
                }
            },
        )
    }
}
