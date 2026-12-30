package com.fastingtracker.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fastingtracker.ui.theme.LocalResolvedThemeColors
import com.fastingtracker.ui.theme.LocalThemeStudioConfig
import kotlin.math.abs

@Composable
fun KetoneSegmentedBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return
    val studio = LocalThemeStudioConfig.current
    val resolved = LocalResolvedThemeColors.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val count = options.size

    val outerShape = RoundedCornerShape(studio.segmentedCornerDp.dp)
    val thumbShape = RoundedCornerShape((studio.segmentedCornerDp - 2f).coerceAtLeast(0f).dp)

    var isDragging by remember { mutableStateOf(false) }
    var dragThumbX by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .height(42.dp)
            .clip(outerShape)
            .background(resolved.pill)
            .border(
                width = if (studio.segmentedBorderDp > 0f) studio.segmentedBorderDp.dp else 0.dp,
                color = if (studio.segmentedBorderDp > 0f) resolved.border else androidx.compose.ui.graphics.Color.Transparent,
                shape = outerShape
            )
    ) {
        val innerWidth = (maxWidth - 6.dp).coerceAtLeast(0.dp)
        val segmentWidth = innerWidth / count.toFloat()
        val innerWidthPx = with(density) { innerWidth.toPx() }
        val segmentWidthPx = with(density) { segmentWidth.toPx() }

        val animatedThumbX by animateDpAsState(
            targetValue = segmentWidth * selectedIndex.coerceIn(0, count - 1).toFloat(),
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
            label = "segmentedThumb"
        )
        val thumbX = if (isDragging) {
            with(density) { dragThumbX.toDp() }
        } else {
            animatedThumbX
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbX)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .clip(thumbShape)
                    .background(resolved.accent)
            )
            Row(modifier = Modifier.fillMaxSize()) {
                options.forEachIndexed { index, label ->
                    val selected = index == selectedIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) resolved.buttonText else resolved.mainText,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(count, innerWidthPx) {
                        if (count <= 0 || innerWidthPx <= 0f) return@pointerInput
                        val segPx = innerWidthPx / count
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val downX = down.position.x
                            var dragging = false
                            var lastHovered = currentSelectedIndex.coerceIn(0, count - 1)
                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        if (!dragging) {
                                            val tapped = (downX / segPx).toInt().coerceIn(0, count - 1)
                                            currentOnSelect(tapped)
                                        }
                                        change.consume()
                                        break
                                    }
                                    val dx = abs(change.position.x - downX)
                                    if (!dragging && dx > viewConfiguration.touchSlop) {
                                        dragging = true
                                        isDragging = true
                                        dragThumbX = (change.position.x - segPx / 2f)
                                            .coerceIn(0f, innerWidthPx - segPx)
                                    }
                                    if (dragging) {
                                        val thumbXpx = (change.position.x - segPx / 2f)
                                            .coerceIn(0f, innerWidthPx - segPx)
                                        dragThumbX = thumbXpx
                                        val hovered = ((thumbXpx + segPx / 2f) / segPx)
                                            .toInt().coerceIn(0, count - 1)
                                        if (hovered != lastHovered) {
                                            lastHovered = hovered
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            currentOnSelect(hovered)
                                        }
                                        change.consume()
                                    }
                                }
                            } finally {
                                if (dragging) isDragging = false
                            }
                        }
                    }
            )
        }
    }
}
