package sleepless_index.haze.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Fast scroller for long libraries: a round handle on the right edge you can grab and drag,
 * with a pill that names the month you are over. It fades out when you stop scrolling.
 *
 * [firstVisible] reports the first visible item's index so the handle follows normal scrolling;
 * [onJump] scrolls to an item while dragging; [labelFor] names the month for an index.
 */
@Composable
fun FastScroller(
    itemCount: Int,
    firstVisible: () -> Int,
    scrolling: () -> Boolean,
    labelFor: (Int) -> String,
    onJump: suspend (Int) -> Unit,
    modifier: Modifier = Modifier,
    topPad: Dp = 8.dp,
    bottomPad: Dp = 0.dp,
) {
    if (itemCount < 2) return
    val cs = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val wedge = RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp)
    val density = LocalDensity.current
    val count by rememberUpdatedState(itemCount)
    val jump by rememberUpdatedState(onJump)
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var awake by remember { mutableStateOf(false) }
    val isScrolling = scrolling()

    // Show while scrolling or dragging, fade out a moment after.
    LaunchedEffect(isScrolling, dragging) {
        if (isScrolling || dragging) awake = true else {
            delay(1400)
            awake = false
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val handleW = 38.dp
        val handle = 56.dp
        val trackPx = with(density) { (maxHeight - topPad - bottomPad - handle).toPx() }.coerceAtLeast(1f)
        val liveFraction = (firstVisible().toFloat() / (count - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
        val fraction = if (dragging) dragFraction else liveFraction
        val yPx = (fraction * trackPx).roundToInt()
        val index = (fraction * (count - 1)).roundToInt().coerceIn(0, count - 1)
        val label = labelFor(index)

        // While dragging, scroll to where the handle is: at most one jump per frame, so fast drags
        // never queue up work for positions the finger has already left.
        LaunchedEffect(dragging) {
            if (!dragging) return@LaunchedEffect
            var last = -1
            while (true) {
                androidx.compose.runtime.withFrameNanos { }
                val i = (dragFraction * (count - 1)).roundToInt().coerceIn(0, count - 1)
                if (i != last) {
                    last = i
                    jump(i)
                }
            }
        }
        LaunchedEffect(label, dragging) {
            if (dragging) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }

        AnimatedVisibility(
            visible = awake,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(300)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = topPad)
                .offset { IntOffset(0, yPx) },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedVisibility(visible = dragging, enter = fadeIn(tween(90)), exit = fadeOut(tween(160))) {
                    Text(
                        label,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onBackground,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(cs.surfaceVariant)
                            .border(1.dp, cs.outline, RoundedCornerShape(24.dp))
                            .padding(horizontal = 18.dp, vertical = 11.dp),
                    )
                }
                // A wedge stuck to the screen edge: rounded on the inside, flat against the side.
                Box(
                    Modifier
                        .width(handleW)
                        .height(handle)
                        .clip(wedge)
                        .background(cs.surfaceVariant)
                        .border(1.dp, cs.outline, wedge)
                        .pointerInput(trackPx) {
                            detectDragGestures(
                                onDragStart = {
                                    dragFraction = (firstVisible().toFloat() / (count - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
                                    dragging = true
                                },
                                onDragEnd = { dragging = false },
                                onDragCancel = { dragging = false },
                            ) { change, drag ->
                                change.consume()
                                dragFraction = (dragFraction + drag.y / trackPx).coerceIn(0f, 1f)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    val arrow = cs.onBackground
                    Canvas(Modifier.size(16.dp)) {
                        val w = size.width
                        val h = size.height
                        val up = Path().apply {
                            moveTo(w * 0.5f, h * 0.06f); lineTo(w * 0.92f, h * 0.44f); lineTo(w * 0.08f, h * 0.44f); close()
                        }
                        val down = Path().apply {
                            moveTo(w * 0.5f, h * 0.94f); lineTo(w * 0.92f, h * 0.56f); lineTo(w * 0.08f, h * 0.56f); close()
                        }
                        drawPath(up, arrow)
                        drawPath(down, arrow)
                    }
                }
            }
        }
    }
}
