package com.example.videocompressor.data

import com.example.videocompressor.R

data class VideoInfo(
    val uri: String,
    val name: String,
    val size: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val frameRate: Float,
    val mimeType: String,
    val rotationDegrees: Int = 0,
    val sourceBitrate: Int = 0
)

enum class CompressionPreset(val labelRes: Int, val descriptionRes: Int) {
    EXTREME(R.string.preset_extreme, R.string.preset_extreme_desc),
    HIGH(R.string.preset_high, R.string.preset_high_desc),
    BALANCED(R.string.preset_balanced, R.string.preset_balanced_desc),
    HIGH_QUALITY(R.string.preset_high_quality, R.string.preset_high_quality_desc),
    ORIGINAL(R.string.preset_original, R.string.preset_original_desc),
    CUSTOM(R.string.preset_custom, R.string.preset_custom_desc)
}

enum class OutputFormat(val label: String, val mimeType: String, val extension: String) {
    MP4("MP4", "video/mp4", ".mp4"),
    THREE_GPP("3GP", "video/3gpp", ".3gp")
}

enum class CompressionSpeed(val labelRes: Int, val descriptionRes: Int) {
    FAST(R.string.speed_fast, R.string.speed_fast_desc),
    NORMAL(R.string.speed_normal, R.string.speed_normal_desc),
    SLOW(R.string.speed_slow, R.string.speed_slow_desc)
}

data class CustomSettings(
    val resolution: Resolution = Resolution.ORIGINAL,
    val videoBitrate: Int = 0,
    val frameRate: Float = 0f,
    val videoCodec: String = "h264",
    val audioBitrate: Int = 128000,
    val audioCodec: String = "aac",
    val outputFormat: OutputFormat = OutputFormat.MP4,
    val preserveAudio: Boolean = true
)

enum class Resolution(val label: String, val width: Int?, val height: Int?) {
    ORIGINAL("Original", null, null),
    UHD_2160("2160p", 3840, 2160),
    QHD_1440("1440p", 2560, 1440),
    FHD_1080("1080p", 1920, 1080),
    HD_720("720p", 1280, 720),
    SD_480("480p", 854, 480),
    SD_360("360p", 640, 360)
}

data class CompressionConfig(
    val preset: CompressionPreset = CompressionPreset.BALANCED,
    val customSettings: CustomSettings = CustomSettings(),
    val outputFileName: String = "",
    val outputFormat: OutputFormat = OutputFormat.MP4,
    val speed: CompressionSpeed = CompressionSpeed.NORMAL
) {
    private fun getPresetVideoBitrate(video: VideoInfo): Int {
        if (preset == CompressionPreset.CUSTOM) {
            return customSettings.videoBitrate.takeIf { it > 0 }
                ?.coerceIn(180_000, 50_000_000)
                ?: 1_600_000
        }
        val cap = when (preset) {
            CompressionPreset.EXTREME -> 650_000
            CompressionPreset.HIGH -> 1_000_000
            CompressionPreset.BALANCED -> 1_600_000
            CompressionPreset.HIGH_QUALITY -> 3_000_000
            CompressionPreset.ORIGINAL -> 6_000_000
            CompressionPreset.CUSTOM -> 1_600_000
        }
        val estimatedSourceBitrate = video.sourceBitrate.takeIf { it > 0 }
            ?: if (video.durationMs > 0) ((video.size * 8_000L) / video.durationMs).toInt() else cap
        val compressionRatio = when (preset) {
            CompressionPreset.EXTREME -> 0.45
            CompressionPreset.HIGH -> 0.62
            CompressionPreset.BALANCED -> 0.78
            CompressionPreset.HIGH_QUALITY -> 0.90
            CompressionPreset.ORIGINAL -> 0.96
            CompressionPreset.CUSTOM -> 0.75
        }
        return minOf(cap, (estimatedSourceBitrate * compressionRatio).toInt().coerceAtLeast(180_000))
    }

    fun getVideoBitrate(video: VideoInfo): Int {
        val presetBitrate = getPresetVideoBitrate(video)
        val sourceBitrate = video.sourceBitrate.takeIf { it > 0 }
            ?: if (video.durationMs > 0) ((video.size * 8_000L) / video.durationMs).toInt() else presetBitrate
        return when (speed) {
            CompressionSpeed.FAST -> (presetBitrate * 0.70).toInt().coerceAtLeast(180_000)
            CompressionSpeed.NORMAL -> presetBitrate
            CompressionSpeed.SLOW -> maxOf(presetBitrate, (sourceBitrate * 0.85).toInt())
                .coerceIn(180_000, 50_000_000)
        }
    }

    fun getTargetHeight(video: VideoInfo): Int {
        val sourceHeight = video.height.takeIf { it > 0 } ?: 720
        val presetLimit = when (preset) {
            CompressionPreset.EXTREME -> 480
            CompressionPreset.HIGH -> 720
            CompressionPreset.BALANCED -> 720
            CompressionPreset.HIGH_QUALITY -> 1080
            CompressionPreset.ORIGINAL -> sourceHeight
            CompressionPreset.CUSTOM -> customSettings.resolution.height ?: sourceHeight
        }
        val target = when (speed) {
            CompressionSpeed.FAST -> minOf(sourceHeight, presetLimit, 720)
            CompressionSpeed.NORMAL -> minOf(sourceHeight, presetLimit)
            CompressionSpeed.SLOW -> {
                if (preset == CompressionPreset.CUSTOM && customSettings.resolution != Resolution.ORIGINAL) {
                    minOf(sourceHeight, customSettings.resolution.height ?: sourceHeight)
                } else {
                    sourceHeight
                }
            }
        }
        return target.coerceAtLeast(2)
    }
}

sealed class CompressionState {
    data class Idle(val video: VideoInfo?) : CompressionState()
    data class Compressing(val video: VideoInfo, val progress: Float) : CompressionState()
    data class Saving(val video: VideoInfo, val progress: Float = 1f) : CompressionState()
    data class NeedsGalleryPermission(
        val video: VideoInfo,
        val outputPath: String,
        val outputFormat: OutputFormat,
        val preset: CompressionPreset,
        val speed: CompressionSpeed = CompressionSpeed.NORMAL
    ) : CompressionState()
    data class Completed(
        val video: VideoInfo,
        val outputPath: String,
        val galleryUri: String,
        val originalSize: Long,
        val compressedSize: Long
    ) : CompressionState()
    data class Failed(val video: VideoInfo, val error: String) : CompressionState()
    data class Cancelled(val video: VideoInfo) : CompressionState()
}

data class CompressedVideo(
    val id: Long = 0,
    val name: String,
    val originalPath: String,
    val compressedPath: String,
    val originalSize: Long,
    val compressedSize: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val preset: CompressionPreset,
    val format: OutputFormat,
    val createdAt: Long = System.currentTimeMillis()
)
