package com.example.videocompressor.data

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri

object VideoInfoExtractor {
    fun extract(context: Context, uri: Uri): VideoInfo? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            val bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull() ?: 0
            val mime = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE) ?: "video/*"
            val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            val name = uri.lastPathSegment ?: "video"
            val size = context.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize } ?: 0L
            VideoInfo(
                uri = uri.toString(),
                name = name,
                size = size,
                durationMs = duration,
                width = width,
                height = height,
                frameRate = 30f,
                mimeType = mime,
                rotationDegrees = rotation
            )
        } catch (e: Exception) {
            null
        } finally {
            try { retriever.release() } catch (_: Exception) {}
        }
    }
}
