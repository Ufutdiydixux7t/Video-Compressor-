package com.example.videocompressor.core

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import com.example.videocompressor.data.CompressionConfig
import com.example.videocompressor.data.VideoInfo
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

@androidx.media3.common.util.UnstableApi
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
        val outputFormat = config.getOutputFormat()
        val outName = "compressed_${System.currentTimeMillis()}${outputFormat.extension}"
        val outFile = File(outputDir, outName)

        val mediaItem = MediaItem.fromUri(Uri.parse(video.uri))

        val transformer = Transformer.Builder(context).build()

        transformer.addListener(object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                if (cancelled.get()) return
                onComplete(outFile.absolutePath)
            }
            override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                if (cancelled.get()) { onCancelled(); return }
                onError(exportException)
            }
        })

        val progressHolder = androidx.media3.transformer.ProgressHolder()
        val progressPoller = Thread {
            while (!cancelled.get()) {
                try {
                    val state = transformer.getProgress(progressHolder)
                    onProgress(progressHolder.progress.toFloat() / 100f)
                    if (state == Transformer.PROGRESS_STATE_NOT_STARTED) break
                } catch (_: Exception) {}
                try { Thread.sleep(250) } catch (_: InterruptedException) { break }
            }
        }
        progressPoller.start()

        transformer.start(mediaItem, outFile.absolutePath)

        return CancelHandle { cancelled.set(true); try { transformer.cancel() } catch (_: Exception) {} }
    }

    data class CancelHandle(val cancel: () -> Unit)
}
