package com.example.game

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

enum class WeatherCondition(
    val label: String,
    val speedFactor: Double,
    val wearFactor: Double,
    val isHazardous: Boolean,
) {
    CLEAR("CLEAR", 1.00, 1.00, false),
    PARTLY_CLOUDY("PARTLY CLOUDY", 0.99, 1.00, false),
    OVERCAST("OVERCAST", 0.97, 1.02, false),
    FOG("DENSE FOG", 0.78, 1.08, true),
    RAIN("RAIN", 0.86, 1.12, false),
    HEAVY_RAIN("HEAVY RAIN", 0.72, 1.24, true),
    THUNDERSTORM("THUNDERSTORM", 0.62, 1.38, true),
    SNOW("SNOW", 0.68, 1.30, true),
    HIGH_WIND("HIGH WIND", 0.82, 1.18, true),
    HEATWAVE("HEATWAVE", 0.94, 1.16, false),
}

data class LocationWeather(
    val condition: WeatherCondition,
    val temperatureC: Int,
    val windKmh: Int,
    val visibilityKm: Double,
    val precipitationMmH: Double,
) {
    val speedFactor: Double get() = condition.speedFactor
    val wearFactor: Double get() = condition.wearFactor
    val summary: String get() = "${condition.label} • ${temperatureC}°C • ${windKmh} km/h"
}

/**
 * Deterministic dynamic regional weather engine driven by latitude, season (day of year),
 * time of day, moving global weather fronts ([WeatherStorm]), and smooth synoptic waves.
 */
object DynamicWeatherSystem {

    /**
     * Advances active global storm fronts across the world map and keeps them wrapping realistically.
     */
    fun advanceStorms(
        current: List<WeatherStorm>,
        dtHours: Double,
        day: Int,
    ): List<WeatherStorm> {
        val base = if (current.isEmpty()) initialStormFronts() else current
        return base.mapIndexed { idx, s ->
            var nx = s.mapX + (s.velocityX * dtHours * 0.45).toFloat()
            if (nx > 1.08f) nx = -0.08f
            if (nx < -0.08f) nx = 1.08f
            val bob = (sin((day * 0.35) + idx * 1.9) * 0.004 * dtHours).toFloat()
            val ny = (s.mapY + bob).coerceIn(0.14f, 0.84f)
            val pulseSev = (s.severity + sin(day * 0.5 + idx) * 0.03).coerceIn(0.22, 0.68)
            s.copy(mapX = nx, mapY = ny, severity = pulseSev)
        }
    }

    fun initialStormFronts(): List<WeatherStorm> = listOf(
        WeatherStorm(
            id = "front_atl",
            name = "North Atlantic Low",
            mapX = 0.42f,
            mapY = 0.30f,
            radius = 0.095f,
            velocityX = 0.006f,
            severity = 0.45,
        ),
        WeatherStorm(
            id = "front_med",
            name = "Mediterranean Squall",
            mapX = 0.53f,
            mapY = 0.39f,
            radius = 0.068f,
            velocityX = 0.005f,
            severity = 0.34,
        ),
        WeatherStorm(
            id = "front_mon",
            name = "Monsoon Cell",
            mapX = 0.72f,
            mapY = 0.54f,
            radius = 0.082f,
            velocityX = -0.004f,
            severity = 0.48,
        ),
        WeatherStorm(
            id = "front_pac",
            name = "Pacific Storm Track",
            mapX = 0.16f,
            mapY = 0.34f,
            radius = 0.090f,
            velocityX = 0.007f,
            severity = 0.42,
        ),
    )

    /**
     * Checks whether a normalized map coordinate is inside an active storm front.
     */
    fun stormAt(mapX: Float, mapY: Float, storms: List<WeatherStorm>): WeatherStorm? =
        storms.firstOrNull { s ->
            val dx = abs(mapX - s.mapX)
            val wrappedDx = minOf(dx, 1f - dx)
            val dy = mapY - s.mapY
            hypot(wrappedDx.toDouble(), dy.toDouble()) <= s.radius
        }

    /**
     * Evaluates realistic live weather at any lat/lon (hub or moving vehicle position).
     */
    fun weatherAt(
        lat: Double,
        lon: Double,
        mapX: Float,
        mapY: Float,
        day: Int,
        hourFloat: Double,
        storms: List<WeatherStorm>,
    ): LocationWeather {
        val activeStorm = stormAt(mapX, mapY, storms)
        val absLat = abs(lat)
        val seasonalPhase = (day % 365) / 365.0 * 2.0 * PI
        // Northern hemisphere warmer around day 190, southern around day 10
        val hemiSeason = if (lat >= 0) sin(seasonalPhase - PI * 0.55) else -sin(seasonalPhase - PI * 0.55)
        val diurnal = sin(((hourFloat - 9.0) / 24.0) * 2.0 * PI) * 4.5

        // Base climate temperature curve by latitude
        val baseTemp = (31.0 - absLat * 0.52) + hemiSeason * (absLat * 0.22).coerceIn(2.0, 14.0) + diurnal
        // Smooth synoptic pressure wave varying by location and time
        val synoptic = sin(lon * 0.09 + day * 0.42 + hourFloat * 0.08) * 0.55 +
            cos(lat * 0.11 - day * 0.28 + hourFloat * 0.05) * 0.45

        val isTropical = absLat < 22.0
        val isAridBand = absLat in 18.0..32.0 && lon in -18.0..60.0
        val isCold = baseTemp <= 1.5

        val condition = when {
            activeStorm != null && isCold -> WeatherCondition.SNOW
            activeStorm != null && activeStorm.severity > 0.42 -> WeatherCondition.THUNDERSTORM
            activeStorm != null -> WeatherCondition.HEAVY_RAIN
            baseTemp >= 35.0 && isAridBand -> WeatherCondition.HEATWAVE
            synoptic < -0.62 && isCold -> WeatherCondition.SNOW
            synoptic < -0.58 && !isAridBand -> WeatherCondition.RAIN
            synoptic < -0.45 && (hourFloat < 7.5 || hourFloat > 21.0) && !isTropical -> WeatherCondition.FOG
            synoptic > 0.68 -> WeatherCondition.HIGH_WIND
            synoptic < -0.22 -> WeatherCondition.OVERCAST
            synoptic < 0.25 -> WeatherCondition.PARTLY_CLOUDY
            else -> WeatherCondition.CLEAR
        }

        val windBase = 8.0 + abs(synoptic) * 22.0 + if (activeStorm != null) activeStorm.severity * 68.0 else 0.0
        val visibility = when (condition) {
            WeatherCondition.FOG -> 0.8
            WeatherCondition.THUNDERSTORM -> 2.4
            WeatherCondition.SNOW -> 3.0
            WeatherCondition.HEAVY_RAIN -> 4.2
            WeatherCondition.RAIN -> 7.5
            WeatherCondition.HIGH_WIND -> 8.8
            else -> 16.0
        }
        val precip = when (condition) {
            WeatherCondition.THUNDERSTORM -> 18.5
            WeatherCondition.HEAVY_RAIN -> 10.2
            WeatherCondition.RAIN -> 3.4
            WeatherCondition.SNOW -> 2.8
            else -> 0.0
        }

        return LocationWeather(
            condition = condition,
            temperatureC = baseTemp.toInt().coerceIn(-28, 49),
            windKmh = windBase.toInt().coerceIn(4, 115),
            visibilityKm = visibility,
            precipitationMmH = precip,
        )
    }

    fun weatherForHub(
        hub: Hub,
        day: Int,
        hourFloat: Double,
        storms: List<WeatherStorm>,
    ): LocationWeather = weatherAt(hub.lat, hub.lon, hub.mapX, hub.mapY, day, hourFloat, storms)

    fun weatherForUnit(
        unit: FleetUnit,
        day: Int,
        hourFloat: Double,
        storms: List<WeatherStorm>,
    ): LocationWeather {
        val asg = unit.assignment
        if (asg != null) {
            val o = WorldCatalog.hubsByCode[asg.originCode]
            val d = WorldCatalog.hubsByCode[asg.destCode]
            if (o != null && d != null) {
                val p = asg.progress.toDouble().coerceIn(0.0, 1.0)
                val lat = o.lat + (d.lat - o.lat) * p
                val lon = o.lon + (d.lon - o.lon) * p
                val mx = (o.mapX + (d.mapX - o.mapX) * p).toFloat()
                val my = (o.mapY + (d.mapY - o.mapY) * p).toFloat()
                return weatherAt(lat, lon, mx, my, day, hourFloat, storms)
            }
        }
        val hub = WorldCatalog.hubsByCode[unit.currentHubCode] ?: WorldCatalog.hubs.first()
        return weatherForHub(hub, day, hourFloat, storms)
    }
}
