package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DeepOcean
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder

/**
 * Tactile 3D beveled mobile game button with glossy specular sheen and physical press-down depth.
 * Replaces flat SaaS/website rectangular buttons throughout Meridian.
 */
@Composable
fun GameActionButton(
    text: String,
    onClick: () -> Unit,
    accent: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    contentColor: Color = InkDark,
    sublabel: String? = null,
    bevelDepth: Dp = 0.dp,
    cornerRadius: Dp = 10.dp,
    compact: Boolean = false,
    testTagName: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.985f else 1f,
        animationSpec = spring(stiffness = 700f, dampingRatio = 0.8f),
        label = "flat_btn_press",
    )

    val fillColor = when {
        !enabled -> Color(0xFF1E242E)
        pressed -> lerp(accent, Color.Black, 0.14f)
        else -> accent
    }
    val borderColor = if (enabled) accent.copy(alpha = 0.85f) else HairlineBorder
    val effectiveTextColor = if (enabled) contentColor else InkMuted
    val shape = RoundedCornerShape(cornerRadius)
    val pad = if (compact) PaddingValues(horizontal = 12.dp, vertical = 8.dp) else PaddingValues(horizontal = 14.dp, vertical = 10.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minHeight = 48.dp)
            .let { if (testTagName != null) it.testTag(testTagName) else it }
            .clip(shape)
            .background(fillColor)
            .border(1.dp, borderColor, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick,
            )
            .padding(pad),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.drawBehind {
                if (scale < 1f) {
                    drawRect(color = Color.Black.copy(alpha = 0.08f))
                }
            },
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = effectiveTextColor,
                    modifier = Modifier.size(if (compact) 15.dp else 17.dp),
                )
                Spacer(Modifier.width(6.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = text.uppercase(),
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 11.sp else 12.sp,
                    letterSpacing = 0.6.sp,
                    color = effectiveTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (sublabel != null) {
                    Text(
                        text = sublabel,
                        style = MonoSmall.copy(
                            color = effectiveTextColor.copy(alpha = 0.85f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Tactile dark metallic steel game button for secondary actions (Service, Crew Rest, Finance, Repay).
 */
@Composable
fun GameSteelButton(
    text: String,
    onClick: () -> Unit,
    accent: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    sublabel: String? = null,
    bevelDepth: Dp = 0.dp,
    testTagName: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(9.dp)
    val bgColor = when {
        !enabled -> Color(0xFF161B23)
        pressed -> Color(0xFF283140)
        else -> Color(0xFF1F2632)
    }
    val borderColor = if (enabled) accent.copy(alpha = 0.55f) else HairlineBorder
    val labelColor = if (enabled) InkWhite else InkMuted
    val iconColor = if (enabled) accent else InkMuted

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minHeight = 48.dp)
            .let { if (testTagName != null) it.testTag(testTagName) else it }
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = accent),
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = text.uppercase(),
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.6.sp,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (sublabel != null) {
                    Text(
                        text = sublabel,
                        style = MonoSmall.copy(color = if (enabled) accent else InkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Circular cockpit instrument dial for vehicle condition, crew fatigue, or reputation progress.
 */
@Composable
fun RadialArcGauge(
    label: String,
    valueText: String,
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 520),
        label = "radial_gauge_sweep",
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(size)) {
                val strokeW = 5.5.dp.toPx()
                val inset = strokeW / 2f + 1.dp.toPx()
                val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
                drawArc(
                    color = Color(0xFF252D3A),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round),
                )
                drawArc(
                    color = color,
                    startAngle = 135f,
                    sweepAngle = 270f * animatedFraction,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round),
                )
            }
            Text(
                text = valueText,
                style = MonoSmall.copy(color = InkWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                maxLines = 1,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = InkMuted, fontSize = 8.5.sp, letterSpacing = 0.6.sp),
            maxLines = 1,
        )
    }
}

/**
 * Full-bleed edge-to-edge section header divider bar — keeps screens feeling like
 * an integrated game console instead of stacked website cards.
 */
@Composable
fun GameSectionStrip(
    title: String,
    accent: Color,
    trailing: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF141922))
            .drawBehind {
                drawLine(
                    color = Color(0xFF252D3A),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent),
            )
            Text(
                text = title.uppercase(),
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                letterSpacing = 1.sp,
                color = InkWhite,
            )
        }
        if (trailing != null) {
            Text(
                text = trailing,
                style = MonoSmall.copy(color = accent, fontSize = 9.2.sp, fontWeight = FontWeight.Bold),
            )
        }
    }
}

/**
 * Aviation/logistics manifest connector line drawn between origin and destination codes.
 */
@Composable
fun RouteTrackGraphic(
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.height(14.dp)) {
        val cy = size.height / 2f
        val startX = 4.dp.toPx()
        val endX = size.width - 6.dp.toPx()
        val spanStart = startX + 4.dp.toPx()
        val spanEnd = (endX - 4.dp.toPx()).coerceAtLeast(spanStart + 4f)
        drawCircle(color = accent, radius = 2.8.dp.toPx(), center = Offset(startX, cy))
        drawLine(
            color = accent.copy(alpha = 0.45f),
            start = Offset(spanStart, cy),
            end = Offset(spanEnd, cy),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawCircle(color = accent, radius = 2.8.dp.toPx(), center = Offset(endX, cy))
    }
}

/**
 * Crisp illuminated hardware cockpit toggle icon button (used in top bar for Road / Sea / Air).
 */
@Composable
fun HardwareToggleIcon(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val dy by animateDpAsState(if (pressed) 1.5.dp else 0.dp, spring(stiffness = 700f), label = "hw_toggle")
    val shape = RoundedCornerShape(9.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .testTag(testTagName)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .offset(y = dy)
                .clip(shape)
                .background(
                    if (active) {
                        Brush.verticalGradient(
                            listOf(lerp(accent, Color.White, 0.28f), accent, lerp(accent, Color.Black, 0.20f)),
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(Color(0xFF1F2631), Color(0xFF161B23)),
                        )
                    },
                )
                .border(
                    width = 1.dp,
                    color = if (active) Color.White.copy(alpha = 0.55f) else StrongBorder.copy(alpha = 0.6f),
                    shape = shape,
                ),
        ) {
            if (active) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 2.dp)
                        .width(12.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.65f)),
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) InkDark else InkMuted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/**
 * Calm neutral charcoal-graphite surface background inspired by mature fleet simulators.
 */
fun Modifier.gameCockpitBackground(accent: Color): Modifier = this.background(
    Brush.verticalGradient(
        0.0f to lerp(ObsidianCanvas, accent, 0.025f),
        0.28f to ObsidianCanvas,
        1.0f to Color(0xFF0E1218),
    ),
)
