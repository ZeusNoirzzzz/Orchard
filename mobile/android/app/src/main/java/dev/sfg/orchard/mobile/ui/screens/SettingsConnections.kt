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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sfg.orchard.connect.BuildConfig
import dev.sfg.orchard.mobile.discord.DiscordPresenceStatus
import dev.sfg.orchard.mobile.lastfm.LastfmState
import dev.sfg.orchard.mobile.listenbrainz.ListenBrainzState
import dev.sfg.orchard.mobile.model.OrchardSettings
import dev.sfg.orchard.mobile.qobuz.QobuzQuality
import dev.sfg.orchard.mobile.qobuz.QobuzStatus
import dev.sfg.orchard.mobile.ui.glass.GlassTone
import dev.sfg.orchard.mobile.ui.glass.glassPane
import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

/** Services listed under Connections; each opens its own detail page. */
internal enum class ConnectionService(@StringRes val titleRes: Int, @StringRes val blurbRes: Int) {
    Discord(R.string.settings_connection_discord, R.string.settings_connection_discord_sub),
    Lastfm(R.string.settings_connection_lastfm, R.string.settings_connection_lastfm_sub),
    ListenBrainz(R.string.settings_connection_listenbrainz, R.string.settings_connection_listenbrainz_sub),
    Spotify(R.string.settings_connection_spotify, R.string.settings_connection_spotify_sub),
    Qobuz(R.string.settings_connection_qobuz, R.string.settings_connection_qobuz_sub),
    AppleMusic(R.string.settings_connection_apple_music, R.string.settings_connection_apple_music_sub),
    Orchard(R.string.settings_connection_orchard, R.string.settings_connection_orchard_sub),
}

/** One-line state for a service; [summary] doubles as the row subtitle. */
internal data class ConnectionStatus(val connected: Boolean, val summary: String)

@Composable
internal fun connectionStatuses(
    settings: OrchardSettings,
    discordStatus: DiscordPresenceStatus,
    lastfmState: LastfmState,
    listenBrainzState: ListenBrainzState,
    qobuzStatus: QobuzStatus,
    orchardEmail: String,
    appleMusicStatus: ConnectionStatus,
): Map<ConnectionService, ConnectionStatus> = mapOf(
    ConnectionService.Discord to when {
        !settings.discordPresenceEnabled -> ConnectionStatus(false, stringResource(R.string.settings_discord_presence_off))
        discordStatus is DiscordPresenceStatus.Sharing -> ConnectionStatus(true, stringResource(R.string.settings_discord_sharing))
        discordStatus is DiscordPresenceStatus.Ready -> ConnectionStatus(true, stringResource(R.string.settings_discord_ready))
        discordStatus is DiscordPresenceStatus.Error -> ConnectionStatus(false, discordStatus.message)
        else -> ConnectionStatus(false, stringResource(R.string.settings_discord_not_installed))
    },
    ConnectionService.Lastfm to when (lastfmState) {
        is LastfmState.Connected -> ConnectionStatus(true, stringResource(R.string.settings_lastfm_scrobbling))
        LastfmState.Connecting -> ConnectionStatus(false, stringResource(R.string.settings_lastfm_starting))
        is LastfmState.Pending -> ConnectionStatus(false, stringResource(R.string.settings_lastfm_approve))
        is LastfmState.Error -> ConnectionStatus(false, lastfmState.message)
        LastfmState.SignedOut -> ConnectionStatus(false, stringResource(ConnectionService.Lastfm.blurbRes))
    },
    ConnectionService.ListenBrainz to when (listenBrainzState) {
        is ListenBrainzState.Connected -> ConnectionStatus(true, stringResource(R.string.settings_connected_as, listenBrainzState.user))
        ListenBrainzState.Validating -> ConnectionStatus(false, stringResource(R.string.settings_checking_token))
        is ListenBrainzState.Error -> ConnectionStatus(false, listenBrainzState.message)
        ListenBrainzState.SignedOut -> ConnectionStatus(false, stringResource(ConnectionService.ListenBrainz.blurbRes))
    },
    ConnectionService.Spotify to if (settings.spotifySpdc.isNotBlank()) {
        ConnectionStatus(true, if (settings.spotifyCanvasEnabled) stringResource(R.string.settings_spotify_canvas_on) else stringResource(R.string.settings_spotify_canvas_off))
    } else {
        ConnectionStatus(false, stringResource(ConnectionService.Spotify.blurbRes))
    },
    ConnectionService.Qobuz to if (qobuzStatus.isConnected) {
        ConnectionStatus(true, stringResource(if (qobuzStatus.enabled) qobuzStatus.quality.labelRes else R.string.common_disabled))
    } else {
        ConnectionStatus(false, stringResource(ConnectionService.Qobuz.blurbRes))
    },
    ConnectionService.Orchard to if (orchardEmail.isNotBlank()) {
        ConnectionStatus(true, stringResource(R.string.settings_signed_in_as, orchardEmail))
    } else {
        ConnectionStatus(false, stringResource(ConnectionService.Orchard.blurbRes))
    },
    ConnectionService.AppleMusic to appleMusicStatus,
)

/** Connected services first, the rest under Available with a Connect hint. */
@Composable
internal fun ConnectionsList(
    statuses: Map<ConnectionService, ConnectionStatus>,
    onOpen: (ConnectionService) -> Unit,
) {
    // SooFye only offers YouTube Music, so Apple Music is never listed.
    val (connected, available) = ConnectionService.entries
        .filter { it != ConnectionService.AppleMusic }
        .partition { statuses[it]?.connected == true }
    if (connected.isNotEmpty()) {
        SectionLabel(stringResource(R.string.settings_section_connected))
        SettingsPanel(index = 1) {
            connected.forEachIndexed { index, service ->
                if (index > 0) PanelDivider()
                ConnectionRow(service, statuses.getValue(service), onOpen)
            }
        }
    }
    if (available.isNotEmpty()) {
        SectionLabel(stringResource(R.string.settings_section_available), 2)
        SettingsPanel(index = 3) {
            available.forEachIndexed { index, service ->
                if (index > 0) PanelDivider()
                ConnectionRow(service, statuses.getValue(service), onOpen)
            }
        }
    }
}

@Composable
private fun ConnectionRow(
    service: ConnectionService,
    status: ConnectionStatus,
    onOpen: (ConnectionService) -> Unit,
) {
    SettingsRow(
        title = stringResource(service.titleRes),
        subtitle = status.summary,
        leading = if (service == ConnectionService.AppleMusic && BuildConfig.APPLE_MUSIC_LOGO) {
            { AppleMusicLogo(Modifier.size(36.dp)) }
        } else null,
        modifier = Modifier.clickable { onOpen(service) },
    ) {
        if (status.connected) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = SettingsStyle.Chevron,
            )
        } else {
            // Display-only: the whole row opens the detail page.
            Surface(
                shape = CircleShape,
                color = SettingsStyle.ButtonFill,
                border = BorderStroke(1.dp, SettingsStyle.ButtonBorder),
            ) {
                Text(
                    stringResource(R.string.common_connect),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = SettingsStyle.Title,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}

/** Status pill shown under a detail page title. */
@Composable
internal fun ConnectionChip(status: ConnectionStatus, modifier: Modifier = Modifier) {
    val lit = status.connected
    Surface(
        shape = CircleShape,
        color = if (lit) SettingsStyle.Sage.copy(alpha = 0.18f) else Color.Transparent,
        border = BorderStroke(1.dp, if (lit) SettingsStyle.Sage.copy(alpha = 0.3f) else SettingsStyle.ButtonBorder),
        modifier = modifier.then(if (lit) Modifier else Modifier.glassPane(CircleShape, GlassTone.CONTROL)),
    ) {
        Box(Modifier.defaultMinSize(minHeight = 28.dp).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(
                stringResource(if (lit) R.string.settings_chip_connected else R.string.settings_chip_not_connected),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                color = if (lit) SettingsStyle.SageSoft else SettingsStyle.Description,
            )
        }
    }
}

/** Detail body: the service's own card inside one panel. */
@Composable
internal fun ConnectionDetail(
    service: ConnectionService,
    settings: OrchardSettings,
    discordStatus: DiscordPresenceStatus,
    lastfmState: LastfmState,
    listenBrainzState: ListenBrainzState,
    qobuzStatus: QobuzStatus,
    onSettings: (OrchardSettings) -> Unit,
    onConnectLastfm: () -> Unit,
    onCompleteLastfm: () -> Unit,
    onDisconnectLastfm: () -> Unit,
    onConnectListenBrainz: (String) -> Unit,
    onDisconnectListenBrainz: () -> Unit,
    onConnectSpotify: () -> Unit,
    onConnectQobuz: () -> Unit,
    onConnectAppleMusic: () -> Unit,
    onDisconnectQobuz: () -> Unit,
    onQobuzEnabledChange: (Boolean) -> Unit,
    onQobuzQualityChange: (QobuzQuality) -> Unit,
) {
    Column(Modifier.padding(top = 8.dp)) {
        SettingsPanel(index = 1) {
            when (service) {
                ConnectionService.Discord -> DiscordSettingsCard(
                    settings = settings,
                    discordStatus = discordStatus,
                    onSettings = onSettings,
                )
                ConnectionService.Lastfm -> LastfmSettingsCard(
                    state = lastfmState,
                    onConnect = onConnectLastfm,
                    onComplete = onCompleteLastfm,
                    onDisconnect = onDisconnectLastfm,
                )
                ConnectionService.ListenBrainz -> ListenBrainzSettingsCard(
                    state = listenBrainzState,
                    onConnect = onConnectListenBrainz,
                    onDisconnect = onDisconnectListenBrainz,
                )
                ConnectionService.Spotify -> SpotifySettingsCard(
                    settings = settings,
                    onSettings = onSettings,
                    onConnectSpotify = onConnectSpotify,
                )
                ConnectionService.Qobuz -> QobuzSettingsCard(
                    status = qobuzStatus,
                    onConnect = onConnectQobuz,
                    onDisconnect = onDisconnectQobuz,
                    onEnabledChange = onQobuzEnabledChange,
                    onQualityChange = onQobuzQualityChange,
                )
                ConnectionService.Orchard -> OrchardAccountSettingsCard()
                ConnectionService.AppleMusic -> AppleMusicSettingsCard(onConnect = onConnectAppleMusic)
            }
        }
    }
}
