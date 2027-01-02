package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.GameSfx
import com.example.audio.MeridianAudioManager
import com.example.game.ChassisConfig
import com.example.game.ComputedVehicleSpecs
import com.example.game.RealTrailerCatalog
import com.example.game.TankOption
import com.example.game.TireOption
import com.example.game.TruckBuildConfig
import com.example.media.RigSpriteLibrary
import com.example.media.RigTrailerSprite
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Photorealistic Modular Side-Profile Layered Rig Bay.
 * Composites real studio-cutout bare tractor heads and semi-trailers over an atmospheric
 * cyclorama studio floor with dynamic mirrored reflections, grounded contact shadows,
 * volumetric LED headlights, suspension-bounce hitching physics, air-brake SFX,
 * an unattached BOBTAIL head state, and an optional translucent CAD engineering overlay.
 */
@Composable
fun ModularRigStage(
    config: TruckBuildConfig,
    specs: ComputedVehicleSpecs,
    manufacturerId: String,
    modelId: String? = null,
    isElectric: Boolean = false,
    platePreview: String,
    isGovRegistered: Boolean = false,
    onPlateClick: (() -> Unit)? = null,
    initialDetached: Boolean = false,
    showTopTelemetry: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current

    var isDetached by remember { mutableStateOf(initialDetached) }
    var showCadOverlay by remember { mutableStateOf(false) }

    val headSprite = remember(modelId, manufacturerId, isElectric) {
        RigSpriteLibrary.resolveHeadForModel(modelId, manufacturerId, isElectric)
    }
    val targetTrailerSprite = remember(config.equipmentType) {
        RigSpriteLibrary.resolveTrailer(config.equipmentType)
    }

    // Active trailer currently rendered on stage (lags behind targetTrailerSprite during swap animation)
    var renderedTrailer by remember { mutableStateOf<RigTrailerSprite?>(if (initialDetached) null else targetTrailerSprite) }
    var isFirstComposition by remember { mutableStateOf(true) }

    // 0f = locked onto tractor fifth-wheel, 1f = completely rolled off-stage left
    val trailerSlideFraction = remember { Animatable(if (initialDetached) 1.0f else 0.0f) }
    // Vertical suspension dip (in dp) triggered when trailer kingpin slams onto the fifth-wheel
    val suspensionBounceDp = remember { Animatable(0f) }
    // Glowing spark/lock flare at the fifth-wheel joint (0..1)
    val lockFlareAlpha = remember { Animatable(0f) }
    // Subtle headlamp high-beam flash on hitch lock
    val headlightBoost = remember { Animatable(0f) }

    // Option-A Chassis Axle & Fuel Tank Live Transition States
    val thirdAxleProgress = remember {
        Animatable(if (config.chassis.axles >= 3) 1f else 0f)
    }
    val fourthAxleProgress = remember {
        Animatable(if (config.chassis.axles >= 4) 1f else 0f)
    }
    val chassisLockFlash = remember { Animatable(0f) }
    var isFirstChassis by remember { mutableStateOf(true) }

    val tankLengthAnim = remember { Animatable(config.tank.visualLengthRatio) }
    val tankSheenProgress = remember { Animatable(0f) }
    val tankLockFlash = remember { Animatable(0f) }
    var isFirstTank by remember { mutableStateOf(true) }

    // Tire Swap & Alloy Wheel Live Transition States
    val tireSwapProgress = remember { Animatable(1f) }
    val tireTorqueFlash = remember { Animatable(0f) }
    var previousTireOption by remember { mutableStateOf(config.tire) }
    var activeTireTracker by remember { mutableStateOf(config.tire) }
    var isFirstTire by remember { mutableStateOf(true) }

    // Engine Powertrain (V8 Stacks, X-Ray Cutaway & Recoil) Transition States
    val exhaustStackProgress = remember { Animatable(if (config.engine.hp >= 640) 1f else 0f) }
    val exhaustPuffProgress = remember { Animatable(0f) }
    val engineXrayAlpha = remember { Animatable(0f) }
    var previousEngineHp by remember { mutableStateOf(config.engine.hp) }
    var isEngineUpgrade by remember { mutableStateOf(true) }
    var isFirstEngine by remember { mutableStateOf(true) }

    // Real Metallic Cab Paint & Spray-Booth Clearcoat Sweep States
    val paintedHeadBmp = rememberPaintedHeadBitmap(
        rigKey = headSprite.rigKey,
        drawableRes = headSprite.drawableRes,
        liveryIndex = config.liveryIndex,
    )
    val paintSweepProgress = remember { Animatable(0f) }
    var isFirstLivery by remember { mutableStateOf(true) }

    // Brief floating hardware swap callout pill (auto-hides after 1.7s)
    var swapCallout by remember { mutableStateOf<Pair<String, Color>?>(null) }

    LaunchedEffect(config.chassis) {
        val targetThird = if (config.chassis.axles >= 3) 1f else 0f
        val targetFourth = if (config.chassis.axles >= 4) 1f else 0f
        if (isFirstChassis) {
            isFirstChassis = false
            thirdAxleProgress.snapTo(targetThird)
            fourthAxleProgress.snapTo(targetFourth)
            return@LaunchedEffect
        }
        swapCallout = "${config.chassis.shortLabel} ${config.chassis.displayName.uppercase()} · ${config.chassis.gcwLimitTons.toInt()}T GCW" to config.chassis.accent
        launch { MeridianAudioManager.playSfx(GameSfx.AIR_BRAKE_DISPATCH) }
        launch {
            thirdAxleProgress.animateTo(
                targetValue = targetThird,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 210f),
            )
        }
        launch {
            if (targetFourth > 0f) delay(95)
            fourthAxleProgress.animateTo(
                targetValue = targetFourth,
                animationSpec = spring(dampingRatio = 0.66f, stiffness = 200f),
            )
        }
        launch {
            delay(if (targetThird > 0f) 110 else 0)
            suspensionBounceDp.animateTo(3.4f, tween(80))
            suspensionBounceDp.animateTo(-1.2f, tween(100))
            suspensionBounceDp.animateTo(0f, spring(dampingRatio = 0.60f, stiffness = 280f))
        }
        launch {
            chassisLockFlash.snapTo(1f)
            chassisLockFlash.animateTo(0f, tween(680, easing = FastOutSlowInEasing))
        }
        delay(1750)
        if (swapCallout?.first?.startsWith(config.chassis.shortLabel) == true) {
            swapCallout = null
        }
    }

    LaunchedEffect(config.tank) {
        val targetLen = config.tank.visualLengthRatio
        if (isFirstTank) {
            isFirstTank = false
            tankLengthAnim.snapTo(targetLen)
            return@LaunchedEffect
        }
        val packLabel = if (isElectric || headSprite.isElectric || config.engine.isElectric) {
            when (config.tank) {
                TankOption.TANK_600 -> "STD PACK · 550 KWH BATTERY"
                TankOption.TANK_1000 -> "LR PACK · 780 KWH BATTERY"
                TankOption.TANK_1450 -> "MAX PACK · 980 KWH BATTERY"
            }
        } else {
            "${config.tank.shortLabel} · ${config.tank.displayName.uppercase()}"
        }
        swapCallout = packLabel to (if (isElectric || headSprite.isElectric) SignalEmerald else HighwayAmber)
        launch { MeridianAudioManager.playSfx(GameSfx.WRENCH_INSTALL) }
        launch {
            tankLengthAnim.animateTo(
                targetValue = targetLen,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f),
            )
        }
        launch {
            tankSheenProgress.snapTo(0f)
            tankSheenProgress.animateTo(1f, tween(640, easing = FastOutSlowInEasing))
            tankSheenProgress.snapTo(0f)
        }
        launch {
            tankLockFlash.snapTo(1f)
            tankLockFlash.animateTo(0f, tween(580, easing = FastOutSlowInEasing))
        }
        delay(1750)
        if (swapCallout?.first?.startsWith(config.tank.shortLabel) == true) {
            swapCallout = null
        }
    }

    LaunchedEffect(config.tire) {
        if (isFirstTire) {
            isFirstTire = false
            activeTireTracker = config.tire
            previousTireOption = config.tire
            tireSwapProgress.snapTo(1f)
            return@LaunchedEffect
        }
        previousTireOption = activeTireTracker
        activeTireTracker = config.tire
        val tireTag = when (config.tire) {
            TireOption.TIRE_ALL_ROUTE -> "OEM HIGHWAY"
            TireOption.TIRE_ECO_ROLL -> "-8% DIESEL"
            TireOption.TIRE_HEAVY_GRIP -> "+24% GRIP"
            TireOption.TIRE_HIGH_SPEED -> "+2.5 KM/H"
        }
        swapCallout = "${config.tire.shortLabel} · $tireTag" to config.tire.rimAccent
        launch { MeridianAudioManager.playSfx(GameSfx.WRENCH_INSTALL) }
        // Synchronized workshop micro-lift across tractor & trailer fifth-wheel
        launch {
            suspensionBounceDp.animateTo(-2.5f, tween(130, easing = FastOutSlowInEasing))
            delay(460)
            suspensionBounceDp.animateTo(1.3f, tween(90))
            suspensionBounceDp.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = 270f))
        }
        launch {
            tireSwapProgress.snapTo(0f)
            tireSwapProgress.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
        }
        launch {
            delay(450)
            tireTorqueFlash.snapTo(1f)
            tireTorqueFlash.animateTo(0f, tween(520, easing = FastOutSlowInEasing))
        }
        delay(1750)
        if (swapCallout?.first?.startsWith(config.tire.shortLabel) == true) {
            swapCallout = null
        }
    }

    LaunchedEffect(config.engine) {
        if (isFirstEngine) {
            isFirstEngine = false
            previousEngineHp = config.engine.hp
            exhaustStackProgress.snapTo(if (config.engine.hp >= 640) 1f else 0f)
            return@LaunchedEffect
        }
        val upgrading = config.engine.hp >= previousEngineHp
        val hpDelta = abs(config.engine.hp - previousEngineHp)
        isEngineUpgrade = upgrading
        previousEngineHp = config.engine.hp

        val engineCalloutColor = when {
            !upgrading -> MaritimeCyan
            config.engine.hp >= 640 -> Color(0xFFFF7043)
            else -> HighwayAmber
        }
        val calloutText = if (upgrading) {
            "${config.engine.shortLabel} · +$hpDelta HP UPGRADE"
        } else {
            "${config.engine.shortLabel} · ECO TUNED"
        }
        swapCallout = calloutText to engineCalloutColor
        launch {
            MeridianAudioManager.playSfx(
                if (upgrading) GameSfx.AIR_BRAKE_DISPATCH else GameSfx.WRENCH_INSTALL,
            )
        }
        launch {
            exhaustStackProgress.animateTo(
                targetValue = if (config.engine.hp >= 640) 1f else 0f,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 215f),
            )
        }
        if (upgrading && config.engine.hp >= 640) {
            launch {
                delay(210)
                exhaustPuffProgress.snapTo(0f)
                exhaustPuffProgress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
                exhaustPuffProgress.snapTo(0f)
            }
        }
        // Temporary 1.5s auto-dissolving hood X-ray engine cutaway
        launch {
            engineXrayAlpha.snapTo(0f)
            engineXrayAlpha.animateTo(0.92f, tween(210, easing = FastOutSlowInEasing))
            delay(910)
            engineXrayAlpha.animateTo(0f, tween(390, easing = FastOutSlowInEasing))
        }
        launch {
            if (upgrading) {
                suspensionBounceDp.animateTo(2.4f, tween(75))
                suspensionBounceDp.animateTo(-1.1f, tween(95))
                suspensionBounceDp.animateTo(0f, spring(dampingRatio = 0.60f, stiffness = 270f))
            } else {
                suspensionBounceDp.animateTo(-0.9f, tween(110))
                suspensionBounceDp.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 230f))
            }
        }
        if (upgrading) {
            launch {
                headlightBoost.snapTo(0.58f)
                headlightBoost.animateTo(0f, tween(480))
            }
        }
        delay(1750)
        if (swapCallout?.first?.startsWith(config.engine.shortLabel) == true) {
            swapCallout = null
        }
    }

    // Animate hitching, detaching, and live trailer swaps with realistic air-brake SFX + physics
    LaunchedEffect(targetTrailerSprite?.equipmentType, isDetached) {
        if (isFirstComposition) {
            isFirstComposition = false
            renderedTrailer = if (isDetached) null else targetTrailerSprite
            trailerSlideFraction.snapTo(if (isDetached) 1f else 0f)
            return@LaunchedEffect
        }

        if (isDetached) {
            // Unlatch flare + roll trailer off left
            launch {
                MeridianAudioManager.playSfx(GameSfx.AIR_BRAKE_DISPATCH)
                lockFlareAlpha.snapTo(0.85f)
                lockFlareAlpha.animateTo(0f, tween(360))
            }
            // Slight suspension relief hop upward when weight leaves fifth-wheel
            launch {
                suspensionBounceDp.animateTo(-3.5f, spring(stiffness = 380f))
                suspensionBounceDp.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 260f))
            }
            trailerSlideFraction.animateTo(
                targetValue = 1.05f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
            )
            renderedTrailer = null
        } else {
            val swappingDifferent = renderedTrailer != null &&
                renderedTrailer?.equipmentType != targetTrailerSprite?.equipmentType
            if (swappingDifferent) {
                // Roll old trailer out to the left smoothly
                trailerSlideFraction.animateTo(
                    targetValue = 1.05f,
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                )
            } else if (renderedTrailer == null) {
                trailerSlideFraction.snapTo(1.05f)
            }

            renderedTrailer = targetTrailerSprite
            if (targetTrailerSprite != null) {
                delay(40)
                // Heavy steel trailer backs/glides in and locks onto the fifth-wheel
                trailerSlideFraction.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = 185f,
                    ),
                )
                // Impact feedback: pneumatic air-brake hiss, lock spark, suspension dip & headlamp blink
                launch { MeridianAudioManager.playSfx(GameSfx.AIR_BRAKE_DISPATCH) }
                launch {
                    lockFlareAlpha.snapTo(1f)
                    lockFlareAlpha.animateTo(0f, tween(520, easing = FastOutSlowInEasing))
                }
                launch {
                    suspensionBounceDp.animateTo(4.2f, tween(80))
                    suspensionBounceDp.animateTo(-1.4f, tween(110))
                    suspensionBounceDp.animateTo(0f, spring(dampingRatio = 0.62f, stiffness = 280f))
                }
                launch {
                    headlightBoost.snapTo(1f)
                    headlightBoost.animateTo(0f, tween(600))
                }
            }
        }
    }

    val liveryPreset = VEHICLE_LIVERY_DETAILS.getOrElse(config.liveryIndex) { VEHICLE_LIVERY_DETAILS.first() }
    val targetLiveryColor = resolveLiveryAccent(config.liveryIndex, headSprite.brandAccent)
    val animLivery by animateColorAsState(
        targetValue = targetLiveryColor,
        animationSpec = tween(300),
        label = "rig_livery",
    )

    LaunchedEffect(config.liveryIndex) {
        if (isFirstLivery) {
            isFirstLivery = false
            return@LaunchedEffect
        }
        val paintLabel = "${liveryPreset.name.uppercase(Locale.US)} · ${liveryPreset.finishTag.uppercase(Locale.US)}"
        swapCallout = paintLabel to targetLiveryColor
        launch { MeridianAudioManager.playSfx(GameSfx.WRENCH_INSTALL) }
        launch {
            paintSweepProgress.snapTo(0f)
            paintSweepProgress.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
            paintSweepProgress.snapTo(0f)
        }
        delay(1750)
        if (swapCallout?.first == paintLabel) {
            swapCallout = null
        }
    }
    val engineCoreColor by animateColorAsState(
        targetValue = when {
            config.engine.hp >= 700 -> Color(0xFFFF6D3B)
            config.engine.hp >= 580 -> HighwayAmber
            else -> MaritimeCyan
        },
        animationSpec = tween(260),
        label = "rig_engine_color",
    )

    // Smooth camera framing transition: centers tractor when bobtail, expands full rig when hitched
    val hitchedViewWeight by animateFloatAsState(
        targetValue = if (!isDetached && renderedTrailer != null) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 170f),
        label = "rig_camera_framing",
    )

    // Continuous alive studio telemetry: HP-scaled diesel idle micro-vibration (minimal silent hum for EV)
    val isEvActive = isElectric || headSprite.isElectric || config.engine.isElectric
    val idleTargetAmp by animateFloatAsState(
        targetValue = when {
            isEvActive -> 0.14f
            config.engine.hp >= 750 -> 0.85f
            config.engine.hp >= 640 -> 0.72f
            config.engine.hp >= 520 -> 0.58f
            else -> 0.42f
        },
        animationSpec = tween(260),
        label = "diesel_idle_amp",
    )
    val idleCycleMs = when {
        isEvActive -> 360
        config.engine.hp >= 750 -> 130
        config.engine.hp >= 640 -> 155
        config.engine.hp >= 520 -> 185
        else -> 220
    }
    val infinite = rememberInfiniteTransition(label = "rig_idle")
    val idleUnitBob by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(idleCycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "diesel_idle_bob",
    )
    val idleBob = idleUnitBob * idleTargetAmp
    val windPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 72f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cad_wind_phase",
    )

    val trailerSpec = RealTrailerCatalog.specFor(config.equipmentType)
    val activeTrailer = if (!isDetached) renderedTrailer else null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to Color(0xFF040912),
                    0.50f to Color(0xFF091423),
                    0.78f to Color(0xFF0D1B2E),
                    1.0f to Color(0xFF04080F),
                ),
            )
            .clip(RoundedCornerShape(0.dp)),
    ) {
        // 1. Studio Cyclorama Volumetric Overhead Softbox + Livery Rim Glow + Horizon Floor Line
        Canvas(modifier = Modifier.fillMaxSize()) {
            val floorY = size.height * 0.765f

            // Overhead studio softbox spotlight cone
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1E3A5F).copy(alpha = 0.42f),
                        animLivery.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.54f, size.height * 0.16f),
                    radius = size.width * 0.68f,
                ),
            )

            // Subtle floor specular sheen band (wet-look obsidian showroom floor)
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to animLivery.copy(alpha = 0.14f),
                    0.35f to Color(0xFF0F223A).copy(alpha = 0.36f),
                    1.0f to Color(0xFF03070E),
                ),
                topLeft = Offset(0f, floorY),
                size = Size(size.width, size.height - floorY),
            )

            // Crisp studio bay floor LED accent bar
            drawLine(
                brush = Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.18f to animLivery.copy(alpha = 0.38f),
                    0.5f to Color(0xFF93C5FD).copy(alpha = 0.62f),
                    0.82f to animLivery.copy(alpha = 0.38f),
                    1.0f to Color.Transparent,
                ),
                start = Offset(0f, floorY),
                end = Offset(size.width, floorY),
                strokeWidth = 1.6.dp.toPx(),
            )

            // Subtle perspective bay grid ONLY when CAD Overlay is enabled
            if (showCadOverlay) {
                val step = 26.dp.toPx()
                var gx = 0f
                while (gx < size.width) {
                    drawLine(
                        color = MaritimeCyan.copy(alpha = 0.10f),
                        start = Offset(gx, 0f),
                        end = Offset(gx, floorY),
                        strokeWidth = 1f,
                    )
                    gx += step
                }
                var gy = step
                while (gy < floorY) {
                    drawLine(
                        color = MaritimeCyan.copy(alpha = 0.08f),
                        start = Offset(0f, gy),
                        end = Offset(size.width, gy),
                        strokeWidth = 1f,
                    )
                    gy += step
                }
            }
        }

        // 2. Dynamic Layer Composition Stage (Real Tractors + Real Trailers + Floor Reflections)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
        ) {
            val stageW = constraints.maxWidth.toFloat().coerceAtLeast(100f)
            val stageH = constraints.maxHeight.toFloat().coerceAtLeast(100f)
            val floorY = stageH * 0.765f
            val availableRigHeight = (floorY - stageH * 0.18f).coerceAtLeast(48f)

            // Per-tractor fifth-wheel saddle vertical multiplier so every trailer's apron rests flush on saddle
            val saddleScale = headSprite.fifthWheelHeightFromBottom / 0.323f
            val stretchFraction = headSprite.chassisAnchors.ballastStretchRatio *
                fourthAxleProgress.value.coerceIn(0f, 1f)
            val stretchUnits = headSprite.aspectRatio * stretchFraction

            // Reference sizing for HITChED full combination (exact millimeter alignment!)
            val refTrailer = renderedTrailer ?: targetTrailerSprite
            val hitchedHeadHeight = if (refTrailer != null) {
                val trailerHeightRatio = refTrailer.relativeHeightToHead * saddleScale
                val trailerWidthUnits = refTrailer.aspectRatio * trailerHeightRatio
                val kpFromRightUnits = trailerWidthUnits * refTrailer.kingpinFromRightFraction
                val trailerLeftOfKpUnits = trailerWidthUnits - kpFromRightUnits
                val headWidthUnits = headSprite.aspectRatio
                val headRightOfFwUnits = headWidthUnits * (1f - headSprite.fifthWheelXFraction) + stretchUnits
                val totalUnits = (trailerLeftOfKpUnits + headRightOfFwUnits).coerceAtLeast(headWidthUnits + stretchUnits)

                val maxByWidth = (stageW * 0.94f) / totalUnits
                val maxByHeight = (availableRigHeight * 0.95f) / maxOf(1f, trailerHeightRatio * refTrailer.wheelBottomY)
                minOf(maxByHeight, maxByWidth)
            } else {
                availableRigHeight * 0.95f
            }

            // Solo bobtail sizing (majestically fills center stage!)
            val soloHeadHeight = minOf(
                availableRigHeight * 0.96f,
                (stageW * 0.58f) / (headSprite.aspectRatio + stretchUnits),
            )

            val headH = lerpF(soloHeadHeight, hitchedHeadHeight, hitchedViewWeight)
            val headW = headH * headSprite.aspectRatio
            val stretchPx = headW * stretchFraction

            // Compute tractor horizontal position (centered solo vs fifth-wheel anchored hitched)
            val soloHeadLeft = (stageW - (headW + stretchPx)) * 0.5f
            val hitchedHeadLeft = if (refTrailer != null) {
                val th = headH * refTrailer.relativeHeightToHead * saddleScale
                val tw = th * refTrailer.aspectRatio
                val kpFromRight = tw * refTrailer.kingpinFromRightFraction
                val trailerLeftOfKp = tw - kpFromRight
                val headRightOfFw = headW * (1f - headSprite.fifthWheelXFraction) + stretchPx
                val totalRigW = trailerLeftOfKp + headRightOfFw
                val rigStart = (stageW - totalRigW) * 0.5f
                val fifthWheelX = rigStart + trailerLeftOfKp
                fifthWheelX - headW * headSprite.fifthWheelXFraction
            } else {
                soloHeadLeft
            }

            val headLeftPx = lerpF(soloHeadLeft, hitchedHeadLeft, hitchedViewWeight)
            val headTopPx = floorY - headH
            val suspensionPx = with(density) { suspensionBounceDp.value.dp.toPx() }
            val idleBobPx = with(density) { idleBob.dp.toPx() }
            val fifthWheelCanvasX = headLeftPx + headW * headSprite.fifthWheelXFraction
            val fifthWheelCanvasY = floorY - headH * headSprite.fifthWheelHeightFromBottom

            val splitFrac = headSprite.chassisAnchors.chassisSplitX
            val leftSplitShape = remember(splitFrac) {
                GenericShape { sz, _ -> addRect(Rect(0f, 0f, sz.width * splitFrac, sz.height)) }
            }
            val rightSplitShape = remember(splitFrac) {
                GenericShape { sz, _ -> addRect(Rect(sz.width * splitFrac, 0f, sz.width, sz.height)) }
            }

            // Trailer pixel geometry linked directly to tractor's fifth-wheel anchor & floor tire contact
            val activeTr = renderedTrailer
            val trH = if (activeTr != null) headH * activeTr.relativeHeightToHead * saddleScale else 0f
            val trW = if (activeTr != null) trH * activeTr.aspectRatio else 0f
            val trBaseLeftPx = if (activeTr != null) {
                val kpFromRightPx = trW * activeTr.kingpinFromRightFraction
                fifthWheelCanvasX - (trW - kpFromRightPx)
            } else 0f
            val trSlideOffsetPx = trailerSlideFraction.value * (stageW * 0.92f)
            val trLeftPx = trBaseLeftPx - trSlideOffsetPx
            val trTopPx = if (activeTr != null) floorY - trH * activeTr.wheelBottomY else floorY

            // 2A. Grounded Contact Shadow + Headlight Cone + Fifth-Wheel Lock Spark (Behind/Floor Layer)
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Soft elliptical contact shadow under tractor (stretches smoothly in 8×4)
                val fullHeadW = headW + stretchPx
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent),
                        center = Offset(headLeftPx + fullHeadW * 0.50f, floorY + 2f),
                        radius = fullHeadW * 0.58f,
                    ),
                    topLeft = Offset(headLeftPx - headW * 0.08f, floorY - 7.dp.toPx()),
                    size = Size(fullHeadW + headW * 0.16f, 16.dp.toPx()),
                )

                // Soft elliptical contact shadow under trailer (moves live with trailer!)
                if (activeTr != null) {
                    val trShadowAlpha = (1f - trailerSlideFraction.value.coerceIn(0f, 1f)) * 0.68f
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Black.copy(alpha = trShadowAlpha), Color.Transparent),
                            center = Offset(trLeftPx + trW * 0.45f, floorY + 2f),
                            radius = trW * 0.54f,
                        ),
                        topLeft = Offset(trLeftPx - trW * 0.06f, floorY - 6.dp.toPx()),
                        size = Size(trW * 1.12f, 14.dp.toPx()),
                    )
                }

                // Subtle volumetric LED headlight beam projecting forward from real headlamp position
                val lampX = headLeftPx + headW * headSprite.headlightX + stretchPx
                val lampY = headTopPx + headH * headSprite.headlightY + idleBobPx + suspensionPx
                val beamAlpha = 0.14f + 0.18f * headlightBoost.value
                val beamPath = Path().apply {
                    moveTo(lampX, lampY - 2.dp.toPx())
                    lineTo(size.width + 20f, lampY - 24.dp.toPx())
                    lineTo(size.width + 20f, floorY + 8.dp.toPx())
                    lineTo(lampX, lampY + 4.dp.toPx())
                    close()
                }
                drawPath(
                    path = beamPath,
                    brush = Brush.horizontalGradient(
                        0.0f to Color(0xFFE0F2FE).copy(alpha = beamAlpha),
                        0.55f to Color(0xFF93C5FD).copy(alpha = beamAlpha * 0.25f),
                        1.0f to Color.Transparent,
                        startX = lampX,
                        endX = size.width + 20f,
                    ),
                )
                drawCircle(
                    color = Color(0xFFE0F2FE).copy(alpha = 0.55f + 0.45f * headlightBoost.value),
                    radius = (4.5f + 3f * headlightBoost.value).dp.toPx(),
                    center = Offset(lampX, lampY),
                )
            }

            val headPainter = paintedHeadBmp?.let { remember(it) { BitmapPainter(it) } }
                ?: painterResource(headSprite.drawableRes)

            // 2B. Mirrored Showroom Floor Reflections (faded inverted sprites beneath floorY)
            if (stretchPx <= 0.5f) {
                Image(
                    painter = headPainter,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = headLeftPx.roundToInt(),
                                y = (floorY - 2f).roundToInt(),
                            )
                        }
                        .width(with(density) { headW.toDp() })
                        .height(with(density) { (headH * 0.65f).toDp() })
                        .graphicsLayer {
                            scaleY = -1f
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                            alpha = 0.14f
                        },
                )
            } else {
                Image(
                    painter = headPainter,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset { IntOffset(headLeftPx.roundToInt(), (floorY - 2f).roundToInt()) }
                        .width(with(density) { headW.toDp() })
                        .height(with(density) { (headH * 0.65f).toDp() })
                        .clip(leftSplitShape)
                        .graphicsLayer {
                            scaleY = -1f
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                            alpha = 0.14f
                        },
                )
                Image(
                    painter = headPainter,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset { IntOffset((headLeftPx + stretchPx).roundToInt(), (floorY - 2f).roundToInt()) }
                        .width(with(density) { headW.toDp() })
                        .height(with(density) { (headH * 0.65f).toDp() })
                        .clip(rightSplitShape)
                        .graphicsLayer {
                            scaleY = -1f
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                            alpha = 0.14f
                        },
                )
            }
            if (activeTr != null) {
                val trBottomPadReflectPx = (1f - activeTr.wheelBottomY) * trH * 0.65f
                Image(
                    painter = painterResource(activeTr.drawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = trLeftPx.roundToInt(),
                                y = (floorY - 2f - trBottomPadReflectPx).roundToInt(),
                            )
                        }
                        .width(with(density) { trW.toDp() })
                        .height(with(density) { (trH * 0.65f).toDp() })
                        .graphicsLayer {
                            scaleY = -1f
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                            alpha = 0.12f * (1f - trailerSlideFraction.value.coerceIn(0f, 1f))
                        },
                )
            }
            // Floor reflection fade scrim so the mirror dissolves naturally into dark obsidian
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(0, floorY.roundToInt()) }
                    .height(with(density) { (stageH - floorY).coerceAtLeast(1f).toDp() })
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x55081322),
                            0.45f to Color(0xCC050A14),
                            1.0f to Color(0xFF04080F),
                        ),
                    ),
            )

            // 2C. TRACTOR HEAD (Layer 1 — rear frame & fifth-wheel anchored; front cab telescopes on 8×4)
            if (stretchPx <= 0.5f) {
                Image(
                    painter = headPainter,
                    contentDescription = headSprite.displayName,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = headLeftPx.roundToInt(),
                                y = (headTopPx + idleBobPx + suspensionPx).roundToInt(),
                            )
                        }
                        .width(with(density) { headW.toDp() })
                        .height(with(density) { headH.toDp() }),
                )
            } else {
                val headY = (headTopPx + idleBobPx + suspensionPx).roundToInt()
                Image(
                    painter = headPainter,
                    contentDescription = headSprite.displayName,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset { IntOffset(headLeftPx.roundToInt(), headY) }
                        .width(with(density) { headW.toDp() })
                        .height(with(density) { headH.toDp() })
                        .clip(leftSplitShape),
                )
                Image(
                    painter = headPainter,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset { IntOffset((headLeftPx + stretchPx).roundToInt(), headY) }
                        .width(with(density) { headW.toDp() })
                        .height(with(density) { headH.toDp() })
                        .clip(rightSplitShape),
                )
            }

            // 2C-bis. Dynamic Hardware Overlays (Fuel Tank + Chassis Axles + Tires + Powertrain Visuals)
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawFuelTankOverlay(
                    anchors = headSprite.chassisAnchors,
                    headLeftPx = headLeftPx,
                    headTopPx = headTopPx + idleBobPx + suspensionPx,
                    headW = headW,
                    headH = headH,
                    animatedLengthRatio = tankLengthAnim.value,
                    sheenProgress = tankSheenProgress.value,
                    lockFlash = tankLockFlash.value,
                    thirdAxleProgress = thirdAxleProgress.value,
                    fourthAxleProgress = fourthAxleProgress.value,
                    tankOption = config.tank,
                    accentColor = animLivery,
                    isDarkStyleFrame = headSprite.rigKey == "man",
                    isElectric = isEvActive,
                )
                drawChassisAxleOverlay(
                    anchors = headSprite.chassisAnchors,
                    headLeftPx = headLeftPx,
                    headTopPx = headTopPx,
                    headW = headW,
                    headH = headH,
                    floorY = floorY,
                    suspensionPx = suspensionPx,
                    idleBobPx = idleBobPx,
                    thirdAxleProgress = thirdAxleProgress.value,
                    fourthAxleProgress = fourthAxleProgress.value,
                    chassis = config.chassis,
                    lockFlash = chassisLockFlash.value,
                    showCadOverlay = showCadOverlay,
                    tireOption = config.tire,
                    tireSwapProgress = tireSwapProgress.value,
                    tireTorqueFlash = tireTorqueFlash.value,
                )
                drawBaseAxleTireOverlays(
                    anchors = headSprite.chassisAnchors,
                    headLeftPx = headLeftPx,
                    headTopPx = headTopPx,
                    headW = headW,
                    headH = headH,
                    floorY = floorY,
                    suspensionPx = suspensionPx,
                    idleBobPx = idleBobPx,
                    fourthAxleProgress = fourthAxleProgress.value,
                    thirdAxleProgress = thirdAxleProgress.value,
                    activeTire = config.tire,
                    previousTire = previousTireOption,
                    tireSwapProgress = tireSwapProgress.value,
                    tireTorqueFlash = tireTorqueFlash.value,
                )
                drawPowertrainVisuals(
                    anchors = headSprite.chassisAnchors,
                    headLeftPx = headLeftPx,
                    headTopPx = headTopPx,
                    headW = headW,
                    headH = headH,
                    suspensionPx = suspensionPx,
                    idleBobPx = idleBobPx,
                    fourthAxleProgress = fourthAxleProgress.value,
                    engine = config.engine,
                    exhaustStackProgress = exhaustStackProgress.value,
                    exhaustPuffProgress = exhaustPuffProgress.value,
                    engineXrayAlpha = engineXrayAlpha.value,
                    isEngineUpgrade = isEngineUpgrade,
                    hasBakedExhaustStacks = headSprite.hasBakedExhaustStacks,
                )

                // Spray-booth clearcoat shimmer sweep across newly painted cab sheetmetal
                val sweep = paintSweepProgress.value
                if (sweep > 0.01f && sweep < 0.99f) {
                    val cabStartFrac = headSprite.cabBackXFraction.coerceIn(0.35f, 0.72f)
                    val cabLeft = headLeftPx + headW * cabStartFrac + stretchPx
                    val cabTop = headTopPx + idleBobPx + suspensionPx + headH * 0.08f
                    val cabW = headW * (0.99f - cabStartFrac)
                    val cabH = headH * 0.68f
                    val bandCenterX = cabLeft + cabW * (sweep * 1.4f - 0.2f)
                    val bandHalfW = cabW * 0.26f
                    drawRect(
                        brush = Brush.linearGradient(
                            0.0f to Color.Transparent,
                            0.42f to targetLiveryColor.copy(alpha = 0.20f),
                            0.50f to Color.White.copy(alpha = 0.46f),
                            0.58f to targetLiveryColor.copy(alpha = 0.20f),
                            1.0f to Color.Transparent,
                            start = Offset(bandCenterX - bandHalfW, cabTop),
                            end = Offset(bandCenterX + bandHalfW, cabTop + cabH),
                        ),
                        topLeft = Offset(cabLeft, cabTop),
                        size = Size(cabW, cabH),
                    )
                }
            }

            // 2D. SEMI-TRAILER (Layer 2 — glides in horizontally and docks over fifth-wheel!)
            if (activeTr != null) {
                Image(
                    painter = painterResource(activeTr.drawableRes),
                    contentDescription = activeTr.oemLabel,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = trLeftPx.roundToInt(),
                                y = (trTopPx + suspensionPx * 0.45f).roundToInt(),
                            )
                        }
                        .width(with(density) { trW.toDp() })
                        .height(with(density) { trH.toDp() })
                        .alpha((1f - (trailerSlideFraction.value - 0.65f).coerceAtLeast(0f) * 2.4f).coerceIn(0f, 1f)),
                )
            }

            // 2E. Fifth-Wheel Coupling Air Lines + Lock Flash + Optional CAD Overlay (Layer 3 — Top!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Coiled pneumatic suzie hoses & ABS power line linking tractor cab back to trailer bulkhead
                if (activeTr != null && trailerSlideFraction.value < 0.25f) {
                    val hoseAlpha = (1f - (trailerSlideFraction.value / 0.25f)).coerceIn(0f, 1f)
                    val cabOutletX = headLeftPx + headW * headSprite.cabBackXFraction + stretchPx
                    val cabOutletY = headTopPx + headH * 0.54f + idleBobPx + suspensionPx
                    val trInletX = trLeftPx + trW * 0.994f
                    val trInletY = trTopPx + trH * (activeTr.apronBottomY - 0.11f) + suspensionPx * 0.45f
                    if (trInletX < cabOutletX - 2.dp.toPx()) {
                        val midX = (cabOutletX + trInletX) * 0.5f
                        val sagY = maxOf(cabOutletY, trInletY) + headH * 0.085f
                        listOf(
                            Triple(Color(0xFFDC2626), -2.5.dp.toPx(), 1.8.dp.toPx()), // Red emergency air line
                            Triple(Color(0xFFF59E0B), 0f, 1.8.dp.toPx()),              // Yellow service air line
                            Triple(Color(0xFF1E293B), 2.5.dp.toPx(), 2.1.dp.toPx()),   // Black ABS / EBS cable
                        ).forEach { (hoseColor, dy, strokeW) ->
                            val hosePath = Path().apply {
                                moveTo(cabOutletX, cabOutletY + dy * 0.5f)
                                quadraticTo(
                                    midX,
                                    sagY + dy,
                                    trInletX,
                                    trInletY + dy * 0.5f,
                                )
                            }
                            drawPath(
                                path = hosePath,
                                color = hoseColor.copy(alpha = 0.88f * hoseAlpha),
                                style = Stroke(width = strokeW),
                            )
                        }
                        // Crisp fifth-wheel saddle contact shadow right under kingpin plate
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.55f * hoseAlpha), Color.Transparent),
                                center = Offset(fifthWheelCanvasX, fifthWheelCanvasY + 1f),
                                radius = 16.dp.toPx(),
                            ),
                            topLeft = Offset(fifthWheelCanvasX - 16.dp.toPx(), fifthWheelCanvasY - 3.dp.toPx()),
                            size = Size(32.dp.toPx(), 8.dp.toPx()),
                        )
                    }
                }

                if (lockFlareAlpha.value > 0.01f) {
                    val a = lockFlareAlpha.value
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = a * 0.9f),
                                HighwayAmber.copy(alpha = a * 0.65f),
                                MaritimeCyan.copy(alpha = a * 0.28f),
                                Color.Transparent,
                            ),
                            center = Offset(fifthWheelCanvasX, fifthWheelCanvasY),
                            radius = 38.dp.toPx(),
                        ),
                        radius = 38.dp.toPx(),
                        center = Offset(fifthWheelCanvasX, fifthWheelCanvasY),
                    )
                    // Horizontal pneumatic lock shockwave line
                    val ringW = 64.dp.toPx() * (1.2f - a * 0.6f)
                    drawLine(
                        color = MaritimeCyan.copy(alpha = a * 0.85f),
                        start = Offset(fifthWheelCanvasX - ringW, fifthWheelCanvasY),
                        end = Offset(fifthWheelCanvasX + ringW, fifthWheelCanvasY),
                        strokeWidth = 2.dp.toPx(),
                    )
                }

                // Translucent glowing CAD Blueprint Engineering Overlay (never replaces photorealistic rig!)
                if (showCadOverlay) {
                    val aeroDash = PathEffect.dashPathEffect(floatArrayOf(20f, 16f), phase = -windPhase)
                    val topY = (if (activeTr != null) minOf(headTopPx, trTopPx) else headTopPx) - 6.dp.toPx()
                    val leftEdge = if (activeTr != null) trBaseLeftPx else headLeftPx
                    val rightEdge = headLeftPx + headW + stretchPx

                    // Aerodynamic wind-tunnel streamlines curving over real cab nose
                    listOf(-8.dp.toPx(), 4.dp.toPx()).forEachIndexed { idx, yOff ->
                        val path = Path().apply {
                            moveTo(rightEdge + 22.dp.toPx(), headTopPx + headH * 0.40f - idx * 14.dp.toPx())
                            cubicTo(
                                rightEdge - 10.dp.toPx(),
                                topY + yOff,
                                leftEdge + (rightEdge - leftEdge) * 0.45f,
                                topY - 4.dp.toPx() + yOff * 0.5f,
                                leftEdge - 10.dp.toPx(),
                                topY + yOff * 0.3f,
                            )
                        }
                        drawPath(
                            path = path,
                            color = (if (config.cabin.aeroFuelFactor <= 0.95) SignalEmerald else MaritimeCyan)
                                .copy(alpha = 0.62f),
                            style = Stroke(width = 1.6.dp.toPx(), pathEffect = aeroDash),
                        )
                    }

                    // Bottom overall length dimension bracket
                    val dimY = floorY + 11.dp.toPx()
                    drawLine(MaritimeCyan.copy(alpha = 0.72f), Offset(leftEdge, dimY), Offset(rightEdge, dimY), 1.4.dp.toPx())
                    drawLine(MaritimeCyan.copy(alpha = 0.72f), Offset(leftEdge, dimY - 5.dp.toPx()), Offset(leftEdge, dimY + 5.dp.toPx()), 1.4.dp.toPx())
                    drawLine(MaritimeCyan.copy(alpha = 0.72f), Offset(rightEdge, dimY - 5.dp.toPx()), Offset(rightEdge, dimY + 5.dp.toPx()), 1.4.dp.toPx())

                    // Fifth-wheel kingpin crosshair target
                    drawCircle(
                        color = HighwayAmber.copy(alpha = 0.9f),
                        radius = 7.dp.toPx(),
                        center = Offset(fifthWheelCanvasX, fifthWheelCanvasY),
                        style = Stroke(width = 1.4.dp.toPx()),
                    )
                    drawLine(
                        color = HighwayAmber.copy(alpha = 0.75f),
                        start = Offset(fifthWheelCanvasX - 11.dp.toPx(), fifthWheelCanvasY),
                        end = Offset(fifthWheelCanvasX + 11.dp.toPx(), fifthWheelCanvasY),
                        strokeWidth = 1.dp.toPx(),
                    )
                    drawLine(
                        color = HighwayAmber.copy(alpha = 0.75f),
                        start = Offset(fifthWheelCanvasX, fifthWheelCanvasY - 11.dp.toPx()),
                        end = Offset(fifthWheelCanvasX, fifthWheelCanvasY + 11.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }
        }

        // 2F. Brief Floating Swap Telemetry Pill (shows on Chassis / Tank transitions)
        AnimatedVisibility(
            visible = swapCallout != null,
            enter = fadeIn(tween(180)) + slideInVertically { -it / 2 },
            exit = fadeOut(tween(260)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (showTopTelemetry) 38.dp else 8.dp),
        ) {
            swapCallout?.let { (label, accent) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color(0xE6070D17))
                        .border(1.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(100.dp))
                        .padding(horizontal = 11.dp, vertical = 4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accent),
                    )
                    Text(
                        text = label,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.7.sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 3. Top Floating Telemetry Row (EU Plate + Powertrain Spec)
        if (showTopTelemetry) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = Color(0xFFF3F6FA),
                        border = BorderStroke(1.2.dp, Color(0xFF0F172A)),
                        modifier = Modifier.then(
                            if (onPlateClick != null) {
                                Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("rig_stage_plate_badge")
                                    .clickable { onPlateClick() }
                            } else Modifier,
                        ),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(13.dp)
                                    .height(20.dp)
                                    .background(Color(0xFF1D4ED8)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("EU", color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Text(
                                text = platePreview.ifBlank { "EU-TMP-101" },
                                color = Color(0xFF0F172A),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = if (isGovRegistered) "GOV REG" else "TEMP PLATE",
                        color = if (isGovRegistered) SignalEmerald else HighwayAmber,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ManufacturerLogoBadge(
                        manufacturerId = headSprite.manufacturerId,
                        size = 18.dp,
                        ringColor = animLivery,
                    )
                    Text(
                        text = "${specs.horsepower} HP • ${specs.torqueNm} Nm • ${config.chassis.shortLabel}",
                        color = engineCoreColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }

        // 4. Bottom Floating Studio Control Bar (Trailer OEM / BOBTAIL Status + HITCH / DETACH + CAD)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Color(0xB8040912))
                .padding(horizontal = 10.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                ManufacturerLogoBadge(
                    manufacturerId = headSprite.manufacturerId,
                    size = 18.dp,
                    ringColor = animLivery,
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isDetached) HighwayAmber else (activeTrailer?.accent ?: SignalEmerald)),
                )
                Text(
                    text = if (isDetached) {
                        "BOBTAIL • ${headSprite.displayName} (Unattached)"
                    } else {
                        val len = activeTrailer?.combinedLengthMeters?.let { " • ${it}m" } ?: ""
                        val oem = trailerSpec?.oemName ?: activeTrailer?.oemLabel ?: config.equipmentType.displayName
                        "$oem$len • ${liveryPreset.name}"
                    },
                    color = if (isDetached) HighwayAmber else InkWhite,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // CAD Engineering Overlay Toggle (>= 48dp accessible hit area)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (showCadOverlay) MaritimeCyan.copy(alpha = 0.22f) else Color(0xFF0E1B2D),
                    border = BorderStroke(
                        1.dp,
                        if (showCadOverlay) MaritimeCyan else Color(0xFF283A52),
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("rig_stage_cad_toggle")
                        .clickable {
                            MeridianAudioManager.playSfx(GameSfx.TAP_CLICK)
                            showCadOverlay = !showCadOverlay
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Straighten,
                            contentDescription = "Toggle CAD dimensions overlay",
                            tint = if (showCadOverlay) MaritimeCyan else InkSecondary,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "CAD",
                            color = if (showCadOverlay) MaritimeCyan else InkSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                // HITCH / DETACH Interactive Button (>= 48dp accessible hit area)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isDetached) SignalEmerald.copy(alpha = 0.20f) else HighwayAmber.copy(alpha = 0.18f),
                    border = BorderStroke(
                        1.dp,
                        if (isDetached) SignalEmerald else HighwayAmber,
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("rig_stage_hitch_toggle")
                        .clickable { isDetached = !isDetached },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (isDetached) Icons.Rounded.Link else Icons.Rounded.LinkOff,
                            contentDescription = if (isDetached) "Hitch trailer" else "Detach trailer",
                            tint = if (isDetached) SignalEmerald else HighwayAmber,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = if (isDetached) "HITCH" else "DETACH",
                            color = if (isDetached) SignalEmerald else HighwayAmber,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                        )
                    }
                }
            }
        }
    }
}

private fun lerpF(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
