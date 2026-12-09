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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Translate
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.sfg.orchard.connect.R
import dev.sfg.orchard.mobile.app.AppLanguage
import dev.sfg.orchard.mobile.support.findActivity
import dev.sfg.orchard.mobile.ui.theme.CanopyColors

/** In-app language: Español (default) or English. The screen is rebuilt in the new language. */
@Composable
internal fun LanguageRow() {
    val context = LocalContext.current
    val current = remember { AppLanguage.current(context) }
    var open by remember { mutableStateOf(false) }
    val choices = listOf(
        AppLanguage.SPANISH to stringResource(R.string.settings_language_spanish),
        AppLanguage.ENGLISH to stringResource(R.string.settings_language_english),
    )
    ActionRow(
        title = stringResource(R.string.settings_language_title),
        subtitle = stringResource(R.string.settings_language_subtitle),
        icon = Icons.Rounded.Translate,
        value = choices.first { it.first == current }.second,
        onClick = { open = true },
    )
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        title = { Text(stringResource(R.string.settings_language_title)) },
        text = {
            Column {
                choices.forEach { (language, name) ->
                    TextButton(
                        onClick = {
                            open = false
                            if (language != current) {
                                AppLanguage.set(context, language)
                                context.findActivity()?.recreate()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (language == current) "✓ $name" else name)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.common_close)) } },
        containerColor = CanopyColors.Frost,
        modifier = Modifier.border(1.dp, CanopyColors.FrostRim, AlertDialogDefaults.shape),
    )
}
