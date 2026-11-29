package com.example.videocompressor.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CompressionSpeedTest {
    private val source = VideoInfo(
        uri = "content://video/source",
        name = "source.mp4",
        size = 60_000_000L,
        durationMs = 60_000L,
        width = 1920,
        height = 1080,
        frameRate = 30f,
        mimeType = "video/mp4",
        sourceBitrate = 8_000_000
    )

    @Test
    fun fastModeLimitsResolutionAndRequestsLowerBitrate() {
        val fast = CompressionConfig(
            preset = CompressionPreset.ORIGINAL,
            speed = CompressionSpeed.FAST
        )
        val normal = CompressionConfig(
            preset = CompressionPreset.ORIGINAL,
            speed = CompressionSpeed.NORMAL
        )

        assertEquals(720, fast.getTargetHeight(source))
        assertTrue(fast.getVideoBitrate(source) < normal.getVideoBitrate(source))
    }

    @Test
    fun slowModePreservesSourceResolutionEvenWithExtremeCompressionPreset() {
        val slow = CompressionConfig(
            preset = CompressionPreset.EXTREME,
            speed = CompressionSpeed.SLOW
        )

        assertEquals(source.height, slow.getTargetHeight(source))
        assertTrue(slow.getVideoBitrate(source) >= (source.sourceBitrate * 0.85).toInt())
    }

    @Test
    fun normalModeKeepsExistingPresetResolutionPolicy() {
        val normal = CompressionConfig(
            preset = CompressionPreset.BALANCED,
            speed = CompressionSpeed.NORMAL
        )

        assertEquals(720, normal.getTargetHeight(source))
    }

    @Test
    fun slowModeRespectsExplicitCustomResolution() {
        val custom = CompressionConfig(
            preset = CompressionPreset.CUSTOM,
            customSettings = CustomSettings(resolution = Resolution.SD_480),
            speed = CompressionSpeed.SLOW
        )

        assertEquals(480, custom.getTargetHeight(source))
    }
}
