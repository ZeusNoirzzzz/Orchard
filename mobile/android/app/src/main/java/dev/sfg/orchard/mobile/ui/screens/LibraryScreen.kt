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

package dev.sfg.orchard.mobile.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.sfg.orchard.mobile.download.DownloadItem
import dev.sfg.orchard.mobile.download.DownloadStatus
import dev.sfg.orchard.mobile.local.LocalLibraryRepository
import dev.sfg.orchard.mobile.local.LocalSnapshot
import dev.sfg.orchard.mobile.local.albums
import dev.sfg.orchard.mobile.local.toAlbum
import dev.sfg.orchard.mobile.local.toPlaylist
import dev.sfg.orchard.mobile.local.toTrack
import dev.sfg.orchard.mobile.model.CatalogItem
import dev.sfg.orchard.mobile.model.LibraryFilter
import dev.sfg.orchard.mobile.model.LibrarySnapshot
import dev.sfg.orchard.mobile.model.Track
import dev.sfg.orchard.mobile.ui.components.OrchardChromeHeight
import dev.sfg.orchard.mobile.ui.components.filterCatalogItems
import dev.sfg.orchard.mobile.ui.components.filterTracks
import dev.sfg.orchard.mobile.ui.components.normalizeSearchText
import dev.sfg.orchard.mobile.ui.scroll.OrchardLazyColumn as LazyColumn
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

private const val NEW_RELEASES_ID = "FEmusic_new_releases"

@Composable
fun LibraryScreen(
    library: LibrarySnapshot,
    filter: LibraryFilter,
    onFilterChange: (LibraryFilter) -> Unit,
    downloads: List<DownloadItem> = emptyList(),
    downloadedTrackIds: Set<String> = emptySet(),
    downloadingTrackIds: Set<String> = emptySet(),
    totalBytesUsed: Long = 0L,
    onPlay: (Track) -> Unit,
    onPlayAll: (tracks: List<Track>, shuffle: Boolean) -> Unit,
    onPlayFrom: (tracks: List<Track>, index: Int) -> Unit,
    onPlayNext: ((Track) -> Unit)?,
    onAddToQueue: ((Track) -> Unit)?,
    onOpenDetail: (String) -> Unit,
    onDownloadTrack: ((Track) -> Unit)? = null,
    onRemoveDownloadTrack: ((String) -> Unit)? = null,
    onShare: ((Track) -> Unit)? = null,
    localLibrary: LocalLibraryRepository? = null,
    localSnapshot: LocalSnapshot = LocalSnapshot(),
    localBusy: Boolean = false,
    /** Where online playlists are created, or null when no account can hold one. */
    onlineService: String? = null,
    onCreateOnlinePlaylist: (String) -> Unit = {},
) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(LibrarySort.ADDED) }
    var grid by rememberSaveable { mutableStateOf(true) }
    var creating by remember { mutableStateOf(false) }
    val searching = searchQuery.isNotBlank()
    val playlistFilter = filter == LibraryFilter.PLAYLISTS
    val browse = { onOpenDetail(NEW_RELEASES_ID) }.takeUnless { searching }
    val completedDownloads = downloads.count { it.status == DownloadStatus.COMPLETED }
    val thisPhone = stringResource(R.string.devices_this_phone_sentence)
    val unknownArtist = stringResource(R.string.common_unknown_artist)
    val variousArtists = stringResource(R.string.local_various_artists)

    fun LazyListScope.shelf(key: String, values: List<CatalogItem>, noun: Int, columns: Int, empty: ShelfEmpty) {
        if (values.isEmpty()) return emptyShelf(key, empty)
        item(key = "$key:toolbar") {
            LibraryToolbar(pluralStringResource(noun, values.size, values.size), sort, { sort = it }, grid, { grid = it })
        }
        collections(key, values.sortedBy(sort), grid, columns, onOpenDetail)
    }

    fun LazyListScope.songs(key: String, values: List<Track>, count: Int, sortable: Boolean, empty: ShelfEmpty, local: Boolean = false) {
        if (values.isEmpty()) return emptyShelf(key, empty)
        val shown = if (sortable) values.sortedBy(sort) else values
        item(key = "$key:play") { LibraryPlayButtons({ onPlayAll(shown, false) }, { onPlayAll(shown, true) }) }
        item(key = "$key:toolbar") { LibraryToolbar(pluralStringResource(count, values.size, values.size), sort.takeIf { sortable }, { sort = it }) }
        tracks(
            key = key,
            values = shown,
            downloadedTrackIds = if (local) emptySet() else downloadedTrackIds,
            downloadingTrackIds = if (local) emptySet() else downloadingTrackIds,
            onPlay = onPlay,
            onPlayNext = onPlayNext,
            onAdd = onAddToQueue,
            onDownloadTrack = onDownloadTrack.takeUnless { local },
            onRemoveDownloadTrack = onRemoveDownloadTrack.takeUnless { local },
            onShare = onShare.takeUnless { local },
            onOpen = onOpenDetail.takeUnless { local },
        )
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = OrchardChromeHeight)) {
        item(key = "header") {
            Column {
                LibraryHeader(
                    summary = library.summary(localSnapshot.songs.size),
                    searchOpen = searchOpen || searching,
                    showSearch = !playlistFilter,
                    onToggleSearch = {
                        if (searchOpen || searching) {
                            searchQuery = ""
                            searchOpen = false
                        } else searchOpen = true
                    },
                    busy = localBusy,
                    onCreate = localLibrary?.let { { creating = true } },
                )
                LibraryChips(filter, onFilterChange)
                if (playlistFilter || searchOpen || searching) {
                    LibraryFilterField(searchQuery, stringResource(R.string.library_filter_hint, filter.label.lowercase()), autoFocus = !playlistFilter) { searchQuery = it }
                }
            }
        }
        when (filter) {
            LibraryFilter.PLAYLISTS -> {
                if (!searching) {
                    item(key = "shortcuts") {
                        LibraryShortcuts(
                            likedCount = library.likedTracks.size,
                            downloadedCount = completedDownloads,
                            onLiked = { onFilterChange(LibraryFilter.SONGS) },
                            onDownloads = { onFilterChange(LibraryFilter.DOWNLOADS) },
                        )
                    }
                }
                shelf(
                    "playlists",
                    filterCatalogItems(library.savedPlaylists.map { CatalogItem.Collection(it) }, searchQuery),
                    R.plurals.library_playlist_count, 2,
                    if (searching) ShelfEmpty(Icons.Rounded.LibraryMusic, R.string.library_no_matching_playlists, R.string.library_no_playlists_matching, query = searchQuery)
                    else ShelfEmpty(Icons.Rounded.LibraryMusic, R.string.library_no_saved_playlists, R.string.library_no_saved_playlists_sub, browse),
                )
            }
            LibraryFilter.ARTISTS -> shelf(
                "artists",
                filterCatalogItems(library.savedArtists.map { CatalogItem.Performer(it) }, searchQuery),
                R.plurals.library_artist_count, 3,
                if (searching) ShelfEmpty(Icons.Rounded.Person, R.string.library_no_matching_artists, R.string.library_no_artists_matching, query = searchQuery)
                else ShelfEmpty(Icons.Rounded.Person, R.string.library_no_saved_artists, R.string.library_no_saved_artists_sub, browse),
            )
            LibraryFilter.ALBUMS -> shelf(
                "albums",
                filterCatalogItems(library.savedAlbums.map { CatalogItem.Record(it) }, searchQuery),
                R.plurals.library_album_count, 2,
                if (searching) ShelfEmpty(Icons.Rounded.Album, R.string.library_no_matching_albums, R.string.library_no_albums_matching, query = searchQuery)
                else ShelfEmpty(Icons.Rounded.Album, R.string.library_no_saved_albums, R.string.library_no_saved_albums_sub, browse),
            )
            LibraryFilter.SONGS -> {
                val values = filterTracks(library.likedTracks, searchQuery)
                songs(
                    "liked", values, R.plurals.library_liked_song_count, sortable = true,
                    empty = if (searching) ShelfEmpty(Icons.Rounded.MusicNote, R.string.library_no_matching_songs, R.string.library_no_songs_matching, query = searchQuery)
                    else ShelfEmpty(Icons.Rounded.MusicNote, R.string.library_no_saved_songs, R.string.library_no_saved_songs_sub, browse),
                )
            }
            LibraryFilter.RECENT -> {
                val values = filterTracks(library.recentlyPlayed, searchQuery)
                songs(
                    "recent", values, R.plurals.library_recent_song_count, sortable = false,
                    empty = if (searching) ShelfEmpty(Icons.Rounded.History, R.string.library_no_matching_recent, R.string.library_no_recent_matching, query = searchQuery)
                    else ShelfEmpty(Icons.Rounded.History, R.string.library_nothing_played, R.string.library_nothing_played_sub),
                )
            }
            LibraryFilter.LOCAL -> {
                val playlists = filterCatalogItems(localSnapshot.playlists.map { CatalogItem.Collection(it.toPlaylist(thisPhone)) }, searchQuery)
                val songs = filterTracks(localSnapshot.songs.map { it.toTrack(unknownArtist) }, searchQuery)
                val albums = filterCatalogItems(localSnapshot.albums(variousArtists).map { CatalogItem.Record(it.toAlbum(unknownArtist)) }, searchQuery)
                item(key = "local:playlists-label") { LibraryLabel(stringResource(R.string.library_local_playlists)) }
                shelf(
                    "local-playlists", playlists, R.plurals.library_playlist_count, 2,
                    if (searching) ShelfEmpty(Icons.Rounded.LibraryMusic, R.string.library_no_matching_playlists, R.string.library_no_playlists_matching, query = searchQuery)
                    else ShelfEmpty(Icons.Rounded.LibraryMusic, R.string.library_no_local_playlists, R.string.library_no_local_playlists_sub),
                )
                item(key = "local:albums-label") { LibraryLabel(stringResource(R.string.library_local_albums)) }
                shelf(
                    "local-albums", albums, R.plurals.library_album_count, 2,
                    if (searching) ShelfEmpty(Icons.Rounded.Album, R.string.library_no_matching_albums, R.string.library_no_albums_matching, query = searchQuery)
                    else ShelfEmpty(Icons.Rounded.Album, R.string.library_no_local_albums, R.string.library_no_local_albums_sub),
                )
                item(key = "local:songs-label") { LibraryLabel(stringResource(R.string.library_local_songs)) }
                songs(
                    "local-songs", songs, R.plurals.library_song_count, sortable = true, local = true,
                    empty = if (searching) ShelfEmpty(Icons.Rounded.MusicNote, R.string.library_no_matching_songs, R.string.library_no_songs_matching, query = searchQuery)
                    else ShelfEmpty(Icons.Rounded.MusicNote, R.string.library_no_local_songs, R.string.library_no_local_songs_sub),
                )
            }
            LibraryFilter.DOWNLOADS -> {
                val query = normalizeSearchText(searchQuery)
                val filtered = if (query.isNotBlank()) {
                    downloads.filter {
                        normalizeSearchText(it.track.title).contains(query) ||
                            normalizeSearchText(it.track.artist).contains(query) ||
                            normalizeSearchText(it.track.album).contains(query)
                    }
                } else downloads
                downloadsList(
                    downloads = filtered,
                    totalBytesUsed = totalBytesUsed,
                    onPlayAll = onPlayAll,
                    onPlayFrom = onPlayFrom,
                    onRemoveDownload = { id -> onRemoveDownloadTrack?.invoke(id) },
                )
            }
        }
    }

    localLibrary?.let { repository ->
        LibraryCreateSheet(
            open = creating,
            onDismiss = { creating = false },
            repository = repository,
            service = onlineService,
            onCreateOnlinePlaylist = onCreateOnlinePlaylist,
            onOpenPlaylist = onOpenDetail,
        )
    }
}

@JvmName("sortedCatalogItems")
private fun List<CatalogItem>.sortedBy(sort: LibrarySort): List<CatalogItem> =
    if (sort == LibrarySort.TITLE) sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }) else this

@JvmName("sortedTracks")
private fun List<Track>.sortedBy(sort: LibrarySort): List<Track> =
    if (sort == LibrarySort.TITLE) sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }) else this

@Composable
private fun LibrarySnapshot.summary(localSongs: Int): String {
    if (likedTracks.isEmpty() && savedAlbums.isEmpty() && savedArtists.isEmpty() && savedPlaylists.isEmpty() && localSongs == 0) {
        return stringResource(R.string.library_nothing_saved)
    }
    val parts = listOf(
        pluralStringResource(R.plurals.library_summary_songs, likedTracks.size, likedTracks.size),
        pluralStringResource(R.plurals.library_summary_albums, savedAlbums.size, savedAlbums.size),
        pluralStringResource(R.plurals.library_summary_artists, savedArtists.size, savedArtists.size),
    )
    val local = if (localSongs > 0) listOf(stringResource(R.string.library_summary_local, localSongs)) else emptyList()
    return (parts + local).joinToString(" · ")
}
