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

/** [label] is the English name the translation models are prompted with; [displayRes] is shown on screen. */
enum class LyricTranslationLanguage(val key: String, val label: String, @StringRes val displayRes: Int) {
    ENGLISH("eng", "English", R.string.lyrics_language_english), SPANISH("spa", "Spanish", R.string.lyrics_language_spanish),
    HINDI("hin", "Hindi", R.string.lyrics_language_hindi), KOREAN("kor", "Korean", R.string.lyrics_language_korean),
    JAPANESE("jpn", "Japanese", R.string.lyrics_language_japanese), FRENCH("fra", "French", R.string.lyrics_language_french),
}
