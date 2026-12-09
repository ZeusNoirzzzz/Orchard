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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BubbleFieldTest {

    // A big bubble in the middle and a small one in the top left corner, on a 1000 x 2000 px screen.
    private fun field() = BubbleField(floatArrayOf(0.5f, 0.5f, 40f, 0.1f, 0.1f, 10f)).apply {
        layout(1000f, 2000f, 2f)
    }

    private fun BubbleField.settle(seconds: Float) {
        repeat((seconds * 60).toInt()) { step(1f / 60f) }
    }

    @Test
    fun dragPushesTheNearbyBubbleAwayAndItSpringsBackHome() {
        val field = field()
        val homeX = field.x[0]
        val homeY = field.y[0]
        val farX = field.x[1]

        // A finger left of the bubble, moving right.
        field.push(homeX - 60f, homeY, 12f, 0f)
        assertTrue(field.moving)
        repeat(6) { field.step(1f / 60f) }
        assertTrue(field.x[0] > homeX + 1f)
        assertTrue(field.stretch[0] > 0f)
        assertEquals(farX, field.x[1], 0f)

        field.settle(10f)
        assertFalse(field.moving)
        assertEquals(homeX, field.x[0], 0.01f)
        assertEquals(homeY, field.y[0], 0.01f)
        assertEquals(0f, field.stretch[0], 0f)
    }

    @Test
    fun tapSwellsOnlyTheNearestBubble() {
        val field = field()
        field.tap(field.x[1] + 5f, field.y[1] + 5f)
        repeat(3) { field.step(1f / 60f) }
        assertTrue(field.pulse[1] > 0f)
        assertEquals(0f, field.pulse[0], 0f)

        field.settle(5f)
        assertFalse(field.moving)
        assertEquals(0f, field.pulse[1], 0f)
    }

    @Test
    fun touchesBeforeLayoutAndFarAwayDoNothing() {
        val unlaid = BubbleField(floatArrayOf(0.5f, 0.5f, 40f))
        unlaid.push(10f, 10f, 5f, 5f)
        unlaid.tap(10f, 10f)
        assertFalse(unlaid.moving)

        val field = field()
        field.push(990f, 1990f, 30f, 30f)
        field.tap(990f, 1990f)
        assertFalse(field.moving)
        // Nothing reached, so nothing keeps the frame loop awake either.
        assertFalse(field.touched)
        assertTrue(field.wake.tryReceive().isFailure)
    }

    @Test
    fun driftOnlyMovesBubblesWhenAsked() {
        val field = field()
        val startX = field.x[0]
        field.step(0.2f)
        assertEquals(startX, field.x[0], 0f)
        repeat(20) { field.step(0.2f, drift = true) }
        assertTrue(field.x[0] != startX)
    }
}
