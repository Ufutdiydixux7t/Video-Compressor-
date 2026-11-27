package com.example.videocompressor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.videocompressor.data.CompressedVideo
import com.example.videocompressor.data.VideoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VideoLibraryViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = VideoRepository(com.example.videocompressor.database.VideoCompressorDatabase.getInstance(app))
    private val _videos = MutableStateFlow<List<CompressedVideo>>(emptyList())
    val videos: StateFlow<List<CompressedVideo>> = _videos.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadVideos()
    }

    fun loadVideos() {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllVideos().collect { videos ->
                _videos.value = videos
                _isLoading.value = false
            }
        }
    }

    fun deleteVideo(video: CompressedVideo) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteVideo(video.id)
        }
    }

    fun refresh() {
        loadVideos()
    }
}