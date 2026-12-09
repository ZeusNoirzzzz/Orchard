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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sfg.orchard.mobile.lastfm.LastfmState
import dev.sfg.orchard.mobile.ui.theme.CanopyColors
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

@Composable
fun LastfmSettingsCard(
    state: LastfmState,
    onConnect: () -> Unit,
    onComplete: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(color = Color.Transparent, shape = shape, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text(
                lastfmSubtitle(state),
                style = MaterialTheme.typography.bodyMedium,
                color = if (state is LastfmState.Error) CanopyColors.Danger else CanopyColors.Muted,
            )

            Spacer(Modifier.height(12.dp))
            when (state) {
                LastfmState.SignedOut,
                is LastfmState.Error -> IntegrationAction(stringResource(R.string.settings_lastfm_connect), onClick = onConnect)
                LastfmState.Connecting -> IntegrationAction(stringResource(R.string.common_connecting), onClick = {})
                is LastfmState.Pending ->
                    IntegrationAction(stringResource(R.string.settings_lastfm_finish), onClick = onComplete)
                is LastfmState.Connected ->
                    IntegrationAction(stringResource(R.string.settings_lastfm_sign_out), destructive = true, onClick = onDisconnect)
            }
        }
    }
}

@Composable
private fun lastfmSubtitle(state: LastfmState): String =
    when (state) {
        LastfmState.SignedOut -> stringResource(R.string.settings_connection_lastfm_sub)
        LastfmState.Connecting -> stringResource(R.string.settings_lastfm_starting)
        is LastfmState.Pending -> stringResource(R.string.settings_lastfm_approve_here)
        is LastfmState.Connected -> stringResource(R.string.settings_connected_as, state.user)
        is LastfmState.Error -> state.message
    }
