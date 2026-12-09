/*
 * Copyright (C) 2026 SFG545
 * Copyright (C) 2026 SooFye contributors
 *
 * This file is part of Orchard.
 *
 * Orchard is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free
 * Software Foundation, either version 3 of the License, or (at your option) any
 * later version.
 *
 * Orchard is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR
 * A PARTICULAR PURPOSE. See the GNU Affero General Public License for more
 * details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with Orchard. If not, see <https://www.gnu.org/licenses/>.
 */

package dev.sfg.orchard.mobile.ui.glass

import android.animation.ValueAnimator
import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import dev.sfg.orchard.mobile.ui.components.LocalArtworkMotionEnabled
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * Clear glass bubbles over the backdrop, after the desktop app's liquid-glass wallpaper. They are
 * drawn into the wash, so every pane blurs and bends them. A finger pushes them aside, a tap swells
 * the nearest one, and springs carry them home with a wobble.
 *
 * Positions and springs live in plain arrays: nothing is allocated per frame, and the physics runs
 * in unit tests without Compose.
 */
internal class BubbleField(private val homes: FloatArray = HOMES) {
    val count = homes.size / 3

    /** Where each bubble is drawn: home, drift and push together, in pixels. */
    val x = FloatArray(count)
    val y = FloatArray(count)
    val radius = FloatArray(count)

    /** Stretch along [angle] (radians) as a share of the radius, and the swell from a tap. */
    val stretch = FloatArray(count)
    val angle = FloatArray(count)
    val pulse = FloatArray(count)

    /** Whether a push or a swell is still settling. */
    var moving = false
        private set

    /** Set by every touch that reaches a bubble; the frame loop clears it when it keeps the drift awake. */
    var touched = false

    /** Signalled by every touch that reaches a bubble, to wake a frame loop that went to sleep. */
    val wake = Channel<Unit>(Channel.CONFLATED)

    private var width = 0f
    private var height = 0f
    private var density = 1f
    private var clock = 0f
    private val homeX = FloatArray(count)
    private val homeY = FloatArray(count)
    private val dx = FloatArray(count)
    private val dy = FloatArray(count)
    private val vx = FloatArray(count)
    private val vy = FloatArray(count)
    private val stretchV = FloatArray(count)
    private val pulseV = FloatArray(count)

    // Each bubble wanders on its own slow loop, so the field never moves in step.
    private val wanderX = FloatArray(count) { 2f * PI.toFloat() / (23f + (it * 7) % 13) }
    private val wanderY = FloatArray(count) { 2f * PI.toFloat() / (29f + (it * 5) % 11) }
    private val wanderPhase = FloatArray(count) { it * 1.9f }
    private val wanderDp = FloatArray(count) { 6f + (it * 3) % 7 }

    /** Lays the field out on a [width] by [height] pixel screen. */
    fun layout(width: Float, height: Float, density: Float) {
        if (width == this.width && height == this.height && density == this.density) return
        this.width = width
        this.height = height
        this.density = density
        for (i in 0 until count) {
            homeX[i] = homes[i * 3] * width
            homeY[i] = homes[i * 3 + 1] * height
            radius[i] = homes[i * 3 + 2] * density
        }
        place()
    }

    /** A finger at [px], [py] that moved by [moveX], [moveY] since its last event; zero for a press. */
    fun push(px: Float, py: Float, moveX: Float, moveY: Float) {
        if (width <= 0f) return
        var hit = false
        val travel = hypot(moveX, moveY)
        val maxSpeed = MAX_SPEED_DP * density
        for (i in 0 until count) {
            val ox = x[i] - px
            val oy = y[i] - py
            val reach = radius[i] + REACH_DP * density
            val distance = hypot(ox, oy)
            if (distance >= reach) continue
            val strength = 1f - distance / reach
            // Straight up when the finger lands dead centre.
            val nx = if (distance > 0.5f) ox / distance else 0f
            val ny = if (distance > 0.5f) oy / distance else -1f
            if (travel == 0f) {
                // A press pokes the bubble away.
                vx[i] += nx * POKE_DP * density * strength
                vy[i] += ny * POKE_DP * density * strength
            } else {
                // A drag shoves it aside, and a little along with the finger.
                vx[i] += (nx * travel + moveX * ALONG_SHARE) * DRAG_GAIN * strength
                vy[i] += (ny * travel + moveY * ALONG_SHARE) * DRAG_GAIN * strength
            }
            val speed = hypot(vx[i], vy[i])
            if (speed > maxSpeed) {
                vx[i] *= maxSpeed / speed
                vy[i] *= maxSpeed / speed
            }
            moving = true
            hit = true
        }
        // A touch that reaches no bubble leaves a sleeping field asleep.
        if (!hit) return
        touched = true
        wake.trySend(Unit)
    }

    /** A tap at [px], [py] swells the nearest bubble within a finger's reach. */
    fun tap(px: Float, py: Float) {
        if (width <= 0f) return
        var nearest = -1
        var gap = REACH_DP * density
        for (i in 0 until count) {
            val edge = hypot(x[i] - px, y[i] - py) - radius[i]
            if (edge < gap) {
                gap = edge
                nearest = i
            }
        }
        if (nearest < 0) return
        pulseV[nearest] += PULSE_KICK
        moving = true
        touched = true
        wake.trySend(Unit)
    }

    /**
     * Advances the springs by [dt] seconds, and the slow wander too when [drift]. Returns whether
     * anything is still settling.
     */
    fun step(dt: Float, drift: Boolean = false): Boolean {
        if (drift) clock += dt.coerceIn(0f, MAX_DRIFT_STEP)
        val h = dt.coerceIn(0f, MAX_STEP)
        val reach = MAX_OFFSET_DP * density
        var active = false
        for (i in 0 until count) {
            vx[i] += (-SPRING * dx[i] - DAMPING * vx[i]) * h
            vy[i] += (-SPRING * dy[i] - DAMPING * vy[i]) * h
            dx[i] = (dx[i] + vx[i] * h).coerceIn(-reach, reach)
            dy[i] = (dy[i] + vy[i] * h).coerceIn(-reach, reach)
            // Fast bubbles stretch along their path; the spring overshoots into a wobble as they stop.
            val speed = hypot(vx[i], vy[i])
            if (speed > 1f) angle[i] = atan2(vy[i], vx[i])
            val target = min(speed / density * STRETCH_PER_DP, MAX_STRETCH)
            stretchV[i] += (WOBBLE_SPRING * (target - stretch[i]) - WOBBLE_DAMPING * stretchV[i]) * h
            stretch[i] = (stretch[i] + stretchV[i] * h).coerceIn(-MAX_STRETCH, MAX_STRETCH)
            pulseV[i] += (-PULSE_SPRING * pulse[i] - PULSE_DAMPING * pulseV[i]) * h
            pulse[i] = (pulse[i] + pulseV[i] * h).coerceIn(-MAX_PULSE, MAX_PULSE)
            if (settled(i)) rest(i) else active = true
        }
        moving = active
        place()
        return active
    }

    private fun settled(i: Int): Boolean =
        abs(dx[i]) < REST_PX && abs(dy[i]) < REST_PX && abs(vx[i]) < REST_SPEED && abs(vy[i]) < REST_SPEED &&
            abs(stretch[i]) < REST_SHAPE && abs(stretchV[i]) < REST_SHAPE_SPEED &&
            abs(pulse[i]) < REST_SHAPE && abs(pulseV[i]) < REST_SHAPE_SPEED

    private fun rest(i: Int) {
        dx[i] = 0f
        dy[i] = 0f
        vx[i] = 0f
        vy[i] = 0f
        stretch[i] = 0f
        stretchV[i] = 0f
        pulse[i] = 0f
        pulseV[i] = 0f
    }

    private fun place() {
        for (i in 0 until count) {
            val swing = wanderDp[i] * density
            x[i] = homeX[i] + swing * sin(clock * wanderX[i] + wanderPhase[i]) + dx[i]
            y[i] = homeY[i] + swing * sin(clock * wanderY[i] + wanderPhase[i] * 1.3f) + dy[i]
        }
    }

    companion object {
        /** x and y as shares of the screen, then the radius in dp. The top stays clear for headers. */
        val HOMES = floatArrayOf(
            0.76f, 0.34f, 46f,
            0.20f, 0.50f, 24f,
            0.88f, 0.19f, 13f,
            0.58f, 0.24f, 11f,
            0.44f, 0.64f, 9f,
            0.16f, 0.81f, 30f,
            0.84f, 0.88f, 20f,
            0.32f, 0.27f, 16f,
            0.66f, 0.53f, 7f,
            0.90f, 0.62f, 15f,
            0.08f, 0.33f, 10f,
            0.52f, 0.93f, 12f,
        )

        // Spring home: about one swing a second and a small overshoot.
        private const val SPRING = 30f
        private const val DAMPING = 6f
        // Shape springs ring faster and looser than the position, which is what reads as a wobble.
        private const val WOBBLE_SPRING = 260f
        private const val WOBBLE_DAMPING = 6f
        private const val PULSE_SPRING = 300f
        private const val PULSE_DAMPING = 7f
        private const val PULSE_KICK = 2.8f
        private const val STRETCH_PER_DP = 0.0003f
        private const val MAX_STRETCH = 0.18f
        private const val MAX_PULSE = 0.3f
        // How far past its rim a finger still reaches a bubble, and how hard it shoves.
        private const val REACH_DP = 72f
        private const val POKE_DP = 300f
        private const val DRAG_GAIN = 10f
        private const val ALONG_SHARE = 0.35f
        private const val MAX_SPEED_DP = 600f
        private const val MAX_OFFSET_DP = 110f
        private const val MAX_STEP = 1f / 30f
        private const val MAX_DRIFT_STEP = 0.25f
        private const val REST_PX = 0.5f
        private const val REST_SPEED = 4f
        private const val REST_SHAPE = 0.002f
        private const val REST_SHAPE_SPEED = 0.02f
    }
}

/**
 * Draws [field] and runs its frames: at display rate while a touch settles, a few times a second
 * while it drifts, and none until a touch reaches a bubble or once none has for a while. The
 * Compose frame clock stops while the app is hidden, so no frame runs in the background either.
 */
@Composable
internal fun GlassBubbles(field: BubbleField, modifier: Modifier = Modifier) {
    val scene = LocalGlassScene.current
    val motion = bubbleMotion()
    val tick = remember { mutableIntStateOf(0) }
    LaunchedEffect(field, motion) {
        if (!motion) return@LaunchedEffect
        var awakeUntil = 0L
        var last = 0L
        var refreshedAt = 0L
        while (true) {
            if (field.touched) {
                field.touched = false
                awakeUntil = SystemClock.uptimeMillis() + DRIFT_AWAKE_MS
            }
            val drifting = SystemClock.uptimeMillis() < awakeUntil
            if (!field.moving) {
                if (!drifting) {
                    // Panes take the resting field before the loop sleeps.
                    scene?.refresh()
                    field.wake.receive()
                    last = 0L
                    continue
                }
                withTimeoutOrNull(DRIFT_FRAME_MS) { field.wake.receive() }
            }
            val now = withFrameNanos { it }
            val dt = if (last == 0L) 0f else (now - last) / 1_000_000_000f
            last = now
            field.step(dt, drift = drifting)
            tick.intValue++
            // A frame redraws only the bubbles' own layer; panes, which repaint the whole screen,
            // follow a few times a second in case one keeps the frame it last drew.
            if (now - refreshedAt >= PANE_REFRESH_NS) {
                refreshedAt = now
                scene?.refresh()
            }
        }
    }
    Canvas(modifier.graphicsLayer()) {
        tick.intValue // Reading the tick repaints only this canvas, never recomposes.
        if (size.minDimension <= 0f) return@Canvas
        field.layout(size.width, size.height, density)
        for (i in 0 until field.count) {
            val r = field.radius[i] * (1f + field.pulse[i])
            if (r <= 0.5f) continue
            val s = field.stretch[i]
            val turn = field.angle[i] * DEGREES_PER_RADIAN
            // Stretched along the bubble's own path, but the light stays where it was.
            withTransform({
                translate(field.x[i], field.y[i])
                rotate(turn, Offset.Zero)
                scale(r * (1f + s), r * (1f - s * SQUASH_SHARE), Offset.Zero)
                rotate(-turn, Offset.Zero)
            }) { drawBubble() }
        }
    }
}

/**
 * Lets any touch on the screen push [field]. It only watches the first pass and consumes nothing,
 * so scrolls and taps underneath behave exactly as before.
 */
@Composable
internal fun Modifier.bubbleTouch(field: BubbleField): Modifier {
    val motion by rememberUpdatedState(bubbleMotion())
    return pointerInput(field) {
        val slop = viewConfiguration.touchSlop
        awaitPointerEventScope {
            var tapping = false
            var downX = 0f
            var downY = 0f
            var downAt = 0L
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (!motion) continue
                val changes = event.changes
                for (index in changes.indices) {
                    val change = changes[index]
                    val at = change.position
                    when {
                        change.changedToDownIgnoreConsumed() -> {
                            field.push(at.x, at.y, 0f, 0f)
                            tapping = changes.size == 1
                            downX = at.x
                            downY = at.y
                            downAt = change.uptimeMillis
                        }
                        change.changedToUpIgnoreConsumed() -> {
                            if (tapping && change.uptimeMillis - downAt < TAP_MS) field.tap(at.x, at.y)
                            tapping = false
                        }
                        change.pressed -> {
                            val moveX = at.x - change.previousPosition.x
                            val moveY = at.y - change.previousPosition.y
                            if (moveX != 0f || moveY != 0f) field.push(at.x, at.y, moveX, moveY)
                            if (tapping && hypot(at.x - downX, at.y - downY) > slop) tapping = false
                        }
                    }
                }
            }
        }
    }
}

/** Covered by the player, or with animations switched off in Android, the bubbles hold still. */
@Composable
private fun bubbleMotion(): Boolean =
    LocalArtworkMotionEnabled.current && ValueAnimator.areAnimatorsEnabled()

/** One bubble in unit space, radius 1, after the desktop wallpaper's bubble. */
private fun DrawScope.drawBubble() {
    drawCircle(brush = BubbleShade, radius = BODY_RADIUS, center = Offset.Zero)
    drawCircle(brush = BubbleBody, radius = BODY_RADIUS, center = Offset.Zero)
    drawCircle(brush = BubbleSheen, radius = 0.9f, center = Offset.Zero, style = SheenStroke)
    drawCircle(color = RimColor, radius = BODY_RADIUS, center = Offset.Zero, style = RimStroke)
    drawArc(
        color = SpecularColor,
        startAngle = 208f,
        sweepAngle = 53f,
        useCenter = false,
        topLeft = Offset(-0.79f, -0.79f),
        size = Size(1.58f, 1.58f),
        style = SpecularStroke,
    )
    rotate(-35f, pivot = GlintCentre) {
        drawOval(color = GlintColor, topLeft = Offset(-0.605f, -0.645f), size = Size(0.29f, 0.17f))
    }
    drawArc(
        color = FaintColor,
        startAngle = 41f,
        sweepAngle = 38f,
        useCenter = false,
        topLeft = Offset(-0.83f, -0.83f),
        size = Size(1.66f, 1.66f),
        style = FaintStroke,
    )
}

private const val BODY_RADIUS = 0.96f
private const val SQUASH_SHARE = 0.8f
private const val DEGREES_PER_RADIAN = 57.29578f
private const val TAP_MS = 250L
/** Drift frames are rare: the wander is a few dp a second. */
private const val DRIFT_FRAME_MS = 83L
/** How long the drift keeps going after the last touch on a bubble before the field goes still. */
private const val DRIFT_AWAKE_MS = 30_000L
private const val PANE_REFRESH_NS = 250_000_000L

private val BubbleShade = Brush.radialGradient(
    0f to Color.Black.copy(alpha = 0.35f),
    1f to Color.Transparent,
    center = Offset(0.4f, 0.5f),
    radius = 0.9f,
)
private val BubbleBody = Brush.radialGradient(
    0.6f to Color.White.copy(alpha = 0.02f),
    0.88f to Color.White.copy(alpha = 0.08f),
    1f to Color.White.copy(alpha = 0.32f),
    center = Offset.Zero,
    radius = 1f,
)
// The faintest oil-film colours along the inside of the rim.
private val BubbleSheen = Brush.sweepGradient(
    listOf(Color(0x1A7FE0FF), Color(0x14C9A0FF), Color(0x14FFD27A), Color(0x149BF6D2), Color(0x1A7FE0FF)),
    center = Offset.Zero,
)
private val RimColor = Color.White.copy(alpha = 0.35f)
private val SpecularColor = Color.White.copy(alpha = 0.8f)
private val GlintColor = Color.White.copy(alpha = 0.75f)
private val FaintColor = Color.White.copy(alpha = 0.35f)
private val GlintCentre = Offset(-0.46f, -0.56f)
private val RimStroke = Stroke(width = 0.025f)
private val SheenStroke = Stroke(width = 0.07f)
private val SpecularStroke = Stroke(width = 0.083f, cap = StrokeCap.Round)
private val FaintStroke = Stroke(width = 0.042f, cap = StrokeCap.Round)
