package com.spiderybook.tunerlucky.domain.managers

import org.junit.Assert.assertEquals
import org.junit.Test

class StatsMonitorFpsTest {

    @Test
    fun `parseSurfaceFlingerFps returns N_A on disconnected or empty output`() {
        assertEquals("N/A", StatsMonitor.parseSurfaceFlingerFps(""))
        assertEquals("N/A", StatsMonitor.parseSurfaceFlingerFps("Service not connected"))
        assertEquals("N/A", StatsMonitor.parseSurfaceFlingerFps("Error: permission denied"))
    }

    @Test
    fun `parseSurfaceFlingerFps calculates actual fps from frame timestamps`() {
        val refreshPeriodNs = 8_333_333L
        val stepNs = 16_666_666L
        val base = 10_000_000_000L
        val sb = StringBuilder().appendLine(refreshPeriodNs)
        for (i in 0 until 61) {
            val t = base + i * stepNs
            sb.appendLine("${t - 1_000_000}\t$t\t${t - 500_000}")
        }
        val fps = StatsMonitor.parseSurfaceFlingerFps(sb.toString()).toInt()
        assert(fps in 59..61) { "Expected ~60 fps but got $fps" }
    }

    @Test
    fun `parseSurfaceFlingerFps ignores pending Long_MAX_VALUE frames`() {
        val refreshPeriodNs = 16_666_666L // 60Hz
        val output = """
            $refreshPeriodNs
            1000	2000	1500
            0	9223372036854775807	0
        """.trimIndent()
        assertEquals("60", StatsMonitor.parseSurfaceFlingerFps(output))
    }
}
