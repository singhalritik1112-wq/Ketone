@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.fastingtracker.ui.theme

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.hsl
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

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
    var precisionCornerSlot by remember { mutableStateOf<ThemeCornerSlot?>(null) }
    var precisionBorderSlot by remember { mutableStateOf<ThemeBorderSlot?>(null) }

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
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = AppFloatingBarClearance + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                AppearanceCard(
                    selectedTheme = settingsUiState.theme,
                    onThemeChange = settingsViewModel::onThemeChange
                )
            }

            item {
                val categories = listOf(
                    StudioCategory.COLORS to R.string.theme_studio_colors,
                    StudioCategory.CORNERS to R.string.theme_studio_corners,
                    StudioCategory.BORDERS to R.string.theme_studio_borders
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    categories.forEachIndexed { index, (cat, labelRes) ->
                        SegmentedButton(
                            selected = category == cat,
                            onClick = { category = cat },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = categories.size,
                                baseShape = RoundedCornerShape(studio.segmentedCornerDp.dp)
                            ),
                            border = if (studio.segmentedBorderDp > 0f) {
                                BorderStroke(studio.segmentedBorderDp.dp, resolved.border)
                            } else {
                                BorderStroke(0.dp, Color.Transparent)
                            },
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = resolved.accent,
                                activeContentColor = contrastingOnColor(resolved.accent),
                                inactiveContainerColor = resolved.pill,
                                inactiveContentColor = resolved.mainText
                            )
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            item {
                when (category) {
                    StudioCategory.COLORS -> ColorsCategory(
                        resolved = resolved,
                        studio = studio,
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
                        onReadoutClick = { precisionCornerSlot = it },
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
                        onReadoutClick = { precisionBorderSlot = it },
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

            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(onClick = { resetConfirm = true }) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = resolved.mainText
                        )
                    }
                }
            }
        }
    }

    pickerSlot?.let { slot ->
        ColorPickerDialog(
            slotLabel = stringResource(themeColorSlotLabelRes(slot)),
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
                TextButton(
                    onClick = {
                        ThemeStudioStore.resetStudio(context)
                        resetConfirm = false
                    }
                ) {
                    Text(stringResource(R.string.color_picker_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { resetConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    precisionCornerSlot?.let { slot ->
        PrecisionInputDialog(
            title = "${stringResource(themeCornerSlotLabelRes(slot))} corner",
            initialValue = studio.cornerDpFor(slot),
            range = 0f..32f,
            isDecimal = false,
            rangeText = "0 – 32 dp",
            formatInitial = { String.format(Locale.US, "%.0f", it) },
            onDismiss = { precisionCornerSlot = null },
            onApply = { value ->
                ThemeStudioStore.updateCornerDp(context, slot, value)
                precisionCornerSlot = null
            }
        )
    }

    precisionBorderSlot?.let { slot ->
        PrecisionInputDialog(
            title = "${stringResource(themeBorderSlotLabelRes(slot))} border",
            initialValue = studio.borderDpFor(slot),
            range = 0f..3f,
            isDecimal = true,
            rangeText = "0.0 – 3.0 dp",
            formatInitial = { String.format(Locale.US, "%.1f", it) },
            onDismiss = { precisionBorderSlot = null },
            onApply = { value ->
                ThemeStudioStore.updateBorderDp(context, slot, value)
                precisionBorderSlot = null
            }
        )
    }
}

private fun contrastingOnColor(color: Color): Color =
    if (color.luminance() > 0.5f) Color(0xFF111113) else Color.White

@Composable
private fun AppearanceCard(
    selectedTheme: AppTheme,
    onThemeChange: (AppTheme) -> Unit
) {
    val context = LocalContext.current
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
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = stringResource(R.string.settings_appearance),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = resolved.cardHeaderText
            )
            Spacer(modifier = Modifier.height(12.dp))
            val themes = listOf(
                AppTheme.SYSTEM to R.string.theme_system,
                AppTheme.LIGHT to R.string.theme_light,
                AppTheme.DARK to R.string.theme_dark
            )
            val segmentedShape = RoundedCornerShape(studio.segmentedCornerDp.dp)
            val segmentedBorder = if (studio.segmentedBorderDp > 0f) {
                BorderStroke(studio.segmentedBorderDp.dp, resolved.border)
            } else {
                BorderStroke(0.dp, Color.Transparent)
            }
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                themes.forEachIndexed { index, (theme, labelRes) ->
                    SegmentedButton(
                        selected = selectedTheme == theme,
                        onClick = { onThemeChange(theme) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = themes.size,
                            baseShape = segmentedShape
                        ),
                        border = segmentedBorder,
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = resolved.accent,
                            activeContentColor = contrastingOnColor(resolved.accent),
                            inactiveContainerColor = resolved.pill,
                            inactiveContentColor = resolved.mainText
                        )
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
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
                    Switch(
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
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = resolved.cardHeaderText
            )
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
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (studio.dynamicColorEnabled) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(studio.pillCornerDp.dp),
                color = resolved.pill,
                border = if (studio.pillBorderDp > 0f) {
                    BorderStroke(studio.pillBorderDp.dp, resolved.border)
                } else {
                    null
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(resolved.accent)
                    )
                    Text(
                        text = stringResource(R.string.studio_using_dynamic),
                        style = MaterialTheme.typography.labelSmall,
                        color = resolved.suggestionText
                    )
                }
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
            Column(modifier = Modifier.padding(vertical = 16.dp)) {
                SwatchSection(
                    title = "ACCENT & CHROME",
                    items = listOf(
                        ThemeColorSlot.ACCENT to "Accent",
                        ThemeColorSlot.RING_TRACK to "Ring Track",
                        ThemeColorSlot.BORDER to "Borders"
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
                    title = "SURFACES",
                    items = listOf(
                        ThemeColorSlot.BACKGROUND to "Background",
                        ThemeColorSlot.CARD to "Cards",
                        ThemeColorSlot.BENTO to "Bento",
                        ThemeColorSlot.BOTTOM_BAR to "Bottom Bar",
                        ThemeColorSlot.PILL to "Pills"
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
                        ThemeColorSlot.SUGGESTION_TEXT to "Suggestion"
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
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            color = resolved.suggestionText
        )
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
    val isDark = resolved.background.luminance() < 0.5f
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
    onReadoutClick: (ThemeCornerSlot) -> Unit,
    onResetSlot: (ThemeCornerSlot) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StudioGroupCard(title = stringResource(R.string.studio_group_containers)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(ThemeCornerSlot.CARD, ThemeCornerSlot.BENTO, ThemeCornerSlot.SHEET).forEach { slot ->
                    CornerStepperRow(
                        label = stringResource(themeCornerSlotLabelRes(slot)),
                        value = studio.cornerDpFor(slot),
                        previewColor = cornerPreviewColor(slot, resolved),
                        resolved = resolved,
                        onDecrement = {
                            onIncrement(slot, (studio.cornerDpFor(slot) - CORNER_STEP).coerceIn(0f, 32f))
                        },
                        onIncrement = {
                            onIncrement(slot, (studio.cornerDpFor(slot) + CORNER_STEP).coerceIn(0f, 32f))
                        },
                        onReadoutClick = { onReadoutClick(slot) },
                        onReset = { onResetSlot(slot) }
                    )
                }
            }
        }
        StudioGroupCard(title = stringResource(R.string.studio_group_controls)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    ThemeCornerSlot.BUTTON,
                    ThemeCornerSlot.PILL,
                    ThemeCornerSlot.SEGMENTED,
                    ThemeCornerSlot.BOTTOM_BAR
                ).forEach { slot ->
                    CornerStepperRow(
                        label = stringResource(themeCornerSlotLabelRes(slot)),
                        value = studio.cornerDpFor(slot),
                        previewColor = cornerPreviewColor(slot, resolved),
                        resolved = resolved,
                        onDecrement = {
                            onIncrement(slot, (studio.cornerDpFor(slot) - CORNER_STEP).coerceIn(0f, 32f))
                        },
                        onIncrement = {
                            onIncrement(slot, (studio.cornerDpFor(slot) + CORNER_STEP).coerceIn(0f, 32f))
                        },
                        onReadoutClick = { onReadoutClick(slot) },
                        onReset = { onResetSlot(slot) }
                    )
                }
            }
        }
    }
}

private const val CORNER_STEP = 2f
private const val BORDER_STEP = 0.5f

@Composable
private fun CornerStepperRow(
    label: String,
    value: Float,
    previewColor: Color,
    resolved: ResolvedThemeColors,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onReadoutClick: () -> Unit,
    onReset: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val previewShape = scaledPreviewShape(value)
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
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(previewShape)
                    .background(previewColor)
                    .border(1.dp, resolved.border, previewShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = resolved.mainText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        StepperPill(
            valueText = String.format(Locale.US, "%.0f dp", value),
            resolved = resolved,
            onDecrement = onDecrement,
            onIncrement = onIncrement,
            onReadoutClick = onReadoutClick
        )
    }
}

@Composable
private fun BordersCategory(
    studio: ThemeStudioConfig,
    resolved: ResolvedThemeColors,
    onIncrement: (ThemeBorderSlot, Float) -> Unit,
    onReadoutClick: (ThemeBorderSlot) -> Unit,
    onResetSlot: (ThemeBorderSlot) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StudioGroupCard(title = stringResource(R.string.studio_group_containers)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(ThemeBorderSlot.CARD, ThemeBorderSlot.BENTO).forEach { slot ->
                    BorderStepperRow(
                        label = stringResource(themeBorderSlotLabelRes(slot)),
                        value = studio.borderDpFor(slot),
                        previewColor = borderPreviewColor(slot, resolved),
                        previewCornerDp = borderCornerDp(slot, studio),
                        resolved = resolved,
                        onDecrement = {
                            onIncrement(slot, (studio.borderDpFor(slot) - BORDER_STEP).coerceIn(0f, 3f))
                        },
                        onIncrement = {
                            onIncrement(slot, (studio.borderDpFor(slot) + BORDER_STEP).coerceIn(0f, 3f))
                        },
                        onReadoutClick = { onReadoutClick(slot) },
                        onReset = { onResetSlot(slot) }
                    )
                }
            }
        }
        StudioGroupCard(title = stringResource(R.string.studio_group_controls)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    ThemeBorderSlot.BUTTON,
                    ThemeBorderSlot.PILL,
                    ThemeBorderSlot.SEGMENTED,
                    ThemeBorderSlot.BOTTOM_BAR
                ).forEach { slot ->
                    BorderStepperRow(
                        label = stringResource(themeBorderSlotLabelRes(slot)),
                        value = studio.borderDpFor(slot),
                        previewColor = borderPreviewColor(slot, resolved),
                        previewCornerDp = borderCornerDp(slot, studio),
                        resolved = resolved,
                        onDecrement = {
                            onIncrement(slot, (studio.borderDpFor(slot) - BORDER_STEP).coerceIn(0f, 3f))
                        },
                        onIncrement = {
                            onIncrement(slot, (studio.borderDpFor(slot) + BORDER_STEP).coerceIn(0f, 3f))
                        },
                        onReadoutClick = { onReadoutClick(slot) },
                        onReset = { onResetSlot(slot) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BorderStepperRow(
    label: String,
    value: Float,
    previewColor: Color,
    previewCornerDp: Float,
    resolved: ResolvedThemeColors,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onReadoutClick: () -> Unit,
    onReset: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val previewShape = scaledPreviewShape(previewCornerDp)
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
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(previewShape)
                    .background(previewColor)
                    .then(
                        if (value > 0f) {
                            Modifier.border(value.dp, resolved.border, previewShape)
                        } else {
                            Modifier
                        }
                    )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = resolved.mainText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        StepperPill(
            valueText = String.format(Locale.US, "%.1f dp", value),
            resolved = resolved,
            onDecrement = onDecrement,
            onIncrement = onIncrement,
            onReadoutClick = onReadoutClick
        )
    }
}

@Composable
private fun StepperPill(
    valueText: String,
    resolved: ResolvedThemeColors,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onReadoutClick: () -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    Surface(
        shape = RoundedCornerShape(studio.pillCornerDp.dp),
        color = resolved.pill,
        border = if (studio.pillBorderDp > 0f) {
            BorderStroke(studio.pillBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            HoldableStepperButton(
                icon = Icons.Rounded.Remove,
                contentDescription = stringResource(R.string.action_decrease),
                tint = resolved.mainText,
                onStep = onDecrement
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.SemiBold,
                color = resolved.mainText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onReadoutClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
            HoldableStepperButton(
                icon = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.action_increase),
                tint = resolved.mainText,
                onStep = onIncrement
            )
        }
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
    val currentOnStep = rememberUpdatedState(onStep)
    val currentEnabled = rememberUpdatedState(enabled)
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .pointerInput(Unit) {
                coroutineScope {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        if (currentEnabled.value) {
                            currentOnStep.value()
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        val repeatJob = launch {
                            delay(350)
                            while (isActive) {
                                if (currentEnabled.value) {
                                    currentOnStep.value()
                                }
                                delay(65)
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
            modifier = Modifier.size(15.dp),
            tint = tint
        )
    }
}

@Composable
private fun PrecisionInputDialog(
    title: String,
    initialValue: Float,
    range: ClosedFloatingPointRange<Float>,
    isDecimal: Boolean,
    rangeText: String,
    formatInitial: (Float) -> String,
    onDismiss: () -> Unit,
    onApply: (Float) -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    var text by remember(initialValue) { mutableStateOf(formatInitial(initialValue)) }
    val focusRequester = remember { FocusRequester() }
    val parsed = text.trim().replace(',', '.').toFloatOrNull()
    val valid = parsed != null && parsed.isFinite()

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(studio.sheetCornerDp.dp),
        containerColor = resolved.card,
        title = {
            Text(text = title, color = resolved.cardHeaderText)
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                isError = !valid,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
                ),
                supportingText = {
                    Text(text = rangeText, color = resolved.suggestionText)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    parsed?.let { onApply(it.coerceIn(range.start, range.endInclusive)) }
                }
            ) {
                Text(stringResource(R.string.color_picker_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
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
    val currentColor = Color.hsl(hue, saturation, lightness)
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

                Canvas(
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
                ) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFF808080), Color.hsl(hue, 1f, 0.5f))
                        )
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.White,
                            0.5f to Color.Transparent,
                            1f to Color.Black
                        )
                    )
                    val center = Offset(
                        x = saturation * size.width,
                        y = (1f - lightness) * size.height
                    )
                    val thumbRadius = 8.dp.toPx()
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.55f),
                        radius = thumbRadius + 1.5.dp.toPx(),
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
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                Canvas(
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
                ) {
                    drawRect(
                        brush = Brush.horizontalGradient(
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
                    )
                    val center = Offset(
                        x = (hue / 360f).coerceIn(0f, 1f) * size.width,
                        y = size.height / 2f
                    )
                    val thumbRadius = (size.height / 2f - 2.dp.toPx()).coerceAtLeast(4.dp.toPx())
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
            Button(
                onClick = { parsedInput?.let { onApply(it.toHexRgb()) } },
                enabled = parsedInput != null,
                shape = RoundedCornerShape(studio.buttonCornerDp.dp),
                border = if (studio.buttonBorderDp > 0f) {
                    BorderStroke(studio.buttonBorderDp.dp, resolved.border)
                } else {
                    null
                }
            ) {
                Text(stringResource(R.string.color_picker_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

private fun cornerPreviewColor(slot: ThemeCornerSlot, resolved: ResolvedThemeColors): Color = when (slot) {
    ThemeCornerSlot.CARD -> resolved.card
    ThemeCornerSlot.BENTO -> resolved.bento
    ThemeCornerSlot.BUTTON -> resolved.accent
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
}

private fun borderCornerDp(slot: ThemeBorderSlot, studio: ThemeStudioConfig): Float = when (slot) {
    ThemeBorderSlot.CARD -> studio.cardCornerDp
    ThemeBorderSlot.BENTO -> studio.bentoCornerDp
    ThemeBorderSlot.BUTTON -> studio.buttonCornerDp
    ThemeBorderSlot.PILL -> studio.pillCornerDp
    ThemeBorderSlot.SEGMENTED -> studio.segmentedCornerDp
    ThemeBorderSlot.BOTTOM_BAR -> studio.bottomBarCornerDp
}

private fun scaledPreviewShape(cornerDp: Float): RoundedCornerShape =
    RoundedCornerShape((cornerDp / 3f).coerceIn(0f, 14f).dp)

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
    ThemeColorSlot.BORDER -> resolved.border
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
    ThemeColorSlot.BORDER -> R.string.studio_label_borders
}

private fun themeBorderSlotLabelRes(slot: ThemeBorderSlot): Int = when (slot) {
    ThemeBorderSlot.CARD -> R.string.studio_label_cards
    ThemeBorderSlot.BUTTON -> R.string.studio_label_buttons
    ThemeBorderSlot.PILL -> R.string.studio_label_pills
    ThemeBorderSlot.SEGMENTED -> R.string.studio_label_segmented
    ThemeBorderSlot.BENTO -> R.string.studio_label_bento
    ThemeBorderSlot.BOTTOM_BAR -> R.string.studio_label_bottom_bar
}

private fun themeCornerSlotLabelRes(slot: ThemeCornerSlot): Int = when (slot) {
    ThemeCornerSlot.CARD -> R.string.studio_label_cards
    ThemeCornerSlot.BUTTON -> R.string.studio_label_buttons
    ThemeCornerSlot.PILL -> R.string.studio_label_pills
    ThemeCornerSlot.SEGMENTED -> R.string.studio_label_segmented
    ThemeCornerSlot.BENTO -> R.string.studio_label_bento
    ThemeCornerSlot.BOTTOM_BAR -> R.string.studio_label_bottom_bar
    ThemeCornerSlot.SHEET -> R.string.studio_label_sheets
}
