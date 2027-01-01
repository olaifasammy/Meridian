package com.example.game

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CriticalCoral
import com.example.ui.theme.HighwayAmber
import com.example.ui.theme.MaritimeCyan
import com.example.ui.theme.SignalEmerald

@Immutable
data class CompanyLogoPreset(
    val index: Int,
    val id: String,
    val name: String,
    val subtitle: String,
    val accent: Color,
    @DrawableRes val drawableRes: Int,
)

object CompanyLogoCatalog {
    val presets: List<CompanyLogoPreset> = listOf(
        CompanyLogoPreset(
            index = 0,
            id = "meridian_crest",
            name = "Meridian Crest",
            subtitle = "Gold Compass & Wings",
            accent = HighwayAmber,
            drawableRes = R.drawable.img_company_logo_01_1798761647548,
        ),
        CompanyLogoPreset(
            index = 1,
            id = "maritime_shield",
            name = "Maritime Shield",
            subtitle = "Titanium Anchor & Wave",
            accent = MaritimeCyan,
            drawableRes = R.drawable.img_company_logo_02_1798761648036,
        ),
        CompanyLogoPreset(
            index = 2,
            id = "apex_express",
            name = "Apex Express",
            subtitle = "Carbon Twin Chevrons",
            accent = CriticalCoral,
            drawableRes = R.drawable.img_company_logo_03_1798761663241,
        ),
        CompanyLogoPreset(
            index = 3,
            id = "alpine_haul",
            name = "Alpine Haul",
            subtitle = "Platinum Peaks & Road",
            accent = SignalEmerald,
            drawableRes = R.drawable.img_company_logo_04_1798761663460,
        ),
        CompanyLogoPreset(
            index = 4,
            id = "falcon_aero",
            name = "Falcon Aero",
            subtitle = "Turbine & Steel Wings",
            accent = HighwayAmber,
            drawableRes = R.drawable.img_company_logo_05_1798761663873,
        ),
        CompanyLogoPreset(
            index = 5,
            id = "titan_heavy",
            name = "Titan Heavy",
            subtitle = "Copper Cargo Vault",
            accent = Color(0xFFD98A5F),
            drawableRes = R.drawable.img_company_logo_06_1798761663859,
        ),
        CompanyLogoPreset(
            index = 6,
            id = "nordic_star",
            name = "Nordic Star",
            subtitle = "Sapphire Polar Globe",
            accent = Color(0xFF64B5F6),
            drawableRes = R.drawable.img_company_logo_07_1798761674968,
        ),
        CompanyLogoPreset(
            index = 7,
            id = "iron_rail",
            name = "IronRail Power",
            subtitle = "Forged Drive Wheel",
            accent = HighwayAmber,
            drawableRes = R.drawable.img_company_logo_08_1798761676336,
        ),
        CompanyLogoPreset(
            index = 8,
            id = "cryo_link",
            name = "CryoLink Cold",
            subtitle = "Ice Titanium Shield",
            accent = Color(0xFF81D4FA),
            drawableRes = R.drawable.img_company_logo_09_1798761675242,
        ),
        CompanyLogoPreset(
            index = 9,
            id = "royal_sovereign",
            name = "Royal Sovereign",
            subtitle = "24K Crown & Road Seal",
            accent = Color(0xFFFFD54F),
            drawableRes = R.drawable.img_company_logo_10_1798761675697,
        ),
    )

    fun forIndex(index: Int): CompanyLogoPreset =
        presets[index.coerceIn(0, presets.lastIndex)]
}
