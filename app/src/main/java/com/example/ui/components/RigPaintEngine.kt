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

    fun getCached(manufacturerId: String, drawableRes: Int, liveryIndex: Int): ImageBitmap? {
        val preset = VEHICLE_LIVERY_DETAILS.getOrElse(liveryIndex) { VEHICLE_LIVERY_DETAILS.first() }
        if (preset.isFactoryOem) return null
        return bitmapCache.get("${manufacturerId.lowercase()}_${drawableRes}_$liveryIndex")
    }

    suspend fun getOrCreatePaintedBitmap(
        context: Context,
        manufacturerId: String,
        @DrawableRes drawableRes: Int,
        liveryIndex: Int,
    ): ImageBitmap? {
        val preset = VEHICLE_LIVERY_DETAILS.getOrElse(liveryIndex) { VEHICLE_LIVERY_DETAILS.first() }
        if (preset.isFactoryOem) return null

        val brand = manufacturerId.lowercase()
        val key = "${brand}_${drawableRes}_$liveryIndex"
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

            val head = RigSpriteLibrary.resolveHead(brand)
            val frontX = head.chassisAnchors.frontWheelX
            val wheelCY = head.chassisAnchors.wheelCenterY
            val archR = head.chassisAnchors.wheelRadiusRatio * 1.17f
            val ar = head.aspectRatio

            val targetArgb = preset.paintColor.toArgb()
            val tr = ((targetArgb shr 16) and 0xFF).toFloat()
            val tg = ((targetArgb shr 8) and 0xFF).toFloat()
            val tb = (targetArgb and 0xFF).toFloat()
            val targetLum = (0.299f * tr + 0.587f * tg + 0.114f * tb) / 255f

            val brandMidLum = when (brand) {
                "volvo" -> 0.34f
                "mercedes" -> 0.56f
                "scania" -> 0.105f
                "man" -> 0.31f
                else -> 0.36f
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

                    // Fast vertical/horizontal bounds: skip rear chassis/tanks behind cab & lower chassis below cab
                    if (fx < 0.545f) continue
                    val inLowerFrontSkirt = fx >= 0.892f && fy in 0.718f..0.865f
                    if (fy > 0.724f && !inLowerFrontSkirt) continue

                    // Preserve front steer wheel arch flare & wheel center cleanly
                    val dxArch = (fx - frontX) * ar
                    val dyArch = fy - wheelCY
                    if (sqrt(dxArch * dxArch + dyArch * dyArch) <= archR) continue

                    // Preserve headlight housing cleanly
                    val dxLamp = (fx - head.headlightX) * ar
                    val dyLamp = fy - head.headlightY
                    if (dxLamp * dxLamp + dyLamp * dyLamp <= 0.0024f) continue

                    val r = (argb shr 16) and 0xFF
                    val g = (argb shr 8) and 0xFF
                    val b = argb and 0xFF

                    val mx = max(r, max(g, b))
                    val mn = min(r, min(g, b))
                    val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                    val sat = if (mx == 0) 0f else (mx - mn) / mx.toFloat()

                    val pw = computePaintWeight(brand, fx, fy, r, g, b, lum, sat)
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
        brand: String,
        fx: Float,
        fy: Float,
        r: Int,
        g: Int,
        b: Int,
        lum: Float,
        sat: Float,
    ): Float = when (brand) {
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
        else -> {
            // Generic smooth hue-neutral sheetmetal fallback for future Asian & US trucks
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
    manufacturerId: String,
    @DrawableRes drawableRes: Int,
    liveryIndex: Int,
): ImageBitmap? {
    val context = LocalContext.current
    val painted by produceState<ImageBitmap?>(
        initialValue = RigPaintEngine.getCached(manufacturerId, drawableRes, liveryIndex),
        key1 = manufacturerId,
        key2 = drawableRes,
        key3 = liveryIndex,
    ) {
        value = RigPaintEngine.getOrCreatePaintedBitmap(
            context = context,
            manufacturerId = manufacturerId,
            drawableRes = drawableRes,
            liveryIndex = liveryIndex,
        )
    }
    return painted
}
