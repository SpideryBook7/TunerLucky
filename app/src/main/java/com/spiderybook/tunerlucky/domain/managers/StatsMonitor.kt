package com.spiderybook.tunerlucky.domain.managers

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import com.spiderybook.tunerlucky.data.StatsData
import com.spiderybook.tunerlucky.shizuku.ShizukuManager
import java.io.File
import kotlin.math.roundToInt

class StatsMonitor(
    private val context: Context
) {

    @Volatile
    private var cachedGpuPath: String? = null

    @Volatile
    private var cachedThermalPath: String? = null

    private val cpuDirs: List<File> by lazy {
        File("/sys/devices/system/cpu")
            .listFiles { file -> file.name.matches(Regex("cpu\\d+")) }
            ?.toList()
            .orEmpty()
    }

    fun read(): StatsData =
        StatsData(
            cpuFreq = readCpuFreq(),
            gpuFreq = readGpuFreq(),
            ramUsed = readRam(),
            temperature = readTemperature(),
            battery = readBattery(),
            fps = readFps(),
            storage = readStorage()
        )

    private fun readCpuFreq(): String {
        val freqs = cpuDirs.mapNotNull { File(it, "cpufreq/scaling_cur_freq").readLongOrNull() }
        val maxKhz = freqs.maxOrNull() ?: readCpuFreqViaShizuku() ?: return "N/A"
        return "%.2f GHz".format(maxKhz / 1_000_000.0)
    }

    private fun readCpuFreqViaShizuku(): Long? {
        if (!ShizukuManager.isServiceConnected.value) return null
        val out = ShizukuManager.runCommand("cat /sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq")
        return out.trim().toLongOrNull()
    }

    private fun readGpuFreq(): String {
        val paths = listOfNotNull(cachedGpuPath) + listOf(
            "/sys/class/kgsl/kgsl-3d0/gpuclk",
            "/sys/class/kgsl/kgsl-3d0/cur_freq",
            "/sys/kernel/gpu/gpu_clock"
        )
        var hz: Long? = null
        for (path in paths) {
            val value = File(path).readLongOrNull()
            if (value != null) {
                cachedGpuPath = path
                hz = value
                break
            }
        }
        if (hz == null && ShizukuManager.isServiceConnected.value) {
            for (path in paths.distinct()) {
                val out = ShizukuManager.runCommand("cat $path").trim().toLongOrNull()
                if (out != null) {
                    cachedGpuPath = path
                    hz = out
                    break
                }
            }
        }
        if (hz == null) return "N/A"
        val mhz = if (hz > 1_000_000) hz / 1_000_000 else hz / 1_000
        return "$mhz MHz"
    }

    private fun readRam(): String {
        val activityManager = context.getSystemService(ActivityManager::class.java)
        val info = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(info)
        val used = info.totalMem - info.availMem
        return "${used.toGb()} / ${info.totalMem.toGb()}"
    }

    private fun readTemperature(): String {
        val rawTemp = cachedThermalPath?.let { File(it).readLongOrNull() }
            ?: findThermalTemp()
            ?: return "N/A"

        val celsius = if (rawTemp > 1000) rawTemp / 1000.0 else rawTemp.toDouble()
        return "${celsius.roundToInt()} C"
    }

    private fun findThermalTemp(): Long? {
        val zones = File("/sys/class/thermal").listFiles { file ->
            file.name.startsWith("thermal_zone")
        }.orEmpty()

        for (zone in zones) {
            val type = File(zone, "type").readTextOrNull()?.lowercase().orEmpty()
            val tempFile = File(zone, "temp")
            val raw = tempFile.readLongOrNull()
            if (raw != null && (type.contains("cpu") || type.contains("soc") || type.contains("skin"))) {
                cachedThermalPath = tempFile.absolutePath
                return raw
            }
        }
        for (zone in zones) {
            val tempFile = File(zone, "temp")
            val raw = tempFile.readLongOrNull()
            if (raw != null) {
                cachedThermalPath = tempFile.absolutePath
                return raw
            }
        }
        return null
    }

    private fun readBattery(): String {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return "N/A"
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level < 0 || scale <= 0) return "N/A"
        return "${(level * 100f / scale).roundToInt()}%"
    }

    private fun readStorage(): String {
        val stats = StatFs(Environment.getDataDirectory().absolutePath)
        val total = stats.blockSizeLong * stats.blockCountLong
        val free = stats.blockSizeLong * stats.availableBlocksLong
        return "${(total - free).toGb()} / ${total.toGb()}"
    }

    private fun readFps(): String {
        if (!ShizukuManager.isServiceConnected.value) return "N/A"
        val output = ShizukuManager.runCommand("dumpsys SurfaceFlinger --latency")
        return parseSurfaceFlingerFps(output)
    }

    companion object {
        internal fun parseSurfaceFlingerFps(output: String): String {
            if (output.startsWith("Service not connected") || output.startsWith("Error") || output.isBlank()) {
                return "N/A"
            }
            val lines = output.lines().filter { it.isNotBlank() }
            val refreshPeriod = lines.firstOrNull()?.trim()?.toLongOrNull() ?: return "N/A"
            if (refreshPeriod <= 0) return "N/A"

            val maxRefreshFps = (1_000_000_000.0 / refreshPeriod).roundToInt()

            val presentTimestamps = lines.drop(1).mapNotNull { line ->
                val parts = line.trim().split(Regex("\\s+"))
                if (parts.size >= 3) {
                    val actualPresent = parts[1].toLongOrNull()
                    if (actualPresent != null && actualPresent > 0L && actualPresent != Long.MAX_VALUE) {
                        actualPresent
                    } else {
                        null
                    }
                } else {
                    null
                }
            }.sorted()

            if (presentTimestamps.size < 2) {
                return "$maxRefreshFps"
            }

            val lastTimestamp = presentTimestamps.last()
            val windowStart = lastTimestamp - 1_000_000_000L
            val framesInLastSecond = presentTimestamps.count { it >= windowStart }
            val spanNs = lastTimestamp - presentTimestamps.first()

            val calculatedFps = if (spanNs >= 1_000_000_000L) {
                framesInLastSecond
            } else {
                ((presentTimestamps.size - 1) * 1_000_000_000.0 / spanNs).roundToInt()
            }

            return "${calculatedFps.coerceIn(1, maxRefreshFps)}"
        }
    }

    private fun File.readLongOrNull(): Long? =
        runCatching { readText().trim().toLong() }.getOrNull()

    private fun File.readTextOrNull(): String? =
        runCatching { readText().trim() }.getOrNull()

    private fun Long.toGb(): String =
        "%.1f GB".format(this / 1024.0 / 1024.0 / 1024.0)
}
