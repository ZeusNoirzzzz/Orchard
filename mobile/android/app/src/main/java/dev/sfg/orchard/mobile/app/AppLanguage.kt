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

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import java.util.Locale

/**
 * In-app language: Spanish unless English was picked in Settings, whatever the phone's language.
 * MainActivity wraps its base context with [wrap]; code that only holds the application context
 * (warnings, notifications, the widget) resolves text through [text].
 */
object AppLanguage {
    const val SPANISH = "es"
    const val ENGLISH = "en"
    private const val PREFERENCES = "soofye_language"
    private const val KEY = "language"

    fun current(context: Context): String =
        if (context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY, SPANISH) == ENGLISH) {
            ENGLISH
        } else {
            SPANISH
        }

    fun set(context: Context, language: String) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY, language).apply()
    }

    /** [base] with resources in the chosen language. Only the locale is overridden, so rotation and size still follow the system. */
    fun wrap(base: Context): Context {
        val configuration = Configuration()
        // Mexican Spanish still loads values-es, and counts read "1,035 canciones" instead of Spain's "1.035".
        configuration.setLocale(Locale.forLanguageTag(if (current(base) == SPANISH) "es-MX" else ENGLISH))
        return base.createConfigurationContext(configuration)
    }

    fun text(context: Context, @StringRes id: Int, vararg args: Any): String = wrap(context).getString(id, *args)
}
