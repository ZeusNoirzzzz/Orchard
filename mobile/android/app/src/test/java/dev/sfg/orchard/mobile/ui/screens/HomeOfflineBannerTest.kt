/* Copyright (C) 2026 SFG545. Licensed under the GNU AGPL v3 or later. */

package dev.sfg.orchard.mobile.ui.screens

import dev.sfg.orchard.connect.R
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeOfflineBannerTest {
    private val strings = mapOf(
        R.string.home_load_failed to "Home couldn't load",
        R.string.home_load_failed_sub to "Something went wrong. Pull down to try again.",
        R.string.home_offline_no_connection to "No internet connection detected",
        R.string.home_offline_mode to "Offline Mode",
    )

    private fun offlineBannerText(count: Int, error: String?) =
        offlineBannerText(count, error, { strings.getValue(it) }) {
            "Showing downloaded music ($it ${if (it == 1) "song" else "songs"})"
        }

    @Test
    fun `a failed Home load while online names the error instead of claiming no connection`() {
        assertEquals("Home couldn't load" to "Sign in again to load Home.", offlineBannerText(0, "Sign in again to load Home."))
        assertEquals("Home couldn't load", offlineBannerText(3, " ").first)
    }

    @Test
    fun `a real offline state keeps the offline wording`() {
        assertEquals("Offline Mode" to "No internet connection detected", offlineBannerText(0, null))
        assertEquals("Offline Mode" to "Showing downloaded music (1 song)", offlineBannerText(1, null))
    }
}
