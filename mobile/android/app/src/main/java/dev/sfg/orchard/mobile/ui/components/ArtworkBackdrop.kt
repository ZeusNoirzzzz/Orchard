/*
 * Copyright (C) 2026 SFG545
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

package dev.sfg.orchard.mobile.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import dev.sfg.orchard.mobile.ui.theme.CanopyColors
import kotlin.math.roundToInt

/**
 * The backdrop behind the whole app: warm black with silk ribbons, after the desktop app's
 * liquid-glass wallpaper. With [animated], pools tinted by whatever is playing drift over it.
 *
 * Deliberately faint: this sits under lists and headers that need to stay readable, so it reads as
 * a warmth in the background rather than a coloured screen.
 *
 * Every animating value here is held as [State] and read inside the draw lambda rather than at
 * composition. This covers the whole window, and reading the drift during composition put a
 * full-screen recomposition on every frame for a wash that only ever needs to repaint.
 */
@Composable
fun ArtworkBackdrop(
    palette: ArtworkPalette,
    animated: Boolean,
    modifier: Modifier = Modifier,
) {
    val tint = animateColorAsState(
        palette.accent.wash(0.12f, 0.32f, 0.18f),
        tween(900),
        label = "BackdropTint",
    )
    val base = animateColorAsState(
        palette.bottom.wash(0.06f, 0.18f, 0.04f),
        tween(900),
        label = "BackdropBase",
    )

    // Held still rather than animated to a fixed target: an infinite transition keeps asking for
    // frames for as long as it exists, so the app would never go idle with the drift switched off.
    val drift: State<Float> = if (animated && LocalArtworkMotionEnabled.current) {
        rememberInfiniteTransition(label = "BackdropDrift").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(18_000), RepeatMode.Reverse),
            label = "BackdropDriftValue",
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val ground = Brush.radialGradient(
                    0f to GroundGlow,
                    0.45f to CanopyColors.Chrome,
                    1f to GroundEdge,
                    center = Offset(size.width * 0.62f, size.height * 0.40f),
                    radius = (size.maxDimension * 0.8f).coerceAtLeast(1f),
                )
                // The lit upper edge of each ribbon, kept crisp above the blurred silk.
                val edges = Ribbons.map { ribbon ->
                    val path = ribbon.path(size.width, size.height, ribbon.lit, closed = false)
                    val bounds = path.getBounds()
                    val sheen = Brush.horizontalGradient(
                        0f to Color.Transparent,
                        0.5f to Color.White,
                        1f to Color.Transparent,
                        startX = bounds.left,
                        endX = bounds.right,
                    )
                    LitEdge(path, sheen, ribbon.shine)
                }
                val line = Stroke(1.3.dp.toPx(), cap = StrokeCap.Round)
                val glow = Stroke(10.dp.toPx(), cap = StrokeCap.Round)
                onDrawWithContent {
                    drawRect(ground)
                    if (animated) {
                        val phase = drift.value
                        val accent = tint.value
                        // Two offset radial pools, one warm and one cool, sliding past each other.
                        val top = Offset(size.width * (0.22f + 0.30f * phase), size.height * (0.10f + 0.12f * phase))
                        val low = Offset(size.width * (0.80f - 0.28f * phase), size.height * (0.74f - 0.14f * phase))
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = GLOW_ALPHA), Color.Transparent),
                                center = top,
                                radius = (size.maxDimension * 0.72f).coerceAtLeast(1f),
                            ),
                        )
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(
                                    lerp(base.value, accent, 0.35f).copy(alpha = GLOW_ALPHA * 0.8f),
                                    Color.Transparent,
                                ),
                                center = low,
                                radius = (size.maxDimension * 0.66f).coerceAtLeast(1f),
                            ),
                        )
                    }
                    drawContent()
                    for (edge in edges) {
                        drawPath(edge.path, edge.sheen, alpha = edge.shine * 0.12f, style = glow)
                        drawPath(edge.path, edge.sheen, alpha = edge.shine, style = line)
                    }
                }
            },
    ) {
        SilkRibbons()
    }
}

/**
 * The silk itself, drawn at [RIBBON_SCALE] resolution behind a blur. Nothing in it changes, so the
 * layer is rendered once and kept, however often the bubbles above it move.
 */
@Composable
private fun SilkRibbons() {
    Spacer(
        Modifier
            .fillMaxSize()
            .layout { measurable, constraints ->
                val width = constraints.maxWidth
                val height = constraints.maxHeight
                val inner = measurable.measure(
                    Constraints.fixed(
                        (width * RIBBON_SCALE).roundToInt().coerceAtLeast(1),
                        (height * RIBBON_SCALE).roundToInt().coerceAtLeast(1),
                    ),
                )
                val blur = RIBBON_BLUR.toPx() * RIBBON_SCALE
                layout(width, height) {
                    inner.placeWithLayer(0, 0) {
                        transformOrigin = TransformOrigin(0f, 0f)
                        scaleX = width / inner.width.toFloat()
                        scaleY = height / inner.height.toFloat()
                        renderEffect = BlurEffect(blur, blur, TileMode.Clamp)
                    }
                }
            }
            .drawWithCache {
                val bands = Ribbons.map { ribbon ->
                    val path = ribbon.path(size.width, size.height, ribbon.segments, closed = true)
                    val bounds = path.getBounds()
                    path to Brush.linearGradient(*Silk, start = bounds.topLeft, end = bounds.bottomRight)
                }
                onDrawBehind {
                    for ((path, silk) in bands) drawPath(path, silk, alpha = 0.95f)
                }
            },
    )
}

/**
 * A band of silk as a closed run of cubic curves, in shares of the screen: a start point, then
 * six numbers per curve. The first [lit] curves are its upper edge, which catches the light.
 */
private class Ribbon(private val points: FloatArray, val lit: Int, val shine: Float) {
    val segments = (points.size - 2) / 6

    fun path(width: Float, height: Float, curves: Int, closed: Boolean): Path = Path().apply {
        moveTo(points[0] * width, points[1] * height)
        for (curve in 0 until curves) {
            val at = 2 + curve * 6
            cubicTo(
                points[at] * width, points[at + 1] * height,
                points[at + 2] * width, points[at + 3] * height,
                points[at + 4] * width, points[at + 5] * height,
            )
        }
        if (closed) close()
    }
}

private class LitEdge(val path: Path, val sheen: Brush, val shine: Float)

private val Ribbons = listOf(
    // Hangs from the top edge and dips behind the upper half of the screen.
    Ribbon(
        floatArrayOf(
            0.16f, -0.08f,
            0.30f, 0.14f, 0.20f, 0.30f, 0.50f, 0.37f,
            0.76f, 0.43f, 0.92f, 0.28f, 1.10f, 0.02f,
            1.14f, 0.03f, 1.18f, 0.04f, 1.22f, 0.06f,
            1.02f, 0.44f, 0.78f, 0.55f, 0.50f, 0.52f,
            0.18f, 0.49f, 0.06f, 0.22f, 0.00f, -0.08f,
        ),
        lit = 2,
        shine = 0.55f,
    ),
    // Sweeps across the lower third.
    Ribbon(
        floatArrayOf(
            -0.20f, 0.74f,
            0.12f, 0.60f, 0.42f, 0.88f, 0.68f, 0.74f,
            0.84f, 0.66f, 1.00f, 0.58f, 1.20f, 0.62f,
            1.20f, 0.68f, 1.20f, 0.74f, 1.20f, 0.80f,
            0.96f, 0.76f, 0.80f, 0.98f, 0.50f, 0.95f,
            0.26f, 0.92f, 0.06f, 0.84f, -0.20f, 0.98f,
        ),
        lit = 2,
        shine = 0.5f,
    ),
    // Fills the bottom right corner.
    Ribbon(
        floatArrayOf(
            0.62f, 1.10f,
            0.56f, 0.92f, 0.74f, 0.86f, 0.92f, 0.82f,
            1.04f, 0.79f, 1.12f, 0.70f, 1.12f, 0.62f,
            1.12f, 0.80f, 1.12f, 0.95f, 1.12f, 1.10f,
        ),
        lit = 2,
        shine = 0.3f,
    ),
)

// Black silk with a warm fold of light down its middle.
private val Silk = arrayOf(
    0f to Color(0xFF000000),
    0.35f to Color(0xFF221D18),
    0.5f to Color(0xFF5A5148),
    0.58f to Color(0xFF16120F),
    1f to Color(0xFF000000),
)
private val GroundGlow = Color(0xFF241E19)
private val GroundEdge = Color(0xFF0A0807)
private val RIBBON_BLUR = 14.dp

// Half resolution: a quarter of the memory, and the blur hides the difference.
private const val RIBBON_SCALE = 0.5f

/**
 * Puts a sampled colour where the wash can use it: the cover's hue, its saturation pulled into a
 * usable band, and a lightness the wash chooses outright. Covers are routinely near-black or
 * washed out, and mixing those towards the app's chrome only ever produces mud.
 *
 * A cover with no hue worth keeping is left grey rather than given an invented one — the hue
 * angle of a near-neutral colour is noise, and forcing saturation onto it picks a random tint.
 */
private fun Color.wash(minSaturation: Float, maxSaturation: Float, lightness: Float): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(toArgb(), hsl)
    hsl[1] = if (hsl[1] < 0.08f) 0.05f else hsl[1].coerceIn(minSaturation, maxSaturation)
    hsl[2] = lightness
    return Color(ColorUtils.HSLToColor(hsl))
}

/** Low enough that body text keeps its contrast over the wash. */
private const val GLOW_ALPHA = 0.14f
