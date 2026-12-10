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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sfg.orchard.mobile.OrchardGraph
import dev.sfg.orchard.mobile.lyrics.translation.TranslationNative
import dev.sfg.orchard.mobile.lyrics.translation.lyricLanguageName
import dev.sfg.orchard.mobile.model.LyricTranslationQuality
import dev.sfg.orchard.mobile.model.LyricTranslationProvider
import dev.sfg.orchard.mobile.model.LyricTranslationLanguage
import dev.sfg.orchard.mobile.model.OrchardSettings
import dev.sfg.orchard.mobile.ui.theme.CanopyColors
import kotlinx.coroutines.delay
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

/** Lyric translation source, API credentials, and the models already on this phone. */
@Composable
internal fun LyricTranslationSection(
    settings: OrchardSettings,
    onSettings: (OrchardSettings) -> Unit,
    labelIndex: Int,
) {
    val account by dev.sfg.orchard.mobile.auth.OrchardAccountService.get(LocalContext.current).state.collectAsStateWithLifecycle()
    val translator = OrchardGraph.from(LocalContext.current).lyricTranslation
    val installed by translator.installed.collectAsStateWithLifecycle()
    val apiKeys by translator.apiKeyState.collectAsStateWithLifecycle()
    val quota by translator.accountQuota.collectAsStateWithLifecycle()
    val provider = settings.lyricTranslationProvider
    LaunchedEffect(provider, account.email, account.deviceId) {
        if (provider == LyricTranslationProvider.ORCHARD && account.signedIn) {
            while (true) {
                translator.refreshAccountQuota()
                delay(60_000)
            }
        }
    }
    var languageMenu by remember { mutableStateOf(false) }
    val languages = if (provider == LyricTranslationProvider.LOCAL) listOf(LyricTranslationLanguage.ENGLISH)
        else LyricTranslationLanguage.entries
    var sourceDialog by remember { mutableStateOf(false) }
    var modelDraft by remember(provider, settings.lyricTranslationModels[provider.key]) {
        mutableStateOf(settings.lyricTranslationModels[provider.key].orEmpty())
    }
    var endpointDraft by remember(settings.lyricTranslationEndpoint) { mutableStateOf(settings.lyricTranslationEndpoint) }
    var keyDraft by remember(provider) { mutableStateOf("") }

    SectionLabel(stringResource(R.string.settings_section_lyrics), labelIndex)
    SettingsPanel(index = labelIndex + 1) {
        SettingsRow(
            title = stringResource(R.string.settings_translate_to),
            subtitle = if (provider == LyricTranslationProvider.LOCAL)
                stringResource(R.string.settings_translate_local_sub)
            else if (provider == LyricTranslationProvider.ORCHARD)
                stringResource(
                    R.string.settings_translate_orchard_sub,
                    quota?.description(LocalContext.current) ?: stringResource(R.string.settings_translate_allowance_unavailable),
                )
            else stringResource(R.string.settings_translate_api_sub, stringResource(provider.labelRes)),
        ) {
            Box {
                val label = if (!settings.translateLyrics) stringResource(R.string.common_off) else
                    stringResource((if (provider == LyricTranslationProvider.LOCAL) LyricTranslationLanguage.ENGLISH else settings.lyricTranslationLanguage).displayRes)
                SettingsPill("$label ▾", onClick = { languageMenu = true })
                DropdownMenu(
                    expanded = languageMenu,
                    onDismissRequest = { languageMenu = false },
                    containerColor = CanopyColors.Frost,
                    border = BorderStroke(1.dp, CanopyColors.FrostRim),
                ) {
                    DropdownMenuItem(text = { Text(stringResource(R.string.common_off)) }, onClick = {
                        onSettings(settings.copy(translateLyrics = false))
                        languageMenu = false
                    })
                    languages.forEach { language ->
                        DropdownMenuItem(text = { Text(stringResource(language.displayRes)) }, onClick = {
                            onSettings(settings.copy(translateLyrics = true, lyricTranslationLanguage = language))
                            languageMenu = false
                        })
                    }
                }
            }
        }
        PanelDivider()
        SettingsRow(
            title = stringResource(R.string.settings_translation_source),
            subtitle = stringResource(R.string.settings_translation_source_sub),
        ) {
            SettingsPill(
                if (provider == LyricTranslationProvider.ORCHARD && !account.signedIn) stringResource(R.string.settings_translation_choose_source)
                else stringResource(provider.labelRes),
                onClick = { sourceDialog = true },
            )
        }
        if (provider != LyricTranslationProvider.LOCAL && provider != LyricTranslationProvider.ORCHARD) {
            PanelDivider()
            Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                RowTitle(stringResource(R.string.settings_translation_model_id))
                RowSubtitle(stringResource(R.string.settings_translation_model_sub, stringResource(provider.labelRes)))
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = modelDraft, onValueChange = { modelDraft = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.settings_translation_model_id)) }, singleLine = true,
                )
                Spacer(Modifier.height(10.dp))
                SettingsPill(stringResource(R.string.settings_translation_save_model), onClick = {
                    onSettings(settings.copy(lyricTranslationModels = settings.lyricTranslationModels +
                        (provider.key to modelDraft.trim())))
                })
            }
            if (provider == LyricTranslationProvider.CUSTOM) {
                PanelDivider()
                Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                    RowTitle(stringResource(R.string.settings_translation_api_url))
                    RowSubtitle(stringResource(R.string.settings_translation_api_url_sub))
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = endpointDraft, onValueChange = { endpointDraft = it },
                        modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.settings_translation_api_url_example)) },
                        singleLine = true,
                    )
                    Spacer(Modifier.height(10.dp))
                    SettingsPill(stringResource(R.string.settings_translation_save_url), onClick = {
                        onSettings(settings.copy(lyricTranslationEndpoint = endpointDraft.trim()))
                    })
                }
            }
            PanelDivider()
            Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                RowTitle(stringResource(R.string.settings_translation_api_key))
                RowSubtitle(if (apiKeys.has(provider)) stringResource(R.string.settings_translation_key_saved)
                    else if (provider == LyricTranslationProvider.CUSTOM) stringResource(R.string.settings_translation_key_optional)
                    else stringResource(R.string.settings_translation_key_required, stringResource(provider.labelRes)))
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = keyDraft, onValueChange = { keyDraft = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (apiKeys.has(provider)) stringResource(R.string.settings_translation_replace_key) else stringResource(R.string.settings_translation_paste_key)) },
                    singleLine = true, visualTransformation = PasswordVisualTransformation(),
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (keyDraft.isNotBlank()) SettingsPill(stringResource(R.string.settings_translation_save_key), onClick = {
                        translator.saveApiKey(provider, keyDraft)
                        keyDraft = ""
                    })
                    if (apiKeys.has(provider)) SettingsPill(stringResource(R.string.settings_translation_remove_key), destructive = true,
                        onClick = { translator.removeApiKey(provider) })
                }
                if (apiKeys.message.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    RowSubtitle(apiKeys.message)
                }
            }
        }
        if (provider == LyricTranslationProvider.LOCAL && TranslationNative.available) {
            PanelDivider()
            Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    RowIcon(Icons.Rounded.Tune)
                    Column {
                        RowTitle(stringResource(R.string.settings_translation_quality))
                        RowSubtitle(
                            when (settings.lyricTranslationQuality) {
                                LyricTranslationQuality.STANDARD -> stringResource(R.string.settings_translation_standard_sub)
                                LyricTranslationQuality.HIGH -> stringResource(R.string.settings_translation_high_sub)
                            },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                SettingsSegmented(
                    options = listOf(LyricTranslationQuality.STANDARD to stringResource(R.string.settings_translation_standard), LyricTranslationQuality.HIGH to stringResource(R.string.settings_translation_high)),
                    selected = settings.lyricTranslationQuality,
                    onSelect = { onSettings(settings.copy(lyricTranslationQuality = it)) },
                )
            }
            installed.forEach { pack ->
                PanelDivider()
                val locale = LocalConfiguration.current.locales[0]
                // A row title, so "Coreano" here while status lines say "modelo de coreano".
                val name = lyricLanguageName(pack.source, pack.name, locale).replaceFirstChar { it.titlecase(locale) }
                SettingsRow(
                    title = if (pack.quality == "high") stringResource(R.string.settings_translation_pack_high, name) else name,
                    subtitle = "%.0f MB · %s".format(pack.bytes / 1e6, pack.credit),
                ) {
                    SettingsPill(label = stringResource(R.string.common_remove), destructive = true, onClick = { translator.remove(pack) })
                }
            }
        }
    }
    if (sourceDialog) AlertDialog(
        onDismissRequest = { sourceDialog = false },
        title = { Text(stringResource(R.string.settings_translation_source)) },
        text = {
            Column {
                LyricTranslationProvider.entries.filter { it != LyricTranslationProvider.ORCHARD || account.signedIn }.forEach { choice ->
                    TextButton(onClick = {
                        onSettings(settings.copy(lyricTranslationProvider = choice))
                        sourceDialog = false
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(choice.labelRes)) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { sourceDialog = false }) { Text(stringResource(R.string.common_close)) } },
        containerColor = CanopyColors.Frost,
        modifier = Modifier.border(1.dp, CanopyColors.FrostRim, AlertDialogDefaults.shape),
    )
}
