package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameTab
import com.example.game.MeridianViewModel
import com.example.game.TransportMode
import androidx.compose.foundation.border
import com.example.ui.components.RealtimeButtonGuideBar
import com.example.ui.components.TelemetryTopHud
import com.example.ui.components.VehicleGpsInspector
import com.example.ui.components.WelcomeCommanderDialog
import com.example.ui.screens.CompanyProfileScreen
import com.example.ui.screens.ContractsScreen
import com.example.ui.screens.DealershipScreen
import com.example.ui.screens.DispatchContractDialog
import com.example.ui.screens.DispatchMapScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.FleetScreen
import com.example.ui.screens.HubsScreen
import com.example.ui.screens.ResetCareerDialog
import com.example.ui.screens.SetupWizardScreen
import com.example.ui.screens.SplashWelcomeScreen
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SlateSurface

@Composable
fun MeridianApp(
    viewModel: MeridianViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    var locateUnitRequest by remember { mutableStateOf<Pair<String, Long>?>(null) }

    LaunchedEffect(uiState.lastToast) {
        val msg = uiState.lastToast
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    BackHandler(
        enabled = uiState.gpsInspectorUnitId != null ||
            uiState.showProfileSheet ||
            uiState.selectedContractForDispatch != null ||
            uiState.showShopSheet ||
            uiState.showResetConfirm ||
            uiState.activeTab != GameTab.MAP,
    ) {
        when {
            uiState.gpsInspectorUnitId != null -> viewModel.openGpsInspector(null)
            uiState.showProfileSheet -> viewModel.setShowProfileSheet(false)
            uiState.selectedContractForDispatch != null -> viewModel.openDispatchSheet(null)
            uiState.showShopSheet -> viewModel.setShowShopSheet(false)
            uiState.showResetConfirm -> viewModel.setShowResetConfirm(false)
            else -> viewModel.selectTab(GameTab.MAP)
        }
    }

    if (uiState.showWelcomeScreen) {
        SplashWelcomeScreen(
            uiState = uiState,
            onContinue = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.continueExistingCompany()
            },
            onStartNewCompanyWizard = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.openSetupWizard()
            },
        )
        return
    }

    if (uiState.showSetupWizard) {
        SetupWizardScreen(
            onComplete = { name, region, hq, dest, mode, template ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.completeSetupWizard(name, region, hq, dest, mode, template)
            },
            onCancel = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.cancelSetupWizard()
            },
        )
        return
    }

    Scaffold(
        containerColor = ObsidianCanvas,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TelemetryTopHud(
                uiState = uiState,
                onOpenProfile = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.setShowProfileSheet(true)
                },
            )
        },
        bottomBar = {
            val highlightedTab = when (uiState.guideStepIndex) {
                0 -> GameTab.MAP
                1 -> if (uiState.activeDivision == TransportMode.AIR) GameTab.FLEET else GameTab.CONTRACTS
                2 -> GameTab.FLEET
                3 -> GameTab.HUBS
                4 -> GameTab.FINANCE
                else -> null
            }
            MeridianBottomBar(
                activeTab = uiState.activeTab,
                activeDivision = uiState.activeDivision,
                activeAccent = uiState.activeDivision.accent,
                fleetAlertCount = uiState.alertUnitsCount,
                highlightedTab = highlightedTab,
                onTabSelected = { tab ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.selectTab(tab)
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Crossfade(
                targetState = uiState.activeTab,
                label = "meridian_tabs",
            ) { tab ->
                when (tab) {
                    GameTab.MAP -> DispatchMapScreen(
                        uiState = uiState,
                        onSelectUnit = viewModel::selectUnit,
                        onInspectUnit = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.openGpsInspector(id)
                        },
                        onRepairUnit = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.repairUnit(id)
                        },
                        onGoToContracts = { viewModel.selectTab(GameTab.CONTRACTS) },
                        onOpenShop = { viewModel.setShowShopSheet(true) },
                        locateUnitRequest = locateUnitRequest,
                    )
                    GameTab.CONTRACTS -> ContractsScreen(
                        uiState = uiState,
                        onSelectContract = viewModel::openDispatchSheet,
                        onRefreshBoard = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.refreshDispatchBoard(uiState.activeDivision)
                        },
                        onGoToMap = { viewModel.selectTab(GameTab.MAP) },
                    )
                    GameTab.FLEET -> FleetScreen(
                        uiState = uiState,
                        onRepairUnit = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.repairUnit(id)
                        },
                        onCheckA = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.performCheckA(id)
                        },
                        onCheckD = { id, useGold ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.performCheckD(id, useGold)
                        },
                        onSellUnit = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.sellUnit(id)
                        },
                        onUpdateLivery = { id, livIdx ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updateUnitLivery(id, livIdx)
                        },
                        onUpdateCargoConfig = { id, cfg ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.updateUnitCargoConfig(id, cfg)
                        },
                        onRestDriver = viewModel::restDriver,
                        onInspectGps = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.openGpsInspector(id)
                        },
                        onGoToContracts = { viewModel.selectTab(GameTab.CONTRACTS) },
                        onOpenShop = { viewModel.setShowShopSheet(true) },
                    )
                    GameTab.HUBS -> HubsScreen(
                        uiState = uiState,
                        onUnlockHub = { hub ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.unlockHub(hub)
                        },
                        onUpgradeHub = { hub ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.upgradeHub(hub)
                        },
                        onOpenRoute = { origin, dest, mode ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.openRoute(origin, dest, mode)
                        },
                        onCloseRoute = { routeId ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.closeRoute(routeId)
                        },
                        onGoToDispatch = { mode ->
                            if (mode != TransportMode.AIR) {
                                viewModel.setActiveDivision(mode)
                                viewModel.selectTab(GameTab.CONTRACTS)
                            } else {
                                viewModel.selectTab(GameTab.MAP)
                            }
                        },
                    )
                    GameTab.FINANCE -> FinanceScreen(
                        uiState = uiState,
                        onTakeLoan = { amt ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.takeLoan(amt)
                        },
                        onRepayLoan = { amt ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.repayLoan(amt)
                        },
                        onRequestReset = { viewModel.setShowResetConfirm(true) },
                    )
                }
            }

            // Real-time floating button guide pinned above bottom bar
            if (!uiState.showWelcomeOverlay && uiState.guideStepIndex >= 0) {
                RealtimeButtonGuideBar(
                    stepIndex = uiState.guideStepIndex,
                    onNext = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.advanceGuideStep()
                    },
                    onSkip = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.skipGuide()
                    },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }

    // Active Overlays
    uiState.selectedContractForDispatch?.let { contract ->
        DispatchContractDialog(
            contract = contract,
            uiState = uiState,
            onAssign = { unit ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.dispatchUnit(unit.id, contract)
            },
            onOpenShop = { viewModel.setShowShopSheet(true) },
            onDismiss = { viewModel.openDispatchSheet(null) },
        )
    }

    if (uiState.showShopSheet) {
        DealershipScreen(
            uiState = uiState,
            onSelectManufacturer = { brandId ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.selectManufacturer(brandId)
            },
            onBuyCash = { tpl ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.buyVehicle(tpl, financeHalf = false)
            },
            onFinanceHalf = { tpl ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.buyVehicle(tpl, financeHalf = true)
            },
            onClose = { viewModel.setShowShopSheet(false) },
        )
    }

    if (uiState.showResetConfirm) {
        ResetCareerDialog(
            onConfirm = {
                viewModel.setShowResetConfirm(false)
                viewModel.resetCareer()
            },
            onDismiss = { viewModel.setShowResetConfirm(false) },
        )
    }

    if (uiState.showWelcomeOverlay) {
        WelcomeCommanderDialog(
            uiState = uiState,
            onStartGuide = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.dismissWelcomeOverlay()
            },
            onSkip = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.skipGuide()
            },
        )
    }

    if (uiState.showProfileSheet) {
        CompanyProfileScreen(
            uiState = uiState,
            onSelectDivision = { mode ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.setActiveDivision(mode)
            },
            onToggleSound = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.toggleSound()
            },
            onReplayGuide = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.replayGuide()
            },
            onClose = { viewModel.setShowProfileSheet(false) },
        )
    }

    uiState.gpsInspectorUnitId?.let { inspectedId ->
        val inspectedUnit = uiState.fleet.firstOrNull { it.id == inspectedId }
        if (inspectedUnit != null) {
            VehicleGpsInspector(
                unit = inspectedUnit,
                soundEnabled = uiState.soundEnabled,
                currentCash = uiState.cash,
                onToggleSound = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.toggleSound()
                },
                onLocateOnMap = { unit ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.openGpsInspector(null)
                    viewModel.selectTab(GameTab.MAP)
                    viewModel.selectUnit(unit.id)
                    locateUnitRequest = unit.id to System.currentTimeMillis()
                },
                onRepair = { id ->
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.repairUnit(id)
                },
                onDismiss = { viewModel.openGpsInspector(null) },
            )
        }
    }
}

private data class NavEntry(
    val tab: GameTab,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
)

@Composable
private fun MeridianBottomBar(
    activeTab: GameTab,
    activeDivision: TransportMode,
    activeAccent: androidx.compose.ui.graphics.Color,
    fleetAlertCount: Int,
    highlightedTab: GameTab? = null,
    onTabSelected: (GameTab) -> Unit,
) {
    // Air division scheduling is deferred — keep Loads/Dispatch tab invisible for planes
    val entries = buildList {
        add(NavEntry(GameTab.MAP, Icons.Rounded.Public, Icons.Outlined.Public))
        if (activeDivision != TransportMode.AIR) {
            add(NavEntry(GameTab.CONTRACTS, Icons.Rounded.Inventory2, Icons.Outlined.Inventory2))
        }
        add(NavEntry(GameTab.FLEET, Icons.Rounded.LocalShipping, Icons.Outlined.LocalShipping))
        add(NavEntry(GameTab.HUBS, Icons.Rounded.Hub, Icons.Outlined.Hub))
        add(NavEntry(GameTab.FINANCE, Icons.Rounded.Assessment, Icons.Outlined.Assessment))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(
                        androidx.compose.ui.graphics.Color(0xE80A1426),
                        androidx.compose.ui.graphics.Color(0xFA050912),
                    ),
                ),
            ),
    ) {
        Column {
            HorizontalDivider(color = activeAccent.copy(alpha = 0.35f), thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                entries.forEach { entry ->
                    val selected = activeTab == entry.tab
                    val isGuideTarget = highlightedTab == entry.tab
                    val iconTint = if (selected) com.example.ui.theme.InkDark else if (isGuideTarget) SignalEmerald else InkMuted
                    val labelColor = if (selected) activeAccent else if (isGuideTarget) SignalEmerald else InkMuted
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (isGuideTarget) {
                                    Modifier
                                        .background(SignalEmerald.copy(alpha = 0.14f))
                                        .border(1.5.dp, SignalEmerald, RoundedCornerShape(12.dp))
                                } else Modifier,
                            )
                            .clickable { onTabSelected(entry.tab) }
                            .padding(vertical = 3.dp)
                            .testTag("nav_${entry.tab.name.lowercase()}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(width = 44.dp, height = 30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .then(
                                        if (selected) {
                                            Modifier.background(
                                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                                    listOf(
                                                        androidx.compose.ui.graphics.lerp(activeAccent, androidx.compose.ui.graphics.Color.White, 0.28f),
                                                        activeAccent,
                                                        androidx.compose.ui.graphics.lerp(activeAccent, androidx.compose.ui.graphics.Color.Black, 0.18f),
                                                    ),
                                                ),
                                            )
                                        } else {
                                            Modifier
                                        },
                                    ),
                            ) {
                                Icon(
                                    imageVector = if (selected) entry.activeIcon else entry.inactiveIcon,
                                    contentDescription = entry.tab.label,
                                    tint = iconTint,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            if (entry.tab == GameTab.FLEET && fleetAlertCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2).dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(CriticalCoral),
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = entry.tab.label.uppercase(),
                            fontFamily = com.example.ui.theme.SpaceGroteskFont,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = labelColor,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                letterSpacing = 0.5.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
