package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.GameSfx
import com.example.audio.MeridianAudioManager
import com.example.game.VehiclePhysics
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkWhite
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SpaceGroteskFont

/**
 * Tactile modal License Plate Stamping console (avoids placing web-style text fields inline on game screens).
 */
@Composable
fun PlateStampDialog(
    initialPlate: String,
    autoPlate: String,
    feeNote: String,
    onApply: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf(initialPlate) }
    val preview = VehiclePhysics.normalizePlate(draft).ifBlank { autoPlate }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ObsidianCanvas,
            border = BorderStroke(1.5.dp, HighwayAmber.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Badge, contentDescription = null, tint = HighwayAmber)
                    Column {
                        Text(
                            "STAMP REGISTRATION PLATE",
                            fontFamily = SpaceGroteskFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = InkWhite,
                        )
                        Text(
                            feeNote,
                            style = MonoSmall.copy(color = InkMuted, fontSize = 9.5.sp),
                        )
                    }
                }

                // Live 3D Metal EU Plate Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateSurface, RoundedCornerShape(12.dp))
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF3F6FA),
                        border = BorderStroke(2.dp, Color(0xFF0F172A)),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(40.dp)
                                    .background(Color(0xFF1D4ED8)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("EU", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Text(
                                text = preview,
                                color = Color(0xFF0F172A),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                letterSpacing = 1.6.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = VehiclePhysics.normalizePlate(it) },
                    singleLine = true,
                    label = { Text("Plate Tag (max 12 chars)") },
                    placeholder = { Text(autoPlate) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighwayAmber,
                        unfocusedBorderColor = HairlineBorder,
                        focusedLabelColor = HighwayAmber,
                        unfocusedLabelColor = InkMuted,
                        focusedTextColor = InkWhite,
                        unfocusedTextColor = InkWhite,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plate_stamp_input"),
                )

                Text(
                    "Temporary transit plate until official registration & permits are issued in the Government Center.",
                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary, fontSize = 10.5.sp),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GameSteelButton(
                        text = "Auto-Tag",
                        accent = InkSecondary,
                        onClick = { draft = autoPlate },
                        modifier = Modifier.weight(0.45f),
                    )
                    GameActionButton(
                        text = "Stamp Plate",
                        accent = HighwayAmber,
                        contentColor = InkDark,
                        testTagName = "confirm_stamp_plate",
                        onClick = {
                            MeridianAudioManager.playSfx(GameSfx.PLATE_STAMP)
                            onApply(preview)
                        },
                        modifier = Modifier.weight(0.55f),
                    )
                }
            }
        }
    }
}
