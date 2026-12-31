package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.game.CargoType
import com.example.game.Hub
import com.example.game.MeridianUiState
import com.example.game.OpenedRoute
import com.example.game.TransportMode
import com.example.game.WorldCatalog
import com.example.game.WorldRegion
import com.example.game.formatCompact
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.SpendDetailLine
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
import java.util.Locale
import kotlin.math.roundToInt

private enum class HubFilter(val label: String) {
    ALL("ALL"),
    OWNED("OWNED"),
    LOCKED("BUYABLE"),
    SEA("SEA"),
    AIR("AIR"),
    STARTER("STARTER"),
    MEGA("MEGA"),
}

private enum class HubSort(val label: String) {
    OWNED_FIRST("OWNED"),
    DEMAND("DEMAND"),
    COST("PRICE"),
    FEE("LOW FEE"),
    LEVEL("LEVEL"),
}

private enum class RouteModeFilter(val label: String, val mode: TransportMode?) {
    ALL("ALL", null),
    ROAD("ROAD", TransportMode.ROAD),
    SEA("SEA", TransportMode.SEA),
    AIR("AIR", TransportMode.AIR),
}

private enum class RouteSort(val label: String) {
    NEWEST("NEWEST"),
    DEMAND("DEMAND"),
    DISTANCE("DIST"),
    ORIGIN("HUB"),
}

private sealed interface PendingHubSpend {
    data class BuyHub(val hub: Hub) : PendingHubSpend
    data class UpgradeHub(val hub: Hub, val currentLevel: Int, val cost: Double) : PendingHubSpend
    data class OpenRoute(
        val originCode: String,
        val destCode: String,
        val mode: TransportMode,
        val cost: Double,
        val distanceKm: Double,
        val estNet: Double,
        val warningText: String?,
    ) : PendingHubSpend
    data class CloseRoute(val route: OpenedRoute, val refund: Double) : PendingHubSpend
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HubsScreen(
    uiState: MeridianUiState,
    onUnlockHub: (Hub) -> Unit,
    onUpgradeHub: (Hub) -> Unit,
    onOpenRoute: (originCode: String, destCode: String, mode: TransportMode) -> Unit,
    onCloseRoute: (routeId: String) -> Unit = {},
    onGoToDispatch: (TransportMode) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val activeDiv = uiState.activeDivision
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = TERMINALS, 1 = ROUTES
    var showOpenRouteDialog by remember { mutableStateOf(false) }
    var routeDialogOrigin by remember { mutableStateOf<String?>(null) }
    var inspectedHub by remember { mutableStateOf<Hub?>(null) }
    var inspectedRoute by remember { mutableStateOf<OpenedRoute?>(null) }
    var pendingSpend by remember { mutableStateOf<PendingHubSpend?>(null) }

    // Hubs search / filter / sort
    var hubSearch by remember { mutableStateOf("") }
    var hubFilter by remember { mutableStateOf(HubFilter.ALL) }
    var hubSort by remember { mutableStateOf(HubSort.OWNED_FIRST) }

    // Routes search / filter / sort
    var routeSearch by remember { mutableStateOf("") }
    var routeModeFilter by remember { mutableStateOf(RouteModeFilter.ALL) }
    var routeSort by remember { mutableStateOf(RouteSort.NEWEST) }

    val totalDailyCap = remember(uiState.openedRoutes) { uiState.openedRoutes.sumOf { it.dailyDemandTons } }
    val avgLevel = remember(uiState.unlockedHubCodes, uiState.hubLevels) {
        if (uiState.unlockedHubCodes.isEmpty()) 1.0
        else uiState.unlockedHubCodes.map { uiState.hubLevelOf(it) }.average()
    }

    val filteredHubs = remember(uiState.unlockedHubCodes, uiState.hubLevels, hubSearch, hubFilter, hubSort) {
        WorldCatalog.activeRegionHubs
            .filter { h ->
                val unlocked = h.code in uiState.unlockedHubCodes
                val searchOk = hubSearch.isBlank() ||
                    h.code.contains(hubSearch, true) ||
                    h.name.contains(hubSearch, true) ||
                    h.country.contains(hubSearch, true)
                val filterOk = when (hubFilter) {
                    HubFilter.ALL -> true
                    HubFilter.OWNED -> unlocked
                    HubFilter.LOCKED -> !unlocked
                    HubFilter.SEA -> h.supportsSea
                    HubFilter.AIR -> h.supportsAir
                    HubFilter.STARTER -> h.isStarterHub
                    HubFilter.MEGA -> h.maxLevel >= 5
                }
                searchOk && filterOk
            }
            .let { list ->
                when (hubSort) {
                    HubSort.OWNED_FIRST -> list.sortedWith(
                        compareByDescending<Hub> { it.code in uiState.unlockedHubCodes }.thenBy { it.unlockCost },
                    )
                    HubSort.DEMAND -> list.sortedByDescending { WorldCatalog.effectiveDemand(it, uiState.hubLevelOf(it.code)) }
                    HubSort.COST -> list.sortedBy { it.unlockCost }
                    HubSort.FEE -> list.sortedBy { WorldCatalog.effectiveHandlingFee(it, uiState.hubLevelOf(it.code)) }
                    HubSort.LEVEL -> list.sortedByDescending { if (it.code in uiState.unlockedHubCodes) uiState.hubLevelOf(it.code) else 0 }
                }
            }
    }

    val filteredRoutes = remember(uiState.openedRoutes, routeSearch, routeModeFilter, routeSort) {
        uiState.openedRoutes
            .filter { rt ->
                val oName = WorldCatalog.hubsByCode[rt.originCode]?.name ?: ""
                val dName = WorldCatalog.hubsByCode[rt.destCode]?.name ?: ""
                val modeOk = routeModeFilter.mode == null || rt.mode == routeModeFilter.mode
                val searchOk = routeSearch.isBlank() ||
                    rt.originCode.contains(routeSearch, true) ||
                    rt.destCode.contains(routeSearch, true) ||
                    oName.contains(routeSearch, true) ||
                    dName.contains(routeSearch, true)
                modeOk && searchOk
            }
            .let { list ->
                when (routeSort) {
                    RouteSort.NEWEST -> list.sortedByDescending { it.openedDay }
                    RouteSort.DEMAND -> list.sortedByDescending { it.dailyDemandTons }
                    RouteSort.DISTANCE -> list.sortedByDescending { it.distanceKm }
                    RouteSort.ORIGIN -> list.sortedBy { it.originCode }
                }
            }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .gameCockpitBackground(activeDiv.accent),
        contentPadding = PaddingValues(bottom = 26.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2.35f),
            ) {
                AnimatedContent(
                    targetState = selectedSubTab,
                    transitionSpec = com.example.ui.components.directionalSlideTransform(orderOf = { it }, durationMs = 260),
                    label = "hub_hero_slide",
                ) { tab ->
                    MeridianAsyncImage(
                        modelRes = if (tab == 0) R.drawable.img_terminal_hub_1798665311660 else R.drawable.img_route_corridor_1798665311464,
                        contentDescription = if (tab == 0) "Intermodal terminal hub" else "Route corridor map",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.45f to ObsidianCanvas.copy(alpha = 0.68f),
                                1.0f to ObsidianCanvas,
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (selectedSubTab == 0) "TERMINALS & UPGRADES" else "ROUTE NETWORK",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        letterSpacing = 1.0.sp,
                        color = InkWhite,
                    )
                    Text(
                        text = "${uiState.activeRegion.displayName.uppercase(Locale.US)}  •  HQ ${uiState.hqHubCode}  •  $${formatCompact(uiState.cash)}",
                        style = MonoSmall.copy(color = activeDiv.accent, fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        // Network KPI Overview Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A1426))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                HubKpi("OWNED", "${uiState.unlockedHubCodes.size}/${WorldCatalog.activeRegionHubs.size}", SignalEmerald)
                HubKpi("AVG LV", String.format(Locale.US, "%.1f", avgLevel), HighwayAmber)
                HubKpi("ROUTES", "${uiState.openedRoutes.size}", MaritimeCyan)
                HubKpi("CAPACITY", "${formatCompact(totalDailyCap.toDouble())}t/d", InkWhite)
            }
            HorizontalDivider(color = HairlineBorder)
        }

        // Region Selector Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF070E1B))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                WorldRegion.entries.forEach { reg ->
                    val active = reg == uiState.activeRegion
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) MaritimeCyan.copy(alpha = 0.22f) else Color(0xFF0B1322))
                            .border(1.dp, if (active) MaritimeCyan else HairlineBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    ) {
                        if (!reg.unlocked) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Locked region", tint = InkMuted, modifier = Modifier.size(11.dp))
                        }
                        Text(
                            text = "${reg.code} • ${reg.displayName}",
                            style = MonoSmall.copy(
                                color = if (active) MaritimeCyan else if (reg.unlocked) InkWhite else InkMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                            ),
                        )
                    }
                }
            }
            HorizontalDivider(color = HairlineBorder)
        }

        // 2-Tab Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A1426))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HubSubTabButton(
                    label = "TERMINALS (${uiState.unlockedHubCodes.size}/${WorldCatalog.activeRegionHubs.size})",
                    icon = Icons.Rounded.Hub,
                    selected = selectedSubTab == 0,
                    accent = activeDiv.accent,
                    testTagName = "hubs_tab_terminals",
                    onClick = { selectedSubTab = 0 },
                    modifier = Modifier.weight(1f),
                )
                HubSubTabButton(
                    label = "ROUTES (${uiState.openedRoutes.size})",
                    icon = Icons.Rounded.AltRoute,
                    selected = selectedSubTab == 1,
                    accent = activeDiv.accent,
                    testTagName = "hubs_tab_routes",
                    onClick = { selectedSubTab = 1 },
                    modifier = Modifier.weight(1f),
                )
            }
            HorizontalDivider(color = activeDiv.accent.copy(alpha = 0.35f))
        }

        if (selectedSubTab == 0) {
            // Hubs Search, Filter & Sort Toolbar
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF070D19))
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = hubSearch,
                            onValueChange = { hubSearch = it },
                            placeholder = { Text("Search hub code or city...", style = MonoSmall.copy(color = InkMuted, fontSize = 10.sp)) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InkMuted, modifier = Modifier.size(16.dp)) },
                            trailingIcon = {
                                if (hubSearch.isNotEmpty()) {
                                    IconButton(onClick = { hubSearch = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = InkMuted, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            textStyle = MonoSmall.copy(color = InkWhite, fontSize = 11.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = activeDiv.accent,
                                unfocusedBorderColor = HairlineBorder,
                                focusedContainerColor = Color(0xFF060C18),
                                unfocusedContainerColor = Color(0xFF060C18),
                            ),
                            modifier = Modifier.weight(1f).height(48.dp),
                        )
                        SortCycleChip(
                            label = hubSort.label,
                            accent = activeDiv.accent,
                            testTag = "hub_sort_button",
                            onClick = {
                                val vals = HubSort.entries
                                hubSort = vals[(vals.indexOf(hubSort) + 1) % vals.size]
                            },
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        HubFilter.entries.forEach { f ->
                            val sel = f == hubFilter
                            FilterChipPill(
                                label = f.label,
                                selected = sel,
                                accent = activeDiv.accent,
                                onClick = { hubFilter = f },
                            )
                        }
                    }
                }
                GameSectionStrip(
                    title = "EUROPE HUBS (${filteredHubs.size})",
                    accent = activeDiv.accent,
                    trailing = "TAP FOR DETAILS",
                )
                HorizontalDivider(color = activeDiv.accent.copy(alpha = 0.25f))
            }

            if (filteredHubs.isEmpty()) {
                item {
                    EmptyManageState(
                        icon = Icons.Rounded.Hub,
                        title = "No hubs match your filter",
                        body = "Try clearing search text or switching back to ALL hubs.",
                        actionLabel = "Reset Filters",
                        accent = activeDiv.accent,
                        onAction = {
                            hubSearch = ""
                            hubFilter = HubFilter.ALL
                        },
                    )
                }
            } else {
                itemsIndexed(filteredHubs, key = { _, h -> h.code }) { idx, hub ->
                    val unlocked = hub.code in uiState.unlockedHubCodes
                    val isHq = hub.code == uiState.hqHubCode
                    val level = uiState.hubLevelOf(hub.code)
                    val effDemand = WorldCatalog.effectiveDemand(hub, level)
                    val effFee = WorldCatalog.effectiveHandlingFee(hub, level)
                    val effCong = WorldCatalog.effectiveCongestion(hub, level)
                    val canAffordUnlock = uiState.cash >= hub.unlockCost
                    val upgradeCost = WorldCatalog.upgradeCostForHub(hub, level)
                    val canUpgrade = unlocked && level < hub.maxLevel && uiState.cash >= upgradeCost
                    val routeCount = uiState.openedRoutes.count { it.originCode == hub.code || it.destCode == hub.code }
                    val stationed = uiState.fleet.count { it.currentHubCode == hub.code }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (idx % 2 == 1) Color(0xFF0A1220) else Color(0xFF070C17))
                            .clickable { inspectedHub = hub }
                            .padding(vertical = 12.dp)
                            .padding(end = 12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(92.dp)
                                .background(if (unlocked) SignalEmerald else if (hub.maxLevel >= 5) HighwayAmber else HairlineBorder),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = hub.code,
                                        style = MonoLarge.copy(
                                            color = if (unlocked) SignalEmerald else HighwayAmber,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                    Text(
                                        text = "${hub.name}, ${hub.country}",
                                        style = MaterialTheme.typography.titleSmall.copy(color = InkWhite),
                                    )
                                    if (isHq) {
                                        Text(
                                            text = "HQ",
                                            style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 8.sp),
                                            modifier = Modifier.clip(RoundedCornerShape(3.dp)).background(MaritimeCyan).padding(horizontal = 4.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                                if (unlocked) {
                                    Text(
                                        text = "LV $level/${hub.maxLevel}",
                                        style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (level >= hub.maxLevel) HighwayAmber else SignalEmerald)
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                } else if (hub.maxLevel >= 5) {
                                    Text(
                                        text = "MEGA",
                                        style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 8.5.sp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(HighwayAmber.copy(alpha = 0.16f))
                                            .border(0.75.dp, HighwayAmber.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 5.dp, vertical = 2.dp),
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ModeCapBadge("ROAD", true, HighwayAmber)
                                ModeCapBadge("SEA", hub.supportsSea, MaritimeCyan)
                                ModeCapBadge("AIR", hub.supportsAir, SignalEmerald)
                                Text(
                                    text = "DEM $effDemand  •  $routeCount RT  •  $stationed UNIT",
                                    style = MonoSmall.copy(color = InkSecondary, fontSize = 8.8.sp, fontWeight = FontWeight.Bold),
                                )
                            }

                            LinearProgressIndicator(
                                progress = { effDemand / 100f },
                                color = if (effDemand >= 90) SignalEmerald else HighwayAmber,
                                trackColor = Color(0xFF1A263D),
                                modifier = Modifier.fillMaxWidth(0.95f).height(4.dp).clip(CircleShape),
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                hub.allowedCargo.forEach { CargoMiniTag(it.shortCargoLabel(), allowed = true) }
                                hub.restrictedCargo.forEach { CargoMiniTag("NO ${it.shortCargoLabel()}", allowed = false) }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "CONG $effCong%  •  FEE $${effFee.toInt()}",
                                    style = MonoSmall.copy(color = InkMuted, fontSize = 8.8.sp),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (unlocked) {
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF14243D))
                                                .border(1.dp, MaritimeCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                                .clickable {
                                                    routeDialogOrigin = hub.code
                                                    showOpenRouteDialog = true
                                                }
                                                .padding(horizontal = 9.dp, vertical = 7.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text("+ ROUTE", style = MonoSmall.copy(color = MaritimeCyan, fontWeight = FontWeight.Bold, fontSize = 9.sp))
                                        }
                                    }
                                    if (!unlocked) {
                                        GameActionButton(
                                            text = "BUY",
                                            sublabel = "$${formatCompact(hub.unlockCost)}",
                                            icon = Icons.Rounded.Lock,
                                            accent = if (canAffordUnlock) activeDiv.accent else Color(0xFF334A70),
                                            enabled = canAffordUnlock,
                                            compact = true,
                                            bevelDepth = 3.dp,
                                            testTagName = "unlock_hub_${hub.code}",
                                            onClick = { pendingSpend = PendingHubSpend.BuyHub(hub) },
                                        )
                                    } else if (level < hub.maxLevel) {
                                        GameActionButton(
                                            text = "LV ${level + 1}",
                                            sublabel = "$${formatCompact(upgradeCost)}",
                                            icon = Icons.Rounded.Upgrade,
                                            accent = if (canUpgrade) SignalEmerald else Color(0xFF334A70),
                                            contentColor = InkDark,
                                            enabled = canUpgrade,
                                            compact = true,
                                            bevelDepth = 3.dp,
                                            testTagName = "upgrade_hub_${hub.code}",
                                            onClick = { pendingSpend = PendingHubSpend.UpgradeHub(hub, level, upgradeCost) },
                                        )
                                    } else {
                                        Text("MAXED", style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
                }
            }

            item {
                Spacer(Modifier.height(14.dp))
                GameSectionStrip(title = "UPCOMING WORLD REGIONS (4)", accent = MaritimeCyan, trailing = "EXPANSION")
                HorizontalDivider(color = MaritimeCyan.copy(alpha = 0.3f))
            }
            itemsIndexed(WorldRegion.entries.filterNot { it.unlocked }, key = { _, r -> r.name }) { idx, region ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (idx % 2 == 1) Color(0xFF09101C) else Color(0xFF060B15))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${region.displayName.uppercase(Locale.US)}  (${region.code})", style = MonoMedium.copy(color = InkWhite.copy(alpha = 0.72f), fontWeight = FontWeight.Bold, fontSize = 12.sp))
                        Text(region.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = InkMuted, fontSize = 11.sp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Coming soon", tint = InkMuted, modifier = Modifier.size(14.dp))
                        Text("SOON", style = MonoSmall.copy(color = InkMuted, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                    }
                }
                HorizontalDivider(color = HairlineBorder.copy(alpha = 0.45f))
            }
        } else {
            // === ROUTES TAB ===
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF070D19))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GameActionButton(
                        text = "Open New Route",
                        sublabel = "PREVIEW PROFIT, FUEL & RELAY WARNINGS",
                        icon = Icons.Rounded.Add,
                        accent = SignalEmerald,
                        contentColor = InkDark,
                        testTagName = "open_new_route_button",
                        onClick = {
                            routeDialogOrigin = null
                            showOpenRouteDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = routeSearch,
                            onValueChange = { routeSearch = it },
                            placeholder = { Text("Filter routes (RTM, HAM...)", style = MonoSmall.copy(color = InkMuted, fontSize = 10.sp)) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InkMuted, modifier = Modifier.size(16.dp)) },
                            trailingIcon = {
                                if (routeSearch.isNotEmpty()) {
                                    IconButton(onClick = { routeSearch = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = InkMuted, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            textStyle = MonoSmall.copy(color = InkWhite, fontSize = 11.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = activeDiv.accent,
                                unfocusedBorderColor = HairlineBorder,
                                focusedContainerColor = Color(0xFF060C18),
                                unfocusedContainerColor = Color(0xFF060C18),
                            ),
                            modifier = Modifier.weight(1f).height(48.dp),
                        )
                        SortCycleChip(
                            label = routeSort.label,
                            accent = activeDiv.accent,
                            testTag = "route_sort_button",
                            onClick = {
                                val vals = RouteSort.entries
                                routeSort = vals[(vals.indexOf(routeSort) + 1) % vals.size]
                            },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        RouteModeFilter.entries.forEach { mf ->
                            val sel = mf == routeModeFilter
                            FilterChipPill(
                                label = mf.label,
                                selected = sel,
                                accent = mf.mode?.accent ?: activeDiv.accent,
                                onClick = { routeModeFilter = mf },
                            )
                        }
                    }
                }
                GameSectionStrip(
                    title = "ACTIVE CORRIDORS (${filteredRoutes.size})",
                    accent = activeDiv.accent,
                    trailing = "TAP TO MANAGE",
                )
                HorizontalDivider(color = activeDiv.accent.copy(alpha = 0.3f))
            }

            if (filteredRoutes.isEmpty()) {
                item {
                    EmptyManageState(
                        icon = Icons.Rounded.AltRoute,
                        title = if (uiState.openedRoutes.isEmpty()) "No corridors opened yet" else "No routes match filter",
                        body = if (uiState.openedRoutes.isEmpty()) {
                            "Open a route from any unlocked hub to unlock steady cargo demand."
                        } else {
                            "Adjust mode filter or search text to view your routes."
                        },
                        actionLabel = if (uiState.openedRoutes.isEmpty()) "Open First Route" else "Reset Filters",
                        accent = activeDiv.accent,
                        onAction = {
                            if (uiState.openedRoutes.isEmpty()) {
                                showOpenRouteDialog = true
                            } else {
                                routeSearch = ""
                                routeModeFilter = RouteModeFilter.ALL
                            }
                        },
                    )
                }
            } else {
                itemsIndexed(filteredRoutes, key = { _, rt -> rt.id }) { idx, route ->
                    val oHub = WorldCatalog.hubsByCode[route.originCode]
                    val dHub = WorldCatalog.hubsByCode[route.destCode]
                    val sharedCargo = WorldCatalog.allowedCargoBetween(route.originCode, route.destCode)
                    val activeOnRoute = uiState.fleet.count { u ->
                        val a = u.assignment
                        u.mode == route.mode && a != null && (
                            (a.originCode == route.originCode && a.destCode == route.destCode) ||
                                (a.originCode == route.destCode && a.destCode == route.originCode)
                            )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (idx % 2 == 1) Color(0xFF0A1220) else Color(0xFF070C17))
                            .clickable { inspectedRoute = route }
                            .padding(vertical = 12.dp)
                            .padding(end = 14.dp)
                            .testTag("route_row_${route.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.width(4.dp).height(66.dp).background(route.mode.accent))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        imageVector = when (route.mode) {
                                            TransportMode.ROAD -> Icons.Rounded.LocalShipping
                                            TransportMode.SEA -> Icons.Rounded.DirectionsBoat
                                            TransportMode.AIR -> Icons.Rounded.AirplanemodeActive
                                        },
                                        contentDescription = route.mode.shortLabel,
                                        tint = route.mode.accent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text("${route.originCode} ↔ ${route.destCode}", style = MonoLarge.copy(color = InkWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold))
                                    Text(
                                        text = route.mode.shortLabel,
                                        style = MonoSmall.copy(color = route.mode.accent, fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(route.mode.accent.copy(alpha = 0.16f)).padding(horizontal = 5.dp, vertical = 2.dp),
                                    )
                                    if (activeOnRoute > 0) {
                                        Text(
                                            text = "$activeOnRoute LIVE",
                                            style = MonoSmall.copy(color = InkDark, fontSize = 7.5.sp, fontWeight = FontWeight.Bold),
                                            modifier = Modifier.clip(RoundedCornerShape(3.dp)).background(SignalEmerald).padding(horizontal = 4.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                                Text("${route.dailyDemandTons}t/day", style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 11.sp))
                            }
                            Text(
                                text = "${oHub?.name ?: route.originCode} ↔ ${dHub?.name ?: route.destCode}  •  ${route.distanceKm.toInt()} km  •  Dem ${route.demandScore}/100  •  Day ${route.openedDay}",
                                style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 10.sp),
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                sharedCargo.forEach { CargoMiniTag(it.shortCargoLabel(), allowed = true) }
                            }
                        }
                    }
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
                }
            }
        }
    }

    // === Hub Detail & Upgrade Dialog ===
    inspectedHub?.let { hub ->
        HubDetailUpgradeDialog(
            hub = hub,
            uiState = uiState,
            onRequestUnlock = {
                pendingSpend = PendingHubSpend.BuyHub(hub)
                inspectedHub = null
            },
            onRequestUpgrade = { lv, cost ->
                pendingSpend = PendingHubSpend.UpgradeHub(hub, lv, cost)
            },
            onQuickOpenRoute = {
                inspectedHub = null
                routeDialogOrigin = hub.code
                showOpenRouteDialog = true
            },
            onDismiss = { inspectedHub = null },
        )
    }

    // === Route Management Dialog ===
    inspectedRoute?.let { route ->
        RouteDetailDialog(
            route = route,
            uiState = uiState,
            onDispatch = {
                inspectedRoute = null
                onGoToDispatch(route.mode)
            },
            onInspectRelay = { relay ->
                inspectedRoute = null
                inspectedHub = relay
            },
            onRequestClose = { refund ->
                inspectedRoute = null
                pendingSpend = PendingHubSpend.CloseRoute(route, refund)
            },
            onDismiss = { inspectedRoute = null },
        )
    }

    // === Open New Route Planner ===
    if (showOpenRouteDialog) {
        OpenRouteDialog(
            uiState = uiState,
            initialOriginCode = routeDialogOrigin,
            onRequestConfirm = { origin, dest, mode, detail ->
                pendingSpend = PendingHubSpend.OpenRoute(
                    originCode = origin,
                    destCode = dest,
                    mode = mode,
                    cost = detail.route.purchaseCost,
                    distanceKm = detail.route.distanceKm,
                    estNet = detail.estimatedNetProfit,
                    warningText = detail.distanceWarningText,
                )
                showOpenRouteDialog = false
            },
            onDismiss = { showOpenRouteDialog = false },
        )
    }

    // === Unified Financial Confirmation Modal for ALL Hub & Route Spending ===
    pendingSpend?.let { action ->
        when (action) {
            is PendingHubSpend.BuyHub -> {
                val h = action.hub
                ConfirmSpendDialog(
                    title = "Purchase Hub",
                    subtitle = "${h.name} (${h.code}), ${h.country}",
                    confirmLabel = "Buy Hub",
                    accent = HighwayAmber,
                    icon = Icons.Rounded.Hub,
                    cashDelta = -h.unlockCost,
                    currentCash = uiState.cash,
                    goldDelta = 10,
                    currentGold = uiState.gold,
                    details = listOf(
                        SpendDetailLine("Tier", "${h.terminalTier} (Max Lv ${h.maxLevel})", HighwayAmber),
                        SpendDetailLine("Demand Rating", "${h.demandRating}/100", SignalEmerald),
                        SpendDetailLine("Handling Fee", "$${h.handlingFee.toInt()} / load", InkWhite),
                        SpendDetailLine("Bonus", "+10 Gold & +180 XP", Color(0xFFFFDF7A)),
                    ),
                    onConfirm = {
                        pendingSpend = null
                        onUnlockHub(h)
                    },
                    onDismiss = { pendingSpend = null },
                    confirmTestTag = "confirm_buy_hub_yes",
                )
            }

            is PendingHubSpend.UpgradeHub -> {
                val h = action.hub
                val nextLv = action.currentLevel + 1
                ConfirmSpendDialog(
                    title = "Upgrade Terminal",
                    subtitle = "${h.name} (${h.code}) • Level ${action.currentLevel} → $nextLv",
                    confirmLabel = "Upgrade Lv $nextLv",
                    accent = SignalEmerald,
                    icon = Icons.Rounded.Upgrade,
                    cashDelta = -action.cost,
                    currentCash = uiState.cash,
                    goldDelta = 5,
                    currentGold = uiState.gold,
                    details = listOf(
                        SpendDetailLine("Demand", "${WorldCatalog.effectiveDemand(h, action.currentLevel)} → ${WorldCatalog.effectiveDemand(h, nextLv)}", SignalEmerald),
                        SpendDetailLine("Congestion", "${WorldCatalog.effectiveCongestion(h, action.currentLevel)}% → ${WorldCatalog.effectiveCongestion(h, nextLv)}%", MaritimeCyan),
                        SpendDetailLine("Handling Fee", "$${WorldCatalog.effectiveHandlingFee(h, action.currentLevel).toInt()} → $${WorldCatalog.effectiveHandlingFee(h, nextLv).toInt()}", InkWhite),
                        SpendDetailLine("Reward", "+5 Gold & +120 XP", Color(0xFFFFDF7A)),
                    ),
                    onConfirm = {
                        pendingSpend = null
                        onUpgradeHub(h)
                        if (inspectedHub?.code == h.code) inspectedHub = null
                    },
                    onDismiss = { pendingSpend = null },
                    confirmTestTag = "confirm_upgrade_hub_yes",
                )
            }

            is PendingHubSpend.OpenRoute -> {
                ConfirmSpendDialog(
                    title = "Open Corridor",
                    subtitle = "${action.originCode} ↔ ${action.destCode} (${action.mode.shortLabel})",
                    confirmLabel = if (action.warningText != null) "Open Anyway" else "Open Route",
                    accent = if (action.warningText != null) HighwayAmber else SignalEmerald,
                    icon = Icons.Rounded.AltRoute,
                    cashDelta = -action.cost,
                    currentCash = uiState.cash,
                    details = listOf(
                        SpendDetailLine("Distance", "${action.distanceKm.toInt()} km", InkWhite),
                        SpendDetailLine("Est. Profit / Trip", "+$${formatCompact(action.estNet)}", SignalEmerald),
                        SpendDetailLine("Bonus", "+80 XP & 2 new loads", MaritimeCyan),
                    ),
                    warningText = action.warningText,
                    onConfirm = {
                        pendingSpend = null
                        onOpenRoute(action.originCode, action.destCode, action.mode)
                    },
                    onDismiss = { pendingSpend = null },
                    confirmTestTag = "confirm_open_route_yes",
                )
            }

            is PendingHubSpend.CloseRoute -> {
                val r = action.route
                ConfirmSpendDialog(
                    title = "Close Route",
                    subtitle = "${r.originCode} ↔ ${r.destCode} (${r.mode.shortLabel})",
                    confirmLabel = "Close Route",
                    accent = CriticalCoral,
                    icon = Icons.Rounded.DeleteOutline,
                    cashDelta = action.refund,
                    currentCash = uiState.cash,
                    details = listOf(
                        SpendDetailLine("Original Fee", "$${formatCompact(r.purchaseCost)}", InkSecondary),
                        SpendDetailLine("45% Slot Refund", "+$${formatCompact(action.refund)}", SignalEmerald),
                    ),
                    warningText = "Spot loads tied to this corridor will stop prioritizing this pair. Vehicles already en route finish normally.",
                    onConfirm = {
                        pendingSpend = null
                        onCloseRoute(r.id)
                    },
                    onDismiss = { pendingSpend = null },
                    confirmTestTag = "confirm_close_route_yes",
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HubDetailUpgradeDialog(
    hub: Hub,
    uiState: MeridianUiState,
    onRequestUnlock: () -> Unit,
    onRequestUpgrade: (currentLevel: Int, cost: Double) -> Unit,
    onQuickOpenRoute: () -> Unit,
    onDismiss: () -> Unit,
) {
    val unlocked = hub.code in uiState.unlockedHubCodes
    val level = uiState.hubLevelOf(hub.code)
    val effDemand = WorldCatalog.effectiveDemand(hub, level)
    val effFee = WorldCatalog.effectiveHandlingFee(hub, level)
    val effCong = WorldCatalog.effectiveCongestion(hub, level)
    val nextCost = WorldCatalog.upgradeCostForHub(hub, level)
    val canUpgrade = unlocked && level < hub.maxLevel && uiState.cash >= nextCost
    val canBuy = !unlocked && uiState.cash >= hub.unlockCost
    val connectedRoutes = uiState.openedRoutes.filter { it.originCode == hub.code || it.destCode == hub.code }
    val stationedUnits = uiState.fleet.filter { it.currentHubCode == hub.code }

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        com.example.ui.components.AnimatedModalCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF070E1B))
                    .border(1.5.dp, if (unlocked) SignalEmerald.copy(alpha = 0.65f) else StrongBorder, RoundedCornerShape(18.dp)),
            ) {
            Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
                MeridianAsyncImage(
                    modelRes = R.drawable.img_terminal_hub_1798665311660,
                    contentDescription = hub.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(0.0f to Color(0x44060B15), 1.0f to Color(0xFF070E1B))))
                IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkWhite)
                }
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text("${hub.terminalTier.uppercase(Locale.US)}  •  MAX LV ${hub.maxLevel}", style = MonoSmall.copy(color = if (hub.maxLevel >= 5) HighwayAmber else SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.sp))
                    Text("${hub.name} (${hub.code})", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = InkWhite)
                }
            }

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(hub.demandProfileNote, style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.5.sp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    IntelMiniStat("LEVEL", if (unlocked) "LV $level/${hub.maxLevel}" else "LOCKED", if (unlocked) SignalEmerald else HighwayAmber)
                    IntelMiniStat("DEMAND", "$effDemand/100", SignalEmerald)
                    IntelMiniStat("FEE", "$${effFee.toInt()}", InkWhite)
                    IntelMiniStat("CONG.", "$effCong%", HighwayAmber)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ObsidianCanvas)
                        .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Connected Routes: ${connectedRoutes.size}", style = MonoSmall.copy(color = MaritimeCyan, fontSize = 9.5.sp, fontWeight = FontWeight.Bold))
                    Text("Stationed Units: ${stationedUnits.size}", style = MonoSmall.copy(color = InkWhite, fontSize = 9.5.sp, fontWeight = FontWeight.Bold))
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    hub.allowedCargo.forEach { CargoMiniTag(it.shortCargoLabel(), allowed = true) }
                    hub.restrictedCargo.forEach { CargoMiniTag("NO ${it.shortCargoLabel()}", allowed = false) }
                }
                if (unlocked) {
                    GameSteelButton(
                        text = "Open Route From ${hub.code}",
                        icon = Icons.Rounded.AltRoute,
                        accent = MaritimeCyan,
                        onClick = onQuickOpenRoute,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (unlocked && level < hub.maxLevel) {
                    Text(
                        text = "Next Lv ${level + 1}: Demand → ${WorldCatalog.effectiveDemand(hub, level + 1)}  •  Cong → ${WorldCatalog.effectiveCongestion(hub, level + 1)}%  •  Fee → $${WorldCatalog.effectiveHandlingFee(hub, level + 1).toInt()}",
                        style = MonoSmall.copy(color = SignalEmerald, fontSize = 9.2.sp),
                    )
                    GameActionButton(
                        text = "Upgrade To Level ${level + 1}",
                        sublabel = "COST $${formatCompact(nextCost)}",
                        icon = Icons.Rounded.Upgrade,
                        accent = if (canUpgrade) SignalEmerald else Color(0xFF334A70),
                        contentColor = InkDark,
                        enabled = canUpgrade,
                        testTagName = "modal_upgrade_hub_button",
                        onClick = { onRequestUpgrade(level, nextCost) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else if (unlocked) {
                    Text("Terminal is at maximum prestige level.", style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 10.sp))
                } else {
                    GameActionButton(
                        text = "Purchase Hub",
                        sublabel = "$${formatCompact(hub.unlockCost)}",
                        icon = Icons.Rounded.Lock,
                        accent = if (canBuy) HighwayAmber else Color(0xFF334A70),
                        contentColor = InkDark,
                        enabled = canBuy,
                        testTagName = "modal_buy_hub_button",
                        onClick = onRequestUnlock,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RouteDetailDialog(
    route: OpenedRoute,
    uiState: MeridianUiState,
    onDispatch: () -> Unit,
    onInspectRelay: (Hub) -> Unit,
    onRequestClose: (refund: Double) -> Unit,
    onDismiss: () -> Unit,
) {
    val detail = remember(route, uiState.dieselPrice, uiState.jetFuelPrice, uiState.hubLevels) {
        WorldCatalog.calculateRouteDetail(route.originCode, route.destCode, route.mode, uiState.dieselPrice, uiState.jetFuelPrice, uiState.hubLevels)
    }
    val refund = (route.purchaseCost * 0.45).roundToInt().toDouble()
    val unitsRunning = uiState.fleet.filter { u ->
        val a = u.assignment
        u.mode == route.mode && a != null && (
            (a.originCode == route.originCode && a.destCode == route.destCode) ||
                (a.originCode == route.destCode && a.destCode == route.originCode)
            )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        com.example.ui.components.AnimatedModalCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF070E1B))
                    .border(1.5.dp, route.mode.accent.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
            ) {
            Box(modifier = Modifier.fillMaxWidth().height(114.dp)) {
                MeridianAsyncImage(
                    modelRes = R.drawable.img_route_corridor_1798665311464,
                    contentDescription = "Route corridor details",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(0.0f to Color(0x44060B15), 1.0f to Color(0xFF070E1B))))
                IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkWhite)
                }
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("${route.mode.shortLabel} CORRIDOR  •  OPENED DAY ${route.openedDay}", style = MonoSmall.copy(color = route.mode.accent, fontWeight = FontWeight.Bold, fontSize = 9.sp))
                    Text("${route.originCode} ↔ ${route.destCode}", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = InkWhite)
                }
            }

            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (detail != null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        IntelMiniStat("DIST", "${route.distanceKm.toInt()} km", InkWhite)
                        IntelMiniStat("DEMAND", "${route.dailyDemandTons}t/d", SignalEmerald)
                        IntelMiniStat("TIME", "${String.format(Locale.US, "%.1f", detail.estimatedHours)}h", MaritimeCyan)
                        IntelMiniStat("NET/TRIP", "+$${formatCompact(detail.estimatedNetProfit)}", SignalEmerald)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Est. Fuel: $${formatCompact(detail.estimatedFuelCost)}  •  Port Fees: $${formatCompact(detail.handlingFees)}", style = MonoSmall.copy(color = InkMuted, fontSize = 9.2.sp))
                        Text("${unitsRunning.size} LIVE", style = MonoSmall.copy(color = if (unitsRunning.isNotEmpty()) SignalEmerald else InkMuted, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                    }
                    if (detail.isLongDistanceWarning && detail.distanceWarningText != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(HighwayAmber.copy(alpha = 0.14f))
                                .border(1.dp, HighwayAmber.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = HighwayAmber, modifier = Modifier.size(15.dp))
                                Text(detail.distanceWarningText, style = MaterialTheme.typography.bodySmall.copy(color = HighwayAmber, fontSize = 10.sp))
                            }
                            detail.recommendedRelayHub?.let { relay ->
                                GameSteelButton(
                                    text = "Inspect Relay Hub: ${relay.code}",
                                    accent = HighwayAmber,
                                    onClick = { onInspectRelay(relay) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        detail.sharedCargo.forEach { CargoMiniTag(it.shortCargoLabel(), allowed = true) }
                    }
                }

                if (route.mode != TransportMode.AIR) {
                    GameActionButton(
                        text = "Dispatch Load On Route",
                        icon = Icons.Rounded.PlayArrow,
                        accent = route.mode.accent,
                        contentColor = InkDark,
                        onClick = onDispatch,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Text(
                        text = "Air scheduling for this corridor will open in a future update.",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 9.5.sp),
                    )
                }

                GameSteelButton(
                    text = "Close Route (+$${formatCompact(refund)} Refund)",
                    icon = Icons.Rounded.DeleteOutline,
                    accent = CriticalCoral,
                    onClick = { onRequestClose(refund) },
                    testTagName = "route_detail_close_button",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        }
    }
}

@Composable
private fun HubSubTabButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else Color(0xFF0E1A2E))
            .border(if (selected) 1.5.dp else 1.dp, if (selected) accent else HairlineBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 8.dp)
            .testTag(testTagName),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) accent else InkSecondary, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MonoSmall.copy(color = if (selected) accent else InkWhite, fontWeight = FontWeight.Bold, fontSize = 10.sp), maxLines = 1)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OpenRouteDialog(
    uiState: MeridianUiState,
    initialOriginCode: String? = null,
    onRequestConfirm: (originCode: String, destCode: String, mode: TransportMode, detail: com.example.game.RouteQuoteDetail) -> Unit,
    onDismiss: () -> Unit,
) {
    val ownedHubs = remember(uiState.unlockedHubCodes) {
        WorldCatalog.activeRegionHubs.filter { it.code in uiState.unlockedHubCodes }
    }
    var originCode by remember {
        mutableStateOf(initialOriginCode?.takeIf { it in uiState.unlockedHubCodes } ?: ownedHubs.firstOrNull()?.code ?: uiState.hqHubCode)
    }
    var destSearch by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(uiState.activeDivision) }

    val originHub = WorldCatalog.hubsByCode[originCode] ?: WorldCatalog.activeRegionHubs.first()
    if ((mode == TransportMode.SEA && !originHub.supportsSea) || (mode == TransportMode.AIR && !originHub.supportsAir)) {
        mode = TransportMode.ROAD
    }
    val destCandidates = remember(originCode, mode, destSearch) {
        WorldCatalog.activeRegionHubs
            .filter { d ->
                d.code != originCode &&
                    WorldCatalog.calculateRouteQuote(originCode, d.code, mode) != null &&
                    (destSearch.isBlank() ||
                        d.code.contains(destSearch, true) ||
                        d.name.contains(destSearch, true) ||
                        d.country.contains(destSearch, true))
            }
            .sortedBy { WorldCatalog.distanceKm(originCode, it.code) }
    }
    var destCode by remember {
        mutableStateOf(destCandidates.firstOrNull()?.code ?: "HAM")
    }
    if (destCandidates.isNotEmpty() && destCandidates.none { it.code == destCode }) {
        destCode = destCandidates.first().code
    }

    val detail = remember(originCode, destCode, mode, uiState.dieselPrice, uiState.jetFuelPrice, uiState.hubLevels) {
        WorldCatalog.calculateRouteDetail(originCode, destCode, mode, uiState.dieselPrice, uiState.jetFuelPrice, uiState.hubLevels)
    }
    val quote = detail?.route
    val alreadyOpen = remember(uiState.openedRoutes, originCode, destCode, mode) {
        uiState.openedRoutes.any { rt ->
            rt.mode == mode && ((rt.originCode == originCode && rt.destCode == destCode) || (rt.originCode == destCode && rt.destCode == originCode))
        }
    }
    val canOpen = detail != null && quote != null && !alreadyOpen && uiState.cash >= quote.purchaseCost

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        com.example.ui.components.AnimatedModalCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF070E1B))
                    .border(1.5.dp, StrongBorder, RoundedCornerShape(18.dp)),
            ) {
            Box(modifier = Modifier.fillMaxWidth().height(112.dp)) {
                MeridianAsyncImage(
                    modelRes = R.drawable.img_route_corridor_1798665311464,
                    contentDescription = "Route corridor planner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(0.0f to Color(0x44060B15), 1.0f to Color(0xFF070E1B))))
                IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = InkWhite)
                }
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("CORRIDOR DISPATCH DESK", style = MonoSmall.copy(color = mode.accent, fontWeight = FontWeight.Bold, fontSize = 9.sp))
                    Text("Open New Route", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkWhite)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ORIGIN (OWNED HUB)", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ownedHubs.forEach { hub ->
                            val active = hub.code == originCode
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) SignalEmerald.copy(alpha = 0.2f) else Color(0xFF0F1C33))
                                    .border(1.dp, if (active) SignalEmerald else HairlineBorder, RoundedCornerShape(8.dp))
                                    .clickable { originCode = hub.code }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(hub.code, style = MonoSmall.copy(color = if (active) SignalEmerald else InkWhite, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TransportMode.entries.forEach { m ->
                        val supported = when (m) {
                            TransportMode.ROAD -> true
                            TransportMode.SEA -> originHub.supportsSea
                            TransportMode.AIR -> originHub.supportsAir
                        }
                        val active = mode == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active && supported) m.accent.copy(alpha = 0.22f) else Color(0xFF0F1C33))
                                .border(1.dp, if (active && supported) m.accent else HairlineBorder, RoundedCornerShape(8.dp))
                                .clickable(enabled = supported) { mode = m }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(m.shortLabel, style = MonoSmall.copy(color = if (supported) (if (active) m.accent else InkWhite) else InkMuted, fontWeight = FontWeight.Bold, fontSize = 10.sp))
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "DESTINATION (${destCandidates.size} ${mode.shortLabel} MATCHES • NEAREST FIRST)",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    )
                    OutlinedTextField(
                        value = destSearch,
                        onValueChange = { destSearch = it },
                        placeholder = { Text("Search city, country or code...", style = MonoSmall.copy(color = InkMuted, fontSize = 9.5.sp)) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = InkMuted, modifier = Modifier.size(15.dp)) },
                        trailingIcon = {
                            if (destSearch.isNotEmpty()) {
                                IconButton(onClick = { destSearch = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear destination search", tint = InkMuted, modifier = Modifier.size(15.dp))
                                }
                            }
                        },
                        singleLine = true,
                        textStyle = MonoSmall.copy(color = InkWhite, fontSize = 10.5.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = mode.accent,
                            unfocusedBorderColor = HairlineBorder,
                            focusedContainerColor = Color(0xFF060C18),
                            unfocusedContainerColor = Color(0xFF060C18),
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    )
                    if (destCandidates.isEmpty()) {
                        Text(
                            text = "No ${mode.shortLabel} destinations match \"$destSearch\" from $originCode.",
                            style = MonoSmall.copy(color = InkMuted, fontSize = 10.sp),
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            destCandidates.forEach { d ->
                                val active = d.code == destCode
                                val dist = WorldCatalog.distanceKm(originCode, d.code).roundToInt()
                                Column(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) mode.accent.copy(alpha = 0.24f) else Color(0xFF0F1C33))
                                        .border(1.dp, if (active) mode.accent else HairlineBorder, RoundedCornerShape(8.dp))
                                        .clickable { destCode = d.code }
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(d.code, style = MonoSmall.copy(color = if (active) mode.accent else InkWhite, fontWeight = FontWeight.Bold, fontSize = 10.5.sp))
                                    Text("${d.name} · ${dist}km", style = MonoSmall.copy(color = InkSecondary, fontSize = 8.sp), maxLines = 1)
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF060C16))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp))
                        .padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    if (detail != null && quote != null) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${quote.distanceKm.toInt()} km  •  ${quote.dailyDemandTons}t/day", style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold))
                            Text(
                                text = if (alreadyOpen) "ALREADY OPEN" else "$${formatCompact(quote.purchaseCost)}",
                                style = MonoSmall.copy(
                                    color = if (alreadyOpen) HighwayAmber else if (uiState.cash >= quote.purchaseCost) SignalEmerald else CriticalCoral,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            IntelMiniStat("EST. TIME", "${String.format(Locale.US, "%.1f", detail.estimatedHours)}h", InkWhite)
                            IntelMiniStat("FUEL", "$${formatCompact(detail.estimatedFuelCost)}", CriticalCoral)
                            IntelMiniStat("FEES", "$${formatCompact(detail.handlingFees)}", HighwayAmber)
                            IntelMiniStat("NET/TRIP", "+$${formatCompact(detail.estimatedNetProfit)}", SignalEmerald)
                        }
                        if (detail.isLongDistanceWarning && detail.distanceWarningText != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(HighwayAmber.copy(alpha = 0.14f))
                                    .border(1.dp, HighwayAmber.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = "Long route warning", tint = HighwayAmber, modifier = Modifier.size(16.dp))
                                Text(detail.distanceWarningText, style = MaterialTheme.typography.bodySmall.copy(color = HighwayAmber, fontSize = 10.sp))
                            }
                        }
                        Text("ELIGIBLE CARGO (DEMAND ${quote.demandScore}/100)", style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            detail.sharedCargo.forEach { CargoMiniTag(it.shortCargoLabel(), allowed = true) }
                        }
                    } else {
                        Text("${mode.shortLabel} unavailable between $originCode and $destCode.", style = MonoSmall.copy(color = CriticalCoral, fontSize = 10.sp))
                    }
                }

                GameActionButton(
                    text = if (alreadyOpen) "Already Opened" else "Review & Open Route",
                    sublabel = quote?.takeIf { !alreadyOpen }?.let { "FEE $${formatCompact(it.purchaseCost)}" },
                    icon = Icons.Rounded.AltRoute,
                    accent = if (canOpen) (if (detail?.isLongDistanceWarning == true) HighwayAmber else SignalEmerald) else Color(0xFF334A70),
                    contentColor = InkDark,
                    enabled = canOpen,
                    testTagName = "confirm_open_route_button",
                    onClick = { detail?.let { onRequestConfirm(originCode, destCode, mode, it) } },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        }
    }
}

@Composable
private fun HubKpi(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, style = MonoSmall.copy(color = InkMuted, fontSize = 8.2.sp, letterSpacing = 0.5.sp))
        Text(value, style = MonoMedium.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 12.5.sp))
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else Color(0xFF0F1B30))
            .border(1.dp, if (selected) accent else HairlineBorder, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MonoSmall.copy(
                color = if (selected) accent else InkWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
            ),
        )
    }
}

@Composable
private fun SortCycleChip(
    label: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0xFF14243D))
            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Icon(Icons.Rounded.SwapVert, contentDescription = "Sort", tint = accent, modifier = Modifier.size(14.dp))
        Text(label, style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 9.sp))
    }
}

@Composable
private fun EmptyManageState(
    icon: ImageVector,
    title: String,
    body: String,
    actionLabel: String,
    accent: Color,
    onAction: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = InkMuted, modifier = Modifier.size(36.dp))
        Text(title, fontFamily = SpaceGroteskFont, color = InkWhite, fontWeight = FontWeight.Bold)
        Text(body, style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary))
        Spacer(Modifier.height(4.dp))
        GameSteelButton(text = actionLabel, accent = accent, onClick = onAction)
    }
}
