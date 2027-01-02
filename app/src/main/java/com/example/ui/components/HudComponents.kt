package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.CompanyLogoCatalog
import com.example.game.EventSeverity
import com.example.game.GameEvent
import com.example.game.MeridianUiState
import com.example.game.TransportMode
import com.example.game.formatCompact
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

@Composable
fun MeridianAsyncImage(
    @DrawableRes modelRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(modelRes) else null
    AsyncImage(
        model = modelRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun TelemetryTopHud(
    uiState: MeridianUiState,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hour = uiState.gameHourFloat.toInt()
    val min = ((uiState.gameHourFloat - hour) * 60).toInt().coerceIn(0, 59)
    val clock = String.format(Locale.US, "D%d %02d:%02d", uiState.gameDay, hour, min)
    val activeDiv = uiState.activeDivision

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to Color(0xF0050B16),
                    0.85f to Color(0xDC081326),
                    1.0f to Color(0x00081326),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            // Primary Game HUD Strip: Tappable Company Emblem (opens Profile) + Gold Treasury Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenProfile)
                        .padding(end = 8.dp, top = 2.dp, bottom = 2.dp)
                        .testTag("company_profile_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(2.dp, activeDiv.accent, CircleShape)
                                .background(Color(0xFF0A1426)),
                            contentAlignment = Alignment.Center,
                        ) {
                            val companyLogo = CompanyLogoCatalog.forIndex(uiState.companyLogoIndex)
                            MeridianAsyncImage(
                                modelRes = companyLogo.drawableRes,
                                contentDescription = "${uiState.companyName} emblem — Open Company Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(activeDiv.accent)
                                .border(1.5.dp, Color(0xFF050B16), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = when (activeDiv) {
                                    TransportMode.ROAD -> Icons.Rounded.LocalShipping
                                    TransportMode.SEA -> Icons.Rounded.DirectionsBoat
                                    TransportMode.AIR -> Icons.Rounded.Flight
                                },
                                contentDescription = activeDiv.shortLabel,
                                tint = InkDark,
                                modifier = Modifier.size(9.dp),
                            )
                        }
                        if (uiState.claimableAchievementsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(GoldHighlight)
                                    .border(1.5.dp, Color(0xFF050B16), CircleShape),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = uiState.companyName.uppercase(Locale.US),
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = InkWhite,
                            letterSpacing = 0.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "LV ${uiState.reputationLevel}  •  ${activeDiv.shortLabel}  •  $clock",
                            style = MonoSmall.copy(color = activeDiv.accent, fontSize = 8.8.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                }

                // Dual Game Currency Bar: Gold (Au) + Cash ($)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Gold Currency Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF1A1508), Color(0xFF281F0A)),
                                ),
                            )
                            .border(1.dp, Color(0xFFF5B82E).copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .testTag("hud_gold_counter"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(17.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFFFFEE96), Color(0xFFD68D0E))),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "G",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = InkDark,
                            )
                        }
                        Text(
                            text = "${uiState.gold}",
                            style = MonoMedium.copy(
                                color = Color(0xFFFFDF7A),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }

                    // Cash Currency Pill (no "1/1 LIVE" line below cash)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF0A1628), Color(0xFF10223B)),
                                ),
                            )
                            .border(1.dp, SignalEmerald.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .testTag("hud_cash_counter"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(17.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFF5AF2B4), Color(0xFF0DA36A))),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = InkDark,
                            )
                        }
                        Text(
                            text = formatCompact(uiState.cash),
                            style = MonoMedium.copy(
                                color = InkWhite,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }

            // Ultra-clean slim fuel price line only (no "ROAD OPS", no "EU 3x LIVE")
            val fuelLabel = if (activeDiv == TransportMode.AIR) "JET-A" else "DSL"
            val fuelPrice = if (activeDiv == TransportMode.AIR) uiState.jetFuelPrice else uiState.dieselPrice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalGasStation,
                    contentDescription = null,
                    tint = activeDiv.accent,
                    modifier = Modifier.size(11.dp),
                )
                Text(
                    text = "$fuelLabel $${String.format(Locale.US, "%.2f", fuelPrice)}/L",
                    style = MonoSmall.copy(color = InkWhite.copy(alpha = 0.78f), fontSize = 9.sp),
                )
            }
        }
    }
}

@Composable
private fun FuelTickerPill(label: String, price: Double, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SlateSurface)
            .border(1.dp, HairlineBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.LocalGasStation,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = "$label $${String.format(Locale.US, "%.2f", price)}",
            style = MonoSmall.copy(color = InkWhite),
        )
    }
}

@Composable
fun ModeBadgePill(
    mode: TransportMode,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(mode.accent.copy(alpha = 0.16f))
            .border(1.dp, mode.accent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = when (mode) {
                TransportMode.ROAD -> Icons.Rounded.LocalShipping
                TransportMode.SEA -> Icons.Rounded.DirectionsBoat
                TransportMode.AIR -> Icons.Rounded.Flight
            },
            contentDescription = null,
            tint = mode.accent,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = mode.shortLabel,
            style = MonoSmall.copy(color = mode.accent, fontWeight = FontWeight.Bold, fontSize = 10.sp),
        )
    }
}

@Composable
fun TelemetryGaugeBar(
    label: String,
    valueText: String,
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 480),
        label = "telemetry_gauge_bar",
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = InkMuted))
            Text(text = valueText, style = MonoSmall.copy(color = color))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(ObsidianCanvas),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(color.copy(alpha = 0.72f), color),
                        ),
                    ),
            )
        }
    }
}

@Composable
fun SparklineChart(
    points: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        if (points.size < 2) return@Canvas
        val min = points.minOrNull() ?: 0f
        val max = points.maxOrNull() ?: 1f
        val span = (max - min).coerceAtLeast(0.01f)
        val stepX = size.width / (points.size - 1)

        val linePath = Path()
        val fillPath = Path()
        points.forEachIndexed { i, v ->
            val x = i * stepX
            val norm = (v - min) / span
            val y = size.height - (norm * size.height * 0.80f + size.height * 0.10f)
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent),
            ),
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 3f, cap = StrokeCap.Round),
        )
        val lastX = (points.size - 1) * stepX
        val lastNorm = (points.last() - min) / span
        val lastY = size.height - (lastNorm * size.height * 0.80f + size.height * 0.10f)
        drawCircle(color = lineColor, radius = 5f, center = Offset(lastX, lastY))
    }
}

@Composable
fun EventTickerStrip(
    event: GameEvent?,
    modifier: Modifier = Modifier,
) {
    if (event == null) return
    val accent = when (event.severity) {
        EventSeverity.INFO -> MaritimeCyan
        EventSeverity.SUCCESS -> SignalEmerald
        EventSeverity.WARNING -> HighwayAmber
        EventSeverity.CRITICAL -> CriticalCoral
    }
    Surface(
        color = SlateSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (event.severity == EventSeverity.CRITICAL || event.severity == EventSeverity.WARNING) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
            }
            Text(
                text = "${event.title}: ",
                style = MaterialTheme.typography.labelLarge.copy(color = accent, fontSize = 12.sp),
                maxLines = 1,
            )
            Text(
                text = event.detail,
                style = MaterialTheme.typography.bodySmall.copy(color = InkWhite),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun StatMetricBox(
    label: String,
    value: String,
    accent: Color = InkWhite,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ElevatedCard)
            .border(1.dp, HairlineBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = InkMuted),
            maxLines = 1,
        )
        Text(
            text = value,
            style = MonoMedium.copy(color = accent),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
