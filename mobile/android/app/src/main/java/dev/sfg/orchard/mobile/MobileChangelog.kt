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

package dev.sfg.orchard.mobile

import dev.sfg.orchard.connect.BuildConfig

const val DISCORD_INVITE_URL = "https://discord.com/invite/bBSrkYu4yV"

/** Announcement shown above a release's notes. */
data class ReleaseCallout(val title: String, val text: String, val action: String, val url: String)

/** Bundled changelog for Orchard Mobile; the current notes are R.string.release_notes_current, so they follow Idioma. */
object MobileChangelog {
    const val CURRENT_VERSION = BuildConfig.VERSION_NAME
    const val CURRENT_CODENAME = BuildConfig.CODENAME

    // SooFye build: no callout pointing users to Orchard's community.
    val CURRENT_CALLOUT: ReleaseCallout? = null
}
