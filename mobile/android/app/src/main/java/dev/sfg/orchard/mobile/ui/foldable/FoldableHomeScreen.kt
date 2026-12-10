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


package dev.sfg.orchard.mobile.ui.foldable

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sfg.orchard.mobile.model.BuiltInHomeSection
import dev.sfg.orchard.mobile.model.CatalogItem
import dev.sfg.orchard.mobile.model.LoadState
import dev.sfg.orchard.mobile.ui.components.HomeSectionShimmer
import dev.sfg.orchard.mobile.ui.screens.HomeData
import dev.sfg.orchard.mobile.ui.screens.HomeSectionSheet
import dev.sfg.orchard.mobile.ui.screens.homeCharts
import dev.sfg.orchard.mobile.ui.screens.rememberHomeCharts
import dev.sfg.orchard.mobile.ui.scroll.OrchardLazyColumn as LazyColumn
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

internal fun catalogItemSubtitle(item: CatalogItem): String =
    when (item) {
        is CatalogItem.Song -> item.track.artist
        is CatalogItem.Collection -> item.playlist.author
        is CatalogItem.Record -> item.album.artist
        is CatalogItem.Performer -> item.artist.subtitle
        is CatalogItem.Category -> item.title
    }

private const val MAX_PICKS = 6

private fun isLikedMusic(item: CatalogItem): Boolean =
    item is CatalogItem.Collection && item.playlist.id.removePrefix("VL") == "LM"

/** First album or playlist of each shelf; library playlists fill in when the shelves run short. */
private fun topPicks(data: HomeData, yourPlaylists: String): List<TopPick> {
    fun lead(items: List<CatalogItem>) =
        items.firstOrNull {
            (it is CatalogItem.Record || it is CatalogItem.Collection) && it.artworkUrl.isNotBlank() && !isLikedMusic(it)
        }
    val picks = data.sections.mapNotNull { section -> lead(section.items)?.let { TopPick(section.title, it) } }
    val library = data.playlists.filter { it.artworkUrl.isNotBlank() && !isLikedMusic(it) }.map { TopPick(yourPlaylists, it) }
    return (picks + library).distinctBy { it.item.stableId }.take(MAX_PICKS)
}

// Foldable and tablet Home: title, Top Picks, then shelves laid out by content type.
@Composable
fun FoldableHomeScreen(data: HomeData) {
    HomeSectionSheet(data)

    val actions = data.actions
    val offline = data.offline
    val openCatalogItem: (CatalogItem) -> Unit = data::open
    val yourPlaylistsTitle = stringResource(R.string.home_your_playlists)
    val picks = remember(data.sections, data.playlists, yourPlaylistsTitle) { topPicks(data, yourPlaylistsTitle) }
    val charts = rememberHomeCharts(data)
    // LazyColumn's builder is not composable, so rail titles are read here.
    val keepListeningTitle = stringResource(R.string.home_keep_listening)
    val topSongsTitle = stringResource(R.string.home_top_songs_short)
    val downloadedPlaylistsTitle = stringResource(R.string.home_downloaded_playlists)
    val downloadedArtistsTitle = stringResource(R.string.home_downloaded_artists)
    val downloadedAlbumsTitle = stringResource(R.string.home_downloaded_albums)
    val downloadedSongsTitle = stringResource(R.string.home_downloaded_songs)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val available = maxWidth
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = FoldableChromeHeight),
        ) {
            item { FoldableHomeHeader(auth = data.auth, onProfile = actions.openProfile) }

            if (!offline && picks.size >= 2) {
                item {
                    FoldableTopPicks(picks, available, openCatalogItem)
                    Spacer(Modifier.height(36.dp))
                }
            }

            // Same place as the phone layout: under the first carousel, before the saved layout.
            if (!offline && data.state !is LoadState.Loading) homeCharts(charts, data)

            if (offline) {
                item {
                    FoldableOfflineBanner(data.downloadedTracks.size, data.loadError)
                    Spacer(Modifier.height(16.dp))
                }
            }

            if (data.state is LoadState.Loading) {
                item { HomeSectionShimmer(title = stringResource(R.string.common_loading)) }
            }

            data.layout.forEach { config ->
                if (!config.enabled) return@forEach

                when (config.section) {
                    BuiltInHomeSection.YOUR_PLAYLISTS -> {
                        if (offline) return@forEach
                        val items = data.playlists.filter { it.playlist.trackCount != 0 }
                        if (items.isNotEmpty()) {
                            foldableRail(yourPlaylistsTitle, items, data.seeAll(yourPlaylistsTitle, items), openCatalogItem)
                        }
                    }

                    BuiltInHomeSection.SUBSCRIBED_ARTISTS -> {
                        if (offline) return@forEach
                        val items = data.artists
                        if (items.isNotEmpty()) {
                            foldableRail(keepListeningTitle, items, data.seeAll(keepListeningTitle, items), openCatalogItem)
                        }
                    }

                    BuiltInHomeSection.TOP_SONGS -> {
                        if (offline) return@forEach
                        val items = data.topSongs.map { CatalogItem.Song(it) }
                        if (items.isNotEmpty()) {
                            foldableSongShelf(topSongsTitle, items, available, data.seeAll(topSongsTitle, items), openCatalogItem)
                        }
                    }

                    BuiltInHomeSection.RECOMMENDATIONS -> {
                        if (offline) return@forEach
                        data.sections.forEach { section ->
                            if (section.items.isEmpty()) return@forEach
                            val seeAll = data.seeAll(section.title, section.items, section.browseId, section.params)
                            val songs = section.items.filterIsInstance<CatalogItem.Song>()
                            if (songs.size == section.items.size) {
                                foldableSongShelf(section.title, songs, available, seeAll, openCatalogItem, sectionKey = section.id)
                            } else {
                                foldableRail(section.title, section.items, seeAll, openCatalogItem, sectionKey = section.id)
                            }
                        }
                    }

                    BuiltInHomeSection.DOWNLOADED_PLAYLISTS -> {
                        val items = data.offlinePlaylists
                        if (items.isNotEmpty()) {
                            foldableRail(downloadedPlaylistsTitle, items, data.seeAll(downloadedPlaylistsTitle, items), openCatalogItem)
                        }
                    }

                    BuiltInHomeSection.DOWNLOADED_ARTISTS -> {
                        val items = data.offlineArtists
                        if (items.isNotEmpty()) {
                            foldableRail(downloadedArtistsTitle, items, data.seeAll(downloadedArtistsTitle, items), openCatalogItem)
                        }
                    }

                    BuiltInHomeSection.DOWNLOADED_ALBUMS -> {
                        val items = data.offlineAlbums
                        if (items.isNotEmpty()) {
                            foldableRail(downloadedAlbumsTitle, items, data.seeAll(downloadedAlbumsTitle, items), openCatalogItem)
                        }
                    }

                    BuiltInHomeSection.DOWNLOADED_SONGS -> {
                        if (data.downloadedTracks.isNotEmpty()) {
                            val items = data.downloadedTracks.map { CatalogItem.Song(it) }
                            foldableSongShelf(downloadedSongsTitle, items, available, data.seeAll(downloadedSongsTitle, items), openCatalogItem)
                        }
                    }
                }
            }
        }
    }
}
