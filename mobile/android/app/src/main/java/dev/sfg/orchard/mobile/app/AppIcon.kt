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

package dev.sfg.orchard.mobile.app

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/** Launcher icon: two manifest aliases of MainActivity, exactly one of them enabled. */
internal object AppIcon {
    // The manifest's ".app.LauncherX" names resolve against the namespace, while
    // ComponentName(context, ...) takes the applicationId (dev.soofye.mobile, .canary...) as package.
    private const val VIDRIO = "dev.sfg.orchard.connect.app.LauncherVidrio"
    private const val VINILO = "dev.sfg.orchard.connect.app.LauncherVinilo"

    /** Vinilo only once it was explicitly enabled; untouched, the manifest default is Vidrio. */
    fun isVidrio(context: Context): Boolean =
        context.packageManager.getComponentEnabledSetting(ComponentName(context, VINILO)) !=
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED

    fun setVidrio(context: Context, vidrio: Boolean) {
        val pm = context.packageManager
        // Enable the new entry first so the launcher never has none.
        pm.setComponentEnabledSetting(
            ComponentName(context, if (vidrio) VIDRIO else VINILO),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
        pm.setComponentEnabledSetting(
            ComponentName(context, if (vidrio) VINILO else VIDRIO),
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP,
        )
    }
}
