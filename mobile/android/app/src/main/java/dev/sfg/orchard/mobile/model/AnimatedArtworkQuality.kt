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

package dev.sfg.orchard.mobile.model

import androidx.annotation.StringRes
import dev.sfg.orchard.connect.R

enum class AnimatedArtworkQuality(@StringRes val labelRes: Int, @StringRes val descriptionRes: Int) {
    AUTOMATIC(R.string.settings_artwork_quality_automatic, R.string.settings_artwork_quality_automatic_sub),
    DATA_SAVER(R.string.settings_artwork_quality_saver, R.string.settings_artwork_quality_saver_sub),
    BALANCED(R.string.settings_artwork_quality_balanced, R.string.settings_artwork_quality_balanced_sub),
    HIGHEST(R.string.settings_artwork_quality_highest, R.string.settings_artwork_quality_highest_sub);

    companion object {
        fun fromStoredValue(value: String?): AnimatedArtworkQuality =
            entries.firstOrNull { it.name == value } ?: AUTOMATIC
    }
}

internal fun OrchardSettings.artworkQuality(isMetered: Boolean): AnimatedArtworkQuality =
    if (isMetered) cellularAnimatedArtworkQuality else animatedArtworkQuality
