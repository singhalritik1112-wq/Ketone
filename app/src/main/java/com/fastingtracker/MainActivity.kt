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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.fastingtracker.notification.NotificationHelper
import com.fastingtracker.presentation.AppViewModel
import com.fastingtracker.presentation.home.HomeScreen
import com.fastingtracker.presentation.progress.ProgressScreen
import com.fastingtracker.presentation.settings.SettingsScreen
import com.fastingtracker.ui.theme.CustomColorPaletteStore
import com.fastingtracker.ui.theme.FastingTrackerTheme
import com.fastingtracker.ui.theme.LocalFastingColors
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
        CustomColorPaletteStore.init(this)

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
            val customPalette by CustomColorPaletteStore.palette.collectAsState()

            FastingTrackerTheme(appTheme = appTheme, customPalette = customPalette) {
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
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()
    val fastingColors = LocalFastingColors.current

    val destinations = listOf(
        TopLevelDestination(R.string.nav_timer, Icons.Rounded.Timer, Icons.Outlined.Timer),
        TopLevelDestination(R.string.nav_stats, Icons.Rounded.BarChart, Icons.Outlined.BarChart),
        TopLevelDestination(R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings)
    )

    // If user tapped "End Fast" from Super Island / notification, jump to Timer page
    LaunchedEffect(endFastTriggerCount) {
        if (endFastTriggerCount > 0) {
            pagerState.animateScrollToPage(0)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                HorizontalDivider(thickness = 1.dp, color = fastingColors.cardBorder)
                NavigationBar(
                    containerColor = fastingColors.bottomBar,
                    tonalElevation = 0.dp
                ) {
                    destinations.forEachIndexed { index, dest ->
                        val selected = pagerState.currentPage == index
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(dest.labelRes),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            beyondViewportPageCount = 1
        ) { page ->
            when (page) {
                0 -> HomeScreen(
                    endFastTriggerCount = endFastTriggerCount,
                    onEndFastTriggerConsumed = onEndFastTriggerConsumed
                )
                1 -> ProgressScreen()
                else -> SettingsScreen()
            }
        }
    }
}
