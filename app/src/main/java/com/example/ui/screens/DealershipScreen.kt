package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import com.example.game.TruckSegment
import com.example.game.VehicleCompatibility
import com.example.game.VehiclePhysics
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.media.MediaLibrary
import com.example.media.RigSpriteLibrary
import com.example.ui.components.ConfirmSpendDialog
import com.example.ui.components.ManufacturerLogoBadge
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.PlateStampDialog
import com.example.ui.components.ShowroomAbyss
import com.example.ui.components.ShowroomCashBadge
import com.example.ui.components.ShowroomElevated
import com.example.ui.components.ShowroomHairline
import com.example.ui.components.ShowroomHairlineStrong
import com.example.ui.components.ShowroomModeToggle
import com.example.ui.components.ShowroomPartCard
import com.example.ui.components.ShowroomPurchaseDock
import com.example.ui.components.ShowroomSpecItem
import com.example.ui.components.ShowroomSpotlightBackdrop
import com.example.ui.components.SpendDetailLine
import com.example.ui.components.StandaloneTrailerStoreContent
import com.example.ui.components.StudioCategoryTabBar
import com.example.ui.components.StudioCompactSpecBar
import com.example.ui.components.StudioOptionRow
import com.example.ui.components.StudioPaintAndPlatePanel
import com.example.ui.components.StudioSubSectionPills
import com.example.ui.components.TruckBlueprintStage
import com.example.ui.components.VEHICLE_LIVERY_DETAILS
import com.example.ui.components.resolveLiveryAccent
import com.example.ui.components.studioRenderFor
import com.example.ui.components.studioRenderForModel
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class DealerConfigTab(val label: String) {
    BUILD("BUILD"),
    POWER("POWER"),
    RIG_TIRES("RIG & TIRES"),
    PAINT_ID("PAINT & ID"),
}

/**
 * Obsidian Atelier — Flagship Studio Dealership & Configurator:
 * 1. Minimalist single-row top bar with frosted Back, centered TRUCKS | TRAILERS toggle, and Cash pill.
 * 2. Monumental spotlight hero stage with softbox backdrop, live Modular Rig / 3D Studio switch,
 *    ghost model navigation, stampable plate badge, and editorial hero pricing plaque.
 * 3. Sleek OEM brand wordmark strip + inline model selector chips.
 * 4. 4-column automotive spec ticker with animated slim indicator bars.
 * 5. Underline configurator rail + elevated spotlight part cards.
 * 6. Pinned glass purchase console with always-accessible Delivery Hub dropdown & dual CTAs.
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
    onBuyTrailer: (EquipmentType, String, Boolean) -> Unit = { _, _, _ -> },
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)

    val division = uiState.activeDivision
    val accent = division.accent
    var trailerStoreMode by remember(division) { mutableStateOf(false) }

    val availableCredit = (uiState.creditLimit - uiState.loanDebt).coerceAtLeast(0.0)

    // Unified Showroom Top Bar shared across both TRUCKS and TRAILERS
    if (division == TransportMode.ROAD && trailerStoreMode) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ShowroomAbyss),
        ) {
            StandaloneTrailerStoreContent(
                uiState = uiState,
                onBuyTrailer = onBuyTrailer,
                modifier = Modifier.fillMaxSize(),
            )
            ShowroomTopBar(
                division = division,
                trailerMode = true,
                spareTrailerCount = uiState.spareTrailers.size,
                cash = uiState.cash,
                creditSubLabel = "YARD ${uiState.spareTrailers.size} SPARE",
                accent = accent,
                onSelectMode = { trailerStoreMode = it },
                onClose = onClose,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(),
            )
        }
        return
    }

    var selectedSegment by remember(division) { mutableStateOf(TruckSegment.EUROPE) }
    val segmentCounts = remember {
        TruckSegment.entries.associateWith { seg ->
            WorldCatalog.templates.count { it.mode == TransportMode.ROAD && it.segment == seg }
        }
    }
    val allModeBrands = remember(division) { WorldCatalog.manufacturers.filter { it.mode == division } }
    val brands = remember(division, selectedSegment, allModeBrands) {
        if (division != TransportMode.ROAD) {
            allModeBrands
        } else {
            val brandIdsInSeg = WorldCatalog.templates
                .filter { it.mode == TransportMode.ROAD && it.segment == selectedSegment }
                .map { it.manufacturerId }
                .toSet()
            allModeBrands.filter { it.id in brandIdsInSeg }.ifEmpty { allModeBrands }
        }
    }
    val activeBrand = brands.firstOrNull { it.id == uiState.selectedManufacturerId } ?: brands.first()
    val brandModels = remember(division, selectedSegment, activeBrand.id) {
        if (division == TransportMode.ROAD) {
            WorldCatalog.templates.filter {
                it.mode == division && it.segment == selectedSegment && it.manufacturerId == activeBrand.id
            }.ifEmpty {
                WorldCatalog.templates.filter { it.mode == division && it.manufacturerId == activeBrand.id }
            }
        } else {
            WorldCatalog.templates.filter { it.mode == division && it.manufacturerId == activeBrand.id }
        }
    }
    var selectedModelIdx by remember(activeBrand.id, selectedSegment) { mutableIntStateOf(0) }
    val activeModel = brandModels.getOrElse(selectedModelIdx) { brandModels.first() }
    val hasCalibratedRig = remember(division) {
        division == TransportMode.ROAD
    }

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
    var selectedDeliveryHubCode by remember(ownedHubs) {
        mutableStateOf(
            uiState.hqHubCode.takeIf { code -> ownedHubs.any { it.code == code } }
                ?: ownedHubs.firstOrNull()?.code
                ?: "RTM",
        )
    }

    var buildConfig by remember(activeModel.modelId) {
        mutableStateOf(VehiclePhysics.defaultConfigFor(activeModel))
    }
    var activeConfigTab by remember(division) { mutableStateOf(DealerConfigTab.BUILD) }
    var powerSubTab by remember { mutableIntStateOf(0) } // 0 = Engine, 1 = Chassis, 2 = Fuel Tank
    var rigSubTab by remember { mutableIntStateOf(0) }   // 0 = Trailer, 1 = Cabin, 2 = Tires
    var showRigBay by remember(division, activeModel.modelId) { mutableStateOf(hasCalibratedRig) }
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

    val levelOk = uiState.reputationLevel >= activeModel.minReputation
    val totalPrice = liveSpecs.totalPurchasePrice
    val downPayment = (totalPrice * 0.5).roundToInt().toDouble()
    val financedAmt = totalPrice - downPayment
    val canBuyCash = levelOk && uiState.cash >= totalPrice
    val canFinance = levelOk && uiState.cash >= downPayment && availableCredit >= financedAmt

    val divModels = remember(division) { WorldCatalog.templates.filter { it.mode == division } }
    val maxPayload = (divModels.maxOfOrNull { it.payloadTons } ?: 46.0).coerceAtLeast(liveSpecs.payloadTons)
    val maxSpeed = (divModels.maxOfOrNull { it.cruiseSpeedKmh } ?: 96.0).coerceAtLeast(liveSpecs.cruiseSpeedKmh)
    val maxRange = (divModels.maxOfOrNull { it.maxRangeKm } ?: 4500).coerceAtLeast(liveSpecs.maxRangeKm)
    val maxHp = (EngineOption.entries.maxOfOrNull { it.hp } ?: 770).coerceAtLeast(liveSpecs.horsepower)
    val minBurn = (divModels.minOfOrNull { it.fuelBurnPerKm } ?: 0.20).coerceAtMost(liveSpecs.fuelBurnPerKm)

    val visibleTabs = remember(division) {
        if (division == TransportMode.ROAD) DealerConfigTab.entries
        else listOf(DealerConfigTab.BUILD)
    }
    val liveryPreset = VEHICLE_LIVERY_DETAILS.getOrElse(buildConfig.liveryIndex) { VEHICLE_LIVERY_DETAILS.first() }
    val liveryColor = resolveLiveryAccent(buildConfig.liveryIndex, accent)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShowroomAbyss),
    ) {
        // Dedicated Top Bar outside the image stage so it never overlaps the vehicle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF060B14)),
        ) {
            ShowroomTopBar(
                division = division,
                trailerMode = false,
                spareTrailerCount = uiState.spareTrailers.size,
                cash = uiState.cash,
                creditSubLabel = "CR $${formatCompact(availableCredit)}",
                accent = accent,
                onSelectMode = { trailerStoreMode = it },
                onClose = onClose,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // === 1. MONUMENTAL SPOTLIGHT HERO STAGE (Clean & Unobstructed) ===
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.32f),
        ) {
            ShowroomSpotlightBackdrop(accent = accent)

            if (division == TransportMode.ROAD && showRigBay) {
                TruckBlueprintStage(
                    config = buildConfig,
                    specs = liveSpecs,
                    manufacturerId = activeBrand.id,
                    modelId = activeModel.modelId,
                    isElectric = activeModel.isElectric,
                    platePreview = platePreview,
                    isGovRegistered = false,
                    onPlateClick = { showPlateDialog = true },
                    showTopTelemetry = false,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                AnimatedContent(
                    targetState = activeBrand.id to activeModel.modelId,
                    transitionSpec = {
                        (slideInHorizontally(
                            initialOffsetX = { it / 6 },
                            animationSpec = tween(280, easing = FastOutSlowInEasing),
                        ) + fadeIn(tween(240))) togetherWith (slideOutHorizontally(
                            targetOffsetX = { -it / 6 },
                            animationSpec = tween(200),
                        ) + fadeOut(tween(160)))
                    },
                    label = "showroom_3d_stage",
                    modifier = Modifier.fillMaxSize(),
                ) { (_, _) ->
                    MeridianAsyncImage(
                        modelRes = studioRenderForModel(activeModel),
                        contentDescription = activeModel.modelName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Subtle bottom seam fade only — never covers the vehicle image
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.88f to Color.Transparent,
                                1.0f to ShowroomAbyss,
                            ),
                        ),
                )
            }

            // Compact corner 3D / RIG view toggle pill anchored cleanly at top-right
            if (division == TransportMode.ROAD) {
                Surface(
                    onClick = { showRigBay = !showRigBay },
                    shape = RoundedCornerShape(100.dp),
                    color = Color(0xD80A111D),
                    border = BorderStroke(1.dp, if (showRigBay) MaritimeCyan.copy(alpha = 0.65f) else ShowroomHairlineStrong),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 10.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_xray_blueprint"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = "Toggle stage view",
                            tint = if (showRigBay) MaritimeCyan else InkWhite,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = if (showRigBay) "3D STUDIO" else "RIG BAY",
                            style = MonoSmall.copy(
                                color = if (showRigBay) MaritimeCyan else InkWhite,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                            ),
                        )
                    }
                }
            }

            // Ghost Model Prev/Next Chevrons (when brand has >1 model)
            if (brandModels.size > 1 && !showRigBay) {
                IconButton(
                    onClick = {
                        selectedModelIdx = if (selectedModelIdx == 0) brandModels.lastIndex else selectedModelIdx - 1
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0x88080D16))
                            .border(1.dp, ShowroomHairline, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Previous model", tint = InkWhite)
                    }
                }
                IconButton(
                    onClick = { selectedModelIdx = (selectedModelIdx + 1) % brandModels.size },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0x88080D16))
                            .border(1.dp, ShowroomHairline, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Next model", tint = InkWhite)
                    }
                }
            }
        }

        // === 1B. DEDICATED EDITORIAL IDENTITY & PRICE PLAQUE (Zero Overlap Guarantee) ===
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A111D), Color(0xFF070C14)),
                    ),
                )
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ManufacturerLogoBadge(
                    manufacturerId = activeBrand.id,
                    size = 34.dp,
                    ringColor = if (division == TransportMode.ROAD) liveryColor else accent,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Text(
                            text = "${activeBrand.name.uppercase(Locale.US)} · ${activeBrand.country.uppercase(Locale.US)}",
                            style = MonoSmall.copy(
                                color = accent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.4.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!levelOk) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(HighwayAmber.copy(alpha = 0.16f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                            ) {
                                Icon(Icons.Rounded.Lock, null, tint = HighwayAmber, modifier = Modifier.size(10.dp))
                                Text("LV ${activeModel.minReputation}", style = MonoSmall.copy(color = HighwayAmber, fontSize = 8.sp, fontWeight = FontWeight.Bold))
                            }
                        }
                    }

                    Text(
                        text = activeModel.modelName,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        letterSpacing = (-0.3).sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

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
                                            .width(14.dp)
                                            .height(16.dp)
                                            .background(if (activeModel.isElectric) Color(0xFF059669) else Color(0xFF1D4ED8)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = if (activeModel.isElectric) "EV" else activeModel.segment.badgeCode.take(2),
                                            color = Color.White,
                                            fontSize = 5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                    Text(
                                        text = platePreview,
                                        color = Color(0xFF0F172A),
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    showRigBay = true
                                    activeConfigTab = DealerConfigTab.PAINT_ID
                                },
                                shape = RoundedCornerShape(100.dp),
                                color = Color(0xFF121D30),
                                border = BorderStroke(1.dp, liveryColor.copy(alpha = 0.72f)),
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(liveryPreset.paintColor)
                                            .border(0.8.dp, Color.White.copy(alpha = 0.75f), CircleShape),
                                    )
                                    Text(
                                        text = liveryPreset.name.uppercase(Locale.US),
                                        style = MonoSmall.copy(
                                            color = InkWhite,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        maxLines = 1,
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = activeModel.specTag,
                                style = MonoSmall.copy(
                                    color = InkSecondary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (division == TransportMode.ROAD) "CONFIGURED" else "FACTORY PRICE",
                    style = MonoSmall.copy(
                        color = InkMuted,
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                    ),
                )
                Text(
                    text = "$${formatCompact(totalPrice)}",
                    style = MonoLarge.copy(
                        color = InkWhite,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                val deltaPrice = totalPrice - activeModel.purchasePrice
                if (division == TransportMode.ROAD && abs(deltaPrice) >= 100.0) {
                    Text(
                        text = if (deltaPrice > 0) "+$${formatCompact(deltaPrice)} OPTIONS" else "-$${formatCompact(-deltaPrice)} SAVED",
                        style = MonoSmall.copy(
                            color = if (deltaPrice > 0) HighwayAmber else SignalEmerald,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                    )
                } else if (brandModels.size > 1) {
                    Text(
                        text = "${selectedModelIdx + 1} / ${brandModels.size} MODELS",
                        style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp, letterSpacing = 0.8.sp),
                    )
                }
            }
        }
        HorizontalDivider(color = ShowroomHairline)

        // === 1C. REGIONAL & ELECTRIC FLEET SEGMENT STRIP (10 EU · 10 US · 5 ASIA · 5 EV) ===
        if (division == TransportMode.ROAD) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF060B13))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TruckSegment.entries.forEach { seg ->
                    val active = seg == selectedSegment
                    val count = segmentCounts[seg] ?: 0
                    val segBg by animateColorAsState(
                        targetValue = if (active) seg.accent.copy(alpha = 0.20f) else Color(0xFF0C1320),
                        animationSpec = tween(160),
                        label = "seg_bg_${seg.name}",
                    )
                    Surface(
                        onClick = {
                            selectedSegment = seg
                            selectedModelIdx = 0
                            val firstBrandInSeg = WorldCatalog.templates
                                .firstOrNull { it.mode == TransportMode.ROAD && it.segment == seg }
                                ?.manufacturerId
                            if (firstBrandInSeg != null) {
                                onSelectManufacturer(firstBrandInSeg)
                            }
                        },
                        shape = RoundedCornerShape(100.dp),
                        color = segBg,
                        border = BorderStroke(1.dp, if (active) seg.accent else ShowroomHairline),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("dealer_segment_${seg.name.lowercase(Locale.US)}"),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = seg.shortLabel,
                                style = MonoSmall.copy(
                                    color = if (active) InkWhite else InkSecondary,
                                    fontSize = 8.5.sp,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    letterSpacing = 0.5.sp,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "$count",
                                style = MonoSmall.copy(
                                    color = if (active) seg.accent else InkMuted,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = ShowroomHairline)
        }

        // === 2. CLEAN OEM BRAND & MODEL RIBBON ===
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF070C14))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            brands.forEach { brand ->
                val selected = brand.id == activeBrand.id
                val textColor by animateColorAsState(
                    targetValue = if (selected) InkWhite else InkMuted,
                    animationSpec = tween(160),
                    label = "brand_txt_${brand.id}",
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            onSelectManufacturer(brand.id)
                            selectedModelIdx = 0
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                        .testTag("dealer_brand_${brand.id}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        ManufacturerLogoBadge(
                            manufacturerId = brand.id,
                            size = 18.dp,
                            ringColor = if (selected) accent else Color(0xFF475569),
                        )
                        Text(
                            text = brand.name.uppercase(Locale.US),
                            fontFamily = SpaceGroteskFont,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = textColor,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(if (selected) 24.dp else 0.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(if (selected) accent else Color.Transparent),
                    )
                }
            }

            if (brandModels.size > 1) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .width(1.dp)
                        .height(20.dp)
                        .background(ShowroomHairlineStrong),
                )
                brandModels.forEachIndexed { idx, model ->
                    val active = idx == selectedModelIdx
                    val shortName = model.modelName
                        .removePrefix("Volvo ")
                        .removePrefix("Mercedes-Benz ")
                        .removePrefix("Mercedes ")
                        .removePrefix("Scania ")
                        .removePrefix("MAN ")
                        .removePrefix("Freightliner ")
                        .removePrefix("Kenworth ")
                        .removePrefix("Peterbilt ")
                        .removePrefix("Mack ")
                        .removePrefix("Western Star ")
                        .removePrefix("Mitsubishi Fuso ")
                        .removePrefix("Fuso ")
                        .removePrefix("Hino ")
                        .removePrefix("Isuzu ")
                        .removePrefix("UD ")
                        .removePrefix("Sinotruk ")
                        .removePrefix("Tesla ")
                    Surface(
                        onClick = { selectedModelIdx = idx },
                        shape = RoundedCornerShape(7.dp),
                        color = if (active) accent.copy(alpha = 0.16f) else Color(0x0DFFFFFF),
                        border = BorderStroke(1.dp, if (active) accent.copy(alpha = 0.70f) else ShowroomHairline),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .padding(end = 4.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Text(
                                text = shortName,
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = if (active) InkWhite else InkSecondary,
                                maxLines = 1,
                            )
                            Text(
                                text = "$${formatCompact(model.purchasePrice)}",
                                style = MonoSmall.copy(
                                    color = if (active) accent else InkMuted,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
            }
        }

        // === 3. 4-COLUMN EDITORIAL AUTOMOTIVE SPEC TICKER ===
        val payDiff = ((liveSpecs.payloadTons - stockSpecs.payloadTons) * 10.0).roundToInt() / 10.0
        val spdDiff = (liveSpecs.cruiseSpeedKmh - stockSpecs.cruiseSpeedKmh).roundToInt()
        val rngDiff = liveSpecs.maxRangeKm - stockSpecs.maxRangeKm

        val specItems = remember(liveSpecs, stockSpecs, buildConfig, division, accent, activeModel.isElectric) {
            if (division == TransportMode.ROAD) {
                listOf(
                    ShowroomSpecItem(
                        label = if (activeModel.isElectric || buildConfig.engine.isElectric) "E-DRIVE" else "POWER",
                        value = "${liveSpecs.horsepower} HP",
                        sub = "${liveSpecs.torqueNm} Nm",
                        fraction = liveSpecs.horsepower.toFloat() / maxHp.toFloat(),
                        accent = if (activeModel.isElectric || buildConfig.engine.isElectric) SignalEmerald else HighwayAmber,
                    ),
                    ShowroomSpecItem(
                        label = "PAYLOAD",
                        value = "${liveSpecs.payloadTons}t",
                        sub = "GCW ${liveSpecs.gcwTons.toInt()}t",
                        fraction = (liveSpecs.payloadTons / maxPayload).toFloat(),
                        accent = accent,
                        delta = if (payDiff != 0.0) "${if (payDiff > 0) "+" else ""}$payDiff" else null,
                        deltaPositive = payDiff >= 0.0,
                    ),
                    ShowroomSpecItem(
                        label = "CRUISE",
                        value = "${liveSpecs.cruiseSpeedKmh.toInt()} km/h",
                        sub = if (activeModel.isElectric || buildConfig.engine.isElectric) "CO₂ ZERO" else "${"%.2f".format(liveSpecs.fuelBurnPerKm)} L",
                        fraction = (liveSpecs.cruiseSpeedKmh / maxSpeed).toFloat(),
                        accent = SignalEmerald,
                        delta = if (spdDiff != 0) "${if (spdDiff > 0) "+" else ""}$spdDiff" else null,
                        deltaPositive = spdDiff >= 0,
                    ),
                    ShowroomSpecItem(
                        label = if (activeModel.isElectric || buildConfig.engine.isElectric) "EV RANGE" else "RANGE",
                        value = "${liveSpecs.maxRangeKm} km",
                        sub = if (activeModel.isElectric || buildConfig.engine.isElectric) {
                            when (buildConfig.tank) {
                                TankOption.TANK_600 -> "STD PACK"
                                TankOption.TANK_1000 -> "LR PACK"
                                TankOption.TANK_1450 -> "MAX PACK"
                            }
                        } else buildConfig.tank.shortLabel,
                        fraction = (liveSpecs.maxRangeKm.toDouble() / maxRange).toFloat(),
                        accent = if (activeModel.isElectric || buildConfig.engine.isElectric) SignalEmerald else MaritimeCyan,
                        delta = if (rngDiff != 0) "${if (rngDiff > 0) "+" else ""}$rngDiff" else null,
                        deltaPositive = rngDiff >= 0,
                    ),
                )
            } else {
                listOf(
                    ShowroomSpecItem(
                        label = "CAPACITY",
                        value = "${liveSpecs.payloadTons.toInt()}t",
                        sub = activeModel.defaultEquipment.shortLabel,
                        fraction = (liveSpecs.payloadTons / maxPayload).toFloat(),
                        accent = accent,
                    ),
                    ShowroomSpecItem(
                        label = "CRUISE",
                        value = "${liveSpecs.cruiseSpeedKmh.toInt()} km/h",
                        sub = "km/h",
                        fraction = (liveSpecs.cruiseSpeedKmh / maxSpeed).toFloat(),
                        accent = SignalEmerald,
                    ),
                    ShowroomSpecItem(
                        label = "RANGE",
                        value = "${liveSpecs.maxRangeKm} km",
                        sub = "km max",
                        fraction = (liveSpecs.maxRangeKm.toDouble() / maxRange).toFloat(),
                        accent = MaritimeCyan,
                    ),
                    ShowroomSpecItem(
                        label = "FUEL BURN",
                        value = "${"%.2f".format(liveSpecs.fuelBurnPerKm)} L/km",
                        sub = activeModel.co2Rating,
                        fraction = (minBurn / liveSpecs.fuelBurnPerKm.coerceAtLeast(0.01)).toFloat(),
                        accent = HighwayAmber,
                    ),
                )
            }
        }

        StudioCompactSpecBar(items = specItems)

        // === 4. CLEAN 4-PILLAR STUDIO TABS + SPACIOUS FOCUSED CONFIGURATOR ===
        if (visibleTabs.size > 1) {
            StudioCategoryTabBar(
                labels = visibleTabs.map { it.label },
                selectedIdx = visibleTabs.indexOf(activeConfigTab).coerceAtLeast(0),
                accent = accent,
                testTagPrefix = "dealer_tab_idx",
                onSelect = { idx ->
                    val nextTab = visibleTabs[idx]
                    activeConfigTab = nextTab
                    if (nextTab != DealerConfigTab.BUILD && division == TransportMode.ROAD) {
                        showRigBay = true
                    }
                },
            )
        }

        AnimatedContent(
            targetState = activeConfigTab,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            },
            label = "configurator_body",
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.37f)
                .background(ShowroomAbyss),
        ) { tab ->
            when (tab) {
                DealerConfigTab.BUILD -> {
                    val trailerSpec = RealTrailerCatalog.specFor(buildConfig.equipmentType)
                    val trSprite = RigSpriteLibrary.resolveTrailer(buildConfig.equipmentType)
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (division == TransportMode.ROAD) {
                            item {
                                val isEvBuild = activeModel.isElectric || buildConfig.engine.isElectric
                                val packSummary = if (isEvBuild) {
                                    when (buildConfig.tank) {
                                        TankOption.TANK_600 -> "550 kWh pack"
                                        TankOption.TANK_1000 -> "780 kWh pack"
                                        TankOption.TANK_1450 -> "980 kWh pack"
                                    }
                                } else {
                                    "${buildConfig.tank.liters}L tank"
                                }
                                StudioOptionRow(
                                    eyebrow = if (isEvBuild) "E-DRIVE & AXLES" else "POWERTRAIN & AXLES",
                                    title = "${buildConfig.engine.displayName} · ${buildConfig.chassis.shortLabel}",
                                    specLine = "${liveSpecs.horsepower} HP · GCW ${liveSpecs.gcwTons.toInt()}t · $packSummary",
                                    priceTag = "EDIT",
                                    accent = if (isEvBuild) SignalEmerald else HighwayAmber,
                                    selected = false,
                                    thumbnailRes = MediaLibrary.Parts.forEngine(buildConfig.engine).previewRes,
                                    onClick = {
                                        showRigBay = true
                                        powerSubTab = 0
                                        activeConfigTab = DealerConfigTab.POWER
                                    },
                                )
                            }
                            item {
                                StudioOptionRow(
                                    eyebrow = "SEMI-TRAILER",
                                    title = trailerSpec?.oemName ?: buildConfig.equipmentType.displayName,
                                    specLine = "${trailerSpec?.axleSpec ?: "3-Axle"} · ${"%.2f".format(buildConfig.equipmentType.rateBonus)}× rate · Tare ${trailerSpec?.tareTons ?: 6.8}t",
                                    priceTag = "$${formatCompact(trailerSpec?.trailerPrice ?: 34_000.0)}",
                                    accent = buildConfig.equipmentType.accent,
                                    selected = false,
                                    thumbnailRes = trSprite?.drawableRes,
                                    thumbnailFit = true,
                                    onClick = {
                                        showRigBay = true
                                        rigSubTab = 0
                                        activeConfigTab = DealerConfigTab.RIG_TIRES
                                    },
                                )
                            }
                            item {
                                StudioOptionRow(
                                    eyebrow = "CAB SLEEPER & TIRES",
                                    title = "${buildConfig.cabin.displayName} · ${buildConfig.tire.shortLabel}",
                                    specLine = "Fatigue ${(liveSpecs.fatigueFactor * 100).roundToInt()}% · Grip ${(liveSpecs.gripSafetyFactor * 100).roundToInt()}% · Wear ${(liveSpecs.wearFactor * 100).roundToInt()}%",
                                    priceTag = "EDIT",
                                    accent = SignalEmerald,
                                    selected = false,
                                    thumbnailRes = MediaLibrary.Parts.forTire(buildConfig.tire).previewRes,
                                    onClick = {
                                        showRigBay = true
                                        rigSubTab = 2
                                        activeConfigTab = DealerConfigTab.RIG_TIRES
                                    },
                                )
                            }
                            item {
                                StudioOptionRow(
                                    eyebrow = "PAINT & REGISTRY",
                                    title = "${liveryPreset.name} · $platePreview",
                                    specLine = "${liveryPreset.finishTag} · Upkeep $${liveSpecs.upkeepPerHour.toInt()}/hr",
                                    priceTag = "CUSTOMIZE",
                                    accent = liveryColor,
                                    selected = false,
                                    onClick = {
                                        showRigBay = true
                                        activeConfigTab = DealerConfigTab.PAINT_ID
                                    },
                                )
                            }
                        } else {
                            item {
                                StudioOptionRow(
                                    eyebrow = "FACTORY SPEC",
                                    title = activeModel.defaultEquipment.displayName,
                                    specLine = "${activeModel.payloadTons.toInt()}t · ${activeModel.cruiseSpeedKmh.toInt()} km/h · ${activeModel.engineSpec}",
                                    priceTag = "READY",
                                    accent = accent,
                                    selected = true,
                                    thumbnailRes = studioRenderFor(activeBrand.id, division),
                                    onClick = {},
                                )
                            }
                            item {
                                StudioOptionRow(
                                    eyebrow = "OPERATIONS",
                                    title = "Range & Efficiency",
                                    specLine = "${activeModel.maxRangeKm} km · ${activeModel.fuelBurnPerKm} L/km · ECO ${activeModel.co2Rating}",
                                    priceTag = "$${activeModel.upkeepPerHour.toInt()}/HR",
                                    accent = MaritimeCyan,
                                    selected = false,
                                    onClick = {},
                                )
                            }
                        }
                    }
                }

                DealerConfigTab.POWER -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        val isEvPower = activeModel.isElectric || buildConfig.engine.isElectric
                        StudioSubSectionPills(
                            labels = listOf(if (isEvPower) "E-Drive" else "Engine", "Chassis", if (isEvPower) "Battery" else "Fuel Tank"),
                            selectedIdx = powerSubTab,
                            accent = when (powerSubTab) {
                                0 -> if (isEvPower) SignalEmerald else HighwayAmber
                                1 -> MaritimeCyan
                                else -> if (isEvPower) SignalEmerald else HighwayAmber
                            },
                            onSelect = { powerSubTab = it },
                        )
                        when (powerSubTab) {
                            0 -> {
                                val engines = remember(activeModel.modelId, activeBrand.id, activeModel.isElectric) {
                                    VehicleCompatibility.enginesFor(activeModel.modelId, activeBrand.id, activeModel.isElectric)
                                }
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    items(engines, key = { it.name }) { eng ->
                                        val spdSign = if (eng.speedBonusKmh >= 0) "+" else ""
                                        val displLabel = if (eng.isElectric) "Electric eAxle" else "${eng.displacementL}L"
                                        StudioOptionRow(
                                            eyebrow = "${eng.shortLabel} · ${eng.euroStandard}",
                                            title = eng.displayName,
                                            specLine = "${eng.torqueNm} Nm · $displLabel · Spd $spdSign${eng.speedBonusKmh.toInt()} km/h",
                                            priceTag = if (eng.cost == 0.0) "BASE" else "+$${formatCompact(eng.cost)}",
                                            accent = if (eng.isElectric) SignalEmerald else HighwayAmber,
                                            selected = buildConfig.engine == eng,
                                            thumbnailRes = MediaLibrary.Parts.forEngine(eng).previewRes,
                                            testTag = "dealer_engine_${eng.name.lowercase(Locale.US)}",
                                            onClick = {
                                                val safeEq = if (VehicleCompatibility.trailerLockReason(buildConfig.equipmentType, buildConfig.chassis, eng) != null) {
                                                    activeModel.defaultEquipment.takeIf {
                                                        VehicleCompatibility.trailerLockReason(it, buildConfig.chassis, eng) == null
                                                    } ?: EquipmentType.CURTAINSIDER
                                                } else {
                                                    buildConfig.equipmentType
                                                }
                                                buildConfig = buildConfig.copy(engine = eng, equipmentType = safeEq)
                                            },
                                        )
                                    }
                                    item(key = "oem_specialty_badge") {
                                        StudioOptionRow(
                                            eyebrow = "OEM CERTIFIED SPEC",
                                            title = VehicleCompatibility.specialtyTag(activeModel.modelId),
                                            specLine = if (isEvPower) {
                                                "Factory zero-emission e-drive & HV frame only — no diesel swaps"
                                            } else {
                                                "Authentic ${activeBrand.name} powertrain pool only — no cross-brand swaps"
                                            },
                                            priceTag = "FACTORY",
                                            accent = if (isEvPower) SignalEmerald else MaritimeCyan,
                                            selected = false,
                                            enabled = false,
                                            onClick = {},
                                        )
                                    }
                                }
                            }
                            1 -> {
                                val chassisOptions = remember(activeModel.modelId) {
                                    VehicleCompatibility.chassisFor(activeModel.modelId)
                                }
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    items(chassisOptions, key = { it.name }) { ch ->
                                        StudioOptionRow(
                                            eyebrow = if (isEvPower) {
                                                "${ch.shortLabel} EV FRAME · ${ch.axles} AXLES (${ch.drivenAxles} DRIVEN)"
                                            } else {
                                                "${ch.shortLabel} · ${ch.axles} AXLES (${ch.drivenAxles} DRIVEN)"
                                            },
                                            title = if (isEvPower) "${ch.shortLabel} Electric Frame" else ch.displayName,
                                            specLine = "GCW ${ch.gcwLimitTons.toInt()}t · +${ch.payloadBonusTons.toInt()}t · Wear ${(ch.wearFactor * 100).roundToInt()}% · Grip ${ch.tractionRating}",
                                            priceTag = if (ch.cost == 0.0) "BASE" else "+$${formatCompact(ch.cost)}",
                                            accent = if (isEvPower) SignalEmerald else ch.accent,
                                            selected = buildConfig.chassis == ch,
                                            thumbnailRes = MediaLibrary.Parts.forChassis(ch, isElectric = isEvPower).previewRes,
                                            testTag = "dealer_chassis_${ch.name.lowercase(Locale.US)}",
                                            onClick = {
                                                val safeEq = if (VehicleCompatibility.trailerLockReason(buildConfig.equipmentType, ch, buildConfig.engine) != null) {
                                                    activeModel.defaultEquipment.takeIf {
                                                        VehicleCompatibility.trailerLockReason(it, ch, buildConfig.engine) == null
                                                    } ?: EquipmentType.CURTAINSIDER
                                                } else {
                                                    buildConfig.equipmentType
                                                }
                                                buildConfig = buildConfig.copy(chassis = ch, equipmentType = safeEq)
                                            },
                                        )
                                    }
                                }
                            }
                            else -> {
                                val tankOptions = remember(activeModel.modelId, isEvPower) {
                                    VehicleCompatibility.tanksFor(activeModel.modelId, isElectric = isEvPower)
                                }
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    items(tankOptions, key = { it.name }) { tnk ->
                                        val isEvPack = isEvPower
                                        val eyebrow = if (isEvPack) {
                                            when (tnk) {
                                                TankOption.TANK_600 -> "STD PACK · 550 KWH LFP"
                                                TankOption.TANK_1000 -> "LR PACK · 780 KWH NMC"
                                                TankOption.TANK_1450 -> "MAX PACK · 980 KWH MCS"
                                            }
                                        } else {
                                            "FUEL RESERVE · ${tnk.liters} LITERS"
                                        }
                                        val title = if (isEvPack) {
                                            when (tnk) {
                                                TankOption.TANK_600 -> "550 kWh Regional Battery Pack"
                                                TankOption.TANK_1000 -> "780 kWh Long-Range Battery Pack"
                                                TankOption.TANK_1450 -> "980 kWh Max-Range MCS Pack"
                                            }
                                        } else {
                                            tnk.displayName
                                        }
                                        val note = if (isEvPack) {
                                            when (tnk) {
                                                TankOption.TANK_600 -> "Lightweight urban & regional pack optimizing legal payload capacity."
                                                TankOption.TANK_1000 -> "Balanced multi-module underframe pack for interstate corridor runs."
                                                TankOption.TANK_1450 -> "High-density 1000V megawatt-charge pack delivering maximum zero-emission range."
                                            }
                                        } else {
                                            tnk.engineeringNote
                                        }
                                        StudioOptionRow(
                                            eyebrow = eyebrow,
                                            title = title,
                                            specLine = note,
                                            priceTag = if (tnk.cost == 0.0) "BASE" else "+$${formatCompact(tnk.cost)}",
                                            accent = if (isEvPack) SignalEmerald else HighwayAmber,
                                            selected = buildConfig.tank == tnk,
                                            thumbnailRes = MediaLibrary.Parts.forTank(tnk, isElectric = isEvPack).previewRes,
                                            testTag = "dealer_tank_${tnk.name.lowercase(Locale.US)}",
                                            onClick = { buildConfig = buildConfig.copy(tank = tnk) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                DealerConfigTab.RIG_TIRES -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        StudioSubSectionPills(
                            labels = listOf("Trailer", "Cabin", "Tires"),
                            selectedIdx = rigSubTab,
                            accent = when (rigSubTab) {
                                0 -> buildConfig.equipmentType.accent
                                1 -> SignalEmerald
                                else -> buildConfig.tire.rimAccent
                            },
                            onSelect = { rigSubTab = it },
                        )
                        when (rigSubTab) {
                            0 -> {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    items(EquipmentType.forMode(TransportMode.ROAD), key = { it.name }) { eq ->
                                        val spec = RealTrailerCatalog.specFor(eq)
                                        val trSprite = RigSpriteLibrary.resolveTrailer(eq)
                                        val lockReason = VehicleCompatibility.trailerLockReason(eq, buildConfig.chassis, buildConfig.engine)
                                        StudioOptionRow(
                                            eyebrow = "${eq.shortLabel} · ${spec?.axleSpec ?: "3-Axle"}",
                                            title = spec?.oemName ?: eq.displayName,
                                            specLine = if (lockReason != null) {
                                                "$lockReason · ${"%.2f".format(eq.rateBonus)}× rate"
                                            } else {
                                                "${"%.2f".format(eq.rateBonus)}× rate · Tare ${spec?.tareTons ?: 6.8}t · ${eq.tagline}"
                                            },
                                            priceTag = if (lockReason != null) "LOCKED" else "$${formatCompact(spec?.trailerPrice ?: 34_000.0)}",
                                            accent = if (lockReason != null) Color(0xFF64748B) else eq.accent,
                                            selected = buildConfig.equipmentType == eq,
                                            enabled = lockReason == null,
                                            thumbnailRes = trSprite?.drawableRes,
                                            thumbnailFit = true,
                                            testTag = "dealer_trailer_${eq.name.lowercase(Locale.US)}",
                                            onClick = {
                                                if (lockReason == null) {
                                                    buildConfig = buildConfig.copy(equipmentType = eq)
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                            1 -> {
                                val cabinOptions = remember(activeModel.modelId) {
                                    VehicleCompatibility.cabinsFor(activeModel.modelId)
                                }
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    items(cabinOptions, key = { it.name }) { cab ->
                                        StudioOptionRow(
                                            eyebrow = "SLEEPER CAB · ${cab.sleeperBunks} BUNK",
                                            title = cab.displayName,
                                            specLine = "Fatigue ${(cab.fatigueFactor * 100).roundToInt()}% · Aero ${(cab.aeroFuelFactor * 100).roundToInt()}% · ${cab.engineeringNote}",
                                            priceTag = if (cab.cost == 0.0) "BASE" else "+$${formatCompact(cab.cost)}",
                                            accent = SignalEmerald,
                                            selected = buildConfig.cabin == cab,
                                            thumbnailRes = MediaLibrary.Parts.forCabin(cab).previewRes,
                                            testTag = "dealer_cabin_${cab.name.lowercase(Locale.US)}",
                                            onClick = { buildConfig = buildConfig.copy(cabin = cab) },
                                        )
                                    }
                                }
                            }
                            else -> {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    items(TireOption.entries, key = { it.name }) { tir ->
                                        StudioOptionRow(
                                            eyebrow = "TIRES · ${tir.shortLabel}",
                                            title = tir.displayName,
                                            specLine = "Grip ${(tir.gripSafetyFactor * 100).roundToInt()}% · Fuel Burn ${(tir.rollingFuelFactor * 100).roundToInt()}% · ${tir.engineeringNote}",
                                            priceTag = if (tir.cost == 0.0) "BASE" else "+$${formatCompact(tir.cost)}",
                                            accent = tir.rimAccent,
                                            selected = buildConfig.tire == tir,
                                            thumbnailRes = MediaLibrary.Parts.forTire(tir).previewRes,
                                            testTag = "dealer_tire_${tir.name.lowercase(Locale.US)}",
                                            onClick = { buildConfig = buildConfig.copy(tire = tir) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                DealerConfigTab.PAINT_ID -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        StudioPaintAndPlatePanel(
                            selectedLiveryIndex = buildConfig.liveryIndex,
                            brandAccent = accent,
                            platePreview = platePreview,
                            isGovRegistered = false,
                            plateEnabled = true,
                            plateSubLabel = "Tap to customize showroom delivery plate",
                            platePriceLabel = "STAMP",
                            plateTestTag = "dealer_plate_stamp_tile",
                            onSelectLivery = { idx -> buildConfig = buildConfig.copy(liveryIndex = idx) },
                            onPlateClick = { showPlateDialog = true },
                        )
                    }
                }
            }
        }

        // === 5. FLAGSHIP PINNED PURCHASE CONSOLE (Always-Visible Hub Dropdown + Dual CTAs) ===
        ShowroomPurchaseDock(
            ownedHubs = ownedHubs,
            selectedHubCode = selectedDeliveryHubCode,
            hqHubCode = uiState.hqHubCode,
            hubMetaText = { hub ->
                val stationed = uiState.fleet.count { it.currentHubCode == hub.code }
                "${hub.region.displayName} · Lv ${uiState.hubLevelOf(hub.code)} · $stationed stationed"
            },
            onSelectHub = { selectedDeliveryHubCode = it },
            hubDropdownTag = "dealer_hub_dropdown",
            hubItemTag = { hub -> "dealer_delivery_hub_${hub.code}" },
            primaryLabel = "ORDER",
            primaryAmount = totalPrice,
            primarySub = if (levelOk) "CASH PURCHASE" else "REQ. LV ${activeModel.minReputation}",
            primaryAccent = accent,
            primaryEnabled = canBuyCash,
            primaryTag = "buy_cash_${activeModel.modelId}",
            onPrimaryClick = { pendingPurchaseFinance = false },
            secondaryLabel = "FINANCE",
            secondaryAmount = downPayment,
            secondarySub = "50% DOWN · 1.5%/DAY",
            secondaryEnabled = canFinance,
            secondaryTag = "finance_50_${activeModel.modelId}",
            onSecondaryClick = { pendingPurchaseFinance = true },
            rightBadgeText = if (division == TransportMode.ROAD) "PLATE: $platePreview" else "FREE DELIVERY",
            rightBadgeColor = if (division == TransportMode.ROAD) HighwayAmber else SignalEmerald,
            onRightBadgeClick = if (division == TransportMode.ROAD) ({ showPlateDialog = true }) else null,
        )
    }

    if (showPlateDialog) {
        PlateStampDialog(
            initialPlate = buildConfig.plateNumber.ifBlank { autoPlate },
            autoPlate = autoPlate,
            feeNote = "Showroom Delivery Tag · Assigned to $selectedDeliveryHubCode",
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
                        "${deliveryHub?.name ?: selectedDeliveryHubCode} ($selectedDeliveryHubCode) · ${deliveryHub?.region?.displayName ?: ""}",
                        SignalEmerald,
                    ),
                )
                if (division == TransportMode.ROAD) {
                    add(SpendDetailLine("Engine & Torque", "${buildConfig.engine.displayName} (${liveSpecs.torqueNm} Nm)", HighwayAmber))
                    add(SpendDetailLine("Chassis & Axles", "${buildConfig.chassis.displayName} (GCW ${liveSpecs.gcwTons.toInt()}t)", MaritimeCyan))
                    add(SpendDetailLine("Trailer", RealTrailerCatalog.specFor(buildConfig.equipmentType)?.oemName ?: buildConfig.equipmentType.displayName, buildConfig.equipmentType.accent))
                    add(SpendDetailLine("Cabin & Tanks", "${buildConfig.cabin.shortLabel} · ${buildConfig.tank.shortLabel} (${liveSpecs.maxRangeKm} km)", InkWhite))
                    add(SpendDetailLine("Tires & Plate", "${buildConfig.tire.shortLabel} · $platePreview (Gov Pending)", InkSecondary))
                } else {
                    add(SpendDetailLine("Factory Rig", activeModel.defaultEquipment.displayName, activeModel.defaultEquipment.accent))
                    add(SpendDetailLine("Payload / Speed", "${liveSpecs.payloadTons}t · ${liveSpecs.cruiseSpeedKmh.toInt()} km/h", accent))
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

@Composable
private fun ShowroomTopBar(
    division: TransportMode,
    trailerMode: Boolean,
    spareTrailerCount: Int,
    cash: Double,
    creditSubLabel: String,
    accent: Color,
    onSelectMode: (Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("close_dealership_button"),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC0A111D))
                    .border(1.dp, ShowroomHairlineStrong, CircleShape),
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

        if (division == TransportMode.ROAD) {
            ShowroomModeToggle(
                trailerMode = trailerMode,
                spareTrailerCount = spareTrailerCount,
                accent = accent,
                onSelect = onSelectMode,
            )
        } else {
            Text(
                text = when (division) {
                    TransportMode.SEA -> "NAVAL SHIPYARD"
                    TransportMode.AIR -> "CARGO HANGAR"
                    TransportMode.ROAD -> "SHOWROOM"
                },
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.8.sp,
                color = InkWhite,
            )
        }

        ShowroomCashBadge(
            cash = cash,
            subLabel = creditSubLabel,
            modifier = Modifier.padding(end = 4.dp),
        )
    }
}

/**
 * Shared studio tuning bay tile (kept exported for FleetScreen Workshop Bay compatibility).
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
    thumbnailRes: Int? = null,
    thumbnailFit: Boolean = false,
    paintSwatch: Color? = null,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color(0xFF131F32) else ShowroomElevated,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else HairlineBorder),
        modifier = Modifier
            .width(188.dp)
            .fillMaxHeight()
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (thumbnailRes != null) {
                MeridianAsyncImage(
                    modelRes = thumbnailRes,
                    contentDescription = null,
                    contentScale = if (thumbnailFit) ContentScale.Fit else ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = if (thumbnailFit) 32.dp else 24.dp,
                            top = if (thumbnailFit) 12.dp else 0.dp,
                            bottom = if (thumbnailFit) 10.dp else 0.dp,
                            end = if (thumbnailFit) 6.dp else 0.dp,
                        ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to (if (selected) Color(0xF0101A2B) else Color(0xF20C1320)),
                                0.56f to Color(0xC80C1320),
                                1.0f to Color(0x40070C15),
                            ),
                        ),
                )
            } else if (paintSwatch != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                0.0f to paintSwatch.copy(alpha = 0.78f),
                                0.32f to Color.White.copy(alpha = 0.52f),
                                0.60f to paintSwatch,
                                1.0f to Color(0xFF060A12),
                            ),
                        )
                        .border(1.5.dp, Color.White.copy(alpha = if (selected) 0.9f else 0.32f), CircleShape),
                )
            }
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .background(if (selected) accent else ShowroomHairline),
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
}
