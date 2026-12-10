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

package dev.sfg.orchard.mobile.connect

import android.content.Context
import dev.sfg.orchard.connect.R
import dev.sfg.orchard.mobile.app.AppLanguage

/** Connect error and end reasons in words, matching the desktop's wording, in the language chosen in Settings. */
internal object ConnectMessages {
    fun describe(context: Context, code: String, deviceName: String): String {
        val who = deviceName.ifBlank { AppLanguage.text(context, R.string.connect_other_device) }
        val message = when (code) {
            "incompatible_protocol", "incompatible_client" -> R.string.connect_error_version
            "peer_offline" -> R.string.connect_error_offline
            "busy" -> R.string.connect_error_busy
            "hub_offline" -> R.string.connect_error_hub_offline
            "target_lost", "transport_failed", "timeout" -> R.string.connect_error_lost
            "controller_lost" -> R.string.connect_error_controller_lost
            "unauthorized" -> R.string.connect_error_unauthorized
            "shutdown", "peer_left" -> R.string.connect_error_left
            "provider_unavailable" -> R.string.connect_error_provider
            "not_connected" -> R.string.connect_error_not_connected
            "" -> return ""
            else -> return AppLanguage.text(context, R.string.connect_error_code, code)
        }
        // Texts without a device name ignore the extra argument.
        return AppLanguage.text(context, message, who)
    }
}
