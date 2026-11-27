package com.example.videocompressor.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.videocompressor.R
import com.example.videocompressor.data.CompressedVideo
import com.example.videocompressor.ui.formatFileSize
import com.example.videocompressor.ui.viewmodel.VideoLibraryViewModel
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Composable
fun VideoCompareScreen(
    navController: NavController,
    vm: VideoLibraryViewModel,
    videoId: Long
) {
    val video by vm.getVideoById(videoId).collectAsState()
    val context = LocalContext.current

    if (video == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.compression_failed), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { navController.popBackStack() }) {
                Text(stringResource(R.string.back_to_video))
            }
        }
        return
    }

    val difference = video.originalSize - video.compressedSize
    val differencePercent = if (video.originalSize > 0L) {
        (difference * 100.0 / video.originalSize).roundToInt()
    } else 0

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
            Text(stringResource(R.string.back), modifier = Modifier.padding(start = 6.dp))
        }

        Text(stringResource(R.string.compare_videos), style = MaterialTheme.typography.headlineMedium)

        // Original video card
        VideoCard(
            title = stringResource(R.string.original),
            subtitle = "${formatFileSize(video.originalSize)}  •  ${video.width}x${video.height}",
            videoPath = video.originalPath,
            icon = Icons.Outlined.PlayCircle,
            onPlayClick = { playVideo(context, video.originalPath) }
        )

        Spacer(Modifier.height(16.dp))

        // Compressed video card
        VideoCard(
            title = stringResource(R.string.compressed),
            subtitle = "${formatFileSize(video.compressedSize)}  •  ${video.width}x${video.height}",
            videoPath = video.compressedPath,
            icon = Icons.Outlined.PlayCircle,
            onPlayClick = { playVideo(context, video.compressedPath) },
            badgeText = stringResource(
                R.string.compressed_with,
                video.preset.labelRes,
                video.format.label
            )
        )

        Spacer(Modifier.height(24.dp))

        // Comparison stats
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.size_reduction), style = MaterialTheme.typography.titleMedium)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.original_video), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatFileSize(video.originalSize), style = MaterialTheme.typography.titleSmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.compressed_video), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatFileSize(video.compressedSize), style = MaterialTheme.typography.titleSmall)
                }

                androidx.compose.foundation.layout.Divider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Text(
                    stringResource(
                        R.string.space_saved,
                        formatFileSize(difference),
                        differencePercent
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { playVideo(context, video.compressedPath) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Outlined.PlayCircle, contentDescription = null)
            Text(stringResource(R.string.play_compressed), modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
fun VideoCard(
    title: String,
    subtitle: String,
    videoPath: String,
    icon: androidx.compose.material.icons.filled.Icon,
    onPlayClick: () -> Unit,
    badgeText: String? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (badgeText != null) {
                    Text(
                        badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(12.dp))
            ) {
                androidx.compose.material3.Icon(
                    icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxSize()
                        .size(64.dp)
                        .align(Alignment.Center)
                )
            }

            Button(
                onClick = onPlayClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.PlayCircle, contentDescription = null)
                Text(stringResource(R.string.play_compressed), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

private fun playVideo(context: android.content.Context, path: String) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        val uri = if (path.startsWith("content://")) {
            Uri.parse(path)
        } else {
            Uri.parse("file://$path")
        }
        setDataAndType(uri, "video/*")
        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
    }
    context.startActivity(intent)
}