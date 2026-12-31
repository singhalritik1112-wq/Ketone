package com.fastingtracker.presentation.progress

import android.view.HapticFeedbackConstants
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fastingtracker.R
import com.fastingtracker.domain.model.FastingSession
import com.fastingtracker.domain.model.Plan
import com.fastingtracker.domain.model.ShareCardBuilder
import com.fastingtracker.domain.model.ShareCardPayload
import com.fastingtracker.domain.usecase.statistics.AchievementKey
import com.fastingtracker.domain.util.DailyFastingDistributor
import com.fastingtracker.presentation.components.DateTimePickerFlow
import com.fastingtracker.presentation.components.FastingVisuals
import com.fastingtracker.presentation.share.ShareCardPeekDialog
import com.fastingtracker.presentation.share.ShareCardPreviewSheet
import com.fastingtracker.ui.theme.AppFloatingBarClearance
import com.fastingtracker.ui.theme.AppPrimaryBarHeight
import com.fastingtracker.ui.theme.LocalFastingColors
import com.fastingtracker.ui.theme.LocalResolvedThemeColors
import com.fastingtracker.ui.theme.LocalThemeStudioConfig
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

private val HistoryDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
private val HistoryTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val MonthFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy / MM")
private val DayFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
private val EditorTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm")
private val WeekdayLabelRes = listOf(
    R.string.weekday_mon,
    R.string.weekday_tue,
    R.string.weekday_wed,
    R.string.weekday_thu,
    R.string.weekday_fri,
    R.string.weekday_sat,
    R.string.weekday_sun
)

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val view = LocalView.current
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolvedColors = LocalResolvedThemeColors.current

    var editingSession by remember { mutableStateOf<FastingSession?>(null) }
    var pendingDeleteSession by remember { mutableStateOf<FastingSession?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }
    var editorValidationError by remember { mutableStateOf<String?>(null) }
    var selectedAchievementId by remember { mutableStateOf<String?>(null) }
    var sharePeekPayload by remember { mutableStateOf<ShareCardPayload?>(null) }
    var sharePeekHistorySession by remember { mutableStateOf<FastingSession?>(null) }
    var sharePreviewPayload by remember { mutableStateOf<ShareCardPayload?>(null) }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ProgressEffect.ShowMessage -> snackbarHostState.showSnackbar(context.getString(effect.messageRes))
                is ProgressEffect.ShowValidationError -> editorValidationError = context.getString(effect.errorRes)
                is ProgressEffect.ShowError -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            else -> {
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
                    // Header with Manual Add action aligned right
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    editorValidationError = null
                                    showAddSheet = true
                                },
                                shape = RoundedCornerShape(studio.pillCornerDp.dp),
                                color = resolvedColors.pill,
                                border = if (studio.pillBorderDp > 0f) {
                                    BorderStroke(studio.pillBorderDp.dp, resolvedColors.border)
                                } else {
                                    null
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = stringResource(R.string.log_past_fast),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // 2x2 Organic Minimal Summary Cards (Vector Icons)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricCard(
                                    title = stringResource(R.string.total_fasts),
                                    value = uiState.statistics.totalSessions.toString(),
                                    iconRes = R.drawable.ic_ft_stat_total,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricCard(
                                    title = stringResource(R.string.current_streak),
                                    value = stringResource(R.string.streak_days_short, uiState.statistics.currentStreak),
                                    iconRes = R.drawable.ic_ft_phase_fat_burning,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricCard(
                                    title = stringResource(R.string.longest_fast),
                                    value = String.format(Locale.US, "%.1fh", uiState.statistics.longestFastingTimeHours),
                                    iconRes = R.drawable.ic_ft_stat_longest,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricCard(
                                    title = stringResource(R.string.average_fast),
                                    value = String.format(Locale.US, "%.1fh", uiState.statistics.averageFastingTimeHours),
                                    iconRes = R.drawable.ic_ft_stat_average,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Interactive Achievement Badges (Vector Icons + Tap to view criteria/progress)
                    if (uiState.statistics.achievements.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(uiState.statistics.achievements, key = { it.id }) { achievement ->
                                        val labelRes = FastingVisuals.achievementTitleRes(achievement.labelKey)
                                        val iconRes = FastingVisuals.achievementIconRes(achievement.labelKey)
                                        val isSelected = selectedAchievementId == achievement.id

                                        Surface(
                                            onClick = {
                                                selectedAchievementId = if (isSelected) null else achievement.id
                                            },
                                            shape = RoundedCornerShape(studio.pillCornerDp.dp),
                                            color = if (achievement.unlocked) fastingColors.fastSoftBg else resolvedColors.pill,
                                            border = when {
                                                isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                                achievement.unlocked -> BorderStroke(
                                                    maxOf(studio.pillBorderDp, 0.5f).dp,
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                                )
                                                studio.pillBorderDp > 0f -> BorderStroke(
                                                    studio.pillBorderDp.dp,
                                                    resolvedColors.border
                                                )
                                                else -> null
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource(iconRes),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = if (achievement.unlocked) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        resolvedColors.suggestionText.copy(alpha = 0.45f)
                                                    }
                                                )
                                                Text(
                                                    text = stringResource(labelRes),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (achievement.unlocked) {
                                                        resolvedColors.mainText
                                                    } else {
                                                        resolvedColors.suggestionText.copy(alpha = 0.6f)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                val activeAchievement = uiState.statistics.achievements.firstOrNull {
                                    it.id == selectedAchievementId
                                }
                                AnimatedVisibility(visible = activeAchievement != null) {
                                    activeAchievement?.let { ach ->
                                        val longestFormatted = String.format(Locale.US, "%.1fh", uiState.statistics.longestFastingTimeHours)
                                        val criteriaText = when (ach.labelKey) {
                                            AchievementKey.FIRST_FAST -> stringResource(
                                                R.string.achievement_first_fast_desc,
                                                uiState.statistics.totalSessions.coerceAtMost(1)
                                            )
                                            AchievementKey.CLUB_16H -> stringResource(R.string.achievement_16h_desc, longestFormatted)
                                            AchievementKey.CLUB_18H -> stringResource(R.string.achievement_18h_desc, longestFormatted)
                                            AchievementKey.WARRIOR_24H -> stringResource(R.string.achievement_24h_desc, longestFormatted)
                                            AchievementKey.STREAK_7_DAYS -> stringResource(R.string.achievement_7d_desc, uiState.statistics.currentStreak)
                                        }

                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(studio.cardCornerDp.dp),
                                            color = resolvedColors.card,
                                            border = if (studio.cardBorderDp > 0f) {
                                                BorderStroke(studio.cardBorderDp.dp, resolvedColors.border)
                                            } else {
                                                null
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(if (ach.unlocked) fastingColors.fastSoftBg else MaterialTheme.colorScheme.surfaceContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        painter = painterResource(FastingVisuals.achievementIconRes(ach.labelKey)),
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp),
                                                        tint = if (ach.unlocked) MaterialTheme.colorScheme.primary else resolvedColors.suggestionText
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text(
                                                            text = stringResource(FastingVisuals.achievementTitleRes(ach.labelKey)),
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = resolvedColors.cardHeaderText
                                                        )
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = if (ach.unlocked) fastingColors.fastSoftBg else MaterialTheme.colorScheme.surfaceContainer
                                                        ) {
                                                            Text(
                                                                text = stringResource(
                                                                    if (ach.unlocked) R.string.achievement_unlocked_badge
                                                                    else R.string.achievement_locked_badge
                                                                ),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = if (ach.unlocked) MaterialTheme.colorScheme.primary else resolvedColors.suggestionText,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(3.dp))
                                                    Text(
                                                        text = criteriaText,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = resolvedColors.suggestionText
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { selectedAchievementId = null },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = stringResource(R.string.close),
                                                        modifier = Modifier.size(16.dp),
                                                        tint = resolvedColors.suggestionText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Saturated 7-Day Bar Chart with Right-Aligned Scale Ticks
                    item {
                        val weeklyPayload = remember(uiState.sessionHistory, uiState.statistics.currentStreak) {
                            ShareCardBuilder.weekly(
                                sessions = uiState.sessionHistory,
                                currentStreak = uiState.statistics.currentStreak
                            )
                        }
                        WeeklyChartCard(
                            sessions = uiState.sessionHistory,
                            onLongPressShare = weeklyPayload?.let { payload ->
                                {
                                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                    sharePeekHistorySession = null
                                    sharePeekPayload = payload
                                }
                            }
                        )
                    }

                    // Monthly Rhythm Heatmap with Explicit Weekday Header Row & Compact 4-Level Legend
                    item {
                        MonthlyHeatmapCard(
                            sessions = uiState.sessionHistory,
                            currentStreak = uiState.statistics.currentStreak,
                            onLongPressShare = { payload ->
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                sharePeekHistorySession = null
                                sharePeekPayload = payload
                            }
                        )
                    }

                    // History Section Header
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.fasting_history),
                                style = MaterialTheme.typography.titleLarge,
                                color = resolvedColors.cardHeaderText
                            )
                            Text(
                                text = stringResource(R.string.tap_to_edit_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = resolvedColors.suggestionText
                            )
                        }
                    }

                    if (uiState.sessionHistory.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(studio.cardCornerDp.dp),
                                color = resolvedColors.card,
                                border = if (studio.cardBorderDp > 0f) {
                                    BorderStroke(studio.cardBorderDp.dp, resolvedColors.border)
                                } else {
                                    null
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.no_history_yet),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = resolvedColors.suggestionText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(28.dp)
                                )
                            }
                        }
                    } else {
                        items(uiState.sessionHistory, key = { it.id ?: it.startTime.toEpochMilli() }) { session ->
                            val plan = uiState.plansById[session.planId]
                            HistoryRowCard(
                                session = session,
                                planName = plan?.name ?: "16:8",
                                onClick = {
                                    editorValidationError = null
                                    editingSession = session
                                },
                                onLongClick = {
                                    ShareCardBuilder.completed(
                                        session = session,
                                        plan = plan,
                                        currentStreak = uiState.statistics.currentStreak
                                    )?.let { payload ->
                                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                        sharePeekHistorySession = session
                                        sharePeekPayload = payload
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet || editingSession != null) {
        SessionEditorSheet(
            existingSession = editingSession,
            plans = uiState.plans,
            validationError = editorValidationError,
            onClearError = { editorValidationError = null },
            onSave = { planId, start, end, mood, notes ->
                viewModel.saveSession(
                    sessionId = editingSession?.id,
                    planId = planId,
                    startTime = start,
                    endTime = end,
                    mood = mood,
                    notes = notes,
                    onSaved = {
                        showAddSheet = false
                        editingSession = null
                        editorValidationError = null
                    }
                )
            },
            onDelete = editingSession?.id?.let { id ->
                {
                    viewModel.deleteSession(id)
                    editingSession = null
                }
            },
            onDismiss = {
                showAddSheet = false
                editingSession = null
                editorValidationError = null
            }
        )
    }

    // Calm Share Cards Peek Dialog & Preview Sheet (SPEC.md §3.8 Direction A)
    sharePeekPayload?.let { payload ->
        val historySession = sharePeekHistorySession
        ShareCardPeekDialog(
            payload = payload,
            onDismiss = {
                sharePeekPayload = null
                sharePeekHistorySession = null
            },
            onCustomize = { sharePreviewPayload = it },
            onEditRecord = historySession?.let { s ->
                {
                    editorValidationError = null
                    editingSession = s
                }
            },
            onDeleteRecord = historySession?.let { s ->
                { pendingDeleteSession = s }
            }
        )
    }

    sharePreviewPayload?.let { payload ->
        ShareCardPreviewSheet(
            payload = payload,
            onDismiss = { sharePreviewPayload = null }
        )
    }

    pendingDeleteSession?.let { session ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSession = null },
            shape = RoundedCornerShape(studio.sheetCornerDp.dp),
            containerColor = resolvedColors.card,
            title = { Text(stringResource(R.string.share_delete_record), color = resolvedColors.cardHeaderText) },
            text = { Text(stringResource(R.string.delete_record_confirm), color = resolvedColors.mainText) },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HollowCancelPill(
                        onClick = { pendingDeleteSession = null },
                        shape = RoundedCornerShape(studio.buttonCornerDp.dp),
                        modifier = Modifier.weight(1f)
                    )
                    AccentPillButton(
                        text = stringResource(R.string.delete),
                        onClick = {
                            session.id?.let { viewModel.deleteSession(it) }
                            pendingDeleteSession = null
                        },
                        shape = RoundedCornerShape(studio.buttonCornerDp.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        )
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier
) {
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(studio.cardCornerDp.dp),
        color = resolved.card,
        border = if (studio.cardBorderDp > 0f) {
            BorderStroke(studio.cardBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = resolved.cardHeaderText,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                )
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = resolved.mainText
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WeeklyChartCard(
    sessions: List<FastingSession>,
    onLongPressShare: (() -> Unit)? = null
) {
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val cardShape = RoundedCornerShape(studio.cardCornerDp.dp)
    val shareActionLabel = stringResource(R.string.share_card_title)
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val last7Days = remember(today) { (6 downTo 0).map { today.minusDays(it.toLong()) } }

    val hoursPerDay = remember(sessions, last7Days) {
        val dailyMap = DailyFastingDistributor.hoursByDay(sessions, zone)
        last7Days.map { date -> dailyMap[date] ?: 0.0 }
    }
    var selectedIdx by remember { mutableIntStateOf(6) }
    val maxHours = max(ceil(hoursPerDay.maxOrNull() ?: 0.0), 24.0)
    val goalHours = 16.0
    val plotHeightDp = 124.dp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .then(
                if (onLongPressShare != null) {
                    Modifier
                        .semantics {
                            customActions = listOf(
                                CustomAccessibilityAction(shareActionLabel) {
                                    onLongPressShare()
                                    true
                                }
                            )
                        }
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                            onLongClick = onLongPressShare
                        )
                } else {
                    Modifier
                }
            ),
        shape = cardShape,
        color = resolved.card,
        border = if (studio.cardBorderDp > 0f) {
            BorderStroke(studio.cardBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.weekly_overview),
                    style = MaterialTheme.typography.titleMedium,
                    color = resolved.cardHeaderText
                )
                val selDate = last7Days[selectedIdx]
                val selDayName = selDate.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                Surface(
                    shape = CircleShape,
                    color = fastingColors.fastSoftBg
                ) {
                    Text(
                        text = "$selDayName · ${String.format(Locale.US, "%.1fh", hoursPerDay[selectedIdx])}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Bars + Dashed 16h Reference Line + Day Labels
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(plotHeightDp)
                    ) {
                        val goalFractionFromTop = (1f - (goalHours / maxHours).toFloat()).coerceIn(0.05f, 0.95f)
                        val primaryColor = MaterialTheme.colorScheme.primary
                        val trackBorder = fastingColors.cardBorder

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithCache {
                                    val goalY = size.height * goalFractionFromTop
                                    val goalColor = primaryColor.copy(alpha = 0.55f)
                                    val stroke = 1.dp.toPx()
                                    val dashEffect = PathEffect.dashPathEffect(
                                        floatArrayOf(10f, 8f),
                                        0f
                                    )
                                    onDrawBehind {
                                        drawLine(
                                            color = goalColor,
                                            start = Offset(0f, goalY),
                                            end = Offset(size.width, goalY),
                                            strokeWidth = stroke,
                                            pathEffect = dashEffect
                                        )
                                        drawLine(
                                            color = trackBorder,
                                            start = Offset(0f, size.height),
                                            end = Offset(size.width, size.height),
                                            strokeWidth = stroke
                                        )
                                    }
                                }
                        )

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            last7Days.forEachIndexed { idx, _ ->
                                val hrs = hoursPerDay[idx]
                                val isSelected = idx == selectedIdx
                                val heightFraction = if (hrs <= 0.0) 0.04f else (hrs / maxHours).toFloat().coerceIn(0.07f, 1f)
                                val barShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(8.dp))
                                        .combinedClickable(
                                            onClick = { selectedIdx = idx },
                                            onLongClick = onLongPressShare
                                        ),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    val barModifier = Modifier
                                        .width(22.dp)
                                        .height(plotHeightDp * heightFraction)
                                        .clip(barShape)

                                    when {
                                        hrs <= 0.0 -> {
                                            Box(
                                                modifier = barModifier
                                                    .background(fastingColors.ringTrack)
                                                    .then(
                                                        if (isSelected) Modifier.border(
                                                            1.dp,
                                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                                            barShape
                                                        ) else Modifier
                                                    )
                                            )
                                        }
                                        isSelected -> {
                                            Box(
                                                modifier = barModifier.background(
                                                    Brush.verticalGradient(
                                                        listOf(fastingColors.fastGradientStart, fastingColors.fastGradientEnd)
                                                    )
                                                )
                                            )
                                        }
                                        hrs >= goalHours -> {
                                            Box(modifier = barModifier.background(fastingColors.fastGradientStart))
                                        }
                                        else -> {
                                            Box(modifier = barModifier.background(fastingColors.fastGradientEnd.copy(alpha = 0.72f)))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        last7Days.forEachIndexed { idx, date ->
                            val isSelected = idx == selectedIdx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .combinedClickable(
                                        onClick = { selectedIdx = idx },
                                        onLongClick = onLongPressShare
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else resolved.suggestionText
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right-Aligned Y-Axis Scale Ticks (0h / 12h / 16h / 24h+)
                val ceilingHours = maxHours.toInt()
                val ticks = remember(ceilingHours) {
                    listOf(ceilingHours, 16, 12, 0).distinct()
                }
                BoxWithConstraints(
                    modifier = Modifier
                        .width(30.dp)
                        .height(plotHeightDp)
                ) {
                    val containerHeight = maxHeight
                    ticks.forEach { tick ->
                        val fractionFromTop = (1f - (tick.toFloat() / maxHours.toFloat())).coerceIn(0f, 1f)
                        val yOffset = (containerHeight - 12.dp) * fractionFromTop
                        Text(
                            text = "${tick}h",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (tick == 16) MaterialTheme.colorScheme.primary else resolved.suggestionText,
                            fontWeight = if (tick == 16) FontWeight.SemiBold else FontWeight.Normal,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = yOffset)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.weekly_target_label, goalHours.toInt()),
                style = MaterialTheme.typography.labelSmall,
                color = resolved.suggestionText
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MonthlyHeatmapCard(
    sessions: List<FastingSession>,
    currentStreak: Int,
    onLongPressShare: (ShareCardPayload.MonthlyHeatmap) -> Unit
) {
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val cardShape = RoundedCornerShape(studio.cardCornerDp.dp)
    val shareActionLabel = stringResource(R.string.share_card_title)
    val zone = ZoneId.systemDefault()
    val currentMonth = remember { YearMonth.now(zone) }
    var displayedMonth by remember { mutableStateOf(currentMonth) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    val monthlyPayload = remember(sessions, displayedMonth, currentStreak) {
        ShareCardBuilder.monthlyHeatmap(
            sessions = sessions,
            displayedMonth = displayedMonth,
            currentStreak = currentStreak,
            zone = zone
        )
    }
    val longPressHandler: (() -> Unit)? = monthlyPayload?.let { payload ->
        { onLongPressShare(payload) }
    }

    val dailyHours = remember(sessions, displayedMonth) {
        DailyFastingDistributor.hoursForMonth(sessions, displayedMonth, zone)
    }

    val daysInMonth = displayedMonth.lengthOfMonth()
    val firstDayOffset = displayedMonth.atDay(1).dayOfWeek.value - 1 // Mon = 0

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .then(
                if (longPressHandler != null) {
                    Modifier
                        .semantics {
                            customActions = listOf(
                                CustomAccessibilityAction(shareActionLabel) {
                                    longPressHandler()
                                    true
                                }
                            )
                        }
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                            onLongClick = longPressHandler
                        )
                } else {
                    Modifier
                }
            ),
        shape = cardShape,
        color = resolved.card,
        border = if (studio.cardBorderDp > 0f) {
            BorderStroke(studio.cardBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.monthly_heatmap),
                    style = MaterialTheme.typography.titleMedium,
                    color = resolved.cardHeaderText
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            displayedMonth = displayedMonth.minusMonths(1)
                            selectedDate = null
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = displayedMonth.format(MonthFormatter),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = resolved.mainText
                    )
                    IconButton(
                        onClick = {
                            if (displayedMonth < currentMonth) {
                                displayedMonth = displayedMonth.plusMonths(1)
                                selectedDate = null
                            }
                        },
                        enabled = displayedMonth < currentMonth,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Explicit Monday-first Weekday Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WeekdayLabelRes.forEach { dayRes ->
                    Text(
                        text = stringResource(dayRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = resolved.suggestionText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val totalCells = firstDayOffset + daysInMonth
            val rows = (totalCells + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - firstDayOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val date = displayedMonth.atDay(dayNum)
                                val hrs = dailyHours[date] ?: 0.0
                                val bg = when {
                                    hrs >= 16.0 -> fastingColors.heatmap3
                                    hrs >= 12.0 -> fastingColors.heatmap2
                                    hrs > 0.0 -> fastingColors.heatmap1
                                    else -> fastingColors.heatmap0
                                }
                                val isSel = selectedDate == date
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .then(
                                            if (isSel) Modifier.border(
                                                2.dp,
                                                resolved.mainText,
                                                RoundedCornerShape(8.dp)
                                            ) else Modifier
                                        )
                                        .combinedClickable(
                                            onClick = { selectedDate = if (isSel) null else date },
                                            onLongClick = longPressHandler
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (hrs >= 12.0) Color.White else resolved.suggestionText
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                            }
                        }
                    }
                }
            }

            selectedDate?.let { date ->
                val hrs = dailyHours[date] ?: 0.0
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = date.format(DayFormatter),
                        style = MaterialTheme.typography.labelMedium,
                        color = resolved.suggestionText
                    )
                    Text(
                        text = if (hrs > 0.0) String.format(Locale.US, "%.1fh", hrs) else stringResource(R.string.heatmap_no_record),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hrs > 0.0) MaterialTheme.colorScheme.primary else resolved.suggestionText
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryRowCard(
    session: FastingSession,
    planName: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val cardShape = RoundedCornerShape(studio.cardCornerDp.dp)
    val shareActionLabel = stringResource(R.string.share_card_title)
    val zone = ZoneId.systemDefault()
    val endInstant = session.endTime ?: Instant.now()
    val startZdt = session.startTime.atZone(zone)
    val endZdt = endInstant.atZone(zone)
    val duration = Duration.between(session.startTime, endInstant)
    val hours = duration.toHours()
    val mins = duration.toMinutes() % 60
    val dateStr = startZdt.format(HistoryDateFormatter)
    val timeRange = "${startZdt.format(HistoryTimeFormatter)} → ${endZdt.format(HistoryTimeFormatter)}"
    val moodOption = FastingVisuals.moodOption(session.mood)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(shareActionLabel) {
                        onLongClick()
                        true
                    }
                )
            }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = cardShape,
        color = resolved.card,
        border = if (studio.cardBorderDp > 0f) {
            BorderStroke(studio.cardBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = dateStr, style = MaterialTheme.typography.titleSmall, color = resolved.mainText)
                    Surface(
                        shape = RoundedCornerShape(studio.pillCornerDp.dp),
                        color = resolved.pill,
                        border = if (studio.pillBorderDp > 0f) {
                            BorderStroke(studio.pillBorderDp.dp, resolved.border)
                        } else {
                            null
                        }
                    ) {
                        Text(
                            text = planName,
                            style = MaterialTheme.typography.labelSmall,
                            color = resolved.suggestionText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (moodOption != null) {
                        Icon(
                            painter = painterResource(moodOption.iconRes),
                            contentDescription = stringResource(moodOption.labelRes),
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = buildString {
                        append(timeRange)
                        if (!session.notes.isNullOrBlank()) {
                            append(" · ")
                            append(session.notes)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = resolved.suggestionText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${hours}h ${mins}m",
                    style = MaterialTheme.typography.titleMedium,
                    color = resolved.mainText
                )
                if (hours >= 16) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_ft_goal_reached),
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "${hours}h",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionEditorSheet(
    existingSession: FastingSession?,
    plans: List<Plan>,
    validationError: String?,
    onClearError: () -> Unit,
    onSave: (planId: Long, start: Instant, end: Instant, mood: Int?, notes: String?) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val buttonShape = RoundedCornerShape(studio.buttonCornerDp.dp)
    val defaultEnd = remember { Instant.now().minusSeconds(60) }
    val defaultStart = remember { defaultEnd.minusSeconds(16L * 3600) }

    var startTime by remember(existingSession) { mutableStateOf(existingSession?.startTime ?: defaultStart) }
    var endTime by remember(existingSession) { mutableStateOf(existingSession?.endTime ?: defaultEnd) }
    var selectedPlanId by remember(existingSession, plans) {
        mutableStateOf(existingSession?.planId ?: plans.firstOrNull()?.id ?: 1L)
    }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val zone = ZoneId.systemDefault()
    val durationMins = Duration.between(startTime, endTime).toMinutes()
    val durationText = if (durationMins > 0) "${durationMins / 60}h ${durationMins % 60}m" else "—"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = studio.sheetCornerDp.dp,
            topEnd = studio.sheetCornerDp.dp
        ),
        containerColor = resolved.card
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (onDelete != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Start & End Pickers
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = { onClearError(); pickingStart = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(studio.bentoCornerDp.dp),
                    color = resolved.bento,
                    border = if (studio.bentoBorderDp > 0f) {
                        BorderStroke(studio.bentoBorderDp.dp, resolved.border)
                    } else {
                        null
                    }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(stringResource(R.string.start_date_time), style = MaterialTheme.typography.labelSmall, color = resolved.bentoText.copy(alpha = 0.65f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(startTime.atZone(zone).format(EditorTimeFormatter), style = MaterialTheme.typography.titleSmall, color = resolved.bentoText)
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Surface(
                    onClick = { onClearError(); pickingEnd = true },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(studio.bentoCornerDp.dp),
                    color = resolved.bento,
                    border = if (studio.bentoBorderDp > 0f) {
                        BorderStroke(studio.bentoBorderDp.dp, resolved.border)
                    } else {
                        null
                    }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(stringResource(R.string.end_date_time), style = MaterialTheme.typography.labelSmall, color = resolved.bentoText.copy(alpha = 0.65f))
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(endTime.atZone(zone).format(EditorTimeFormatter), style = MaterialTheme.typography.titleSmall, color = resolved.bentoText)
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Calculated Duration Banner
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
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.calculated_duration), style = MaterialTheme.typography.labelMedium, color = resolved.suggestionText)
                    Text(durationText, style = MaterialTheme.typography.titleSmall, color = resolved.mainText)
                }
            }

            // Plan Chips
            if (plans.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(plans, key = { it.id ?: 0L }) { plan ->
                        val isSelectedPlan = plan.id == selectedPlanId
                        FilterChip(
                            selected = isSelectedPlan,
                            onClick = { plan.id?.let { selectedPlanId = it } },
                            label = { Text(plan.name) },
                            shape = RoundedCornerShape(studio.pillCornerDp.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = resolved.pill,
                                labelColor = resolved.mainText,
                                selectedContainerColor = fastingColors.fastSoftBg,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            ),
                            border = BorderStroke(
                                width = if (isSelectedPlan) 1.dp else studio.pillBorderDp.dp,
                                color = if (isSelectedPlan) MaterialTheme.colorScheme.primary else resolved.border
                            )
                        )
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HollowCancelPill(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(AppPrimaryBarHeight),
                    shape = buttonShape
                )
                AccentPillButton(
                    text = stringResource(R.string.save),
                    onClick = {
                        onSave(
                            selectedPlanId,
                            startTime,
                            endTime,
                            existingSession?.mood,
                            existingSession?.notes?.ifBlank { null }
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(AppPrimaryBarHeight),
                    shape = buttonShape
                )
            }
        }
    }

    if (pickingStart) {
        DateTimePickerFlow(
            initialInstant = startTime,
            onConfirm = { startTime = it; pickingStart = false },
            onDismiss = { pickingStart = false }
        )
    }
    if (pickingEnd) {
        DateTimePickerFlow(
            initialInstant = endTime,
            onConfirm = { endTime = it; pickingEnd = false },
            onDismiss = { pickingEnd = false }
        )
    }
    if (showDeleteConfirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = RoundedCornerShape(studio.sheetCornerDp.dp),
            containerColor = resolved.card,
            text = { Text(stringResource(R.string.delete_record_confirm), color = resolved.mainText) },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HollowCancelPill(
                        onClick = { showDeleteConfirm = false },
                        shape = RoundedCornerShape(studio.buttonCornerDp.dp),
                        modifier = Modifier.weight(1f)
                    )
                    AccentPillButton(
                        text = stringResource(R.string.delete),
                        onClick = { showDeleteConfirm = false; onDelete() },
                        shape = RoundedCornerShape(studio.buttonCornerDp.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        )
    }
}

@Composable
private fun HollowCancelPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = CircleShape,
    height: androidx.compose.ui.unit.Dp = AppPrimaryBarHeight
) {
    val resolved = LocalResolvedThemeColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.height(height),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, resolved.border)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.cancel),
                color = resolved.mainText,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AccentPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = CircleShape,
    height: androidx.compose.ui.unit.Dp = AppPrimaryBarHeight
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.height(height),
        shape = shape,
        color = resolved.accent,
        border = if (studio.buttonBorderDp > 0f) {
            BorderStroke(studio.buttonBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = resolved.buttonText,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center
            )
        }
    }
}
