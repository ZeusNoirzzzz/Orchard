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

package dev.sfg.orchard.mobile.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * SooFye palette: warm black surfaces with transparent white glass on top. Accent colours are
 * kept for state (selection, progress, favourites) rather than for surfaces.
 */
object CanopyColors {
    /** Main app background: warm black. */
    val Chrome = Color(0xFF14110E)

    /** Secondary background / surface container low. */
    val Canvas = Color(0xFF1A1612)

    /** Card / container background. */
    val Surface = Color(0xFF221D18)
    val SurfaceHover = Color(0xFF2B251F)
    val ReadoutBg = Color(0xFF241F1A)

    /** Borders and dividers. */
    val Rule = Color(0xFFFFFFFF).copy(alpha = 0.10f)
    val RuleStrong = Color(0xFFFFFFFF).copy(alpha = 0.20f)

    /** Muted labels and subtitles. */
    val Eyebrow = Color(0xFFB0A79C)

    /** Primary brand accent (vivid mint green). */
    val Accent = Color(0xFF2FDF93)
    val AccentDeep = Color(0xFF0E6B45)

    /** Secondary brand accent (soft electric blue). */
    val SecondaryAccent = Color(0xFF8ECAE6)

    /** Text colors. */
    val Text = Color(0xFFF5F1EA)
    val Muted = Color(0xFFB0A79C)
    val MutedStrong = Color(0xFFD6CFC5)

    /** Semantic colors. */
    val Favorite = Color(0xFFFF4081)
    val LyricActive = Color(0xFFFFE500)
    val ShimmerBackground = Color(0x33FFFFFF)
    val ShimmerLine = Color(0x66FFFFFF)

    /** Overlays and backdrop colors. */
    val Overlay = Color(0x40000000)

    /** Warm black veil over the backdrop behind page content: ribbons show, text stays legible. */
    val Veil = Color(0x6614110E)
    val PlayerBackdrop = Color(0xFF120F0C)

    /**
     * Frosted panes. [Glass] is the warm white film laid over a pane's blurred backdrop; it goes
     * on at a fraction of full opacity, so the pane reads as clear glass over the warm black.
     * [GlassChrome] and [GlassOverlay] are the dark grounds of bars and overlays.
     */
    val Glass = Color(0xFFFFFBF5)
    val GlassSecondary = Color(0xFFFFF8F0)
    val GlassChrome = Color(0xFF17130F)
    val GlassOverlay = Color(0xFF15110E)

    /** Glass rims: white hairlines, brighter where the light catches them. */
    val GlassBorder = Color(0xFFFFFFFF).copy(alpha = 0.14f)
    val GlassBorderHighlight = Color(0xFFFFFFFF).copy(alpha = 0.32f)

    /**
     * Sheets, dialogs and menus open in their own window, where no pane can blur what is behind
     * them: they take this translucent warm fill under a [FrostRim], and cards inside them a thin
     * [FrostCard] film.
     */
    val Frost = Color(0xE6221D18)
    val FrostCard = Color(0x0FFFFFFF)

    /** White rim of a frosted window, lit along the top edge like the glass panes. */
    val FrostRim: Brush = Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.36f),
        0.5f to Color.White.copy(alpha = 0.14f),
        1f to Color.White.copy(alpha = 0.08f),
    )

    val Warning = Color(0xFFFFC46B)
    val Danger = Color(0xFFFF746D)
}

