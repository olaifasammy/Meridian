package com.example.ui.components

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.SpaceGroteskFont
import java.util.Locale

private enum class ToastTone {
    SUCCESS,
    WARNING,
    INFO,
}

private fun classifyToast(msg: String): ToastTone {
    val lower = msg.lowercase(Locale.US)
    return when {
        "need $" in lower ||
            "need " in lower ||
            "insufficient" in lower ||
            "cannot" in lower ||
            "requires" in lower ||
            "too low" in lower ||
            "must keep" in lower ||
            "wait until" in lower ||
            "unavailable" in lower ||
            "unlock " in lower ||
            "late" in lower ||
            "breakdown" in lower -> ToastTone.WARNING
        "bonus" in lower ||
            "ready" in lower ||
            "delivered" in lower ||
            "earned" in lower ||
            "opened" in lower ||
            "upgraded" in lower ||
            "complete" in lower ||
            "sold " in lower ||
            "refitted" in lower ||
            "live!" in lower ||
            "hauling" in lower ||
            "repaid" in lower -> ToastTone.SUCCESS
        else -> ToastTone.INFO
    }
}

/**
 * Custom animated floating top tactical toast with spring slide-down, semantic glow border,
 * pulsing indicator, and live auto-dismiss timer bar (replaces default Material Snackbar).
 */
@Composable
fun MeridianFloatingToastHost(
    message: String?,
    onConsume: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeMessage by remember { mutableStateOf<String?>(null) }
    var visible by remember { mutableStateOf(false) }
    val timerProgress = remember { Animatable(1f) }

    LaunchedEffect(message) {
        if (message != null) {
            activeMessage = message
            visible = true
            onConsume()
            timerProgress.snapTo(1f)
            timerProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 3200, easing = LinearEasing),
            )
            visible = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = visible && activeMessage != null,
            enter = slideInVertically(
                initialOffsetY = { -it - 40 },
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
            ) + fadeIn(tween(180)),
            exit = slideOutVertically(
                targetOffsetY = { -it - 40 },
                animationSpec = tween(220, easing = FastOutSlowInEasing),
            ) + fadeOut(tween(180)),
        ) {
            val msg = activeMessage.orEmpty()
            val tone = remember(msg) { classifyToast(msg) }
            val accent = when (tone) {
                ToastTone.SUCCESS -> SignalEmerald
                ToastTone.WARNING -> CriticalCoral
                ToastTone.INFO -> MaritimeCyan
            }
            val icon = when (tone) {
                ToastTone.SUCCESS -> Icons.Rounded.CheckCircle
                ToastTone.WARNING -> Icons.Rounded.WarningAmber
                ToastTone.INFO -> Icons.Rounded.NotificationsActive
            }
            val titleLabel = when (tone) {
                ToastTone.SUCCESS -> "DISPATCH CONFIRMED"
                ToastTone.WARNING -> "ACTION REQUIRED"
                ToastTone.INFO -> "OPS TELEMETRY"
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xF511203B),
                            0.65f to Color(0xF50A1324),
                            1.0f to Color(0xF5080F1D),
                        ),
                    )
                    .border(1.2.dp, accent.copy(alpha = 0.78f), RoundedCornerShape(14.dp))
                    .clickable { visible = false }
                    .testTag("meridian_floating_toast"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f))
                            .border(1.dp, accent.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            LivePulseDot(color = accent, size = 6.dp)
                            Text(
                                text = titleLabel,
                                style = MonoSmall.copy(color = accent, fontWeight = FontWeight.Bold, fontSize = 8.5.sp, letterSpacing = 0.9.sp),
                            )
                        }
                        Text(
                            text = msg,
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = InkWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { visible = false },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss notification", tint = InkMuted, modifier = Modifier.size(16.dp))
                    }
                }
                // Live auto-dismiss countdown strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .background(accent.copy(alpha = 0.16f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(timerProgress.value.coerceIn(0f, 1f))
                            .height(2.5.dp)
                            .background(accent),
                    )
                }
            }
        }
    }
}

/**
 * Animated radar/beacon pulse dot for live 3x telemetry badges and active indicators.
 */
@Composable
fun LivePulseDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
) {
    val infinite = rememberInfiniteTransition(label = "live_pulse_dot")
    val ringScale by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_scale",
    )
    val ringAlpha by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_alpha",
    )

    Canvas(modifier = modifier.size(size * 2f)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val maxR = this.size.minDimension / 2f
        drawCircle(
            color = color.copy(alpha = ringAlpha),
            radius = maxR * ringScale,
            center = center,
        )
        drawCircle(
            color = color,
            radius = (size / 2f).toPx(),
            center = center,
        )
    }
}

/**
 * Smooth bottom-sheet entrance scrim inside Dialog windows using MutableTransitionState.
 */
@Composable
fun AnimatedSheetOverlay(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.BottomCenter,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val visibleState = remember { MutableTransitionState(false).apply { targetState = true } }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas.copy(alpha = 0.88f))
            .clickable(onClick = onDismiss),
        contentAlignment = contentAlignment,
    ) {
        AnimatedVisibility(
            visibleState = visibleState,
            enter = slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f),
            ) + fadeIn(tween(200)),
            exit = slideOutVertically(
                targetOffsetY = { it / 2 },
                animationSpec = tween(180),
            ) + fadeOut(tween(150)),
            content = content,
        )
    }
}

/**
 * Smooth spring scale+fade entrance for centered confirmation & welcome dialogs.
 */
@Composable
fun AnimatedModalCard(
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val visibleState = remember { MutableTransitionState(false).apply { targetState = true } }
    Box(modifier = modifier) {
        AnimatedVisibility(
            visibleState = visibleState,
            enter = scaleIn(
                initialScale = 0.90f,
                animationSpec = spring(dampingRatio = 0.74f, stiffness = 480f),
            ) + fadeIn(tween(180)),
            exit = scaleOut(targetScale = 0.94f) + fadeOut(tween(140)),
            content = content,
        )
    }
}

/**
 * Directional horizontal slide + fade transition helper for AnimatedContent across tabs,
 * wizard steps, and multi-tier garage/hub subviews.
 */
fun <T> directionalSlideTransform(
    orderOf: (T) -> Int,
    durationMs: Int = 260,
): AnimatedContentTransitionScope<T>.() -> ContentTransform = {
    val forward = orderOf(targetState) >= orderOf(initialState)
    if (forward) {
        (slideInHorizontally(
            initialOffsetX = { fullWidth -> (fullWidth * 0.28f).toInt() },
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
        ) + fadeIn(tween(durationMs))) togetherWith (slideOutHorizontally(
            targetOffsetX = { fullWidth -> -(fullWidth * 0.22f).toInt() },
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
        ) + fadeOut(tween(durationMs - 40)))
    } else {
        (slideInHorizontally(
            initialOffsetX = { fullWidth -> -(fullWidth * 0.28f).toInt() },
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
        ) + fadeIn(tween(durationMs))) togetherWith (slideOutHorizontally(
            targetOffsetX = { fullWidth -> (fullWidth * 0.22f).toInt() },
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
        ) + fadeOut(tween(durationMs - 40)))
    }
}
