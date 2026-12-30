package com.fastingtracker.presentation.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fastingtracker.R
import com.fastingtracker.domain.model.AppTheme
import com.fastingtracker.domain.model.NotificationType
import com.fastingtracker.domain.util.EatingWindowReminderCalculator
import com.fastingtracker.ui.theme.AppFloatingBarClearance
import com.fastingtracker.ui.theme.LocalFastingColors
import com.fastingtracker.ui.theme.LocalResolvedThemeColors
import com.fastingtracker.ui.theme.LocalThemeStudioConfig
import com.fastingtracker.ui.theme.ResolvedThemeColors
import com.fastingtracker.ui.theme.ThemeBorderSlot
import com.fastingtracker.ui.theme.ThemeColorSlot
import com.fastingtracker.ui.theme.ThemeCornerSlot
import com.fastingtracker.ui.theme.ThemeStudioStore
import com.fastingtracker.ui.theme.parseHexColor
import com.fastingtracker.ui.theme.toHexRgb
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolvedColors = LocalResolvedThemeColors.current
    var colorPickerSlot by remember { mutableStateOf<ThemeColorSlot?>(null) }
    var themeStudioExpanded by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportBackup(it) } }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importBackup(it) } }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SettingsEffect.ExportSuccess ->
                    snackbarHostState.showSnackbar(context.getString(R.string.export_success))
                is SettingsEffect.ImportSuccess ->
                    snackbarHostState.showSnackbar(context.getString(R.string.import_success, effect.plans, effect.sessions))
                is SettingsEffect.BackupError ->
                    snackbarHostState.showSnackbar(context.getString(R.string.backup_error, effect.reason))
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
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
                // Appearance Section
                item {
                    SettingsCard(title = stringResource(R.string.settings_appearance)) {
                        val themes = listOf(
                            AppTheme.SYSTEM to R.string.theme_system,
                            AppTheme.LIGHT to R.string.theme_light,
                            AppTheme.DARK to R.string.theme_dark
                        )
                        val segmentedShape = RoundedCornerShape(studio.segmentedCornerDp.dp)
                        val segmentedBorder = if (studio.segmentedBorderDp > 0f) {
                            BorderStroke(studio.segmentedBorderDp.dp, resolvedColors.border)
                        } else {
                            BorderStroke(0.dp, Color.Transparent)
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            themes.forEachIndexed { index, (theme, labelRes) ->
                                SegmentedButton(
                                    selected = uiState.theme == theme,
                                    onClick = { viewModel.onThemeChange(theme) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = themes.size,
                                        baseShape = segmentedShape
                                    ),
                                    border = segmentedBorder,
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                ) {
                                    Text(stringResource(labelRes), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Spacer(modifier = Modifier.height(10.dp))
                            ToggleRow(
                                title = stringResource(R.string.dynamic_color_title),
                                description = null,
                                checked = studio.dynamicColorEnabled,
                                onCheckedChange = { enabled ->
                                    ThemeStudioStore.setDynamicColor(context, enabled)
                                    if (enabled) themeStudioExpanded = false
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        ToggleRow(
                            title = stringResource(R.string.bottom_bar_labels_title),
                            description = null,
                            checked = studio.showBottomBarLabels,
                            onCheckedChange = { enabled ->
                                ThemeStudioStore.setShowBottomBarLabels(context, enabled)
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = resolvedColors.border)
                        Spacer(modifier = Modifier.height(6.dp))

                        val arrowRotation by animateFloatAsState(
                            targetValue = if (themeStudioExpanded) 180f else 0f,
                            label = "theme_studio_arrow"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val expanding = !themeStudioExpanded
                                    if (expanding && studio.dynamicColorEnabled) {
                                        ThemeStudioStore.snapshotDynamicIntoStudio(context, resolvedColors)
                                    }
                                    themeStudioExpanded = expanding
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.theme_studio_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(arrowRotation),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = themeStudioExpanded) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.theme_studio_colors),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                                ThemeColorSlot.entries.forEachIndexed { index, slot ->
                                    val slotColor = themeSlotColor(slot, resolvedColors)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { colorPickerSlot = slot }
                                            .padding(vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(themeColorSlotLabelRes(slot)),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = slotColor.toHexRgb(),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(slotColor)
                                                    .border(1.dp, resolvedColors.border, CircleShape)
                                            )
                                        }
                                    }
                                    if (index < ThemeColorSlot.entries.lastIndex) {
                                        HorizontalDivider(color = resolvedColors.border.copy(alpha = 0.6f))
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = resolvedColors.border)
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = stringResource(R.string.theme_studio_borders),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                                ThemeBorderSlot.entries.forEach { slot ->
                                    val value = studio.borderDpFor(slot)
                                    StudioSliderRow(
                                        label = stringResource(themeBorderSlotLabelRes(slot)),
                                        value = value,
                                        range = 0f..3f,
                                        valueText = String.format(Locale.US, "%.1f dp", value),
                                        onValueChange = { newValue ->
                                            ThemeStudioStore.updateBorderDp(context, slot, newValue)
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = resolvedColors.border)
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = stringResource(R.string.theme_studio_corners),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                                ThemeCornerSlot.entries.forEach { slot ->
                                    val value = studio.cornerDpFor(slot)
                                    StudioSliderRow(
                                        label = stringResource(themeCornerSlotLabelRes(slot)),
                                        value = value,
                                        range = 0f..32f,
                                        valueText = String.format(Locale.US, "%.0f dp", value),
                                        onValueChange = { newValue ->
                                            ThemeStudioStore.updateCornerDp(context, slot, newValue)
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                HorizontalDivider(color = resolvedColors.border)
                                TextButton(
                                    onClick = { ThemeStudioStore.resetStudio(context) },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text(
                                        text = stringResource(R.string.theme_studio_reset),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }

                // Notifications Section
                item {
                    val allEnabled = uiState.notificationSettings.isNotEmpty() &&
                        uiState.notificationSettings.all { it.isEnabled }
                    val isMilestoneEnabled = uiState.notificationSettings
                        .find { it.type == NotificationType.PHASE_MILESTONE }?.isEnabled ?: true
                    val isCompleteEnabled = uiState.notificationSettings
                        .find { it.type == NotificationType.FASTING_END }?.isEnabled ?: true

                    SettingsCard(title = stringResource(R.string.settings_notifications)) {
                        ToggleRow(
                            title = stringResource(R.string.notif_all_title),
                            description = null,
                            checked = allEnabled,
                            onCheckedChange = viewModel::onToggleAllNotifications
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = fastingColors.cardBorder)
                        Spacer(modifier = Modifier.height(10.dp))
                        ToggleRow(
                            title = stringResource(R.string.notif_milestone_title),
                            description = stringResource(R.string.notif_milestone_desc),
                            checked = isMilestoneEnabled,
                            onCheckedChange = { viewModel.onNotificationToggle(NotificationType.PHASE_MILESTONE, it) }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        ToggleRow(
                            title = stringResource(R.string.notif_complete_title),
                            description = stringResource(R.string.notif_complete_desc),
                            checked = isCompleteEnabled,
                            onCheckedChange = { viewModel.onNotificationToggle(NotificationType.FASTING_END, it) }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = fastingColors.cardBorder)
                        Spacer(modifier = Modifier.height(10.dp))
                        ToggleRow(
                            title = stringResource(R.string.notif_eating_reminder_title),
                            description = stringResource(R.string.notif_eating_reminder_desc),
                            checked = uiState.eatingWindowReminderEnabled,
                            onCheckedChange = viewModel::onEatingWindowReminderToggle
                        )
                        if (uiState.eatingWindowReminderEnabled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                EatingWindowReminderCalculator.SUPPORTED_LEAD_MINUTES.forEach { minutes ->
                                    val isSelected = uiState.eatingWindowReminderLeadMinutes == minutes
                                    val labelRes = when (minutes) {
                                        0 -> R.string.notif_eating_lead_0
                                        15 -> R.string.notif_eating_lead_15
                                        60 -> R.string.notif_eating_lead_60
                                        else -> R.string.notif_eating_lead_30
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 34.dp),
                                        shape = RoundedCornerShape(studio.pillCornerDp.dp),
                                        color = if (isSelected) fastingColors.eatSoftBg else resolvedColors.pill,
                                        border = if (studio.pillBorderDp > 0f) {
                                            BorderStroke(studio.pillBorderDp.dp, resolvedColors.border)
                                        } else {
                                            BorderStroke(0.dp, Color.Transparent)
                                        },
                                        onClick = { viewModel.onEatingWindowReminderLeadMinutesChange(minutes) }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 4.dp, vertical = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = stringResource(labelRes),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                color = if (isSelected) fastingColors.eatGradientStart else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Data Backup (SAF JSON)
                item {
                    SettingsCard(title = stringResource(R.string.settings_data)) {
                        val dataSegmentedShape = RoundedCornerShape(studio.segmentedCornerDp.dp)
                        val dataSegmentedBorder = if (studio.segmentedBorderDp > 0f) {
                            BorderStroke(studio.segmentedBorderDp.dp, resolvedColors.border)
                        } else {
                            BorderStroke(0.dp, Color.Transparent)
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = false,
                                onClick = {
                                    val stamp = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                                    exportLauncher.launch("fasting_backup_$stamp.json")
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = 0,
                                    count = 2,
                                    baseShape = dataSegmentedShape
                                ),
                                border = dataSegmentedBorder,
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                icon = {},
                                label = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            stringResource(R.string.export_backup),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            )
                            SegmentedButton(
                                selected = false,
                                onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = 1,
                                    count = 2,
                                    baseShape = dataSegmentedShape
                                ),
                                border = dataSegmentedBorder,
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                icon = {},
                                label = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            stringResource(R.string.import_backup),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

            }
        }
    }

    colorPickerSlot?.let { slot ->
        ColorPickerDialog(
            slotLabel = stringResource(themeColorSlotLabelRes(slot)),
            initialHex = themeSlotColor(slot, resolvedColors).toHexRgb(),
            onDismiss = { colorPickerSlot = null },
            onReset = {
                ThemeStudioStore.updateColorSlot(context, slot, null)
                colorPickerSlot = null
            },
            onApply = { hex ->
                ThemeStudioStore.updateColorSlot(context, slot, hex)
                colorPickerSlot = null
            }
        )
    }
}

private fun themeSlotColor(slot: ThemeColorSlot, resolved: ResolvedThemeColors): Color = when (slot) {
    ThemeColorSlot.ACCENT -> resolved.accent
    ThemeColorSlot.BACKGROUND -> resolved.background
    ThemeColorSlot.BOTTOM_BAR -> resolved.bottomBar
    ThemeColorSlot.CARD -> resolved.card
    ThemeColorSlot.BENTO -> resolved.bento
    ThemeColorSlot.PILL -> resolved.pill
    ThemeColorSlot.TEXT -> resolved.text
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
    ThemeColorSlot.TEXT -> R.string.studio_label_text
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

@Composable
private fun StudioSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueText: String,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(108.dp)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            textAlign = TextAlign.End,
            modifier = Modifier.width(48.dp)
        )
    }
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
    val previewTextColor =
        if (previewColor.luminance() > 0.5f) Color(0xFF111113) else Color.White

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
            Text(text = slotLabel, style = MaterialTheme.typography.titleLarge)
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
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    CircleShape
                                )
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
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
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp)
        )
    }
}

@Composable
private fun SettingsCard(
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
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    description: String?,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

