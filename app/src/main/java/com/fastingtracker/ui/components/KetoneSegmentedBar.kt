package com.fastingtracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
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
    val activeContainer = MaterialTheme.colorScheme.primaryContainer
    val activeContent = MaterialTheme.colorScheme.onPrimaryContainer
    val inactiveContent = resolved.mainText
    val dividerColor = resolved.border
    val settleSpring = remember { spring<Float>(dampingRatio = 0.82f, stiffness = 520f) }

    var isScrubbing by remember { mutableStateOf(false) }
    var snapFromDrag by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .height(40.dp)
            .clip(outerShape)
            .background(resolved.card)
            .then(
                if (studio.segmentedBorderDp > 0f) {
                    Modifier.border(
                        BorderStroke(studio.segmentedBorderDp.dp, resolved.border),
                        outerShape
                    )
                } else {
                    Modifier
                }
            )
    ) {
        val segmentWidth = maxWidth / count.toFloat()
        val segmentWidthPx = with(density) { segmentWidth.toPx() }
        val thumbX = remember(count, segmentWidthPx) {
            Animatable(
                initialValue = selectedIndex.coerceIn(0, count - 1) * segmentWidthPx,
                visibilityThreshold = 0.5f
            )
        }

        LaunchedEffect(selectedIndex, segmentWidthPx, isScrubbing) {
            if (!isScrubbing) {
                if (snapFromDrag) {
                    thumbX.snapTo(dragX)
                    snapFromDrag = false
                }
                thumbX.animateTo(
                    targetValue = selectedIndex.coerceIn(0, count - 1) * segmentWidthPx,
                    animationSpec = settleSpring
                )
            }
        }

        // Vertical hairline dividers; hidden around the active segment.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val segWidthPx = size.width / count.toFloat()
                    for (i in 1 until count) {
                        val touchesActive = selectedIndex == i - 1 || selectedIndex == i
                        if (!touchesActive) {
                            val x = segWidthPx * i
                            drawLine(
                                color = dividerColor,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                    }
                }
        ) {
            // Flush full-height highlight, positioned purely in graphicsLayer to avoid
            // recomposing during live scrubbing.
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationX = if (isScrubbing) dragX else thumbX.value
                    }
                    .background(activeContainer)
            )
        }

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
                        color = if (selected) activeContent else inactiveContent,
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
                .fillMaxSize()
                .pointerInput(count) {
                    if (count <= 0) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startX = down.position.x
                        val startY = down.position.y
                        val segPx = size.width.toFloat() / count.toFloat()
                        if (segPx <= 0f) return@awaitEachGesture
                        val maxX = (segPx * (count - 1)).coerceAtLeast(0f)
                        var dragging = false
                        var lastHovered = currentSelectedIndex.coerceIn(0, count - 1)
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (!dragging) {
                                        val tapped = (startX / segPx).toInt().coerceIn(0, count - 1)
                                        currentOnSelect(tapped)
                                    } else {
                                        change.consume()
                                    }
                                    break
                                }

                                if (!dragging) {
                                    val dx = change.position.x - startX
                                    val dy = change.position.y - startY
                                    if (abs(dx) < viewConfiguration.touchSlop &&
                                        abs(dy) < viewConfiguration.touchSlop
                                    ) {
                                        continue
                                    }
                                    if (abs(dy) > abs(dx)) {
                                        // Vertical intent: yield immediately without consuming so
                                        // enclosing vertical scroll containers stay responsive.
                                        return@awaitEachGesture
                                    }
                                    dragging = true
                                    isScrubbing = true
                                }

                                if (dragging) {
                                    change.consume()
                                    val thumbLeft = (change.position.x - segPx / 2f)
                                        .coerceIn(0f, maxX)
                                    dragX = thumbLeft
                                    val hovered = (change.position.x / segPx)
                                        .toInt()
                                        .coerceIn(0, count - 1)
                                    if (hovered != lastHovered) {
                                        lastHovered = hovered
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        currentOnSelect(hovered)
                                    }
                                }
                            }
                        } finally {
                            if (dragging) {
                                snapFromDrag = true
                                isScrubbing = false
                            }
                        }
                    }
                }
        )
    }
}
