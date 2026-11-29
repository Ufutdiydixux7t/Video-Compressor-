package com.example.videocompressor.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.videocompressor.R
import com.example.videocompressor.data.CompressionConfig
import com.example.videocompressor.data.CompressionPreset
import com.example.videocompressor.data.CompressionSpeed
import com.example.videocompressor.data.CustomSettings
import com.example.videocompressor.data.OutputFormat
import com.example.videocompressor.data.Resolution
import com.example.videocompressor.data.VideoInfo
import com.example.videocompressor.ui.VideoThumbnail
import com.example.videocompressor.ui.formatDuration
import com.example.videocompressor.ui.formatFileSize

@Composable
fun VideoInfoScreen(
    video: VideoInfo,
    defaultPresetName: String,
    defaultFormatName: String,
    defaultSpeedName: String = CompressionSpeed.NORMAL.name,
    onStartCompression: (CompressionConfig) -> Unit
) {
    val initialPreset = remember(defaultPresetName) {
        runCatching { CompressionPreset.valueOf(defaultPresetName) }.getOrDefault(CompressionPreset.BALANCED)
    }
    val initialFormat = remember(defaultFormatName) {
        runCatching { OutputFormat.valueOf(defaultFormatName) }.getOrDefault(OutputFormat.MP4)
    }
    val initialSpeed = remember(defaultSpeedName) {
        runCatching { CompressionSpeed.valueOf(defaultSpeedName) }.getOrDefault(CompressionSpeed.NORMAL)
    }
    var selectedFormat by remember(video.uri, initialFormat) { mutableStateOf(initialFormat) }
    var selectedPreset by remember(video.uri, initialPreset) { mutableStateOf(initialPreset) }
    var selectedSpeed by remember(video.uri, initialSpeed) { mutableStateOf(initialSpeed) }
    var selectedResolution by remember(video.uri) { mutableStateOf(Resolution.ORIGINAL) }
    var customVideoBitrate by remember(video.uri) {
        mutableStateOf((video.sourceBitrate.takeIf { it > 0 } ?: 2_500_000).coerceIn(250_000, 20_000_000).toFloat())
    }
    var selectedCodec by remember(video.uri) { mutableStateOf("h264") }
    var resolutionMenuExpanded by remember { mutableStateOf(false) }
    val presets = CompressionPreset.entries.toList()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 20.dp, top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.compression_settings),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            VideoThumbnail(
                source = video.uri,
                contentDescription = video.name,
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = video.name,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    VideoDetailRow(Icons.Outlined.DataUsage, stringResource(R.string.file_size), formatFileSize(video.size))
                    VideoDetailRow(Icons.Outlined.AccessTime, stringResource(R.string.duration), formatDuration(video.durationMs))
                    VideoDetailRow(
                        Icons.Outlined.AspectRatio,
                        stringResource(R.string.resolution),
                        if (video.width > 0 && video.height > 0) "${video.width} × ${video.height}" else "—"
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeading(stringResource(R.string.output_format))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutputFormat.entries.forEach { format ->
                        val selected = selectedFormat == format
                        Card(
                            modifier = Modifier.weight(1f).clickable { selectedFormat = format },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    format.label,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                if (selected) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Text(
                    stringResource(R.string.output_format_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeading(stringResource(R.string.compression_quality))
                presets.forEach { preset ->
                    val selected = selectedPreset == preset
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedPreset = preset },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected, onClick = { selectedPreset = preset })
                            Column(Modifier.weight(1f).padding(start = 8.dp, top = 8.dp, bottom = 8.dp)) {
                                Text(stringResource(preset.labelRes), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium))
                                Text(
                                    stringResource(preset.descriptionRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Box(
                                    modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedPreset == CompressionPreset.CUSTOM) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(stringResource(R.string.custom_settings), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium))
                        Text(stringResource(R.string.custom_resolution), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                        Box {
                            OutlinedButton(onClick = { resolutionMenuExpanded = true }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(resolutionLabel(selectedResolution), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                                    Icon(Icons.Outlined.ExpandMore, contentDescription = null)
                                }
                            }
                            DropdownMenu(
                                expanded = resolutionMenuExpanded,
                                onDismissRequest = { resolutionMenuExpanded = false }
                            ) {
                                Resolution.entries.forEach { resolution ->
                                    DropdownMenuItem(
                                        text = { Text(resolutionLabel(resolution), style = MaterialTheme.typography.bodyMedium) },
                                        onClick = {
                                            selectedResolution = resolution
                                            resolutionMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.target_bitrate, customVideoBitrate / 1_000_000f), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Slider(
                            value = customVideoBitrate,
                            onValueChange = { customVideoBitrate = it },
                            valueRange = 250_000f..20_000_000f,
                            steps = 38
                        )
                        Text(stringResource(R.string.custom_bitrate_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Text(stringResource(R.string.video_codec), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilterChip(
                                selected = selectedCodec == "h264",
                                onClick = { selectedCodec = "h264" },
                                label = { Text(stringResource(R.string.codec_h264), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)) }
                            )
                            FilterChip(
                                selected = selectedCodec == "h265",
                                onClick = { selectedCodec = "h265" },
                                label = { Text(stringResource(R.string.codec_h265), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)) }
                            )
                        }
                        Text(stringResource(R.string.codec_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeading(stringResource(R.string.compression_speed))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompressionSpeed.entries.forEach { speed ->
                        val selected = selectedSpeed == speed
                        Card(
                            modifier = Modifier.weight(1f).clickable { selectedSpeed = speed },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Text(
                                stringResource(speed.labelRes),
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
                Text(
                    stringResource(selectedSpeed.descriptionRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
        }

        Button(
            onClick = {
                val custom = CustomSettings(
                    resolution = selectedResolution,
                    videoBitrate = customVideoBitrate.toInt(),
                    videoCodec = selectedCodec,
                    outputFormat = selectedFormat
                )
                onStartCompression(
                    CompressionConfig(
                        preset = selectedPreset,
                        customSettings = custom,
                        outputFormat = selectedFormat,
                        speed = selectedSpeed
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp).height(58.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Icon(Icons.Outlined.Movie, contentDescription = null)
            Text(stringResource(R.string.start_compression), modifier = Modifier.padding(start = 10.dp), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium))
        }
    }
}

@Composable
private fun resolutionLabel(resolution: Resolution): String =
    if (resolution == Resolution.ORIGINAL) stringResource(R.string.resolution_original) else resolution.label

@Composable
private fun VideoDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium))
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
}
