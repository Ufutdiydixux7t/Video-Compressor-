package com.example.videocompressor.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.videocompressor.data.CompressedVideo
import com.example.videocompressor.data.CompressionPreset
import com.example.videocompressor.data.OutputFormat

@Entity(tableName = "compressed_videos")
data class CompressedVideoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val originalPath: String,
    val compressedPath: String,
    val originalSize: Long,
    val compressedSize: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val preset: String,
    val format: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toCompressedVideo(): CompressedVideo {
        return CompressedVideo(
            id = id,
            name = name,
            originalPath = originalPath,
            compressedPath = compressedPath,
            originalSize = originalSize,
            compressedSize = compressedSize,
            durationMs = durationMs,
            width = width,
            height = height,
            preset = CompressionPreset.valueOf(preset),
            format = OutputFormat.valueOf(format),
            createdAt = createdAt
        )
    }

    companion object {
        fun fromCompressedVideo(video: CompressedVideo): CompressedVideoEntity {
            return CompressedVideoEntity(
                id = video.id,
                name = video.name,
                originalPath = video.originalPath,
                compressedPath = video.compressedPath,
                originalSize = video.originalSize,
                compressedSize = video.compressedSize,
                durationMs = video.durationMs,
                width = video.width,
                height = video.height,
                preset = video.preset.name,
                format = video.format.name,
                createdAt = video.createdAt
            )
        }
    }
}