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

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.annotation.StringRes
import dev.sfg.orchard.connect.R

/** Pages under the settings hub. Home has no title bar blurb. */
internal enum class SettingsPage(@StringRes val titleRes: Int, @StringRes val blurbRes: Int?, val icon: ImageVector?) {
    Home(R.string.settings_title, null, null),
    Playback(R.string.settings_page_playback, R.string.settings_page_playback_blurb, Icons.Rounded.GraphicEq),
    Mixing(R.string.settings_page_mixing, R.string.settings_page_mixing_blurb, Icons.Rounded.Waves),
    Appearance(R.string.settings_page_appearance, R.string.settings_page_appearance_blurb, Icons.Rounded.Palette),
    Artwork(R.string.settings_page_artwork, R.string.settings_page_artwork_blurb, Icons.Rounded.Image),
    Lyrics(R.string.settings_page_lyrics, R.string.settings_page_lyrics_blurb, Icons.Rounded.Lyrics),
    Connections(R.string.settings_page_connections, R.string.settings_page_connections_blurb, Icons.Rounded.Link),
    Storage(R.string.settings_page_storage, R.string.settings_page_storage_blurb, Icons.Rounded.Storage),
    About(R.string.settings_page_about, R.string.settings_page_about_blurb, Icons.Rounded.Info),
}

/** One searchable setting; [keywords] catches words the title does not contain. */
internal data class SettingsEntry(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val page: SettingsPage,
    val keywords: String = "",
)

private val entries = listOf(
    SettingsEntry(R.string.settings_find_audio_quality, R.string.settings_find_audio_quality_sub, SettingsPage.Playback, "bitrate stream data saver"),
    SettingsEntry(R.string.settings_find_equalizer, R.string.settings_find_equalizer_sub, SettingsPage.Playback, "eq bass treble"),
    SettingsEntry(R.string.settings_find_bitrate, R.string.settings_find_bitrate_sub, SettingsPage.Playback),
    SettingsEntry(R.string.settings_find_normalization, R.string.settings_find_normalization_sub, SettingsPage.Playback, "loudness replaygain"),
    SettingsEntry(R.string.settings_find_exponential_volume, R.string.settings_find_exponential_volume_sub, SettingsPage.Playback, "quiet media buttons"),
    SettingsEntry(R.string.settings_find_autoplay, R.string.settings_find_autoplay_sub, SettingsPage.Playback, "queue radio"),
    SettingsEntry(R.string.settings_find_crossfade, R.string.settings_find_crossfade_sub, SettingsPage.Mixing, "adaptive mix smart overlap transition"),
    SettingsEntry(R.string.settings_find_chromecast, R.string.settings_find_chromecast_sub, SettingsPage.Playback, "cast tv speaker"),
    SettingsEntry(R.string.settings_find_home_layout, R.string.settings_find_home_layout_sub, SettingsPage.Appearance, "sections home"),
    SettingsEntry(R.string.settings_find_gestures, R.string.settings_find_gestures_sub, SettingsPage.Appearance),
    SettingsEntry(R.string.settings_find_system_colours, R.string.settings_find_system_colours_sub, SettingsPage.Appearance, "theme material you accent"),
    SettingsEntry(R.string.icon_title, R.string.icon_subtitle, SettingsPage.Appearance, "icono icon vidrio vinilo glass vinyl launcher"),
    SettingsEntry(R.string.settings_find_animated_artwork, R.string.settings_find_animated_artwork_sub, SettingsPage.Artwork, "motion cover"),
    SettingsEntry(R.string.settings_find_artwork_order, R.string.settings_find_artwork_order_sub, SettingsPage.Artwork, "mirror m8tec boidu spotify canvas"),
    SettingsEntry(R.string.settings_find_artwork_download, R.string.settings_find_artwork_download_sub, SettingsPage.Artwork),
    SettingsEntry(R.string.settings_find_animated_background, R.string.settings_find_animated_background_sub, SettingsPage.Appearance, "kawarp wallpaper"),
    SettingsEntry(R.string.settings_find_lyrics_blur, R.string.settings_find_lyrics_blur_sub, SettingsPage.Lyrics, "lyrics focus motion"),
    SettingsEntry(R.string.settings_find_lyrics_fade, R.string.settings_find_lyrics_fade_sub, SettingsPage.Lyrics, "lyrics opacity motion"),
    SettingsEntry(R.string.settings_find_lyrics_stagger, R.string.settings_find_lyrics_stagger_sub, SettingsPage.Lyrics, "lyrics scroll animation cascade"),
    SettingsEntry(R.string.settings_find_translate_lyrics, R.string.settings_find_translate_lyrics_sub, SettingsPage.Lyrics, "translation language english korean japanese"),
    SettingsEntry(R.string.settings_find_lyrics_providers, R.string.settings_find_lyrics_providers_sub, SettingsPage.Lyrics, "lyrics source order betterlyrics bini lyricsplus lrclib youtube"),
    SettingsEntry(R.string.settings_find_translation_quality, R.string.settings_find_translation_quality_sub, SettingsPage.Lyrics, "lyrics model size"),
    SettingsEntry(R.string.settings_find_translation_source, R.string.settings_find_translation_source_sub, SettingsPage.Lyrics, "lyrics api provider"),
    SettingsEntry(R.string.settings_find_discord, R.string.settings_find_discord_sub, SettingsPage.Connections, "presence"),
    SettingsEntry(R.string.settings_find_lastfm, R.string.settings_find_lastfm_sub, SettingsPage.Connections, "scrobble"),
    SettingsEntry(R.string.settings_find_listenbrainz, R.string.settings_find_listenbrainz_sub, SettingsPage.Connections, "scrobble"),
    SettingsEntry(R.string.settings_find_spotify, R.string.settings_find_spotify_sub, SettingsPage.Connections, "canvas cookie"),
    SettingsEntry(R.string.settings_find_qobuz, R.string.settings_find_qobuz_sub, SettingsPage.Connections, "hires streaming"),
    SettingsEntry(R.string.settings_find_orchard_account, R.string.settings_find_orchard_account_sub, SettingsPage.Connections, "account devices google"),
    SettingsEntry(R.string.settings_find_youtube_language, R.string.settings_find_youtube_language_sub, SettingsPage.Playback, "system korean metadata"),
    SettingsEntry(R.string.settings_find_youtube_history, R.string.settings_find_youtube_history_sub, SettingsPage.Playback, "listening history tracking"),
    SettingsEntry(R.string.settings_find_cached_audio, R.string.settings_find_cached_audio_sub, SettingsPage.Storage, "size limit"),
    SettingsEntry(R.string.settings_find_clear_cache, R.string.settings_find_clear_cache_sub, SettingsPage.Storage, "storage delete"),
    SettingsEntry(R.string.settings_find_updates, R.string.settings_find_updates_sub, SettingsPage.About, "version upgrade"),
    SettingsEntry(R.string.settings_find_release_notes, R.string.settings_find_release_notes_sub, SettingsPage.About, "changelog"),
    SettingsEntry(R.string.settings_find_license, R.string.settings_find_license_sub, SettingsPage.About, "license licencia source codigo orchard agpl"),
    SettingsEntry(R.string.settings_find_beta, R.string.settings_find_beta_sub, SettingsPage.About),
    SettingsEntry(R.string.settings_find_non_music, R.string.settings_find_non_music_sub, SettingsPage.Mixing, "sponsorblock intro skit"),
    SettingsEntry(R.string.settings_find_ai_music, R.string.settings_find_ai_music_sub, SettingsPage.Mixing, "slop ai"),
    SettingsEntry(R.string.settings_find_sd_card, R.string.settings_find_sd_card_sub, SettingsPage.Storage, "sd card offline"),
    // The language row sits on the hub itself.
    SettingsEntry(R.string.settings_language_title, R.string.settings_language_subtitle, SettingsPage.Home, "idioma language español spanish english inglés"),
)

/** Case-insensitive match on every word of [query] against title, subtitle (in [text]'s language) and keywords. */
internal fun searchSettings(query: String, text: (Int) -> String): List<SettingsEntry> {
    val words = query.trim().lowercase().split(' ').filter { it.isNotEmpty() }
    if (words.isEmpty()) return emptyList()
    return entries.filter { entry ->
        val haystack = "${text(entry.titleRes)} ${text(entry.subtitleRes)} ${entry.keywords}".lowercase()
        words.all { it in haystack }
    }
}
