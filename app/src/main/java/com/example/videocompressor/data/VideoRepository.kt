package com.example.videocompressor.data

import com.example.videocompressor.database.CompressedVideoEntity
import com.example.videocompressor.database.VideoCompressorDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class VideoRepository(private val database: VideoCompressorDatabase) {
    private val dao = database.compressedVideoDao()

    fun getAllVideos(): Flow<List<CompressedVideo>> {
        return dao.getAll().map { entities ->
            entities.map { it.toCompressedVideo() }
        }
    }

    fun getVideoById(id: Long): Flow<CompressedVideo?> {
        return dao.getById(id).map { it?.toCompressedVideo() }
    }

    suspend fun insertVideo(video: CompressedVideo): Long = withContext(Dispatchers.IO) {
        val entity = CompressedVideoEntity.fromCompressedVideo(video)
        dao.insert(entity)
    }

    suspend fun deleteVideo(id: Long): Int = withContext(Dispatchers.IO) {
        dao.deleteById(id)
    }

    suspend fun deleteAllVideos(): Int = withContext(Dispatchers.IO) {
        dao.deleteAll()
    }
}