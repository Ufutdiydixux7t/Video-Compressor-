package com.example.videocompressor.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.videocompressor.R
import com.example.videocompressor.data.CompressionState
import com.example.videocompressor.ui.formatFileSize
import com.example.videocompressor.ui.viewmodel.CompressionViewModel
import kotlin.math.roundToInt

@Composable
fun CompressScreen(navController: NavController, vm: CompressionViewModel) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    var permissionDenied by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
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
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (val current = state) {
            is CompressionState.Compressing -> {
                Text(stringResource(R.string.compressing_title), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(10.dp))
                Text(current.video.name, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(28.dp))
                CircularProgressIndicator(progress = { current.progress }, strokeWidth = 5.dp)
                Spacer(Modifier.height(14.dp))
                Text("${(current.progress * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(18.dp))
                LinearProgressIndicator(
                    progress = { current.progress },
                    modifier = Modifier.fillMaxWidth(),
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
                Spacer(Modifier.height(28.dp))
                OutlinedButton(onClick = { vm.cancel() }, shape = RoundedCornerShape(16.dp)) {
                    Text(stringResource(R.string.cancel))
                }
            }

            is CompressionState.Saving -> {
                CircularProgressIndicator(strokeWidth = 5.dp)
                Spacer(Modifier.height(22.dp))
                Text(stringResource(R.string.saving_to_gallery), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.saving_hint), textAlign = TextAlign.Center)
            }

            is CompressionState.NeedsGalleryPermission -> {
                Text(stringResource(R.string.gallery_permission_title), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.gallery_permission_body), textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        permissionDenied = false
                        permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    },
                    shape = RoundedCornerShape(16.dp)
                ) { Text(stringResource(R.string.grant_permission_and_save)) }
                if (permissionDenied) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.permission_denied),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }

            is CompressionState.Completed -> {
                androidx.compose.material3.Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.height(58.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.compression_complete), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.saved_in_gallery), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(24.dp))

                val difference = current.originalSize - current.compressedSize
                val differencePercent = if (current.originalSize > 0L) {
                    (difference * 100.0 / current.originalSize).roundToInt()
                } else 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SizeRow(
                            stringResource(R.string.original_video),
                            if (current.originalSize > 0L) formatFileSize(current.originalSize)
                            else stringResource(R.string.unknown_size)
                        )
                        SizeRow(stringResource(R.string.compressed_video), formatFileSize(current.compressedSize))
                        val differenceText = if (current.originalSize <= 0L) {
                            stringResource(R.string.size_comparison_unavailable)
                        } else when {
                            difference > 0L -> stringResource(
                                R.string.space_saved,
                                formatFileSize(difference),
                                differencePercent
                            )
                            difference < 0L -> stringResource(
                                R.string.size_increased,
                                formatFileSize(-difference),
                                -differencePercent
                            )
                            else -> stringResource(R.string.same_size)
                        }
                        Text(
                            differenceText,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (difference >= 0L) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        val mime = if (current.outputPath.endsWith(".3gp", ignoreCase = true)) "video/3gpp" else "video/mp4"
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(Uri.parse(current.galleryUri), mime)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            // The file remains available in the gallery even without a viewer app.
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    androidx.compose.material3.Icon(Icons.Outlined.FolderOpen, contentDescription = null)
                    Text(stringResource(R.string.open_gallery), modifier = Modifier.padding(start = 8.dp))
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { goHome() }) { Text(stringResource(R.string.compress_another)) }
            }

            is CompressionState.Failed -> {
                Text(stringResource(R.string.compression_failed), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(12.dp))
                Text(current.error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                OutlinedButton(onClick = { navController.popBackStack() }) {
                    Text(stringResource(R.string.back_to_video))
                }
            }

            is CompressionState.Cancelled -> {
                Text(stringResource(R.string.compression_cancelled), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { navController.popBackStack() }) { Text(stringResource(R.string.back_to_video)) }
            }

            else -> {
                Text(stringResource(R.string.compression_starting), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(18.dp))
                OutlinedButton(onClick = { navController.popBackStack() }) { Text(stringResource(R.string.back)) }
            }
        }
    }
}

@Composable
private fun SizeRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}
