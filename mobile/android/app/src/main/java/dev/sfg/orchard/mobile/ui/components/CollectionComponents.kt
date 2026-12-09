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

package dev.sfg.orchard.mobile.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import dev.sfg.orchard.mobile.model.Track
import dev.sfg.orchard.mobile.ui.glass.GlassTone
import dev.sfg.orchard.mobile.ui.glass.glassPane
import dev.sfg.orchard.mobile.ui.theme.CanopyColors
import dev.sfg.orchard.mobile.ui.theme.LocalAccent
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

/**
 * Helper to produce the collection download / delete callback based on current download state.
 */
fun collectionDownloadAction(
    tracks: List<Track>,
    downloadedTrackIds: Set<String>,
    onDownloadTracks: ((List<Track>) -> Unit)?,
    onRemoveDownloadTracks: ((List<Track>) -> Unit)?,
): (() -> Unit)? {
    if (onDownloadTracks == null || onRemoveDownloadTracks == null || tracks.isEmpty()) {
        return null
    }
    val allDownloaded = tracks.all { downloadedTrackIds.contains(it.id) }
    return {
        if (allDownloaded) {
            onRemoveDownloadTracks(tracks)
        } else {
            onDownloadTracks(tracks)
        }
    }
}

/** Floating album/playlist chrome: back circle plus a search, share and overflow pill. */
@Composable
fun CollectionTopBar(
    onBack: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    isSaved: Boolean,
    scrimProgress: State<Float>,
    modifier: Modifier = Modifier,
    onAbout: (() -> Unit)? = null,
    onBestMix: (() -> Unit)? = null,
    onSearch: (() -> Unit)? = null,
    isSearching: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    onCloseSearch: (() -> Unit)? = null,
    searchPlaceholder: String = stringResource(R.string.detail_find_in_playlist),
    aboutLabel: String = stringResource(R.string.detail_about),
    onDownload: (() -> Unit)? = null,
    isDownloaded: Boolean = false,
    saveInBar: Boolean = false,
    canSave: Boolean = true,
) {
    if (isSearching && onSearchQueryChange != null && onCloseSearch != null) {
        // Opaque enough that the field never sits on raw artwork.
        CollectionTopSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            onClose = onCloseSearch,
            placeholder = searchPlaceholder,
            modifier = modifier.glassPane(RectangleShape, GlassTone.OVERLAY),
        )
        return
    }

    var menuOpen by remember { mutableStateOf(false) }
    val album = aboutLabel == stringResource(R.string.detail_about_album)

    // No frosted backing: the icons sit directly on the art or page tint.
    DetailFloatingChrome(onBack = onBack, scrimProgress = scrimProgress, modifier = modifier, transparent = true) {
        if (onSearch != null) {
            ChromeAction(Icons.Rounded.Search, stringResource(R.string.detail_search_collection), onSearch)
        }
        if (!saveInBar) {
            ChromeAction(Icons.Rounded.IosShare, stringResource(R.string.common_share), onShare)
        } else if (canSave) {
            ChromeAction(
                icon = if (isSaved) Icons.Rounded.Check else Icons.Rounded.Add,
                contentDescription = stringResource(if (isSaved) R.string.detail_remove_from_library else R.string.detail_add_to_library),
                onClick = onSave,
                tint = if (isSaved) LocalAccent.current else CanopyColors.Text,
            )
        }
        Box {
            ChromeAction(Icons.Rounded.MoreHoriz, stringResource(R.string.common_more_options), { menuOpen = true })
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                containerColor = CanopyColors.Frost,
                border = BorderStroke(1.dp, CanopyColors.FrostRim),
            ) {
                if (onDownload != null) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(
                                    when {
                                        isDownloaded -> R.string.detail_remove_download
                                        album -> R.string.detail_download_album
                                        else -> R.string.detail_download_playlist
                                    },
                                ),
                            )
                        },
                        onClick = {
                            menuOpen = false
                            onDownload()
                        },
                    )
                }
                if (saveInBar) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.common_share)) },
                        onClick = {
                            menuOpen = false
                            onShare()
                        },
                    )
                } else {
                    DropdownMenuItem(
                        text = { Text(stringResource(if (isSaved) R.string.detail_remove_from_library else R.string.detail_add_to_library)) },
                        onClick = {
                            menuOpen = false
                            onSave()
                        },
                    )
                }
                if (onAbout != null) {
                    DropdownMenuItem(
                        text = { Text(aboutLabel) },
                        onClick = {
                            menuOpen = false
                            onAbout()
                        },
                    )
                }
                if (onBestMix != null) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.detail_play_best_mix)) },
                        onClick = {
                            menuOpen = false
                            onBestMix()
                        },
                    )
                }
            }
        }
    }
}
