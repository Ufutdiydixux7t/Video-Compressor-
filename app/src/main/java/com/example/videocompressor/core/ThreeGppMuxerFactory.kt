package com.example.videocompressor.core

import android.media.MediaCodec.BufferInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.Metadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.MediaFormatUtil
import androidx.media3.common.util.UnstableApi
import androidx.media3.muxer.Muxer
import com.google.common.collect.ImmutableList
import java.io.IOException
import java.nio.ByteBuffer

/** Media3 muxer factory for the Android platform's 3GPP container. */
@UnstableApi
class ThreeGppMuxerFactory : Muxer.Factory {
    override fun create(path: String): Muxer {
        val muxer = try {
            MediaMuxer(path, MediaMuxer.OutputFormat.MUXER_OUTPUT_3GPP)
        } catch (error: IOException) {
            throw Muxer.MuxerException("Could not create 3GP output", error)
        }
        return ThreeGppMuxer(muxer)
    }

    override fun getSupportedSampleMimeTypes(trackType: Int): ImmutableList<String> = when (trackType) {
        C.TRACK_TYPE_VIDEO -> ImmutableList.of(MimeTypes.VIDEO_H264)
        C.TRACK_TYPE_AUDIO -> ImmutableList.of(MimeTypes.AUDIO_AAC)
        else -> ImmutableList.of()
    }

    private class ThreeGppMuxer(private val mediaMuxer: MediaMuxer) : Muxer {
        private data class Token(val index: Int) : Muxer.TrackToken

        private var started = false
        private var released = false

        override fun addTrack(format: Format): Muxer.TrackToken {
            val mimeType = format.sampleMimeType
                ?: throw Muxer.MuxerException("Track is missing a MIME type", IllegalArgumentException())
            val platformFormat = if (MimeTypes.isVideo(mimeType)) {
                MediaFormat.createVideoFormat(mimeType, format.width, format.height).also {
                    MediaFormatUtil.maybeSetColorInfo(it, format.colorInfo)
                    mediaMuxer.setOrientationHint(format.rotationDegrees)
                }
            } else {
                MediaFormat.createAudioFormat(mimeType, format.sampleRate, format.channelCount).also {
                    MediaFormatUtil.maybeSetString(it, MediaFormat.KEY_LANGUAGE, format.language)
                }
            }
            MediaFormatUtil.setCsdBuffers(platformFormat, format.initializationData)
            return try {
                Token(mediaMuxer.addTrack(platformFormat))
            } catch (error: RuntimeException) {
                throw Muxer.MuxerException("Could not add 3GP track", error)
            }
        }

        override fun writeSampleData(
            trackToken: Muxer.TrackToken,
            byteBuffer: ByteBuffer,
            bufferInfo: BufferInfo
        ) {
            try {
                if (!started) {
                    mediaMuxer.start()
                    started = true
                }
                mediaMuxer.writeSampleData((trackToken as Token).index, byteBuffer, bufferInfo)
            } catch (error: RuntimeException) {
                throw Muxer.MuxerException("Could not write 3GP sample", error)
            }
        }

        override fun addMetadataEntry(metadataEntry: Metadata.Entry) {
            // MediaMuxer does not support arbitrary metadata entries.
        }

        override fun close() {
            if (released) return
            try {
                if (started) mediaMuxer.stop()
            } catch (error: RuntimeException) {
                throw Muxer.MuxerException("Could not finalize 3GP output", error)
            } finally {
                mediaMuxer.release()
                released = true
            }
        }
    }
}
