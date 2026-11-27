package com.example.videocompressor.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface CompressedVideoDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(video: CompressedVideoEntity): Long

    @Query("SELECT * FROM compressed_videos ORDER BY createdAt DESC")
    fun getAll(): Flow<List<CompressedVideoEntity>>

    @Query("SELECT * FROM compressed_videos WHERE id = :id")
    fun getById(id: Long): Flow<CompressedVideoEntity?>

    @Query("DELETE FROM compressed_videos WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM compressed_videos")
    suspend fun deleteAll(): Int
}