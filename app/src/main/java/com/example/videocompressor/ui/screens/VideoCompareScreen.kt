package com.example.videocompressor.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.PlayArrow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.videocompressor.R
import com.example.videocompressor.data.CompressedVideo
import com.example.videocompressor.ui.VideoThumbnail
import com.example.videocompressor.ui.formatFileSize
import com.example.videocompressor.ui.viewmodel.VideoLibraryViewModel
import kotlin.math.roundToInt

@Composable
fun VideoCompareScreen(navController: NavController, vm: VideoLibraryViewModel, videoId: Long) {
    val video by vm.getVideoById(videoId).collectAsState(initial = null)
    val context = LocalContext.current

    if (video == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(R.string.video_not_found), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(9.dp))
            TextButton(onClick = { navController.popBackStack() }) { Text(stringResource(R.string.back)) }
        }
        return
    }

    val item = video ?: return
    val difference = item.originalSize - item.compressedSize
    val differencePercent = if (item.originalSize > 0L) {
        (difference * 100.0 / item.originalSize).roundToInt()
    } else 0

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 20.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.back))
            }
            Text(stringResource(R.string.compare_videos), style = MaterialTheme.typography.titleLarge)
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Text(item.name, style = MaterialTheme.typography.titleMedium)
            ComparisonVideoCard(
                title = stringResource(R.string.original),
                size = item.originalSize,
                source = item.originalPath,
                onPlay = { playVideo(context, item.originalPath) }
            )
            ComparisonVideoCard(
                title = stringResource(R.string.compressed),
                size = item.compressedSize,
                source = item.compressedPath,
                onPlay = { playVideo(context, item.compressedPath) }
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(23.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(19.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Text(stringResource(R.string.size_reduction), style = MaterialTheme.typography.titleMedium)
                    CompareSizeRow(stringResource(R.string.original_video), formatFileSize(item.originalSize))
                    CompareSizeRow(stringResource(R.string.compressed_video), formatFileSize(item.compressedSize))
                    val summary = when {
                        item.originalSize <= 0L -> stringResource(R.string.size_comparison_unavailable)
                        difference > 0L -> stringResource(R.string.space_saved, formatFileSize(difference), differencePercent)
                        difference < 0L -> stringResource(R.string.size_increased, formatFileSize(-difference), -differencePercent)
                        else -> stringResource(R.string.same_size)
                    }
                    Text(summary, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
            Button(
                onClick = { playVideo(context, item.compressedPath) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                Text(stringResource(R.string.play_compressed), modifier = Modifier.padding(start = 8.dp))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ComparisonVideoCard(title: String, size: Long, source: String, onPlay: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            VideoThumbnail(
                source = source,
                contentDescription = title,
                modifier = Modifier.fillMaxWidth().height(150.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(formatFileSize(size), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onPlay) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                    Text(stringResource(R.string.play_video), modifier = Modifier.padding(start = 3.dp))
                }
            }
        }
    }
}

@Composable
private fun CompareSizeRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

private fun playVideo(context: Context, source: String) {
    val uri = Uri.parse(source)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "video/*")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(intent) }
}
