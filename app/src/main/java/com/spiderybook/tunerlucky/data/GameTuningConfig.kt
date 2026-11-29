package com.spiderybook.tunerlucky.data

import org.json.JSONObject

/**
 * Persistent per-game hardware and system tuning configuration.
 */
data class GameTuningConfig(
    val cpuTier: Int = 1, // 0 = Eco, 1 = Balanced, 2 = Turbo
    val refreshRate: Int = 120, // 60, 90, 120, 144
    val resolutionScale: Float = 1.0f, // 0.75f..1.0f
    val blockNotifications: Boolean = true,
    val lockBrightness: Boolean = false,
    val zeroLatencyAnimations: Boolean = true,
    val gameDriverOptIn: Boolean = true
) {
    fun toJson(): String = JSONObject().apply {
        put("cpuTier", cpuTier)
        put("refreshRate", refreshRate)
        put("resolutionScale", resolutionScale.toDouble())
        put("blockNotifications", blockNotifications)
        put("lockBrightness", lockBrightness)
        put("zeroLatencyAnimations", zeroLatencyAnimations)
        put("gameDriverOptIn", gameDriverOptIn)
    }.toString()

    companion object {
        fun fromJson(raw: String?): GameTuningConfig {
            if (raw.isNullOrBlank()) return GameTuningConfig()
            return runCatching {
                val obj = JSONObject(raw)
                GameTuningConfig(
                    cpuTier = obj.optInt("cpuTier", 1).coerceIn(0, 2),
                    refreshRate = obj.optInt("refreshRate", 120),
                    resolutionScale = obj.optDouble("resolutionScale", 1.0).toFloat().coerceIn(0.75f, 1.0f),
                    blockNotifications = obj.optBoolean("blockNotifications", true),
                    lockBrightness = obj.optBoolean("lockBrightness", false),
                    zeroLatencyAnimations = obj.optBoolean("zeroLatencyAnimations", true),
                    gameDriverOptIn = obj.optBoolean("gameDriverOptIn", true)
                )
            }.getOrDefault(GameTuningConfig())
        }
    }
}

