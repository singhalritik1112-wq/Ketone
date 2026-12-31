package com.fastingtracker.presentation.home

import android.app.Activity
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fastingtracker.R
import com.fastingtracker.domain.model.Plan
import com.fastingtracker.domain.model.ShareCardBuilder
import com.fastingtracker.domain.model.ShareCardPayload
import com.fastingtracker.domain.usecase.fasting.EndFastingUseCase
import com.fastingtracker.presentation.components.DateTimePickerFlow
import com.fastingtracker.presentation.components.FastingVisuals
import com.fastingtracker.presentation.share.ShareCardPeekDialog
import com.fastingtracker.presentation.share.ShareCardPreviewSheet
import com.fastingtracker.ui.components.FastingPlansSheet
import com.fastingtracker.ui.theme.AppFloatingBarClearance
import com.fastingtracker.ui.theme.AppPrimaryBarHeight
import com.fastingtracker.ui.theme.LocalFastingColors
import com.fastingtracker.ui.theme.LocalResolvedThemeColors
import com.fastingtracker.ui.theme.LocalThemeStudioConfig
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    endFastTriggerCount: Int = 0,
    onEndFastTriggerConsumed: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val view = LocalView.current
    val studio = LocalThemeStudioConfig.current
    val resolvedColors = LocalResolvedThemeColors.current

    var showPlanSheet by remember { mutableStateOf(false) }
    var pendingDeletePlan by remember { mutableStateOf<Plan?>(null) }
    var showStartTimeSheet by remember { mutableStateOf(false) }
    var isAdjustingNewFast by remember { mutableStateOf(false) }
    var showEndFastSheet by remember { mutableStateOf(false) }
    var showTimelineSheet by remember { mutableStateOf(false) }
    var completionSummary by remember { mutableStateOf<CompletionSummary?>(null) }
    var showElapsedMode by remember { mutableStateOf(false) }
    var selectedMilestoneHours by remember { mutableStateOf<Int?>(null) }
    var sharePeekPayload by remember { mutableStateOf<ShareCardPayload?>(null) }
    var sharePreviewPayload by remember { mutableStateOf<ShareCardPayload?>(null) }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.ShowMessage -> snackbarHostState.showSnackbar(context.getString(effect.messageRes))
                is HomeEffect.ShowPlanSwitched -> snackbarHostState.showSnackbar(
                    context.getString(R.string.plan_switched_toast, effect.planName)
                )
                is HomeEffect.ShowCompletionSummary -> {
                    val hapticFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.LONG_PRESS
                    }
                    view.performHapticFeedback(hapticFlag)
                    completionSummary = effect.summary
                }
                is HomeEffect.RequestInAppReview -> {
                    (context as? Activity)?.let { viewModel.requestInAppReview(it) }
                }
                is HomeEffect.ShowError -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    LaunchedEffect(endFastTriggerCount, uiState) {
        if (endFastTriggerCount > 0 && uiState is HomeUiState.ActiveFasting) {
            showEndFastSheet = true
            onEndFastTriggerConsumed()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (val state = uiState) {
            is HomeUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is HomeUiState.Idle -> {
                val eatingProgress = if (state.lastEndedTime != null && state.eatingTargetSeconds != null && state.eatingTargetSeconds > 0) {
                    (state.eatingElapsedSeconds.toFloat() / state.eatingTargetSeconds.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val secondaryReadout = if (state.lastEndedTime != null && state.eatingTargetSeconds != null && state.eatingTargetSeconds > 0) {
                    "${(eatingProgress * 100f).roundToInt()}%"
                } else null

                TimerScreenBody(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    isFasting = false,
                    plan = state.selectedPlan,
                    currentStreak = state.currentStreak,
                    progressFraction = eatingProgress,
                    mainTimeText = if (state.lastEndedTime != null) formatHMS(state.eatingElapsedSeconds) else "00:00:00",
                    subLabel = if (state.lastEndedTime != null) stringResource(R.string.eating_elapsed_label) else stringResource(R.string.ready_to_fast),
                    secondaryReadout = secondaryReadout,
                    phasePillText = stringResource(R.string.eating_window_label),
                    phaseIconRes = R.drawable.ic_ft_eating,
                    isGoalReached = false,
                    elapsedHours = 0.0,
                    leftCardLabel = stringResource(R.string.last_ended_label),
                    leftCardValue = state.lastEndedTime?.let { formatShortClock(it) } ?: "—",
                    leftCardEditable = false,
                    rightCardLabel = stringResource(R.string.suggested_next_label),
                    rightCardValue = if (state.lastEndedTime != null && state.eatingTargetSeconds != null) {
                        formatSmartClock(state.lastEndedTime.plusSeconds(state.eatingTargetSeconds))
                    } else "—",
                    selectedMilestoneHours = null,
                    onPlanPillClick = { showPlanSheet = true },
                    onPhasePillClick = { showTimelineSheet = true },
                    onRingTap = {},
                    onMilestoneTap = {},
                    onLeftCardClick = {},
                    onPrimaryAction = {
                        val id = state.selectedPlan?.id ?: state.plans.firstOrNull()?.id ?: 1L
                        viewModel.onStartFasting(id, 0L)
                    }
                )
            }
            is HomeUiState.ActiveFasting -> {
                val p = state.progress
                val displaySeconds = if (p.isGoalReached || showElapsedMode) {
                    p.elapsedTimeSeconds
                } else {
                    p.remainingTimeSeconds
                }
                val subLabel = when {
                    p.isGoalReached -> stringResource(R.string.goal_reached_badge, formatHM(p.overtimeSeconds))
                    showElapsedMode -> stringResource(R.string.elapsed_label)
                    else -> stringResource(R.string.remaining_label)
                }
                val secondaryReadout = when {
                    p.isGoalReached -> "100%"
                    showElapsedMode -> stringResource(
                        R.string.remaining_compact_percent,
                        formatHM(p.remainingTimeSeconds),
                        p.progressPercent
                    )
                    else -> stringResource(
                        R.string.elapsed_compact_percent,
                        formatHM(p.elapsedTimeSeconds),
                        p.progressPercent
                    )
                }
                val phaseIconRes = if (p.isGoalReached) {
                    R.drawable.ic_ft_goal_reached
                } else {
                    FastingVisuals.phaseIconRes(p.phaseMilestone)
                }
                val phaseTitleRes = FastingVisuals.phaseTitleRes(p.phaseMilestone)

                TimerScreenBody(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    isFasting = true,
                    plan = state.selectedPlan,
                    currentStreak = state.currentStreak,
                    progressFraction = (p.progressPercent / 100f).coerceIn(0f, 1f),
                    mainTimeText = formatHMS(displaySeconds),
                    subLabel = subLabel,
                    secondaryReadout = secondaryReadout,
                    phasePillText = stringResource(phaseTitleRes),
                    phaseIconRes = phaseIconRes,
                    isGoalReached = p.isGoalReached,
                    elapsedHours = p.elapsedTimeSeconds / 3600.0,
                    leftCardLabel = stringResource(R.string.started_at_label),
                    leftCardValue = formatSmartClock(p.startTime),
                    leftCardEditable = true,
                    rightCardLabel = stringResource(R.string.target_end_label),
                    rightCardValue = formatSmartClock(p.expectedEndTime),
                    selectedMilestoneHours = selectedMilestoneHours,
                    onPlanPillClick = { showPlanSheet = true },
                    onPhasePillClick = { showTimelineSheet = true },
                    onRingTap = {
                        if (!p.isGoalReached) {
                            showElapsedMode = !showElapsedMode
                        }
                    },
                    onRingLongPress = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        sharePeekPayload = ShareCardBuilder.inProgress(
                            progress = p,
                            plan = state.selectedPlan,
                            currentStreak = state.currentStreak
                        )
                    },
                    onMilestoneTap = { hrs ->
                        selectedMilestoneHours = if (selectedMilestoneHours == hrs) null else hrs
                    },
                    onLeftCardClick = {
                        isAdjustingNewFast = false
                        showStartTimeSheet = true
                    },
                    onPrimaryAction = { showEndFastSheet = true }
                )
            }
        }
    }

    // 1. Grouped Plan Management BottomSheet (supports switching both in Idle & mid-fast)
    if (showPlanSheet) {
        val plans = when (val s = uiState) {
            is HomeUiState.Idle -> s.plans
            is HomeUiState.ActiveFasting -> s.plans
            else -> emptyList()
        }
        val selectedId = when (val s = uiState) {
            is HomeUiState.Idle -> s.selectedPlan?.id
            is HomeUiState.ActiveFasting -> s.selectedPlan?.id
            else -> null
        }
        val activePlanId = (uiState as? HomeUiState.ActiveFasting)?.selectedPlan?.id

        FastingPlansSheet(
            plans = plans,
            selectedPlanId = selectedId,
            activePlanId = activePlanId,
            onSelectPlan = { plan ->
                viewModel.onSelectPlan(plan)
                showPlanSheet = false
            },
            onCreateCustomPlan = { name, fastingHours, eatingHours ->
                viewModel.onCreatePlan(name, fastingHours, eatingHours)
            },
            onDeletePlan = { plan -> pendingDeletePlan = plan },
            onDismiss = { showPlanSheet = false }
        )
    }

    pendingDeletePlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { pendingDeletePlan = null },
            shape = RoundedCornerShape(studio.sheetCornerDp.dp),
            containerColor = resolvedColors.card,
            title = { Text(stringResource(R.string.delete_plan_title), color = resolvedColors.cardHeaderText) },
            text = { Text(stringResource(R.string.delete_plan_message, plan.name), color = resolvedColors.mainText) },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HollowCancelPill(
                        onClick = { pendingDeletePlan = null },
                        shape = RoundedCornerShape(studio.buttonCornerDp.dp),
                        modifier = Modifier.weight(1f)
                    )
                    AccentPillButton(
                        text = stringResource(R.string.delete),
                        onClick = {
                            plan.id?.let { viewModel.onDeletePlan(it) }
                            pendingDeletePlan = null
                        },
                        shape = RoundedCornerShape(studio.buttonCornerDp.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        )
    }

    // 2. Metabolic Timeline Sheet (0h -> 72h)
    if (showTimelineSheet) {
        val activeProgress = (uiState as? HomeUiState.ActiveFasting)?.progress
        MetabolicTimelineSheet(
            elapsedSeconds = activeProgress?.elapsedTimeSeconds,
            onDismiss = { showTimelineSheet = false }
        )
    }

    // 3. Start Time Adjust Sheet (Quick Chips + M3 Date/Time Picker)
    if (showStartTimeSheet) {
        val currentStart = (uiState as? HomeUiState.ActiveFasting)?.progress?.startTime ?: Instant.now()
        val selectedPlanId = when (val s = uiState) {
            is HomeUiState.Idle -> s.selectedPlan?.id ?: s.plans.firstOrNull()?.id ?: 1L
            is HomeUiState.ActiveFasting -> s.selectedPlan?.id ?: 1L
            else -> 1L
        }
        StartTimeAdjustSheet(
            initialInstant = currentStart,
            onQuickOffsetSelected = { offsetMinutes ->
                showStartTimeSheet = false
                if (isAdjustingNewFast) {
                    viewModel.onStartFasting(selectedPlanId, offsetMinutes)
                } else {
                    viewModel.onUpdateActiveStartTime(Instant.now().minusSeconds(offsetMinutes * 60L))
                }
            },
            onExactInstantSelected = { instant ->
                showStartTimeSheet = false
                if (isAdjustingNewFast) {
                    viewModel.onStartFastingAt(selectedPlanId, instant)
                } else {
                    viewModel.onUpdateActiveStartTime(instant)
                }
            },
            onDismiss = { showStartTimeSheet = false }
        )
    }

    // 4. End Fast Confirmation Sheet (<1h discard guard + optional Vector Mood & Note)
    if (showEndFastSheet) {
        val activeState = uiState as? HomeUiState.ActiveFasting
        if (activeState != null) {
            EndFastConfirmationSheet(
                progress = activeState.progress,
                onConfirmEnd = { endTime, mood, notes ->
                    showEndFastSheet = false
                    viewModel.onEndFasting(endTime = endTime, mood = mood, notes = notes)
                },
                onDismiss = { showEndFastSheet = false }
            )
        } else {
            showEndFastSheet = false
        }
    }

    // 5. Calm Completion Summary Card (duration, highest phase reached, updated streak)
    completionSummary?.let { summary ->
        CompletionSummarySheet(
            summary = summary,
            onShareClick = {
                sharePreviewPayload = summary.toSharePayload()
            },
            onDismiss = {
                completionSummary = null
                viewModel.onCompletionSummaryDismissed(summary)
            }
        )
    }

    // 6. Calm Share Cards Peek Dialog & Preview Sheet (SPEC.md §3.8 Direction A)
    sharePeekPayload?.let { payload ->
        ShareCardPeekDialog(
            payload = payload,
            onDismiss = { sharePeekPayload = null },
            onCustomize = { sharePreviewPayload = it }
        )
    }

    sharePreviewPayload?.let { payload ->
        ShareCardPreviewSheet(
            payload = payload,
            onDismiss = { sharePreviewPayload = null }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TimerScreenBody(
    modifier: Modifier,
    isFasting: Boolean,
    plan: Plan?,
    currentStreak: Int,
    progressFraction: Float,
    mainTimeText: String,
    subLabel: String,
    secondaryReadout: String?,
    phasePillText: String,
    @DrawableRes phaseIconRes: Int,
    isGoalReached: Boolean,
    elapsedHours: Double,
    leftCardLabel: String,
    leftCardValue: String,
    leftCardEditable: Boolean,
    rightCardLabel: String,
    rightCardValue: String,
    selectedMilestoneHours: Int?,
    onPlanPillClick: () -> Unit,
    onPhasePillClick: () -> Unit,
    onRingTap: () -> Unit,
    onRingLongPress: (() -> Unit)? = null,
    onMilestoneTap: (Int) -> Unit,
    onLeftCardClick: () -> Unit,
    onPrimaryAction: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val animatedProgress = animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 600),
        label = "ring_progress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .navigationBarsPadding()
            .padding(bottom = AppFloatingBarClearance)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Plan Pill (pinned, centered)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val planPillShape = RoundedCornerShape(studio.pillCornerDp.dp)
            Surface(
                onClick = onPlanPillClick,
                shape = planPillShape,
                color = resolved.pill,
                border = if (studio.pillBorderDp > 0f) {
                    BorderStroke(studio.pillBorderDp.dp, resolved.border)
                } else {
                    null
                }
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = plan?.let { p ->
                            val eating = p.eatingHours
                            if (eating == null || eating == 0) "${p.fastingHours}:00" else p.name
                        } ?: "16:8",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp),
                        style = MaterialTheme.typography.titleSmall,
                        color = resolved.mainText
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(18.dp),
                        tint = resolved.suggestionText
                    )
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = maxHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Organic Minimal 360° Ring with Clickable Circumference Milestone Nodes & Canvas Halo
        val targetHours = (plan?.fastingHours ?: 16).coerceAtLeast(1)
        val visibleMilestones = remember(isFasting, targetHours) {
            if (!isFasting) emptyList()
            else FastingVisuals.RING_MILESTONES.filter { it.hours <= targetHours }
        }

        val shareActionLabel = stringResource(R.string.share_card_title)
        Box(
            modifier = Modifier
                .size(292.dp)
                .clip(CircleShape)
                .then(
                    if (isFasting && onRingLongPress != null) {
                        Modifier.semantics {
                            customActions = listOf(
                                CustomAccessibilityAction(shareActionLabel) {
                                    onRingLongPress()
                                    true
                                }
                            )
                        }
                    } else {
                        Modifier
                    }
                )
                .combinedClickable(
                    enabled = isFasting,
                    onClick = onRingTap,
                    onLongClick = if (isFasting) onRingLongPress else null
                ),
            contentAlignment = Alignment.Center
        ) {
            val startColor = if (isFasting) fastingColors.fastGradientStart else fastingColors.eatGradientStart
            val endColor = if (isFasting) fastingColors.fastGradientEnd else fastingColors.eatGradientEnd
            val trackColor = fastingColors.ringTrack
            val canvasBg = MaterialTheme.colorScheme.background

            Box(
                modifier = Modifier
                    .size(252.dp)
                    .drawWithCache {
                        val strokeWidth = 18.dp.toPx()
                        val inset = strokeWidth / 2f
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(inset, inset)
                        val trackStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        val progressStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        val progressBrush = Brush.sweepGradient(listOf(startColor, endColor, startColor))
                        onDrawBehind {
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = trackStroke
                            )
                            val progress = animatedProgress.value
                            if (progress > 0f) {
                                rotate(degrees = -90f) {
                                    drawArc(
                                        brush = progressBrush,
                                        startAngle = 0f,
                                        sweepAngle = 360f * progress,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = progressStroke
                                    )
                                }
                            }
                        }
                    }
            )

            // Clickable Metabolic Milestone Nodes on the 360° circumference
            // Goal node (hours == targetHours) sits cleanly at exact 12 o'clock (-90°) with a 3dp canvas halo.
            visibleMilestones.forEach { ms ->
                val isGoalNode = ms.hours == targetHours
                val angleDeg = if (isGoalNode) {
                    -90.0
                } else {
                    val fraction = (ms.hours.toFloat() / targetHours.toFloat()).coerceIn(0.06f, 0.94f)
                    fraction * 360.0 - 90.0
                }
                val angleRad = Math.toRadians(angleDeg)
                val radiusDp = 117f // (252 - 18) / 2
                val xDp = (radiusDp * cos(angleRad)).toFloat()
                val yDp = (radiusDp * sin(angleRad)).toFloat()
                val unlocked = elapsedHours >= ms.hours
                val isSelected = selectedMilestoneHours == ms.hours

                val badgeAccent = when {
                    isGoalNode && isGoalReached -> MaterialTheme.colorScheme.tertiary
                    unlocked -> MaterialTheme.colorScheme.primary
                    else -> resolved.suggestionText
                }
                val badgeBg = when {
                    isGoalNode && isGoalReached -> MaterialTheme.colorScheme.tertiaryContainer
                    unlocked -> MaterialTheme.colorScheme.surfaceContainerLow
                    else -> MaterialTheme.colorScheme.surfaceContainer
                }
                val badgeBorder = when {
                    isSelected -> resolved.mainText
                    isGoalNode && isGoalReached -> MaterialTheme.colorScheme.tertiary
                    unlocked -> MaterialTheme.colorScheme.primary
                    else -> fastingColors.cardBorder
                }

                // 3dp canvas-colored outer halo (36dp outer around 30dp node)
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (xDp * density).roundToInt(),
                                y = (yDp * density).roundToInt()
                            )
                        }
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(canvasBg),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        onClick = { onMilestoneTap(ms.hours) },
                        modifier = Modifier.size(30.dp),
                        shape = CircleShape,
                        color = badgeBg,
                        border = BorderStroke(
                            width = if (unlocked || isSelected) 2.dp else 1.dp,
                            color = badgeBorder
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(
                                    if (isGoalNode && isGoalReached) R.drawable.ic_ft_goal_reached else ms.iconRes
                                ),
                                contentDescription = stringResource(ms.titleRes),
                                modifier = Modifier.size(16.dp),
                                tint = badgeAccent
                            )
                        }
                    }
                }
            }

            // Center Readout (clean, zero permanent "Tap to switch" clutter)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 36.dp)
            ) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isGoalReached) MaterialTheme.colorScheme.tertiary else resolved.suggestionText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = mainTimeText,
                    style = MaterialTheme.typography.displayLarge,
                    color = resolved.mainText
                )
                if (secondaryReadout != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = secondaryReadout,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isGoalReached) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            isGoalReached -> MaterialTheme.colorScheme.tertiary
                            isFasting -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.secondary
                        },
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Expandable Metabolic Milestone Explanation Card
        val activeMs = FastingVisuals.RING_MILESTONES.firstOrNull { it.hours == selectedMilestoneHours }
        AnimatedVisibility(visible = activeMs != null && isFasting) {
            activeMs?.let { ms ->
                val unlocked = elapsedHours >= ms.hours
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(studio.cardCornerDp.dp),
                    color = resolved.card,
                    border = if (studio.cardBorderDp > 0f) {
                        BorderStroke(studio.cardBorderDp.dp, resolved.border)
                    } else {
                        null
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (unlocked) fastingColors.fastSoftBg else MaterialTheme.colorScheme.surfaceContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(ms.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = if (unlocked) MaterialTheme.colorScheme.primary else resolved.suggestionText
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${ms.hours}h · ${stringResource(ms.titleRes)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = resolved.cardHeaderText
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (unlocked) fastingColors.fastSoftBg else MaterialTheme.colorScheme.surfaceContainer
                                ) {
                                    Text(
                                        text = stringResource(if (unlocked) R.string.milestone_unlocked else R.string.milestone_locked),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) MaterialTheme.colorScheme.primary else resolved.suggestionText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(ms.descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = resolved.suggestionText
                            )
                        }
                        IconButton(
                            onClick = { onMilestoneTap(ms.hours) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.close),
                                modifier = Modifier.size(16.dp),
                                tint = resolved.suggestionText
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Start / Target Time Info Pair
        val bentoShape = RoundedCornerShape(studio.bentoCornerDp.dp)
        val bentoBorder = if (studio.bentoBorderDp > 0f) {
            BorderStroke(studio.bentoBorderDp.dp, resolved.border)
        } else {
            null
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(bentoShape)
                    .clickable(enabled = leftCardEditable, onClick = onLeftCardClick),
                shape = bentoShape,
                color = resolved.bento,
                border = bentoBorder
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = leftCardLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = resolved.bentoText.copy(alpha = 0.65f)
                        )
                        if (leftCardEditable) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = leftCardValue,
                        style = MaterialTheme.typography.titleMedium,
                        color = resolved.bentoText
                    )
                }
            }

            Surface(
                modifier = Modifier.weight(1f),
                shape = bentoShape,
                color = resolved.bento,
                border = bentoBorder
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = rightCardLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = resolved.bentoText.copy(alpha = 0.65f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = rightCardValue,
                        style = MaterialTheme.typography.titleMedium,
                        color = resolved.bentoText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

                // Centered Primary CTA
                val ctaShape = RoundedCornerShape(studio.buttonCornerDp.dp)
                val ctaBorder = if (studio.buttonBorderDp > 0f) {
                    BorderStroke(studio.buttonBorderDp.dp, resolved.border)
                } else {
                    null
                }
                if (isFasting) {
                    Button(
                        onClick = onPrimaryAction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(AppPrimaryBarHeight),
                        shape = ctaShape,
                        border = ctaBorder,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = resolved.accent,
                            contentColor = resolved.buttonText
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.end_fast),
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Button(
                        onClick = onPrimaryAction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(AppPrimaryBarHeight),
                        shape = ctaShape,
                        border = ctaBorder,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = resolved.accent,
                            contentColor = resolved.buttonText
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.start_fasting),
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MetabolicTimelineSheet(
    elapsedSeconds: Long?,
    onDismiss: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val stages = FastingVisuals.ALL_METABOLIC_STAGES
    val elapsedHours = elapsedSeconds?.let { it / 3600.0 }
    val currentIndex = if (elapsedHours != null) {
        stages.indexOfLast { elapsedHours >= it.hours }.coerceAtLeast(0)
    } else -1
    val nextStage = if (elapsedSeconds != null) {
        stages.firstOrNull { it.hours * 3600L > elapsedSeconds }
    } else null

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.metabolic_timeline_title),
                style = MaterialTheme.typography.titleLarge,
                color = resolved.cardHeaderText
            )

            if (elapsedSeconds != null) {
                val bannerText = if (nextStage != null) {
                    val remainingToNext = (nextStage.hours * 3600L - elapsedSeconds).coerceAtLeast(0L)
                    stringResource(
                        R.string.metabolic_next_countdown,
                        stringResource(nextStage.titleRes),
                        formatHM(remainingToNext)
                    )
                } else {
                    stringResource(R.string.metabolic_all_reached)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(studio.pillCornerDp.dp),
                    color = fastingColors.fastSoftBg
                ) {
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            stages.forEachIndexed { idx, stage ->
                val isCurrent = idx == currentIndex
                val isUnlocked = elapsedHours != null && elapsedHours >= stage.hours

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(studio.cardCornerDp.dp),
                    color = if (isCurrent) fastingColors.fastSoftBg else resolved.bento,
                    border = when {
                        isCurrent -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        studio.cardBorderDp > 0f -> BorderStroke(studio.cardBorderDp.dp, resolved.border)
                        else -> null
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(stage.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = if (isUnlocked) MaterialTheme.colorScheme.primary else resolved.suggestionText
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${stage.hours}h · ${stringResource(stage.titleRes)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = resolved.cardHeaderText
                                )
                                if (elapsedHours != null) {
                                    val statusText = when {
                                        isCurrent -> stringResource(R.string.metabolic_current_badge)
                                        isUnlocked -> stringResource(R.string.milestone_unlocked)
                                        else -> stringResource(R.string.milestone_locked)
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isCurrent || isUnlocked) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                        }
                                    ) {
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCurrent || isUnlocked) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                resolved.suggestionText
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(stage.descRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = resolved.suggestionText
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompletionSummarySheet(
    summary: CompletionSummary,
    onShareClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (summary.goalReached) MaterialTheme.colorScheme.tertiaryContainer else fastingColors.fastSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(
                            if (summary.goalReached) R.drawable.ic_ft_goal_reached
                            else FastingVisuals.phaseIconRes(summary.highestPhase)
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = if (summary.goalReached) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                }

                // Single subtle frameless discovery anchor (SPEC.md §3.8)
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.share_card_title),
                        modifier = Modifier.size(19.dp),
                        tint = resolved.suggestionText
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.completion_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = resolved.cardHeaderText
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = summary.planName,
                        style = MaterialTheme.typography.labelMedium,
                        color = resolved.suggestionText
                    )
                    if (summary.goalReached) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.completion_goal_reached),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = formatHM(summary.durationSeconds),
                style = MaterialTheme.typography.displayMedium,
                color = resolved.mainText
            )

            val bentoShape = RoundedCornerShape(studio.bentoCornerDp.dp)
            val bentoBorder = if (studio.bentoBorderDp > 0f) {
                BorderStroke(studio.bentoBorderDp.dp, resolved.border)
            } else {
                null
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = bentoShape,
                    color = resolved.bento,
                    border = bentoBorder
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.completion_highest_phase),
                            style = MaterialTheme.typography.labelSmall,
                            color = resolved.bentoText.copy(alpha = 0.65f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(FastingVisuals.phaseIconRes(summary.highestPhase)),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(FastingVisuals.phaseTitleRes(summary.highestPhase)),
                                style = MaterialTheme.typography.titleSmall,
                                color = resolved.bentoText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = bentoShape,
                    color = resolved.bento,
                    border = bentoBorder
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.completion_streak),
                            style = MaterialTheme.typography.labelSmall,
                            color = resolved.bentoText.copy(alpha = 0.65f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_ft_phase_fat_burning),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.streak_days_short, summary.updatedStreak),
                                style = MaterialTheme.typography.titleSmall,
                                color = resolved.bentoText
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppPrimaryBarHeight),
                shape = RoundedCornerShape(studio.buttonCornerDp.dp),
                border = if (studio.buttonBorderDp > 0f) {
                    BorderStroke(studio.buttonBorderDp.dp, resolved.border)
                } else {
                    null
                },
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Text(
                    text = stringResource(R.string.completion_continue),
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartTimeAdjustSheet(
    initialInstant: Instant,
    onQuickOffsetSelected: (Long) -> Unit,
    onExactInstantSelected: (Instant) -> Unit,
    onDismiss: () -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    var showDateTimePicker by remember { mutableStateOf(false) }
    val buttonShape = RoundedCornerShape(studio.buttonCornerDp.dp)
    val buttonBorder = if (studio.buttonBorderDp > 0f) {
        BorderStroke(studio.buttonBorderDp.dp, resolved.border)
    } else {
        null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
            Text(
                text = stringResource(R.string.adjust_start_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = resolved.cardHeaderText
            )

            val quickOptions = listOf(
                0L to R.string.quick_now,
                30L to R.string.quick_30m_ago,
                60L to R.string.quick_1h_ago,
                120L to R.string.quick_2h_ago
            )
            quickOptions.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { (mins, labelRes) ->
                        OutlinedButton(
                            onClick = { onQuickOffsetSelected(mins) },
                            modifier = Modifier
                                .weight(1f)
                                .height(AppPrimaryBarHeight),
                            shape = buttonShape,
                            border = buttonBorder,
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { showDateTimePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppPrimaryBarHeight),
                shape = buttonShape,
                border = buttonBorder,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp)
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.pick_exact_time),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showDateTimePicker) {
        DateTimePickerFlow(
            initialInstant = initialInstant,
            onConfirm = { picked ->
                showDateTimePicker = false
                onExactInstantSelected(picked)
            },
            onDismiss = { showDateTimePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EndFastConfirmationSheet(
    progress: com.fastingtracker.domain.usecase.statistics.FastingProgress,
    onConfirmEnd: (Instant, Int?, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val fastingColors = LocalFastingColors.current
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val focusManager = LocalFocusManager.current
    var endTime by remember { mutableStateOf(Instant.now()) }
    var showEndPicker by remember { mutableStateOf(false) }
    var selectedMood by remember { mutableStateOf<Int?>(null) }
    var note by remember { mutableStateOf("") }
    val buttonShape = RoundedCornerShape(studio.buttonCornerDp.dp)
    val elapsedSeconds = Duration.between(progress.startTime, endTime).seconds.coerceAtLeast(0L)
    val isUnderOneHour = elapsedSeconds < EndFastingUseCase.MIN_SAVE_SECONDS

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(
            topStart = studio.sheetCornerDp.dp,
            topEnd = studio.sheetCornerDp.dp
        ),
        containerColor = resolved.card
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isUnderOneHour) {
                Text(
                    text = stringResource(R.string.end_fast_short_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = stringResource(R.string.end_fast_short_desc, formatHM(elapsedSeconds)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = resolved.suggestionText,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HollowPillButton(
                        text = stringResource(R.string.keep_fasting),
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(AppPrimaryBarHeight),
                        shape = buttonShape
                    )
                    AccentPillButton(
                        text = stringResource(R.string.discard_fast),
                        onClick = { onConfirmEnd(endTime, null, null) },
                        modifier = Modifier
                            .weight(1f)
                            .height(AppPrimaryBarHeight),
                        shape = buttonShape
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.end_fast_confirm_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = resolved.cardHeaderText
                )
                Text(
                    text = formatHM(elapsedSeconds),
                    style = MaterialTheme.typography.displaySmall,
                    color = resolved.mainText
                )

                // Editable End Time Row
                Surface(
                    onClick = { showEndPicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(studio.bentoCornerDp.dp),
                    color = resolved.bento,
                    border = if (studio.bentoBorderDp > 0f) {
                        BorderStroke(studio.bentoBorderDp.dp, resolved.border)
                    } else {
                        null
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.end_time_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = resolved.bentoText.copy(alpha = 0.65f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = formatSmartClock(endTime),
                                style = MaterialTheme.typography.titleSmall,
                                color = resolved.bentoText
                            )
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Optional 5 Organic Minimal Vector Mood Chips
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.mood_optional_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = resolved.suggestionText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val moodShape = RoundedCornerShape(studio.pillCornerDp.dp)
                        FastingVisuals.MOOD_OPTIONS.forEach { moodOption ->
                            val selected = selectedMood == moodOption.value
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(moodShape)
                                    .background(if (selected) fastingColors.fastSoftBg else resolved.pill)
                                    .border(
                                        width = when {
                                            selected -> 1.5.dp
                                            studio.pillBorderDp > 0f -> studio.pillBorderDp.dp
                                            else -> 0.dp
                                        },
                                        color = when {
                                            selected -> MaterialTheme.colorScheme.primary
                                            studio.pillBorderDp > 0f -> resolved.border
                                            else -> Color.Transparent
                                        },
                                        shape = moodShape
                                    )
                                    .clickable { selectedMood = if (selected) null else moodOption.value }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    painter = painterResource(moodOption.iconRes),
                                    contentDescription = stringResource(moodOption.labelRes),
                                    modifier = Modifier.size(22.dp),
                                    tint = if (selected) MaterialTheme.colorScheme.primary else resolved.suggestionText
                                )
                                Text(
                                    text = stringResource(moodOption.labelRes),
                                    fontSize = 10.sp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else resolved.suggestionText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Optional 1-line note
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text(stringResource(R.string.note_optional_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HollowCancelPill(
                        onClick = {
                            focusManager.clearFocus()
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(AppPrimaryBarHeight),
                        shape = buttonShape
                    )
                    AccentPillButton(
                        text = stringResource(R.string.save_fast),
                        onClick = {
                            focusManager.clearFocus()
                            onConfirmEnd(endTime, selectedMood, note.ifBlank { null })
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(AppPrimaryBarHeight),
                        shape = buttonShape
                    )
                }
            }
        }
    }

    if (showEndPicker) {
        DateTimePickerFlow(
            initialInstant = endTime,
            onConfirm = { picked ->
                endTime = picked
                showEndPicker = false
            },
            onDismiss = { showEndPicker = false }
        )
    }
}

private val ClockFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val SmartClockFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MM/dd HH:mm")

private fun formatHMS(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    val h = s / 3600
    val m = (s % 3600) / 60
    val r = s % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, r)
}

private fun formatHM(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    val h = s / 3600
    val m = (s % 3600) / 60
    return "${h}h ${m}m"
}

private fun formatShortClock(instant: Instant): String {
    return instant.atZone(ZoneId.systemDefault()).format(ClockFormatter)
}

@Composable
private fun formatSmartClock(instant: Instant): String {
    val zone = ZoneId.systemDefault()
    val zdt = instant.atZone(zone)
    val today = LocalDate.now(zone)
    val clock = zdt.format(ClockFormatter)
    return when (zdt.toLocalDate()) {
        today -> clock
        today.plusDays(1) -> stringResource(R.string.tomorrow_prefix, clock)
        today.minusDays(1) -> stringResource(R.string.yesterday_prefix, clock)
        else -> zdt.format(SmartClockFormatter)
    }
}

@Composable
private fun HollowCancelPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = CircleShape,
    height: androidx.compose.ui.unit.Dp = AppPrimaryBarHeight
) {
    HollowPillButton(
        text = stringResource(R.string.cancel),
        onClick = onClick,
        modifier = modifier,
        shape = shape,
        height = height
    )
}

@Composable
private fun HollowPillButton(
    text: String,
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
                text = text,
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
