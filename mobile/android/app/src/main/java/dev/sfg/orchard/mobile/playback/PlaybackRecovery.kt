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

import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import dev.sfg.orchard.mobile.OrchardGraph
import dev.sfg.orchard.mobile.catalog.isAppleMusicId
import dev.sfg.orchard.connect.R

/** Answers a failed load on the session player: refresh the stream, fall back, or give up. */
@UnstableApi
internal class PlaybackRecovery(
    private val resolver: YouTubeStreamResolver,
    private val streams: PlayerStreams,
    private val graph: OrchardGraph,
    private val cache: StreamCache,
) {
    /** Stream refreshes already spent per media id, cleared when the queue moves on. */
    private val retried = mutableMapOf<String, Int>()

    /**
     * Songs skipped in a row for want of a connection, capped so a queue of songs that all fail
     * stops, and the song the last skip moved to: a failure anywhere else starts a new run.
     */
    private var skippedOffline = 0
    private var skippedTo = ""

    fun onMediaItemTransition() = retried.clear()

    fun recover(player: Player, error: PlaybackException) {
        val failedItem = player.currentMediaItem
        val mediaId = failedItem?.mediaId.orEmpty()
        val failedUri = failedItem?.localConfiguration?.uri
        if (mediaId.isBlank() || failedItem == null || failedUri == null) {
            Log.e(TAG, "Playback failed without a recoverable media item", error)
            return
        }
        val sourceId = MediaItemMapper.sourceId(failedUri)
        if (MediaItemMapper.isVideoUri(failedUri)) {
            val audioDuration = MediaItemMapper.toTrack(failedItem).durationMs
            val position = player.currentPosition.coerceAtLeast(0)
                .let { if (audioDuration > 0) it.coerceAtMost(audioDuration - 1) else it }
            resolver.resetForRetry(sourceId)
            streams.forget(failedUri.toString())
            Log.w(TAG, "Video playback failed; continuing with album audio", error)
            replace(player, MediaItemMapper.asAudio(failedItem), position, play = player.playWhenReady)
            graph.postWarning(graph.text(R.string.error_video_fallback))
            return
        }
        if (streams.selectedAppleAtmos(failedUri)) {
            Log.w(TAG, "Atmos playback failed; continuing in stereo", error)
            replace(player, MediaItemMapper.asAppleStereoFallback(failedItem), player.currentPosition.coerceAtLeast(0), player.playWhenReady)
            graph.postWarning(graph.text(R.string.error_atmos_fallback))
            return
        }
        // Unparseable bytes usually come from the disk cache, which a cache hit serves without
        // resolving, so the checks below would give up and the song would fail on every play.
        if (error.errorCode in UNREADABLE_MEDIA) {
            streams.forget(failedUri.toString())
            resolver.resetForRetry(sourceId)
            cache.evict(failedUri)
            val attempts = retried.getOrDefault(mediaId, 0)
            if (attempts >= 1) {
                Log.e(TAG, "Media still unreadable after refetching it", error)
                return
            }
            retried[mediaId] = attempts + 1
            Log.w(TAG, "Unreadable media; dropped the cached copy and refetching", error)
            player.prepare()
            player.play()
            return
        }
        val resolvedStream = streams.forget(failedUri.toString())
        val responseCode = playbackHttpResponseCode(error)
        val rejectedClient = !isAppleMusicId(sourceId) && resolvedStream != null && responseCode != null &&
            resolver.reject(sourceId, resolvedStream, responseCode)
        if (!rejectedClient) resolver.resetForRetry(sourceId)
        if (MediaItemMapper.requiresAuthenticatedDirect(failedUri)) {
            Log.w(TAG, "Direct authenticated stream failed; falling back to HLS", error)
            replace(player, MediaItemMapper.asAuthenticatedHlsFallback(failedItem),
                player.currentPosition.coerceAtLeast(0), play = true)
            return
        }
        if (MediaItemMapper.requiresAuthenticatedHls(failedUri)) {
            Log.e(TAG, "Playback failed after authenticated HLS fallback", error)
            return
        }
        // Resolution failed outright. Retrying on its own only extends the spinner; an
        // explicit Play tap makes a fresh attempt.
        if (resolvedStream == null) {
            // Without a working connection only songs on the phone load: carry on with the next one,
            // or stop here so the queue keeps its place. A phone can report a network that carries
            // nothing, so the error counts too.
            if (mediaId != skippedTo) skippedOffline = 0
            val unreachable = !graph.networkMonitor.checkIsValidated() || isConnectionFailure(error)
            val next = if (unreachable) nextOnPhone(player) else C.INDEX_UNSET
            if (next != C.INDEX_UNSET && skippedOffline < player.mediaItemCount) {
                skippedOffline++
                Log.w(TAG, "No connection; skipping to the next song on the phone", error)
                player.seekTo(next, 0)
                skippedTo = player.currentMediaItem?.mediaId.orEmpty()
                player.prepare()
                player.play()
                return
            }
            Log.e(TAG, "Playback stopped after stream resolution exhausted its fallbacks", error)
            return
        }
        if (isUnrecoverable(error)) {
            Log.e(TAG, "Playback error is not recoverable by refreshing the stream", error)
            return
        }
        // A rejected client earns its own attempt: [YouTubeStreamResolver.reject] blacklists the
        // profile that minted the refused URL, so the retry asks a client from another family.
        val attempts = retried.getOrDefault(mediaId, 0)
        val limit = if (rejectedClient) MAX_CLIENT_ROTATION_RETRIES else 1
        if (attempts >= limit) {
            Log.e(TAG, "Playback failed after $attempts stream refreshes", error)
            return
        }
        retried[mediaId] = attempts + 1
        Log.w(TAG, "Refreshing the failed stream (attempt ${attempts + 1} of $limit)", error)
        player.prepare()
        player.play()
    }

    private fun replace(player: Player, item: androidx.media3.common.MediaItem, position: Long, play: Boolean) {
        val index = player.currentMediaItemIndex
        player.replaceMediaItem(index, item)
        player.seekTo(index, position)
        player.prepare()
        if (play) player.play()
    }

    private fun isUnrecoverable(error: Throwable): Boolean =
        generateSequence(error) { it.cause }.any { cause ->
            val message = cause.message.orEmpty()
            UNRECOVERABLE.any { message.contains(it, ignoreCase = true) }
        }

    /** The next queue entry, in playback order, that plays without a connection, or [C.INDEX_UNSET]. */
    private fun nextOnPhone(player: Player): Int {
        val timeline = player.currentTimeline
        val repeat = if (player.repeatMode == Player.REPEAT_MODE_ALL) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
        val start = player.currentMediaItemIndex
        var index = start
        while (true) {
            index = timeline.getNextWindowIndex(index, repeat, player.shuffleModeEnabled)
            if (index == C.INDEX_UNSET || index == start) return C.INDEX_UNSET
            if (onPhone(player.getMediaItemAt(index))) return index
        }
    }

    private fun onPhone(item: MediaItem): Boolean {
        val uri = item.localConfiguration?.uri ?: return false
        return uri.scheme == "file" || uri.scheme == "content" ||
            graph.downloads.isDownloaded(item.mediaId) || cache.isFullyCached(uri)
    }

    /** The connection itself failed: no DNS, no route, or no answer in time. */
    private fun isConnectionFailure(error: Throwable): Boolean =
        generateSequence(error) { it.cause }.any { cause ->
            val message = cause.message.orEmpty()
            cause is java.net.UnknownHostException || cause is java.net.SocketException ||
                cause is java.io.InterruptedIOException || cause is kotlinx.coroutines.TimeoutCancellationException ||
                // The YouTube provider passes OkHttp's failure on as text alone.
                CONNECTION_FAILURES.any { message.contains(it, ignoreCase = true) }
        }

    private companion object {
        const val TAG = "OrchardPlayback"

        /**
         * How many times a refused CDN URL may be answered by resolving again. Each attempt is
         * spent on a client the resolver has not tried for this track, so the ceiling is really
         * "how many client families are worth walking while the listener waits".
         */
        const val MAX_CLIENT_ROTATION_RETRIES = 3

        val UNREADABLE_MEDIA = setOf(
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
            PlaybackException.ERROR_CODE_DECODING_FAILED,
        )

        val UNRECOVERABLE = listOf(
            "inappropriate for some users",
            "confirm your age",
            "private",
            "not available in your country",
            "removed",
        )

        val CONNECTION_FAILURES = listOf(
            "unable to resolve host",
            "failed to connect",
            "timeout",
            "timed out",
            "connection reset",
        )
    }
}
