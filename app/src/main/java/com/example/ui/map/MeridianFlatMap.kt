package com.example.ui.map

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * 100% Offline, Zero-WebView, GPU-accelerated Flat World Map.
 * - Renders the bundled 2048x1024 NASA Blue Marble satellite map with seamless horizontal
 *   wrap-around tiling across the Pacific antimeridian.
 * - Instant real-time map style switching (DARK OPS, SATELLITE, CHART) via ColorMatrix.
 * - Silky pinch-to-zoom (1x full world -> 14x dense corridor zoom), momentum pan,
 *   double-tap zoom, smooth animated flyTo, lat/lon graticule, curved great-circle routes,
 *   zoom-smart hub beacons/labels, directional moving vehicle icons, and instant tap hit-testing.
 */
@Composable
fun MeridianFlatMap(
    uiState: MeridianUiState,
    controller: MeridianMapController,
    onUnitSelected: (String) -> Unit,
    onHubSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val textMeasurer = rememberTextMeasurer()

    var earthBmp by remember { mutableStateOf<ImageBitmap?>(null) }
    var borderArcs by remember { mutableStateOf<List<FloatArray>>(CountryBorderRepository.getBorderArcsSync()) }
    LaunchedEffect(Unit) {
        val base = EarthTextureCache.getBitmap(context)
        val borders = CountryBorderRepository.getBorderArcs(context)
        borderArcs = borders
        earthBmp = if (base != null && borders.isNotEmpty()) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                CountryBorderRepository.bakeBordersOntoBitmap(base, borders).asImageBitmap()
            }
        } else {
            EarthTextureCache.getImageBitmap(context)
        }
    }

    var inertiaJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    // Animated flyTo requests shared seamlessly with 3D Globe
    val flyToReq = controller.pendingFlyTo
    LaunchedEffect(flyToReq?.id) {
        val req = flyToReq ?: return@LaunchedEffect
        inertiaJob?.cancel()
        val startLon = controller.centerLon
        val startLat = controller.centerLat
        val dLon = shortestLonDelta(startLon, req.lon)
        val dLat = req.lat - startLat
        val startZoom = controller.flatZoom
        val targetZoom = (req.flatZoom ?: startZoom).coerceIn(FLAT_MIN_ZOOM, FLAT_MAX_ZOOM)

        val anim = Animatable(0f)
        anim.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing)) {
            val t = value.toDouble()
            controller.centerLon = wrapLon(startLon + dLon * t)
            controller.centerLat = (startLat + dLat * t).coerceIn(-76.0, 76.0)
            controller.flatZoom = startZoom + (targetZoom - startZoom) * t
        }
        controller.consumeFlyTo(req.id)
    }

    val pulse by rememberInfiniteTransition(label = "flat_map_pulse").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse",
    )

    val colorFilter = remember(controller.flatStyle) {
        when (controller.flatStyle) {
            FlatMapStyle.SATELLITE -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.08f, 0f, 0f, 0f, 4f,
                        0f, 1.08f, 0f, 0f, 4f,
                        0f, 0f, 1.12f, 0f, 8f,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
            FlatMapStyle.DARK_OPS -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.28f, 0.08f, 0.04f, 0f, 4f,
                        0.06f, 0.34f, 0.14f, 0f, 10f,
                        0.04f, 0.18f, 0.56f, 0f, 22f,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
            FlatMapStyle.BLUEPRINT -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.12f, 0.18f, 0.08f, 0f, 6f,
                        0.14f, 0.42f, 0.24f, 0f, 18f,
                        0.24f, 0.52f, 0.72f, 0f, 34f,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
        }
    }

    val divisionFleet = uiState.divisionFleet
    val ownedHubSet = uiState.unlockedHubCodes
    val routeVersion by RealRouteRepository.version.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                when (controller.flatStyle) {
                    FlatMapStyle.SATELLITE -> Color(0xFF041226)
                    FlatMapStyle.DARK_OPS -> Color(0xFF050C18)
                    FlatMapStyle.BLUEPRINT -> Color(0xFF061B33)
                },
            )
            // Seamless multi-touch pan + pinch-to-zoom + momentum inertia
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
                            val w = size.width.toDouble().coerceAtLeast(1.0)
                            val nextZoom = (controller.flatZoom * zoomChange).coerceIn(FLAT_MIN_ZOOM, FLAT_MAX_ZOOM)
                            if (zoomChange < 0.94f && controller.flatZoom <= FLAT_MIN_ZOOM + 0.04) {
                                controller.projection = MapProjection.GLOBE_3D
                                event.changes.forEach { it.consume() }
                                break
                            }
                            val nextWorldW = w * nextZoom
                            val nextWorldH = nextWorldW * 0.5

                            // Convert pixel pan into exact degrees at current zoom
                            val degPerPxLon = 360.0 / nextWorldW
                            val degPerPxLat = 180.0 / nextWorldH
                            val dLon = -pan.x * degPerPxLon
                            val dLat = pan.y * degPerPxLat

                            controller.flatZoom = nextZoom
                            controller.centerLon = wrapLon(controller.centerLon + dLon)
                            controller.centerLat = (controller.centerLat + dLat).coerceIn(-76.0, 76.0)

                            val now = System.currentTimeMillis()
                            val dt = ((now - lastTimeMs).coerceAtLeast(8L)) / 1000.0
                            lastTimeMs = now
                            velLon = velLon * 0.4 + (dLon / dt) * 0.6
                            velLat = velLat * 0.4 + (dLat / dt) * 0.6
                            event.changes.forEach { it.consume() }
                        }
                    }

                    if (moved && hypot(velLon, velLat) > 4.0) {
                        inertiaJob = scope.launch {
                            var vx = velLon.coerceIn(-160.0, 160.0)
                            var vy = velLat.coerceIn(-80.0, 80.0)
                            while (hypot(vx, vy) > 0.8) {
                                controller.centerLon = wrapLon(controller.centerLon + vx * 0.016)
                                controller.centerLat = (controller.centerLat + vy * 0.016).coerceIn(-76.0, 76.0)
                                vx *= 0.90
                                vy *= 0.90
                                delay(16L)
                            }
                        }
                    }
                }
            }
            // Tap hit-testing + Double-tap zoom into region
            .pointerInput(divisionFleet, controller.centerLon, controller.centerLat, controller.flatZoom) {
                detectTapGestures(
                    onDoubleTap = { tap ->
                        if (controller.flatZoom >= 40.0) {
                            controller.flyTo(controller.centerLon, controller.centerLat, targetFlatZoom = FLAT_OVERVIEW_ZOOM)
                            return@detectTapGestures
                        }
                        val worldW = size.width.toDouble() * controller.flatZoom
                        val worldH = worldW * 0.5
                        val targetLon = wrapLon(controller.centerLon + ((tap.x - size.width * 0.5) / worldW) * 360.0)
                        val targetLat = (controller.centerLat - ((tap.y - size.height * 0.5) / worldH) * 180.0).coerceIn(-74.0, 74.0)
                        val nextZ = (controller.flatZoom * 2.4).coerceIn(FLAT_MIN_ZOOM, FLAT_MAX_ZOOM)
                        controller.flyTo(targetLon, targetLat, targetFlatZoom = nextZ)
                    },
                    onTap = { tap ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val worldW = w * controller.flatZoom.toFloat()
                        val worldH = worldW * 0.5f

                        fun toScreen(lat: Double, lon: Double): Offset {
                            val dLon = shortestLonDelta(controller.centerLon, lon).toFloat()
                            val sx = w * 0.5f + (dLon / 360f) * worldW
                            val sy = h * 0.5f + ((controller.centerLat - lat).toFloat() / 180f) * worldH
                            return Offset(sx, sy)
                        }

                        // Priority 1: moving or stationed vehicles (exact position on real road curve)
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
                                    val hub = WorldCatalog.hubsByCode[u.currentHubCode] ?: continue
                                    hub.lat to hub.lon
                                }
                            } else {
                                val hub = WorldCatalog.hubsByCode[u.currentHubCode] ?: continue
                                hub.lat to hub.lon
                            }
                            val p = toScreen(lat, lon)
                            val dist = hypot(tap.x - p.x, tap.y - p.y)
                            if (dist < bestUnitDist) {
                                bestUnitDist = dist
                                bestUnitId = u.id
                            }
                        }
                        if (bestUnitId != null) {
                            onUnitSelected(bestUnitId)
                            return@detectTapGestures
                        }

                        // Priority 2: hubs
                        var bestHubCode: String? = null
                        var bestHubDist = 52f
                        for (hub in WorldCatalog.hubs) {
                            val p = toScreen(hub.lat, hub.lon)
                            val dist = hypot(tap.x - p.x, tap.y - p.y)
                            if (dist < bestHubDist) {
                                bestHubDist = dist
                                bestHubCode = hub.code
                            }
                        }
                        if (bestHubCode != null) {
                            WorldCatalog.hubsByCode[bestHubCode]?.let { hub ->
                                controller.flyTo(hub.lon, hub.lat, targetFlatZoom = maxOf(controller.flatZoom, 5.2))
                            }
                            onHubSelected(bestHubCode)
                        }
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val zoom = controller.flatZoom.toFloat()
            // Keep world height >= viewport aspect cleanly by using exact equirectangular 2:1 world scale
            val worldW = w * zoom
            val worldH = worldW * 0.5f

            val centerU = ((controller.centerLon + 180.0) / 360.0).toFloat()
            val centerV = ((90.0 - controller.centerLat) / 180.0).toFloat()
            val originX = w * 0.5f - centerU * worldW
            val originY = h * 0.5f - centerV * worldH

            // 1. Viewport-exact source-crop slicing across wrapped tiles (-1, 0, +1).
            // Handles extreme zoom (up to 64x) with zero HWUI texture overflow & sub-pixel pin alignment!
            earthBmp?.let { bmp ->
                val bmpW = bmp.width
                val bmpH = bmp.height
                for (wrap in -1..1) {
                    val tx = originX + wrap * worldW
                    val dstL = maxOf(0f, tx)
                    val dstR = minOf(w, tx + worldW)
                    val dstT = maxOf(0f, originY)
                    val dstB = minOf(h, originY + worldH)
                    if (dstR <= dstL || dstB <= dstT) continue

                    val srcL = ((dstL - tx) / worldW) * bmpW
                    val srcR = ((dstR - tx) / worldW) * bmpW
                    val srcT = ((dstT - originY) / worldH) * bmpH
                    val srcB = ((dstB - originY) / worldH) * bmpH

                    val srcX0 = floor(srcL).toInt().coerceIn(0, bmpW - 1)
                    val srcX1 = ceil(srcR).toInt().coerceIn(srcX0 + 1, bmpW)
                    val srcY0 = floor(srcT).toInt().coerceIn(0, bmpH - 1)
                    val srcY1 = ceil(srcB).toInt().coerceIn(srcY0 + 1, bmpH)

                    val alignedL = tx + (srcX0.toFloat() / bmpW) * worldW
                    val alignedR = tx + (srcX1.toFloat() / bmpW) * worldW
                    val alignedT = originY + (srcY0.toFloat() / bmpH) * worldH
                    val alignedB = originY + (srcY1.toFloat() / bmpH) * worldH

                    clipRect(left = dstL, top = dstT, right = dstR, bottom = dstB) {
                        drawImage(
                            image = bmp,
                            srcOffset = IntOffset(srcX0, srcY0),
                            srcSize = IntSize(srcX1 - srcX0, srcY1 - srcY0),
                            dstOffset = IntOffset(alignedL.roundToInt(), alignedT.roundToInt()),
                            dstSize = IntSize(
                                (alignedR - alignedL).roundToInt().coerceAtLeast(1),
                                (alignedB - alignedT).roundToInt().coerceAtLeast(1),
                            ),
                            colorFilter = colorFilter,
                            filterQuality = FilterQuality.High,
                        )
                    }
                }
            }

            fun toScreen(lat: Double, lon: Double): Offset {
                val dLon = shortestLonDelta(controller.centerLon, lon).toFloat()
                val sx = w * 0.5f + (dLon / 360f) * worldW
                val sy = h * 0.5f + ((controller.centerLat - lat).toFloat() / 180f) * worldH
                return Offset(sx, sy)
            }

            // 2. Crisp dynamic latitude/longitude graticule lines
            val gridStep = when {
                zoom >= 32.0f -> 1
                zoom >= 16.0f -> 2
                zoom >= 6.0f -> 5
                zoom >= 2.8f -> 15
                else -> 30
            }
            val gridColor = when (controller.flatStyle) {
                FlatMapStyle.BLUEPRINT -> MaritimeCyan.copy(alpha = 0.24f)
                FlatMapStyle.DARK_OPS -> Color(0xFF3B82F6).copy(alpha = 0.14f)
                FlatMapStyle.SATELLITE -> Color.White.copy(alpha = 0.10f)
            }
            for (lat in -60..60 step gridStep) {
                val sy = toScreen(lat.toDouble(), controller.centerLon).y
                if (sy in -4f..(h + 4f)) {
                    drawLine(gridColor, Offset(0f, sy), Offset(w, sy), strokeWidth = 1f)
                }
            }
            for (lon in -180 until 180 step gridStep) {
                val sx = toScreen(controller.centerLat, lon.toDouble()).x
                if (sx in -4f..(w + 4f)) {
                    drawLine(gridColor, Offset(sx, 0f), Offset(sx, h), strokeWidth = 1f)
                }
            }

            // Real-world international country boundary lines (Trucks Manager 2026/2027 crisp vector style)
            if (borderArcs.isNotEmpty()) {
                val borderColor = when (controller.flatStyle) {
                    FlatMapStyle.DARK_OPS -> Color(0xFF94C5F8).copy(alpha = 0.56f)
                    FlatMapStyle.SATELLITE -> Color.White.copy(alpha = 0.52f)
                    FlatMapStyle.BLUEPRINT -> Color(0xFF38BDF8).copy(alpha = 0.65f)
                }
                val borderStroke = Stroke(
                    width = (1.15f + (zoom * 0.08f)).coerceIn(1.1f, 2.2f),
                    cap = StrokeCap.Round,
                )
                for (arc in borderArcs) {
                    val path = Path()
                    var pen = false
                    var prevX = 0f
                    var i = 0
                    while (i + 1 < arc.size) {
                        val lon = arc[i].toDouble()
                        val lat = arc[i + 1].toDouble()
                        val pt = toScreen(lat, lon)
                        if (pen && abs(pt.x - prevX) > worldW * 0.45f) {
                            pen = false
                        }
                        prevX = pt.x
                        if (!pen) {
                            path.moveTo(pt.x, pt.y)
                            pen = true
                        } else {
                            path.lineTo(pt.x, pt.y)
                        }
                        i += 2
                    }
                    drawPath(path = path, color = borderColor, style = borderStroke)
                }
            }

            // Trigger live recomposition whenever a real OSRM highway finishes caching
            if (routeVersion < 0) return@Canvas

            // Background opened corridors rendered along real highway/curved paths (dashed, subtle)
            val openedCorridors = uiState.openedRoutes.filter { it.mode == uiState.activeDivision }
            if (openedCorridors.isNotEmpty()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(9f, 11f), phase = -pulse * 40f)
                for (rt in openedCorridors) {
                    val o = WorldCatalog.hubsByCode[rt.originCode] ?: continue
                    val d = WorldCatalog.hubsByCode[rt.destCode] ?: continue
                    val resolved = RealRouteRepository.getRoute(o, d, rt.mode)
                    val path = Path()
                    var prevX = 0f
                    var pen = false
                    for (gp in resolved.points) {
                        val pt = toScreen(gp.lat, gp.lon)
                        if (pen && abs(pt.x - prevX) > worldW * 0.45f) {
                            pen = false
                        }
                        prevX = pt.x
                        if (!pen) {
                            path.moveTo(pt.x, pt.y)
                            pen = true
                        } else {
                            path.lineTo(pt.x, pt.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = uiState.activeDivision.accent.copy(alpha = 0.22f),
                        style = Stroke(width = 1.4f, cap = StrokeCap.Round, pathEffect = dash),
                    )
                }
            }

            // 3. Active Real-World Curved Road / Sea / Air Corridors
            for (u in divisionFleet) {
                val asg = u.assignment ?: continue
                val o = WorldCatalog.hubsByCode[asg.originCode] ?: continue
                val d = WorldCatalog.hubsByCode[asg.destCode] ?: continue
                val isSelected = u.id == uiState.selectedUnitId
                val arcColor = if (u.status == UnitStatus.BROKEN_DOWN) CriticalCoral else u.mode.accent

                val route = RealRouteRepository.getRoute(o, d, u.mode)
                val pts = route.points
                val cum = route.cumulativeKm
                val totalKm = cum.lastOrNull()?.coerceAtLeast(0.001) ?: 1.0
                val prog = asg.progress.toDouble().coerceIn(0.0, 1.0)

                val pathFull = Path()
                val pathDone = Path()
                var prevX = 0f
                var prevDoneX = 0f
                var penFull = false
                var penDone = false
                for (i in pts.indices) {
                    val f = (cum[i] / totalKm).coerceIn(0.0, 1.0)
                    val pt = toScreen(pts[i].lat, pts[i].lon)
                    // Break path cleanly on antimeridian wrap jump
                    if (penFull && abs(pt.x - prevX) > worldW * 0.45f) {
                        penFull = false
                        penDone = false
                    }
                    prevX = pt.x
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
                        prevDoneX = pt.x
                    }
                }
                // Terminate completed highlight cleanly under exact vehicle position
                val curGp = route.sampleAt(prog)
                val curScreen = toScreen(curGp.lat, curGp.lon)
                if (penDone && abs(curScreen.x - prevDoneX) <= worldW * 0.45f) {
                    pathDone.lineTo(curScreen.x, curScreen.y)
                }

                // Subtle dark roadbed casing under real highways so curves pop sharply off satellite imagery
                if (u.mode == TransportMode.ROAD) {
                    drawPath(
                        path = pathFull,
                        color = Color(0xFF020710).copy(alpha = if (isSelected) 0.72f else 0.48f),
                        style = Stroke(width = if (isSelected) 6.2f else 4.2f, cap = StrokeCap.Round),
                    )
                }
                drawPath(
                    path = pathFull,
                    color = arcColor.copy(alpha = if (isSelected) 0.56f else 0.36f),
                    style = Stroke(width = if (isSelected) 3.4f else 2.2f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = pathDone,
                    color = arcColor.copy(alpha = if (isSelected) 1.0f else 0.92f),
                    style = Stroke(width = if (isSelected) 4.4f else 3.0f, cap = StrokeCap.Round),
                )
            }

            // 4. Hub Beacons + Priority-Sorted Collision-Culled City Labels (zero overcrowding!)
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

            val codeStyle = TextStyle(
                fontFamily = JetBrainsMonoFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (zoom >= 6.0f) 11.sp else 9.2.sp,
                color = InkWhite,
            )
            val nameStyle = TextStyle(
                fontFamily = JetBrainsMonoFont,
                fontWeight = FontWeight.Medium,
                fontSize = if (zoom >= 6.0f) 7.6.sp else 6.8.sp,
                color = InkWhite,
            )

            data class VisibleFlatHub(
                val code: String,
                val name: String,
                val pt: Offset,
                val isHq: Boolean,
                val isOwned: Boolean,
                val priority: Int,
            )

            val visibleHubs = ArrayList<VisibleFlatHub>(WorldCatalog.hubs.size)
            for (hub in WorldCatalog.hubs) {
                val pt = toScreen(hub.lat, hub.lon)
                if (pt.x !in -40f..(w + 40f) || pt.y !in -40f..(h + 40f)) continue

                val isHq = hub.code == uiState.hqHubCode
                val isOwned = hub.code in ownedHubSet
                val isSelectedEnd = hub.code in selectedRouteHubs
                val isActiveEnd = hub.code in activeRouteHubs
                val pinColor = when {
                    isHq -> HighwayAmber
                    isOwned -> SignalEmerald
                    isActiveEnd -> MaritimeCyan
                    else -> Color(0xFF94A3B8)
                }

                if (isOwned || isHq) {
                    val rippleR = (9f + pulse * 14f) * (if (isHq) 1.25f else 1.0f)
                    drawCircle(
                        color = pinColor.copy(alpha = (1f - pulse) * 0.42f),
                        radius = rippleR,
                        center = pt,
                        style = Stroke(width = 1.6f),
                    )
                }
                drawCircle(
                    color = Color(0xFF040A14),
                    radius = if (isHq) 7.5f else if (isOwned) 5.8f else if (zoom >= 3.5f) 3.6f else 2.4f,
                    center = pt,
                )
                drawCircle(
                    color = if (isOwned || isHq || isActiveEnd) pinColor else pinColor.copy(alpha = 0.55f),
                    radius = if (isHq) 5.4f else if (isOwned) 4.0f else if (zoom >= 3.5f) 2.4f else 1.5f,
                    center = pt,
                )

                val priority = when {
                    isHq -> 0
                    isSelectedEnd -> 1
                    isActiveEnd -> 2
                    isOwned -> 3
                    else -> 4
                }
                visibleHubs.add(VisibleFlatHub(hub.code, hub.name, pt, isHq, isOwned, priority))
            }

            visibleHubs.sortBy { it.priority }
            val labelPlacer = LabelPlacer(paddingPx = 12f)
            for (vh in visibleHubs) {
                val allowedByZoom = when (vh.priority) {
                    0, 1 -> true
                    2 -> zoom >= 1.3f
                    3 -> zoom >= 2.4f
                    else -> zoom >= 5.2f
                }
                if (!allowedByZoom) continue

                val nameRes = textMeasurer.measure(vh.name, nameStyle)
                val boxW = nameRes.size.width.toFloat()
                val boxH = nameRes.size.height.toFloat()
                val tx = vh.pt.x + 6f
                val ty = vh.pt.y - boxH * 0.5f

                if (!labelPlacer.tryPlace(tx, ty, boxW, boxH)) continue

                drawRoundRect(
                    color = Color(0xFF050C18).copy(alpha = 0.58f),
                    topLeft = Offset(tx - 3f, ty - 1f),
                    size = Size(boxW + 6f, boxH + 2f),
                    cornerRadius = CornerRadius(3f, 3f),
                )
                drawText(
                    textLayoutResult = nameRes,
                    color = when {
                        vh.isHq -> HighwayAmber
                        vh.isOwned -> InkWhite
                        else -> Color(0xFFD0DEEE)
                    },
                    topLeft = Offset(tx, ty),
                )
            }

            // 5. Directional Moving Vehicle Silhouettes + Callsign Badge when zoomed in
            val callsignStyle = TextStyle(
                fontFamily = JetBrainsMonoFont,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                color = InkWhite,
            )
            for (u in divisionFleet) {
                val asg = u.assignment
                val isSelected = u.id == uiState.selectedUnitId
                val markerColor = if (u.status == UnitStatus.BROKEN_DOWN) CriticalCoral else u.mode.accent

                if (asg != null) {
                    val o = WorldCatalog.hubsByCode[asg.originCode] ?: continue
                    val d = WorldCatalog.hubsByCode[asg.destCode] ?: continue
                    val route = RealRouteRepository.getRoute(o, d, u.mode)
                    val pNow = asg.progress.toDouble().coerceIn(0.0, 0.996)
                    val pNext = (pNow + 0.015).coerceAtMost(1.0)
                    val gpNow = route.sampleAt(pNow)
                    val gpNxt = route.sampleAt(pNext)
                    val sNow = toScreen(gpNow.lat, gpNow.lon)
                    if (sNow.x !in -40f..(w + 40f) || sNow.y !in -40f..(h + 40f)) continue
                    val sNxt = toScreen(gpNxt.lat, gpNxt.lon)
                    val bearing = screenBearingDeg(sNow, sNxt)

                    val truckPaintColor = if (u.mode == TransportMode.ROAD) {
                        com.example.ui.components.VEHICLE_LIVERY_DETAILS.getOrElse(u.liveryIndex) {
                            com.example.ui.components.VEHICLE_LIVERY_DETAILS.first()
                        }.paintColor
                    } else {
                        markerColor
                    }
                    val truckScale = when {
                        u.mode == TransportMode.ROAD && zoom >= 14.0f -> 1.90f
                        u.mode == TransportMode.ROAD && zoom >= 10.0f -> 1.60f
                        u.mode == TransportMode.ROAD && zoom >= 7.0f -> 1.35f
                        zoom >= 5f -> 1.15f
                        else -> 1.0f
                    }
                    drawVehicleMarker(
                        center = sNow,
                        bearingDeg = bearing,
                        mode = u.mode,
                        accent = truckPaintColor,
                        isSelected = isSelected,
                        scale = truckScale,
                    )
                    if (u.mode != TransportMode.ROAD && (isSelected || zoom >= 4.0f)) {
                        val cRes = textMeasurer.measure(u.callsign, callsignStyle)
                        drawText(
                            textLayoutResult = cRes,
                            color = markerColor,
                            topLeft = Offset(sNow.x - cRes.size.width * 0.5f, sNow.y - 24f),
                        )
                    }
                } else {
                    val hub = WorldCatalog.hubsByCode[u.currentHubCode] ?: continue
                    val s = toScreen(hub.lat, hub.lon)
                    if (isSelected && s.x in -40f..(w + 40f) && s.y in -40f..(h + 40f)) {
                        drawCircle(markerColor, radius = 13f, center = s, style = Stroke(width = 2.2f))
                    }
                }
            }
        }
    }
}
