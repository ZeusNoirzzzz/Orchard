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

package dev.sfg.orchard.mobile.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.sfg.orchard.mobile.model.CatalogItem
import dev.sfg.orchard.mobile.model.LoadState
import dev.sfg.orchard.mobile.model.YOUTUBE_SOURCE
import dev.sfg.orchard.mobile.ui.components.TrackRow
import dev.sfg.orchard.mobile.ui.glass.GlassTone
import dev.sfg.orchard.mobile.ui.glass.glassPane
import dev.sfg.orchard.mobile.ui.motion.bounceClickable
import dev.sfg.orchard.mobile.ui.motion.riseIn
import dev.sfg.orchard.mobile.ui.theme.CanopyColors
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

internal const val CHARTS_BROWSE_ID = "FEmusic_charts"
internal const val MOODS_BROWSE_ID = "FEmusic_moods_and_genres"

private const val TOP_SONGS_ON_HOME = 5
private const val GENRES_ON_HOME = 8
// Charts move once a day; a few hours spares Home a fetch on every visit.
private const val CHARTS_KEEP_MS = 3 * 60 * 60 * 1000L
private val ChartsCardShape = RoundedCornerShape(20.dp)

/** Top songs and mood/genre pages right under Home's daily discover carousel; an empty list hides its section. */
internal class HomeCharts(
    val topSongs: List<CatalogItem.Song> = emptyList(),
    val genres: List<CatalogItem.Category> = emptyList(),
)

private class ChartsCacheEntry(val items: List<CatalogItem>, val loadedAt: Long)

// Home is rebuilt on every visit; the lists outlive it so a return opens with them in place.
// Read and written only by composition and its effects, both on the main thread.
private val chartsCache = HashMap<String, ChartsCacheEntry>()

/** Fetches once Home has loaded from YouTube Music: its "See all" route serves these pages. */
@Composable
internal fun rememberHomeCharts(data: HomeData): HomeCharts {
    val fetch = data.actions.fetchSectionItems ?: return HomeCharts()
    val ready = !data.offline && data.state !is LoadState.Loading && data.settings.homeSource == YOUTUBE_SOURCE
    val language = data.settings.youtubeLanguage
    val songs = rememberCachedItems("$CHARTS_BROWSE_ID|$language", ready) { chartSongs(fetch) }
    val genres = rememberCachedItems("$MOODS_BROWSE_ID|$language", ready) { fetch(MOODS_BROWSE_ID, "") }
    return HomeCharts(songs.filterIsInstance<CatalogItem.Song>(), genres.filterIsInstance<CatalogItem.Category>())
}

/** [key]'s cached list at once; [load] runs when it is missing or stale, and an empty result keeps what was there. */
@Composable
private fun rememberCachedItems(key: String, ready: Boolean, load: suspend () -> List<CatalogItem>): List<CatalogItem> {
    val cached = chartsCache[key]
    return produceState(cached?.items.orEmpty(), key, ready) {
        value = cached?.items.orEmpty()
        if (!ready || cached != null && SystemClock.elapsedRealtime() - cached.loadedAt < CHARTS_KEEP_MS) return@produceState
        // An odd page hides its section; it must never take Home down.
        val items = try { load() } catch (e: CancellationException) { throw e } catch (e: Exception) { emptyList() }
        if (items.isNotEmpty()) {
            chartsCache[key] = ChartsCacheEntry(items, SystemClock.elapsedRealtime())
            value = items
        }
    }.value
}

/**
 * The charts page's own songs or, when it lists only chart playlists ("Top 100 ..."), the songs
 * of the first one. Empty when YouTube Music sends neither.
 */
internal suspend fun chartSongs(fetch: suspend (String, String) -> List<CatalogItem>): List<CatalogItem.Song> {
    val page = fetch(CHARTS_BROWSE_ID, "")
    val songs = page.filterIsInstance<CatalogItem.Song>()
    if (songs.isNotEmpty()) return songs
    val chart = page.firstOrNull { it is CatalogItem.Collection } ?: return songs
    return fetch(chart.stableId, "").filterIsInstance<CatalogItem.Song>()
}

/** One glass card per section; its rows carry no glass of their own, so the blur is paid once. */
internal fun LazyListScope.homeCharts(charts: HomeCharts, data: HomeData) {
    val songs = charts.topSongs
    if (songs.isNotEmpty()) {
        item(key = "charts:songs:head") {
            Box(Modifier.riseIn(distance = 16f)) {
                val title = stringResource(R.string.home_top_songs)
                HomeSectionHeader(title = title, onSeeAll = data.seeAll(title, songs))
            }
        }
        item(key = "charts:songs") {
            val actions = data.actions
            Column(
                Modifier.padding(horizontal = HomeGutter).fillMaxWidth()
                    .glassPane(ChartsCardShape, GlassTone.PANEL).clip(ChartsCardShape)
                    .padding(vertical = 6.dp).riseIn(1, cascadeOnScroll = true),
            ) {
                songs.take(TOP_SONGS_ON_HOME).forEach { song ->
                    val track = song.track
                    TrackRow(
                        track = track,
                        onPlay = { actions.play(track) },
                        onPlayNext = actions.playNext?.let { act -> { act(track) } },
                        onAddToQueue = actions.addToQueue?.let { act -> { act(track) } },
                        onAddToPlaylist = actions.addToPlaylist?.let { act -> { act(track) } },
                        onShare = actions.share?.let { act -> { act(track) } },
                    )
                }
            }
        }
    }
    val genres = charts.genres
    if (genres.isNotEmpty()) {
        item(key = "charts:genres:head") {
            Box(Modifier.riseIn(distance = 16f)) {
                val title = stringResource(R.string.home_genres)
                HomeSectionHeader(title = title, onSeeAll = data.seeAll(title, genres))
            }
        }
        item(key = "charts:genres") {
            Column(
                Modifier.padding(horizontal = HomeGutter).fillMaxWidth()
                    .glassPane(ChartsCardShape, GlassTone.SECONDARY).clip(ChartsCardShape)
                    .padding(8.dp).riseIn(1, cascadeOnScroll = true),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                genres.take(GENRES_ON_HOME).chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pair.forEach { genre -> GenreTile(genre, Modifier.weight(1f)) { data.open(genre) } }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** A genre's colour stripe and name; YouTube Music sends no artwork for these. */
@Composable
private fun GenreTile(genre: CatalogItem.Category, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier.height(48.dp).bounceClickable(shape, pressedScale = 0.94f, onClick = onClick)
            .background(Color.White.copy(alpha = 0.06f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.width(5.dp).fillMaxHeight()
                .background(genre.stripeColor?.let { Color(it.toInt()) } ?: CanopyColors.Muted),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            genre.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = CanopyColors.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 10.dp),
        )
    }
}
