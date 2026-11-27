package com.example.videocompressor.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.videocompressor.R
import com.example.videocompressor.data.CompressionState
import com.example.videocompressor.ui.viewmodel.CompressionViewModel

@Composable
fun CompressScreen(navController: NavController, vm: CompressionViewModel) {
    val state by vm.state.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        val video = vm.selected.value
        if (video != null && state is CompressionState.Idle) {
            val dir = context.cacheDir
            vm.start(video, com.example.videocompressor.data.CompressionConfig(), dir)
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (val s = state) {
            is CompressionState.Compressing -> {
                Text(stringResource(R.string.compress_video), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                CircularProgressIndicator(progress = { s.progress })
                Spacer(Modifier.height(8.dp))
                Text("${(s.progress * 100).toInt()}%")
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(progress = { s.progress }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(24.dp))
                Button(onClick = { vm.cancel() }) { Text("Cancel") }
            }
            is CompressionState.Completed -> {
                Text("Done: ${s.compressedSize} bytes", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { navController.popBackStack() }) { Text("Back") }
            }
            is CompressionState.Failed -> {
                Text("Failed: ${s.error}")
                Spacer(Modifier.height(16.dp))
                Button(onClick = { navController.popBackStack() }) { Text("Back") }
            }
            else -> {
                Text(stringResource(R.string.home_welcome))
                Spacer(Modifier.height(16.dp))
                Button(onClick = { navController.popBackStack() }) { Text("Back") }
            }
        }
    }
}