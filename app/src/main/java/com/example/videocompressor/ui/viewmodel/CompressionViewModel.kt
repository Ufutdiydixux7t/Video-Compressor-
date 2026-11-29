package com.example.videocompressor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.videocompressor.core.VideoCompressorEngine
import com.example.videocompressor.data.CompressedVideo
import com.example.videocompressor.data.CompressionConfig
import com.example.videocompressor.data.CompressionSpeed
import com.example.videocompressor.data.CompressionState
import com.example.videocompressor.data.GalleryPermissionRequiredException
import com.example.videocompressor.data.GallerySaver
import com.example.videocompressor.data.VideoInfo
import com.example.videocompressor.data.VideoRepository
import com.example.videocompressor.database.VideoCompressorDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class CompressionViewModel(app: Application) : AndroidViewModel(app) {
    private val engine = VideoCompressorEngine(app)
    private val repository = VideoRepository(VideoCompressorDatabase.getInstance(app))

    private val _state = MutableStateFlow<CompressionState>(CompressionState.Idle(null))
    val state: StateFlow<CompressionState> = _state.asStateFlow()

    private var cancelHandle: VideoCompressorEngine.CancelHandle? = null
    private val _selected = MutableStateFlow<VideoInfo?>(null)
    val selected: StateFlow<VideoInfo?> = _selected.asStateFlow()

    fun setVideo(video: VideoInfo) {
        _selected.value = video
        _state.value = CompressionState.Idle(video)
    }

    fun start(video: VideoInfo, config: CompressionConfig, outputDir: File) {
        _state.value = CompressionState.Compressing(video, 0f)
        cancelHandle = engine.compress(
            video = video,
            config = config,
            outputDir = outputDir,
            onProgress = { progress -> _state.value = CompressionState.Compressing(video, progress) },
            onComplete = { path -> saveToGalleryAndDatabase(video, path, config) },
            onError = { error ->
                _state.value = CompressionState.Failed(video, error.message ?: "Error")
            },
            onCancelled = { _state.value = CompressionState.Cancelled(video) }
        )
    }

    private fun saveToGalleryAndDatabase(video: VideoInfo, path: String, config: CompressionConfig) {
        _state.value = CompressionState.Saving(video)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val outputFile = File(path)
                val galleryUri = GallerySaver.save(getApplication(), outputFile, config.outputFormat)
                recordCompression(video, galleryUri.toString(), outputFile, config)
                _state.value = CompressionState.Completed(
                    video = video,
                    outputPath = path,
                    galleryUri = galleryUri.toString(),
                    originalSize = video.size,
                    compressedSize = outputFile.length()
                )
            } catch (_: GalleryPermissionRequiredException) {
                _state.value = CompressionState.NeedsGalleryPermission(
                    video = video,
                    outputPath = path,
                    outputFormat = config.outputFormat,
                    preset = config.preset,
                    speed = config.speed
                )
            } catch (error: Exception) {
                _state.value = CompressionState.Failed(
                    video,
                    error.message ?: "Could not save the compressed video to the gallery"
                )
            }
        }
    }

    private suspend fun recordCompression(
        video: VideoInfo,
        galleryUri: String,
        outputFile: File,
        config: CompressionConfig
    ) {
        repository.insertVideo(
            CompressedVideo(
                name = video.name,
                originalPath = video.uri,
                // Persist the MediaStore URI, not an inaccessible private cache path.
                compressedPath = galleryUri,
                originalSize = video.size,
                compressedSize = outputFile.length(),
                durationMs = video.durationMs,
                width = video.width,
                height = video.height,
                preset = config.preset,
                format = config.outputFormat,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    fun savePendingOutput() {
        val pending = _state.value as? CompressionState.NeedsGalleryPermission ?: return
        _state.value = CompressionState.Saving(pending.video)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val outputFile = File(pending.outputPath)
                val galleryUri = GallerySaver.save(getApplication(), outputFile, pending.outputFormat)
                val config = CompressionConfig(
                    preset = pending.preset,
                    outputFormat = pending.outputFormat,
                    speed = pending.speed
                )
                recordCompression(pending.video, galleryUri.toString(), outputFile, config)
                _state.value = CompressionState.Completed(
                    video = pending.video,
                    outputPath = pending.outputPath,
                    galleryUri = galleryUri.toString(),
                    originalSize = pending.video.size,
                    compressedSize = outputFile.length()
                )
            } catch (error: Exception) {
                _state.value = CompressionState.Failed(
                    pending.video,
                    error.message ?: "Could not save the compressed video to the gallery"
                )
            }
        }
    }

    fun cancel() {
        cancelHandle?.cancel()
    }

    fun reset() {
        _state.value = CompressionState.Idle(_selected.value)
    }
}
