@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.fastingtracker.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fastingtracker.R
import com.fastingtracker.domain.model.Plan
import com.fastingtracker.ui.theme.AppPrimaryBarHeight
import com.fastingtracker.ui.theme.LocalResolvedThemeColors
import com.fastingtracker.ui.theme.LocalThemeStudioConfig
import kotlin.math.roundToInt

private enum class PlanCategory { DAILY, EXTENDED, CUSTOM }

private fun isExtendedPlan(plan: Plan): Boolean =
    plan.eatingHours == null || plan.eatingHours == 0

private fun isDailyPlan(plan: Plan): Boolean =
    plan.eatingHours != null && plan.eatingHours > 0

private fun contrastingOnColor(color: Color): Color =
    if (color.luminance() > 0.5f) Color(0xFF111113) else Color.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastingPlansSheet(
    plans: List<Plan>,
    selectedPlanId: Long?,
    activePlanId: Long?,
    onSelectPlan: (Plan) -> Unit,
    onCreateCustomPlan: (name: String, fastingHours: Int, eatingHours: Int?) -> Unit,
    onDeletePlan: (Plan) -> Unit,
    onDismiss: () -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBuilder by remember { mutableStateOf(false) }
    val initialCategory = remember(plans, selectedPlanId) {
        val selected = plans.firstOrNull { it.id == selectedPlanId }
        when {
            selected == null -> PlanCategory.DAILY
            !selected.isDefault -> PlanCategory.CUSTOM
            isDailyPlan(selected) -> PlanCategory.DAILY
            else -> PlanCategory.EXTENDED
        }
    }
    var category by remember(plans, selectedPlanId) { mutableStateOf(initialCategory) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = studio.sheetCornerDp.dp,
            topEnd = studio.sheetCornerDp.dp
        ),
        containerColor = resolved.card
    ) {
        Crossfade(targetState = showBuilder, label = "fasting_plans_mode") { building ->
            if (building) {
                PlanBuilderContent(
                    onBack = { showBuilder = false },
                    onSave = { name, fasting, eating ->
                        onCreateCustomPlan(name, fasting, eating)
                        onDismiss()
                    }
                )
            } else {
                PlansGridContent(
                    plans = plans,
                    category = category,
                    onCategoryChange = { category = it },
                    selectedPlanId = selectedPlanId,
                    activePlanId = activePlanId,
                    onSelectPlan = onSelectPlan,
                    onDeletePlan = onDeletePlan,
                    onCreateClick = { showBuilder = true }
                )
            }
        }
    }
}

@Composable
private fun PlansGridContent(
    plans: List<Plan>,
    category: PlanCategory,
    onCategoryChange: (PlanCategory) -> Unit,
    selectedPlanId: Long?,
    activePlanId: Long?,
    onSelectPlan: (Plan) -> Unit,
    onDeletePlan: (Plan) -> Unit,
    onCreateClick: () -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val dailyPlans = plans.filter { it.isDefault && isDailyPlan(it) }.sortedBy { it.fastingHours }
    val extendedPlans = plans.filter { it.isDefault && isExtendedPlan(it) }.sortedBy { it.fastingHours }
    val customPlans = plans.filter { !it.isDefault }
    val categories = listOf(
        PlanCategory.DAILY to R.string.plan_category_daily,
        PlanCategory.EXTENDED to R.string.plan_category_extended,
        PlanCategory.CUSTOM to R.string.plan_category_custom
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            categories.forEachIndexed { index, (cat, labelRes) ->
                SegmentedButton(
                    selected = category == cat,
                    onClick = { onCategoryChange(cat) },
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

        when (category) {
            PlanCategory.DAILY -> {
                if (dailyPlans.isEmpty()) {
                    EmptyPlansCard(message = stringResource(R.string.plan_custom_empty))
                } else {
                    PlanGrid(
                        plans = dailyPlans,
                        selectedPlanId = selectedPlanId,
                        activePlanId = activePlanId,
                        onSelectPlan = onSelectPlan,
                        onDeletePlan = onDeletePlan
                    )
                }
            }
            PlanCategory.EXTENDED -> {
                if (extendedPlans.isEmpty()) {
                    EmptyPlansCard(message = stringResource(R.string.plan_custom_empty))
                } else {
                    PlanGrid(
                        plans = extendedPlans,
                        selectedPlanId = selectedPlanId,
                        activePlanId = activePlanId,
                        onSelectPlan = onSelectPlan,
                        onDeletePlan = onDeletePlan
                    )
                }
            }
            PlanCategory.CUSTOM -> {
                if (customPlans.isEmpty()) {
                    EmptyPlansCard(
                        message = stringResource(R.string.plan_custom_empty),
                        actionLabel = "+ New plan",
                        onAction = onCreateClick
                    )
                } else {
                    PlanGrid(
                        plans = customPlans,
                        selectedPlanId = selectedPlanId,
                        activePlanId = activePlanId,
                        onSelectPlan = onSelectPlan,
                        onDeletePlan = onDeletePlan,
                        onCreateClick = onCreateClick
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyPlansCard(
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = resolved.suggestionText,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Surface(
                    onClick = onAction,
                    shape = RoundedCornerShape(studio.pillCornerDp.dp),
                    color = resolved.pill,
                    border = if (studio.pillBorderDp > 0f) {
                        BorderStroke(studio.pillBorderDp.dp, resolved.border)
                    } else {
                        null
                    }
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = resolved.mainText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanGrid(
    plans: List<Plan>,
    selectedPlanId: Long?,
    activePlanId: Long?,
    onSelectPlan: (Plan) -> Unit,
    onDeletePlan: (Plan) -> Unit,
    onCreateClick: (() -> Unit)? = null
) {
    val cells: List<Plan?> = if (onCreateClick != null) {
        plans + listOf<Plan?>(null)
    } else {
        plans.map { it }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        cells.chunked(2).forEach { rowCells ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowCells.forEach { plan ->
                    if (plan == null) {
                        NewPlanTile(
                            onClick = { onCreateClick?.invoke() },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        val canDelete = !plan.isDefault && activePlanId != plan.id
                        PlanBentoCard(
                            plan = plan,
                            isSelected = plan.id == selectedPlanId,
                            onSelect = { onSelectPlan(plan) },
                            onDelete = if (canDelete) {
                                { onDeletePlan(plan) }
                            } else {
                                null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (rowCells.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun NewPlanTile(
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 26.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+ New plan",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = resolved.mainText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PlanBentoCard(
    plan: Plan,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val extended = isExtendedPlan(plan)
    val ratioText = if (extended) "${plan.fastingHours}:00" else "${plan.fastingHours}:${plan.eatingHours}"
    val subtitle = buildString {
        append(
            if (extended) {
                stringResource(R.string.plan_extended_short, plan.fastingHours)
            } else {
                stringResource(R.string.plan_daily_desc, plan.fastingHours, plan.eatingHours ?: 0)
            }
        )
        if (!plan.isDefault && plan.name.isNotBlank() && plan.name != ratioText) {
            append(" · ")
            append(plan.name)
        }
    }
    val fastingFraction = if (extended) {
        1f
    } else {
        val eating = plan.eatingHours ?: 0
        val total = plan.fastingHours + eating
        if (total <= 0) 1f else plan.fastingHours.toFloat() / total.toFloat()
    }

    Surface(
        onClick = onSelect,
        modifier = modifier,
        shape = RoundedCornerShape(studio.bentoCornerDp.dp),
        color = resolved.bento,
        border = when {
            isSelected -> BorderStroke(1.5.dp, resolved.accent)
            studio.bentoBorderDp > 0f -> BorderStroke(studio.bentoBorderDp.dp, resolved.border)
            else -> null
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(studio.bentoCornerDp.dp))
                .background(
                    if (isSelected) resolved.accent.copy(alpha = 0.08f) else Color.Transparent
                )
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = ratioText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = resolved.mainText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                ) {
                    val radius = size.height / 2f
                    drawRoundRect(
                        color = resolved.ringTrack,
                        cornerRadius = CornerRadius(radius, radius)
                    )
                    if (fastingFraction > 0f) {
                        drawRoundRect(
                            color = resolved.accent,
                            size = Size(size.width * fastingFraction.coerceIn(0f, 1f), size.height),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = resolved.suggestionText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (onDelete != null) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.delete),
                                modifier = Modifier.size(16.dp),
                                tint = resolved.suggestionText
                            )
                        }
                    }
                }
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(resolved.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = contrastingOnColor(resolved.accent)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanBuilderContent(
    onBack: () -> Unit,
    onSave: (name: String, fastingHours: Int, eatingHours: Int?) -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    var isExtended by remember { mutableStateOf(false) }
    var fastingHours by remember { mutableIntStateOf(16) }
    var planName by remember { mutableStateOf("") }

    val minHours = if (isExtended) 24 else 12
    val maxHours = if (isExtended) 72 else 23
    val eatingHours = if (isExtended) null else 24 - fastingHours
    val ratioText = if (isExtended) "$fastingHours:00" else "$fastingHours:${24 - fastingHours}"
    val subtitle = if (isExtended) {
        stringResource(R.string.plan_extended_short, fastingHours)
    } else {
        stringResource(R.string.plan_daily_desc, fastingHours, 24 - fastingHours)
    }
    val eatingFraction = if (isExtended) 0f else (24 - fastingHours).toFloat() / 24f
    val segmentedShape = RoundedCornerShape(studio.segmentedCornerDp.dp)
    val segmentedBorder = if (studio.segmentedBorderDp > 0f) {
        BorderStroke(studio.segmentedBorderDp.dp, resolved.border)
    } else {
        BorderStroke(0.dp, Color.Transparent)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.plan_back),
                    tint = resolved.mainText
                )
            }
            Text(
                text = stringResource(R.string.plan_new_custom_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = resolved.cardHeaderText
            )
        }

        // Live Hero Preview Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(studio.cardCornerDp.dp),
            color = resolved.bento,
            border = if (studio.bentoBorderDp > 0f) {
                BorderStroke(studio.bentoBorderDp.dp, resolved.border)
            } else {
                null
            }
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = ratioText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = resolved.mainText
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                ) {
                    val radius = size.height / 2f
                    drawRoundRect(
                        color = resolved.ringTrack,
                        cornerRadius = CornerRadius(radius, radius)
                    )
                    val fastingFraction = 1f - eatingFraction
                    if (fastingFraction > 0f) {
                        drawRoundRect(
                            color = resolved.accent,
                            size = Size(size.width * fastingFraction.coerceIn(0f, 1f), size.height),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = resolved.suggestionText
                )
            }
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val types = listOf(
                false to R.string.plan_category_daily,
                true to R.string.plan_category_extended
            )
            types.forEachIndexed { index, (extended, labelRes) ->
                SegmentedButton(
                    selected = isExtended == extended,
                    onClick = {
                        if (isExtended != extended) {
                            isExtended = extended
                            fastingHours = if (extended) {
                                fastingHours.coerceIn(24, 72)
                            } else {
                                fastingHours.coerceIn(12, 23)
                            }
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = types.size,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.plan_builder_fasting_hours),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = resolved.mainText
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StepButton(
                            icon = Icons.Rounded.Remove,
                            description = stringResource(R.string.action_decrease),
                            onClick = {
                                fastingHours = (fastingHours - 1).coerceIn(minHours, maxHours)
                            }
                        )
                        Text(
                            text = "${fastingHours}h",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = resolved.mainText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(min = 40.dp)
                        )
                        StepButton(
                            icon = Icons.Rounded.Add,
                            description = stringResource(R.string.action_increase),
                            onClick = {
                                fastingHours = (fastingHours + 1).coerceIn(minHours, maxHours)
                            }
                        )
                    }
                }
                Slider(
                    value = fastingHours.toFloat(),
                    onValueChange = { newValue ->
                        fastingHours = newValue.roundToInt().coerceIn(minHours, maxHours)
                    },
                    valueRange = minHours.toFloat()..maxHours.toFloat(),
                    steps = (maxHours - minHours - 1).coerceAtLeast(0)
                )
                if (!isExtended) {
                    Text(
                        text = stringResource(R.string.plan_builder_eating_auto, 24 - fastingHours),
                        style = MaterialTheme.typography.labelSmall,
                        color = resolved.suggestionText
                    )
                }
            }
        }

        OutlinedTextField(
            value = planName,
            onValueChange = { if (it.length <= 50) planName = it },
            label = { Text(stringResource(R.string.plan_name_label)) },
            placeholder = { Text(ratioText) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                onSave(planName.trim().ifBlank { ratioText }, fastingHours, eatingHours)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(AppPrimaryBarHeight),
            shape = RoundedCornerShape(studio.buttonCornerDp.dp),
            border = if (studio.buttonBorderDp > 0f) {
                BorderStroke(studio.buttonBorderDp.dp, resolved.border)
            } else {
                null
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = resolved.accent,
                contentColor = contrastingOnColor(resolved.accent)
            )
        ) {
            Text(
                text = stringResource(R.string.plan_builder_save),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun StepButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = resolved.pill,
        border = if (studio.pillBorderDp > 0f) {
            BorderStroke(studio.pillBorderDp.dp, resolved.border)
        } else {
            null
        }
    ) {
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                modifier = Modifier.size(16.dp),
                tint = resolved.mainText
            )
        }
    }
}
