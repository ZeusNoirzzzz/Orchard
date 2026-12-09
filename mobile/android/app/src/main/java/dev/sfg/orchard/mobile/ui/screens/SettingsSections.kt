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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sfg.orchard.connect.BuildConfig
import dev.sfg.orchard.mobile.MobileUpdateMetadata
import dev.sfg.orchard.mobile.UpdateState
import dev.sfg.orchard.mobile.model.OrchardSettings
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

@Composable
internal fun MixingPage(settings: OrchardSettings, onSettings: (OrchardSettings) -> Unit) {
    SectionLabel(stringResource(R.string.settings_section_transitions))
    SettingsPanel(index = 1) { CrossfadeRow(settings, onSettings) }

    SectionLabel(stringResource(R.string.settings_section_non_music), 2)
    SettingsPanel(index = 3) {
        NonMusicSkipRow(settings.nonMusicSkip) { onSettings(settings.copy(nonMusicSkip = it)) }
    }

    SectionLabel(stringResource(R.string.settings_section_ai_music), 4)
    SettingsPanel(index = 5) { SlopSettingsRow(settings, onSettings) }
}

@Composable
internal fun ArtworkPage(settings: OrchardSettings, onSettings: (OrchardSettings) -> Unit) {
    SectionLabel(stringResource(R.string.settings_section_motion))
    SettingsPanel(index = 1) {
        ToggleRow(
            title = stringResource(R.string.settings_animated_artwork),
            subtitle = stringResource(R.string.settings_animated_artwork_sub),
            icon = Icons.Rounded.Image,
            checked = settings.animatedArtwork,
            onChecked = { onSettings(settings.copy(animatedArtwork = it)) },
        )
        PanelDivider()
        ToggleRow(
            title = stringResource(R.string.settings_download_artwork),
            subtitle = stringResource(R.string.settings_download_artwork_sub),
            icon = Icons.Rounded.Download,
            checked = settings.downloadAnimatedArtwork,
            onChecked = { onSettings(settings.copy(downloadAnimatedArtwork = it)) },
        )
    }

    SectionLabel(stringResource(R.string.settings_section_quality), 2)
    SettingsPanel(index = 3) { ArtworkQualityRows(settings, onSettings) }

    SectionLabel(stringResource(R.string.settings_section_sources), 4)
    SettingsPanel(index = 5) { ArtworkSourceOrder(settings, onSettings) }
}

@Composable
internal fun LyricsPage(settings: OrchardSettings, onSettings: (OrchardSettings) -> Unit) {
    LyricsMotionSection(settings, onSettings, labelIndex = 0)
    LyricsProvidersSection(settings, onSettings, labelIndex = 2)
    LyricTranslationSection(settings, onSettings, labelIndex = 4)
}

@Composable
internal fun AboutPage(
    settings: OrchardSettings,
    updateState: UpdateState,
    onSettings: (OrchardSettings) -> Unit,
    onCheckForUpdates: () -> Unit,
    onInstallUpdate: (MobileUpdateMetadata) -> Unit,
    onShowNotes: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(start = 6.dp, top = 20.dp)) {
        Text(
            "SooFye ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
            color = SettingsStyle.Title,
        )
        if (BuildConfig.CODENAME.isNotBlank()) RowSubtitle("\"${BuildConfig.CODENAME}\"")
    }

    SectionLabel(stringResource(R.string.settings_section_updates), 1)
    SettingsPanel(index = 2) {
        val available = (updateState as? UpdateState.Available)?.metadata
        if (available != null) {
            ActionRow(
                title = stringResource(R.string.settings_update_available_version, available.version),
                subtitle = if (available.codename.isNotBlank()) {
                    stringResource(R.string.settings_update_codename_tap, available.codename)
                } else {
                    stringResource(R.string.settings_tap_to_install)
                },
                icon = Icons.Rounded.SystemUpdate,
                onClick = { onInstallUpdate(available) },
            )
            PanelDivider()
            ActionRow(
                title = stringResource(R.string.settings_release_notes),
                subtitle = stringResource(R.string.settings_view_changes, available.version),
                icon = Icons.Rounded.Description,
                onClick = onShowNotes,
            )
        } else {
            ActionRow(
                title = stringResource(R.string.settings_release_notes),
                subtitle = stringResource(updateSubtitle(settings)),
                icon = Icons.Rounded.Description,
                onClick = onShowNotes,
            )
            if (BuildConfig.UPDATER_ENABLED) {
                PanelDivider()
                ActionRow(
                    title = stringResource(R.string.settings_check_updates),
                    subtitle = stringResource(R.string.settings_check_updates_sub),
                    icon = Icons.Rounded.SystemUpdate,
                    onClick = onCheckForUpdates,
                )
            }
        }
        if (BuildConfig.UPDATER_ENABLED) {
            PanelDivider()
            ToggleRow(
                title = stringResource(R.string.settings_beta_channel),
                subtitle = stringResource(R.string.settings_beta_channel_sub),
                icon = Icons.Rounded.Science,
                checked = settings.betaChannelEnabled,
                onChecked = { onSettings(settings.copy(betaChannelEnabled = it)) },
            )
        }
    }

    val uriHandler = LocalUriHandler.current
    // AGPL-3.0 section 13: the build must tell its users where its exact source is.
    SectionLabel(stringResource(R.string.settings_license_section), 3)
    SettingsPanel(index = 4) {
        ActionRow(
            title = stringResource(R.string.settings_source_code),
            subtitle = stringResource(R.string.settings_source_code_sub),
            icon = Icons.Rounded.Code,
            // openUri throws when no app handles the link.
            onClick = { runCatching { uriHandler.openUri(SOOFYE_SOURCE_URL) } },
        )
        PanelDivider()
        ActionRow(
            title = stringResource(R.string.settings_based_on_orchard),
            subtitle = stringResource(R.string.settings_based_on_orchard_sub),
            icon = Icons.Rounded.Gavel,
            onClick = { runCatching { uriHandler.openUri(ORCHARD_UPSTREAM_URL) } },
        )
        PanelDivider()
        ActionRow(
            title = stringResource(R.string.settings_desktop),
            subtitle = stringResource(R.string.settings_desktop_sub),
            icon = Icons.Rounded.Computer,
            onClick = { runCatching { uriHandler.openUri(SOOFYE_DESKTOP_URL) } },
        )
    }
}

internal const val SOOFYE_SOURCE_URL = "https://github.com/ZeusNoirzzzz/Orchard/tree/soofye-android"
internal const val ORCHARD_UPSTREAM_URL = "https://github.com/SFG5453/Orchard"
internal const val SOOFYE_DESKTOP_URL = "https://github.com/ZeusNoirzzzz/Orchard-Spoti"

private fun updateSubtitle(settings: OrchardSettings): Int = when {
    !BuildConfig.UPDATER_ENABLED -> R.string.settings_updates_disabled
    settings.betaChannelEnabled -> R.string.settings_beta_up_to_date
    else -> R.string.settings_up_to_date
}
