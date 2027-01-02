package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import com.example.ui.components.RadialArcGauge
import com.example.ui.components.ShowroomHairline
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.gameCockpitBackground
import com.example.ui.components.resolveLiveryAccent
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

private enum class PlateFilter(val label: String) {
    ALL("ALL VEHICLES"),
    PENDING("UNREGISTERED"),
    REGISTERED("GOV REGISTERED"),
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
 * Government Regulatory Authority:
 * Compliance readiness score, Customs Fast-Lane, Operating Permits, and Vehicle License Plates.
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
            PermitSpec("INTL_TRANSIT", "Cross-Border Freight Permit", "TIR-INTL", "International highway & customs corridor authority", 2_500.0, Icons.Rounded.Public),
            PermitSpec("HAZMAT", "HazMat / Tanker Authority", "ADR-HZM", "Fuel, chemical & pressurized vessel certification", 3_800.0, Icons.Rounded.LocalGasStation),
            PermitSpec("OVERSIZE", "Heavy & Oversize Load Permit", "OSW-44T", "High-tonnage flatbed & heavy machinery haulage", 3_200.0, Icons.Rounded.Construction),
            PermitSpec("REEFER_CHAIN", "Cold-Chain Health Certificate", "HACCP-R", "Biopharma & temperature-controlled fresh cargo", 1_900.0, Icons.Rounded.AcUnit),
        )
    }

    val govRegCount = uiState.fleet.count { it.isGovRegistered }
    val permitCount = uiState.activePermits.size
    val totalChecks = (uiState.fleet.size + permits.size + 1).coerceAtLeast(1)
    val passedChecks = govRegCount + permitCount + (if (uiState.borderPreClearanceEnabled) 1 else 0)
    val complianceRatio = (passedChecks.toFloat() / totalChecks.toFloat()).coerceIn(0f, 1f)
    val compliancePct = (complianceRatio * 100f).toInt()

    var plateFilter by remember { mutableStateOf(PlateFilter.ALL) }
    var search by remember { mutableStateOf("") }
    var plateDialogUnit by remember { mutableStateOf<FleetUnit?>(null) }
    var plateDraft by remember { mutableStateOf("") }
    var pendingSpend by remember { mutableStateOf<PendingRegSpend?>(null) }

    val templatesById = remember { WorldCatalog.templates.associateBy { it.modelId } }
    val filteredFleet = remember(uiState.fleet, plateFilter, search) {
        val q = search.trim()
        uiState.fleet.filter { unit ->
            val filterOk = when (plateFilter) {
                PlateFilter.ALL -> true
                PlateFilter.PENDING -> !unit.isGovRegistered
                PlateFilter.REGISTERED -> unit.isGovRegistered
            }
            val searchOk = q.isEmpty() ||
                unit.callsign.contains(q, true) ||
                unit.modelName.contains(q, true) ||
                unit.displayPlate.contains(q, true)
            filterOk && searchOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .gameCockpitBackground(accent),
    ) {
        HqSubHeader(
            title = "Regulatory Authority",
            subtitle = "$govRegCount/${uiState.fleet.size} REGISTERED • $permitCount/${permits.size} PERMITS ISSUED",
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

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Compliance Readiness Dashboard Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0E233A), Color(0xFF0A1424)),
                        ),
                    )
                    .border(1.1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    RadialArcGauge(
                        label = "COMPLIANCE",
                        valueText = "$compliancePct%",
                        fraction = complianceRatio,
                        color = if (compliancePct >= 80) SignalEmerald else accent,
                        size = 64.dp,
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(
                            text = "Federal & EU Transport Registry",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = InkWhite,
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MiniHqMetric("PLATES", "$govRegCount/${uiState.fleet.size}", if (govRegCount == uiState.fleet.size) SignalEmerald else HighwayAmber)
                            MiniHqMetric("PERMITS", "$permitCount/${permits.size}", accent)
                            MiniHqMetric("CUSTOMS", if (uiState.borderPreClearanceEnabled) "FAST" else "STD", if (uiState.borderPreClearanceEnabled) SignalEmerald else InkSecondary)
                        }
                    }
                }
            }

            // 1. Border Customs Pre-Clearance
            GameSectionStrip(
                title = "Customs & Border Clearance",
                accent = HighwayAmber,
                trailing = if (uiState.borderPreClearanceEnabled) "FAST-LANE" else "STANDARD",
            )
            HqGlassCard(
                accent = if (uiState.borderPreClearanceEnabled) SignalEmerald.copy(alpha = 0.55f) else HighwayAmber.copy(alpha = 0.45f),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background((if (uiState.borderPreClearanceEnabled) SignalEmerald else HighwayAmber).copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = if (uiState.borderPreClearanceEnabled) SignalEmerald else HighwayAmber,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "Customs Fast-Lane Pre-Clearance",
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = InkWhite,
                                )
                                Text(
                                    text = if (uiState.borderPreClearanceEnabled) {
                                        "Automated e-Manifest & priority border transit active fleet-wide"
                                    } else {
                                        "Eliminate customs border queues with automated e-Manifest filing"
                                    },
                                    style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                                )
                            }
                        }
                    }
                    if (uiState.borderPreClearanceEnabled) {
                        HqLedgerRow("Border Crossing Priority", "ACTIVE • FLEET-WIDE", SignalEmerald, highlighted = true)
                    } else {
                        GameActionButton(
                            text = "Activate Border Pre-Clearance",
                            sublabel = "$4,500 ONE-TIME FEE",
                            icon = Icons.Rounded.Gavel,
                            accent = HighwayAmber,
                            enabled = uiState.cash >= 4_500.0,
                            testTagName = "enable_border_preclearance_btn",
                            onClick = { pendingSpend = PendingRegSpend.PreClearance },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // 2. Operating Permits & Authorities
            GameSectionStrip(
                title = "Operating Permits & Licenses",
                accent = accent,
                trailing = "$permitCount/${permits.size} ISSUED",
            )
            permits.forEach { p ->
                val isActive = p.id in uiState.activePermits
                val pColor = if (isActive) SignalEmerald else accent
                HqGlassCard(accent = pColor.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(pColor.copy(alpha = 0.16f))
                                .border(0.8.dp, pColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(p.icon, contentDescription = null, tint = pColor, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = p.code,
                                    style = MonoSmall.copy(color = pColor, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(pColor.copy(alpha = 0.14f))
                                        .padding(horizontal = 5.dp, vertical = 1.5.dp),
                                )
                                Text(
                                    text = p.title,
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = InkWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = p.detail,
                                style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp),
                            )
                        }
                        if (isActive) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(SignalEmerald.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SignalEmerald, modifier = Modifier.size(13.dp))
                                Text("ISSUED", style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 8.5.sp))
                            }
                        } else {
                            GameActionButton(
                                text = "ISSUE",
                                sublabel = "$${formatCompact(p.fee)}",
                                accent = accent,
                                compact = true,
                                enabled = uiState.cash >= p.fee,
                                testTagName = "buy_permit_${p.id}",
                                onClick = { pendingSpend = PendingRegSpend.Permit(p) },
                            )
                        }
                    }
                }
            }

            // 3. Vehicle Registrations & License Plates
            GameSectionStrip(
                title = "Vehicle Registry & Plates",
                accent = SignalEmerald,
                trailing = "$govRegCount/${uiState.fleet.size} REGISTERED",
            )

            if (uiState.fleet.size > 3 || search.isNotEmpty()) {
                HqSearchBar(
                    query = search,
                    onQueryChange = { search = it },
                    placeholder = "Search callsign, truck model or plate...",
                    accent = SignalEmerald,
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PlateFilter.entries.forEach { f ->
                    HqFilterChip(
                        label = f.label,
                        selected = plateFilter == f,
                        accent = SignalEmerald,
                        onClick = { plateFilter = f },
                    )
                }
            }

            if (filteredFleet.isEmpty()) {
                HqEmptyState(
                    icon = Icons.Rounded.Badge,
                    title = "No Vehicles Match Filter",
                    body = "Switch filter back to ALL VEHICLES or clear your search.",
                    accent = SignalEmerald,
                    actionLabel = "Show All",
                    onAction = {
                        plateFilter = PlateFilter.ALL
                        search = ""
                    },
                )
            } else {
                filteredFleet.forEach { unit ->
                    val regColor = if (unit.isGovRegistered) SignalEmerald else HighwayAmber
                    val tpl = templatesById[unit.templateId]
                    val liveryColor = resolveLiveryAccent(unit.liveryIndex, unit.mode.accent)
                    val dotStatus = DotAndRoadsideSystem.evaluateDotStatus(unit)
                    val dotColor = when (dotStatus) {
                        DotStatus.COMPLIANT -> SignalEmerald
                        DotStatus.WARNING -> HighwayAmber
                        DotStatus.OUT_OF_SERVICE -> CriticalCoral
                    }

                    HqGlassCard(accent = regColor.copy(alpha = 0.42f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ManufacturerLogoBadge(manufacturerId = tpl?.manufacturerId, size = 30.dp, ringColor = liveryColor)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${unit.callsign} • ${unit.modelName}",
                                        fontFamily = SpaceGroteskFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = InkWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "HUB ${unit.currentHubCode}",
                                            style = MonoSmall.copy(color = InkMuted, fontSize = 8.8.sp),
                                        )
                                        Text(
                                            text = "DOT ${dotStatus.label}",
                                            style = MonoSmall.copy(color = dotColor, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                        )
                                    }
                                }
                                // Stylized Metallic License Plate Badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (unit.isGovRegistered) Color(0xFFE2E8F0) else Color(0xFF1A2538))
                                        .border(1.2.dp, if (unit.isGovRegistered) MaritimeCyan else HighwayAmber, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = unit.displayPlate,
                                        style = MonoSmall.copy(
                                            color = if (unit.isGovRegistered) InkDark else HighwayAmber,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.5.sp,
                                            letterSpacing = 0.7.sp,
                                        ),
                                    )
                                }
                            }

                            HorizontalDivider(color = ShowroomHairline)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (unit.isGovRegistered) "OFFICIAL GOVERNMENT PLATE" else "TEMPORARY TRANSIT TAG",
                                    style = MonoSmall.copy(color = regColor, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                )
                                if (unit.isGovRegistered) {
                                    GameSteelButton(
                                        text = "Reissue Plate ($150)",
                                        accent = MaritimeCyan,
                                        onClick = {
                                            plateDraft = unit.displayPlate
                                            plateDialogUnit = unit
                                        },
                                        modifier = Modifier.weight(0.65f, fill = false),
                                    )
                                } else {
                                    GameActionButton(
                                        text = "Register ($450)",
                                        accent = SignalEmerald,
                                        compact = true,
                                        onClick = {
                                            plateDraft = unit.displayPlate
                                            plateDialogUnit = unit
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }

    pendingSpend?.let { action ->
        when (action) {
            PendingRegSpend.PreClearance -> ConfirmSpendDialog(
                title = "Customs Fast-Lane",
                subtitle = "Fleet-wide automated e-Manifest clearance",
                confirmLabel = "Activate ($4,500)",
                accent = HighwayAmber,
                icon = Icons.Rounded.VerifiedUser,
                cashDelta = -4_500.0,
                currentCash = uiState.cash,
                details = listOf(
                    SpendDetailLine("Coverage", "All ${uiState.fleet.size} Fleet Units", SignalEmerald),
                    SpendDetailLine("Benefit", "Priority border crossing & customs pass", accent),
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
            containerColor = Color(0xFF0E182A),
            title = {
                Text(
                    if (unit.isGovRegistered) "Reissue Plate — ${unit.callsign}" else "Register Vehicle — ${unit.callsign}",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    color = InkWhite,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Assign an official government registration plate for ${unit.modelName}. Filing fee: $feeLabel.",
                        style = MonoSmall.copy(color = InkSecondary, fontSize = 9.8.sp),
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
                    Text("SUBMIT ($feeLabel)", fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold)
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
