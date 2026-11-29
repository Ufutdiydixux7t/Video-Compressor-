package com.example.videocompressor.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.VideoFile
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
            Text(stringResource(R.string.video_not_found), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(10.dp))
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
            Text(stringResource(R.string.compare_videos), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                item.name,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2
            )

            ComparisonVideoCard(
                title = stringResource(R.string.original),
                size = item.originalSize,
                source = item.originalPath,
                onPlay = { playVideo(context, item.originalPath) },
                icon = Icons.Outlined.VideoFile,
                iconTint = MaterialTheme.colorScheme.errorContainer
            )
            ComparisonVideoCard(
                title = stringResource(R.string.compressed),
                size = item.compressedSize,
                source = item.compressedPath,
                onPlay = { playVideo(context, item.compressedPath) },
                icon = Icons.Outlined.Check,
                iconTint = MaterialTheme.colorScheme.primaryContainer
            )

            SizeComparisonCard(difference, differencePercent, item.originalSize, item.compressedSize)

            Button(
                onClick = { playVideo(context, item.compressedPath) },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.play_compressed), modifier = Modifier.padding(start = 10.dp), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SizeComparisonCard(
    difference: Long,
    differencePercent: Int,
    originalSize: Long,
    compressedSize: Long
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(stringResource(R.string.size_reduction), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onPrimary)
            CompareSizeRow(stringResource(R.string.original_video), formatFileSize(originalSize), MaterialTheme.colorScheme.onSurfaceVariant)
            CompareSizeRow(stringResource(R.string.compressed_video), formatFileSize(compressedSize), MaterialTheme.colorScheme.onSurfaceVariant)
            val summary = when {
                originalSize <= 0L -> stringResource(R.string.size_comparison_unavailable)
                difference > 0L -> stringResource(R.string.space_saved, formatFileSize(difference), differencePercent)
                difference < 0L -> stringResource(R.string.size_increased, formatFileSize(-difference), -differencePercent)
                else -> stringResource(R.string.same_size)
            }
            Text(summary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ComparisonVideoCard(
    title: String,
    size: Long,
    source: String,
    onPlay: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                VideoThumbnail(source = source, contentDescription = title, modifier = Modifier.fillMaxSize())
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.align(Alignment.Center).size(34.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
                    Text(formatFileSize(size), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
                TextButton(onClick = onPlay) {
                    Icon(imageVector = Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(stringResource(R.string.play_video), modifier = Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                }
            }
        }
    }
}

@Composable
private fun CompareSizeRow(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = color, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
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
