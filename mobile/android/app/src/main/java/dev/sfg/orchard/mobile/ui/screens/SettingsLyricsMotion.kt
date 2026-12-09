/*
 * Copyright (C) 2026 SFG545
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package dev.sfg.orchard.mobile.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SwapVert
import dev.sfg.orchard.mobile.model.OrchardSettings
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

/** Appearance toggles for how the lines around the current lyric look and move. */
@Composable
internal fun LyricsMotionSection(
    settings: OrchardSettings,
    onSettings: (OrchardSettings) -> Unit,
    labelIndex: Int,
) {
    SectionLabel(stringResource(R.string.settings_lyrics_motion), labelIndex)
    SettingsPanel(index = labelIndex + 1) {
        ToggleRow(
            title = stringResource(R.string.settings_lyrics_under_title),
            subtitle = stringResource(R.string.settings_lyrics_under_title_sub),
            icon = Icons.Rounded.MusicNote,
            checked = settings.lyricsUnderTitle,
            onChecked = { onSettings(settings.copy(lyricsUnderTitle = it)) },
        )
        PanelDivider()
        ToggleRow(
            title = stringResource(R.string.settings_lyrics_blur),
            subtitle = stringResource(R.string.settings_lyrics_blur_sub),
            icon = Icons.Rounded.BlurOn,
            checked = settings.lyricsFocusBlur,
            onChecked = { onSettings(settings.copy(lyricsFocusBlur = it)) },
        )
        PanelDivider()
        ToggleRow(
            title = stringResource(R.string.settings_lyrics_fade),
            subtitle = stringResource(R.string.settings_lyrics_fade_sub),
            icon = Icons.Rounded.Contrast,
            checked = settings.lyricsDistanceFade,
            onChecked = { onSettings(settings.copy(lyricsDistanceFade = it)) },
        )
        PanelDivider()
        ToggleRow(
            title = stringResource(R.string.settings_lyrics_stagger),
            subtitle = stringResource(R.string.settings_lyrics_stagger_sub),
            icon = Icons.Rounded.SwapVert,
            checked = settings.lyricsStaggeredScroll,
            onChecked = { onSettings(settings.copy(lyricsStaggeredScroll = it)) },
        )
    }
}
