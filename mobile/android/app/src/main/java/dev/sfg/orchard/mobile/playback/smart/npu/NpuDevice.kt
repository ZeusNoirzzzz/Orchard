/* Copyright (C) 2026 SFG545. Licensed under the PolyForm Shield License 1.0.0, see LICENSE-POLYFORM-SHIELD. */

package dev.sfg.orchard.mobile.playback.smart.npu

import android.content.Context
import android.os.Build
import org.json.JSONObject
import java.io.File

enum class NpuVendor(val brand: String) { QUALCOMM("Snapdragon"), MEDIATEK("MediaTek") }

/** What detection found. [supported] means Orchard can run both models on it. */
data class NpuDevice(
    val vendor: NpuVendor,
    val soc: String,
    /** Hexagon generation ("v69") for Snapdragon; the add-on is built per generation. */
    val arch: String = "",
    val supported: Boolean,
    val reason: String,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("vendor", vendor.name).put("soc", soc).put("arch", arch)
        .put("supported", supported).put("reason", reason)

    companion object {
        fun fromJson(json: JSONObject): NpuDevice? = runCatching {
            NpuDevice(
                NpuVendor.valueOf(json.getString("vendor")), json.getString("soc"), json.optString("arch"),
                json.getBoolean("supported"), json.optString("reason"),
            )
        }.getOrNull()
    }
}

internal object NpuDetector {
    /** Null when the SoC is neither vendor. Neuron detection loads the phone's adapter; run it off the main thread. */
    fun detect(context: Context, graphs: () -> Pair<File, File>): NpuDevice? {
        val maker = Build.SOC_MANUFACTURER.lowercase()
        val soc = Build.SOC_MODEL.uppercase()
        return when {
            maker.contains("qualcomm") || maker.contains("qti") || soc.startsWith("SM") -> snapdragon(soc)
            maker.contains("mediatek") || soc.startsWith("MT") -> mediatek(soc, graphs)
            else -> null
        }
    }

    // SooFye build: Orchard's Snapdragon add-on APKs are signed with Orchard's key, which
    // NpuAddon.installed() checks, so one could never load here. Never offer the download.
    private fun snapdragon(soc: String): NpuDevice =
        NpuDevice(NpuVendor.QUALCOMM, soc, "", false, "No SooFye NPU add-on for $soc")

    private fun mediatek(soc: String, graphs: () -> Pair<File, File>): NpuDevice {
        if (!NpuNative.available) return NpuDevice(NpuVendor.MEDIATEK, soc, "", false, "NPU library unavailable")
        val (beat, vocal) = graphs()
        val result = JSONObject(NpuNative.nativeDetectNeuron(beat.absolutePath, vocal.absolutePath))
        val supported = result.optBoolean("detected") && result.optBoolean("supported")
        val reason = if (supported) "Neuron ${result.optString("version")} on ${result.optJSONArray("devices")?.optString(0)}"
            else result.optString("reason")
        return NpuDevice(NpuVendor.MEDIATEK, soc, "", supported, reason)
    }
}
