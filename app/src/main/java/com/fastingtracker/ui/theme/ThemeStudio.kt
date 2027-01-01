package com.fastingtracker.ui.theme

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

val AppPrimaryBarHeight = 56.dp
val AppControlBarHeight = 40.dp
val AppPrimaryBarHorizontalPadding = 24.dp
val AppFloatingBarClearance = 92.dp

enum class ThemeColorSlot(val prefKey: String) {
    ACCENT("accentHex"),
    BACKGROUND("backgroundHex"),
    BOTTOM_BAR("bottomBarHex"),
    CARD("cardHex"),
    BENTO("bentoHex"),
    PILL("pillHex"),
    MAIN_TEXT("mainTextHex"),
    CARD_HEADER_TEXT("cardHeaderTextHex"),
    SUGGESTION_TEXT("suggestionTextHex"),
    RING_TRACK("ringTrackHex"),
    RING_COLOR("ringColorHex"),
    BORDER("borderHex"),
    BOTTOM_BAR_ACTIVE_ICON("bottomBarActiveIconHex"),
    BOTTOM_BAR_INACTIVE_ICON("bottomBarInactiveIconHex"),
    BENTO_TEXT("bentoTextHex"),
    BUTTON_TEXT("buttonTextHex"),
    BIG_BUTTON("bigButtonHex"),
    SEGMENTED_ACTIVE("segmentedActiveHex"),
    SEGMENTED_INACTIVE("segmentedInactiveHex"),
    SWITCH_ACTIVE_TRACK("switchActiveTrackHex"),
    SWITCH_INACTIVE_TRACK("switchInactiveTrackHex"),
    SWITCH_KNOB("switchKnobHex"),
    SEGMENTED_ACTIVE_TEXT("segmentedActiveTextHex"),
    SEGMENTED_INACTIVE_TEXT("segmentedInactiveTextHex"),
    PILL_TEXT("pillTextHex"),
    FASTING_WINDOW_BAR("fastingWindowBarHex"),
    EATING_WINDOW_BAR("eatingWindowBarHex"),
    PRIMARY_BUTTON("primaryButtonHex"),
    PRIMARY_BUTTON_TEXT("primaryButtonTextHex"),
    SECONDARY_BUTTON("secondaryButtonHex"),
    SECONDARY_BUTTON_TEXT("secondaryButtonTextHex")
}

enum class ThemeBorderSlot(val prefKey: String) {
    CARD("cardBorderDp"),
    BUTTON("buttonBorderDp"),
    PILL("pillBorderDp"),
    SEGMENTED("segmentedBorderDp"),
    BENTO("bentoBorderDp"),
    BOTTOM_BAR("bottomBarBorderDp"),
    SWITCH("switchBorderDp")
}

enum class ThemeCornerSlot(val prefKey: String) {
    CARD("cardCornerDp"),
    BUTTON("buttonCornerDp"),
    PILL("pillCornerDp"),
    SEGMENTED("segmentedCornerDp"),
    BENTO("bentoCornerDp"),
    BOTTOM_BAR("bottomBarCornerDp"),
    SHEET("sheetCornerDp"),
    PRIMARY_BUTTON("primaryButtonCornerDp"),
    SECONDARY_BUTTON("secondaryButtonCornerDp")
}

@Immutable
data class ThemeStudioConfig(
    val dynamicColorEnabled: Boolean = false,
    val extraDarkEnabled: Boolean = false,
    val accentHex: String? = null,
    val backgroundHex: String? = null,
    val bottomBarHex: String? = null,
    val cardHex: String? = null,
    val bentoHex: String? = null,
    val pillHex: String? = null,
    val mainTextHex: String? = null,
    val cardHeaderTextHex: String? = null,
    val suggestionTextHex: String? = null,
    val ringTrackHex: String? = null,
    val ringColorHex: String? = null,
    val borderHex: String? = null,
    val bottomBarActiveIconHex: String? = null,
    val bottomBarInactiveIconHex: String? = null,
    val bentoTextHex: String? = null,
    val buttonTextHex: String? = null,
    val segmentedActiveTextHex: String? = null,
    val segmentedInactiveTextHex: String? = null,
    val pillTextHex: String? = null,
    val fastingWindowBarHex: String? = null,
    val eatingWindowBarHex: String? = null,
    val primaryButtonHex: String? = null,
    val primaryButtonTextHex: String? = null,
    val secondaryButtonHex: String? = null,
    val secondaryButtonTextHex: String? = null,
    val bigButtonHex: String? = null,
    val segmentedActiveHex: String? = null,
    val segmentedInactiveHex: String? = null,
    val switchActiveTrackHex: String? = null,
    val switchInactiveTrackHex: String? = null,
    val switchKnobHex: String? = null,
    val cardBorderDp: Float = 1f,
    val buttonBorderDp: Float = 0f,
    val pillBorderDp: Float = 0.5f,
    val segmentedBorderDp: Float = 0.5f,
    val bentoBorderDp: Float = 1f,
    val bottomBarBorderDp: Float = 0f,
    val switchBorderDp: Float = 0f,
    val cardCornerDp: Float = 20f,
    val buttonCornerDp: Float = 28f,
    val primaryButtonCornerDp: Float = 20f,
    val secondaryButtonCornerDp: Float = 20f,
    val pillCornerDp: Float = 24f,
    val segmentedCornerDp: Float = 24f,
    val bentoCornerDp: Float = 20f,
    val bottomBarCornerDp: Float = 28f,
    val sheetCornerDp: Float = 28f,
    val viewportMarginDp: Float = 24f,
    val switchTrackCornerDp: Float = 12f,
    val switchKnobCornerDp: Float = 9f,
    val colorHistory: List<String> = emptyList()
) {
    val hasCustomOverrides: Boolean
        get() {
            val defaults = ThemeStudioConfig()
            return accentHex != null || backgroundHex != null || bottomBarHex != null ||
                cardHex != null || bentoHex != null || pillHex != null ||
                mainTextHex != null || cardHeaderTextHex != null || suggestionTextHex != null ||
                ringTrackHex != null || ringColorHex != null || borderHex != null ||
                bottomBarActiveIconHex != null || bottomBarInactiveIconHex != null ||
                bentoTextHex != null || buttonTextHex != null ||
                segmentedActiveTextHex != null || segmentedInactiveTextHex != null ||
                pillTextHex != null ||
                fastingWindowBarHex != null || eatingWindowBarHex != null ||
                primaryButtonHex != null || primaryButtonTextHex != null ||
                secondaryButtonHex != null || secondaryButtonTextHex != null ||
                bigButtonHex != null || segmentedActiveHex != null ||
                segmentedInactiveHex != null || switchActiveTrackHex != null ||
                switchInactiveTrackHex != null || switchKnobHex != null ||
                extraDarkEnabled != defaults.extraDarkEnabled ||
                cardBorderDp != defaults.cardBorderDp ||
                buttonBorderDp != defaults.buttonBorderDp ||
                pillBorderDp != defaults.pillBorderDp ||
                segmentedBorderDp != defaults.segmentedBorderDp ||
                bentoBorderDp != defaults.bentoBorderDp ||
                bottomBarBorderDp != defaults.bottomBarBorderDp ||
                switchBorderDp != defaults.switchBorderDp ||
                cardCornerDp != defaults.cardCornerDp ||
                buttonCornerDp != defaults.buttonCornerDp ||
                primaryButtonCornerDp != defaults.primaryButtonCornerDp ||
                secondaryButtonCornerDp != defaults.secondaryButtonCornerDp ||
                pillCornerDp != defaults.pillCornerDp ||
                segmentedCornerDp != defaults.segmentedCornerDp ||
                bentoCornerDp != defaults.bentoCornerDp ||
                bottomBarCornerDp != defaults.bottomBarCornerDp ||
                sheetCornerDp != defaults.sheetCornerDp ||
                viewportMarginDp != defaults.viewportMarginDp ||
                switchTrackCornerDp != defaults.switchTrackCornerDp ||
                switchKnobCornerDp != defaults.switchKnobCornerDp
        }

    fun colorHexFor(slot: ThemeColorSlot): String? = when (slot) {
        ThemeColorSlot.ACCENT -> accentHex
        ThemeColorSlot.BACKGROUND -> backgroundHex
        ThemeColorSlot.BOTTOM_BAR -> bottomBarHex
        ThemeColorSlot.CARD -> cardHex
        ThemeColorSlot.BENTO -> bentoHex
        ThemeColorSlot.PILL -> pillHex
        ThemeColorSlot.MAIN_TEXT -> mainTextHex
        ThemeColorSlot.CARD_HEADER_TEXT -> cardHeaderTextHex
        ThemeColorSlot.SUGGESTION_TEXT -> suggestionTextHex
        ThemeColorSlot.RING_TRACK -> ringTrackHex
        ThemeColorSlot.RING_COLOR -> ringColorHex
        ThemeColorSlot.BORDER -> borderHex
        ThemeColorSlot.BOTTOM_BAR_ACTIVE_ICON -> bottomBarActiveIconHex
        ThemeColorSlot.BOTTOM_BAR_INACTIVE_ICON -> bottomBarInactiveIconHex
        ThemeColorSlot.BENTO_TEXT -> bentoTextHex
        ThemeColorSlot.BUTTON_TEXT -> buttonTextHex
        ThemeColorSlot.BIG_BUTTON -> bigButtonHex
        ThemeColorSlot.SEGMENTED_ACTIVE -> segmentedActiveHex
        ThemeColorSlot.SEGMENTED_INACTIVE -> segmentedInactiveHex
        ThemeColorSlot.SWITCH_ACTIVE_TRACK -> switchActiveTrackHex
        ThemeColorSlot.SWITCH_INACTIVE_TRACK -> switchInactiveTrackHex
        ThemeColorSlot.SWITCH_KNOB -> switchKnobHex
        ThemeColorSlot.SEGMENTED_ACTIVE_TEXT -> segmentedActiveTextHex
        ThemeColorSlot.SEGMENTED_INACTIVE_TEXT -> segmentedInactiveTextHex
        ThemeColorSlot.PILL_TEXT -> pillTextHex
        ThemeColorSlot.FASTING_WINDOW_BAR -> fastingWindowBarHex
        ThemeColorSlot.EATING_WINDOW_BAR -> eatingWindowBarHex
        ThemeColorSlot.PRIMARY_BUTTON -> primaryButtonHex
        ThemeColorSlot.PRIMARY_BUTTON_TEXT -> primaryButtonTextHex
        ThemeColorSlot.SECONDARY_BUTTON -> secondaryButtonHex
        ThemeColorSlot.SECONDARY_BUTTON_TEXT -> secondaryButtonTextHex
    }

    fun withColorSlot(slot: ThemeColorSlot, hex: String?): ThemeStudioConfig = when (slot) {
        ThemeColorSlot.ACCENT -> copy(accentHex = hex)
        ThemeColorSlot.BACKGROUND -> copy(backgroundHex = hex)
        ThemeColorSlot.BOTTOM_BAR -> copy(bottomBarHex = hex)
        ThemeColorSlot.CARD -> copy(cardHex = hex)
        ThemeColorSlot.BENTO -> copy(bentoHex = hex)
        ThemeColorSlot.PILL -> copy(pillHex = hex)
        ThemeColorSlot.MAIN_TEXT -> copy(mainTextHex = hex)
        ThemeColorSlot.CARD_HEADER_TEXT -> copy(cardHeaderTextHex = hex)
        ThemeColorSlot.SUGGESTION_TEXT -> copy(suggestionTextHex = hex)
        ThemeColorSlot.RING_TRACK -> copy(ringTrackHex = hex)
        ThemeColorSlot.RING_COLOR -> copy(ringColorHex = hex)
        ThemeColorSlot.BORDER -> copy(borderHex = hex)
        ThemeColorSlot.BOTTOM_BAR_ACTIVE_ICON -> copy(bottomBarActiveIconHex = hex)
        ThemeColorSlot.BOTTOM_BAR_INACTIVE_ICON -> copy(bottomBarInactiveIconHex = hex)
        ThemeColorSlot.BENTO_TEXT -> copy(bentoTextHex = hex)
        ThemeColorSlot.BUTTON_TEXT -> copy(buttonTextHex = hex)
        ThemeColorSlot.BIG_BUTTON -> copy(bigButtonHex = hex)
        ThemeColorSlot.SEGMENTED_ACTIVE -> copy(segmentedActiveHex = hex)
        ThemeColorSlot.SEGMENTED_INACTIVE -> copy(segmentedInactiveHex = hex)
        ThemeColorSlot.SWITCH_ACTIVE_TRACK -> copy(switchActiveTrackHex = hex)
        ThemeColorSlot.SWITCH_INACTIVE_TRACK -> copy(switchInactiveTrackHex = hex)
        ThemeColorSlot.SWITCH_KNOB -> copy(switchKnobHex = hex)
        ThemeColorSlot.SEGMENTED_ACTIVE_TEXT -> copy(segmentedActiveTextHex = hex)
        ThemeColorSlot.SEGMENTED_INACTIVE_TEXT -> copy(segmentedInactiveTextHex = hex)
        ThemeColorSlot.PILL_TEXT -> copy(pillTextHex = hex)
        ThemeColorSlot.FASTING_WINDOW_BAR -> copy(fastingWindowBarHex = hex)
        ThemeColorSlot.EATING_WINDOW_BAR -> copy(eatingWindowBarHex = hex)
        ThemeColorSlot.PRIMARY_BUTTON -> copy(primaryButtonHex = hex)
        ThemeColorSlot.PRIMARY_BUTTON_TEXT -> copy(primaryButtonTextHex = hex)
        ThemeColorSlot.SECONDARY_BUTTON -> copy(secondaryButtonHex = hex)
        ThemeColorSlot.SECONDARY_BUTTON_TEXT -> copy(secondaryButtonTextHex = hex)
    }

    fun borderDpFor(slot: ThemeBorderSlot): Float = when (slot) {
        ThemeBorderSlot.CARD -> cardBorderDp
        ThemeBorderSlot.BUTTON -> buttonBorderDp
        ThemeBorderSlot.PILL -> pillBorderDp
        ThemeBorderSlot.SEGMENTED -> segmentedBorderDp
        ThemeBorderSlot.BENTO -> bentoBorderDp
        ThemeBorderSlot.BOTTOM_BAR -> bottomBarBorderDp
        ThemeBorderSlot.SWITCH -> switchBorderDp
    }

    fun withBorderDp(slot: ThemeBorderSlot, dp: Float): ThemeStudioConfig = when (slot) {
        ThemeBorderSlot.CARD -> copy(cardBorderDp = dp)
        ThemeBorderSlot.BUTTON -> copy(buttonBorderDp = dp)
        ThemeBorderSlot.PILL -> copy(pillBorderDp = dp)
        ThemeBorderSlot.SEGMENTED -> copy(segmentedBorderDp = dp)
        ThemeBorderSlot.BENTO -> copy(bentoBorderDp = dp)
        ThemeBorderSlot.BOTTOM_BAR -> copy(bottomBarBorderDp = dp)
        ThemeBorderSlot.SWITCH -> copy(switchBorderDp = dp)
    }

    fun cornerDpFor(slot: ThemeCornerSlot): Float = when (slot) {
        ThemeCornerSlot.CARD -> cardCornerDp
        ThemeCornerSlot.BUTTON -> buttonCornerDp
        ThemeCornerSlot.PILL -> pillCornerDp
        ThemeCornerSlot.SEGMENTED -> segmentedCornerDp
        ThemeCornerSlot.BENTO -> bentoCornerDp
        ThemeCornerSlot.BOTTOM_BAR -> bottomBarCornerDp
        ThemeCornerSlot.SHEET -> sheetCornerDp
        ThemeCornerSlot.PRIMARY_BUTTON -> primaryButtonCornerDp
        ThemeCornerSlot.SECONDARY_BUTTON -> secondaryButtonCornerDp
    }

    fun withCornerDp(slot: ThemeCornerSlot, dp: Float): ThemeStudioConfig = when (slot) {
        ThemeCornerSlot.CARD -> copy(cardCornerDp = dp)
        ThemeCornerSlot.BUTTON -> copy(buttonCornerDp = dp)
        ThemeCornerSlot.PILL -> copy(pillCornerDp = dp)
        ThemeCornerSlot.SEGMENTED -> copy(segmentedCornerDp = dp)
        ThemeCornerSlot.BENTO -> copy(bentoCornerDp = dp)
        ThemeCornerSlot.BOTTOM_BAR -> copy(bottomBarCornerDp = dp)
        ThemeCornerSlot.SHEET -> copy(sheetCornerDp = dp)
        ThemeCornerSlot.PRIMARY_BUTTON -> copy(primaryButtonCornerDp = dp)
        ThemeCornerSlot.SECONDARY_BUTTON -> copy(secondaryButtonCornerDp = dp)
    }
}

@Immutable
data class ResolvedThemeColors(
    val accent: Color,
    val background: Color,
    val bottomBar: Color,
    val card: Color,
    val bento: Color,
    val pill: Color,
    val mainText: Color,
    val cardHeaderText: Color,
    val suggestionText: Color,
    val ringTrack: Color,
    val ringColor: Color,
    val border: Color,
    val bentoText: Color,
    val buttonText: Color,
    val segmentedActiveText: Color,
    val segmentedInactiveText: Color,
    val pillText: Color,
    val bigButton: Color,
    val segmentedActive: Color,
    val segmentedInactive: Color,
    val switchActiveTrack: Color,
    val switchInactiveTrack: Color,
    val switchKnob: Color,
    val bottomBarActiveIcon: Color,
    val bottomBarInactiveIcon: Color,
    val fastingWindowBar: Color,
    val eatingWindowBar: Color,
    val primaryButton: Color,
    val primaryButtonText: Color,
    val secondaryButton: Color,
    val secondaryButtonText: Color
)

internal fun resolveThemeColors(dark: Boolean, config: ThemeStudioConfig): ResolvedThemeColors {
    fun override(hex: String?): Color? = hex?.let(::parseHexColor)
    val isExtraDark = config.extraDarkEnabled
    val accent = override(config.accentHex) ?: if (dark) Color(0xFFFFFFFF) else Color(0xFF000000)
    val mainText = if (isExtraDark) {
        Color(0xFFF5F5F7)
    } else {
        override(config.mainTextHex) ?: if (dark) Color(0xFFF4F4F6) else Color(0xFF111113)
    }
    val cardHeaderText = if (isExtraDark) {
        Color(0xFFF5F5F7)
    } else {
        override(config.cardHeaderTextHex) ?: if (dark) Color(0xFFF4F4F6) else Color(0xFF111113)
    }
    val suggestionText = if (isExtraDark) {
        Color(0xFF9E9EA8)
    } else {
        override(config.suggestionTextHex) ?: if (dark) Color(0xFF9E9EA8) else Color(0xFF636369)
    }
    val background = if (isExtraDark) Color(0xFF000000) else {
        override(config.backgroundHex) ?: if (dark) Color(0xFF0E0E10) else Color(0xFFF0F1F3)
    }
    val bottomBar = if (isExtraDark) Color(0xFF0D0D11) else {
        override(config.bottomBarHex) ?: if (dark) Color(0xFF161619) else Color(0xFFFFFFFF)
    }
    val card = if (isExtraDark) Color(0xFF0B0B0E) else {
        override(config.cardHex) ?: if (dark) Color(0xFF18181B) else Color(0xFFFFFFFF)
    }
    val bento = if (isExtraDark) Color(0xFF111115) else {
        override(config.bentoHex) ?: if (dark) Color(0xFF1E1E22) else Color(0xFFFFFFFF)
    }
    val pill = if (isExtraDark) Color(0xFF141419) else {
        override(config.pillHex) ?: if (dark) Color(0xFF222226) else Color(0xFFFFFFFF)
    }
    val ringTrack = if (isExtraDark) Color(0xFF1E1E24) else {
        override(config.ringTrackHex) ?: if (dark) Color(0xFF2B2B31) else Color(0xFFDFDFE4)
    }
    val ringColor = override(config.ringColorHex) ?: accent
    val border = if (isExtraDark) Color(0xFF2A2A32) else {
        override(config.borderHex) ?: if (dark) Color(0xFF2A2A30) else Color(0xFFE2E2E7)
    }
    val bentoText = if (isExtraDark) Color(0xFFF5F5F7) else {
        override(config.bentoTextHex) ?: mainText
    }
    val buttonText = override(config.buttonTextHex) ?: if (accent.luminance() > 0.72f) {
        Color(0xFF111113)
    } else {
        Color.White
    }
    val segmentedActiveText = override(config.segmentedActiveTextHex) ?: run {
        val segmentedActive = override(config.segmentedActiveHex) ?: accent
        if (segmentedActive.luminance() > 0.72f) Color(0xFF111113) else Color.White
    }
    val segmentedInactiveText = override(config.segmentedInactiveTextHex) ?: mainText
    val pillText = override(config.pillTextHex) ?: mainText
    val bigButton = override(config.bigButtonHex) ?: accent
    val segmentedActive = override(config.segmentedActiveHex) ?: accent
    val segmentedInactive = override(config.segmentedInactiveHex) ?: when {
        isExtraDark -> Color(0xFF1E1E24)
        dark -> Color(0xFF222226)
        else -> card
    }
    val switchActiveTrack = override(config.switchActiveTrackHex) ?: accent
    val switchInactiveTrack = override(config.switchInactiveTrackHex) ?: when {
        isExtraDark -> Color(0xFF24242C)
        dark -> Color(0xFF34343C)
        else -> Color(0xFFD4D4DA)
    }
    val switchKnob = override(config.switchKnobHex) ?: if (isExtraDark || dark) {
        Color(0xFFD4D4DC)
    } else {
        Color.White
    }
    val bottomBarActiveIcon = override(config.bottomBarActiveIconHex) ?: accent
    val bottomBarInactiveIcon = override(config.bottomBarInactiveIconHex) ?: suggestionText
    val fastingWindowBar = override(config.fastingWindowBarHex) ?: accent
    val eatingWindowBar = override(config.eatingWindowBarHex) ?: when {
        isExtraDark -> Color(0xFF3A3A3C)
        dark -> Color(0xFF48484A)
        else -> Color(0xFFC7C7CC)
    }
    val primaryButton = override(config.primaryButtonHex) ?: accent
    val primaryButtonText = override(config.primaryButtonTextHex) ?: if (primaryButton.luminance() > 0.72f) {
        Color(0xFF111113)
    } else {
        Color.White
    }
    val secondaryButton = override(config.secondaryButtonHex) ?: Color.Transparent
    val secondaryButtonText = override(config.secondaryButtonTextHex) ?: mainText
    return ResolvedThemeColors(
        accent = accent,
        background = background,
        bottomBar = bottomBar,
        card = card,
        bento = bento,
        pill = pill,
        mainText = mainText,
        cardHeaderText = cardHeaderText,
        suggestionText = suggestionText,
        ringTrack = ringTrack,
        ringColor = ringColor,
        border = border,
        bentoText = bentoText,
        buttonText = buttonText,
        segmentedActiveText = segmentedActiveText,
        segmentedInactiveText = segmentedInactiveText,
        pillText = pillText,
        bigButton = bigButton,
        segmentedActive = segmentedActive,
        segmentedInactive = segmentedInactive,
        switchActiveTrack = switchActiveTrack,
        switchInactiveTrack = switchInactiveTrack,
        switchKnob = switchKnob,
        bottomBarActiveIcon = bottomBarActiveIcon,
        bottomBarInactiveIcon = bottomBarInactiveIcon,
        fastingWindowBar = fastingWindowBar,
        eatingWindowBar = eatingWindowBar,
        primaryButton = primaryButton,
        primaryButtonText = primaryButtonText,
        secondaryButton = secondaryButton,
        secondaryButtonText = secondaryButtonText
    )
}

private val DefaultResolvedLightColors = ResolvedThemeColors(
    accent = Color(0xFF000000),
    background = Color(0xFFF0F1F3),
    bottomBar = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    bento = Color(0xFFFFFFFF),
    pill = Color(0xFFFFFFFF),
    mainText = Color(0xFF111113),
    cardHeaderText = Color(0xFF111113),
    suggestionText = Color(0xFF636369),
    ringTrack = Color(0xFFDFDFE4),
    ringColor = Color(0xFF000000),
    border = Color(0xFFE2E2E7),
    bentoText = Color(0xFF111113),
    buttonText = Color.White,
    segmentedActiveText = Color.White,
    segmentedInactiveText = Color(0xFF111113),
    pillText = Color(0xFF111113),
    bigButton = Color(0xFF000000),
    segmentedActive = Color(0xFF000000),
    segmentedInactive = Color(0xFFFFFFFF),
    switchActiveTrack = Color(0xFF000000),
    switchInactiveTrack = Color(0xFFD4D4DA),
    switchKnob = Color.White,
    bottomBarActiveIcon = Color(0xFF000000),
    bottomBarInactiveIcon = Color(0xFF636369),
    fastingWindowBar = Color(0xFF000000),
    eatingWindowBar = Color(0xFFC7C7CC),
    primaryButton = Color(0xFF000000),
    primaryButtonText = Color.White,
    secondaryButton = Color.Transparent,
    secondaryButtonText = Color(0xFF111113)
)

val LocalThemeStudioConfig = staticCompositionLocalOf { ThemeStudioConfig() }
val LocalResolvedThemeColors = staticCompositionLocalOf { DefaultResolvedLightColors }

@Composable
fun KetoneSectionHeader(text: String, modifier: Modifier = Modifier) {
    val resolved = LocalResolvedThemeColors.current
    Text(
        text = text.uppercase(Locale.getDefault()),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        color = resolved.cardHeaderText,
        modifier = modifier
    )
}

@Composable
fun KetoneSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val trackShape = RoundedCornerShape(studio.switchTrackCornerDp.dp)
    val knobShape = RoundedCornerShape(studio.switchKnobCornerDp.dp)
    val trackColor by animateColorAsState(
        targetValue = if (checked) resolved.switchActiveTrack else resolved.switchInactiveTrack,
        animationSpec = tween(durationMillis = 180),
        label = "ketone_switch_track"
    )
    val knobOffset by animateDpAsState(
        targetValue = if (checked) 21.dp else 3.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
        label = "ketone_switch_knob"
    )
    Box(
        modifier = modifier
            .size(width = 48.dp, height = 24.dp)
            .alpha(if (enabled) 1f else 0.55f)
            .background(trackColor, trackShape)
            .then(
                if (studio.switchBorderDp > 0f) {
                    Modifier.border(
                        width = studio.switchBorderDp.dp,
                        color = resolved.border,
                        shape = trackShape
                    )
                } else {
                    Modifier
                }
            )
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = knobOffset)
                .size(width = 24.dp, height = 18.dp)
                .shadow(elevation = 1.5.dp, shape = knobShape, clip = false)
                .background(resolved.switchKnob, knobShape)
        )
    }
}


@Composable
fun KetonePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(AppControlBarHeight)
            .alpha(if (enabled) 1f else 0.45f),
        shape = RoundedCornerShape(studio.primaryButtonCornerDp.dp),
        color = resolved.primaryButton,
        border = if (studio.buttonBorderDp > 0f) {
            BorderStroke(studio.buttonBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(PaddingValues(horizontal = 16.dp, vertical = 0.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = resolved.primaryButtonText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun KetoneSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val hasFill = studio.secondaryButtonHex != null
    val border = when {
        !hasFill -> BorderStroke(maxOf(studio.buttonBorderDp, 1f).dp, resolved.border)
        studio.buttonBorderDp > 0f -> BorderStroke(studio.buttonBorderDp.dp, resolved.border)
        else -> null
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(AppControlBarHeight)
            .alpha(if (enabled) 1f else 0.45f),
        shape = RoundedCornerShape(studio.secondaryButtonCornerDp.dp),
        color = resolved.secondaryButton,
        border = border
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(PaddingValues(horizontal = 16.dp, vertical = 0.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = resolved.secondaryButtonText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center
            )
        }
    }
}

data class KetoneToast(val id: Long, val message: String)

object KetoneToastController {
    private val _toast = MutableStateFlow<KetoneToast?>(null)
    val toast: StateFlow<KetoneToast?> = _toast
    private var nextId = 0L

    fun show(message: String) {
        if (message.isBlank()) return
        _toast.value = KetoneToast(++nextId, message)
    }

    fun dismiss(id: Long? = null) {
        val current = _toast.value ?: return
        if (id == null || current.id == id) _toast.value = null
    }
}

@Composable
fun KetoneToastHost(modifier: Modifier = Modifier) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val active by KetoneToastController.toast.collectAsStateWithLifecycle()
    var displayed by remember { mutableStateOf<KetoneToast?>(null) }
    LaunchedEffect(active?.id) {
        val current = active
        if (current != null) {
            displayed = current
            delay(2400L)
            KetoneToastController.dismiss(current.id)
        }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = studio.viewportMarginDp.dp,
                end = studio.viewportMarginDp.dp,
                bottom = AppPrimaryBarHeight + 28.dp
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = active != null,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 3 },
            exit = fadeOut(tween(160)) + slideOutVertically(tween(180)) { it / 3 }
        ) {
            displayed?.let { toast ->
                Surface(
                    shape = CircleShape,
                    color = resolved.card,
                    border = BorderStroke(1.dp, resolved.border),
                    modifier = Modifier.shadow(6.dp, CircleShape, clip = false)
                ) {
                    Text(
                        text = toast.message,
                        color = resolved.mainText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

fun parseHexColor(hex: String): Color? {
    val cleaned = hex.trim().removePrefix("#")
    if (cleaned.length != 6) return null
    if (cleaned.any { it.digitToIntOrNull(16) == null }) return null
    val rgb = cleaned.toLongOrNull(16) ?: return null
    return Color(0xFF000000L or rgb)
}

fun Color.toHexRgb(): String = String.format(Locale.US, "#%06X", toArgb() and 0xFFFFFF)

object ThemeStudioStore {
    private const val PREFS_NAME = "ketone_theme_studio"
    private const val KEY_DYNAMIC = "dynamicColorEnabled"
    private const val KEY_EXTRA_DARK = "extraDarkEnabled"
    private const val KEY_COLOR_HISTORY = "colorHistory"
    private const val KEY_VIEWPORT_MARGIN = "viewportMarginDp"
    private const val KEY_SWITCH_TRACK_CORNER = "switchTrackCornerDp"
    private const val KEY_SWITCH_KNOB_CORNER = "switchKnobCornerDp"
    private const val KEY_SCHEMA = "prefs_schema_version"
    private const val SCHEMA_VERSION = 2
    private const val LEGACY_TEXT_KEY = "textHex"

    private val _config = MutableStateFlow(ThemeStudioConfig())
    val config: StateFlow<ThemeStudioConfig> = _config

    @Volatile
    private var initialized = false

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        val prefs = prefs(context)
        val defaults = ThemeStudioConfig()
        if (prefs.getInt(KEY_SCHEMA, 1) < SCHEMA_VERSION) {
            prefs.edit()
                .remove(LEGACY_TEXT_KEY)
                .putFloat(ThemeBorderSlot.CARD.prefKey, defaults.cardBorderDp)
                .putFloat(ThemeBorderSlot.BENTO.prefKey, defaults.bentoBorderDp)
                .putInt(KEY_SCHEMA, SCHEMA_VERSION)
                .apply()
        }
        fun readHex(slot: ThemeColorSlot): String? =
            prefs.getString(slot.prefKey, null)?.let { parseHexColor(it)?.toHexRgb() }
        fun readBorder(slot: ThemeBorderSlot): Float =
            prefs.getFloat(slot.prefKey, defaults.borderDpFor(slot)).coerceIn(0f, 3f)
        fun readCorner(slot: ThemeCornerSlot): Float =
            prefs.getFloat(slot.prefKey, defaults.cornerDpFor(slot)).coerceIn(0f, 32f)
        _config.value = ThemeStudioConfig(
            dynamicColorEnabled = prefs.getBoolean(KEY_DYNAMIC, false),
            extraDarkEnabled = prefs.getBoolean(KEY_EXTRA_DARK, false),
            accentHex = readHex(ThemeColorSlot.ACCENT),
            backgroundHex = readHex(ThemeColorSlot.BACKGROUND),
            bottomBarHex = readHex(ThemeColorSlot.BOTTOM_BAR),
            cardHex = readHex(ThemeColorSlot.CARD),
            bentoHex = readHex(ThemeColorSlot.BENTO),
            pillHex = readHex(ThemeColorSlot.PILL),
            mainTextHex = readHex(ThemeColorSlot.MAIN_TEXT),
            cardHeaderTextHex = readHex(ThemeColorSlot.CARD_HEADER_TEXT),
            suggestionTextHex = readHex(ThemeColorSlot.SUGGESTION_TEXT),
            ringTrackHex = readHex(ThemeColorSlot.RING_TRACK),
            ringColorHex = readHex(ThemeColorSlot.RING_COLOR),
            borderHex = readHex(ThemeColorSlot.BORDER),
            bottomBarActiveIconHex = readHex(ThemeColorSlot.BOTTOM_BAR_ACTIVE_ICON),
            bottomBarInactiveIconHex = readHex(ThemeColorSlot.BOTTOM_BAR_INACTIVE_ICON),
            bentoTextHex = readHex(ThemeColorSlot.BENTO_TEXT),
            buttonTextHex = readHex(ThemeColorSlot.BUTTON_TEXT),
            segmentedActiveTextHex = readHex(ThemeColorSlot.SEGMENTED_ACTIVE_TEXT),
            segmentedInactiveTextHex = readHex(ThemeColorSlot.SEGMENTED_INACTIVE_TEXT),
            pillTextHex = readHex(ThemeColorSlot.PILL_TEXT),
            fastingWindowBarHex = readHex(ThemeColorSlot.FASTING_WINDOW_BAR),
            eatingWindowBarHex = readHex(ThemeColorSlot.EATING_WINDOW_BAR),
            primaryButtonHex = readHex(ThemeColorSlot.PRIMARY_BUTTON),
            primaryButtonTextHex = readHex(ThemeColorSlot.PRIMARY_BUTTON_TEXT),
            secondaryButtonHex = readHex(ThemeColorSlot.SECONDARY_BUTTON),
            secondaryButtonTextHex = readHex(ThemeColorSlot.SECONDARY_BUTTON_TEXT),
            bigButtonHex = readHex(ThemeColorSlot.BIG_BUTTON),
            segmentedActiveHex = readHex(ThemeColorSlot.SEGMENTED_ACTIVE),
            segmentedInactiveHex = readHex(ThemeColorSlot.SEGMENTED_INACTIVE),
            switchActiveTrackHex = readHex(ThemeColorSlot.SWITCH_ACTIVE_TRACK),
            switchInactiveTrackHex = readHex(ThemeColorSlot.SWITCH_INACTIVE_TRACK),
            switchKnobHex = readHex(ThemeColorSlot.SWITCH_KNOB),
            cardBorderDp = readBorder(ThemeBorderSlot.CARD),
            buttonBorderDp = readBorder(ThemeBorderSlot.BUTTON),
            pillBorderDp = readBorder(ThemeBorderSlot.PILL),
            segmentedBorderDp = readBorder(ThemeBorderSlot.SEGMENTED),
            bentoBorderDp = readBorder(ThemeBorderSlot.BENTO),
            bottomBarBorderDp = readBorder(ThemeBorderSlot.BOTTOM_BAR),
            switchBorderDp = readBorder(ThemeBorderSlot.SWITCH),
            cardCornerDp = readCorner(ThemeCornerSlot.CARD),
            buttonCornerDp = readCorner(ThemeCornerSlot.BUTTON),
            primaryButtonCornerDp = readCorner(ThemeCornerSlot.PRIMARY_BUTTON),
            secondaryButtonCornerDp = readCorner(ThemeCornerSlot.SECONDARY_BUTTON),
            pillCornerDp = readCorner(ThemeCornerSlot.PILL),
            segmentedCornerDp = readCorner(ThemeCornerSlot.SEGMENTED),
            bentoCornerDp = readCorner(ThemeCornerSlot.BENTO),
            bottomBarCornerDp = readCorner(ThemeCornerSlot.BOTTOM_BAR),
            sheetCornerDp = readCorner(ThemeCornerSlot.SHEET),
            viewportMarginDp = prefs.getFloat(KEY_VIEWPORT_MARGIN, defaults.viewportMarginDp).coerceIn(8f, 32f),
            switchTrackCornerDp = prefs.getFloat(KEY_SWITCH_TRACK_CORNER, defaults.switchTrackCornerDp).coerceIn(0f, 16f),
            switchKnobCornerDp = prefs.getFloat(KEY_SWITCH_KNOB_CORNER, defaults.switchKnobCornerDp).coerceIn(0f, 16f),
            colorHistory = parseHistory(prefs.getString(KEY_COLOR_HISTORY, null))
        )
        initialized = true
    }

    fun setDynamicColor(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DYNAMIC, enabled).apply()
        _config.value = _config.value.copy(dynamicColorEnabled = enabled)
    }

    fun setExtraDark(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_EXTRA_DARK, enabled).apply()
        _config.value = _config.value.copy(extraDarkEnabled = enabled)
    }

    fun updateColorSlot(context: Context, slot: ThemeColorSlot, hex: String?) {
        val prefs = prefs(context)
        if (hex == null) {
            prefs.edit().remove(slot.prefKey).apply()
            _config.value = _config.value.withColorSlot(slot, null)
            return
        }
        val parsed = parseHexColor(hex) ?: return
        val normalized = parsed.toHexRgb()
        val newHistory = (listOf(normalized) + _config.value.colorHistory)
            .distinct()
            .take(4)
        prefs.edit()
            .putString(slot.prefKey, normalized)
            .putString(KEY_COLOR_HISTORY, newHistory.joinToString(","))
            .apply()
        _config.value = _config.value
            .withColorSlot(slot, normalized)
            .copy(colorHistory = newHistory)
    }

    fun updateBorderDp(context: Context, slot: ThemeBorderSlot, dp: Float) {
        val clamped = dp.coerceIn(0f, 3f)
        prefs(context).edit().putFloat(slot.prefKey, clamped).apply()
        _config.value = _config.value.withBorderDp(slot, clamped)
    }

    fun updateCornerDp(context: Context, slot: ThemeCornerSlot, dp: Float) {
        val clamped = dp.coerceIn(0f, 32f)
        prefs(context).edit().putFloat(slot.prefKey, clamped).apply()
        _config.value = _config.value.withCornerDp(slot, clamped)
    }

    fun updateViewportMarginDp(context: Context, dp: Float) {
        val clamped = dp.coerceIn(8f, 32f)
        prefs(context).edit().putFloat(KEY_VIEWPORT_MARGIN, clamped).apply()
        _config.value = _config.value.copy(viewportMarginDp = clamped)
    }

    fun updateSwitchTrackCornerDp(context: Context, dp: Float) {
        val clamped = dp.coerceIn(0f, 16f)
        prefs(context).edit().putFloat(KEY_SWITCH_TRACK_CORNER, clamped).apply()
        _config.value = _config.value.copy(switchTrackCornerDp = clamped)
    }

    fun updateSwitchKnobCornerDp(context: Context, dp: Float) {
        val clamped = dp.coerceIn(0f, 16f)
        prefs(context).edit().putFloat(KEY_SWITCH_KNOB_CORNER, clamped).apply()
        _config.value = _config.value.copy(switchKnobCornerDp = clamped)
    }

    fun resetStudio(context: Context) {
        val defaults = ThemeStudioConfig()
        val prefs = prefs(context)
        val editor = prefs.edit()
        ThemeColorSlot.entries.forEach { editor.remove(it.prefKey) }
        ThemeBorderSlot.entries.forEach { editor.putFloat(it.prefKey, defaults.borderDpFor(it)) }
        ThemeCornerSlot.entries.forEach { editor.putFloat(it.prefKey, defaults.cornerDpFor(it)) }
        editor.putFloat(KEY_VIEWPORT_MARGIN, defaults.viewportMarginDp)
        editor.putFloat(KEY_SWITCH_TRACK_CORNER, defaults.switchTrackCornerDp)
        editor.putFloat(KEY_SWITCH_KNOB_CORNER, defaults.switchKnobCornerDp)
        editor.putInt(KEY_SCHEMA, SCHEMA_VERSION)
        editor.remove(KEY_COLOR_HISTORY)
        editor.putBoolean(KEY_DYNAMIC, false)
        editor.putBoolean(KEY_EXTRA_DARK, false)
        editor.apply()
        val cleared = ThemeColorSlot.entries.fold(_config.value) { acc, slot ->
            acc.withColorSlot(slot, null)
        }.copy(
            colorHistory = emptyList(),
            extraDarkEnabled = false,
            dynamicColorEnabled = false
        )
        val withBorders = ThemeBorderSlot.entries.fold(cleared) { acc, slot ->
            acc.withBorderDp(slot, defaults.borderDpFor(slot))
        }
        val withCorners = ThemeCornerSlot.entries.fold(withBorders) { acc, slot ->
            acc.withCornerDp(slot, defaults.cornerDpFor(slot))
        }
        _config.value = withCorners.copy(
            viewportMarginDp = defaults.viewportMarginDp,
            switchTrackCornerDp = defaults.switchTrackCornerDp,
            switchKnobCornerDp = defaults.switchKnobCornerDp
        )
    }

    fun snapshotDynamicIntoStudio(context: Context, live: ResolvedThemeColors) {
        val current = _config.value
        if (!current.dynamicColorEnabled) return
        val updated = current.copy(
            dynamicColorEnabled = false,
            accentHex = live.accent.toHexRgb(),
            backgroundHex = live.background.toHexRgb(),
            bottomBarHex = live.bottomBar.toHexRgb(),
            cardHex = live.card.toHexRgb(),
            bentoHex = live.bento.toHexRgb(),
            pillHex = live.pill.toHexRgb(),
            mainTextHex = live.mainText.toHexRgb(),
            cardHeaderTextHex = live.cardHeaderText.toHexRgb(),
            suggestionTextHex = live.suggestionText.toHexRgb(),
            ringTrackHex = live.ringTrack.toHexRgb(),
            ringColorHex = live.ringColor.toHexRgb(),
            borderHex = live.border.toHexRgb(),
            bottomBarActiveIconHex = live.bottomBarActiveIcon.toHexRgb(),
            bottomBarInactiveIconHex = live.bottomBarInactiveIcon.toHexRgb(),
            bentoTextHex = live.bentoText.toHexRgb(),
            buttonTextHex = live.buttonText.toHexRgb(),
            segmentedActiveTextHex = live.segmentedActiveText.toHexRgb(),
            segmentedInactiveTextHex = live.segmentedInactiveText.toHexRgb(),
            pillTextHex = live.pillText.toHexRgb(),
            fastingWindowBarHex = live.fastingWindowBar.toHexRgb(),
            eatingWindowBarHex = live.eatingWindowBar.toHexRgb(),
            primaryButtonHex = live.primaryButton.toHexRgb(),
            primaryButtonTextHex = live.primaryButtonText.toHexRgb(),
            secondaryButtonHex = if (live.secondaryButton.alpha == 0f) null else live.secondaryButton.toHexRgb(),
            secondaryButtonTextHex = live.secondaryButtonText.toHexRgb(),
            bigButtonHex = live.bigButton.toHexRgb(),
            segmentedActiveHex = live.segmentedActive.toHexRgb(),
            segmentedInactiveHex = live.segmentedInactive.toHexRgb(),
            switchActiveTrackHex = live.switchActiveTrack.toHexRgb(),
            switchInactiveTrackHex = live.switchInactiveTrack.toHexRgb(),
            switchKnobHex = live.switchKnob.toHexRgb()
        )
        val editor = prefs(context).edit()
        editor.putBoolean(KEY_DYNAMIC, false)
        ThemeColorSlot.entries.forEach { slot ->
            editor.putString(slot.prefKey, updated.colorHexFor(slot))
        }
        editor.apply()
        _config.value = updated
    }

    private fun parseHistory(raw: String?): List<String> =
        raw?.split(",")
            ?.mapNotNull { parseHexColor(it)?.toHexRgb() }
            ?.distinct()
            ?.take(4)
            ?: emptyList()

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
