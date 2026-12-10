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

package dev.sfg.orchard.mobile.lyrics.translation

import dev.sfg.orchard.connect.R
import dev.sfg.orchard.mobile.auth.OrchardAccountService
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject

/** The whole song is one admission; the Worker owns batching, cache, model, and limits. */
internal class AccountLyricTranslation(http: OkHttpClient, private val account: OrchardAccountService) {
    private val client = http.newBuilder().followRedirects(false).followSslRedirects(false)
        .callTimeout(130, TimeUnit.SECONDS).readTimeout(130, TimeUnit.SECONDS).build()
    private val quotaClient = client.newBuilder().callTimeout(15, TimeUnit.SECONDS).build()
    private val mutableQuota = MutableStateFlow<AccountTranslationQuota?>(null)
    val quota = mutableQuota.asStateFlow()
    private val accountGeneration = AtomicInteger()
    private val quotaVersion = AtomicInteger()

    fun clearQuota() {
        accountGeneration.incrementAndGet()
        quotaVersion.incrementAndGet()
        mutableQuota.value = null
    }

    suspend fun refreshQuota() {
        if (!account.state.value.signedIn) { clearQuota(); return }
        if ((quota.value?.resetsAt ?: 0) <= System.currentTimeMillis() / 1000) mutableQuota.value = null
        request("/lyrics/quota")
    }

    suspend fun translate(songId: String, lines: List<String>, target: String): List<String> {
        if (!account.state.value.signedIn) throw TranslationFailure(R.string.lyrics_account_sign_in)
        if (songId.isBlank()) throw TranslationFailure(R.string.lyrics_error_no_song_id)
        val payload = JSONObject().put("song_id", songId).put("lines", JSONArray(lines)).put("target_language", target)
        val body = request("/lyrics/translate", payload)
        return parseAccountLines(body, lines.size) ?: throw TranslationFailure(R.string.lyrics_error_line_count)
    }

    private suspend fun request(path: String, payload: JSONObject? = null): String {
        val identity = account.state.value.let { it.email to it.deviceId }
        val generation = accountGeneration.get()
        val version = quotaVersion.get()
        val token = account.accessToken() ?: throw TranslationFailure(R.string.lyrics_error_sign_in_again)
        if (identity != account.state.value.let { it.email to it.deviceId }) throw TranslationFailure(R.string.lyrics_error_sign_in_again)
        val builder = Request.Builder().url("${account.serviceUrl}$path")
            .header("Authorization", "Bearer $token")
        if (payload != null) builder.post(payload.toString().toRequestBody("application/json".toMediaType()))
        return suspendCancellableCoroutine { continuation ->
            val call = (if (payload == null) quotaClient else client).newCall(builder.build())
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) continuation.resumeWithException(TranslationFailure(if (e is java.io.InterruptedIOException)
                        R.string.lyrics_error_too_long else R.string.lyrics_error_account_network))
                }
                override fun onResponse(call: Call, response: Response) {
                    response.use {
                        if (!continuation.isActive) return
                        val body = runCatching { it.body.string() }.getOrElse {
                            continuation.resumeWithException(TranslationFailure(R.string.lyrics_error_account_read))
                            return
                        }
                        val json = runCatching { JSONObject(body) }.getOrDefault(JSONObject())
                        if (generation == accountGeneration.get() && identity == account.state.value.let { state -> state.email to state.deviceId } &&
                            (payload != null || version == quotaVersion.get())) {
                            if (payload != null) quotaVersion.incrementAndGet()
                            mutableQuota.value = parseAccountQuota(json)
                        }
                        if (!it.isSuccessful) {
                            val code = json.optString("error")
                            val message = when {
                                code == "translation_busy" -> R.string.lyrics_error_busy
                                code == "translation_invalid_result" -> R.string.lyrics_error_invalid_lines
                                it.code == 504 -> R.string.lyrics_error_too_long
                                it.code == 429 -> R.string.lyrics_error_quota
                                it.code == 409 -> R.string.lyrics_error_in_progress
                                it.code == 401 -> R.string.lyrics_error_sign_in_again
                                else -> R.string.lyrics_error_account_failed
                            }
                            continuation.resumeWithException(TranslationFailure(message))
                        } else {
                            continuation.resume(body)
                        }
                    }
                }
            })
        }
    }
}

internal fun parseAccountLines(body: String, count: Int): List<String>? {
    val lines = runCatching { JSONObject(body).getJSONArray("lines") }.getOrNull() ?: return null
    if (lines.length() != count) return null
    return (0 until count).map { index ->
        (lines.opt(index) as? String)?.trim()?.takeIf(String::isNotEmpty) ?: return null
    }
}
