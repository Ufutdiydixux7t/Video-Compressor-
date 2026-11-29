package com.example.videocompressor.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.videocompressor.R
import com.example.videocompressor.data.CompressionState
import com.example.videocompressor.ui.VideoThumbnail
import com.example.videocompressor.ui.formatFileSize
import com.example.videocompressor.ui.viewmodel.CompressionViewModel
import kotlin.math.roundToInt

@Composable
fun CompressScreen(navController: NavController, vm: CompressionViewModel) {
    val state by vm.state.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    var permissionDenied by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
        if (granted) vm.savePendingOutput()
    }

    fun goHome() {
        vm.reset()
        navController.navigate("home") {
            popUpTo("home") { inclusive = true }
            launchSingleTop = true
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (val current = state) {
            is CompressionState.Compressing -> {
                ScreenHeading(stringResource(R.string.compressing_title))
                Spacer(Modifier.height(24.dp))
                VideoThumbnail(
                    source = current.video.uri,
                    contentDescription = current.video.name,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )
                Spacer(Modifier.height(26.dp))
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { current.progress.coerceIn(0f, 1f) },
                        modifier = Modifier.size(180.dp),
                        strokeWidth = 10.dp,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${(current.progress * 100).roundToInt()}%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            stringResource(R.string.processing),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    current.video.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(22.dp))
                LinearProgressIndicator(
                    progress = { current.progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(24.dp))
                InfoNote(stringResource(R.string.keep_app_open))
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = { vm.cancel() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp)
                ) { Text(stringResource(R.string.cancel)) }
            }

            is CompressionState.Saving -> {
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(38.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(20.dp))
                Text(stringResource(R.string.saving_to_gallery), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold), textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.saving_hint), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.weight(1f))
            }

            is CompressionState.NeedsGalleryPermission -> {
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier.size(86.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(20.dp))
                Text(stringResource(R.string.gallery_permission_title), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold), textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.gallery_permission_body), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = {
                        permissionDenied = false
                        permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(20.dp)
                ) { Text(stringResource(R.string.grant_permission_and_save)) }
                if (permissionDenied) {
                    Spacer(Modifier.height(14.dp))
                    Text(stringResource(R.string.permission_denied), color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.weight(1f))
            }

            is CompressionState.Completed -> {
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier.size(88.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(46.dp), tint = MaterialTheme.colorScheme.secondary)
                }
                Spacer(Modifier.height(18.dp))
                Text(stringResource(R.string.compression_complete), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold), textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.saved_in_gallery), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(24.dp))

                val difference = current.originalSize - current.compressedSize
                val differencePercent = if (current.originalSize > 0L) {
                    (difference * 100.0 / current.originalSize).roundToInt()
                } else 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        SizeRow(stringResource(R.string.original_video), formatFileSize(current.originalSize))
                        SizeRow(stringResource(R.string.compressed_video), formatFileSize(current.compressedSize))
                        val summary = when {
                            current.originalSize <= 0L -> stringResource(R.string.size_comparison_unavailable)
                            difference > 0L -> stringResource(R.string.space_saved, formatFileSize(difference), differencePercent)
                            difference < 0L -> stringResource(R.string.size_increased, formatFileSize(-difference), -differencePercent)
                            else -> stringResource(R.string.same_size)
                        }
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Text(
                                summary,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = {
                        val mime = if (current.outputPath.endsWith(".3gp", ignoreCase = true)) "video/3gpp" else "video/mp4"
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(Uri.parse(current.galleryUri), mime)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                    Text(stringResource(R.string.open_gallery), modifier = Modifier.padding(start = 10.dp))
                }
                TextButton(onClick = { goHome() }, modifier = Modifier.padding(top = 8.dp)) { Text(stringResource(R.string.compress_another)) }
            }

            is CompressionState.Failed -> {
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.compression_failed), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold), textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Text(current.error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(24.dp))
                OutlinedButton(onClick = { navController.popBackStack() }, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    Text(stringResource(R.string.back_to_video))
                }
                Spacer(Modifier.weight(1f))
            }

            is CompressionState.Cancelled -> {
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.compression_cancelled), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold), textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                Button(onClick = { navController.popBackStack() }, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    Text(stringResource(R.string.back_to_video))
                }
                Spacer(Modifier.weight(1f))
            }

            else -> {
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.compression_starting), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                OutlinedButton(onClick = { navController.popBackStack() }, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().height(56.dp)) {
                    Text(stringResource(R.string.back))
                }
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ScreenHeading(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun InfoNote(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Text(
            text,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SizeRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium))
    }
}
