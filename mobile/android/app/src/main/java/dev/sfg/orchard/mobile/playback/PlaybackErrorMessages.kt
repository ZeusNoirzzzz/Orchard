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

package dev.sfg.orchard.mobile.playback

import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import dev.sfg.orchard.connect.R

/**
 * Turns a playback failure into something worth showing someone.
 *
 * The player wraps every resolver failure in a generic source error, so the useful
 * part is always somewhere down the cause chain. The chain is walked outermost first
 * so the most specific explanation wins over the retry and backoff notes stacked on
 * top of it. This is the one place engine errors become words; [text] reads them in
 * the chosen language, and a failure that carries its own explanation keeps it.
 */
internal fun playbackErrorMessage(error: Throwable, text: (Int) -> String): String {
    var current: Throwable? = error
    while (current != null) {
        val msg = current.message.orEmpty()
        if (current is dev.sfg.orchard.mobile.playback.apple.AppleMusicPlaybackException && msg.isNotBlank()) return msg
        if (msg.startsWith(UNPLAYABLE_PREFIX)) {
            val reason = msg.removePrefix(UNPLAYABLE_PREFIX).trim()
            return if (reason.isNotBlank()) reason else text(R.string.error_track_unavailable)
        }
        if (msg.contains("inappropriate for some users", ignoreCase = true)) {
            return text(R.string.error_video_inappropriate)
        }
        if (msg.contains("confirm your age", ignoreCase = true)) {
            return text(R.string.error_age_verification)
        }
        if (msg.contains("age-restricted", ignoreCase = true)) {
            return text(R.string.error_age_restricted)
        }
        if (msg.contains("not a bot", ignoreCase = true)) {
            return text(R.string.error_bot_check)
        }
        if (msg.contains("refused this track", ignoreCase = true)) {
            return text(R.string.error_youtube_refused)
        }
        // Our own resolver guards (YouTubeStreamResolver, MediaItemMapper) are English sentences.
        if (msg.contains("YouTube returned no") || msg.contains("video id is required")) {
            return text(R.string.error_track_unavailable)
        }
        if (msg.contains("Apple Music songs play only on this phone")) {
            return text(R.string.error_youtube_only)
        }
        if (
            current is java.net.UnknownHostException ||
                current is java.net.SocketTimeoutException
        ) {
            return text(R.string.error_network)
        }
        current = current.cause
    }
    // Media3 labels every load failure "Source error". The service also rewraps the failure
    // with a readable message before handing it to controllers, so the label can sit on either
    // side of the useful text.
    return generateSequence(error) { it.cause }
        .mapNotNull { it.message?.trim() }
        .firstOrNull { it.isNotEmpty() && !isGenericPlayerMessage(it) }
        ?: text(R.string.error_playback_failed)
}

private fun isGenericPlayerMessage(message: String): Boolean =
    GENERIC_PLAYER_MESSAGES.any { message.equals(it, ignoreCase = true) }

private val GENERIC_PLAYER_MESSAGES = listOf("Source error", "Remote error", "Unexpected runtime error")

/** Finds the CDN response code Media3 nests below its top-level playback exception. */
@UnstableApi
internal fun playbackHttpResponseCode(error: Throwable): Int? =
    findCause(error, HttpDataSource.InvalidResponseCodeException::class.java)?.responseCode

/** Cause chains are routinely two or three wrappers deep in Media3 source failures. */
internal fun <T : Throwable> findCause(error: Throwable, type: Class<T>): T? {
    var current: Throwable? = error
    while (current != null) {
        if (type.isInstance(current)) return type.cast(current)
        current = current.cause
    }
    return null
}

private const val UNPLAYABLE_PREFIX = "YouTube could not play this track: "
