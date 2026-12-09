/* Copyright (C) 2026 SFG545
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package dev.sfg.orchard.mobile.lyrics.translation

import org.json.JSONObject
import android.content.Context
import dev.sfg.orchard.connect.R

data class AccountTranslationQuota(val dailyLimit: Long, val remaining: Long, val resetsAt: Long) {
    /** False once the allowance has reset without a fresh reading. */
    fun available(now: Long = System.currentTimeMillis() / 1000): Boolean = resetsAt > now

    fun description(context: Context, now: Long = System.currentTimeMillis() / 1000): String =
        if (!available(now)) context.getString(R.string.settings_translate_allowance_unavailable)
        else context.resources.getQuantityString(R.plurals.settings_translate_allowance, remaining.toInt(), remaining, dailyLimit)
}

internal fun parseAccountQuota(body: JSONObject, now: Long = System.currentTimeMillis() / 1000): AccountTranslationQuota? {
    val quota = body.optJSONObject("quota") ?: return null
    fun number(key: String): Long? = (quota.opt(key) as? Number)?.let {
        it.toLong().takeIf { value -> value >= 0 && value.toDouble() == it.toDouble() }
    }
    val limit = number("daily_limit") ?: return null
    val remaining = number("remaining")?.takeIf { it <= limit } ?: return null
    val resetsAt = number("resets_at")?.takeIf { it > now } ?: return null
    return AccountTranslationQuota(limit, remaining, resetsAt)
}
