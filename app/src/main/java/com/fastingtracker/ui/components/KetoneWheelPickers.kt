package com.fastingtracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fastingtracker.R
import com.fastingtracker.ui.theme.AppPrimaryBarHeight
import com.fastingtracker.ui.theme.LocalResolvedThemeColors
import com.fastingtracker.ui.theme.LocalThemeStudioConfig
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale
import kotlin.math.abs

private val WheelItemHeight = 48.dp
private val MonthShortNames = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)
private val WheelYears = (2020..2035).toList()

@Composable
fun KetoneWheelColumn(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    circular: Boolean = true,
    itemHeight: Dp = WheelItemHeight
) {
    if (items.isEmpty()) {
        Box(modifier = modifier.height(itemHeight * 3))
        return
    }
    val resolved = LocalResolvedThemeColors.current
    val haptic = LocalHapticFeedback.current
    val currentOnSelected by rememberUpdatedState(onSelectedIndexChanged)
    val count = items.size
    val virtualCount = if (circular) count * 400 else count
    val baseVirtualIndex = if (circular) {
        ((virtualCount / 2) / count) * count
    } else {
        0
    }
    val initialVirtualIndex = (baseVirtualIndex + selectedIndex.coerceIn(0, count - 1))
        .coerceIn(0, virtualCount - 1)
    val listState = remember(items.size, circular) {
        LazyListState(firstVisibleItemIndex = initialVirtualIndex)
    }
    val snapFlingBehavior = rememberSnapFlingBehavior(listState)
    val centeredVirtualIndex by remember(listState) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visible = layoutInfo.visibleItemsInfo
            if (visible.isEmpty()) {
                -1
            } else {
                val viewportCenter =
                    (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                visible.minByOrNull { info ->
                    abs((info.offset + info.size / 2f) - viewportCenter)
                }?.index ?: -1
            }
        }
    }

    LaunchedEffect(centeredVirtualIndex) {
        val centered = centeredVirtualIndex
        if (centered >= 0) {
            val logical = if (circular) {
                ((centered % count) + count) % count
            } else {
                centered
            }
            if (logical != selectedIndex) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                currentOnSelected(logical)
            }
        }
    }

    Box(modifier = modifier.height(itemHeight * 3)) {
        LazyColumn(
            state = listState,
            flingBehavior = snapFlingBehavior,
            contentPadding = PaddingValues(vertical = itemHeight),
            modifier = Modifier.fillMaxSize()
        ) {
            items(count = virtualCount) { virtualIndex ->
                val logicalIndex = if (circular) {
                    ((virtualIndex % count) + count) % count
                } else {
                    virtualIndex
                }
                val isCentered = virtualIndex == centeredVirtualIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = items[logicalIndex],
                        fontSize = if (isCentered) 24.sp else 20.sp,
                        fontWeight = if (isCentered) FontWeight.Medium else FontWeight.Normal,
                        color = if (isCentered) {
                            resolved.mainText
                        } else {
                            resolved.suggestionText.copy(alpha = 0.55f)
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = itemHeight)
                .fillMaxWidth()
                .height(0.75.dp)
                .background(resolved.border)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = itemHeight)
                .fillMaxWidth()
                .height(0.75.dp)
                .background(resolved.border)
        )
    }
}

@Composable
fun KetoneTimeWheelPicker(
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val hours = remember { (0..23).map { it.toString().padStart(2, '0') } }
    val minutes = remember { (0..59).map { it.toString().padStart(2, '0') } }
    Surface(
        modifier = modifier.fillMaxWidth(),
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
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KetoneWheelColumn(
                items = hours,
                selectedIndex = hour.coerceIn(0, 23),
                onSelectedIndexChanged = onHourChange,
                modifier = Modifier.weight(1f)
            )
            KetoneWheelColumn(
                items = minutes,
                selectedIndex = minute.coerceIn(0, 59),
                onSelectedIndexChanged = onMinuteChange,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun KetoneDateWheelPicker(
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val clampedYear = date.year.coerceIn(WheelYears.first(), WheelYears.last())
    val daysInMonth = YearMonth.of(clampedYear, date.monthValue).lengthOfMonth()
    val dayItems = remember(daysInMonth) {
        (1..daysInMonth).map { it.toString().padStart(2, '0') }
    }
    val yearItems = remember { WheelYears.map { it.toString() } }
    Surface(
        modifier = modifier.fillMaxWidth(),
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
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KetoneWheelColumn(
                items = dayItems,
                selectedIndex = (date.dayOfMonth - 1).coerceIn(0, daysInMonth - 1),
                onSelectedIndexChanged = { index ->
                    val day = (index + 1).coerceIn(1, YearMonth.of(clampedYear, date.monthValue).lengthOfMonth())
                    onDateChange(LocalDate.of(clampedYear, date.monthValue, day))
                },
                modifier = Modifier.weight(1f)
            )
            KetoneWheelColumn(
                items = MonthShortNames,
                selectedIndex = (date.monthValue - 1).coerceIn(0, 11),
                onSelectedIndexChanged = { index ->
                    val month = (index + 1).coerceIn(1, 12)
                    val maxDay = YearMonth.of(clampedYear, month).lengthOfMonth()
                    val day = date.dayOfMonth.coerceAtMost(maxDay)
                    onDateChange(LocalDate.of(clampedYear, month, day))
                },
                modifier = Modifier.weight(1f)
            )
            KetoneWheelColumn(
                items = yearItems,
                selectedIndex = (clampedYear - WheelYears.first()).coerceIn(0, WheelYears.last() - WheelYears.first()),
                onSelectedIndexChanged = { index ->
                    val year = WheelYears[index.coerceIn(WheelYears.indices)]
                    val maxDay = YearMonth.of(year, date.monthValue).lengthOfMonth()
                    val day = date.dayOfMonth.coerceAtMost(maxDay)
                    onDateChange(LocalDate.of(year, date.monthValue, day))
                },
                modifier = Modifier.weight(1f),
                circular = false
            )
        }
    }
}

@Composable
fun KetoneDateTimePickerDialog(
    initialInstant: Instant,
    onConfirm: (Instant) -> Unit,
    onDismiss: () -> Unit
) {
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val zone = ZoneId.systemDefault()
    val initialDateTime = remember(initialInstant) {
        initialInstant.atZone(zone).toLocalDateTime()
    }
    var selectedDate by remember(initialInstant) {
        val raw = initialInstant.atZone(zone).toLocalDate()
        val clampedYear = raw.year.coerceIn(WheelYears.first(), WheelYears.last())
        val maxDay = YearMonth.of(clampedYear, raw.monthValue).lengthOfMonth()
        mutableStateOf(
            if (raw.year == clampedYear) raw
            else LocalDate.of(clampedYear, raw.monthValue, raw.dayOfMonth.coerceAtMost(maxDay))
        )
    }
    var selectedTime by remember(initialInstant) { mutableStateOf(initialDateTime.toLocalTime()) }
    var selectedTab by remember(initialInstant) { mutableIntStateOf(1) }
    val preview = remember(selectedDate, selectedTime) {
        val month = MonthShortNames[selectedDate.monthValue - 1]
        String.format(
            Locale.US,
            "%02d %s %04d · %02d:%02d",
            selectedDate.dayOfMonth,
            month,
            selectedDate.year,
            selectedTime.hour,
            selectedTime.minute
        )
    }
    val buttonShape = RoundedCornerShape(studio.buttonCornerDp.dp)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(studio.sheetCornerDp.dp),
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
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = resolved.mainText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    KetoneSegmentedBar(
                        options = listOf("Date", "Time"),
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (selectedTab == 0) {
                        KetoneDateWheelPicker(
                            date = selectedDate,
                            onDateChange = { selectedDate = it }
                        )
                    } else {
                        KetoneTimeWheelPicker(
                            hour = selectedTime.hour,
                            minute = selectedTime.minute,
                            onHourChange = { hour ->
                                selectedTime = selectedTime.withHour(hour)
                            },
                            onMinuteChange = { minute ->
                                selectedTime = selectedTime.withMinute(minute)
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(AppPrimaryBarHeight),
                            shape = buttonShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, resolved.border)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.cancel),
                                    color = resolved.mainText,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                val instant = LocalDateTime.of(selectedDate, selectedTime)
                                    .atZone(ZoneId.systemDefault())
                                    .toInstant()
                                onConfirm(instant)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(AppPrimaryBarHeight),
                            shape = buttonShape,
                            color = resolved.bigButton,
                            border = if (studio.buttonBorderDp > 0f) {
                                BorderStroke(studio.buttonBorderDp.dp, resolved.border)
                            } else {
                                null
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.save),
                                    color = resolved.buttonText,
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
    }
}
