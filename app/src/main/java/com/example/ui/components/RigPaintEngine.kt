package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.example.media.RigSpriteLibrary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Photorealistic automotive cab paint engine with per-brand sheetmetal isolation and LRU caching.
 * Repaints only the cab's metallic bodywork while preserving glass windows, mirrors, chrome grilles,
 * headlights, wheel arches, tires, fuel tanks, and chassis steel 100% untouched.
 */
object RigPaintEngine {

    private val bitmapCache = LruCache<String, ImageBitmap>(28)

    fun getCached(rigKey: String, drawableRes: Int, liveryIndex: Int): ImageBitmap? {
        val preset = VEHICLE_LIVERY_DETAILS.getOrElse(liveryIndex) { VEHICLE_LIVERY_DETAILS.first() }
        if (preset.isFactoryOem) return null
        return bitmapCache.get("${rigKey.lowercase()}_${drawableRes}_$liveryIndex")
    }

    suspend fun getOrCreatePaintedBitmap(
        context: Context,
        rigKey: String,
        @DrawableRes drawableRes: Int,
        liveryIndex: Int,
    ): ImageBitmap? {
        val preset = VEHICLE_LIVERY_DETAILS.getOrElse(liveryIndex) { VEHICLE_LIVERY_DETAILS.first() }
        if (preset.isFactoryOem) return null

        val keyName = rigKey.lowercase()
        val key = "${keyName}_${drawableRes}_$liveryIndex"
        bitmapCache.get(key)?.let { return it }

        return withContext(Dispatchers.Default) {
            bitmapCache.get(key)?.let { return@withContext it }

            val opts = BitmapFactory.Options().apply { inMutable = true }
            val bmp = BitmapFactory.decodeResource(context.resources, drawableRes, opts)
                ?: return@withContext null

            val w = bmp.width
            val h = bmp.height
            val pixels = IntArray(w * h)
            bmp.getPixels(pixels, 0, w, 0, 0, w, h)

            val head = RigSpriteLibrary.resolveHeadByKey(keyName)
            val frontX = head.chassisAnchors.frontWheelX
            val wheelCY = head.chassisAnchors.wheelCenterY
            val archR = head.chassisAnchors.wheelRadiusRatio * 1.17f
            val ar = head.aspectRatio

            val targetArgb = preset.paintColor.toArgb()
            val tr = ((targetArgb shr 16) and 0xFF).toFloat()
            val tg = ((targetArgb shr 8) and 0xFF).toFloat()
            val tb = (targetArgb and 0xFF).toFloat()
            val targetLum = (0.299f * tr + 0.587f * tg + 0.114f * tb) / 255f

            val brandMidLum = when (keyName) {
                "volvo" -> 0.34f
                "mercedes" -> 0.56f
                "scania" -> 0.105f
                "man" -> 0.31f
                "us_cascadia" -> 0.64f
                "us_122sd" -> 0.38f
                "us_t680" -> 0.30f
                "us_w990" -> 0.16f
                "us_579" -> 0.52f
                "us_389" -> 0.16f
                "us_anthem" -> 0.29f
                "us_pinnacle" -> 0.18f
                "us_57x" -> 0.46f
                "us_49x" -> 0.39f
                "asia_fuso" -> 0.24f
                "asia_hino" -> 0.18f
                "asia_isuzu" -> 0.28f
                "asia_ud" -> 0.32f
                "asia_howo" -> 0.22f
                "ev_tesla" -> 0.17f
                "ev_ecascadia" -> 0.25f
                "ev_volvo_fh" -> 0.42f
                "ev_eactros" -> 0.34f
                "ev_scania_45r" -> 0.15f
                else -> 0.36f
            }

            val minCabX = when (keyName) {
                "us_cascadia" -> 0.378f
                "us_122sd" -> 0.405f
                "us_t680" -> 0.370f
                "us_w990" -> 0.378f
                "us_579" -> 0.358f
                "us_389" -> 0.418f
                "us_anthem" -> 0.408f
                "us_pinnacle" -> 0.535f
                "us_57x" -> 0.330f
                "us_49x" -> 0.400f
                "asia_fuso" -> 0.595f
                "asia_hino" -> 0.695f
                "asia_isuzu" -> 0.640f
                "asia_ud" -> 0.665f
                "asia_howo" -> 0.618f
                "ev_tesla" -> 0.235f      // includes smooth body-colored battery skirt
                "ev_ecascadia" -> 0.250f  // includes smooth body-colored battery skirt
                "ev_volvo_fh" -> 0.240f   // includes smooth body-colored battery skirt
                "ev_eactros" -> 0.250f    // includes smooth body-colored battery skirt
                "ev_scania_45r" -> 0.590f // keeps matte-black/copper high-voltage battery boxes untouched
                else -> 0.545f
            }

            val invW = 1f / w.toFloat()
            val invH = 1f / h.toFloat()

            for (y in 0 until h) {
                val fy = y * invH
                val rowOff = y * w
                for (x in 0 until w) {
                    val idx = rowOff + x
                    val argb = pixels[idx]
                    val a = (argb ushr 24) and 0xFF
                    if (a < 24) continue

                    val fx = x * invW

                    // Fast vertical/horizontal bounds per sprite archetype
                    if (fx < minCabX) continue
                    val inLowerFrontSkirt = fx >= 0.892f && fy in 0.718f..0.865f
                    val inEvSkirt = (
                        (keyName == "ev_tesla" && fx in 0.235f..0.90f && fy in 0.66f..0.96f) ||
                        (keyName == "ev_ecascadia" && fx in 0.250f..0.96f && fy in 0.66f..0.95f) ||
                        (keyName == "ev_volvo_fh" && fx in 0.240f..0.70f && fy in 0.72f..0.96f) ||
                        (keyName == "ev_eactros" && fx in 0.250f..0.96f && fy in 0.68f..0.95f)
                    )
                    val inUsFender = keyName.startsWith("us_") && fx >= 0.74f && fy in 0.68f..0.89f
                    if (fy > 0.724f && !inLowerFrontSkirt && !inEvSkirt && !inUsFender) continue

                    // Preserve front steer wheel arch flare & wheel center cleanly
                    val dxArch = (fx - frontX) * ar
                    val dyArch = fy - wheelCY
                    if (sqrt(dxArch * dxArch + dyArch * dyArch) <= archR) continue

                    // Preserve headlight housing cleanly
                    val dxLamp = (fx - head.headlightX) * ar
                    val dyLamp = fy - head.headlightY
                    if (dxLamp * dxLamp + dyLamp * dyLamp <= 0.0028f) continue

                    val r = (argb shr 16) and 0xFF
                    val g = (argb shr 8) and 0xFF
                    val b = argb and 0xFF

                    val mx = max(r, max(g, b))
                    val mn = min(r, min(g, b))
                    val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                    val sat = if (mx == 0) 0f else (mx - mn) / mx.toFloat()

                    val pw = computePaintWeight(keyName, fx, fy, r, g, b, lum, sat)
                    if (pw <= 0.01f) continue

                    val relL = (lum / brandMidLum).coerceIn(0.28f, 1.48f)
                    val specBoost = ((relL - 1.18f).coerceAtLeast(0f) * 0.24f)

                    val (cr, cg, cb) = when {
                        targetLum > 0.84f -> {
                            // High-gloss Glacier Pearl White keeps crisp dark panel seams
                            val tone = (0.24f + 0.70f * relL).coerceIn(0.24f, 1.06f)
                            Triple(
                                (tr * tone + 255f * specBoost).coerceIn(0f, 255f),
                                (tg * tone + 255f * specBoost).coerceIn(0f, 255f),
                                (tb * tone + 255f * specBoost).coerceIn(0f, 255f),
                            )
                        }
                        targetLum < 0.17f -> {
                            // Satin Obsidian Stealth preserves specular highlights on curves
                            val tone = (0.48f + 0.92f * relL).coerceIn(0.45f, 1.75f)
                            val spec = specBoost * 0.9f
                            Triple(
                                (tr * tone + 220f * spec).coerceIn(0f, 255f),
                                (tg * tone + 226f * spec).coerceIn(0f, 255f),
                                (tb * tone + 235f * spec).coerceIn(0f, 255f),
                            )
                        }
                        else -> {
                            // Vivid metallic automotive clearcoat
                            val tone = (0.20f + 0.80f * relL).coerceIn(0.20f, 1.38f)
                            Triple(
                                (tr * tone + 255f * specBoost).coerceIn(0f, 255f),
                                (tg * tone + 255f * specBoost).coerceIn(0f, 255f),
                                (tb * tone + 255f * specBoost).coerceIn(0f, 255f),
                            )
                        }
                    }

                    val nr = (cr * pw + r * (1f - pw)).toInt().coerceIn(0, 255)
                    val ng = (cg * pw + g * (1f - pw)).toInt().coerceIn(0, 255)
                    val nb = (cb * pw + b * (1f - pw)).toInt().coerceIn(0, 255)
                    pixels[idx] = (a shl 24) or (nr shl 16) or (ng shl 8) or nb
                }
            }

            bmp.setPixels(pixels, 0, w, 0, 0, w, h)
            val imageBmp = bmp.asImageBitmap()
            bitmapCache.put(key, imageBmp)
            imageBmp
        }
    }

    private fun computePaintWeight(
        rigKey: String,
        fx: Float,
        fy: Float,
        r: Int,
        g: Int,
        b: Int,
        lum: Float,
        sat: Float,
    ): Float = when (rigKey) {
        "volvo" -> {
            if (fx < 0.552f) 0f
            else if (fx in 0.78f..0.99f && fy in 0.24f..0.46f && (lum < 0.275f || sat < 0.175f)) 0f
            else if (fx >= 0.89f && fy in 0.23f..0.46f && lum < 0.30f) 0f
            else smoothstep(0.13f, 0.19f, lum) * smoothstep(2f, 10f, (b - r).toFloat())
        }
        "mercedes" -> {
            if (fx < 0.585f) 0f
            else if (fx >= 0.905f && fy in 0.22f..0.44f && (sat > 0.055f || lum < 0.42f)) 0f
            else if (fx in 0.77f..0.91f && fy in 0.24f..0.44f && lum < 0.33f) 0f
            else smoothstep(0.30f, 0.38f, lum) * (1f - smoothstep(0.07f, 0.13f, sat))
        }
        "scania" -> {
            if (fx < 0.590f) 0f
            else {
                smoothstep(5f, 14f, (b - g).toFloat()) *
                    smoothstep(10f, 22f, (b - r).toFloat()) *
                    smoothstep(0.35f, 0.52f, sat)
            }
        }
        "man" -> {
            if (fx < 0.578f) 0f
            else if (fx in 0.72f..0.97f && fy in 0.24f..0.44f && (g > r + 6 || sat >= 0.11f || lum < 0.18f)) 0f
            else if (fx >= 0.905f && fy in 0.22f..0.44f) 0f
            else smoothstep(0.16f, 0.21f, lum) *
                (1f - smoothstep(0.75f, 0.84f, lum)) *
                (1f - smoothstep(0.07f, 0.13f, sat))
        }
        "us_cascadia" -> {
            // Silver-blue metallic — preserve black deflector, teardrop window, cab glass, chrome mirror, lower air dam
            if (fx < 0.378f) 0f
            else if (fx in 0.43f..0.52f && fy in 0.06f..0.22f && lum < 0.35f) 0f
            else if (fx in 0.63f..0.77f && fy in 0.31f..0.53f && sat < 0.14f) 0f
            else if (fx > 0.90f && fy > 0.72f && lum < 0.28f) 0f
            else smoothstep(0.22f, 0.32f, lum) * smoothstep(8f, 18f, (b - r).toFloat())
        }
        "us_122sd" -> {
            // Slate-graphite charcoal — preserve vertical chrome stack, cowl air intake, glass, visor, bumper & black flares
            if (fx < 0.405f) 0f
            else if (fx in 0.572f..0.648f && fy < 0.70f) 0f // chrome vertical exhaust stack
            else if (fx in 0.65f..0.80f && fy in 0.28f..0.55f && (sat < 0.14f || lum < 0.24f || lum > 0.68f)) 0f
            else if (fx > 0.96f && fy > 0.62f && lum > 0.52f) 0f // chrome bumper edge
            else smoothstep(0.20f, 0.28f, lum) *
                (1f - smoothstep(0.56f, 0.68f, lum)) *
                smoothstep(6f, 14f, (b - r).toFloat())
        }
        "us_t680" -> {
            // Sapphire steel-blue — high-chroma blue isolates sheetmetal, sparing fairing, chrome vents, red KW bug, glass & tanks
            if (fx < 0.370f) 0f
            else smoothstep(0.24f, 0.40f, sat) *
                smoothstep(24f, 48f, (b - r).toFloat()) *
                smoothstep(16f, 34f, (b - g).toFloat())
        }
        "us_w990" -> {
            // Midnight cobalt-blue — high-chroma deep blue spares chrome stack, louvers, red bug, visor & bumper guard
            if (fx < 0.378f) 0f
            else smoothstep(0.32f, 0.50f, sat) *
                smoothstep(26f, 52f, (b - r).toFloat()) *
                smoothstep(18f, 38f, (b - g).toFloat())
        }
        "us_579" -> {
            // Teal-silver platinum — preserve black deflector, square bunk window, cab glass, red oval Pete badge & chrome bumper
            if (fx < 0.358f) 0f
            else if (fx in 0.42f..0.52f && fy in 0.33f..0.47f && lum < 0.30f) 0f
            else if (fx in 0.64f..0.77f && fy in 0.32f..0.52f && sat < 0.12f) 0f
            else if (r > g + 20) 0f // oval red Peterbilt badge & amber marker
            else if (fx > 0.93f && fy > 0.72f && lum > 0.62f) 0f // chrome bumper
            else smoothstep(0.22f, 0.30f, lum) *
                smoothstep(10f, 20f, (g - r).toFloat()) *
                smoothstep(10f, 20f, (b - r).toFloat())
        }
        "us_389" -> {
            // Viper crimson-red — spares chrome stack, stainless cowl air cleaner, horns, visor, grille & bumper
            if (fx < 0.418f) 0f
            else smoothstep(0.28f, 0.48f, sat) *
                smoothstep(22f, 48f, (r - g).toFloat()) *
                smoothstep(18f, 44f, (r - b).toFloat())
        }
        "us_anthem" -> {
            // Burnt copper-orange — spares black deflector, dual hood vents, bulldog, headlamp bezel & step box
            if (fx < 0.408f) 0f
            else smoothstep(0.32f, 0.52f, sat) *
                smoothstep(26f, 52f, (r - g).toFloat()) *
                smoothstep(38f, 70f, (r - b).toFloat())
        }
        "us_pinnacle" -> {
            // Gunmetal burgundy-red — spares entire aluminum headache rack, chrome stack, black vent & bulldog
            if (fx < 0.535f) 0f
            else smoothstep(0.26f, 0.44f, sat) *
                smoothstep(18f, 38f, (r - g).toFloat()) *
                smoothstep(18f, 38f, (r - b).toFloat())
        }
        "us_57x" -> {
            // Glacier sapphire-blue — spares black deflector, bunk window, curved fender intake, LED brow & chrome grille/bumper
            if (fx < 0.330f) 0f
            else smoothstep(0.24f, 0.38f, sat) *
                smoothstep(24f, 46f, (b - r).toFloat()) *
                smoothstep(14f, 28f, (b - g).toFloat())
        }
        "us_49x" -> {
            // Safety amber-orange — spares chrome stack, stainless cowl air cleaner, dark fender flare & heavy bumper
            if (fx < 0.400f) 0f
            else smoothstep(0.32f, 0.52f, sat) *
                smoothstep(24f, 46f, (r - g).toFloat()) *
                smoothstep(42f, 75f, (r - b).toFloat())
        }
        "asia_fuso" -> {
            // Deep cobalt-blue clearcoat — spares black air snorkel, window glass, mirrors & silver rims
            if (fx < 0.595f) 0f
            else smoothstep(0.26f, 0.44f, sat) *
                smoothstep(22f, 44f, (b - r).toFloat()) *
                smoothstep(14f, 30f, (b - g).toFloat())
        }
        "asia_hino" -> {
            // Metallic crimson-scarlet red — spares black rear intake, hoses, chrome trim strip, glass & aluminum tank
            if (fx < 0.695f) 0f
            else smoothstep(0.28f, 0.48f, sat) *
                smoothstep(22f, 46f, (r - g).toFloat()) *
                smoothstep(18f, 42f, (r - b).toFloat())
        }
        "asia_isuzu" -> {
            // Metallic burnt amber-orange — spares black snorkel, hoses, glass & lower bumper trims
            if (fx < 0.640f) 0f
            else smoothstep(0.32f, 0.52f, sat) *
                smoothstep(28f, 54f, (r - g).toFloat()) *
                smoothstep(42f, 75f, (r - b).toFloat())
        }
        "asia_ud" -> {
            // Glacier sapphire-teal blue — spares black intake, hoses, window glass & silver trims
            if (fx < 0.665f) 0f
            else smoothstep(0.28f, 0.46f, sat) *
                smoothstep(26f, 50f, (b - r).toFloat()) *
                smoothstep(18f, 38f, (g - r).toFloat())
        }
        "asia_howo" -> {
            // Deep burgundy-wine red — spares black window trims, rear vent, TH7 decal highlights & fender flare
            if (fx < 0.618f) 0f
            else smoothstep(0.26f, 0.44f, sat) *
                smoothstep(18f, 38f, (r - g).toFloat()) *
                smoothstep(16f, 36f, (r - b).toFloat())
        }
        "ev_tesla" -> {
            // Midnight cobalt-blue — paints full aero cab + smooth enclosed battery skirt, sparing glasshouse & black wheel covers
            if (fx < 0.235f) 0f
            else smoothstep(0.34f, 0.54f, sat) *
                smoothstep(28f, 54f, (b - r).toFloat()) *
                smoothstep(20f, 40f, (b - g).toFloat())
        }
        "ev_ecascadia" -> {
            // Metallic sapphire-teal blue — preserves bright cyan EV stripe, amber markers, chrome mirrors & silver steps
            if (fx < 0.250f) 0f
            else if (g > 155 && b > 195 && r < 60) 0f // bright cyan EV accent stripe
            else smoothstep(0.28f, 0.46f, sat) *
                smoothstep(24f, 48f, (b - r).toFloat()) *
                smoothstep(16f, 34f, (g - r).toFloat())
        }
        "ev_volvo_fh" -> {
            // Ocean slate-blue — preserves bright emerald-green EV accent stripe, tinted windows & amber markers
            if (fx < 0.240f) 0f
            else if (g - b > 12 && g - r > 35) 0f // emerald-green EV stripe
            else smoothstep(0.20f, 0.34f, sat) *
                smoothstep(16f, 34f, (b - r).toFloat()) *
                (1f - smoothstep(10f, 22f, (g - b).toFloat()))
        }
        "ev_eactros" -> {
            // Metallic emerald-teal — preserves 600 kWh charging port, black glass trim, MirrorCam arms & silver steps
            if (fx < 0.250f) 0f
            else smoothstep(0.28f, 0.46f, sat) *
                smoothstep(26f, 52f, (g - r).toFloat()) *
                smoothstep(22f, 46f, (b - r).toFloat())
        }
        "ev_scania_45r" -> {
            // Metallic crimson-red — keeps high-voltage orange-copper battery boxes, glass & matte trims untouched
            if (fx < 0.590f) 0f
            else smoothstep(0.32f, 0.52f, sat) *
                smoothstep(28f, 56f, (r - g).toFloat()) *
                smoothstep(24f, 50f, (r - b).toFloat())
        }
        else -> {
            if (fx in 0.72f..0.97f && fy in 0.22f..0.46f && lum < 0.24f) 0f
            else smoothstep(0.16f, 0.24f, lum)
        }
    }

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }
}

@Composable
fun rememberPaintedHeadBitmap(
    rigKey: String,
    @DrawableRes drawableRes: Int,
    liveryIndex: Int,
): ImageBitmap? {
    val context = LocalContext.current
    val painted by produceState<ImageBitmap?>(
        initialValue = RigPaintEngine.getCached(rigKey, drawableRes, liveryIndex),
        key1 = rigKey,
        key2 = drawableRes,
        key3 = liveryIndex,
    ) {
        value = RigPaintEngine.getOrCreatePaintedBitmap(
            context = context,
            rigKey = rigKey,
            drawableRes = drawableRes,
            liveryIndex = liveryIndex,
        )
    }
    return painted
}
