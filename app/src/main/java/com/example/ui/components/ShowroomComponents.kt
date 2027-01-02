package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.Hub
import com.example.game.formatCompact
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

// Executive graphite showroom surface tokens
val ShowroomAbyss = Color(0xFF12161D)
val ShowroomSurface = Color(0xFF181D25)
val ShowroomElevated = Color(0xFF202733)
val ShowroomHairline = Color(0xFF2A3240)
val ShowroomHairlineStrong = Color(0xFF3B4659)

@Immutable
data class ShowroomSpecItem(
    val label: String,
    val value: String,
    val sub: String,
    val fraction: Float,
    val accent: Color,
    val delta: String? = null,
    val deltaPositive: Boolean = true,
)

/**
 * Architectural softbox cyclorama backdrop for the Dealership hero stage.
 * Renders an overhead studio light cone, radial accent ambient bloom, subtle CAD horizon ticks,
 * and a polished floor reflection seam.
 */
@Composable
fun ShowroomSpotlightBackdrop(
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.78f

        // Base studio depth gradient
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF04070D),
                0.45f to Color(0xFF0A111F),
                0.78f to Color(0xFF1F2631),
                0.80f to Color(0xFF070C15),
                1.0f to ShowroomAbyss,
            ),
        )

        // Overhead studio softbox glow cone
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.085f),
                    accent.copy(alpha = 0.11f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.50f, h * 0.44f),
                radius = w * 0.62f,
            ),
            radius = w * 0.62f,
            center = Offset(w * 0.50f, h * 0.44f),
        )

        // Subtle side rim-light from top-right
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.09f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.85f, h * 0.25f),
                radius = w * 0.42f,
            ),
            radius = w * 0.42f,
            center = Offset(w * 0.85f, h * 0.25f),
        )

        // Hairline architectural floor horizon seam
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    accent.copy(alpha = 0.42f),
                    Color.White.copy(alpha = 0.30f),
                    accent.copy(alpha = 0.42f),
                    Color.Transparent,
                ),
            ),
            start = Offset(0f, horizonY),
            end = Offset(w, horizonY),
            strokeWidth = 1.2f,
        )

        // Subtle floor perspective ticks
        val tickCount = 7
        for (i in 1 until tickCount) {
            val topX = w * (i.toFloat() / tickCount)
            val botX = w * 0.5f + (topX - w * 0.5f) * 1.65f
            drawLine(
                color = Color.White.copy(alpha = 0.045f),
                start = Offset(topX, horizonY),
                end = Offset(botX, h),
                strokeWidth = 1f,
            )
        }
    }
}

/**
 * Sleek studio segmented switch (`TRUCKS` | `TRAILERS`).
 */
@Composable
fun ShowroomModeToggle(
    trailerMode: Boolean,
    spareTrailerCount: Int,
    accent: Color,
    onSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(Color(0xE0141922))
            .border(1.dp, ShowroomHairlineStrong, RoundedCornerShape(100.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val trucksBg by animateColorAsState(
            targetValue = if (!trailerMode) accent else Color.Transparent,
            animationSpec = tween(180),
            label = "mode_trucks_bg",
        )
        val trailersBg by animateColorAsState(
            targetValue = if (trailerMode) SignalEmerald else Color.Transparent,
            animationSpec = tween(180),
            label = "mode_trailers_bg",
        )

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(100.dp))
                .background(trucksBg)
                .clickable { onSelect(false) }
                .padding(horizontal = 13.dp, vertical = 6.dp)
                .testTag("dealer_mode_trucks"),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "TRUCKS",
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                letterSpacing = 0.9.sp,
                color = if (!trailerMode) InkDark else InkSecondary,
                maxLines = 1,
            )
        }

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(100.dp))
                .background(trailersBg)
                .clickable { onSelect(true) }
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("dealer_mode_trailers"),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = "TRAILERS",
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.9.sp,
                    color = if (trailerMode) InkDark else InkSecondary,
                    maxLines = 1,
                )
                if (spareTrailerCount > 0) {
                    Text(
                        text = "$spareTrailerCount",
                        style = MonoSmall.copy(
                            color = if (trailerMode) SignalEmerald else InkDark,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (trailerMode) InkDark else SignalEmerald)
                            .padding(horizontal = 4.5.dp, vertical = 0.5.dp),
                    )
                }
            }
        }
    }
}

/**
 * Minimal frosted glass cash & credit pill for the top bar.
 */
@Composable
fun ShowroomCashBadge(
    cash: Double,
    subLabel: String,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xE0141922))
            .border(1.dp, ShowroomHairlineStrong, RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 4.5.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(5.5.dp)
                    .clip(CircleShape)
                    .background(SignalEmerald),
            )
            Text(
                text = "$${formatCompact(cash)}",
                style = MonoMedium.copy(
                    color = InkWhite,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
        Text(
            text = subLabel,
            style = MonoSmall.copy(
                color = InkMuted,
                fontSize = 8.sp,
                letterSpacing = 0.6.sp,
            ),
            maxLines = 1,
        )
    }
}

/**
 * 4-column editorial automotive spec ticker with razor-thin dividers and animated slim meter bars.
 */
@Composable
fun ShowroomSpecStrip(
    items: List<ShowroomSpecItem>,
    footerText: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ShowroomSurface),
    ) {
        HorizontalDivider(color = ShowroomHairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { idx, spec ->
                val animatedFill by animateFloatAsState(
                    targetValue = spec.fraction.coerceIn(0.06f, 1f),
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 260f),
                    label = "spec_fill_$idx",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = spec.label,
                        style = MonoSmall.copy(
                            color = InkMuted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = spec.value,
                            style = MonoMedium.copy(
                                color = InkWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!spec.delta.isNullOrBlank()) {
                            Text(
                                text = spec.delta,
                                style = MonoSmall.copy(
                                    color = if (spec.deltaPositive) SignalEmerald else Color(0xFFFF7043),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                    Spacer(Modifier.height(1.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(Color(0x1EFFFFFF)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedFill)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(spec.accent),
                        )
                    }
                    Text(
                        text = spec.sub,
                        style = MonoSmall.copy(
                            color = InkMuted.copy(alpha = 0.85f),
                            fontSize = 8.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (idx < items.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(ShowroomHairline),
                    )
                }
            }
        }
        if (!footerText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF080D16))
                    .padding(horizontal = 16.dp, vertical = 3.5.dp),
            ) {
                Text(
                    text = footerText,
                    style = MonoSmall.copy(
                        color = InkMuted,
                        fontSize = 8.5.sp,
                        letterSpacing = 0.9.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        HorizontalDivider(color = ShowroomHairline)
    }
}

/**
 * Refined OEM underline configurator tab.
 */
@Composable
fun ShowroomUnderlineTab(
    label: String,
    active: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    val labelColor by animateColorAsState(
        targetValue = if (active) InkWhite else InkMuted,
        animationSpec = tween(160),
        label = "tab_lbl_$label",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag(testTag),
    ) {
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = SpaceGroteskFont,
            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 0.9.sp,
            color = labelColor,
            maxLines = 1,
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .width(if (active) 28.dp else 0.dp)
                .height(2.5.dp)
                .clip(CircleShape)
                .background(if (active) accent else Color.Transparent),
        )
    }
}

/**
 * Elevated studio configurator card with spotlight visual well, crisp hierarchy, and price tag.
 */
@Composable
fun ShowroomPartCard(
    eyebrow: String,
    title: String,
    metric: String,
    sub: String,
    priceTag: String,
    accent: Color,
    selected: Boolean,
    thumbnailRes: Int? = null,
    thumbnailFit: Boolean = false,
    paintSwatch: Color? = null,
    badgePill: String? = null,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    val borderColor = if (selected) accent else ShowroomHairline
    val bgColor = if (selected) Color(0xFF1F2631) else ShowroomElevated
    val hasVisualWell = thumbnailRes != null || paintSwatch != null

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .width(178.dp)
            .fillMaxHeight()
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top visual spotlight well (for real photos/sprites or metallic paint sample) or sleek accent band
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (hasVisualWell) 0.48f else 0.14f)
                    .background(
                        Brush.verticalGradient(
                            if (thumbnailRes != null) {
                                listOf(Color(0xFF141922), Color(0xFF152236))
                            } else if (paintSwatch != null) {
                                listOf(Color(0xFF0B1320), paintSwatch.copy(alpha = 0.24f))
                            } else {
                                listOf(accent.copy(alpha = if (selected) 0.34f else 0.14f), Color.Transparent)
                            },
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (thumbnailRes != null) {
                    MeridianAsyncImage(
                        modelRes = thumbnailRes,
                        contentDescription = title,
                        contentScale = if (thumbnailFit) ContentScale.Fit else ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (thumbnailFit) 6.dp else 0.dp),
                    )
                    // Gentle bottom vignette blending image into card body
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.72f to Color.Transparent,
                                    1.0f to bgColor.copy(alpha = 0.90f),
                                ),
                            ),
                    )
                } else if (paintSwatch != null) {
                    // Automotive glossy speed-shape paint sample pill
                    Box(
                        modifier = Modifier
                            .width(92.dp)
                            .height(34.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(
                                Brush.linearGradient(
                                    0.0f to paintSwatch.copy(alpha = 0.72f),
                                    0.35f to Color.White.copy(alpha = 0.55f),
                                    0.55f to paintSwatch,
                                    1.0f to Color(0xFF11151C).copy(alpha = 0.85f),
                                ),
                            )
                            .border(
                                1.2.dp,
                                if (selected) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.28f),
                                RoundedCornerShape(100.dp),
                            ),
                    )
                }

                // Top-right selection check or badge pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!badgePill.isNullOrBlank()) {
                        Text(
                            text = badgePill,
                            style = MonoSmall.copy(
                                color = InkDark,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SignalEmerald)
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = InkDark,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }

            // Card typographic specification body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (thumbnailRes != null) 0.52f else 0.86f)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
                    Text(
                        text = eyebrow,
                        style = MonoSmall.copy(
                            color = accent,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = title,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = metric,
                        style = MonoSmall.copy(
                            color = InkSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = sub,
                        color = InkMuted,
                        fontSize = 8.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 6.dp),
                    )
                    Text(
                        text = priceTag,
                        style = MonoSmall.copy(
                            color = if (selected) SignalEmerald else accent,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                if (selected) SignalEmerald.copy(alpha = 0.14f)
                                else Color(0x16FFFFFF),
                            )
                            .padding(horizontal = 5.5.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

/**
 * Flagship pinned glass purchase console with always-accessible Delivery Hub dropdown
 * and dual ORDER / FINANCE studio action buttons.
 */
@Composable
fun ShowroomPurchaseDock(
    ownedHubs: List<Hub>,
    selectedHubCode: String,
    hqHubCode: String,
    hubMetaText: (Hub) -> String,
    onSelectHub: (String) -> Unit,
    hubDropdownTag: String,
    hubItemTag: (Hub) -> String,
    primaryLabel: String,
    primaryAmount: Double,
    primarySub: String,
    primaryAccent: Color,
    primaryEnabled: Boolean,
    primaryTag: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String,
    secondaryAmount: Double,
    secondarySub: String,
    secondaryEnabled: Boolean,
    secondaryTag: String,
    onSecondaryClick: () -> Unit,
    deliveryEyebrow: String = "DELIVER TO",
    rightBadgeText: String = "FREE DELIVERY",
    rightBadgeColor: Color = SignalEmerald,
    onRightBadgeClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var hubMenuOpen by remember { mutableStateOf(false) }
    val selectedHub = ownedHubs.firstOrNull { it.code == selectedHubCode }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF181D25), Color(0xFF0F1319)),
                ),
            )
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = ShowroomHairlineStrong)

        // Inline Delivery Location Bar — always visible without hunting for a tab
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1F2631))
                        .border(1.dp, ShowroomHairlineStrong, RoundedCornerShape(8.dp))
                        .clickable { hubMenuOpen = true }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                        .testTag(hubDropdownTag),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Place,
                        contentDescription = null,
                        tint = SignalEmerald,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = deliveryEyebrow,
                        style = MonoSmall.copy(
                            color = InkMuted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                        ),
                    )
                    Text(
                        text = selectedHub?.let { "${it.code} · ${it.name}" } ?: selectedHubCode,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = InkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Change delivery hub",
                        tint = InkSecondary,
                        modifier = Modifier.size(15.dp),
                    )
                }

                DropdownMenu(
                    expanded = hubMenuOpen,
                    onDismissRequest = { hubMenuOpen = false },
                    modifier = Modifier
                        .background(Color(0xFF181D25))
                        .border(1.dp, ShowroomHairlineStrong, RoundedCornerShape(8.dp)),
                ) {
                    ownedHubs.forEach { hub ->
                        val isSel = hub.code == selectedHubCode
                        DropdownMenuItem(
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${hub.code} · ${hub.name}" + if (hub.code == hqHubCode) " (HQ)" else "",
                                            color = if (isSel) SignalEmerald else InkWhite,
                                            fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = hubMetaText(hub),
                                            color = InkMuted,
                                            fontSize = 10.sp,
                                        )
                                    }
                                    if (isSel) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = SignalEmerald,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            },
                            onClick = {
                                onSelectHub(hub.code)
                                hubMenuOpen = false
                            },
                            modifier = Modifier.testTag(hubItemTag(hub)),
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            val badgeModifier = if (onRightBadgeClick != null) {
                Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onRightBadgeClick)
            } else {
                Modifier.clip(RoundedCornerShape(6.dp))
            }
            Text(
                text = rightBadgeText,
                style = MonoSmall.copy(
                    color = rightBadgeColor,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp,
                ),
                modifier = badgeModifier
                    .background(rightBadgeColor.copy(alpha = 0.12f))
                    .border(1.dp, rightBadgeColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 7.dp, vertical = 4.dp),
            )
        }

        // Dual Action CTAs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Primary solid accent CTA
            Surface(
                onClick = onPrimaryClick,
                enabled = primaryEnabled,
                shape = RoundedCornerShape(12.dp),
                color = if (primaryEnabled) primaryAccent else Color(0xFF1D2430),
                modifier = Modifier
                    .weight(1.18f)
                    .height(50.dp)
                    .testTag(primaryTag),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (primaryEnabled) {
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                                )
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalShipping,
                            contentDescription = null,
                            tint = if (primaryEnabled) InkDark else InkMuted,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "$primaryLabel · $${formatCompact(primaryAmount)}",
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                letterSpacing = 0.4.sp,
                                color = if (primaryEnabled) InkDark else InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = primarySub,
                                style = MonoSmall.copy(
                                    color = if (primaryEnabled) InkDark.copy(alpha = 0.78f) else InkMuted.copy(alpha = 0.7f),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Secondary brushed glass finance button
            Surface(
                onClick = onSecondaryClick,
                enabled = secondaryEnabled,
                shape = RoundedCornerShape(12.dp),
                color = if (secondaryEnabled) Color(0xFF1F2631) else Color(0xFF0C111B),
                border = BorderStroke(
                    1.dp,
                    if (secondaryEnabled) MaritimeCyan.copy(alpha = 0.65f) else ShowroomHairline,
                ),
                modifier = Modifier
                    .weight(0.92f)
                    .height(50.dp)
                    .testTag(secondaryTag),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = if (secondaryEnabled) MaritimeCyan else InkMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                    Text(
                            text = "$secondaryLabel · $${formatCompact(secondaryAmount)}",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = if (secondaryEnabled) InkWhite else InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = secondarySub,
                            style = MonoSmall.copy(
                                color = if (secondaryEnabled) MaritimeCyan else InkMuted.copy(alpha = 0.7f),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Slim single-row live vehicle performance telemetry bar used in the uncrowded configurator layout.
 */
@Composable
fun StudioCompactSpecBar(
    items: List<ShowroomSpecItem>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ShowroomSurface),
    ) {
        HorizontalDivider(color = ShowroomHairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { idx, spec ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = spec.label,
                        style = MonoSmall.copy(
                            color = InkMuted,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = spec.value,
                            style = MonoMedium.copy(
                                color = spec.accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!spec.delta.isNullOrBlank()) {
                            Text(
                                text = spec.delta,
                                style = MonoSmall.copy(
                                    color = if (spec.deltaPositive) SignalEmerald else Color(0xFFFF7043),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
                if (idx < items.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(ShowroomHairline),
                    )
                }
            }
        }
        HorizontalDivider(color = ShowroomHairline)
    }
}

/**
 * Balanced non-scrolling equal-width studio category tabs (4 pillars max — zero tab clutter).
 */
@Composable
fun StudioCategoryTabBar(
    labels: List<String>,
    selectedIdx: Int,
    accent: Color,
    testTagPrefix: String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ShowroomAbyss),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            labels.forEachIndexed { idx, label ->
                val active = idx == selectedIdx
                val labelColor by animateColorAsState(
                    targetValue = if (active) InkWhite else InkMuted,
                    animationSpec = tween(160),
                    label = "studio_tab_$idx",
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { onSelect(idx) }
                        .padding(vertical = 6.dp)
                        .testTag("${testTagPrefix}_$idx"),
                ) {
                    Text(
                        text = label,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 10.5.sp,
                        letterSpacing = 0.7.sp,
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(if (active) 30.dp else 0.dp)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(if (active) accent else Color.Transparent),
                    )
                }
            }
        }
        HorizontalDivider(color = ShowroomHairline)
    }
}

/**
 * Calm segmented sub-category switcher separating Engine / Chassis / Fuel Tank or Trailer / Cabin / Tires.
 */
@Composable
fun StudioSubSectionPills(
    labels: List<String>,
    selectedIdx: Int,
    accent: Color,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF070D17))
            .padding(horizontal = 14.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { idx, label ->
            val selected = idx == selectedIdx
            val pillBg by animateColorAsState(
                targetValue = if (selected) accent.copy(alpha = 0.18f) else Color(0xFF181D25),
                animationSpec = tween(160),
                label = "subpill_bg_$idx",
            )
            Surface(
                onClick = { onSelect(idx) },
                shape = RoundedCornerShape(100.dp),
                color = pillBg,
                border = BorderStroke(
                    1.dp,
                    if (selected) accent.copy(alpha = 0.80f) else ShowroomHairline,
                ),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = label,
                        fontFamily = SpaceGroteskFont,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp,
                        color = if (selected) InkWhite else InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Spacious, non-truncated single-focus list row card for hardware parts, trailers, cabs, tanks, and tires.
 */
@Composable
fun StudioOptionRow(
    eyebrow: String,
    title: String,
    specLine: String,
    priceTag: String,
    accent: Color,
    selected: Boolean,
    enabled: Boolean = true,
    thumbnailRes: Int? = null,
    thumbnailFit: Boolean = false,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    val bgColor = if (selected) Color(0xFF121E32) else ShowroomElevated
    val borderColor = if (selected) accent else ShowroomHairline

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .alpha(if (enabled) 1f else 0.52f)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (thumbnailRes != null) {
                Box(
                    modifier = Modifier
                        .size(width = 64.dp, height = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF070E1A))
                        .border(1.dp, if (selected) accent.copy(alpha = 0.55f) else ShowroomHairline, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    MeridianAsyncImage(
                        modelRes = thumbnailRes,
                        contentDescription = title,
                        contentScale = if (thumbnailFit) ContentScale.Fit else ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (thumbnailFit) 4.dp else 0.dp),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(if (selected) accent else ShowroomHairlineStrong),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = eyebrow,
                    style = MonoSmall.copy(
                        color = accent,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = InkWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = specLine,
                    style = MonoSmall.copy(
                        color = InkSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = priceTag,
                    style = MonoSmall.copy(
                        color = if (selected) SignalEmerald else accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (selected) SignalEmerald.copy(alpha = 0.14f)
                            else Color(0x16FFFFFF),
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

/**
 * Dedicated, uncrowded Automotive Paint Booth + License Plate Registry panel.
 * Separates metallic cab paint swatches cleanly into a 4x2 grid away from tires & hardware.
 */
@Composable
fun StudioPaintAndPlatePanel(
    selectedLiveryIndex: Int,
    brandAccent: Color,
    platePreview: String,
    isGovRegistered: Boolean,
    plateEnabled: Boolean,
    plateSubLabel: String,
    platePriceLabel: String,
    plateTestTag: String,
    onSelectLivery: (Int) -> Unit,
    onPlateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePreset = VEHICLE_LIVERY_DETAILS.getOrElse(selectedLiveryIndex) { VEHICLE_LIVERY_DETAILS.first() }
    val activeAccent = resolveLiveryAccent(selectedLiveryIndex, brandAccent)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Metallic Exterior Paint Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ShowroomElevated)
                .border(1.dp, ShowroomHairline, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = activeAccent,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "CAB EXTERIOR PAINT",
                        style = MonoSmall.copy(
                            color = InkMuted,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.9.sp,
                        ),
                    )
                }
                Text(
                    text = "${activePreset.name} · ${if (activePreset.isFactoryOem) "OEM" else "FREE"}",
                    style = MonoSmall.copy(
                        color = activeAccent,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // 4 x 2 Grid of Large Glossy Paint Pucks
            VEHICLE_LIVERY_DETAILS.chunked(4).forEachIndexed { rowIdx, rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowPresets.forEachIndexed { colIdx, preset ->
                        val idx = rowIdx * 4 + colIdx
                        val selected = selectedLiveryIndex == idx
                        val shortName = when {
                            preset.isFactoryOem -> "Factory"
                            else -> preset.name.substringAfterLast(' ')
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0xFF17253B) else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (selected) resolveLiveryAccent(idx, brandAccent).copy(alpha = 0.85f) else Color.Transparent,
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable { onSelectLivery(idx) }
                                .padding(vertical = 6.dp)
                                .testTag("paint_booth_swatch_$idx"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            0.0f to preset.paintColor.copy(alpha = 0.84f),
                                            0.32f to Color.White.copy(alpha = 0.56f),
                                            0.58f to preset.paintColor,
                                            1.0f to Color(0xFF04070D),
                                        ),
                                    )
                                    .border(
                                        width = if (selected) 2.2.dp else 1.dp,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.28f),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (preset.isFactoryOem) {
                                    Text(
                                        text = "OEM",
                                        style = MonoSmall.copy(
                                            color = InkWhite,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        ),
                                    )
                                }
                            }
                            Text(
                                text = shortName,
                                style = MonoSmall.copy(
                                    color = if (selected) InkWhite else InkSecondary,
                                    fontSize = 9.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // 2. Clean License Plate Section (Separated from Paint Swatches)
        Surface(
            onClick = onPlateClick,
            enabled = plateEnabled,
            shape = RoundedCornerShape(14.dp),
            color = ShowroomElevated,
            border = BorderStroke(1.dp, ShowroomHairline),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .alpha(if (plateEnabled) 1f else 0.55f)
                .testTag(plateTestTag),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = Color(0xFFF3F6FA),
                        border = BorderStroke(1.2.dp, Color(0xFF0F172A)),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(22.dp)
                                    .background(if (isGovRegistered) Color(0xFF1D4ED8) else Color(0xFFD97706)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (isGovRegistered) "EU" else "TR",
                                    color = Color.White,
                                    fontSize = 6.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Text(
                                text = platePreview,
                                color = Color(0xFF0F172A),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (isGovRegistered) "GOV REGISTERED PLATE" else "TRANSIT PLATE REGISTRY",
                            style = MonoSmall.copy(
                                color = InkWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = plateSubLabel,
                            style = MonoSmall.copy(color = InkMuted, fontSize = 9.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    text = platePriceLabel,
                    style = MonoSmall.copy(
                        color = HighwayAmber,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(HighwayAmber.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

