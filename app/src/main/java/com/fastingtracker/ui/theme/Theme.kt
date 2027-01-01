package com.fastingtracker.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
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
    theme: AppTheme = AppTheme.SYSTEM,
    studioConfig: ThemeStudioConfig = ThemeStudioConfig(),
    content: @Composable () -> Unit
) {
    val extraDark = studioConfig.extraDarkEnabled
    val darkTheme = extraDark || when (theme) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    val context = LocalContext.current
    val dynamicEnabled = studioConfig.dynamicColorEnabled &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val dynamicScheme = remember(context, darkTheme, dynamicEnabled) {
        if (dynamicEnabled) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            null
        }
    }

    val baseScheme = if (darkTheme) NeutralDarkColorScheme else NeutralLightColorScheme
    val baseExtended = if (darkTheme) DarkFastingColors else LightFastingColors

    val resolved = remember(darkTheme, studioConfig, dynamicScheme) {
        if (dynamicScheme != null) {
            if (extraDark) {
                ResolvedThemeColors(
                    accent = dynamicScheme.primary,
                    background = Color(0xFF000000),
                    bottomBar = Color(0xFF0D0D11),
                    card = Color(0xFF0B0B0E),
                    bento = Color(0xFF111115),
                    pill = Color(0xFF141419),
                    mainText = Color(0xFFF5F5F7),
                    cardHeaderText = Color(0xFFF5F5F7),
                    suggestionText = Color(0xFF9E9EA8),
                    ringTrack = Color(0xFF1E1E24),
                    ringColor = dynamicScheme.primary,
                    border = Color(0xFF2A2A32),
                    bentoText = Color(0xFFF5F5F7),
                    buttonText = contrastingOn(dynamicScheme.primary),
                    segmentedActiveText = contrastingOn(dynamicScheme.primary),
                    segmentedInactiveText = Color(0xFFF5F5F7),
                    pillText = Color(0xFFF5F5F7),
                    bigButton = dynamicScheme.primary,
                    segmentedActive = dynamicScheme.primary,
                    segmentedInactive = Color(0xFF1E1E24),
                    switchActiveTrack = dynamicScheme.primary,
                    switchInactiveTrack = Color(0xFF24242C),
                    switchKnob = Color(0xFFD4D4DC),
                    bottomBarActiveIcon = dynamicScheme.primary,
                    bottomBarInactiveIcon = Color(0xFF9E9EA8),
                    fastingWindowBar = dynamicScheme.primary,
                    eatingWindowBar = Color(0xFF3A3A3C),
                    primaryButton = dynamicScheme.primary,
                    primaryButtonText = contrastingOn(dynamicScheme.primary),
                    secondaryButton = Color.Transparent,
                    secondaryButtonText = Color(0xFFF5F5F7)
                )
            } else {
                ResolvedThemeColors(
                    accent = dynamicScheme.primary,
                    background = dynamicScheme.background,
                    bottomBar = dynamicScheme.surfaceContainer,
                    card = dynamicScheme.surfaceContainerLow,
                    bento = dynamicScheme.surfaceContainerLow,
                    pill = dynamicScheme.surfaceContainerHigh,
                    mainText = dynamicScheme.onSurface,
                    cardHeaderText = dynamicScheme.onSurface,
                    suggestionText = dynamicScheme.onSurfaceVariant,
                    ringTrack = dynamicScheme.surfaceVariant,
                    ringColor = dynamicScheme.primary,
                    border = dynamicScheme.outlineVariant,
                    bentoText = dynamicScheme.onSurface,
                    buttonText = contrastingOn(dynamicScheme.primary),
                    segmentedActiveText = contrastingOn(dynamicScheme.primary),
                    segmentedInactiveText = dynamicScheme.onSurface,
                    pillText = dynamicScheme.onSurface,
                    bigButton = dynamicScheme.primary,
                    segmentedActive = dynamicScheme.primary,
                    segmentedInactive = dynamicScheme.surfaceContainerHigh,
                    switchActiveTrack = dynamicScheme.primary,
                    switchInactiveTrack = if (darkTheme) Color(0xFF34343C) else Color(0xFFD4D4DA),
                    switchKnob = if (darkTheme) Color(0xFFD4D4DC) else Color.White,
                    bottomBarActiveIcon = dynamicScheme.primary,
                    bottomBarInactiveIcon = dynamicScheme.onSurfaceVariant,
                    fastingWindowBar = dynamicScheme.primary,
                    eatingWindowBar = if (darkTheme) Color(0xFF48484A) else Color(0xFFC7C7CC),
                    primaryButton = dynamicScheme.primary,
                    primaryButtonText = contrastingOn(dynamicScheme.primary),
                    secondaryButton = Color.Transparent,
                    secondaryButtonText = dynamicScheme.onSurface
                )
            }
        } else {
            resolveThemeColors(darkTheme, studioConfig)
        }
    }

    val colorScheme = remember(dynamicScheme, extraDark, darkTheme, resolved, baseScheme) {
        if (dynamicScheme != null) {
        if (extraDark) {
            dynamicScheme.copy(
                background = Color(0xFF000000),
                onBackground = resolved.mainText,
                surface = Color(0xFF000000),
                onSurface = resolved.mainText,
                surfaceVariant = resolved.pill,
                onSurfaceVariant = resolved.suggestionText,
                surfaceContainerLowest = resolved.card,
                surfaceContainerLow = resolved.card,
                surfaceContainer = resolved.bento,
                surfaceContainerHigh = resolved.pill,
                surfaceContainerHighest = resolved.pill,
                outline = resolved.border,
                outlineVariant = resolved.border
            )
        } else {
            dynamicScheme
        }
    } else {
        val accent = resolved.accent
        val contrast = contrastingOn(accent)
        val primaryContainer = if (darkTheme) {
            lerp(resolved.background, accent, 0.22f)
        } else {
            lerp(Color.White, accent, 0.14f)
        }
        val onPrimaryContainer = contrastingOn(primaryContainer)
        val secondary = lerp(resolved.mainText, resolved.background, 0.25f)
        val tertiary = lerp(resolved.mainText, resolved.background, 0.45f)
        baseScheme.copy(
            primary = accent,
            onPrimary = contrast,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = contrastingOn(secondary),
            secondaryContainer = primaryContainer,
            onSecondaryContainer = onPrimaryContainer,
            tertiary = tertiary,
            onTertiary = contrastingOn(tertiary),
            tertiaryContainer = primaryContainer,
            onTertiaryContainer = onPrimaryContainer,
            background = resolved.background,
            onBackground = resolved.mainText,
            surface = resolved.background,
            onSurface = resolved.mainText,
            surfaceVariant = resolved.pill,
            onSurfaceVariant = resolved.suggestionText,
            surfaceContainerLowest = resolved.card,
            surfaceContainerLow = resolved.card,
            surfaceContainer = resolved.bento,
            surfaceContainerHigh = resolved.pill,
            surfaceContainerHighest = resolved.pill,
            outline = resolved.border,
            outlineVariant = resolved.border
        )
    }
    }

    val extendedColors = remember(dynamicScheme, darkTheme, resolved, baseExtended) {
        if (dynamicScheme != null) {
        val heatBase = resolved.pill
        FastingExtendedColors(
            fastGradientStart = dynamicScheme.primary,
            fastGradientEnd = dynamicScheme.tertiary,
            fastSoftBg = dynamicScheme.primary.copy(alpha = 0.12f),
            eatGradientStart = dynamicScheme.secondary,
            eatGradientEnd = dynamicScheme.tertiary,
            eatSoftBg = dynamicScheme.secondary.copy(alpha = 0.12f),
            ringTrack = resolved.ringTrack,
            cardBorder = resolved.border,
            heatmap0 = heatBase,
            heatmap1 = lerp(heatBase, dynamicScheme.primary, 0.30f),
            heatmap2 = lerp(heatBase, dynamicScheme.primary, 0.62f),
            heatmap3 = dynamicScheme.primary,
            bottomBar = resolved.bottomBar,
            bentoSurface = resolved.bento,
            pillSurface = resolved.pill
        )
    } else {
        val accent = resolved.accent
        val contrast = contrastingOn(accent)
        val heatBase = baseExtended.heatmap0
        baseExtended.copy(
            fastGradientStart = accent,
            fastGradientEnd = lerp(accent, contrast, if (darkTheme) 0.28f else 0.23f),
            fastSoftBg = accent.copy(alpha = if (darkTheme) 0.16f else 0.10f),
            eatGradientStart = lerp(accent, contrast, if (darkTheme) 0.18f else 0.14f),
            eatGradientEnd = lerp(accent, contrast, if (darkTheme) 0.42f else 0.38f),
            eatSoftBg = accent.copy(alpha = if (darkTheme) 0.14f else 0.08f),
            ringTrack = resolved.ringTrack,
            cardBorder = resolved.border,
            heatmap0 = heatBase,
            heatmap1 = lerp(heatBase, accent, 0.30f),
            heatmap2 = lerp(heatBase, accent, 0.62f),
            heatmap3 = accent,
            bottomBar = resolved.bottomBar,
            bentoSurface = resolved.bento,
            pillSurface = resolved.pill
        )
    }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalFastingColors provides extendedColors,
        LocalThemeStudioConfig provides studioConfig,
        LocalResolvedThemeColors provides resolved
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
