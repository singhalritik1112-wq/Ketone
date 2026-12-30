package com.fastingtracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.fastingtracker.notification.NotificationHelper
import com.fastingtracker.presentation.AppViewModel
import com.fastingtracker.presentation.home.HomeScreen
import com.fastingtracker.presentation.progress.ProgressScreen
import com.fastingtracker.presentation.settings.SettingsScreen
import com.fastingtracker.ui.theme.AppPrimaryBarHeight
import com.fastingtracker.ui.theme.AppPrimaryBarHorizontalPadding
import com.fastingtracker.ui.theme.FastingTrackerTheme
import com.fastingtracker.ui.theme.LocalFastingColors
import com.fastingtracker.ui.theme.LocalResolvedThemeColors
import com.fastingtracker.ui.theme.LocalThemeStudioConfig
import com.fastingtracker.ui.theme.ThemeStudioScreen
import com.fastingtracker.ui.theme.ThemeStudioStore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val appViewModel: AppViewModel by viewModels()
    private var endFastTriggerCount by mutableIntStateOf(0)

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handled */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        requestHighRefreshRate()
        ThemeStudioStore.init(applicationContext)

        handleIntent(intent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val shortcutManager = getSystemService(android.content.pm.ShortcutManager::class.java)
            val shortcut = android.content.pm.ShortcutInfo.Builder(this@MainActivity, "start_fasting")
                .setShortLabel(getString(R.string.shortcut_start_fast_short))
                .setLongLabel(getString(R.string.shortcut_start_fast_long))
                .setIcon(android.graphics.drawable.Icon.createWithResource(this@MainActivity, R.mipmap.ic_launcher))
                .setIntent(Intent(this@MainActivity, MainActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                })
                .build()
            shortcutManager?.dynamicShortcuts = listOf(shortcut)
        }

        setContent {
            val appTheme by appViewModel.appTheme.collectAsStateWithLifecycle()
            val studioConfig by ThemeStudioStore.config.collectAsState()

            FastingTrackerTheme(theme = appTheme, studioConfig = studioConfig) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        endFastTriggerCount = endFastTriggerCount,
                        onEndFastTriggerConsumed = { endFastTriggerCount = 0 }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        appViewModel.onAppResumed()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == NotificationHelper.ACTION_END_FAST) {
            endFastTriggerCount++
            intent.action = null
        }
    }

    private fun requestHighRefreshRate() {
        val displayManager = getSystemService(DisplayManager::class.java)
        val activeDisplay = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display else null)
            ?: displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
            ?: return
        val currentMode = activeDisplay.mode
        val bestMode = activeDisplay.supportedModes
            .filter {
                it.physicalWidth == currentMode.physicalWidth &&
                    it.physicalHeight == currentMode.physicalHeight
            }
            .maxByOrNull { it.refreshRate }
            ?: return
        window.attributes = window.attributes.apply {
            preferredDisplayModeId = bestMode.modeId
            preferredRefreshRate = bestMode.refreshRate
        }
    }
}

private data class TopLevelDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainScreen(
    endFastTriggerCount: Int = 0,
    onEndFastTriggerConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val studioConfig = LocalThemeStudioConfig.current
    val resolvedColors = LocalResolvedThemeColors.current
    val fastingColors = LocalFastingColors.current
    val pageCount = if (studioConfig.themeStudioTabEnabled) 4 else 3
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val coroutineScope = rememberCoroutineScope()
    var showStudioDialog by remember { mutableStateOf(false) }
    var navigateToStudio by remember { mutableStateOf(false) }

    val destinations = buildList {
        add(TopLevelDestination(R.string.nav_timer, Icons.Rounded.Timer, Icons.Outlined.Timer))
        add(TopLevelDestination(R.string.nav_stats, Icons.Rounded.BarChart, Icons.Outlined.BarChart))
        add(TopLevelDestination(R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings))
        if (studioConfig.themeStudioTabEnabled) {
            add(TopLevelDestination(R.string.theme_studio_title, Icons.Rounded.Palette, Icons.Rounded.Palette))
        }
    }

    // If user tapped "End Fast" from Super Island / notification, jump to Timer page
    LaunchedEffect(endFastTriggerCount) {
        if (endFastTriggerCount > 0) {
            pagerState.animateScrollToPage(0)
        }
    }

    LaunchedEffect(studioConfig.themeStudioTabEnabled, navigateToStudio) {
        if (studioConfig.themeStudioTabEnabled && navigateToStudio) {
            pagerState.animateScrollToPage(3)
            navigateToStudio = false
        }
    }

    fun hideThemeStudio() {
        coroutineScope.launch {
            if (pagerState.currentPage >= 3) pagerState.scrollToPage(2)
            ThemeStudioStore.setThemeStudioTabEnabled(context, false)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1
        ) { page ->
            when (page) {
                0 -> HomeScreen(
                    endFastTriggerCount = endFastTriggerCount,
                    onEndFastTriggerConsumed = onEndFastTriggerConsumed
                )
                1 -> ProgressScreen()
                2 -> SettingsScreen()
                else -> ThemeStudioScreen(onHideStudio = { hideThemeStudio() })
            }
        }

        val barShape = RoundedCornerShape(studioConfig.bottomBarCornerDp.dp)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = AppPrimaryBarHorizontalPadding, vertical = 14.dp)
                .fillMaxWidth()
                .height(AppPrimaryBarHeight)
                .shadow(
                    elevation = 8.dp,
                    shape = barShape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.10f)
                ),
            shape = barShape,
            color = fastingColors.bottomBar,
            border = if (studioConfig.bottomBarBorderDp > 0f) {
                BorderStroke(studioConfig.bottomBarBorderDp.dp, resolvedColors.border)
            } else {
                null
            }
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEachIndexed { index, dest ->
                    val selected = pagerState.currentPage == index
                    val tabTint = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        resolvedColors.suggestionText
                    }
                    val tabModifier = if (index == 2) {
                        Modifier.combinedClickable(
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showStudioDialog = true
                            }
                        )
                    } else {
                        Modifier.clickable {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(tabModifier),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 48.dp, height = 38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    } else {
                                        Color.Transparent
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = stringResource(dest.labelRes),
                                modifier = Modifier.size(24.dp),
                                tint = tabTint
                            )
                        }
                    }
                }
            }
        }
    }

    if (showStudioDialog) {
        val studioEnabled = studioConfig.themeStudioTabEnabled
        AlertDialog(
            onDismissRequest = { showStudioDialog = false },
            shape = RoundedCornerShape(studioConfig.sheetCornerDp.dp),
            containerColor = resolvedColors.card,
            title = {
                Text(
                    text = stringResource(
                        if (studioEnabled) R.string.studio_hide_dialog_title
                        else R.string.studio_enable_dialog_title
                    ),
                    color = resolvedColors.cardHeaderText
                )
            },
            text = {
                Text(
                    text = stringResource(
                        if (studioEnabled) R.string.studio_hide_dialog_message
                        else R.string.studio_enable_dialog_message
                    ),
                    color = resolvedColors.mainText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showStudioDialog = false
                        if (studioEnabled) {
                            hideThemeStudio()
                        } else {
                            ThemeStudioStore.setThemeStudioTabEnabled(context, true)
                            navigateToStudio = true
                        }
                    }
                ) {
                    Text(
                        stringResource(
                            if (studioEnabled) R.string.studio_hide_action
                            else R.string.studio_enable_action
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showStudioDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
