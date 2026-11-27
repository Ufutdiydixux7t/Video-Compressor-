package com.example.videocompressor.data

import com.example.videocompressor.R
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class VideoInfo(
    val uri: String,
    val name: String,
    val size: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val frameRate: Float,
    val mimeType: String,
    val rotationDegrees: Int = 0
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
    WEBM("WebM", "video/webm", ".webm"),
    MKV("MKV", "video/x-matroska", ".mkv")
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
    val outputFileName: String = ""
) {
    fun getVideoBitrate(video: VideoInfo): Int = when (preset) {
        CompressionPreset.EXTREME -> 500_000
        CompressionPreset.HIGH -> 1_000_000
        CompressionPreset.BALANCED -> 2_000_000
        CompressionPreset.HIGH_QUALITY -> 4_000_000
        CompressionPreset.ORIGINAL -> 8_000_000
        CompressionPreset.CUSTOM -> if (customSettings.videoBitrate > 0) customSettings.videoBitrate else 2_000_000
    }

    fun getResolution(video: VideoInfo): Resolution = when (preset) {
        CompressionPreset.EXTREME -> Resolution.SD_480
        CompressionPreset.HIGH -> Resolution.HD_720
        CompressionPreset.BALANCED -> Resolution.HD_720
        CompressionPreset.HIGH_QUALITY -> Resolution.FHD_1080
        CompressionPreset.ORIGINAL -> Resolution.ORIGINAL
        CompressionPreset.CUSTOM -> customSettings.resolution
    }

    fun getOutputFormat(): OutputFormat = when (preset) {
        CompressionPreset.CUSTOM -> customSettings.outputFormat
        else -> OutputFormat.MP4
    }
}

sealed class CompressionState {
    data class Idle(val video: VideoInfo?) : CompressionState()
    data class Estimating(val video: VideoInfo) : CompressionState()
    data class Ready(val video: VideoInfo, val estimatedSize: Long) : CompressionState()
    data class Compressing(val video: VideoInfo, val progress: Float) : CompressionState()
    data class Completed(val video: VideoInfo, val outputPath: String, val originalSize: Long, val compressedSize: Long) : CompressionState()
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