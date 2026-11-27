package com.example.videocompressor.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.videocompressor.data.CompressedVideo
import com.example.videocompressor.data.VideoRepository
import com.example.videocompressor.database.VideoCompressorDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VideoLibraryViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = VideoRepository(VideoCompressorDatabase.getInstance(app))
    private val _videos = MutableStateFlow<List<CompressedVideo>>(emptyList())
    val videos: StateFlow<List<CompressedVideo>> = _videos.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllVideos().collect { items ->
                _videos.value = items
                _isLoading.value = false
            }
        }
    }

    fun getVideoById(id: Long): Flow<CompressedVideo?> = repository.getVideoById(id)

    fun deleteVideo(video: CompressedVideo) {
        viewModelScope.launch { repository.deleteVideo(video.id) }
    }
}
