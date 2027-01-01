package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CargoType
import com.example.game.CompanyLogoCatalog
import com.example.game.FleetTemplate
import com.example.game.Hub
import com.example.game.MeridianViewModel
import com.example.game.RouteQuoteDetail
import com.example.game.TransportMode
import com.example.game.WorldCatalog
import com.example.game.WorldRegion
import com.example.game.formatCompact
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSectionStrip
import com.example.ui.components.GameSteelButton
import com.example.ui.components.MeridianAsyncImage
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

private val wizardSteps = listOf(
    "Name" to Icons.Rounded.Badge,
    "Region" to Icons.Rounded.Public,
    "Hub" to Icons.Rounded.Hub,
    "Route" to Icons.Rounded.AltRoute,
    "Launch" to Icons.Rounded.RocketLaunch,
)

private val quickCompanyPresets = listOf(
    "EuroLine Freight",
    "Nordic Atlas",
    "Rhein Express",
    "Continental Ops",
)

@Composable
fun SetupWizardScreen(
    onComplete: (
        companyName: String,
        companyLogoIndex: Int,
        region: WorldRegion,
        freeHqCode: String,
        destCode: String,
        routeMode: TransportMode,
        starterTemplate: FleetTemplate,
    ) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember { mutableIntStateOf(0) }
    var launched by remember { mutableStateOf(false) }
    val safeStep = step.coerceIn(0, wizardSteps.lastIndex)
    var companyName by remember { mutableStateOf("EuroLine Freight") }
    var selectedLogoIndex by remember { mutableIntStateOf(0) }
    var selectedRegion by remember { mutableStateOf(WorldRegion.EUROPE) }

    // STRICTLY 3 small, cheap starter hubs!
    val starterHubs = remember(selectedRegion) {
        WorldCatalog.starterHubsForRegion(selectedRegion)
    }
    var selectedHqCode by remember { mutableStateOf(starterHubs.first().code) }
    var selectedRouteMode by remember { mutableStateOf(TransportMode.ROAD) }

    val hqHub = starterHubs.firstOrNull { it.code == selectedHqCode } ?: starterHubs.first()

    // Ensure mode is supported by selected starter hub
    LaunchedEffect(selectedHqCode) {
        if (selectedRouteMode == TransportMode.SEA && !hqHub.supportsSea) {
            selectedRouteMode = TransportMode.ROAD
        } else if (selectedRouteMode == TransportMode.AIR && !hqHub.supportsAir) {
            selectedRouteMode = TransportMode.ROAD
        }
    }

    // STRICTLY 3 short, cheap starter routes!
    val starterRouteOptions = remember(hqHub.code, selectedRouteMode) {
        WorldCatalog.starterRoutesForHub(hqHub.code, selectedRouteMode)
            .ifEmpty { WorldCatalog.starterRoutesForHub(hqHub.code, TransportMode.ROAD) }
    }
    var selectedDestCode by remember { mutableStateOf(starterRouteOptions.first().destCode) }
    LaunchedEffect(starterRouteOptions) {
        if (starterRouteOptions.none { it.destCode == selectedDestCode }) {
            selectedDestCode = starterRouteOptions.first().destCode
        }
    }

    val routeDetail = remember(hqHub.code, selectedDestCode, selectedRouteMode) {
        WorldCatalog.calculateRouteDetail(hqHub.code, selectedDestCode, selectedRouteMode)
            ?: WorldCatalog.calculateRouteDetail(hqHub.code, selectedDestCode, TransportMode.ROAD)!!
    }
    val routeQuote = routeDetail.route

    val starterTemplates = remember(routeQuote.mode) {
        WorldCatalog.templates.filter { it.mode == routeQuote.mode && it.minReputation <= 1 }
            .ifEmpty { WorldCatalog.templates.filter { it.mode == TransportMode.ROAD && it.minReputation <= 1 } }
    }
    var selectedTemplateId by remember { mutableStateOf(starterTemplates.first().modelId) }
    LaunchedEffect(starterTemplates) {
        if (starterTemplates.none { it.modelId == selectedTemplateId }) {
            selectedTemplateId = starterTemplates.first().modelId
        }
    }
    val selectedTemplate = starterTemplates.firstOrNull { it.modelId == selectedTemplateId } ?: starterTemplates.first()

    val routeSpend = if (safeStep >= 3) routeQuote.purchaseCost else 0.0
    val assetCost = MeridianViewModel.starterWizardPrice(selectedTemplate)
    val assetSpend = if (safeStep >= 4) assetCost else 0.0
    val remainingCash = (MeridianViewModel.WIZARD_STARTUP_GRANT - routeSpend - assetSpend).coerceAtLeast(0.0)

    val handleBack: () -> Unit = {
        if (safeStep > 0) step = (safeStep - 1).coerceAtLeast(0) else onCancel()
    }
    BackHandler(onBack = handleBack)

    val activeAccent = when (safeStep) {
        1 -> MaritimeCyan
        2 -> SignalEmerald
        3, 4 -> routeQuote.mode.accent
        else -> HighwayAmber
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .gameCockpitBackground(activeAccent)
            .imePadding(),
    ) {
        // === TOP STEPPER HEADER ===
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF0E1B31), Color(0xFF070E1B))))
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    IconButton(onClick = handleBack, modifier = Modifier.testTag("wizard_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = InkWhite)
                    }
                    Column {
                        Text(
                            text = "STEP ${safeStep + 1} OF ${wizardSteps.size}  •  ${wizardSteps[safeStep].first.uppercase(Locale.US)}",
                            style = MonoSmall.copy(color = activeAccent, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.8.sp),
                        )
                        Text(
                            text = when (safeStep) {
                                0 -> "Welcome, Commander"
                                1 -> "Choose Your Region"
                                2 -> "Pick 1 of 3 Starter Hubs"
                                3 -> "Open 1 of 3 Starter Routes"
                                else -> "Asset & Launch"
                            },
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = InkWhite,
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = "Cash", tint = SignalEmerald, modifier = Modifier.size(13.dp))
                        Text("$${formatCompact(remainingCash)}", style = MonoMedium.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 13.sp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = "Gold", tint = HighwayAmber, modifier = Modifier.size(11.dp))
                        Text("${MeridianViewModel.WIZARD_STARTUP_GOLD} G", style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 10.sp))
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                wizardSteps.forEachIndexed { idx, (label, icon) ->
                    val done = idx < safeStep
                    val active = idx == safeStep
                    val color by animateColorAsState(
                        targetValue = when {
                            done -> SignalEmerald
                            active -> activeAccent
                            else -> HairlineBorder
                        },
                        animationSpec = tween(260),
                        label = "wiz_step_color_$idx",
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(color))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(if (done) Icons.Rounded.CheckCircle else icon, contentDescription = label, tint = if (done || active) color else InkMuted, modifier = Modifier.size(11.dp))
                            Text(label, style = MonoSmall.copy(color = if (done || active) InkWhite else InkMuted, fontSize = 8.5.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium), maxLines = 1)
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = activeAccent.copy(alpha = 0.45f))

        // === STEP CONTENT ===
        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = safeStep,
                transitionSpec = com.example.ui.components.directionalSlideTransform(orderOf = { it }, durationMs = 260),
                label = "wizard_step",
            ) { currentStep ->
                when (currentStep) {
                    0 -> WizardStepCompany(
                        companyName = companyName,
                        selectedLogoIndex = selectedLogoIndex,
                        onNameChange = { if (it.length <= 28) companyName = it },
                        onSelectLogo = { selectedLogoIndex = it },
                    )
                    1 -> WizardStepRegion(
                        selectedRegion = selectedRegion,
                        onSelectRegion = { if (it.unlocked) selectedRegion = it },
                    )
                    2 -> WizardStepStarterHubs(
                        region = selectedRegion,
                        starterHubs = starterHubs,
                        selectedCode = hqHub.code,
                        onSelectHq = { selectedHqCode = it },
                    )
                    3 -> WizardStepStarterRoutes(
                        hqHub = hqHub,
                        selectedMode = routeQuote.mode,
                        options = starterRouteOptions,
                        selectedDestCode = selectedDestCode,
                        detail = routeDetail,
                        onSelectMode = { selectedRouteMode = it },
                        onSelectDest = { selectedDestCode = it },
                    )
                    else -> WizardStepAssetAndLaunch(
                        companyName = companyName.trim().ifBlank { "Meridian Europe" },
                        selectedLogoIndex = selectedLogoIndex,
                        region = selectedRegion,
                        hqHub = hqHub,
                        routeDetail = routeDetail,
                        templates = starterTemplates,
                        selectedTemplate = selectedTemplate,
                        onSelectTemplate = { selectedTemplateId = it },
                        remainingCashBeforeBonus = (MeridianViewModel.WIZARD_STARTUP_GRANT - routeQuote.purchaseCost - assetCost).coerceAtLeast(0.0),
                    )
                }
            }
        }

        // === STICKY BOTTOM NAVIGATION ===
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xF5070E1B))
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            HorizontalDivider(color = activeAccent.copy(alpha = 0.4f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (safeStep > 0) {
                    GameSteelButton(
                        text = "Back",
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        accent = InkSecondary,
                        testTagName = "wizard_footer_back",
                        onClick = handleBack,
                        modifier = Modifier.weight(0.36f),
                    )
                }
                if (safeStep < wizardSteps.lastIndex) {
                    val canProceed = when (safeStep) {
                        0 -> companyName.trim().length >= 2
                        1 -> selectedRegion.unlocked
                        else -> true
                    }
                    GameActionButton(
                        text = when (safeStep) {
                            0 -> "Choose Region"
                            1 -> "Pick ${selectedRegion.code} Hub"
                            2 -> "Lock ${hqHub.code} Free"
                            else -> "Pick Starter Asset"
                        },
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        accent = activeAccent,
                        contentColor = InkDark,
                        enabled = canProceed,
                        sublabel = when (safeStep) {
                            2 -> "$0 • UPGRADABLE TO LV ${hqHub.maxLevel}"
                            3 -> "FEE -$${formatCompact(routeQuote.purchaseCost)} • +$${formatCompact(routeDetail.estimatedNetProfit)}/TRIP"
                            else -> null
                        },
                        testTagName = "wizard_next_button",
                        onClick = { step = (step + 1).coerceAtMost(wizardSteps.lastIndex) },
                        modifier = Modifier.weight(if (safeStep > 0) 0.64f else 1f),
                    )
                } else {
                    GameActionButton(
                        text = "Launch Empire",
                        icon = Icons.Rounded.RocketLaunch,
                        accent = SignalEmerald,
                        contentColor = InkDark,
                        enabled = !launched,
                        sublabel = "+$${formatCompact(MeridianViewModel.FOUNDER_BONUS_CASH)} & +${MeridianViewModel.FOUNDER_BONUS_GOLD}G BONUS",
                        testTagName = "wizard_launch_button",
                        onClick = {
                            if (!launched) {
                                launched = true
                                onComplete(
                                    companyName.trim().ifBlank { "Meridian Europe" },
                                    selectedLogoIndex,
                                    selectedRegion,
                                    hqHub.code,
                                    selectedDestCode,
                                    routeQuote.mode,
                                    selectedTemplate,
                                )
                            }
                        },
                        modifier = Modifier.weight(0.64f),
                    )
                }
            }
        }
    }
}

@Composable
private fun WizardStepCompany(
    companyName: String,
    selectedLogoIndex: Int,
    onNameChange: (String) -> Unit,
    onSelectLogo: (Int) -> Unit,
) {
    val activeLogo = CompanyLogoCatalog.forIndex(selectedLogoIndex)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 18.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(155.dp)) {
            MeridianAsyncImage(
                modelRes = R.drawable.img_splash_transport_1798661466494,
                contentDescription = "European logistics network",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(0.0f to Color(0x66060B15), 1.0f to ObsidianCanvas)),
            )
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text("WELCOME ABOARD, CEO", style = MonoSmall.copy(color = HighwayAmber, fontWeight = FontWeight.Bold, letterSpacing = 1.sp))
                Text("Build your transport empire", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 21.sp, color = InkWhite)
                Text("Start small, open profitable corridors, upgrade hubs & unlock the world.", style = MaterialTheme.typography.bodySmall.copy(color = InkWhite.copy(alpha = 0.82f), fontSize = 11.5.sp))
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0A1426))
                        .border(2.dp, activeLogo.accent, CircleShape)
                        .padding(3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MeridianAsyncImage(
                        modelRes = activeLogo.drawableRes,
                        contentDescription = activeLogo.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                }
                OutlinedTextField(
                    value = companyName,
                    onValueChange = onNameChange,
                    label = { Text("Company Name", style = MonoSmall.copy(color = InkSecondary)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighwayAmber,
                        unfocusedBorderColor = StrongBorder,
                        focusedTextColor = InkWhite,
                        unfocusedTextColor = InkWhite,
                        cursorColor = HighwayAmber,
                        focusedContainerColor = Color(0xAA081121),
                        unfocusedContainerColor = Color(0xAA081121),
                    ),
                    modifier = Modifier.weight(1f).testTag("wizard_company_name_input"),
                )
            }
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                quickCompanyPresets.forEach { preset ->
                    val active = companyName == preset
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) HighwayAmber.copy(alpha = 0.2f) else Color(0xFF0C1526))
                            .border(1.dp, if (active) HighwayAmber else HairlineBorder, RoundedCornerShape(8.dp))
                            .clickable { onNameChange(preset) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(preset, style = MonoSmall.copy(color = if (active) HighwayAmber else InkSecondary, fontWeight = FontWeight.Bold, fontSize = 10.sp))
                    }
                }
            }
        }

        GameSectionStrip(
            title = "CHOOSE COMPANY EMBLEM (10 LOGOS)",
            accent = activeLogo.accent,
            trailing = activeLogo.name.uppercase(Locale.US),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CompanyLogoCatalog.presets.chunked(5).forEach { rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowPresets.forEach { logo ->
                        val selected = logo.index == selectedLogoIndex
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) logo.accent.copy(alpha = 0.18f) else Color(0xFF0A1324))
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) logo.accent else HairlineBorder,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { onSelectLogo(logo.index) }
                                .padding(horizontal = 4.dp, vertical = 8.dp)
                                .testTag("wizard_logo_${logo.index}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF060C18))
                                        .border(1.5.dp, if (selected) logo.accent else StrongBorder.copy(alpha = 0.6f), CircleShape)
                                        .padding(2.dp),
                                ) {
                                    MeridianAsyncImage(
                                        modelRes = logo.drawableRes,
                                        contentDescription = logo.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = logo.accent,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(ObsidianCanvas),
                                    )
                                }
                            }
                            Text(
                                text = logo.name.substringBefore(" "),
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

        GameSectionStrip(title = "GUIDED FOUNDER ROADMAP", accent = SignalEmerald)
        CharterBenefitRow("1. CHOOSE REGION", "Pick your operating continent before selecting your HQ.", MaritimeCyan)
        CharterBenefitRow("2. 3 STARTER HUBS", "Begin at 1 free small depot. Buy mega-hubs like Rotterdam later.", SignalEmerald)
        CharterBenefitRow("3. 3 SHORT ROUTES", "Inspect profit, fuel, distance warnings & open your first line.", HighwayAmber)
        CharterBenefitRow("4. REALTIME GUIDE", "Live button highlights guide your first shift on the map.", SignalEmerald)
    }
}

@Composable
private fun WizardStepRegion(
    selectedRegion: WorldRegion,
    onSelectRegion: (WorldRegion) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 18.dp)) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
                MeridianAsyncImage(
                    modelRes = R.drawable.img_route_corridor_1798665311464,
                    contentDescription = "World operating regions",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(0.0f to Color(0x55060B15), 1.0f to ObsidianCanvas)))
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text("REGION FIRST", style = MonoSmall.copy(color = MaritimeCyan, fontWeight = FontWeight.Bold, fontSize = 10.sp))
                    Text("Choose where your empire begins", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkWhite)
                }
            }
            GameSectionStrip(title = "5 GLOBAL LOGISTICS THEATERS", accent = MaritimeCyan, trailing = "1 LIVE NOW")
        }

        itemsIndexed(WorldRegion.entries, key = { _, r -> r.name }) { idx, region ->
            val selected = region == selectedRegion
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        when {
                            selected -> MaritimeCyan.copy(alpha = 0.16f)
                            idx % 2 == 1 -> Color(0xFF0A1220)
                            else -> Color(0xFF070C17)
                        },
                    )
                    .clickable(enabled = region.unlocked) { onSelectRegion(region) }
                    .padding(end = 14.dp, top = 13.dp, bottom = 13.dp)
                    .testTag("wizard_region_${region.code}"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.width(4.dp).height(52.dp).background(if (selected) MaritimeCyan else Color.Transparent))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(region.code, style = MonoLarge.copy(color = if (region.unlocked) MaritimeCyan else InkMuted, fontWeight = FontWeight.Bold, fontSize = 16.sp))
                        Text(region.displayName, fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (region.unlocked) InkWhite else InkMuted)
                    }
                    Text(region.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = if (region.unlocked) InkSecondary else InkMuted, fontSize = 11.sp))
                    if (region.unlocked) {
                        val purchasableCount = (WorldCatalog.activeRegionHubs.size - 3).coerceAtLeast(0)
                        Text("3 starter hubs free  •  $purchasableCount regional & mega-hubs purchasable", style = MonoSmall.copy(color = SignalEmerald, fontSize = 9.sp, fontWeight = FontWeight.Bold))
                    }
                }
                if (region.unlocked) {
                    Text(
                        text = if (selected) "SELECTED" else "LIVE",
                        style = MonoSmall.copy(color = InkDark, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(if (selected) MaritimeCyan else SignalEmerald).padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = InkMuted, modifier = Modifier.size(14.dp))
                        Text("SOON", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold))
                    }
                }
            }
            HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WizardStepStarterHubs(
    region: WorldRegion,
    starterHubs: List<Hub>,
    selectedCode: String,
    onSelectHq: (String) -> Unit,
) {
    val premiumHubs = remember(region) {
        WorldCatalog.activeRegionHubs.filter { !it.isStarterHub && it.maxLevel >= 5 }.sortedByDescending { it.unlockCost }
    }
    val regionalCount = remember(region) {
        WorldCatalog.activeRegionHubs.count { !it.isStarterHub && it.maxLevel < 5 }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 18.dp)) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
                MeridianAsyncImage(
                    modelRes = R.drawable.img_terminal_hub_1798665311660,
                    contentDescription = "Terminal hub operations",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(0.0f to Color(0x55060B15), 1.0f to ObsidianCanvas)))
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text("${region.displayName.uppercase(Locale.US)}  •  3 STARTER OPTIONS", style = MonoSmall.copy(color = SignalEmerald, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                    Text("Pick 1 small starter hub FREE", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkWhite)
                }
            }
            GameSectionStrip(title = "3 AFFORDABLE STARTER HUBS (1 FREE)", accent = SignalEmerald, trailing = "MAX LV 3")
        }

        itemsIndexed(starterHubs, key = { _, h -> h.code }) { idx, hub ->
            val selected = hub.code == selectedCode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (selected) SignalEmerald.copy(alpha = 0.14f) else if (idx % 2 == 1) Color(0xFF0A1220) else Color(0xFF070C17))
                    .clickable { onSelectHq(hub.code) }
                    .padding(end = 14.dp, top = 12.dp, bottom = 12.dp)
                    .testTag("wizard_hq_${hub.code}"),
                verticalAlignment = Alignment.Top,
            ) {
                Box(modifier = Modifier.width(4.dp).height(86.dp).background(if (selected) SignalEmerald else Color.Transparent))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(hub.code, style = MonoLarge.copy(color = if (selected) SignalEmerald else HighwayAmber, fontSize = 16.sp, fontWeight = FontWeight.Bold))
                            Text("${hub.name}, ${hub.country}", style = MaterialTheme.typography.titleSmall.copy(color = InkWhite))
                        }
                        Text(
                            text = if (selected) "FREE HQ" else "VALUE $${formatCompact(hub.unlockCost)}",
                            style = MonoSmall.copy(color = if (selected) InkDark else InkMuted, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (selected) SignalEmerald else Color.Transparent)
                                .padding(horizontal = if (selected) 6.dp else 0.dp, vertical = 2.dp),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        ModeCapBadge("ROAD", true, HighwayAmber)
                        ModeCapBadge("SEA", hub.supportsSea, MaritimeCyan)
                        ModeCapBadge("AIR", hub.supportsAir, SignalEmerald)
                        Text("MAX LV ${hub.maxLevel}  •  FEE $${hub.handlingFee.toInt()}", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp))
                    }
                    LinearProgressIndicator(
                        progress = { hub.demandRating / 100f },
                        color = HighwayAmber,
                        trackColor = Color(0xFF1A263D),
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                    )
                    Text(hub.demandProfileNote, style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 10.5.sp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        hub.allowedCargo.forEach { CargoMiniTag(it.shortCargoLabel(), allowed = true) }
                        hub.restrictedCargo.forEach { CargoMiniTag("NO ${it.shortCargoLabel()}", allowed = false) }
                    }
                }
            }
            HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
        }

        // Teaser of premium mega-hubs purchasable later at high price!
        item {
            Spacer(Modifier.height(10.dp))
            GameSectionStrip(title = "PREMIUM MEGA-HUBS (PURCHASE IN-GAME)", accent = HighwayAmber, trailing = "MAX LV 5")
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Earn profits at your starter depot to unlock $regionalCount regional cities and Europe's top mega-hubs:",
                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.sp),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    premiumHubs.forEach { ph ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF0E1729))
                                .border(1.dp, HairlineBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 4.dp),
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = HighwayAmber, modifier = Modifier.size(10.dp))
                            Text("${ph.code} $${formatCompact(ph.unlockCost)} (Lv${ph.maxLevel})", style = MonoSmall.copy(color = InkWhite.copy(alpha = 0.8f), fontSize = 8.5.sp, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WizardStepStarterRoutes(
    hqHub: Hub,
    selectedMode: TransportMode,
    options: List<com.example.game.OpenedRoute>,
    selectedDestCode: String,
    detail: RouteQuoteDetail,
    onSelectMode: (TransportMode) -> Unit,
    onSelectDest: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Blended Corridor Artwork Banner
        Box(modifier = Modifier.fillMaxWidth().height(106.dp)) {
            MeridianAsyncImage(
                modelRes = R.drawable.img_route_corridor_1798665311464,
                contentDescription = "Route corridor preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(0.0f to Color(0x66060B15), 1.0f to ObsidianCanvas)))
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 14.dp, vertical = 8.dp)) {
                Text("3 SHORT STARTER CORRIDORS", style = MonoSmall.copy(color = selectedMode.accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp))
                Text("Launch from ${hqHub.name} (${hqHub.code})", fontFamily = SpaceGroteskFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = InkWhite)
            }
        }

        // Mode Switcher
        Row(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF0A1426)).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                Triple(TransportMode.ROAD, Icons.Rounded.LocalShipping, true),
                Triple(TransportMode.SEA, Icons.Rounded.DirectionsBoat, hqHub.supportsSea),
                Triple(TransportMode.AIR, Icons.Rounded.AirplanemodeActive, hqHub.supportsAir),
            ).forEach { (mode, icon, ok) ->
                val active = selectedMode == mode
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!ok) Color(0xFF070C16) else if (active) mode.accent.copy(alpha = 0.22f) else Color(0xFF0E1A2E))
                        .border(if (active) 1.5.dp else 1.dp, if (active && ok) mode.accent else HairlineBorder, RoundedCornerShape(8.dp))
                        .clickable(enabled = ok) { onSelectMode(mode) }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(if (ok) icon else Icons.Rounded.Lock, contentDescription = mode.shortLabel, tint = if (ok) (if (active) mode.accent else InkSecondary) else InkMuted, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(mode.shortLabel, style = MonoSmall.copy(color = if (ok) (if (active) mode.accent else InkWhite) else InkMuted, fontWeight = FontWeight.Bold, fontSize = 10.5.sp))
                }
            }
        }
        HorizontalDivider(color = HairlineBorder)

        // Strictly 3 cheap starter routes + full pre-purchase intel
        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 12.dp)) {
            item {
                GameSectionStrip(title = "CHOOSE 1 OF 3 STARTER ROUTES", accent = selectedMode.accent, trailing = "CHEAPEST 3")
            }
            itemsIndexed(options, key = { _, r -> r.id }) { idx, rt ->
                val destHub = WorldCatalog.hubsByCode[rt.destCode]
                val selected = rt.destCode == selectedDestCode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (selected) selectedMode.accent.copy(alpha = 0.14f) else if (idx % 2 == 1) Color(0xFF0A1220) else Color(0xFF070C17))
                        .clickable { onSelectDest(rt.destCode) }
                        .padding(end = 14.dp, top = 12.dp, bottom = 12.dp)
                        .testTag("wizard_dest_${rt.destCode}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.width(4.dp).height(48.dp).background(if (selected) selectedMode.accent else Color.Transparent))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${rt.originCode} ↔ ${rt.destCode}  •  ${destHub?.name ?: rt.destCode}", style = MonoMedium.copy(color = if (selected) selectedMode.accent else InkWhite, fontWeight = FontWeight.Bold))
                        Text("${rt.distanceKm.toInt()} km  •  ${rt.dailyDemandTons}t/day  •  Demand ${rt.demandScore}/100", style = MonoSmall.copy(color = InkSecondary, fontSize = 9.5.sp))
                    }
                    Text("$${formatCompact(rt.purchaseCost)}", style = MonoMedium.copy(color = if (selected) SignalEmerald else HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 13.sp))
                }
                HorizontalDivider(color = HairlineBorder.copy(alpha = 0.55f))
            }

            // Pre-purchase Route Intel Breakdown
            item {
                Spacer(Modifier.height(8.dp))
                GameSectionStrip(title = "PRE-PURCHASE CORRIDOR INTEL", accent = SignalEmerald, trailing = "${detail.route.originCode} ↔ ${detail.route.destCode}")
                Column(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF0A1426)).padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        IntelMiniStat("EST. TIME", "${String.format(Locale.US, "%.1f", detail.estimatedHours)}h", InkWhite)
                        IntelMiniStat("FUEL COST", "$${formatCompact(detail.estimatedFuelCost)}", CriticalCoral)
                        IntelMiniStat("FEES", "$${formatCompact(detail.handlingFees)}", HighwayAmber)
                        IntelMiniStat("NET/TRIP", "+$${formatCompact(detail.estimatedNetProfit)}", SignalEmerald)
                    }
                    if (detail.isLongDistanceWarning && detail.distanceWarningText != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(HighwayAmber.copy(alpha = 0.14f))
                                .border(1.dp, HighwayAmber.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(9.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = "Long distance warning", tint = HighwayAmber, modifier = Modifier.size(16.dp))
                            Text(detail.distanceWarningText, style = MaterialTheme.typography.bodySmall.copy(color = HighwayAmber, fontSize = 10.5.sp))
                        }
                    }
                    Text("ELIGIBLE CARGO ON THIS ROUTE", style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        detail.sharedCargo.forEach { CargoMiniTag(it.shortCargoLabel(), allowed = true) }
                    }
                    Text(
                        text = "Longer continental routes & premium hub pairs unlock inside Hubs → Routes after launch.",
                        style = MaterialTheme.typography.bodySmall.copy(color = InkMuted, fontSize = 10.sp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WizardStepAssetAndLaunch(
    companyName: String,
    selectedLogoIndex: Int,
    region: WorldRegion,
    hqHub: Hub,
    routeDetail: RouteQuoteDetail,
    templates: List<FleetTemplate>,
    selectedTemplate: FleetTemplate,
    onSelectTemplate: (String) -> Unit,
    remainingCashBeforeBonus: Double,
) {
    val routeQuote = routeDetail.route
    val finalCash = remainingCashBeforeBonus + MeridianViewModel.FOUNDER_BONUS_CASH
    val finalGold = MeridianViewModel.WIZARD_STARTUP_GOLD + MeridianViewModel.FOUNDER_BONUS_GOLD
    val chosenLogo = CompanyLogoCatalog.forIndex(selectedLogoIndex)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 18.dp)) {
        item {
            GameSectionStrip(title = "CHOOSE STARTER ${routeQuote.mode.shortLabel} ASSET", accent = routeQuote.mode.accent)
        }
        itemsIndexed(templates, key = { _, t -> t.modelId }) { idx, tpl ->
            val selected = tpl.modelId == selectedTemplate.modelId
            val launchPrice = MeridianViewModel.starterWizardPrice(tpl)
            val subsidized = launchPrice < tpl.purchasePrice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (selected) routeQuote.mode.accent.copy(alpha = 0.14f) else if (idx % 2 == 1) Color(0xFF0A1220) else Color(0xFF070C17))
                    .clickable { onSelectTemplate(tpl.modelId) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("wizard_asset_${tpl.modelId}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier.size(width = 72.dp, height = 52.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, if (selected) routeQuote.mode.accent else HairlineBorder, RoundedCornerShape(8.dp)),
                ) {
                    MeridianAsyncImage(modelRes = tpl.mode.imageRes, contentDescription = tpl.modelName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        com.example.ui.components.ManufacturerLogoBadge(
                            manufacturerId = tpl.manufacturerId,
                            size = 18.dp,
                            ringColor = routeQuote.mode.accent,
                        )
                        Text(
                            text = tpl.modelName,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = InkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text("${tpl.defaultEquipment.shortLabel} • ${tpl.payloadTons.toInt()}t • ${tpl.cruiseSpeedKmh.toInt()} km/h", style = MonoSmall.copy(color = tpl.defaultEquipment.accent, fontSize = 9.sp, fontWeight = FontWeight.Bold))
                }
                Column(horizontalAlignment = Alignment.End) {
                    if (subsidized) {
                        Text("$${formatCompact(tpl.purchasePrice)}", style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp, textDecoration = TextDecoration.LineThrough))
                    }
                    Text("$${formatCompact(launchPrice)}", style = MonoMedium.copy(color = if (selected) SignalEmerald else HighwayAmber, fontWeight = FontWeight.Bold, fontSize = 13.sp))
                }
            }
            HorizontalDivider(color = HairlineBorder.copy(alpha = 0.55f))
        }

        item {
            Spacer(Modifier.height(10.dp))
            GameSectionStrip(title = "PRE-LAUNCH MANIFEST", accent = SignalEmerald, trailing = "BONUS READY")
            ManifestLine("Company", companyName, InkWhite)
            ManifestLine("Emblem", chosenLogo.name, chosenLogo.accent)
            ManifestLine("Region", "${region.displayName} (${region.code})", MaritimeCyan)
            ManifestLine("Free Starter Hub", "${hqHub.code} — ${hqHub.name} (Lv 1/${hqHub.maxLevel})", SignalEmerald)
            ManifestLine("Starter Route", "${routeQuote.originCode} ↔ ${routeQuote.destCode} (${routeQuote.distanceKm.toInt()} km)", InkWhite)
            ManifestLine("Est. Profit / Trip", "+$${formatCompact(routeDetail.estimatedNetProfit)}", SignalEmerald)
            ManifestLine("Founder Bonus", "+$${formatCompact(MeridianViewModel.FOUNDER_BONUS_CASH)} & +${MeridianViewModel.FOUNDER_BONUS_GOLD}G", HighwayAmber)
            ManifestLine("Opening Balance", "$${formatCompact(finalCash)}  •  $finalGold Gold", SignalEmerald)
        }
    }
}

@Composable
private fun CharterBenefitRow(title: String, detail: String, accent: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(modifier = Modifier.padding(top = 4.dp).size(8.dp).clip(CircleShape).background(accent))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp))
            Text(detail, style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 11.5.sp))
        }
    }
    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.5f))
}

@Composable
private fun ManifestLine(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary))
        Text(value, style = MonoSmall.copy(color = valueColor, fontWeight = FontWeight.Bold, fontSize = 11.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.5f))
}

@Composable
internal fun IntelMiniStat(label: String, value: String, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp))
        Text(value, style = MonoMedium.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp))
    }
}

@Composable
internal fun ModeCapBadge(label: String, enabled: Boolean, color: Color) {
    Text(
        text = if (enabled) label else "NO $label",
        style = MonoSmall.copy(color = if (enabled) color else InkMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold),
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (enabled) color.copy(alpha = 0.16f) else Color(0xFF141D2E))
            .border(0.75.dp, if (enabled) color.copy(alpha = 0.55f) else HairlineBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
    )
}

@Composable
internal fun CargoMiniTag(text: String, allowed: Boolean) {
    val color = if (allowed) SignalEmerald else CriticalCoral
    Text(
        text = text,
        style = MonoSmall.copy(color = color, fontSize = 8.sp, fontWeight = FontWeight.Bold),
        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(color.copy(alpha = 0.12f)).padding(horizontal = 5.dp, vertical = 2.dp),
    )
}

internal fun CargoType.shortCargoLabel(): String = when (this) {
    CargoType.GENERAL -> "GEN"
    CargoType.AUTO_PARTS -> "AUTO"
    CargoType.COLD_CHAIN -> "PHARMA"
    CargoType.ELECTRONICS -> "TECH"
    CargoType.INDUSTRIAL -> "HEAVY IND."
    CargoType.AGRI_BULK -> "PRODUCE"
}
