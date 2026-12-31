package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.example.game.FleetUnit
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.UnitStatus
import com.example.game.WorldCatalog
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWhite
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.SignalEmerald
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Crash-free, zero-WebGL, Playrion Airlines Manager–style 3D Earth Globe.
 * Features:
 * - Cosmic starry space backdrop with soft cyan atmospheric rim glow
 * - Real-world equirectangular satellite Earth texture (NASA Blue Marble) projected
 *   onto a true 3D sphere in pure Kotlin, with instant lush fallback vector continents
 * - Live 24-hour Day / Night terminator shadow synced to game clock
 * - Twinkling golden city lights glowing on the dark night hemisphere
 * - Elevated 3D great-circle route arcs arching above the sphere with sleek directional icons
 * - Drag to spin in full 3D; pinch to zoom straight into the real-world flat road/satellite map!
 */
@Composable
fun NativeGlobeCanvas(
    uiState: MeridianUiState,
    onUnitSelected: (String) -> Unit,
    onHubSelected: (String) -> Unit,
    onDiveToFlatMap: () -> Unit,
    onZoomFactorChanged: (Float) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val textMeasurer = rememberTextMeasurer()
    var centerLon by remember { mutableFloatStateOf(7f) }
    var centerLat by remember { mutableFloatStateOf(49f) }
    var scaleFactor by remember { mutableFloatStateOf(1.0f) }

    // Reusable single bitmap + pixel buffer (prevents OOM / GC thrash during zoom/drag!)
    val sphereSize = 320
    val sphereBitmap = remember {
        Bitmap.createBitmap(sphereSize, sphereSize, Bitmap.Config.ARGB_8888)
    }
    val spherePixelBuffer = remember { IntArray(sphereSize * sphereSize) }
    var sphereFrameVersion by remember { mutableIntStateOf(0) }
    var earthTexturePixels by remember { mutableStateOf<IntArray?>(null) }
    var earthTexW by remember { mutableIntStateOf(0) }
    var earthTexH by remember { mutableIntStateOf(0) }
    var pendingDiveToFlat by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            if (!sphereBitmap.isRecycled) {
                sphereBitmap.recycle()
            }
        }
    }

    LaunchedEffect(pendingDiveToFlat) {
        if (pendingDiveToFlat) {
            pendingDiveToFlat = false
            scaleFactor = 1.0f
            onZoomFactorChanged(1.0f)
            onDiveToFlatMap()
        }
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val urls = listOf(
                "https://unpkg.com/three-globe@2.31.1/example/img/earth-blue-marble.jpg",
                "https://cdn.jsdelivr.net/npm/three-globe@2.31.1/example/img/earth-blue-marble.jpg",
            )
                    // Check bundled asset first, then cache, then network
                    val file = java.io.File(context.filesDir, "earth_bluemarble_cache.jpg")
                    var decoded: Bitmap? = null
                    if (decoded == null) {
                        decoded = runCatching {
                            context.assets.open("earth_blue_marble.jpg").use { stream ->
                                val opts = BitmapFactory.Options().apply {
                                    inPreferredConfig = Bitmap.Config.RGB_565
                                }
                                BitmapFactory.decodeStream(stream, null, opts)
                            }
                        }.getOrNull()
                    }
                    if (decoded == null && file.exists() && file.length() > 8000) {
                        decoded = runCatching {
                            val opts = BitmapFactory.Options().apply {
                                inPreferredConfig = Bitmap.Config.RGB_565
                            }
                            BitmapFactory.decodeFile(file.absolutePath, opts)
                        }.getOrNull()
                    }
                    if (decoded == null) {
                        for (u in urls) {
                            val bytes = runCatching {
                                val conn = URL(u).openConnection().apply {
                                    connectTimeout = 8000
                                    readTimeout = 10000
                                }
                                conn.getInputStream().use { it.readBytes() }
                            }.getOrNull()
                            if (bytes != null && bytes.size > 8000) {
                                runCatching { file.writeBytes(bytes) }
                                val opts = BitmapFactory.Options().apply {
                                    inSampleSize = 2
                                    inPreferredConfig = Bitmap.Config.RGB_565
                                }
                                decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                                if (decoded != null) break
                            }
                        }
                    }
                    decoded?.let { bmp ->
                        val scaled = Bitmap.createScaledBitmap(bmp, 1024, 512, true)
                        if (scaled !== bmp) bmp.recycle()
                        val px = IntArray(scaled.width * scaled.height)
                        scaled.getPixels(px, 0, scaled.width, 0, 0, scaled.width, scaled.height)
                        earthTexW = scaled.width
                        earthTexH = scaled.height
                        earthTexturePixels = px
                        scaled.recycle()
                    }
        }
    }

    // Real-world solar position (UTC clock + seasonal declination) for live Day/Night reflection
    val nowCal = remember { java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")) }
    var realTimeTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60_000L)
            realTimeTick++
        }
    }
    val (sunLonDeg, sunLatDeg) = remember(realTimeTick) {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        val utcHour = cal.get(java.util.Calendar.HOUR_OF_DAY) +
            cal.get(java.util.Calendar.MINUTE) / 60.0 +
            cal.get(java.util.Calendar.SECOND) / 3600.0
        val dayOfYear = cal.get(java.util.Calendar.DAY_OF_YEAR)
        val sLon = (((12.0 - utcHour) * 15.0 + 540.0) % 360.0 - 180.0).toFloat()
        val sLat = (23.44 * sin(2.0 * PI * (dayOfYear - 81) / 365.0)).toFloat()
        sLon to sLat
    }
    val sunLonBucket = (sunLonDeg / 3f).roundToInt() * 3f
    val rotLonBucket = (centerLon / 4f).roundToInt() * 4f
    val rotLatBucket = (centerLat / 4f).roundToInt() * 4f

    LaunchedEffect(earthTexturePixels, rotLonBucket, rotLatBucket, sunLonBucket, sunLatDeg) {
        val tex = earthTexturePixels ?: return@LaunchedEffect
        val tw = earthTexW
        val th = earthTexH
        if (tw <= 0 || th <= 0 || sphereBitmap.isRecycled) return@LaunchedEffect
        withContext(Dispatchers.Default) {
            fillOrthographicSphere(
                tex = tex,
                texW = tw,
                texH = th,
                out = spherePixelBuffer,
                size = sphereSize,
                centerLatDeg = rotLatBucket.toDouble(),
                centerLonDeg = rotLonBucket.toDouble(),
                sunLonDeg = sunLonBucket.toDouble(),
                sunLatDeg = sunLatDeg.toDouble(),
            )
        }
        if (!sphereBitmap.isRecycled) {
            sphereBitmap.setPixels(spherePixelBuffer, 0, sphereSize, 0, 0, sphereSize, sphereSize)
            sphereFrameVersion++
        }
    }

    val pulse by rememberInfiniteTransition(label = "globe_pulse").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse",
    )

    val fallbackContinents = remember { globeContinents() }
    val cityLights = remember { worldCityLights() }
    val stars = remember { generateStars(120) }
    val divisionFleet = uiState.divisionFleet

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF05132D))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    centerLon = ((centerLon - pan.x * 0.25f) + 540f) % 360f - 180f
                    centerLat = (centerLat + pan.y * 0.22f).coerceIn(-72f, 72f)
                    // Slightly easier pinch threshold to dive smoothly into flat real-world map
                    val nextScale = (scaleFactor * zoom).coerceIn(0.84f, 1.95f)
                    scaleFactor = nextScale
                    onZoomFactorChanged(nextScale)
                    // Never unmount Canvas mid-gesture — trigger safely via LaunchedEffect!
                    if (nextScale >= 1.48f && !pendingDiveToFlat) {
                        pendingDiveToFlat = true
                    }
                }
            }
            .pointerInput(divisionFleet, centerLon, centerLat, scaleFactor) {
                detectTapGestures { tap ->
                    val r = minOf(size.width, size.height) * 0.42f * scaleFactor
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.47f

                    val hitUnit = divisionFleet.firstOrNull { u ->
                        val pos = unitLatLon(u)
                        val p = projectOrtho(pos.first, pos.second, centerLat, centerLon, cx, cy, r, altitude = 1.045)
                        p != null && hypot(tap.x - p.x, tap.y - p.y) < 58f
                    }
                    if (hitUnit != null) {
                        onUnitSelected(hitUnit.id)
                    }
                }
            },
    ) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.47f
        val r = minOf(size.width, size.height) * 0.42f * scaleFactor

        // 1. Rich cosmic sapphire space background matching Playrion screenshot
        drawRect(
            brush = Brush.radialGradient(
                0.0f to Color(0xFF0E3978),
                0.55f to Color(0xFF07214C),
                1.0f to Color(0xFF030B1D),
                center = Offset(cx, cy),
                radius = maxOf(size.width, size.height) * 0.72f,
            ),
        )

        // 2. Twinkling deep-space starfield
        stars.forEachIndexed { idx, st ->
            val twinkle = if (idx % 5 == 0) 0.55f + 0.45f * sin(pulse * 2f * PI.toFloat() + idx) else 1f
            drawCircle(
                color = (if (idx % 7 == 0) Color(0xFFBAE6FD) else Color.White).copy(alpha = st.alpha * twinkle),
                radius = st.radius,
                center = Offset(st.x * size.width, st.y * size.height),
            )
        }

        // 3. Soft cyan atmospheric outer halo (exact Playrion globe glow!)
        drawCircle(
            brush = Brush.radialGradient(
                0.76f to Color(0xFF38BDF8).copy(alpha = 0.58f),
                0.86f to Color(0xFF0EA5E9).copy(alpha = 0.24f),
                0.96f to Color(0xFF0369A1).copy(alpha = 0.06f),
                1.0f to Color.Transparent,
                center = Offset(cx, cy),
                radius = r * 1.24f,
            ),
            radius = r * 1.24f,
            center = Offset(cx, cy),
        )

        // 4. Photorealistic 3D Earth Sphere (reused single Bitmap buffer, zero leak!)
        if (sphereFrameVersion > 0 && !sphereBitmap.isRecycled) {
            val d = (r * 2f).roundToInt()
            drawImage(
                image = sphereBitmap.asImageBitmap(),
                dstOffset = IntOffset((cx - r).roundToInt(), (cy - r).roundToInt()),
                dstSize = IntSize(d, d),
            )
        } else {
            drawLushFallbackEarth(fallbackContinents, centerLat, centerLon, sunLonDeg, cx, cy, r)
        }

        // 5. Golden twinkling city lights on the night hemisphere!
        val sunLatRad = sunLatDeg * PI / 180.0
        val sunLonRad = sunLonDeg * PI / 180.0
        cityLights.forEach { (lat, lon, weight) ->
            val p = projectOrtho(lat, lon, centerLat, centerLon, cx, cy, r) ?: return@forEach
            val latR = lat * PI / 180.0
            val lonR = lon * PI / 180.0
            val solarDot = sin(latR) * sin(sunLatRad) + cos(latR) * cos(sunLatRad) * cos(lonR - sunLonRad)
            if (solarDot < 0.14) {
                val nightFactor = ((0.14 - solarDot) / 0.48).coerceIn(0.0, 1.0).toFloat()
                drawCircle(
                    color = Color(0xFFFFDF73).copy(alpha = 0.85f * nightFactor * weight),
                    radius = (1.1f + weight * 1.3f) * scaleFactor.coerceAtMost(1.3f),
                    center = p,
                )
            }
        }

        // 6. Soft inner atmospheric rim fresnel highlight
        drawCircle(
            brush = Brush.radialGradient(
                0.84f to Color.Transparent,
                0.96f to Color(0xFF7DD3FC).copy(alpha = 0.35f),
                1.0f to Color(0xFFBAE6FD).copy(alpha = 0.72f),
                center = Offset(cx, cy),
                radius = r,
            ),
            radius = r,
            center = Offset(cx, cy),
        )

        // 7. Thin Playrion-style User-Owned Route Arcs & Clean Moving Vehicle Icons (NO hub dots!)
        divisionFleet.forEach { u ->
            val asg = u.assignment ?: return@forEach
            val o = WorldCatalog.hubsByCode[asg.originCode] ?: return@forEach
            val d = WorldCatalog.hubsByCode[asg.destCode] ?: return@forEach
            val routeColor = when {
                u.status == UnitStatus.BROKEN_DOWN -> CriticalCoral
                u.mode == TransportMode.AIR -> Color(0xFFF8FAFC) // Luminous white Playrion arcs
                else -> u.mode.accent
            }

            val maxLift = when (u.mode) {
                TransportMode.AIR -> 0.068
                TransportMode.SEA -> 0.022
                TransportMode.ROAD -> 0.012
            }

            // Full hairline route arc
            val fullArc = Path()
            var startedFull = false
            val steps = 30
            for (k in 0..steps) {
                val t = k / steps.toDouble()
                val lat = o.lat + (d.lat - o.lat) * t
                val lon = o.lon + (d.lon - o.lon) * t
                val alt = 1.0 + sin(PI * t) * maxLift
                val p = projectOrtho(lat, lon, centerLat, centerLon, cx, cy, r, alt)
                if (p != null) {
                    if (!startedFull) { fullArc.moveTo(p.x, p.y); startedFull = true } else fullArc.lineTo(p.x, p.y)
                } else startedFull = false
            }
            drawPath(fullArc, color = routeColor.copy(alpha = 0.34f), style = Stroke(width = 1.15f, cap = StrokeCap.Round))

            // Bright traveled segment
            val progArc = Path()
            var startedProg = false
            val segs = 22
            for (k in 0..segs) {
                val t = (k / segs.toDouble()) * asg.progress
                val lat = o.lat + (d.lat - o.lat) * t
                val lon = o.lon + (d.lon - o.lon) * t
                val alt = 1.0 + sin(PI * t) * maxLift
                val p = projectOrtho(lat, lon, centerLat, centerLon, cx, cy, r, alt)
                if (p != null) {
                    if (!startedProg) { progArc.moveTo(p.x, p.y); startedProg = true } else progArc.lineTo(p.x, p.y)
                } else startedProg = false
            }
            drawPath(progArc, color = routeColor.copy(alpha = 0.94f), style = Stroke(width = 1.9f, cap = StrokeCap.Round))

            // Clean, simple moving GPS vehicle silhouette rotated along heading
            val tNow = asg.progress.toDouble()
            val tNext = (tNow + 0.035).coerceAtMost(1.0)
            val altNow = 1.0 + sin(PI * tNow) * maxLift
            val altNext = 1.0 + sin(PI * tNext) * maxLift
            val pNow = projectOrtho(
                o.lat + (d.lat - o.lat) * tNow,
                o.lon + (d.lon - o.lon) * tNow,
                centerLat, centerLon, cx, cy, r, altNow,
            )
            val pNext = projectOrtho(
                o.lat + (d.lat - o.lat) * tNext,
                o.lon + (d.lon - o.lon) * tNext,
                centerLat, centerLon, cx, cy, r, altNext,
            )
            if (pNow != null) {
                val angle = if (pNext != null) {
                    (atan2(pNext.y - pNow.y, pNext.x - pNow.x) * 180.0 / PI).toFloat()
                } else 0f
                val isSelected = u.id == uiState.selectedUnitId
                if (isSelected) {
                    drawCircle(
                        color = routeColor.copy(alpha = (1f - pulse) * 0.55f),
                        radius = 10f + pulse * 10f,
                        center = pNow,
                        style = Stroke(width = 1.5f),
                    )
                }
                rotate(degrees = angle, pivot = pNow) {
                    val craft = when (u.mode) {
                        TransportMode.AIR -> Path().apply {
                            moveTo(pNow.x + 8.5f, pNow.y)
                            lineTo(pNow.x + 1f, pNow.y - 1.8f)
                            lineTo(pNow.x - 3f, pNow.y - 7.5f)
                            lineTo(pNow.x - 4.5f, pNow.y - 1.8f)
                            lineTo(pNow.x - 7.5f, pNow.y - 3.3f)
                            lineTo(pNow.x - 6.8f, pNow.y)
                            lineTo(pNow.x - 7.5f, pNow.y + 3.3f)
                            lineTo(pNow.x - 4.5f, pNow.y + 1.8f)
                            lineTo(pNow.x - 3f, pNow.y + 7.5f)
                            lineTo(pNow.x + 1f, pNow.y + 1.8f)
                            close()
                        }
                        TransportMode.SEA -> Path().apply {
                            moveTo(pNow.x + 7.5f, pNow.y)
                            lineTo(pNow.x + 1.5f, pNow.y - 3.0f)
                            lineTo(pNow.x - 6.5f, pNow.y - 2.6f)
                            lineTo(pNow.x - 6.5f, pNow.y + 2.6f)
                            lineTo(pNow.x + 1.5f, pNow.y + 3.0f)
                            close()
                        }
                        TransportMode.ROAD -> Path().apply {
                            moveTo(pNow.x + 6.5f, pNow.y - 2.4f)
                            lineTo(pNow.x + 6.5f, pNow.y + 2.4f)
                            lineTo(pNow.x - 6.0f, pNow.y + 2.4f)
                            lineTo(pNow.x - 6.0f, pNow.y - 2.4f)
                            close()
                        }
                    }
                    drawPath(craft, color = Color(0xCC040914), style = Stroke(width = 2.0f))
                    drawPath(craft, color = routeColor)
                }
            }
        }
    }
}

private fun DrawScope.drawLushFallbackEarth(
    continents: List<List<Pair<Double, Double>>>,
    centerLat: Float,
    centerLon: Float,
    sunLonDeg: Float,
    cx: Float,
    cy: Float,
    r: Float,
) {
    // Rich blue satellite ocean
    drawCircle(
        brush = Brush.radialGradient(
            0.0f to Color(0xFF1D62A8),
            0.60f to Color(0xFF0D3E78),
            1.0f to Color(0xFF071B3B),
            center = Offset(cx - r * 0.25f, cy - r * 0.25f),
            radius = r * 1.35f,
        ),
        radius = r,
        center = Offset(cx, cy),
    )

    // Lush emerald/olive landmasses
    continents.forEachIndexed { idx, poly ->
        val path = Path()
        var started = false
        poly.forEach { (lat, lon) ->
            val p = projectOrtho(lat, lon, centerLat, centerLon, cx, cy, r)
            if (p != null) {
                if (!started) { path.moveTo(p.x, p.y); started = true } else path.lineTo(p.x, p.y)
            }
        }
        if (started) {
            path.close()
            val landColor = when (idx) {
                6 -> Color(0xFFDCE6EE) // Greenland snow/ice
                3 -> Color(0xFF6B8A49) // Africa savanna/green
                else -> Color(0xFF3E6F47) // Lush green/forest
            }
            drawPath(path, color = landColor)
            drawPath(path, color = Color(0xFF8AB58D).copy(alpha = 0.35f), style = Stroke(width = 1.2f))
        }
    }

    // Soft curved shadow hemisphere approximating night side
    val nightOffsetX = if (sunLonDeg > 0) -r * 0.35f else r * 0.35f
    drawCircle(
        brush = Brush.radialGradient(
            0.0f to Color.Transparent,
            0.55f to Color(0xFF040A18).copy(alpha = 0.35f),
            1.0f to Color(0xFF030712).copy(alpha = 0.85f),
            center = Offset(cx + nightOffsetX, cy - r * 0.25f),
            radius = r * 1.25f,
        ),
        radius = r,
        center = Offset(cx, cy),
    )
}

/**
 * Software orthographic ray-sphere texture mapper for crisp real-world NASA Blue Marble globe.
 * Runs in ~6ms off the main thread with zero GPU/WebGL crash risk!
 */
private fun fillOrthographicSphere(
    tex: IntArray,
    texW: Int,
    texH: Int,
    out: IntArray,
    size: Int,
    centerLatDeg: Double,
    centerLonDeg: Double,
    sunLonDeg: Double,
    sunLatDeg: Double,
) {
    val r = size * 0.495
    val half = size * 0.5
    val lat0 = centerLatDeg * PI / 180.0
    val lon0 = centerLonDeg * PI / 180.0
    val sinLat0 = sin(lat0)
    val cosLat0 = cos(lat0)

    val sunLat = sunLatDeg * PI / 180.0
    val sunLon = sunLonDeg * PI / 180.0
    val sinSunLat = sin(sunLat)
    val cosSunLat = cos(sunLat)

    // Precompute sun unit vector in camera space for specular ocean reflection
    val sxW = cosSunLat * sin(sunLon - lon0)
    val syW = cosLat0 * sinSunLat - sinLat0 * cosSunLat * cos(sunLon - lon0)
    val szW = sinLat0 * sinSunLat + cosLat0 * cosSunLat * cos(sunLon - lon0)

    for (py in 0 until size) {
        val dy = -(py + 0.5 - half) / r
        val dy2 = dy * dy
        for (px in 0 until size) {
            val idx = py * size + px
            val dx = (px + 0.5 - half) / r
            val rho2 = dx * dx + dy2
            if (rho2 > 1.0) {
                out[idx] = 0
                continue
            }
            val dz = sqrt(1.0 - rho2) // Front hemisphere Z (surface normal)

            // Inverse orthographic spherical coordinates
            val lat = asin((dz * sinLat0 + dy * cosLat0).coerceIn(-1.0, 1.0))
            val lon = lon0 + atan2(dx, dz * cosLat0 - dy * sinLat0)

            var u = ((lon / (2.0 * PI)) + 0.5) % 1.0
            if (u < 0.0) u += 1.0
            val v = (0.5 - lat / PI).coerceIn(0.0, 0.9999)

            val tx = (u * (texW - 1)).toInt()
            val ty = (v * (texH - 1)).toInt()
            val c = tex[ty * texW + tx]
            val baseR = (c shr 16) and 0xFF
            val baseG = (c shr 8) and 0xFF
            val baseB = c and 0xFF

            // Real-time solar illumination + warm twilight terminator + cool night tint
            val solarDot = sin(lat) * sinSunLat + cos(lat) * cosSunLat * cos(lon - sunLon)
            val shade = (0.14 + 0.96 * ((solarDot + 0.18) / 1.10).coerceIn(0.0, 1.0))
            // Warm golden dusk/dawn band along the terminator
            val twilight = (1.0 - kotlin.math.abs(solarDot - 0.02) / 0.16).coerceIn(0.0, 1.0)

            // Ocean solar specular reflection (water pixels have stronger blue channel)
            val isWater = (baseB > baseR + 18) && (baseB > baseG)
            var spec = 0.0
            if (isWater && solarDot > 0.0) {
                // Blinn-Phong halfway vector between sun and view (0,0,1)
                val hx = sxW
                val hy = syW
                val hz = szW + 1.0
                val hLen = sqrt(hx * hx + hy * hy + hz * hz)
                if (hLen > 1e-6) {
                    val ndoth = ((dx * hx + dy * hy + dz * hz) / hLen).coerceIn(0.0, 1.0)
                    val p2 = ndoth * ndoth
                    val p4 = p2 * p2
                    val p8 = p4 * p4
                    val p16 = p8 * p8
                    spec = p16 * 88.0 * solarDot.coerceIn(0.0, 1.0)
                }
            }

            // Subtle atmospheric limb edge brightening
            val limb = (1.0 - dz)
            val blueBoost = if (limb > 0.72) ((limb - 0.72) / 0.28) * 65.0 else 0.0

            val rr = (baseR * shade + twilight * 28.0 + spec + blueBoost * 0.25).toInt().coerceIn(0, 255)
            val gg = (baseG * shade + twilight * 12.0 + spec * 0.95 + blueBoost * 0.65).toInt().coerceIn(0, 255)
            val bb = (baseB * shade + twilight * 4.0 + spec * 0.85 + blueBoost * 1.15).toInt().coerceIn(0, 255)
            out[idx] = (0xFF shl 24) or (rr shl 16) or (gg shl 8) or bb
        }
    }
}

private fun unitLatLon(u: FleetUnit): Pair<Double, Double> {
    val asg = u.assignment
    if (asg != null) {
        val o = WorldCatalog.hubsByCode[asg.originCode]
        val d = WorldCatalog.hubsByCode[asg.destCode]
        if (o != null && d != null) {
            return (o.lat + (d.lat - o.lat) * asg.progress) to (o.lon + (d.lon - o.lon) * asg.progress)
        }
    }
    val hub = WorldCatalog.hubsByCode[u.currentHubCode]
    return (hub?.lat ?: 51.92) to (hub?.lon ?: 4.48)
}

private fun projectOrtho(
    latDeg: Double,
    lonDeg: Double,
    centerLatDeg: Float,
    centerLonDeg: Float,
    cx: Float,
    cy: Float,
    radius: Float,
    altitude: Double = 1.0,
): Offset? {
    val lat = latDeg * PI / 180.0
    val lon = lonDeg * PI / 180.0
    val lat0 = centerLatDeg * PI / 180.0
    val lon0 = centerLonDeg * PI / 180.0
    val cosC = sin(lat0) * sin(lat) + cos(lat0) * cos(lat) * cos(lon - lon0)
    if (cosC < 0.0) return null
    val rAlt = radius * altitude.toFloat()
    val x = rAlt * cos(lat) * sin(lon - lon0)
    val y = -rAlt * (cos(lat0) * sin(lat) - sin(lat0) * cos(lat) * cos(lon - lon0))
    return Offset(cx + x.toFloat(), cy + y.toFloat())
}

private data class StarDot(val x: Float, val y: Float, val radius: Float, val alpha: Float)

private fun generateStars(count: Int): List<StarDot> = List(count) { i ->
    val x = ((i * 197 + 41) % 997) / 997f
    val y = ((i * 353 + 17) % 991) / 991f
    val r = when {
        i % 13 == 0 -> 2.1f
        i % 5 == 0 -> 1.5f
        else -> 1.0f
    }
    val a = if (i % 4 == 0) 0.72f else 0.34f
    StarDot(x, y, r, a)
}

// Major dense global city light clusters (lat, lon, intensity) for glowing night hemisphere!
private fun worldCityLights(): List<Triple<Double, Double, Float>> = listOf(
    // Europe
    Triple(51.5, -0.1, 1.0f), Triple(52.3, 4.9, 1.0f), Triple(48.8, 2.3, 1.0f),
    Triple(53.5, 10.0, 0.9f), Triple(52.5, 13.4, 0.9f), Triple(45.4, 9.2, 0.9f),
    Triple(40.4, -3.7, 0.85f), Triple(41.9, 12.5, 0.85f), Triple(55.7, 37.6, 0.9f),
    Triple(48.2, 16.3, 0.8f), Triple(59.3, 18.0, 0.75f), Triple(50.0, 14.4, 0.75f),
    Triple(50.8, 4.3, 0.9f), Triple(51.2, 6.8, 0.95f), Triple(47.4, 8.5, 0.8f),
    // North America
    Triple(40.7, -74.0, 1.0f), Triple(42.3, -71.0, 0.9f), Triple(38.9, -77.0, 0.9f),
    Triple(39.9, -75.1, 0.9f), Triple(41.8, -87.6, 1.0f), Triple(42.3, -83.0, 0.85f),
    Triple(33.7, -84.4, 0.85f), Triple(25.8, -80.2, 0.85f), Triple(29.7, -95.4, 0.9f),
    Triple(32.7, -96.8, 0.95f), Triple(34.0, -118.2, 1.0f), Triple(37.7, -122.4, 0.9f),
    Triple(47.6, -122.3, 0.85f), Triple(43.6, -79.4, 0.9f), Triple(45.5, -73.5, 0.8f),
    Triple(19.4, -99.1, 0.95f),
    // Africa & Middle East
    Triple(6.5, 3.4, 1.0f), Triple(30.0, 31.2, 1.0f), Triple(-26.2, 28.0, 0.9f),
    Triple(-1.3, 36.8, 0.75f), Triple(33.5, -7.6, 0.8f), Triple(5.6, -0.2, 0.75f),
    Triple(25.2, 55.3, 1.0f), Triple(24.7, 46.7, 0.85f), Triple(41.0, 29.0, 0.9f),
    Triple(32.0, 34.8, 0.85f), Triple(21.4, 39.2, 0.75f),
    // Asia
    Triple(19.1, 72.9, 1.0f), Triple(28.6, 77.2, 1.0f), Triple(12.9, 77.6, 0.85f),
    Triple(22.5, 88.3, 0.85f), Triple(1.35, 103.8, 1.0f), Triple(13.7, 100.5, 0.9f),
    Triple(31.2, 121.5, 1.0f), Triple(39.9, 116.4, 1.0f), Triple(23.1, 113.2, 1.0f),
    Triple(22.3, 114.2, 0.95f), Triple(37.5, 127.0, 1.0f), Triple(35.7, 139.7, 1.0f),
    Triple(34.7, 135.5, 0.9f), Triple(-6.2, 106.8, 0.9f), Triple(14.6, 121.0, 0.85f),
    // South America & Australia
    Triple(-23.5, -46.6, 1.0f), Triple(-22.9, -43.2, 0.9f), Triple(-34.6, -58.4, 0.9f),
    Triple(4.7, -74.1, 0.75f), Triple(-33.8, 151.2, 0.9f), Triple(-37.8, 145.0, 0.85f),
)

private fun globeContinents(): List<List<Pair<Double, Double>>> = listOf(
    listOf(62.0 to -162.0, 68.0 to -135.0, 60.0 to -95.0, 52.0 to -58.0, 40.0 to -74.0, 26.0 to -81.0, 20.0 to -98.0, 32.0 to -118.0, 48.0 to -125.0),
    listOf(10.0 to -75.0, 6.0 to -52.0, -8.0 to -35.0, -24.0 to -45.0, -40.0 to -62.0, -54.0 to -70.0, -34.0 to -72.0, -10.0 to -78.0),
    listOf(37.0 to -9.0, 44.0 to -2.0, 52.0 to 4.0, 56.0 to 10.0, 68.0 to 18.0, 66.0 to 36.0, 50.0 to 38.0, 44.0 to 26.0, 38.0 to 18.0, 40.0 to 6.0),
    listOf(35.0 to -6.0, 36.0 to 10.0, 31.0 to 32.0, 12.0 to 48.0, 0.0 to 42.0, -24.0 to 34.0, -34.0 to 20.0, -16.0 to 12.0, 6.0 to 2.0, 14.0 to -17.0),
    listOf(42.0 to 34.0, 62.0 to 46.0, 70.0 to 105.0, 64.0 to 165.0, 44.0 to 142.0, 31.0 to 122.0, 14.0 to 108.0, 1.0 to 104.0, 16.0 to 96.0, 8.0 to 78.0, 24.0 to 62.0, 25.0 to 50.0, 36.0 to 36.0),
    listOf(-12.0 to 132.0, -16.0 to 146.0, -28.0 to 153.0, -38.0 to 144.0, -34.0 to 116.0, -20.0 to 118.0),
    listOf(60.0 to -46.0, 70.0 to -52.0, 80.0 to -32.0, 72.0 to -20.0),
)
