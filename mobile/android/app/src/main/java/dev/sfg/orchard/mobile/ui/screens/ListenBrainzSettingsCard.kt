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
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sfg.orchard.mobile.listenbrainz.ListenBrainzState
import dev.sfg.orchard.mobile.ui.theme.CanopyColors
import dev.sfg.orchard.mobile.ui.theme.LocalAccent
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

@Composable
fun ListenBrainzSettingsCard(
    state: ListenBrainzState,
    onConnect: (String) -> Unit,
    onDisconnect: () -> Unit,
) {
    var showTokenDialog by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(20.dp)
    Surface(color = Color.Transparent, shape = shape, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text(
                listenBrainzSubtitle(state),
                style = MaterialTheme.typography.bodyMedium,
                color = if (state is ListenBrainzState.Error) CanopyColors.Danger else CanopyColors.Muted,
            )

            Spacer(Modifier.height(12.dp))
            when (state) {
                ListenBrainzState.SignedOut,
                is ListenBrainzState.Error ->
                    IntegrationAction(stringResource(R.string.settings_listenbrainz_connect), onClick = { showTokenDialog = true })
                ListenBrainzState.Validating -> IntegrationAction(stringResource(R.string.settings_listenbrainz_validating), onClick = {})
                is ListenBrainzState.Connected ->
                    IntegrationAction(stringResource(R.string.settings_listenbrainz_sign_out), destructive = true, onClick = onDisconnect)
            }
        }
    }

    if (showTokenDialog) {
        var token by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showTokenDialog = false },
            title = { Text(stringResource(R.string.settings_listenbrainz_token), color = CanopyColors.Text) },
            text = {
                Column {
                    Text(
                        stringResource(R.string.settings_listenbrainz_token_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = CanopyColors.Muted,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = token.isNotBlank(),
                    onClick = {
                        onConnect(token)
                        showTokenDialog = false
                    },
                ) {
                    Text(stringResource(R.string.common_connect), color = LocalAccent.current)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTokenDialog = false }) {
                    Text(stringResource(R.string.common_cancel), color = CanopyColors.Muted)
                }
            },
            containerColor = CanopyColors.Frost,
            modifier = Modifier.border(1.dp, CanopyColors.FrostRim, AlertDialogDefaults.shape),
        )
    }
}

@Composable
private fun listenBrainzSubtitle(state: ListenBrainzState): String =
    when (state) {
        ListenBrainzState.SignedOut -> stringResource(R.string.settings_listenbrainz_sub)
        ListenBrainzState.Validating -> stringResource(R.string.settings_checking_token)
        is ListenBrainzState.Connected -> stringResource(R.string.settings_connected_as, state.user)
        is ListenBrainzState.Error -> state.message
    }
