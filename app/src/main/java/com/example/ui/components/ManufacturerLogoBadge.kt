package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Crisp vector-rendered OEM manufacturer emblem badge for trucks, vessels, and aircraft.
 * Supports Volvo (Iron Mark), Mercedes-Benz (Three-Pointed Star), Scania (Crowned Griffin Crest),
 * MAN (Bavarian Lion Crest), plus clean fallback emblems for maritime, air, Asian, and American brands.
 */
@Composable
fun ManufacturerLogoBadge(
    manufacturerId: String?,
    size: Dp = 24.dp,
    ringColor: Color? = null,
    modifier: Modifier = Modifier,
) {
    val id = manufacturerId?.lowercase()?.trim().orEmpty()
    val defaultRing = when (id) {
        "volvo" -> Color(0xFF60A5FA)
        "mercedes" -> Color(0xFFE2E8F0)
        "scania" -> Color(0xFFEF4444)
        "man" -> Color(0xFFF59E0B)
        "maersk_yard", "maersk" -> Color(0xFF38BDF8)
        "hyundai_marine" -> Color(0xFF10B981)
        "boeing_cargo" -> Color(0xFF3B82F6)
        "airbus_cargo", "airbus" -> Color(0xFF0EA5E9)
        else -> Color(0xFF94A3B8)
    }
    val outerRing = ringColor ?: defaultRing
    val bgTop = when (id) {
        "volvo" -> Color(0xFF0B1F3F)
        "mercedes" -> Color(0xFF11161F)
        "scania" -> Color(0xFF0B1836)
        "man" -> Color(0xFF181C24)
        else -> Color(0xFF0D1726)
    }
    val bgBot = Color(0xFF050810)
    val a11yLabel = when (id) {
        "volvo" -> "Volvo Trucks logo"
        "mercedes" -> "Mercedes-Benz logo"
        "scania" -> "Scania logo"
        "man" -> "MAN Truck & Bus logo"
        else -> "Manufacturer logo"
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(bgTop, bgBot)))
            .border(1.2.dp, outerRing.copy(alpha = 0.85f), CircleShape)
            .semantics { contentDescription = a11yLabel },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.84f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val r = minOf(w, h) * 0.44f

            when (id) {
                "volvo" -> {
                    // Iconic Volvo Iron Mark: polished chrome ring + 45° arrow + horizontal crossbar
                    val strokeW = (r * 0.19f).coerceAtLeast(1.3f)
                    val markR = r * 0.72f
                    // Diagonal shaft from bottom-left to top-right
                    val diagStart = Offset(cx - markR * 0.68f, cy + markR * 0.68f)
                    val diagEnd = Offset(cx + markR * 1.02f, cy - markR * 1.02f)
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = diagStart,
                        end = diagEnd,
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                    // Arrowhead at top-right
                    val arrowLen = markR * 0.42f
                    drawLine(
                        color = Color(0xFFF8FAFC),
                        start = diagEnd,
                        end = Offset(diagEnd.x - arrowLen, diagEnd.y),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color(0xFFF8FAFC),
                        start = diagEnd,
                        end = Offset(diagEnd.x, diagEnd.y + arrowLen),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                    // Outer chrome circle
                    drawCircle(
                        color = Color(0xFFE2E8F0),
                        radius = markR,
                        center = Offset(cx, cy),
                        style = Stroke(width = strokeW),
                    )
                    // Dark navy horizontal VOLVO nameplate bar across center
                    val barH = markR * 0.46f
                    val barW = markR * 2.02f
                    drawRoundRect(
                        color = Color(0xFF0A2458),
                        topLeft = Offset(cx - barW * 0.5f, cy - barH * 0.5f),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(1.5f, 1.5f),
                    )
                    drawRoundRect(
                        color = Color(0xFFF1F5F9),
                        topLeft = Offset(cx - barW * 0.5f, cy - barH * 0.5f),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(1.5f, 1.5f),
                        style = Stroke(width = (strokeW * 0.55f).coerceAtLeast(0.8f)),
                    )
                    // Crisp stylized geometric word-ticks inside nameplate bar
                    drawLine(
                        color = Color.White,
                        start = Offset(cx - barW * 0.34f, cy),
                        end = Offset(cx + barW * 0.34f, cy),
                        strokeWidth = (strokeW * 0.45f).coerceAtLeast(0.8f),
                        cap = StrokeCap.Round,
                    )
                }

                "mercedes" -> {
                    // Iconic Three-Pointed Chrome Star inside polished ring
                    val ringW = (r * 0.14f).coerceAtLeast(1.1f)
                    drawCircle(
                        color = Color(0xFFE2E8F0),
                        radius = r * 0.90f,
                        center = Offset(cx, cy),
                        style = Stroke(width = ringW),
                    )
                    val tipR = r * 0.88f
                    val innerR = r * 0.21f
                    val starPath = Path()
                    for (k in 0 until 3) {
                        val tipAngle = (-90.0 + k * 120.0) * PI / 180.0
                        val leftAngle = (-90.0 + k * 120.0 - 60.0) * PI / 180.0
                        val rightAngle = (-90.0 + k * 120.0 + 60.0) * PI / 180.0
                        val tx = cx + (cos(tipAngle) * tipR).toFloat()
                        val ty = cy + (sin(tipAngle) * tipR).toFloat()
                        val lx = cx + (cos(leftAngle) * innerR).toFloat()
                        val ly = cy + (sin(leftAngle) * innerR).toFloat()
                        val rx = cx + (cos(rightAngle) * innerR).toFloat()
                        val ry = cy + (sin(rightAngle) * innerR).toFloat()
                        starPath.moveTo(cx, cy)
                        starPath.lineTo(lx, ly)
                        starPath.lineTo(tx, ty)
                        starPath.lineTo(rx, ry)
                        starPath.close()
                    }
                    drawPath(
                        path = starPath,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFFE2E8F0)),
                            start = Offset(cx - r, cy - r),
                            end = Offset(cx + r, cy + r),
                        ),
                    )
                }

                "scania" -> {
                    // Iconic Scania Crowned Griffin Crest: Navy ring + Crimson Shield + Gold Crown
                    drawCircle(
                        color = Color(0xFFCBD5E1),
                        radius = r * 0.92f,
                        center = Offset(cx, cy),
                        style = Stroke(width = (r * 0.14f).coerceAtLeast(1.1f)),
                    )
                    // Inner crimson crest medallion
                    drawCircle(
                        color = Color(0xFFB91C1C),
                        radius = r * 0.68f,
                        center = Offset(cx, cy + r * 0.04f),
                    )
                    // Gold crown & stylized griffin silhouette
                    val crownY = cy - r * 0.24f
                    val crownPath = Path().apply {
                        moveTo(cx - r * 0.34f, crownY + r * 0.14f)
                        lineTo(cx - r * 0.40f, crownY - r * 0.16f)
                        lineTo(cx - r * 0.14f, crownY + r * 0.02f)
                        lineTo(cx, crownY - r * 0.24f)
                        lineTo(cx + r * 0.14f, crownY + r * 0.02f)
                        lineTo(cx + r * 0.40f, crownY - r * 0.16f)
                        lineTo(cx + r * 0.34f, crownY + r * 0.14f)
                        close()
                    }
                    drawPath(crownPath, color = Color(0xFFFBBF24))
                    // Stylized silver griffin head & beak profile
                    val griffin = Path().apply {
                        moveTo(cx - r * 0.22f, cy + r * 0.44f)
                        lineTo(cx - r * 0.26f, cy + r * 0.02f)
                        lineTo(cx + r * 0.06f, cy - r * 0.06f)
                        lineTo(cx + r * 0.40f, cy + r * 0.04f)
                        lineTo(cx + r * 0.16f, cy + r * 0.20f)
                        lineTo(cx + r * 0.26f, cy + r * 0.44f)
                        close()
                    }
                    drawPath(griffin, color = Color(0xFFF1F5F9))
                }

                "man" -> {
                    // Iconic MAN Bavarian Chrome Bar + Crimson Lion Arch
                    val strokeW = (r * 0.15f).coerceAtLeast(1.1f)
                    // Top crimson arc accent (Lion S / MAN red signature)
                    drawArc(
                        color = Color(0xFFDC2626),
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.80f, cy - r * 0.80f),
                        size = Size(r * 1.60f, r * 1.60f),
                        style = Stroke(width = (r * 0.22f).coerceAtLeast(1.6f), cap = StrokeCap.Round),
                    )
                    // Bold silver architectural M glyph across lower-center badge
                    val mPath = Path().apply {
                        moveTo(cx - r * 0.54f, cy + r * 0.46f)
                        lineTo(cx - r * 0.54f, cy - r * 0.14f)
                        lineTo(cx, cy + r * 0.22f)
                        lineTo(cx + r * 0.54f, cy - r * 0.14f)
                        lineTo(cx + r * 0.54f, cy + r * 0.46f)
                    }
                    drawPath(
                        path = mPath,
                        color = Color(0xFFF1F5F9),
                        style = Stroke(width = strokeW * 1.35f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    // Chrome underline bar
                    drawLine(
                        color = Color(0xFF94A3B8),
                        start = Offset(cx - r * 0.62f, cy + r * 0.66f),
                        end = Offset(cx + r * 0.62f, cy + r * 0.66f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                }

                "maersk_yard", "maersk" -> {
                    // 7-point Nordic maritime star
                    val star = Path()
                    for (k in 0 until 14) {
                        val a = (-90.0 + k * (360.0 / 14.0)) * PI / 180.0
                        val rad = if (k % 2 == 0) r * 0.82f else r * 0.34f
                        val px = cx + (cos(a) * rad).toFloat()
                        val py = cy + (sin(a) * rad).toFloat()
                        if (k == 0) star.moveTo(px, py) else star.lineTo(px, py)
                    }
                    star.close()
                    drawPath(star, color = Color.White)
                }

                "hyundai_marine" -> {
                    // Stylized tilted H crest in metallic emerald/silver
                    val strokeW = (r * 0.18f).coerceAtLeast(1.3f)
                    drawOval(
                        color = outerRing,
                        topLeft = Offset(cx - r * 0.84f, cy - r * 0.56f),
                        size = Size(r * 1.68f, r * 1.12f),
                        style = Stroke(width = strokeW),
                    )
                    drawLine(Color.White, Offset(cx - r * 0.32f, cy - r * 0.34f), Offset(cx - r * 0.44f, cy + r * 0.34f), strokeW, StrokeCap.Round)
                    drawLine(Color.White, Offset(cx + r * 0.44f, cy - r * 0.34f), Offset(cx + r * 0.32f, cy + r * 0.34f), strokeW, StrokeCap.Round)
                    drawLine(Color.White, Offset(cx - r * 0.36f, cy), Offset(cx + r * 0.36f, cy), strokeW, StrokeCap.Round)
                }

                "boeing_cargo", "airbus_cargo", "airbus" -> {
                    // Swept delta aviation wing emblem
                    val wing = Path().apply {
                        moveTo(cx - r * 0.65f, cy + r * 0.20f)
                        lineTo(cx + r * 0.72f, cy - r * 0.42f)
                        lineTo(cx + r * 0.12f, cy + r * 0.42f)
                        close()
                    }
                    drawPath(wing, color = Color(0xFFE0F2FE))
                    drawArc(
                        color = outerRing,
                        startAngle = 150f,
                        sweepAngle = 210f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.86f, cy - r * 0.86f),
                        size = Size(r * 1.72f, r * 1.72f),
                        style = Stroke(width = (r * 0.14f).coerceAtLeast(1.1f), cap = StrokeCap.Round),
                    )
                }

                else -> {
                    // Clean geometric automotive oval/crest fallback for future Asian/American OEMs
                    val strokeW = (r * 0.16f).coerceAtLeast(1.2f)
                    drawOval(
                        color = Color(0xFFE2E8F0),
                        topLeft = Offset(cx - r * 0.86f, cy - r * 0.56f),
                        size = Size(r * 1.72f, r * 1.12f),
                        style = Stroke(width = strokeW),
                    )
                    drawLine(
                        color = outerRing,
                        start = Offset(cx - r * 0.52f, cy),
                        end = Offset(cx + r * 0.52f, cy),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}
