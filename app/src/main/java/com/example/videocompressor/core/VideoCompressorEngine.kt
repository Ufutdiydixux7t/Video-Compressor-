package com.example.videocompressor.core

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Presentation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.example.videocompressor.data.CompressionConfig
import com.example.videocompressor.data.OutputFormat
import com.example.videocompressor.data.VideoInfo
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

@UnstableApi
class VideoCompressorEngine(private val context: Context) {
    fun compress(
        video: VideoInfo,
        config: CompressionConfig,
        outputDir: File,
        onProgress: (Float) -> Unit,
        onComplete: (String) -> Unit,
        onError: (Throwable) -> Unit,
        onCancelled: () -> Unit
    ): CancelHandle {
        val cancelled = AtomicBoolean(false)
        val finished = AtomicBoolean(false)
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            onError(IllegalStateException("Could not create temporary output folder"))
            return CancelHandle { }
        }

        val format = config.outputFormat
        val safeBaseName = video.name.substringBeforeLast('.', video.name)
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .trim()
            .ifBlank { "video" }
        val outputFile = File(
            outputDir,
            "${safeBaseName}_compressed_${System.currentTimeMillis()}${format.extension}"
        )
        val encoderFactory = DefaultEncoderFactory.Builder(context)
            .setRequestedVideoEncoderSettings(
                VideoEncoderSettings.Builder()
                    .setBitrate(config.getVideoBitrate(video))
                    .build()
            )
            .build()
        val videoMimeType = if (
            config.preset.name == "CUSTOM" && config.customSettings.videoCodec.equals("h265", ignoreCase = true)
        ) MimeTypes.VIDEO_H265 else MimeTypes.VIDEO_H264
        val transformerBuilder = Transformer.Builder(context)
            .setVideoMimeType(videoMimeType)
            .setAudioMimeType(MimeTypes.AUDIO_AAC)
            .setEncoderFactory(encoderFactory)
        val transformer = transformerBuilder.build()
        val mainHandler = Handler(Looper.getMainLooper())
        val progressHolder = ProgressHolder()
        val progressPoller = object : Runnable {
            override fun run() {
                if (finished.get()) return
                try {
                    val state = transformer.getProgress(progressHolder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                        onProgress((progressHolder.progress / 100f).coerceIn(0f, 1f))
                    }
                } catch (_: Exception) {
                    // Progress is best-effort; completion is reported by the listener.
                }
                if (!finished.get()) mainHandler.postDelayed(this, 250L)
            }
        }
        fun finish() {
            finished.set(true)
            mainHandler.removeCallbacks(progressPoller)
        }

        transformer.addListener(object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                if (finished.compareAndSet(false, true)) {
                    mainHandler.removeCallbacks(progressPoller)
                    onProgress(1f)
                    onComplete(outputFile.absolutePath)
                }
            }

            override fun onError(
                composition: Composition,
                exportResult: ExportResult,
                exportException: ExportException
            ) {
                if (!finished.compareAndSet(false, true)) return
                mainHandler.removeCallbacks(progressPoller)
                if (cancelled.get()) onCancelled() else onError(exportException)
            }
        })

        try {
            val source = MediaItem.fromUri(Uri.parse(video.uri))
            val effects = Effects(
                emptyList(),
                listOf(Presentation.createForHeight(config.getTargetHeight(video)))
            )
            val editedItem = EditedMediaItem.Builder(source)
                .setEffects(effects)
                .build()
            transformer.start(editedItem, outputFile.absolutePath)
            mainHandler.post(progressPoller)
        } catch (error: Exception) {
            finish()
            onError(error)
        }

        return CancelHandle {
            if (finished.compareAndSet(false, true)) {
                cancelled.set(true)
                mainHandler.removeCallbacks(progressPoller)
                try {
                    transformer.cancel()
                } catch (_: Exception) {
                    // Export may already have completed.
                }
                onCancelled()
            }
        }
    }
    data class CancelHandle(val cancel: () -> Unit)
}
