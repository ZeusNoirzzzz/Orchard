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

import dev.sfg.orchard.mobile.model.Artist
import dev.sfg.orchard.mobile.model.CatalogItem
import dev.sfg.orchard.mobile.model.Playlist
import dev.sfg.orchard.mobile.model.Track
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeChartsTest {
    private fun song(id: String) = CatalogItem.Song(Track(id, id, "Artist"))
    private val topChart = CatalogItem.Collection(Playlist("VLPLtop", "Top 100"))

    @Test
    fun firstChartPlaylistFillsInWhenThePageHasNoSongs() = runBlocking {
        val asked = mutableListOf<String>()
        val pages: Map<String, List<CatalogItem>> = mapOf(
            CHARTS_BROWSE_ID to listOf(CatalogItem.Performer(Artist("UCa", "A")), topChart),
            "VLPLtop" to listOf(song("a"), song("b")),
        )
        val songs = chartSongs { id, _ -> asked += id; pages[id].orEmpty() }
        assertEquals(listOf("a", "b"), songs.map { it.track.id })
        assertEquals(listOf(CHARTS_BROWSE_ID, "VLPLtop"), asked)
    }

    @Test
    fun pageSongsWinAndAnEmptyPageGivesNothing() = runBlocking {
        assertEquals(listOf("x"), chartSongs { _, _ -> listOf(song("x"), topChart) }.map { it.track.id })
        assertEquals(emptyList<CatalogItem.Song>(), chartSongs { _, _ -> emptyList() })
    }
}
