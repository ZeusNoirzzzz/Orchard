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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.sfg.orchard.mobile.model.OrchardSettings
import dev.sfg.orchard.mobile.playback.slop.SlopAction
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

@Composable
internal fun SlopSettingsRow(settings: OrchardSettings, onSettings: (OrchardSettings) -> Unit) {
    Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            RowIcon(Icons.Rounded.AutoAwesome)
            Column {
                RowTitle(stringResource(R.string.settings_ai_music))
                RowSubtitle(stringResource(R.string.settings_ai_music_sub))
            }
        }
        Spacer(Modifier.height(14.dp))
        SettingsSegmented(
            options = listOf(SlopAction.OFF to stringResource(R.string.common_off), SlopAction.MARK to stringResource(R.string.settings_ai_mark),
                SlopAction.SKIP to stringResource(R.string.settings_ai_skip), SlopAction.REMOVE to stringResource(R.string.common_remove)),
            selected = settings.slopAction,
            onSelect = { onSettings(settings.copy(slopAction = it)) },
        )
        Spacer(Modifier.height(8.dp))
        RowSubtitle(when (settings.slopAction) {
            SlopAction.OFF -> stringResource(R.string.settings_ai_off_sub)
            SlopAction.MARK -> stringResource(R.string.settings_ai_mark_sub)
            SlopAction.SKIP -> stringResource(R.string.settings_ai_skip_sub)
            SlopAction.REMOVE -> stringResource(R.string.settings_ai_remove_sub)
        })
    }
    PanelDivider()
    ToggleRow(
        title = stringResource(R.string.settings_ai_audio_scan),
        subtitle = stringResource(R.string.settings_ai_audio_scan_sub),
        icon = Icons.Rounded.GraphicEq,
        checked = settings.slopAudioScan,
        enabled = settings.slopAction != SlopAction.OFF,
        onChecked = { onSettings(settings.copy(slopAudioScan = it)) },
    )
}
