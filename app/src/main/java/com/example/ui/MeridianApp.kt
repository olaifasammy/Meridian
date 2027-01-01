package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.GameSfx
import com.example.audio.MeridianAudioManager
import com.example.game.GameTab
import com.example.game.MeridianViewModel
import com.example.game.RealRouteRepository
import com.example.game.TransportMode
import androidx.compose.foundation.border
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.example.ui.components.LivePulseDot
import com.example.ui.components.MeridianFloatingToastHost
import com.example.ui.components.RealtimeButtonGuideBar
import com.example.ui.components.TelemetryTopHud
import com.example.ui.components.VehicleGpsInspector
import com.example.ui.components.WelcomeCommanderDialog
import com.example.ui.components.directionalSlideTransform
import com.example.ui.screens.CompanyProfileScreen
import com.example.ui.components.DispatchContractDialog
import com.example.ui.screens.ContractsScreen
import com.example.ui.screens.DealershipScreen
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
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var locateUnitRequest by remember { mutableStateOf<Pair<String, Long>?>(null) }

    LaunchedEffect(Unit) {
        MeridianAudioManager.init(context)
        RealRouteRepository.init(context)
    }

    DisposableEffect(viewModel) {
        MeridianAudioManager.setOnTrackAutoAdvanced { nextTrack ->
            viewModel.selectMusicTrack(nextTrack)
        }
        RealRouteRepository.setOnRouteDistanceResolved { origin, dest, realKm ->
            viewModel.syncAssignmentRealDistance(origin, dest, realKm)
        }
        onDispose {
            MeridianAudioManager.setOnTrackAutoAdvanced(null)
            RealRouteRepository.setOnRouteDistanceResolved(null)
        }
    }

    LaunchedEffect(
        uiState.soundEnabled,
        uiState.musicEnabled,
        uiState.ambientEnabled,
        uiState.sfxEnabled,
        uiState.selectedMusicTrack,
        uiState.showWelcomeScreen,
        uiState.showSetupWizard,
    ) {
        MeridianAudioManager.updateSettings(
            soundEnabled = uiState.soundEnabled,
            musicEnabled = uiState.musicEnabled,
            ambientEnabled = uiState.ambientEnabled,
            sfxEnabled = uiState.sfxEnabled,
            musicTrack = uiState.selectedMusicTrack,
            inGameSession = !uiState.showWelcomeScreen && !uiState.showSetupWizard,
        )
    }

    LaunchedEffect(uiState.sfxEvent) {
        val ev = uiState.sfxEvent ?: return@LaunchedEffect
        MeridianAudioManager.playSfx(ev.first)
        viewModel.consumeSfxEvent()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> MeridianAudioManager.onForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE -> MeridianAudioManager.onForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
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

    var showContinueLoading by remember { mutableStateOf(false) }
    LaunchedEffect(showContinueLoading) {
        if (showContinueLoading) {
            kotlinx.coroutines.delay(1_850L)
            viewModel.continueExistingCompany()
            showContinueLoading = false
        }
    }

    if (showContinueLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianCanvas),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) {
            Column(
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp),
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = SignalEmerald,
                    strokeWidth = 3.dp,
                )
                androidx.compose.material3.Text(
                    text = "LOADING DISPATCH NETWORK…",
                    color = androidx.compose.ui.graphics.Color.White,
                    fontFamily = com.example.ui.theme.JetBrainsMonoFont,
                    fontSize = 12.sp,
                )
                androidx.compose.material3.Text(
                    text = "Syncing fleet GPS, fuel markets & weather telemetry",
                    color = InkMuted,
                    fontFamily = com.example.ui.theme.JetBrainsMonoFont,
                    fontSize = 9.5.sp,
                )
            }
        }
        return
    }

    if (uiState.showWelcomeScreen) {
        SplashWelcomeScreen(
            uiState = uiState,
            onContinue = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                showContinueLoading = true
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
            onComplete = { name, logoIdx, region, hq, dest, mode, template ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.completeSetupWizard(name, logoIdx, region, hq, dest, mode, template)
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
                    MeridianAudioManager.playSfx(GameSfx.TAP_CLICK)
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
            AnimatedContent(
                targetState = uiState.activeTab,
                transitionSpec = directionalSlideTransform(orderOf = { it.ordinal }, durationMs = 240),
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
                        onPlaceBid = { auctionId, amount ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.placeJobBid(auctionId, amount)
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
                        onUpdateMechanics = { id, cfg ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.updateUnitMechanics(id, cfg)
                        },
                        onRestDriver = viewModel::restDriver,
                        onInspectGps = { id ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.openGpsInspector(id)
                        },
                        onGoToContracts = { viewModel.selectTab(GameTab.CONTRACTS) },
                        onOpenShop = { viewModel.setShowShopSheet(true) },
                        onAttachTrailer = { unitId, trailerId ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.attachTrailer(unitId, trailerId)
                        },
                        onDetachTrailer = { unitId ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.detachTrailer(unitId)
                        },
                        onSellTrailer = { trailerId ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.sellTrailer(trailerId)
                        },
                        onUpgradeHub = { hub ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.upgradeHub(hub)
                        },
                        onBuyHubFuel = { hub, liters ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.buyHubFuel(hub, liters)
                        },
                        onBuildChargingStation = { hub ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.buildHubChargingStation(hub)
                        },
                        onTakeLoan = { amt ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.takeLoan(amt)
                        },
                        onRepayLoan = { amt ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.repayLoan(amt)
                        },
                        onRegisterVehicle = { unitId, plate ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.registerVehicleGov(unitId, plate)
                        },
                        onBuyPermit = { id, title, fee ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleOperatingPermit(id, title, fee)
                        },
                        onEnableBorderPreClearance = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.enableBorderPreClearance()
                        },
                        onOpenBuyHubs = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.selectTab(GameTab.HUBS)
                        },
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
            onOpenFleet = { viewModel.selectTab(GameTab.FLEET) },
            onDismiss = { viewModel.openDispatchSheet(null) },
        )
    }

    AnimatedVisibility(
        visible = uiState.showShopSheet,
        enter = slideInVertically(
            initialOffsetY = { it / 5 },
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 400f),
        ) + fadeIn(tween(200)),
        exit = slideOutVertically(
            targetOffsetY = { it / 5 },
            animationSpec = tween(180),
        ) + fadeOut(tween(150)),
    ) {
        DealershipScreen(
            uiState = uiState,
            onSelectManufacturer = { brandId ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.selectManufacturer(brandId)
            },
            onBuyConfigured = { tpl, cfg, hubCode, financeHalf ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.buyConfiguredVehicle(tpl, cfg, hubCode, financeHalf)
            },
            onBuyTrailer = { eq, hubCode, financeHalf ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.buyTrailer(eq, hubCode, financeHalf)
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

    AnimatedVisibility(
        visible = uiState.showProfileSheet,
        enter = slideInVertically(
            initialOffsetY = { it / 5 },
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 400f),
        ) + fadeIn(tween(200)),
        exit = slideOutVertically(
            targetOffsetY = { it / 5 },
            animationSpec = tween(180),
        ) + fadeOut(tween(150)),
    ) {
        CompanyProfileScreen(
            uiState = uiState,
            onSelectDivision = { mode ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                MeridianAudioManager.playSfx(GameSfx.TAP_CLICK)
                viewModel.setActiveDivision(mode)
            },
            onSelectCompanyLogo = { logoIdx ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.selectCompanyLogo(logoIdx)
            },
            onRenameCompany = { newName ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.renameCompany(newName)
            },
            onToggleSound = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.toggleSound()
            },
            onToggleMusic = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.toggleMusic()
            },
            onToggleAmbient = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.toggleAmbient()
            },
            onToggleSfx = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.toggleSfx()
            },
            onSelectMusicTrack = { track ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.selectMusicTrack(track)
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
                onRoadsideRefuel = { id ->
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.roadsideRefuelUnit(id)
                },
                onRestDriver = { id ->
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.restDriver(id)
                },
                onDismiss = { viewModel.openGpsInspector(null) },
            )
        }
    }

    // Custom animated floating tactical toast overlay (rendered above sheets & HUD)
    MeridianFloatingToastHost(
        message = uiState.lastToast,
        onConsume = { viewModel.consumeToast() },
    )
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
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) com.example.ui.theme.InkDark else if (isGuideTarget) SignalEmerald else InkMuted,
                        animationSpec = tween(220),
                        label = "nav_icon_${entry.tab.name}",
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) activeAccent else if (isGuideTarget) SignalEmerald else InkMuted,
                        animationSpec = tween(220),
                        label = "nav_label_${entry.tab.name}",
                    )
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
                                LivePulseDot(
                                    color = CriticalCoral,
                                    size = 7.dp,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 3.dp, y = (-3).dp),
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
