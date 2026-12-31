package com.example.audio

import androidx.annotation.RawRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald

/**
 * 4 seamless, infinitely loopable musical compositions for Meridian gameplay.
 */
enum class MusicTrack(
    val title: String,
    val subtitle: String,
    val bpm: Double,
    val accent: Color,
) {
    HORIZON_CRUISE(
        title = "Horizon Cruise",
        subtitle = "Warm motorway Rhodes & analog bass",
        bpm = 92.0,
        accent = HighwayAmber,
    ),
    EURO_EXPRESS(
        title = "Euro Express",
        subtitle = "Upbeat logistics marimba & pulse",
        bpm = 108.0,
        accent = SignalEmerald,
    ),
    OCEAN_PASSAGE(
        title = "Ocean Passage",
        subtitle = "Serene maritime pads & glass chimes",
        bpm = 76.0,
        accent = MaritimeCyan,
    ),
    NIGHT_SHIFT(
        title = "Night Shift Cargo",
        subtitle = "Late-night lo-fi cockpit groove",
        bpm = 84.0,
        accent = Color(0xFFB388FF),
    ),
}

/**
 * Dedicated vehicle & world environment ambient soundscapes.
 */
enum class AmbientScene(
    val label: String,
    val detail: String,
    val accent: Color,
) {
    TRUCK_DIESEL(
        label = "Truck Diesel",
        detail = "Heavy Euro-6 V8 engine & turbo spool",
        accent = HighwayAmber,
    ),
    HIGHWAY_TRAFFIC(
        label = "Highway Road",
        detail = "Motorway tire wash, wind & pass-bys",
        accent = Color(0xFF90CAF9),
    ),
    PLANE_INTERIOR(
        label = "Inside Plane",
        detail = "Pressurized cargo cockpit & twin jet hum",
        accent = SignalEmerald,
    ),
    SHIP_ENGINE(
        label = "Ship Engine",
        detail = "Slow-stroke marine diesel hull throb",
        accent = MaritimeCyan,
    ),
    SEA_WAVES(
        label = "Sea & Waves",
        detail = "Rolling ocean swells & maritime surf",
        accent = Color(0xFF4DD0E1),
    ),
}

/**
 * Low-latency Action & Reaction SoundPool sound effects bundled in res/raw/.
 */
enum class GameSfx(
    @param:RawRes val rawResId: Int,
    val label: String,
    val isReaction: Boolean,
) {
    TAP_CLICK(R.raw.sfx_ui_tap, "UI Click", false),
    AIR_BRAKE_DISPATCH(R.raw.sfx_dispatch_horn, "Air Brake Dispatch", false),
    WRENCH_INSTALL(R.raw.sfx_wrench_refit, "Pneumatic Wrench", false),
    PLATE_STAMP(R.raw.sfx_plate_stamp, "Hydraulic Plate Press", false),
    CASH_EARNED(R.raw.sfx_cash_earned, "Payout Chime", true),
    CASH_SPENT(R.raw.sfx_cash_spent, "Treasury Debit", true),
    REACTION_POSITIVE(R.raw.sfx_reaction_positive, "Victory Fanfare", true),
    REACTION_ALERT(R.raw.sfx_reaction_alert, "Cockpit Alert", true),
}
