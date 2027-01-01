package com.example.ui.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.TransportMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class MapProjection {
    GLOBE_3D,
    FLAT_2D,
}

enum class FlatMapStyle(val key: String, val label: String) {
    DARK_OPS("dark", "DARK OPS"),
    SATELLITE("sat", "SATELLITE"),
    BLUEPRINT("blueprint", "CHART"),
}

const val GLOBE_MIN_ZOOM = 0.60
const val GLOBE_MAX_ZOOM = 3.20
const val GLOBE_TO_FLAT_ZOOM = 1.95
const val GLOBE_OVERVIEW_ZOOM = 0.90
const val GLOBE_HQ_ZOOM = 2.4

const val FLAT_MIN_ZOOM = 0.90
const val FLAT_MAX_ZOOM = 96.0
const val FLAT_OVERVIEW_ZOOM = 1.10
const val FLAT_HQ_ZOOM = 16.0

/**
 * Unified camera controller shared seamlessly between the GPU 3D Globe and the 2D Flat World Map.
 * Preserves exact geographic center (lat/lon) when toggling projections, supports smooth animated
 * flyTo requests, deep zooming, smart overview/focus toggle, and map layer style cycling.
 */
@Stable
class MeridianMapController(
    initialLon: Double = 7.0,
    initialLat: Double = 49.0,
) {
    var centerLon by mutableDoubleStateOf(initialLon)
    var centerLat by mutableDoubleStateOf(initialLat)
    var globeZoom by mutableDoubleStateOf(GLOBE_OVERVIEW_ZOOM)
    var flatZoom by mutableDoubleStateOf(2.2)
    var projection by mutableStateOf(MapProjection.GLOBE_3D)
    var flatStyle by mutableStateOf(FlatMapStyle.DARK_OPS)

    var pendingFlyTo by mutableStateOf<MapFlyToTarget?>(null)
        private set
    private var flyToCounter = 0L

    val isZoomedIn: Boolean
        get() = if (projection == MapProjection.GLOBE_3D) {
            globeZoom > GLOBE_OVERVIEW_ZOOM + 0.35
        } else {
            flatZoom > FLAT_OVERVIEW_ZOOM + 0.55
        }

    fun flyTo(
        lon: Double,
        lat: Double,
        targetFlatZoom: Double? = null,
        targetGlobeZoom: Double? = null,
        switchToFlat: Boolean = false,
    ) {
        if (switchToFlat) {
            projection = MapProjection.FLAT_2D
        }
        flyToCounter++
        pendingFlyTo = MapFlyToTarget(
            id = flyToCounter,
            lon = wrapLon(lon),
            lat = lat.coerceIn(-78.0, 78.0),
            flatZoom = targetFlatZoom?.coerceIn(FLAT_MIN_ZOOM, FLAT_MAX_ZOOM),
            globeZoom = targetGlobeZoom?.coerceIn(GLOBE_MIN_ZOOM, GLOBE_MAX_ZOOM),
        )
    }

    fun consumeFlyTo(id: Long) {
        if (pendingFlyTo?.id == id) {
            pendingFlyTo = null
        }
    }

    fun toggleProjection() {
        projection = if (projection == MapProjection.GLOBE_3D) {
            MapProjection.FLAT_2D
        } else {
            MapProjection.GLOBE_3D
        }
    }

    fun cycleFlatStyle() {
        val all = FlatMapStyle.entries
        flatStyle = all[(flatStyle.ordinal + 1) % all.size]
    }

    fun zoomBy(factor: Double) {
        if (projection == MapProjection.GLOBE_3D) {
            val next = (globeZoom * factor).coerceIn(GLOBE_MIN_ZOOM, GLOBE_MAX_ZOOM)
            flyTo(lon = centerLon, lat = centerLat, targetGlobeZoom = next)
        } else {
            val next = (flatZoom * factor).coerceIn(FLAT_MIN_ZOOM, FLAT_MAX_ZOOM)
            flyTo(lon = centerLon, lat = centerLat, targetFlatZoom = next)
        }
    }

    /**
     * Smart Locate / Reset behavior:
     * - If zoomed in or panned away from HQ, smoothly zooms ALL THE WAY OUT to full overview.
     * - If already at full overview near HQ, smoothly zooms IN to focus on HQ.
     */
    fun resetOrToggleFocus(hubLon: Double = 7.0, hubLat: Double = 49.0) {
        val farFromHq = kotlin.math.abs(shortestLonDelta(centerLon, hubLon)) > 15.0 ||
            kotlin.math.abs(centerLat - hubLat) > 12.0
        if (isZoomedIn || farFromHq) {
            flyTo(
                lon = hubLon,
                lat = hubLat,
                targetFlatZoom = FLAT_OVERVIEW_ZOOM,
                targetGlobeZoom = GLOBE_OVERVIEW_ZOOM,
            )
        } else {
            flyTo(
                lon = hubLon,
                lat = hubLat,
                targetFlatZoom = FLAT_HQ_ZOOM,
                targetGlobeZoom = GLOBE_HQ_ZOOM,
            )
        }
    }

    fun resetView(hubLon: Double = 7.0, hubLat: Double = 49.0) {
        flyTo(
            lon = hubLon,
            lat = hubLat,
            targetFlatZoom = FLAT_OVERVIEW_ZOOM,
            targetGlobeZoom = GLOBE_OVERVIEW_ZOOM,
        )
    }
}

data class MapFlyToTarget(
    val id: Long,
    val lon: Double,
    val lat: Double,
    val flatZoom: Double?,
    val globeZoom: Double?,
)

/**
 * Thread-safe cached loader for the bundled NASA Blue Marble satellite Earth texture
 * (assets/earth_blue_marble.jpg).
 * - Globe uses a universal ES 2.0-safe 2048x1024 RGB_565 bitmap (~4 MB).
 * - Flat Map uses the full 4096x2048 RGB_565 bitmap (~16 MB) for sharp deep zooming,
 *   with automatic OOM fallback to 2048x1024.
 */
object EarthTextureCache {
    @Volatile
    private var cachedGlobeBitmap: Bitmap? = null

    @Volatile
    private var cachedFlatImageBitmap: ImageBitmap? = null

    suspend fun getBitmap(context: Context): Bitmap? {
        cachedGlobeBitmap?.takeIf { !it.isRecycled }?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedGlobeBitmap?.takeIf { !it.isRecycled }?.let { return@withContext it }
            val decoded = decodeSampled(context, sampleSize = 2)
            if (decoded != null) {
                cachedGlobeBitmap = decoded
            }
            decoded
        }
    }

    suspend fun getImageBitmap(context: Context): ImageBitmap? {
        cachedFlatImageBitmap?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedFlatImageBitmap?.let { return@withContext it }
            val full = try {
                decodeSampled(context, sampleSize = 1)
            } catch (_: OutOfMemoryError) {
                null
            }
            val chosen = full ?: getBitmap(context)
            val img = chosen?.asImageBitmap()
            if (img != null) {
                cachedFlatImageBitmap = img
            }
            img
        }
    }

    private fun decodeSampled(context: Context, sampleSize: Int): Bitmap? = runCatching {
        context.assets.open("earth_blue_marble.jpg").use { stream ->
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeStream(stream, null, opts)
        }
    }.getOrNull()
}

/**
 * Loads bundled real-world 110m country boundary polylines (lon/lat pairs)
 * so both the 3D globe and flat Trucks Manager map draw crisp international borders offline.
 */
object CountryBorderRepository {
    @Volatile
    private var cachedArcs: List<FloatArray>? = null

    fun getBorderArcsSync(): List<FloatArray> = cachedArcs ?: emptyList()

    suspend fun getBorderArcs(context: Context): List<FloatArray> {
        cachedArcs?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedArcs?.let { return@withContext it }
            val parsed = runCatching {
                val raw = context.assets.open("country_borders.json").bufferedReader().use { it.readText() }
                val outer = org.json.JSONArray(raw)
                buildList<FloatArray>(outer.length()) {
                    for (i in 0 until outer.length()) {
                        val arr = outer.getJSONArray(i)
                        val pts = FloatArray(arr.length())
                        for (j in 0 until arr.length()) {
                            pts[j] = arr.getDouble(j).toFloat()
                        }
                        add(pts)
                    }
                }
            }.getOrDefault(emptyList())
            if (parsed.isNotEmpty()) cachedArcs = parsed
            parsed
        }
    }

    /**
     * Bakes crisp international country boundary lines directly into the Earth equirectangular
     * texture bitmap so they are physically locked to the 3D globe surface with zero drift or lag.
     */
    fun bakeBordersOntoBitmap(base: Bitmap, arcs: List<FloatArray>): Bitmap {
        val copy = base.copy(Bitmap.Config.ARGB_8888, true) ?: return base
        val w = copy.width.toFloat()
        val h = copy.height.toFloat()
        val canvas = android.graphics.Canvas(copy)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            style = android.graphics.Paint.Style.STROKE
            color = android.graphics.Color.argb(145, 165, 218, 255)
            strokeWidth = (w / 1024f).coerceIn(1.1f, 2.2f)
            strokeCap = android.graphics.Paint.Cap.ROUND
            strokeJoin = android.graphics.Paint.Join.ROUND
        }
        val path = android.graphics.Path()
        for (arc in arcs) {
            var pen = false
            var prevX = 0f
            var i = 0
            while (i + 1 < arc.size) {
                val lon = arc[i].toDouble()
                val lat = arc[i + 1].toDouble()
                val x = (((lon + 180.0) / 360.0) * w).toFloat()
                val y = (((90.0 - lat) / 180.0) * h).toFloat()
                if (pen && kotlin.math.abs(x - prevX) > w * 0.45f) {
                    pen = false
                }
                prevX = x
                if (!pen) {
                    path.moveTo(x, y)
                    pen = true
                } else {
                    path.lineTo(x, y)
                }
                i += 2
            }
        }
        canvas.drawPath(path, paint)
        return copy
    }
}

/**
 * Lightweight screen-space bounding-box collision registry so city/hub labels
 * never overlap or overcrowd the globe or flat map at any zoom level.
 */
class LabelPlacer(private val paddingPx: Float = 8f) {
    private val placed = ArrayList<androidx.compose.ui.geometry.Rect>(48)

    fun tryPlace(left: Float, top: Float, width: Float, height: Float): Boolean {
        val candidate = androidx.compose.ui.geometry.Rect(
            left = left - paddingPx,
            top = top - paddingPx * 0.6f,
            right = left + width + paddingPx,
            bottom = top + height + paddingPx * 0.6f,
        )
        for (existing in placed) {
            if (candidate.overlaps(existing)) return false
        }
        placed.add(candidate)
        return true
    }
}

/** Wrap longitude strictly into [-180.0, 180.0). */
fun wrapLon(lon: Double): Double = ((lon + 540.0) % 360.0) - 180.0

/** Shortest angular longitude delta in [-180.0, 180.0]. */
fun shortestLonDelta(from: Double, to: Double): Double =
    ((to - from + 540.0) % 360.0) - 180.0

/** Compute current real-world UTC solar sub-point (sunLonDeg, sunLatDeg). */
fun computeUtcSunPosition(): Pair<Float, Float> {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    val utcHour = cal.get(Calendar.HOUR_OF_DAY) +
        cal.get(Calendar.MINUTE) / 60.0 +
        cal.get(Calendar.SECOND) / 3600.0
    val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
    val sunLon = (((12.0 - utcHour) * 15.0 + 540.0) % 360.0 - 180.0).toFloat()
    val sunLat = (23.44 * sin(2.0 * PI * (dayOfYear - 81) / 365.0)).toFloat()
    return sunLon to sunLat
}

/** Orthographic projection matching our OpenGL ES 2.0 globe shader to sub-pixel precision. */
data class OrthoPoint(val x: Float, val y: Float, val cosC: Float)

fun projectOrtho(
    latDeg: Double,
    lonDeg: Double,
    centerLatDeg: Double,
    centerLonDeg: Double,
    cx: Float,
    cy: Float,
    radius: Float,
    altitudeScale: Double = 1.0,
): OrthoPoint {
    val lat = latDeg * PI / 180.0
    val lon = lonDeg * PI / 180.0
    val cLat = centerLatDeg * PI / 180.0
    val cLon = centerLonDeg * PI / 180.0
    val dLon = lon - cLon
    val cosC = sin(cLat) * sin(lat) + cos(cLat) * cos(lat) * cos(dLon)
    val r = (radius * altitudeScale).toFloat()
    val x = (cos(lat) * sin(dLon)).toFloat()
    val y = (cos(cLat) * sin(lat) - sin(cLat) * cos(lat) * cos(dLon)).toFloat()
    return OrthoPoint(cx + x * r, cy - y * r, cosC.toFloat())
}

/** Spherical great-circle interpolation (slerp) returning (latDeg, lonDeg). */
fun greatCircleInterpolate(
    lat1Deg: Double,
    lon1Deg: Double,
    lat2Deg: Double,
    lon2Deg: Double,
    fraction: Double,
): Pair<Double, Double> {
    val lat1 = lat1Deg * PI / 180.0
    val lon1 = lon1Deg * PI / 180.0
    val lat2 = lat2Deg * PI / 180.0
    val lon2 = lon2Deg * PI / 180.0

    val x1 = cos(lat1) * cos(lon1)
    val y1 = cos(lat1) * sin(lon1)
    val z1 = sin(lat1)
    val x2 = cos(lat2) * cos(lon2)
    val y2 = cos(lat2) * sin(lon2)
    val z2 = sin(lat2)

    val dot = (x1 * x2 + y1 * y2 + z1 * z2).coerceIn(-1.0, 1.0)
    val omega = acos(dot)
    if (omega < 1e-5) {
        return (lat1Deg + (lat2Deg - lat1Deg) * fraction) to
            wrapLon(lon1Deg + shortestLonDelta(lon1Deg, lon2Deg) * fraction)
    }
    val sinOmega = sin(omega)
    val w1 = sin((1.0 - fraction) * omega) / sinOmega
    val w2 = sin(fraction * omega) / sinOmega

    val x = w1 * x1 + w2 * x2
    val y = w1 * y1 + w2 * y2
    val z = w1 * z1 + w2 * z2
    val rLat = asin(z.coerceIn(-1.0, 1.0)) * 180.0 / PI
    val rLon = atan2(y, x) * 180.0 / PI
    return rLat to rLon
}

/** Angular great-circle separation in radians (used to scale 3D arc height). */
fun greatCircleAngleRad(lat1Deg: Double, lon1Deg: Double, lat2Deg: Double, lon2Deg: Double): Double {
    val lat1 = lat1Deg * PI / 180.0
    val lat2 = lat2Deg * PI / 180.0
    val dLon = (lon2Deg - lon1Deg) * PI / 180.0
    val cosC = (sin(lat1) * sin(lat2) + cos(lat1) * cos(lat2) * cos(dLon)).coerceIn(-1.0, 1.0)
    return acos(cosC)
}

/** Screen-space forward bearing in degrees (0° = North / up, clockwise) between two screen offsets. */
fun screenBearingDeg(from: Offset, to: Offset): Float {
    val dx = to.x - from.x
    val dy = to.y - from.y
    if (dx * dx + dy * dy < 0.001f) return 0f
    return (atan2(dx.toDouble(), (-dy).toDouble()) * 180.0 / PI).toFloat()
}

/** Shared crisp directional marker drawing for Truck, Ship, and Plane across both Globe & Flat Map. */
fun DrawScope.drawVehicleMarker(
    center: Offset,
    bearingDeg: Float,
    mode: TransportMode,
    accent: Color,
    isSelected: Boolean,
    scale: Float = 1f,
) {
    val s = (if (isSelected) 1.25f else 1.0f) * scale

    // Outer halo beacon (omitted for ROAD so miniature 3D trucks sit cleanly on the highway)
    if (mode != TransportMode.ROAD) {
        drawCircle(
            color = accent.copy(alpha = if (isSelected) 0.34f else 0.22f),
            radius = (if (isSelected) 19f else 13f) * s,
            center = center,
        )
        if (isSelected) {
            drawCircle(
                color = accent,
                radius = 16f * s,
                center = center,
                style = Stroke(width = 1.8f * scale),
            )
        }
    }

    rotate(degrees = bearingDeg, pivot = center) {
        val path = when (mode) {
            TransportMode.AIR -> Path().apply {
                // Sleek swept-wing cargo jet silhouette pointing UP (0°)
                moveTo(center.x, center.y - 11f * s)
                lineTo(center.x + 2.2f * s, center.y - 3.5f * s)
                lineTo(center.x + 11.5f * s, center.y + 1.8f * s)
                lineTo(center.x + 11.5f * s, center.y + 3.8f * s)
                lineTo(center.x + 2.2f * s, center.y + 1.8f * s)
                lineTo(center.x + 1.8f * s, center.y + 7.5f * s)
                lineTo(center.x + 5.2f * s, center.y + 9.5f * s)
                lineTo(center.x + 5.2f * s, center.y + 11f * s)
                lineTo(center.x, center.y + 9.5f * s)
                lineTo(center.x - 5.2f * s, center.y + 11f * s)
                lineTo(center.x - 5.2f * s, center.y + 9.5f * s)
                lineTo(center.x - 1.8f * s, center.y + 7.5f * s)
                lineTo(center.x - 2.2f * s, center.y + 1.8f * s)
                lineTo(center.x - 11.5f * s, center.y + 3.8f * s)
                lineTo(center.x - 11.5f * s, center.y + 1.8f * s)
                lineTo(center.x - 2.2f * s, center.y - 3.5f * s)
                close()
            }
            TransportMode.SEA -> Path().apply {
                // Crisp container vessel hull silhouette pointing UP (0°)
                moveTo(center.x, center.y - 10.5f * s)
                lineTo(center.x + 4.4f * s, center.y - 3.5f * s)
                lineTo(center.x + 4.2f * s, center.y + 8.5f * s)
                lineTo(center.x + 2.5f * s, center.y + 10.2f * s)
                lineTo(center.x - 2.5f * s, center.y + 10.2f * s)
                lineTo(center.x - 4.2f * s, center.y + 8.5f * s)
                lineTo(center.x - 4.4f * s, center.y - 3.5f * s)
                close()
            }
            TransportMode.ROAD -> {
                // Crisp miniature 3D-shaded semi-truck (top-down isometric drop shadow, cargo trailer, fifth wheel, tractor cab, windshield, headlights & wheels)
                val tw = 3.8f * s
                val thRear = 9.5f * s
                val thFront = -9.5f * s

                // Soft 3D ground drop shadow offset slightly right/down
                drawRoundRect(
                    color = Color(0xAA000000),
                    topLeft = Offset(center.x - tw + 1.4f * s, center.y - 8.5f * s + 1.8f * s),
                    size = androidx.compose.ui.geometry.Size(tw * 2f, 18.8f * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.8f * s, 1.8f * s),
                )

                // Dark tires (trailer tandems + drive axles + steer axle)
                val wheelColor = Color(0xFF0A0E15)
                for (wy in listOf(-6.8f, -1.2f, 2.0f, 5.2f, 7.6f)) {
                    drawRect(wheelColor, Offset(center.x - tw - 0.9f * s, center.y + wy * s), androidx.compose.ui.geometry.Size(1.2f * s, 2.2f * s))
                    drawRect(wheelColor, Offset(center.x + tw - 0.3f * s, center.y + wy * s), androidx.compose.ui.geometry.Size(1.2f * s, 2.2f * s))
                }

                // Cargo Trailer body (3D bevel: dark side skirt + bright roof panel)
                drawRoundRect(
                    color = Color(0xFF9FB0C4),
                    topLeft = Offset(center.x - tw, center.y - 1.8f * s),
                    size = androidx.compose.ui.geometry.Size(tw * 2f, thRear + 1.8f * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.2f * s, 1.2f * s),
                )
                drawRoundRect(
                    color = Color(0xFFF1F5F9),
                    topLeft = Offset(center.x - tw + 0.9f * s, center.y - 1.2f * s),
                    size = androidx.compose.ui.geometry.Size(tw * 2f - 1.8f * s, thRear + 0.4f * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(0.8f * s, 0.8f * s),
                )
                // Subtle roof ribs for 3D realism
                drawLine(Color(0xFFD1DAE5), Offset(center.x - tw + 1.2f * s, center.y + 2.2f * s), Offset(center.x + tw - 1.2f * s, center.y + 2.2f * s), strokeWidth = 0.7f * s)
                drawLine(Color(0xFFD1DAE5), Offset(center.x - tw + 1.2f * s, center.y + 5.6f * s), Offset(center.x + tw - 1.2f * s, center.y + 5.6f * s), strokeWidth = 0.7f * s)

                // Dark fifth-wheel chassis gap between cab and trailer
                drawRect(
                    color = Color(0xFF151C26),
                    topLeft = Offset(center.x - tw * 0.72f, center.y - 3.6f * s),
                    size = androidx.compose.ui.geometry.Size(tw * 1.44f, 2.0f * s),
                )

                // Tractor Cab (painted with unit/mode accent + 3D roof highlight)
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(center.x - tw + 0.2f * s, center.y + thFront),
                    size = androidx.compose.ui.geometry.Size(tw * 2f - 0.4f * s, 6.4f * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.9f * s, 1.9f * s),
                )
                // Cab windshield
                drawRoundRect(
                    color = Color(0xFF0E2238),
                    topLeft = Offset(center.x - tw + 1.0f * s, center.y - 7.6f * s),
                    size = androidx.compose.ui.geometry.Size(tw * 2f - 2.0f * s, 1.8f * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(0.6f * s, 0.6f * s),
                )
                // Cab roof highlight
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(center.x - tw + 1.2f * s, center.y - 5.4f * s),
                    size = androidx.compose.ui.geometry.Size(tw * 2f - 2.4f * s, 1.9f * s),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(0.5f * s, 0.5f * s),
                )
                // Twin warm LED headlights projecting forward
                drawCircle(Color(0xFFFFF7C2), radius = 0.95f * s, center = Offset(center.x - 2.1f * s, center.y + thFront + 0.6f * s))
                drawCircle(Color(0xFFFFF7C2), radius = 0.95f * s, center = Offset(center.x + 2.1f * s, center.y + thFront + 0.6f * s))
                return
            }
        }
        drawPath(path = path, color = Color(0xFF040A14), style = Stroke(width = 3.2f * s))
        drawPath(path = path, color = accent)
        drawCircle(color = Color.White, radius = 1.6f * s, center = center)
    }
}

/** Generate deterministic cosmic star positions normalized to [0..1]. */
data class StarDot(val x: Float, val y: Float, val radius: Float, val alpha: Float)

fun generateStarField(count: Int = 135): List<StarDot> {
    val stars = ArrayList<StarDot>(count)
    var seed = 42197L
    fun next(): Float {
        seed = (seed * 6364136223846793005L + 1442695040888963407L) and 0x7FFFFFFFFFFFFFFFL
        return ((seed ushr 33).toFloat() / 2147483647f)
    }
    repeat(count) {
        stars.add(
            StarDot(
                x = next(),
                y = next(),
                radius = 0.7f + next() * 1.6f,
                alpha = 0.25f + next() * 0.65f,
            ),
        )
    }
    return stars
}

/** Helper converting Cartesian unit vector back to safe radius check. */
@Suppress("unused")
internal fun clampUnit(v: Float): Float = sqrt(v.coerceAtLeast(0f))
