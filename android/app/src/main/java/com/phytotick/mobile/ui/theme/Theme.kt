
package com.phytotick.mobile.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

enum class PhytoThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

val LocalPhytoColors =
    staticCompositionLocalOf {
        LightPhytoColors
    }

private fun createBrandColorScheme(
    colors: PhytoColors,
    darkTheme: Boolean,
): ColorScheme {
    val scheme =
        if (darkTheme) {
            darkColorScheme()
        } else {
            lightColorScheme()
        }

    return scheme.copy(
        primary = colors.primary,
        onPrimary = colors.onPrimary,
        primaryContainer = colors.tint,
        onPrimaryContainer = colors.text,
        secondary = colors.accent,
        onSecondary = colors.background,
        secondaryContainer = colors.surface2,
        onSecondaryContainer = colors.text,
        tertiary = colors.water,
        onTertiary = colors.background,
        tertiaryContainer = colors.waterContainer,
        onTertiaryContainer = colors.water,
        background = colors.background,
        onBackground = colors.text,
        surface = colors.surface,
        onSurface = colors.text,
        surfaceVariant = colors.surface2,
        onSurfaceVariant = colors.textSecondary,
        inverseSurface = colors.text,
        inverseOnSurface = colors.surface,
        inversePrimary = colors.primaryStrong,
        error = colors.danger,
        onError = colors.surface,
        errorContainer = colors.danger.copy(alpha = 0.12f),
        onErrorContainer = colors.danger,
        outline = colors.outlineField,
        outlineVariant = colors.outline,
        surfaceTint = colors.primary,
    )
}

private fun mapDynamicColors(
    base: PhytoColors,
    scheme: ColorScheme,
): PhytoColors =
    base.copy(
        background = scheme.background,
        surface = scheme.surface,
        surface2 = scheme.surfaceVariant,
        outline = scheme.outlineVariant,
        outlineField = scheme.outline,
        text = scheme.onSurface,
        textSecondary = scheme.onSurfaceVariant,
        primary = scheme.primary,
        onPrimary = scheme.onPrimary,
        primaryStrong = scheme.primary,
        thumb = scheme.onPrimary,
        accent = scheme.secondary,
        tint = scheme.primaryContainer,
        navIndicator = scheme.secondaryContainer,
        water = scheme.tertiary,
        waterContainer = scheme.tertiaryContainer,
        danger = scheme.error,
        hero = scheme.surfaceVariant,
        heroCircle = scheme.surface,
    )

@Composable
fun PhytoTickMobileTheme(
    themeMode: PhytoThemeMode = PhytoThemeMode.SYSTEM,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDarkTheme = isSystemInDarkTheme()

    val darkTheme =
        when (themeMode) {
            PhytoThemeMode.SYSTEM -> systemDarkTheme
            PhytoThemeMode.LIGHT -> false
            PhytoThemeMode.DARK -> true
        }

    val baseColors =
        if (darkTheme) {
            DarkPhytoColors
        } else {
            LightPhytoColors
        }

    val context = LocalContext.current

    val dynamicScheme =
        if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        } else {
            null
        }

    val colors =
        dynamicScheme?.let { scheme ->
            mapDynamicColors(baseColors, scheme)
        } ?: baseColors

    val colorScheme =
        dynamicScheme ?: createBrandColorScheme(colors, darkTheme)

    CompositionLocalProvider(
        LocalPhytoColors provides colors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes =
                Shapes(
                    extraSmall = PhytoShapes.field,
                    small = PhytoShapes.field,
                    medium = PhytoShapes.button,
                    large = PhytoShapes.card,
                    extraLarge = PhytoShapes.sheet,
                ),
            content = content,
        )
    }
}
