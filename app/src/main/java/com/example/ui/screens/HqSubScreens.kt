package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GameSteelButton
import com.example.ui.components.MeridianAsyncImage
import com.example.ui.components.ShowroomAbyss
import com.example.ui.components.ShowroomElevated
import com.example.ui.components.ShowroomHairline
import com.example.ui.components.ShowroomHairlineStrong
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SpaceGroteskFont

/**
 * Tactile, native-game HQ header, metallic segment switch, illustrated scene banners,
 * full-bleed telemetry bands, and embossed physical metal plates — no SaaS web cards or search bars.
 */
@Composable
internal fun HqSubHeader(
    title: String,
    subtitle: String,
    accent: Color,
    onBack: () -> Unit,
    trailingBadge: (@Composable () -> Unit)? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0E1A2E), Color(0xFF070D19)),
                    ),
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("hq_sub_back"),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFF223450), Color(0xFF121D30))),
                        )
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = InkWhite,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title.uppercase(),
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp,
                    color = InkWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MonoSmall.copy(
                        color = accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (trailingBadge != null) {
                Box(modifier = Modifier.padding(end = 10.dp)) {
                    trailingBadge()
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        0.0f to accent.copy(alpha = 0.2f),
                        0.5f to accent,
                        1.0f to accent.copy(alpha = 0.2f),
                    ),
                ),
        )
    }
}

/**
 * Beveled metallic game segment switch bar (Playrion / Cockpit style) with equal-width or scrollable bays.
 */
@Composable
internal fun GameSegmentBar(
    labels: List<String>,
    selectedIndex: Int,
    accent: Color,
    onSelect: (Int) -> Unit,
    scrollable: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val rowModifier = modifier
        .fillMaxWidth()
        .background(Color(0xFF060B14))
        .let { if (scrollable) it.horizontalScroll(rememberScrollState()) else it }
        .padding(horizontal = 10.dp, vertical = 7.dp)

    Row(
        modifier = rowModifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Box(
                modifier = (if (scrollable) Modifier else Modifier.weight(1f))
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (selected) {
                            Brush.verticalGradient(listOf(accent.copy(alpha = 0.95f), accent.copy(alpha = 0.72f)))
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFF162238), Color(0xFF0D1524)))
                        },
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) Color.White.copy(alpha = 0.5f) else Color(0xFF22334D),
                        shape = RoundedCornerShape(8.dp),
                    )
                    .clickable { onSelect(idx) }
                    .padding(horizontal = 10.dp, vertical = 9.dp)
                    .testTag("hq_tab_$label"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MonoSmall.copy(
                        color = if (selected) InkDark else InkSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.8.sp,
                        letterSpacing = 0.7.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Full-bleed illustrated scene banner matching the Garage/Cockpit aesthetic (GarageHubLanding).
 */
@Composable
internal fun GameHeroSceneBanner(
    @DrawableRes imageRes: Int,
    eyebrow: String,
    title: String,
    subtitle: String,
    accent: Color,
    height: Dp = 148.dp,
    trailing: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
    ) {
        MeridianAsyncImage(
            modelRes = imageRes,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x55050B16),
                        0.45f to Color(0xAA07101F),
                        1.0f to ObsidianCanvas,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(2.dp)
                .background(accent),
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = eyebrow.uppercase(),
                    style = MonoSmall.copy(color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 9.sp, letterSpacing = 0.9.sp),
                    maxLines = 1,
                )
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    letterSpacing = 0.6.sp,
                    color = InkWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MonoSmall.copy(color = InkSecondary, fontSize = 9.5.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(10.dp))
                trailing()
            }
        }
    }
}

/**
 * Full-bleed edge-to-edge cockpit panel band (used under GameSectionStrip, matching GarageDetails).
 */
@Composable
internal fun GameTelemetryBand(
    background: Color = Color(0xFF0A1426),
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(background)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

/**
 * Physical 3D Embossed Metal Registration Plate (EU/GOV blue stripe + aluminum face + rivet bolts).
 */
@Composable
internal fun EmbossedLicensePlate(
    plateText: String,
    isGovRegistered: Boolean,
    regionTag: String = if (isGovRegistered) "GOV" else "TMP",
    compact: Boolean = false,
) {
    val stripeColor = if (isGovRegistered) Color(0xFF1D4ED8) else Color(0xFF475569)
    val plateBg = if (isGovRegistered) Color(0xFFF1F5F9) else Color(0xFFCBD5E1)
    val borderColor = if (isGovRegistered) Color(0xFF0F172A) else Color(0xFF334155)

    Surface(
        shape = RoundedCornerShape(if (compact) 5.dp else 7.dp),
        color = plateBg,
        border = BorderStroke(if (compact) 1.5.dp else 2.dp, borderColor),
        shadowElevation = 3.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(if (compact) 18.dp else 24.dp)
                    .height(if (compact) 26.dp else 34.dp)
                    .background(stripeColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = regionTag,
                    color = Color.White,
                    fontSize = if (compact) 7.sp else 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp,
                )
            }
            Text(
                text = plateText,
                color = Color(0xFF0F172A),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (compact) 12.sp else 15.sp,
                letterSpacing = 1.2.sp,
                maxLines = 1,
                modifier = Modifier.padding(
                    horizontal = if (compact) 8.dp else 12.dp,
                    vertical = if (compact) 3.dp else 5.dp,
                ),
            )
        }
    }
}

@Composable
internal fun MiniHqMetric(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MonoSmall.copy(color = InkMuted, fontSize = 8.sp, letterSpacing = 0.6.sp),
            maxLines = 1,
        )
        Text(
            text = value,
            style = MonoMedium.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun HqLedgerRow(
    label: String,
    value: String,
    valueColor: Color,
    highlighted: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (highlighted) Color(0xFF13243C) else Color(0xFF08101E))
            .border(
                width = if (highlighted) 1.dp else 0.5.dp,
                color = if (highlighted) valueColor.copy(alpha = 0.45f) else ShowroomHairline,
                shape = RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (highlighted) InkWhite else InkSecondary,
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp,
            ),
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MonoSmall.copy(
                color = valueColor,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
            ),
        )
    }
}

@Composable
internal fun HqMeterBar(
    fraction: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(ShowroomAbyss)
            .border(0.5.dp, ShowroomHairline, CircleShape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(color.copy(alpha = 0.65f), color),
                    ),
                ),
        )
    }
}

@Composable
internal fun HqEmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    accent: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f))
                .border(1.2.dp, accent.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
        }
        Text(
            text = title,
            fontFamily = SpaceGroteskFont,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = InkWhite,
            textAlign = TextAlign.Center,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            GameSteelButton(text = actionLabel, accent = accent, onClick = onAction)
        }
    }
}
