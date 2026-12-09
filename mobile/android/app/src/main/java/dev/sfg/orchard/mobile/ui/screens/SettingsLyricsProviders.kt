/*
 * Copyright (C) 2026 SFG545
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */

package dev.sfg.orchard.mobile.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.sfg.orchard.mobile.model.OrchardSettings
import dev.sfg.orchard.mobile.model.normalizeLyricsProviders
import dev.sfg.orchard.mobile.model.visibleLyricsProviders
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

@Composable
internal fun LyricsProvidersSection(
    settings: OrchardSettings,
    onSettings: (OrchardSettings) -> Unit,
    labelIndex: Int,
) {
    val saved = normalizeLyricsProviders(settings.lyricsProviders)
    val appleConnected = appleMusicConnectionStatus().connected
    val providers = visibleLyricsProviders(saved, appleConnected)
    fun move(index: Int, destination: Int) {
        if (destination !in providers.indices) return
        val from = saved.indexOf(providers[index])
        val to = saved.indexOf(providers[destination])
        val reordered = saved.toMutableList().apply { add(to, removeAt(from)) }
        onSettings(settings.copy(lyricsProviders = reordered))
    }

    SectionLabel(stringResource(R.string.settings_lyrics_providers), labelIndex)
    SettingsPanel(index = labelIndex + 1) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            RowSubtitle(stringResource(R.string.settings_lyrics_providers_sub))
        }
        providers.forEachIndexed { index, config ->
            val enableLabel = stringResource(R.string.settings_lyrics_provider_enable, config.provider.label)
            PanelDivider()
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    RowTitle(config.provider.label)
                    RowSubtitle(if (config.enabled) stringResource(R.string.settings_lyrics_priority, index + 1) else stringResource(R.string.common_disabled))
                }
                IconButton(onClick = { move(index, index - 1) }, enabled = index > 0) {
                    Icon(Icons.Rounded.ArrowUpward, stringResource(R.string.common_move_up, config.provider.label), tint = SettingsStyle.Description)
                }
                IconButton(onClick = { move(index, index + 1) }, enabled = index < providers.lastIndex) {
                    Icon(Icons.Rounded.ArrowDownward, stringResource(R.string.common_move_down, config.provider.label), tint = SettingsStyle.Description)
                }
                SettingsSwitch(
                    checked = config.enabled,
                    onCheckedChange = { enabled ->
                        onSettings(settings.copy(lyricsProviders = saved.toMutableList().apply {
                            set(saved.indexOf(config), config.copy(enabled = enabled))
                        }))
                    },
                    modifier = Modifier.semantics { contentDescription = enableLabel },
                )
            }
        }
    }
}
