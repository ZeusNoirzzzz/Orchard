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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sfg.orchard.connect.BuildConfig
import dev.sfg.orchard.mobile.applemusic.AppleMusicAuth
import dev.sfg.orchard.mobile.auth.OrchardAccountService
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

/** SooFye only offers YouTube Music, so Apple-only options stay hidden even after an old sign-in. */
@Composable
internal fun appleMusicConnectionStatus(): ConnectionStatus =
    ConnectionStatus(false, stringResource(ConnectionService.AppleMusic.blurbRes))

@Composable
internal fun AppleMusicSettingsCard(onConnect: () -> Unit) {
    val context = LocalContext.current
    val auth = remember(context) { AppleMusicAuth.get(context) }
    val state by auth.state.collectAsStateWithLifecycle()
    val account = remember(context) { OrchardAccountService.get(context) }
    val accountState by account.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (BuildConfig.APPLE_MUSIC_LOGO) AppleMusicLogo(Modifier.size(44.dp))
            Text(stringResource(R.string.settings_connection_apple_music), style = MaterialTheme.typography.titleMedium, color = SettingsStyle.Title)
        }
        Text(
            if (state.connected) stringResource(R.string.settings_apple_music_connected)
            else stringResource(R.string.settings_apple_music_sign_in_sub),
            style = MaterialTheme.typography.bodyMedium, color = SettingsStyle.Description,
        )
        if (state.error.isNotBlank()) {
            Text(state.error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        when {
            state.connected -> IntegrationAction(stringResource(R.string.settings_disconnect), destructive = true, onClick = auth::disconnect)
            // The worker only issues developer tokens to Orchard sessions.
            !accountState.signedIn -> Text(
                stringResource(R.string.settings_apple_music_orchard_first),
                style = MaterialTheme.typography.bodySmall, color = SettingsStyle.Description,
            )
            else -> IntegrationAction(stringResource(R.string.login_apple_music_title), onClick = onConnect)
        }
    }
}
