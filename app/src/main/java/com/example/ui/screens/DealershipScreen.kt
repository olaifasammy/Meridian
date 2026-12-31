package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CabinOption
import com.example.game.ChassisConfig
import com.example.game.EngineOption
import com.example.game.EquipmentType
import com.example.game.FleetTemplate
import com.example.game.MeridianUiState
import com.example.game.RealTrailerCatalog
import com.example.game.TankOption
import com.example.game.TireOption
import com.example.game.TransportMode
import com.example.game.TruckBuildConfig
import com.example.game.VehiclePhysics
import com.example.game.WorldCatalog
import com.example.game.WorldRegion
import com.example.game.formatCompact
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSteelButton
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.PlateStampDialog
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.TelemetryGaugeBar
import com.example.ui.components.TruckBlueprintStage
import com.example.ui.components.VEHICLE_LIVERY_PRESETS
import com.example.ui.components.studioRenderFor
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.ElevatedCard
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
import java.util.Locale
import kotlin.math.roundToInt

private enum class DealerConfigTab(val label: String) {
    OVERVIEW("SPECS"),
    TRAILER("TRAILER"),
    ENGINE("ENGINE HP"),
    CHASSIS("CHASSIS"),
    CABIN_TANKS("CAB & TANK"),
    TIRES_PAINT("TIRES & ID"),
    DELIVERY("HUB"),
}

/**
 * Full-bleed Native Game Showroom & Engineering Bay:
 * - Top Half: Photorealistic 3D OEM Studio Render + Instant "X-RAY CAD" Blueprint Hologram Toggle
 * - Middle: Cockpit Telemetry Gauges (no card boxes, drawn directly on HUD glass)
 * - Lower Bay: Horizontal Snap-Scroll Tuning Part Tiles + Owned Region/Hub Terminal Gate Strip
 * - Bottom Dock: Pinned Cash / 50% Finance Purchase Controls
 */
@Composable
fun DealershipScreen(
    uiState: MeridianUiState,
    onSelectManufacturer: (String) -> Unit,
    onBuyConfigured: (
        template: FleetTemplate,
        config: TruckBuildConfig,
        deliveryHubCode: String,
        financeHalf: Boolean,
    ) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    val division = uiState.activeDivision
    val accent = division.accent
    val brands = WorldCatalog.manufacturers.filter { it.mode == division }
    val activeBrand = brands.firstOrNull { it.id == uiState.selectedManufacturerId } ?: brands.first()
    val brandModels = WorldCatalog.templates.filter {
        it.mode == division && it.manufacturerId == activeBrand.id
    }
    var selectedModelIdx by remember(activeBrand.id) { mutableIntStateOf(0) }
    val activeModel = brandModels.getOrElse(selectedModelIdx) { brandModels.first() }

    val ownedHubs = remember(uiState.unlockedHubCodes, division) {
        uiState.unlockedHubCodes
            .mapNotNull { WorldCatalog.hubsByCode[it] }
            .filter { hub ->
                when (division) {
                    TransportMode.ROAD -> true
                    TransportMode.SEA -> hub.supportsSea
                    TransportMode.AIR -> hub.supportsAir
                }
            }
            .ifEmpty { uiState.unlockedHubCodes.mapNotNull { WorldCatalog.hubsByCode[it] } }
    }
    val ownedRegions = remember(ownedHubs) { ownedHubs.map { it.region }.distinct() }
    var selectedRegion by remember(ownedRegions) {
        mutableStateOf(
            if (uiState.activeRegion in ownedRegions) uiState.activeRegion
            else ownedRegions.firstOrNull() ?: WorldRegion.EUROPE,
        )
    }
    val hubsInRegion = remember(ownedHubs, selectedRegion) {
        ownedHubs.filter { it.region == selectedRegion }.ifEmpty { ownedHubs }
    }
    var selectedDeliveryHubCode by remember(ownedHubs) {
        mutableStateOf(
            uiState.hqHubCode.takeIf { code -> ownedHubs.any { it.code == code } }
                ?: ownedHubs.firstOrNull()?.code
                ?: "RTM",
        )
    }
    LaunchedEffect(hubsInRegion) {
        if (hubsInRegion.none { it.code == selectedDeliveryHubCode }) {
            selectedDeliveryHubCode = hubsInRegion.firstOrNull()?.code ?: selectedDeliveryHubCode
        }
    }

    var buildConfig by remember(activeModel.modelId) {
        mutableStateOf(VehiclePhysics.defaultConfigFor(activeModel))
    }
    var activeConfigTab by remember(division) { mutableStateOf(DealerConfigTab.OVERVIEW) }
    var showXrayBlueprint by remember(division) { mutableStateOf(false) }
    var showAllEngines by remember(activeBrand.id) { mutableStateOf(false) }
    var showPlateDialog by remember { mutableStateOf(false) }
    var pendingPurchaseFinance by remember { mutableStateOf<Boolean?>(null) }

    val stockSpecs = remember(activeModel.modelId) {
        VehiclePhysics.compute(activeModel, VehiclePhysics.defaultConfigFor(activeModel))
    }
    val liveSpecs = remember(activeModel.modelId, buildConfig) {
        VehiclePhysics.compute(activeModel, buildConfig)
    }

    val autoPlate = remember(selectedDeliveryHubCode, uiState.fleet.size) {
        VehiclePhysics.generatePlateNumber(selectedDeliveryHubCode, 101 + uiState.fleet.size)
    }
    val platePreview = VehiclePhysics.normalizePlate(buildConfig.plateNumber).ifBlank { autoPlate }

    val availableCredit = (uiState.creditLimit - uiState.loanDebt).coerceAtLeast(0.0)
    val levelOk = uiState.reputationLevel >= activeModel.minReputation
    val totalPrice = liveSpecs.totalPurchasePrice
    val downPayment = (totalPrice * 0.5).roundToInt().toDouble()
    val financedAmt = totalPrice - downPayment
    val canBuyCash = levelOk && uiState.cash >= totalPrice
    val canFinance = levelOk && uiState.cash >= downPayment && availableCredit >= financedAmt

    val divModels = WorldCatalog.templates.filter { it.mode == division }
    val maxPayload = (divModels.maxOfOrNull { it.payloadTons } ?: 46.0).coerceAtLeast(liveSpecs.payloadTons)
    val maxSpeed = (divModels.maxOfOrNull { it.cruiseSpeedKmh } ?: 96.0).coerceAtLeast(liveSpecs.cruiseSpeedKmh)
    val maxRange = (divModels.maxOfOrNull { it.maxRangeKm } ?: 4500).coerceAtLeast(liveSpecs.maxRangeKm)
    val minBurn = (divModels.minOfOrNull { it.fuelBurnPerKm } ?: 0.20).coerceAtMost(liveSpecs.fuelBurnPerKm)

    val visibleTabs = remember(division) {
        if (division == TransportMode.ROAD) DealerConfigTab.entries
        else listOf(DealerConfigTab.OVERVIEW, DealerConfigTab.DELIVERY)
    }

    val liveryColor = VEHICLE_LIVERY_PRESETS.getOrElse(buildConfig.liveryIndex) { VEHICLE_LIVERY_PRESETS.first() }.second

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
    ) {
        // === 1. FULL-BLEED 3D STUDIO / X-RAY HOLOGRAM STAGE (44% Screen) ===
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.45f),
        ) {
            if (division == TransportMode.ROAD && showXrayBlueprint) {
                TruckBlueprintStage(
                    config = buildConfig,
                    specs = liveSpecs,
                    manufacturerId = activeBrand.id,
                    platePreview = platePreview,
                    isGovRegistered = false,
                    onPlateClick = { showPlateDialog = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 84.dp, bottom = 36.dp),
                )
            } else {
                AnimatedContent(
                    targetState = activeBrand.id to activeModel.modelId,
                    transitionSpec = {
                        (slideInHorizontally(
                            initialOffsetX = { it / 5 },
                            animationSpec = tween(260, easing = FastOutSlowInEasing),
                        ) + fadeIn(tween(220))) togetherWith (slideOutHorizontally(
                            targetOffsetX = { -it / 6 },
                            animationSpec = tween(200),
                        ) + fadeOut(tween(160)))
                    },
                    label = "showroom_3d_stage",
                ) { (brandId, _) ->
                    MeridianAsyncImage(
                        modelRes = studioRenderFor(brandId, division),
                        contentDescription = activeModel.modelName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Dramatic Showroom Vignette + Floor Glow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xCC040914),
                            0.30f to Color(0x18040914),
                            0.74f to Color(0x88040914),
                            1.0f to ObsidianCanvas,
                        ),
                    ),
            )

            // Top Floating Showroom HUD Bar + OEM Crest Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_dealership_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xCC060C18))
                                    .border(1.dp, HairlineBorder, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = InkWhite,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Column {
                            Text(
                                text = when (division) {
                                    TransportMode.ROAD -> "SHOWROOM BAY"
                                    TransportMode.SEA -> "NAVAL SHIPYARD"
                                    TransportMode.AIR -> "CARGO HANGAR"
                                },
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                letterSpacing = 1.1.sp,
                                color = InkWhite,
                            )
                            Text(
                                text = "${activeBrand.name.uppercase(Locale.US)} • ${activeBrand.country}",
                                style = MonoSmall.copy(color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(end = 6.dp),
                    ) {
                        if (division == TransportMode.ROAD) {
                            Surface(
                                onClick = { showXrayBlueprint = !showXrayBlueprint },
                                shape = RoundedCornerShape(8.dp),
                                color = if (showXrayBlueprint) MaritimeCyan.copy(alpha = 0.25f) else Color(0xCC060C18),
                                border = BorderStroke(1.dp, if (showXrayBlueprint) MaritimeCyan else HairlineBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_xray_blueprint"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Visibility,
                                        contentDescription = "Toggle X-Ray CAD",
                                        tint = if (showXrayBlueprint) MaritimeCyan else InkWhite,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = if (showXrayBlueprint) "3D STUDIO" else "X-RAY CAD",
                                        style = MonoSmall.copy(
                                            color = if (showXrayBlueprint) MaritimeCyan else InkWhite,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xCC060A12))
                                .border(1.dp, SignalEmerald.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = "$${formatCompact(uiState.cash)}",
                                style = MonoMedium.copy(color = SignalEmerald, fontSize = 12.5.sp, fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "CR $${formatCompact(availableCredit)}",
                                style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp),
                            )
                        }
                    }
                }

                // OEM Manufacturer Crest Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    brands.forEach { brand ->
                        val selected = brand.id == activeBrand.id
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    onSelectManufacturer(brand.id)
                                    selectedModelIdx = 0
                                }
                                .testTag("dealer_brand_${brand.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) accent else Color(0xBB08101E))
                                    .border(
                                        1.dp,
                                        if (selected) Color.White.copy(alpha = 0.65f) else HairlineBorder,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = if (selected) InkDark else accent,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = brand.name.uppercase(Locale.US),
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = if (selected) InkDark else InkWhite,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Floating Floor Model Switcher Arrows (Left/Right)
            if (brandModels.size > 1 && !showXrayBlueprint) {
                IconButton(
                    onClick = {
                        selectedModelIdx = if (selectedModelIdx == 0) brandModels.lastIndex else selectedModelIdx - 1
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA060C18))
                            .border(1.dp, HairlineBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Previous Model", tint = InkWhite)
                    }
                }
                IconButton(
                    onClick = { selectedModelIdx = (selectedModelIdx + 1) % brandModels.size },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA060C18))
                            .border(1.dp, HairlineBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Next Model", tint = InkWhite)
                    }
                }
            }

            // Bottom Floor Identity Plaque (Model + Live Plate + Sticker Price)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (division == TransportMode.ROAD) {
                                Surface(
                                    onClick = { showPlateDialog = true },
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(0xFFF3F6FA),
                                    border = BorderStroke(1.dp, Color(0xFF0F172A)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dealer_stage_plate_badge"),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .width(12.dp)
                                                .height(18.dp)
                                                .background(Color(0xFF1D4ED8)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text("EU", color = Color.White, fontSize = 5.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Text(
                                            text = platePreview,
                                            color = Color(0xFF0F172A),
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 9.5.sp,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (division == TransportMode.ROAD) {
                                    "${buildConfig.engine.shortLabel} • ${buildConfig.chassis.shortLabel} • ${buildConfig.equipmentType.shortLabel}"
                                } else activeModel.specTag,
                                style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!levelOk) {
                                Icon(Icons.Rounded.Lock, null, tint = HighwayAmber, modifier = Modifier.size(11.dp))
                                Text("LV ${activeModel.minReputation}", style = MonoSmall.copy(color = HighwayAmber, fontSize = 9.sp))
                            }
                        }
                        Text(
                            text = activeModel.modelName,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = InkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$${formatCompact(totalPrice)}",
                            style = MonoLarge.copy(color = InkWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold),
                        )
                        val deltaPrice = totalPrice - activeModel.purchasePrice
                        if (division == TransportMode.ROAD && kotlin.math.abs(deltaPrice) >= 100.0) {
                            Text(
                                text = if (deltaPrice > 0) "+$${formatCompact(deltaPrice)} BUILD" else "-$${formatCompact(-deltaPrice)} BUILD",
                                style = MonoSmall.copy(
                                    color = if (deltaPrice > 0) HighwayAmber else SignalEmerald,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
            }
        }

        // === 2. MODEL INDEX STRIP + TELEMETRY GAUGE CONSOLE ===
        if (brandModels.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF091220)),
            ) {
                brandModels.forEachIndexed { idx, model ->
                    val active = idx == selectedModelIdx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable { selectedModelIdx = idx }
                            .padding(top = 6.dp),
                    ) {
                        Text(
                            text = model.modelName
                                .removePrefix("Volvo ")
                                .removePrefix("Mercedes-Benz ")
                                .removePrefix("Mercedes ")
                                .removePrefix("Scania ")
                                .removePrefix("MAN "),
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = if (active) accent else InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(if (active) accent else Color.Transparent),
                        )
                    }
                }
            }
        }

        // Live Engineering Telemetry Gauges (NO web cards—drawn natively on obsidian console!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF070E1A))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            val payDiff = ((liveSpecs.payloadTons - stockSpecs.payloadTons) * 10.0).roundToInt() / 10.0
            val spdDiff = (liveSpecs.cruiseSpeedKmh - stockSpecs.cruiseSpeedKmh).roundToInt()
            val rngDiff = liveSpecs.maxRangeKm - stockSpecs.maxRangeKm

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    TelemetryGaugeBar(
                        label = "PAYLOAD (${liveSpecs.gcwTons.toInt()}T GCW)",
                        valueText = "${liveSpecs.payloadTons}t" + if (payDiff != 0.0) " (${if (payDiff > 0) "+" else ""}$payDiff)" else "",
                        fraction = (liveSpecs.payloadTons / maxPayload).toFloat(),
                        color = accent,
                    )
                }
                Box(Modifier.weight(1f)) {
                    TelemetryGaugeBar(
                        label = "SPEED (${liveSpecs.horsepower} HP)",
                        valueText = "${liveSpecs.cruiseSpeedKmh.toInt()} km/h" + if (spdDiff != 0) " (${if (spdDiff > 0) "+" else ""}$spdDiff)" else "",
                        fraction = (liveSpecs.cruiseSpeedKmh / maxSpeed).toFloat(),
                        color = SignalEmerald,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    TelemetryGaugeBar(
                        label = "RANGE (${buildConfig.tank.shortLabel})",
                        valueText = "${liveSpecs.maxRangeKm} km" + if (rngDiff != 0) " (${if (rngDiff > 0) "+" else ""}$rngDiff)" else "",
                        fraction = (liveSpecs.maxRangeKm.toDouble() / maxRange).toFloat(),
                        color = MaritimeCyan,
                    )
                }
                Box(Modifier.weight(1f)) {
                    TelemetryGaugeBar(
                        label = "BURN RATE",
                        valueText = "${"%.2f".format(liveSpecs.fuelBurnPerKm)} L/km",
                        fraction = (minBurn / liveSpecs.fuelBurnPerKm.coerceAtLeast(0.01)).toFloat(),
                        color = HighwayAmber,
                    )
                }
            }

            if (division == TransportMode.ROAD) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "WEAR ${(liveSpecs.wearFactor * 100).roundToInt()}%",
                        style = MonoSmall.copy(color = if (liveSpecs.wearFactor <= 0.92) SignalEmerald else InkSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        "FATIGUE ${(liveSpecs.fatigueFactor * 100).roundToInt()}% (${buildConfig.cabin.sleeperBunks} BUNK)",
                        style = MonoSmall.copy(color = if (liveSpecs.fatigueFactor <= 0.90) SignalEmerald else HighwayAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    )
                    Text(
                        "GRIP ${(liveSpecs.gripSafetyFactor * 100).roundToInt()}%",
                        style = MonoSmall.copy(color = MaritimeCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        // === 3. ENGINEERING BAY CATEGORY RAIL + HORIZONTAL TUNING CAROUSEL ===
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A1424))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            visibleTabs.forEach { tab ->
                val active = activeConfigTab == tab
                Surface(
                    onClick = {
                        activeConfigTab = tab
                        if (tab != DealerConfigTab.OVERVIEW && tab != DealerConfigTab.DELIVERY && division == TransportMode.ROAD) {
                            showXrayBlueprint = true
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) accent.copy(alpha = 0.22f) else ElevatedCard,
                    border = BorderStroke(1.dp, if (active) accent else HairlineBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dealer_tab_${tab.name.lowercase(Locale.US)}"),
                ) {
                    Text(
                        text = if (tab == DealerConfigTab.DELIVERY) "HUB: $selectedDeliveryHubCode" else tab.label,
                        color = if (active) accent else InkSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
        HorizontalDivider(color = accent.copy(alpha = 0.25f))

        // Horizontal Game Tuning Dock (Zero vertical webpage lists!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.28f)
                .background(Color(0xFF060C16)),
            contentAlignment = Alignment.Center,
        ) {
            when (activeConfigTab) {
                DealerConfigTab.OVERVIEW -> {
                    val hub = WorldCatalog.hubsByCode[selectedDeliveryHubCode]
                    val trailerSpec = RealTrailerCatalog.specFor(buildConfig.equipmentType)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item {
                            GamePartTile(
                                badge = "DELIVERY HUB",
                                title = "${hub?.name ?: selectedDeliveryHubCode} ($selectedDeliveryHubCode)",
                                metric = "${hub?.region?.displayName ?: "Europe"} • Lv ${uiState.hubLevelOf(selectedDeliveryHubCode)}",
                                sub = "Tap to change terminal",
                                priceTag = "OWNED",
                                accent = SignalEmerald,
                                selected = true,
                                onClick = { activeConfigTab = DealerConfigTab.DELIVERY },
                            )
                        }
                        if (division == TransportMode.ROAD) {
                            item {
                                GamePartTile(
                                    badge = "SEMI-TRAILER",
                                    title = trailerSpec?.oemName ?: buildConfig.equipmentType.displayName,
                                    metric = "${trailerSpec?.axleSpec ?: "3-Axle"} • ${"%.2f".format(buildConfig.equipmentType.rateBonus)}× rate",
                                    sub = "Tare ${trailerSpec?.tareTons ?: 7.0}t",
                                    priceTag = buildConfig.equipmentType.shortLabel,
                                    accent = buildConfig.equipmentType.accent,
                                    selected = false,
                                    onClick = {
                                        showXrayBlueprint = true
                                        activeConfigTab = DealerConfigTab.TRAILER
                                    },
                                )
                            }
                            item {
                                GamePartTile(
                                    badge = "POWERTRAIN",
                                    title = buildConfig.engine.displayName,
                                    metric = "${buildConfig.engine.hp} HP • ${buildConfig.engine.torqueNm} Nm",
                                    sub = "${buildConfig.chassis.shortLabel} • ${buildConfig.tank.shortLabel}",
                                    priceTag = "TUNE HP",
                                    accent = HighwayAmber,
                                    selected = false,
                                    onClick = {
                                        showXrayBlueprint = true
                                        activeConfigTab = DealerConfigTab.ENGINE
                                    },
                                )
                            }
                            item {
                                GamePartTile(
                                    badge = "PAINT & PLATE",
                                    title = platePreview,
                                    metric = "Temp Transit Plate",
                                    sub = "Tap to stamp custom tag",
                                    priceTag = "EDIT ID",
                                    accent = liveryColor,
                                    selected = false,
                                    onClick = { showPlateDialog = true },
                                )
                            }
                        } else {
                            item {
                                GamePartTile(
                                    badge = "RIG CLASS",
                                    title = activeModel.defaultEquipment.displayName,
                                    metric = "${activeModel.payloadTons.toInt()}t • ${activeModel.cruiseSpeedKmh.toInt()} km/h",
                                    sub = activeModel.engineSpec,
                                    priceTag = "READY",
                                    accent = accent,
                                    selected = true,
                                    onClick = {},
                                )
                            }
                        }
                    }
                }

                DealerConfigTab.TRAILER -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(EquipmentType.forMode(TransportMode.ROAD), key = { it.name }) { eq ->
                            val spec = RealTrailerCatalog.specFor(eq)
                            GamePartTile(
                                badge = eq.shortLabel,
                                title = spec?.oemName ?: eq.displayName,
                                metric = "${spec?.axleSpec ?: "3-Axle"} • ${"%.2f".format(eq.rateBonus)}× rate",
                                sub = spec?.engineeringNote ?: eq.tagline,
                                priceTag = "$${formatCompact(spec?.trailerPrice ?: 18_000.0)}",
                                accent = eq.accent,
                                selected = buildConfig.equipmentType == eq,
                                testTag = "dealer_trailer_${eq.name.lowercase(Locale.US)}",
                                onClick = { buildConfig = buildConfig.copy(equipmentType = eq) },
                            )
                        }
                    }
                }

                DealerConfigTab.ENGINE -> {
                    val engines = if (showAllEngines) EngineOption.entries else EngineOption.forBrand(activeBrand.id)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(engines, key = { it.name }) { eng ->
                            GamePartTile(
                                badge = eng.shortLabel,
                                title = eng.displayName,
                                metric = "${eng.torqueNm} Nm • ${eng.displacementL}L",
                                sub = "Speed ${if (eng.speedBonusKmh >= 0) "+" else ""}${eng.speedBonusKmh} km/h • ${eng.euroStandard}",
                                priceTag = if (eng.cost == 0.0) "BASE" else "+$${formatCompact(eng.cost)}",
                                accent = HighwayAmber,
                                selected = buildConfig.engine == eng,
                                testTag = "dealer_engine_${eng.name.lowercase(Locale.US)}",
                                onClick = { buildConfig = buildConfig.copy(engine = eng) },
                            )
                        }
                        item {
                            GamePartTile(
                                badge = "CROSS-OEM",
                                title = if (showAllEngines) "${activeBrand.name} Only" else "Unlock All 8 Engines",
                                metric = if (showAllEngines) "Show factory engines" else "Compare V8 & Heavy specs",
                                sub = "Toggle engine pool",
                                priceTag = if (showAllEngines) "FILTER" else "+ALL",
                                accent = MaritimeCyan,
                                selected = showAllEngines,
                                onClick = { showAllEngines = !showAllEngines },
                            )
                        }
                    }
                }

                DealerConfigTab.CHASSIS -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(ChassisConfig.entries, key = { it.name }) { ch ->
                            GamePartTile(
                                badge = ch.shortLabel,
                                title = ch.displayName,
                                metric = "GCW ${ch.gcwLimitTons.toInt()}t • +${ch.payloadBonusTons.toInt()}t",
                                sub = "Wear ${(ch.wearFactor * 100).roundToInt()}% • Grip ${ch.tractionRating}",
                                priceTag = if (ch.cost == 0.0) "BASE" else "+$${formatCompact(ch.cost)}",
                                accent = ch.accent,
                                selected = buildConfig.chassis == ch,
                                testTag = "dealer_chassis_${ch.name.lowercase(Locale.US)}",
                                onClick = { buildConfig = buildConfig.copy(chassis = ch) },
                            )
                        }
                    }
                }

                DealerConfigTab.CABIN_TANKS -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(CabinOption.entries, key = { "cab_${it.name}" }) { cab ->
                            GamePartTile(
                                badge = "CAB • ${cab.sleeperBunks} BUNK",
                                title = cab.displayName,
                                metric = "Fatigue ${(cab.fatigueFactor * 100).roundToInt()}% • Aero ${(cab.aeroFuelFactor * 100).roundToInt()}%",
                                sub = cab.engineeringNote,
                                priceTag = if (cab.cost == 0.0) "BASE" else "+$${formatCompact(cab.cost)}",
                                accent = SignalEmerald,
                                selected = buildConfig.cabin == cab,
                                testTag = "dealer_cabin_${cab.name.lowercase(Locale.US)}",
                                onClick = { buildConfig = buildConfig.copy(cabin = cab) },
                            )
                        }
                        items(TankOption.entries, key = { "tnk_${it.name}" }) { tnk ->
                            GamePartTile(
                                badge = "FUEL TANK",
                                title = tnk.displayName,
                                metric = "${tnk.liters} Liters Diesel Reserve",
                                sub = tnk.engineeringNote,
                                priceTag = if (tnk.cost == 0.0) "BASE" else "+$${formatCompact(tnk.cost)}",
                                accent = HighwayAmber,
                                selected = buildConfig.tank == tnk,
                                testTag = "dealer_tank_${tnk.name.lowercase(Locale.US)}",
                                onClick = { buildConfig = buildConfig.copy(tank = tnk) },
                            )
                        }
                    }
                }

                DealerConfigTab.TIRES_PAINT -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(TireOption.entries, key = { "tir_${it.name}" }) { tir ->
                            GamePartTile(
                                badge = "TIRE • ${tir.shortLabel}",
                                title = tir.displayName,
                                metric = "Safety ${(tir.gripSafetyFactor * 100).roundToInt()}% • Burn ${(tir.rollingFuelFactor * 100).roundToInt()}%",
                                sub = tir.engineeringNote,
                                priceTag = if (tir.cost == 0.0) "BASE" else "+$${formatCompact(tir.cost)}",
                                accent = tir.rimAccent,
                                selected = buildConfig.tire == tir,
                                testTag = "dealer_tire_${tir.name.lowercase(Locale.US)}",
                                onClick = { buildConfig = buildConfig.copy(tire = tir) },
                            )
                        }
                        items(VEHICLE_LIVERY_PRESETS.indices.toList(), key = { "liv_$it" }) { idx ->
                            val (name, color) = VEHICLE_LIVERY_PRESETS[idx]
                            GamePartTile(
                                badge = "PAINT LIVERY",
                                title = name,
                                metric = "Showroom Factory Finish",
                                sub = "Applies to cab stripe & trailer",
                                priceTag = "FREE",
                                accent = color,
                                selected = buildConfig.liveryIndex == idx,
                                onClick = { buildConfig = buildConfig.copy(liveryIndex = idx) },
                            )
                        }
                        item(key = "stamp_plate_tile") {
                            GamePartTile(
                                badge = "PLATE REGISTRY",
                                title = platePreview,
                                metric = "Tap to Stamp Custom Plate",
                                sub = "Temp transit tag until Gov Center",
                                priceTag = "STAMP",
                                accent = HighwayAmber,
                                selected = true,
                                testTag = "dealer_plate_stamp_tile",
                                onClick = { showPlateDialog = true },
                            )
                        }
                    }
                }

                DealerConfigTab.DELIVERY -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        // Owned Region Filter Rail
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ownedRegions.forEach { reg ->
                                val active = reg == selectedRegion
                                val hubCount = ownedHubs.count { it.region == reg }
                                Surface(
                                    onClick = { selectedRegion = reg },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) MaritimeCyan.copy(alpha = 0.22f) else SlateSurface,
                                    border = BorderStroke(1.dp, if (active) MaritimeCyan else HairlineBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dealer_region_${reg.name.lowercase(Locale.US)}"),
                                ) {
                                    Text(
                                        "${reg.displayName.uppercase(Locale.US)} ($hubCount)",
                                        color = if (active) MaritimeCyan else InkSecondary,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                        // Owned Hubs Carousel in Selected Region
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            items(hubsInRegion, key = { it.code }) { hub ->
                                val isSel = hub.code == selectedDeliveryHubCode
                                val stationed = uiState.fleet.count { it.currentHubCode == hub.code }
                                GamePartTile(
                                    badge = if (hub.code == uiState.hqHubCode) "HQ • ${hub.code}" else hub.code,
                                    title = "${hub.name} (${hub.country})",
                                    metric = "Tier Lv ${uiState.hubLevelOf(hub.code)} • $stationed Units",
                                    sub = hub.specialty,
                                    priceTag = if (isSel) "SELECTED" else "DELIVER",
                                    accent = SignalEmerald,
                                    selected = isSel,
                                    testTag = "dealer_delivery_hub_${hub.code}",
                                    onClick = { selectedDeliveryHubCode = hub.code },
                                )
                            }
                        }
                    }
                }
            }
        }

        // === 4. PINNED BOTTOM PURCHASE DOCK ===
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF0A1426), Color(0xFF050912))))
                .navigationBarsPadding(),
        ) {
            HorizontalDivider(color = accent.copy(alpha = 0.35f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GameActionButton(
                    text = "BUY CASH",
                    sublabel = "$${formatCompact(totalPrice)} • TO $selectedDeliveryHubCode",
                    icon = Icons.Rounded.Payments,
                    accent = accent,
                    enabled = canBuyCash,
                    testTagName = "buy_cash_${activeModel.modelId}",
                    onClick = { pendingPurchaseFinance = false },
                    modifier = Modifier.weight(1f),
                )
                GameSteelButton(
                    text = "FINANCE 50%",
                    sublabel = "$${formatCompact(downPayment)} DOWN",
                    icon = Icons.Rounded.AccountBalance,
                    accent = MaritimeCyan,
                    enabled = canFinance,
                    testTagName = "finance_50_${activeModel.modelId}",
                    onClick = { pendingPurchaseFinance = true },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (showPlateDialog) {
        PlateStampDialog(
            initialPlate = buildConfig.plateNumber.ifBlank { autoPlate },
            autoPlate = autoPlate,
            feeNote = "Showroom Delivery Tag • Assigned to $selectedDeliveryHubCode",
            onApply = { stamped ->
                buildConfig = buildConfig.copy(plateNumber = stamped)
                showPlateDialog = false
            },
            onDismiss = { showPlateDialog = false },
        )
    }

    pendingPurchaseFinance?.let { isFinance ->
        val payNow = if (isFinance) downPayment else totalPrice
        val loanAdded = if (isFinance) financedAmt else 0.0
        val dailyInt = loanAdded * 0.015
        val deliveryHub = WorldCatalog.hubsByCode[selectedDeliveryHubCode]
        ConfirmSpendDialog(
            title = if (isFinance) "Confirm Fleet Financing" else "Confirm Configured Order",
            subtitle = "${activeModel.modelName} (${buildConfig.equipmentType.displayName})",
            confirmLabel = if (isFinance) "Finance & Deliver" else "Order & Deliver",
            accent = accent,
            icon = if (isFinance) Icons.Rounded.AccountBalance else Icons.Rounded.Payments,
            cashDelta = -payNow,
            currentCash = uiState.cash,
            details = buildList {
                add(SpendDetailLine("Total Build Price", "$${formatCompact(totalPrice)}", InkWhite))
                add(
                    SpendDetailLine(
                        "Delivery Hub",
                        "${deliveryHub?.name ?: selectedDeliveryHubCode} (${selectedDeliveryHubCode}) • ${deliveryHub?.region?.displayName ?: ""}",
                        SignalEmerald,
                    ),
                )
                if (division == TransportMode.ROAD) {
                    add(SpendDetailLine("Engine & Torque", "${buildConfig.engine.displayName} (${liveSpecs.torqueNm} Nm)", HighwayAmber))
                    add(SpendDetailLine("Chassis & Axles", "${buildConfig.chassis.displayName} (GCW ${liveSpecs.gcwTons.toInt()}t)", MaritimeCyan))
                    add(SpendDetailLine("Trailer", RealTrailerCatalog.specFor(buildConfig.equipmentType)?.oemName ?: buildConfig.equipmentType.displayName, buildConfig.equipmentType.accent))
                    add(SpendDetailLine("Cabin & Tanks", "${buildConfig.cabin.shortLabel} • ${buildConfig.tank.shortLabel} (${liveSpecs.maxRangeKm} km)", InkWhite))
                    add(SpendDetailLine("Tires & Plate", "${buildConfig.tire.shortLabel} • $platePreview (Gov Pending)", InkSecondary))
                } else {
                    add(SpendDetailLine("Factory Rig", activeModel.defaultEquipment.displayName, activeModel.defaultEquipment.accent))
                    add(SpendDetailLine("Payload / Speed", "${liveSpecs.payloadTons}t • ${liveSpecs.cruiseSpeedKmh.toInt()} km/h", accent))
                }
                if (isFinance) {
                    add(SpendDetailLine("50% Loan Added", "+$${formatCompact(loanAdded)}", HighwayAmber))
                    add(SpendDetailLine("Est. Interest", "-$${formatCompact(dailyInt)} / day", CriticalCoral))
                }
            },
            warningText = if (isFinance) {
                "Financed balance accrues 1.5% daily interest until repaid in Ledger."
            } else {
                "Assigned temporary plate $platePreview until officially registered at the Government Center."
            },
            onConfirm = {
                pendingPurchaseFinance = null
                onBuyConfigured(
                    activeModel,
                    buildConfig.copy(plateNumber = platePreview),
                    selectedDeliveryHubCode,
                    isFinance,
                )
            },
            onDismiss = { pendingPurchaseFinance = null },
            confirmTestTag = "confirm_vehicle_buy_yes",
        )
    }
}

/**
 * Beveled Game Tuning Bay Tile — horizontal carousel tile replacing stacked webpage cards.
 */
@Composable
fun GamePartTile(
    badge: String,
    title: String,
    metric: String,
    sub: String,
    priceTag: String,
    accent: Color,
    selected: Boolean,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else SlateSurface,
        border = BorderStroke(if (selected) 1.6.dp else 1.dp, if (selected) accent else HairlineBorder),
        modifier = Modifier
            .width(184.dp)
            .fillMaxHeight()
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Metallic Accent Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(if (selected) accent else accent.copy(alpha = 0.35f)),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = badge,
                            style = MonoSmall.copy(color = accent, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (selected) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = accent, modifier = Modifier.size(13.dp))
                        }
                    }
                    Text(
                        text = title,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = metric,
                        style = MonoSmall.copy(color = InkSecondary, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text(
                        text = sub,
                        color = InkMuted,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 6.dp),
                    )
                    Text(
                        text = priceTag,
                        style = MonoSmall.copy(
                            color = if (selected) SignalEmerald else HighwayAmber,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                        ),
                    )
                }
            }
        }
    }
}
