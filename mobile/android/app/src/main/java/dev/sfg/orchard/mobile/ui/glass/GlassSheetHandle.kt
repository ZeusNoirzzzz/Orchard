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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.sfg.orchard.connect.R

/**
 * Bottom sheet drag handle that also lights the sheet's rounded top edge like a glass rim.
 * Sheets open in their own window, so they get the rim and a white sheen but no blurred backdrop.
 */
@Composable
fun GlassSheetHandle() {
    // Sheets take their top corners from the theme's extra large shape.
    val corner = MaterialTheme.shapes.extraLarge.topStart
    val label = stringResource(R.string.common_drag_handle)
    Box(
        Modifier
            .fillMaxWidth()
            .height(36.dp)
            .semantics { contentDescription = label }
            .drawBehind {
                val stroke = 1.dp.toPx()
                val radius = corner.toPx(size, this)
                drawRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.05f), Color.Transparent)))
                // Taller than the handle so only the lit top edge and its corners show; the gradient
                // fades the sides out before the handle ends.
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.45f),
                        1f to Color.Transparent,
                        endY = size.height,
                    ),
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height + radius * 2f),
                    cornerRadius = CornerRadius((radius - stroke / 2f).coerceAtLeast(0f)),
                    style = Stroke(stroke),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(width = 36.dp, height = 4.dp).background(Color.White.copy(alpha = 0.40f), CircleShape))
    }
}
