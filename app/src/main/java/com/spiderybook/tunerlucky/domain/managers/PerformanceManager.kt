package com.spiderybook.tunerlucky.domain.managers

import com.spiderybook.tunerlucky.data.GameTuningConfig
import com.spiderybook.tunerlucky.data.PerformanceProfile
import com.spiderybook.tunerlucky.shizuku.ShizukuManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class GamingDnsMode(val label: String, val hostname: String?) {
    AUTO("Automático", null),
    CLOUDFLARE("Cloudflare 1.1.1.1", "1dot1dot1dot1.cloudflare-dns.com"),
    ADGUARD("AdGuard (Sin Ads)", "dns.adguard-dns.com")
}

class PerformanceManager {

    suspend fun applyProfile(profile: PerformanceProfile) = withContext(Dispatchers.IO) {
        when (profile) {
            PerformanceProfile.BATTERY -> {
                set60Hz()
                disableBoost()
            }

            PerformanceProfile.BALANCED -> {
                set120Hz()
                disableBoost()
            }

            PerformanceProfile.PERFORMANCE -> {
                set120Hz()
                enableBoost()
            }

            PerformanceProfile.EXTREME -> {
                set144Hz()
                enableBoost()
                clearRam()
                enableWifiGaming()
            }
        }
    }

    /**
     * Applies per-game hardware & Android 12+ Game Mode optimizations on Meizu Lucky 08 5G.
     */
    suspend fun applyGameTuning(packageName: String, config: GameTuningConfig) = withContext(Dispatchers.IO) {
        setRefreshRate("${config.refreshRate}.0")

        when (config.cpuTier) {
            0 -> {
                disableBoost()
                ShizukuManager.runCommand("cmd game mode battery $packageName")
            }
            1 -> {
                disableBoost()
                ShizukuManager.runCommand("cmd game mode standard $packageName")
            }
            else -> {
                enableBoost()
                ShizukuManager.runCommand("cmd game mode performance $packageName")
            }
        }

        if (config.resolutionScale < 0.99f) {
            val scaleStr = String.format(java.util.Locale.US, "%.2f", config.resolutionScale)
            ShizukuManager.runCommand("cmd game set --downscale $scaleStr $packageName")
        } else {
            ShizukuManager.runCommand("cmd game set --downscale disable $packageName")
        }

        if (config.blockNotifications) {
            enableDoNotDisturb()
            setHeadsUpEnabled(false)
        } else {
            setHeadsUpEnabled(true)
        }

        if (config.lockBrightness) {
            ShizukuManager.runCommand("settings put system screen_brightness_mode 0")
        }

        setAnimationScale(if (config.zeroLatencyAnimations) 0.5f else 1.0f)

        if (config.gameDriverOptIn) {
            val current = ShizukuManager.runCommand("settings get global updatable_driver_production_opt_in_apps")
                .trim()
                .takeIf { it != "null" && !it.startsWith("Error") && !it.startsWith("Service") }
                .orEmpty()
            val apps = current.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
            if (apps.add(packageName)) {
                ShizukuManager.runCommand("settings put global updatable_driver_production_opt_in_apps ${apps.joinToString(",")}")
            }
        }
    }

    /**
     * Compiles the game with ART AOT speed profile to minimize shader/JIT stuttering.
     */
    suspend fun compileGameArtSpeed(packageName: String): String =
        ShizukuManager.runCommandAsync("cmd package compile -m speed -f $packageName")

    /**
     * Checks whether LuckyTuner is currently registered as the default Assistant (Power/AI button).
     */
    suspend fun isPowerButtonAssistantActive(): Boolean = withContext(Dispatchers.IO) {
        if (!ShizukuManager.isServiceConnected.value) return@withContext false
        val holders = ShizukuManager.runCommand("cmd role get-role-holders android.app.role.ASSISTANT")
        val assistantSetting = ShizukuManager.runCommand("settings get secure assistant")
        holders.contains("com.spiderybook.tunerlucky") || assistantSetting.contains("com.spiderybook.tunerlucky")
    }

    /**
     * Switches long-press Power/AI button Assistant between LuckyTuner and Google Gemini.
     */
    suspend fun setPowerButtonAssistant(useLuckyTuner: Boolean): String = withContext(Dispatchers.IO) {
        val targetPkg = if (useLuckyTuner) {
            "com.spiderybook.tunerlucky"
        } else {
            "com.google.android.googlequicksearchbox"
        }
        val targetComponent = if (useLuckyTuner) {
            "com.spiderybook.tunerlucky/.AssistantLaunchActivity"
        } else {
            "com.google.android.googlequicksearchbox/com.google.android.voiceinteraction.GsaVoiceInteractionService"
        }

        val roleOut = ShizukuManager.runCommand("cmd role add-role-holder android.app.role.ASSISTANT $targetPkg")
        ShizukuManager.runCommand("settings put secure assistant $targetComponent")
        // Ensure long-press power button invokes Assistant (1 = assistant on AOSP/Flyme)
        if (useLuckyTuner) {
            ShizukuManager.runCommand("settings put global power_button_long_press 5")
            ShizukuManager.runCommand("settings put secure long_press_on_power_behavior 1")
        }
        roleOut
    }

    suspend fun restoreSessionDefaults() = withContext(Dispatchers.IO) {
        if (!ShizukuManager.isServiceConnected.value) return@withContext
        ShizukuManager.runCommand("settings put global policy_control null")
        setHeadsUpEnabled(true)
        setAnimationScale(1.0f)
    }

    suspend fun enableBoost(): String =
        ShizukuManager.runCommandAsync("cmd power set-fixed-performance-mode-enabled true")

    suspend fun disableBoost(): String =
        ShizukuManager.runCommandAsync("cmd power set-fixed-performance-mode-enabled false")

    suspend fun clearRam(): String =
        ShizukuManager.runCommandAsync("am kill-all")

    suspend fun set60Hz(): String = setRefreshRate("60.0")

    suspend fun set90Hz(): String = setRefreshRate("90.0")

    suspend fun set120Hz(): String = setRefreshRate("120.0")

    suspend fun set144Hz(): String = setRefreshRate("144.0")

    suspend fun enableWifiGaming(): String =
        ShizukuManager.runCommandAsync("settings put global wifi_suspend_optimizations_enabled 0")

    suspend fun disableWifiGaming(): String =
        ShizukuManager.runCommandAsync("settings put global wifi_suspend_optimizations_enabled 1")

    suspend fun enableDoNotDisturb(): String =
        ShizukuManager.runCommandAsync("cmd notification set_dnd priority")

    suspend fun disableDoNotDisturb(): String =
        ShizukuManager.runCommandAsync("cmd notification set_dnd off")

    /**
     * One-tap Esports Competition Mode for Meizu Lucky 08 5G:
     * 144Hz + Fixed Performance + WiFi Low Latency + DND + 0x Animations + Touch Boost + Cloudflare DNS.
     */
    suspend fun enableEsportsMode() = withContext(Dispatchers.IO) {
        set144Hz()
        enableBoost()
        clearRam()
        enableWifiGaming()
        enableDoNotDisturb()
        setHeadsUpEnabled(false)
        setAnimationScale(0.0f)
        setTouchSensitivityBoost(true)
        setGamingDns(GamingDnsMode.CLOUDFLARE)
    }

    suspend fun setGamingDns(mode: GamingDnsMode): String = withContext(Dispatchers.IO) {
        if (mode.hostname == null) {
            ShizukuManager.runCommand("settings put global private_dns_mode opportunistic")
        } else {
            ShizukuManager.runCommand("settings put global private_dns_mode hostname")
            ShizukuManager.runCommand("settings put global private_dns_specifier ${mode.hostname}")
        }
    }

    suspend fun setTouchSensitivityBoost(enabled: Boolean): String =
        ShizukuManager.runCommandAsync("settings put system pointer_speed ${if (enabled) 7 else 0}")

    suspend fun setRotationLocked(locked: Boolean): String =
        ShizukuManager.runCommandAsync("settings put system accelerometer_rotation ${if (locked) 0 else 1}")

    private suspend fun setHeadsUpEnabled(enabled: Boolean): String =
        ShizukuManager.runCommandAsync("settings put global heads_up_notifications_enabled ${if (enabled) 1 else 0}")

    private suspend fun setAnimationScale(scale: Float): String = withContext(Dispatchers.IO) {
        val value = scale.toString()
        ShizukuManager.runCommand("settings put global window_animation_scale $value")
        ShizukuManager.runCommand("settings put global transition_animation_scale $value")
        ShizukuManager.runCommand("settings put global animator_duration_scale $value")
    }

    private suspend fun setRefreshRate(value: String): String = withContext(Dispatchers.IO) {
        val min = ShizukuManager.runCommand("settings put system min_refresh_rate $value")
        val peak = ShizukuManager.runCommand("settings put system peak_refresh_rate $value")
        listOf(min, peak).filter { it.isNotBlank() }.joinToString("\n")
    }
}
