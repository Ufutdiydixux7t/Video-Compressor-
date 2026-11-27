package com.example.videocompressor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.videocompressor.core.VideoCompressorEngine
import com.example.videocompressor.data.CompressedVideo
import com.example.videocompressor.data.CompressionConfig
import com.example.videocompressor.data.CompressionState
import com.example.videocompressor.data.GalleryPermissionRequiredException
import com.example.videocompressor.data.GallerySaver
import com.example.videocompressor.data.VideoInfo
import com.example.videocompressor.data.VideoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class CompressionViewModel(app: Application) : AndroidViewModel(app) {
    private val engine = VideoCompressorEngine(app)
    private val repository = VideoRepository(com.example.videocompressor.database.VideoCompressorDatabase.getInstance(app))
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
            onProgress = { p -> _state.value = CompressionState.Compressing(video, p) },
            onComplete = { path -> saveToGalleryAndDatabase(video, path, config) },
            onError = { e -> _state.value = CompressionState.Failed(video, e.message ?: "Error") },
            onCancelled = { _state.value = CompressionState.Cancelled(video) }
        )
    }

    private fun saveToGalleryAndDatabase(video: VideoInfo, path: String, config: CompressionConfig) {
        _state.value = CompressionState.Saving(video)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val outputFile = File(path)
                val galleryUri = GallerySaver.save(getApplication(), outputFile, config.outputFormat)
                val compressedVideo = CompressedVideo(
                    name = video.name,
                    originalPath = video.uri,
                    compressedPath = path,
                    originalSize = video.size,
                    compressedSize = outputFile.length(),
                    durationMs = video.durationMs,
                    width = video.width,
                    height = video.height,
                    preset = config.preset,
                    format = config.outputFormat,
                    createdAt = System.currentTimeMillis()
                )
                repository.insertVideo(compressedVideo)
                _state.value = CompressionState.Completed(
                    video = video,
                    outputPath = path,
                    galleryUri = galleryUri.toString(),
                    originalSize = video.size,
                    compressedSize = outputFile.length()
                )
            } catch (_: GalleryPermissionRequiredException) {
                _state.value = CompressionState.NeedsGalleryPermission(video, path, config.outputFormat)
            } catch (error: Exception) {
                _state.value = CompressionState.Failed(
                    video,
                    error.message ?: "Could not save the compressed video to the gallery"
                )
            }
        }
    }

    fun savePendingOutput() {
        val pending = _state.value as? CompressionState.NeedsGalleryPermission ?: return
        _state.value = CompressionState.Saving(pending.video)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val outputFile = File(pending.outputPath)
                val galleryUri = GallerySaver.save(getApplication(), outputFile, pending.outputFormat)
                val compressedVideo = CompressedVideo(
                    name = pending.video.name,
                    originalPath = pending.video.uri,
                    compressedPath = pending.outputPath,
                    originalSize = pending.video.size,
                    compressedSize = outputFile.length(),
                    durationMs = pending.video.durationMs,
                    width = pending.video.width,
                    height = pending.video.height,
                    preset = pending.video.preset,
                    format = pending.outputFormat,
                    createdAt = System.currentTimeMillis()
                )
                repository.insertVideo(compressedVideo)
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
