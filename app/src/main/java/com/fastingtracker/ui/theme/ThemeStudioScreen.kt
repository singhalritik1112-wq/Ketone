@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.fastingtracker.ui.theme

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fastingtracker.R
import com.fastingtracker.domain.model.AppTheme
import com.fastingtracker.presentation.settings.SettingsViewModel
import com.fastingtracker.ui.components.KetoneSegmentedBar
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private enum class StudioCategory { COLORS, CORNERS, BORDERS }

@Composable
fun ThemeStudioScreen(
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    var category by remember { mutableStateOf(StudioCategory.COLORS) }
    var pickerSlot by remember { mutableStateOf<ThemeColorSlot?>(null) }
    var resetConfirm by remember { mutableStateOf(false) }

    fun applyColorSlot(slot: ThemeColorSlot, hex: String?) {
        if (studio.dynamicColorEnabled) {
            ThemeStudioStore.snapshotDynamicIntoStudio(context, resolved)
        }
        ThemeStudioStore.updateColorSlot(context, slot, hex)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = studio.viewportMarginDp.dp,
                end = studio.viewportMarginDp.dp,
                top = 16.dp,
                bottom = AppFloatingBarClearance + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                val categories = listOf(
                    StudioCategory.COLORS to stringResource(R.string.theme_studio_colors),
                    StudioCategory.CORNERS to stringResource(R.string.theme_studio_corners),
                    StudioCategory.BORDERS to stringResource(R.string.theme_studio_borders)
                )
                KetoneSegmentedBar(
                    options = categories.map { it.second },
                    selectedIndex = category.ordinal,
                    onSelect = { index ->
                        category = StudioCategory.entries.getOrElse(index) { StudioCategory.COLORS }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                when (category) {
                    StudioCategory.COLORS -> ColorsCategory(
                        studio = studio,
                        resolved = resolved,
                        onPick = { pickerSlot = it },
                        onResetSlot = { slot ->
                            ThemeStudioStore.updateColorSlot(context, slot, null)
                        }
                    )
                    StudioCategory.CORNERS -> CornersCategory(
                        studio = studio,
                        resolved = resolved,
                        onIncrement = { slot, value ->
                            ThemeStudioStore.updateCornerDp(context, slot, value)
                        },
                        onResetSlot = { slot ->
                            ThemeStudioStore.updateCornerDp(
                                context,
                                slot,
                                ThemeStudioConfig().cornerDpFor(slot)
                            )
                        }
                    )
                    StudioCategory.BORDERS -> BordersCategory(
                        studio = studio,
                        resolved = resolved,
                        onIncrement = { slot, value ->
                            ThemeStudioStore.updateBorderDp(context, slot, value)
                        },
                        onResetSlot = { slot ->
                            ThemeStudioStore.updateBorderDp(
                                context,
                                slot,
                                ThemeStudioConfig().borderDpFor(slot)
                            )
                        }
                    )
                }
            }

            if (category == StudioCategory.CORNERS) {
                item {
                    LayoutCard()
                }
            }

            if (category == StudioCategory.COLORS) {
                item {
                    AppearanceCard(
                        selectedTheme = settingsUiState.theme,
                        extraDarkEnabled = studio.extraDarkEnabled,
                        onThemeSelected = { index ->
                            when (index) {
                                0 -> {
                                    settingsViewModel.onThemeChange(AppTheme.SYSTEM)
                                    ThemeStudioStore.setExtraDark(context, false)
                                }
                                1 -> {
                                    settingsViewModel.onThemeChange(AppTheme.LIGHT)
                                    ThemeStudioStore.setExtraDark(context, false)
                                }
                                2 -> {
                                    settingsViewModel.onThemeChange(AppTheme.DARK)
                                    ThemeStudioStore.setExtraDark(context, false)
                                }
                                3 -> {
                                    settingsViewModel.onThemeChange(AppTheme.DARK)
                                    ThemeStudioStore.setExtraDark(context, true)
                                }
                            }
                        }
                    )
                }
            }

            item {
                KetonePrimaryButton(
                    text = "Reset",
                    onClick = { resetConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(AppControlBarHeight)
                )
            }
        }
    }

    pickerSlot?.let { slot ->
        ColorPickerDialog(
            slotLabel = colorSlotLabel(slot),
            initialHex = themeSlotColor(slot, resolved).toHexRgb(),
            onDismiss = { pickerSlot = null },
            onApply = { hex ->
                applyColorSlot(slot, hex)
                pickerSlot = null
            }
        )
    }

    if (resetConfirm) {
        AlertDialog(
            onDismissRequest = { resetConfirm = false },
            shape = RoundedCornerShape(studio.sheetCornerDp.dp),
            containerColor = resolved.card,
            title = {
                Text(
                    text = stringResource(R.string.studio_reset_confirm_title),
                    color = resolved.cardHeaderText
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.studio_reset_confirm_message),
                    color = resolved.mainText
                )
            },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KetoneSecondaryButton(
                        text = stringResource(R.string.cancel),
                        onClick = { resetConfirm = false },
                        modifier = Modifier.weight(1f)
                    )
                    KetonePrimaryButton(
                        text = stringResource(R.string.color_picker_reset),
                        onClick = {
                            ThemeStudioStore.resetStudio(context)
                            resetConfirm = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        )
    }
}

@Composable
private fun colorSlotLabel(slot: ThemeColorSlot): String = when (slot) {
    ThemeColorSlot.RING_COLOR -> "Ring Color"
    ThemeColorSlot.BOTTOM_BAR_ACTIVE_ICON -> "Tab Active"
    ThemeColorSlot.BOTTOM_BAR_INACTIVE_ICON -> "Tab Inactive"
    ThemeColorSlot.BENTO_TEXT -> "Bento Text"
    ThemeColorSlot.BUTTON_TEXT -> "Big Btn Text"
    ThemeColorSlot.SEGMENTED_ACTIVE_TEXT -> "Seg Active Txt"
    ThemeColorSlot.SEGMENTED_INACTIVE_TEXT -> "Seg Inactive Txt"
    ThemeColorSlot.PILL_TEXT -> "Pill Text"
    ThemeColorSlot.BIG_BUTTON -> "Big Button"
    ThemeColorSlot.SEGMENTED_ACTIVE -> "Seg Active"
    ThemeColorSlot.SEGMENTED_INACTIVE -> "Seg Inactive"
    ThemeColorSlot.SWITCH_ACTIVE_TRACK -> "Switch On"
    ThemeColorSlot.SWITCH_INACTIVE_TRACK -> "Switch Off"
    ThemeColorSlot.SWITCH_KNOB -> "Switch Knob"
    ThemeColorSlot.FASTING_WINDOW_BAR -> "Fasting Bar"
    ThemeColorSlot.EATING_WINDOW_BAR -> "Eating Bar"
    ThemeColorSlot.PRIMARY_BUTTON -> "Primary Btn"
    ThemeColorSlot.PRIMARY_BUTTON_TEXT -> "Primary Txt"
    ThemeColorSlot.SECONDARY_BUTTON -> "Secondary Btn"
    ThemeColorSlot.SECONDARY_BUTTON_TEXT -> "Secondary Txt"
    else -> stringResource(themeColorSlotLabelRes(slot))
}

private fun contrastingOnColor(color: Color): Color =
    if (color.luminance() > 0.5f) Color(0xFF111113) else Color.White

@Composable
private fun LayoutCard() {
    val context = LocalContext.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    StudioGroupCard(title = "LAYOUT") {
        CornerStepperRow(
            label = "Viewport Margin",
            value = studio.viewportMarginDp,
            previewColor = resolved.background,
            previewBorderDp = 1f,
            resolved = resolved,
            minValue = 8f,
            maxValue = 32f,
            onValueChange = { value ->
                ThemeStudioStore.updateViewportMarginDp(
                    context,
                    value.roundToInt().toFloat().coerceIn(8f, 32f)
                )
            },
            onReset = {
                ThemeStudioStore.updateViewportMarginDp(
                    context,
                    ThemeStudioConfig().viewportMarginDp
                )
            }
        )
    }
}

@Composable
private fun AppearanceCard(
    selectedTheme: AppTheme,
    extraDarkEnabled: Boolean,
    onThemeSelected: (Int) -> Unit
) {
    val context = LocalContext.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val selectedIndex = if (extraDarkEnabled) {
        3
    } else {
        when (selectedTheme) {
            AppTheme.SYSTEM -> 0
            AppTheme.LIGHT -> 1
            AppTheme.DARK -> 2
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(studio.cardCornerDp.dp),
        color = resolved.card,
        border = if (studio.cardBorderDp > 0f) {
            BorderStroke(studio.cardBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            KetoneSectionHeader(text = stringResource(R.string.settings_appearance))
            Spacer(modifier = Modifier.height(12.dp))
            KetoneSegmentedBar(
                options = listOf("System", "Light", "Dark", "OLED"),
                selectedIndex = selectedIndex,
                onSelect = onThemeSelected,
                modifier = Modifier.fillMaxWidth()
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.dynamic_color_title),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = resolved.mainText
                    )
                    KetoneSwitch(
                        checked = studio.dynamicColorEnabled,
                        onCheckedChange = { enabled ->
                            ThemeStudioStore.setDynamicColor(context, enabled)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(studio.cardCornerDp.dp),
        color = resolved.card,
        border = if (studio.cardBorderDp > 0f) {
            BorderStroke(studio.cardBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            KetoneSectionHeader(text = title)
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 0.75.dp, color = resolved.border)
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun ColorsCategory(
    resolved: ResolvedThemeColors,
    studio: ThemeStudioConfig,
    onPick: (ThemeColorSlot) -> Unit,
    onResetSlot: (ThemeColorSlot) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(studio.cardCornerDp.dp),
        color = resolved.card,
        border = if (studio.cardBorderDp > 0f) {
            BorderStroke(studio.cardBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            SwatchSection(
                title = "ACCENT & CONTROLS",
                items = listOf(
                    ThemeColorSlot.ACCENT to "Accent",
                    ThemeColorSlot.RING_COLOR to "Ring Color",
                    ThemeColorSlot.BIG_BUTTON to "Big Button",
                    ThemeColorSlot.SEGMENTED_ACTIVE to "Seg Active",
                    ThemeColorSlot.SEGMENTED_INACTIVE to "Seg Inactive",
                    ThemeColorSlot.SWITCH_ACTIVE_TRACK to "Switch On",
                    ThemeColorSlot.SWITCH_INACTIVE_TRACK to "Switch Off",
                    ThemeColorSlot.SWITCH_KNOB to "Switch Knob",
                    ThemeColorSlot.RING_TRACK to "Ring Track",
                    ThemeColorSlot.BORDER to "Borders",
                    ThemeColorSlot.FASTING_WINDOW_BAR to "Fasting Bar",
                    ThemeColorSlot.EATING_WINDOW_BAR to "Eating Bar",
                    ThemeColorSlot.PRIMARY_BUTTON to "Primary Btn",
                    ThemeColorSlot.SECONDARY_BUTTON to "Secondary Btn"
                ),
                resolved = resolved,
                onPick = onPick,
                onLongPress = { slot ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onResetSlot(slot)
                }
            )
            SectionDivider(resolved)
            SwatchSection(
                title = "SURFACES & TAB BAR",
                items = listOf(
                    ThemeColorSlot.BACKGROUND to "Background",
                    ThemeColorSlot.CARD to "Cards",
                    ThemeColorSlot.BENTO to "Bento",
                    ThemeColorSlot.BOTTOM_BAR to "Bottom Bar",
                    ThemeColorSlot.PILL to "Pills",
                    ThemeColorSlot.BOTTOM_BAR_ACTIVE_ICON to "Tab Active",
                    ThemeColorSlot.BOTTOM_BAR_INACTIVE_ICON to "Tab Inactive"
                ),
                resolved = resolved,
                onPick = onPick,
                onLongPress = { slot ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onResetSlot(slot)
                }
            )
            SectionDivider(resolved)
            SwatchSection(
                title = "TEXT",
                items = listOf(
                    ThemeColorSlot.MAIN_TEXT to "Main Text",
                    ThemeColorSlot.CARD_HEADER_TEXT to "Card Header",
                    ThemeColorSlot.SUGGESTION_TEXT to "Suggestion",
                    ThemeColorSlot.BENTO_TEXT to "Bento Text",
                    ThemeColorSlot.BUTTON_TEXT to "Big Btn Text",
                    ThemeColorSlot.SEGMENTED_ACTIVE_TEXT to "Seg Active Txt",
                    ThemeColorSlot.SEGMENTED_INACTIVE_TEXT to "Seg Inactive Txt",
                    ThemeColorSlot.PILL_TEXT to "Pill Text",
                    ThemeColorSlot.PRIMARY_BUTTON_TEXT to "Primary Txt",
                    ThemeColorSlot.SECONDARY_BUTTON_TEXT to "Secondary Txt"
                ),
                resolved = resolved,
                onPick = onPick,
                onLongPress = { slot ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onResetSlot(slot)
                }
            )
        }
    }
}

@Composable
private fun SectionDivider(resolved: ResolvedThemeColors) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
            .height(0.5.dp)
            .background(resolved.border)
    )
}

@Composable
private fun SwatchSection(
    title: String,
    items: List<Pair<ThemeColorSlot, String>>,
    resolved: ResolvedThemeColors,
    onPick: (ThemeColorSlot) -> Unit,
    onLongPress: (ThemeColorSlot) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        KetoneSectionHeader(text = title)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            items.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { (slot, label) ->
                        ColorSwatchCell(
                            label = label,
                            color = themeSlotColor(slot, resolved),
                            onClick = { onPick(slot) },
                            onLongClick = { onLongPress(slot) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchCell(
    label: String,
    color: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val resolved = LocalResolvedThemeColors.current
    val isDark = resolved.background.luminance() < 0.5f || resolved.background == Color.Black
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.18f)
    } else {
        Color.Black.copy(alpha = 0.14f)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(color)
                .border(1.dp, borderColor, CircleShape)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = resolved.mainText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CornersCategory(
    studio: ThemeStudioConfig,
    resolved: ResolvedThemeColors,
    onIncrement: (ThemeCornerSlot, Float) -> Unit,
    onResetSlot: (ThemeCornerSlot) -> Unit
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StudioGroupCard(title = stringResource(R.string.studio_group_containers)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf(ThemeCornerSlot.CARD, ThemeCornerSlot.BENTO, ThemeCornerSlot.SHEET).forEach { slot ->
                    CornerStepperRow(
                        label = cornerSlotLabel(slot),
                        value = studio.cornerDpFor(slot),
                        previewColor = cornerPreviewColor(slot, resolved),
                        previewBorderDp = borderDpForCornerSlot(slot, studio),
                        resolved = resolved,
                        onValueChange = { value ->
                            onIncrement(slot, value.roundToInt().toFloat().coerceIn(0f, 32f))
                        },
                        onReset = { onResetSlot(slot) }
                    )
                }
            }
        }
        StudioGroupCard(title = stringResource(R.string.studio_group_controls)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf(
                    ThemeCornerSlot.BUTTON,
                    ThemeCornerSlot.PRIMARY_BUTTON,
                    ThemeCornerSlot.SECONDARY_BUTTON,
                    ThemeCornerSlot.PILL,
                    ThemeCornerSlot.SEGMENTED,
                    ThemeCornerSlot.BOTTOM_BAR
                ).forEach { slot ->
                    CornerStepperRow(
                        label = cornerSlotLabel(slot),
                        value = studio.cornerDpFor(slot),
                        previewColor = cornerPreviewColor(slot, resolved),
                        previewBorderDp = borderDpForCornerSlot(slot, studio),
                        resolved = resolved,
                        onValueChange = { value ->
                            onIncrement(slot, value.roundToInt().toFloat().coerceIn(0f, 32f))
                        },
                        onReset = { onResetSlot(slot) }
                    )
                }
                CornerStepperRow(
                    label = "Switch Pill",
                    value = studio.switchTrackCornerDp,
                    previewColor = resolved.switchActiveTrack,
                    previewBorderDp = studio.switchBorderDp,
                    resolved = resolved,
                    minValue = 0f,
                    maxValue = 16f,
                    onValueChange = { value ->
                        ThemeStudioStore.updateSwitchTrackCornerDp(
                            context,
                            value.roundToInt().toFloat().coerceIn(0f, 16f)
                        )
                    },
                    onReset = {
                        ThemeStudioStore.updateSwitchTrackCornerDp(
                            context,
                            ThemeStudioConfig().switchTrackCornerDp
                        )
                    }
                )
                CornerStepperRow(
                    label = "Switch Knob",
                    value = studio.switchKnobCornerDp,
                    previewColor = resolved.switchKnob,
                    previewBorderDp = 0f,
                    resolved = resolved,
                    minValue = 0f,
                    maxValue = 16f,
                    onValueChange = { value ->
                        ThemeStudioStore.updateSwitchKnobCornerDp(
                            context,
                            value.roundToInt().toFloat().coerceIn(0f, 16f)
                        )
                    },
                    onReset = {
                        ThemeStudioStore.updateSwitchKnobCornerDp(
                            context,
                            ThemeStudioConfig().switchKnobCornerDp
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun cornerSlotLabel(slot: ThemeCornerSlot): String = when (slot) {
    ThemeCornerSlot.BUTTON -> "Big Buttons"
    ThemeCornerSlot.PRIMARY_BUTTON -> "Primary Btn"
    ThemeCornerSlot.SECONDARY_BUTTON -> "Secondary Btn"
    else -> stringResource(themeCornerSlotLabelRes(slot))
}

private const val CORNER_STEP = 1f
private const val BORDER_STEP = 0.1f

@Composable
private fun ElementPreviewCircle(
    fill: Color,
    borderDp: Float,
    resolved: ResolvedThemeColors
) {
    val hasBorder = borderDp > 0f
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(fill)
            .border(
                width = if (hasBorder) borderDp.dp else 0.75.dp,
                color = if (hasBorder) resolved.border else resolved.border.copy(alpha = 0.45f),
                shape = CircleShape
            )
    )
}

@Composable
private fun CornerStepperRow(
    label: String,
    value: Float,
    previewColor: Color,
    previewBorderDp: Float,
    resolved: ResolvedThemeColors,
    minValue: Float = 0f,
    maxValue: Float = 32f,
    onValueChange: (Float) -> Unit,
    onReset: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val sliderSteps = (((maxValue - minValue) / CORNER_STEP).roundToInt() - 1).coerceAtLeast(0)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReset()
                        }
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ElementPreviewCircle(
                    fill = previewColor,
                    borderDp = previewBorderDp,
                    resolved = resolved
                )
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = resolved.mainText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ValueStepperPill(
                value = value,
                isDecimal = false,
                step = CORNER_STEP,
                minValue = minValue,
                maxValue = maxValue,
                resolved = resolved,
                onValueChange = onValueChange
            )
        }
        Slider(
            value = value.coerceIn(minValue, maxValue),
            onValueChange = { raw ->
                val snapped = raw.roundToInt().toFloat().coerceIn(minValue, maxValue)
                if (snapped != value) onValueChange(snapped)
            },
            valueRange = minValue..maxValue,
            steps = sliderSteps,
            colors = SliderDefaults.colors(
                thumbColor = resolved.accent,
                activeTrackColor = resolved.accent,
                inactiveTrackColor = resolved.ringTrack,
                activeTickColor = resolved.primaryButtonText.copy(alpha = 0.55f),
                inactiveTickColor = resolved.suggestionText.copy(alpha = 0.55f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BordersCategory(
    studio: ThemeStudioConfig,
    resolved: ResolvedThemeColors,
    onIncrement: (ThemeBorderSlot, Float) -> Unit,
    onResetSlot: (ThemeBorderSlot) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StudioGroupCard(title = stringResource(R.string.studio_group_containers)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf(ThemeBorderSlot.CARD, ThemeBorderSlot.BENTO).forEach { slot ->
                    BorderStepperRow(
                        label = stringResource(themeBorderSlotLabelRes(slot)),
                        value = studio.borderDpFor(slot),
                        previewColor = borderPreviewColor(slot, resolved),
                        resolved = resolved,
                        onValueChange = { value ->
                            onIncrement(slot, snapBorder(value))
                        },
                        onReset = { onResetSlot(slot) }
                    )
                }
            }
        }
        StudioGroupCard(title = stringResource(R.string.studio_group_controls)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf(
                    ThemeBorderSlot.BUTTON,
                    ThemeBorderSlot.PILL,
                    ThemeBorderSlot.SEGMENTED,
                    ThemeBorderSlot.BOTTOM_BAR,
                    ThemeBorderSlot.SWITCH
                ).forEach { slot ->
                    BorderStepperRow(
                        label = stringResource(themeBorderSlotLabelRes(slot)),
                        value = studio.borderDpFor(slot),
                        previewColor = borderPreviewColor(slot, resolved),
                        resolved = resolved,
                        onValueChange = { value ->
                            onIncrement(slot, snapBorder(value))
                        },
                        onReset = { onResetSlot(slot) }
                    )
                }
            }
        }
    }
}

private fun snapBorder(value: Float): Float =
    ((value * 10f).roundToInt() / 10f).coerceIn(0f, 3.0f)

@Composable
private fun BorderStepperRow(
    label: String,
    value: Float,
    previewColor: Color,
    resolved: ResolvedThemeColors,
    onValueChange: (Float) -> Unit,
    onReset: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReset()
                        }
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ElementPreviewCircle(
                    fill = previewColor,
                    borderDp = value,
                    resolved = resolved
                )
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = resolved.mainText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ValueStepperPill(
                value = value,
                isDecimal = true,
                step = BORDER_STEP,
                minValue = 0f,
                maxValue = 3f,
                resolved = resolved,
                onValueChange = onValueChange
            )
        }
        Slider(
            value = value.coerceIn(0f, 3f),
            onValueChange = { raw ->
                val snapped = ((raw * 10f).roundToInt() / 10f).coerceIn(0f, 3f)
                if (snapped != value) onValueChange(snapped)
            },
            valueRange = 0f..3f,
            steps = 29,
            colors = SliderDefaults.colors(
                thumbColor = resolved.accent,
                activeTrackColor = resolved.accent,
                inactiveTrackColor = resolved.ringTrack,
                activeTickColor = resolved.primaryButtonText.copy(alpha = 0.55f),
                inactiveTickColor = resolved.suggestionText.copy(alpha = 0.55f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ValueStepperPill(
    value: Float,
    isDecimal: Boolean,
    step: Float,
    minValue: Float,
    maxValue: Float,
    resolved: ResolvedThemeColors,
    onValueChange: (Float) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var hadFocus by remember { mutableStateOf(false) }
    var textFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    fun snap(input: Float): Float = if (isDecimal) {
        ((input * 10f).roundToInt() / 10f).coerceIn(minValue, maxValue)
    } else {
        input.roundToInt().toFloat().coerceIn(minValue, maxValue)
    }

    fun formattedValue(v: Float): String = if (isDecimal) {
        String.format(Locale.US, "%.1f", v)
    } else {
        v.roundToInt().toString()
    }

    fun startEditing() {
        val raw = if (isDecimal) {
            String.format(Locale.US, "%.1f", value)
        } else {
            value.roundToInt().toString()
        }
        textFieldValue = TextFieldValue(
            text = raw,
            selection = TextRange(0, raw.length)
        )
        hadFocus = false
        isEditing = true
    }

    fun parseAndCommit(apply: Boolean): Float? {
        val parsed = textFieldValue.text.trim().replace(',', '.').toFloatOrNull()
        val snapped = if (parsed != null && parsed.isFinite()) snap(parsed) else null
        if (apply && snapped != null) onValueChange(snapped)
        isEditing = false
        hadFocus = false
        focusManager.clearFocus()
        return snapped
    }

    fun stepBy(delta: Float) {
        val base = if (isEditing) {
            parseAndCommit(apply = true) ?: value
        } else {
            value
        }
        onValueChange(snap(base + delta))
    }

    LaunchedEffect(isEditing) {
        if (isEditing) {
            hadFocus = false
            focusRequester.requestFocus()
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HoldableStepperButton(
            icon = Icons.Rounded.Remove,
            contentDescription = stringResource(R.string.action_decrease),
            tint = resolved.mainText,
            onStep = { stepBy(-step) }
        )
        if (isEditing) {
            BasicTextField(
                value = textFieldValue,
                onValueChange = { raw ->
                    val filtered = raw.text
                        .filter { it.isDigit() || it == '.' || it == ',' || it == '-' }
                        .take(6)
                    textFieldValue = TextFieldValue(
                        text = filtered,
                        selection = TextRange(filtered.length)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { parseAndCommit(apply = true) }
                ),
                cursorBrush = SolidColor(resolved.accent),
                textStyle = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = resolved.mainText,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .widthIn(min = 42.dp, max = 56.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            hadFocus = true
                        } else if (hadFocus) {
                            parseAndCommit(apply = true)
                        }
                    }
            )
        } else {
            Text(
                text = formattedValue(value),
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = resolved.mainText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = { startEditing() })
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            )
        }
        HoldableStepperButton(
            icon = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.action_increase),
            tint = resolved.mainText,
            onStep = { stepBy(step) }
        )
    }
}

@Composable
private fun HoldableStepperButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onStep: () -> Unit,
    enabled: Boolean = true
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val currentOnStep = rememberUpdatedState(onStep)
    val currentEnabled = rememberUpdatedState(enabled)
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = Modifier.size(32.dp),
        shape = CircleShape,
        color = resolved.pill,
        border = if (studio.pillBorderDp > 0f) {
            BorderStroke(studio.pillBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    coroutineScope {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            if (currentEnabled.value) {
                                currentOnStep.value()
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            val repeatJob = launch {
                                kotlinx.coroutines.delay(350)
                                while (isActive) {
                                    if (currentEnabled.value) {
                                        currentOnStep.value()
                                    }
                                    kotlinx.coroutines.delay(65)
                                }
                            }
                            try {
                                waitForUpOrCancellation()
                            } finally {
                                repeatJob.cancel()
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(16.dp),
                tint = tint
            )
        }
    }
}

@Composable
private fun ColorPickerDialog(
    slotLabel: String,
    initialHex: String,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val focusManager = LocalFocusManager.current
    val initialColor = remember(initialHex) { parseHexColor(initialHex) ?: Color.Black }
    val initialHsl = remember(initialHex) {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(initialColor.toArgb(), hsl)
        hsl
    }
    var hue by remember(initialHex) { mutableFloatStateOf(initialHsl[0]) }
    var saturation by remember(initialHex) { mutableFloatStateOf(initialHsl[1]) }
    var lightness by remember(initialHex) { mutableFloatStateOf(initialHsl[2]) }
    var hexInput by remember(initialHex) {
        mutableStateOf(String.format(Locale.US, "#%06X", initialColor.toArgb() and 0xFFFFFF))
    }
    val hueDegrees = hue
    val currentColor = Color.hsl(hueDegrees, saturation, lightness)
    val parsedInput = parseHexColor(hexInput)
    fun syncHslFromHex(value: String) {
        val color = parseHexColor(value) ?: return
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(color.toArgb(), hsl)
        hue = hsl[0]
        saturation = hsl[1]
        lightness = hsl[2]
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(studio.sheetCornerDp.dp),
        containerColor = resolved.card,
        title = {
            Text(
                text = slotLabel,
                style = MaterialTheme.typography.titleLarge,
                color = resolved.cardHeaderText
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(currentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentColor.toHexRgb(),
                        color = contrastingOnColor(currentColor),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, resolved.border.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                saturation = (down.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                                lightness = (1f - down.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                                hexInput = Color.hsl(hue, saturation, lightness).toHexRgb()
                                down.consume()
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) break
                                    saturation = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    lightness = (1f - change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                                    hexInput = Color.hsl(hue, saturation, lightness).toHexRgb()
                                    change.consume()
                                }
                            }
                        }
                        .drawWithCache {
                            val horizontal = Brush.horizontalGradient(
                                listOf(Color(0xFF808080), Color.hsl(hueDegrees, 1f, 0.5f))
                            )
                            val vertical = Brush.verticalGradient(
                                0f to Color.White,
                                0.5f to Color.Transparent,
                                1f to Color.Black
                            )
                            val thumbRadius = 8.dp.toPx()
                            val haloRadius = thumbRadius + 1.5.dp.toPx()
                            val outlineStroke = Stroke(width = 1.dp.toPx())
                            onDrawBehind {
                                drawRect(brush = horizontal)
                                drawRect(brush = vertical)
                                val center = Offset(
                                    x = saturation * size.width,
                                    y = (1f - lightness) * size.height
                                )
                                drawCircle(
                                    color = Color.Black.copy(alpha = 0.55f),
                                    radius = haloRadius,
                                    center = center
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = thumbRadius,
                                    center = center
                                )
                                drawCircle(
                                    color = Color.Black.copy(alpha = 0.25f),
                                    radius = thumbRadius,
                                    center = center,
                                    style = outlineStroke
                                )
                            }
                        }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .clip(CircleShape)
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                hue = (down.position.x / size.width.toFloat() * 360f).coerceIn(0f, 360f)
                                hexInput = Color.hsl(hue, saturation, lightness).toHexRgb()
                                down.consume()
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) break
                                    hue = (change.position.x / size.width.toFloat() * 360f).coerceIn(0f, 360f)
                                    hexInput = Color.hsl(hue, saturation, lightness).toHexRgb()
                                    change.consume()
                                }
                            }
                        }
                        .drawWithCache {
                            val spectrum = Brush.horizontalGradient(
                                listOf(
                                    Color.Red,
                                    Color.Yellow,
                                    Color.Green,
                                    Color.Cyan,
                                    Color.Blue,
                                    Color.Magenta,
                                    Color.Red
                                )
                            )
                            onDrawBehind {
                                drawRect(brush = spectrum)
                                val center = Offset(
                                    x = (hue / 360f).coerceIn(0f, 1f) * size.width,
                                    y = size.height / 2f
                                )
                                val thumbRadius = (size.height / 2f - 2.dp.toPx())
                                    .coerceAtLeast(4.dp.toPx())
                                drawCircle(
                                    color = Color.Black.copy(alpha = 0.45f),
                                    radius = thumbRadius + 1.5.dp.toPx(),
                                    center = center
                                )
                                drawCircle(
                                    color = Color.hsl(
                                        hue,
                                        saturation.coerceAtLeast(0.15f),
                                        lightness.coerceIn(0.25f, 0.75f)
                                    ),
                                    radius = thumbRadius,
                                    center = center
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = thumbRadius,
                                    center = center,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }
                )

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val upper = raw.uppercase().take(7)
                        hexInput = upper
                        if (parseHexColor(upper) != null) {
                            syncHslFromHex(upper)
                        }
                    },
                    label = { Text(stringResource(R.string.color_hex_label)) },
                    singleLine = true,
                    isError = parsedInput == null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    modifier = Modifier.fillMaxWidth()
                )

                if (studio.colorHistory.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        studio.colorHistory.take(4).forEach { hex ->
                            val historyColor = parseHexColor(hex) ?: return@forEach
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(historyColor)
                                    .border(1.dp, resolved.border.copy(alpha = 0.9f), CircleShape)
                                    .clickable {
                                        hexInput = hex
                                        syncHslFromHex(hex)
                                    }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KetoneSecondaryButton(
                    text = stringResource(R.string.cancel),
                    onClick = {
                        focusManager.clearFocus()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                KetonePrimaryButton(
                    text = stringResource(R.string.color_picker_apply),
                    onClick = {
                        focusManager.clearFocus()
                        parsedInput?.let { onApply(it.toHexRgb()) }
                    },
                    enabled = parsedInput != null,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    )
}

private fun cornerPreviewColor(slot: ThemeCornerSlot, resolved: ResolvedThemeColors): Color = when (slot) {
    ThemeCornerSlot.CARD -> resolved.card
    ThemeCornerSlot.BENTO -> resolved.bento
    ThemeCornerSlot.BUTTON -> resolved.bigButton
    ThemeCornerSlot.PRIMARY_BUTTON -> resolved.primaryButton
    ThemeCornerSlot.SECONDARY_BUTTON -> resolved.secondaryButton
    ThemeCornerSlot.PILL -> resolved.pill
    ThemeCornerSlot.SEGMENTED -> resolved.pill
    ThemeCornerSlot.BOTTOM_BAR -> resolved.bottomBar
    ThemeCornerSlot.SHEET -> resolved.card
}

private fun borderPreviewColor(slot: ThemeBorderSlot, resolved: ResolvedThemeColors): Color = when (slot) {
    ThemeBorderSlot.CARD -> resolved.card
    ThemeBorderSlot.BENTO -> resolved.bento
    ThemeBorderSlot.BUTTON -> resolved.accent
    ThemeBorderSlot.PILL -> resolved.pill
    ThemeBorderSlot.SEGMENTED -> resolved.pill
    ThemeBorderSlot.BOTTOM_BAR -> resolved.bottomBar
    ThemeBorderSlot.SWITCH -> resolved.switchActiveTrack
}

private fun borderDpForCornerSlot(slot: ThemeCornerSlot, studio: ThemeStudioConfig): Float = when (slot) {
    ThemeCornerSlot.CARD -> studio.cardBorderDp
    ThemeCornerSlot.BENTO -> studio.bentoBorderDp
    ThemeCornerSlot.BUTTON -> studio.buttonBorderDp
    ThemeCornerSlot.PRIMARY_BUTTON -> studio.buttonBorderDp
    ThemeCornerSlot.SECONDARY_BUTTON -> if (studio.secondaryButtonHex == null) {
        maxOf(studio.buttonBorderDp, 1f)
    } else {
        studio.buttonBorderDp
    }
    ThemeCornerSlot.PILL -> studio.pillBorderDp
    ThemeCornerSlot.SEGMENTED -> studio.segmentedBorderDp
    ThemeCornerSlot.BOTTOM_BAR -> studio.bottomBarBorderDp
    ThemeCornerSlot.SHEET -> studio.cardBorderDp
}

private fun themeSlotColor(slot: ThemeColorSlot, resolved: ResolvedThemeColors): Color = when (slot) {
    ThemeColorSlot.ACCENT -> resolved.accent
    ThemeColorSlot.BACKGROUND -> resolved.background
    ThemeColorSlot.BOTTOM_BAR -> resolved.bottomBar
    ThemeColorSlot.CARD -> resolved.card
    ThemeColorSlot.BENTO -> resolved.bento
    ThemeColorSlot.PILL -> resolved.pill
    ThemeColorSlot.MAIN_TEXT -> resolved.mainText
    ThemeColorSlot.CARD_HEADER_TEXT -> resolved.cardHeaderText
    ThemeColorSlot.SUGGESTION_TEXT -> resolved.suggestionText
    ThemeColorSlot.RING_TRACK -> resolved.ringTrack
    ThemeColorSlot.RING_COLOR -> resolved.ringColor
    ThemeColorSlot.BORDER -> resolved.border
    ThemeColorSlot.BOTTOM_BAR_ACTIVE_ICON -> resolved.bottomBarActiveIcon
    ThemeColorSlot.BOTTOM_BAR_INACTIVE_ICON -> resolved.bottomBarInactiveIcon
    ThemeColorSlot.BENTO_TEXT -> resolved.bentoText
    ThemeColorSlot.BUTTON_TEXT -> resolved.buttonText
    ThemeColorSlot.SEGMENTED_ACTIVE_TEXT -> resolved.segmentedActiveText
    ThemeColorSlot.SEGMENTED_INACTIVE_TEXT -> resolved.segmentedInactiveText
    ThemeColorSlot.PILL_TEXT -> resolved.pillText
    ThemeColorSlot.BIG_BUTTON -> resolved.bigButton
    ThemeColorSlot.SEGMENTED_ACTIVE -> resolved.segmentedActive
    ThemeColorSlot.SEGMENTED_INACTIVE -> resolved.segmentedInactive
    ThemeColorSlot.SWITCH_ACTIVE_TRACK -> resolved.switchActiveTrack
    ThemeColorSlot.SWITCH_INACTIVE_TRACK -> resolved.switchInactiveTrack
    ThemeColorSlot.SWITCH_KNOB -> resolved.switchKnob
    ThemeColorSlot.FASTING_WINDOW_BAR -> resolved.fastingWindowBar
    ThemeColorSlot.EATING_WINDOW_BAR -> resolved.eatingWindowBar
    ThemeColorSlot.PRIMARY_BUTTON -> resolved.primaryButton
    ThemeColorSlot.PRIMARY_BUTTON_TEXT -> resolved.primaryButtonText
    ThemeColorSlot.SECONDARY_BUTTON -> resolved.secondaryButton
    ThemeColorSlot.SECONDARY_BUTTON_TEXT -> resolved.secondaryButtonText
}

private fun themeColorSlotLabelRes(slot: ThemeColorSlot): Int = when (slot) {
    ThemeColorSlot.ACCENT -> R.string.studio_label_accent
    ThemeColorSlot.BACKGROUND -> R.string.studio_label_background
    ThemeColorSlot.BOTTOM_BAR -> R.string.studio_label_bottom_bar
    ThemeColorSlot.CARD -> R.string.studio_label_cards
    ThemeColorSlot.BENTO -> R.string.studio_label_bento
    ThemeColorSlot.PILL -> R.string.studio_label_pills
    ThemeColorSlot.MAIN_TEXT -> R.string.studio_label_main_text
    ThemeColorSlot.CARD_HEADER_TEXT -> R.string.studio_label_card_header
    ThemeColorSlot.SUGGESTION_TEXT -> R.string.studio_label_suggestion_text
    ThemeColorSlot.RING_TRACK -> R.string.studio_label_ring_track
    ThemeColorSlot.RING_COLOR -> R.string.studio_label_accent
    ThemeColorSlot.BORDER -> R.string.studio_label_borders
    ThemeColorSlot.BOTTOM_BAR_ACTIVE_ICON -> R.string.studio_label_accent
    ThemeColorSlot.BOTTOM_BAR_INACTIVE_ICON -> R.string.studio_label_accent
    ThemeColorSlot.BENTO_TEXT -> R.string.studio_label_main_text
    ThemeColorSlot.BUTTON_TEXT -> R.string.studio_label_main_text
    ThemeColorSlot.SEGMENTED_ACTIVE_TEXT -> R.string.studio_label_main_text
    ThemeColorSlot.SEGMENTED_INACTIVE_TEXT -> R.string.studio_label_main_text
    ThemeColorSlot.PILL_TEXT -> R.string.studio_label_main_text
    ThemeColorSlot.BIG_BUTTON -> R.string.studio_label_accent
    ThemeColorSlot.SEGMENTED_ACTIVE -> R.string.studio_label_accent
    ThemeColorSlot.SEGMENTED_INACTIVE -> R.string.studio_label_cards
    ThemeColorSlot.SWITCH_ACTIVE_TRACK -> R.string.studio_label_accent
    ThemeColorSlot.SWITCH_INACTIVE_TRACK -> R.string.studio_label_pills
    ThemeColorSlot.SWITCH_KNOB -> R.string.studio_label_cards
    ThemeColorSlot.FASTING_WINDOW_BAR -> R.string.studio_label_accent
    ThemeColorSlot.EATING_WINDOW_BAR -> R.string.studio_label_accent
    ThemeColorSlot.PRIMARY_BUTTON -> R.string.studio_label_buttons
    ThemeColorSlot.PRIMARY_BUTTON_TEXT -> R.string.studio_label_main_text
    ThemeColorSlot.SECONDARY_BUTTON -> R.string.studio_label_buttons
    ThemeColorSlot.SECONDARY_BUTTON_TEXT -> R.string.studio_label_main_text
}

private fun themeBorderSlotLabelRes(slot: ThemeBorderSlot): Int = when (slot) {
    ThemeBorderSlot.CARD -> R.string.studio_label_cards
    ThemeBorderSlot.BUTTON -> R.string.studio_label_buttons
    ThemeBorderSlot.PILL -> R.string.studio_label_pills
    ThemeBorderSlot.SEGMENTED -> R.string.studio_label_segmented
    ThemeBorderSlot.BENTO -> R.string.studio_label_bento
    ThemeBorderSlot.BOTTOM_BAR -> R.string.studio_label_bottom_bar
    ThemeBorderSlot.SWITCH -> R.string.studio_label_switches
}

private fun themeCornerSlotLabelRes(slot: ThemeCornerSlot): Int = when (slot) {
    ThemeCornerSlot.CARD -> R.string.studio_label_cards
    ThemeCornerSlot.BUTTON -> R.string.studio_label_buttons
    ThemeCornerSlot.PILL -> R.string.studio_label_pills
    ThemeCornerSlot.SEGMENTED -> R.string.studio_label_segmented
    ThemeCornerSlot.BENTO -> R.string.studio_label_bento
    ThemeCornerSlot.BOTTOM_BAR -> R.string.studio_label_bottom_bar
    ThemeCornerSlot.SHEET -> R.string.studio_label_sheets
    ThemeCornerSlot.PRIMARY_BUTTON -> R.string.studio_label_buttons
    ThemeCornerSlot.SECONDARY_BUTTON -> R.string.studio_label_buttons
}
