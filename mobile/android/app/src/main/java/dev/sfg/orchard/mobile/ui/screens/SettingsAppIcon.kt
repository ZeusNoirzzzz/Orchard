/*
 * Copyright (C) 2026 SFG545
 * Copyright (C) 2026 SooFye contributors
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

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sfg.orchard.mobile.app.AppIcon
import dev.sfg.orchard.mobile.ui.theme.CanopyColors
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

/** Launcher icon: Vidrio (default) or the original Vinilo. */
@Composable
internal fun AppIconRow() {
    val context = LocalContext.current
    var vidrio by remember { mutableStateOf(AppIcon.isVidrio(context)) }
    var open by remember { mutableStateOf(false) }
    ActionRow(
        title = stringResource(R.string.icon_title),
        subtitle = stringResource(R.string.icon_subtitle),
        icon = Icons.Rounded.Album,
        value = stringResource(if (vidrio) R.string.icon_glass else R.string.icon_vinyl),
        onClick = { open = true },
    )
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        title = { Text(stringResource(R.string.icon_title)) },
        text = {
            Column {
                listOf(true to stringResource(R.string.icon_glass), false to stringResource(R.string.icon_vinyl)).forEach { (choice, name) ->
                    TextButton(
                        onClick = {
                            if (choice != vidrio) {
                                AppIcon.setVidrio(context, choice)
                                vidrio = choice
                            }
                            open = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (choice == vidrio) "✓ $name" else name)
                    }
                }
                // Android removes a task started from a launcher entry once that entry is disabled.
                Text(
                    stringResource(R.string.icon_restart_note),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.common_close)) } },
        containerColor = CanopyColors.Frost,
        modifier = Modifier.border(1.dp, CanopyColors.FrostRim, AlertDialogDefaults.shape),
    )
}
