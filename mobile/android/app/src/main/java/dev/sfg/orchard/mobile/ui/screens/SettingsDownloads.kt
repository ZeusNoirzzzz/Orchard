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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.SdCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.sfg.orchard.mobile.download.DownloadStore
import dev.sfg.orchard.mobile.model.OrchardSettings
import dev.sfg.orchard.mobile.settings.CacheManager
import dev.sfg.orchard.mobile.ui.theme.CanopyColors
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

/** Toggle for placing new downloads on the SD card; disabled while no card is mounted. */
@Composable
internal fun SdCardDownloadsRow(settings: OrchardSettings, onSettings: (OrchardSettings) -> Unit) {
    val context = LocalContext.current
    val available = remember { DownloadStore.sdCardDownloadDir(context) != null }
    ToggleRow(
        title = stringResource(R.string.settings_sd_card),
        subtitle = if (available) {
            stringResource(R.string.settings_sd_card_sub)
        } else {
            stringResource(R.string.settings_sd_card_missing)
        },
        icon = Icons.Rounded.SdCard,
        checked = settings.downloadToSdCard && available,
        onChecked = { onSettings(settings.copy(downloadToSdCard = it)) },
        enabled = available,
    )
}

/** Deletes every offline track and its saved motion cover after a confirmation. */
@Composable
internal fun DeleteDownloadsRow(downloadedBytes: Long, onDelete: () -> Unit) {
    var showConfirmDialog by remember { mutableStateOf(false) }
    val formattedSize = remember(downloadedBytes) { CacheManager.formatStorageSize(downloadedBytes) }

    SettingsRow(
        title = stringResource(R.string.settings_delete_downloads),
        subtitle = stringResource(R.string.settings_delete_downloads_sub, formattedSize),
        icon = Icons.Rounded.DeleteForever,
        titleColor = CanopyColors.Danger,
        iconTint = CanopyColors.Danger,
        modifier = Modifier.clickable { showConfirmDialog = true },
    )

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = {
                Text(stringResource(R.string.settings_delete_downloads_confirm), color = CanopyColors.Text, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(R.string.settings_delete_downloads_frees, formattedSize),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CanopyColors.Text,
                    )
                    Text(
                        stringResource(R.string.settings_delete_downloads_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = CanopyColors.Muted,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDialog = false
                        onDelete()
                    },
                ) {
                    Text(stringResource(R.string.common_delete), color = CanopyColors.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text(stringResource(R.string.common_cancel), color = CanopyColors.Muted)
                }
            },
            containerColor = CanopyColors.Frost,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.border(1.dp, CanopyColors.FrostRim, RoundedCornerShape(16.dp)),
        )
    }
}
