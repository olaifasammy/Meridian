package com.example.game

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class RouteGeoPoint(val lat: Double, val lon: Double)

/**
 * Polyline route between two hubs with precomputed cumulative kilometer distances so
 * moving vehicles travel at uniform real-world speed and rotate accurately along every curve.
 */
class ResolvedRoute(
    val originCode: String,
    val destCode: String,
    val mode: TransportMode,
    val points: List<RouteGeoPoint>,
    val distanceKm: Double,
    val isRealRoad: Boolean,
    val cumulativeKm: DoubleArray = buildCumulativeKm(points),
) {
    private val totalPolyKm: Double = cumulativeKm.lastOrNull()?.coerceAtLeast(0.001) ?: 1.0

    /** Sample exact lat/lon along the polyline by normalized progress [0.0..1.0]. */
    fun sampleAt(progress: Double): RouteGeoPoint {
        if (points.isEmpty()) return RouteGeoPoint(0.0, 0.0)
        if (points.size == 1) return points[0]
        val clamped = progress.coerceIn(0.0, 1.0)
        if (clamped <= 0.0) return points.first()
        if (clamped >= 1.0) return points.last()

        val target = clamped * totalPolyKm
        var lo = 0
        var hi = cumulativeKm.size - 1
        while (lo + 1 < hi) {
            val mid = (lo + hi) ushr 1
            if (cumulativeKm[mid] <= target) lo = mid else hi = mid
        }
        val d0 = cumulativeKm[lo]
        val d1 = cumulativeKm[hi]
        val span = (d1 - d0).coerceAtLeast(1e-6)
        val frac = ((target - d0) / span).coerceIn(0.0, 1.0)
        val a = points[lo]
        val b = points[hi]
        val dLon = shortestLonDeltaDeg(a.lon, b.lon)
        return RouteGeoPoint(
            lat = a.lat + (b.lat - a.lat) * frac,
            lon = wrapLonDeg(a.lon + dLon * frac),
        )
    }

    /** Sample true compass bearing (0° = North, clockwise) along the polyline at [progress]. */
    fun sampleBearingDeg(progress: Double): Double {
        val p0 = sampleAt((progress - 0.008).coerceIn(0.0, 0.992))
        val p1 = sampleAt((progress + 0.015).coerceIn(0.008, 1.0))
        val lat1 = p0.lat * PI / 180.0
        val lat2 = p1.lat * PI / 180.0
        val dLon = shortestLonDeltaDeg(p0.lon, p1.lon) * PI / 180.0
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        if (x * x + y * y < 1e-12) return 0.0
        return (atan2(y, x) * 180.0 / PI + 360.0) % 360.0
    }

    fun reversedFor(newOrigin: String, newDest: String): ResolvedRoute {
        val revPoints = points.asReversed()
        return ResolvedRoute(
            originCode = newOrigin,
            destCode = newDest,
            mode = mode,
            points = revPoints,
            distanceKm = distanceKm,
            isRealRoad = isRealRoad,
        )
    }
}

/**
 * Real-world road routing engine backed by the public OSRM driving API with persistent on-disk
 * caching, rate limiting, curve simplification, and smooth curved fallbacks when offline.
 *
 * - For ROAD corridors: fetches real highway/motorway curves (Autobahn, A1, M1, I-95, coastal
 *   and mountain highways) and exact real-world driving distance in kilometers.
 * - For SEA/AIR corridors: generates smooth great-circle / maritime curved paths.
 * - All fetched routes are cached symmetrically in filesDir/route_cache/ so they load instantly
 *   offline on every subsequent launch.
 */
object RealRouteRepository {
    private const val OSRM_BASE = "https://router.project-osrm.org/route/v1/driving"
    private const val MAX_SIMPLIFIED_POINTS = 220

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val fetchLimiter = Semaphore(permits = 2)

    // Keyed symmetrically: "ROAD_A_B" where A <= B
    private val diskMemoryCache = ConcurrentHashMap<String, ResolvedRoute>()
    // Keyed directionally for fast lookup: "ROAD:ORG->DST"
    private val directionalCache = ConcurrentHashMap<String, ResolvedRoute>()
    private val inFlight = ConcurrentHashMap<String, Boolean>()
    private val failedRecently = ConcurrentHashMap<String, Long>()

    private val _version = MutableStateFlow(0)
    val version: StateFlow<Int> = _version.asStateFlow()

    @Volatile private var cacheDir: File? = null
    @Volatile private var onRouteDistanceResolved: ((String, String, Double) -> Unit)? = null

    fun init(context: Context) {
        if (cacheDir != null) return
        val dir = File(context.applicationContext.filesDir, "route_cache")
        if (!dir.exists()) {
            runCatching { dir.mkdirs() }
        }
        cacheDir = dir
    }

    fun setOnRouteDistanceResolved(listener: ((originCode: String, destCode: String, realKm: Double) -> Unit)?) {
        onRouteDistanceResolved = listener
    }

    /** Fast non-blocking lookup of real cached road distance (km), or null if not cached yet. */
    fun peekDistanceKm(originCode: String, destCode: String): Double? {
        val symKey = symmetricKey(originCode, destCode)
        return diskMemoryCache[symKey]?.takeIf { it.isRealRoad }?.distanceKm
    }

    /**
     * Immediately returns the best available route polyline (real cached OSRM road if ready,
     * otherwise a smooth curved fallback). For ROAD routes not yet cached, silently queues a
     * background fetch and bumps [version] once real road geometry & distance arrive.
     */
    fun getRoute(origin: Hub, dest: Hub, mode: TransportMode): ResolvedRoute {
        val dirKey = "${mode.name}:${origin.code}->${dest.code}"
        directionalCache[dirKey]?.let { return it }

        if (mode == TransportMode.ROAD) {
            val symKey = symmetricKey(origin.code, dest.code)
            diskMemoryCache[symKey]?.let { cached ->
                val oriented = if (cached.originCode == origin.code) cached else cached.reversedFor(origin.code, dest.code)
                directionalCache[dirKey] = oriented
                return oriented
            }
            // Queue disk load + OSRM fetch asynchronously
            scheduleRoadFetch(origin, dest, symKey)
        }

        val fallback = buildFallbackRoute(origin, dest, mode)
        directionalCache[dirKey] = fallback
        return fallback
    }

    /** Convenience sampler matching the old straight-line callers, now following real road curves. */
    fun samplePosition(origin: Hub, dest: Hub, mode: TransportMode, progress: Double): RouteGeoPoint =
        getRoute(origin, dest, mode).sampleAt(progress)

    private fun scheduleRoadFetch(origin: Hub, dest: Hub, symKey: String) {
        if (origin.code == dest.code) return
        val lastFail = failedRecently[symKey]
        if (lastFail != null && System.currentTimeMillis() - lastFail < 90_000L) return
        if (inFlight.putIfAbsent(symKey, true) != null) return

        // Always fetch in canonical alphabetical order so A->B and B->A share 1 cache entry
        val (first, second) = if (origin.code <= dest.code) origin to dest else dest to origin

        scope.launch {
            try {
                // 1. Check persistent disk cache first (instant offline!)
                val fromDisk = loadFromDisk(symKey)
                if (fromDisk != null) {
                    storeResolvedRoute(symKey, fromDisk)
                    return@launch
                }

                // 2. Fetch real driving route & distance from OSRM politely
                fetchLimiter.withPermit {
                    delay(110L)
                    val fetched = fetchFromOsrm(first, second)
                    if (fetched != null) {
                        saveToDisk(symKey, fetched)
                        storeResolvedRoute(symKey, fetched)
                    } else {
                        failedRecently[symKey] = System.currentTimeMillis()
                    }
                }
            } finally {
                inFlight.remove(symKey)
            }
        }
    }

    private fun storeResolvedRoute(symKey: String, route: ResolvedRoute) {
        diskMemoryCache[symKey] = route
        // Replace any cached fallback entries for both directions
        val fwdKey = "ROAD:${route.originCode}->${route.destCode}"
        val revKey = "ROAD:${route.destCode}->${route.originCode}"
        directionalCache[fwdKey] = route
        directionalCache[revKey] = route.reversedFor(route.destCode, route.originCode)
        _version.value = _version.value + 1

        if (route.isRealRoad) {
            onRouteDistanceResolved?.invoke(route.originCode, route.destCode, route.distanceKm)
        }
    }

    private fun fetchFromOsrm(origin: Hub, dest: Hub): ResolvedRoute? {
        val urlStr = String.format(
            Locale.US,
            "%s/%.5f,%.5f;%.5f,%.5f?overview=full&geometries=geojson",
            OSRM_BASE,
            origin.lon,
            origin.lat,
            dest.lon,
            dest.lat,
        )
        return runCatching {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7_500
                readTimeout = 8_500
                setRequestProperty("User-Agent", "MeridianLogisticsSim/1.0")
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (conn.responseCode != HttpURLConnection.HTTP_OK) return@runCatching null
                val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = JSONObject(body)
                if (root.optString("code") != "Ok") return@runCatching null
                val routes = root.optJSONArray("routes") ?: return@runCatching null
                if (routes.length() == 0) return@runCatching null
                val r0 = routes.getJSONObject(0)
                val distKm = (r0.optDouble("distance", 0.0) / 1000.0)
                if (distKm <= 1.0) return@runCatching null

                val geom = r0.optJSONObject("geometry") ?: return@runCatching null
                val coords = geom.optJSONArray("coordinates") ?: return@runCatching null
                if (coords.length() < 2) return@runCatching null

                val rawPts = ArrayList<RouteGeoPoint>(coords.length())
                for (i in 0 until coords.length()) {
                    val pair = coords.getJSONArray(i)
                    val lon = pair.getDouble(0)
                    val lat = pair.getDouble(1)
                    rawPts.add(RouteGeoPoint(lat = lat, lon = lon))
                }
                val cleanPts = simplifyToMaxPoints(rawPts, MAX_SIMPLIFIED_POINTS)
                ResolvedRoute(
                    originCode = origin.code,
                    destCode = dest.code,
                    mode = TransportMode.ROAD,
                    points = cleanPts,
                    distanceKm = distKm.roundToInt().toDouble().coerceAtLeast(15.0),
                    isRealRoad = true,
                )
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun saveToDisk(symKey: String, route: ResolvedRoute) {
        val dir = cacheDir ?: return
        runCatching {
            val file = File(dir, "$symKey.json")
            val arr = JSONArray()
            for (pt in route.points) {
                arr.put(JSONArray().put(pt.lat).put(pt.lon))
            }
            val obj = JSONObject().apply {
                put("o", route.originCode)
                put("d", route.destCode)
                put("km", route.distanceKm)
                put("real", route.isRealRoad)
                put("pts", arr)
            }
            file.writeText(obj.toString(), Charsets.UTF_8)
        }
    }

    private fun loadFromDisk(symKey: String): ResolvedRoute? {
        val dir = cacheDir ?: return null
        val file = File(dir, "$symKey.json")
        if (!file.exists()) return null
        return runCatching {
            val obj = JSONObject(file.readText(Charsets.UTF_8))
            val oCode = obj.getString("o")
            val dCode = obj.getString("d")
            val km = obj.getDouble("km")
            val real = obj.optBoolean("real", true)
            val arr = obj.getJSONArray("pts")
            if (arr.length() < 2) return@runCatching null
            val pts = ArrayList<RouteGeoPoint>(arr.length())
            for (i in 0 until arr.length()) {
                val p = arr.getJSONArray(i)
                pts.add(RouteGeoPoint(p.getDouble(0), p.getDouble(1)))
            }
            ResolvedRoute(
                originCode = oCode,
                destCode = dCode,
                mode = TransportMode.ROAD,
                points = pts,
                distanceKm = km,
                isRealRoad = real,
            )
        }.getOrNull()
    }

    /**
     * Smooth realistic curved fallback route used immediately before OSRM finishes or when
     * offline / crossing open water. Produces natural highway/shipping curves instead of straight lines.
     */
    private fun buildFallbackRoute(origin: Hub, dest: Hub, mode: TransportMode): ResolvedRoute {
        val rawDist = haversineKm(origin.lat, origin.lon, dest.lat, dest.lon)
        val steps = 40
        val pts = ArrayList<RouteGeoPoint>(steps + 1)

        if (mode == TransportMode.AIR) {
            for (i in 0..steps) {
                val f = i.toDouble() / steps
                pts.add(slerpPoint(origin.lat, origin.lon, dest.lat, dest.lon, f))
            }
            return ResolvedRoute(origin.code, dest.code, mode, pts, rawDist.coerceAtLeast(120.0), isRealRoad = false)
        }

        // Deterministic lateral curve seed per corridor so routes curve naturally & consistently
        val seed = ((origin.code + dest.code).hashCode() and 0x7FFFFFFF)
        val side = if (seed % 2 == 0) 1.0 else -1.0
        val dLat = dest.lat - origin.lat
        val dLon = shortestLonDeltaDeg(origin.lon, dest.lon)
        val chordLen = hypot(dLat, dLon).coerceAtLeast(0.01)
        val nx = -dLon / chordLen
        val ny = dLat / chordLen

        val amp = when (mode) {
            TransportMode.SEA -> (chordLen * 0.14).coerceIn(0.6, 8.5) * side
            TransportMode.ROAD -> (chordLen * 0.11).coerceIn(0.18, 2.8) * side
            TransportMode.AIR -> 0.0
        }
        val wiggle = if (mode == TransportMode.ROAD) (chordLen * 0.035).coerceIn(0.05, 0.85) else 0.0

        for (i in 0..steps) {
            val f = i.toDouble() / steps
            val base = slerpPoint(origin.lat, origin.lon, dest.lat, dest.lon, f)
            // Taper to exact 0 at origin & destination hubs
            val envelope = sin(f * PI)
            val bend = amp * envelope + wiggle * sin(f * PI * 3.0) * envelope
            pts.add(
                RouteGeoPoint(
                    lat = (base.lat + ny * bend * 0.72).coerceIn(-82.0, 82.0),
                    lon = wrapLonDeg(base.lon + nx * bend),
                ),
            )
        }

        val mult = if (mode == TransportMode.ROAD) 1.24 else 1.22
        return ResolvedRoute(
            originCode = origin.code,
            destCode = dest.code,
            mode = mode,
            points = pts,
            distanceKm = (rawDist * mult).roundToInt().toDouble().coerceAtLeast(110.0),
            isRealRoad = false,
        )
    }

    /** Preserve road shape while capping vertex count to keep map rendering at locked 60 FPS. */
    private fun simplifyToMaxPoints(points: List<RouteGeoPoint>, maxPoints: Int): List<RouteGeoPoint> {
        if (points.size <= maxPoints) return points
        // Adaptive Ramer-Douglas-Peucker simplification
        var tol = 0.0025
        var simplified = douglasPeucker(points, tol)
        var guard = 0
        while (simplified.size > maxPoints && guard < 12) {
            tol *= 1.65
            simplified = douglasPeucker(points, tol)
            guard++
        }
        if (simplified.size <= maxPoints) return simplified
        // Safety uniform stride keeping first and last exact
        val result = ArrayList<RouteGeoPoint>(maxPoints)
        val lastIdx = simplified.size - 1
        for (i in 0 until maxPoints) {
            val idx = ((i.toDouble() / (maxPoints - 1)) * lastIdx).roundToInt().coerceIn(0, lastIdx)
            result.add(simplified[idx])
        }
        return result
    }

    private fun douglasPeucker(points: List<RouteGeoPoint>, epsilonDeg: Double): List<RouteGeoPoint> {
        if (points.size < 3) return points
        val keep = BooleanArray(points.size)
        keep[0] = true
        keep[points.size - 1] = true
        val stack = ArrayDeque<Pair<Int, Int>>()
        stack.addLast(0 to points.size - 1)
        while (stack.isNotEmpty()) {
            val (start, end) = stack.removeLast()
            var maxDist = -1.0
            var index = start
            val a = points[start]
            val b = points[end]
            for (i in (start + 1) until end) {
                val d = perpDistanceDeg(points[i], a, b)
                if (d > maxDist) {
                    maxDist = d
                    index = i
                }
            }
            if (maxDist > epsilonDeg && index != start) {
                keep[index] = true
                stack.addLast(start to index)
                stack.addLast(index to end)
            }
        }
        val out = ArrayList<RouteGeoPoint>()
        for (i in points.indices) {
            if (keep[i]) out.add(points[i])
        }
        return out
    }

    private fun perpDistanceDeg(p: RouteGeoPoint, a: RouteGeoPoint, b: RouteGeoPoint): Double {
        val dx = shortestLonDeltaDeg(a.lon, b.lon)
        val dy = b.lat - a.lat
        val px = shortestLonDeltaDeg(a.lon, p.lon)
        val py = p.lat - a.lat
        val lenSq = dx * dx + dy * dy
        if (lenSq < 1e-12) return hypot(px, py)
        val t = ((px * dx + py * dy) / lenSq).coerceIn(0.0, 1.0)
        return hypot(px - t * dx, py - t * dy)
    }

    private fun symmetricKey(a: String, b: String): String =
        if (a <= b) "ROAD_${a}_${b}" else "ROAD_${b}_${a}"

    private fun slerpPoint(lat1Deg: Double, lon1Deg: Double, lat2Deg: Double, lon2Deg: Double, f: Double): RouteGeoPoint {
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
            return RouteGeoPoint(
                lat = lat1Deg + (lat2Deg - lat1Deg) * f,
                lon = wrapLonDeg(lon1Deg + shortestLonDeltaDeg(lon1Deg, lon2Deg) * f),
            )
        }
        val sinO = sin(omega)
        val w1 = sin((1.0 - f) * omega) / sinO
        val w2 = sin(f * omega) / sinO
        val x = w1 * x1 + w2 * x2
        val y = w1 * y1 + w2 * y2
        val z = w1 * z1 + w2 * z2
        return RouteGeoPoint(
            lat = asin(z.coerceIn(-1.0, 1.0)) * 180.0 / PI,
            lon = atan2(y, x) * 180.0 / PI,
        )
    }
}

private fun buildCumulativeKm(points: List<RouteGeoPoint>): DoubleArray {
    val out = DoubleArray(points.size)
    var acc = 0.0
    for (i in 1 until points.size) {
        acc += haversineKm(points[i - 1].lat, points[i - 1].lon, points[i].lat, points[i].lon)
        out[i] = acc
    }
    return out
}

private fun haversineKm(lat1Deg: Double, lon1Deg: Double, lat2Deg: Double, lon2Deg: Double): Double {
    val r = 6371.0
    val dLat = (lat2Deg - lat1Deg) * PI / 180.0
    val dLon = shortestLonDeltaDeg(lon1Deg, lon2Deg) * PI / 180.0
    val lat1 = lat1Deg * PI / 180.0
    val lat2 = lat2Deg * PI / 180.0
    val h = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
    return 2 * r * atan2(sqrt(h), sqrt((1.0 - h).coerceAtLeast(0.0)))
}

private fun wrapLonDeg(lon: Double): Double = ((lon + 540.0) % 360.0) - 180.0
private fun shortestLonDeltaDeg(from: Double, to: Double): Double = ((to - from + 540.0) % 360.0) - 180.0
