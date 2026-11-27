package com.example.videocompressor.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.videocompressor.data.VideoInfo

@Composable
fun VideoInfoScreen(navController: NavController, video: VideoInfo) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(video.name, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text("Size: ${video.size} bytes")
        Text("Duration: ${video.durationMs} ms")
        Text("Resolution: ${video.width}x${video.height}")
        Text("Frame rate: ${video.frameRate}")
        Text("Format: ${video.mimeType}")
        Spacer(Modifier.height(24.dp))
        Button(onClick = { navController.navigate("compress") }) { Text("Compress") }
    }
}