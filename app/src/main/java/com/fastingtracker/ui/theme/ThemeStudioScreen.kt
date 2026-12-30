@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.fastingtracker.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fastingtracker.R
import java.util.Locale
import kotlin.math.roundToInt

private enum class StudioCategory { COLORS, CORNERS, BORDERS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStudioScreen(onHideStudio: () -> Unit) {
    val context = LocalContext.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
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
                StudioPreviewCard()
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
                        onPick = { pickerSlot = it }
                    )
                    StudioCategory.CORNERS -> CornersCategory(
                        studio = studio,
                        resolved = resolved,
                        onIncrement = { slot, value ->
                            ThemeStudioStore.updateCornerDp(context, slot, value)
                        },
                        onReadoutClick = { precisionCornerSlot = it }
                    )
                    StudioCategory.BORDERS -> BordersCategory(
                        studio = studio,
                        resolved = resolved,
                        onPickBorderColor = { pickerSlot = ThemeColorSlot.BORDER },
                        onIncrement = { slot, value ->
                            ThemeStudioStore.updateBorderDp(context, slot, value)
                        },
                        onReadoutClick = { precisionBorderSlot = it }
                    )
                }
            }

            item {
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { resetConfirm = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(studio.pillCornerDp.dp),
                            color = resolved.pill,
                            border = if (studio.pillBorderDp > 0f) {
                                BorderStroke(studio.pillBorderDp.dp, resolved.border)
                            } else {
                                null
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(R.string.studio_reset_all),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = resolved.mainText
                                )
                            }
                        }
                        Surface(
                            onClick = onHideStudio,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(studio.pillCornerDp.dp),
                            color = resolved.pill,
                            border = if (studio.pillBorderDp > 0f) {
                                BorderStroke(studio.pillBorderDp.dp, resolved.border)
                            } else {
                                null
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(R.string.studio_hide_tab),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = resolved.mainText
                                )
                            }
                        }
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
            onReset = {
                applyColorSlot(slot, null)
                pickerSlot = null
            },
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
        PrecisionSliderDialog(
            title = stringResource(themeCornerSlotLabelRes(slot)),
            value = studio.cornerDpFor(slot),
            range = 0f..32f,
            valueFormatter = { String.format(Locale.US, "%.0f dp", it) },
            onValueChange = { ThemeStudioStore.updateCornerDp(context, slot, it) },
            onDismiss = { precisionCornerSlot = null }
        )
    }

    precisionBorderSlot?.let { slot ->
        PrecisionSliderDialog(
            title = stringResource(themeBorderSlotLabelRes(slot)),
            value = studio.borderDpFor(slot),
            range = 0f..3f,
            valueFormatter = { String.format(Locale.US, "%.1f dp", it) },
            onValueChange = { ThemeStudioStore.updateBorderDp(context, slot, it) },
            onDismiss = { precisionBorderSlot = null }
        )
    }
}

private fun contrastingOnColor(color: Color): Color =
    if (color.luminance() > 0.5f) Color(0xFF111113) else Color.White

@Composable
private fun StudioPreviewCard() {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val bg by animateColorAsState(resolved.background, label = "preview_bg")
    val card by animateColorAsState(resolved.card, label = "preview_card")
    val bento by animateColorAsState(resolved.bento, label = "preview_bento")
    val pill by animateColorAsState(resolved.pill, label = "preview_pill")
    val accent by animateColorAsState(resolved.accent, label = "preview_accent")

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
                text = stringResource(R.string.studio_preview_title),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = resolved.cardHeaderText
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bg)
                    .padding(12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(studio.cardCornerDp.dp),
                    color = card,
                    border = if (studio.cardBorderDp > 0f) {
                        BorderStroke(studio.cardBorderDp.dp, resolved.border)
                    } else {
                        null
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.studio_preview_card_header),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = resolved.cardHeaderText
                        )
                        Text(
                            text = stringResource(R.string.studio_preview_main_text),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = resolved.mainText
                        )
                        Text(
                            text = stringResource(R.string.studio_preview_suggestion),
                            style = MaterialTheme.typography.bodySmall,
                            color = resolved.suggestionText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(studio.bentoCornerDp.dp),
                            color = bento,
                            border = if (studio.bentoBorderDp > 0f) {
                                BorderStroke(studio.bentoBorderDp.dp, resolved.border)
                            } else {
                                null
                            }
                        ) {
                            Text(
                                text = stringResource(R.string.studio_preview_bento),
                                style = MaterialTheme.typography.labelMedium,
                                color = resolved.mainText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(studio.pillCornerDp.dp),
                                color = pill,
                                border = if (studio.pillBorderDp > 0f) {
                                    BorderStroke(studio.pillBorderDp.dp, resolved.border)
                                } else {
                                    null
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.studio_preview_pill),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = resolved.mainText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(studio.buttonCornerDp.dp),
                                color = accent,
                                border = if (studio.buttonBorderDp > 0f) {
                                    BorderStroke(studio.buttonBorderDp.dp, resolved.border)
                                } else {
                                    null
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.studio_preview_accent_button),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = contrastingOnColor(accent),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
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
    onPick: (ThemeColorSlot) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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

        StudioGroupCard(title = stringResource(R.string.studio_group_surfaces)) {
            val tiles = listOf(
                ThemeColorSlot.BACKGROUND to R.string.studio_label_background,
                ThemeColorSlot.CARD to R.string.studio_label_cards,
                ThemeColorSlot.BENTO to R.string.studio_label_bento,
                ThemeColorSlot.BOTTOM_BAR to R.string.studio_label_bottom_bar,
                ThemeColorSlot.PILL to R.string.studio_label_pills
            )
            TwoColumnGrid(tiles) { (slot, labelRes), modifier ->
                ColorSwatchTile(
                    label = stringResource(labelRes),
                    color = themeSlotColor(slot, resolved),
                    onClick = { onPick(slot) },
                    modifier = modifier
                )
            }
        }

        StudioGroupCard(title = stringResource(R.string.studio_group_text)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextColorRow(
                    label = stringResource(R.string.studio_label_main_text),
                    sample = stringResource(R.string.studio_sample_main_text),
                    color = resolved.mainText,
                    onClick = { onPick(ThemeColorSlot.MAIN_TEXT) }
                )
                TextColorRow(
                    label = stringResource(R.string.studio_label_card_header),
                    sample = stringResource(R.string.studio_sample_card_header),
                    color = resolved.cardHeaderText,
                    onClick = { onPick(ThemeColorSlot.CARD_HEADER_TEXT) }
                )
                TextColorRow(
                    label = stringResource(R.string.studio_label_suggestion_text),
                    sample = stringResource(R.string.studio_sample_suggestion),
                    color = resolved.suggestionText,
                    onClick = { onPick(ThemeColorSlot.SUGGESTION_TEXT) }
                )
            }
        }

        StudioGroupCard(title = stringResource(R.string.studio_group_accent_chrome)) {
            val tiles = listOf(
                ThemeColorSlot.ACCENT to R.string.studio_label_accent,
                ThemeColorSlot.RING_TRACK to R.string.studio_label_ring_track,
                ThemeColorSlot.BORDER to R.string.studio_label_borders
            )
            TwoColumnGrid(tiles) { (slot, labelRes), modifier ->
                ColorSwatchTile(
                    label = stringResource(labelRes),
                    color = themeSlotColor(slot, resolved),
                    onClick = { onPick(slot) },
                    modifier = modifier
                )
            }
        }
    }
}

@Composable
private fun <T> TwoColumnGrid(
    items: List<T>,
    content: @Composable (T, Modifier) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { item ->
                    content(item, Modifier.weight(1f))
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchTile(
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(studio.bentoCornerDp.dp),
        color = resolved.bento,
        border = if (studio.bentoBorderDp > 0f) {
            BorderStroke(studio.bentoBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color)
                    .border(1.dp, resolved.border, RoundedCornerShape(10.dp))
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = resolved.mainText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = color.toHexRgb(),
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = resolved.suggestionText
                )
            }
        }
    }
}

@Composable
private fun TextColorRow(
    label: String,
    sample: String,
    color: Color,
    onClick: () -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    Surface(
        onClick = onClick,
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
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = resolved.suggestionText
                )
                Text(
                    text = sample,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = color.toHexRgb(),
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = resolved.suggestionText
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(1.dp, resolved.border, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun CornersCategory(
    studio: ThemeStudioConfig,
    resolved: ResolvedThemeColors,
    onIncrement: (ThemeCornerSlot, Float) -> Unit,
    onReadoutClick: (ThemeCornerSlot) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StudioGroupCard(title = stringResource(R.string.studio_group_containers)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(ThemeCornerSlot.CARD, ThemeCornerSlot.BENTO, ThemeCornerSlot.SHEET).forEach { slot ->
                    CornerStepperRow(
                        label = stringResource(themeCornerSlotLabelRes(slot)),
                        value = studio.cornerDpFor(slot),
                        previewShape = RoundedCornerShape(studio.cornerDpFor(slot).dp),
                        resolved = resolved,
                        onDecrement = {
                            onIncrement(slot, (studio.cornerDpFor(slot) - CORNER_STEP).coerceIn(0f, 32f))
                        },
                        onIncrement = {
                            onIncrement(slot, (studio.cornerDpFor(slot) + CORNER_STEP).coerceIn(0f, 32f))
                        },
                        onReadoutClick = { onReadoutClick(slot) }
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
                        previewShape = RoundedCornerShape(studio.cornerDpFor(slot).dp),
                        resolved = resolved,
                        onDecrement = {
                            onIncrement(slot, (studio.cornerDpFor(slot) - CORNER_STEP).coerceIn(0f, 32f))
                        },
                        onIncrement = {
                            onIncrement(slot, (studio.cornerDpFor(slot) + CORNER_STEP).coerceIn(0f, 32f))
                        },
                        onReadoutClick = { onReadoutClick(slot) }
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
    previewShape: RoundedCornerShape,
    resolved: ResolvedThemeColors,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onReadoutClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(previewShape)
                .background(resolved.pill)
                .border(1.dp, resolved.border, previewShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = resolved.mainText,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
    onPickBorderColor: () -> Unit,
    onIncrement: (ThemeBorderSlot, Float) -> Unit,
    onReadoutClick: (ThemeBorderSlot) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StudioGroupCard(title = stringResource(R.string.studio_border_color)) {
            Surface(
                onClick = onPickBorderColor,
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(resolved.border)
                            .border(1.dp, resolved.border, CircleShape)
                    )
                    Text(
                        text = stringResource(R.string.studio_label_borders),
                        style = MaterialTheme.typography.bodyMedium,
                        color = resolved.mainText,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = resolved.border.toHexRgb(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = resolved.suggestionText
                    )
                }
            }
        }
        StudioGroupCard(title = stringResource(R.string.studio_group_containers)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(ThemeBorderSlot.CARD, ThemeBorderSlot.BENTO).forEach { slot ->
                    BorderStepperRow(
                        label = stringResource(themeBorderSlotLabelRes(slot)),
                        value = studio.borderDpFor(slot),
                        previewShape = RoundedCornerShape(8.dp),
                        resolved = resolved,
                        onDecrement = {
                            onIncrement(slot, (studio.borderDpFor(slot) - BORDER_STEP).coerceIn(0f, 3f))
                        },
                        onIncrement = {
                            onIncrement(slot, (studio.borderDpFor(slot) + BORDER_STEP).coerceIn(0f, 3f))
                        },
                        onReadoutClick = { onReadoutClick(slot) }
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
                        previewShape = RoundedCornerShape(8.dp),
                        resolved = resolved,
                        onDecrement = {
                            onIncrement(slot, (studio.borderDpFor(slot) - BORDER_STEP).coerceIn(0f, 3f))
                        },
                        onIncrement = {
                            onIncrement(slot, (studio.borderDpFor(slot) + BORDER_STEP).coerceIn(0f, 3f))
                        },
                        onReadoutClick = { onReadoutClick(slot) }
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
    previewShape: RoundedCornerShape,
    resolved: ResolvedThemeColors,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onReadoutClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(previewShape)
                .background(resolved.bento)
                .border(if (value > 0f) value.dp else 0.dp, resolved.border, previewShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = resolved.mainText,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDecrement),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = stringResource(R.string.action_decrease),
                    modifier = Modifier.size(15.dp),
                    tint = resolved.mainText
                )
            }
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
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onIncrement),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.action_increase),
                    modifier = Modifier.size(15.dp),
                    tint = resolved.mainText
                )
            }
        }
    }
}

@Composable
private fun PrecisionSliderDialog(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueFormatter: (Float) -> String,
    onValueChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(studio.sheetCornerDp.dp),
        containerColor = resolved.card,
        title = {
            Text(text = title, color = resolved.cardHeaderText)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = valueFormatter(value),
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.SemiBold,
                    color = resolved.mainText
                )
                Slider(
                    value = value,
                    onValueChange = { onValueChange(it.coerceIn(range.start, range.endInclusive)) },
                    valueRange = range
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.done))
            }
        }
    )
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

private fun rgbToHex(red: Float, green: Float, blue: Float): String = String.format(
    Locale.US,
    "#%02X%02X%02X",
    red.roundToInt().coerceIn(0, 255),
    green.roundToInt().coerceIn(0, 255),
    blue.roundToInt().coerceIn(0, 255)
)

@Composable
private fun ColorPickerDialog(
    slotLabel: String,
    initialHex: String,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onApply: (String) -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val initialRgb = remember(initialHex) {
        (parseHexColor(initialHex) ?: Color.Black).toArgb() and 0xFFFFFF
    }
    var hexInput by remember(initialHex) {
        mutableStateOf(String.format(Locale.US, "#%06X", initialRgb))
    }
    var red by remember(initialHex) { mutableFloatStateOf(((initialRgb shr 16) and 0xFF).toFloat()) }
    var green by remember(initialHex) { mutableFloatStateOf(((initialRgb shr 8) and 0xFF).toFloat()) }
    var blue by remember(initialHex) { mutableFloatStateOf((initialRgb and 0xFF).toFloat()) }

    val parsedInput = parseHexColor(hexInput)
    val previewColor = parsedInput ?: parseHexColor(rgbToHex(red, green, blue)) ?: Color.Black
    val previewTextColor = contrastingOnColor(previewColor)

    fun syncFromHex(value: String) {
        val color = parseHexColor(value) ?: return
        val rgb = color.toArgb() and 0xFFFFFF
        red = ((rgb shr 16) and 0xFF).toFloat()
        green = ((rgb shr 8) and 0xFF).toFloat()
        blue = (rgb and 0xFF).toFloat()
    }

    val quickSwatches = listOf(
        "#000000", "#00BC13", "#007AFF", "#F0F1F3", "#E7E8EA", "#FFFFFF", "#18181B"
    )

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
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(previewColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = hexInput.uppercase(),
                        color = previewTextColor,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        hexInput = raw.take(7)
                        syncFromHex(hexInput)
                    },
                    label = { Text(stringResource(R.string.color_hex_label)) },
                    singleLine = true,
                    isError = parsedInput == null,
                    modifier = Modifier.fillMaxWidth()
                )

                RgbSliderRow(label = "R", value = red) { newValue ->
                    red = newValue
                    hexInput = rgbToHex(red, green, blue)
                }
                RgbSliderRow(label = "G", value = green) { newValue ->
                    green = newValue
                    hexInput = rgbToHex(red, green, blue)
                }
                RgbSliderRow(label = "B", value = blue) { newValue ->
                    blue = newValue
                    hexInput = rgbToHex(red, green, blue)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickSwatches.forEach { swatch ->
                        val swatchColor = parseHexColor(swatch) ?: Color.Black
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(1.dp, resolved.border, CircleShape)
                                .clickable {
                                    hexInput = swatch
                                    syncFromHex(swatch)
                                }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { parsedInput?.let { onApply(hexInput) } },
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
            Row {
                TextButton(onClick = onReset) {
                    Text(stringResource(R.string.color_picker_reset))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    )
}

@Composable
private fun RgbSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    val resolved = LocalResolvedThemeColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = resolved.mainText,
            modifier = Modifier.width(18.dp)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value.roundToInt().toString(),
            style = MaterialTheme.typography.labelSmall,
            color = resolved.suggestionText,
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp)
        )
    }
}
