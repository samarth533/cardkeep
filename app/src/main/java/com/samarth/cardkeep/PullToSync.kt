package com.samarth.cardkeep

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Long pull-to-refresh that moves the whole screen down with the finger and shows
 * "Pull down to refresh" / "Release to refresh" in the gap. Sync status itself is shown in the header.
 */
@Composable
fun PullToSync(
    modifier: Modifier,
    enabled: Boolean,
    onRefresh: () -> Unit,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val haptics = rememberHaptics()
    val threshold = with(density) { 115.dp.toPx() }
    val maxPull = threshold * 1.5f
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    var drag by remember { mutableStateOf(0f) }
    val currentEnabled by rememberUpdatedState(enabled)
    val currentRefresh by rememberUpdatedState(onRefresh)

    val connection = remember {
        object : NestedScrollConnection {
            var lastStep = 0

            fun setDrag(v: Float) {
                val wasPast = drag >= threshold
                drag = v.coerceIn(0f, maxPull)
                val past = drag >= threshold
                // Ticks every 1/8th of the way, getting stronger as the pull grows.
                val step = (drag / (threshold / 8f)).toInt().coerceAtMost(8)
                when {
                    !wasPast && past -> haptics.pullArmed()
                    wasPast && !past -> haptics.pullDisarmed()
                    !past && step > lastStep && step > 0 -> haptics.pullTick(drag / threshold)
                }
                lastStep = step
                scope.launch { offset.snapTo(drag) }
            }

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Pushing back up while pulled: shrink the pull before the list scrolls.
                if (source == NestedScrollSource.Drag && available.y < 0 && drag > 0f) {
                    val used = maxOf(available.y, -drag)
                    setDrag(drag + used)
                    return Offset(0f, used)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (!currentEnabled) return Offset.Zero
                if (source == NestedScrollSource.Drag && available.y > 0) {
                    setDrag(drag + available.y * 0.5f) // resistance: the screen moves half as far as the finger
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (drag <= 0f) return Velocity.Zero
                val trigger = drag >= threshold
                drag = 0f
                lastStep = 0
                if (trigger) currentRefresh()
                offset.animateTo(0f, spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow))
                return available
            }
        }
    }

    Box(modifier.nestedScroll(connection).clipToBounds()) {
        PullHint(offset, threshold)
        // Offset is read during layout only, so the list itself never recomposes while pulling.
        Box(Modifier.fillMaxSize().offset { IntOffset(0, offset.value.roundToInt()) }) { content() }
    }
}

@Composable
private fun PullHint(offset: Animatable<Float, *>, threshold: Float) {
    val off = offset.value
    if (off <= 1f) return
    val pal = LocalPalette.current
    val density = LocalDensity.current
    val past = off >= threshold
    val progress = (off / threshold).coerceIn(0f, 1f)
    val color by animateColorAsState(if (past) pal.accent else pal.textDim, label = "pullColor")
    // Arrow flips up with a springy overshoot, and the badge "pops" when the release point is reached.
    val angle by animateFloatAsState(
        if (past) 180f else 0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium), label = "arrow",
    )
    val pop by animateFloatAsState(
        if (past) 1.12f else 1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium), label = "pop",
    )
    val ring = pal.text.copy(alpha = 0.10f)
    Box(
        Modifier.fillMaxWidth().height(with(density) { off.toDp() }).padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.alpha(progress.coerceAtLeast(0.3f))) {
            // Progress ring that fills as you pull, arrow inside.
            Box(
                Modifier.size(34.dp).scale(pop * (0.7f + 0.3f * progress))
                    .clip(CircleShape)
                    .background(if (past) pal.accent.copy(alpha = 0.14f) else pal.surface1)
                    .drawBehind {
                        val stroke = 2.5.dp.toPx()
                        val inset = stroke / 2
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        drawArc(ring, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                        drawArc(
                            color, -90f, 360f * progress, false, Offset(inset, inset), arcSize,
                            style = Stroke(stroke, cap = StrokeCap.Round),
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.sym_arrow_downward), null, tint = color,
                    modifier = Modifier.size(18.dp).rotate(angle),
                )
            }
            Spacer(Modifier.width(12.dp))
            AnimatedContent(
                targetState = past,
                transitionSpec = {
                    (fadeIn(tween(160)) + slideInVertically(tween(200)) { if (targetState) it / 2 else -it / 2 }) togetherWith
                        (fadeOut(tween(120)) + slideOutVertically(tween(160)) { if (targetState) -it / 2 else it / 2 })
                },
                label = "pullText",
            ) { armed ->
                Text(
                    if (armed) "Release to refresh" else "Pull down to refresh",
                    color = color, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
