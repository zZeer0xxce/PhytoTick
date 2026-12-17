
package com.phytotick.mobile.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class PhytoColors(
    val background: Color,
    val surface: Color,
    val surface2: Color,
    val outline: Color,
    val outlineField: Color,
    val text: Color,
    val textSecondary: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryStrong: Color,
    val thumb: Color,
    val accent: Color,
    val tint: Color,
    val navIndicator: Color,
    val water: Color,
    val waterContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val hero: Color,
    val heroCircle: Color,
)

val LightPhytoColors =
    PhytoColors(
        background = Color(0xFFFFFBF3),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFFFF8E9),
        outline = Color(0xFFE5DFD3),
        outlineField = Color(0xFF7F8A72),
        text = Color(0xFF303B2C),
        textSecondary = Color(0xFF5F6657),
        primary = Color(0xFF8C9D76),
        onPrimary = Color(0xFF243020),
        primaryStrong = Color(0xFF6F8660),
        thumb = Color(0xFFFFFFFF),
        accent = Color(0xFF4A6B41),
        tint = Color(0xFFEAEFDF),
        navIndicator = Color(0xFFD5DEC6),
        water = Color(0xFF2F6B64),
        waterContainer = Color(0xFFDDEFEA),
        warning = Color(0xFF7A5B14),
        warningContainer = Color(0xFFF7EBCB),
        danger = Color(0xFFA5503F),
        hero = Color(0xFFF3ECD8),
        heroCircle = Color(0xFFFFFBF3),
    )

val DarkPhytoColors =
    PhytoColors(
        background = Color(0xFF1C2318),
        surface = Color(0xFF243020),
        surface2 = Color(0xFF2E3B29),
        outline = Color(0xFF3A4A35),
        outlineField = Color(0xFF728A69),
        text = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFA8B49C),
        primary = Color(0xFF3D5C33),
        onPrimary = Color(0xFFFFFFFF),
        primaryStrong = Color(0xFF8C9D76),
        thumb = Color(0xFF1C2318),
        accent = Color(0xFFC3D6AA),
        tint = Color(0xFF2B3D27),
        navIndicator = Color(0xFF3D5C33),
        water = Color(0xFF7FC4BA),
        waterContainer = Color(0xFF27413C),
        warning = Color(0xFFE0C27A),
        warningContainer = Color(0xFF41392A),
        danger = Color(0xFFE39A8A),
        hero = Color(0xFF243020),
        heroCircle = Color(0xFF2E4128),
    )
