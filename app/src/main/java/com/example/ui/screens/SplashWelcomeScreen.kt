package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CompanyLogoCatalog
import com.example.game.MeridianUiState
import com.example.game.WorldCatalog
import com.example.game.formatCompact
import com.example.ui.components.GameActionButton
import com.example.ui.components.GameSteelButton
import com.example.ui.components.MeridianAsyncImage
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
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StrongBorder
import kotlinx.coroutines.delay

/**
 * Full-screen cinematic Splash & Welcome screen.
 * Automatically detects whether the user has an existing saved company or is brand new:
 * - Returning player: shows saved company badge + CONTINUE primary CTA + CREATE NEW COMPANY option.
 * - New player: shows Europe launch brief + CREATE NEW COMPANY modal flow (name + HQ selection).
 */
@Composable
fun SplashWelcomeScreen(
    uiState: MeridianUiState,
    onContinue: () -> Unit,
    onStartNewCompanyWizard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var readyForActions by remember { mutableStateOf(false) }

    // Brief cinematic splash moment before revealing welcome CTAs
    LaunchedEffect(Unit) {
        delay(650L)
        readyForActions = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
    ) {
        // Full-bleed HD Multi-Modal Transport Hero Artwork
        MeridianAsyncImage(
            modelRes = R.drawable.img_splash_transport_1798661466494,
            contentDescription = "Meridian multi-modal transport network",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Cinematic dark gradient overlays for crisp typography legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x88040812),
                        0.28f to Color(0x22040812),
                        0.58f to Color(0x55040812),
                        0.82f to Color(0xE0050A15),
                        1.0f to Color(0xFA040811),
                    ),
                ),
        )

        // Top Branding Wordmark
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 28.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x9911151C))
                    .border(1.dp, SignalEmerald.copy(alpha = 0.55f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    tint = SignalEmerald,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "EUROPE EDITION  •  3× LIVE TIME",
                    style = MonoSmall.copy(
                        color = SignalEmerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        letterSpacing = 1.sp,
                    ),
                )
            }

            Spacer(Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(2.dp, HighwayAmber, CircleShape)
                        .background(Color(0xFF141922)),
                    contentAlignment = Alignment.Center,
                ) {
                    MeridianAsyncImage(
                        modelRes = R.drawable.ic_meridian_icon,
                        contentDescription = "Meridian logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape),
                    )
                }
                Column {
                    Text(
                        text = "MERIDIAN",
                        fontFamily = SpaceGroteskFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        letterSpacing = 3.2.sp,
                        color = InkWhite,
                    )
                    Text(
                        text = "GLOBAL TRANSPORT COMMAND",
                        style = MonoSmall.copy(
                            color = HighwayAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 1.6.sp,
                        ),
                    )
                }
            }
        }

        // Bottom Welcome Panel (Returning Player vs New Player)
        AnimatedVisibility(
            visible = readyForActions,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 }),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 22.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (uiState.hasExistingSave) {
                    // Returning Player Detected!
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xCC0A1426))
                            .border(1.dp, SignalEmerald.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val savedLogo = CompanyLogoCatalog.forIndex(uiState.companyLogoIndex)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF141922))
                                    .border(1.5.dp, savedLogo.accent, CircleShape)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                MeridianAsyncImage(
                                    modelRes = savedLogo.drawableRes,
                                    contentDescription = "${uiState.companyName} logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "WELCOME BACK, CEO",
                                    style = MonoSmall.copy(
                                        color = SignalEmerald,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 1.sp,
                                    ),
                                )
                                Text(
                                    text = uiState.companyName.uppercase(),
                                    fontFamily = SpaceGroteskFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = InkWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "DAY ${uiState.gameDay}",
                                style = MonoMedium.copy(
                                    color = HighwayAmber,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                ),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            WelcomeStat("CASH", "$${formatCompact(uiState.cash)}", SignalEmerald)
                            WelcomeStat("FLEET", "${uiState.fleet.size}", InkWhite)
                            WelcomeStat("EU HUBS", "${uiState.unlockedHubCodes.size}/${WorldCatalog.activeRegionHubs.size}", MaritimeCyan)
                            WelcomeStat("LEVEL", "LV ${uiState.reputationLevel}", HighwayAmber)
                        }
                    }

                    GameActionButton(
                        text = "Continue Company",
                        icon = Icons.Rounded.PlayArrow,
                        accent = SignalEmerald,
                        contentColor = InkDark,
                        testTagName = "welcome_continue_button",
                        onClick = onContinue,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    GameSteelButton(
                        text = "Create New Company",
                        icon = Icons.Rounded.AddBusiness,
                        accent = HighwayAmber,
                        testTagName = "welcome_new_company_button",
                        onClick = onStartNewCompanyWizard,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    // Brand New Player Detected!
                    Text(
                        text = "Launch your logistics empire across real European highways, sea lanes, and air corridors — running continuously in 3× live time.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = InkWhite.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center,
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )

                    Spacer(Modifier.height(4.dp))

                    GameActionButton(
                        text = "Start Guided Setup",
                        icon = Icons.Rounded.AddBusiness,
                        accent = HighwayAmber,
                        contentColor = InkDark,
                        sublabel = "1 FREE HQ • $250K GRANT • +$25K BONUS",
                        testTagName = "welcome_create_first_button",
                        onClick = onStartNewCompanyWizard,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Text(
                    text = "REGION 1 OF 5: EUROPE  •  NORTH AMERICA, AFRICA, MIDDLE EAST & APAC COMING NEXT",
                    style = MonoSmall.copy(
                        color = InkMuted,
                        fontSize = 8.sp,
                        letterSpacing = 0.6.sp,
                    ),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun WelcomeStat(
    label: String,
    value: String,
    accent: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MonoSmall.copy(color = InkMuted, fontSize = 8.5.sp),
        )
        Text(
            text = value,
            style = MonoLarge.copy(color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun HqSelectChip(
    code: String,
    city: String,
    detail: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (selected) HighwayAmber else HairlineBorder
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) HighwayAmber.copy(alpha = 0.16f) else Color(0xAA0A1322))
            .border(if (selected) 1.5.dp else 1.dp, accent, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("hq_select_$code"),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = code,
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (selected) HighwayAmber else InkWhite,
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(HighwayAmber),
                )
            }
        }
        Text(
            text = city,
            style = MaterialTheme.typography.bodySmall.copy(color = InkWhite, fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
            maxLines = 1,
        )
        Text(
            text = detail,
            style = MonoSmall.copy(color = InkSecondary, fontSize = 9.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
