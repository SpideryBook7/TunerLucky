package com.spiderybook.tunerlucky.data

import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryManagerSerializationTest {

    @Test
    fun `encodeList and decodeList roundtrip preserves values including pipes`() {
        val original = listOf("com.game.one", "12:30  Log | con pipe", "com.game.two")
        val encoded = LibraryManager.encodeList(original)
        val decoded = LibraryManager.decodeList(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun `decodeList supports legacy pipe-delimited format`() {
        val legacy = "com.game.one|com.game.two|com.game.three"
        val decoded = LibraryManager.decodeList(legacy)
        assertEquals(listOf("com.game.one", "com.game.two", "com.game.three"), decoded)
    }

    @Test
    fun `encodeMap and decodeMap roundtrip preserves key-value pairs`() {
        val original = mapOf(
            "com.game.one" to "EXTREME",
            "com.game.two" to "BALANCED"
        )
        val encoded = LibraryManager.encodeMap(original)
        val decoded = LibraryManager.decodeMap(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun `decodeMap supports legacy pipe-and-equals format`() {
        val legacy = "com.game.one=PERFORMANCE|com.game.two=BATTERY"
        val decoded = LibraryManager.decodeMap(legacy)
        assertEquals(
            mapOf("com.game.one" to "PERFORMANCE", "com.game.two" to "BATTERY"),
            decoded
        )
    }

    @Test
    fun `GameTuningConfig toJson and fromJson roundtrip preserves all tuning options`() {
        val original = GameTuningConfig(
            cpuTier = 2,
            refreshRate = 144,
            resolutionScale = 0.85f,
            blockNotifications = true,
            lockBrightness = true,
            zeroLatencyAnimations = true,
            gameDriverOptIn = true
        )
        val decoded = GameTuningConfig.fromJson(original.toJson())
        assertEquals(original, decoded)
    }
}

