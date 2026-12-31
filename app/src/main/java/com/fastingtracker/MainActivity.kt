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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.InsertChart
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.InsertChart
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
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
import com.fastingtracker.ui.theme.LocalResolvedThemeColors
import com.fastingtracker.ui.theme.LocalThemeStudioConfig
import com.fastingtracker.ui.theme.ThemeStudioScreen
import com.fastingtracker.ui.theme.ThemeStudioStore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs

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

private val TopLevelDestinations = listOf(
    TopLevelDestination(R.string.nav_timer, Icons.Filled.Timer, Icons.Outlined.Timer),
    TopLevelDestination(R.string.nav_stats, Icons.Filled.InsertChart, Icons.Outlined.InsertChart),
    TopLevelDestination(R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings),
    TopLevelDestination(R.string.theme_studio_title, Icons.Filled.Palette, Icons.Outlined.Palette)
)

@Composable
fun MainScreen(
    endFastTriggerCount: Int = 0,
    onEndFastTriggerConsumed: () -> Unit = {}
) {
    val studioConfig = LocalThemeStudioConfig.current
    val resolvedColors = LocalResolvedThemeColors.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val destinations = TopLevelDestinations

    // If user tapped "End Fast" from Super Island / notification, jump to Timer page
    LaunchedEffect(endFastTriggerCount) {
        if (endFastTriggerCount > 0) {
            pagerState.animateScrollToPage(0)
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
                else -> ThemeStudioScreen()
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
            color = resolvedColors.bottomBar,
            border = if (studioConfig.bottomBarBorderDp > 0f) {
                BorderStroke(studioConfig.bottomBarBorderDp.dp, resolvedColors.border)
            } else {
                null
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                var isScrubbing by remember { mutableStateOf(false) }
                var scrubX by remember { mutableFloatStateOf(0f) }
                var hoveredIndex by remember { mutableIntStateOf(0) }
                val indicatorAlpha = animateFloatAsState(
                    targetValue = if (isScrubbing) 1f else 0f,
                    label = "bottomBarScrubIndicator"
                )
                val indicatorRadiusPx = with(density) { 21.dp.toPx() }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(destinations.size) {
                            val count = destinations.size
                            coroutineScope {
                                val scope = this
                                var scrollJob: Job? = null
                                awaitEachGesture {
                                    scrollJob?.cancel()
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val width = size.width.toFloat().coerceAtLeast(1f)
                                    val segmentWidth = width / count
                                    val downX = down.position.x
                                    val downY = down.position.y
                                    var scrubbing = false
                                    var lastHovered = pagerState.currentPage
                                    try {
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                            if (!change.pressed) {
                                                if (!scrubbing) {
                                                    val tapped = (downX / segmentWidth).toInt().coerceIn(0, count - 1)
                                                    scrollJob?.cancel()
                                                    scrollJob = scope.launch {
                                                        pagerState.animateScrollToPage(tapped)
                                                    }
                                                } else {
                                                    change.consume()
                                                }
                                                break
                                            }
                                            val totalDx = change.position.x - downX
                                            val totalDy = change.position.y - downY
                                            if (!scrubbing) {
                                                if (abs(totalDx) < viewConfiguration.touchSlop &&
                                                    abs(totalDy) < viewConfiguration.touchSlop
                                                ) {
                                                    continue
                                                }
                                                if (abs(totalDy) > abs(totalDx)) {
                                                    // Vertical intent: yield without consuming.
                                                    break
                                                }
                                                scrubbing = true
                                                isScrubbing = true
                                                scrubX = change.position.x.coerceIn(0f, width)
                                                val initialIndex = (scrubX / width * count)
                                                    .toInt()
                                                    .coerceIn(0, count - 1)
                                                hoveredIndex = initialIndex
                                                if (initialIndex != lastHovered) {
                                                    lastHovered = initialIndex
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    scrollJob?.cancel()
                                                    scrollJob = scope.launch {
                                                        pagerState.scrollToPage(initialIndex)
                                                    }
                                                }
                                            }
                                            if (scrubbing) {
                                                scrubX = change.position.x.coerceIn(0f, width)
                                                val index = (scrubX / width * count)
                                                    .toInt()
                                                    .coerceIn(0, count - 1)
                                                if (index != lastHovered) {
                                                    lastHovered = index
                                                    hoveredIndex = index
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    scrollJob?.cancel()
                                                    scrollJob = scope.launch {
                                                        pagerState.scrollToPage(index)
                                                    }
                                                }
                                                change.consume()
                                            }
                                        }
                                    } finally {
                                        if (scrubbing) isScrubbing = false
                                    }
                                }
                            }
                        }
                ) {
                    // Scrub-only tracking halo; invisible at rest (zero grey pill).
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(42.dp)
                            .graphicsLayer {
                                translationX = scrubX - indicatorRadiusPx
                                alpha = indicatorAlpha.value
                            }
                            .background(
                                color = resolvedColors.bottomBarActiveIcon.copy(alpha = 0.14f),
                                shape = CircleShape
                            )
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        destinations.forEachIndexed { index, dest ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes),
                                    modifier = Modifier
                                        .size(24.dp)
                                        .graphicsLayer {
                                            val active = isScrubbing && hoveredIndex == index
                                            val scale = if (active) 1.12f else 1f
                                            scaleX = scale
                                            scaleY = scale
                                        },
                                    tint = if (selected) {
                                        resolvedColors.bottomBarActiveIcon
                                    } else {
                                        resolvedColors.bottomBarInactiveIcon
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
