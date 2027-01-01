package com.example.ui.map

import android.graphics.Bitmap
import android.graphics.SurfaceTexture
import android.opengl.GLES20
import android.opengl.GLUtils
import android.view.TextureView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.game.MeridianUiState
import com.example.game.RealRouteRepository
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkWhite
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.atomic.AtomicBoolean
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.egl.EGLSurface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Hardware-accelerated GPU OpenGL ES 2.0 Ray-Sphere 3D Earth Globe.
 * - Uses TextureView (no SurfaceView z-order hole punching — plays nicely with Compose Crossfade & HUDs).
 * - Fragment shader renders a mathematically perfect anti-aliased sphere directly from the
 *   bundled 2048x1024 NASA Blue Marble satellite map (100% offline, instant startup, zero CDN!).
 * - Features real UTC Day/Night solar terminator, golden twilight glow, ocean specular glint,
 *   warm ambient night glow, Rayleigh cyan atmosphere halo, smooth momentum spin, pinch-zoom,
 *   3D elevated great-circle route arcs, rotating vehicle silhouettes, and tap hit-testing.
 */
@Composable
fun MeridianGlobe3D(
    uiState: MeridianUiState,
    controller: MeridianMapController,
    onUnitSelected: (String) -> Unit,
    onHubSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()
    val stars = remember { generateStarField(150) }

    var earthBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var glFailed by remember { mutableStateOf(false) }

    // Load real bundled NASA Blue Marble texture and bake country borders directly onto the surface
    LaunchedEffect(Unit) {
        val base = EarthTextureCache.getBitmap(context)
        val borders = CountryBorderRepository.getBorderArcs(context)
        earthBitmap = if (base != null && borders.isNotEmpty()) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                CountryBorderRepository.bakeBordersOntoBitmap(base, borders)
            }
        } else {
            base
        }
    }

    // Real-world UTC solar sub-point refreshed every minute
    var sunPos by remember { mutableStateOf(computeUtcSunPosition()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            sunPos = computeUtcSunPosition()
        }
    }

    // Velocity-based momentum inertia after user flings the globe
    var inertiaJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }

    // Smooth animated flyTo handler (e.g. Reset / Locate Vehicle / Zoom Buttons / Tap Hub)
    val flyToReq = controller.pendingFlyTo
    LaunchedEffect(flyToReq?.id) {
        val req = flyToReq ?: return@LaunchedEffect
        inertiaJob?.cancel()
        val startLon = controller.centerLon
        val startLat = controller.centerLat
        val dLon = shortestLonDelta(startLon, req.lon)
        val dLat = req.lat - startLat
        val startZoom = controller.globeZoom
        val targetZoom = (req.globeZoom ?: startZoom).coerceIn(GLOBE_MIN_ZOOM, GLOBE_MAX_ZOOM)

        val anim = Animatable(0f)
        anim.animateTo(1f, tween(durationMillis = 560, easing = FastOutSlowInEasing)) {
            val t = value.toDouble()
            controller.centerLon = wrapLon(startLon + dLon * t)
            controller.centerLat = (startLat + dLat * t).coerceIn(-76.0, 76.0)
            controller.globeZoom = startZoom + (targetZoom - startZoom) * t
        }
        controller.consumeFlyTo(req.id)
    }

    // Subtle continuous pulse for active routes & hubs
    val pulse by rememberInfiniteTransition(label = "globe_route_pulse").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse",
    )

    // Keep TextureView GL renderer instance synced with Compose state
    val glRenderer = remember {
        GlobeTextureRenderer(
            onFailure = { mainHandler.post { glFailed = true } },
        )
    }
    DisposableEffect(glRenderer) {
        onDispose {
            inertiaJob?.cancel()
            glRenderer.release()
        }
    }

    // Push state updates directly to the GL thread whenever camera, texture, or sun moves
    val cLon = controller.centerLon.toFloat()
    val cLat = controller.centerLat.toFloat()
    val gZoom = controller.globeZoom.toFloat()
    LaunchedEffect(earthBitmap, cLon, cLat, gZoom, sunPos) {
        glRenderer.updateState(
            bitmap = earthBitmap,
            centerLonDeg = cLon,
            centerLatDeg = cLat,
            zoom = gZoom,
            sunLonDeg = sunPos.first,
            sunLatDeg = sunPos.second,
        )
    }

    val divisionFleet = uiState.divisionFleet
    val ownedHubSet = uiState.unlockedHubCodes
    val routeVersion by RealRouteRepository.version.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030916))
            // Multi-touch pan (orbit) + pinch zoom + momentum flick
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    inertiaJob?.cancel()
                    var velLon = 0.0
                    var velLat = 0.0
                    var lastTimeMs = System.currentTimeMillis()
                    var moved = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.any { it.pressed }
                        if (!pressed) break

                        val zoomChange = event.calculateZoom()
                        val pan = event.calculatePan()
                        val hasCentroid = event.calculateCentroid(useCurrent = true) != Offset.Unspecified

                        if (hasCentroid && (abs(pan.x) > 0.2f || abs(pan.y) > 0.2f || abs(zoomChange - 1f) > 0.002f)) {
                            moved = true
                            val curZoom = controller.globeZoom
                            val nextZoom = (curZoom * zoomChange).coerceIn(GLOBE_MIN_ZOOM, GLOBE_MAX_ZOOM)
                            controller.globeZoom = nextZoom

                            // Scale angular drag speed inversely with zoom so deep zoomed-in panning stays surgical!
                            val sensitivity = (0.24 / curZoom.coerceAtLeast(0.55))
                            val dLon = -pan.x * sensitivity
                            val dLat = pan.y * sensitivity
                            controller.centerLon = wrapLon(controller.centerLon + dLon)
                            controller.centerLat = (controller.centerLat + dLat).coerceIn(-76.0, 76.0)

                            // Automatically flatten into the portrait 2D flat world map when zooming in closely
                            if (zoomChange > 1.015f && nextZoom >= GLOBE_TO_FLAT_ZOOM) {
                                controller.flatZoom = (nextZoom * 1.6).coerceIn(2.6, FLAT_MAX_ZOOM)
                                controller.projection = MapProjection.FLAT_2D
                                event.changes.forEach { it.consume() }
                                break
                            }

                            val now = System.currentTimeMillis()
                            val dt = ((now - lastTimeMs).coerceAtLeast(8L)) / 1000.0
                            lastTimeMs = now
                            velLon = (velLon * 0.45) + ((dLon / dt) * 0.55)
                            velLat = (velLat * 0.45) + ((dLat / dt) * 0.55)
                            event.changes.forEach { it.consume() }
                        }
                    }

                    // Gentle flick inertia when releasing a spin gesture
                    if (moved && hypot(velLon, velLat) > 6.0) {
                        inertiaJob = scope.launch {
                            var vx = velLon.coerceIn(-120.0, 120.0)
                            var vy = velLat.coerceIn(-80.0, 80.0)
                            while (hypot(vx, vy) > 1.2) {
                                controller.centerLon = wrapLon(controller.centerLon + vx * 0.016)
                                controller.centerLat = (controller.centerLat + vy * 0.016).coerceIn(-76.0, 76.0)
                                vx *= 0.91
                                vy *= 0.91
                                delay(16L)
                            }
                        }
                    }
                }
            }
            // Tap hit-testing + Double-tap zoom into tapped region on globe
            .pointerInput(divisionFleet, controller.centerLon, controller.centerLat, controller.globeZoom) {
                detectTapGestures(
                    onDoubleTap = { tap ->
                        if (controller.globeZoom >= 6.5) {
                            controller.flyTo(controller.centerLon, controller.centerLat, targetGlobeZoom = GLOBE_OVERVIEW_ZOOM)
                            return@detectTapGestures
                        }
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        val radius = minOf(size.width, size.height) * 0.42f * controller.globeZoom.toFloat()
                        val px = (tap.x - cx) / radius
                        val py = -(tap.y - cy) / radius
                        val r2 = px * px + py * py
                        val nextZ = (controller.globeZoom * 2.2).coerceIn(GLOBE_MIN_ZOOM, GLOBE_MAX_ZOOM)
                        if (r2 < 0.99f) {
                            val pz = kotlin.math.sqrt(1f - r2)
                            val cLatRad = controller.centerLat * PI / 180.0
                            val cLonRad = controller.centerLon * PI / 180.0
                            val sinLat = (pz * sin(cLatRad) + py * cos(cLatRad)).coerceIn(-1.0, 1.0)
                            val targetLat = kotlin.math.asin(sinLat) * 180.0 / PI
                            val targetLon = wrapLon(
                                (cLonRad + kotlin.math.atan2(px.toDouble(), pz * cos(cLatRad) - py * sin(cLatRad))) * 180.0 / PI,
                            )
                            controller.flyTo(targetLon, targetLat, targetGlobeZoom = nextZ)
                        } else {
                            controller.flyTo(controller.centerLon, controller.centerLat, targetGlobeZoom = nextZ)
                        }
                    },
                    onTap = { tap ->
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        val radius = minOf(size.width, size.height) * 0.42f * controller.globeZoom.toFloat()

                        // Priority 1: moving / stationed vehicles (exact position along real road curve)
                        var bestUnitId: String? = null
                        var bestUnitDist = 56f
                        for (u in divisionFleet) {
                            val asg = u.assignment
                            val (lat, lon) = if (asg != null) {
                                val o = WorldCatalog.hubsByCode[asg.originCode]
                                val d = WorldCatalog.hubsByCode[asg.destCode]
                                if (o != null && d != null) {
                                    val gp = RealRouteRepository.samplePosition(o, d, u.mode, asg.progress.toDouble())
                                    gp.lat to gp.lon
                                } else {
                                    val h = WorldCatalog.hubsByCode[u.currentHubCode] ?: continue
                                    h.lat to h.lon
                                }
                            } else {
                                val h = WorldCatalog.hubsByCode[u.currentHubCode] ?: continue
                                h.lat to h.lon
                            }
                            val pt = projectOrtho(lat, lon, controller.centerLat, controller.centerLon, cx, cy, radius)
                            if (pt.cosC <= 0.04f) continue
                            val d = hypot(tap.x - pt.x, tap.y - pt.y)
                            if (d < bestUnitDist) {
                                bestUnitDist = d
                                bestUnitId = u.id
                            }
                        }
                        if (bestUnitId != null) {
                            onUnitSelected(bestUnitId)
                            return@detectTapGestures
                        }

                        // Priority 2: hubs (centers camera smoothly on tapped hub)
                        var bestHubCode: String? = null
                        var bestHubDist = 52f
                        for (hub in WorldCatalog.hubs) {
                            val pt = projectOrtho(hub.lat, hub.lon, controller.centerLat, controller.centerLon, cx, cy, radius)
                            if (pt.cosC <= 0.05f) continue
                            val d = hypot(tap.x - pt.x, tap.y - pt.y)
                            if (d < bestHubDist) {
                                bestHubDist = d
                                bestHubCode = hub.code
                            }
                        }
                        if (bestHubCode != null) {
                            WorldCatalog.hubsByCode[bestHubCode]?.let { hub ->
                                controller.flyTo(hub.lon, hub.lat, targetGlobeZoom = maxOf(controller.globeZoom, 2.8))
                            }
                            onHubSelected(bestHubCode)
                        }
                    },
                )
            },
    ) {
        // 1. Hardware-Accelerated GPU OpenGL ES 2.0 Ray-Sphere Globe Layer
        if (!glFailed) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    TextureView(ctx).apply {
                        isOpaque = true
                        surfaceTextureListener = glRenderer
                    }
                },
            )
        } else {
            // Instant zero-crash Canvas fallback if EGL ever fails on an exotic VM
            val composeBmp = remember(earthBitmap) {
                earthBitmap?.asImageBitmap()
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                val r = minOf(size.width, size.height) * 0.42f * gZoom
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF0A2A52), Color(0xFF040D1E)),
                        center = Offset(cx, cy),
                        radius = r * 1.3f,
                    ),
                    radius = r * 1.3f,
                    center = Offset(cx, cy),
                )
                drawCircle(Color(0xFF0F3B6D), radius = r, center = Offset(cx, cy))
                drawCircle(
                    color = MaritimeCyan.copy(alpha = 0.5f),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3f),
                )
                if (composeBmp != null) {
                    drawImage(
                        image = composeBmp,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(composeBmp.width, composeBmp.height),
                        dstOffset = IntOffset((cx - r).roundToInt(), (cy - r * 0.5f).roundToInt()),
                        dstSize = IntSize((r * 2f).roundToInt(), r.roundToInt()),
                        alpha = 0.25f,
                    )
                }
            }
        }

        // 2. Crisp Native Overlay Layer: Stars, Lat/Lon Graticule, 3D Route Arcs, Hubs, Moving Fleet
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val radius = minOf(size.width, size.height) * 0.42f * gZoom
            val camLat = controller.centerLat
            val camLon = controller.centerLon

            // Twinkling deep-space stars strictly outside the globe silhouette
            for (st in stars) {
                val sx = st.x * size.width
                val sy = st.y * size.height
                val dist = hypot(sx - cx, sy - cy)
                if (dist > radius * 1.07f) {
                    val twinkle = 0.65f + 0.35f * sin((pulse * 2.0 * PI + st.x * 31.0).toDouble()).toFloat()
                    drawCircle(
                        color = Color(0xFFDCEBFF).copy(alpha = st.alpha * twinkle),
                        radius = st.radius,
                        center = Offset(sx, sy),
                    )
                }
            }

            // Subtle spherical lat/lon graticule on front hemisphere
            val gratColor = Color(0xFF60A5FA).copy(alpha = 0.14f)
            val gratStep = when {
                gZoom >= 3.8f -> 10
                gZoom >= 2.0f -> 15
                else -> 30
            }
            for (lat in -60..60 step gratStep) {
                val path = Path()
                var penDown = false
                for (lon in -180..180 step 6) {
                    val pt = projectOrtho(lat.toDouble(), lon.toDouble(), camLat, camLon, cx, cy, radius, 1.001)
                    if (pt.cosC > 0f) {
                        if (!penDown) {
                            path.moveTo(pt.x, pt.y)
                            penDown = true
                        } else {
                            path.lineTo(pt.x, pt.y)
                        }
                    } else {
                        penDown = false
                    }
                }
                drawPath(path, gratColor, style = Stroke(width = 1f))
            }
            for (lon in -180 until 180 step gratStep) {
                val path = Path()
                var penDown = false
                for (lat in -84..84 step 6) {
                    val pt = projectOrtho(lat.toDouble(), lon.toDouble(), camLat, camLon, cx, cy, radius, 1.001)
                    if (pt.cosC > 0f) {
                        if (!penDown) {
                            path.moveTo(pt.x, pt.y)
                            penDown = true
                        } else {
                            path.lineTo(pt.x, pt.y)
                        }
                    } else {
                        penDown = false
                    }
                }
                drawPath(path, gratColor, style = Stroke(width = 1f))
            }

            // Crisp glowing orbital atmosphere rim ring
            drawCircle(
                color = MaritimeCyan.copy(alpha = 0.30f),
                radius = radius + 1.5f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.4f),
            )

            // Trigger live recomposition whenever a real OSRM highway finishes caching
            if (routeVersion < 0) return@Canvas

            // Active Real-World Route Paths (real highway curves hugging the globe for ROAD!)
            for (u in divisionFleet) {
                val asg = u.assignment ?: continue
                val o = WorldCatalog.hubsByCode[asg.originCode] ?: continue
                val d = WorldCatalog.hubsByCode[asg.destCode] ?: continue
                val isSelected = u.id == uiState.selectedUnitId
                val arcAccent = if (u.status == UnitStatus.BROKEN_DOWN) CriticalCoral else u.mode.accent
                val ang = greatCircleAngleRad(o.lat, o.lon, d.lat, d.lon)
                val peakAlt = when (u.mode) {
                    TransportMode.AIR -> (0.04 + ang * 0.14).coerceAtMost(0.24)
                    TransportMode.SEA -> (0.008 + ang * 0.035).coerceAtMost(0.08)
                    TransportMode.ROAD -> 0.0025 // roads hug terrain closely
                }

                val route = RealRouteRepository.getRoute(o, d, u.mode)
                val pts = route.points
                val cum = route.cumulativeKm
                val totalKm = cum.lastOrNull()?.coerceAtLeast(0.001) ?: 1.0
                val prog = asg.progress.toDouble().coerceIn(0.0, 1.0)

                val pathFull = Path()
                val pathDone = Path()
                var penFull = false
                var penDone = false
                for (i in pts.indices) {
                    val f = (cum[i] / totalKm).coerceIn(0.0, 1.0)
                    val gp = pts[i]
                    val alt = 1.0 + sin(f * PI) * peakAlt
                    val pt = projectOrtho(gp.lat, gp.lon, camLat, camLon, cx, cy, radius, alt)
                    if (pt.cosC > -0.02f) {
                        if (!penFull) {
                            pathFull.moveTo(pt.x, pt.y)
                            penFull = true
                        } else {
                            pathFull.lineTo(pt.x, pt.y)
                        }
                        if (f <= prog) {
                            if (!penDone) {
                                pathDone.moveTo(pt.x, pt.y)
                                penDone = true
                            } else {
                                pathDone.lineTo(pt.x, pt.y)
                            }
                        }
                    } else {
                        penFull = false
                        penDone = false
                    }
                }
                // Connect completed trail smoothly to exact live vehicle coordinate
                val curGp = route.sampleAt(prog)
                val curPt = projectOrtho(curGp.lat, curGp.lon, camLat, camLon, cx, cy, radius, 1.0 + sin(prog * PI) * peakAlt)
                if (penDone && curPt.cosC > -0.02f) {
                    pathDone.lineTo(curPt.x, curPt.y)
                }

                if (u.mode == TransportMode.ROAD) {
                    // Real highway corridor: dark asphalt casing + lane shoulder + dashed center divider + active lane
                    drawPath(
                        path = pathFull,
                        color = Color(0xFF0A1424).copy(alpha = if (isSelected) 0.90f else 0.72f),
                        style = Stroke(width = if (isSelected) 7.5f else 5.2f, cap = StrokeCap.Round),
                    )
                    drawPath(
                        path = pathFull,
                        color = Color(0xFF94C5F8).copy(alpha = if (isSelected) 0.48f else 0.28f),
                        style = Stroke(
                            width = if (isSelected) 1.2f else 0.9f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                        ),
                    )
                    drawPath(
                        path = pathDone,
                        color = arcAccent.copy(alpha = if (isSelected) 0.98f else 0.88f),
                        style = Stroke(width = if (isSelected) 3.4f else 2.2f, cap = StrokeCap.Round),
                    )
                } else {
                    drawPath(
                        path = pathFull,
                        color = arcAccent.copy(alpha = if (isSelected) 0.55f else 0.34f),
                        style = Stroke(width = if (isSelected) 3.0f else 1.9f, cap = StrokeCap.Round),
                    )
                    drawPath(
                        path = pathDone,
                        color = arcAccent.copy(alpha = if (isSelected) 1.0f else 0.88f),
                        style = Stroke(width = if (isSelected) 4.0f else 2.6f, cap = StrokeCap.Round),
                    )
                }
            }

            // Hubs: draw pins first, then collision-culled priority labels so city codes NEVER overlap!
            val activeRouteHubs = HashSet<String>()
            val selectedRouteHubs = HashSet<String>()
            for (u in divisionFleet) {
                val asg = u.assignment ?: continue
                activeRouteHubs.add(asg.originCode)
                activeRouteHubs.add(asg.destCode)
                if (u.id == uiState.selectedUnitId) {
                    selectedRouteHubs.add(asg.originCode)
                    selectedRouteHubs.add(asg.destCode)
                }
            }

            val labelStyle = TextStyle(
                fontFamily = JetBrainsMonoFont,
                fontWeight = FontWeight.Medium,
                fontSize = if (gZoom >= 2.8f) 7.4.sp else 6.6.sp,
                color = InkWhite,
            )

            data class VisibleHub(
                val code: String,
                val name: String,
                val x: Float,
                val y: Float,
                val alpha: Float,
                val isHq: Boolean,
                val isOwned: Boolean,
                val priority: Int,
            )

            val visibleHubs = ArrayList<VisibleHub>(WorldCatalog.hubs.size)
            for (hub in WorldCatalog.hubs) {
                val pt = projectOrtho(hub.lat, hub.lon, camLat, camLon, cx, cy, radius, 1.003)
                if (pt.cosC <= 0.04f) continue
                if (pt.x !in -40f..(size.width + 40f) || pt.y !in -40f..(size.height + 40f)) continue

                val isHq = hub.code == uiState.hqHubCode
                val isOwned = hub.code in ownedHubSet
                val isSelectedEnd = hub.code in selectedRouteHubs
                val isActiveEnd = hub.code in activeRouteHubs
                val alpha = (pt.cosC * 3.2f).coerceIn(0.28f, 1f)

                val pinColor = when {
                    isHq -> HighwayAmber
                    isOwned -> SignalEmerald
                    isActiveEnd -> MaritimeCyan
                    else -> Color(0xFF94A3B8)
                }
                if (isOwned || isHq) {
                    val rippleR = (8f + pulse * 14f) * (if (isHq) 1.25f else 1.0f)
                    drawCircle(
                        color = pinColor.copy(alpha = (1f - pulse) * 0.42f * alpha),
                        radius = rippleR,
                        center = Offset(pt.x, pt.y),
                        style = Stroke(width = 1.6f),
                    )
                }
                drawCircle(
                    color = Color(0xFF040A14).copy(alpha = alpha),
                    radius = if (isHq) 6.5f else if (isOwned) 4.8f else if (gZoom >= 2.2f) 3.2f else 2.2f,
                    center = Offset(pt.x, pt.y),
                )
                drawCircle(
                    color = pinColor.copy(alpha = if (isOwned || isHq || isActiveEnd) alpha else alpha * 0.55f),
                    radius = if (isHq) 4.8f else if (isOwned) 3.6f else if (gZoom >= 2.2f) 2.2f else 1.4f,
                    center = Offset(pt.x, pt.y),
                )

                val priority = when {
                    isHq -> 0
                    isSelectedEnd -> 1
                    isActiveEnd -> 2
                    isOwned -> 3
                    else -> 4
                }
                visibleHubs.add(VisibleHub(hub.code, hub.name, pt.x, pt.y, alpha, isHq, isOwned, priority))
            }

            visibleHubs.sortBy { it.priority }
            val labelPlacer = LabelPlacer(paddingPx = 10f)
            for (vh in visibleHubs) {
                val allowedByZoom = when (vh.priority) {
                    0, 1 -> true
                    2 -> gZoom >= 1.0f
                    3 -> gZoom >= 1.45f
                    else -> gZoom >= 2.8f
                }
                if (!allowedByZoom) continue

                val res = textMeasurer.measure(vh.name, labelStyle)
                val tx = vh.x + 6f
                val ty = vh.y - res.size.height * 0.5f
                if (!labelPlacer.tryPlace(tx, ty, res.size.width.toFloat(), res.size.height.toFloat())) continue

                drawRoundRect(
                    color = Color(0xFF050C18).copy(alpha = 0.58f * vh.alpha),
                    topLeft = Offset(tx - 3f, ty - 1f),
                    size = Size(res.size.width + 6f, res.size.height + 2f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f),
                )
                drawText(
                    textLayoutResult = res,
                    color = when {
                        vh.isHq -> HighwayAmber.copy(alpha = vh.alpha)
                        vh.isOwned -> InkWhite.copy(alpha = vh.alpha)
                        else -> Color(0xFFCBD5E1).copy(alpha = vh.alpha * 0.88f)
                    },
                    topLeft = Offset(tx, ty),
                )
            }

            // Live Moving Vehicles (oriented along exact spherical forward bearing!)
            for (u in divisionFleet) {
                val asg = u.assignment
                val isSelected = u.id == uiState.selectedUnitId
                val markerColor = when (u.status) {
                    UnitStatus.BROKEN_DOWN -> CriticalCoral
                    else -> u.mode.accent
                }

                if (asg != null) {
                    val o = WorldCatalog.hubsByCode[asg.originCode] ?: continue
                    val d = WorldCatalog.hubsByCode[asg.destCode] ?: continue
                    val ang = greatCircleAngleRad(o.lat, o.lon, d.lat, d.lon)
                    val peakAlt = when (u.mode) {
                        TransportMode.AIR -> (0.04 + ang * 0.14).coerceAtMost(0.24)
                        TransportMode.SEA -> (0.008 + ang * 0.035).coerceAtMost(0.08)
                        TransportMode.ROAD -> 0.0025
                    }
                    val route = RealRouteRepository.getRoute(o, d, u.mode)
                    val pNow = asg.progress.toDouble().coerceIn(0.0, 0.996)
                    val pNext = (pNow + 0.018).coerceAtMost(1.0)
                    val gpNow = route.sampleAt(pNow)
                    val gpNxt = route.sampleAt(pNext)
                    val ptNow = projectOrtho(gpNow.lat, gpNow.lon, camLat, camLon, cx, cy, radius, 1.0 + sin(pNow * PI) * peakAlt)
                    if (ptNow.cosC <= 0.02f) continue
                    val ptNxt = projectOrtho(gpNxt.lat, gpNxt.lon, camLat, camLon, cx, cy, radius, 1.0 + sin(pNext * PI) * peakAlt)
                    val bearing = screenBearingDeg(Offset(ptNow.x, ptNow.y), Offset(ptNxt.x, ptNxt.y))
                    val truckPaintColor = if (u.mode == TransportMode.ROAD) {
                        com.example.ui.components.VEHICLE_LIVERY_DETAILS.getOrElse(u.liveryIndex) {
                            com.example.ui.components.VEHICLE_LIVERY_DETAILS.first()
                        }.paintColor
                    } else {
                        markerColor
                    }
                    val truckScale = if (u.mode == TransportMode.ROAD) {
                        when {
                            gZoom >= 7.5f -> 1.65f
                            gZoom >= 5.0f -> 1.38f
                            gZoom >= 3.2f -> 1.18f
                            else -> 1.0f
                        }
                    } else 1.0f
                    drawVehicleMarker(
                        center = Offset(ptNow.x, ptNow.y),
                        bearingDeg = bearing,
                        mode = u.mode,
                        accent = truckPaintColor,
                        isSelected = isSelected,
                        scale = truckScale,
                    )
                } else {
                    val hub = WorldCatalog.hubsByCode[u.currentHubCode] ?: continue
                    val pt = projectOrtho(hub.lat, hub.lon, camLat, camLon, cx, cy, radius, 1.005)
                    if (pt.cosC <= 0.04f) continue
                    if (isSelected) {
                        drawCircle(
                            color = markerColor.copy(alpha = 0.85f),
                            radius = 12f,
                            center = Offset(pt.x, pt.y),
                            style = Stroke(width = 2f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Self-contained EGL10 + OpenGL ES 2.0 Ray-Sphere Renderer running on a TextureView thread.
 * Draws only on state changes (zero wasted GPU cycles when idle) and cleans up every GL/EGL
 * handle cleanly on disposal.
 */
private class GlobeTextureRenderer(
    private val onFailure: () -> Unit,
) : TextureView.SurfaceTextureListener {

    private val running = AtomicBoolean(false)
    private val dirty = AtomicBoolean(true)
    private val lock = Object()

    @Volatile private var pendingBitmap: Bitmap? = null
    @Volatile private var uploadedBitmapRef: Bitmap? = null
    @Volatile private var centerLonDeg: Float = 7f
    @Volatile private var centerLatDeg: Float = 49f
    @Volatile private var zoom: Float = 1.12f
    @Volatile private var sunLonDeg: Float = 0f
    @Volatile private var sunLatDeg: Float = 10f
    @Volatile private var viewW: Int = 1
    @Volatile private var viewH: Int = 1

    private var renderThread: Thread? = null

    fun updateState(
        bitmap: Bitmap?,
        centerLonDeg: Float,
        centerLatDeg: Float,
        zoom: Float,
        sunLonDeg: Float,
        sunLatDeg: Float,
    ) {
        if (bitmap != null && !bitmap.isRecycled) {
            pendingBitmap = bitmap
        }
        this.centerLonDeg = centerLonDeg
        this.centerLatDeg = centerLatDeg
        this.zoom = zoom
        this.sunLonDeg = sunLonDeg
        this.sunLatDeg = sunLatDeg
        requestFrame()
    }

    private fun requestFrame() {
        dirty.set(true)
        synchronized(lock) { lock.notifyAll() }
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        viewW = width.coerceAtLeast(1)
        viewH = height.coerceAtLeast(1)
        startRenderLoop(surface)
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        viewW = width.coerceAtLeast(1)
        viewH = height.coerceAtLeast(1)
        requestFrame()
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        stopRenderLoop()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit

    fun release() {
        stopRenderLoop()
    }

    private fun startRenderLoop(surfaceTexture: SurfaceTexture) {
        stopRenderLoop()
        running.set(true)
        dirty.set(true)
        renderThread = Thread {
            val egl = javax.microedition.khronos.egl.EGLContext.getEGL() as EGL10
            var display: EGLDisplay = EGL10.EGL_NO_DISPLAY
            var context: EGLContext = EGL10.EGL_NO_CONTEXT
            var eglSurface: EGLSurface = EGL10.EGL_NO_SURFACE
            var program = 0
            var textureId = 0

            try {
                display = egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
                val version = IntArray(2)
                if (!egl.eglInitialize(display, version)) {
                    onFailure()
                    return@Thread
                }

                val attribs = intArrayOf(
                    EGL10.EGL_RENDERABLE_TYPE, 4, // EGL_OPENGL_ES2_BIT
                    EGL10.EGL_RED_SIZE, 8,
                    EGL10.EGL_GREEN_SIZE, 8,
                    EGL10.EGL_BLUE_SIZE, 8,
                    EGL10.EGL_ALPHA_SIZE, 8,
                    EGL10.EGL_DEPTH_SIZE, 0,
                    EGL10.EGL_STENCIL_SIZE, 0,
                    EGL10.EGL_NONE,
                )
                val configs = arrayOfNulls<EGLConfig>(1)
                val numCfg = IntArray(1)
                if (!egl.eglChooseConfig(display, attribs, configs, 1, numCfg) || numCfg[0] == null) {
                    onFailure()
                    return@Thread
                }
                val config = configs[0]!!

                val ctxAttribs = intArrayOf(0x3098, 2, EGL10.EGL_NONE) // EGL_CONTEXT_CLIENT_VERSION = 2
                context = egl.eglCreateContext(display, config, EGL10.EGL_NO_CONTEXT, ctxAttribs)
                eglSurface = egl.eglCreateWindowSurface(display, config, surfaceTexture, null)
                if (!egl.eglMakeCurrent(display, eglSurface, eglSurface, context)) {
                    onFailure()
                    return@Thread
                }

                program = buildProgram(VERTEX_SHADER, FRAGMENT_SHADER)
                if (program == 0) {
                    onFailure()
                    return@Thread
                }

                val texArr = IntArray(1)
                GLES20.glGenTextures(1, texArr, 0)
                textureId = texArr[0]
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

                val quadBuf = createFullScreenQuad()
                val aPos = GLES20.glGetAttribLocation(program, "aPosition")
                val uRes = GLES20.glGetUniformLocation(program, "uResolution")
                val uRadius = GLES20.glGetUniformLocation(program, "uRadius")
                val uCenter = GLES20.glGetUniformLocation(program, "uCenterLatLon")
                val uSun = GLES20.glGetUniformLocation(program, "uSunDir")
                val uHasTex = GLES20.glGetUniformLocation(program, "uHasTexture")
                val uTex = GLES20.glGetUniformLocation(program, "uEarthTex")

                while (running.get()) {
                    synchronized(lock) {
                        while (running.get() && !dirty.getAndSet(false)) {
                            try {
                                lock.wait(120L)
                            } catch (_: InterruptedException) {
                                break
                            }
                        }
                    }
                    if (!running.get()) break

                    // Upload texture once ready
                    val bmp = pendingBitmap
                    if (bmp != null && bmp !== uploadedBitmapRef && !bmp.isRecycled) {
                        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
                        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
                        uploadedBitmapRef = bmp
                    }

                    val w = viewW
                    val h = viewH
                    GLES20.glViewport(0, 0, w, h)
                    GLES20.glClearColor(0.012f, 0.035f, 0.086f, 1f)
                    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

                    GLES20.glUseProgram(program)
                    val radiusPx = minOf(w, h) * 0.42f * zoom
                    val cLatRad = (centerLatDeg * PI / 180.0).toFloat()
                    val cLonRad = (centerLonDeg * PI / 180.0).toFloat()
                    val sLatRad = (sunLatDeg * PI / 180.0).toFloat()
                    val sLonRad = (sunLonDeg * PI / 180.0).toFloat()

                    val sx = cos(sLatRad) * sin(sLonRad)
                    val sy = sin(sLatRad)
                    val sz = cos(sLatRad) * cos(sLonRad)

                    GLES20.glUniform2f(uRes, w.toFloat(), h.toFloat())
                    GLES20.glUniform1f(uRadius, radiusPx)
                    GLES20.glUniform2f(uCenter, cLatRad, cLonRad)
                    GLES20.glUniform3f(uSun, sx, sy, sz)
                    GLES20.glUniform1f(uHasTex, if (uploadedBitmapRef != null) 1f else 0f)
                    GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
                    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
                    GLES20.glUniform1i(uTex, 0)

                    quadBuf.position(0)
                    GLES20.glEnableVertexAttribArray(aPos)
                    GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 0, quadBuf)
                    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
                    GLES20.glDisableVertexAttribArray(aPos)

                    egl.eglSwapBuffers(display, eglSurface)
                }
            } catch (_: Throwable) {
                onFailure()
            } finally {
                if (textureId != 0) GLES20.glDeleteTextures(1, intArrayOf(textureId), 0)
                if (program != 0) GLES20.glDeleteProgram(program)
                if (display !== EGL10.EGL_NO_DISPLAY) {
                    egl.eglMakeCurrent(display, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT)
                    if (eglSurface !== EGL10.EGL_NO_SURFACE) egl.eglDestroySurface(display, eglSurface)
                    if (context !== EGL10.EGL_NO_CONTEXT) egl.eglDestroyContext(display, context)
                    egl.eglTerminate(display)
                }
            }
        }.apply {
            name = "MeridianGlobeGL"
            isDaemon = true
            start()
        }
    }

    private fun stopRenderLoop() {
        running.set(false)
        synchronized(lock) { lock.notifyAll() }
        renderThread?.let { t ->
            runCatching { t.join(400L) }
        }
        renderThread = null
        uploadedBitmapRef = null
    }

    private fun createFullScreenQuad(): FloatBuffer {
        val coords = floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f)
        return ByteBuffer.allocateDirect(coords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(coords)
                position(0)
            }
    }

    private fun buildProgram(vs: String, fs: String): Int {
        val vShader = compileShader(GLES20.GL_VERTEX_SHADER, vs)
        val fShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fs)
        if (vShader == 0 || fShader == 0) return 0
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vShader)
        GLES20.glAttachShader(prog, fShader)
        GLES20.glLinkProgram(prog)
        val status = IntArray(1)
        GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, status, 0)
        GLES20.glDeleteShader(vShader)
        GLES20.glDeleteShader(fShader)
        return if (status[0] != 0) prog else {
            GLES20.glDeleteProgram(prog)
            0
        }
    }

    private fun compileShader(type: Int, code: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, code)
        GLES20.glCompileShader(shader)
        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        return if (status[0] != 0) shader else {
            GLES20.glDeleteShader(shader)
            0
        }
    }

    companion object {
        private const val VERTEX_SHADER = """
            attribute vec2 aPosition;
            void main() {
                gl_Position = vec4(aPosition, 0.0, 1.0);
            }
        """

        // Pure mathematical ray-sphere shader upgraded with truckgame's rich day/night Fresnel & corona palette
        private const val FRAGMENT_SHADER = """
            precision highp float;
            uniform vec2 uResolution;
            uniform float uRadius;
            uniform vec2 uCenterLatLon;
            uniform vec3 uSunDir;
            uniform float uHasTexture;
            uniform sampler2D uEarthTex;

            const float PI = 3.14159265359;
            const float TWO_PI = 6.28318530718;

            void main() {
                vec2 center = uResolution * 0.5;
                vec2 p = (gl_FragCoord.xy - center) / uRadius;
                float r2 = dot(p, p);
                float r = sqrt(r2);

                // Truckgame deep royal-indigo cosmic backdrop with subtle horizon glow
                float bgDist = length((gl_FragCoord.xy - center) / max(uResolution.x, uResolution.y));
                vec3 spaceCol = mix(vec3(0.030, 0.068, 0.175), vec3(0.008, 0.014, 0.042), smoothstep(0.0, 0.78, bgDist));

                // Procedural twinkle starfield (matching truckgame's deep space feel)
                vec2 starCell = floor(gl_FragCoord.xy / 3.0);
                float starHash = fract(sin(dot(starCell, vec2(127.1, 311.7))) * 43758.5453);
                float starMask = smoothstep(0.9965, 0.9998, starHash);
                spaceCol += vec3(0.72, 0.85, 1.0) * starMask * 0.85;

                // Dual-layer Rayleigh sky-blue atmospheric corona & outer halo (truckgame style)
                if (r > 1.0) {
                    float halo = exp(-(r - 1.0) * 12.5);
                    float outer = exp(-(r - 1.0) * 3.6) * 0.34;
                    float warmRim = exp(-(r - 1.0) * 20.0) * 0.25;
                    vec3 atmo = mix(vec3(0.09, 0.38, 0.86), vec3(0.24, 0.78, 1.0), halo) * (halo * 0.74 + outer);
                    atmo += vec3(0.45, 0.86, 1.0) * warmRim;
                    gl_FragColor = vec4(spaceCol + atmo, 1.0);
                    return;
                }

                float pz = sqrt(max(0.0, 1.0 - r2));
                float sinCLat = sin(uCenterLatLon.x);
                float cosCLat = cos(uCenterLatLon.x);
                float cLon = uCenterLatLon.y;

                // Exact inverse orthographic spherical coordinates (identical to Kotlin projectOrtho)
                float sinLat = clamp(pz * sinCLat + p.y * cosCLat, -1.0, 1.0);
                float lat = asin(sinLat);
                float lon = cLon + atan(p.x, pz * cosCLat - p.y * sinCLat);

                // Sample bundled NASA Blue Marble texture (GL_REPEAT wraps seamlessly across antimeridian)
                float u = fract(lon / TWO_PI + 0.5);
                float v = clamp(0.5 - lat / PI, 0.001, 0.999);

                vec3 albedo;
                if (uHasTexture > 0.5) {
                    albedo = texture2D(uEarthTex, vec2(u, v)).rgb;
                } else {
                    albedo = vec3(0.06, 0.22, 0.42);
                }

                // World surface normal & view vector
                float cosLat = cos(lat);
                vec3 normal = normalize(vec3(cosLat * sin(lon), sin(lat), cosLat * cos(lon)));
                vec3 sunDir = normalize(uSunDir);
                vec3 viewWorld = normalize(vec3(cosCLat * sin(cLon), sinCLat, cosCLat * cos(cLon)));
                float ndotl = dot(normal, sunDir);
                float ndotv = max(0.0, pz);

                // Truckgame vivid sunlit hemisphere + deep cobalt-indigo night crescent
                float dayFactor = smoothstep(-0.20, 0.26, ndotl);
                float diffuse = max(0.0, ndotl);
                vec3 boostedAlbedo = pow(albedo, vec3(0.95)) * 1.12;
                vec3 dayCol = boostedAlbedo * (0.76 + 0.58 * diffuse);
                // Deep royal-indigo night tint matching truckgame's globeMaterials.ts
                vec3 nightCol = albedo * vec3(0.16, 0.22, 0.42) + vec3(0.008, 0.020, 0.055);

                // Detect water vs land for specular sun glint & twinkling night city lights
                float isWater = smoothstep(0.02, 0.14, albedo.b - max(albedo.r, albedo.g * 0.94));
                float land = 1.0 - isWater;

                // Crisp ocean specular glint on sunlit side
                vec3 halfVec = normalize(sunDir + viewWorld);
                float spec = pow(max(dot(normal, halfVec), 0.0), 36.0) * isWater * dayFactor * 0.34;

                // Truckgame golden-amber sunset/sunrise twilight terminator band
                float twilight = smoothstep(-0.22, 0.0, ndotl) * smoothstep(0.24, 0.0, ndotl);
                vec3 twilightTint = vec3(1.0, 0.56, 0.18) * twilight * 0.28;

                // Clean smooth night crescent + twilight + ocean specular (NO noisy night pixels!)
                vec3 earthCol = mix(nightCol, dayCol, dayFactor) + twilightTint + vec3(spec);

                // Truckgame subtle blue Fresnel inner atmospheric limb scattering
                float fresnel = pow(1.0 - ndotv, 2.8);
                vec3 limbCol = mix(vec3(0.08, 0.42, 0.88), vec3(0.28, 0.82, 1.0), dayFactor);
                earthCol += limbCol * fresnel * mix(0.42, 0.72, dayFactor);

                // Smooth 1px anti-aliased sphere limb blending into outer halo
                float edgeAA = smoothstep(1.0, 0.988, r);
                vec3 haloEdge = vec3(0.24, 0.78, 1.0) * 0.74;
                vec3 finalCol = mix(spaceCol + haloEdge, earthCol, edgeAA);

                gl_FragColor = vec4(finalCol, 1.0);
            }
        """
    }
}
