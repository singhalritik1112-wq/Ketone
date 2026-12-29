package com.fastingtracker.presentation.settings

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fastingtracker.R
import com.fastingtracker.domain.model.AppTheme
import com.fastingtracker.domain.model.NotificationType
import com.fastingtracker.domain.util.EatingWindowReminderCalculator
import com.fastingtracker.ui.theme.LocalFastingColors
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
    val lifecycleOwner = LocalLifecycleOwner.current
    val fastingColors = LocalFastingColors.current

    var hasNotifPermission by remember { mutableStateOf(checkNotifPermission(context)) }
    var canPostLiveUpdates by remember { mutableStateOf(checkLiveUpdatePermission(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = checkNotifPermission(context)
                canPostLiveUpdates = checkLiveUpdatePermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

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
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineLarge
                    )
                }

                // Appearance Section
                item {
                    SettingsCard(title = stringResource(R.string.settings_appearance)) {
                        val themes = listOf(
                            AppTheme.SYSTEM to R.string.theme_system,
                            AppTheme.LIGHT to R.string.theme_light,
                            AppTheme.DARK to R.string.theme_dark
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            themes.forEachIndexed { index, (theme, labelRes) ->
                                SegmentedButton(
                                    selected = uiState.theme == theme,
                                    onClick = { viewModel.onThemeChange(theme) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = themes.size)
                                ) {
                                    Text(stringResource(labelRes), style = MaterialTheme.typography.labelMedium)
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
                        if (!hasNotifPermission) {
                            PermissionPromptBanner(
                                title = stringResource(R.string.notif_permission_required),
                                message = stringResource(R.string.notif_permission_message),
                                onOpen = { openNotificationSettings(context, promoted = false) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        } else if (Build.VERSION.SDK_INT >= 36 && !canPostLiveUpdates) {
                            PermissionPromptBanner(
                                title = stringResource(R.string.live_update_hint_title),
                                message = stringResource(R.string.live_update_hint_desc),
                                onOpen = { openNotificationSettings(context, promoted = true) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        ToggleRow(
                            title = stringResource(R.string.notif_all_title),
                            description = null,
                            checked = allEnabled && hasNotifPermission,
                            enabled = hasNotifPermission,
                            onCheckedChange = viewModel::onToggleAllNotifications
                        )

                        if (hasNotifPermission) {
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
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isSelected) fastingColors.eatSoftBg else MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(
                                                width = 1.dp,
                                                color = if (isSelected) fastingColors.eatGradientStart else fastingColors.cardBorder
                                            ),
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
                }

                // Data Backup (SAF JSON)
                item {
                    SettingsCard(title = stringResource(R.string.settings_data)) {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = false,
                                onClick = {
                                    val stamp = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                                    exportLauncher.launch("fasting_backup_$stamp.json")
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                icon = {},
                                label = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.Upload,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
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
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                icon = {},
                                label = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.Download,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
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
    val fastingColors = LocalFastingColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, fastingColors.cardBorder)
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

@Composable
private fun PermissionPromptBanner(
    title: String,
    message: String,
    onOpen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Warning, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
            }
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onOpen, shape = RoundedCornerShape(10.dp)) {
                Text(stringResource(R.string.enable_permission), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private fun checkNotifPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else true
}

private fun checkLiveUpdatePermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= 36) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.canPostPromotedNotifications()
    } else true
}

private fun openNotificationSettings(context: Context, promoted: Boolean) {
    val intent = if (promoted && Build.VERSION.SDK_INT >= 36) {
        Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    } else {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    }
    runCatching { context.startActivity(intent) }.onFailure {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        )
    }
}

