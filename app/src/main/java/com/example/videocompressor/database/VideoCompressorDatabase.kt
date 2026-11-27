package com.example.videocompressor.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CompressedVideoEntity::class], version = 1, exportSchema = false)
abstract class VideoCompressorDatabase : RoomDatabase() {
    abstract fun compressedVideoDao(): CompressedVideoDao

    companion object {
        @Volatile
        private var INSTANCE: VideoCompressorDatabase? = null

        fun getInstance(context: Context): VideoCompressorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VideoCompressorDatabase::class.java,
                    "video_compressor.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}