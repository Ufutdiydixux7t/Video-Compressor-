package com.example.videocompressor.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.videocompressor.core.VideoCompressorEngine
import com.example.videocompressor.data.CompressionConfig
import com.example.videocompressor.data.CompressionPreset
import com.example.videocompressor.data.CompressionState
import com.example.videocompressor.data.VideoInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class CompressionViewModel(app: Application) : AndroidViewModel(app) {
    private val engine = VideoCompressorEngine(app)
    private val _state = MutableStateFlow<CompressionState>(CompressionState.Idle(null))
    val state: StateFlow<CompressionState> = _state.asStateFlow()

    private var cancelHandle: VideoCompressorEngine.CancelHandle? = null
    private val _selected = MutableStateFlow<VideoInfo?>(null)
    val selected: StateFlow<VideoInfo?> = _selected.asStateFlow()

    fun setVideo(video: VideoInfo) { _selected.value = video; _state.value = CompressionState.Idle(video) }

    fun estimateSize(video: VideoInfo, config: CompressionConfig): Long {
        val bitrate = config.getVideoBitrate(video).toLong() + 128_000L
        return bitrate * video.durationMs / 1000 / 8
    }

    fun start(video: VideoInfo, config: CompressionConfig, outputDir: File) {
        _state.value = CompressionState.Compressing(video, 0f)
        cancelHandle = engine.compress(
            video = video,
            config = config,
            outputDir = outputDir,
            onProgress = { p -> _state.value = CompressionState.Compressing(video, p) },
            onComplete = { path ->
                val orig = File(Uri.parse(video.uri).path ?: "").length().takeIf { it > 0 } ?: 0L
                val comp = File(path).length()
                _state.value = CompressionState.Completed(video, path, orig, comp)
            },
            onError = { e -> _state.value = CompressionState.Failed(video, e.message ?: "Error") },
            onCancelled = { _state.value = CompressionState.Cancelled(video) }
        )
    }

    fun cancel() { cancelHandle?.cancel() }

    fun reset() { _state.value = CompressionState.Idle(null) }
}