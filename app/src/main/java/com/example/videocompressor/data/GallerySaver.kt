package com.example.videocompressor.data

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import java.io.File

class GalleryPermissionRequiredException : Exception()

object GallerySaver {
    fun save(context: Context, source: File, format: OutputFormat): Uri {
        if (!source.exists() || source.length() == 0L) {
            throw IllegalStateException("Compressed video file is missing or empty")
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            throw GalleryPermissionRequiredException()
        }

        val resolver = context.contentResolver
        val displayName = "${source.nameWithoutExtension}${format.extension}"
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, format.mimeType)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_MOVIES}/VideoCompressor"
                )
                put(MediaStore.Video.Media.IS_PENDING, 1)
            } else {
                @Suppress("DEPRECATION")
                val directory = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                    "VideoCompressor"
                )
                if (!directory.exists() && !directory.mkdirs()) {
                    throw IllegalStateException("Could not create the Movies/VideoCompressor folder")
                }
                @Suppress("DEPRECATION")
                put(MediaStore.Video.Media.DATA, File(directory, displayName).absolutePath)
            }
        }

        val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val destination = resolver.insert(collection, values)
            ?: throw IllegalStateException("Could not add the video to the gallery")
        try {
            resolver.openOutputStream(destination, "w")?.use { output ->
                source.inputStream().use { input -> input.copyTo(output) }
            } ?: throw IllegalStateException("Could not open the gallery destination")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                resolver.update(
                    destination,
                    ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) },
                    null,
                    null
                )
            } else {
                @Suppress("DEPRECATION")
                val directory = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                    "VideoCompressor"
                )
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(File(directory, displayName).absolutePath),
                    arrayOf(format.mimeType),
                    null
                )
            }
            return destination
        } catch (error: Exception) {
            try {
                resolver.delete(destination, null, null)
            } catch (_: Exception) {
                // Keep the original save error.
            }
            throw error
        }
    }
}
