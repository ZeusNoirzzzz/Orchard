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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import dev.sfg.orchard.mobile.auth.AuthState
import dev.sfg.orchard.mobile.model.OrchardSettings
import dev.sfg.orchard.mobile.model.LocalQobuzLinked
import dev.sfg.orchard.mobile.model.visibleAudioQuality
import dev.sfg.orchard.mobile.ui.glass.GlassTone
import dev.sfg.orchard.mobile.ui.glass.glassPane
import dev.sfg.orchard.mobile.ui.theme.CanopyColors
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import dev.sfg.orchard.connect.R

/** Live values the category rows summarise. Built once by the screen so the hub stays dumb. */
internal data class SettingsSummaries(
    val connectedCount: Int,
    val storage: String,
    val about: String,
)

@Composable
private fun PageRow(page: SettingsPage, subtitle: String, onOpen: (SettingsPage) -> Unit, value: String? = null) {
    ActionRow(title = stringResource(page.titleRes), subtitle = subtitle, icon = page.icon, value = value, onClick = { onOpen(page) })
}

/** Top level of settings: search, account and grouped page rows. */
@Composable
internal fun SettingsHub(
    settings: OrchardSettings,
    auth: AuthState,
    summaries: SettingsSummaries,
    onSettings: (OrchardSettings) -> Unit,
    onOpen: (SettingsPage) -> Unit,
    onSignIn: () -> Unit,
    onSwitchAccount: () -> Unit,
    onSignOut: () -> Unit,
    onWelcome: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    SettingsSearchField(query) { query = it }

    if (query.isNotBlank()) {
        // Hub entries (Language) are on this page: clearing the search shows them.
        SearchResults(query) { page -> if (page == SettingsPage.Home) query = "" else onOpen(page) }
        return
    }

    Column(Modifier.padding(top = 16.dp)) { AccountCard(auth, onSignIn, onSwitchAccount, onSignOut) }

    val quality = visibleAudioQuality(settings.audioQuality, appleAtmosQualityAvailable(settings), LocalQobuzLinked.current).label
    SectionLabel(stringResource(R.string.settings_hub_listening), 4)
    SettingsPanel(index = 5) {
        PageRow(
            SettingsPage.Playback,
            stringResource(
                if (settings.equalizerConfig.enabled) R.string.settings_hub_playback_eq_on else R.string.settings_hub_playback_eq_off,
                quality,
            ),
            onOpen,
        )
        PanelDivider()
        PageRow(SettingsPage.Mixing, if (settings.crossfadeEnabled) stringResource(R.string.settings_hub_crossfade_on) else stringResource(R.string.settings_hub_crossfade_off), onOpen)
    }

    SectionLabel(stringResource(R.string.settings_hub_look_and_feel), 6)
    SettingsPanel(index = 7) {
        PageRow(SettingsPage.Appearance, if (settings.useSystemColors) stringResource(R.string.settings_colours_system) else stringResource(R.string.settings_colours_soofye), onOpen)
        PanelDivider()
        PageRow(SettingsPage.Artwork, if (settings.animatedArtwork) stringResource(R.string.settings_hub_artwork_animated) else stringResource(R.string.settings_hub_artwork_still), onOpen)
        PanelDivider()
        PageRow(SettingsPage.Lyrics, stringResource(R.string.settings_page_lyrics_blurb), onOpen)
    }

    SectionLabel(stringResource(R.string.settings_hub_app), 8)
    SettingsPanel(index = 9) {
        PageRow(
            SettingsPage.Connections,
            stringResource(R.string.settings_hub_connections_summary),
            onOpen,
            summaries.connectedCount.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.settings_hub_connected_count, it, it) },
        )
        PanelDivider()
        PageRow(SettingsPage.Storage, summaries.storage, onOpen)
        PanelDivider()
        PageRow(SettingsPage.About, summaries.about, onOpen)
        PanelDivider()
        LanguageRow()
    }

    Column(Modifier.padding(top = 16.dp)) {
        SettingsPanel(index = 10) {
            ActionRow(
                title = stringResource(R.string.settings_hub_welcome),
                subtitle = stringResource(R.string.settings_hub_welcome_sub),
                icon = Icons.Rounded.Explore,
                onClick = onWelcome,
            )
        }
    }
}

@Composable
private fun SearchResults(query: String, onOpen: (SettingsPage) -> Unit) {
    val context = LocalContext.current
    val results = searchSettings(query) { context.getString(it) }
    Column(Modifier.padding(top = 16.dp)) {
        if (results.isEmpty()) {
            Text(
                stringResource(R.string.settings_search_no_match, query.trim()),
                style = MaterialTheme.typography.bodyMedium,
                color = SettingsStyle.Description,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            )
            return
        }
        SettingsPanel {
            results.forEachIndexed { index, entry ->
                if (index > 0) PanelDivider()
                ActionRow(
                    title = stringResource(entry.titleRes),
                    subtitle = "${stringResource(entry.page.titleRes)} · ${stringResource(entry.subtitleRes)}",
                    icon = entry.page.icon,
                    onClick = { onOpen(entry.page) },
                )
            }
        }
    }
}

@Composable
private fun SettingsSearchField(query: String, onQuery: (String) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val searchLabel = stringResource(R.string.settings_search)
    BasicTextField(
        value = query,
        onValueChange = onQuery,
        singleLine = true,
        textStyle = TextStyle(color = SettingsStyle.Title, fontSize = 15.sp),
        cursorBrush = SolidColor(SettingsStyle.SageSoft),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = searchLabel },
        decorationBox = { field ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .glassPane(shape, GlassTone.CONTROL)
                    .border(1.dp, SettingsStyle.PanelBorder, shape)
                    .padding(start = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = SettingsStyle.Description, modifier = Modifier.size(20.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(searchLabel, color = SettingsStyle.Description, fontSize = 15.sp)
                    }
                    field()
                }
                if (query.isNotEmpty()) {
                    Box(
                        Modifier.size(48.dp).clickable(role = Role.Button) { onQuery("") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.common_clear_search), tint = SettingsStyle.Description, modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
    )
}

@Composable
private fun AccountCard(
    auth: AuthState,
    onSignIn: () -> Unit,
    onSwitchAccount: () -> Unit,
    onSignOut: () -> Unit,
) {
    SettingsPanel(index = 1) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                val avatarUrl = (auth as? AuthState.SignedIn)?.avatarUrl.orEmpty()
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(SettingsStyle.Tile)
                        .border(1.dp, SettingsStyle.TileBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = SettingsStyle.TileIcon, modifier = Modifier.size(26.dp))
                    }
                }
                Column(Modifier.weight(1f)) {
                    when (auth) {
                        AuthState.Restoring -> AccountText(stringResource(R.string.settings_account_checking), stringResource(R.string.settings_account_one_moment))
                        AuthState.Authorizing -> AccountText(stringResource(R.string.settings_account_completing), stringResource(R.string.settings_account_one_moment))
                        AuthState.SignedOut -> AccountText(stringResource(R.string.settings_account_signed_out), stringResource(R.string.settings_account_signed_out_sub))
                        // displayName falls back to the literal "YouTube Music", so the subtitle must not repeat it.
                        is AuthState.SignedIn -> AccountText(auth.displayName, stringResource(R.string.settings_account_signed_in))
                        is AuthState.Error -> AccountText(stringResource(R.string.settings_account_failed), auth.message, CanopyColors.Danger)
                    }
                }
            }
            when (auth) {
                AuthState.SignedOut -> SettingsPill(stringResource(R.string.common_sign_in), onSignIn, Modifier.fillMaxWidth())
                is AuthState.Error -> SettingsPill(stringResource(R.string.common_try_again), onSignIn, Modifier.fillMaxWidth())
                is AuthState.SignedIn -> {
                    val uriHandler = LocalUriHandler.current
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsPill(stringResource(R.string.settings_account_switch), onSwitchAccount, Modifier.weight(1f))
                        SettingsPill(stringResource(R.string.common_sign_out), onSignOut, Modifier.weight(1f), destructive = true)
                    }
                    SettingsPill(stringResource(R.string.settings_account_recap), { uriHandler.openUri("https://music.youtube.com/recap") }, Modifier.fillMaxWidth())
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun AccountText(title: String, subtitle: String, titleColor: Color = SettingsStyle.Title) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
        color = titleColor,
    )
    Text(
        subtitle,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
        color = SettingsStyle.Description,
    )
}
