package com.example.videocompressor.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.videocompressor.R
import com.example.videocompressor.data.CompressionConfig
import com.example.videocompressor.data.CompressionPreset
import com.example.videocompressor.data.OutputFormat
import com.example.videocompressor.data.VideoInfo
import com.example.videocompressor.ui.formatDuration
import com.example.videocompressor.ui.formatFileSize

@Composable
fun VideoInfoScreen(
    navController: NavController,
    video: VideoInfo,
    onStartCompression: (CompressionConfig) -> Unit
) {
    var selectedFormat by remember { mutableStateOf(OutputFormat.MP4) }
    var selectedPreset by remember { mutableStateOf(CompressionPreset.BALANCED) }
    val availablePresets = listOf(
        CompressionPreset.EXTREME,
        CompressionPreset.BALANCED,
        CompressionPreset.HIGH_QUALITY,
        CompressionPreset.ORIGINAL
    )

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = { navController.popBackStack() }) {
            androidx.compose.material3.Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
            Text(stringResource(R.string.back), modifier = Modifier.padding(start = 6.dp))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Icon(
                Icons.Outlined.Movie,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = video.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 12.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.video_details), style = MaterialTheme.typography.titleMedium)
                DetailRow(stringResource(R.string.file_size), formatFileSize(video.size))
                DetailRow(stringResource(R.string.duration), formatDuration(video.durationMs))
                DetailRow(
                    stringResource(R.string.resolution),
                    if (video.width > 0 && video.height > 0) "${video.width} × ${video.height}" else "—"
                )
                DetailRow(stringResource(R.string.source_format), video.mimeType.substringAfterLast('/'))
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.output_format), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutputFormat.entries.forEach { format ->
                    FilterChip(
                        selected = selectedFormat == format,
                        onClick = { selectedFormat = format },
                        label = { Text(format.label) }
                    )
                }
            }
            Text(
                stringResource(R.string.output_format_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.compression_quality), style = MaterialTheme.typography.titleMedium)
            availablePresets.forEach { preset ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { selectedPreset = preset },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedPreset == preset) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedPreset == preset, onClick = { selectedPreset = preset })
                        Column(Modifier.padding(start = 4.dp, top = 8.dp, bottom = 8.dp)) {
                            Text(stringResource(preset.labelRes), style = MaterialTheme.typography.titleSmall)
                            Text(
                                stringResource(preset.descriptionRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(2.dp))
        Button(
            onClick = { onStartCompression(CompressionConfig(preset = selectedPreset, outputFormat = selectedFormat)) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(stringResource(R.string.start_compression))
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
