package com.fastingtracker.presentation.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.fastingtracker.ui.theme.ThemeStudioStore
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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
    val resolved = LocalResolvedThemeColors.current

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
                            BorderStroke(studio.segmentedBorderDp.dp, resolved.border)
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
                                        activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        inactiveContainerColor = resolved.pill,
                                        inactiveContentColor = resolved.mainText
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
                                }
                            )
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
                                        color = if (isSelected) fastingColors.eatSoftBg else resolved.pill,
                                        border = if (studio.pillBorderDp > 0f) {
                                            BorderStroke(studio.pillBorderDp.dp, resolved.border)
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
                                                color = if (isSelected) fastingColors.eatGradientStart else resolved.suggestionText,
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
                            BorderStroke(studio.segmentedBorderDp.dp, resolved.border)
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
                                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    inactiveContainerColor = resolved.pill,
                                    inactiveContentColor = resolved.mainText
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
                                    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    inactiveContainerColor = resolved.pill,
                                    inactiveContentColor = resolved.mainText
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
                color = resolved.cardHeaderText,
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
    val resolved = LocalResolvedThemeColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = resolved.mainText
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = resolved.suggestionText
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}
