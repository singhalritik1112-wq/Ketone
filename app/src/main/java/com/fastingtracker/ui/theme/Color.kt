package com.fastingtracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Neutral Monochromatic — Light Palette
val NeutralLightBackground = Color(0xFFF0F1F3)
val NeutralLightOnBackground = Color(0xFF111113)
val NeutralLightCard = Color(0xFFFFFFFF)
val NeutralLightSurfaceContainer = Color(0xFFE4E4E7)
val NeutralLightSurfaceContainerHigh = Color(0xFFDCDCE0)
val NeutralLightSurfaceContainerHighest = Color(0xFFD1D1D6)
val NeutralLightOnSurfaceVariant = Color(0xFF636369)
val NeutralLightOutline = Color(0xFFB8B8BF)
val NeutralLightOutlineVariant = Color(0xFFDFDFE4)

val NeutralLightPrimary = Color(0xFF000000)
val NeutralLightOnPrimary = Color(0xFFFFFFFF)
val NeutralLightPrimaryContainer = Color(0xFFE0E0E5)
val NeutralLightOnPrimaryContainer = Color(0xFF000000)
val NeutralLightSecondary = Color(0xFF3A3A40)
val NeutralLightOnSecondary = Color(0xFFFFFFFF)
val NeutralLightSecondaryContainer = Color(0xFFE4E4E8)
val NeutralLightOnSecondaryContainer = Color(0xFF18181B)
val NeutralLightTertiary = Color(0xFF52525B)
val NeutralLightOnTertiary = Color(0xFFFFFFFF)
val NeutralLightTertiaryContainer = Color(0xFFE4E4E8)
val NeutralLightOnTertiaryContainer = Color(0xFF18181B)

// Neutral Monochromatic — Dark Palette
val NeutralDarkBackground = Color(0xFF0E0E10)
val NeutralDarkOnBackground = Color(0xFFF4F4F6)
val NeutralDarkCard = Color(0xFF18181B)
val NeutralDarkSurfaceContainer = Color(0xFF222226)
val NeutralDarkSurfaceContainerHigh = Color(0xFF2A2A2F)
val NeutralDarkSurfaceContainerHighest = Color(0xFF34343B)
val NeutralDarkOnSurfaceVariant = Color(0xFF9E9EA8)
val NeutralDarkOutline = Color(0xFF46464F)
val NeutralDarkOutlineVariant = Color(0xFF2B2B31)

val NeutralDarkPrimary = Color(0xFFFFFFFF)
val NeutralDarkOnPrimary = Color(0xFF000000)
val NeutralDarkPrimaryContainer = Color(0xFF2E2E34)
val NeutralDarkOnPrimaryContainer = Color(0xFFFFFFFF)
val NeutralDarkSecondary = Color(0xFFC4C4CC)
val NeutralDarkOnSecondary = Color(0xFF111113)
val NeutralDarkSecondaryContainer = Color(0xFF26262C)
val NeutralDarkOnSecondaryContainer = Color(0xFFE8E8EC)
val NeutralDarkTertiary = Color(0xFFA1A1AA)
val NeutralDarkOnTertiary = Color(0xFF111113)
val NeutralDarkTertiaryContainer = Color(0xFF26262C)
val NeutralDarkOnTertiaryContainer = Color(0xFFE8E8EC)

// Semantic red strictly for destructive/error actions
val DangerLight = Color(0xFFD32F2F)
val DangerDark = Color(0xFFEF5350)
val DangerContainerLight = Color(0xFFE4E4E7)
val OnDangerContainerLight = Color(0xFF111113)
val DangerContainerDark = Color(0xFF2A2A2F)
val OnDangerContainerDark = Color(0xFFF4F4F6)

@Immutable
data class FastingExtendedColors(
    val fastGradientStart: Color,
    val fastGradientEnd: Color,
    val fastSoftBg: Color,
    val eatGradientStart: Color,
    val eatGradientEnd: Color,
    val eatSoftBg: Color,
    val ringTrack: Color,
    val cardBorder: Color,
    val heatmap0: Color,
    val heatmap1: Color,
    val heatmap2: Color,
    val heatmap3: Color,
    val bottomBar: Color,
    val bentoSurface: Color,
    val pillSurface: Color
)

val LightFastingColors = FastingExtendedColors(
    fastGradientStart = Color(0xFF000000),
    fastGradientEnd = Color(0xFF3A3A40),
    fastSoftBg = Color(0x14000000),
    eatGradientStart = Color(0xFF52525B),
    eatGradientEnd = Color(0xFF8E8E98),
    eatSoftBg = Color(0x14000000),
    ringTrack = Color(0xFFDFDFE4),
    cardBorder = Color(0xFFE2E2E7),
    heatmap0 = Color(0xFFE4E4E7),
    heatmap1 = Color(0xFFB4B4BC),
    heatmap2 = Color(0xFF63636B),
    heatmap3 = Color(0xFF000000),
    bottomBar = Color(0xFFE7E8EA),
    bentoSurface = Color(0xFFFFFFFF),
    pillSurface = Color(0xFFFFFFFF)
)

val DarkFastingColors = FastingExtendedColors(
    fastGradientStart = Color(0xFFFFFFFF),
    fastGradientEnd = Color(0xFFB8B8C0),
    fastSoftBg = Color(0x1FFFFFFF),
    eatGradientStart = Color(0xFFA1A1AA),
    eatGradientEnd = Color(0xFF6E6E78),
    eatSoftBg = Color(0x1FFFFFFF),
    ringTrack = Color(0xFF2B2B31),
    cardBorder = Color(0xFF2A2A30),
    heatmap0 = Color(0xFF222226),
    heatmap1 = Color(0xFF52525B),
    heatmap2 = Color(0xFFA1A1AA),
    heatmap3 = Color(0xFFFFFFFF),
    bottomBar = Color(0xFF161619),
    bentoSurface = Color(0xFF1E1E22),
    pillSurface = Color(0xFF2A2A2F)
)

val LocalFastingColors = staticCompositionLocalOf { LightFastingColors }
