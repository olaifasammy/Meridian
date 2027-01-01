package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoSmall
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Ported from olaifasammy/Highway-Trucker:
 * Animated cutaway rendering of a hub's Bulk Diesel Tank, Synthetic 15W-40 Oil Reserve Tote,
 * and High-Flow Commercial Fuel Island dispenser.
 */
@Composable
fun HubFuelStorageTankBayCanvas(
    hubCode: String,
    tierLabel: String,
    fuelStoredLiters: Double,
    fuelCapacityLiters: Double,
    dieselPricePerLiter: Double,
    oilReservePct: Float = 0.88f,
    modifier: Modifier = Modifier,
) {
    val animatedDieselFraction by animateFloatAsState(
        targetValue = (fuelStoredLiters / fuelCapacityLiters.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "diesel_tank_level",
    )
    val animatedOilFraction by animateFloatAsState(
        targetValue = oilReservePct.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "oil_tank_level",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "fuel_slosh_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )

    val fillPct = ((fuelStoredLiters / fuelCapacityLiters.coerceAtLeast(1.0)) * 100.0).roundToInt().coerceIn(0, 100)
    val isLow = fillPct <= 22
    val numFmt = NumberFormat.getIntegerInstance(Locale.US)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF12161E),
        border = BorderStroke(1.dp, HighwayAmber.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "$hubCode • ${tierLabel.uppercase(Locale.US)}",
                        style = MonoSmall.copy(
                            fontSize = 9.5.sp,
                            letterSpacing = 0.8.sp,
                            color = HighwayAmber,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = "${numFmt.format(fuelStoredLiters.roundToInt())} / ${numFmt.format(fuelCapacityLiters.roundToInt())} L Diesel · ${(oilReservePct * 100).toInt()}% 15W-40 Oil",
                        style = MonoSmall.copy(
                            fontSize = 10.5.sp,
                            color = InkWhite,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isLow) Color(0xFF3A1D12) else Color(0xFF12231B),
                    border = BorderStroke(
                        1.dp,
                        if (isLow) Color(0xFFF97316) else Color(0xFF17B26A).copy(alpha = 0.65f),
                    ),
                ) {
                    Text(
                        text = "$fillPct% FULL",
                        style = MonoSmall.copy(
                            fontSize = 9.5.sp,
                            color = if (isLow) Color(0xFFFB923C) else Color(0xFF4ADE80),
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(162.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF131D2B), Color(0xFF0E141E), Color(0xFF090C11)),
                        ),
                    ),
            ) {
                val w = size.width
                val h = size.height
                val groundY = h - 20.dp.toPx()

                // Ambient bay canopy glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(MaritimeCyan.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(w * 0.42f, h * 0.35f),
                        radius = w * 0.55f,
                    ),
                    center = Offset(w * 0.42f, h * 0.35f),
                    radius = w * 0.55f,
                )

                // Concrete dike slab & hazard apron
                drawRoundRect(
                    color = Color(0xFF1E2633),
                    topLeft = Offset(10.dp.toPx(), groundY - 4.dp.toPx()),
                    size = Size(w - 20.dp.toPx(), 10.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                )
                drawLine(
                    color = HighwayAmber.copy(alpha = 0.42f),
                    start = Offset(16.dp.toPx(), groundY + 10.dp.toPx()),
                    end = Offset(w - 16.dp.toPx(), groundY + 10.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                )

                // --- 1. HORIZONTAL ABOVE-GROUND BULK DIESEL TANK (Left 52%) ---
                val tankLeft = w * 0.05f
                val tankWidth = w * 0.51f
                val tankHeight = h * 0.54f
                val tankTop = groundY - tankHeight - 16.dp.toPx()
                val tankRadius = tankHeight * 0.46f

                // Steel support cradles
                val cradleW = 10.dp.toPx()
                val cradleH = 16.dp.toPx()
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(tankLeft + tankWidth * 0.22f, groundY - cradleH - 2.dp.toPx()),
                    size = Size(cradleW, cradleH),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(tankLeft + tankWidth * 0.72f, groundY - cradleH - 2.dp.toPx()),
                    size = Size(cradleW, cradleH),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )

                // Top riser vent & delivery fill hatch
                drawRect(
                    color = Color(0xFF475569),
                    topLeft = Offset(tankLeft + tankWidth * 0.28f, tankTop - 12.dp.toPx()),
                    size = Size(8.dp.toPx(), 13.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFF64748B),
                    topLeft = Offset(tankLeft + tankWidth * 0.56f, tankTop - 8.dp.toPx()),
                    size = Size(18.dp.toPx(), 9.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )

                // Double-wall tank outer hull
                val tankPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = tankLeft,
                            top = tankTop,
                            right = tankLeft + tankWidth,
                            bottom = tankTop + tankHeight,
                            cornerRadius = CornerRadius(tankRadius, tankRadius),
                        ),
                    )
                }
                drawPath(
                    path = tankPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF283447), Color(0xFF1A2230), Color(0xFF121822)),
                        startY = tankTop,
                        endY = tankTop + tankHeight,
                    ),
                )

                // Animated sloshing diesel fill inside cutaway tank
                if (animatedDieselFraction > 0.005f) {
                    clipPath(tankPath) {
                        val liquidHeight = tankHeight * animatedDieselFraction
                        val liquidTop = tankTop + tankHeight - liquidHeight
                        val wavePath = Path().apply {
                            moveTo(tankLeft, tankTop + tankHeight)
                            lineTo(tankLeft, liquidTop)
                            val steps = 28
                            for (i in 0..steps) {
                                val frac = i.toFloat() / steps
                                val px = tankLeft + tankWidth * frac
                                val wave = sin((frac * 3.5f * PI + wavePhase).toDouble()).toFloat() * 2.2.dp.toPx()
                                lineTo(px, (liquidTop + wave).coerceIn(tankTop, tankTop + tankHeight))
                            }
                            lineTo(tankLeft + tankWidth, tankTop + tankHeight)
                            close()
                        }
                        drawPath(
                            path = wavePath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFF92400E)),
                                startY = liquidTop,
                                endY = tankTop + tankHeight,
                            ),
                        )
                        drawLine(
                            color = Color(0xFFFEF08A).copy(alpha = 0.72f),
                            start = Offset(tankLeft + 8.dp.toPx(), liquidTop + 1.dp.toPx()),
                            end = Offset(tankLeft + tankWidth - 8.dp.toPx(), liquidTop + 1.dp.toPx()),
                            strokeWidth = 1.6.dp.toPx(),
                        )
                    }
                }

                // Tank perimeter shell & sight-gauge ticks
                drawPath(
                    path = tankPath,
                    color = Color(0xFF64748B),
                    style = Stroke(width = 2.dp.toPx()),
                )
                val gaugeX = tankLeft + tankWidth * 0.5f
                listOf(0.25f, 0.5f, 0.75f).forEach { mark ->
                    val ty = tankTop + tankHeight * (1f - mark)
                    drawLine(
                        color = Color(0xFFCBD5E1).copy(alpha = 0.45f),
                        start = Offset(gaugeX - 7.dp.toPx(), ty),
                        end = Offset(gaugeX + 7.dp.toPx(), ty),
                        strokeWidth = 1.2.dp.toPx(),
                    )
                }

                // Transfer manifold pipe connecting diesel tank -> fuel island
                val pipeY = groundY - 12.dp.toPx()
                drawLine(
                    color = Color(0xFF475569),
                    start = Offset(tankLeft + tankWidth, tankTop + tankHeight * 0.74f),
                    end = Offset(w * 0.78f, tankTop + tankHeight * 0.74f),
                    strokeWidth = 3.5.dp.toPx(),
                )
                drawLine(
                    color = MaritimeCyan.copy(alpha = 0.35f),
                    start = Offset(tankLeft + tankWidth, pipeY),
                    end = Offset(w * 0.78f, pipeY),
                    strokeWidth = 2.dp.toPx(),
                )

                // --- 2. SYNTHETIC 15W-40 OIL RESERVE TOTE / DRUM ---
                val oilLeft = w * 0.61f
                val oilWidth = w * 0.145f
                val oilHeight = h * 0.46f
                val oilTop = groundY - oilHeight - 6.dp.toPx()
                val oilPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = oilLeft,
                            top = oilTop,
                            right = oilLeft + oilWidth,
                            bottom = oilTop + oilHeight,
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        ),
                    )
                }
                drawPath(path = oilPath, color = Color(0xFF17202D))
                if (animatedOilFraction > 0.01f) {
                    clipPath(oilPath) {
                        val oFillH = oilHeight * animatedOilFraction
                        val oTop = oilTop + oilHeight - oFillH
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF34D399), Color(0xFF059669)),
                                startY = oTop,
                                endY = oilTop + oilHeight,
                            ),
                            topLeft = Offset(oilLeft, oTop),
                            size = Size(oilWidth, oFillH),
                        )
                    }
                }
                drawPath(path = oilPath, color = Color(0xFF64748B), style = Stroke(width = 1.6.dp.toPx()))
                listOf(0.33f, 0.66f).forEach { ribFrac ->
                    val ry = oilTop + oilHeight * ribFrac
                    drawLine(
                        color = Color(0xFF94A3B8).copy(alpha = 0.55f),
                        start = Offset(oilLeft + 2.dp.toPx(), ry),
                        end = Offset(oilLeft + oilWidth - 2.dp.toPx(), ry),
                        strokeWidth = 1.3.dp.toPx(),
                    )
                }

                // --- 3. HIGH-FLOW COMMERCIAL FUEL ISLAND DISPENSER ---
                val pumpLeft = w * 0.80f
                val pumpW = w * 0.135f
                val pumpH = h * 0.50f
                val pumpTop = groundY - pumpH - 4.dp.toPx()

                drawRoundRect(
                    color = Color(0xFF222D3D),
                    topLeft = Offset(pumpLeft - 10.dp.toPx(), pumpTop - 16.dp.toPx()),
                    size = Size(pumpW + 20.dp.toPx(), 8.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                )
                drawLine(
                    color = MaritimeCyan,
                    start = Offset(pumpLeft - 8.dp.toPx(), pumpTop - 10.dp.toPx()),
                    end = Offset(pumpLeft + pumpW + 8.dp.toPx(), pumpTop - 10.dp.toPx()),
                    strokeWidth = 1.6.dp.toPx(),
                )
                drawRoundRect(
                    color = Color(0xFF1F2937),
                    topLeft = Offset(pumpLeft, pumpTop),
                    size = Size(pumpW, pumpH),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFF64748B),
                    topLeft = Offset(pumpLeft, pumpTop),
                    size = Size(pumpW, pumpH),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                    style = Stroke(width = 1.4.dp.toPx()),
                )
                drawRoundRect(
                    color = Color(0xFF0A1F2E),
                    topLeft = Offset(pumpLeft + 4.dp.toPx(), pumpTop + 6.dp.toPx()),
                    size = Size(pumpW - 8.dp.toPx(), pumpH * 0.34f),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                )
                drawLine(
                    color = Color(0xFF38BDF8),
                    start = Offset(pumpLeft + 6.dp.toPx(), pumpTop + 12.dp.toPx()),
                    end = Offset(pumpLeft + pumpW - 7.dp.toPx(), pumpTop + 12.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                val hosePath = Path().apply {
                    moveTo(pumpLeft + pumpW, pumpTop + pumpH * 0.35f)
                    cubicTo(
                        pumpLeft + pumpW + 10.dp.toPx(),
                        pumpTop + pumpH * 0.45f,
                        pumpLeft + pumpW + 10.dp.toPx(),
                        pumpTop + pumpH * 0.85f,
                        pumpLeft + pumpW - 1.dp.toPx(),
                        pumpTop + pumpH * 0.72f,
                    )
                }
                drawPath(path = hosePath, color = Color(0xFF111827), style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round))
                drawPath(path = hosePath, color = HighwayAmber.copy(alpha = 0.65f), style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round))
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Bulk Diesel: $${String.format(Locale.US, "%.2f", dieselPricePerLiter)}/L (vs +35% roadside)",
                    style = MonoSmall.copy(fontSize = 9.5.sp, color = Color(0xFF4ADE80)),
                )
                Text(
                    text = "15W-40 Reserve",
                    style = MonoSmall.copy(fontSize = 9.5.sp, color = InkMuted),
                )
            }
        }
    }
}
