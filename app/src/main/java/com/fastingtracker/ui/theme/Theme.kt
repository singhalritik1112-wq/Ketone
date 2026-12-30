package com.fastingtracker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.fastingtracker.domain.model.AppTheme

private val NeutralLightColorScheme = lightColorScheme(
    primary = NeutralLightPrimary,
    onPrimary = NeutralLightOnPrimary,
    primaryContainer = NeutralLightPrimaryContainer,
    onPrimaryContainer = NeutralLightOnPrimaryContainer,
    secondary = NeutralLightSecondary,
    onSecondary = NeutralLightOnSecondary,
    secondaryContainer = NeutralLightSecondaryContainer,
    onSecondaryContainer = NeutralLightOnSecondaryContainer,
    tertiary = NeutralLightTertiary,
    onTertiary = NeutralLightOnTertiary,
    tertiaryContainer = NeutralLightTertiaryContainer,
    onTertiaryContainer = NeutralLightOnTertiaryContainer,
    error = DangerLight,
    onError = Color.White,
    errorContainer = DangerContainerLight,
    onErrorContainer = OnDangerContainerLight,
    background = NeutralLightBackground,
    onBackground = NeutralLightOnBackground,
    surface = NeutralLightBackground,
    onSurface = NeutralLightOnBackground,
    surfaceVariant = NeutralLightSurfaceContainerHigh,
    onSurfaceVariant = NeutralLightOnSurfaceVariant,
    surfaceContainerLowest = NeutralLightCard,
    surfaceContainerLow = NeutralLightCard,
    surfaceContainer = NeutralLightSurfaceContainer,
    surfaceContainerHigh = NeutralLightSurfaceContainerHigh,
    surfaceContainerHighest = NeutralLightSurfaceContainerHighest,
    outline = NeutralLightOutline,
    outlineVariant = NeutralLightOutlineVariant
)

private val NeutralDarkColorScheme = darkColorScheme(
    primary = NeutralDarkPrimary,
    onPrimary = NeutralDarkOnPrimary,
    primaryContainer = NeutralDarkPrimaryContainer,
    onPrimaryContainer = NeutralDarkOnPrimaryContainer,
    secondary = NeutralDarkSecondary,
    onSecondary = NeutralDarkOnSecondary,
    secondaryContainer = NeutralDarkSecondaryContainer,
    onSecondaryContainer = NeutralDarkOnSecondaryContainer,
    tertiary = NeutralDarkTertiary,
    onTertiary = NeutralDarkOnTertiary,
    tertiaryContainer = NeutralDarkTertiaryContainer,
    onTertiaryContainer = NeutralDarkOnTertiaryContainer,
    error = DangerDark,
    onError = Color(0xFF2D0D0A),
    errorContainer = DangerContainerDark,
    onErrorContainer = OnDangerContainerDark,
    background = NeutralDarkBackground,
    onBackground = NeutralDarkOnBackground,
    surface = NeutralDarkBackground,
    onSurface = NeutralDarkOnBackground,
    surfaceVariant = NeutralDarkSurfaceContainerHigh,
    onSurfaceVariant = NeutralDarkOnSurfaceVariant,
    surfaceContainerLowest = NeutralDarkCard,
    surfaceContainerLow = NeutralDarkCard,
    surfaceContainer = NeutralDarkSurfaceContainer,
    surfaceContainerHigh = NeutralDarkSurfaceContainerHigh,
    surfaceContainerHighest = NeutralDarkSurfaceContainerHighest,
    outline = NeutralDarkOutline,
    outlineVariant = NeutralDarkOutlineVariant
)

private fun contrastingOn(color: Color): Color =
    if (color.luminance() > 0.5f) Color(0xFF111113) else Color.White

@Composable
fun FastingTrackerTheme(
    appTheme: AppTheme = AppTheme.SYSTEM,
    customPalette: CustomColorPalette = CustomColorPalette(),
    content: @Composable () -> Unit
) {
    val darkTheme = when (appTheme) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    // Dynamic Color is intentionally disabled so the built-in palette is always used.
    val baseScheme = if (darkTheme) NeutralDarkColorScheme else NeutralLightColorScheme
    val baseExtended = if (darkTheme) DarkFastingColors else LightFastingColors

    val palettePrimary = customPalette.primaryHex?.let(::parseHexColor)
    val paletteSecondary = customPalette.secondaryHex?.let(::parseHexColor)
    val paletteBackground = customPalette.backgroundHex?.let(::parseHexColor)
    val paletteBottomBar = customPalette.bottomBarHex?.let(::parseHexColor)
    val paletteCard = customPalette.cardHex?.let(::parseHexColor)

    val activePrimary = palettePrimary ?: baseScheme.primary
    val activeSecondary = paletteSecondary ?: baseScheme.secondary
    val activeBackground = paletteBackground ?: baseScheme.background
    val activeOnBackground =
        if (paletteBackground != null) contrastingOn(activeBackground) else baseScheme.onBackground
    val activeCard = paletteCard ?: baseScheme.surfaceContainerLow

    val activePrimaryContainer = if (palettePrimary != null) {
        if (darkTheme) lerp(activeBackground, activePrimary, 0.22f)
        else lerp(Color.White, activePrimary, 0.14f)
    } else {
        baseScheme.primaryContainer
    }
    val activeOnPrimaryContainer =
        if (palettePrimary != null) contrastingOn(activePrimaryContainer) else baseScheme.onPrimaryContainer

    val activeSecondaryContainer = if (paletteSecondary != null) {
        if (darkTheme) lerp(activeBackground, activeSecondary, 0.22f)
        else lerp(Color.White, activeSecondary, 0.14f)
    } else {
        baseScheme.secondaryContainer
    }
    val activeOnSecondaryContainer =
        if (paletteSecondary != null) contrastingOn(activeSecondaryContainer) else baseScheme.onSecondaryContainer

    val colorScheme = baseScheme.copy(
        primary = activePrimary,
        onPrimary = if (palettePrimary != null) contrastingOn(activePrimary) else baseScheme.onPrimary,
        primaryContainer = activePrimaryContainer,
        onPrimaryContainer = activeOnPrimaryContainer,
        secondary = activeSecondary,
        onSecondary = if (paletteSecondary != null) contrastingOn(activeSecondary) else baseScheme.onSecondary,
        secondaryContainer = activeSecondaryContainer,
        onSecondaryContainer = activeOnSecondaryContainer,
        background = activeBackground,
        onBackground = activeOnBackground,
        surface = activeBackground,
        onSurface = activeOnBackground,
        onSurfaceVariant = if (paletteBackground != null) {
            lerp(activeOnBackground, activeBackground, 0.35f)
        } else {
            baseScheme.onSurfaceVariant
        },
        surfaceContainerLowest = activeCard,
        surfaceContainerLow = activeCard
    )

    val fastGradientEnd = lerp(
        activePrimary,
        contrastingOn(activePrimary),
        if (darkTheme) 0.28f else 0.23f
    )
    val eatGradientEnd = lerp(
        activeSecondary,
        contrastingOn(activeSecondary),
        if (darkTheme) 0.35f else 0.30f
    )
    val softBgAlpha = if (darkTheme) 0.16f else 0.10f
    val heatmapBase = baseExtended.heatmap0
    val extendedColors = baseExtended.copy(
        bottomBar = paletteBottomBar ?: baseExtended.bottomBar,
        fastGradientStart = if (palettePrimary != null) activePrimary else baseExtended.fastGradientStart,
        fastGradientEnd = if (palettePrimary != null) fastGradientEnd else baseExtended.fastGradientEnd,
        fastSoftBg = if (palettePrimary != null) activePrimary.copy(alpha = softBgAlpha) else baseExtended.fastSoftBg,
        eatGradientStart = if (paletteSecondary != null) activeSecondary else baseExtended.eatGradientStart,
        eatGradientEnd = if (paletteSecondary != null) eatGradientEnd else baseExtended.eatGradientEnd,
        eatSoftBg = if (paletteSecondary != null) activeSecondary.copy(alpha = softBgAlpha) else baseExtended.eatSoftBg,
        heatmap1 = if (palettePrimary != null) lerp(heatmapBase, activePrimary, 0.30f) else baseExtended.heatmap1,
        heatmap2 = if (palettePrimary != null) lerp(heatmapBase, activePrimary, 0.62f) else baseExtended.heatmap2,
        heatmap3 = if (palettePrimary != null) activePrimary else baseExtended.heatmap3
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalFastingColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
